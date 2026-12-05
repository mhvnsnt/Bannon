import sys, struct, csv, bisect
from capstone import Cs, CS_ARCH_ARM64, CS_MODE_LITTLE_ENDIAN
so=sys.argv[1]; targets={int(x,16) for x in sys.argv[3:]}
data=open(so,'rb').read()
e_phoff,=struct.unpack_from('<Q',data,0x20)
e_phentsize,e_phnum=struct.unpack_from('<HH',data,0x36)
segs=[]
for i in range(e_phnum):
    off=e_phoff+i*e_phentsize
    (t,fl,po,va,pa,fsz,msz,al)=struct.unpack_from('<IIQQQQQQ',data,off)
    if t==1: segs.append((po,va,fsz,fl))
def o2v(off):
    for po,va,fsz,fl in segs:
        if po<=off<po+fsz: return va+(off-po)
    return None
def v2o(va):
    for po,va0,fsz,fl in segs:
        if va0<=va<va0+fsz: return po+(va-va0)
    return None
rows=[]
with open('/home/hatch/workspace/mdickie-181-dump/method_map.csv') as f:
    for r in csv.DictReader(f):
        try: va=int(r['address'],16)
        except: continue
        rows.append((va,r['type'],r['method']))
rows.sort(); vas=[r[0] for r in rows]
def cont(va):
    i=bisect.bisect_right(vas,va)-1
    return rows[i] if i>=0 else None
text=[s for s in segs if s[3]&1][0]
po,va,fsz,fl=text
code=data[po:po+fsz]
md=Cs(CS_ARCH_ARM64, CS_MODE_LITTLE_ENDIAN); md.detail=False
for base in range(0,len(code),0x100000):
    chunk=code[base:base+0x100000]
    for ins in md.disasm(chunk, va+base):
        if ins.mnemonic=='bl':
            try: tgt=int(ins.op_str.lstrip('#'),0)
            except: continue
            if tgt in targets:
                c=cont(ins.address)
                print(f'BL to {tgt:#x} at file {v2o(ins.address):#x} VA {ins.address:#x} in {c[1]}.{c[2][:110] if c else "?"}', flush=True)
    del chunk
print("done")
