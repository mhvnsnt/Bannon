import sys
sys.path.insert(0, ".")
import numpy as np
import diag_uv as du
import scan_poke as sp
from collections import Counter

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

B, gmatch, gdist, n_repick, clusters, n_flag = du.match_legs(pos, uv, side, "L", "R")
print("clusters:", [round(c,4) for c in clusters], "repicked:", n_repick)
new_uv = uv.copy()
for k, i in enumerate(B):
    if gmatch[k] >= 0:
        new_uv[i, 0] = uv[gmatch[k], 0]
tris = lm["idx"].reshape(-1, 3)
# long edges after remap: which verts are involved?
bad_verts = Counter()
long_tris = []
for ti, t in enumerate(tris):
    if not all(side[v] == "L" for v in t):
        continue
    for a, b in ((0,1),(1,2),(2,0)):
        e = np.linalg.norm(new_uv[t[a]] - new_uv[t[b]])
        if e > 0.05:
            long_tris.append((ti, t))
            bad_verts[t[a]] += 1
            bad_verts[t[b]] += 1
            break
print(f"long-edge tris: {len(long_tris)}; involved verts: {len(bad_verts)}")
print("by part:", Counter(parts[v] for v in bad_verts))
# for the involved verts: their match sum vs clusters, and their u before/after
print("--- worst involved verts ---")
for v, c in bad_verts.most_common(15):
    k = np.nonzero(B == v)[0][0]
    m = gmatch[k]
    print(f" v{v} {parts[v]} cnt={c} pos=({pos[v,0]:+.3f},{pos[v,1]:.3f},{pos[v,2]:+.3f}) "
          f"uv=({uv[v,0]:.4f},{uv[v,1]:.4f}) u'={new_uv[v,0]:.4f} match R{m} "
          f"u={uv[m,0]:.4f} v={uv[m,1]:.4f} sum={uv[v,0]+uv[m,0]:.4f}")
# cluster membership counts
sums = np.array([uv[B[k],0]+uv[gmatch[k],0] for k in range(len(B)) if gmatch[k]>=0])
for cl in clusters:
    m = np.abs(sums-cl) < 0.01
    pp = Counter(parts[B[np.nonzero(gmatch>=0)[0][m]]])
    print(f"cluster {cl:.4f}: {m.sum()} pairs, parts {dict(pp)}")
# what are the 1.1407 and 1.4856 pairs? sample
for cl in (1.1407, 1.4856):
    idx = np.nonzero(np.abs(sums-cl) < 0.01)[0]
    bidx = B[np.nonzero(gmatch>=0)[0][idx]]
    print(f"--- cluster {cl} sample ---")
    for v in bidx[:6]:
        k = np.nonzero(B==v)[0][0]
        print(f"  v{v} {parts[v]} pos=({pos[v,0]:+.3f},{pos[v,1]:.3f},{pos[v,2]:+.3f}) "
              f"uv=({uv[v,0]:.4f},{uv[v,1]:.4f}) match u={uv[gmatch[k],0]:.4f} v={uv[gmatch[k],1]:.4f}")
