# PS-1 Decode Report — CASBodyAdjustments + Body_Morph hash resolution

**Lane:** PS-1 (part-swap program, decode only) · **Date:** 2026-11-23 · **Coordinator:** working-game coordinator (0148c7dc)
**Workdir:** `~/workspace/bannon-working-game/part-swap/ps1-decode/`
**Scope kept:** no engine code, no pushes, no exe work, no VM SSH (down per coordinator note — and not needed: the bf03 catalog is local).

**Method note (read first):** the prior survey's field classifier (`decode_jtables.py`
`classify_field`) misreads this data in two systematic ways: it treats small-int
scalars as uoffsets (phantom "table"/"vec_scalar?" hits), and its 8-byte
`scalar_readings` window bleeds across adjacent fields (phantom "packed ints"
5121/6145/7169/8193, phantom "hashes" in CASPartTags). Every result below comes
from a raw vtable-level decode (`deep_decode.py` in this workdir — fields bounded
by the next field offset / `olen`), built on the decoder's primitives. Where the
raw decode contradicts the survey, the raw decode is right and the correction is
flagged **CORRECTION**.

---

## 0. Headline results

1. **CASBodyAdjustments is fully decoded structurally:** 8,850 records =
   885 (from-body-type, to-body-type) groups × 10 channels, each record a weight
   in [0.21, 1.0]. All 59 to-ids and all 29 from-ids are BODY_TYPE part ids
   (verified against the decoded BODY_TYPE jtable). The full weight matrix is
   saved as `casbodyadjustments_groups.json` — PS-4 consumable once geometry lands.
2. **Body_Morph region files hold TEN u64 hashes each, not one 16-byte hash**
   (CORRECTION). 12 regions × 10 = 120 hashes, plus 24 from BodyMorphTypes =
   **144 target hashes, 0 resolved** against everything in hand.
3. **The CAK catalog hash function is identified: FNV-1a-64 of the lowercase
   native path** (confirmed 1,892/2,000; the 108 exceptions are .dds display names
   vs .tex native names — the hash follows the native name). This turns future
   resolution into a direct catalog lookup.
4. **PROVEN: the morph geometry is in none of bf01 / bf02 / bf03 / bf50 / bf52.**
   bf03's full 7,800-entry catalog is in hand and contains zero morph-named
   entries and zero hash hits — so the (k2) bf03 extraction will not resolve
   these hashes either. The geometry must live in a CAK with no local catalog
   (bf100, fg-02, or another bakedfile), or behind a non-path hash.
5. **All three correlation passes are decided** (two negative-with-structure,
   one premise-dissolved — see §6–§8).
6. **Two corrections to the part-swap REPORT:** f4 is NOT 1.0 in all
   CASBodyAdjustments records (1,233 damped), and facial-hair CAS parts DO exist
   (GOATEE 53 + MUSTACHE 43 + SIDEBURNS 26 = 122 catalog entries).

---

## 1. CASBodyAdjustments.jsfb — record semantics (scope item 1)

File: `bakedfile01-CAS/CASBodyAdjustments.jsfb`, 223,224 B, file_id `Body`,
8,850 records.

### 1.1 Record layout (raw decode)

| Field | Type | Meaning |
|---|---|---|
| f0 | u32, absent on 330 records | FROM body-type id (a BODY_TYPE part id), or absent = default/unspecified source |
| f1 | u32, always present | TO body-type id (a BODY_TYPE part id) |
| f2 | u32 ∈ {2..11} | Channel index within the group (positional: f2 = (record index mod 10) + 2) |
| f3 | absent on all 8,850 | Unused field |
| f4 | f32 | Weight, range [0.2087, 1.0] |
| f5 | u8 = 1, present on 3,005 records | Boolean flag (see §1.4); only in 6-field records |

