#!/bin/bash
T=$(grep '^GITHUB_PERSONAL_ACCESS_TOKEN=' ~/workspace/mpersona-scaffold/.env | cut -d= -f2-)
B="https://raw.githubusercontent.com/mhvnsnt/Bannon/muse/web-upgrade"
get() { # path [expected-sha]
  local p="$1" want="$2" f
  f=$(basename "$p")
  curl -sL -H "Authorization: Bearer $T" -o "$f" "$B/$p" || { echo "FAIL curl $p"; return 1; }
  local got
  got=$(git hash-object "$f" 2>/dev/null || python3 -c "import hashlib,sys; d=open(sys.argv[1],'rb').read(); print(hashlib.sha1(b'blob '+str(len(d)).encode()+b'\0'+d).hexdigest())" "$f")
  if [ -n "$want" ]; then
    [ "$got" = "$want" ] && echo "OK   $p ($got)" || echo "MISMATCH $p got=$got want=$want"
  else
    echo "GOT  $p sha=$got size=$(stat -c%s "$f")"
  fi
}
get BANNON_v150.html 06f56ef63a6e1711f029c2d2cd7fa043d7b7d750
get BANNON_v150.src.html 0e812ff21c16c4791a20c1f2ef0665bcd045395c
get tools/retarget/retarget-core.js 950f18f5f436032fef44f16c3f02cf61afe77ac3
get tools/retarget/verify_retarget.cjs 484e9a0bc0a5655cb1fd12a27c626a6b6535a416
get tools/bricks-2k26/BANNON_RETARGET.html d775666f8a12fdb218a2bde2341796a18f7108a4
get assets/moves/2k26/clip-joint-hashes.json 812b6d54b0d1087f92fb9f256e92940c32993994
get assets/moves/combat_clip_map.json 57bdefe89eb66457bd33b1cc5354a50c050e4f83
get assets/moves/2k26/clip-catalog.json
get assets/moves/2k26/move-clip-linkage.json
get assets/moves/2k26/nonmove-motion-clips.json
get assets/moves/2k26/adefs-catalog.json
get assets/moves/2k26/motion-areas.json
get assets/moves/2k26/linkage-index.json
unset T
