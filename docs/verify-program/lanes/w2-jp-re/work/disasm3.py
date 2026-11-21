import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def show(rom_start, ram_start, nbytes, label):
    print(f"===== {label} ROM 0x{rom_start:x} RAM 0x{ram_start:x} =====")
    for ins in md.disasm(rom[rom_start:rom_start+nbytes], ram_start):
        print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
# bit-writer 0x80004D60 -> ROM 0x5960 ; bit-reader 0x80004F64 -> ROM 0x5B64
show(0x5960, 0x80004D60, 0x204, "bit-writer 0x80004D60")
show(0x5B64, 0x80004F64, 0x200, "bit-reader 0x80004F64")
