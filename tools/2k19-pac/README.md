# WWE 2K19 PAC toolchain — remainder

The working remainder of the 2K19 PAC unpack toolchain, swept from the local
`pac-toolchain/` workdir. The core toolchain (13 scripts, docs, test GLB,
summary) lives in western-heart `main` under `tools/wwe/` (merged PR #1763)
— this directory holds what was left behind: the catalogs, the push helper,
test renders, and unpack logs.

## Contents

- `push_tools.py` — helper that pushed the core toolchain to western-heart.
- `yanm-catalog-moves.json` (9.5 MB) — YANM move catalog extracted from 2K19 PACs.
- `yanm-catalog-entrance.json` (5.5 MB) — YANM entrance catalog.
- `test-ch10002-*.png` — test renders of ch10002 (The Rock) from the unpacked data.
- `unpack-moves.log`, `unpack-entrance.log`, `unpack-entrance-final.log` — unpack run logs.
- `ooz/` — the ooz decompressor README + `scripts/decompress.py` (open-source
  Kraken/Mermaid/Selkie/Leviathan decompressor used to unpack the PAC data).
  The ooz source itself is NOT vendored here — see the upstream project.

## What is NOT here

- The PAC packs themselves and the unpacked game data — game binaries, never in git.
- The core toolchain scripts — western-heart `tools/wwe/`.
- The Oodle/simde vendored upstream (90 MB) — reference upstream, do not vendor.
