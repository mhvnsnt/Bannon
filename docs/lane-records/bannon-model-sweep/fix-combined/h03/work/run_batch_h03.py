#!/usr/bin/env python3
"""run_batch_h03.py — C-S3 (seam held batch 2) mechanical pipeline.

Adapted from F-S2's run_batch.py (proven). Differences:
- targets from targets_h03.json (dict form, incl. SHAs + supplement pairs)
- repair passes --extra supplement pairs (gray-zone; near-miss pairs are
  auto-included by the patched repair tool from results_all.jsonl)
- regression check: after every repair, re-measure ALL coincident pairs
  and flag any that WORSENED vs before (shipwright lesson)
- modes: full (YOBJ path: fetch->scan->gate->render before->repair->
  scan->gate->render after+crops), before (wk before-only: fetch->scan->
  gate->render before, no repair, no fixed GLB kept), repair (wk repair
  pass: re-fetch pristine, repair, scan, gate, render after+crops;
  requires a before record in results.jsonl)

Resume-safe via results.jsonl. Fixed GLBs kept in fixed/ until upload.
Disk: at most ~2 GLBs in work/ + fixed/ accumulates until upload.

Usage: run_batch_h03.py --mode full|before|repair [--start N] [--count M]
         [--only slug,slug,...]
"""
import argparse
import json
import os
import subprocess
import sys
import time

WORK = os.path.dirname(os.path.abspath(__file__))
H03 = os.path.dirname(WORK)
RENDERS = os.path.join(H03, "renders")
FIXED = os.path.join(WORK, "fixed")
GH = "/home/hatch/workspace/bannon-merge-coordinator/gh.sh"
REPO = "mhvnsnt/Bannon"
SCAN = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/work/scan_seam.py")
GATE = os.path.expanduser("~/workspace/bannon-era-fix/gate_crush.py")
REPAIR = os.path.join(WORK, "repair_seams_general.py")
RENDER = os.path.join(WORK, "render_one.sh")
CROPS = os.path.join(WORK, "make_crops.py")
RESULTS = os.path.join(WORK, "results.jsonl")


def slug(shipped):
    n = shipped
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__").replace(".glb", "")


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
        print(f"  SHA mismatch {git_hash(dst)[:8]} vs {sha[:8]}, retry",
              flush=True)
    raise RuntimeError(f"SHA mismatch after 3 attempts: {shipped}")


def scan(path, shipped):
    p = run([sys.executable, SCAN, path, "--shipped", shipped],
            timeout=600)
    if p.returncode != 0:
        raise RuntimeError(f"scan failed: {(p.stderr or p.stdout)[-300:]}")
    return json.loads(p.stdout)


def gate(path):
    p = run([sys.executable, GATE, path], timeout=600)
    return {"exit": p.returncode,
            "out": (p.stdout + p.stderr).strip()[-500:]}


def seam_summary(rec):
    out = {}
    for pr in rec.get("pairs", []):
        if pr.get("seam_class") == "coincident":
            out[pr["pair"]] = {
                "mean": pr["mean_gap_mm"], "max": pr["max_gap_mm"],
                "n": pr["n_seam_verts"],
                "qual": pr["mean_gap_mm"] > 2.0 and pr["max_gap_mm"] > 5.0}
    return out


def render_and_crops(path, s, tag):
    p = run([RENDER, path, RENDERS, s + "_" + tag], timeout=3600)
    if p.returncode != 0:
        raise RuntimeError(f"{tag} render failed: " +
                           (p.stderr or p.stdout)[-300:])
    for view in ("front", "threeq"):
        png = os.path.join(RENDERS, f"{s}_{tag}_idle_{view}.png")
        if os.path.exists(png):
            run([sys.executable, CROPS, png,
                 os.path.join(RENDERS, f"{s}_{tag}_{view}")],
                timeout=300)


def load_results():
    recs = {}
    if os.path.exists(RESULTS):
        for l in open(RESULTS):
            try:
                r = json.loads(l)
                recs[r["shipped"]] = r
            except Exception:
                pass
    return recs


