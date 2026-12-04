#!/bin/bash
# decode-watchdog.sh — relaunch decode-bf03-jsfb.py until DONE (lane k5).
# The first decode run was SIGKILLed ~40s in (00:24 UTC, cause unknown —
# OOM-killer under load 57–106, a lane's broad pkill, or the load shedder
# lane (k) hypothesized; NOT the :52 SIGTERM pattern). The decoder is
# resumable via manifest.json (flushed every 50 files), so a relaunch
# loop loses at most 50 files of work per kill.
# Run detached: setsid nohup bash decode-watchdog.sh > k5-decode-watchdog.log 2>&1 &
cd /data/2k/extracted || exit 1
for i in $(seq 1 12); do
  echo "[$(date -u +%H:%M:%S)] decode attempt $i"
  python3 decode-bf03-jsfb.py >> k5-bf03-decode.log 2>&1
  echo "[$(date -u +%H:%M:%S)] decode exit: $?"
  if grep -q "^DONE:" k5-bf03-decode.log; then
    echo "[$(date -u +%H:%M:%S)] decode DONE (attempt $i)"
    exit 0
  fi
  echo "[$(date -u +%H:%M:%S)] decode exited without DONE — retry in 60s"
  sleep 60
done
echo "[$(date -u +%H:%M:%S)] decode FAILED after 12 attempts"
exit 1
