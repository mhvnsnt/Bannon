import json, struct, sys
import numpy as np
def load(path):
    d=open(path,'rb').read()
    clen,_=struct.unpack('<II', d[12:20])
    j=json.loads(d[20:20+clen])
    boff=20+clen; blen,_=struct.unpack('<II', d[boff:boff+8])
    return j, d[boff+8:boff+8+blen]
def acc(j,bd,idx):
    a=j['accessors'][idx]; bv=j['bufferViews'][a['bufferView']]
    off=bv.get('byteOffset',0)+a.get('byteOffset',0)
    ncomp={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}[a['type']]
    dt={5126:np.float32,5123:np.uint16,5125:np.uint32,5121:np.uint8}[a['componentType']]
    return np.frombuffer(bd,dtype=dt,count=a['count']*ncomp,offset=off).reshape(a['count'],ncomp).copy()
j,bd=load('out/sting_havoc89_tensai_blend.glb')
for m in j['meshes']:
    if m['primitives'][0].get('targets'):
        print(m['name'], 'weights=',m.get('weights'), 'targetNames=',m.get('extras',{}).get('targetNames'), 'n_targets=',len(m['primitives'][0]['targets']))
# static bake check: baked50 M_Body == base + 0.5*delta
jb,bbd=load('donors/sting_havoc89.glb')
jk,bkd=load('out/sting_havoc89_tensai_baked50.glb')
def meshpos(j,bd,name):
    m=next(x for x in j['meshes'] if x['name']==name)
    return acc(j,bd,m['primitives'][0]['attributes']['POSITION'])
for name in ['M_Body','M_Tights','M_Jacket','M_Shoes']:
    base=meshpos(jb,bbd,name); baked=meshpos(jk,bkd,name)
    m=next(x for x in j['meshes'] if x['name']==name)
    tgt=m['primitives'][0]['targets'][0]['POSITION']
    delta=acc(j,bd,tgt)
    err=np.abs(baked-(base+0.5*delta)).max()
    print(f'{name}: static-bake max err vs base+0.5*delta = {err:.2e}')
