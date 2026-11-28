#!/bin/bash
# (d8) v7 wave driver — RUNS ON THE VM, detached (setsid+nohup).
# Batches J+K as TWO SUB-WAVES with pick+clean between them, because VM
# disk is 4 GB free (99%): J stage (516 MB) + J .wem (~500 MB) peaks at
# ~1.0 GB extra, then clean frees the .wem before K. A single J+K run
# would peak at ~1.5 GB and risk hitting 0 if another lane eats disk.
#   J: lines_ps_1 (516 MB) -> analyze -> pick comm 37+ -> out7
#      (clips-manifest-v7j.json) -> clean .wem
#   K: lines_tses (232 MB) -> analyze -> pick comm (37+N_J)+ -> out7
#      (clips-manifest-v7k.json) -> clean .wem
# The two manifests are merged LOCALLY into clips-manifest-v7.json at
# land time. Disk gates 3 GB (stream-pck2.sh NEED was lowered 5->3 GB
# for this run — J/K are small packs; the 5 GB gate is for big CAKs).
# If the K gate trips, J's clips + manifest are already safe in out7 —
# a successor lane resumes K only. Log: ~/audio2/run-v7.log.
# Do NOT run twice — check run-v7.log first.
set -u
exec >> /home/ubuntu/audio2/run-v7.log 2>&1
echo "=== run_v7 start $(date -u) ==="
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
  echo "free disk: $free B (need >= 3000000000)"
  [ "$free" -ge 3000000000 ]
}

# ---------------- sub-wave J: lines_ps_1 ----------------
if [ ! -f /home/ubuntu/audio2/out7/clips-manifest-v7j.json ]; then
  if [ ! -f /data/2k/extracted/2k26/sound/lines_ps_1.pck ]; then
    wait_unarc || exit 1
    disk_ok || { echo "FATAL: disk < 3G before batchJ — stopping (re-run later)"; exit 1; }
    echo "=== batchJ extract $(date -u) ==="
    bash /data/2k/extracted/stream-pck2.sh batchJ
    echo "=== batchJ extract done exit=$? $(date -u) ==="
  else
    echo "batchJ already staged, skipping extract"
  fi
  echo "=== analyze lines_ps_1 $(date -u) ==="
  python3 pipeline3.py analyze lines_ps_1.pck --work /home/ubuntu/audio2/work3
  echo "=== analyze J done exit=$? $(date -u) ==="
  echo "=== pick v7j $(date -u) ==="
  python3 pipeline3.py pick --work /home/ubuntu/audio2/work3 --out /home/ubuntu/audio2/out7 \
    --only-packs lines_ps_1 \
    --counters '{"theme_2k26":41,"bell":9,"hit_heavy":4,"pop":6,"comm":37,"vo":7,"chant_bed":4,"chant_pop":3}' \
    --manifest clips-manifest-v7j.json
  echo "=== pick v7j done exit=$? $(date -u) ==="
  echo "=== clean J .wem $(date -u) ==="
  python3 pipeline3.py clean --work /home/ubuntu/audio2/work3
else
  echo "v7j manifest already exists — skipping sub-wave J"
fi

# ---------------- sub-wave K: lines_tses ----------------
if [ ! -f /home/ubuntu/audio2/out7/clips-manifest-v7k.json ]; then
  NJ=$(python3 -c "import json;print(len(json.load(open('/home/ubuntu/audio2/out7/clips-manifest-v7j.json'))))")
  COMM_K=$((37 + NJ))
  echo "J yielded $NJ clips; K comm starts at $COMM_K"
  if [ ! -f /data/2k/extracted/2k26/sound/lines_tses.pck ]; then
    wait_unarc || exit 1
    disk_ok || { echo "FATAL: disk < 3G before batchK — stopping (J is safe in out7; re-run later for K)"; exit 1; }
    echo "=== batchK extract $(date -u) ==="
    bash /data/2k/extracted/stream-pck2.sh batchK
    echo "=== batchK extract done exit=$? $(date -u) ==="
  else
    echo "batchK already staged, skipping extract"
  fi
  echo "=== analyze lines_tses $(date -u) ==="
  python3 pipeline3.py analyze lines_tses.pck --work /home/ubuntu/audio2/work3
  echo "=== analyze K done exit=$? $(date -u) ==="
  echo "=== pick v7k (comm from $COMM_K) $(date -u) ==="
  python3 pipeline3.py pick --work /home/ubuntu/audio2/work3 --out /home/ubuntu/audio2/out7 \
    --only-packs lines_tses \
    --counters "{\"theme_2k26\":41,\"bell\":9,\"hit_heavy\":4,\"pop\":6,\"comm\":$COMM_K,\"vo\":7,\"chant_bed\":4,\"chant_pop\":3}" \
    --manifest clips-manifest-v7k.json
  echo "=== pick v7k done exit=$? $(date -u) ==="
  echo "=== clean K .wem $(date -u) ==="
  python3 pipeline3.py clean --work /home/ubuntu/audio2/work3
else
  echo "v7k manifest already exists — skipping sub-wave K"
fi

ls -la /home/ubuntu/audio2/out7/
echo "=== run_v7 DONE $(date -u) ==="
