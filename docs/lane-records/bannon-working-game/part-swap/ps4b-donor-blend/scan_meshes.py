import json, struct, sys
def meshes(path):
    d=open(path,'rb').read()
    clen,ctype=struct.unpack('<II', d[12:20])
    j=json.loads(d[20:20+clen])
    out=[]
    for m in j.get('meshes',[]):
        for pi,pr in enumerate(m['primitives']):
            pa=pr['attributes'].get('POSITION')
            n=j['accessors'][pa]['count'] if pa is not None else -1
            out.append((m['name'],pi,n, len(pr.get('targets',[]))))
    return out
for p in sys.argv[1:]:
    print('==',p)
    for name,pi,n,nt in meshes(p):
        print(f'  {name} prim{pi} verts={n} targets={nt}')
