#!/usr/bin/env python3
"""Resume-loop for the 3 truncated MediaFire downloads.

MediaFire keeps cutting the connection (curl rc=18) after ~0.4-0.9 MB per
attempt, but -C - resume makes progress each round. Re-runs download_wave.py
for the 3 keys (fresh direct link each round) and archive-tests after each
round until all 3 pass, max 12 rounds.
"""
import os
import subprocess
import sys

HERE = os.path.expanduser("~/workspace/bannon-nxt-hunt")
DL = os.path.join(HERE, "downloads")
EXTRACT_RAR = os.path.expanduser("~/workspace/bannon-gta-convert/extract-rar.js")

FILES = {
    "harper_bladez": ("LUKE_HARPER_by_bladez_2K24", "zip"),
    "brodie_don_grix": ("BRODIE_LEE_DON_by_Grix_2K19", "rar"),
    "big_e_12": ("BIG_E_12_by_brad_2K24", "rar"),
}


def test(name, kind):
    path = os.path.join(DL, name)
    if kind == "zip":
        r = subprocess.run(["unzip", "-t", path],
                           capture_output=True, text=True)
        return r.returncode == 0
    # rar: extract to a scratch dir; success == intact
    scratch = os.path.join("/tmp", "rar-test-" + name)
    subprocess.run(["rm", "-rf", scratch], capture_output=True)
    r = subprocess.run(["node", EXTRACT_RAR, path, scratch],
                       capture_output=True, text=True)
    subprocess.run(["rm", "-rf", scratch], capture_output=True)
    return r.returncode == 0


def main():
    pending = set(FILES)
    for rnd in range(1, 13):
        if not pending:
            break
        print(f"--- round {rnd}: pending {sorted(pending)}", flush=True)
        r = subprocess.run([sys.executable, os.path.join(HERE, "download_wave.py")]
                           + sorted(pending),
                           capture_output=True, text=True)
        print(r.stdout[-1500:], flush=True)
        for key in sorted(pending):
            name, kind = FILES[key]
            sz = os.path.getsize(os.path.join(DL, name))
            ok = test(name, kind)
            print(f"  {key}: {sz} bytes, archive test {'PASS' if ok else 'FAIL'}",
                  flush=True)
            if ok:
                pending.discard(key)
    print("RESULT:", "ALL OK" if not pending else f"STILL FAILING: {sorted(pending)}",
          flush=True)


if __name__ == "__main__":
    main()
