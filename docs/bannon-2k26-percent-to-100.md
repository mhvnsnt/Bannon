# Bannon — WWE 2K26 to 100%: fresh audit (2026-11-22 ~19:00 ET / 2026-11-23 00:00 UTC)

- Repo: `mhvnsnt/Bannon` (private). Main head: `eb352e4` (PR #357, 2026-11-22 16:45 UTC) — unchanged all day.
- Web-upgrade head: `39413de` (PR #391 merged 2026-11-22 22:23 UTC) per latest lanes; earlier lanes saw `3e65f2a`/`3e65f2ab` (PR #385) then `2ce41ce0` (PR #390). **Main = web-upgrade is FALSE.** Web-upgrade is ~20 merges ahead of main.
- Method: four parallel file-grounded lanes (A code/files/append/live, B modes/creation/arenas/characters, C animations/audio/UI/Island/Story/MyGM/Universe, D extraction/CAK/mods/hidden/stale docs). Workspace files + Lane A's own curl of the live build. No repo checkout, no git auth (`gh` not logged in, `git ls-remote` fails "could not read Username"), no live GitHub re-check in Lane C/D — PR states are as verified by cited lanes, with dates. Do not move a number without a new audit.
- Owner question: how much of WWE 2K26 code do we have, what percentage are we at to 100%, what do we have left, what have we not gotten yet, what all needs to be done.
- **Do NOT invent a single number. Keep the measures separate — they measure different things.**

## 0. Headline — separate percentages

| Measure | Fresh audit (2026-11-22 evening) | Status vs prior |
|---|---|---|
| Whole-game mapped | **38.5%** (52,119 files / 60.71 GB, upper bound) | Unchanged as a document — `docs/2K26-COVERAGE.md` v1.06, 2026-11-20. No new coverage doc landed. |
| Whole-game extracted | **≤1.8% (7,100 files / 2.90 GB) — STALE, understated** | Since v1.06: #356 bf02+bf50 CAKs, #374 fg-04 (166 files, ~785 MB), #384 bf01 moveset layouts (28 files), #385 wave-2 audit all merged into web-upgrade. Do not quote ≤1.8% as current. Re-audit (v1.07) owed from a web-upgrade checkout. |
| Whole-game decoded + verified | **≤0.2% (~0.36 GB) — STALE, understated** | Since v1.06: Sdb 714,104 strings (~57 MB `.strings.json`), Tier 0 JSONs, #352 150 baked clips. Same re-audit owed. |
| Content-surface (2K26 alone) | **~10%** (style/parity) | Unchanged; no new audit. |
| Structure (28 systems, score ≥1) | **13/28 ≈ 46%** (was 12/28 ≈ 43%) | +1: Stables 0→1 (TeamsTable decoded, 40 teams). No system at score 2 yet. |
| Code (systems at score 2: values decoded + wired + playable) | **0/28** | Unchanged as a wiring statement. Decoding alone never scores 2. |
| Appended / live in playable build | **NOT 0% — Lane A verified by own curl** | **Correction:** A0 append bricks + Sdb brick ARE live on main (see §1). Remaining append: modes ×4 + creation ×1 + Tier 0 ×1. Island brick loads inert (`ENABLED=false`). Appended ≠ enabled ≠ playable. |
| Strict floor (source files literally loaded by engine) | **~0.3%** (522 / ~195,000) | Unchanged (v1.06). |
| Live footholds in a match | **2: ring kit (PR #351) + chop clip 4662 (PR #353)** | Unchanged. Only 1 clip live in a match. |
| Open PRs | **~27** (per lanes ~22:15–22:31 EST) | See §8. Zero reviews on every queue PR. |

**Plain answer:** we have a lot decoded and merged, almost nothing wired live. The decode work is far ahead of the wiring work. The next rung is append + wire + phone-proof, not another decode.

## 1. Live build — verified by Lane A curl (not carried)

`curl -I http://132.145.194.139/bannon/BANNON_v150.html` → **HTTP 200, 5,614,597 B, Last-Modified 2026-11-22 16:49:46 GMT**, sha256 `cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c`. Size matches main @ `eb352e4` exactly — deployed build is main, not a side build. VM flaky later (timeouts / 000 on re-probes) — re-check before relying on it.

Live file grep counts (Lane A, downloaded file):
- IN HAND live: `BANNON_CREATE_SHOW_2K26 = {` (10 hits), `BANNON_2K26_MODES = {` (4), `BANNON_GODWITHIN_ISLAND = (function(){` with BEGIN/END markers (11) — **but `BANNON_GODWITHIN_ISLAND_ENABLED = false`, loads inert**, `BANNON_2K26_CHAMPIONSHIPS` (4), `BANNON_2K26_MATCHTYPES` (4), `BANNON_CREATE_ARENA_2K26` (13), `BANNON_ARENA_2K` (33), `BANNON_RING_2K` (7), `BANNON_K26` (3), `BANNON_CROWD_2K` (14), `BANNON_SDB2K26` (8 hits).
- NOT live: `BANNON_2K26_TIER0` **0 hits**; `BANNON_2K26_RENAMES` / `MODE_SCREENS` / `SETTINGS` / `HUDS` 0 each; `BANNON_HIDDEN_ASSETS`, `BANNON_RING_NSIDED` 0 each; `BANNON_DESK` 0 (#371 merged to web-upgrade only; fix #387 open).
- Tier 0 JSONs live: `assets/creation/wwe2k26-tier0-teams.json` **404**; `assets/matchtypes/wwe2k26-match-creator-tables.json` **404**; `assets/modes/wwe2k26-universe-data.json` **404**.
- Sdb JSON live: `assets/data/wwe2k26-sdb/ENG.strings.json` 200 (partial download, timeout-truncated; full SHA verified by Tier0/Sdb lane); `assets/modes/wwe2k26-mygm-stars.json` 200, 45,868 B.
- `BANNON_v150.src.html`: **404** on clean HEAD request.

**Append marker bug (Lane A, confirmed by grep):** `append_bricks.py` builds markers from filenames (`<!-- BANNON · 2K26_MODES`, underscore) but bricks use spaces (`<!-- BANNON · 2K26 MODES` ×1 present; `2K26 MATCHTYPES` header ×0 though brick code present). **Running `append_bricks.py` unpatched would double-append the 5 live bricks.** Fix `marker()` to exact space-separated headers first, and add `BANNON_2K26_TIER0.html` to the append list (in none of the three scripts).

## 2. Count reconciliation

| Number | Verdict |
|---|---|
| Mapped 38.5% / 52,119 / 60.71 GB | Last audit, unchanged as a document (v1.06, 2026-11-20). |
| Extracted ≤1.8% / 7,100 / 2.90 GB | STALE — understated (see §0). |
| Decoded ≤0.2% / ~0.36 GB | STALE — understated (see §0). |
| 97 landed clips (99 entries) | **Resolved:** 97 landed AnimIT clips, 26 motions, 71,130,093 B (PR #231). "99" = 97 clips + manifest + decode-report (Lane C); Lane A notes 99 is also the championships/belts registry count — do not quote "99 clips" without `selection-all-verified.json`, which does not exist in the repo. |
| 169 decoded / 4,829 records / 932 verified moves / 4,779 undecoded | **STALE.** Current census: `animit-coverage.json` (web-upgrade only) — **11,372 rows, 5,277 decoded/parsed, 5,890 bank-not-extracted, 97 landed**. "Decoded 5,277" = parsed records, not landed playable JSONs (97). |
| 34 book matches | **Superseded: 136 matches** grep-verified (see §6). |
| Branding 97/340 | **Stale: 137 on disk** (INDEX header stale; body total 137). 66 at target px (INDEX claims 62 — 4-file discrepancy, needs per-surface audit). 3 brands complete (NETFED, PROVING, SANDLOT 20/20). 203 missing. |
| Mods on disk ~3 GB | **Stale: ~5.6 GB total, 25 zips = 4,594,234,654 B** (Lane D). |
| ERAS truncated 533 MB | **Stale: resume COMPLETE, 1,588,452,459 B, sha256 `b7117bcf…`, `unrar t` all OK.** 24 `.arenaprofile`s + `.sharesdb` extracted. No standalone `ERAS.cak` file exists in workspace — it is in hand only as a verified archive member (1,971,545,607 B uncompressed); `unrar x` never re-run after resume. |
| Main = web-upgrade | **FALSE.** Main `eb352e4`; web-upgrade `39413de` (PR #391). |
| "0% appended" | **FALSE** (see §1). |
| "Sdb 0 decoded — encrypted" | **FALSE** (see §3). |
| "Tier 0 missing / A1 DO FIRST" | **FALSE as a decode** (see §3). Wiring remains. |

Re-audit (v1.07) must run from a web-upgrade checkout, counting merged files/bytes for bf02+bf50, fg-04 166 files, #384 28 files, #385 audit rows, Sdb 12 JSONs, Tier 0 6 JSONs, then re-issue `docs/2K26-COVERAGE.md`.

## 3. Decodes DONE — do not re-run (verified, blob SHAs in bannon-missing-tier0-sdb.md)

| Decode | Evidence |
|---|---|
| **Tier 0 bf02, 2026-11-20, on main** | All 8 files: `assets/creation/wwe2k26-tier0-teams.json` (40 teams, SHA `1fc851b9…`), `wwe2k26-tier0-entrance-assignments.json` (631 entrance sets, 606 victory, 2,080 hash registry, 304 motion rows, 302 trons), `assets/matchtypes/wwe2k26-match-creator-tables.json` (156 configs, blob `5218a65f…`), `assets/modes/wwe2k26-universe-data.json` (29 named shows, blob `acb23bbb…`, 216,319 B), `assets/modes/wwe2k26-mygm-stars.json` (479 stars, 63 phrases), `assets/data/wwe2k26-tier23-tables.json` (31 tag finishers, 74 gameplay-group sections), brick `tools/bricks-2k26/BANNON_2K26_TIER0.html` (146,239 chars). Raw `.jsfb` inputs NOT in repo — VM-only. `CharProfileTable.jsfb` deliberately not re-decoded (14,999 records live only in VM workdir). |
| **Sdb, 2026-11-21, PR #227** | 12 `.strings.json` + manifest under `assets/data/wwe2k26-sdb/`, **714,104 strings** (674,030 main + 40,074 Orion; ENG 112,310 keys, 8,548,195 B, SHA-256 `49b46193…` live-verified). Decoders vendored. StarPhrases join 63/63. Brick `BANNON_SDB2K26` appended + live (8 hits, §1). |
| **MatchCreatorTables + UniverseData** | Both decoded 2026-11-20 (above). Real gap is semantic: presence-bitmasks not scalar values; config→match-type mapping NOT in file; definition hashes unresolved (not FNV-1a-32). Needs `GameTypeData.jsfb` (bf01, in 7 unknown CAKs). |
| **Mod-pack clips — NEW this evening** | `bannon-modded-move-packs/decoded/raw/` now holds **135 clip JSONs + manifest (213 MB, 23:56 UTC)**, `verification-report.json` (23:58 UTC): **135 unique clips, 137 rows covered, 135 passed, 0 failed**. Workspace-only, not landed in repo, 0 playable. Next: repo landing (branch `muse/all-animations-mod-moves` → web-upgrade, CHECKPOINT first). |

Remaining Sdb gaps: numbered move names ("Spear 16", "F-5 1" absent from live ENG; only 49/8,516 moveset display names appear), team/belt-name hash joins (hash function unknown), MatchCreator definition hashes unresolved, bf01 copies.

## 4. The 28 systems (score 0 missing / 1 structure / 2 values decoded + wired + playable)

**Totals: 13 at 1, 0 at 2, 15 at 0.** (Was 12/0/16; Stables 0→1.)

| # | System | Score | Status | Next step + blocker |
|---|---|---|---|---|
| 1 | Create-A-Show (9 sections) | 1 | Editor mirrors all 9; brick #188 merged, not appended; `.showprofile` Bannon-defined (19 fields), no 2K format; React `ShowCreator.tsx` (6 sections, #170) not merged with brick | Extract `CreateShow/` 42 files + `ShowPresentation.jsfb` + screens (VM/CAK); append; creator merge. Blocker: extraction + A3 append |
| 2 | Universe (167 actions) | 1 | 167 UNI_Action + registry + brick #174 merged, not appended; **values decoded** (29 shows) | Wire into `BANNON_UNIVERSE`; extract+decode `Subtitle_Universe.jsfb` 118 KB (bf01, missing). Blocker: append/wiring, VM extract |
| 3 | Universe Wizard | 0 | None in Bannon | Build Bannon-original after UniverseData wiring |
| 4 | WWE Draft | 0 | None (max 8 drafted/playthrough) | Build Bannon-original after UniverseData wiring |
| 5 | Watch Show mode | 0 | None | Build Bannon-original |
| 6 | Promos (11 files) | 1 | Structure wired; `Subtitle_Promo.jsfb` 329 KB missing | Extract + decode (VM) |
| 7 | MyGM (30 tables) | 1 | 30 tables inventoried; **stars/DCGs decoded** (479 stars, 63 phrases); Dramas 358 KB undecoded; only 2/44 decoded | Wire 30 tables (50-week season, Power Cards, GM→Promoter); decode Dramas. Blocker: wiring/append |
| 8 | MyRISE (2,451 files) | 1 | Structure wired → `BANNON_CAREER`/`BANNON_STORY`; chapter contents + `Subtitle_Career.jsfb` 19 KB missing | Decode chapters (VM) |
| 9 | Showcase: Punked (89 files) | 1 | Structure wired; Master/Config + `Subtitle_Showcase.jsfb` 17 KB missing | Decode (VM); **owner decision:** Bannon canon subject |
| 10 | MyFACTION (757 UI paths) | 1 | Structure wired; `BANNON_CARDS` offline equiv.; card values in unextracted MyF files | Extract MyF values (VM) |
| 11 | Tournament (16 files) | 1 | Structure wired; flow/values missing | Extract TournamentFlow (VM) |
| 12 | Island / Orion (808 files) | 1 | 408 `.jsfb` decoded (registries 12/12, OrionRewards 861 rows, 5 Ch.1 reward superstars 1465–1469 named); `Story_*.jsfb` ×16 NO SOURCE; Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips NO SOURCE; `Subtitle_Orion.jsfb` not found anywhere | Append Island brick (#196 merged, not appended, loads inert); pull NO SOURCE files (VM/CAK). Sdb dialogue blocker is GONE — dialogue words exist in Sdb; wiring them into quests is open |
| 13 | Performance Center (13 drills) | 1 | List wired; drill contents missing | Extract → `BANNON_WARM` (VM) |
| 14 | GhostWriter (22 files) | 0 | Missing entirely; documented structure only | Extract + decode first (small, VM); fallback build Bannon equiv. |
| 15 | Cutscene engine (12,728 files) | 1 | Refs wired; assembly contents (3,610 files) missing | Extract assembly (VM, disk-gated) |
| 16 | Highlight Reel (189 files) | 1 | Refs wired; contents missing | Extract reel contents (VM) |
| 17 | Jukebox / music | 1 | Engine has `BANNON_JUKEBOX`; `MusicList.jsfb` 64 KB missing | Decode `MusicList.jsfb` (VM) |
| 18 | Championships + MITB (99 belts) | 1 | Registry wired (99 belts, 12 logo groups); belt display names now available via Sdb (hash join open); belt art/geometry 2.3 GB in bf01/02/03 not extracted | Belt-name hash join; extract geometry (VM, 2.3 GB) |
| 19 | Match types (33) + rules | 1 | 33 types wired; **rule VALUES decoded** (156 configs); brick #174 merged, not appended | Wire values into `applyToMatch`, clear `rulesPending2k26`; append. Blocker: wiring/append only |
| 20 | Stables / tag teams | **1** | **Values decoded:** 40 teams, 9,329 chars (2026-11-20) | Wire 40 teams into divisions/participants; `StableAnnounceStrings` missing |
| 21 | MyStats | 0 | `MyStats_Database.db` 139 KB missing | Extract + decode (VM) |
| 22 | Director (camera) | 0 | `director2_wwe.iff` 1.78 MB missing | Extract + decode (VM) |
| 23 | Post effects / palettes | 0 | Missing (bf01) | Extract (VM) |
| 24 | Hide/culling | 0 | HideCtrlData 6.8 MB missing | Extract + decode (VM) |
| 25 | Tutorials / FTUE | 0 | `TutorialModes.jsfb` + FTUE subtitles missing | Extract + decode (VM) |
| 26 | Community Creations (27 files) | 0 | Category data reusable; upload/download live-service, not replicable | Pull category data offline; local `.json` export/import |
| 27 | Online (94 files) | 0 | Live-service; config tables reusable offline, not pulled | Pull config tables offline only |
| 28 | String DBs (12 + 6 Orion) | **1, NOT 2** | Decoded PR #227 (see §3). Caveat: two lanes contradict on Sdb append status — Tier0/Sdb lane claims brick appended/live; everything-wired lane says code search shows zero brick hits in `BANNON_v150.html` on web-upgrade. Lane A (this audit) found 8 hits in the live main file — treat as appended on main, verify on web-upgrade checkout. | Verify append on web-upgrade, then wire strings into belts/UI/Island dialogue |

**Shows per promotion:** 7 weekly shows defined (Book 5 verbatim: MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE) — **0 shipped** (no `.showprofile` + arena + reskin proven by RUN SHOW + SIM SHOW). Other 10 brands' weekly show names do not exist in repo — **owner decision**.

## 5. Animations

- **2K26 AnimIT:** 97 landed clips (26 motions, 71.1 MB, PR #231); only chop 4662 (138f, 73 tracks) live in a match (PR #353). PR #352 150 baked clips merged 2026-11-22 19:51 UTC into web-upgrade — data half only, engine half blocked on open PR #130. Gates open: #130 (move-execution seam, stacked on #117), #148 (J_Hips root motion, 138 PARTIAL→FULL), #147 (side-by-side viewer, Bannon side only 0.43s Gore fragment).
- **Mod packs:** 35 moves / 137 clips; **135 decoded this evening** (see §3), workspace-only, 0 playable. 8 defs-only moves have no clips — do not fake them.
- **2K19:** 973 clips in Bannon format (engine's existing bank) + 279 YANM; blocked on #148 + #147.
- **VPW2:** 14,118 moves / 6,291 clips as moveset JSON; blocked on PR #128 (open, Mars reviews first). **PR #128 is now MERGED to main** per mod-pack lane — NPY→Bannon conversion + retarget are the next unlocks.
- **Tekken:** 383 clips, all PARTIAL, no clip mapped to a named Bannon library move; receiver pairing owed.
- **KoC2:** 0 decoded; MVS bitstream crack is the longest pole, do last.
- **No Swanton / RKO / ladder-launched finisher clip exists in any in-hand source.**
- Paired moves (J_Opponent): not live; dive gap (`poseDive` procedural, Frog Splash data-only) and submission gap (no `poseHold`/`poseSub`) open.

## 6. Audio / UI / Story Mode

- **Audio / video:** `.bk2` — 3 in repo on main (Titus O'Neil, 11,597,868 B) + 11 in workspace zips (1,009,254,612 B; five Enzo/Cass files near-identical ~198 MB, verify on decode); 219 files / 5.45 GB in bf90 catalogued only. 0 decoded; route RAD Video Tools / Bink2ForUnreal on VM, study-only — Bannon ships MP4/WebM, never `.bk2`. Voice/music: **0 minutes generated.** Picks verified: Kokoro-82M + Qwen3-TTS + Gemini Flash TTS (hero-only, 10 req/day since 2026-11-03); ACE-Step 1.5 + Stable Audio 3.0; MusicGen/Suno-free/Udio rejected on licence. `MusicList.jsfb` 64,392 B (bf01) missing. Volume floor (~2h VO + ~2h music) was computed on stale 34-chapter count — recompute on 136.
- **UI:** 8,073 paths, 83 screens, 96 projects, 29 state machines, 69 ingame_HUD layouts — catalogued only. Only parsed screen: `CAS_Screens.jsfb` (159,872 B, `CasS`, 332 strings). Real main-menu file is `SmartMenu_Screens.jsfb` (39,560 B); `MainMenu_Screens.jsfb` does not exist. HUD layouts all legacy `2K18_`-prefixed; Bannon HUD is 1v1-only. PR #384 merged 2026-11-22 20:51 UTC (28 files, 3,961,082 additions) but landed paths **unverified** (guessed path doesn't exist on either branch; file-list call hit GitHub 429).
- **Story Mode:** Book TXTs in hand locally (`~/workspace/bannon-ottr-txt/`, 36,653 canonical lines); **136 matches grep-verified** (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0 — Bk7 is a game-design doc, no matches). 2K26 Showcase "89 files" is a path registry only (`Features/Showcase/` doesn't exist in repo); 2K22–25 Showcase files zero anywhere. No StoryMaster/StoryModeConfig/STY_ chapters exist; design doc (pick-a-character winner/loser paths, RTR cutscenes) in hand. Live play is 1v1-only, so multi-man chapters are sim-first. Owner calls open: Life in Limbo / Isolation rules, Zero Point's death.

## 7. Arenas / characters / rings / branding

- **Arenas:** 37 `.arenaprofile` profiles IN HAND as data only (local copy verified, 37 entries, 56/58 fields each; packs byRev 7, ERAS 24, WM42 4, JCW 1, GM 1; 35/37 map onto 2K19 GLB sets, 2 procedural). **0 live** (brick #188 merged, not appended). 88 PropsSets in repo on web-upgrade only (`wwe2k26-arena-propsets.json`, 1,066,622 B, SHA `d7ddd2ca…`), not on main, not on local disk. Steps default merged PR #369 (28/88 two stairs at (+304.4, 0, ±304.4) cm → (+3.044, 0, ±3.044) m, yaw 45°/135°), but `BANNON_RING_2K` on main places **no steps at all**; stage-side label mapping unresolved (−Z vs −X). Arena geometry beyond ring kit: NOT IN HAND (only 17 ring-kit GLBs extracted; 2K19 shells 34 GLBs / 71 MB in workspace, 781/866 meshes textured, not in repo, not eye-checked).
- **Characters:** 936-charId audit waves 1+2 merged to web-upgrade (#358 18:53 UTC, #385 21:10 UTC; files `2k26-model-audit-w1.json` 1,171,788 B, `w2.json` 1,471,777 B). Wave-2 commit: 504 of 937 charIds named — **936 vs 937 discrepancy, 1-id, unresolved**. #385 "247 slots unmasked" is a **name-join table, NOT an Sdb decode** (no repo evidence; "unmasked" hits are model-variant names). Name registry on main: `assets/data/wwe2k26-charid-names.json` (32 KB): 255 charIds, 225 named, 40 with model. 80 stock GLBs texturing: CATALOGUED ONLY, PRs #359–#367 **never re-verified** — do not quote their states. Stock GLBs in repo `assets/models/2k26/` (99 wrestler dirs; e.g. iyo_sky 103,798 tris, alexa_bliss_2019 90,967, jey_uso 79,478, cm_punk 77,044; range 30,084–103,798). **Zero character GLBs on local disk.** Only Cody/Punk/AJ/Flair re-converted to 16 skin influences; twist-helper driver undriven.
- **Ring kit (live):** 17 GLBs, ~30 MB, PR #351 — only live 2K26 geometry. Placed ring 121,076 tris (re-measured). Decimation owed (rope 4,064→400/span, barricade 48,448→8,000, ring ≤40k). Kit dir in **neither** deploy list at `eb352e4` despite handoff claim.
- **Six/eight-sided rings — IN HAND in workspace, NOT in repo, NOT wired:** sixsided_aaa/impact/bannon 864 tris each; eightsided_ring 1,140 tris; eightsided_cage 660 tris (fence 2.40 m vs spec 1.753 m — owner call); faceclub_ring 1,224 tris + faceclub_arena 7,719 tris (6,563/7,719 textured, 85%); shinobi_island_arena 2,853,124 B + ring 1,668,060 B (reskin DONE, eye-checked); **tna_sixsided_ring.glb 1,066,044 B, 17 meshes, 1,482 tris — DECODED from TNA PS2 (PHM/VIF)**; tna_sixsided_ring_lucha.glb 1,117,360 B (LUCHA rebrand DONE). Wiring drafts only (`bannon-rings-6-8/wiring/`). PRs #391 (fresher) vs #389 (duplicate, stale base — one must close; #391 keeper). **7 ring GLBs (~1.2 MB) NOT in either PR** — VM git push owed. No ring size/shape picker in `ArenaCustomizer.tsx`. Owner-confirmed: only LUCHA six-sided. Hex scale: missing-arenas lane records settled ×1.0 true scale / shrink rect to 5.486×4.752 m; gap file still lists open — needs one owner confirmation to close.
- **Branding:** 137 PNGs in brand dirs (309 MB total; 189 PNGs incl. `resized/` 26 keepers + `superseded-wrong-aspect/` 26). Per brand: BUC/BANNON/JPCW/LEGACY/OCTAGON/RISING 8/20; AWE/HOLLYWOOD/IRONDOJO/LUCHA/MAPLE/NWC/SHINOBI 4/20; SANDLOT/NETFED/PROVING 20/20; STICKUP 1/20. 71 at wrong size (re-make set), 66 at target px. None wired into game (reskin target list covers 6 arenas, not 17). Next: resume in batches of 4 once HTTP 429 clears (STICKUP first), at §4 targets, PIL-verify.
- **Missing arenas:** 13 missing, **0 arena JSONs exist** (Dynasty's Labyrinth first; spec exists, no `dynasty_labyrinth.json`). 4-vs-7 problem unresolved (7 layers, 4 named gatekeepers; Book 4 grep not evidenced as done).

## 8. Extraction / CAK / mods / hidden assets

- **8 arena `.cak`s — IN HAND as opaque containers, FDIR-locked, Aurora only.** `bannon-cak-extracted/` (1.3 GB, `registry.json`) and `bannon-mods/extracted/` hold the same 8 — duplicated, ~1.39 GB each set, 121 GB free so not blocking. Total 1,391,560,722 B. Rev Free Pack 532,799,912 B (`RVFREE01`, SHA `2afcbb76…`); Colosseum 277,716,278 B; WM42 239,209,480 B; TLC 148,970,023 B; WM20 94,008,179 B; HIAC09 75,634,723 B; WM30 23,220,852 B; LIGHTTUBE 1,275 B (stub). 7/8 FDIR (`09 09 00 81`), payload entropy ≈7.95 bits/byte, no internal listing (7z cannot open FDIR). 16 `.arenaprofile`s parsed (ids 4, 181–183, 186–189, 888, 905, 990–993 + 2 Colosseum spares). WM30 no profile. Next: Aurora CAK Foundry v1.7.5 on Windows + owner's 2K26 install (Oodle). Blockers: Aurora dir `bannon-sdks/modding-tools/aurora-cak-foundry/` **empty**; GitHub release URL HTTP 404 (Patreon SHA `9616EFF6…`, unverified, no file in hand); no Windows host; Wine absent.
- **7 unknown CAKs + 15th Steam CAK — NOT IN HAND:** bf51/56/57/60/61/80/100, **95.94 GB stored, 87.6% of all CAK bytes**; 15th Steam CAK ~12 GB, number/contents not public. Source only v1.06 audit. Next: one CAK at a time on VM with disk relief first (`unarc` proven), TOC-read via `tools/2k26-coverage/catcak.js`, Aurora/BakeIT.Core only. Blocker: VM disk was 100% / 3.6 MB free on 2026-11-20 (re-check).
- **`.mcd`→GLB:** 13 weapon GLBs IN HAND in workspace (`bannon-weapons-glb/glb/`, 27 MB, SHAs computed Lane D — see lane report), untextured/undecimated, not in repo, not wired. **806 props NOT IN HAND:** 819-prop registry (823 `.mcd` entries / 809 with mesh, 422.96 MB `.mcd`; 2,221 `.dds`, 738 `.hkt`, 278 `.jsfb`; 800/819 "hidden" provisional, 19 creator-known; 12 props no `.mcd`). **0 `.mcd` files in workspace** — conversion VM-only via `tools/mcd2glb/mcd.py`. PR #395 (registry wiring) OPEN as recorded (branch `muse/hidden-props-registry-wired`, commit `13f4a8e`, 6 files, +762,731 B) — not re-verified live this lane. Next: merge #395, VM `.mcd`→GLB batch for 806, git push, BOTH deploy lists. Blocker: VM SSH / git auth.
- **Hidden props/systems/arenas:** props 819 (top: `6058_Arena_Seats` 45.59 MB, `6312_Elimination_Chamber2017` 12.38 MB, HIAC 2065/2066/2067, `2080_Wargames_Cage`, `2754_Goldberg_Backstage` 7.70 MB); systems 172 rows claimed (Lane D counted 189 table-row lines — figure not independently recounted; scores in it stale, see §9); arenas 5 hidden profiles IN HAND, geometry NOT IN HAND (HIAC 905, TLC 888 + `.propsprofile` 45 placements, WM20 slot unknown, Colosseum blank slot, WM30 no profile; + slotless JCW Lunacy, GM Construct). 103/222 part slots empty; 88 PropsSets decoded, only stairs censused.
- **Mods on disk:** 25 zips = 4,594,234,654 B (ERAS 1.5 GB, EnzoAndCassPorts 1.1 GB, Rev 509 MB, Colosseum 251 MB, WM42 205 MB, EliasPorts 167 MB, Golden Modders 127 MB, TLC 121 MB). NOT IN HAND: Mega-hosted free haul (URLs still needed from PWM, browser lane; MEGA CMD 2.7.1 installed), MediaFire WM33, Drive port packs, Sketchfab MMA Octagon (CC-BY, 3.7k tris, free login, browser-only), DUST Weapons Pack — **FREE Patreon post, not paid** (PAID-LIST-ONLY label stale). OG Chamber: **dead, 1,652 B HTML 404, confirmed 3×** — do not re-attempt; Rev pack Chamber is the replacement.
- **Pre-decoded staging:** `bannon-predecoded/` holds 614 files, 29 MB (README "EMPTY" stale) — source clones/recomps, not 2K26 decodes; do not count as 2K26 progress. `WECCL/` contains `weobf.exe` + DLLs — inventoried only, never executed.

## 9. Stale docs — exact contradictions

| Document | Claim | Verified fact |
|---|---|---|
| `docs/HANDOFF_2K26_100_PERCENT.md` §3 (PR #376, merged 2026-11-22 19:42 UTC to web-upgrade only, **not on main**, blob `271a9995…`) | Universe: "`UniverseData.jsfb` 238 KB missing" | Decoded 2026-11-20, 29 shows |
| same §3 | MyGM: "stars/DCGs missing (bf02)" | Decoded, 479 stars, 63 phrases |
| same §3 | Match types: "per-type rule VALUES missing" | Decoded, 156 configs |
| same §3 | Stables 0: "`TeamsTable.jsfb` 14 KB missing" | Decoded, 40 teams |
| same §3 | String DBs 0: "12 extracted, 0 decoded — encrypted" | Decoded PR #227, 714,104 strings |
| same §4/A1 | "Tier 0 bf02 decodes (DO FIRST, on the VM)" as unstarted | All 8 decoded 2026-11-20; re-run unnecessary |
| same §4/A6 | Sdb "0 decoded", "no dialogue words exist anywhere" | Sdb decoded + wired + live; dialogue words exist, DCS line-ID→Sdb join never run |
| same §2 | "Code 0/28, appended/live 0%" | Code 0/28 still true as wiring; **appended/live 0% FALSE** (Lane A curl) |
| `bannon-handoff-push/CHECKPOINT.md` (workspace copy) | Next step "Batch A1 — Tier 0 decodes", blocker "Sdb encrypted (0 decoded)" | Both stale |
| `bannon-hidden-systems-catalogue.md` §A1/A2; `bannon-hidden-assets-unhidden.md` §5 | Tier 0 / Sdb "0 decoded"; ERAS "truncated (533 MB)" | All stale (see §§2–3, 8) |
| `bannon-HANDOFF-2K26-100-percent.md` §6 | "ERAS resume (~1.06 GB left) only outstanding download", "mods ~3.0 GB" | Both stale |
| `bannon-2k26-mods-pull-in.md` | ERAS "PULLED-PARTIAL", TLC/HIAC/Colosseum "PENDING — downloading", DUST "PAID-LIST-ONLY" | All stale (pulled/verified; DUST free) |
| Gap file §2c/§2k | TNA "PHM blocked, no GLB"; hex scale open owner decision | TNA GLB decoded; hex scale recorded settled ×1.0 in missing-arenas lane — needs one owner confirmation to close |

**Fix:** correct `docs/HANDOFF_2K26_100_PERCENT.md` §3/§4 + CHECKPOINT.md to "decoded, in repo, wiring remains" — do not re-run Tier 0 or Sdb decodes.

## 10. Open PRs (as of lanes ~22:15–22:31 EST; zero reviews on every queue PR)

Merged into web-upgrade (not main) since `eb352e4`: #352 (150 baked clips, 19:51 UTC), #356 (bf02+bf50, 19:53), #358 (model audit w1, 18:53), #369 (steps, 19:59), #371 (desk, 19:57 — broken on arrival, field-name mismatch), #372, #374 (fg-04, 19:56), #375 (Audio v4, 18:46), #376 (handoff, 19:42), #384 (bf01 moveset layouts, 20:51 UTC — landed paths unverified, 429), #385 (model audit w2, 21:10), #390 (Cody Callahan, 21:52), #391 (rings wiring, 22:23 — merged, per summary). Open (~27): #387 (desk fix, closest to mergeable), #392 (gap-5 rebrands), #393 (Audio v5), #395 (hidden-props registry), #394, #388/#198/#386 (**dirty = conflicts**, VM rebase), #130/#148/#147 (animation gates, blocked on base PRs #117/#142), #382 (TNA, DRAFT), plus older #116/#118/#120/#121/#123/#140/#144/#166/#229/#237/#241/#270/#272/#359. #389 rings duplicate — close one of #389/#391. Merge order (Lane A): #387 → #392 → #393 → #391 (after 7 ring GLBs VM-pushed; close #389) → #394 → #388/#198/#386 (VM rebase) → #148 → #130 → #147, then web-upgrade → main sync, redeploy, fresh `phone_play`.

## 11. What is NOT in hand — consolidated (the "left to get" list)

1. **Wiring/append of everything already decoded** — Tier 0 brick, modes ×4, creation ×1, UniverseData→`BANNON_UNIVERSE`, MatchCreator masks, Sdb surfacing, Island brick enablement. (Biggest single gap.)
2. **7 unknown CAKs (95.94 GB) + 15th Steam CAK (~12 GB)** — not mapped, not extracted. Contains `GameTypeData.jsfb`, belt geometry, arena geometry, high-res textures.
3. **`.cak` contents (8 arena packs, 1.39 GB)** — FDIR/Oodle-locked; Aurora on Windows + owner's 2K26 install only.
4. **806 hidden props `.mcd`→GLB** + `.dds`→WebP + Rapier colliders; 13 weapons converted but untextured/undecimated/unwired.
5. **4,779+ undecoded 2K26 clips** (5,890 bank-not-extracted in new census) — idle/walk/run first; plus clip-name search on 11,372-row maps (never run).
6. **Animation gates:** #130 seam, #148 root motion, #147 viewer, #128 VPW2 (now merged — conversion next).
7. **Island NO SOURCE files:** `Story_*.jsfb` ×16, `QuestStoryLines.jsfb`, Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips, `Subtitle_Orion.jsfb`; DCS→Sdb join never run.
8. **UI extraction:** 82/83 screens unparsed (incl. `SmartMenu_Screens.jsfb`, HUD layouts per match type, Options screens); `MusicList.jsfb`, `Subtitle_Universe.jsfb`, `Subtitle_Promo.jsfb`, Dramas table.
9. **Arena geometry beyond ring kit** (2K26 shells/stages/trons), announce-table measurement (0006/0007 `.mcd` in bf01 only), belt geometry 2.3 GB, GhostWriter 22 files, MyStats DB, Director `.iff`, post-effects, HideCtrlData.
10. **Shows:** 7 weekly shows 0 shipped; 10 brands' weekly names (owner); 13 missing arenas, 0 JSONs; 203 branding surfaces missing + 71 re-makes; reskin list 6 arenas → 17 brands.
11. **Live proof:** no fresh `phone_play` census (`report.json` nowhere; baseline Wave 5 stated 617,185 tris / 77 skinned / 75 programs, unreconciled); FIX 3 crowd tessellation unverified; CI/Pages down (billing / frozen run #213, 2026-10-14).
12. **Owner decisions still open (do not guess):** weekly show names for 10 brands; BANNON/SHINOBI six-sided + RISING/IRONDOJO discrepancy; hex scale confirmation; cage fence 2.40 m vs 1.753 m; octagon mat 1.067 vs 0.914 m; one vs two N-sided staircases; Face Club → SHINOBI house-ring call; WM split AWE vs HOLLYWOOD; Chamber → OCTAGON or BUC; JCW→NETFED / GM→PROVING / Nuketown→SANDLOT proposals; 6 canon companies' names/palettes; Showcase canon subject; MyTAG/Ranked/Ringside Pass online-vs-local; ragdoll dial A vs B; escape system (one of button-mash / timed-press / reversal meter); repo public vs self-hosted runner; ChucketCharls64 $5/mo; Cascadeur $96/yr; CPW $14.99.

## 12. Top 10 gaps in priority order

1. **Fix append marker bug + add Tier 0 brick, then run A3 append on web-upgrade** (modes ×4, creation ×1, Tier 0 ×1) + BOTH deploy lists + fresh `phone_play` census. Only step that moves live % — blocker: git-authed machine / VM checkout.
2. **Wire already-decoded Tier 0 + Sdb into the game** (UniverseData→`BANNON_UNIVERSE`, MatchCreator masks into `applyToMatch`, Sdb strings into belts/UI/Island dialogue, enable Island brick). Blocker: same VM checkout.
3. **Merge queue + web-upgrade → main sync + redeploy:** #387 → #392 → #393 → #391 (after ring GLB push; close #389) → #394 → #388/#198/#386 (VM rebase) → #148 → #130 → #147. Blocker: Mars review (0 reviews exist), VM rebase, ring GLB push.
4. **Land the 135 decoded mod-pack clips** (repo landing, then render Finn Bálor 2019 doing Coup De Grace 2 on Big Cass, eye-check). Blocker: git-push step only.
5. **Aurora CAK Foundry fetch + Windows host + owner's 2K26 install** — unlocks all 8 arena `.cak`s + ERAS.cak. Blocker: owner fetch from Patreon/Discord + SHA verify (`9616EFF6…`), Windows host (Azure B2s $0.0496/hr suggested; Oracle has no Always Free Windows).
6. **7 unknown CAKs + 15th Steam CAK** — disk relief + one-at-a-time extraction, TOC-read first. Blocker: VM disk (was 100% on 2026-11-20, re-check).
7. **Decode the remaining 2K26 clips** (5,890 bank-not-extracted; idle/walk/run first) + run the clip-name search on the 11,372-row maps. Blocker: VM decode run.
8. **Merge #395 + VM `.mcd`→GLB batch (806 props)** + push GLBs + deploy lists. Blocker: VM SSH / git auth.
9. **Island NO SOURCE pull + DCS→Sdb join; UI priority pull (~2.6 MB) + #384 re-check after 429 clears; MyGM decodes + hash-function hunt.** Blocker: VM extraction.
10. **Ship the 7 weekly shows + write Dynasty's Labyrinth JSON first** (Book 4 grep first), then the other 10 brands once named; branding batches of 4 (STICKUP first). Blocker: append (item 1) + owner show names.

## 13. What needs to be done, in order (batches)

1. Fix stale handoff + CHECKPOINT (doc edit, git-authed lane). 2. Fix marker bug + add Tier 0 to append list. 3. A3 append + deploy + census. 4. Merge queue + main sync + redeploy. 5. Land 135 mod clips + first live diving finisher. 6. Aurora + Windows host (owner fetch). 7. Unknown CAKs, one at a time. 8. Remaining clip decodes. 9. Hidden-props batch. 10. Island/UI/MyGM decodes. 11. 7 weekly shows + Labyrinth + branding. 12. Re-audit coverage v1.07 and re-score this table with the same method.

## Sources

- Lane A (code/files/append/live, own curl 2026-11-22 ~19:00 ET), Lane B (modes/creation/arenas/characters), Lane C (animations/audio/UI/Island/Story/MyGM/Universe; full report [bannon-audit-lane-c-animations-audio-ui-island-story-mygm-universe.md](sandbox://workspace/bannon-audit-lane-c-animations-audio-ui-island-story-mygm-universe.md)), Lane D (extraction/CAK/mods/hidden/stale docs).
- Prior files: `bannon-2k26-to-100-percent.md`, `bannon-2k26-100-percent-execution.md`, `bannon-HANDOFF-2K26-100-percent.md`, `bannon-gap-2k26.md`, `bannon-wired-append-a1.md`, `bannon-missing-tier0-sdb.md`, `bannon-missing-append-merge.md`, `bannon-2k26-data-live-wiring.md`.
- Blockers recorded, not worked around: no git auth (`gh` not logged in), no Bannon checkout in workspace, no VM checkout, VM flaky (curl 000 on re-probes), CI/Pages down, Aurora dir empty / GitHub 404, no Windows host, HTTP 429 on GitHub file-list (#384 unverified).
