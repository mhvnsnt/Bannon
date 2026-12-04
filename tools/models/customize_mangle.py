"""Build Cactus classic + alternate GLBs from the nowayout base by retexturing.

The base already carries the real 2K parts: flannel jacket + WANTED DEAD tee.
Classic changes tights -> ripped blue jeans + shoes -> brown work boots +
wristbands -> black leather. Alternate changes jacket -> black studded vest,
tops -> Icon Mangle skull tee (from Mars's art), tights -> black chained pants,
shoes -> black boots + barbed wire on one boot, wristbands -> spiked bands.

Texture work uses the ORIGINAL texture as a shading template (luminance
remap) so seams/pockets/wrinkles survive; details are painted in the existing
UV layout. Custom graphics come from Mars's own concept art.

Usage: python3 customize.py
Outputs: customized/cactus_jack_classic.glb, customized/cactus_jack_alternate.glb
"""
import json
import math
import os
import random
import struct

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

WORK = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.join(WORK, "base", "cactus_jack_nowayout.glb")
ART_ALT = "/home/hatch/workspace/bannon-mangle-concepts/cactus_jack_alternate_apose.webp"
OUT_DIR = os.path.join(WORK, "customized")
TEX_DIR = os.path.join(WORK, "customized", "textures")
os.makedirs(OUT_DIR, exist_ok=True)
os.makedirs(TEX_DIR, exist_ok=True)
random.seed(11)
np.random.seed(11)


# ---------------------------------------------------------------- GLB io

def load_glb(path):
    data = open(path, "rb").read()
    jlen = struct.unpack("<I", data[12:16])[0]
    j = json.loads(data[20:20 + jlen])
    bin_off = 20 + jlen
    blen = struct.unpack("<I", data[bin_off:bin_off + 4])[0]
    old_bin = data[bin_off + 8:bin_off + 8 + blen]
    return j, old_bin


def extract_images(j, old_bin):
    """Return {image_index: PIL Image} for embedded images."""
    out = {}
    for i, img in enumerate(j.get("images", [])):
        bv = j["bufferViews"][img["bufferView"]]
        off = bv.get("byteOffset", 0)
        chunk = old_bin[off:off + bv["byteLength"]]
        import io
        out[i] = Image.open(io.BytesIO(chunk)).convert("RGB")
    return out


def rebuild_glb(j, old_bin, replacements, out_path):
    """replacements: {image_index: (bytes, mimeType)}. Rebuild BIN chunk with
    4-byte aligned bufferViews; JSON chunk padded with spaces."""
    bv_to_img = {}
    for i, img in enumerate(j.get("images", [])):
        bv_to_img[img["bufferView"]] = i
    new_bin = bytearray()
    new_bvs = []
    for bi, bv in enumerate(j["bufferViews"]):
        off = bv.get("byteOffset", 0)
        ln = bv["byteLength"]
        if bi in bv_to_img and bv_to_img[bi] in replacements:
            chunk = replacements[bv_to_img[bi]][0]
        else:
            chunk = old_bin[off:off + ln]
        # align to 4
        pad = (-len(new_bin)) % 4
        new_bin.extend(b"\x00" * pad)
        nb = dict(bv)  # preserve ALL keys incl. required "buffer": 0
        nb["byteOffset"] = len(new_bin)
        nb["byteLength"] = len(chunk)
        new_bvs.append(nb)
        new_bin.extend(chunk)
    j["bufferViews"] = new_bvs
    j["buffers"][0]["byteLength"] = len(new_bin)
    for i, (b, mime) in replacements.items():
        j["images"][i]["mimeType"] = mime
    j_bytes = json.dumps(j, separators=(",", ":")).encode("utf-8")
    j_bytes += b" " * ((-len(j_bytes)) % 4)
    new_bin += b"\x00" * ((-len(new_bin)) % 4)
    total = 12 + 8 + len(j_bytes) + 8 + len(new_bin)
    out = struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(j_bytes), 0x4E4F534A) + j_bytes
    out += struct.pack("<II", len(new_bin), 0x004E4942) + bytes(new_bin)
    with open(out_path, "wb") as f:
        f.write(out)
    return len(out)


