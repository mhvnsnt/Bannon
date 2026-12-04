#!/bin/bash
# run_front_seated.sh — front + seated renders of the FINAL C_00 GLB
# (close-up already verified). Semicolons, not &&: one failure must not
# abort the other phase (the && chain killed the earlier run mid-front).
cd ~/workspace/bannon-crowd-faces
mkdir -p /tmp/xdg-runtime renders
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
B=$HOME/workspace/bin/blender-4.0.2-linux-x64/blender
echo "=== front $(date -u +%H:%M:%S) ==="
xvfb-run -a $B -b --python ~/workspace/bannon-2k-arena-program/crowd/work/render_c00.py -- C_00_head_textured.glb renders/C_00_head front 2>&1 | grep -E "rendered|Error|DONE"
echo "=== seated $(date -u +%H:%M:%S) ==="
xvfb-run -a $B -b --python ~/workspace/bannon-2k-arena-program/crowd/work/pose_c00.py -- C_00_head_textured.glb renders/C_00_head 2>&1 | grep -E "rendered|Error|DONE"
echo "FRONT_SEATED_DONE $(date -u +%H:%M:%S)"
ls -la renders/
