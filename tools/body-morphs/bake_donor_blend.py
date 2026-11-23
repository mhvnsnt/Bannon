#!/usr/bin/env python3
"""Donor-blend bake pipeline (PS-4b): turn the one-off Melissa build into a
BAKE STEP — any donor body -> Body_<Donor> morph target on the base body +
all body-worn meshes.

This generalizes tools/body-morphs/blend_bodies.py (the Melissa recipe):
it IMPORTS that module's recipe functions (load_glb, laplacian_smooth,
transfer_deltas, append_f32_array, ...) and adds the pipeline around them:

  * `check` — shared-topology + correspondence report for a pair, no output
    GLB. Auto-detects the body-mesh pair (M_Body/M_Tights combinations).
  * `bake`  — one pair -> blend GLB + JSON report (topology stats, per-mesh
    transfer stats, flipped-triangle counts at 0.5 / 1.0).
  * `batch` — a pairs JSON file -> many bakes, one summary report.

New vs blend_bodies.py (the generalization):
  1. Auto-detects the body mesh pair instead of requiring both names.
  2. APPEND-AWARE targets: blend_bodies.py overwrites mesh['weights'] with
     [weight], which corrupts a mesh that already carries a target. This
     script appends (weights + targetNames extended) and REFUSES to bake a
     target name that already exists on the mesh.
  3. Emits a machine-readable bake report (JSON) per blend.
  4. Batch mode for baking a whole donor set in one run.

The recipe itself is unchanged (see docs/2K26-DONOR-BLEND-BAKE.md):
shared-topology POSITION + NORMAL delta, 2 Laplacian smoothing passes,
nearest-body-vertex transfer with distance falloff + 4 mm clearance to
every non-head-group mesh, head group excluded, nails get no clearance.

Hard limit (by design, not a bug): the base and donor body meshes MUST
share topology (equal vertex counts + correspondence: mean < 100 mm,
median < 50 mm). When they don't, the bake REFUSES and the report says
why — there is no fallback that invents correspondence. See the doc for
what to do with mismatched pairs (re-topology / nearest-surface transfer
are follow-ups, not this step).

Usage:
  python3 bake_donor_blend.py check <base.glb> <donor.glb> [--report r.json]
  python3 bake_donor_blend.py bake <base.glb> <donor.glb> <out.glb>
      [--target-name Body_Donor] [--weight 0.5] [--smooth 2]
      [--clearance 4] [--bake-static baked.glb] [--report r.json]
      [--base-mesh M_Body] [--donor-mesh M_Body]
  python3 bake_donor_blend.py batch <pairs.json> [--out-dir .] [--report summary.json]

Pairs file format (batch):
  [{"base": "...", "donor": "...", "out": "...", "target_name": "Body_X",
    "weight": 0.5, "smooth": 2, "clearance_mm": 4, "bake_static": "..."},
   ...]

Part of the part-swap program (PS-4b). Build-time tool only: it writes
GLBs + reports, it never touches runtime code.
"""
import json
import os
import sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import blend_bodies as bb  # noqa: E402  (the Melissa recipe — reused, not copied)

# Body-mesh name candidates, tried in order when --base-mesh/--donor-mesh
# are not given. 2K26 in-game bodies are M_Body; some donor attires carry
# the body as M_Tights (Chyna). The pair is accepted only when the vertex
# counts match AND the correspondence gates pass (see check_pair).
BODY_CANDIDATES = ("M_Body", "M_Tights")

# Correspondence gates (same as blend_bodies.py — the proven thresholds).
MAX_MEAN_MM = 100.0
MAX_MEDIAN_MM = 50.0


def mesh_names(j):
    return [m["name"] for m in j.get("meshes", [])]


def mesh_vert_count(j, name):
    m = next((x for x in j["meshes"] if x["name"] == name), None)
    if m is None:
        return None
    prim = m["primitives"][0]
    return j["accessors"][prim["attributes"]["POSITION"]]["count"]


