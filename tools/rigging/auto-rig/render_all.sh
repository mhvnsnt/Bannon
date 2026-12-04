#!/bin/bash
# render_all.sh — Blender pose-test renders for all 5 rigged outputs,
# sequential, checkpointing after each (a kill mid-run keeps finished renders).
# Priority order: Cain (the reference), Vain a3 (twisted — the look-check is
# its key gate since S2 is skipped), then a1, a2, a4.
cd ~/workspace/bannon-auto-rig/ || exit 1
mkdir -p evidence
BL=~/workspace/bin/blender-4.0.2-linux-x64/blender
for m in cain_a1 vain_a3 vain_a1 vain_a2 vain_a4; do
  echo "===== render $m ====="
  $BL --background --python pose_test.py -- "out/${m}_rigged.glb" "evidence/${m}" > "pose_${m}.log" 2>&1
  rc=$?
  echo "$m blender exit=$rc"
  grep -E "POSE RESULT|POSE TEST|RENDERED|MESH verts|ARMATURE bones" "pose_${m}.log" | tail -8
  ls -la "evidence/${m}_rest.png" "evidence/${m}_posed.png" 2>/dev/null
done
echo "ALL RENDERS DONE"
ls -la evidence/
