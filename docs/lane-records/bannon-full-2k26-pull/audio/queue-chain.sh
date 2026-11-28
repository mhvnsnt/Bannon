#!/bin/bash
# queue-chain.sh — wait for the unarc slot, run stream-pck.sh batch2, then
# batch3 (music probe), each gated on the slot. Polls every 5 min, max ~3 h
# per batch. One unarc at a time; never collides with other lanes.
set -u
run_when_free() {
  local BATCH="$1" i
  for i in $(seq 1 36); do
    if ! pgrep -f "unarc_cmd.ex[e]" >/dev/null 2>&1; then
      echo "[$(date -u +%H:%M:%S)] slot free — launching ${BATCH} (check ${i})"
      bash /data/2k/extracted/stream-pck.sh "$BATCH"
      echo "[$(date -u +%H:%M:%S)] ${BATCH} script exit: $?"
      return 0
    fi
    echo "[$(date -u +%H:%M:%S)] slot busy waiting for ${BATCH} (check ${i}/36)"
    sleep 300
  done
  echo "[$(date -u +%H:%M:%S)] FATAL: slot never freed for ${BATCH}"
  return 1
}
run_when_free batch2
run_when_free batch3
echo "[$(date -u +%H:%M:%S)] queue-chain DONE"
