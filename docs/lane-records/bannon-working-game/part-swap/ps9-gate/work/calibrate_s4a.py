#!/usr/bin/env python3
"""S4a calibration: dark-pixel fractions on the PS-9 posed renders.

Reads shoot-ps9-results-all.json, applies the gate's own
dark_fraction_png (r,g,b all < 18 in the partScreenBox) to each
slot's posed screenshot, and prints the distribution. Purpose: check
whether B1's 0.12 bar separates known-good slots from genuinely
broken ones on PART bboxes (a black garment legitimately has dark
pixels; a hole/tear shows as background-black inside the part).

Usage: python3 work/calibrate_s4a.py [results.json] [renders-dir]
"""
import json
import os
import sys

sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'repo',
                                'tools', 'mcd2glb'))
sys.path.insert(0, os.path.join(os.path.dirname(__file__), '..', 'base'))
import verify_swap_gate as vg  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
WORKDIR = os.path.dirname(HERE)
results_path = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
    WORKDIR, 'renders', 'shoot-ps9-results-all.json')
renders_dir = sys.argv[2] if len(sys.argv) > 2 else os.path.join(
    WORKDIR, 'renders')

data = json.load(open(results_path))
rows = []
for group in ('slots', 'morph'):
    for slot, entry in sorted(data.get(group, {}).items()):
        shot = entry.get('screenshot')
        box = entry.get('partScreenBox')
        if not shot or not box:
            rows.append((f'{group}:{slot}', None, 'no screenshot/box'))
            continue
        p = os.path.join(renders_dir, os.path.basename(shot))
        if not os.path.exists(p):
            rows.append((f'{group}:{slot}', None, f'missing {p}'))
            continue
        frac = vg.dark_fraction_png(p, box)
        rows.append((f'{group}:{slot}', frac,
                     f'box={[round(v) for v in box]} shot={shot}'))
rows.sort(key=lambda r: (-1 if r[1] is None else r[1]), reverse=True)
print(f'{"slot":28} {"dark_frac":>10}  note')
for name, frac, note in rows:
    mark = '  <-- >= 0.12 BAR' if frac is not None and frac >= 0.12 else ''
    print(f'{name:28} {frac if frac is None else round(frac, 4)!s:>10}  {note}{mark}')
vals = [f for _, f, _ in rows if f is not None]
if vals:
    vals.sort()
    import statistics
    print(f'\nn={len(vals)} min={vals[0]:.4f} median={statistics.median(vals):.4f} '
          f'max={vals[-1]:.4f} mean={statistics.mean(vals):.4f} '
          f'>=0.12: {sum(1 for v in vals if v >= 0.12)}')
