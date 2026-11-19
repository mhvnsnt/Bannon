import sys, json, glob, os
from PIL import Image, ImageDraw
d, out = sys.argv[1], sys.argv[2]
cols = int(sys.argv[3]) if len(sys.argv) > 3 else 4
T = {t['frame']: t for t in json.load(open(os.path.join(d, 'telemetry.json')))}
fs = sorted(glob.glob(os.path.join(d, '0*.jpg')))
w, h = 400, 225
rows = (len(fs) + cols - 1) // cols
W = Image.new('RGB', (w*cols, (h+34)*rows), (12,12,12))
for i, f in enumerate(fs):
    im = Image.open(f).resize((w, h)); t = T.get(os.path.basename(f), {})
    x, y = (i % cols)*w, (i//cols)*(h+34)
    W.paste(im, (x, y))
    dr = ImageDraw.Draw(W)
    parts = []
    for ff in t.get('f', [])[:2]:
        s = ff['n'][:6] + ':' + (ff['ph'] if ff['ent'] and ff['ph'] else ff['zone'])
        if ff['hold']: s += ' HELD'
        if ff['vis'] is False: s += ' INVIS'
        parts.append(s + '(%.1f,%.1f)' % (ff['x'], ff['z']))
    dr.text((x+3, y+h+2), '%s t=%.1f %s' % (os.path.basename(f)[:-4], t.get('t', 0), t.get('gs', '')), fill=(255,220,80))
    dr.text((x+3, y+h+17), '  '.join(parts)[:70], fill=(200,230,255))
W.save(out, quality=82)
print(out, len(fs))
