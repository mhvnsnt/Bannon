import json, struct, sys
import numpy as np

def load(p):
    d = open(p, 'rb').read()
    ln = struct.unpack('<I', d[12:16])[0]
    js = json.loads(d[20:20+ln])
    off = 20 + ln
    blen = struct.unpack('<I', d[off:off+4])[0]
    return js, d[off+8:off+8+blen]

def acc(js, b, idx):
    a = js['accessors'][idx]
    bv = js['bufferViews'][a['bufferView']]
    o = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
    n = a['count']
    ct = a['componentType']
    typ = a['type']
    dt = {5120: 'i1', 5121: 'u1', 5122: 'i2', 5123: 'u2', 5125: 'u4', 5126: 'f4'}[ct]
    cols = {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4, 'MAT4': 16}[typ]
    stride = bv.get('byteStride')
    if stride and stride != np.dtype(dt).itemsize * cols:
        arr = np.zeros((n, cols), dtype=np.dtype(dt))
        raw = np.frombuffer(b, dtype=np.uint8, count=bv['byteLength'], offset=bv.get('byteOffset', 0))
        for i in range(n):
            arr[i] = np.frombuffer(raw[i*stride:i*stride+np.dtype(dt).itemsize*cols], dtype=dt)
        return arr
    return np.frombuffer(b, dtype=dt, count=n*cols, offset=o).reshape(n, cols)

def analyze(path, meshes_of_interest):
    js, b = load(path)
    nodes = js['nodes']
    skin = js['skins'][0]
    joints = skin['joints']  # node indices
    jnames = [nodes[j].get('name', '?') for j in joints]
    # parent map: node -> parent node (via children lists)
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get('children', []):
            parent[c] = i
    def subtree(root_name):
        # joint indices under the named joint (inclusive)
        out = set()
        for ji, jn in enumerate(jnames):
            if jn == root_name:
                out.add(ji)
        # walk: a joint is under root if following parents reaches root
        root_nodes = [j for j in joints if nodes[j].get('name') == root_name]
        for ji, jn in enumerate(jnames):
            node = joints[ji]
            p = node
            while p in parent:
                p = parent[p]
                if p in root_nodes:
                    out.add(ji)
                    break
        return out
    posed = subtree('J_Shoulder_L') | subtree('J_Hips') | subtree('J_Spine1')
    print(f"== {path}: {len(joints)} joints; posed-subtree joints: {len(posed)}")
    for m in js['meshes']:
        if m['name'] not in meshes_of_interest:
            continue
        prim = m['primitives'][0]
        j = acc(js, b, prim['attributes']['JOINTS_0'])
        w = acc(js, b, prim['attributes']['WEIGHTS_0']).astype(np.float64)
        wsum = w.sum(axis=1)
        # weight on posed-subtree joints
        mask = np.zeros(len(joints), dtype=bool)
        mask[list(posed)] = True
        posed_w = w[:, :][:, :] * mask[j]
        frac = posed_w.sum() / max(w.sum(), 1e-9)
        # top joints by weight
        tot = np.zeros(len(joints))
        np.add.at(tot, j.ravel(), np.repeat(w, 1, axis=1).ravel() if False else w.ravel())
        top = np.argsort(tot)[::-1][:5]
        print(f"  mesh {m['name']}: verts={len(j)} wsum min={wsum.min():.3f} max={wsum.max():.3f} posed-frac={frac:.2f}")
        print(f"    top joints: {[(jnames[t], round(float(tot[t]),1)) for t in top]}")

analyze('converted-textured/lita_default.glb', ['M_Body', 'M_Hair', 'M_Hair2', 'M_Bottoms', 'M_Tops'])
analyze('/home/hatch/workspace/joemashups-convert-wave3g/converted-textured/ric_flair_starrcade_87.glb', ['M_Body', 'M_Tops'])
