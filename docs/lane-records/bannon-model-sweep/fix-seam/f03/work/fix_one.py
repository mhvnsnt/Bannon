#!/usr/bin/env python3
"""fix_one.py — F-S3 seam lane: fix one shipped GLB end to end.

Steps: fetch (verify SHA vs S1 meta) -> gate before -> scan before ->
render before -> repair (F-S2 repair_seams_general.py, pairs from
ranked_seam.json qualifies + neck-cluster + near_miss_supplement.csv,
ALL in one run) -> scan after (full pair table + regression check:
no seam pair may worsen vs before) -> gate after -> render after ->
stage fixed GLB -> append results JSONL.

F-S2 steer 2026-11-24: supplement pairs (near-miss + gray-zone) come
from scan-seam/near_miss_supplement.csv (batch F-S3 rows); the repair
engine is F-S2's repair_seams_general.py (same v4+v5A mechanism,
auto near-miss detection, --extra pairs); the after-scan keeps the
FULL pair table and flags any seam pair that worsened vs before
(F-S2's shipwright regression class) as NEEDS_REVIEW.

Pair-kind mapping (from the mesh names in ranked_seam.json):
  M_Body <> M_Head            -> neck
  sub00 <> sub01              -> neck
  sub00 <> sub02 / sub03      -> neck
  sub01 <> sub02 / sub03      -> chest
  sub02 <> sub04 / sub03<>sub05 -> wrist
  anything else               -> FAIL LOUDLY (no guessed targets)

Usage:
  fix_one.py <shipped> [--results results.jsonl] [--skip-render]
                       [--work DIR] [--renders DIR] [--fixed DIR]
  Exit 0 = fixed + gates pass; 2 = blocked/unfixable (record written).
"""
import argparse
import csv
import json
import os
import subprocess
import sys

WS = os.path.expanduser("~/workspace")
SWEEP = os.path.join(WS, "bannon-model-sweep")
F03 = os.path.join(SWEEP, "fix-seam", "f03")
GH = os.path.join(WS, "bannon-merge-coordinator", "gh.sh")
REPO = "mhvnsnt/Bannon"
RANKED = os.path.join(SWEEP, "scan-seam", "ranked_seam.json")
SUPPLEMENT = os.path.join(SWEEP, "scan-seam", "near_miss_supplement.csv")
SCAN = os.path.join(SWEEP, "scan-seam", "work", "scan_seam.py")
GATE = os.path.join(WS, "bannon-era-fix", "gate_crush.py")
# F-S2 steer 2026-11-24: repair engine is F-S2's repair_seams_general.py
# (same v4+v5A mechanism; reads qualifies from ranked_seam.json itself,
# auto-adds near-miss pairs, takes --extra pairs). The f03 pairs.json
# (qualifies + neck-cluster + supplement) is still built for the record;
# cluster + supplement pairs are passed as --extra.
REPAIR_F02 = os.path.join(SWEEP, "fix-seam", "f02", "work",
                          "repair_seams_general.py")
BLENDER = os.path.join(WS, "bin", "blender-4.0.2-linux-x64", "blender")

# expected SHAs from the S1 scan (main @ 9ebfa7b3)
META_FILES = [os.path.join(SWEEP, "scan-seam", "work", n)
              for n in ("meta.jsonl", "meta_retry.jsonl", "meta_rock.jsonl")]

KIND_MAP = {
    ("M_Body", "M_Head"): "neck",
    ("sub00_yCS_skin", "sub01_yCS_skin"): "neck",
    ("sub00_yCS_skin", "sub02_yCS_skin"): "neck",
    ("sub00_yCS_skin", "sub03_yCS_skin"): "neck",
    ("sub01_yCS_skin", "sub02_yCS_skin"): "chest",
    ("sub01_yCS_skin", "sub03_yCS_skin"): "chest",
    ("sub02_yCS_skin", "sub04_yCS_skin"): "wrist",
    ("sub03_yCS_skin", "sub05_yCS_skin"): "wrist",
}


