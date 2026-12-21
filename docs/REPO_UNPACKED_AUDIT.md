# Bannon repo size + unpacked game files audit — 2026-12-14

Boss order: repo is 150–160 GB (not 101), much of it unpacked retail/commercial
game files never extracted/wired into the Chimera build/mod. Audit by connector
reads only (`get_file_contents`, 3.5–4 s between calls) + grep of local
`BANNON_v150.html` (11,967,830 B). MB = decimal (bytes/10^6) unless MiB noted.
**PARTIAL / lower bound:** 1,094+ dirs sit below listed depth (562 under
`assets/reference/wwe2k26`, 492 under `alt-sources/wwe2k22`), 6+ listings hit
the 1,000-entry contents cap, and most of the 62 root dirs were not recursed.
Every total below is a floor, not the repo size.

## Total size evidence

- Connector `search_repositories repo:mhvnsnt/Bannon` returns **no size field**
  — total repo size is **UNVERIFIED** by this route. Prior verified figure
  (2026-12-12 triage): **101.58 GB**, over GitHub's 100 GB limit. Boss figure
  150–160 GB: **UNVERIFIED** here, not contradicted — counted working-tree
  content below is only a floor (~24.6 GB counted), and repo size also
  includes git history (every version of every chunk part ever pushed), which
  contents listings cannot see.
- Root: **278 entries** (216 files, 105.7 MiB; 62 dirs). `assets/`: 30 top dirs.
- Counted floor by area (lower bounds, caps/depth as noted):

| Area | Files | MB | Status |
|---|---:|---:|---|
| alt-sources | 2,956 | 12,053.7 | PARTIAL, 511 dirs unexpanded, 1 cap |
| assets/models (22 subdirs + 139 direct) | 1,711 | 4,702.3 | complete except crowd depth |
| assets/characters | 140 | 2,033.7 | complete |
| assets/2k19-packs (top + entrance/moves/entrance-full) | ~1,163 | ~1,857 | PARTIAL depth |
| assets/moves | 7,295 | 1,426.7 | LOWER BOUND, 4 caps |
| 2k26-raw/extracted | 67 | 725.3 | complete |
| assets/audio (top files + 2k26) | 167 | ~506 | complete-ish |
| assets/retargeted-2k26rig | 205 | 401.0 | complete listing |
| assets/reference | 4,341 | 365.7 | PARTIAL, 583 dirs unexpanded, 1 cap |
| drive-archive | 83 | 143.7 | complete |
| assets/creation | 2,122 | 134.4 | complete (manifest) |
| root files | 216 | 110.8 | complete |
| imports | 237 | 104.3 | LOWER BOUND depth |

## Biggest dirs (counted)

- `alt-sources/overgrowth` 8,148.6 MB — one chunked zip, still packed.
- `alt-sources/human-fall-flat` 2,279.6 MB — one chunked rar, still packed.
- `assets/models/2k26` 2,530.4 MB / 636 files / 238 wrestler dirs — extracted GLBs.
- `assets/characters` 2,033.7 MB / 140 files — extracted GLBs (vain_abel 289.7, theory 203.6, cain_elias 134.5…).
- `assets/models/2k19` 1,244.6 MB / 112 files; `alt-sources/trauma` 1,192.9 MB.
- `assets/moves/2k26` 915.7 MB counted (2 caps); `2k19-packs/entrance-full` 743.1 MB of `.pac`.
- `2k26-raw/extracted` 725.3 MB — chunked `WWE2K26_x64.exe` + rar, still packed.

## Archive / chunk inventory (still packed, not extracted in repo)

