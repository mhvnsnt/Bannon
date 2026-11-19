"""Stick-Up kit graphics, all drawn in code (PIL/numpy). Fonts: Anton + Oswald (SIL OFL 1.1, build/fonts/).
Palette from his canon look (CANON_MODELS.md: shirtless, silver cross chain, pink cargo joggers, dreads)."""
import math, os, numpy as np
from PIL import Image, ImageDraw, ImageFont, ImageFilter
FONTS = os.path.join(os.path.dirname(__file__), '..', 'fonts') + '/'
PINK = (255, 45, 149); PINK_DEEP = (176, 0, 92); SILVER = (201, 206, 214); CHROME_HI = (250, 252, 255); INK = (10, 8, 12); WHITE = (255, 255, 255)
PALETTE = {'Cargo Pink': '#FF2D95', 'Deep Pink': '#B0005C', 'Chain Silver': '#C9CED6', 'Chrome Highlight': '#FAFCFF', 'Ink Black': '#0A080C'}
def anton(sz): return ImageFont.truetype(FONTS + 'Anton-Regular.ttf', sz)
def oswald(sz, w=600):
    f = ImageFont.truetype(FONTS + 'Oswald.ttf', sz)
    try: f.set_variation_by_axes([w])
    except Exception: pass
    return f
def vgrad(w, h, stops):
    y = np.linspace(0, 1, h); out = np.zeros((h, w, 3), np.float32)
    for c in range(3): out[..., c] = np.interp(y, [p for p, _ in stops], [col[c] for _, col in stops])[:, None]
    return out
def text_mask(text, font, tracking=0, stroke=0):
    d = ImageDraw.Draw(Image.new('L', (8, 8))); ws = [d.textlength(ch, font=font) for ch in text]
    asc, desc = font.getmetrics(); W = int(sum(ws) + tracking * max(0, len(text) - 1) + stroke * 4 + 40); H = asc + desc + stroke * 4 + 40
    m = Image.new('L', (W, H)); o = Image.new('L', (W, H)); dm, do = ImageDraw.Draw(m), ImageDraw.Draw(o); x = stroke * 2 + 20
    for ch, cw in zip(text, ws):
        dm.text((x, stroke * 2 + 20), ch, font=font, fill=255)
        if stroke: do.text((x, stroke * 2 + 20), ch, font=font, fill=255, stroke_width=stroke, stroke_fill=255)
        x += cw + tracking
    bb = (o if stroke else m).getbbox(); return m.crop(bb), (o.crop(bb) if stroke else m.crop(bb))
def chrome_text(text, font, stroke=8, tracking=4, glow=True):
    """Chrome-gradient fill (silver chain), hot-pink outline, soft pink glow. RGBA, cropped + padded."""
    m, o = text_mask(text, font, tracking, stroke); W, H = m.size
    g = vgrad(W, H, [(0, CHROME_HI), (0.42, (178, 186, 198)), (0.5, (92, 98, 112)), (0.56, (214, 220, 230)), (1, (120, 126, 140))])
    mm = np.asarray(m, np.float32) / 255; sh = np.roll(mm, 3, 0) - mm; g = np.clip(g - sh[..., None] * 70, 0, 255)
    oo = np.asarray(o, np.float32) / 255
    rgb = np.array(PINK, np.float32) * (1 - mm[..., None]) + g * mm[..., None]
    im = Image.fromarray(np.dstack([rgb, oo * 255]).astype(np.uint8), 'RGBA')
    pad = 40; S = Image.new('RGBA', (W + 2 * pad, H + 2 * pad), (0, 0, 0, 0))
    if glow:
        gm = Image.new('L', S.size); gm.paste(o, (pad, pad)); gm = gm.filter(ImageFilter.GaussianBlur(16))
        S.paste(PINK + (255,), (0, 0), gm.point(lambda v: int(v * 0.85)))
        sm = Image.new('L', S.size); sm.paste(o, (pad + 5, pad + 9)); sm = sm.filter(ImageFilter.GaussianBlur(6))
        S.paste((0, 0, 0, 255), (0, 0), sm.point(lambda v: int(v * 0.7)))
    S.alpha_composite(im, (pad, pad)); return S
