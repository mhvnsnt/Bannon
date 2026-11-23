#!/bin/bash
# Wave 3h PA-fix renders, RESUME 2: the 2026-11-21 ~14:25 EST runtime
# restart killed the pafix batch mid-Stage-2 (first posed render).
# Stage 1 fronts (3) are DONE. This runs Stage 2 posed (3) + Stage 3
# pose tests (3) for the re-merged .pac GLBs only.
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/joemashups-convert-wave3h || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
echo "=== PA-FIX STAGE 2 posed renders (3) ==="
xvfb-run -a $BL -b --python render_posed.py -- $PWD/renders_pafix $PWD/renders
echo "=== PA-FIX STAGE 3 pose tests (3) ==="
for g in renders_pafix/*.glb; do
  n=$(basename "$g" .glb)
  xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/$g" "$PWD/renders/pose_${n}" 2>&1 | grep -E "POSE TEST|POSE RESULT|POSE BONES|BONE NAMES|ARMATURE|RENDERED"
done
echo "=== PA-FIX RENDERS DONE ==="
