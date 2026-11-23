#!/bin/bash
# Wave 3h re-renders after the JOINTS_1 merge fix (2026-11-21 ~14:00 EST).
# Re-renders front + posed + pose tests for the 3 re-merged .pac GLBs
# (Bernard's influences 5-8 were mis-skinned in the old merge; the PA
# GLBs crashed Blender outright). The 4 .mdl renders are untouched.
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/joemashups-convert-wave3h || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
mkdir -p renders_pafix
for n in locomotive_giant_bernard locomotive_prince_albert_2k18 locomotive_prince_albert_tna; do
  ln -sf "$PWD/converted-textured/$n.glb" "renders_pafix/$n.glb"
done
echo "=== PA-FIX STAGE 1 front renders (3) ==="
xvfb-run -a $BL -b --python tools/render_fixed.py -- $PWD/renders_pafix $PWD/renders
echo "=== PA-FIX STAGE 2 posed renders (3) ==="
xvfb-run -a $BL -b --python render_posed.py -- $PWD/renders_pafix $PWD/renders
echo "=== PA-FIX STAGE 3 pose tests (3) ==="
for g in renders_pafix/*.glb; do
  n=$(basename "$g" .glb)
  xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/$g" "$PWD/renders/pose_${n}" 2>&1 | grep -E "POSE TEST|POSE RESULT|POSE BONES|BONE NAMES|ARMATURE|RENDERED"
done
echo "=== PA-FIX RENDERS DONE ==="
