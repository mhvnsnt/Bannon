#!/usr/bin/env python3
"""Measure hip-joint-to-buttocks distance on the FIXED C_00 GLB (bind pose).

The seat contact point is the bottom of the buttocks. The seating pose
rotates only thighs/knees/ankles/shoulders/elbows/spine/head - the pelvis
does not move, so the bind-pose distance from the hip joint down to the
lowest pelvis-region mesh vertex equals the seated distance (thigh-skinned
vertices near the hip swing forward and UP under the thigh rotation, so the
pelvis-skinned vertices remain the lowest point).

Method: load the GLB, compute joint world positions from the node chain
(ZYX extrinsic Euler - the fixed convention), find the hip centre, then
take mesh vertices within 0.20 m horizontal of the hip centre and below
the hip joint, and report the lowest one.
"""
import json, struct, sys
import numpy as np

GLB = sys.argv[1] if len(sys.argv) > 1 else 'C_00_fixed_v2.glb'

def load_glb(path):
    with open(path, 'rb') as f:
        data = f.read()
    magic, ver, length = struct.unpack('<III', data[:12])
    assert magic == 0x46546C67, 'not a GLB'
    off = 12
    chunks = []
    while off < len(data):
        clen, ctype = struct.unpack('<II', data[off:off+8])
        chunks.append((ctype, data[off+8:off+8+clen]))
        off += 8 + clen
    gltf = json.loads(chunks[0][1].decode())
    binchunk = chunks[1][1] if len(chunks) > 1 else b''
    return gltf, binchunk

