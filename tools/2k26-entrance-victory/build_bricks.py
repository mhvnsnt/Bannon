#!/usr/bin/env python3
"""Build the 2K26 entrance v2 + victory bricks from the data files.

Reads assets/creation/wwe2k26-*.json, compacts them into the inline DATA
payloads, inlines composer-core.js, and writes:
  tools/bricks-2k26/BANNON_2K26_ENTRANCE.html  (v2 — replaces the v1 brick)
  tools/bricks-2k26/BANNON_2K26_VICTORY.html   (new)

Usage: python3 build_bricks.py   (run from this directory, or from the repo root)
"""
import json, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
# repo root = 3 levels up from tools/2k26-entrance-victory
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(HERE)))
# when run from the workdir staging tree, ROOT is the staging root instead
if not os.path.exists(os.path.join(ROOT, 'assets')):
    ROOT = os.path.dirname(HERE)  # staging: repo-files/
    while not os.path.exists(os.path.join(ROOT, 'assets')):
        parent = os.path.dirname(ROOT)
        if parent == ROOT:
            break
        ROOT = parent
ASSETS = os.path.join(ROOT, 'assets', 'creation')
TPL = os.path.join(HERE, 'brick_tpl')
OUT = os.path.join(ROOT, 'tools', 'bricks-2k26')
os.makedirs(OUT, exist_ok=True)

def load(name):
    with open(os.path.join(ASSETS, name)) as f:
        return json.load(f)

def main():
    timelines = load('wwe2k26-entrance-timelines.json')
    titan = load('wwe2k26-titantrons.json')
    assignments = load('wwe2k26-entrance-assignments.json')
    victory = load('wwe2k26-victory-registry.json')
    tron = load('wwe2k26-tron-setup.json')
    names = load('wwe2k26-entrance-names.json')
    chases = load('wwe2k26-lightshow-chases.json')
    pyro = load('wwe2k26-pyro-index.json')

    motions = [[m['motion_id'], m['seconds'], m['body_clip'], m['named'],
                m['camera_cuts'], sum(m['r_events'].values())]
               for m in timelines['motions']]
    titantrons = titan['titantrons']
    s8 = assignments['sections']['8']
    # assignments inline: [id, motion, title, mitb, doubleTitle, music, gfx]
    assign_inline = [[r[0], r[3], r[4], r[5], r[6], r[7], r[8]] for r in s8]
    vrows = victory['rows']
    # victory inline for the entrance brick: [wrestlerId, face, heel, titleFace, titleHeel]
    vict_inline = [[r[0], r[4], r[5], r[6], r[7]] for r in vrows]
    # inline only char + tag rows; 'cre' (created-superstar slots 0-100) would
    # collide with charIds in the flat lookup — they live in the JSON file.
    tron_inline = [[r[1], r[3], r[11]] for r in tron['rows']
                   if r[1] is not None and r[11] in ('char', 'tag')]
    pyro_groups = sorted(int(k) for k in pyro['groups'])

    ent_data = {
        'motions': motions,
        'titantrons': titantrons,
        'assignments': assign_inline,
        'teamEntrances': len(assignments['sections']['7']),
        'victory': vict_inline,
        'tronSetup': tron_inline,
        'chases': chases['chases'],
        'pyroGroups': pyro_groups,
        'communityNames': names['total'],
    }
    vic_data = {
        'rows': [[r[0], r[4], r[5], r[6], r[7], r[8]] for r in vrows],
        'durations': [[m['motion_id'], m['seconds']] for m in timelines['motions']],
    }

    with open(os.path.join(HERE, 'composer-core.js')) as f:
        composer = f.read()

    for tpl_name, out_name, data in [
            ('BANNON_2K26_ENTRANCE.html.tpl', 'BANNON_2K26_ENTRANCE.html', ent_data),
            ('BANNON_2K26_VICTORY.html.tpl', 'BANNON_2K26_VICTORY.html', vic_data)]:
        with open(os.path.join(TPL, tpl_name)) as f:
            tpl = f.read()
        payload = 'var DATA = ' + json.dumps(data, separators=(',', ':')) + ';'
        html = tpl.replace('/* __DATA_JSON__ */', payload)
        html = html.replace('/* __COMPOSER_CORE__ */', composer)
        out_path = os.path.join(OUT, out_name)
        with open(out_path, 'w') as f:
            f.write(html)
        print(out_name, os.path.getsize(out_path), 'bytes')

if __name__ == '__main__':
    main()
