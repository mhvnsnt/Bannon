#!/usr/bin/env python3
"""Numeric 'reads as the named move' checks for the VPW2 proof set.

For each clip JSON, prints the trajectory signature a human would check:
pelvis height arc, head-vs-pelvis (upside-down test), chest lean, floor
contact. A move READS when its signature matches the move's physics:
  suplex/driver: receiver goes upside-down (head below pelvis mid-move)
  powerbomb/slam: receiver pelvis rises high then drops to ~ground
  frog splash: attacker pelvis starts high (top rope) and falls fast
  camel clutch: attacker pelvis low (kneel/sit), receiver chest arched back
"""
import json, glob, os
import numpy as np

CLIPS = os.path.expanduser(
    '~/workspace/koc2-vpw2-moveside/anim-side-by-side/vpw2-clips')


def sig(path):
    d = json.load(open(path))
    keys = d['keys']
    py = np.array([k['pose']['pelvis'][1] for k in keys])
    hy = np.array([k['pose']['head'][1] for k in keys])
    cy = np.array([k['pose']['chest'][1] for k in keys])
    lean = np.array([k['pose']['chest'][0] - k['pose']['pelvis'][0]
                     for k in keys])
    feet = np.array([[k['pose']['ftL'][1], k['pose']['ftR'][1]]
                     for k in keys])
    upside = (hy - py)  # negative => head below pelvis
    return {
        'dur': d['dur'], 'n': len(keys),
        'pelvis': (round(float(py[0]), 2), round(float(py.max()), 2),
                   round(float(py[-1]), 2), int(np.argmax(py))),
        'head_minus_pelvis_min': round(float(upside.min()), 2),
        'head_minus_pelvis_at_min_f': int(np.argmin(upside)),
        'chest_lean_max': round(float(lean.max()), 2),
        'chest_lean_min': round(float(lean.min()), 2),
        'feet_min_y': round(float(feet.min()), 3),
        'feet_end_y': (round(float(feet[-1][0]), 2),
                       round(float(feet[-1][1]), 2)),
    }


def main():
    for path in sorted(glob.glob(os.path.join(CLIPS, '*', '*.json'))):
        if path.endswith('manifest.json'):
            continue
        name = os.path.relpath(path, CLIPS)
        s = sig(path)
        print(f"{name}: dur {s['dur']}s n={s['n']} "
              f"pelvis start/peak/end {s['pelvis'][0]}/{s['pelvis'][1]}"
              f"(f{s['pelvis'][3]})/{s['pelvis'][2]} "
              f"head-pelvis min {s['head_minus_pelvis_min']} "
              f"(f{s['head_minus_pelvis_at_min_f']}) "
              f"lean {s['chest_lean_min']}..{s['chest_lean_max']} "
              f"feet min {s['feet_min_y']} end {s['feet_end_y']}")


if __name__ == '__main__':
    main()
