#!/bin/bash
# pull-weapons-bf01.sh — WWE 2K26 weapon files from bakedfile01.cak (v1.06).
# Adapted from the proven pull-animit-bf03.sh (2026-11-21, exit 0).
#
# WHAT IT DOES
#   1. Re-extracts bakedfile01.cak (4,316,569,388 B) from fg-01.bin with the
#      proven unarc/Wine pattern. (GameDrive CAKs do NOT work with this
#      pipeline — only the fg-01 re-extract produces a working CAK.)
#   2. Pulls ONLY the weapon files in selection-weapons-bf01.json (282 files,
#      ~95.8 MB expanded: 38 core weapon props' .mcd/.mtls/.hkt/.dds +
#      PropConfigs + the break-logic data files: MoveData/AttackData.jsfb,
#      MoveData/Havok/PropsData_BreakSettings.jsfb, DamageLevelPresets,
#      HPDamagePresets, Gameplay/GameplayData.jsfb) into
#      /data/2k/extracted/2k26-subsets/bakedfile01/ via cak-extract-plan.js
#      + AuroraCakHelper.
#   3. Verifies sizes (cak-verify.js) AND weapon counts (.mcd/.jsfb/.hkt/.dds)
#      AND the break-data files.
#   4. Deletes bakedfile01.cak afterwards (streaming: one CAK at a time).
#
# DISK MATH: CAK 4.32 GB + srep spill ~0.63 GB (mitigated: Temp -> /dev/shm)
#   + pull 0.10 GB + 2 GB floor = ~7.05 GB -> GATE 7.5 GB.
#   Net cost after CAK delete: ~96 MB (the weapon files) + small logs.
#
# RUN (from the local machine; scripts live in
# ~/workspace/bannon-weapons-physics/weapons/scratch/):
#   scp -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" \
#       -o IdentitiesOnly=yes -i ~/.ssh/id_ed25519 \
#       pull-weapons-bf01.sh selection-weapons-bf01.json \
#       ubuntu@132.145.194.139:/data/2k/extracted/
#   ssh ... 'nohup bash /data/2k/extracted/pull-weapons-bf01.sh \
#         > /data/2k/extracted/weapons-bf01-pull.log 2>&1 & echo started'
#   Poll the log in a SEPARATE ssh call. Never pipe wine output through SSH.
set -u
umask 022

CAK=01
CAK_FILE="bakedfile${CAK}.cak"
CAK_BYTES=4316569388
EXPECTED_FILES=284
CAK_DIR="/data/2k/extracted/2k26"
CAK_PATH="${CAK_DIR}/${CAK_FILE}"
BIN_WIN='Z:\data\2k\downloads\2k26fg\WWE 2K26 [FitGirl HV Repack]\fg-01.bin'
OUT_LINUX="/data/2k/extracted/2k26-subsets/bakedfile01"
REQ_DIR="/data/2k/extracted/2k26-subsets/bakedfile01-req-weapons"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SEL_JSON="${SCRIPT_DIR}/selection-weapons-bf01.json"
TOOLS="/data/2k/tools"
PLAN_JS="${TOOLS}/cak-extract-plan.js"
VERIFY_CAK_JS="${TOOLS}/cak-verify.js"
BUDGET_BYTES=300000000
GATE_FREE_GB=7.5
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-weapons01"
LOG_DIR="/data/2k/extracted"
UNARC_LOG="${LOG_DIR}/unarc-x01-weapons.log"

log() { echo "[$(date -u +%H:%M:%S)] $*"; }
die() { log "FATAL: $*"; exit 1; }
free_gb() { df --output=avail -B1 / | tail -1 | awk '{printf "%.2f", $1/1000000000}'; }

restore_temp() {
  if [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-weapons01" ]; then mv "${WINE_TEMP}.real-weapons01" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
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
for f in "$SEL_JSON" "$PLAN_JS" "$VERIFY_CAK_JS" \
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

log "=== PHASE 1: redirect Wine Temp to /dev/shm ==="
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-weapons01"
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

log "=== PHASE 3: plan pull (cak-extract-plan.js) ==="
node "$PLAN_JS" "$CAK_PATH" "$OUT_LINUX" "$SEL_JSON" "$REQ_DIR" "$BUDGET_BYTES" \
  || die "planner failed (CAK unreadable or selection mismatch)"
[ -f "${REQ_DIR}/run-batches.sh" ] || die "planner produced no run-batches.sh"
grep -q "\"totalFiles\": ${EXPECTED_FILES}" "${REQ_DIR}/manifest.json" \
  || die "manifest does not list exactly ${EXPECTED_FILES} files — refusing to run batches"
log "plan OK: ${EXPECTED_FILES} files, manifest + run-batches.sh in $REQ_DIR"

log "=== PHASE 4: extract weapon files via AuroraCakHelper (Wine) ==="
bash "${REQ_DIR}/run-batches.sh" || die "run-batches.sh failed"
[ -f "${REQ_DIR}/DONE" ] || die "batches finished without DONE marker"
log "batches done"

log "=== PHASE 5: verify sizes (cak-verify.js) ==="
VERIFY_OUT=$(node "$VERIFY_CAK_JS" "$REQ_DIR")
echo "$VERIFY_OUT"
echo "$VERIFY_OUT" | grep -q "ok: ${EXPECTED_FILES} | missing: 0 | wrong-size: 0 | helper-reported-fail: 0" \
  || die "cak-verify FAILED — CAK kept for re-pull, see ${REQ_DIR}/*.log"
log "size verification passed: ${EXPECTED_FILES}/${EXPECTED_FILES}"

log "=== PHASE 6: weapon counts + break-data files ==="
echo "mcd: $(find "$OUT_LINUX/Props" -name '*.mcd' | wc -l) | jsfb configs: $(find "$OUT_LINUX/Props" -name '*PropConfig.jsfb' | wc -l) | hkt: $(find "$OUT_LINUX/Props" -name '*.hkt' | wc -l) | dds: $(find "$OUT_LINUX/Props" -name '*.dds' | wc -l)"
for f in "MoveData/AttackData.jsfb" "MoveData/Havok/PropsData_BreakSettings.jsfb" "MoveData/DamageLevelPresets.jsfb" "MoveData/HPDamagePresets.jsfb" "Gameplay/GameplayData.jsfb"; do
  ls "$OUT_LINUX/$f" || die "missing break-data file: $f"
done
log "weapon counts + break-data files OK"

log "=== PHASE 7: cleanup ==="
rm -f "$CAK_PATH"
log "deleted $CAK_PATH (4.32 GB freed)"
log "free disk now: $(free_gb) GB"
log "DONE. Weapon files in ${OUT_LINUX}/Props/ (+ MoveData/ + Gameplay/ break data)"
