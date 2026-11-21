#!/usr/bin/env python3
"""Repaint No Mercy donor textures into the five original Bannon wrestlers.

For each of KAGE / ZEPHYR / MORTUS / GOLEM / RONIN:
  - extracts the 22 textures from the donor GLB
  - classifies each texture by body role (from mesh centroids, local-Z = vertical)
  - skin-shifts skin roles to the character's skin tone (HSV, detail-preserving)
  - colorizes attire roles to the character's palette (luminance-mapped)
  - repaints the donor's face texture for the CAW head (skin + hair band +
    beard removal + optional skull paint)
  - repaints name-text textures (HHH / ROCK / nash) with the character's own design

Output: <OUT>/<CHAR>/tex_<idx>.png for every donor texture index, plus
<OUT>/<CHAR>/face.png (the repainted face texture for the CAW head) and
<OUT>/<CHAR>/manifest.json (image-name -> file, roles, face image index).

Usage: python3 prep_original_textures.py <wrestling-game-dir> <out-dir> [CHAR ...]
"""
import json, struct, os, sys, math, random
from PIL import Image, ImageDraw

random.seed(7)

WG = sys.argv[1] if len(sys.argv) > 1 else '/home/hatch/workspace/wrestling-game-coverage/models/wwf-no-mercy'
OUT = sys.argv[2] if len(sys.argv) > 2 else '/tmp/texbuild'
ONLY = set(sys.argv[3:]) if len(sys.argv) > 3 else None

# skin tones are the engine CHAR_META skin values; attire from gen_prompts + CHAR_META
CHARACTERS = {
    'KAGE': dict(
        donor='triple_h/triple_h_1.glb', caw='model_13E9',  # Male 1 Short/Cleancut
        skin=(216, 180, 140), hair=(12, 10, 14), beard=False, skull=False,
        attire=(26, 26, 42), accent=(153, 102, 255), boots=(18, 18, 26),
        text_tex={8: 'trunks'},   # "HHH" front trunks
        solid_tex={},              # elbow pads keep pattern, colorized
        hair_neck=False,           # paint over long-hair strands on neck
    ),
    'ZEPHYR': dict(
        donor='shawn_michaels/shawn_michaels_1.glb', caw='model_13ED',  # Male 1 Afro
        skin=(176, 122, 82), hair=(10, 8, 10), beard=False, skull=False,
        attire=(20, 120, 110), accent=(238, 255, 102), boots=(20, 110, 100),
        text_tex={}, solid_tex={4, 7},  # wristbands with HBK heart logo -> solid teal
        hair_neck=False, chest_hair_tex={9},  # paint over HBK chest hair
        tights_tex={2, 8, 11, 12},  # heart tights -> teal wind streaks
        pad_top={10: 12, 15: 12},  # elbow pads with HBK heart logo (top rows) -> solid dark
        patch_spots={16: (0.40, 0.40, 0.60, 0.60)},  # HBK tattoo/mark, centre of left shoulder
        afro=True,  # extend the black hair down the temples (afro puffs out)
    ),
    'MORTUS': dict(
        donor='scot_hall/scott_hall_1.glb', caw='model_13EB',  # rounded medium
        # (was 13EE 'shocked': H/W 1.94 — a tall hair column that scaled into
        # a black box with the skull face crushed at the bottom. 13EB is
        # normal-proportioned (H/W ~1.56) and the skull paint reads on it.)
        skin=(232, 222, 205), hair=(20, 18, 22), beard=False, skull=True,
        attire=(16, 14, 18), accent=(255, 68, 170), boots=(14, 12, 16),
        text_tex={}, solid_tex={},
        hair_neck=False, chest_hair_tex={14},
    ),
    'GOLEM': dict(
        donor='kevin_nash/kevin_nash_1.glb', caw='model_13F0',  # Male 2 Short/Cleancut
        skin=(154, 132, 102), hair=None, beard=False, skull=False,  # bald stone
        attire=(122, 106, 82), accent=(192, 255, 112), boots=(60, 48, 36),
        text_tex={13: 'singlet'},  # "nash" chest singlet
        solid_tex={}, hair_neck=False,
        stone=True,  # desaturate skin toward grey + crack lines on attire
    ),
    'RONIN': dict(
        donor='the_rock/the_rock_1.glb', caw='model_13EC',  # Male 1 Long/Dreads
        skin=(202, 160, 116), hair=(14, 10, 12), beard=False, skull=False,
        attire=(153, 51, 42), accent=(255, 224, 160), boots=(24, 18, 18),
        text_tex={8: 'trunks'},   # "ROCK" front trunks
        solid_tex={3, 19},         # elbow pads with Brahma bull logo -> solid
        hair_neck=True,            # keep long-hair strands on neck (recolor black)
    ),
    'ATLAS_VANCE': dict(
        # Successor lane: MAIME is Bannon's alter-ego (Book 3 + engine), NOT
        # Atlas Vance — so Atlas is built like the other five. Donor RHINO:
        # Kurt Angle was first choice (technician/submissions match) but his
        # face texture is 64x32 landscape, a different UV layout from the CAW
        # heads (32x64 portrait) — the identifier picked a side-of-head texture
        # instead. Rhino's face+hair are both 32x64 and identify cleanly, and
        # his heavyweight bulk fits the Anchor (musc 0.72 / fat 0.26). CAW 13EF
        # surveyed 2026-11-19 (strong jaw, flat top — right for the engine's
        # BUZZ cut). Colours verbatim from the engine _addChar: col 0x24303c,
        # accent 0x88a8c8, skin 0xd9a066. Check the first build's renders for
        # Rhino logo/text on the gear and add overrides if needed.
        donor='rhino/rhyno_1.glb', caw='model_13EF',
        skin=(217, 160, 102), hair=(96, 72, 48), beard=False, skull=False,
        attire=(36, 48, 60), accent=(136, 168, 200), boots=(24, 32, 40),
        text_tex={}, solid_tex={8, 11},  # chest front+back: Rhino's big "R" singlet logo -> solid slate
        hair_neck=False,
    ),
}


