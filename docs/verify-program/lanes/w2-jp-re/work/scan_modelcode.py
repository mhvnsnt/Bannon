import glob, re
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def scan(rom_start, rom_end, ram_base, label, targets):
    ins=list(md.disasm(rom[rom_start:rom_end], ram_base))
    hits=[]
    for i in ins:
        m=re.search(r', 0x([0-9a-f]+)$', i.op_str)
        if m and int(m.group(1),16) in targets:
            hits.append((i.address, i.mnemonic, i.op_str))
    print(f"{label}: {len(hits)} hits for {sorted(hex(t) for t in targets)}")
    for a,mn,op in hits:
        print(f"  0x{a:08x}: {mn:8s} {op}")
scan(0x1000, 0x4BF40, 0x80000400, "main", {0x6b, 0x91e, 0x13, 0x31})
scan(0xE11A0, 0xE11A0+0x80000, 0x800E6AF0, "seg3", {0x6b, 0x91e, 0x13, 0x31})
