#!/usr/bin/env python3
"""Inject skinning into the unskinned Lady Rhiannon GLBs.

Root cause (diagnosed 2026-11-22): the Paige-port .mdl files store skin
as VERTEX ATTRIBUTES (BLENDINDICES R16x4 + BLENDWEIGHTS R8x4) instead of
the trailing skin block the fixed converter reads — so the converter
emitted a 337-joint skeleton with ZERO weights on all 19 meshes. The
skin data is real and in-hand; this script injects it into the converted
GLBs WITHOUT touching the converter (no fork — it only reads the .mdl
attributes with the converter's own mcd.py parser and writes standard
JOINTS_0/WEIGHTS_0 accessors).

Mapping: file-local bone index -> bone name (from the .mdl bone list)
-> unified-skeleton index (position of that name in the GLB skin's
joint list). The GLB itself is the ground truth for the unified
skeleton, so no merge logic is replicated.

Weights are u8 0-255, normalized per-vertex to sum 1.0. All-zero verts
take the dominant joint of their nearest valid vert in the same mesh.

Usage: python3 inject_paige_skin.py <glb> [glb ...]
"""
import json
import struct
import sys

import numpy as np
from scipy.spatial import cKDTree

sys.path.insert(0, "/home/hatch/workspace/bannon-hunt-72/batch-d1/tools")
import mcd as mcdmod  # noqa: E402

WORK = "/home/hatch/workspace/bannon-hunt-72/batch-d1"
BASE = f"{WORK}/extracted/paige/815_Mia_Yim_2019/Basemodel/baseModel.mdl"
ATT = f"{WORK}/extracted/paige/815_Mia_Yim_2019/815_Default_Attire/815_Attire.mdl"


def load_glb(path):
    d = open(path, "rb").read()
    ln = struct.unpack_from("<I", d, 12)[0]
    js = json.loads(d[20:20 + ln])
    off = 20 + ln
    blen, _ = struct.unpack_from("<II", d, off)
    return js, bytearray(d[off + 8:off + 8 + blen])


def align4(n):
    return (n + 3) & ~3


def append_array(js, bbin, arr, comp_type, atype):
    arr = np.ascontiguousarray(arr)
    raw = arr.tobytes()
    off = align4(len(bbin))
    bbin.extend(b"\x00" * (off - len(bbin)))
    bbin.extend(raw)
    bv_idx = len(js.setdefault("bufferViews", []))
    js["bufferViews"].append({"buffer": 0, "byteOffset": off,
                              "byteLength": len(raw)})
    acc_idx = len(js.setdefault("accessors", []))
    js["accessors"].append({"bufferView": bv_idx,
                            "componentType": comp_type,
                            "count": int(arr.shape[0]), "type": atype})
    return acc_idx


def write_glb(js, bbin, path):
    jb = json.dumps(js, separators=(",", ":")).encode("utf-8")
    jb += b" " * (align4(len(jb)) - len(jb))
    bin_pad = align4(len(bbin)) - len(bbin)
    bbin = bytes(bbin) + b"\x00" * bin_pad
    total = 12 + 8 + len(jb) + 8 + len(bbin)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(jb), 0x4E4F534A))
        f.write(jb)
        f.write(struct.pack("<II", len(bbin), 0x004E4942))
        f.write(bbin)


def attr_array(m, parsed, semantic):
    """Read one vertex attribute as (nv, ncomp) from the parsed .mdl."""
    ent = next(a for a in m["attr_list"] if a["semantic"] == semantic)
    d = parsed.d
    nv = m["verts"]
    fmt = ent["format"]
    if fmt == "R16_G16_B16_A16":
        dt, nc, esz = np.uint16, 4, 8
    elif fmt == "R8_G8_B8_A8":
        dt, nc, esz = np.uint8, 4, 4
    else:
        raise ValueError(f"unsupported {semantic} format {fmt}")
    assert ent["nbytes"] == nv * esz, \
        f"{semantic} nbytes {ent['nbytes']} != nv*esz {nv * esz}"
    return np.frombuffer(d, dtype=dt, count=nv * nc,
                         offset=ent["off"]).reshape(nv, nc)


