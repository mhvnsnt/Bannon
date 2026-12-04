import glob, re
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def scan(rom_start, rom_end, ram_base, label):
    ins=list(md.disasm(rom[rom_start:rom_end], ram_base))
    for idx,i in enumerate(ins):
        if i.mnemonic=='lui':
            m=re.match(r'(\$\w+), 0x(800[45])', i.op_str)
            if not m: continue
            reg, base = m.group(1), int(m.group(2),16)<<16
            for j in range(idx+1, min(idx+12, len(ins))):
                i2=ins[j]
                m2=re.match(r'(lw|lh|lhu|lb|lbu)\s+(\$\w+), (-?0x[0-9a-f]+|-?\d+)\('+re.escape(reg)+r'\)', i2.op_str)
                if m2:
                    off=m2.group(3)
                    off=int(off,16) if off.startswith(('0x','-0x')) else int(off)
                    addr=(base+off)&0xFFFFFFFF
                    if 0x80042800<=addr<=0x80043000:
                        print(f"{label} 0x{i.address:08x}: lui {reg},0x{base>>16:x} ; 0x{i2.address:08x}: {i2.mnemonic} {i2.op_str} -> RAM 0x{addr:08x} (ROM 0x{addr-0x7ffff400:07x})")
                    break
scan(0x1000, 0x4BF40, 0x80000400, "main")
scan(0xE11A0, 0xE11A0+0x80000, 0x800E6AF0, "seg3")