def slug(shipped):
    n = shipped
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__").replace(".glb", "")


def expected_sha(shipped):
    for fn in META_FILES:
        if not os.path.exists(fn):
            continue
        for line in open(fn):
            try:
                r = json.loads(line)
            except Exception:
                continue
            if r.get("shipped") == shipped:
                return r.get("sha")
    return None


def ranked_record(shipped):
    d = json.load(open(RANKED))
    for f in d["files"]:
        if f["shipped"] == shipped:
            return f
    raise KeyError(f"no ranked record for {shipped}")


def supplement_pairs(shipped):
    """F-S2 steer 2026-11-24: near-miss + gray-zone pairs the S1
    screens missed (near_miss_supplement.csv, batch F-S3 rows).
    Returns [{a, b, rule}]."""
    out = []
    if not os.path.exists(SUPPLEMENT):
        return out
    with open(SUPPLEMENT) as f:
        for row in csv.DictReader(f):
            if row.get("shipped") != shipped or row.get("batch") != "F-S3":
                continue
            a, b = [x.strip() for x in row["pair"].split("<>")]
            out.append({"a": a, "b": b, "rule": row.get("rule", "")})
    return out


def run(cmd, timeout=900, **kw):
    return subprocess.run(cmd, capture_output=True, text=True,
                          timeout=timeout, **kw)


def git_hash(path):
    return run(["git", "hash-object", path]).stdout.strip()


def fetch(shipped, dst):
    with open(dst, "wb") as f:
        p2 = subprocess.run(
            [GH, "api", "-H", "Accept: application/vnd.github.raw",
             f"repos/{REPO}/contents/{shipped}?ref=main"],
            stdout=f, stderr=subprocess.PIPE, timeout=600)
    if p2.returncode != 0:
        raise RuntimeError(f"gh api failed: {p2.stderr.decode()[:300]}")


def gate(glb, out_json):
    p = run(["python3", GATE, "--json", out_json, glb], timeout=300)
    try:
        rows = json.load(open(out_json))
        r = rows[0] if rows else {}
    except Exception:
        r = {}
    return {"exit": p.returncode, "stdout": p.stdout.strip(),
            "c1": r.get("c1"), "c2": r.get("c2"), "c3": r.get("c3"),
            "c1_detail": r.get("c1_detail"), "c2_detail": r.get("c2_detail"),
            "c3_detail": r.get("c3_detail"), "pass": r.get("pass"),
            "fails": r.get("fails", []), "warns": r.get("warns", [])}


def c3_corrected(glb):
    """C3 weight-sum check honoring normalized uint8 accessors.
    Returns (pass_bool, min_sum, max_sum, n_bad, n_uint8_meshes)."""
    import struct as _st
    import numpy as _np
    data = open(glb, "rb").read()
    jlen = _st.unpack("<I", data[12:16])[0]
    js = json.loads(data[20:20 + jlen])
    off = 20 + jlen + 8
    DT = {5126: _np.float32, 5123: _np.uint16, 5125: _np.uint32,
          5121: _np.uint8, 5120: _np.int8, 5122: _np.int16}
    NC = {"SCALAR": 1, "VEC2": 2, "VEC3": 3, "VEC4": 4}
    MAXV = {5121: 255.0, 5123: 65535.0}

    def acc(idx):
        a = js["accessors"][idx]
        bv = js["bufferViews"][a["bufferView"]]
        base = off + bv.get("byteOffset", 0) + a.get("byteOffset", 0)
        n = NC[a["type"]]
        arr = _np.frombuffer(
            data[base:base + a["count"] * n * DT[a["componentType"]]()
            .itemsize], dtype=DT[a["componentType"]]).reshape(a["count"], n)
        if a.get("normalized") and a["componentType"] in MAXV:
            arr = arr.astype(_np.float64) / MAXV[a["componentType"]]
        return arr.astype(_np.float64)

    mn, mx, bad, n_u8 = 1.0, 1.0, 0, 0
    for m in js["meshes"]:
        for p in m["primitives"]:
            at = p["attributes"]
            if "WEIGHTS_0" not in at:
                continue
            a0 = js["accessors"][at["WEIGHTS_0"]]
            if a0.get("normalized"):
                n_u8 += 1
            s = acc(at["WEIGHTS_0"]).sum(axis=1)
            if "WEIGHTS_1" in at:
                s = s + acc(at["WEIGHTS_1"]).sum(axis=1)
            mn = min(mn, float(s.min()))
            mx = max(mx, float(s.max()))
            bad += int(((s < 0.999) | (s > 1.001)).sum())
    return {"pass": bad == 0, "min_sum": mn, "max_sum": mx,
            "n_bad": bad, "n_uint8_prims": n_u8}


