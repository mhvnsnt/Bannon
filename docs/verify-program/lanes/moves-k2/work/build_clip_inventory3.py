"""v3: recover the 1,741 non-UTF8 rows with errors='replace'
(lines 4-8 are ASCII; only name/take lines carry non-UTF8 bytes)."""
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
    lines = [l.strip() for l in txt.splitlines()]
    try:
        mid = int(lines[4]); var = int(lines[5]); role = int(lines[6]); seq = int(lines[7])
    except (ValueError, IndexError):
        skipped['schema'] += 1; continue
    if len(lines) < 9 or not lines[8].endswith('.yma'):
        skipped['noyma'] += 1; continue
    inv.append({'category': cat, 'hexid': hexid.upper(), 'subdir': subdir.upper(),
                'motion_id': mid, 'variant': var, 'role': role, 'seq': seq,
                'yma': lines[8], 'name': lines[9] if len(lines) > 9 else '',
                'take': lines[10] if len(lines) > 10 else '',
                'param_path': f})
print('parsed:', len(inv), 'skipped:', dict(skipped))
keys = {(r['category'], r['hexid'], r['variant'], r['role']) for r in inv}
print('unique keys:', len(keys))
print('roles:', Counter(r['role'] for r in inv).most_common(14))
json.dump(inv, open('clip_inventory.json', 'w'))
print('wrote clip_inventory.json (final)')
