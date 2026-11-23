# Bannon — North Star lane: the industry-standard base inventory

Date: 2026-11-23 (compiled ~08:00 EST).
Purpose: what must work FIRST, the 2K26 way, before the owner's own mechanics/physics
can sit on top. Owner rule (2026-11-23): get ALL the 2K26 stuff working first, the
industry-standard way 2K26 does it — the original 2K26 animation for every move —
then the owner's mechanics layer on top, hand in hand. Never replace the base
animation with a stand-in, never skip the base layer.

Method: read-only. No re-audit where a verified workspace record already exists.
Sources cited per item. GitHub connector used read-only only to fill gaps:
PR #424 re-checked 2026-11-23 ~08:00 EST — still OPEN, DIRTY, head 73c7a8a,
467 commits; PR #130, #148, #147 still OPEN; PR #128 and #409 MERGED.

## Buckets

- **WORKING LIVE** — in the playable build today at
  http://132.145.194.139/bannon/BANNON_v150.html (live build still stale:
  5,614,597 B, 2026-11-22 16:49:46 GMT).
- **DECODED/WIRED NOT LIVE** — built in workspace or on muse/web-upgrade,
  headless-proven, not in the live build.
- **DECODED NOT WIRED** — decoded/catalogued, not wired to anything playable.
- **MISSING/NOT STARTED** — no clip, no file, no build, or only a plan.

## Live-build health (context, not counted in the buckets)

Owner playtest 2026-11-23 ~07:49 EST, phone PWA (MEMORY.md): loads slow
(~5 min before he can move), under 2 FPS, often under 1 FPS, hitting 0 FPS.
Characters move like ragdoll marionette puppets — no weight, no stepping like
2K26. FIGHT BROKEN: can start a grapple (spine buster) and lift the opponent,
but CANNOT deliver/finish any move; strikes don't work; fight buttons don't
tap/respond on touch; got stuck holding opponent in spine buster. The owner's
"forklift stick" mechanic WORKS — carry/move a held opponent — keep it,
delivery must work with it. Performance + playability diagnosis/fix lanes
running separately. Baseline phone census (Wave 5, stated, no report.json in
repo): 617,185 tris / 77 skinned / 75 shader programs
(bannon-424-finish-sync.md 2026-11-23; bannon-2k26-percent-to-100.md 2026-11-22).

---

## A. WWE 2K26 systems

### A1. Animations / moves

