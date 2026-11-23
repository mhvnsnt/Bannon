#!/usr/bin/env python3
"""Pose a 2K26 GLB by deforming its mesh with linear blend skinning.

Why this exists: the 2K converter writes the skeleton in the .mcd Y-down
frame while the mesh is upright — the GLB joint world positions are
INVERTED vs the mesh (J_Head sits at Z=0.4 while the mesh head is at
Z=1.75). Naive Blender posing rotates bones in the inverted frame, so
an "elbow flex" swings the forearm sideways and close-up cameras aimed
at joint positions frame the wrong body part. (Same root cause the
Sting lane hit: "naive posing looks wrong — Y-down frame artifact".)

This script poses in the CORRECT frame instead:
  1. FK in the GLB frame (rest translations/quats as stored).
  2. The desired rotation is specified in the GAME frame (upright,
     facing +Z) and conjugated into the GLB frame by X180 (the 180
     about-X flip between the frames — ROTATION_FRAME.md's flip).
  3. The world rotation is conjugated into the joint's rest-local frame
     and applied delta-first to the joint's local rotation.
  4. The mesh is deformed by LBS: v' = sum w_j (M_new_j x IBM_j) v,
     with M_new in the GLB frame (same frame as the IBMs).
  5. The deformed positions/normals are written back into a COPY of
     the GLB at the same accessor offsets — the skin stays, but at rest
     pose the skinning is identity, so Blender renders the pre-deformed
     mesh as-is. No armature posing needed at render time.

Usage:
  pose_deform.py in.glb out.glb --pose elbow90|twist90 [--joint J_Elbow_L]
  --pose elbow90: flex the elbow 90 deg (forearm down -> forward).
  --pose twist90: twist the forearm 90 deg about its long axis.
Prints the posed joint positions (game frame + Blender coords) as JSON
for the render script's camera framing.
"""
import json
import math
import struct
import sys

import numpy as np

X180 = np.array([[1, 0, 0], [0, -1, 0], [0, 0, -1]], dtype=np.float64)


def quat_to_mat(q):
    x, y, z, w = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)],
    ], dtype=np.float64)


def axis_angle_mat(axis, angle):
    axis = np.asarray(axis, dtype=np.float64)
    axis = axis / np.linalg.norm(axis)
    x, y, z = axis
    c, s = math.cos(angle), math.sin(angle)
    C = 1 - c
    return np.array([
        [c + x * x * C, x * y * C - z * s, x * z * C + y * s],
        [y * x * C + z * s, c + y * y * C, y * z * C - x * s],
        [z * x * C - y * s, z * y * C + x * s, c + z * z * C],
    ], dtype=np.float64)


def node_local_matrix(node):
    if "matrix" in node:
        return np.array(node["matrix"], dtype=np.float64).reshape(4, 4).T
    m = np.eye(4)
    if "translation" in node:
        m[:3, 3] = node["translation"]
    r = np.eye(3)
    if "rotation" in node:
        r = quat_to_mat(node["rotation"])
    if "scale" in node:
        r = r @ np.diag(node["scale"])
    m[:3, :3] = r
    return m


def load_glb(path):
    data = bytearray(open(path, "rb").read())
    jlen = struct.unpack("<I", data[12:16])[0]
    js = json.loads(bytes(data[20:20 + jlen]))
    blen = struct.unpack("<I", data[20 + jlen:24 + jlen])[0]
    bin_off = 20 + jlen + 8
    return data, js, bytes(data[bin_off:bin_off + blen]), bin_off


def accessor_array(js, binary, ai):
    a = js["accessors"][ai]
    bv = js["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    dt = {5121: np.uint8, 5123: np.uint16, 5125: np.uint32,
          5126: np.float32}[a["componentType"]]
    comp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4,
            "MAT4": 16}[a["type"]]
    arr = np.frombuffer(binary, dtype=dt, count=a["count"] * comp,
                        offset=off)
    if a["type"] == "MAT4":
        return arr.reshape(a["count"], 4, 4)
    return arr.reshape(a["count"], comp)


def accessor_byte_range(js, ai):
    a = js["accessors"][ai]
    bv = js["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    size = {5121: 1, 5123: 2, 5125: 4, 5126: 4}[a["componentType"]]
    comp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4,
            "MAT4": 16}[a["type"]]
    return off, a["count"] * comp * size


