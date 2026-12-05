#!/usr/bin/env python3
"""merge_riga.py — conform a rig_b fixed file to C-RIG-A's method exactly.

The rig_b reframe (reframe_rig.py method B) copied canonical locals for
133-134 joints; rig_a's reframe.py transplants exactly 19 J_* rotations
and leaves helpers/face joints untouched. The posed mesh is identical
either way (leaf locals cancel in skinning), but the steer prescribes
rig_a's method, so conform exactly:

  merged = rig_a reframe.py output (skeleton part)
         + rig_b fixed file's TEXCOORD_0 accessor (UV part, already
           verified against rig_a's UV criteria by uv_check.py)

Verification (fails loudly on any surprise):
- accessor diff (rig_a output vs rig_b file): ONLY the IBM accessor
  and the M_Body TEXCOORD_0 accessor may differ.
- node-local diff: rotations may differ ONLY on non-transplant joints;
  translations/scales may differ ONLY on H_* helpers.
- merged file: locals/IBMs byte-equal to rig_a output; TEXCOORD_0
  byte-equal to the rig_b file (data + min/max); every other
  accessor byte-equal to both.

Usage: merge_riga.py <riga_out.glb> <rigb_fixed.glb> <merged.glb>
Prints a JSON record. Exits nonzero on any failed check.
"""
import json, struct, sys
import numpy as np

sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/fix-combined/rig_a/work")
from diag_fixed import load, acc_array
from reframe import TRANSPLANT

RIGB_DIR = "/home/hatch/workspace/bannon-model-sweep/fix-combined/rig_b/work"


def texcoord_acc(gltf):
    for m in gltf["meshes"]:
        if m["name"] != "M_Body":
            continue
        for prim in m["primitives"]:
            return prim["attributes"]["TEXCOORD_0"]
    raise RuntimeError("M_Body TEXCOORD_0 not found")


def rebuild(gltf, bin_data):
    jbytes = json.dumps(gltf, separators=(",", ":")).encode()
    jbytes += b" " * ((-len(jbytes)) % 4)
    bin_data = bytes(bin_data) + b"\x00" * ((-len(bin_data)) % 4)
    total = 12 + 8 + len(jbytes) + 8 + len(bin_data)
    out = bytearray()
    out += struct.pack("<III", 0x46546C67, 2, total)
    out += struct.pack("<II", len(jbytes), 0x4E4F534A) + jbytes
    out += struct.pack("<II", len(bin_data), 0x004E4942) + bin_data
    return bytes(out)


def rot_angle_deg(q1, q2):
    """Angle between two quaternions (double-cover aware)."""
    d = abs(float(np.dot(np.array(q1, dtype=float),
                         np.array(q2, dtype=float))))
    return float(np.degrees(2 * np.arccos(min(1.0, d))))


