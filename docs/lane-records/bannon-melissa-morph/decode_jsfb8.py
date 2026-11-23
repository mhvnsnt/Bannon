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

d=open('/home/hatch/workspace/bannon-2k26-caw/vm-data/bakedfile01-CAS/jtables/BODY_TYPE.jsfb','rb').read()
# resolve f2[0]'s 20 elements as uoffsets to tables
vec=40; n=u32(d,vec)
ep=vec+4
rpos=ep+u32(d,ep)
o2,o2f=parse_table(d,rpos)
fp=rpos+o2f[0]
vpos=fp+u32(d,fp)
cnt=u32(d,vpos)
print('bodytype[0] 20-elem vector:')
for j in range(cnt):
    epos=vpos+4+4*j
    val=u32(d,epos)
    tgt=epos+val
    try:
        o3,o3f=parse_table(d,tgt)
        fields=[]
        for fi,fo in enumerate(o3f):
            if not fo: continue
            p=tgt+fo
            nxt=sorted([x for x in o3f if x>fo]+[o3])
            sz=nxt[0]-fo
            if sz==4: fields.append(f"f{fi}={u32(d,p)}/{f32(d,p):.4g}")
            elif sz==2: fields.append(f"f{fi}=u16:{u16(d,p)}")
            elif sz==1: fields.append(f"f{fi}=u8:{d[p]}")
            elif sz==8: fields.append(f"f{fi}=u64:{struct.unpack_from('<Q',d,p)[0]:#x}")
            else: fields.append(f"f{fi}=raw[{sz}]")
        print(f'  [{j}] val={val} tgt={tgt} olen={o3}: '+'; '.join(fields))
    except Exception as ex:
        print(f'  [{j}] val={val} tgt={tgt}: NOT a table ({ex}); bytes={d[tgt:tgt+16].hex()}')