def save_results(recs):
    with open(RESULTS, "w") as f:
        for shipped in sorted(recs):
            f.write(json.dumps(recs[shipped]) + "\n")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--mode", choices=["full", "before", "repair"],
                    required=True)
    ap.add_argument("--start", type=int, default=0)
    ap.add_argument("--count", type=int, default=0)
    ap.add_argument("--only", default="")
    ap.add_argument("--repair-tool", default="",
                    help="repair tool path override (default: F-S2 original; "
                    "wk files use repair_seams_general_multiprim.py)")
    args = ap.parse_args()
    if args.repair_tool:
        global REPAIR
        REPAIR = args.repair_tool
        print(f"repair tool override: {REPAIR}", flush=True)

    os.makedirs(RENDERS, exist_ok=True)
    os.makedirs(FIXED, exist_ok=True)
    targets = json.load(open(os.path.join(WORK, "targets_h03.json")))
    # batch order = CSV order
    order = [l.split(",")[0] for l in
             open(os.path.expanduser(
                 "~/workspace/bannon-model-sweep/fix-combined/"
                 "seam_held_b03.csv")).read().splitlines()[1:]
             if l.strip()]
    recs = load_results()
    only = {s.strip() for s in args.only.split(",") if s.strip()}
    todo = []
    for shipped in order:
        if only and slug(shipped) not in only:
            continue
        r = recs.get(shipped, {})
        if args.mode == "full" and r.get("status") in (
                "MECHANICAL_OK", "GAP_STILL_OPEN", "REGRESSION"):
            continue
        if args.mode == "before" and r.get("scan_before"):
            continue
        if args.mode == "repair":
            if not r.get("scan_before"):
                print(f"skip {shipped}: no before record", flush=True)
                continue
            if r.get("status") in ("MECHANICAL_OK", "GAP_STILL_OPEN",
                                   "REGRESSION"):
                continue
        todo.append(shipped)
    if args.count:
        todo = todo[args.start:args.start + args.count]
    elif args.start:
        todo = todo[args.start:]
    print(f"mode={args.mode} this run={len(todo)}", flush=True)

    for shipped in todo:
        t = targets[shipped]
        sha = t["sha"]
        s = slug(shipped)
        rec = recs.get(shipped, {"shipped": shipped, "sha": sha, "slug": s})
        print(f"\n=== {shipped} ===", flush=True)
        tmp = os.path.join(WORK, "cur.glb")
        try:
            if os.path.exists(tmp):
                os.remove(tmp)
            fetch_verified(shipped, sha, tmp)
            print("  fetched + SHA verified", flush=True)
            if args.mode in ("full", "before"):
                rb = scan(tmp, shipped)
                rec["scan_before"] = seam_summary(rb)
                rec["flips_before"] = rb.get("total_flips")
                rec["gate_before"] = gate(tmp)
                print(f"  scan before: {len(rec['scan_before'])} coincident "
                      f"pairs, flips={rb.get('total_flips')}, "
                      f"gate exit={rec['gate_before']['exit']}", flush=True)
                render_and_crops(tmp, s, "before")
                print("  rendered before + crops", flush=True)
                rec["status"] = "BEFORE_DONE"
                if args.mode == "before":
                    recs[shipped] = rec
                    save_results(recs)
                    continue
            # repair pass (full or repair mode)
            fixed = os.path.join(FIXED, s + ".glb")
            subprocess.run(["cp", tmp, fixed], check=True)
            extra = [p.split("|")[0] for p in t.get("supplement", [])]
            cmd = [sys.executable, REPAIR, fixed, shipped, "--dry-run"]
            if extra:
                cmd += ["--extra"] + extra
            p = run(cmd, timeout=600)
            rec["repair_dry"] = (p.stdout + p.stderr)[-2000:]
            if p.returncode != 0:
                raise RuntimeError("repair dry-run failed: " +
                                   (p.stderr or p.stdout)[-300:])
            cmd = [sys.executable, REPAIR, fixed, shipped]
            if extra:
                cmd += ["--extra"] + extra
            p = run(cmd, timeout=900)
            rec["repair_log"] = (p.stdout + p.stderr)[-2000:]
            if p.returncode != 0:
                raise RuntimeError("repair failed: " +
                                   (p.stderr or p.stdout)[-300:])
            print("  repaired" + (f" (+{len(extra)} extra)" if extra else ""),
                  flush=True)
            ra = scan(fixed, shipped)
            rec["scan_after"] = seam_summary(ra)
            rec["flips_after"] = ra.get("total_flips")
            rec["gate_after"] = gate(fixed)
            before = rec.get("scan_before", {})
            after = rec["scan_after"]
            still_bad = [pr for pr, v in before.items()
                         if v["qual"] and (pr not in after
                         or after[pr]["mean"] > 2.0
                         or after[pr]["max"] > 5.0)]
            # regression check: any pair that WORSENED vs before
            worsened = []
            for pr, v in after.items():
                b = before.get(pr)
                if b is None:
                    continue
                if (v["mean"] > b["mean"] + 0.1 or
                        v["max"] > b["max"] + 0.5):
                    worsened.append({pr: {"before": b, "after": v}})
            # newly-qualifying pairs (were below threshold, now above)
            new_qual = [pr for pr, v in after.items()
                        if v["qual"] and pr in before
                        and not before[pr]["qual"]]
            rec["pairs_still_qualifying"] = still_bad
            rec["pairs_worsened"] = worsened
            rec["pairs_newly_qualifying"] = new_qual
            print(f"  scan after: flips={ra.get('total_flips')}, "
                  f"gate exit={rec['gate_after']['exit']}, "
                  f"still_bad={still_bad}, new_qual={new_qual}, "
                  f"worsened={len(worsened)}", flush=True)
            render_and_crops(fixed, s, "after")
            print("  rendered after + crops", flush=True)
            if still_bad or new_qual:
                rec["status"] = "GAP_STILL_OPEN"
            elif worsened:
                rec["status"] = "REGRESSION"
            else:
                rec["status"] = "MECHANICAL_OK"
            rec["fixed_local"] = fixed
        except Exception as e:
            rec["status"] = "ERROR"
            rec["error"] = f"{type(e).__name__}: {e}"
            print(f"  ERROR: {e}", flush=True)
        finally:
            try:
                os.remove(tmp)
            except OSError:
                pass
        recs[shipped] = rec
        save_results(recs)
        print(f"  -> {rec['status']}", flush=True)
    print("DONE", flush=True)


if __name__ == "__main__":
    main()
