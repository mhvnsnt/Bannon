import glob, struct
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
# scan for runs of >=8 consecutive u16 values in [0x91E, 0x1A8F] (model file IDs)
LO, HI = 0x91E, 0x1A8F
runs=[]
run_start=None; run_len=0
for off in range(0, len(rom)-2, 2):
    v=struct.unpack_from('>H', rom, off)[0]
    if LO <= v <= HI:
        if run_start is None:
            run_start=off; run_len=1
        else:
            run_len+=1
    else:
        if run_len>=8:
            runs.append((run_start, run_len))
        run_start=None; run_len=0
print(f"{len(runs)} runs of >=8 u16 model IDs:")
for s,l in runs:
    vals=struct.unpack_from(f'>{min(l,24)}H', rom, s)
    print(f"  ROM 0x{s:07x} len {l}: {[hex(v) for v in vals[:12]]}{'...' if l>12 else ''}")
