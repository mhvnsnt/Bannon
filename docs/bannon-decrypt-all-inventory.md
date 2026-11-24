# Bannon decrypt-all — INVENTORY (single current inventory)

- Lane: inventory. Date: 2026-11-23, measured 08:19–08:30 EST (13:19–13:30 UTC).
- Method: measure only. No repo writes, no pushes, no merges, no decodes started.
- Verification tags: **[COUNTED]** = counted on disk in this lane (command + result stated).
  **[RECORD]** = taken from a cited workspace record that verified it earlier; not re-counted here.
  **[UNVERIFIED]** = could not verify; reason stated.
- Baseline for comparison: `bannon-2k26-100-percent-execution.md` (2026-11-22 ~13:45 ET):
  52,119 files / 60.71 GB mapped (38.5%), ≤1.8% extracted, ~0.2% decoded, 0/28 systems at score 2,
  appended/live 0%, 169 clips decoded of 4,829 records, 1 clip live in a match (chop 4662).

## 0. Headline numbers vs the 2026-11-22 baseline

| Measure | Baseline 2026-11-22 | Now (this lane) | Verdict |
|---|---|---|---|
| Mapped (2K26) | 52,119 files / 60.71 GB = 38.5% | Same numbers carried — **[UNVERIFIED]** on disk (no local copy of `docs/2K26-COVERAGE.md` v1.06 in this workspace; it lives on main) | Unchanged, not re-audited |
| Extracted | 7,100 files / 2.90 GB, ≤1.8% | Same numbers carried — **[UNVERIFIED]** on disk (same reason) | Unchanged, not re-audited |
| Decoded (whole-game share) | ~0.36 GB, ≤0.2% | Stale. Decoded 2K26 clip JSON alone on disk is now ≈6 GB (see §1) | **Contradicted — coverage doc predates the mega decode run; a fresh coverage audit is owed before restating any %** |
| Decoded 2K26 clips (unique hashes on disk) | 169 AnimIT-full | **≥4,805 unique clip hashes** (snapshot 13:24 UTC, still growing — sibling run active, §1) | ~28× the baseline count |
| Systems at score 2 (decoded + wired + playable) | 0/28 | **0/28 — unchanged** (strict definition; Sdb is closest) | Unchanged |
| Structure (score ≥1) | 12/28 (43%) | **17/28 (≈61%)** — **[RECORD]** `bannon-424-merge-prep.md` §2.3: both 28-row tables counted programmatically twice; 12/28 was the pre-Stables count | Baseline was a miscount, corrected |
| Appended / live | 0% | **Not 0%.** 8 of `append_all.py`'s 23 bricks already live on main + deployed build (MODES, MATCHTYPES, CHAMPIONSHIPS, CREATE_SHOW, CREATE_ARENA, GODWITHIN_ISLAND, SDB2K26 + ENTRANCE/CREATION_EXT/CAW PARTS, ring kit, K26, CROWD_2K, ARENA_2K, RING_2K, CLIPS v1.0.0) — **[RECORD]** merge-prep §2.1, from a fresh curl of the live build | Baseline line was false |
| Clips live in a real match | 1 (chop 4662) | **Still 1** — **[RECORD]** playability + streaming records; chop is the only 2K26 clip proven live in a match | Unchanged |
| Merged clip manifest | did not exist | **234 rows / 232 unique files, prepared, NOT landed** (§2) | New, unlanded |

## 1. 2K26 MotionArea clip banks — the big mover since baseline

Source banks live in `bannon-2k26-extract-batch/mega-rars/` (2.4 GB extracted from 4 RARs, **[RECORD]** extract-batch §1a).
Decoder: vendored AnimIT K26 `K26Decode`, sha256 `08ed1272…47dda2`, .NET 8.0.428.

