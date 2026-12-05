import sys
sys.path.insert(0, ".")
import numpy as np
import diag_uv as du
import scan_poke as sp

js, blob = sp.read_glb("/tmp/ref10.glb")
lm = du.leg_masks(js, blob)
pos, uv, side, names, dom = lm["pos"], lm["uv"], lm["side"], lm["names"], lm["dom_joint"]
def part(j):
    n = names[j]
    if "H_Hip_" in n: return "thigh"
    if "Knee" in n and "H_Kn" not in n: return "shin"
    if "H_Kn" in n: return "kneecap?"
    if "J_Foot_" in n or "H_Foot_" in n: return "foot"
    if "Toe" in n: return "toe"
    return "other:" + n
for sd in ("L", "R"):
    print(f"--- leg {sd} ---")
    for p in ("thigh", "shin", "foot", "toe"):
        m = (side == sd) & np.array([part(j) == p for j in dom])
        if not m.sum(): continue
        u, v = uv[m, 0], uv[m, 1]
        print(f"  {p:7s} n={m.sum():4d} u=[{u.min():.4f},{u.max():.4f}] mean={u.mean():.4f} "
              f"v=[{v.min():.4f},{v.max():.4f}] y=[{pos[m,1].min():.3f},{pos[m,1].max():.3f}]")
# mirror check per part: axis from min/max symmetry
print("--- per-part mirror axis (bad=L) ---")
for p in ("thigh", "shin", "foot", "toe"):
    mm = {}
    for sd in ("L", "R"):
        m = (side == sd) & np.array([part(j) == p for j in dom])
        mm[sd] = (uv[m, 0].min(), uv[m, 0].max(), uv[m, 0].mean()) if m.sum() else None
    if mm["L"] and mm["R"]:
        a1 = (mm["L"][0] + mm["R"][1]) / 2
        a2 = (mm["L"][1] + mm["R"][0]) / 2
        a3 = (mm["L"][2] + mm["R"][2]) / 2
        print(f"  {p:7s} minmax_a={a1:.4f} minmax_b={a2:.4f} centroid={a3:.4f}")
