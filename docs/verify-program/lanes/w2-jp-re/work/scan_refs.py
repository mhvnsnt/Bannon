import struct, glob
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()

TABLES={
 0x8003C8E0:'movegroup_wrestling',
 0x8003CEDC:'movegroup_combo',
 0x8003D4EC:'movegroup_shoot',
 0x8003D930:'bitpacking_main',
 0x8003DA3C:'movemods_first_entries',
 0x8003DB48:'master_movemods',
 0x8003EA8C:'movemod_pointers',
 0x8003EFE4:'wrestler_defs',  # ROM 0x3FBE4
}
# code segments: (rom_start, rom_end, ram_base)
SEGS=[
 (0x1000,0x3A730,0x80000400,'main'),
 (0x4BF40,0x71A90,0x800E6AF0,'seg0_menus1'),
 (0x71A90,0x84710,0x80119450,'seg1_cut'),
 (0x84710,0xE11A0,0x80119450,'seg2_menus2'),
 (0xE11A0,0x152DF0,0x800E6AF0,'seg3_game'),
]
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
md.detail=True

def s16(v): return v-0x10000 if v>=0x8000 else v

for rs,re_,rb,name in SEGS:
    code=rom[rs:re_]
    insns=list(md.disasm(code, rb))
    # map addr->insn index
    hits=[]
    for idx,ins in enumerate(insns):
        if ins.mnemonic=='lui' and ins.operands[1].imm in (0x8003,0x8004):
            reg=ins.operands[0].reg
            base=ins.operands[1].imm<<16
            # look at next 2 insns for addiu/ori on same reg
            for j in range(idx+1, min(idx+3, len(insns))):
                nx=insns[j]
                if nx.mnemonic in ('addiu','ori','addi') and len(nx.operands)>=2 and nx.operands[0].reg==reg and nx.operands[1].reg==reg:
                    off=nx.operands[2].imm
                    if nx.mnemonic=='ori':
                        addr=base+off
                    else:
                        addr=base+s16(off & 0xFFFF)
                    if addr in TABLES:
                        hits.append((ins.address, TABLES[addr], ins.mnemonic, nx.mnemonic, nx.address))
                    break
                if nx.mnemonic in ('lw','sw','lh','lhu','lb','lbu','sh','sb') and len(nx.operands)>=2:
                    # lw rt, off(base) where base==reg
                    try:
                        mem=nx.operands[1]
                        if mem.type==MIPS_OP_MEM and mem.mem.base==reg:
                            addr=base+s16(mem.mem.disp & 0xFFFF)
                            if addr in TABLES:
                                hits.append((ins.address, TABLES[addr], ins.mnemonic, nx.mnemonic, nx.address))
                    except Exception: pass
                    break
    print(f"== {name}: {len(hits)} refs")
    for h in hits:
        print(f"   RAM 0x{h[0]:08x} ({name}) -> {h[1]} via {h[2]}+{h[3]} @0x{h[4]:08x}")
