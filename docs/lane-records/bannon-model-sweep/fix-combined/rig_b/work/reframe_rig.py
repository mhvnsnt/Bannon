#!/usr/bin/env python3
"""reframe_rig.py — fix a flipped-frame rig (rig_b, 2026-11-24).

METHOD B (default, the fix): restore the canonical skeleton from a
reference file with the same body mesh (referee_2_00/base.glb — same
M_Body point set to 0.00mm, identical skin rows, renders normal under
the idle pose). Copy local rotation (+ translation for non-face joints)
by joint name; face joints keep their own translation (faces differ
per file — M_Head NN median 6.6mm). Then recompute EVERY joint's IBM
from its actual world bind (IBM' = inverse(W')).

WHY NOT the brief's uniform PS-6 flip F(x,y,z) = (-x, C-y, z)?
PS-6 verified F only for head/hair (centerline) bones. Measured on
referee_2_10, F is WRONG for the arms: it puts the left wrist at
x=-0.67 (1380mm from its nearest mesh vert, on the WRONG side of the
body) — arms need the mirror G (x preserved), legs need F (x flipped).
No single rotation does both, so a uniform F reframe would ship arms
pivoting around wrong-side wrists. The canonical-reference restore is
the correct full-body reframe; it reproduces referee_2_00's skeleton
exactly (which renders correctly), and the mesh is identical.

METHOD A (--method A): the brief's uniform F reframe, implemented as
the hips-only fix (F-reframing the J_Hips subtree == setting J_Hips'
local rotation to the canonical value; all other locals unchanged),
+ IBM recompute. CONTROL ONLY — renders broken arms; proves method B
is the one that works.

IBM note: diag_flip.py's "163/175 IBM failures" was a diagnostic bug
(MAT4 accessors are column-major; it read them row-major). Corrected,
both the flipped and canonical files show 0/175 failures — the IBMs
were never inconsistent. The recompute is still required because the
reframe moves the joints: IBM' = inverse(W') keeps bind = identity.

Usage:
  reframe_rig.py --method B <in.glb> <canon.glb> <out.glb>
  reframe_rig.py --method A <in.glb> <canon.glb> <out.glb>
Prints a JSON record to stdout. Exits nonzero on any failed check.
"""
import argparse, hashlib, json, struct, sys
import numpy as np

sys.path.insert(0, "/home/hatch/workspace/bannon-model-sweep/scan-gap193")
from diag_flip import acc_array, node_matrix

# Face joints: keep their OWN translation (faces differ per file).
# Rotation is still copied (face-joint rotations are identical between
# files except the eyes, where the 120-degree difference is a flip
# artifact — eyes look forward in both files).
FACE_JOINTS = {"J_Jaw", "J_Tongue1", "J_Tongue2", "J_Tongue3", "J_Tongue4",
               "J_upperTeeth", "J_lowerTeeth", "J_Eye_L", "J_Eye_R"}


def load_glb(path):
    raw = open(path, "rb").read()
    assert raw[:4] == b"glTF", f"{path}: not a GLB"
    total, = struct.unpack_from("<I", raw, 8)
    assert total == len(raw), f"{path}: length mismatch"
    clen, ctype = struct.unpack_from("<II", raw, 12)
    assert ctype == 0x4E4F534A, f"{path}: first chunk not JSON"
    js = json.loads(raw[20:20 + clen].decode("utf-8"))
    jpad = clen + (-clen % 4)
    blen, btype = struct.unpack_from("<II", raw, 20 + jpad)
    assert btype == 0x004E4942, f"{path}: second chunk not BIN"
    blob = raw[28 + jpad:28 + jpad + blen]
    return js, blob, raw, jpad


def worlds(js):
    nodes = js["nodes"]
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


