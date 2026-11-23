#!/usr/bin/env python3
"""Measure verts/polys/tris from a GLB file or a GLB JSON chunk (dict).

Verts = sum of POSITION accessor counts across mesh primitives.
Tris  = sum over primitives of (index accessor count // 3) if indexed,
        else (POSITION count // 3).
Works on meshopt/Draco-compressed GLBs too: accessor counts in the JSON
chunk are the decompressed counts, so only the JSON chunk is needed.
"""
import json, struct, sys


def measure_from_json(gltf):
    accessors = gltf.get("accessors", [])
    meshes = gltf.get("meshes", [])
    verts = 0
    tris = 0
    prims = 0
    for mesh in meshes:
        for prim in mesh.get("primitives", []):
            prims += 1
            pos_idx = prim.get("attributes", {}).get("POSITION")
            if pos_idx is None:
                continue
            pcount = accessors[pos_idx]["count"]
            verts += pcount
            idx = prim.get("indices")
            if idx is not None:
                tris += accessors[idx]["count"] // 3
            else:
                tris += pcount // 3
    skins = gltf.get("skins", [])
    joints = sum(len(s.get("joints", [])) for s in skins)
    return {
        "verts": verts,
        "tris": tris,
        "polys": tris,  # glTF triangles == polys for these meshes
        "primitives": prims,
        "skins": len(skins),
        "joints": joints,
        "generator": gltf.get("asset", {}).get("generator", ""),
        "animations": len(gltf.get("animations", [])),
    }


def read_glb_json_chunk(path):
    with open(path, "rb") as f:
        header = f.read(12)
        magic, version, length = struct.unpack("<III", header)
        assert magic == 0x46546C67, "not a GLB file: %s" % path
        chunk_len, chunk_type = struct.unpack("<II", f.read(8))
        assert chunk_type == 0x4E4F534A, "first chunk not JSON: %s" % path
        return json.loads(f.read(chunk_len).decode("utf-8"))


def measure_file(path):
    return measure_from_json(read_glb_json_chunk(path))


if __name__ == "__main__":
    for path in sys.argv[1:]:
        try:
            m = measure_file(path)
            print("%s\tverts=%d\ttris=%d\tprims=%d\tskins=%d\tjoints=%d\tanims=%d\tgen=%s" % (
                path, m["verts"], m["tris"], m["primitives"], m["skins"],
                m["joints"], m["animations"], m["generator"]))
        except Exception as e:
            print("%s\tERROR %s" % (path, e))
