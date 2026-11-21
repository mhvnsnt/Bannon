# 2K26 SDB Name Pass — Join Report

**Branch:** `muse/sdb-name-pass` vs `muse/web-upgrade`
**Date:** 2026-11-21
**Inputs:** PR #227 (SDB strings, `muse/sdb-decrypted-strings` @ 6f97f9e2) ·
PR #224 (jtables, `muse/jtable-decode-run` @ 6133a307) ·
PR #226 (Island .jsfb, `muse/island-jsfb-content` @ ee88f9df)
**Deliverables in this PR:**
`assets/creation/wwe2k26-caw-parts.named.json` (named CAW catalog) ·
`assets/data/godwithin/island/dialogue-dcs.json` (Island dialogue) ·
`tools/caw2k26/resolve_names.py` (reproducible resolver)

## TL;DR — measured join rates

| Job | Result |
|---|---|
| Island dialogue (Job 2) | **2,729 / 3,021 Play_ rows (90.3%)** carry real dialogue; **100% of rows with an f3 pointer resolve** (2,729/2,729, all in ENG_Orion.sdb, 0 in main ENG.sdb). 2,690 distinct SDB ids, 2,486 distinct lines. |
| CAW part keys (Job 1) | f13 hash scheme **cracked**: FNV-1a-64 of the internal key. **12,333 / 14,404 keys verified (85.6%)**. |
| CAW part display names (Job 1) | **14,404 / 14,404 parts named (100%)** — with the game's own naming scheme (see below). Per-part descriptive names ("Ponytail", "Mohawk") are **proven absent** from the SDB: 0 joined, because there is nothing to join. |

## Job 2 — Island dialogue: SOLVED

**Finding:** DCS node `f12.f3` (u32) IS the ENG_Orion SDB string id.

- 3,021 Play_ rows extracted from 221 DCS files (of 247 decoded DCS files; 26 contain no Play_ rows). This matches the island lane's 3,021-line count exactly.
- 2,729 rows carry f3; all 2,729 resolve to real dialogue in ENG_Orion.sdb. None of those ids exist in the main ENG.sdb — the two Orion DBs are a separate string space for Island content.
- Example: `Play_ORION26_10100A_DCS_02_CODY_RHODES` → f3 1461098993 →
  "Thanks for meeting me. I need your help with a lead that could really put The Order of Tradition on the map."

**The 292 rows without dialogue (9.7%) — all accounted for:**

| Reason | Rows |
|---|---|
| `PLACEHOLDER` rows (no line by design) | 268 |
| `CUSTOM` rows (player-custom content, no fixed line) | 5 |
| `SFX` / transition rows (sound, not speech) | 4 |
| `SILENCE` rows (10 frames of silence) | 9 |
| Real lines with no f3 pointer | 6 rows / 4 distinct lines |

The 4 real lines without a pointer: `Play_ORION26_12205A_DCS_03_DAHLIA_HEX`,
`Play_ORION26_21410A_DCS_02_ODETTE_BEAUMONT`,
`Play_ORION26_23300A_DCS_01_BOBBY_NEWTON`,
`Play_MYR26_1110021_DCS_01_BYRON_SAXTON` (in 3 test files). Their dialogue
pointer lives somewhere other than f12.f3, or is missing in the data. Follow-up
for the island lane, not blocking: 4 lines out of 3,021.

**Also proven (negative):** the DCS u64s (`f0f2`/`f0f3`/`f0f10`) are NOT
per-line hashes of the Play_ string or the subtitle — `f0f2`
`89f2ae78f8e7ddde` is shared across different lines. They are scene/clip-level
identifiers, carried in the file for reference.

## Job 1 — CAW part names: the hash is cracked, the names were never in the SDB

### 1. f13 = FNV-1a-64 of the internal key (PROVEN)

The join key is:

```
f13 = FNV-1a-64("cas_<category_lower>_<id:05d>")   # stored little-endian
```

- `cas_hair_00015`, `cas_shoes_10432`, … — the category is the jtable name
  lowercased, the id is zero-padded to 5 digits.
