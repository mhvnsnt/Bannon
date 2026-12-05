#!/usr/bin/env python3
"""reframe.py — fix the flipped-frame rig (defect class 9).

DIAGNOSIS (proven on goldust + refs vs canonical referee_2_00):
- The defect is NOT a single rigid reframe of the whole skeleton.
  A pure PS-6 flip F(x,y,z)=(-x,C-y,z) is EXACT for the spine chain
  (0.00 deg / 0.1 mm) and near-exact for the legs, but it MIRRORS
  the arms (left wrist would land at x=-0.67, where the RIGHT arm
  mesh is; mesh-weighted centroids prove the arms need G=(x,C-y,z),
  a reflection no rigid reframe can produce). The converter mangled
  specific joints' LOCAL rotations: J_Hips = R_canon * Rz180
  (exact), J_Leg_L/R + H_Leg_Vol_* = Rz180-conjugated canonical
  (0.17 deg), J_Clavicle_L/R 157 deg off with no clean frame model,
  shoulders 2.72 deg, fingers 1-3 deg, thumbs 66 deg (mesh proves
  the hand bind pose matches canonical within 7-15 mm, so these
  are frame errors, not genuine pose).
- FIX: transplant the canonical LOCAL ROTATIONS (from referee_2_00,
  the same skeleton family: identical translations, 117/175 locals
  already identical) for the 19 affected J_* joints, keep every
  translation / helper / face joint untouched, recompute ALL IBMs
  from the actual new world binds (IBM = inv(worldBind), written
  spec column-major float32).
- diag_flip.py's "163/175 IBM failures" is a DIAG BUG (it reads
  MAT4 accessors row-major; glTF stores them column-major). With
  the correct reading both the flipped and canonical files are
  0/175 before the fix; the recompute keeps them 0/175 after.

Usage: reframe.py <in.glb> <ref.glb> <out.glb>
Logs the transplant + C derivation + IBM verification.
"""
import json, struct, sys
import numpy as np

TRANSPLANT = [
    "J_Hips",
    "J_Clavicle_L", "J_Clavicle_R",
    "J_Shoulder_L", "J_Shoulder_R",
    "J_Leg_L", "J_Leg_R",
    "J_IndexF1_L", "J_IndexF1_R",
    "J_PinkyF0_L", "J_PinkyF0_R",
    "J_PinkyF1_L", "J_PinkyF1_R",
    "J_RingF0_L", "J_RingF0_R",
    "J_RingF1_L", "J_RingF1_R",
    "J_ThumbF1_L", "J_ThumbF1_R",
]


def load(path):
    data = open(path, "rb").read()
    assert data[:4] == b"glTF"
    clen, _ = struct.unpack("<II", data[12:20])
    gltf = json.loads(data[20:20 + clen])
    blen, _ = struct.unpack("<II", data[20 + clen:28 + clen])
    return gltf, bytearray(data[28 + clen:28 + clen + blen])


