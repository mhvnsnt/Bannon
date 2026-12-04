#!/bin/bash
# Watchdog for the KoC2 wrapper batch (koc2_wrapper_inproc.py).
# Runtime restarts kill nohup'd jobs; this script (run by a cron every
# 10 min) relaunches the wrapper if it died and the batch isn't done.
# REMOVE the cron when the wrapper completes (summary file exists with
# converted+skipped+failed == total).
set -u
cd ~/workspace/preview-clips || exit 1
# flock: never run two watchdogs at once.
exec 9>logs/watchdog.lock
flock -n 9 || exit 0
# Complete? The driver writes logs/koc2-wrapper-summary.json at the end.
if python3 -c "
import json, os, sys
s = 'logs/koc2-wrapper-summary.json'
if os.path.exists(s):
    try:
        d = json.load(open(s))
        if d['total'] == d['converted'] + d['skipped'] + d['failed']:
            sys.exit(0)
    except Exception:
        pass
sys.exit(1)
"; then
  echo "$(date +%H:%M:%S) watchdog: wrapper complete, nothing to do" >> logs/watchdog.log
  exit 0
fi
if pgrep -f 'koc2_wrapper_inpro[c].py' > /dev/null; then
  exit 0
fi
echo "$(date +%H:%M:%S) watchdog: wrapper NOT running, relaunching" >> logs/watchdog.log
nohup python3 koc2_wrapper_inproc.py --map maps/koc2-map.json \
  --outdir converted/koc2-phases --workers 3 \
  --progress logs/koc2-wrapper-progress.json \
  --summary logs/koc2-wrapper-summary.json \
  >> logs/koc2-wrapper-inproc.log 2>&1 &
