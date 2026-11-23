#!/bin/bash
# Lane B round 3 runner v2: sequential push_wh.py jobs with disk-aware retry.
# - Retries ANY failure (floor stops, disk-full mid-batch, push hiccups).
# - A job that exhausts its budget is marked FAILED and the runner CONTINUES
#   to the next job (one job's problem must not block the others).
# - Gitleaks-flagged jobs stop immediately for review (no blind retry).
# - NEVER lowers the 3 GiB floor: waits for free space to recover above it.
LANEB=/home/ubuntu/vm-sweep-laneB
LOG=$LANEB/jobs/runner2.log
THRESH=3650722201   # 3.4 GiB (floor 3 GiB + margin)
MAX_ATTEMPTS=10
MAX_WAIT_MIN=300    # give up on a job after 5h of waiting
FAILED=""

ts() { date -u +%Y-%m-%dT%H:%M:%SZ; }
free_b() { python3 -c "import os; s=os.statvfs('/'); print(s.f_bavail*s.f_frsize)"; }

run_job() {
  local name=$1 waited=0 attempts=0
  echo "[$(ts)] === JOB $name ===" | tee -a $LOG
  while true; do
    f=$(free_b)
    if [ "$f" -lt "$THRESH" ]; then
      echo "[$(ts)] $name: free ${f}B < threshold; waiting 180s (waited ${waited}m)" | tee -a $LOG
      sleep 180; waited=$((waited+3))
      if [ "$waited" -ge "$MAX_WAIT_MIN" ]; then
        echo "[$(ts)] $name: GIVE UP after ${waited}m waiting for disk" | tee -a $LOG
        FAILED="$FAILED $name(disk-wait)"
        return 1
      fi
      continue
    fi
    attempts=$((attempts+1))
    echo "[$(ts)] $name: attempt $attempts/$MAX_ATTEMPTS, free ${f}B" | tee -a $LOG
    python3 $LANEB/push_wh.py $LANEB/jobs/$name.json >> $LANEB/jobs/$name.run.log 2>&1
    rc=$?
    tail -4 $LANEB/jobs/$name.run.log | tee -a $LOG
    if [ $rc -eq 0 ]; then
      echo "[$(ts)] $name: DONE" | tee -a $LOG
      return 0
    fi
    if grep -q "gitleaks flagged findings" $LANEB/jobs/$name.run.log; then
      echo "[$(ts)] $name: GITLEAKS findings - stopping job for review, continuing to next job" | tee -a $LOG
      FAILED="$FAILED $name(gitleaks)"
      return 1
    fi
    if [ "$attempts" -ge "$MAX_ATTEMPTS" ]; then
      echo "[$(ts)] $name: GIVE UP after $attempts attempts - continuing to next job" | tee -a $LOG
      FAILED="$FAILED $name(attempts)"
      return 1
    fi
    echo "[$(ts)] $name: failed rc=$rc; retrying in 180s" | tee -a $LOG
    sleep 180; waited=$((waited+3))
    if [ "$waited" -ge "$MAX_WAIT_MIN" ]; then
      echo "[$(ts)] $name: GIVE UP after ${waited}m" | tee -a $LOG
      FAILED="$FAILED $name(timeout)"
      return 1
    fi
  done
}

echo "[$(ts)] runner v2 started (pid $$)" | tee -a $LOG
for j in vpw2-readmefix wmxix toukon tna; do
  run_job $j || true
done
if [ -n "$FAILED" ]; then
  echo "[$(ts)] RUNNER FINISHED WITH FAILURES:$FAILED" | tee -a $LOG
  exit 1
fi
echo "[$(ts)] ALL JOBS DONE" | tee -a $LOG
