#!/usr/bin/env python3
"""Append the morphs brick byte-identically to BANNON_v150.html
and BANNON_v150.src.html. Run from the repo root. Idempotent: skips the
brick if its marker is already present.

Named append_bricks_morphs.py on purpose: PR #174's append_bricks.py
covers the first five bricks, the creation stream's
append_bricks_creation.py covers the creation brick, the modes stream's
append_bricks_modes.py covers the four modes bricks, the body-morph
stream's append_bricks_bodymorphs.py covers the body-morph brick, and
the customization stream's append_bricks_customize.py covers the
customize engine — separate filenames avoid merge conflicts between
streams landing the same path.

Uses the brick's ACTUAL marker string (see append_bricks_modes.py for the
note on PR #174's marker bug: filename-derived markers with underscores
never match the bricks' space-separated comments).

Load order: BANNON_MORPHS registers its providers with BANNON_CUSTOMIZE
at load, so the customize brick must come FIRST in the engine file. The
brick also retries on DOMContentLoaded and exposes BANNON_MORPHS.register()
for late registration, so order is a soft requirement, not a hard one.
"""
import hashlib, os

BRICKS = [
    # (brick path, exact marker string at the top of the brick file)
    ("tools/bricks-2k26/BANNON_MORPHS.html", "<!-- BANNON · MORPHS"),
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
