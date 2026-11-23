#!/bin/bash
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/2k26-extraction
xvfb-run -a blender -b --python render_arena_interior.py -- ~/workspace/bannon-2k26-models/converted/arena/fleetcenter_new__bakedfile01.glb ~/workspace/2k26-extraction/renders/fleetcenter_interior3.png > renders/fleetcenter_interior3.log 2>&1
echo "EXIT:$?" >> renders/fleetcenter_interior3.log
