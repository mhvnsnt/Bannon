#!/usr/bin/env python3
"""Audit slot-correctness mismatches in the filled movesets.

Runs against movesets/*.json (current outputs). Classifies each slotted
move with the pipeline's own classify_name() (imported from
fill_movesets.py) and counts:

  - pins in non-pin slots: kind == 'pin' outside slots 177-178
    (variant B also allows ground-grapple slots 74-81, 83-86;
     variant C counts pin-word names too — classify misses real AKI pins
     like 'Forward Rolling Pin' / 'Leg Hook Pin')
  - dives in non-dive slots: kind == 'dive' outside the dive ranges
    138-143, 144-149, 150-153, 156-160, 163-168, 238-240
    (variant B also allows avalanche 42-44 + top-rope grapple 35-37, 116-119;
     variant C counts only running-grapple + rope-strike slots 8-11/122-124
     — the clearly-wrong placements)
  - pure strikes in core grapple slots: kind == 'strike' in slots 12-47,
    except moves the source game itself classifies as clutch/grapple
    (variant A: exception = source category is a clutch/grapple category;
     variant B: exception = name starts with 'Break' or category is
     clutch/grapple AND the name is a break/counter pattern;
     variant C: DISTANCE strikes only (kick/stomp/dropkick words, except
     Break-pattern) — the rule the pipeline now enforces)

Also reports per-wrestler flyer-slot fill (150-168) and taunt fill, and
the most common mismatching moves, so the fix can be targeted.

BASELINE (pre-fix outputs, 2026-11-20, 49,115 slots, audit_baseline.out):
pins A/C 960 outside 177-178 (B/C-noGG 814, also allowing ground
grapple); dives A 503 / B 294 / C 273 (A excludes sentons in
ground-strike slots 57-68 and taunt-role moves, both allowed by design
— without those exclusions A was 781); moonsaults at 122-124: 260;
strikes A 373 / B 1577 / C 371 (distance strikes, the enforced rule;
total strikes in 12-47: 1903); flyer mean 15.0/15 (all 209 at max),
taunt mean 51.0/51 (all 209 at max). The parent's audit reported 747
pins / 273 dives / 177 strikes — the 273 reproduces exactly as dives-C;
the 747/177 could not be reproduced under any definition tried (see
WORKLOG). An earlier one-off analysis reported pins 927 / dives 782 /
strikes B 1579 — the small deltas are definition drift (the old pin
count missed '> Cover' combos and used a different pin-word check; the
dive delta is one move reclassified by the fixed '> Cover' rule).

Usage: python3 audit_mismatches.py [--movesets DIR]
"""
import argparse, glob, json, os, re, sys
from collections import Counter, defaultdict

BASE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, BASE)
from fill_movesets import classify_name, is_distance_strike  # noqa: E402

DIVE_RANGES = [(137, 137), (138, 143), (144, 149), (150, 153), (156, 160),
               (163, 168), (237, 237), (238, 240)]
# 137 (apron dive, 99% filled) and 237 (top-rope dive, 99%) are real 2K26
# dive slots in SYSTEM_RANGES (analyze_system_slots.py).
DIVE_SLOTS = {s for lo, hi in DIVE_RANGES for s in range(lo, hi + 1)}
PIN_SLOTS = {177, 178}
GROUND_GRAPPLE = set(range(74, 82)) | set(range(83, 87))
CORE_GRAPPLE = set(range(12, 48))
FLYER_SLOTS = set(range(150, 154)) | set(range(156, 161)) | set(range(163, 169))
TAUNT_SLOTS = (set(range(241, 252)) | set(range(255, 280))
               | set(range(283, 295)) | set(range(296, 299)))