def find_body_pair(bj, dj):
    """Auto-detect the (base_mesh, donor_mesh) pair.

    Returns (base_mesh, donor_mesh, tried) where tried is a list of
    (base, donor, base_n, donor_n) for every candidate combination that
    existed in both files. The first combination with EQUAL vertex counts
    wins; correspondence is checked separately by check_pair.
    """
    tried = []
    for bm in BODY_CANDIDATES:
        bn = mesh_vert_count(bj, bm)
        if bn is None:
            continue
        for dm in BODY_CANDIDATES:
            dn = mesh_vert_count(dj, dm)
            if dn is None:
                continue
            tried.append((bm, dm, bn, dn))
            if bn == dn:
                return bm, dm, tried
    return None, None, tried


def load_mesh_arrays(j, bin_data, mesh_name):
    """(positions, normals-or-None, uvs-or-None, indices) for a mesh."""
    m, prim = bb.mesh_prim(j, mesh_name)
    pos = bb.acc_array(j, bin_data, prim["attributes"]["POSITION"]).astype(np.float32)
    nrm = None
    if "NORMAL" in prim["attributes"]:
        nrm = bb.acc_array(j, bin_data, prim["attributes"]["NORMAL"]).astype(np.float32)
    uv = None
    if "TEXCOORD_0" in prim["attributes"]:
        uv = bb.acc_array(j, bin_data, prim["attributes"]["TEXCOORD_0"]).astype(np.float32)
    idx = bb.acc_array(j, bin_data, prim["indices"]) if "indices" in prim else None
    return pos, nrm, uv, idx


def check_pair(base_path, donor_path, base_mesh=None, donor_mesh=None):
    """Shared-topology + correspondence report for a pair.

    Returns a dict with 'ok' (bool), 'reason' (str when not ok), the mesh
    names used, and the measured stats. Never raises on a mismatch — the
    report IS the result.
    """
    report = {"base": base_path, "donor": donor_path}
    bj, bbin = bb.load_glb(base_path)
    dj, dbin = bb.load_glb(donor_path)
    if base_mesh is None or donor_mesh is None:
        bm, dm, tried = find_body_pair(bj, dj)
        report["mesh_candidates_tried"] = [
            {"base_mesh": t[0], "donor_mesh": t[1], "base_verts": t[2], "donor_verts": t[3]}
            for t in tried
        ]
        if bm is None:
            report["ok"] = False
            report["reason"] = (
                "no body-mesh pair with equal vertex counts among "
                f"{BODY_CANDIDATES} (see mesh_candidates_tried)"
            )
            return report
        base_mesh, donor_mesh = bm, dm
    report["base_mesh"] = base_mesh
    report["donor_mesh"] = donor_mesh
    bpos, _, buv, bidx = load_mesh_arrays(bj, bbin, base_mesh)
    dpos, _, duv, didx = load_mesh_arrays(dj, dbin, donor_mesh)
    report["verts"] = int(bpos.shape[0])
    if bpos.shape != dpos.shape:
        report["ok"] = False
        report["reason"] = (
            f"vertex count mismatch: base {bpos.shape} donor {dpos.shape}"
        )
        return report
    dist = np.linalg.norm(bpos - dpos, axis=1)
    stats = {
        "mean_mm": float(dist.mean() * 1000),
        "median_mm": float(np.median(dist) * 1000),
        "max_mm": float(dist.max() * 1000),
        "p95_mm": float(np.percentile(dist, 95) * 1000),
        "frac_under_50mm": float((dist < 0.05).mean()),
        "frac_under_100mm": float((dist < 0.10).mean()),
    }
    report["correspondence"] = stats
    if buv is not None and duv is not None:
        duv_dist = np.linalg.norm(buv - duv, axis=1)
        stats["uv_identical_frac"] = float((duv_dist < 1e-6).mean())
        stats["uv_mean"] = float(duv_dist.mean())
    if bidx is not None and didx is not None and bidx.shape == didx.shape:
        bs = set(map(tuple, np.sort(bidx.reshape(-1, 3), axis=1)))
        ds = set(map(tuple, np.sort(didx.reshape(-1, 3), axis=1)))
        stats["shared_triangles_frac"] = float(len(bs & ds) / max(len(bs), 1))
        stats["triangles"] = int(len(bs))
    if stats["mean_mm"] >= MAX_MEAN_MM or stats["median_mm"] >= MAX_MEDIAN_MM:
        report["ok"] = False
        report["reason"] = (
            f"meshes do not correspond (mean {stats['mean_mm']:.1f}mm >= "
            f"{MAX_MEAN_MM} or median {stats['median_mm']:.1f}mm >= "
            f"{MAX_MEDIAN_MM}) — same vertex count, different body layout"
        )
        return report
    report["ok"] = True
    report["reason"] = "shared topology: equal counts + correspondence gates pass"
    return report


