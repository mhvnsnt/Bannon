#!/usr/bin/env python3
"""Stage 6: dump EVERY field value of every CAMMoveData record and join
8-byte (u64) values against the known .clips clip-ID set. One of the
never-surveyed optional fields (f6-f9, f11-f13, f16-f17, f19-f31, f37-f53)
may hold the clip ID (FNV-1a-64 of the clip name).
Usage: python3 stage6_fullfields.py <CAMMoveData.jsfb> <clip-catalog.json>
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

cat=json.load(open(sys.argv[2]))
clip_ids={int(r['id'],16) for f in cat['files'] for r in f['records']}
print(f"clip IDs in catalog: {len(clip_ids)}")

d=open(sys.argv[1],'rb').read()
root_off=u32(d,0)
_,_,_,roff=read_vtable(d,root_off)
vp=root_off+roff[0]; vec=vp+u32(d,vp); count=u32(d,vec)
print(f"CAM records: {count}")

# per-field stats: present count, size dist, and for 8-byte fields the values
field_present=collections.Counter()
field_size=collections.defaultdict(collections.Counter)
u64_hits=collections.defaultdict(list)   # field -> [(rec_idx, value)]
u64_values=collections.defaultdict(set)  # field -> distinct u64 values
str_fields=collections.defaultdict(collections.Counter)
for i in range(count):
    epos=vec+4+4*i; tpos=epos+u32(d,epos)
    _,_,olen,offs=read_vtable(d,tpos)
    for fi,fo in enumerate(offs):
        if fo==0: continue
        field_present[fi]+=1
        nxt=[x for x in offs if x>fo]+[olen]
        sz=min(nxt)-fo
        field_size[fi][sz]+=1
        p=tpos+fo
        if sz==8:
            v=u64(d,p)
            u64_values[fi].add(v)
            if v in clip_ids:
                u64_hits[fi].append((i,v))
        elif sz==4:
            # could be a uoffset to a string (name-like fields)
            tgt=p+u32(d,p)
            s=try_string(d,tgt)
            if s is not None and fi not in (0,):
                str_fields[fi][s]+=1

print("\nfield presence + size dist (fields with <100% presence or interesting sizes):")
for fi in sorted(field_present):
    print(f"  f{fi}: present={field_present[fi]} sizes={dict(field_size[fi])}")
print("\n8-byte fields distinct value counts:")
for fi in sorted(u64_values):
    print(f"  f{fi}: distinct u64 = {len(u64_values[fi])}")
print("\n*** u64 values matching clip IDs ***")
any_hit=False
for fi in sorted(u64_hits):
    print(f"  f{fi}: {len(u64_hits[fi])} hits, e.g. {u64_hits[fi][:5]}")
    any_hit=True
if not any_hit:
    print("  NONE — no 8-byte CAMMoveData field value equals any catalogued clip ID")
print("\nstring-valued non-f0 fields (top values):")
for fi in sorted(str_fields):
    print(f"  f{fi}: distinct={len(str_fields[fi])} top={str_fields[fi].most_common(5)}")