def fk_game(js, local_mats, parent):
    """World matrices in the GAME frame (upright, facing +Z), following
    ROTATION_FRAME.md: every GLB rest translation is flipped (x,-y,-z)
    and every rest rotation is conjugated by X180. The GLB's native
    world matrices are wrong (J_Head at 0.4 m); this FK is the one that
    puts the head at ~1.75 m and the ankles at ~0.1 m.
    local_mats are the GLB native local matrices (as stored)."""
    game_local = []
    for m in local_mats:
        g = np.eye(4)
        t = m[:3, 3]
        g[:3, 3] = [t[0], -t[1], -t[2]]
        g[:3, :3] = X180 @ m[:3, :3] @ X180.T
        game_local.append(g)
    world = {}
    done = set()
    for _ in range(len(js["nodes"]) + 1):
        for i in range(len(js["nodes"])):
            if i in done:
                continue
            if parent[i] is None or parent[i] in done:
                world[i] = (game_local[i] if parent[i] is None
                            else world[parent[i]] @ game_local[i])
                done.add(i)
    return world, game_local


def fk(js, local_mats, parent):
    """World matrices for every node, in the GLB frame (native, as
    stored — reproduces the GLB's own bind matrices; used only for the
    mesh node transform)."""
    world = {}
    done = set()
    for _ in range(len(js["nodes"]) + 1):
        for i in range(len(js["nodes"])):
            if i in done:
                continue
            if parent[i] is None or parent[i] in done:
                world[i] = (local_mats[i] if parent[i] is None
                            else world[parent[i]] @ local_mats[i])
                done.add(i)
    return world


