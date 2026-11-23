#!/bin/bash
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
exec xvfb-run -a /home/hatch/workspace/bin/blender-4.0.2-linux-x64/blender -b --python tools/render_idle.py -- rigged_v2/ renders_v2/ idle_pose.json
