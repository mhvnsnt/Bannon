# GAP AUDIT — Bannon verify-and-complete program

**Date:** 2026-11-19 ~15:15 EST. **Method:** six audit lanes, each reading the real files live from the repos (GitHub API + blob:none clones), recomputing counts, and independently rebuilding/running native tests where possible. Lane reports are leads only — every claim below was verified against actual repo content. Bannon main head at audit time: `e3f2d4b0`.

**Lane reports:** `lanes/audit-2k/AUDIT_2K.md`, `lanes/audit-mdickie/AUDIT_MDICKIE.md`, `lanes/audit-northstars/AUDIT_NORTHSTARS.md`, `lanes/audit-koc2/AUDIT_KOC2.md`, `lanes/audit-vpw2/AUDIT_VPW2.md`, `lanes/audit-arena/AUDIT_ARENA_MULTISOURCE.md`.

## Overall verdict — Mars was right to distrust it

The pattern across all six audits is consistent: **the code and data that exist are mostly real and well-built, but the headline claim — that this stuff is "in the game's code" — overstates it in the way that matters.** Three distinct failure modes:

1. **Orphaned systems (the big one).** The MDickie world/CPU/promotion/WazaCraft systems, the five Neckbreaker/UV systems, and the entire 2K UE layer are real code with **zero callers** — no GameMode, fighter, AI controller, or UI consumes any of them. They are libraries with no program. "In the repo" is true; "in the game" is not.
2. **Data without game files.** The 2K work is a systems-and-data layer with almost no 2K game files behind it: zero 2K arena files anywhere, zero per-wrestler 2K movesets, zero 2K19 `.pac` files in Bannon, zero No Mercy `.npy` clips in Bannon. The VPW2/KoC2 extractions are the exception — those are real, complete, and verified to the file.
3. **Specs honestly labeled as specs.** The KoC2/VPW2 Bannon-side work is mostly design docs and schemas (271 moveset slots with no move table, COM Logic as 20 table names with no values, roster as names only). The lanes labeled these honestly; the problem is only that they were reported upward as "wired in."

What is genuinely strong: the extractions (VPW2, KoC2, No Mercy) are real and verified to the file; the multi-source index is exact (141 appearances recomputed, byte-for-byte companion JSONs); the arena scaffold runs and passes the real validator; the native code is tested and passing (auditors independently rebuilt and ran the suites — 18/18 on live main).

## 1. WWE 2K — PR #106 + branch `wwe2k-wireup`

**Verdict:** a real, well-built systems-and-data layer with almost no game files behind it and almost no wiring into anything playable. Mars's distrust is substantially correct for the UE side; the web side is better wired but also has no 2K game files.

**Genuinely there:**
- 175-move DataTable — 181 rows = 175 moves + 6 positions, real Power/EngineKey/gating. 108 moveset slots (real, with a bug — see below). 19 paybacks. 61-row AKI anim map (33H/27M/1L). 6 body presets. Controls/timing/two-meter/camera/entrances/CAW/arena/CAS wrapper — real, complete-looking C++.
- Web side (`wwe2k-wireup`, head `aead3fd1`, 18 ahead / 111 behind main): 175 moves exact (0 dupes), 109 slots, 19 paybacks, two-meter split, AI settings — real and wired into Creation Suite via `MovesetBrowser`. Creators + K2 kit (22 files, 312 KB) real and rendered. 4 attire slots + personas real. Reskin pipeline real and called by `ArenaCustomizer`. 6 two-performer FBX moves converted and wired (6 FBX + 6 JSON sources, 12 clips, 12 measured `clip_conventions` entries). WMXIX 70-bone skeleton ✓, XIX CAW catalog 2,690 rows ✓, No Mercy mesh-pool index 3,570 ✓.

**Only spec / stub / placeholder:**
- All 181 move rows have empty `MoveMontage`, `GrappleScenePath`, `PreviewThumbnail`, `DamageIndex` −1; only 10 moves have an `AnimId`. GAS is doc-only (0 ability files). ContextualAnimation enabled, but the two engine calls are marked CONFIRM AT FIRST COMPILE and the fighter was never given the required component. Entrance JSONs reference `/Game/Bannon/Movies|Anims|Audio/*` that don't exist — **0 `.uasset` files exist**. Web creators are localStorage-only; cloud sharing stubbed; videos are plans, not rendered files; entrance motions are placeholders. `numbered_roster.ts` has no importer. 42 dives sit on a `'Climbing A Rope'` placeholder; Core Stunner falls back to a suplex clip.

