"""Parse EVERY param <HEXID>/<SUB>/0000.bin -> clip inventory with
(motion, variant, role, yma, name, take). Verify yanm filename mapping."""
import os, json, subprocess, re
from collections import Counter

ROOT = os.path.expanduser('~/workspace/pac-toolchain/unpack-moves/ingame')
files = subprocess.check_output(
    ['find', ROOT, '-path', '*_param/*', '-name', '0000.bin'],
    text=True).splitlines()
print('0000.bin files:', len(files))

inv = []  # one row per param subdir
bad = 0
for f in files:
    parts = f.split(os.sep)
    # find motion hex dir: parent of the numeric subdir, which is parent of 0000.bin
    subdir = parts[-2]
    hexid = parts[-3]
    if not re.fullmatch(r'\d{4}', subdir):
        bad += 1; continue
    if not re.fullmatch(r'[0-9A-Fa-f]{4,8}', hexid):
        bad += 1; continue
    cat = None
    for p in parts:
        if p.endswith('_param'):
            cat = p.replace('_param', '')
    try:
        txt = open(f, 'rb').read().decode('ascii')
    except Exception:
        bad += 1; continue
    lines = [l.strip() for l in txt.splitlines()]
    # schema: lines[0..3] flags, [4]=motion id, [5]=variant, [6]=role, [7]=seq id,
    # [8]=.yma, [9]=name, [10]=take (may be empty/absent)
    row = {'category': cat, 'hexid': hexid.upper(), 'subdir': subdir,
           'param_path': f}
    try:
        row['motion_id'] = int(lines[4])
        row['variant'] = int(lines[5])
        row['role'] = int(lines[6])
        row['seq'] = int(lines[7])
    except (ValueError, IndexError):
        bad += 1; continue
    row['yma'] = lines[8] if len(lines) > 8 else ''
    row['name'] = lines[9] if len(lines) > 9 else ''
    row['take'] = lines[10] if len(lines) > 10 else ''
    inv.append(row)
print('parsed rows:', len(inv), 'skipped:', bad)
print('roles:', Counter(r['role'] for r in inv))
print('yma letters:', Counter((r['yma'].split('.')[0][-5:-3] if r['yma'] else '?') for r in inv).most_common(12))
# check motion_id == int(hexid,16)?
mism = [r for r in inv if r['motion_id'] != int(r['hexid'], 16)]
print('motion_id != hexid mismatches:', len(mism), mism[:5])

# verify filename mapping: yanm file f"{variant:04X}{role:04X}.yanm" exists in the mpc dir
cat_idx = json.load(open('motion_index.json'))
clips = cat_idx['clips_by_key']
def norm_cat(c):
    c = c.replace('_param', '').replace('_mpc', '')
    c = c.replace('mot_patch_', 'patch_').replace('mot_', '')
    return c
cm = {}
for k, v in clips.items():
    c, hx = k.split('/', 1)
    cm[(norm_cat(c), hx.upper())] = {x['file'] for x in v}
ok = 0; missing = []
for r in inv:
    key = (r['category'], r['hexid'])
    expect = f"{r['variant']:04X}{r['role']:04X}.yanm"
    if key in cm and expect in cm[key]:
        ok += 1
    else:
        missing.append((r['category'], r['hexid'], r['subdir'], expect))
print('filename mapping verified:', ok, '/', len(inv), 'missing:', len(missing))
print('missing sample:', missing[:10])
json.dump(inv, open('clip_inventory.json', 'w'))
print('wrote clip_inventory.json')
