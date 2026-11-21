import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def show(rom_start, ram_start, nbytes, label):
    print(f"===== {label} =====")
    for ins in md.disasm(rom[rom_start:rom_start+nbytes], ram_start):
        print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
# params encoder 0x8000593C -> ROM 0x653C ; params decoder 0x80006608 -> ROM 0x7208
show(0x653C, 0x8000593C, 0x3F0, "params encoder 0x8000593C")
show(0x7208, 0x80006608, 0x400, "params decoder 0x80006608")
