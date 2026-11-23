#!/bin/bash
# Wave 3e FINAL renders from the skin-fixed GLBs: front + posed (3g method)
# for Jeff Hardy + Lita (the two re-converted models), then numeric pose
# tests for all 6. The other four models' renders stand (GLBs byte-identical).
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/joemashups-convert-wave3e || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
mkdir -p render-final
ln -sf $PWD/converted-textured/jeff_hardy_default.glb render-final/
ln -sf $PWD/converted-textured/lita_default.glb render-final/
echo "=== FRONT FINAL $(date) ===" > render_front_final.log
xvfb-run -a $BL -b --python render_fixed.py -- $PWD/render-final $PWD/renders >> render_front_final.log 2>&1
echo "front exit=$?" >> render_front_final.log
echo "=== POSED FINAL $(date) ===" > render_posed3g_final.log
xvfb-run -a $BL -b --python render_posed3g.py -- $PWD/render-final $PWD/renders >> render_posed3g_final.log 2>&1
echo "posed exit=$?" >> render_posed3g_final.log
echo "=== POSE TESTS FINAL $(date) ===" > pose_test_final.log
for g in converted-textured/*.glb; do
  n=$(basename "$g" .glb)
  echo "--- pose_test $n ---" >> pose_test_final.log
  xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/$g" "$PWD/renders/pose_${n}" >> pose_test_final.log 2>&1
  echo "pose_test $n exit=$?" >> pose_test_final.log
done
echo "ALL FINAL RENDERS DONE $(date)" >> pose_test_final.log
