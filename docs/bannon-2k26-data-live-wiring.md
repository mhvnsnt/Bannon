# Bannon — wire WWE 2K26 data LIVE into the game, from the actual commercial source

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357 merged 2026-11-22) unless noted
- Date: 2026-11-22
- Method: GitHub read tools only (`get_file_contents`, `search_code`, `list_pull_requests`) + the repo's own audit docs + prior plans in `~/workspace/bannon-*.md`. No local clone, no code changes, no `phone_play` run.
- Owner direction (MEMORY.md, 2026-11-22): **put the code and files into the game from the actual commercial source, from the already-extracted/decoded base. No rules against that.** This is a mod — copy/use the proprietary code and files, build on top of them. "Cracked" = already cracked/decoded/extracted, NOT leaked SDKs. Work from the already-extracted base; do not seek pirated copies.
- Standing rules (HANDOFF.md): branch → PR → merge always, never push to main directly, no force pushes, add-only zero-conflict PRs. CHECKPOINT.md first, update after every step. Deploy rule (§6) on every batch.

## 0. The headline — "zero 2K26 data live" is now stale, but only just

The audit line the owner is quoting — `docs/coverage/COVERAGE_AUDIT.md`: WWE 2K26 ~10% content-surface, **"Style/parity only (controls/HUD/entrance order from merged #96/#102/#106). Zero 2K26 data live."** — was true when written (2026-11-20). It is **no longer literally true on `main`**, and it was never true of the whole program. The correction, measured:

