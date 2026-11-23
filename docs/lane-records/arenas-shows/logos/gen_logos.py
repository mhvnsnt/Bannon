#!/usr/bin/env python3
"""Method (b): hand-crafted vector show logos (SVG source, 512x512, transparent bg).

One logo per Bannon show (17 ARENA_PRESETS). Each logo = geometric mark +
wordmark + tagline, in the show's own accent colors from ARENA_PRESETS /
PROMO_VIBES. SVG is the source of truth; PNGs are rendered from these via
headless Chromium (render_svg.py) so the raster can never drift from the vector.
"""
import json, os

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, 'src')
shows = json.load(open(os.path.join(HERE, 'src', 'shows.json')))['shows']

def shade(hexcol, f):
    h = hexcol.lstrip('#')
    r, g, b = (int(h[i:i+2], 16) for i in (0, 2, 4))
    return '#%02x%02x%02x' % (max(0, min(255, int(r*f))), max(0, min(255, int(g*f))), max(0, min(255, int(b*f))))

def mark_svg(mark, acc, dark, cx=256):
    """Geometric mark, drawn in the 512x512 canvas, roughly y 56..240."""
    if mark == 'chevrons':  # BUC: three gold chevrons = underground arch layers
        return f'''<g fill="none" stroke="{acc}" stroke-width="22" stroke-linejoin="round" stroke-linecap="round">
  <path d="M {cx-130} 200 L {cx} 84 L {cx+130} 200"/>
  <path d="M {cx-100} 236 L {cx} 140 L {cx+100} 236" stroke="{acc}" stroke-width="18" opacity="0.75"/>
  <path d="M {cx-70} 268 L {cx} 192 L {cx+70} 268" stroke-width="14" opacity="0.85"/></g>
  <circle cx="{cx}" cy="150" r="16" fill="{acc}"/>'''
    if mark == 'triangle':  # BANNON: architect set-square + compass point
        return f'''<g>
  <path d="M {cx} 64 L {cx+118} 250 L {cx-118} 250 Z" fill="none" stroke="{acc}" stroke-width="20" stroke-linejoin="round"/>
  <path d="M {cx} 108 L {cx+72} 218 L {cx-72} 218 Z" fill="{acc}" opacity="0.9"/>
  <circle cx="{cx}" cy="196" r="14" fill="{dark}"/>
  <line x1="{cx-118}" y1="250" x2="{cx+118}" y2="250" stroke="{acc}" stroke-width="10"/></g>'''
    if mark == 'starburst':  # AWE: radiating star
        pts = []
        import math
        for i in range(24):
            r = 108 if i % 2 == 0 else 52
            a = math.pi * i / 12 - math.pi / 2
            pts.append(f"{cx + r*math.cos(a):.0f},{158 + r*math.sin(a):.0f}")
        return f'''<polygon points="{' '.join(pts)}" fill="{acc}"/>
  <circle cx="{cx}" cy="158" r="34" fill="{dark}"/>'''
    if mark == 'risingsun':  # JPCW: rising sun disc + rays
        rays = ''.join(
            f'<line x1="{cx + 86*__import__("math").cos(a):.0f}" y1="{196 + 86*__import__("math").sin(a):.0f}" '
            f'x2="{cx + 122*__import__("math").cos(a):.0f}" y2="{196 + 122*__import__("math").sin(a):.0f}"/>'
            for a in [-2.6, -2.1, -1.57, -1.05, -0.52])
        return f'''<g stroke="{acc}" stroke-width="14" stroke-linecap="round">{rays}</g>
  <path d="M {cx-84} 196 A 84 84 0 0 1 {cx+84} 196 Z" fill="{acc}"/>
  <rect x="{cx-120}" y="196" width="240" height="12" fill="{acc}"/>'''
    if mark == 'bolt':  # NWC: renegade lightning slash
        return f'''<polygon points="{cx+30},56 {cx-70},196 {cx-6},196 {cx-34},268 {cx+74},128 {cx+6},128" fill="{acc}"/>
  <line x1="{cx-130}" y1="268" x2="{cx+130}" y2="268" stroke="{acc}" stroke-width="8"/>
  <line x1="{cx-130}" y1="92" x2="{cx+130}" y2="92" stroke="{dark}" stroke-width="8"/>'''
    if mark == 'mask':  # LUCHA: lucha mask — angled eye slits, straight mouth, center seam
        return f'''<g>
  <path d="M {cx} 52 C {cx+96} 52 {cx+112} 130 {cx+112} 178 C {cx+112} 236 {cx+58} 272 {cx} 272 C {cx-58} 272 {cx-112} 236 {cx-112} 178 C {cx-112} 130 {cx-96} 52 {cx} 52 Z" fill="{acc}"/>
  <path d="M {cx-78} 138 L {cx-26} 158 L {cx-32} 182 L {cx-80} 166 Z" fill="{dark}"/>
  <path d="M {cx+78} 138 L {cx+26} 158 L {cx+32} 182 L {cx+80} 166 Z" fill="{dark}"/>
  <path d="M {cx} 52 L {cx} 120" stroke="{dark}" stroke-width="12"/>
  <path d="M {cx-34} 224 L {cx+34} 224" stroke="{dark}" stroke-width="12" stroke-linecap="round"/>
  <circle cx="{cx}" cy="116" r="10" fill="{dark}"/></g>'''
    if mark == 'sun':  # RISING: red sun disc with ring
        return f'''<circle cx="{cx}" cy="162" r="96" fill="{acc}"/>
  <circle cx="{cx}" cy="162" r="118" fill="none" stroke="{acc}" stroke-width="10" opacity="0.6"/>
  <circle cx="{cx}" cy="162" r="138" fill="none" stroke="{acc}" stroke-width="5" opacity="0.35"/>'''
    if mark == 'leaf':  # MAPLE: maple leaf — classic 5-lobe silhouette + stem
        half = [(0,-104),(10,-76),(30,-88),(26,-60),(64,-66),(48,-34),(88,-30),
                (58,-6),(74,14),(36,12),(34,44),(10,32),(8,56)]
        pts = half + [(-x, y) for x, y in reversed(half[1:])]
        poly = ' '.join(f"{cx+x},{162+y}" for x, y in pts)
        return f'''<g fill="{acc}">
  <polygon points="{poly}"/>
  <path d="M {cx-7} 216 L {cx+7} 216 L {cx+12} 258 L {cx-12} 258 Z"/></g>'''
    if mark == 'hexagon':  # IRONDOJO: iron hexagon + bar
        import math
        pts = ' '.join(f"{cx + 104*math.cos(math.pi*i/3 - math.pi/6):.0f},{162 + 104*math.sin(math.pi*i/3 - math.pi/6):.0f}" for i in range(6))
        return f'''<polygon points="{pts}" fill="none" stroke="{acc}" stroke-width="18" stroke-linejoin="round"/>
  <rect x="{cx-58}" y="146" width="116" height="32" rx="6" fill="{acc}"/>
  <rect x="{cx-14}" y="178" width="28" height="34" fill="{acc}"/>'''
    if mark == 'plate':  # SANDLOT: home plate
        return f'''<polygon points="{cx-96},84 {cx+96},84 {cx+96},176 {cx},252 {cx-96},176" fill="{acc}"/>
  <circle cx="{cx}" cy="150" r="34" fill="{dark}"/>
  <circle cx="{cx}" cy="150" r="34" fill="none" stroke="#ffffff" stroke-width="4" opacity="0.5"/>'''
    if mark == 'octagon':  # OCTAGON: cage octagon
        import math
        pts = ' '.join(f"{cx + 112*math.cos(math.pi*i/4 + math.pi/8):.0f},{162 + 112*math.sin(math.pi*i/4 + math.pi/8):.0f}" for i in range(8))
        pts2 = ' '.join(f"{cx + 78*math.cos(math.pi*i/4 + math.pi/8):.0f},{162 + 78*math.sin(math.pi*i/4 + math.pi/8):.0f}" for i in range(8))
        return f'''<polygon points="{pts}" fill="none" stroke="{acc}" stroke-width="16" stroke-linejoin="round"/>
  <polygon points="{pts2}" fill="none" stroke="{acc}" stroke-width="6" opacity="0.6" stroke-linejoin="round"/>
  <circle cx="{cx}" cy="162" r="18" fill="{acc}"/>'''
    if mark == 'star':  # LEGACY: territory star + banner
        import math
        pts = []
        for i in range(10):
            r = 104 if i % 2 == 0 else 44
            a = math.pi * i / 5 - math.pi / 2
            pts.append(f"{cx + r*math.cos(a):.0f},{150 + r*math.sin(a):.0f}")
        return f'''<polygon points="{' '.join(pts)}" fill="{acc}"/>
  <rect x="{cx-120}" y="238" width="240" height="14" fill="{acc}"/>'''
    if mark == 'play':  # NETFED: play button + signal arcs
        return f'''<circle cx="{cx}" cy="162" r="102" fill="none" stroke="{acc}" stroke-width="16"/>
  <polygon points="{cx-28},104 {cx-28},220 {cx+64},162" fill="{acc}"/>
  <path d="M {cx+96} 108 A 120 120 0 0 1 {cx+96} 216" fill="none" stroke="{acc}" stroke-width="10" stroke-linecap="round" opacity="0.7"/>
  <path d="M {cx+128} 88 A 160 160 0 0 1 {cx+128} 236" fill="none" stroke="{acc}" stroke-width="8" stroke-linecap="round" opacity="0.4"/>'''
    if mark == 'target':  # PROVING: target + check, check detached at lower right
        return f'''<circle cx="{cx-16}" cy="158" r="96" fill="none" stroke="{acc}" stroke-width="14"/>
  <circle cx="{cx-16}" cy="158" r="62" fill="none" stroke="{acc}" stroke-width="12" opacity="0.8"/>
  <circle cx="{cx-16}" cy="158" r="30" fill="{acc}"/>
  <path d="M {cx+52} 216 L {cx+82} 250 L {cx+136} 178" fill="none" stroke="{acc}" stroke-width="18" stroke-linecap="round" stroke-linejoin="round"/>'''
    if mark == 'hood':  # STICKUP: pointed hooded cult figure, wide shoulders
        return f'''<g>
  <path d="M {cx} 48 C {cx+52} 78 {cx+92} 120 {cx+102} 178 L {cx+112} 256 L {cx-112} 256 L {cx-102} 178 C {cx-92} 120 {cx-52} 78 {cx} 48 Z" fill="{acc}"/>
  <ellipse cx="{cx}" cy="156" rx="48" ry="58" fill="{dark}"/>
  <circle cx="{cx-19}" cy="148" r="8" fill="{acc}"/>
  <circle cx="{cx+19}" cy="148" r="8" fill="{acc}"/>
  <path d="M {cx-14} 192 L {cx+14} 192" stroke="{acc}" stroke-width="6" stroke-linecap="round"/></g>'''
    if mark == 'star2':  # HOLLYWOOD: glam star + marquee dots
        import math
        pts = []
        for i in range(10):
            r = 96 if i % 2 == 0 else 40
            a = math.pi * i / 5 - math.pi / 2
            pts.append(f"{cx + r*math.cos(a):.0f},{150 + r*math.sin(a):.0f}")
        dots = ''.join(f'<circle cx="{cx + 132*math.cos(a):.0f}" cy="{150 + 132*math.sin(a):.0f}" r="7" fill="{acc}"/>' for a in [i*math.pi/6 for i in range(12)])
        return f'''<polygon points="{' '.join(pts)}" fill="{acc}"/>{dots}'''
    if mark == 'shuriken':  # SHINOBI: 4-point shuriken
        return f'''<g fill="{acc}">
  <polygon points="{cx},52 {cx+34},128 {cx+110},162 {cx+34},196 {cx},272 {cx-34},196 {cx-110},162 {cx-34},128"/>
  <polygon points="{cx},92 {cx+20},142 {cx+70},162 {cx+20},182 {cx},232 {cx-20},182 {cx-70},162 {cx-20},142" fill="{dark}" opacity="0.85"/>
  <circle cx="{cx}" cy="162" r="16" fill="{acc}"/></g>'''
    return ''

