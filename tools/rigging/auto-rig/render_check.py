import bpy, sys, math
# usage: blender --background --python render_check.py -- <glb> <out.png> <show_armature 0/1>
argv = sys.argv[sys.argv.index('--')+1:]
path, out, show_arm = argv[0], argv[1], len(argv) > 2 and argv[2] == '1'
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=path)
print('OBJECTS:', [(o.name, o.type) for o in bpy.context.scene.objects])
for o in bpy.context.scene.objects:
    if o.type == 'MESH':
        print('MESH', o.name, 'verts', len(o.data.vertices), 'dim', tuple(round(v,3) for v in o.dimensions), 'loc', tuple(round(v,3) for v in o.location))
    if o.type == 'ARMATURE':
        print('ARMATURE', o.name, 'bones', len(o.data.bones))
        for b in o.data.bones[:6]:
            print('  bone', b.name, 'head', tuple(round(v,3) for v in b.head_local), 'tail', tuple(round(v,3) for v in b.tail_local))
# camera: frame the mesh
mesh = next(o for o in bpy.context.scene.objects if o.type == 'MESH')
import mathutils
bb = [mesh.matrix_world @ mathutils.Vector(c) for c in mesh.bound_box]
xs = [v.x for v in bb]; ys = [v.y for v in bb]; zs = [v.z for v in bb]
cx, cy, cz = (min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2
h = max(zs)-min(zs); w = max(max(xs)-min(xs), max(ys)-min(ys))
print(f'BBOX center=({cx:.3f},{cy:.3f},{cz:.3f}) height={h:.3f} width={w:.3f}')
# light
light = bpy.data.lights.new('L', 'SUN'); light.energy = 3
lo = bpy.data.objects.new('L', light); bpy.context.scene.collection.objects.link(lo)
lo.rotation_euler = (math.radians(50), 0, math.radians(30))
# camera front 3/4
cam = bpy.data.cameras.new('C'); cam.lens = 50
co = bpy.data.objects.new('C', cam); bpy.context.scene.collection.objects.link(co)
dist = max(h, w) * 1.6 + 1.0
co.location = (cx + dist*0.55, cy - dist*0.85, cz + h*0.15)
d = mathutils.Vector((cx, cy, cz)) - co.location
co.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()
bpy.context.scene.camera = co
bpy.context.scene.render.engine = 'CYCLES'
bpy.context.scene.cycles.samples = 32
bpy.context.scene.cycles.device = 'CPU'
bpy.context.scene.render.resolution_x = 768
bpy.context.scene.render.resolution_y = 1024
bpy.context.scene.render.filepath = out
if show_arm:
    for o in bpy.context.scene.objects:
        if o.type == 'ARMATURE':
            o.show_in_front = True
            o.data.display_type = 'STICK'
bpy.ops.render.render(write_still=True)
print('RENDERED', out)
