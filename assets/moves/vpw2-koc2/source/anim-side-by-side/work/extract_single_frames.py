#!/usr/bin/env python3
"""extract_single_frames.py — rebuild /tmp single-frame dirs from the finished
single mp4s (no Blender re-render), for the SBS composer.

Why: /tmp was wiped by the reboot, so sbs_proof.py's fallback would re-render
all 20 singles (~2,700 Blender frames, 11-45 h under current load). The single
mp4s ARE those same rendered frames (1 JPG = 1 mp4 frame at 60 fps), so
extracting them recovers the frames in seconds of ffmpeg.

Title removal: the single mp4s have the single title baked at top-center
(yellow, y~6-56). The SBS composer adds its own side + center labels, so the
baked title must go. Measured 2026-11-21: the render background is FLAT
(87,87,96) from y=0 to at least y=150, and the v2 framing fix guarantees no
body joint ever lands above y=74 px. So painting y=0..60 full-width with the
background colour (sampled per move from pixel (10,30) of frame 0, always
title-free) is seamless. Verified on Kobashi f27 before adopting.

Usage:
  python3 work/extract_single_frames.py <single-mp4> <frames-dir>
Frames land as <frames-dir>/f_%04d.jpg. Prints the frame count; the caller
checks it against the mp4's frame count.
"""
import subprocess
import sys
from PIL import Image


def sample_bg(mp4):
    """Background colour from pixel (10,30) of frame 0 (title-free zone)."""
    subprocess.run(["ffmpeg", "-y", "-v", "error", "-i", mp4,
                    "-vf", "select='eq(n\\,0)'", "-vsync", "0",
                    "/tmp/_bg_sample.png"], check=True)
    im = Image.open("/tmp/_bg_sample.png").convert("RGB")
    return im.getpixel((10, 30))


def main():
    mp4, outdir = sys.argv[1], sys.argv[2]
    r, g, b = sample_bg(mp4)
    hexcol = f"0x{r:02x}{g:02x}{b:02x}"
    print(f"{mp4}: bg=({r},{g},{b}) painting y=0..60 -> {outdir}")
    import os
    os.makedirs(outdir, exist_ok=True)
    subprocess.run(["ffmpeg", "-y", "-v", "error", "-i", mp4,
                    "-vf", f"drawbox=x=0:y=0:w=iw:h=60:color={hexcol}:t=fill",
                    "-vsync", "0", f"{outdir}/f_%04d.jpg"], check=True)
    n = len(__import__("glob").glob(f"{outdir}/f_*.jpg"))
    print(f"{outdir}: {n} frames")


if __name__ == "__main__":
    main()
