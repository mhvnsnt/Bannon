#!/bin/bash
# Sample 1-min load every 5 min; write QUIET marker when two consecutive samples < 10.
LOG=~/workspace/bannon-movement/fix/load-watch.log
MARKER=~/workspace/bannon-movement/fix/QUIET
rm -f "$MARKER"
prev_ok=0
while true; do
  load=$(awk '{print $1}' /proc/loadavg)
  echo "$(date -u +%FT%TZ) load1=$load" >> "$LOG"
  ok=$(awk -v l="$load" 'BEGIN{print (l < 10) ? 1 : 0}')
  if [ "$ok" = "1" ]; then
    if [ "$prev_ok" = "1" ]; then echo "$(date -u +%FT%TZ) QUIET (two consecutive <10)" >> "$LOG"; touch "$MARKER"; exit 0; fi
    prev_ok=1
  else
    prev_ok=0
  fi
  sleep 300
done
