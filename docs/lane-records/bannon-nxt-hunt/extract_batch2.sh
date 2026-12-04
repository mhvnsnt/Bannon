#!/bin/bash
cd ~/workspace/bannon-nxt-hunt
E=extracted; D=downloads; R=~/workspace/bannon-gta-convert/extract-rar.js
unzip -q -o $D/BRAY_WYATT_13_by_Breezus_2K24 -d $E/BRAY_WYATT_13_by_Breezus_2K24 && echo "OK bray_13" || echo "FAIL bray_13"
unzip -q -o $D/LUKE_HARPER_by_zeepybee_2K22 -d $E/LUKE_HARPER_by_zeepybee_2K22 && echo "OK harper_zeepybee" || echo "FAIL harper_zeepybee"
for j in SKIP_SHEFFIELD_10_by_Breezus_2K19 BRAY_WYATT_PACK_by_JOEMASHUPS_2K23 FIEND_by_JOEMASHUPS_2K23 BRODIE_LEE_by_JOEMASHUPS_2K19 TREVOR_LEE_TNA18_by_gg_2K24 BRODIE_LEE_DON_by_Grix_2K19 BIG_E_12_by_brad_2K24; do
  node $R $D/$j $E/$j > /tmp/rar_$j.log 2>&1 && echo "OK $j" || { echo "FAIL $j"; tail -3 /tmp/rar_$j.log; }
done
echo ALLDONE
