#!/usr/bin/env python3
"""Append the customization engine brick byte-identically to BANNON_v150.html
and BANNON_v150.src.html. Run from the repo root. Idempotent: skips the
brick if its marker is already present.

Named append_bricks_customize.py on purpose: PR #174's append_bricks.py
covers the first five bricks, the creation stream's append_bricks_creation.py
covers the creation brick, the modes stream's append_bricks_modes.py covers
the four modes bricks, and the body-morph stream's append_bricks_bodymorphs.py
covers the body-morph brick — separate filenames avoid merge conflicts
between streams landing the same path.

Uses the brick's ACTUAL marker string (see append_bricks_modes.py for the
note on PR #174's marker bug: filename-derived markers with underscores
never match the bricks' space-separated comments).
"""
import hashlib, os

BRICKS = [
    # (brick path, exact marker string at the top of the brick file)
    ("tools/bricks-2k26/BANNON_CUSTOMIZE.html", "<!-- BANNON · CUSTOMIZE"),
]
ENGINES = ["BANNON_v150.html", "BANNON_v150.src.html"]

def main():
    for eng in ENGINES:
        if not os.path.exists(eng):
            print(f"SKIP (missing): {eng}")
            continue
        text = open(eng, encoding="utf-8", errors="surrogateescape", newline="").read()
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
            open(eng, "w", encoding="utf-8", errors="surrogateescape", newline="").write(text)
            print(f"  {eng}: appended {len(added)} bricks, sha256={hashlib.sha256(text.encode('utf-8', 'surrogateescape')).hexdigest()[:16]}")
        else:
            print(f"  {eng}: no changes")
    print("done — verify with: git diff --stat + node --check on extracted scripts")

if __name__ == "__main__":
    main()
