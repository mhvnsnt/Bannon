#!/usr/bin/env python3
"""rerepair.py — re-repair files from pristine bytes with extra pairs.

For files whose first repair left a non-qualifying pair with a real
>5mm opening (S1 mean screen missed it). Re-fetches the shipped blob,
SHA-verifies, repairs with --extra pairs, re-scans, re-gates, re-renders,
and updates results.jsonl (eyecheck cleared for a fresh eye-check).
Removes the file's old blob entry from push_blobs.jsonl so the next
upload_blobs.py run re-uploads the new bytes.

Usage: rerepair.py <slug> [<slug> ...]
Extra pairs per slug are in EXTRA below.
"""
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
F02 = os.path.dirname(HERE)
GH = os.path.expanduser("~/workspace/bannon-merge-coordinator/gh.sh")
SCAN = os.path.expanduser("~/workspace/bannon-model-sweep/scan-seam/work/scan_seam.py")
GATE = os.path.expanduser("~/workspace/bannon-era-fix/gate_crush.py")

EXTRA = {
    "2k26__machine_tiger__machine_tiger_kawada": [
        "sub00_yCS_skin <> sub01_yCS_skin",
        "sub03_yCS_skin <> sub05_yCS_skin",
    ],
    "2k19__kenji_bamboo__kenji_bamboo_default": [
        "sub03_yCS_skin <> sub05_yCS_skin",
    ],
    "2k19__takeshi_rikio__takeshi_rikio_default": [
        "sub03_yCS_skin <> sub05_yCS_skin",
    ],
    "2k19__forest_isle__forest_isle_default": [
        "sub10_yCS_skin <> sub12_yCS_skin",
    ],
    # repair-induced regression: the neck + torso/arm bands pulled the two
    # sides of this non-qualifying neck/delt pair apart (0.55 -> 2.18mm).
    # Repairing it directly (neck 50/50) closes it to ~0.
    "2k19__shipwright__shipwright_alt1": [
        "sub00_yCS_skin <> sub03_yCS_skin",
    ],
    "2k19__shipwright__shipwright_default": [
        "sub00_yCS_skin <> sub03_yCS_skin",
    ],
}


def slug(shipped):
    n = shipped
    for prefix in ("assets/models/", "assets/characters/"):
        if n.startswith(prefix):
            n = n[len(prefix):]
            break
    return n.replace("/", "__").replace(".glb", "")


def run(cmd, **kw):
    return subprocess.run(cmd, capture_output=True, text=True, **kw)


def main():
    targets = json.load(open(os.path.join(HERE, "targets_b02.json")))
    by_slug = {slug(t["shipped"]): t for t in targets}
    slugs = sys.argv[1:]
    for s in slugs:
        t = by_slug[s]
        shipped = t["shipped"]
        exp_sha = t["sha"]
        print(f"\n=== {s} ===", flush=True)
        # fetch + verify (binary-safe: stdout straight to file, like run_batch)
        tmp = os.path.join(HERE, f"rerepair_{s}.glb")
        ok = False
        for attempt in range(3):
            with open(tmp, "wb") as f:
                p = subprocess.run(
                    [GH, "api", "-H", "Accept: application/vnd.github.raw",
                     f"repos/mhvnsnt/Bannon/contents/{shipped}?ref=main"],
                    stdout=f, stderr=subprocess.PIPE, timeout=600)
            if p.returncode == 0:
                h = run(["git", "hash-object", tmp]).stdout.strip()
                if h == exp_sha:
                    ok = True
                    break
                print(f"  SHA mismatch {h[:8]} vs {exp_sha[:8]}, retrying",
                      flush=True)
            else:
                print(f"  fetch attempt {attempt + 1} failed, retrying",
                      flush=True)
        assert ok, f"fetch/SHA failed for {s}"
        print("  fetched + SHA verified", flush=True)
        # repair (dry then real)
        extra = EXTRA[s]
        dry = run([sys.executable, os.path.join(HERE, "repair_seams_general.py"),
                   tmp, shipped, "--dry-run", "--extra", *extra])
        print("  dry run ok" if dry.returncode == 0 else dry.stdout + dry.stderr,
              flush=True)
        real = run([sys.executable, os.path.join(HERE, "repair_seams_general.py"),
                    tmp, shipped, "--extra", *extra])
        assert real.returncode == 0, real.stderr
        print("  repaired:", real.stdout.strip().splitlines()[-1], flush=True)
        # scan after + gate
        sp = run([sys.executable, SCAN, tmp, "--shipped", shipped])
        scan = json.loads(sp.stdout)
        g = run([sys.executable, GATE, tmp])
        print(f"  scan after: flips={scan['total_flips']}, gate exit={g.returncode}",
              flush=True)
        after = {}
        for p in scan["pairs"]:
            if p["seam_class"] == "coincident":
                after[p["pair"]] = {"mean": p["mean_gap_mm"],
                                    "max": p["max_gap_mm"],
                                    "n": p["n_seam_verts"],
                                    "qual": p["mean_gap_mm"] > 2.0
                                    and p["max_gap_mm"] > 5.0}
        worst = max((v["max"] for v in after.values()), default=0)
        print(f"  worst coincident max after: {worst:.2f}mm", flush=True)
        for p, v in sorted(after.items()):
            print(f"    {p}: {v['mean']}/{v['max']}", flush=True)
        # move into fixed/ and render
        fixed = os.path.join(HERE, "fixed", s + ".glb")
        os.rename(tmp, fixed)
        rr = run([os.path.join(HERE, "render_one.sh"), fixed,
                  os.path.join(F02, "renders"), s + "_after"])
        assert rr.returncode == 0, rr.stderr[-500:]
        for view in ("front", "threeq"):
            run([sys.executable, os.path.join(HERE, "make_crops.py"),
                 os.path.join(F02, "renders", f"{s}_after_idle_{view}.png"),
                 os.path.join(F02, "renders", f"{s}_after_{view}")])
        print("  rendered after + crops", flush=True)
        # update results record
        recs = [json.loads(l) for l in open(os.path.join(HERE, "results.jsonl"))]
        with open(os.path.join(HERE, "results.jsonl"), "w") as f:
            for r in recs:
                if r["slug"] == s:
                    r["scan_after"] = after
                    r["flips_after"] = scan["total_flips"]
                    r["gate_after"] = g.returncode
                    r["repair_log"] = (r.get("repair_log", "") +
                                       "\nRE-REPAIR:\n" + real.stdout)
                    r["repair_note"] = (
                        "RE-REPAIR with extra pairs " + ", ".join(extra) +
                        " (non-qualifying pairs with real >5mm openings "
                        "the S1 mean screen missed).")
                    r.pop("eyecheck", None)
                f.write(json.dumps(r) + "\n")
        # drop old blob entry so upload re-uploads
        pb = os.path.join(HERE, "push_blobs.jsonl")
        if os.path.exists(pb):
            lines = [json.loads(l) for l in open(pb)]
            lines = [x for x in lines if x.get("slug") != s
                     and x.get("path") != shipped]
            with open(pb, "w") as f:
                for x in lines:
                    f.write(json.dumps(x) + "\n")
        # remove from eyecheck pass list (needs fresh eye-check)
        ep = os.path.join(HERE, "eyecheck_pass.txt")
        if os.path.exists(ep):
            keep = [l for l in open(ep) if l.strip() != s]
            open(ep, "w").writelines(keep)
        print(f"  -> RE-REPAIRED, awaiting eye-check", flush=True)
    print("\nDONE")


if __name__ == "__main__":
    main()
