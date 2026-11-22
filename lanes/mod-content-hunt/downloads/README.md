# modhunt-downloads

Source files from `/home/hatch/workspace/bannon-verify-and-complete/lanes/mod-content-hunt/downloads`, landed by the disk-clear lane (2026-11-20) in
≤100 MB pieces (GitHub's per-file limit). Piece size is 99,000,000 bytes;
pieces are named `<original>.partNNN` (zero-padded, `part000` first).

## Contents

- `MANIFEST.tsv` — every original file: path, size, SHA-256, pieces.
  A file appears here only once it is FULLY in the repo.
- `PIECES.sha256` — SHA-256 of every piece (`sha256sum -c` it).
- `reassemble.sh` / `reassemble.py` — rebuild the originals.

## Reassemble

```sh
cd lanes/mod-content-hunt/downloads
./reassemble.sh            # or: python3 reassemble.py
```

That rebuilds every original file into `./reassembled/` and verifies each
one against its SHA-256 in `MANIFEST.tsv`.
