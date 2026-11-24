#!/usr/bin/env python3
"""Probe: P2 receiver leg pose f0-20 (crouch vs lift?) for the G1 diagnosis."""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import koc2_to_bannon as k2b

k2b.MVS_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)),
                           "v11_mvs")
from koc2_mvs_lzss import decompress  # noqa: E402
from koc2_mvs_parse import parse_motion, sample_motion  # noqa: E402


def deg(x):
    return math.degrees(x)


def main():
    stance = k2b.StanceRef()
    for mid in (7642, 7641):
        m = parse_motion(decompress(
            open(f"{k2b.MVS_DIR}/file{mid:05d}.bin", "rb").read()))
        print(f"=== MVS {mid} ===")
        for f in (0, 8, 12, 14, 16, 20):
            s = sample_motion(m, f)
            fr = k2b.fk_frame(s, stance, 0.0)
            parts = [f"f{f:2d} j1A {deg(s['joints'][1][0]):+6.1f}"]
            for tr, nm in ((13, "hipL"), (14, "knL"), (26, "hipR"),
                           (27, "knR")):
                ref = stance.rot[tr]
                dl = tuple(round(deg(k2b.wrap_delta(
                    ref[c], s["joints"][tr][c])), 1) for c in range(3))
                parts.append(f"{nm}{dl}")
            parts.append(
                f"| ftL y {fr['ftL'][1]:.2f} x {fr['ftL'][0]:+.2f} "
                f"| ftR y {fr['ftR'][1]:.2f} x {fr['ftR'][0]:+.2f} "
                f"| knL y {fr['knL'][1]:.2f} x {fr['knL'][0]:+.2f} "
                f"| hipL y {fr['hipL'][1]:.2f}")
            print(" ".join(parts))


if __name__ == "__main__":
    main()
