"""Frame-count scan for fourth-pass candidate keys (R0: real pair = both clips >1 frame)."""
import json, sys
sys.path.insert(0, '.'); sys.path.insert(0, 'tools')
from collections import defaultdict
from yanm_decode import load as load_yanm

m5 = json.load(open('motion_match_v5.json'))
motions = m5['motions']; lookup = m5['path_lookup']
present = {tuple(k.split('|')): set(tuple(x) for x in v) for k, v in m5['present'].items()}
fc = json.load(open('fourth_candidates.json'))
BASE = '/home/hatch/workspace/pac-toolchain/'

def frame_count(cat, hx, var, role):
    rel = lookup.get(f'{cat}|{hx}|{str(var).zfill(4)}{str(role).zfill(4)}.yanm')
    if not rel:
        return None
    try:
        return load_yanm(BASE + rel).frame_count
    except Exception as e:
        return None

out = {}
keys = set()
for d, spec in fc['paired'].items():
    keys.update(spec['keys'])
for d, spec in fc['solo'].items():
    keys.update(spec['keys'])
for key in sorted(keys):
    cat, hx = key.split('/')
    s = present.get((cat, hx), set())
    byvar = defaultdict(set)
    for v, r in s:
        byvar[v].add(r)
    entry = {'name': motions[key]['name'], 'pairs': {}, 'role0': {}}
    for v in sorted(byvar):
        rs = byvar[v]
        if 0 in rs and 1 in rs:
            entry['pairs'][v] = [frame_count(cat, hx, v, 0), frame_count(cat, hx, v, 1)]
        if 0 in rs:
            entry['role0'][v] = frame_count(cat, hx, v, 0)
    out[key] = entry
    rp = [v for v, (a, b) in entry['pairs'].items()
          if a is not None and b is not None and a > 1 and b > 1]
    r0 = [v for v, f in entry['role0'].items() if f is not None and f > 1]
    print(f"{key} {motions[key]['name']!r}: real pairs={rp} real role0={r0}")
json.dump(out, open('pair_frames_fourth.json', 'w'), indent=1)