def scan(glb, shipped):
    p = run(["python3", SCAN, glb, "--shipped", shipped], timeout=600)
    if p.returncode != 0:
        raise RuntimeError(f"scan failed: {p.stderr[-500:]}")
    return json.loads(p.stdout)


def render(glb, out_dir, name, detail=None, views="all"):
    env = dict(os.environ)
    env["XDG_RUNTIME_DIR"] = "/tmp/xdg-runtime"
    env.pop("WAYLAND_DISPLAY", None)
    env["LD_LIBRARY_PATH"] = os.path.join(
        WS, ".blender-libs", "usr", "lib", "x86_64-linux-gnu")
    os.makedirs("/tmp/xdg-runtime", exist_ok=True)
    os.makedirs(out_dir, exist_ok=True)
    cmd = ["xvfb-run", "-a", BLENDER, "-b", "--python",
           os.path.join(F03, "work", "render_fix.py"), "--",
           glb, out_dir, name]
    if detail:
        cmd.append(detail)
        cmd.append(views)
    p = subprocess.run(cmd, capture_output=True, text=True, timeout=1800,
                       env=env)
    ok = ("rendered %s front" % name in p.stdout or views == "detail"
          or "rendered %s detail" % name in p.stdout)
    if p.returncode != 0:
        raise RuntimeError(f"blender failed rc={p.returncode}: "
                           f"{p.stderr[-500:]}")
    return {"rc": p.returncode, "tail": p.stdout[-300:]}


