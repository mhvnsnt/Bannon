import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def show(rom_start, ram_start, nbytes, label):
    print(f"===== {label} =====")
    for ins in md.disasm(rom[rom_start:rom_start+nbytes], ram_start):
        print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
# seg3: RAM 0x800E6AF0 = ROM 0xE11A0. 0x8014D294 -> ROM 0x147A44 ; 0x8014D59C -> ROM 0x147D4C
show(0x147A44-0x200, 0x8014D094, 0x600, "seg3 around bitpacking_main ref 0x8014D294")
show(0x147D4C-0x200, 0x8014D39C, 0x600, "seg3 around movemod_pointers ref 0x8014D59C")
