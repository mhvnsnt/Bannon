#!/bin/bash
# wait-repro-v1011.sh — v1.0.11 verification lane 2026-11-22 ~01:30 UTC.
# Waits for a sustained window (2 consecutive 30s samples: load1 < 45 AND
# MemAvailable >= 2200 MB), then launches repro-nan.cjs (stage-only) into
# repro/v1.0.11/. The VM does NOT reproduce the knockdown reliably (fast
# boots, phantom/order-fight is timing-nondeterministic there); the slow
# local machine reproduces RAGGED consistently for v1.0.8/v1.0.9, so a
# local CLEAN is the decisive v1.0.11 proof. Same RAM-gate rationale as
# wait-probe2.sh (OOM at ~1.9GB; 2.2GB floor). LOAD GATE RELAXED 02:45Z
# from <30 to <45: high load only slows the boot (EV_TIMEOUTs, the
# 00:05 run still reached MENU at 620s under load) — OOM is the real
# killer, and that's what the RAM gate covers. SAMPLE INTERVAL 30s
# (02:58Z): memavail peaks last 2-4 min but 60s sampling kept missing
# them (02:55 sample was 2.17GB, 30MB short of the gate). Deadline 3h.
# Logs to wait-repro-v1011.log. Does NOT survive reboots — relaunch if dead.
cd ~/workspace/bannon-movement/fix/ || exit 1
LOG=$PWD/wait-repro-v1011.log
OUTDIR=$PWD/repro/v1.0.11
START=$(date +%s)
DEADLINE=$((START + 10800))
echo "$(date -u +%FT%TZ) wait-repro-v1011 started (pid $$), deadline $(date -u -d @$DEADLINE +%FT%TZ)" >> "$LOG"
good=0
while true; do
  now=$(date +%s)
  if [ "$now" -ge "$DEADLINE" ]; then echo "$(date -u +%FT%TZ) deadline reached, no window — exiting" >> "$LOG"; exit 0; fi
  load=$(awk '{print $1}' /proc/loadavg)
  memavail=$(awk '/MemAvailable/{print $2}' /proc/meminfo)
  echo "$(date -u +%FT%TZ) load1=$load memavail_kb=$memavail good=$good" >> "$LOG"
  ok=$(awk -v l="$load" -v m="$memavail" 'BEGIN{print (l < 45 && m >= 2200000) ? 1 : 0}')
  if [ "$ok" = "1" ]; then
    good=$((good + 1))
  else
    good=0
  fi
  if [ "$good" -ge 2 ]; then
    if pgrep -f 'repro-nan.cjs' > /dev/null; then
      echo "$(date -u +%FT%TZ) repro-nan already running — exiting" >> "$LOG"; exit 0
    fi
    echo "$(date -u +%FT%TZ) WINDOW: 2 consecutive good samples (load $load, memavail ${memavail}kB) — LAUNCHING repro-nan v1.0.11" >> "$LOG"
    mkdir -p "$OUTDIR"
    nohup setsid env NODE_PATH=/home/hatch/workspace/.pw-tmp/node_modules BANNON_CHROMIUM=/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome REPRO_STAGE_ONLY=1 REPRO_OUT=$OUTDIR node repro-nan.cjs > "$OUTDIR/log.txt" 2>&1 < /dev/null &
    echo "$(date -u +%FT%TZ) repro-nan launched, pid $!" >> "$LOG"
    exit 0
  fi
  sleep 30
done
