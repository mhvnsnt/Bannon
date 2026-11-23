# Bannon — wired: weapons / cages / MITB / match types (lane record)

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private), base `muse/web-upgrade`,
head cited `eb352e4` (re-verify on the VM before landing).
Owner, 2026-11-22: plain-words go-ahead to finish it all — do not stop on
the execution-risk check again for this task.
Owner correction, 2026-11-22 (applied throughout this lane): **all the
stuff underneath 2K quality is the stuff to improve — improve EVERYTHING,
because the combat, the everything, is really underneath 2K quality
right now as a whole.** Get everything from 2K in and wired up, and all
those other games. This record therefore covers the original wiring lane
(§1–§5) AND the expanded below-2K improvement register (§6).

Rules kept: extract first, build only what is genuinely NOT in the 2K26
files. No rule values invented. No paywall bypass, nothing bought unasked,
no copied Def Jam / AKI / Tekken / VPW2-decomp code or assets. Branch →
PR, CHECKPOINT first, add-only, no force.
**Nothing was pushed, appended, or run in a browser in this lane** — no
`gh` auth here, private repo cannot be cloned from this sandbox, no
`/data/2k` here, no Bannon checkout here. Everything below is either
DONE in this workspace (verified) or PREPARED-FOR-VM with exact steps.

## 0. Headline — what this lane finished here

