#!/bin/bash
# verify_koc2_real.sh — per-render checks for the real-model set:
# ffprobe frame count + full decode + 8-frame contact sheet + an 8-frame
# REAL-vs-GENERIC comparison sheet (same timestamps, real on top, generic
# below) for eye-verification against the reference.
# Usage: bash work/koc2-video/verify_koc2_real.sh <slug> <expected_frames>
# slug e.g. nakamura-dropkick; sheets -> work/koc2-video/verify/
set -u
cd ~/workspace/nakamura-side-by-side
SLUG="$1"; EXPECT="$2"
MP4="renders/koc2-real/$SLUG.mp4"
REF="renders/$SLUG.mp4"
mkdir -p work/koc2-video/verify/tmp
echo "=== koc2-real/$SLUG (expect $EXPECT frames) ==="
ffprobe -v error -select_streams v:0 -show_entries stream=nb_frames,r_frame_rate,width,height,duration -of default=noprint_wrappers=1 "$MP4"
ffmpeg -v error -i "$MP4" -f null - && echo "full decode OK"
DUR=$(ffprobe -v error -show_entries format=duration -of csv=p=0 "$MP4")
python3 - "$SLUG" "$DUR" <<'EOF'
import subprocess, sys, os
slug, dur = sys.argv[1], float(sys.argv[2])
tmp = "work/koc2-video/verify/tmp"
os.makedirs(tmp, exist_ok=True)
ts = [dur*(i+0.5)/8 for i in range(8)]
for i, t in enumerate(ts):
    subprocess.run(["ffmpeg","-v","error","-y","-ss",f"{t:.3f}","-i",
                    f"renders/koc2-real/{slug}.mp4","-frames:v","1",
                    f"{tmp}/{slug}_{i}.png"], check=True)
    subprocess.run(["ffmpeg","-v","error","-y","-ss",f"{t:.3f}","-i",
                    f"renders/{slug}.mp4","-frames:v","1",
                    f"{tmp}/{slug}_ref_{i}.png"], check=True)
# contact sheet (real only, 4x2)
subprocess.run(["ffmpeg","-v","error","-y"] +
               sum([["-i",f"{tmp}/{slug}_{i}.png"] for i in range(8)],[]) +
               ["-filter_complex","[0][1][2][3]hstack=4[top];[4][5][6][7]hstack=4[bot];[top][bot]vstack",
                f"work/koc2-video/verify/{slug}_sheet.png"], check=True)
# comparison sheet: 8 columns? No — 4 pairs per row, real above generic.
# Build pair strips first (real over generic, each pair 960x1080), then hstack 4 per row.
for i in range(8):
    subprocess.run(["ffmpeg","-v","error","-y","-i",f"{tmp}/{slug}_{i}.png",
                    "-i",f"{tmp}/{slug}_ref_{i}.png","-filter_complex",
                    "[0][1]vstack",f"{tmp}/{slug}_pair_{i}.png"], check=True)
subprocess.run(["ffmpeg","-v","error","-y"] +
               sum([["-i",f"{tmp}/{slug}_pair_{i}.png"] for i in range(8)],[]) +
               ["-filter_complex",
                "[0][1][2][3]hstack=4[top];[4][5][6][7]hstack=4[bot];[top][bot]vstack,scale=1920:-1",
                f"work/koc2-video/verify/{slug}_vs_generic.png"], check=True)
print("sheet ->", f"work/koc2-video/verify/{slug}_sheet.png")
print("compare ->", f"work/koc2-video/verify/{slug}_vs_generic.png")
EOF
ls -la "$MP4" "renders/koc2-real/$SLUG.gif" 2>/dev/null
