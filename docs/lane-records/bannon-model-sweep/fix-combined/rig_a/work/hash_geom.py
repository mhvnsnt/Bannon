#!/usr/bin/env python3
"""hash_geom.py — hash mesh/skin/skeleton payload per GLB for dedupe.
Usage: hash_geom.py <glb> [glb ...]
Prints per file: sha of (POSITION+JOINTS+WEIGHTS bytes), sha of node
TRS/matrix JSON for joints, node count, skin count, meshopt flag.
"""
import hashlib, json, struct, sys


def load(path):
    data = open(path, "rb").read()
    clen, _ = struct.unpack("<II", data[12:20])
    gltf = json.loads(data[20:20 + clen])
    blen, _ = struct.unpack("<II", data[20 + clen:28 + clen])
    bin_data = data[28 + clen:28 + clen + blen]
    return gltf, bin_data


def acc_bytes(gltf, bin_data, idx):
    a = gltf["accessors"][idx]
    bv = gltf["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[a["type"]]
    nbytes = {5120: 1, 5121: 1, 5122: 2, 5123: 2, 5125: 4, 5126: 4}[a["componentType"]]
    return bin_data[off:off + a["count"] * ncomp * nbytes]


def main():
    for path in sys.argv[1:]:
        gltf, bin_data = load(path)
        h_mesh = hashlib.sha256()
        h_skel = hashlib.sha256()
        for m in gltf.get("meshes", []):
            for prim in m["primitives"]:
                for k in ("POSITION", "NORMAL", "TEXCOORD_0",
                          "JOINTS_0", "JOINTS_1", "WEIGHTS_0", "WEIGHTS_1"):
                    if k in prim.get("attributes", {}):
                        h_mesh.update(acc_bytes(gltf, bin_data,
                                                prim["attributes"][k]))
                if "indices" in prim:
                    h_mesh.update(acc_bytes(gltf, bin_data, prim["indices"]))
        for sk in gltf.get("skins", []):
            for ji in sk["joints"]:
                n = gltf["nodes"][ji]
                h_skel.update(json.dumps(n, sort_keys=True).encode())
            h_skel.update(acc_bytes(gltf, bin_data,
                                    sk["inverseBindMatrices"]))
        meshopt = "EXT_meshopt_compression" in (gltf.get("extensionsUsed") or [])
        print(f"{path}\n  mesh+skin sha: {h_mesh.hexdigest()[:16]}"
              f"  skel+ibm sha: {h_skel.hexdigest()[:16]}"
              f"  nodes={len(gltf['nodes'])} skins={len(gltf.get('skins', []))}"
              f"  meshopt={meshopt}")


if __name__ == "__main__":
    main()
