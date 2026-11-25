#!/usr/bin/env python3
"""Deeper analysis for the KoC2 map report: categorize the MVS files no
library move references, and label the MoveBase groups. Reads the outputs
of build_koc2_map.py plus the game data files; writes koc2-map-report.md.
"""
import json
import os
import re
import struct
from collections import Counter, defaultdict

WS = os.path.expanduser('~/workspace')
HERE = os.path.dirname(os.path.abspath(__file__))

LIB = f'{WS}/moveset-creator-features/app/data/library.json'
ROSTERDB = f'{WS}/koc2-vpw2-moveside/work/koc2-rosterdb.json'
KB = f'{WS}/koc2-vpw2-moveside/anim-side-by-side/work/v11_mvs/kc2fire000'
MOVEBASE = f'{KB}/file02006.bin'
MOTIONBASE = f'{KB}/file02007.bin'
FILE2011 = f'{KB}/file02011.bin'
MVS_SCAN = (f'{WS}/koc2-vpw2-moveside/anim-side-by-side/work/mvs_scan.json')

lib = json.load(open(LIB))['moves']
koc_lib = {k: v for k, v in lib.items() if k.startswith('koc2_')}
kmap = json.load(open(f'{HERE}/koc2-map.json'))
analysis = json.load(open(f'{HERE}/koc2-map-analysis.json'))
rdb = json.load(open(ROSTERDB))
moves2008 = rdb['lists']['moves']

# MoveBase forward map + groups
d = open(MOVEBASE, 'rb').read()
n0, n1, n2, n3 = struct.unpack_from('<IIII', d, 0)
t0, t1 = 0x10, 0x10 + n0 * 4
t2, t3 = t1 + n1 * 8, t1 + n1 * 8 + n2 * 60
GROUPS = [struct.unpack_from('<HH', d, t0 + g * 4) for g in range(n0)]

def motions(i):
    _b0, cnt, _pad, _t2i, t3i = struct.unpack_from('<HbBHH', d, t1 + i * 8)
    return [struct.unpack_from('<H', d, t3 + (t3i + k) * 2)[0]
            for k in range(max(0, cnt))]

FWD = {i: motions(i) for i in range(n1)}

def group_of(idx):
    for g, (size, start) in enumerate(GROUPS):
        if start <= idx < start + size:
            return g
    return None

# 2011 JP names (parse file 2011: header, 121x8B group table, 4209x u32
# string offsets at 984, SJIS NUL-terminated strings at 17820)
d11 = open(FILE2011, 'rb').read()
n11 = struct.unpack_from('<I', d11, 4)[0]
offs = [struct.unpack_from('<I', d11, 984 + i * 4)[0] for i in range(n11)]
sbase = 984 + n11 * 4
NAMES11 = []
for o in offs:
    e = d11.index(b'\x00', sbase + o)
    NAMES11.append(d11[sbase + o:e].decode('shift_jis', errors='replace'))
GKIND = [struct.unpack_from('<HHI', d11, 16 + g * 8)[0] for g in range(121)]

def en2011(i):
    return moves2008[i - 591]['en'] if 591 <= i <= 3612 else None

# group labels: dominant library category + sample names
group_label = {}
for g, (size, start) in enumerate(GROUPS):
    cats = Counter()
    samples = []
    for idx in range(start, start + size):
        en = en2011(idx)
        if en is None:
            continue
        # find library entries with this 2011 idx
        for lid, e in kmap.items():
            if e['move2011'] == idx:
                cats[koc_lib[lid]['cat']] += 1
                if len(samples) < 4:
                    samples.append(koc_lib[lid]['n'])
                break
    label = cats.most_common(1)[0][0] if cats else '—'
    group_label[g] = (label, dict(cats), samples)

referenced = set()
for e in kmap.values():
    referenced.update(e['p1_mvs'] or [])
    referenced.update(e['p2_mvs'] or [])

ref_by_move = defaultdict(set)
for idx, ms in FWD.items():
    for m in ms:
        ref_by_move[m].add(idx)

scan = json.load(open(MVS_SCAN))
FRAMES = {r[0]: r[1] for r in scan}
J1EXC = {r[0]: r[2] for r in scan}

# MotionBase fields (16B entries: ptr, f4, f6, f8, fC, fE)
d7 = open(MOTIONBASE, 'rb').read()
cnt7, = struct.unpack_from('<I', d7, 0)
MB = {i: struct.unpack_from('<IHHIHH', d7, 16 + i * 16) for i in range(cnt7)}

unref = analysis['unref_detail']
out = {}

