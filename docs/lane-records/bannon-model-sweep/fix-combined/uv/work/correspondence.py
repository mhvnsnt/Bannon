import sys
sys.path.insert(0, ".")
import numpy as np
import diag_uv as du
import scan_poke as sp
from scipy.spatial import cKDTree

js, blob = sp.read_glb("/tmp/ref10.glb")
lm = du.leg_masks(js, blob)
pos, uv, side, names, dom = lm["pos"], lm["uv"], lm["side"], lm["names"], lm["dom_joint"]
L = np.nonzero(side == "L")[0]
R = np.nonzero(side == "R")[0]
# mirror R positions about x=0 and match to L positions
tree = cKDTree(pos[R] * np.array([-1, 1, 1]))
d, nn = tree.query(pos[L])
print(f"matched {len(L)} L verts to R verts: median dist {np.median(d)*1000:.3f}mm, "
      f"max {d.max()*1000:.3f}mm, >1mm: {(d>0.001).sum()}")
Rmatch = R[nn]
# u relationship: u_L vs u_R for matched pairs
uL, uR = uv[L, 0], uv[Rmatch, 0]
vL, vR = uv[L, 1], uv[Rmatch, 1]
print(f"v: |vL-vR| median {np.median(np.abs(vL-vR)):.5f} max {np.abs(vL-vR).max():.5f}")
# classify pairs: mirror (uL ~ 1.313-uR) vs identity (uL ~ uR) vs other
mir = np.abs(uL - (1.313 - uR)) < 0.01
ident = np.abs(uL - uR) < 0.01
print(f"mirror(1.313-u): {mir.sum()}  identity: {ident.sum()}  other: {(~mir & ~ident).sum()}")
# where are the 'other' pairs? by part and position
def part(j):
    n = names[j]
    if "H_Hip_" in n: return "thigh"
    if "Knee" in n and "H_Kn" not in n: return "shin"
    if "H_Kn" in n: return "kneecap"
    if "J_Foot_" in n or "H_Foot_" in n: return "foot"
    if "Toe" in n: return "toe"
    return "other"
from collections import Counter
print("other pairs by part:", Counter(part(dom[i]) for i in L[~mir & ~ident]))
print("mirror pairs by part:", Counter(part(dom[i]) for i in L[mir]))
print("identity pairs by part:", Counter(part(dom[i]) for i in L[ident]))
# sample of 'other' pairs: uL, uR, part, y
oth = np.nonzero(~mir & ~ident)[0][:15]
for k in oth:
    i = L[k]
    print(f"  other: uL={uv[i,0]:.4f} uR={uv[Rmatch[k],0]:.4f} vL={uv[i,1]:.4f} vR={uv[Rmatch[k],1]:.4f} part={part(dom[i])} y={pos[i,1]:.3f} z={pos[i,2]:+.3f} x={pos[i,0]:+.3f}")
# identity pairs: where? u range, part, y range
if ident.sum():
    ii = L[ident]
    print(f"identity pairs: u range [{uv[ii,0].min():.4f},{uv[ii,0].max():.4f}] y range [{pos[ii,1].min():.3f},{pos[ii,1].max():.3f}]")
    print("  identity u-hist:", np.histogram(uv[ii,0], bins=5, range=(0.4,0.9))[0].tolist())
# mirror pairs u range
mm = L[mir]
print(f"mirror pairs: uL range [{uv[mm,0].min():.4f},{uv[mm,0].max():.4f}]")
# check: is the mirror exact? residual distribution for mirror pairs
res = uL[mir] - (1.313 - uR[mir])
print(f"mirror residual: median {np.median(res):.5f} p5 {np.percentile(res,5):.5f} p95 {np.percentile(res,95):.5f}")
# best-fit axis from mirror pairs: uL + uR = 2*axis
s = uL[mir] + uR[mir]
print(f"uL+uR for mirror pairs: median {np.median(s):.5f} -> axis {np.median(s)/2:.5f}, std {s.std():.5f}")
