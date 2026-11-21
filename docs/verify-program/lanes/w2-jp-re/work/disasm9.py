import glob, re
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
ins=list(md.disasm(rom[0x5DCC:0x5DCC+0x800], 0x800051CC))
fields=[]
cur_a1=None; cur_a2=None
pending=None
for i in ins:
    if i.mnemonic=='jr' and i.op_str=='$ra':
        print(f"helper ends at 0x{i.address:08x}")
        break
    m=re.match(r'\$a1, \$zero, (\d+)', i.op_str)
    if i.mnemonic=='addiu' and m: cur_a1=int(m.group(1))
    m=re.match(r'\$a2, \$zero, (\d+)', i.op_str)
    if i.mnemonic=='addiu' and m: cur_a2=int(m.group(1))
    if i.mnemonic=='jal' and '0x80004f64' in i.op_str:
        pending=[cur_a1, cur_a2, None, f"0x{i.address:08x}"]
        fields.append(pending)
    elif pending is not None and pending[2] is None:
        # store of $v1/$v0 after the call
        mm=re.match(r'\$(v1|v0), (0x[0-9a-f]+|-?\d+)?\(\$s1\)', i.op_str)
        if i.mnemonic in ('sb','sh','sw') and mm:
            off=mm.group(2)
            off=int(off,16) if off and off.startswith('0x') else (int(off) if off else 0)
            pending[2]=(i.mnemonic, off)
        elif i.mnemonic=='move' and '$v1' in i.op_str:
            pending[2]=('move', i.op_str)
print(f"{len(fields)} bit-reader calls")
tot=0
for n,(b,a2,dst,addr) in enumerate(fields):
    tot+=b or 0
    print(f"  call {n:2d} @ {addr}: {b} bits (a2={a2}) -> {dst}")
print(f"total bits: {tot} = {tot/8:.1f} bytes (params file is 30 bytes = 240 bits)")
