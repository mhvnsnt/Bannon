#!/bin/bash
cd ~/workspace/bannon-upgrade-coverage
WG=/home/hatch/workspace/wrestling-game-coverage/models/wwf-no-mercy
CAW=/home/hatch/workspace/no-mercy-reextract/full-rom/extracted/models/face
BL=$HOME/workspace/bin/blender-4.0.2-linux-x64/blender
build() {
  echo "=== $1 ==="
  $BL -b --python tools/models/build_originals.py -- "$1" "$WG/$2" "$CAW/$3" "texbuild/$1" "assets/models/${1}_rigged.glb" "visuals/built/$1" > "texbuild/${1}_rebuild.log" 2>&1
  echo "$1 exit:$?"
  grep -E "headback filler|EXPORTED|BUILD DONE|ERROR|Error" "texbuild/${1}_rebuild.log" | head -5
}
build KAGE triple_h/triple_h_1.glb model_13E9.obj
build MORTUS scot_hall/scott_hall_1.glb model_13EB.obj
build ATLAS_VANCE rhino/rhyno_1.glb model_13EF.obj
echo REBUILD3-DONE
