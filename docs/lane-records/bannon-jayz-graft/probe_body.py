import json, struct, sys
def load_glb(path):
    with open(path,'rb') as f:
        data=f.read()
    clen,ctype=struct.unpack('<II',data[12:20])
    return json.loads(data[20:20+clen])
for path in sys.argv[1:]:
    j=load_glb(path)
    print("="*70); print(path)
    print("nodes:",len(j.get('nodes',[])),"meshes:",len(j.get('meshes',[])),"skins:",len(j.get('skins',[])),"materials:",len(j.get('materials',[])),"images:",len(j.get('images',[])))
    for s in j.get('skins',[]):
        print("skin joints:",len(s.get('joints',[])))
    # overall bbox from POSITION accessors
    mins=[1e9]*3; maxs=[-1e9]*3
    for m in j.get('meshes',[]):
        for p in m['primitives']:
            acc=j['accessors'][p['attributes']['POSITION']]
            mn,mx=acc['min'],acc['max']
            for i in range(3):
                mins[i]=min(mins[i],mn[i]); maxs[i]=max(maxs[i],mx[i])
    print("bbox min",[round(v,3) for v in mins],"max",[round(v,3) for v in maxs],"height",round(maxs[1]-mins[1],3))
    for m in j.get('meshes',[]):
        mats=[]
        for p in m['primitives']:
            mi=p.get('material')
            mats.append(j['materials'][mi].get('name') if mi is not None else None)
        print("  mesh:",m.get('name'),"| prims:",len(m['primitives']),"| mats:",mats)
