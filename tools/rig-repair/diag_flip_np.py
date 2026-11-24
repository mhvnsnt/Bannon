#!/usr/bin/env python3
"""diag_flip_np.py — numpy flip diagnostic under the 2K26 idle pose.

Same definition as diag_flip_direct.py (Blender): a triangle FLIPS if
its posed geometric normal points opposite its bind normal. Uses
rest-relative skinning (scan_poke.py pattern): S[k] = W_posed[k] @
inv(W_rest[k]); pose quats post-multiply the local rotation of the
60 J_ bones; helpers inherit parent motion only.

Usage:
  diag_flip_np.py <glb> <pose_json> <out_json> [--mesh NAME ...]
  --per-bone <mesh> <vert>   print 100%-weight candidate positions
                             for every influence on that vert
  --footprint                print per-helper influence footprints
                             (verts per mesh + bind bbox) for sub02/sub03
Validates against diag_flip_direct.py output (flips12: Brock sub02
48/57 sub03, Mil 39/43).
"""
import json, struct, sys
import numpy as np

_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}
POSE_DEFAULT = "idle_pose_2k26.json"


def read_glb(path):
    raw = open(path, "rb").read()
    jlen = struct.unpack("<I", raw[12:16])[0]
    js = json.loads(raw[20:20 + jlen])
    off = 20 + jlen
    blen = struct.unpack("<I", raw[off:off + 4])[0]
    return js, raw[off + 8:off + 8 + blen]


def acc_data(js, blob, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    dt = _COMP_DTYPES[a["componentType"]]
    n = _COMP_N[a["type"]]
    stride = bv.get("byteStride")
    if stride is None or stride == np.dtype(dt).itemsize * n:
        return np.frombuffer(blob, dtype=dt, count=a["count"] * n,
                             offset=o).reshape(-1, n).copy()
    raw = np.frombuffer(blob, dtype=np.uint8, offset=o,
                        count=stride * a["count"]).reshape(a["count"], stride)
    return (raw[:, :np.dtype(dt).itemsize * n].copy().view(dt)
            .reshape(a["count"], n))


def quat_mat(q):
    x, y, z, w = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def quat_mat_wxyz(q):
    w, x, y, z = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - w * z), 2 * (x * z + w * y)],
        [2 * (x * y + w * z), 1 - 2 * (x * x + z * z), 2 * (y * z - w * x)],
        [2 * (x * z - w * y), 2 * (y * z + w * x), 1 - 2 * (x * x + y * y)]])


def node_local(n):
    m = np.eye(4)
    if "matrix" in n:
        return np.array(n["matrix"], dtype=np.float64).reshape(4, 4).T
    t = n.get("translation", [0, 0, 0])
    r = n.get("rotation", [0, 0, 0, 1])
    s = n.get("scale", [1, 1, 1])
    m[:3, :3] = quat_mat(r) * np.array(s)
    m[:3, 3] = t
    return m


def skin_matrices(js, pose, parent_override=None, pose_extra=None):
    """Rest-relative skin matrices S[k] for every joint k.
    parent_override: {node_idx: new_parent_idx} — re-parenting experiment.
    pose_extra: {bone_name: 3x3 R} — extra local rotations (helper drive)."""
    nodes = js["nodes"]
    name_of = {i: n.get("name") for i, n in enumerate(nodes)}
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    if parent_override:
        for child, newp in parent_override.items():
            parent[child] = newp
    children = {}
    for c, p in parent.items():
        children.setdefault(p, []).append(c)
    rest_local = {i: node_local(nodes[i]) for i in range(len(nodes))}
    pose_R = {}
    for name, b in pose["bones"].items():
        q = b["q"][0] if isinstance(b["q"][0], list) else b["q"]
        pose_R[name] = quat_mat_wxyz(np.array(q, dtype=np.float64))
    if pose_extra:
        for name, R in pose_extra.items():
            pose_R[name] = (pose_R.get(name, np.eye(3)) @ R if name in pose_R
                            else R)
    W_rest, W_posed = {}, {}
    order = []
    stack = [i for i in range(len(nodes)) if i not in parent]
    while stack:
        n = stack.pop()
        order.append(n)
        stack.extend(children.get(n, []))
    for n in order:
        M = rest_local[n].copy()
        p = parent.get(n)
        W_rest[n] = (W_rest[p] @ M) if p is not None and p in W_rest else M
        Mp = M.copy()
        nm = name_of[n]
        if nm in pose_R:
            Mp[:3, :3] = Mp[:3, :3] @ pose_R[nm]
        W_posed[n] = (W_posed[p] @ Mp) if p is not None and p in W_posed else Mp
    joints = js["skins"][0]["joints"]
    S = np.zeros((len(joints), 4, 4))
    for k, jn in enumerate(joints):
        S[k] = W_posed[jn] @ np.linalg.inv(W_rest[jn])
    return S, name_of, joints


