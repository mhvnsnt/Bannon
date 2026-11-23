import bpy, os, mathutils
WORK = "/home/hatch/workspace/bannon-tekken-convert"
bpy.ops.object.select_all(action='SELECT')
bpy.ops.object.delete(use_global=False)
bpy.ops.preferences.addon_enable(module="io_scene_gltf2")
bpy.ops.import_scene.gltf(filepath=os.path.join(WORK, "trap_shinobi.glb"))
print("=== RE-IMPORTED ===")
for obj in bpy.data.objects:
    if obj.type in ('MESH', 'ARMATURE'):
        extra = "bones=%d" % len(obj.data.bones) if obj.type == 'ARMATURE' else "verts=%d faces=%d" % (len(obj.data.vertices), len(obj.data.polygons))
        print("  %-10s %-22s %s" % (obj.type, obj.name, extra))
print("materials:", [m.name for m in bpy.data.materials if m.name.startswith('MI_')])
print("images:", len(bpy.data.images))
# bbox + height
mins = mathutils.Vector((1e9,1e9,1e9)); maxs = mathutils.Vector((-1e9,-1e9,-1e9))
for obj in bpy.data.objects:
    if obj.type == 'MESH':
        for c in obj.bound_box:
            w = obj.matrix_world @ mathutils.Vector(c)
            mins = mathutils.Vector((min(mins[i], w[i]) for i in range(3)))
            maxs = mathutils.Vector((max(maxs[i], w[i]) for i in range(3)))
print("height: %.3f m" % (maxs.z - mins.z))
# render front
scene = bpy.context.scene
scene.render.engine = 'CYCLES'
scene.cycles.device = 'CPU'
scene.cycles.samples = 32
scene.render.resolution_x = 512
scene.render.resolution_y = 640
world = bpy.data.worlds['World']
world.use_nodes = True
bg = world.node_tree.nodes['Background']
bg.inputs['Color'].default_value = (0.85, 0.85, 0.85, 1.0)
center = (mins + maxs) / 2.0
dist = (maxs.z - mins.z) * 2.2
cam_data = bpy.data.cameras.new('Cam')
cam = bpy.data.objects.new('Cam', cam_data)
scene.collection.objects.link(cam)
scene.camera = cam
cam.location = (center.x, center.y - dist, center.z)
cam.rotation_euler = (center - cam.location).to_track_quat('-Z', 'Y').to_euler()
sun_data = bpy.data.lights.new('Sun', 'SUN')
sun_data.energy = 3.0
sun = bpy.data.objects.new('Sun', sun_data)
scene.collection.objects.link(sun)
sun.location = (center.x + 3, center.y - 4, center.z + 5)
import math
sun.rotation_euler = (math.radians(50), 0, math.radians(30))
scene.render.filepath = os.path.join(WORK, "renders/final_verify.png")
bpy.ops.render.render(write_still=True)
print("RENDERED final_verify.png")
