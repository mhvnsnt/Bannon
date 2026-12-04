#!/usr/bin/env python3
"""Append the BANNON_RING_2K brick (BANNON_RING_2K.html) to
BANNON_v150.html and BANNON_v150.src.html, byte-identical in both.
APPEND-ONLY: the brick is inserted before the final </html>; nothing
else in either file is touched.

Usage: python3 apply_brick.py [repo-root]
  (default repo-root is the parent of tools/ — run from the repo.)
Verifies: marker absent before, present once after, inserted bytes
identical in both files, and the rest of each file unchanged vs git
HEAD (0 deletions).
"""
import subprocess
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
REPO = Path(sys.argv[1]) if len(sys.argv) > 1 else WORKDIR.parent.parent
BRICK = (WORKDIR / "BANNON_RING_2K.html").read_bytes()
# marker = the brick's first two lines (the === header + the title line)
MARKER = b"\n".join(BRICK.split(b"\n", 2)[:2])


def insert(path: Path) -> None:
    data = path.read_bytes()
    assert MARKER not in data, f"{path}: RING_2K brick already present — refusing to double-append"
    idx = data.rfind(b"</html>")
    assert idx > 0, f"{path}: no </html> found"
    # the file ends with ...</script>\n\n</html>\n — insert the brick
    # between the final </script> block and </html>
    head, tail = data[:idx], data[idx:]
    assert head.endswith(b"</script>\n\n"), f"{path}: unexpected tail before </html>: {head[-40:]!r}"
    new = head + BRICK + b"\n" + tail
    path.write_bytes(new)
    print(f"{path.name}: +{len(BRICK) + 1} bytes")


def main() -> None:
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        insert(REPO / name)
    # byte-identical check: extract the brick region from both files and compare
    regions = []
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        data = (REPO / name).read_bytes()
        i = data.index(MARKER)
        j = data.index(b"</script>", i) + len(b"</script>")
        regions.append(data[i:j])
    assert regions[0] == regions[1], "brick regions differ between the two files!"
    assert regions[0] == BRICK.strip(b"\n"), "inserted brick differs from BANNON_RING_2K.html!"
    print("brick byte-identical in both files, matches BANNON_RING_2K.html")
    # the rest of each file must be unchanged vs HEAD (diff = pure insertion)
    out = subprocess.run(
        ["git", "diff", "--numstat", "BANNON_v150.html", "BANNON_v150.src.html"],
        cwd=REPO, capture_output=True, text=True, check=True).stdout
    print("git diff --numstat:\n" + out)
    for line in out.strip().splitlines():
        added, deleted, _ = line.split("\t")
        assert deleted == "0", f"deletions in the diff — not append-only: {line}"
    print("OK: append-only (0 deletions)")


if __name__ == "__main__":
    main()