The 6 table shapes are just the combinations of (f0 present/absent) × (f5
present/absent) × padding: (14,20,5) 5,613 / (16,24,6) 2,905 / (14,16,5) 228 /
(16,20,6) 100 / (14,18,5) 2 / (14,22,5) 2. The survey's f0 "kinds" (scalar /
vec_scalar? / table / vec_table / absent) were misclassifications of the u32
ids — f0 is a plain u32 everywhere it is present.

### 1.2 The matrix: 885 groups × 10 channels

Records are ordered in **885 groups of exactly 10**, each group sharing one
(f0, f1) pair, with f2 cycling 2..11 inside the group. Record order is
from-id outer, to-id inner, channel innermost (30 f0-runs: 15 × 330 records
for the small family, 15 × 260 for the 10000+ family). 885 = 59 to-ids × 15
from-ids, split by family:

- **Small family:** 33 to-ids {1, 2, 10, 11, 12, 20–28, 30–34, 40–43, 50–53,
  60–65} × 15 from-ids {None, 1, 10, 12, 22, 23, 27, 28, 32, 33, 34, 43, 51,
  52, 53} = 495 groups.
- **10000+ family:** 26 to-ids {10001, 10002, 10010–10015, 10020–10028,
  10030–10032, 10040–10042, 10050–10052} × 15 from-ids {10000, 10001, 10010,
  10014, 10015, 10020, 10024, 10026, 10027, 10028, 10031, 10032, 10041, 10051,
  10052} = 390 groups.

**All 59 to-ids are BODY_TYPE part ids** (59/59 present in the BODY_TYPE jtable's
f0 set), and all 29 from-ids likewise. The 10000+ family is the female set:
BODY_TYPE f47 = 2 on all 71 small ids + the default record, 12 on all 53
10000+ ids — a clean gender split (see §2).

### 1.3 Weights

- 7,617 records at exactly 1.0; 1,233 damped (0.21–0.99). **CORRECTION:** the
  survey's "f4 = 1.0f in all records" came from sampling only the first 5 scalar
  values.
- Common damped values are round tenths (0.7 ×222, 0.5 ×191, 0.6 ×139,
  0.8 ×88, 0.9 ×85, 0.4 ×41, 0.3 ×4) plus ~300 computed-looking values
  (0.7031, 0.7088, 0.8009, 0.4093, … — ratios, not authored round numbers).
- **Diagonal groups (f0 == f1, 28 groups) are all-1.0** — morphing a body type
  into itself is the identity. 407/885 groups are all-1.0.
- Damping is spread across all 10 channel positions (25–193 damped records per
  position; position f2=11 is damped least, 25/885).
- 367 distinct 10-weight patterns; the all-1.0 pattern accounts for 407 groups.

**Reading:** each record is one cell of a (from-type, to-type, channel) weight
table. The natural engine reading is: when the body morphs from type f0 toward
type f1, channel j's contribution is scaled by this weight (1.0 = full,
< 1.0 = damped). The diagonal-identity property supports this; the exact
runtime use (slider transfer vs blend scaling) is not provable from the files
alone and needs no exe work to state — the table itself is the deliverable.

### 1.4 The f5 flag (unresolved, bounded)

- Set (u8 = 1) on 3,005/8,850 records; ~300/885 groups at every channel position.
- Present on 98.5% of damped records (1,215/1,233); only 18 damped records lack it.
- Near-absent on diagonal pairs (1/280 records).
- Per-group f5 counts spread 0–10 (214 groups with 0, 19 with all 10) — it is a
  per-record flag, not per-group.
- Groups with any damped weight average 4.87 f5 flags vs 1.66 for all-1.0 groups.

Most consistent reading: an "explicit / active adjustment" marker — records the
authoring tool touched (including 1,790 records whose explicit weight is 1.0).
Not proven; PS-4 should treat f5 as advisory, not as a gate.

### 1.5 The 10 channels vs the 12 regions (open, with a leading hypothesis)

