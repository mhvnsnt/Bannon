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

for name in ['BodyTypeMatrixData.jsfb','CASBodySetDefinitions.jsfb']:
    d=open('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/'+name,'rb').read()
    root=u32(d,0)
    vlen,olen,offs=parse_table(d,root)
    print(f"== {name} ({len(d)}B) root@{root} vlen={vlen} olen={olen} offs={offs}")
    fo=root+offs[0]
    vec=fo+u32(d,fo)
    cnt=u32(d,vec)
    print(f"   vector @{vec} count={cnt}")
    recs=[vec+4+4*i+u32(d,vec+4+4*i) for i in range(cnt)]
    shapes=collections.Counter()
    for r in recs:
        v,o,oo=parse_table(d,r)
        shapes[(v,o,tuple(oo))]+=1
    for s,c in shapes.most_common(6):
        print('   shape',s,'x',c)
    for r in recs[:4]:
        v,o,oo=parse_table(d,r)
        print(f"   rec@{r} olen={o} offs={oo} raw={d[r:r+o].hex()}")
        for fi,off in enumerate(oo):
            if off:
                p=r+off
                print(f"      f{fi}: u32={u32(d,p)} f32={f32(d,p):.6g}")
