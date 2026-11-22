# 2K26 CAS jtable decode — run record (2026-11-21)

The 2K26 Create-A-Superstar part tables (`.jsfb` / FlatBuffers) decoded into
Bannon's CAW part data. Decoder: `tools/caw2k26/decode_jtables.py`
(survey → dump → emit-ts). Input: the local 131-file copy in the CAW lane
workdir (`bannon-2k26-caw/vm-data/`, bakedfile01-CAS + bakedfile02-CAS),
pulled from the Oracle VM 2026-11-20 — the decode ran against that copy,
not the VM.

**Approval gate: cleared 2026-11-21 ~06:49** by Mars's "keep working on
everything / get it all done" directive, which explicitly named running
this decoder. The gate (execution-risk flag on the pulled `.jsfb` files,
2026-11-20) is recorded in `tools/caw2k26/README.md`.

## Headline result

**54/54 jtables decoded, 14,440 parts.** Every category's part count is
now known — the `partCount: null` fields in the CAW catalog and in
`src/data/caw2k26.ts` can be filled from the table below.

**The jtables carry NO part names.** The only strings in the part records
are zero/bitmask flag fields (`000000`, `011100`, …) — not names. So this
pass emits **ID-only entries** (14,424 of them) plus the 16 genuinely
named CASTextures slots. Real names come from the SDB string pass, which
joins on the per-part f13 hash (see below). Display names show as
`<Category label> #<partId>` (e.g. `Hair #123`) until names land; itemIds
are stable and do not change when names do. Zero records were literally
named `TBD` — the TBD rule never fired, because there are no name strings
at all.

## Per-category counts

Face — 18 categories, 2,308 parts:

| Category | Parts | with f0 partId | with f13 hash |
|---|---:|---:|---:|
| HAIR | 734 | 615 | 734 |
| HEAD_OTHER | 518 | 428 | 518 |
| FACE_PAINT | 270 | 232 | 270 |
| HEAD_BLEMISHES | 110 | 95 | 110 |
| EYEBROW | 101 | 83 | 101 |
| HAIR_SHAVE_DESIGNS | 72 | 66 | 72 |
| HEADWRINKLE | 72 | 66 | 72 |
| EYE | 66 | 57 | 66 |
| MAKE_UP | 63 | 57 | 63 |
| GOATEE | 53 | 42 | 53 |
| MUSTACHE | 43 | 34 | 43 |
| HEAD_TYPE | 40 | 36 | 40 |
| TEETH | 38 | 34 | 38 |
| LIP | 34 | 31 | 34 |
| MARKS_SCARS | 30 | 29 | 30 |
| SIDEBURNS | 26 | 19 | 26 |
| EYELASHE | 24 | 23 | 24 |
| SCARS | 14 | 14 | 14 |

Body — 12 categories, 461 parts:

| Category | Parts | with f0 partId | with f13 hash |
|---|---:|---:|---:|
| BODY_TYPE | 125 | 102 | 125 |
| BODY_PAINT_ARM | 94 | 77 | 94 |
| BODY_PAINT_LEG | 59 | 51 | 59 |
| BODY_PAINT_BACK | 33 | 32 | 33 |
| BODY_HAIR_FRONT | 25 | 20 | 25 |
| BODY_PAINT_FRONT | 24 | 23 | 24 |
| BODY_VEIN | 24 | 23 | 24 |
| SkinColors | 20 | 20 (index) | 0 |
| BODY_HAIR_ARM | 19 | 15 | 19 |
| BODY_HAIR_BACK | 19 | 16 | 19 |
| CASTextures | 16 | 16 (index) | 0 |
| BODY_HAIR_LEG | 3 | 2 | 3 |

Attire — 24 categories, 11,671 parts:

| Category | Parts | with f0 partId | with f13 hash |
|---|---:|---:|---:|
| SHOES | 1,713 | 1,407 | 1,713 |
| JACKETS | 1,291 | 1,044 | 1,291 |
| TOPS | 1,074 | 905 | 1,074 |
| BOTTOMS | 946 | 774 | 946 |
| ARM_ACCESSORY | 791 | 642 | 791 |
| WRIST | 783 | 605 | 783 |
| KNEE_PADS | 752 | 586 | 752 |
| TIGHTS | 612 | 506 | 612 |
| UPPER_ACCESSORY | 491 | 412 | 491 |
| UNDERWEAR | 437 | 362 | 437 |
| OUTFITS | 432 | 352 | 432 |
| CAP_HATS | 326 | 272 | 326 |
| ELBOW_PADS | 325 | 267 | 325 |
| PIERCE | 309 | 246 | 309 |
| BRASSIERE | 279 | 234 | 279 |
| MASK | 279 | 220 | 279 |
| BELT | 213 | 170 | 213 |
| GLASSES | 198 | 160 | 198 |
| COMBINATION | 173 | 151 | 173 |
| SOCKS | 109 | 92 | 109 |
| MASK_DESIGN | 50 | 46 | 50 |
| KICKPADS | 47 | 45 | 47 |
| HORN | 27 | 25 | 27 |
| UNDERWEAR_DESIGN | 14 | 11 | 14 |

Totals: **14,440 parts** — 16 named (CASTextures only), 14,424 ID-only;
11,856 with a numeric f0 partId (82%), 14,404 with an f13 hash (100% of
the 52 main tables). Counts cross-checked three ways (survey record
counts, dump record counts, emitted parts) — all agree.

## What landed in this PR

