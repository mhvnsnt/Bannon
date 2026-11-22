#!/usr/bin/env python3
"""Validate converted GLBs: JOINTS_0 indices in range, zero-weight verts,
skin/bone sanity. Same checks the 2K26-models lane ran on its batch."""
import json, struct, sys, os, glob

def load_glb(path):
    with open(path, "rb") as f:
        data = f.read()
    magic, ver, length = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67, "not a GLB"
    jlen, jtype = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    bin_off = 20 + jlen
    blen, btype = struct.unpack("<II", data[bin_off:bin_off + 8])
    binary = data[bin_off + 8:bin_off + 8 + blen]
    return js, binary

def accessor_data(js, binary, idx):
    acc = js["accessors"][idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    comp = acc["componentType"]
    n = acc["count"]
    typ = acc["type"]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4,
             "MAT4": 16}[typ]
    fmt = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I",
           5126: "f"}[comp]
    size = struct.calcsize(fmt)
    stride = bv.get("byteStride", ncomp * size)
    vals = []
    for i in range(n):
        row = struct.unpack_from("<%d%s" % (ncomp, fmt), binary,
                                 off + i * stride)
        vals.append(row)
    return vals, acc

def validate(path):
    js, binary = load_glb(path)
    problems = []
    n_joints = 0
    for skin in js.get("skins", []):
        n_joints = max(n_joints, len(skin["joints"]))
    zero_weight = 0
    total_verts = 0
    for mesh in js.get("meshes", []):
        for prim in mesh["primitives"]:
            attrs = prim["attributes"]
            if "JOINTS_0" not in attrs or "WEIGHTS_0" not in attrs:
                continue
            joints, _ = accessor_data(js, binary, attrs["JOINTS_0"])
            weights, _ = accessor_data(js, binary, attrs["WEIGHTS_0"])
            total_verts += len(joints)
            for j, w in zip(joints, weights):
                if max(j) >= n_joints:
                    problems.append(f"joint index {max(j)} >= {n_joints}")
                    break
                if sum(w) == 0:
                    zero_weight += 1
    return {"joints": n_joints, "verts": total_verts,
            "zero_weight": zero_weight, "problems": problems[:3],
            "meshes": len(js.get("meshes", [])),
            "nodes": len(js.get("nodes", []))}

if __name__ == "__main__":
    files = sorted(glob.glob(os.path.expanduser(
        "~/workspace/joemashups-wireup/converted/*.glb")))
    bad = 0
    for f in files:
        try:
            r = validate(f)
            flag = ""
            if r["problems"] or r["zero_weight"]:
                flag = "  <-- CHECK"
                bad += 1
            print(f"{os.path.basename(f):38s} joints={r['joints']:3d} "
                  f"meshes={r['meshes']:2d} verts={r['verts']:6d} "
                  f"zero_w={r['zero_weight']}{flag}")
            for p in r["problems"]:
                print("   problem:", p)
        except Exception as e:
            print(f"{os.path.basename(f)}: VALIDATE FAILED: {e}")
            bad += 1
    print(f"\n{len(files)} GLBs checked, {bad} with problems")
