#!/usr/bin/env python3
"""M3 lane: cross-source move-name collision check (Mars's naming rule).

Pulls the move-name set from every already-wired source and finds which
No Mercy base-move names collide (normalized: strip, collapse whitespace,
casefold). Output: collisions.json + a per-source report.

Sources:
  VPW2    PR #128 muse/m1-vpw2-movesets moveset_sources_vpw2.json (move)
  2K      PR #127 muse/m2-datatable-anim DT_BannonMoves_2K.json (DisplayName)
  Tekken  muse/web-upgrade moveset_sources.json pantera/yukihyo (name/move)
  XIX     muse/web-upgrade wmxix-specials-99.json (named specials)
  Bannon  main bannon_move_library.json + move_clip_map.json +
          roster_movesets.json (the library's own names)
  KoC2    main koc2-moveset-slots.json + koc2-text-data.json -- NO move
          names exist in these files (slots + string table only), so KoC2
          contributes nothing to check today (recorded, not skipped silently).
  EMotName (XIX entrances/taunts) is NOT a move set -- excluded by design.
"""
import json, os, re, collections

WORK = os.path.dirname(os.path.abspath(__file__))
COLL = os.path.join(WORK, 'collisions')

def load(p):
    with open(p) as f:
        return json.load(f)

def norm(s):
    return re.sub(r'\s+', ' ', str(s)).strip().casefold()

names = {}  # source -> {normalized: original}

# VPW2 (PR #128)
v = load(os.path.join(COLL, 'moveset_sources_vpw2.json'))
s = {}
for w in v['wrestlers'].values():
    for ms in w['movesets'].values():
        for mv in ms.get('moves', []):
            n = mv.get('move')
            if n:
                s.setdefault(norm(n), n)
names['VPW2 (PR #128)'] = s

# 2K DataTable (PR #127)
k = load(os.path.join(COLL, 'DT_BannonMoves_2K.json'))
s = {}
for e in k.values():
    n = e.get('DisplayName')
    if n:
        s.setdefault(norm(n), n)
names['2K DataTable (PR #127)'] = s

# Tekken (sibling moveset_sources.json)
t = load(os.path.join(WORK, 'moveset_sources_web-upgrade.json'))
s = {}
for w in t['wrestlers'].values():
    for ms in w['movesets'].values():
        for mv in ms.get('moves', []):
            for f in ('name', 'move'):
                n = mv.get(f)
                if n:
                    s.setdefault(norm(n), n)
names['Tekken (moveset_sources.json)'] = s

# XIX specials
x = load(os.path.join(COLL, 'wmxix-specials-99.json'))
s = {}
def walk(o):
    if isinstance(o, dict):
        for kk, vv in o.items():
            if kk in ('name', 'move', 'special') and isinstance(vv, str):
                s.setdefault(norm(vv), vv)
            else:
                walk(vv)
    elif isinstance(o, list):
        for vv in o:
            walk(vv)
walk(x.get('specials', x))
names['XIX specials'] = s

# Bannon library
b = load(os.path.join(COLL, 'bannon_move_library.json'))
s = {}
for sec in ('grapples', 'dives', 'submissions', 'strikes', 'ground'):
    for e in b.get(sec, []):
        n = e.get('name')
        if n:
            s.setdefault(norm(n), n)
m = load(os.path.join(COLL, 'move_clip_map.json'))
for n in m.get('map', {}):
    s.setdefault(norm(n), n)
r = load(os.path.join(COLL, 'roster_movesets.json'))
# assignments: character -> slot -> move name (structure varies; walk it)
def walk_names(o, depth=0):
    if isinstance(o, dict):
        for kk, vv in o.items():
            if kk in ('move', 'name', 'moveName') and isinstance(vv, str):
                s.setdefault(norm(vv), vv)
            elif isinstance(vv, (dict, list)):
                walk_names(vv, depth + 1)
    elif isinstance(o, list):
        for vv in o:
            walk_names(vv, depth + 1)
walk_names(r.get('assignments', {}))
walk_names(r.get('sets', {}))
names['Bannon library (main)'] = s

for src, ns in names.items():
    print(f'{src}: {len(ns)} distinct names')

# No Mercy universe
u = load(os.path.join(WORK, 'universe_assignments.json'))
nm_names = {}  # normalized -> set of (category, move)
for key, rec in u.items():
    nm_names.setdefault(norm(rec['move']), set()).add((rec['category'], rec['move']))

collisions = {}  # normalized NM name -> {sources, nm_categories}
for nn, cats in sorted(nm_names.items()):
    hit = [src for src, ns in names.items() if nn in ns]
    if hit:
        collisions[nn] = {'sources': hit,
                          'nm_name': sorted(cats)[0][1],
                          'nm_categories': sorted(c[0] for c in cats)}
print(f'\nNM distinct base names: {len(nm_names)}')
print(f'NM names colliding with another source: {len(collisions)}')
per_source = collections.Counter()
for c in collisions.values():
    for src in c['sources']:
        per_source[src] += 1
print('collisions per source:', dict(per_source))
print('\nsample collisions:')
for nn, c in list(collisions.items())[:25]:
    print(f"  {c['nm_name']!r} -> {c['sources']}")
json.dump(collisions, open(os.path.join(WORK, 'collisions.json'), 'w'), indent=1)
json.dump({src: sorted(ns.values()) for src, ns in names.items()},
          open(os.path.join(COLL, 'source_name_sets.json'), 'w'), indent=1)
print('\nwrote collisions.json + collisions/source_name_sets.json')
