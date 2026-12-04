#!/bin/bash
# Phase 1 (Drive): copy all COMPLETE files <=20GB from /data/2k to Google Drive.
# Same inventory/excludes as phase1_copy.sh (TeraBox version).
# Run on the Oracle VM. Requires: /dev/shm/tbtools/rclone + rclone.conf
# with a [drive] remote (OAuth token for Mars's Google One 5TB account).
set -u
export TMPDIR=/dev/shm/tmp
mkdir -p "$TMPDIR"

RCLONE=/dev/shm/tbtools/rclone
CONF=/dev/shm/tbtools/rclone.conf
SRC=/data/2k
DST=drive:Bannon/2K26-source
LOG=/dev/shm/tbtools/phase1-drive.log

# FIX (2026-11-23, drive-completion lane): rclone filter patterns treat [...]
# as a glob character class, so the unescaped "[FitGirl ...]" patterns NEVER
# matched — the Big 3 and the 2K25 sparse pair (94 GB of mostly-zero data)
# were all uploaded during phase 1. Brackets must be backslash-escaped.
EXCLUDES=(
  # Phase 2 (direct big-file copy — Drive allows 5TB files, no split)
  "/downloads/2k26fg/WWE 2K26 \[FitGirl HV Repack\]/fg-01.bin"
  "/downloads/2k26fg/WWE 2K26 \[FitGirl HV Repack\]/fg-02.bin"
  "/downloads/2k26fg/WWE 2K26 \[FitGirl HV Repack\]/fg-03.bin"
  # Sparse / incomplete — uploading stores broken data
  "/downloads/wwe2k25-fitgirl-v128/WWE 2K25 \[FitGirl Repack\]/fg-01.bin"
  "/downloads/wwe2k25-fitgirl-v128/WWE 2K25 \[FitGirl Repack\]/fg-02.bin"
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

echo "=== Phase 1 copy (Drive) $(date -u +%FT%TZ) ===" | tee -a "$LOG"
"$RCLONE" --config "$CONF" copy "$SRC" "$DST" "${ARGS[@]}" \
  --transfers 4 --checkers 8 --retries 5 --retries-sleep 10s \
  --drive-chunk-size 64M --progress --log-file "$LOG" --log-level INFO
COPY_EXIT=$?
echo "COPY EXIT: $COPY_EXIT" | tee -a "$LOG"

echo "=== Phase 1 check (Drive) $(date -u +%FT%TZ) ===" | tee -a "$LOG"
"$RCLONE" --config "$CONF" check "$SRC" "$DST" "${ARGS[@]}" \
  --log-file "${LOG}.check" --log-level INFO
CHECK_EXIT=$?
echo "CHECK EXIT: $CHECK_EXIT" | tee -a "$LOG"

exit $(( COPY_EXIT + CHECK_EXIT ))