| # | Item | State | Evidence / source |
|---|---|---|---|
| A1.1 | Mod clips — 135 unique files / 137 rows, 50,203 frames, 27 moves choosable | DECODED/WIRED NOT LIVE | PR #409 MERGED into muse/web-upgrade 2026-11-23 01:20 UTC (135 clip JSONs, 234-row manifest, brick v1.1.0); NOT on main. Anim-live headless chain test ALL PASSED (27/27 registered, CDG2 Finn→Cass attacker+receiver played). bannon-all-moves-all-games-100.md Lane 2, 2026-11-23 04:18 UTC; bannon-animations-live/RECORD.md 2026-11-23. |
| A1.2 | Stock AnimIT bank — 97 clips landed, 26 motions | DECODED NOT WIRED | Repo assets/moves/2k26/clips-animit/, 71,130,093 B (PR #231 merged). Only 1 clip live in a match: chop 4662 "Reach – Chop", 138f, 73 tracks (PR #353). Census: 11,372 rows, 5,277 decoded/parsed, 5,890 bank-not-extracted. bannon-audit-lane-c 2026-11-22; bannon-2k26-choosable-inventory.md 2026-11-22/23. |
| A1.3 | Stock MotionArea — 3,629 unique clips, 957 motion IDs, 1,219,980 frames (338.9 min) | DECODED NOT WIRED | Workspace only; library extension moveset-library-stock2k26.json, 3,629 entries, 63 named, 57 sample-verified-pass. 0 landed to repo. bannon-all-moves-all-games-100.md Lane 1, 2026-11-23 03:22 UTC. |
| A1.4 | 150 baked STUDIO clips (PR #352) | DECODED/WIRED NOT LIVE | Merged 2026-11-22 19:51 UTC into web-upgrade, data half only (.jgz 9.20 MB; JSON 59.95 MB). Engine half blocked on PR #130 (open). bannon-audit-lane-c 2026-11-22. |
| A1.5 | Move-execution seam (PR #130, M5) + toBannonClip fix | DECODED/WIRED NOT LIVE | PR #130 OPEN (re-checked GitHub 2026-11-23 ~08:00 EST), stacked on #117. toBannonClip fix headless-proven: test-tobannonclip-fix.js 12/12, test-patched-brick.js 14/14 in vm simulation; CDG2 346 keys, 18 joints/key. bannon-all-moves-all-games-100.md Lane 2. |
| A1.6 | Anim-live wire — BANNON_ANIM_LIVE shim + 8 bricks | DECODED/WIRED NOT LIVE | Workspace file BANNON_v150.animlive.html, 6,447,335 B, sha256 ea566b3e…, headless chain test ALL PASSED. Uploaded to muse/web-upgrade as NEW file, commit 73c7a8a — NOT on main, NOT live. bannon-animations-live/RECORD.md 2026-11-23; bannon-424-merge-prep.md 2026-11-23. |
| A1.7 | Root motion (PR #148, J_Hips) — 138 PARTIAL moves to FULL | DECODED NOT WIRED | PR #148 OPEN (re-checked GitHub 2026-11-23 ~08:00 EST). Would move 138 partial to full, 141 full / 34 gap. bannon-all-moves-all-games-100.md Lane 4. |
| A1.8 | Side-by-side move viewer (PR #147) + Gore method | DECODED NOT WIRED | PR #147 OPEN (re-checked GitHub 2026-11-23 ~08:00 EST). Bannon side proved only as a 0.43 s Gore fragment, not full-length. bannon-audit-lane-c 2026-11-22. |
| A1.9 | 8 defs-only mod moves (no clip anywhere) | MISSING/NOT STARTED | 1 substitute (Project Angle → German Suplex 7), 7 refuse, never faked: Middle Rope Bomaye, Military Press GTS, Sacred Silence, Saiba Express, Sandie Driver 3, Standing Lawn Dart, Switchblade Combo. bannon-all-moves-all-games-100.md Lane 2. |
| A1.10 | Named stock idle / walk / run | MISSING/NOT STARTED | No named idle/walk/run found. Strict loop test passes 1/64 sampled (motion 40944, 238f — a ground segment, not idle/walk/run). VPW2 stance 1A92 is the only wired idle. bannon-all-moves-all-games-100.md Lane 1. |
| A1.11 | Named stock dive clips | MISSING/NOT STARTED | Dive gap still open for stock 2K26. One unnamed airborne candidate only (clip 964C9E3EC4A3E73F, motion 26404, 331f, hips peak 174.7 cm) — NOT verified as a dive. bannon-all-moves-all-games-100.md Lane 1. |
| A1.12 | Submission holds (poseHold / poseSub engine slots) | MISSING/NOT STARTED | No stock submission-hold identifiable; no poseHold/poseSub engine slot yet. Named holds exist elsewhere (mod Bulldog Choke 1; VPW2 submissions catalogued, not wired as holds). bannon-all-moves-all-games-100.md Lane 1. |
| A1.13 | Stock pin clips | MISSING/NOT STARTED | No pin clip for stock 2K26. Named pins elsewhere: mod Deadeye 2 (pin); VPW2 pins catalogued (Undertaker Pin 2D5C, Roll Forward Pin 24FC, Sunset Flip Pin 30B6, La Magistral 2E1C, Powerbomb Pin 245A, etc.). bannon-all-moves-all-games-100.md Lane 1. |
| A1.14 | Stock move-name join (motion IDs 10,330–65,535 → names) | MISSING/NOT STARTED | Sdb ENG has only 3 keys in motion-ID range; single name-like value is a wrestler name, not a move name. Root blocker for all named stock moves. bannon-all-moves-all-games-100.md Lane 1. |
| A1.15 | Mega-bank decode completion (40 of 78 banks done) | DECODED NOT WIRED | 40/78 banks done, 2,866 landed_new, 0 real failures. Remaining: 31 banks / 20,775 entries, largest MotionArea_50375_50990 (2,214). bannon-all-moves-all-games-100.md Lane 1. |
| A1.16 | Paired moves (J_Opponent attacker+receiver) | DECODED NOT WIRED | FK-solved slots for only 4 mod pairs (CDG2 f213, Chaotic Dragon Suplex f124, Stinger Splash f247, Kamigoye f233). Stock: J_Opponent present in 29/64 sampled clips, no new stock pair solved. bannon-all-moves-all-games-100.md Lane 1. |
| A1.17 | Render proof (Lane 5, Finn vs Cass) | DECODED NOT WIRED | Interim 2026-11-23 03:05 UTC: CDG2 f0–f32 eye-checked PASS gross defects; no MP4 completed yet; remaining 24 moves + Elias/Enzo matrix not rendered. bannon-all-moves-all-games-100.md Lane 5. |

### A2. Ring kit

| # | Item | State | Evidence / source |
|---|---|---|---|
| A2.1 | Ring kit — 17 real 2K26 GLBs (~30 MB) | WORKING LIVE | PR #351 merged; the live ring. Placed total ~120,080–121,076 tris / 135 meshes — ~80% of the ~150k phone budget. One part untextured: floor mattress (0 images, deliberate dark flat). bannon-arenas-audit.md 2026-11-22; bannon-2k26-choosable-inventory.md §7. |
| A2.2 | Ring steps default (two staircases, 3 treads, stage side, one per corner) | DECODED/WIRED NOT LIVE | PR #369 merged into web-upgrade (28/88 PropsSets place two stairs at (+304.4, 0, ±304.4) cm → (+3.044, 0, ±3.044) m, yaw 45°/135°). Live BANNON_RING_2K places NO steps at all. Stage-side mapping unresolved (−Z vs −X). MEMORY.md; bannon-2k26-percent-to-100.md 2026-11-22. |
| A2.3 | Six / eight-sided rings (LUCHA six-sided owner-confirmed) | DECODED NOT WIRED | Workspace GLBs only, not in repo, not wired: sixsided variants 864 tris each, eightsided_ring 1,140 tris, eightsided_cage 660 tris, faceclub_ring 1,224 tris. Wiring drafts only. Owner-confirmed: only LUCHA six-sided. bannon-2k26-choosable-inventory.md §7. |
| A2.4 | 2K19 arena shells / stages — 8 textured GLBs, 54 MB | DECODED NOT WIRED | Real 2K19 geometry, 102 real PNGs, repair pass 2026-11-22 (14 NaN-UV meshes repaired). 3 PASS, 5 PASS WITH DEFECTS as renders; none wired into the game. RAW/SD shells alone 162k tris each exceed the phone target. bannon-arenas-audit.md 2026-11-22. |
| A2.5 | Arena profiles — 37 .arenaprofile presets | DECODED NOT WIRED | Data only (56/58 fields each; byRev 7, ERAS 24, WM42 4, JCW 1, GM 1). 0 live; brick #188 merged, not appended. bannon-2k26-choosable-inventory.md §7. |
| A2.6 | PropsSets — 88 decoded | DECODED/WIRED NOT LIVE | wwe2k26-arena-propsets.json, 1,066,622 B, on web-upgrade only, not on main. bannon-2k26-choosable-inventory.md §7. |
| A2.7 | Props registry — 819 props | DECODED NOT WIRED | 823 .mcd entries / 809 with mesh, 422.96 MB .mcd; 800/819 "hidden" provisional, 19 creator-known. Registry wiring PR #395 OPEN, not re-verified live. 13 weapon GLBs in workspace only, untextured/undecimated. bannon-2k26-choosable-inventory.md §7. |
| A2.8 | 806 prop GLBs (geometry) | MISSING/NOT STARTED | 0 .mcd files in workspace; conversion VM-only via tools/mcd2glb/mcd.py. bannon-2k26-choosable-inventory.md §7. |

### A3. Modes — the 28 systems (score: 0 missing, 1 structure, 2 values decoded + wired + playable)

Score as of the 2026-11-22/23 recounts: **1 at score 2 (Sdb only), 16 at score 1,
11 at score 0; structure 17/28 ≈ 61%**. Choosable in-game: 3 of 28 fully or
partly (#1 Create-A-Show, #2 Universe, #18 Championships). Play harness
(2026-11-23): PLAY 6 of 28, SIM-ONLY 6, BLOCKED 16.
Sources: bannon-HANDOFF-2K26-100-percent.md 2026-11-22 §3;
bannon-2k26-choosable-inventory.md 2026-11-22/23 §1;
bannon-audit-lane-c-animations-audio-ui-island-story-mygm-universe.md 2026-11-22.

| # | System | State | Evidence |
|---|---|---|---|
| A3.1 | Create-A-Show (9 sections) | WORKING LIVE (partial) | Editor live in build, RUN SHOW plays match 1 live, SIM SHOW resolves. But 0 of 7 weekly shows shipped; two creators unmerged (React ShowCreator.tsx 6 sections vs in-engine brick 9 sections); no real 2K .showprofile format exists — Bannon 19-field format is Bannon-defined. |
| A3.2 | Universe (167 story actions) | WORKING LIVE (partial) | Per-show live via RUN SHOW + full-week sim (38/38 matches, advanceWeek 1→2). But 2K26 Universe VALUES not wired: only 5 of 167 UNI_Action names in hand; Subtitle_Universe.jsfb 118 KB missing; Tier 0 JSON 404s live. UniverseData decoded (29 named shows). |
| A3.3 | Universe Wizard | MISSING/NOT STARTED | Nothing exists; Bannon-original build owed after UniverseData wiring. |
| A3.4 | WWE Draft | MISSING/NOT STARTED | No draft/trade function anywhere. Closest is free-agent re-signing, not a Draft. |
| A3.5 | Watch Show mode | MISSING/NOT STARTED | No code; workspace draft has watchShow SIM-ONLY, not merged, not live. |
| A3.6 | Promos (11 files) | DECODED NOT WIRED | Structure wired; SIM-ONLY in harness; no promo picker/play in live build. Subtitle_Promo.jsfb 329 KB missing. |
| A3.7 | MyGM (30 tables) | DECODED NOT WIRED | 30 tables inventoried; only 2/44 files decoded (479 stars + 63 phrases). Dramas 358 KB, PowerCards, Perks, etc. undecoded. No Bannon GM system built; no season-sim function; no GM picker in-game. |
| A3.8 | MyRISE / Career (2,451 files) | DECODED NOT WIRED | Structure wired, maps onto BANNON_CAREER + BANNON_STORY; ALL chapter contents missing (unextracted .jsfb); Subtitle_Career.jsfb 19 KB missing; SIM-ONLY in harness. |
| A3.9 | Showcase → Story Mode (89 files) | DECODED NOT WIRED | Path registry only; NO .jsfb binary parsed; no StoryMaster, StoryModeConfig, chapter files, objectives engine, or subtitles. Bannon content base verified: 36,653 canonical book lines, 136 matches grep-verified. Owner decision open: Story Mode canon subject. |
| A3.10 | MyFACTION (757 UI paths) | DECODED NOT WIRED | Structure only; BANNON_CARDS is display-only; card values in unextracted MyF files; no collection/pack play. |
| A3.11 | Tournament (16 files) | DECODED NOT WIRED | Structure only; bracket sims fully in harness (8-man, winner ATLAS_VANCE) but no live bracket play. |
| A3.12 | Island / Orion (808 files) | DECODED/WIRED NOT LIVE | 408 .jsfb decoded (registries 12/12, OrionRewards 861 rows, 5 Chapter 1 reward superstars named 1465–1469); brick BANNON_GODWITHIN_ISLAND v1.0.0 appended, headless harness 127/127 pass — but loads inert in the live build (choosable inventory: ENABLED=false; merge-prep correction 2026-11-23: the kill switch defaults to enabled, nothing sets it false — whether the game actually calls it during play is unverified). NO SOURCE files: Story_*.jsfb ×16, Ranks, Prestige, XP tables, TowerMode, Events, Badges, Boosts, ModsAndStips, Subtitle_Orion.jsfb (not found anywhere). |
| A3.13 | Performance Center (13 drills) | DECODED NOT WIRED | List only (26 files). Drill contents missing. Bannon's 4 training minigames are NOT the 13 drills. |
| A3.14 | GhostWriter story system (22 files) | MISSING/NOT STARTED | Missing entirely (~500 KB, bf01) — highest-value missing piece for God Within story work. Cheapest missing pull. |
| A3.15 | Cutscene engine (12,728 files) | DECODED NOT WIRED | Refs only (CutsceneAssembly 3,610 files + databases); assembly contents missing; no RTR playback path. |
| A3.16 | Highlight Reel (189 files) | DECODED NOT WIRED | Refs only; no replay player (results screen is a #winnerMenu shell). |
| A3.17 | Jukebox / music | DECODED NOT WIRED | Engine BANNON_JUKEBOX exists; lookup/assignment proven in harness. No 2K26 track list (MusicList.jsfb 64 KB missing); no audio output verified. |
| A3.18 | Championships + MITB (99 belts) | WORKING LIVE (partial) | Registry live, setChampion works in sim; belt preview is a procedural placeholder; belt display names missing (Sdb hash join open — hash function unknown); belt art/geometry 2.3 GB not extracted; NO MITB cash-in flow. |
| A3.19 | Match types (33) + rules | DECODED/WIRED NOT LIVE | Registry + brick live; rule VALUES decoded (156 configs, presence-bitmasks not scalars). Live play is 1v1 ONLY — other 32 types sim-only. Config→type mapping needs GameTypeData.jsfb (bf01, unextracted); definition hashes NOT FNV-1a-32 (0/36 tested). |
| A3.20 | Stables / tag teams | DECODED NOT WIRED | 40 teams decoded (all 112 member charIds in profile set). 0 of 40 team NAMES in hand (Sdb hash join open); values not wired into any team/stable system; Tier 0 JSON 404s live. |
| A3.21 | MyStats | MISSING/NOT STARTED | Catalogued only; MyStats_Database.db 139 KB missing. |
| A3.22 | Director (camera) | MISSING/NOT STARTED | Catalogued only; director2_wwe.iff 1.78 MB missing. |
| A3.23 | Post effects / palettes | MISSING/NOT STARTED | Catalogued only (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter); bf01, not extracted. |
| A3.24 | Hide / culling | MISSING/NOT STARTED | Catalogued only; HideCtrlData 6.8 MB missing. |
| A3.25 | Tutorials / FTUE | MISSING/NOT STARTED | Catalogued only; TutorialModes.jsfb + FTUE subtitles missing. |
| A3.26 | Community Creations (27 files) | MISSING/NOT STARTED | Category data catalogued; upload/download is live-service — Bannon offline equivalent (local export/import) not built. |
| A3.27 | Online (94 files) | MISSING/NOT STARTED | Live-service by design; rule/lobby config tables reusable offline, not pulled. |
| A3.28 | String DBs (12 + 6 Orion) | WORKING LIVE | **The only score 2.** 714,104 strings decoded (PR #227, 2026-11-21); ENG 112,310 keys, 8,548,195 B, sha256 49b46193… live-verified; brick BANNON_SDB2K26 appended and live. Remaining gaps are joins in OTHER systems (move names, team/belt-name hashes, DCS→Sdb dialogue join never run). Do NOT re-run. |

### A4. Creator systems

| # | Item | State | Evidence / source |
|---|---|---|---|
| A4.1 | Create-A-Wrestler (CAS) | DECODED NOT WIRED | Only parsed screen: CAS_Screens.jsfb (159,872 B, 332 strings) — 1/83 screens. Char registry on main: 255 charIds, 225 named, 40 with model. 936-charId audit waves 1+2 merged to web-upgrade only. No CAS picker wired to 2K26 data. bannon-2k26-choosable-inventory.md §3. |
| A4.2 | Create-An-Arena | DECODED/WIRED NOT LIVE | Brick BANNON_CREATE_ARENA_2K26 live (13 hits); BANNON_ARENA_2K live (33 hits). But 0 arenas live; no ring size/shape picker in ArenaCustomizer.tsx; 2K19 shells 34 GLBs / 71 MB in workspace, not in repo. bannon-2k26-choosable-inventory.md §3. |
| A4.3 | Create-A-Moveset | DECODED NOT WIRED | PR #384 merged 2026-11-22 20:51 UTC (28 bf01 moveset-layout files, 3,961,082 additions) — landed paths UNVERIFIED (guessed path does not exist on either branch; file-list call hit GitHub 429). Not wired to a picker. 932 verified moves; CharMoveSetDataTable outputs (14,999 records, 8,167 IDs) live only in VM workdir. bannon-2k26-choosable-inventory.md §3. |
| A4.4 | Create-A-Finisher | DECODED NOT WIRED | 31 tag finishers decoded (tier23 tables). NO Swanton / RKO / ladder-launched finisher clip exists in any in-hand source; dive gap + submission gap gate it. bannon-2k26-choosable-inventory.md §3. |
| A4.5 | Create-An-Entrance | DECODED NOT WIRED | 631 entrance sets + 606 victory + 2,080 hash registry + 304 motion rows + 302 trons decoded — none selectable (Tier 0 brick not appended). Entrance-name joins open. bannon-2k26-choosable-inventory.md §3. |
| A4.6 | Create-A-Championship / MITB | WORKING LIVE (partial) | See A3.18 — same system; listed here under creators and counted in the totals note. |
| A4.7 | Show-creator merge (React 6-section vs in-engine 9-section) | DECODED NOT WIRED | Two creators unmerged; .showprofile round-trip 48 checks green in workspace only. bannon-HANDOFF-2K26-100-percent.md §4/A4. |

### A5. Attributes / combos / classes

Source: bannon-attributes-paybacks-precracked-100.md, 2026-11-22.
Owner corrections applied there: attributes must NOT gate any move (performance
only); cap raised 100 → 150 for ALL attributes; nobody above 100 now unless the
owner customizes them; old canLearnMove stat-gates REMOVED.

| # | Item | State | Evidence |
|---|---|---|---|
| A5.1 | Attributes — 25 labels, cap 150, performance-only formulas | DECODED/WIRED NOT LIVE | Workspace bricks only (bannon-class.js, tests 58/58 green: class 36/36, combo 22/22). Nothing landed; nothing in the playable build. Formulas all BANNON-DEFINED (linear 0–150). No decoded 2K26 attribute values/formulas/cap in hand — need CharProfileTable values (VM-only). |
| A5.2 | Paybacks — 25 real 2K26 names | DECODED NOT WIRED | Names only from ENG.strings.json (ADRENALINE RUSH, BLACKOUT, BULLY, COMEBACK, DIRTY BREAKER, FIREBALL, FREEZE, IRON JAW, LOW BLOW, MOVE THIEF, PAPARAZZI, POISON MIST, POWDER, POWER OF THE PUNCH, RAGE, REF BUMP, RESILIENCY, SECOND WIND, SOUL SIPHON, SPIRIT BREAKER + RUN-IN/POSSUM/RUSH prose). Effects, costs, unlocks, per-superstar assignments: NOT FOUND anywhere. |
| A5.3 | Combos — grammar + 118 linker sets (count only) | DECODED NOT WIRED | Grammar extracted from tutorial strings (Light/Heavy/Grab; Toward/Away/Neutral trees). No per-superstar combo-string table; MoveSetComboLinkersTable.jsfb (5,304 B) contents not decoded; 30 combos is the moveset-creator slot count, not a decoded list. |
| A5.4 | Classes — 2K26 5 bonus classes; SvR 8 styles; Def Jam 5 styles; TNA conflict | DECODED NOT WIRED | Labels only, no bonuses decoded. 2K26: GIANT, CRUISER, BRUISER, FIGHTER, SPECIALIST. SvR: Powerhouse, Showman, Brawler, Dirty, Hardcore, High-Flyer, Submission, Technical (survey text only). TNA naming CONFLICT unresolved (Acrobat/Brawler/Grappler vs Power/Speed/Technical) — owner call. All class bonuses stay BANNON-DEFINED. |

### A6. Arenas / branding / characters / audio / UI

| # | Item | State | Evidence / source |
|---|---|---|---|
| A6.1 | Shinobi Island arena — the only fully lit + crowded arena | DECODED NOT WIRED | Reskin DONE, eye-checked; 600 instanced fans; dedicated shinobiRig lighting. Workspace only, not wired into the game. bannon-arenas-audit.md 2026-11-22. |
| A6.2 | Face Club arena + ring | DECODED NOT WIRED | Original: yes as a render; faceclub_ring 1,224 tris + faceclub_arena 7,719 tris (85% textured). Not wired. bannon-arenas-audit.md; bannon-2k26-choosable-inventory.md §7. |
| A6.3 | TNA six-sided ring (decoded from TNA PS2 PHM/VIF) + LUCHA rebrand | DECODED NOT WIRED | tna_sixsided_ring.glb 1,066,044 B, 17 meshes, 1,482 tris; LUCHA rebrand DONE, render-proven. Not wired. bannon-2k26-choosable-inventory.md §7. |
| A6.4 | Branding images — 137 PNGs on disk of 340 surfaces | DECODED NOT WIRED | 3 brands complete (SANDLOT/NETFED/PROVING 20/20); STICKUP 1/20 (logo missing); 203 surfaces missing; 71 at wrong size (re-make set). None wired into the game; reskin target list covers 6 arenas, not 17 brands. bannon-2k26-choosable-inventory.md §8; bannon-HANDOFF-2K26-100-percent.md §5. |
| A6.5 | 13 missing arenas (Dynasty's Labyrinth first) | MISSING/NOT STARTED | Spec only, no geometry, not wired; several book facts still GAP (4-vs-7 gatekeeper problem unresolved). bannon-arenas-audit.md 2026-11-22. |
| A6.6 | 8 arena .caks unextracted (+ ERAS verified) | MISSING/NOT STARTED | Geometry locked inside opaque .caks (1,391,560,722 B total), FDIR-locked, Aurora only; Aurora dir EMPTY, release URL HTTP 404, no Windows host. bannon-2k26-choosable-inventory.md §10. |
| A6.7 | 7 weekly shows shipped (RUN + SIM proven) | MISSING/NOT STARTED | 7 defined (Book 5 verbatim names: MONDAY NIGHT NWC, WEDNESDAY NIGHT SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE) — 0 shipped. Other 10 brands' weekly show names are an owner decision. bannon-HANDOFF-2K26-100-percent.md §4/A4. |
| A6.8 | Stock character GLBs — texturing / 16-influence / perfected picks | DECODED/WIRED NOT LIVE | PR #424 G4 rule (owner-decided 2026-11-23): textured/perfected/16-influence copies win (web, 95 files); plain re-saves keep main (28 files); Cactus Jack split; referee_f_10 TBD (6.37× main, needs phone check — owner wants to SEE it next to a normal one). 80 stock GLBs texturing commit dae0695e; 16-influence only Cactus Jack + Torrie Wilson. bannon-424-merge-prep.md §1/G4 2026-11-23. |
| A6.9 | 936-charId model audit | DECODED/WIRED NOT LIVE | Waves 1+2 merged to web-upgrade only (#358, #385); 504 of 937 charIds named in wave 2; 936 vs 937 discrepancy (1 id) unresolved. bannon-2k26-choosable-inventory.md §6. |
| A6.10 | .bk2 video (Bink 2) | DECODED NOT WIRED | 3 .bk2 in repo on main (Titus O'Neil entrance, 11.6 MB); 219 .bk2, 5.45 GB catalogued in bf90; 11 more inside workspace zips. 0 decoded — FFmpeg cannot decode Bink 2; no free open-source BK2 decoder. Bannon ships MP4/WebM, never .bk2. bannon-audit-lane-c §2a 2026-11-22. |
| A6.11 | Voiceover / music generated | MISSING/NOT STARTED | 0 minutes generated anywhere. Picks verified only: Kokoro-82M + Qwen3-TTS local, Gemini TTS hero lines only, ACE-Step 1.5 + Stable Audio for music. Volume floor ~2 h VO + ~2 h music (recompute — based on stale 34-chapter floor; book count is now 136 matches). bannon-audit-lane-c §2b 2026-11-22. |
| A6.12 | UI screens — 83 screens, 8,073 unique paths | DECODED NOT WIRED | Catalogued only. Only 1/83 parsed: CAS_Screens.jsfb (332 strings). Main menu real file is SmartMenu_Screens.jsfb, not MainMenu_Screens.jsfb (does not exist). 69 ingame_HUD layouts + 37 2k22_HUD layouts catalogued; Bannon HUD2K is 1v1 shape only. bannon-audit-lane-c §3 2026-11-22. |
| A6.13 | Settings / options | WORKING LIVE (partial) | Schema decoded (K26_SETTINGS_SCHEMA); wired: difficulty, musicVolume, matchMusic, lowerThird/subtitles; stored-only: blood, cameraShake, hardcore, graphicsQuality; NOT in Bannon: weight detection, stamina, minigames, trading blows, chain wrestling, rope break, balancing sliders, targeting, vibration. bannon-audit-lane-c §3 2026-11-22. |

### A7. The delivery pipe (what every item above is stuck behind)

| # | Item | State | Evidence / source |
|---|---|---|---|
| A7.1 | PR #424 merge (web-upgrade → main) | DECODED/WIRED NOT LIVE | OPEN, DIRTY, head 73c7a8a, 467 commits (GitHub re-check 2026-11-23 ~08:00 EST). GitHub web UI: 25 conflicting files (engine, .src, CHECKPOINT.md, 22 model GLBs); inventory: 142 conflict candidates, 141 resolvable from evidence. Reconciled HANDOFF (568 lines) + CHECKPOINT (153 lines) ready; merged clips manifest ready (234 rows / 232 unique hashes, sha256 221cfd66…); GLB pick table ready (95 web / 28 main / 1 TBD); 10 Bucket B three-way text merges still to author. bannon-424-merge-prep.md 2026-11-23; bannon-424-finish-sync.md 2026-11-23. |
| A7.2 | Append run — append_all.py (14 append / 1 replace / 8 skip) + anim-live splice (8 bricks) | DECODED/WIRED NOT LIVE | Simulation proven, idempotent (post-append sha 8405236a; anim-live splice sha ea566b3e… on the stale engine — the rebuilt engine's sha will differ). Marker bug in old append_bricks.py fixed in append_all.py (exact markers, Tier 0 first). Not yet run on a real checkout. bannon-424-finish-sync.md 2026-11-23; bannon-424-merge-prep.md §1/G1. |
| A7.3 | Merge machine — game server does the merge (runner oracle-bannon) + auto-deploy on push to main | WORKING LIVE | deploy-vm.yml auto-deploys every push to main; runner oracle-bannon lives ON the VM and IS online/Idle (MEMORY.md correction 2026-11-23 ~07:44 EST). Merge job route fully drafted (transient workflow merge-424.yml, deletes itself, rebuilds engine, runs headless chain test + integrity gate). Git-database API route DEAD (connector has no create-tree/commit tools). Codespaces fallback only (quota ~118.74/120 core-hours left Nov 2026). bannon-424-merge-prep/merge-machine-route.md 2026-11-23. Caveat: "BANNON Integrity" check fails in ~3 s on github-hosted runners — billing/spending-limit block ("recent account payments have failed"), NOT a broken file. |
| A7.4 | Deploy lists (both) — build_deploy_tree.py WHOLE_DIRS + bundle_apk_assets.cjs | DECODED NOT WIRED | Tier 0 JSON dirs, kit dir, and several asset dirs are in NEITHER deploy list at eb352e4 despite handoff claims; assets loaded BY NAME at runtime 404 on phone unless added to BOTH. BANNON_HIDDEN_PROPS_REGISTRY.json named nowhere in the deploy script — ship-confirm owed. bannon-2k26-choosable-inventory.md §11; bannon-424-finish-sync.md 2026-11-23. |

---

## B. Other games' systems

| # | Item | State | Evidence / source |
|---|---|---|---|
| B.1 | VPW2 clips — 6,291 clips, 153,300 frames (42.58 min), 4,813 move / 1,478 system | DECODED/WIRED NOT LIVE | Batch 1 (1,101 used by 98 movesets): CONVERTED + VERIFIED 1101/1101 PASS + WIRED into moveset library (10,765 usages). Batch 2 (remaining 5,190): CONVERTED + VERIFIED 5190/5190 + INDEXED. Binaries NOT landed: 100,903,465 B staged in workspace, 8-chunk LFS/Release plan ready — NOT via connector. Converter proven (vpw2_to_bannon.py, aki_to_bannon v3.1). Known v1 limit: OM-x/z root translation dropped, OM-y pelvis height only. bannon-all-moves-all-games-100.md Lane 2, 2026-11-23 04:18 UTC. |
| B.2 | VPW2 movesets — 98 wrestlers, 14,118 moves | DECODED/WIRED NOT LIVE | PR #128 MERGED to main (re-checked GitHub 2026-11-23 ~08:00 EST). NPY → Bannon clip conversion + retarget still owed. bannon-all-moves-all-games-100.md Lane 2; bannon-2k26-choosable-inventory.md §5. |
| B.3 | VPW2 locomotion (idle / walk / run) | DECODED/WIRED NOT LIVE | Stance 1A92 is the only wired idle. Walk/run slots still empty and refuse. bannon-all-moves-all-games-100.md Lane 1. |
| B.4 | VPW2 pins + submissions (catalogued) | DECODED NOT WIRED | Pins catalogued in vpw2-pin-submission.json (Undertaker Pin 2D5C, Roll Forward Pin 24FC, Sunset Flip Pin 30B6, La Magistral 2E1C, Powerbomb Pin 245A, Ground Abdominal Stretch Pin 2844, Roll Backward Pin 3109); submissions inside the converted 6,291 bank as file IDs, not wired as holds. bannon-all-moves-all-games-100.md Lane 1. |
| B.5 | Tekken — 383 clips, all PARTIAL, 0 FULL | DECODED NOT WIRED | 230 Tekken 3 + 96 Tekken 7 + 54 Devil Within + 3 MADE. Registry moves in scope 1,002; with clip 916; without clip 86 (82 T8-data-only + 4 WH originals unauthored). Mapped to named Bannon library moves: 0 (deliberate — Tekken-side names are generated, matching them would be guessing). Root x/z dropped by converter v1 by design. bannon-all-moves-all-games-100.md Lane 3, 2026-11-23 03:28 UTC. |
| B.6 | Tekken King .tkmvst extraction | DECODED NOT WIRED | T7_King.tkmvst, 15,773,258 B, TKM21.0, 2,787 moves, CRC32 ok, PR #1803 MERGED 2026-11-22. Lives ONLY as GitHub Actions artifact (king-tkmvst, 13.7 MB, sha256 613826d7…), NOT in repo, NOT in release, expires ~2027-02-19. Durable home undecided. Extracted file is LZ4 type 1, which the converter refuses — re-extraction needs codec as positional argument ('none'). bannon-all-moves-all-games-100.md Lane 3. |
| B.7 | Tekken King paired throws (4 of 10 clips PASS) | DECODED NOT WIRED | 1785/common_709 40f, 1787/rotsm_534 40f, 2125/rotsm_574 130f, 2135/rotsm_588 226f PASS; 6 pending (578, 590, 592, 594, 716, 718). Full pair table transcribed (8 standing/air, 4 crouch, 11 ground pairs). Receiver rebuild still owed: all 22 P1/P2 receivers + bank thrower 588; audit 18/22 need flip, 4 unclear, 0 OK. Bannon has ZERO of 10 King throw _n clips and ZERO _y receivers. bannon-all-moves-all-games-100.md Lane 3. |
| B.8 | TNA iMPACT! PS2 | DECODED NOT WIRED | All 7 venues decoded from level PHMs into GLBs (hexagon 5.486 m corner-to-corner, mat top 0.692 m); 850 unique PHA animation names, 230 paired attacker/victim moves, 128 unique finisher names; roster 45 wrestlers (30 + 15 jobbers), bind-pose GLBs built. Keyframe curves NOT decoded — no TNA clip plays yet. ANIM WADs NOT parsed. MEMORY.md 2026-11-23; bannon-all-moves-all-games-100.md Lane 4, 2026-11-23 02:43 UTC. |
| B.9 | Def Jam (FFNY / Vendetta / HCTP) | MISSING/NOT STARTED | 0 clips decoded ever. 450 .orl files + EAGL spec, no .orl decoder. Recomp code only (FFNY v1.2.0 MIT, Vendetta v0.7.3, HCTP v0.3.7 — NOT built). 8 retargets in workspace (16 clip JSONs, all 2K26 clips, 4 fighters, 5 FFNY styles). Blocker: no Def Jam clip bank exists anywhere free; routes are build recomp from owner's own disc, or retarget 2K26 clips (blocked on PR #130 seam + submission-clip gap). bannon-all-moves-all-games-100.md Lane 4. |
| B.10 | King of Colosseum II | MISSING/NOT STARTED | 0 decoded ever. ELF SLPM_656.02, 16,660 MVS files, 8,205 distinct contents in western-heart PR #1814. MVS bitstream reader still unidentified; MotionBase string at vaddr 0x3a8be0. Blocker: Ghidra disassembly (not installed). bannon-all-moves-all-games-100.md Lane 4. |
| B.11 | WWE 2K19 | DECODED NOT WIRED | 973 clips + 279 YANM already in Bannon format (engine's existing bank); move study 175 moves: FULL 3 / PARTIAL 138 / GAP 34. 0 .pac files in workspace; PAC unpacker only in Western Heart tools/wwe/pac_unpack.py. 285 MB animation packs secured on wrestling-game release, not staged. Blocked on PR #148/#147. bannon-all-moves-all-games-100.md Lane 4; bannon-audit-lane-c §1c. |
| B.12 | Wrestling Empire | MISSING/NOT STARTED | 0 clips decoded ever. WECCL in hand (133 files, MIT); decompiled engine on open PR #140 only (92,013 lines, move DB 2,240 lines, moves.json 387 WE move names + 42 ranges). Single total blocker: no copy of the game — $19.99 Steam, NOT bought, owner's decision. bannon-all-moves-all-games-100.md Lane 4. |
| B.13 | WMXIX (WrestleMania XIX) | DECODED NOT WIRED | 1,905 YANM clips in Western Heart only, WH PR #1817 open, instruction-gate blocked; 0 in Bannon. Retarget pipeline (YANM → ycg FK → Bannon rig) does not exist yet. bannon-all-moves-all-games-100.md Lane 4. |
| B.14 | Other 2K (2K25/24/23/22/20 native, 2K14, SvR/HCTP) | MISSING/NOT STARTED | 0 decoded for 2K25, 2K24, 2K23, 2K22, 2K20 native. Recomp only for 2K14 (needs owner's copy + TU 1.0.3) and SvR/HCTP (needs owner's SLUS-20787 disc). bannon-all-moves-all-games-100.md Lane 4. |
| B.15 | Fire Pro / Urban Reign / MDickie | MISSING/NOT STARTED | Fire Pro: save-tool notes only, no save file, $29.99 Steam not bought. Urban Reign: named-moves index only, no clips. MDickie: docs/specs + CPU logic only, no decoded clip count. bannon-all-moves-all-games-100.md Lane 4. |

---

## Counts per bucket (rows counted from the tables above)

| Bucket | Count |
|---|---|
| WORKING LIVE | 8 |
| DECODED/WIRED NOT LIVE | 17 |
| DECODED NOT WIRED | 44 |
| MISSING/NOT STARTED | 27 |
| **Total rows** | **96** |

Notes on the count: A4.6 (Create-A-Championship) is the same system as A3.18,
listed once under modes and once under creators — the 96 rows contain that one
duplicate, so 95 distinct base items. The live-build health note (owner
playtest: <2 FPS, fight delivery broken) is not a bucket row — it is a defect
in what is live, not a missing system.

Reading of the counts: the decode work is far ahead of the wiring work. Only 8
of 96 rows are live (and 5 of those 8 are partial), while 61 are decoded
in some form and waiting on a merge, an append, or a wire — and 27 have not
started. The single biggest pile is DECODED NOT WIRED (44): systems and clip
banks that exist as files and need the seam, the append, and a picker — not
another decode.

## Top 5 base items that must land first

1. **PR #424 merge + engine rebuild + auto-deploy (A7.1–A7.3).** The delivery
   pipe. Everything else below rides it: mod clips, Tier 0, modes bricks,
   anim-live, GLB picks. Route is ready (runner oracle-bannon on the VM does
   the merge; deploy-vm auto-deploys on push to main). Remaining: author the
   10 Bucket B text merges, push Buckets A/B/C + transient merge workflow,
   owner clicks Merge once checks are green. Integrity check failure is a
   billing/spending-limit block, not a broken file.
2. **Anim-live wire live (A1.6 + A1.1).** The first real moves beyond the chop:
   27 mod moves registered, CDG2 Finn→Cass attacker+receiver played in the
   headless chain test. This proves the whole clip→seam→match chain, and it is
   the base layer the owner's physics (including the working forklift-stick
   carry) must sit on — delivery of a move has to work before his mechanics
   can layer on it.
3. **Tier 0 + modes/creation append (A7.2, A3.2/A3.7/A3.19/A3.20, A4.5).**
   UniverseData (29 shows), MatchCreatorTables (156 configs), entrances
   (631 sets), teams (40), MyGM stars (479) are decoded and sitting in the
   repo while their Tier 0 JSONs 404 live. The append (14/1/8 + 8 anim-live
   bricks) is sim-proven and idempotent — it is the one step that moves live
   percent.
4. **PR #130 move-execution seam merge (A1.5).** The engine half for ALL clip
   wiring. It blocks the 150 baked STUDIO clips' engine half, every clip
   going through toBannonClip, and the Def Jam retarget route. Open, stacked
   on #117, Mars review.
5. **Stock locomotion name join + idle/walk/run + strike/slam library
   (A1.14, A1.10, A1.3, A1.15).** No named stock idle, walk, or run exists,
   and the motion-ID→name join is the root blocker. Without it fighters
   cannot move or strike the 2K26 way — and the owner's playtest complaint
   (characters move like ragdoll marionettes, no stepping like 2K26) has no
   base to fix against. Needs the VM pull of the stock name join (motion IDs
   10,330–65,535) plus finishing the mega decode (31 banks / 20,775 entries
   remain).

Alongside the five: the live-build performance/playability fix is not a
"system" but it gates everything — under 2 FPS and broken fight delivery
mean even landed base items cannot be proven on the phone until the census
and the fight-button/delivery fixes land.

## Sources (all read 2026-11-23, read-only)

- ~/workspace/bannon-424-merge-prep.md (2026-11-23)
- ~/workspace/bannon-animations-live/RECORD.md (2026-11-23)
- ~/workspace/bannon-all-moves-all-games-100.md (2026-11-23, lanes 1–5)
- ~/workspace/bannon-424-finish-sync.md (2026-11-23)
- ~/workspace/bannon-424-merge-prep/merge-machine-route.md (2026-11-23)
- ~/workspace/bannon-HANDOFF-2K26-100-percent.md (2026-11-22)
- ~/workspace/bannon-2k26-choosable-inventory.md (2026-11-22/23)
- ~/workspace/bannon-2k26-percent-to-100.md (2026-11-22)
- ~/workspace/bannon-audit-lane-c-animations-audio-ui-island-story-mygm-universe.md (2026-11-22)
- ~/workspace/bannon-arenas-audit.md (2026-11-22)
- ~/workspace/bannon-attributes-paybacks-precracked-100.md (2026-11-22)
- GitHub connector, read-only, 2026-11-23 ~08:00 EST: PR #424 open/dirty
  (head 73c7a8a, 467 commits); #130/#148/#147 open; #128/#409 merged.
- MEMORY.md (owner playtest 2026-11-23 ~07:49 EST; owner architecture rule
  2026-11-23; PR #424 owner answers Q1–Q4).
