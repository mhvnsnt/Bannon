#!/bin/bash
# Wave 3h renders after the SKIN REPAIR (2026-11-21 ~15:30 EST).
# Posed renders + pose tests only for the 3 repaired .pac GLBs.
# Front renders are NOT re-run: bind pose is weight-independent
# (LBS with identity transforms = rest position whatever the weights),
# so the look-checked fronts are still valid.
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/joemashups-convert-wave3h || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
echo "=== SKIN-REPAIR posed renders (3) ==="
xvfb-run -a $BL -b --python render_posed.py -- $PWD/renders_pafix $PWD/renders
echo "=== SKIN-REPAIR pose tests (3) ==="
for g in renders_pafix/*.glb; do
  n=$(basename "$g" .glb)
  xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/$g" "$PWD/renders/pose_${n}" 2>&1 | grep -E "POSE TEST|POSE RESULT|POSE BONES|BONE NAMES|ARMATURE|RENDERED"
done
echo "=== SKIN-REPAIR RENDERS DONE ==="