def pair_gaps(scan_rec, want_pairs):
    out = {}
    for g in scan_rec.get("pairs", []):
        if g["pair"] in want_pairs:
            out[g["pair"]] = {
                "mean": g["mean_gap_mm"], "max": g["max_gap_mm"],
                "n_seam": g["n_seam_verts"],
                "n_over_5mm": g["n_over_5mm"],
                "worst": g.get("worst", [])[:1]}
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("shipped")
    ap.add_argument("--results", default=os.path.join(F03, "results.jsonl"))
    ap.add_argument("--work", default=os.path.join(F03, "work"))
    ap.add_argument("--renders", default=os.path.join(F03, "renders"))
    ap.add_argument("--fixed", default=os.path.join(F03, "fixed"))
    ap.add_argument("--skip-render", action="store_true")
    ap.add_argument("--keep-work-glb", action="store_true")
    args = ap.parse_args()

    rec = {"shipped": args.shipped, "slug": slug(args.shipped)}
    os.makedirs(args.work, exist_ok=True)
    os.makedirs(args.fixed, exist_ok=True)
    s = rec["slug"]
    work_glb = os.path.join(args.work, s + ".glb")
    fixed_glb = os.path.join(args.fixed, s + ".glb")
    rend_dir = os.path.join(args.renders, s)

    try:
        # --- pairs from ranked_seam.json ---
        rr = ranked_record(args.shipped)
        rec["body_type"] = rr["body_type"]
        fix_pairs = [p for p in rr["pairs"] if p.get("qualifies")]
        pairs, want = [], set()
        seen = set()
        for p in fix_pairs:
            a, b = [x.strip() for x in p["pair"].split("<>")]
            key = (a, b) if (a, b) in KIND_MAP else (b, a)
            if key not in KIND_MAP:
                raise RuntimeError(
                    f"no kind mapping for pair {p['pair']} — refusing to guess")
            pairs.append({"a": key[0], "b": key[1], "kind": KIND_MAP[key]})
            seen.add(key)
            want.add(f"{key[0]} <> {key[1]}")
            want.add(f"{key[1]} <> {key[0]}")
        # NECK-CLUSTER RULE (pylon pilot, 2026-11-24): the 8 cm chest band
        # reaches the neck seam zone — repairing torso/delt WITHOUT the
        # neck pairs PUSHED sub00<>sub01/sub02/sub03 over threshold
        # (0.34-0.58 mean -> 2.1-3.8 mean). Round-2 had the same lesson
        # (v4 + v5A covered all 5 shoulder/neck pairs). So: whenever any
        # shoulder pair is repaired, include ALL coincident pairs among
        # {sub00, sub01, sub02, sub03} with their kind targets.
        shoulder_meshes = {"sub00_yCS_skin", "sub01_yCS_skin",
                           "sub02_yCS_skin", "sub03_yCS_skin"}
        touches_shoulder = any(
            p["a"] in shoulder_meshes and p["b"] in shoulder_meshes
            for p in pairs)
        if touches_shoulder:
            for p in rr["pairs"]:
                if p.get("seam_class") != "coincident":
                    continue
                a, b = [x.strip() for x in p["pair"].split("<>")]
                if a not in shoulder_meshes or b not in shoulder_meshes:
                    continue
                key = (a, b) if (a, b) in KIND_MAP else (b, a)
                if key not in KIND_MAP or key in seen:
                    continue
                pairs.append({"a": key[0], "b": key[1],
                              "kind": KIND_MAP[key], "cluster": True})
                seen.add(key)
                want.add(f"{key[0]} <> {key[1]}")
                want.add(f"{key[1]} <> {key[0]}")
        # SUPPLEMENT (F-S2 steer): near-miss + gray-zone pairs from
        # near_miss_supplement.csv (F-S3 rows) — repaired together
        # with the qualifying pairs, in the same single run.
        for sp in supplement_pairs(args.shipped):
            key = ((sp["a"], sp["b"]) if (sp["a"], sp["b"]) in KIND_MAP
                   else (sp["b"], sp["a"]))
            if key not in KIND_MAP:
                raise RuntimeError(
                    f"no kind mapping for supplement pair "
                    f"{sp['a']} <> {sp['b']} — refusing to guess")
            if key in seen:
                continue
            pairs.append({"a": key[0], "b": key[1],
                          "kind": KIND_MAP[key],
                          "supplement": sp["rule"]})
            seen.add(key)
            want.add(f"{key[0]} <> {key[1]}")
            want.add(f"{key[1]} <> {key[0]}")
        rec["pairs"] = pairs
        # after-scan pass rule: EVERY coincident pair in the file must be
        # below threshold (a repair must not push a neighbor over the line)
        rec["n_repair_pairs"] = len(pairs)
        pairs_json = os.path.join(args.work, s + "_pairs.json")
        json.dump(pairs, open(pairs_json, "w"), indent=1)

        # --- fetch + verify ---
        exp = expected_sha(args.shipped)
        rec["expected_sha"] = exp
        if os.path.exists(work_glb):
            os.remove(work_glb)
        fetch(args.shipped, work_glb)
        got = git_hash(work_glb)
        rec["fetched_sha"] = got
        if exp and got != exp:
            raise RuntimeError(f"SHA MISMATCH: fetched {got} != "
                               f"expected {exp}")
        rec["size_bytes"] = os.path.getsize(work_glb)

        # --- gate + scan before ---
        gate_before = gate(work_glb, os.path.join(args.work,
                                                  s + "_gate_before.json"))
        rec["gate_before"] = gate_before
        scan_before = scan(work_glb, args.shipped)
        rec["scan_before"] = {"status": scan_before["status"],
                              "total_flips": scan_before.get("total_flips"),
                              "pairs": pair_gaps(scan_before, want)}
        # detail target: worst point of worst qualifying pair
        detail = None
        worst = None
        for g in scan_before.get("pairs", []):
            if g["pair"] in want and g.get("worst"):
                w = g["worst"][0]
                if worst is None or w["gap_mm"] > worst["gap_mm"]:
                    worst = w
        if worst:
            detail = f"{worst['x']},{worst['y']},{worst['z']}"
        rec["detail_target"] = detail

        # --- render before ---
        if not args.skip_render:
            render(work_glb, rend_dir, s + "_before", detail)
            rec["renders_before"] = sorted(os.listdir(rend_dir))

        # --- repair (F-S2 repair_seams_general.py: reads qualifies from
        # ranked_seam.json itself + auto-adds near-miss pairs; cluster
        # + supplement pairs go in as --extra so ALL pairs repair in
        # ONE run — the pylon neck-cluster lesson) ---
        extra = [f"{p['a']} <> {p['b']}" for p in pairs
                 if "cluster" in p or "supplement" in p]
        rec["repair_extra_pairs"] = extra
        import re as _re
        dry = run(["python3", REPAIR_F02, work_glb, args.shipped,
                   "--dry-run", "--extra", *extra], timeout=900)
        rec["repair_dry_stdout"] = dry.stdout[-1500:]
        if dry.returncode != 0:
            raise RuntimeError(f"repair dry-run failed: "
                               f"{dry.stderr[-800:]}")
        p = run(["python3", REPAIR_F02, work_glb, args.shipped,
                 "--extra", *extra], timeout=900)
        rec["repair_stdout"] = p.stdout[-2000:]
        if p.returncode != 0:
            raise RuntimeError(f"repair failed: {p.stderr[-800:]}")
        m = _re.search(r"seam repair general: (\d+) verts", p.stdout)
        rec["repair"] = {"engine": "repair_seams_general.py (F-S2)",
                         "verts_edited": int(m.group(1)) if m else None,
                         "extra_pairs": extra}

        # --- scan after ---
        scan_after = scan(work_glb, args.shipped)
        rec["scan_after"] = {"status": scan_after["status"],
                             "total_flips": scan_after.get("total_flips"),
                             "pairs": pair_gaps(scan_after, want)}
        # FULL pair tables (F-S2 steer: regression check needs ALL pairs,
        # not just the qualifying ones) + the regression check itself.
        # A pair WORSENED if its mean rose >0.1mm or its max rose >0.5mm
        # vs before (the scan is deterministic, so any rise is real).
        # Only seam-class pairs (coincident, or bind < 1.5mm near-miss
        # class) drive NEEDS_REVIEW — contact/layered pairs separate
        # normally under pose and are not seams.
        def _full(scan_rec):
            return {g["pair"]: {
                "mean": g["mean_gap_mm"], "max": g["max_gap_mm"],
                "seam_class": g.get("seam_class"),
                "bind_mean": g.get("bind_mean_mm"),
                "n_seam": g.get("n_seam_verts")}
                for g in scan_rec.get("pairs", [])}
        rec["scan_before_all"] = _full(scan_before)
        rec["scan_after_all"] = _full(scan_after)
        regressed, regressed_actionable = [], []
        for name, b in rec["scan_before_all"].items():
            a = rec["scan_after_all"].get(name)
            if a is None:
                continue
            if (a["mean"] > b["mean"] + 0.1
                    or a["max"] > b["max"] + 0.5):
                entry = {"pair": name,
                         "before_mean": b["mean"], "after_mean": a["mean"],
                         "before_max": b["max"], "after_max": a["max"],
                         "seam_class": b.get("seam_class"),
                         "bind_mean": b.get("bind_mean")}
                regressed.append(entry)
                seam_like = (b.get("seam_class") == "coincident"
                             or (b.get("bind_mean") is not None
                                 and b["bind_mean"] < 1.5))
                if seam_like:
                    regressed_actionable.append(entry)
        rec["regressed_pairs"] = regressed
        rec["regressed_pairs_actionable"] = regressed_actionable
        # Pass rule (two tiers):
        #  (a) REPAIRED pairs (want set): strict — mean <= 2.0 AND max <= 5.0
        #  (b) ALL other coincident pairs: S1 rule — the repair must not
        #      push a neighbor INTO the fix queue (mean > 2.0 AND max > 5.0).
        #      Pinhole-class pairs (max > 5 but mean < 2) are NOT fix-lane
        #      work (S1: invisible at idle) and must not fail the file.
        after_ok = True
        after_over = []
        for name, g in rec["scan_after"]["pairs"].items():
            if g["mean"] > 2.0 or g["max"] > 5.0:
                after_ok = False
                after_over.append({"pair": name, "mean": g["mean"],
                                   "max": g["max"], "tier": "repaired"})
        for g in scan_after.get("pairs", []):
            if g["seam_class"] != "coincident":
                continue
            if g["pair"] in rec["scan_after"]["pairs"]:
                continue
            if g["mean_gap_mm"] > 2.0 and g["max_gap_mm"] > 5.0:
                after_ok = False
                after_over.append({"pair": g["pair"],
                                   "mean": g["mean_gap_mm"],
                                   "max": g["max_gap_mm"],
                                   "tier": "neighbor-pushed-over"})
        rec["after_pairs_over_threshold"] = after_over
        # pairs absent from the after-scan (n_seam < 5) count as closed,
        # but record them so the report can say so explicitly
        present = set(rec["scan_after"]["pairs"].keys())
        missing = [n for n in want if n not in present]
        for n in list(missing):
            rev = " <> ".join(n.split(" <> ")[::-1])
            if rev in present:
                missing.remove(n)
        rec["after_pairs_below_threshold"] = after_ok
        rec["after_pairs_missing_from_scan"] = missing

        # --- gate after ---
        gate_after = gate(work_glb, os.path.join(args.work,
                                                 s + "_gate_after.json"))
        rec["gate_after"] = gate_after
        # C3 false-FAIL check (uint8-normalized weights)
        if gate_after.get("c3") == "FAIL":
            rec["c3_corrected"] = c3_corrected(work_glb)
        gate_regressed = False
        for c in ("c1", "c2", "c3"):
            before_v, after_v = gate_before.get(c), gate_after.get(c)
            if after_v == "FAIL" and before_v != "FAIL":
                if c == "c3" and rec.get("c3_corrected", {}).get("pass"):
                    continue
                gate_regressed = True
        rec["gate_regressed"] = gate_regressed

        # --- render after ---
        if not args.skip_render:
            render(work_glb, rend_dir, s + "_after", detail)
            rec["renders_after"] = sorted(os.listdir(rend_dir))

        # --- stage fixed GLB ---
        if os.path.exists(fixed_glb):
            os.remove(fixed_glb)
        os.rename(work_glb, fixed_glb)
        rec["fixed_sha"] = git_hash(fixed_glb)
        rec["fixed_size_bytes"] = os.path.getsize(fixed_glb)
        rec["status"] = ("FIXED" if after_ok and not gate_regressed
                         and not regressed_actionable
                         else "NEEDS_REVIEW")
        if not after_ok:
            rec["status_detail"] = "after-scan pair(s) still above threshold"
        elif gate_regressed:
            rec["status_detail"] = "gate regressed"
        elif regressed_actionable:
            rec["status_detail"] = ("repair regressed seam pair(s) vs "
                                    "before — re-repair with them included")
    except Exception as e:
        rec["status"] = "BLOCKED"
        rec["error"] = f"{type(e).__name__}: {e}"
        import traceback
        rec["traceback"] = traceback.format_exc()[-2000:]

    with open(args.results, "a") as f:
        f.write(json.dumps(rec) + "\n")
    print(json.dumps({k: rec.get(k) for k in
                      ("shipped", "status", "status_detail", "error",
                       "after_pairs_below_threshold", "gate_regressed",
                       "fixed_sha")}, indent=1))
    return 0 if rec["status"] in ("FIXED", "NEEDS_REVIEW") else 2


if __name__ == "__main__":
    sys.exit(main())
