#!/usr/bin/env python3
"""QC gate renders: flag any PNG that is black, empty, or all-background.

A good render has a subject (non-background pixels) and variance. The
background is dark grey (~0.07,0.07,0.09). Report per-file: size,
non-bg pixel fraction, std. FLAG if non-bg fraction < 2% or std < 5.
Usage: check_renders.py [dir] (default renders_gate next to this script)
"""
import glob, os, sys
from PIL import Image
import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
d = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, 'renders_gate')
files = sorted(glob.glob(os.path.join(d, '*.png')))
print(f'{len(files)} PNGs in {d}')
bad = []
for f in files:
    im = np.asarray(Image.open(f).convert('RGB'), dtype=float) / 255.0
    # background: dark grey, all channels < 0.16 and close together
    bg = (im.max(axis=2) < 0.16)
    nonbg = 1.0 - bg.mean()
    std = im.std()
    flag = nonbg < 0.02 or std < 5 / 255.0
    if flag:
        bad.append((os.path.basename(f), nonbg, std))
    print(f"{'FLAG' if flag else 'ok  '} {os.path.basename(f):45s} "
          f"nonbg={nonbg:.3f} std={std:.4f} {os.path.getsize(f)//1024}KB")
print(f'FLAGGED: {len(bad)}')
for b in bad:
    print('  ', b)
