#!/usr/bin/env python3
"""Stage 4: extract the full CAMMoveData move list.
For each of the 14,999 entries: f0 name string, f1/f2/f3/f4 scalar values,
f5 u64, f10/f15/f18 vector lengths, f32/f35/f36/f54/f55 sub-table shapes.
Writes moveset-library-2k/work/cam_moves.json + prints a digest.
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

def field_size(offs, olen, fi):
    fo=offs[fi]
    nxt=[x for x in offs if x>fo]+[olen]
    return min(nxt)-fo

def scalar_val(d, fp, sz):
    if sz==1: return d[fp]
    if sz==2: return u16(d,fp)
    if sz==4: return u32(d,fp)
    if sz==8: return u64(d,fp)
    return d[fp:fp+sz].hex()

d=open(sys.argv[1],'rb').read()
root_off=u32(d,0)
_,_,_,roff=read_vtable(d,root_off)
vp=root_off+roff[0]; vec=vp+u32(d,vp); count=u32(d,vec)
print(f"count={count}")
moves=[]
f1dist=collections.Counter(); f3dist=collections.Counter()
f5seen=set(); f5dup=0
subshapes=collections.defaultdict(collections.Counter)
veclens=collections.defaultdict(collections.Counter)
for i in range(count):
    epos=vec+4+4*i; tpos=epos+u32(d,epos)
    _,_,olen,offs=read_vtable(d,tpos)
    rec={'i':i}
    # f0 name
    if offs[0]:
        fp=tpos+offs[0]; tgt=fp+u32(d,fp)
        rec['name']=try_string(d,tgt)
        if rec['name'] is None:
            rec['name_raw']=d[fp:fp+8].hex()
    else:
        rec['name']=None
    for fi in (1,2,3,4):
        if offs[fi]:
            sz=field_size(offs,olen,fi)
            # only read as scalar if size <= 8 and not a plausible uoffset target
            rec[f'f{fi}']=scalar_val(d,tpos+offs[fi],sz)
            rec[f'f{fi}_sz']=sz
    if offs[5]:
        sz=field_size(offs,olen,5)
        v=scalar_val(d,tpos+offs[5],sz)
        rec['f5']=v
        if v in f5seen: f5dup+=1
        f5seen.add(v)
    for fi in (10,15,18):
        if offs[fi]:
            fp=tpos+offs[fi]; tgt=fp+u32(d,fp)
            if tgt+4<=len(d):
                veclens[fi][u32(d,tgt)]+=1
                rec[f'f{fi}_len']=u32(d,tgt)
    for fi in (32,35,36,54,55):
        if offs[fi]:
            fp=tpos+offs[fi]; tgt=fp+u32(d,fp)
            try:
                _,vl,ol,of=read_vtable(d,tgt)
                subshapes[fi][(vl,ol,len(of))]+=1
                rec[f'f{fi}_shape']=(vl,ol,len(of))
            except Exception:
                subshapes[fi]['ERR']+=1
    moves.append(rec)
    if 'f1' in rec: f1dist[rec['f1']]+=1
    if 'f3' in rec: f3dist[rec['f3']]+=1

names=[m.get('name') for m in moves]
real=[n for n in names if n and n not in ('TBD','>>>>>','=>>>>')]
print(f"names: total={len(names)} none={sum(1 for n in names if n is None)} TBD={names.count('TBD')} '>>>>>'={names.count('>>>>>')} real={len(real)} distinct_real={len(set(real))}")
print("f5 u64: unique",len(f5seen),"dups",f5dup)
print("f1 distinct:",len(f1dist),"top:",f1dist.most_common(10))
print("f1 value range:",min(f1dist) if f1dist else None,max(f1dist) if f1dist else None)
print("f3 distinct:",len(f3dist),"top:",f3dist.most_common(10))
print("f3 value range:",min(f3dist) if f3dist else None,max(f3dist) if f3dist else None)
for fi in sorted(veclens):
    print(f"f{fi} vec-len dist (top 8):",veclens[fi].most_common(8))
for fi in sorted(subshapes):
    print(f"f{fi} sub-table shapes (top 5):",subshapes[fi].most_common(5))
json.dump(moves,open('cam_moves.json','w'))
print("wrote cam_moves.json")
# name pattern analysis
import re
numbered=re.compile(r'^(.*) (\d+)$')
base=collections.Counter()
for n in real:
    m=numbered.match(n)
    base[m.group(1) if m else n]+=1
print(f"distinct base names (number stripped): {len(base)}")
print("most-numbered bases:",base.most_common(15))
