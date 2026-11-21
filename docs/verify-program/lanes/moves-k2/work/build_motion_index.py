"""Build 2K19 motion index: param 0000.bin names + _mpc yanm clip files."""
import os, json, subprocess, re

ROOT = os.path.expanduser('~/workspace/pac-toolchain/unpack-moves/ingame')
OUT = 'motion_index.json'

# 1. param names: find all 0000.bin under *_param dirs (and diving_param etc.)
param_files = subprocess.check_output(
    ['find', ROOT, '-path', '*_param/*', '-name', '0000.bin'],
    text=True).splitlines()
# also diving_param top-level 0000.bin (not under a motion dir) - skip, no motion id
motions = {}  # (category, hexid) -> {name, yma, param_path}
unnamed = 0
for f in param_files:
    # path: .../<cat>_param/<hash>/<HEXID>/0000/0000.bin  (or .../diving_param/<hash>/0000.bin)
    parts = f.split(os.sep)
    try:
        i0000 = parts.index('0000')
    except ValueError:
        continue
    # motion hex dir is the part just before '0000'
    hexid = parts[i0000 - 1]
    if not re.fullmatch(r'[0-9A-Fa-f]{4,8}', hexid):
        continue
    # category: the *_param dir name
    cat = None
    for p in parts:
        if p.endswith('_param'):
            cat = p
    try:
        data = open(f, 'rb').read()
        txt = data.decode('ascii', errors='strict')
    except Exception:
        unnamed += 1
        continue
    lines = [l.strip() for l in txt.splitlines() if l.strip()]
    yma = None; name = None
    for j, l in enumerate(lines):
        if l.endswith('.yma'):
            yma = l
            if j + 1 < len(lines):
                name = lines[j + 1]
            break
    key = f"{cat}/{hexid}"
    if yma is None:
        unnamed += 1
        motions.setdefault(key, {'category': cat, 'hexid': hexid, 'name': None,
                                 'yma': None, 'param_path': f})
    else:
        motions[key] = {'category': cat, 'hexid': hexid, 'name': name,
                        'yma': yma, 'param_path': f}
print('param motion dirs:', len(motions), 'unnamed/no-yma:', unnamed)

# 2. yanm clips per motion dir: use the catalog (paths relative to pac-toolchain)
cat = json.load(open(os.path.expanduser('~/workspace/pac-toolchain/yanm-catalog-moves.json')))
clips_by_key = {}
for e in cat['entries']:
    p = e['path']  # unpack-moves/ingame/<cat>_mpc/<hash>/<HEXID>/<file>.yanm  or mot_mpc_patch_...
    parts = p.split('/')
    # find the _mpc-ish dir
    mpc = None; hexid = None
    for i, part in enumerate(parts):
        if '_mpc' in part or part.startswith('mot_mpc'):
            mpc = part
            # hex dir is parts[i+2] (hash dir then hex dir)
            if i + 2 < len(parts):
                hexid = parts[i + 2]
            break
    if mpc is None or hexid is None:
        continue
    # normalize category: mot_mpc_patch_p10 -> patch_p10 ; 16_mpc -> 16
    key = f"{mpc}/{hexid}"
    clips_by_key.setdefault(key, []).append({'file': parts[-1], 'bytes': e['bytes'],
                                             'bones': e['bones'], 'path': p})
print('mpc motion dirs:', len(clips_by_key))
multi = sum(1 for v in clips_by_key.values() if len(v) > 1)
print('mpc dirs with >1 clip:', multi)
from collections import Counter
print('clips-per-dir histogram:', Counter(len(v) for v in clips_by_key.values()))
print('filename sample:', Counter(c['file'] for v in list(clips_by_key.values())[:500] for c in v).most_common(10))

json.dump({'motions': motions, 'clips_by_key': clips_by_key},
          open(OUT, 'w'), indent=1)
print('wrote', OUT)
