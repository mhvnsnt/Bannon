#!/usr/bin/env python3
"""Validate merged arena GLBs: every primitive's max index must be <
its POSITION count; skins' joints/skeleton must be valid node refs;
nodes' mesh/skin/children refs must be valid. Usage: validate_glb.py <glb>..."""
import json
import struct
import sys

import numpy as np


def acc_data(j, buf, a):
    bv = j["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    ct = a["componentType"]
    n = a["count"]
    t = a["type"]
    fmt = {5123: "<H", 5125: "<I", 5126: "<f"}[ct]
    sz = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[t]
    arr = np.frombuffer(buf, dtype=np.dtype(fmt), count=n * sz, offset=off)
    return arr.reshape(n, sz) if sz > 1 else arr


def validate(path):
    d = open(path, "rb").read()
    assert d[:4] == b"glTF", "bad magic"
    jlen = struct.unpack_from("<I", d, 12)[0]
    j = json.loads(d[20:20 + jlen])
    blen = struct.unpack_from("<I", d, 20 + jlen)[0]
    buf = d[20 + jlen + 8:20 + jlen + 8 + blen]
    problems = []
    for i, a in enumerate(j["accessors"]):
        bv = j["bufferViews"][a["bufferView"]]
        if bv.get("byteOffset", 0) + bv["byteLength"] > blen:
            problems.append(f"accessor {i} overruns BIN")
    for mi, m in enumerate(j["meshes"]):
        for prim in m["primitives"]:
            pos = acc_data(j, buf, j["accessors"][prim["attributes"]["POSITION"]])
            idx = acc_data(j, buf, j["accessors"][prim["indices"]])
            if len(idx) and int(idx.max()) >= len(pos):
                problems.append(
                    f"mesh {mi} {m['name']}: max idx {int(idx.max())} >= verts {len(pos)}")
            if "JOINTS_0" in prim["attributes"]:
                jt = acc_data(j, buf, j["accessors"][prim["attributes"]["JOINTS_0"]])
                if int(jt.max()) >= len(j["nodes"]):
                    problems.append(f"mesh {mi} {m['name']}: joint idx out of range")
    for si, s in enumerate(j.get("skins", [])):
        if max(s["joints"]) >= len(j["nodes"]):
            problems.append(f"skin {si}: joint out of range")
        if s["skeleton"] >= len(j["nodes"]):
            problems.append(f"skin {si}: skeleton out of range")
    for ni, n in enumerate(j["nodes"]):
        if "mesh" in n and n["mesh"] >= len(j["meshes"]):
            problems.append(f"node {ni}: mesh out of range")
        if "skin" in n and n["skin"] >= len(j.get("skins", [])):
            problems.append(f"node {ni}: skin out of range")
        for c in n.get("children", []):
            if c >= len(j["nodes"]):
                problems.append(f"node {ni}: child out of range")
    n_tris = 0
    n_verts = 0
    for m in j["meshes"]:
        for prim in m["primitives"]:
            n_verts += j["accessors"][prim["attributes"]["POSITION"]]["count"]
            n_tris += j["accessors"][prim["indices"]]["count"] // 3
    print(f"{path}: {len(j['meshes'])} meshes, {n_verts} verts, {n_tris} tris, "
          f"{len(j.get('skins', []))} skins, "
          f"{'OK' if not problems else 'PROBLEMS: ' + '; '.join(problems[:5])}")
    return not problems


ok = True
for p in sys.argv[1:]:
    ok = validate(p) and ok
sys.exit(0 if ok else 1)
