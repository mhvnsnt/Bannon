import bpy, sys, math
from mathutils import Vector

argv = sys.argv[sys.argv.index('--')+1:]
src, out = argv[0], argv[1]

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=src)

# rest pose on every armature (wired file carries a boxing clip whose frame 0 is a stride)
for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        o.data.pose_position = 'REST'
        if o.animation_data:
            o.animation_data.action = None
bpy.context.view_layer.update()

# face the model toward the camera: toes point forward (ankle -> toe vector)
toe_dir = None
for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        pb = o.pose.bones
        if 'LeftFoot' in pb and 'LeftToeBase' in pb:
            a = o.matrix_world @ pb['LeftFoot'].head
            t = o.matrix_world @ pb['LeftToeBase'].head
            toe_dir = Vector((t.x - a.x, t.y - a.y, 0))
            print("TOE DIR:", tuple(round(v, 3) for v in toe_dir))
# rotate all root objects around Z so toe_dir points at -Y (camera side)
if toe_dir and toe_dir.length > 1e-6:
    ang = math.atan2(toe_dir.x, toe_dir.y)  # angle from +Y
    # we want toe_dir to point -Y: rotate by (pi - ang)... rotate Z by (ang + pi) maps +Y-facing to -Y
    rot = math.pi - ang
    print("ROT Z:", round(math.degrees(rot), 1))
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.rotation_euler.rotate_axis('Z', rot)
    bpy.context.view_layer.update()

meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH' and len(o.data.vertices) > 1000]
print("MESH OBJECTS:", [(o.name, len(o.data.vertices)) for o in meshes])
mins = Vector((1e9, 1e9, 1e9)); maxs = Vector((-1e9, -1e9, -1e9))
for o in meshes:
    for c in o.bound_box:
        w = o.matrix_world @ Vector(c)
        mins = Vector((min(mins[i], w[i]) for i in range(3)))
        maxs = Vector((max(maxs[i], w[i]) for i in range(3)))
center = (mins + maxs) / 2
height = maxs.z - mins.z
print("BBOX min", tuple(round(v, 3) for v in mins), "max", tuple(round(v, 3) for v in maxs), "height", round(height, 3))

sun = bpy.data.lights.new('sun', 'SUN'); sun.energy = 3.0
so = bpy.data.objects.new('sun', sun); bpy.context.scene.collection.objects.link(so)
so.rotation_euler = (math.radians(50), 0, math.radians(30))
area = bpy.data.lights.new('area', 'AREA'); area.energy = 800; area.shape = 'DISK'; area.size = 5
ao = bpy.data.objects.new('area', area); bpy.context.scene.collection.objects.link(ao)
ao.location = (0, -4, center.z + 1)
ao.rotation_euler = (math.radians(90), 0, 0)
bpy.context.scene.world = bpy.data.worlds.new('w')
bpy.context.scene.world.use_nodes = True
bg = bpy.context.scene.world.node_tree.nodes['Background']
bg.inputs[0].default_value = (0.12, 0.12, 0.14, 1); bg.inputs[1].default_value = 1.0

cam_data = bpy.data.cameras.new('cam')
cam_data.lens = 50
cam = bpy.data.objects.new('cam', cam_data)
bpy.context.scene.collection.objects.link(cam)
bpy.context.scene.camera = cam
dist = height * 1.6 / math.tan(math.radians(25))
cam.location = (center.x, center.y - dist, center.z)
d = center - cam.location
cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()

sc = bpy.context.scene
sc.render.engine = 'BLENDER_WORKBENCH'
sc.display.shading.type = 'SOLID'
sc.display.shading.color_type = 'TEXTURE'
sc.display.shading.light = 'STUDIO'
sc.display.shading.show_object_outline = False
sc.render.resolution_x = 640; sc.render.resolution_y = 960
sc.render.resolution_percentage = 100
sc.render.filepath = out
sc.render.image_settings.file_format = 'PNG'
bpy.ops.render.render(write_still=True)
print("RENDERED", out)
