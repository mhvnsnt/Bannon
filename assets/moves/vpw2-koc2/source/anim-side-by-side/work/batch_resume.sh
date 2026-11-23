#!/bin/bash
# Resume batch (2026-11-20): batch_proof.sh items 2-9 + batch_proof2.sh.
# The AKI Rolling Germans proof (item 1) is ALREADY DONE + verified
# (/tmp/sbs_out/proof/aki-rolling-germans.mp4/.gif, frames kept in
# /tmp/sbs_frames/aki-rolling-germans/) — do not re-render it.
# Run from ~/workspace/koc2-vpw2-moveside/anim-side-by-side/
set -u
cd ~/workspace/koc2-vpw2-moveside/anim-side-by-side
V=vpw2-clips
P() { echo "===== $1 ====="; date; }
P "VPW2 chono german"
python3 work/compose.py --keep-frames --single --move "German Suplex" --wrestler "Chono (VPW2)" \
  --left $V/chono/german_suplex__base__P1.json --left-recv $V/chono/german_suplex__base__P2.json \
  --out /tmp/sbs_out/vpw2/chono-german-suplex || echo "FAILED chono-german"
P "VPW2 chono powerbomb pin"
python3 work/compose.py --keep-frames --single --move "Powerbomb Pin" --wrestler "Chono (VPW2)" \
  --left $V/chono/powerbomb_pin__base__P1.json --left-recv $V/chono/powerbomb_pin__base__P2.json \
  --out /tmp/sbs_out/vpw2/chono-powerbomb-pin || echo "FAILED chono-powerbomb"
P "VPW2 chono bodyslam"
python3 work/compose.py --keep-frames --single --move "Bodyslam" --wrestler "Chono (VPW2)" \
  --left $V/chono/bodyslam__base__P1.json --left-recv $V/chono/bodyslam__base__P2.json \
  --out /tmp/sbs_out/vpw2/chono-bodyslam || echo "FAILED chono-bodyslam"
P "VPW2 chono camel clutch (chained base+loop+finish_submit)"
python3 work/compose.py --keep-frames --single --move "Camel Clutch" --wrestler "Chono (VPW2)" \
  --left work/chained/camel_clutch_full__P1.json --left-recv work/chained/camel_clutch_full__P2.json \
  --out /tmp/sbs_out/vpw2/chono-camel-clutch || echo "FAILED chono-camel"
P "VPW2 misawa tiger driver"
python3 work/compose.py --keep-frames --single --move "Tiger Driver" --wrestler "Misawa (VPW2)" \
  --left $V/misawa/tiger_driver__base__P1.json --left-recv $V/misawa/tiger_driver__base__P2.json \
  --out /tmp/sbs_out/vpw2/misawa-tiger-driver || echo "FAILED misawa-tiger"
P "VPW2 misawa frog splash (attacker only - no P2 clip)"
python3 work/compose.py --keep-frames --single --move "Frog Splash" --wrestler "Misawa (VPW2)" \
  --left work/chained/frog_splash_full__P1.json \
  --out /tmp/sbs_out/vpw2/misawa-frog-splash || echo "FAILED misawa-frog"
P "VPW2 tenzan mountain bomb"
python3 work/compose.py --keep-frames --single --move "Mountain Bomb" --wrestler "Tenzan (VPW2)" \
  --left $V/tenzan/mountain_bomb__base__P1.json --left-recv $V/tenzan/mountain_bomb__base__P2.json \
  --out /tmp/sbs_out/vpw2/tenzan-mountain-bomb || echo "FAILED tenzan-mountain"
P "VPW2 kobashi powerbomb"
python3 work/compose.py --keep-frames --single --move "Powerbomb" --wrestler "Kobashi (VPW2)" \
  --left $V/kobashi/powerbomb__base__P1.json --left-recv $V/kobashi/powerbomb__base__P2.json \
  --out /tmp/sbs_out/vpw2/kobashi-powerbomb || echo "FAILED kobashi-powerbomb"
echo "===== BATCH 1 RESUME DONE ====="
bash work/batch_proof2.sh || echo "FAILED batch_proof2"
echo "===== ALL DONE ====="
mkdir -p renders/proof renders/vpw2
cp /tmp/sbs_out/proof/aki-rolling-germans.mp4 /tmp/sbs_out/proof/aki-rolling-germans.gif renders/proof/ 2>/dev/null
cp -r /tmp/sbs_out/vpw2/* renders/vpw2/ 2>/dev/null
cp /tmp/sbs_out/proof/sbs-test-german.mp4 /tmp/sbs_out/proof/sbs-test-german.gif renders/proof/ 2>/dev/null
echo COPIED-TO-WORKSPACE
ls -la renders/proof/ renders/vpw2/
