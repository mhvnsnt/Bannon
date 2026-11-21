import json, struct
from pathlib import Path
import os
os.environ['VPW2_DIR']='/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2/extracted'
from vpw2_moveset import MOVESET_DIR, RAW_DIR
from vpw2_params import unpack_params
man=json.loads((MOVESET_DIR/'params_moveset_manifest.json').read_text())
dec=json.load(open('decoded_movesets.json'))
style={w['wrestler_id4']:w['style'] for w in dec['wrestlers']}
# collect temp buffers per wrestler
temps={}
for p in man['pairs']:
    if p['kind']!='params': continue
    data=(RAW_DIR/f"{p['file_id']}.bin").read_bytes()
    temp,raw=unpack_params(data)
    temps[p['wrestler_id4']]=(temp,raw)
# For each temp byte offset, check if its value perfectly predicts style
import collections
for off in range(60):
    vals=collections.defaultdict(set)
    for wid,(temp,raw) in temps.items():
        vals[temp[off]].add(style[wid])
    # perfect predictor: each byte value maps to exactly one style AND all 3 styles separated
    if all(len(v)==1 for v in vals.values()) and len(set().union(*vals.values()))==3:
        print(f"temp[{off}] PERFECTLY predicts style: {dict(vals)}")
# also check raw fields
print("--- raw field style correlation ---")
for idx in range(44):
    vals=collections.defaultdict(set)
    for wid,(temp,raw) in temps.items():
        vals[raw[idx]].add(style[wid])
    if all(len(v)==1 for v in vals.values()) and len(set().union(*vals.values()))==3:
        print(f"raw field {idx} PERFECTLY predicts style: {dict(vals)}")
# show the discarded 3-bit field (raw[0]) distribution vs style
print("--- raw[0] (discarded 3-bit) vs style ---")
vals=collections.defaultdict(set)
for wid,(temp,raw) in temps.items():
    vals[raw[0]].add(style[wid])
print(dict(vals))
# temp u16s at 28,32,40,42,44,46 vs style
for off in (28,32,40,42,44,46):
    vals=collections.defaultdict(set)
    for wid,(temp,raw) in temps.items():
        vals[struct.unpack_from('>H',temp,off)[0]].add(style[wid])
    print(f"temp u16[{off}]: {len(vals)} distinct values")
