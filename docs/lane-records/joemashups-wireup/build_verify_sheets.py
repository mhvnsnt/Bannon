#!/usr/bin/env python3
"""Build verification contact sheets from renders/ front PNGs.

Groups of 6 (2 cols x 3 rows) at 768x1024 each -> 1536x3072 sheets,
plus one index listing. Used for the eyes-on per-model verification
against the source textures (diag/verify-textures/) and the SES_HEAD
in-archive screenshots.
"""
import glob, os
from PIL import Image, ImageDraw, ImageFont

WORK = os.path.expanduser("~/workspace/joemashups-wireup")
REND = os.path.join(WORK, "renders")
OUT = os.path.join(WORK, "diag", "verify-sheets")
os.makedirs(OUT, exist_ok=True)

files = sorted(glob.glob(os.path.join(REND, "*_front.png")))
# skip the towel prop (not a wrestler) from the model sheets
files = [f for f in files if "cena_towel_prop" not in f]
print(f"{len(files)} renders")
try:
    font = ImageFont.truetype(
        "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 28)
except Exception:
    font = ImageFont.load_default()

COLS, ROWS = 2, 3
PER = COLS * ROWS
W, H = 768, 1024
LABEL = 44
for si in range(0, len(files), PER):
    batch = files[si:si+PER]
    sheet = Image.new("RGB", (COLS*W, ROWS*(H+LABEL)), (30, 30, 34))
    d = ImageDraw.Draw(sheet)
    for i, f in enumerate(batch):
        im = Image.open(f)
        x, y = (i % COLS)*W, (i // COLS)*(H+LABEL)
        sheet.paste(im, (x, y+LABEL))
        name = os.path.basename(f).replace("_front.png", "")
        d.text((x+12, y+8), name, fill=(255, 220, 100), font=font)
    out = os.path.join(OUT, f"verify_sheet_{si//PER+1:02d}.png")
    sheet.save(out)
    print("wrote", out, [os.path.basename(f) for f in batch])
print("DONE")
