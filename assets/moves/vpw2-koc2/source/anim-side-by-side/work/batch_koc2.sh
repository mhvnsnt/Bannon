#!/bin/bash
# batch_koc2.sh — KoC2 proof singles (10 moves) -> renders/koc2/.
# Same resumable pattern as batch_resume2.sh: outputs DIRECTLY to renders/
# (workspace), each move skipped when its mp4+gif already exist.
# Launch via the runtime-managed background exec, NOT nohup.
# Run from ~/workspace/koc2-vpw2-moveside/anim-side-by-side/
# AFTER the VPW2 batch finishes (avoid CPU contention).
#
# KoC2-specific flags:
#  --no-align: KoC2 P1/P2 pairs are phase-locked by construction; impact
#    alignment would MISALIGN them (Tiger P1 impact f181 vs P2 f49).
#  --recv-offset: per-move, from the internal stick probe
#    (work/offset_probe.py, work/probe/*.png — INTERNAL ONLY):
#    throws 0.65 (lane default; receiver lands in front, drivers' heads at
#    the attacker's feet), german 0.20 (bridge pin must stack),
#    stf 0.10 / camel 0.15 (attacker kneels ON the receiver's back),
#    frog 0.35 (splash must LAND ON the receiver's torso — 0.65 misses).
set -u
cd ~/workspace/koc2-vpw2-moveside/anim-side-by-side
K=work/chained_koc2
mkdir -p renders/koc2

run_move() {
  local out="$1"; shift
  if [ -s "$out.mp4" ] && [ -s "$out.gif" ]; then
    echo "SKIP (already done): $out"
    return 0
  fi
  echo "===== $out ====="; date
  python3 work/compose.py --keep-frames --single --no-align \
    --frames-root /tmp/sbs_frames_koc2 "$@" \
    --out "$out" || echo "FAILED $out"
}

run_move renders/koc2/chono-german-suplex --move "German Suplex" --wrestler "Chono (KoC2)" \
  --recv-offset 0.20 --left $K/german_suplex__full__P1.json --left-recv $K/german_suplex__full__P2.json
run_move renders/koc2/chono-powerbomb-pin --move "Powerbomb Pin" --wrestler "Chono (KoC2)" \
  --left $K/powerbomb_pin__full__P1.json --left-recv $K/powerbomb_pin__full__P2.json
run_move renders/koc2/chono-bodyslam --move "Bodyslam" --wrestler "Chono (KoC2)" \
  --left $K/bodyslam__full__P1.json --left-recv $K/bodyslam__full__P2.json
run_move renders/koc2/chono-camel-clutch --move "Camel Clutch" --wrestler "Chono (KoC2)" \
  --recv-offset 0.15 --left $K/camel_clutch__full__P1.json --left-recv $K/camel_clutch__full__P2.json
run_move renders/koc2/misawa-tiger-driver --move "Tiger Driver" --wrestler "Misawa (KoC2)" \
  --left $K/tiger_driver__full__P1.json --left-recv $K/tiger_driver__full__P2.json
run_move renders/koc2/misawa-frog-splash --move "Frog Splash" --wrestler "Misawa (KoC2)" \
  --recv-offset 0.35 --left $K/frog_splash__full__P1.json --left-recv $K/frog_splash__full__P2.json
run_move renders/koc2/tenzan-mountain-bomb --move "Mountain Bomb" --wrestler "Tenzan (KoC2)" \
  --left $K/mountain_bomb__full__P1.json --left-recv $K/mountain_bomb__full__P2.json
run_move renders/koc2/kobashi-powerbomb --move "Powerbomb" --wrestler "Kobashi (KoC2)" \
  --left $K/powerbomb__full__P1.json --left-recv $K/powerbomb__full__P2.json
run_move renders/koc2/chono-stf --move "STF" --wrestler "Chono (KoC2)" \
  --recv-offset 0.10 --left $K/stf__full__P1.json --left-recv $K/stf__full__P2.json
run_move renders/koc2/misawa-emerald-flowsion --move "Emerald Flowsion" --wrestler "Misawa (KoC2)" \
  --left $K/emerald_flowsion__full__P1.json --left-recv $K/emerald_flowsion__full__P2.json
echo "===== KOC2 BATCH DONE ====="
ls -la renders/koc2/
