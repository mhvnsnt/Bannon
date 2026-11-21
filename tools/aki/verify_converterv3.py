#!/usr/bin/env python3
"""Verify converter v3 output: gates G1-G7 + S4 posture on the 12
regenerated clips + Gore regression + v2 before/after.

Usage:
  python3 verify_converterv3.py <BANK_DIR> <CLIPS_DIR> [--v2dir DIR]
    BANK_DIR: the W3c bank (clips/anim_XXXX.npy + manifest.json)
    CLIPS_DIR: the v3 clip JSONs (this lane's 12 files)
    --v2dir: the v2 clip JSONs for the before/after table
             (~/workspace/bannon-upgrade-easymoves-stage/clips/)

Checks:
  V1  converter gates G1-G7 (via aki_to_bannon.run_gates)
  V2  S4 posture on each shipped v3 clip JSON (fold/pitch/hdlow/fly2);
      gated strikes must hold fold 0 (the v3 bar is stricter than
      G7's 25% -- these clips failed at 25-68% under v2)
  V3  G2-style spike check on each shipped clip JSON (max step, spikes)
  V4  G6-style geometry on each shipped clip JSON (bone lengths within
      2% of REST, feet above the floor, hips ride the pelvis)
  V5  Gore regression: 0x3BBA re-converted with v3 must still launch
      (min pelvis ~0.37 m, forward lean at the impact dip, fold 0)
  V6  before/after table vs the v2 measurements (frame_verdicts.md;
      spins measured with the v2 converter, this lane's v3alpha run)
  V7  limb extension (added v3.1): the gates check posture and
      smoothness, not whether a strike actually extends -- v3.0 passed
      V1-V6 with a Big Boot whose foot peaked at 0.33 m, invisible in
      the frames. Pins the two leg strikes: Big Boot foot >= 0.70 m,
      Running Knee knee >= 0.80 m.

Exit code 0 iff V1-V5 and V7 all pass. V6 is a report, never a gate.
"""
import argparse, json, math, os, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import aki_to_bannon as conv

# The 12 v3 clips: (clip name, file id, gated?). The two spins and the
# 9 failing strikes are gated; Flying Lariat (dive) and Elbow Drop
# (ground attack) are reported, never gated; Lariat RECV is reported
# (a thrown man tumbles -- but v3 holds it at 0 folds anyway).
CLIPS12 = [
    ('AKI_CLOTHESLINE_P1', '3445', True),
    ('AKI_CLOTHESLINE_FROM_HELL_P1', '3B69', True),
    ('AKI_LARIAT_P1', '3781', True),
    ('AKI_BIG_BOOT', '3AC5', True),
    ('AKI_RUNNING_KNEE_STRIKE_P1', '3499', True),
    ('AKI_DOWNWARD_ELBOW', '3B49', True),
    ('AKI_STRAIGHT_PUNCH', '332F', True),
    ('AKI_SPINNING_ELBOW', '3ABF', True),
    ('AKI_BACK_ELBOW', '3B3E', True),
    ('AKI_FLYING_LARIAT_P1', '3BBE', False),
    ('AKI_ELBOW_DROP_P1', '409D', False),
    ('AKI_LARIAT_P1__RECV', '3782', False),
]

# v2 S4 measurements (fold n/N, worst pitch deg) -- the before column.
# From frame_verdicts.md (easymoves lane, v2 harness frames + posture
# scan of the shipped v2 clips); spins from this lane's v3alpha run of
# the v2 converter (no v2 JSONs were ever shipped for the spins).
V2_S4 = {
    'AKI_CLOTHESLINE_P1': (19, 31, 139),
    'AKI_CLOTHESLINE_FROM_HELL_P1': (8, 21, 82),
    'AKI_LARIAT_P1': (18, 34, 108),
    'AKI_BIG_BOOT': (12, 23, 104),
    'AKI_RUNNING_KNEE_STRIKE_P1': (17, 25, 144),
    'AKI_DOWNWARD_ELBOW': (6, 20, 153),
    'AKI_STRAIGHT_PUNCH': (3, 9, 70),
    'AKI_SPINNING_ELBOW': (12, 19, 112),
    'AKI_BACK_ELBOW': (13, 21, 128),
    'AKI_FLYING_LARIAT_P1': (8, 32, 102),
    'AKI_ELBOW_DROP_P1': (26, 40, 146),
    'AKI_LARIAT_P1__RECV': (17, 34, 87),
}


