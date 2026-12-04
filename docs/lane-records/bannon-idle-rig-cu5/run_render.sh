#!/bin/bash
cd /home/hatch/workspace/bannon-idle-rig-cu5 || exit 1
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
xvfb-run -a blender -b --python tools/render_idle.py -- rigged/ renders/ idle_pose.json
echo "RENDER EXIT: $?"
