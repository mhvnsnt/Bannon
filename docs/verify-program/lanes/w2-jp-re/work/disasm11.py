import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
print("===== bit-reader tail 0x80005100-0x800051cc =====")
for ins in md.disasm(rom[0x5D00:0x5DCC], 0x80005100):
    print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
print("===== params encoder head 0x8000593c-0x800059c0 =====")
for ins in md.disasm(rom[0x653C:0x65C0], 0x8000593C):
    print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
