import bpy, sys, math, mathutils
argv = sys.argv[sys.argv.index('--')+1:]
path, out = argv[0], argv[1]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=path)
mesh = next(o for o in bpy.context.scene.objects if o.type == 'MESH')
bb = [mesh.matrix_world @ mathutils.Vector(c) for c in mesh.bound_box]
xs = [v.x for v in bb]; ys = [v.y for v in bb]; zs = [v.z for v in bb]
cx, cy, cz = (min(xs)+max(xs))/2, (min(ys)+max(ys))/2, (min(zs)+max(zs))/2
h = max(zs)-min(zs); w = max(max(xs)-min(xs), max(ys)-min(ys))
print(f'BBOX center=({cx:.3f},{cy:.3f},{cz:.3f}) height={h:.3f} width={w:.3f}')
print('MESH verts:', len(mesh.data.vertices), 'dims:', tuple(round(v,3) for v in mesh.dimensions))
# workbench: fast flat shading with matcap-ish look
bpy.context.scene.render.engine = 'BLENDER_WORKBENCH'
bpy.context.scene.display.shading.type = 'SOLID'
bpy.context.scene.display.shading.light = 'STUDIO'
bpy.context.scene.display.shading.color_type = 'TEXTURE'
cam = bpy.data.cameras.new('C'); cam.lens = 50
co = bpy.data.objects.new('C', cam); bpy.context.scene.collection.objects.link(co)
dist = max(h, w) * 1.6 + 1.0
co.location = (cx + dist*0.55, cy - dist*0.85, cz + h*0.15)
d = mathutils.Vector((cx, cy, cz)) - co.location
co.rotation_euler = d.to_track_quat('-Z', 'Y').to_euler()
bpy.context.scene.camera = co
bpy.context.scene.render.resolution_x = 512
bpy.context.scene.render.resolution_y = 768
bpy.context.scene.render.filepath = out
bpy.ops.render.render(write_still=True)
print('RENDERED', out)
