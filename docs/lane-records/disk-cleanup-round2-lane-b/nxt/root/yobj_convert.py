#!/usr/bin/env python3
"""Convert unpacked 2K19 YOBJs to raw GLBs (one per .yobj part).

Paths contain spaces ("EMD " dir) — use pathlib, no shell basename.
Output: yobj-raw/<pac>_<stem>.glb
"""
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
PAC = os.path.join(HERE, "pac-out")
OUT = os.path.join(HERE, "yobj-raw")
CONV = os.path.join(HERE, "tools", "yobj2glb", "yobj_to_gltf.py")

PACS = ["brodie_joe_40102", "brodie_joe_40104",
        "skip_breezus_90902", "skip_breezus_90904",
        "brodie_grix_40102", "brodie_grix_40104"]


def main():
    os.makedirs(OUT, exist_ok=True)
    n_ok = n_fail = 0
    for pac in PACS:
        root = os.path.join(PAC, pac)
        for dirpath, _dirs, files in os.walk(root):
            for fn in sorted(files):
                if not fn.endswith(".yobj"):
                    continue
                src = os.path.join(dirpath, fn)
                stem = fn[:-5]
                dst = os.path.join(OUT, f"{pac}_{stem}.glb")
                r = subprocess.run([sys.executable, CONV, src, dst],
                                   capture_output=True, text=True)
                if r.returncode == 0 and os.path.exists(dst):
                    print(f"OK {pac}_{stem}: {os.path.getsize(dst)} bytes",
                          flush=True)
                    n_ok += 1
                else:
                    print(f"FAIL {pac}_{stem}: {r.stderr[-300:]}", flush=True)
                    n_fail += 1
    print(f"DONE: {n_ok} OK, {n_fail} FAIL", flush=True)


if __name__ == "__main__":
    main()
