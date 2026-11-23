#!/usr/bin/env python3
"""Build the PR tree for muse/customize-engine.

Starts from api_tree/ (fresh web-upgrade engine HTMLs fetched by
fetch_base.py) and applies the lane's only engine edit: append the
BANNON_CUSTOMIZE brick byte-identically to BANNON_v150.html and
BANNON_v150.src.html (per the PR #210/#257/#268 append pattern — the
engine is build output, so NO plain rebuild: the committed HTMLs are
desynced from a fresh build and rebuilding would rewrite 65k lines).

Verifies afterwards: the brick marker appears exactly once in each file,
and the appended bytes are identical in both. Idempotent: refuses to
double-append.
Usage: python3 build_api_tree.py (after fetch_base.py)
"""
import hashlib
import os
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.join(WORK, "api_tree")
BRICK = os.path.join(WORK, "BANNON_CUSTOMIZE.html")
BRICK_MARKER = "<!-- BANNON · CUSTOMIZE"


def fail(msg):
    print("FAIL: " + msg)
    sys.exit(1)


def main():
    brick = open(BRICK, encoding="utf-8").read()
    assert brick.startswith(BRICK_MARKER), "brick marker mismatch"
    for eng in ("BANNON_v150.html", "BANNON_v150.src.html"):
        p = os.path.join(TREE, eng)
        if not os.path.exists(p):
            fail(f"{p} missing — run fetch_base.py first")
        t = open(p, encoding="utf-8", errors="surrogateescape", newline="").read()
        if BRICK_MARKER in t:
            fail(f"{eng} already has the brick (double-run?)")
        if not t.endswith("\n"):
            t += "\n"
        t += brick
        if not brick.endswith("\n"):
            t += "\n"
        open(p, "w", encoding="utf-8", errors="surrogateescape", newline="").write(t)
        t2 = open(p, encoding="utf-8", errors="surrogateescape", newline="").read()
        assert t2.count(BRICK_MARKER) == 1, eng
        print(f"  {eng}: brick appended ({len(t2)} bytes)")
    # Byte-identity check: the appended tail must match in both files.
    tails = []
    for eng in ("BANNON_v150.html", "BANNON_v150.src.html"):
        t = open(os.path.join(TREE, eng), encoding="utf-8",
                 errors="surrogateescape", newline="").read()
        tails.append(t[t.index(BRICK_MARKER):])
    assert tails[0] == tails[1], "appended brick bytes differ between the HTMLs"
    print(f"  appended bytes identical in both HTMLs "
          f"(sha256={hashlib.sha256(tails[0].encode('utf-8', 'surrogateescape')).hexdigest()[:16]})")
    print("API TREE BUILT")


if __name__ == "__main__":
    main()
