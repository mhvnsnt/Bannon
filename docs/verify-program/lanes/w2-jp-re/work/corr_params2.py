import json, struct, os, collections
os.environ['VPW2_DIR']='/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2/extracted'
from vpw2_moveset import MOVESET_DIR, RAW_DIR
from vpw2_params import unpack_params
man=json.loads((MOVESET_DIR/'params_moveset_manifest.json').read_text())
dec=json.load(open('decoded_movesets.json'))
style={w['wrestler_id4']:w['style'] for w in dec['wrestlers']}
onehot={1:'wrestling',2:'combo',4:'shoot'}
bad=0
for p in man['pairs']:
    if p['kind']!='params': continue
    data=(RAW_DIR/f"{p['file_id']}.bin").read_bytes()
    temp,raw=unpack_params(data)
    s=onehot.get(temp[47]&7)
    if s!=style[p['wrestler_id4']]:
        bad+=1
        print("MISMATCH", p['wrestler_id4'], temp[47]&7, style[p['wrestler_id4']])
print(f"style via (temp[47]&7) one-hot: {98-bad}/98 match moveset-length style")
# distribution of temp[46] and field41 high16
hi=collections.Counter(); t46=collections.Counter(); other=collections.Counter()
for p in man['pairs']:
    if p['kind']!='params': continue
    data=(RAW_DIR/f"{p['file_id']}.bin").read_bytes()
    temp,raw=unpack_params(data)
    hi[raw[41]>>16]+=1
    t46[temp[46]]+=1
    other[temp[47]&0xF8]+=1
print("field41 high16:", {hex(k):v for k,v in hi.most_common(12)})
print("temp[46]:", {hex(k):v for k,v in t46.most_common(12)})
print("temp[47]&0xF8 (non-style bits):", {hex(k):v for k,v in other.most_common(12)})
# value ranges of all temp bytes
print("--- temp byte ranges ---")
temps=[]
for p in man['pairs']:
    if p['kind']!='params': continue
    data=(RAW_DIR/f"{p['file_id']}.bin").read_bytes()
    temp,raw=unpack_params(data)
    temps.append(temp)
for off in range(60):
    vals=[t[off] for t in temps]
    print(f"  temp[{off:2d}]: min {min(vals):3d} max {max(vals):3d} distinct {len(set(vals)):2d}")
