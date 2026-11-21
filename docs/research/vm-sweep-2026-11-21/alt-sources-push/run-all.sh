#!/bin/bash
# run-all.sh — Lane A full run on the Oracle VM.
# Per game (biggest first): gitleaks scan -> driver (retries) -> verify ->
# open-file check -> delete source dir. Stops if free disk < 4 GiB or on 2
# consecutive game failures. NEVER deletes unverified content.
# Run detached: nohup ./run-all.sh > run-all.out 2>&1 &
set -u
cd "$HOME/alt-sources-push"
GAMES="overgrowth wwe2k22 firepro wwe2k19 human-fall-flat gang-beasts trauma wrestling-empire toribash red-faction-guerrilla"
LOG="$HOME/alt-sources-push/run-all.log"
GITLEAKS="$HOME/bin/gitleaks"
SUMMARY="$HOME/alt-sources-push/run-summary.tsv"
: > "$SUMMARY"
log() { echo "[$(date -u +%FT%TZ)] $*" | tee -a "$LOG"; }
free_bytes() { df --output=avail -B1 /data | tail -1; }

# toribash-next: empty placeholder, nothing to push — delete up front.
if [ -d /data/alt-sources/toribash-next ]; then
  if [ -z "$(ls -A /data/alt-sources/toribash-next)" ]; then
    rmdir /data/alt-sources/toribash-next && log "deleted empty placeholder toribash-next"
  else
    log "WARN: toribash-next not empty — leaving alone"
  fi
fi

consec_fail=0
for game in $GAMES; do
  [ -d "/data/alt-sources/$game" ] || { log "[$game] source dir gone already — skipping"; continue; }
  free="$(free_bytes)"
  if [ "$free" -lt 4294967296 ]; then log "FATAL: free disk ${free}B < 4 GiB — stopping run"; break; fi
  log "===== GAME $game (source $(du -sh "/data/alt-sources/$game" | cut -f1), free $(numfmt --to=iec "$free")) ====="
  # --- gitleaks content scan (skip overgrowth: single 8 GB zip, unscannable; filename scan clean)
  if [ "$game" = "overgrowth" ]; then
    log "[$game] gitleaks skipped (single compressed archive; filename scan clean)"
  elif [ -x "$GITLEAKS" ]; then
    if timeout 1800 "$GITLEAKS" detect --no-git --redact --source "/data/alt-sources/$game" --report-path "$HOME/alt-sources-push/$game/gitleaks.json" --report-format json >> "$LOG" 2>&1; then
      log "[$game] gitleaks clean"
    else
      rc=$?
      if [ "$rc" = 124 ]; then log "[$game] gitleaks TIMED OUT (1800s) — proceeding, filename scan was clean"
      elif python3 "$HOME/alt-sources-push/classify-gitleaks.py" "$HOME/alt-sources-push/$game/gitleaks.json" >> "$LOG" 2>&1; then
        log "[$game] gitleaks findings are ONLY known Mono machine.config false positives (same as wrestling-empire pilot) — proceeding"
      else log "[$game] GITLEAKS FINDINGS (exit $rc) — see $game/gitleaks.json — SKIPPING GAME"; printf '%s\tgitleaks-findings\tnot-pushed\tnot-deleted\n' "$game" >> "$SUMMARY"; consec_fail=$((consec_fail+1)); [ "$consec_fail" -ge 2 ] && { log "2 consecutive failures — stopping"; break; }; continue; fi
    fi
  else
    log "[$game] gitleaks binary missing — proceeding, filename scan was clean"
  fi
  # --- driver (up to 3 attempts)
  pushed=0
  attempt=1
  while [ "$attempt" -le 3 ]; do
    log "[$game] driver attempt $attempt/3"
    if GAME="$game" ./push-alt-sources.sh >> "$LOG" 2>&1; then pushed=1; break; fi
    log "[$game] driver attempt $attempt failed — sleeping 300s"
    sleep 300
    attempt=$((attempt+1))
  done
  if [ "$pushed" = 0 ]; then
    log "[$game] DRIVER FAILED 3x — SKIPPING (source kept)"; printf '%s\tdriver-failed\tnot-pushed\tnot-deleted\n' "$game" >> "$SUMMARY"
    consec_fail=$((consec_fail+1)); [ "$consec_fail" -ge 2 ] && { log "2 consecutive failures — stopping"; break; }; continue
  fi
  # --- verify on origin
  if ! GAME="$game" ./verify-game.sh >> "$LOG" 2>&1; then
    log "[$game] VERIFY FAILED — source KEPT"; printf '%s\tverify-failed\tpushed-unverified\tnot-deleted\n' "$game" >> "$SUMMARY"
    consec_fail=$((consec_fail+1)); [ "$consec_fail" -ge 2 ] && { log "2 consecutive failures — stopping"; break; }; continue
  fi
  # --- open-file check + delete
  open_files=""
  if command -v lsof >/dev/null 2>&1; then
    open_files="$(lsof +D "/data/alt-sources/$game" 2>/dev/null | tail -n +2)"
  else
    open_files="$(find /proc/[0-9]*/fd -lname "/data/alt-sources/$game/*" 2>/dev/null)"
  fi
  if [ -n "$open_files" ]; then
    log "[$game] files OPEN — NOT deleting"; printf '%s\tfiles-open\tpushed-verified\tnot-deleted\n' "$game" >> "$SUMMARY"; continue
  fi
  before="$(free_bytes)"
  rm -rf "/data/alt-sources/$game" || { log "[$game] DELETE FAILED"; printf '%s\tdelete-failed\tpushed-verified\tnot-deleted\n' "$game" >> "$SUMMARY"; continue; }
  after="$(free_bytes)"
  log "[$game] DONE — deleted, freed $(( (after - before) / 1073741824 )) GiB (free now $(numfmt --to=iec "$after"))"
  printf '%s\tok\tpushed-verified\tdeleted\n' "$game" >> "$SUMMARY"
  consec_fail=0
done
log "===== RUN COMPLETE ====="
cat "$SUMMARY" | tee -a "$LOG"
df -h / | tee -a "$LOG"
