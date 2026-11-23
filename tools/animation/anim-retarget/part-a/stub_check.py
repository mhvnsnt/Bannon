"""stub_check.py — measure stub-bone placement in a GLB (flip verification)."""
import json, struct, sys
import numpy as np
def read_glb(path):
    with open(path, 'rb') as f: data = f.read()
    jlen, jtype = struct.unpack('<II', data[12:20])
    return json.loads(data[20:20+jlen])
def node_mat(n):
    if 'matrix' in n:
        return np.array(n['matrix'], dtype=float).reshape(4,4).T
    M = np.eye(4)
    t = n.get('translation',[0,0,0]); r = n.get('rotation',[0,0,0,1]); s = n.get('scale',[1,1,1])
    x,y,z,w = r
    R = np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])
    M[:3,:3] = R*np.array(s); M[:3,3] = t
    return M
def joint_world(js, name):
    nodes = js['nodes']
    parent = {}
    for i,n in enumerate(nodes):
        for c in n.get('children',[]): parent[c]=i
    idx = next(i for i,n in enumerate(nodes) if n.get('name')==name)
    M=np.eye(4); chain=[]; j=idx
    while j is not None: chain.append(j); j=parent.get(j)
    for k in reversed(chain): M = M @ node_mat(nodes[k])
    return M[:3,3]
for path in sys.argv[1:]:
    js = read_glb(path)
    foot = joint_world(js, 'J_Foot_L')
    toe = joint_world(js, 'J_Toe_L')
    stub = joint_world(js, 'J_Toe_L_stub')
    htoe = joint_world(js, 'H_Toe_L_stub')
    fing = joint_world(js, 'J_IndexF3_L_stub')
    fing3 = joint_world(js, 'J_IndexF3_L')
    print(f'{path}:')
    print(f'  J_Foot_L     {np.round(foot,3)}')
    print(f'  J_Toe_L      {np.round(toe,3)}  d_foot {np.linalg.norm(toe-foot):.3f}')
    print(f'  J_Toe_L_stub {np.round(stub,3)}  d_foot {np.linalg.norm(stub-foot):.3f} (want ~0.253)')
    print(f'  H_Toe_L_stub {np.round(htoe,3)}  d_foot {np.linalg.norm(htoe-foot):.3f}')
    print(f'  J_IndexF3_L_stub {np.round(fing,3)} d_F3 {np.linalg.norm(fing-fing3):.3f}')
