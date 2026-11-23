import bpy
from mathutils import Vector
bpy.ops.wm.read_factory_settings(use_empty=True)
bpy.ops.import_scene.gltf(filepath="/home/hatch/workspace/nakamura-side-by-side/work/koc2-model/nakamura.glb")
arm = [o for o in bpy.data.objects if o.type == "ARMATURE"][0]
print("FACE BONES (head positions):")
for b in arm.data.bones:
    if b.name.startswith("face_s") or b.name in ("j39_head","j12_neck"):
        h = Vector(b.head_local)
        print(f"  {b.name:12s} head=({h.x:+.3f},{h.y:+.3f},{h.z:+.3f})")
mesh = [o for o in bpy.data.objects if o.type == "MESH" and o.name == "nakamura"][0]
# head region verts (z > 1.65): Y extremes -> nose/chin protrude toward front
import math
ys = [v.co.y for v in mesh.data.vertices if v.co.z > 1.65]
xs = [v.co.x for v in mesh.data.vertices if v.co.z > 1.65]
print(f"HEAD verts: n={len(ys)} Y range [{min(ys):+.3f}, {max(ys):+.3f}] X range [{min(xs):+.3f}, {max(xs):+.3f}]")
# chest region (z 1.35-1.6): front of chest protrudes forward
ys2 = [v.co.y for v in mesh.data.vertices if 1.35 < v.co.z < 1.60]
print(f"CHEST verts: Y range [{min(ys2):+.3f}, {max(ys2):+.3f}]")
# most-forward head vertex (min or max Y?) -> print the extreme vertex
verts = [(v.co.y, v.co.x, v.co.z) for v in mesh.data.vertices if v.co.z > 1.65]
verts.sort()
print(f"  most -Y head vert: y={verts[0][0]:+.3f} x={verts[0][1]:+.3f} z={verts[0][2]:+.3f}")
print(f"  most +Y head vert: y={verts[-1][0]:+.3f} x={verts[-1][1]:+.3f} z={verts[-1][2]:+.3f}")
