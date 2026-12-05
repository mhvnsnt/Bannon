import json, struct, sys
import numpy as np
def load_mesh(path, mesh_name):
    data=open(path,'rb').read()
    clen,_=struct.unpack('<II', data[12:20])
    j=json.loads(data[20:20+clen])
    boff=20+clen
    blen,_=struct.unpack('<II', data[boff:boff+8])
    bd=data[boff+8:boff+8+blen]
    mesh=next(m for m in j['meshes'] if m['name']==mesh_name)
    pr=mesh['primitives'][0]
    def acc(idx, dt):
        a=j['accessors'][idx]
        bv=j['bufferViews'][a['bufferView']]
        off=bv.get('byteOffset',0)+a.get('byteOffset',0)
        ncomp={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}[a['type']]
        return np.frombuffer(bd,dtype=dt,count=a['count']*ncomp,offset=off).reshape(a['count'],ncomp).copy()
    pos=acc(pr['attributes']['POSITION'], np.float32)
    uv=acc(pr['attributes']['TEXCOORD_0'], np.float32) if 'TEXCOORD_0' in pr['attributes'] else None
    idx=None
    if 'indices' in pr:
        a=j['accessors'][pr['indices']]
        dt={5123:np.uint16,5125:np.uint32,5121:np.uint8}[a['componentType']]
        idx=acc(pr['indices'], dt)
    return pos,uv,idx
b,bu,bi=load_mesh(sys.argv[1],'M_Body')
d,du,di=load_mesh(sys.argv[2],'M_Body')
print(f"base {b.shape} donor {d.shape}")
dist=np.linalg.norm(b-d,axis=1)
print(f"pos dist: mean={dist.mean()*1000:.1f}mm median={np.median(dist)*1000:.1f}mm max={dist.max()*1000:.1f}mm p95={np.percentile(dist,95)*1000:.1f}mm")
print(f"verts <50mm: {(dist<0.05).mean()*100:.1f}%  <100mm: {(dist<0.10).mean()*100:.1f}%")
if bu is not None and du is not None:
    duv=np.linalg.norm(bu-du,axis=1)
    print(f"UV: identical {(duv<1e-6).mean()*100:.1f}%  mean {duv.mean():.5f}")
if bi is not None and di is not None:
    print(f"indices: {bi.shape} vs {di.shape}")
    if bi.shape==di.shape:
        print(f"indices identical: {(bi.flatten()==di.flatten()).mean()*100:.2f}%")
        # shared triangles (unordered)
        bs=set(map(tuple,np.sort(bi.reshape(-1,3),axis=1)))
        ds=set(map(tuple,np.sort(di.reshape(-1,3),axis=1)))
        print(f"shared triangles: {len(bs&ds)/len(bs)*100:.1f}% of base ({len(bs)} tris)")
# per-region breakdown by height band
for lo,hi,label in [(1.4,2.0,'head/neck'),(0.9,1.4,'torso'),(0.45,0.9,'hips/thighs'),(0.0,0.45,'shins/feet')]:
    m=(b[:,1]>=lo)&(b[:,1]<hi)
    print(f"  {label}: n={m.sum()} mean={dist[m].mean()*1000:.1f}mm max={dist[m].max()*1000:.1f}mm")
# arm verts (x far from center, y 0.9-1.5)
m=(np.abs(b[:,0])>0.25)&(b[:,1]>0.9)&(b[:,1]<1.6)
print(f"  arms: n={m.sum()} mean={dist[m].mean()*1000:.1f}mm max={dist[m].max()*1000:.1f}mm")
