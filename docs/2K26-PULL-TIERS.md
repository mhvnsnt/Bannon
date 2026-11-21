# 2K26 Pull Tiers — Decode Report

**Lane:** bannon-2k26-boltin/pull-tiers · **Date:** 2026-11-20 · **Source game:** WWE 2K26 v1.06 (FitGirl)
**Branch:** `muse/2k26-boltin-tier0` vs `muse/web-upgrade` · **PR:** (this PR)

Pull + decode + wire of the remaining tiers defined by PR #174's sweep. Tier 0 first
(cheap win, already extracted), then Tier 1 (Sdb — BLOCKED), Tiers 2–3 (whatever was
already extracted), Tier 4 (plan only — see `docs/2K26-TIER4-PLAN.md`).

## What landed

| Tier | What | Where |
|---|---|---|
| 0 | Entrance assignments (631 sets + 606 victory + 2,080 hash registry + 304 motion-table rows + 302 trons) | `assets/creation/wwe2k26-tier0-entrance-assignments.json` |
| 0 | Tag teams (40) | `assets/creation/wwe2k26-tier0-teams.json` |
| 0 | Match creator tables (156 configs + definitions) | `assets/matchtypes/wwe2k26-match-creator-tables.json` |
| 0 | Universe data (36 sections, 29 named shows) | `assets/modes/wwe2k26-universe-data.json` |
| 0 | MyGM stars (479, all named) + star phrases (63) | `assets/modes/wwe2k26-mygm-stars.json` |
| 2–3 | Tag finishers (31), referees (61), weight classes (4+4), locations (800), string DBs (6), GameplayGroup + MotionParameterGroup structural summaries | `assets/data/wwe2k26-tier23-tables.json` |
| 0/2–3 | Runtime brick: `window.BANNON_2K26_TIER0` (lookups + menu-only panel) | `tools/bricks-2k26/BANNON_2K26_TIER0.html` |
| — | Decoder tooling (walker, analyzer, registry + brick builders) | `tools/2k26-pull-tiers/` |
| 4 | Extraction plan (no extraction done) | `docs/2K26-TIER4-PLAN.md` |
| — | Community sources + hand-decoded list | `docs/2K26-PULL-TIERS-COMMUNITY-SOURCES.md` |

**Counts verified in a Node harness** (brick loads, all lookups return expected values):
479 stars, 171 charId trons (+131 team/creation trons), 40 teams, 631 entrance rows,
606 victory rows, 156 match configs, 29 universe shows, 391 universe pairs,
358 universe stat rows, 31 tag finishers, 63 star phrases.

**Not re-decoded:** `CharProfileTable.jsfb` + `CharMoveSetDataTable.jsfb` — hashes match
the movesets lane's copies exactly (sha256 `f7e9dcd7…` / `05e1bb17…`); their outputs
(14,999 records, 8,167 IDs, 673 wrestlers × 358 slots) live in
`~/workspace/bannon-2k26-movesets/out/`. This lane references them for joins.

## Method

All source files were pulled read-only from the Oracle VM (bf02 fully extracted there;
bf01/bf03 subsets). Decoding used the generic FlatBuffers walker
(`tools/2k26-pull-tiers/jsfb-walk.js`), built on AuroraForge's `jsfb-append-lib`
(see community-sources doc). The walker is semantics-free: it returns raw field
indices (`f0`, `f1`, …). **Every semantic label below was earned by a cross-file
join or a value-distribution check, with the hit rate stated. Where no join exists,
the field stays a raw index with no invented meaning.**

Reference sets for joins: profile charIds (922, range 100–65535, from the movesets
lane); the sweep's 80 CaeAdvanced motion IDs (6,185–9,700) and 286 non-move motion
IDs (1–2,019); the sweep's 225 titantron slugs.

FlatBuffers note: fields equal to their default (0) are **omitted** from the buffer,
so a missing field reads as `null` and usually means 0 — e.g. the first team's
`f0` is null because its id is 0. Registries preserve `null` as "not present".

## Tier 0 — decoded files

### Entrances/EntranceListData.jsfb (375,016 B, `Entr`, 9 sections)

- **f8 — 631 entrance sets** (the main table). Row key `f0` (1–13,103) is a **row
  key, NOT a charId** (profile charIds start at 100; keys 1/2/3 exist). `f4`/`f5`
  (101–1,881) and `f8` (17–2,535) are charId-range values but only ~40%/41%/20% are
  in the profile set — **not plain charIds**; left raw. `f6` (701–1,203, 19 distinct),
  `f7` (26,000–26,019, 21 distinct), `f9` (0–30,006) raw. `f11` = 4 phase tables ×
  6 slot tables each: slot is absent / empty / `[f0..f5]` u8 byte params
  (5,637/15,144 non-empty); optional 5th element = `f4` code (9,000–9,010).
- **f1/f2/f3 — 2,080-row hash registries.** The three sections are near-identical
  parallel tables (only 22/12/12 rows differ, all by `f0` present-vs-absent for the
  same `f2` hash). `f2` (u32 hash) is the stable key; `f3`=1, `f4`/`f5`=65,535.
  Registry rows: `[f2hash, f0_in_f1, f0_in_f2, f0_in_f3, …]`.