def emblem(size=1024):
    """Original emblem: silver Latin cross (his chain pendant) with dreadlock strands draped over the crossbar,
    inside a chain-link ring, pink rim glow. Supersampled polygons."""
    S = 3; N = size * S; c = N / 2
    al = Image.new('L', (N, N)); col = Image.new('RGB', (N, N), INK); d = ImageDraw.Draw(al); dc = ImageDraw.Draw(col)
    # chain-link ring
    R = N * 0.44; n = 26
    for k in range(n):
        a = 2 * math.pi * k / n; x, y = c + R * math.cos(a), c + R * math.sin(a); lw, lh = N * 0.062, N * 0.034
        box = Image.new('L', (int(lw * 1.6), int(lw * 1.6))); bd = ImageDraw.Draw(box); bc = box.size[0] / 2
        bd.rounded_rectangle([bc - lw / 2, bc - lh / 2, bc + lw / 2, bc + lh / 2], radius=lh / 2, outline=255, width=int(N * 0.011))
        box = box.rotate(-math.degrees(a) + (90 if k % 2 else 0) * 0 + 90, resample=Image.BICUBIC)
        al.paste(255, (int(x - bc), int(y - bc)), box)
    # cross
    cw = N * 0.15; top = N * 0.17; bot = N * 0.83; bar_y = N * 0.36; bar_w = N * 0.50
    cross = [(c - cw / 2, top), (c + cw / 2, top), (c + cw / 2, bar_y - cw / 2), (c + bar_w / 2, bar_y - cw / 2), (c + bar_w / 2, bar_y + cw / 2),
             (c + cw / 2, bar_y + cw / 2), (c + cw / 2, bot), (c - cw / 2, bot), (c - cw / 2, bar_y + cw / 2), (c - bar_w / 2, bar_y + cw / 2),
             (c - bar_w / 2, bar_y - cw / 2), (c - cw / 2, bar_y - cw / 2)]
    cm = Image.new('L', (N, N)); ImageDraw.Draw(cm).polygon(cross, fill=255)
    # dread strands draped over the crossbar (thick wavy ropes, pink with dark core)
    dm = Image.new('L', (N, N)); dd = ImageDraw.Draw(dm)
    for k, x0 in enumerate(np.linspace(c - bar_w * 0.42, c + bar_w * 0.42, 9)):
        L = N * (0.22 + 0.06 * ((k * 7) % 3)); pts = []
        for t in np.linspace(0, 1, 40):
            pts.append((x0 + math.sin(t * 5.5 + k) * N * 0.012 + (x0 - c) * t * 0.25, bar_y - cw * 0.6 + t * L))
        dd.line(pts, fill=255, width=int(N * 0.026), joint='curve')
        for p in (pts[0], pts[-1]): dd.ellipse([p[0] - N * 0.013, p[1] - N * 0.013, p[0] + N * 0.013, p[1] + N * 0.013], fill=255)
    # compose colours: ring silver, cross chrome gradient, dreads pink w/ dark outline
    g = vgrad(N, N, [(0, CHROME_HI), (0.45, (170, 178, 190)), (0.52, (96, 102, 116)), (0.6, (215, 220, 230)), (1, (130, 136, 150))])
    out = np.zeros((N, N, 4), np.float32)
    ring = np.asarray(al, np.float32)[..., None] / 255
    out[..., :3] += g * ring; out[..., 3:] = np.maximum(out[..., 3:], ring)
    crs = np.asarray(cm.filter(ImageFilter.MaxFilter(int(N * 0.018) | 1)), np.float32)[..., None] / 255   # pink outline
    out[..., :3] = out[..., :3] * (1 - crs) + np.array(PINK, np.float32) * crs; out[..., 3:] = np.maximum(out[..., 3:], crs)
    ci = np.asarray(cm, np.float32)[..., None] / 255
    out[..., :3] = out[..., :3] * (1 - ci) + g * ci
    dro = np.asarray(dm.filter(ImageFilter.MaxFilter(int(N * 0.012) | 1)), np.float32)[..., None] / 255
    out[..., :3] = out[..., :3] * (1 - dro) + np.array(INK, np.float32) * dro; out[..., 3:] = np.maximum(out[..., 3:], dro)
    di = np.asarray(dm, np.float32)[..., None] / 255
    dg = vgrad(N, N, [(0, (255, 120, 190)), (0.5, PINK), (1, PINK_DEEP)])
    out[..., :3] = out[..., :3] * (1 - di) + dg * di
    out[..., 3] *= 255
    im = Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), 'RGBA').resize((size, size), Image.LANCZOS)
    glow = Image.new('RGBA', im.size, (0, 0, 0, 0)); gm = im.getchannel('A').filter(ImageFilter.GaussianBlur(size * 0.02))
    glow.paste(PINK + (255,), (0, 0), gm.point(lambda v: int(v * 0.6))); glow.alpha_composite(im); return glow