def logo_svg(s):
    acc, dark = s['accent'], shade(s['accent'], 0.45)
    label, tag = s['label'], s['tagline']
    # wordmark size: long labels shrink; textLength pins the final width to 448
    fs = 92 if len(label) <= 4 else (76 if len(label) <= 7 else (64 if len(label) <= 10 else 54))
    tag_fs = 30
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" viewBox="0 0 512 512">
  <!-- {s['id']} — {s['name']} | {s['tagline']} | accent {acc} | Bannon show logo, vector source -->
  <g font-family="DejaVu Sans, Liberation Sans, Arial, sans-serif">
  {mark_svg(s['mark'], acc, dark)}
  <text x="256" y="352" text-anchor="middle" font-size="{fs}" font-weight="bold" fill="{acc}"
        stroke="{dark}" stroke-width="2" paint-order="stroke" letter-spacing="2"
        textLength="448" lengthAdjust="spacingAndGlyphs">{label}</text>
  <line x1="56" y1="392" x2="456" y2="392" stroke="{acc}" stroke-width="4" opacity="0.8"/>
  <text x="256" y="436" text-anchor="middle" font-size="{tag_fs}" font-weight="bold" fill="#e8e8ee"
        letter-spacing="6" textLength="400" lengthAdjust="spacingAndGlyphs">{tag}</text>
  </g>
</svg>
'''

os.makedirs(OUT, exist_ok=True)
for s in shows:
    p = os.path.join(OUT, f"logo_{s['id'].lower()}.svg")
    open(p, 'w').write(logo_svg(s))
    print('wrote', p)
print(f'{len(shows)} SVG logos')
