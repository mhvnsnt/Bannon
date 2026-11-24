#!/bin/bash
# Phase 2 (Drive): copy one big file (>20GB) DIRECTLY to Google Drive.
# Drive allows files up to 5TB, so no splitting is needed — rclone's
# Drive backend does chunked resumable uploads natively, and re-running
# resumes incomplete uploads.
# Usage: bigfiles_copy_drive.sh <local-file> <remote-dir>
# Run on the Oracle VM. Requires: /dev/shm/tbtools/rclone + rclone.conf
# with a [drive] remote.
set -u
export TMPDIR=/dev/shm/tmp
mkdir -p "$TMPDIR"

RCLONE=/dev/shm/tbtools/rclone
CONF=/dev/shm/tbtools/rclone.conf
SHM=/dev/shm/tbtools

FILE="$1"
RDIR="$2"
BASE=$(basename "$FILE")
LOG="$SHM/${BASE}.drive.log"

echo "=== direct copy (Drive) $FILE $(date -u +%FT%TZ) ===" | tee -a "$LOG"

"$RCLONE" --config "$CONF" copy "$FILE" "$RDIR" \
  --drive-chunk-size 64M --retries 5 --retries-sleep 10s \
  --progress --log-file "$LOG" --log-level INFO
CP=$?
if [ "$CP" -ne 0 ]; then echo "COPY FAILED for $BASE (exit $CP) — resumable, re-run" | tee -a "$LOG"; exit 1; fi

# FIX (2026-11-23, drive-completion lane): rclone check needs a DIRECTORY as
# the destination — "$RDIR/$BASE" is a file, so the old form died with
# "is a file not a directory" for all three big files on 2026-11-22.
# Checking the file against its parent dir compares by basename.
"$RCLONE" --config "$CONF" check "$FILE" "$RDIR" --log-file "${LOG}.check" --log-level INFO
CH=$?
if [ "$CH" -ne 0 ]; then echo "CHECK FAILED for $BASE (exit $CH)" | tee -a "$LOG"; exit 1; fi

echo "=== $BASE complete on Drive (verified) $(date -u +%FT%TZ) ===" | tee -a "$LOG"
