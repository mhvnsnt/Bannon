#!/bin/bash
# queue-batch2.sh — wait for the unarc slot, then run stream-pck.sh batch2.
# The texmodels lane is chaining fg-01 extractions; instead of racing it,
# poll the slot every 5 min (max ~3 h) and run when free. One unarc at a time.
set -u
for i in $(seq 1 36); do
  if ! pgrep -f "unarc_cmd.ex[e]" >/dev/null 2>&1; then
    echo "[$(date -u +%H:%M:%S)] slot free after ${i} checks — launching batch2"
    exec bash /data/2k/extracted/stream-pck.sh batch2
  fi
  echo "[$(date -u +%H:%M:%S)] slot busy (check ${i}/36) — waiting 300s"
  sleep 300
done
echo "[$(date -u +%H:%M:%S)] FATAL: slot never freed in 3h — batch2 still queued"
exit 1