- **f7 — 304 motion-table rows.** `f0` 2,100–16,180, `f1` always 24, `f4` always 8.
  `f0` is **not** a motion ID (0/293 in the 80 motions or the 286 non-move motions).
- **f4 — 76 rows** (`f0` 102–809; 28/72 in profile set), **f5 — 9 rows**,
  **f6 — 88 rows** (`f0` 1–223; 25/85 in profile set) — raw, landed field-indexed.

### Entrances/VictoryListData.jsfb (30,736 B, `Vict`, 606 records)

Same row-key space as Entrance f8: **598/606 keys overlap**. Verified join:
**Victory.f9 == Entrance-f8.f8 for 522/598 shared keys** — the two tables are
different views of the same entrance/victory assignments.
`f6`/`f7`/`f8` (6,780–9,630) are motion IDs in the CaeAdvanced range
(364/558, 320/569, 281/487 in the 80 decoded motions); `f4`/`f5` (6,100–8,019)
are motion-ID-range values mostly **outside** the decoded 80 — they belong to
motions the clip-link lane has not decoded yet (more `.adefs` exist in bf01/bf03).

### Entrances/SuperStarTronSetup.jsfb (19,092 B, `Supe`, 302 records)

- `f1` = **charId — VERIFIED**: all 171 present values are profile charIds.
- `f5` = tron movie string: `ent_<charId>_0_0` for 170/171 (exceptions: `tag_<teamId>_0_0`
  team trons, `cre_*` creation trons, `ent_019202_0_0`).
- `f6`–`f12` = per-phase numeric IDs, usually `charId×100` (156/171 for `f6`).
- `f0` is **not** the charId (only 71/164 equal `f1`); `f4` = `f1×100000`.

### Stable/TeamsTable.jsfb (14,608 B, `Team`, 40 teams)

- Members **are charIds — VERIFIED**: all 112 member ids in the profile set, and
  spot-checked (332/333 = Jimmy/Jey Uso; 420/176 = Xavier Woods/Kofi Kingston;
  621/754 = Asuka/Kairi Sane).
- Record `f0` is **not reliably the team id**: `tableA.f1 == 10000+f0` for only
  31/39 non-null rows (8 mismatches, e.g. `f0`=88 but tableA says 107). Both ids
  are preserved; teams are identified by member charIds.
- `tableA`/`tableB` carry tron/movie ids (10,000+x / 11,000+x) and rating-like
  numbers (60/52/44/36/28/20/12/4). Team **names** live in Sdb (blocked).

### MatchCreator/MatchCreatorTables.jsfb (73,280 B, `Matc`, 6 sections)

- **156 configs** × (15 win slots + 16 rule slots + 5 env slots). The encoding is
  **presence, not value**: a slot is either an empty table (disabled) or a table
  with `f0`/`f1` present and always **0** (enabled). All 156 configs share the same
  slot counts; they differ only in which slots are enabled. Landed as
  `[winMask15, ruleMask16, envMask5]` per config. Env slots 0–1 are never enabled.
- **Config index → match type mapping is NOT in this file** — it needs
  `GameTypeData.jsfb` (bf01, not extracted — see Tier 2–3 blocked list).
- `f4` = definitions: 15 win-condition defs + 16 rule defs + 5 env defs, each a
  u32 hash + either a vector of N entries (length is the only information: win
  4–8, rule 1–3) or scalar 4. **Hashes are not FNV-1a-32 of the known setting
  names (0/36 tested)** — names unresolved, Sdb-blocked. 17 further hash-keyed
  definition groups (`f4.f3`–`f4.f19`) landed raw. `f5` = 16 u64-ish hash records.

### Universe/DataTables/UniverseData.jsfb (238,456 B, `Data`, 36 sections)

