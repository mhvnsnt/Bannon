#!/bin/bash
# batch_koc2_real.sh — Nakamura's 6 KoC2 moves on his REAL KoC2 model.
# Attacker = work/koc2-model/nakamura.glb; receiver = generic BANNON body.
# Same clips, framing, camera and per-move offsets as the motion lane's
# generic-body batch (work/batch_nakamura.sh), so the two sets compare
# directly. Resumable per-move (skip-if-done) AND per-frame (the driver's
# valid_jpeg check) — VM reboots/runtime restarts cost only the
# in-flight frame. Run from ~/workspace/nakamura-side-by-side/
# via the runtime-managed background exec, NOT nohup.
set -u
cd ~/workspace/nakamura-side-by-side
# EGL fallback: VM reboots wipe /usr/lib/.../libEGL.so.1 (Blender dlopens it
# at render time). If the system lib is gone, use the cached debs extracted
# to work/koc2-video/egl-extract/ (libegl1 + libegl-mesa0 + mesa libs,
# extracted with dpkg-deb -x — needs no dpkg lock, survives reboots).
if [ ! -e /usr/lib/x86_64-linux-gnu/libEGL.so.1 ]; then
  EGL_EXTRACT="$PWD/work/koc2-video/egl-extract/usr/lib/x86_64-linux-gnu"
  EGL_VENDOR="$PWD/work/koc2-video/egl-extract/usr/share/glvnd/egl_vendor.d"
  if [ -e "$EGL_EXTRACT/libEGL.so.1" ]; then
    export LD_LIBRARY_PATH="$EGL_EXTRACT${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}"
    export __EGL_VENDOR_LIBRARY_DIRS="$EGL_VENDOR"
    echo "EGL: using extracted libs ($EGL_EXTRACT)"
  else
    echo "EGL: WARNING — no system libEGL and no extracted copy; renders will fail"
  fi
fi
K=work/chained
mkdir -p renders/koc2-real work/frames-koc2-real

run_move() {
  local out="$1"; shift
  if [ -s "$out.mp4" ] && [ -s "$out.gif" ]; then
    echo "SKIP (already done): $out"
    return 0
  fi
  echo "===== $out ====="; date
  python3 work/koc2-video/compose_nakamura.py --keep-frames --single --no-align \
    --frames-root work/frames-koc2-real "$@" \
    --out "$out" || echo "FAILED $out"
}

# Quick wins first, longest last (same order as the generic batch).
run_move renders/koc2-real/nakamura-dropkick --move "Dropkick" --wrestler "Nakamura (KoC2 real)" \
  --left $K/dropkick__full__P1.json --left-recv $K/dropkick__full__P2.json
run_move renders/koc2-real/nakamura-german-suplex-whip --move "German Suplex Whip" --wrestler "Nakamura (KoC2 real)" \
  --recv-offset 0.20 --left $K/german_suplex_whip__full__P1.json --left-recv $K/german_suplex_whip__full__P2.json
run_move renders/koc2-real/nakamura-masterpiece-german-hold --move "Masterpiece German Hold" --wrestler "Nakamura (KoC2 real)" \
  --recv-offset 0.20 --left $K/masterpiece_german_hold__full__P1.json --left-recv $K/masterpiece_german_hold__full__P2.json
run_move renders/koc2-real/nakamura-shining-triangle --move "Shining Triangle" --wrestler "Nakamura (KoC2 real)" \
  --recv-offset 0.10 --left $K/shining_triangle__full__P1.json --left-recv $K/shining_triangle__full__P2.json
run_move renders/koc2-real/nakamura-back-roll-necklock --move "Back Roll Necklock" --wrestler "Nakamura (KoC2 real)" \
  --recv-offset 0.20 --left $K/back_roll_necklock__full__P1.json --left-recv $K/back_roll_necklock__full__P2.json
run_move renders/koc2-real/nakamura-cross-armbar --move "Cross Armbar" --wrestler "Nakamura (KoC2 real)" \
  --recv-offset 0.15 --left $K/cross_armbar__full__P1.json --left-recv $K/cross_armbar__full__P2.json
echo "===== KOC2-REAL BATCH DONE ====="
ls -la renders/koc2-real/