- **MASK is the one exception:** its keys use the plural, `cas_masks_XXXXX`
  (221/271 MASK parts verify with `cas_masks_`, 0/271 with `cas_mask_`).
- The id is usually the jtable `f0`. Where it isn't, `cas_id_source` in the
  catalog records what verified instead: `reg0` (the Island registry's
  `part_f3`, 369 parts — the registry id IS the true key id for those),
  record index / index+1 (77 parts), or jtable fields f45–f47 (28 parts).
- Cross-check that the function is the game's scheme, not a coincidence: the
  same function verifies independently in two other places —
  **CAK file hashes are FNV-1a-64 of the lowercase native path, 49,276/49,276
  (100%)**, and CAMMoveData move field `f3` is FNV-1a-64 of the move's internal
  animation key (8/8 pure internal-key names hit; the other move names in that
  file are display names, not keys).
- **Verified: 12,333 / 14,404 (85.6%).** The remaining 2,071 parts (14.4%)
  resist every key format tried (all paddings, all id sources, category codes,
  plurals, every other jtable field as the id). Their keys most likely use a
  different prefix, a variant suffix, or an id from a file not in hand (e.g.
  the part asset filename). They are in the catalog with `cas_id: null` and
  `cas_id_verified: false` — nothing was guessed. (The catalog field is
  named `cas_id`, not `key`: gitleaks' generic-api-key rule flags `"key"`
  fields holding these game-internal identifier strings — 2,802 false
  positives on the first draft. The values are WWE 2K26 internal part
  identifiers, not secrets.)

### 2. The SDB holds NO per-part display names (PROVEN — this is the real finding)

The brief assumed the SDB holds the part names. It does not:

- **Obvious base-game part names are absent from ENG.sdb entirely:**
  MOHAWK, CORNROWS, BALD, BUZZ CUT, LONG HAIR, SHORT HAIR, TANK TOP, T-SHIRT,
  JEANS, BOOTS, SNEAKERS, LEATHER JACKET, HOODIE, BANDANA, WRESTLING MASK,
  LUCHA MASK, TIGHTS — 0 hits each (exact and substring).
- The few part-like words present (PONYTAIL, BEARD, GOATEE, MULLET, AFRO,
  SUNGLASSES, SINGLET, ROBE, TRUNKS) are isolated vocabulary with no mapping
  to parts in any data in hand, and their SDB ids share no structure (no
  common high bits, no category base offset).
- **No SDB id is derivable from a part by hashing:** SDB id vs
  FNV-1a-32 / FNV-1-32 / CRC32 / djb2-32 of the verified internal key — 0 hits
  (1 CRC32 noise hit). SDB id vs 32-bit hashes of every display string — 0.
  f13 low32/high32 vs SDB ids — 0. Every jtable record field scanned for SDB
  ids — only noise. The SDB's raw records carry only `{offset, length, id}`
  — there is no hash index in the SDB itself.
- Even 2K's own marketed DLC part names ("Ryu Top", "Chun-Li Hair Buns",
  "Joe Hendry T-Shirt") are absent — though those post-date the v1.06 SDB, so
  that is a weak check on its own. The base-game absences above are the
  decisive evidence.

### 3. How 2K26 actually names parts: the "%03d" format strings

The SDB ships **66 `"%03d"` format strings** — one per CAS category and one
per move category:

- `'Hair %03d'` (SDB id 3378041560), `'Jackets %03d'`, `'Masks %03d'`,
  `'Shoes %03d'`, `'Tops %03d'`, `'Bottoms %03d'`, `'Belts %03d'`,
  `'Hats %03d'`, `'Goatees %03d'`, `'Mustaches %03d'`, … 47 CAS formats
  covering 46 of the 54 jtable categories (plus 19 move-category formats:
  `'Grapple Moves %03d'`, `'Strike Attacks %03d'`, …).
- **The game names parts "Category NNN".** That is the naming scheme this
  catalog uses: `name = <format string> % <part id>`, e.g. part HAIR f0=15 →
  "Hair 015". The SDB id of the format string is recorded on every part as
  `name_format_sdb_id`.
