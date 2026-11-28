#!/bin/bash
# Extract bf01 ArenaDefs (189) + PostProcess (183) from the GameDrive
# bakedfile01.cak via the proven cak-extract-plan.js path (animit bf03 precedent).
# Runs ON the Oracle VM. Tiny pull (~320 KB expanded).
set -u
cd /data/2k/tools || exit 1
CAK="/data/2k/downloads/2k26/WWE 2K26/bakedfile01.cak"
OUT=/data/2k/extracted/2k26-subsets/bakedfile01
for SEL in arenadefs postprocess; do
  REQ=/data/2k/extracted/2k26-subsets/bakedfile01-req-$SEL
  echo "=== plan $SEL ==="
  node cak-extract-plan.js "$CAK" "$OUT" "/tmp/sel-bf01-$SEL.json" "$REQ" 500000000
  echo "plan exit: $?"
  if [ -f "$REQ/run-batches.sh" ]; then
    echo "=== batches $SEL ==="
    bash "$REQ/run-batches.sh"
    echo "batches exit: $?"
  else
    echo "NO run-batches.sh for $SEL"
  fi
done
echo "=== counts ==="
ls "$OUT/Environment/ArenaDefs/" 2>/dev/null | wc -l
ls "$OUT/Environment/PostProcess/" 2>/dev/null | wc -l
du -sh "$OUT/Environment/ArenaDefs" "$OUT/Environment/PostProcess" 2>/dev/null
df -h / | tail -1
