#!/bin/bash
# compress_all.sh — gltfpack -cc + round-trip validate all 5 rigged outputs.
# Runs sequentially (CPU contention); deletes each rt/ decode after its check.
cd ~/workspace/bannon-auto-rig/ || exit 1
mkdir -p compressed rt
for m in cain_a1 vain_a1 vain_a2 vain_a3 vain_a4; do
  echo "===== $m ====="
  python3 -u compress_roundtrip.py "out/${m}_rigged.glb" "compressed/${m}_rigged.glb" "rt/${m}_rt.glb" 2>&1 | tee "compress_${m}.log"
  rc=${PIPESTATUS[0]}
  echo "$m roundtrip exit=$rc"
  rm -f "rt/${m}_rt.glb"
  if [ "$rc" -ne 0 ]; then echo "STOPPING: $m failed"; exit 1; fi
done
echo "ALL COMPRESS DONE"
ls -la compressed/
