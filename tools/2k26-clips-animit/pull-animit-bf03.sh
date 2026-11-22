#!/bin/bash
# pull-animit-bf03.sh — easy-moves .clips pull (WWE 2K26 v1.06), adapted from pull-kinshasa-clips.sh
#
# WHAT IT DOES
#   1. Re-extracts bakedfile03.cak (2,044,979,990 B) from fg-01.bin with the proven
#      unarc/Wine pattern (kinshasa pull, exit 0 on 2026-11-20).
#   2. Pulls ONLY these 7 files via the proven cak-extract-plan.js + AuroraCakHelper:
#        Animation/Acts/Basic/MotionArea_50000_50369.clips  (Powerbomb 3/9, Chokeslam 1)
#        Animation/Acts/Basic/MotionArea_11750_11800.clips  (Powerbomb 16, Suplex 11)
#        Animation/Acts/Basic/MotionArea_04020_04050.clips  (Suplex 8)
#        Animation/Acts/Basic/MotionArea_15400_15430.clips  (German Suplex 7)
#        Animation/Acts/Basic/MotionArea_11700_11750.clips  (Sliding/Kneeling Clothesline)
#        Animation/Acts/Basic/MotionArea_18150_18200.clips  (Sliding Clothesline 2)
#        Animation/Acts/Basic/MotionArea_04650_05000.clips  (Reach - Chop)
#      into /data/2k/extracted/2k26-subsets/bakedfile03/ (the existing bf03 subsets dir).
#   3. Verifies sizes (cak-verify.js) AND clip records (header motion ID u32 @ 0x08
#      == the 11 target motions, via verify-motion-ids-animit.js).
#   4. Deletes bakedfile03.cak afterwards (proven pattern: CAK deleted after pull).
#
# DISK MATH (floor-consistent, per SOURCING_2K25_2K26.md conventions)
#   bakedfile03.cak ............ 2,044,979,990 B  (1.95 GiB; exact, fg-01 t-log)
#   srep spill (worst case) .... ~0.63 GB         (mitigated: Temp -> /dev/shm; bf52 run saw 0 B)
#   7 .clips expanded .......... ~100-150 MB      (bf01 plan said 97.8 MB for 9 files; bf03 copies run larger)
#   2 GB floor ................. 2.00 GB
#   TOTAL FREE REQUIRED ........ ~4.8 GB  ->  GATE SET AT 5.0 GB
#   Net disk cost after CAK delete: ~100-150 MB (the 7 clips) + small logs.
#   NOTE: bf03's copies of a MotionArea file can differ from bf01's (larger,
#   different content — same names). bf03's are used here (bf03 is the cheaper
#   CAK to re-extract). Do not substitute bf01's copies and assume identical.
#   Also NOTE: the pre-downloaded CAKs under /data/2k/downloads/2k26/WWE 2K26/
#   do NOT work with this pipeline (bf01: key unrecovered, Oodle 0 bytes;
#   bf03: "could not recognize this CAK catalog version"). Only the
#   fg-01.bin re-extract produces a working CAK. (2026-11-21, animit lane.)
#
# WHY bf03 AND NOT bf01: bf03 is 2.04 GB vs bf01's 4.32 GB, and bf03 sits
#   4th in fg-01 (before the 22 GB bakedfile100), so the pass is fast
#   (~10 min, cf. bf52's 10-min run). fg-01 is NOT a single solid block
#   (unlike fg-02), so only bf03 itself is decompressed.
#
# RUN (from your local machine; scripts live in
# ~/workspace/bannon-decrypted/clips-animit/):
#   scp -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" \
#       -o IdentitiesOnly=yes -i ~/.ssh/id_ed25519 \
#       pull-animit-bf03.sh verify-motion-ids-animit.js selection-animit-bf03.json \
#       ubuntu@132.145.194.139:/data/2k/extracted/
#   ssh ... ubuntu@132.145.194.139 \
#       'nohup bash /data/2k/extracted/pull-animit-bf03.sh \
#         > /data/2k/extracted/animit-bf03-pull2.log 2>&1 & echo started'
#   Then poll the log in a SEPARATE ssh call. Log lives on /data, NOT /tmp
#   (/tmp gets wiped). Never pipe wine output through SSH/head (wineserver
#   holds the pipe open forever) — all wine output goes to files.
#
# FAIL-SAFE: the script aborts (no CAK delete) if any gate or verification
#   fails. It is safe to re-run: completed phases are skipped when their
#   outputs already verify.
set -u
umask 022