def main():
    base = mcdmod.MCD(BASE)
    att = mcdmod.MCD(ATT)
    models = {}  # mesh name -> (parsed_file, model_dict)
    for parsed in (base, att):
        for mod in parsed.models:
            assert mod["name"] not in models, \
                f"duplicate model name {mod['name']}"
            models[mod["name"]] = (parsed, mod)
    print(f"source models: {len(models)} "
          f"(base {len(base.models)}, attire {len(att.models)})")
    for path in sys.argv[1:]:
        js, bbin = load_glb(path)
        skin = js["skins"][0]
        jnames = [js["nodes"][j].get("name") for j in skin["joints"]]
        assert len(set(jnames)) == len(jnames), "duplicate joint names"
        uni = {nm: i for i, nm in enumerate(jnames)}
        print(f"{path}: {len(jnames)} unified joints, "
              f"{len(js['meshes'])} meshes")
        n_injected = n_zero = 0
        for m in js["meshes"]:
            name = m["name"]
            assert name in models, f"GLB mesh {name} has no source model"
            parsed, mod = models[name]
            assert "JOINTS_0" not in m["primitives"][0]["attributes"], \
                f"{name}: already skinned — refusing to double-inject"
            nv = mod["verts"]
            J = attr_array(mod, parsed, "BLENDINDICES").astype(np.int64)
            W = attr_array(mod, parsed, "BLENDWEIGHTS").astype(np.float64)
            assert J.shape == (nv, 4) and W.shape == (nv, 4)
            assert J.min() >= 0 and J.max() < len(parsed.bones), \
                ("%s: blend index out of range (%d..%d vs %d bones)"
                 % (name, J.min(), J.max(), len(parsed.bones)))
            # remap through bone names
            names = [b["name"] for b in parsed.bones]
            remap = np.array([uni[names[i]] for i in range(len(names))],
                             dtype=np.int64)
            J2 = remap[J]
            sums = W.sum(axis=1)
            zero = sums == 0
            n_zero += int(zero.sum())
            if zero.any():
                pos_acc = None
                # nearest valid vert's dominant joint (positions from GLB)
                pr = m["primitives"][0]
                a = js["accessors"][pr["attributes"]["POSITION"]]
                bv = js["bufferViews"][a["bufferView"]]
                o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
                pos = np.frombuffer(
                    bbin, dtype=np.float32, count=nv * 3,
                    offset=o).reshape(nv, 3).astype(np.float64)
                valid = ~zero
                tree = cKDTree(pos[valid])
                _, nn = tree.query(pos[zero], workers=-1)
                src = np.where(valid)[0][nn]
                dom = J2[src][np.arange(len(src)),
                             W[src].argmax(axis=1)]
                J2[zero, 0] = dom
                W[zero, 0] = 1.0
                W[zero, 1:] = 0.0
                sums = W.sum(axis=1)
            W2 = (W / sums[:, None]).astype(np.float32)
            wide = len(jnames) > 256
            j_acc = append_array(
                js, bbin, J2.astype(np.uint16 if wide else np.uint8),
                5123 if wide else 5121, "VEC4")
            w_acc = append_array(js, bbin, W2, 5126, "VEC4")
            for pr in m["primitives"]:
                pr["attributes"]["JOINTS_0"] = j_acc
                pr["attributes"]["WEIGHTS_0"] = w_acc
            n_injected += 1
            print(f"  {name}: {nv} verts skinned "
                  f"(max joint idx {int(J2.max())}, "
                  f"{int(zero.sum())} zero-weight filled)")
        write_glb(js, bbin, path)
        print(f"wrote {path} ({n_injected} meshes skinned, "
              f"{n_zero} zero-weight verts filled)")


if __name__ == "__main__":
    main()
