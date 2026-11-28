#!/bin/bash
# pull-bf01-only.sh — bf01 PULL-ONLY resume (no unarc).
# The 2026-11-22 17:31 run was SIGTERM-killed at 17:52 (unidentified killer,
# k-watch tmux session gone) AFTER the CAK was fully written (sha256
# 460f29af... verified). This resume skips unarc entirely and runs only
# the AuroraCakHelper pulls + verify + handoff + CAK delete.
# pull-bf01-moveset-mcds.sh — WWE 2K26 bf01 re-extract + pull the 13
# create-moveset layout .jsfbs + the 1,237 arena/props/belts .mcds.
# Lane (k), 2026-11-22. Adapted from the proven pull-arena-bf01.sh (e2).
#
# WHAT IT DOES
#   1. Re-extracts bakedfile01.cak (4,316,569,388 B) from fg-01.bin with
#      the proven unarc/Wine pattern. NOTE: every fg-01 "x" takes ~21 min
#      (whole-block walk to bf51's corruption) and ends with the bf51
#      error (exit 255) — EXPECTED, not a failure; the fallback (file
#      complete + nonzero exit -> WARNING + continue) handles it.
#   2. Pulls UI/Projects/2K21_CREATE/create_moveset/*.jsfb (13) +
#      the 1,127 .mcds NOT already staged (110 of bf01's 1,237 .mcds are
#      already on disk under 2k26-subsets/bakedfile01/, size-verified
#      110/110 vs the catalog — 36 Arena + 36 Characters + 38 Props —
#      so the pull is missing-only: Props 744, Belts 288, Characters 73,
#      Audience 22) into /data/2k/extracted/2k26-subsets/bakedfile01/
#      via cak-extract-plan.js + AuroraCakHelper.
#   3. Verifies sizes (cak-verify.js) for both selections.
#   4. Writes a HANDOFF file listing every staged .mcd path (for the
#      wiring lanes — models (b) / arena-files (e2) own conversion;
#      this lane does NOT convert .mcds).
#   5. Deletes bakedfile01.cak afterwards (streaming: one CAK at a time).
#
# DISK MATH: CAK 4.32 GB + pull ~1.00 GB (989 MB .mcds + 6.5 MB .jsfbs)
#   + srep spill ~0.63 GB (mitigated: Temp -> /dev/shm) + 2 GB floor
#   = ~7.97 GB -> GATE 9 GB.
#   Net cost after CAK delete: ~1.00 GB staged + the 110 already there.
#
# RUN (from the local machine, after scp'ing this script + the two
# selection JSONs to /data/2k/extracted/):
#   ssh ... 'tmux new-session -d -s k-bf01 "bash /data/2k/extracted/pull-bf01-moveset-mcds.sh > /data/2k/extracted/k-bf01-pull.log 2>&1"'
#   Poll the log in a SEPARATE ssh call. Never pipe wine output through SSH.
set -u
umask 022

CAK_FILE="bakedfile01.cak"
CAK_BYTES=4316569388
CAK_DIR="/data/2k/extracted/2k26"
CAK_PATH="${CAK_DIR}/${CAK_FILE}"
BIN_WIN='Z:\data\2k\downloads\2k26fg\WWE 2K26 [FitGirl HV Repack]\fg-01.bin'
OUT_LINUX="/data/2k/extracted/2k26-subsets/bakedfile01"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
TOOLS="/data/2k/tools"
PLAN_JS="${TOOLS}/cak-extract-plan.js"
VERIFY_CAK_JS="${TOOLS}/cak-verify.js"
BUDGET_BYTES=1100000000
GATE_FREE_GB=9
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-kbf01"
TEMP_REDIRECTED=0
LOG_DIR="/data/2k/extracted"
UNARC_LOG="${LOG_DIR}/unarc-x01-k.log"
HANDOFF="${LOG_DIR}/k-bf01-mcd-handoff.txt"

log() { echo "[$(date -u +%H:%M:%S)] $*"; }
die() { log "FATAL: $*"; exit 1; }
free_gb() { df --output=avail -B1 / | tail -1 | awk '{printf "%.2f", $1/1000000000}'; }

