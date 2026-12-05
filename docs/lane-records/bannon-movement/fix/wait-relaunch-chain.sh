#!/bin/bash
# wait-relaunch-chain.sh — quiet-window lane 2026-11-21 ~13:15 UTC.
# Waits for a sustained window (3 consecutive 60s samples: load1 < 20 AND
# MemAvailable >= 3000 MB), then relaunches ./bisect-chain.sh (balance-off +
# rootff-off remain; footpin-off skipped via its report). Stricter RAM gate
# than the watcher (3000 vs 1500) because balance-off OOM-crashed at ~1.9 GB.
# Deadline 3h. Logs to wait-chain.log. Does NOT survive reboots.
cd ~/workspace/bannon-movement/fix/ || exit 1
LOG=$PWD/wait-chain.log
START=$(date +%s)
DEADLINE=$((START + 10800))
echo "$(date -u +%FT%TZ) wait-relaunch started (pid $$), deadline $(date -u -d @$DEADLINE +%FT%TZ)" >> "$LOG"
good=0
while true; do
  now=$(date +%s)
  if [ "$now" -ge "$DEADLINE" ]; then echo "$(date -u +%FT%TZ) deadline reached, no window — exiting" >> "$LOG"; exit 0; fi
  load=$(awk '{print $1}' /proc/loadavg)
  memavail=$(awk '/MemAvailable/{print $2}' /proc/meminfo)
  echo "$(date -u +%FT%TZ) load1=$load memavail_kb=$memavail good=$good" >> "$LOG"
  ok=$(awk -v l="$load" -v m="$memavail" 'BEGIN{print (l < 20 && m >= 3000000) ? 1 : 0}')
  if [ "$ok" = "1" ]; then
    good=$((good + 1))
  else
    good=0
  fi
  if [ "$good" -ge 3 ]; then
    # Guard matches the script filename only — a bare 'bisect-chain' pattern
    # false-positives on any process whose cmdline mentions the chain log
    # or the pattern itself (a monitoring exec killed the 16:33Z window).
    if pgrep -f 'bisect-chain.sh' > /dev/null; then
      echo "$(date -u +%FT%TZ) chain already running — exiting" >> "$LOG"; exit 0
    fi
    echo "$(date -u +%FT%TZ) WINDOW: 3 consecutive good samples (load $load, memavail ${memavail}kB) — RELAUNCHING chain" >> "$LOG"
    nohup setsid ./bisect-chain.sh >> repro/bisect-chain.log 2>&1 < /dev/null &
    echo "$(date -u +%FT%TZ) chain relaunched, pid $!" >> "$LOG"
    exit 0
  fi
  sleep 60
done
