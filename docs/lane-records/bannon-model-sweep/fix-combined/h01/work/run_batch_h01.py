#!/usr/bin/env python3
"""run_batch_h01.py — C-S1 mechanical pipeline (adapted from F-S2 run_batch.py).

Modes:
  --mode full    fetch/scan/gate/render-before/repair/scan-after/gate-after/
                 render-after/crops per file (YOBJ files)
  --mode before  fetch/scan/gate/render-before only; KEEPS the pristine GLB
                 as work/before_<slug>.glb for the wk eye-check-first flow
  --mode repair  repair a BEFORE_DONE file from its kept pristine GLB
                 (scan-after over ALL pairs + worsening check, gate, render)

Supplement pairs (near_miss_supplement.csv) are passed via --extra on
every repair, together with the ranked_seam.json qualifying pairs in
ONE run (pylon lesson). After every repair, ALL pairs are re-measured
and any pair that worsened vs before is flagged (shipwright lesson).

Resume-safe via results.jsonl. Disk: fixed GLBs accumulate in fixed/
until upload_blobs deletes them; before GLBs deleted after repair.
"""
import argparse
import json
import os
import subprocess
import sys
import time

WORK = os.path.dirname(os.path.abspath(__file__))
H01 = os.path.dirname(WORK)
RENDERS = os.path.join(H01, "renders")
FIXED = os.path.join(WORK, "fixed")
GH = "/home/hatch/workspace/bannon-merge-coordinator/gh.sh"
REPO = "mhvnsnt/Bannon"
SCAN = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/work/scan_seam.py")
GATE = os.path.expanduser("~/workspace/bannon-era-fix/gate_crush.py")
C3VERIFY = os.path.expanduser(
    "~/workspace/bannon-crush-pokethrough-program/audit/verify_c3_normalized.py")
REPAIR = os.path.join(WORK, "repair_seams_general.py")
REPAIR_MP = os.path.join(WORK, "repair_seams_multiprim.py")
RENDER = os.path.join(WORK, "render_one.sh")
CROPS = os.path.join(WORK, "make_crops.py")

# supplement pairs from scan-seam/near_miss_supplement.csv
EXTRA = {
    "wk2__slick_willy__inoue_wk2_alt": [
        "mesh_04 <> mesh_05", "mesh_08 <> mesh_09"],
    "wk2__stan_hansen__hansen_wk2_alt": [
        "mesh_23 <> mesh_27"],
}
JERICHO_EXTRA = ["sub03_yCS_skin <> sub05_yCS_skin"]

# run-1 worsened pairs (shipwright lesson): re-repair from pristine
# with these included directly, all together in one run.
REREPAIR_EXTRA = {
    "wk2__slick_willy__inoue_wk2_alt2": [
        "mesh_03 <> mesh_06",
    ],
    "wk2__slick_willy__inoue_wk2_alt": [
        "mesh_00 <> mesh_04", "mesh_00 <> mesh_05",
        "mesh_02 <> mesh_08", "mesh_02 <> mesh_09",
        "mesh_05 <> mesh_08", "mesh_05 <> mesh_09",
        "mesh_05 <> mesh_10", "mesh_05 <> mesh_24",
        "mesh_09 <> mesh_11",
        # run-2 cascade moved to mesh_07 (0 -> 19.0/27.9mm)
        "mesh_00 <> mesh_07", "mesh_04 <> mesh_07",
    ],
    "wk2__stan_hansen__hansen_wk2_alt": [
        "mesh_23 <> mesh_27", "mesh_24 <> mesh_27",
        "mesh_22 <> mesh_27", "mesh_20 <> mesh_27",
        "mesh_21 <> mesh_27", "mesh_22 <> mesh_23",
    ],
}


def slug(shipped):
    n = shipped
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__").replace(".glb", "")


def extra_for(s):
    out = []
    if s in EXTRA:
        out += EXTRA[s]
    if s.startswith("2k19__chris_jericho__"):
        out += JERICHO_EXTRA
    if s in REREPAIR_EXTRA:
        out += [p for p in REREPAIR_EXTRA[s] if p not in out]
    return out


def run(cmd, **kw):
    return subprocess.run(cmd, capture_output=True, text=True, **kw)


def git_hash(path):
    return run(["git", "hash-object", path]).stdout.strip()


def download(shipped, dst):
    cmd = [GH, "api", "-H", "Accept: application/vnd.github.raw",
           f"repos/{REPO}/contents/{shipped}?ref=main"]
    last_err = None
    for attempt in range(3):
        try:
            with open(dst, "wb") as f:
                p = subprocess.run(cmd, stdout=f, stderr=subprocess.PIPE,
                                   timeout=600)
            if p.returncode == 0:
                return
            last_err = p.stderr.decode()[:300]
        except subprocess.TimeoutExpired:
            last_err = "timeout"
        print(f"  download attempt {attempt + 1} failed: {last_err}",
              flush=True)
        time.sleep(15 * (attempt + 1))
    raise RuntimeError(f"gh api failed 3x: {last_err}")


