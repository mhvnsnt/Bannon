#!/bin/bash
# copy_out_watch.sh — copy finished renders from /tmp/sbs_out to renders/
# promptly, so a /tmp wipe (twice on 2026-11-20) can't lose hours of work.
# Only copies files with mtime >60s old (ffmpeg writes finish in seconds).
# Safe to run concurrently with the batch; idempotent (skips identical sizes).
cd ~/workspace/koc2-vpw2-moveside/anim-side-by-side
mkdir -p renders/proof renders/vpw2
while true; do
  for src in /tmp/sbs_out/proof/*.mp4 /tmp/sbs_out/proof/*.gif /tmp/sbs_out/vpw2/*.mp4 /tmp/sbs_out/vpw2/*.gif; do
    [ -f "$src" ] || continue
    age=$(( $(date +%s) - $(stat -c %Y "$src") ))
    [ "$age" -lt 60 ] && continue
    sub=$(basename "$(dirname "$src")")
    dst="renders/$sub/$(basename "$src")"
    if [ -f "$dst" ] && [ "$(stat -c %s "$dst")" = "$(stat -c %s "$src")" ]; then
      continue
    fi
    if cp "$src" "$dst" 2>/dev/null; then
      echo "$(date +%H:%M:%S) copied $src -> $dst ($(stat -c %s "$dst") B)"
    fi
  done
  sleep 120
done
