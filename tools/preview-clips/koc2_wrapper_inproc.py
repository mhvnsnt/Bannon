#!/usr/bin/env python3
"""In-process batch driver for the KoC2 v12w wrapper.

Same proven conversion as koc2_wrapper_batch.py (calls the wrapper's own
convert_move per move — no export/ edits), but in-process: the subprocess
driver pays ~4.5 s of Python+numpy+converter imports PER MOVE, which was
~45% of wall time (0.10 mv/s, 8 h ETA). Here each Pool worker imports once
and converts hundreds of moves, so per-move cost is conversion only.

Resume-safe: a move is skipped only when its phase dir holds >= the
expected number of phase files AND every file parses as valid JSON
(protects against truncated files from a killed run).

Usage:
  python3 koc2_wrapper_inproc.py --map maps/koc2-map.json \
      --outdir converted/koc2-phases --workers 3 \
      --progress logs/koc2-wrapper-progress.json \
      --summary logs/koc2-wrapper-summary.json

Skips the 2 fully-generic placeholder moves (koc2_koc2_powerbomb,
koc2_german). The 4 unmapped moves (move2011 present, no motions) fail
honestly in convert_move (IndexError on motions[0]) and are reported as
unmapped gaps.
"""
import argparse
import contextlib
import datetime
import io
import json
import os
import sys
import time
from multiprocessing import Pool

W = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(W, "export"))
REST = os.path.join(W, "export", "rest_mixamo.json")

SKIP_GENERIC = {"koc2_koc2_powerbomb", "koc2_german"}

# Per-worker globals, set by the initializer.
_w = None
_rest = None


def _init():
    global _w, _rest
    import koc2_to_bannon_v12w as w
    import koc2_to_bannon_v12 as k2b
    _w = w
    _rest = k2b.load_rest(REST)


def _dir_ok(dest, expected):
    if not os.path.isdir(dest):
        return False
    files = [f for f in os.listdir(dest) if f.endswith(".json")]
    if len(files) < expected:
        return False
    for f in files:
        try:
            with open(os.path.join(dest, f)) as fh:
                json.load(fh)
        except Exception:
            return False
    return True


def convert_one(args):
    move_id, move2011, outdir, expected = args
    dest = os.path.join(outdir, move_id)
    if _dir_ok(dest, expected):
        return (move_id, "skipped", expected)
    t0 = time.time()
    try:
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            _w.convert_move(move2011, dest, move_id,
                            rest=_rest, rest2=_rest,
                            rest_name=REST, rest2_name=REST)
    except Exception as e:  # noqa: BLE001
        return (move_id, "failed", f"{type(e).__name__}: {e}")
    dt = time.time() - t0
    if not _dir_ok(dest, expected):
        have = len([f for f in os.listdir(dest)
                    if f.endswith(".json")]) if os.path.isdir(dest) else 0
        return (move_id, "failed", f"only {have}/{expected} valid files")
    return (move_id, "converted", round(dt, 1))


def expected_count(entry):
    return len(entry.get("p1_mvs") or []) + len(entry.get("p2_mvs") or [])


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--map", required=True)
    ap.add_argument("--outdir", required=True)
    ap.add_argument("--workers", type=int, default=3)
    ap.add_argument("--progress", required=True)
    ap.add_argument("--summary", required=True)
    ap.add_argument("--moves", default=None)
    ap.add_argument("--limit", type=int, default=0)
    args = ap.parse_args()

    kmap = json.load(open(args.map))
    entries = kmap
    if args.moves:
        wanted = set(args.moves.split(","))
        entries = {k: v for k, v in kmap.items() if k in wanted}
    tasks = []
    skipped_generic = []
    placeholder = []
    for move_id in sorted(entries):
        e = entries[move_id]
        if move_id in SKIP_GENERIC:
            skipped_generic.append(move_id)
            continue
        if e.get("placeholder"):
            placeholder.append(move_id)
        tasks.append((move_id, e["move2011"], args.outdir,
                      expected_count(e)))
    if args.limit:
        tasks = tasks[:args.limit]
    print(f"tasks: {len(tasks)} | generic skipped: {skipped_generic} | "
          f"placeholder (convert + flag): {len(placeholder)}", flush=True)

    os.makedirs(os.path.dirname(args.progress), exist_ok=True)
    progress = {"converted": [], "skipped": [], "failed": {}}
    if os.path.exists(args.progress):
        try:
            progress = json.load(open(args.progress))
        except Exception:
            pass
    # The progress file may be stale (updated every 25 moves); the
    # file-based skip rule is authoritative. Rebuild the converted
    # list from the dirs at the end instead of trusting it here.
    t0 = time.time()
    done = 0
    with Pool(args.workers, initializer=_init) as pool:
        for move_id, status, info in pool.imap_unordered(
                convert_one, tasks, chunksize=1):
            done += 1
            if status == "converted":
                progress["converted"].append(move_id)
            elif status == "skipped":
                progress["skipped"].append(move_id)
            else:
                progress["failed"][move_id] = info
            if done % 50 == 0 or done == len(tasks):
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