def count_flipped_triangles(pos, idx, delta, weight):
    """How many triangles flip (face normal reverses) at a morph weight.

    Compares per-triangle face normals at base vs base + weight*delta.
    A flipped triangle shades inside-out; the Melissa build carries 1.3%
    at 0.5 / 2.6% at 1.0, all hidden under the outfit — the count is a
    report signal, not a gate.
    """
    tris = idx.reshape(-1, 3)
    deformed = pos + weight * delta
    n0 = np.cross(pos[tris[:, 1]] - pos[tris[:, 0]], pos[tris[:, 2]] - pos[tris[:, 0]])
    n1 = np.cross(
        deformed[tris[:, 1]] - deformed[tris[:, 0]],
        deformed[tris[:, 2]] - deformed[tris[:, 0]],
    )
    dot = np.einsum("ij,ij->i", n0, n1)
    return int((dot < 0).sum()), int(len(tris))


def add_target_append_aware(mesh, prim, pos_acc, nrm_acc, target_name, weight):
    """Append a morph target to a mesh WITHOUT clobbering existing ones.

    blend_bodies.py sets mesh['weights'] = [weight], which is only correct
    for a first target. Here the weights list and targetNames grow with the
    target list, so a second donor blend can land on an already-blended GLB.
    Raises if the target name already exists on this mesh.
    """
    names = mesh.setdefault("extras", {}).setdefault("targetNames", [])
    if target_name in names:
        raise ValueError(
            f"target '{target_name}' already exists on mesh {mesh.get('name')}"
        )
    prim.setdefault("targets", []).append({"POSITION": pos_acc, "NORMAL": nrm_acc})
    names.append(target_name)
    weights = mesh.setdefault("weights", [])
    # Pad if a mesh somehow has targets but a short weights list.
    while len(weights) < len(prim["targets"]) - 1:
        weights.append(0.0)
    weights.append(weight)