def skin_prim(js, blob, p, S):
    at = p["attributes"]
    pos = acc_data(js, blob, at["POSITION"]).astype(np.float64)
    J0 = acc_data(js, blob, at["JOINTS_0"])
    W0 = acc_data(js, blob, at["WEIGHTS_0"]).astype(np.float64)
    a0 = js["accessors"][at["WEIGHTS_0"]]
    if a0.get("normalized") and a0["componentType"] == 5121:
        W0 = W0 / 255.0
    v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
    out = np.zeros((len(pos), 3))
    sets = [(J0, W0)]
    if "JOINTS_1" in at and "WEIGHTS_1" in at:
        J1 = acc_data(js, blob, at["JOINTS_1"])
        W1 = acc_data(js, blob, at["WEIGHTS_1"]).astype(np.float64)
        a1 = js["accessors"][at["WEIGHTS_1"]]
        if a1.get("normalized") and a1["componentType"] == 5121:
            W1 = W1 / 255.0
        sets.append((J1, W1))
    for J, W in sets:
        for c in range(4):
            w = W[:, c]
            mm = S[J[:, c]]
            out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
    return out


def flip_count(pos, posed, tris):
    a, b, c = pos[tris[:, 0]], pos[tris[:, 1]], pos[tris[:, 2]]
    nb = np.cross(b - a, c - a)
    ap, bp, cp = posed[tris[:, 0]], posed[tris[:, 1]], posed[tris[:, 2]]
    np_ = np.cross(bp - ap, cp - ap)
    lnb = np.linalg.norm(nb, axis=1)
    lnp = np.linalg.norm(np_, axis=1)
    ok = (lnb > 1e-12) & (lnp > 1e-12)
    dot = np.einsum("ij,ij->i", nb, np_)
    flipped = np.where(ok & (dot < 0))[0]
    return flipped


