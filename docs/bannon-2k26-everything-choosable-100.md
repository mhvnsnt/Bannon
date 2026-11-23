# Bannon 2K26 Everything Choosable 100% — Record

Owner order 2026-11-22. Coordinator record synthesizing inventory, wiring, and landing lanes.
No Tier 0 or Sdb decodes were re-run (already done).

## Inventory (bannon-2k26-choosable-inventory.md)
- 28 systems: 1 at score 2 (String DBs only), 16 at score 1, 11 at score 0.
- Only 3 of 28 were choosable in-game before this work.
- Correction: bannon-2k26-percent-to-100.md said 13/28 at 1 and 0 at 2, but its own rows miscount — corrected count is 17/28 at >=1 and 1 at 2.

Per system (score / choosable before / path / blocker):
1. Create-A-Show — 1 — YES (editor live, RUN/SIM SHOW work; 0 of 7 weekly shows shipped) — tools/wwe2k26/bricks/BANNON_CREATE_SHOW_2K26.html — Blocker: CreateShow/ 42 files + ShowPresentation.jsfb unextracted (VM); two creators unmerged; 0 shipped shows.
2. Universe — 1 — YES (per-show live + full-week sim 38/38; 2K26 values not wired) — assets/modes/wwe2k26-universe-data.json — Blocker: Tier 0 brick not appended, JSON 404s live; Subtitle_Universe.jsfb 118 KB missing (VM bf01); 162 of 167 UNI_Action names missing.
3. Universe Wizard — 0 — NO — no path exists — Blocker: whole system missing; Bannon-original build after UniverseData wired.
4. WWE Draft — 0 — NO — no path exists — Blocker: no draft/trade function anywhere; max-8 rule and draft pool missing.
5. Watch Show mode — 0 — NO — no path exists (workspace draft watchShow is SIM-ONLY) — Blocker: whole system missing; Bannon-original build on sim.
6. Promos — 1 — NO (SIM-ONLY) — tools/bricks-2k26/BANNON_2K26_MODES.html — Blocker: Subtitle_Promo.jsfb 329 KB missing (VM bf01); Self-Promo / Call-Out / Interrupt types not built.
7. MyGM — 1 — NO (BLOCKED, no season-sim function) — assets/modes/wwe2k26-mygm-stars.json — Blocker: Dramas 358 KB + 28 of 30 tables undecoded (VM); no budget/currency values; GMs for 8 of 9 weeklies are an owner call.
8. MyRISE / Career Mode — 1 — NO (SIM-ONLY, no chapter playable) — tools/bricks-2k26/BANNON_2K26_MODES.html — Blocker: all chapter contents in unextracted .jsfb (VM, disk-gated); Subtitle_Career.jsfb 19 KB missing; no pick-any-character path built.
9. Showcase to Story Mode — 1 — NO (BLOCKED; hub still says Showcase) — path registry only in tools/bricks-2k26/BANNON_2K26_MODES.html — Blocker: no StoryMaster / StoryModeConfig / STY chapters / objectives engine; Subtitle_Showcase.jsfb 17 KB missing (VM bf01); 136-vs-34 match count conflict open; owner decision on canon subject.
10. MyFACTION — 1 — NO (BLOCKED; BANNON_CARDS display-only) — tools/bricks-2k26/BANNON_2K26_MODES.html — Blocker: card values in unextracted MyF files (VM); no collection/pack play.
11. Tournament — 1 — NO (SIM-ONLY bracket sim, no live play) — tools/bricks-2k26/BANNON_2K26_MODES.html — Blocker: TournamentFlow values unextracted (VM); no live bracket play.
12. Island / Orion — 1 — NO (brick live but inert, ENABLED=false, no Island menu entry) — assets/data/godwithin/island.json + assets/data/godwithin/island/ — Blocker: Story_*.jsfb x16, Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips, Subtitle_Orion.jsfb all NO SOURCE in any extracted subset; God Within foundation PR #186 open.
13. Performance Center — 1 — NO for the 13 2K26 drills (Bannon's 4 minigames play, they are not the drills) — tools/bricks-2k26/BANNON_2K26_MODES.html — Blocker: drill contents for all 13 missing (VM).
14. GhostWriter — 0 — NO — documented structure only, referenced in assets/modes/wwe2k26-modes-registry.json — Blocker: all 22 files missing (~500 KB, VM bf01); cheapest missing pull.
15. Cutscene engine — 1 — NO (BLOCKED, refs only, no playback) — tools/bricks-2k26/BANNON_2K26_MODES.html — Blocker: CutsceneAssembly contents (3,610 files) missing (VM, disk-gated, largest pull).
16. Highlight Reel — 1 — NO (BLOCKED, no replay player) — tools/bricks-2k26/BANNON_2K26_MODES.html — Blocker: 189 reel contents missing (VM); no replay player.
17. Jukebox / music — 1 — NO for 2K26 tracks (engine exists, lookup proven, no track list) — BANNON_JUKEBOX in live build — Blocker: MusicList.jsfb 64 KB missing (VM bf01); no audio output verified.
18. Championships + MITB — 1 — YES (registry/sim; belt preview is a procedural placeholder) — assets/creation/wwe2k26-championship-registry.json — Blocker: belt-name hash join open; belt art/geometry 2.3 GB unextracted (VM bf01/02/03); no MITB cash-in flow.
19. Match types — 1 — NO (live play 1v1 only; other 32 types sim-only) — assets/matchtypes/wwe2k26-match-creator-tables.json — Blocker: GameTypeData.jsfb missing (VM bf01); definition hashes not FNV-1a-32 (0/36); Tier 0 values not wired into applyToMatch.
20. Stables / tag teams — 1 — NO (Bannon formTeam works, 2K26 40 teams not wired) — assets/creation/wwe2k26-tier0-teams.json — Blocker: 0 of 40 team names in hand, hash join open; Tier 0 brick not appended; StableAnnounceStrings missing.
21. MyStats — 0 — NO — catalogued only, no path — Blocker: MyStats_Database.db 139 KB missing (VM).
22. Director (camera) — 0 — NO — catalogued only, no path — Blocker: director2_wwe.iff 1.78 MB missing (VM).
23. Post effects / palettes — 0 — NO — catalogued only, no path — Blocker: all missing, bf01 (VM).
24. Hide / culling — 0 — NO — catalogued only, no path — Blocker: HideCtrlData 6.8 MB missing (VM).
25. Tutorials / FTUE — 0 — NO — catalogued only, no path — Blocker: TutorialModes.jsfb + FTUE subtitles missing (VM).
26. Community Creations — 0 — NO — category data catalogued only, no path — Blocker: live-service by design; offline category pull + local export/import not built.
27. Online — 0 — NO — 94 files catalogued only, no path — Blocker: live-service by design; rule/lobby config tables not pulled.
28. String DBs — 2 — NO picker (lookup service, live-wired YES; the only score 2) — assets/data/wwe2k26-sdb/ + tools/bricks-2k26/BANNON_SDB2K26.html — Blocker: none for Sdb itself; remaining gaps are joins in other systems (team/belt-name hash joins open, numbered move names absent, DCS to Sdb join never run). Do NOT re-run.

Cross-cutting totals: creation — 8 creators, only Create-A-Show and Championships choosable before; match types 33, only 1v1 live; clips — 97 landed AnimIT, only chop 4662 live in a match, 135 mod-pack clips workspace-only, 5,890 bank-not-extracted of 11,372 rows; models — 936/937 charIds, 99 GLB dirs in assets/models/2k26/, 0 GLBs on local disk, none choosable; arenas — 37 arenaprofiles data-only, 0 live, 13 missing arenas with 0 JSONs; props — 819 registry, 13 weapon GLBs workspace-only, 806 not in hand; images — 137 PNGs on disk, 203 surfaces missing, none wired; strings — 714,104 decoded, live-verified.

Single biggest gap: append/wiring, not decoding — Tier 0 brick is in none of the three append scripts, the four modes bricks and creation brick are merged but not appended, and append_bricks.py has a confirmed marker bug that would double-append the 5 live bricks if run unpatched.

## Wiring (bannon-2k26-choosable-bricks/, bannon-2k26-choosable-wiring.md)
Three append-fragment bricks, generated by build_choosable_bricks.py from repo-verified fixture JSONs, all node --check clean:
- BANNON_CHOOSABLE_2K26.html (43,619 B, main 28-system registry)
- BANNON_CHOOSABLE_CREATION.html (23,093 B, 8 creators)
- BANNON_CHOOSABLE_CATALOGS.html (19,146 B, clips/models/arenas/props/images/strings/community)
Bannon-first ordering throughout; WWE 2K26 items kept as extra options (source 2K26), never deleted. Unified append script append_bricks_choosable.py (19 bricks) plus patched build_deploy_tree.py and bundle_apk_assets.cjs, plus fixtures, manifest, README, and test_choosable_bricks.cjs.

Marker bugs fixed first: old filename-derived underscore markers (2K26_MODES) match nothing live — exact space-separated marker table + abort guard instead; bare CREATION marker is a prefix of the CREATION SUITE EXTENDED header (skip-forever) — em-dash marker used; ENTRANCE "v2" marker matches nothing live and would double-append ENTRANCE — bare ENTRANCE marker used.

Per-system choosable now vs before (listed-before = embedded list entries in the show-mode brick, no picker existed; choosable-now = named picker options; audit scores unchanged, 1 at 2 / 16 at 1 / 11 at 0):
1 Create-A-Show: 7 → 54. 2 Universe: 196 → 196. 3 Universe Wizard: 0 → 36 (new Bannon-original builder). 4 Draft: 0 → 479 (new builder, charId pool, max 8). 5 Watch Show: 0 → 7 (new builder). 6 Promos: 0 → 11. 7 MyGM: 45 → 587 (30 tables + 15 systems + 479 stars + 63 phrases). 8 MyRISE: 0 → 52 (+2,451 files count-only). 9 Showcase→Story Mode: 0 → 56 (+136 book matches count-only). 10 MyFACTION: 0 → 1 (+757 UI paths count-only). 11 Tournament: 0 → 17. 12 Island: 0 → 20 (+127 worlds / 21 quests count-only). 13 Performance Center: 13 → 13. 14 GhostWriter: 0 → 11 named tables. 15 Cutscene engine: 0 → 0 counts-only (3,610 assemblies, 246 lights, 19 sequences). 16 Highlight Reel: 0 → 0 counts-only (189 files). 17 Jukebox: 0 → 16 tracks. 18 Championships+MITB: 111 → 112 (99 belts + 12 logo groups + MITB). 19 Match types: 80 → 80 (33 types + 15 win + 16 rules + 5 env + 11 minigames). 20 Stables: 0 → 71 (40 teams + 31 tag finishers). 21 MyStats: 0 → 0 refused. 22 Director: 0 → 0 refused. 23 Post effects: 0 → 6 named palettes. 24 Hide/culling: 0 → 0 refused. 25 Tutorials: 0 → 0 refused. 26 Community Creations: 0 → 25 on-disk entries. 27 Online: 0 → 9 files. 28 String DBs: 0 → 18 (12 language + 6 Orion DBs; 714,104 strings).
Totals: 452 listed before → 1,877 choosable now (+1,425); 22/28 systems choosable, 2 counts-only, 4 refused.

Creation suite: wrestler (8 weight classes, 243 cacd), arena (53 arenas, 37 profiles, 88 PropsSets, 4 ring types, owner-confirmed 2x3-tread steps), show (54), moveset (35 moves, 137 files, 0 decoded), finisher (31 tag finishers, 11 finisher moves), entrance (631/606/2,080/304/302 counts), championship (99 belts, 96 geometry), MITB (mitb_ladder, 2 state machines). Catalogs: clips census 11,372 rows (169 decoded, 97 landed, 150 baked, 1 live chop 4662); models 17 ring-kit + 7 ring GLBs, 59 wired; props 819 (19 creator-known embedded); images 73 logo slots, est. 701 belt logos; strings 714,104.
Deploy lists: both files carry the 13 show-mode dirs plus 3 new choosable dirs (assets/moves/2k26, assets/images, assets/portraits), parity verified.

Tests: choosable harness 141/141 passed, exit 0, run three times. Cross-checks re-run: marker-fix harness 28/28, show-mode harness 119/119. Append simulation on a fake live-like engine (6 live markers): --check already-has x6 + WOULD append x12 per engine; real run appends 12 per engine, every new marker exactly x1, live markers still x1; second run appends nothing, engine byte-identical. loadTier0 passes on real fixtures and refuses on 404 and tampered counts (478 stars); loadEntrance passes on a synthetic object built to repo-verified counts (631/606/2,080, labelled synthetic — the real JSON is not in workspace fixtures) and refuses on 404/tampered; loadPropsRegistry passes on the real 819-prop fixture, refuses on 404. 27 refuse cases green.

What still refuses and why: team/belt/star names (Sdb hash join open); config→match-type mapping (GameTypeData.jsfb, bf01, not extracted); MyRISE chapters (CareerChapters.jsfb not decoded); Showcase 2K26 subject (owner decision); Island quest stories/ranks/towers (no source); 2K26 jukebox list (MusicList.jsfb missing); GhostWriter contents (22 files, bf01, not extracted); MyGM dramas (358 KB table not decoded); cutscene contents (3,610 files catalogued, not decoded); Highlight Reel player (no player in engine); per-type rule values (not joined from the 156 configs); all 35 moveset assignments (0 decoded clip JSONs); entrance set names (entrance JSON in repo, blob 738199d8, but not in workspace fixtures — runtime load only); per-clip lookup (no clip manifest in workspace; 5,890 rows bank-not-extracted); per-model lookup (936-charId audit open); MyStats (DB 139 KB not extracted), Director (director2_wwe.iff 1.78 MB), hide/culling (6.8 MB), Tutorials (TutorialModes.jsfb + FTUE subtitles missing); Community upload / official-CC download and online play (live-service, no API); moveset-creator brick append (still a standalone document — needs script-body extraction into a fragment first); hidden-assets glbDir conflict unresolved (assets/props/2k26 vs assets/reference/wwe2k26/glb/props — both dirs stay in both deploy lists).

## Landing (bannon-2k26-choosable-landing.md)
- Branch: muse/choosable-2k26-bricks (from muse/web-upgrade; base head 2bd33d7d470409e762fe61e4e4a1ec7f8ac4c58e — PR #388 merged onto web-upgrade during the lane)
- Commit: b1403db8221ee105a7af0334a8691463e4baa0be (+1,342 lines, 6 files added, 0 deletions)
- PR: #411 (head muse/choosable-2k26-bricks → base muse/web-upgrade)
- Merged: YES — merge commit 4f601c73ee2c6d9ca6ff6faab0b72cb7d7ecf589 (2026-11-23 01:15:15 UTC, merge method merge). Verified: muse/web-upgrade head is now 4f601c73 with exactly the 6 landed files. Main was never touched directly.
- Files landed (all under tools/bricks-2k26/, blob SHAs verified back on the branch before the PR): BANNON_CHOOSABLE_2K26.html (43,619 B), BANNON_CHOOSABLE_CREATION.html (23,093 B), BANNON_CHOOSABLE_CATALOGS.html (19,146 B), append_bricks_choosable.py (13,272 B), choosable_manifest.json (8,784 B), BANNON_CHOOSABLE_README.md (4,503 B). Content: 1,877 picker options across 28 systems (22 choosable, 2 counts-only, 4 refused); harness 141/141 in workspace.
- NOT landed — binaries: none attempted. GitHub connector is text-only, so binaries cannot go through it; no binary files exist in the bricks directory.
- NOT landed — append run: bricks are files in the repo, NOT in the engine. Appending into BANNON_v150.html / BANNON_v150.src.html needs a repo checkout and running append_bricks_choosable.py against the 5.6 MB engine files, which the text-only connector cannot do. The append script itself IS landed, so the follow-up lane runs --check, then the real run, then marker greps.
- NOT landed — deploy: no redeploy and no fresh phone_play census; those need the append run first. Only a live census after append + redeploy can move audit scores.
- Also NOT landed (workspace-only, by design): generator, fixtures, harness (fixtures duplicate repo JSONs already under assets/, harness references workspace paths); patched build_deploy_tree.py / bundle_apk_assets.cjs (full patched copies of repo files whose repo paths were unverified from this lane — the VM lane must diff/apply, not blind-overwrite).

## Still blocked, in plain words
- Append run + redeploy + fresh phone census need a VM / git-authed machine; connector cannot do them.
- VM-only missing files: GhostWriter 22 files (~500 KB, cheapest pull), MusicList 64 KB, Subtitle_Promo 329 KB, Subtitle_Universe 118 KB, Subtitle_Career 19 KB, Subtitle_Showcase 17 KB, GameTypeData.jsfb, MyStats DB 139 KB, director2_wwe.iff 1.78 MB, HideCtrlData 6.8 MB, CutsceneAssembly 3,610 files (largest pull), belt art/geometry 2.3 GB, 5,890 clip banks not extracted.
- Playable now in a real match: still only the ring kit + chop clip 4662. Choosable wiring is in the repo on web-upgrade, not yet in the playable build.
