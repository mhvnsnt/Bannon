import bpy
bpy.ops.wm.open_mainfile(filepath="/home/hatch/workspace/bannon-tekken-convert/trap_shinobi_assembled.blend")
me = bpy.data.objects['yos3_MSL'].data
mats = [m.name if m else '(none)' for m in me.materials]
print("MSL materials:", mats)
# Calf region: Z 0.25-0.65, Y > 0.05 (back of leg), |X| 0.05-0.35
from collections import Counter
c = Counter()
for p in me.polygons:
    cx = sum(me.vertices[v].co.x for v in p.vertices) / len(p.vertices)
    cy = sum(me.vertices[v].co.y for v in p.vertices) / len(p.vertices)
    cz = sum(me.vertices[v].co.z for v in p.vertices) / len(p.vertices)
    if 0.25 < cz < 0.65 and cy > 0.05 and 0.05 < abs(cx) < 0.35:
        c[p.material_index] += 1
print("calf-region faces by material:", {mats[k]: v for k, v in c.items()})
# Inner forearm region: Z 1.0-1.3, |X| 0.4-0.8, Y < 0 (front/inner)
c2 = Counter()
for p in me.polygons:
    cx = sum(me.vertices[v].co.x for v in p.vertices) / len(p.vertices)
    cy = sum(me.vertices[v].co.y for v in p.vertices) / len(p.vertices)
    cz = sum(me.vertices[v].co.z for v in p.vertices) / len(p.vertices)
    if 1.0 < cz < 1.35 and 0.4 < abs(cx) < 0.8:
        c2[p.material_index] += 1
print("forearm-region faces by material:", {mats[k]: v for k, v in c2.items()})