def fetch_verified(shipped, sha, dst):
    for attempt in range(3):
        download(shipped, dst)
        if git_hash(dst) == sha:
            return
        if attempt == 2:
            raise RuntimeError(
                f"SHA mismatch: {git_hash(dst)[:8]} vs {sha[:8]}")
    print("  fetched + SHA verified", flush=True)


def scan(path, shipped):
    p = run([sys.executable, SCAN, path, "--shipped", shipped],
            timeout=900)
    if p.returncode != 0:
        raise RuntimeError(f"scan failed: {(p.stderr or p.stdout)[-300:]}")
    return json.loads(p.stdout)


def gate(path):
    p = run([sys.executable, GATE, path], timeout=900)
    rec = {"exit": p.returncode,
           "out": (p.stdout + p.stderr).strip()[-500:]}
    if p.returncode != 0:
        # C3 uint8-normalized false-FAIL check — do NOT renormalize
        v = run([sys.executable, C3VERIFY, path], timeout=300)
        rec["c3verify"] = (v.stdout + v.stderr).strip()[-500:]
    return rec


def pair_summary(rec):
    out = {}
    for pr in rec.get("pairs", []):
        out[pr["pair"]] = {
            "mean": pr["mean_gap_mm"], "max": pr["max_gap_mm"],
            "n": pr["n_seam_verts"], "class": pr.get("seam_class"),
            "bind": pr.get("bind_mean_mm"),
            "qual": pr["mean_gap_mm"] > 2.0 and pr["max_gap_mm"] > 5.0}
    return out


def coincident(summary):
    return {k: v for k, v in summary.items() if v["class"] == "coincident"}


def render_all(glb, s, tag):
    p = run([RENDER, glb, RENDERS, s + "_" + tag], timeout=3600)
    if p.returncode != 0:
        raise RuntimeError(f"{tag} render failed: "
                           + (p.stderr or p.stdout)[-300:])
    for view in ("front", "threeq"):
        png = os.path.join(RENDERS, f"{s}_{tag}_idle_{view}.png")
        if os.path.exists(png):
            run([sys.executable, CROPS, png,
                 os.path.join(RENDERS, f"{s}_{tag}_{view}")], timeout=300)


def load_results(path):
    recs = {}
    if os.path.exists(path):
        for l in open(path):
            try:
                r = json.loads(l)
                recs[r["shipped"]] = r
            except Exception:
                pass
    return recs


def save_results(path, recs):
    with open(path, "w") as f:
        for r in recs.values():
            f.write(json.dumps(r) + "\n")


def do_before(t, recs):
    shipped, sha = t["shipped"], t["sha"]
    s = slug(shipped)
    rec = {"shipped": shipped, "sha": sha, "slug": s}
    before = os.path.join(WORK, "before_" + s + ".glb")
    try:
        fetch_verified(shipped, sha, before)
        rb = scan(before, shipped)
        rec["pairs_before"] = pair_summary(rb)
        rec["scan_before"] = coincident(rec["pairs_before"])
        rec["flips_before"] = rb.get("total_flips")
        rec["gate_before"] = gate(before)
        print(f"  scan before: {len(rec['scan_before'])} coincident "
              f"pairs, flips={rb.get('total_flips')}, "
              f"gate exit={rec['gate_before']['exit']}", flush=True)
        render_all(before, s, "before")
        print("  rendered before", flush=True)
        rec["status"] = "BEFORE_DONE"
        rec["before_local"] = before
    except Exception as e:
        rec["status"] = "ERROR"
        rec["error"] = f"{type(e).__name__}: {e}"
        print(f"  ERROR: {e}", flush=True)
    recs[shipped] = rec
    return rec


