#!/usr/bin/env python3
"""Replace one brick's region in BANNON_v150.html and
BANNON_v150.src.html with the brick file's current bytes, byte-identical
in both. Used when a brick that is ALREADY appended (e.g.
BANNON_RING_2K.html) changes: the region between the brick's start
marker and its closing </script> is swapped, and nothing else in either
file is touched.

Usage: python3 replace_brick.py <brick-file> [repo-root]
  brick-file: e.g. tools/ring/BANNON_RING_2K.html (relative to repo-root)
  repo-root: default is the parent of tools/ — run from the repo.

Verifies: marker found exactly once per file, replaced regions
byte-identical between the two files and equal to the brick file, and
every byte outside the region unchanged.
"""
import subprocess
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
REPO = Path(sys.argv[2]) if len(sys.argv) > 2 else WORKDIR.parent.parent
BRICK_REL = sys.argv[1] if len(sys.argv) > 1 else "tools/ring/BANNON_RING_2K.html"
BRICK_PATH = REPO / BRICK_REL
BRICK = BRICK_PATH.read_bytes()
# the region is the brick up to and including its closing </script>
# (the brick file ends with "</script>\n" — the trailing newline is
# NOT part of the region; it stays in the file after the region).
END = b"</script>"
assert END in BRICK, f"{BRICK_PATH}: no </script> found"
NEW_REGION = BRICK[: BRICK.index(END) + len(END)]
# marker = the brick's first two lines (the === header + the title line)
MARKER = b"\n".join(BRICK.split(b"\n", 2)[:2])


def replace(path: Path) -> None:
    data = path.read_bytes()
    n = data.count(MARKER)
    assert n == 1, f"{path}: marker found {n} times (want exactly 1)"
    i = data.index(MARKER)
    j = data.index(END, i) + len(END)
    head, tail = data[:i], data[j:]
    new = head + NEW_REGION + tail
    path.write_bytes(new)
    print(f"{path.name}: region replaced ({j - i} -> {len(NEW_REGION)} bytes)")
    # the rest of the file must be byte-identical to before
    check = path.read_bytes()
    assert check[:i] == head, f"{path}: bytes before the region changed!"
    assert check[i + len(NEW_REGION):] == tail, f"{path}: bytes after the region changed!"


def main() -> None:
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        replace(REPO / name)
    # byte-identical check: extract the brick region from both files
    regions = []
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        data = (REPO / name).read_bytes()
        i = data.index(MARKER)
        j = data.index(END, i) + len(END)
        regions.append(data[i:j])
    assert regions[0] == regions[1], "brick regions differ between the two files!"
    assert regions[0] == NEW_REGION, f"inserted brick differs from {BRICK_REL}!"
    print("brick byte-identical in both files, matches " + BRICK_REL)
    # best-effort git check: in a real checkout the diff must be confined
    # to the brick region (no changes outside it). Skipped outside git.
    try:
        out = subprocess.run(
            ["git", "diff", "--numstat", "BANNON_v150.html", "BANNON_v150.src.html"],
            cwd=REPO, capture_output=True, text=True, check=True).stdout
        print("git diff --numstat:\n" + out)
    except Exception as e:
        print(f"(git check skipped: {e})")
    print("OK: replace complete")


if __name__ == "__main__":
    main()
