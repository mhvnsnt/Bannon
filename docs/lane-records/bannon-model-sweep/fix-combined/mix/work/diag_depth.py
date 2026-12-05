#!/usr/bin/env python3
"""scan_poke.py — bulk poke-through scanner for shipped Bannon GLBs.

Adapted from bannon-era-fix/chain_tools/diag_skin_exposed_ray.py (ray test
along the posed skin normal vs the posed garment mesh, 2K26 idle pose,
rest-relative skinning). Generalizations for the bulk scan:

  - auto-classifies skin vs garment prims by mesh/material NAME
    (2K26 M_Body/M_*; YOBJ subNN_yCS_skin / subNN_yCS_gear; KoC2
    single-body meshes have no separate garments -> SKIP)
  - tests BOTH front (z>0.05) and back (z<-0.05) surfaces, centreline
    skipped (|x|<=0.03), exactly as the original's front rule
  - poses with BOTH influence sets when JOINTS_1 exists (the original
    used set 0 only; YOBJ merged GLBs carry real weight in set 1)
  - TWO-SIDED ray test (the fix for the v1 false-positive flood):
    a skin vert is EXPOSED only if it has NO garment hit along its
    +normal within 50 mm AND a garment hit along its -normal within
    30 mm (the garment is right behind the skin — the skin pushed
    through it). Bare skin near a garment (ankle above the shoe line,
    chest above the tights waistband) fails the +normal test too but
    has no garment behind it, so the one-sided test false-flagged
    hundreds of bare verts per file (fixed JEAN: 875). The -normal
    window (30 mm) covers STANDOFF cases (JEAN's knee patches sat
    16 mm off the skin) while staying far short of the opposite side
    of any body part the ray could cross.
  - Y-SPAN constraint on the -normal hit (v3 — VACUOUS for YOBJ, kept
    as documentation): the garment mesh the -normal ray hits must SPAN
    the skin vert's Y. It filtered NOTHING (n_boundary 0 on all pilot
    files) because YOBJ gear prims are MATERIAL groups, not garment
    pieces — one prim spans the whole body. Superseded by the
    surrounding test below.
  - SURROUNDING test (v4 — the fix for the boundary flood): a
    candidate exposed vert (no +normal hit, -normal hit within
    30 mm) is a TRUE poke-through only if the garment surface
    SURROUNDS it in the tangent plane — i.e. garment verts within
    40 mm of the vert, projected onto the plane perpendicular to the
    skin normal, span the vert on more than one side (max angular gap
    between adjacent projected directions < 180 degrees). A bare
    torso vert above the pants waistband has all nearby garment verts
    on ONE side (below); a bare foot vert has them all above (at the
    ankle); a poking-through knee vert has the tights surface all
    around it. The midriff gap (shirt above, pants below) spans only
    the vertical axis — max gap exactly 180 degrees — so it reads as
    bare, correctly.
  - per-chunk tri restriction: each 100-vert chunk ray-tests only
    the garment tris within 120 mm of THOSE verts (not the global
    union), which cuts the ray test 10-50x on big garments
  - pre-filters with scipy cKDTree: only skin verts within 25 mm of a
    garment vert are ray-tested; only garment tris within 120 mm of a
    tested vert are ray-cast (a covering tri is <=50 mm away by the
    max-dist rule; 120 mm covers even 91 mm coarse facets)
  - uses the skinned NORMAL accessor (rotation part of the skinning
    matrices) instead of recomputing geometric normals — the #457
    report verified they agree (mean dot 0.993) and np.add.at is
    10-50x slower
  - region labels by posed Y (knee/thigh/hip/torso/shoulder/foot/head)
  - STANDOFF (>8 mm mean nearest garment distance -> tighten) vs
    CHORD (<=8 mm -> inflate) diagnosis, as in the original

Usage:
  scan_poke.py <glb> [--pose PATH]            single file, prints JSON
  scan_poke.py --targets targets.jsonl --out results.jsonl [--pose PATH]
Exit: 0 always in batch mode (per-file status is in the JSON).
"""
import argparse
import json
import os
import struct
import sys

import numpy as np

