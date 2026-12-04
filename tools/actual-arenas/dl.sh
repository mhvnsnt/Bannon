#!/bin/bash
B=http://132.145.194.139/bannon
get(){ curl -sf --max-time 120 -o "glb/$2" "$B/$1" && echo "OK $2 $(stat -c%s glb/$2)" || echo "FAIL $1"; }
get assets/reference/wwe2k19/glb/arenas/arstadium00029.glb arstadium00029.glb
get assets/reference/wwe2k19/glb/arenas/arstadium00022.glb arstadium00022.glb
get assets/reference/wwe2k19/glb/arenas/arstadium00011.glb arstadium00011.glb
get assets/reference/wwe2k19/glb/arenas/arfloor00062.glb arfloor00062.glb
get assets/reference/wwe2k19/glb/arenas/arentrance00105.glb arentrance00105.glb
get assets/reference/wwe2k19/glb/arenas/arentrance00018.glb arentrance00018.glb
get assets/reference/wwe2k19/glb/arenas/arceilinglight00007.glb arceilinglight00007.glb
for f in ring_mat apron01 apron01_sd2024 corner_post led_corner_post turnbuckle turnbuckle_cover rope barricade_modern_led barricade_full_a barricade_full_b arena_chair stadium_chair floor floor_mattress titantron led_apron; do
  get "assets/reference/wwe2k26/glb/arena/$f.glb" "2k26_$f.glb"
done
get assets/ring/bannon_ring.glb bannon_ring.glb
