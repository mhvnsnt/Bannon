#!/usr/bin/env python3
"""Download the .mdl files listed in manifest.json from the western-heart
repo (muse/koc2-raw). Verifies by parsing each file with koc2_mdl_parse
(structure check) — a truncated/corrupt download fails the parse.

Usage: download_mdl.py
Writes mdl/fileNNNNN.bin + download_report.json.
"""
import json
import os
import subprocess
import sys

sys.path.insert(0, "/home/hatch/workspace/nakamura-side-by-side/work/koc2-model")
from koc2_mdl_parse import parse_file  # noqa: E402

BASE = ("https://raw.githubusercontent.com/mhvnsnt/western-heart/muse/koc2-raw"
        "/raw/king-of-colosseum-2/jp/kc2fire001/file%05d.bin")
OUT = "mdl"
os.makedirs(OUT, exist_ok=True)


def download(idx, tries=3):
    path = os.path.join(OUT, f"file{idx:05d}.bin")
    if os.path.exists(path) and os.path.getsize(path) > 0:
        return path, "cached"
    url = BASE % idx
    for t in range(tries):
        r = subprocess.run(["curl", "-s", "-f", "-o", path, url],
                           capture_output=True, text=True)
        if r.returncode == 0 and os.path.getsize(path) > 0:
            return path, "downloaded"
    return path, "FAILED"


def main():
    man = json.load(open("manifest.json"))
    wanted = set()
    for e in man:
        wanted.add(e["face_file"])
        wanted.add(e["body_file"])
        if e["costume_file"] is not None:
            wanted.add(e["costume_file"])
    wanted = sorted(wanted)
    print(f"{len(wanted)} distinct files to fetch")
    report = {}
    failed = []
    for i, idx in enumerate(wanted):
        path, how = download(idx)
        try:
            m = parse_file(path)
            nsec = len(m["sections"])
            nv = sum(len(p["verts"]) for s in m["sections"] for p in s["packets"])
            report[idx] = {"file": path, "bytes": m["size"], "sections": nsec,
                           "verts": nv, "how": how}
        except Exception as ex:
            report[idx] = {"file": path, "how": how, "error": str(ex)[:200]}
            failed.append(idx)
        if (i + 1) % 50 == 0:
            print(f"  {i + 1}/{len(wanted)} done, {len(failed)} failed")
    json.dump(report, open("download_report.json", "w"), indent=1)
    print(f"done: {len(wanted) - len(failed)}/{len(wanted)} parsed OK")
    if failed:
        print("FAILED:", failed)


if __name__ == "__main__":
    main()
