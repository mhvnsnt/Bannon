#!/usr/bin/env python3
"""Re-convert the 119 flipped 2K26 GLBs with the FIXED converter from
PR #198 (branch muse/joemashups-2k26 @ 945cd42354).

Index-driven: reads jobs.json (built from bannon-2k26-models/converted/
index.json — 80 character GLBs + 39 arena GLBs), re-converts each from its
recorded .mcd sources with fixed-tools/mcd.py + mcd2glb.py (byte-identical
to the PR #198 branch copies, md5-verified at fetch time).

Checkpointed + resumable: each batch writes checkpoints/batch_<N>.json;
already-converted GLBs (present in out/ with matching checkpoint record)
are skipped on re-run. Run in small batches (disk is tight).

Usage:
  python3 reconvert.py --batch 0 --batches 6     # batch 0 of 6 (~20 GLBs)
  python3 reconvert.py --only cody_rhodes/default_attire   # single job
  python3 reconvert.py --list                    # show the job list
"""
import argparse, hashlib, json, os, sys, time

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, "fixed-tools"))
from mcd import MCD
from mcd2glb import build_glb

MODELS = os.path.expanduser("~/workspace/bannon-2k26-models")
PULL = os.path.join(MODELS, "mcd-pull", "all")
OLD = os.path.join(MODELS, "converted")
OUT = os.path.join(HERE, "out")


def md5(path):
    h = hashlib.md5()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def load_jobs():
    jobs = json.load(open(os.path.join(HERE, "jobs.json")))
    # jobs.json rows: [kind, slug, attire, glb_rel, files]
    return jobs


def convert_one(job):
    kind, slug, att, glb_rel, files = job
    srcs = [os.path.join(PULL, f) for f in files]
    for s in srcs:
        if not os.path.exists(s):
            raise FileNotFoundError(s)
    out = os.path.join(OUT, glb_rel)
    os.makedirs(os.path.dirname(out), exist_ok=True)
    name = slug or os.path.splitext(os.path.basename(glb_rel))[0]
    t0 = time.time()
    mcds = [MCD(p) for p in srcs]
    _, nm, nv, tris = build_glb(mcds, out, name)
    dt = time.time() - t0
    rec = {"glb": glb_rel, "kind": kind, "slug": slug, "attire": att,
           "meshes": nm, "verts": nv, "tris": tris,
           "bytes": os.path.getsize(out), "md5": md5(out),
           "files": files, "seconds": round(dt, 1)}
    return rec


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--batch", type=int, default=None)
    ap.add_argument("--batches", type=int, default=6)
    ap.add_argument("--only", default=None,
                    help="single job key: slug/attire or arena glb name")
    ap.add_argument("--list", action="store_true")
    args = ap.parse_args()

    jobs = load_jobs()
    if args.list:
        for i, j in enumerate(jobs):
            print(f"{i:3d} {j[0]:6s} {j[3]}")
        print(f"{len(jobs)} jobs")
        return

    if args.only:
        sel = [j for j in jobs
               if (j[1] and j[2] and f"{j[1]}/{j[2]}" == args.only)
               or j[3].endswith(args.only)]
        if not sel:
            print(f"no job matches {args.only!r}")
            sys.exit(2)
        jobs = sel
        batch_no = "single"
    else:
        n = len(jobs)
        per = (n + args.batches - 1) // args.batches
        lo = args.batch * per
        hi = min(n, lo + per)
        jobs = jobs[lo:hi]
        batch_no = args.batch
        print(f"batch {args.batch}/{args.batches}: jobs {lo}..{hi-1} "
              f"({len(jobs)} GLBs)")

    ckpt_dir = os.path.join(HERE, "checkpoints")
    os.makedirs(ckpt_dir, exist_ok=True)
    ckpt_path = os.path.join(ckpt_dir, f"batch_{batch_no}.json")
    done = {}
    if os.path.exists(ckpt_path):
        done = {r["glb"]: r for r in
                json.load(open(ckpt_path)).get("results", [])}
        print(f"resuming: {len(done)} already done in this batch")

    results = list(done.values())
    failures = []
    for job in jobs:
        glb_rel = job[3]
        if glb_rel in done and os.path.exists(os.path.join(OUT, glb_rel)):
            print(f"SKIP {glb_rel} (checkpointed)")
            continue
        try:
            rec = convert_one(job)
            results.append(rec)
            print(f"OK   {glb_rel}: {rec['meshes']} meshes "
                  f"{rec['verts']} verts {rec['tris']} tris "
                  f"{rec['bytes']//1024}K ({rec['seconds']}s)", flush=True)
        except Exception as e:
            failures.append({"glb": glb_rel, "error": repr(e)})
            print(f"FAIL {glb_rel}: {e!r}", flush=True)
        # checkpoint after EVERY job (restarts kill long runs)
        json.dump({"batch": batch_no, "results": results,
                   "failures": failures},
                  open(ckpt_path, "w"), indent=1)
    print(f"BATCH {batch_no} DONE: {len(results)} ok, "
          f"{len(failures)} failed")
    if failures:
        for f in failures:
            print("  FAIL:", f["glb"], f["error"])


if __name__ == "__main__":
    main()
