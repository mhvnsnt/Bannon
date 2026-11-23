#!/bin/bash
# batch_resume2.sh — resume the proof batch AFTER the nohup batch died.
# Changes vs batch_resume.sh (lessons from the 2026-11-20 deaths):
#  1. Outputs go DIRECTLY to renders/ (workspace) — finished videos never sit
#     only in /tmp (wiped twice 2026-11-20); no watcher process needed.
#  2. Resumable: each move is skipped when its mp4+gif already exist in
#     renders/ with nonzero size. Re-running this script is always safe.
#  3. Launch via the runtime-managed background exec (muse.exec background),
#     NOT nohup: both nohup children (batch pid 37542 + watcher pid 38937)
#     were silently killed ~16:38-16:44 UTC with no OOM trace.
# Run from ~/workspace/koc2-vpw2-moveside/anim-side-by-side/
set -u
cd ~/workspace/koc2-vpw2-moveside/anim-side-by-side
V=vpw2-clips
AKI=~/workspace/bannon-verify-and-complete/lanes/side-by-side-viewer/work/aki_clips

# run_move <out-base> <compose args...>: skip when mp4+gif already exist.
run_move() {
  local out="$1"; shift
  if [ -s "$out.mp4" ] && [ -s "$out.gif" ]; then
    echo "SKIP (already done): $out"
    return 0
  fi
  echo "===== $out ====="; date
  python3 work/compose.py --keep-frames --single "$@" --out "$out" \
    || echo "FAILED $out"
}

run_move renders/vpw2/chono-german-suplex --move "German Suplex" --wrestler "Chono (VPW2)" \
  --left $V/chono/german_suplex__base__P1.json --left-recv $V/chono/german_suplex__base__P2.json
run_move renders/vpw2/chono-powerbomb-pin --move "Powerbomb Pin" --wrestler "Chono (VPW2)" \
  --left $V/chono/powerbomb_pin__base__P1.json --left-recv $V/chono/powerbomb_pin__base__P2.json
run_move renders/vpw2/chono-bodyslam --move "Bodyslam" --wrestler "Chono (VPW2)" \
  --left $V/chono/bodyslam__base__P1.json --left-recv $V/chono/bodyslam__base__P2.json
run_move renders/vpw2/chono-camel-clutch --move "Camel Clutch" --wrestler "Chono (VPW2)" \
  --no-align --left work/chained/camel_clutch_full__P1.json --left-recv work/chained/camel_clutch_full__P2.json
run_move renders/vpw2/misawa-tiger-driver --move "Tiger Driver" --wrestler "Misawa (VPW2)" \
  --left $V/misawa/tiger_driver__base__P1.json --left-recv $V/misawa/tiger_driver__base__P2.json
run_move renders/vpw2/misawa-frog-splash --move "Frog Splash" --wrestler "Misawa (VPW2)" \
  --left work/chained/frog_splash_full__P1.json
run_move renders/vpw2/tenzan-mountain-bomb --move "Mountain Bomb" --wrestler "Tenzan (VPW2)" \
  --left $V/tenzan/mountain_bomb__base__P1.json --left-recv $V/tenzan/mountain_bomb__base__P2.json
run_move renders/vpw2/kobashi-powerbomb --move "Powerbomb" --wrestler "Kobashi (VPW2)" \
  --left $V/kobashi/powerbomb__base__P1.json --left-recv $V/kobashi/powerbomb__base__P2.json
echo "===== BATCH 1 DONE ====="
run_move renders/vpw2/chono-stf --move "STF" --wrestler "Chono (VPW2)" \
  --left work/chained/stf_full__P1.json --left-recv work/chained/stf_full__P2.json
run_move renders/vpw2/misawa-emerald-flowsion --move "Emerald Flowsion" --wrestler "Misawa (VPW2)" \
  --left $V/misawa/emerald_flowsion__base__P1.json --left-recv $V/misawa/emerald_flowsion__base__P2.json
echo "===== BATCH 2 RENDERS DONE ====="
# Composer smoke test (needs the kept /tmp frames from batch 1; skip if wiped)
if [ -s renders/proof/sbs-test-german.mp4 ] && [ -s renders/proof/sbs-test-german.gif ]; then
  echo "SKIP (already done): renders/proof/sbs-test-german"
elif [ -d /tmp/sbs_frames/chono-german-suplex/left ] && [ -d /tmp/sbs_frames/aki-rolling-germans/left ] \
     && [ "$(ls /tmp/sbs_frames/chono-german-suplex/left/f_*.jpg 2>/dev/null | wc -l)" -gt 0 ] \
     && [ "$(ls /tmp/sbs_frames/aki-rolling-germans/left/f_*.jpg 2>/dev/null | wc -l)" -gt 0 ]; then
  echo "===== COMPOSER SMOKE TEST: VPW2 German (WEAK) vs AKI Rolling Germans ====="; date
  mkdir -p /tmp/sbs_frames/sbs-test-german
  ln -sfn /tmp/sbs_frames/chono-german-suplex/left /tmp/sbs_frames/sbs-test-german/left
  ln -sfn /tmp/sbs_frames/aki-rolling-germans/left /tmp/sbs_frames/sbs-test-german/right
  python3 work/compose.py --skip-render --keep-frames \
    --move "German Suplex - COMPOSER TEST" --wrestler "" \
    --left $V/chono/german_suplex__base__P1.json \
    --right "$AKI/AKI_ROLLING_GERMANS_REPEAT.json" \
    --left-label "VPW2 German - KNOWN WEAK" --right-label "AKI Rolling Germans" \
    --out renders/proof/sbs-test-german || echo "FAILED sbs-test"
else
  echo "SKIP smoke test: /tmp frames wiped (re-render chono-german + aki-germans first)"
fi
echo "===== ALL DONE ====="
ls -la renders/proof/ renders/vpw2/
