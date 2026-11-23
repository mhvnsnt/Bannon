import struct, collections
def parse_table(d, tpos):
    soff = struct.unpack_from('<i', d, tpos)[0]
    vpos = tpos - soff
    vlen, olen = struct.unpack_from('<HH', d, vpos)
    nfields = (vlen - 4) // 2
    offs = [struct.unpack_from('<H', d, vpos + 4 + 2*i)[0] for i in range(nfields)]
    return vlen, olen, offs
def u32(d,o): return struct.unpack_from('<I',d,o)[0]
def f32(d,o): return struct.unpack_from('<f',d,o)[0]

d=open('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/CASBodyAdjustments.jsfb','rb').read()
vec=24; count=u32(d,vec)
recs=[vec+4+4*i+u32(d,vec+4+4*i) for i in range(count)]
# vtable offset patterns
shapes=collections.Counter()
for r in recs:
    vlen,olen,offs=parse_table(d,r)
    shapes[(vlen,olen,tuple(offs))]+=1
for s,c in shapes.most_common():
    print('shape',s,'x',c)
# field values with correct widths: field0 @+4 u32? check gap to next field
# From shapes: offsets tell positions. Print a few full records with offsets.
for r in recs[:3]+recs[-3:]:
    vlen,olen,offs=parse_table(d,r)
    print(f"rec@{r} olen={olen} offs={offs} raw={d[r:r+olen].hex()}")
