#!/bin/bash
# Batch-b2 renders — run detached (nohup) so tool timeouts can't kill it.
# Stage 1: front renders (Cycles). Stage 2: posed renders (Cycles).
# Stage 3: pose_test.py numeric (Workbench rest+posed + vertex movement).
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/bannon-hunt-72/batch-b2 || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
echo "=== STAGE 1 front renders ==="
xvfb-run -a $BL -b --python tools264/render_fixed.py -- $PWD/converted-textured $PWD/renders
echo "=== STAGE 2 posed renders ==="
xvfb-run -a $BL -b --python render_posed.py -- $PWD/converted-textured $PWD/renders
echo "=== STAGE 3 pose tests ==="
for g in converted-textured/*.glb; do
  n=$(basename "$g" .glb)
  xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/$g" "$PWD/renders/pose_${n}" 2>&1 | grep -E "POSE TEST|POSE RESULT|POSE BONES|BONE NAMES|ARMATURE|RENDERED"
done
echo "=== ALL RENDER STAGES DONE ==="
