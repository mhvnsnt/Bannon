import json, struct, sys, hashlib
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

def ibm_check(gltf, b, world, transpose):
    sk = gltf["skins"][0]
    ibms = acc_array(gltf, b, sk["inverseBindMatrices"])
    if transpose:
        ibms = np.transpose(ibms, (0, 2, 1))
    bad = 0; worst = 0.0; worst_name = ""
    for ji, ni in enumerate(sk["joints"]):
        err = np.abs(ibms[ji] @ world[ni] - np.eye(4)).max()
        if err > worst:
            worst = err; worst_name = gltf["nodes"][ni].get("name")
        if err > 1e-3: bad += 1
    return bad, worst, worst_name

for path in ("ref_2_10.glb", "ref_2_00_canon.glb"):
    g, b = load(path)
    w, _ = worlds(g)
    bad_raw, worst_raw, wn_raw = ibm_check(g, b, w, False)
    bad_t, worst_t, wn_t = ibm_check(g, b, w, True)
    print(f"{path}: IBM-check as-read(transposed bug): {bad_raw}/175 worst {worst_raw:.3f} ({wn_raw})")
    print(f"{path}: IBM-check TRANSPOSE-CORRECTED: {bad_t}/175 worst {worst_t:.4f} ({wn_t})")

# Per-joint F-mapping: F(flip) vs canon
gf, bf = load("ref_2_10.glb"); gc, bc = load("ref_2_00_canon.glb")
wf, _ = worlds(gf); wc, _ = worlds(gc)
names_f = {gf["nodes"][ni].get("name"): ni for ni in gf["skins"][0]["joints"]}
names_c = {gc["nodes"][ni].get("name"): ni for ni in gc["skins"][0]["joints"]}
C = 2.174
F = np.eye(4); F[0,0] = -1; F[1,1] = -1; F[1,3] = C
errs = []
for name, ni_f in names_f.items():
    if name not in names_c: 
        print("missing in canon:", name); continue
    pf = (F @ wf[ni_f])[:3, 3]
    pc = wc[names_c[name]][:3, 3]
    e = np.linalg.norm(pf - pc)
    errs.append((e, name, pf, pc))
errs.sort(reverse=True)
print(f"\nF(flip) vs canon position error: median {np.median([e[0] for e in errs])*1000:.1f}mm, "
      f"mean {np.mean([e[0] for e in errs])*1000:.1f}mm, max {errs[0][0]*1000:.1f}mm")
print("worst 12:")
for e, name, pf, pc in errs[:12]:
    print(f"  {name}: err {e*1000:.1f}mm  F(flip)=({pf[0]:.3f},{pf[1]:.3f},{pf[2]:.3f}) canon=({pc[0]:.3f},{pc[1]:.3f},{pc[2]:.3f})")
print("best 5:")
for e, name, pf, pc in errs[-5:]:
    print(f"  {name}: err {e*1000:.1f}mm")
n_good = sum(1 for e, *_ in errs if e < 0.005)
print(f"joints within 5mm of F-map: {n_good}/{len(errs)}")

# mesh comparison: hash POSITION of each mesh by name
def mesh_hashes(g, b):
    out = {}
    for m in g["meshes"]:
        prim = m["primitives"][0]
        pos = acc_array(g, b, prim["attributes"]["POSITION"])
        out[m["name"]] = (pos.shape, hashlib.md5(np.ascontiguousarray(pos)).hexdigest()[:12])
    return out
hf = mesh_hashes(gf, bf); hc = mesh_hashes(gc, bc)
print("\nmesh POSITION compare (flip vs canon):")
for k in sorted(set(hf) | set(hc)):
    print(f"  {k}: flip={hf.get(k)} canon={hc.get(k)} {'SAME' if hf.get(k)==hc.get(k) else 'DIFF'}")
