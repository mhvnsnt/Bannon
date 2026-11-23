# Bannon — WWE 2K26 to 100%: handoff for any agent picking this up

- **Repo:** `mhvnsnt/Bannon` (private). Main head at last re-check: `eb352e4` (PR #357, merged 2026-11-22 16:45 UTC). Main = `muse/web-upgrade` at the same head.
- **Date:** 2026-11-22, corrected in repo 2026-11-22 evening (consolidation PR `muse/handoff-docs-consolidated`). This file supersedes the stale numbers in `HANDOFF.md` §2 (see §7 below). **CORRECTIONS APPLIED IN THIS VERSION:** Tier 0 and Sdb are DECODED in repo (see §3/§4) — do NOT re-run those decodes. Structure is 17/28, code is 1/28, appended/live is NOT 0% (see §2).
- **Owner direction (2026-11-22, all recorded in MEMORY.md):** **100% of the content AND 100% of the structure, 100% of the files and code pulled over and wired up from WWE 2K26** — starting with Create-A-Show / Universe / Island, then everything else around that. Put the code and files into the game from the actual commercial source, from the already-extracted/decoded base. **Do NOT repeat the "zero 2K26 data live" line — that line is retired.** Ring kit (PR #351) and the chop clip (PR #353) are already live on main.
- **Standing rules:** branch → PR → merge always, never push to main directly, no force pushes, add-only zero-conflict PRs. CHECKPOINT.md first, update after every step; the repo is the save. Deploy rule: any asset loaded BY NAME at runtime must be added to **BOTH** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs`, or it 404s on phone.
- **Sources:** `bannon-2k26-100-percent-execution.md`, `bannon-2k26-to-100-percent.md`, `bannon-2k26-data-live-wiring.md`, `bannon-2k26-show-universe-island.md`, `bannon-sdks-decomp-recomp.md`, `bannon-closed-source-closest-equivalents.md`, `bannon-deep-study-all-systems.md`, `bannon-sdks-free-log.md`, `bannon-branded-rings-rebrand.md`, `bannon-ring-types-assignments.md`, `bannon-branding/INDEX.md`.

## 1. What "100%" means — all five must hold at once

1. **Content 100%:** every one of the 28 systems in §3 scores 2 (values decoded + wired + playable in the hosted build). Live-service-only systems score as "Bannon offline equivalent shipped" (e.g. `BANNON_CARDS`, localStorage shows), not 2.
2. **Structure 100%:** 28/28 systems have their structure inventoried **and** their values in. Structure alone (43% today) is not 100%.
3. **Files 100%:** every CAK catalogued (including the 7 unknown CAKs + 15th Steam CAK), every catalogued file extracted, every extracted file decoded or explicitly marked live-service / unextractable with its reason.
4. **Code 100%:** every brick/loader carrying 2K26 values is appended to the engine (`BANNON_v150.html` + `.src.html`) and proven on the hosted build. Merged alone is not code 100%.
5. **Every promotion has a show:** all 17 brands (`.showprofile` + arena + reskin plan) RUN and SIM on the hosted build — 7 weekly shows first, then the other 10 once the owner names them.

100% is **not** reached when the file count looks big, when PRs are merged but not appended, or when a local harness passes without a hosted-build `phone_play` census.

## 2. Re-scored percent table (2026-11-22 ~13:45 ET — do not move these without a new audit / re-check)

| Measure | Now |
|---|---|
| Content (2K26 content-surface, `docs/coverage/COVERAGE_AUDIT.md` 2026-11-20 v1.06) | ~10% (style/parity) |
| Structure (Show/Universe/Island, score ≥1, 28 systems) | 17/28 ≈ 61% (fresh audit 2026-11-22 ~19:03 ET; old 12/28 was a miscount) |
| Files mapped | 38.5% (52,119 files / 60.71 GB, upper bound; 61% of bytes unmapped) |
| Files extracted | ≤1.8% (7,100 files / 2.90 GB) |
| Files decoded + verified | ≤0.2% (~0.36 GB) |
| Code (systems at score 2, values decoded + wired + playable) | **1/28** (String DBs only) |
| Appended / live (bricks in `BANNON_v150.html`) | **NOT 0%** — 5 bricks live (Create-Show, Modes, Island inert, Sdb, +2); see live-load table in `bannon-2k26-data-live-wiring.md` |
| Source files literally loaded by engine (strict floor) | ~0.3% (522 / ~195,000) |
| Clips live in a match (of 97 landed) | 1 (chop 4662 'Reach – Chop', 138f, 73 tracks) |
| Clips decoded | Census 11,372 rows / 5,277 decoded-parsed / 5,890 bank-not-extracted / 97 landed (old '169 / 4,779' is stale) |
| Arena profiles live (of 37) | 0 (brick on merged PR #188, not appended) |

**Live footholds (do not re-wire, build on them):** ring kit — 17 real 2K26 GLBs (~30 MB) in `assets/reference/wwe2k26/glb/arena/`, loaded by `BANNON_RING_2K` (PR #351 merged); one clip — chop 4662 played by `BANNON_K26.play` via `K26_AUTO` (PR #353 merged), proven in live Toxin-vs-Locomotive, 0 page errors.

**Headline correction:** the plan's "0% merged" is stale. #169, #170, #174, #178, #186, #188, #196 are all **closed, merged True 2026-11-21 18:24:59Z** into `muse/web-upgrade`, and #309/#310/#311 are **closed, merged True 2026-11-22 08:15/08:44/08:50 UTC** (HANDOFF.md's "dirty/conflicted" claim is out of date — do not block any queue on those numbers). **But merged ≠ live:** `BANNON_CREATE_SHOW_2K26` (10 search hits), `BANNON_2K26_MODES` (21 hits), `BANNON_GODWITHIN_ISLAND` (10 hits) appear only under `tools/` + docs — **not** in `BANNON_v150.html` / `.src.html`. The append scripts (`tools/bricks-2k26/append_bricks.py`, `append_bricks_modes.py`, `append_bricks_creation.py`) are on main, but the append run has not happened. That append is the headline gap, not another merge.

## 3. The 28 systems (score: 0 = missing, 1 = structure/registry exists, 2 = values decoded + wired + playable)

| # | System | Score | Evidence / missing piece |
|---|---|---|---|
| 1 | Create-A-Show (9 sections) | 1 | Editor mirrors all 9 sections; no real 2K26 show data file in hand; `.showprofile` is Bannon-defined (19 fields), no 2K format exists |
| 2 | Universe (167 story actions) | 1 | 167 UNI_Action inventoried + registry + brick drives `BANNON_UNIVERSE.rivalry`; `UniverseData.jsfb` **DECODED 2026-11-20** (238,456 B, blob SHA `acb23bbb…`, 29 named shows) — in repo, wiring remains; subtitles missing |
| 3 | Universe Wizard | 0 | None in Bannon |
| 4 | WWE Draft | 0 | None in Bannon |
| 5 | Watch Show mode | 0 | None in Bannon |
| 6 | Promos (11 files) | 1 | Structure wired; `Subtitle_Promo.jsfb` 329 KB missing |
| 7 | MyGM (30 tables) | 1 | 30 tables inventoried; **stars/DCGs DECODED 2026-11-20** (479 MyGM stars, in repo) — wiring remains; season-sim function does not exist anywhere; budget values do not exist anywhere |
| 8 | MyRISE (2,451 files) | 1 | Structure wired, maps onto `BANNON_CAREER` + `BANNON_STORY`; chapter contents missing |
| 9 | Showcase: Punked (89 files) | 1 | Structure wired; ShowcaseMaster/Config values missing |
| 10 | MyFACTION (757 UI paths) | 1 | Structure wired; Bannon equivalent is `BANNON_CARDS` (offline); card values missing |
| 11 | Tournament (16 files) | 1 | Structure wired; flow/values missing |
| 12 | The Island / Orion (808 files) | 1 | 408 `.jsfb` decoded (registries 12/12, OrionRewards 861 rows); quest `Story_*.jsfb` no source; Sdb **DECODED** (see #28); ranks/towers/events/badges no source |
| 13 | Performance Center (13 drills) | 1 | List wired; drill contents missing |
| 14 | GhostWriter story system (22 files) | 0 | Missing entirely — highest value for God Within story work |
| 15 | Cutscene engine (12,728 files) | 1 | Refs wired; assembly contents missing |
| 16 | Highlight Reel (189 files) | 1 | Refs wired; contents missing |
| 17 | Jukebox / music | 1 | Engine has `BANNON_JUKEBOX`; track list missing (`MusicList.jsfb` 64 KB) |
| 18 | Championships + MITB (99 belts) | 1 | Registry wired; belt display names missing (Sdb); belt art/geometry missing (2.3 GB in bf01/02/03) |
| 19 | Match types (33) + rules | 1 | 33 types wired; `MatchCreatorTables.jsfb` **DECODED 2026-11-20** (73,280 B, blob SHA `5218a65f…`, 156 configs) — in repo; real gap is semantic (presence-bitmasks, config→match-type mapping NOT in file, needs `GameTypeData.jsfb` from bf01) |
| 20 | Stables / tag teams | 0 | `TeamsTable.jsfb` **DECODED 2026-11-20** (40 teams, in repo) — wiring remains; score stays 0 until wired + playable |
| 21 | MyStats | 0 | `MyStats_Database.db` 139 KB missing |
| 22 | Director (camera) | 0 | `director2_wwe.iff` 1.78 MB missing |
| 23 | Post effects / palettes | 0 | Missing (bf01) |
| 24 | Hide/culling | 0 | HideCtrlData 6.8 MB missing |
| 25 | Tutorials / FTUE | 0 | `TutorialModes.jsfb` + FTUE subtitles missing |
| 26 | Community Creations (27 files) | 0 | Category data reusable; upload/download is live-service — Bannon offline equivalent |
| 27 | Online (94 files) | 0 | Live-service; rule/lobby config tables reusable offline, not yet pulled |
| 28 | String DBs (Sdb, 12 + 6 Orion) | **2** | **DECODED 2026-11-21, PR #227** — 714,104 strings, ENG SHA-256 `49b46193…` exact match, StarPhrases join 63/63. The only system at score 2. Old '0 decoded — encrypted' line was false. |

**Totals (corrected 2026-11-22 evening): 1 at 2 (String DBs), 16 at 1, 11 at 0 — structure 17/28 ≈ 61%.** The Island folds into God Within (owner rule) — no separate Island menu/mode. In 2K26 custom shows are made **inside Universe mode**, not in the Creation Suite (9 sections: Show Details, General Manager, Participants, Number of Matches, Match Table, Edit Championships and MITB, Edit Divisions, Edit Power Rankings, Day).

## 4. Batches, in order — do not skip ahead

### Batch A1 — Tier 0 bf02 decodes — DONE 2026-11-20, DO NOT RE-RUN (wiring is the remaining work)
**DONE:** all 8 bf02 files decoded 2026-11-20 (40 teams, 631 entrance sets, 606 victory, 156 match-creator configs, 29 Universe shows, 479 MyGM stars). The work below is WIRING, not decoding — do not re-run the walker on these files. Walker: `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197 walker, on main at `eb352e4`, SHA d5c50122) + `summarize.js` + `analyze-tier0.js`. Land as compact JSONs next to the `assets/data/godwithin/island/` pattern (408 Island `.jsfb` → 637 KB compact tables). Branch `muse/tier0-bf02-decodes` → PR vs `muse/web-upgrade`, CHECKPOINT.md first, Mars review where required.

| File (VM `.../bakedfile02/`) | Size | Unlocks |
|---|---|---|
| `Universe/DataTables/UniverseData.jsfb` | 238,456 B | Universe data values |
| `Entrances/EntranceListData.jsfb` | 375,016 B | Entrance assignments |
| `Entrances/SuperStarTronSetup.jsfb` | 19,092 B | Titantron setup per superstar |
| `Entrances/VictoryListData.jsfb` | 30,736 B | Victory assignments |
| `MatchCreator/MatchCreatorTables.jsfb` | 73,280 B | Per-type rule VALUES |
| `Stable/TeamsTable.jsfb` | 14,608 B | Stables / tag teams |
| `Roster/CharProfileTable.jsfb` | check bf02 listing at pull time | Character profiles |
| `GMMode/stars.jsfb` + `GMMode/DCGs/` | 59 KB + | MyGM stars / DCG phrases |

**VM-only — cannot run in this workspace:** inputs live on the Oracle VM (`/data/2k/extracted/2k26-subsets/bakedfile02/`); the walker needs its lib at the VM clip-link workdir (`.../jsfb-append-lib`); `~/workspace/bannon-2k26-boltin/pull-tiers/decoded/` and `~/workspace/bannon-2k26-clip-link/` do not exist here. Check VM disk first. If a file is not in bf02 after all, record its actual CAK and move it to Batch A1B — do not invent its location. Verification per file: decode proof → registry proof → brick proof (`test_show_logic.cjs` 48 checks green) → live-match proof → `phone_play`. Exit: up to +5 systems at score 2 (Universe, Match types, Stables, MyGM, entrances) — **only after wiring + playability; decoding alone does not score 2.**

### Batch A2 — Merge #369 (steps) → #352 (150 clips) → #356 (bf02+bf50 CAKs)
Mars review on each; CHECKPOINT.md first; no force. #369 first (fixes a live-build wrong placement, 4.56 m off): PropsSet census — 28/88 sets place TWO stairs at (+304.4, 0, ±304.4) cm; mapped to ring space front-right (+3.044, 0, +3.044) yaw 45°, back-right (+3.044, 0, −3.044) yaw 135°, tall end toward ring centre. #352: 150 baked STUDIO clips (`.jgz`, 9.20 MB; JSON 59.95 MB), data half only — engine half is PR #130 (M5 seam, open, stacked on #117). #356: bf02+bf50 CAKs (lane k). Then #358 (936-charId audit), #371 (commentary desk), #372, #198 (Joemashups), #374 (fg-04 launcher, 166 files, ~785 MB, open), #375 (Audio v4, open), in dependency order, then animation seam #148 → #130 → #147. Open PRs at last re-check: **28**.

### Batch A3 — The append (first batch that moves live % off 0%)
Run in order: `tools/bricks-2k26/append_bricks.py` + `append_bricks_modes.py` + `append_bricks_creation.py` (idempotent, skip bricks whose marker is present). Deploy-tree check in **BOTH** lists in the same PR. Fresh `phone_play` census on the hosted build (`node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`), save `report.json`. Baseline (Wave 5, stated — no `report.json` in repo): 617,185 tris / 77 skinned / 75 shader programs. Exit: the seven already-merged show/mode PRs become playable for the first time; re-score §2 with the new census attached. A merge without the append does not move the live percent.

### Batch A4 — Show-creator merge + 7 weekly shows
Merge React `ShowCreator.tsx` (6 sections, PR #170 merged) + in-engine `BANNON_CREATE_SHOW_2K26` (all 9 sections) into **one editor**; keep the `.showprofile` round-trip (48 checks green) and `bannon_show_v1` compat upsert. Ship one `.showprofile` (19 fields) + arena preset + reskin plan per weekly show (Book 5, verbatim names), each proven by RUN SHOW (live match 1) + SIM SHOW: MONDAY NIGHT NWC (NWC), WEDNESDAY NIGHT SLAUGHTERHOUSE (STICKUP), FRIDAY NIGHT JPCW (JPCW), SATURDAY NIGHT LEVEL 99 (SHINOBI), SUNDAY NIGHT CORE UNLOCKED (BUC), MONDAY NIGHT IRON (IRONDOJO), WEDNESDAY NIGHT VOGUE (HOLLYWOOD). Two Mondays + two Wednesdays is canon (Act I vs post-Crash lineup). Per show: up to 8 championships + up to 2 MITB; divisions + power rankings drive card generation and sim boosts.

### Batch A5 — Universe
UniverseData values (A1) → `BANNON_UNIVERSE` (rivalries, divisions, power rankings as data). `Subtitle_Universe.jsfb` 118 KB (bf01) — extract + decode (missing half of the 167 UNI_Action story actions). Build as Bannon-original systems on the 2K26 structure: Universe Wizard, WWE Draft (max 8 drafted per playthrough), Watch Show mode, improved MITB cash-ins, additional promo types (Self-Promo, Call-Out/Interrupt). Matchmaking sliders + blank-canvas option. Verify: a full Universe week (all 7 shows + 1 PLE) sims and plays; a draft moves a superstar between shows. Exit: Universe, Wizard, Draft, Watch Show, Promos → 2 (+5 systems).

### Batch A6 — Island / Sdb
**Sdb first — DONE 2026-11-21, PR #227:** 714,104 strings decoded, ENG SHA-256 `49b46193…` exact match. Do NOT re-run the Sdb decode. Unlocks TBD move names (5,596 TBD + 887 unnamed), belt display names, all UI strings, entrance motion names, Island dialogue words. Check the sibling SDB lane's result first — do not start a fresh crack from scratch — or find a community-decrypted copy. Island dialogue words are now available via Sdb; quest `Story_*.jsfb` values are still the missing piece. Pull the NO SOURCE Island files: `Orion/Quests/Story_*.jsfb` (16), `QuestStoryLines.jsfb`, `Orion/Ranks/*`, `Orion/Prestige/*`, `Orion/*XPDataTable.jsfb`, `Orion/TowerMode/*`, `Orion/Events/*`, `Orion/Badges/*`, `Orion/Boosts/*`, `Orion/ModsAndStips/*`, `Subtitle_Orion.jsfb` (not found in any extracted subset). Wire into `BANNON_GODWITHIN_ISLAND` + `assets/data/godwithin/island/`; replace Bannon-assignment stand-ins with real values where files earn them. Live-service Island systems get offline equivalents (MyTAG → local co-op tag, Seasonal Ranked Play → local seasons + leaderboards in localStorage, Ringside Pass → offline reward track, shops → `LIFE.buy` / `LIFE.stock`). Verify: walk the full 30-zone path (harness BFS 127/127 green), complete a Chapter 1 questline per faction, earn a reward unlock through play. Exit: Island → 2.

### Batch A7 — Remaining modes
MyGM (30 tables, stars/DCGs from A1 + Dramas 358 KB → Bannon GM system, 50-week season, Power Cards toggleable, 3 new GMs as Bannon promoters; General Manager → Promoter) · MyRISE (2,451 files → `BANNON_CAREER` + `BANNON_STORY` Acts, 2 division-based storylines as Bannon career paths) · Showcase: Punked (89 files — **structure is the pull, not the Punk footage**; Bannon showcase uses Bannon canon characters/story; owner picks the canon subject) · MyFACTION (757 UI paths → `BANNON_CARDS` offline) · Tournament (16 files) · Performance Center (13 drills → `BANNON_WARM` / The Training Ground) · Jukebox (`MusicList.jsfb` 64 KB → `BANNON_JUKEBOX`) · Championships + MITB (99 belts; names via Sdb; art/geometry 2.3 GB via bf01/02/03) · Match types + rules (rule VALUES via MatchCreatorTables, A1) · GhostWriter (22 files, 0 — highest-value missing piece for God Within story work; if unextractable, build the Bannon equivalent on its documented table structure) · Cutscene engine (12,728 files) · Highlight Reel (189 files) · Stables (TeamsTable, A1) · MyStats (`MyStats_Database.db` 139 KB) · Director (`director2_wwe.iff` 1.78 MB) · Post effects / palettes (bf01) · Hide/culling (HideCtrlData 6.8 MB) · Tutorials / FTUE · Community Creations (offline equivalent) · Online (94 files, offline-equivalent config tables only).

### Batch A8 — Remaining extraction (raises the ceiling, not the live count)
Disk relief + 7 unknown CAKs (bf51/56/57/60/61/80/100; 95.94 GB stored, 87.6% of all CAK stored bytes) + 15th Steam CAK (~12 GB, number/contents not public), one at a time (13–22 GB free each; `unarc` path proven, 17 min for bf03). Community identification first (PortIT `CakeSource.cs`); community CAK readers only (Aurora CAK Foundry, BakeIT.Core) — no hand-rolled CAK parsing. Full 4,779-clip decode run (idle/walk/run first, then strikes, grapples, slams, reversals — one move, one proof, one PR), VPW2 NPY conversion (PR #128), Tekken receiver pairing (383 clips, all PARTIAL — no Tekken move is FULL until it has a receiver), WE Animator-clip pipeline (new), KoC2 MVS crack (last — longest pole). Deliverable: re-scored COVERAGE table. Live % moves only when a batch above wires it in.

## 5. The other 10 brands' shows + ring types + branding

- **Other 10 brands' weekly shows are owner-gated:** weekly show names for AWE, BANNON, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING do not exist in the repo (books name supercards/tournaments, not weekly TV). Book supercards/PLEs as event shows (Life in Limbo, Ascension Tournament, Tower of Babel, THE CRASH, King of the Pit, The Last Bell & Kayfabe Protocol, etc. — same `.showprofile` structure, flagged as events).
- **17 canon brands** (colours/taglines, logo registry `assets/images/bannon_show_images.json` v1.0.0, 73 slots; reskin pipeline `src/data/arena_reskin.ts`, rule "nothing ships looking like WWE"): BUC `#ffcf33` UNDERGROUND, BANNON `#ff7a1a` THE ARCHITECT, AWE `#ffcc33` GLOBAL SPECTACLE, JPCW `#33ccff` STRONG STYLE, NWC `#22ff88` HOSTILE TAKEOVER, LUCHA `#e67e22` LUCHA ETERNAL, RISING `#ff3b3b` KING'S ROAD, MAPLE `#16a085` THE DUNGEON, IRONDOJO `#8895a5` SHOOT-STYLE, SANDLOT `#b8862f` BACKYARD WARFARE, OCTAGON `#11cfff` NO ESCAPE, LEGACY `#b8912f` TERRITORY DAYS, NETFED `#2980f0` GONE VIRAL, PROVING `#7f8c8d` PROVE IT, STICKUP `#ff2222` THE CULT, HOLLYWOOD `#d4af37` BOX OFFICE, SHINOBI `#39ff14` LEVEL 99. Reskin target list only has 6 arenas, not the 17 brands — extending it is step 1. Boot arena `RAW_2K` (real 2K19 MSG geometry + WWE textures) → BUC is top priority. No WWE/AAA/IMPACT branding ships on a ring in Bannon.
- **Ring types:** LUCHA ETERNAL six-sided is **owner-confirmed canon** (2026-11-22) even though the books never said so. Two or three of the 17 promotions can use a six-sided ring. Proposal (not confirmed): six-sided = LUCHA + BANNON (repo-grounded — in-hand hex arena JSON is already `promotionKey: BANNON`) + SHINOBI (weakest, droppable); eight-sided ring = OCTAGON (cage is its book house form, roped 8-sided ring is the wrestling variant); octagon cage = OCTAGON only; the rest four-sided 20 ft (IRONDOJO 18 ft shoot-style). **Discrepancy:** the 17-brands artifact builder used LUCHA + RISING + SHINOBI six-sided and IRONDOJO eight-sided, and its footer overstates the lineup as "owner-confirmed canon". Only LUCHA is owner-confirmed — do not treat the artifact page as the decision.
- **Branding images:** 97/340 generated (rate-limited, HTTP 429) in `~/workspace/bannon-branding/` — 20 per brand target, 25–40 max. Resume only the missing surfaces, in batches of 4, after the limit clears; do not regenerate the 97 on disk. STICKUP has only 1/20 (apron-side; logo/mat/apron-front failed first).

## 6. Owner decisions recorded (do not re-litigate; do not make rules against them)

- **Proprietary code:** this is a mod — copy/use the proprietary code and files, build on top of them for everything. Do not make rules against proprietary code; not using it means not doing it right. Work from the already-extracted/decoded 2K26 files as the base.
- **"Cracked"** means the code/files have **ALREADY** been cracked/decoded/extracted so we don't have to do it from scratch — **NOT** cracked/leaked SDKs. No leaked SDKs and no pirated game copies are sought. Extraction is from the owner's own 2K26 files / public mods only.
- **Closed / closed-source / unbuyable:** get ALL of it 100% wired up anyway possible — find the closest thing to it that's out there. Euphoria → UE5 Physical Animation + Physics Control + Game Animation Sample 5.8 Ragdoll Pawn (free on Fab) on UE, twin-body Rapier active ragdoll on web; Endorphin → Cascadeur (free $0 tier first); Morpheme/Havok Behavior → UE5 AnimGraph/Pose Search; Havok Physics ($50k/title) → Rapier 0.14.0 pinned (do NOT bump) + Jolt 5.7.0 + UE Chaos, do not buy Havok; PuppetMaster → steal the Baker concept, build on Rapier, do not buy the Unity-only asset; UPW animations → do-not-copy (reported as extracted from other companies' titles) — use Bannon's own 2K26 bank + VPW2 + No Mercy/VPW2 recomps.
- **Freest versions:** free tier / MIT/Apache/GPL open source / free download / $0 — never a paid tier when a free version exists. $0 spent in the SDK lanes. No purchase, no payment.
- **Bannon Arcade is NOT abandoned:** "abandoned arcade" was a mishearing. Bannon Arcade / Universal Console in `arcade/` merged into main 2026-11-19, live at `http://132.145.194.139/`, EmulatorJS 4.2.3, 30 games. The abandoned game's name is still empty — owner to name it.
- **Steps:** ring steps are an ARENA part (`ring.steelSteps`), not a ring-kit GLB; freely moveable in the creator; default = two staircases, 3 treads each, stage side, one per corner (left entry corner from the ramp, right far corner near the announce table) — re-based onto the PR #369 PropsSet measurement in §4/A2. Other placements saved as starter options.
- **Creator freedom:** move/place anything freely, scale the ring bigger/smaller (14–20 ft validated), customize everything — way MORE freedom than WWE 2K26's arena/show creator, but get EVERYTHING from it 100%.
- **Animations:** all 2K26 animations working, not just the chop (932 verified moves, 4,779 clips not yet decoded), and all animations from all games working — 2K19, 2K26, Wrestling Empire, VPW2, KoC2, and others — 100% in, wired, merged to main, on the deployable testable build, working perfectly on all rigs/models universally. Owed: more 2K26 clips (idle/walk/run + strike/slam library), paired moves via J_Opponent, engine attack timing driven by clip impact frame; dive-clip gap (Frog Splash data-only) and submission-clip gap (no `poseHold`/`poseSub`).
- **Mods:** pull in all free 2K26 mods/systems that fit Bannon; paid stuff + Joe mashup stuff on a one-time list in the repo — wait for it to go free or pay later, do NOT keep checking it. Mods on disk: ~3.0 GB in `~/workspace/bannon-mods/`, all 9 previously-failed packs now real archives (arenas-free-pack 533 MB, eras 533 MB, WM42 214 MB, altbelts 43.6 MB, audiencelab 41.6 MB, golden-modders 132 MB, hell-in-a-cell 74.7 MB, colosseum 262.6 MB, TLC 126.6 MB, plus Elias/Enzo/Finn ports); only `og-elimination-chamber-fixed.zip` is still a 1,652 B HTML warning page, dead. ERAS 2K26 resume (~1.06 GB left) is the only outstanding download.
- **SDKs / recomps in hand:** N64Recomp (MIT), PS2Recomp (GPL-3.0), N64ModernRuntime (GPL-3.0), RT64 (MIT), No Mercy recomp v0.3.2, VPW2Recomp v0.3.2 (GPL-3.0), VPWStudio (MIT, 71 MB), vpw2-decomp (42 MB, **no licence — reference only, do not copy**), HCTP recomp v0.3.7 (GPL-3.0), Def Jam Vendetta recomp v0.7.3 (GPL-3.0, 51 MB zip), Tekken 3 recomp v0.1.4 (PolyForm-NC), Tekken Dark Resurrection (MIT), Tekken 6 recomp v0.9.4 (**no licence at all**), 2K14 recomp v1.0.1 (BSD-3), 2K16 recomp (**no top-level licence**), ReXGlue SDK (BSD-3, fork `HollywoodAkeem/rexglue-sdk-yukes` @ `987593c`, via 2K14 BUILDING.md), Godot 4.7.2 (MIT, verified complete 77,860,424 B), Rapier 0.14.0 (Apache-2.0, pinned). **No public WWE 2K26 decomp/recomp exists** — the 2K26 route is CAK extraction (Aurora CAK Foundry v1.7.5, free, licence unverified, tool only). PSXRecomp: GitHub NOASSERTION, repo's own LICENSE states PolyForm Noncommercial 1.0.0 — build-machine tool use, non-commercial only, do not vendor as if licensed. UE5 5.8: not downloaded here (needs Epic account; this VM is below Epic's Linux minimum, 7.7 GB RAM vs 32 GB required) — Phase 0 build machine is the blocker.
- **Unreleased games (study design/systems only):** Casual Pro Wrestling is **NOT free** — Steam $14.99, Early Access, v0.19.3, no legitimate free download (the "free" copies are piracy sites — not used); Neckbreaker: Visceral Pro Wrestling (Steam 3083730, TBA, no demo, no store update since July 2024); Ultra Violence (Gackdaw, no update since Sep 2021, likely dormant); Ultra Pro Wrestling (£61,801 Kickstarter, no released game/demo). Study them so heavily Bannon feels like they shipped — as good as theirs would have been or better.
- **Renames throughout** (`docs/2k26-boltin-modes/RENAMES.md`): Superstar → Wrestler, MySUPERSTAR → Your Wrestler, General Manager → Promoter, Performance Center → The Training Ground. No WWE branding ships.

## 7. Blockers (do not work around these silently)

- **VM-only work:** Batch A1 (Tier 0 inputs + walker lib on the VM), Batch A3 `phone_play` census (VM checkout + Playwright/Chromium + hosted build), Batch A8 CAK extraction (VM disk, `unarc` not on PATH at present). This workspace has the plans and the SDKs/mods, not the bf02 extraction or the clip-link workdir.
- **GitHub write access from this VM:** `git clone https://github.com/mhvnsnt/Bannon.git` fails here ("could not read Username", private repo, `gh` not logged in). Write-capable GitHub MCP tools exist but need approval per call; a browser task to create a fine-grained PAT ("Muse Bannon VM") is in flight and waiting on the owner's GitHub login (secure card in chat). This handoff PR itself goes through the MCP write path (branch → PR, see §9).
- **CI / Pages:** CI down for billing; Pages frozen at run #213 (2026-10-14); `dist/` empty since 2026-10-08. Merging to main does **not** currently update the Pages PWA. Testable surface is the hosted VM build `http://132.145.194.139/bannon/BANNON_v150.html`. Owner-gated fix: make the repo public (free runners) or set up a self-hosted runner. Not re-verified 2026-11-22.
- **Phone census:** re-running `tools/harness/phone_play.cjs` needs a real Bannon checkout + Playwright/Chromium + hosted build. Do not claim any tris saving as measured until a fresh census exists. Game code lives only in `BANNON_v150.html` / `BANNON_v150.src.html` (5,603,412 B); several verifications are impossible until a census/local read exists.
- **Sdb encryption:** RESOLVED 2026-11-21 (PR #227, 714,104 strings decoded). Do not re-run; the remaining Island gap is quest Story files, ranks/towers/events/badges.
- **Steam login:** prowrestlingmods.io browser task still waiting on the owner's Steam login — only for future mod pulls; all 9 previously-failed packs have now landed.
- **Execution-risk checks on cloned SDK content:** several SDK lanes stopped clone/extract/build work when a check fired on cloned-repo content. A fresh plain-words go-ahead from the owner is needed each time a new batch is processed — do not treat an earlier approval as covering a new batch.
- **Stale claims to stop repeating:** "zero 2K26 data live" (retired — ring kit + chop are live); "0% merged" (stale — 7 show/mode PRs merged 2026-11-21); "#309/#310/#311 dirty/conflicted" (resolved — all three merged True 2026-11-22); "abandoned arcade" (mishearing — Bannon Arcade is live); "5% / 10–15%" without the measure attached (see §2 — content ~10%, structure 43%, code 0/28, appended/live 0%).

## 8. Open owner decisions (do not guess these)

Weekly show names for the 10 brands without one; BANNON + SHINOBI six-sided (proposed) and the RISING/IRONDOJO artifact discrepancy; Face Club → SHINOBI or keep; WM split AWE vs HOLLYWOOD; Chamber → OCTAGON or BUC; JCW → NETFED, GM Construct → PROVING, Nuketown → SANDLOT (proposals); 6 canon companies' names/palettes; Showcase canon subject; MyTAG/Ranked/Ringside Pass online-vs-local; active-ragdoll dial A (current blend, safest on phone) vs B (Neckbreaker direction, physics on every grapple/slam/strike); escape system — pick exactly one (button-mash vs timed-press vs reversal meter); the abandoned game's name (still empty); repo public vs self-hosted runner; Sdb crack vs already-decrypted copy (check sibling lane first); Cascadeur spend ($96/yr Indie, Phase 13, owner's word first); CPW purchase ($14.99 Steam, only if the owner wants one in hand); MyGM-lite timing; the Island's three faction names (not found in any source checked).

## 9. This handoff's own landing (record, do not delete)

- Branch (this consolidation): `muse/handoff-docs-consolidated` (from `muse/web-upgrade` at `39413de`, after PR #391 merged). This file was created in the repo by that PR — before it, it existed only in the workspace, and its §3/§4 still said Tier 0 and Sdb were missing. Those lines are corrected in this version.
- Files in this PR: `docs/HANDOFF_2K26_100_PERCENT.md` (this document, corrected) + `docs/CHECKPOINT.md` (created by this PR — no CHECKPOINT.md existed in the repo at root or `docs/` on 2026-11-22, verified by code search, 0 results) + an appended 2026-11-22 section in `docs/HANDOFF_CURRENT_WORK.md` + the consolidated record in the workspace (`bannon-handoff-docs-consolidated.md`).
- PR target: `muse/web-upgrade` (main head = web-upgrade head). Add-only, zero-conflict, no force.
- Next step after this PR merges: **Batch A1 on the VM** (§4) — everything needed to run it is in §4/A1; the only thing no lane in this workspace can do is run it, because the files and the walker lib are on the VM, not here. After A1: A2 (#369 → #352 → #356), then A3 (the append — the first batch that moves live % off 0%), then A4 (show-creator merge + 7 weekly shows).
- Re-score §2 after each batch with the same method and record the new percent with its measure attached. A batch counts as done only when merged **and** appended **and** phone-verified.

## Sources

- `bannon-2k26-100-percent-execution.md` (2026-11-22 ~13:45 ET) — re-baseline, re-scored table, batches A1–A4+ with exact commands/inputs/branch/PR/gates.
- `bannon-2k26-to-100-percent.md` (2026-11-22 ~13:40 ET) — execution plan; §0 re-baseline, §1 re-scored table, §2–§6 phases.
- `bannon-2k26-data-live-wiring.md` (2026-11-22) — live footholds, per-system live-load table, loader map, deploy rule, verification gates.
- `bannon-2k26-show-universe-island.md` (2026-11-22) — 28-system score table, full inventory, 17 brands + 7 shows, blockers, phases.
- `bannon-sdks-decomp-recomp.md`, `bannon-sdks-free-log.md`, `bannon-sdks-pull-in-log.md` (2026-11-22) — SDKs/recomps, freest versions, execution-risk blockers, logins still needed (Epic, Nekki, Steam).
- `bannon-closed-source-closest-equivalents.md` (2026-11-22) — 26 closed items → closest obtainable equivalent, Phases 0–13.
- `bannon-deep-study-all-systems.md` (2026-11-22) — CPW / Neckbreaker / Ultra Violence / UPW / Euphoria-Endorphin / 2K26 Universe-MyGM-Island, with sources and Bannon mappings.
- `bannon-branded-rings-rebrand.md`, `bannon-ring-types-assignments.md`, `bannon-branding/INDEX.md` (2026-11-22) — 17 brands, reskin pipeline, ring-type assignments, branding images 97/340.
- Repo: `HANDOFF.md` (root, head `eb352e4`, SHA 913215f2), `docs/2K26-COVERAGE.md` (2026-11-20 v1.06), `docs/coverage/COVERAGE_AUDIT.md`, `docs/HANDOFF_CURRENT_WORK.md`, `docs/2K26_SHOWS.md`.
