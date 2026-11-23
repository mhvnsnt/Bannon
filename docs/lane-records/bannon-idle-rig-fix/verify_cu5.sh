#!/bin/bash
cd ~/workspace/bannon-idle-rig-fix
CODY=/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
for f in ~/workspace/bannon-idle-rig-cu5/rigged/*.glb; do
  n=$(basename $f _rigged.glb); n=${n%_rigged_v3}
  case $n in
    blue_p6*|brisk_cj*|cassian*|cierra*|nexus*|solaris*) SRC=~/workspace/bannon-hunt-72/batch-c/convert-mcd/converted-textured/$n.glb;;
    red_cloud*) SRC=~/workspace/bannon-hunt-72/batch-c/convert-pac/converted-textured/$n.glb;;
    *) SRC=~/workspace/bannon-hunt-72/batch-u5/converted-textured/$n.glb;;
  esac
  v=$(python3 tools/validate_retarget.py $CODY $SRC $f 2>&1 | tail -1)
  fl=$(python3 tools/check_flip_symptoms.py $f 2>&1 | tail -1)
  cl=$(python3 tools/verify_clip_playback.py $f 2>&1 | tail -1)
  echo "$n | $v | $fl | $cl"
done
echo "CU5 VERIFY DONE"
