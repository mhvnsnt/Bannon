"""pose_bake.py — bake a posed STATIC GLB from a rigged 2K GLB using numpy
skinning (the skin_pose_test.py math, which is frame-correct), because naive
Blender pose-mode rotation dislocates these rigs (Y-down frame artifact:
wristbands float, shoulders separate, boots detach).

Usage: python3 pose_bake.py <in.glb> <out.glb> [pose_name]
Poses: stance (default) — the proven skin_pose_test pose on 2K joint names.
Output is a render-only static GLB (skin + JOINTS/WEIGHTS stripped, POSITION
and NORMAL baked). The shipped GLBs keep their rigs; baked files are NOT
for the PR — they exist only so Blender can render a true posed proof.
"""
import json
import struct
import sys

import numpy as np

POSES = {
    # (joint, axis, radians) — same shape as skin_pose_test.POSE
    "stance": [("J_Shoulder_L", "X", 0.6), ("J_Hips", "X", -0.5),
               ("J_Spine1", "Z", 0.3)],
    # LIMBS ONLY: rotating J_Spine1/J_Hips separates the face mesh from the
    # beard/hair meshes (different weight spreads) — the posed render showed
    # a floating second head. Limb joints keep the head/torso at rest.
    # GENTLE angles: big elbow bends stretch the forearm (twist bones don't
    # follow the elbow rotation) — the v6 guard pose stretched the left
    # forearm to ~2x length. Small bends stay clean.
    "guard": [("J_Shoulder_L", "X", 0.5), ("J_Shoulder_R", "X", 0.3),
              ("J_Elbow_L", "X", -0.4), ("J_Elbow_R", "X", -0.5),
              ("J_Leg_L", "X", -0.35), ("J_Leg_R", "X", 0.2),
              ("J_Knee_L", "X", 0.3)],
}


def read_glb(path):
    with open(path, "rb") as f:
        data = f.read()
    magic, ver, length = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67, f"{path}: not a GLB"
    jlen, jtype = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blob = b""
    if off < len(data):
        blen, btype = struct.unpack("<II", data[off:off + 8])
        assert btype == 0x004E4942
        blob = data[off + 8:off + 8 + blen]
    return js, blob