def main():
    args = sys.argv[1:]
    per_bone = None
    footprint = "--footprint" in args
    if "--per-bone" in args:
        i = args.index("--per-bone")
        per_bone = (args[i + 1], int(args[i + 2]))
        del args[i:i + 3]
    if footprint:
        args.remove("--footprint")
    glb, pose_path, out = args[0], args[1], args[2]
    want = args[3:] or None
    pose = json.load(open(pose_path))
    js, blob = read_glb(glb)
    S, name_of, joints = skin_matrices(js, pose)
    jname = {k: name_of[jn] for k, jn in enumerate(joints)}
    report = {"glb": glb, "meshes": {}}
    for m in js["meshes"]:
        if want and m["name"] not in want:
            continue
        for pi, p in enumerate(m["primitives"]):
            if "JOINTS_0" not in p["attributes"]:
                continue
            at = p["attributes"]
            pos = acc_data(js, blob, at["POSITION"]).astype(np.float64)
            tris = (acc_data(js, blob, p["indices"]).astype(np.int64)
                    .ravel().reshape(-1, 3))
            posed = skin_prim(js, blob, p, S)
            fl = flip_count(pos, posed, tris)
            key = m["name"] if len(m["primitives"]) == 1 else \
                f"{m['name']}#{pi}"
            info = {"n_tris": len(tris), "n_flipped": int(len(fl)),
                    "flipped_tris": [int(x) for x in fl],
                    "flipped_verts": sorted(set(
                        int(v) for ti in fl for v in tris[ti]))}
            if len(fl):
                fpos = posed[np.unique(tris[fl])]
                info["flip_region"] = {
                    "x": [round(float(fpos[:, 0].min()), 3),
                          round(float(fpos[:, 0].max()), 3)],
                    "y": [round(float(fpos[:, 1].min()), 3),
                          round(float(fpos[:, 1].max()), 3)],
                    "z": [round(float(fpos[:, 2].min()), 3),
                          round(float(fpos[:, 2].max()), 3)]}
            report["meshes"][key] = info
            print(f"  {key}: {len(fl)}/{len(tris)} flipped", flush=True)
    json.dump(report, open(out, "w"), indent=1)
    print(f"WROTE {out}")

    if per_bone:
        mesh_name, vert = per_bone
        m = next(m for m in js["meshes"] if m["name"] == mesh_name)
        p = m["primitives"][0]
        at = p["attributes"]
        pos = acc_data(js, blob, at["POSITION"]).astype(np.float64)
        posed = skin_prim(js, blob, p, S)
        print(f"\n{mesh_name} vert {vert} bind {np.round(pos[vert], 4)} "
              f"posed {np.round(posed[vert], 4)}")
        v4 = np.append(pos[vert], 1.0)
        for sname in ("JOINTS_0", "JOINTS_1"):
            if sname not in at:
                continue
            J = acc_data(js, blob, at[sname])
            W = acc_data(js, blob, at[sname.replace("JOINTS", "WEIGHTS")]
                         ).astype(np.float64)
            for k in range(4):
                w = float(W[vert][k])
                if w <= 1e-6:
                    continue
                j = int(J[vert][k])
                cand = (S[j] @ v4)[:3]
                print(f"  100% {jname[j]:20s} w={w:.3f} -> "
                      f"{np.round(cand, 4)} "
                      f"(dist from posed {np.linalg.norm(cand - posed[vert]) * 1000:.1f} mm)")

    if footprint:
        print("\nHELPER FOOTPRINTS on sub02/sub03 (delt caps):")
        nodes = js["nodes"]
        for m in js["meshes"]:
            if m["name"] not in ("sub02_yCS_skin", "sub03_yCS_skin"):
                continue
            p = m["primitives"][0]
            at = p["attributes"]
            pos = acc_data(js, blob, at["POSITION"]).astype(np.float64)
            from collections import defaultdict
            foot = defaultdict(list)
            for sname in ("JOINTS_0", "JOINTS_1"):
                if sname not in at:
                    continue
                J = acc_data(js, blob, at[sname])
                W = acc_data(js, blob, at[sname.replace("JOINTS", "WEIGHTS")]
                             ).astype(np.float64)
                for v in range(len(pos)):
                    for k in range(4):
                        w = float(W[v][k])
                        if w > 0.05:
                            foot[jname[int(J[v][k])]].append((v, w))
            print(f"  == {m['name']} ({len(pos)} verts)")
            rows = []
            for nm, vw in foot.items():
                vs = np.array([v for v, _ in vw])
                mass = sum(w for _, w in vw)
                rows.append((mass, nm, len(vs),
                             pos[vs][:, 0].min(), pos[vs][:, 0].max(),
                             pos[vs][:, 1].min(), pos[vs][:, 1].max()))
            for mass, nm, nv, xmin, xmax, ymin, ymax in sorted(
                    rows, reverse=True)[:20]:
                print(f"    {nm:20s} mass {mass:7.1f} n {nv:4d} "
                      f"x [{xmin:+.3f},{xmax:+.3f}] y [{ymin:.3f},{ymax:.3f}]")


if __name__ == "__main__":
    main()
