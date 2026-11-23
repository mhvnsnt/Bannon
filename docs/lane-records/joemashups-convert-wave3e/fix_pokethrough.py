#!/usr/bin/env python3
"""Fix body poke-through on converted GLBs (wave 3e).

2K hides the body mesh under attire parts; our converter exports the FULL
body, so where the body surface sits a hair outside the clothing (tight
pants at the thighs, a snug outfit at the hip) skin-coloured patches show
through the clothing in renders. The gate does not catch this (A5 checks
normals/winding, not occlusion) — it is the class of defect Mars flagged
2026-11-21 ~07:19 (bind-pose renders + gates missing visible defects).

Fix (conservative, no deletions): for each M_Body vertex, cast a ray
INWARD along the vertex normal. If the ray hits a clothing triangle
within 10 mm, the cloth is INSIDE the body there — the vertex pokes
through — so pull the vertex to 1 mm behind the cloth surface along the
ray. No triangles are deleted, no vertex indices change, skinning/UVs/
normals are untouched — so a posed render can never gain a hole from
this fix (worst case the body sits 1 mm deeper under the cloth). Bare
skin NEXT TO a garment is never touched: its inward ray goes into the
body and never hits cloth (the naive closest-point test flagged bare
ankles/wrists/necks next to cuffs and collars — false positives).
Vertices near a garment opening are protected twice over: the hit
triangle must be INTERIOR (no boundary edge).

Usage:
  python3 fix_pokethrough.py <glb>            # dry run: report only
  python3 fix_pokethrough.py <glb> --apply    # write <glb> fixed in place
                                              # (keeps <glb>.bak)
"""
import json
import os
import struct
import sys

import numpy as np
from scipy.spatial import cKDTree

# Meshes that are NOT clothing covers (body itself, head parts, hair,
# accessories that sit on the skin rather than covering it).
NON_COVER = ("body", "head", "hair", "eye", "teeth", "tongue", "mouthbag",
             "caruncle", "eyelash", "eyeshadow", "pierce", "chain",
             "jewellery", "pendant", "combinations", "h_other", "h_acce")

MAX_DIST = 0.010      # inward ray: cloth within 10 mm counts as a poke
PUSH_IN = 0.001       # moved verts end 1 mm behind the cloth surface
NEAR_VERT = 0.012     # KD-tree pre-filter radius


def norm_mesh(name):
    n = name.lower()
    if n.startswith("m_"):
        n = n[2:]
    if n.startswith("transb_"):
        n = n[7:]
    if ":" in n:
        n = n.split(":", 1)[0]
    return n


def read_glb(path):
    d = open(path, "rb").read()
    jlen, = struct.unpack("<I", d[12:16])
    js = json.loads(d[20:20 + jlen])
    bin_off = 20 + jlen
    blen, = struct.unpack("<I", d[bin_off:bin_off + 4])
    bindata = bytearray(d[bin_off + 8:bin_off + 8 + blen])
    return js, bindata


def write_glb(path, js, bindata):
    j = json.dumps(js, separators=(",", ":")).encode()
    j += b" " * ((-len(j)) % 4)
    b = bytes(bindata)
    b += b"\x00" * ((-len(b)) % 4)
    total = 12 + 8 + len(j) + 8 + len(b)
    with open(path, "wb") as f:
        f.write(struct.pack("<III", 0x46546C67, 2, total))
        f.write(struct.pack("<II", len(j), 0x4E4F534A))
        f.write(j)
        f.write(struct.pack("<II", len(b), 0x004E4942))
        f.write(b)


def acc_data(js, bindata, idx, want):
    acc = js["accessors"][idx]
    bv = js["bufferViews"][acc["bufferView"]]
    off = bv.get("byteOffset", 0) + acc.get("byteOffset", 0)
    n = acc["count"]
    if want == "pos":
        arr = np.frombuffer(bindata, dtype="<f4", count=n * 3,
                            offset=off).reshape(n, 3).astype(np.float64)
        return arr, off
    ct = acc["componentType"]
    dt = {5123: "<u2", 5125: "<u4", 5121: "<u1"}[ct]
    return np.frombuffer(bindata, dtype=dt, count=n, offset=off).astype(
        np.int64), off


def mesh_tris(js, bindata, mesh):
    """(positions, triangles) for a mesh's first primitive."""
    prim = mesh["primitives"][0]
    pos, _ = acc_data(js, bindata, prim["attributes"]["POSITION"], "pos")
    idx, _ = acc_data(js, bindata, prim["indices"], "idx")
    return pos, idx.reshape(-1, 3)


def interior_tris(tris):
    """Boolean mask: triangles with no boundary edge."""
    from collections import defaultdict
    ec = defaultdict(int)
    for t in tris:
        for a, b in ((t[0], t[1]), (t[1], t[2]), (t[2], t[0])):
            ec[(min(a, b), max(a, b))] += 1
    keep = np.ones(len(tris), dtype=bool)
    for i, t in enumerate(tris):
        for a, b in ((t[0], t[1]), (t[1], t[2]), (t[2], t[0])):
            if ec[(min(a, b), max(a, b))] == 1:
                keep[i] = False
                break
    return keep


