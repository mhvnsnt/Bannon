import glob, re
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
ins=list(md.disasm(rom[0x5DCC:0x5DCC+0x800], 0x800051CC))
def imm(s):
    return int(s,16) if s.startswith('0x') else int(s)
fields=[]; cur_a1=None
pending=None
for i in ins:
    if i.mnemonic=='jr' and i.op_str=='$ra': break
    m=re.match(r'\$a1, \$zero, (0x[0-9a-f]+|\d+)', i.op_str)
    if i.mnemonic=='addiu' and m: cur_a1=imm(m.group(1))
    if i.mnemonic=='jal' and '0x80004f64' in i.op_str:
        pending=[cur_a1, None, f"0x{i.address:08x}"]
        fields.append(pending)
    elif pending is not None and pending[1] is None:
        mm=re.match(r'\$(v1|v0), (0x[0-9a-f]+|-?\d+)?\(\$s1\)', i.op_str)
        if i.mnemonic in ('sb','sh','sw') and mm:
            off=mm.group(2)
            off=imm(off) if off and off.startswith('0x') else (int(off) if off else 0)
            pending[1]=(i.mnemonic, off)
print(f"{len(fields)} bit-reader calls (call 0 = init)")
tot=0
for n,(b,dst,addr) in enumerate(fields):
    if n==0: 
        print(f"  call  0 @ {addr}: INIT")
        continue
    tot+=b
    print(f"  call {n:2d} @ {addr}: {b:2d} bits -> {dst}")
print(f"total payload bits: {tot} (params file = 240 bits, slack = {240-tot})")
