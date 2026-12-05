#!/usr/bin/env python3
"""run_chunk.py — run fix_one.py over a list of shipped paths, skipping
files already recorded in results.jsonl (resume-safe).

Usage: run_chunk.py <results.jsonl> <shipped1> [shipped2 ...]
Prints a one-line summary per file. Exit 0 if all attempted files
ended FIXED/NEEDS_REVIEW; 1 if any BLOCKED.
"""
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))


def main():
    results = sys.argv[1]
    shipped_list = sys.argv[2:]
    done = set()
    if os.path.exists(results):
        for line in open(results):
            try:
                r = json.loads(line)
                done.add(r["shipped"])
            except Exception:
                pass
    print(f"resume: {len(done)} already recorded", flush=True)
    n_blocked = 0
    for shipped in shipped_list:
        if shipped in done:
            print(f"SKIP (recorded): {shipped}", flush=True)
            continue
        print(f"=== {shipped}", flush=True)
        p = subprocess.run(
            ["python3", os.path.join(HERE, "fix_one.py"), shipped,
             "--results", results],
            capture_output=False)
        # read back the record just written
        try:
            last = json.loads(open(results).readlines()[-1])
            print(f"--> {shipped}: {last.get('status')} "
                  f"{last.get('status_detail', '')} "
                  f"{last.get('error', '')}", flush=True)
            if last.get("status") == "BLOCKED":
                n_blocked += 1
        except Exception as e:
            print(f"--> {shipped}: NO RECORD ({e})", flush=True)
            n_blocked += 1
    print(f"chunk done: {len(shipped_list)} attempted, "
          f"{n_blocked} blocked", flush=True)
    return 1 if n_blocked else 0


if __name__ == "__main__":
    sys.exit(main())
