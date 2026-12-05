#!/usr/bin/env python3
"""verify_c3_normalized.py — C3 weight-sum check that HONORS glTF
`normalized` integer accessors (the gate_crush.py acc() does not: it sums
raw uint8 0-255 values, false-flagging uint8-normalized files like the
7 sting rigged GLBs with max sum 255.0).

Runs over: the 24 crush fix-list files (local copies), the #484 FAIL
files, and the 7 sting decomp files. Prints PASS/FAIL per file under
the corrected check.
"""
import csv, json, os, struct, sys
import numpy as np

WS = os.path.expanduser("~/workspace")
AUD = os.path.join(WS, "bannon-crush-pokethrough-program", "audit")
DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8,
      5120: np.int8, 5122: np.int16}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}
MAXV = {5121: 255.0, 5123: 65535.0, 5125: 4294967295.0}


def load(path):
    data = open(path, "rb").read()
    jlen = struct.unpack("<I", data[12:16])[0]
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    bin_data = b""
    if off < len(data):
        blen = struct.unpack("<I", data[off:off + 4])[0]
        bin_data = data[off + 8:off + 8 + blen]
    return js, bin_data


def acc(js, bin_data, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    dt = DT[a["componentType"]]
    n = NCOMP[a["type"]]
    stride = bv.get("byteStride")
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    cnt = a["count"]
    if stride is None or stride == np.dtype(dt).itemsize * n:
        arr = np.frombuffer(bin_data, dtype=dt, count=cnt * n,
                            offset=off).reshape(cnt, n).copy()
    else:
        raw = np.frombuffer(bin_data, dtype=np.uint8, offset=off,
                            count=stride * cnt).reshape(cnt, stride)
        arr = raw[:, :np.dtype(dt).itemsize * n].copy().view(dt).reshape(cnt, n)
    if a.get("normalized") and a["componentType"] in MAXV:
        arr = arr.astype(np.float64) / MAXV[a["componentType"]]
    return arr


def check_c3(path):
    js, bin_data = load(path)
    worst_min, worst_max, n_bad, n_tot = 1.0, 1.0, 0, 0
    norm_files = False
    for m in js.get("meshes", []):
        for pr in m["primitives"]:
            attrs = pr["attributes"]
            if "WEIGHTS_0" not in attrs:
                continue
            if js["accessors"][attrs["WEIGHTS_0"]].get("normalized"):
                norm_files = True
            s = acc(js, bin_data, attrs["WEIGHTS_0"]).astype(
                np.float64).sum(axis=1)
            if "WEIGHTS_1" in attrs:
                s = s + acc(js, bin_data, attrs["WEIGHTS_1"]).astype(
                    np.float64).sum(axis=1)
            n_tot += len(s)
            n_bad += int((np.abs(s - 1.0) > 0.005).sum())
            worst_min = min(worst_min, float(s.min()))
            worst_max = max(worst_max, float(s.max()))
    if n_tot == 0:
        return ("SKIP", 0, 0, 0, norm_files)
    ok = worst_min >= 0.995 and worst_max <= 1.005
    return ("PASS" if ok else "FAIL", worst_min, worst_max, n_bad, norm_files)


def main():
    targets = []  # (label, path)
    for r in csv.DictReader(open(os.path.join(AUD, "crush_fix_list_unique.csv"))):
        p = r["audit_paths"].split(";")[0]
        lp = os.path.join(WS, p)
        targets.append((f"FIXLIST {os.path.basename(r['shipped'])}", lp))
    for r in csv.DictReader(open(os.path.join(AUD, "recheck_484.csv"))):
        if r["pass"] == "FAIL" and r["c3"] == "FAIL":
            targets.append((f"484 {r['key']}/{os.path.basename(r['repo_glb'])}",
                            r["local"]))
    dec = os.path.join(WS, "bannon-era-fix/universal-audit/decomp")
    for r in csv.DictReader(open(os.path.join(AUD, "crush_meshopt_regate.csv"))):
        if "sting_" in r["character"] and r["c3"] == "FAIL":
            targets.append((f"STING {r['character']}",
                            os.path.join(dec, r["path"].replace("/", "__") + ".glb")))
    print(f"{'file':52} {'C3corr':>7} {'min':>7} {'max':>7} {'nbad':>6} norm-u8")
    nfail = 0
    for label, p in targets:
        if not os.path.exists(p):
            print(f"{label[:52]:52} MISSING {p}")
            continue
        try:
            v, mn, mx, nb, norm = check_c3(p)
        except Exception as e:
            print(f"{label[:52]:52} ERROR {e}")
            continue
        if v == "FAIL":
            nfail += 1
        print(f"{label[:52]:52} {v:>7} {mn:>7.4f} {mx:>7.4f} {nb:>6} "
              f"{'YES' if norm else 'no'}")
    print(f"\ncorrected-C3 FAILs: {nfail} of {len(targets)} targets")


if __name__ == "__main__":
    main()
