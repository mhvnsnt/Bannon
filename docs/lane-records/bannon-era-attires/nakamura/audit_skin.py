#!/usr/bin/env python3
"""Audit YOBJ GLB skin weights for stray non-J_ influences.

For each mesh, sums WEIGHTS_0 (+WEIGHTS_1) by joint-name class:
J_ (anatomical), m_ (morph helpers), H_ (helpers), Hair_ (hair chain),
other. Lists the top stray joints per mesh with total weight + vert count.
"""
import json
import os
import struct
import sys

import numpy as np

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)),
                                "tools-yobj2glb"))
from jboy_texture import read_glb  # noqa: E402

NP = {5120: np.int8, 5121: np.uint8, 5122: np.int16, 5123: np.uint16,
      5125: np.uint32, 5126: np.float32}
NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}


def acc(gltf, buf, ai):
    a = gltf["accessors"][ai]
    bv = gltf["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    return np.frombuffer(buf, dtype=NP[a["componentType"]],
                         count=a["count"] * NC[a["type"]],
                         offset=off).reshape(a["count"], NC[a["type"]])


def klass(nm):
    if nm.startswith("J_"):
        return "J_"
    if nm.startswith("m"):
        return "m_"
    if nm.startswith("H_"):
        return "H_"
    if nm.startswith("Hair"):
        return "Hair_"
    return "other"


def audit(path):
    print(f"=== {path} ===")
    gltf, buf = read_glb(path)
    skin = gltf["skins"][0]
    jnames = [gltf["nodes"][j]["name"] for j in skin["joints"]]
    for mi, mesh in enumerate(gltf["meshes"]):
        prim = mesh["primitives"][0]
        attrs = prim["attributes"]
        if "JOINTS_0" not in attrs:
            print(f"  mesh[{mi}] {mesh['name']}: UNSKINNED")
            continue
        totals = {}
        stray = {}
        for s in ("", "_1"):
            jkey, wkey = "JOINTS_0" + s, "WEIGHTS_0" + s
            if jkey not in attrs:
                continue
            J = acc(gltf, buf, attrs[jkey]).astype(np.int64)
            W = acc(gltf, buf, attrs[wkey]).astype(np.float64)
            for v in range(len(J)):
                for k in range(4):
                    w = W[v, k]
                    if w <= 0:
                        continue
                    nm = jnames[J[v, k]]
                    c = klass(nm)
                    totals[c] = totals.get(c, 0.0) + w
                    if c != "J_":
                        tw, nv = stray.get(nm, (0.0, 0))
                        stray[nm] = (tw + w, nv + 1)
        tot = sum(totals.values())
        parts = " ".join(f"{k}:{v/tot:.1%}" for k, v in
                         sorted(totals.items(), key=lambda t: -t[1]))
        npos = len(acc(gltf, buf, attrs["POSITION"]))
        print(f"  mesh[{mi}] {mesh['name']} ({npos}v): {parts}")
        top = sorted(stray.items(), key=lambda t: -t[1][0])[:6]
        for nm, (tw, nv) in top:
            if tw > 0.5:
                print(f"      stray {nm}: weight {tw:.1f} on {nv}v")


if __name__ == "__main__":
    for p in sys.argv[1:]:
        audit(p)
