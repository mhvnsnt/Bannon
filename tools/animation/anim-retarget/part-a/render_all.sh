#!/usr/bin/env bash
# render_all.sh — Part A: render all 4 German Suplex sides with driver v3
# on the perfected 2K26 rigs. Sequential (1.5 shared CPUs + other lanes
# run Blender too). --resume makes every side re-runnable.
set -u
cd "$(dirname "$0")"
B=~/workspace/anim-perfect-rigs/blender.sh
D=../shared/render_clip_blender_v3.py
# Neville re-flipped with the FIXED flip rule (mid-name stubs corrected);
# the previous lane's pac_nxt_neville_flipped.glb has the stub bug.
NEV=neville_2k26_clean.glb

run() {
  echo "=== $1 ==="
  $B --python "$D" -- "${@:2}" 2>&1 | grep -E "RENDERED|IK clamp|Error|Traceback|rendered" | tail -6
}

# Matchup 1: Bannon (attacker) vs Viper — VPW2 side, 22f
run "m1 VPW2" --glb bannon_2k26_clean.glb --recv-glb viper_2k26_clean.glb \
  --clip vpw2-clips-2k26/german_suplex__P1.json \
  --recv vpw2-clips-2k26/german_suplex__P2.json \
  --out frames/m1_vpw2/f --cam-dist 4.5 --target-z 1.1 --resume

# Matchup 1: KoC2 side, 161f
run "m1 KoC2" --glb bannon_2k26_clean.glb --recv-glb viper_2k26_clean.glb \
  --clip koc2-clips-2k26-fixed/german_suplex__full__P1.json \
  --recv koc2-clips-2k26-fixed/german_suplex__full__P2.json \
  --out frames/m1_koc2/f --cam-dist 4.5 --target-z 1.1 --resume

# Matchup 2: Neville (attacker) vs Ronye — VPW2 side, 22f
run "m2 VPW2" --glb "$NEV" --recv-glb ronye_2k26_clean.glb \
  --clip vpw2-clips-2k26/german_suplex__P1.json \
  --recv vpw2-clips-2k26/german_suplex__P2.json \
  --out frames/m2_vpw2/f --cam-dist 4.0 --target-z 1.0 --resume

# Matchup 2: KoC2 side, 161f
run "m2 KoC2" --glb "$NEV" --recv-glb ronye_2k26_clean.glb \
  --clip koc2-clips-2k26-fixed/german_suplex__full__P1.json \
  --recv koc2-clips-2k26-fixed/german_suplex__full__P2.json \
  --out frames/m2_koc2/f --cam-dist 4.0 --target-z 1.0 --resume

echo "=== counts ==="
for d in m1_vpw2 m1_koc2 m2_vpw2 m2_koc2; do
  echo "$d: $(ls frames/$d/*.jpg 2>/dev/null | wc -l) frames"
done
echo ALL DONE
