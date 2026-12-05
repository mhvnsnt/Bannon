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
wf, pf = worlds(gf); wc, pc = worlds(gc)

# --- mesh difference by region ---
def get_pos(g, b, mesh_name):
    for m in g["meshes"]:
        if m["name"] == mesh_name:
            return acc_array(g, b, m["primitives"][0]["attributes"]["POSITION"])
    return None
pf10 = get_pos(gf, bf, "M_Body"); pc00 = get_pos(gc, bc, "M_Body")
d = pf10 - pc00
mag = np.linalg.norm(d, axis=1)
print(f"M_Body per-vertex displacement flip-vs-canon: median {np.median(mag)*1000:.1f}mm mean {np.mean(mag)*1000:.1f}mm max {mag.max()*1000:.1f}mm")
# by region (use canon positions)
for name, sel in [
    ("head y>1.5", pc00[:,1] > 1.5),
    ("torso 1.0<y<=1.5", (pc00[:,1] > 1.0) & (pc00[:,1] <= 1.5)),
    ("hips 0.8<y<=1.0", (pc00[:,1] > 0.8) & (pc00[:,1] <= 1.0)),
    ("legs y<=0.8", pc00[:,1] <= 0.8),
    ("left arm x>0.25,y>1.0", (pc00[:,0] > 0.25) & (pc00[:,1] > 1.0)),
    ("right arm x<-0.25,y>1.0", (pc00[:,0] < -0.25) & (pc00[:,1] > 1.0)),
    ("left hand x>0.6,y 1.2-1.5", (pc00[:,0] > 0.6) & (pc00[:,1] > 1.2) & (pc00[:,1] < 1.5)),
]:
    if sel.sum():
        print(f"  {name}: n={sel.sum()} median {np.median(mag[sel])*1000:.1f}mm mean {np.mean(mag[sel])*1000:.1f}mm max {mag[sel].max()*1000:.1f}mm")
        print(f"      mean delta (dx,dy,dz)mm: {(d[sel].mean(axis=0)*1000).round(1)}")

# --- local transform comparison for key joints ---
nf = {gf["nodes"][ni].get("name"): ni for ni in gf["skins"][0]["joints"]}
nc = {gc["nodes"][ni].get("name"): ni for ni in gc["skins"][0]["joints"]}
def quat_to_str(q):
    return f"({q[0]:+.3f},{q[1]:+.3f},{q[2]:+.3f},{q[3]:+.3f})"
print("\nlocal transforms flip vs canon (translation mm, rotation quat xyzw):")
for name in ["J_Hips","J_Spine1","J_Neck","J_Head","J_Clavicle_L","J_Shoulder_L","J_Elbow_L","J_Wrist_L",
             "J_Hip_L","J_Knee_L","J_Ankle_L","J_Foot_L","J_Shoulder_R","J_Elbow_R","J_Wrist_R",
             "J_Hip_R","J_Knee_R","J_Foot_R"]:
    nfi, nci = nf[name], nc[name]
    tf = np.array(gf["nodes"][nfi].get("translation", [0,0,0]))*1000
    tc = np.array(gc["nodes"][nci].get("translation", [0,0,0]))*1000
    qf = gf["nodes"][nfi].get("rotation", [0,0,0,1]); qc = gc["nodes"][nci].get("rotation", [0,0,0,1])
    print(f"{name:14s} Tflip=({tf[0]:+7.1f},{tf[1]:+7.1f},{tf[2]:+7.1f}) Tcanon=({tc[0]:+7.1f},{tc[1]:+7.1f},{tc[2]:+7.1f})")
    print(f"{'':14s} Qflip={quat_to_str(qf)} Qcanon={quat_to_str(qc)}")
    # world positions
    wpf = wf[nfi][:3,3]; wpc = wc[nci][:3,3]
    print(f"{'':14s} Wflip=({wpf[0]:+.3f},{wpf[1]:+.3f},{wpf[2]:+.3f}) Wcanon=({wpc[0]:+.3f},{wpc[1]:+.3f},{wpc[2]:+.3f})")