def load_json_clips(clips_dir):
    out = {}
    for name, fid, gated in CLIPS12:
        p = os.path.join(clips_dir, f'{name}.json')
        if not os.path.exists(p):
            raise SystemExit(f'missing clip JSON: {p}')
        cj = json.load(open(p))
        frames = [{j: np.array(k['pose'][j], dtype=float)
                   for j in conv.POSE_JOINTS} for k in cj['keys']]
        out[name] = (cj, frames)
    return out


def spike_check(frames):
    """G2-style: max step + out-and-back spikes. Same refined rule as
    the converter's G2 (v3): a spike is two big opposite steps AND a
    return to near the start -- a whip apex reverses direction but
    keeps travelling, and is not a spike."""
    worst, spikes = 0.0, []
    P = {j: np.array([fr[j] for fr in frames]) for j in conv.POSE_JOINTS}
    for j in conv.POSE_JOINTS:
        steps = np.diff(P[j], axis=0)
        mags = np.linalg.norm(steps, axis=1)
        if len(mags):
            worst = max(worst, float(mags.max()))
        for f in range(len(steps) - 1):
            if mags[f] > 0.25 and mags[f + 1] > 0.25:
                cos = float(np.dot(steps[f], steps[f + 1]) / (mags[f] * mags[f + 1]))
                net = float(np.linalg.norm(P[j][f + 2] - P[j][f]))
                if cos < -0.5 and net < 0.25 * (mags[f] + mags[f + 1]):
                    spikes.append(f'{j} f{f + 1}: {mags[f]:.2f}m then '
                                  f'{mags[f + 1]:.2f}m back (cos {cos:.2f}, net {net:.2f}m)')
    return worst, spikes


def geometry_check(frames):
    """G6-style on shipped JSONs: bone lengths, floor, hip-ride."""
    worst_stretch, worst_sink, worst_hip = 0.0, 0.0, 0.0
    for fr in frames:
        for a, b in conv.BONES:
            rest = float(np.linalg.norm(np.array(conv.REST[a]) - np.array(conv.REST[b])))
            got = float(np.linalg.norm(fr[a] - fr[b]))
            worst_stretch = max(worst_stretch, abs(got - rest))
        for foot in ('ftL', 'ftR'):
            worst_sink = min(worst_sink, float(fr[foot][1]))
        for hip in ('hipL', 'hipR'):
            want = fr['pelvis'][1] + (conv.REST[hip][1] - conv.REST['pelvis'][1])
            worst_hip = max(worst_hip, abs(fr[hip][1] - want))
    return worst_stretch, worst_sink, worst_hip


