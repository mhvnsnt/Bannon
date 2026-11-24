#!/bin/bash
# contact_sheet.sh <frames_dir> <out.png> [n=8] — tile N evenly-spaced frames
# for a quick eye-check of a render.
set -u
DIR="$1"; OUT="$2"; N="${3:-8}"
frames=( $(ls "$DIR"/f_*.jpg | sort) )
total=${#frames[@]}
mkdir -p /tmp/sheet && rm -f /tmp/sheet/s_*.png
for i in $(seq 0 $((N-1))); do
  idx=$(( i * (total - 1) / (N - 1) ))
  cp "${frames[$idx]}" "/tmp/sheet/s_$(printf %02d $i).png"
done
montage /tmp/sheet/s_*.png -tile 4x -geometry +2+2 -background black "$OUT"
echo "sheet: $OUT ($total frames)"
