#!/usr/bin/env python3
"""Append the BANNON_RING_ASSEMBLY brick (BANNON_RING_ASSEMBLY.html) to
BANNON_v150.html and BANNON_v150.src.html, byte-identical in both.
APPEND-ONLY: the brick is inserted before the final </html>; nothing
else in either file is touched.

The assembly brick MUST load after the 2K brick (it wraps buildArena
outermost and brands the kit the 2K brick built) — this script verifies
the 2K brick is already present and the assembly brick lands after it.

Usage: python3 apply_assembly_brick.py [repo-root]
  (default repo-root is the parent of tools/ — run from the repo.)
Verifies: marker absent before, present once after, inserted bytes
identical in both files, assembly brick after the 2K brick, and the
rest of each file unchanged.
"""
import subprocess
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
REPO = Path(sys.argv[1]) if len(sys.argv) > 1 else WORKDIR.parent.parent
BRICK = (WORKDIR / "BANNON_RING_ASSEMBLY.html").read_bytes()
# marker = the brick's first two lines (the === header + the title line)
MARKER = b"\n".join(BRICK.split(b"\n", 2)[:2])
# the 2K brick's title line — the assembly brick must land after it
RING2K_MARKER = b"BANNON_RING_2K \xe2\x80\x94 the REAL WWE 2K26 ring kit"


def insert(path: Path) -> None:
    data = path.read_bytes()
    assert MARKER not in data, f"{path}: RING_ASSEMBLY brick already present — refusing to double-append"
    assert RING2K_MARKER in data, f"{path}: RING_2K brick not present — append it first (apply_brick.py)"
    idx = data.rfind(b"</html>")
    assert idx > 0, f"{path}: no </html> found"
    # the file ends with ...</script>\n\n</html>\n (most heads) or
    # ...</script>\n</html>\n (heads since the #218 src reconcile) —
    # insert the brick between the final </script> block and </html>,
    # normalising to one blank line before the brick in both cases.
    # (endswith("</script>\\n") alone does NOT match the "\\n\\n"
    # ending - strip trailing newlines before checking.)
    head, tail = data[:idx], data[idx:]
    assert head.rstrip(b"\n").endswith(b"</script>"), f"{path}: unexpected tail before </html>: {head[-40:]!r}"
    sep = b"" if head.endswith(b"\n\n") else b"\n"
    new = head + sep + BRICK + b"\n" + tail
    path.write_bytes(new)
    print(f"{path.name}: +{len(sep) + len(BRICK) + 1} bytes")
    # the rest of the file must be byte-identical to before
    check = path.read_bytes()
    assert check[:len(head)] == head, f"{path}: bytes before the insert changed!"
    assert check[len(head) + len(sep) + len(BRICK) + 1:] == tail, f"{path}: bytes after the insert changed!"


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
        # order check: the assembly brick comes after the 2K brick
        k = data.index(RING2K_MARKER)
        assert k < i, f"{name}: assembly brick is NOT after the 2K brick!"
    assert regions[0] == regions[1], "brick regions differ between the two files!"
    assert regions[0] == BRICK.strip(b"\n"), "inserted brick differs from BANNON_RING_ASSEMBLY.html!"
    print("brick byte-identical in both files, matches BANNON_RING_ASSEMBLY.html")
    print("brick order OK: 2K brick first, assembly brick after, in both files")
    # best-effort git check: in a real checkout the diff must be a pure
    # insertion (0 deletions). Skipped outside git.
    try:
        out = subprocess.run(
            ["git", "diff", "--numstat", "BANNON_v150.html", "BANNON_v150.src.html"],
            cwd=REPO, capture_output=True, text=True, check=True).stdout
        print("git diff --numstat:\n" + out)
        for line in out.strip().splitlines():
            added, deleted, _ = line.split("\t")
            assert deleted == "0", f"deletions in the diff — not append-only: {line}"
        print("OK: append-only (0 deletions)")
    except AssertionError:
        raise
    except Exception as e:
        print(f"(git check skipped: {e})")
    print("OK: append complete")


if __name__ == "__main__":
    main()
