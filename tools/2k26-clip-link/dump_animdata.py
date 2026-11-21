#!/usr/bin/env python3
"""Dump MotionAreaData.jsfb / GameAnimData.jsfb records: all fields as
scalars + uoffset-target probes. Usage: dump_animdata.py <file.jsfb>
"""
import struct, sys, json, collections

def u32(d,o): return struct.unpack_from('<I',d,o)[0]
def i32(d,o): return struct.unpack_from('<i',d,o)[0]
def u16(d,o): return struct.unpack_from('<H',d,o)[0]
def u64(d,o): return struct.unpack_from('<Q',d,o)[0]

def read_vtable(d,tpos):
    so=i32(d,tpos); vt=tpos-so
    vlen,olen=struct.unpack_from('<HH',d,vt)
    nf=(vlen-4)//2
    offs=struct.unpack_from(f'<{nf}H',d,vt+4) if nf else ()
    return vt,vlen,olen,list(offs)

def try_string(d,o):
    if o+4>len(d): return None
    n=u32(d,o)
    if n==0 or n>512 or o+4+n>=len(d): return None
    try: s=d[o+4:o+4+n].decode('utf-8')
    except UnicodeDecodeError: return None
    if all(32<=ord(c)<127 for c in s) and d[o+4+n]==0: return s
    return None

d=open(sys.argv[1],'rb').read()
root_off=u32(d,0)
fid=d[4:8]
print(f"file={sys.argv[1]} size={len(d)} id={fid} root_off={root_off}")
vt,vlen,olen,offs=read_vtable(d,root_off)
print(f"root vtable: vlen={vlen} olen={olen} offs={offs}")
# try each root field as vector-of-tables
for fi,fo in enumerate(offs):
    if fo==0: continue
    fp=root_off+fo
    # scalar candidates
    sz = (min([x for x in offs if x>fo]+[olen])-fo)
    raw=d[fp:fp+min(sz,8)]
    tgt=None
    try:
        if sz>=4:
            tgt=fp+u32(d,fp)
    except Exception: pass
    desc=f"root f{fi}: rel={fo} size={sz} raw={raw.hex()}"
    if tgt is not None and tgt+4<=len(d):
        cnt=u32(d,tgt)
        s=try_string(d,tgt)
        desc+=f" uoffset-> {tgt} first_u32={cnt} str={s!r}"
    print(desc)

# assume root f0 = vector of tables (MotionAreaData case)
if offs and offs[0]:
    vp=root_off+offs[0]; vec=vp+u32(d,vp); count=u32(d,vec)
    print(f"root f0 vector: count={count}")
    recs=[]
    for i in range(count):
        epos=vec+4+4*i; tpos=epos+u32(d,epos)
        _,vl,ol,of=read_vtable(d,tpos)
        vals={}
        for fi2,fo2 in enumerate(of):
            if fo2==0: continue
            nxt=[x for x in of if x>fo2]+[ol]
            sz2=min(nxt)-fo2
            p=tpos+fo2
            if sz2==1: v=d[p]
            elif sz2==2: v=u16(d,p)
            elif sz2==4: v=u32(d,p)
            elif sz2==8: v=u64(d,p)
            else: v=d[p:p+sz2].hex()
            vals[fi2]=v
        recs.append(vals)
    for r in recs[:15]:
        print("  rec:", r)
    print("  ...")
    for r in recs[-5:]:
        print("  rec:", r)
    # distributions per field
    for fi2 in sorted({k for r in recs for k in r}):
        vs=[r[fi2] for r in recs if fi2 in r]
        ints=[v for v in vs if isinstance(v,int)]
        print(f"  field {fi2}: present={len(vs)} distinct={len(set(vs))} min={min(ints) if ints else '-'} max={max(ints) if ints else '-'}")
    json.dump(recs, open(sys.argv[1]+'.records.json','w'))
    print(f"  wrote {sys.argv[1]}.records.json")
