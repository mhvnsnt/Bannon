#!/usr/bin/env python3
"""rerepair_h02.py — re-repair REGRESSION/GAP_STILL_OPEN files from pristine.

Per the shipwright lesson: if a pair worsened after repair, re-repair
with that pair included directly. Extra pairs = supplement pairs +
worsened pairs + newly-qualifying pairs from results.jsonl.

Re-fetches the shipped blob, SHA-verifies, repairs (dry + real),
re-scans ALL pairs, re-gates, re-renders after + crops, updates
results.jsonl. Clears any eyecheck flag for a fresh eye-check.

Usage: rerepair_h02.py [<slug> ...]   (no args = all REGRESSION/GAP_STILL_OPEN)
"""
import json
import os
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import run_batch_h02 as rb

WORK = rb.WORK
H02 = rb.H02


def main():
    targets = json.load(open(os.path.join(WORK, "targets_h02.json")))
    recs = rb.load_results()
    wanted = set(sys.argv[1:])
    todo = []
    for shipped, r in recs.items():
        if wanted and r["slug"] not in wanted:
            continue
        if not wanted and r.get("status") not in ("REGRESSION",
                                                  "GAP_STILL_OPEN"):
            continue
        todo.append(shipped)
    print(f"rerepair: {len(todo)} files", flush=True)
    for shipped in todo:
        t = targets[shipped]
        r = recs[shipped]
        s = r["slug"]
        print(f"\n=== {s} ===", flush=True)
        extra = [p.split("|")[0] for p in t.get("supplement", [])]
        for w in r.get("pairs_worsened", []):
            for pr in w:
                if pr not in extra:
                    extra.append(pr)
        for pr in r.get("pairs_newly_qualifying", []):
            if pr not in extra:
                extra.append(pr)
        print(f"  extra pairs: {extra}", flush=True)
        tool = rb.repair_tool_for(t.get("body_type", ""))
        tmp = os.path.join(WORK, f"rerepair_{s}.glb")
        try:
            rb.fetch_verified(shipped, t["sha"], tmp)
            print("  fetched + SHA verified", flush=True)
            cmd = [sys.executable, tool, tmp, shipped, "--dry-run"]
            if extra:
                cmd += ["--extra"] + extra
            p = rb.run(cmd, timeout=600)
            if p.returncode != 0:
                raise RuntimeError("dry-run failed: " +
                                   (p.stderr or p.stdout)[-300:])
            cmd = [sys.executable, tool, tmp, shipped]
            if extra:
                cmd += ["--extra"] + extra
            p = rb.run(cmd, timeout=900)
            r["repair_log"] = (r.get("repair_log", "") +
                               "\nRE-REPAIR:\n" + (p.stdout + p.stderr)[-2000:])
            if p.returncode != 0:
                raise RuntimeError("repair failed: " +
                                   (p.stderr or p.stdout)[-300:])
            print("  repaired", flush=True)
            ra = rb.scan(tmp, shipped)
            after = rb.seam_summary(ra)
            before = r.get("scan_before", {})
            still_bad = [pr for pr, v in before.items()
                         if v["qual"] and (pr not in after
                         or after[pr]["mean"] > 2.0
                         or after[pr]["max"] > 5.0)]
            worsened = []
            for pr, v in after.items():
                b = before.get(pr)
                if b is None:
                    continue
                if (v["mean"] > b["mean"] + 0.1 or
                        v["max"] > b["max"] + 0.5):
                    worsened.append({pr: {"before": b, "after": v}})
            new_qual = [pr for pr, v in after.items()
                        if v["qual"] and pr in before
                        and not before[pr]["qual"]]
            r["scan_after"] = after
            r["flips_after"] = ra.get("total_flips")
            r["gate_after"] = rb.gate(tmp)
            r["pairs_still_qualifying"] = still_bad
            r["pairs_worsened"] = worsened
            r["pairs_newly_qualifying"] = new_qual
            print(f"  scan after: flips={ra.get('total_flips')}, "
                  f"gate exit={r['gate_after']['exit']}, "
                  f"still_bad={still_bad}, new_qual={new_qual}, "
                  f"worsened={len(worsened)}", flush=True)
            fixed = os.path.join(rb.FIXED, s + ".glb")
            os.rename(tmp, fixed)
            rb.render_and_crops(fixed, s, "after")
            print("  rendered after + crops", flush=True)
            if still_bad or new_qual:
                r["status"] = "GAP_STILL_OPEN"
            elif worsened:
                r["status"] = "REGRESSION"
            else:
                r["status"] = "MECHANICAL_OK"
            r["fixed_local"] = fixed
            r.pop("eyecheck", None)
        except Exception as e:
            r["status"] = "ERROR"
            r["error"] = f"{type(e).__name__}: {e}"
            print(f"  ERROR: {e}", flush=True)
        finally:
            try:
                os.remove(tmp)
            except OSError:
                pass
        recs[shipped] = r
        rb.save_results(recs)
        print(f"  -> {r['status']}", flush=True)
    print("DONE", flush=True)


if __name__ == "__main__":
    main()
