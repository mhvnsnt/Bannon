#!/bin/bash
# render_all.sh — Part B four sides, sequential, --resume.
# Re-runnable: a runtime restart kills the Blender job; relaunching
# this script resumes each side from its last rendered frame.
# ~15 s/frame: VPW2 sides ~6 min each, KoC2 sides ~40 min each.
set -u
export XDG_RUNTIME_DIR=/tmp/xdg-runtime; unset WAYLAND_DISPLAY
export LD_LIBRARY_PATH=$HOME/workspace/.blender-libs/usr/lib/x86_64-linux-gnu
export PYTHONDONTWRITEBYTECODE=1
mkdir -p /tmp/xdg-runtime
cd ~/workspace/anim-perfect-rigs/part-b
BL="$HOME/workspace/bin/blender-4.0.2-linux-x64/blender"
DRV="scripts/render_clip_blender_v3.py"
run() {
  local tag="$1"; shift
  echo "=== RENDER $tag $(date) ===" | tee -a "evidence/render_${tag}.log"
  xvfb-run -a "$BL" -b --python "$DRV" -- "$@" --resume \
    >> "evidence/render_${tag}.log" 2>&1
  echo "EXIT:$? $tag $(date)" | tee -a "evidence/render_${tag}.log"
}
mkdir -p renders/vpw2-vpw2rig renders/koc2-vpw2rig \
         renders/vpw2-koc2rig renders/koc2-koc2rig
# 1. VPW2 video 3: Bannon+Viper on the VPW2 native rig (22f)
run vpw2-vpw2rig --glb rigs/bannon_vpw2.glb --recv-glb rigs/viper_vpw2.glb \
  --clip vpw2-clips/vpw2-rig/german_suplex__P1.json \
  --recv vpw2-clips/vpw2-rig/german_suplex__P2.json \
  --out renders/vpw2-vpw2rig/f_ --cam-dist 4.5 --target-z 1.1
# 2. KoC2 video 3: same pair, KoC2 German (161f)
run koc2-vpw2rig --glb rigs/bannon_vpw2.glb --recv-glb rigs/viper_vpw2.glb \
  --clip koc2-clips/vpw2-rig-fixed/german_suplex__full__P1.json \
  --recv koc2-clips/vpw2-rig-fixed/german_suplex__full__P2.json \
  --out renders/koc2-vpw2rig/f_ --cam-dist 4.5 --target-z 1.1
# 3. VPW2 video 4: Neville+Ronye on the KoC2 native rig (22f)
run vpw2-koc2rig --glb rigs/neville_koc2.glb --recv-glb rigs/ronye_koc2.glb \
  --clip vpw2-clips/koc2-rig/german_suplex__P1.json \
  --recv vpw2-clips/koc2-rig/german_suplex__P2.json \
  --out renders/vpw2-koc2rig/f_ --cam-dist 4.0 --target-z 1.0
# 4. KoC2 video 4: same pair, KoC2 German (161f)
run koc2-koc2rig --glb rigs/neville_koc2.glb --recv-glb rigs/ronye_koc2.glb \
  --clip koc2-clips/koc2-rig-fixed/german_suplex__full__P1.json \
  --recv koc2-clips/koc2-rig-fixed/german_suplex__full__P2.json \
  --out renders/koc2-koc2rig/f_ --cam-dist 4.0 --target-z 1.0
echo "ALL RENDERS DONE $(date)"
