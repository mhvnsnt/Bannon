# 2K26 Move → Clip Linkage

**What this is, in plain language:** every WWE 2K26 move has a number (its move
ID). Every animation clip lives in a file named after a range of numbers. This
work links each of the 8,167 2K26 move IDs to the animation clip file — and,
where the file has been extracted, to the exact clip record — that plays it.
That is SPEC §5 gap G4, closed.

**Status:** 8,164 of 8,167 move IDs (99.96%) are linked to a clip file.
202 moves have actual clip records in hand (194 verified + 8 CaeAdvanced-only).
The other 7,962 are "file-known": the clip file is named and sits in the
bakedfile01/03 CAK catalogs, but the file has not been extracted yet — the
Oracle VM disk is at 2.2 GB free, so no new CAK extraction was done. Extracting
the remaining MotionArea files and re-running `build_linkage.py` turns
file-known moves into verified moves with no other work.

## The join chain (how a move ID becomes a clip)

1. **Move ID == motion ID.** CAMMoveData's f1 field is the move ID, and the
   same number is the animation ("motion") ID the game uses. 8,167 distinct
   values across 14,999 CAMMoveData records.
2. **Motion ranges.** `bakedfile01/Animation/Data/MotionAreaData.jsfb` lists
   410 records; the 393 real ones are number ranges that tile the whole motion
   space [0, 65535) exactly — no overlaps, no gaps. Area 1 has no start field
   in the file; its range is [0, 20), because `MotionArea_00000_00020.clips`
   exists in bakedfile01.
3. **Range → clip file.** A motion in range [start, end) lives in
   `Animation/Acts/Basic/MotionArea_{start:05d}_{end:05d}.clips`.
   The bakedfile01 CAK catalog proves it contains all 393 MotionArea files;
   bakedfile03 holds 219 of them (a subset, same files).
4. **Clip record header = motion ID.** Every clip record in a MotionArea file
   stamps its own motion number as a u32 at offset 0x08. Verified: the 5
   records of `MotionArea_00023_00028.clips` carry 23, 24, 25, 26, 27 in
   order, and across all 4,543 MotionArea records parsed, 100% have their
   header motion ID inside their file's range, 0 outside. This is the key
   that joins a clip record to its move.
5. **Clip IDs are FNV-1a-64 of the lowercased clip name.** Verified against
   Aurora's worked example (`273_a_00_M_facial` → `0xC93E7DDB8B7141E1`) and
   against every name in `1008407.adefs` matching its `.clips` IDs.
6. **Entrances/victories (CaeAdvanced).** The `.adefs` stem is
   1,000,000 + motion ID (e.g. `1008407.adefs` → motion 8407), and the clip
   names start with the motion number: `8407_a_00_wm` (body),
   `8407_a_00_WM_facial` (facial), `8407_00_c0` (camera),
   `8407_00_o2755_gen_ringmat_1` (object). All 155 `.adefs` files are
   Oodle-compressed; they were decoded with Aurora's CAK helper under Wine.
   1,634 out of 1,634 `.adefs` clip-name references resolve to catalogued
   clip IDs — 100%. 80 distinct CaeAdvanced motions (6185–9700); 8 overlap
   CAM move IDs (6406, 6470, 6502, 6628, 6633, 6707, 8712, 8714).

## Counts

| Status | Move IDs | CAM records | Meaning |
|---|---|---|---|
| verified | 194 | 639 | Clip file extracted AND ≥1 clip record with header motion ID == move ID parsed |
| cae-only | 8 | 16 | Named clips via a CaeAdvanced `.adefs`/`.clips` pair |
| file-known | 7,962 | 12,772 | Clip file named by the range rule, present in CAK catalogs, not extracted yet |
| unlinked | 3 | 1,571 | No clip file (see below) |
| **Total** | **8,167** | **14,999** | |

Unlinked moves: 65535 (the "no move" marker — 1,569 records: reactions,
reversals, weapon and system moves; their clips likely live in
`reversals.clips`, which has 2,432 records but no header motion IDs and no
known names), 68214 ("Neck Crank - Escape"), 100000 ("6-7").

Clip catalog: 147 `.clips` files, 8,015 records, 0 parse errors. `.adefs`:
155 files decoded, 0 errors. All 2K26 clips seen so far run at 60 fps.

## What the SPEC got wrong (corrected hypotheses)

The SPEC (§5) guessed the clip references lived in CAMMoveData's sub-tables.
A full-field survey proved otherwise — these are parameters and flags, not
clip references:

- **f10 (7-vector), f15 (2-vector), f18 (1-vector):** bit-flags and small
  ints/enums. f10 is nonzero in 6,574 of 14,999 records as 7×u32; f15 is
  (0,0) in 8,817 records; f18 is 0 in 14,270 records.
- **f32/f54/f55 sub-tables:** parameter blocks — small ints (12/4, 20/8,
  24/8) and floats (25.0, 17.0); f54 values look like percentages/weights
  (35/40/90/75/50/100).
- **f3 and f5 (u64 fields):** 0 matches against all 6,240 distinct clip IDs.
  A survey of every 8-byte field in every record found NO field equal to any
  catalogued clip ID. **CAMMoveData stores no clip IDs at all.**
- **Aurora's 2K25 claim** (in `append-2k25-cammove-entry.js`) that the motion
  ID is the low u16 of f3's payload does NOT hold for 2K26 v1.06: low16(f3)
  == f1 in 0 of 14,997 records. 2K25 and 2K26 lay this table out differently.
