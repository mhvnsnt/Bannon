#!/bin/bash
# per-subdir logical sizes for Lane B dirs -> breakdown.tsv
OUT=~/workspace/bannon-disk-clear/breakdown.tsv
: > "$OUT"
for d in bannon-working-game bannon-jericho-eras preview-clips bannon-newer-models-landing bannon-movement bannon-model-gap bannon-lod-animal bannon-crowd-arena-program bannon-era-fix; do
  echo "START $d $(date -u +%H:%M:%S)" >> "$OUT"
  du --apparent-size -s ~/workspace/$d/*/ 2>/dev/null | sort -rn >> "$OUT"
  echo "END $d" >> "$OUT"
done
echo DONE >> "$OUT"
