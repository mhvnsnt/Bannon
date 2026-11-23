#!/bin/bash
# verify_render.sh — per-render checks: ffprobe frame count + full decode
# + 8-frame contact sheet (from the mp4, for eye-verification in motion
# context) + spot frames. Usage: bash work/verify_render.sh <slug> <expected_frames>
# slug e.g. nakamura-middle-kick; sheet -> work/verify/<slug>_sheet.png
set -u
cd ~/workspace/nakamura-side-by-side
SLUG="$1"; EXPECT="$2"
MP4="renders/$SLUG.mp4"
mkdir -p work/verify
echo "=== $SLUG (expect $EXPECT frames) ==="
ffprobe -v error -select_streams v:0 -show_entries stream=nb_frames,r_frame_rate,width,height,duration -of default=noprint_wrappers=1 "$MP4"
ffmpeg -v error -i "$MP4" -f null - && echo "full decode OK"
# 8 evenly spaced frames across the clip -> contact sheet
DUR=$(ffprobe -v error -show_entries format=duration -of csv=p=0 "$MP4")
python3 - "$SLUG" "$DUR" <<'EOF'
import subprocess, sys, os
slug, dur = sys.argv[1], float(sys.argv[2])
os.makedirs("work/verify/tmp", exist_ok=True)
ts = [dur*(i+0.5)/8 for i in range(8)]
for i, t in enumerate(ts):
    subprocess.run(["ffmpeg","-v","error","-y","-ss",f"{t:.3f}","-i",f"renders/{slug}.mp4",
                    "-frames:v","1",f"work/verify/tmp/{slug}_{i}.png"], check=True)
subprocess.run(["ffmpeg","-v","error","-y"] +
               sum([["-i",f"work/verify/tmp/{slug}_{i}.png"] for i in range(8)],[]) +
               ["-filter_complex","[0][1][2][3]hstack=4[top];[4][5][6][7]hstack=4[bot];[top][bot]vstack",
                f"work/verify/{slug}_sheet.png"], check=True)
print("sheet ->", f"work/verify/{slug}_sheet.png")
EOF
ls -la "$MP4" "renders/$SLUG.gif" 2>/dev/null
