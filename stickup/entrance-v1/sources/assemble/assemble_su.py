"""Stick-Up entrance v1 assembler. Reads edit.json (EDL + overlays), pulls ENG frames, composites
code-drawn graphics (post/gfx_su.py), pipes to ffmpeg, muxes the owner's official 50s cut.
In-place fix: edit edit.json (or re-render ONE shot folder) and re-run; nothing else regenerates.
Usage: python3 assemble_su.py edit.json out.mp4 [--vertical]"""
import json, sys, os, subprocess, glob, numpy as np
from PIL import Image, ImageEnhance, ImageFilter
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.join(HERE, '..', 'post'))
import gfx_su as G
ED = json.load(open(sys.argv[1])); OUT = sys.argv[2]; VERT = '--vertical' in sys.argv
W, H = (1080, 1920) if VERT else (1920, 1080); FPS = ED['fps']; N = ED['frames']
def find(id_):
    for root in ED['frame_roots']:
        d = os.path.join(root, id_)
        if os.path.isdir(d) and glob.glob(d + '/f_*.png'): return d
    return None
def fit(im):
    if not VERT: return im.resize((W, H), Image.LANCZOS) if im.size != (W, H) else im
    w, h = im.size; cw = int(h * W / H); x = (w - cw) // 2
    return im.crop((x, 0, x + cw, h)).resize((W, H), Image.LANCZOS)
def scale_to(im, w): k = w / im.width; return im.resize((int(im.width * k), int(im.height * k)), Image.LANCZOS)
cache = {}
def ov(key, fn):
    if key not in cache: cache[key] = fn()
    return cache[key]
def ease(x): x = min(1, max(0, x)); return x * x * (3 - 2 * x)
def paste_alpha(base, im, xy, a):
    if a <= 0: return
    if a < 1: im = im.copy(); im.putalpha(im.getchannel('A').point(lambda v: int(v * a)))
    base.alpha_composite(im, (int(xy[0]), int(xy[1])))
