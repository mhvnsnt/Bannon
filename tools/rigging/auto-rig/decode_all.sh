#!/bin/bash
# Decode all 5 pairs to plain float GLBs (gltfpack; order-preserving enough for
# position matching — vertices are matched by POSITION, never by index).
set -e
G=~/workspace/bin/gltfpack
B=/home/hatch/workspace/bannon-upgrade/assets/characters
$G -i dl/vain_a1_unrigged.glb -o plain/vain_a1_unrigged.glb -vpf -vtf -vnf 2>/dev/null
$G -i $B/vain_abel/vain_abel_attire01.glb -o plain/vain_a1_rigged.glb -vpf -vtf -vnf 2>/dev/null
$G -i dl/vain_a2_unrigged.glb -o plain/vain_a2_unrigged.glb -vpf -vtf -vnf 2>/dev/null
$G -i $B/vain_abel/vain_abel_attire02.glb -o plain/vain_a2_rigged.glb -vpf -vtf -vnf 2>/dev/null
$G -i dl/vain_a3_unrigged.glb -o plain/vain_a3_unrigged.glb -vpf -vtf -vnf 2>/dev/null
$G -i $B/vain_abel/vain_abel_attire03.glb -o plain/vain_a3_rigged.glb -vpf -vtf -vnf 2>/dev/null
$G -i dl/vain_a4_unrigged.glb -o plain/vain_a4_unrigged.glb -vpf -vtf -vnf 2>/dev/null
$G -i $B/vain_abel/vain_abel_attire04.glb -o plain/vain_a4_rigged.glb -vpf -vtf -vnf 2>/dev/null
echo "ALL DECODED"; ls -la plain/
