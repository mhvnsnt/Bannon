#!/usr/bin/env python3
"""Append the 2K26-everything bricks byte-identically to BANNON_v150.html and
BANNON_v150.src.html. Run from the repo root, on the landing branch, AFTER the
execution-risk flag is cleared (the bricks land as files under
tools/bricks-2k26/ via the API PR; this script does the engine append as a
follow-up commit). Idempotent: skips bricks whose marker is already present.
"""
import hashlib, os, sys

BRICKS = [
    "tools/bricks-2k26/BANNON_2K26_ENTRANCE.html",
    "tools/bricks-2k26/BANNON_2K26_CHAMPIONSHIPS.html",
    "tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html",
    "tools/bricks-2k26/BANNON_2K26_CREATION_EXT.html",
    "tools/bricks-2k26/BANNON_2K26_MODES.html",
]
ENGINES = ["BANNON_v150.html", "BANNON_v150.src.html"]

def marker(path):
    return "<!-- BANNON · " + os.path.basename(path).replace("BANNON_", "").replace(".html", "")

def main():
    for eng in ENGINES:
        if not os.path.exists(eng):
            print(f"SKIP (missing): {eng}")
            continue
        text = open(eng, encoding="utf-8", errors="surrogateescape").read()
        added = []
        for b in BRICKS:
            brick = open(b, encoding="utf-8").read()
            if marker(b) in text:
                print(f"  {eng}: already has {b}")
                continue
            if not text.endswith("\n"):
                text += "\n"
            text += brick
            if not brick.endswith("\n"):
                text += "\n"
            added.append(b)
        if added:
            open(eng, "w", encoding="utf-8", errors="surrogateescape").write(text)
            print(f"  {eng}: appended {len(added)} bricks, sha256={hashlib.sha256(text.encode('utf-8', 'surrogateescape')).hexdigest()[:16]}")
        else:
            print(f"  {eng}: no changes")
    print("done — verify with: git diff --stat + node --check on extracted scripts")

if __name__ == "__main__":
    main()
