#!/bin/bash
# WK2 extraction driver — runs ON the Oracle VM in /home/ubuntu/wk.
# Sequential, disk-conscious: extract 7z -> verify ISO -> list -> pull
# DATA.DIP + ELF + MOTION only -> parse DIP -> extract chara/ -> delete
# the 7z + ISO. Expects dip_parse.py/dip_extract.py in the same dir.
# Usage: bash wk2_driver.sh  (from /home/ubuntu/wk)
set -u
cd /home/ubuntu/wk || exit 1
echo "=== disk before ==="; df -h / | tail -1
echo "=== extract WK2.7z ==="
7z x -y WK2.7z || exit 1
ISO=$(ls *.iso)
echo "ISO: $ISO"
echo "=== verify ISO md5 (expect 247c80fd05d398e2bfc4899760e20ead) ==="
md5sum "$ISO"
echo "=== ISO file list ==="
7z l "$ISO" > wk2_iso_list.txt
wc -l wk2_iso_list.txt
grep -i -E "DATA.DIP|SLPM|MOTION|SYSTEM.CNF" wk2_iso_list.txt | head -20
mkdir -p wk2
echo "=== extract DATA.DIP + ELF + MOTION ==="
7z x -y -owk2 "$ISO" DATA.DIP SLPM_667.14 MOTION/ 2>&1 | tail -5
ls -la wk2/ wk2/MOTION/ 2>/dev/null
echo "=== parse WK2 DATA.DIP ==="
python3 dip_parse.py wk2/DATA.DIP > wk2_dip_parse.txt 2>&1
tail -30 wk2_dip_parse.txt
echo "=== extract chara/ from WK2 DIP ==="
python3 dip_extract.py wk2/DATA.DIP wk2x chara/ > wk2_chara_extract.log 2>&1
tail -5 wk2_chara_extract.log
find wk2x/chara -maxdepth 2 -type d | head -30
find wk2x/chara -name "*.ymp" | wc -l
echo "=== disk after extract, before cleanup ==="; df -h / | tail -1
echo "=== cleanup: delete 7z + ISO (re-downloadable) ==="
rm -f WK2.7z "$ISO"
df -h / | tail -1
echo "WK2 DRIVER DONE"
