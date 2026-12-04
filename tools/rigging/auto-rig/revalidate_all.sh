#!/bin/bash
cd ~/workspace/bannon-auto-rig/ || exit 1
U=~/workspace/bannon-upgrade/assets/characters
python3 -u validate_rigged.py out/cain_a1_rigged.glb plain/cain_a1_rigged.glb $U/cain_elias/cain_elias_attire01.glb plain/cain_a1_unrigged.glb > validate_cain_a1.log 2>&1; echo "cain_a1 exit=$? $(tail -1 validate_cain_a1.log)"
for n in 1 2 3 4; do
  python3 -u validate_rigged.py out/vain_a${n}_rigged.glb plain/vain_a${n}_rigged.glb $U/vain_abel/vain_abel_attire0${n}.glb plain/vain_a${n}_unrigged.glb > validate_vain_a${n}.log 2>&1; echo "vain_a${n} exit=$? $(tail -1 validate_vain_a${n}.log)"
done
echo REVALIDATE-DONE
