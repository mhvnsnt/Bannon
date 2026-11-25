#!/usr/bin/env python3
"""Rebuild every chunked binary in this directory from its .b64.* pieces.

Each file has a <name>.manifest.json (original name, size, sha256, piece list)
and one or more <name>.b64.NN base64 chunks. Run from the directory holding
the chunks:  python3 decode-all.py
Verifies every rebuilt file's SHA-256 against its manifest.
"""
import base64
import hashlib
import json
import os
import sys


def main():
    here = os.path.dirname(os.path.abspath(__file__))
    manifests = sorted(f for f in os.listdir(here) if f.endswith(".manifest.json"))
    if not manifests:
        print("no .manifest.json files found")
        return 1
    failed = []
    for m in manifests:
        with open(os.path.join(here, m)) as f:
            man = json.load(f)
        name, want = man["original"], man["sha256"]
        h = hashlib.sha256()
        with open(os.path.join(here, name), "wb") as out:
            for piece in man["pieces"]:
                with open(os.path.join(here, piece), "rb") as pf:
                    data = base64.b64decode(pf.read())
                h.update(data)
                out.write(data)
        got = h.hexdigest()
        status = "OK" if got == want else f"MISMATCH got={got}"
        print(f"{name}: {status}")
        if got != want:
            failed.append(name)
    if failed:
        print(f"FAILED: {len(failed)} files")
        return 1
    print(f"all {len(manifests)} files rebuilt + verified")
    return 0


if __name__ == "__main__":
    sys.exit(main())
