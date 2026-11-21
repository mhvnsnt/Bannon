#!/usr/bin/env python3
"""N1 analysis: build cross-source move-name sets from verified downloads.
Reads only JSON data files. Writes name_sets.json + rep_spellings.json.
Lane dir: ~/workspace/bannon-verify-and-complete/lanes/naming-n1/
"""
import json, glob, os, re, collections

L = os.path.expanduser('~/workspace/bannon-verify-and-complete/lanes/naming-n1')
D = os.path.join(L, 'data')

def norm(s):
    return re.sub(r'\s+', ' ', s.strip()).casefold()

# ---------- VPW2 ----------
vpw2_files = sorted(glob.glob(os.path.join(D, 'vpw2/assets/moves/vpw2/*.json')))
vpw2_files = [f for f in vpw2_files if os.path.basename(f) not in (
    'moveset_sources_vpw2.json', 'vpw2_slot_map.json', 'vpw2_roster.json')]
vpw2_moves = []  # (name, clip, anim_id, wrestler_slug, move_id)
vpw2_named = collections.Counter()
vpw2_name_clips = collections.defaultdict(set)
vpw2_unnamed = 0
for f in vpw2_files:
    d = json.load(open(f))
    slug = d.get('slug', os.path.basename(f)[:-5])
    for m in d.get('moves', []):
        nm = m.get('move_name')
        if nm is None or (isinstance(nm, str) and nm.strip() == ''):
            vpw2_unnamed += 1
            continue
        vpw2_moves.append((nm, m.get('clip'), m.get('anim_id'), slug, m.get('move_id')))
        vpw2_named[norm(nm)] += 1
        vpw2_name_clips[norm(nm)].add(m.get('clip'))
print(f'VPW2: {len(vpw2_files)} files, {len(vpw2_moves)} named moves, '
      f'{vpw2_unnamed} unnamed, distinct names: {len(vpw2_named)}')
vpw2_within = {n: c for n, c in vpw2_name_clips.items() if len(c) > 1}
print(f'VPW2 within-source same-name-different-clip: {len(vpw2_within)}')
for n, c in sorted(vpw2_within.items())[:30]:
    print('   ', n, '->', sorted(x for x in c if x)[:5], f'({len(c)} clips)')

# ---------- Registry cross-check ----------
reg = json.load(open(os.path.join(D, 'vpw2/assets/moves/vpw2/moveset_sources_vpw2.json')))
reg_moves = 0
reg_named = collections.Counter()
for w, wd in reg['wrestlers'].items():
    for m in wd['movesets']['vpw2']['moves']:
        reg_moves += 1
        if m.get('move'):
            reg_named[norm(m['move'])] += 1
print(f'REGISTRY: {reg_moves} moves, named distinct: {len(reg_named)}')
print('registry named total:', sum(reg_named.values()),
      '| per-wrestler named total:', len(vpw2_moves))
print('registry names == per-wrestler names (multiset)?', reg_named == vpw2_named)

# ---------- 2K DT ----------
dt = json.load(open(os.path.join(D, 'm2/DT_BannonMoves_2K.json')))
print(f'\nDT rows: {len(dt)}')
sg = collections.Counter(r.get('SourceGame') for r in dt.values())
print('SourceGame values:', dict(sg))
mc = collections.Counter(r.get('MoveClass') for r in dt.values())
print('MoveClass values:', dict(mc))
dt_names = collections.Counter()
for k, r in dt.items():
    dn = r.get('DisplayName')
    if dn:
        dt_names[norm(dn)] += 1
print('DT distinct DisplayNames:', len(dt_names))
print('DT dup DisplayNames:', {n: c for n, c in dt_names.items() if c > 1})
print('DT rows with empty DisplayName:',
      sum(1 for r in dt.values() if not r.get('DisplayName')))
