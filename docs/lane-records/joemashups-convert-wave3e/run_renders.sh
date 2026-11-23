#!/bin/bash
cd ~/workspace/joemashups-convert-wave3e
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
echo "=== FRONT BATCH $(date) ===" > render_front2.log
xvfb-run -a $BL -b --python render_fixed.py -- $PWD/converted-textured $PWD/renders >> render_front2.log 2>&1
echo "front exit=$?" >> render_front2.log
echo "=== POSED $(date) ===" > render_posed.log
for f in converted-textured/*.glb; do
  n=$(basename $f .glb)
  echo "--- posed $n $(date) ---" >> render_posed.log
  xvfb-run -a $BL -b --python render_posed.py -- $PWD/$f $PWD/renders/${n}_posed.png >> render_posed.log 2>&1
  echo "posed $n exit=$?" >> render_posed.log
done
echo "ALL RENDERS DONE $(date)" >> render_posed.log
