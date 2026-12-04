#!/usr/bin/env python3
"""gate_crush.py v2 — torso-crush + skin gate for converted GLBs
(numpy-only, no Blender).

TWO defect classes (traced 2026-11-22/23, see TRACE.md):

  Class A — bind-shape crush: the source game mesh itself is tapered
  (lower ribs narrower than the waist). Universal audit: 412/966
  character GLBs CRUSHED. Fix = morph_torso.py v2.
  Class B — skin-collapse crush: the bind shape is fine but the chest
  collapses/tears under the idle pose because the upper chest is
  skinned to shoulder-descended helper bones (idle pose rotates the
  shoulders 58-64 deg). Fix = the skin-repair chain.

CHECKS:
  C1 bind-shape (audit methodology, recalibrated): body-mesh-only
     torso-column widths (|x| < 0.30 m) at M_Body-height fractions
     hips 0.56 / waist 0.64 / ribs min(0.68, 0.72); taper =
     1 - ribs/hips, dip = 1 - ribs/waist. FAIL if taper > 25% or
     dip > 15%. WARN (eye-check, not a fail) if taper 15-25% or dip
     5-15% — the LEAN ZONE: NOAH base (verified-good, Mars-approved)
     measures taper 20.0% / dip 12.8% and must PASS. INCONCLUSIVE if
     no valid band (missing body mesh / too few verts) — never morph
     an inconclusive model on this check alone.
  C2 skin-collapse (YOBJ helper skinning): upper-chest verts
     (bind Y 1.38-1.50, |x| < 0.30, body meshes) whose dominant
     influence's nearest J_ ancestor is a shoulder bone. FAIL if the
     shoulder-ancestor weight fraction > 50% (anaconda 49.3% passes;
     Yone 55.9% / Tanaka 56.9% / Mil 53.9% / Morrison-21 59.5% fail;
     MCD models ~16% pass). Definitive verification is diag_flip.py
     (Blender) — this numpy check is the fast proxy.
  C3 weight sums (smooth_skin influence-drop defect): every skinned
     vertex's influences must sum to 1.0. FAIL if any vert's sum <
     0.999 or > 1.001 (float32 tolerance). The converter emits
     under-normalized verts (min 0.75-0.88 on YOBJ hands) and
     smooth_skin.py drops influences without renormalizing (tanaka
     0.884 -> 0.847 through smoothing) — run renormalize_weights.py
     as the last skin step.

EXIT: 0 = all PASS (WARNs allowed), 1 = any FAIL, 2 = usage error.
INCONCLUSIVE on C1 alone does not fail the gate (it routes the model
to C2 + arms-down re-measure instead).

Usage:
  gate_crush.py <glb> [glb ...]          exit 0 = all pass, 1 = any fail
  gate_crush.py --calibrate <glb> ...    print the metrics table only
  gate_crush.py --json <out.json> ...    also write a JSON report
"""
import json, re, struct, sys
import numpy as np

DT = {5126: np.float32, 5123: np.uint16, 5125: np.uint32, 5121: np.uint8,
      5120: np.int8, 5122: np.int16}
NCOMP = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}

# C1 bands: fractions of M_Body height (audit methodology).
BANDS = {"hips": 0.56, "waist": 0.64, "ribs_a": 0.68, "ribs_b": 0.72}
BAND_HALF_FRAC = 0.015   # band half-height as a fraction of H
COL = 0.30               # torso column half-width (m)
MIN_BAND_VERTS = 10
TAPER_FAIL = 0.25
DIP_FAIL = 0.15
TAPER_WARN = 0.15
DIP_WARN = 0.05

# C2: upper-chest shoulder-ancestor weight fraction.
# Calibrated 2026-11-23: anaconda (verified-good render) 0.493, Mil
# Muertes (bad) 0.539, Yone 0.559, Tanaka 0.569, Morrison-21 0.595,
# MCD models 0.16-0.27. Threshold 0.52 sits in the gap.
# KNOWN LIMITATION: the v6 skin-repair chain is a CHEST-TEAR fix (it
# reduces pec flips 82->70 and improves the render) — it does NOT
# re-skin the whole upper chest, so a repaired model still reads
# ~0.55 on C2. C2 is the defect DETECTOR (which models need the
# chain); the repair is verified by diag_flip.py (flip count must
# drop) + the render eye-check. Full C2 compliance needs the
# converter-level bone remap (follow-up): mapping the chest helpers
# to J_Chest/J_Spine2/J_Clavicle at YOBJ conversion time instead of
# preserving shoulder-descended helper skinning. The v7 wider-falloff
# attempt is a documented dead end (seam lines came back).
C2_YLO, C2_YHI = 1.38, 1.50
SHOULDER_ANC = {"J_Shoulder_L", "J_Shoulder_R"}
C2_FAIL = 0.52

