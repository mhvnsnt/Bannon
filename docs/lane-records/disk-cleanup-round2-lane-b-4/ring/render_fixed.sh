#!/bin/bash
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
unset WAYLAND_DISPLAY
cd ~/workspace/bannon-2k-arena-program/ring
run(){ echo "== $1 $3 $(date +%H:%M:%S)" >> render_fixed.log
  timeout 1500 xvfb-run -a blender -b --python render_ring_glb.py -- converted-textured/arena/$1.glb renders2/$2.png $3 >> render_fixed.log 2>&1
  echo "exit=$? $(date +%H:%M:%S)" >> render_fixed.log; }
run ring_mat__bakedfile01 ring_mat full
run apron01__bakedfile01 apron01 full
run rope__bakedfile01 rope detail
run barricade_modern_led__bakedfile01 barricade full
run floor__bakedfile01 floor full
run floor__bakedfile01 floor_detail detail
run titantron__bakedfile01 titantron full
run floor_mattress__bakedfile01 floor_mattress full
run led_corner_post__bakedfile01 led_corner_post full
run turnbuckle_cover__bakedfile01 turnbuckle_cover full
echo "ALL DONE $(date +%H:%M:%S)" >> render_fixed.log
