#!/bin/bash
# Phase 1: copy all COMPLETE files <=20GB from /data/2k to TeraBox.
# Excludes: the 3 big FitGirl .bin files (phase 2, split), the 7 sparse/incomplete
# files (broken data — do not upload), and 2 credential-bearing files (never upload).
# Run on the Oracle VM. Requires: /dev/shm/tbtools/rclone + rclone.conf (see UPLOAD-PLAN.md).
set -u

RCLONE=/dev/shm/tbtools/rclone
CONF=/dev/shm/tbtools/rclone.conf
SRC=/data/2k
DST=terabox:Bannon/2K26-source
LOG=/dev/shm/tbtools/phase1.log

EXCLUDES=(
  # Phase 2 (split upload)
  "/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin"
  "/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-02.bin"
  "/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-03.bin"
  # Sparse / incomplete — uploading stores broken data (see UPLOAD-PLAN.md §1)
  "/downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-01.bin"
  "/downloads/wwe2k25-fitgirl-v128/WWE 2K25 [FitGirl Repack]/fg-02.bin"
  "/downloads/2k26/WWE 2K26/bakedfile90.cak"
  "/downloads/2k26/WWE 2K26/bakedfile01.cak"
  "/downloads/2k26/WWE 2K26/bakedfile52.cak"
  "/downloads/2k26/WWE 2K26/bakedfile03.cak"
  "/downloads/2k26/.941c3f0db1b1626e6870e9b3f95fc5a3ad06c2a6.parts"
  # Credentials — never upload
  "/qb2k-pw.txt"
  "/qb.log"
)

ARGS=()
for e in "${EXCLUDES[@]}"; do ARGS+=(--exclude "$e"); done

echo "=== Phase 1 copy $(date -u +%FT%TZ) ===" | tee -a "$LOG"
"$RCLONE" --config "$CONF" copy "$SRC" "$DST" "${ARGS[@]}" \
  --transfers 4 --checkers 8 --retries 5 --retries-sleep 10s \
  --progress --log-file "$LOG" --log-level INFO
COPY_EXIT=$?
echo "COPY EXIT: $COPY_EXIT" | tee -a "$LOG"

echo "=== Phase 1 check $(date -u +%FT%TZ) ===" | tee -a "$LOG"
"$RCLONE" --config "$CONF" check "$SRC" "$DST" "${ARGS[@]}" \
  --log-file "${LOG}.check" --log-level INFO
CHECK_EXIT=$?
echo "CHECK EXIT: $CHECK_EXIT" | tee -a "$LOG"

exit $(( COPY_EXIT + CHECK_EXIT ))