**Missing entirely:**
- `.npy` clips: **0 in Bannon** (western-heart only). `DT_BannonMoves_AKI.json` was never pushed. `_rigged.glb` models don't exist (auto-rig not run). 2K19: only 42 files staged (6 YOBJ + 25 `.bin` + 1 `.onet` + 5 CNPC/CNCT); INDEX.csv covers 1,673; **0 `.pac` files in Bannon**. `pac_unpack.py` ran once, was never committed, is missing from every repo. No YOBJ→glTF converter, no YANM decode. Per-wrestler 2K movesets: 0/25. 2K arena files: 0. HUD2K built, **confirmed NOT wired** into GameClient (0 references on either branch). **Zero callers for any UE system** (no GameMode, fighter, or UI consumes them). Nothing has ever compiled.

**Count corrections:** 45 unique files, not 51 (51 double-counts 6 files touched in two commits each). 2K19 extraction is 1,673 files, not 1,678. `move_clip_map.json` claims 249 mapped, holds only 235 entries.

**Genuine bug found:** `carry_firemans` is missing from the 108-slot table because the converter's regex requires single-quoted labels and that slot uses double quotes (apostrophe). The default moveset *includes* `carry_firemans`, so it **fails the lane's own `ValidateMoveset`** against the shipped table.

**Doc bug:** `assets/reference/wwe2k19/README.md` says app ID 846350 (soundtrack); correct is **817130**.

## 2. MDickie / Wrestling Empire — PR #103

**Verdict:** engine without data, systems without callers.

**Genuinely there:**
- World laws (`bannon_mdickie_world.h`, 311 lines): 48-week season, card weights, main-event gate, attendance curve, payroll, 34 missions, rivalry, HOF — all real, tested code. The auditor compiled and ran both new native tests from live-main files: **all pass** (ctest 13/13 was true at merge; current main has 18 tests after the north-star lane).
- CPU Logic (`bannon_cpu_logic.h`, 234 lines + `UBannonCpuLogic`, 176+131 lines): all 18 situations as enum values, weighted picks, King's Road pacing gate, finisher decay, priority chains, 9 personality traits — real machinery.
- Promotion manager (215+239 lines): real state structs, real 48-date season generation, rivalry booking, match recording. WazaCraft: real validation + storage. Attire bases: real resolver (37 named overrides), catalog JSON, all 8 fallback GLBs present in `assets/models/`.
- All 3 pre-existing compile breaks verified fixed. No TODO/FIXME/PLACEHOLDER markers in any PR code file. No WE/Fire Pro game files in Bannon (0 `.unity3d`/`.assets`/`.bundle`) — as expected.

**Only spec / stub / placeholder:**
- `BookMatch()` only logs — places nothing on a card and never enforces the main-event gate the doc claims it uses. No base meshes (dir holds only JSON + README + `.gitkeep`). No WazaCraft playback, parts catalog, or UI. No Lyra code at all (spec only, honestly labeled).

**Missing entirely:**
- **The 46-territory Atlas does not exist.** One doc sentence + a mission type + an `int32 HomeTerritory` field. The source `Atlas.cs` (1,418 lines, `no_territories = 46`) was downloaded but nothing was built from it.
- **CPU Logic tables are empty** — zero populated rows, no per-wrestler profiles; `DecideMove()` returns `None` for everything. All thresholds/defaults are public-guide guesses, not decompile-verified.
- **Everything is orphaned**: code search shows nothing calls `GenerateSeasonSchedule`, `DecideNextAction`, `LoadBaseMesh`, or `CraftMove`. No GameMode, AI controller, or UI drives any of the four systems.
- Fire Pro re-pull + cross-check: **NOT done** (no commit touches any MDickie file after the merge; no open PR does it). But the source is ready: `teardown/firepro/decompiled/Assembly-CSharp/` in game-reverse-engineering has `Cpu_Fight.cs`, `Dialog_CpuLogic.cs`, `AIParam.cs`, 17 `AIOpt_*` files.
- Wrestling Empire game files (10 base-body meshes, costume atlas, roster/save data, animation clips, audio) not pulled. Two WE decompile files missing, likely the match engine: `DFOGOCNBECG.cs` (2.6 MB) and `NEGAFEHECNL.cs` (1.17 MB).

