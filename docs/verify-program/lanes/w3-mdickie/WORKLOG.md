# WORKLOG — Lane W3 (MDickie completion), 2026-11-19

Phase-2 lane W3 for the Bannon verify-and-complete program. Workdir:
`~/workspace/bannon-verify-and-complete/lanes/w3-mdickie/` — `bannon/` is a
git worktree on branch `muse/w3-mdickie` (base `origin/main` @ `e3f2d4b`);
`gre/` is a blob:none sparse clone of game-reverse-engineering (read-only
source). Full report: `W3_MDICKIE.md` in this directory.

## Tools + settings

- Native verification: cmake 3.28.3 / g++ 13.3.0, `ctest` in a scratch build
  dir (`/tmp/bannon-build`). Final run: 20/20 pass.
- Generators (both validate before they write): `tools/cpu_logic/
  gen_cpu_logic_tables.py`, `tools/wazacraft/gen_wazacraft_catalog.py`
  (run from the repo root with python3).
- PDF extraction: `pdftotext -layout` on the banked WE docs.
- Secrets scan: gitleaks 8.21.2 before every push.
- No UE compilation anywhere in this lane (no toolchain in the sandbox) —
  all UE work is structural, labelled STRUCTURAL ONLY in each file.

## What was done, in order

1. **Git setup.** Direct blob:none clone of Bannon stalled; fetched
   `origin/main` in the existing shallow clone
   (`~/workspace/grok-declined-items/Bannon`) and cut worktree `bannon/` on
   `muse/w3-mdickie` @ `e3f2d4b`. The worktree inherited a sparse checkout
   (1,739/9,597 files); ran `sparse-checkout disable && git checkout .` to
   materialise the full tree, verified 9,597 files + 0 missing before any
   commit. Killed the stale checkout session once the tree verified (it was
   a clobber risk to the edits).
2. **Atlas research.** Read `Atlas.cs` (1,418 lines) + the `World.cs` fan
   formula from the banked decompile; parsed the adjacency function into
   `atlas_adj.json` in this workdir (203 directed links, 3 asymmetric pairs).
3. **Atlas (native).** `native/include/bannon_atlas.h` + `test_atlas.cpp`
   (35 checks, all pass). Seize rule first written Bannon-original (fans
   bar), then corrected to the Manual's rule (attendance-record bar + war
   seize) after reading the Manual — see step 9.
4. **Fire Pro cross-check.** Pulled the decompile via blob:none clone into
   `gre/` (1,669 files in `teardown/firepro/decompiled/Assembly-CSharp` +
   data CSVs). Read `AIParam.cs`, all 17 `AIOpt_*` enums, `PlayerController_AI.cs`
   (tier systems, priority chains, trait formulas), `Cpu_Fight.cs`
   (correction: it's the Promoter simulator, not the in-ring AI),
   `Dialog_CpuLogic.cs` (28-entry editor), `StaminaTable_22572.csv` /
   `COMLevel_21661.csv` (tier thresholds, touch params), `SkillData_Craft` +
   `WrestlerAnmData_Craft` (Move Craft part taxonomy). Rewrote
   `bannon_cpu_logic.h` + `test_cpu_logic.cpp` to the decompile's numbers.
5. **CPU Logic tables.** `tools/cpu_logic/gen_cpu_logic_tables.py` (base
   template + per-archetype overrides, validates sums + slot ids against
   `DT_BannonMovesetSlots_2K.json`) → `bannon_cpu_logic_tables.h` (8
   archetypes × 34 rows) + `assets/data/cpu_logic/*.json` +
   `test_cpu_logic_tables.cpp` (4,248 checks). Added `test_atlas` +
   `test_cpu_logic_tables` to `native/CMakeLists.txt` (18→20 tests).
6. **UE CPU Logic wrapper.** Rewrote `BannonCpuLogic.h/.cpp` (Fatal tier,
   ukemi triple, LotOption lottery, chain semantics, `LoadArchetypeDefaults`)
   + `BannonAIBrain.h/.cpp` (`bLastMoveHit`, real desperation flags,
   `InitCpuLogic`).
7. **Promotion manager.** Real `BookMatch` (`BookMatchOnCard` + wrapper),
   Atlas state + `InitializeAtlas` + `TerritoryShare` + seize/war/note
   functions + mission 38/39 checks + `AdvanceWeek`; `TerritoryID` on show
   cards; `AtlasSeed`.
8. **Orphan wiring.** GameMode spawns the manager + starts the season;
   `ABannonFighterAIController` (new, BannonCore) derives situations and
   feeds the brain; fighter character resolves its base mesh at spawn
   (+ `CharacterID`/`Archetype`/`bIsFemale`); WazaCraft screen flow (new
   UUserWidget, UMG added to `BannonEngine.Build.cs`).
9. **WE docs.** Extracted `Manual.pdf` (2,288 lines) + both modding guides
   with pdftotext; wrote `docs/WE_MODDING_SAVE_FORMAT.md`. The Manual's
   Territories/Invasions sections corrected the seize rule (record bar +
   war path) — updated `bannon_atlas.h`, `test_atlas.cpp`, and the
   promotion manager to match, re-ran ctest (20/20).
10. **WazaCraft.** Extended `FMoveCraftPart` (states, impact, damage share,
    source move); `InitValidMoveCategories` (7 position groups);
    `tools/wazacraft/gen_wazacraft_catalog.py` → 44-part catalog +
    3 example moves (`BannonWazaCraftPartCatalog`, generated .cpp) +
    `assets/data/wazacraft/parts_catalog.json`; `UBannonCraftedMovePlayer`
    component; `UBannonWazaCraftScreen` widget.
11. **Map doc.** `docs/MDICKIE_UE_MAP.md` §1 (Atlas + BookMatch), §2 (full
    cross-check result), §3 (WazaCraft playback/catalog/screen), §8 (W3
    summary). §6.3/§6.4 untouched (Lane W1's).
12. **Commits + PRs.** Two stacked branches (see W3_MDICKIE.md for numbers):
    `muse/w3-mdickie` (native + data) → PR; `muse/w3-mdickie-ue` (UE +
    docs) → PR. No merges (Mars reviews first). Deletion check before each
    commit (zero unintended deletions); gitleaks clean before each push.

## Open items / follow-ups (for the lane report)

- First real UE compile (Oracle VM candidate) — all UE work structural-only.
- Per-wrestler CPU Logic profiles from the Steam Workshop.
- WazaCraft Blueprint layout (WBP_WazaCraft) + montages for catalog parts.
- Un-pulled WE match-engine files for the final seize-rule re-check.
- Manual follow-ups not modelled: territory fan decay, territory-count
  weekly expenses.
