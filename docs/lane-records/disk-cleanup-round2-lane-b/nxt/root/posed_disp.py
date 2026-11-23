import bpy, sys, math
import importlib.util
spec = importlib.util.spec_from_file_location("rp", "/home/hatch/workspace/bannon-nxt-hunt/render_posed.py")
rp = importlib.util.module_from_spec(spec)
spec.loader.exec_module(rp)
argv = sys.argv[sys.argv.index("--") + 1:]
glb, mesh_name = argv[0], argv[1]
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath=glb)
for o in list(bpy.context.scene.objects):
    if o.name.startswith("Icosphere"):
        bpy.data.objects.remove(o, do_unlink=True)
# record bind positions
target = None
for o in bpy.context.scene.objects:
    if o.type == 'MESH' and o.name == mesh_name:
        target = o
        break
bind = [v.co.copy() for v in target.data.vertices]
arms = [o for o in bpy.context.scene.objects if o.type == "ARMATURE"]
if arms:
    rp.pose_model(arms[0], 20.0)
    bpy.context.view_layer.update()
deps = bpy.context.evaluated_depsgraph_get()
ev = target.evaluated_get(deps)
me = ev.to_mesh()
moved = []
for i, v in enumerate(me.vertices):
    d = (v.co - bind[i]).length
    if d > 0.05:
        moved.append((d, i, tuple(round(c,2) for c in bind[i]), tuple(round(c,2) for c in v.co)))
moved.sort(reverse=True)
print(f"{mesh_name}: {len(moved)}/{len(bind)} verts moved >5cm")
for d, i, b, p in moved[:15]:
    print(f"  vert {i}: moved {d:.2f}m bind {b} -> posed {p}")
ev.to_mesh_clear()