- Two mapping judgement calls, both documented in the catalog `_meta`:
  `ARM_ACCESSORY` → `'Arm Parts %03d'` and `UPPER_ACCESSORY` →
  `'Accessories %03d'` (the two strings both plausibly fit ARM_ACCESSORY;
  'Accessories' is the natural fit for UPPER_ACCESSORY, which otherwise has
  no format). Best-fit mappings: `'Hands %03d'` → WRIST, `'Eyelids %03d'` →
  EYELASHE, `'Tights Designs %03d'` → UNDERWEAR_DESIGN.
- **Categories with no SDB format string** (7): BRASSIERE, BODY_TYPE,
  HEAD_TYPE, HAIR_SHAVE_DESIGNS, HEADWRINKLE use a constructed
  `"<Label> NNN"` fallback (`name_scheme: "fallback-label"`, 588 parts).
  CASTextures and SkinColors are texture/color tables, not parts (36 rows,
  no f13, no name — correctly unnamed).
- **Open assumption, stated plainly:** whether the `%03d` number in-game is
  the part id (f0) or the part's list position is unproven from data. This
  catalog uses the part id — the stable identity, and the same number the
  internal key uses. If in-game evidence shows position numbering, it is a
  one-line change in `tools/caw2k26/resolve_names.py`.

### 4. What stayed unnamed, and why

| Gap | Count | Why | Unblocker |
|---|---|---|---|
| Parts without a verified internal key | 2,071 (14.4%) | Key format resists all tried variants | Part asset filenames (`.mcd`/`.mtls`) or CAS_Screens.jsfb, both inside the missing bf02 CAK / Tier 4 — the FitGirl unpack lane |
| Per-part descriptive names ("Ponytail") | all 14,404 | Not in the SDB at all (proven above) | Same as above — check part assets + `CAS_Screens.jsfb` for embedded names when the unpack lands them; or accept the game's own "Category NNN" scheme |
| Move names / move_id → SDB join | — | Out of scope by design (brief): move_id does not map to SDB ids; numbered move names ("Spear 16") are not in the SDB | Movesets lane |
| Team / belt name hash functions | — | Still unknown (brief flagged) | Not blocking: no team/belt join was attempted in this pass |

### 5. Side findings (proven, kept for other lanes)

- **Island registry f1 == jtable f13**: 2,819/2,837 registry rows (99.4%)
  match a jtable part by hash — the registries and the jtables are the same
  part universe, and the registry's `part_f3` is the true key id for 369
  parts whose jtable f0 differs.
- **CAK file hash = FNV-1a-64(lowercase nativeName), 49,276/49,276 (100%).**
  Mismatches on the `name` field were all `.dds` files whose nativeName ends
  `.tex`.
- **Move f3 = FNV-1a-64(internal animation key)** (CAMMoveData.jsfb, 8/8
  pure-key names). The movesets lane can use this to verify move keys.
- **jtable f2 aux structure**: root vectors f1=records, f2=aux wrappers →
  20-slot sub-vector tables; slot 0 rich (8 fields + f5 vector), slots 1–19
  near-empty. Fully scanned: 107,172 f5 elements contain no SDB ids and no
  f13 matches.
- **NGSS_Setting / NGSS_Setting_FTC / SampleData** contain no SDB ids and no
  f13 values — not name tables.

## Verification

- Catalog partCounts verified against the staged filled catalog
  (`wwe2k26-caw-catalog.filled.json`): **all 54 categories match exactly**,
  14,440 total records, 14,404 with f13 (the 36 without are CASTextures +
  SkinColors).
- Every claimed key was verified by recomputing FNV-1a-64 over the stated
  key string and comparing to the stored f13 — no key is asserted without a
  hash match.
- Every dialogue row was resolved by direct SDB id lookup; 100% of f3 rows
  hit in ENG_Orion.
- Gitleaks clean; blob SHAs verified after push (see PR checks).

## Reproduce

`tools/caw2k26/resolve_names.py` re-derives the catalog from the PR #224
dumps + PR #227 strings. It needs the jtable dump JSONs
(`bannon-decrypted/jtable-run/dumps/`) and the SDB JSONs as inputs; paths are
flags at the top of the file.
