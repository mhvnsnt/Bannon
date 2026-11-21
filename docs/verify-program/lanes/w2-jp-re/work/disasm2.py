import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def show(rom_start, ram_start, nbytes, label):
    print(f"===== {label} ROM 0x{rom_start:x} RAM 0x{ram_start:x} =====")
    for ins in md.disasm(rom[rom_start:rom_start+nbytes], ram_start):
        print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
# main: RAM = ROM + 0x7FFFF400. Func around 0x80005644: start a bit earlier, ROM 0x5E00 -> RAM 0x80005200
show(0x5E00, 0x80005200, 0x1400, "main moveset code 0x80005200-0x80006600")