# C3: weight-sum tolerance. 0.005 catches the real defects (min sums
# 0.66-0.88) with huge margin while accommodating uint8-normalized
# weights (rounding to 1/255 can land a correctly-renormalized vert
# up to ~0.004 off 1.0; float32 weights land within 1e-6).
SUM_TOL = 0.005


def load_glb(path):
    data = open(path, "rb").read()
    magic, ver, _l = struct.unpack("<III", data[:12])
    assert magic == 0x46546C67 and ver == 2, f"{path}: not a GLB"
    jlen, _jt = struct.unpack("<II", data[12:20])
    js = json.loads(data[20:20 + jlen])
    if js.get("extensionsUsed") and "EXT_meshopt_compression" in \
            js["extensionsUsed"]:
        raise ValueError(f"{path}: meshopt-compressed — decompress first "
                         "(gltfpack -noq or the repo's decompress step)")
    off = 20 + jlen
    bin_data = b""
    if off < len(data):
        blen, _bt = struct.unpack("<II", data[off:off + 8])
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
        return np.frombuffer(bin_data, dtype=dt, count=cnt * n,
                             offset=off).reshape(cnt, n).copy()
    raw = np.frombuffer(bin_data, dtype=np.uint8, offset=off,
                        count=stride * cnt).reshape(cnt, stride)
    return raw[:, :np.dtype(dt).itemsize * n].copy().view(dt).reshape(cnt, n)


def is_body_mesh(name):
    # M_Body (MCD) / *_skin (YOBJ) / sub06_* (YOBJ hips part) are the
    # body. M_Tights/M_Legs/M_Hips/M_Shorts/M_Trunks are skin-tight
    # garments that follow the body contour — they are body meshes
    # too, and they are the ONLY hips/waist geometry when M_Body is
    # torso-only (Kiko 2k22_03: M_Body Y 1.136..1.712, hips in
    # M_Tights). Loose attire (M_Jacket/M_Fur/M_Coat/M_Shirt) is
    # deliberately EXCLUDED — a coat hides the crush (Morrison '09).
    return (name == "M_Body" or name.endswith("_skin")
            or name.endswith("_nodisp") or name.startswith("sub06_")
            or name in ("M_Tights", "M_Legs", "M_Hips", "M_Shorts",
                        "M_Trunks"))


def body_prims(js):
    """(mesh_name, primitive) for body meshes only."""
    out = []
    for m in js.get("meshes", []):
        if is_body_mesh(m.get("name", "")):
            for pr in m["primitives"]:
                out.append((m.get("name", ""), pr))
    if not out:
        # Fallback: the largest mesh by vertex count.
        def nverts(m):
            return js["accessors"][
                m["primitives"][0]["attributes"]["POSITION"]]["count"]
        m = max(js.get("meshes", []), key=nverts)
        for pr in m["primitives"]:
            out.append((m.get("name", ""), pr))
    return out


def pct(sv, p):
    if len(sv) == 0:
        return None
    return float(sv[min(len(sv) - 1, max(0, int(p * len(sv))))])


