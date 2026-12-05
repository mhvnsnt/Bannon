import json, struct, sys
import numpy as np
def load_pos(path, mesh):
    d=open(path,'rb').read()
    clen,_=struct.unpack('<II', d[12:20])
    j=json.loads(d[20:20+clen])
    boff=20+clen
    blen,_=struct.unpack('<II', d[boff:boff+8])
    bd=d[boff+8:boff+8+blen]
    m=next(x for x in j['meshes'] if x['name']==mesh)
    pr=m['primitives'][0]
    a=j['accessors'][pr['attributes']['POSITION']]
    bv=j['bufferViews'][a['bufferView']]
    off=bv.get('byteOffset',0)+a.get('byteOffset',0)
    return np.frombuffer(bd,dtype=np.float32,count=a['count']*3,offset=off).reshape(-1,3).copy()
def check(p1,p2,mesh='M_Body'):
    a=load_pos(p1,mesh); b=load_pos(p2,mesh)
    if a.shape!=b.shape:
        print(f'{p1.split("/")[-1]} vs {p2.split("/")[-1]}: SHAPE MISMATCH {a.shape} vs {b.shape}'); return
    dist=np.linalg.norm(a-b,axis=1)
    print(f'{p1.split("/")[-1]} vs {p2.split("/")[-1]}: n={len(a)} mean={dist.mean()*1000:.1f}mm median={np.median(dist)*1000:.1f}mm max={dist.max()*1000:.1f}mm p95={np.percentile(dist,95)*1000:.1f}mm')
L='/home/hatch/workspace/bannon-locomotive-perfected/rigged/'
S='/home/hatch/workspace/bannon-sting-rig/out/'
check(L+'locomotive_albert_1999.glb', L+'locomotive_albert_2000.glb')
check(L+'locomotive_albert_1999.glb', L+'locomotive_albert_kanetaru.glb')
check(L+'locomotive_albert_2000.glb', L+'locomotive_albert_kanetaru.glb')
check(S+'sting_havoc89_rigged.glb', S+'sting_havoc93_rigged.glb')
check(S+'sting_havoc89_rigged.glb', S+'sting_poster_rigged.glb')
check(L+'locomotive_tensai_2012.glb', S+'sting_havoc89_rigged.glb')
