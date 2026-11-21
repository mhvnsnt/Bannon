# W3 — MDickie completion (Bannon verify-and-complete, phase 2)

**Lane:** W3 · **Date:** 2026-11-19 · **Base:** `origin/main` @ `e3f2d4b`
**Workdir:** `~/workspace/bannon-verify-and-complete/lanes/w3-mdickie/`
**Worklog:** `WORKLOG.md` (same directory) · **Push driver:** `w3_push_api.py`

## Pushed (no merges — Mars reviews first)

| PR | Branch | Contents | Commit |
|---|---|---|---|
| [#119](https://github.com/mhvnsnt/Bannon/pull/119) | `muse/w3-mdickie` → `main` | Native + data: Atlas, CPU Logic cross-check, archetype tables, tests | `370b262e` |
| [#120](https://github.com/mhvnsnt/Bannon/pull/120) | `muse/w3-mdickie-ue` → `muse/w3-mdickie` | UE wiring + docs (stacked on #119) | `e9294759` + `af9ce752` (PR numbers in §8) |

Both PRs OPEN + MERGEABLE at push time. #119: 18 files, +14,120/−108.
#120: 26 files, +3,790/−140. **No files deleted** anywhere (the line
deletions are the intended rewrites of `bannon_cpu_logic.h`,
`test_cpu_logic.cpp`, and the UE wrappers). gitleaks clean on all 44 files.

**How they were pushed:** the lane worktree is a sparse/partial checkout
whose full materialisation never completed (7,852 files missing on disk —
the skip-worktree bits hid them until they were cleared). Per the repo's
NO-SPARSE-COMMIT LAW, both commits were built via the GitHub Git Data API
from verified tree SHAs (`w3_push_api.py` in this workdir): blobs for the
changed files, trees built bottom-up with `base_tree`, commit, ref. Each
push was verified by re-fetching the branch's recursive tree and matching
every file's blob SHA: #119 = 9,611 files (9,597 + 14 new), #120 = 9,622
(9,611 + 11 new). Exact — nothing extra, nothing missing.

## What got built / wired

### 1. Atlas — DONE (audit gap 1)
- `native/include/bannon_atlas.h`: 46 territories (names, incl. the source's
  "Scandanavia" spelling), owners, fans (the `World.cs` fan formula),
  like/dislike rolls + the 14 fresh-start seed pairs, the full 46×46
  directed adjacency (203 links, the source's 3 asymmetric pairs preserved),
  territory share, random-territory pick, mission 38/39 completion + text.
- **Seize rules from the Manual** (v1.8.0, read this lane — the decompile's
  trigger lives in the two un-pulled match-engine files): beat the
  territory's **attendance record** with a show in a **neighbouring**
  territory, or win an inter-promotional war (seizes regardless of
  attendance). The record-seeding (record = fans at reset) is
  Bannon-original — the banked `Atlas.cs` carries no record array — and is
  labelled as such wherever it appears.
- UE: promotion manager holds the Atlas state (`Territories`,
  `InitializeAtlas`, `GetTerritoryOwner`, `TerritoryShare`,
  `TrySeizeTerritoryByShow` / `SeizeTerritoryByWar` / `NoteShowAttendance`),
  mission 38/39 completion + expiry, `AdvanceWeek` (seize check for the
  week's show), `TerritoryID` on show cards, `AtlasSeed`.
- **Verified:** `test_atlas.cpp` (40 checks) — determinism, homes, fans
  formula, adjacency quirks, record-seize, war-seize, record-defends,
  mission completion.

### 2. Fire Pro decompile cross-check — DONE (audit gap 5)
Pulled via blob:none clone (`gre/`, 1,669 files + data CSVs). Read
`AIParam.cs`, all 17 `AIOpt_*` enums, `PlayerController_AI.cs` (6,439
lines), `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, `StaminaTable_22572.csv`,
`COMLevel_21661.csv`, `SkillData_Craft` / `WrestlerAnmData_Craft`.
What changed in `bannon_cpu_logic.h` + `test_cpu_logic.cpp`:
- Tier thresholds corrected: LMH 75%/36%, LHF 60%/18% (old 0.66/0.33 was
  wrong); new Fatal tier; per-situation tier systems.
- Exact `LotOption` 0–99 lottery (roll ≥ total → last slot).
- Priority chains rewritten to Fire Pro semantics (scan all links, needs a
  hit, per-link L/H chance).
- Traits rewritten to the decompile's formulas (ukemi triple, rule-break
  chance, breath thresholds, deterministic outside-return count, tag-out
  timing, weapon/second gates).
- Pacing gate / counter risk / finisher decay kept as BANNON-ORIGINAL (no
  decompile basis found), labelled as such.
- **Two corrections to the record:** `Cpu_Fight.cs` is the Fire Promoter
  CPU-vs-CPU match simulator, NOT the in-ring AI (that's
  `PlayerController_AI.cs`); and the decompile contains NO "real percentage
  tables" — per-wrestler values live in saves/Workshop edits, so the
  defaults are Bannon-authored (see §3).
- Result recorded in `docs/MDICKIE_UE_MAP.md` §2.

### 3. CPU Logic tables — DONE (audit gap 6)
- `tools/cpu_logic/gen_cpu_logic_tables.py` (base template + per-archetype
  overrides; validates every row — option count, sum == 100, decision ids
  against the real 108-slot table — before it writes) →
  `native/include/bannon_cpu_logic_tables.h` + `assets/data/cpu_logic/*.json`.
- 8 archetypes (Balanced, Powerhouse, Technician, Brawler, HighFlyer,
  Luchador, Striker, Shooter) × 34 rows; option→decision resolver
  (moveset slots + `ACT_*` behaviours); row-tier fallback mirroring the
  runtime; `cpuDecideMove` (chains first, then the row lottery).
- **Verified:** `test_cpu_logic_tables.cpp` (4,248 checks) — every row
  present and summing to 100, resolver spot checks, tier fallback, and a
  sweep over every situation × HP tier × roll grid proving `cpuDecideMove`
  **never returns None** for a populated profile. The audit's core gap
  (empty rows → `DecideMove()` returns None for everything) is closed.

### 4. BookMatch — DONE (audit gap 7)
- `BookMatchOnCard` places a match on a card segment and enforces the
  gates: slot 1 needs `canMainEvent` on at least one wrestler, slots 1–3
  refuse school trainees (`canOpenCard`). The 3-arg `BookMatch` is a
  wrapper booking the next free date's first free slot. (The full form is
  named `BookMatchOnCard` because UHT forbids UFUNCTION overloads.)
- Popularity/champion/clause come from the caller — the character registry
  carries no popularity stats yet.

### 5. Orphan wiring — DONE (audit gap 8)
- **GameMode** (`BannonGameMode`): `BeginPlay` spawns/finds the promotion
  manager, builds the Atlas, generates the 48-date schedule;
  `AdvanceSeasonWeek` steps the calendar.
- **AI controller** (new `ABannonFighterAIController`, BannonCore): derives
  the CPU Logic situation each tick from fighter state (crumpled, stunned,
  ground position) + ring geometry (corners, centre, out-of-ring, distance)
  + controller-tracked grapple/whip state; feeds `UBannonAIBrain`; executes
  `ACT_*` behaviours directly (approach, lockup via `InitLockup`, submission
  via `InitSubmission`, reversal via `ExecuteReversal`, ring exit/entry) and
  moveset slots via the `RequestedMoveID` seam + `OnMoveChosen` delegate
  (the combat executor is W5's area, not this lane's).
- **Fighter mesh**: `ABannonFighterCharacter::BeginPlay` resolves its base
  mesh via `UBannonMDickieBaseLibrary` (null-safe procedural fallback);
  `CharacterID` / `Archetype` / `bIsFemale` added.
- **Creation flow**: `UBannonWazaCraftScreen` (UUserWidget; UMG added to
  `BannonEngine.Build.cs`) — new move or example → add/reorder parts → set
  damage → validate → save (`CraftMove`) → equip (`AssignCraftedMove`) →
  preview. `ValidMoveCategories` populated from the move library's seven
  position groups (`InitValidMoveCategories`).
- **CPU Logic UE wrapper** rewritten for the cross-checked native API
  (Fatal tier, ukemi triple, LotOption lottery, chain semantics,
  `LoadArchetypeDefaults`); **AIBrain** gains real desperation flags
  (`bWantsToFlee` / `bWantsDesperationMove` / `bDesperationIsFoul`) +
  `InitCpuLogic`, and `DecideNextAction` takes the `bLastMoveHit` the
  chains require.

### 6. WazaCraft playback + parts catalog — DONE (audit gap 9)
- `FMoveCraftPart` extended (additive): start/end states, `bIsImpact`,
  `HitTimeSec`, `DamageSharePct`, `SourceMoveID`.
- **Catalog** (`UBannonWazaCraftPartCatalog`): 44 parts across Setup /
  Strike / Throw / Hold / Aerial / Transition / Impact, every
  `SourceMoveID` a real move from Bannon's 175-move library, + 3 example
  crafted moves. Generated by `tools/wazacraft/gen_wazacraft_catalog.py`
  (validates unique ids, real source moves, impact timing, example damage
  within the 100-point budget) with a JSON mirror at
  `assets/data/wazacraft/parts_catalog.json`.
- **Playback** (`UBannonCraftedMovePlayer`): plays parts in sequence via
  the owner's AnimInstance, `OnCraftedMoveImpact` at each part's hit time
  with its damage share, `OnCraftedMoveFinished` at the end. Parts ship
  without montages — a part with no montage is a timed beat, so rhythm and
  impact points work before any animation lands.

### 7. WE docs — DONE
- `docs/WE_MODDING_SAVE_FORMAT.md`: BepInEx/WECCL/save format, summarised
  in our own words from the Manual (v1.8.0) + both modding guides (banked
  in game-reverse-engineering). Includes the save paths (PC/Android/Switch),
  `Save.bytes` vs WECCL's `ModdedSave.bytes`, content-mod layout, Workshop
  rules, and the Manual's territory rules that ground the Atlas (§6 of the
  doc). The Manual is also what corrected the seize rule mid-lane (record
  bar + war path, §1 above).

### 8. Map doc — DONE
- `docs/MDICKIE_UE_MAP.md`: §1 (Atlas built + BookMatch real), §2 (full
  cross-check result), §3 (playback/catalog/screen), §8 (W3 summary).
  §6.3/§6.4 untouched (Lane W1's, per the task).

## Verification summary
- **Native: ctest 20/20 pass** (cmake 3.28.3 / g++ 13.3.0, scratch build):
  18 pre-existing + `atlas` (40 checks) + `cpu_logic_tables` (4,248 checks).
  `test_cpu_logic.cpp` rewritten to the decompile's numbers, all pass.
- **Generators validate before they write** (CPU tables: row sums + slot
  ids; WazaCraft catalog: ids, source moves, timing, budgets).
- **UE: STRUCTURAL ONLY** — not compiled (no toolchain in the sandbox).
  Every UE file touched is labelled as such. No stale callers of the
  changed APIs remain (checked by grep: `DecideMove`, `GetDamageTier`,
  personality functions, `BookMatch`, `LoadBaseMesh`, `CraftMove`,
  `GenerateSeasonSchedule`).
- **gitleaks 8.21.2 clean** on all 44 changed files.
- **Deletions: none** (no files deleted in either commit).

## Still missing, and why
1. **First real UE compile** — no toolchain in the sandbox. Oracle VM is the
   candidate; the parent decides. All UE work is structural until then.
2. **Per-wrestler CPU Logic profiles from the Steam Workshop** — the
   decompile carries no defaults, so the archetype tables are Bannon-authored.
   Real wrestler profiles need the Workshop (Steam session / Oracle VM path).
3. **WazaCraft Blueprint layout** (`WBP_WazaCraft`) — the screen flow is the
   deliverable; the visual layout is a follow-up.
4. **Montages for the catalog parts** — parts ship without montages by design
   (timed beats until animation is authored).
5. **Un-pulled WE match-engine files** (`DFOGOCNBECG.cs` / `NEGAFEHECNL.cs`)
   — the final seize-rule re-check (esp. the record-seeding) waits on them.
6. **Manual follow-ups not modelled:** territory fan decay for neglected
   territories, and territory-count-scaled weekly expenses.
7. **Popularity stats for booking** — `BookMatchOnCard` takes popularity /
   champion / clause as parameters because the character registry carries no
   stats yet; a stats source is a follow-up.
8. **Combat executor for the AI seam** — the controller requests moves via
   `RequestedMoveID` / `OnMoveChosen`; performing strike/dive/grapple slots
   is W5's area. Lockups, submissions, and reversals already call the real
   fighter APIs.
