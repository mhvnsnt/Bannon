"""Frame counts for every candidate pair variant (both clips).
A pair is REAL if both clips have >1 frame; 1-frame clips are poses."""
import sys, json
sys.path.insert(0, 'tools')
from yanm_decode import load as load_yanm

m5 = json.load(open('motion_match_v5.json'))
lookup = m5['path_lookup']
prim = json.load(open('primaries.json'))
out = {}
n_loads = 0
for mid, p in sorted(prim.items()):
    out[mid] = {}
    for c in p['candidates']:
        cat, hx = c['key'].split('/')
        out[mid][c['key']] = {}
        for var in c['pairs']:
            fs = []
            for role in (0, 1):
                fname = f"{str(var).zfill(4)}{str(role).zfill(4)}.yanm"
                rel = lookup.get(f"{cat}|{hx}|{fname}")
                if not rel:
                    fs.append(None)
                    continue
                fs.append(load_yanm('/home/hatch/workspace/pac-toolchain/' + rel).frame_count)
                n_loads += 1
            out[mid][c['key']][str(var)] = fs
json.dump(out, open('pair_frames.json', 'w'), indent=1)
print('loads:', n_loads)
# report degenerate primaries under the current selection
for mid, p in sorted(prim.items()):
    if not p['primary']:
        continue
    fs = out[mid][p['primary']][str(p['primary_variant'])]
    if fs[0] is None or fs[1] is None or fs[0] <= 1 or fs[1] <= 1:
        print('DEGENERATE primary:', mid, p['primary'], 'var', p['primary_variant'], 'frames', fs)
