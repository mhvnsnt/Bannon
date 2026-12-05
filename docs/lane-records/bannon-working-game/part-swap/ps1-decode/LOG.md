# PS-1 Lane Log — CASBodyAdjustments decode + Body_Morph hash resolution

Workdir: `~/workspace/bannon-working-game/part-swap/ps1-decode/`
Started: 2026-11-23 ~06:12 EST. Decode-only; no engine code, no pushes, no exe work.

## 06:12 — Setup
- Read PLAN.md §0–§3, §6, §8 brief; REPORT.md (part-swap) §2a+§8; 2K26-BODY-MORPHS.md.
- Read `decode_jtables.py` (payload copy). NOTE: its docstring has an approval gate
  ("do not run against vm-data until Mars/parent approves") — the PS-1 brief from the
  coordinator explicitly instructs running it, which is the parent-agent approval.
  The bf01 survey was already run by the part-swap lane (survey-bf01.json, 78 files).
- Key finding from survey re-read: `classify_field` misclassifies small-int scalars
  as uoffsets (f0/f1/f2 "table"/"vec_scalar?" hits are mostly small ints like 1,2,3).
  The 8-byte scalar_readings window bleeds across adjacent fields (CASPartTags
  f0/f1/f2 share bytes). A raw vtable-level decode is required — writing
  `deep_decode.py` (own analysis on top of the decoder's primitives, not a rewrite).

## Next
- Raw field dump of CASBodyAdjustments (per-shape, per-field value distributions).
- Hexdump + hash extraction of all 24 Body_Morph files + BodyMorphTypes.jsfb.
- Raw dumps: BodyTypeMatrixData (inner vec_table), CASPartTags, CASFacialParts.
- Three correlation passes; hash resolution attempts; REPORT.md.

## 06:35 — CASBodyAdjustments structure CRACKED
- Raw vtable-level decode (`deep_decode.py`): the survey classifier misread small
  ints as offsets and bled 8-byte windows across fields. Real record:
  f0=u32 from-BODY_TYPE-id (or absent), f1=u32 to-BODY_TYPE-id, f2=u32 channel
  2..11, f3 absent, f4=f32 weight, f5=u8 flag (6-field records only).
- 8,850 records = 885 groups x 10 (f2 cycles 2..11 deterministically, f2=i%10+2).
  885 = 59 to-ids x 15 from-ids. Small family (33 to-ids x {None + 14 from-ids})
  + 10000+ family (26 to-ids x 15 from-ids). Diagonal (f0==f1, 28 groups) all
  weights 1.0; 407/885 groups all-1.0. f4 range [0.21, 1.0], 1,233 damped.
  CORRECTION to survey: f4 is NOT 1.0 in all records.
- f5: set on 3,005 records; present on 98.5% of damped records; near-absent on
  diagonal (1/280). Meaning unresolved; consistent with explicit/active marker.
- All 59 f1 ids + all 39 matrix ids are BODY_TYPE part ids (verified vs the
  decoded BODY_TYPE jtable: 125 records, 124 ids). BODY_TYPE root f0 = u8 69 =
  CASPartCategories index. f47 = gender (2 male / 12 female).
- BodyTypeMatrixData = 39x39 matrix, EVERY cell (0.5, 0.5) — uniform default,
  no per-pair info. Rows/cols differ by one id each (rows have 10000 + dup 1;
  cols have 21 + 10031).

## 07:00 — Body_Morph files CORRECTED: 10 x u64 per region, not one 16-byte hash
- Each 112 B region file = root table -> vector of 10 u64 values (count=10 at
  0x1C, 10x8 B = exactly the rest of the file). 120 distinct u64s, none shared
  between regions; min/max pairs byte-identical (all 12 regions).
- BodyMorphTypes.jsfb: 13 records, each f0 = vector of 3 u64s [0, A, B]; rec 0
  all zeros; rec 3 has f1=0x01 flag. 24 more hashes, none in region files.
- Total 144 target hashes.

## 07:15 — Hash function IDENTIFIED; resolution attempted, 0/144
- CAK catalog hash = FNV-1a-64 of the LOWERCASE NATIVE PATH (confirmed
  1,892/2,000; the 108 mismatches are .dds display names vs .tex native names).
  Identical-content files (Chest min/max) have different catalog hashes, so the
  catalog hash is name-based, not content-based.
- Direct match vs: catalog f13 (14,404) 0; BODY/HEAD f13 (165) 0; CAK catalogs
  bf01 (41,298) / bf02 (197) / bf03 full 7,800 / bf50 (89) / bf52 (2,515) 0
  (both byte orientations). Alternate name forms (51,810 names x 5 variants) 0.
  Brute-force candidate names/paths (57,788 strings) 0.
- bf01 has only the 25 Body_Morph pointer files as morph-named entries; 0 CAS
  .mcds; bf03 catalog has 0 morph-named entries. Geometry is NOT in
  bf01/bf02/bf03/bf50/bf52. Handoff to k2 (bf03: nothing to resolve there —
  catalog already covers all 7,800) and full-pull bf100/fg-02 (no catalogs yet).

## 07:30 — Three correlation passes DONE
- Pass 1 (CASPartTags <-> f13): NO match in any form (6 composite orders,
  raw-byte composites, 32-bit halves, catalog hashes). BUT tags table decoded:
  f0=category index; f1=paired-record index (16 mutual L/R pairs, f5=1/2 side);
  f4=per-category cap (1 default; 60 body paint + pierce; 3 facial hair; 10 head
  blemishes); f9=region-tag hash (31 groups; biggest = head-region, 38 recs).
- Pass 2 (CASPartCategories packed ints <-> jtable counts): PREMISE DISSOLVED —
  f2/f3/f4 are single u8 bytes; 5121/6145/7169/8193 were 8-byte bleed artifacts.
  f3=1 on exactly the 10 L/R-paired categories (10/10 + 4/4 negative control).
  jtable counts decoded for all 54 (stock decoder fails on all 50 bf02 jtables:
  root f0 is the u8 category byte, not the vector). Total 14,440 verified.
  CORRECTION: GOATEE 53 + MUSTACHE 43 + SIDEBURNS 26 = 122 facial-hair parts
  exist in the catalog (REPORT's "0 facial-hair parts" is wrong).
- Pass 3 (CASFacialParts 112 <-> GLB 112 morph names): count match is
  COINCIDENCE. CASFacialParts = 7 groups x 16 head-type variants (None + 1-7 +
  10000-10007 = HEAD_TYPE ids); f2 = unique u64 per record; FNV(name) 0 hits;
  group runs don't align with FACS name groups.
- Bonus: _MasterLookupList decoded (74 jtable filenames; BODY_MORPH has NO
  jtable — empty slot; list skips category 59). cat_u8 == category index
  verified on all 52 jtables. 10 jtables not in hand (BODY, BODY_HAIR, HEAD,
  CHECK_HEAD_HAIR, FACE_PHOTO_MASK, BODY_DEFORMITY_MASK, MANNEQUIN,
  HEADTEXTURE, FULLBODY_BLEND, STITCH).

## 07:40 — Deliverables
- REPORT.md (this workdir) + HANDOFF-HASHES.md (144-hash list + FNV-1a rule for
  k2 / bf100 / fg-02 lanes) + JSON data files (groups, hashes, counts, raw dumps).
- Workdir 800K logical. No engine code, no pushes, no exe work, no VM SSH
  (down per coordinator note; bf03 catalog local, so no VM need arose).

