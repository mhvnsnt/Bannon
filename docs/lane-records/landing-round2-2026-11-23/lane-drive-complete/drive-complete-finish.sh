#!/bin/bash
# DRIVE-COMPLETION lane, finish: (1) verify the ctime-epoch boundaries;
# (2) re-sync the 4 files that changed locally after upload + verify;
# (3) upload the corrected MANIFEST.md to Drive + verify + final size.
# All logs in /dev/shm (VM disk is 100% full). No downloads, no deletes.
set -u
export TMPDIR=/dev/shm/tmp
mkdir -p "$TMPDIR" /dev/shm/tbtools/drive-complete
cd /dev/shm/tbtools || exit 1

RCLONE=/dev/shm/tbtools/rclone
CONF=/dev/shm/tbtools/rclone.conf
SRC=/data/2k
DST=drive:Bannon/2K26-source
WORK=/dev/shm/tbtools/drive-complete
LOG="$WORK/finish.log"

echo "=== finish start $(date -u +%FT%TZ) ===" | tee "$LOG"
echo "--- epoch boundaries ---" | tee -a "$LOG"
date -u -d @1795270980 +%FT%TZ | tee -a "$LOG"
date -u -d @1795309080 +%FT%TZ | tee -a "$LOG"

echo "--- secret-scan matched lines (review) ---" | tee -a "$LOG"
for f in \
  "extracted/fg04-src/DenuvOwO_SRC_V4/HypervisorSource/dependencies/zydis/src/Formatter.c" \
  "extracted/fg04-src/DenuvOwO_SRC_V4/HypervisorSource/dependencies/zydis/src/FormatterBuffer.c" \
  "extracted/fg04-src/DenuvOwO_SRC_V4/HypervisorSource/hyperkd/code/debugger/user-level/Attaching.c" \
  "extracted/fg04-src/DenuvOwO_SRC_V4/HypervisorSource/hyperkd/code/debugger/user-level/Ud.c" \
  "extracted/fg04-src/DenuvOwO_SRC_V4/HypervisorSource/libhyperdbg/code/debugger/user-level/ud.cpp" ; do
  echo "== $f" | tee -a "$LOG"
  grep -in -E 'ghp_|github_pat_|token\s*=\s*.{0,40}|password\s*=\s*.{0,40}|api[_-]?key\s*=\s*.{0,40}' "/data/2k/$f" 2>/dev/null | cut -c1-160 | tee -a "$LOG"
done

echo "--- re-sync 4 changed files ---" | tee -a "$LOG"
cat > "$WORK/changed4.txt" <<'LIST'
extracted/fitgirl-staged.log
extracted/stream-cak.sh
extracted/2k26-subsets/bakedfile01-catalog.json.gz
extracted/2k26-subsets/bakedfile03-catalog.json.gz
LIST
"$RCLONE" --config "$CONF" copy "$SRC" "$DST" \
  --files-from "$WORK/changed4.txt" --no-traverse \
  --checkers 2 --transfers 2 --tpslimit 5 --drive-pacer-min-sleep 100ms \
  --retries 5 --retries-sleep 30s \
  --log-file "$WORK/changed4-copy.log" --log-level INFO
echo "CHANGED4-COPY EXIT: $?" | tee -a "$LOG"
"$RCLONE" --config "$CONF" check "$SRC" "$DST" \
  --files-from "$WORK/changed4.txt" --no-traverse \
  --checkers 2 --tpslimit 5 --drive-pacer-min-sleep 100ms \
  --retries 3 --retries-sleep 30s \
  --log-file "$WORK/changed4-check.log" --log-level INFO
echo "CHANGED4-CHECK EXIT: $?" | tee -a "$LOG"
grep -E "NOTICE: .* (missing|differences|matching|errors)" "$WORK/changed4-check.log" | tee -a "$LOG" || true

echo "--- upload corrected MANIFEST.md ---" | tee -a "$LOG"
ls -l "$WORK/MANIFEST.md" | tee -a "$LOG"
"$RCLONE" --config "$CONF" copy "$WORK/MANIFEST.md" "$DST" \
  --tpslimit 5 --drive-pacer-min-sleep 100ms --retries 5 --retries-sleep 30s \
  --log-file "$WORK/manifest-upload.log" --log-level INFO
echo "MANIFEST-UPLOAD EXIT: $?" | tee -a "$LOG"
"$RCLONE" --config "$CONF" ls "$DST/MANIFEST.md" 2>&1 | tee -a "$LOG"
echo "--- final remote size ---" | tee -a "$LOG"
"$RCLONE" --config "$CONF" size "$DST" 2>&1 | tee -a "$LOG"
echo "=== finish done $(date -u +%FT%TZ) ===" | tee -a "$LOG"
