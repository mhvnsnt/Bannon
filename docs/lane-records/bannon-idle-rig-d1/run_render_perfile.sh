#!/bin/bash
# D1 render driver: one Blender invocation per file, skipping files whose
# two renders already exist — so a runtime restart loses at most one file.
cd ~/workspace/bannon-idle-rig-d1 || exit 1
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
mkdir -p /tmp/xdg-runtime single renders logs

NAMES="akon_warrior astrid auditor_prime auditor_second celtic_fury chip dice finance_demon general_vance ghost_of_lahore great_white_north hardcore_harry heath_broker hikaru_arashi kenji_saito lady_rhiannon lion_of_punjab"

for n in $NAMES; do
  base="${n}_rigged"
  if [ -f "renders/${base}_idle_front.png" ] && [ -f "renders/${base}_idle_threeq.png" ]; then
    echo "SKIP $base (renders exist)"
    continue
  fi
  echo "=== RENDER $base ==="
  rm -f single/*.glb
  ln -sf "../rigged/${base}.glb" "single/${base}.glb"
  BLENDER=$HOME/workspace/bin/blender-4.0.2-linux-x64/blender
  xvfb-run -a $BLENDER -b --python tools/render_idle.py -- single/ renders/ idle_pose.json > "logs/render_${base}.log" 2>&1
  echo "exit=$? for $base"
done
rm -f single/*.glb
echo "RENDER DRIVER DONE"
