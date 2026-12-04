#!/bin/bash
# pull-bf03-remainder.sh — bf03 re-extract + pull the 4,260-file remainder.
# Lane (k4), 2026-11-22. Adapted from lane (k)'s pull-bf01-only.sh +
# stream-cak.sh (patched, TEMP_REDIRECTED guard).
#
# WHAT IT DOES
#   1. Re-extracts bakedfile03.cak (2,044,979,990 B) from fg-01.bin with
#      the proven unarc/Wine pattern. NOTE: every fg-01 "x" walks the
#      solid block and ends with the bf51 corruption error (exit 255) —
#      EXPECTED, not a failure; bf03 is file 4 in the walk (bf00, bf01,
#      bf02, bf03, bf100, ...), so it completes before the corruption
#      point. Fallback: file complete + exact size + FDIR -> warn + continue.
#   2. Re-catalogs the CAK (backs up the existing catalog first) and
#      asserts 7,800 entries.
#   3. Pulls the 5 remainder selections (built by lane (k3), partition-
#      verified by (k4) against the catalog + on-disk inventory):
#        clips 228 (1,391,936,904 B)  mcds 107 (96,595,804 B)
#        jsfb  2796 (835,836,884 B)   dds  788 (861,249,040 B)
#        rest  341 (182,993,287 B)    TOTAL 4,260 (3,368,611,919 B)
#      into /data/2k/extracted/2k26-subsets/bakedfile03/ via
#      cak-extract-plan.js + AuroraCakHelper (500-file batches).
#   4. Verifies sizes (cak-verify.js) for all five selections AND asserts
#      the planner PICKED count == expected (cak-verify alone would pass
#      on a short pick — the planner's PICKED line is the real gate).
#   5. Final count: 3,521 already on disk + 4,260 pulled = 7,781
#      (19 catalog entries are external refs, unpullable).
#   6. Writes .mcd + .clips handoff files (all bf03 paths on disk).
#   7. Deletes bakedfile03.cak afterwards (streaming: one CAK at a time).
#
# DISK MATH: CAK 2.04 GB + pull 3.37 GB + 2 GB floor = ~7.4 GB -> GATE 10 GB.
#   Net cost after CAK delete: ~3.37 GB staged (+ 1.1 GB already there).
#
# RUN (from the local machine, after scp'ing this script + the five
# selection JSONs to /data/2k/extracted/):
#   ssh ... 'setsid nohup bash /data/2k/extracted/pull-bf03-remainder.sh > /data/2k/extracted/k4-bf03-pull.log 2>&1 < /dev/null &'
#   Poll the log in a SEPARATE ssh call. Never pipe wine output through SSH.
set -u
umask 022

CAK_FILE="bakedfile03.cak"
CAK_BYTES=2044979990
CAK_DIR="/data/2k/extracted/2k26"
CAK_PATH="${CAK_DIR}/${CAK_FILE}"
BIN_WIN='Z:\data\2k\downloads\2k26fg\WWE 2K26 [FitGirl HV Repack]\fg-01.bin'
BIN_LINUX="/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin"
OUT_LINUX="/data/2k/extracted/2k26-subsets/bakedfile03"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
TOOLS="/data/2k/tools"
PLAN_JS="${TOOLS}/cak-extract-plan.js"
VERIFY_CAK_JS="${TOOLS}/cak-verify.js"
CATALOG_JS="${TOOLS}/dump-cak-catalog.js"
CATALOG_DIR="/data/2k/extracted/2k26-subsets"
CATALOG="${CATALOG_DIR}/bakedfile03-catalog.json.gz"
GATE_FREE_GB=10
WINE_TEMP="$HOME/.wine/drive_c/users/ubuntu/Temp"
SHM_TEMP="/dev/shm/wine-temp-k4bf03"
TEMP_REDIRECTED=0
LOG_DIR="/data/2k/extracted"
UNARC_LOG="${LOG_DIR}/unarc-fg01-bf03-k4.log"
MCD_HANDOFF="${LOG_DIR}/k4-bf03-mcd-handoff.txt"
CLIPS_HANDOFF="${LOG_DIR}/k4-bf03-clips-handoff.txt"

log() { echo "[$(date -u +%H:%M:%S)] $*"; }
die() { log "FATAL: $*"; exit 1; }
free_gb() { df --output=avail -B1 / | tail -1 | awk '{printf "%.2f", $1/1000000000}'; }

restore_temp() {
  # ONLY restore if THIS script created the redirect (k2/k3 fix, same
  # TEMP_REDIRECTED guard as pull-bf01-only.sh + patched stream-cak.sh).
  # Another lane's live Temp symlink must survive this script's exit.
  if [ "$TEMP_REDIRECTED" = "1" ] && [ -L "$WINE_TEMP" ]; then
    rm -f "$WINE_TEMP"
    if [ -d "${WINE_TEMP}.real-k4bf03" ]; then mv "${WINE_TEMP}.real-k4bf03" "$WINE_TEMP"; else mkdir -p "$WINE_TEMP"; fi
    log "Wine Temp restored to real dir"
  fi
  if [ "$TEMP_REDIRECTED" = "1" ]; then
    rm -rf "$SHM_TEMP"
  fi
}
trap restore_temp EXIT

