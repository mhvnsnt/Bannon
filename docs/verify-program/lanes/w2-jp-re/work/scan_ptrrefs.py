import glob, re
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
# Find code that loads from RAM 0x80042CCC (pointer table) or 0x800429AC (body table).
# Pattern: lui $r, 0x8004 followed within ~8 insns by lw/lh with offset 0x29xx/0x2cxx.
def scan(rom_start, rom_end, ram_base, label):
    ins=list(md.disasm(rom[rom_start:rom_end], ram_base))
    for idx,i in enumerate(ins):
        if i.mnemonic=='lui' and i.op_str.endswith(', 0x8004'):
            reg=i.op_str.split(',')[0]
            for j in range(idx+1, min(idx+10, len(ins))):
                i2=ins[j]
                m=re.match(r'(lw|lh|lhu|lb|lbu|sw|sh|sb)\s+\$\w+, (-?0x[0-9a-f]+|\d+)\('+re.escape(reg)+r'\)', i2.op_str)
                if m and i2.mnemonic in ('lw','lh','lhu'):
                    off=m.group(2)
                    off=int(off,16) if off.startswith('0x') else int(off)
                    if off<0: off+=0x10000
                    addr=0x80040000+off
                    if 0x80042900<=addr<=0x80042e00:
                        print(f"{label} 0x{i.address:08x}: lui {reg},0x8004 ; 0x{i2.address:08x}: {i2.mnemonic} {i2.op_str} -> RAM 0x{addr:08x} (ROM 0x{addr-0x7ffff400:07x})")
scan(0x1000, 0x4BF40, 0x80000400, "main")
scan(0xE11A0, 0xE11A0+0x80000, 0x800E6AF0, "seg3")
