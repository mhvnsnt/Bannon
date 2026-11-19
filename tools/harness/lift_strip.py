#!/usr/bin/env python3
"""lift_strip.py OUT.png TITLE LABELS_JSON frame0.png frame1.png ...
Tiles up to 8 evenly spaced frames (4x2) at half size, each captioned with the live model reading taken
at that frame (h = hoist height 0..1, L = load / what the muscles can give, teeter = lean / support polygon)."""
import sys, json
from PIL import Image, ImageDraw
out, title, labels, frames = sys.argv[1], sys.argv[2], json.loads(sys.argv[3]), sys.argv[4:]
if not frames: sys.exit(0)
n = min(8, len(frames)); idx = sorted(set(round(i * (len(frames) - 1) / max(1, n - 1)) for i in range(n)))
ims = [Image.open(frames[i]).convert('RGB') for i in idx]
tw, th = 320, 236   # fixed tiles: crops can differ a few px frame to frame
cols = 4; rows = (len(ims) + cols - 1) // cols
sheet = Image.new('RGB', (cols * tw, rows * th + 28), (12, 12, 12))
d = ImageDraw.Draw(sheet); d.text((8, 8), title.upper() + '  (frames left to right, top to bottom)', fill=(255, 255, 255))
for j, (i, im) in enumerate(zip(idx, ims)):
    x, y = (j % cols) * tw, 28 + (j // cols) * th
    sheet.paste(im.resize((tw, th)), (x, y))
    lab = '#%d  %s' % (i, labels[i] if i < len(labels) else '')
    d.rectangle([x, y, x + tw, y + 16], fill=(0, 0, 0)); d.text((x + 4, y + 3), lab, fill=(255, 230, 0))
sheet.save(out)
