#!/bin/bash
# Preview-clips landing driver — ROUND 2 copy (base OVERRIDDEN to muse/wrestling-arcade).
# Kit (read-only): ~/workspace/disk-cleanup-round2/lane-b-local/preview-clips-kit/
# State + logs live in THIS workdir, never in the kit.
# Target repo: mhvnsnt/Bannon, branch muse/preview-clips-bank, base muse/wrestling-arcade.
# Dest paths mirror the VM deploy layout: arcade/moveset/data/previews/*
#
# Usage: ./run.sh [start_batch] [end_batch]
#   ./run.sh        # all 13 batches, then create the PR
#   ./run.sh 5 8    # batches 5..8 only (no PR)
#
# Each batch: api_push.py --resume uploads blobs, builds the tree bottom-up,
# commits on the branch. The LAST batch (13) creates the PR. If a run dies
# mid-batch, re-run the same range — --resume skips already-uploaded blobs
# (blob state in state/).
set -u
WORK=~/workspace/landing-round2-2026-11-23/lane-clips
KIT=~/workspace/disk-cleanup-round2/lane-b-local/preview-clips-kit
cd "$WORK" || exit 1
mkdir -p "$WORK/state" "$WORK/logs"
START=${1:-1}; END=${2:-13}
API=~/workspace/disk-cleanup-round2/lane-b-local/push/api_push.py
BRANCH=muse/preview-clips-bank
BASE=muse/wrestling-arcade
for i in $(seq "$START" "$END"); do
  b=$(printf "%02d" "$i")
  echo "=== batch $i/$END ($(wc -l < "$KIT/batch-manifests/b$b.tsv") files) ==="
  if [ "$i" -eq 13 ]; then
    PRFLAGS=(--create-pr --pr-title "Preview clips bank: 4,831 files (1.43 GB)" --pr-body-file "$KIT/pr-body.md")
  else
    PRFLAGS=()
  fi
  python3 "$API" --repo mhvnsnt/Bannon --base "$BASE" --branch "$BRANCH" \
    --manifest "$KIT/batch-manifests/b$b.tsv" \
    --message "Preview clips bank batch $i/13" \
    --resume --state-file "$WORK/state/b$b-state.json" \
    --blob-state "$WORK/state/b$b-blobs.jsonl" "${PRFLAGS[@]}" \
    > "$WORK/logs/b$b.log" 2>&1
  rc=$?
  tail -4 "$WORK/logs/b$b.log"
  if [ $rc -ne 0 ]; then echo "BATCH $i FAILED (rc=$rc) — re-run ./run.sh $i $END"; exit $rc; fi
done
echo "ALL BATCHES DONE"
