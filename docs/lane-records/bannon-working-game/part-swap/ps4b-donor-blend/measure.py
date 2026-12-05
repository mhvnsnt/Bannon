import json, struct, sys
import numpy as np
def all_pos(path):
    d=open(path,'rb').read()
    clen,_=struct.unpack('<II', d[12:20])
    j=json.loads(d[20:20+clen])
    boff=20+clen
    blen,_=struct.unpack('<II', d[boff:boff+8])
    bd=d[boff+8:boff+8+blen]
    pts=[]
    for m in j.get('meshes',[]):
        for pr in m['primitives']:
            if 'POSITION' not in pr['attributes']: continue
            a=j['accessors'][pr['attributes']['POSITION']]
            bv=j['bufferViews'][a['bufferView']]
            off=bv.get('byteOffset',0)+a.get('byteOffset',0)
            pts.append(np.frombuffer(bd,dtype=np.float32,count=a['count']*3,offset=off).reshape(-1,3))
    return np.concatenate(pts), j
for p in sys.argv[1:]:
    pts,j=all_pos(p)
    mn,mx=pts.min(0),pts.max(0)
    print(f"{p.split('/')[-1]}: height={mx[1]-mn[1]:.3f}m y[{mn[1]:.3f},{mx[1]:.3f}] x-width={mx[0]-mn[0]:.3f} z-depth={mx[2]-mn[2]:.3f}")
    print('   meshes:', [m['name'] for m in j['meshes']])
