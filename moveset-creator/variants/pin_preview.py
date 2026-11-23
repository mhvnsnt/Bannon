#!/usr/bin/env python3
"""Preview the pinning pass: which real 2K26 moves would be pinned where.

Pinning rules (for the 7 confirmed mapped wrestlers):
  PIN-EMPTY: our slot is empty (fillable) and real has a move -> pin it.
  PIN-FIN:   slot in the finisher block 38-47 -> pin real move (2K26 is the
             base; replaces whatever is there, own-game or pooled).
  PIN-2K26:  our slot holds a 2K26-sourced move and real has a DIFFERENT
             2K26 move there -> replace generic fill with the real move.
  SKIP-OWN:  our slot holds an own-game (KoC2/VPW2/No Mercy) move outside
             the finisher block -> keep it (own-game identity preserved).
  SKIP-PRESENT: real mid already in our moveset somewhere -> variant is
             present, no action (slot mismatches left as-is).
  SKIP-NOLIB: real mid not in our library -> cannot assign (none expected
             after the diff: all missing mids are in the library).
Taunt slots follow the same rules (PIN-EMPTY / PIN-2K26; no PIN-FIN since
taunts are not in 38-47).
Outputs: pin_preview.out + pin_preview.json (the pin plan).
"""
import json, sys

W = '/home/hatch/workspace/moveset-variants'
CREATOR = '/home/hatch/workspace/moveset-creator-v2/app/data'

MAPPING = {
    'shinsuke-nakamura': 630,
    'akira': 707,
    'vader': 337,
    'jamal': 1301,
    'd-lo-brown': 1328,
    'great-muta': 1117,
    'keiji-mutoh': 1117,
}

sys.path.insert(0, W)
from fill_movesets import SLOT_RANGES
WRESTLING_SLOTS = set()
TAUNT_SLOTS = set()
for lo, hi, sit, ban, kind in SLOT_RANGES:
    if kind == 'wrestling':
        WRESTLING_SLOTS.update(range(lo, hi + 1))
    elif kind == 'taunt':
        TAUNT_SLOTS.update(range(lo, hi + 1))
FIN_BLOCK = set(range(38, 48))

raw = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/movesets_raw.json'))
real = {e['char_id']: {s['s']: s['mid'] for s in e['slots']} for e in raw}

lib = json.load(open(CREATOR + '/library.json'))['moves']
k26_to_lib = {}
for lid, e in lib.items():
    if e.get('k26') is not None:
        k26_to_lib.setdefault(e['k26'], []).append(lid)

m26 = json.load(open('/home/hatch/workspace/bannon-2k26-movesets/out/library/2k26-moves.json'))
name_of = {}
for rec in m26['moves']:
    name_of.setdefault(rec['source']['move_id'], rec.get('display_name'))
cam = json.load(open('/home/hatch/workspace/moveset-library-2k/work/vm-data/cam_moves.json'))
cam_name = {}
for r in cam:
    if r.get('f1') is not None and r.get('name') and r['name'] != 'TBD':
        cam_name.setdefault(r['f1'], r['name'])


def resolve_lib_id(mid):
    """Pick the best library_id for a k26 mid: name match first, then
    non-reversal, then shortest id."""
    cands = k26_to_lib.get(mid, [])
    if not cands:
        return None
    if len(cands) == 1:
        return cands[0]
    want = (name_of.get(mid) or cam_name.get(mid) or '').lower()
    scored = []
    for lid in cands:
        e = lib[lid]
        s = 0
        if want and e.get('n', '').lower() == want:
            s += 10
        if 'reversal' not in lid:
            s += 5
        s -= len(lid) / 100.0
        scored.append((s, lid))
    scored.sort(reverse=True)
    return scored[0][1]


plan = {}
lines = []
totals = {'PIN-EMPTY': 0, 'PIN-FIN': 0, 'PIN-2K26': 0, 'SKIP-OWN': 0,
          'SKIP-PRESENT': 0, 'SKIP-NOLIB': 0}
for slug, cid in sorted(MAPPING.items()):
    rslots = real[cid]
    ours = json.load(open(f'{CREATOR}/wrestlers/{slug}.json'))
    our_by_slot = {}
    our_mids = set()
    for s, lid in ours['slots'].items():
        e = lib.get(lid, {})
        our_by_slot[int(s)] = (lid, e.get('g'), e.get('k26'))
        if e.get('k26') is not None:
            our_mids.add(e['k26'])
    pins = []
    counts = dict.fromkeys(totals, 0)
    for s, mid in sorted(rslots.items()):
        if s not in WRESTLING_SLOTS and s not in TAUNT_SLOTS:
            continue
        if mid in our_mids:
            counts['SKIP-PRESENT'] += 1
            continue
        lid = resolve_lib_id(mid)
        if lid is None:
            counts['SKIP-NOLIB'] += 1
            pins.append({'slot': s, 'mid': mid, 'name': name_of.get(mid),
                         'action': 'SKIP-NOLIB', 'library_id': None})
            continue
        cur = our_by_slot.get(s)
        if cur is None:
            action = 'PIN-EMPTY'
        elif s in FIN_BLOCK:
            action = 'PIN-FIN'
        elif cur[1] == '2K26':
            action = 'PIN-2K26'
        else:
            action = 'SKIP-OWN'
        counts[action] += 1
        if action.startswith('PIN'):
            pins.append({'slot': s, 'mid': mid, 'name': name_of.get(mid) or cam_name.get(mid),
                         'action': action, 'library_id': lid,
                         'replaces': cur[0] if cur else None})
    plan[slug] = {'char_id': cid, 'counts': counts, 'pins': pins}
    for k, v in counts.items():
        totals[k] += v
    lines.append(f'== {slug} (char {cid}) ==  ' +
                 '  '.join(f'{k}={v}' for k, v in counts.items()))
    for p in pins:
        if p['action'].startswith('PIN'):
            lines.append(f"  {p['action']:9s} slot {p['slot']:3d} mid {p['mid']:6d} "
                         f"{(p['name'] or '?'):40s} <- {p['library_id']}" +
                         (f" (replaces {p['replaces']})" if p.get('replaces') else ""))
    lines.append('')

lines.append('== TOTALS (7 wrestlers) ==')
for k, v in totals.items():
    lines.append(f'  {k}: {v}')
n_pin = totals['PIN-EMPTY'] + totals['PIN-FIN'] + totals['PIN-2K26']
lines.append(f'  TOTAL PINS: {n_pin}')

open(W + '/pin_preview.out', 'w').write('\n'.join(lines) + '\n')
json.dump({'plan': plan, 'totals': totals, 'total_pins': n_pin},
          open(W + '/pin_preview.json', 'w'), indent=1)
print('\n'.join(lines))
