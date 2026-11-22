#!/usr/bin/env python3
"""make_sidecar.py — write a <out>.map.json sidecar from a KNOWN map
(perm/signs/scale from a transfer log) + the plain files' centers.
Used for models transferred before transfer_rig.py wrote sidecars itself.
The offset is recomputed exactly as solve_twin_map does it:
  off[perm[a]] = t_c[perm[a]] - signs[a]*s*r_c[a].

Usage: python3 make_sidecar.py <out.glb> <twin_plain.glb> <unrigged_plain.glb>
         <perm csv> <signs csv> <scale> <bounds_err_m>
"""
import json
import sys

import numpy as np

sys.path.insert(0, __file__.rsplit('/', 1)[0])
from transfer_rig import read_glb, acc_data  # noqa: E402


def main():
    out_path, twin_path, unr_path = sys.argv[1:4]
    perm = tuple(int(x) for x in sys.argv[4].split(','))
    signs = tuple(float(x) for x in sys.argv[5].split(','))
    s = float(sys.argv[6])
    err = float(sys.argv[7])
    jt, bt = read_glb(twin_path)
    ju, bu = read_glb(unr_path)
    p_rig = acc_data(jt, bt, jt['meshes'][0]['primitives'][0]['attributes']['POSITION'],
                     np.float32, 3).astype(np.float64)
    p_tgt = acc_data(ju, bu, ju['meshes'][0]['primitives'][0]['attributes']['POSITION'],
                     np.float32, 3).astype(np.float64)
    r_min, r_max = p_rig.min(0), p_rig.max(0)
    t_min, t_max = p_tgt.min(0), p_tgt.max(0)
    r_c, t_c = (r_min + r_max) / 2.0, (t_min + t_max) / 2.0
    off = np.empty(3)
    for a in range(3):
        off[perm[a]] = t_c[perm[a]] - signs[a] * s * r_c[a]
    P = np.zeros((4, 4))
    for a in range(3):
        P[perm[a], a] = signs[a] * s
    P[:3, 3] = off
    P[3, 3] = 1.0
    with open(out_path + '.map.json', 'w') as f:
        json.dump({'P_map': P.tolist(), 'perm': list(perm), 'signs': list(signs),
                   'scale': s, 'offset': off.tolist(), 'bounds_err_m': err}, f, indent=1)
    print(f'wrote {out_path}.map.json  offset={off.tolist()}')


if __name__ == '__main__':
    main()
