"""v4 (FINAL): filtered-lines parse -- find the .yma line, take the 4
numeric fields before it, name/take after it. Fixes v3's empty-line bug."""
import os, json, subprocess, re
from collections import Counter

ROOT = os.path.expanduser('~/workspace/pac-toolchain/unpack-moves/ingame')
files = subprocess.check_output(
    ['find', ROOT, '-path', '*_param/*', '-name', '0000.bin'],
    text=True).splitlines()
inv = []
skipped = Counter()
for f in files:
    parts = f.split(os.sep)
    subdir = parts[-2]; hexid = parts[-3]
    if not re.fullmatch(r'[0-9A-Fa-f]{4}', subdir):
        skipped['subdir'] += 1; continue
    if not re.fullmatch(r'[0-9A-Fa-f]{4,8}', hexid):
        skipped['hexid'] += 1; continue
    cat = None
    for p in parts:
        if p.endswith('_param'):
            cat = p.replace('_param', '')
    try:
        txt = open(f, 'rb').read().decode('utf-8', errors='replace')
    except Exception:
        skipped['decode'] += 1; continue
    lines = [l.strip() for l in txt.splitlines() if l.strip()]
    j = None
    for i, l in enumerate(lines):
        if l.endswith('.yma'):
            j = i; break
    if j is None or j < 4:
        skipped['noyma'] += 1; continue
    try:
        mid = int(lines[j-4]); var = int(lines[j-3]); role = int(lines[j-2]); seq = int(lines[j-1])
    except ValueError:
        skipped['schema'] += 1; continue
    name = lines[j+1] if j+1 < len(lines) else ''
    take = ''
    if j+2 < len(lines) and not lines[j+2].isdigit():
        take = lines[j+2]
    inv.append({'category': cat, 'hexid': hexid.upper(), 'subdir': subdir.upper(),
                'motion_id': mid, 'variant': var, 'role': role, 'seq': seq,
                'yma': lines[j], 'name': name, 'take': take, 'param_path': f})
print('parsed:', len(inv), 'skipped:', dict(skipped))
keys = {(r['category'], r['hexid'], r['variant'], r['role']) for r in inv}
print('unique keys:', len(keys))
print('roles:', Counter(r['role'] for r in inv).most_common(8))
# sanity: known rows
for r in inv:
    if r['category'] == '50' and r['hexid'] == 'C5C6' and r['subdir'] == '0001':
        print('C5C6/0001:', r['yma'], '| name:', repr(r['name']), '| take:', repr(r['take']))
    if r['category'] == '60' and r['hexid'] == 'EB92' and r['subdir'] == '0000':
        print('EB92/0000:', r['yma'], '| name:', repr(r['name']), '| take:', repr(r['take']))
json.dump(inv, open('clip_inventory.json', 'w'))
print('wrote clip_inventory.json (v4 FINAL)')
