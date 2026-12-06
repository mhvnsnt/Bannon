#!/usr/bin/env bash
# Reassemble the split videos in this repo. Run from the repo root.
# Usage: bash assets/reference/wwe2k26/videos-retry/reassemble.sh [dest-dir]
# Default dest: the original repo paths (in place). Pieces are read
# from the repo tree (current directory); output goes to DEST.
set -euo pipefail
DEST="${1:-.}"
fail=0
reassemble_one() {
  local rp="$1" size="$2" sha="$3"; shift 3
  echo "reassembling $rp ($# pieces)"
  cat "$@" > "$DEST/$rp.tmp"
  local sz got
  sz=$(stat -c%s "$DEST/$rp.tmp")
  if [ "$sz" != "$size" ]; then echo "SIZE MISMATCH $rp: $sz != $size"; fail=1; rm -f "$DEST/$rp.tmp"; return 0; fi
  got=$(sha256sum "$DEST/$rp.tmp" | cut -d' ' -f1)
  if [ "$got" != "$sha" ]; then echo "SHA MISMATCH $rp"; fail=1; rm -f "$DEST/$rp.tmp"; return 0; fi
  mv "$DEST/$rp.tmp" "$DEST/$rp"
  echo "OK $rp"
}
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Orion/10216.bk2" "254755836" "b4b95ac11bed807a6fea6fe37acc99bb9dad3574977044e37e727a19d6337b67" assets/reference/wwe2k26/bf90-videos/Movies/Orion/10216.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Orion/10216.bk2.part01 assets/reference/wwe2k26/bf90-videos/Movies/Orion/10216.bk2.part02
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Orion/10116.bk2" "234504652" "82938dc7eca44bc4b3c75dc9ae042ba255cb9d54dcd0e236a56f587352e9baf0" assets/reference/wwe2k26/bf90-videos/Movies/Orion/10116.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Orion/10116.bk2.part01 assets/reference/wwe2k26/bf90-videos/Movies/Orion/10116.bk2.part02
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Orion/10316.bk2" "232978504" "3268a7ae49f5b65555666554d22e249320ec9d5adffb034b08c701ce2a95486b" assets/reference/wwe2k26/bf90-videos/Movies/Orion/10316.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Orion/10316.bk2.part01 assets/reference/wwe2k26/bf90-videos/Movies/Orion/10316.bk2.part02
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/MyGM/2K26_MyGMIntro.bk2" "223702860" "fc46f442213de3a68f7e2c46abe3afec1b789ca4d82da118e2ede2f9b67c2710" assets/reference/wwe2k26/bf90-videos/Movies/MyGM/2K26_MyGMIntro.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/MyGM/2K26_MyGMIntro.bk2.part01 assets/reference/wwe2k26/bf90-videos/Movies/MyGM/2K26_MyGMIntro.bk2.part02
reassemble_one "assets/reference/wwe2k26/bf57-videos/Movies/Orion/10116.bk2" "180431800" "510c5e64eaf82b3f361b9878661d6bec86db42f3f4c8a9b0aa0060295051affa" assets/reference/wwe2k26/bf57-videos/Movies/Orion/10116.bk2.part00 assets/reference/wwe2k26/bf57-videos/Movies/Orion/10116.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK210.bk2" "159271044" "7532e45f3dcce14c7022b6f905bcfe4909d6c0bcfeebcd4f84eecefa86f4bc18" assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK210.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK210.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK210.bk2" "156596652" "38d0f437c5749a315e45c016e6aa887156030fba49193936c15dcff4efd01dd6" assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK210.bk2.part00 assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK210.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf56-videos/Movies/Arena/Crowd_LED/Crowd_LED.bk2" "144030124" "9670139311f31eecf6851779f92314cae5e9835e117d644fe8b6757eb048ed7c" assets/reference/wwe2k26/bf56-videos/Movies/Arena/Crowd_LED/Crowd_LED.bk2.part00 assets/reference/wwe2k26/bf56-videos/Movies/Arena/Crowd_LED/Crowd_LED.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Orion/TheIsland_Intro.bk2" "126212732" "c6c166ecb06f1c05418cfe423ce572b2b2ee7aa38637e1a582de7875d675cc72" assets/reference/wwe2k26/bf90-videos/Movies/Orion/TheIsland_Intro.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Orion/TheIsland_Intro.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK000.bk2" "119155828" "1ee17ca618b463b0bb7613f1dadcd79b0f3cd4ae5fc51aea2b13deb86011d5a3" assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK000.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK000.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK000.bk2" "117854012" "be51b1193d1072b7dce42319cd562a55c82e70c7207d1ccb4eb59683c7cf0d83" assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK000.bk2.part00 assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK000.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK_Gauntlet_Win_CMPUNK.bk2" "108033272" "df2571bec049b596585c5c705a037a849d1e4892f27b2fd8bbea1c243e35fb81" assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK_Gauntlet_Win_CMPUNK.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK_Gauntlet_Win_CMPUNK.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK_Gauntlet_Win_CMPUNK.bk2" "106240392" "5bf4d6243dceca81cd0bde43939ea4913a86de10f8b29113d90d3fcdccc93929" assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK_Gauntlet_Win_CMPUNK.bk2.part00 assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK_Gauntlet_Win_CMPUNK.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK080.bk2" "105528428" "9a92ca73ed371941c65a7516e0db90597977e5447abe65ea44af89d45b77b688" assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK080.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK080.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK080.bk2" "103684716" "8184d3a5f0312bba907e1e886b1004287f5a5d06cfdcebd8d9b8768a43a6594d" assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK080.bk2.part00 assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK080.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/Outro.bk2" "102640540" "8f74a08a661518cd181e692ef28178eaa0d573cbeea1cd26ab68cad447fdfd7a" assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/Outro.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/Outro.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK_Gauntlet_Intro.bk2" "101930736" "d52da70e438a9b6a62c4eda5f0e3ec7dd5603182dfe91c53f4c7c0a3ee182036" assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK_Gauntlet_Intro.bk2.part00 assets/reference/wwe2k26/bf90-videos/Movies/Showcase/2K26/PNK_Gauntlet_Intro.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/Outro.bk2" "100770404" "ffcaea629fbdf158fa6ab893f4a7da890e676b9c8f79be6c59955b37737af57c" assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/Outro.bk2.part00 assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/Outro.bk2.part01
reassemble_one "assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK_Gauntlet_Intro.bk2" "100016984" "3e3fe99adc44dd07740a3990410db299628b93f48b70ca847e61e15eb3d95233" assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK_Gauntlet_Intro.bk2.part00 assets/reference/wwe2k26/bf56-videos/Movies/Showcase/2K26/PNK_Gauntlet_Intro.bk2.part01
exit $fail