Each (from, to) pair carries 10 channel weights, and each Body_Morph region file
carries 10 u64 hashes (§3) — the counts agree exactly, so channel j (f2 = j+2)
most plausibly addresses hash index j in every region file (positional mapping).
What the 10 channels ARE is not named anywhere in hand. Leading hypothesis: the
10 leaf regions — the 12 regions minus the two parents (Arms, Legs), whose
morphs would be composites of Arms_Upper/Arms_Lower and Legs_Upper/Legs_Lower.
Alternative: 10 global morph axes applied across all regions at once. The two
readings differ in how PS-4 wires the weights; the positional mapping (channel j
→ hash j) is the same either way, so PS-4 is not blocked on this question — but
it must not assume a channel→region-name mapping that the files do not state.

### 1.6 Coverage ladder (BODY_TYPE 124 ids → CBA 59 → matrix 39)

- BODY_TYPE jtable: 124 ids (71 small + 53 female).
- CBA covers 59 as to-ids (small ≤ 65 except 66/67; female ≤ 10052 except 10000)
  and 29 (+None) as from-ids. The uncovered ids (small 66–109, female
  10060–10085) have no adjustment data — plausibly later additions.
- BodyTypeMatrixData covers 39 ids (§2). Matrix ⊂ CBA-to-ids ∪ {10000}.

---

## 2. BodyTypeMatrixData.jsfb + BODY_TYPE / HEAD_TYPE jtables

### 2.1 BodyTypeMatrixData — a uniform 39×39 matrix

39 records; each has f0 = a body-type id (or None for record 0) and f1 = a
vector of 39 inner tables. Each inner table is (to-id, f32, f32). **Every one
of the 1,521 cells is (0.5, 0.5).** The matrix carries no per-pair information
in this file — it is a default/uniform grid; its information content is the id
vocabulary (39 ids: 19 small + 20 female) and the row/column structure.

Row/column asymmetry (observed, unexplained): rows lack 21 and 10031 but have
10000 and a DUPLICATE row f0=1 (record 34); columns have 21 and 10031 but lack
10000. Either the row set and column set genuinely differ in 2K's data, or
record 34 is a stale duplicate row. Flagged, not resolved.

### 2.2 BODY_TYPE / HEAD_TYPE jtables (decoded — the stock survey fails on them)

The stock `decode_jtables.py` survey errors on all 54 jtables: it assumes the
root table's first field is the record vector, but the root is
**f0 = u8 category index, f1 = record vector, f2 = parallel vector** (same
count; 1-field tables all containing u32 = 4 — meaning unresolved, uniform).
Decoded with the root parser in `decode_bodytype.py` / `jtable_counts.py`:

- BODY_TYPE: 125 records (124 ids + 1 default record with absent f0/f60),
  root f0 = 69 = CASPartCategories index of BODY_TYPE. f47 = gender (2 male /
  12 female, clean split). f6 = 9999 default, non-9999 only on ids 84, 103–109
  (values 1–8). f14 = 23 default (96), 24 on 17 small ids, 27 on 9 female ids,
  singletons 32/35/36 on ids 43/60/10070. f30/f36/f44/f45/f46/f53 move in
  lockstep (+4 on the default record + ids 1 and 10001; f30 = 108 only on id
  10000) — a set of related counts/offsets, meaning unresolved.
- HEAD_TYPE: 40 records, ids 1–19 male + 10000–10019 female + 1 default record.
  Root f0 = 70.
- Record counts for all 54 jtables: `jtable_counts.json`. Total 14,440 —
  exactly the catalog count (CASTextures contributes 16 via f0, SkinColors 20
  via f0; the naive sum needs that correction).

---

## 3. Body_Morph region files + BodyMorphTypes — the 144 hashes (scope item 2)

### 3.1 Region files: 10 × u64 each (CORRECTION)

