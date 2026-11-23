import sys, struct
sys.path.insert(0, '/home/hatch/workspace/joemashups-convert-wave3e')
from mcd import MCD

path = '/home/hatch/workspace/joemashups-convert-wave3e/extracted/Stephanie_2002/Stephanie McMahon RAW March 25, 2002/BaseModel/baseModel.mcd'
m = MCD(path)
d = m.d
for mm in m.models:
    name = mm.get('name')
    s = mm.get('skin')
    if not s:
        continue
    nv = mm['verts']; n = s['influences']
    used = 4 + nv*n*2 + nv*n + nv*4
    # trailing starts after skin block: skin starts at t0 (idx_off-4)
    t0 = s['idx_off'] - 4
    trail_start = t0 + used
    rem = mm.get('skin_remainder')
    print(f"== {name}: nv={nv} n={n} remainder={rem}")
    if rem and 0 < rem <= 200:
        print(f"   trailing bytes: {d[trail_start:trail_start+rem].hex()}")
    elif rem and rem > 200:
        # first 128 bytes as u32s and floats
        seg = d[trail_start:trail_start+128]
        u32s = struct.unpack('<32I', seg)
        print(f"   first 32 u32s: {u32s}")
        f32s = struct.unpack('<32f', seg)
        print(f"   first 32 f32s: {[round(x,4) for x in f32s]}")
