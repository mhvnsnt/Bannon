#!/bin/bash
# Run Blender export batches sequentially, logging CALIB + counts per batch.
# Usage: run_export_batches.sh <tag> <jobfile1> [jobfile2 ...]
#   tag: e.g. vpw2-bank, koc2-bank — used for the log filename.
# Each batch: run_export.sh export_preview.py -- --glb ... --job <jf> --outdir intermediates/
# Logs: logs/export-<tag>.log (full) + logs/export-<tag>-summary.log (CALIB + DONE lines).
set -u
cd ~/workspace/preview-clips
TAG="$1"; shift
LOG="logs/export-${TAG}.log"
SUM="logs/export-${TAG}-summary.log"
: > "$LOG"; : > "$SUM"
GLB=~/workspace/moveset-creator-features/app/models/BANNON_repaired.glb
i=0
for JF in "$@"; do
  i=$((i+1))
  echo "=== batch $i: $JF $(date +%H:%M:%S) ===" | tee -a "$SUM"
  ./export/run_export.sh export/export_preview.py -- --glb "$GLB" --job "$JF" --outdir ~/workspace/preview-clips/intermediates/ >> "$LOG" 2>&1
  rc=$?
  grep -E "CALIB q_clip|EXPORT DONE" "$LOG" | tail -2 | tee -a "$SUM"
  echo "batch $i exit: $rc" | tee -a "$SUM"
  # update the progress checkpoint (best-effort)
  python3 - "$TAG" "$i" "$rc" <<'EOF' 2>/dev/null || true
import json, sys, datetime
tag, batch, rc = sys.argv[1], int(sys.argv[2]), int(sys.argv[3])
p = 'logs/batch-progress.json'
try:
    d = json.load(open(p))
except Exception:
    d = {}
d.setdefault('exports', {})[tag] = {
    'batches_done': batch, 'last_rc': rc,
    'updated': datetime.datetime.now().isoformat(timespec='seconds')}
json.dump(d, open(p, 'w'), indent=1)
EOF
done
echo "ALL EXPORT BATCHES DONE ($TAG): $i batches" | tee -a "$SUM"
