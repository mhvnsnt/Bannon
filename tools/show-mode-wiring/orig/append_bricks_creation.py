#!/usr/bin/env python3
"""Append the 2K26 creation brick (stream 5, creation PR) byte-identically
to BANNON_v150.html and BANNON_v150.src.html. Run from the repo root, on
the landing branch, AFTER the execution-risk flag is cleared (the brick
lands as a file under tools/bricks-2k26/ via the API PR; this script does
the engine append as a follow-up commit). Idempotent: skips the brick if
its marker is already present.

Named append_bricks_creation.py (not append_bricks.py) on purpose: PR
#174's append_bricks.py covers the first five bricks and this stream's
append_bricks_modes.py covers the four modes bricks — three PRs landing
the same path would force merge conflicts. The append-prove lane runs
all three scripts (or merges the BRICKS lists) at append time.

Uses the brick's ACTUAL marker string (see append_bricks_modes.py for the
note on PR #174's marker bug: filename-derived markers with underscores
never match the bricks' space-separated comments).
"""
import hashlib, os

BRICKS = [
    # (brick path, exact marker string at the top of the brick file)
    ("tools/bricks-2k26/BANNON_2K26_CREATION.html", "<!-- BANNON · 2K26 CREATION"),
]
ENGINES = ["BANNON_v150.html", "BANNON_v150.src.html"]

def main():
    for eng in ENGINES:
        if not os.path.exists(eng):
            print(f"SKIP (missing): {eng}")
            continue
        text = open(eng, encoding="utf-8", errors="surrogateescape").read()
        added = []
        for b, marker in BRICKS:
            brick = open(b, encoding="utf-8").read()
            if marker in text:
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
