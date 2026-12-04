#!/usr/bin/env python3
"""Append the BANNON_BOOK_SHOWS brick (BANNON_BOOK_SHOWS.html) to
BANNON_v150.html and BANNON_v150.src.html, byte-identical in both.
APPEND-ONLY: the brick goes at the END of each file (after the final
</script>); nothing else in either file is touched.

Why end-of-file, not before </html>: the engine files carry a single
</html> mid-file (the shows brick's trailing tag, ~line 99384/88678)
with ~3,700 lines of later bricks after it. The ring lane inserted
before </html> when that was the tail; later lanes append at EOF.
Appending at EOF guarantees this brick loads LAST — it wraps
buildArena outermost and must run after the shows, arenas and
ring-assembly bricks.

Usage: python3 apply_book_shows_brick.py [repo-root]
  (default repo-root is the parent of tools/ — run from the repo.)
Verifies: marker absent before, present once after, inserted bytes
identical in both files, book-shows brick after the shows + arenas +
ring-assembly bricks, and the rest of each file unchanged.
"""
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
# repo root: in the repo the script is tools/shows/apply_book_shows_brick.py
_SCRIPT = Path(__file__).resolve()
REPO = Path(sys.argv[1]) if len(sys.argv) > 1 else _SCRIPT.parent.parent.parent
BRICK = (WORKDIR / "BANNON_BOOK_SHOWS.html").read_bytes()
MARKER = b"BANNON_BOOK_SHOWS \xe2\x80\x94 a finished arena + show for EVERY show in the books"
SHOWS_MARKER = b"BANNON_SHOWS \xe2\x80\x94 Bannon's OWN weekly shows"
ARENAS_MARKER = b"BANNON \xc2\xb7 ARENAS 2K26"
RING_MARKER = b"BANNON_RING_ASSEMBLY \xe2\x80\x94 the ring, assembled the way WWE 2K26"


def insert(path: Path) -> None:
    data = path.read_bytes()
    assert MARKER not in data, f"{path}: BOOK_SHOWS brick already present — refusing to double-append"
    for name, m in (("shows", SHOWS_MARKER), ("arenas", ARENAS_MARKER), ("ring-assembly", RING_MARKER)):
        assert m in data, f"{path}: {name} brick not present — the book-shows brick loads after it"
    # the file must end with </script> (possibly + trailing newlines)
    assert data.rstrip(b"\n").endswith(b"</script>"), f"{path}: unexpected tail: {data[-40:]!r}"
    head = data.rstrip(b"\n") + b"\n"
    new = head + b"\n" + BRICK
    if not new.endswith(b"\n"):
        new += b"\n"
    path.write_bytes(new)
    print(f"{path.name}: +{len(new) - len(data)} bytes")
    check = path.read_bytes()
    assert check[:len(data.rstrip(b"\n"))] == data.rstrip(b"\n"), f"{path}: bytes before the insert changed!"
    assert check[len(data.rstrip(b"\n")):] == new[len(data.rstrip(b"\n")):], f"{path}: insert region mismatch!"


def main() -> None:
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        insert(REPO / name)
    regions = []
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        data = (REPO / name).read_bytes()
        i = data.index(MARKER)
        j = data.index(b"</script>", i) + len(b"</script>")
        regions.append(data[i:j])
        for mname, m in (("shows", SHOWS_MARKER), ("arenas", ARENAS_MARKER), ("ring-assembly", RING_MARKER)):
            k = data.index(m)
            assert k < i, f"{name}: book-shows brick is NOT after the {mname} brick!"
    assert regions[0] == regions[1], "brick regions differ between the two files!"
    brick_region = BRICK[BRICK.index(MARKER):BRICK.index(b"</script>", BRICK.index(MARKER)) + len(b"</script>")]
    assert regions[0] == brick_region, "inserted brick differs from BANNON_BOOK_SHOWS.html!"
    print("brick byte-identical in both files, matches BANNON_BOOK_SHOWS.html")
    print("brick order OK: shows + arenas + ring-assembly first, book-shows last, in both files")
    print("OK: append complete")


if __name__ == "__main__":
    main()
