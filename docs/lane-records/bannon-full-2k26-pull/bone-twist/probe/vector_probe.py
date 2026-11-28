import json, struct, sys
import numpy as np
DT={5120:np.int8,5121:np.uint8,5122:np.int16,5123:np.uint16,5125:np.uint32,5126:np.float32}
N={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}
for path in sys.argv[1:]:
    d=open(path,'rb').read()
    ln=struct.unpack_from('<I',d,12)[0]
    js=json.loads(d[20:20+ln]); off=20+ln
    blen,_=struct.unpack_from('<II',d,off); blob=d[off+8:off+8+blen]
    joints=js['skins'][0]['joints']; names=[js['nodes'][j].get('name') for j in joints]
    vi=names.index('vector') if 'vector' in names else None
    print(f"{path}: {len(names)} joints, vector idx={vi}")
    def acc(ai):
        a=js['accessors'][ai]; bv=js['bufferViews'][a['bufferView']]
        o=bv.get('byteOffset',0)+a.get('byteOffset',0)
        return np.frombuffer(blob,dtype=DT[a['componentType']],count=a['count']*N[a['type']],offset=o).reshape(-1,N[a['type']])
    tot_vec=tot=0.0
    for m in js['meshes']:
        for p in m['primitives']:
            at=p['attributes']
            if 'JOINTS_0' not in at: continue
            J=acc(at['JOINTS_0']).astype(np.int64); W=acc(at['WEIGHTS_0']).astype(np.float64)
            if 'JOINTS_1' in at:
                J=np.concatenate([J,acc(at['JOINTS_1']).astype(np.int64)],axis=1)
                W=np.concatenate([W,acc(at['WEIGHTS_1']).astype(np.float64)],axis=1)
            vw=np.where(J==vi,W,0.0).sum(); tw=W.sum()
            tot_vec+=vw; tot+=tw
            if vw>0: print(f"  {m.get('name'):22s} vector {100*vw/tw:5.1f}% of weight ({int((np.where(J==vi,W,0)>0).sum())} verts)")
    print(f"  TOTAL vector share: {100*tot_vec/tot:.1f}%")
