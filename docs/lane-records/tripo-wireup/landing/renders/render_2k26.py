import bpy, sys, math
from mathutils import Vector

# Front + 3/4 textured renders of a 2K26 GLB (bind pose, no animations in these files).
# Usage: blender -b --python render_2k26.py -- <src.glb> <out_prefix>
argv = sys.argv[sys.argv.index('--')+1:]
src, out_prefix = argv[0], argv[1]

bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=src)

for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        o.data.pose_position = 'REST'
        if o.animation_data:
            o.animation_data.action = None
bpy.context.view_layer.update()

# Face the model toward the camera: toes point forward (foot -> toe vector).
# 2K26 rig: J_Foot_L -> J_Toe_L; Mixamo fallback: LeftFoot -> LeftToeBase.
toe_dir = None
for o in bpy.context.scene.objects:
    if o.type == 'ARMATURE':
        pb = o.pose.bones
        for foot, toe in (('J_Foot_L', 'J_Toe_L'), ('J_Foot_R', 'J_Toe_R'),
                          ('LeftFoot', 'LeftToeBase'), ('RightFoot', 'RightToeBase')):
            if foot in pb and toe in pb:
                a = o.matrix_world @ pb[foot].head
                t = o.matrix_world @ pb[toe].head
                toe_dir = Vector((t.x - a.x, t.y - a.y, 0))
                print("TOE DIR (%s->%s):" % (foot, toe), tuple(round(v, 3) for v in toe_dir))
                break
        if toe_dir:
            break
if toe_dir and toe_dir.length > 1e-6:
    phi = math.atan2(toe_dir.y, toe_dir.x)
    rot = -math.pi/2 - phi
    print("ROT Z:", round(math.degrees(rot), 1))
    for o in bpy.context.scene.objects:
        if o.parent is None:
            o.rotation_euler.rotate_axis('Z', rot)
    bpy.context.view_layer.update()

meshes = [o for o in bpy.context.scene.objects if o.type == 'MESH' and len(o.data.vertices) > 100]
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

sc = bpy.context.scene
sc.render.engine = 'BLENDER_WORKBENCH'
sc.display.shading.type = 'SOLID'
sc.display.shading.color_type = 'TEXTURE'
sc.display.shading.light = 'STUDIO'
sc.display.shading.show_object_outline = False
sc.render.resolution_x = 640; sc.render.resolution_y = 960
sc.render.resolution_percentage = 100

dist = height * 1.6 / math.tan(math.radians(25))
for name, angle in (('front', 0.0), ('threequarter', math.radians(45))):
    # camera orbits around Z from the front position (front = -Y side)
    cx = center.x + dist * math.sin(angle)
    cy = center.y - dist * math.cos(angle)
    cam.location = (cx, cy, center.z)
    d = center - cam.location
    cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()
    sc.render.filepath = out_prefix + '_' + name + '.png'
    bpy.ops.render.render(write_still=True)
    print("RENDERED", sc.render.filepath)
