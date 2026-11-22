#!/usr/bin/env python3
"""reassemble.py — rebuild the original 2K files from the ≤100 MB pieces.

Usage:
    python3 reassemble.py [MANIFEST.tsv] [DESTDIR]

MANIFEST.tsv defaults to ./MANIFEST.tsv; DESTDIR defaults to ./reassembled.
Every rebuilt file is verified against its SHA-256 in the manifest.
Whole (unsplit) files are copied and verified too, so DESTDIR ends up with the
complete original tree. Cross-platform (Windows/macOS/Linux).
"""

import hashlib
import shutil
import sys
from pathlib import Path


def sha256_of(path: Path) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def main() -> int:
    manifest = Path(sys.argv[1] if len(sys.argv) > 1 else "MANIFEST.tsv")
    dest = Path(sys.argv[2] if len(sys.argv) > 2 else "reassembled")
    here = Path(__file__).resolve().parent

    if not manifest.is_file():
        print(f"manifest not found: {manifest}", file=sys.stderr)
        return 1

    ok = fail = skipped = 0
    for line in manifest.read_text(encoding="utf-8").splitlines():
        if not line.strip() or line.startswith("#"):
            continue
        # Columns: relative_path | size_bytes | sha256 | piece_count | piece_size
        parts = line.split("\t")
        if len(parts) < 4:
            print(f"bad manifest line (skipping): {line!r}", file=sys.stderr)
            skipped += 1
            continue
        rel, _size, sha, pieces = parts[0], parts[1], parts[2], int(parts[3])
        out = dest / rel
        out.parent.mkdir(parents=True, exist_ok=True)
        if pieces > 1:
            missing = None
            tmp = out.with_suffix(out.suffix + ".tmp")
            with open(tmp, "wb") as f:
                for i in range(pieces):
                    piece = here / f"{rel}.part{i:03d}"
                    if not piece.is_file():
                        missing = piece
                        break
                    with open(piece, "rb") as pf:
                        shutil.copyfileobj(pf, f, 1 << 20)
            if missing is not None:
                print(f"MISSING piece: {missing} (skipping {rel})", file=sys.stderr)
                tmp.unlink(missing_ok=True)
                skipped += 1
                continue
            tmp.replace(out)
        else:
            src = here / rel
            if not src.is_file():
                print(f"MISSING file: {rel}", file=sys.stderr)
                skipped += 1
                continue
            shutil.copyfile(src, out)
        if sha256_of(out) == sha:
            ok += 1
        else:
            print(f"HASH MISMATCH: {rel} (want {sha})", file=sys.stderr)
            fail += 1

    print(f"reassembled OK: {ok}, failed: {fail}, skipped (missing pieces): {skipped}")
    return 0 if fail == 0 and skipped == 0 else 1


if __name__ == "__main__":
    raise SystemExit(main())
