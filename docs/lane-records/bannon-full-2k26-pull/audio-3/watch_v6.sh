#!/bin/bash
# (d8) v6 watcher — RUNS ON THE VM, detached.
# Waits for run_v6.sh to exit; if the v6 pick did not complete
# (out6/clips-manifest-v6.json absent), runs run_v6b.sh (H+I + analyze +
# pick, 6 GB gate). Exits quietly if v6 already completed.
# Log: ~/audio2/watch-v6.log
exec >> /home/ubuntu/audio2/watch-v6.log 2>&1
echo "=== watch_v6 start $(date -u) ==="
while pgrep -f "run_v6[.]sh" >/dev/null; do sleep 60; done
sleep 5
if [ -f /home/ubuntu/audio2/out6/clips-manifest-v6.json ]; then
  echo "v6 pick complete (out6/clips-manifest-v6.json present) — nothing to do $(date -u)"
  exit 0
fi
echo "run_v6.sh exited WITHOUT v6 pick — launching run_v6b.sh $(date -u)"
exec /home/ubuntu/audio2/run_v6b.sh