# --- group-0-only files: which moves use them, and what are those moves? ---
g0_moves = Counter()
for m in unref['group0']:
    for u in ref_by_move[m]:
        g0_moves[u] += 1
g0_named = [(u, NAMES11[u], len(FWD[u])) for u in sorted(g0_moves)
            if NAMES11[u] != '−']
g0_placeholder = sum(1 for u in g0_moves if NAMES11[u] == '−')
out['group0'] = {
    'files': len(unref['group0']),
    'distinct_moves_using': len(g0_moves),
    'moves_with_placeholder_name': g0_placeholder,
    'moves_with_real_names': len(g0_named),
    'real_named_moves': g0_named,
    'slot_count_dist': dict(Counter(len(FWD[u]) for u in g0_moves)),
}

# --- extra-range-only files ---
ex_moves = Counter()
for m in unref['extra']:
    for u in ref_by_move[m]:
        ex_moves[u] += 1
ex_named = [(u, NAMES11[u], len(FWD[u])) for u in sorted(ex_moves)]
out['extra'] = {
    'files': len(unref['extra']),
    'distinct_moves_using': len(ex_moves),
    'moves': ex_named,
    'slot_count_dist': dict(Counter(len(FWD[u]) for u in ex_moves)),
    'group_dist': dict(Counter(group_of(u) for u in ex_moves)),
}

# --- named-range non-library-only files (excluded Do Nothing / Get Up) ---
nn_moves = Counter()
for m in unref['named_nonlib']:
    for u in ref_by_move[m]:
        nn_moves[u] += 1
out['named_nonlib'] = {
    'files': len(unref['named_nonlib']),
    'moves': [(u, en2011(u), FWD[u]) for u in sorted(nn_moves)],
}

# --- mixed ---
out['mixed'] = {
    'files': len(unref['mixed']),
    'detail': [(m, sorted(ref_by_move[m])) for m in sorted(unref['mixed'])],
}

# --- orphans: MotionBase field stats + frame stats ---
orph = unref['orphan']
out['orphan'] = {
    'files': len(orph),
    'motionbase_f6_dist': dict(Counter(MB[m][2] for m in orph)),
    'motionbase_f4_dist': dict(Counter(MB[m][1] for m in orph)),
    'motionbase_fC_dist': dict(Counter(MB[m][4] for m in orph)),
    'frames': {'min': min(FRAMES[m] for m in orph),
               'max': max(FRAMES[m] for m in orph)},
    'j1exc_gt120': sum(1 for m in orph if J1EXC[m] > 120),
}
# compare: f6 distribution over ALL MotionBase entries
out['motionbase_f6_all'] = dict(Counter(MB[i][2] for i in range(cnt7)))
out['motionbase_f6_referenced'] = dict(
    Counter(MB[m][2] for m in referenced if m < cnt7))

# per-group table for the report
out['groups'] = [{
    'group': g, 'kind': GKIND[g], 'start': GROUPS[g][1], 'size': GROUPS[g][0],
    'label': group_label[g][0], 'cats': group_label[g][1],
    'samples': group_label[g][2],
} for g in range(121)]

json.dump(out, open(f'{HERE}/koc2-map-unref-analysis.json', 'w'),
          indent=1, ensure_ascii=False)
print('group0-only files:', out['group0']['files'],
      '| moves using:', out['group0']['distinct_moves_using'],
      '| placeholder-named:', out['group0']['moves_with_placeholder_name'],
      '| real-named:', out['group0']['moves_with_real_names'])
print('group0 real-named moves:', out['group0']['real_named_moves'][:20])
print('extra-only files:', out['extra']['files'],
      '| moves using:', out['extra']['distinct_moves_using'],
      '| slot dist:', out['extra']['slot_count_dist'])
print('extra sample moves:', out['extra']['moves'][:15])
print('named-nonlib files:', out['named_nonlib']['files'],
      '| moves:', out['named_nonlib']['moves'])
print('mixed files:', out['mixed']['files'])
print('orphan f6:', out['orphan']['motionbase_f6_dist'],
      '| f6 all:', dict(sorted(out['motionbase_f6_all'].items())[:12]),
      '| f6 referenced sample:',
      dict(sorted(out['motionbase_f6_referenced'].items())[:12]))
print('orphan frames:', out['orphan']['frames'],
      '| j1exc>120:', out['orphan']['j1exc_gt120'])
for g in out['groups'][:12]:
    print('group', g['group'], 'kind', g['kind'], 'start', g['start'],
          'size', g['size'], 'label', g['label'], 'samples', g['samples'][:3])
