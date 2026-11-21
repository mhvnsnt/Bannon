#!/usr/bin/env python3
"""Stage 5: dump the CONTENTS of CAMMoveData f10/f15/f18 vectors and
f32/f54/f55 sub-tables (SPEC gap G4). Stage 4 only recorded lengths/shapes;
this reads the actual values so we can join them to .clips clip IDs.

Usage: python3 stage5_subtables.py <CAMMoveData.jsfb> [sample_count]
Writes cam_subtables.json (per-record decoded values) + prints a digest.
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

def vec_raw(d, tpos, off):
    """Return (count, raw bytes after count) for a vector field."""
    fp=tpos+off; tgt=fp+u32(d,fp)
    n=u32(d,tgt)
    return n, tgt+4

def read_vec_elems(d, data_off, n, width, count_hint=None):
    """Read n elements of `width` bytes as unsigned ints."""
    fmt={1:'B',2:'H',4:'I',8:'Q'}[width]
    out=[]
    for k in range(n):
        out.append(struct.unpack_from('<'+fmt, d, data_off+k*width)[0])
    return out

d=open(sys.argv[1],'rb').read()
root_off=u32(d,0)
_,_,_,roff=read_vtable(d,root_off)
vp=root_off+roff[0]; vec=vp+u32(d,vp); count=u32(d,vec)
sample_n=int(sys.argv[2]) if len(sys.argv)>2 else 0
print(f"count={count} file={len(d)} bytes")

# First: for a sample of records, dump raw bytes of f10/f15/f18 vectors and
# f32 sub-table raw bytes, to determine element widths.
N = sample_n or 8
for i in range(min(N, count)):
    epos=vec+4+4*i; tpos=epos+u32(d,epos)
    _,_,olen,offs=read_vtable(d,tpos)
    name=None
    if offs[0]:
        fp=tpos+offs[0]; name=try_string(d, fp+u32(d,fp))
    f1=None
    if offs[1]:
        # size via next-higher-rel
        nxt=[x for x in offs if x>offs[1]]+[olen]
        sz=min(nxt)-offs[1]
        f1=d[tpos+offs[1]:tpos+offs[1]+sz].hex()
    print(f"--- rec {i} name={name!r} f1hex={f1} olen={olen} nfields={len(offs)}")
    for fi in (10,15,18):
        if not offs[fi]:
            print(f"  f{fi}: ABSENT"); continue
        n, doff = vec_raw(d, tpos, offs[fi])
        raw = d[doff:doff+64]
        print(f"  f{fi}: len={n} raw64={raw.hex()}")
    for fi in (32,54,55):
        if not offs[fi]:
            print(f"  f{fi}: ABSENT"); continue
        fp=tpos+offs[fi]; tgt=fp+u32(d,fp)
        try:
            _,vl,ol,of=read_vtable(d,tgt)
        except Exception as e:
            print(f"  f{fi}: ERR {e}"); continue
        print(f"  f{fi}: sub-table vlen={vl} olen={ol} nfields={len(of)} offs={of} raw={d[tgt:tgt+ol].hex()}")
