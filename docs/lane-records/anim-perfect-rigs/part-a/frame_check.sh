#!/usr/bin/env bash
# frame_check.sh — extract verification frames from the assembled SBS videos
# at t=0 / 0.5 / 1.5 / 2.7 s (60 fps -> frames 0 / 30 / 90 / 162).
# Also renames driver frames fNNNN.jpg -> f_NNNN.jpg for assemble_sbs.py
# (the assembler hardcodes the f_%04d.jpg pattern; the driver writes f%04d).
set -u
cd "$(dirname "$0")"

rename_frames() {
  local d="$1"
  for f in "$d"/f[0-9]*.jpg; do
    [ -e "$f" ] || continue
    local base
    base=$(basename "$f")
    case "$base" in
      f_[0-9]*.jpg) ;;  # already renamed
      *) mv "$f" "$d/f_${base#f}" ;;
    esac
  done
  echo "$d: $(ls "$d"/f_*.jpg 2>/dev/null | wc -l) frames (f_NNNN.jpg)"
}

assemble() {
  local left="$1" right="$2" title="$3" out="$4"
  rename_frames "$left"
  rename_frames "$right"
  python3 ../shared/assemble_sbs.py --left "$left" --right "$right" \
    --title "$title" --out "$out"
}

check() {
  local vid="$1" prefix="$2"
  mkdir -p frames-check
  for spec in "0:0" "30:0.5" "90:1.5" "162:2.7"; do
    local n="${spec%%:*}" t="${spec##*:}"
    ffmpeg -y -loglevel error -i "$vid" -vf "select='eq(n\,$n)'" \
      -vframes 1 "frames-check/${prefix}_t${t}.png"
    echo "frames-check/${prefix}_t${t}.png"
  done
}

assemble frames/m1_vpw2 frames/m1_koc2 \
  "Bannon German suplexes Viper" ../videos/bannon-vs-viper-2k26
assemble frames/m2_vpw2 frames/m2_koc2 \
  "Neville German suplexes Ronye" ../videos/neville-vs-ronye-2k26

check ../videos/bannon-vs-viper-2k26.mp4 m1
check ../videos/neville-vs-ronye-2k26.mp4 m2
echo DONE
