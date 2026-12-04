import struct, collections, json

def parse_table(d, tpos):
    """Parse a flatbuffer table at tpos. Returns dict of field_idx -> raw bytes + vtable info."""
    soff = struct.unpack_from('<i', d, tpos)[0]
    vpos = tpos - soff
    vlen, olen = struct.unpack_from('<HH', d, vpos)
    nfields = (vlen - 4) // 2
    fields = {}
    for i in range(nfields):
        off = struct.unpack_from('<H', d, vpos + 4 + 2*i)[0]
        if off:
            fields[i] = tpos + off
    return {'vlen': vlen, 'olen': olen, 'nfields': nfields, 'fields': fields, 'tpos': tpos, 'vpos': vpos}

def u32(d, o): return struct.unpack_from('<I', d, o)[0]
def i32(d, o): return struct.unpack_from('<i', d, o)[0]
def f32(d, o): return struct.unpack_from('<f', d, o)[0]
def u16(d, o): return struct.unpack_from('<H', d, o)[0]
def u8(d, o): return d[o]

p='/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/CASBodyAdjustments.jsfb'
d=open(p,'rb').read()
root = u32(d, 0)
print('root table at', root)
rt = parse_table(d, root)
print('root vtable:', rt['vlen'], rt['olen'], 'fields:', rt['fields'])
# field 0 should be a vector
fo = rt['fields'][0]
vec = fo + u32(d, fo)
count = u32(d, vec)
print('vector count:', count, 'at', vec)
# sample records
recs = []
for i in range(count):
    off_pos = vec + 4 + 4*i
    rpos = off_pos + u32(d, off_pos)
    recs.append(rpos)
print('first rec pos:', recs[0], 'last:', recs[-1])
# parse first few records fully
for i in range(5):
    t = parse_table(d, recs[i])
    print(f"rec {i} @ {recs[i]}: vlen={t['vlen']} olen={t['olen']} nfields={t['nfields']}")
    for fi, fo2 in sorted(t['fields'].items()):
        # try reading as u32/f32/u16/u8
        print(f"   field {fi} @ {fo2}: u32={u32(d,fo2)} f32={f32(d,fo2):.6g} u16={u16(d,fo2)} u8={u8(d,fo2)} bytes={d[fo2:fo2+8].hex()}")
# distribution of vtables
vcount = collections.Counter()
for r in recs:
    t = parse_table(d, r)
    vcount[(t['vlen'], t['olen'], t['nfields'])] += 1
print('vtable shapes:', vcount)
