#!/usr/bin/env python3
"""Slot-correctness audit for the CREATOR COMPACT format.

Faithful adaptation of audit_mismatches.py (which reads SPEC movesets):
  - display name: library entry 'n' (converter cross-checks == SPEC names)
  - source category: library entry 'c' (own-game categories verbatim;
    2K26 entries carry the situation, e.g. 'front grapple' — not in
    CLUTCH_CATS, same outcome as SPEC's 'CAMMoveData')
  - role: library entry 'role' (taunt exemption replicates exactly)
  - slots: compact slots dict; slots_assigned = len(slots)

Usage: python3 audit_compact.py --wrestlers DIR --library PATH
         [--roster PATH] [--json-out PATH]
"""
import argparse
import glob
import json
import os
import re
import sys
from collections import Counter

BASE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, BASE)
from fill_movesets import classify_name, is_distance_strike  # noqa: E402

DIVE_RANGES = [(137, 137), (138, 143), (144, 149), (150, 153), (156, 160),
               (163, 168), (237, 237), (238, 240)]
DIVE_SLOTS = {s for lo, hi in DIVE_RANGES for s in range(lo, hi + 1)}
PIN_SLOTS = {177, 178}
GROUND_GRAPPLE = set(range(74, 82)) | set(range(83, 87))
CORE_GRAPPLE = set(range(12, 48))
FLYER_SLOTS = set(range(150, 154)) | set(range(156, 161)) | set(range(163, 169))
TAUNT_SLOTS = (set(range(241, 252)) | set(range(255, 280))
               | set(range(283, 295)) | set(range(296, 299)))
CLUTCH_CATS = {
    'Front Clutch Moves', 'Rear Clutch Moves', 'Clutch Pick-up',
    'Front Weak Grapple A', 'Front Weak Grapple B', 'Front Strong Grapple',
    'Front Special Grapple', 'Front Maximum Grapple',
    'Back Weak Grapple', 'Back Strong Grapple', 'Back Special Grapple',
    'Front Running Grapple', 'Back Running Grapple',
    'Weak Corner Grapple', 'Strong Corner Grapple', 'Special Corner Grapple',
    'Back Corner Grapple', 'Irish Whip Grapple', 'Special Irish Whip Grapple',
    'Front Grapple', 'Front, Standing',
}


