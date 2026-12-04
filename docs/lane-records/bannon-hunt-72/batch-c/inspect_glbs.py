#!/usr/bin/env python3
"""Inspect donor GLBs from JSON only (works on meshopt-compressed GLBs):
meshes + vertex counts, joints, materials, AABB height from POSITION min/max.
Pure stdlib."""
import json
import struct
import sys


def load_json(path):
    data = open(path, "rb").read()
    magic, ver, length = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67, f"{path}: not a GLB"
    clen, ctype = struct.unpack("<II", data[12:20])
    return json.loads(data[20:20 + clen])


def inspect(path):
    j = load_json(path)
    print(f"== {path}")
    print(f"   meshes={len(j.get('meshes', []))} nodes={len(j.get('nodes', []))} "
          f"skins={len(j.get('skins', []))} materials={len(j.get('materials', []))} "
          f"anims={len(j.get('animations', []))} images={len(j.get('images', []))} "
          f"buffers={[(b.get('byteLength')) for b in j.get('buffers', [])]}")
    for s in j.get("skins", []):
        print(f"   skin joints={len(s['joints'])}")
    ymin, ymax = float("inf"), float("-inf")
    tot_v, tot_t = 0, 0
    for m in j.get("meshes", []):
        for pi, p in enumerate(m["primitives"]):
            pa = j["accessors"][p["attributes"]["POSITION"]]
            nv = pa["count"]
            ni = 0
            if "indices" in p:
                ni = j["accessors"][p["indices"]]["count"]
            tot_v += nv
            tot_t += ni // 3
            if "min" in pa and "max" in pa:
                ymin = min(ymin, pa["min"][1])
                ymax = max(ymax, pa["max"][1])
            mat = p.get("material")
            mname = j["materials"][mat].get("name") if mat is not None and mat < len(j.get("materials", [])) else "-"
            w = ""
            if "targets" in p:
                w = f" targets={len(p['targets'])}"
            print(f"   mesh {m['name']!r} prim{pi}: verts={nv} tris={ni // 3} mat={mname!r}{w}")
    h = f"{ymax - ymin:.3f}m" if ymax > ymin else "n/a (no min/max)"
    print(f"   TOTAL verts={tot_v} tris={tot_t} AABB-Y height={h} (ymin={ymin:.3f} ymax={ymax:.3f})")
    for mi, mat in enumerate(j.get("materials", [])):
        pbr = mat.get("pbrMetallicRoughness", {})
        bc = pbr.get("baseColorFactor")
        em = mat.get("emissiveFactor")
        tex = "tex" if "baseColorTexture" in pbr else "notex"
        extra = ""
        if bc is not None:
            extra += f" baseColor={bc}"
        if em is not None:
            extra += f" emissive={em}"
        print(f"   mat[{mi}] {mat.get('name')!r} {tex}{extra}")


if __name__ == "__main__":
    for p in sys.argv[1:]:
        inspect(p)
