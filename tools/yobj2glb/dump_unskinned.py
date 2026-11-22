#!/usr/bin/env python3
"""Build a minimal GLB from a yobj (positions+normals+faces+UVs).

For parts whose weight data the converter can't parse (e.g. the 9-pack
necklace chain, 2716: Biped rig, garbage joint indices). Positions use
the converter's exact mapping (file (x, y up-neg, z) cm -> glTF
(x, -y, -z) m) so the part aligns with converter-built GLBs.

--skin-to-joint NAME: emit a SKINNED GLB whose single joint is NAME
(all verts weight 1.0 to it). For rigid accessories: the merge remaps
the single joint by name onto the main skeleton, so the accessory
follows that joint rigidly under pose. The fabricated joint node
carries identity transforms + an identity IBM — the merge uses the
MAIN skeleton's IBM for shared joints, so these placeholders never
affect the result.

Usage:
  dump_unskinned.py <yobj> <out.glb> [--skin-to-joint J_Neck]
"""
import argparse
import json
import math
import struct
import sys
sys.path.insert(0, 'tools/yobj2glb')
from yobj import YOBJ

SCALE = 0.01


def to_gltf_pos(p):
    return (p[0] * SCALE, -p[1] * SCALE, -p[2] * SCALE)


def to_gltf_dir(v):
    x, y, z = v[0], -v[1], -v[2]
    n = math.sqrt(x * x + y * y + z * z) or 1.0
    return (x / n, y / n, z / n)


def main(yobj_path, out_path, skin_joint=None):
    y = YOBJ(open(yobj_path, 'rb').read())
    gltf = {"asset": {"version": "2.0"}, "scene": 0, "scenes": [{"nodes": []}],
            "nodes": [], "meshes": [], "accessors": [], "bufferViews": [],
            "buffers": [{"byteLength": 0}]}
    buf = bytearray()

    def add_data(data, target=None):
        off = len(buf)
        buf.extend(data)
        buf.extend(b"\0" * (-len(buf) % 4))
        bv = {"buffer": 0, "byteOffset": off, "byteLength": len(data)}
        if target is not None:
            bv["target"] = target
        gltf["bufferViews"].append(bv)
        return len(gltf["bufferViews"]) - 1

    def add_acc(data, ctype, count, typ, target=None, mn=None, mx=None):
        bvi = add_data(data, target)
        a = {"bufferView": bvi, "componentType": ctype,
             "count": count, "type": typ}
        if mn is not None:
            a["min"] = mn
            a["max"] = mx
        gltf["accessors"].append(a)
        return len(gltf["accessors"]) - 1

    # fabricated single joint (skin mode)
    joint_node = None
    if skin_joint:
        joint_node = len(gltf["nodes"])
        gltf["nodes"].append({"name": skin_joint})
        ibm = struct.pack("<16f", 1, 0, 0, 0, 0, 1, 0, 0,
                          0, 0, 1, 0, 0, 0, 0, 1)
        ibm_ai = add_acc(ibm, 5126, 1, "MAT4")
        gltf["skins"] = [{"joints": [joint_node],
                          "inverseBindMatrices": ibm_ai}]

    for s in y.subobjects:
        pos = y.read_positions(s)
        verts = [to_gltf_pos(p) for p in pos]
        mn = [min(v[i] for v in verts) for i in range(3)]
        mx = [max(v[i] for v in verts) for i in range(3)]
        pdata = struct.pack("<" + "f" * len(verts) * 3,
                            *[c for v in verts for c in v])
        pai = add_acc(pdata, 5126, len(verts), "VEC3", 34962, mn, mx)
        norms = [to_gltf_dir(v) for v in y.read_normals(s)]
        ndata = struct.pack("<" + "f" * len(norms) * 3,
                            *[c for v in norms for c in v])
        nai = add_acc(ndata, 5126, len(norms), "VEC3", 34962)
        uvs = y.read_uvs(s)
        udata = struct.pack("<" + "f" * len(uvs) * 2,
                            *[c for u in uvs for c in u])
        uai = add_acc(udata, 5126, len(uvs), "VEC2", 34962)
        attrs = {"POSITION": pai, "NORMAL": nai, "TEXCOORD_0": uai}
        if skin_joint:
            jdata = struct.pack("<" + "H" * len(verts) * 4,
                                *[0] * (len(verts) * 4))
            jai = add_acc(jdata, 5123, len(verts), "VEC4", 34962)
            wdata = struct.pack("<" + "f" * len(verts) * 4,
                                *[v for _ in verts for v in (1.0, 0, 0, 0)])
            wai = add_acc(wdata, 5126, len(verts), "VEC4", 34962)
            attrs["JOINTS_0"] = jai
            attrs["WEIGHTS_0"] = wai
        faces = y.read_faces(s)
        idata = struct.pack("<" + "I" * len(faces) * 3,
                            *[i for f in faces for i in f])
        iai = add_acc(idata, 5125, len(faces) * 3, "SCALAR", 34963)
        mi = len(gltf["meshes"])
        mati = len(gltf.get("materials", []))
        gltf.setdefault("materials", []).append(
            {"name": f"sub{s['index']}_mat",
             "pbrMetallicRoughness": {"metallicFactor": 0.0,
                                     "roughnessFactor": 0.8}})
        gltf["meshes"].append({"name": f"sub{s['index']}",
                               "primitives": [{"attributes": attrs,
                                               "indices": iai, "mode": 4,
                                               "material": mati}]})
        ni = len(gltf["nodes"])
        node = {"name": f"sub{s['index']}", "mesh": mi}
        if skin_joint:
            node["skin"] = 0
        gltf["nodes"].append(node)
        gltf["scenes"][0]["nodes"].append(ni)
    if skin_joint:
        gltf["scenes"][0]["nodes"].append(joint_node)
    gltf["buffers"][0]["byteLength"] = len(buf)
    jb = json.dumps(gltf, separators=(",", ":")).encode()
    jb += b" " * (-len(jb) % 4)
    b = bytes(buf)
    b += b"\0" * (-len(b) % 4)
    total = 12 + 8 + len(jb) + 8 + len(b)
    with open(out_path, "wb") as f:
        f.write(b"glTF" + struct.pack("<II", 2, total))
        f.write(struct.pack("<II", len(jb), 0x4E4F534A) + jb)
        f.write(struct.pack("<II", len(b), 0x004E4942) + b)
    print(f"wrote {out_path}"
          + (f" (skinned to {skin_joint})" if skin_joint else ""))


if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("yobj")
    ap.add_argument("out")
    ap.add_argument("--skin-to-joint", default=None)
    args = ap.parse_args()
    main(args.yobj, args.out, args.skin_to_joint)
