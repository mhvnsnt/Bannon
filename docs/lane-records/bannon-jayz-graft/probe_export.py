import json, struct
def load_glb(path):
    with open(path,'rb') as f:
        data=f.read()
    clen,ctype=struct.unpack('<II',data[12:20])
    return json.loads(data[20:20+clen])
j=load_glb('kray_z_default.glb')
print("MESH bboxes (mesh-local coords):")
for m in j['meshes']:
    for p in m['primitives']:
        acc=j['accessors'][p['attributes']['POSITION']]
        print(f"  {m.get('name')}: min={[round(v,3) for v in acc['min']]} max={[round(v,3) for v in acc['max']]}")
print("NODES with mesh + transforms:")
for i,n in enumerate(j['nodes']):
    if 'mesh' in n:
        print(f"  node {i} {n.get('name')} mesh={j['meshes'][n['mesh']].get('name')} trans={n.get('translation')} scale={n.get('scale')} rot={n.get('rotation')} skin={n.get('skin')}")
print("SKIN:", j['skins'][0].keys(), "joints:", len(j['skins'][0]['joints']), "skeleton:", j['skins'][0].get('skeleton'))
print("node 0:", j['nodes'][0])
print("joint names sample:", [j['nodes'][i].get('name') for i in j['skins'][0]['joints'][:5]])
# check head mesh weights: JOINTS_0 accessor
for m in j['meshes']:
    if m.get('name') in ('head','teef'):
        for p in m['primitives']:
            print(m.get('name'), "attrs:", list(p['attributes'].keys()))
