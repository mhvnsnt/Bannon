"""Analyze a GLB's skin: joints, weight sums, zero-weight joints, influence counts."""
import struct, json, sys, collections

def read_glb(path):
    data = open(path, 'rb').read()
    magic, version, total = struct.unpack('<III', data[:12])
    jlen, jtype = struct.unpack('<II', data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = b''
    if off < len(data):
        blen, btype = struct.unpack('<II', data[off:off + 8])
        bin_data = data[off + 8:off + 8 + blen]
    return js, bin_data

def accessor_data(js, bin_data, acc_idx):
    acc = js['accessors'][acc_idx]
    bv = js['bufferViews'][acc['bufferView']]
    base = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    ct = acc['componentType']
    ncomp = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[acc['type']]
    fmt = {5120: 'b', 5121: 'B', 5122: 'h', 5123: 'H', 5125: 'I', 5126: 'f'}[ct]
    sz = struct.calcsize(fmt)
    count = acc['count']
    stride = bv.get('byteStride') or (ncomp * sz)
    out = []
    for i in range(count):
        vals = struct.unpack_from(f'<{ncomp}{fmt}', bin_data, base + i * stride)
        if acc.get('normalized') and ct in (5121, 5123):
            mx = 255.0 if ct == 5121 else 65535.0
            vals = tuple(v / mx for v in vals)
        out.append(vals)
    return out

for path in sys.argv[1:]:
    print('=' * 100)
    print(path)
    js, bin_data = read_glb(path)
    nodes = js.get('nodes', [])
    skins = js.get('skins', [])
    print(f"nodes={len(nodes)} meshes={len(js.get('meshes', []))} skins={len(skins)}")
    for si, skin in enumerate(skins):
        joints = skin['joints']
        jnames = [nodes[j].get('name', '?') for j in joints]
        print(f"skin {si}: {len(joints)} joints, skeleton node={skin.get('skeleton')}")
        print(f"  joint names: {jnames[:20]}{'...' if len(jnames) > 20 else ''}")
        kinds = collections.Counter()
        for n in jnames:
            if n.startswith('J_'):
                kinds['J_'] += 1
            elif n.startswith('H_'):
                kinds['H_'] += 1
            elif n.startswith('Hair') or n.startswith('Ct_'):
                kinds['hair/cloth'] += 1
            else:
                kinds['other:' + n[:30]] += 1
        print(f"  joint kinds: {dict(kinds)}")
    # per-mesh skin stats
    for mi, mesh in enumerate(js.get('meshes', [])):
        for pi, prim in enumerate(mesh['primitives']):
            attrs = prim['attributes']
            if 'JOINTS_0' not in attrs or 'WEIGHTS_0' not in attrs:
                print(f"mesh {mi} ({mesh.get('name')}) prim {pi}: NO SKIN")
                continue
            joints = accessor_data(js, bin_data, attrs['JOINTS_0'])
            weights = accessor_data(js, bin_data, attrs['WEIGHTS_0'])
            nv = len(joints)
            sums = [sum(w) for w in weights]
            sc = collections.Counter(round(s, 2) for s in sums)
            # influence counts (nonzero weights)
            inf = collections.Counter(sum(1 for x in w if x > 0) for w in weights)
            # per-joint total weight
            jw = collections.Counter()
            for jrow, wrow in zip(joints, weights):
                for j, w in zip(jrow, wrow):
                    if w > 0:
                        jw[j] += w
            nj = len(skins[0]['joints']) if skins else 0
            zero = [j for j in range(nj) if jw.get(j, 0) == 0]
            print(f"mesh {mi} ({mesh.get('name')}) prim {pi}: verts={nv}")
            print(f"  weight-sum histogram (rounded): {dict(sorted(sc.items())[:10])}{'...' if len(sc) > 10 else ''}")
            print(f"  influences-per-vertex: {dict(sorted(inf.items()))}")
            print(f"  zero-weight joints: {len(zero)}/{nj}")
            if zero and nj:
                jnames = [nodes[j].get('name', '?') for j in skins[0]['joints']]
                print(f"    { [jnames[z] for z in zero][:30] }")
            # top weighted joints
            top = jw.most_common(8)
            if skins:
                jnames = [nodes[j].get('name', '?') for j in skins[0]['joints']]
                print(f"  top joints by weight: {[(jnames[j], round(w, 1)) for j, w in top]}")
