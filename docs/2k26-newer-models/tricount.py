#!/usr/bin/env python3
"""Measure triangle counts from GLB files (JSON chunk only, no full parse).

For each mesh primitive with mode TRIANGLES (4) or unset, triangles =
index count / 3 (or position count / 3 when unindexed).
"""
import json, struct, sys, os

def glb_tris(path):
    with open(path, "rb") as f:
        magic, ver, length = struct.unpack("<III", f.read(12))
        if magic != 0x46546C67:
            return None
        clen, ctype = struct.unpack("<II", f.read(8))
        if ctype != 0x4E4F534A:
            return None
        js = json.loads(f.read(clen).decode("utf-8"))
    accessors = js.get("accessors", [])
    total = 0
    for mesh in js.get("meshes", []):
        for prim in mesh.get("primitives", []):
            mode = prim.get("mode", 4)
            if mode != 4:
                continue
            if "indices" in prim:
                total += accessors[prim["indices"]]["count"] // 3
            else:
                total += accessors[prim["attributes"]["POSITION"]]["count"] // 3
    return total

def scan(d, out):
    res = {}
    for fn in sorted(os.listdir(d)):
        if not fn.lower().endswith(".glb"):
            continue
        p = os.path.join(d, fn)
        try:
            res[fn] = glb_tris(p)
        except Exception as e:
            res[fn] = f"ERR {e}"
    json.dump(res, open(out, "w"), indent=1)
    vals = [v for v in res.values() if isinstance(v, int)]
    print(f"{d}: {len(res)} files, {len(vals)} measured, "
          f"min {min(vals) if vals else '-'}, max {max(vals) if vals else '-'}, "
          f"mean {sum(vals)//len(vals) if vals else '-'}")
    return res

if __name__ == "__main__":
    scan("/home/hatch/workspace/creator-koc2-renders/glb_fullcolor",
         "/home/hatch/workspace/koc2-newer-models/tris_koc2.json")
    scan("/home/hatch/workspace/creator-vpw2-renders/models",
         "/home/hatch/workspace/koc2-newer-models/tris_vpw2.json")
