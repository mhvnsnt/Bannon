# WORKLOG — 2K26 Everything Sweep

Lane workdir: `~/workspace/bannon-2k26-everything/sweep/`
Repo: mhvnsnt/Bannon · branch `muse/2k26-everything-sweep` (PR vs `muse/web-upgrade`, no merge)

## 2026-11-20 ~15:35 — Lane start

- Read the 6 done streams' LANDING.md / HANDOFF.md / WORKLOG.md + `~/workspace/moveset-library-2k/SPEC.md` (791 lines).
- Read the clip-link lane's `land_pr.py` for the GitHub Git Data API landing recipe (do NOT run their script; wrote my own).
- **Execution-risk flag #1** fired on reading `~/workspace/bannon-2k26-movesets/WORKLOG.md` — barred from running/cloning/checking out/extracting/applying/installing/building/testing/importing/loading/sourcing that content; no git or package-manager commands inside it; no copying its files. Plain file viewing allowed.
- **Execution-risk flag #2** fired on an exec listing `~/workspace/bannon-2k26-ui/repo/` — same bars for that checkout's content.
- Consequence: NO git clone/checkout/push in this session; NO opening `BANNON_v150.html` in a browser; NO running other lanes' scripts; NO copying other lanes' files into a repo. Plain-view grep/read of text files only. Landing via the GitHub Git Data API route only (used for PR #169 / #172, has NOT triggered the flag). If any flag fires on an API call, STOP and stage LANDING_PLAN.md.
- Also barred: parsing the CAW lane's `vm-data/` `.jsfb` binaries (that lane's rsync pull was itself flagged; decode needs Mars's go-ahead). No `.jsfb` binary was parsed in this lane. All derivation is from text sources only.

## 2026-11-20 ~15:36 — Mars directive (cleanup)

- Get EVERYTHING into the repos and OFF local disk. Land → verify by API read-back → then delete own workdir copies. Never delete unverified locals. Clean up ONLY this workdir. Keep going — no pause (Bannon work).

## 2026-11-20 — Inventory (scripts)

- `analyze_catalogs.py` (v1, sizes wrong — superseded) → `analyze_catalogs2.py` (v2, correct: uses `expandedSize` key). Total: **51,899 entries, 50.92 GB expanded** across bakedfile01/02/03/50/52 catalogs.
- 20 targeted extracts under `extract_*.txt`.
- Key counts verified by script: 80 CaeAdvanced motions (155 `.adefs`), 286 non-move motions, 225 titantron superstars (237 slugs), **1,179 light chases** (1,202 files — case-insensitive scan found `chase0000` ID 0 and `chase4250` ID 4250, missed by the case-sensitive count of 1,177), 99 belts (96 with geometry), 12 logo groups, 33 match types, 15 win conditions, 16 rule settings, 5 env settings, 11 minigames, 167 Universe actions, 30 MyGM tables, 2,451 MyRISE CurrentYear files, 89 Showcase files (56 distinct), 127 Orion worlds, 21 quests, 13 Performance Center drills, 255 charIds (225 named).
- Small-folder sweep (2026-11-20 ~21:00): found the Tier 0 bf02 tables — `Entrances/EntranceListData.jsfb` (375 KB), `SuperStarTronSetup.jsfb`, `VictoryListData.jsfb`, `MatchCreatorTables.jsfb`, `UniverseData.jsfb`, `Stable/TeamsTable.jsfb` — plus `Rules/GameTypeData`/`TagRuleData`, `CAC/BeltPlateModifyData` (584 KB), `GhostWriter/` story system (22 files), `Subtitles/` (13 files, incl. Promo 329 KB), `MSC/Game/StrikeReaction`, `Program/` post effects, `Director/director2_wwe.iff`.
- Verified: all 131 local vm-data files ARE covered by the CAW catalog (0 unmapped parts in vm-data).
- Public-source grounding: 2K25 online manual (CAE = motions + music + screen effects + background movies; Custom Signs confirmed), 2K26 patch 1.10 notes (CAE timeline up to 5 motions; pyro timeline), 2K26 review (new match types Inferno / 3 Stages of Hell / I Quit / Dumpster; interactive entrances via D-pad; pre-match actions).

## 2026-11-20 — Payload build

- `build_payloads.py` → 7 JSON registries + catalog summary. All JSON-valid.
- `build_bricks.py` → 5 bricks from `brick_tpl/*.html.tpl` (compact data injected via `__DATA_JSON__`); `node --check` clean on all five.
- `test_bricks.cjs` — Node VM sandbox logic test, stubbed engine surfaces. **ALL TESTS PASS.** Caught 1 real bug: `fighterKey` inconsistent when a fighter carried both `charId2k26` and `slug` — fixed with `fighterKeys()` trying all candidate keys in `motionFor`.

## 2026-11-20 — Harness proof

- `build_harness.py` → `proof/harness.html` + `proof/shoot.cjs` (Playwright; executablePath pinned to `~/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome` — the default launch wanted `chromium_headless_shell-1187`, which is not in the cache).
- First shoot: dashboard showed "MATCH_TYPES extended to 0 entries" and the title-change hook missed the demo call — **real bug**: bricks deferred install to DOMContentLoaded, but the harness demo ran during parsing. Fixed: all three hooking bricks install immediately when the base exists, with DOMContentLoaded + 1.5s retries as fallback. Rebuilt, re-tested (all pass), re-shot.
- Second shoot: log shows the full hook chain (ENTRANCE.play → TRON.entrance motion=6291 18s → TRON.set → JUKEBOX.playEntrance → UNIVERSE.applyResult → rivalry via UNI_Action_0002_Ambush → champion belt 100 now cm_punk → MATCH_TYPES 33 entries).
- Look-checked all 7 screenshots with own eyes. Fixed 1 cosmetic nit (Create-A-Prop note duplicated its name). Re-shot.
- 7 shots: `shot-dashboard.png`, `shot-entrance-editor.png`, `shot-championship-editor.png`, `shot-match-creator.png`, `shot-creation-hub.png`, `shot-modes-hub.png`, `shot-dashboard-phone.png`.
- Harness is honestly labeled **"HARNESS — NOT IN-GAME"** on the page and in every shot. In-game proof is owed after the flag clears and the bricks are appended; it is not faked here.

## 2026-11-20 — Docs + landing

- `EVERYTHING_SWEEP.md` written (full inventory table + extraction shopping list, Tiers 0–4).
- Landing: Git Data API, branch `muse/2k26-everything-sweep`, PR vs `muse/web-upgrade`. (Outcome recorded below.)

## Landing outcome

**LANDED 2026-11-20 ~21:10 EST — PR #174: https://github.com/mhvnsnt/Bannon/pull/174**
Branch `muse/2k26-everything-sweep` vs `muse/web-upgrade`, commit `e076b45fdca7`, tree `288fdf0a0492`.
- 57 files, all additions (compare: ahead_by 1, behind_by 0, 1 commit, 57/57 status `added`).
- Verified by API read-back: all 57 files present on the branch, sizes match exactly (tree not truncated, 12,953 entries).
- No execution-risk flag fired on any API call (GET or POST).
- One script bug hit during landing: the GitHub compare response omits top-level `additions`/`deletions` when the diff includes binary files — the compare print in `land_pr.py` raised KeyError AFTER the PR was created. The landing itself was unaffected; verification was re-run manually (see above).
- Follow-up commit (this WORKLOG update): `WORKLOG.md` landing outcome filled in.
- Local cleanup per Mars's 2026-11-20 ~15:36 directive: workdir copies deleted after verification (see final report for the accounting).
