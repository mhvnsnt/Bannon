import glob, struct
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
# scan for runs of u32 in [0x80006600, 0x80006c00)
LO, HI = 0x80006600, 0x80006C00
best=[]
run_start=None; run_len=0
for off in range(0, len(rom)-4, 4):
    v=struct.unpack_from('>I', rom, off)[0]
    if LO <= v < HI:
        if run_start is None:
            run_start=off; run_len=1
        else:
            run_len+=1
    else:
        if run_len>=10:
            best.append((run_start, run_len))
        run_start=None; run_len=0
print("runs of >=10 pointers into decoder range:", best)
for start, ln in best:
    print(f"--- ROM 0x{start:x} (RAM 0x{start+0x7FFFF400:08x}), len {ln} ---")
    vals=struct.unpack_from(f'>{ln}I', rom, start)
    for i,v in enumerate(vals):
        print(f"  [{i}] 0x{v:08x}")
