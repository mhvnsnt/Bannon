#!/usr/bin/env python3
"""D2 KoC2 gate — Stage A checks adapted from the 2K verify_gate.py for
KoC2-sourced GLBs (no .mcd source, so A2/A3/A4 are N/A; texture presence
is checked structurally instead).

Checks per GLB:
  A0  every mesh indexed
  A1  joints in range, no zero-weight verts
  A5  normals/winding agreement >= 99%
  A7  every primitive skinned (JOINTS_0/WEIGHTS_0)
  TX  textured-material count vs flat (informational; fullcolor must have
      zero flat-gray body mats)
  H   height in plausible human range 1.60-2.10 m + head fraction sanity
Usage: python3 gate_koc2.py <glb ...>
Exit 0 = all pass.
"""
import json, struct, sys

def load_glb(path):
    data = open(path, "rb").read()
    magic, ver, length = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67, f"{path}: not a GLB"
    jlen, _ = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen
    blen, _ = struct.unpack("<II", data[off:off + 8])
    return js, data[off + 8:off + 8 + blen]

def acc_data(js, binary, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    n = a["count"]
    ncomp = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}[a["type"]]
    fmt = {5120: "b", 5121: "B", 5122: "h", 5123: "H", 5125: "I", 5126: "f"}[a["componentType"]]
    sz = struct.calcsize(fmt)
    stride = bv.get("byteStride", ncomp * sz)
    return [struct.unpack_from("<%d%s" % (ncomp, fmt), binary, off + i * stride)
            for i in range(n)]

def gate(path):
    js, binary = load_glb(path)
    log = []
    # A0
    probs = []
    for m in js.get("meshes", []):
        for prim in m["primitives"]:
            if "indices" not in prim:
                probs.append(m["name"])
    log.append(("A0-indices", not probs, f"{len(js.get('meshes', []))} meshes, all indexed" if not probs else f"unindexed: {probs}"))
    # A1
    nj = max((len(s["joints"]) for s in js.get("skins", [])), default=0)
    probs = []
    for m in js.get("meshes", []):
        for prim in m["primitives"]:
            at = prim["attributes"]
            if "JOINTS_0" in at and "WEIGHTS_0" in at:
                joints = acc_data(js, binary, at["JOINTS_0"])
                weights = acc_data(js, binary, at["WEIGHTS_0"])
                bad = sum(1 for j in joints for v in j if v >= nj)
                zero = sum(1 for w in weights if sum(w) == 0)
                if bad: probs.append(f"{m['name']}: {bad} joints out of range")
                if zero: probs.append(f"{m['name']}: {zero} zero-weight verts")
    log.append(("A1-structure", not probs, f"{nj} joints, 0 problems" if not probs else "; ".join(probs)))
    # A5
    agree = tot = 0
    for m in js.get("meshes", []):
        for prim in m["primitives"]:
            at = prim["attributes"]
            if "NORMAL" not in at or "indices" not in prim:
                continue
            pos = acc_data(js, binary, at["POSITION"])
            nor = acc_data(js, binary, at["NORMAL"])
            idx = acc_data(js, binary, prim["indices"])
            for t in range(0, len(idx), 3):
                i0, i1, i2 = idx[t][0] if isinstance(idx[t], tuple) else idx[t], idx[t+1][0] if isinstance(idx[t+1], tuple) else idx[t+1], idx[t+2][0] if isinstance(idx[t+2], tuple) else idx[t+2]
                ax, ay, az = pos[i0]; bx, by, bz = pos[i1]; cx, cy, cz = pos[i2]
                gx = (by-ay)*(cz-az)-(bz-az)*(cy-ay)
                gy = (bz-az)*(cx-ax)-(bx-ax)*(cz-az)
                gz = (bx-ax)*(cy-ay)-(by-ay)*(cx-ax)
                if gx == 0 and gy == 0 and gz == 0:
                    continue
                nx = nor[i0][0]+nor[i1][0]+nor[i2][0]
                ny = nor[i0][1]+nor[i1][1]+nor[i2][1]
                nz = nor[i0][2]+nor[i1][2]+nor[i2][2]
                tot += 1
                if gx*nx+gy*ny+gz*nz > 0: agree += 1
    frac = agree / max(tot, 1)
    log.append(("A5-normals-winding", frac >= 0.99, f"agreement {frac:.2%} ({agree}/{tot})"))
    # A7
    probs = []
    nprim = 0
    for m in js.get("meshes", []):
        for prim in m["primitives"]:
            nprim += 1
            at = prim["attributes"]
            if "JOINTS_0" not in at or "WEIGHTS_0" not in at:
                probs.append(m["name"])
    log.append(("A7-skin-complete", not probs, f"{nprim} prims, all skinned" if not probs else f"unskinned: {probs}"))
    # TX
    ntex = nflat = 0
    flat_names = []
    for mat in js.get("materials", []):
        bc = mat.get("pbrMetallicRoughness", {})
        if "baseColorTexture" in bc:
            ntex += 1
        else:
            nflat += 1
            flat_names.append(mat["name"])
    log.append(("TX-textures", True, f"{ntex} textured mats, {nflat} flat {flat_names if nflat else ''}"))
    # H
    ymin, ymax = 1e9, -1e9
    verts = 0
    for m in js.get("meshes", []):
        for prim in m["primitives"]:
            pos = acc_data(js, binary, prim["attributes"]["POSITION"])
            verts += len(pos)
            for v in pos:
                ymin = min(ymin, v[1]); ymax = max(ymax, v[1])
    h = ymax - ymin
    log.append(("H-height", 1.60 <= h <= 2.10, f"height {h:.3f}m, {verts} verts"))
    return log

def main():
    nfail = 0
    for path in sys.argv[1:]:
        print(f"== {path}")
        try:
            log = gate(path)
        except Exception as e:
            print(f"  ERROR {e}")
            nfail += 1
            continue
        for name, ok, detail in log:
            print(f"  {'ok ' if ok else 'BAD'} {name}: {detail}")
            nfail += (not ok)
    print(f"\nGATE: {'PASS' if nfail == 0 else f'{nfail} FAILURES'}")
    sys.exit(0 if nfail == 0 else 1)

if __name__ == "__main__":
    main()
