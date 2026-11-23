#!/bin/bash
# D1 lane driver: steps 1-5 per file (retarget, validate, flip, shoulder repair for .pac, clip playback)
cd ~/workspace/bannon-idle-rig-d1 || exit 1
CODY=/home/hatch/workspace/bannon-2k-skinning/converted-fixed/cody_default.glb
SRCDIR=~/workspace/bannon-hunt-72/batch-d1/converted-textured

NAMES="akon_warrior astrid auditor_prime auditor_second celtic_fury chip dice finance_demon general_vance ghost_of_lahore great_white_north hardcore_harry heath_broker hikaru_arashi kenji_saito lady_rhiannon lion_of_punjab"

for n in $NAMES; do
  echo "================ $n ================"
  SRC="$SRCDIR/${n}_default.glb"
  OUT="rigged/${n}_rigged.glb"
  if [ ! -f "$SRC" ]; then echo "MISSING SOURCE $SRC"; continue; fi
  echo "--- retarget ---"
  python3 tools/retarget_named.py "$CODY" "$SRC" "$OUT" --core tools/core175.json --map-out "${OUT}.map.json"
  echo "--- validate ---"
  python3 tools/validate_retarget.py "$CODY" "$SRC" "$OUT"
  echo "--- flip ---"
  python3 tools/check_flip_symptoms.py "$OUT"
  if [ "$n" = "celtic_fury" ] || [ "$n" = "lion_of_punjab" ]; then
    echo "--- shoulder repair (.pac/JBOY) ---"
    python3 tools/repair_pac_shoulder.py "$OUT" "rigged/${n}_rigged_v2.glb"
    echo "--- validate v2 ---"
    python3 tools/validate_retarget.py "$CODY" "$SRC" "rigged/${n}_rigged_v2.glb"
    echo "--- flip v2 ---"
    python3 tools/check_flip_symptoms.py "rigged/${n}_rigged_v2.glb"
    mv "$OUT" "superseded/${n}_rigged_v1.glb"
    mv "${OUT}.map.json" "superseded/${n}_rigged_v1.glb.map.json" 2>/dev/null
    mv "rigged/${n}_rigged_v2.glb" "$OUT"
    echo "v2 promoted to $OUT ; v1 in superseded/"
  fi
  echo "--- clip playback ---"
  python3 tools/verify_clip_playback.py "$OUT"
  echo ""
done
echo "ALL DONE"
