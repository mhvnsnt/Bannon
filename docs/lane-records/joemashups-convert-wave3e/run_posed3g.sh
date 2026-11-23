#!/bin/bash
# Wave 3e posed re-render with the wave-3g method (gentle proximal-joint
# rotations) + numeric pose tests. Replaces the naive J_Elbow_L/J_Knee_L
# 90deg renders (moved to renders/naive-pose-bad/) which exploded in the
# Y-down 2K frame.
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/joemashups-convert-wave3e || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
echo "=== POSED 3G-METHOD $(date) ===" > render_posed3g.log
xvfb-run -a $BL -b --python render_posed3g.py -- $PWD/converted-textured $PWD/renders >> render_posed3g.log 2>&1
echo "posed exit=$?" >> render_posed3g.log
echo "=== POSE TESTS $(date) ===" > pose_test.log
for g in converted-textured/*.glb; do
  n=$(basename "$g" .glb)
  echo "--- pose_test $n ---" >> pose_test.log
  xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/$g" "$PWD/renders/pose_${n}" >> pose_test.log 2>&1
  echo "pose_test $n exit=$?" >> pose_test.log
done
echo "ALL POSED DONE $(date)" >> pose_test.log