# ---------------- config ----------------
CAK=03
CAK_FILE="bakedfile${CAK}.cak"
CAK_BYTES=2044979990
CAK_DIR="/data/2k/extracted/2k26"
CAK_PATH="${CAK_DIR}/${CAK_FILE}"
BIN_WIN='Z:\data\2k\downloads\2k26fg\WWE 2K26 [FitGirl HV Repack]\fg-01.bin'
OUT_LINUX="/data/2k/extracted/2k26-subsets/bakedfile03"
REQ_DIR="/data/2k/extracted/2k26-subsets/bakedfile03-req-animit"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SEL_JSON="${SCRIPT_DIR}/selection-animit-bf03.json"
VERIFY_JS="${SCRIPT_DIR}/verify-motion-ids-animit.js"
TOOLS="/data/2k/tools"
PLAN_JS="${TOOLS}/cak-extract-plan.js"
VERIFY_CAK_JS="${TOOLS}/cak-verify.js"
BUDGET_BYTES=300000000   # 300 MB guard; expected pull ~100-150 MB (bf01 plan said 97.8 MB for 9 files; bf03 copies run larger)
GATE_FREE_GB=5.0         # floor-consistent need is 4.74 GB; 5.0 GB adds margin
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-animit"
LOG_DIR="/data/2k/extracted"
UNARC_LOG="${LOG_DIR}/unarc-x03-animit.log"

log() { echo "[$(date -u +%H:%M:%S)] $*"; }
die() { log "FATAL: $*"; exit 1; }
free_gb() { df --output=avail -B1 / | tail -1 | awk '{printf "%.2f", $1/1000000000}'; }

