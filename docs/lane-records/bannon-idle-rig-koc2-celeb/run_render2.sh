#!/bin/bash
# Re-render: 7 fixed KoC2 + trick (symlink dir, skips the 3 good celebs).
cd /home/hatch/workspace/bannon-idle-rig-koc2-celeb || exit 1
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
xvfb-run -a /home/hatch/workspace/bin/blender-4.0.2-linux-x64/blender -b --python tools/render_idle.py -- render_in/ renders/ idle_pose.json
echo "RENDER EXIT: $?"