def main():
    args = sys.argv[1:]
    src, dst = args[0], args[1]
    pose = "elbow90"
    joint_name = "J_Elbow_L"
    for i, a in enumerate(args):
        if a == "--pose":
            pose = args[i + 1]
        if a == "--joint":
            joint_name = args[i + 1]

    data, js, binary, bin_off = load_glb(src)
    nodes = js["nodes"]
    parent = {i: None for i in range(len(nodes))}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    name_to_node = {n.get("name"): i for i, n in enumerate(nodes)}
    skin = js["skins"][0]
    joint_nodes = skin["joints"]
    joint_index = {node: k for k, node in enumerate(joint_nodes)}
    ibms = accessor_array(js, binary, skin["inverseBindMatrices"])
    # glTF stores MAT4 column-major; numpy reshape gives rows — transpose.
    ibms = np.transpose(ibms, (0, 2, 1))

    local_mats = [node_local_matrix(n) for n in nodes]
    # Game-frame FK (ROTATION_FRAME.md convention) — the CORRECT rest pose.
    rest_world, game_local = fk_game(js, local_mats, parent)
    # Native GLB-frame FK — only for the mesh node transforms.
    native_world = fk(js, local_mats, parent)

    # --- validation: rest joint heights in the GAME frame ---
    def game_pos(node_idx, world):
        return world[node_idx][:3, 3]
    print("REST heights (game frame):")
    for nm in ("J_Hips", "J_Head", "J_Ankle_L", "J_Ankle_R",
               "J_Shoulder_L", "J_Elbow_L", "J_Wrist_L"):
        if nm in name_to_node:
            p = game_pos(name_to_node[nm], rest_world)
            print(f"  {nm:14s} ({p[0]:+.3f}, {p[1]:+.3f}, {p[2]:+.3f})")

    # --- pose: world rotation in the GAME frame ---
    jnode = name_to_node[joint_name]
    if pose == "elbow90":
        # Forearm down -> forward: rotate about game X by -90 deg.
        q_game = axis_angle_mat([1, 0, 0], math.radians(-90))
    elif pose == "twist90":
        # About the forearm long axis (elbow -> wrist, game frame).
        el = game_pos(jnode, rest_world)
        wr = game_pos(name_to_node["J_Wrist_L"], rest_world)
        axis = wr - el
        q_game = axis_angle_mat(axis, math.radians(90))
    else:
        raise ValueError(f"unknown pose {pose}")
    # Conjugate the world rotation into the joint's rest-local frame
    # (game frame) and apply it delta-first to the local rotation.
    rw = rest_world[jnode][:3, :3]
    delta = rw.T @ q_game @ rw
    new_game_local = list(game_local)
    m = new_game_local[jnode].copy()
    m[:3, :3] = m[:3, :3] @ delta
    new_game_local[jnode] = m
    # FK with the posed local matrix (game frame): reuse fk_game's
    # composition by calling it with pre-converted locals. fk_game
    # flips/conjugates its input, so instead compose directly here.
    posed_world = {}
    done = set()
    for _ in range(len(nodes) + 1):
        for i in range(len(nodes)):
            if i in done:
                continue
            if parent[i] is None or parent[i] in done:
                posed_world[i] = (new_game_local[i] if parent[i] is None
                                  else posed_world[parent[i]]
                                  @ new_game_local[i])
                done.add(i)

    print(f"POSED {pose} on {joint_name} (game frame):")
    for nm in ("J_Elbow_L", "J_Wrist_L", "J_Head"):
        if nm in name_to_node:
            p = game_pos(name_to_node[nm], posed_world)
            print(f"  {nm:14s} ({p[0]:+.3f}, {p[1]:+.3f}, {p[2]:+.3f})")

    # Convert the posed world matrices to the GLB frame (the IBMs' frame):
    # M_glb = X180 @ M_game @ X180.
    X180_4 = np.eye(4)
    X180_4[:3, :3] = X180
    posed_glb = {i: X180_4 @ posed_world[i] @ X180_4
                 for i in posed_world}

    # --- deform every skinned mesh by LBS ---
    # Mesh node world matrices (rest) — the mesh node's own transform.
    mesh_world = {}
    for mi, mesh in enumerate(js["meshes"]):
        for ni, n in enumerate(nodes):
            if n.get("mesh") == mi:
                mesh_world[mi] = native_world[ni]
    for mi, mesh in enumerate(js["meshes"]):
        prim = mesh["primitives"][0]
        attrs = prim["attributes"]
        if "JOINTS_0" not in attrs:
            continue
        pos = accessor_array(js, binary, attrs["POSITION"]).astype(np.float64)
        joints = accessor_array(js, binary, attrs["JOINTS_0"]).astype(int)
        weights = accessor_array(js, binary, attrs["WEIGHTS_0"]).astype(np.float64)
        nrm = None
        if "NORMAL" in attrs:
            nrm = accessor_array(js, binary, attrs["NORMAL"]).astype(np.float64)
        # Per-vertex joint matrices: M_new x IBM, in GLB frame.
        new_pos = np.zeros_like(pos)
        new_nrm = np.zeros_like(nrm) if nrm is not None else None
        for k in range(4):
            jn = joints[:, k]
            w = weights[:, k]
            mask = w > 0
            if not mask.any():
                continue
            # joint world (posed) x IBM for each referenced joint
            mats = np.array([posed_glb[joint_nodes[j]] @ ibms[j]
                             for j in range(len(joint_nodes))])
            sel = mats[jn[mask]]  # (nv,4,4)
            pv = np.concatenate([pos[mask], np.ones((mask.sum(), 1))], axis=1)
            tv = np.einsum("nij,nj->ni", sel, pv)[:, :3]
            new_pos[mask] += tv * w[mask, None]
            if nrm is not None:
                nv = np.einsum("nij,nj->ni", sel[:, :3, :3], nrm[mask])
                new_nrm[mask] += nv * w[mask, None]
        if nrm is not None:
            ln = np.linalg.norm(new_nrm, axis=1, keepdims=True)
            new_nrm = new_nrm / np.where(ln > 1e-9, ln, 1.0)
        # Mesh node transform (rest world) — usually identity.
        mw = mesh_world.get(mi, np.eye(4))
        if not np.allclose(mw, np.eye(4)):
            pv = np.concatenate([new_pos, np.ones((len(new_pos), 1))], axis=1)
            new_pos = (mw @ pv.T).T[:, :3]
            if nrm is not None:
                new_nrm = (mw[:3, :3] @ new_nrm.T).T
        # Write back into the binary chunk at the same offsets.
        for ai, arr in ((attrs["POSITION"], new_pos),
                        (attrs.get("NORMAL"), new_nrm)):
            if ai is None or arr is None:
                continue
            off, _ = accessor_byte_range(js, ai)
            data[bin_off + off:bin_off + off + arr.size * 4] = \
                arr.astype(np.float32).tobytes()
    open(dst, "wb").write(bytes(data))
    print(f"wrote {dst} ({len(data)//1024}K)")

    # Posed elbow position for render framing (game frame -> Blender).
    el = game_pos(jnode, posed_world)
    blender = [float(el[0]), float(-el[2]), float(el[1])]
    print(json.dumps({"pose": pose, "joint": joint_name,
                      "elbow_game": [round(float(v), 3) for v in el],
                      "elbow_blender": [round(v, 3) for v in blender]}))


if __name__ == "__main__":
    main()
