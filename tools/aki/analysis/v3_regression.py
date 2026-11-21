#!/usr/bin/env python3
"""v3 regression check: S4 on ALL 20 easymoves clips + RECVs + proof set,
v3 (rel + world Z torso / Y neck) vs v2 baseline. v3 must not regress the
5 PASS + 2 BORDERLINE clips, and should fix Lariat RECV too.
"""
import os, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import v3alpha
import aki_to_bannon as v2

BANK = v3alpha.BANK
V3 = dict(relativize=True, frame='world', torso_axis='Z', neck_axis='Y')
V2 = dict(relativize=False, frame='world', torso_axis='Z', neck_axis='Z')

EASY20 = {
    'AKI_BIG_BOOT': '3AC5', 'AKI_CLOTHESLINE_FROM_HELL_P1': '3B69',
    'AKI_CLOTHESLINE_P1': '3445', 'AKI_CLOTHESLINE_P1__RECV': '3446',
    'AKI_DIVING_ELBOW_P1': '41B1', 'AKI_DOWNWARD_ELBOW': '3B49',
    'AKI_ELBOW_DROP_P1': '409D', 'AKI_FALLAWAY_SLAM_P1': '33F1',
    'AKI_FALLAWAY_SLAM_P1__RECV': '33F2', 'AKI_FLYING_LARIAT_P1': '3BBE',
    'AKI_HOOK_PUNCH': '3326', 'AKI_JAB': '332D', 'AKI_LARIAT_P1': '3781',
    'AKI_LARIAT_P1__RECV': '3782', 'AKI_RUNNING_KNEE_STRIKE_P1': '3499',
    'AKI_RUNNING_KNEE_STRIKE_P1__RECV': '349A', 'AKI_STRAIGHT_PUNCH': '332F',
    'AKI_TIE_UP_P1': '35B7', 'AKI_TIE_UP_P1__RECV': '35B8',
    'AKI_UPPERCUT': '3B5D',
}
PROOF = {'GORE_3BBA': '3BBA', 'GORE_RECV_3BB9': '3BB9', 'ROCK_BOTTOM_37FA': '37FA',
         'RUNNING_2E3F': '2E3F', 'STUNNER_37EE': '37EE', 'PILEDRIVER_381C': '381C',
         'STANCE_2DD9': '2DD9'}


def main():
    stance = v2.StanceRef(BANK)
    print('=== Easymoves 20: v2 vs v3 S4 (fold n/N, worst pitch) ===')
    for name, fid in EASY20.items():
        clip = v2.load_clip(BANK, fid)
        f2 = v3alpha.fk_clip_v3(clip, stance, **V2)
        f3 = v3alpha.fk_clip_v3(clip, stance, **V3)
        m2 = v3alpha.s4_metrics(f2)
        m3 = v3alpha.s4_metrics(f3)
        print(f"  {name:32s} v2 fold {m2['fold_n']:2d}/{m2['n']:2d} pitch {m2['worst_pitch']:3.0f} hdlow {m2['hdlow']:2d} fly2 {m2['fly2']:2d} | "
              f"v3 fold {m3['fold_n']:2d}/{m3['n']:2d} pitch {m3['worst_pitch']:3.0f} hdlow {m3['hdlow']:2d} fly2 {m3['fly2']:2d}")
    print()
    print('=== Proof set: v2 vs v3 S4 ===')
    for name, fid in PROOF.items():
        clip = v2.load_clip(BANK, fid)
        f2 = v3alpha.fk_clip_v3(clip, stance, **V2)
        f3 = v3alpha.fk_clip_v3(clip, stance, **V3)
        m2 = v3alpha.s4_metrics(f2)
        m3 = v3alpha.s4_metrics(f3)
        print(f"  {name:18s} v2 fold {m2['fold_n']:2d}/{m2['n']:2d} pitch {m2['worst_pitch']:3.0f} | "
              f"v3 fold {m3['fold_n']:2d}/{m3['n']:2d} pitch {m3['worst_pitch']:3.0f}")
    print()
    print('=== Lariat RECV direction check (v3): chest lean at mid-fall — victim should arch BACK (lean < 0) ===')
    for fid, label in [('3782', 'LARIAT_RECV'), ('3446', 'CLOTHESLINE_RECV')]:
        clip = v2.load_clip(BANK, fid)
        for tag, kw in (('v2', V2), ('v3', V3)):
            fr = v3alpha.fk_clip_v3(clip, stance, **kw)
            n = len(fr)
            leans = [round(float(fr[f]['chest'][0] - fr[f]['pelvis'][0]), 2) for f in (0, n // 4, n // 2, 3 * n // 4, n - 1)]
            print(f"  {label} {tag}: chest-pelvis lean x at f0/25/50/75/100%: {leans}")


if __name__ == '__main__':
    main()