def ibm_check(js, blob, world):
    """Corrected IBM x bind = I check (column-major MAT4)."""
    sk = js["skins"][0]
    ibms = acc_array(js, blob, sk["inverseBindMatrices"])
    bad = 0
    worst = 0.0
    for ji, ni in enumerate(sk["joints"]):
        err = float(np.abs(ibms[ji] @ world[ni] - np.eye(4)).max())
        worst = max(worst, err)
        if err > 1e-3:
            bad += 1
    return bad, worst


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--method", choices=["A", "B"], default="B")
    ap.add_argument("inp")
    ap.add_argument("canon")
    ap.add_argument("out")
    args = ap.parse_args()

    js, blob, raw, jpad = load_glb(args.inp)
    jc, blob_c, _, _ = load_glb(args.canon)

    sk = js["skins"][0]
    skc = jc["skins"][0]
    assert len(js.get("skins", [])) == 1, "expected exactly 1 skin"
    assert "animations" not in js, "unexpected animations array"
    name_to_node = {}
    for ni in sk["joints"]:
        nm = js["nodes"][ni].get("name")
        assert nm not in name_to_node, f"duplicate joint name {nm}"
        name_to_node[nm] = ni
    cname_to_node = {}
    for ni in skc["joints"]:
        nm = jc["nodes"][ni].get("name")
        cname_to_node[nm] = ni
    assert set(name_to_node) == set(cname_to_node), (
        f"joint name sets differ: "
        f"only-in-input={sorted(set(name_to_node) - set(cname_to_node))} "
        f"only-in-canon={sorted(set(cname_to_node) - set(name_to_node))}")
    # hierarchy must match (parents by name, ignoring the scene root)
    def parents(g):
        p = {}
        for i, n in enumerate(g["nodes"]):
            for c in n.get("children", []):
                p[g["nodes"][c].get("name")] = g["nodes"][i].get("name")
        return p
    pf, pc = parents(js), parents(jc)
    for nm in name_to_node:
        if pf.get(nm) != pc.get(nm):
            # scene-root name differs per file (referee_2_10 vs
            # referee_2_00) and 'vector' is dangling in the canon file;
            # both are harmless (no children affected).
            if nm in ("vector", "J_Root"):
                continue
            raise RuntimeError(f"parent mismatch for {nm}: "
                               f"{pf.get(nm)} vs {pc.get(nm)}")

    world_before = worlds(js)
    world_canon = worlds(jc)
    # --- derive C from the J_Head pair, verify on J_Neck ---
    y_head_flip = float(world_before[name_to_node["J_Head"]][1, 3])
    y_head_canon = float(world_canon[cname_to_node["J_Head"]][1, 3])
    y_neck_flip = float(world_before[name_to_node["J_Neck"]][1, 3])
    y_neck_canon = float(world_canon[cname_to_node["J_Neck"]][1, 3])
    C_head = y_head_flip + y_head_canon
    C_neck = y_neck_flip + y_neck_canon
    assert abs(C_head - C_neck) < 0.005, (
        f"C mismatch: head {C_head:.4f} vs neck {C_neck:.4f}")
    C = (C_head + C_neck) / 2
    hips_y = float(world_before[name_to_node["J_Hips"]][1, 3])
    assert abs(C - 2 * hips_y) < 0.005, (
        f"C {C:.4f} != 2*hips_y {2 * hips_y:.4f}")

    ibm_bad_before, ibm_worst_before = ibm_check(js, blob, world_before)

    # --- copy locals ---
    n_rot = n_trans = 0
    changed_trans_names = []
    for nm, ni in name_to_node.items():
        n = js["nodes"][ni]
        cn = jc["nodes"][cname_to_node[nm]]
        if args.method == "A" and nm != "J_Hips":
            continue
        if "rotation" in cn:
            if list(n.get("rotation", [0, 0, 0, 1])) != list(cn["rotation"]):
                n_rot += 1
            n["rotation"] = list(cn["rotation"])
        elif "rotation" in n:
            del n["rotation"]
            n_rot += 1
        if nm not in FACE_JOINTS:
            if "translation" in cn:
                if list(n.get("translation", [0, 0, 0])) != list(cn["translation"]):
                    n_trans += 1
                    changed_trans_names.append(nm)
                n["translation"] = list(cn["translation"])
            elif "translation" in n:
                del n["translation"]
                n_trans += 1
            if "scale" in cn:
                n["scale"] = list(cn["scale"])
            elif "scale" in n:
                del n["scale"]

    # --- recompute IBMs from actual world bind ---
    world_after = worlds(js)
    new_ibms = np.empty((len(sk["joints"]), 4, 4))
    for ji, ni in enumerate(sk["joints"]):
        new_ibms[ji] = np.linalg.inv(world_after[ni])
    # write column-major float32 into the IBM accessor bytes
    acc = js["accessors"][sk["inverseBindMatrices"]]
    assert acc["componentType"] == 5126 and acc["type"] == "MAT4"
    bv = js["bufferViews"][acc["bufferView"]]
    assert bv.get("byteStride", 64) in (64, None) or "byteStride" not in bv
    bin_off = 12 + 8 + jpad + 8
    base = bin_off + bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    blob_bytes = bytearray(blob)
    ibm_blob_off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    for ji in range(len(sk["joints"])):
        blob_bytes[ibm_blob_off + ji * 64: ibm_blob_off + (ji + 1) * 64] = \
            new_ibms[ji].T.astype(np.float32).tobytes()
    assert len(blob_bytes) == len(blob)

    # --- rebuild GLB (new JSON chunk; BIN same length) ---
    new_json = json.dumps(js, separators=(",", ":"),
                          ensure_ascii=True).encode("utf-8")
    pad = (-len(new_json)) % 4
    new_json_padded = new_json + b" " * pad
    out = bytearray()
    out += b"glTF" + struct.pack("<II", 2, 0)
    out += struct.pack("<I", len(new_json_padded)) + b"JSON" + new_json_padded
    out += struct.pack("<I", len(blob_bytes)) + b"BIN\x00" + bytes(blob_bytes)
    struct.pack_into("<I", out, 8, len(out))
    open(args.out, "wb").write(bytes(out))

    # --- audit the written file ---
    js2, blob2, _, _ = load_glb(args.out)
    world2 = worlds(js2)
    ibm_bad_after, ibm_worst_after = ibm_check(js2, blob2, world2)
    # every accessor except IBM byte-identical
    for ai in range(len(js["accessors"])):
        if ai == sk["inverseBindMatrices"]:
            continue
        a_old = acc_array(js, blob, ai)
        a_new = acc_array(js2, blob2, ai)
        assert a_old.shape == a_new.shape and np.array_equal(a_old, a_new), \
            f"accessor {ai} changed"
    # joint world positions after: head canonical, wrists on mesh side
    y_head_after = float(world2[name_to_node["J_Head"]][1, 3])
    assert abs(y_head_after - y_head_canon) < 0.002, (
        f"J_Head y after {y_head_after:.3f} != canon {y_head_canon:.3f}")
    wrist_l = world2[name_to_node["J_Wrist_L"]][:3, 3]
    wrist_r = world2[name_to_node["J_Wrist_R"]][:3, 3]
    wrists_ok = bool(wrist_l[0] > 0 and wrist_r[0] < 0)
    if args.method == "B":
        assert ibm_bad_after == 0, f"IBM failures remain: {ibm_bad_after}"
        assert wrists_ok, (
            f"wrists on wrong sides after reframe: L x={wrist_l[0]:.3f} "
            f"R x={wrist_r[0]:.3f}")
    rec = {
        "method": args.method,
        "C_derived": round(C, 4),
        "C_head": round(C_head, 4),
        "C_neck": round(C_neck, 4),
        "hips_y": round(hips_y, 4),
        "joints": len(sk["joints"]),
        "rotations_copied": n_rot,
        "translations_copied": n_trans,
        "changed_translation_joints": changed_trans_names,
        "wrists_ok": wrists_ok,
        "ibm_before": {"bad": ibm_bad_before,
                       "worst": round(ibm_worst_before, 6)},
        "ibm_after": {"bad": ibm_bad_after,
                      "worst": round(ibm_worst_after, 6)},
        "j_head_y_before": round(y_head_flip, 3),
        "j_head_y_after": round(y_head_after, 3),
        "j_head_y_canon": round(y_head_canon, 3),
        "wrist_L_after": [round(float(v), 3) for v in wrist_l],
        "wrist_R_after": [round(float(v), 3) for v in wrist_r],
        "out_bytes": len(out),
        "sha_in": hashlib.sha1(raw).hexdigest()[:12],
    }
    print(json.dumps(rec, indent=1))
    return 0


if __name__ == "__main__":
    sys.exit(main())