def do_repair(t, recs):
    shipped = t["shipped"]
    s = slug(shipped)
    rec = recs.get(shipped)
    if rec is None or rec.get("status") not in ("BEFORE_DONE", "GAP_STILL_OPEN"):
        raise RuntimeError(f"no BEFORE_DONE record for {shipped}")
    before = rec.get("before_local") or os.path.join(WORK, "before_" + s + ".glb")
    if not os.path.exists(before):
        before = os.path.join(WORK, "cur_before.glb")
        fetch_verified(shipped, t["sha"], before)
        rec["before_local"] = before
    fixed = os.path.join(FIXED, s + ".glb")
    try:
        subprocess.run(["cp", before, fixed], check=True)
        extra = extra_for(s)
        # wk files are multi-prim meshes — the F-S2 tool reads only
        # prim 0 and skips their seams; use the multi-prim patch.
        rtool = REPAIR_MP if t.get("body_type") == "multi_other" else REPAIR
        rec["repair_tool"] = os.path.basename(rtool)
        cmd = [sys.executable, rtool, fixed, shipped]
        if extra:
            cmd += ["--extra"] + extra
        p = run([sys.executable, rtool, fixed, shipped, "--dry-run"] +
                (["--extra"] + extra if extra else []), timeout=900)
        rec["repair_dry"] = (p.stdout + p.stderr)[-2000:]
        if p.returncode != 0:
            raise RuntimeError("repair dry-run failed: " +
                               (p.stderr or p.stdout)[-300:])
        p = run(cmd, timeout=1200)
        rec["repair_log"] = (p.stdout + p.stderr)[-3000:]
        if p.returncode != 0:
            raise RuntimeError("repair failed: " +
                               (p.stderr or p.stdout)[-300:])
        print("  repaired" + (f" (+{len(extra)} extra pairs)"
                              if extra else ""), flush=True)
        ra = scan(fixed, shipped)
        rec["pairs_after"] = pair_summary(ra)
        rec["scan_after"] = coincident(rec["pairs_after"])
        rec["flips_after"] = ra.get("total_flips")
        rec["gate_after"] = gate(fixed)
        # threshold check on every pair that qualified BEFORE + extras
        targets = {pr for pr, v in rec["scan_before"].items() if v["qual"]}
        targets |= set(extra_for(s))
        still_bad = [pr for pr in targets
                     if pr not in rec["pairs_after"]
                     or rec["pairs_after"][pr]["mean"] > 2.0
                     or rec["pairs_after"][pr]["max"] > 5.0]
        # worsening check on ALL pairs (shipwright lesson)
        worsened = []
        for pr, vb in rec["pairs_before"].items():
            va = rec["pairs_after"].get(pr)
            if va is None:
                continue
            if (va["mean"] > vb["mean"] + 0.5 and va["mean"] > 2.0
                    and va["max"] > 5.0):
                worsened.append({pr: {"before": [vb["mean"], vb["max"]],
                                      "after": [va["mean"], va["max"]]}})
        rec["pairs_still_qualifying"] = still_bad
        rec["worsened"] = worsened
        print(f"  scan after: flips={ra.get('total_flips')}, "
              f"gate exit={rec['gate_after']['exit']}, "
              f"still_bad={still_bad}, worsened={worsened}", flush=True)
        render_all(fixed, s, "after")
        print("  rendered after + crops", flush=True)
        rec["status"] = ("MECHANICAL_OK" if not still_bad and not worsened
                         else "GAP_STILL_OPEN")
        rec["fixed_local"] = fixed
    except Exception as e:
        rec["status"] = "ERROR"
        rec["error"] = f"{type(e).__name__}: {e}"
        print(f"  ERROR: {e}", flush=True)
    finally:
        try:
            os.remove(before)
        except OSError:
            pass
        rec.pop("before_local", None)
    recs[shipped] = rec
    return rec


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--mode", choices=["full", "before", "repair"],
                    default="full")
    ap.add_argument("--start", type=int, default=0)
    ap.add_argument("--count", type=int, default=0)
    ap.add_argument("--only", nargs="*", default=None)
    args = ap.parse_args()

    os.makedirs(RENDERS, exist_ok=True)
    os.makedirs(FIXED, exist_ok=True)
    targets = json.load(open(os.path.join(WORK, "targets_h01.json")))
    results_path = os.path.join(WORK, "results.jsonl")
    recs = load_results(results_path)

    if args.only:
        todo = [t for t in targets if slug(t["shipped"]) in args.only]
    else:
        if args.mode == "repair":
            todo = [t for t in targets
                    if recs.get(t["shipped"], {}).get("status")
                    in ("BEFORE_DONE", "GAP_STILL_OPEN")]
        elif args.mode == "before":
            todo = [t for t in targets
                    if t["shipped"] not in recs
                    or recs[t["shipped"]].get("status") == "ERROR"]
        else:
            todo = [t for t in targets
                    if t["shipped"] not in recs
                    or recs[t["shipped"]].get("status") in ("ERROR",)]
        todo = todo[args.start:args.start + args.count] if args.count \
            else todo[args.start:]
    print(f"mode={args.mode} targets={len(targets)} "
          f"done={len(recs)} this run={len(todo)}", flush=True)

    for t in todo:
        print(f"\n=== {t['shipped']} ===", flush=True)
        if args.mode == "before":
            rec = do_before(t, recs)
        elif args.mode == "repair":
            rec = do_repair(t, recs)
        else:
            rec = do_before(t, recs)
            save_results(results_path, recs)
            if rec.get("status") == "BEFORE_DONE":
                rec = do_repair(t, recs)
        save_results(results_path, recs)
        print(f"  -> {rec['status']}", flush=True)
    print("DONE", flush=True)


if __name__ == "__main__":
    main()
