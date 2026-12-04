#!/bin/bash
# Wave 3f Edge renders: full 3-view on 11 defaults, front-only on 11 coats.
# (Edge '00 already has full look-checked renders from renders-edge00/.)
cd ~/workspace/joemashups-convert-wave3f || exit 1
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
echo "===== defaults 3-view $(date +%H:%M:%S) ====="
xvfb-run -a $BL -b --python render_wave3f.py -- jboy/render-defaults renders-edge-defaults 2>&1 | grep -E "rendered|DONE|FAILED|NO MESHES"
echo "===== coats front-only $(date +%H:%M:%S) ====="
xvfb-run -a $BL -b --python render_front_only.py -- jboy/render-coats renders-edge-coats 2>&1 | grep -E "rendered|DONE|FAILED|NO MESHES"
echo "===== EDGE RENDERS DONE $(date +%H:%M:%S) ====="
ls renders-edge-defaults/ renders-edge-coats/ | wc -l
