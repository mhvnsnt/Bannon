import json, struct, sys
import numpy as np
sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/scan-gap193")
from diag_flip import acc_array, node_matrix

def load(path):
    data = open(path, "rb").read()
    clen, _ = struct.unpack("<II", data[12:20])
    gltf = json.loads(data[20:20 + clen])
    blen, _ = struct.unpack("<II", data[20 + clen:28 + clen])
    return gltf, data[28 + clen:28 + clen + blen]

def worlds(gltf):
    nodes = gltf["nodes"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    world = {}
    def gw(i):
        if i in world: return world[i]
        m = node_matrix(nodes[i])
        if i in parent: m = gw(parent[i]) @ m
        world[i] = m
        return m
    for i in range(len(nodes)): gw(i)
    return world, parent

g, b = load("ref_2_10.glb")
w, parent = worlds(g)
nodes = g["nodes"]
sk = g["skins"][0]
joints = sk["joints"]
jname = {ni: nodes[ni].get("name") for ni in joints}
jidx = {ni: k for k, ni in enumerate(joints)}

# children structure of root joints
print("children of node0:", [nodes[c].get("name") for c in nodes[0].get("children", [])])
for ni in (1, 2):
    print(f"children of {nodes[ni].get('name')}:", [nodes[c].get("name") for c in nodes[ni].get("children", [])])
# which joints are at origin (world pos ~ 0)?
origin_joints = [ni for ni in joints if np.linalg.norm(w[ni][:3,3]) < 1e-6]
print(f"\n{len(origin_joints)} joints at origin:", [jname[ni] for ni in origin_joints])
# parents of origin joints
for ni in origin_joints:
    print(f"  {jname[ni]}: parent={nodes[parent[ni]].get('name') if ni in parent else None}, children={[nodes[c].get('name') for c in nodes[ni].get('children', [])]}")

# weighted-vert centroids per joint (all skinned meshes, JOINTS_0 + JOINTS_1, WEIGHTS_0 + WEIGHTS_1)
# accumulate weight * position per joint index
acc = {}  # joint idx -> [wsum, wpos(3)]
for m in g["meshes"]:
    for prim in m["primitives"]:
        at = prim["attributes"]
        if "JOINTS_0" not in at: continue
        pos = acc_array(g, b, at["POSITION"])
        for js, ws in (("JOINTS_0","WEIGHTS_0"), ("JOINTS_1","WEIGHTS_1")):
            if js not in at: continue
            J = acc_array(g, b, at[js]).astype(int)
            W = acc_array(g, b, at[ws])
            for k in range(J.shape[1]):
                jk = J[:, k]; wk = W[:, k]
                mask = wk > 0.25
                for ji in np.unique(jk[mask]):
                    sel = mask & (jk == ji)
                    if ji not in acc: acc[ji] = [0.0, np.zeros(3)]
                    acc[ji][0] += wk[sel].sum()
                    acc[ji][1] += (wk[sel, None] * pos[sel]).sum(axis=0)

C = 2.174
F = np.eye(4); F[0,0] = -1; F[1,1] = -1; F[1,3] = C
Gm = np.eye(4); Gm[1,1] = -1; Gm[1,3] = C
print("\njoint centroid test (centroid of verts weighted >0.25 to the joint):")
print(f"{'joint':22s} {'centroid':>24s} {'F(W) err':>9s} {'G(W) err':>9s} {'W err':>8s}")
rows = []
for ji, (wsum, wpos) in sorted(acc.items()):
    if wsum < 1.0: continue
    cen = wpos / wsum
    ni = joints[ji]
    pf = (F @ w[ni])[:3, 3]; pg = (Gm @ w[ni])[:3, 3]; pw = w[ni][:3, 3]
    ef = np.linalg.norm(pf - cen); eg = np.linalg.norm(pg - cen); ew = np.linalg.norm(pw - cen)
    rows.append((jname[ni], cen, ef, eg, ew))
# print key joints
key = ["J_Hips","J_Spine1","J_Spine2","J_Chest","J_Neck","J_Head","J_Shoulder_L","J_Shoulder_R",
       "J_Elbow_L","J_Elbow_R","J_Wrist_L","J_Wrist_R","J_Hip_L","J_Hip_R","J_Knee_L","J_Knee_R",
       "J_Ankle_L","J_Ankle_R","J_Foot_L","J_Foot_R","J_Clavicle_L","J_Clavicle_R"]
for name, cen, ef, eg, ew in rows:
    if name in key:
        print(f"{name:22s} ({cen[0]:+.3f},{cen[1]:+.3f},{cen[2]:+.3f}) {ef*1000:8.0f}mm {eg*1000:8.0f}mm {ew*1000:7.0f}mm")
# summary stats over all joints with centroids
import statistics
efs = [r[2] for r in rows]; egs = [r[3] for r in rows]
print(f"\nn={len(rows)} joints with centroids: F median {np.median(efs)*1000:.0f}mm mean {np.mean(efs)*1000:.0f}mm | "
      f"G median {np.median(egs)*1000:.0f}mm mean {np.mean(egs)*1000:.0f}mm")
print(f"F better (<G): {sum(1 for a,b in zip(efs,egs) if a<b)}  G better: {sum(1 for a,b in zip(efs,egs) if b<a)}")
print("joints where F wins by >50mm:", [r[0] for r in rows if r[2]+0.05 < r[3]][:20])
print("joints where G wins by >50mm:", [r[0] for r in rows if r[3]+0.05 < r[2]][:20])
