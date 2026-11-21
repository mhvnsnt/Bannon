import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
# seg3: RAM 0x800E6AF0 = ROM 0xE11A0. Scan backwards from 0x8014D294 to find function start.
# RAM 0x8014C000 -> ROM 0x146740
def show(rom_start, ram_start, nbytes, label):
    print(f"===== {label} =====")
    for ins in md.disasm(rom[rom_start:rom_start+nbytes], ram_start):
        print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
show(0x146740, 0x8014C000, 0x1400, "seg3 0x8014C000-0x8014D400")
