#!/bin/bash
# Wave 3h renders, RESUME after the 2026-11-21 ~18:15 VM reboot killed the
# first run mid-4th-front-render (3 front renders survived: albert_1999,
# albert_2000, albert_kanetaru). Stage 1 renders ONLY the 4 missing front
# renders (via a symlink dir); stages 2-3 run in full (never started).
mkdir -p /tmp/xdg-runtime
export XDG_RUNTIME_DIR=/tmp/xdg-runtime
unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
cd ~/workspace/joemashups-convert-wave3h || exit 1
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
mkdir -p renders_front_missing
for n in locomotive_giant_bernard locomotive_prince_albert_2k18 locomotive_prince_albert_tna locomotive_tensai_2012; do
  ln -sf "$PWD/converted-textured/$n.glb" "renders_front_missing/$n.glb"
done
echo "=== STAGE 1 front renders (4 missing) ==="
xvfb-run -a $BL -b --python tools/render_fixed.py -- $PWD/renders_front_missing $PWD/renders
echo "=== STAGE 2 posed renders (7) ==="
xvfb-run -a $BL -b --python render_posed.py -- $PWD/converted-textured $PWD/renders
echo "=== STAGE 3 pose tests ==="
for g in converted-textured/*.glb; do
  n=$(basename "$g" .glb)
  xvfb-run -a $BL -b --python ~/workspace/bannon-auto-rig/pose_test.py -- "$PWD/$g" "$PWD/renders/pose_${n}" 2>&1 | grep -E "POSE TEST|POSE RESULT|POSE BONES|BONE NAMES|ARMATURE|RENDERED"
done
echo "=== ALL RENDER STAGES DONE ==="
