# Bannon — WWE 2K26: what is still NOT done (gap audit)

- **Date:** 2026-11-22, audit run ~16:33–17:00 EST (~21:33–22:00 UTC)
- **Repo:** `mhvnsnt/Bannon` (private)
- **Method:** read-only. Read the workspace plan files listed in Sources, then re-verified live via the GitHub connector (`list_pull_requests` open, `list_commits` on `main` + `muse/web-upgrade`, `pull_request_read` for each named PR, `search_code` for the append check). No repo writes, no PRs, no clones. No collision with the parallel expanded match-types wiring lane.
- **Scope:** WWE 2K26 only. Other games (2K19, VPW2, Tekken, KoC2, TNA, Def Jam) appear only where a 2K26 item depends on them or shares a lane.

## 0. Live re-baseline — what moved since the plan files were written

The plan files were baselined at head `eb352e4` (PR #357, merged 2026-11-22 16:45 UTC), open PRs 27–28. **All three of those numbers are now stale.**

| Check | Plan files said | Live now (2026-11-22 ~21:30 UTC) |
|---|---|---|
| `main` head | `eb352e4` | `eb352e4` — **unchanged** (PR #357, 2026-11-22 16:45 UTC) |
| `muse/web-upgrade` head | `eb352e4` (= main) | **`3e65f2a` — MOVED.** Merge PR #385 (2K26 full model audit — wave 2), 2026-11-22 21:10 UTC. **The "main = web-upgrade" claim is now FALSE.** Web-upgrade is ahead of main by ~20 merges. |
| Open PRs | 27–28 | **21 open** (20 open + #382 DRAFT — full list in §0.1; count from `list_pull_requests` open, perPage 100) |
| A2 merge queue (#369 → #352 → #356, then #358/#371/#372/#374/#375) | All open | **All 9 MERGED into `muse/web-upgrade`** (see §0.2). A2 as a merge queue is DONE. What is NOT done is the append + the main sync + phone proof (see §0.3). |
| New merges since `eb352e4` | — | #385 model audit wave 2, #384 bf01 create-a-moveset layouts + .mcd handoff, #383/#381/#379 lane-B records, #380 physics-reconcile, #378 universal-rig plan, #377 heal-quarantine fix, #364 John Ford face/hair fix, #345 handoff docs — all into `muse/web-upgrade` only, **not** into `main`. |

### 0.1 Open PRs live (21)

#116 W1 fixes · #118 P5–P9 systems · #120 UE wiring · #121 2K19 GLBs · #123 UVPW reverse-engineering · #130 M5 move-execution seam · #140 WE match engine · #144 physics wire-up · #147 side-by-side viewer · #148 J_Hips root motion · #166 universal console · #198 Joemashups 2K26 mods (23 free mods) · #229 creator v8 · #237 license rule · #241 V2 playtest fixes · #270/#272 moveset creator v9/v9.1 · #359 creator renders + 2K26-first switcher · #382 TNA Impact PS2 (DRAFT) · #386 Tripo #1 · #387 commentary-desk seat fix (follow-up to merged #371).

### 0.2 Named-PR status, verified live via `pull_request_read`

| PR | Title (short) | State | Merged at (UTC) |
|---|---|---|---|
| #352 | 2K26 combat data: 150 baked clips from the 97 landed AnimIT clips | **closed, merged True** | 2026-11-22 19:51:19 |
| #356 | 2K26 FitGirl: bakedfile02 + bakedfile50 CAKs (lane k) | **closed, merged True** | 2026-11-22 19:53:04 |
| #358 | 2K26 full model audit — wave 1 (936 charIds) | **closed, merged True** | 2026-11-22 18:53:30 |
| #369 | Ring steps: place both from the 2K26 PropsSet data | **closed, merged True** | 2026-11-22 19:59:20 |
| #371 | Commentary desk: Cole / Callahan / Graves | **closed, merged True** | 2026-11-22 19:57:54 |
| #372 | Lane B records: disk-cleanup-round2 (335 files) | **closed, merged True** | 2026-11-22 19:54:42 |
| #374 | 2K26 fg-04 launcher layer: exe + decodable data (lane k) | **closed, merged True** | 2026-11-22 19:56:16 |
| #375 | Audio v4: 8 more commentary lines (pool 20 → 28) | **closed, merged True** | 2026-11-22 18:46:55 |
| #376 | docs/HANDOFF_2K26_100_PERCENT.md + CHECKPOINT.md | **closed, merged True** | 2026-11-22 19:42:10 |
| #382 | VM sweep: TNA Impact PS2 (3.5 GB rar, split) | **open, DRAFT, not merged** | — (36 binary pieces still pending VM git push) |
| #130 | M5: move-execution seam | **open, not merged** | — (base `muse/w5-northstars-wiring`) |
| #147 | Side-by-side move viewer + Gore proof | **open, not merged** | — (base `muse/k2-2k-move-study`) |
| #148 | ik/2k: J_Hips root motion, 138 PARTIAL → FULL | **open, not merged** | — (base `muse/k2-2k-move-study`) |

### 0.3 The new headline gap: merged-to-web-upgrade ≠ in main ≠ live

1. **The append is still not done on `main`.** `search_code` (index pinned to main head `eb352e4`) returns `BANNON_CREATE_SHOW_2K26` 10 hits and `BANNON_2K26_MODES` 21 hits, all under `tools/` + docs + harnesses — **not** in `BANNON_v150.html` / `BANNON_v150.src.html`. Same finding as the plan files, unchanged.
2. **Append status on web-upgrade head `3e65f2a` was NOT verified by this lane** — the code-search index returns main-head refs, so it cannot speak for web-upgrade. Do not claim the append has or has not run there without a checkout read.
3. **Main is now behind web-upgrade.** Everything merged since 16:45 UTC (including #352/#356/#369/#371/#374/#385/#384) exists in `muse/web-upgrade` only. Until web-upgrade is merged/fast-forwarded into `main` (or the hosted build is built from web-upgrade), the owner-played build does not contain any of it.
4. **#371 merged but the desk still does not load.** New open PR #387 (2026-11-22 21:33 UTC) is a re-splice fixing a field-name mismatch #371 shipped with (`key/url/label/height` vs `bannon_key/model_url/working_label/height_m` in `assets/data/commentary_teams.json`) — Cole/Graves GLBs never loaded, seats stayed procedural. So "desk merged" ≠ "desk live". #387 is the fix to merge next.
5. **Two new merges need verification before they move any number:** #385 wave 2 model audit ("SDB name join: 247 slots unmasked") and #384 bf01 create-a-moveset layouts + .mcd handoff. Neither was re-read in this lane. The 247-slot SDB name join is **not** the same as "Sdb decoded" — verify whether it is a name-join table or a partial crack before citing it as Sdb progress.

## 1. Re-scored percent table (carried, not re-invented)

Source of every number: `docs/2K26-COVERAGE.md` v1.06 (2026-11-20) + the execution re-baseline (~13:45 ET 2026-11-22). **No new coverage audit has landed, so no number below has been moved by this audit** — but the facts underneath have changed (§0), so the extracted/decoded rows are now understated and a re-audit is owed after the next batch.

| Measure | Value | Status / note |
|---|---|---|
| Content % (2K26 content-surface) | ~10% (style/parity) | Unchanged; no new audit |
| Structure % (28 systems, score ≥1) | 12/28 ≈ 43% | Unchanged; no system moved to score 2 |
| Files % mapped | 38.5% (52,119 files / 60.71 GB, upper bound; 61% of bytes unmapped) | Unchanged; v1.06 |
| Files % extracted | ≤1.8% (7,100 files / 2.90 GB) | **STALE — understated.** #356 (bf02+bf50 CAKs) and #374 (fg-04, 166 files, ~785 MB) have since merged into web-upgrade. Re-audit owed; do not quote ≤1.8% as current without it. |
| Files % decoded + verified | ≤0.2% (~0.36 GB) | **STALE — understated.** #352 (150 baked clips), #384 (bf01 moveset layouts), #385 (wave-2 audit) merged since. Re-audit owed. |
| Code % (systems at score 2, values decoded + wired + playable) | 0/28 | Unchanged |
| Appended / live % (bricks in `BANNON_v150.html` on main) | 0% | Unchanged on main (verified §0.3.1); web-upgrade head not verified |
| Strict floor (source files literally loaded by engine) | ~0.3% (522 / ~195,000) | Unchanged; v1.06 |
| Live footholds (already in the engine on main) | 2: ring kit (PR #351) + chop clip 4662 (PR #353) | Unchanged |
| Clips live in a match (of 97 landed) | 1 (chop 4662 'Reach – Chop', 138f, 73 tracks) | Unchanged; #352 data merged, engine half #130 still open |
| Clips decoded (of 4,829 records) | 169 (932 verified moves, 4,779 not yet decoded) | Unchanged in the files; #352's 150 baked clips are a *baked* set, not new decodes — do not add them to 169 |
| Arena profiles live (of 37) | 0 (brick on merged PR #188, not appended) | Unchanged on main |
| Open PRs | 21 (was 28 at ~13:45 ET) | Live count §0.1 |
| `phone_play` baseline | 617,185 tris / 77 skinned / 75 shader programs (Wave 5, stated — no `report.json` in repo) | Unchanged; no fresh census exists |

**"100%" still requires all five** (handoff §1): content 28/28 at score 2 (or offline equivalent for live-service-only), structure 28/28 with values in, files 100% (every CAK catalogued, extracted, decoded or explicitly marked), code 100% (every brick appended + proven on hosted build), every one of 17 promotions with a show that RUNs and SIMs. None holds yet.

## 2. Gap tables — per item: status, source file/path, next step, classification

Classification: **VM-only** = can only run where the extraction/checkout lives (Oracle VM) · **Blocked** = waiting on a tool, login, rate limit, or another lane · **Owner decision** = only the owner can call it · **Doable here** = this workspace / a generic lane can do it now.

### (a) Shows / Universe / Island / MyGM / MyRISE / Showcase — the 28 systems

Score: 0 = missing, 1 = structure/registry exists, 2 = values decoded + wired + playable. Totals unchanged: **12 at 1, 0 at 2, 16 at 0.**

| # | System | Score | Status | Source file / path | Next step | Class |
|---|---|---|---|---|---|---|
| 1 | Create-A-Show (9 sections) | 1 | Editor mirrors all 9 sections; no real 2K26 show data file in hand; `.showprofile` is Bannon-defined (19 fields), no 2K format exists | `tools/wwe2k26/bricks/BANNON_CREATE_SHOW_2K26.html` (PR #188 merged, not appended); `CreateShow/` 42 files + `ShowPresentation.jsfb` catalogued, not extracted | A1 decode → extract `CreateShow/` + screen files → append brick → merge React `ShowCreator.tsx` (6 sections, PR #170 merged) into one editor | VM-only (extract/decode); append doable on VM checkout |
| 2 | Universe (167 story actions) | 1 | 167 UNI_Action inventoried + registry + brick drives `BANNON_UNIVERSE.rivalry`; `UniverseData.jsfb` 238 KB missing; subtitles missing | `assets/modes/wwe2k26-modes-registry.json`; `tools/bricks-2k26/BANNON_2K26_MODES.html` (PR #174 merged, not appended) | A1: decode `UniverseData.jsfb` (bf02, Tier 0) → wire values into `BANNON_UNIVERSE`; extract+decode `Subtitle_Universe.jsfb` 118 KB (bf01) | VM-only |
| 3 | Universe Wizard | 0 | None in Bannon | — (2K26 feature, new) | Build Bannon-original on 2K26 structure, after UniverseData decode | Doable here (build-only) once A1 lands |
| 4 | WWE Draft | 0 | None in Bannon | — (2K26 feature, new; max 8 drafted/playthrough) | Build Bannon-original on 2K26 structure, after UniverseData decode | Doable here (build-only) once A1 lands |
| 5 | Watch Show mode | 0 | None in Bannon | — (2K26 feature, new) | Build Bannon-original on 2K26 structure | Doable here (build-only) |
| 6 | Promos (11 files) | 1 | Structure wired; `Subtitle_Promo.jsfb` 329 KB missing (biggest subtitle file) | Modes registry + brick (PR #174) | Extract + decode `Subtitle_Promo.jsfb` | VM-only (extract) |
| 7 | MyGM (30 tables) | 1 | 30 tables inventoried; values in unextracted `.jsfb` missing; stars/DCGs missing (bf02) | Modes registry; `GMMode/stars.jsfb` 59 KB + `GMMode/DCGs/` (bf02, Tier 0); Dramas table 358 KB | A1: decode stars/DCGs → wire 30 tables into Bannon GM system (50-week season, Power Cards toggleable, GMs → Promoters) | VM-only |
| 8 | MyRISE (2,451 files) | 1 | Structure wired, maps onto `BANNON_CAREER` + `BANNON_STORY`; chapter contents missing; `Subtitle_Career.jsfb` 19 KB missing | Modes registry + brick | Decode chapter contents → map onto Career/Story Acts (2 division-based storylines) | VM-only (extract/decode) |
| 9 | Showcase: Punked (89 files) | 1 | Structure wired; ShowcaseMaster/Config values missing; `Subtitle_Showcase.jsfb` 17 KB missing | Modes registry + brick | Decode Master/Config → build Punked-equivalent structure with Bannon canon subject | VM-only (decode); **Owner decision** (canon subject) |
| 10 | MyFACTION (757 UI paths) | 1 | Structure wired; Bannon equivalent `BANNON_CARDS` (offline); card values missing | Modes registry + brick; MyF files unextracted | Extract MyF card-value files → feed `BANNON_CARDS`; Quick Swap as Bannon team mode; no server replication | VM-only (extract); offline equivalent doable here |
| 11 | Tournament (16 files) | 1 | Structure wired; flow/values missing | Modes registry + brick; `TournamentFlow_Screens` + MatchOptions/Values catalogued | Extract TournamentFlow files → build bracket flow | VM-only (extract) |
| 12 | The Island / Orion (808 files) | 1 | 408 `.jsfb` decoded (registries 12/12, OrionRewards 861 rows); quest `Story_*.jsfb` NO SOURCE; Sdb blocked (encrypted); ranks/towers/events/badges NO SOURCE | `assets/data/godwithin/island/` (637 KB compact tables); `BANNON_GODWITHIN_ISLAND` v1.0.0 (PR #196 merged, not appended) | Append Island brick; Sdb first (check sibling lane); pull NO SOURCE files (`Story_*.jsfb` ×16, `QuestStoryLines.jsfb`, Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips, `Subtitle_Orion.jsfb` — not found in any extracted subset) | VM-only (extract/decode); **Blocked** (Sdb encryption) |
| 13 | Performance Center (13 drills) | 1 | List wired; drill contents missing | Modes registry + brick | Extract drill contents → `BANNON_WARM` / The Training Ground | VM-only (extract) |
| 14 | GhostWriter story system (22 files) | 0 | Missing entirely — highest value for God Within story work | Documented table structure only (CameraPresets, Locations, MatchIDs, StorySystemAnimations) | Extract + decode first (22 files, small); rebuild Bannon equivalent on documented structure ONLY if extraction fails | VM-only (extract); build-only fallback doable here |
| 15 | Cutscene engine (12,728 files) | 1 | Refs wired; assembly contents missing | CutsceneAssembly 3,610 files + Cdef/Csa databases | Extract assembly contents | VM-only (extract; disk-gated) |
| 16 | Highlight Reel (189 files) | 1 | Refs wired; contents missing | Reel files catalogued | Extract reel file contents | VM-only (extract) |
| 17 | Jukebox / music | 1 | Engine has `BANNON_JUKEBOX`; track list missing (`MusicList.jsfb` 64 KB) | `MusicList.jsfb` catalogued, not extracted | Decode `MusicList.jsfb` → track list into `BANNON_JUKEBOX` | VM-only (extract/decode) |
| 18 | Championships + MITB (99 belts) | 1 | Registry wired; belt display names missing (Sdb); belt art/geometry missing (2.3 GB in bf01/02/03) | `assets/creation/wwe2k26-championship-registry.json`; `BANNON_2K26_CHAMPIONSHIPS.html` (PR #174 merged, not appended) | Sdb for names; bf01/02/03 extraction for art/geometry | **Blocked** (Sdb); VM-only (extract 2.3 GB) |
| 19 | Match types (33) + rules | 1 | 33 types wired; per-type rule VALUES missing (`MatchCreatorTables.jsfb` 73 KB, bf02 Tier 0) | `assets/matchtypes/wwe2k26-match-types.json`; `BANNON_2K26_MATCHTYPES.html` (PR #174 merged, not appended) | A1: decode `MatchCreatorTables.jsfb` → wire values into `applyToMatch` | VM-only |
| 20 | Stables / tag teams | 0 | `TeamsTable.jsfb` 14 KB missing (bf02 Tier 0) | bf02 on VM | A1: decode `TeamsTable.jsfb` | VM-only |
| 21 | MyStats | 0 | `MyStats_Database.db` 139 KB missing | Catalogued, not extracted | Extract + decode | VM-only |
| 22 | Director (camera) | 0 | `director2_wwe.iff` 1.78 MB missing | Catalogued, not extracted | Extract + decode | VM-only |
| 23 | Post effects / palettes | 0 | Missing (bf01) | bf01, not extracted | Extract (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter…) | VM-only |
| 24 | Hide/culling | 0 | HideCtrlData 6.8 MB missing | Catalogued, not extracted | Extract + decode | VM-only |
| 25 | Tutorials / FTUE | 0 | `TutorialModes.jsfb` + FTUE subtitles missing | Catalogued, not extracted | Extract + decode | VM-only |
| 26 | Community Creations (27 files) | 0 | Category data reusable; upload/download live-service — Bannon offline equivalent | Category files catalogued | Pull category data offline; keep local `.json` export/import | Doable here (offline equivalent); live-service part not replicable by design |
| 27 | Online (94 files) | 0 | Live-service; rule/lobby config tables reusable offline, not yet pulled | 9 online match-data files catalogued | Pull config tables offline only; no server replication | Doable here (offline tables); server part not replicable by design |
| 28 | String DBs (Sdb, 12 + 6 Orion) | 0 | 12 extracted, 0 decoded — encrypted (whole-file outer layer); unlocks move names (5,596 TBD + 887 unnamed), belt names, all UI strings, entrance motion names, Island dialogue words | Extracted `.sdb` files on VM | Check sibling SDB lane first; verify what #385's "SDB name join: 247 slots unmasked" actually unmasked; else crack outer layer of owner's own files or find community-decrypted copy | **Blocked** (encryption; sibling lane) |

**Shows per promotion (part of (a), "every promotion has a show"):** 7 weekly shows defined (Book 5 verbatim names) — MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE — **0 shipped** (no `.showprofile` + arena + reskin proven by RUN SHOW + SIM SHOW on hosted build yet). Other 10 brands' weekly show names (AWE, BANNON, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING) do not exist in the repo — **Owner decision**. Supercards/PLEs as event shows (Life in Limbo, Ascension Tournament, Tower of Babel, THE CRASH, King of the Pit, The Last Bell & Kayfabe Protocol) — same `.showprofile` structure, flagged as events, not yet built. Show-creator merge (React 6-section `ShowCreator.tsx` vs in-engine 9-section `BANNON_CREATE_SHOW_2K26`) — not done. Reskin target list covers 6 arenas, not 17 brands — extending it is step 1; boot arena `RAW_2K` → BUC is top priority.

### (b) Clips / animations

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| 97 landed AnimIT clips (26 motions, 71.1 MB), 169 decoded | In repo, decoded + verified (exact bit consumption 124/124); only 1 live in a match | `assets/moves/2k26/clips-animit/`; `tools/2k26-clips-animit/selection-all-verified.json` | Wire one move at a time into `K26_AUTO` (idle/walk/run first, then strikes) — one move, one proof, one PR | Doable here (wiring) after seam merges; decode runs VM-only |
| 150 baked STUDIO clips (`.jgz` 9.20 MB; JSON 59.95 MB) | **MERGED — PR #352 (2026-11-22 19:51 UTC) into web-upgrade.** Data half only; not live, not in main yet | `assets/moves/clips/K26_<MOTION>_<ROLE>_<HASH8>` + `k26-clip-roles.json` | Engine half via #130 seam + `BANNON_K26` AUTO; append + phone proof | **Blocked** on #130 (open) |
| 4,779 undecoded clips (of 4,829 records; 932 verified moves) | Not decoded; selection only in repo | `selection-all-verified.json` | Full decode run on VM (`pull-animit-*.sh`, .NET harness, `.clips` banks in hand); idle/walk/run first | VM-only |
| Paired moves (attacker + receiver, J_Opponent) | Not live; receiver variants in clip data, told apart by FK only | Clip data (4,829 records) | Paired playback aligned by attacker clip's J_Opponent track; engine attack timing driven by clip impact frame | Doable here (build) after #130/#147; dive-clip gap (`poseDive` procedural, Frog Splash data-only) and submission gap (no `poseHold`/`poseSub`) still open |
| Move-execution seam (clip → fought move) | **Open PR #130** (M5, stacked on #117), Mars review required | `muse/m5-physics-seam` → base `muse/w5-northstars-wiring` | Merge #130 after #117 + Mars review | **Blocked** (review + base PR) |
| Root motion (J_Hips) | **Open PR #148** — 138 PARTIAL → FULL | `muse/jhips-root-motion` → base `muse/k2-2k-move-study` | Merge #148 (method for 2K19 root motion; 2K26 equivalent still needed) | **Blocked** (open PR, review) |
| Side-by-side viewer (move gate) | **Open PR #147** — Bannon side proved only as 0.43 s Gore fragment, not full-length | `muse/side-by-side-viewer` → base `muse/k2-2k-move-study` | Merge #147; becomes the gate for every later move | **Blocked** (open PR) |
| 2K19 clips (973 Bannon-format + 279 YANM) | Partly live (973-clip bank is the engine's existing bank); YANM retarget is the gap | `assets/moves/clips/*.json` | #148 + #147 | **Blocked** on #148/#147 |
| VPW2 (14,118 moves, 6,291 clips) | Not live; PR #128 open (no merge, Mars reviews first) | `assets/moves/vpw2/` (98 per-wrestler JSONs) | Merge review → NPY → Bannon clip conversion for the 1,101 used clips | **Blocked** (review) |
| Tekken (383 clips, all PARTIAL) | Partly live (registry moves wire Tekken clips to Tekken registry moves); no clip mapped to a named Bannon library move | `assets/moves/ik/tekken/` | Receiver pairing (AKI P1/P2 pairs, WMXIX, authored reactions) + restore root x/z (converter v1 drops it) | Doable here (build) |
| KoC2 | Not live — 0 decoded | `assets/moves/ik/koc2/` README + manifest only | MVS bitstream crack first (longest pole, do last) | **Blocked** (crack) |
| Only-1-live-clip headline | Chop 4662 is the only clip live in a match; stance = frame 0 of that chop | `BANNON_K26.play` via `K26_AUTO` (PR #353 merged) | Batch 1: idle/walk/run + next strikes live (see execution §5 Batch 1) | Doable here once #130 lands |

### (c) Arenas (37 profiles, 88 PropsSets, steps)

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| 37 real `.arenaprofile` arenas | In repo as data only; brick merged (#188) but **not appended, 0 live** | `assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json` (94,566 B); `BANNON_CREATE_ARENA_2K26` brick | Append brick (A3) → pick-to-apply playable; 35/37 map onto 2K19 GLB sets, 2 procedural | Append doable on VM checkout |
| 88 arena PropsSets (incl. Prop 32 stairs) | Decoded in repo; **steps default now MERGED — PR #369 (2026-11-22 19:59 UTC) into web-upgrade** | `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` | Append + phone proof; live climb-in test; resolve stage-side label mapping (−Z vs −X stage-axis conflict still unresolved — do NOT label corners "stage/announce" in UI until checked) | Merged; live proof VM-only; label check **Owner decision**-adjacent (mapping check, not a guess) |
| Steps in the live ring | `BANNON_RING_2K` places **no steps at all** on main; #369's placement is merged to web-upgrade only | `tools/ring/BANNON_RING_2K.html` | Add steps to `BANNON_RING_2K` (two staircases, 3 treads, (+3.044, 0, ±3.044) m, yaw 45°/135°, tall end toward ring centre) + creator moveability (`ring.steelSteps`, freely moveable) | Doable here (build) after web-upgrade → main sync |
| 2K26 arena geometry (`.cak` geometry, not profiles) | **Not extracted** — disk-blocked | Lives in unextracted CAKs | CAK extraction (Aurora CAK Foundry) → GLB conversion → replace 2K19 mapping per profile | VM-only (disk + `unarc`) |
| Crowd bowl profiles | Live as profiles, NOT as 2K26 crowd — `BANNON_CROWD_2K` v1.1.0 seats procedural instanced fans on real 2K19 bowl profiles; FIX 3 tessellation 230→110/fan **UNVERIFIED** in live brick | Real 2K19 bowl GLBs (`arstadium00029` 162,604 tris + `arfloor00062` 78,380 tris) | Fresh `phone_play` census first; do not claim FIX 3 or any crowd saving as measured until census exists; real 2K26 crowd geometry cannot be executed literally today (CAKs 8–25 GB each, VM disk-blocked; 2K19 PACs have only `crowdseats` textures, no crowd people) | **Blocked** (census + disk) |
| 2K26 arena profiles are NOT CAK data | 37 profiles are community mod-pack files (byRev FREE PACK, ERAS 26 V4, T-MAX JCW Lunacy, WM42 MF, GM Construct) — real, decoded, useful, but not extracted CAK geometry | `docs/2K26-COVERAGE.md` §5.6 | Present as mod-pack profiles, never as CAK geometry | — (record-keeping) |
| 7 unknown CAKs + 15th Steam CAK | Not even mapped: bf51/56/57/60/61/80/100 (95.94 GB stored, 87.6% of all CAK stored bytes) + 15th Steam CAK (~12 GB, number/contents not public) | — | Disk relief + one CAK at a time (13–22 GB free each; `unarc` path proven, 17 min for bf03); community identification first (PortIT `CakeSource.cs`); community CAK readers only | VM-only |
| Hi-res / smaller textures | Not extracted (bf51/bf80 high-res, bf61/bf100 smaller; bf100 updates bf61) | Unknown CAKs | Extract → WebP via `optimize_gltf --mode=texture` (KTX2 is NOT wired — WebP only) → deploy tree | VM-only |

### (d) Weapons (13 `.mcd` meshes + stock)

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| 13 distinct 2K26-format meshes in hand | **In hand as `.mcd`, 0 converted to GLB yet** — table 0005, safety cone / barbed-wire trampoline 0046, kendo 4112, clown horn / icepick 4124, clown shoe 4125, juggling pin / crowbar 4128, Royal Rumble chair 4328, large door 4412, Elias guitar 6333, casket 9299, thumbtack 9426, thumbtacks pouch 9431, microphone 7962 | `~/workspace/bannon-mods/` (Golden Modders 132 MB, Jumbo vol.1 17 MB, Icepick Rulz 14 MB, Running With Scissors 7.6 MB, Halloween Pumpkin 2.6 MB, IRL BakeMe 2.7 MB, EnzoAndCassPorts 1.1 GB) | `.mcd` → GLB, `.dds` → WebP, `.hkt` → Rapier collider (rebuild, do not ship Havok); map onto the 10 `BANNON_WEAPONS` entries; light-tube table/door, Royal Rumble chair, guitar, kendo, crowbar, clown shoe, thumbtacks first | Doable here (conversion) |
| Stock 2K26 weapons (no GLB yet) | In bakedfiles, extraction pending: steel chair, table, ladder, kendo, sledgehammer, baseball bat, barbwire bat, shovel, steel steps, announce desk, wood crate, cardboard box, guardrail/barricade | `BANNON_WEAPONS` 10 data entries (data only, procedural meshes); `MatchCreator.tsx` under-ring slots | Extract stock prop meshes from bf01/02/03 / TLC `.cak`; where a mod `.mcd` covers the slot, convert that first | VM-only (extract) |
| Guardrail / barricade | **Extracted — the one done weapon-adjacent mesh** | `assets/reference/wwe2k26/glb/arena/barricade_modern_led.glb` 10,537,400 B / 48,448 tris (from `bakedfile01.cak`) | Wire as usable guardrail (covers Gnarly's guardrail); decimate (48,448 → 8,000 target per ring-kit plan) | Doable here (wire/decimate) |
| DUST Weapons Pack (Unreal Table, Dominik's Hammer, Flash Grenade, Attitude Era Ladder) | Not in hand; free Patreon post, attachment behind login | https://www.patreon.com/smashz/posts/dust-weapons-wwe-161366364 | Browser fetch (Patreon login) — parent to arrange; hammer + grenade have no stock equivalent; table/ladder are stock (extract anyway) | **Blocked** (browser login) |
| Mega batch (Chair Variants, Lightsaber Pack, JCW Arena+Weapons, Tribute move packs) | Not in hand; free, Mega-blocked | PWM Mega folders | Mega client (`megatools`/`mega-cmd`) or browser agent with free Mega account | **Blocked** (Mega client) |
| Chainsaw Gnarly set | No direct URL found; do not buy unasked | Creator Twitter/Patreon | Composite from in-hand chair/bat/thumbtack/barricade; spiked 2×4 + skewers only if unpullable | Doable here (composite) |
| Other games' weapons | None in hand as meshes (Def Jam / AKI / Tekken / 2K14/2K16 are code/tools only) | `~/workspace/bannon-sdks/` | Design reference only; 2K26 covers the weapon set | — |
| ERAS `.cak` | Truncated, resume ~1.06 GB left (`curl -C -`, do not re-download) | `bannon-mods/eras-2k26-b4g.zip` (509 MB of ~1.59 GB) | Resume download, then extract | **Blocked** (download resume) |

### (e) Cages (HIAC, Chamber, TLC, steel cage)

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| Hell in a Cell | `.cak` in hand, **unextracted**; no HIAC HUD/minigame file exists in registry — win is plain pin/submission inside the cell, do not invent one | `bannon-mods/hell-in-a-cell-2009.zip` 72 MB → `RedWolf_5_HIAC09.cak` 75,634,723 B + `.arenaprofile` 509 B | CAK Foundry → GLB; rules from `MatchCreatorTables.jsfb` (A1); `HIACType` variants from same decode — do not assume one cell | VM-only (extract); build-only collider/climb/fight-on-top/fall-through/door wiring after geometry lands |
| Elimination Chamber | Profile + `.cak` in hand, **unextracted**; props 2511 + 6312 catalogued | `bannon-mods/arenas-free-pack-1-rev.zip` 509 MB → `ELIMINATION CHAMBER 2026_byRev.arenaprofile` 566 B (slot 183) + `Rev_Free_Pack_2026.cak` 532,799,912 B | CAK → GLB; entry interval from `MatchCreatorTables.jsfb` (`EntranceInterval` value — do not pick by feel); pod doors + timed entry + 6-man live play after multi-man lands | VM-only (extract); build-only collider/pod state machine |
| OG Elimination Chamber fixed zip | **Dead — Drive 404, 1,652 B HTML, confirmed dead twice** | `bannon-mods/og-elimination-chamber-fixed.zip` | **Do not re-attempt.** Rev pack + props are the live sources | Closed |
| Steel cage (classic) | No separate file; stock in bakedfiles, extraction pending | 33-type registry (`steel_cage`, win ClimbOutOfTheCage / ForceOutOfTheCage / PinSubmission) | Extract stock cage from bakedfiles; fallback CLASSIC STEEL CAGE MOD V2 (not pulled) | VM-only (extract) |
| TLC | `.cak` in hand, **unextracted**; `.propsprofile` placement rows already readable | `bannon-mods/tlc-2009-ses.zip` 121 MB RAR5 → `TLC2009_SEs.cak` 148,970,023 B + `.arenaprofile` 550 B + `.propsprofile` 2,726 B | CAK → GLB; reuse `.propsprofile` placements; live ladder-climb/grab + table-break win checks are build-only | VM-only (extract) |
| Punjabi Prison / Ultimate X / Dumpster / War Games | Not pulled; 2K25/2K24 mods on Mega; War Games not confirmed in 2K26 files | PWM catalogue | Check bakedfiles / `MatchCreatorTables.jsfb` first (War Games); else pull via Mega or build from HIAC/hex geometry | **Blocked** (Mega) / VM-only (check first) |
| Cage assignments to brands | Chamber → OCTAGON, HIAC → any brand: proposed only | Ring-types / show-universe-island plans | Owner call; do not present as canon | **Owner decision** |

### (f) MITB

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| Ladder match type + rules | Registry only; rule values pending A1 | `mitb_ladder`, win `GrabHangingObject`; `Ladder_Minigame.jsfb` catalogued, not extracted | Decode `MatchCreatorTables.jsfb` (A1) | VM-only |
| Briefcase designer files | Tiny files, **undecoded**: `MITB_PresetBriefcaseThumbnails.jsfb` 112 B + `MITB_MrMoneySettings.jsfb` 84 B (bf01) | bf01; `CAMITB_Screens.jsfb`; `create_mitb` in creation-suite-extended registry | Decode with same walker (minutes of work) | VM-only |
| Cash-in values | In Universe files, undecoded | `UNI_Action_0146–0148` Cash-In (167-action list); `universe_briefcase.jsfb`; `MITB_CashIn_Notification_Layout.jsfb` | Decode `UniverseData.jsfb` + UNI_Action contents | VM-only |
| Briefcase geometry | In bf01/02/03 belt geometry (2.3 GB), not extracted — **extract, do not model a briefcase** | Belt geometry in bf01/02/03 | Extract with belt lane | VM-only |
| Holder persistence + cash-in flow | Not built (Bannon-original state; 2K26 keeps it in save data, no portable file) | `BANNON_UNIVERSE` (to add: holder, briefcaseId, wonShow, cashedIn) | Build after decode (sim first, live after multi-man) | Doable here (build-only) after A1 |
| Ladder climb + grab win check (live) | Not built; ladder is a procedural weapon entry with no climb/grab check; entrance poses `mitb-briefcase` / `mitb-cashin` are flavour only | `BANNON_WEAPONS` ladder entry; `EntranceEditor.tsx` | Build live ladder-climb/grab win check once multi-man live play exists | Doable here (build-only) after §(g) multi-man |
| Per-show MITB slots | Structure only (up to 2 briefcases / 8 titles per show) | `BANNON_CREATE_SHOW_2K26` "Edit Championships and MITB" | Values from `UniverseData.jsfb` (A1) | VM-only |

### (g) Match types (33)

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| 33 types + 15 win conditions + 16 rule settings + 5 env settings + 11 minigames | Registry in repo; brick **merged (#174) but not appended**; per-type rule VALUES missing for all 33 | `assets/matchtypes/wwe2k26-match-types.json` (22 KB); `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (9.4 KB); definition-only defaults for 17 types, rest `rulesPending2k26` | A1 decode `MatchCreatorTables.jsfb` (73,280 B, bf02) → clear `rulesPending2k26`; append brick; merge order per parallel lane — **do not collide with the expanded match-types wiring lane running now** | VM-only (decode); append VM-only |
| MyGM 8 new match types | Names inside undecoded `GMMode/` tables — **do not guess** (may overlap the 33, e.g. 5/6/8-way = `multi_5man`–`multi_8man`) | `GMMode/BookingAssetData.jsfb`, `Params.jsfb`, `MatchVisualization.jsfb` | Decode those three tables, list the 8, check against the 33 | VM-only |
| Live play | **1v1 only.** Other 32 exist as card types and simulate via `simMatch`/`applyResult`; Bannon native engine has only `standard` + `hardcore` | Engine `playMatch` / `MATCH_SETUP` + `startFight` | Build live multi-man engine (tag, triple threat, fatal 4-way, 5–8-man, Rumble timed entries, Chamber pods, WarGames two-ring) — the single biggest Bannon-vs-2K26 difference | Doable here (build-only) |
| Live win-condition checks | Names only, no live implementation: GrabHangingObject, ClimbOutOfTheCage / ForceOutOfTheCage, TrapInObject, TableBreak, FirstBlood, CatchOnFire, IQuit, Ironman scoring, LastManStanding 10-count, OverTheTopRope elimination | Brick `RULE_DEFAULTS` (17 types only) | One check per win condition, wired to `applyToMatch` winConditions, using decoded A1 values; ladder-grab + cage-escape first | Doable here (build-only) after A1 |
| Minigames (11) | Names + HUD layouts only (pin, submission, ladder, cage_escape, royal_rumble, comeback, trading_blows, last_man_standing, quit_match, super_finisher, hotspot) | Registry HUD `.jsfb` paths | Implement to match 2K26 HUD layouts, don't redesign | Doable here (build-only) |
| Bannon-original match types | None beyond standard/hardcore; do not invent a 34th type silently | — | Owner call if wanted | **Owner decision** |

### (h) Menus / UI (8,073 paths, 83 screens)

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| UI inventory | 8,073 UI paths, 83 screens, 96 project groups, 29 state-machine flows — catalogued, not extracted | `tools/frontend/data/wwe2k26_ui_paths.txt`, `wwe2k26_ui_catalog.json` (`docs/2K26_UI_PULL.md`) | Extract individual `.jsfb` files (disk relief first) | VM-only (extract) |
| Only parsed UI file | `CAS_Screens.jsfb` (159,872 B, `CasS`, 199 entries, 332 strings) — the ONLY UI `.jsfb` ever extracted + parsed | `bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb` | Use as CAS authority; extract the rest per row below | Done (1/83) |
| Main menu | 48 tiles (`MM_Tile_*`) in files; Bannon `K2MainMenu.tsx` maps 31 tiles (PR #170 merged); screen file not extracted | `MainMenu_Screens.jsfb` catalogued only; `src/data/wwe2k26_ui.ts` `K26_MAIN_MENU` | Extract `MainMenu_Screens.jsfb`, check 31-tile map against it; wire existing map meanwhile | VM-only (extract) |
| Match creation / MatchSelect | `MatchCreator_Screens.jsfb`, `Exhibition_Screens.jsfb`, `MatchSelect_Screens.jsfb`, `2K23_CharacterSelect` project — none extracted | Catalogued only | Extract + copy screen/field order into play menu | VM-only (extract) |
| Pause menu | Bannon `#pauseMenu` + SETTINGS button live (K2 shell); `PauseMenu_Screens.jsfb` not extracted | Catalogued only | Extract, copy row order into `#pauseMenu` | VM-only (extract) |
| Results / replay / Highlight Reel | `#winnerMenu` shell only; no results-stats, replay viewer, or Highlight Reel player; `MyStats_Database.db` 139 KB missing | `match_result` + `replay` projects + 189 Highlight Reel files catalogued only | Extract `match_result` + `replay` + Highlight Reel list; build results screen from their layout/fields | VM-only (extract) |
| Options / Settings | Schema decoded (`K26_SETTINGS_SCHEMA`); wired: difficulty, musicVolume, matchMusic, lowerThird/subtitles; stored-only: blood, cameraShake, hardcore, graphicsQuality; NOT in Bannon: weight detection, stamina, minigames, trading blows, chain wrestling, rope break, balancing sliders, targeting, vibration | `src/components/wwe2k/K2Options.tsx` (PR #170 merged); Options screen `.jsfb` files catalogued only | Wire stored-only rows to real consumers first; extract Options screens, check schema; engine mechanics behind missing rows are build-only | Doable here (wire stored-only rows); extract VM-only |
| In-match HUD | `ingame_HUD`: 69 layouts, one per match type + `_managers` variants; Bannon `HUD2K.tsx` is 2K26 two-meter layout mapped onto 1 momentum + 3-stock `_finBank`; 1v1 shape only | `K26_HUD_LAYOUTS` maps 30 layouts; HUD files catalogued only | Extract layouts per match type (1v1, tag, triple threat, fatal 4-way first); **second engine meter** (5 sigs + 5 finishers, independent) is build-only engine work — HUD2K layout already waits for it | VM-only (extract); build-only (meter) doable here |
| Modes / Creation Suite menus | Registries + bricks merged (#174/#188/#196) but **not appended**; 12 K2-kit creators save to `bannon_<kind>_v1` (shelves, not content) | §(a) bricks; `create_moveset/*.jsfb` 13 files (authoritative slot map, bf01/bf03 catalogs, neither extracted subset) | Append bricks; pull the 13 moveset files before further moveset-UI work — **verify #384** (bf01 moveset layouts + .mcd handoff, merged into web-upgrade) — it may have covered this; contents not re-read here | Append VM-only; verify #384 doable here (read-only) |
| 2K26 UI brick + settings store | In engine files (append done for this brick per menus part) | `tools/frontend/bricks/BANNON_2K26_UI.js` (PR #170 merged) | Wire stored-only rows (§ above) | Doable here |
| Menu layouts + themes (Bannon-only) | 8 layouts × 7 themes, mix-and-match slots; 2K26 is default, not only look | `tools/frontend/bricks/BANNON_MENU_LAYOUTS.js` | Screenshot-proof per layout; keep as Bannon slots | Doable here |
| Show graphics pickers | Theme select only, not per-screen pickers; `MatchUp` project files catalogued-not-extracted | `MatchUp` files | Extract `MatchUp` first; build per-screen pickers only for what they don't cover | VM-only (extract) |

### (i) Characters (936 charIds)

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| 936-charId model audit | **Wave 1 MERGED — PR #358 (2026-11-22 18:53 UTC); Wave 2 MERGED — PR #385 (2026-11-22 21:10 UTC, "SDB name join: 247 slots unmasked")** — both into web-upgrade only, not main | `muse/2k26-model-audit-w1`, `muse/2k26-model-audit-w2` | Verify #385's 247-slot SDB name join (join table vs partial crack — see §0.3.5); sync web-upgrade → main | Verify doable here (read-only); sync needs merge |
| 80 stock character GLBs texturing | Open PRs #358–367 cited in MEMORY as the texturing queue; only #358/#385 verified in this lane | Stock GLBs (e.g. iyo_sky 103,798 tris, alexa_bliss_2019 90,967, jey_uso 79,478, cm_punk 77,044) | Re-check #359–367 status live before citing; per-batch `skinqa` + viewer | **Not re-verified this lane** — do not quote #359–367 states from MEMORY |
| 2K26 stock attires (30,084–103,798 tris each) | Partly live — 2K bodies play via `BANNON_K26`, but only the chop | 2K26 index GLBs (`bannon-tris-file-table.md`) | `decimate_rigs.cjs --target 18000` + skinqa + validate; 16-influence re-conversion wave (only Cody, Punk, AJ, Flair re-converted; body mean 2.3%, jacket 7.7%, max 34%) + twist-helper driver for `H_*_tw*` joints; Toxin-vs-Locomotive probe + `phone_play` (fighters+ref target 54k tris) | Doable here (decimate/validate) + VM phone proof |
| 2K19 models | Open PR #121 (converted GLBs), not merged | `muse/w4-2k19-glb` → base `wwe2k-wireup` | Same decimation/skinqa path; viewer + live match | **Blocked** (open PR) |
| Commentary desk (Cole 554, Graves 555, Callahan, Rome 684) | **#371 MERGED but broken on arrival** — field-name mismatch, GLBs never loaded; fix open as **#387** | `BANNON_DESK` brick (spliced after `BANNON_REF`); `assets/data/commentary_teams.json` | Merge #387; phone-farm probe: desk visible in a match + suit-switch screenshots | Merge doable after review; probe VM-only |
| Refs | Live (`BANNON_REF` pattern) | Generic 14,736–17,325 tris; named 25,954–73,040 | — (done) | — |
| Character profiles | `CharProfileTable.jsfb` — check bf02 listing at pull time (Tier 0) | bf02 on VM | A1 decode | VM-only |

### (j) Branding (97/340 images, 26 keep / 71 remake, 243 missing)

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| Generated images | **97/340 done** (rate-limited, HTTP 429); **26 keep** (resize only: 15 logos 1600²→512², 11 mat-centres 1600²→1024²); **71 re-make** at §4 target aspect (all wordmarks 16, apron-fronts 16, apron-sides 9, apron-backs 8, turnbuckle-pads 8, announce-table-fronts 8, RISING logo 1, 5 mat-centres); **243 not yet generated** (surfaces 09–20) | `~/workspace/bannon-branding/` (97 PNGs); `bannon-branding-measurements.md` §5 | Resume only missing surfaces, in batches of 4, after limit clears; do not regenerate the 97 on disk; generate new ones at §4 targets from the start (target px in every prompt, PIL-verify before counting done) | **Blocked** (HTTP 429 rate limit) — generation itself doable here once clear |
| STICKUP | Only **1/20** (apron-side; logo/mat/apron-front failed first); worst file in set is STICKUP apron-side, portrait 1280×1920 for a 4:1 landscape surface | `bannon-branding/` | Re-make first in the re-make pass | **Blocked** (rate limit) |
| Apron canvas conflict (C1) | Ruled **1024×256 (4:1)**; 17 registry apron PNGs at 1024×128 are undersized in height | `bannon-branding-measurements.md` §3 C1; `assets/images/bannon_show_images.json` v1.0.0 (73 slots) | Re-make 17 registry aprons at 1024×256, or correct registry note with cited source | Doable here |
| Titantron size conflict (C2) | Canvas fixed 1024×512 (2:1); display size per arena — GLB mesh 19.544×5.954 m (2K26 RAW-style, measured) vs UE default 16.76×7.62 m; registry 8.4×4.2 m unattributed, do not use | §3 C2 | Never bake real-world size into tron art; per-arena 2K26 trons (NXT/SD/WM/ERAS) need remaining arena GLBs extracted | VM-only (extract) |
| Mat centre logo zone | **Resolved — no sub-zone exists** (UVs span full mat; embedded texture 2048×2048, no baked logo); whole 5.959×5.959 m mat IS the canvas | `2k26_ring_mat.glb` UV dump | §4 row 03 (1024×1024 full mat) already matches — no spec change | Done |
| Announce-table real-world size | **Bannon UE slot default 240×75×76 cm — NOT a 2K26 mesh measurement.** True 2K26 mesh still pending | `Props/0006_Announcer_Table/0006_Announcer_Table.mcd` (534,088 B) + `0007_Announcer_Table_Cover` (112,928 B), both in bakedfile01 | VM step: extract bf01 (Aurora) → `tools/mcd2glb/mcd.py` → `measure_glb.py`; decode PropConfig `.jsfb`; read cover DDS headers; grep 88 PropsSets for Prop 6/7 placements. Until then quote 240×75×76 as "Bannon UE slot default" only | VM-only |
| Registry art (in repo, separate from the 97) | Logo 512×512, titantron 1024×512, floor/wall 1024×1024 already match §4 — no change; floor/wall exist for **6 brands** (BUC, BANNON, AWE, SHINOBI, STICKUP, LUCHA), not 3 — rebrand file is stale on this | `assets/images/bannon_show_images.json`; `bannon-branded-rings-rebrand.md` §5 | Correct rebrand file §5 (6 brands, not 3) | Doable here |
| Branding rule | No WWE/AAA/IMPACT branding ships on a ring in Bannon; reskin pipeline exists, target list only 6 arenas not 17 brands | `src/data/arena_reskin.ts` (`ReskinPlan`, `LogoSwap`); logo registry v1.0.0 | Extend reskin target list to 17 brands; boot arena `RAW_2K` → BUC first | Doable here |
| Barricade / crowd-sign / poster / banner canvases (2K side) | No 2K canvas listed for barricade; crowd-sign/poster/banner are Bannon-only surfaces (Bannon-defined sizes stand) | §6 #3/#4 | Same CAK extraction as announce table, or 2K23 community list updated for 2K26 | VM-only |

### (k) Rings — 6/8-sided wiring

| Item | Status | Source file / path | Next step | Class |
|---|---|---|---|---|
| Six-sided GLBs ×3 looks + eight-sided ring + octagon cage | **Built in workspace, NOT in repo, NOT wired** — sixsided_aaa/impact/bannon 864 tris each (~77 KB), eightsided_ring 1,140 tris (100,628 B), eightsided_cage 660 tris (60,308 B); steps fixed (was inverted, now tall end toward ring) + planar `TEXCOORD_0` UVs added | `~/workspace/bannon-rings-6-8/glb/`; `build_rings.py` | Push GLBs via git from VM (`assets/reference/modhunt/glb/rings/`, ~0.4 MB, no LFS) + `deploy.patch` FIRST (else 404 on VM/APK while passing locally) | VM-only (git push of binaries) |
| Face Club six-sided (Def Jam, real file) | Converted from real `model.arena` (GPL-3.0): `faceclub_ring.glb` 864 tris (77,124 B) + `faceclub_arena.glb` 7,719 tris (621,240 B); textures NOT mapped (material slots unmapped, vertex colours only) | `~/workspace/bannon-rings-6-8/glb/faceclub_*.glb`; source Def Jam Vendetta recomp v0.7.3 | Same push path as above; licence-mark derived code; textures follow-up | VM-only (push); textures **Blocked** (GS slot mapping) |
| TNA six-sided ring | **Blocked — PHM vertex encoding not decoded.** Disc fully extracted (981 files, ISO 3.78 GB), WAD + TIM decoded (160 PNGs), ring located in PHM (7 level PHMs + 7 turnbuckle PHMs); no `tna_sixsided_ring.glb` produced, no geometry invented | `~/workspace/bannon-tna-impact-ps2/`; `bannon-rings-6-8/TNA_EXTRACTION.md`; Bannon PR #382 DRAFT (text only, pieces pending VM push) | Ghidra on VM: load `TNAPOV.ELF`, find PHM loader (magic compare + `0x80000000` fixups), recover vertex record layout (GIF-packet / packed VU1), decode ORLANDO PHMs → GLB. Fallback: PCSX2 + Ninja Ripper frame capture (needs Windows/GPU host, not this VM) | VM-only (Ghidra); **Blocked** (PHM decode) |
| Wiring (web brick + 7 patches + 2 arena specs) | **Research + draft patch done, nothing pushed.** Draft brick `BANNON_RING_NSIDED.html` (stub-tested in Node only), 7 patches dry-run OK at `eb352e4`, 2 arena JSON drafts | `~/workspace/bannon-rings-6-8/wiring/` (`WIRING_PLAN.md`, `BANNON_RING_NSIDED.html`, `patches/`, `arenas/lucha_six_sided.json`, `arenas/octagon_roped.json`) | Owner calls first (§ below) → rebuild GLBs if needed → push GLBs + deploy.patch → creator/bridge patches → brick append → harness (`ring_2k_truth.cjs` pattern + `arena_catalog_capture.cjs` + `phone_play`) → UE patch + `lucha.json` switch after web path proven | Doable here (apply patches) after owner calls; harness VM-only; **no `tsc`, no UE compile, no in-browser test in this environment** |
| Creator picker | **No ring size/shape picker exists** — `ArenaCustomizer.tsx` has no ring-size/shape control; nothing ever sets bridge `ringSizeId`/`ringShape` | `src/components/ArenaCustomizer.tsx`; `src/data/arena_spec_bridge.ts` (fields exist, never set) | Apply `arena-customizer.patch` + bridge/data patches (Size + Shape + Variant rows per `ARENA_SUITE_UI_FLOW.md` §1.7) | Doable here (patch) |
| UE builder path | `BuildRing` builds square mat + 4 posts for SixSided (wrong); octagon cage branch returns before steel steps (octagon never gets steps) | `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp` | Apply `unreal-builder.patch` (N-gon branch + steps in caged-octagon branch) | Doable here (patch); compile **Blocked** (no UE toolchain here) |
| Deploy lists | Rings dir in **neither** list; 2K26 kit dir also in neither list at `eb352e4` despite HANDOFF claim "all six dirs added" — verify before trusting | `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` (at `eb352e4`: only `["assets/moves/clips", "assets/mocap"]`); `scripts/bundle_apk_assets.cjs` | Apply `deploy.patch` (add `assets/reference/modhunt/glb/rings` to BOTH); separately verify/fix the 2K kit dir gap | Doable here (patch) |
| Hex scale — **blocking owner decision** | At true 18 ft the hexagon does NOT contain the 7×5 m gameplay rect (rect corner 4.30 m vs hex apothem 2.376 m). Procedural hex brick scales ×1.75 (31.5 ft) / DJV ×1.20 | `wiring/WIRING_PLAN.md` §7.1 | Owner pick: (a) scale GLB ×1.75 (31.5 ft, needs validator cap lift), (b) shrink gameplay rect for hex matches, or (c) keep true scale + rope catch (not recommended — rect corners stick out past ropes) | **Owner decision** |
| Ring-type assignments | **Only LUCHA six-sided is owner-confirmed.** BANNON + SHINOBI six-sided proposed (repo-grounded: hex arena JSON already `promotionKey: BANNON`); eight-sided = OCTAGON proposed (cage is book house form, roped 8-sided is wrestling variant); artifact builder used RISING six-sided + IRONDOJO eight-sided and overstated footer as "owner-confirmed canon" — do not treat artifact as decision. `lucha.json` still FourSided 20 ft | `bannon-ring-types-assignments.md`; `unreal/Content/Data/Arenas/lucha.json` | Owner confirm/correct: BANNON vs RISING six-sided, SHINOBI six-sided, OCTAGON vs IRONDOJO eight-sided; then flip `lucha.json` | **Owner decision** |
| Cage fence / octagon mat mismatches | GLB fence 2.40 m vs `octagon.json` 175.3 cm; octagon GLB mat 1.067 m vs `octagon.json` 91.4 cm (15.3 cm disagreement) | `wiring/WIRING_PLAN.md` §7.4/§7.5 | Owner call: rebuild cage GLB at 1.753 m (recommended) or re-spec to 240 cm; mat 106.7 everywhere (recommended, matches 2K kit) or rebuild GLBs at 0.914 m | **Owner decision** |
| One vs two staircases (N-sided) | GLBs bake ONE centred set; square default is TWO | GLBs (one `steel_steps` mesh, separable) | Owner call; second set cloneable + mirrored in loader as follow-up | **Owner decision** |
| Live match camera | Not verified — `BANNON_v150.html` 7.97 MB, too large for read tool, not code-search-indexed; preset scale factors are arithmetic only (oct ×1.178, hex ×0.744, hex×1.75 ×1.301) | `wiring/WIRING_PLAN.md` §5 | Browser-capable agent reads live camera update before trusting framing numbers | **Blocked** (needs browser/engine read) |
| ChucketCharls64 six-sided mod | Real 2K26 six-sided mod, **paywalled $5/mo Patreon + Discord, no public download found. Do NOT bypass.** | Patreon (ChucketCharls64) | Owner call: join Patreon or wait for free; replicas in hand meanwhile | **Owner decision** |

## 3. What is DONE (so the gap is not overstated)

- **Merged into `muse/web-upgrade` (not main):** #169/#170/#174/#178/#186/#188/#196 (7 show/mode PRs, 2026-11-21) + #309/#310/#311 + #351 ring kit + #353 chop + #355 deploy fix + #352/#356/#358/#369/#371/#372/#374/#375/#376 (2026-11-22) + #364/#377/#378/#379/#380/#381/#383/#384/#385.
- **Live on main:** ring kit (17 real 2K26 GLBs, PR #351) + chop clip 4662 (PR #353). Kit loads on phone; 617k tris is the top priority.
- **In repo, merged, awaiting append:** all show/Universe/Island/modes/championship/match-type bricks + registries + 37 arena profiles + 88 PropsSets + 408 decoded Island `.jsfb` + 97 landed clips + 150 baked clips + steps default + desk + fg-04 launcher layer + bf02/bf50 CAKs.
- **In workspace, not in repo:** Tier 0 prep sheet (ready to run on VM); weapons/cages/match-types/menus part files; branding measurements + 97 images; rings 6/8 GLBs + wiring drafts; TNA extraction (WAD/TIM decoded, PHM blocked).

## 4. Priority order (what to do first)

1. **Batch A1 — Tier 0 bf02 decodes, on the VM.** ~1.1 MB, walker + summariser + analyser on main at `eb352e4` (SHA d5c50122 / 53edf891 / 441b2261). Unlocks up to +5 systems at score 2 (Universe, Match types, Stables, MyGM, entrances) — only after wiring + playability. **VM-only; cannot run in this workspace** (inputs + walker lib on VM). Prep sheet: `bannon-batch-A1-prep.md`.
2. **Sync web-upgrade → main, then Batch A3 — the append.** Run `append_bricks.py` + `append_bricks_modes.py` + `append_bricks_creation.py` in order, deploy-tree check in BOTH lists in the same PR, fresh `phone_play` census, save `report.json`. First batch that moves live % off 0% on main. Also merge #387 (desk fix) and #198 (Joemashups, still open).
3. **Merge the animation seam: #148 → #130 → #147** (dependency order), then wire next clips (idle/walk/run, then strikes) one move / one proof / one PR. This turns merged clip data into fought moves.
4. **Verify #384 + #385 contents** (bf01 moveset layouts; wave-2 SDB name join 247 slots) by reading them, then re-score the §1 table — extracted/decoded % are now understated.
5. **CAK extraction lane — cages first:** Rev Free Pack `.cak` (Chamber) → HIAC 2009 `.cak` → TLC 2009 `.cak` → WM42/20/30 + Colosseum → ERAS resume (~1.06 GB). Aurora CAK Foundry / `unarc`; YOBJ→GLB; per-mesh tri dump, decimation, re-skin to Bannon canon. Do not commit raw `.cak`s. VM-only, disk-gated (13–22 GB free each, one at a time).
6. **`.mcd` → GLB conversion (13 meshes)** + stock weapon extraction (bf01/02/03). Doable here (conversion) / VM-only (extraction).
7. **Sdb:** confirm sibling lane result; if #385's join is not a crack, crack outer layer of owner's own extracted `.sdb` or find community-decrypted copy. Until it lands, every name stays ID-only and no Island dialogue words exist.
8. **Show-creator merge + 7 weekly shows** (RUN SHOW + SIM SHOW each on hosted build), then Universe Wizard / Draft / Watch Show, then Island NO SOURCE files + Sdb-dependent wiring.
9. **Menus:** extract UI `.jsfb` files in order MainMenu → MatchSelect → Pause → match_result/replay → ingame_HUD layouts → Options screens; wire stored-only Options rows; second engine meter after HUD layouts land.
10. **Branding resume** (243 missing + 71 re-make, batches of 4) once the HTTP 429 limit clears; registry apron fix (1024×256) alongside.
11. **Rings 6/8 wiring** after the hex-scale + brand-assignment owner calls (§2k); TNA PHM decode (Ghidra lane) in parallel, not blocking the built GLBs.
12. **Remaining extraction:** 7 unknown CAKs + 15th Steam CAK; full 4,779-clip decode run; 80 stock GLB texturing (re-check #359–367 first); VPW2 NPY conversion; Tekken receiver pairing; KoC2 MVS crack last.

## 5. Blockers that stop a batch (do not work around silently)

- **VM-only work:** A1 (Tier 0 inputs + walker lib on VM), A3 `phone_play` census (VM checkout + Playwright + hosted build), CAK extraction (VM disk, `unarc` not on PATH at present), TNA PHM / Ghidra lane, announce-table `.mcd` measurement.
- **Main/web-upgrade divergence (NEW):** web-upgrade head `3e65f2a` is ~20 merges ahead of main `eb352e4`. "Merged" no longer implies "in main". Sync before claiming anything is in the owner-played build.
- **CI / Pages:** CI down for billing; Pages frozen at run #213 (2026-10-14); `dist/` empty since 2026-10-08. Merging to main does not currently update the Pages PWA. Testable surface is the hosted VM build `http://132.145.194.139/bannon/BANNON_v150.html`. Owner-gated fix: make repo public (free runners) or set up self-hosted runner. Not re-verified in this lane.
- **GitHub write access from this VM:** `git clone https://github.com/mhvnsnt/Bannon.git` fails here ("could not read Username", private repo, `gh` not logged in). Write-capable GitHub MCP tools exist but need approval per call; fine-grained PAT ("Muse Bannon VM") browser task in flight, waiting on owner's GitHub login.
- **Sdb encryption:** blocks all names + Island dialogue until sibling lane lands or community-decrypted copy found.
- **Steam login:** prowrestlingmods.io browser task still waiting on owner's Steam login — only for future mod pulls; all 9 previously-failed packs are now real archives on disk (3.3 GB); only `og-elimination-chamber-fixed.zip` is still a 1,652 B HTML warning page, dead.
- **Rate limit:** branding generation HTTP 429 (97/340 done).
- **Owner decisions still open (do not guess):** weekly show names for 10 brands; BANNON + SHINOBI six-sided + RISING/IRONDOJO artifact discrepancy; hex scale (×1.75 vs ×1.20 vs shrink rect); cage fence 2.40 m vs 1.753 m; octagon mat 1.067 vs 0.914 m; one vs two staircases on N-sided rings; Face Club → SHINOBI or keep; WM split AWE vs HOLLYWOOD; Chamber → OCTAGON or BUC; JCW → NETFED, GM Construct → PROVING, Nuketown → SANDLOT (proposals); 6 canon companies' names/palettes; Showcase canon subject; MyTAG/Ranked/Ringside Pass online-vs-local; active-ragdoll dial A vs B; escape system — pick exactly one (button-mash vs timed-press vs reversal meter); repo public vs self-hosted runner; ChucketCharls64 Patreon ($5/mo) — join or wait; the abandoned game's name (still empty — Bannon Arcade is NOT abandoned, it is live).

## Sources

- `bannon-2k26-100-percent-execution.md` (2026-11-22 ~13:45 ET) — re-baseline, re-scored table, batches A1–A8.
- `bannon-HANDOFF-2K26-100-percent.md` (2026-11-22) — handoff, 28-system table, batches A1–A8, owner decisions.
- `bannon-2k26-to-100-percent.md` (2026-11-22 ~13:40 ET) — execution plan, re-baseline, phases 1–5.
- `bannon-2k26-data-live-wiring.md` (2026-11-22) — live footholds, per-system live-load table, loader map, deploy rule, verification gates.
- `bannon-2k26-show-universe-island.md` (2026-11-22) — 28-system score table §1.2, full inventory §2, 17 brands + 7 shows §4, blockers §5, phases §6.
- `bannon-weapons-cages-matchtypes-menus.md` + `bannon-weapons-cages-matchtypes-menus-part-weapons.md` + `bannon-weapons-cages-matchtypes-menus-part-matchtypes.md` + `bannon-weapons-cages-matchtypes-menus-part-menus.md` (2026-11-22) — weapons 13 `.mcd`, cages, MITB, 33 match types, menus/UI 8,073 paths.
- `bannon-batch-A1-prep.md` (2026-11-22) — Tier 0 ready-to-run sheet (VM).
- `bannon-branding-measurements.md` (2026-11-22) — surface measurements, 97-image verdict (26 keep / 71 remake / 243 missing), conflicts C1–C6.
- `bannon-rings-6-8/ADAPTED.md` + `bannon-rings-6-8/wiring/WIRING_PLAN.md` (2026-11-22) — 6/8-sided GLBs, Face Club conversion, TNA PHM blocker, wiring drafts + owner decisions.
- Live re-checks 2026-11-22 ~21:30 UTC: `list_pull_requests` open (21); `list_commits` main (head `eb352e4` unchanged) + `muse/web-upgrade` (head `3e65f2a`); `pull_request_read` #352/#356/#358/#369/#371/#372/#374/#375/#376 (all merged True) and #382/#130/#147/#148 (all open); `search_code` BANNON_CREATE_SHOW_2K26 (10 hits, none in engine) / BANNON_2K26_MODES (21 hits, none in engine) — index pinned to main head `eb352e4`, so append status on web-upgrade head `3e65f2a` is NOT verified by this lane.
