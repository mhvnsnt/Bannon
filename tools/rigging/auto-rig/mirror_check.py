#!/usr/bin/env python3
"""mirror_check.py — decide between the two near-tied X-sign maps for Vain.

The p90 trial scored (-1,1,1) at 3.81 mm vs (+1,1,1) at 4.48 mm — close,
because a near-symmetric body barely discriminates a mirror in the p90.
This script reports median AND p90 for both sign options on a fresh 20k
sample (bigger sample = tighter medians), plus the determinant of each map
(the true map MUST be a proper rotation, det +1: the target is a
re-tessellation of the twin, not a mirror image of it).

Usage: python3 mirror_check.py <twin_plain.glb> <unrigged_plain.glb>
"""
import sys

import numpy as np

sys.path.insert(0, __file__.rsplit('/', 1)[0])
from transfer_rig import read_glb, acc_data  # noqa: E402


def main():
    twin_path, unr_path = sys.argv[1:3]
    jt, bt = read_glb(twin_path)
    ju, bu = read_glb(unr_path)
    p_rig = acc_data(jt, bt, jt['meshes'][0]['primitives'][0]['attributes']['POSITION'],
                     np.float32, 3).astype(np.float64)
    p_tgt = acc_data(ju, bu, ju['meshes'][0]['primitives'][0]['attributes']['POSITION'],
                     np.float32, 3).astype(np.float64)
    r_min, r_max = p_rig.min(0), p_rig.max(0)
    t_min, t_max = p_tgt.min(0), p_tgt.max(0)
    r_span, t_span = r_max - r_min, t_max - t_min
    r_c, t_c = (r_min + r_max) / 2.0, (t_min + t_max) / 2.0
    perm = (2, 1, 0)
    ratios = np.array([t_span[perm[a]] / r_span[a] for a in range(3)])
    s = float(np.median(ratios))
    rng = np.random.default_rng(1)  # different seed from the transfer
    idx = rng.choice(len(p_rig), size=20000, replace=False)
    ps = p_rig[idx]
    from scipy.spatial import cKDTree
    tree = cKDTree(p_tgt)
    for signs in [(-1.0, 1.0, 1.0), (1.0, 1.0, 1.0)]:
        off = np.empty(3)
        for a in range(3):
            off[perm[a]] = t_c[perm[a]] - signs[a] * s * r_c[a]
        mapped = np.empty_like(ps)
        for a in range(3):
            mapped[:, perm[a]] = signs[a] * s * ps[:, a] + off[perm[a]]
        d, _ = tree.query(mapped, k=1)
        # determinant of the 3x3 map: perm sign x sign product
        P = np.zeros((3, 3))
        for a in range(3):
            P[perm[a], a] = signs[a] * s
        det = np.linalg.det(P) / (s ** 3)
        print(f'signs={signs} det={det:+.0f} median={np.median(d) * 1000:.2f} mm '
              f'p90={np.percentile(d, 90) * 1000:.2f} mm '
              f'frac<1mm={100 * (d < 0.001).mean():.1f}%')
    print('NOTE: the true map must have det +1 (proper rotation). '
          'A det -1 map would mirror the skeleton.')


if __name__ == '__main__':
    main()
