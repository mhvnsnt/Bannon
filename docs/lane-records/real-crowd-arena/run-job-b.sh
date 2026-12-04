#!/bin/bash
# run-job-b.sh — PR #209 probe re-runs + owed captures, sequential.
# Quiet-window lane 2026-11-21. Run detached (nohup setsid) in a quiet
# window: needs ~15-25 uninterrupted min, Chrome + ~1.5 GB RAM.
# Steps: probe_killswitch, probe_raw, capture RAW_2K, capture NXT_2K,
# capture baseline. Logs to job-b-logs/; PNGs to stage/evidence/.
# Ports: probes 8943, capture 8942 (sequential, no clash).
cd /home/hatch/workspace/bannon-real-crowd-arena/stage || exit 1
export PW=/home/hatch/workspace/.pw-tmp/node_modules/playwright
LOGDIR=/home/hatch/workspace/bannon-real-crowd-arena/job-b-logs
mkdir -p "$LOGDIR" evidence
run_step() {
  local name="$1"; shift
  if grep -q "^EXIT:0" "$LOGDIR/$name.log" 2>/dev/null; then
    echo "=== $name SKIP — already EXIT:0 ==="
    return 0
  fi
  echo "=== $name $(date -u +%FT%TZ) ===" >> "$LOGDIR/$name.log"
  "$@" >> "$LOGDIR/$name.log" 2>&1
  local rc=$?
  echo "EXIT:$rc $(date -u +%FT%TZ)" >> "$LOGDIR/$name.log"
  echo "=== $name done rc=$rc ==="
}
run_step probe_killswitch node tools/harness/probe_killswitch.cjs
run_step probe_raw node tools/harness/probe_raw.cjs
run_step capture_raw node tools/harness/capture_2k_arenas.cjs evidence RAW_2K
run_step capture_nxt node tools/harness/capture_2k_arenas.cjs evidence NXT_2K
run_step capture_baseline node tools/harness/capture_2k_arenas.cjs evidence baseline
echo "JOB B DONE $(date -u +%FT%TZ)"