def to_jpeg_bytes(img, quality=92):
    import io
    buf = io.BytesIO()
    img.convert("RGB").save(buf, "JPEG", quality=quality)
    return buf.getvalue()


# ---------------------------------------------------------------- helpers

def lum_remap(img, lo, hi, hue):
    """Recolor using the original as a shading template: normalize luminance
    to [lo, hi], then multiply by hue (r,g,b 0-255). Preserves seams/wrinkles.
    Percentile normalization (p2/p98) so outlier bright pixels (buttons,
    stitching) don't crush the range. Hue must be a MID tone — the multiply
    darkens it; a dark hue crushes everything to black."""
    a = np.asarray(img).astype(np.float32) / 255.0
    lum = 0.2126 * a[:, :, 0] + 0.7152 * a[:, :, 1] + 0.0722 * a[:, :, 2]
    mn, mx = np.percentile(lum, 2), np.percentile(lum, 98)
    n = np.clip((lum - mn) / max(mx - mn, 1e-6), 0, 1)
    l2 = lo + (hi - lo) * n
    h = np.array(hue, dtype=np.float32) / 255.0
    out = np.stack([l2 * h[0], l2 * h[1], l2 * h[2]], axis=-1)
    return Image.fromarray((np.clip(out, 0, 1) * 255).astype(np.uint8))


def add_noise(img, amt):
    a = np.asarray(img).astype(np.float32)
    n = np.random.normal(0, amt, a.shape[:2])[..., None]
    return Image.fromarray(np.clip(a + n, 0, 255).astype(np.uint8))


def weave(img, amt=5):
    """Fine denim weave: subtle horizontal + vertical striping."""
    a = np.asarray(img).astype(np.float32)
    h, w = a.shape[:2]
    y = np.arange(h)[:, None]
    x = np.arange(w)[None, :]
    pat = (np.sin(y * np.pi) * 0.5 + np.sin(x * np.pi) * 0.5) * amt
    return Image.fromarray(np.clip(a + pat[..., None], 0, 255).astype(np.uint8))


# ---------------------------------------------------------------- painters

def remove_bright_text(img, thresh=80, fill=(10, 10, 12)):
    """Erase light printed text from a dark garment: any pixel brighter than
    thresh becomes the garment's dark base. (On the tights sheet the only
    bright pixels are the CACTUS print — verified by column scan.)"""
    a = np.asarray(img).astype(np.float32)
    lum = 0.2126 * a[:, :, 0] + 0.7152 * a[:, :, 1] + 0.0722 * a[:, :, 2]
    mask = lum > thresh
    a[mask] = fill
    return Image.fromarray(a.astype(np.uint8))


