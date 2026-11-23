#!/usr/bin/env python3
"""True chest/head widths of a GLB in bind pose (no engine, no sculpt).
Vertices are assigned to body regions by their DOMINANT SKIN JOINT, so the
arms (which hang at chest height in the T-pose) cannot inflate the chest band.
Chest width: shoulder-axis extent of torso-joint vertices within +-0.12 m of
the chest joint along the spine axis. Head width: shoulder-axis extent of
head/neck-joint vertices within 0.20 m of the head joint.
Usage: python3 glb_bands.py <file.glb> [containerScale]
"""
import json, struct, sys, math
import numpy as np

path = sys.argv[1]
cs = float(sys.argv[2]) if len(sys.argv) > 2 else 1.0
with open(path, 'rb') as fh:
    data = fh.read()
magic, version, length = struct.unpack('<III', data[:12])
assert magic == 0x46546C67, 'not a GLB'
clen, ctype = struct.unpack('<II', data[12:20])
gltf = json.loads(data[20:20 + clen])
off = 20 + clen
if off % 4:
    off += 4 - (off % 4)
blen, btype = struct.unpack('<II', data[off:off + 8])
bin_data = data[off + 8:off + 8 + blen]

# joint world positions (model space) from the node hierarchy
def mat_from_node(n):
    if 'matrix' in n:
        return np.array(n['matrix'], dtype=float).reshape(4, 4, order='F')
    t = n.get('translation', [0, 0, 0])
    r = n.get('rotation', [0, 0, 0, 1])
    s = n.get('scale', [1, 1, 1])
    x, y, z, w = r
    R = np.array([
        [1-2*(y*y+z*z), 2*(x*y-z*w),   2*(x*z+y*w)],
        [2*(x*y+z*w),   1-2*(x*x+z*z), 2*(y*z-x*w)],
        [2*(x*z-y*w),   2*(y*z+x*w),   1-2*(x*x+y*y)],
    ])
    M = np.eye(4)
    M[:3, :3] = R * np.array(s)[None, :]
    M[:3, 3] = t
    return M

nodes = gltf['nodes']
parent = {}
for i, n in enumerate(nodes):
    for c in n.get('children', []):
        parent[c] = i
world = {}
def wmat(i):
    if i in world:
        return world[i]
    m = mat_from_node(nodes[i])
    if i in parent:
        m = wmat(parent[i]) @ m
    world[i] = m
    return m
pos = {}
for i, n in enumerate(nodes):
    if n.get('name'):
        p = wmat(i)[:3, 3]
        pos[n['name']] = (float(p[0]), float(p[1]), float(p[2]))
CHEST = pos['J_Chest']
HIPS = pos['J_Hips']
HEAD = pos['J_Head']
SH_L = pos['J_Shoulder_L']
SH_R = pos['J_Shoulder_R']

def sub(a, b):
    return (a[0] - b[0], a[1] - b[1], a[2] - b[2])

def norm(a):
    m = math.sqrt(a[0] ** 2 + a[1] ** 2 + a[2] ** 2)
    return (a[0] / m, a[1] / m, a[2] / m)

def dot(a, b):
    return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]

SPINE = norm(sub(CHEST, HIPS))
SHAX = norm(sub(SH_L, SH_R))

# joint index -> lowercase node name
skin = gltf['skins'][0]
joint_names = []
for ni in skin['joints']:
    joint_names.append(gltf['nodes'][ni].get('name', '').lower())

def is_torso(nm):
    return ('spine' in nm) or ('chest' in nm) or ('hips' in nm) or ('pelvis' in nm) or ('neck' in nm)

def is_head(nm):
    return ('head' in nm) or ('neck' in nm)

def read_acc(ai):
    acc = gltf['accessors'][ai]
    bv = gltf['bufferViews'][acc['bufferView']]
    base = bv.get('byteOffset', 0) + acc.get('byteOffset', 0)
    ct, ncomp = acc['componentType'], {'SCALAR': 1, 'VEC2': 2, 'VEC3': 3, 'VEC4': 4}[acc['type']]
    fmt = {5120: 'b', 5121: 'B', 5122: 'h', 5123: 'H', 5125: 'I', 5126: 'f'}[ct]
    size = struct.calcsize(fmt)
    stride = bv.get('byteStride', ncomp * size)
    out = []
    for i in range(acc['count']):
        o = base + i * stride
        vals = struct.unpack_from('<%d%s' % (ncomp, fmt), bin_data, o)
        if acc.get('normalized') and ct == 5121:
            vals = tuple(v / 255.0 for v in vals)
        out.append(vals)
    return out

chest_vals, head_vals = [], []
n = 0
for mesh in gltf.get('meshes', []):
    for prim in mesh.get('primitives', []):
        attrs = prim['attributes']
        if 'JOINTS_0' not in attrs or 'WEIGHTS_0' not in attrs:
            continue
        pos = read_acc(attrs['POSITION'])
        jts = read_acc(attrs['JOINTS_0'])
        wts = read_acc(attrs['WEIGHTS_0'])
        for v, j, w in zip(pos, jts, wts):
            n += 1
            dom = max(range(4), key=lambda k: w[k])
            nm = joint_names[j[dom]] if j[dom] < len(joint_names) else ''
            if is_torso(nm):
                d = sub(v, CHEST)
                if abs(dot(d, SPINE)) <= 0.12:
                    chest_vals.append(dot(d, SHAX))
            if is_head(nm):
                dh = sub(v, HEAD)
                if dot(dh, dh) <= 0.20 ** 2:
                    head_vals.append(dot(dh, SHAX))
print('%s: %d skinned vertices' % (path.split('/')[-1], n))
cw = (max(chest_vals) - min(chest_vals)) if chest_vals else float('nan')
hw = (max(head_vals) - min(head_vals)) if head_vals else float('nan')
print('chest band n=%d width model=%.4f world(cs=%.4f)=%.4f' % (len(chest_vals), cw, cs, cw * cs))
print('head ball n=%d width model=%.4f world(cs=%.4f)=%.4f' % (len(head_vals), hw, cs, hw * cs))
print('chest/head width ratio: %.3f' % (cw / hw))