try:
    from scipy.spatial import cKDTree
except ImportError:
    cKDTree = None

POSE_DEFAULT = os.path.expanduser(
    "~/workspace/bannon-newer-models-landing/conv-ws3/idle_pose_2k26.json")

_COMP_DTYPES = {5120: np.int8, 5121: np.uint8, 5122: np.int16,
                5123: np.uint16, 5125: np.uint32, 5126: np.float32}
_COMP_N = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4, "MAT4": 16}

# mesh-name suffixes that are NOT garments (2K26 M_* naming)
M_EXCLUDE = {"body", "head", "hair", "eye", "eyes", "teeth", "tongue",
             "mouthbag", "eyebrow", "eyelash", "transb_eyeshadow",
             "eyeshadow"}
GARMENT_HINTS = ("gear", "tights", "shirt", "jacket", "pants", "shorts",
                 "trunks", "coat", "skirt", "dress", "vest", "kneepad",
                 "shoes", "boots", "gloves", "wrist", "combinations",
                 "leggings", "mask", "hood", "acce", "belt", "scarf")
SKIN_HINTS = ("skin", "m_body")


def read_glb(path):
    raw = open(path, "rb").read()
    jlen = struct.unpack("<I", raw[12:16])[0]
    js = json.loads(raw[20:20 + jlen])
    off = 20 + jlen
    blen = struct.unpack("<I", raw[off:off + 4])[0]
    blob = raw[off + 8:off + 8 + blen]
    return js, blob


def acc_data(js, blob, idx):
    a = js["accessors"][idx]
    bv = js["bufferViews"][a["bufferView"]]
    o = bv.get("byteOffset", 0) + a.get("byteOffset", 0)
    dt = _COMP_DTYPES[a["componentType"]]
    n = _COMP_N[a["type"]]
    stride = bv.get("byteStride")
    if stride is None or stride == np.dtype(dt).itemsize * n:
        return np.frombuffer(blob, dtype=dt, count=a["count"] * n,
                             offset=o).reshape(-1, n).copy()
    raw = np.frombuffer(blob, dtype=np.uint8, offset=o,
                        count=stride * a["count"]).reshape(a["count"], stride)
    return (raw[:, :np.dtype(dt).itemsize * n].copy().view(dt)
            .reshape(a["count"], n))


def quat_mat(q):
    x, y, z, w = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
        [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
        [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]])


def quat_mat_wxyz(q):
    w, x, y, z = q
    return np.array([
        [1 - 2 * (y * y + z * z), 2 * (x * y - w * z), 2 * (x * z + w * y)],
        [2 * (x * y + w * z), 1 - 2 * (x * x + z * z), 2 * (y * z - w * x)],
        [2 * (x * z - w * y), 2 * (y * z + w * x), 1 - 2 * (x * x + y * y)]])


def node_local(n):
    m = np.eye(4)
    if "matrix" in n:
        return np.array(n["matrix"], dtype=np.float64).reshape(4, 4).T
    t = n.get("translation", [0, 0, 0])
    r = n.get("rotation", [0, 0, 0, 1])
    s = n.get("scale", [1, 1, 1])
    m[:3, :3] = quat_mat(r) * np.array(s)
    m[:3, 3] = t
    return m


def classify(mesh_name, mat_name):
    """-> 'skin' | 'garment' | None"""
    mn = (mesh_name or "").lower()
    mt = (mat_name or "").lower()
    if "trans" in mn or "trans" in mt:
        return None  # transparent overlays are neither
    if "hair" in mn or "hair" in mt or "eye" in mn or "eye" in mt:
        return None
    if any(h in mn or h in mt for h in SKIN_HINTS):
        return "skin"
    if any(h in mn or h in mt for h in GARMENT_HINTS):
        return "garment"
    if mn.startswith("m_"):
        suffix = mn[2:]
        if suffix in M_EXCLUDE:
            return "skin" if suffix in ("body", "head") else None
        return "garment"  # any other M_* part is worn, not skin
    if mn.endswith("_skin"):
        return "skin"
    if mn.endswith("_gear"):
        return "garment"
    return None


