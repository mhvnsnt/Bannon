#!/bin/bash
# Batch 2: finishers (STF chained, Emerald Flowsion) + composer smoke test.
# Run AFTER batch_proof.sh completes (reuses its /tmp frames for the smoke test).
# Outputs to /tmp/sbs_out (workspace quota); copy to workspace if space allows.
set -u
cd ~/workspace/koc2-vpw2-moveside/anim-side-by-side
V=vpw2-clips
P() { echo "===== $1 ====="; }
P "VPW2 chono STF (chained base+loop+finish_submit)"
python3 work/compose.py --keep-frames --single --move "STF" --wrestler "Chono (VPW2)" \
  --left work/chained/stf_full__P1.json --left-recv work/chained/stf_full__P2.json \
  --out /tmp/sbs_out/vpw2/chono-stf || echo "FAILED chono-stf"
P "VPW2 misawa emerald flowsion"
python3 work/compose.py --keep-frames --single --move "Emerald Flowsion" --wrestler "Misawa (VPW2)" \
  --left $V/misawa/emerald_flowsion__base__P1.json --left-recv $V/misawa/emerald_flowsion__base__P2.json \
  --out /tmp/sbs_out/vpw2/misawa-emerald-flowsion || echo "FAILED misawa-emerald"
P "COMPOSER SMOKE TEST: VPW2 German (WEAK) vs AKI Rolling Germans"
mkdir -p /tmp/sbs_frames/sbs-test-german
ln -sfn /tmp/sbs_frames/chono-german-suplex/left /tmp/sbs_frames/sbs-test-german/left
ln -sfn /tmp/sbs_frames/aki-rolling-germans/left /tmp/sbs_frames/sbs-test-german/right
python3 work/compose.py --skip-render --keep-frames \
  --move "German Suplex - COMPOSER TEST" --wrestler "" \
  --left $V/chono/german_suplex__base__P1.json \
  --right ~/workspace/bannon-verify-and-complete/lanes/side-by-side-viewer/work/aki_clips/AKI_ROLLING_GERMANS_REPEAT.json \
  --left-label "VPW2 German - KNOWN WEAK" --right-label "AKI Rolling Germans" \
  --out /tmp/sbs_out/proof/sbs-test-german || echo "FAILED sbs-test"
echo "===== BATCH 2 DONE ====="
mkdir -p renders/proof renders/vpw2
cp /tmp/sbs_out/vpw2/chono-stf.mp4 /tmp/sbs_out/vpw2/chono-stf.gif renders/vpw2/ 2>/dev/null
cp /tmp/sbs_out/vpw2/misawa-emerald-flowsion.mp4 /tmp/sbs_out/vpw2/misawa-emerald-flowsion.gif renders/vpw2/ 2>/dev/null
cp /tmp/sbs_out/proof/sbs-test-german.mp4 /tmp/sbs_out/proof/sbs-test-german.gif renders/proof/ 2>/dev/null
echo COPIED-TO-WORKSPACE-IF-SPACE
ls -la /tmp/sbs_out/vpw2/ /tmp/sbs_out/proof/ | grep -E '\.(mp4|gif)$'