| Item | State | Number + how verified |
|---|---|---|
| Distinct `.clips` banks | Mapped + checked | **78 banks, 25,454 entries, 7,735,414 samples, 676,505,032 B** — **[COUNTED]** `motionarea-mega/bank-checks.json`: 78/78 ok, `exactBitConsumption` true on all, 0 failed. One bank empty (`MotionArea_30000_31000.clips`, 32 B, 0 entries). |
| Banks decoded | Decoded (in progress) | **49/78 banks, 4,411/25,454 entries (17.3%)** — **[COUNTED]** joined `decode-manifest.json` (49 bank records, unique sha) to `bank-checks.json` by `bank_sha256`; entry sum = 4,411 exactly. Matches the record's claim — claim VERIFIED. |
| New clips landed by the mega run | Decoded | **3,360 landed_new, 896 dups skipped** per manifest — **[COUNTED]** manifest fields; dir count was 3,360 at 13:05 UTC and has since grown past it (see sibling-run note below). Worst q-norm 3.33e-16. |
| Failed clips | — | **`failed_clips: 49` in the manifest are ALL spurious** — **[COUNTED]** every one is `hash == "manifest"`, the decoder's own per-bank `manifest.json` counted as a clip by the first script version. **Zero real clip failures.** |
| Banks remaining | Mapped, not decoded | **29 banks / 21,043 entries / 552,798,360 B** — **[COUNTED]** same join; remaining list includes 6 bank names that exist twice as distinct-sha cuts (e.g. two `MotionArea_26000_26500`, two `MotionArea_63101_64199`). Biggest remaining ranges: 61000–65535 block, 15037–15340, 12500–13000, 26000–26500. |
| Pre-existing MotionArea clips (raw-26000 + raw-40900) | Decoded (before this lane) | **959 unique clip JSONs** (974 manifest entries; 14 shared-hash dup entries in raw-26000) — **[COUNTED]** `motionarea/decoded/` = 960 files = 959 clips + `clips-manifest.json`; raw dirs 756 + 206 files; union 959. Manifest `motionarea/clips-manifest.json` says 959 unique files. |
| Grand union, all decoded 2K26 clip hashes on disk | Decoded | **≥4,805 unique hashes** — **[COUNTED]** union of `motionarea/decoded` (959) + `motionarea-mega/decoded` (3,581 at count time) + mod top-level (135 clips) + portpack-decoded clip JSONs, snapshot 13:22 UTC. **Already stale upward** (see below). Overlaps: mega∩prior = 0 (deduped by design); mod∩(MotionArea) = 85; portpack is 959/1,173 overlapping (it re-decodes the same two MotionArea banks plus port banks). |
| Decoded clip JSON bytes on disk | Decoded | **≈6 GB** (approx, overlapping sets): `motionarea/` 2.5 GB + `motionarea-mega/` 4.7 GB (mostly decoded; incl. 315 MB staging) + mod decoded 384 MB — **[COUNTED]** `du` at 13:05 UTC. A dedup-aware exact byte total was not computed; treat as order-of-magnitude, not exact. Still: ~15× the baseline's ~0.36 GB decoded total. |

**⚠ SIBLING RUN ACTIVE — numbers above are a moving snapshot, not final.**
At 13:20 UTC (08:20 EST, during this lane) a sibling resumed the decode:
`python3 bannon-2k26-extract-batch/decode_banks.py` (PID 22880, started 13:20 UTC) and
`python3 decode_indiv2.py` (PID 23819, started 13:22 UTC, loose-clip decode).
`motionarea-mega/decoded/` grew 3,360 → 3,621 → 3,733 → 3,736 files between 13:05 and 13:24 UTC
(~10–12 files/min). `decode-manifest.json` still reads 49 banks / 3,360 (last write 03:45 UTC —
it updates only when a bank completes; the bank in flight is `MotionArea_42000_42100`,
leftover staging dir `_staging/6ea16a4ed0dc/`, 315 MB). No competing run was started by this lane.
Resume command (from the extract-batch record): `python3 bannon-2k26-extract-batch/decode_banks.py` —
it skips finished banks by sha and already-landed hashes.
**What it unlocks:** every decoded bank entry is a candidate real 2K26 animation for the
anim-live seam. The 29 remaining banks hold 21,043 entries — including the still-missing
spinebuster, all 25 everyday button strikes (no decoded clip exists for any plain jab/cross/
hook/uppercut/kick today), and any real walk/run/idle gait. **What is still missing:**
29 banks, the motion-id→move-name join (§6), and landing + wiring of what is already decoded.

### Correction: "974 pending" is wrong
The task's "974 pending claimed" does not match anything on disk. **974 = the already-decoded
pre-existing MotionArea manifest entries (769 + 205)** — decoded, not pending
(**[RECORD]** extract-batch §0 + §1b; **[COUNTED]** 959 unique files above).
The actually-pending loose-clip count is §1a below (1,232 files).

### 1a. Loose `.clip` files (not banks) — NOT decoded yet

| Item | State | Number + how verified |
|---|---|---|
| Loose `.clip` files in mega-rars | Extracted, not decoded | **1,232 files, 66,456,256 B; 1,167 distinct hashes** (first-8-bytes FNV-1a-64); only 33 already landed — **[RECORD]** extract-batch §1f (counted by that lane). **[COUNTED]** this lane: 841 in `` `GOO'S PATCH `` + 391 in `` `PORTS PACK `` = 1,232 ✓. Plus 137 in `bannon-modded-move-packs/extracted/` (60 dexter + 77 golden-modders, matching the registry) and 24 + 24 in `bannon-all-animations-clips-sources/staging/` + `bannon-fill-gaps/clips/` (24 raw files + 4 `.move`, incl. Coup de Grace 2 clips). Workspace total loose `.clip` = 1,417 files. |
| Loose-clip decode status | Not started by this lane; **sibling started it 13:22 UTC** | `decode_indiv2.py` (PID 23819) is running now — it is the sibling's run, not this lane's. Per the record, next step after banks: dedupe the 1,232 against the landed set, then `--decodeclip` the remainder (~1,134 distinct hashes after the 33 landed), then the 24 fill-gaps clips. |
| What it unlocks | — | The loose clips are the mod packs' individual moves (Goo's patch + Ports pack: 174 + 80 `.move` files, 36 `.adefs`). Decoding them is what turns pack moves from "in hand" into playable clips. Until then, 27 of 35 mod moves rest on bank-decoded clips, not their own loose files. |

