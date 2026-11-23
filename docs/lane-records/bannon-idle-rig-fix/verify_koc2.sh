#!/bin/bash
cd ~/workspace/bannon-idle-rig-fix
CODY=/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
for f in ~/workspace/bannon-idle-rig-koc2-celeb/rigged/*.glb; do
  n=$(basename $f _rigged.glb)
  case $n in
    masato_iida_hashimoto|raja_ascendant_nakamura|ryuji_tatsu_tenryu|shaolin_shadow_nakajima|slick_willy_inoue|hammer_kobashi|zenith_misawa) SRC=~/workspace/bannon-idle-rig-koc2-celeb/reposed/${n}_apose.glb;;
    chris_bey) SRC=~/workspace/bannon-hunt-72/batch-b2/converted-textured/chris_bey_default.glb;;
    keith_lee) SRC=~/workspace/bannon-hunt-72/batch-b2/converted-textured/keith_lee_default.glb;;
    *) SRC=~/workspace/bannon-hunt-72/batch-b2/converted-textured/$n.glb;;
  esac
  v=$(python3 tools/validate_retarget.py $CODY $SRC $f 2>&1 | tail -1)
  fl=$(python3 tools/check_flip_symptoms.py $f 2>&1 | tail -1)
  cl=$(python3 tools/verify_clip_playback.py $f 2>&1 | tail -1)
  echo "$n | $v | $fl | $cl"
done
echo "KOC2 VERIFY DONE"
