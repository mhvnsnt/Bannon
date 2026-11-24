#!/usr/bin/env python3
"""proof_render_v2.py — German Suplex proof re-render through driver v2.

VPW2 v1.2 clips (left) + KoC2 v1.1b clips (right), same BANNON model +
camera, driver v2 (two-bone IK + root motion) with --scale-spine.

Sides render independently so a runtime restart only loses one side:
  python3 work/proof_render_v2.py --side left    # VPW2, 22 frames
  python3 work/proof_render_v2.py --side right   # KoC2, 161 frames
  python3 work/proof_render_v2.py --side stack   # SBS mp4 + gif
  python3 work/proof_render_v2.py --side all     # left, right, stack

Frames live in /tmp/sbs_frames/german-v2/{left,right} (kept — never
deleted by this script). Final outputs: renders/sbs-v2/german-suplex.mp4
+ .gif, plus per-side mp4s renders/sbs-v2/german-suplex-{vpw2,koc2}.mp4.

Run with the Blender env fixes (AGENTS.md):
  export XDG_RUNTIME_DIR=/tmp/xdg-runtime; unset WAYLAND_DISPLAY
  export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
  xvfb-run -a python3 work/proof_render_v2.py ...
"""
import argparse
import os
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
BASE = os.path.dirname(HERE)
sys.path.insert(0, HERE)
import compose  # noqa: E402

FRAMES = os.path.join(BASE, "work", "proof-frames-v2")
# NOTE (2026-11-21): frames live in the WORKSPACE, not /tmp. Two runtime
# restarts in ~90 min killed the render; the second wiped /tmp entirely
# (50 + 47 rendered frames lost). Workspace has headroom since the KoC2
# landing freed ~36G, and 161 JPGs are ~10 MB. --resume still applies.
OUTDIR = os.path.join(BASE, "renders", "sbs-v2")
RENDERER = os.path.join(HERE, "render_clip_blender_v2.py")

LEFT_P1 = os.path.join(BASE, "vpw2-clips-v12", "chono",
                       "german_suplex__P1.json")
LEFT_P2 = os.path.join(BASE, "vpw2-clips-v12", "chono",
                       "german_suplex__P2.json")
RIGHT_P1 = os.path.join(BASE, "koc2-clips-v11b",
                        "german_suplex__full__P1.json")
RIGHT_P2 = os.path.join(BASE, "koc2-clips-v11b",
                        "german_suplex__full__P2.json")


def render_left(resume=False):
    d = os.path.join(FRAMES, "left")
    compose.render_side(compose.GLB, LEFT_P1, LEFT_P2, d,
                        60, 960, 540, 0, 0.0,
                        renderer=RENDERER, scale_spine=True, resume=resume)
    os.makedirs(OUTDIR, exist_ok=True)
    compose.frames_to_mp4(d, os.path.join(OUTDIR, "german-suplex-vpw2.mp4"), 60)
    print("LEFT DONE")


def render_right(resume=False):
    d = os.path.join(FRAMES, "right")
    compose.render_side(compose.GLB, RIGHT_P1, RIGHT_P2, d,
                        60, 960, 540, 0, 0.0,
                        renderer=RENDERER, scale_spine=True, resume=resume)
    os.makedirs(OUTDIR, exist_ok=True)
    compose.frames_to_mp4(d, os.path.join(OUTDIR, "german-suplex-koc2.mp4"), 60)
    print("RIGHT DONE")


def stack():
    os.makedirs(OUTDIR, exist_ok=True)
    compose.side_by_side(
        os.path.join(OUTDIR, "german-suplex-vpw2.mp4"),
        os.path.join(OUTDIR, "german-suplex-koc2.mp4"),
        os.path.join(OUTDIR, "german-suplex.mp4"),
        "VPW2 - German Suplex", "KoC2 - German Suplex",
        "Chono - German Suplex (fixed pipeline)", 60)
    compose.mp4_to_gif(os.path.join(OUTDIR, "german-suplex.mp4"),
                       os.path.join(OUTDIR, "german-suplex.gif"))
    print("STACK DONE")


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--side", choices=["left", "right", "stack", "all"],
                   default="all")
    p.add_argument("--resume", action="store_true",
                   help="skip frames already rendered on disk (v2 driver)")
    args = p.parse_args()
    if args.side in ("left", "all"):
        render_left(args.resume)
    if args.side in ("right", "all"):
        render_right(args.resume)
    if args.side in ("stack", "all"):
        stack()


if __name__ == "__main__":
    main()
