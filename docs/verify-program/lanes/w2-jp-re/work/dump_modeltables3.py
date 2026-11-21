import glob, struct
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
def u16(off): return struct.unpack_from('>H', rom, off)[0]
# Table entries are 72 bytes (36 u16). Entry at 0x435AC. Walk backward/forward
# in 72-byte steps, checking the signature: 17 consecutive IDs + 0000 0000 + 2 IDs.
def is_entry(off):
    vals=[u16(off+i*2) for i in range(36)]
    # first 17 consecutive?
    run=all(vals[i+1]==vals[i]+1 for i in range(16))
    zeros=(vals[17]==0 and vals[18]==0)
    tail=(vals[19]==vals[0]-1 and vals[20]==vals[0]-2)
    rest=all(v==0 for v in vals[21:])
    return run and zeros and tail and rest, vals
print("walking backward from 0x435AC:")
off=0x435AC
while True:
    off-=0x48
    ok,vals=is_entry(off)
    print(f"  0x{off:07x}: {'ENTRY' if ok else 'no'} first={vals[0]:04x}" + ("" if ok else f" vals={['%04x'%v for v in vals[:6]]}"))
    if not ok or off<0x43000: break
print("walking forward from 0x435AC:")
off=0x435AC
count=0
while True:
    ok,vals=is_entry(off)
    print(f"  0x{off:07x}: {'ENTRY' if ok else 'no'} group=0x{vals[0]-2:04x}..0x{vals[0]+16:04x}" + ("" if ok else f" vals={['%04x'%v for v in vals[:8]]}"))
    if not ok: break
    count+=1
    off+=0x48
    if count>80: break
print(f"consecutive entries: {count}")