| Claim | Status 2026-11-22 |
|---|---|
| Zero 2K26 data live | **False on `main` since 2026-11-22.** Two 2K26 things are live in the engine files on `main`: the ring kit and one clip (see §1). |
| Zero 2K26 data live in the *playable build the owner plays* | **Nearly true, with the same two exceptions.** PR #357 handoff (merged 2026-11-22 11:45 ET): kit loads on phone, 617k tris top priority. The chop plays in a live Toxin-vs-Locomotive match (HANDOFF_CURRENT_WORK wave 3, 0 page errors). |
| Everything else 2K26 | **Still not live.** Arena profiles, show/Universe/Island data, characters, textures, the other 96 landed clips, the 150 baked clips — all sit in `assets/reference/`, `assets/moves/`, `assets/data/` or on open PR branches, not loaded by the engine files on `main`. |
| Merged into `muse/web-upgrade` (COVERAGE.md §4, 2026-11-20) | **0% at audit time.** That audit predates the 2026-11-22 merges (#351 ring kit, #353 BANNON_K26, #355 deploy fix). Re-baseline it — do not quote 0% merged as current without a fresh check. |

So the job is not "start from zero". It is: **two live footholds exist (ring kit + chop). Wire everything else through the same pattern — brick/loader already written, file already in the repo, deploy-tree entry already added — and merge the open-PR bricks that already do it.**

The strict floor is still brutal and must stay attached to any percent: COVERAGE_AUDIT's **~0.3%** (522 source-game files out of ~195,000 in hand literally loaded by the engine). COVERAGE.md (2026-11-20, v1.06): mapped 52,119 files / 60.71 GB = **38.5%** (upper bound, 61% of bytes unmapped); extracted 7,100 files / 2.90 GB = **≤1.8%**; decoded + verified ~0.36 GB = **≤0.2%**. Realistic expanded total 320–415 GB would put extraction at ~0.7–0.9%. The 7 unknown CAKs (bf51/56/57/60/61/80/100, 95.94 GB stored, 87.6% of CAK bytes) are not even mapped — bf51/bf80 are community-identified as high-res textures, bf61/bf100 smaller textures (bf100 updates bf61), bf56/57/60 fully unknown.

## 1. What IS live today — the two footholds (do not re-wire these, build on them)

### 1a. Ring kit — LIVE (merged PR #351, 2026-11-22)

- **Data in repo:** 17 real 2K26 ring-kit GLBs from `bakedfile01.cak`, converted 2026-11-20, ~30 MB textured, in `assets/reference/wwe2k26/glb/arena/` — `ring_mat`, `apron01` (205 Live fabric), `apron01_sd2024`, `led_apron`, `corner_post`, `led_corner_post` (all four LED posts), `turnbuckle` + turnbuckle covers, ropes (12 spans), barricade, floor, mattress, titantron (per HANDOFF_CURRENT_WORK §2K26 ring kit; full 17-file list in `docs/2K26-RING.md`).
- **Loader:** `BANNON_RING_2K` brick, `tools/ring/BANNON_RING_2K.html`, appended byte-identical to `BANNON_v150.html` + `BANNON_v150.src.html` by `tools/ring/apply_brick.py`. Kill switch `BANNON_RING_2K.setEnabled(false)` restores the procedural ring. `GLB_DIR + name` by-name load.
- **Proof it is live:** PR #351 merged after `ring_mat.glb` weightless-primitive fix (`tools/model_diag/fix_skin_complete.cjs`) + Rapier freeze fix (panicked world discarded and rebuilt). PR #357 handoff: "kit loads on phone". Truth harness `tools/harness/ring_2k_truth.cjs` 68/68 (placement math only, no tri counts).
- **What is NOT live about the ring:** steps (brick places **no steps at all** — PR #369 open places both from PropsSet Prop 32); per-mesh tri manifest does not exist for the reference set; rope/barricade decimation not done (rope 4,064/span, barricade 48,448 — see `bannon-ring-kit-plan.md`).

### 1b. One clip — LIVE (merged PR #353, 2026-11-22)

- **Data in repo:** 169 clips decoded, 97 landed in `assets/moves/2k26/clips-animit/` (71.1 MB, 26 motions), one JSON per clip `<clip_hash>.json`, 60 fps, 166-joint 2K26 skeleton space. Decoder AnimIT K26 (MIT, vendored `tools/2k26-clips-animit/`). Selection `tools/2k26-clips-animit/selection-all-verified.json`: **932 verified moves (774 named), 4,829 clip records in 26 banks, 4,779 not yet decoded**, 93,859,816 compressed bytes.
- **Loader:** `BANNON_K26` brick (end bricks of `BANNON_v150.src.html`): `BANNON_K26.play(fighter, clipHash, {loop, speed, start})` on any rig2k body. Frame conversion FK-measured: `q -> (x,-y,-z,w)`, `t -> rest + (x,-y,-z)/100`. J_Opponent/J_Dock/J_anim_origin/J_Cam* skipped; J_Root stays on mat. TypeScript loader `src/data/clipAnim2k26.ts` (fetch loader, track lookup by hash, per-frame lerp/slerp) reads the same JSONs.
- **Proof it is live:** AUTO (`window.K26_AUTO`): calm/locomotion = stance = frame 0 of 'Reach – Chop'; attack = the chop, motion **4662 'Reach – Chop', 138 frames, 73 tracks**. Live Toxin-vs-Locomotive match: J_Root on mat, hips 0.89/1.01, heads 1.50/1.67, feet 0.07–0.22 m, 0 page errors, damage lands.
- **What is NOT live about the clips:** the other **96 landed clips** (powerbombs 50005/50079/11753, suplexes 4022/11752/15409, clotheslines 11704/11706/18152, chokeslams 1294/50378/50552/50199, ground reversals 23–27, breakers 130/132/133, kick reversal 825, entrance 8407) — decoded, numerically verified (exact bit consumption 124/124, finite samples 124/124), but **no AUTO wiring, no move-execution wiring**. The 150 baked STUDIO clips (PR #352, open, data half only) are not live either. The engine half that turns a playable clip into a fought move is PR #130 (M5 move-execution seam, open, stacked on #117 — resolver exists only there, Mars reviews first).

## 2. Per-system live-load table — what is in the repo but NOT loaded live

Status labels: **LIVE** (in engine files on `main`, proven on hosted build), **BRICK-OPEN-PR** (brick written, appended on a branch, PR open vs `muse/web-upgrade`, not merged), **REGISTRY-ONLY** (JSON/registry in repo, no loader calls it live), **WORKDIR** (decoded in a lane workdir, not in repo), **MISSING** (catalogued, not extracted/decoded), **NOT-EXTRACTED** (lives in an unknown/unextracted CAK).

### 2a. Animation clips — 96 of 97 landed clips not live

| Item | In repo (path) | Live? | Loader that must load it | Verification gate |
|---|---|---|---|---|
| Chop 4662 (138f, 73 tracks) | `assets/moves/2k26/clips-animit/<hash>.json` | **LIVE** (§1b) | `BANNON_K26.play` + `K26_AUTO` | `k26_play_truth.cjs` + live match — done |
| Other 96 landed clips (26 motions, §1b) | Same dir, 71.1 MB total | **NOT LIVE** | Same `BANNON_K26.play`, one AUTO entry per move, in order: idle/walk/run loops first, then strikes, grapples, slams, reversals (HANDOFF_CURRENT_WORK owed (a)) | `rig2k_probe.cjs` → `k26_play_truth.cjs` → live Toxin-vs-Locomotive match → `phone_play`. One move, one proof, one PR — do not wire 10 moves in one PR |
| 150 baked STUDIO clips (`.jgz`, 9.20 MB; JSON 59.95 MB) | `assets/moves/clips/K26_<MOTION>_<ROLE>_<HASH8>` + `assets/moves/2k26/k26-clip-roles.json` | **NOT LIVE — BRICK-OPEN-PR** | PR #352 (open) data half; engine half is PR #130 seam + BANNON_K26 AUTO | Same gates as above, plus side-by-side viewer PR #147 (Bannon side must play full-length, not the 0.43 s Gore fragment) |
| 4,779 undecoded clips (932 verified moves) | `selection-all-verified.json` only (the selection, not the clips) | **MISSING** (decode job, not a load job) | `tools/2k26-clips-animit/pull-animit-*.sh` on the VM (`.NET` harness, `.clips` banks in hand); land per-clip JSON + refresh `clips-manifest.json`; 97 landed skipped by hash | Decode proof (exact bit consumption, finite samples) → FK proof → `rig2k_probe` |
| Paired moves (attacker + receiver, J_Opponent contract) | In the clip data (receiver variants in the 4,829 records; tell apart by FK — receiver hips lifted/inverted — never by name) | **NOT LIVE** | BANNON_K26 paired playback: align per frame by attacker clip's J_Opponent track; engine attack timing driven by clip impact frame ("the move ends when the clip/physics says it ends") | Side-by-side viewer (#147) + live match; dive-clip gap (`poseDive` procedural, Frog Splash data-only) and submission gap (no `poseHold`/`poseSub`) are separate owed items |
| 2K19 clips (973 in Bannon format + 279 YANM) | `assets/moves/clips/*.json`; YANM 279 | **PARTLY LIVE** — the 973-clip bank is the engine's existing clip bank (`loadClipFor`, `samplePose`/`sampleBones`); YANM retarget is the gap | PR #148 (J_Hips root motion, open — 138 PARTIAL → FULL) + #147 viewer | #148 validation (big boot 2.6 m, German suplex min separation 30.9 cm at frame 83) + viewer |
| VPW2 (14,118 moves, 6,291 clips) | `assets/moves/vpw2/` (98 per-wrestler JSONs) | **NOT LIVE** | PR #128 (open, no merge, Mars reviews first); then NPY → Bannon clip conversion for the 1,101 used clips, retarget VPW2 skeleton → Bannon rig | Merge review → conversion proof → live match |
| Tekken (383 clips, all PARTIAL) | `assets/moves/ik/tekken/` | **PARTLY LIVE** — registry moves wire Tekken clips to Tekken registry moves; **no clip mapped to a named Bannon library move** | Receiver pairing (AKI P1/P2 pairs, WMXIX, or authored reactions) + restore root x/z (converter v1 drops it; lives in western-heart source pack) | Viewer: no Tekken move is FULL until it has a receiver |
| KoC2 | `assets/moves/ik/koc2/` README + manifest only | **NOT LIVE — 0 decoded** | MVS bitstream crack first (ELF MotionBase loader, xref 0x1189B8, or known-plaintext) — longest pole, do not schedule clips before it lands | Decode proof only |

### 2b. Arenas — 37 profiles + 88 PropsSets, none live as 2K26 data

| Item | In repo (path) | Live? | Loader that must load it | Verification gate |
|---|---|---|---|---|
| 37 real `.arenaprofile` arenas | `assets/reference/wwe2k26/arenas/` (raw, pack subfolders) + parsed `arenaprofiles-2k26.json` (94,566 B) | **NOT LIVE — BRICK-OPEN-PR** | `BANNON_CREATE_ARENA_2K26` brick (`tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html`): pick-to-apply, 58-field round-trip import/export, six-sided quick buttons. PR #188 (200 files, branch `muse/2k26-arena-show`, vs `muse/web-upgrade`) | `export_web_arenas.cjs --check` + screenshot before/after from catalog cameras + live match in the applied arena + `phone_play` |
| 88 arena PropsSets (incl. Prop 32 stairs) | `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` | **NOT LIVE — BRICK-OPEN-PR** | PR #369 (open, 2026-11-22): places both steps from PropsSet data — 28/88 sets place TWO stairs at (+304.4, 0, ±304.4) cm; mapped to ring space front-right (+3.044, 0, +3.044) yaw 45°, back-right (+3.044, 0, −3.044) yaw 135°. **Supersedes the steps plan's "no 2K26 default" finding — re-base the steps default onto this before any further steps work.** | PropsSet census (already done) → live climb-in test from stage side + from a user-moved set → `phone_play` |
| 2K19 GLB arena sets (RAW/SD/WM/NXT) | `assets/reference/wwe2k19/glb/arenas/` + textures | **LIVE as geometry under 2K26 profiles** — `BANNON_ARENA_2K` brick: 4 presets (RAW_2K, SMACKDOWN_2K, WRESTLEMANIA_2K, NXT_2K); 35/37 K26 profiles map onto them, 2 procedural | `BANNON_ARENA_2K` (open PR #188 — the brick itself is not merged; the 2K19 sets load through it on the branch) | `phone_play` census on hosted build; Raw arena RAW_2K preset is 240,984 tris / 291 meshes — bake 23 skinned pieces static, target ≤30k, 0 skinned (tris plan) |
| 2K26 arena geometry (`.cak` geometry, not profiles) | **NOT-EXTRACTED** — `.cak` geometry disk-blocked | **NOT LIVE** | CAK extraction (Aurora CAK Foundry) → GLB conversion → replace the 2K19 mapping per profile | Per-mesh tri dump first, then decimation targets (ring-kit plan) |
| Crowd bowl profiles | Real 2K19 stadium bowl GLBs (`arstadium00029` 162,604 tris + `arfloor00062` 78,380 tris) | **LIVE as profiles, NOT as 2K26 crowd** — `BANNON_CROWD_2K` brick v1.1.0 seats **procedural** instanced fans on the real 2K19 bowl profiles; 8 part kinds × 4 sectors = 32 instanced meshes, 0 skinned | `BANNON_CROWD_2K` (embedded in both HTML files; FIX 3 tessellation 230→110/fan **UNVERIFIED in the live brick**) | `phone_play` census first — do not claim FIX 3 or any crowd saving as measured until a fresh census exists. Real 2K26 crowd geometry cannot be executed literally today (CAKs 8–25 GB each, VM disk-blocked; 2K19 PACs have only `crowdseats` textures, no crowd people) |
| Six-sided rings | Def Jam Face Club (GPL-3.0) + Bannon's own TNA-dimension ring (`assets/reference/modhunt/glb/rings/build_sixsided_ring.py`); `modhunt_six_sided_ring.json` (`promotionKey: BANNON`) | **BRICK-OPEN-PR** via `BANNON_CREATE_ARENA_2K26` quick buttons (DJV ×1.20 / TNA ×1.75 containment); LUCHA six-sided **owner-confirmed canon 2026-11-22** | Same brick as §2b row 1 + hex rope physics follow-up (corner climbs, dives, turnbuckle logic) | `test_brick_logic.cjs` rect-corner containment + ropeHit, per new scale |
| Branded-ring reskin art (17 brands) | Logo registry `assets/images/bannon_show_images.json` v1.0.0 (73 slots) + reskin pipeline `src/data/arena_reskin.ts` (`ReskinPlan`, LogoSwap mat/apron/tron/barricade/stage) | **REGISTRY-ONLY** — machinery exists, reskin target list only has 6 arenas, not the 17 brands; extending it is step 1 | Reskin pipeline, extended target list; boot arena `RAW_2K` (real 2K19 MSG geometry + WWE textures) → BUC is top priority | Before/after screenshots per brand; no WWE/AAA/IMPACT branding ships |

### 2c. Characters / models — the biggest not-live pile

| Item | In repo | Live? | Loader / wiring | Gate |
|---|---|---|---|---|
| 2K26 stock attires (30,084–103,798 tris each: iyo_sky 103,798, alexa_bliss_2019 90,967, jey_uso 79,478, cm_punk 77,044) | 2K26 index GLBs (see `bannon-tris-file-table.md`) | **PARTLY LIVE** — 2K bodies play via BANNON_K26, but only the chop; fighters in Wave 5 match unknown (Toxin/Locomotive not in the 2K26 index) | `decimate_rigs.cjs --target 18000` + skinqa + validate; 16-influence re-conversion wave (old converter kept 4 of up to 16 influences; body mean 2.3%, jacket 7.7%, max 34%; only Cody, Punk, AJ, Flair re-converted) + twist-helper driver for `H_*_tw*` joints | Toxin-vs-Locomotive probe + `phone_play` (fighters+ref target 54k tris) |
| 936 charIds model audit | PR #358 (open, wave 1) | **NOT LIVE — OPEN PR** | Audit → texture 80 stock GLBs (open PRs #358–367) → land per batch | Per-batch `skinqa` + viewer |
| 2K19 models | PR #121 (open, converted GLBs) | **NOT LIVE — OPEN PR** | Same decimation/skinqa path | Viewer + live match |
| Refs (generic 14,736–17,325; named 25,954–73,040) | In repo bank | **LIVE** (BANNON_REF pattern — ref GLB loads; desk PR #371 uses the same pattern for commentary) | `BANNON_REF` | Live match |
| Commentary desk (Cole 554, Graves 555, Callahan, Rome 684) | PR #371 (open, 2026-11-22) | **NOT LIVE — OPEN PR** | `BANNON_DESK` brick, spliced after BANNON_REF; suit-switch via `window.BANNON_DESK.switchSuit()` | Phone farm probe: desk visible in a match + suit-switch screenshots |

### 2d. Shows / Universe / Island — structure live on branches, values not live anywhere

Full inventory in `bannon-2k26-show-universe-island.md` §1.2 (28 systems: 12 score 1 structure, 0 score 2 values, 16 score 0). Summary for the live-load question:

| Item | In repo | Live? | Loader | Gate |
|---|---|---|---|---|
| Create-A-Show editor (all 9 2K26 sections) | `BANNON_CREATE_SHOW_2K26` brick | **BRICK-OPEN-PR** (#188) — RUN SHOW plays match 1 live, SIM SHOW resolves via Universe sim | Same brick + merge with React `ShowCreator.tsx` (6 sections, PR #170, open — no roster/championships/divisions/power rankings/match table/GM/day) into one editor; `.showprofile` round-trip (48 checks in `test_show_logic.cjs` must stay green) | RUN SHOW + SIM SHOW per show on hosted build; 7 weekly shows first (MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE), then the other 10 brands (weekly names are an owner decision) |
| Universe (167 UNI_Action actions) | Registry `assets/modes/wwe2k26-modes-registry.json` + `BANNON_2K26_MODES.html` brick | **REGISTRY-ONLY / BRICK-OPEN-PR** (#174) — brick drives `BANNON_UNIVERSE.rivalry`; `UniverseData.jsfb` (238 KB, bf02) **MISSING** (Tier 0, already extracted, ~1.1 MB total Tier 0 — cheapest unlock in the program) | Decode Tier 0 with `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197 walker) → wire values into `BANNON_UNIVERSE` (rivalries, divisions, power rankings as data) | Full Universe week (7 shows + 1 PLE) sims + plays; draft moves a superstar between shows |
| MyGM (30 tables), MyRISE (2,451 files), Showcase, MyFACTION (757 UI paths), Tournament, Performance Center (13 drills), promos (11 files) | Registries on PR #174; `BANNON_2K26_MODES.html` (13.3 KB) | **REGISTRY-ONLY / BRICK-OPEN-PR** | Same modes brick; values inside unextracted `.jsfb` MISSING (stars/DCGs bf02 Tier 0; subtitles MISSING) | Per-system: values decoded → wired → playable (score 2 in the §1.2 table) |
| Island / Orion (808 files; 408 `.jsfb` decoded 2026-11-21: registries 12/12, OrionRewards 861 rows, quests 24 rows, QuestMessages 34 rows) | `assets/data/godwithin/island.json` + `assets/data/godwithin/island/` (637 KB compact tables) | **BRICK-OPEN-PR** — `BANNON_GODWITHIN_ISLAND` v1.0.0 (PR #196, open, plugs into PR #186 God Within foundation, open): 30 walkable zones, 16 quests; headless harness 127/127 pass | Wire decoded content into the brick; replace Bannon-assignment stand-ins with real values where files earn them | Walk full 30-zone path (BFS 127/127 stays green) + complete a Chapter 1 questline per faction + earn a reward unlock (Bobby Newton / Marshall Thompson / Odette Beaumont / Dahlia Hex / Delilah Hex) through play |
| String DBs (12 + 6 Orion `.sdb`) | Extracted, **0 decoded — encrypted** (whole-file outer layer) | **BLOCKED** — unlocks TBD move names (5,596 TBD + 887 unnamed), belt display names, all UI strings, entrance motion names, Island dialogue words | Crack outer layer of owner's own extracted `.sdb` (check sibling lane's result first) or find community-decrypted copy | Sdb decode proof → names land in registries |
| Championships (99 belts, 12 logo groups) + MITB | Registry `assets/creation/wwe2k26-championship-registry.json` + `BANNON_2K26_CHAMPIONSHIPS.html` (12.1 KB) | **REGISTRY-ONLY / BRICK-OPEN-PR** (#174) — belt display names MISSING (Sdb); belt art/geometry MISSING (2.3 GB in bf01/02/03) | Same championships brick; `setChampion`/`champion` | Belt preview per belt (procedural stand-in is labelled, not a pass) |
| Match types (33) + rules | `assets/matchtypes/wwe2k26-match-types.json` + `BANNON_2K26_MATCHTYPES.html` (9.4 KB) | **REGISTRY-ONLY / BRICK-OPEN-PR** (#174) — per-type rule VALUES MISSING (`MatchCreatorTables.jsfb` 73 KB, bf02 Tier 0) | Decode Tier 0 → `applyToMatch` | Per-type: rule values applied in a live match |
| Entrances (80 motions, 286 non-move motions, 225 titantrons, 1,179 light chases) | Registry `assets/creation/wwe2k26-entrance-registry.json` (147 KB) | **REGISTRY-ONLY** — entrance assignments MISSING (`EntranceListData.jsfb` 375 KB, `SuperStarTronSetup.jsfb` 19 KB, `VictoryListData.jsfb` 30 KB — all Tier 0 bf02) | Decode Tier 0 → `BANNON_ENTRANCE` / `BANNON_TRON` | Entrance plays end-to-end for one superstar |

### 2e. Textures / audio / video — mostly not extracted, nothing live

| Item | Status | Live-load path |
|---|---|---|
| Hi-res textures (bf51/bf80) + smaller textures (bf61/bf100) | **NOT-EXTRACTED** — unknown CAKs (see §0) | CAK extraction (one CAK at a time, 13–22 GB free each; `unarc` path proven: bf03 pulled in 17 min 2026-11-20) → WebP via `optimize_gltf --mode=texture` (KTX2 is **not** wired — WebP only) → deploy tree |
| 2K19 arena textures | In repo (`assets/reference/wwe2k19/textures/`) | Live via `BANNON_ARENA_2K` geometry brick (branch) — see §2b |
| WMXIX textures (1,167 PNGs), WM20, WM30 `.cak` | In hand (workspace / repo) | Reference only until a retarget build exists (YANM → ycg FK → Bannon Mixamo rig → clip JSON) |
| Videos (bf90: 219 `.bk2`, 5.45 GB — titantron/show videos + UI movies) | Catalogued, not extracted | Extract → transcode → `BANNON_TRON` / show graphics (theme select today, not per-screen pickers) |
| Audio (90 loose `.pck` sound banks, 27.16 GB; MusicList.jsfb 64 KB missing) | Catalogued, not decoded | `BANNON_JUKEBOX` exists in engine; track list missing — decode MusicList.jsfb (Tier 0-adjacent) |

## 3. What loads it live — the loader map (one line per loader)

| Loader / brick | File in repo | What it loads (by-name path) | Live on main? | Kill switch / fallback |
|---|---|---|---|---|
| `BANNON_K26` | End bricks of `BANNON_v150.src.html` (+ `.html`) | `assets/moves/2k26/clips-animit/<hash>.json` | **Yes** (PR #353) — chop only | AUTO falls back to procedural puppet if clip missing |
| `src/data/clipAnim2k26.ts` | `src/data/clipAnim2k26.ts` | Same clip JSONs (TS loader: fetch, track lookup, lerp/slerp) | Yes (loader exists; only chop is called live) | — |
| `BANNON_RING_2K` | `tools/ring/BANNON_RING_2K.html` | `assets/reference/wwe2k26/glb/arena/<name>.glb` (17 files, `GLB_DIR + name`) | **Yes** (PR #351) | `setEnabled(false)` → procedural ring |
| `BANNON_CROWD_2K` v1.1.0 | Brick in both HTML files (54,475 B) | Real 2K19 bowl GLBs for seat layout; procedural fans (no 2K26 crowd file exists to load) | **Yes** (embedded) — FIX 3 unverified | `setCrowdMode('kaykit')` → old box crowd |
| `BANNON_ARENA_2K` | Brick (2K19 sets) | `assets/reference/wwe2k19/glb/arenas/` + `assets/reference/wwe2k19/textures/` | **Branch only** (PR #188) | Procedural arena |
| `BANNON_CREATE_ARENA_2K26` | `tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html` | `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` (37 profiles) + `wwe2k26-arena-propsets.json` (88 PropsSets) | **Branch only** (PR #188) | `setEnabled(false)` → BUC fallback |
| `BANNON_CREATE_SHOW_2K26` | Brick (show creator) | `.showprofile` (Bannon-defined, 19 fields) + `BANNON_UNIVERSE` | **Branch only** (PR #188) | React `ShowCreator` compat entry |
| `BANNON_2K26_MODES.html` | `tools/bricks-2k26/BANNON_2K26_MODES.html` (13.3 KB) | `assets/modes/wwe2k26-modes-registry.json` (16.5 KB) | **Branch only** (PR #174) — standalone files, NOT appended to engine; `tools/bricks-2k26/append_bricks.py` appends them for the landing agent | — |
| `BANNON_2K26_CHAMPIONSHIPS.html` / `BANNON_2K26_MATCHTYPES.html` | `tools/bricks-2k26/` (12.1 KB / 9.4 KB) | Championship + match-type registries (§2d) | **Branch only** (PR #174) | — |
| `BANNON_GODWITHIN_ISLAND` v1.0.0 | `tools/godwithin-island/` | `assets/data/godwithin/island/` (637 KB compact tables from 408 decoded `.jsfb`) | **Branch only** (PR #196, plugs into PR #186) | — |
| `BANNON_UNIVERSE` / `BANNON_SEASON` / `BANNON_CAREER` / `BANNON_STORY` / `BANNON_CARDS` / `BANNON_JUKEBOX` / `BANNON_ENTRANCE` / `BANNON_TRON` / `BANNON_LIFE` | Engine systems (in `BANNON_v150.html`) | The wiring targets the 2K26 bricks hook into | **Yes** (engine systems, live) — but fed by Bannon data, not 2K26 values, until Tier 0 / Sdb land | — |
| `BANNON_DESK` | PR #371 branch (spliced after `BANNON_REF`) | `assets/data/commentary_teams.json` + seat GLBs | **Branch only** (PR #371 open) | Procedural suited figures first |
| `arena_reskin.ts` (`ReskinPlan`) | `src/data/arena_reskin.ts` | `assets/images/bannon_show_images.json` (73 slots, 17 brands) | **Yes** (pipeline exists) — target list only 6 arenas | — |

## 4. Verification gates — what "live" means, per batch (do not call it live before the gate)

1. **Decode proof** — exact bit consumption + finite samples (AnimIT standard: 124/124) for clips; walker output for `.jsfb` (registries 12/12, joins verified, e.g. OrionRewards type 8 = 113/113, type 11 = 17/17).
2. **FK / rig proof** — `rig2k_probe.cjs` (clip poses a real rigged body, J_Root on mat, feet 0.06–0.22 m, no crushed/folded body on clip end — the pose-ledger rule: clip owns bones it drives until it releases them).
3. **Play proof** — `k26_play_truth.cjs` (real match, CPU frozen, clip played through `BANNON_K26.play`, J_Root/J_Hips/J_Head/J_Foot sampled through the clip) and/or `ring_2k_truth.cjs` 68/68 + `rope_2k_truth.cjs` for ring work.
4. **Viewer proof** — side-by-side viewer PR #147: Bannon side plays **full-length** against its source clip (Gore proved the method; Bannon side was only a 0.43 s fragment — that is the bar).
5. **Live-match proof** — Toxin-vs-Locomotive (or the equivalent booked match) on the hosted build with the new move/arena/crowd in the same frame; damage lands, 0 page errors.
6. **Phone proof** — `phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`, save `report.json`: total tris, skinned, `census.groups` + heaviest, draws/frame, shader programs, fan count + quality, fighter/ref GLBs, stick-control time, attacks landing, page errors. **Blocked in this environment** (needs a real Bannon checkout + Playwright/Chromium + hosted build) — run on the VM / machine with the checkout, or the owner supplies `report.json`. **Do not claim any tris saving, animation wiring, or merge as done until a fresh census exists.** Baseline (Wave 5, stated): 617,185 tris / 77 skinned.
7. **Merge proof** — branch → PR → Mars review where required (#128, #130, #140, #147, #148, #352) → merge → `runtime-version.json` (Pages, once unfrozen) matches the merge commit, or hosted-build census proves it.

**CI/deploy status (do not present a merge as "in the playable build" until the gate in §4.7 passes):** CI down for billing; Pages frozen at run #213 (2026-10-14); `dist/` empty since 2026-10-08 (HANDOFF_CURRENT_WORK). Merging to `main` does **not** currently update the Pages PWA. Testable surface is the hosted VM build above, updated via the deploy tree, not via Pages. Owner-gated fix: make the repo public (free GitHub-hosted runners) or set up a self-hosted runner (`tools/ci/self-hosted-runner/`).

## 5. Ordered wiring — biggest live difference first

### Batch 0 — Gate (do first; blocks calling anything "in the build")
- Fresh `phone_play` census on `main` at head (VM). Re-check live PR state (#169/#170/#174/#178/#188/#196/#186/#352/#130/#147/#148/#128/#369/#371/#372) — the #309/#310/#311 discrepancy is settled by the PR API (all three **closed, merged True** 2026-11-22 05:04–05:17 UTC; do not block the queue on those numbers until the web-upgrade branch itself is re-checked). Owner: repo public or self-hosted runner (CI/Pages).
- **Deliverable:** baseline `report.json` + re-scored percent table (same method as §0).

### Batch 1 — Clips: idle/walk/run + next strikes live (biggest live difference — fighters stop being a chop puppet)
- Decode next batch on the VM: `pull-animit-*.sh` with `selection-all-verified.json`, **idle/walk/run loops first, then strikes** (HANDOFF_CURRENT_WORK order). Check VM disk first (bf03 was disk-gated at 5.0 GB free).
- Land per-clip JSON + refresh manifest; bake the way PR #352 did (150 baked STUDIO clips, `.jgz`, roles in `k26-clip-roles.json`).
- Wire **one move at a time** into `K26_AUTO` (after the chop): `rig2k_probe` → `k26_play_truth` → live match → `phone_play`. One move, one proof, one PR.
- **Deliverable:** locomotion is no longer frame 0 of a chop; 2–3 strikes playable in a live match.

### Batch 2 — Merge the seam + viewer (turns playable clips into fought moves)
- Merge #148 (2K19 root motion — the method; 138 PARTIAL → FULL) **or** its 2K26 equivalent, so moves travel across the ring instead of sliding in place.
- Merge #130 (M5 move-execution seam) after #117 merges + Mars reviews — lift/struggle/exertion gates; this is what makes a clip a *move*.
- Merge #147 (side-by-side viewer) — becomes the gate for every later move.
- Merge #352 (150 baked clips, data half), then the engine half that follows it.
- **Deliverable:** a wired move flows MoveID → `ExecuteWiredMove` → choreography + physics gates → resolved outcome.

### Batch 3 — Arenas live: profiles + PropsSets + steps (biggest visual live difference)
- Merge PR #188 bricks (`BANNON_ARENA_2K` + `BANNON_CREATE_ARENA_2K26` + `BANNON_CREATE_SHOW_2K26`) — or land them in that order if #188 must split. **This single merge takes the arena profiles from REGISTRY-ONLY to LIVE.**
- Merge PR #369 (steps from PropsSet Prop 32, re-based default per §2b) + add steps to `BANNON_RING_2K` (it currently places none) + creator moveability (`ring.steelSteps`, freely moveable, per owner decision).
- Raw arena: bake 23 skinned pieces to static, decimate ceiling/fence/fleetcenter, target ≤30k, 0 skinned.
- **Deliverable:** pick a real 2K26 profile in the game, play a match in it, steps in the measured 2K26 place, crowd at the profile's barricade line.

### Batch 4 — Tier 0 decodes (cheapest unlock in the program, ~1.1 MB, already extracted)
- `UniverseData.jsfb` (238 KB) → Universe values into `BANNON_UNIVERSE`.
- `MatchCreatorTables.jsfb` (73 KB) → per-type rule values into `applyToMatch`.
- `TeamsTable.jsfb` (14 KB) → stables/tag teams.
- `EntranceListData.jsfb` (375 KB) + `SuperStarTronSetup.jsfb` (19 KB) + `VictoryListData.jsfb` (30 KB) → entrance assignments into `BANNON_ENTRANCE`/`BANNON_TRON`.
- `GMMode/stars.jsfb` (59 KB) + DCGs → MyGM values.
- Tool: `.jsfb` walker from PR #197 (`tools/2k26-pull-tiers/jsfb-walk.js`); land as compact JSONs next to `assets/data/godwithin/island/` pattern.
- **Deliverable:** Universe, match types, entrances and MyGM stop being structure-only (score 1 → 2 in the §1.2 table for those systems).

### Batch 5 — Shows: merge the two show creators + ship the 7 weekly shows
- Merge React `ShowCreator.tsx` (PR #170) + `BANNON_CREATE_SHOW_2K26` into one editor; keep `.showprofile` round-trip (48 checks green) + `bannon_show_v1` compat upsert.
- Ship one `.showprofile` + arena + reskin plan per weekly show (§2d), each proven by RUN SHOW (live match 1) + SIM SHOW.
- Then the other 10 brands' shows (owner names the weekly shows first) + book supercards/PLEs as event shows.
- **Deliverable:** every promotion in §4 of `bannon-2k26-show-universe-island.md` has a show that RUNs and SIMs on the hosted build.

### Batch 6 — Island values + Sdb (the two hard decodes)
- Sdb first: crack or find already-decrypted `ENG_Orion.sdb` + 12 main `.sdb` (check sibling lane's result before starting fresh work) — without it there are no dialogue words anywhere and no belt/move/UI names.
- Pull NO SOURCE Island files: `Orion/Quests/Story_*.jsfb` (16), `QuestStoryLines.jsfb`, Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips, `Subtitle_Orion.jsfb` (not found in any extracted subset — needs further CAK extraction).
- Wire into `BANNON_GODWITHIN_ISLAND` (PR #196, on PR #186); replace stand-ins with real values where files earn them, keep the "Bannon assignment" label where they do not.
- **Deliverable:** a Chapter 1 questline per faction completable through play, with a real reward unlock.

### Batch 7 — Characters + crowd + ring decimation (the tris batches — run in parallel with Batches 1–6, proven by the same census)
- Fighters/ref: `decimate_rigs.cjs --target 18000`, skinqa + validate, Toxin-vs-Locomotive probe; 16-influence re-conversion wave + twist-helper driver.
- Ring: per-mesh dump of the reference set first, then rope 4,064 → 400/span, barricade 48,448 → 8,000, turnbuckles/posts headroom; ring ≤40k. **Do not decimate mat (464 tris) or floor (1,197 tris).** `optimize_gltf.cjs --mode=simplify` (meshopt, error 0.001, lockBorder true) — 0 invocations in repo, unproven; `lod_chain.py` drops skinning — never use on rope/skinned files.
- Crowd/fans: verify FIX 3 via census; if absent land it, if present drop desktop medium → low; far-fan impostors; re-place far crowd to barricade line (6.2 m sides / 8.5–8.6 m front/back); resolve −Z vs −X stage axis. All 5 approved fan steps (`bannon-fans-implementation-plan.md`).
- **Deliverable:** `phone_play` total ≤ ~150k tris, skinned = wrestlers + ref, <60 shader programs (hosted census was 75).

### Batch 8 — The rest of the extraction (raises the ceiling, not the live count)
- Disk relief + 7 unknown CAKs, one at a time (13–22 GB free each; `unarc` path proven, 17 min for bf03). Community identification first (PortIT `CakeSource.cs`); no hand-rolled CAK parsing — use Aurora CAK Foundry / BakeIT.Core.
- 4,779-clip decode run (Batch 1 at full scale), VPW2 NPY conversion, Tekken receiver pairing, WE Animator-clip pipeline (new), KoC2 MVS crack (last).
- **Deliverable:** re-scored COVERAGE table — mapped % up, extracted % up, decoded % up; live % moves only when a batch above wires it in.

## 6. Deploy rule — the one that has already bitten twice

**Measured (HANDOFF_CURRENT_WORK wave 5, verified in repo 2026-11-22):** the deploy tree ships only literally-named files. Any asset loaded BY NAME at runtime must be added to **BOTH** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs`, or it works locally (harness serves the repo) and **404s on phone**.

Verified in this investigation, `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` already lists (so these dirs are covered for the VM deploy):
```
"assets/moves/clips", "assets/mocap",
"assets/reference/wwe2k26/glb/arena", "assets/reference/wwe2k26/arenas",
"assets/moves/2k26/clips-animit",
"assets/reference/wwe2k19/glb/arenas", "assets/reference/wwe2k19/textures",
"assets/reference/defjam-vendetta-recomp/six-sided-ring"
```
`scripts/bundle_apk_assets.cjs` lists the same set (verified via `search_code`: "Loaded BY NAME at runtime … the real 2K26 ring kit, the 2K26 arena profiles, the decoded 2K26 clips BANNON_K26 plays, the 2K19 arenas + textures, the six-sided ring").

**Every new batch must pass this check before it is called "in the build":**
- New clip batch → `assets/moves/2k26/clips-animit` is already in both lists — confirm, do not assume, at PR time.
- New arena/character/texture dir → add its path to **both** lists in the same PR that adds the files. One list only = phone 404 (the Wave 5 regression, twice).
- New Island/show data dir (e.g. `assets/data/godwithin/`, `assets/modes/`, `assets/shows/`, `assets/creation/`, `assets/matchtypes/`) → check whether the literal-path scan in `build_deploy_tree.py` (`REF_RE`, extensions glb/json/png/js/mp4/webm) picks it up; if the loader reads it by name, add it to `WHOLE_DIRS` in both files.
- Verify on the hosted build, not locally: `phone_play` census + look-check that the asset is present in the frame (ring kit visible, clip playing, profile applied). A local harness pass is not a deploy pass.

## 7. What is NOT part of "wire it live" — do not wire these as if they were 2K26 data

- **Live-service-only systems** (MyFACTION card server, online play, Store/DLC purchases, locker codes, Community Creations upload/download): Bannon offline equivalents by design (`BANNON_CARDS`, localStorage saves). Do not plan server replication.
- **`.showprofile`**: Bannon-defined (19 fields), modelled on `.arenaprofile`. There is no 2K format to extract — the extraction target is `CreateShow/` (42 files) + `ShowPresentation.jsfb` + UI screen files.
- **2K26 arena profiles are NOT CAK data** (COVERAGE.md §5.6): the 37 profiles are community mod-pack files (byRev FREE PACK, ERAS 26 V4, T-MAX JCW Lunacy, WM42 MF, GM Construct). Real, decoded, useful — but do not present them as extracted CAK geometry.
- **The 7 unknown CAKs**: no file in them is "in the repo" yet. Wiring cannot start on their contents until Batch 8 maps them.
- **No-licence / do-not-copy items** (from the SDKs lanes): VPW2 decomp (no licence — reference only), Tekken 6 recomp (no licence at all), 2K16 recomp (no top-level licence), UPW animations (reported as extracted from other companies' titles — do-not-copy), PSXRecomp (GitHub NOASSERTION; repo's own LICENSE states PolyForm Noncommercial 1.0.0 — build-machine tool use, non-commercial only, do not vendor as if MIT/Apache/GPL).

## 8. Open owner decisions that gate batches above (do not guess these)

1. Weekly show names for the 10 brands without one (AWE, BANNON, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING) — Batch 5.
2. Six-sided assignments beyond LUCHA (owner-confirmed): BANNON vs RISING vs SHINOBI — the artifact builder used LUCHA/RISING/SHINOBI; the proposal file used LUCHA/BANNON/SHINOBI. Owner to confirm or correct — Batch 3.
3. Eight-sided ring: OCTAGON (proposed) vs IRONDOJO (artifact builder's choice) — Batch 3.
4. Steps left/right label mapping (Y+ hardcam / Y− announce = "left" walking from the ramp?) — Batch 3.
5. Active-ragdoll dial: Option A (current blend, safest on phone) vs Option B (Neckbreaker direction, physics on every grapple/slam/strike) — Batch 1/2 follow-up.
6. Escape system: pick exactly one — button-mash / timed-press / reversal meter — Batch 2.
7. The 6 canon companies' names/palettes (`docs/ARENA_MAP_WWE.md` — pending) — no show can be branded for them until named.
8. Repo public vs self-hosted runner (CI/Pages) — Batch 0, owner-only.
9. Steam login for prowrestlingmods.io (browser task waiting) — 6 mod packs still HTML warning pages (alt belts, AudienceLab, Golden Modders, Hell in a Cell, Colosseum, TLC 2009); 3 are now real archives (arenas-free-pack 533 MB, eras-2k26 533 MB, WM42 90 MB).

## 9. Re-score table — copy this into the PR / CHECKPOINT after each batch

| Measure | Baseline 2026-11-22 | After Batch __ |
|---|---|---|
| Mapped (files / GB) | 52,119 / 60.71 GB = 38.5% (upper bound) | |
| Extracted | 7,100 / 2.90 GB = ≤1.8% | |
| Decoded + verified | ~0.36 GB = ≤0.2% | |
| Clips live in a match (of 97 landed) | 1 (chop 4662) | |
| Clips decoded (of 4,829 records) | 169 | |
| Show/Universe/Island systems at score 2 (of 28) | 0 | |
| Arena profiles live (of 37) | 0 (brick on open PR #188) | |
| Merged into `muse/web-upgrade` (2K26) | 0% at 2026-11-20 audit; #351/#353/#355 merged to `main` since — re-check | |
| `phone_play` total tris / skinned / shader programs | 617,185 / 77 / 75 (Wave 5, stated — no `report.json` in repo) | |
| Source files literally loaded by engine | ~0.3% (522 / ~195,000) | |

## Sources

- `docs/2K26-COVERAGE.md` (2026-11-20, v1.06) — mapped/extracted/decoded percents, CAK table, per-category table; branch `muse/2k26-boltin-coverage`, PR vs `muse/web-upgrade`, no merge
- `docs/coverage/COVERAGE_AUDIT.md` — content-surface ~8% overall, 2K26 ~10% "style/parity only, zero 2K26 data live", strict floor ~0.3%
- `docs/HANDOFF_CURRENT_WORK.md` — BANNON_K26 (wave 3), owed (a)(b)(c), ring kit (PR #351), CI-down/Pages-frozen, open-work list
- `docs/2K26-CLIPS-ANIMIT.md` — 169 decoded / 97 landed, AnimIT decoder, format, verification, landed families
- `tools/2k26-clips-animit/selection-all-verified.json` — 932 verified moves, 4,829 clip records, 4,779 not yet decoded
- `docs/2K26-RING.md` + `tools/ring/BANNON_RING_2K.html` + `tools/harness/ring_2k_truth.cjs` (68/68)
- `docs/2K26_ARENAS.md` — 37 profiles, PropsSets, hex rings
- `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` (verified in this investigation) + `scripts/bundle_apk_assets.cjs` (verified via `search_code`)
- `src/data/clipAnim2k26.ts` — TS clip loader
- `docs/crowd/CROWD_SOURCE.md` — BANNON_CROWD_2K v1.1.0, 2K19 bowl profiles, FIX 3 unverified
- PRs: #351 (ring kit, merged), #353 (BANNON_K26, merged), #355 (deploy fix, merged), #352 (150 baked clips, open), #130 (M5 seam, open, stacked on #117), #147 (viewer, open), #148 (root motion, open), #128 (VPW2, open), #188 (arena+show, open), #174 (everything sweep, open), #169/#170 (open), #196 (Island fold-in, open, on #186), #369 (steps PropsSet, open), #371 (commentary desk, open), #372 (lane records, open); #309/#310/#311 closed, merged True 2026-11-22 (PR API)
- `~/workspace/bannon-2k26-show-universe-island.md` (§1.2 28-system score table, §5 blockers, §6 phases), `bannon-animations-plan.md`, `bannon-creator-freedom.md`, `bannon-ring-kit-plan.md`, `bannon-crowd-plan.md`, `bannon-tris-file-table.md`, `bannon-617k-tris-plan.md`, `bannon-fans-implementation-plan.md`
