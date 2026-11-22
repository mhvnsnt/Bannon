#!/bin/bash
# Phase 2: split one big file (>20GB) into 4GB parts in /dev/shm (one at a time),
# upload each part to TeraBox, verify, delete. Resumable via manifest + remote lsjson.
# Usage: split_upload.sh <local-file> <remote-dir>
#   e.g. split_upload.sh "/data/2k/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]/fg-01.bin" \
#        "terabox:Bannon/2K26-source/downloads/2k26fg/WWE 2K26 [FitGirl HV Repack]"
# Run on the Oracle VM. Requires: /dev/shm/tbtools/rclone + rclone.conf.
set -u

RCLONE=/dev/shm/tbtools/rclone
CONF=/dev/shm/tbtools/rclone.conf
SHM=/dev/shm/tbtools
PART_MB=4096

FILE="$1"
RDIR="$2"
BASE=$(basename "$FILE")
SIZE=$(stat -c %s "$FILE")
PART_BYTES=$(( PART_MB * 1024 * 1024 ))
NPARTS=$(( (SIZE + PART_BYTES - 1) / PART_BYTES ))
MANIFEST="$SHM/${BASE}.upload-manifest"
PARTSHAS="$SHM/${BASE}.parts.sha256"
LOG="$SHM/${BASE}.split.log"

echo "=== split+upload $FILE size=$SIZE parts=$NPARTS $(date -u +%FT%TZ) ===" | tee -a "$LOG"

# Seed the manifest from the remote: any part already present at the expected
# size is marked done (resumes even after /dev/shm was wiped).
touch "$MANIFEST" "$PARTSHAS"
REMOTE_JSON=$("$RCLONE" --config "$CONF" lsjson "$RDIR" 2>/dev/null || echo '[]')
for ((i=0; i<NPARTS; i++)); do
  PART=$(printf "%s.part%02d" "$BASE" "$i")
  if grep -qx "$PART OK" "$MANIFEST"; then continue; fi
  # expected size of this part
  if [ "$i" -lt $((NPARTS - 1)) ]; then EXP=$PART_BYTES; else EXP=$(( SIZE - i * PART_BYTES )); fi
  HAVE=$(echo "$REMOTE_JSON" | python3 -c "
import json,sys
try:
  for o in json.load(sys.stdin):
    if o.get('Name') == '''$PART''': print(o.get('Size','')); break
except Exception: pass
" 2>/dev/null)
  if [ "$HAVE" = "$EXP" ]; then
    echo "$PART OK" >> "$MANIFEST"
    echo "seed: $PART already on remote ($HAVE bytes)" | tee -a "$LOG"
  fi
done

for ((i=0; i<NPARTS; i++)); do
  PART=$(printf "%s.part%02d" "$BASE" "$i")
  if grep -qx "$PART OK" "$MANIFEST"; then echo "skip $PART (done)"; continue; fi
  if [ "$i" -lt $((NPARTS - 1)) ]; then COUNT=$PART_MB; else COUNT=$(( (SIZE - i * PART_BYTES + 1048575) / 1048576 )); fi
  echo "--- part $((i+1))/$NPARTS $PART $(date -u +%FT%TZ) ---" | tee -a "$LOG"

  dd if="$FILE" of="$SHM/$PART" bs=1M skip=$((i * PART_MB)) count="$COUNT" status=none
  sha256sum "$SHM/$PART" | tee -a "$PARTSHAS" | tee -a "$LOG"

  "$RCLONE" --config "$CONF" copy "$SHM/$PART" "$RDIR" \
    --retries 5 --retries-sleep 10s --log-file "$LOG" --log-level INFO
  CP=$?
  if [ "$CP" -ne 0 ]; then echo "COPY FAILED for $PART (exit $CP) — stopping, resumable" | tee -a "$LOG"; rm -f "$SHM/$PART"; exit 1; fi

  "$RCLONE" --config "$CONF" check "$SHM/$PART" "$RDIR/$PART" --log-file "${LOG}.check" --log-level INFO
  CH=$?
  if [ "$CH" -ne 0 ]; then echo "CHECK FAILED for $PART (exit $CH) — stopping, resumable" | tee -a "$LOG"; rm -f "$SHM/$PART"; exit 1; fi

  rm -f "$SHM/$PART"
  echo "$PART OK" >> "$MANIFEST"
  echo "done $PART" | tee -a "$LOG"
done

# Reassembly docs: original hash (from bigfiles.sha256 if present) + how to rebuild.
ORIG_HASH=$(grep -F "$FILE" "$SHM/bigfiles.sha256" 2>/dev/null | awk '{print $1}')
cat > "$SHM/${BASE}.REASSEMBLY.txt" <<EOF
File: $BASE
Original size: $SIZE bytes
Original SHA-256: ${ORIG_HASH:-<not yet computed — see bigfiles.sha256 on the VM>}
Parts: $NPARTS x 4GB (last part smaller), named ${BASE}.part00 .. ${BASE}.part$((NPARTS-1))
Part SHA-256 list: ${BASE}.parts.sha256 (in this same folder)

To rebuild the original file:
  Windows:  copy /b ${BASE}.part00+${BASE}.part01+... ${BASE}
  Linux/Mac: cat ${BASE}.part* > ${BASE}
Then verify: sha256sum ${BASE}  (compare with the hash above)
EOF
"$RCLONE" --config "$CONF" copy "$SHM/${BASE}.parts.sha256" "$SHM/${BASE}.REASSEMBLY.txt" "$RDIR" \
  --log-file "$LOG" --log-level INFO
echo "=== $BASE complete: $NPARTS parts uploaded + verified $(date -u +%FT%TZ) ===" | tee -a "$LOG"
