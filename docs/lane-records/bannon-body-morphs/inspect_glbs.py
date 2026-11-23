import json, struct, sys

def glb_info(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20+clen])
    print(f"== {path}")
    print(f"  meshes: {len(j.get('meshes', []))}, skins: {len(j.get('skins', []))}, nodes: {len(j.get('nodes', []))}")
    for m in j.get('meshes', []):
        for p in m.get('primitives', []):
            acc = j['accessors'][p['attributes']['POSITION']]
            targets = len(p.get('targets', []))
            print(f"  mesh {m.get('name')}: {acc['count']} verts, targets={targets}, joints={'JOINTS_0' in p['attributes']}")
    # morph target names?
    for m in j.get('meshes', []):
        if 'extras' in m and 'targetNames' in m['extras']:
            print(f"  targetNames for {m.get('name')}: {m['extras']['targetNames'][:20]}")
    return j

glb_info('/home/hatch/workspace/joemashups-convert-wave3e/converted-textured/stephanie_mcmahon_raw_2002.glb')
glb_info('/home/hatch/workspace/joemashups-convert-wave3b/converted-textured/chyna_default.glb')
