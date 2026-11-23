import json, struct
# Minimal GLB probe: parse JSON chunk, list nodes/skins/meshes + accessor min/max for POSITION
import sys
def load_glb(path):
    with open(path,'rb') as f:
        data=f.read()
    magic,ver,total=struct.unpack('<III',data[:12])
    clen,ctype=struct.unpack('<II',data[12:20])
    j=json.loads(data[20:20+clen])
    blen,btype=struct.unpack('<II',data[20+clen:28+clen])
    binchunk=data[28+clen:28+clen+blen]
    return j,binchunk
for path in sys.argv[1:]:
    j,binchunk=load_glb(path)
    print("="*70); print(path)
    print("nodes:",len(j.get('nodes',[])),"meshes:",len(j.get('meshes',[])),"skins:",len(j.get('skins',[])),"materials:",len(j.get('materials',[])))
    for s in j.get('skins',[]):
        print("skin joints:",len(s.get('joints',[])),"skeleton:",s.get('skeleton'))
        for ji in s['joints'][:40]:
            n=j['nodes'][ji]
            print("  joint",ji,n.get('name'),"trans",n.get('translation'),"rot",n.get('rotation'))
    for m in j.get('meshes',[]):
        for p in m['primitives']:
            pos=p['attributes']['POSITION']
            acc=j['accessors'][pos]
            print("mesh",m.get('name'),"pos accessor",pos,"min",acc.get('min'),"max",acc.get('max'),"count",acc.get('count'),"joints?", 'JOINTS_0' in p['attributes'])
    # node names
    names=[n.get('name') for n in j.get('nodes',[])]
    print("node names:",names[:40])
