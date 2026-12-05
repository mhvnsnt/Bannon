#!/usr/bin/env python3
"""Apply the PS-2 edits onto the fetched web-upgrade bases (api_tree/).

BRICK/SPLICE RULE: the engine is a single-file brick system with src/dist
drift — splice IDENTICAL edits into the brick file AND into the appended
brick blocks in BOTH engine HTMLs (BANNON_v150.html + BANNON_v150.src.html),
never rebuild the dist.

Method: whole-block replacement, guarded by byte-identity checks —
  1. The fetched base brick must equal the lane copy it was edited from
     (bannon-customization / bannon-body-morphs workdirs). If another lane
     edited the brick since, ABORT (rebase by hand, don't clobber).
  2. The brick block inside each engine HTML must equal the base brick
     bytes. Replace the whole block with the edited brick bytes.
  3. After splicing, the two engine files' blocks must be byte-identical
     to each other and to the edited brick file.
Same guard for the slots file, the harness, and the docs (base must equal
the lane copy; otherwise abort).

Usage: python3 splice.py (after fetch_base.py)
"""
import hashlib
import json
import os
import sys

WORK = os.path.dirname(os.path.abspath(__file__))
TREE = os.path.join(WORK, "api_tree")
HOME = os.path.expanduser("~")

# (repo path in api_tree, lane copy it must equal, edited copy to write)
WHOLE_FILES = [
    ("tools/bricks-2k26/BANNON_CUSTOMIZE.html",
     os.path.join(HOME, "workspace/bannon-customization/BANNON_CUSTOMIZE.html"),
     os.path.join(WORK, "BANNON_CUSTOMIZE.html")),
    ("tools/bricks-2k26/BANNON_BODY_MORPHS.html",
     # REBASED 2026-11-23: another lane (Melissa Chyna-build preset) took
     # BODY_MORPHS to v1.1.0 on web-upgrade after the lane copy was made,
     # so the baseline is the fetched 73c7a8a8 base, not the stale lane
     # copy. PS-2's edits sit on top of it (v1.2.0).
     os.path.join(WORK, "BANNON_BODY_MORPHS.base-73c7a8a8.html"),
     os.path.join(WORK, "BANNON_BODY_MORPHS.html")),
    ("assets/creation/wwe2k26-customize-slots.json",
     os.path.join(HOME, "workspace/bannon-customization/wwe2k26-customize-slots.json"),
     os.path.join(WORK, "wwe2k26-customize-slots.json")),
    ("tools/customize/harness.cjs",
     os.path.join(HOME, "workspace/bannon-customization/tools/customize/harness.cjs"),
     os.path.join(WORK, "tools/customize/harness.cjs")),
    ("docs/2K26-CUSTOMIZE.md",
     os.path.join(HOME, "workspace/bannon-customization/docs/2K26-CUSTOMIZE.md"),
     os.path.join(WORK, "docs/2K26-CUSTOMIZE.md")),
    ("docs/CUSTOMIZE-API.md",
     os.path.join(HOME, "workspace/bannon-customization/docs/CUSTOMIZE-API.md"),
     os.path.join(WORK, "docs/CUSTOMIZE-API.md")),
    ("src/data/customize-wiring.ts",
     os.path.join(HOME, "workspace/bannon-customization/src/data/customize-wiring.ts"),
     os.path.join(WORK, "src/data/customize-wiring.ts")),
]

# (marker comment opening the brick block, edited brick file)
# Markers must be the FULL distinctive opening comment: the short prefix
# '<!-- BANNON · CUSTOMIZE' also matches the NM+2K19+WMXIX pull-in brick,
# the Phase 2 hair/cloth brick, and 'CUSTOMIZER DELEGATE' (4x in the dist).
BRICK_BLOCKS = [
    ("<!-- BANNON · CUSTOMIZE — the full customization engine", os.path.join(WORK, "BANNON_CUSTOMIZE.html")),
    ("<!-- BANNON · BODY MORPHS — 2K body-morph unlock", os.path.join(WORK, "BANNON_BODY_MORPHS.html")),
]
ENGINES = ["BANNON_v150.html", "BANNON_v150.src.html"]


