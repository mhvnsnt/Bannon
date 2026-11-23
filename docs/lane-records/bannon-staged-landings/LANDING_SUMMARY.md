# Staged Payload Landings — Summary

Date: 2026-11-20 ~18:05–18:20 EST. Task: land the UI themes + menu layouts
staged payloads via the Git Data API (no git fetch/push/commit — the
execution-risk flag fired on both lanes at git fetch).

## Results — BOTH LANDED, both verified live

### PR #181 — UI themes v2
- https://github.com/mhvnsnt/Bannon/pull/181
- Branch `muse/ui-themes` @ `620028aa432cee98bf5830c445829ea386eed11b`
  (base `muse/web-upgrade` @ `2bf2c80ef78430da48fb801d4ad70f38714be147`,
  re-verified via API at landing time; base tree
  `e79b804b1aa181b1429ec776202ae781493ff156`)
- 7 files, +2184/−0, open, mergeable: 5 added (brick, injector, No Mercy
  menu PNG, UI_THEMES.md, UI_PULL_INVENTORY.md) + 2 modified (both HTML
  files, brick injected).
- Verification: all 7 remote tree blob SHAs match local `git hash-object`
  exactly. Head SHA matches. Zero deletions.

### PR #182 — Menu layouts v1
- https://github.com/mhvnsnt/Bannon/pull/182
- Branch `muse/menu-layouts` @ `d273a0b147aafd003fd59c6f8375a636aa9a7c3d`
  (same base, re-verified)
- 22 files, +1785/−0, open, mergeable: 20 added (brick, injector, DESIGN.md,
  WORKLOG.md, 16 evidence PNGs) + 2 modified (both HTML files).
- Verification: all 22 remote tree blob SHAs match local `git hash-object`
  exactly (the one diff line in the comparison was the `evidence/` directory
  tree entry, not a file). Head SHA matches. Zero deletions.
- The menu HTML was injected from the PRISTINE base (0 UI-themes BEGIN
  markers; the single "BANNON_UI_THEMES" string is a comment inside the
  MENU_LAYOUTS brick source itself). Both PRs modify the HTML files
  independently — the deploy coordinator resolves the merge (keep both bricks).

## Flag / incidents
- The execution-risk flag did NOT fire on any API step for either payload.
- One service restart hit the menu-layouts landing mid-run (exec
  dispatched, never completed). Checked state before retrying: no branch
  ref, no PR created (only possible orphan blobs). Re-ran cleanly; PR #182
  is the only result.

## Gitleaks (mandatory scan, gitleaks 8.21.2)
- Payload 1: 52 findings, ALL `generic-api-key` in the two engine HTML
  files at lines ≤40030; ZERO in the new payload files. The injected brick
  block sits at lines 65083+ / 62395+. A scan of the PRISTINE base HTML
  (no injection) returns the exact same 52 — all pre-existing, same as the
  crowd lane's finding for PR #177.
- Payload 2: same 52, same files, max line 40030; ZERO in the 20 new files.
- Reports: `gitleaks-ui.json`, `gitleaks-menu.json`, `gitleaks-base.json`.

## Method notes
- Base HTML came from the local clone `~/workspace/bannon-upgrade/`
  (on `muse/menu-layouts` @ 2bf2c80e, clean) — verified its HTML blob SHAs
  match the remote base tree exactly before injecting. Injection ran in
  staging dirs (`stage-ui/`, `stage-menu/`) with the repo layout, NOT in
  the clone — the clone was never modified and is still clean at 2bf2c80e.
