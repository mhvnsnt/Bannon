#!/usr/bin/env python3
"""unquantize_fixed.py — bake gltfpack -cc quantization into float32 so
gate_crush.py (which reads raw accessor values, no node TRS, no
`normalized` division) can measure the fixed file apples-to-apples with
the orig decomp (float32 meters, float32 weights).

For each mesh primitive:
  POSITION uint16 -> float32: raw * mesh-node-scale + mesh-node-translation
    (full TRS matrix if rotation present; KHR_mesh_quantization layout)
  WEIGHTS_0/1 uint8 normalized -> float32: raw / 255
Mesh-node TRS is then cleared (identity) since it is baked in.
Everything else is copied verbatim. Output is an uncompressed GLB.
Usage: unquantize_fixed.py <in.decomp.glb> <out.float32.glb>
"""
import json, struct, sys
import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8,
      5120: np.int8, 5122: np.int16}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}


def load(path):
    d = open(path, "rb").read()
    jl = struct.unpack("<I", d[12:16])[0]
    js = json.loads(d[20:20 + jl])
    off = 20 + jl
    binc = b""
    if off < len(d):
        bl = struct.unpack("<I", d[off:off + 4])[0]
        binc = d[off + 8:off + 8 + bl]
    return js, binc


def acc_arr(js, binc, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    dt = DT[a["componentType"]]
    n = NCOMP[a["type"]]
    stride = bv.get("byteStride")
    off = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    cnt = a["count"]
    if stride is None or stride == np.dtype(dt).itemsize * n:
        return np.frombuffer(binc, dtype=dt, count=cnt * n,
                             offset=off).reshape(cnt, n).copy()
    raw = np.frombuffer(binc, dtype=np.uint8, offset=off,
                        count=stride * cnt).reshape(cnt, stride)
    return raw[:, :np.dtype(dt).itemsize * n].copy().view(dt).reshape(cnt, n)


def node_matrix(node):
    if "matrix" in node:
        return np.array(node["matrix"], dtype=np.float64).reshape(4, 4).T
    m = np.eye(4)
    t = node.get("translation", [0, 0, 0])
    r = node.get("rotation", [0, 0, 0, 1])
    s = node.get("scale", [1, 1, 1])
    x, y, z, w = r
    R = np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])
    m[:3, :3] = R * np.array(s)
    m[:3, 3] = t
    return m


def main():
    src, dst = sys.argv[1], sys.argv[2]
    js, binc = load(src)
    # mesh index -> mesh node matrix
    mesh_mat = {}
    for node in js.get("nodes", []):
        if "mesh" in node:
            mesh_mat[node["mesh"]] = node_matrix(node)
    out_bin = bytearray()
    new_js = json.loads(json.dumps(js))
    new_js.pop("extensionsUsed", None)
    new_js.pop("extensionsRequired", None)
    # rebuild accessors/bufferViews for rewritten attributes only
    for mi, m in enumerate(js.get("meshes", [])):
        M = mesh_mat.get(mi, np.eye(4))
        for pr in m["primitives"]:
            attrs = pr["attributes"]
            # POSITION
            if "POSITION" in attrs:
                arr = acc_arr(js, binc, attrs["POSITION"]).astype(np.float64)
                pos = (M[:3, :3] @ arr.T).T + M[:3, 3]
                pos = pos.astype(np.float32)
                bv_off = len(out_bin)
                out_bin += pos.tobytes()
                a = new_js["accessors"][attrs["POSITION"]]
                a["componentType"] = 5126
                a.pop("normalized", None)
                a["min"] = pos.min(axis=0).tolist()
                a["max"] = pos.max(axis=0).tolist()
                # point accessor at a fresh bufferView appended later
                attrs_pos_bv = len(new_js["bufferViews"])
                new_js["bufferViews"].append(
                    {"buffer": 0, "byteOffset": bv_off,
                     "byteLength": len(pos.tobytes())})
                a["bufferView"] = attrs_pos_bv
                a["byteOffset"] = 0
            # WEIGHTS_0 / WEIGHTS_1
            for wkey in ("WEIGHTS_0", "WEIGHTS_1"):
                if wkey not in attrs:
                    continue
                aidx = attrs[wkey]
                a = js["accessors"][aidx]
                arr = acc_arr(js, binc, aidx)
                if a.get("normalized") and a["componentType"] in (5121, 5123):
                    maxv = 255.0 if a["componentType"] == 5121 else 65535.0
                    arr = arr.astype(np.float64) / maxv
                arr = arr.astype(np.float32)
                bv_off = len(out_bin)
                out_bin += arr.tobytes()
                na = new_js["accessors"][aidx]
                na["componentType"] = 5126
                na.pop("normalized", None)
                na["min"] = arr.min(axis=0).tolist()
                na["max"] = arr.max(axis=0).tolist()
                nbv = len(new_js["bufferViews"])
                new_js["bufferViews"].append(
                    {"buffer": 0, "byteOffset": bv_off,
                     "byteLength": len(arr.tobytes())})
                na["bufferView"] = nbv
                na["byteOffset"] = 0
    # clear mesh-node TRS (baked into positions)
    for node in new_js.get("nodes", []):
        if "mesh" in node:
            node.pop("matrix", None)
            node.pop("translation", None)
            node.pop("rotation", None)
            node.pop("scale", None)
    # drop stale bufferViews that are no longer referenced? Keep it simple:
    # the new bufferViews were appended; old ones remain but unreferenced
    # accessors still point at them — harmless for the gate (it only reads
    # referenced accessors). Compact: single buffer.
    new_js["buffers"] = [{"byteLength": len(out_bin)}]
    # NOTE: old bufferViews still reference the old buffer layout; the
    # rewritten accessors point at the appended views. Unrewritten
    # accessors (JOINTS, indices, NORMAL, TEXCOORD) still point at the
    # ORIGINAL bufferViews — but those views' byteOffsets are relative to
    # the ORIGINAL bin chunk, which we are replacing. To stay correct we
    # must carry the original bin chunk too: append it after out_bin and
    # shift old bufferView offsets by len(out_bin).
    shift = len(out_bin)
    full_bin = bytes(out_bin) + binc
    # shift ORIGINAL bufferViews (those created before our appends)
    orig_nviews = len(js["bufferViews"])
    for bv in new_js["bufferViews"][:orig_nviews]:
        bv["byteOffset"] = bv.get("byteOffset", 0) + shift
    new_js["buffers"] = [{"byteLength": len(full_bin)}]
    j = json.dumps(new_js, separators=(",", ":")).encode()
    j += b" " * ((4 - len(j) % 4) % 4)
    hdr = struct.pack("<III", 0x46546C67, 2, 12 + 8 + len(j) + 8 + len(full_bin))
    with open(dst, "wb") as f:
        f.write(hdr)
        f.write(struct.pack("<II", len(j), 0x4E4F534A))
        f.write(j)
        f.write(struct.pack("<II", len(full_bin), 0x004E4942))
        f.write(full_bin)
    print(f"wrote {dst} ({len(full_bin)} bytes bin)")


if __name__ == "__main__":
    main()
