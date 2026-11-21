# God Within — Island Content (Decoded .jsfb)

**Lane:** Island .jsfb content, 2026-11-21 · **Branch:** `muse/island-jsfb-content`
**Base:** `muse/web-upgrade` @ `2bf2c80e` · **Parent work:** PR #196 (Island fold-in),
`assets/data/godwithin/island.json` → `pending_extraction`

This lane decoded the Island (Orion) `.jsfb` files that are actually in hand and
wired the real content into the Island data. Nothing here is invented: every
semantic label was earned by a cross-file join or a value-distribution check,
with the hit rate stated. Where no join exists, the field stays a raw index.

## What was decoded

| Source | Files | Tool |
|---|---|---|
| `bf02-full/Orion/` (local) | 12 `.jsfb` | `jsfb-walk.js` (PR #197, `tools/2k26-pull-tiers/`) |
| VM `2k26-subsets/bakedfile03/Features/Orion/` | 396 `.jsfb` (1.7 MB) | same walker |
| **Total** | **408 files, 34 MB walker output** (workdir only) | |

The full 34 MB walker output stays in the lane workdir
(`~/workspace/bannon-decrypted/island-jsfb/decoded/`). What lands in the repo
is compact extracted tables (637 KB total) under
`assets/data/godwithin/island/` + the updated `island.json`.

## Per-item status (pending_extraction order)

### 1. Subtitles/Subtitle_Orion.jsfb + Sdb/ENG_Orion.sdb — NO SOURCE + BLOCKED
- `Subtitle_Orion.jsfb`: **not found anywhere** — searched local `bf02-full`,
  `bf01-bf03`, and the whole VM `/data/2k/extracted/` tree. The catalog says it
  lives in bf01 + bf03, but no Subtitles directory exists in any extracted
  subset. It needs further CAK extraction.
- `ENG_Orion.sdb`: **exists on the VM**
  (`/data/2k/extracted/2k26-subsets/bakedfile03/Sdb/ENG_Orion.sdb`) but is
  **encrypted** (same whole-file outer layer as the 12 main `.sdb` files).
  Not cracked by this lane — a sibling lane hunts already-decrypted SDB
  content.
- Consequence: **no dialogue words anywhere.** The 251 DCS scene files carry
  structure + speakers + line IDs only (see item 10). Quest/talk TEXT still
  waits on item 1.

### 2. Orion/Quests/Story_*.jsfb (16) + QuestStoryLines.jsfb — NO SOURCE (partial via DCS)
- The `Orion/Quests/Story_*.jsfb` files are in **no** extracted subset.
  `QuestStoryLines.jsfb`, `QuestReleaseDates.jsfb`, `DCSQuestTest.jsfb`:
  same — no source.
- **Decoded instead:** `quests.jsfb` (24 rows) + `QuestMessages.jsfb`
  (34 rows) + all 251 Features/Orion DCS scene files.
  - `quests.jsfb` f0 = quest/story numeric id — **VERIFIED 16/16** against the
    Story_ ids (5, 101–103, 110–112, 120–122, 130–132, 400, 410, 420).
    Extras: 555 (unassigned) + test sentinels 8888889–8888894, 88888888.
  - `QuestMessages.jsfb` f1 = speaker charId — **VERIFIED 34/34** in the
    922-profile charId set. Speakers include CM Punk (312), Rhea Ripley
    (816), Cody Rhodes (1025), Liv Morgan (734).
  - DCS per-story speaker profiles **corrected the v1 faction assignment**
    (which was numeric order, a Bannon assignment): 101A is Tradition
    (Cody 87 lines + Odette 45), 102A is Shadows (Rhea 95 + Hex twins 56),
    110A/111A/112A are Tradition (Marshall + Odette), 130A/131A/132A are
    Anarchy (Bobby Newton). 103A (Anarchy) and 120A/121A/122A (Shadows)
    confirmed as assigned. 400B/410B/420B have no DCS evidence — unassigned.
- Quest NAMES come from the public guide (`island/public-guide.json`).
  The name→Story_-id mapping is **not** established by any decoded file.

### 3. Ranks / Prestige / XP tables — NO SOURCE (partial via public guide)
- `Orion/Ranks/*.jsfb`, `Orion/Prestige/*.jsfb`, `Orion/*XPDataTable.jsfb`:
  no source in any extracted subset.
- Public guide facts (2K Support, accessed 2026-11-21): prestige tiers are
  **Recruit → Disruptor → Blueprint → Legend**; Disruptor unlocks at OVR 85
  (trophy "Power Up"); Legend caps at 100 OVR. Rank names, thresholds, and
  XP curves still missing.

### 4. TowerMode — NO SOURCE (partial via public guide)
- `Orion/TowerMode/*.jsfb`: no source in any extracted subset.
- Public guide facts (Ringside Report): towers come in **small / medium /
  large**; size sets the run count; each run is randomly generated; each
  stage = matches, rewards, choices, boss fights; Mega-Challenge Tower
  Events run per season. Node counts per size are **not** published — the
  Bannon 5-node towers remain stand-ins.

### 5. Events — NO SOURCE
- `Orion/Events/*.jsfb`: no source in any extracted subset. The event list
  is still missing; the scheduler framework ships with zero events.

### 6. Registries — DONE (12/12 files)
- **Superstars:** Rewards registry = 5 charIds 1465–1469, **all named** via
  the Play_ speaker-slot method (see below): Bobby Newton (1465), Marshall
  Thompson (1466), Odette Beaumont (1467), Dahlia Hex (1468), Delilah Hex
  (1469). These are exactly the five Chapter 1 quest-reward unlocks in the
  public guide. Non-rewarded = 7 charIds: 444 (Stephanie McMahon variant),
  882, 1070, 1072 (unresolved), 1470 + 1471 (Dolores Hex), 1476 (Marshall
  Thompson variant). f2 = charId **VERIFIED 5/5 + 7/7**.
- **CAS parts:** Available 1,617 · Purchasable 1,096 · Rewards 122 · DLC 2.
  Full field-indexed rows in `island/registries.json`. No semantic labels
  earned for f2/f3/f4/f5 (no joins); f0 hashes do **not** join across
  registries (Purch∩Avail 17/1096). Part names are Sdb-blocked.
- **Weapon props:** 21 reward props, prop ids 4, 21, 102, 4001–4314 cluster,
  9149, 9150 (raw — no reference set). 17/21 hashes are referenced by
  OrionRewards type-11 rows.

### 7. Badges / Boosts / ModsAndStips — NO SOURCE
- `Orion/Badges/*.jsfb`, `Orion/Boosts/*.jsfb`, `Orion/ModsAndStips/*.jsfb`:
  no source in any extracted subset. Lists still missing.

### 8. Matches / Rewards / Championships — PARTIAL
- **OrionRewards.jsfb — DONE (861 rows).** Earned type labels:
  - type 8 = **CAS part reward**: 113/113 inner values join to RewardsCAS
    hashes.
  - type 11 = **weapon prop reward**: 17/17 join to WeaponProp hashes.
  - type 10 = **superstar reward (charId)**: 5/6 are charIds 1465–1469
    (510 unresolved).
  - Other types (1, 2, 3, 4, 6, 7, 9, 12, 13, 14, 15, 17, 18, 20, 21, 22)
    have no join: small amounts, small enums, sequential ids, or
    unresolvable hashes. 110/122 RewardsCAS hashes + 17/21 WeaponProp
    hashes are referenced by at least one reward row.
- **OrionMatches.jsfb — DONE (464 rows).** f0 = match id (442 present,
  1..88888894). f1 = arena hash (17 distinct; **3 join to
  OrionLocations.f2** = locations 30/31/32, covering 195/464 matches; the
  other 14 are unresolvable). f8: 11 distinct values, only 5/11 in the
  charId set — **not** charIds, raw. Participants (f5.inner.f0.u16) =
  charIds **VERIFIED 512/512**, extracted for 103/464 matches (361 rows
  have a scalar f5 the walker cannot resolve — participants unknown, not
  absent).
- `OrionMatchParts.jsfb`, `OrionRewardInfoTable.jsfb`,
  `RewardInfoTable.jsfb`, `ChampionshipDefinitionTable.jsfb`: NO SOURCE.

### 9. Locations — PARTIAL
- **OrionLocations.jsfb — DONE (26 records):** ids 0 + 5–32 (gaps at 20/21/
  23). f1 equals f0 in 22/26 rows — no distinct meaning earned. No location
  NAMES (Sdb-blocked).
- `QuestStepLocations.jsfb`: NO SOURCE.

### 10. Features/Orion/Data + GhostwriterMatches + 2xx/3xx folders — DONE
- All **396 Features/Orion `.jsfb` decoded**:
  - **251 DCS scene files** (5,199 nodes, 3,021 Play_ dialogue lines):
    dialogue/cutscene graphs; node chains link via f1 next-hashes and all
    251 files chain clean (251/251). No dialogue TEXT in any DCS file
    (only 4 non-Play strings across all files: "None" + 3 garbage reads).
    The 5A intro scenes (13 files, 39 nodes) carry 0 Play_ lines.
  - **35 Story_*.jsfb stubs** (56–144 bytes, ident `Asse`, one u32 hash):
    asset references, **not** quest content.
  - **70 Data files**, all CameraPrefabs (~100 bytes each, camera preset
    refs, incl. TAROTTABLE presets).
  - **24 GhostwriterMatches + index** (121 nodes, 0 Play_ lines): story-
    match scripts with participant charIds (incl. referees Jessika Carr,
    Adrian Butler, Charles Robinson, Ryan Tran, Aja Smith, Victoria
    DEricco).
  - **OrionMaster.jsfb** (344 bytes): a 39-entry u32 hash vector.
  - **5A/5AMatches.jsfb** (136 bytes): a 13-entry u32 hash vector.
  - Test content: TestDCS (9 files), TestMatch (3), TestPVE/TalkTest (1).
- The 2xx folders mirror the 1xx questlines per faction (210/211
  Tradition, 220/221 Shadows, 230/231 Anarchy, 214/224/234 finales); the
  3xx folders are further story content (310 Odette + Charlotte Flair, 320
  Hex twins + Alexa Bliss + Natalya, 330 Kit Wilson + Randy Orton + Bobby
  Newton, 340 Stephanie McMahon + all five originals, 350 all three Order
  leaders). 340A fits the Chapter 1 final (Island Wrestler's Court) by
  cast, but the name mapping is unproven.

## How the character names were earned

Play_ strings name the speaker:
`Play_ORION26_<scene>_DCS_<n>_<NAME>`. The speaker slot is the DCS node
payload `f12.f0.f0` (u16). Pairing the two across all Stor files gives
**3,021 Play_ + speaker-slot pairs**. Purity is 93–100% for every named
character (e.g. Bobby Newton 354/354, Odette Beaumont 391/391, Dahlia Hex
218/231, Delilah Hex 215/227 — the twins split cleanly only in the slot,
never in raw co-occurrence). The method cross-checks **5/5** against the
movesets `char_names_catalog.json` (312 CM Punk, 816 Rhea Ripley, 1025 Cody
Rhodes, 734 Liv Morgan, 620 Alexa Bliss).

Named (32): the five Island originals (1465–1469), Dolores Hex (1470/1471),
The Custodian (1261), Marshall/Stephanie variants (1476/444), the three
Order leaders, Becky Lynch (611), Drew McIntyre (278), Dominik Mysterio
(923), Charlotte Flair (612), Chad Gable (614), Alexa Bliss (620), Asuka
(621), Johnny Gargano (691), Cathy Kelley (711), Roxanne Perez (996), Kit
Wilson (1043), Chelsea Green (1103), Jacob Fatu (1219), Randy Orton (161),
Naomi (355), Natalya (290), Steve Austin (101, weak n=1), 7 referees
(catalog names), and the player slot (2000, inferred from universal
presence). Full table with per-name evidence: `island/characters.json`.

Unresolved charIds seen in Island files: 882, 1070, 1072 (registry),
249, 369, 400, 422, 424, 578, 922, 927, 981, 1027, 1028, 1048, 1229, 1431,
1478, 1479, 1500, 1503–1506 (matches/scenes). 65528/65534/65535 are
sentinels.

## Already-decoded hunt (public sources)

No decoded Island/Orion `.jsfb` or SDB dumps exist on GitHub (repo search:
0 hits for "wwe 2k26 island"; "2k26 jsfb/bakedfile" returns unrelated
2026-year repos + an NBA 2K26 unlocker) or in web search. What public
sources **do** give (landed in `island/public-guide.json`, labelled as
guide facts, accessed 2026-11-21):

- **SmackDown Hotel Island guide** — full Chapter 1 + 2 quest names,
  rewards, prerequisites; three launch Orders + leaders.
- **2K Support** — prestige tiers; patch 1.12 (Chapter 2, Order of Malice
  arrival, Ranks Season 3, Money in the Bank Event Tower).
- **Ringside Report coverage (PWInsider)** — tower sizes (small/medium/
  large), Scrapyard details, MyTAG, Seasonal Ranked Play.
- **PSN trophy list** — Disruptor at OVR 85.
- **Social posts** — Chapter 1 completion screen: "The Order of Malice has
  arrived! With Becky Lynch, Seth Rollins, and Drew McIntyre at the helm"
  (corroborates the Malice correction).

Correction this hunt forced: **Malice is a Chapter 2 Order, not a launch
faction.** `island.json` v1 treated it as a fourth launch faction; the
patch notes + completion screen prove otherwise. The Malice district/ring/
shop world files exist at launch, but the Order arrives with Chapter 2.

## What remains

1. **Dialogue text** — needs `Subtitle_Orion.jsfb` (further CAK extraction)
   or decrypted `ENG_Orion.sdb` (sibling lane).
2. **Quest steps/objectives** — needs `Orion/Quests/Story_*.jsfb` +
   `QuestStoryLines.jsfb` (further CAK extraction).
3. **Ranks / Prestige / XP / Towers / Events / Badges / Boosts / Mods /
   Championships** — all need further CAK extraction; no source files in
   any extracted subset today.
4. **Names** — CAS part names, location names, team names live in Sdb
   (blocked). Unresolved charIds (above) need a fuller charId→name map.
5. **Brick wiring** — the PR #196 brick embeds compact runtime tables and
   does not fetch `island.json` at runtime, so this lane changes data only.
   A follow-up can teach the brick to read `island/characters.json` (real
   NPC names) and the corrected faction assignments.

## Files landed

- `assets/data/godwithin/island.json` (updated: corrected factions,
  decoded registries/rewards/matches/locations, rewritten
  `pending_extraction`)
- `assets/data/godwithin/island/characters.json` — 32 named characters +
  registries + quest speakers
- `assets/data/godwithin/island/registries.json` — CAS parts (2,837 rows) +
  weapon props (21 rows), field-indexed
- `assets/data/godwithin/island/rewards-matches.json` — 861 rewards + 464
  matches with earned type labels
- `assets/data/godwithin/island/locations.json` — 26 location records
- `assets/data/godwithin/island/quests-dcs.json` — quests.jsfb,
  QuestMessages, per-folder DCS summaries, GhostwriterMatches, Story stubs
- `assets/data/godwithin/island/public-guide.json` — guide facts with
  sources
- `docs/GODWITHIN-ISLAND-CONTENT.md` — this file

The walker itself is **not** duplicated here — it already lives in the
repo on PR #197's branch (`tools/2k26-pull-tiers/jsfb-walk.js`).

## Merge note

This branch and PR #196 both carry `assets/data/godwithin/island.json`
from the same base. On merge conflict in that file, take **this**
branch's version: it is #196's content plus the decoded updates above
(the base was verified byte-identical to #196's blob before editing).
