# alt-sources — game source files

Mars's game source files from the Oracle VM's `/data/alt-sources/` — full
game installs, extracted game data, and archives — kept in the repo in
≤100 MB pieces (GitHub's per-file limit). Landed by the disk-clear lane
(2026-11-20) so the VM copies could be cleared off disk.

**This directory is ~27.5 GB.** Do not clone it plain — use sparse checkout
and exclude `alt-sources` unless you need it (see `2k26-raw/SPARSE_CHECKOUT.md`
for the pattern; the same `!alt-sources` exclusion applies to CI workflows).

## What's here

| Path | Contents | Size |
|---|---|---|
| `alt-sources/wwe2k22/` | Extracted WWE 2K22 files | 5.7 GB |
| `alt-sources/overgrowth/` | Overgrowth v1.4.0 (single zip, split) | 8.1 GB |
| `alt-sources/firepro/` | Fire Pro Wrestling World v2.15.2 install | 5.1 GB |
| `alt-sources/wwe2k19/` | WWE 2K19 extracted subset | 2.7 GB |
| `alt-sources/gang-beasts/` | Gang Beasts v1.27 | 1.3 GB |
| `alt-sources/trauma/` | TRAUMA Pro Wrestling game folder | 1.2 GB |
| `alt-sources/human-fall-flat/` | Human Fall Flat archive + partial | 2.3 GB |
| `alt-sources/wrestling-empire/` | Wrestling Empire v1.77 | 410 MB |
| `alt-sources/toribash/` | Toribash 5.76 | 395 MB |
| `alt-sources/red-faction-guerrilla/` | Red Faction: Guerrilla extracted + setup | 199 MB |

`MANIFEST.tsv` + `PIECES.sha256` at this level are cumulative across all
games (paths are `<game>/...`). `reassemble.sh` / `reassemble.py` live at
this level too — run them from here.

## Reassemble the originals

```sh
cd alt-sources
./reassemble.sh            # or: python3 reassemble.py
```

To rebuild a single game, filter the manifest first:

```sh
grep '^wwe2k22/' MANIFEST.tsv > wwe2k22.tsv
./reassemble.sh wwe2k22.tsv reassembled-wwe2k22
```

That rebuilds every original file into `./reassembled/` and verifies each
one against its SHA-256 in `MANIFEST.tsv`. Files whose pieces are missing
are reported and skipped (exit code 1).

## Split scheme

Piece size is 99,000,000 bytes. Pieces are named
`<original>.partNNN` (zero-padded, `part000` first). Concatenating the
pieces in numeric order reproduces the original byte-for-byte — that's all
`reassemble.sh` does, plus the SHA-256 check.

## What's NOT here

- `casual-pro-wrestling/` — the download failed (aria2 logs only, nothing to keep).
- `drunken-wrestlers-2/`, `pro-wrestling-x/`, `shadow-of-war/`, `tekken7/`,
  `toribash-next/`, `wwe2k20/`, `yakuza0/` — empty placeholder directories.
- `/data/2k` (WWE 2K26/2K25 raw) — that's the separate `2k26-raw/` archive.
