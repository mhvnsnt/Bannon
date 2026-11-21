#!/usr/bin/env python3
"""Merge the Gangrel hair model into the main GLB.

gangrel.glb (421 joints) + gangrel_hair.glb (237 joints) ->
gangrel_full.glb (591 joints, 19 meshes).

The hair skeleton shares the body joints by NAME (J_Hips..J_Head match
the main skeleton to 0.00 mm in world space, 0.00 deg rotation) and adds
170 Hair_b* joints the main model lacks. The merge remaps the hair's
shared joints onto the main skeleton by name and appends the Hair_b*
joints (with their local transforms + inverse bind matrices copied
verbatim — valid because their parent J_Head is identical in both).

The hair's vertices weight only to Hair_b* joints + J_Head, so the
remap is exact: no re-skinning, no positional error.

Usage: jboy_merge_hair.py   (paths relative to this script's dir)
"""
import json
import os
import struct

HERE = os.path.dirname(os.path.abspath(__file__))
JBOY = os.path.join(HERE, "jboy")
MAIN = os.path.join(JBOY, "gangrel.glb")
HAIR = os.path.join(JBOY, "gangrel_hair.glb")
OUT = os.path.join(JBOY, "gangrel_full.glb")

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
    """Raw bytes of a bufferView."""
    bv = gltf["bufferViews"][bvi]
    off = bv.get("byteOffset", 0)
    return bytes(buf[off:off + bv["byteLength"]])


