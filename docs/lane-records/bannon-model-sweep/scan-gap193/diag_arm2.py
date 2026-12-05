#!/usr/bin/env python3
"""diag_arm2.py — Goldust follow-up: (1) correct IBM check (account for the
mesh node's global transform); (2) JOINTS_1/WEIGHTS_1 (second influence set)
on bind-pose arm verts — the hidden-weight class from AGENTS.md.
Usage: diag_arm2.py <glb>
"""
import json, os, sys
from collections import Counter
import numpy as np

WS = os.path.expanduser("~/workspace")
sys.path.insert(0, os.path.join(WS, "bannon-crush-pokethrough-program", "scans"))
from scan_poke import read_glb, acc_data, node_local

ARM_KEYS = ("arm", "forearm", "hand", "finger", "shoulder", "clavicle",
            "wrist", "elbow", "delt", "bicep", "ebw", "tw0")


def main(path):
    js, blob = read_glb(path)
    nodes = js["nodes"]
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
    sk = js["skins"][0]
    joints = sk["joints"]
    jnames = [nodes[i].get("name", f"n{i}") for i in joints]
    ibms = acc_data(js, blob, sk["inverseBindMatrices"]).reshape(-1, 4, 4)
    # mesh node global transform (node carrying a skinned mesh)
    mesh_node = next(i for i, n in enumerate(nodes)
                     if "mesh" in n and "skin" in n)
    m_mesh = wbind(mesh_node)
    print(f"mesh node: {nodes[mesh_node].get('name')} global==I? "
          f"{np.abs(m_mesh - np.eye(4)).max():.4f}")
    errs = []
    for ji, node_idx in enumerate(joints):
        # correct relation at bind: jointGlobal @ IBM == meshGlobal
        err = np.abs(wbind(node_idx) @ ibms[ji] - m_mesh).max()
        errs.append((err, jnames[ji]))
    errs.sort(reverse=True)
    print("IBM check (corrected frame), worst 10:")
    for err, name in errs[:10]:
        print(f"   {err:.4f}  {name}")
    print(f"   joints with err > 0.01: {sum(1 for e, _ in errs if e > 0.01)}")
    arm_errs = [(e, n) for e, n in errs
                if any(k in n.lower() for k in ARM_KEYS)]
    print(f"   arm joints with err > 0.01: {sum(1 for e, _ in arm_errs if e > 0.01)}")
    for e, n in sorted(arm_errs, reverse=True)[:6]:
        print(f"     {e:.4f}  {n}")
    # second influence set on arm verts
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            at = prim["attributes"]
            if "POSITION" not in at or "JOINTS_0" not in at:
                continue
            pos = acc_data(js, blob, at["POSITION"]).astype(np.float64)
            arm = np.abs(pos[:, 0]) > 0.30
            if arm.sum() == 0:
                continue
            print(f"mesh {mesh.get('name')}: {arm.sum()} arm verts")
            for s in ("0", "1"):
                jk, wk = f"JOINTS_{s}", f"WEIGHTS_{s}"
                if jk not in at:
                    print(f"   set {s}: absent")
                    continue
                j = acc_data(js, blob, at[jk])
                w = acc_data(js, blob, at[wk]).astype(np.float64)
                a = js["accessors"][at[wk]]
                if a.get("normalized"):
                    w = w / 255.0
                top = j[arm][np.arange(arm.sum()), w[arm].argmax(axis=1)]
                topw = w[arm].max(axis=1)
                nonarm = [t for t, tw in zip(top, topw)
                          if not any(k in jnames[t].lower() for k in ARM_KEYS)]
                print(f"   set {s}: mean top weight {topw.mean():.2f}; "
                      f"top-joint non-arm: {len(nonarm)}/{arm.sum()}")
                if nonarm:
                    print(f"      non-arm top joints: "
                          f"{Counter(jnames[t] for t in nonarm).most_common(6)}")
                # total non-arm weight per arm vert (all 4 slots)
                wsum_nonarm = np.array([
                    sum(wv for jv, wv in zip(jrow, wrow)
                        if not any(k in jnames[jv].lower() for k in ARM_KEYS))
                    for jrow, wrow in zip(j[arm], w[arm])])
                print(f"      mean non-arm weight share: {wsum_nonarm.mean():.3f}, "
                      f"max {wsum_nonarm.max():.3f}, "
                      f"verts with >0.5 non-arm: {(wsum_nonarm > 0.5).sum()}")


if __name__ == "__main__":
    main(sys.argv[1])
