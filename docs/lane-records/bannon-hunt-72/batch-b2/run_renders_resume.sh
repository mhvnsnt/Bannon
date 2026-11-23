#!/bin/bash
# Resume after the runtime restart killed run_renders.sh mid-stage-1.
# Stage 1 remainder: Trick front only (other 3 fronts exist).
# Stage 2: posed renders (all 4). Stage 3: pose tests (all 4).
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/bannon-hunt-72/batch-b2 || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
mkdir -p /tmp/b2_trick_only
ln -sf $PWD/converted-textured/trick_williams_rr26.glb /tmp/b2_trick_only/
echo "=== STAGE 1b Trick front ==="
xvfb-run -a $BL -b --python tools264/render_fixed.py -- /tmp/b2_trick_only $PWD/renders
echo "=== STAGE 2 posed renders ==="
xvfb-run -a $BL -b --python render_posed.py -- $PWD/converted-textured $PWD/renders
echo "=== STAGE 3 pose tests ==="
for g in converted-textured/*.glb; do
  n=$(basename "$g" .glb)
  xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/$g" "$PWD/renders/pose_${n}" 2>&1 | grep -E "POSE TEST|POSE RESULT|POSE BONES|BONE NAMES|ARMATURE|RENDERED"
done
echo "=== ALL RENDER STAGES DONE ==="