| Archive | Size MB | State |
|---|---:|---|
| alt-sources/overgrowth/Overgrowth.v1.4.0.zip.part000–082 | 8,148.6 | packed, 0 refs in game |
| alt-sources/human-fall-flat/Human.Fall.Flat…rar.part000–023 | 2,279.6 | packed, 0 refs |
| alt-sources/trauma sharedassets*.part sets (11 files) | 827.1 | packed chunks |
| assets/2k19-packs/entrance-orig.zip.part00–22 | 567.3 | packed; extracted copy in entrance/ |
| 2k26-raw WWE2K26_x64.exe.part000–028 + DenuvOwO_SRC_V4.rar | 719.9 | packed |
| assets/retargeted-2k26rig/*.glb.partNN (204 parts) | 401.0 | chunked GLBs, never reassembled in repo |
| assets/2k19-packs/wwe2k19-entrance-pack.tar.gz.part00–07 | 175.1 | packed; extracted copy exists |
| assets/2k19-packs/wwe2k19-moves-pack.tar.gz parts | ~123 | packed; extracted copy exists |
| imports/incoming/2k moves 2k28.zip | 76.3 | packed, untouched |
| root zips ×13 (god-mode-os 18.7, harness 9.1, palmier 8.8, sca 5.9…) | 59.7 | packed; extracted twins beside several |
| imports/incoming/modly-main.zip | 24.5 | packed; extracted twin exists |
| assets/characters chunk parts ×9 (kiko_tanaka, theory) | 165.6 | chunked GLBs |
| assets/moves/clips/*.json.jgz ×150 | 9.6 | gzipped clips (game-ready form) |

No `.pak/.wad/.iso/.bin` found in listed entries (`.pac` WWE packs are the
retail container here — 1,100+ of them, see below). Code search
`extension:zip/tar/7z/rar/pak/wad/iso/bin` returned 0 — code search does not
index binaries; listings above are the evidence.

## Extracted but sitting in retail containers / unwired

- **2K19 `.pac` packs:** entrance 226.7 MB (185 .pac), entrance-full 743.1 MB
  (919 .pac), moves 20.9 MB+ (13 .pac, motion dir unlisted). Extracted from
  archives, never decoded to GLB/JSON. HTML refs to `2k19-packs`: **0**.
- **2K26 entrance video/audio:** `.bk2` files in models/2k26 + 2k20
  (57.8 MB locomotive, 51.5 MB gangrel…), `.wem` audio. HTML `.bk2` refs: **0**.
- **alt-sources retail games:** firepro (exe+cdx 36.7 MB), gang-beasts
  (Unity dlls 87.7), toribash (15.7), wrestling-empire (47.7),
  red-faction-guerrilla extracted (192.8, capped anims), trauma Unity data.
  HTML refs to `alt-sources`: **0**.
- **Reference decodes:** wwe2k26 create-moveset jsfb dumps (35.8+26.0+14.7 MB…),
  10 `.json.gz` catalogs, vpw2 3,711 files/27.3 MB (capped), wwe2k22 bf00–02
  listings (38 MB) + 492 unexpanded dirs.
- **Moves data:** def-jam 502 files, aki-n64-five 428, no-mercy 510, vpw2 102,
  urban-reign 105, datasets 1,176 (capped) — mostly JSON indexes, partial wiring.
- **mdickie_extracted:** only 3 catalog JSONs (8.6 KB) — catalogued, not extracted.
- **multisource:** 3 index JSONs, 0 HTML refs.

## Wired into BANNON_v150.html (grep, 1,157 unique asset refs)

models 733 (2k26 423, 2k19 111, wk2 21, props 18, 2k25 14, koc2 12, 2k23 11,
2k22 9, 2k24 8, env 7, wk1 5, vpw2 3), images 92, characters 89, moves 65,
creation 46, data 35, vendor 24, reference 16, portraits 11, ring 7, mocap 6,
audio 5. Zero refs: alt-sources, 2k19-packs, retargeted-2k26rig, 2k26-raw,
drive-archive, imports, entrance-full, clips-animit-retargeted,
mdickie_extracted, multisource, models/crowd.

Verdict: boss is right on substance. The game wires a slice (mostly 2K26/2K19
GLBs + clips + creation); the bulk of the repo — whole retail games in
alt-sources, 2K19 .pac packs, chunked archives, retargeted rigs, reference
decodes — is extracted-at-best, mostly still packed, and unwired.

## Extraction + wiring queue for Chimera build (priority order)

1. **2K19 .pac decode** (entrance-full 919 + entrance 185 + moves): entrances,
   props, motion → GLB/JSON, wire entrance system. Biggest wrestling-native win.
2. **Retargeted-2k26rig reassembly** (204 parts → GLBs) + wire as alternate rigs.
3. **clips-animit-retargeted + capped clip dirs**: full enumeration (tree route,
   contents cap blocks), gzip to .jgz, wire moveset library (673 movesets).
4. **2K26 .bk2/.wem entrances**: transcode video/audio, wire tron/entrance.
5. **Characters chunk GLBs** (kiko_tanaka/theory parts) reassemble + wire roster;
   characters 2.0 GB vs 89 refs — wire remaining attires.
6. **alt-sources wrestling games** (wrestling-empire, firepro, trauma):
   extract moves/arenas/roster data into Chimera systems.
7. **Reference decodes** (wwe2k26 562 dirs, wwe2k22 492 dirs): enumerate, then
   moveset/creation tables into data layer.
8. **imports/2k moves 2k28.zip** (76.3 MB): unpack, inventory, wire.
9. **Non-wrestling alt games** (overgrowth 8.1 GB, human-fall-flat 2.3 GB,
   gang-beasts, toribash, red-faction): physics/animation study extraction only.
10. **Root/import zips with extracted twins**: dedupe after verification;
    drive-archive video → tron/evidence library.

Unverified: true repo total (history + unexpanded dirs), contents inside every
packed archive, capped-dir true counts, crowd depth-5 textures.
