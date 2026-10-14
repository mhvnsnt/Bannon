# HOW TO CONTINUE: Bannon playtest perf/overlay fixes (PAUSED 2026-10-14 ~4:10 PM CT, owner request)

Branch: `fix/perf-lazy-clips-debug-flag-version-stamp`. No PR has been opened and nothing is merged. bannon.pages.dev has not been redeployed.

## Done on this branch (all in BANNON_v150.html, additive only)
- `window.BANNON_DEBUG` flag (`?debug=1` turns it on and it sticks via localStorage; `?debug=0` turns it off). CSS hides ROADMAP, SENSES, MOVES, ANIMS, AUTOPILOT and ver-badge in the player build.
- `window.BANNON_STAMP` placeholder `__BANNON_STAMP__`. The build badge, ver-badge and document.title read it. The FPS readout shows only in debug.
- Boot phase "loading move clips" no longer waits on clips being resident.
- BANNON_COMBAT_MOCAP prefetch of every mapped capture now runs only in debug or with FBX_LOAD_ALL. BANNON_WARM warms only the two fighters' slot clips at the bell (combat map only in debug).
- An end-of-file `BANNON_PLAYER_BUILD` script does three things:
  - Puts loadClipFor behind a queue with 3 in flight. A slot frees after 2.5 s so it can't deadlock.
  - Renders the scene at about 10 fps while gameState is 'menu'.
  - Re-asserts the single version label.

## Stop point / next steps
1. Still left at three spots: `<title>BANNON v151 ...</title>` (line ~253), `'BANNON — FIGHTER '+_V` (~32056) and `'BANNON — FIGHTER v119'` (~37656). Point all three at `window.BANNON_STAMP`.
2. Add `tools/build_web.sh`. It should sed `__BANNON_BUILD__` to the commit count and `__BANNON_STAMP__` to "build N · sha", writing to `_site/index.html`. Also add the same stamp sed to `.github/workflows/pages.yml` and `android.yml`.
3. Measure before and after with /workspace/bn/m/measure.cjs (playwright, routes the live index to the local HTML). Collect boot ms, heap, menu FPS, clip fetch count and FIGHT crash, plus JPGs. The before run was interrupted, so no numbers yet. Keep to one light headless run.
4. Open the PR, run gitleaks, check the deletion diff is empty, add a WORKLOG entry, and merge once CI is green.
5. Deploy: build `_site`, add assets/{vendor,js,models,moves,audio,customizer,ring,tron,fonts,icons} (about 1.1 GB, leave out mocap), then `npx wrangler pages deploy _site --project-name bannon`.
6. Then the expanded scope (separate PRs):
   - docs/PROCEDURAL_AUDIT.md
   - GLB arenas, ring, crowd and characters, plus GLB-rendered card portraits, with procedural kept behind a "Legacy (prototype)" toggle that defaults to OFF
   - CREDITS
   - before/after JPGs
