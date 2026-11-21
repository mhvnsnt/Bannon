import glob, struct
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
# pointer table at ROM 0x438CC; dump u32s until non-pointer
print("pointer table (ROM 0x438CC):")
for i in range(40):
    v=struct.unpack_from('>I', rom, 0x438CC+i*4)[0]
    if not (0x80040000<=v<0x80050000):
        print(f"  [{i}] 0x{v:08x} <- END (not a main-seg pointer)")
        break
    print(f"  [{i}] RAM 0x{v:08x} -> ROM 0x{v-0x7ffff400:07x}")