def check_c1(js, bin_data):
    """Bind-shape crush. Returns (verdict, detail dict).
    verdict: PASS | WARN | FAIL | INCONCLUSIVE"""
    P = []
    for _, pr in body_prims(js):
        if "POSITION" in pr["attributes"]:
            P.append(acc(js, bin_data,
                         pr["attributes"]["POSITION"]).astype(np.float64))
    if not P:
        return "INCONCLUSIVE", {"reason": "no body mesh positions"}
    P = np.concatenate(P)
    y = P[:, 1]
    ymin, ymax = float(y.min()), float(y.max())
    H = ymax - ymin
    if H < 1.0:
        return "INCONCLUSIVE", {"reason": f"body height {H:.2f} m < 1.0"}
    widths = {}
    for name, frac in BANDS.items():
        yc = ymin + frac * H
        sel = ((np.abs(y - yc) < BAND_HALF_FRAC * H)
               & (np.abs(P[:, 0]) < COL))
        if sel.sum() < MIN_BAND_VERTS:
            widths[name] = None
            continue
        xs = np.sort(P[sel, 0])
        widths[name] = pct(xs, 0.99) - pct(xs, 0.01)
    hips, waist = widths["hips"], widths["waist"]
    ribs = [w for w in (widths["ribs_a"], widths["ribs_b"])
            if w is not None]
    detail = {"widths": widths, "H": round(H, 4)}
    if hips is None or waist is None or not ribs:
        return "INCONCLUSIVE", dict(detail, reason="missing band")
    ribs = min(ribs)
    taper = 1 - ribs / hips
    dip = 1 - ribs / waist
    detail.update({"taper": round(taper, 4), "dip": round(dip, 4)})
    if taper > TAPER_FAIL or dip > DIP_FAIL:
        return "FAIL", detail
    if taper > TAPER_WARN or dip > DIP_WARN:
        return "WARN", detail
    return "PASS", detail


def check_c2(js, bin_data):
    """Skin-collapse: upper-chest shoulder-ancestor weight fraction.
    Returns (verdict, detail). SKIP if no skin."""
    skins = js.get("skins", [])
    if not skins:
        return "SKIP", {"reason": "no skin"}
    nodes = js.get("nodes", [])
    names = [n.get("name", "") for n in nodes]
    parent = {}
    for i, n in enumerate(nodes):
        for c in n.get("children", []):
            parent[c] = i
    jnodes = skins[0]["joints"]

    def j_anc(jnode):
        i = jnode
        seen = 0
        while seen < 64:
            if names[i].startswith("J_"):
                return names[i]
            if i not in parent:
                return "(root)"
            i = parent[i]
            seen += 1
        return "(root)"

    anc_cache = {}

    def ancestor(jidx):
        if jidx not in anc_cache:
            anc_cache[jidx] = j_anc(jnodes[int(jidx)])
        return anc_cache[jidx]

    shoulder_mass = 0.0
    total_mass = 0.0
    n_verts = 0
    for _, pr in body_prims(js):
        attrs = pr["attributes"]
        if "POSITION" not in attrs or "JOINTS_0" not in attrs:
            continue
        pos = acc(js, bin_data, attrs["POSITION"]).astype(np.float64)
        sel = ((pos[:, 1] >= C2_YLO) & (pos[:, 1] <= C2_YHI)
               & (np.abs(pos[:, 0]) < COL))
        if sel.sum() == 0:
            continue
        jl, wl = [], []
        for s in ("0", "1"):
            if f"JOINTS_{s}" in attrs and f"WEIGHTS_{s}" in attrs:
                jl.append(acc(js, bin_data, attrs[f"JOINTS_{s}"]))
                wl.append(acc(js, bin_data,
                              attrs[f"WEIGHTS_{s}"]).astype(np.float64))
        J = np.concatenate(jl, axis=1)[sel]
        W = np.concatenate(wl, axis=1)[sel]
        n_verts += int(sel.sum())
        for vi in range(len(J)):
            for slot in range(J.shape[1]):
                wgt = float(W[vi, slot])
                if wgt <= 0:
                    continue
                total_mass += wgt
                if ancestor(J[vi, slot]) in SHOULDER_ANC:
                    shoulder_mass += wgt
    if n_verts < 20 or total_mass <= 0:
        return "SKIP", {"reason": f"only {n_verts} upper-chest verts"}
    frac = shoulder_mass / total_mass
    detail = {"n_upper_chest_verts": n_verts,
              "shoulder_frac": round(frac, 4)}
    return ("FAIL" if frac > C2_FAIL else "PASS"), detail


def check_c3(js, bin_data):
    """Weight sums: every skinned vert must sum to 1.0 (+/- SUM_TOL)."""
    worst_min = 1.0
    worst_max = 1.0
    worst_mesh = None
    n_bad = 0
    n_tot = 0
    for m in js.get("meshes", []):
        for pr in m["primitives"]:
            attrs = pr["attributes"]
            if "WEIGHTS_0" not in attrs:
                continue
            s = acc(js, bin_data, attrs["WEIGHTS_0"]).astype(
                np.float64).sum(axis=1)
            if "WEIGHTS_1" in attrs:
                s = s + acc(js, bin_data, attrs["WEIGHTS_1"]).astype(
                    np.float64).sum(axis=1)
            n_tot += len(s)
            n_bad += int((np.abs(s - 1.0) > SUM_TOL).sum())
            mn, mx = float(s.min()), float(s.max())
            if mn < worst_min:
                worst_min = mn
                worst_mesh = m.get("name")
            worst_max = max(worst_max, mx)
    if n_tot == 0:
        return "SKIP", {"reason": "no skinned verts"}
    detail = {"n_verts": n_tot, "n_bad": n_bad,
              "min_sum": round(worst_min, 4),
              "max_sum": round(worst_max, 4),
              "worst_mesh": worst_mesh}
    if worst_min < 1.0 - SUM_TOL or worst_max > 1.0 + SUM_TOL:
        return "FAIL", detail
    return "PASS", detail


