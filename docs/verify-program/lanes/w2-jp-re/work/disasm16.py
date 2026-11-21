import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def show(rom_start, ram_start, nbytes, label):
    print(f"===== {label} =====")
    for ins in md.disasm(rom[rom_start:rom_start+nbytes], ram_start):
        print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
show(0x73C4, 0x800067C4, 0x88, "case 8 (bitfield)")
show(0x744C, 0x8000684C, 0x5C, "case 9 (bitfield)")
show(0x754C, 0x8000694C, 0x60, "cases 15,16 (bitfield)")
show(0x7698, 0x80006A98, 0x10, "shared 0x80006a98")
show(0x7684, 0x80006A84, 0x1C, "case 35 (bitfield)")
show(0x773C, 0x80006B3C, 0x60, "case 49 + epilogue")
