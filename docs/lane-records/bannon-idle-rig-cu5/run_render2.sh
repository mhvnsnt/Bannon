#!/bin/bash
cd /home/hatch/workspace/bannon-idle-rig-cu5 || exit 1
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
BLENDER=$HOME/workspace/bin/blender-4.0.2-linux-x64/blender
xvfb-run -a $BLENDER -b --python tools/render_idle.py -- rigged_remaining/ renders/ idle_pose.json
echo "RENDER EXIT: $?"
