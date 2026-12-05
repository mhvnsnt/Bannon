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

gf, bf = load("ref_2_10.glb"); gc, bc = load("ref_2_00_canon.glb")
nf = {gf["nodes"][ni].get("name"): ni for ni in gf["skins"][0]["joints"]}
nc = {gc["nodes"][ni].get("name"): ni for ni in gc["skins"][0]["joints"]}
print("joint name sets equal:", set(nf) == set(nc))
print("leg-ish names:", [n for n in nf if "Hip" in n or "Leg" in n or "Thigh" in n or "Knee" in n or "Ankle" in n or "Foot" in n or "Toe" in n])

def quat_to_R(q):
    x, y, z, w = q
    return np.array([
        [1-2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
        [2*(x*y+z*w), 1-2*(x*x+z*z), 2*(y*z-x*w)],
        [2*(x*z-y*w), 2*(y*z+x*w), 1-2*(x*x+y*y)]])

def rot_angle_axis(R):
    c = np.clip((np.trace(R)-1)/2, -1, 1)
    ang = np.degrees(np.arccos(c))
    # axis
    ax = np.array([R[2,1]-R[1,2], R[0,2]-R[2,0], R[1,0]-R[0,1]])
    n = np.linalg.norm(ax)
    return ang, (ax/n if n > 1e-6 else np.zeros(3))

print("\nFULL local comparison (flip vs canon): joints whose local T or R differs:")
ndiff = 0
for name in sorted(nf):
    nfi, nci = nf[name], nc[name]
    tf = np.array(gf["nodes"][nfi].get("translation", [0,0,0]))
    tc = np.array(gc["nodes"][nci].get("translation", [0,0,0]))
    dt = np.linalg.norm(tf-tc)
    qf = np.array(gf["nodes"][nfi].get("rotation", [0,0,0,1]), dtype=float)
    qc = np.array(gc["nodes"][nci].get("rotation", [0,0,0,1]), dtype=float)
    # quat double cover: compare both signs
    dq = min(np.linalg.norm(qf-qc), np.linalg.norm(qf+qc))
    if dt > 1e-6 or dq > 1e-3:
        ndiff += 1
        Rf = quat_to_R(qf); Rc = quat_to_R(qc)
        Rrel = Rf @ Rc.T
        ang, ax = rot_angle_axis(Rrel)
        print(f"  {name:20s} dT={dt*1000:7.2f}mm dq={dq:.4f} Rrel: {ang:6.1f}deg about ({ax[0]:+.2f},{ax[1]:+.2f},{ax[2]:+.2f})")
        print(f"      Qflip={np.round(qf,3)} Qcanon={np.round(qc,3)}")
print(f"total differing joints: {ndiff}/175")

# scale comparison
sdiff = []
for name in sorted(nf):
    sf = gf["nodes"][nf[name]].get("scale", [1,1,1])
    sc = gc["nodes"][nc[name]].get("scale", [1,1,1])
    if np.max(np.abs(np.array(sf)-np.array(sc))) > 1e-6:
        sdiff.append(name)
print("scale-differing joints:", sdiff)
