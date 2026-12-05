#!/usr/bin/env python3
"""diag_arm_weights.py — diagnose stretched-limb-under-pose defects.

For a GLB: (1) checks IBM x worldBind == identity per joint (bad IBMs
stretch limbs under pose); (2) lists the top joints of bind-pose arm
verts (|x| > 0.3) to catch far-weight mis-maps.
Usage: diag_arm_weights.py <glb>
"""
import json, os, sys
import numpy as np

WS = os.path.expanduser("~/workspace")
sys.path.insert(0, os.path.join(WS, "bannon-crush-pokethrough-program", "scans"))
from scan_poke import read_glb, acc_data, node_local

ARM_KEYS = ("arm", "forearm", "hand", "finger", "shoulder", "clavicle",
            "wrist", "elbow", "delt")


def main(path):
    js, blob = read_glb(path)
    nodes = js["nodes"]
    skins = js.get("skins", [])
    print(f"skins: {len(skins)}, nodes: {len(nodes)}")
    for si, sk in enumerate(skins):
        joints = sk["joints"]
        ibms = acc_data(js, blob, sk["inverseBindMatrices"]).reshape(-1, 4, 4)
        # world bind per node
        parent = {}
        for i, n in enumerate(nodes):
            for c in n.get("children", []):
                parent[c] = i
        world = {}
        def wbind(i):
            if i in world:
                return world[i]
            m = node_local(nodes[i])
            if i in parent:
                m = wbind(parent[i]) @ m
            world[i] = m
            return m
        worst = []
        for ji, node_idx in enumerate(joints):
            err = np.abs(ibms[ji] @ wbind(node_idx) - np.eye(4)).max()
            worst.append((err, nodes[node_idx].get("name", f"node{node_idx}")))
        worst.sort(reverse=True)
        print(f"skin {si}: {len(joints)} joints, IBM check (max |IBM@bind - I|):")
        for err, name in worst[:8]:
            print(f"   {err:.4f}  {name}")
        bad = [w for w in worst if w[0] > 0.01]
        print(f"   joints with IBM error > 0.01: {len(bad)}")
    # arm verts: top joints
    for mi, mesh in enumerate(js.get("meshes", [])):
        for pi, prim in enumerate(mesh["primitives"]):
            if "JOINTS_0" not in prim["attributes"] or "POSITION" not in prim["attributes"]:
                continue
            pos = acc_data(js, blob, prim["attributes"]["POSITION"]).astype(np.float64)
            j0 = acc_data(js, blob, prim["attributes"]["JOINTS_0"])
            w0 = acc_data(js, blob, prim["attributes"]["WEIGHTS_0"]).astype(np.float64)
            # normalize uint8 weights if needed
            a = js["accessors"][prim["attributes"]["WEIGHTS_0"]]
            if a.get("normalized"):
                w0 = w0 / 255.0
            jnames = [nodes[i].get("name", f"n{i}") for i in skins[0]["joints"]] if skins else []
            arm = np.abs(pos[:, 0]) > 0.30
            if arm.sum() == 0:
                continue
            top = j0[arm][np.arange(arm.sum()), w0[arm].argmax(axis=1)]
            from collections import Counter
            cnt = Counter(jnames[t] if t < len(jnames) else f"j{t}" for t in top)
            nonarm = sum(1 for t in top
                         if not any(k in (jnames[t] if t < len(jnames) else "").lower() for k in ARM_KEYS))
            print(f"mesh {mesh.get('name')} prim {pi}: {arm.sum()} arm verts "
                  f"(|x|>0.3); top-joint NOT an arm joint: {nonarm}")
            print(f"   top joints: {cnt.most_common(8)}")


if __name__ == "__main__":
    main(sys.argv[1])
