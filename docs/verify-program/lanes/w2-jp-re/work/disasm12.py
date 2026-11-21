import glob, struct, re
from capstone import *
rom=open(glob.glob('/home/hatch/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/*.z64')[0],'rb').read()
md=Cs(CS_ARCH_MIPS, CS_MODE_MIPS32+CS_MODE_BIG_ENDIAN)
jt=struct.unpack('>50I', rom[0x4B400:0x4B400+200])
# decoder region: 0x80006608..0x80006c00 -> ROM 0x7208..0x7800
ins=list(md.disasm(rom[0x7208:0x7800], 0x80006608))
byaddr={i.address:i for i in ins}
# For each case, walk from its start until a jump to the epilogue (0x80006b44..0x80006b50) or jr
EPI=set(range(0x80006b44,0x80006b54,4))
for c,a in enumerate(jt):
    # find temp reads: lbu/lh/lw with ($sp) offset, and andi masks
    reads=[]; masks=[]
    addr=a
    steps=0
    while steps<60:
        i=byaddr.get(addr)
        if i is None: break
        m=re.search(r'0x([0-9a-f]+)\(\$sp\)', i.op_str)
        if i.mnemonic in ('lbu','lb','lh','lhu','lw') and m:
            off=int(m.group(1),16)
            reads.append(f"{i.mnemonic} sp+0x{off:x} (temp+{off-0x10})")
        if i.mnemonic=='andi':
            masks.append(i.op_str.split(', ')[-1])
        # stop at jump to epilogue
        if i.mnemonic in ('j','b','beqz','bnez','bnel','beql') :
            tgt=None
            mm=re.search(r'0x([0-9a-f]+)', i.op_str)
            if mm: tgt=int(mm.group(1),16)
            if tgt in EPI or (tgt and 0x80006b44<=tgt<=0x80006b50):
                break
        addr+=4; steps+=1
    print(f"case {c:2d} @ 0x{a:08x}: reads={reads} masks={masks}")
