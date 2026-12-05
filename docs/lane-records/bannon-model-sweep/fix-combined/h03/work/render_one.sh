#!/bin/bash
# render_one.sh <glb> <outdir> <name>
set -e
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
exec xvfb-run -a ~/workspace/bin/blender-4.0.2-linux-x64/blender -b --python ~/workspace/bannon-model-sweep/fix-combined/h03/work/render_h03.py -- "$1" "$2" "$3"
