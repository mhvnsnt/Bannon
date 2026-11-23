#!/bin/bash
# wait-job-b.sh — quiet-window REPLACEMENT lane 2026-11-21 ~14:50 UTC.
# The first lane's job-b driver was killed by the 14:42 UTC daemon restart
# mid-probe_raw (probe_killswitch had PASSED, rc=0, 14:27Z). This waiter
# resumes it without duplicating work: it waits for the bisect chain to
# finish first (rootff report exists OR "CHAIN DONE" in the chain log),
# then waits for a window (3 consecutive 60s samples: load1 < 20 AND
# MemAvailable >= 1500 MB), then runs run-job-b.sh — which is resumable
# (skips steps whose log already shows EXIT:0). Deadline 3h.
# Logs to job-b-logs/wait.log. Does NOT survive reboots/daemon restarts.
cd /home/hatch/workspace/bannon-real-crowd-arena || exit 1
LOG=$PWD/job-b-logs/wait.log
CHAIN_LOG=/home/hatch/workspace/bannon-movement/fix/repro/bisect-chain.log
ROOTFF=/home/hatch/workspace/bannon-movement/fix/repro/bisect-rootff-off/repro_report.json
START=$(date +%s)
DEADLINE=$((START + 10800))
echo "$(date -u +%FT%TZ) wait-job-b started (pid $$), deadline $(date -u -d @$DEADLINE +%FT%TZ)" >> "$LOG"
good=0
while true; do
  now=$(date +%s)
  if [ "$now" -ge "$DEADLINE" ]; then echo "$(date -u +%FT%TZ) deadline reached — exiting" >> "$LOG"; exit 0; fi
  # Chain-done gate: the rootff report, OR a CHAIN DONE line that comes
  # AFTER the latest chain-run start. (A bare "CHAIN DONE" grep matches
  # the STALE 13:36:57 line from the failed playwright-missing run — the
  # 13:45 relaunch has no CHAIN DONE yet. Fixed 15:02Z after the first
  # version of this waiter nearly fired on the stale line.)
  chain_done=0
  [ -f "$ROOTFF" ] && chain_done=1
  if [ "$chain_done" = "0" ]; then
    done_line=$(grep -n "CHAIN DONE" "$CHAIN_LOG" 2>/dev/null | tail -1 | cut -d: -f1)
    start_line=$(grep -n "=== bisect-balance-off" "$CHAIN_LOG" 2>/dev/null | tail -1 | cut -d: -f1)
    if [ -n "$done_line" ] && [ -n "$start_line" ] && [ "$done_line" -gt "$start_line" ]; then chain_done=1; fi
  fi
  if [ "$chain_done" = "0" ]; then
    echo "$(date -u +%FT%TZ) bisect chain not done yet — waiting" >> "$LOG"
    sleep 60
    continue
  fi
  load=$(awk '{print $1}' /proc/loadavg)
  memavail=$(awk '/MemAvailable/{print $2}' /proc/meminfo)
  echo "$(date -u +%FT%TZ) load1=$load memavail_kb=$memavail good=$good" >> "$LOG"
  ok=$(awk -v l="$load" -v m="$memavail" 'BEGIN{print (l < 20 && m >= 1500000) ? 1 : 0}')
  if [ "$ok" = "1" ]; then good=$((good + 1)); else good=0; fi
  if [ "$good" -ge 3 ]; then
    # Guard matches the driver's EXACT cmdline (anchored ^...$): the
    # unanchored 'run-job-b.sh' pattern false-positived on 19:35:41Z —
    # a monitoring exec's own cmdline contained the filename as a
    # literal, so the waiter exited "already running" with NO driver
    # up. Anchoring means only `/bin/bash ./run-job-b.sh` matches.
    if pgrep -f '^/bin/bash \./run-job-b\.sh$' > /dev/null; then
      echo "$(date -u +%FT%TZ) job-b already running — exiting" >> "$LOG"; exit 0
    fi
    echo "$(date -u +%FT%TZ) WINDOW: chain done + 3 good samples (load $load, memavail ${memavail}kB) — LAUNCHING run-job-b.sh" >> "$LOG"
    nohup setsid ./run-job-b.sh > job-b-logs/driver.out 2>&1 < /dev/null &
    echo "$(date -u +%FT%TZ) job-b launched, pid $!" >> "$LOG"
    exit 0
  fi
  sleep 60
done