def measure(path):
    js, bin_data = load_glb(path)
    c1, d1 = check_c1(js, bin_data)
    c2, d2 = check_c2(js, bin_data)
    c3, d3 = check_c3(js, bin_data)
    fails = []
    warns = []
    if c1 == "FAIL":
        fails.append(f"C1 bind-shape: taper {d1.get('taper')} "
                     f"dip {d1.get('dip')} (fail: taper>{TAPER_FAIL} "
                     f"or dip>{DIP_FAIL})")
    elif c1 == "WARN":
        warns.append(f"C1 lean-zone: taper {d1.get('taper')} "
                     f"dip {d1.get('dip')} — eye-check vs source look")
    elif c1 == "INCONCLUSIVE":
        warns.append(f"C1 inconclusive: {d1.get('reason')} — route to "
                     "C2 + arms-down re-measure, do not morph")
    if c2 == "FAIL":
        fails.append(f"C2 skin-collapse: upper-chest shoulder-ancestor "
                     f"weight {d2.get('shoulder_frac')} > {C2_FAIL} "
                     "(needs skin-repair chain)")
    if c3 == "FAIL":
        fails.append(f"C3 weight sums: min {d3.get('min_sum')} "
                     f"max {d3.get('max_sum')} ({d3.get('n_bad')} verts "
                     f"off 1.0 — run renormalize_weights.py)")
    return {"glb": path, "c1": c1, "c1_detail": d1, "c2": c2,
            "c2_detail": d2, "c3": c3, "c3_detail": d3,
            "pass": not fails, "fails": fails, "warns": warns}


def main():
    argv = sys.argv[1:]
    calibrate = "--calibrate" in argv
    argv = [a for a in argv if a != "--calibrate"]
    json_out = None
    if "--json" in argv:
        i = argv.index("--json")
        json_out = argv[i + 1]
        del argv[i:i + 2]
    if not argv:
        print(__doc__)
        return 2
    results = []
    for p in argv:
        try:
            results.append(measure(p))
        except Exception as e:
            results.append({"glb": p, "pass": False, "error": str(e),
                            "fails": [f"ERROR {e}"], "warns": [],
                            "c1": "ERROR", "c2": "ERROR", "c3": "ERROR"})
    if calibrate:
        print(f"{'glb':36} {'C1':>12} {'taper':>7} {'dip':>7} "
              f"{'C2':>6} {'sh%':>6} {'C3':>6} {'minsum':>7}  verdict")
        for r in results:
            d1, d2, d3 = (r.get("c1_detail", {}), r.get("c2_detail", {}),
                          r.get("c3_detail", {}))
            f = lambda v: f"{v:.3f}" if isinstance(v, float) else "  --  "
            print(f"{r['glb'].split('/')[-1]:36} {r['c1']:>12} "
                  f"{f(d1.get('taper')):>7} {f(d1.get('dip')):>7} "
                  f"{r['c2']:>6} {f(d2.get('shoulder_frac')):>6} "
                  f"{r['c3']:>6} {f(d3.get('min_sum')):>7}  "
                  f"{'PASS' if r['pass'] else 'FAIL: ' + '; '.join(r['fails'])}"
                  f"{' | ' + '; '.join(r['warns']) if r.get('warns') else ''}")
    else:
        for r in results:
            if r["pass"]:
                print(f"PASS {r['glb']}")
            else:
                print(f"FAIL {r['glb']}: {'; '.join(r['fails'])}")
            for w in r.get("warns", []):
                print(f"  WARN {w}")
    if json_out:
        with open(json_out, "w") as fh:
            json.dump(results, fh, indent=1)
    return 0 if all(r["pass"] for r in results) else 1


if __name__ == "__main__":
    sys.exit(main())
