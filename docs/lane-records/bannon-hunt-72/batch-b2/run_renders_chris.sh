#!/bin/bash
# Re-render Chris Bey only (grafted head + Plane removed).
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/bannon-hunt-72/batch-b2 || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
mkdir -p /tmp/b2_chris_only
ln -sf $PWD/converted-textured/chris_bey_default.glb /tmp/b2_chris_only/
echo "=== Chris front ==="
xvfb-run -a $BL -b --python tools264/render_fixed.py -- /tmp/b2_chris_only $PWD/renders
echo "=== Chris posed ==="
xvfb-run -a $BL -b --python render_posed.py -- /tmp/b2_chris_only $PWD/renders
echo "=== Chris pose test ==="
xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/converted-textured/chris_bey_default.glb" "$PWD/renders/pose_chris_bey_default" 2>&1 | grep -E "POSE TEST|POSE RESULT|POSE BONES|ARMATURE|RENDERED"
echo "=== CHRIS RE-RENDER DONE ==="
