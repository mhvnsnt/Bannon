import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
SEG3_ROM=0xE11A0; SEG3_RAM=0x800E6AF0
def show(ram, nbefore, nafter, label):
    romoff=SEG3_ROM+(ram-SEG3_RAM)
    print(f"===== {label} (RAM 0x{ram:08x}, ROM 0x{romoff:x}) =====")
    for ins in md.disasm(rom[romoff-nbefore*4:romoff+nafter*4], ram-nbefore*4):
        mark=">>>" if ins.address==ram else "   "
        print(f"{mark} 0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
show(0x801080D4, 30, 40, "costume ref 1")
show(0x80123940, 30, 40, "costume ref 2")
