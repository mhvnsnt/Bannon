#!/bin/bash
cd ~/workspace/bannon-nxt-hunt
E=extracted; D=downloads; R=~/workspace/bannon-gta-convert/extract-rar.js
unzip -q -o $D/BRAY_WYATT_2018_by_Breezus_2K26.zip -d $E/BRAY_WYATT_2018_by_Breezus_2K26 && echo "OK bray_2018" || echo "FAIL bray_2018"
for j in DEMON_FINN_BALOR_20_by_NeoArmstrong_2K26 RYBACK_13_by_JJ2001_2K25 BRAY_WYATT_23_by_Breezus_2K22 HUSKY_HARRIS_by_JOEMASHUPS_2K23 SKIP_SHEFFIELD_by_JOEMASHUPS_2K23; do
  node $R $D/$j $E/$j > /tmp/rar_$j.log 2>&1 && echo "OK $j" || { echo "FAIL $j"; tail -3 /tmp/rar_$j.log; }
done
echo ALLDONE
