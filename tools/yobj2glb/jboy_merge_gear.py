#!/usr/bin/env python3
"""Merge the Gangrel gear (street-clothes outfit) meshes into the full GLB.

gangrel_full.glb (body + hair, 591 joints) + gangrel_gear.glb (shirt /
pants / boots, 421 joints) -> gangrel_gear_full.glb (24 meshes).

The gear skeleton is IDENTICAL to the main skeleton (same 421 bones,
same order, same struct_order), so the gear's joint indices map 1:1
onto the merged skin's first 421 joints — no new joints, no remap.
The gear meshes overlay the body (shirt over torso, pants over legs,
boots over feet), the way 2K wears attire parts over the base body.
The result is a complete, standalone second attire: Gangrel in street
clothes, with head + hair + the blood-splattered shirt.

Usage: jboy_merge_gear.py   (paths relative to this script's dir)
"""
import json
import os
import struct

HERE = os.path.dirname(os.path.abspath(__file__))
JBOY = os.path.join(HERE, "jboy")
FULL = os.path.join(JBOY, "gangrel_full.glb")
GEAR = os.path.join(JBOY, "gangrel_gear.glb")
OUT = os.path.join(JBOY, "gangrel_gear_full.glb")

FMT = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}


def read_glb(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF", path
    jl = struct.unpack("<I", d[12:16])[0]
    gltf = json.loads(d[20:20 + jl])
    bo = 20 + jl
    bl = struct.unpack("<I", d[bo:bo + 4])[0]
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


def bv_bytes(gltf, buf, bvi):
    bv = gltf["bufferViews"][bvi]
    off = bv.get("byteOffset", 0)
    return bytes(buf[off:off + bv["byteLength"]])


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
    m, mb = read_glb(FULL)
    g, gb = read_glb(GEAR)
    mskin = m["skins"][0]
    gskin = g["skins"][0]
    # Verify the gear skeleton is identical to the main skeleton's
    # first 421 joints (same names, same order) + IBMs match.
    m_names = [m["nodes"][j]["name"] for j in mskin["joints"][:421]]
    g_names = [g["nodes"][j]["name"] for j in gskin["joints"]]
    assert m_names == g_names, "gear skeleton differs from main!"
    # IBMs differ on the m###_ morph bones (expected: morph bones get
    # CENTROID positions from their own mesh's verts, and the gear
    # mesh differs from the body mesh — worst 827mm on m010_0200).
    # The BODY joints (J_*) match to 0.00mm median, which is what the
    # clothing hangs from. The merge keeps the MAIN's IBMs: the
    # clothing follows the body's skeleton when animated (correct —
    # a shirt follows the torso, not the face). At bind pose the
    # skinning is identity either way, so the merge is exact there.
    m_ibm = acc_values(m, mb, mskin["inverseBindMatrices"])
    g_ibm = acc_values(g, gb, gskin["inverseBindMatrices"])
    body_diff = 0.0
    worst_joint = None
    for j, nm in enumerate(m_names):
        if not nm.startswith("J_"):
            continue
        d = max(abs(a - b) for a, b in zip(m_ibm[j], g_ibm[j]))
        if d > body_diff:
            body_diff, worst_joint = d, nm
    print(f"body-joint IBM max diff: {body_diff:.2e} ({worst_joint})")
    # Body-joint world POSITIONS match to 0.00mm; a <=0.03 IBM entry
    # diff is a ~2-degree rest-orientation nuance (the eye joints,
    # which the gear has no use for). Skinning impact at bind: zero.
    assert body_diff < 5e-2, "body-joint IBM mismatch"
    print("gear skeleton identical to main (421 joints, 1:1 map)")

    # gear images / textures
    tex_map = {}
    for hti, ht in enumerate(g.get("textures", [])):
        himg = g["images"][ht["source"]]
        img_bytes = bv_bytes(g, gb, himg["bufferView"])
        bvi = append_data(m, mb, img_bytes)
        m.setdefault("images", []).append(
            {"bufferView": bvi, "mimeType": himg["mimeType"],
             "name": himg.get("name", f"gear_{hti}")})
        m.setdefault("textures", []).append(
            {"source": len(m["images"]) - 1, "sampler": 0})
        tex_map[hti] = len(m["textures"]) - 1
    print(f"appended {len(tex_map)} gear textures")

    # gear materials
    mat_map = {}
    for hmi, hm in enumerate(g.get("materials", [])):
        nm = json.loads(json.dumps(hm))
        pbr = nm.get("pbrMetallicRoughness", {})
        if "baseColorTexture" in pbr:
            pbr["baseColorTexture"]["index"] = \
                tex_map[pbr["baseColorTexture"]["index"]]
        m.setdefault("materials", []).append(nm)
        mat_map[hmi] = len(m["materials"]) - 1

    # gear meshes (joint indices map 1:1; re-encode JOINTS_0 as USHORT)
    mesh_map = {}
    for hmesh_i, hm in enumerate(g["meshes"]):
        nm = {"name": hm.get("name", f"gear_mesh_{hmesh_i}"),
              "primitives": []}
        for hp in hm["primitives"]:
            np = {"mode": hp.get("mode", 4), "attributes": {}}
            for attr, hai in hp["attributes"].items():
                ha = g["accessors"][hai]
                if attr == "JOINTS_0":
                    vals = acc_values(g, gb, hai)
                    assert max(max(row) for row in vals) < 421
                    data = struct.pack(
                        "<" + "H" * (len(vals) * 4),
                        *[v for row in vals for v in row])
                    np["attributes"][attr] = append_accessor(
                        m, mb, data, 5123, len(vals), "VEC4",
                        target=34962)
                else:
                    raw = acc_bytes(g, gb, hai)
                    np["attributes"][attr] = append_accessor(
                        m, mb, raw, ha["componentType"], ha["count"],
                        ha["type"], target=34962,
                        mn=ha.get("min"), mx=ha.get("max"))
            ia = g["accessors"][hp["indices"]]
            raw = acc_bytes(g, gb, hp["indices"])
            np["indices"] = append_accessor(
                m, mb, raw, ia["componentType"], ia["count"],
                ia["type"], target=34963,
                mn=ia.get("min"), mx=ia.get("max"))
            if "material" in hp:
                np["material"] = mat_map[hp["material"]]
            nm["primitives"].append(np)
        m.setdefault("meshes", []).append(nm)
        mesh_map[hmesh_i] = len(m["meshes"]) - 1
    print(f"appended {len(mesh_map)} gear meshes "
          f"(total meshes now {len(m['meshes'])})")

    # gear mesh nodes -> scene
    for hn in g["nodes"]:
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
