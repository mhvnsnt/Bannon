#!/bin/bash
# run_renders.sh — head close-up + front + seated renders of C_00_head_textured.glb
# Detached via nohup (VM is shared with several other lanes' Blender jobs).
cd ~/workspace/bannon-crowd-faces
mkdir -p /tmp/xdg-runtime renders
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
B=$HOME/workspace/bin/blender-4.0.2-linux-x64/blender
echo "=== closeup $(date -u +%H:%M:%S) ==="
xvfb-run -a $B -b --python render_head_closeup.py -- C_00_head_textured.glb renders/C_00_head_closeup.png 2>&1 | grep -E "rendered|Error|DONE"
echo "=== front $(date -u +%H:%M:%S) ==="
xvfb-run -a $B -b --python ~/workspace/bannon-2k-arena-program/crowd/work/render_c00.py -- C_00_head_textured.glb renders/C_00_head front 2>&1 | grep -E "rendered|Error|DONE"
echo "=== seated $(date -u +%H:%M:%S) ==="
xvfb-run -a $B -b --python ~/workspace/bannon-2k-arena-program/crowd/work/pose_c00.py -- C_00_head_textured.glb renders/C_00_head 2>&1 | grep -E "rendered|Error|DONE"
echo "ALL_RENDERS_DONE $(date -u +%H:%M:%S)"
ls -la renders/
