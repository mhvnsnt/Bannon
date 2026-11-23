# Batch A1 — Tier 0 bf02 decodes: ready-to-run sheet (VM)

- **Date prepared:** 2026-11-22. Handoff: `docs/HANDOFF_2K26_100_PERCENT.md` §4/A1 (PR #376, branch `muse/2k26-100-percent-handoff`).
- **Status:** ready to execute on the VM. **Cannot run in this workspace** — inputs and walker lib are on the Oracle VM (verified 2026-11-22).

## Verified on main (head `eb352e4`, 2026-11-22)

| Tool | Path | SHA |
|---|---|---|
| Walker | `tools/2k26-pull-tiers/jsfb-walk.js` | `d5c50122` |
| Summariser | `tools/2k26-pull-tiers/summarize.js` | `53edf891` |
| Analyser | `tools/2k26-pull-tiers/analyze-tier0.js` | `441b2261` |

- Walker lib path (hard-coded in `jsfb-walk.js` line 10): `/home/hatch/workspace/bannon-2k26-clip-link/aurora/animation-toolchain-src/animation-toolchain/animation/tools/jsfb-append-lib`. If that path is stale on the VM, point the `require` at the VM's actual clip-link workdir and record the path in the PR — do not hand-edit walker output.
- Analyser input dir (hard-coded): `/home/hatch/workspace/bannon-2k26-boltin/pull-tiers/decoded/`. It also reads `/home/hatch/workspace/bannon-2k26-movesets/out/profile_charids.json`. Both are VM workdir paths; neither exists in this workspace (checked 2026-11-22).

## Inputs (all already extracted, bf02, ~1.1 MB total)

VM path base: `/data/2k/extracted/2k26-subsets/bakedfile02/`

| File | Size | Unlocks |
|---|---|---|
| `Universe/DataTables/UniverseData.jsfb` | 238,456 B | Universe data values |
| `Entrances/EntranceListData.jsfb` | 375,016 B | Entrance assignments |
| `Entrances/SuperStarTronSetup.jsfb` | 19,092 B | Titantron setup per superstar |
| `Entrances/VictoryListData.jsfb` | 30,736 B | Victory assignments |
| `MatchCreator/MatchCreatorTables.jsfb` | 73,280 B | Per-type rule VALUES |
| `Stable/TeamsTable.jsfb` | 14,608 B | Stables / tag teams |
| `Roster/CharProfileTable.jsfb` | check bf02 listing at pull time | Character profiles |
| `GMMode/stars.jsfb` + `GMMode/DCGs/` | 59 KB + | MyGM stars / DCG phrases |

## Exact run (VM)

1. Check VM disk first (bf03 was disk-gated at 5.0 GB free before; Tier 0 inputs are ~1.1 MB, outputs are compact JSONs — disk is not expected to block, but check anyway).
2. In the Bannon checkout, branch from `muse/web-upgrade`:
   `git checkout -b muse/tier0-bf02-decodes muse/web-upgrade`
3. CHECKPOINT.md first (update it in the same PR when the state changes).
4. Run the walker, one run per file:
   `node tools/2k26-pull-tiers/jsfb-walk.js <file.jsfb> <out.json>`
   Same walker that decoded 408 Island files (PR #197).
5. Summarise each output: `node tools/2k26-pull-tiers/summarize.js <out.json>` and `node tools/2k26-pull-tiers/analyze-tier0.js` (joins against profile charIds, titantron map, 80 motions, moveset library — every semantic label must be earned by a cross-file join or a value-distribution check, with the hit rate stated, per `docs/2K26-PULL-TIERS.md`).
6. Land as compact JSONs next to the `assets/data/godwithin/island/` pattern (same compact-table convention: 408 Island `.jsfb` → 637 KB compact tables). Do not land raw walker output.
7. Branch → PR vs `muse/web-upgrade`, Mars review where required. PR body must list per-file: ident, bytes, record count, join hit rates, and which system each file unblocks.
8. Verification per file: decode proof → registry proof → brick proof (`test_show_logic.cjs` 48 checks must stay green) → live-match proof → `phone_play`.

## If a file is not in bf02 after all

Record its actual CAK and move it to Batch A1B — do not invent its location. `CreateShow/` + `GMMode/` + `Arena/` under `bakedfile02` were catalogued-empty; if a Tier 0 file lives in bf01/bf03 it needs the subset pull, not a full CAK.

## A1 exit score

Universe 1 → 2 (values in), Match types 1 → 2 (rule values in), Stables 0 → 2, Entrances registry → wired, MyGM 1 → 2 (stars/DCGs in). Up to **+5 systems at score 2** — only after the values are wired into the bricks and playable. Decoding alone does not score 2.

## After A1

- **A2:** merge #369 (steps) → #352 (150 clips) → #356 (bf02+bf50 CAKs), Mars review, #369 first.
- **A3:** the append — run `tools/bricks-2k26/append_bricks.py` + `append_bricks_modes.py` + `append_bricks_creation.py`, deploy-tree check in BOTH `build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs`, fresh `phone_play` census, save `report.json`. First batch that moves live % off 0%.
- **A4:** show-creator merge + 7 weekly shows (Book 5 verbatim names).
