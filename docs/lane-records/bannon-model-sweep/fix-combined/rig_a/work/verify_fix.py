#!/usr/bin/env python3
"""verify_fix.py — verify a reframed GLB against the canonical reference.

1. Corrected diag (spec column-major IBMs): J_Head y, IBM failures.
2. Rest joint positions vs canonical: all J_* joints must match
   (except face joints, whose translations are the file's own).
3. FK check: apply the idle pose JSON (Blender-relative quaternions)
   to the fixed file AND to the canonical reference in numpy; posed
   joint positions must agree (same pose + same skeleton now).
Usage: verify_fix.py <fixed.glb> <ref.glb> <pose.json>
"""
import json, struct, sys
import numpy as np
sys.path.insert(0, __file__.rsplit("/", 1)[0])
from diag_fixed import load, acc_array, node_matrix

FACE = {"J_Jaw", "J_Tongue1", "J_Tongue2", "J_Tongue3", "J_Tongue4",
        "J_lowerTeeth", "J_upperTeeth", "J_Eye_L", "J_Eye_R"}


def worlds(gltf, pose=None):
    nodes = gltf["nodes"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    world = {}

    def local(i):
        m = node_matrix(nodes[i])
        if pose is not None:
            name = nodes[i].get("name")
            if name in pose:
                q = pose[name]["q"]
                x, y, z, w = q
                Rq = np.array([
                    [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
                    [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
                    [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
                # Blender pose rotation is relative to rest: R_bind @ Rq.
                T = np.eye(4); T[:3, 3] = m[:3, 3]
                R = np.eye(4); R[:3, :3] = m[:3, :3] @ Rq
                S = np.eye(4)
                m = T @ R @ S
                m[:3, 3] += np.array(pose[name]["loc"])
        return m

    def gw(i):
        if i in world:
            return world[i]
        m = local(i)
        if i in parent:
            m = gw(parent[i]) @ m
        world[i] = m
        return m

    for i in range(len(nodes)):
        gw(i)
    return world


def joint_pos(gltf, world):
    return {gltf["nodes"][ni].get("name"): world[ni][:3, 3]
            for ni in gltf["skins"][0]["joints"]}


def main(fixed_path, ref_path, pose_path):
    pose = json.load(open(pose_path))["bones"]
    gf, bf = load(fixed_path)
    gc, bc = load(ref_path)
    # 1. corrected diag
    wf = worlds(gf)
    joints = gf["skins"][0]["joints"]
    ibms = acc_array(gf, bf, gf["skins"][0]["inverseBindMatrices"])
    bad = 0; worst = 0.0
    for ji, ni in enumerate(joints):
        err = np.abs(ibms[ji] @ wf[ni] - np.eye(4)).max()
        worst = max(worst, err)
        if err > 1e-3:
            bad += 1
    pf = joint_pos(gf, wf)
    print(f"diag: J_Head y={pf['J_Head'][1]:.3f} J_Neck y={pf['J_Neck'][1]:.3f} "
          f"IBM failures {bad}/{len(joints)} worst {worst:.2e}")
    # 2. rest positions vs canonical
    wc = worlds(gc)
    pc = joint_pos(gc, wc)
    errs = []
    for name in pf:
        if name in FACE:
            continue
        errs.append((np.linalg.norm(pf[name] - pc[name]) * 1000, name))
    errs.sort(reverse=True)
    print("rest-pos vs canonical (non-face J_* + helpers), worst 8 (mm):")
    for e, name in errs[:8]:
        print(f"  {name:20s} {e:7.2f}")
    print(f"  median {float(np.median([e for e, _ in errs])):.2f} mm, "
          f"n>{5}mm: {sum(1 for e, _ in errs if e > 5)}")
    # 3. FK pose comparison
    wfp = worlds(gf, pose)
    wcp = worlds(gc, pose)
    ppf = joint_pos(gf, wfp)
    ppc = joint_pos(gc, wcp)
    perrs = []
    for name in ppf:
        if name in FACE:
            continue
        perrs.append((np.linalg.norm(ppf[name] - ppc[name]) * 1000, name))
    perrs.sort(reverse=True)
    print("posed-pos vs canonical (idle pose FK), worst 8 (mm):")
    for e, name in perrs[:8]:
        print(f"  {name:20s} {e:7.2f}")
    print(f"  median {float(np.median([e for e, _ in perrs])):.2f} mm, "
          f"n>{5}mm: {sum(1 for e, _ in perrs if e > 5)}")
    for name in ("J_Wrist_L", "J_Wrist_R", "J_Foot_L", "J_Head",
                 "J_MiddleF3_L", "J_Elbow_L", "J_Knee_L"):
        p = ppf[name]
        print(f"  posed {name}: ({p[0]:+.3f},{p[1]:+.3f},{p[2]:+.3f})")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], sys.argv[3])
