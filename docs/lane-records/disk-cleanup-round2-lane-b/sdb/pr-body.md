# SDB name pass — CAW parts named + Island dialogue landed

Follow-up to the decrypted-first program (PRs #224, #226, #227). Joins real
names/dialogue onto the decoded data using PR #227's SDB strings.

## What landed

**1. Named CAW catalog** — `assets/creation/wwe2k26-caw-parts.named.json`
(14,440 parts, 3.3 MB)

- **f13 hash scheme CRACKED:** `f13 = FNV-1a-64("cas_<category_lower>_<id:05d>")`,
  stored little-endian. MASK uses `cas_masks_`. **12,333 / 14,404 keys verified
  (85.6%)** by recomputing the hash — no key asserted without a match.
  Cross-checked: the same function gives CAK file hashes (49,276/49,276, 100%)
  and CAMMoveData move keys (8/8).
- **Display names, 14,404 / 14,404 (100%)** — with the game's own scheme:
  the SDB ships per-category `"%03d"` format strings (`'Hair %03d'`,
  `'Jackets %03d'`, …), so parts are named "Hair 015", "Shoes 10432", with the
  format string's SDB id recorded on every part. 588 parts use a constructed
  `"<Label> NNN"` fallback (7 categories have no SDB format string).
- **The SDB holds NO per-part descriptive names — proven, not assumed.**
  MOHAWK, CORNROWS, BALD, BUZZ CUT, TANK TOP, JEANS, BOOTS, SNEAKERS, LEATHER
  JACKET, HOODIE, BANDANA, WRESTLING MASK, TIGHTS are all absent from
  ENG.sdb; no SDB id is derivable from any part by any hash tested. The
  "Category NNN" scheme IS how 2K26 names parts. Part counts verified against
  the staged filled catalog: all 54 categories match exactly.

**2. Island dialogue** — `assets/data/godwithin/island/dialogue-dcs.json`
(3,021 rows, 1.1 MB)

- **DCS node `f12.f3` IS the ENG_Orion SDB string id.** 2,729 / 3,021 Play_
  rows (90.3%) carry real dialogue; **100% of rows with f3 resolve**
  (2,729/2,729, all in ENG_Orion, 0 in main ENG). 2,690 distinct ids, 2,486
  distinct lines.
- The 292 rows without dialogue are fully accounted for: 268 PLACEHOLDER,
  5 CUSTOM, 4 SFX, 9 SILENCE, and 6 rows / 4 real lines whose pointer lives
  elsewhere (DAHLIA_HEX, ODETTE_BEAUMONT, BOBBY_NEWTON, BYRON_SAXTON).

**3. Report + reproducer** — `docs/2K26-SDB-NAME-PASS.md`,
`tools/caw2k26/resolve_names.py` (re-derives the catalog byte-identically
from the PR #224 dumps + PR #227 strings).

## What stayed unnamed, and why

- **2,071 parts (14.4%)** have no verified internal key — their key format
  resists every variant tried. Unblocker: part asset filenames or
  `CAS_Screens.jsfb`, both inside the missing bf02 CAK / Tier 4 (FitGirl
  unpack lane).
- **Per-part descriptive names** ("Ponytail", "Mohawk") — not in the SDB at
  all. Same unblocker as above, or accept the game's "Category NNN" scheme.
- **Move names / move_id → SDB join** — out of scope by design; belongs to
  the movesets lane. Team/belt name hash functions still unknown (not
  blocking).

## Verification

- Catalog partCounts: all 54 match the staged filled catalog exactly.
- Every key verified by hash recomputation; every dialogue row by direct
  SDB lookup.
- Gitleaks clean; blob SHAs verified after push.
