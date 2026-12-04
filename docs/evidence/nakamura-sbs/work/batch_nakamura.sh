#!/bin/bash
# batch_nakamura.sh — KoC2 Nakamura singles (6 moves) -> renders/.
# Same resumable pattern as the anim-side-by-side lane's batch_koc2.sh:
# outputs DIRECTLY to renders/ (workspace), each move skipped when its
# mp4+gif already exist. Launch via the runtime-managed background exec,
# NOT nohup (the lane lost two nohup batches to silent death).
# Run from ~/workspace/nakamura-side-by-side/
#
# KoC2-specific flags:
#  --no-align: KoC2 P1/P2 pairs are phase-locked by construction; impact
#    alignment would MISALIGN them.
#  --recv-offset: per-move, from the lane's internal stick probe:
#    throws 0.65 (default), german 0.20 (bridge pin must stack),
#    stf 0.10 (attacker kneels ON the receiver's back).
#    Shining Triangle uses 0.10 (STF precedent — attacker sits on the
#    downed receiver); German Whip uses 0.20 (German geometry — waistlock
#    from behind, receiver just in front); Back Roll Necklock 0.20
#    (close-contact mat roll); Cross Armbar 0.15 (Camel precedent —
#    attacker lies across the downed receiver).
#    Pass 2 (2026-11-20 ~14:30): Cross Armbar is now PAIRED (pass 1 had it
#    attacker-only — wrong move); Front Suplex swapped OUT for Back Roll
#    Necklock (Front Suplex 2 is a pick-up into a static standing clutch,
#    no throw — reads incomplete as a standalone render; it stays a spare
#    clip). Final 6: finisher + 3 signatures + 2 regulars.
# Frames go to work/frames/ (workspace, survives /tmp wipes) and are
# kept (--keep-frames) for eye-checks and cheap re-assembly.
set -u
cd ~/workspace/nakamura-side-by-side
K=work/chained
GLB=work/models/BANNON_repaired.glb
mkdir -p renders work/frames

run_move() {
  local out="$1"; shift
  if [ -s "$out.mp4" ] && [ -s "$out.gif" ]; then
    echo "SKIP (already done): $out"
    return 0
  fi
  echo "===== $out ====="; date
  python3 work/tools/compose.py --keep-frames --single --no-align \
    --glb "$GLB" --frames-root work/frames "$@" \
    --out "$out" || echo "FAILED $out"
}

# Quick wins first (validate the path end-to-end), longest last.
run_move renders/nakamura-dropkick --move "Dropkick" --wrestler "Nakamura (KoC2)" \
  --left $K/dropkick__full__P1.json --left-recv $K/dropkick__full__P2.json
run_move renders/nakamura-german-suplex-whip --move "German Suplex Whip" --wrestler "Nakamura (KoC2)" \
  --recv-offset 0.20 --left $K/german_suplex_whip__full__P1.json --left-recv $K/german_suplex_whip__full__P2.json
run_move renders/nakamura-masterpiece-german-hold --move "Masterpiece German Hold" --wrestler "Nakamura (KoC2)" \
  --recv-offset 0.20 --left $K/masterpiece_german_hold__full__P1.json --left-recv $K/masterpiece_german_hold__full__P2.json
run_move renders/nakamura-shining-triangle --move "Shining Triangle" --wrestler "Nakamura (KoC2)" \
  --recv-offset 0.10 --left $K/shining_triangle__full__P1.json --left-recv $K/shining_triangle__full__P2.json
run_move renders/nakamura-back-roll-necklock --move "Back Roll Necklock" --wrestler "Nakamura (KoC2)" \
  --recv-offset 0.20 --left $K/back_roll_necklock__full__P1.json --left-recv $K/back_roll_necklock__full__P2.json
run_move renders/nakamura-cross-armbar --move "Cross Armbar" --wrestler "Nakamura (KoC2)" \
  --recv-offset 0.15 --left $K/cross_armbar__full__P1.json --left-recv $K/cross_armbar__full__P2.json
echo "===== NAKAMURA BATCH DONE ====="
ls -la renders/