def main():
    ap = argparse.ArgumentParser(description=__doc__.split('\n')[0])
    ap.add_argument('bank', help='W3c bank dir')
    ap.add_argument('clips', help='dir with the 12 v3 clip JSONs')
    ap.add_argument('--v2dir', help='dir with v2 clip JSONs (before/after)')
    args = ap.parse_args()

    all_ok = True
    print('=== V1: converter gates G1-G7 ===')
    results = conv.run_gates(args.bank, verbose=False)
    for g, (ok, msgs) in results.items():
        print(f'  {g}: {"PASS" if ok else "FAIL"}')
        if not ok:
            all_ok = False
            for m in msgs:
                print(f'      {m}')
    # G7 detail (the fold table) is the point of this lane: print it.
    for m in results['G7'][1]:
        print(f'      {m}')

    print('=== V2+V3+V4: the 12 shipped v3 clips ===')
    clips = load_json_clips(args.clips)
    for name, fid, gated in CLIPS12:
        cj, frames = clips[name]
        m = conv.posture_metrics(frames)
        worst_step, spikes = spike_check(frames)
        ws, sink, hip = geometry_check(frames)
        ok = True
        reasons = []
        if gated and m['fold'] > 0:
            ok = False
            reasons.append(f'fold {m["fold"]}/{m["n"]}')
        if spikes:
            ok = False
            reasons.append(f'{len(spikes)} spike(s): {spikes[0]}')
        if worst_step >= 1.0:
            ok = False
            reasons.append(f'teleport step {worst_step:.2f} m')
        if ws > 0.02:
            ok = False
            reasons.append(f'bone stretch {ws:.3f} m')
        if sink < -0.01:
            ok = False
            reasons.append(f'foot below floor {sink:.3f} m')
        if hip > 0.02:
            ok = False
            reasons.append(f'hip-ride err {hip:.3f} m')
        if not ok:
            all_ok = False
        print(f"  {name:32s} {'PASS' if ok else 'FAIL ' + '; '.join(reasons)} | "
              f"fold {m['fold']}/{m['n']} pitch {m['worst_pitch']:.0f}deg "
              f"hdlow {m['hdlow']} fly2 {m['fly2']} | max step {worst_step:.3f} m "
              f"| stretch {ws:.4f} sink {sink:.3f} hip {hip:.4f}")

    print('=== V5: Gore regression (0x3BBA re-converted with v3) ===')
    stance = conv.StanceRef(args.bank)
    clip = conv.load_clip(args.bank, '3BBA')
    frames = conv.fk_clip(clip, stance)
    om = clip[:, conv.J['OverallMovement'], :].astype(int)
    dip = int(np.argmin(om[:, 1]))
    lean = frames[dip]['chest'][0] - frames[dip]['pelvis'][0]
    lean0 = frames[0]['chest'][0] - frames[0]['pelvis'][0]
    py = np.array([fr['pelvis'][1] for fr in frames])
    m = conv.posture_metrics(frames)
    ok5 = py.min() < 0.45 and lean > lean0 and m['fold'] == 0
    if not ok5:
        all_ok = False
    print(f"  {'PASS' if ok5 else 'FAIL'}: min pelvis {py.min():.2f} m "
          f"(v2: 0.37, want < 0.45 = still launches), impact lean "
          f"{lean - lean0:+.3f} m (want > 0), fold {m['fold']}/{m['n']}")

    print('=== V7: limb extension (the v3.0 Big Boot lesson) ===')
    # v3.0 passed V1-V6 with a Big Boot whose foot peaked at 0.33 m --
    # the kick was invisible in the frames. The gates check posture
    # and smoothness, not whether a strike actually extends.
    for name, joints, thresh, what in [
            ('AKI_BIG_BOOT', ('ftL', 'ftR'), 0.70, 'foot'),
            ('AKI_RUNNING_KNEE_STRIKE_P1', ('knL', 'knR'), 0.80, 'knee')]:
        cj, frames = clips[name]
        peak = max(float(fr[j][1]) for fr in frames for j in joints)
        ok7 = peak >= thresh
        if not ok7:
            all_ok = False
        print(f"  {'PASS' if ok7 else 'FAIL'}: {name} max {what} height "
              f"{peak:.2f} m (want >= {thresh:.2f} m)")

    print('=== V6: before/after vs v2 (report only) ===')
    tot2 = tot3 = n2 = n3 = 0
    for name, fid, gated in CLIPS12:
        cj, frames = clips[name]
        m = conv.posture_metrics(frames)
        f2, n_2, p2 = V2_S4[name]
        tot2 += f2
        n2 += n_2
        tot3 += m['fold']
        n3 += m['n']
        print(f"  {name:32s} v2 fold {f2:2d}/{n_2:2d} ({100*f2/n_2:3.0f}%) pitch {p2:3d}deg | "
              f"v3 fold {m['fold']:2d}/{m['n']:2d} ({m['fold_pct']:3.0f}%) pitch {m['worst_pitch']:3.0f}deg")
    print(f"  TOTAL: v2 {tot2}/{n2} ({100*tot2/n2:.0f}%) -> v3 {tot3}/{n3} ({100*tot3/n3:.0f}%) folded keys")

    print(f"\n{'ALL CHECKS PASS' if all_ok else 'FAILURES ABOVE'}")
    return 0 if all_ok else 1


if __name__ == '__main__':
    sys.exit(main())
