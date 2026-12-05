#!/bin/bash
# DRIVE-COMPLETION lane, background job: (a) hash-verify the Big 3 fg files
# via a dir-to-dir check of the 2k26fg dir + the FIXED single-file check form
# for fg-01 (proof the script fix works); (b) quota-friendly FULL re-check
# of /data/2k vs Drive with FIXED excludes (brackets escaped) covering only
# the still-downloading sparse files + credential files; (c) final numbers.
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
FGDIR="downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]"

echo "=== job start $(date -u +%FT%TZ) ===" | tee "$WORK/job.log"

# (a1) Fixed single-file check form: file source, DIRECTORY dest.
echo "--- (a1) fixed single-file check: fg-01 ---" | tee -a "$WORK/job.log"
"$RCLONE" --config "$CONF" check "$SRC/$FGDIR/fg-01.bin" "$DST/$FGDIR" \
  --checkers 1 --tpslimit 5 --drive-pacer-min-sleep 100ms \
  --retries 3 --retries-sleep 30s \
  --log-file "$WORK/fg01-single.check.log" --log-level INFO
echo "FG01-SINGLE-CHECK EXIT: $?" | tee -a "$WORK/job.log"

# (a2) Whole fg dir check (Big 3 + fg-04 + setup.exe + .bat + MD5/).
echo "--- (a2) fg dir check ---" | tee -a "$WORK/job.log"
"$RCLONE" --config "$CONF" check "$SRC/$FGDIR" "$DST/$FGDIR" \
  --checkers 2 --tpslimit 5 --drive-pacer-min-sleep 100ms \
  --retries 3 --retries-sleep 30s \
  --log-file "$WORK/fgdir.check.log" --log-level INFO
echo "FGDIR-CHECK EXIT: $?" | tee -a "$WORK/job.log"

# (b) Full re-check. Fixed excludes: brackets escaped so they actually match.
# Only the still-downloading sparse files + credential files are excluded;
# the Big 3 are INCLUDED (hash-verified here too).
cat > "$WORK/filters.txt" <<'FILTERS'
- /downloads/wwe2k25-fitgirl-v128/WWE 2K25 \[FitGirl Repack\]/fg-01.bin
- /downloads/wwe2k25-fitgirl-v128/WWE 2K25 \[FitGirl Repack\]/fg-02.bin
- /downloads/2k26/WWE 2K26/bakedfile90.cak
- /downloads/2k26/WWE 2K26/bakedfile01.cak
- /downloads/2k26/WWE 2K26/bakedfile52.cak
- /downloads/2k26/WWE 2K26/bakedfile03.cak
- /downloads/2k26/.941c3f0db1b1626e6870e9b3f95fc5a3ad06c2a6.parts
- /qb2k-pw.txt
- /qb.log
FILTERS
echo "--- (b) full re-check (fixed excludes) ---" | tee -a "$WORK/job.log"
"$RCLONE" --config "$CONF" check "$SRC" "$DST" \
  --filter-from "$WORK/filters.txt" \
  --checkers 2 --tpslimit 6 --drive-pacer-min-sleep 100ms \
  --retries 3 --retries-sleep 60s --stats 120s \
  --log-file "$WORK/full-recheck.log" --log-level INFO
echo "FULL-RECHECK EXIT: $?" | tee -a "$WORK/job.log"

# (c) Final numbers.
echo "--- (c) final numbers ---" | tee -a "$WORK/job.log"
"$RCLONE" --config "$CONF" size "$DST" 2>&1 | tee -a "$WORK/job.log"
echo "--- local tree ---" | tee -a "$WORK/job.log"
find "$SRC" -type f | wc -l | tee -a "$WORK/job.log"
du --apparent-size -sb "$SRC" | tee -a "$WORK/job.log"
du -sb "$SRC" | tee -a "$WORK/job.log"
echo "--- remote 2K25 pair (the zeros) ---" | tee -a "$WORK/job.log"
"$RCLONE" --config "$CONF" ls "drive:Bannon/2K26-source/downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]" 2>&1 | tee -a "$WORK/job.log"
"$RCLONE" --config "$CONF" size "drive:Bannon/2K26-source/downloads/wwe2k25-fitgirl-v128" 2>&1 | tee -a "$WORK/job.log"
echo "--- remote fg sizes ---" | tee -a "$WORK/job.log"
"$RCLONE" --config "$CONF" ls "$DST/$FGDIR" 2>&1 | tee -a "$WORK/job.log"

echo "=== job done $(date -u +%FT%TZ) ===" | tee -a "$WORK/job.log"
touch "$WORK/DONE"