def acc_data(js, blob, acc_idx, dtype, comps):
    acc = js["accessors"][acc_idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    n = acc["count"] * comps
    return np.frombuffer(blob, dtype=dtype, count=n, offset=off).reshape(
        -1, comps).copy()


def acc_mat4(js, blob, acc_idx):
    acc = js["accessors"][acc_idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    raw = np.frombuffer(blob, dtype=np.float32, count=acc["count"] * 16,
                        offset=off).reshape(-1, 4, 4)
    return raw.transpose(0, 2, 1).copy()  # glTF MAT4 is column-major


def trs_matrix(node):
    if "matrix" in node:
        return np.array(node["matrix"], dtype=np.float64).reshape(4, 4).T
    t = np.array(node.get("translation", [0, 0, 0]), dtype=np.float64)
    x, y, z, w = node.get("rotation", [0, 0, 0, 1])
    R = np.array([[1 - 2 * (y * y + z * z), 2 * (x * y - z * w),
                   2 * (x * z + y * w)],
                  [2 * (x * y + z * w), 1 - 2 * (x * x + z * z),
                   2 * (y * z - x * w)],
                  [2 * (x * z - y * w), 2 * (y * z + x * w),
                   1 - 2 * (x * x + y * y)]])
    s = np.array(node.get("scale", [1, 1, 1]), dtype=np.float64)
    M = np.eye(4)
    M[:3, :3] = R * s
    M[:3, 3] = t
    return M


def axis_rot(axis, ang):
    c, s = np.cos(ang), np.sin(ang)
    R = np.eye(4)
    if axis == "X":
        R[:3, :3] = [[1, 0, 0], [0, c, -s], [0, s, c]]
    elif axis == "Y":
        R[:3, :3] = [[c, 0, s], [0, 1, 0], [-s, 0, c]]
    else:
        R[:3, :3] = [[c, -s, 0], [s, c, 0], [0, 0, 1]]
    return R


def joint_worlds(js, pose=None):
    nodes = js["nodes"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    pose = pose or {}
    W = {}
    for i in range(len(nodes)):
        chain = []
        cur = i
        while cur is not None:
            chain.append(cur)
            cur = parent.get(cur)
        M = np.eye(4)
        for c in reversed(chain):
            M = M @ trs_matrix(nodes[c])
            nm = nodes[c].get("name")
            if nm in pose:
                ax, an = pose[nm]
                M = M @ axis_rot(ax, an)
        W[i] = M
    return W


CT_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
             5123: np.uint16, 5125: np.uint32, 5126: np.float32}


def acc_typed(js, blob, acc_idx, comps):
    """Read an accessor with its REAL componentType (mcd2glb writes
    JOINTS_0 as UNSIGNED_SHORT and WEIGHTS_0 as FLOAT — NOT the uint8 the
    auto-rig outputs use; reading them as uint8 scrambles the skinning).
    Returns raw values; the caller normalizes weights."""
    acc = js["accessors"][acc_idx]
    dt = CT_DTYPES[acc["componentType"]]
    return acc_data(js, blob, acc_idx, dt, comps)


def skin_primitive(js, blob, prim, B):
    """Skinned positions for one primitive given bone matrices B."""
    pos = acc_data(js, blob, prim["attributes"]["POSITION"],
                   np.float32, 3).astype(np.float64)
    if "JOINTS_0" not in prim["attributes"]:
        return pos
    J = acc_typed(js, blob, prim["attributes"]["JOINTS_0"], 4).astype(int)
    w_acc = js["accessors"][prim["attributes"]["WEIGHTS_0"]]
    Wt = acc_typed(js, blob, prim["attributes"]["WEIGHTS_0"], 4).astype(np.float64)
    if w_acc["componentType"] == 5121:
        Wt = Wt / 255.0
    elif w_acc["componentType"] == 5123:
        Wt = Wt / 65535.0
    out = np.zeros_like(pos)
    ph = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
    for k in range(4):
        jk = J[:, k]
        wk = Wt[:, k]
        m = wk > 0
        if not m.any():
            continue
        Bk = B[jk[m]]
        t = np.einsum("nij,nj->ni", Bk, ph[m])[:, :3]
        out[m] += t * wk[m][:, None]
    return out


def recompute_normals(pos, js, blob, prim):
    """Smooth vertex normals from the deformed triangles."""
    nrm = np.zeros_like(pos)
    if "indices" in prim:
        acc = js["accessors"][prim["indices"]]
        dt = {5121: np.uint8, 5123: np.uint16, 5125: np.uint32}[acc["componentType"]]
        idx = acc_data(js, blob, prim["indices"], dt, 1).reshape(-1)
    else:
        idx = np.arange(len(pos))
    tris = idx.reshape(-1, 3)
    v0, v1, v2 = pos[tris[:, 0]], pos[tris[:, 1]], pos[tris[:, 2]]
    fn = np.cross(v1 - v0, v2 - v0)
    for k in range(3):
        np.add.at(nrm, tris[:, k], fn)
    ln = np.linalg.norm(nrm, axis=1, keepdims=True)
    ln[ln == 0] = 1.0
    return (nrm / ln).astype(np.float32)


def main():
    in_path, out_path = sys.argv[1], sys.argv[2]
    pose_name = sys.argv[3] if len(sys.argv) > 3 else "stance"
    js, blob = read_glb(in_path)
    pose_list = POSES[pose_name]
    names = {n.get("name") for n in js["nodes"]}
    pose = {bn: (ax, an) for bn, ax, an in pose_list if bn in names}
    missing = [bn for bn, _, _ in pose_list if bn not in names]
    if missing:
        print(f"pose joints missing, skipped: {missing}")
    print(f"pose {pose_name}: {pose}")

    skin0 = js["skins"][0]
    joints = skin0["joints"]
    IBM = acc_mat4(js, blob, skin0["inverseBindMatrices"])

    # S3: rest pose must be identity (proves the mesh-local formula holds)
    W_rest = joint_worlds(js)
    B_rest = np.stack([W_rest[j] @ IBM[k] for k, j in enumerate(joints)])
    max_dev = 0.0
    for m in js["meshes"]:
        for prim in m["primitives"]:
            pos = acc_data(js, blob, prim["attributes"]["POSITION"],
                           np.float32, 3).astype(np.float64)
            rest = skin_primitive(js, blob, prim, B_rest)
            max_dev = max(max_dev, float(np.linalg.norm(rest - pos, axis=1).max()))
    print(f"S3 rest-is-identity max_dev={max_dev * 1000:.3f} mm")
    assert max_dev < 0.001, "rest pose is NOT identity — frame mismatch, abort"

    # posed skinning for every primitive
    W_pose = joint_worlds(js, pose)
    B_pose = np.stack([W_pose[j] @ IBM[k] for k, j in enumerate(joints)])
    replacements = {}  # bufferView index -> new bytes
    max_move = 0.0
    moved_frac = []
    for m in js["meshes"]:
        for prim in m["primitives"]:
            pos = acc_data(js, blob, prim["attributes"]["POSITION"],
                           np.float32, 3).astype(np.float64)
            posed = skin_primitive(js, blob, prim, B_pose)
            disp = np.linalg.norm(posed - pos, axis=1)
            max_move = max(max_move, float(disp.max()))
            moved_frac.append(float((disp > 0.01).mean()))
            nrm = recompute_normals(posed, js, blob, prim)
            for attr, arr in (("POSITION", posed.astype(np.float32)), ("NORMAL", nrm)):
                ai = prim["attributes"][attr]
                acc = js["accessors"][ai]
                replacements[acc["bufferView"]] = arr.tobytes()
                acc["min"] = arr.min(axis=0).tolist()
                acc["max"] = arr.max(axis=0).tolist()
    print(f"posed: max_move={max_move:.3f} m mean_moved>1cm="
          f"{100 * np.mean(moved_frac):.1f}%")

    # strip the rig: static mesh only (joints nodes stay, inert)
    for n in js["nodes"]:
        n.pop("skin", None)
    for m in js["meshes"]:
        for prim in m["primitives"]:
            prim["attributes"].pop("JOINTS_0", None)
            prim["attributes"].pop("WEIGHTS_0", None)
    js.pop("skins", None)

    # rebuild BIN (same layout, replaced POSITION/NORMAL bufferViews)
    new_bin = bytearray()
    new_bvs = []
    for bi, bv in enumerate(js["bufferViews"]):
        off = bv.get("byteOffset", 0)
        ln = bv["byteLength"]
        chunk = replacements.get(bi, blob[off:off + ln])
        pad = (-len(new_bin)) % 4
        new_bin.extend(b"\x00" * pad)
        nb = dict(bv)  # preserve ALL keys incl. required "buffer": 0
        nb["byteOffset"] = len(new_bin)
        nb["byteLength"] = len(chunk)
        new_bvs.append(nb)
        new_bin.extend(chunk)
    js["bufferViews"] = new_bvs
    js["buffers"][0]["byteLength"] = len(new_bin)
    j_bytes = json.dumps(js, separators=(",", ":")).encode("utf-8")
    j_bytes += b" " * ((-len(j_bytes)) % 4)
    new_bin += b"\x00" * ((-len(new_bin)) % 4)
    total = 12 + 8 + len(j_bytes) + 8 + len(new_bin)
    out = struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(j_bytes), 0x4E4F534A) + j_bytes
    out += struct.pack("<II", len(new_bin), 0x004E4942) + bytes(new_bin)
    with open(out_path, "wb") as f:
        f.write(out)
    print(f"wrote {out_path} ({len(out)} bytes)")


if __name__ == "__main__":
    main()
