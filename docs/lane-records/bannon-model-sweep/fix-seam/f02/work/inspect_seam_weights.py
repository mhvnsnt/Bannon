#!/usr/bin/env python3
"""inspect_seam_weights.py — show, per qualifying seam pair, what weights
the seam verts carry on each side (mean distribution, top bones).
Informs the generalized repair target choice.

Usage: inspect_seam_weights.py <glb> <shipped-path>
Pairs come from ../../../scan-seam/ranked_seam.json (qualifies=true).
"""
import json, os, struct, sys
import numpy as np

RANKED = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/ranked_seam.json")


def load_glb(path):
    d = bytearray(open(path, "rb").read())
    jl = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(d[20:20 + jl])
    return d, js, 20 + jl + 8


def acc_data(d, off, js, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    base = off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    comp = {5120: ("b", 1), 5121: ("B", 1), 5122: ("h", 2),
            5123: ("H", 2), 5125: ("I", 4), 5126: ("f", 4)}[a["componentType"]]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}[a["type"]]
    stride = bv.get("byteStride")
    if stride and stride != comp[1] * ncomp:
        out = np.empty((a["count"], ncomp),
                       dtype=np.int32 if comp[0] != "f" else np.float32)
        for i in range(a["count"]):
            out[i] = struct.unpack_from("<" + comp[0] * ncomp,
                                        d, base + i * stride)
        return out
    return np.frombuffer(bytes(d[base:base + a["count"] * ncomp * comp[1]]),
                         dtype=np.dtype("<" + comp[0])
                         ).reshape(a["count"], ncomp).copy()


def nearest_dists(A, B):
    out = np.empty(len(A))
    for i in range(0, len(A), 512):
        chunk = A[i:i + 512]
        d2 = ((chunk[:, None, :] - B[None, :, :]) ** 2).sum(axis=2)
        out[i:i + 512] = np.sqrt(d2.min(axis=1))
    return out


def main():
    path, shipped = sys.argv[1], sys.argv[2]
    rank = json.load(open(RANKED))
    rec = next(f for f in rank["files"] if f["shipped"] == shipped)
    pairs = [(p["pair"].split(" <> ")[0], p["pair"].split(" <> ")[1])
             for p in rec["pairs"] if p.get("qualifies")]
    print(f"{shipped}: {len(pairs)} qualifying pairs")

    d, js, off = load_glb(path)
    nodes = js["nodes"]
    joints = js["skins"][0]["joints"]
    jname = {i: nodes[j].get("name") for i, j in enumerate(joints)}
    print(f"joints: {len(joints)}")
    print("J_ joints:", sorted(n for n in jname.values() if n.startswith("J_")))
    meshes = {m["name"]: m for m in js["meshes"]}
    print("meshes:", sorted(meshes.keys()))

    data = {}
    need = set()
    for a, b in pairs:
        need.add(a); need.add(b)
    for name in sorted(need):
        m = meshes[name]
        pr = m["primitives"][0]
        at = pr["attributes"]
        w0a = js["accessors"][at["WEIGHTS_0"]]
        w1a = js["accessors"][at["WEIGHTS_1"]] if "WEIGHTS_1" in at else None
        j0a = js["accessors"][at["JOINTS_0"]]
        print(f"{name}: nverts={w0a['count']} JOINTS_0 ct={j0a['componentType']} "
              f"WEIGHTS_0 ct={w0a['componentType']} norm={w0a.get('normalized')} "
              f"WEIGHTS_1 ct={w1a['componentType'] if w1a else None} norm={w1a.get('normalized') if w1a else None}")
        pos = acc_data(d, off, js, at["POSITION"]).astype(np.float64)
        J0 = acc_data(d, off, js, at["JOINTS_0"])
        W0 = acc_data(d, off, js, at["WEIGHTS_0"]).astype(np.float64)
        if w0a.get("normalized") and w0a["componentType"] == 5121:
            W0 = W0 / 255.0
        J1 = W1 = None
        if "JOINTS_1" in at:
            J1 = acc_data(d, off, js, at["JOINTS_1"])
            W1 = acc_data(d, off, js, at["WEIGHTS_1"]).astype(np.float64)
            if w1a.get("normalized") and w1a["componentType"] == 5121:
                W1 = W1 / 255.0
        data[name] = {"pos": pos, "J0": J0, "W0": W0, "J1": J1, "W1": W1}

    def mean_dist(name, idx):
        dd = data[name]
        acc = {}
        for J, W in ((dd["J0"], dd["W0"]), (dd["J1"], dd["W1"])):
            if J is None:
                continue
            for v in idx:
                for k in range(4):
                    w = float(W[v][k])
                    if w > 1e-6:
                        acc[int(J[v][k])] = acc.get(int(J[v][k]), 0.0) + w
        tot = sum(acc.values()) or 1.0
        items = sorted(((jname[j], w / tot) for j, w in acc.items()),
                       key=lambda kv: -kv[1])
        return items

    for a, b in pairs:
        print(f"\n== {a} <> {b} ==")
        for src, dst in ((a, b), (b, a)):
            dd = nearest_dists(data[src]["pos"], data[dst]["pos"])
            seam = np.where(dd < 0.005)[0]
            items = mean_dist(src, seam)
            top = ", ".join(f"{n}:{w:.2f}" for n, w in items[:6])
            print(f"  {src} seam n={len(seam)}: {top}")


if __name__ == "__main__":
    main()
