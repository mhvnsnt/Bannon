#!/usr/bin/env python3
"""Fast v1.2 config diagnostic: the discriminating numbers only.

Usage: python3 diag_v12.py --order YZX --base rest --local-mode matrix --fk-mode chain
Reports: G1 stance (head height, feet height), German f0 (feet, spine lean,
P1 hands), G6 bridge, G7 fit (offset + hand-belly), G8 end geometry.
"""
import argparse, sys
import numpy as np
sys.path.insert(0, '.')
import vpw2_to_bannon_v12 as v12


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--order', default='YZX')
    ap.add_argument('--base', default='rest')
    ap.add_argument('--local-mode', default='matrix')
    ap.add_argument('--fk-mode', default='chain')
    ap.add_argument('--root-scale', type=float, default=0.00525)
    ap.add_argument('--root-model', default='rel')
    ap.add_argument('--rotvec', action='store_true')
    a = ap.parse_args()
    if a.rotvec:
        v12.ROTVEC = True
    kw = {'order': a.order, 'root_scale': a.root_scale,
          'root_model': a.root_model, 'local_mode': a.local_mode,
          'fk_mode': a.fk_mode}
    stance = v12.StanceRef('bank', order=a.order, base_mode=a.base)
    print(f'== order={a.order} base={a.base} local={a.local_mode} fk={a.fk_mode} ==')
    # G1 stance
    fr, _, _ = v12.fk_clip(v12.load_clip('bank', '1A90'), stance, **kw)
    head_y = [f['head'][1] for f in fr]
    ft = [min(f['ftL'][1], f['ftR'][1]) for f in fr]
    ftmax = [max(f['ftL'][1], f['ftR'][1]) for f in fr]
    print(f'G1 stance: head y {np.mean(head_y):.2f} (want 1.35-1.60), '
          f'feet y min {np.min(ft):.3f} max {np.max(ftmax):.3f} (want ~0.05)')
    # German f0: P2 feet + spine lean
    f2, _, _ = v12.fk_clip(v12.load_clip('bank', '27E9'), stance, **kw)
    f0 = f2[0]
    lean = f0['chest'][0] - f0['pelvis'][0]
    print(f'German P2 f0: feet y {f0["ftL"][1]:.2f}/{f0["ftR"][1]:.2f} '
          f'(want ~0.05), chest lean {lean:+.2f} (want ~0 upright), '
          f'head y {f0["head"][1]:.2f}, head x {f0["head"][0]:+.2f}')
    # G6 bridge (P1 end)
    f1, _, _ = v12.fk_clip(v12.load_clip('bank', '27E8'), stance, **kw)
    e1 = f1[-1]
    print(f'G6 P1 bridge: head {e1["head"][0]-e1["pelvis"][0]:+.2f} m fwd, '
          f'{e1["head"][1]-e1["pelvis"][1]:+.2f} m above pelvis (want back+below)')
    # G7 fit
    d, info = v12.fit_grapple_offset('bank', '27E8', '27E9', stance,
                                     verbose=False, **kw)
    print(f'G7 fit: offset {d:.3f} m, hand-belly mean '
          f'{info["hand_to_belly_m"]["mean"]:.3f} m (want <=0.15), '
          f'waist-centre mean {info["hand_to_waist_center_m"]["mean"]:.3f} m')
    # G8 end geometry
    f1w, r1, _ = v12.fk_clip(v12.load_clip('bank', '27E8'), stance,
                             root_start=(0.0, 0.0), **kw)
    f2w, r2, _ = v12.fk_clip(v12.load_clip('bank', '27E9'), stance,
                             root_start=(d, 0.0), **kw)
    w1, w2 = v12.world_frames(f1w, r1), v12.world_frames(f2w, r2)
    e1, e2 = w1[-1], w2[-1]
    print(f'G8 end: P2-P1 pelvis x {e2["pelvis"][0]-e1["pelvis"][0]:+.2f} '
          f'(want <0), P2 head-pelvis {e2["head"][1]-e2["pelvis"][1]:+.2f} '
          f'(want <-0.3), P2 head y {e2["head"][1]:.2f} (want 0-0.30), '
          f'P2 pelvis y {e2["pelvis"][1]:.2f} (want 0.40-0.80)')
    print(f'    P2 root travel x {r2[-1][0]-r2[0][0]:+.2f} z {r2[-1][1]-r2[0][1]:+.2f}')


if __name__ == '__main__':
    main()
