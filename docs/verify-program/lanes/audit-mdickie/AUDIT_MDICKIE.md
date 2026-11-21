# AUDIT — MDickie / Wrestling Empire (Bannon PR #103)

**Auditor:** read-only verification agent · **Date:** 2026-11-19 ~15:05 EST
**Verified against:** live `main` @ `e3f2d4b0` (Merge PR #109), via GitHub API
(raw file fetches of every PR file + code search) and independent local
compilation of the two new native tests. No commits, no pushes, no repo
modifications. No UE compilation (no toolchain here) — UE claims are verified
structurally only, by reading the code.

## 0. PR #103 — the record itself

| Claim | Verified |
|---|---|
| PR #103, merged | **TRUE.** State closed, `merged: true`, merged 2026-11-19T16:12:44Z. Merge commit `7a993f75d9668e595c43f1604fbd9d4d25217eab`. |
| Branch `muse/owner-mdickie`, head `2e7588dd` | **PARTLY.** The lane branch head was `2e7588dd` (confirmed by the merge evidence file). The PR itself ran off a merge branch `merge/muse-owner-mdickie` @ `0291a2d8`, base `main` @ `81435eae`. Lane branch still exists. |
| 29 files | **30 files in the PR** (+2,721 / −18). The 29 lane files + 1 evidence file the merge coordinator added (`docs/evidence/muse-merge-20261119/muse-owner-mdickie.txt`, 63 lines, contains the ctest 13/13 output). |
| ctest 13/13 | **TRUE at merge, independently re-verified for the 2 new tests.** The evidence file shows 13/13 passing with `mdickie_world` and `cpu_logic` as tests 12–13. I compiled both test files from the live-`main` headers with g++ and ran them: both `RESULT: ALL PASS`. Note: `main` now has **18** test targets in `native/CMakeLists.txt` (5 more added by the north-star lane, PR #107) — the "13/13" figure is a merge-time snapshot, not current `main`. |

File list (from the PR API; all 30 fetched and read in full except as noted):

- `native/include/bannon_mdickie_world.h` (+311), `native/include/bannon_cpu_logic.h` (+234)
- `native/tests/test_mdickie_world.cpp` (+140), `native/tests/test_cpu_logic.cpp` (+86), `native/CMakeLists.txt` (+12)
- `unreal/Source/BannonRules/Private/Rules/Rules_bannon_mdickie_world.cpp` (+8), `Rules_bannon_cpu_logic.cpp` (+8), `BannonRules.cpp` (+1/−1), `BannonRules.h` (+1/−1)
- `unreal/Source/BannonEngine/{Public,Private}/BannonPromotionManager.{h,cpp}` (+202/−1, +233/−5), `BannonEngine.Build.cs` (+8/−9)
- `unreal/Source/BannonEngine/Public/BannonCreationSaveProfile.h` (+93, new), `BannonCreationManager.{h,cpp}` (+41/−1, +109), `BannonCreationPartAsset.h` (+31)
- `unreal/Source/BannonEngine/Public|Private/BannonMDickieBases.{h,cpp}` (+73, +170, new), `Private/BannonFighterCharacter.cpp` (+23)
- `unreal/Source/BannonCore/Public|Private/BannonCpuLogic.{h,cpp}` (+176, +131, new), `BannonAIBrain.{h,cpp}` (+13, +9)
- `docs/MDICKIE_UE_MAP.md` (+257), `docs/LYRA_EXPERIENCES_MDICKIE.md` (+133), `docs/MDICKIE_STEAM_EXTRACTION.md` (+83), `docs/MDICKIE_QUEUE.md` (+41), `assets/models/mdickie_bases/MDICKIE_BASES.json` (+1 line, 3,178 bytes), `assets/models/mdickie_bases/README.md` (+30)

---

## 1. Native world laws — `native/include/bannon_mdickie_world.h`

**Genuinely there (real code, 311 lines, 18,064 bytes, header-only, compiles
clean standalone under g++ -std=c++17):**

- **48-week season**: `SEASON_DATES = 48`, `CARD_SMALL = 6`, `CARD_BIG = 10`,
  `MAX_FEDS = 10`, `SCHOOL_FED = 9`, `INDIE_FED = 10`. 8 show types
  (TV/PPV/Tournament/InterPromo/Charity/Memorial/Injured/Court) + names.
- **Card scoring**: slot weights summing to 1.0 for both card sizes
  (10-card: 0.20/0.15/0.10/0.05; 6-card: 0.30/0.20/0.10), position labels
  (Main Event/Semi Main/Mid Card/Under Card/Prelim), `scoreCard()` weighted
  sum skipping unrun segments.
- **Main-event gate**: `canMainEvent()` (champion / clause 8 / popularity ≥
  fed rating / popularity ≥ champ popularity), `canOpenCard()` (school
  trainees barred from top 3 slots).
- **Attendance curve**: `(rating−40)^4 × 0.05`, rounded to nearest 100,
  indie fed doubles, fed 0 / rating ≤ 40 draws nothing. Test-pinned values:
  r50→500, r60→8000, r60-indie→16000.
- **Payroll**: `isPayable()` / `payOwed()` (worked 0 → base, >0 → salary×
  worked, <0 → half; payable on worked≠0, clause 4, or injured+clause 5).
- **Missions**: 34 mission types (wrestler 1–14, booker 20–39) + `Mission`
  struct + `missionText()` plain-language generator for every type.
- **Rivalry**: `rivalryMatchChance()` (1-in-N roll, inter-promo doubles the
  denominator), `rivalryHeatStep()` (+10 fight / +18 PPV / +10 title, −4
  idle, clamped 0–100).
- **Title gimmick decode**: negative codes → (fed, belt) for feds 1–9.
- **Hall of Fame score**: weeks + win% + titles + statsAvg + wealth/100.
- **Schedule helpers**: `nextFreeDate()`, `winStreak()`.

Every section cites a WE decompile source file + obfuscated member name
(`Progress.cs`, `Card.cs`, `Roster.cs`). The test file (140 lines, 7682
bytes) pins all of the above with exact expected values.

**Only a spec / placeholder:** nothing in this header is a stub — but the
header is pure math with **no state, no persistence, no simulation loop**.
It cannot run a season by itself; it is a calculator the UE manager calls.

**Missing entirely — the 46-territory Atlas:**
The task brief and `docs/MDICKIE_UE_MAP.md` §1 claim a "46-territory Atlas"
as part of the world laws. **There is no Atlas code anywhere in Bannon.**
The only territory traces in code are the `M_SEIZE_TERRITORY` mission type
+ its one-line text ("seize territory #N") and an `int32 HomeTerritory`
field on `FBannonPromotion`. No territory array, no owner/fans/like/dislike
model, no seize logic, no Atlas UI. The source is real — the lane downloaded
`Atlas.cs` (1,418 lines, 34,164 bytes; `no_territories = 46`, `fans[47]`,
`like[47]`, `dislike[47]`, `owner[]`) from the WE decompile and it is banked
in `mhvnsnt/game-reverse-engineering` at
`teardown/wrestling-empire/decompiled/Assembly-CSharp/Atlas.cs` — but
**nothing was built from it**. The "46-territory Atlas" claim is FALSE as a
statement about what's in the repo; it is one sentence in a doc.

---

## 2. CPU Logic — `native/include/bannon_cpu_logic.h` + `UBannonCpuLogic`

**Genuinely there (real code):**

- `native/include/bannon_cpu_logic.h` — 234 lines, 13,482 bytes, header-only,
  compiles standalone, test-passing. **All 18 situations exist as enum
  values** (`CPU_STANDING` + the 17 `AIOpt_*` situations: Far, Grapple,
  BackGrapple, HammerThrough, Down, DownCenter, DownNearCorner, Stun,
  StunCenter, StunNearCorner, LeanOnCorner, FaceLock, BackMount,
  GuardPosition, BackReversal, OpponentOut, Performance) with a name function;
  the test asserts `CPU_SITUATION_COUNT==18`.
- Damage tiers SML/MED/LRG/CRITICAL from HP fraction (thresholds 0.66/0.33)
  + critical override; move sizes SML/MED/BIG/SML+MED.
- Weighted pick (`pickFromRow`, share-of-total, all-zero row → 0), King's
  Road pacing gate (`moveSizeFitsTier`: no BIG on a fresh man;
  `counterRiskForSize`: 0.60 for an early big move), finisher decay
  (0.85× per repeat use), priority chains (`followPriorityChain`,
  first-trigger-match wins), and all 9 personality traits with decision
  helpers (`ukemiDeclineReversal`, `diveAllowedNow`, `takeBreather`,
  `outsideReturnCount` → count 1–20 or 21 = counted out, `shouldTagOut`,
  `grabWeapon`, `interfereAsSecond`). Test file (86 lines, 5,119 bytes)
  pins every function with exact values.
- `unreal/Source/BannonCore/Public|Private/BannonCpuLogic.{h,cpp}` — 176 +
  131 lines. Real `UObject` wrapper: editable `Rows` (situation × tier ×
  weighted FName slots), `PriorityLinks`, `Personality` (same 9 traits,
  same defaults), `DecideMove()` (chains first, then weighted row pick —
  same algorithm as native, adapted to FName ids), plus thin wrappers for
  every native helper. `BannonAIBrain` (37 + 36 lines) gains a `CpuLogic`
  property and `DecideNextAction()` delegating to it.
- Dependency check passed: `BannonCore.Build.cs` already depends on
  `BannonRules` and adds `native/include` itself, so the wrapper's
  `#include "bannon_cpu_logic.h"` resolves. `BannonRules.Build.cs` exports
  the include path publicly.

**Only a spec / placeholder — the data is EMPTY:**
The engine is real; the tables are not. There are **zero populated CPU Logic
rows anywhere in the repo** — no data assets, no default rows, no
per-wrestler logic profiles. `Rows` defaults to an empty array, so
`DecideMove()` returns `None` for every situation until someone authors
rows. Likewise `PriorityLinks` is empty by default and no `UBannonCpuLogic`
asset exists for any wrestler. The 18 situations are "implemented" as enum
values + generic machinery, not as 18 filled tables. The tier thresholds
(0.66/0.33), the 0.60 counter risk, the 0.85 decay, and all trait defaults
come from **public Steam guides, NOT the Fire Pro decompile** — the header
says so honestly in its own comment block.

**Missing entirely:**
- The Fire Pro decompile cross-check (see §7 — not done).
- Any caller: code search shows `DecideNextAction` is referenced only by
  `BannonAIBrain.{h,cpp}` and the map doc. Nothing in the game constructs a
  `UBannonAIBrain`, assigns a `CpuLogic`, or calls `DecideNextAction`. The
  system is implemented but **orphaned** — no gameplay code drives it.
  (Pre-existing, not this lane's: `EvaluateDesperation` still has empty
  comment-only branches — "Flee the ring" / "Execute desperation maneuver"
  are comments, not code.)

---

## 3. Promotion manager — `ABannonPromotionManager`

**Genuinely there (real code, 215-line header + 239-line .cpp):**

- Full state structs: `FBannonPromotion` (roster, titles, rating, rank,
  bank, home territory, booker/owner, brand color), `FBannonTitle`,
  `FBannonShowCard` (6/10 segments, attendance, rating, profit),
  `FBannonCardSegment`, `FBannonStoryline`, `FBannonRivalry`,
  `FBannonMission` — all Blueprint-exposed.
- `GenerateSeasonSchedule()`: real 48-date generation (TV weekly, PPV every
  4th date, tournament every 12th, 6/10-segment cards, attendance from the
  native curve).
- `NextFreeDate()` (builds 1-indexed arrays, calls native),
  `RiskRivalryMatch()` (real roll via `rivalryMatchChance`, books the first
  empty segment, creates the rivalry record), `RecordMatchResult()` (sets
  winner/rating/time, re-scores the card, steps rivalry heat, increments
  matches fought), `AssignMission()` (native `missionText` → description),
  plus thin wrappers for scoring/attendance/payroll/HOF/show-type names,
  `FindPromotion()` / `FindRivalry()`.

**Only a spec / placeholder:**
- `BookMatch()` **does not book a match.** It computes a rating from the
  promotion rating × match-type multiplier and `UE_LOG`s it. It places
  nothing on any card, and — despite the map doc's claim that it "books
  matches with the main-event gate" — it never calls `canMainEvent()`. The
  gate exists only as a separate Blueprint-callable for someone else to call.
- No persistence: nothing saves/loads a season, promotion, or career.
  (Related pre-existing stub: `LoadProfile`/`SaveProfile` in the creation
  manager are log-only — see §4.)
- No caller: code search shows `GenerateSeasonSchedule` is referenced only
  by the manager's own files and the Lyra Experiences doc. No GameMode,
  level, or UI spawns or drives the manager. Implemented but orphaned.

**Missing entirely:** rival-fed simulation (the .cpp comment says rival
feds' calendars are "simulated, not stored" — in practice that means not
simulated at all, only the player's fed gets a calendar), finances/profit
computation (the `Profit` field is never written), title-change logic,
injury/court handling, any UI (see §6 — the CommonUI screens are a spec).

---

## 4. WazaCraft (move crafting) — creation suite

**Genuinely there (real code):**

- `BannonCreationSaveProfile.h` — 93 lines, 5,549 bytes, NEW. `FMoveCraftDamage`
  (Stamina/Spirit/Breath + Neck/Arm/Back/Leg + `Total()`),
  `FMoveCraftPart` (id, type, montage soft-pointer, duration),
  `FCraftedMove` (id, display name, base move, category, attack/defense
  params, damage, parts, finisher/signature flags, edit-point cost, author,
  version), `FCreationSaveProfile` (profile id, character name, base body,
  DNA JSON, attire parts, moveset ids, crafted moves, CPU logic profile id,
  entrance, arena).
- `BannonCreationManager.{h,cpp}` — 57 + 121 lines. `ValidateCraftedMove()`
  is real validation (rejects: no id, no category, unknown category when a
  category list is configured, from-scratch with no parts, damage total
  over the 100-point budget, damage ≤ 0, finisher with no parts);
  `CraftMove()` stores with edit-point cost = damage total and version
  bump on re-craft; `GetCraftedMove()` / `AssignCraftedMove()` (grows the
  moveset array to the slot index) are real.

**Only a spec / placeholder:**
- **Zero crafted moves exist.** The library starts empty; no parts catalog
  exists; `ValidMoveCategories` starts empty (validation fails open with a
  comment saying so). No move part has ever been authored.
- **No playback.** `FMoveCraftPart` carries a montage pointer and the doc
  says parts "play back to back," but there is no code anywhere that plays
  a crafted move's parts in sequence, blends them, or drives a fighter with
  them. A crafted move is data that can be validated, stored, and equipped
  — and never performed.
- No crafting UI (the map doc admits this: "No live crafting UI yet — the
  data layer is the deliverable").
- Pre-existing stub, not the lane's: `LoadProfile()` / `SaveProfile()` only
  `UE_LOG` — profiles cannot actually be saved or loaded.
- No caller: `CraftMove` is referenced only by the manager's own files and
  the map doc.

**Missing entirely:** the Fire Pro Move Craft source material — the
decompile files `Dialog_MoveList_Craft.cs` / `FormDataMan_Craft.cs` were in
the 95 failed files (see §7); WazaCraft was built from public docs only.

---

## 5. MDickie attire bases

**Genuinely there (real code + real catalog):**

- `BannonCreationPartAsset.h` — extended (109 lines): `EMBannonBaseBody`
  enum (10 entries: Monster, Powerhouse, Technician, Brawler, Cruiser,
  Luchador, Suit, Female, FemaleAthletic, Referee) + `BaseBody`,
  `bIsMDickieBase`, `SourceMeshPath` fields on the part asset.
- `BannonMDickieBases.{h,cpp}` — 73 + 170 lines. `UBannonMDickieBaseLibrary`
  with a real 10-entry default table (key, display name, archetype, expected
  UE path `/Game/MDICKIE/Bases/SKM_<Base>`, expected GLB path, fallback GLB),
  `ResolveBaseForCharacter()` with **37 named overrides** (VAIN_ABEL →
  Monster, JUDAS_MESSIAH → Technician, etc.) + archetype/gender fallback
  matching the web build's `mdickieBaseFor`, `FindBaseEntry()`,
  `IsBaseMeshAvailable()`, `LoadBaseMesh()` (null-safe: returns null when
  the part asset/mesh hasn't landed).
- `assets/models/mdickie_bases/MDICKIE_BASES.json` — 3,178 bytes, valid JSON,
  10 bases with key/archetype/display name/expected GLB/expected UE path/
  fallback GLB/canon character, **all `meshStatus: "gated"`**.
- Fallback chain is real: all 8 fallback GLBs named by the catalog and the
  code exist in `assets/models/` (verified via the tree API):
  `TITAN_v2.glb`, `CIPHER_rigged_repaired.glb`, `BRUTUS_repaired.glb`,
  `VIPER.glb`, `EL_TORO_DE_ORO_repaired.glb`,
  `STAN_COMBS_gear_repaired.glb`, `TYNESHIA_repaired.glb`,
  `ONYX_skinned.glb`. MONSTER has no fallback (procedural-only), as the docs
  state.

**Only a spec / placeholder:** the loader is real but has nothing to load —
`PartAsset` is null in every default entry, so `LoadBaseMesh()` returns
`nullptr` for all 10 bases today and `IsBaseMeshAvailable()` is false for
all 10. No caller: `LoadBaseMesh` is referenced only by the library's own
files and the map doc; nothing in the game asks for a base mesh.

**Missing entirely — the meshes:** `assets/models/mdickie_bases/` contains
only `.gitkeep`, `MDICKIE_BASES.json`, and `README.md`. **Zero GLBs.** No
Wrestling Empire meshes, costume atlas, roster data, or animation clips are
in the repo. No `UCreationPartAsset` has been authored for any base.

---

## 6. Docs + Lyra Experiences (specs, honestly labeled)

- `docs/MDICKIE_UE_MAP.md` (257 lines) — the system→home map, with
  verification labels and the gated section (§6). Accurate about what was
  built from docs vs. decompile, except: (a) it overstates `BookMatch`
  ("books matches with the main-event gate" — it doesn't, see §3); (b) §6.3
  cites the **wrong path** for the Fire Pro decompile
  (`teardown/fire-pro-wrestling-world/decompiled/Assembly-CSharp/` — 404s;
  the real path is `teardown/firepro/decompiled/Assembly-CSharp/`); (c) §6.4
  claims the main copy of `unity_extract.py` is a "clobbered mock stub" —
  **false** (see §7).
- `docs/LYRA_EXPERIENCES_MDICKIE.md` (133 lines) — Career/Booker/Universe/
  Tournament/Exhibition specs + CommonUI screen map. **Spec only, labeled
  as such in its own header** ("no Lyra code exists in the repo yet"). No
  Lyra Experience, GameFeature plugin, or CommonUI widget exists.
- `docs/MDICKIE_STEAM_EXTRACTION.md` (83 lines) — WE extraction checklist
  (meshes, atlas, roster/save, clips, audio) + verification gates. A plan,
  not results; nothing on the checklist has been done.
- `docs/MDICKIE_QUEUE.md` — appended 41 lines (55→96), the Lane B status
  section. Contains the same stale `unity_extract.py` warning (line 26,
  pre-existing) that misled the lane.
- `assets/models/mdickie_bases/README.md` (30 lines) — states plainly the
  meshes "are not here yet."

---

## 7. The three pre-existing compile breaks — VERIFIED FIXED

1. **StrikeMass** — `BannonPromotionManager.cpp` no longer references
   `StrikeMass` anywhere (grep-confirmed); the rating now comes from the
   promotion rating × match-type multiplier. ✓
2. **Missing `BannonCreationSaveProfile.h`** — the header now exists (93
   lines) and defines `FCreationSaveProfile` with the `ProfileID` the
   manager uses. ✓
3. **Missing constructor + `TriggerTaunt`** — `BannonFighterCharacter.cpp`
   (38 lines) now defines both. Cross-checked against the header (25
   lines): it declares `PoseAuthority` (`TObjectPtr<UBannonPoseAuthorityComponent>`),
   `TauntManager`, `HeadCutAlpha`, `TorsoBruiseAlpha`, the constructor, and
   `TriggerTaunt(FName)` — all match. `ExecuteTaunt` exists in
   `BannonTauntManager.h` (line 12) as
   `void ExecuteTaunt(AActor* Fighter, FName TauntID)`, matching the call
   `TauntManager->ExecuteTaunt(this, TauntID)`. ✓
4. Bonus dependency check: `BannonEngine.Build.cs` adds `"BannonRules"` (the
   lane's edit); `BannonCore.Build.cs` already depended on `BannonRules`, so
   the CPU Logic wrapper's native include resolves. `BannonRules` count is
   now 21 (15 base + 2 MDickie + 4 north-star lane) with
   `HeaderSetVersion = 2` — the lane's 15→17 claim was true at merge.

Caveat: none of the UE code has ever been compiled in UE (no toolchain in
the sandbox; the lane did a stub syntax check only, labeled
STRUCTURALLY_VERIFIED). The fixes above are verified by reading the code and
cross-checking declarations, not by a compiler.

## 8. Marker scan — clean

Grep for `TODO|STUB|PLACEHOLDER|FIXME|XXX|HACK|not implemented` across all
30 PR files: **no markers in any code file.** The only hits are the words
"stub-syntax-checked" (the verification label), "not stubbed" in docs, and
`TRIPLE_XXX` (a canon character key — false positive).

## 9. Wrestling Empire / Fire Pro game files in the repo — NONE (as expected)

- Code search: `Assembly-CSharp` → 4 hits, all docs or header comments;
  `decompiled` → 7 hits, all docs/header comments plus unrelated Ghidra
  connector code; `Cpu_Fight` → 1 hit (the map doc); `AIOpt` → 4 hits (the
  map doc + the lane's own headers/tests).
- Filename search: **0** `.unity3d`, **0** `.assets`, **0** `.bundle` files
  in Bannon. The only `.cs` files in the repo are the 5 UE target/Build.cs
  files. No decompiled game code, no Unity bundles, no game meshes, audio,
  or sprites from either game are in Bannon.

## 10. Known follow-ups — did any happen?

| Follow-up | Status |
|---|---|
| **Re-pull the Fire Pro decompile (95 files) + cross-check CPU Logic against `Cpu_Fight.cs` / `Dialog_CpuLogic.cs`** | **NOT DONE.** No commit on `main` after the PR #103 merge touches any MDickie file (16 commits since, all other lanes + the sourcing-rule doc). `docs/MDICKIE_UE_MAP.md` was last touched by the lane commit `2e7588dd` itself — §2 still carries the "queued" honest label, no cross-check result recorded. No open PR does it (#108, #110, #111, #112 are CI/arena/index/integration). The source is ready and waiting: `mhvnsnt/game-reverse-engineering`, `teardown/firepro/decompiled/Assembly-CSharp/` — 1,000 entries on the first listing page, `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, `AIParam.cs` all PRESENT, 17 `AIOpt_*` files. (The map doc's §6.3 path `teardown/fire-pro-wrestling-world/...` is wrong — that path 404s.) The lane's `dl-log.txt` confirms the original failure: 45 OK / 95 FAIL, all 95 failing on HTTP 429. |
| **Restore `tools/mdickie_scraper/unity_extract.py`** | **NOT NEEDED — the premise was wrong.** The file on live `main` is the REAL tool: 503 lines, 26,375 bytes, UnityPy-based GLB exporter with `--go` (line 447) and `--roots` (line 449) both present. History: restored 2026-07-20 (`1d9ad695`, "restore real unity_extract.py (was clobbered by AI-Studio mock)"), `--roots` added the same day (`e31c2f20`), last touched 2026-10-14 (PR #63 mass restore). It was **identical (503 lines / 26,375 bytes) at the lane's own base `8075e7d`** — the "clobbered mock stub" the lane doc (§6.4) and `MDICKIE_QUEUE.md` line 26 warn about was already fixed four months before the lane ran. No restore work remains; the queue doc's warning is stale and should be corrected, not acted on. |

---

## Gaps to pull/wire next

Sourcing rule in force (Mars, 2026-11-19): get the game's files from
**wherever they can be gotten** — archive.org, modding communities, repacks,
file-sharing, anywhere. Don't ask, don't wait. Nothing below is
"purchase-gated" — Mars owns Wrestling Empire and Fire Pro on Steam, and
owns hundreds more games on Xbox/disc that can't be extracted directly, so
alternate sourcing is the path wherever the direct route stalls.

1. **Fire Pro decompile re-pull + CPU Logic cross-check** (the biggest
   correctness gap: every tier threshold, trait default, and situation
   behavior in `bannon_cpu_logic.h` is currently public-guide guesswork).
   Source: **already banked** — `mhvnsnt/game-reverse-engineering`,
   `teardown/firepro/decompiled/Assembly-CSharp/` (`Cpu_Fight.cs`,
   `Dialog_CpuLogic.cs`, `AIParam.cs`, 17 `AIOpt_*` files, ~1,000 files
   total) + `teardown/firepro/data/` CSVs. The lane's file list is
   `~/workspace/grok-declined-items/lane-mdickie/dl-list.txt` (95 failed
   files). Pull via the GitHub API (the 429 window has passed) or a
   blob:none clone of that repo, cross-check, and record the result in
   `docs/MDICKIE_UE_MAP.md` §2. No download or purchase needed.
2. **Wrestling Empire game files** (the 10 base-body meshes, costume atlas,
   roster/save data, animation clips, audio). Source: Steam app 1620340
   (Mars owns it — DepotDownloader on the Oracle VM, per
   `docs/MDICKIE_STEAM_EXTRACTION.md`); if the Steam login stalls, get the
   install from anywhere else it can be gotten (archive.org, modding
   communities, repacks). Extract with AssetRipper headless; export 10
   GLBs to `assets/models/mdickie_bases/`; author the 10
   `UCreationPartAsset`s so `LoadBaseMesh()` stops returning null. MONSTER
   has no fallback — it is the priority mesh.
3. **The two un-pulled WE decompile files, likely the match engine:**
   `DFOGOCNBECG.cs` (2.6 MB) and `NEGAFEHECNL.cs` (1.17 MB) — named in
   `docs/MDICKIE_STEAM_EXTRACTION.md` §2 as missing from the Oct 2026 pull.
   Source: re-run ilspycmd over the WE install (from gap 2) or pull from
   wherever the decompile can be gotten; bank in `game-reverse-engineering`
   alongside the other 43 WE files.
4. **Fire Pro game files** (sprites, portraits, audio, move + text data,
   created-wrestler saves). Source: Steam app 564230 (Mars owns it —
   DepotDownloader on the Oracle VM); alternates (archive.org, modding
   communities, repacks) if Steam stalls. Fire Pro is 2D — no 3D models;
   the value is the move data, portraits, and the created-wrestler format.
5. **The 46-territory Atlas** (the claimed system that doesn't exist).
   Source: **already in hand** — `Atlas.cs` (1,418 lines) is downloaded in
   the lane workdir and banked in `game-reverse-engineering`
   (`teardown/wrestling-empire/decompiled/Assembly-CSharp/Atlas.cs`).
   Build the native territory model (owner/fans/like/dislike per
   territory, seize logic) + promotion-manager wiring + the `M_SEIZE_TERRITORY`
   mission completion check. No new pull needed.
6. **CPU Logic data — author the actual tables.** The engine exists; every
   row is empty. Source: the Fire Pro decompile (gap 1) for the real
   percentage tables + the Steam Workshop (Fire Pro edit-sharing community)
   for real wrestler logic profiles; adapt to Bannon move ids. At minimum
   author one default logic asset per archetype so `DecideMove()` stops
   returning `None`.
7. **Wire the orphans into the game.** Nothing calls `GenerateSeasonSchedule`,
   `DecideNextAction`, `LoadBaseMesh`, or `CraftMove`. Next: a GameMode or
   world subsystem that spawns the promotion manager and advances the
   season; an AI controller that feeds `UBannonAIBrain` a situation each
   tick; the fighter character resolving its base mesh at spawn; a
   creation-screen flow that reaches `CraftMove`. Until then the four
   systems are libraries with no program.
8. **Finish `BookMatch`** — it currently only logs. It should place the
   match on a card segment and enforce the main-event gate it claims to
   use. Source: none needed — pure code, `canMainEvent()` already exists.
9. **WazaCraft playback + parts catalog + UI.** No part has been authored,
   no crafted move can be performed, no UI exists. Source for parts:
   Bannon's own move library (175 moves on `wwe2k-wireup`) as the base-move
   pool; Fire Pro Move Craft docs/decompile (`Dialog_MoveList_Craft.cs`,
   `FormDataMan_Craft.cs`, in the gap-1 re-pull) for the part taxonomy.
10. **Lyra Experiences + CommonUI screens** (Career/Booker/Universe/
    Tournament/Exhibition, Calendar/Card/Finances/Titles/News/Meeting/
    Database/Charts). Specs exist in `docs/LYRA_EXPERIENCES_MDICKIE.md`;
    zero Lyra code exists. This is the largest build item and depends on
    the Lyra shell landing first.
11. **Correct the stale `unity_extract.py` warning** in
    `docs/MDICKIE_QUEUE.md` (line 26) and `docs/MDICKIE_UE_MAP.md` §6.4 —
    the tool is real and has been since July 2026. One-line doc fix; stops
    the next lane from re-doing a restore that isn't needed. Also fix the
    wrong Fire Pro path in §6.3 (`fire-pro-wrestling-world` →
    `firepro`).
12. **WE Modding Guide (Creator) + Manual PDFs** — the two WE docs in the 95
    failed files. Source: already banked in `game-reverse-engineering`
    (`teardown/wrestling-empire/docs/`); pull with gap 1. Needed for the
    BepInEx/WECCL/save-format work in the extraction doc §3.

## Bottom line

PR #103 delivered **real, tested, well-documented engine code** — the world
math, the CPU Logic machinery, the promotion manager's state and season
generation, the WazaCraft validator, and the attire-base resolver are all
genuinely implemented and the native half provably passes its tests. What it
did **not** deliver is the part Mars flagged: the actual game files and the
data. There are no WE/Fire Pro files in the repo, no base meshes, no CPU
Logic tables, no Atlas, no Lyra code, and nothing in the game calls any of
the four new systems. The honest label for PR #103 is **engine without
data, systems without callers** — a solid foundation that now needs the
pulls (gaps 1–4) and the wiring (gaps 6–10) to become playable.