card = None
def end_card(i0, i):
    global card
    if card is None:
        bg = Image.new('RGBA', (W, H), G.INK + (255,))
        glow = Image.fromarray(np.clip(G.vgrad(W, H, [(0, (40, 0, 22)), (0.6, (10, 8, 12)), (1, (60, 0, 34))]), 0, 255).astype(np.uint8)).convert('RGBA'); bg = glow
        hero_p = find('SU_CARD_STILL_V' if VERT else 'SU_CARD_STILL')
        if hero_p:
            hero = Image.open(sorted(glob.glob(hero_p + '/f_*.png'))[0]).convert('RGBA')
            # transparent-stage still: key out near-black if no alpha
            if hero.getchannel('A').getextrema()[0] == 255:
                a = np.asarray(hero.convert('L'), np.float32); al = np.clip((a - 6) * 12, 0, 255).astype(np.uint8); hero.putalpha(Image.fromarray(al))
            if VERT: hero = scale_to(hero, W); bg.alpha_composite(hero, (0, H - hero.height - 260))
            else: hero = scale_to(hero, int(W * 0.62)); bg.alpha_composite(hero, (W - hero.width + 60, (H - hero.height) // 2))
        lg = scale_to(G.logo(1400), int(W * (0.86 if VERT else 0.5))); em = G.emblem(260 if VERT else 300)
        if VERT:
            bg.alpha_composite(em, ((W - em.width) // 2, 120)); bg.alpha_composite(lg, ((W - lg.width) // 2, 400))
        else:
            bg.alpha_composite(em, (120, 120)); bg.alpha_composite(lg, (110, 430))
        from PIL import ImageDraw
        d = ImageDraw.Draw(bg); f = G.oswald(46 if VERT else 50, 600); f2 = G.oswald(40, 500)
        lines = [('"THE ENIGMATIC GANGSTER"', f, G.PINK), ('"THE FLAMBOYANT FLEXER"', f, G.PINK), ('AMERICUS, GEORGIA  |  6\'1"  |  155 LBS', f2, G.WHITE)]
        y = (400 + lg.height + 40) if VERT else (430 + lg.height + 50)
        for t, ft, c in lines:
            x = (W - d.textlength(t, font=ft)) / 2 if VERT else 130
            d.text((x, y), t, font=ft, fill=c + (255,)); y += 66
        card = bg
    im = card.copy(); t = (i - i0) / FPS; T = (N - i0) / FPS
    fade = min(1, max(0, (T - t) / 0.6)); fin = ease(t / 0.35)
    a = np.asarray(im.convert('RGB'), np.float32) * fade * fin
    return Image.fromarray(a.astype(np.uint8)).convert('RGBA')
def frame(i):
    s = next(s for s in ED['shots'] if s['f0'] <= i <= s['f1']); k = i - s['f0']; t = k / FPS
    if s['id'] == 'BLACK': return Image.new('RGBA', (W, H), (0, 0, 0, 255))
    if s['id'] == 'END_CARD': return end_card(s['f0'], i)
    d = find(s['id']); fs = sorted(glob.glob(d + '/f_*.png'))
    im = fit(Image.open(fs[min(k, len(fs) - 1)]).convert('RGBA'))
    for o in s.get('overlays', []):
        kind = o['kind']; o0 = o.get('t0', 0); dt = t - o0
        if dt < 0: continue
        if kind == 'grade_sil':
            im = ImageEnhance.Brightness(ImageEnhance.Contrast(im).enhance(1.5)).enhance(0.55)
        elif kind == 'lower_third':
            lt = ov('lt', lambda: scale_to(G.lower_third(), int(W * (0.95 if VERT else 0.72))))
            x = -lt.width + (lt.width + (30 if VERT else 80)) * ease(dt / 0.35); paste_alpha(im, lt, (x, H - lt.height - (420 if VERT else 90)), 1)
        elif kind == 'finisher':
            ft = ov('fin' + o['text'], lambda: scale_to(G.finisher_title(o['text']), int(W * 0.9 if VERT else W * 0.62)))
            sc = 1.25 - 0.25 * ease(dt / 0.2); f2 = ft.resize((int(ft.width * sc), int(ft.height * sc)), Image.LANCZOS)
            paste_alpha(im, f2, ((W - f2.width) / 2, H * (0.62 if VERT else 0.58) - f2.height / 2), ease(dt / 0.12))
        elif kind == 'tagline':
            if 'until' in o and t > o['until']: continue
            tg = ov('tag' + o['text'], lambda: scale_to(G.tagline(o['text']), int(W * 0.92 if VERT else W * 0.7)))
            paste_alpha(im, tg, ((W - tg.width) / 2, H * (0.72 if VERT else 0.74) - tg.height / 2), ease(dt / 0.15))
        elif kind == 'flash':
            a = max(0, 1 - dt / o.get('dur', 0.2))
            if a > 0: im = Image.blend(im, Image.new('RGBA', (W, H), (255, 255, 255, 255)), a * 0.85)
    if s.get('fade_in') and t < s['fade_in']:
        im = Image.blend(Image.new('RGBA', (W, H), (0, 0, 0, 255)), im, t / s['fade_in'])
    return im
tmp = OUT + '.video.mp4'
p = subprocess.Popen(['ffmpeg', '-y', '-v', 'error', '-f', 'rawvideo', '-pix_fmt', 'rgb24', '-s', f'{W}x{H}', '-r', str(FPS), '-i', '-',
                      '-c:v', 'libx264', '-preset', 'medium', '-crf', '20', '-pix_fmt', 'yuv420p', tmp], stdin=subprocess.PIPE)
for i in range(N):
    p.stdin.write(frame(i).convert('RGB').tobytes())
    if i % 150 == 0: print('frame', i, flush=True)
p.stdin.close(); assert p.wait() == 0
subprocess.check_call(['ffmpeg', '-y', '-v', 'error', '-i', tmp, '-i', ED['audio'], '-map', '0:v', '-map', '1:a', '-c:v', 'copy', '-c:a', 'aac', '-b:a', '192k',
                       '-t', f"{N / FPS:.3f}", '-af', f"afade=t=out:st={N / FPS - 0.5:.3f}:d=0.5", OUT]); os.remove(tmp); print('wrote', OUT)
