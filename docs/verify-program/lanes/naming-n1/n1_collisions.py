#!/usr/bin/env python3
"""N1 collision computation: cross-source move-name collisions.
Reads only JSON data files. Writes collisions.json + collision tables.
"""
import json, glob, os, re, collections

L = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/naming-n1')
D = os.path.join(L, 'data')

def norm(s):
    return re.sub(r'\s+', ' ', s.strip()).casefold()

def norm_num(s):
    n = norm(s)
    return re.sub(r'\b0+(\d+)$', r'\1', n)

# ---- VPW2 ----
vpw2_names = collections.Counter()
vpw2_rep = {}
for f in sorted(glob.glob(os.path.join(D, 'vpw2/assets/moves/vpw2/*.json'))):
    if os.path.basename(f) in ('moveset_sources_vpw2.json', 'vpw2_slot_map.json', 'vpw2_roster.json'):
        continue
    d = json.load(open(f))
    for m in d.get('moves', []):
        nm = m.get('move_name')
        if nm and nm.strip():
            vpw2_names[norm(nm)] += 1
            vpw2_rep.setdefault(norm(nm), nm)

# ---- 2K DT ----
dt = json.load(open(os.path.join(D, 'm2/DT_BannonMoves_2K.json')))
dt_names = collections.Counter()
dt_rep = {}
dt_pos = set()  # position rows (not moves)
for k, r in dt.items():
    dn = r.get('DisplayName')
    if dn:
        dt_names[norm(dn)] += 1
        dt_rep.setdefault(norm(dn), dn)
        if r.get('MoveClass') == 'Position':
            dt_pos.add(norm(dn))

# ---- No Mercy ----
nm = json.load(open(os.path.expanduser(
    '~/workspace/bannon-verify-and-complete/lanes/moves-m2/work/moves-nm.json')))
nm_names = collections.Counter()
nm_rep = {}
for f in nm['files']:
    for e in f.get('entries', []):
        n = e.get('name')
        if n and n.strip() and n != 'None':
            nm_names[norm(n)] += 1
            nm_rep.setdefault(norm(n), n)

# ---- Tekken (sibling file, tekken* movesets, `name` field) ----
t = json.load(open(os.path.join(D, 'tekken/moveset_sources.json')))
tek_names = collections.Counter()
tek_rep = {}
tek_titles = collections.defaultdict(set)
sib_nm_names = collections.Counter()
sib_nm_rep = {}
sib_wh_names = collections.Counter()
sib_wh_rep = {}
for w in t['wrestlers'].values():
    for mk, md in w.get('movesets', {}).items():
        for m in md.get('moves', []):
            if mk.startswith('tekken'):
                n = m.get('name')
                if n and n.strip():
                    tek_names[norm(n)] += 1
                    tek_rep.setdefault(norm(n), n)
                    tek_titles[norm(n)].add(md.get('source_game', mk))
            elif mk == 'no_mercy':
                n = m.get('move')
                if n and n.strip():
                    sib_nm_names[norm(n)] += 1
                    sib_nm_rep.setdefault(norm(n), n)
            elif mk == 'western_heart':
                n = m.get('move')
                if n and n.strip():
                    sib_wh_names[norm(n)] += 1
                    sib_wh_rep.setdefault(norm(n), n)

sets = {'VPW2': set(vpw2_names), '2K': set(dt_names), 'No Mercy': set(nm_names),
        'Tekken': set(tek_names), 'Sibling-NM': set(sib_nm_names),
        'Sibling-WH': set(sib_wh_names)}
counts = {'VPW2': vpw2_names, '2K': dt_names, 'No Mercy': nm_names,
          'Tekken': tek_names, 'Sibling-NM': sib_nm_names, 'Sibling-WH': sib_wh_names}
reps = {'VPW2': vpw2_rep, '2K': dt_rep, 'No Mercy': nm_rep, 'Tekken': tek_rep,
        'Sibling-NM': sib_nm_rep, 'Sibling-WH': sib_wh_rep}
for s, st in sets.items():
    print(f'{s}: {len(st)} distinct names, {sum(counts[s].values())} occurrences')

allnames = set().union(*sets.values())
print(f'\nUniverse: {len(allnames)} distinct normalized names')
collisions = {}
for n in allnames:
    srcs = [s for s, st in sets.items() if n in st]
    if len(srcs) >= 2:
        collisions[n] = srcs
print(f'COLLIDING names (in 2+ sources): {len(collisions)}')
by_pair = collections.Counter()
for n, srcs in collisions.items():
    by_pair[tuple(sorted(srcs))] += 1
print('by source-combination:')
for k, v in sorted(by_pair.items(), key=lambda x: -x[1]):
    print(f'  {" + ".join(k)}: {v}')

# Display spelling: prefer VPW2, then 2K, then NM, then Tekken
def disp(n):
    for s in ('VPW2', '2K', 'No Mercy', 'Tekken', 'Sibling-NM', 'Sibling-WH'):
        if n in reps[s]:
            return reps[s][n]
    return n

print('\nAll colliding names:')
for n in sorted(collisions):
    print(f'  {disp(n)!r}  [{", ".join(collisions[n])}]'
          + ('  <-- 2K POSITION ROW, not a move' if n in dt_pos else ''))

# Position-row check
pos_collide = [n for n in dt_pos if n in collisions]
print(f'\n2K position rows colliding: {len(pos_collide)}: {[disp(n) for n in pos_collide]}')

# ---- Secondary view: number-padding normalization ----
def key_num(s):
    return norm_num(s)
sets_num = {}
for s, st in sets.items():
    m = collections.defaultdict(set)
    for n in st:
        m[key_num(n)].add(n)
    sets_num[s] = set(m.keys())
allnum = set().union(*sets_num.values())
coll_num = {}
for n in allnum:
    srcs = [s for s, st in sets_num.items() if n in st]
    if len(srcs) >= 2:
        coll_num[n] = srcs
extra = {n: v for n, v in coll_num.items() if n not in collisions}
print(f'\nNumber-normalized view: {len(coll_num)} colliding (vs {len(collisions)} exact)')
print(f'Extra collisions ONLY under number normalization: {len(extra)}')
for n in sorted(extra):
    forms = {}
    for s in extra[n]:
        forms[s] = sorted(x for x in sets[s] if key_num(x) == n)
    print(f'  {n!r} [{", ".join(extra[n])}] forms={forms}')

# ---- How many records need display_name? (our side only: VPW2 + 2K) ----
vpw2_collide_moves = sum(c for n, c in vpw2_names.items() if n in collisions)
dt_collide_rows = sum(1 for n in dt_names if n in collisions)
print(f'\nVPW2 moves needing display_name: {vpw2_collide_moves} '
      f'(distinct names: {sum(1 for n in vpw2_names if n in collisions)})')
print(f'2K DT rows needing DisplayName parenthetical: {dt_collide_rows}')

json.dump({
    'collisions': {n: sorted(srcs) for n, srcs in sorted(collisions.items())},
    'display': {n: disp(n) for n in collisions},
    'extra_num_only': {n: sorted(srcs) for n, srcs in sorted(extra.items())},
    'dt_positions': sorted(dt_pos),
    'source_counts': {s: len(st) for s, st in sets.items()},
    'source_occurrences': {s: sum(counts[s].values()) for s in sets},
    'vpw2_moves_needing_display': vpw2_collide_moves,
    'dt_rows_needing_display': dt_collide_rows,
}, open(os.path.join(D, 'collisions.json'), 'w'), indent=1)
print('\nsaved collisions.json')
