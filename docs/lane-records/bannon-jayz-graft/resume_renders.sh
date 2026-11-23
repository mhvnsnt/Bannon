#!/bin/bash
# Resumable render loop: one Blender call per view, skips views already done.
cd ~/workspace/bannon-jayz-graft || exit 1
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
for v in front back closeup posed; do
  case $v in
    front) f=renders/kray_z_front.png;;
    back) f=renders/kray_z_back.png;;
    closeup) f=renders/kray_z_head_closeup.png;;
    posed) f=renders/kray_z_posed.png;;
  esac
  if [ -s "$f" ]; then echo "SKIP $v (exists)"; continue; fi
  echo "===== RENDER $v $(date +%H:%M:%S) ====="
  xvfb-run -a $BL -b --python render_one.py -- $v 2>&1 | grep -E "rendered|POSE|DONE|Error|error"
done
echo "===== ALL RENDERS DONE $(date +%H:%M:%S) ====="
ls -la renders/
