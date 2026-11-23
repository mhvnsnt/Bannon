#!/bin/bash
# Re-retarget the 3 .pac attires with the morph-target remap fix (2026-11-21).
set -u
cd ~/workspace/bannon-locomotive-perfected
REF=~/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
for n in locomotive_giant_bernard locomotive_prince_albert_2k18 locomotive_prince_albert_tna; do
  echo "=== retarget $n ==="
  python3 tools/retarget_named.py "$REF" "glbs/$n.glb" "rigged/$n.glb" || echo "RETARGET FAILED: $n"
  echo "=== validate $n ==="
  python3 tools/validate_retarget.py "$REF" "glbs/$n.glb" "rigged/$n.glb" || echo "VALIDATE FAILED: $n"
done
echo "RERUN DONE"
