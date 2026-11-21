# tools/2k26-clip-link — the 2K26 move→clip linkage builder

Rebuilds `assets/moves/2k26/` from the catalog JSONs. Plain language: the
big data files in `assets/moves/2k26/` are the *output*; these scripts are
how they were made, so the linkage can be rebuilt (and extended to verified
status for more moves) when more MotionArea files get extracted.

## The pipeline

```
VM: clip-catalog.js        Aurora .clips parsers  -> clip-catalog-v2.json
VM: adefs-catalog.js       Aurora .adefs parsers  -> adefs-catalog.json
    (both run on the Oracle VM, where the extracted files + Aurora live)
LOCAL: build_linkage.py    catalogs + CAMMoveData + MotionAreaData + CAK catalogs
                           -> move-clip-linkage.json, linkage-index.json,
                              nonmove-motion-clips.json
```

## Files here

| File | What it does |
|---|---|
| `build_linkage.py` | The builder. Reads `cam_moves.json`, MotionAreaData records, `clip-catalog-v2.json`, `adefs-catalog.json`, the CAK catalogs; writes the linkage outputs. No Aurora dependency at build time — it works from already-built catalog JSONs. |
| `clip-catalog.js` | VM-side catalog builder: parses every `.clips` file with Aurora's `clips.js` + `clips-layout.js`, records the header motion ID (offset 0x08) per record. |
| `adefs-catalog.js` | VM-side catalog builder: Oodle-decodes every `.adefs` file (Aurora CAK helper under Wine) and parses it with Aurora's `adefs-*.js`, recording state names, clip names, end frames, sync globals, events, all strings. |
| `stage5_subtables.py` | CAMMoveData sub-table survey (f32/f54/f55) — the evidence that these are parameter blocks, not clip references. |
| `stage5b_survey.py` | Full-file survey of f10/f15/f18 — flags/small ints, not clip refs. |
| `stage6_fullfields.py` | Full-field survey: no 8-byte field in any CAMMoveData record equals any catalogued clip ID. |
| `dump_animdata.py` | Dumps `GameAnimData.jsfb` / `JaseSolution.jsfb` (neither needed for the linkage). |
| `fnv-brute.js` | Brute-force FNV name-template search — 0 hits across 18,900 candidates × 7 motions, proving MotionArea names don't follow the `{motion}_{letter}_{nn}_{suffix}` template. |
| `sdb-dump.js` | SDB dump attempt — ENG.sdb is outer-encrypted at rest; parked. |

## Aurora's Animation Toolchain (the parsers these scripts use)

AuroraForge NT100 2.1.14 ("Beta 4"), pulled 2026-11-20 from the AuroraForge
source distribution. The Aurora source is NOT vendored into this repo — the
scripts below reference it by URL + hash + VM path.

- Animation Converter source:
  `https://auroraforge.live/downloads/source/tools/AuroraForge-NT100-Animation-Converter-source-2.1.14.zip`
  SHA-256 `5bd15e6459b708c4f69d52cda6e0f728f0c338edc7fbcc97d866f81c728dab4c`
  (501 files, 982,216 bytes)
- Animation Toolchain source:
  `https://auroraforge.live/downloads/source/tools/AuroraForge-NT100-Animation-Toolchain-source-2.1.14.zip`
  SHA-256 `ad8ba28ab7886108b99ea66e7a492817d13f59a9fd2d76720788f9eb0db75aa5`
  (495 files, 959,482 bytes)

On the Oracle VM: `/data/2k/tools/animation-converter-src/` and
`/data/2k/tools/animation-toolchain-src/` (unzipped, hash-verified), catalogued
in `/data/2k/tools/SOURCE-INDEX.json`. Oodle decode used
`/data/2k/tools/cak-helper-bin/` (AuroraCakHelper.exe + oo2core_9_win64.dll)
under Wine; the Z: path-conversion pattern is in
`/data/2k/tools/cak-extract-plan.js`.

Key Aurora files used: `animation/tools/aurora-formats/clips.js`,
`clips-layout.js` (.clips parser), `adefs-file.js`, `adefs-payload.js`,
`adefs-container.js` (.adefs v6 parser), `aurora-formats/sdb.js`,
`sdb-2k26.js`, `sdb-read.js` (SDB codec), `append-2k25-cammove-entry.js`,
`jsfb-append-lib.js`, `inspect-cammove-entry.js` (CAMMoveData/FlatBuffers),
`clips-codec/parse-clips-record.js`, `parse-timing-group.js` (group90
keyframe timing decode — exists, not yet used for playback).

Note: the GitHub repo `davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool`
404s; the auroraforge.live source distribution is the working source.

## Rebuilding after more extractions

1. On the VM, extract the new MotionArea `.clips` files (needs disk relief
   first — the VM is at 2.2 GB free as of 2026-11-20).
2. Re-run `clip-catalog.js` on the VM to refresh `clip-catalog-v2.json`.
3. Pull the refreshed catalog down and re-run `build_linkage.py`.
4. File-known moves with newly extracted clips become verified automatically.
