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

for path in ("ref_2_10.glb", "ref_2_00_canon.glb"):
    g, b = load(path)
    print("="*20, path)
    print("scenes:", g.get("scenes"), "nodes:", len(g["nodes"]), "skins:", len(g.get("skins", [])))
    sk = g["skins"][0]
    print("skin skeleton root node:", sk.get("skeleton"), "name:", g["nodes"][sk["skeleton"]].get("name") if "skeleton" in sk else None)
    w, parent = worlds(g)
    # print top-level node chain: scene roots and their transforms
    for si, s in enumerate(g.get("scenes", [])):
        for r in s.get("nodes", []):
            print(f" scene root node {r}: name={g['nodes'][r].get('name')} keys={sorted(g['nodes'][r].keys())}")
            print("   matrix:", np.round(w[r], 3).tolist())
    # mesh nodes: which nodes have mesh, their parents
    for i, n in enumerate(g["nodes"]):
        if "mesh" in n:
            print(f" mesh node {i}: name={n.get('name')} mesh={n['mesh']} skin={n.get('skin')} parent={parent.get(i)}")
            print("   local:", {k: n[k] for k in ("translation","rotation","scale","matrix") if k in n})
            print("   world:\n", np.round(w[i], 3))
    # root joint(s)
    joints = sk["joints"]
    jset = set(joints)
    for ji in joints:
        if parent.get(ji) not in jset:
            print(f" root joint node {ji}: name={g['nodes'][ji].get('name')} parent={parent.get(ji)}")
            print("   local:", {k: g['nodes'][ji][k] for k in ("translation","rotation","scale","matrix") if k in g['nodes'][ji]})
    print(" animations:", "animations" in g, " extensionsUsed:", g.get("extensionsUsed"))