Each 112-byte region file is a FlatBuffer root table with ONE field: a vector
of **10 u64 values** (count = 10 at 0x1C; 10 × 8 B = exactly the remaining 80
bytes — the file size proves the element width). The prior "16-byte hash payload
at 0x20" read only the first two u64s.

- 12 regions × 10 = **120 distinct u64 hashes**; no hash is shared between
  regions; the 10 values within a file are unsorted.
- Min/max pairs are byte-identical in all 12 regions (md5-verified) — the pair
  members carry the same 10 hashes, so min/max is an engine-side scaling of the
  same targets, not different geometry.
- Full inventory: `region_hashes.json`.

### 3.2 BodyMorphTypes.jsfb

13 records; each f0 = vector of 3 u64s `[0, A, B]`. Record 0 is all zeros;
records 1–12 carry two non-zero hashes each = **24 more hashes**, none of which
appear in the region files. Record 3 alone has f1 = 0x01 (a flag byte; the
survey's "1025" was bleed). If records 1–12 are the 12 regions in alphabetical
order (the order the brick lists them), record 3 = Arms_Upper — unproven.
Inventory: `bodymorphtypes.json`.

### 3.3 What the hashes are (best model)

Each hash is most plausibly an asset reference — the FNV-1a-64 of the lowercase
native path of the file holding that morph target's geometry (§4). The 10
hashes per region are the region's 10 channel-targets (§1.5); the 24
BodyMorphTypes hashes are a second, unmapped set (possibly per-region min/max
or male/female pairs — unproven).

---

## 4. The hash function — IDENTIFIED

**CAK catalog hash = FNV-1a-64 of the lowercase native path.**
(FNV-1a-64: offset `0xcbf29ce484222325`, prime `0x100000001b3`.)

- Confirmed on 1,892/2,000 bf01 (name, hash) pairs; the 108 exceptions are
  entries whose display `name` ends `.dds` while the `nativeName` ends `.tex` —
  the hash follows the native name in all 12 checked cases.
- Decisive supporting evidence: `Chest_00000.jsfb` and `Chest_10000.jsfb` are
  byte-identical but have DIFFERENT catalog hashes — so the catalog hash is a
  function of the path, not the content.
- Consequence: any future CAK catalog resolves these hashes by direct lookup —
  no extraction needed for the match itself (extraction is only needed to GET
  the geometry after a hit).

---

## 5. Hash resolution — 0/144, and the proven statement of where the geometry lives

### 5.1 Attempts (all negative)

| Source | Entries checked | Hits |
|---|---|---|
| caw2k26-parts.ts f13 hashes | 14,404 | 0 |
| BODY_TYPE + HEAD_TYPE f13 hashes | 165 | 0 |
| bf01 catalog (full) | 41,298 | 0 |
| bf02 catalog | 197 | 0 |
| bf03 catalog (full 7,800 — all entries, not just extracted 45%) | 7,800 | 0 |
| bf50 catalog | 89 | 0 |
| bf52 catalog | 2,515 | 0 |
| Alternate name forms (leaf / no-ext / backslash × 51,810 names) | 259,050 hashes | 0 |
| Brute-force candidate names/paths (57,788 strings) | 57,788 | 0 |
| CASFacialParts f2 u64s (112) | 112 | 0 |

Both byte orientations were checked for the direct catalog/f13 matches.

### 5.2 The proven statement

**The per-region morph geometry is in none of bakedfile01, bakedfile02,
bakedfile03, bakedfile50, or bakedfile52, and it is not any catalogued jtable
part.**

Evidence:
- bf01's catalog lists all 41,298 entries; the ONLY morph-named entries are the
  25 Body_Morph pointer files themselves. bf01 holds 1,237 `.mcd` files (Props
  782, Belts 288, Characters 109, Arena 36, Audience 22) and **0 CAS `.mcd`s**.
- bf03's catalog lists all 7,800 entries (extraction status is irrelevant to
  the match — the catalog covers the whole CAK) and contains **zero
  morph-named entries** and zero hash hits.
