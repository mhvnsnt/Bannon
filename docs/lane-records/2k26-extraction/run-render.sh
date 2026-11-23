#!/bin/bash
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/2k26-extraction
xvfb-run -a blender -b --python render_arena.py -- ~/workspace/bannon-2k26-models/converted/arena/fleetcenter_new__bakedfile01.glb ~/workspace/2k26-extraction/renders/fleetcenter_new.png > renders/fleetcenter_new.log 2>&1
echo "EXIT:$?" >> renders/fleetcenter_new.log
xvfb-run -a blender -b --python render_arena.py -- ~/workspace/bannon-2k26-models/converted/arena/floor__bakedfile01.glb ~/workspace/2k26-extraction/renders/floor.png > renders/floor.log 2>&1
echo "EXIT:$?" >> renders/floor.log
