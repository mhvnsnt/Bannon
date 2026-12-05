#!/usr/bin/env python3
"""analyze_roles.py — attacker/receiver role analysis for all 97 AnimIT 2K26 clips.

Uses the proven FK from the Toxin strike lane (clip_fk.py): world-space hips
height + root travel, never hips/chest-frame peaks (the trap that cut 6
first-pass strike picks).

Classification (per motion group, clips paired by equal frame count):
- Attacker: ends standing (hips end > 0.6 m) OR stays up throughout.
- Receiver: ends on the mat (hips end < 0.35 m).
- Solo: single-actor clip (reversal/strike/entrance) — no pair.
- Ambiguous: flagged for eye-check, never guessed.

Output: roles.json — {hash: {motion_id, move_name, frames, role, pair, ...}}.
"""
import json
import os
import sys
from collections import defaultdict

sys.path.insert(0, '/home/hatch/workspace/bannon-toxin-perfected/strikes')
from clip_fk import Rig26, load_clip, fk_all

CLIPS = '/home/hatch/workspace/bannon-decrypted/clips-animit/landing/assets/moves/2k26/clips-animit/'
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'roles.json')


def main():
    rig = Rig26()
    man = json.load(open(CLIPS + 'clips-manifest.json'))
    rows = {}
    for e in man['entries']:
        h = e['clip_hash']
        frames, named, dummy, meta = load_clip(CLIPS + h + '.json', rig)
        # FK hips + root world positions (cm, 2K space) at every frame
        pos = fk_all(rig, named, frames, ['J_Hips', 'J_Root'])
        hips = pos['J_Hips']  # [F,3] cm; height is -Y in 2K space (up = -Y)
        root = pos['J_Root']
        # In 2K space up is -Y, so height = -y. Hips rest height ~ -95cm -> 0.95m.
        hh = -hips[:, 1] / 100.0  # metres
        # root travel: horizontal displacement in 2K XZ plane
        import numpy as np
        rt = float(np.hypot(root[:, 0] - root[0, 0], root[:, 2] - root[0, 2]).max() / 100.0)
        rows[h] = {
            'motion_id': e['motion_id'], 'move_name': e['move_name'],
            'frames': frames, 'tracks': e['tracks'],
            'hips_start_m': round(float(hh[0]), 3),
            'hips_end_m': round(float(hh[-1]), 3),
            'hips_min_m': round(float(hh.min()), 3),
            'hips_max_m': round(float(hh.max()), 3),
            'hips_mean_m': round(float(hh.mean()), 3),
            'root_travel_m': round(rt, 3),
        }
        print(f"{h} m{e['motion_id']} {e['move_name'][:34]:<34} f{frames:>4} "
              f"hips {hh[0]:.2f}->{hh[-1]:.2f} min{hh.min():.2f} max{hh.max():.2f} travel{rt:.2f}m")

    # Pair within motion by equal frame count; classify by end hips height.
    by_motion = defaultdict(list)
    for h, r in rows.items():
        by_motion[r['motion_id']].append(h)
    for mid, hs in by_motion.items():
        by_frames = defaultdict(list)
        for h in hs:
            by_frames[rows[h]['frames']].append(h)
        for f, group in by_frames.items():
            if len(group) == 2:
                a, b = group
                ea, eb = rows[a]['hips_end_m'], rows[b]['hips_end_m']
                if ea > 0.6 and eb < 0.35:
                    rows[a]['role'] = 'attacker'; rows[b]['role'] = 'receiver'
                elif eb > 0.6 and ea < 0.35:
                    rows[b]['role'] = 'attacker'; rows[a]['role'] = 'receiver'
                else:
                    rows[a]['role'] = rows[b]['role'] = 'ambiguous-pair'
                rows[a]['pair'] = b; rows[b]['pair'] = a
            elif len(group) == 1:
                rows[group[0]]['role'] = 'solo'
            else:
                # >2 clips share a frame count: classify each by end height alone
                for h in group:
                    e = rows[h]['hips_end_m']
                    rows[h]['role'] = 'attacker?' if e > 0.6 else ('receiver?' if e < 0.35 else 'ambiguous')
                    rows[h]['pair'] = None
    json.dump(rows, open(OUT, 'w'), indent=1)
    print('\nwrote', OUT)
    from collections import Counter
    print(Counter(r['role'] for r in rows.values()))


if __name__ == '__main__':
    main()
