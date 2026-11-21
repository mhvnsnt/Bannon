#!/usr/bin/env python3
"""Stage 5b: full-file survey of CAMMoveData f10/f15/f18/f32/f54 values.
Determines element widths by distribution + follows f32 fields as uoffsets.
Usage: python3 stage5b_survey.py <CAMMoveData.jsfb>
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

d=open(sys.argv[1],'rb').read()
root_off=u32(d,0)
_,_,_,roff=read_vtable(d,root_off)
vp=root_off+roff[0]; vec=vp+u32(d,vp); count=u32(d,vec)
print(f"count={count}")

f10_u32_nonzero=0; f10_u32_vals=collections.Counter()
f10_u16_nonzero=0; f10_u8_nonzero=0
f15_u32=collections.Counter(); f15_pairs=collections.Counter()
f18_u32=collections.Counter()
f32_shapes=collections.defaultdict(collections.Counter)
f32_f1tgt=collections.Counter(); f32_f2tgt=collections.Counter()
f54_vals=collections.defaultdict(collections.Counter)
f32_examples={}
for i in range(count):
    epos=vec+4+4*i; tpos=epos+u32(d,epos)
    _,_,olen,offs=read_vtable(d,tpos)
    # f10: 7 elements
    if offs[10]:
        fp=tpos+offs[10]; tgt=fp+u32(d,fp)
        n=u32(d,tgt)
        assert n==7, (i,n)
        vals7=[u32(d,tgt+4+4*k) for k in range(7)]
        nz=[v for v in vals7 if v]
        if nz:
            f10_u32_nonzero+=1
            for v in nz: f10_u32_vals[v]+=1
        v16=[u16(d,tgt+4+2*k) for k in range(7)]
        if any(v16): f10_u16_nonzero+=1
        v8=list(d[tgt+4:tgt+11])
        if any(v8): f10_u8_nonzero+=1
    # f15: 2 elements as u32
    if offs[15]:
        fp=tpos+offs[15]; tgt=fp+u32(d,fp)
        n=u32(d,tgt)
        a,b=u32(d,tgt+4),u32(d,tgt+8)
        f15_u32[a]+=1; f15_u32[b]+=1
        f15_pairs[(a,b)]+=1
    # f18: 1 element as u32
    if offs[18]:
        fp=tpos+offs[18]; tgt=fp+u32(d,fp)
        n=u32(d,tgt)
        f18_u32[u32(d,tgt+4)]+=1
    # f32 sub-table
    if offs[32]:
        fp=tpos+offs[32]; tgt=fp+u32(d,fp)
        _,vl,ol,of=read_vtable(d,tgt)
        shape=(vl,ol,len(of))
        vals={}
        for fi,fo in enumerate(of):
            if fo==0: continue
            # size to next higher rel or olen
            nxt=[x for x in of if x>fo]+[ol]
            sz=min(nxt)-fo
            p=tgt+fo
            if sz==1: v=d[p]
            elif sz==2: v=u16(d,p)
            elif sz==4: v=u32(d,p)
            elif sz==8: v=u64(d,p)
            else: v=d[p:p+sz].hex()
            vals[fi]=v
        f32_shapes[shape][tuple(sorted(vals.items()))]+=1
        if shape not in f32_examples:
            f32_examples[shape]=(i,vals,tgt)
        # follow f1/f2 as uoffsets: read u32 count at target
        for fi in (1,2):
            if fi in vals and isinstance(vals[fi],int) and vals[fi]<100000:
                t2=tgt+of[fi]+vals[fi]
                if t2+4<=len(d):
                    c=u32(d,t2)
                    (f32_f1tgt if fi==1 else f32_f2tgt)[('count?',c if c<10000 else 'BIG')]+=1
    # f54 sub-table
    if offs[54]:
        fp=tpos+offs[54]; tgt=fp+u32(d,fp)
        _,vl,ol,of=read_vtable(d,tgt)
        for fi,fo in enumerate(of):
            if fo==0: continue
            nxt=[x for x in of if x>fo]+[ol]
            sz=min(nxt)-fo
            p=tgt+fo
            if sz==1: v=d[p]
            elif sz==2: v=u16(d,p)
            elif sz==4: v=u32(d,p)
            elif sz==8: v=u64(d,p)
            else: v=d[p:p+sz].hex()
            f54_vals[(vl,ol,fi)][v]+=1

print(f"f10 as 7xu32: records with any nonzero = {f10_u32_nonzero}/{count}")
print(f"  distinct nonzero u32 values: {len(f10_u32_vals)} top: {f10_u32_vals.most_common(10)}")
print(f"f10 as 7xu16: nonzero records = {f10_u16_nonzero}; as 7xu8: {f10_u8_nonzero}")
print(f"f15 u32 values: distinct={len(f15_u32)} top={f15_u32.most_common(12)}")
print(f"f15 pairs: distinct={len(f15_pairs)} top={f15_pairs.most_common(8)}")
print(f"f18 u32 values: distinct={len(f18_u32)} top={f18_u32.most_common(12)}")
print("f32 shapes:")
for shape, c in f32_shapes.items():
    print(f"  shape {shape}: {sum(c.values())} records, distinct value-tuples={len(c)}, top={c.most_common(5)}")
print(f"f32 f1-as-uoffset target counts: {f32_f1tgt.most_common(8)}")
print(f"f32 f2-as-uoffset target counts: {f32_f2tgt.most_common(8)}")
print("f54 value dists (top 5 each):")
for k in sorted(f54_vals):
    print(f"  f54 shape-field {k}: distinct={len(f54_vals[k])} top={f54_vals[k].most_common(5)}")
print("f32 examples:", {str(k): v for k,v in list(f32_examples.items())[:6]})
