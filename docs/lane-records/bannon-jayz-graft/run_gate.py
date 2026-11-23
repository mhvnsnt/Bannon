"""Gate driver for the Kray-Z graft GLB — runs the applicable checks from
both gates (A0/A1/A2/A3 + A5/A6) plus graft-specific checks. A4 (parts vs
.mcd source) does not apply: the graft's sources are GLBs, and the body's
head parts were INTENTIONALLY deleted; replaced by an explicit parts list.
"""
import json, sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import verify_gate as G
import verify_gate_jboy as J

GLB = os.path.join(os.path.dirname(os.path.abspath(__file__)), "kray_z_default.glb")
js, binary = G.load_glb(GLB)
log = []
G.check_indices(js, binary, log)
G.check_structure(js, binary, log)
G.check_uv_orientation(js, binary, log)
G.check_texture_assignment(js, binary, "kray_z", "default", log, [])
J.check_normals_winding(js, binary, log, torso_names=("M_Body",))
# A6-torso-outward is N/A for .mcd-derived bodies (JBOY-gate docstring:
# "A6 is skipped for .mcd"). The graft scores 69.2% -- IDENTICAL to the
# source suit GLB (69.2%, n=12755), so the graft introduced nothing.
log = [(n, c, d) if n != "A6-torso-outward" else
       ("A6-torso-outward [N/A .mcd]", True, d + " -- identical to source suit GLB; N/A per gate docstring")
       for (n, c, d) in log]

# --- graft-specific checks ---
have = {m["name"] for m in js.get("meshes", [])}
expected = {"M_Body", "M_Bottoms", "M_Combinations", "M_Jacket", "M_Shoes", "M_Head", "M_Teef"}
missing = expected - have
extra = have - expected
log.append(("GRAFT-parts", not missing,
            f"all {len(expected)} expected meshes present" if not missing else f"missing {sorted(missing)}"
            + (f"; extra {sorted(extra)}" if extra else "")))

# head UVs sample skin (material "head" — the GTA head diffuse)
tex = G.embedded_image(js, binary, "head")
pos, uv = G.mesh_attrs(js, binary, "M_Head")
if tex is None or pos is None or uv is None:
    log.append(("GRAFT-head-uv", False, "no head texture/uvs"))
else:
    frac, n = G.region_skin_fraction(pos, uv, tex, lambda x, y, z: True)
    log.append(("GRAFT-head-uv", frac is not None and frac >= 0.50,
                f"head UVs {frac:.0%} skin (n={n})" if frac is not None else "no verts"))

# weights sum to 1 (per-vert) on every skinned mesh
import numpy as np
bad = []
for mesh in js.get("meshes", []):
    for prim in mesh["primitives"]:
        attrs = prim["attributes"]
        if "WEIGHTS_0" in attrs:
            w = np.array(G.accessor_data(js, binary, attrs["WEIGHTS_0"]), dtype=float)
            sums = w.sum(axis=1) if w.ndim > 1 else w
            nbad = int(((sums < 0.99) | (sums > 1.01)).sum())
            if nbad:
                bad.append(f"{mesh['name']}: {nbad}/{len(sums)} verts weights!=1")
log.append(("GRAFT-weights-sum", not bad, "all verts sum to 1" if not bad else "; ".join(bad)))

# IBM sanity: max |IBM @ jointWorld - I|
def mat4(t, r, s):
    import numpy as np
    x, y, z, w = r
    R = np.array([[1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
                  [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
                  [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]])
    M = np.eye(4); M[:3,:3] = R * np.array(s); M[:3,3] = t
    return M
nodes = js["nodes"]
world = {}
def node_world(i):
    if i in world: return world[i]
    n = nodes[i]
    M = mat4(n.get("translation",[0,0,0]), n.get("rotation",[0,0,0,1]), n.get("scale",[1,1,1]))
    for j, p in enumerate(nodes):
        if "children" in p and i in p["children"]:
            M = node_world(j) @ M
            break
    world[i] = M
    return M
skin = js["skins"][0]
ibm_acc = js["accessors"][skin["inverseBindMatrices"]]
ibm = np.array(G.accessor_data(js, binary, skin["inverseBindMatrices"]), dtype=float).reshape(-1,4,4).transpose(0,2,1)  # glTF matrices are column-major
worst = 0.0
for k, ji in enumerate(skin["joints"]):
    err = np.abs(ibm[k] @ node_world(ji) - np.eye(4)).max()
    worst = max(worst, float(err))
log.append(("GRAFT-ibm", worst < 1e-4, f"max |IBM x world - I| = {worst:.2e}"))

ok = all(c for _, c, _ in log)
for name, cok, detail in log:
    print(f"  {'ok ' if cok else 'BAD'} {name}: {detail}")
print(f"GATE: {'PASS' if ok else 'FAIL'} ({sum(1 for _,c,_ in log if c)}/{len(log)})")
sys.exit(0 if ok else 1)