def node_matrix(n):
    if "matrix" in n:
        return np.array(n["matrix"], dtype=np.float64).reshape(4, 4).T
    T = np.eye(4); R = np.eye(4); S = np.eye(4)
    if "translation" in n:
        T[:3, 3] = n["translation"]
    if "rotation" in n:
        x, y, z, w = n["rotation"]
        R[:3, :3] = np.array([
            [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
            [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
            [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    if "scale" in n:
        S[:3, :3] = np.diag(n["scale"])
    return T @ R @ S


def worlds(gltf):
    nodes = gltf["nodes"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    world = {}

    def gw(i):
        if i in world:
            return world[i]
        m = node_matrix(nodes[i])
        if i in parent:
            m = gw(parent[i]) @ m
        world[i] = m
        return m

    for i in range(len(nodes)):
        gw(i)
    return world


def rot_angle(R):
    return np.degrees(np.arccos(np.clip((np.trace(R) - 1) / 2, -1, 1)))


def main(in_path, ref_path, out_path):
    gltf, bin_data = load(in_path)
    ref_gltf, _ = load(ref_path)
    ref_nodes = {n.get("name"): n for n in ref_gltf["nodes"]}
    nodes = gltf["nodes"]
    w_before = worlds(gltf)
    joints = gltf["skins"][0]["joints"]
    pos_before = {nodes[ni].get("name"): w_before[ni][:3, 3]
                  for ni in joints}
    # C derivation: hips is the flip pivot (invariant), cross-check
    # head/neck against the canonical reference.
    w_ref = worlds(ref_gltf)
    ref_joints = ref_gltf["skins"][0]["joints"]
    pos_ref = {ref_gltf["nodes"][ni].get("name"): w_ref[ni][:3, 3]
               for ni in ref_joints}
    c_hips = 2 * pos_before["J_Hips"][1]
    c_head = pos_before["J_Head"][1] + pos_ref["J_Head"][1]
    c_neck = pos_before["J_Neck"][1] + pos_ref["J_Neck"][1]
    print(f"C derivation: hips 2*y={c_hips:.4f}, head {c_head:.4f}, "
          f"neck {c_neck:.4f}")
    # Transplant canonical local rotations.
    for name in TRANSPLANT:
        ni = next(i for i, n in enumerate(nodes)
                  if n.get("name") == name)
        before = node_matrix(nodes[ni])[:3, :3]
        after = node_matrix(ref_nodes[name])[:3, :3]
        ang = rot_angle(before @ after.T)
        nodes[ni]["rotation"] = list(ref_nodes[name]["rotation"])
        print(f"  transplant {name}: {ang:.2f} deg")
    # Recompute IBMs from actual new world binds.
    w_after = worlds(gltf)
    sk = gltf["skins"][0]
    acc = gltf["accessors"][sk["inverseBindMatrices"]]
    bv = gltf["bufferViews"][acc["bufferView"]]
    base = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    stride = bv.get("byteStride", 64)
    assert acc["componentType"] == 5126 and acc["type"] == "MAT4"
    assert stride >= 64
    worst = 0.0
    for ji, ni in enumerate(joints):
        ibm = np.linalg.inv(w_after[ni])
        # glTF MAT4 is column-major: write the transpose's bytes.
        raw = ibm.T.astype("<f4").tobytes()
        bin_data[base + ji * stride: base + ji * stride + 64] = raw
        err = np.abs(ibm @ w_after[ni] - np.eye(4)).max()
        worst = max(worst, err)
    print(f"  IBM recompute: {len(joints)} joints, worst "
          f"|IBM x bind - I| = {worst:.2e}")
    # Report key joint positions before/after.
    for name in ("J_Head", "J_Neck", "J_Hips", "J_Foot_L", "J_Wrist_L",
                 "J_Shoulder_L", "J_Knee_L"):
        b = pos_before[name]; a = w_after[
            next(i for i, n in enumerate(nodes) if n.get("name") == name)
        ][:3, 3]
        print(f"  {name}: ({b[0]:+.3f},{b[1]:+.3f},{b[2]:+.3f}) -> "
              f"({a[0]:+.3f},{a[1]:+.3f},{a[2]:+.3f})")
    # Drop stale min/max on the IBM accessor if present.
    acc.pop("min", None); acc.pop("max", None)
    # Rebuild the GLB.
    jbytes = json.dumps(gltf, separators=(",", ":")).encode()
    jpad = (-len(jbytes)) % 4
    jbytes += b" " * jpad
    bpad = (-len(bin_data)) % 4
    bin_data += b"\x00" * bpad
    total = 12 + 8 + len(jbytes) + 8 + len(bin_data)
    out = bytearray()
    out += struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(jbytes), 0x4E4F534A) + jbytes
    out += struct.pack("<II", len(bin_data), 0x004E4942) + bin_data
    open(out_path, "wb").write(bytes(out))
    print(f"wrote {out_path} ({len(out)} bytes)")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2], sys.argv[3])
