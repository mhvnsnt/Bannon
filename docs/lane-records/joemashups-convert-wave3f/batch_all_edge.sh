#!/bin/bash
# Wave 3f Edge batch: remaining 9-pack colors + Green + camo.
# Runs each variant through batch_edge.py; a failure is logged and the
# batch continues (each variant is independent).
cd ~/workspace/joemashups-convert-wave3f || exit 1
P="extracted/Edge_9pack/Edge - 9 Attire Pack"
run() {
  echo "===== $1 $(date +%H:%M:%S) ====="
  python3 batch_edge.py --variant "$1" --family pack9 --slug "$2" \
    --pacs "${@:3}" 2>&1 | grep -E "distinct|DDS dirs|map 0000|-> |DONE|WARNING|Error|Traceback|ValueError" || echo "FAILED: $1"
}
# Green FIRST (single-.pac flag case)
run Edge_9pack_Green 9pack_green "$P/00 - Green/ch34904.pac"
run Edge_9pack_Red 9pack_red "$P/02 - Red/ch34922.pac" "$P/02 - Red/ch34924.pac"
run Edge_9pack_Yellow 9pack_yellow "$P/03 - Yellow/ch34932.pac" "$P/03 - Yellow/ch34934.pac"
run Edge_9pack_Purple 9pack_purple "$P/04 - Purple/ch34942.pac" "$P/04 - Purple/ch34944.pac"
run Edge_9pack_Black 9pack_black "$P/05 - Black/ch34952.pac" "$P/05 - Black/ch34954.pac"
run Edge_9pack_White 9pack_white "$P/06 - White/ch34962.pac" "$P/06 - White/ch34964.pac"
run Edge_9pack_LightBlue 9pack_lightblue "$P/07 - Light Blue/ch34972.pac" "$P/07 - Light Blue/ch34974.pac"
run Edge_9pack_Fuschia 9pack_fuschia "$P/08 - Fuschia/ch34982.pac" "$P/08 - Fuschia/ch34984.pac"
run Edge_9pack_Silver 9pack_silver "$P/09 - Silver/ch34992.pac" "$P/09 - Silver/ch34994.pac"
# Camo LAST (unknown structure — family pack9 is a guess; the driver
# fails loudly on unknown yobj IDs)
run Edge_Camo camo "extracted/Edge_Camo/ch11002.pac" "extracted/Edge_Camo/ch11004.pac"
echo "===== BATCH DONE $(date +%H:%M:%S) ====="
ls jboy/*-merged/edge_*.glb