log "=== PHASE 0: gates ==="
FREE=$(free_gb)
log "free disk: ${FREE} GB (gate: >= ${GATE_FREE_GB} GB)"
awk -v f="$FREE" -v g="$GATE_FREE_GB" 'BEGIN { if (f+0 < g+0) exit 1 }' \
  || die "disk gate failed: ${FREE} GB free < ${GATE_FREE_GB} GB required."
for f in "${SCRIPT_DIR}/sel-bf03-clips.json" "${SCRIPT_DIR}/sel-bf03-mcds.json" \
         "${SCRIPT_DIR}/sel-bf03-jsfb.json" "${SCRIPT_DIR}/sel-bf03-dds.json" \
         "${SCRIPT_DIR}/sel-bf03-rest.json" \
         "$PLAN_JS" "$VERIFY_CAK_JS" "$CATALOG_JS" \
         "${TOOLS}/cak-helper-bin/AuroraCakHelper.exe" \
         "$HOME/.wine/drive_c/unarc_cmd.exe" "$HOME/.wine/drive_c/arc.ini"; do
  [ -f "$f" ] || die "missing required file: $f"
done
command -v node >/dev/null || die "node not found"
command -v wine >/dev/null || die "wine not found"
[ -f "$BIN_LINUX" ] || die "fg-01.bin not found at the expected path"
if pgrep -f "[u]narc_cmd.exe" >/dev/null; then
  die "another unarc job is running — one at a time (audio lane holds the slot?)"
fi
log "gates OK"

log "=== PHASE 1: redirect Wine Temp to /dev/shm ==="
mkdir -p "$SHM_TEMP"
if [ -d "$WINE_TEMP" ] && [ ! -L "$WINE_TEMP" ]; then
  mv "$WINE_TEMP" "${WINE_TEMP}.real-k4bf03"
  ln -s "$SHM_TEMP" "$WINE_TEMP"
  TEMP_REDIRECTED=1
  log "Temp redirected to $SHM_TEMP (restored on exit by trap)"
else
  log "Temp already a link or missing; leaving as-is"
fi

log "=== PHASE 2: extract ${CAK_FILE} from fg-01 ==="
if [ -f "$CAK_PATH" ] && [ "$(stat -c %s "$CAK_PATH")" = "$CAK_BYTES" ]; then
  log "CAK already present with exact size — skipping unarc"
else
  export WINEDEBUG=-all
  export WINEPREFIX=/home/ubuntu/.wine
  cd /home/ubuntu/.wine/drive_c || die "cannot cd to wine C:"
  timeout 7200 wine unarc_cmd.exe x "$BIN_WIN" -o+ "-dpZ:\\data\\2k\\extracted\\2k26" "$CAK_FILE" \
    > "$UNARC_LOG" 2>&1
  UNARC_EXIT=$?
  echo "extract exit: $UNARC_EXIT" >> "$UNARC_LOG"
  log "unarc exit: $UNARC_EXIT (log: $UNARC_LOG)"
  [ -f "$CAK_PATH" ] || die "CAK missing after unarc (exit $UNARC_EXIT) — see $UNARC_LOG"
  GOT=$(stat -c %s "$CAK_PATH")
  [ "$GOT" = "$CAK_BYTES" ] || die "CAK size wrong: got $GOT, want $CAK_BYTES (partial kept at $CAK_PATH)"
  MAGIC=$(head -c 4 "$CAK_PATH")
  [ "$MAGIC" = "FDIR" ] || die "CAK header is not FDIR — corrupt extract"
  if [ "$UNARC_EXIT" != "0" ]; then
    log "WARNING: unarc exit was $UNARC_EXIT but CAK is complete + FDIR-valid (expected bf51 error) — continuing"
  fi
  log "CAK verified: ${CAK_BYTES} bytes, FDIR header"
fi
log "free disk now: $(free_gb) GB"

log "=== PHASE 2b: catalog ${CAK_FILE} ==="
if [ -f "$CATALOG" ]; then
  cp "$CATALOG" "${CATALOG}.bak-$(date -u +%H%M%S)"
  log "backed up pre-existing catalog"
fi
node "$CATALOG_JS" "$CAK_PATH" "${CATALOG%.gz}" \
  || die "dump-cak-catalog.js failed — CAK kept at $CAK_PATH for inspection"
gzip -f "${CATALOG%.gz}"
[ -f "$CATALOG" ] || die "catalog missing after gzip: $CATALOG"
ENTRIES=$(zcat "$CATALOG" | node -e "let s='';process.stdin.on('data',d=>s+=d).on('end',()=>console.log(JSON.parse(s).length))")
[ "$ENTRIES" = "7800" ] || die "catalog entry count wrong: got $ENTRIES, want 7800"
log "catalog written: $CATALOG ($ENTRIES entries)"

