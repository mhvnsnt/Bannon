import glob, struct
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
def show(rom_start, ram_start, nbytes, label):
    print(f"===== {label} =====")
    for ins in md.disasm(rom[rom_start:rom_start+nbytes], ram_start):
        print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
# helper 0x800051CC -> ROM 0x5DCC
show(0x5DCC, 0x800051CC, 0x180, "params unpack helper 0x800051CC")
# jump table for params decoder at RAM 0x8005A800 -> ROM 0x5AC00
jt=struct.unpack('>50I', rom[0x5AC00:0x5AC00+200])
print("params decoder jump table (50 cases):")
for i,a in enumerate(jt):
    print(f"  case {i}: 0x{a:08x}")
