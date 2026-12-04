# WORKLOG — Stream 5: 2K26 bolt-in (modes/menus/creation)

Lane: subagent 73ce1580 (depth 2/2), parent orchestrator ae8139e2.
Workdir: ~/workspace/bannon-2k26-boltin/modes-menus/
Repo checkout: ~/workspace/bannon-2k26-ui/repo (origin mhvnsnt/Bannon, blob:none partial).

## 2026-11-20 evening — research
- Read PR #174 sweep doc + MODES/CREATION_EXT bricks (local copy in append-prove/pr174/).
- Read UI catalog (8,073 UI paths, 83 screens, 69+37 HUD layouts).
- Grep-verified engine hooks in BANNON_v150.src.html (UNIVERSE, CAREER, STORY, RPG, PROMOS, TRAINING_MINIGAMES, RULES, INTERFERENCE, GFX, PRESENT, AI_DNA, personaModsFor, __spawnBlood, DMG_SCALE, difficulty, JUKEBOX).
- Community-first search: gh search repos+code (jsfb, x-packer, save editor, UNI_Action, MyGMDramas, ShowcaseMaster, UniverseData.jsfb, bakedfile, CakeView, brienj), PWM, SmackTalks (Cloudflare-blocked). Verdict: NO community-decoded .jsfb mode data exists publicly. Full settings spec from published guides (GameRant fetched in full; UMA/Operation Sports/RealSport101/NoobFeed via search).
- CAW payload surveyed (~/workspace/bannon-2k26-caw/payload/, 90 KB, complete + verified, not landed). No Mercy edit parts NOT located in workspace (recorded as pending-locate).
- Fetched community files to community/ (planner-data.js, planner-README.md, universe-tracker.html, wwe2k26-modes-registry.json, wwe2k26-creation-suite-extended.json) with sha256 recorded.