**Corrections:** 30 files, not 29 (the 30th is the merge coordinator's evidence file). **`unity_extract.py` restore: NOT NEEDED** — the lane's premise was wrong; it's the real 503-line tool with `--go` and `--roots`, on main since July 2026, identical at the lane's own base. The queue doc's "clobbered stub" warning is stale. The map doc's §6.3 cites the wrong Fire Pro path (`fire-pro-wrestling-world` — 404s; should be `firepro`).

## 3. Neckbreaker / Ultra Violence — PR #107

**Verdict:** the five systems are real, complete, tested code — and none of them is called by anything yet.

**Genuinely there:**
- **Shot Caller** — `bannon_shotcaller.h` (211 lines) is a full spot state machine (heat banking, chaos, timeout, AI booker, match log); UE component (159+190 lines) with delegates, crowd pop on completion, GAS tag-name hooks.
- **Flow** — `bannon_flow.h` (113 lines) full chain scoring; UE scorer component complete.
- **Turnbuckle** — "was stubs" VERIFIED against the base commit: both .cpp files were 12 lines (ctor + empty BeginPlay) at `330bfdc5`. Now real: ExposePad/IsPadExposed/SmashInto + corner-trap state machine, damage 4.95 padded vs 19.8 exposed. Pad indexing verified correct against the arena's 12 pads.
- **Ragdoll blend** — native `applyHit` genuinely uses the new impact curve; UE kinetic wrappers added; reference hit still 0.35.
- **Crowd coupling** — native law + UE component ticking crowd → fighter stamina multiplier; `PinKickoutWithCrowd`; SpotCompleted crowd event (pop 8) wired into the React path.
- **Tests: 18/18 pass** on the auditor's independent rebuild at live main (the "16/16" claim was the branch-time count; the merge evidence itself says 18/18).
- **No game files from either game** — full 10,390-entry tree checked: only docs + two files named for the neckbreaker *move* (a 4.4s bone-keyframe clip from Oct 2026). Nothing from Neckbreaker (TBA, no build) or UV (cancelled/indefinite hold).

**Missing entirely:**
- **Nothing calls `ReportMove`, `ReportInput`, `SmashInto`, or `TrapInCorner`.** No C++ attaches any of the five components to any actor. They're finished components waiting for combat + Blueprint wiring.
- "Fully wired" stamina regen ends at an uncalled function — `RegenStamina` has zero C++ callers; fighter Tick doesn't call it. The coupling writes the multiplier every tick, but nothing consumes it unless a Blueprint calls `RegenStamina`.
- No C++ creates a `UBannonCrowd` (MatchManager creates a different `UBannonCrowdInstancer`) — if no Blueprint adds one, the coupling's Tick early-returns forever.
- Kinetic ragdoll variants uncalled — fighter still calls flat `ImpactBlend(1.0f)` / `(0.2f)`.
- **`crowdFavor` has zero consumers** — KoC2 crowd spec doesn't reference it; "shared with KoC2" is a plan, not a fact. Damage mult likewise exposed, zero consumers. `PinKickoutWithCrowd` and `PinKickout` both have zero C++ callers.
- GAS dep, `climbTurnbuckle`, P5–P7/P9 all confirmed not done (plugin enabled in .uproject, no module dep; `climbTurnbuckle` exists only in a comment; P5–P7/P9 are plans in the system map, though their home classes all exist).
- UE side still uncompiled — all cross-references statically resolve, no TODO/FIXME in the new files, but first real UE compile is ahead.

**Caveat:** Blueprints are binary and unauditable from source — all "no caller" findings are C++-source findings.

## 4. King of Colosseum 2 — PR #104 + western-heart `muse/koc2`

**Verdict:** the strongest lane. The extraction is real, the LZSS crack was independently reproduced, and every counted claim checked matched exactly. The real gaps are the ones the lane itself documented.

**Genuinely there:**
- PR #104 merged 2026-11-19 16:16Z into Bannon main. Specs are real, substantive content (grappling 246 lines, crowd 173 lines) with honest open-item checklists — not stubs.
- **271 moveset slots** — verified by summing all 34 categories. **363-wrestler roster** — verified by counting the array (361 readable Japanese names; the 2 hex-escaped ones decode under cp932 as Masked Panther III/IV — recoverable, not lost). Systems JSON: 26 styles, 40 counter styles, 20 COM Logic tables, 19 titles — all verified.
- western-heart `muse/koc2` @ `2dc2f314`: exactly **306 files** across the 3 claimed commits (300+5+1).
- **LZSS crack independently reproduced**: the auditor imported the pushed decoder and re-decoded 15/15 stored blobs straight from the raw archives — all matched disk files AND pushed manifest hashes. Compressed count exactly **20,182** (4,167 + 16,015).
- Commentary 8,983 lines, strings 4,021, afs-ids 9,003 (sequential 0–9002), threshold blocks 44, grade grids 16 — all verified by counting the pushed JSONs. `FILES-SHA256.txt` 49,214 lines; random 25/25 hashes match disk. AFS dedup fix real (`on0232.adx` ×158, `oc0234.adx` ×156, 9,003 unique disk names). TIM2 magic-scan counts exact (4,641 + 3,282), IECS 759, 128-byte records 2,145. `.mdl` file 0 tiles into 18 sections exactly as documented.
- Zero TODO/STUB/FIXME markers in any fetched file.

**Only spec / schema (not real game data):**
- Both specs are design docs (FAQ research), no UE C++ anywhere. The 271-slot file is a **schema** — no move table exists, no wrestler has any move assigned. COM Logic = 20 table *names* only, no values. Roster = names only, no stats/movesets. TIM2 colour mapping partial (speckled). Crowd weights provisional.

**Missing entirely:**
1. **Per-wrestler movesets/stats/COM Logic** — file 02010 binary record region (0xD8–0x1F778) still open RE. This is the big gap.
2. `.mdl` geometry (section map only), MVS motion layout (16,660 files, format open), TIM2 colours.
3. **~2.7 GiB binaries have no repo home** — lane workdir (~13.7 GB total incl. ISO + 7z) is the only copy.
4. **western-heart `muse/koc2` is unmerged** — no PR exists; branch is 3 ahead / 9 behind main (diverged).
5. No English/romanized text; ResHax attachments + modding Discord/Drive still gated.

**Minor discrepancies:** music is 239 real titles (+1 `なし` = 240 non-empty strings); string-count fields differ by 1–2 (4,020 vs 4,021 vs 4,023); `.mdl` ~6,413 count plausible but not independently reproduced (no classifier tool in repo). PR #104 is 8 files, not 7 (the 8th is the coordinator's merge-evidence log).

## 5. Virtual Pro Wrestling 2 — western-heart `muse/jp-sourcing` + Bannon docs

**Verdict:** the extraction is real and essentially as claimed — the strongest lane output verified. The headline gaps are honest ones the lane recorded itself. But there are real discrepancies, one of them significant.

**Genuinely there:**
- western-heart `muse/jp-sourcing` @ `9a653e5b` (14:50 EST): 9 VPW2 commits, all additions, 0 deletions. **28,321 files** under `teardown/virtual-pro-wrestling-2/` — in-repo file set proven identical to the staging tree, and 6 spot-checked files' git blob SHAs match exactly.
- **Counts all recount exactly:** 13,090 raw files (census 13,090/13,090 verified, 0 failed — re-summed from `census.json`); 6,291 NPY anims (one loaded with numpy: `(13,26,3)` int16); 4,813 move / 1,478 system / **734 unlabeled move anims**; 2,470 models; 2,146 textures; 516 WAVs (**1,008.2 s total, recomputed exactly**); 9 arenas; 5,848 text strings; fonts 3,260/3,264/3,254; 130-wrestler roster, 17 stables, 396 costumes.
- **ROM SHA1 recomputed locally: `82dd25a04468…` — exact match.** ROM correctly not in any repo.
- **`toki1.json` IS in the repo** (5,038,210 bytes, 6,291 entries) — the 413 issue is resolved; it rode with the git+PAT binary push. Move damage 2,302 / weapon 100 / edit 1,010 all recount exactly.
- **Hidden 25: 23/25 mapped**, slots match between `hidden25.json` and `HIDDEN-25.md`; Raven + Big Show null with explicit "NOT IN VPW2" evidence. Nothing forced.
- **Bannon docs** on `muse/owner-jp-sourcing` @ `75d3260f` (6 files, read in full live): real wiring spec, feel target, Hidden 25 record, JP research, Steam addendum, and a 326-signature-move JSON (178 distinct names, all with Toki1 windows). No TODO/STUB markers. Honestly labeled as spec, not wiring.

**Discrepancies found:**
1. **`FILES-SHA256.txt` does not exist** — commit `9a653e5b`'s message claims "All files SHA256-hashed in FILES-SHA256.txt (pushed in the text batch)". Nowhere in the repo, the workdir, or any push manifest. Only params pairs + code tables carry per-file hashes. Needs generating.
2. **PR #110 is conflicted** (`mergeable_state: dirty`) — append/append conflict on `docs/HANDOFF_CURRENT_WORK.md` (main gained the sourcing rule via PR #109 at the same tail the branch appended to). The 6 jp-sourcing docs don't conflict; needs a rebase keeping both sections.
3. **Headline numbers slightly off:** 28,321 files (not 28,302); 126.4 MB true bytes (the "194 MB" is `du` block-rounding).
4. **"101 pairs" vs manifest's 98** — resolved, not a data gap: 98 per-wrestler pairs + 3 edit-mode pairs (Wrestling/Combo/Shoot); manifest covers the 98. Doc wording is imprecise.
5. **Nothing is on either `main`** — VPW2 teardown is branch-only in western-heart (no PR exists at all) and the Bannon docs are branch-only (PR #110 open + conflicted).
6. **WORKLOG's "NOTHING was pushed" is stale** — all pushes landed (text 11:05–11:10 EST, binaries 14:50 EST); the timeout was a later re-attempt.

**Confirmed gaps (all honestly recorded in the catalogue):** bit-packed moveset/params parser (blocks per-wrestler move lists + Raven/Big Show); body-part selection table is game code (1,589 unlabeled body-part models extracted but unassigned); 734 unlabeled move anims; Sng→MIDI (19 raw .sng, needs N64MidiTool or a port); .tbl sound blobs undeciphered; arena texture↔piece binding is game code; reversal tables raw-only; no UE wiring yet (specs only).

## 6. Arena suite + multi-source index + integration docs — PRs #110, #111, #112

**Verdict:** the three PRs are overwhelmingly real — the index numbers check out exactly, the companion JSONs match live sources byte-for-byte, and the scaffold runs and passes the real validator. But there are three things that need fixing before/with merge, plus staleness from the VPW2 binary push landing after the lanes wrote their docs.

**PR #110 (integration docs) — verified, but NOT mergeable:**
- Diff confirmed: 7 added + 1 modified, 5,434 additions, 0 deletions. Merge commit `a9891100` is real (parents `55758c12` + `75d3260f`). Companion handoff (290 lines) and +19-line running-log append are substantive, real content. The 326-move VPW2 summary JSON checks out (AnimID arithmetic verified on 50 moves, 0 mismatches; 6,291 `.npy` confirmed live).
- **Blocker: `mergeable: false`.** PR #109 merged after the branch point and appended the sourcing-rule line to the tail of `docs/HANDOFF_CURRENT_WORK.md` — the same tail the branch appends to. Needs a rebase; the 7 new files are conflict-free.
- Minor: moveset-layer doc says "101 file pairs" vs the manifest's 98.

**PR #111 (multi-source index) — verified, strongest of the three:**
- **141 appearances recomputed exactly**, per-game counts match for all 22 games. Every present entry has model/moveset/parts with a path or a gap+route (0 bad entries). **0/25 per-wrestler 2K movesets confirmed** (all 5 present 2K cells are `gap`).
- No Mercy companion JSON matches the live western-heart file **byte-for-byte for all 25** (u16 arrays + params). All **69 cited VPW2 OBJs exist**; all moveset fids match the live manifest. All **14 KoC2 names verified** against the decoded 363-wrestler roster.
- Issues: WMXIX shared-pool paths are wrong (`teardown/wmxix/moveset-library/...` — actual location is repo-root `moveset-library/...`; files exist, paths wrong). Parts total "26" counts 3 `partial` entries (only 23 are per-wrestler). 25 of the 141 are Fire Pro Workshop-only (honestly labeled, but soft). 2K19 extraction is **1,673 files, not 1,678**.
- **Stale:** "raw `.bin` + toki1.json pending git+PAT push" — both have LANDED (western-heart `muse/jp-sourcing` head `9a653e5`, `raw/` 13,090 files incl. `02C7.bin`/`02C8.bin`). The real remaining blocker is the bit-packed parser, which still doesn't exist.

**PR #112 (arena suite) — verified, with one consequential error:**
- Spec (9 categories, formats, canvases, 2K26 deltas), gap map (10 gaps), wiring + UI flow docs are all real and evidence-labeled. In-repo inventory verified exactly (26+1+6 arenas, ArenaCustomizer 1,703 lines, WMXIX 1,209 files). **"Zero 2K arena files" confirmed** across Bannon main, `wwe2k-wireup`, western-heart main, and the 2K19 extraction (0 matches).
- Scaffold verified by **independent reproduction**: 27-row DataTable with a field set identical (17/17) to Lane A's DT; TS catalog 27 rows, IDs match the DT exactly; the bridge runs under Node 24 and the **real repo validator passes on bridge output** ("arena JSON valid against BannonArenaDefinition.h", exit 0).
- **ERROR — 2K19 app ID 846350 is wrong.** Steam API: 846350 = "The Path of Motus Soundtrack" (DLC). Correct is **817130**. The gap map §4.1 + G5 would send the download lane to the wrong app. (PR #110's handoff flags this discrepancy itself; Lane D's addendum had it right.)
- **Aurora Forge GitHub link is dead** (repo 404s via authenticated API). The tool itself is real — Patreon post matches the spec exactly, including the SHA-256 — but the download route is now **auroraforge.live** (free Stable line, NT100 2.0, Linux build exists). Gap map §4.3's instruction fails as written.
- Minor: wiring doc says branch is "off main `6ca9494`" — actually `55758c12`. Small inventory deltas vs current main (img 47 vs 49, props 23 vs 24 GLBs, crowd 9 vs 11) — possibly drift since Lane G's audit of older main.

## Cross-cutting findings

1. **The orphan pattern is the program's core problem.** MDickie (4 systems), Northstars (5 systems), and the entire 2K UE layer are real code with zero callers. Until something calls them, they contribute nothing to the game. Phase 2's wiring lanes (W3, W5) exist specifically for this.
2. **Zero game files for the headline targets.** 0 2K arena files anywhere; 0 per-wrestler 2K movesets; 0 2K19 `.pac` files in Bannon; 0 No Mercy `.npy` clips in Bannon; 0 Neckbreaker/UV game files (none exist anywhere — Neckbreaker TBA with no build, UV cancelled with no build); KoC2 binaries workdir-only. The Steam downloads (parent-driven) + the 2K25/2K26 sourcing lane + the 2K19 extraction lane (W4) are the paths.
3. **No UE compilation has ever run.** All UE work is STRUCTURALLY_VERIFIED at best. The first real UE compile is the shared next proof for all UE work — it needs a UE 5.8 toolchain (Oracle VM `bannon-oracle-vm` is the candidate; no toolchain in this sandbox). This is a parent-level decision (large install, hours of compile time).
4. **PR #110 is conflicted** (append/append on `docs/HANDOFF_CURRENT_WORK.md` from PR #109). Needs a rebase keeping both sections. The western-heart branches (`muse/jp-sourcing`, `muse/koc2`) are both unmerged with no PRs at all.
5. **Count corrections (all verified):** PR #106 is 45 files, not 51. PR #103 is 30 files, not 29. PR #104 is 8 files, not 7. VPW2 is 28,321 files, not 28,302, and 126.4 MB true bytes, not 194 MB. 2K19 extraction is 1,673 files, not 1,678. `move_clip_map.json` holds 235 entries, not 249. Native tests are 18/18 on live main, not 16/16 (the claim was understated).
6. **Doc errors that would waste work if not fixed:** 846350 app ID (gap map §4.1 + G5, 2K19 README); Aurora Forge dead GitHub link (route is now auroraforge.live); WMXIX shared-pool paths in the index; "101 pairs" wording; map doc §6.3 wrong Fire Pro path; `unity_extract.py` stale "clobbered stub" warning; stale "raw .bin + toki1.json pending" statements.
7. **What's genuinely strong (don't redo it):** the VPW2/KoC2/No Mercy extractions are real and verified to the file; the multi-source index is exact; the arena scaffold runs and passes the validator; the native code is tested and passing; the turnbuckle "was stubs" claim verifies; the LZSS crack was independently reproduced.

## Consolidated gaps → phase 2

Phase-2 lanes (spawned 2026-11-19 ~15:15 EST, workdir `lanes/`). All work on branches, PRs, NO merges to main. All sourcing per Mars's generalized rule (2026-11-19 ~15:01): get every game's files from wherever they can be gotten — archive.org, modding communities, repacks, file-sharing, anywhere; don't ask, don't wait; never "purchase-gated."

| Lane | Work | Source of gaps |
|---|---|---|
| **W1 — fixes + PRs** | Rebase PR #110 (keep both `HANDOFF_CURRENT_WORK.md` sections); fix 846350→817130 in gap map §4.1 + G5 and the 2K19 README; fix WMXIX shared-pool paths in the index (`teardown/wmxix/moveset-library/` → `moveset-library/`); fix "101 pairs" wording; fix map doc §6.3 Fire Pro path; fix `unity_extract.py` stale warning; fix "1,678"→1,673; update stale "pending" statements; generate the missing VPW2 `FILES-SHA256.txt`; open western-heart PRs for `muse/jp-sourcing` and `muse/koc2` (rebase koc2 first — 3 ahead / 9 behind); fix the `carry_firemans` slot bug (converter regex must accept double-quoted labels; re-run; default moveset must pass `ValidateMoveset`); fix `move_clip_map.json` count (249→235) and audit the 42 dive placeholders. | 2K §4 (W2, W9, W12), arena §5 (1–6), VPW2 §1.10, MDickie §11, KoC2 §8 (6) |
| **W2 — VPW2 + KoC2 RE** | VPW2 bit-packed moveset/params parser (raw `.bin` + toki1.json now in-repo; VPWStudio BitPacking tables + `code_tables.json` + MasterMoveMods blobs are the inputs); VPW2 body-part selection table RE (1,589 unlabeled body-part models unassigned); label the 734 unlabeled VPW2 move anims; Sng→MIDI (19 raw `.sng`); KoC2 file 02010 record layout (already-extracted `file02010.bin` + ELF symbols `WrestlerData`/`MoveBase`/`MotionBase` — unblocks movesets, stats, COM Logic); KoC2 `.mdl` geometry (ResHax `File1_mdl.zip`, VIF/GIF DMA decoding); KoC2 MVS motion layout (16,660 files); TIM2 colour mapping (Brienj's 2013 tool, ResHax thread 18443); romanize the 363 KoC2 names; move the ~2.7 GiB KoC2 binaries to a home (Oracle VM `/data/koc2/` as the binary store). | VPW2 §5, KoC2 §8 (1–5, 8, 10), arena §5 (10–12) |
| **W3 — MDickie completion** | Build the 46-territory Atlas from the banked `Atlas.cs` (1,418 lines, in the lane workdir + game-reverse-engineering) — native territory model (owner/fans/like/dislike, seize logic) + promotion-manager wiring + `M_SEIZE_TERRITORY` mission check; Fire Pro decompile re-pull + CPU Logic cross-check (95 files from `lane-mdickie/dl-list.txt`; source banked in game-reverse-engineering `teardown/firepro/`); author the CPU Logic tables (at least one default logic asset per archetype so `DecideMove()` stops returning `None`); finish `BookMatch` (place matches on card segments, enforce the main-event gate); wire the orphans (GameMode/world subsystem spawning the promotion manager + advancing the season; AI controller feeding `UBannonAIBrain` a situation each tick; fighter resolving its base mesh at spawn; creation-screen flow reaching `CraftMove`); WazaCraft playback + parts catalog (Bannon's 175-move library as the base-move pool; Fire Pro Move Craft docs for the part taxonomy). | MDickie gaps 1, 5–9 |
| **W4 — 2K19 extraction + tooling** | Recover or rewrite `pac_unpack.py` (WrestleMINUS HSPC/SHDC/ZLIB/OODL/BPE port — ran once, never committed); build the YOBJ→glTF converter + YANM decode (YANM notes in `docs/WMXIX-YANM.md`); check `/data/steam/` for the 2K19 download (parent-driven, app 817130) and extract batch 2+ PACs (Big Show, Vader, rest of roster — batch 1's `ch10002`/`ch10102` are unidentified hash IDs, identification is part of the work); extract the arena tree (`pac/arena/` whole tree + `pac/audio/assetconv_p30.pac` + `pac/prop/` + `misc01_start.pac`/`misc04_arena.pac` + `movies/titantron/*.bk2` + create-mode pacs) — the cheapest arena source; wire extracted data into Bannon. | 2K §4 (P2, P3), arena §5 (7, 13) |
| **W5 — Northstars wiring** | Wire Shot Caller into combat (`ReportMove` from move resolution; attach to the match manager; feed real move-library row ids when the move-data lanes land); wire Flow (`ReportInput` from strike/grapple/taunt/weapon/dive/reversal resolution; one scorer per fighter); wire the turnbuckle (call `TrapInCorner` from whip-into-corner; call `SmashTrappedVictim`/`SmashInto` and **apply the returned damage**); build `climbTurnbuckle` (home: `UBannonALSMovementComponent`); switch ragdoll call sites to the kinetic variants (`BannonFighter.cpp:34` + `:136` + `ApplyJointHit` sites); close the crowd loop (call `RegenStamina` from fighter Tick; create a `UBannonCrowd` in C++; strike-resolution read of `GetOutgoingDamageMult`; route pin resolution through `PinKickoutWithCrowd`; have the KoC2 crowd layer read `crowdFavor`); add the `GameplayAbilities` module dep + author one real ability; build P5–P7/P9 per the system-map plans (light tubes, rope tangle, Create-A-Ring, crowd-thrown weapons, table scaffolds, dive height tiers, Create-A-Weapon, overexertion). UE work is structural only (no toolchain in the sandbox) — label it as such. | Northstars gaps 1–9 |
| **W6 — WMXIX ISO sourcing + extraction** | Source the WrestleMania XIX ISO (GameCube, GW9E78) from anywhere (archive.org / modding communities / repacks — per the generalized rule); extract the 1,200 CAW meshes + 1,470 textures behind the catalog; extract the 1,905 gameplay clips still in `move.mpc`; arena facing (`ring.obj` first — OBJs are 0-face point clouds); Triple H attire re-triangulation (current assembly broken); wrestler→motion assignment table (Dolphin runtime observation if it can't be found statically); identify animation clips for the XIX 99 specials (names only today). | 2K §4 (P4, P9), arena §5 (14) |

## What phase 2 does NOT cover (owned elsewhere or needs Mars / the parent)

- **HUD2K wiring, `numbered_roster.ts` importer, auto-rig (`_rigged.glb`), AKI retarget, No Mercy `.npy` clips into Bannon's reach** — owned by the web-game upgrade coordinator (agent 7beac3a6). Not duplicated here.
- **2K25/2K26 PC files** (rigs, motions, CAW meshes, `.moveset` files, entrance motions/movies, arena parts) — the sourcing lane (agent c56eec02, running). Aurora Forge route corrected to auroraforge.live; 2K19 app ID 817130 confirmed.
- **Merge `wwe2k-wireup` → main** (18 ahead / 111 behind) — needs Mars's visual confirmation first (standing rule). Parent's call.
- **First real UE compile** — needs a UE 5.8 toolchain (Oracle VM is the candidate). Parent-level decision: large install, hours of compile time. Until it happens, all UE work stays STRUCTURALLY_VERIFIED.
- **WMXIX slot ID for Big Show** — needs Mars's eye (his model is among the 127 OBJs already in western-heart main, `teardown/wmxix/wrestlers/`).
- **Neckbreaker / Ultra Violence game files** — unobtainable right now (no build exists for either, by any route). Watch only: Neckbreaker Steam app 3083730 (TBA); UV revival via @UVWPRO (Gackdaw's X). If a build ever surfaces anywhere, pull from any source per the generalized rule.
- **Next JP games** (future lanes, after VPW2/KoC2 RE lands): Wrestle Kingdom 1+2 + All Star Pro Wrestling I–III (on archive.org, SEARCH-VERIFIED); Rumble Roses + XX; Toukon Retsuden 4, Giant Gram 2000, WCW/nWo Revenge (not on archive.org — source from anywhere); Fire Pro Returns; KoC Red. **AEW Fight Forever** — source from anywhere (Yuke's engine lineage makes it the highest-value non-2K target; Big Show / Paul Wight). **Fire Pro Workshop edits for all 25** — Mars owns FPWW on Steam (564230); edit format is decoded.
- **Wrestling Empire + Fire Pro game files** (WE base-body meshes, costume atlas, roster/save, clips, audio; Fire Pro sprites/portraits/move data) — depend on the Steam downloads (parent-driven, apps 1620340 + 564230). If the Steam login stalls, source from anywhere per the rule. The WE decompile's two missing files (`DFOGOCNBECG.cs`, `NEGAFEHECNL.cs`) come from re-running ilspycmd over the WE install.
- **Urban Reign bone map + Def Jam `.orl` decode** — open RE items from the 2K audit (P7, P8); future lanes.
- **Lyra Experiences + CommonUI screens** (Career/Booker/Universe/Tournament/Exhibition + Calendar/Card/Finances/Titles/News/Meeting/Database/Charts) — largest build item; depends on the Lyra shell landing first. Future work.
- **KoC2 binaries home** — W2 moves them to the Oracle VM (`/data/koc2/`) as the binary store. A GitHub Release or git-lfs remains an option if the parent prefers it.
- **VPW2 ROM → TeraBox?** — parent/Mars decision (needs his TeraBox; No Mercy precedent exists).
