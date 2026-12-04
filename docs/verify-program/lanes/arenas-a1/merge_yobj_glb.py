#!/usr/bin/env python3
"""A1 lane: merge every YOBJ of one arena PAC into a single .glb.

Arena YOBJs are static: one bone ('exit_0F_a') at the origin with
identity rotation, every vertex 100% weighted to it, raw positions
already in world space (verified: raw bounds == converted GLB bounds).
So the merge emits STATIC meshes (POSITION + NORMAL + TEXCOORD_0 +
indices, no skins, no JOINTS/WEIGHTS) -- geometrically identical to
the skinned converter output and ~40% smaller.

Any YOBJ that fails the static check (bone_count != 1, or bone 0 not
at origin/identity) falls back to the W4 converter's skinned
build_gltf() and is merged with its skin (same rebase logic as the
v1 merger). Mixed static + skinned nodes in one GLB is valid glTF.

Usage: merge_yobj_glb.py <yobj-dir>... <out.glb> [--stats-out FILE]
"""
import json
import math
import os
import struct
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import yobj_to_gltf as conv  # noqa: E402
from yobj import load  # noqa: E402


def is_static(y):
    """True when the YOBJ is a single identity bone at the origin."""
    if y.bone_count != 1:
        return False
    b0 = y.bones[0]
    if b0["offset"] != (0.0, 0.0, 0.0):
        return False
    if any(abs(a) > 1e-9 for a in b0["rest_euler"]):
        return False
    return True


def merge(yobj_paths, out_path):
    b = conv.GlbBuilder()
    gltf = {"asset": {"version": "2.0",
                      "generator": "merge_yobj_glb v2 static-first (a1 lane)"},
            "scene": 0, "scenes": [{"nodes": []}],
            "nodes": [], "meshes": [], "materials": [], "skins": [],
            "accessors": [], "bufferViews": [],
            "buffers": [{"byteLength": 0}]}
    stats = {"parts": 0, "static_parts": 0, "skinned_parts": 0,
             "failed": [], "meshes": 0, "verts": 0, "tris": 0,
             "bounds_min": [1e9, 1e9, 1e9], "bounds_max": [-1e9, -1e9, -1e9]}

    def track_bounds(pos):
        for p in pos:
            for i in range(3):
                stats["bounds_min"][i] = min(stats["bounds_min"][i], p[i])
                stats["bounds_max"][i] = max(stats["bounds_max"][i], p[i])

    for yp in yobj_paths:
        part = os.path.splitext(os.path.basename(yp))[0]
        try:
            y = load(yp)
        except Exception as e:  # noqa: BLE001
            stats["failed"].append({"part": part, "error": str(e)[:200]})
            continue
        if is_static(y):
            for sub in y.subobjects:
                pos = [conv.to_gltf_pos(p) for p in y.read_positions(sub, 0)]
                nor = [conv.to_gltf_dir(n) for n in y.read_normals(sub)]
                uvs = y.read_uvs(sub)
                faces = y.read_faces(sub)
                track_bounds(pos)
                mat_idx = len(gltf["materials"])
                gltf["materials"].append({
                    "name": f"{sub['shader']}_mat{sub['material']}",
                    "pbrMetallicRoughness": {"baseColorFactor": [1, 1, 1, 1],
                                             "metallicFactor": 0.0,
                                             "roughnessFactor": 0.9},
                    "extras": {"yobj_shader": sub["shader"],
                               "yobj_material": sub["material"],
                               "yobj_subobject": sub["index"],
                               "yobj_part": part},
                })
                mesh = {"name": f"{part}_sub{sub['index']:02d}_{sub['shader']}",
                        "primitives": [{
                            "attributes": {
                                "POSITION": b.vec3(pos),
                                "NORMAL": b.vec3(nor),
                                "TEXCOORD_0": b.vec2(uvs)},
                            "indices": b.indices(faces),
                            "material": mat_idx}]}
                gltf["meshes"].append(mesh)
                gltf["nodes"].append({"name": mesh["name"],
                                      "mesh": len(gltf["meshes"]) - 1})
                gltf["scenes"][0]["nodes"].append(len(gltf["nodes"]) - 1)
                stats["meshes"] += 1
                stats["verts"] += len(pos)
                stats["tris"] += len(faces)
            stats["static_parts"] += 1
        else:
            # Skinned fallback: build with the W4 converter, rebase
            # into the shared builder.
            g, b2, _y2 = conv.build_gltf(yp, with_morphs=False)
            while len(b.buf) % 4:
                b.buf.append(0)
            base_off = len(b.buf)
            b.buf += b2.buf
            bv0 = len(b.buffer_views)
            acc0 = len(b.accessors)
            mat0 = len(gltf["materials"])
            mesh0 = len(gltf["meshes"])
            node0 = len(gltf["nodes"])
            skin0 = len(gltf["skins"])
            for bv in g["bufferViews"]:
                nb = dict(bv)
                nb["byteOffset"] = nb.get("byteOffset", 0) + base_off
                b.buffer_views.append(nb)
            for ac in g["accessors"]:
                na = dict(ac)
                na["bufferView"] = na["bufferView"] + bv0
                b.accessors.append(na)
            for m in g["materials"]:
                gltf["materials"].append(m)
            for mesh in g["meshes"]:
                nm = {"name": f"{part}_{mesh.get('name', 'mesh')}",
                      "primitives": []}
                if "extras" in mesh:
                    nm["extras"] = mesh["extras"]
                for prim in mesh["primitives"]:
                    np = {"attributes": {k: v + acc0
                                         for k, v in prim["attributes"].items()},
                          "indices": prim["indices"] + acc0,
                          "material": prim["material"] + mat0}
                    if "targets" in prim:
                        np["targets"] = [
                            {k: v + acc0 for k, v in t.items()}
                            for t in prim["targets"]]
                    nm["primitives"].append(np)
                gltf["meshes"].append(nm)
            for node in g["nodes"]:
                nn = dict(node)
                if "mesh" in nn:
                    nn["mesh"] = nn["mesh"] + mesh0
                if "skin" in nn:
                    nn["skin"] = nn["skin"] + skin0
                if "children" in nn:
                    nn["children"] = [c + node0 for c in nn["children"]]
                if "name" in nn:
                    nn["name"] = f"{part}_{nn['name']}"
                gltf["nodes"].append(nn)
            for sk in g["skins"]:
                ns = dict(sk)
                ns["inverseBindMatrices"] = sk["inverseBindMatrices"] + acc0
                ns["joints"] = [j + node0 for j in sk["joints"]]
                ns["skeleton"] = sk["skeleton"] + node0
                gltf["skins"].append(ns)
            for sc in g["scenes"]:
                gltf["scenes"][0]["nodes"].extend(
                    n + node0 for n in sc["nodes"])
            stats["skinned_parts"] += 1
            stats["meshes"] += len(g["meshes"])
            stats["verts"] += sum(s["verts"] for s in _y2.subobjects)
            stats["tris"] += sum(len(_y2.read_faces(s))
                                 for s in _y2.subobjects)
            for s in _y2.subobjects:
                track_bounds([conv.to_gltf_pos(p)
                              for p in _y2.read_positions(s, 0)])
        stats["parts"] += 1

    gltf["accessors"] = b.accessors
    gltf["bufferViews"] = b.buffer_views
    gltf["buffers"] = [{"byteLength": len(b.buf)}]
    if not gltf["skins"]:
        del gltf["skins"]
    js = json.dumps(gltf, separators=(",", ":")).encode("utf-8")
    while len(js) % 4:
        js += b" "
    while len(b.buf) % 4:
        b.buf.append(0)
    total = 12 + 8 + len(js) + 8 + len(b.buf)
    with open(out_path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(js), 0x4E4F534A))
        f.write(js)
        f.write(struct.pack("<II", len(b.buf), 0x004E4942))
        f.write(bytes(b.buf))
    stats["glb_bytes"] = os.path.getsize(out_path)
    stats["bounds_min"] = [round(v, 2) for v in stats["bounds_min"]]
    stats["bounds_max"] = [round(v, 2) for v in stats["bounds_max"]]
    return stats


