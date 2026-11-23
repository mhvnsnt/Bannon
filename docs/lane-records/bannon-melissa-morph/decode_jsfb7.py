import struct
def u32(d,o): return struct.unpack_from('<I',d,o)[0]
def i32(d,o): return struct.unpack_from('<i',d,o)[0]
def u16(d,o): return struct.unpack_from('<H',d,o)[0]
def f32(d,o): return struct.unpack_from('<f',d,o)[0]
def parse_table(d, tpos):
    soff = i32(d, tpos); vpos = tpos - soff
    vlen, olen = struct.unpack_from('<HH', d, vpos)
    offs = [u16(d, vpos + 4 + 2*i) for i in range((vlen-4)//2)]
    return olen, offs

# BODY_TYPE root.f2: 125 records each with a 20-elem vector
d=open('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/jtables/BODY_TYPE.jsfb','rb').read()
root=u32(d,0)
olen,offs=parse_table(d,root)
# f2 vector at 40
vec=40; n=u32(d,vec)
print('BODY_TYPE f2 count',n)
for i in range(4):
    ep=vec+4+4*i
    rpos=ep+u32(d,ep)
    o2,o2f=parse_table(d,rpos)
    fp=rpos+o2f[0]
    vpos=fp+u32(d,fp)
    cnt=u32(d,vpos)
    vals=[u32(d,vpos+4+4*j) for j in range(cnt)]
    fvals=[round(f32(d,vpos+4+4*j),4) for j in range(cnt)]
    print(f'[{i}] vec@{vpos} n={cnt} u32={vals}')
    print(f'     as f32={fvals}')
# also f1 records: f0 id + f44/45/46 + f60, for all 125
vec1=103900; n1=u32(d,vec1)
print('BODY_TYPE f1 count',n1)
rows=[]
for i in range(n1):
    ep=vec1+4+4*i
    rpos=ep+u32(d,ep)
    o2,o2f=parse_table(d,rpos)
    def g(fi):
        if fi<len(o2f) and o2f[fi]:
            p=rpos+o2f[fi]
            nxt=sorted([x for x in o2f if x>o2f[fi]]+[o2])
            sz=nxt[0]-o2f[fi]
            if sz==4: return u32(d,p)
            if sz==2: return u16(d,p)
            if sz==1: return d[p]
            return d[p:p+sz].hex()
        return None
    rows.append((g(0),g(44),g(45),g(46),g(60),g(13)))
for r in rows[:12]: print('  id,f44,f45,f46,f60,f13:',r)
print('  ...')
for r in rows[-6:]: print('  id,f44,f45,f46,f60,f13:',r)
ids=[r[0] for r in rows if isinstance(r[0],int)]
print('id range:',min(ids),max(ids),'count int ids:',len(ids))
print('f44 values:',sorted(set(r[1] for r in rows)))
print('f45 values:',sorted(set(r[2] for r in rows)))
print('f46 values:',sorted(set(r[3] for r in rows)))

# BodyMorphTypes: 13 records, each vector of 3
d2=open('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/Body_Morph/BodyMorphTypes.jsfb','rb').read()
vec=20; n=u32(d2,vec)
print('\nBodyMorphTypes count',n)
for i in range(n):
    ep=vec+4+4*i
    rpos=ep+u32(d2,ep)
    o2,o2f=parse_table(d2,rpos)
    fp=rpos+o2f[0]
    vpos=fp+u32(d2,fp)
    cnt=u32(d2,vpos)
    vals=[u32(d2,vpos+4+4*j) for j in range(cnt)]
    print(f'[{i}] vec@{vpos} n={cnt} u32={vals} hex={[hex(v) for v in vals]}')
