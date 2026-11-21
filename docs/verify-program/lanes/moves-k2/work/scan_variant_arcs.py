"""For each primary motion, show attacker/receiver raw start/end incl
for every real-pair variant, to catch lowest-variant choices whose
arc is physically off for the move (a higher variant may be saner)."""
import sys, json
sys.path.insert(0, '.'); sys.path.insert(0, 'tools')
import fk_extract as F
import numpy as np

m5 = json.load(open('motion_match_v5.json'))
lookup = m5['path_lookup']
prim = json.load(open('primaries.json'))
pf = json.load(open('pair_frames.json'))
out = {}
for mid, p in sorted(prim.items()):
    if not p['primary']:
        continue
    cat, hx = p['primary'].split('/')
    out[mid] = {}
    for var in p['primary_real_pairs']:
        arcs = {}
        for role, label in ((0, 'A'), (1, 'R')):
            rel = lookup.get(f"{cat}|{hx}|{str(var).zfill(4)}{str(role).zfill(4)}.yanm")
            fk = F._fk_pass('/home/hatch/workspace/pac-toolchain/' + rel, flip=False)
            incl, _ = F._inclination_and_feet(fk['pos'])
            arcs[label] = [round(float(incl[0]), 0), round(float(incl[-1]), 0),
                           round(float(incl.max()), 0)]
        out[mid][str(var)] = arcs
    pv = str(p['primary_variant'])
    line = f"{mid:22s} primary var={pv} {out[mid][pv]}"
    others = {v: a for v, a in out[mid].items() if v != pv}
    if others:
        line += ' | others: ' + ' '.join(f"v{v}{a}" for v, a in others.items())
    print(line)
json.dump(out, open('variant_arcs.json', 'w'), indent=1)
