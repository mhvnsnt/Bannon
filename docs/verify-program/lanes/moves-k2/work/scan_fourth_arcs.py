"""Variant arcs for fourth-pass primaries: raw start/end/max inclination per
primary motion x real-pair variant, both roles. Checks the lowest-variant rule."""
import json, sys
sys.path.insert(0, '.'); sys.path.insert(0, 'tools')
import fk_extract as F
m5 = json.load(open('motion_match_v5.json'))
lookup = m5['path_lookup']
p4 = json.load(open('primaries_fourth.json'))
BASE = '/home/hatch/workspace/pac-toolchain/'
out = {}
for mid, p in sorted(p4.items()):
    if not p['primary']:
        continue
    cat, hx = p['primary'].split('/')
    roles = [0] if p.get('solo') else [0, 1]
    variants = p.get('primary_real_pairs') or []
    if p.get('solo'):
        variants = [c['role0'] for c in p['candidates'] if c['key'] == p['primary']][0]
    out[mid] = {'primary': p['primary'], 'name': p['primary_name'], 'arcs': {}}
    for var in variants:
        row = {}
        for role in roles:
            rel = lookup.get(f"{cat}|{hx}|{str(var).zfill(4)}{str(role).zfill(4)}.yanm")
            if not rel:
                row[role] = None; continue
            fk = F._fk_pass(BASE + rel, flip=False)
            incl, _ = F._inclination_and_feet(fk['pos'])
            n = fk['frames']
            row[role] = [n, round(float(incl[0])), round(float(incl[n//2])),
                         round(float(incl[-1])), round(float(incl.max()))]
        out[mid]['arcs'][var] = row
        a = row.get(0); b = row.get(1)
        sa = f"A n={a[0]} {a[1]}->{a[3]} max{a[4]}" if a else "A ?"
        sb = f" R n={b[0]} {b[1]}->{b[3]} max{b[4]}" if b else ""
        print(f"{mid} {p['primary']} var={var}: {sa}{sb}")
json.dump(out, open('variant_arcs_fourth.json', 'w'), indent=1)
