#!/usr/bin/env python3
"""Append the decrypted-wiring bricks byte-identically to BANNON_v150.html and
BANNON_v150.src.html. Run from the repo root, on the landing branch.

Inserts each brick BEFORE the closing </html> (the PR #196 pattern — bricks
live inside the document, not after it). Idempotent: skips a brick whose
marker string is already present. The two engines get identical bytes.

Do NOT run a plain `node scripts/build_web.cjs` after this: the build's
--check already FAILS on clean muse/web-upgrade (committed dist 65,083 lines
vs fresh 62,448 — pre-existing src/dist desync, first diff line 466). These
bricks are appended to both files by hand, like PR #196's island brick.

Uses each brick's ACTUAL marker string (see PR #210's append_bricks_creation.py
for the note on PR #174's marker bug: filename-derived markers with
underscores never match the bricks' space-separated comments).
"""
import hashlib
import os
import sys

BRICKS = [
    # (brick path, exact marker string at the top of the brick file)
    ("tools/bricks-2k26/BANNON_SDB2K26.html", "<!-- BANNON · 2K26 SDB STRINGS"),
    ("tools/bricks-2k26/BANNON_CAW2K26_PARTS.html", "<!-- BANNON · 2K26 CAW PARTS"),
    ("tools/bricks-2k26/BANNON_CLIPS2K26.html", "<!-- BANNON · 2K26 CLIPS"),
    ("tools/bricks-2k26/BANNON_ISLAND_CONTENT.html", "<!-- BANNON · 2K26 ISLAND CONTENT"),
]
ENGINES = ["BANNON_v150.html", "BANNON_v150.src.html"]


def insert_before_close(text, brick):
    """Insert brick before the last </html>; fall back to EOF append."""
    idx = text.rfind("</html>")
    if idx == -1:
        if not text.endswith("\n"):
            text += "\n"
        return text + brick + ("" if brick.endswith("\n") else "\n")
    head, tail = text[:idx], text[idx:]
    if not head.endswith("\n"):
        head += "\n"
    return head + brick + ("" if brick.endswith("\n") else "\n") + "\n" + tail


def main():
    for eng in ENGINES:
        if not os.path.exists(eng):
            print(f"SKIP (missing): {eng}")
            continue
        text = open(eng, encoding="utf-8", errors="surrogateescape").read()
        added = []
        for b, marker in BRICKS:
            if not os.path.exists(b):
                print(f"  {eng}: MISSING BRICK FILE {b}", file=sys.stderr)
                sys.exit(1)
            brick = open(b, encoding="utf-8").read()
            if marker in text:
                print(f"  {eng}: already has {b}")
                continue
            text = insert_before_close(text, brick)
            added.append(b)
        if added:
            open(eng, "w", encoding="utf-8", errors="surrogateescape").write(text)
            print(f"  {eng}: inserted {len(added)} bricks, "
                  f"sha256={hashlib.sha256(text.encode('utf-8', 'surrogateescape')).hexdigest()[:16]}")
        else:
            print(f"  {eng}: no changes")
    print("done — verify with: git diff --stat + node --check on extracted scripts")


if __name__ == "__main__":
    main()
