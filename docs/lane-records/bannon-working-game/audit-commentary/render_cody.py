import bpy, sys, math
# usage: blender -b --python render_cody.py -- <glb> <out.png>
argv = sys.argv[sys.argv.index('--')+1:]
glb, out = argv[0], argv[1]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=glb)
# bounds
import mathutils
mn = mathutils.Vector((1e9,)*3); mx = mathutils.Vector((-1e9,)*3)
for o in bpy.context.scene.objects:
    if o.type == 'MESH':
        for c in o.bound_box:
            w = o.matrix_world @ mathutils.Vector(c)
            mn = mathutils.Vector((min(mn[i], w[i]) for i in range(3)))
            mx = mathutils.Vector((max(mx[i], w[i]) for i in range(3)))
center = (mn + mx) / 2; size = mx - mn
h = max(size.y, 0.01)
# camera: front (+Y faces? Tripo fronts vary; use +Y first, fall back is a second angle via rotation)
cam_data = bpy.data.cameras.new('cam')
cam_data.lens = 50
cam = bpy.data.objects.new('cam', cam_data)
bpy.context.scene.collection.objects.link(cam)
bpy.context.scene.camera = cam
# place camera on +Y axis looking at center (Tripo GLBs usually face +Y... if back view, flip)
cam.location = (center.x, center.y - max(h*2.2, 2.0), center.z + h*0.15)
d = center - cam.location
cam.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()
# lights
sun = bpy.data.lights.new('sun', 'SUN'); sun.energy = 3.0
so = bpy.data.objects.new('sun', sun); so.rotation_euler = (math.radians(45), 0, math.radians(30))
bpy.context.scene.collection.objects.link(so)
fill = bpy.data.lights.new('fill', 'SUN'); fill.energy = 1.2
fo = bpy.data.objects.new('fill', fill); fo.rotation_euler = (math.radians(60), 0, math.radians(-120))
bpy.context.scene.collection.objects.link(fo)
bpy.context.scene.world = bpy.data.worlds.new('w')
bpy.context.scene.world.use_nodes = True
bpy.context.scene.world.node_tree.nodes['Background'].inputs[0].default_value = (0.12, 0.12, 0.14, 1)
bpy.context.scene.render.engine = 'BLENDER_EEVEE'
bpy.context.scene.eevee.use_soft_shadows = False
bpy.context.scene.render.resolution_x = 512
bpy.context.scene.render.resolution_y = 512
bpy.context.scene.render.image_settings.file_format = 'PNG'
bpy.context.scene.render.filepath = out
bpy.ops.render.render(write_still=True)
print('RENDERED', out, 'bbox size', tuple(round(v,3) for v in size))
