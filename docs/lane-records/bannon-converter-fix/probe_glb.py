import sys, struct, json
def probe(path):
    with open(path,'rb') as f: data = f.read()
    magic, ver, length = struct.unpack_from('<III', data, 0)
    clen, ctype = struct.unpack_from('<II', data, 12)
    js = json.loads(data[20:20+clen])
    print(f"== {path} ({len(data)} B) ==")
    print("meshes:", len(js.get('meshes', [])))
    for i, mesh in enumerate(js.get('meshes', [])):
        for j, prim in enumerate(mesh.get('primitives', [])):
            acc = js['accessors'][prim['indices']] if 'indices' in prim else None
            pos = js['accessors'][prim['attributes']['POSITION']]
            print(f"  mesh {i} ({mesh.get('name')}) prim {j}: indices={'None' if acc is None else acc['count']} pos_count={pos['count']} pos%3={pos['count']%3}")
for p in sys.argv[1:]:
    probe(p)
