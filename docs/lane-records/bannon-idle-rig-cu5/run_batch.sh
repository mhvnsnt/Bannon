#!/bin/bash
# Batch C + U5 idle-rig-fix lane: retarget + validate + flip + clip per file.
# .pac files get shoulder repair (v2) after the first validate/flip pass.
cd /home/hatch/workspace/bannon-idle-rig-cu5 || exit 1
CODY=/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
MCD=/home/hatch/workspace/bannon-hunt-72/batch-c/convert-mcd/converted-textured
PAC=/home/hatch/workspace/bannon-hunt-72/batch-c/convert-pac/converted-textured
U5=/home/hatch/workspace/bannon-hunt-72/batch-u5/converted-textured

run_one() {
  local name="$1" src="$2" pac="$3"
  local out="rigged/${name}_rigged.glb"
  echo "===== $name ====="
  echo "--- retarget ---"
  python3 tools/retarget_named.py "$CODY" "$src" "$out" --core tools/core175.json --map-out "rigged/${name}_rigged.glb.map.json"
  echo "--- validate ---"
  python3 tools/validate_retarget.py "$CODY" "$src" "$out"
  echo "--- flip ---"
  python3 tools/check_flip_symptoms.py "$out"
  if [ "$pac" = "pac" ]; then
    local v2="rigged/${name}_rigged_v2.glb"
    echo "--- shoulder repair ---"
    python3 tools/repair_pac_shoulder.py "$out" "$v2"
    mv "$out" "superseded/$(basename $out)"
    mv "rigged/${name}_rigged.glb.map.json" "superseded/${name}_rigged.glb.map.json" 2>/dev/null
    echo "--- validate v2 ---"
    python3 tools/validate_retarget.py "$CODY" "$src" "$v2"
    echo "--- flip v2 ---"
    python3 tools/check_flip_symptoms.py "$v2"
    out="$v2"
  fi
  echo "--- clip playback ---"
  python3 tools/verify_clip_playback.py "$out"
  echo "===== END $name ====="
}

run_one blue_p6_keith_lee_2k24 "$MCD/blue_p6_keith_lee_2k24.glb" mcd
run_one brisk_cj_lio_rush_2k22 "$MCD/brisk_cj_lio_rush_2k22.glb" mcd
run_one cassian_thorne_danielson_2k22 "$MCD/cassian_thorne_danielson_2k22.glb" mcd
run_one cierra_statlander_2k24 "$MCD/cierra_statlander_2k24.glb" mcd
run_one nexus_prime_nanao_2k25 "$MCD/nexus_prime_nanao_2k25.glb" mcd
run_one solaris_justice_komander_2k23 "$MCD/solaris_justice_komander_2k23.glb" mcd
run_one red_cloud_tatanka_2k19 "$PAC/red_cloud_tatanka_2k19.glb" pac
run_one red_cloud_tatanka_2k19_alt "$PAC/red_cloud_tatanka_2k19_alt.glb" pac
run_one air_jordan_americano_dark "$U5/air_jordan_americano_dark.glb" mcd
run_one kid_glide_neville_nxt "$U5/kid_glide_neville_nxt.glb" mcd
run_one the_cubist_vader_raw_12 "$U5/the_cubist_vader_raw_12.glb" mcd
run_one the_vandal_hollywood_hogan_98 "$U5/the_vandal_hollywood_hogan_98.glb" mcd
run_one iron_tusk_hawk_nwa_entrance "$U5/iron_tusk_hawk_nwa_entrance.glb" pac
echo "ALL DONE"
