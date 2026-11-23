#!/usr/bin/env python3
"""compare_idle_pose.py — skin two GLBs with the same idle pose and report
max/mean vertex displacement between them. Proves whether a re-rig changed
posed geometry (0 = the gaps are 100% inherent to the source)."""
import json, struct, sys
import numpy as np

def load_glb(p):
    d = open(p,'rb').read()
    clen = struct.unpack('<I', d[12:16])[0]
    j = json.loads(d[20:20+clen])
    blen = struct.unpack('<I', d[20+clen:24+clen])[0]
    return j, d[28+clen:28+clen+blen]

def acc(j, b, ai):
    a = j['accessors'][ai]; bv = j['bufferViews'][a['bufferView']]
    off = bv.get('byteOffset',0)+a.get('byteOffset',0)
    dt = {5126:'<f4',5123:'<u2',5121:'u1',5125:'<u4'}[a['componentType']]
    n = {'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}[a['type']]
    return np.frombuffer(b, dt, a['count']*n, off).reshape(a['count'],n)

def q2m(q):
    x,y,z,w = q
    return np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],
                     [2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],
                     [2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])

def local(n):
    t = np.array(n.get('translation',[0,0,0]),float)
    R = q2m(np.array(n.get('rotation',[0,0,0,1]),float))
    s = np.array(n.get('scale',[1,1,1]),float)
    M = np.eye(4); M[:3,:3] = R*s; M[:3,3] = t
    return M

def skin(glb, pose):
    j, b = load_glb(glb)
    skin = j['skins'][0]
    nodes = j['nodes']
    parent = {}
    for ni,n in enumerate(nodes):
        for c in n.get('children',[]): parent[c]=ni
    joints = skin['joints']
    jnames = [nodes[k].get('name','?') for k in joints]
    world = {}
    def wmat(ni):
        if ni in world: return world[ni]
        M = local(nodes[ni])
        if ni in jnames:
            p = pose.get(jnames[joints.index(ni)] if ni in joints else None)
        if ni in joints:
            nm = nodes[ni].get('name')
            if nm in pose:
                q = np.array(pose[nm]['q'],float); t = np.array(pose[nm]['t'],float)
                M = np.eye(4); M[:3,:3]=q2m(q); M[:3,3]=t
                # pose is bone-local delta on top of rest: M = rest @ delta
                M = local(nodes[ni]) @ M
        if ni in parent: M = wmat(parent[ni]) @ M
        world[ni]=M
        return M
    ibm = acc(j,b,skin['inverseBindMatrices']).reshape(-1,4,4)
    # glTF MAT4 is column-major
    ibm = np.array([m.T for m in ibm])
    sm = np.zeros((len(joints),4,4))
    for k,ni in enumerate(joints):
        sm[k] = wmat(ni) @ ibm[k]
    out = []
    for m in j['meshes']:
        for p in m['primitives']:
            pos = acc(j,b,p['attributes']['POSITION']).astype(float)
            J = acc(j,b,p['attributes']['JOINTS_0'])
            W = acc(j,b,p['attributes']['WEIGHTS_0']).astype(float)
            v4 = np.concatenate([pos,np.ones((len(pos),1))],axis=1)
            sk = np.zeros_like(pos)
            for k in range(J.shape[1]):
                sk += W[:,k,None]*np.einsum('nij,nj->ni',sm[J[:,k]],v4)[:,:3]
            out.append(sk)
    return np.vstack(out)

pose = json.load(open(sys.argv[3]))
pa = skin(sys.argv[1], pose)
pb = skin(sys.argv[2], pose)
assert pa.shape==pb.shape, (pa.shape,pb.shape)
d = np.linalg.norm(pa-pb,axis=1)
print(f'verts {len(d)} max diff {d.max()*1000:.2f} mm mean {d.mean()*1000:.3f} mm')
print(f'verts >1mm: {(d>0.001).sum()}  >10mm: {(d>0.01).sum()}')
