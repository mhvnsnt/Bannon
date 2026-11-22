"""Build a labelled contact sheet from the textured front renders.
Usage: python3 contact_sheet.py  (runs after the batch render finishes)
Output: renders/contact-sheet-all31.png (7 cols x 5 rows) + renders/contact-sheet-23.png (23 primaries only).
"""
import os
from PIL import Image, ImageDraw, ImageFont

WORK = os.path.expanduser("~/workspace/joemashups-wireup")
RENDERS = os.path.join(WORK, "renders")
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

# (render file, label) in Mars's priority order. The 23 primaries first.
# Orton's primary is the SES_HEAD Retro (Drake Vane's default); Rated RKO is
# a later attire now.
ORDER = [
    ("pac_26_default_front.png", "PAC '26"),
    ("pac_nxt_neville_front.png", "Neville NXT"),
    ("test_default_front.png", "Test"),
    ("randy_orton_retro_front.png", "Orton Retro (Drake Vane)"),
    ("edge_rated_rko_front.png", "Edge Rated RKO"),
    ("big_e_nxt_front.png", "Big E NXT"),
    ("el_grande_americano_default_front.png", "El Grande Americano"),
    ("kelly_kelly_default_front.png", "Kelly Kelly"),
    ("bron_breakker_backlash_front.png", "Bron Breakker"),
    ("torrie_wilson_default_front.png", "Torrie Wilson"),
    ("nic_nemeth_2026_front.png", "Nic Nemeth '26"),
    ("roman_reigns_joemashups_front.png", "Roman Reigns"),
    ("cm_punk_joemashups_front.png", "CM Punk"),
    ("kendal_grey_default_front.png", "Kendal Grey"),
    ("austin_theory_vision_front.png", "Austin Theory Vision"),
    ("logan_paul_vision_front.png", "Logan Paul Vision"),
    ("john_cena_snme_front.png", "John Cena SNME"),
    ("roman_reigns_wm42_front.png", "Roman WM42"),
    ("cm_punk_wm42_front.png", "CM Punk WM42"),
    ("rusev_wm42_front.png", "Rusev WM42"),
    ("ishowspeed_wm42_front.png", "IShowSpeed WM42"),
    ("finn_balor_2026_front.png", "Finn Balor '26"),
    ("randy_orton_wm42_front.png", "Orton WM42"),
]
EXTRAS = [
    ("pac_26_outfit_front.png", "PAC extra outfit"),
    ("big_e_outfit_front.png", "Big E extra outfit"),
    ("bron_breakker_outfit_front.png", "Bron extra outfit"),
    ("kendal_grey_outfit_front.png", "Kendal extra outfit"),
    ("randy_orton_rated_rko_front.png", "Orton Rated RKO"),
    ("randy_orton_retro_tee_front.png", "Orton Retro Tee"),
    ("randy_orton_retro_polo_front.png", "Orton Retro Polo"),
    ("cena_towel_prop_front.png", "Cena towel (prop)"),
]


def sheet(items, cols, out_path, thumb=(240, 320), label_h=28):
    rows = (len(items) + cols - 1) // cols
    W = cols * thumb[0]
    H = rows * (thumb[1] + label_h)
    canvas = Image.new("RGB", (W, H), (24, 24, 32))
    draw = ImageDraw.Draw(canvas)
    try:
        font = ImageFont.truetype(FONT, 17)
    except OSError:
        font = ImageFont.load_default()
    missing = []
    for i, (fn, label) in enumerate(items):
        x = (i % cols) * thumb[0]
        y = (i // cols) * (thumb[1] + label_h)
        p = os.path.join(RENDERS, fn)
        if not os.path.exists(p):
            missing.append(fn)
            draw.text((x + 8, y + thumb[1] // 2), "MISSING", fill=(255, 80, 80),
                      font=font)
        else:
            im = Image.open(p).convert("RGB").resize(thumb, Image.LANCZOS)
            canvas.paste(im, (x, y))
        draw.text((x + 8, y + thumb[1] + 5), label, fill=(235, 235, 235),
                  font=font)
    canvas.save(out_path)
    print(f"wrote {out_path} ({W}x{H}, {len(items)} cells, missing: {missing or 'none'})")


if __name__ == "__main__":
    sheet(ORDER, 6, os.path.join(RENDERS, "contact-sheet-23.png"))
    sheet(ORDER + EXTRAS, 7, os.path.join(RENDERS, "contact-sheet-all31.png"))