def bake(base_path, donor_path, out_path, target_name, weight=0.5,
         smooth_passes=2, clearance_mm=4.0, bake_static_path=None,
         base_mesh=None, donor_mesh=None):
    """Bake one donor blend. Returns the bake report dict.

    Raises ValueError (with the check report attached as .report) when the
    pair fails the topology/correspondence check — the bake refuses rather
    than inventing correspondence. target_name=None derives Body_<Donor>
    from the donor filename.
    """
    if target_name is None:
        donor_stem = os.path.splitext(os.path.basename(donor_path))[0]
        target_name = "Body_" + "".join(
            w.capitalize() for w in donor_stem.replace("-", "_").split("_")
        )
    check = check_pair(base_path, donor_path, base_mesh, donor_mesh)
    if not check["ok"]:
        err = ValueError(f"refusing to bake: {check['reason']}")
        err.report = check
        raise err
    base_mesh = check["base_mesh"]
    donor_mesh = check["donor_mesh"]
    clearance = clearance_mm / 1000.0
    out_dir = os.path.dirname(os.path.abspath(out_path))
    os.makedirs(out_dir, exist_ok=True)
    if bake_static_path:
        os.makedirs(os.path.dirname(os.path.abspath(bake_static_path)), exist_ok=True)

    bj, bbin = bb.load_glb(base_path)
    dj, dbin = bb.load_glb(donor_path)
    bm, bprim = bb.mesh_prim(bj, base_mesh)
    dm, dprim = bb.mesh_prim(dj, donor_mesh)

    bpos = bb.acc_array(bj, bbin, bprim["attributes"]["POSITION"]).astype(np.float32)
    dpos = bb.acc_array(dj, dbin, dprim["attributes"]["POSITION"]).astype(np.float32)
    bidx = bb.acc_array(bj, bbin, bprim["indices"])
    bnorm = (
        bb.acc_array(bj, bbin, bprim["attributes"]["NORMAL"]).astype(np.float32)
        if "NORMAL" in bprim["attributes"]
        else bb.compute_normals(bpos, bidx)
    )
    # Donor STORED normals (same vertex grid — vertex i's stored normal is
    # the right target normal; computing from triangles inflates the delta).
    dnorm = (
        bb.acc_array(dj, dbin, dprim["attributes"]["NORMAL"]).astype(np.float32)
        if "NORMAL" in dprim["attributes"]
        else bb.compute_normals(dpos, bidx)
    )

    pos_delta = (dpos - bpos).astype(np.float32)
    nrm_delta = (dnorm - bnorm).astype(np.float32)
    raw_max = float(np.abs(pos_delta).max() * 1000)
    smooth_info = {"passes": smooth_passes, "raw_max_mm": raw_max}
    if smooth_passes > 0:
        raw = pos_delta.copy()
        pos_delta = bb.laplacian_smooth(pos_delta, bidx, passes=smooth_passes)
        nrm_delta = bb.laplacian_smooth(nrm_delta, bidx, passes=smooth_passes)
        smooth_info["max_change_mm"] = float(np.abs(pos_delta - raw).max() * 1000)
    smooth_info["smoothed_max_mm"] = float(np.abs(pos_delta).max() * 1000)

    # --- body target (append-aware) ---
    p_acc = bb.append_f32_array(bj, bbin, pos_delta)
    n_acc = bb.append_f32_array(bj, bbin, nrm_delta)
    add_target_append_aware(bm, bprim, p_acc, n_acc, target_name, weight)

    # --- outfit transfer (blend_bodies recipe, append-aware) ---
    from scipy.spatial import cKDTree

    tree = cKDTree(bpos)
    transfers = {}
    transfer_stats = []
    for m in bj["meshes"]:
        if m["name"] == base_mesh:
            continue
        if bb.excluded_mesh(m["name"]):
            transfer_stats.append({"mesh": m["name"], "action": "skip_head_group"})
            continue
        for pi, pr in enumerate(m["primitives"]):
            if "POSITION" not in pr["attributes"]:
                continue
            mpos = bb.acc_array(bj, bbin, pr["attributes"]["POSITION"]).astype(np.float32)
            mesh_clearance = 0.0 if "nail" in m["name"].lower() else clearance
            tpos, tnrm, mean_mm, frac_full = bb.transfer_deltas(
                tree, pos_delta, nrm_delta, bnorm, mpos, mesh_clearance
            )
            mx = float(np.abs(tpos).max())
            if mx < bb.MIN_DELTA:
                transfer_stats.append(
                    {"mesh": m["name"], "prim": pi, "action": "skip_no_delta"}
                )
                continue
            pa = bb.append_f32_array(bj, bbin, tpos)
            na = bb.append_f32_array(bj, bbin, tnrm)
            add_target_append_aware(m, pr, pa, na, target_name, weight)
            transfers.setdefault(m["name"], []).append((pi, tpos, tnrm))
            transfer_stats.append(
                {
                    "mesh": m["name"],
                    "prim": pi,
                    "action": "transfer",
                    "verts": int(mpos.shape[0]),
                    "mean_body_dist_mm": mean_mm,
                    "frac_full": frac_full,
                    "max_delta_mm": mx * 1000,
                    "clearance_mm": mesh_clearance * 1000,
                }
            )
    bb.write_glb(bj, bbin, out_path)

    # --- flipped-triangle counts on the body mesh ---
    flips = {}
    for w in (0.5, 1.0):
        n_flip, n_tri = count_flipped_triangles(bpos, bidx, pos_delta, w)
        flips[str(w)] = {
            "flipped": n_flip,
            "triangles": n_tri,
            "frac": n_flip / max(n_tri, 1),
        }

    report = {
        "base": base_path,
        "donor": donor_path,
        "out": out_path,
        "target_name": target_name,
        "default_weight": weight,
        "base_mesh": base_mesh,
        "donor_mesh": donor_mesh,
        "topology": check,
        "smoothing": smooth_info,
        "transfers": transfer_stats,
        "meshes_with_target": sorted(
            set([base_mesh] + [t["mesh"] for t in transfer_stats if t["action"] == "transfer"])
        ),
        "flipped_triangles_body": flips,
        "out_bytes": os.path.getsize(out_path),
    }

    if bake_static_path:
        bj2, bbin2 = bb.load_glb(base_path)
        bm2, bp2 = bb.mesh_prim(bj2, base_mesh)
        baked_pos = (bpos + weight * pos_delta).astype(np.float32)
        bb.overwrite_attr(bj2, bbin2, bp2, "POSITION", baked_pos)
        bb.overwrite_attr(bj2, bbin2, bp2, "NORMAL", bb.compute_normals(baked_pos, bidx))
        for mname, plist in transfers.items():
            m2 = next(x for x in bj2["meshes"] if x["name"] == mname)
            for pi, tpos, _tnrm in plist:
                pr2 = m2["primitives"][pi]
                mpos = bb.acc_array(bj2, bbin2, pr2["attributes"]["POSITION"]).astype(np.float32)
                midx = bb.acc_array(bj2, bbin2, pr2["indices"])
                b2pos = (mpos + weight * tpos).astype(np.float32)
                bb.overwrite_attr(bj2, bbin2, pr2, "POSITION", b2pos)
                bb.overwrite_attr(bj2, bbin2, pr2, "NORMAL", bb.compute_normals(b2pos, midx))
        bb.write_glb(bj2, bbin2, bake_static_path)
        report["bake_static"] = bake_static_path
        report["bake_static_bytes"] = os.path.getsize(bake_static_path)
    return report


