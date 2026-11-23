#!/usr/bin/env python3
"""verify_videos.py — extract check frames at t=0/0.5/1.5/2.7s from
both SBS videos and build 2x2 contact sheets with timestamp labels.
Also extracts the same timestamps from the individual side frame
dirs (full-res, for joint-articulation close-ups).
Usage: python3 verify_videos.py (run from part-b/)
"""
import os
import subprocess

from PIL import Image, ImageDraw

PB = "/home/hatch/workspace/anim-perfect-rigs/part-b"
VID = os.path.join(PB, "videos")
EV = os.path.join(PB, "evidence")
TIMES = (0.0, 0.5, 1.5, 2.7)
FPS = 60


def extract(video, t, out):
    subprocess.run(["ffmpeg", "-y", "-v", "error", "-ss", str(t),
                    "-i", video, "-frames:v", "1", out],
                   check=True)


def sheet(frames, out, title):
    imgs = [Image.open(f) for f in frames]
    w, h = imgs[0].size
    sw, sh = w // 2, h // 2
    thumbs = [im.resize((sw, sh), Image.LANCZOS) for im in imgs]
    bar = 28
    canvas = Image.new("RGB", (sw * 2, sh * 2 + bar), (20, 20, 20))
    d = ImageDraw.Draw(canvas)
    d.text((10, 8), title, fill=(255, 255, 255))
    for i, th in enumerate(thumbs):
        x = (i % 2) * sw
        y = bar + (i // 2) * sh
        canvas.paste(th, (x, y))
        d.text((x + 8, y + 8), f"t={TIMES[i]:.1f}s",
               fill=(255, 255, 0))
    canvas.save(out)
    print(f"wrote {out}")


def main():
    os.makedirs(EV, exist_ok=True)
    for tag in ("vpw2-rig-bannon-vs-viper",
                "koc2-rig-neville-vs-ronye"):
        video = os.path.join(VID, f"{tag}.mp4")
        frames = []
        for t in TIMES:
            out = os.path.join(EV, f"check_{tag}_t{t:.1f}.png")
            extract(video, t, out)
            frames.append(out)
        sheet(frames, os.path.join(EV, f"contact_{tag}.png"), tag)
    # side-frame close-ups at the same timestamps (KoC2 sides only;
    # the VPW2 sides freeze-pad after 0.37s so t>=0.5 is the hold)
    for side in ("koc2-vpw2rig", "koc2-koc2rig"):
        for t in TIMES:
            n = min(int(round(t * FPS)) + 1, 161)
            src = os.path.join(PB, "renders", side, f"f_{n:04d}.jpg")
            dst = os.path.join(EV, f"side_{side}_t{t:.1f}.jpg")
            if os.path.exists(src):
                subprocess.run(["cp", src, dst], check=True)
                print(f"copied {dst}")
    print("VERIFY VIDEOS DONE")


if __name__ == "__main__":
    main()