## 2026-11-20 late — modes PR build
- Branch muse/2k26-boltin-modes created from origin/muse/web-upgrade @ 2bf2c80 (local branch only; landing goes via Git Data API per the NO-SPARSE-COMMIT LAW — checkout is blob:none partial).
- Wrote BANNON_2K26_RENAMES.html (18-row table), BANNON_2K26_MODE_SCREENS.html (hub + 12 screens), BANNON_2K26_SETTINGS.html (28 settings, 18 wired), BANNON_2K26_HUDS.html (106 layouts), append_bricks_modes.py (named to avoid a same-path merge conflict with PR #174's append_bricks.py; uses real markers — found #174's marker bug: filename-derived markers with underscores never match the bricks' space-separated comments).
- Wrote 4 registries (renames, mode-screens, settings-sliders, hud-variants — HUD registry generated from the UI catalog by script; cross-check caught a case typo: 2k22_PlayerHUD_Test, fixed).
- Wrote 3 docs (RENAMES.md, COMMUNITY_SOURCES.md with evidence labels + sha256, 2K26-BOLTIN-MODES.md).
- Wrote test_bricks.cjs (73 checks) — ALL PASS first run. Wrote harness.template.html + build_harness.py + shoot.cjs.
- Built harness.html (repo, stub MODES) + harness-real.html (workdir, real #174 MODES brick).
- Screenshots: 13 shots at 412x915 via Playwright full Chrome, no page errors. Look-checked all 13. Fixed 3 nits found on the look-check: story-action buttons now show verb + action number; Promo Target defaults to the 2nd fighter; Stables 2nd pick defaults to the 2nd fighter. Re-ran tests (PASS) + re-shot all 13, re-checked the 3 fixed shots.

## Flag received 2026-11-20 ~23:29 (JOEMASHUPS render-fix lane, PR #198)
- The 2K26-models payload's 119 already-converted GLBs were built with the FLIPPED converter (wrong UVs). Do NOT wire them as-is. Re-conversion lane owns the fix (branch muse/joemashups-2k26, gated by tools/mcd2glb/verify_gate.py).
- Impact: NONE on the modes PR (no GLBs referenced). Creation PR will treat models as data/references only until the re-converted set lands; no re-conversion by this lane. Recorded in the creation doc.

## Landing — MODES PR DONE (2026-11-21 ~00:05 EST)
- Gitleaks clean on all 33 files.
- Landed via Git Data API (land_modes.py, with retry — first attempt died on a proxy RemoteDisconnected mid-blobs; re-run completed): branch muse/2k26-boltin-modes, commit 56f6b223c362b1f1d2e25c72371cc9ffae966f23, **PR #203** https://github.com/mhvnsnt/Bannon/pull/203 — open, mergeable: true, +4,656/−0, 33 files, all additions.
- CI note: PR shows mergeable_state "unstable" — 8 failing checks (Build Node.js Backend ×2, Verify Unreal Module Wiring, integrity ×2, instruction-gate, guard, gate). VERIFIED SYSTEMIC, not this PR: PR #202 and PR #198 show the identical 8 failures on the same 6 check names. Check-run outputs are empty; base commit 2bf2c80 has integrity failing too.
- gh CLI auth is broken in this session ("gh auth login" prompt) — used the Python API path with the PAT from .env instead.
- Real-engine capture: 3 shots in the PR (local-append, workdir only). The z-index fix (panels 99990 → 100001) was verified in the real engine — dev chrome no longer overlaps.

## Creation PR — build (2026-11-21 ~00:30–00:50 EST)
- Branch muse/2k26-boltin-creation created from origin/muse/web-upgrade @ 2bf2c80 (local branch only; landing via Git Data API per the NO-SPARSE-COMMIT LAW).
- CAW payload copied verbatim into the checkout + validated: assets/creation/wwe2k26-caw-catalog.json (JSON valid), src/data/caw2k26.ts (imports OK), tools/caw2k26/decode_jtables.py (compiles), tools/caw2k26/README.md, docs/2K26-CAW.md. One exec interrupted mid-copy — verified nothing copied, retried in smaller steps. CREATION_SUITE.md addendum applied (2 edits: §5 2K26 bullet + status-table row; +9 lines — the ONLY modification in the PR). Did NOT commit the addendum file, CreationSuite-2K26-WIRING.md, vm-data/ (131 game binaries), or preview/.
- 54-category mapping extracted as a compact JS literal by script (categories.js, 3,486 B) — not hand-typed.
- Wrote BANNON_2K26_CREATION.html (724 lines): CAS hub (24 screens from the real CAS_Screens.jsfb strings), 54 categories, 12 morph regions incl. the 6 NEW sliders (back, buttocks, armsUpper, armsLower, legsUpper, legsLower) writing real DNA shape keys, the UNLOCK (openEditor on ANY model via bindEditTarget → sculpt editor → GNM Face Lab → DNA save), hair (31 styles + two-tone + facial hair), attire slots, other creators routed (arena/show/moveset/move/entrance/suite), other-games parts folded in. Panel z-index 100001. No GLBs wired (flipped-UV flag).
- Wrote append_bricks_creation.py (real markers, distinct filename), 2 registries (wwe2k26-creation-unlock.json, bannon-creation-parts-other-games.json), 3 docs (2K26-BOLTIN-CREATION.md, UNLOCK.md, COMMUNITY_SOURCES.md with evidence labels).
- Test: test_bricks.cjs — 43/43 PASS. Two failures on the first run, both fixed properly: (1) panel kit used querySelector for the body host — refactored to closure-stored references (more robust, no stub hack); (2) test assumed catalog.categories — the catalog's real shape is jtables[] (54) + body_morph_regions[] (12); test now verifies brick categories + morph regions byte-equal to the catalog.
- Harness: harness.template.html + build_harness.py + shoot.cjs (same pattern as modes). 9 harness shots at 412×915, no page errors, all look-checked by me. 3 real-engine shots (local-append capture, 52 s): the brick loads live in the real engine, status() reports all 11 hooks — bindEditTarget/openGnmFace/openCawFront/openMovesetLib/openCreationSuite/modelSources live; dna/applyHair/restyleFighter show false ONLY because the file:// capture breaks the engine's THREE load (all three verified present in BANNON_v150.src.html by grep: BANNON_DNA 10 hits incl. save at 6797, applyHair 4 hits, restyleFighter 6 hits incl. def at 6708). Real-engine unlock picker falls back to 'BANNON' (roster never initialized in the broken file:// engine) — noted honestly in the doc; harness shot shows the real roster picker.

## Landing — CREATION PR DONE (2026-11-21 ~00:52 EST)
- Gitleaks clean on all 30 files (1.3 MB payload).
- Staged explicitly by path into gitleaks-stage-creation/ (30 files; modes files still untracked in the checkout were NOT included; tools/caw2k26/__pycache__ excluded). Stage verified byte-identical to the repo files via diff.
- Landed via Git Data API (land_creation.py, first attempt clean): branch muse/2k26-boltin-creation, commit 14f8f1958b7c3991bcc89d68fa987010439f6cdb, **PR #210** https://github.com/mhvnsnt/Bannon/pull/210 — open, mergeable: true, mergeable_state "unstable", +4,551/−0, 30 files (29 added + 1 modified: docs/CREATION_SUITE.md +9/−0), 0 deletions. Base muse/web-upgrade @ 2bf2c80 unchanged.
- FLIPPED-GLB FLAG (PR #198): no GLBs wired in the creation PR — models as data/references only until the re-converted set lands. Recorded in the creation doc + UNLOCK.md + PR body.
