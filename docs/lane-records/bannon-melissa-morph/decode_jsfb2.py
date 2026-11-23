import struct, collections
def parse_table(d, tpos):
    soff = struct.unpack_from('<i', d, tpos)[0]
    vpos = tpos - soff
    vlen, olen = struct.unpack_from('<HH', d, vpos)
    nfields = (vlen - 4) // 2
    fields = {}
    for i in range(nfields):
        off = struct.unpack_from('<H', d, vpos + 4 + 2*i)[0]
        if off: fields[i] = tpos + off
    return vlen, olen, fields
def u32(d,o): return struct.unpack_from('<I',d,o)[0]
def f32(d,o): return struct.unpack_from('<f',d,o)[0]
def u16(d,o): return struct.unpack_from('<H',d,o)[0]

d=open('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/CASBodyAdjustments.jsfb','rb').read()
vec=24; count=u32(d,vec)
recs=[vec+4+4*i+u32(d,vec+4+4*i) for i in range(count)]
# field presence + value stats
present=collections.Counter()
vals={i:collections.Counter() for i in range(6)}
raw0=[]
for r in recs:
    vlen,olen,fields=parse_table(d,r)
    for fi,fo in fields.items():
        present[fi]+=1
        # guess: fields 1,2 u32; field 4 f32; others unknown
        vals[fi][u32(d,fo)]+=1
    if 0 not in fields and len(raw0)<5:
        raw0.append((r,olen,d[r:r+olen].hex()))
print('field presence:',dict(present))
for fi in range(6):
    c=vals[fi]
    print(f'field {fi}: {len(c)} distinct u32 values; top: {c.most_common(8)}')
    # also as f32
    fvals=collections.Counter()
    for r in recs[:2000]:
        vlen,olen,fields=parse_table(d,r)
        if fi in fields: fvals[round(f32(d,fields[fi]),4)]+=1
    print(f'   as f32 (first 2000): {fvals.most_common(8)}')
print('raw samples missing field0:',raw0)
# check field 0/3/5 raw bytes in records that have them
for fi in (0,3,5):
    n=0
    for r in recs:
        vlen,olen,fields=parse_table(d,r)
        if fi in fields:
            fo=fields[fi]
            print(f'field {fi} sample: objlen={olen} raw={d[r:r+olen].hex()} u32={u32(d,fo)} f32={f32(d,fo)}')
            n+=1
            if n>=5: break
