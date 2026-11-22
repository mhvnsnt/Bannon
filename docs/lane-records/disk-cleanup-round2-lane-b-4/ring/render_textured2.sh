#!/bin/bash
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
unset WAYLAND_DISPLAY
cd ~/workspace/bannon-2k-arena-program/ring
for g in rope__bakedfile01 corner_post__bakedfile01 turnbuckle_cover__bakedfile01 led_apron__bakedfile01 ring_mat__bakedfile01 apron01__bakedfile01 led_corner_post__bakedfile01 floor_mattress__bakedfile01 titantron__bakedfile01 floor__bakedfile01 barricade_modern_led__bakedfile01; do
  echo "== $g $(date +%H:%M:%S)" ; echo "== $g $(date +%H:%M:%S)" >> render_textured2.log
  timeout 1500 xvfb-run -a blender -b --python ~/workspace/bannon-2k26-models/tools/render_glb.py -- converted-textured/arena/$g.glb renders/$g.png front >> render_textured2.log 2>&1
  echo "exit=$? $(date +%H:%M:%S)" >> render_textured2.log
done
echo "ALL DONE $(date +%H:%M:%S)" >> render_textured2.log
