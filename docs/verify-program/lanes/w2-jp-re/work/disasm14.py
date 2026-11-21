import glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
print("===== bit-writer 0x80004d60 =====")
for ins in md.disasm(rom[0x5960:0x5960+0x120], 0x80004D60):
    print(f"0x{ins.address:08x}: {ins.bytes.hex()}  {ins.mnemonic:8s} {ins.op_str}")