def acc_bytes(gltf, buf, ai):
    """Raw bytes of an accessor (tightly packed; converter emits no stride)."""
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
    """Append bytes to the buffer; return a new bufferView index."""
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
    m, mb = read_glb(MAIN)
    h, hb = read_glb(HAIR)
    mskin = m["skins"][0]
    hskin = h["skins"][0]
    mname = {n["name"]: i for i, n in enumerate(m["nodes"])}
    hname = {n["name"]: i for i, n in enumerate(h["nodes"])}

    # --- joint remap: hair skin joint idx -> merged skin joint idx ---
    # merged joint order: main's 421 first, then the Hair_b* joints in
    # hair-node order.
    joint_map = {}   # hair joint-list position -> merged joint position
    new_joints = []  # (hair node idx, name) for appended joints
    for hj_pos, hj_node in enumerate(hskin["joints"]):
        name = h["nodes"][hj_node]["name"]
        if name in mname:
            joint_map[hj_pos] = mskin["joints"].index(mname[name])
        else:
            joint_map[hj_pos] = len(mskin["joints"]) + len(new_joints)
            new_joints.append((hj_node, name))
    print(f"hair joints: {len(hskin['joints'])} = "
          f"{len(hskin['joints']) - len(new_joints)} shared + "
          f"{len(new_joints)} new (Hair_b*)")
    print(f"merged joints: {len(mskin['joints']) + len(new_joints)}")

    # --- sanity: the hair's J_Head IBM must equal the main's ---
    m_ibm = acc_values(m, mb, mskin["inverseBindMatrices"])
    h_ibm = acc_values(h, hb, hskin["inverseBindMatrices"])
    hj_head = hskin["joints"].index(hname["J_Head"])
    mj_head = mskin["joints"].index(mname["J_Head"])
    diff = max(abs(a - b) for a, b in zip(m_ibm[mj_head], h_ibm[hj_head]))
    print(f"J_Head IBM max diff: {diff:.2e} (must be ~0)")
    assert diff < 1e-4, "J_Head IBM mismatch — merge would shift the hair"

    # --- append the new joint nodes ---
    # node index of each new joint in the merged node list
    new_node_idx = {}
    for hj_node, name in new_joints:
        new_node_idx[hj_node] = len(m["nodes"]) + len(new_node_idx)
    # parent lookup in the hair hierarchy
    hparent = {}
    for i, n in enumerate(h["nodes"]):
        for c in n.get("children", []):
            hparent[c] = i
    for hj_node, name in new_joints:
        hn = h["nodes"][hj_node]
        node = {"name": name}
        for k in ("translation", "rotation", "scale"):
            if k in hn:
                node[k] = list(hn[k])
        # children: remap (Hair_b* children -> new nodes; shared -> main)
        kids = []
        for c in hn.get("children", []):
            cname = h["nodes"][c]["name"]
            if c in new_node_idx:
                kids.append(new_node_idx[c])
            elif cname in mname:
                kids.append(mname[cname])
            else:
                raise AssertionError(f"unmapped child {cname}")
        if kids:
            node["children"] = kids
        m["nodes"].append(node)
        # link into the parent: shared parent needs its children extended
        p = hparent.get(hj_node)
        if p is not None and p not in new_node_idx:
            pname = h["nodes"][p]["name"]
            assert pname in mname, f"parent {pname} not in main"
            m["nodes"][mname[pname]].setdefault("children", []).append(
                new_node_idx[hj_node])
    print(f"appended {len(new_joints)} joint nodes "
          f"(total nodes now {len(m['nodes'])})")

    # --- merged IBM accessor (main 421 + new-joint IBMs from hair) ---
    h_ibm_by_jointpos = {pos: h_ibm[pos] for pos in range(len(h_ibm))}
    merged_ibm = [tuple(row) for row in m_ibm]
    for hj_node, name in new_joints:
        hj_pos = hskin["joints"].index(hj_node)
        merged_ibm.append(tuple(h_ibm_by_jointpos[hj_pos]))
    ibm_data = struct.pack("<" + "f" * (len(merged_ibm) * 16),
                           *[v for row in merged_ibm for v in row])
    ibm_bvi = append_data(m, mb, ibm_data)
    m["accessors"].append({"bufferView": ibm_bvi, "componentType": 5126,
                           "count": len(merged_ibm), "type": "MAT4"})
    mskin["inverseBindMatrices"] = len(m["accessors"]) - 1
    mskin["joints"] = (list(mskin["joints"]) +
                       [new_node_idx[hj] for hj, _ in new_joints])
    print(f"merged IBM accessor: {len(merged_ibm)} matrices")

    # --- hair images / textures (append after main's) ---
    tex_map = {}
    for hti, ht in enumerate(h.get("textures", [])):
        himg = h["images"][ht["source"]]
        assert "bufferView" in himg, "external hair image?"
        img_bytes = bv_bytes(h, hb, himg["bufferView"])
        bvi = append_data(m, mb, img_bytes)
        m.setdefault("images", []).append(
            {"bufferView": bvi, "mimeType": himg["mimeType"],
             "name": himg.get("name", f"hair_{hti}")})
        m.setdefault("textures", []).append(
            {"source": len(m["images"]) - 1, "sampler": 0})
        tex_map[hti] = len(m["textures"]) - 1
    print(f"appended {len(tex_map)} hair textures")

    # --- hair materials ---
    mat_map = {}
    for hmi, hm in enumerate(h.get("materials", [])):
        nm = json.loads(json.dumps(hm))  # deep copy
        pbr = nm.get("pbrMetallicRoughness", {})
        if "baseColorTexture" in pbr:
            pbr["baseColorTexture"]["index"] = \
                tex_map[pbr["baseColorTexture"]["index"]]
        m.setdefault("materials", []).append(nm)
        mat_map[hmi] = len(m["materials"]) - 1

    # --- hair meshes (remap JOINTS_0 to merged joint indices, USHORT) ---
    mesh_map = {}
    for hmesh_i, hm in enumerate(h["meshes"]):
        nm = {"name": hm.get("name", f"hair_mesh_{hmesh_i}"),
              "primitives": []}
        for hp in hm["primitives"]:
            np = {"mode": hp.get("mode", 4), "attributes": {}}
            for attr, hai in hp["attributes"].items():
                ha = h["accessors"][hai]
                if attr == "JOINTS_0":
                    vals = acc_values(h, hb, hai)
                    remapped = [[joint_map[j] for j in row] for row in vals]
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
    print(f"appended {len(mesh_map)} hair meshes "
          f"(total meshes now {len(m['meshes'])})")

    # --- hair mesh nodes -> scene ---
    for hn in h["nodes"]:
        if "mesh" not in hn:
            continue
        node = {"name": hn["name"], "mesh": mesh_map[hn["mesh"]],
                "skin": 0}
        m["nodes"].append(node)
        m["scenes"][0]["nodes"].append(len(m["nodes"]) - 1)
    print(f"total nodes now {len(m['nodes'])}")

    m["buffers"][0]["byteLength"] = len(mb)
    write_glb(OUT, m, mb)
    print(f"-> {OUT} ({os.path.getsize(OUT):,} B)")


if __name__ == "__main__":
    main()
