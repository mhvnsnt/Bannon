#!/bin/bash
# koc2-celeb lane driver: retarget + validate + flip + clip for all 11 files.
# Logs to logs/<name>.log. Shoulder repair (step 4) is decided manually
# afterwards from the .map.json files.
cd /home/hatch/workspace/bannon-idle-rig-koc2-celeb || exit 1
CODY=/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
D2=/home/hatch/workspace/bannon-hunt-72/batch-d2/glb
ZH=/home/hatch/workspace/bannon-hunt-72/batch-zh/converted
B2=/home/hatch/workspace/bannon-hunt-72/batch-b2/converted-textured

run_one() {
  local name="$1" src="$2"
  local log="logs/${name}.log"
  {
    echo "===== $name ====="
    echo "src: $src"
    date
    echo "--- 1. retarget ---"
    python3 tools/retarget_named.py "$CODY" "$src" "rigged/${name}_rigged.glb" \
      --core tools/core175.json --map-out "rigged/${name}_rigged.glb.map.json"
    echo "retarget exit: $?"
    echo "--- 2. validate ---"
    python3 tools/validate_retarget.py "$CODY" "$src" "rigged/${name}_rigged.glb"
    echo "validate exit: $?"
    echo "--- 3. flip check ---"
    python3 tools/check_flip_symptoms.py "rigged/${name}_rigged.glb"
    echo "flip exit: $?"
    echo "--- 5. clip playback ---"
    python3 tools/verify_clip_playback.py "rigged/${name}_rigged.glb"
    echo "clip exit: $?"
    date
    echo "===== DONE $name ====="
  } > "$log" 2>&1
  echo "$name done (log $log)"
}

run_one masato_iida_hashimoto "$D2/masato_iida_hashimoto_fullcolor.glb"
run_one raja_ascendant_nakamura "$D2/raja_ascendant_nakamura_fullcolor.glb"
run_one ryuji_tatsu_tenryu "$D2/ryuji_tatsu_tenryu_fullcolor.glb"
run_one shaolin_shadow_nakajima "$D2/shaolin_shadow_nakajima_fullcolor.glb"
run_one slick_willy_inoue "$D2/slick_willy_inoue_fullcolor.glb"
run_one hammer_kobashi "$ZH/hammer_kobashi_koc2.glb"
run_one zenith_misawa "$ZH/zenith_misawa_koc2.glb"
run_one carmelo_hayes_mitb "$B2/carmelo_hayes_mitb.glb"
run_one chris_bey "$B2/chris_bey_default.glb"
run_one keith_lee "$B2/keith_lee_default.glb"
run_one trick_williams_rr26 "$B2/trick_williams_rr26.glb"
echo "ALL DONE"
