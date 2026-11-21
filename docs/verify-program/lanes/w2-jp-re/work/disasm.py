import sys, glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def show(rom_start, ram_base, nbytes, label):
    print(f"===== {label} ROM 0x{rom_start:x} RAM 0x{ram_base:x} =====")
    for ins in md.disasm(rom[rom_start:rom_start+nbytes], ram_base):
        print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
# main seg: RAM = ROM + 0x7FFFF400 ; 0x80005600 -> ROM 0x6200
show(0x5500, 0x80005100, 0x1200, "main moveset funcs")