def main():
    argv = sys.argv[1:]
    if not argv or argv[0] in ("-h", "--help"):
        print(__doc__)
        return 2
    cmd = argv[0]
    rest = argv[1:]

    if cmd == "check":
        if len(rest) < 2:
            print("usage: bake_donor_blend.py check <base.glb> <donor.glb> [--report r.json]")
            return 2
        base_mesh = donor_mesh = None
        report_path = None
        i = 2
        while i < len(rest):
            if rest[i] == "--base-mesh":
                base_mesh = rest[i + 1]; i += 2
            elif rest[i] == "--donor-mesh":
                donor_mesh = rest[i + 1]; i += 2
            elif rest[i] == "--report":
                report_path = rest[i + 1]; i += 2
            else:
                i += 1
        report = check_pair(rest[0], rest[1], base_mesh, donor_mesh)
        print(json.dumps(report, indent=2))
        if report_path:
            with open(report_path, "w") as f:
                json.dump(report, f, indent=2)
        return 0 if report["ok"] else 1

    if cmd == "bake":
        if len(rest) < 3:
            print("usage: bake_donor_blend.py bake <base.glb> <donor.glb> <out.glb> [options]")
            return 2
        base_path, donor_path, out_path = rest[:3]
        target_name = None
        weight = 0.5
        smooth_passes = 2
        clearance_mm = 4.0
        bake_static_path = None
        report_path = None
        base_mesh = donor_mesh = None
        i = 3
        while i < len(rest):
            if rest[i] == "--target-name":
                target_name = rest[i + 1]; i += 2
            elif rest[i] == "--weight":
                weight = float(rest[i + 1]); i += 2
            elif rest[i] == "--smooth":
                smooth_passes = int(rest[i + 1]); i += 2
            elif rest[i] == "--clearance":
                clearance_mm = float(rest[i + 1]); i += 2
            elif rest[i] == "--bake-static":
                bake_static_path = rest[i + 1]; i += 2
            elif rest[i] == "--report":
                report_path = rest[i + 1]; i += 2
            elif rest[i] == "--base-mesh":
                base_mesh = rest[i + 1]; i += 2
            elif rest[i] == "--donor-mesh":
                donor_mesh = rest[i + 1]; i += 2
            else:
                i += 1
        if target_name is None:
            donor_stem = os.path.splitext(os.path.basename(donor_path))[0]
            target_name = "Body_" + "".join(
                w.capitalize() for w in donor_stem.replace("-", "_").split("_")
            )
        try:
            report = bake(
                base_path, donor_path, out_path, target_name, weight,
                smooth_passes, clearance_mm, bake_static_path,
                base_mesh, donor_mesh,
            )
        except ValueError as e:
            print(f"BAKE REFUSED: {e}")
            if hasattr(e, "report") and report_path:
                with open(report_path, "w") as f:
                    json.dump(e.report, f, indent=2)
            return 1
        print(f"baked {out_path} ({report['out_bytes']} bytes)")
        print(f"target '{target_name}' on {len(report['meshes_with_target'])} meshes: "
              + ", ".join(report["meshes_with_target"]))
        print(f"flips at 0.5: {report['flipped_triangles_body']['0.5']['flipped']} / "
              f"{report['flipped_triangles_body']['0.5']['triangles']}; "
              f"at 1.0: {report['flipped_triangles_body']['1.0']['flipped']} / "
              f"{report['flipped_triangles_body']['1.0']['triangles']}")
        if report_path:
            with open(report_path, "w") as f:
                json.dump(report, f, indent=2)
            print(f"report: {report_path}")
        return 0

    if cmd == "batch":
        if len(rest) < 1:
            print("usage: bake_donor_blend.py batch <pairs.json> [--out-dir .] [--report summary.json]")
            return 2
        pairs_path = rest[0]
        out_dir = "."
        report_path = None
        i = 1
        while i < len(rest):
            if rest[i] == "--out-dir":
                out_dir = rest[i + 1]; i += 2
            elif rest[i] == "--report":
                report_path = rest[i + 1]; i += 2
            else:
                i += 1
        with open(pairs_path) as f:
            pairs = json.load(f)
        os.makedirs(out_dir, exist_ok=True)
        summary = {"pairs_file": pairs_path, "results": []}
        for pair in pairs:
            out_path = pair["out"]
            if not os.path.isabs(out_path):
                out_path = os.path.join(out_dir, out_path)
            print(f"== {pair['base']} + {pair['donor']} -> {out_path}")
            try:
                report = bake(
                    pair["base"], pair["donor"], out_path,
                    pair.get("target_name") or None,
                    pair.get("weight", 0.5),
                    pair.get("smooth", 2),
                    pair.get("clearance_mm", 4.0),
                    pair.get("bake_static"),
                    pair.get("base_mesh"),
                    pair.get("donor_mesh"),
                )
                summary["results"].append({"pair": pair, "ok": True, "report": report})
            except ValueError as e:
                summary["results"].append(
                    {"pair": pair, "ok": False, "reason": str(e),
                     "report": getattr(e, "report", None)}
                )
                print(f"   REFUSED: {e}")
        n_ok = sum(1 for r in summary["results"] if r["ok"])
        print(f"batch done: {n_ok}/{len(pairs)} baked")
        if report_path:
            with open(report_path, "w") as f:
                json.dump(summary, f, indent=2)
            print(f"summary: {report_path}")
        return 0 if n_ok == len(pairs) else 1

    print(f"unknown subcommand: {cmd} (check | bake | batch)")
    return 2


if __name__ == "__main__":
    sys.exit(main())