# position rows: which rows are positions, not moves?
for k, r in dt.items():
    if r.get('MoveClass', '').lower().startswith('position'):
        print('  position row:', k, '| DisplayName:', repr(r.get('DisplayName')),
              '| EngineKind:', r.get('EngineKind'))

# ---------- No Mercy ----------
nm = json.load(open(os.path.expanduser(
    '~/workspace/bannon-verify-and-complete/lanes/moves-m2/work/moves-nm.json')))
nm_names = collections.Counter()
nm_name_anim = collections.defaultdict(set)
for f in nm['files']:
    for e in f.get('entries', []):
        n = e.get('name')
        if n is None or n.strip() == '' or n == 'None':
            continue
        nm_names[norm(n)] += 1
        nm_name_anim[norm(n)].add(e.get('anim_id'))
print(f'\nNM: distinct names (excl None/empty): {len(nm_names)}, '
      f'total named entries: {sum(nm_names.values())}')
nm_within = {n: a for n, a in nm_name_anim.items() if len(a) > 1}
print(f'NM within-source same-name-different-anim: {len(nm_within)}')

# ---------- Tekken (sibling, read-only) ----------
t = json.load(open(os.path.join(D, 'tekken/moveset_sources.json')))
tek_names = collections.Counter()
tek_names_all = collections.Counter()
tek_clips = set()
tek_by_key = collections.defaultdict(collections.Counter)
for wname, w in t['wrestlers'].items():
    for msk, msdata in w.get('movesets', {}).items():
        for m in msdata.get('moves', []):
            mv = m.get('move')
            if not mv:
                continue
            tek_names_all[norm(mv)] += 1
            tek_by_key[msk][norm(mv)] += 1
            if msk.startswith('tekken'):
                tek_names[norm(mv)] += 1
                if m.get('clip'):
                    tek_clips.add(m.get('clip'))
print(f'\nTEKKEN (tekken* movesets): distinct move names: {len(tek_names)}, '
      f'total: {sum(tek_names.values())}, distinct clips: {len(tek_clips)}')
for k, c in sorted(tek_by_key.items()):
    print(f'   {k}: {sum(c.values())} moves, {len(c)} distinct names')
print('sibling file all-moveset distinct names:', len(tek_names_all))

# ---------- WMXIX ----------
x = json.load(open(os.path.join(D, 'm4/clips.json')))
clips = x['clips']
named = [c for c in clips if c.get('move_name')]
print(f'\nWMXIX: {len(clips)} clips, named: {len(named)}')
print('WMXIX counts block:', x.get('counts'))

# ---------- Save raw sets for collision step ----------
json.dump({
    'vpw2': sorted(vpw2_named.keys()),
    'dt': sorted(dt_names.keys()),
    'nm': sorted(nm_names.keys()),
    'tekken': sorted(tek_names.keys()),
    'tekken_all_sibling': sorted(tek_names_all.keys()),
}, open(os.path.join(D, 'name_sets.json'), 'w'), indent=1)
json.dump({
    'vpw2': {norm(m[0]): m[0] for m in vpw2_moves},
    'dt': {norm(r['DisplayName']): r['DisplayName']
           for r in dt.values() if r.get('DisplayName')},
    'nm': {norm(n): n for f in nm['files'] for e in f.get('entries', [])
           for n in [e.get('name')] if n and n.strip() and n != 'None'},
    'tekken': {norm(m['move']): m['move']
               for w in t['wrestlers'].values()
               for mk, md in w.get('movesets', {}).items() if mk.startswith('tekken')
               for m in md.get('moves', []) if m.get('move')},
}, open(os.path.join(D, 'rep_spellings.json'), 'w'), indent=1)
# Save within-source multi-clip detail for the report
json.dump({n: sorted(c) for n, c in vpw2_within.items()},
          open(os.path.join(D, 'vpw2_within.json'), 'w'), indent=1)
json.dump({n: sorted(a) for n, a in nm_within.items()},
          open(os.path.join(D, 'nm_within.json'), 'w'), indent=1)
print('\nsaved name sets')