def fail(msg):
    print("FAIL: " + msg, file=sys.stderr)
    sys.exit(1)


def sha(b):
    return hashlib.sha256(b).hexdigest()[:16]


def read_bytes(p):
    with open(p, "rb") as f:
        return f.read()


def write_bytes(p, b):
    with open(p, "wb") as f:
        f.write(b)


def main():
    if not os.path.exists(os.path.join(TREE, "BASE_SHA.txt")):
        fail("api_tree/ missing — run fetch_base.py first")
    with open(os.path.join(TREE, "BASE_SHA.txt")) as f:
        print("base:", f.read().strip())

    # 1. Whole-file replacements, guarded by base == lane copy.
    for repo_path, lane_copy, edited in WHOLE_FILES:
        base_p = os.path.join(TREE, repo_path)
        if not os.path.exists(base_p):
            fail(f"{repo_path} missing from api_tree — fetch_base.py skipped it?")
        base = read_bytes(base_p)
        lane = read_bytes(lane_copy)
        if base != lane:
            fail(f"{repo_path}: base on web-upgrade differs from the lane copy "
                 f"(base sha {sha(base)} vs lane sha {sha(lane)}) — another lane "
                 f"edited it; rebase by hand, do not clobber")
        new = read_bytes(edited)
        if new == base:
            print(f"  {repo_path}: no change (edited == base)")
        else:
            write_bytes(base_p, new)
            print(f"  {repo_path}: replaced ({len(base)} -> {len(new)} bytes)")

    # 2. Splice the edited bricks into both engine HTMLs.
    for eng in ENGINES:
        p = os.path.join(TREE, eng)
        text = open(p, encoding="utf-8", errors="surrogateescape", newline="").read()
        for marker, brick_path in BRICK_BLOCKS:
            brick = open(brick_path, encoding="utf-8").read()
            start = text.find(marker)
            if start < 0:
                fail(f"{eng}: brick marker {marker!r} not found")
            if text.count(marker) != 1:
                fail(f"{eng}: marker {marker!r} appears {text.count(marker)}x (want 1)")
            end_tag = "</script>"
            end = text.find(end_tag, start)
            if end < 0:
                fail(f"{eng}: no </script> after {marker!r}")
            end += len(end_tag)
            # The appended block ends with the brick's trailing newline.
            if end < len(text) and text[end] == "\n":
                end += 1
            old_block = text[start:end]
            # The old block must equal the BASE brick bytes (byte-identity,
            # per the #306 append pattern). Compare against the lane copy
            # (already verified == base above).
            lane_copy = [l for (rp, l, e) in WHOLE_FILES
                         if e == brick_path][0]
            lane_text = open(lane_copy, encoding="utf-8").read()
            if old_block != lane_text:
                # Tolerate a missing trailing newline on the old block.
                if old_block != lane_text.rstrip("\n") + ("\n" if old_block.endswith("\n") else ""):
                    fail(f"{eng}: brick block for {marker!r} differs from the base "
                         f"brick bytes (block {len(old_block)} vs brick {len(lane_text)})")
            text = text[:start] + brick + text[end:]
            print(f"  {eng}: spliced {marker} ({len(old_block)} -> {len(brick)} bytes)")
        open(p, "w", encoding="utf-8", errors="surrogateescape", newline="").write(text)

    # 3. Byte-identity: the brick blocks must match across both engines
    # and against the edited brick files.
    for marker, brick_path in BRICK_BLOCKS:
        brick = open(brick_path, encoding="utf-8").read()
        for eng in ENGINES:
            text = open(os.path.join(TREE, eng), encoding="utf-8",
                        errors="surrogateescape", newline="").read()
            start = text.find(marker)
            end = text.find("</script>", start) + len("</script>")
            if end < len(text) and text[end] == "\n":
                end += 1
            block = text[start:end]
            if block != brick:
                fail(f"{eng}: spliced block for {marker!r} != edited brick")
        print(f"  verified: {marker} identical in both engines + brick file")
    print("SPLICE DONE")


if __name__ == "__main__":
    main()