def in_ranges(slot, ranges):
    return any(lo <= slot <= hi for lo, hi in ranges)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--wrestlers', required=True)
    ap.add_argument('--library', required=True)
    ap.add_argument('--roster')
    ap.add_argument('--json-out')
    args = ap.parse_args()

    lib = json.load(open(args.library))['moves']
    names = {}
    if args.roster:
        r = json.load(open(args.roster))
        names = {w['id']: w['name'] for w in r['wrestlers']}

    files = sorted(glob.glob(os.path.join(args.wrestlers, '*.json')))
    n_slotted = 0
    pins_a = pins_b = pins_c = pins_c_nogg = 0
    dives_a = dives_b = dives_c = 0
    strikes_a = strikes_b = strikes_c = 0
    pin_examples = Counter()
    dive_examples = Counter()
    strike_examples = Counter()
    flyer_fill = []
    taunt_fill = []
    total_assigned = []
    moonsault_122_124 = 0
    missing = Counter()
    for path in files:
        doc = json.load(open(path))
        wid = doc['id']
        name = names.get(wid, wid)
        slots = {int(k): v for k, v in doc['slots'].items()}
        total_assigned.append(len(slots))
        flyer_n = sum(1 for s in slots if s in FLYER_SLOTS)
        taunt_n = sum(1 for s in slots if s in TAUNT_SLOTS)
        flyer_fill.append((name, flyer_n))
        taunt_fill.append((name, taunt_n))
        for slot, mid in slots.items():
            n_slotted += 1
            m = lib.get(mid)
            if m is None:
                missing[mid] += 1
                continue
            disp = m.get('n')
            if disp is None:
                continue
            kind = classify_name(disp)['kind']
            cat = m.get('c') or ''
            low = disp.lower()
            is_pin_c = kind == 'pin' or bool(re.search(r'\bpin\b', low))
            if is_pin_c and slot not in PIN_SLOTS:
                pins_c += 1
                if slot not in GROUND_GRAPPLE:
                    pins_c_nogg += 1
            if kind == 'pin':
                if slot not in PIN_SLOTS:
                    pins_a += 1
                    pin_examples[(disp, slot, cat)] += 1
                    if slot not in GROUND_GRAPPLE:
                        pins_b += 1
            elif kind == 'dive':
                if m.get('role') == 'taunt':
                    continue
                if 'senton' in low and 57 <= slot <= 68:
                    continue
                if slot not in DIVE_SLOTS:
                    dives_a += 1
                    dive_examples[(disp, slot, cat)] += 1
                    if not in_ranges(slot, DIVE_RANGES + [(42, 44), (35, 37),
                                                           (116, 119)]):
                        dives_b += 1
                    if slot in (8, 9, 10, 11, 122, 123, 124):
                        dives_c += 1
                    if slot in (122, 123, 124) and 'moonsault' in low:
                        moonsault_122_124 += 1
            elif kind == 'strike' and slot in CORE_GRAPPLE:
                if cat not in CLUTCH_CATS:
                    strikes_a += 1
                if not low.startswith('break'):
                    strikes_b += 1
                if is_distance_strike(disp):
                    strikes_c += 1
                strike_examples[(disp, slot, cat)] += 1

    ff = Counter(n for _, n in flyer_fill)
    tf = Counter(n for _, n in taunt_fill)
    out = {
        'files': len(files), 'total_slotted': n_slotted,
        'mean_slots': round(sum(total_assigned) / len(total_assigned), 1),
        'min_slots': min(total_assigned), 'max_slots': max(total_assigned),
        'pins_a': pins_a, 'pins_b': pins_b, 'pins_c': pins_c,
        'pins_c_nogg': pins_c_nogg,
        'dives_a': dives_a, 'dives_b': dives_b, 'dives_c': dives_c,
        'moonsaults_122_124': moonsault_122_124,
        'strikes_a': strikes_a, 'strikes_b': strikes_b,
        'strikes_c': strikes_c,
        'strikes_total_12_47': sum(strike_examples.values()),
        'flyer_mean': round(sum(n for _, n in flyer_fill) / len(flyer_fill), 1),
        'flyer_dist': sorted(ff.items()),
        'flyer_zero': sum(1 for _, n in flyer_fill if n == 0),
        'taunt_mean': round(sum(n for _, n in taunt_fill) / len(taunt_fill), 1),
        'taunt_dist': sorted(tf.items()),
        'missing_library_ids': dict(missing),
    }
    print(f"files: {len(files)}  total slotted: {n_slotted}")
    print(f"mean slots assigned: {out['mean_slots']} "
          f"min {out['min_slots']} max {out['max_slots']}")
    print()
    print("PINS in non-pin slots:")
    print(f"  A (classify-pin, outside 177-178):     {pins_a}")
    print(f"  B (A, also allowing ground grapple):   {pins_b}")
    print(f"  C (pin-word incl., outside 177-178):   {pins_c}")
    print(f"  C-noGG (C, also allowing ground grapple): {pins_c_nogg}")
    print("DIVES in non-dive slots:")
    print(f"  A (outside dive ranges):              {dives_a}")
    print(f"  B (also allowing 35-37,42-44,116-119): {dives_b}")
    print(f"  C (only slots 8-11 + 122-124):        {dives_c}")
    print(f"  moonsaults at slots 122-124:          {moonsault_122_124}")
    print("PURE STRIKES in core grapple slots 12-47:")
    print(f"  A (except clutch-category source):    {strikes_a}")
    print(f"  B (except 'Break*' names only):       {strikes_b}")
    print(f"  C (distance strikes, except Break*):  {strikes_c}")
    print(f"  total strikes in 12-47 (no exception): {out['strikes_total_12_47']}")
    print()
    print("Top pin mismatches (name, slot, category):")
    for k, c in pin_examples.most_common(12):
        print(f"  {c:4d}  {k}")
    print("Top dive mismatches:")
    for k, c in dive_examples.most_common(12):
        print(f"  {c:4d}  {k}")
    print("Top strike-in-grapple mismatches:")
    for k, c in strike_examples.most_common(12):
        print(f"  {c:4d}  {k}")
    print()
    print(f"Flyer slots (150-168, 15 slots) filled per wrestler: "
          f"mean {out['flyer_mean']}; distribution {out['flyer_dist']}")
    print(f"Taunt slots (51) filled per wrestler: "
          f"mean {out['taunt_mean']}; distribution {out['taunt_dist']}")
    print("Wrestlers with 0 flyer slots filled:", out['flyer_zero'])
    if missing:
        print("MISSING library ids:", dict(missing))
    if args.json_out:
        json.dump(out, open(args.json_out, 'w'), indent=1)


if __name__ == '__main__':
    main()
