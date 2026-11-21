import glob, struct
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
def dump(start, end, label, cols=8):
    print(f"===== {label} (ROM 0x{start:x}..0x{end:x}) =====")
    vals=struct.unpack_from(f'>{(end-start)//2}H', rom, start)
    for i in range(0, len(vals), cols):
        row=vals[i:i+cols]
        print(f"  0x{start+i*2:07x}: " + " ".join(f"{v:04x}" for v in row))
dump(0x41180, 0x41280, "hand tables region")
dump(0x43580, 0x43800, "consecutive-runs region")
