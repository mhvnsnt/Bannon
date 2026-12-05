#!/usr/bin/env python3
"""run_batch.py — F-S2 mechanical pipeline per file (no eye-check, no upload).

Per target (in targets_b02.json order, skipping shipped paths already in
results.jsonl):
  1. fetch shipped blob from main, verify git SHA vs targets_b02.json
  2. scan BEFORE (scan_seam.py) + gate BEFORE (gate_crush.py)
  3. render BEFORE front+threeq (768x1024, real 2K26 idle pose)
  4. repair (repair_seams_general.py) — dry-run first, logged
  5. scan AFTER + gate AFTER
  6. render AFTER front+threeq + crops of fix zones
  7. append record to results.jsonl; KEEP the fixed GLB in fixed/
     (eye-check + blob upload happen in a separate step, then delete)

Disk: at most ~2 GLBs in work/ + fixed/ accumulates until upload.
Run in background; resume-safe via results.jsonl.

Usage: run_batch.py [--start N] [--count M]
"""
import argparse
import json
import os
import subprocess
import sys
import time

WORK = os.path.dirname(os.path.abspath(__file__))
F02 = os.path.dirname(WORK)
RENDERS = os.path.join(F02, "renders")
FIXED = os.path.join(WORK, "fixed")
GH = "/home/hatch/workspace/bannon-merge-coordinator/gh.sh"
REPO = "mhvnsnt/Bannon"
SCAN = os.path.expanduser(
    "~/workspace/bannon-model-sweep/scan-seam/work/scan_seam.py")
GATE = os.path.expanduser("~/workspace/bannon-era-fix/gate_crush.py")
REPAIR = os.path.join(WORK, "repair_seams_general.py")
RENDER = os.path.join(WORK, "render_one.sh")
CROPS = os.path.join(WORK, "make_crops.py")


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


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--start", type=int, default=0)
    ap.add_argument("--count", type=int, default=0)
    args = ap.parse_args()

    os.makedirs(RENDERS, exist_ok=True)
    os.makedirs(FIXED, exist_ok=True)
    targets = json.load(open(os.path.join(WORK, "targets_b02.json")))
    results_path = os.path.join(WORK, "results.jsonl")
    done = set()
    if os.path.exists(results_path):
        for l in open(results_path):
            try:
                done.add(json.loads(l)["shipped"])
            except Exception:
                pass
    todo = [t for t in targets if t["shipped"] not in done]
    if args.count:
        todo = todo[args.start:args.start + args.count]
    elif args.start:
        todo = todo[args.start:]
    print(f"targets={len(targets)} done={len(done)} this run={len(todo)}",
          flush=True)

    out = open(results_path, "a")
    for t in todo:
        shipped, sha = t["shipped"], t["sha"]
        s = slug(shipped)
        rec = {"shipped": shipped, "sha": sha, "slug": s}
        print(f"\n=== {shipped} ===", flush=True)
        try:
            before = os.path.join(WORK, "cur_before.glb")
            fixed = os.path.join(FIXED, s + ".glb")
            if os.path.exists(before):
                os.remove(before)
            for attempt in range(3):
                download(shipped, before)
                if git_hash(before) == sha:
                    break
                if attempt == 2:
                    raise RuntimeError(
                        f"SHA mismatch: {git_hash(before)[:8]} vs {sha[:8]}")
            print("  fetched + SHA verified", flush=True)
            rb = scan(before, shipped)
            rec["scan_before"] = seam_summary(rb)
            rec["flips_before"] = rb.get("total_flips")
            gb = gate(before)
            rec["gate_before"] = gb
            print(f"  scan before: {len(rec['scan_before'])} coincident "
                  f"pairs, flips={rb.get('total_flips')}, "
                  f"gate exit={gb['exit']}", flush=True)
            p = run([RENDER, before, RENDERS, s + "_before"], timeout=3600)
            if p.returncode != 0:
                raise RuntimeError("before render failed: " +
                                   (p.stderr or p.stdout)[-300:])
            print("  rendered before", flush=True)
            # copy to fixed location, then repair in place
            subprocess.run(["cp", before, fixed], check=True)
            p = run([sys.executable, REPAIR, fixed, shipped, "--dry-run"],
                    timeout=600)
            rec["repair_dry"] = (p.stdout + p.stderr)[-2000:]
            if p.returncode != 0:
                raise RuntimeError("repair dry-run failed: " +
                                   (p.stderr or p.stdout)[-300:])
            p = run([sys.executable, REPAIR, fixed, shipped], timeout=900)
            rec["repair_log"] = (p.stdout + p.stderr)[-2000:]
            if p.returncode != 0:
                raise RuntimeError("repair failed: " +
                                   (p.stderr or p.stdout)[-300:])
            print("  repaired", flush=True)
            ra = scan(fixed, shipped)
            rec["scan_after"] = seam_summary(ra)
            rec["flips_after"] = ra.get("total_flips")
            ga = gate(fixed)
            rec["gate_after"] = ga
            # threshold check on every pair that qualified BEFORE
            still_bad = [pr for pr, v in rec["scan_before"].items()
                         if v["qual"] and (pr not in rec["scan_after"]
                         or rec["scan_after"][pr]["mean"] > 2.0
                         or rec["scan_after"][pr]["max"] > 5.0)]
            rec["pairs_still_qualifying"] = still_bad
            print(f"  scan after: flips={ra.get('total_flips')}, "
                  f"gate exit={ga['exit']}, still_bad={still_bad}",
                  flush=True)
            p = run([RENDER, fixed, RENDERS, s + "_after"], timeout=3600)
            if p.returncode != 0:
                raise RuntimeError("after render failed: " +
                                   (p.stderr or p.stdout)[-300:])
            for tag in ("before", "after"):
                for view in ("front", "threeq"):
                    png = os.path.join(RENDERS,
                                       f"{s}_{tag}_idle_{view}.png")
                    if os.path.exists(png):
                        run([sys.executable, CROPS, png,
                             os.path.join(RENDERS, f"{s}_{tag}_{view}")],
                            timeout=300)
            print("  rendered after + crops", flush=True)
            rec["status"] = ("MECHANICAL_OK" if not still_bad
                             else "GAP_STILL_OPEN")
            rec["fixed_local"] = fixed
        except Exception as e:
            rec["status"] = "ERROR"
            rec["error"] = f"{type(e).__name__}: {e}"
            print(f"  ERROR: {e}", flush=True)
        finally:
            for tmp in (os.path.join(WORK, "cur_before.glb"),):
                try:
                    os.remove(tmp)
                except OSError:
                    pass
        out.write(json.dumps(rec) + "\n")
        out.flush()
        print(f"  -> {rec['status']}", flush=True)
    print("DONE", flush=True)


if __name__ == "__main__":
    main()
