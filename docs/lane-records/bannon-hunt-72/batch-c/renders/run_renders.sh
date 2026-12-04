#!/bin/bash
# Detached render runner (front-missing, then posed-all). Re-run safe:
# input dirs contain only not-yet-rendered GLBs; rebuild them before relaunch.
cd ~/workspace/bannon-hunt-72/batch-c
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
BL=~/workspace/.blender-libs/bin/blender
xvfb-run -a $BL -b --python convert-mcd/render_fixed.py -- renders/in_front_missing renders/front > renders/front2.log 2>&1
echo "FRONT2 RC=$?" >> renders/front2.log
xvfb-run -a $BL -b --python convert-mcd/render_posed.py -- renders/in renders/posed > renders/posed.log 2>&1
echo "POSED RC=$?" >> renders/posed.log
echo "ALL RENDERS DONE $(date)" >> renders/posed.log
