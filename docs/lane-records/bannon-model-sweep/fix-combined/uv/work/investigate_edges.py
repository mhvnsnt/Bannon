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
    if "H_Kn" in n: return "kneecap"
    if "J_Foot_" in n or "H_Foot_" in n: return "foot"
    if "Toe" in n: return "toe"
    return "other"
parts = np.array([part(j) for j in dom])

B, gmatch, gdist = du.match_legs(pos, uv, side, "L", "R")
new_uv = uv.copy()
for k, i in enumerate(B):
    if gmatch[k] >= 0:
        new_uv[i, 0] = uv[gmatch[k], 0]
# find long edges after remap on bad leg
tris = lm["idx"].reshape(-1, 3)
long_tris = []
for ti, t in enumerate(tris):
    if not all(side[v] == "L" for v in t):
        continue
    for a, b in ((0,1),(1,2),(2,0)):
        e = np.linalg.norm(new_uv[t[a]] - new_uv[t[b]])
        if e > 0.05:
            long_tris.append((ti, t, a, b, e))
            break
print(f"long-edge bad-leg triangles after remap: {len(long_tris)}")
from collections import Counter
print(Counter(parts[tris[ti][0]] for ti,_,_,_,_ in long_tris))
# detail the first few
for ti, t, a, b, e in long_tris[:12]:
    print(f" tri {ti} part={parts[t[0]]}: verts:")
    for v in t:
        k = np.nonzero(B == v)[0]
        m = gmatch[k[0]] if len(k) else -1
        print(f"   v{v} {parts[v]} pos=({pos[v,0]:+.3f},{pos[v,1]:.3f},{pos[v,2]:+.3f}) "
              f"uv=({uv[v,0]:.4f},{uv[v,1]:.4f}) -> u'={new_uv[v,0]:.4f} "
              f"(match R{v if m<0 else m} u={uv[m,0] if m>=0 else float('nan'):.4f})")
# R duplicates near a seam position: L vert at (0.006, 0.898, 0.030)
print("--- R verts within 3mm of mirrored seam pos (-0.006, 0.898, 0.030) ---")
target = np.array([-0.006, 0.898, 0.030])
d = np.linalg.norm(pos - target, axis=1)
for v in np.nonzero(d < 0.003)[0]:
    print(f"  R? v{v} side={side[v]} part={parts[v]} pos=({pos[v,0]:+.4f},{pos[v,1]:.4f},{pos[v,2]:+.4f}) "
          f"uv=({uv[v,0]:.4f},{uv[v,1]:.4f}) d={d[v]*1000:.2f}mm")
# toe uL vs uR relationship
print("--- toe matched pairs: uL, uR, uL+uR ---")
tm = [(B[k], gmatch[k]) for k in range(len(B)) if gmatch[k] >= 0 and parts[B[k]] == "toe"]
sums = np.array([uv[i,0]+uv[j,0] for i,j in tm])
print(f"toe n={len(tm)} uL+uR: min {sums.min():.4f} p25 {np.percentile(sums,25):.4f} "
      f"med {np.median(sums):.4f} p75 {np.percentile(sums,75):.4f} max {sums.max():.4f}")
# histogram of sums
hist, edges = np.histogram(sums, bins=8, range=(1.0, 1.7))
print("toe sum hist:", list(zip(np.round(edges[:-1],2), hist)))
# foot-top pairs sums
fm = [(B[k], gmatch[k]) for k in range(len(B)) if gmatch[k] >= 0 and parts[B[k]] == "foot" and uv[B[k],1] < 0.5]
sumsf = np.array([uv[i,0]+uv[j,0] for i,j in fm])
print(f"foot-top n={len(fm)} uL+uR: med {np.median(sumsf):.4f} std {sumsf.std():.4f} "
      f"min {sumsf.min():.4f} max {sumsf.max():.4f}")
