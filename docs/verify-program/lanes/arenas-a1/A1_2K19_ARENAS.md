# A1 Lane — WWE 2K19 Arena PACs: Unpack + Wire into Bannon

**Date:** 2026-11-19 (evening EST). **Branch:** `muse/a1-2k19-arenas` (from Bannon main).
**PR:** [#141](https://github.com/mhvnsnt/Bannon/pull/141) — NO merge (Mars reviews first). Commit `3ab5c2ca`, 38 files, verified open + mergeable.
**Status:** DONE — full index + representative set converted + 4 arenas wired.

## What was delivered

### 1. Full index of all 163 arena PACs (in the PR)

`assets/reference/wwe2k19/arenas/`:

- `ARENA_INDEX.md` — human-readable index: per-PAC contents, the 181-slot
  arenaInfo cross-reference with names, coverage gaps, known issues, what remains.
- `arena-index.json` — machine-readable index (173 PACs: 163 arena + misc01 +
  misc04 + 8 ss_ramp voice PACs). 1.23 GB packed → 2.84 GB unpacked, 7,624 files,
  3,889 YOBJs, 1,026 DDS textures + 119 TextureLibrary blobs.
- `arenaInfo.json` — the game's own arena table (181 `arenaInfo#####` entries),
  parsed from `misc04_arena.pac` file 0398.bin. This is the Rosetta Stone: each
  entry names the Stadium / Apron / Floor / CeilingLighting / Barricade / Crowd
  part IDs for one arena slot.
- `arena-xref.json` — slot → name + part IDs.
- `locator-names.json` — arena names from the mod pack's locator filenames
  (the authoritative name source).

Per-group totals: stadium 13 PACs (753 YOBJs), entrance 67 (1,554 YOBJs),
floor 29 (1,474 YOBJs), apron 50 (28 YOBJs — mostly texture-only), ceilinglight 3
(77 YOBJs), ledapron 1 (3 YOBJs).

### 2. Representative set converted to GLB (8 PACs, ~40 MB, in the PR)

`assets/reference/wwe2k19/glb/arenas/` (+ `README.md`, per-GLB `*.stats.json`,
renders in `arenas/renders/`):

| GLB | Source | Meshes | Verts | Tris |
|---|---|---|---|---|
| arstadium00029.glb | Raw shell (arenaInfo01) | 216 | 191,917 | 162,604 |
| arstadium00022.glb | SmackDown shell (arenaInfo00) | 215 | 191,917 | 162,603 |
| arstadium00011.glb | WrestleMania outdoor bowl | 148 | 34,262 | 24,557 |
| arentrance00105.glb | WrestleMania 31 stage | 77 | 137,236 | 83,244 |
| arentrance00018.glb | NXT TakeOver: Arrival stage | 74 | 72,884 | 60,852 |
| arfloor00062.glb | Arena 106 floor | 75 | 86,123 | 78,380 |
| arceilinglight00007.glb | WM31 lighting truss rig | 57 | 162,168 | 116,237 |
| arledapron05.glb | Only LED apron in the pack | 4 | 851 | 384 |

All 8 pass index validation (every triangle index in range) and import into
Blender 4.0.2. Renders visually inspected: the Raw/SD shells show the arena
bowl + roof trusses, the WM bowl is a clear outdoor stadium, the WM31 stage
shows the WRESTLEMANIA sign geometry, the ceiling rig is a full lighting truss
with hanging trusses/cables/speakers. Renders are untextured (textures not
embedded yet) and the stadium views are exterior/bowl shots.

### 3. Four arenas wired into Bannon's arena system (in the PR)

`unreal/Content/Data/Arenas/wwe2k19_{raw,smackdown,wrestlemania34,wrestlemania31}.json`
+ matching `venues/wwe2k19_*.json` shells:

- **wwe2k19_raw** — arenaInfo01, Stadium 29 GLB.
- **wwe2k19_smackdown** — arenaInfo00, Stadium 22 GLB.
- **wwe2k19_wrestlemania34** — arenaInfo15, Stadium 11 GLB.
- **wwe2k19_wrestlemania31** — arenaInfo105, Stadium 11 + Entrance 105 + Ceiling 07
  GLBs (the most completely covered arena in the pack).

All 4 are Bannon-branded (Bannon orange `#ff7a1a`, Bannon labels, reskin note in
`canon`), 2K19 geometry wired as `FBannonPropPlacement.Source` GLB paths at the
origin, provenance + gaps recorded in `canon.notes`. All 4 validate against
`BannonArenaDefinition.h` (`tools/arenas/validate_arena_json.cjs` passes, run
locally against a mock tree). `_index.json` was NOT edited — it is
exporter-generated, and the exporter `--check` gate only compares files it
generates, so the new JSONs are safe. No existing arena JSON was touched.

## Key findings

- **arenaInfo is the Rosetta Stone.** `misc04_arena.pac` file 0398.bin is a
  name-table archive of 181 `arenaInfo#####` JSON entries. Stadium 22
  (SmackDown) is shared by 89 arenas; Stadium 29 (Raw) by 8; Stadium 11 by 7
  (WM34, WM31, WM29, WM32...).
- **Entrance slot mapping proven:** `arentrance#####` = arena slot `#####`,
  from texture names inside the PACs (00018 NXT textures → NXT TakeOver:
  Arrival; 00105 `WM31_logo` → WM31; 00057 `wm12_logo` → WM12; 00115 `WM32_A/B`
  → WM32; 00139 `armage99_logo` → Armageddon 1999; etc.). All 67 entrance PACs
  have arenaInfo entries.
- **Name sources ranked:** locator filenames (authoritative) > PAC textures >
  community Google Sheet (stale — it maps slot 15 to WM31, but the locator
  proves 15 is WrestleMania 34).
- **Marquee aprons are missing from the pack:** Apron 74 (SmackDown), 85 (Raw),
  90 (WM34) have no PACs. 55 apron IDs used by arenaInfo have no PAC at all.
  Floor coverage is nearly complete (only 0/16/57 missing). 20 stadium IDs and
  14 ceiling IDs are missing. Stadium PACs 13/16/18/19 exist but are referenced
  by NO arena.
- **Superset caveat RESOLVED:** the deleted smaller arena pack's arena PACs are
  identical to the Essential Pack's (163 = 163), proven by parsing the deleted
  pack's zip central directory via HTTP range request. The only files unique to
  the small pack are 486 modder-organized unpacked menu graphics (re-downloadable
  from archive.org); their filenames were harvested for the name mapping.
- **Aprons are mostly texture-only:** 36 of 50 apron PACs contain no geometry
  (C351 flag file + TextureLibrary with apron_01/02 + normal/pattern maps).
  Only 14 aprons have YOBJ geometry.
- **Raw/SD shells are nearly identical geometry** (191,917 verts each, same
  bounds) — they differ in textures, not shape.

## The hard part: the YOBJ face-format fix

Arena YOBJs use a **multi-segment tri-strip header chain** the original
`yobj.py` `read_faces` did not decode. The face block is a chain of N 12-byte
headers `[tag 0x06??????, X, ptr]`; the first header's third word points at
the last header's X field, so `N = (w2 - face_off + 8) / 12` (4 → 1 header,
16 → 2, 28 → 3). The index data is one logical strip stream split into
segments: segment 1 runs to header 2's pointer (length = first header's count
minus 4); segment k ≥ 2 runs header k's X u16s from the end of the previous
segment (verified: segment 2's end == header 3's pointer, segments are
value-contiguous). Decoding only the first segment dropped up to 44% of faces
and produced out-of-range indices (Blender import failed).

