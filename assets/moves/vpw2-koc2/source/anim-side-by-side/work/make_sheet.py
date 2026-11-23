#!/usr/bin/env python3
"""make_sheet.py — contact sheet from an mp4 WITHOUT imagemagick (ffmpeg only).

Usage: python3 work/make_sheet.py <mp4> <out.png> [n_frames=8] [cols=4]
Picks n_frames evenly spaced across the clip (first + last included),
scales each to 480x270, tiles cols-wide. For eye-verifying renders.
"""
import json
import subprocess
import sys


def nframes(mp4):
    r = subprocess.run(
        ["ffprobe", "-v", "error", "-count_frames", "-select_streams", "v:0",
         "-show_entries", "stream=nb_read_frames",
         "-of", "json", mp4],
        capture_output=True, text=True, check=True)
    return int(json.loads(r.stdout)["streams"][0]["nb_read_frames"])


def main():
    mp4, out = sys.argv[1], sys.argv[2]
    n = int(sys.argv[3]) if len(sys.argv) > 3 else 8
    cols = int(sys.argv[4]) if len(sys.argv) > 4 else 4
    total = nframes(mp4)
    if n >= total:
        idx = list(range(total))
    else:
        idx = sorted({round(i * (total - 1) / (n - 1)) for i in range(n)})
    sel = "+".join(f"eq(n\\,{i})" for i in idx)
    vf = f"select='{sel}',scale=480:270,tile={cols}x{len(idx) // cols + (1 if len(idx) % cols else 0)}"
    subprocess.run(["ffmpeg", "-y", "-v", "error", "-i", mp4,
                    "-vf", vf, "-vsync", "0", out], check=True)
    print(f"{out}: {len(idx)} frames of {total} (idx {idx})")


if __name__ == "__main__":
    main()