## 2. Clips landed / merged / live — what the game can actually play

| Item | State | Number + how verified |
|---|---|---|
| Stock 2K26 clips landed in repo | Decoded + landed in repo, mostly unwired | **97 clips, 71,130,093 B dir total** (`assets/moves/2k26/clips-animit/` on main) — **[RECORD]** extract-batch §0 (counts from `bannon-all-clips-100/inventory.md`, verified live 2026-11-22). Local copy: `_live-proof-scratch/clips-manifest.json` (35,662 B) — **[COUNTED]** 97 entries, `total_bytes` 71,066,320 (dir total differs by the manifest + decode-report files). |
| Mod clips decoded | Decoded, verified | **135 unique clip JSONs, 137 rows, 146,488,116 B** — **[COUNTED]** `bannon-modded-move-packs/decoded/*.json` = 136 files = 135 clips + `clips-manifest.json`; `decoded/raw/` = 136 files = 135 clips + `manifest.json`. Raw verification 135/135 PASS per record. `decoded/raw-staged/` holds 25 more JSONs (staging copies — overlap not verified, do not count as extra clips). |
| Merged clip manifest (main 97 + web 137) | Prepared, **NOT landed** | **234 rows / 232 unique files / 232 unique hashes** — **[COUNTED]** parsed `bannon-424-merge-prep/clips-manifest-merged.json` (106,870 B): `entries` list length 234; `total_bytes` 217,554,436; `total_bytes_rows` 220,428,494 (differs only by the 2 double-counted shared files). **sha256 `221cfd66…` VERIFIED** (`sha256sum` prefix `221cfd66875d566a`). Breakdown: 97 stock (source null) + 77 golden-modders + 60 dexter. Two hashes deliberately listed twice (Powerbomb H-Bomb 1/2, motions 55251/55252; and `5C87C5834969F791`). 8 defs-only moves correctly have no clip rows. Both CDG2 clips present. Landing is a merge-time action per merge-prep; it is in none of the pushed buckets (A = docs, B = text resolutions, C = anim-live kit) — still to land. |
| Anim-live kit (seam: 27 mod moves + CDG2) | Decoded + wired in workspace; **PUSHED, not live** | 11 text files, 341,248 B, `tools/bricks-2k26/anim-live/` — **[RECORD]** merge-prep + MEMORY: Bucket C pushed 2026-11-23 ~08:15 EST to `muse/web-upgrade`, head commit `cc12d566`. Headless chain test ALL PASSED (27/27 mod moves, CDG2 attacker+receiver, 8 defs-only refused). **Not live:** live build is still the stale 5,614,597 B engine (2026-11-22 16:49 GMT); the 137 mod clip JSONs still **404 on the live server** (playability record probe + MEMORY 2026-11-23).
Independently confirmed by the fixes lane 2026-11-23 08:26 EST (record `bannon-fixes-2k26/RECORD.md`,
workspace only, NOT live): 5 playability bricks + 9 performance patches + PWA authored and
headless-proven (89/89 + 43/43 tests), still gated on the real spinebuster clip, plain strike
clips, walk/run/idle clips, and these same 137 mod clips 404ing. |
| Clips actually playing in a match | Wired + live | **1 of 97 landed (chop 4662, clip `17926A6CD2694320`, 138 frames, 2.3 s)** — **[RECORD]** playability §2: chop is the only 2K26 clip proven live in a match, and it is NOT in the live build at all (live grep for `4662`: 0 hits). |
| Port-pack clips (EliasPorts etc.) | Decoded | **1,221 entries → 1,207 clip JSONs** — **[COUNTED]** `bannon-all-clips-100/portpack-banks-manifest.json`: 30 banks, `total_entries` 1,221, `total_samples` 749,840, `all_exact` true. `portpack-decoded/`: 1,237 JSON files = 1,207 clips + 30 bank `manifest.json` files (counted twice with `find`, consistent). Decode log ends `ALL DONE Mon Nov 23 02:56:35 UTC`. Includes the two MotionArea banks re-decoded (769 + 205 entries). A sibling lane is verifying these files right now (PID 24056/24057, started 13:22 UTC). |
| 2K19 clips | Decoded (repo-only) | **973 clips in Bannon format + 279 YANM — [UNVERIFIED]** in this lane. No local copy exists in this workspace (checked likely dirs; `bannon-predecoded/` holds other games' recomp work, not 2K19 clips). The count is a prior repo count, explicitly "not recounted — API caps at 1,000 entries" (**[RECORD]** `bannon-all-2k26-in-game-moves-all-games.md`). Blocked on #148 (J_Hips root motion) + #147 (viewer). What it unlocks: the engine's existing clip bank (`loadClipFor`, `samplePose`/`sampleBones`); 141/175 studied moves FULL, 34 GAP. |
| VPW2 clips | Converted, needs IK retarget | **6,291 converted, 6,291 passed, 0 failed, 0 missing** — **[COUNTED]** `bannon-vpw2-batch/vpw2-manifest.json` (total/passed/failed) + `vpw2-manifest-v31.json` (v3.1 re-verify; worst bone dev 0.000147 m, worst rot jump 151.88°). `clips/` dir = 6,292 JSONs = 6,291 manifest clips + **1 extra: `VPW2_2C26_RECV`** (a receiver file, not in the manifest — **[COUNTED]** set difference). `verify-all.log`: "total 6291 passed 6291 failed 0 missing 0". 109 MB. **What it unlocks:** nothing playable yet — VPW2 clips are position-poses only, NO rotations, NO root motion (OM-x/z dropped at conversion); they cannot play on the rigs until the IK retarget build lands (+ root-motion re-conversion). Candidates exist (12 strong idle, 16 plausible walks, 20 run-loop entries) but all unrendered. Phase 2, not the first source for locomotion. |

## 3. Tier 0 bf02 tables — decoded, in repo, NOT wired

**[RECORD]** `bannon-missing-tier0-sdb.md` (2026-11-22, verified live against main `eb352e4` +
`muse/web-upgrade` + live host; blob SHAs re-fetched, not re-verified by this lane).
Local staging copies exist in `bannon-tier0-landing-pack/data/` (8 JSONs, 424 KB total) —
**[COUNTED]** 8 files present; `DATA_MANIFEST.md` states the authoritative outputs are already
in the repo on main and the staging copies must be SHA-checked before landing.

| Source file (bf02, VM-only) | Output in repo (main) | Counts (re-counted by that lane) | State |
|---|---|---|---|
| `Stable/TeamsTable.jsfb` (14,608 B) | `assets/creation/wwe2k26-tier0-teams.json` | 40 teams | Decoded 2026-11-20, in repo, **not wired** |
| `Entrances/EntranceListData.jsfb` (375,016 B) + `SuperStarTronSetup.jsfb` (19,092 B) + `VictoryListData.jsfb` (30,736 B) | `assets/creation/wwe2k26-tier0-entrance-assignments.json` | entrance_sets 631, victory 606, hash_registry 2,080, motion_table_f7 304, tron 302 | Decoded, in repo, **not wired** (no staging copy in workspace — pull from repo at landing) |
| `MatchCreator/MatchCreatorTables.jsfb` (73,280 B) | `assets/matchtypes/wwe2k26-match-creator-tables.json` | configs 156, definition_groups_f4 17, f5_hashes 16 | Decoded, in repo, **not wired** |
| `Universe/DataTables/UniverseData.jsfb` (238,456 B) | `assets/modes/wwe2k26-universe-data.json` | shows 29 (all named as real strings), sections 24 + nested 13 | Decoded, in repo, **not wired** |
| `GMMode/stars.jsfb` (59 KB) + `GMMode/DCGs/` | `assets/modes/wwe2k26-mygm-stars.json` | stars 479, star_phrases 63 | Decoded, in repo, **not wired** |
| Tier 2/3 tables | `assets/data/wwe2k26-tier23-tables.json` | tag_finishers 31, gameplay_group 74 sections, motion_parameter_group 11 | Decoded, in repo, **not wired** |
| — (brick) | `tools/bricks-2k26/BANNON_2K26_TIER0.html` | 146,239 chars, data embedded inline, kill switch `localStorage bannon_2k26_tier0` | In repo, **not appended** |
| `Roster/CharProfileTable.jsfb` | **NO repo output** | 14,999 records, 8,167 IDs — live only in VM workdir `~/workspace/bannon-2k26-movesets/out/` | **Deliberately NOT re-decoded** (hashes match the movesets lane's copies). Only repo trace is the walk artefact `docs/moveset-library-2k/work/vm-data/CharProfileTable.jsfb.walk.json`. |

**Correction to the task's "all 8 bf02 files claimed done": 7 of 8 A1 inputs were decoded into
repo JSONs; CharProfileTable was deliberately skipped** (see table). The record's own §4
line "All 8 Tier 0 bf02 files → compact JSONs" contradicts its §1 "Not decoded" note — the
§1 note is the evidenced one (hashes cited), so 7/8 is the honest count.

**What it unlocks when wired:** Universe 1→2 (values in), Match types 1→2 (rule values in),
Stables 0→2, Entrances registry → wired, MyGM 1→2 (stars/DCGs in) — up to +5 systems at score 2,
but ONLY after wiring + playability; decoding alone scores nothing.
**What is still missing (wiring, not decoding):**
- `BANNON_2K26_TIER0` occurs **0 times** in the live engine; Tier 0 JSONs **404 live**
  (`assets/creation/…teams.json`, `assets/modes/…universe-data.json`,
  `assets/matchtypes/…match-creator-tables.json` — live probe 2026-11-22).
- **None of the three append scripts lists the Tier 0 brick** (`append_bricks.py`,
  `append_bricks_modes.py`, `append_bricks_creation.py`) — running Batch A3 as written would
  STILL not append TIER0. The append list must gain it first.
- Tier 0 JSON dirs are in neither `WHOLE_DIRS` nor `SMALL_DIRS` in `build_deploy_tree.py`
  (the brick embeds data inline so it does not need them at runtime — but any future
  loader fetching the JSONs by name would 404 unless added to BOTH `build_deploy_tree.py`
  and `scripts/bundle_apk_assets.cjs`).
- Raw `.jsfb` inputs live only on the Oracle VM (`/data/2k/extracted/2k26-subsets/bakedfile02/`);
  the walker lib path is a VM path — no re-run is possible or needed in this workspace.

## 4. Sdb string databases — decoded, wired, live (the one done system)

| Item | State | Number + how verified |
|---|---|---|
| Strings decoded | Decoded 2026-11-21, PR #227 (merged) | **714,104 strings = 674,030 main + 40,074 Orion** (6 Orion × 6,679) — **[RECORD]** `bannon-missing-tier0-sdb.md` §2: manifest `total_strings` 714,104, re-summed by that lane (ARA/FRA/GER/ITA/SPA 112,344 each + ENG 112,310 = 674,030). 12 `.strings.json` + `_manifest.json` (6,564 B) in repo `assets/data/wwe2k26-sdb/`. This lane did **not** re-download the other 11 files. |
| ENG file | Decoded + live-served | **8,548,195 B, 112,310 keys — [COUNTED]** workspace copy `bannon-cas-sdb-eng.json`: `ls` 8,548,195 B; parsed JSON key count 112,310; **sha256 prefix `49b46193e93afae3` matches the repo/live manifest value exactly** (`sha256sum` this lane). Identical second copy at `bannon-show-mode-play/ENG.strings.json` (same size + key count). |
| Wiring | Wired + live | `BANNON_SDB2K26` brick appended in the live engine (9 hits incl. `STAR_PHRASES_FALLBACK`, `getOrion`; literal path `assets/data/wwe2k26-sdb/ENG.strings.json`) — **[RECORD]** missing-tier0-sdb §4–5, verified against the live host 2026-11-22. Lazy (`ensure()` first, loads nothing at boot). |
| What it unlocks | — | TBD move names (5,596 TBD + 887 unnamed records per the execution doc), belt display names, all UI strings, entrance motion names, Island dialogue words. MyGM star names (479) + Universe show names (29) do NOT need Sdb — they come from the `.jsfb` decodes. |
| Still missing (joins, not decoding) | — | Numbered move names ("Spear 16", "F-5 1", "GTS 4") are NOT in the SDB (verified absent from live ENG; only 49/8,516 moveset display names appear as exact SDB strings) — composed at runtime or in another table (CAMMoveData / MotionParameter). Team / belt-name hash joins open (hash function unknown). MatchCreator definition hashes not FNV-1a-32 of known names (0/36 tested); needs `GameTypeData.jsfb` (bf01, not extracted). StarPhrases 63/63 join not re-run end-to-end (1/63 spot-checked live: Rock). |

**Baseline contradiction:** the execution doc's "Sdb encrypted (0 decoded)" and the streaming
doc's "Sdb encryption — 0 decoded" are **FALSE** — delete them, do not re-run the decode.

## 5. `.jsfb` tables, GLBs, WebPs, misc extracted batches

| Item | State | Number + how verified |
|---|---|---|
| `.jsfb` decoded (Cutscene/LightShow/Props) | Decoded | **90/90 decoded, 0 errors, 775 strings, 360,483 B** + **7 new** (Lightsaber PropConfigs 3, GameplayGroup 2, CAMMoveData 2 — CAMMoveData only 2.1% coverage, mostly binary tables the schema-less walker cannot traverse) = **97 decoded JSONs** — **[COUNTED]** `bannon-2k26-extract-batch/jsfb-decoded/` holds 100 JSON files = 97 decoded + 3 manifests. **[RECORD]** extract-batch §0/§1e for the 90/90 + 7 breakdown. |
| Weapons `.mcd`→GLB (pre-existing) | Converted | 13 distinct weapons → 28 GLB files incl. `_tex`/`_dec` variants, 20,543,216 B; 64 WebPs (47 distinct md5) — **[RECORD]** extract-batch §0, not re-counted here. |
| New GLBs this lane (characters/weapons/lightsabers/attires) | Converted + verified | **25 GLBs, 1,056,165 verts, 1,387,723 tris, 74,909,732 B** — **[COUNTED]** `bannon-2k26-extract-batch/glb/manifest.json` (`files` 25, `totals` match the record exactly); dir = 26 entries = 25 GLBs + manifest. 4 characters (Elias, Enzo, Big Cass, Finn Bálor), 8 weapon variants, 3 lightsabers, 10 attires. |
| `.dds`→WebP | Converted | **117/117 distinct, 0 failures** (189,291,704 dds B → 24,860,930 webp B) — **[RECORD]** extract-batch §1d, not re-counted here. 22 BC7 files needed ffmpeg (PIL cannot decode BC7). |
| `CleanSuds.cak` (community CAK, 1.2 GB) | Extracted, NOT decoded | sha256 `0f9d6a90…46c62` — **[RECORD]** extract-batch §1a/§3. Blocker: CAK extraction needs the Oracle VM (8–25 GB free each); VM disk-blocked per prior lanes. 4 `.propmaps` (136–160 B, binary) also undecoded — no propmaps decoder in sandbox. 7 `.arenaprofile` files decoded to `mega-rars/arenaprofiles.json` (6 STARDOM + 1 NXT Spring Breakin' Beach). |
| Mod-pack `.cak` internals (8 packs) | Inventoried, NOT listed | 8 `.cak` files, 1,391,560,722 B total, 16 `.arenaprofile` files, sha256'd — **[RECORD]** `bannon-cak-extracted-report.md`. No file listing producible on Linux (FDIR directory unreadable without Aurora CAK Foundry, Windows-only). Contents are what each pack's README/profile proves. |
| GhostWriter (22 files), `GameTypeData`, `MusicList`, `MyStats`, subtitles | Not in hand | **Not found anywhere in `~/workspace`** (searched all depths) and zero string hits in all 97 decoded `.jsfb` JSONs — **[RECORD]** extract-batch §3. Not re-searched in this lane. Raw Tier 0 inputs live only on the Oracle VM. |

## 6. The name-join blocker — why clips still have no move names

| Item | State | Number + how verified |
|---|---|---|
| `move-clip-linkage.json` (AnimIT move DB linkage) | Present locally + live, **join unresolved** | **3,500,441 B, 8,167 motion-ID keys** — **[COUNTED]** `_live-proof-scratch/move-clip-linkage.json` parses as a dict with 8,167 keys; sample entries carry `move_id`, `names` (mostly `['TBD']`), `cam_records`, `record_indices`, `area`, `clip_file`. Live server returns **200** for it (**[RECORD]** playability §2 probe). **Repo branch: [UNVERIFIED]** — not checked against main vs `muse/web-upgrade` in this lane; the file lives in workspace scratch, and its repo home was not established here. |
| `animit-coverage.json` (clip-map census) | Repo-side only | **11,372 rows** (MotionArea 8,312 / CaeAdvanced 707 / reversals 2,353; library moves 8,321 / distinct motion IDs 6,792) — **[RECORD]** `bannon-all-clips-100/inventory.md` (fetched whole + parsed from `muse/web-upgrade`, SHA `5d892c3f…`). **Not present in this workspace; [UNVERIFIED] here.** |
| Motion-id→move-name join | **UNRESOLVED** | Only chop 4662 is proven live by motion id. The 5,890 bank-not-extracted rows in `animit-coverage.json` cap warm-set coverage; the 29 undecoded banks (§1) are the other half of the same block. **What it unlocks:** every decoded clip becomes a NAMED move the moveset creator and the seam can wire (grapple delivery, strikes, locomotion picks). Until it lands, clips are identified by motion_id only and the seam refuses anything without a decoded + FK-evidenced receiver. |
| Numbered move names | Missing | "Spear 16" / "F-5 1" not in Sdb (§4); 5,596 TBD + 887 unnamed records per the execution doc — **[RECORD]**, not re-counted here. |

## 7. The 7 unknown CAKs + 15th Steam CAK — the ceiling

All figures in this section are **[RECORD]** from `docs/2K26-COVERAGE.md` v1.06 (2026-11-20)
via the execution + streaming docs. **Nothing here was verifiable on disk in this workspace**
(no game-install CAKs live here; only mod-pack `.cak`s + `CleanSuds.cak`, §5). Treat every
number below as carried, not re-verified.

| Item | State | Number (record) |
|---|---|---|
| Known CAKs (7) | Mapped | 52,119 files / 60.71 GB expanded; unique known content 56.78 GB (5,976 paths in >1 CAK; overlay rule: higher-numbered CAK wins) |
| Unknown CAKs (7: bf51/56/57/60/61/80/100) | **Not even catalogued** | **95.94 GB stored, 87.6% of all CAK stored bytes.** Community identification only: bf51/bf80 hi-res textures, bf61/bf100 smaller textures, bf56/57/60 fully unknown. One character spans ≥3 archives (model in bf01, low/mid textures bf52, hi-res bf51/bf80, smaller bf61/bf100); only 71 character BaseModel folders are in the known catalogues vs a 400+ roster. |
| 15th Steam CAK | Unknown | ~12 GB, post-v1.06 patch, SteamDB depot 3717071; number and contents not public. |
| Install total | Mapped (record) | 14 CAKs 109.57 GB + 90 loose `.pck` sound banks 27.36 GB + exe/DLLs 886 MB = 137.81 GB installed; realistic expanded total ~320–415 GB. |
| What it blocks | — | Mapped % capped at 38.5%; character textures, crowd geometry (no crowd-people geometry exists in any extracted file), hi-res textures, arena `.jsfb` tables (2,842 files, 0 decoded), `HideCtrlData` (6.8 MB, bf01), `director2_wwe.iff` (1.78 MB), `MusicList.jsfb` (64,392 B, bf01), `.bk2` titantron videos (219 files, 5.45 GB, bf90, 0 extracted), `streaming_install.pck` (bf00, 590,559,426 B, never extracted). Route per owner correction 2026-11-23 08:13 EST: do NOT re-extract from the owner's Steam install — get already-decrypted/extracted files from community sources (free only, no paywalls, no piracy). A lane is running on the 2K23 side of that route. |

## 8. 2K23 / 2K19 — what feeds the game from other games

| Item | State | Number + how verified |
|---|---|---|
| 2K23 teardown | **Not torn down — community pull finished 08:20 EST with nothing extracted found** | **[RECORD]** MEMORY 2026-11-23 08:20 EST (`bannon-2k23-pulled/MANIFEST.md`, 19 files, 94 MB): one real character pack (ch10002.pac, 36.6 MB, identity unverified), pofo data (6 .pofo + SuperPofo table + 554-row ID table), tools (CakeTools v0.977a, 2KM ARC v1.8.4.1, MusOTron), reference docs (menu structure, full Cena Showcase 14+3 matches). Headline: NO extracted 2K23 menu files, Showcase files, animation clips, or texture sheets exist anywhere public — everything lives in bakedfile*.cak; clips/textures come only from unpacking PACs. Real menu/Showcase files need a 2K23 install + CakeTools (owner decision, Steam question revisited). Only scattered mentions in records + one 2K23 attire (Hawk) otherwise. UI screen-file extraction 1/83 parsed.
| 2K19 clips | Repo-only, **[UNVERIFIED]** here | 973 clips + 279 YANM (§2). |
| TNA iMPACT! PS2 | Decoded (other lane) | 7 venues → GLBs, 850 PHA animation names, 230 paired moves, 128 finisher names; keyframe curves NOT decoded, so no TNA clip plays yet; 45 wrestlers bind-pose GLBs — **[RECORD]** MEMORY 2026-11-23. Not measured in this lane. |

## 9. The 3 biggest gaps (ranked)

1. **The 2K26 animation corpus is still mostly undecoded AND unnamed.** 29/78 banks left
   (21,043/25,454 entries, 82.7% of entries), 1,232 loose `.clip` files undecoded
   (1,167 distinct hashes), and the motion-id→move-name join unresolved — so even the
   4,805+ decoded clips cannot be wired to named moves. This one gap is why there is no
   spinebuster clip, no clip for any of the 25 everyday strikes, and no identified
   walk/run/idle gait. The decode itself is now running (sibling, §1) — the join is the
   longer pole.
2. **The 7 unknown CAKs + 15th Steam CAK (95.94 GB + ~12 GB) are unmapped.** Mapped %
   cannot move past 38.5%, extracted % cannot move past ≤1.8%, and whole systems
   (character textures, crowd geometry, arena tables, HideCtrlData, director, MusicList,
   titantron video) stay blocked until one-at-a-time extraction (13–22 GB free each, VM
   disk relief first) or the community already-extracted route lands.
3. **Decoded ≠ wired ≠ live.** Tier 0 decoded but its brick is in NO append script and its
   JSONs 404 live; the 234-row merged manifest is prepared but unlanded; the 137 mod
   clips 404 live; only 1 clip plays in a match. The wiring gap, not the decode gap, is
   what keeps systems at 0/28 — and it is also the cheapest to close (append-list fix +
   merge job + deploy + fresh `phone_play` census).

## 10. What contradicts the old baseline (do not keep quoting these)

1. **"Sdb encrypted (0 decoded)" — FALSE.** 714,104 strings decoded (PR #227, 2026-11-21);
   ENG verified on disk this lane (8,548,195 B, 112,310 keys, sha `49b46193…`).
2. **"Appended/live 0%" — FALSE.** 8 of 23 append bricks are live on main + deployed build.
   (Code 0/28 still holds under the strict "decoded + wired + playable" definition.)
3. **Structure 12/28 — miscount.** The 28-system table itself counts 17/28 at score ≥1.
4. **"Tier 0 all 8 bf02 files done" — 7/8.** CharProfileTable deliberately not re-decoded;
   its output lives only in the VM workdir, not the repo.
5. **Decoded ≤0.2% / ~0.36 GB — stale.** ≈6 GB of decoded 2K26 clip JSON is now on disk
   (4,805+ unique clip hashes vs 169 at baseline). The whole-game % needs a fresh
   coverage audit; do not restate it from the 2026-11-20 doc.
6. **"974 pending" loose clips — wrong label.** 974 = already-decoded pre-existing bank
   entries. Actually pending: 1,232 loose `.clip` files (1,167 distinct hashes, 33 landed).
7. **`decode-manifest.json` "failed_clips: 49" — all spurious.** Zero real clip failures;
   the 49 are the decoder's own `manifest.json` files miscounted as clips.
8. **Mod moves registry is stale.** `MOD_MOVES_REGISTRY.json` (generated 2026-11-22) still
   lists 27 moves as "IN HAND, UNDECODED" + 8 defs-only — but the merged manifest proves
   137 mod rows decoded. Do not quote the registry's status field; the manifest governs.
9. **VPW2 "6,291" is exact, plus one extra.** Disk holds 6,292 files: the 6,291 manifest
   clips + `VPW2_2C26_RECV` (receiver file, not in the manifest).

## 11. UNVERIFIED list (everything this lane could not verify, with reason)

- Mapped 52,119 / 60.71 GB, extracted 7,100 / 2.90 GB, decoded-share % — no local copy of
  `docs/2K26-COVERAGE.md` v1.06; lives on main, needs a fresh audit anyway (§10.5).
- 7 unknown CAKs (95.94 GB) + 15th Steam CAK (~12 GB) — no game-install CAKs on this disk;
  record-only (§7).
- 2K19 973 clips + 279 YANM — repo-only prior count, API-capped, no local copy (§2).
- `animit-coverage.json` 11,372 rows — repo-side on `muse/web-upgrade`, not in workspace (§6).
- `move-clip-linkage.json` repo branch (main vs web-upgrade) — file exists locally + live 200,
  but its repo home was not established in this lane (§6).
- Other 11 `.strings.json` contents — only ENG re-verified (size + keys + sha); the rest rest
  on the repo manifest's sizes + SHAs (§4).
- Weapons 13→28 GLBs, WebP 117/117, 90/90 jsfb breakdown details, TNA numbers — taken from
  cited records, not re-counted here (§5, §8).
- `raw-staged/` 25 JSON overlap with the 135 mod clips — not checked (§2).
- Any number that moved after the 13:24 UTC snapshot (sibling decode run still landing
  ~10–12 clips/min at last check).

## 12. Sources

- `bannon-2k26-100-percent-execution.md` (baseline table, 2026-11-22 ~13:45 ET).
- `bannon-2k26-extract-batch.md` + `bannon-2k26-extract-batch/` on disk (bank-checks,
  decode-manifest, motionarea, portpack logs, glb manifest) — counted this lane.
- `bannon-424-merge-prep.md` + `bannon-424-merge-prep/clips-manifest-merged.json`
  (sha `221cfd66…` verified this lane).
- `bannon-missing-tier0-sdb.md` (Tier 0 + Sdb, verified live 2026-11-22).
- `bannon-2k26-streaming.md`, `bannon-playability-fix.md`, `bannon-performance-fix.md`
  (live-build state, clip-playability, wiring gaps).
- `bannon-all-clips-100/inventory.md` (animit-coverage, port-pack, mod-verify references).
- `bannon-modded-move-packs/` (decoded clips, registry), `bannon-vpw2-batch/` (manifests + logs),
  `bannon-tier0-landing-pack/` (DATA_MANIFEST.md), `_live-proof-scratch/` (live manifests).