# Source categories that mean "the source game itself classifies this as a
# clutch/grapple move" (the 'Break & Toe Kick' exception).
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
    ap.add_argument('--movesets', default=os.path.join(BASE, 'movesets'))
    args = ap.parse_args()

    files = sorted(glob.glob(os.path.join(args.movesets, '*.json')))
    n_slotted = 0
    pins_a = pins_b = pins_c = pins_c_nogg = 0
    dives_a = dives_b = dives_c = 0
    strikes_a = strikes_b = strikes_c = 0
    pin_examples = Counter()
    dive_examples = Counter()
    strike_examples = Counter()
    strike_cats = Counter()
    flyer_fill = []
    taunt_fill = []
    total_assigned = []
    moonsault_122_124 = 0
    for path in files:
        doc = json.load(open(path))
        name = doc['wrestler']
        by_lib = {m['library_id']: m for m in doc['moves']}
        shape = doc['moveset_2k26_shape']
        total_assigned.append(shape['slots_assigned'])
        flyer_n = 0
        taunt_n = 0
        for s in shape['slots']:
            slot = s['slot']
            m = by_lib[s['move_id']]
            disp = m.get('display_name')
            n_slotted += 1
            if slot in FLYER_SLOTS:
                flyer_n += 1
            if slot in TAUNT_SLOTS:
                taunt_n += 1
            if disp is None:
                continue
            kind = classify_name(disp)['kind']
            cat = m['source'].get('category') or ''
            low = disp.lower()
            # variant C pins: classify-pin OR bare 'pin' word (catches the
            # AKI pins classify_name used to miss)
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
                # Taunt-role moves are exempt ('Fake Diving Attack' is a
                # taunt, not a dive) and sentons belong in ground-strike
                # slots (57-68) by design — both are allowed placements,
                # not mismatches.
                if m['mapping_2k26']['role'] == 'taunt':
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
                    if slot in (122, 123, 124) and 'moonsault' in disp.lower():
                        moonsault_122_124 += 1
            elif kind == 'strike' and slot in CORE_GRAPPLE:
                # variant A: except clutch-category moves
                if cat not in CLUTCH_CATS:
                    strikes_a += 1
                # variant B: except Break-pattern names only
                if not disp.lower().startswith('break'):
                    strikes_b += 1
                # variant C: distance strikes only (the enforced rule)
                if is_distance_strike(disp):
                    strikes_c += 1
                strike_examples[(disp, slot, cat)] += 1
                strike_cats[cat] += 1
        flyer_fill.append((name, flyer_n))
        taunt_fill.append((name, taunt_n))

    print(f"files: {len(files)}  total slotted: {n_slotted}")
    print(f"mean slots assigned: {sum(total_assigned)/len(total_assigned):.1f} "
          f"min {min(total_assigned)} max {max(total_assigned)}")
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
    print(f"  total strikes in 12-47 (no exception): {sum(strike_examples.values())}")
    print()
    print("Top pin mismatches (name, slot, source category):")
    for k, c in pin_examples.most_common(12):
        print(f"  {c:4d}  {k}")
    print("Top dive mismatches:")
    for k, c in dive_examples.most_common(12):
        print(f"  {c:4d}  {k}")
    print("Top strike-in-grapple mismatches:")
    for k, c in strike_examples.most_common(12):
        print(f"  {c:4d}  {k}")
    print("Strike-in-grapple by source category:")
    for k, c in strike_cats.most_common(12):
        print(f"  {c:4d}  {k!r}")
    print()
    ff = Counter(n for _, n in flyer_fill)
    print(f"Flyer slots (150-168, 15 slots) filled per wrestler: "
          f"mean {sum(n for _, n in flyer_fill)/len(flyer_fill):.1f}; "
          f"distribution {sorted(ff.items())}")
    tf = Counter(n for _, n in taunt_fill)
    print(f"Taunt slots (51) filled per wrestler: "
          f"mean {sum(n for _, n in taunt_fill)/len(taunt_fill):.1f}; "
          f"distribution {sorted(tf.items())[:8]} ... max {max(tf)}")
    print("Wrestlers with 0 flyer slots filled:",
          sum(1 for _, n in flyer_fill if n == 0))


if __name__ == '__main__':
    main()