restore_temp() {
  # ONLY restore if THIS script created the redirect. Another lane's
  # run may own the Temp symlink concurrently (2026-11-22 18:00: this
  # script's first run removed d2's live symlink on exit — the spill
  # then lands on disk instead of /dev/shm; harmless but untidy).
  if [ "$TEMP_REDIRECTED" = "1" ] && [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-kbf01" ]; then mv "${WINE_TEMP}.real-kbf01" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
    log "Wine Temp restored to real dir"
  fi
  rm -rf "$SHM_TEMP"
}
trap restore_temp EXIT

log "=== PHASE 0: gates ==="
FREE=$(free_gb)
log "free disk: ${FREE} GB (gate: >= ${GATE_FREE_GB} GB)"
awk -v f="$FREE" -v g="$GATE_FREE_GB" 'BEGIN { if (f+0 < g+0) exit 1 }' \
  || die "disk gate failed: ${FREE} GB free < ${GATE_FREE_GB} GB required."
for f in "${SCRIPT_DIR}/sel-bf01-moveset.json" "${SCRIPT_DIR}/sel-bf01-mcds-missing.json" \
         "$PLAN_JS" "$VERIFY_CAK_JS" \
         "${TOOLS}/cak-helper-bin/AuroraCakHelper.exe" \
         "$HOME/.wine/drive_c/unarc_cmd.exe" "$HOME/.wine/drive_c/arc.ini"; do
  [ -f "$f" ] || die "missing required file: $f"
done
command -v node >/dev/null || die "node not found"
command -v wine >/dev/null || die "wine not found"
[ -f "/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin" ] \
  || die "fg-01.bin not found at the expected path"
# NO unarc gate in this resume: the CAK is already extracted; the pulls
# below use cak-extract-plan.js + AuroraCakHelper only (no unarc), so they
# can run while another lane holds the unarc slot.
log "gates OK"

log "=== PHASE 1: redirect Wine Temp to /dev/shm ==="
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-kbf01"
  ln -s "$SHM_TEMP" "$WINE_TEMP"
  TEMP_REDIRECTED=1
  log "Temp redirected to $SHM_TEMP (restored on exit by trap)"
else
  log "Temp already a link or missing; leaving as-is"
fi

log "=== PHASE 2: verify pre-extracted ${CAK_FILE} (no unarc in this resume) ==="
[ -f "$CAK_PATH" ] || die "CAK missing: $CAK_PATH"
GOT=$(stat -c %s "$CAK_PATH")
[ "$GOT" = "$CAK_BYTES" ] || die "CAK size wrong: got $GOT, want $CAK_BYTES"
MAGIC=$(head -c 4 "$CAK_PATH")
[ "$MAGIC" = "FDIR" ] || die "CAK header is not FDIR — corrupt extract"
SHA=$(sha256sum "$CAK_PATH" | cut -d' ' -f1)
[ "$SHA" = "460f29afbad4c9c09f0c0f9b21f339b539aab0fae41f7a380cf030bb282d6a14" ] || die "CAK sha256 mismatch: $SHA"
log "CAK verified: ${CAK_BYTES} bytes, FDIR header, sha256 matches PROGRESS.md"
log "free disk now: $(free_gb) GB"

pull_one() {
  SEL_NAME="$1"; SEL_JSON="$2"; EXPECTED="$3"
  REQ_DIR="/data/2k/extracted/2k26-subsets/bakedfile01-req-$SEL_NAME"
  log "=== PHASE 3 ($SEL_NAME): plan pull ==="
  node "$PLAN_JS" "$CAK_PATH" "$OUT_LINUX" "$SEL_JSON" "$REQ_DIR" "$BUDGET_BYTES" \
    || die "planner failed for $SEL_NAME"
  [ -f "${REQ_DIR}/run-batches.sh" ] || die "planner produced no run-batches.sh for $SEL_NAME"
  log "=== PHASE 4 ($SEL_NAME): extract via AuroraCakHelper ==="
  bash "${REQ_DIR}/run-batches.sh" || die "run-batches.sh failed for $SEL_NAME"
  [ -f "${REQ_DIR}/DONE" ] || die "batches finished without DONE marker for $SEL_NAME"
  log "=== PHASE 5 ($SEL_NAME): verify sizes ==="
  VERIFY_OUT=$(node "$VERIFY_CAK_JS" "$REQ_DIR")
  echo "$VERIFY_OUT"
  echo "$VERIFY_OUT" | grep -q "ok: ${EXPECTED} | missing: 0 | wrong-size: 0 | helper-reported-fail: 0" \
    || die "cak-verify FAILED for $SEL_NAME — CAK kept for re-pull, see ${REQ_DIR}/*.log"
  log "size verification passed for $SEL_NAME: ${EXPECTED}/${EXPECTED}"
}

pull_one moveset "${SCRIPT_DIR}/sel-bf01-moveset.json" 13
pull_one mcds "${SCRIPT_DIR}/sel-bf01-mcds-missing.json" 1127

log "=== PHASE 6: counts + handoff file ==="
echo "moveset jsfbs: $(find "$OUT_LINUX/UI/Projects/2K21_CREATE/create_moveset" -type f | wc -l) | mcds: $(find "$OUT_LINUX" -name '*.mcd' -type f | wc -l)"
{
  echo "# bf01 .mcd handoff — lane (k), $(date -u +%FT%TZ)"
  echo "# Source: bakedfile01.cak re-extract from fg-01.bin (FitGirl v1.06)"
  echo "# Staged under: $OUT_LINUX"
  echo "# Owners: models lane (b) for Characters/*, arena-files lane (e2) for Arena/Props/Belts/Audience."
  echo "# This lane does NOT convert .mcds. Total 1237: 110 already staged (36 Arena + 36 Characters + 38 Props, size-verified) + 1127 pulled here (Props 744, Belts 288, Characters 73, Audience 22)."
  find "$OUT_LINUX" -name '*.mcd' -type f | sort
} > "$HANDOFF"
log "handoff written: $HANDOFF ($(grep -c '\.mcd$' "$HANDOFF") .mcd paths)"

log "=== PHASE 7: cleanup ==="
rm -f "$CAK_PATH"
log "deleted $CAK_PATH (4.32 GB freed)"
log "free disk now: $(free_gb) GB"
log "DONE. .jsfbs in ${OUT_LINUX}/UI/Projects/2K21_CREATE/create_moveset/ ; .mcds staged; handoff at $HANDOFF"
