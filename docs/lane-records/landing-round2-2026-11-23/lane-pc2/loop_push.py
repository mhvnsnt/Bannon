#!/usr/bin/env python3
"""Run push_batch.py repeatedly (one slice per invocation) until WAIT
(rate window exhausted), ALL SLICES DONE, a failure, or max_slices.
Usage: loop_push.py [max_slices]   (default 4 — one window's worth)
Prints a one-line summary per slice. Exit 0 on WAIT/ALL DONE, 1 on failure.
"""
import subprocess, sys, os

LANE = os.path.expanduser("~/workspace/landing-round2-2026-11-23/lane-pc2")

def main():
    max_slices = int(sys.argv[1]) if len(sys.argv) > 1 else 4
    pushed = 0
    for i in range(max_slices):
        p = subprocess.run([sys.executable, os.path.join(LANE, "push_batch.py")],
                           capture_output=True, text=True)
        out = p.stdout + p.stderr
        print(out, end="", flush=True)
        if "ALL SLICES DONE" in out:
            print(f"LOOP: all slices done ({pushed} pushed this run)")
            return 0
        if "WAIT —" in out:
            print(f"LOOP: rate window exhausted ({pushed} pushed this run)")
            return 0
        if p.returncode != 0:
            print(f"LOOP: slice FAILED (exit {p.returncode}) — stopping")
            return 1
        pushed += 1
    print(f"LOOP: max_slices={max_slices} reached ({pushed} pushed this run)")
    return 0

if __name__ == "__main__":
    sys.exit(main())
