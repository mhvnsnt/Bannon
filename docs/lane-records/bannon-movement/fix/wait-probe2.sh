#!/bin/bash
# wait-probe2.sh — v1.0.9 diagnosis lane 2026-11-21 ~22:26 UTC.
# Waits for a sustained window (2 consecutive 60s samples: load1 < 30 AND
# MemAvailable >= 2200 MB), then launches probe2-knockdown.cjs (stage-only)
# into repro/probe2-v109/. Rules relaxed at 22:52Z: the 3x load<20 rule
# never fired (load and memavail are anti-correlated post-reboot — when
# load dips, mem is low and vice versa). Load spikes don't kill runs —
# attempt 4, balance-off (1319s) and rootff-off all completed under heavy
# load; the killer is RAM (OOM at ~1.9GB). So the gate is really the RAM
# floor (2.2GB, above the 1.9GB crash point, near the proven 2.27-2.57GB
# successes) + 2 consecutive samples to rule out a 1-min blip. A crash
# reports UNKNOWN, never a false verdict — safe to retry. Deadline 3h.
# Logs to wait-probe2.log. Does NOT survive reboots — relaunch if dead.
# Guard matches the probe script filename only (bracket trick in monitors).
cd ~/workspace/bannon-movement/fix/ || exit 1
LOG=$PWD/wait-probe2.log
OUTDIR=$PWD/repro/probe2-v109
START=$(date +%s)
DEADLINE=$((START + 10800))
echo "$(date -u +%FT%TZ) wait-probe2 started (pid $$), deadline $(date -u -d @$DEADLINE +%FT%TZ)" >> "$LOG"
good=0
while true; do
  now=$(date +%s)
  if [ "$now" -ge "$DEADLINE" ]; then echo "$(date -u +%FT%TZ) deadline reached, no window — exiting" >> "$LOG"; exit 0; fi
  load=$(awk '{print $1}' /proc/loadavg)
  memavail=$(awk '/MemAvailable/{print $2}' /proc/meminfo)
  echo "$(date -u +%FT%TZ) load1=$load memavail_kb=$memavail good=$good" >> "$LOG"
  ok=$(awk -v l="$load" -v m="$memavail" 'BEGIN{print (l < 30 && m >= 2200000) ? 1 : 0}')
  if [ "$ok" = "1" ]; then
    good=$((good + 1))
  else
    good=0
  fi
  if [ "$good" -ge 2 ]; then
    if pgrep -f 'probe2-knockdown.cjs' > /dev/null; then
      echo "$(date -u +%FT%TZ) probe2 already running — exiting" >> "$LOG"; exit 0
    fi
    echo "$(date -u +%FT%TZ) WINDOW: 2 consecutive good samples (load $load, memavail ${memavail}kB) — LAUNCHING probe2" >> "$LOG"
    mkdir -p "$OUTDIR"
    nohup setsid env NODE_PATH=/home/hatch/workspace/.pw-tmp/node_modules BANNON_CHROMIUM=/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome REPRO_STAGE_ONLY=1 REPRO_OUT=$OUTDIR node probe2-knockdown.cjs > "$OUTDIR/log.txt" 2>&1 < /dev/null &
    echo "$(date -u +%FT%TZ) probe2 launched, pid $!" >> "$LOG"
    exit 0
  fi
  sleep 60
done