def load_glb(p):
    with open(p, 'rb') as f:
        data = f.read()
    jlen, _ = struct.unpack('<II', data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blen, _ = struct.unpack('<II', data[off:off + 8])
    return js, data[off + 8:off + 8 + blen]


def extract_images(js, bin_data):
    imgs = []
    for img in js.get('images', []):
        bv = js['bufferViews'][img['bufferView']]
        chunk = bin_data[bv.get('byteOffset', 0):bv.get('byteOffset', 0) + bv['byteLength']]
        im = Image.open(__import__('io').BytesIO(chunk)).convert('RGB')
        imgs.append((img.get('name', f'img{len(imgs)}'), im))
    return imgs


def mesh_roles(js):
    """image index -> role, from mesh POSITION centroids (local Z = vertical)."""
    roles = {}
    for node in js.get('nodes', []):
        if 'mesh' not in node:
            continue
        m = js['meshes'][node['mesh']]
        prim = m['primitives'][0]
        acc = js['accessors'][prim['attributes']['POSITION']]
        mn, mx = acc['min'], acc['max']
        cx = (mn[0] + mx[0]) / 2
        cz = (mn[2] + mx[2]) / 2
        mat = js['materials'][prim['material']]
        tex = mat['pbrMetallicRoughness']['baseColorTexture']['index']
        img = js['textures'][tex]['source']
        ax = abs(cx)
        if cz > 0.07:
            r = 'BOOTS'
        elif cz > 0.04:
            r = 'LOWER_LEG'
        elif cz > 0.01:
            r = 'UPPER_LEG' if ax < 0.02 else 'HAND'
        elif cz > -0.025:
            r = 'ARM' if ax > 0.02 else 'PELVIS'
        elif cz > -0.05:
            r = 'CHEST' if ax < 0.02 else 'SHOULDER'
        else:
            r = 'HEAD'
        roles[img] = (r, cz)
    return roles


def identify_head_images(js, bin_data, roles, imgs):
    """Among HEAD images: hair = darkest brown; face = the other cz~-0.075 mesh."""
    heads = [(i, cz) for i, (r, cz) in roles.items() if r == 'HEAD']
    neck = [i for i, cz in heads if cz > -0.06]
    top = [i for i, cz in heads if cz <= -0.06]
    hair = face = None
    for i in top:
        px = list(imgs[i][1].getdata())
        n = len(px)
        mr = sum(p[0] for p in px) / n
        mg = sum(p[1] for p in px) / n
        mb = sum(p[2] for p in px) / n
        if mr < 115 and mg < 65 and mb < 45:
            hair = i
        else:
            face = i
    return neck, face, hair


# --- colour ops (all detail-preserving: luminance variation survives) ---

def rgb_to_hsv(r, g, b):
    r, g, b = r / 255.0, g / 255.0, b / 255.0
    mx, mn = max(r, g, b), min(r, g, b)
    d = mx - mn
    if d == 0:
        h = 0.0
    elif mx == r:
        h = (60 * ((g - b) / d) + 360) % 360
    elif mx == g:
        h = 60 * ((b - r) / d) + 120
    else:
        h = 60 * ((r - g) / d) + 240
    s = 0.0 if mx == 0 else d / mx
    return h, s, mx


def hsv_to_rgb(h, s, v):
    h = h % 360
    c = v * s
    x = c * (1 - abs((h / 60) % 2 - 1))
    m = v - c
    if h < 60:
        r, g, b = c, x, 0
    elif h < 120:
        r, g, b = x, c, 0
    elif h < 180:
        r, g, b = 0, c, x
    elif h < 240:
        r, g, b = 0, x, c
    elif h < 300:
        r, g, b = x, 0, c
    else:
        r, g, b = c, 0, x
    return (round((r + m) * 255), round((g + m) * 255), round((b + m) * 255))


def mean_hsv(im):
    px = list(im.getdata())
    hs, ss, vs = [], [], []
    for r, g, b in px:
        h, s, v = rgb_to_hsv(r, g, b)
        if s > 0.08 and v > 0.15:  # ignore near-grey / near-black pixels
            hs.append(h)
            ss.append(s)
            vs.append(v)
    if not hs:
        return 30.0, 0.3, 0.7
    # circular mean for hue
    import math as _m
    sx = sum(_m.cos(_m.radians(h)) for h in hs)
    sy = sum(_m.sin(_m.radians(h)) for h in hs)
    mh = _m.degrees(_m.atan2(sy, sx)) % 360
    return mh, sum(ss) / len(ss), sum(vs) / len(vs)


def skin_shift(im, target):
    """Shift a skin texture toward the target skin tone, keeping shading detail.

    Hue moves per-pixel 70% of the shortest arc toward the target hue (a
    global delta from a circular mean turned brown hair pixels green).
    """
    th, ts, tv = rgb_to_hsv(*target)
    _, ms, mv = mean_hsv(im)
    sr = (ts / ms) if ms > 0.05 else 1.0
    vr = (tv / mv) if mv > 0.05 else 1.0
    sr = max(0.4, min(2.2, sr))
    vr = max(0.5, min(1.6, vr))
    out = im.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b = px[x, y]
            h, s, v = rgb_to_hsv(r, g, b)
            if s < 0.05 and v < 0.25:
                continue  # leave very dark pixels (outlines, shading) alone
            dh = (th - h + 180) % 360 - 180  # shortest arc
            h2 = h + dh * 0.7
            s2 = max(0.0, min(1.0, s * sr))
            v2 = max(0.0, min(1.0, v * vr))
            px[x, y] = hsv_to_rgb(h2, s2, v2)
    return out


def colorize(im, color, keep_dark=True):
    """Map luminance to a ramp of the palette colour (keeps pattern/shading)."""
    th, ts, tv = rgb_to_hsv(*color)
    out = im.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b = px[x, y]
            h, s, v = rgb_to_hsv(r, g, b)
            # keep strongly-coloured accents (e.g. red stripes) as accents:
            # blend toward the palette hue by saturation
            w = 0.85 if s < 0.5 else 0.55
            h2 = h + (th - h) * w
            s2 = max(0.0, min(1.0, ts * (0.55 + 0.45 * s)))
            v2 = v * (0.45 + 0.55 * tv)
            px[x, y] = hsv_to_rgb(h2, s2, v2)
    return out


def solid(im, color, noise=10):
    out = Image.new('RGB', im.size, color)
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            n = random.randint(-noise, noise)
            px[x, y] = tuple(max(0, min(255, c + n)) for c in color)
    return out


def soften(im, skin, amount=0.6):
    """Blend every pixel toward the flat skin tone (removes baked-in hairy
    chest / heavy pec mottling while keeping a hint of muscle shading)."""
    out = im.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b = px[x, y]
            px[x, y] = (round(r + (skin[0] - r) * amount),
                        round(g + (skin[1] - g) * amount),
                        round(b + (skin[2] - b) * amount))
    return out


def paint_skin_patch(im, box, skin):
    """Paint a rectangle with skin tone + noise (removes chest hair / beard)."""
    out = im.copy()
    d = ImageDraw.Draw(out)
    x0, y0, x1, y1 = box
    # sample the local skin colour from just outside the box if possible
    d.rectangle([x0, y0, x1, y1], fill=skin)
    px = out.load()
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            n = random.randint(-8, 8)
            px[x, y] = tuple(max(0, min(255, c + n)) for c in skin)
    return out


def repaint_face(im, cfg):
    """Repaint a donor face texture for the CAW head.

    Layout (verified on the Nash test render + a 13ED UV dump, 2026-11-19):
    PIL row 0 = top of head (hair), the CAW head's TOP samples V~0.72
    (PIL row ~18 of 64), the face front samples V 0.18-0.67 (rows ~21-52),
    and the BACK of the head samples the same V band across the full width —
    so heavy eye makeup shows on the back of the head too. Fixes:
      * eye-softening: the donor's heavy brow/eyeshadow band is shrunk and
        lightened (it rendered as huge dark blobs, front AND back);
      * skin renormalization: the shifted face is re-anchored to the target
        skin tone so the face matches the body (the raw shift came out pale);
      * afro: black extends down the temples (the afro puffs out, it is not
        a cap — the CAW head's sides sample the texture's edge columns).
    The CAW head's hair samples V>=0.65.
    """
    out = skin_shift(im, cfg['skin'])
    W, H = out.size
    hair_rows = max(4, int(H * 0.35))
    # beard removal FIRST (on the colour image, where beard pixels are dark)
    if not cfg.get('beard', False) and not cfg.get('skull'):
        px = out.load()
        beard_top = int(H * 0.82)
        skin_px = cfg['skin']
        for y in range(beard_top, H):
            for x in range(W):
                r, g, b = px[x, y]
                if (r + g + b) / 3 < 140:
                    n = random.randint(-8, 8)
                    px[x, y] = tuple(max(0, min(255, c + n)) for c in skin_px)
    if cfg.get('stone'):
        # desaturate toward grey clay
        out = out.convert('L').convert('RGB')
        # tint slightly warm-grey
        px = out.load()
        for y in range(out.height):
            for x in range(out.width):
                v = px[x, y][0]
                px[x, y] = (v, int(v * 0.94), int(v * 0.82))
    if not cfg.get('skull'):
        # --- eye-softening: find the darkest horizontal band in the face
        # region (brows + eyeshadow) and shrink + lighten it. Skipped for the
        # skull (MORTUS draws explicit sockets below).
        px = out.load()
        x0, x1 = int(W * 0.15), int(W * 0.85)
        y0, y1 = int(H * 0.30), int(H * 0.62)
        dark_frac = []
        for y in range(y0, y1):
            dark = 0
            for x in range(x0, x1):
                r, g, b = px[x, y]
                if (r + g + b) / 3 < 110:
                    dark += 1
            dark_frac.append(dark / max(1, x1 - x0))
        peak = max(range(len(dark_frac)), key=lambda i: dark_frac[i])
        if dark_frac[peak] > 0.15:
            top = peak
            while top > 0 and dark_frac[top - 1] > 0.12:
                top -= 1
            bot = peak
            while bot < len(dark_frac) - 1 and dark_frac[bot + 1] > 0.12:
                bot += 1
            # cheek skin sample (below the eyes, away from the mouth)
            cheek = []
            for y in range(int(H * 0.66), int(H * 0.78)):
                for x in range(int(W * 0.25), int(W * 0.75)):
                    r, g, b = px[x, y]
                    if (r + g + b) / 3 >= 100:
                        cheek.append((r, g, b))
            skin_s = (sum(c[0] for c in cheek) // max(1, len(cheek)),
                      sum(c[1] for c in cheek) // max(1, len(cheek)),
                      sum(c[2] for c in cheek) // max(1, len(cheek))) if cheek else cfg['skin']
            for y in range(y0 + top, y0 + bot + 1):
                for x in range(x0, x1):
                    r, g, b = px[x, y]
                    if (r + g + b) / 3 < 110:
                        edge = (y == y0 + top) or (y == y0 + bot)
                        w = 0.60 if edge else 0.30  # shrink the band edges, lighten the core
                        px[x, y] = (round(r + (skin_s[0] - r) * w),
                                    round(g + (skin_s[1] - g) * w),
                                    round(b + (skin_s[2] - b) * w))
        # --- skin renormalization: anchor the face's mean skin tone to the
        # target so the face matches the body.
        px = out.load()
        rs, gs, bs, n = 0, 0, 0, 0
        for y in range(int(H * 0.55), int(H * 0.80)):
            for x in range(int(W * 0.25), int(W * 0.75)):
                r, g, b = px[x, y]
                if (r + g + b) / 3 >= 100:
                    rs += r; gs += g; bs += b; n += 1
        if n > 20:
            ts = cfg['skin']
            sr = max(0.7, min(1.4, ts[0] / max(1, rs / n)))
            sg = max(0.7, min(1.4, ts[1] / max(1, gs / n)))
            sb = max(0.7, min(1.4, ts[2] / max(1, bs / n)))
            # Skip feature pixels (eyes/brows/nose/mouth shading) — a fixed
            # threshold washed out light-brown eyes (KAGE's HHH eyes went
            # blank). Features are darker than the local skin: skip anything
            # under 75% of the cheek mean, per character.
            cheek_mean = (rs + gs + bs) / (3 * n)
            feat_cut = cheek_mean * 0.75
            for y in range(hair_rows, H):
                for x in range(W):
                    r, g, b = px[x, y]
                    if (r + g + b) / 3 < feat_cut:
                        continue  # leave the eyes/mouth dark
                    px[x, y] = (max(0, min(255, round(r + (r * sr - r) * 0.8))),
                                max(0, min(255, round(g + (g * sg - g) * 0.8))),
                                max(0, min(255, round(b + (b * sb - b) * 0.8))))
    if cfg.get('hair') is not None:
        # paint the hair band (top rows) with the character's hair colour
        px = out.load()
        for y in range(hair_rows):
            for x in range(W):
                n = random.randint(-12, 12)
                px[x, y] = tuple(max(0, min(255, c + n)) for c in cfg['hair'])
    # side strands: long-hair donors frame the face with hair down the sides.
    # Short-haired characters get skin there; RONIN keeps the strands, blackened.
    # 16% (not 12%): the CAW temples sample out to U 0.14, and 12% left a dark
    # sideburn strip on KAGE's jaw.
    px = out.load()
    side_w = max(1, int(W * 0.16))
    skin_px = cfg['skin']
    for y in range(hair_rows, H):
        for x in list(range(side_w)) + list(range(W - side_w, W)):
            r, g, b = px[x, y]
            if (r + g + b) / 3 < 140:
                if cfg.get('caw') == 'model_13EC':  # RONIN long hair: blacken
                    n = random.randint(-8, 8)
                    px[x, y] = tuple(max(0, min(255, c + n)) for c in (14, 10, 12))
                elif cfg.get('afro') and y < int(H * 0.45):
                    # afro temples: black down to just above the eye line
                    n = random.randint(-8, 8)
                    px[x, y] = tuple(max(0, min(255, c + n)) for c in cfg['hair'])
                else:
                    n = random.randint(-8, 8)
                    px[x, y] = tuple(max(0, min(255, c + n)) for c in skin_px)
    if cfg.get('skull'):
        # bone-white face, black eye sockets + nose + teeth lines
        px = out.load()
        white = (235, 230, 220)
        black = (12, 10, 12)
        for y in range(hair_rows, H):
            for x in range(W):
                px[x, y] = white
        d = ImageDraw.Draw(out)
        ey = int(H * 0.58)  # eye row (face front V~0.36 -> PIL row ~0.64H; eyes sit just above)
        # eye sockets: two dark ovals
        for cx in (int(W * 0.30), int(W * 0.70)):
            d.ellipse([cx - W // 10, ey - H // 12, cx + W // 10, ey + H // 12], fill=black)
        # nose: dark triangle
        nx, ny = W // 2, int(H * 0.70)
        d.polygon([(nx, ny - H // 10), (nx - W // 12, ny + H // 12), (nx + W // 12, ny + H // 12)], fill=black)
        # mouth: dark horizontal slit + teeth ticks
        my = int(H * 0.82)
        d.rectangle([W // 4, my - 1, 3 * W // 4, my + 1], fill=black)
        for tx in range(W // 4 + 2, 3 * W // 4, 4):
            d.line([(tx, my - 1), (tx, my + 1)], fill=white, width=1)
    return out


def repaint_trunks(im, cfg, kind):
    """Repaint a name-text texture (front trunks / singlet) with the character's design."""
    W, H = im.size
    base = cfg['attire']
    accent = cfg['accent']
    out = solid(im, base, noise=6)
    d = ImageDraw.Draw(out)
    if kind == 'trunks':
        # waistband stripe in accent + centre emblem diamond
        d.rectangle([0, 0, W - 1, max(1, H // 8)], fill=accent)
        cx, cy = W // 2, H // 2
        s = min(W, H) // 5
        d.polygon([(cx, cy - s), (cx + s, cy), (cx, cy + s), (cx - s, cy)], fill=accent)
    else:  # singlet
        # vertical side stripes + chest emblem
        d.rectangle([0, 0, max(1, W // 10), H - 1], fill=accent)
        d.rectangle([W - max(1, W // 10), 0, W - 1, H - 1], fill=accent)
        cx, cy = W // 2, H // 3
        s = min(W, H) // 5
        d.polygon([(cx, cy - s), (cx + s, cy), (cx, cy + s), (cx - s, cy)], fill=accent)
    if cfg.get('stone'):
        # crack lines on the stone singlet
        px = out.load()
        for _ in range(14):
            x0 = random.randint(0, W - 1)
            y0 = random.randint(0, H - 1)
            for step in range(random.randint(3, 8)):
                x = max(0, min(W - 1, x0 + random.randint(-1, 1) * step))
                y = max(0, min(H - 1, y0 + step))
                px[x, y] = (40, 36, 30)
    return out


def repaint_tights(im, cfg):
    """HBK heart tights -> teal with white wind streaks."""
    W, H = im.size
    out = solid(im, cfg['attire'], noise=6)
    d = ImageDraw.Draw(out)
    white = (235, 245, 240)
    for _ in range(6):
        x0 = random.randint(0, W - 1)
        y0 = random.randint(0, H - 1)
        ln = random.randint(6, 14)
        d.line([(x0, y0), (x0 + ln, y0 + ln // 3)], fill=white, width=2)
    return out


SKIN_ROLES = {'ARM', 'SHOULDER', 'HAND'}
ATTIRE_ROLES = {'BOOTS', 'LOWER_LEG', 'PELVIS'}


def texture_fractions(im):
    """Fraction of red-attire pixels and skin pixels (for mixed textures).

    Skin: hue 5-45 deg, S 0.08-0.65 (pale HHH skin is S~0.15; Nash pink skin hue ~6), V 0.35-0.95.
    Red attire: S > 0.65 and hue within 10 deg of 0 (bright red only — skin
    shading at S~0.5 must NOT count, or arms get teal spots).
    """
    px = list(im.getdata())
    n = len(px)
    red = skin = 0
    for r, g, b in px:
        h, s, v = rgb_to_hsv(r, g, b)
        if s > 0.65 and (h >= 350 or h <= 10) and v > 0.25:
            red += 1
        elif 5 <= h <= 45 and 0.08 <= s <= 0.65 and 0.35 <= v <= 0.95:
            skin += 1
    return red / n, skin / n


def mixed_recolor(im, cfg):
    """Mixed skin+red-attire texture (e.g. Hall's thighs): skin pixels get the
    skin shift, red pixels get the attire colour, the rest is left alone."""
    th, ts, tv = rgb_to_hsv(*cfg['skin'])
    _, ms, mv = mean_hsv(im)
    sr = max(0.4, min(2.2, (ts / ms) if ms > 0.05 else 1.0))
    vr = max(0.5, min(1.6, (tv / mv) if mv > 0.05 else 1.0))
    ah, asat, av = rgb_to_hsv(*cfg['attire'])
    out = im.copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            r, g, b = px[x, y]
            h, s, v = rgb_to_hsv(r, g, b)
            if s > 0.65 and (h >= 350 or h <= 10) and v > 0.25:
                px[x, y] = hsv_to_rgb(ah, asat, v * (0.45 + 0.55 * av))
            elif 5 <= h <= 45 and 0.08 <= s <= 0.65 and 0.35 <= v <= 0.95:
                dh = (th - h + 180) % 360 - 180
                px[x, y] = hsv_to_rgb(h + dh * 0.7, max(0.0, min(1.0, s * sr)),
                                       max(0.0, min(1.0, v * vr)))
    return out


def body_recolor(im, cfg):
    """Decide skin-shift / attire-colorize / mixed for a body-role texture.

    Skin is decided by the FRACTION of skin-like pixels, not the mean colour:
    pale HHH arm skin (mean R-B only 25) and dark Rock skin (mean R only 106)
    both fail a mean test but are mostly skin pixels. Attire (black pads,
    grey tights, wristbands) has almost no skin-like pixels.
    """
    red_f, skin_f = texture_fractions(im)
    if red_f > 0.12 and skin_f > 0.25:
        return mixed_recolor(im, cfg), f'mixed skin+red (red {red_f:.2f} skin {skin_f:.2f})'
    if skin_f > 0.20:
        out = skin_shift(im, cfg['skin'])
        if cfg.get('stone'):
            out = out.convert('L').convert('RGB')
        return out, f'skin-shift (skin {skin_f:.2f})'
    return colorize(im, cfg['attire']), f'attire-colorize (skin {skin_f:.2f})'


def process(char, cfg):
    glb = os.path.join(WG, cfg['donor'])
    js, bin_data = load_glb(glb)
    imgs = extract_images(js, bin_data)
    roles = mesh_roles(js)
    neck, face_img, hair_img = identify_head_images(js, bin_data, roles, imgs)
    print(f'=== {char}: donor={cfg["donor"]} face_img={face_img} hair_img={hair_img} neck={neck}')
    outdir = os.path.join(OUT, char)
    os.makedirs(outdir, exist_ok=True)
    manifest = {'character': char, 'donor': cfg['donor'], 'caw': cfg['caw'],
                'face_image': face_img, 'hair_image': hair_img, 'neck_images': neck,
                'textures': {}}
    for idx, (name, im) in enumerate(imgs):
        role, cz = roles.get(idx, ('?', 0))
        new = None
        how = ''
        if idx == face_img:
            new = repaint_face(im, cfg)
            how = 'face-repaint'
            new.save(os.path.join(outdir, 'face.png'))
        elif idx == hair_img:
            new = None  # donor hair mesh is deleted; texture unused
            how = 'unused (hair mesh deleted)'
        elif idx in neck:
            if not cfg.get('hair_neck', False):
                # Short hair: the donor's long-hair strands cover most of the
                # neck texture (not just the bottom rows) — paint it all flat
                # skin. The neck is small and mostly hidden; flat is fine.
                new = solid(im, cfg['skin'], noise=6)
                how = 'neck flat skin (long hair removed)'
            else:
                new = skin_shift(im, cfg['skin'])
                # darken the kept strands toward black (RONIN's hair)
                px = new.load()
                for y in range(new.height):
                    for x in range(new.width):
                        r, g, b = px[x, y]
                        if (r + g + b) / 3 < 110:
                            px[x, y] = (r // 2, g // 2, b // 2)
                how = 'neck skin-shift + strands darkened'
            if cfg.get('stone'):
                new = new.convert('L').convert('RGB')
        elif idx in cfg.get('text_tex', {}):
            new = repaint_trunks(im, cfg, cfg['text_tex'][idx])
            how = f"text repaint ({cfg['text_tex'][idx]})"
        elif idx in cfg.get('solid_tex', set()):
            new = solid(im, cfg['attire'], noise=8)
            how = 'solid (logo removed)'
        elif idx in cfg.get('tights_tex', set()):
            new = repaint_tights(im, cfg)
            how = 'tights repaint (wind streaks)'
        elif idx in cfg.get('pad_top', {}):
            new = skin_shift(im, cfg['skin'])
            rows = cfg['pad_top'][idx]
            d = ImageDraw.Draw(new)
            d.rectangle([0, 0, new.width - 1, rows - 1], fill=(18, 18, 22))
            how = f'pad top {rows} rows solid dark (logo removed)'
        elif idx in cfg.get('patch_spots', {}):
            new = skin_shift(im, cfg['skin'])
            fx0, fy0, fx1, fy1 = cfg['patch_spots'][idx]
            new = paint_skin_patch(new, (int(new.width * fx0), int(new.height * fy0),
                                          int(new.width * fx1), int(new.height * fy1)), cfg['skin'])
            how = 'skin-shift + mark patched over'
        elif idx in cfg.get('chest_hair_tex', set()):
            # Chest hair + dense baked pec shading magnify into blocky speckles,
            # but a FLAT paint is worse: with no texture detail the faceted
            # N64 geometry shades in visible blocks. So: flat skin + SOFT
            # muscle shading (blurred, low contrast) — reads as pecs, not hair.
            from PIL import ImageFilter
            base = solid(im, cfg['skin'], noise=4)
            W, H = base.size
            shade = Image.new('L', (W, H), 0)
            d = ImageDraw.Draw(shade)
            # soft pec ellipses + sternum line + edge vignette (dark = shade)
            # Strong enough to dominate the faceted-geometry shading (the
            # 10% version was invisible next to the facet blocks; the original
            # HBK chest hid its facets with strong shading too).
            d.ellipse([W * 0.08, H * 0.10, W * 0.48, H * 0.62], fill=55)
            d.ellipse([W * 0.52, H * 0.10, W * 0.92, H * 0.62], fill=55)
            d.rectangle([W * 0.47, 0, W * 0.53, H], fill=35)
            d.rectangle([0, 0, W, H * 0.06], fill=30)
            for ay in (0.68, 0.80, 0.92):  # abs lines, lower chest
                d.rectangle([W * 0.20, H * ay, W * 0.80, H * ay + 1], fill=40)
            shade = shade.filter(ImageFilter.GaussianBlur(radius=2))
            px = base.load()
            sp = shade.load()
            for y in range(H):
                for x in range(W):
                    s = sp[x, y]
                    if s:
                        r, g, b = px[x, y]
                        px[x, y] = (max(0, r - s), max(0, g - s), max(0, b - s))
            new = base
            how = 'flat skin + soft muscle shading (chest hair removed)'
        elif role in SKIN_ROLES or role == 'CHEST' or role == 'UPPER_LEG':
            new, how = body_recolor(im, cfg)
            how = f'{role} {how}'
        elif role in ATTIRE_ROLES:
            new = colorize(im, cfg['boots'] if role == 'BOOTS' else cfg['attire'])
            how = f'{role} colorize'
        else:
            new = skin_shift(im, cfg['skin'])
            how = f'{role} skin-shift (fallback)'
        if new is not None:
            fn = f'tex_{idx:02d}.png'
            new.save(os.path.join(outdir, fn))
            manifest['textures'][idx] = {'name': name, 'role': role, 'file': fn, 'how': how}
        else:
            manifest['textures'][idx] = {'name': name, 'role': role, 'file': None, 'how': how}
        print(f'  img {idx:>2} {role:<10} {how}')
    json.dump(manifest, open(os.path.join(outdir, 'manifest.json'), 'w'), indent=1)
    print(f'  -> {outdir}')


def main():
    for char, cfg in CHARACTERS.items():
        if ONLY and char not in ONLY:
            continue
        process(char, cfg)
    print('DONE')


if __name__ == '__main__':
    main()
