#!/bin/bash
# k-slot-watcher.sh — lane (k) unarc-slot watcher + job chain.
# Waits for the one-unarc slot to free, then runs, in order:
#   1. fg-04 extract (fg04-extract.sh)
#   2. bf01 re-extract + pull (pull-bf01-moveset-mcds.sh)
#   3. bf52 DECISIVE TEST (stream-cak.sh fg-01 bakedfile52.cak 2204629526 keep)
# Each step re-checks the slot and retries if it loses a race at the
# gate. Steps are independent: a failure in one does NOT stop the
# chain (each step has its own gates + logs). The watcher STOPS after
# the bf52 test — the bf52 outcome needs lane (k)'s judgment (if it
# succeeds, pull subsets before deleting; report immediately).
#
# Launch: tmux new-session -d -s k-watch "bash /data/2k/extracted/k-slot-watcher.sh"
# Watcher log: /data/2k/extracted/k-slot-watcher.log
# Step logs:   /data/2k/extracted/k-fg04-extract.log
#              /data/2k/extracted/k-bf01-pull.log
#              /data/2k/extracted/k-bf52-test.log
set -u
umask 022

LOG=/data/2k/extracted/k-slot-watcher.log
log() { echo "[$(date -u +%H:%M:%S)] $*" | tee -a "$LOG"; }

wait_slot() {
  while pgrep -f "unarc_cmd.exe" >/dev/null; do sleep 20; done
}

run_step() {
  local name="$1" cmd="$2" logf="$3"
  while true; do
    wait_slot
    log "slot free — starting $name"
    bash -c "$cmd" > "$logf" 2>&1
    local rc=$?
    if grep -q "another unarc job is running" "$logf"; then
      log "$name lost the race at the gate — waiting for the slot again"
      sleep 30
      continue
    fi
    log "$name finished rc=$rc (log: $logf)"
    tail -3 "$logf" | sed 's/^/    /' >> "$LOG"
    return $rc
  done
}

log "=== k-slot-watcher started (chain: fg-04 -> bf01 -> bf52-test) ==="
log "free disk at start: $(df --output=avail -B1 / | tail -1) B"

run_step "fg-04" "bash /data/2k/extracted/fg04-extract.sh" /data/2k/extracted/k-fg04-extract.log
FG04_RC=$?
log "fg-04 rc=$FG04_RC; free disk now: $(df --output=avail -B1 / | tail -1) B"

run_step "bf01" "bash /data/2k/extracted/pull-bf01-moveset-mcds.sh" /data/2k/extracted/k-bf01-pull.log
BF01_RC=$?
log "bf01 rc=$BF01_RC; free disk now: $(df --output=avail -B1 / | tail -1) B"

run_step "bf52-test" "bash /data/2k/extracted/stream-cak.sh fg-01 bakedfile52.cak 2204629526 keep" /data/2k/extracted/k-bf52-test.log
BF52_RC=$?
log "bf52-test rc=$BF52_RC; free disk now: $(df --output=avail -B1 / | tail -1) B"

log "=== chain done: fg-04 rc=$FG04_RC, bf01 rc=$BF01_RC, bf52-test rc=$BF52_RC ==="
log "Next: lane (k) handles the bf52 outcome + pushes. Watcher exiting."
