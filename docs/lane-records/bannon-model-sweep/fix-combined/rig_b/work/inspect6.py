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

gf, bf = load("ref_2_10.glb"); gc, bc = load("ref_2_00_canon.glb")
def get_pos(g, b, mesh_name):
    for m in g["meshes"]:
        if m["name"] == mesh_name:
            return acc_array(g, b, m["primitives"][0]["attributes"]["POSITION"])
    return None

# --- NN comparison of M_Body meshes (brute force in chunks) ---
A = get_pos(gf, bf, "M_Body"); B = get_pos(gc, bc, "M_Body")
print(f"M_Body bbox flip: x[{A[:,0].min():.3f},{A[:,0].max():.3f}] y[{A[:,1].min():.3f},{A[:,1].max():.3f}] z[{A[:,2].min():.3f},{A[:,2].max():.3f}]")
print(f"M_Body bbox canon: x[{B[:,0].min():.3f},{B[:,0].max():.3f}] y[{B[:,1].min():.3f},{B[:,1].max():.3f}] z[{B[:,2].min():.3f},{B[:,2].max():.3f}]")
# NN distance from A to B
nn = np.empty(len(A))
for i in range(0, len(A), 500):
    d = A[i:i+500, None, :] - B[None, :, :]
    nn[i:i+500] = np.sqrt((d*d).sum(axis=2)).min(axis=1)
print(f"NN distance flip->canon M_Body: median {np.median(nn)*1000:.1f}mm mean {np.mean(nn)*1000:.1f}mm frac<2mm {(nn<0.002).mean()*100:.1f}% frac>50mm {(nn>0.05).mean()*100:.1f}%")
# where are the far verts?
far = nn > 0.05
print(f"far verts by region (flip mesh coords): y>1.5: {(far & (A[:,1]>1.5)).sum()}, torso 1.0-1.5: {(far & (A[:,1]>1.0) & (A[:,1]<=1.5)).sum()}, hips 0.8-1.0: {(far & (A[:,1]>0.8) & (A[:,1]<=1.0)).sum()}, legs <0.8: {(far & (A[:,1]<=0.8)).sum()}")
# sample far verts
idx = np.where(far)[0][:8]
for i in idx:
    j = np.argmin(np.linalg.norm(B - A[i], axis=1))
    print(f"  flip vert {A[i].round(3)} -> nearest canon {B[j].round(3)} dist {nn[i]*1000:.0f}mm")

# --- facing direction: nose from M_Head ---
H = get_pos(gf, bf, "M_Head")
print(f"\nM_Head bbox: x[{H[:,0].min():.3f},{H[:,0].max():.3f}] y[{H[:,1].min():.3f},{H[:,1].max():.3f}] z[{H[:,2].min():.3f},{H[:,2].max():.3f}]")
# face verts: front of head = extreme z side; nose tip = max |z| at face height
print("head z extremes: max z vert", H[np.argmax(H[:,2])].round(3), " min z vert", H[np.argmin(H[:,2])].round(3))
# toe direction
wf, _ = worlds(gf); wc, _ = worlds(gc)
nf = {gf["nodes"][ni].get("name"): ni for ni in gf["skins"][0]["joints"]}
for nm in ["J_Toe_L", "J_Foot_L", "J_Ankle_L" if "J_Ankle_L" in nf else "J_Foot_L"]:
    print(f"flip {nm}: {wf[nf[nm]][:3,3].round(3)}")

# --- nearest-vert test for joints in flip file ---
# gather all skinned verts with their dominant joint
allpos = []; alldom = []
sk = gf["skins"][0]
for m in gf["meshes"]:
    for prim in m["primitives"]:
        at = prim["attributes"]
        if "JOINTS_0" not in at: continue
        pos = acc_array(gf, bf, at["POSITION"])
        J = acc_array(gf, bf, at["JOINTS_0"]).astype(int)
        W = acc_array(gf, bf, at["WEIGHTS_0"])
        dom = J[np.arange(len(pos)), W.argmax(axis=1)]
        allpos.append(pos); alldom.append(dom)
P = np.vstack(allpos); D = np.concatenate(alldom)
C = 2.174
F = np.eye(4); F[0,0] = -1; F[1,1] = -1; F[1,3] = C
Gm = np.eye(4); Gm[1,1] = -1; Gm[1,3] = C
print("\nnearest dominant-vert distance (mm) for key joints: F(W) vs G(W) vs W")
for nm in ["J_Hips","J_Spine1","J_Chest","J_Neck","J_Head","J_Clavicle_L","J_Shoulder_L","J_Elbow_L","J_Wrist_L",
           "J_IndexF1_L","J_Leg_L","J_Knee_L","J_Foot_L","J_Toe_L","J_Clavicle_R","J_Shoulder_R","J_Elbow_R","J_Wrist_R",
           "J_Leg_R","J_Knee_R","J_Foot_R"]:
    ji = sk["joints"].index(nf[nm])
    sel = D == ji
    if sel.sum() == 0:
        print(f"  {nm}: no dominant verts"); continue
    V = P[sel]
    pf = (F @ wf[nf[nm]])[:3,3]; pg = (Gm @ wf[nf[nm]])[:3,3]; pw = wf[nf[nm]][:3,3]
    df = np.linalg.norm(V - pf, axis=1).min()*1000
    dg = np.linalg.norm(V - pg, axis=1).min()*1000
    dw = np.linalg.norm(V - pw, axis=1).min()*1000
    print(f"  {nm:14s} n={sel.sum():4d} nearest: F {df:7.0f}mm  G {dg:7.0f}mm  W {dw:7.0f}mm   (Fpos {np.round(pf,2)} Gpos {np.round(pg,2)})")