def ray_hit_tri(orig, direction, a, b, c):
    """Möller-Trumbore ray/triangle, vectorized over tris.
    Returns t (distance along the ray) or inf where there is no hit.
    Double-sided: a hit counts from either side of the triangle."""
    e1 = b - a
    e2 = c - a
    pvec = np.cross(direction, e2)
    det = np.einsum("ij,ij->i", e1, pvec)
    t = np.full(len(a), np.inf)
    ok = np.abs(det) > 1e-12
    if not ok.any():
        return t
    inv = np.zeros(len(a))
    inv[ok] = 1.0 / det[ok]
    tvec = orig - a
    u = np.einsum("ij,ij->i", tvec, pvec) * inv
    qvec = np.cross(tvec, e1)
    v = (qvec @ direction) * inv
    tt = np.einsum("ij,ij->i", e2, qvec) * inv
    hit = ok & (u >= -1e-9) & (v >= -1e-9) & ((u + v) <= 1 + 1e-9) & \
        (tt > 1e-4)
    t[hit] = tt[hit]
    return t


def main():
    path = sys.argv[1]
    apply = "--apply" in sys.argv
    js, bindata = read_glb(path)
    meshes = js["meshes"]
    body_mesh = next(m for m in meshes if norm_mesh(m["name"]) == "body")
    body_prim = body_mesh["primitives"][0]
    body_pos, body_off = acc_data(
        js, bindata, body_prim["attributes"]["POSITION"], "pos")
    body_pos = body_pos.copy()
    body_nrm, _ = acc_data(js, bindata, body_prim["attributes"]["NORMAL"],
                           "pos")
    nl = np.linalg.norm(body_nrm, axis=1, keepdims=True)
    body_nrm = body_nrm / np.where(nl == 0, 1, nl)

    # Gather cover geometry: global vertex array + interior triangles.
    cover_pos_list, cover_tri_list = [], []
    cover_names = []
    tri_mesh = []   # mesh index per cover triangle
    voff = 0
    for mi, m in enumerate(meshes):
        nm = norm_mesh(m["name"])
        if nm == "body" or nm.startswith(NON_COVER):
            continue
        pos, tris = mesh_tris(js, bindata, m)
        keep = interior_tris(tris)
        cover_pos_list.append(pos)
        cover_tri_list.append(tris[keep] + voff)
        cover_names.append((m["name"], int(keep.sum()), len(tris)))
        tri_mesh.extend([mi] * int(keep.sum()))
        voff += len(pos)
    cover_pos = np.vstack(cover_pos_list)
    cover_tris = np.vstack(cover_tri_list)
    # triangle normals (unit)
    ta = cover_pos[cover_tris[:, 0]]
    tb = cover_pos[cover_tris[:, 1]]
    tc = cover_pos[cover_tris[:, 2]]
    # vertex -> adjacent triangle indices
    from collections import defaultdict
    vert_tris = defaultdict(list)
    for ti, t in enumerate(cover_tris):
        for v in t:
            vert_tris[int(v)].append(ti)

    tree = cKDTree(cover_pos)
    cand_idx = tree.query_ball_point(body_pos, r=NEAR_VERT)
    moved = []
    for vi, near in enumerate(cand_idx):
        if not near:
            continue
        tri_ids = set()
        for v in near[:8]:
            tri_ids.update(vert_tris.get(v, []))
        if not tri_ids:
            continue
        tids = np.array(sorted(tri_ids))
        # Inward ray: cloth behind the vertex within MAX_DIST = poke-through.
        ray_dir = -body_nrm[vi]
        t = ray_hit_tri(body_pos[vi], ray_dir,
                        ta[tids], tb[tids], tc[tids])
        j = int(np.argmin(t))
        if not np.isfinite(t[j]) or t[j] > MAX_DIST:
            continue
        hit_point = body_pos[vi] + ray_dir * t[j]
        new_p = hit_point + ray_dir * PUSH_IN
        moved.append((vi, body_pos[vi].copy(), new_p.copy(), float(t[j]),
                      meshes[tri_mesh[tids[j]]]["name"]))
        body_pos[vi] = new_p

    print("%s: %d body verts, %d cover tris (%d meshes)"
          % (os.path.basename(path), len(body_pos), len(cover_tris),
             len(cover_names)))
    print("  cover meshes: %s"
          % ", ".join("%s(%d/%d)" % c for c in cover_names))
    print("  poke-through verts found: %d" % len(moved))
    if moved:
        ys = [m[1][1] for m in moved]
        print("  Y range of moved verts: %.2f..%.2f" % (min(ys), max(ys)))
        print("  max move: %.1f mm"
              % (1000 * max(m[3] for m in moved)))
        from collections import Counter
        print("  by hit mesh: %s"
              % dict(Counter(m[4] for m in moved)))
        buckets = Counter(int(m[1][1] * 10) / 10 for m in moved)
        print("  by Y band: %s" % dict(sorted(buckets.items())))
        if apply:
            # write patched positions back into the bin chunk
            flat = body_pos.astype("<f4").tobytes()
            bindata[body_off:body_off + len(flat)] = flat
            acc = js["accessors"][
                body_mesh["primitives"][0]["attributes"]["POSITION"]]
            acc["min"] = [round(float(v), 6)
                          for v in body_pos.min(axis=0)]
            acc["max"] = [round(float(v), 6)
                          for v in body_pos.max(axis=0)]
            bak = path + ".bak"
            os.replace(path, bak)
            write_glb(path, js, bindata)
            print("  WROTE %s (backup %s)" % (path, bak))
        else:
            print("  dry run — no changes written (use --apply)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
