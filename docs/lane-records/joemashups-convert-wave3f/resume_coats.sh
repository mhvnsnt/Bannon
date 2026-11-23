#!/bin/bash
cd ~/workspace/joemashups-convert-wave3f || exit 1
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
xvfb-run -a $BL -b --python render_front_only.py -- jboy/render-coats-resume renders-edge-coats 2>&1 | grep -E "rendered|DONE|FAILED|NO MESHES"
echo "===== COATS RESUME DONE $(date +%H:%M:%S) ====="
ls renders-edge-coats/ | wc -l
