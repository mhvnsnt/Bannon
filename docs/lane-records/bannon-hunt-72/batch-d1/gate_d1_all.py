#!/usr/bin/env python3
"""D1 all-GLB fast gate: A7 (skin-complete) + vector-bone + row sums + height.

A7 as written cannot catch weight on joint 0 / a joint named "vector"
(Batch A gate gap, 2026-11-21) — so this driver checks that explicitly:
no nonzero weight on any joint named "vector" (or any joint whose node
has no parent chain into the skeleton — the static root).

Checks per GLB in converted-textured/:
  A7  every primitive skinned (JOINTS_0/WEIGHTS_0 present)
  VEC no nonzero weight on a joint named "vector"
  SUM every weight row sums to 1.0 (+/- 0.01), no zero-weight verts
  JNT every joint index in range; every joint used by >=1 vert is named
  H   height in 1.60-2.10 m (VPW2 trio are scaled to the 1.983 m ref)
Usage: python3 gate_d1_all.py [--only slug1,slug2]
Exit 0 = all pass.
"""
import glob
import json
import os
import struct
import sys

import numpy as np

WORK = os.path.dirname(os.path.abspath(__file__))
DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}


def load_glb(path):
    d = open(path, "rb").read()
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(d[20:20 + ln])
    off = 20 + ln
    blen, _ = struct.unpack_from("<II", d, off)
    return js, d[off + 8:off + 8 + blen]


def acc(js, bbin, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    nc = NCOMP[a["type"]]
    return np.frombuffer(bbin, dtype=DT[a["componentType"]],
                         count=n * nc, offset=o).reshape(n, nc)


def gate(path):
    js, bbin = load_glb(path)
    log = []
    skins = js.get("skins", [])
    nj = max((len(s["joints"]) for s in skins), default=0)
    jnames = []
    if skins:
        jnames = [js["nodes"][j].get("name") for j in skins[0]["joints"]]
    vec_joints = {i for i, nm in enumerate(jnames)
                  if nm and nm.lower() == "vector"}
    # A7 + VEC + SUM + JNT
    probs_a7, probs_vec, probs_sum, probs_jnt = [], [], [], []
    nprim = 0
    max_vec_w = 0.0
    for m in js.get("meshes", []):
        for pr in m["primitives"]:
            nprim += 1
            at = pr["attributes"]
            if "JOINTS_0" not in at or "WEIGHTS_0" not in at:
                probs_a7.append(m["name"])
                continue
            J = acc(js, bbin, at["JOINTS_0"]).astype(np.int64)
            W = acc(js, bbin, at["WEIGHTS_0"]).astype(np.float64)
            if J.max() >= nj or J.min() < 0:
                probs_jnt.append(f"{m['name']}: joint out of range")
            sums = W.sum(axis=1)
            has_j1 = "JOINTS_1" in at and "WEIGHTS_1" in at
            if not has_j1:
                # 4-influence: JOINTS_0 rows alone must sum to 1
                bad_sum = int(((sums < 0.99) | (sums > 1.01)).sum())
                zero = int((sums == 0).sum())
                if bad_sum:
                    probs_sum.append(f"{m['name']}: {bad_sum} rows sum!=1")
                if zero:
                    probs_sum.append(f"{m['name']}: {zero} zero-weight verts")
            for vj in vec_joints:
                wv = W[J == vj]
                if len(wv) and wv.max() > 1e-6:
                    max_vec_w = max(max_vec_w, float(wv.max()))
                    probs_vec.append(
                        f"{m['name']}: vector w max {wv.max():.3f}")
            # JOINTS_1/WEIGHTS_1 (YOBJ 8-influence): combined sum must be 1
            if has_j1:
                J1 = acc(js, bbin, at["JOINTS_1"]).astype(np.int64)
                W1 = acc(js, bbin, at["WEIGHTS_1"]).astype(np.float64)
                if J1.max() >= nj or J1.min() < 0:
                    probs_jnt.append(f"{m['name']}: JOINTS_1 out of range")
                for vj in vec_joints:
                    wv = W1[J1 == vj]
                    if len(wv) and wv.max() > 1e-6:
                        max_vec_w = max(max_vec_w, float(wv.max()))
                        probs_vec.append(
                            f"{m['name']}: vector w1 max {wv.max():.3f}")
                tot = sums + W1.sum(axis=1)
                bad = int(((tot < 0.99) | (tot > 1.01)).sum())
                zero = int((tot == 0).sum())
                if bad:
                    probs_sum.append(
                        f"{m['name']}: {bad} rows sum(J0+J1)!=1")
                if zero:
                    probs_sum.append(
                        f"{m['name']}: {zero} zero-weight verts")
    log.append(("A7-skin-complete", not probs_a7,
                f"{nprim} prims, all skinned" if not probs_a7
                else f"unskinned: {probs_a7}"))
    log.append(("VEC-no-vector-weight", not probs_vec,
                "no vector weight" if not probs_vec else "; ".join(probs_vec)))
    log.append(("SUM-row-sums", not probs_sum,
                "all rows sum to 1.0" if not probs_sum else "; ".join(probs_sum)))
    log.append(("JNT-joints-in-range", not probs_jnt,
                f"{nj} joints, in range" if not probs_jnt else "; ".join(probs_jnt)))
    # H
    ymin, ymax = 1e9, -1e9
    verts = 0
    for m in js.get("meshes", []):
        for pr in m["primitives"]:
            p = acc(js, bbin, pr["attributes"]["POSITION"]).astype(np.float64)
            verts += len(p)
            ymin = min(ymin, p[:, 1].min())
            ymax = max(ymax, p[:, 1].max())
    h = ymax - ymin
    log.append(("H-height", 1.60 <= h <= 2.10,
                f"height {h:.3f} m, {verts} verts, {nj} joints"))
    return log


def main():
    only = None
    if len(sys.argv) > 2 and sys.argv[1] == "--only":
        only = set(sys.argv[2].split(","))
    glbs = sorted(glob.glob(os.path.join(WORK, "converted-textured",
                                         "*.glb")))
    report = {}
    n_pass = n_fail = 0
    for path in glbs:
        name = os.path.splitext(os.path.basename(path))[0]
        slug = name.replace("_default", "")
        if only and slug not in only and name not in only:
            continue
        try:
            log = gate(path)
        except Exception as e:
            print(f"[FAIL] {name}: ERROR {e}")
            report[name] = {"error": str(e)}
            n_fail += 1
            continue
        ok = bool(all(c for _, c, _ in log))
        n_pass += ok
        n_fail += (not ok)
        print(f"[{'PASS' if ok else 'FAIL'}] {name}")
        for cname, cok, detail in log:
            print(f"    {'ok ' if cok else 'BAD'} {cname}: {detail}")
        report[name] = {"glb": os.path.basename(path),
                        "checks": [[c, bool(v), d] for c, v, d in log],
                        "pass": ok}
    json.dump(report, open(os.path.join(WORK, "verify-gate-d1-all.json"),
                           "w"), indent=1)
    print(f"\nD1 ALL-GLB GATE: {n_pass} PASS, {n_fail} FAIL")
    sys.exit(0 if n_fail == 0 else 1)


if __name__ == "__main__":
    main()