- The hashes are not f13 part hashes and not any tested name/path form.

**Therefore the geometry must live in one of:**
1. **A CAK with no local catalog** — bf100, fg-02, or another bakedfile
   (bf04–bf99 except 50/52). This is the primary hypothesis: the full-pull
   program produces those catalogs, and §4's FNV-1a rule makes the match a
   direct lookup when they land. **This is the handoff: `HANDOFF-HASHES.md`
   (144 hashes + procedure) + `hash_list.json`.**
2. **Behind a non-path hash** — e.g. a content hash of the target file, or an
   internal asset id not derived from the path. In that case catalog matching
   cannot resolve them and the targets must be found by content inspection of
   newly extracted morph-geometry files (whatever CAK they land in).
3. **Inside another file's payload** (not a standalone catalogued file) — e.g.
   trailing data in a `.mcd` (the M_Head trailing-data pattern). Note the body
   `.mcd` carries only a 28-byte footer, so body-morph geometry is NOT in the
   body meshes themselves; a dedicated morph payload would have to live in some
   other file's trailing data.

**Per-region morph geometry / delta tables for PS-4: NOT EMITTED** — there is
no geometry in hand to emit, and inventing it would violate the standing rules.
What PS-4 gets instead: the complete CBA weight matrix
(`casbodyadjustments_groups.json`, 885 groups × 10 channels), the region-hash
inventory (`region_hashes.json`), and the resolution handoff above. PS-4 flips
regions live as their hashes resolve against future catalogs.

### 5.3 Handoffs (named, per the brief)

- **(k2) bf03 lane:** NOTHING to resolve here — bf03's full catalog is already
  checked (0 hits, 0 morph-named entries). No bf03 extraction will change that.
  The k2 lane is released from this hash list; its value to the morph program
  is the 10 missing jtables (§8), not morph geometry.
- **Full-pull bf100 / fg-02 work:** owns resolution. When a bf100 or fg-02
  catalog lands, match its entries against `HANDOFF-HASHES.md` / `hash_list.json`
  (exact string match on the catalog `hash` field, or FNV-1a-64 of the lowercase
  native path if the catalog lacks hashes). On a hit, extract and hand to PS-4
  with the region + channel from the handoff table.
- **Any future bakedfile catalog (bf04–bf99):** same procedure, same list.

---

## 6. Correlation pass 1 — CASPartTags ↔ jtable f13: NO MATCH (but the tags table is decoded)

**Result: no CASPartTags hash matches any jtable f13 hash** in any tested form:
all 6 orderings of 64-bit composites from (f2, f3, f9), raw-byte composites,
byte-reversed composites, and 32-bit halves (0/130 f2, 0/130 f3, 0/124 f9).
Also no match against CAK catalog hashes (composites or halves), and no
FNV-1a-32/CRC32-of-category-name hits.

The tags table itself is now substantially decoded (raw fields — the survey's
"hash" readings were bleed artifacts; f0/f1 are u8s, f2/f3/f9 are u32s):

| Field | Type | Meaning (evidence) |
|---|---|---|
| f0 | u8 (122 recs) | **Category index** (CASPartCategories position). FULLBODY_BLEND ×17, BODY_MORPH ×9 dominate |
| f1 | u8 (32 recs) | **Paired-record index** — 16 mutual pairs (rec A's f1 = B, rec B's f1 = A); every pair shares f0 |
| f2, f3 | u32 (130 each) | Unresolved 32-bit hashes (not f13, not catalog) |
| f4 | u32 (119) | **Per-category cap**: 1 default (108×); 60 on body-paint ×6 + PIERCE; 3 on MUSTACHE/GOATEE/SIDEBURNS; 10 on HEAD_BLEMISHES |
| f5 | u32 (44) | **Side**: 1/2 in the 16 L/R pairs; values 3–12 once each elsewhere |
| f6/f7/f8 | u8 = 1 | Flags (8/7/15 records) |
| f9 | u32 (124) | **Region-tag hash**: 31 distinct; biggest group (0x938df18b, 38 recs, 23 cats) is head/face categories; two ARM groups with identical category sets (probable L/R); LEG, FRONT, lower-body, eye groups visible |
| f10 | vec_table (all 132) | Sub-tag list, 0–7 inner tables; inner = (u8 slot 1–6, u32 hash, u32 = 4 always). Slots 1/2/6 have FIXED hashes (0x68032b17 ×61, 0x40be7b2f ×40, 0xc2e21ecb ×1); slots 3/4/5 vary (24/25/12 distinct) |

