import bpy
bpy.ops.wm.open_mainfile(filepath="/home/hatch/workspace/bannon-tekken-convert/trap_shinobi_assembled.blend")
msl = bpy.data.objects['yos3_MSL'].data
prp = bpy.data.objects['yos3_PRP'].data
print("MSL verts", len(msl.vertices), "loops", len(msl.loops), "polys", len(msl.polygons))
print("PRP verts", len(prp.vertices), "loops", len(prp.loops), "polys", len(prp.polygons))
# Compare vertex positions (first N verts of each)
import mathutils
n = min(len(msl.vertices), len(prp.vertices))
same_pos = 0
maxdiff = 0.0
for i in range(n):
    d = (msl.vertices[i].co - prp.vertices[i].co).length
    maxdiff = max(maxdiff, d)
    if d < 1e-6:
        same_pos += 1
print(f"vertex positions identical: {same_pos}/{n} (max diff {maxdiff:.6f})")
# Compare UVs
uv_m = msl.uv_layers.active.data
uv_p = prp.uv_layers.active.data
print("UV layers MSL:", [l.name for l in msl.uv_layers], "PRP:", [l.name for l in prp.uv_layers])
nl = min(len(uv_m), len(uv_p))
same_uv = 0
maxudiff = 0.0
for i in range(nl):
    d = abs(uv_m[i].uv.x - uv_p[i].uv.x) + abs(uv_m[i].uv.y - uv_p[i].uv.y)
    maxudiff = max(maxudiff, d)
    if d < 1e-6:
        same_uv += 1
print(f"UVs identical: {same_uv}/{nl} (max diff {maxudiff:.6f})")
# Compare polygon material indices
same_mat = sum(1 for a, b in zip(msl.polygons, prp.polygons) if a.material_index == b.material_index)
print(f"poly material_index identical: {same_mat}/{len(msl.polygons)}")
# Compare polygon vertex indices
same_poly = sum(1 for a, b in zip(msl.polygons, prp.polygons) if list(a.vertices) == list(b.vertices))
print(f"poly vertex indices identical: {same_poly}/{len(msl.polygons)}")
# Where do the extra 19 PRP verts sit?
if len(prp.vertices) > len(msl.vertices):
    print("extra PRP verts (indices %d..%d):" % (len(msl.vertices), len(prp.vertices)-1))
    for i in range(len(msl.vertices), len(prp.vertices)):
        print("  ", i, tuple(round(v,3) for v in prp.vertices[i].co))
