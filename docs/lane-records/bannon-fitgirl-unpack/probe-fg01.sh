#!/bin/bash
# probe-fg01.sh — probe fg-01.bin for candidate CAK names (fast membership + size).
# Runs ON the Oracle VM (copy there, launch via tmux so the SSH call returns).
#
# Why: "t" tests the WHOLE archive (filename filter ignored) and aborts on the
# bf51 error, so the 4 remaining fg-01 files can't be enumerated by "t". "x"
# DOES honor a filename filter and fires the "filename" event (membership +
# exact size) at file START — so: launch "x" per candidate, watch for the
# event (or an error / fast exit for non-members), kill unarc, delete the
# partial file. Each probe takes ~10-60s and writes at most ~1.3 GB.
#
# Usage (on VM): tmux new-session -d -s fg01-probe 'bash /data/2k/extracted/probe-fg01.sh'
# Results: /data/2k/extracted/fg01-probe-results.log (poll it from SSH).
set -u
umask 022

BIN_WIN="Z:\\data\\2k\\downloads\\2k26fg\\WWE 2K26 [FitGirl HV Repack]\\fg-01.bin"
STAGE="/data/2k/extracted/2k26"
RESULTS="/data/2k/extracted/fg01-probe-results.log"
export WINEDEBUG=-all
export WINEPREFIX=/home/ubuntu/.wine
cd /home/ubuntu/.wine/drive_c || exit 1

: > "$RESULTS"
echo "probe-fg01.sh started $(date -u +%FT%TZ)" >> "$RESULTS"

# Wait for any running unarc job (e.g. the fg-01 "t" run) to finish — one at a time.
for _ in $(seq 1 180); do
  pgrep -f "[u]narc_cmd.exe" >/dev/null || break
  sleep 10
done
if pgrep -f "[u]narc_cmd.exe" >/dev/null; then
  echo "FATAL: an unarc job is still running after 30 min — aborting probes" >> "$RESULTS"
  exit 1
fi
echo "no unarc running — starting probes $(date -u +%H:%M:%S)" >> "$RESULTS"

for CAK in bakedfile52.cak bakedfile56.cak bakedfile57.cak bakedfile60.cak bakedfile61.cak bakedfile80.cak bakedfile90.cak; do
  LOG="/data/2k/extracted/probe-${CAK%.cak}.log"
  echo "=== PROBE $CAK $(date -u +%H:%M:%S) ===" >> "$RESULTS"
  timeout 180 wine unarc_cmd.exe x "$BIN_WIN" -o+ "-dpZ:\\data\\2k\\extracted\\2k26" "$CAK" > "$LOG" 2>&1 &
  WPID=$!
  FOUND=""
  for _ in $(seq 1 30); do
    sleep 2
    if grep -q '"filename"' "$LOG" 2>/dev/null; then
      grep '"filename"' "$LOG" >> "$RESULTS"
      echo "FOUND $CAK" >> "$RESULTS"
      FOUND=1
      break
    fi
    if grep -q '"error"' "$LOG" 2>/dev/null; then
      grep '"error"' "$LOG" >> "$RESULTS"
      echo "ERROR-probing $CAK" >> "$RESULTS"
      FOUND=1
      break
    fi
    kill -0 $WPID 2>/dev/null || break
  done
  # Kill the extract (we only needed the filename event) + remove the partial.
  pkill -f "[u]narc_cmd.exe x" 2>/dev/null
  sleep 2
  kill "$WPID" 2>/dev/null
  wait "$WPID" 2>/dev/null
  rm -f "$STAGE/$CAK"
  if [ -z "$FOUND" ]; then
    echo "NOT-FOUND (or exited without filename event) $CAK — log tail:" >> "$RESULTS"
    tail -3 "$LOG" >> "$RESULTS"
  fi
  echo "" >> "$RESULTS"
done
echo "ALL PROBES DONE $(date -u +%FT%TZ)" >> "$RESULTS"