- **Clip count ≠ range span.** `MotionArea_00028_00154` has 518 records for
  a 126-motion span; `MotionArea_00020_00021` has 10 records for 1 motion.
  So the clip index is NOT `motionId - start`. One motion maps to MANY clip
  records (variants): motion 100 has 95 distinct clips, motion 170 has 60,
  motion 40 has 54. The bakedfile01/bakedfile03 copies of the same file
  explain exact 2× duplication (motion 100: 190 records / 95 distinct IDs).
  Variant roles (male/female, attacker/receiver) are NOT labeled in the
  files — MotionArea files store only the FNV-1a ID, not the name. A
  brute-force search of 18,900 name-template candidates against 7 motions
  found 0 hits, so MotionArea names do not follow the
  `{motion}_{letter}_{nn}_{suffix}` template.
- **Header field @0x40 is undecoded.** Observed families: (26 tracks, 24)
  ×3,732; (73 tracks, 1) ×2,128; (64 tracks, 62) ×1,066; small-track
  families with 0/1/2. May encode the variant role — open question.

## Files in this landing

| Path | What it is |
|---|---|
| `assets/moves/2k26/move-clip-linkage.json` | The linkage: one entry per move ID (8,167) |
| `assets/moves/2k26/linkage-index.json` | Counts, method, notes (the summary) |
| `assets/moves/2k26/nonmove-motion-clips.json` | 286 non-move motions (locomotion, idles, etc.) with extracted clips |
| `assets/moves/2k26/clip-catalog.json` | 147 `.clips` files, 8,015 records (IDs, frames, tracks, header motion IDs) |
| `assets/moves/2k26/adefs-catalog.json` | 155 `.adefs` files decoded (state names, clip names, end frames, events) |
| `assets/moves/2k26/motion-areas.json` | The 393 motion ranges + clip filenames |
| `src/data/moveClipLink2k26.ts` | Resolver: filename lookup (no data file needed), FNV-1a, linkage types + lookups |
| `tools/2k26-clip-link/` | The builder + catalog scripts (see its README) |
| `docs/2k26-clip-link/README.md` | This file |

Joining to the moveset library (SPEC §4): join on `move_id`. A move's
`animation.clip_ref` takes a `clip_id` from its entry, and
`animation.clip_file` takes `clip_file`. `src/data/moveClipLink2k26.ts`
has the types and the lookup helpers.

## Spot-checks (verification)

- **Motion 24, "Ground Attack Reversal - Head"** → area 4 [23, 28),
  `MotionArea_00023_00028.clips` index 1, clip `0x0E6B46B708ADA910`,
  111 frames, 26 tracks, 60 fps. Verified.
- **Motion 54650, "DDT 1"** → area 631 [54600, 55000),
  `MotionArea_54600_55000.clips`, in bakedfile01 + bakedfile03. File-known.
- **Motion 6406 (TBD name, cae-only)** → stem 1006406, named clips incl.
  `6406_a_00_WM_facial` (1,111 frames), `6406_00_c0` (camera),
  `6406_00_o2755_gen_ringmat_1` (object).
- **Motion 100, "Waist Lock Grab & Lockup (2k22)"** → 95 distinct clips
  (190 records across the bf01/bf03 copies).
- **FNV-1a check:** `273_a_00_M_facial` → `0xC93E7DDB8B7141E1`, matching
  Aurora's own example; the TS `clipNameId` reproduces it exactly.
- **TS module smoke test** (Node 24 type-stripping): filename lookup,
  area lookup, FNV, and linkage lookups all pass against the shipped JSON.

## What this does NOT do (follow-ups)

- **Playing clips in Bannon.** Clip-payload (group90 keyframe) decode exists
  in Aurora's `clips-codec/parse-clips-record.js`, but retargeting the
  keyframes to Bannon's rig and rendering them is a separate
  animation-pipeline job. This landing is the map, not the player.
- **Remaining extractions (disk-blocked).** The other ~380 MotionArea files
  need CAK extraction on the Oracle VM, which is at 2.2 GB free. Needs
  Mars's disk-relief decision (volume expansion, or moving 2K sources to
  TeraBox). After extraction: re-run the catalog scripts, then
  `build_linkage.py`, and file-known moves become verified.
- **Reversal clip names (SDB-blocked).** `reversals.clips` has no header
  motion IDs, so its 2,432 records link by name only — and the names live
  in `ENG.sdb`, which is outer-encrypted/obfuscated at rest (starts
  `53 4A 95 03...`, high entropy; Aurora's transform26 and the legacy
  rolling-XOR do not decode its header). Parked; also the blocker for the
  TBD move names (SPEC G3).
- **Variant roles.** Which clip of a motion is the attacker, the receiver,
  male, female — not labeled in the files. The @0x40 header field and the
  track-count families are the lead to chase.
- **MotionAreaData's root-f1 vector** (468 entries, mostly single values
  67–60900; 281 overlap CAM f1) — semantics still open, not needed for the
  linkage.

## Sources

- **Aurora's Animation Toolchain + Converter, 2.1.14 (Beta 4)** — pulled
  from `https://auroraforge.live/downloads/source/tools/` (SHA-256-verified;
  see `tools/2k26-clip-link/README.md` for hashes and the VM paths). The
  Aurora source is NOT vendored into this repo; the builder here works from
  already-built catalog JSONs, so no Aurora dependency exists at build
  time. The parsers used were `animation/tools/aurora-formats/clips.js`,
  `clips-layout.js`, `adefs-file.js`, `adefs-payload.js`,
  `adefs-container.js`, `sdb.js`, `sdb-2k26.js`, `sdb-read.js`, and the
  CAMMoveData/FlatBuffers helpers.
- **Game data:** WWE 2K26 v1.06, bakedfile01 + bakedfile03 extracted subsets
  on the Oracle VM (`/data/2k/extracted/2k26-subsets/`), CAK catalogs in
  the sourcing lane, CAMMoveData from the moveset-library workstream.
