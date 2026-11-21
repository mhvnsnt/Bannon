import glob, struct
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
def u16(off): return struct.unpack_from('>H', rom, off)[0]
# Signature A: 72-byte entry, 17 consecutive IDs then 00 00 then (first-1),(first-2)
print("=== Signature A (72B body-set entries) ===")
hits=[]
for off in range(0x1000, len(rom)-72, 2):
    v0=u16(off)
    if not (0x91E<=v0<=0x1A8F): continue
    vals=[u16(off+i*2) for i in range(21)]
    if all(vals[i+1]==vals[i]+1 for i in range(16)) and vals[17]==0 and vals[18]==0 and vals[19]==v0-1 and vals[20]==v0-2:
        hits.append(off)
print(f"{len(hits)} hits: {[hex(h) for h in hits]}")
# Signature B: 36-byte entries containing 0x1303 and 0x1a32/0x1a34
print("=== Signature B (36B attire entries w/ 0x1303) ===")
hitsB=[]
for off in range(0x1000, len(rom)-36, 2):
    vals=[u16(off+i*2) for i in range(18)]
    if 0x1303 in vals and 0x1A32 in vals and vals[-1]==0:
        hitsB.append(off)
print(f"{len(hitsB)} hits: {[hex(h) for h in hitsB[:40]]}")