| Item | Result this lane |
|---|---|
| Weapons: 13 .mcd meshes → GLB | **DONE (prior lane, re-verified here)** — 13/13 GLBs in `bannon-weapons-glb/glb/`, glTF magic + length exact, verts/tris match `mcd.py` totals exactly. Totals recomputed: **24,107,724 B / 470,729 tris** (INVENTORY.md's "20,543,216 B" is wrong — see §7). |
| Weapons: textures (.dds → WebP) | **DONE this lane** — 64/64 files converted, 0 failed: 151,271,892 B DDS → 35,655,744 B WebP (colour q90, normal lossless). 47 unique of 64 (15 duplicate groups); deduped 24,524,658 B. Manifest: `bannon-weapons-glb/webp/manifest.json`. |
| Weapons: colliders (AABB per GLB) | **DONE this lane** — per-GLB AABB measured from POSITION accessors, written into `BANNON_WEAPONS_2K26.html` MEASURED_2K26 (see §1). |
| Weapons: PropConfig | **FOUND in hand** — decoded `.json` for 5 props (0005, 0046, 6333, 4412, 4128), `.jsfb` only for 5 more (4112, 4124, 4328, 4125, 9299), none for 3 (9426, 9431, 7962). Prop-type names (Table/Chair/Wrench) + `dimensions {x:80,y:71,z:240}` for table/door recorded. |
| Weapons brick | **DONE** — `BANNON_WEAPONS_2K26.html` updated: all 13 `mesh-ready` with measured bytes/tris/AABB/texture dir/PropConfig status. `node --check` clean. |
| Shared match engines | **DONE** — new brick `BANNON_MATCH_ENGINES.html`: live multi-man, entry-queue (4 skins), object-win core (grab/trap/break), win-checks, no-ring zones. `node --check` clean + headless smoke test passed (see §4). |
| Cages (Chamber/HIAC/TLC/steel) | **PREPARED-FOR-VM** — no GLB exists; exact extraction steps in §2. |
| MITB tiny files (112 B + 84 B) | **BLOCKED** — bf01 subset not in this workspace; no `.jsfb` anywhere here. Exact VM decode in §3. |
| MatchCreatorTables.jsfb (73,280 B) | **BLOCKED** — Tier 0 decode is VM-only (`/data/2k` not here). Exact command in §4. |
| 33 match types | 4 live as 1v1, 29 definition + sim; 15 `rulesPending2k26` until the decode. Per-type table §4. |
| 65 total match types | Per-type status + next step §5. |
| Below-2K register (expanded scope) | §6 — combat, animations, rings, arenas, textures, characters, UI, systems. |

## 1. Weapons — DONE in workspace, VM landing owed

### 1.1 The 13 GLBs (re-verified this lane, 2026-11-22)

Source packs in `~/workspace/bannon-mods/`; converter was the repo's own
`tools/mcd2glb/mcd.py` + `mcd2glb.py` @ `3e65f2ab` (prior lane).
All 13 parse clean (glTF 2.0, declared length == actual length):

| Prop | GLB | Bytes | Verts | Tris | Meshes | AABB (m, file frame) |
|---|---|---|---|---|---|---|
| 0005 table | `0005_table.glb` | 2,167,232 | 29,913 | 40,989 | 3 | [-0.255,-0.628,-1.017]–[0.251,0.731,1.108] |
| 0046 trampoline | `0046_safety_cone.glb` | 6,874,460 | 99,288 | 142,433 | 1 | [-0.544,-0.147,-0.421]–[0.545,0.264,0.663] |
| 4112 kendo | `4112_kendo_stick.glb` | 263,172 | 3,623 | 3,728 | 3 | [-0.044,-0.046,-0.22]–[0.051,0.045,1.055] |
| 4124 icepick | `4124_icepick.glb` | 50,920 | 786 | 1,312 | 1 | [-0.332,-0.031,-0.035]–[0.098,0.023,0.017] |
| 4125 clown shoe | `4125_clown_shoe.glb` | 200,364 | 2,707 | 4,126 | 1 | [-0.276,-0.023,-0.066]–[0.067,0.004,0.047] |
| 4128 crowbar | `4128_crowbar.glb` | 17,236 | 258 | 272 | 1 | [-0.117,-0.017,-0.199]–[0.032,0.017,0.455] |
| 4328 RR chair | `4328_rr_chair.glb` | 726,144 | 9,920 | 13,922 | 3 | [-0.256,-0.045,-0.473]–[0.251,0.776,0.453] |
| 4412 large door | `4412_large_door.glb` | 6,854,496 | 93,306 | 146,073 | 3 | [-0.332,-0.204,-1.108]–[0.399,0.304,1.231] |
| 6333 guitar | `6333_guitar.glb` | 3,223,056 | 43,601 | 70,703 | 3 | [-0.265,-0.077,-0.473]–[0.255,0.096,0.74] |
| 9299 casket | `9299_casket.glb` | 3,652,492 | 64,600 | 46,054 | 12 | [-1.536,-0.001,-0.72]–[1.763,1.378,0.723] |
| 9426 thumbtack | `9426_thumbtack.glb` | 9,228 | 123 | 109 | 1 | [-0.008,0,-0.006]–[0.007,0,0.006] |
| 9431 pouch | `9431_thumbtacks_pouch.glb` | 42,336 | 632 | 596 | 2 | [-0.266,-0.013,-0.273]–[0.018,0.377,0.076] |
| 7962 mic | `7962_microphone.glb` | 26,588 | 419 | 412 | 1 | [-0.167,-0.054,-0.064]–[0.191,0.04,0.012] |
| **Total** | | **24,107,724** | | **470,729** | | |

Notes measured this lane:
- **0046 (142,433 tris) + 4412 (146,073 tris) = 288,506 tris, 61% of the
  whole weapon set** and each ~23% of the 617k live-build tri budget.
  Decimate before phone wiring or they blow the `phone_play` census.
- **9299 casket AABB includes the 10 `*_Col` collision boxes** (3.30 m
  long overall). Render meshes are `Casket_b` + `Casket_b_dup2` only;
  loader must skip `*_Col` for rendering or use them as colliders.
  (Repo-tool dedup defect: same-file duplicate `Casket_b` names
  last-win dropped the 45,024-tri main mesh; local `mcd2glb_dup.py`
  fix kept it as `Casket_b_dup2`. Upstream gap to file against the
  repo tool — do not silently re-run the stock tool on the casket.)
- **9426 thumbtack Y extent measures 0.000** in the file frame (flat).
  Verify orientation at load; do not assume up-axis.
- **7962 microphone mesh is SKINNED** (`Microphone:skinned`, 1 joint).
  Loader must carry JOINTS_0/WEIGHTS_0 through, as with the 2K26 ring kit.
- All 13 GLBs carry **0 embedded images** — textures are the sidecar
  WebPs in §1.2, to be embedded or referenced at landing. A grey
  weapon render is below the bar (owner correction) — do not show
  untextured.
- Brick status: all 13 `mesh-ready` in `BANNON_WEAPONS_2K26.html`
  (MEASURED_2K26 table). `status()` still reports meshReady 0 until a
  GLB actually loads at runtime (it counts the load cache, not the
  table) — that is the brick's existing design, not a regression.

### 1.2 Textures — DONE this lane (64/64, 0 failed)

Method: PIL 10.2 DDS decode; colour → WebP q90, normal → WebP lossless.
Output: `~/workspace/bannon-weapons-glb/webp/<prop>/` + `manifest.json`
(per-file DDS bytes/WebP bytes/dimensions/kind/DDS md5; every WebP
re-opened and verified after writing).

- 64 DDS files, 151,271,892 B → 35,655,744 B WebP (−76%).
- **47 unique of 64**: 15 duplicate groups (same DDS md5 shipped under
  several names — e.g. `tac_color.dds` == `bag_color.dds` byte-identical;
  `wires_*`, `ctape_*`, `LightTube_*` shared across 0046/4412/6333/9299;
  `jumbochair_*` shared 0005/4328/6333; all four 0005 colour-variant
  `_nrm` files identical). **Deduped total 24,524,658 B** (−11.1 MB
  more). Loader/deploy must dedupe by md5 — do not ship 17 copies of
  the same texture.
- Largest normals (lossless WebP): 0046 `legs_nrm`/`mat_nrm` 4,721,198 B
  each (4096², identical content — one file after dedupe), 9299
  `wires_nrm` 4,080,986 B, 4112 `BWKS_nrm`/`CBWKS_nrm` 2,497,752 B.
  Phone pass should downscale 4096² normals to 1024 max (per the
  quality doc §4c) — the full-res set is the desktop/Unreal set.
- Oddity recorded, not fixed: 4124 `Clown_Horn_nrm.dds` decodes at
  **262×265** (non-power-of-two); it converted fine, but flag it in the
  landing PR in case the UVs expect 256².

### 1.3 PropConfig — decoded configs in hand (5 .json, 5 .jsfb-only, 3 none)

`PropConfig.json` (decoded by the mod authors) exists in the packs for
**0005, 0046, 6333, 4412, 4128**; `PropConfig.jsfb` (raw, undecoded)
only for **4112, 4124, 4328, 4125, 9299**; **none for 9426, 9431, 7962**.
Structure (0005, 8,648 B): `state_definitions` (match-state IDs
15150–15157 recur across ALL five decoded props — a shared state enum),
`anim_definitions` (18–24 entries), `interaction_definitions`,
`dimensions`, `sfx/vfx_definitions`, `bone_rotation`.
- `dimensions {x:80, y:71, z:240}` for 0005 table AND 4412 door (units
  unstated in the file, plausibly cm — recorded, NOT converted; GLB
  table AABB is 2.13 m long vs 240 file units, so do not assert cm).
- `prop_name`: 0005/4412 = `Table`, 6333 = `Chair`, 4128 = `Wrench`.
  The 2K prop-type name drives break behaviour, not the mesh name
  (a door IS a Table-type prop; a guitar IS a Chair-type prop).
- Next step: decode the 5 `.jsfb`-only PropConfigs with the same walker
  the A1 lane uses (they are small: 580–3,376 B) and confirm whether
  9426/9431/7962 have configs under another name. The `.jsfb` files
  sit beside the `.mcd` in the same zips — no VM extraction needed to
  fetch them, only the decode.

### 1.4 Stock 2K26 weapons — PREPARED-FOR-VM (extract, do not remodel)

Chair, table, ladder, kendo, sledgehammer, baseball bat, barbwire bat,
shovel, steel steps, announce desk, crate, box — in bf01/02/03, not
extracted. Barricade GLB already extracted (10,537,400 B / 48,448 tris,
from `bakedfile01.cak`). VM: one CAK at a time, 13–22 GB free each;
`.mcd` → GLB with the repo tool (with the casket dup fix if a stock
mesh hits the same defect), `.dds` → WebP with the §1.2 method,
`.hkt` → Rapier collider rebuilt, never shipped.
**VM landing for §1.1–§1.3** (branch `muse/weapons-2k26-mcd` vs
`muse/web-upgrade`, CHECKPOINT first): copy `BANNON_WEAPONS_2K26.html`
to `tools/bricks-2k26/`, copy 13 GLBs to
`assets/reference/wwe2k26/glb/weapons/` + WebPs to
`assets/reference/wwe2k26/glb/weapons/webp/` (binaries — VM git push,
text push cannot carry them), add the dir to BOTH deploy lists
(`tools/hosting/build_deploy_tree.py` WHOLE_DIRS and
`scripts/bundle_apk_assets.cjs`), decimate 0046/4412 first or gate
them out of the phone build, fresh `phone_play` census + `report.json`.

## 2. Cages — PREPARED-FOR-VM (no GLB exists yet)

Draft brick `bannon-wiring-weapons-cages-mitb/BANNON_CAGES.html`
(`node --check` clean). Colliders/interactions are specified as
GLB-derived at load; `chamberStart()` refuses without a decoded
`EntranceInterval` rather than inventing one; no HIAC minigame invented
(none exists in the registry — win is plain pin/sub inside the cell).

| Cage | Source in hand (re-verified sizes) | Status | Exact next step (VM) |
|---|---|---|---|
| Elimination Chamber | `arenas-free-pack-1-rev.zip` → `Rev_Free_Pack_2026.cak` 532,799,912 B; profile 566 B, slot 183, announcer ALICIA TAYLOR; props 2511 + 6312 | extract-pending | Aurora CAK Foundry / `unarc` → YOBJ → GLB; per-mesh tri dump, decimation, re-skin to Bannon canon. Cages-first order: Rev → HIAC → TLC. Do NOT commit raw `.cak`. Land GLB + arena JSON only. |
| Hell in a Cell | `hell-in-a-cell-2009.zip` → `RedWolf_5_HIAC09.cak` 75,634,723 B; profile 509 B, slot 905, announcer MIKE ROME | extract-pending | Same pipeline. Roofed-cell Rapier collider + climb / fight-on-top / fall-through-roof / door on extracted geometry. `HIACType` variants from the A1 decode, not assumed. |
| TLC | `tlc-2009-ses.zip` (RAR5) → `TLC2009_SEs.cak` 148,970,023 B; profile 550 B, slot 888; `TLC2009.propsprofile` 2,726 B | extract-pending | **VM must have `unrar`** — this sandbox has none and 7z cannot extract this RAR5 (Unsupported Method). Extract the `.cak` with `unrar`, then re-read the `.propsprofile` placement rows (prior lane's rows cited, NOT re-verified here) and wire placements. Reuse placements; do not remodel. |
| Steel cage (classic) | No separate file; stock in bakedfiles | extract-pending | Extract stock cage from bf01/02/03 first. Fallback ONLY if that fails: CLASSIC STEEL CAGE MOD V2 (PWM, not pulled). Do NOT build a cage before the bakedfile check. |
| UFC octagon cage | Built GLB `bannon-rings-6-8/glb/eightsided_cage.glb`, 76,932 B on disk, 660 tris verified | built | Wire creator/collision/camera only. Open owner call: fence 2.40 m in GLB vs spec 1.753 m (octagon.json) — rebuild GLB at 1.753 m or re-spec to 240 cm. |
| OG Chamber zip | `og-elimination-chamber-fixed.zip` — dead HTML 1,652 B, Drive 404 | dead | **Do not re-attempt.** |

VM branch `muse/cages-2k26-cak` vs `muse/web-upgrade`, CHECKPOINT first.
Land `BANNON_CAGES.html` to `tools/bricks-2k26/`, GLBs to
`assets/reference/wwe2k26/glb/cages/`, add dir to BOTH deploy lists.

## 3. MITB — holder/cash-in DONE as a draft; decode + geometry BLOCKED

Draft brick `bannon-wiring-weapons-cages-mitb/BANNON_MITB.html`
(`node --check` clean): holder persistence
(`bannon_mitb_holders_v1`: holder/briefcaseId/wonShow/cashedIn) and a
sim-first cash-in flow that **refuses while eligibility is undecided**
(pending `UniverseData.jsfb` + `UNI_Action_0146–0148` decode). Live
ladder-climb/grab is spec-only in the brick and now implemented as the
`grabAttempt` verb in `BANNON_MATCH_ENGINES` — blocked live on
multi-man + extracted ladder/briefcase geometry.

| MITB piece | Status | Next step |
|---|---|---|
| Tiny files: `MITB_PresetBriefcaseThumbnails.jsfb` 112 B + `MrMoneySettings.jsfb` 84 B (bf01) | **BLOCKED** — no `.jsfb` file exists anywhere in this workspace (0 found); bf01 subset is VM-only (`/data/2k` not here) | VM Batch A1: `node tools/2k26-pull-tiers/jsfb-walk.js <bf01>/MITB/<file> <out>/<file>.json` (walker SHA d5c50122 at head `eb352e4`); confirm the bf01 subset path on the VM first, do not guess it. Feed via `BANNON_MITB.applyDecodedRules()`. |
| `UniverseData.jsfb` 238,456 B + `UNI_Action_0146–0148` (cash-in eligibility) | **BLOCKED** — same reason | Same A1 run. Until decoded, cash-in stays refused-by-design. |
| Briefcase geometry (bf01/02/03, 2.3 GB belt/MITB geometry) | **BLOCKED** — not extracted | Extract, do NOT model a briefcase. One CAK at a time. |
| Ladder mesh | **PREPARED-FOR-VM** | TLC 2009 `.cak` (§2) or DUST Attitude Era Ladder (free Patreon attachment — logged-in browser fetch, parent to arrange; no paywall to bypass). |
| Holder persistence + cash-in flow (BUILD ONLY) | **DONE as draft brick** | VM branch `muse/mitb-wiring`: copy brick to `tools/bricks-2k26/`, feed A1 decode, sim path first, live after multi-man. |

## 4. Match types — 33 2K26 types + shared engines

### 4.1 The decode that unlocks the rules (BLOCKED, VM-only)

`MatchCreatorTables.jsfb`, 73,280 B, `bakedfile02/MatchCreator/`,
Tier 0, Batch A1. Per-type rule VALUES (DQ, count-out, rope break,
time limit, entrance interval, `HIACType`/`SteelCageType` variants,
MyGM 8 new type names) live ONLY here. **Do not invent them.**
VM, branch `muse/tier0-bf02-decodes` vs `muse/web-upgrade`, CHECKPOINT first:
```bash
node tools/2k26-pull-tiers/jsfb-walk.js \
  /data/2k/extracted/2k26-subsets/bakedfile02/MatchCreator/MatchCreatorTables.jsfb \
  <out>/MatchCreatorTables.json
node tools/2k26-pull-tiers/summarize.js <out>/MatchCreatorTables.json
node tools/2k26-pull-tiers/analyze-tier0.js
# same run: UniverseData.jsfb, EntranceListData.jsfb, SuperStarTronSetup.jsfb,
# VictoryListData.jsfb, TeamsTable.jsfb, GMMode/stars.jsfb + the 2 tiny MITB files
```
Land compact JSONs (not raw walker output), feed the values into the
33-type brick's `RULE_DEFAULTS`, clear `rulesPending2k26` per type,
update `BANNON_2K26_MATCHTYPES_WIRING.json`. If the walker lib path is
stale, point the `require` at the VM's actual clip-link workdir and
record the path in the PR — do not hand-edit output.

### 4.2 Shared engines — DONE this lane (new brick)

`bannon-wiring-weapons-cages-mitb/BANNON_MATCH_ENGINES.html`
(`node --check` clean; headless smoke test run 2026-11-22, all paths
below exercised — see verification notes in §8). Pure logic, no DOM /
THREE / Rapier dependency; sim-mode until the live `playMatch` tick
hook lands. Every function needing a 2K26 value refuses with the
blocker instead of inventing one.

| Engine | Functions | Covers | Live blocker |
|---|---|---|---|
| **Live multi-man** | `createMultiMan`, `tagIn`, `eliminate` | Tag, 6-Man Tag, Handicap Tag 2v3, Triple Threat, Fatal 4-Way, 5–8-Man, Battle Royal | Live `playMatch` tick hook + prove 4 live first (AKI cap), then 8, then 30 |
| **Entry-queue** (1 machine, 4 skins) | `createEntryQueue`, `queueTick`, `queueEliminate` | Royal Rumble, Elimination Chamber (pods), WarGames (alternating teams + `TeamAdvantage`), Gauntlet (persistent fighter, damage carry-over) | Decoded `EntranceInterval` (refuses without it); Chamber pod geometry; two-ring colliders |
| **Object-win core** (3 verbs) | `grabAttempt`, `trapAttempt`, `breakAttempt` | Grab: MITB/ladder, Ultimate X timing-meter (opponent pull-down interrupt); Trap: Ambulance/Casket/Dumpster (`TrapInObject`); Break: Table (`TableBreak`) | Ladder/briefcase geometry (§3); casket GLB is DONE (§1); ambulance/dumpster props from CAK |
| **Win-checks on Singles base** | `lmsCount`, `ironManScore`/`ironManWinner`, `firstBloodCheck`, `finisherGate`, `overTheTopCheck`, `threeStagesPlaylist` | LMS 10-count, Iron Man scoring (native `ironManFallReset()` law exists, not JS-wired — caller resets positions, this scores), First Blood (wired to existing `__spawnBlood` attribution), Finisher-only gating, over-the-top elimination, 3 Stages playlist | LMS count value, Iron Man duration, 3-stage list — all pending A1 decode (functions refuse without them) |
| **No-ring / roaming** | `pinZoneCheck` | Underground (DJ FFNY design: crowd boundary, KO/sub-only), Falls Count Anywhere (pin valid in any roaming zone) | Crowd-ring boundary build (Rapier); pin-valid zones per arena |

### 4.3 The 33 types — per-type status + next step

Brick: `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` — PR #174 is
**closed/merged** (2026-11-21 18:24:59Z), the brick exists as a file,
but **never appended to `BANNON_v150.html`**, so the build the owner
plays has none of it. Live play is 1v1 only; the other 32 exist as card
types and simulate via `simMatch`/`applyResult`. 15 win conditions, 16
rule-setting names, 11 minigames registered; live win checks exist for
~4 partial (Pin/Submission, KO opt-in, DQ, count-out, rope break);
11 are names only. Discrepancy flagged, not fixed: wiring JSON says
18 definition-default / 15 pending; the inventory lane says 17/15 —
verify against the brick on the VM. Live-count discrepancy also
flagged: wiring lane counts 4 live 1v1 types, inventory lane counts 2
native live types (`standard`/`hardcore`) — reconcile on the VM
(Singles=`standard`; Submission/FCA/Extreme Rules as 1v1 live in the
wiring JSON).

| # | Type | Win | Status | Next step |
|---|---|---|---|---|
| 1 | Singles | PinSubmission | LIVE (native `standard`) | Wire rule values from A1 decode |
| 2 | Tag Team | PinSubmission | Definition + sim | Multi-man engine, prove 4 live first |
| 3 | 6-Man Tag | PinSubmission | Definition + sim | Multi-man engine |
| 4 | Handicap Tag 2v3 | PinSubmission | Definition + sim | Multi-man engine |
| 5 | Triple Threat | PinSubmission | Definition + sim | Multi-man engine |
| 6 | Fatal 4-Way | PinSubmission | Definition + sim | Multi-man engine |
| 7 | 5-Man | PinSubmission, OverTheTopRope | Definition + sim | Multi-man engine, then over-the-top check |
| 8 | 6-Man | PinSubmission, OverTheTopRope | Definition + sim | Multi-man engine |
| 9 | 7-Man | PinSubmission, OverTheTopRope | Definition + sim | Multi-man engine |
| 10 | 8-Man | PinSubmission, OverTheTopRope | Definition + sim | Multi-man engine, then 8 live |
| 11 | Royal Rumble | OverTheTopRope | Definition + sim | Entry-queue skin; decoded `EntranceInterval` |
| 12 | Elimination Chamber | PinSubmission | Definition + sim | Extract Rev `.cak` (§2); pod doors + colliders |
| 13 | WarGames | PinSubmission | Definition + sim | Entry-queue skin; two-ring colliders |
| 14 | MITB / Ladder | GrabHangingObject | Definition + sim | §3: tiny-file decode + briefcase extract + `grabAttempt` live |
| 15 | Steel Cage | ClimbOut/ForceOut/PinSubmission | Definition + sim | Extract stock cage; colliders + climb/fall |
| 16 | Hell in a Cell | PinSubmission | Definition + sim | Extract HIAC `.cak` (§2); roofed-cell colliders |
| 17 | Inferno | CatchOnFire | Definition + sim | Adapt Def Jam FFNY fire-ring design; fire meter + central-zone win check |
| 18 | Ambulance | TrapInObject | Definition + sim | Object-win core: trap verb; ambulance prop from CAK |
| 19 | Casket | TrapInObject | Definition + sim | Object-win core: trap verb; casket GLB DONE (§1) |
| 20 | Last Man Standing | LastManStanding, KO | Definition + sim | Win-check + toggle on Singles base (`lmsCount`) |
| 21 | I Quit | IQuit | Definition + sim | Win-check + quit prompt/minigame |
| 22 | Iron Man | Ironman | Definition + sim | Wire existing `ironManFallReset()` law to JS; scoring check |
| 23 | 3 Stages of Hell | PinSubmission | Definition + sim | Win-check per stage; stage list from decode |
| 24 | First Blood | FirstBlood | Definition + sim | Wire blood attribution (`__spawnBlood`) to win check |
| 25 | Table | TableBreak | Definition + sim | Object-win core: break verb; table GLB DONE (§1) |
| 26 | Finisher Match | FinisherMatch | Definition + sim | Finisher-gating win check |
| 27 | Gauntlet | PinSubmission | Definition + sim | Entry-queue skin: persistent fighter |
| 28 | Dumpster | TrapInObject | Definition + sim | Object-win core: trap verb; dumpster prop from CAK |
| 29 | Underground | KO | Definition + sim | Adapt Def Jam FFNY wholesale (crowd boundary, KO/sub-only) |
| 30 | Submission | PinSubmission* | LIVE as 1v1 | Verify on decode whether pin is actually allowed (*registry lists `PinSubmission` — confirm) |
| 31 | Falls Count Anywhere | Falls, PinSubmission | LIVE as 1v1 (native `hardcore`) | Roaming-zone pin check on Bannon zones |
| 32 | Battle Royal | OverTheTopRope | Definition + sim | Entry-queue / over-the-top win check |
| 33 | Extreme Rules | PinSubmission | LIVE as 1v1 (native `hardcore`) | Wire 2K26 name + weapons setting onto it |

VM follow-through (branch `muse/matchtypes-append`, after A1 lands):
merge PR #174 follow-through — run `append_bricks.py` +
deploy-tree check in BOTH lists + fresh `phone_play` census +
`report.json`. This moves live % off 0% for the first time for the
merged-but-not-appended bricks (#169/#170/#174/#178/#186/#188/#196).

## 5. The other 32 — 65 total match types

**65 total = 33 2K26 (§4) + 30 additional + 12 Bannon-only + 10
adoption candidates**, per `bannon-matchtypes-expanded-wiring.md`
(the 30 additional = 22 named + 8 unnamed MyGM types; the 12 + 10
overlap the 30 in that file's counting — the file's own headline is
"65 total distinct type entries, 63 of 65 not fully built". The
overlap between buckets is a counting quirk in the source file,
flagged here, not silently re-counted).

### 5.1 Additional types/variants outside the 33 — all NOT STARTED

MyGM's 8 new types: **UNNAMED**, inside undecoded `GMMode/` tables —
do not guess; names land with the A1 decode. The 22 named variants
(Ultimate X, King of the Mountain, Barbed Wire / Landmine deathmatches,
Survival 100-man gauntlet, Guest Referee as referee mode not a type,
Tornado Tag, generic Deathmatch, Time Bomb, Punjabi Prison, Classic
Steel Cage MOD V2, WCW WarGames 2000, Chamber-all-arenas, Darby Allin
Casket, Dumpster 2K25/2K24 mods, Showcase Gauntlet, Scrapyard Brawl,
MITB Event Tower, MyTAG, Quick Swap, Intergender toggle, Six Sides of
Steel, Full Metal Mayhem / Monster's Ball) — next step per row is in
the expanded wiring record §6: fold into the §4.2 shared engines
(Ultimate X = grab-minigame template for the ladder; King of the
Mountain = grab loop inverted; Barbed Wire/Landmine = rope/ring-out
hazards on the structure family; Survival = Gauntlet queue at N=100;
Guest Referee / Intergender = modes/toggles, not types). Scrapyard
Brawl and MITB Event Tower: **do not build from public guides alone**
(Island, no source file). Do not add Handicap singles without a source
(only Handicap Tag 2v3 is defined).

### 5.2 Bannon-only types (book-grounded) — all NOT STARTED

Life in Limbo (Bk 1 — **owner rules call needed, do not invent**);
Purity of Pain I Quit (Bk 1); Tower of Babel 7-stage (Bk 2); 1h45m
crane match (Bk 2); TLC Scaffold Match (Bk 2); Corporate Elite
Six-Man (Bk 3); Tag Match of Isolation (Bk 3 — **owner rules call
needed**); Archives Annihilation (Bk 3); 50-person WarGames Tournament
Turmoil (Bk 4 — headcount exceeds every commercial reference: AKI 40,
WE 30 — **prove 30 live before promising 50**); Labyrinth
gatekeepers (Bk 4); Temple tag (Bk 6); King of the Pit tournament
(Bk 5); THE CRASH winner-take-all WarGames (Bk 5); Ascension
Tournament environmental gauntlet (Bk 2); Tournament
(knockout/round-robin) flow/values missing. Each maps onto a §4.2
shared engine — the *stipulation* is the Bannon layer, no new engine.

### 5.3 Pull-or-build order after the core lands

TLC first, then Ultimate X / Punjabi Prison, Showcase Gauntlet,
MyTAG / Quick Swap, Tornado Tag / Time Bomb / Deathmatch on owner call.
DUST Weapons Pack (SMashZ, free Patreon post — only Dominik's Hammer +
Flash Grenade have no stock equivalent; table/ladder are stock) needs a
logged-in browser fetch — parent to arrange, no paywall to bypass.
Mega batch (Chair Variants, Lightsaber Pack, JCW Arena+Weapons,
Tribute move packs) needs a Mega client. Do NOT bypass the
ChucketCharls64 six-sided Patreon ($5/mo — owner call), re-attempt the
dead OG Chamber zip, buy anything unasked, or copy Def Jam / AKI /
Tekken / VPW2-decomp code or assets.

## 6. Expanded register — everything below 2K quality (owner correction)

The owner correction makes the WHOLE game in scope, not just the wiring
items. This register states the 2K bar, the measured current state, and
the next step per area. It CITES the prior lanes that already measured
each area — it does not re-measure them. Areas already at the bar are
marked as such; everything else is below the bar by the owner's own
standard and is in scope to improve.

### 6.1 Combat (engine) — BELOW THE BAR

- **2K bar:** full moveset-driven combat — strikes, grapples, paired
  moves, reversals, finishers, timing from the clip's impact frame.
- **Current state (measured, `bannon-animations-plan.md` + MEMORY):**
  live play is 1v1 only. ONE 2K26 clip plays as an attack in a live
  match: the chop, motion 4662 'Reach - Chop' (138 frames, 73 tracks);
  stance is frame 0 of that chop. Everything else is procedural engine
  / physics states. 97 clips landed (26 motions, 71.1 MB), 169 decoded,
  932 verified moves, 4,829 clips in 26 banks, 4,779 not yet decoded.
  Owed: (a) more decoded clips — idle/walk/run loops + strike/slam
  library; (b) paired moves via J_Opponent; (c) engine attack timing
  driven by clip impact frame.
- **Next step:** decode + land clips in batches (idle/walk/run first,
  then strike/slam library); wire paired moves per the J_Opponent
  contract; drive attack timing from impact frames. This lane's §4.2
  engines are the match-type half of combat; the move half is the
  animations lane. Owner direction: engine works more like the 2K26
  engine with all Bannon stuff built in — 2K26 clips as base layer,
  Bannon active ragdoll on top, Rapier as physics world.

### 6.2 Animations — BELOW THE BAR (same gap as §6.1, other side)

- **2K bar:** every animation from every game involved, working on all
  rigs/models universally (owner direction 2026-11-22), in the Bannon
  Arcade and the abandoned-game set too.
- **Current state:** 97 landed / 169 decoded / 4,829 in banks; only the
  chop is live in a match. Dive-clip gap (poseDive procedural, Frog
  Splash data-only); submission-clip gap (no poseHold/poseSub).
- **Next step:** same as §6.1, plus the dive/submission gaps. Do not
  claim "all animations" until a census shows them landed AND live.

### 6.3 Rings — MIXED: 2K26 kit AT BAR, everything else BELOW

- **2K bar (measured, `bannon-2k-quality-phone-pwa.md` §1a):** real
  geometry, colour + normal (+ emissive where it glows) at 2K
  resolutions, skinned (rope 26 joints, apron 66, mat 19), 1:1 metres
  (mat top 1.067 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m), separate
  pieces (mat/apron/posts/turnbuckles/ropes/barricade/floor/tron).
- **At bar:** the 2K26 ring kit itself (17 GLBs; placed ring 121,076
  tris file-placed / 119,360 rendered, measured). Its problems are
  phone-cost problems (§6.7), not quality problems.
- **Below the bar:** six-sided stand-ins (864 tris, 0 textures, 0
  joints, ~0.9 m too wide, off-centre +0.09 m); eight-sided ring/cage
  (0 textures, 0 joints, 10.034 m vs UFC 9.144 m, fence 2.40 m vs spec
  1.753 m, off-centre +0.23 m); Face Club ring (864 tris, 0 textures);
  Bannon's own ring (11,610 tris, 60 meshes, 0 textures, bbox 6.7 m
  tall, wrong frame).
- **Next step:** replace six-sided with the real TNA ring (PHM decode,
  Ghidra on the VM — 160 TIM textures already decoded as real PNGs) or
  the ChucketCharls64 mod (owner call, $5/mo — do not bypass); replace
  the octagon cage with the real Sketchfab MMA Octagon (wesamtufail,
  CC-BY, 3.7k tris — free Sketchfab login, browser task); texture the
  eight-sided roped ring (no real source — Bannon-original, labelled)
  from real 2K26 textures + 26-joint rope spans + centre + rescale to
  9.144 m; re-frame or retire Bannon's own ring in favour of the 2K26
  kit. **Do not show untextured renders again** (owner correction).
  Blocking owner decision: hex scale — true 18 ft hex does not contain
  the 7×5 m gameplay rect (rect corner 4.30 m vs hex apothem 2.376 m);
  options ×1.75 (31.5 ft), ×1.20 (DJV), or shrink the gameplay rect.

### 6.4 Arenas — BELOW THE BAR as shown

- **2K bar:** real geometry + real textures + baked static + merged
  materials.
- **Current state (measured, quality doc §1b/§2d):** 2K19 shells are
  real geometry with **0 textures** (RAW 162,604 tris / 216 meshes,
  SmackDown 162,603, WrestleMania bowl 24,557, floor 78,380, entrances
  83,244 / 60,852, ceiling light 116,237 tris) — they render grey
  clay. 24 PNG renders (1280×720) were made from verified GLBs, but
  per the owner correction they must not be shown again until textured.
  Face Club arena: real geometry (7,719 tris) + vertex colours only;
  real textures exist as `@22BE.png` (mat logo) and `@23F7.png`
  (floor) but are not mapped (GS-slot match from
  `faceclub_batches.pkl` owed).
- **Next step:** re-attach the real 2K19 PAC textures (or 2K26
  equivalents where the surface is the same) — do not hand-paint;
  map Face Club GS slots → textures and embed; bake arena skins to
  static; merge materials; decimate the ceiling light. No render, no
  show until textured.

### 6.5 Textures — BELOW THE BAR everywhere the GLB has 0 images

- **2K bar:** every visible part carries colour + normal (+ emissive
  where it glows) at the §1a resolutions; normal maps are where the
  surface detail lives — deleting one to save bytes is a visible
  quality drop, not a free win; compress instead.
- **Current state:** 2K26 kit AT BAR (embedded JPEG/PNG, ~30 MB of
  images, normals dominate). Everything hand-built or 2K19-converted
  is 0 images: six/eight-sided rings, Face Club ring/arena, Bannon's
  own ring, 2K19 shells, and — until this lane — the 13 weapon GLBs.
- **Done this lane:** weapons textures §1.2 (64 DDS → WebP, deduped
  24.5 MB). Still owed: embed or reference them at landing (sidecar
  WebP now; GLB-embed on the VM or loader-referenced — decide in the
  landing PR, do not ship grey).
- **Next step:** same texture-first rule for rings (§6.3) and arenas
  (§6.4). Phone pass: `optimize_gltf --mode=texture --max=1024`
  (WebP); normals to 1024 max on phone, 2048 desktop/Unreal. Known
  tool defect (quality doc §4h): the texture pass silently drops
  textures on some files (titantron lost its screen image — DO NOT
  SHIP that output; LED corner post was rejected by the tool's own
  verify). Per-material texture-slot diff before shipping any
  optimised GLB.

### 6.6 Characters — BELOW THE BAR (coverage, not quality of files)

- **2K bar:** the full 2K26 roster at 2K quality, wired into the
  playable build.
- **Current state (MEMORY, 2026-11-22):** 2K26 model audit open (936
  charIds, PRs #358–367); texturing 80 stock character GLBs open;
  2K26 extraction tooling open. No character-count census in this
  lane — do not claim a number here.
- **Next step:** the model-audit lane owns this; this lane's only
  character-adjacent work is the microphone GLB being skinned (§1.1)
  and the universal-animation direction (§6.2: every animation on
  every rig). Do not present a character as finished until its GLB is
  textured (same grey rule as §6.5).

### 6.7 UI / systems / phone — BELOW THE BAR (merged ≠ live; 4.1× over budget)

- **2K bar:** 2K26 menus/systems (8,073 UI paths, 83 screens, 96
  project groups, 29 state-machine flows) with Bannon's innovations
  kept (Arcade, creator freedom, ring shape/size picker, rope types,
  God Within, OTTR canon, layouts × themes, search/sort/filter,
  props 128 drag-to-move, `.showprofile`).
- **Current state:** PRs #169/#170/#174/#178/#186/#188/#196 merged
  into main (`eb352e4`), but `BANNON_CREATE_SHOW_2K26`,
  `BANNON_2K26_MODES`, `BANNON_GODWITHIN_ISLAND` exist only under
  `tools/` + docs — **not appended** to `BANNON_v150.html`. Only ring
  kit (PR #351) + chop clip 4662 (PR #353) are live. Show/Universe/
  Island: 12/28 systems at score 1, **0/28 at score 2**, 16/28 at 0.
  Only one UI `.jsfb` ever extracted+parsed: `CAS_Screens.jsfb`
  (159,872 B, 199 entries, 332 strings). Phone: Wave 5 census
  **617,185 tris / 77 skinned** vs budget **~150k tris, <60 shader
  programs (hosted census: 75 — already over)** = 4.1× over; need to
  cut ~467k (~76%). Crowd FIX 3 (~110 tris/fan) is **unverified in
  the live brick**; the "fixed build" census 88,510 tris is
  unreconciled (cannot contain a live 1,500-fan crowd at either
  110 or 227 tris/fan).
- **Next step:** the append is the first work, not building
  (§4.3 VM follow-through). Optimizer trials measured this lane's
  predecessors (quality doc §4h): rope simplify 4,064 → 980/span
  (rendered ring 119,360 → 69,455 with barricade at 35,551) — the
  ~25k ring target needs barricade at ~12k, still unproven at error
  0.001. Re-run `phone_play.cjs` first and read `census.groups` +
  `census.heaviest` — the 323k/233k/198k breakdown does not sum to
  617k, do not allocate from it. Ship phone GLBs as a separate
  decimated set, never as an overwrite of the full-quality set.
  Deploy-list gap still open: WHOLE_DIRS at `eb352e4` is still just
  `["assets/moves/clips", "assets/mocap"]` — neither the 2K26 kit dir
  nor any rings dir is listed.

### 6.8 What is NOT in scope to build (extract-first, still)

Do not remodel any stock 2K26 weapon/cage; do not model a briefcase;
do not re-attempt the dead OG Chamber zip; do not bypass the
ChucketCharls64 six-sided Patreon or any paywall; do not buy anything
unasked; do not copy Def Jam / AKI / Tekken / VPW2-decomp code or
assets. "Cracked" means already cracked/decoded/extracted — NOT
leaked SDKs. Sdb is encrypted (0 decoded) — blocks all names, belt
display names, Island dialogue; check the sibling SDB lane first.
ERAS `.cak` truncated, resume ~1.06 GB (`curl -C -`, do not
re-download). Owner decisions still open: 10 missing weekly show
names; six-sided BANNON vs RISING vs SHINOBI (only LUCHA
owner-confirmed); Chamber → OCTAGON and HIAC → brand assignments
(proposed only); steps left/right label + stage-side axis; ragdoll
dial A/B and escape system; Showcase subject; 6 canon companies'
names/palettes; Life in Limbo / Tag Match of Isolation rules;
hex scale (§6.3); rope-skinned question; fence 240 vs 175.3 cm;
octagon mat 106.7 vs 91.4 cm.

## 7. Discrepancies found this lane (flagged, not silently fixed)

1. **INVENTORY.md total is wrong:** `bannon-weapons-glb/INVENTORY.md`
   says "20,543,216 B total" for the 13 GLBs; the per-file rows in the
   same file sum to **24,107,724 B** (recomputed twice, disk total
   confirms). Per-file rows are correct; the total is off by
   3,564,508 B. The brick (§1.1) uses the recomputed total.
2. **Identical textures shipped under different names:** `tac_color.dds`
   == `bag_color.dds` (same md5 `14ea42a6…`), same for their `_nrm`
   files; 15 duplicate groups across the 64 DDS (47 unique). Dedupe
   by md5 at landing (saves 11.1 MB of WebP).
3. **Wiring JSON vs inventory lane:** 18 definition-default / 15
   pending vs 17/15; 4 live 1v1 types vs 2 native live types — verify
   against the brick on the VM (§4.3).
4. **65-type counting quirk:** the expanded wiring file's buckets
   (33 + 30 + 12 + 10) overlap; its own headline is 65 distinct
   entries with 63 not fully built — the overlap is flagged in §5,
   not re-counted here.
5. **PropConfig dimensions vs GLB:** table config says
   `{x:80, y:71, z:240}` while the GLB table AABB is 2.13 m long —
   units unstated, do not assert cm (§1.3).
6. **`BANNON_WEAPONS_2K26.status()` counts loaded GLBs, not
   measured-ready ones** — it reports meshReady 0 until runtime loads
   happen; the 13 measured-ready entries are in the table, not the
   count (§1.1).

## 8. Verification done this lane

- `node --check` clean on all 4 brick scripts (weapons, cages, MITB,
  match engines — extracted from the HTML and checked).
- Headless smoke test of `BANNON_MATCH_ENGINES` (node, stubbed
  `window`/`localStorage`/`THREE`): tag legal-man flip + elimination,
  entry-queue refusal without interval, Rumble elimination releasing
  the next entrant, grab/trap/break verbs (incl. Ultimate X
  mid-meter interrupt path), LMS count increment, Iron Man scoring +
  winner (2–1 falls), First Blood attribution, finisher gate
  (non-finisher does not count), 3 Stages refusal without a stage
  list, pin-zone check — all returned the specified results.
- Headless load of `BANNON_WEAPONS_2K26`: 25 entries, 13 measured,
  statuses `mesh-ready` × 13 / `extract-pending` × 12, casket note
  and table AABB read back correctly.
- GLB re-parse: 13/13 glTF magic + length exact, tris match
  INVENTORY.md per-file rows exactly.
- WebP: 64/64 converted, every output re-opened and verified; PIL
  10.2 DDS decode (DXT). `Clown_Horn_nrm.dds` 262×265 noted (§1.2).
- Re-verified on disk: Rev `.cak` 532,799,912 B, HIAC `.cak`
  75,634,723 B, TLC `.cak` 148,970,023 B; Rev profile slot 183 /
  HIAC slot 905 (prior lane reads, not re-extracted here); TLC
  `.propsprofile` still NOT re-readable here (no `unrar`, 7z fails
  on RAR5).
- No in-browser test, no `tsc`, no UE compile in this environment;
  no code pushed to the repo in this lane (no `gh` auth, no clone).

## 9. VM handoff — batches, in order (CHECKPOINT first, branch → PR)

- **W1 — Tier 0 decode** (`muse/tier0-bf02-decodes`): §4.1 command +
  tiny MITB files (§3). Unlocks all rule values + MyGM names.
- **W2 — weapons landing** (`muse/weapons-2k26-mcd`): §1.4. GLBs +
  WebPs already exist in this workspace — copy, do NOT re-convert
  (except: re-run the stock tool on nothing; casket needs the dup
  fix if ever re-run). Decimate 0046/4412 or gate them from phone.
- **W3 — cages** (`muse/cages-2k26-cak`): §2, Rev → HIAC → TLC.
- **W4 — MITB landing** (`muse/mitb-wiring`): §3, after W1.
- **W5 — match types append** (`muse/matchtypes-append`): §4.3,
  after W1 — append bricks, deploy-tree check in BOTH lists, fresh
  `phone_play` census + `report.json`.
- **W6 — shared engines live wiring**: wire `BANNON_MATCH_ENGINES`
  to the live `playMatch` tick hook; prove 4 live, then 8, then 30.
  Copy `BANNON_MATCH_ENGINES.html` to `tools/bricks-2k26/` in the
  same PR as W5 or its own.
- **W7 — below-2K register**: TNA PHM decode (Ghidra, VM), Face Club
  GS texture mapping, 2K19 PAC texture re-attach, Sketchfab pulls
  (browser, free logins), PropConfig `.jsfb` decodes (5 files), stock
  weapon extraction (bf01/02/03), character model audit follow-through.
- A batch counts as done only when merged AND appended AND
  phone-verified (`phone_play` census + `report.json` + textured
  look-check on the phone screen).

## Sources

- `bannon-weapons-cages-matchtypes-menus.md` (§1–§5) and
  `bannon-matchtypes-expanded-wiring.md` (§0–§11) — the 33/65 counts,
  per-type setups, shared-engine mapping, VM batches W1–W5.
- `bannon-matchtypes-other-games-setup.md` — other-game setups per
  type (AKI/FPW/WE/DJ/TNA/HCTP), adoption candidates, Bannon-only types.
- `bannon-wiring-weapons-cages-mitb/VM_HANDOFF.md` + `CHECKPOINT.md`
  (draft) — pre-flight, branch names, gates.
- `bannon-weapons-glb/INVENTORY.md` + `glb/` — the 13 converted GLBs
  (prior lane; re-verified here; total corrected §7.1).
- `bannon-weapons-glb/webp/manifest.json` — this lane's 64 DDS→WebP
  conversions.
- `bannon-2k-quality-phone-pwa.md` — the 2K quality bar, measured
  ring-kit/2K19/stand-in audits, phone budget, optimizer trials
  (basis for §6.3–§6.5, §6.7).
- `bannon-animations-plan.md`, `bannon-617k-tris-plan.md`,
  `bannon-crowd-plan.md`, `bannon-systems-physics-mechanics.md` —
  basis for §6.1, §6.2, §6.7 (combat/clips, tri budget, crowd,
  other-game systems).
- MEMORY.md (2026-11-22) — chop-only live state, model audit / 936
  charIds, PR states, owner decisions.
