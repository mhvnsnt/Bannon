#!/bin/bash
# v7 shoulder repair redo for the 3 .pac files (v3 repair created spikes).
cd /home/hatch/workspace/bannon-idle-rig-cu5 || exit 1
CODY=/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
PAC=/home/hatch/workspace/bannon-hunt-72/batch-c/convert-pac/converted-textured
U5=/home/hatch/workspace/bannon-hunt-72/batch-u5/converted-textured

redo_one() {
  local name="$1" src="$2"
  local v1="superseded/${name}_rigged.glb"
  local v3="rigged/${name}_rigged_v3.glb"
  echo "===== $name (v7 repair) ====="
  echo "--- shoulder repair v7 ---"
  python3 tools/repair_pac_shoulder.py "$v1" "$v3"
  echo "--- validate v3 ---"
  python3 tools/validate_retarget.py "$CODY" "$src" "$v3"
  echo "--- flip v3 ---"
  python3 tools/check_flip_symptoms.py "$v3"
  echo "--- clip playback v3 ---"
  python3 tools/verify_clip_playback.py "$v3"
  echo "--- find_spikes v3 ---"
  python3 tools/find_spikes.py "$v3" idle_pose.json
  echo "===== END $name ====="
}

redo_one red_cloud_tatanka_2k19 "$PAC/red_cloud_tatanka_2k19.glb"
redo_one red_cloud_tatanka_2k19_alt "$PAC/red_cloud_tatanka_2k19_alt.glb"
redo_one iron_tusk_hawk_nwa_entrance "$U5/iron_tusk_hawk_nwa_entrance.glb"
echo "V7 REDO DONE"
