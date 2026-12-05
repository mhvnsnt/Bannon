import sys
sys.path.insert(0, ".")
import numpy as np
import diag_uv as du
import scan_poke as sp
from collections import Counter

js, blob = sp.read_glb("/tmp/ref10.glb")
lm = du.leg_masks(js, blob)
pos, uv, side, names, dom = lm["pos"], lm["uv"], lm["side"], lm["names"], lm["dom_joint"]
tex, _, _ = du.extract_body_texture(js, blob)
rgb = np.asarray(tex)
stripe, skin = du.classify_texels(rgb)
h, w = stripe.shape
# per-vertex sampling: what does each M_Body vertex sample?
px = np.clip((uv[:, 0] * w).astype(int), 0, w - 1)
py = np.clip((uv[:, 1] * h).astype(int), 0, h - 1)
v_stripe = stripe[py, px]
v_skin = skin[py, px]
# bad-side (x>0), below hip (y<1.02), sampling skin, NOT in leg set
bad_side_x = pos[:, 0] > 0.02
low = pos[:, 1] < 1.02
strag = bad_side_x & low & v_skin & (side != "L")
print(f"stragglers (x>0, y<1.02, sample skin, not leg-L): {strag.sum()}")
print("their dominant joints:", Counter(names[j] for j in dom[strag]))
for v in np.nonzero(strag)[0]:
    print(f"  v{v} {names[dom[v]]} pos=({pos[v,0]:+.3f},{pos[v,1]:.3f},{pos[v,2]:+.3f}) uv=({uv[v,0]:.4f},{uv[v,1]:.4f})")
# same check on the GOOD side (x<0): verts sampling skin below hip, not leg-R
good_strag = (pos[:, 0] < -0.02) & low & v_skin & (side != "R")
print(f"\ngood-side skin-samplers (x<0, y<1.02, skin, not leg-R): {good_strag.sum()}")
print("their dominant joints:", Counter(names[j] for j in dom[good_strag]))
# all dominant joints for y<1.02 verts, per side
print("\ndom joints y<1.02, x>0.02:", Counter(names[j] for j in dom[low & bad_side_x]).most_common())
print("dom joints y<1.02, x<-0.02:", Counter(names[j] for j in dom[low & (pos[:,0]<-0.02)]).most_common())
# kneecap verts: H_Kn_* — their UVs per side
kn = np.array(["H_Kn_" in names[j] for j in dom])
print(f"\nH_Kn verts: {kn.sum()}")
for sgn, lbl in ((1, "x>0"), (-1, "x<0")):
    m = kn & (np.sign(pos[:, 0]) == sgn)
    print(f"  {lbl}: n={m.sum()} u=[{uv[m,0].min():.4f},{uv[m,0].max():.4f}] "
          f"skin-sampling={int((v_skin & m).sum())} y=[{pos[m,1].min():.3f},{pos[m,1].max():.3f}]")
# J_Hips verts below hip: UVs per side
jh = np.array([names[j] == "J_Hips" for j in dom]) & low
print(f"\nJ_Hips verts y<1.02: {jh.sum()}")
for sgn, lbl in ((1, "x>0"), (-1, "x<0")):
    m = jh & (np.sign(pos[:, 0]) == sgn)
    if not m.sum(): continue
    print(f"  {lbl}: n={m.sum()} u=[{uv[m,0].min():.4f},{uv[m,0].max():.4f}] mean={uv[m,0].mean():.4f} "
          f"skin-sampling={int((v_skin & m).sum())} y=[{pos[m,1].min():.3f},{pos[m,1].max():.3f}]")
# center verts |x|<0.02 below hip
cen = low & (np.abs(pos[:, 0]) <= 0.02)
print(f"\ncenter verts |x|<=0.02 y<1.02: {cen.sum()}, joints: {Counter(names[j] for j in dom[cen]).most_common(6)}")
print(f"  skin-sampling: {int((v_skin & cen).sum())}, u range [{uv[cen,0].min():.4f},{uv[cen,0].max():.4f}]")
