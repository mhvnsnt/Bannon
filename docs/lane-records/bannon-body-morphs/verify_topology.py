import json, struct, math
import numpy as np

def load_glb_mesh(path, mesh_name):
    data = open(path, 'rb').read()
    clen, ctype = struct.unpack('<II', data[12:20])
    j = json.loads(data[20:20+clen])
    # bin chunk
    boff = 20 + clen
    blen, btype = struct.unpack('<II', data[boff:boff+8])
    bin_data = data[boff+8:boff+8+blen]
    mesh = next(m for m in j['meshes'] if m['name'] == mesh_name)
    prim = mesh['primitives'][0]
    def acc_data(idx):
        a = j['accessors'][idx]
        bv = j['bufferViews'][a['bufferView']]
        off = bv.get('byteOffset', 0) + a.get('byteOffset', 0)
        n = a['count']
        comp = a['componentType']
        fmt = {5126: 'f', 5123: 'H', 5125: 'I', 5121: 'B'}[comp]
        ncomp = {'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}[a['type']]
        arr = np.frombuffer(bin_data, dtype=np.float32 if comp==5126 else np.uint16, count=n*ncomp, offset=off)
        return arr.reshape(n, ncomp)
    pos = acc_data(prim['attributes']['POSITION'])
    uv = acc_data(prim['attributes']['TEXCOORD_0']) if 'TEXCOORD_0' in prim['attributes'] else None
    idx = acc_data(prim['indices']) if 'indices' in prim else None
    return pos, uv, idx, j

s_pos, s_uv, s_idx, _ = load_glb_mesh('/home/hatch/workspace/joemashups-convert-wave3e/converted-textured/stephanie_mcmahon_raw_2002.glb', 'M_Body')
c_pos, c_uv, c_idx, _ = load_glb_mesh('/home/hatch/workspace/joemashups-convert-wave3b/converted-textured/chyna_default.glb', 'M_Tights')
print(f"Steph M_Body: {s_pos.shape}, Chyna M_Tights: {c_pos.shape}")
print(f"Steph bbox: min {s_pos.min(0)}, max {s_pos.max(0)}")
print(f"Chyna bbox: min {c_pos.min(0)}, max {c_pos.max(0)}")
# per-vertex distance (same ordering hypothesis)
d = np.linalg.norm(s_pos - c_pos, axis=1)
print(f"per-vertex distance: mean={d.mean():.4f} median={np.median(d):.4f} max={d.max():.4f} p95={np.percentile(d,95):.4f}")
print(f"verts with dist < 0.05: {(d<0.05).mean()*100:.1f}% ; < 0.10: {(d<0.10).mean()*100:.1f}%")
# UV comparison
if s_uv is not None and c_uv is not None:
    duv = np.linalg.norm(s_uv - c_uv, axis=1)
    print(f"UV distance: mean={duv.mean():.5f} median={np.median(duv):.5f} max={duv.max():.5f}")
    print(f"UVs identical: {(duv<1e-6).mean()*100:.1f}%")
# index comparison
if s_idx is not None and c_idx is not None:
    print(f"index counts: {s_idx.shape} vs {c_idx.shape}")
    if s_idx.shape == c_idx.shape:
        print(f"indices identical: {(s_idx.flatten()==c_idx.flatten()).mean()*100:.2f}%")