| File | What it is |
|---|---|
| `tools/caw2k26/decode_jtables.py` | The decoder, with two run fixes (below) + the ID-only emit |
| `tools/caw2k26/README.md` | Decoder docs, updated with the run record |
| `tools/caw2k26/field-map.json` | Per-category field pins used by the emit (all 54) |
| `tools/caw2k26/survey.json` | Full structural survey of all 131 `.jsfb` files |
| `tools/caw2k26/master-lookup-list.json` | The 74-entry jtable name list from `_List.jsfb` |
| `src/data/caw2k26-parts.ts` | Generated parts module: 14,440 entries + hash map |
| `src/data/caw2k26-parts.ts.counts.json` | Per-category counts (the catalog fill source) |
| `docs/2K26-JTABLE-DECODE.md` | This file |

Not landed: the full per-record dumps (82 MB, 55 files) — they stay in the
lane workdir (`~/workspace/bannon-decrypted/jtable-run/dumps/`). Re-run
`decode_jtables.py dump` to reproduce them.

## Format findings (what the decoder learned)

- **Root table has 3 fields, not 1.** f0 is a 1-byte flag, f1 is the
  vector of rich part records (55–62 fields each), f2 is a same-count
  vector of 1-field wrappers around a 20-slot sub-vector (per-part
  auxiliary data — not dumped this pass). The decoder originally assumed
  field 0 was the record vector and exploded on all 54 jtables; it now
  scans all root fields and picks the richest vector of tables.
- **f0 = the game's numeric part id.** Unique within a table when present
  (1–17,140), but absent (default 0) on 2,548 of 14,404 records (~18%).
  ID ranges cluster by table (e.g. BRASSIERE starts at 10,000) — the
  10,000+ range may be variants/DLC, unverified.
- **f13 = a 64-bit per-part hash.** Present and unique on 100% of the
  14,404 main-table records, and unique globally (0 duplicates across
  all tables). This is the stable join key for the SDB name pass, and
  the source of the `h…` itemId suffix for records with no f0.
- **itemId scheme:** `<category idPrefix><category lower>_<partId>`,
  e.g. `hair_2k26_hair_123`; records with no f0 use `h` + the first 12
  hex chars of their f13 hash. The category MUST be in the id: 931
  (prefix, partId) pairs collide across categories that share a prefix
  (e.g. HEAD_TYPE and HEAD_OTHER both use `head_2k26_`). Verified: all
  14,440 generated itemIds are unique.
- **The 4 bakedfile01 tables differ.** CASTextures is the only table with
  real names (16 body slot names: head, torso, arm_l, arm_r, hand_l,
  hand_r, waist, leg_l, …). SkinColors is colour data with sub-tables
  and no f13. Both use the record index as partId.
- **The master lookup list** (`_MasterLookupList/_List.jsfb`) is a vector
  of 74 strings: jtable filenames, 63 named + 11 empty slots. 11
  referenced jtables are NOT in the local copy: BODY, BODY_HAIR, HEAD,
  CHECK_HEAD_HAIR, FACE_PHOTO_MASK, BODY_DEFORMITY_MASK, MANNEQUIN,
  HEADTEXTURE, FULLBODY_BLEND, STITCH, SKIN_COLOR (probably in
  bakedfile03 or another subset — a follow-up pull).
- **Decoder bug fixed:** `classify_field` read 4 bytes at a target with
  only `tgt < len(d)` checked; 4 tables (BRASSIERE, ELBOW_PADS, TIGHTS,
  UNDERWEAR) have a field pointing within 3 bytes of EOF. Guard is now
  `tgt + 4 <= len(d)`.

## Sanity checks (all passed)

- Generated TS parsed + executed under Node 24 (type-stripping) against
  a stub of PR #210's `caw2k26.ts`: 14,440 parts, 14,440 unique itemIds,
  14,404 hash entries, 54 categories, 0 empty/zero names, 0 unknown
  categories. (The check caught and fixed one emit bug: a Python
  implicit-concatenation that ate an empty-string literal.)
- Counts plausible per category (3–1,713, attire heaviest, as expected
  from 2K26's wardrobe depth); no zeros, no millions.
- CASTextures spot-check: the 16 slot names are real body-part labels.

## Depends on PR #210 (not in this PR)

- `src/data/caw2k26-parts.ts` imports `./caw2k26` (category table +
  `Caw2k26Part` type), which lands with PR #210
  (`muse/2k26-boltin-creation`). Until #210 merges, the generated file
  does not compile standalone.
- The catalog fill applies on top of PR #210: `partCount` in
  `assets/creation/wwe2k26-caw-catalog.json` (54 entries, all null
  today) and in `src/data/caw2k26.ts` (54 `partCount: null`) take the
  numbers from the table above / `caw2k26-parts.ts.counts.json`. A
  filled catalog JSON is staged in the lane workdir
  (`wwe2k26-caw-catalog.filled.json`) for the PR #210 lane to apply —
  the catalog itself was deliberately NOT recreated in this PR.

## Follow-ups (not this PR)

1. **SDB name pass** — resolve real part names from the 2K26 string
   database and fill `name` in the parts module (join on f13 hash).
2. **f2 auxiliary vector** — dump the per-part 20-slot sub-vectors
   (material/colour/variant data, exact meaning TBD).
3. **11 missing jtables** — pull BODY, BODY_HAIR, HEAD, CHECK_HEAD_HAIR,
   FACE_PHOTO_MASK, BODY_DEFORMITY_MASK, MANNEQUIN, HEADTEXTURE,
   FULLBODY_BLEND, STITCH, SKIN_COLOR from bakedfile03/another subset
   and decode them the same way.
4. **Gender/tags** — the part records likely carry gender locks and tags
   in undecoded fields; nobody has mapped them yet.
5. **Non-jtable survey notes** — `GeneralSettings.jsfb` (24 bytes) is not
   a table-list file and does not parse; `NGSS_Setting_FTC.jsfb` has
   67,151 records (a settings table, not parts). Both are in
   `survey.json` for the lanes that own them.