def posed_normals(pos, tris):
    nrm = np.zeros_like(pos)
    a, b, c = pos[tris[:, 0]], pos[tris[:, 1]], pos[tris[:, 2]]
    fn = np.cross(b - a, c - a)
    np.add.at(nrm, tris[:, 0], fn)
    np.add.at(nrm, tris[:, 1], fn)
    np.add.at(nrm, tris[:, 2], fn)
    ln = np.linalg.norm(nrm, axis=1, keepdims=True)
    return nrm / np.where(ln > 0, ln, 1)


def region(y):
    if y < 0.30:
        return "foot"
    if y < 0.60:
        return "knee"
    if y < 0.90:
        return "thigh"
    if y < 1.10:
        return "hip"
    if y < 1.50:
        return "torso"
    if y < 1.70:
        return "shoulder"
    return "head"


def scan(path, pose):
    js, blob = read_glb(path)
    # meshopt?
    for bv in js.get("bufferViews", []):
        if "EXT_meshopt_compression" in bv.get("extensions", {}):
            return {"status": "SKIP", "reason": "meshopt (use decomp copy)"}
    if not js.get("skins"):
        return {"status": "SKIP", "reason": "unrigged (no skins)"}
    mats = [m.get("name") for m in js.get("materials", [])]
    nodes = js["nodes"]
    name_of = {i: n.get("name") for i, n in enumerate(nodes)}
    skin = js["skins"][0]
    joints = skin["joints"]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    rest_local = {i: node_local(nodes[i]) for i in range(len(nodes))}
    pose_R = {}
    for name, b in pose["bones"].items():
        q = b["q"][0] if isinstance(b["q"][0], list) else b["q"]
        pose_R[name] = quat_mat_wxyz(np.array(q, dtype=np.float64))
    W_rest, W_posed = {}, {}
    order = []
    stack = [i for i in range(len(nodes)) if i not in parent]
    while stack:
        n = stack.pop()
        order.append(n)
        stack.extend(nodes[n].get("children", []))
    for n in order:
        M = rest_local[n].copy()
        p = parent.get(n)
        W_rest[n] = (W_rest[p] @ M) if p is not None and p in W_rest else M
        Mp = M.copy()
        nm = name_of[n]
        if nm in pose_R:
            Mp[:3, :3] = Mp[:3, :3] @ pose_R[nm]
        W_posed[n] = (W_posed[p] @ Mp) if p is not None and p in W_posed else Mp
    S = np.zeros((len(joints), 4, 4))
    for k, jn in enumerate(joints):
        S[k] = W_posed[jn] @ np.linalg.inv(W_rest[jn])

    def skin_prim_n(p):
        """Pose POSITION + NORMAL (rotation part of the same skinning
        matrices; the #457 report verified skinned NORMALS agree with
        geometric normals, mean dot 0.993 — and this avoids the
        np.add.at bottleneck of posed_normals)."""
        at = p["attributes"]
        pos = acc_data(js, blob, at["POSITION"]).astype(np.float64)
        nrm = None
        if "NORMAL" in at:
            nrm = acc_data(js, blob, at["NORMAL"]).astype(np.float64)
        J0 = acc_data(js, blob, at["JOINTS_0"])
        W0 = acc_data(js, blob, at["WEIGHTS_0"]).astype(np.float64)
        # normalized integer weights (e.g. uint8) read as raw 0-255:
        # rescale so sums are ~1 (else the pose is wildly wrong)
        a0 = js["accessors"][at["WEIGHTS_0"]]
        if a0.get("normalized") and a0["componentType"] == 5121:
            W0 = W0 / 255.0
        v4 = np.concatenate([pos, np.ones((len(pos), 1))], axis=1)
        out = np.zeros((len(pos), 3))
        nout = np.zeros((len(pos), 3)) if nrm is not None else None
        sets = [(J0, W0)]
        if "JOINTS_1" in at and "WEIGHTS_1" in at:
            J1 = acc_data(js, blob, at["JOINTS_1"])
            W1 = acc_data(js, blob, at["WEIGHTS_1"]).astype(np.float64)
            a1 = js["accessors"][at["WEIGHTS_1"]]
            if a1.get("normalized") and a1["componentType"] == 5121:
                W1 = W1 / 255.0
            sets.append((J1, W1))
        for J, W in sets:
            for c in range(4):
                w = W[:, c]
                mm = S[J[:, c]]
                out += w[:, None] * (v4[:, None, :] @ mm.transpose(0, 2, 1))[:, 0, :3]
                if nout is not None:
                    R = mm[:, :3, :3]
                    nout += w[:, None] * np.einsum(
                        "nij,nj->ni", R, nrm)
        if nout is not None:
            ln = np.linalg.norm(nout, axis=1, keepdims=True)
            nout = nout / np.where(ln > 0, ln, 1)
        return out, nout

    def prim_tris(p):
        return (acc_data(js, blob, p["indices"]).astype(np.int64)
                .ravel().reshape(-1, 3))

    skin_pos, skin_nrm = [], []
    gar_pos, gar_tris, gar_names = [], [], []
    gar_tri_prim = []  # prim index per pooled garment tri
    gar_prim_span = []  # (ylo, yhi) posed span per garment prim
    gar_offset = 0
    skin_meshes, gar_meshes = set(), set()
    for m in js["meshes"]:
        for p in m["primitives"]:
            if "JOINTS_0" not in p["attributes"]:
                continue  # unskinned prim (static prop) — not poseable
            mi = p.get("material")
            mn = mats[mi] if mi is not None and mi < len(mats) else None
            cls = classify(m.get("name"), mn)
            if cls == "skin":
                sp, sn = skin_prim_n(p)
                if sn is None:
                    sn = posed_normals(sp, prim_tris(p))
                skin_pos.append(sp)
                skin_nrm.append(sn)
                skin_meshes.add(m.get("name"))
            elif cls == "garment":
                gp, _ = skin_prim_n(p)
                gt = prim_tris(p) + gar_offset
                gar_pos.append(gp)
                gar_tris.append(gt)
                gar_names.extend([m.get("name")] * len(gp))
                prim_idx = len(gar_prim_span)
                gar_tri_prim.extend([prim_idx] * len(gt))
                gar_prim_span.append((float(gp[:, 1].min()),
                                      float(gp[:, 1].max())))
                gar_offset += len(gp)
                gar_meshes.add(m.get("name"))
    if not skin_pos:
        return {"status": "SKIP", "reason": "no skin prims classified"}
    if not gar_pos:
        return {"status": "SKIP",
                "reason": "no garment prims (single-body/fused or bare)"}
    skin_idle = np.vstack(skin_pos)
    skin_nrm = np.vstack(skin_nrm)
    gar_idle = np.vstack(gar_pos)
    gar_tris = np.vstack(gar_tris)
    gar_names = np.array(gar_names, dtype=object)
    gar_tri_prim = np.array(gar_tri_prim, dtype=np.int64)
    gar_prim_span = np.array(gar_prim_span, dtype=np.float64)

    # pre-filter: skin verts within 25 mm of a garment vert (a poking
    # vert sits AT the garment surface; 25 mm covers STANDOFF cases
    # like JEAN's 16 mm knee patches with margin)
    if cKDTree is None:
        return {"status": "ERROR", "reason": "scipy not available"}
    tree = cKDTree(gar_idle)
    dmin, nearest_gi = tree.query(skin_idle, k=1, workers=1)
    near = dmin <= 0.025
    # front/back surface + centreline skip (diag_skin_exposed_ray rules)
    surf = (np.abs(skin_idle[:, 2]) > 0.05) & (np.abs(skin_idle[:, 0]) > 0.03)
    sel = near & surf
    sv = skin_idle[sel]
    nv = skin_nrm[sel]
    sv_dmin = dmin[sel]
    sv_gar = gar_names[nearest_gi[sel]]
    if len(sv) == 0:
        return {"status": "OK", "n_skin": int(len(skin_idle)),
                "n_garment_verts": int(len(gar_idle)),
                "n_tested": 0, "n_exposed": 0,
                "skin_meshes": sorted(skin_meshes),
                "garment_meshes": sorted(gar_meshes)}
    # garment tri centroids (for the per-chunk tri restriction)
    cents = (gar_idle[gar_tris[:, 0]] + gar_idle[gar_tris[:, 1]]
             + gar_idle[gar_tris[:, 2]]) / 3.0
    ctree = cKDTree(cents)
    EPS = 1e-9
    MAXD = 0.05    # +normal: garment must be within 50 mm to cover
    BACKD = 0.030  # -normal: garment within 30 mm behind = poked through
    SPAN_MARGIN = 0.002  # -normal hit's prim must span the vert's Y
    hit_front = np.zeros(len(sv), dtype=bool)
    # nearest -normal hit per vert: distance (inf = none) + prim index
    back_dist = np.full(len(sv), np.inf)
    back_prim = np.full(len(sv), -1, dtype=np.int64)
    for i in range(0, len(sv), 100):
        org = sv[i:i + 100] + nv[i:i + 100] * 0.001
        d = nv[i:i + 100]
        # only the garment tris within 120 mm of THESE verts
        idx_lists = ctree.query_ball_point(sv[i:i + 100], r=0.12,
                                           workers=1)
        tri_idx = np.unique(np.concatenate(
            [np.asarray(ix, dtype=np.int64) for ix in idx_lists if len(ix)])) \
            if any(len(ix) for ix in idx_lists) else np.array([], dtype=np.int64)
        if len(tri_idx) == 0:
            continue
        T = gar_tris[tri_idx]
        Tprim = gar_tri_prim[tri_idx]
        A = gar_idle[T[:, 0]]
        B = gar_idle[T[:, 1]]
        C = gar_idle[T[:, 2]]
        chf = np.zeros(len(org), dtype=bool)
        chb_d = np.full(len(org), np.inf)
        chb_p = np.full(len(org), -1, dtype=np.int64)
        for s in range(0, len(A), 256):
            a, b, c = A[s:s + 256], B[s:s + 256], C[s:s + 256]
            e1, e2 = b - a, c - a
            pvec = np.cross(d[:, None, :], e2[None, :, :])
            det = np.einsum("nkj,nkj->nk", e1[None, :, :], pvec)
            ok = np.abs(det) > EPS
            inv = np.where(ok, 1.0 / np.where(ok, det, 1), 0)
            tvec = org[:, None, :] - a[None, :, :]
            u = np.einsum("nkj,nkj->nk", tvec, pvec) * inv
            qvec = np.cross(tvec, e1[None, :, :])
            v = np.einsum("nkj,nkj->nk", d[:, None, :], qvec) * inv
            t = np.einsum("nkj,nkj->nk", e2[None, :, :], qvec) * inv
            bary = ok & (u >= 0) & (v >= 0) & (u + v <= 1)
            # +normal: t in (0, 50 mm] -> covered
            chf |= (bary & (t > 0) & (t <= MAXD)).any(axis=1)
            # -normal: nearest hit with t in [-30 mm, 0)
            back_t = np.where(bary & (t < 0) & (t >= -BACKD), -t, np.inf)
            j = back_t.argmin(axis=1)
            vals = back_t[np.arange(len(org)), j]
            better = vals < chb_d
            chb_d = np.where(better, vals, chb_d)
            chb_p = np.where(better, Tprim[s + j], chb_p)
        hit_front[i:i + 100] = chf
        back_dist[i:i + 100] = chb_d
        back_prim[i:i + 100] = chb_p
    # EXPOSED = no cover in front AND garment right behind AND the
    # garment surface SURROUNDS the vert in the tangent plane (else
    # it is bare skin next to a garment boundary, not skin through a
    # garment — see the module docstring).
    hit_back = np.isfinite(back_dist)
    cand = (~hit_front) & hit_back
    exposed = np.zeros(len(sv), dtype=bool)
    n_boundary = 0
    if cand.any():
        ci = np.where(cand)[0]
        # garment verts within 40 mm of each candidate
        near_lists = tree.query_ball_point(sv[ci], r=0.040, workers=1)
        for k, vi in enumerate(ci):
            nbrs = near_lists[k]
            if len(nbrs) < 3:
                n_boundary += 1
                continue
            offs = gar_idle[np.asarray(nbrs)] - sv[vi]
            nrm = nv[vi]
            # tangent basis perpendicular to the skin normal
            a = np.array([1.0, 0.0, 0.0]) if abs(nrm[0]) < 0.9 \
                else np.array([0.0, 1.0, 0.0])
            t1 = np.cross(nrm, a)
            t1 /= np.linalg.norm(t1)
            t2 = np.cross(nrm, t1)
            u = offs @ t1
            v = offs @ t2
            r = np.hypot(u, v)
            keep = r > 1e-6
            if keep.sum() < 3:
                n_boundary += 1
                continue
            ang = np.sort(np.arctan2(v[keep], u[keep]))
            gaps = np.diff(np.concatenate([ang, ang[:1] + 2 * np.pi]))
            if gaps.max() < np.pi:
                exposed[vi] = True  # garment surrounds the vert
            else:
                n_boundary += 1  # garment all on one side: boundary
    n_exp = int(exposed.sum())
    if n_exp and os.environ.get("DUMP_EXPOSED"):
        ev_idx = np.where(exposed)[0]
        dump = [{"x": float(sv[i][0]), "y": float(sv[i][1]), "z": float(sv[i][2]),
                 "depth_mm": float(back_dist[i] * 1000.0),
                 "region": region(float(sv[i][1]))} for i in ev_idx]
        with open(os.environ["DUMP_EXPOSED"], "w") as f:
            json.dump(dump, f)
        print(f"dumped {len(dump)} exposed verts", file=sys.stderr)
    res = {"status": "EXPOSED" if n_exp else "OK",
           "n_skin": int(len(skin_idle)),
           "n_garment_verts": int(len(gar_idle)),
           "n_tested": int(len(sv)), "n_exposed": n_exp,
           "n_covered": int(hit_front.sum()),
           "n_bare": int(((~hit_front) & (~hit_back)).sum()),
           "n_boundary": int(n_boundary),
           "skin_meshes": sorted(skin_meshes),
           "garment_meshes": sorted(gar_meshes)}
    if n_exp:
        ev = sv[exposed]
        ev_d = sv_dmin[exposed]
        ev_g = sv_gar[exposed]
        regs = {}
        for y in ev[:, 1]:
            r = region(float(y))
            regs[r] = regs.get(r, 0) + 1
        from collections import Counter
        top_gar = Counter(ev_g.tolist()).most_common(3)
        mean_d = float(ev_d.mean())
        res.update({
            "regions": regs,
            "y_range": [round(float(ev[:, 1].min()), 2),
                        round(float(ev[:, 1].max()), 2)],
            "x_range": [round(float(ev[:, 0].min()), 2),
                        round(float(ev[:, 0].max()), 2)],
            "z_range": [round(float(ev[:, 2].min()), 2),
                        round(float(ev[:, 2].max()), 2)],
            "mean_garment_dist_mm": round(mean_d * 1000, 1),
            "diagnosis": ("STANDOFF (tighten)" if mean_d > 0.008
                          else "CHORD (inflate)"),
            "worst_garments": [[g, int(n)] for g, n in top_gar],
        })
    return res


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("glb", nargs="?")
    ap.add_argument("--targets")
    ap.add_argument("--out")
    ap.add_argument("--pose", default=POSE_DEFAULT)
    args = ap.parse_args()
    pose = json.load(open(args.pose))
    if args.targets:
        out = open(args.out, "w")
        n = 0
        for line in open(args.targets):
            line = line.strip()
            if not line:
                continue
            t = json.loads(line)
            try:
                r = scan(t["local"], pose)
            except Exception as e:
                r = {"status": "ERROR", "reason": f"{type(e).__name__}: {e}"}
            r["local"] = t["local"]
            r["shipped"] = t["shipped"]
            out.write(json.dumps(r) + "\n")
            out.flush()
            n += 1
            if n % 25 == 0:
                print(f"scanned {n}", flush=True)
        print(f"done: {n} files -> {args.out}")
    else:
        r = scan(args.glb, pose)
        r["local"] = args.glb
        print(json.dumps(r, indent=1))


if __name__ == "__main__":
    main()
