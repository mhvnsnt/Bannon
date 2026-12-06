# WWE 2K26 — bakedfile52.cak handoff

## What bf52 is
- CAK file: `bakedfile52.cak`, 2,204,629,526 B (2.20 GB), FDIR archive.
- Catalog: 2,515 entries — Characters 1,796, UI 670, MaterialLibrary 20,
  Particle 19, Props 8, Global 1, root 1.
- By extension: 2,514 `.dds` (raw `.tex` payloads, type `tex!`) + 1 `.tdb`
  (`_textures.tdb`, 140,800 B, magic `T_DB` — a texture index, not content).
- Catalog total: 7,533,405,096 B expanded / 2,237,953,383 B stored.
- Catalog key (CAK decryption key): 4130873468.

## What is in this PR (pulled set)
- 364 files, 1,016,699,504 B (971 MiB), all size-verified against the catalog
  (364/364 match `expandedSize`).
- Character attire textures (354 files) for 13 wrestlers: Bayley 2019,
  Demon Finn Balor, Shinsuke Nakamura 2019, Aleister Black, Kairi Sane,
  Iyo Sky, Gunther, Damian Priest, Dominik Mysterio, Carmelo Hayes,
  Logan Paul, Yokozuna, LA Knight.
- Props (8 files, 4 sets): Hole In Ring Mat floor, Gunther Jacket,
  Angel Garza Pants, Hogan WM5 Shirt.
- Global (1 file): `Global/Textures/eye_cubemap.dds`.
- Root (1 file): `_textures.tdb` (texture index).
- All files are under `assets/reference/wwe2k26/bakedfile52/`.
- The catalog (`bakedfile52-catalog.json.gz`) is included at
  `assets/reference/wwe2k26/bakedfile52-catalog.json.gz`.

## Content finding: TEXTURES ONLY
- bf52 holds NO models (no `.mcd`), NO animation clips, NO moves.
  Every entry is a texture (or the texture index). Do not look here for
  movesets, skeletons, or clips.
- No Street Fighter content and no Jeff Hardy content in bf52. The 12
  catalog name hits for those terms are substring false positives
  ("ken" in Token/Kendo/Broken, "chun" in chunks).
- The pulled files are NOT duplicates of bf100 wave 1 (spot-checked:
  `eye_cubemap.dds` and the Gunther textures are absent from wave 1;
  wave 1 has Gunther's `baseModel.mcd` only). bf52 content is additive.

## Remainder: NOT in this PR (2,151 entries, 6.52 GB expanded)
- Unpulled: Characters 1,442 (3.92 GB), UI 670 (2.16 GB),
  MaterialLibrary 20 (0.34 GB), Particle 19 (0.09 GB) — 2,151 entries,
  6,516,705,592 B expanded (1,844,129,515 B stored).
- Blocked on the CAK source, verified 2026-12-05:
  - The only other copy of the CAK on the VM is the torrent (gamedrive)
    copy at `/data/2k/downloads/2k26/WWE 2K26/bakedfile52.cak` — SPARSE,
    281 MB real of 2.20 GB apparent. Its torrent (`WWE 2K26`, gamedrive)
    is PAUSED at 191/16,429 pieces (1.16%) since 2026-11-21; the
    remaining entries' data is in the holes and cannot be pulled from it.
  - `fg-01.bin` (FitGirl) extraction fails: `unarc` exits 255,
    "ERROR: archive data corrupted (decompression fails)" (two attempts,
    2026-11-22). `fg-01.bin` is BIT-PERFECT vs FitGirl's published MD5
    (`13fdd8b73f8d8debb150a443524073c5`), so the corruption is in the
    release itself — same class as bf51. Retrying unarc will not help.
  - `bakedfile52.cak` is NOT in `fg-02.bin` or `fg-03.bin` (probed
    2026-12-05, no filename event in either).
  - No other copy of `bakedfile52.cak` exists anywhere on the VM
    (full-filesystem search, 2026-12-05).
- Unblock path: resume the gamedrive torrent with ONLY `bakedfile52.cak`
  selected (~1.9 GB to fetch, fits in current free space) — needs a
  go-ahead + WebUI access + seeds; then pull the remainder. The remainder
  needs 6.52 GB of staging for the expanded files, but the VM is 99% full
  (5.5 GB free), so the remainder pull also needs a pull-push-delete cycle
  or more disk. Same remedy class as bf51 (Mars decided 2026-12-05:
  re-download the corrupt pack's good copy via torrent once there is
  disk room).
- The 364 files in this PR came from the torrent copy's downloaded prefix
  (the entries whose compressed data was present on disk, Nov 20).

## Verification
- Pulled files verified by size vs catalog: 364/364 exact.
- Content profile matches the bf100 wave-1 helper output (same extractor,
  same raw-`.tex`-as-`.dds` layout; neither set carries a `DDS` magic —
  these are the CAK's native texture payloads, not standard DDS files).
- Blob SHAs verified on origin after push (see PR checks / lane log).
