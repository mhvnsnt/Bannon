import json, struct, sys
def load_glb(path):
    with open(path,'rb') as f:
        data=f.read()
    clen,ctype=struct.unpack('<II',data[12:20])
    return json.loads(data[20:20+clen])
j=load_glb(sys.argv[1])
print("NODES:")
for i,n in enumerate(j['nodes']):
    nm=n.get('name','')
    if any(k in nm.lower() for k in ('head','neck','spine','jaw','clav','shoulder','chest')):
        print(f"  {i}: {nm} trans={n.get('translation')} rot={n.get('rotation')}")
print("MESH bboxes:")
for m in j['meshes']:
    for p in m['primitives']:
        acc=j['accessors'][p['attributes']['POSITION']]
        print(f"  {m.get('name')}: min={[round(v,3) for v in acc['min']]} max={[round(v,3) for v in acc['max']]}")
print("IMAGES:")
for im in j.get('images',[]):
    print("  ", im.get('name'), im.get('mimeType'), "bufview", im.get('bufferView'))
print("MATERIALS:")
for mt in j.get('materials',[]):
    pbr=mt.get('pbrMetallicRoughness',{})
    bc=pbr.get('baseColorTexture',{})
    print("  ", mt.get('name'), "baseTex idx", bc.get('index'), "factor", pbr.get('baseColorFactor'))
print("TEXTURES:")
for t in j.get('textures',[]):
    print("  ", t, "-> image", j['images'][t['source']].get('name'))