def paint_jeans(img):
    """Black CACTUS pants -> ripped blue jeans."""
    w, h = img.size
    img = remove_bright_text(img)
    out = lum_remap(img, 0.42, 0.95, (72, 108, 165))
    out = weave(out, 5)
    out = add_noise(out, 4)
    a = np.asarray(out).astype(np.float32)
    # fading: lighter thigh centers + knee wear
    yy, xx = np.mgrid[0:h, 0:w]
    for cx in (w * 0.25, w * 0.75):
        for cy, rad, boost in ((h * 0.30, 150, 22), (h * 0.55, 110, 18)):
            dist = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2)
            a += (np.clip(1 - dist / rad, 0, 1) ** 2 * boost)[..., None]
    out = Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
    d = ImageDraw.Draw(out)
    # rips: torn horizontal slashes at the knees + thigh distress
    for cx in (int(w * 0.25), int(w * 0.75)):
        for ky, wid in ((int(h * 0.56), 110), (int(h * 0.62), 80),
                        (int(h * 0.30), 55)):
            # dark slit (jagged)
            pts = []
            for t in range(9):
                px = cx - wid // 2 + wid * t / 8
                py = ky + random.randint(-3, 3)
                pts.append((px, py))
            d.line(pts, fill=(12, 12, 16), width=5)
            d.line(pts, fill=(30, 30, 36), width=2)
            # frayed threads above/below the slit
            for _ in range(46):
                tx = cx + random.randint(-wid // 2, wid // 2)
                ty = ky + random.choice([-1, 1]) * random.randint(3, 12)
                ln = random.randint(4, 12)
                d.line([(tx, ty), (tx + random.randint(-3, 3), ty + ln)],
                       fill=(200, 205, 215), width=1)
            # worn halo (soft, low contrast)
            d.ellipse([cx - wid // 2 - 14, ky - 22, cx + wid // 2 + 14,
                       ky + 22], outline=(130, 145, 175), width=1)
    return out


def paint_brown_boots(img):
    """Leopard boots -> brown work boots. v8: the v7 blur (r=4) left the
    leopard spots fully visible in the render. Spots are large low-frequency
    features, so a high-pass split removes them: the blur layer's luminance
    is compressed to a narrow band (keeps the sole/shading, kills the spot
    contrast) and multiplied onto a mottled brown base; the detail layer
    (lightly blurred, 0.5 gain) keeps the laces, seams and stitching while
    the spot outlines soften into leather grain."""
    a = np.asarray(img).astype(np.float32) / 255.0
    blur = np.asarray(img.filter(ImageFilter.GaussianBlur(18))).astype(
        np.float32) / 255.0
    detail = a - blur
    detail = np.asarray(Image.fromarray(
        np.clip((detail + 0.5) * 255, 0, 255).astype(np.uint8)).filter(
            ImageFilter.GaussianBlur(1.5))).astype(np.float32) / 255.0 - 0.5
    h, w = a.shape[:2]
    rng = np.random.default_rng(7)
    mottle = rng.random((h // 8, w // 8)).astype(np.float32)
    mottle = np.asarray(Image.fromarray((mottle * 255).astype(np.uint8)
                                        ).resize((w, h), Image.BICUBIC)
                        ).astype(np.float32) / 255.0
    mottle = 0.88 + 0.24 * mottle
    base = np.zeros_like(a)
    base[:, :, 0], base[:, :, 1], base[:, :, 2] = 122 / 255, 82 / 255, 48 / 255
    base *= mottle[:, :, None]
    lum = blur.mean(axis=2)
    lo, hi = np.percentile(lum, 2), np.percentile(lum, 98)
    comp = 0.85 + 0.30 * np.clip((lum - lo) / max(hi - lo, 1e-6), 0, 1)
    out = np.clip(base * comp[:, :, None] + detail * 0.5, 0, 1)
    # darker creases across the shafts (a few horizontal streaks)
    for y in (int(h * 0.30), int(h * 0.45), int(h * 0.60)):
        for x0 in (int(w * 0.08), int(w * 0.58)):
            out[y:y + 3, x0:x0 + int(w * 0.34)] *= 0.82
    return Image.fromarray((out * 255).astype(np.uint8))


def paint_black_boots(img, wire_panel="right"):
    """Leopard boots -> black boots; barbed wire coils on one boot panel."""
    out = lum_remap(img, 0.08, 0.35, (100, 95, 95))
    out = add_noise(out, 3)
    w, h = out.size
    d = ImageDraw.Draw(out)
    x0 = int(w * 0.52) if wire_panel == "right" else int(w * 0.02)
    x1 = int(w * 0.98) if wire_panel == "right" else int(w * 0.48)
    # 4 wraps around the shaft (thick, so they read at render distance)
    for wy in (int(h * 0.16), int(h * 0.26), int(h * 0.36), int(h * 0.46)):
        pts = []
        for t in range(41):
            px = x0 + (x1 - x0) * t / 40
            py = wy + 7 * math.sin(t * 0.9)
            pts.append((px, py))
        d.line(pts, fill=(60, 60, 66), width=7)
        d.line(pts, fill=(175, 178, 185), width=4)
        # barb ticks
        for t in range(0, 41, 4):
            px, py = pts[t]
            ang = 1 if (t // 4) % 2 == 0 else -1
            d.line([(px, py), (px + 13 * ang, py - 13)],
                   fill=(200, 202, 208), width=3)
            d.line([(px, py), (px - 13 * ang, py + 13)],
                   fill=(150, 152, 158), width=3)
    return out


def paint_black_vest(img):
    """Red flannel -> black studded leather vest. HIGH-PASS leather: the
    plaid squares are large low-frequency features, so a plain luminance
    remap keeps them (v4 read as a checkered vest). Subtracting a heavy blur
    removes the squares and keeps only the small details (seams, buttons,
    stitching); the base is mottled noise = leather grain."""
    a = np.asarray(img).astype(np.float32) / 255.0
    lum = 0.2126 * a[:, :, 0] + 0.7152 * a[:, :, 1] + 0.0722 * a[:, :, 2]
    # SMALL-radius high-pass (r=3): keeps only fine details (stitching,
    # seams, button edges). The plaid squares (~60px) live entirely in the
    # blur, so they drop out — unlike the r=18 version, whose percentile
    # renormalization re-amplified the residual plaid. Fixed gain, no renorm.
    blur3 = np.asarray(img.filter(ImageFilter.GaussianBlur(3)).convert("L")
                       ).astype(np.float32) / 255.0
    hp = np.clip((lum - blur3) * 2.5, -0.5, 0.5)
    rng = np.random.default_rng(7)
    noise = rng.normal(0, 1, lum.shape)
    noise = (noise - noise.min()) / (noise.max() - noise.min())
    noise = np.asarray(Image.fromarray((noise * 255).astype(np.uint8))
                       .filter(ImageFilter.GaussianBlur(3))
                       ).astype(np.float32) / 255.0
    l2 = np.clip(0.30 + 0.30 * hp + 0.14 * (noise - 0.5), 0.08, 0.55)
    h = np.array((110, 105, 105), dtype=np.float32) / 255.0
    out = np.stack([l2 * h[0], l2 * h[1], l2 * h[2]], axis=-1)
    out = Image.fromarray((np.clip(out, 0, 1) * 255).astype(np.uint8))
    out = add_noise(out, 4)
    w, h = out.size
    d = ImageDraw.Draw(out)

    def stud(cx, cy, r=8):
        d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(25, 25, 28))
        d.ellipse([cx - r + 1, cy - r + 1, cx + r - 1, cy + r - 1],
                  fill=(165, 168, 175))
        d.ellipse([cx - r // 2, cy - r // 2 - 1, cx, cy],
                  fill=(235, 238, 245))

    # stud rows on the BACK panel (center-right of the sheet — verified by
    # the back render) + the FRONT panels (sheet edges, flanking the opening)
    for y in range(int(h * 0.14), int(h * 0.62), 34):
        stud(int(w * 0.585), y)
        stud(int(w * 0.655), y)
        stud(int(w * 0.08), y)
        stud(int(w * 0.92), y)
    for x in range(int(w * 0.30), int(w * 0.70), 34):
        stud(x, int(h * 0.085))
    # shoulder studs
    for x in range(int(w * 0.10), int(w * 0.28), 30):
        stud(x, int(h * 0.10))
    for x in range(int(w * 0.72), int(w * 0.90), 30):
        stud(x, int(h * 0.10))
    # diagonal chest zipper (left chest panel)
    zx0, zy0, zx1, zy1 = int(w * 0.30), int(h * 0.24), int(w * 0.44), int(h * 0.40)
    d.line([(zx0, zy0), (zx1, zy1)], fill=(40, 40, 44), width=8)
    d.line([(zx0, zy0), (zx1, zy1)], fill=(170, 172, 178), width=3)
    steps = 14
    for i in range(steps + 1):
        px = zx0 + (zx1 - zx0) * i / steps
        py = zy0 + (zy1 - zy0) * i / steps
        d.line([(px - 4, py + 4), (px + 4, py - 4)], fill=(200, 202, 208),
               width=1)
    # leather creases: soft wavy darker folds with a light edge
    for (x0, y0, x1, y1) in [(int(w * 0.28), int(h * 0.45), int(w * 0.45), int(h * 0.60)),
                             (int(w * 0.55), int(h * 0.50), int(w * 0.72), int(h * 0.62)),
                             (int(w * 0.30), int(h * 0.70), int(w * 0.50), int(h * 0.78))]:
        midx, midy = (x0 + x1) // 2 + 12, (y0 + y1) // 2 - 8
        d.line([(x0, y0), (midx, midy), (x1, y1)], fill=(14, 14, 16), width=6)
        d.line([(x0, y0 + 5), (midx, midy + 5), (x1, y1 + 5)],
               fill=(70, 68, 68), width=2)
    return out


def paint_skull_tee(img, art_path):
    """WANTED poster -> THE ICON MANGLE skull graphic, cropped tight from
    Mars's art (tee strip only, no vest). The crop's aspect matches the
    poster region, so it covers the poster outright; soft edges blend it.
    The crop is darkened so its tee black matches the base tee."""
    w, h = img.size
    art = Image.open(art_path).convert("RGB")
    # tee strip between the open vest panels: THE ICON / MANGLE + skull +
    # crossed barbed wire, collarbone to belt
    crop = art.crop((410, 462, 630, 850))
    # remove any skin-tone pixels (neck showing through the torn collar)
    ca = np.asarray(crop).astype(np.float32)
    r, g, b = ca[:, :, 0], ca[:, :, 1], ca[:, :, 2]
    skin = (r > 100) & ((g / np.maximum(r, 1)) > 0.55) & \
        ((g / np.maximum(r, 1)) < 0.85) & ((b / np.maximum(r, 1)) < 0.6)
    ca[skin] = (15, 15, 15)
    # darken the crop's tee black to match the base tee (~9)
    ca = np.clip(ca * 0.62, 0, 255)
    crop = Image.fromarray(ca.astype(np.uint8))
    # paint out the collar-tear skin patch (top center) and the vest lapel
    # strip (right edge) — both are outside the tee print itself
    cw, ch = crop.size
    d = ImageDraw.Draw(crop)
    d.rectangle([int(cw * 0.35), 0, int(cw * 0.65), int(ch * 0.045)],
                fill=(15, 15, 15))
    fade = Image.new("L", crop.size, 0)
    fd = ImageDraw.Draw(fade)
    fd.rectangle([int(cw * 0.91), 0, cw, ch], fill=255)
    fade = fade.filter(ImageFilter.GaussianBlur(5))
    crop = Image.composite(Image.new("RGB", crop.size, (15, 15, 15)), crop,
                           fade)
    # poster region on the 2048 tops sheet — the vest opening shows only the
    # center ~25% of the chest, so the graphic is narrowed to 55% (at 78%
    # only the middle letters showed). v8: the TEXT is decoupled from the
    # skull — the skull stays large (55%, it reads fine), but the text is
    # re-painted at 22% of the region width from a full-width crop of the
    # art (the v7 crop itself truncated the text's right side at x=630, and
    # the opening cropped both sides). The skull carries the design; the
    # text reads in full, small, through the opening.
    rx0, ry0, rx1, ry1 = int(w * 0.60), int(h * 0.31), int(w * 0.90), int(h * 0.80)
    rw, rh = rx1 - rx0, ry1 - ry0
    tw, th = int(rw * 0.55), rh
    crop = crop.resize((tw, th), Image.LANCZOS)
    mask = Image.new("L", (tw, th), 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle([4, 4, tw - 4, th - 4], radius=24, fill=255)
    mask = mask.filter(ImageFilter.GaussianBlur(8))
    img.paste(crop, (rx0 + (rw - tw) // 2, ry0), mask)
    # erase the wide text band. v10: measured the text's true extent in the
    # art (bright red/white pixel scan + a zoomed crop): THE ICON starts at
    # art y ~490, not 530 — so the v9 band (17.5%-51%) left the top of
    # "THE ICON" visible as a "HE ICO" remnant. The band is now 7%-51%.
    # The text's true horizontal extent is x ~395-610, but x < 430 is vest
    # panel (leather + bright studs the luminance mask can't reject), so
    # the text crop starts at 430 — the T loses its leftmost bar tip, the
    # studs stay out. The right edge 615 clears the N and the zipper.
    tx0 = rx0 + (rw - tw) // 2
    band_y0, band_y1 = ry0 + int(th * 0.07), ry0 + int(th * 0.51)
    erase = Image.new("L", img.size, 0)
    ed = ImageDraw.Draw(erase)
    ed.rectangle([tx0 - 4, band_y0 - 4, tx0 + tw + 4, band_y1 + 4], fill=255)
    erase = erase.filter(ImageFilter.GaussianBlur(6))
    img = Image.composite(Image.new("RGB", img.size, (15, 15, 15)), img,
                          erase)
    # narrow full text: THE ICON / MANGLE, full width from the art.
    # v9: v8 placed it at 22% at the TOP of the band, but the opening is a
    # thin slit up there — it still read as fragments. The opening widens
    # going down (the skull at 55% reads fully), so the text sits with its
    # bottom at the skull's top (crop-relative 51%), where the opening is
    # wide. v10 (30% + 3% right shift) read "THE ICC"/"MANGI" — the right
    # letters hid behind the right panel: the opening at the text's height
    # spans only ~25% of the region, centered. v11: 22%, centered, pasted
    # at full brightness (x1.0) so the small letters stay legible — the
    # luminance mask (letters opaque, tee-black background transparent)
    # keeps the bright paste from showing a grey rectangle.
    text = art.crop((430, 488, 615, 605))
    text = text.resize((int(rw * 0.22),
                        int(text.size[1] * rw * 0.22 / text.size[0])),
                       Image.LANCZOS)
    ntw, nth = text.size
    tlum = np.asarray(text.convert("L")).astype(np.float32)
    tmask = Image.fromarray(np.clip((tlum - 40) / 60.0 * 255, 0, 255
                                    ).astype(np.uint8))
    tmask = tmask.filter(ImageFilter.GaussianBlur(1))
    img.paste(text, (rx0 + (rw - ntw) // 2, band_y1 - nth), tmask)
    return img


def paint_chained_pants(img):
    """Black CACTUS pants -> black chained/strapped pants with knee pads."""
    w, h = img.size
    img = remove_bright_text(img)
    out = lum_remap(img, 0.06, 0.35, (90, 90, 95))
    d = ImageDraw.Draw(out)

    def chain(x, y0, y1):
        y = y0
        flip = False
        while y < y1:
            if flip:
                d.ellipse([x - 6, y, x + 6, y + 20], outline=(190, 193, 200),
                          width=4)
            else:
                d.ellipse([x - 11, y + 4, x + 11, y + 16],
                          outline=(165, 168, 175), width=4)
            d.ellipse([x - 2, y + 5, x + 2, y + 10], fill=(228, 231, 238))
            y += 14
            flip = not flip

    # chains hanging from the waist, outer + front of each leg
    chain(int(w * 0.13), int(h * 0.06), int(h * 0.34))
    chain(int(w * 0.30), int(h * 0.06), int(h * 0.30))
    chain(int(w * 0.70), int(h * 0.06), int(h * 0.30))
    chain(int(w * 0.87), int(h * 0.06), int(h * 0.34))

    def strap(cx, cy, wid=170):
        d.rectangle([cx - wid // 2, cy - 13, cx + wid // 2, cy + 13],
                    fill=(48, 48, 52), outline=(115, 115, 122), width=2)
        bx = cx + wid // 2 - 34
        d.rectangle([bx, cy - 11, bx + 26, cy + 11], outline=(195, 197, 203),
                    width=3)
        d.line([(bx + 13, cy - 11), (bx + 13, cy + 11)],
               fill=(195, 197, 203), width=2)

    # buckle straps across the thighs + calves
    for cx in (int(w * 0.25), int(w * 0.75)):
        strap(cx, int(h * 0.40))
        strap(cx, int(h * 0.48))
        # knee pads
        d.rounded_rectangle([cx - 62, int(h * 0.55), cx + 62, int(h * 0.68)],
                            radius=18, fill=(38, 38, 42),
                            outline=(85, 85, 92), width=2)
        d.rounded_rectangle([cx - 52, int(h * 0.565), cx + 52, int(h * 0.665)],
                            radius=14, outline=(70, 70, 76), width=1)
    return out


def paint_wrist_black(img):
    return lum_remap(img, 0.08, 0.30, (90, 85, 85))


def paint_wrist_spiked(img):
    """Black wristband + painted metal spikes placed on the band islands."""
    out = lum_remap(img, 0.08, 0.30, (90, 85, 85))
    a = np.asarray(out).astype(np.float32)
    lum = a.mean(axis=2)
    mask = lum > 22  # band islands (non-background)
    d = ImageDraw.Draw(out)
    h, w = lum.shape
    step = 46 if w >= 1024 else 26
    for y in range(step // 2, h, step):
        for x in range(step // 2, w, step):
            if mask[y, x]:
                r = 7 if w >= 1024 else 5
                # cone spike: dark base, silver body, white tip
                d.polygon([(x - r, y + r), (x + r, y + r), (x, y - r - 3)],
                          fill=(150, 152, 158))
                d.polygon([(x - r // 2, y + r // 2), (x + r // 2, y + r // 2),
                           (x, y - r - 3)], fill=(215, 218, 225))
    return out


# ---------------------------------------------------------------- driver

def material_image_map(j):
    """material name -> base-color image index."""
    out = {}
    for m in j.get("materials", []):
        pbr = m.get("pbrMetallicRoughness", {})
        tex = pbr.get("baseColorTexture")
        if tex is None:
            continue
        t = j["textures"][tex["index"]]
        out[m["name"]] = t["source"]
    return out


def build_variant(name, painters):
    """painters: {material_name: fn(PIL Image) -> PIL Image}"""
    j, old_bin = load_glb(BASE)
    images = extract_images(j, old_bin)
    mmap = material_image_map(j)
    print(f"{name}: material->image map: {mmap}", flush=True)
    replacements = {}
    for mat, fn in painters.items():
        if mat not in mmap:
            print(f"{name}: WARNING material {mat} not in GLB", flush=True)
            continue
        idx = mmap[mat]
        painted = fn(images[idx].copy())
        painted.save(os.path.join(TEX_DIR, f"{name}_{mat}.jpg"), quality=92)
        replacements[idx] = (to_jpeg_bytes(painted), "image/jpeg")
        print(f"{name}: repainted {mat} (image {idx})", flush=True)
    out_path = os.path.join(OUT_DIR, f"cactus_jack_{name}.glb")
    nbytes = rebuild_glb(j, old_bin, replacements, out_path)
    print(f"{name}: wrote {out_path} ({nbytes} bytes)", flush=True)
    return out_path


def main():
    build_variant("classic", {
        "jm_tights": paint_jeans,
        "jm_shoes": paint_brown_boots,
        "jm_l_a_acce": paint_wrist_black,
        "jm_r_a_acce": paint_wrist_black,
    })
    build_variant("alternate", {
        "jm_jacket": paint_black_vest,
        "jm_tops": lambda im: paint_skull_tee(im, ART_ALT),
        "jm_tights": paint_chained_pants,
        "jm_shoes": lambda im: paint_black_boots(im, "right"),
        "jm_l_a_acce": paint_wrist_spiked,
        "jm_r_a_acce": paint_wrist_spiked,
    })
    print("CUSTOMIZE DONE", flush=True)


if __name__ == "__main__":
    main()
