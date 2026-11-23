# Bannon — Decode gaps lane record (fill-gaps)

- **Date verified:** 2026-11-22 ~22:29 UTC (17:29 ET). All live checks below were
  re-run by this lane via the GitHub connector against `mhvnsnt/Bannon` and
  `curl` against the live host. No SHA, size, or count in this file is invented:
  every value is copied from a tool return this lane received.
- **Refs:** main `eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1` (merge PR #357,
  2026-11-22 16:45 UTC). `muse/web-upgrade`
  `39413de49b265ed8f87f12200e6404180a58c021` (merge PR #391, 2026-11-22 22:23 UTC).
  Main is BEHIND web-upgrade — see §5, it matters for the clip search.
- **Task brief:** `bannon-comebacks-multiman-caveats.md` §8 +
  `bannon-diving-finishers-caveats.md` §1 #30 / §2 — decode
  `MatchCreatorTables.jsfb`, verify `UniverseData.jsfb` "MISSING", Sdb
  remaining gaps, 2K26 clip-bank name search.
- **Headline: the two Tier 0 files the brief treats as decode work are ALREADY
  DECODED and on main. The brief's "MISSING / undecoded" labels are stale
  (they come from `docs/HANDOFF_2K26_100_PERCENT.md` §3, written from a
  pre-landing baseline — see `~/workspace/bannon-missing-tier0-sdb.md`, whose
  verdicts this lane re-verified live and confirms). What is actually missing
  is (a) the semantic joins on top of those decodes (hash function, config→type
  mapping), (b) the clip-bank name search, which CANNOT run from this
  workspace — exact blocker in §4, and (c) wiring the decoded Tier 0 data into
  the live build. Nothing in this lane invents a value, a name, or a decode.**

## 1. Per-file status

### 1.1 MatchCreatorTables.jsfb — DECODED, on main (NOT undecoded)

| Field | Value |
|---|---|
| Source | `MatchCreator/MatchCreatorTables.jsfb`, 73,280 B, bf02, WWE 2K26 v1.06 (FitGirl) |
| Decoded file (main) | `assets/matchtypes/wwe2k26-match-creator-tables.json` |
| Git blob SHA (main, this lane) | `5218a65f1dee247e936741de334d25d98001f0a5` |
| Contents | 156 configs × `[winMask15, ruleMask16, envMask5]`; definitions: 15 win-condition defs + 16 rule defs + 5 env defs + 17 further hash-keyed definition groups (`f4.f3`–`f4.f19`); `f5` = 16 u64-ish hash records |
| Decoded | 2026-11-20, lane `bannon-2k26-boltin/pull-tiers`, doc `docs/2K26-PULL-TIERS.md` (SHA `64e1f892f8b6fe4874400d86e3ffbc5fc5423231`) |

**What the decode actually contains — and does NOT contain (this is the real gap):**
- The encoding is **presence, not value**: a slot is an empty table (disabled)
  or a table with `f0`/`f1` present and always **0** (enabled). All 156 configs
  share the same slot counts and differ only in which slots are enabled. There
  are **no scalar rule values in this file** — "DQ on/off for each type" cannot
  be read out of it as values, only as enabled-slot masks. Env slots 0–1 are
  never enabled.
- **Config index → match-type mapping is NOT in this file.** It needs
  `GameTypeData.jsfb` (bf01, not extracted — see §3.2).
- **Definition hashes are unresolved.** Hashes are NOT FNV-1a-32 of the known
  setting names (0/36 tested, per pull-tiers doc). Names stay unresolved until
  the hash function is found.
- **Live-build text about this file is STALE (wiring gap, not decode gap):**
  the live `BANNON_v150.html` MATCHTYPES brick (4 occurrences of
  `MatchCreatorTables`/`match-creator-tables`, all in that brick) says the file
  is "catalogued but not extracted" and sets
  `rulesPending2k26 = 'Per-type rule values pending MatchCreatorTables.jsfb
  extraction'`. That was true before 2026-11-20 and is false now. The decoded
  masks exist on main; no consumer reads them. Fix = consume the masks (with
  the presence-not-value caveat stated in the brick), not re-decode.

### 1.2 UniverseData.jsfb — DECODED, on main (NOT missing)

| Field | Value |
|---|---|
| Source | `Universe/DataTables/UniverseData.jsfb`, 238,456 B, bf02 |
| Decoded file (main) | `assets/modes/wwe2k26-universe-data.json` |
| Git blob SHA (main, this lane) | `acb23bbbbd85cd0d42bb54a6f8799c2b05f9dc16` |
| Size (main listing, this lane) | 216,319 B |
| Contents | 29 shows, ALL NAMED as real strings (Custom PLE, NXT New Year's Evil, SNME 38, Royal Rumble, Elimination Chamber, WrestleMania, Backlash, Money in the Bank, SummerSlam, Survivor Series, …); 36 sections (f0–f35); f5 = 391 charId↔charId pairs (391/391 in profile set); f6 = 358 charId-keyed stat rows (358/358 in profile set); f3 = 360 records; f10 = 842; f27 = 701; nested tuning incl. floats 0.1/0.5 |
| Decoded | 2026-11-20, same lane/doc as §1.1 |

The handoff's "UniverseData.jsfb 238 KB (bf02, Tier 0) missing" (§3, score 1)
is wrong. The file was decoded 2026-11-20 and is on main. What is missing is
wiring (see §6), not the decode. No raw `.jsfb` is tracked in the repo — raw
Tier 0 inputs live only at `/data/2k/extracted/2k26-subsets/bakedfile02/` on
the Oracle VM; a re-decode needs the VM (§7).

### 1.3 Sdb — DECODED, on main, wired and live (NOT encrypted-undecoded)

| Field | Value |
|---|---|
| Source | 12 `.sdb` files, `bakedfile03.cak` `Sdb/`, WWE 2K26 v1.06 |
| Decoded files (main) | `assets/data/wwe2k26-sdb/*.strings.json` (12 files) + `_manifest.json` |
| Manifest blob SHA (main, this lane) | `10b3a66bd1c3c19aa0e44e18be3bcd289995e525` |
| Total strings | **714,104** (main DBs ARA/FRA/GER/ITA/SPA 112,344 each + ENG 112,310 = 674,030; six Orion DBs × 6,679 = 40,074) |
| Decoder (found, not built) | AuroraForge NT100 2.2.25 `sdb-container-2k26.js` (outer ChaCha20 + RotateCryptV9_9) + `sdb-2k26.js` inner codec; driver `tools/2k26-pull-tiers/decode-sdb.js` |
| Doc | `docs/2K26-SDB-DECODED.md` (SHA `6d3520c5f7d0695182e9b3c644dfaf5b14c6824c`), PR #227, merged 2026-11-21 |
| Tools on main (this lane, dir listing) | `sdb-container-2k26.js` SHA `712102b99783`, `sdb-2k26.js` `714aac381d1d`, `decode-sdb.js` `0ea239f121cd` |

**Re-verified live by this lane (not copied from the doc):**
- Downloaded `http://132.145.194.139/bannon/assets/data/wwe2k26-sdb/ENG.strings.json`
  (8,548,195 B, HTTP 200): **112,310 keys**; SHA-256
  `49b46193e93afae339360b518ff7618c6a0ab38853bffbf77bb2833f84418400` —
  **exactly the SHA-256 recorded for ENG in the repo manifest**.
- Spot checks from the live file: id `1347023978` → "Spear",
  `315326906` → "Suplex", `978258772` → "Sharpshooter" (all match the doc).
- **Numbered move names re-verified ABSENT from live ENG:** "Spear 16",
  "F-5 1", "GTS 4" return zero exact-value matches. Generic
  `<name> <number>` values: 4,277 by this lane's regex
  (`^[A-Za-z0-9 .'\-]+ \d+$`) — the prior lane's 4,561 used a different
  pattern; the count is regex-dependent, do not quote either as a fixed fact
  without the regex. Samples include "TARGET 8", "SAMI ZAYN 1",
  "HALLOWEEN HAVOC 1996" (a year, not a move variant) — the gap is
  specifically the moveset numbered names, not numbered strings in general.
- **StarPhrases join 63/63** (per SDB doc, measured 2026-11-21): the
  `StarPhrases.jsfb` decode (63 `[charId, f1, sdbHash]` rows) resolves 63/63
  hashes to real phrases in ENG (e.g. charId 100 The Rock → "Finally The Rock
  has come back to your phone."). This lane did NOT re-run the 63/63 join;
  it is the doc's measured claim.
- Sdb is **wired and live**: `BANNON_SDB2K26` occurs **9×** in the live
  `BANNON_v150.html` (occurrence count, this lane); live `_manifest.json`
  is HTTP 200 and byte-identical to the repo manifest (prior lane; live ENG
  SHA re-verified this lane).
- Caveats carried from the doc: bf01 `.sdb` copies were NOT decoded (bf03 is
  authoritative under the CAK overlay rule where paths overlap); strings are
  decoded and cross-checked, not yet displayed in Bannon beyond the SDB brick.

### 1.4 TeamsTable.jsfb (Stables) — DECODED, on main; team-NAME join open

| Field | Value |
|---|---|
| Source | `Stable/TeamsTable.jsfb`, 14,608 B, bf02 |
| Decoded file (main) | `assets/creation/wwe2k26-tier0-teams.json` |
| Git blob SHA (main, this lane) | `1fc851b92c4dd07286e7f66e97ed7b74a39f160e` |
| Contents | 40 teams; all 112 member charIds in the profile set (spot-checked: 332/333 = Jimmy/Jey Uso, 420/176 = Xavier Woods/Kofi Kingston, 621/754 = Asuka/Kairi Sane); tron/movie IDs (10,000+x / 11,000+x); rating-like numbers (60/52/44/36/28/20/12/4) |

**Open:** team NAMES live in Sdb as hashes — the identity block is
`[f0hash, f1hash, f2, f3, f5, f7, f10, f11hash]` and the hash function is
unknown, so names cannot be joined even though the strings are now decoded
(see §3.1). Also `f0` (record id) is NOT reliably the team id:
`tableA.f1 == 10000+f0` for only 31/39 non-null rows (8 mismatches, e.g.
`f0`=88 but tableA says 107) — both ids are preserved; identify teams by
member charIds.

### 1.5 MyGM stars.jsfb + StarPhrases.jsfb — DECODED, on main

| Field | Value |
|---|---|
| Sources | `GMMode/stars.jsfb`, 59,372 B, bf02; `GMMode/DCGs/StarPhrases.jsfb`, 1,084 B, bf02 |
| Decoded file (main) | `assets/modes/wwe2k26-mygm-stars.json` |
| Git blob SHA (main, this lane) | `5db159114371d5f5a33d6c038029036210f73202` |
| Size (main listing, this lane) | 45,868 B |
| Contents | 479 stars, `f3` = real name string for ALL 479 (matches sweep titantron slug for 194/201 comparable charIds); `f2` = nickname string for 26 rows; `f5` = last-name string for 350 rows; star_phrases 63 rows `[charId, f1, sdbHash]` |

**Open — the 8 unnamed MyGM types:** public 2K26 reporting says MyGM adds
"10 new match rules, 8 new match types, 11 new PLEs" but names the 8 types
nowhere in hand. The GMMode extract list
(`tools/2k26-everything-sweep/extracts/extract_gmmode.txt`, SHA
`11c0e01b4d6e4b44a4c08a51b30e67444baf929b`, 44 files) catalogues the
candidates by path + size only — **2 of 44 decoded** (stars + StarPhrases).
Most plausible homes for the 8 names: `GMMode/Booking/BookingAssetData.jsfb`
(26,496 B bf01 / 26,472 B bf03), `GMMode/Params.jsfb` (6,424 B bf01).
`GMMode/MatchVisualization.jsfb` (56 B bf01) is almost certainly too small to
hold them — deprioritise it. The other 42 entries are catalogued, not decoded;
no GMMode JSON besides `wwe2k26-mygm-stars.json` exists in `assets/modes/`
(7 files listed this lane). Do NOT guess the 8 names; they may overlap the 33
(e.g. 5/6/8-way already are `multi_5man`–`multi_8man`).

### 1.6 Tier 2–3 tables — DECODED (structural summaries), on main; no belt content

| Field | Value |
|---|---|
| Decoded file (main) | `assets/data/wwe2k26-tier23-tables.json` (81,566 chars, retrieved this lane) |
| Contents | Tag finishers 31 (`[charIdA, charIdB, finisherId]`, both charIds 31/31 in profile set); referees 61 + 8 (hash-keyed, names Sdb-blocked); weight classes 4 + 4; locations 800 (hash-keyed); string DBs 6 (`[u64hash, vec2]`); GameplayGroup 74 sections + MotionParameterGroup 11 sections — **structural summaries only** (counts + scalar constants incl. floats); full 7.1 MB / 32 MB decoded JSONs live only in the lane workdir on the VM, not in the repo |
| Belt check (this lane) | **0 occurrences of "belt"** in the file — belt data is NOT here. Belts live in `GMMode/BeltsData.jsfb` (1,108 B, bf01, catalogued, undecoded) + 99 belts with geometry per the sweep WORKLOG. |

### 1.7 Entrance assignments / Victory / Tron — DECODED, on main

`assets/creation/wwe2k26-tier0-entrance-assignments.json` (blob SHA
`738199d8d512f8333068693b5366e067856bf32d`, per prior lane — not re-fetched
this lane): entrance_sets 631, victory 606, hash_registry 2,080,
motion_table_f7 304, tron 302, f4 76, f5 9, f6 88. Joins verified by the
pull-tiers lane (Victory.f9 == Entrance-f8.f8 for 522/598 shared keys;
tron `f1` = charId, 171/171 in profile set). Not re-verified by this lane.

## 2. What was decoded by THIS lane (new work, 2026-11-22)

Nothing was decoded from raw files in this lane — there was nothing left to
decode from the sources in hand that is not already decoded, and no raw
`.jsfb`/`.sdb`/`.clips` exists in this workspace to decode from (see §4).
What this lane DID newly verify or establish:

1. **MatchCreatorTables + UniverseData re-verified live on main** (SHAs above)
   — the brief's "Tier 0, highest-leverage" decode and "MISSING" UniverseData
   are both already done; the remaining work is semantic (hashes, mapping)
   and wiring, not decoding.
2. **ENG.strings.json re-downloaded live and SHA-verified** against the repo
   manifest (exact match, §1.3); numbered-name absence re-checked from the
   live file.
3. **99 vs 97 clips reconciled:** `assets/moves/2k26/clips-animit/` lists 99
   entries totalling 71,130,093 B — but 2 of them are `clips-manifest.json`
   and `decode-report.json`, not clips. **True landed clips = 97.** The
   "99 clips landed" figure in the brief and in `bannon-predecoded-*.md`
   counts directory entries, not clips. The roles file covers 97/97 clips.
4. **97 landed clips name-checked:** `k26-clip-roles.json` (35,784 B, fetched
   from `muse/web-upgrade` this lane) lists all 97 landed clips with
   `move_name`s. **Zero dive/ladder/cage/cell/chamber/OMG names among them.**
   Full name inventory: Chokeslam 1/2/4, Double Chokeslam 2, German Suplex 7,
   Powerbomb 3/9/16, Suplex 8/11, Sliding Clothesline 1/2, Kneeling
   Clothesline, Running Forearm vs Apron, Corner Front Breaker – Right Elbow
   to Head, Rear Kneeling Breaker – Back Elbow to Gut, Supine Upper Breaker –
   Kick to Head, Kick Reversal – Holding Foot (16), Punch reversal (6),
   Ground Reversal – ? (motions 23/25/26/27), Ground Attack Reversal – Head,
   Reach – Chop, Entrance 8407. Uses: grapple 33, reversal 25, clothesline
   17, strike 5, bake-only 13, breaker 3, entrance 1. No Swanton, no Frog
   Splash, no ladder/cage dive of any kind in the landed set.
5. **Clip-count discrepancy flagged (do not quote one number):** the brief's
   "4,829 clips, 4,779 undecoded" is STALE. `animit-coverage.json`
   (generated 2026-11-22, on `muse/web-upgrade` only) counts **11,372
   clip-map rows** (MotionArea 8,312 / CaeAdvanced 707 / reversals 2,353),
   convertible yes 5,263 / no 6,100 / partial 9, **decoded 5,277, landed 97,
   bank-not-extracted 5,890**. `linkage-index.json` (2,049 B, fetched this
   lane) counts CAM records 14,999, distinct move IDs 8,167,
   clip_records_parsed 11,343, clip_files_parsed 151, verified_moves 932,
   file-known moves 7,224, unlinked 3 (65535, 68214, 100000). And
   `selection-all-verified.json` — the filename the 4,829 figure traces to —
   **does not exist in the repo**: absent from both branch listings (§5) and
   GitHub code search finds only a mention in `HANDOFF.md`. Do not cite
   4,829/4,779 as current; the current census is the coverage file's, and
   "decoded 5,277" there means parsed clip records, not landed playable
   AnimIT JSONs (those are 97).
6. **Tier 0 wiring gap confirmed live:** `BANNON_2K26_TIER0` occurs **0×** in
   the live `BANNON_v150.html` (5,614,597 B, HTTP 200, this lane); the three
   Tier 0 JSONs are HTTP **404** live; `tools/bricks-2k26/append_bricks.py`
   (SHA `c85dbac5a993626b76a987554e9c4dc6781a1b41`) lists ENTRANCE,
   CHAMPIONSHIPS, MATCHTYPES, CREATION_EXT, MODES — **no TIER0** (re-verified
   from the file this lane). The TIER0 brick itself exists on main
   (`tools/bricks-2k26/BANNON_2K26_TIER0.html`, SHA
   `b3912ad9f534744d2a3b75eaf0f40282ec1e662d`) but its header still says
   "Sdb strings are BLOCKED" — stale since the 2026-11-21 Sdb decode.

## 3. Still blocked — exact blockers

### 3.1 Hash-function join (MatchCreator definitions, Teams identity, belt names)

- **Blocker:** the u32/u64 hashes in the jsfb tables do not resolve to Sdb
  string IDs by any tested function. FNV-1a-32 of the known setting names:
  **0/36 tested** (pull-tiers lane). The strings are now decoded and in hand
  (§1.3); the join function is unknown.
- **Scope:** MatchCreator definition hashes (15 win + 16 rule + 5 env defs +
  17 groups + 16 `f5` records); TeamsTable identity hashes (`f0hash`,
  `f1hash`, `f11hash` per team); belt names (via `BeltsData.jsfb`, itself
  undecoded — §1.6); RefereeSelect / LocationsData hash-keyed records (61+8
  referees, 800 locations).
- **What would unblock it:** the actual hash function (test candidates against
  known name↔hash pairs — but no verified pair exists yet for these tables;
  the one verified hash join in the repo is StarPhrases, which resolves by
  direct Sdb-id lookup, not by hashing a name) or a table that carries the
  names directly (GameTypeData for match types; BeltsData decode for belts).
  Do NOT invent a function or assign names by guessing.
- **Next experiment (VM/repo, §7):** take the 33-type registry's known win/
  rule names and the MatchCreator definition hashes and test candidate
  functions (FNV-1a-64, CRC32, xxHash32, Jenkins one-at-a-time) in a script
  that reports hit rate per function; record 0-hit results too. If none hit,
  the function is likely a salted/seeded variant or the hashes are Sdb GUIDs
  assigned at build time (unreconstructable — then the join needs the
  GameTypeData/BeltsData tables instead).

### 3.2 Config index → match-type mapping (needs GameTypeData.jsfb)

- **Blocker:** `GameTypeData.jsfb` (bf01) **does not exist in any extracted
  subset**. GitHub code search for `GameTypeData` returns 5 hits, all doc
  mentions in `docs/2K26-PULL-TIERS.md` (this lane). It lives in the
  unextracted CAKs.
- **Also blocked on the same CAK extraction:** `AttackData`, `TagRuleData`,
  `GameplayData`, `MatchTableData`, `BeltPlateModifyData`, `MusicList`,
  `AudioMoveData`, `CAM MoveData/PreviewData`, `CAAParameters`, all 4
  Subtitles (Promo/Universe/Career/Showcase), `PyroSFXData`, `GhostWriter`
  (no directory anywhere). CAMMoveData is the numbered-move-name lead (§3.3).
- **Extraction gate (per `docs/2K26-TIER4-PLAN.md`, 5,209 chars, read this
  lane):** 7 unknown CAKs (51/56/57/60/61/80/100), **95,938,996,995 B
  (95.94 GB)** stored, copies ONLY inside the FitGirl bins (fg-01/02/03.bin,
  115.4 GB). VM disk was **100% FULL** (3.3–4.2 MB free across three checks)
  when the plan was written. Gate: raw push finished + `/data/2k` cleared
  per Mars's orders + **≥25 GB free verified** on the VM. Do not extract
  while the VM is at 100% disk. Extraction order: bf80 (9.75 GB, smallest)
  first, then bf51, bf61, bf100, then bf56/57/60. Per CAK: `unarc` out of the
  FitGirl bin (13–22 GB free needed, one CAK at a time), TOC-read with
  `tools/2k26-coverage/catcak.js` + Aurora `cak-reader.js` / `cak-v99-key.js`
  (bf03 key `0xff049eb2` verified), record catalog, delete the CAK, move on.
  The kinshasa lane proved the path 2026-11-20 (`unarc` pulled bakedfile03.cak
  out of fg-01 in 17 minutes, then TOC-read).
- **Disk status now: NOT re-checked by this lane.** The Tier 4 gate must be
  re-checked on the VM before any extraction is scheduled.

### 3.3 Numbered move names ("Spear 16", "F-5 1", "GTS 4")

- **Blocker:** not in the SDB (re-verified live from ENG this lane, §1.3).
  Only 49/8,516 of the movesets lane's display names appear as exact SDB
  strings (SDB doc). Base names ("Spear", "Suplex") exist; numbered variants
  are composed at runtime or live in another table (`CAMMoveData` /
  `MotionParameter`). Move records carry small-int `move_id` + u64 hashes,
  not SDB u32 GUIDs — do not assume `move_id` maps to an SDB id.
- **Next:** `CAMMoveData.jsfb` is in the §3.2 blocked list (unextracted CAK);
  `MotionParameterGroup.jsfb` is decoded only as a structural summary
  (full 32 MB JSON is VM-workdir-only). The movesets lane owns that join.

### 3.4 GMMode 8 unnamed types + remaining 42 GMMode files

- **Blocker:** only 2/44 GMMode files decoded (§1.5). The three candidate
  tables are catalogued by path+size, not extracted-or-decoded — whether the
  raw bytes sit extracted on the VM is UNVERIFIED by this lane (the extract
  list proves cataloguing, not extraction). Needs: confirm bytes on VM →
  walker run (§7) → list the 8 names → check overlap with the 33.
- **Also in GMMode, same treatment:** `DramasModelData.jsfb` (358,380 B bf01
  / 367,456 B bf03), `PowerCardModelData.jsfb` (70,680 B), `RandomExpansionsDB.jsfb`
  (70,860 B bf01 / 71,204 B bf03), `ShakeUpModelData.jsfb` (38,552 B bf01 /
  38,424 B bf03), `PerkModelData.jsfb` + `SuperstarPerkLibrary.jsfb`
  (14,512 B / 14,480 B), `HallOfFameModelData.jsfb` (13,000 B),
  `CommonCommissionerGoals.jsfb` (12,928 B), `AIModelData.jsfb` (10,424 B).

### 3.5 Clip-bank name search (dive/ladder/cage/cell/chamber/OMG/Rumble/DoubleTeam/RunIn/Superplex/Bridge/Manager/Backstage)

- **Status: NOT RUN — cannot run from this workspace. Say plainly: the full
  name search has never actually been run.**
- **Exact blocker, established by failed attempts this lane:**
  - No local copy of any clip manifest exists in this workspace (filename
    search across `~/workspace` clean for `selection-all-verified.json`,
    `clip-catalog.json`, `animit-clip-map.json`, `animit-move-map.json`,
    `move-clip-linkage.json`, `k26-clip-roles.json` — the last only exists
    as the `/tmp` copy this lane fetched).
  - The MCP `get_file_contents` refuses files at/above ~1.38 MB with
    "too large to display … Use the download URL": refused this lane —
    `clip-catalog.json` (2,061,547 B), `animit-clip-map.json` (4,792,566 B,
    web-upgrade), `animit-move-map.json` (4,807,786 B, web-upgrade),
    `animit-motion-map.json` (4,012,082 B, web-upgrade),
    `move-clip-linkage.json` (3,500,441 B),
    `adefs-catalog.json` (1,384,227 B),
    `animit-move-slots.json` (1,648,531 B, web-upgrade). The suggested
    raw download URLs carry a **redacted token** — unusable here.
  - `gh` CLI is installed but **not logged in** (`gh auth status`: "You are
    not logged into any GitHub hosts"); unauthenticated `git ls-remote`
    against the private repo fails ("could not read Username").
  - Live host 404s all four clip manifests checked
    (`animit-clip-map.json`, `clip-catalog.json`, `animit-move-map.json`,
    `k26-clip-roles.json`).
  - No `jsfb-walk.js` / `decode-sdb.js` / `sdb-2k26.js` in this workspace;
    `dotnet` is NOT installed here (Node v24.22.1 is). The AnimIT decode
    pipeline needs the VM.
- **Partial search that WAS run this lane (do not mistake it for the full search):**
  - GitHub code search, path-scoped to `assets/moves/2k26` on **main only**,
    9 terms — `Ladder`, `Dive`, `Superplex`, `Rumble`, `Cage`, `Chamber`,
    `OMG`, `DoubleTeam`, `RunIn` — **all `total_count: 0`**. Caveat: code
    search indexes only what GitHub indexes (large JSONs are typically
    excluded) and only the default branch, so 0 hits means "no indexed file
    contains the term", NOT "no clip has that name". Repo-wide `Swanton`
    returns 92 hits, all docs (top: stickup character cards) — no clip
    manifest hit.
  - 5 small manifests fetched whole from `muse/web-upgrade` and grepped
    (98,715 B total: `k26-clip-roles.json` 35,784 B,
    `animit-coverage.json` 3,813 B, `linkage-index.json` 2,049 B,
    `motion-areas.json` 49,965 B, `clip-joint-hashes.json` 7,104 B):
    **0 dive-term hits**. But these files carry roles/ranges/IDs, not
    clip names — the zero is expected, not evidence of absence. The one
    name-bearing file among them, `k26-clip-roles.json`, was fully
    inventoried (§2.4): no dive names in the 97 landed clips.
  - `nonmove-motion-clips.json` (353,187 chars, fetched whole from main):
    clip records carry only FNV-1a hash IDs (`0x278E059696B9B7CE`), file,
    index, frames, fps, tracks, length — **no per-record names by
    construction** (same per `linkage-index.json`: "the per-record clip NAME
    is not stored in MotionArea files (only the FNV-1a ID)"). Name search
    therefore has to go through the `animit-*.json` maps (move/motion →
    clip, with names) or the CaeAdvanced `.adefs` names — both in the
    too-large-for-MCP set.
- **Where the manifests actually live (this lane, both branch listings):**
  - main (8 entries): `adefs-catalog.json` 1,384,227 B (SHA `dcbca4a892a0…`),
    `clip-catalog.json` 2,061,547 B (`cf01c0542839…`),
    `clip-joint-hashes.json` 7,104 B (`812b6d54b0d1…`),
    `clips-animit/` (99 entries, 71,130,093 B),
    `linkage-index.json` 2,049 B (`7e957dafa2d2…`),
    `motion-areas.json` 49,965 B (`b03c262935d8…`),
    `move-clip-linkage.json` 3,500,441 B (`f92de02e69d3…`),
    `nonmove-motion-clips.json` 353,187 B (`b3200c3ff9a1…`).
  - `muse/web-upgrade` (15 entries — the same 8 PLUS):
    `animit-clip-map.json` 4,792,566 B, `animit-coverage.json` 3,813 B,
    `animit-motion-map.json` 4,012,082 B, `animit-move-map.json` 4,807,786 B,
    `animit-move-slots.json` 1,648,531 B, `k26-baked-manifest.json` 50,841 B,
    `k26-clip-roles.json` 35,784 B.
  - The name search MUST run on `muse/web-upgrade` (or after main catches
    up) — main lacks the 7 animit maps entirely.

### 3.6 Clip decode backlog (not a name-search blocker, but the decode gap behind it)

- Per `animit-coverage.json` (web-upgrade): 5,890 clip-map records' banks are
  **not extracted** (VM pull needed, disk-gated); 6,100 records are
  non-convertible (facial 131 / camera 79 / skeleton-unlikely 3,151 /
  unknown 2,734 / non-skeleton 5); 5,277 records decoded/parsed; 97 landed
  as AnimIT JSONs. In-hand banks: 13 `.clips` files (listed in the coverage
  file). Full-bank total is an ESTIMATE (73,986–84,138 distinct clips by
  bytes-scaling), not a count — exact total requires extracting all 393
  MotionArea + 41 animbank files (VM pull, disk-gated).
- AnimIT decode needs the vendored AnimIT K26 decoder
  (`tools/2k26-clips-animit/`) + `.clips` banks + `dotnet` — repo/VM-only.

## 4. What this lane did NOT do (stated plainly)

- No raw `.jsfb`/`.sdb`/`.clips` file was decoded here — none exists in this
  workspace, and the walker/decoders are not present locally.
- No executable from any mod pack was run (none needed; none used).
- No values, names, hashes, or rule values were invented. Where the brief
  expected a decode, this lane reports the decode's prior existence + SHA or
  the exact blocker.
- The StarPhrases 63/63 join, the 49/8,516 moveset-display-name ratio, the
  GameplayGroup/MotionParameterGroup contents beyond structural counts, and
  the other 11 `.strings.json` files' contents were NOT re-verified (only ENG
  was downloaded live; the rest rest on manifest sizes + recorded SHA-256s).
- VM disk free space was NOT re-checked (Tier 4 gate status unknown right now).
- No PR, branch, append, or deploy was made by this lane — wiring is §6/§7
  work for a repo lane.

## 5. Branch note (matters for every next command)

- `assets/moves/2k26/` has **8 entries on main, 15 on `muse/web-upgrade`**.
  The 7 animit maps (including the name-bearing `animit-clip-map.json` /
  `animit-move-map.json`) exist ONLY on `muse/web-upgrade` right now.
- `assets/modes/` on main has 7 files; only `wwe2k26-mygm-stars.json` and
  `wwe2k26-universe-data.json` are Tier 0 decodes.
- `tools/2k26-pull-tiers/` on main has 9 files; SHAs match the prior lane:
  `jsfb-walk.js` `d5c50122030b`, `summarize.js` `53edf89194c8`,
  `analyze-tier0.js` `441b2261dda0`, `decode-sdb.js` `0ea239f121cd`,
  `sdb-container-2k26.js` `712102b99783`, `sdb-2k26.js` `714aac381d1d`,
  plus `build-brick.js` `0235f1909f32`, `build-registries.js`
  `41c65eacce07`, `build-registries-write.js` `b49217bd6002`.

## 6. Wiring gap (decode is done; wiring is not)

- Tier 0: brick exists on main, **0 occurrences** in live `BANNON_v150.html`;
  not in any append script; Tier 0 JSONs HTTP 404 live. Until the append-list
  fix + append + deploy + `phone_play` census run, Universe / MyGM / Match
  types / Stables stay at their handoff scores for the *wiring* half.
- Sdb: wired and live (§1.3) — the contrast case; Tier 0 should follow the
  same path.
- Stale text to correct when wiring lands: the live MATCHTYPES brick's
  "MatchCreatorTables.jsfb … not extracted" / `rulesPending2k26` copy; the
  TIER0 brick header's "Sdb strings are BLOCKED"; `docs/HANDOFF_2K26_100_PERCENT.md`
  §3/§4 ("UniverseData.jsfb missing", "MatchCreatorTables.jsfb rule VALUES
  missing", "String DBs 0 — 12 extracted, 0 decoded — encrypted") and
  `CHECKPOINT.md` ("Batch A1 — Tier 0 bf02 decodes, on the VM") — all
  pre-landing baselines. Correct them to "decoded, in repo, wiring remains";
  do not re-run the decodes.

## 7. Exact next commands

All commands below run on the Oracle VM (or a machine with a Bannon checkout
+ the VM paths), NOT in this workspace. Verify VM reachability + disk first
every time.

```sh
# 0. Re-check the VM + disk first (Tier 4 gate)
curl -s -o /dev/null -w "%{http_code}\n" http://132.145.194.139/bannon/BANNON_v150.html
df -h /data
# Gate for any CAK extraction: raw push finished + /data/2k cleared +
# >=25 GB free. Do NOT extract while the VM is at 100% disk.

# 1. CLIP-BANK NAME SEARCH (the unrun search — run where the manifests live)
#    On the VM, from a Bannon checkout on muse/web-upgrade (main lacks the
#    7 animit maps — see §5):
cd <bannon-checkout> && git checkout muse/web-upgrade && git pull
#    The name-bearing maps (sizes from the web-upgrade listing):
#      assets/moves/2k26/animit-clip-map.json   (4,792,566 B)
#      assets/moves/2k26/animit-move-map.json   (4,807,786 B)
#      assets/moves/2k26/animit-motion-map.json (4,012,082 B)
#      assets/moves/2k26/clip-catalog.json     (2,061,547 B)
#      assets/moves/2k26/adefs-catalog.json     (1,384,227 B)
python3 - <<'EOF'
import json, re
terms = ["ladder","dive","swanton","superplex","bridge","omg","rumble",
         "doubleteam","double_team","runin","run-in","cage","cell",
         "chamber","manager","backstage","ref"]
for f in ["assets/moves/2k26/animit-clip-map.json",
          "assets/moves/2k26/animit-move-map.json",
          "assets/moves/2k26/animit-motion-map.json",
          "assets/moves/2k26/clip-catalog.json",
          "assets/moves/2k26/adefs-catalog.json"]:
    t = open(f, encoding="utf-8", errors="replace").read()
    print("==", f, len(t), "chars")
    low = t.lower()
    for q in terms:
        print(f"  {q}: {low.count(q)}")
EOF
#    Then, for every hit: print the enclosing record (clip id / motion id /
#    move name / bank file) — do NOT stop at counts. Decode hits with the
#    AnimIT pipeline (tools/2k26-clips-animit/, dotnet on VM), starting with
#    idle/walk/run loops + strike/slam library per the movesets lane, then
#    any Ladder*/Dive*/Cage* hits. Land hits as AnimIT JSONs next to the 97
#    in assets/moves/2k26/clips-animit/; update k26-clip-roles.json.
#    NOTE: per-record clip NAME is not stored in MotionArea files (only the
#    FNV-1a ID) — names come from the animit-*.json maps and CaeAdvanced
#    .adefs names. A grep that finds nothing in clip-catalog.json alone
#    proves nothing; the animit-move-map.json is the authoritative name side.

# 2. GMMode 8 UNNAMED TYPES — walker run (confirm bytes first)
ls -l /data/2k/extracted/2k26-subsets/bakedfile01/GMMode/Booking/BookingAssetData.jsfb \
      /data/2k/extracted/2k26-subsets/bakedfile01/GMMode/Params.jsfb
#    If a file is NOT there, it is extraction work first (see #4), not a
#    walker run. If present:
cd <bannon-checkout> && git checkout -b muse/gmmode-booking muse/web-upgrade
node tools/2k26-pull-tiers/jsfb-walk.js \
  /data/2k/extracted/2k26-subsets/bakedfile01/GMMode/Booking/BookingAssetData.jsfb \
  /tmp/BookingAssetData.walk.json
node tools/2k26-pull-tiers/jsfb-walk.js \
  /data/2k/extracted/2k26-subsets/bakedfile01/GMMode/Params.jsfb \
  /tmp/Params.walk.json
node tools/2k26-pull-tiers/summarize.js /tmp/BookingAssetData.walk.json
node tools/2k26-pull-tiers/summarize.js /tmp/Params.walk.json
#    Land as compact JSONs (same convention as
#    assets/creation/wwe2k26-tier0-*.json); do NOT land raw walker output.
#    List the 8 names, check overlap with the 33-type registry, PR vs
#    muse/web-upgrade, CHECKPOINT.md first.
#    (jsfb-walk.js hard-codes its lib require at
#    /home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools/jsfb-append-lib
#    — if that path is stale on the VM, point the require at the VM's actual
#    clip-link workdir and record the path in the PR.)

# 3. HASH-FUNCTION HUNT (MatchCreator / Teams / belts)
#    No new extraction needed — inputs are the landed JSONs. In the repo:
python3 - <<'EOF'
# Skeleton: test candidate functions against known name<->hash pairs.
# Known pairs to use FIRST: none verified yet for these tables — so the
# first step is to assemble pairs from the SDB side (StarPhrases proved
# direct-id lookup works) and from the 33-type registry names vs the
# MatchCreator f4 definition hashes. Report hit rate per function;
# a 0-hit result is a result — record it, do not force a match.
# Candidates in order: FNV-1a-32 (already 0/36), FNV-1a-64 low32, CRC32,
# xxHash32, Jenkins one-at-a-time, FNV-1a-32 with seed variants.
EOF
#    If no function hits: the hashes are likely build-time SDB GUIDs and the
#    join needs GameTypeData.jsfb / BeltsData.jsfb instead (see #4) — do not
#    keep brute-forcing blind.

# 4. GameTypeData.jsfb + BeltsData.jsfb + CAMMoveData.jsfb (Tier 4 extraction)
#    Blocked on the disk gate in #0. When the gate clears, one CAK at a time:
#    bf80 first (9.75 GB, smallest — prove the pipeline), then bf51, bf61,
#    bf100, then bf56/57/60. Per CAK: unarc out of the FitGirl bin, TOC-read
#    with tools/2k26-coverage/catcak.js + Aurora cak-reader.js /
#    cak-v99-key.js (bf03 key 0xff049eb2 verified), record the catalog,
#    delete the CAK, move on. GameTypeData / BeltsData / CAMMoveData may be
#    in ANY of the 7 unknown CAKs — catalog first, then pull the named files.
#    Then walker-run each file exactly as in #2 and land compact JSONs.

# 5. Sdb RE-DECODE (reproduce only — NOT needed, JSONs already landed)
node tools/2k26-pull-tiers/decode-sdb.js \
  /data/2k/extracted/2k26-subsets/bakedfile03/Sdb/ <out-dir>
#    Must reproduce the landed JSONs byte-for-byte (ENG.strings.json
#    SHA-256 49b46193e93afae339360b518ff7618c6a0ab38853bffbf77bb2833f84418400).

# 6. TIER 0 WIRING (the actual remaining Tier 0 work — decode is done)
#    Edit tools/bricks-2k26/append_bricks.py — add
#    "tools/bricks-2k26/BANNON_2K26_TIER0.html" to BRICKS (it is in none of
#    the three append scripts today), then:
python3 tools/bricks-2k26/append_bricks.py
python3 tools/bricks-2k26/append_bricks_modes.py
python3 tools/bricks-2k26/append_bricks_creation.py
#    Deploy-tree check in BOTH tools/hosting/build_deploy_tree.py WHOLE_DIRS
#    and scripts/bundle_apk_assets.cjs for any JSON loaded by name (the
#    TIER0 brick embeds its data inline, so it does not need the JSON dirs
#    at runtime — but any future loader that fetches the JSONs by name would
#    404 unless the dirs/paths are added to BOTH). Then fresh census:
node tools/harness/phone_play.cjs --out <dir> \
  --url http://132.145.194.139/bannon/BANNON_v150.html
#    Save report.json; verify BANNON_2K26_TIER0 present in the served HTML
#    and the Tier 0 JSONs no longer 404 before claiming any score moves.
#    Also correct the stale copy named in §6 in the same pass.
```

## 8. Sources checked this lane

- GitHub `mhvnsnt/Bannon`, main `eb352e4` + `muse/web-upgrade` `39413de4`:
  `assets/matchtypes/wwe2k26-match-creator-tables.json`,
  `assets/modes/wwe2k26-universe-data.json`,
  `assets/modes/wwe2k26-mygm-stars.json`,
  `assets/creation/wwe2k26-tier0-teams.json`,
  `assets/data/wwe2k26-sdb/_manifest.json`,
  `assets/data/wwe2k26-tier23-tables.json` (81,566 chars, 0 "belt"),
  `assets/moves/2k26/` listings (main 8 entries / web-upgrade 15),
  `assets/moves/2k26/clips-animit/` listing (99 entries, 71,130,093 B),
  `tools/2k26-pull-tiers/` listing (9 files),
  `tools/bricks-2k26/append_bricks.py`,
  `tools/bricks-2k26/BANNON_2K26_TIER0.html`,
  `tools/2k26-everything-sweep/extracts/extract_gmmode.txt`,
  `docs/2K26-PULL-TIERS.md`, `docs/2K26-SDB-DECODED.md`,
  `docs/2K26-TIER4-PLAN.md`; code search: GameTypeData (5, docs only),
  BookingAssetData (5, extract lists + docs), selection-all-verified (2,
  HANDOFF.md mention only), Swanton repo-wide (92, docs only),
  Ladder/Dive/Superplex/Rumble/Cage/Chamber/OMG/DoubleTeam/RunIn in
  `assets/moves/2k26` (all 0).
- Fetched whole and grepped: `k26-clip-roles.json`, `animit-coverage.json`,
  `linkage-index.json`, `motion-areas.json`, `clip-joint-hashes.json`,
  `nonmove-motion-clips.json` (353,187 chars).
- Live host `132.145.194.139` (2026-11-22 ~22:29 UTC): `BANNON_v150.html`
  200, 5,614,597 B (`BANNON_SDB2K26` 9×, `BANNON_2K26_TIER0` 0×,
  MatchCreator refs 4×, all in the MATCHTYPES brick's stale copy);
  `ENG.strings.json` 200, SHA-256 recomputed = manifest value;
  Tier 0 JSONs 404; clip manifests 404 (4 checked).
- Workspace: `~/workspace/bannon-comebacks-multiman-caveats.md`,
  `~/workspace/bannon-diving-finishers-caveats.md`,
  `~/workspace/bannon-missing-tier0-sdb.md` (verdicts re-verified, confirmed),
  `~/workspace/bannon-batch-A1-prep.md`,
  `~/workspace/bannon-predecoded-inventory.md`,
  `~/workspace/bannon-predecoded-everything.md`,
  `~/workspace/bannon-diving-finishers-clips.md`,
  `~/workspace/bannon-matchtypes-bannon-inventory.md` (8 unnamed MyGM types
  source + BookingAssetData/Params/MatchVisualization candidates).
- Workspace negatives: no `*.jsfb` except 4 mod-pack PropsSet files; no
  `jsfb-walk.js` / `decode-sdb.js` / `sdb-2k26.js`; no clip manifest copy;
  `dotnet` not installed; `gh` not logged in; unauthenticated git fails on
  the private repo.
