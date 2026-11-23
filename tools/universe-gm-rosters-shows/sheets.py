import os, glob
from PIL import Image
base = os.path.expanduser("~/workspace/bannon-universe-gm-rosters-shows/images")
# sheet 1: all 24 logos, 6 cols x 4 rows at 256px, on dark bg
logos = sorted(glob.glob(base+"/**/*-logo-512x512.png", recursive=True))
sheet = Image.new("RGB", (6*256, 4*256), (24,24,24))
for i, f in enumerate(logos):
    im = Image.open(f).convert("RGBA").resize((256,256))
    sheet.paste(im, ((i%6)*256, (i//6)*256), im)
sheet.save(base+"/contact-sheet-logos.png")
# sheet 2: all 24 show images, 4 cols x 6 rows at 512x256
shows = sorted(glob.glob(base+"/**/*-show-image-1024x512.png", recursive=True))
sheet2 = Image.new("RGB", (4*512, 6*256), (24,24,24))
for i, f in enumerate(shows):
    im = Image.open(f).convert("RGB").resize((512,256))
    sheet2.paste(im, ((i%4)*512, (i//4)*256))
sheet2.save(base+"/contact-sheet-show-images.png")
# sheet 3: all 24 wordmarks, 2 cols x 12 rows at 1024x256
wms = sorted(glob.glob(base+"/**/*-wordmark-2048x512.png", recursive=True))
sheet3 = Image.new("RGB", (2*1024, 12*256), (24,24,24))
for i, f in enumerate(wms):
    im = Image.open(f).convert("RGB").resize((1024,256))
    sheet3.paste(im, ((i%2)*1024, (i//2)*256))
sheet3.save(base+"/contact-sheet-wordmarks.png")
print("sheets done", len(logos), len(shows), len(wms))