def main():
    args = sys.argv[1:]
    stats_out = None
    rest = []
    i = 0
    while i < len(args):
        if args[i] == "--stats-out":
            stats_out = args[i + 1]
            i += 2
        else:
            rest.append(args[i])
            i += 1
    if len(rest) < 2:
        raise SystemExit(__doc__)
    *srcs, out_path = rest
    yobjs = []
    for src in srcs:
        if os.path.isdir(src):
            for dirpath, _, fns in os.walk(src):
                for fn in sorted(fns):
                    if fn.endswith(".yobj"):
                        yobjs.append(os.path.join(dirpath, fn))
        else:
            yobjs.append(src)
    yobjs.sort()
    print(f"merging {len(yobjs)} YOBJs -> {out_path}", flush=True)
    stats = merge(yobjs, out_path)
    print(f"wrote {out_path}: {stats['parts']} parts "
          f"({stats['static_parts']} static, {stats['skinned_parts']} skinned), "
          f"{stats['meshes']} meshes, {stats['verts']} verts, "
          f"{stats['tris']} tris, {stats['glb_bytes']} bytes, "
          f"{len(stats['failed'])} failed", flush=True)
    print(f"  bounds m: min {stats['bounds_min']} max {stats['bounds_max']}",
          flush=True)
    for f in stats["failed"][:10]:
        print("  FAILED", f, flush=True)
    if stats_out:
        json.dump(stats, open(stats_out, "w"), indent=1)


if __name__ == "__main__":
    main()
