"""Build side-by-side sheets: Mars's concept art vs the customized render vs
the base (before). Used in the PR body + the report.

Usage: python3 montage.py
Outputs: renders/customized/classic_sidebyside.png,
         renders/customized/alternate_sidebyside.png
"""
import os

from PIL import Image, ImageDraw, ImageFont

WORK = os.path.dirname(os.path.abspath(__file__))
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"


def sheet(panels, out_path, panel_h=1000, label_h=54):
    """panels: [(image_path, label), ...] — scaled to panel_h, laid out
    left-to-right with a label bar on top of each."""
    font = ImageFont.truetype(FONT, 30)
    small = ImageFont.truetype(FONT, 22)
    imgs = []
    total_w = 0
    for path, label in panels:
        im = Image.open(path).convert("RGB")
        w = int(im.size[0] * panel_h / im.size[1])
        imgs.append((im.resize((w, panel_h), Image.LANCZOS), label, w))
        total_w += w + 12
    total_w += 12
    canvas = Image.new("RGB", (total_w, panel_h + label_h + 24), (24, 24, 28))
    d = ImageDraw.Draw(canvas)
    x = 12
    for im, label, w in imgs:
        d.text((x + 8, 12), label, font=font, fill=(255, 220, 90))
        canvas.paste(im, (x, label_h + 12))
        x += w + 12
    canvas.save(out_path, quality=92)
    print(f"wrote {out_path} ({canvas.size[0]}x{canvas.size[1]})")


def main():
    art = "/home/hatch/workspace/bannon-mangle-concepts"
    ren = os.path.join(WORK, "renders", "customized")
    base = os.path.join(WORK, "renders", "base")
    sheet([
        (os.path.join(art, "cactus_jack_classic_apose.webp"), "MARS'S ART"),
        (os.path.join(ren, "cactus_jack_classic_front.png"), "CLASSIC — AFTER"),
        (os.path.join(base, "cactus_jack_nowayout_front.png"), "BASE — BEFORE"),
    ], os.path.join(ren, "classic_sidebyside.png"))
    sheet([
        (os.path.join(art, "cactus_jack_alternate_apose.webp"), "MARS'S ART"),
        (os.path.join(ren, "cactus_jack_alternate_front.png"), "ALTERNATE — AFTER"),
        (os.path.join(base, "cactus_jack_nowayout_front.png"), "BASE — BEFORE"),
    ], os.path.join(ren, "alternate_sidebyside.png"))
    print("MONTAGE DONE")


if __name__ == "__main__":
    main()
