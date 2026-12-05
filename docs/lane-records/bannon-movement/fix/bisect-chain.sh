#!/bin/bash
# bisect-chain.sh — run the three single-off stage-only bisections sequentially.
# Each writes its own repro/<dir>/{repro_report.json,log.txt}. Completed runs
# survive a restart kill of the chain (check repro_report.json per dir).
# Playwright: use the 1.65.1 copy (matches chromium-1255 in the cache).
# .pw-tmp's 1.55.0 wants chromium-1187 (missing) — DO NOT use it.
cd /home/hatch/workspace/bannon-movement/fix
# NODE_PATH 2026-11-21 ~13:40 UTC: bannon-2k-wireup/harness/node_modules was
# DELETED by a disk-clear lane between 12:10 and 13:36 UTC (the 13:36 chain
# relaunch failed instantly: Cannot find module 'playwright'). .pw-tmp's
# Playwright 1.55.0 + explicit BANNON_CHROMIUM=chromium-1255 is the proven
# combo (the PR #209 probes run on it). Do NOT use the 1.55 default browser
# (chromium-1187, missing) — BANNON_CHROMIUM must stay set.
export NODE_PATH=/home/hatch/workspace/.pw-tmp/node_modules
export BANNON_CHROMIUM=/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome
export REPRO_STAGE_ONLY=1
run_one() {
  local name="$1" cfg="$2"
  local out="/home/hatch/workspace/bannon-movement/fix/repro/$name"
  mkdir -p "$out"
  if [ -f "$out/repro_report.json" ]; then
    echo "SKIP $name — repro_report.json already exists"
    return 0
  fi
  echo "=== $name cfg=$cfg $(date +%H:%M:%S) ==="
  REPRO_CFG="$cfg" REPRO_OUT="$out" node repro-nan.cjs > "$out/log.txt" 2>&1
  echo "EXIT:$? $(date +%H:%M:%S)" >> "$out/log.txt"
  if [ -f "$out/repro_report.json" ]; then
    python3 -c "import json;r=json.load(open('$out/repro_report.json'));print('$name VERDICT:',r.get('verdict'),'| staged:',r.get('staged'))"
  else
    echo "$name: NO REPORT (killed or failed)"
  fi
}
run_one bisect-footpin-off '{"footPin":false}'
run_one bisect-balance-off '{"balance":false}'
run_one bisect-rootff-off '{"rootFF":0}'
echo "CHAIN DONE $(date +%H:%M:%S)"
