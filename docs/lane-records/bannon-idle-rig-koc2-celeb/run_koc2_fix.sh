#!/bin/bash
# Re-run pipeline for the 7 KoC2 from A-posed sources + find_spikes gate.
cd /home/hatch/workspace/bannon-idle-rig-koc2-celeb || exit 1
CODY=/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
run_one() {
  local name="$1" src="$2"
  local log="logs/${name}_fix.log"
  {
    echo "===== $name (from reposed source) ====="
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
    echo "--- 5b. find_spikes (idle pose) ---"
    python3 tools/find_spikes.py "rigged/${name}_rigged.glb" idle_pose.json
    echo "spikes exit: $?"
    date
    echo "===== DONE $name ====="
  } > "$log" 2>&1
  echo "$name done (log $log)"
}
run_one hammer_kobashi reposed/hammer_kobashi_apose.glb
run_one zenith_misawa reposed/zenith_misawa_apose.glb
run_one masato_iida_hashimoto reposed/masato_iida_hashimoto_apose.glb
run_one raja_ascendant_nakamura reposed/raja_ascendant_nakamura_apose.glb
run_one ryuji_tatsu_tenryu reposed/ryuji_tatsu_tenryu_apose.glb
run_one shaolin_shadow_nakajima reposed/shaolin_shadow_nakajima_apose.glb
run_one slick_willy_inoue reposed/slick_willy_inoue_apose.glb
echo "ALL DONE"
