#!/bin/bash
# batch_sbs_extract.sh — compose SBS proof moves from EXISTING single mp4s.
# For each move: extract + title-paint both sides' frames from the single
# mp4s (work/extract_single_frames.py), then run sbs_proof.py --move.
# Resumable: sbs_proof.py skips moves whose mp4+gif already exist.
# Run from ~/workspace/koc2-vpw2-moveside/anim-side-by-side/
# NOTE: STF + Emerald Flowsion need their KoC2 singles first (batch_koc2.sh
# still rendering them) — they are NOT in this list.
set -u
cd ~/workspace/koc2-vpw2-moveside/anim-side-by-side

sbs_move() {
  local key="$1" vtag="$2" ktag="$3"
  if [ -s "renders/sbs/$key.mp4" ] && [ -s "renders/sbs/$key.gif" ]; then
    echo "SKIP (already done): renders/sbs/$key"
    return 0
  fi
  echo "===== SBS $key ====="; date
  python3 work/extract_single_frames.py \
    "renders/vpw2-v11/$vtag.mp4" "/tmp/sbs_frames_v11/$vtag/left" || \
    { echo "FAILED extract VPW2 $key"; return 1; }
  python3 work/extract_single_frames.py \
    "renders/koc2/$ktag.mp4" "/tmp/sbs_frames_koc2/$ktag/left" || \
    { echo "FAILED extract KoC2 $key"; return 1; }
  python3 work/sbs_proof.py --move "$key" || echo "FAILED sbs $key"
}

sbs_move powerbomb-pin chono-powerbomb-pin chono-powerbomb-pin
sbs_move bodyslam chono-bodyslam chono-bodyslam
sbs_move camel-clutch chono-camel-clutch chono-camel-clutch
sbs_move tiger-driver misawa-tiger-driver misawa-tiger-driver
sbs_move frog-splash misawa-frog-splash misawa-frog-splash
sbs_move mountain-bomb tenzan-mountain-bomb tenzan-mountain-bomb
sbs_move powerbomb kobashi-powerbomb kobashi-powerbomb
echo "===== SBS EXTRACT BATCH DONE ====="
ls -la renders/sbs/