def logo(width=1400):
    """STICK UP wordmark: chrome Anton with pink outline/glow, emblem as the 'I'-less badge to the left? -> stacked: emblem above word."""
    t = chrome_text('STICK UP', anton(260), stroke=10, tracking=10)
    k = width / t.width; t = t.resize((int(t.width * k), int(t.height * k)), Image.LANCZOS); return t
def name_plate(w=1600, h=420):
    im = Image.new('RGBA', (w, h), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.polygon([(40, 30), (w - 10, 30), (w - 70, h - 30), (10, h - 30)], fill=INK + (235,))
    d.polygon([(40, 30), (w - 10, 30), (w - 18, 52), (34, 52)], fill=PINK + (255,))
    d.line([(10, h - 30), (w - 70, h - 30)], fill=SILVER + (255,), width=6)
    e = emblem(330); im.alpha_composite(e, (30, 50))
    lg = logo(1050); im.alpha_composite(lg, (360, 40))
    f = oswald(46, 600); txt = 'AMERICUS, GEORGIA'
    d.text((400, h - 112), txt, font=f, fill=WHITE + (255,))
    return im
def lower_third(w=1500):
    """Titantron lower-third name card: STICK UP / AMERICUS, GEORGIA / 6'1\" / 155 LBS (owner-locked billing)."""
    h = 250; im = Image.new('RGBA', (w, h), (0, 0, 0, 0)); d = ImageDraw.Draw(im)
    d.polygon([(0, 24), (w, 24), (w - 60, h), (0, h)], fill=(8, 6, 10, 225))
    d.rectangle([0, 14, w, 24], fill=PINK + (255,)); d.rectangle([0, h - 6, w - 58, h], fill=SILVER + (255,))
    e = emblem(200); im.alpha_composite(e, (14, 38))
    nm = chrome_text('STICK UP', anton(118), stroke=6, tracking=6, glow=False); im.alpha_composite(nm, (205, 6))
    f = oswald(42, 600); x = 232; y = 176
    for i, item in enumerate(['AMERICUS, GEORGIA', '6\'1"', '155 LBS']):
        d.text((x, y), item, font=f, fill=WHITE + (255,)); x += d.textlength(item, font=f) + 24
        if i < 2: d.text((x - 16, y), '|', font=f, fill=PINK + (255,)); x += 14
    return im
def finisher_title(name, sub='FINISHER'):
    t = chrome_text(name, anton(200), stroke=9, tracking=8)
    s = Image.new('RGBA', (t.width, t.height + 90), (0, 0, 0, 0)); d = ImageDraw.Draw(s); f = oswald(54, 700)
    tw = d.textlength(sub, font=f); d.rectangle([(t.width - tw) / 2 - 24, 4, (t.width + tw) / 2 + 24, 78], fill=PINK + (255,))
    d.text(((t.width - tw) / 2, 2), sub, font=f, fill=INK + (255,)); s.alpha_composite(t, (0, 74)); return s
def tagline(text):
    return chrome_text(text, anton(132), stroke=7, tracking=6)
def tron_texture(kind, w=1920, h=1080):
    """Titantron screen content (emissive): 'emblem' tease or 'name' reveal."""
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32); r = np.hypot((xx - w / 2) / w, (yy - h / 2) / h)
    bg = np.zeros((h, w, 3), np.float32); bg += np.array(PINK_DEEP, np.float32) * np.clip(0.9 - r * 1.7, 0, 1)[..., None] * 0.8
    stripes = ((xx + yy * 0.6) // 40 % 2 == 0)[..., None] * 0.06; bg = bg * (1 + stripes)
    im = Image.fromarray(np.clip(bg, 0, 255).astype(np.uint8)).convert('RGBA')
    if kind == 'emblem':
        e = emblem(860); im.alpha_composite(e, ((w - 860) // 2, (h - 860) // 2))
    else:
        e = emblem(420); im.alpha_composite(e, ((w - 420) // 2, 40))
        lg = logo(1500); im.alpha_composite(lg, ((w - lg.width) // 2, 450))
        d = ImageDraw.Draw(im); f = oswald(70, 600); t = 'AMERICUS, GEORGIA'; d.text(((w - d.textlength(t, font=f)) / 2, 860), t, font=f, fill=WHITE)
    # LED scan lines
    a = np.asarray(im.convert('RGB'), np.float32); a[::4] *= 0.72; return Image.fromarray(a.astype(np.uint8))
if __name__ == '__main__':
    out = os.path.join(os.path.dirname(__file__), '..', 'tex')
    tron_texture('emblem').save(out + '/tron_emblem.png'); tron_texture('name').save(out + '/tron_name.png'); print('textures ok')
