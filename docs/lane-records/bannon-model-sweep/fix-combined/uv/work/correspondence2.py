import sys
sys.path.insert(0, ".")
import numpy as np
import diag_uv as du
import scan_poke as sp
from scipy.spatial import cKDTree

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

L = np.nonzero(side == "L")[0]
R = np.nonzero(side == "R")[0]
# v-constrained matching: match within same v-band (top vs sole of foot)
tree = cKDTree(pos[R] * np.array([-1, 1, 1]))
d, nn = tree.query(pos[L], k=4)
Rmatch = np.full(len(L), -1)
for k in range(len(L)):
    for cand in range(4):
        j = R[nn[k, cand]]
        if abs(uv[L[k], 1] - uv[j, 1]) < 0.05 and d[k, cand] < 0.002:
            Rmatch[k] = j
            break
matched = Rmatch >= 0
print(f"v-constrained matched: {matched.sum()}/{len(L)}; unmatched by part:",
      {p: int(((~matched) & (parts[L] == p)).sum()) for p in ("thigh","shin","foot","toe")})
uL, uR = uv[L[matched], 0], uv[Rmatch[matched], 0]
vL, vR = uv[L[matched], 1], uv[Rmatch[matched], 1]
print(f"matched |vL-vR| max {np.abs(vL-vR).max():.5f}")
mir = np.abs(uL - (1.31312 - uR)) < 0.005
ident = np.abs(uL - uR) < 0.005
print(f"matched pairs: mirror={mir.sum()} identity={ident.sum()} other={(~mir&~ident).sum()}")
pm = parts[L[matched]]
for p in ("thigh", "shin", "foot", "toe"):
    m = pm == p
    if not m.sum(): continue
    s = uL[m] + uR[m]
    dd = uL[m] - uR[m]
    print(f"  {p:6s} n={m.sum():3d} mirror={mir[m].sum():3d} ident={ident[m].sum():3d} other={(~mir[m]&~ident[m]).sum():3d} "
          f"uL+uR med={np.median(s):.4f} std={s.std():.4f} | uL-uR med={np.median(dd):+.4f} std={dd.std():.4f}")
# 'other' matched pairs detail
oth = np.nonzero(matched & ~mir & ~ident)[0] if False else None
idxm = np.nonzero(matched)[0]
othidx = idxm[~mir & ~ident]
print(f"other matched pairs: {len(othidx)}")
for k in othidx[:20]:
    i = L[k]; j = Rmatch[k]
    print(f"  {part(dom[i]):6s} uL={uv[i,0]:.4f} uR={uv[j,0]:.4f} vL={uv[i,1]:.4f} vR={uv[j,1]:.4f} "
          f"y={pos[i,1]:.3f} x={pos[i,0]:+.3f} z={pos[i,2]:+.3f}")
# unmatched verts: where are they?
unm = L[~matched]
print(f"unmatched L verts: {len(unm)}")
for i in unm[:20]:
    print(f"  {part(dom[i]):6s} u={uv[i,0]:.4f} v={uv[i,1]:.4f} y={pos[i,1]:.3f} x={pos[i,0]:+.3f} z={pos[i,2]:+.3f}")
# identity pairs: positions?
ididx = idxm[ident]
print(f"identity pairs: {len(ididx)}; x range [{pos[L[ididx],0].min():+.3f},{pos[L[ididx],0].max():+.3f}] "
      f"y range [{pos[L[ididx],1].min():.3f},{pos[L[ididx],1].max():.3f}]")
