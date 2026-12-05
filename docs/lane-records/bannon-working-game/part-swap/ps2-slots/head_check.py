#!/usr/bin/env python3
"""Proper world-matrix head-bone check: is the skeleton upright (J_Head y ~1.7) or Y-mirrored (y ~0.4)?"""
import json, struct, sys
import numpy as np

def load(p):
    with open(p,'rb') as f: data=f.read()
    clen, ctype = struct.unpack('<II', data[12:20])
    return json.loads(data[20:20+clen])

def node_matrix(n):
    if 'matrix' in n:
        return np.array(n['matrix'], dtype=np.float64).reshape(4,4).T
    t = np.array(n.get('translation',[0,0,0]), dtype=np.float64)
    r = n.get('rotation',[0,0,0,1])
    s = np.array(n.get('scale',[1,1,1]), dtype=np.float64)
    x,y,z,w = r
    R = np.array([
        [1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
        [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
        [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]])
    M = np.eye(4); M[:3,:3] = R * s; M[:3,3] = t
    return M

def check(p):
    j = load(p)
    nodes = j.get('nodes', [])
    skins = j.get('skins', [])
    parents = {}
    for i,n in enumerate(nodes):
        for c in n.get('children',[]): parents[c]=i
    # world matrix with memo
    cache={}
    def world(i):
        if i in cache: return cache[i]
        M = node_matrix(nodes[i])
        if i in parents: M = world(parents[i]) @ M
        cache[i]=M; return M
    joints = skins[0]['joints'] if skins else []
    out={}
    for ji in joints:
        nm = nodes[ji].get('name','')
        if nm in ('J_Head','J_Hips','J_Knee_L','J_Shoulder_L','J_Root'):
            w = world(ji)
            out[nm]=tuple(round(float(v),3) for v in w[:3,3])
    # mesh bounds for M_Head/M_Body: use POSITION accessor min/max
    accs=j.get('accessors',[])
    for m in j.get('meshes',[]):
        if m.get('name') in ('M_Head','M_Body'):
            prim=m['primitives'][0]
            a=accs[prim['attributes']['POSITION']]
            out[m['name']+'_y_range']=(round(a['min'][1],3), round(a['max'][1],3))
    print(p)
    for k,v in out.items(): print(f"  {k}: {v}")

for p in sys.argv[1:]:
    try: check(p)
    except Exception as e: print(p, "ERROR", e)