The fixed `read_faces` (in `yobj_fixed.py`, lane dir) parses the header chain
(validating tags against the `0x06??????` mask and the segment-consistency
check), concatenates all segments, and runs the existing strip decoder on the
concatenated list. The 1-header (ch YOBJ) path is byte-identical to before.
Effect: entrance18 went from 36,823 to 60,852 tris; all 8 GLBs validate.

The fixed converter + `merge_yobj_glb.py` + `index_arenas.py` belong in
western-heart `tools/wwe/` — follow-up PR (see What remains). The W4 lane's
copy of `yobj.py` was NOT modified (verified identical to the original).

## Tools (lane dir: `~/workspace/bannon-verify-and-complete/lanes/arenas-a1/`)

- `yobj_fixed.py` — fixed `yobj.py` (multi-segment `read_faces`).
- `merge_yobj_glb.py` — merges all YOBJs in a PAC into one GLB (static path
  for single-bone parts, skinned path otherwise; index rebasing).
- `validate_glb.py` — index-range validator (numpy).
- `render_arena_glb.py` — Blender 4.0.2 headless EEVEE renderer (1280×720).
- `index_arenas.py` — the PAC indexer (on the VM at `/tmp/index_arenas.py`).
- `arena_info.py` — arenaInfo name-table parser (on the VM at `/tmp/arena_info.py`).
- `gen_arena_jsons.py` — generates the 4 arena + 4 venue JSONs from buc.json.
- `gen_arena_index.py` — generates ARENA_INDEX.md from the index JSONs.
- `gh_tree.py`, `gh_get.py` — GitHub API helpers.
- `glb/`, `renders/` — the 8 GLBs + stats + 8 renders (copies of what is in the PR).
- `bannon-docs/` — fetched Bannon arena docs/JSONs (main + PR #112).

## Known issues / caveats

- **EB29 zlib errors (66 PACs):** one part per affected PAC fails to
  decompress (`zlib decompress failed: Error -5 ... incomplete or truncated
  stream`, part id EB29). Systematic unpacker edge — the part's zlib stream
  appears truncated in the source PAC. Non-blocking (other parts unpack fine,
  all 8 GLBs validate). Worth one follow-up probe.
- **Textures are not in the GLBs yet:** DDS/TextureLibrary textures are
  indexed but not embedded; GLBs are untextured geometry. Follow-up: DDS →
  PNG/KTX2 → glTF.
- **VM disk hit 100%** during this lane (1.2 GB free at 23:52). Lane scratch
  was cleaned (`~/a1/unpack/*` deleted after the GLBs were downloaded); the
  remaining `~/a1/` footprint is ~47 MB (glb + renders + JSONs). Other lanes'
  data (wwe2k22 11 GB, overgrowth/firepro 4.8 GB each) is the bulk of the disk.
- **Render SSH drop:** the Blender render SSH session died (exit 255) but all
  8 renders had completed on the VM before the drop; verified by re-listing.
- The render script has no per-GLB try/except — one bad GLB kills the run
  (hit once on entrance18 before the face fix). Re-run per-GLB if rendering again.

## What remains

1. Convert the remaining 155 PACs (batch job on the VM; ~600 MB of GLBs —
   split PRs or Git LFS / releases for the bulk).
2. Embed textures (DDS → PNG/KTX2) into the GLBs.
3. Wire more arenas from the cross-reference (next best: arena 106 — Stadium 22
   + Apron 33 + Floor 62, all three PACs present; arena 161/162 — Stadiums 6/5
   + Floors 86/87).
4. Push the `yobj.py` face fix + `merge_yobj_glb.py` + `index_arenas.py` to
   western-heart `tools/wwe/`.
5. Probe the EB29 unpacker edge (66 PACs, one part each).
6. Source the missing marquee aprons (74/85/90) + stadiums from the full game
   install or another pack.
7. (Optional) Better stadium renders with an interior camera angle — the
   current stadium renders are exterior/bowl views.
