import os, glob
from PIL import Image, ImageStat
import numpy as np

base = os.path.expanduser("~/workspace/bannon-universe-gm-rosters-shows/images")
expect = {"logo-512x512": (512,512), "wordmark-2048x512": (2048,512), "show-image-1024x512": (1024,512)}
fails = []
files = sorted(glob.glob(base+"/**/*.png", recursive=True))
files = [f for f in files if "contact-sheet" not in f]
print(f"files: {len(files)}")
for f in files:
    im = Image.open(f)
    kind = next(k for k in expect if k in f)
    ok_size = im.size == expect[kind]
    a = np.asarray(im.convert("RGBA")).astype(float)
    alpha = a[...,3]
    opaque = alpha > 10
    frac = opaque.mean()
    rgb = a[...,:3][opaque] if frac>0 else a[...,:3].reshape(-1,3)
    std = rgb.std() if len(rgb) else 0
    # saturation: max channel spread on opaque pixels
    spread = (rgb.max(axis=1)-rgb.min(axis=1)).mean() if len(rgb) else 0
    # grey check: fraction of opaque pixels that are near-grey AND image overall
    status = "OK" if (ok_size and frac>0.05 and std>15 and spread>8) else "FAIL"
    if status=="FAIL": fails.append((f, im.size, im.mode, round(float(frac),3), round(float(std),1), round(float(spread),1)))
    print(f"{status} {os.path.relpath(f, base)} {im.size} {im.mode} opaque={frac:.2f} std={std:.1f} spread={spread:.1f}")
print("FAILS:", len(fails))
for x in fails: print(x)
