#!/usr/bin/env python3
"""Append the BANNON_CREATOR brick (BANNON_CREATOR.html) to
BANNON_v150.html and BANNON_v150.src.html, byte-identical in both.
Nothing else in either file is touched.

Insert point: END OF FILE (after the final </script>), NOT before
</html>. The file's </html> sits mid-file (line ~100495 in the dist) —
the MORPHS-family bricks already live after it and execute fine. This
brick wraps buildArena / setShow / startFight and must be OUTERMOST
(it loads last, so its post-steps run after the ring-assembly and
arena-systems wraps). EOF append guarantees that, and keeps this lane's
insert point disjoint from the </html>-inserting lanes (no textual
conflict at merge time).

Usage: python3 apply_brick.py [repo-root]
  repo-root defaults to the staged copy next to this script's workdir
  (creator-build/stage/). Verifies: brick marker absent before,
  present exactly once after, inserted bytes identical in both files
  and matching the brick file, and the rest of each file byte-identical
  to before (new == old + "\\n" + brick — 0 deletions, 0 modifications).
"""
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
BRICK = (WORKDIR / "BANNON_CREATOR.html").read_bytes()
MARKER = "<!-- BANNON \u00b7 CREATOR \u2014 Create-A-Show + Create-An-Arena".encode("utf-8")
API_MARKER = b"window.BANNON_CREATOR = {"


def insert(path: Path) -> None:
    data = path.read_bytes()
    assert MARKER not in data, f"{path}: creator brick already present — refusing to double-append"
    assert data.endswith(b"</script>\n"), f"{path}: unexpected tail: {data[-40:]!r}"
    new = data + b"\n" + BRICK
    path.write_bytes(new)
    print(f"{path.name}: +{len(BRICK) + 1} bytes (brick)")


def main() -> None:
    if len(sys.argv) > 1:
        repo = Path(sys.argv[1])
    else:
        # In the workdir the engine files live under stage/; in the repo
        # they live at the repo root. Prefer stage/ when it has them.
        root = WORKDIR.parent.parent
        repo = root / "stage" if (root / "stage" / "BANNON_v150.html").exists() else root
    before = {}
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        before[name] = (repo / name).read_bytes()
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        insert(repo / name)
    # byte-identical check: extract the brick region from both files and compare
    regions = []
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        data = (repo / name).read_bytes()
        assert data.count(MARKER) == 1, f"{name}: brick marker != 1x after append"
        assert data.count(API_MARKER) >= 1, f"{name}: BANNON_CREATOR API marker missing"
        i = data.index(MARKER)
        j = data.index(b"</script>", i) + len(b"</script>")
        regions.append(data[i:j])
        # the rest of the file must be byte-identical to before
        assert data[: len(before[name])] == before[name], f"{name}: pre-existing bytes changed!"
        assert data[len(before[name]):] == b"\n" + BRICK, f"{name}: appended bytes != brick"
    assert regions[0] == regions[1], "brick regions differ between the two files!"
    assert regions[0] == BRICK.strip(b"\n"), "inserted brick differs from BANNON_CREATOR.html!"
    print("brick byte-identical in both files, matches BANNON_CREATOR.html")
    print("pre-existing bytes unchanged in both files (append-only, 0 deletions)")


if __name__ == "__main__":
    main()
