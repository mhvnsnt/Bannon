"""Variant arcs for fifth-pass primaries (cat-45 var-30 flight check + spot checks)."""
import json, sys
sys.path.insert(0, '.'); sys.path.insert(0, 'tools')
import fk_extract as F
m5 = json.load(open('motion_match_v5.json'))
lookup = m5['path_lookup']
p5 = json.load(open('primaries_fifth.json'))
BASE = '/home/hatch/workspace/pac-toolchain/'
out = {}
for mid, p in sorted(p5.items()):
    if not p['primary']:
        continue
    cat, hx = p['primary'].split('/')
    out[mid] = {'primary': p['primary'], 'name': p['primary_name'], 'arcs': {}}
    for var in p.get('primary_real_pairs') or []:
        row = {}
        for role in (0, 1):
            rel = lookup.get(f"{cat}|{hx}|{str(var).zfill(4)}{str(role).zfill(4)}.yanm")
            if not rel:
                row[role] = None; continue
            fk = F._fk_pass(BASE + rel, flip=False)
            incl, _ = F._inclination_and_feet(fk['pos'])
            n = fk['frames']
            row[role] = [n, round(float(incl[0])), round(float(incl[n//2])),
                         round(float(incl[-1])), round(float(incl.max()))]
        out[mid]['arcs'][var] = row
        a, b = row.get(0), row.get(1)
        print(f"{mid} {p['primary']} var={var}: A n={a[0]} {a[1]}->{a[3]} max{a[4]} | R n={b[0]} {b[1]}->{b[3]} max{b[4]}")
json.dump(out, open('variant_arcs_fifth.json', 'w'), indent=1)