def read_accessor(gltf, binchunk, idx):
    acc = gltf['accessors'][idx]
    bv = gltf['bufferViews'][acc['bufferView']]
    comp_size = {5120:1, 5121:1, 5122:2, 5123:2, 5125:4, 5126:4}[acc['componentType']]
    ncomp = {'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}[acc['type']]
    dtype = {5120:np.int8,5121:np.uint8,5122:np.int16,5123:np.uint16,
             5125:np.uint32,5126:np.float32}[acc['componentType']]
    off = bv.get('byteOffset',0) + acc.get('byteOffset',0)
    arr = np.frombuffer(binchunk, dtype=dtype, count=acc['count']*ncomp,
                        offset=off).reshape(acc['count'], ncomp)
    return arr.astype(np.float64)

def quat_from_euler_zyx(rx, ry, rz):
    # extrinsic XYZ == intrinsic ZYX: R = Rz * Ry * Rx ; q = qz * qy * qx
    def qaxis(ax, a):
        h = a/2.0
        q = np.array([np.cos(h), 0,0,0], dtype=np.float64)
        q[1+ax] = np.sin(h)
        return q
    def mul(a, b):
        w1,x1,y1,z1 = a; w2,x2,y2,z2 = b
        return np.array([w1*w2-x1*x2-y1*y2-z1*z2,
                         w1*x2+x1*w2+y1*z2-z1*y2,
                         w1*y2-x1*z2+y1*w2+z1*x2,
                         w1*z2+x1*y2-y1*x2+z1*w2])
    return mul(mul(qaxis(2, rz), qaxis(1, ry)), qaxis(0, rx))

def quat_to_mat(q):
    w,x,y,z = q
    return np.array([
        [1-2*(y*y+z*z), 2*(x*y-z*w),   2*(x*z+y*w)],
        [2*(x*y+z*w),   1-2*(x*x+z*z), 2*(y*z-x*w)],
        [2*(x*z-y*w),   2*(y*z+x*w),   1-2*(x*x+y*y)]])

gltf, binchunk = load_glb(GLB)
nodes = gltf['nodes']
skins = gltf['skins']
joints = skins[0]['joints']

# node world transforms (rest pose)
world = {}
def node_world(i):
    if i in world:
        return world[i]
    n = nodes[i]
    t = np.array(n.get('translation', [0,0,0]), dtype=np.float64)
    r = n.get('rotation')
    if r is None:
        R = np.eye(3)
    else:
        R = quat_to_mat(np.array(r, dtype=np.float64))
    s = np.array(n.get('scale', [1,1,1]), dtype=np.float64)
    M = np.eye(4); M[:3,:3] = R * s; M[:3,3] = t
    # parent lookup
    parent = None
    for j, nj in enumerate(nodes):
        if 'children' in nj and i in nj['children']:
            parent = j; break
    if parent is not None:
        M = node_world(parent) @ M
    world[i] = M
    return M

names = {j: nodes[j].get('name','') for j in joints}
hip_nodes = [j for j in joints if names[j] in ('J_Hip_L','J_Hip_R','J_Hips')]
print('hip nodes:', [(j, names[j]) for j in hip_nodes])
# Joint world positions live in the skeleton's frame (flipped vs mesh space);
# the mesh-space rest position of a joint is the translation of inv(IBM),
# since at rest jointWorld * IBM = I. Use that so joints and mesh vertices
# share a frame.
ibm_raw = read_accessor(gltf, binchunk, skins[0]['inverseBindMatrices'])
ibm = ibm_raw.reshape(-1, 4, 4).transpose(0, 2, 1)  # glTF MAT4 is column-major
joint_mesh_pos = {}
for k, j in enumerate(joints):
    joint_mesh_pos[j] = np.linalg.inv(ibm[k])[:3, 3]
hip_pos = np.mean([joint_mesh_pos[j] for j in hip_nodes], axis=0)
print('HIP_CENTER (mesh space):', np.round(hip_pos, 4))

# mesh vertices (all meshes) transformed into world space via their mesh node's
# world matrix, so they share a frame with the joint positions
all_verts = []
for ni, n in enumerate(nodes):
    if 'mesh' not in n:
        continue
    mesh = gltf['meshes'][n['mesh']]
    M = node_world(ni)
    for prim in mesh['primitives']:
        v = read_accessor(gltf, binchunk, prim['attributes']['POSITION'])
        vh = np.hstack([v, np.ones((len(v), 1))])
        all_verts.append((vh @ M.T)[:, :3])
verts = np.vstack(all_verts)
print('total verts:', len(verts))
print('mesh bbox min:', np.round(verts.min(axis=0), 4), 'max:', np.round(verts.max(axis=0), 4))

# pelvis region: vertices whose DOMINANT skin weight is on J_Hips (the pelvis
# bone) - these stay put under the seating pose (thigh-skinned vertices swing
# forward and up). Restrict to within 0.20 m horizontal of the hip centre and
# below the hip joint; the lowest such vertex is the buttocks bottom.
hip_joint_index = joints.index(hip_nodes[0])
dom_hip = []
for ni, n in enumerate(nodes):
    if 'mesh' not in n:
        continue
    mesh = gltf['meshes'][n['mesh']]
    M = node_world(ni)
    for prim in mesh['primitives']:
        v = read_accessor(gltf, binchunk, prim['attributes']['POSITION'])
        vh = np.hstack([v, np.ones((len(v), 1))])
        vw = (vh @ M.T)[:, :3]
        j0 = read_accessor(gltf, binchunk, prim['attributes']['JOINTS_0']).astype(int)
        w0 = read_accessor(gltf, binchunk, prim['attributes']['WEIGHTS_0'])
        dom = j0[np.arange(len(v)), w0.argmax(axis=1)]
        dom_hip.append(vw[dom == hip_joint_index])
pelvis_verts = np.vstack(dom_hip)
print('J_Hips-dominant verts:', len(pelvis_verts))
dxz = np.linalg.norm(pelvis_verts[:, [0,2]] - hip_pos[[0,2]], axis=1)
below = pelvis_verts[:,1] < hip_pos[1]
region = pelvis_verts[(dxz < 0.20) & below]
print('pelvis-region verts:', len(region))
lowest = region[:,1].min()
print('lowest pelvis-region vertex y:', round(lowest, 4))
print('HIP-TO-BUTTOCKS (m):', round(float(hip_pos[1] - lowest), 4))
