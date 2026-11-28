#!/bin/bash
# pull-arena-bf01.sh — WWE 2K26 bf01 ArenaDefs (189) + PostProcess (183) for lane (e2).
# Adapted from the proven pull-weapons-bf01.sh (models lane): the GameDrive
# bakedfile01.cak does NOT work (keyRecovered:false, decompressor returns 0
# bytes for every protected file — verified 2026-11-22) — only the fg-01
# re-extract produces a working CAK.
#
# WHAT IT DOES
#   1. Re-extracts bakedfile01.cak (4,316,569,388 B) from fg-01.bin with the
#      proven unarc/Wine pattern.
#   2. Pulls ONLY Environment/ArenaDefs/*.jsfb (189) + Environment/PostProcess/
#      PostProcess_*.jsfb (183) into /data/2k/extracted/2k26-subsets/bakedfile01/
#      via cak-extract-plan.js + AuroraCakHelper (~0.32 MB expanded).
#   3. Verifies sizes (cak-verify.js) for both selections.
#   4. Deletes bakedfile01.cak afterwards (streaming: one CAK at a time).
#
# DISK MATH: CAK 4.32 GB + srep spill ~0.63 GB (mitigated: Temp -> /dev/shm)
#   + pull 0.001 GB + 2 GB floor = ~6.95 GB -> GATE 7.5 GB.
#   Net cost after CAK delete: ~0.32 MB + small logs.
#
# RUN (from the local machine):
#   scp ... pull-arena-bf01.sh sel-bf01-arenadefs.json sel-bf01-postprocess.json \
#       ubuntu@132.145.194.139:/data/2k/extracted/
#   ssh ... 'nohup bash /data/2k/extracted/pull-arena-bf01.sh \
#         > /data/2k/extracted/arena-bf01-pull.log 2>&1 & echo started'
#   Poll the log in a SEPARATE ssh call. Never pipe wine output through SSH.
set -u
umask 022

CAK=01
CAK_FILE="bakedfile${CAK}.cak"
CAK_BYTES=4316569388
CAK_DIR="/data/2k/extracted/2k26"
CAK_PATH="${CAK_DIR}/${CAK_FILE}"
BIN_WIN='Z:\data\2k\downloads\2k26fg\WWE 2K26 [FitGirl HV Repack]\fg-01.bin'
OUT_LINUX="/data/2k/extracted/2k26-subsets/bakedfile01"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
TOOLS="/data/2k/tools"
PLAN_JS="${TOOLS}/cak-extract-plan.js"
VERIFY_CAK_JS="${TOOLS}/cak-verify.js"
BUDGET_BYTES=300000000
GATE_FREE_GB=7.5
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-arena01"
LOG_DIR="/data/2k/extracted"
UNARC_LOG="${LOG_DIR}/unarc-x01-arena.log"

log() { echo "[$(date -u +%H:%M:%S)] $*"; }
die() { log "FATAL: $*"; exit 1; }
free_gb() { df --output=avail -B1 / | tail -1 | awk '{printf "%.2f", $1/1000000000}'; }

restore_temp() {
  if [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-arena01" ]; then mv "${WINE_TEMP}.real-arena01" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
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
for f in "${SCRIPT_DIR}/sel-bf01-arenadefs.json" "${SCRIPT_DIR}/sel-bf01-postprocess.json" \
         "$PLAN_JS" "$VERIFY_CAK_JS" \
         "${TOOLS}/cak-helper-bin/AuroraCakHelper.exe" \
         "$HOME/.wine/drive_c/unarc_cmd.exe" "$HOME/.wine/drive_c/arc.ini"; do
  [ -f "$f" ] || die "missing required file: $f"
done
command -v node >/dev/null || die "node not found"
command -v wine >/dev/null || die "wine not found"
[ -f "/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin" ] \
  || die "fg-01.bin not found at the expected path"
if pgrep -f "unarc_cmd.exe" >/dev/null; then
  die "another unarc job is running — do not run two extractions at once"
fi
log "gates OK"

# Clear the failed GameDrive attempt's req dirs (DONE markers lie — all files
# failed with 0 bytes). The 6 unprotected PP files already on disk are kept;
# the re-pull overwrites them.
rm -rf /data/2k/extracted/2k26-subsets/bakedfile01-req-arenadefs \
       /data/2k/extracted/2k26-subsets/bakedfile01-req-postprocess
log "cleared failed GameDrive req dirs"

log "=== PHASE 1: redirect Wine Temp to /dev/shm ==="
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-arena01"
  ln -s "$SHM_TEMP" "$WINE_TEMP"
  log "Temp redirected to $SHM_TEMP (restored on exit by trap)"
else
  log "Temp already a link or missing; leaving as-is"
fi

log "=== PHASE 2: extract ${CAK_FILE} from fg-01 ==="
if [ -f "$CAK_PATH" ] && [ "$(stat -c %s "$CAK_PATH")" = "$CAK_BYTES" ]; then
  log "CAK already present with exact size ${CAK_BYTES} — skipping unarc"
else
  export WINEDEBUG=-all
  export WINEPREFIX=/home/ubuntu/.wine
  cd /home/ubuntu/.wine/drive_c || die "cannot cd to wine C:"
  timeout 7200 wine unarc_cmd.exe x "$BIN_WIN" -o+ "-dpZ:\data\\2k\\extracted\\2k26" "$CAK_FILE" \
    > "$UNARC_LOG" 2>&1
  UNARC_EXIT=$?
  echo "extract exit: $UNARC_EXIT" >> "$UNARC_LOG"
  log "unarc exit: $UNARC_EXIT (log: $UNARC_LOG)"
  [ -f "$CAK_PATH" ] || die "CAK missing after unarc (exit $UNARC_EXIT) — see $UNARC_LOG"
  GOT=$(stat -c %s "$CAK_PATH")
  [ "$GOT" = "$CAK_BYTES" ] || die "CAK size wrong: got $GOT, want $CAK_BYTES"
  MAGIC=$(head -c 4 "$CAK_PATH")
  [ "$MAGIC" = "FDIR" ] || die "CAK header is not FDIR — corrupt extract"
  if [ "$UNARC_EXIT" != "0" ]; then
    log "WARNING: unarc exit was $UNARC_EXIT but the CAK is complete + FDIR-valid (wine exit-hang precedent) — continuing"
  fi
  log "CAK verified: ${CAK_BYTES} bytes, FDIR header"
fi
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

pull_one arenadefs "${SCRIPT_DIR}/sel-bf01-arenadefs.json" 189
pull_one postprocess "${SCRIPT_DIR}/sel-bf01-postprocess.json" 183

log "=== PHASE 6: counts ==="
echo "defs: $(ls "$OUT_LINUX/Environment/ArenaDefs/" | wc -l) | pp: $(ls "$OUT_LINUX/Environment/PostProcess/" | wc -l)"
head -c 16 "$OUT_LINUX/Environment/ArenaDefs/ArenaDefinition_00032.jsfb" | od -c | head -2

log "=== PHASE 7: cleanup ==="
rm -f "$CAK_PATH"
log "deleted $CAK_PATH (4.32 GB freed)"
log "free disk now: $(free_gb) GB"
log "DONE. Arena files in ${OUT_LINUX}/Environment/"
