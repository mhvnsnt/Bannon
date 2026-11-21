#!/usr/bin/env python3
"""K1 lane validation: schema + reconciliation checks on the built output."""
import glob
import json
import os
import sys

OUT = os.path.expanduser(
    '~/workspace/bannon-verify-and-complete/lanes/moves-k1/build/out'
    '/assets/moves/ik/aki')

errors = []
warnings = []


def check(cond, msg):
    if not cond:
        errors.append(msg)


moves = []
for f in sorted(glob.glob(os.path.join(OUT, '*/by-category/*.json'))):
    d = json.load(open(f))
    for m in d['moves']:
        m['_file'] = os.path.relpath(f, OUT)
        moves.append(m)

print(f'moves loaded: {len(moves)}')
nm = [m for m in moves if m['source'] == 'no-mercy']
vp = [m for m in moves if m['source'] == 'vpw2']
print(f'NM: {len(nm)}  VPW2: {len(vp)}')

# 1. Required fields on every move.
REQ = ['move_id', 'name', 'display_name', 'source', 'category', 'coverage',
       'attacker', 'receiver', 'ik', 'positioning', 'reaction']
for m in moves:
    for k in REQ:
        check(k in m, f"{m.get('move_id')}: missing {k}")
    check(m['coverage'] in ('full', 'partial', 'gap'),
          f"{m['move_id']}: bad coverage {m.get('coverage')}")
    if m['coverage'] != 'full':
        check(bool(m.get('gap_reason')), f"{m['move_id']}: no gap_reason")
    if m['coverage'] == 'full':
        check(m['attacker'] and m['receiver'],
              f"{m['move_id']}: full but missing a side")
        check(m['ik'] and m['ik'].get('attacker') and m['ik'].get('receiver'),
              f"{m['move_id']}: full but missing IK side")
        check(m['positioning'] and m['positioning'].get('keyframes'),
              f"{m['move_id']}: full but no positioning keyframes")
        check(m['reaction'], f"{m['move_id']}: full but no reaction")
        for kf in m['positioning']['keyframes']:
            check('attacker' in kf and 'receiver' in kf,
                  f"{m['move_id']}: keyframe {kf.get('name')} missing a side")
            check('rel_height_m' in kf,
                  f"{m['move_id']}: keyframe {kf.get('name')} no rel_height_m")

# 2. Display-name global uniqueness (from the files, not memory).
disp = [m['display_name'] for m in moves]
check(len(disp) == len(set(disp)), 'display-name collision in output files')
print(f'display names unique: {len(set(disp))}/{len(disp)}')

# 3. Counts reconcile with index.json.
idx = json.load(open(os.path.join(OUT, 'index.json')))
c = idx['coverage']
import collections
nm_c = collections.Counter(m['coverage'] for m in nm)
vp_c = collections.Counter(m['coverage'] for m in vp)
check(nm_c['full'] == c['no_mercy_base_moves']['full'], 'NM full mismatch')
check(nm_c['partial'] == c['no_mercy_base_moves']['partial'], 'NM partial mismatch')
check(nm_c['gap'] == c['no_mercy_base_moves']['gap'], 'NM gap mismatch')
check(vp_c['full'] == c['vpw2_unique_moves']['full'], 'VPW2 full mismatch')
check(vp_c['partial'] == c['vpw2_unique_moves']['partial'], 'VPW2 partial mismatch')
check(vp_c['gap'] == c['vpw2_unique_moves']['gap'], 'VPW2 gap mismatch')
print('NM counts:', dict(nm_c), '| VPW2 counts:', dict(vp_c))

# 4. Clip refs point at real bank files.
NM_BANK = os.path.expanduser('~/workspace/no-mercy-reextract/out/animations/clips')
VP_BANK = os.path.expanduser('~/workspace/grok-declined-items/wh-jp-clone/teardown/virtual-pro-wrestling-2/animations/clips')
missing = 0
checked = 0
for m in moves:
    for side in ('attacker', 'receiver'):
        s = m.get(side)
        if not s:
            continue
        checked += 1
        bank = NM_BANK if m['source'] == 'no-mercy' else VP_BANK
        p = os.path.join(bank, 'anim_%s.npy' % s['file_id'][2:].upper())
        if not os.path.exists(p):
            missing += 1
            if missing <= 5:
                errors.append(f"{m['move_id']}: missing clip file {p}")
print(f'clip refs checked: {checked}, missing files: {missing}')

# 5. Bannon clip refs: NM bannon_clip values must be in the signature manifest.
sig = json.load(open('/tmp/k1/sibling/signature_manifest.json'))
bad_bannon = 0
n_bannon = 0
for m in moves:
    for side in ('attacker', 'receiver'):
        s = m.get(side)
        if s and s.get('bannon_clip'):
            n_bannon += 1
            if m['source'] == 'no-mercy' and s['bannon_clip'] not in sig:
                bad_bannon += 1
                errors.append(f"{m['move_id']}: bannon_clip {s['bannon_clip']} not in signature manifest")
            if m['source'] == 'no-mercy' and sig.get(s['bannon_clip'], '').upper() != s['file_id'][2:].upper():
                bad_bannon += 1
                errors.append(f"{m['move_id']}: bannon_clip {s['bannon_clip']} maps to wrong fid")
