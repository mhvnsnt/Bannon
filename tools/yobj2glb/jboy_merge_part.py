#!/usr/bin/env python3
"""Merge one JBOY part GLB (hair / gear / accessory) into a main GLB.

Generalizes the Gangrel jboy_merge_hair.py (PR #216) + jboy_merge_gear.py:
  - joints remap BY NAME (order-independent), so parts whose skeleton
    is a subset, a superset, or a reordered copy of main's all merge.
  - part-only joints are appended ONLY if the part's vertices actually
    weight to them (or to their descendants) — a boots part whose
    skeleton lists Rig_Group/Skel/shoulder/breast/hair joints it never
    weights to does not pollute the merged skeleton with them.
    Ancestors of used new joints are appended too (parent chains stay
    intact), with local transforms + IBMs copied verbatim.
  - sequential: run once per part (main+hair, then +eyelash, ...).

Morph targets on the part's primitives are DROPPED (the Gangrel
scripts never carried them either; the body's own morphs live in the
main GLB). Noted per merge when targets were present.

Usage:
  jboy_merge_part.py <main.glb> <part.glb> <out.glb> [--label NAME]
"""
import argparse
import json
import os
import struct
import sys

FMT = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}


def read_glb(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF", path
    jl = struct.unpack("<I", d[12:16])[0]
    gltf = json.loads(d[20:20 + jl])
    bo = 20 + jl
    bl = struct.unpack("<I", d[bo:bo + 4])[0]  # BIN chunk length (NOT +4!)
    return gltf, bytearray(d[bo + 8:bo + 8 + bl])


def write_glb(path, gltf, buf):
    jb = json.dumps(gltf, separators=(",", ":")).encode()
    jb += b" " * (-len(jb) % 4)
    buf = bytes(buf)
    buf += b"\0" * (-len(buf) % 4)
    total = 12 + 8 + len(jb) + 8 + len(buf)
    with open(path, "wb") as f:
        f.write(b"glTF" + struct.pack("<II", 2, total))
        f.write(struct.pack("<II", len(jb), 0x4E4F534A) + jb)
        f.write(struct.pack("<II", len(buf), 0x004E4942) + buf)


def bv_bytes(gltf, buf, bvi):
    bv = gltf["bufferViews"][bvi]
    off = bv.get("byteOffset", 0)
    return bytes(buf[off:off + bv["byteLength"]])


def acc_bytes(gltf, buf, ai):
    a = gltf["accessors"][ai]
    bv = gltf["bufferViews"][a["bufferView"]]
    assert "byteStride" not in bv, "strided accessor not supported"
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"] * NC[a["type"]] * struct.calcsize(FMT[a["componentType"]])
    return bytes(buf[off:off + n])


def acc_values(gltf, buf, ai):
    a = gltf["accessors"][ai]
    raw = acc_bytes(gltf, buf, ai)
    fmt = FMT[a["componentType"]]
    nc = NC[a["type"]]
    vals = struct.unpack("<" + fmt * (len(raw) // struct.calcsize(fmt)), raw)
    return [vals[i * nc:(i + 1) * nc] for i in range(a["count"])]


def append_data(gltf, buf, data):
    off = len(buf)
    buf.extend(data)
    buf.extend(b"\0" * (-len(buf) % 4))
    gltf["bufferViews"].append(
        {"buffer": 0, "byteOffset": off, "byteLength": len(data)})
    return len(gltf["bufferViews"]) - 1


def append_accessor(gltf, buf, data, component_type, count, acc_type,
                    target=None, mn=None, mx=None):
    bvi = append_data(gltf, buf, data)
    a = {"bufferView": bvi, "componentType": component_type,
         "count": count, "type": acc_type}
    if target is not None:
        a["target"] = target
    if mn is not None:
        a["min"] = mn
        a["max"] = mx
    gltf["accessors"].append(a)
    return len(gltf["accessors"]) - 1


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("main")
    ap.add_argument("part")
    ap.add_argument("out")
    ap.add_argument("--label", default=None)
    args = ap.parse_args()
    label = args.label or os.path.basename(args.part)

    m, mb = read_glb(args.main)
    h, hb = read_glb(args.part)
    mskin = m["skins"][0]
    hskin = h["skins"][0]
    mname = {n["name"]: i for i, n in enumerate(m["nodes"])}
    hname = {n["name"]: i for i, n in enumerate(h["nodes"])}

    # --- which part joints do its vertices actually weight to? ---
    # ALL influence sets (JOINTS_0 AND JOINTS_1): 2K uses 8-influence
    # skinning, and a joint used ONLY in JOINTS_1 (influences 5-8) is
    # still used. Wave 3h: the old code read JOINTS_0 only, so 5607's
    # JOINTS_1-only joints were never appended AND JOINTS_1 was copied
    # un-remapped — the merged Prince Albert GLBs carried local indices
    # up to 535 in a 425-joint skeleton and Blender crashed on import
    # (IndexError: index 465 out of bounds). Bernard's 001B (421
    # joints) stayed in range by luck but was mis-skinned on
    # influences 5-8.
    used_pos = set()  # part joint-list positions with weight > 0
    n_targets = 0
    for hm in h["meshes"]:
        for hp in hm["primitives"]:
            n_targets += len(hp.get("targets", []))
            for attr in sorted(hp["attributes"]):
                if not attr.startswith("JOINTS_"):
                    continue
                wattr = "WEIGHTS_" + attr.split("_", 1)[1]
                if wattr not in hp["attributes"]:
                    continue
                joints = acc_values(h, hb, hp["attributes"][attr])
                weights = acc_values(h, hb, hp["attributes"][wattr])
                for jrow, wrow in zip(joints, weights):
                    for j, w in zip(jrow, wrow):
                        if w > 0:
                            used_pos.add(j)
    print(f"{label}: part joints used by verts: {len(used_pos)} / "
          f"{len(hskin['joints'])}")

    # parent map in the part hierarchy (node idx -> parent node idx)
    hparent = {}
    for i, n in enumerate(h["nodes"]):
        for c in n.get("children", []):
            hparent[c] = i

    # new joints to append: part-only joints that are used, plus their
    # part-only ancestors (parent chains stay intact).
    new_nodes = set()  # part node idx
    for hj_pos in used_pos:
        hj_node = hskin["joints"][hj_pos]
        name = h["nodes"][hj_node]["name"]
        if name in mname:
            continue
        # walk up: include this joint + part-only ancestors
        cur = hj_node
        while cur is not None:
            cname = h["nodes"][cur]["name"]
            if cname in mname:
                break
            new_nodes.add(cur)
            cur = hparent.get(cur)
    # order: part-node order (parents before children in practice;
    # children links use the precomputed index map, so order is safe)
    new_joints = [(hj, h["nodes"][hj]["name"]) for hj in sorted(new_nodes)]
    print(f"{label}: appending {len(new_joints)} new joints "
          f"({len(hskin['joints']) - len([1 for j in hskin['joints'] if h['nodes'][j]['name'] in mname])} "
          f"part-only in skin, rest unused)")

    # --- joint remap: part joint-list position -> merged position ---
    joint_map = {}
    for hj_pos, hj_node in enumerate(hskin["joints"]):
        name = h["nodes"][hj_node]["name"]
        if name in mname:
            joint_map[hj_pos] = mskin["joints"].index(mname[name])
    for k, (hj_node, name) in enumerate(new_joints):
        hj_pos = hskin["joints"].index(hj_node)
        joint_map[hj_pos] = len(mskin["joints"]) + k
    # every USED joint must be mapped (unused unmapped joints are fine —
    # no vertex references them)
    unmapped_used = [p for p in used_pos if p not in joint_map]
    assert not unmapped_used, f"used joints unmapped: {unmapped_used}"
    print(f"{label}: merged joints: "
          f"{len(mskin['joints']) + len(new_joints)}")

    # --- sanity: J_Head IBM must match (if both have J_Head) ---
    if "J_Head" in mname and "J_Head" in hname:
        m_ibm = acc_values(m, mb, mskin["inverseBindMatrices"])
        h_ibm = acc_values(h, hb, hskin["inverseBindMatrices"])
        hj_head = hskin["joints"].index(hname["J_Head"])
        mj_head = mskin["joints"].index(mname["J_Head"])
        diff = max(abs(a - b)
                   for a, b in zip(m_ibm[mj_head], h_ibm[hj_head]))
        print(f"{label}: J_Head IBM max diff: {diff:.2e} (must be ~0)")
        assert diff < 1e-4, "J_Head IBM mismatch — merge would shift part"
    else:
        m_ibm = acc_values(m, mb, mskin["inverseBindMatrices"])
        h_ibm = acc_values(h, hb, hskin["inverseBindMatrices"])
        print(f"{label}: no J_Head in one side, IBM check skipped")

    # --- append the new joint nodes ---
    new_node_idx = {}
    for hj_node, name in new_joints:
        new_node_idx[hj_node] = len(m["nodes"]) + len(new_node_idx)
    for hj_node, name in new_joints:
        hn = h["nodes"][hj_node]
        node = {"name": name}
        for k in ("translation", "rotation", "scale"):
            if k in hn:
                node[k] = list(hn[k])
        kids = []
        for c in hn.get("children", []):
            cname = h["nodes"][c]["name"]
            if c in new_node_idx:
                kids.append(new_node_idx[c])
            elif cname in mname:
                kids.append(mname[cname])
            # else: child is a part-only joint NOT appended (unused) —
            # skip it (nothing weights to it or its subtree, or the
            # ancestor closure would have included it)
        if kids:
            node["children"] = kids
        m["nodes"].append(node)
        p = hparent.get(hj_node)
        if p is not None and p not in new_node_idx:
            pname = h["nodes"][p]["name"]
            assert pname in mname, f"parent {pname} not in main"
            m["nodes"][mname[pname]].setdefault("children", []).append(
                new_node_idx[hj_node])
    print(f"{label}: appended {len(new_joints)} joint nodes")

    # --- merged IBM accessor ---
    merged_ibm = [tuple(row) for row in m_ibm]
    for hj_node, name in new_joints:
        hj_pos = hskin["joints"].index(hj_node)
        merged_ibm.append(tuple(h_ibm[hj_pos]))
    ibm_data = struct.pack("<" + "f" * (len(merged_ibm) * 16),
                           *[v for row in merged_ibm for v in row])
    ibm_bvi = append_data(m, mb, ibm_data)
    m["accessors"].append({"bufferView": ibm_bvi, "componentType": 5126,
                           "count": len(merged_ibm), "type": "MAT4"})
    mskin["inverseBindMatrices"] = len(m["accessors"]) - 1
    mskin["joints"] = (list(mskin["joints"]) +
                       [new_node_idx[hj] for hj, _ in new_joints])

    # --- part images / textures ---
    tex_map = {}
    for hti, ht in enumerate(h.get("textures", [])):
        himg = h["images"][ht["source"]]
        assert "bufferView" in himg, "external part image?"
        img_bytes = bv_bytes(h, hb, himg["bufferView"])
        bvi = append_data(m, mb, img_bytes)
        m.setdefault("images", []).append(
            {"bufferView": bvi, "mimeType": himg["mimeType"],
             "name": himg.get("name", f"{label}_{hti}")})
        m.setdefault("textures", []).append(
            {"source": len(m["images"]) - 1, "sampler": 0})
        tex_map[hti] = len(m["textures"]) - 1
    print(f"{label}: appended {len(tex_map)} textures")

    # --- part materials ---
    mat_map = {}
    for hmi, hm in enumerate(h.get("materials", [])):
        nm = json.loads(json.dumps(hm))  # deep copy
        pbr = nm.get("pbrMetallicRoughness", {})
        if "baseColorTexture" in pbr:
            pbr["baseColorTexture"]["index"] = \
                tex_map[pbr["baseColorTexture"]["index"]]
        m.setdefault("materials", []).append(nm)
        mat_map[hmi] = len(m["materials"]) - 1

    # --- part meshes (remap ALL JOINTS_* sets, USHORT; targets dropped) ---
    if n_targets:
        print(f"{label}: NOTE dropping {n_targets} morph targets "
              f"(part emotes; body morphs live in main)")
    mesh_map = {}
    for hmesh_i, hm in enumerate(h["meshes"]):
        nm = {"name": hm.get("name", f"{label}_mesh_{hmesh_i}"),
              "primitives": []}
        for hp in hm["primitives"]:
            np = {"mode": hp.get("mode", 4), "attributes": {}}
            for attr, hai in hp["attributes"].items():
                ha = h["accessors"][hai]
                if attr.startswith("JOINTS_"):
                    vals = acc_values(h, hb, hai)
                    # Every weight>0 index is in joint_map (asserted
                    # above); weight-0 padding may reference unmapped
                    # part-only joints — map those to joint 0 (root),
                    # harmless at weight 0 and always in range
                    # (Blender indexes joint_mats with every entry,
                    # including weight-0 ones, so an out-of-range
                    # padding index crashes the import).
                    remapped = [[joint_map.get(j, 0) for j in row]
                                for row in vals]
                    data = struct.pack(
                        "<" + "H" * (len(remapped) * 4),
                        *[v for row in remapped for v in row])
                    np["attributes"][attr] = append_accessor(
                        m, mb, data, 5123, len(remapped), "VEC4",
                        target=34962)
                else:
                    raw = acc_bytes(h, hb, hai)
                    np["attributes"][attr] = append_accessor(
                        m, mb, raw, ha["componentType"], ha["count"],
                        ha["type"], target=34962,
                        mn=ha.get("min"), mx=ha.get("max"))
            ia = h["accessors"][hp["indices"]]
            raw = acc_bytes(h, hb, hp["indices"])
            np["indices"] = append_accessor(
                m, mb, raw, ia["componentType"], ia["count"],
                ia["type"], target=34963,
                mn=ia.get("min"), mx=ia.get("max"))
            if "material" in hp:
                np["material"] = mat_map[hp["material"]]
            nm["primitives"].append(np)
        m.setdefault("meshes", []).append(nm)
        mesh_map[hmesh_i] = len(m["meshes"]) - 1
    print(f"{label}: appended {len(mesh_map)} meshes "
          f"(total meshes now {len(m['meshes'])})")

    # --- part mesh nodes -> scene ---
    for hn in h["nodes"]:
        if "mesh" not in hn:
            continue
        node = {"name": hn["name"], "mesh": mesh_map[hn["mesh"]],
                "skin": 0}
        m["nodes"].append(node)
        m["scenes"][0]["nodes"].append(len(m["nodes"]) - 1)

    m["buffers"][0]["byteLength"] = len(mb)
    write_glb(args.out, m, mb)
    print(f"{label}: -> {args.out} ({os.path.getsize(args.out):,} B)")


if __name__ == "__main__":
    main()
