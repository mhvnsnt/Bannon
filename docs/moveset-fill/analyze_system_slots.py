#!/usr/bin/env python3
"""Decode 2K26's SYSTEM slots from the real movesets.

The fill pipeline's SLOT_RANGES cover 235 of the 358 slots; the other 123
were left empty by design ("system/unused/unknown"). Mars's directive
2026-11-20: pull ALL the 2K system slots in. This script finds them:
for every slot NOT in the fillable map, it reports the fill rate across
all 673 real 2K26 wrestlers + the top moves in that slot, so system slots
(filled near-universally, same move for nearly everyone — reversals,
Drop Down, Leapfrog) can be told apart from truly-unused slots.

Reuses decode_all() + the name resolution from verify_vs_2k26.py.

Usage: python3 analyze_system_slots.py
Outputs: system_slots.json + a printed table.
"""
import json, os, sys
from collections import Counter, defaultdict

BASE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, BASE)
from verify_vs_2k26 import decode_all, SLOT_RANGES  # noqa: E402

VM = os.path.expanduser('~/workspace/moveset-library-2k/work/vm-data')
FILLABLE = set()
for lo, hi, _sit, _ban, _kind in SLOT_RANGES:
    FILLABLE.update(range(lo, hi + 1))


def main():
    print('Loading cam_moves.json ...')
    cam = json.load(open(os.path.join(VM, 'cam_moves.json')))
    names_by_id = defaultdict(list)
    for r in cam:
        f1 = r.get('f1')
        nm = r.get('name')
        if f1 is not None and f1 != 65535 and nm:
            names_by_id[f1].append(nm)
    name_of_id = {}
    for f1, nms in names_by_id.items():
        real = [n for n in nms if n != 'TBD']
        name_of_id[f1] = real[0] if real else nms[0]

    def nm(mid):
        return name_of_id.get(mid, f'#{mid}')

    print('Decoding CharMoveSetDataTable.jsfb ...')
    all_ms = decode_all(os.path.join(VM, 'CharMoveSetDataTable.jsfb'))
    n = len(all_ms)
    print(f'  {n} wrestlers decoded')

    rows = []
    for slot in range(358):
        if slot in FILLABLE:
            continue
        filled = Counter()
        for rec in all_ms.values():
            mid = rec['slots'][slot]
            if mid is not None and mid != 65535:
                filled[nm(mid)] += 1
        total = sum(filled.values())
        rows.append({'slot': slot, 'filled': total, 'rate': total / n,
                     'top': filled.most_common(5),
                     'distinct': len(filled)})

    # System slots: filled for >=90% of wrestlers. Near-system: >=50%.
    system = [r for r in rows if r['rate'] >= 0.90]
    near = [r for r in rows if 0.50 <= r['rate'] < 0.90]
    sparse = [r for r in rows if 0 < r['rate'] < 0.50]
    empty = [r for r in rows if r['rate'] == 0]
    print(f'\nNon-fillable slots: {len(rows)}')
    print(f'  system (>=90% filled): {len(system)}')
    print(f'  near-system (50-90%):  {len(near)}')
    print(f'  sparse (<50%):         {len(sparse)}')
    print(f'  never filled:          {len(empty)}')
    print('\n== SYSTEM slots (>=90%) ==')
    for r in system:
        top = ', '.join(f'{name} x{c}' for name, c in r['top'][:3])
        print(f"  slot {r['slot']:3d}: {r['filled']:3d}/{n} ({r['rate']:.0%}) "
              f"distinct={r['distinct']:3d}  {top}")
    print('\n== NEAR-SYSTEM slots (50-90%) ==')
    for r in near:
        top = ', '.join(f'{name} x{c}' for name, c in r['top'][:3])
        print(f"  slot {r['slot']:3d}: {r['filled']:3d}/{n} ({r['rate']:.0%}) "
              f"distinct={r['distinct']:3d}  {top}")
    print('\n== SPARSE slots (<50%, filled at least once) ==')
    for r in sparse:
        top = ', '.join(f'{name} x{c}' for name, c in r['top'][:2])
        print(f"  slot {r['slot']:3d}: {r['filled']:3d}/{n} ({r['rate']:.0%}) "
              f"distinct={r['distinct']:3d}  {top}")
    print(f"\n== NEVER filled: {[r['slot'] for r in empty]} ==")
    json.dump({'n_wrestlers': n, 'rows': rows},
              open(os.path.join(BASE, 'system_slots.json'), 'w'), indent=1)
    print('\nsaved system_slots.json')


if __name__ == '__main__':
    main()