print(f'Bannon clip refs: {n_bannon}, bad: {bad_bannon}')

# 6. Spot checks: known moves.
def find(game, name, cat=None):
    for m in moves:
        if m['source'] == game and m['name'] == name and (cat is None or m['category'] == cat):
            return m
    return None

rb = find('no-mercy', 'Rock Bottom')
print('Rock Bottom:', rb['coverage'] if rb else 'NOT FOUND',
      rb['attacker']['file_id'] if rb else '', rb['receiver']['file_id'] if rb else '')
if rb:
    check(rb['attacker']['file_id'] == '0x37FA', 'Rock Bottom P1 fid wrong')
    check(rb['receiver']['file_id'] == '0x37FB', 'Rock Bottom P2 fid wrong')
    check(rb['reaction']['trajectory_m']['peak'] > 1.2, 'Rock Bottom lift peak wrong')
    print('  lift peak:', rb['reaction']['trajectory_m']['peak'],
          'impact frame:', rb['reaction']['trajectory_m']['impact_frame'],
          '| bannon:', rb['attacker'].get('bannon_clip'), '/', rb['receiver'].get('bannon_clip'))
st = find('no-mercy', 'Stone Cold Stunner')
print('Stunner:', st['coverage'] if st else 'NOT FOUND',
      st['attacker']['file_id'] if st else '')
if st:
    check(st['attacker']['file_id'] == '0x37EE', 'Stunner P1 fid wrong')
sp = find('no-mercy', 'Spear')
print('Spear:', sp['coverage'] if sp else 'NOT FOUND',
      '| gap_reason:', (sp.get('gap_reason') or '')[:80] if sp else '')
if sp:
    check(sp['coverage'] == 'partial', 'Spear should be partial (no plain P2)')
    check('phases' in sp and any(k.startswith('Reversal') for k in sp['phases']),
          'Spear should carry Reversal phases')
fs = find('no-mercy', 'Frog Splash')
print('Frog Splash:', fs['coverage'] if fs else 'NOT FOUND',
      fs['receiver']['nframes'] if fs and fs['receiver'] else '')
if fs:
    check(fs['receiver']['nframes'] == 7, 'Frog Splash P2 should be 7f')
ltp = find('no-mercy', 'Lou Thesz Press')
print('Lou Thesz Press variants:', [m['display_name'] for m in moves
      if m['source'] == 'no-mercy' and 'Lou Thesz Press' in m['name']])
el = find('vpw2', 'Elbow', 'Front Weak Grapple A')
print('VPW2 Elbow:', el['coverage'] if el else 'NOT FOUND',
      el['attacker']['file_id'] if el else '', el['receiver']['file_id'] if el else '')
if el:
    check(el['attacker']['file_id'] == '0x22F0', 'VPW2 Elbow P1 fid wrong')
    check(el['receiver']['file_id'] == '0x22F1', 'VPW2 Elbow P2 fid wrong')

# 7. Display-name samples for the naming rule.
for name in ('Chokeslam', 'German Suplex', 'Ankle Lock', 'Elbow'):
    ds = sorted({m['display_name'] for m in moves if m['name'] == name})
    print(f'display names for {name!r}: {ds[:6]}')

# 8. DataTable coverage detail.
dt = json.load(open(os.path.join(OUT, 'bannon-datatable-coverage.json')))
for sec in ('datatable_main', 'datatable_pr127'):
    meth = collections.Counter(
        e.get('match_method') for e in dt[sec]['moves']
        if e.get('coverage') != 'position')
    print(f'{sec} join methods:', dict(meth))
    full_rows = [e['name'] for e in dt[sec]['moves'] if e.get('coverage') == 'full']
    print(f'  full rows ({len(full_rows)}): {full_rows}')
    part_rows = [e['name'] for e in dt[sec]['moves'] if e.get('coverage') == 'partial']
    print(f'  partial rows ({len(part_rows)}): {part_rows}')

# 9. System reactions class distribution.
for g in ('no-mercy', 'vpw2'):
    sr = json.load(open(os.path.join(OUT, 'system-reactions', g + '.json')))
    print(g, 'system classes:', dict(collections.Counter(
        c['class'] for c in sr['clips'])), 'total:', sr['count'])

# 10. VPW2 movesets + gaps reconcile.
ms = json.load(open(os.path.join(OUT, 'vpw2', 'movesets.json')))
tot = sum(len(w['moves']) for w in ms['wrestlers'].values())
print('movesets wrestlers:', len(ms['wrestlers']), 'moves:', tot)
check(tot == 14118, f'movesets total {tot} != 14118')
gaps = json.load(open(os.path.join(OUT, 'vpw2', 'gaps.json')))
print('vpw2 gaps:', gaps['total_unlinked_entries'],
      'distinct:', gaps['distinct_category_name'])
check(gaps['total_unlinked_entries'] == 3353, 'vpw2 gaps != 3353')
nmg = json.load(open(os.path.join(OUT, 'no-mercy', 'gaps.json')))
print('nm gaps: base with no clips:', len(nmg['base_moves_with_no_clips']),
      'menu no-anim:', len(nmg['menu_entries_with_no_anim']))

print()
if errors:
    print(f'ERRORS ({len(errors)}):')
    for e in errors[:30]:
        print('  -', e)
    sys.exit(1)
print('ALL VALIDATION CHECKS PASSED')
