#!/bin/bash
# (d8) v6 CONTINUATION driver — RUNS ON THE VM, detached.
# Only runs if run_v6.sh exits before completing the v6 pick (e.g. its
# 10 GB disk gate trips before batchH — VM was at 9.4 GB free at launch).
# Does batches H+I (6 GB gate — H 482 MB + I 258 MB + ~1.2 GB analysis
# .wem from ~8.9 GB leaves ~6.9 GB free), then analyze all 9 G+H+I packs
# + pick v6 into ~/audio2/out6/ + clean .wem.
# Launched by watch_v6.sh ONLY when out6/clips-manifest-v6.json is absent
# after run_v6.sh exits. Log: ~/audio2/run-v6b.log. Do NOT run by hand
# while run_v6.sh is alive.
set -u
exec >> /home/ubuntu/audio2/run-v6b.log 2>&1
echo "=== run_v6b start $(date -u) ==="
cd /home/ubuntu/audio2 || exit 1

wait_unarc() {
  for i in $(seq 1 24); do
    if ! pgrep -f "unarc_cmd.ex[e]" >/dev/null; then echo "unarc slot free $(date -u +%H:%M)"; return 0; fi
    echo "unarc busy, wait 5m ($i/24) $(date -u +%H:%M)"
    sleep 300
  done
  echo "FATAL: unarc slot never freed in 2h"
  return 1
}

disk_ok() {
  local free; free=$(df --output=avail -B1 / | tail -1)
  echo "free disk: $free B (need >= 6000000000)"
  [ "$free" -ge 6000000000 ]
}

for B in batchH batchI; do
  # skip if already staged (idempotent re-run safety)
  case "$B" in
    batchH) [ -f /data/2k/extracted/2k26/sound/game_mode_1.pck ] && [ -f /data/2k/extracted/2k26/sound/game_mode_3.pck ] && [ -f /data/2k/extracted/2k26/sound/game_mode_4.pck ] && { echo "$B already staged, skipping"; continue; } ;;
    batchI) [ -f /data/2k/extracted/2k26/sound/game_mode_5.pck ] && [ -f /data/2k/extracted/2k26/sound/game_mode_6.pck ] && [ -f /data/2k/extracted/2k26/sound/game_mode_7.pck ] && [ -f /data/2k/extracted/2k26/sound/game_mode_8.pck ] && { echo "$B already staged, skipping"; continue; } ;;
  esac
  wait_unarc || exit 1
  disk_ok || { echo "FATAL: disk < 6G before $B — stopping (re-run later)"; exit 1; }
  echo "=== $B extract $(date -u) ==="
  bash /data/2k/extracted/stream-pck2.sh "$B"
  echo "=== $B extract done exit=$? $(date -u) ==="
done

echo "=== analyze G+H+I $(date -u) ==="
python3 pipeline3.py analyze music_7.pck music_8.pck game_mode_1.pck game_mode_3.pck game_mode_4.pck game_mode_5.pck game_mode_6.pck game_mode_7.pck game_mode_8.pck --work /home/ubuntu/audio2/work3
echo "=== analyze done exit=$? $(date -u) ==="

echo "=== pick v6 $(date -u) ==="
python3 pipeline3.py pick --work /home/ubuntu/audio2/work3 --out /home/ubuntu/audio2/out6 \
  --only-packs music_7,music_8,game_mode_1,game_mode_3,game_mode_4,game_mode_5,game_mode_6,game_mode_7,game_mode_8 \
  --counters '{"theme_2k26":31,"bell":2,"hit_heavy":4,"pop":5,"comm":37,"vo":7,"chant_bed":4,"chant_pop":3}' \
  --manifest clips-manifest-v6.json
echo "=== pick done exit=$? $(date -u) ==="
ls -la /home/ubuntu/audio2/out6/

echo "=== clean .wem $(date -u) ==="
python3 pipeline3.py clean --work /home/ubuntu/audio2/work3
echo "=== run_v6b DONE $(date -u) ==="
