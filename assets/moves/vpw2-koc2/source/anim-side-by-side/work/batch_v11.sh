#!/bin/bash
# batch_v11.sh — re-render the 10 VPW2 proof singles from the v1.1 clips
# (converter vpw2_to_bannon_v11.py: pelvis pitch+roll from pivot channels,
# stance-crouch spine base, Euler-flip repair; all 6 gates PASS).
# Outputs to renders/vpw2-v11/ (v1 renders in renders/vpw2/ stay for
# comparison); frames to /tmp/sbs_frames_v11/ (no collision with v1).
# Resumable: skips mp4+gif pairs that already exist. Launch via the
# runtime-managed background exec, NOT nohup.
# Run from ~/workspace/koc2-vpw2-moveside/anim-side-by-side/
set -u
cd ~/workspace/koc2-vpw2-moveside/anim-side-by-side
V=vpw2-clips-v11
CH=work/chained_v11

run_move() {
  local out="$1"; shift
  if [ -s "$out.mp4" ] && [ -s "$out.gif" ]; then
    echo "SKIP (already done): $out"
    return 0
  fi
  echo "===== $out ====="; date
  python3 work/compose.py --keep-frames --single --frames-root /tmp/sbs_frames_v11 "$@" --out "$out" \
    || echo "FAILED $out"
}

run_move renders/vpw2-v11/chono-german-suplex --move "German Suplex" --wrestler "Chono (VPW2)" \
  --left $V/chono/german_suplex__base__P1.json --left-recv $V/chono/german_suplex__base__P2.json
run_move renders/vpw2-v11/chono-powerbomb-pin --move "Powerbomb Pin" --wrestler "Chono (VPW2)" \
  --left $V/chono/powerbomb_pin__base__P1.json --left-recv $V/chono/powerbomb_pin__base__P2.json
run_move renders/vpw2-v11/chono-bodyslam --move "Bodyslam" --wrestler "Chono (VPW2)" \
  --left $V/chono/bodyslam__base__P1.json --left-recv $V/chono/bodyslam__base__P2.json
run_move renders/vpw2-v11/chono-camel-clutch --move "Camel Clutch" --wrestler "Chono (VPW2)" \
  --no-align --left $CH/camel_clutch_full__P1.json --left-recv $CH/camel_clutch_full__P2.json
run_move renders/vpw2-v11/misawa-tiger-driver --move "Tiger Driver" --wrestler "Misawa (VPW2)" \
  --left $V/misawa/tiger_driver__base__P1.json --left-recv $V/misawa/tiger_driver__base__P2.json
run_move renders/vpw2-v11/misawa-frog-splash --move "Frog Splash" --wrestler "Misawa (VPW2)" \
  --left $CH/frog_splash_full__P1.json
run_move renders/vpw2-v11/tenzan-mountain-bomb --move "Mountain Bomb" --wrestler "Tenzan (VPW2)" \
  --left $V/tenzan/mountain_bomb__base__P1.json --left-recv $V/tenzan/mountain_bomb__base__P2.json
run_move renders/vpw2-v11/kobashi-powerbomb --move "Powerbomb" --wrestler "Kobashi (VPW2)" \
  --no-align --left $V/kobashi/powerbomb__base__P1.json --left-recv $V/kobashi/powerbomb__base__P2.json
# NOTE: --no-align for kobashi (2026-11-20): impact alignment shifts the
# receiver -21f (P1 "impact" 12 is the lift crouch, P2 impact 33 is the
# spike -- different events), so the render starts mid-move with the
# receiver already inverted. The pair is phase-locked (one 45f move).
echo "===== BATCH V11-1 DONE ====="
run_move renders/vpw2-v11/chono-stf --move "STF" --wrestler "Chono (VPW2)" \
  --left $CH/stf_full__P1.json --left-recv $CH/stf_full__P2.json
run_move renders/vpw2-v11/misawa-emerald-flowsion --move "Emerald Flowsion" --wrestler "Misawa (VPW2)" \
  --left $V/misawa/emerald_flowsion__base__P1.json --left-recv $V/misawa/emerald_flowsion__base__P2.json
echo "===== BATCH V11 DONE ====="
ls -la renders/vpw2-v11/
