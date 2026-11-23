#!/usr/bin/env python3
"""find_idle_frame.py — find the best standing/idle frame in a 2K26 AnimIT clip.

The 97-clip AnimIT bank has NO idle clip (verified against the manifest:
moves + one entrance only). The closest standing clip is the Entrance
(motion 65535, 1361 frames) — entrances start with the wrestler standing.
This script scores every Nth frame as idle-like:

  - spine straight: |J_Head.x - J_Hips.x| small (lateral lean, cm)
  - arms at sides: wrists below shoulders (2K space: -Y is up, so wrist
    Y > shoulder Y) and near the hips laterally
  - feet on ground: both feet near Y=0, feet apart ~shoulder width
  - stillness: joint positions barely move vs +-5 frames

2K26 space: cm, +X left, -Y up, -Z forward. FK via the Toxin lane's
clip_fk.py (proven: clip hashes are FNV-1a 64 of bone names).

Usage:
  python3 find_idle_frame.py <clip.json> [--step 5] [--top 10]
"""
import json
import sys

import numpy as np

sys.path.insert(0, '/home/hatch/workspace/bannon-idle-rig-fix/tools')
from clip_fk import Rig26, load_clip  # noqa: E402


def score_frame(rig, named, f):
    """Return (score, detail dict). Lower score = more idle-like."""
    from clip_fk import fk_frame
    W = fk_frame(rig, named, f)
    def P(n):
        return W[n][0]
    hips = P('J_Hips')
    head = P('J_Head')
    chest = P('J_Chest')
    sh_l, sh_r = P('J_Shoulder_L'), P('J_Shoulder_R')
    wr_l, wr_r = P('J_Wrist_L'), P('J_Wrist_R')
    ft_l, ft_r = P('J_Foot_L'), P('J_Foot_R')
    # spine lateral lean (cm): head/chest X vs hips X
    lean = abs(head[0] - hips[0]) + abs(chest[0] - hips[0])
    # arms at sides: wrist height below shoulder (Y larger = lower, -Y up)
    # and wrist lateral distance from hips small-ish (arms hang, not out)
    arm_drop_l = wr_l[1] - sh_l[1]  # cm below shoulder; want > 40
    arm_drop_r = wr_r[1] - sh_r[1]
    arm_out_l = abs(wr_l[0] - hips[0])  # want ~20-35 (at the side)
    arm_out_r = abs(wr_r[0] - hips[0])
    # feet: near ground (Y~0), apart
    foot_h = abs(ft_l[1]) + abs(ft_r[1])
    foot_spread = abs(ft_l[0] - ft_r[0])  # want ~25-45
    # knees slightly bent is fine; check knee height vs straight leg
    score = 0.0
    score += lean * 3.0
    score += max(0, 40 - arm_drop_l) * 1.0 + max(0, 40 - arm_drop_r) * 1.0
    score += max(0, arm_out_l - 40) * 1.0 + max(0, arm_out_r - 40) * 1.0
    score += max(0, 15 - arm_out_l) * 0.5 + max(0, 15 - arm_out_r) * 0.5
    score += foot_h * 2.0
    score += abs(foot_spread - 35) * 0.3
    detail = {
        'lean_cm': round(float(lean), 1),
        'arm_drop_L': round(float(arm_drop_l), 1),
        'arm_drop_R': round(float(arm_drop_r), 1),
        'arm_out_L': round(float(arm_out_l), 1),
        'arm_out_R': round(float(arm_out_r), 1),
        'foot_h_cm': round(float(foot_h), 1),
        'foot_spread_cm': round(float(foot_spread), 1),
        'hips_y_cm': round(float(hips[1]), 1),
    }
    return score, detail


def stillness(rig, named, f, frames):
    """Mean joint displacement (cm) between f-5 and f+5 over key joints."""
    from clip_fk import fk_frame
    keys = ['J_Hips', 'J_Chest', 'J_Head', 'J_Wrist_L', 'J_Wrist_R',
            'J_Foot_L', 'J_Foot_R', 'J_Knee_L', 'J_Knee_R']
    a = fk_frame(rig, named, max(0, f - 5))
    b = fk_frame(rig, named, min(frames - 1, f + 5))
    ds = [np.linalg.norm(a[k][0] - b[k][0]) for k in keys]
    return float(np.mean(ds))


def main():
    clip_path = sys.argv[1]
    step = 5
    top_n = 10
    for a in sys.argv[2:]:
        if a.startswith('--step='):
            step = int(a.split('=', 1)[1])
        elif a.startswith('--top='):
            top_n = int(a.split('=', 1)[1])
    rig = Rig26()
    frames, named, dummy, meta = load_clip(clip_path, rig)
    print(f"clip: {meta.get('move_name')} frames={frames} "
          f"tracks={len(named)} dummy={len(dummy)}", flush=True)
    scored = []
    for f in range(0, frames, step):
        s, d = score_frame(rig, named, f)
        scored.append((s, f, d))
    scored.sort()
    print(f"--- top {top_n} by pose (before stillness) ---")
    for s, f, d in scored[:top_n]:
        st = stillness(rig, named, f, frames)
        print(f"f={f:5d} score={s:7.1f} still={st:5.1f}cm {d}")
    # combined: pose score + stillness penalty
    print(f"--- top {top_n} by pose + stillness ---")
    combined = []
    for s, f, d in scored[:40]:
        st = stillness(rig, named, f, frames)
        combined.append((s + st * 2.0, f, d, st))
    combined.sort()
    for s, f, d, st in combined[:top_n]:
        print(f"f={f:5d} combined={s:7.1f} still={st:5.1f}cm {d}")
    # also report frame 0 explicitly
    s0, d0 = score_frame(rig, named, 0)
    print(f"frame 0: score={s0:.1f} {d0}")


if __name__ == '__main__':
    main()
