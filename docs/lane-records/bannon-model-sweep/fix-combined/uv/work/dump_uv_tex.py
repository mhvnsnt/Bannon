import sys
sys.path.insert(0, ".")
import numpy as np
from PIL import Image
import diag_uv as du
import scan_poke as sp

js, blob = sp.read_glb("/tmp/ref10.glb")
tex, sha, _ = du.extract_body_texture(js, blob)
tex.save("/tmp/ref10_bodytex.png")
print("texture saved", tex.size)
rgb = np.asarray(tex)
stripe, skin = du.classify_texels(rgb)
# classification map image: stripe=white, skin=brown, other=black
cls = np.zeros((*stripe.shape, 3), dtype=np.uint8)
cls[stripe] = (255, 255, 255)
cls[skin] = (180, 120, 70)
Image.fromarray(cls).save("/tmp/ref10_texclass.png")
print("class map saved; stripe frac %.3f skin frac %.3f" % (stripe.mean(), skin.mean()))

lm = du.leg_masks(js, blob)
pos, uv, side = lm["pos"], lm["uv"], lm["side"]
# dominant joint histogram for low verts
names = lm["names"]
from collections import Counter
low = pos[:, 1] < 1.0
print("verts y<1.0:", int(low.sum()), "of", len(pos))
print("dom joints y<1.0:", Counter(names[j] for j in lm["dom_joint"][low]).most_common(12))
print("dom joints y in [0.5,1.0):", Counter(names[j] for j in lm["dom_joint"][(pos[:,1]>=0.5)&(pos[:,1]<1.0)]).most_common(12))
print("dom joints y<0.5:", Counter(names[j] for j in lm["dom_joint"][pos[:,1]<0.5]).most_common(12))
# UV scatter plot over the texture
W, H = 1024, 1024
sc = tex.resize((W, H)).convert("RGB")
px = sc.load()
import random
random.seed(0)
# draw all leg verts
for sd, col in (("L", (255, 0, 0)), ("R", (0, 0, 255))):
    m = side == sd
    for (u, v) in uv[m]:
        x, y = int(u * (W-1)), int(v * (H-1))
        for dx in (-1, 0, 1):
            for dy in (-1, 0, 1):
                xx, yy = x+dx, y+dy
                if 0 <= xx < W and 0 <= yy < H:
                    px[xx, yy] = col
sc.save("/tmp/ref10_uvscatter.png")
print("scatter saved")
# per-leg u histogram
for sd in ("L", "R"):
    m = side == sd
    hist, _ = np.histogram(uv[m, 0], bins=10, range=(0, 1))
    print(f"leg {sd} u-hist (0.1 bins):", hist.tolist())
# what do LOW verts (y<1.0) sample, split by x sign (S2's method)?
idx = lm["idx"]
for sgn, lbl in ((1, "x>0"), (-1, "x<0")):
    m = low & (np.sign(pos[:, 0]) == sgn)
    # triangles with all verts in m
    tris = idx.reshape(-1, 3)
    tm = np.array([all(m[t]) for t in tris])
    cuv = uv[tris[tm]].mean(axis=1)
    a, b, c = pos[tris[tm, 0]], pos[tris[tm, 1]], pos[tris[tm, 2]]
    area = 0.5 * np.linalg.norm(np.cross(b - a, c - a), axis=1)
    h, w = stripe.shape
    px2 = np.clip((cuv[:, 0]*w).astype(int), 0, w-1)
    py2 = np.clip((cuv[:, 1]*h).astype(int), 0, h-1)
    tot = area.sum()
    print(f"{lbl} low-y tris: stripe={area[stripe[py2,px2]].sum()/tot:.3f} skin={area[skin[py2,px2]].sum()/tot:.3f} n={tm.sum()}")