- Landing script: `land_via_api.cjs` (generic, config-driven; adapted from
  the crowd lane's proven script). Configs: `config-ui-themes.json`,
  `config-menu-layouts.json`. Results: `LANDING_RESULT_muse_ui-themes.json`,
  `LANDING_RESULT_muse_menu-layouts.json`.

## Cleanup (verify-then-delete)
- `~/workspace/bannon-menu-layouts/` — FULLY DELETED (9.6M). Every file of
  value was hash-verified in PR #182 first: all 16 evidence PNGs, DESIGN.md,
  WORKLOG.md, brick all MATCH repo-files/; test/ is a duplicate of repo
  content per the lane's plan step 11.
- `~/workspace/bannon-ui-pull/` — PARTIAL. Deleted verified duplicates only:
  repo-files/, brick/, test/, INVENTORY.md (SHA matches PR copy), assets/
  (PNG SHA matches PR copy), capture_themes.cjs. KEPT (14M): evidence/
  (15 look-check screenshots + sbs/ + v1/), inventory/ (4 detail files),
  DESIGN.md, WORKLOG.md, LANDING_PLAN.md — these are NOT in PR #181, so
  verify-then-delete keeps them. RECOMMENDATION: land the evidence +
  detail docs in a follow-up commit on `muse/ui-themes` (the PR body
  references the 15 screenshots as proof), then delete the rest; or the
  parent's call to delete as-is.
- My stage dirs deleted. This workdir keeps only the small record (388K).

## Open for the parent
- Both PRs vs `muse/web-upgrade`, NO merges (Mars reviews first).
- Deploy coordinator note: #181 and #182 both touch the two HTML files
  from the same base — merge keeping BOTH bricks (UI_THEMES then
  MENU_LAYOUTS order per the injectors).
- UI evidence follow-up (see Cleanup above).

## Follow-up — UI themes evidence + docs (2026-11-20 ~18:35–18:45 EST)
- **LANDED + VERIFIED LIVE.** Second commit on `muse/ui-themes`:
  `2395b3120bea15d965ec23cb09c4a700a8430d5c` (parent `620028aa`, tree
  `4c65535170b43f8953240fe629a2e91d295c67a7`), fast-forward only, no new PR.
- PR #181 now: open, mergeable, **2 commits, 38 files, +5422/−0**
  (7 original + 31 follow-up).
- 31 files landed under `docs/ui-themes/`: DESIGN.md + WORKLOG.md,
  evidence/ (15 look-check screenshots: 7 menus + picker + 7 HUDs),
  evidence/sbs/ (3 side-by-sides), evidence/v1/ (7 superseded v1 shots),
  inventory/ (4 detail files). All status `added`, zero deletions.
- Verification: all 31 remote blob SHAs match local `git hash-object`
  exactly (31/31 vs `file-shas-ui-followup.tsv`); original 7 files still
  present; `docs/ui-themes/` did not exist on the branch before (404),
  so all 31 are pure additions, no collisions. Gitleaks 8.21.2 re-run on
  the stage dir: clean (`[]`, `gitleaks-ui-followup-rerun.json`).
- No execution-risk flag fired on any API step.
- Incidents: first follow-up attempt died in a daemon restart ~18:30
  before landing anything (head stayed 620028aa); this respawn re-verified
  state first (head + PR commits + all 31 staged SHAs) and re-ran cleanly.
  A foreground run was killed by the 180s tool timeout mid-blob-upload
  (orphan blobs only, ref untouched); the background re-run completed in
  ~194s.
- Cleanup: `~/workspace/bannon-ui-pull/` FULLY DELETED (14M) — all 31
  source files hash-verified against the landed SHAs first (31/31).
  `LANDING_PLAN.md` (the original staged-payload plan, not in the PR)
  preserved here as `LANDING_PLAN_ui-themes-original.md`. Stage dir +
  `.api-tmp/` deleted. This workdir is now record-only (184K).
- Script: `land_followup.cjs` + `config-ui-themes-followup.json`; result:
  `LANDING_RESULT_muse_ui-themes-followup.json`; run log:
  `land-followup-run2.log`.

## Follow-up — Build queue Trap Shinobi correction (2026-11-20 ~19:21–19:24 EST)
- **LANDED + VERIFIED LIVE.** Second commit on `muse/build-queue`:
  `33a97f788f596773f39521e017c4dd24b3054ff1` (parent `68665ea5`, tree
  `707fe4c1ef86bb9d7cce5be63ecee4007cea2d5a`), fast-forward only, no new PR.
- PR #183 now: open, mergeable, **2 commits, 2 files, +481/−0**.
- Mars's correction (~19:19): Trap Shinobi is NOT Steve Urkel — same NAME
  as the actor (Jaleel White) only. The NINJA form is the real character
  and the default; a Urkel model is a stand-in second attire only, IF a
  good high-level model is found — found-only, never built (no Tripo3D
  Urkel). Both docs rewritten accordingly (BUILD_QUEUE.md: new order,
  status row, section 1, next-steps item 4; HUNT_LEADS.md: Urkel section
  now "STAND-IN ONLY").
- Verification: head + parent exact; both remote blob SHAs match local
  `git hash-object` exactly (2/2); zero deletions. Gitleaks 8.21.2 clean
  (`gitleaks-buildqueue-correction.json`). No execution-risk flag fired.
- Script: `land_followup.cjs` + `config-buildqueue-correction.json`;
  result: `LANDING_RESULT_muse_build-queue-correction.json`; run log:
  `land-buildqueue-correction.log`. Stage dir + `.api-tmp/` deleted.

## Auto-rig Cain + Vain (2026-11-21 ~05:30–06:15 EST)
- **LANDED + VERIFIED LIVE. PR #207** — https://github.com/mhvnsnt/Bannon/pull/207
  (branch `muse/auto-rig-cain-vain`, vs `muse/web-upgrade`, open, mergeable,
  **2 commits, 63 files, +2936/−0**).
- Commit 1 `57a905e1` (57 files): 5 rigged GLBs (meshopt, ~22–24 MB each) at
  `assets/characters/cain_elias/cain_elias_attire01_rigged_wh.glb` +
  `vain_abel/vain_abel_attire0N_rigged_wh.glb`; pipeline (14 files) under
  `tools/rigging/auto-rig/`; docs + 31 evidence files under
  `docs/model-mapping/auto-rig/`. Verification: 57/57 remote blob SHAs match
  local `git hash-object`; head SHA matches; zero deletions. Gitleaks clean.
- Commit 2 `71da3e18` (7 files, follow-up): Vain a2 + a4 Blender pose renders
  + pose logs + updated PIPELINE.md. Verification: 7/7 blob SHAs match.
- Incidents: first landing attempt failed 401 — the inline `bash -c` launch
  mangled the PAT (`tr -d` with a mis-quoted `\x27` stripped x/2/7 chars
  from the token). Fixed by launching from a script FILE (`land-auto-rig.sh`,
  same quoting as the working pre-check). Two compress_all.sh runs overlapped
  once (a stale run survived a relaunch) and interleaved the Cain round-trip
  log — the file itself was fine (passed cleanly twice); re-checked solo.
- Scripts: `land_via_api.cjs` + `config-auto-rig.json` + `land-auto-rig.sh`;
  follow-up: `land_followup.cjs` + `config-auto-rig-followup.json` +
  `land-auto-rig-followup.sh`. Results: `LANDING_RESULT_muse_auto-rig-cain-vain.json`
  (+ `-followup.json`). Stage dirs deleted after verification.
- Cleanup (verify-then-delete): workdir `~/workspace/bannon-auto-rig/` plain/
  (833M) + out/ (351M) + compressed/ (110M) deleted — all content is in PR
  #207 (compressed GLBs) or regenerable from it (plain outputs via the landed
  pipeline + repo twins). Scripts/docs/logs/evidence kept.
