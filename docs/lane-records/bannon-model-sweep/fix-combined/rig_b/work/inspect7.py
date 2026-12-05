import json, struct, sys
import numpy as np
sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/scan-gap193")
from diag_flip import acc_array

def load(path):
    data = open(path, "rb").read()
    clen, _ = struct.unpack("<II", data[12:20])
    gltf = json.loads(data[20:20 + clen])
    blen, _ = struct.unpack("<II", data[20 + clen:28 + clen])
    return gltf, data[28 + clen:28 + clen + blen]

gf, bf = load("ref_2_10.glb"); gc, bc = load("ref_2_00_canon.glb")
# hierarchy check: parents by name
def parents(g):
    p = {}
    for i, n in enumerate(g["nodes"]):
        for c in n.get("children", []):
            p[g["nodes"][c].get("name")] = g["nodes"][i].get("name")
    return p
pf, pc = parents(gf), parents(gc)
diff = {k: (pf.get(k), pc.get(k)) for k in set(pf) | set(pc) if pf.get(k) != pc.get(k)}
print("parent differences by node name:", diff if diff else "NONE (hierarchies identical)")
# joints order in skins[0].joints: same order?
jf = [gf["nodes"][i].get("name") for i in gf["skins"][0]["joints"]]
jc = [gc["nodes"][i].get("name") for i in gc["skins"][0]["joints"]]
print("joint order identical:", jf == jc)
# mesh NN identity for all meshes (by name)
def get_pos(g, b, mesh_name):
    for m in g["meshes"]:
        if m["name"] == mesh_name:
            return acc_array(g, b, m["primitives"][0]["attributes"]["POSITION"])
    return None
names = sorted({m["name"] for m in gf["meshes"]} | {m["name"] for m in gc["meshes"]})
for nm in names:
    A = get_pos(gf, bf, nm); B = get_pos(gc, bc, nm)
    if A is None or B is None:
        print(f"  {nm}: only in one file"); continue
    if len(A) != len(B):
        print(f"  {nm}: DIFF COUNT flip={len(A)} canon={len(B)}")
        continue
    nn = np.empty(len(A))
    for i in range(0, len(A), 500):
        d = A[i:i+500, None, :] - B[None, :, :]
        nn[i:i+500] = np.sqrt((d*d).sum(axis=2)).min(axis=1)
    print(f"  {nm}: n={len(A)} NN median {np.median(nn)*1000:.2f}mm max {nn.max()*1000:.2f}mm {'IDENTICAL' if nn.max() < 0.002 else 'DIFF'}")
# weights check: are JOINTS/WEIGHTS identical by mesh (order-independent)? compare sorted joint-index histograms
def skin_sig(g, b, mesh_name):
    for m in g["meshes"]:
        if m["name"] == mesh_name:
            prim = m["primitives"][0]
            J = acc_array(g, b, prim["attributes"]["JOINTS_0"]).astype(int)
            W = acc_array(g, b, prim["attributes"]["WEIGHTS_0"])
            return J, W
    return None, None
for nm in ["M_Body", "M_Head"]:
    Jf, Wf = skin_sig(gf, bf, nm); Jc, Wc = skin_sig(gc, bc, nm)
    # sort rows by joint tuple to compare order-independently
    def rowsig(J, W):
        rows = sorted([tuple(sorted([(int(J[i,k]), round(float(W[i,k]),4)) for k in range(4) if W[i,k] > 0])) for i in range(len(J))])
        return rows
    print(f"  {nm} skin rows identical (order-independent): {rowsig(Jf,Wf)==rowsig(Jc,Wc)}")
