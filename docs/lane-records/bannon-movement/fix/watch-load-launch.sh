#!/bin/bash
# watch-load-launch.sh — v1.0.8 verify lane 2 (2026-11-21 ~04:25 UTC).
# Samples 1-min load every 60s. Launches the stage-only v1.0.8 verifier when
# load1 is <20 SUSTAINED for 3+ min (two checks 3-6 min apart AND every sample
# between them <20 — stricter than two point checks, which ignore the middle).
# The 5-min pair rule proved unachievable at 1-min granularity: dips last
# ~3-4 min (e.g. 04:28:59-04:32:00), then spike. A 3-min sustained dip is
# meaningfully longer than the <2-min blips that killed the <10 rule, and the
# repro reports a crashed/starved run as UNKNOWN, never a false verdict — so
# the failure mode of launching is safe. MemAvailable >= 1500 MB at launch
# (OOM guard — raised from 1000 after the 05:19 run's renderer crashed with
# 1024 MB available at launch and lanes still eating RAM).
# with no window. Does NOT survive VM reboots — restart if dead.
cd ~/workspace/bannon-movement/fix/ || exit 1
LOG=$PWD/watch-launch.log
OUTDIR=$PWD/repro/v1.0.8
START=$(date +%s)
DEADLINE=$((START + 10800))  # 3h from start
declare -a hist_load hist_time
echo "$(date -u +%FT%TZ) watcher started (pid $$), deadline $(date -u -d @$DEADLINE +%FT%TZ)" >> "$LOG"
while true; do
  now=$(date +%s)
  if [ "$now" -ge "$DEADLINE" ]; then echo "$(date -u +%FT%TZ) deadline reached, no window — exiting" >> "$LOG"; exit 0; fi
  load=$(awk '{print $1}' /proc/loadavg)
  memavail=$(awk '/MemAvailable/{print $2}' /proc/meminfo)
  echo "$(date -u +%FT%TZ) load1=$load memavail_kb=$memavail" >> "$LOG"
  hist_load+=("$load"); hist_time+=("$now")
  while [ ${#hist_time[@]} -gt 0 ] && [ $(( now - hist_time[0] )) -gt 360 ]; do
    hist_load=("${hist_load[@]:1}"); hist_time=("${hist_time[@]:1}")
  done
  cur_ok=$(awk -v l="$load" 'BEGIN{print (l < 20) ? 1 : 0}')
  if [ "$cur_ok" = "1" ]; then
    for i in "${!hist_time[@]}"; do
      age=$(( now - hist_time[i] ))
      if [ "$age" -ge 180 ] && [ "$age" -le 360 ]; then
        old_ok=$(awk -v l="${hist_load[i]}" 'BEGIN{print (l < 20) ? 1 : 0}')
        if [ "$old_ok" = "1" ]; then
          # sustained: EVERY sample from i to now must be <20
          sustained=1
          for j in $(seq $i $(( ${#hist_time[@]} - 1 ))); do
            sok=$(awk -v l="${hist_load[j]}" 'BEGIN{print (l < 20) ? 1 : 0}')
            [ "$sok" = "0" ] && { sustained=0; break; }
          done
          [ "$sustained" = "0" ] && continue
          if [ "$memavail" -ge 1500000 ]; then
            echo "$(date -u +%FT%TZ) WINDOW: load ${hist_load[i]} @ ${age}s ago + $load now, sustained sub-20, memavail ${memavail}kB — LAUNCHING verifier" >> "$LOG"
            mv -f "$OUTDIR/log.txt" "$OUTDIR/log-prev-$(date -u +%H%M).txt" 2>/dev/null
            nohup setsid env NODE_PATH=/home/hatch/workspace/.pw-tmp/node_modules BANNON_CHROMIUM=/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome REPRO_STAGE_ONLY=1 REPRO_OUT=$OUTDIR node repro-nan.cjs > "$OUTDIR/log.txt" 2>&1 < /dev/null &
            echo "$(date -u +%FT%TZ) verifier launched, pid $!" >> "$LOG"
            exit 0
          else
            echo "$(date -u +%FT%TZ) load pair OK but memavail ${memavail}kB < 1500000 — waiting" >> "$LOG"
          fi
          break
        fi
      fi
    done
  fi
  sleep 60
done
