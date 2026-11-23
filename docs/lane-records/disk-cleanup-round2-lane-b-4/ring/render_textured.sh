#!/bin/bash
# Render the textured ring-kit GLBs for look-checking (Blender 4.0 EEVEE).
# Run detached: nohup bash render_textured.sh > render_textured.log 2>&1 &
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
unset WAYLAND_DISPLAY
cd ~/workspace/bannon-2k-arena-program/ring
for g in barricade_modern_led__bakedfile01 led_apron__bakedfile01 led_corner_post__bakedfile01 titantron__bakedfile01 floor__bakedfile01 apron01__bakedfile01 ring_mat__bakedfile01 rope__bakedfile01 corner_post__bakedfile01 turnbuckle_cover__bakedfile01 floor_mattress__bakedfile01; do
  echo "== $g $(date +%H:%M:%S)"
  timeout 600 xvfb-run -a blender -b --python ~/workspace/bannon-2k26-models/tools/render_glb.py -- converted-textured/arena/$g.glb renders/$g.png front 2>&1 | grep -E "imported|size=|rendered|Error" | head -5
done
echo "ALL DONE $(date +%H:%M:%S)"
