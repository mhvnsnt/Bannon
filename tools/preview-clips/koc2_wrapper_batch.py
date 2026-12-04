#!/usr/bin/env python3
"""Batch driver for the KoC2 v12w wrapper (export/koc2_to_bannon_v12w.py).

Converts every mapped KoC2 move into per-move phase dirs under
converted/koc2-phases/<move_id>/, one file per motion (mvs_NNNNN.json,
or phase labels for 6-motion moves). Parallel (-P workers), resume-safe
(a move is skipped when its phase dir already holds >= the expected
number of phase files), checkpointed per move.

Usage:
  python3 koc2_wrapper_batch.py --map maps/koc2-map.json \
      --outdir converted/koc2-phases --workers 2 \
      --progress logs/koc2-wrapper-progress.json \
      --summary logs/koc2-wrapper-summary.json [--moves a,b,c] [--limit N]

Skips: the 2 fully-generic placeholder moves (koc2_koc2_powerbomb,
koc2_german) and the 4 unmapped moves (no motions). The other 26
placeholder-flagged moves ARE converted (their throw phases are real)
and flagged in the summary.
"""
import argparse
import datetime
import json
import os
import subprocess
import sys
import time
from multiprocessing import Pool

W = os.path.dirname(os.path.abspath(__file__))
WRAPPER = os.path.join(W, "export", "koc2_to_bannon_v12w.py")
REST = os.path.join(W, "export", "rest_mixamo.json")

SKIP_GENERIC = {"koc2_koc2_powerbomb", "koc2_german"}


def expected_count(entry):
    return len(entry.get("p1_mvs") or []) + len(entry.get("p2_mvs") or [])


def convert_one(args):
    move_id, move2011, outdir, expected = args
    dest = os.path.join(outdir, move_id)
    if os.path.isdir(dest):
        have = [f for f in os.listdir(dest) if f.endswith(".json")]
        if len(have) >= expected:
            return (move_id, "skipped", len(have))
    cmd = [sys.executable, WRAPPER, "--move", str(move2011),
           "--outdir", dest, "--name", move_id, "--rest", REST]
    t0 = time.time()
    try:
        r = subprocess.run(cmd, capture_output=True, text=True,
                           timeout=600)
    except subprocess.TimeoutExpired:
        return (move_id, "failed", "timeout 600s")
    dt = time.time() - t0
    if r.returncode != 0:
        tail = (r.stderr or r.stdout or "").strip().splitlines()
        return (move_id, "failed",
                "; ".join(tail[-3:]) if tail else f"rc={r.returncode}")
    have = [f for f in os.listdir(dest) if f.endswith(".json")] \
        if os.path.isdir(dest) else []
    if len(have) < expected:
        return (move_id, "failed",
                f"only {len(have)}/{expected} phase files")
    return (move_id, "converted", round(dt, 1))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--map", required=True)
    ap.add_argument("--outdir", required=True)
    ap.add_argument("--workers", type=int, default=2)
    ap.add_argument("--progress", required=True)
    ap.add_argument("--summary", required=True)
    ap.add_argument("--moves", default=None,
                    help="comma-separated move_ids (default: all)")
    ap.add_argument("--limit", type=int, default=0)
    args = ap.parse_args()

    kmap = json.load(open(args.map))
    if args.moves:
        wanted = set(args.moves.split(","))
        entries = {k: v for k, v in kmap.items() if k in wanted}
    else:
        entries = kmap
    tasks = []
    skipped_generic = []
    skipped_unmapped = []
    placeholder = []
    for move_id in sorted(entries):
        e = entries[move_id]
        if move_id in SKIP_GENERIC:
            skipped_generic.append(move_id)
            continue
        if not e.get("move2011"):
            skipped_unmapped.append(move_id)
            continue
        if e.get("placeholder"):
            placeholder.append(move_id)
        tasks.append((move_id, e["move2011"], args.outdir,
                      expected_count(e)))
    if args.limit:
        tasks = tasks[:args.limit]
    print(f"tasks: {len(tasks)} | generic skipped: {skipped_generic} | "
          f"unmapped skipped: {skipped_unmapped} | placeholder (convert "
          f"+ flag): {len(placeholder)}", flush=True)

    os.makedirs(os.path.dirname(args.progress), exist_ok=True)
    progress = {"converted": [], "skipped": [], "failed": {}}
    if os.path.exists(args.progress):
        try:
            progress = json.load(open(args.progress))
        except Exception:
            pass
    t0 = time.time()
    done = 0
    with Pool(args.workers) as pool:
        for move_id, status, info in pool.imap_unordered(
                convert_one, tasks, chunksize=1):
            done += 1
            if status == "converted":
                progress["converted"].append(move_id)
            elif status == "skipped":
                progress["skipped"].append(move_id)
            else:
                progress["failed"][move_id] = info
            if done % 25 == 0 or done == len(tasks):
                json.dump(progress, open(args.progress, "w"), indent=1)
                el = time.time() - t0
                rate = done / max(el, 1)
                eta = (len(tasks) - done) / max(rate, 0.01)
                print(f"[{done}/{len(tasks)}] conv "
                      f"{len(progress['converted'])} skip "
                      f"{len(progress['skipped'])} fail "
                      f"{len(progress['failed'])} | {rate:.2f} mv/s | "
                      f"ETA {eta/60:.0f} min", flush=True)
    json.dump(progress, open(args.progress, "w"), indent=1)
    summary = {
        "total": len(tasks),
        "converted": len(progress["converted"]),
        "skipped": len(progress["skipped"]),
        "failed": len(progress["failed"]),
        "failed_moves": progress["failed"],
        "skipped_generic": skipped_generic,
        "skipped_unmapped": skipped_unmapped,
        "placeholder_converted": placeholder,
        "elapsed_s": round(time.time() - t0, 1),
        "finished": datetime.datetime.now().isoformat(timespec="seconds"),
    }
    json.dump(summary, open(args.summary, "w"), indent=1)
    print(f"WRAPPER BATCH DONE: {summary['converted']} converted, "
          f"{summary['skipped']} skipped, {summary['failed']} failed "
          f"in {summary['elapsed_s']/60:.1f} min", flush=True)
    return 0 if summary["failed"] == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
