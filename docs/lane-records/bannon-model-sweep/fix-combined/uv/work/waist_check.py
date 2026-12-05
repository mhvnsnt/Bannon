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
px = np.clip((uv[:, 0] * w).astype(int), 0, w - 1)
py = np.clip((uv[:, 1] * h).astype(int), 0, h - 1)
v_skin = skin[py, px]
v_stripe = stripe[py, px]
print("--- M_Body verts by y band: skin-sampling counts per side ---")
for lo, hi in ((0.95, 1.02), (1.02, 1.08), (1.08, 1.15), (1.15, 1.30)):
    m = (pos[:, 1] >= lo) & (pos[:, 1] < hi)
    for sgn, lbl in ((1, "x>0"), (-1, "x<0")):
        mm = m & (np.sign(pos[:, 0]) == sgn)
        print(f"  y[{lo},{hi}) {lbl}: n={mm.sum():4d} skin={int((v_skin&mm).sum()):3d} "
              f"stripe={int((v_stripe&mm).sum()):3d} joints={Counter(names[j] for j in dom[mm]).most_common(3)}")
print("--- bad-side skin-sampling verts y in [1.02, 1.15) ---")
m = (pos[:, 1] >= 1.02) & (pos[:, 1] < 1.15) & (pos[:, 0] > 0.02) & v_skin
print(f"count: {m.sum()}")
for v in np.nonzero(m)[0][:20]:
    print(f"  v{v} {names[dom[v]]} pos=({pos[v,0]:+.3f},{pos[v,1]:.3f},{pos[v,2]:+.3f}) uv=({uv[v,0]:.4f},{uv[v,1]:.4f})")
print("--- center skin-sampling verts (|x|<=0.02, y<1.02) ---")
m = (np.abs(pos[:, 0]) <= 0.02) & (pos[:, 1] < 1.02) & v_skin
for v in np.nonzero(m)[0]:
    print(f"  v{v} {names[dom[v]]} pos=({pos[v,0]:+.4f},{pos[v,1]:.3f},{pos[v,2]:+.3f}) uv=({uv[v,0]:.4f},{uv[v,1]:.4f}) side={side[v]}")
print("--- J_Hips verts y in [1.013, 1.10]: UVs ---")
m = np.array([names[j] == "J_Hips" for j in dom]) & (pos[:, 1] >= 1.013) & (pos[:, 1] < 1.10)
print(f"count: {m.sum()}, u=[{uv[m,0].min():.4f},{uv[m,0].max():.4f}] v=[{uv[m,1].min():.4f},{uv[m,1].max():.4f}] skin={int((v_skin&m).sum())}")
