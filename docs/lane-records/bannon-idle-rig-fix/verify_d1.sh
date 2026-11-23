#!/bin/bash
cd ~/workspace/bannon-idle-rig-fix
CODY=/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
for f in ~/workspace/bannon-idle-rig-d1/rigged/*.glb; do
  n=$(basename $f _rigged.glb)
  SRC=~/workspace/bannon-hunt-72/batch-d1/converted-textured/${n}_default.glb
  v=$(python3 tools/validate_retarget.py $CODY $SRC $f 2>&1 | tail -1)
  fl=$(python3 tools/check_flip_symptoms.py $f 2>&1 | tail -1)
  cl=$(python3 tools/verify_clip_playback.py $f 2>&1 | tail -1)
  echo "$n | $v | $fl | $cl"
done
echo "D1 VERIFY DONE"