---

## 7. Correlation pass 2 — CASPartCategories "packed ints" ↔ jtable counts: PREMISE DISSOLVED

**The packed ints do not exist.** f2/f3/f4 in CASPartCategories are single u8
bytes; 5121/6145/7169/8193 were the classifier's 8-byte window bleeding into
the NEXT record's f0 uoffset (e.g. record 0's f3 u8 = 1 followed by bytes
`14 00 00…` = the next record's string offset 0x14, read as u16 0x1401).
There is nothing to correlate with jtable record counts, and the counts
(3–1,713 per category) vary independently of the flag values.

What the u8 fields actually say:

- **f3 = 1 on exactly the 10 L/R-paired categories** — ARM_ACCESSORY,
  BODY_HAIR_ARM, BODY_HAIR_LEG, BODY_PAINT_ARM, BODY_PAINT_LEG, ELBOW_PAD, EYE,
  KNEE_PAD, SCAR, WRIST — with the center counterparts (BODY_HAIR_BACK/FRONT,
  BODY_PAINT_BACK/FRONT) lacking f3. 10/10 fit + 4/4 negative control: f3 = 1
  most plausibly means "left/right paired category". f3 ∈ {2..8} are singletons:
  2 FULLBODY_BLEND, 3 BODY_VEIN, 4 HEADWRINKLE, 5 TEETH, 6 TOPS, 7
  DEFAULT_SUPERSTAR ×4, 8 BODY_MORPH — an unresolved small enum.
- **f2 = 1** on the 9 hair-ish categories (HAIR, GOATEE, MUSTACHE, SIDEBURNS,
  BODY_HAIR ×5) + COMBINATION. **f4 = 1** on the same 9 minus HAIR, plus
  UNDERWEAR_DESIGN; **f4 = 2** on BRASSIERE. Meanings unresolved (possibly
  color/design-variant flags).
- Record 98 (the 99th) is a terminator with no name strings (f0/f1 uoffsets
  point at non-string data).

Supporting results (same pass):
- Per-category jtable record counts decoded for all 54 (`jtable_counts.json`);
  total 14,440 verified against the catalog.
- **CORRECTION:** GOATEE (53) + MUSTACHE (43) + SIDEBURNS (26) = **122
  facial-hair parts exist in the catalog** (verified by grep on
  `caw2k26-parts.ts`). The part-swap REPORT's "0 facial-hair CAS parts" is
  wrong as stated. Caveat: these may be texture/decal parts rather than meshes
  — that distinction needs a part-record look and is flagged for PS-7 (the
  beard path), not decided here.
- **Category index is the join key everywhere:** jtable root f0 (u8) ==
  CASPartCategories position on all 52 jtables that carry it (verified
  programmatically; CASTextures/SkinColors have no cat byte — different file
  ids `Bake`/`Skin`).