- **f4 — 29 shows, ALL NAMED as real strings** ("Custom PLE", "NXT New Year's
  Evil", "SNME 38", "Royal Rumble", …).
- **f6 — 358 charId-keyed stat rows** (358/358 in profile set). `f1` is a nested
  vector of `[charId, count, value]` triples.
- **f5 — 391 charId↔charId pairs** (both sides 391/391 in profile set; `f2` =
  negative small ints — relationship values, unconfirmed).
- Other sections landed field-indexed: f0 (9), f3 (360), f8 (119), f9 (128),
  f10 (842), f11/f12 (50 each), f16 (8), f17 (3), f18 (23), f19 (5), f20 (20),
  f21 (26), f22 (41), f24 (8), f25 (12), f26 (25), f27 (701), f28 (8), f29 (15),
  f35 (44). Nested/scalar sections (f1, f2, f7 tuning incl. floats 0.1/0.5,
  f13–f15, f21, f23, f30–f34) under `nested`.

### GMMode/stars.jsfb (59,372 B, `StAl`, 479 records) — the naming source

- `f0` = **charId — VERIFIED** (479/479 in profile set).
- `f3` = **real name string for ALL 479** ("The Rock", "Steve", "Triple H") and
  **matches the sweep titantron slug for 194/201 comparable charIds**. This is the
  big naming source that does **not** need Sdb.
- `f2` = nickname string for 26 rows (else a number); `f5` = last-name string
  for 350 rows (else a number) — e.g. Stone Cold Steve Austin = f2 "Stone Cold",
  f3 "Steve", f5 "Austin".
- `f4`/`f9`/`f10`/`f20`/`f21`/`f22` are rating-like numbers (f4 60–68, f9 15/25,
  f10 65–70 in samples); exact meanings unassigned. `f11`/`f12` are u32 hashes.

### GMMode/DCGs/StarPhrases.jsfb (1,084 B, 63 records)

`[charId, f1, sdbHash]` — charIds 63/63 in profile set; `f2` is a u32 (Sdb string
id, unresolvable until Sdb decrypts).

## Tier 1 — Sdb strings: BLOCKED (exact blocker)

**All 12 2K26 `.sdb` files (all languages, bf01 + bf03 copies) are high-entropy
throughout with no readable `(version, count)` header — a whole-file outer
encryption layer.** The CAK catalog says `compressed: false, protected: false,
storedSize == expandedSize` (ENG.sdb 7,170,379 B), so the CAK stores them raw;
the encryption is at the game level.

Tested and failed: Aurora `sdb-2k26` offset-keyed transform (header + offset 0),
legacy rolling-XOR decode, CAK `decodePairs` with bf03 archive key `0xff049eb2`
(and the v99-derived key — verified to equal `0xff049eb2`), AuroraCakHelper
`RecoverPayload` (only touches the first 256 bytes anyway), 4-byte repeating-XOR
hypothesis, header scan of the first 4 KB (no plausible header). `strings -n 8`
yields only noise (1,714 fragments).

**Lead for a future lane:** ENG.sdb and GER.sdb share the identical ciphertext
fragment `J@_(ek8$C` — suggests a stream cipher with keystream reuse across
files. The tools that CAN read 2K26 .sdb (Tribute 26 v1.7.0, FTribTool.exe) are
closed/Patreon; FTribTool.exe is not in the foundry source package. SDBEditor
(PWMods, GitHub) and all Aurora Sdb tooling assume a raw header and cannot handle
this outer layer.

**Impact:** move names, belt names, team names, and all other Sdb-keyed strings
stay unresolved. The 479 MyGM star names + 29 Universe show names in this PR are
the Sdb-free naming haul. No Sdb strings are landed here — nothing was faked.

## Tiers 2–3 — what was available vs blocked

**Landed (already extracted):**

| File | Records | Notes |
|---|---|---|
| Roster/TagFinisherData.jsfb (bf02) | 31 | `[charIdA, charIdB, finisherId]` — both charIds 31/31 in profile set; finisherId 34xxx |
| Roster/RefereeSelect.jsfb (bf01) | 61 + 8 | Hash-keyed; names Sdb-blocked |
| Roster/WeightClassData.jsfb (bf01) | 4 + 4 | |
| Roster/LocationsData.jsfb (bf01) | 800 | Hash-keyed records |
| Sdb/StringDatabases.jsfb (bf02) | 6 | `[u64hash, vec2]` |
| Gameplay/GameplayGroup.jsfb (bf02) | 74 sections | Structural summary only (counts + scalar constants incl. floats); full 7.1 MB decoded JSON in lane workdir |
| Gameplay/MotionParameter/MotionParameterGroup.jsfb (bf02) | 11 sections | Structural summary only; full 32 MB decoded JSON in lane workdir |

**BLOCKED — files do not exist in any extracted subset (need CAK extraction):**
AttackData, GameTypeData, TagRuleData, GameplayData, MatchTableData,
BeltPlateModifyData, MusicList, AudioMoveData, CAM MoveData/PreviewData,
CAAParameters, all 4 Subtitles (Promo/Universe/Career/Showcase), PyroSFXData,
GhostWriter (no directory anywhere). These live in the unextracted CAKs and are
sequenced behind the raw push + disk recovery (see Tier 4 plan). Nothing was
forced.

## Tier 4 — plan only

`docs/2K26-TIER4-PLAN.md` — 7 unknown CAKs (51/56/57/60/61/80/100), 95.94 GB
stored, copies only inside the FitGirl bins; extraction order, per-CAK sizes,
disk needed (13–22 GB free per CAK, one at a time), and sequencing after the raw
push finishes. **No extraction was done by this lane.**

## Caveats

- Brick proof is harness-only (Node, fake DOM), NOT in-game. The sweep bricks it
  extends (`BANNON_2K26_ENTRANCE`, `BANNON_2K26_MATCHTYPES`, `BANNON_2K26_MODES`)
  live on PR #174's branch, not on `muse/web-upgrade` yet — the brick detects
  them at runtime and works standalone when they are absent.
- GameplayGroup / MotionParameterGroup are structural summaries, not full record
  dumps — per-section decodes are follow-up work.
- One walker false-positive string (`!"#$%&`) was found in RefereeSelect and is
  junk, not a real string; the walker flags strings by byte pattern, not by schema.
