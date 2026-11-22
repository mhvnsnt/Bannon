#!/usr/bin/env python3
"""Append the BANNON_CROWD_2K_REAL brick (BANNON_CROWD_2K_REAL.html) to
BANNON_v150.html and BANNON_v150.src.html, byte-identical in both, and apply
PR #177's 2-line old-crowd ramp fix (the old crowd's corridor rule guarded
+Z; the ramp is at -Z). Nothing else in either file is touched.

Usage: python3 apply_brick.py [repo-root]
Verifies: brick marker absent before, present once after, inserted bytes
identical in both files and matching the brick file, the ramp fix applied
exactly once per file, and the rest of each file unchanged vs git HEAD
(diff = the brick insertion + the 2-line fix, nothing else).
"""
import subprocess
import sys
from pathlib import Path

WORKDIR = Path(__file__).resolve().parent
REPO = Path(sys.argv[1]) if len(sys.argv) > 1 else WORKDIR.parent.parent
BRICK = (WORKDIR / "BANNON_CROWD_2K_REAL.html").read_bytes()
MARKER = b"<!-- BANNON \xc2\xb7 2K CROWD (web-upgrade workstream"
REAL_MARKER = b"2K-REAL (CROWD lane, 2026-11-21)"

# PR #177's old-crowd ramp fix (hunk 1 of the #177 diff, identical in src+dist).
RAMP_OLD_COMMENT = b"// keep the ENTRANCE RAMP corridor clear \xe2\x80\x94 fans were standing on the ramp. The ramp runs up +Z"
RAMP_NEW_COMMENT = b"// keep the ENTRANCE RAMP corridor clear \xe2\x80\x94 fans were standing on the ramp. The ramp runs up -Z (buildArenaStage: stageZ = -(HZ + 8.5))"
RAMP_OLD_GUARD = b"if(pz>3.0 && Math.abs(px)<2.2)"
RAMP_NEW_GUARD = b"if(pz<-3.0 && Math.abs(px)<2.2)"


def insert(path: Path) -> None:
    data = path.read_bytes()
    assert MARKER not in data, f"{path}: 2K crowd brick already present — refusing to double-append"
    # The #177 ramp fix: exactly one occurrence of each old line.
    assert data.count(RAMP_OLD_COMMENT) == 1, f"{path}: ramp-fix comment anchor != 1x"
    assert data.count(RAMP_OLD_GUARD) == 1, f"{path}: ramp-fix guard anchor != 1x"
    assert RAMP_NEW_GUARD not in data, f"{path}: ramp fix already applied?"
    data = data.replace(RAMP_OLD_COMMENT, RAMP_NEW_COMMENT).replace(RAMP_OLD_GUARD, RAMP_NEW_GUARD)
    idx = data.rfind(b"</html>")
    assert idx > 0, f"{path}: no </html> found"
    # the file ends with ...</script>\n\n</html>\n — insert the brick (which starts
    # with a newline) between the final </script> block and </html>
    head, tail = data[:idx], data[idx:]
    assert head.endswith(b"</script>\n\n"), f"{path}: unexpected tail before </html>: {head[-40:]!r}"
    new = head + BRICK + b"\n" + tail
    path.write_bytes(new)
    print(f"{path.name}: +{len(BRICK) + 1} bytes (brick) + 2-line ramp fix")


def main() -> None:
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        insert(REPO / name)
    # byte-identical check: extract the brick region from both files and compare
    regions = []
    for name in ("BANNON_v150.html", "BANNON_v150.src.html"):
        data = (REPO / name).read_bytes()
        assert data.count(MARKER) == 1, f"{name}: brick marker != 1x after append"
        assert data.count(REAL_MARKER) >= 1, f"{name}: 2K-REAL marker missing"
        i = data.index(MARKER)
        j = data.index(b"</script>", i) + len(b"</script>")
        regions.append(data[i:j])
    assert regions[0] == regions[1], "brick regions differ between the two files!"
    assert regions[0] == BRICK.strip(b"\n"), "inserted brick differs from BANNON_CROWD_2K_REAL.html!"
    print("brick byte-identical in both files, matches BANNON_CROWD_2K_REAL.html")
    # the rest of each file must be unchanged vs HEAD (diff = brick + ramp fix)
    out = subprocess.run(
        ["git", "diff", "--numstat", "BANNON_v150.html", "BANNON_v150.src.html"],
        cwd=REPO, capture_output=True, text=True, check=True).stdout
    print(out)
    for line in out.strip().split("\n"):
        added, deleted, fname = line.split("\t")
        # brick lines + 2 changed lines (comment + guard) = +N / -2 per file
        assert deleted == "2", f"{fname}: expected exactly 2 deletions (ramp fix), got {deleted}"
        print(f"{fname}: +{added}/-{deleted} (brick + 2-line ramp fix)")


if __name__ == "__main__":
    main()