- **_MasterLookupList decoded** (`masterlookup_names.json`): 74 jtable
  filenames (a vector of strings, not tables — the survey misparsed it).
  Entries 0–48 = categories 0–48 (file spellings: CAP_HATS, ELBOW_PADS,
  EYEBROW, EYELASHE, JACKETS, KICKPADS, KNEE_PADS, MARKS_SCARS, OUTFITS,
  SCARS); 49–58 empty (pattern/letter/save/paint/default-superstar have no
  jtable); 59–72 = categories 60–73 (the list SKIPS category 59,
  DEFAULT_SUPERSTAR_TRANS_SYS — hence the −1 shift); 73 empty =
  **BODY_MORPH has no jtable** (its data is CASBodyAdjustments + Body_Morph
  files, not a jtable). 10 master-list jtables have no local `.jsfb`:
  BODY, BODY_HAIR, HEAD, CHECK_HEAD_HAIR, FACE_PHOTO_MASK, BODY_DEFORMITY_MASK,
  MANNEQUIN, HEADTEXTURE, FULLBODY_BLEND, STITCH (plus SKIN_COLOR, present as
  SkinColors.jsfb under a different name). These are bf03/other-CAK residents —
  a handoff note for the (k2) lane, not a PS-1 blocker.

---

## 8. Correlation pass 3 — CASFacialParts (112) ↔ axel_hatchett morph names (112): COINCIDENTAL COUNT

**The 112 = 112 match is a coincidence of arithmetic, not a mapping.**

- CASFacialParts is a **7 × 16 matrix**: 7 f1-groups (u32 hashes, 16 records
  each, contiguous runs) × 16 head-type variants. Within every group, f0 cycles
  identically: [None, 1, 2, 3, 4, 5, 6, 7, 10000, 10001, 10002, 10003, 10004,
  10005, 10006, 10007] — i.e. default + 7 male + 8 female **HEAD_TYPE part ids**
  (HEAD_TYPE has ids 1–19 / 10000–10019; only 1–7 / 10000–10007 appear here).
- The GLB's 112 targets are 100 FACS names + 12 `- empty -` slots, grouped
  Brow 12 / Cheek 8 / Eye 22 / Jaw 7 / Lip 24 / Mouth 4 / Neck 2 / Nose 4 /
  Squint 4 / cLip 12 / fix 1 / empty 12 — group sizes that do not match 7 × 16
  in any alignment, and the name-group runs do not align with the f1 runs.
- FNV-1a-64 of all 100 morph names (as-is/lower/upper) vs CASFacialParts f2
  (unique u64 per record): **0 hits**. FNV-1a-32 of 30+ region-name forms vs
  the 7 f1 values: **0 hits**. f2 u64s vs morph-hash targets / catalog f13 /
  BODY/HEAD f13: **0 overlaps**. f1 u32s vs CASPartTags hashes: **0 overlaps**.
- f3 inner tables (1,116 total): (u8 id — 72 distinct: 60 appear 16× each,
  i.e. once per head-type variant, 6 appear 14×, 6 appear 12×; u32 ∈
  {20,24,28,32,36,40}; u32 ∈ {12,16,20,24,28,32}; u32 = 4 in 1,114 tables,
  with 2 exceptions: 12 and 16). The (count, size)-looking u32 pairs
  are unresolved without head geometry — plausibly per-(part, head-type)
  vertex-range entries. The face-morph decode stays gated on G4 (M_Head
  trailing data / head `.mcd` sources), as the PLAN already records.

**Reading:** CASFacialParts is face-deformation data per (facial-part-group,
head-type) — 7 groups × 16 head types — not a morph-target list. The 2K19
GLB's 112 FACS targets are a different system's count.

---

## 9. What PS-4 gets (and what it must not assume)

**Consumable now:**
- `casbodyadjustments_groups.json` — the full 885 × 10 weight matrix with
  (from-id, to-id, weights[10], f5 flags). This is the per-channel weight data
  PS-4 applies once a region's geometry resolves.
- `region_hashes.json` — the 120 region hashes by file + channel index.
- `HANDOFF-HASHES.md` + `hash_list.json` — the 144-hash resolution list.
- The positional rule: CBA channel j (f2 = j+2) ↔ hash index j in each region
  file. (Positional — the only order the files give.)

