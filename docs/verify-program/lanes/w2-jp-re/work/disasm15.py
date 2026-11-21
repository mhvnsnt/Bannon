import glob, re
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
# encoder write sequence: 0x80005d78 to end of function (~0x8000632c is moveset decoder start)
ins=list(md.disasm(rom[0x6978:0x6F2C], 0x80005D78))
# track: sw $sN, 0x10($sp) sets width register; lbu/lh/lw $v0, 0xNN($sp) sets source
regs={}
writes=[]
cur_src=None
cur_w=None
for i in ins:
    m=re.match(r'\$(s\d), \$zero, (\d+)', i.op_str)
    if i.mnemonic=='addiu' and m:
        regs[m.group(1)]=int(m.group(2))
    m=re.match(r'\$(v0|v1), 0x([0-9a-f]+)\(\$sp\)', i.op_str)
    if i.mnemonic in ('lbu','lb','lh','lhu','lw') and m:
        cur_src=(i.mnemonic, int(m.group(2),16))
    m=re.match(r'\$(s\d), 0x10\(\$sp\)', i.op_str)
    if i.mnemonic=='sw' and m:
        cur_w=regs.get(m.group(1))
    if i.mnemonic=='sw' and i.op_str.startswith('$zero, 0x10'):
        cur_w=0
    if i.mnemonic=='jal' and '0x80004d60' in i.op_str:
        writes.append((cur_w, cur_src))
        cur_src=None
cur_w=None
print(f"{len(writes)} bit-writer calls (first = init)")
for n,(w,src) in enumerate(writes):
    if src:
        print(f"  write {n:2d}: {w} bits <- {src[0]} sp+0x{src[1]:x} (temp+{src[1]-0x18})")
    else:
        print(f"  write {n:2d}: {w} bits <- INIT/unknown")
tot=sum(w for w,_ in writes[1:] if w)
print(f"total payload bits: {tot}")