pull_one() {
  SEL_NAME="$1"; SEL_JSON="$2"; EXPECTED="$3"; BUDGET="$4"
  REQ_DIR="/data/2k/extracted/2k26-subsets/bakedfile03-req-$SEL_NAME"
  log "=== PHASE 3 ($SEL_NAME): plan pull (expect $EXPECTED) ==="
  PLAN_OUT=$(node "$PLAN_JS" "$CAK_PATH" "$OUT_LINUX" "$SEL_JSON" "$REQ_DIR" "$BUDGET" 2>&1) \
    || { echo "$PLAN_OUT"; die "planner failed for $SEL_NAME"; }
  echo "$PLAN_OUT"
  echo "$PLAN_OUT" | grep -q "PICKED: ${EXPECTED} files" \
    || die "planner PICKED count != ${EXPECTED} for $SEL_NAME — see output above"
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

pull_one clips "${SCRIPT_DIR}/sel-bf03-clips.json" 228 1500000000
pull_one mcds  "${SCRIPT_DIR}/sel-bf03-mcds.json"  107 120000000
pull_one jsfb  "${SCRIPT_DIR}/sel-bf03-jsfb.json"  2796 900000000
pull_one dds   "${SCRIPT_DIR}/sel-bf03-dds.json"   788 900000000
pull_one rest  "${SCRIPT_DIR}/sel-bf03-rest.json"  341 220000000

log "=== PHASE 6: final counts + handoffs ==="
TOTAL_ONDISK=$(find "$OUT_LINUX" -type f | wc -l)
log "bf03 files on disk now: $TOTAL_ONDISK (expect 7781 = 3521 already + 4260 pulled; 19 external refs unpullable)"
[ "$TOTAL_ONDISK" = "7781" ] || die "final on-disk count wrong: got $TOTAL_ONDISK, want 7781"
CLIPS_N=$(find "$OUT_LINUX" -name '*.clips' -type f | wc -l)
MCD_N=$(find "$OUT_LINUX" -name '*.mcd' -type f | wc -l)
JSFB_N=$(find "$OUT_LINUX" -name '*.jsfb' -type f | wc -l)
DDS_N=$(find "$OUT_LINUX" -name '*.dds' -type f | wc -l)
log "counts: .clips $CLIPS_N (expect 290) | .mcd $MCD_N (expect 227) | .jsfb $JSFB_N (expect 5466) | .dds $DDS_N (expect 961)"
[ "$CLIPS_N" = "290" ] || die ".clips count wrong: $CLIPS_N != 290"
[ "$MCD_N" = "227" ] || die ".mcd count wrong: $MCD_N != 227"
[ "$JSFB_N" = "5466" ] || die ".jsfb count wrong: $JSFB_N != 5466 (2 external refs)"
[ "$DDS_N" = "961" ] || die ".dds count wrong: $DDS_N != 961 (8 external refs)"
{
  echo "# bf03 .mcd handoff — lane (k4), $(date -u +%FT%TZ)"
  echo "# Source: bakedfile03.cak re-extract from fg-01.bin (FitGirl v1.06)"
  echo "# Staged under: $OUT_LINUX"
  echo "# Owners: models lane (b) for Characters/* (96, already converted, PR #320); belts (87) have NO owner yet — 29 belts x Cutscene/Default/Ladder; Props (20 new + 21 already staged) go to the weapons lane."
  echo "# This lane does NOT convert .mcds. Total 227: 120 already staged + 107 pulled here (Belts 87, Props 20)."
  find "$OUT_LINUX" -name '*.mcd' -type f | sort
} > "$MCD_HANDOFF"
log "mcd handoff written: $MCD_HANDOFF ($(grep -c '\.mcd$' "$MCD_HANDOFF") .mcd paths)"
{
  echo "# bf03 .clips handoff — lane (k4), $(date -u +%FT%TZ)"
  echo "# Source: bakedfile03.cak re-extract from fg-01.bin (FitGirl v1.06)"
  echo "# Staged under: $OUT_LINUX"
  echo "# Owners: clips program lane (c) — AnimIT conversion input (branch muse/full-2k26-clips-bank holds the 5,263 converted skeleton clips). This lane does NOT convert .clips."
  echo "# Total 290: 62 already staged (in the clip-map) + 228 pulled here (~190 MotionArea + ~38 animbanks). 3,310 clips were blocked on 'bank not extracted' — unblocked by this pull."
  find "$OUT_LINUX" -name '*.clips' -type f | sort
} > "$CLIPS_HANDOFF"
log "clips handoff written: $CLIPS_HANDOFF ($(grep -c '\.clips$' "$CLIPS_HANDOFF") .clips paths)"

log "=== PHASE 7: cleanup ==="
rm -f "$CAK_PATH"
log "deleted $CAK_PATH (2.04 GB freed)"
log "free disk now: $(free_gb) GB"
log "DONE. bf03 remainder pulled + verified: 4260/4260. Handoffs at $MCD_HANDOFF + $CLIPS_HANDOFF"
