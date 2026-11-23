#!/usr/bin/env python3
"""assemble_sbs.py — assemble side-by-side VPW2<->KoC2 videos from already-
rendered frame dirs (driver v3 renders in ~/workspace/anim-real-models/).

Replicates compose.py's assembly (frames_to_mp4 + side_by_side + mp4_to_gif):
freeze-pad the shorter side (tpad, honest timing — no speed change), hstack
with labels, title centered. No impact alignment (KoC2 pairs are phase-
locked; the sides start together at t=0).

Usage:
  python3 assemble_sbs.py --left renders/vpw2-mixamo --right renders/koc2-mixamo \
      --title "Bannon German suplexes Viper" --out videos/bannon-vs-viper
Outputs: <out>.mp4 + <out>.gif
"""
import argparse
import os
import subprocess
import sys

FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"


def run(cmd):
    print("+", " ".join(str(c) for c in cmd), flush=True)
    r = subprocess.run(cmd)
    if r.returncode != 0:
        raise SystemExit(f"FAILED ({r.returncode}): {cmd[0]}")
    return r


def frames_to_mp4(frames_dir, out_mp4, fps=60):
    run(["ffmpeg", "-y", "-v", "error",
         "-framerate", str(fps), "-i", os.path.join(frames_dir, "f_%04d.jpg"),
         "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "20",
         "-movflags", "+faststart", out_mp4])


def mp4_to_gif(in_mp4, out_gif, width=640, fps=20):
    pal = out_gif + ".palette.png"
    run(["ffmpeg", "-y", "-v", "error", "-i", in_mp4,
         "-vf", f"fps={fps},scale={width}:-1:flags=lanczos,palettegen",
         pal])
    run(["ffmpeg", "-y", "-v", "error", "-i", in_mp4, "-i", pal,
         "-lavfi", f"fps={fps},scale={width}:-1:flags=lanczos[x];[x][1:v]paletteuse",
         "-loop", "0", out_gif])
    os.remove(pal)


def side_by_side(left_mp4, right_mp4, out_mp4, left_label, right_label,
                 move_title, fps=60):
    def dur(p):
        r = subprocess.run(["ffprobe", "-v", "error", "-show_entries",
                            "format=duration", "-of", "csv=p=0", p],
                           capture_output=True, text=True)
        return float(r.stdout.strip())
    dl, dr = dur(left_mp4), dur(right_mp4)
    d = max(dl, dr)
    filt = (
        "[0:v]tpad=stop_mode=clone:stop_duration={:.3f},"
        "drawtext=fontfile={}:text='{}':fontsize=28:fontcolor=white:"
        "box=1:boxcolor=black@0.6:boxborderw=8:x=16:y=16[l];"
        "[1:v]tpad=stop_mode=clone:stop_duration={:.3f},"
        "drawtext=fontfile={}:text='{}':fontsize=28:fontcolor=white:"
        "box=1:boxcolor=black@0.6:boxborderw=8:x=w-text_w-16:y=16[r];"
        "[l][r]hstack,"
        "drawtext=fontfile={}:text='{}':fontsize=32:fontcolor=yellow:"
        "box=1:boxcolor=black@0.6:boxborderw=10:x=(w-text_w)/2:y=16"
    ).format(d - dl, FONT, left_label.replace("'", r"\'"),
             d - dr, FONT, right_label.replace("'", r"\'"),
             FONT, move_title.replace("'", r"\'"))
    run(["ffmpeg", "-y", "-v", "error", "-i", left_mp4, "-i", right_mp4,
         "-filter_complex", filt,
         "-c:v", "libx264", "-pix_fmt", "yuv420p", "-crf", "20",
         "-movflags", "+faststart", "-t", f"{d:.3f}", out_mp4])
    print(f"SBS: left {dl:.2f}s + right {dr:.2f}s -> {d:.2f}s")


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--left", required=True, help="left frame dir (VPW2)")
    p.add_argument("--right", required=True, help="right frame dir (KoC2)")
    p.add_argument("--title", required=True)
    p.add_argument("--out", required=True)
    p.add_argument("--fps", type=int, default=60)
    p.add_argument("--move", default="German Suplex")
    args = p.parse_args()
    os.makedirs(os.path.dirname(args.out) or ".", exist_ok=True)
    tmp = args.out + ".tmp"
    os.makedirs(tmp, exist_ok=True)
    left_mp4 = os.path.join(tmp, "left.mp4")
    right_mp4 = os.path.join(tmp, "right.mp4")
    frames_to_mp4(args.left, left_mp4, args.fps)
    frames_to_mp4(args.right, right_mp4, args.fps)
    side_by_side(left_mp4, right_mp4, args.out + ".mp4",
                 f"VPW2 - {args.move}", f"KoC2 - {args.move}",
                 args.title, args.fps)
    mp4_to_gif(args.out + ".mp4", args.out + ".gif")
    import shutil
    shutil.rmtree(tmp, ignore_errors=True)
    print(f"DONE {args.out}.mp4 + {args.out}.gif")


if __name__ == "__main__":
    main()
