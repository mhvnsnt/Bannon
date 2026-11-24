#!/bin/bash
# Sequential Blender export batches (pins lane). Resume-safe: the
# exporter skips intermediates that already exist.
cd /home/hatch/workspace/preview-clips
GLB=/home/hatch/workspace/moveset-creator-features/app/models/BANNON_repaired.glb
for b in 1 2 3 4; do
  echo "===== BATCH $b $(date +%H:%M:%S) ====="
  ./export/run_export.sh export/export_preview.py -- --glb "$GLB" \
    --job "pins/export-jobs-b$b.json" --outdir pins/intermediates 2>&1 | \
    grep -E "CALIB|PROGRESS|EXPORT DONE|FAIL|Error|Traceback"
done
echo "ALL BATCHES DONE $(date +%H:%M:%S)"
