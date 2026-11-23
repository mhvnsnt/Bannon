#!/usr/bin/env python3
"""Append the BANNON_BRANDING brick (BANNON_BRANDING.html) to
BANNON_v150.html and BANNON_v150.src.html, byte-identical in both.
APPEND-ONLY: the brick is appended at the end of each file; nothing
else in either file is touched.

Why end-of-file, not before </html>: the </html> tag sits MID-FILE in
the current heads (src line 90202 of 104418, dist line 101254 of
115470) — later lanes already append bricks after it, and the files
end with </script>. Appending at EOF is the de facto convention and
guarantees the branding brick loads LAST (its buildArena wrap is
outermost, so its hero art is the last thing applied).

The branding brick MUST load after the assembly brick (it layers on
the assembly brick's resolveContext + originals) — this script
verifies the assembly brick is already present and the branding brick
lands after it.

Usage: python3 apply_branding_brick.py [repo-root]
  (default repo-root is the parent of tools/ — run from the repo.)
Verifies: marker absent before, present once after, inserted bytes
identical in both files, branding brick after the assembly brick, and
the rest of each file unchanged.
"""
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
REPO = Path(sys.argv[1]) if len(sys.argv) > 1 else WORKDIR.parent.parent
BRICK = (WORKDIR / "BANNON_BRANDING.html").read_bytes()
# marker = the brick's first two lines (the === header + the title line)
MARKER = b"\n".join(BRICK.split(b"\n", 2)[:2])
# the assembly brick's title line — the branding brick must land after it
ASSEMBLY_MARKER = "BANNON_RING_ASSEMBLY — the ring, assembled the way WWE 2K26".encode()


def insert(path: Path) -> None:
    data = path.read_bytes()
    assert MARKER not in data, f"{path}: BANNON_BRANDING brick already present — refusing to double-append"
    assert ASSEMBLY_MARKER in data, f"{path}: RING_ASSEMBLY brick not present — the branding brick layers on it"
    assert data.rstrip(b"\n").endswith(b"</script>"), f"{path}: unexpected tail: {data[-40:]!r}"
    sep = b"" if data.endswith(b"\n\n") else (b"\n" if data.endswith(b"\n") else b"\n\n")
    # the brick file itself ends with </script>\n; keep one trailing \n
    new = data + sep + BRICK
    if not new.endswith(b"\n"):
        new += b"\n"
    path.write_bytes(new)
    print(f"{path.name}: +{len(new) - len(data)} bytes")
    # the rest of the file must be byte-identical to before
    check = path.read_bytes()
    assert check[:len(data)] == data, f"{path}: bytes before the insert changed!"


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
        # order check: the branding brick comes after the assembly brick
        k = data.index(ASSEMBLY_MARKER)
        assert k < i, f"{name}: branding brick is NOT after the assembly brick!"
    assert regions[0] == regions[1], "brick regions differ between the two files!"
    assert regions[0] == BRICK.strip(b"\n"), "inserted brick differs from BANNON_BRANDING.html!"
    print("brick byte-identical in both files, matches BANNON_BRANDING.html")
    print("brick order OK: assembly brick first, branding brick after, in both files")
    print("OK: append complete")


if __name__ == "__main__":
    main()
