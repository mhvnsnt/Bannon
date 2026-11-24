#!/bin/bash
# Run the Blender exporter with the VM's Blender env fixes (AGENTS.md).
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
exec xvfb-run -a ~/workspace/bin/blender-4.0.2-linux-x64/blender -b --python "$@" 