**Must not assume:**
- No channel→region-name mapping exists in the files (the 10-leaf-regions
  reading in §1.5 is a hypothesis).
- No per-region geometry exists in hand — PS-4 cannot flip any region live
  from PS-1 output alone. Regions flip as their hashes resolve (§5.3).
- f5 is advisory, not a gate (§1.4).

---

## 10. Files in this workdir

| File | Contents |
|---|---|
| `REPORT.md` | This report |
| `LOG.md` | Lane checkpoint log |
| `HANDOFF-HASHES.md` | 144 hashes + match procedure for k2 / bf100 / fg-02 |
| `hash_list.json` | The 144 hashes, flat list (machine-readable) |
| `hash_targets.json` | The 144 hashes with sources |
| `casbodyadjustments_groups.json` | 885 groups × 10 weights + f5 flags (PS-4 input) |
| `casbodyadjustments_records.json` | All 8,850 records, raw-decoded |
| `region_hashes.json` | 120 region hashes by file |
| `bodymorphtypes.json` | BodyMorphTypes 13 records (raw) |
| `bodytypematrix.json` | BodyTypeMatrixData 39×39 (raw) |
| `body_head_type.json` | BODY_TYPE (125) + HEAD_TYPE (40) jtable records |
| `jtable_counts.json` | Per-category record counts, all 54 jtables |
| `caspartcategories_raw.json` | CASPartCategories 99 records (raw) |
| `casparttags_raw.json` + `casparttags_f10.json` | CASPartTags 132 records + f10 inner tables |
| `casfacialparts_raw.json` | CASFacialParts 112 records (raw) |
| `masterlookup_names.json` | _MasterLookupList 74 jtable filenames |
| `axel_morph_names.json` | The 112 GLB morph target names |
| `hash_resolution_catalog.json` | Catalog-match results (empty — 0 hits) |
| `survey-bf02-jtables.json` | Stock-decoder survey output (all 50 error — see §7) |
| `deep_decode.py` | Raw vtable-level field extractor (the lane's core tool) |
| `analyze_cba.py`, `analyze_cba_matrix.py` | CBA record/group analysis |
| `analyze_matrix.py`, `decode_bodytype.py`, `jtable_counts.py` | Matrix + jtable decoders |
| `extract_region_hashes.py`, `identify_hashfn.py` | Hash extraction + FNV-1a proof |
| `resolve_hashes_1.py`, `resolve_hashes_2.py`, `brute_morph_names.py` | Resolution attempts |
| `dump_cat_tag_face.py`, `corr_pass1.py`, `corr_pass3.py`, `inspect_root.py` | Correlation passes |
| `write_handoff.py` | Handoff-table generator |

Total workdir: ~800 KB logical. No big downloads; no VM SSH used.

---

## 11. Corrections to prior work (for the record)

1. **CASBodyAdjustments f4** is not 1.0 in all records (survey sampling
   artifact): 1,233/8,850 records are damped, range [0.21, 1.0].
2. **Body_Morph files** hold 10 u64 hashes each, not one 16-byte hash.
3. **CASPartCategories "packed ints"** (5121/6145/7169/8193) do not exist —
   f2/f3/f4 are u8 bytes; the ints were 8-byte-window bleed.
4. **CASPartTags "hashes"** in the survey were bleed artifacts — f0/f1 are u8s;
   the real 32-bit hash fields are f2/f3/f9.
5. **Facial-hair CAS parts exist:** GOATEE 53 + MUSTACHE 43 + SIDEBURNS 26 =
   122 catalog entries (REPORT §4/§5 claim of "0 facial-hair parts" is wrong
   as stated; mesh-vs-texture nature still open — PS-7).
6. **The stock `decode_jtables.py` survey fails on all 54 jtables** (root f0 is
   a u8 category byte, not the record vector) — the 14,440-part catalog must
   have been built with a different code path. Any lane re-running the survey
   needs the root parser from `jtable_counts.py`, not the stock `root_vector`.