# Restore the real Wine Temp dir no matter how we exit.
restore_temp() {
  if [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-animit" ]; then mv "${WINE_TEMP}.real-animit" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
    log "Wine Temp restored to real dir"
  fi
  rm -rf "$SHM_TEMP"
}
trap restore_temp EXIT

# ---------------- phase 0: gates ----------------
log "=== PHASE 0: gates ==="
FREE=$(free_gb)
log "free disk: ${FREE} GB (gate: >= ${GATE_FREE_GB} GB)"
awk -v f="$FREE" -v g="$GATE_FREE_GB" 'BEGIN { if (f+0 < g+0) exit 1 }' \
  || die "disk gate failed: ${FREE} GB free < ${GATE_FREE_GB} GB required. Do not run until disk relief lands."
for f in "$SEL_JSON" "$VERIFY_JS" "$PLAN_JS" "$VERIFY_CAK_JS" \
         "${TOOLS}/cak-helper-bin/AuroraCakHelper.exe" \
         "${TOOLS}/wine-tools/oo2core_9_win64.dll" \
         "${TOOLS}/clip-catalog.js" \
         "${TOOLS}/animation-toolchain-src/animation-toolchain/animation/tools/clips-layout.js" \
         "$HOME/.wine/drive_c/unarc_cmd.exe" "$HOME/.wine/drive_c/arc.ini"; do
  [ -f "$f" ] || die "missing required file: $f"
done
command -v node >/dev/null || die "node not found"
command -v wine >/dev/null || die "wine not found"
[ -f "/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin" ] \
  || die "fg-01.bin not found at the expected path"
if pgrep -f "unarc_cmd.exe" >/dev/null; then
  die "another unarc job is running — do not run two extractions at once (RAM contention lesson, fg-01 2026-11-19)"
fi
log "gates OK"

# ---------------- phase 1: Temp -> /dev/shm (srep spill mitigation) ----------------
log "=== PHASE 1: redirect Wine Temp to /dev/shm ==="
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-animit"
  ln -s "$SHM_TEMP" "$WINE_TEMP"
  log "Temp redirected to $SHM_TEMP (restored on exit by trap)"
else
  log "Temp already a link or missing; leaving as-is"
fi

# ---------------- phase 2: unarc x bakedfile03.cak ----------------
log "=== PHASE 2: extract ${CAK_FILE} from fg-01 ==="
if [ -f "$CAK_PATH" ] && [ "$(stat -c %s "$CAK_PATH")" = "$CAK_BYTES" ]; then
  log "CAK already present with exact size ${CAK_BYTES} — skipping unarc"
else
  export WINEDEBUG=-all
  export WINEPREFIX=/home/ubuntu/.wine
  cd /home/ubuntu/.wine/drive_c || die "cannot cd to wine C:"
  # Proven template (cf. /tmp/unarc-x03.sh, exit 0 on 2026-11-20).
  # Output to a FILE, never through SSH (wineserver pipe-hold trap).
  timeout 7200 wine unarc_cmd.exe x "$BIN_WIN" -o+ "-dpZ:\data\2k\extracted\2k26" "$CAK_FILE" \
    > "$UNARC_LOG" 2>&1
  UNARC_EXIT=$?
  echo "extract exit: $UNARC_EXIT" >> "$UNARC_LOG"
  log "unarc exit: $UNARC_EXIT (log: $UNARC_LOG)"
  [ -f "$CAK_PATH" ] || die "CAK missing after unarc (exit $UNARC_EXIT) — see $UNARC_LOG"
  GOT=$(stat -c %s "$CAK_PATH")
  [ "$GOT" = "$CAK_BYTES" ] || die "CAK size wrong: got $GOT, want $CAK_BYTES (partial extract kept at $CAK_PATH for inspection)"
  MAGIC=$(head -c 4 "$CAK_PATH")
  [ "$MAGIC" = "FDIR" ] || die "CAK header is not FDIR — corrupt extract"
  if [ "$UNARC_EXIT" != "0" ]; then
    log "WARNING: unarc exit was $UNARC_EXIT but the CAK is complete + FDIR-valid (wine exit-hang precedent) — continuing"
  fi
  log "CAK verified: ${CAK_BYTES} bytes, FDIR header"
fi
log "free disk now: $(free_gb) GB"

# ---------------- phase 3: plan the 7-file pull ----------------
log "=== PHASE 3: plan pull (cak-extract-plan.js) ==="
node "$PLAN_JS" "$CAK_PATH" "$OUT_LINUX" "$SEL_JSON" "$REQ_DIR" "$BUDGET_BYTES" \
  || die "planner failed (CAK unreadable or selection mismatch)"
[ -f "${REQ_DIR}/run-batches.sh" ] || die "planner produced no run-batches.sh"
grep -q '"totalFiles": 7' "${REQ_DIR}/manifest.json" \
  || die "manifest does not list exactly 4 files — refusing to run batches"
log "plan OK: 7 files, manifest + run-batches.sh in $REQ_DIR"

# ---------------- phase 4: run the helper batches ----------------
log "=== PHASE 4: extract 7 .clips via AuroraCakHelper (Wine) ==="
bash "${REQ_DIR}/run-batches.sh" || die "run-batches.sh failed"
[ -f "${REQ_DIR}/DONE" ] || die "batches finished without DONE marker"
log "batches done"

# ---------------- phase 5: size verification ----------------
log "=== PHASE 5: verify sizes (cak-verify.js) ==="
VERIFY_OUT=$(node "$VERIFY_CAK_JS" "$REQ_DIR")
echo "$VERIFY_OUT"
echo "$VERIFY_OUT" | grep -q "ok: 7 | missing: 0 | wrong-size: 0 | helper-reported-fail: 0" \
  || die "cak-verify FAILED — CAK kept for re-pull, see ${REQ_DIR}/*.log"
log "size verification passed: 7/7"

# ---------------- phase 6: motion-ID verification ----------------
log "=== PHASE 6: verify clip records (motion ID @ 0x08) ==="
node "$VERIFY_JS" "${OUT_LINUX}/Animation/Acts/Basic" \
  || die "motion-ID verification FAILED — CAK kept, see output above"
log "motion-ID verification passed"

# ---------------- phase 7: cleanup — delete the CAK ----------------
log "=== PHASE 7: cleanup ==="
rm -f "$CAK_PATH"
log "deleted $CAK_PATH (2.04 GB freed)"
rm -rf "$WINE_TEMP"/freearc*.tmp 2>/dev/null || true
find "$HOME/.wine/drive_c/users/ubuntu/Temp" -maxdepth 1 -name "freearc*.tmp" -type d 2>/dev/null | head -3
log "free disk now: $(free_gb) GB"
log "DONE. 7 easy-moves .clips files in ${OUT_LINUX}/Animation/Acts/Basic/"
log "Next: decode with K26Decode --decodebank-select for motions 50005,50079,50199,11753,11752,4022,15409,11704,11706,18152,4662."