def main(riga_path, rigb_path, out_path):
    ga, ba = load(riga_path)
    gb, bb = load(rigb_path)
    ba = bytearray(ba)
    bb = bytes(bb)
    rec = {"riga": riga_path, "rigb": rigb_path}

    # --- accessor diff: only IBM + TEXCOORD_0 may differ ---
    assert len(ga["accessors"]) == len(gb["accessors"]), "accessor count differs"
    ibm_a = ga["skins"][0]["inverseBindMatrices"]
    ibm_b = gb["skins"][0]["inverseBindMatrices"]
    assert ibm_a == ibm_b, "IBM accessor index differs"
    uv_a = texcoord_acc(ga)
    uv_b = texcoord_acc(gb)
    assert uv_a == uv_b, "TEXCOORD_0 accessor index differs"
    diff_acc = []
    for ai in range(len(ga["accessors"])):
        aa = acc_array(ga, bytes(ba), ai)
        ab = acc_array(gb, bb, ai)
        if aa.shape != ab.shape or not np.array_equal(aa, ab):
            diff_acc.append(ai)
    rec["accessor_diffs"] = diff_acc
    assert set(diff_acc) == {ibm_a, uv_a}, (
        f"unexpected accessor diffs: {diff_acc} (expected only "
        f"IBM {ibm_a} + TEXCOORD_0 {uv_a})")

    # --- node-local diff: rotations only on non-transplant joints,
    #     translations/scales only on H_* helpers ---
    na = {n.get("name"): n for n in ga["nodes"]}
    nb = {n.get("name"): n for n in gb["nodes"]}
    assert set(na) == set(nb), "node name sets differ"
    rot_diff = {}
    trans_diff = []
    scale_diff = []
    for nm in na:
        qa = na[nm].get("rotation", [0, 0, 0, 1])
        qb = nb[nm].get("rotation", [0, 0, 0, 1])
        ang = rot_angle_deg(qa, qb)
        if ang > 0.01:
            rot_diff[nm] = round(ang, 2)
        ta = na[nm].get("translation", [0, 0, 0])
        tb = nb[nm].get("translation", [0, 0, 0])
        if list(ta) != list(tb):
            trans_diff.append(nm)
        sa = na[nm].get("scale", [1, 1, 1])
        sb = nb[nm].get("scale", [1, 1, 1])
        if list(sa) != list(sb):
            scale_diff.append(nm)
    rec["rot_diff_joints"] = rot_diff
    rec["trans_diff_joints"] = trans_diff
    rec["scale_diff_joints"] = scale_diff
    bad_rot = [nm for nm in rot_diff if nm in TRANSPLANT]
    assert not bad_rot, f"transplant joints differ in rotation: {bad_rot}"
    bad_trans = [nm for nm in trans_diff if not nm.startswith("H_")]
    assert not bad_trans, f"non-helper translations differ: {bad_trans}"
    assert not scale_diff, f"scales differ: {scale_diff}"

    # --- merge: copy rig_b TEXCOORD_0 (data + min/max) into rig_a output ---
    uv_acc_a = ga["accessors"][uv_a]
    uv_acc_b = gb["accessors"][uv_b]
    arr_b = acc_array(gb, bb, uv_b)
    bv = ga["bufferViews"][uv_acc_a["bufferView"]]
    base = bv.get("byteOffset", 0) + uv_acc_a.get("byteOffset", 0)
    stride = bv.get("byteStride", 8)
    assert stride == 8, f"TEXCOORD_0 stride {stride} != 8"
    assert uv_acc_a["count"] == uv_acc_b["count"], "UV count differs"
    assert uv_acc_a["componentType"] == 5126
    raw = arr_b.astype("<f4").tobytes()
    assert len(raw) == uv_acc_a["count"] * 8
    ba[base:base + len(raw)] = raw
    if "min" in uv_acc_b:
        uv_acc_a["min"] = list(uv_acc_b["min"])
    if "max" in uv_acc_b:
        uv_acc_a["max"] = list(uv_acc_b["max"])

    open(out_path, "wb").write(rebuild(ga, ba))

    # --- verify the merged file ---
    gm, bm = load(out_path)
    # locals + IBMs identical to rig_a output
    for ai in range(len(ga["accessors"])):
        if ai == uv_a:
            continue
        ma = acc_array(gm, bm, ai)
        oa = acc_array(ga, bytes(ba), ai)
        assert ma.shape == oa.shape and np.array_equal(ma, oa), (
            f"merged accessor {ai} != rig_a output")
    muv = acc_array(gm, bm, uv_a)
    assert np.array_equal(muv, arr_b), "merged UV != rig_b UV"
    nm_m = {n.get("name"): n for n in gm["nodes"]}
    for nm in na:
        assert nm_m[nm].get("rotation") == na[nm].get("rotation"), (
            f"merged rotation {nm} != rig_a")
        assert nm_m[nm].get("translation") == na[nm].get("translation"), (
            f"merged translation {nm} != rig_a")
    rec["merged"] = out_path
    rec["n_rot_diff"] = len(rot_diff)
    rec["max_rot_diff_deg"] = max(rot_diff.values()) if rot_diff else 0.0
    print(json.dumps(rec, indent=1))
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1], sys.argv[2], sys.argv[3]))
