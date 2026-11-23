#!/bin/bash
# Batch-render the proof set (VPW2 side singles + AKI German proof sample).
# Run from ~/workspace/koc2-vpw2-moveside/anim-side-by-side/
set -u
cd ~/workspace/koc2-vpw2-moveside/anim-side-by-side
AKI=~/workspace/bannon-verify-and-complete/lanes/side-by-side-viewer/work/aki_clips
V=vpw2-clips
P() { echo "===== $1 ====="; }
P "AKI rolling germans (proof sample)"
python3 work/compose.py --keep-frames --single --move "Rolling Germans" --wrestler "AKI (No Mercy)" \
  --left "$AKI/AKI_ROLLING_GERMANS_REPEAT.json" --left-recv "$AKI/AKI_ROLLING_GERMANS_REPEAT__RECV.json" \
  --out /tmp/sbs_out/proof/aki-rolling-germans || echo "FAILED aki-rolling-germans"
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
echo "===== BATCH DONE ====="
mkdir -p renders/proof renders/vpw2; cp -r /tmp/sbs_out/proof/* renders/proof/ 2>/dev/null; cp -r /tmp/sbs_out/vpw2/* renders/vpw2/ 2>/dev/null; echo COPIED-TO-WORKSPACE-IF-SPACE; ls -la renders/proof/ renders/vpw2/ /tmp/sbs_out/proof/ /tmp/sbs_out/vpw2/ | grep -E '\.(mp4|gif)'
