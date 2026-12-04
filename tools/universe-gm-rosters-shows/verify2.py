import os, glob
from PIL import Image
import re
import numpy as np

base = os.path.expanduser("~/workspace/bannon-universe-gm-rosters-shows/images")
expect = {"logo-512x512": (512,512), "wordmark-2048x512": (2048,512), "show-image-1024x512": (1024,512)}
# canon accent per file stem
accents = {"bannon":"#ff7a1a","buc":"#ffcf33","awe":"#ffcc33","jpcw":"#33ccff","nwc":"#22ff88",
 "lucha":"#e67e22","rising":"#ff3b3b","maple":"#16a085","irondojo":"#8895a5","sandlot":"#b8862f",
 "octagon":"#11cfff","legacy":"#b8912f","netfed":"#2980f0","proving":"#7f8c8d","stickup":"#ff2222",
 "hollywood":"#d4af37","shinobi":"#39ff14",
 "monday-night-nwc":"#7a3ad0","wednesday-night-slaughterhouse":"#ff2222","friday-night-jpcw":"#2c3e78",
 "saturday-night-level-99":"#39ff14","sunday-night-core-unlocked":"#ffcf33",
 "monday-night-iron":"#8895a5","wednesday-night-vogue":"#d4af37"}
def hx(h):
    h=h.lstrip("#"); return np.array([int(h[i:i+2],16) for i in (0,2,4)], float)
fails=[]
files=sorted(f for f in glob.glob(base+"/**/*.png", recursive=True) if "contact-sheet" not in f)
print("files:", len(files))
for f in files:
    im=Image.open(f)
    kind=next(k for k in expect if k in f)
    bn=os.path.basename(f)
    stem=re.sub(r"-(logo-512x512|wordmark-2048x512|show-image-1024x512)\.png$","",bn)
    acc=hx(accents[stem])
    a=np.asarray(im.convert("RGBA")).astype(float)
    opaque=a[...,3]>10
    frac=opaque.mean()
    rgb=a[...,:3][opaque]
    std=rgb.std()
    # accent presence: pixels within 40 of canon accent (bars/ring/tagline)
    dist=np.abs(rgb-acc).max(axis=1)
    acc_frac=(dist<45).mean()
    # saturated-pixel presence (gradient tint / accent bars)
    spread=(rgb.max(axis=1)-rgb.min(axis=1))
    sat_frac=(spread>25).mean()
    ok = im.size==expect[kind] and frac>0.05 and std>15 and acc_frac>0.005 and sat_frac>0.01
    if not ok: fails.append((f, im.size, round(float(frac),3), round(float(std),1), round(float(acc_frac),4), round(float(sat_frac),3)))
    print(("OK  " if ok else "FAIL"), os.path.relpath(f,base), im.size, im.mode,
          f"opaque={frac:.2f} std={std:.1f} accent={acc_frac:.3f} sat={sat_frac:.3f}")
print("FAILS:", len(fails))
for x in fails: print(x)
