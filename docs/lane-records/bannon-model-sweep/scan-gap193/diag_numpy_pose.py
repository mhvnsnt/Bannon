#!/usr/bin/env python3
"""diag_numpy_pose.py — numpy rest-relative skinning of a GLB under the idle
pose (scan_poke's exact math): prints posed joint positions + where the arm
verts of each mesh actually land.

Decides: skin follows a wrong-posed skeleton (pose/rig mismatch -> the
model is fine, the RENDER is wrong for this rig) vs skin diverges from a
correct skeleton (weights/skin defect -> model defect).
Usage: diag_numpy_pose.py <glb>
"""
import json, os, sys
import numpy as np

WS = os.path.expanduser("~/workspace")
sys.path.insert(0, os.path.join(WS, "bannon-crush-pokethrough-program", "scans"))
from scan_poke import read_glb, acc_data, node_local, quat_mat_wxyz

POSE = os.path.join(WS, "bannon-newer-models-landing", "conv-ws3",
                    "idle_pose_2k26.json")


def main(path):
    js, blob = read_glb(path)
    pose = json.load(open(POSE))
    nodes = js["nodes"]
    name_of = {i: n.get("name") for i, n in enumerate(nodes)}
    skin = js["skins"][0]
    joints = skin["joints"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    rest_local = {i: node_local(nodes[i]) for i in range(len(nodes))}
    pose_R = {name: quat_mat_wxyz(np.array(b["q"], dtype=np.float64))
              for name, b in pose["bones"].items()}
    W_rest, W_posed = {}, {}
    order = []
    stack = [i for i in range(len(nodes)) if i not in parent]
    while stack:
        n = stack.pop()
        order.append(n)
        stack.extend(nodes[n].get("children", []))
    for n in order:
        M = rest_local[n].copy()
        p = parent.get(n)
        W_rest[n] = (W_rest[p] @ M) if p is not None and p in W_rest else M
        Mp = M.copy()
        if name_of[n] in pose_R:
            Mp[:3, :3] = Mp[:3, :3] @ pose_R[name_of[n]]
        W_posed[n] = (W_posed[p] @ Mp) if p is not None and p in W_posed else Mp
    S = np.zeros((len(joints), 4, 4))
    for k, jn in enumerate(joints):
        S[k] = W_posed[jn] @ np.linalg.inv(W_rest[jn])
    # posed joint positions (glTF space, y-up)
    print("POSED JOINT POSITIONS (glTF space):")
    for nm in ("J_Hips", "J_Spine1", "J_Chest", "J_Neck", "J_Head",
               "J_Shoulder_L", "J_Elbow_L", "J_Wrist_L", "J_MiddleF1_L",
               "J_Shoulder_R", "J_Elbow_R", "J_Wrist_R", "J_Knee_L",
               "J_Foot_L"):
        idx = [i for i, n in enumerate(nodes) if n.get("name") == nm]
        if not idx:
            continue
        t = W_posed[idx[0]][:3, 3]
        tr = W_rest[idx[0]][:3, 3]
        print(f"  {nm}: rest={np.round(tr, 3)} posed={np.round(t, 3)}")
    # posed arm verts per mesh
    print("POSED ARM VERTS (|x|>0.3 at rest):")
    for m in js["meshes"]:
        for p in m["primitives"]:
            at = p["attributes"]
            if "POSITION" not in at or "JOINTS_0" not in at:
                continue
            pos = acc_data(js, blob, at["POSITION"]).astype(np.float64)
            arm = np.abs(pos[:, 0]) > 0.30
            if arm.sum() < 50:
                continue
            J0 = acc_data(js, blob, at["JOINTS_0"])
            W0 = acc_data(js, blob, at["WEIGHTS_0"]).astype(np.float64)
            a0 = js["accessors"][at["WEIGHTS_0"]]
            if a0.get("normalized") and a0["componentType"] == 5121:
                W0 = W0 / 255.0
            v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
            out = np.zeros((len(pos), 3))
            for c in range(4):
                w = W0[:, c]
                mm = S[J0[:, c]]
                out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
            pa = out[arm]
            print(f"  {m.get('name')}: n={arm.sum()} posed y range "
                  f"[{pa[:, 1].min():.2f}, {pa[:, 1].max():.2f}] "
                  f"x [{pa[:, 0].min():.2f}, {pa[:, 0].max():.2f}] "
                  f"mean y {pa[:, 1].mean():.2f}")
            # lowest 1% of arm verts
            lo = np.sort(pa[:, 1])[:max(1, len(pa) // 100)]
            print(f"     lowest-1% mean y: {lo.mean():.2f} (min {lo.min():.2f})")
    # full posed mesh bbox
    allp = []
    for m in js["meshes"]:
        for p in m["primitives"]:
            at = p["attributes"]
            if "POSITION" not in at or "JOINTS_0" not in at:
                continue
            pos = acc_data(js, blob, at["POSITION"]).astype(np.float64)
            J0 = acc_data(js, blob, at["JOINTS_0"])
            W0 = acc_data(js, blob, at["WEIGHTS_0"]).astype(np.float64)
            a0 = js["accessors"][at["WEIGHTS_0"]]
            if a0.get("normalized") and a0["componentType"] == 5121:
                W0 = W0 / 255.0
            v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
            out = np.zeros((len(pos), 3))
            for c in range(4):
                w = W0[:, c]
                mm = S[J0[:, c]]
                out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
            allp.append(out)
    allp = np.concatenate(allp)
    print(f"FULL POSED BBOX x[{allp[:,0].min():.2f},{allp[:,0].max():.2f}] "
          f"y[{allp[:,1].min():.2f},{allp[:,1].max():.2f}] "
          f"z[{allp[:,2].min():.2f},{allp[:,2].max():.2f}]")


if __name__ == "__main__":
    main(sys.argv[1])
