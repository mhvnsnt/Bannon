# Lane i4g — COMMENTARY DESK FIX (6th resume)
Started 2026-11-22 ~16:24 EST (21:24 UTC). Prior lanes i4/i4b/i4c/i4d/i4e/i4f killed by daemon restarts.
Checkpoint after EVERY step.

## Step 1 — Verify fetched files vs LIVE head (DONE 21:2x UTC)
- Live head muse/web-upgrade = 3e65f2ab738e2092cc42db92bf7c7c60ca4258ad (2026-11-22T21:10:53Z)
- Fetched head was e2ed13ea (20:51 UTC). All 5 files VERIFIED LIVE by contents-API SHA:
  - BANNON_v150.html 72ebf50cde5c 7,967,036 B — LIVE
  - BANNON_v150.src.html fb5bafea4236 6,968,945 B — LIVE
  - assets/data/commentary_teams.json 348fd4da682f 20,354 B — LIVE
  - tools/hosting/build_deploy_tree.py f379b43c4484 9,843 B — LIVE
  - scripts/bundle_apk_assets.cjs 09e514283d8b 12,196 B — LIVE
- No re-fetch needed. HEAD_FETCH.json still accurate for file SHAs; head pointer moved.

## Step 2 — FIXED module verified vs live JSON (DONE)
- desk_module_FIXED.html (19:52 UTC) diff vs old module: ONLY the seatDefs normalization
  (bannon_key->key, working_label->label, model_url->url, height_m->height, switch passthrough).
- Live JSON seats: MICHAEL_COLE (2k26/michael_cole/default_attire.glb, 1.75),
  CODY_CALLAHAN (CODY_sober_repaired.glb, 1.84, switch attires sober/stressed with id+url),
  COREY_GRAVES (2k26/corey_graves/default_attire.glb, 1.85). All normalize correctly;
  switch shape matches module's applySuit/switchSuit (filter by a.id===D.suit).
- _ash_brutal still unassigned; _cody_rule confirms CODY_CALLAHAN != Rhodes charId 1025. No JSON change.

## Step 3 — Deploy-rule check (DONE — NO folder add needed, verified by simulation)
- #355 rule covers RUNTIME-BUILT paths. Here the JSON path AND all 4 desk GLB URLs are
  LITERAL in the engine HTML (fetch('assets/data/commentary_teams.json') + FALLBACK_SEATS).
- Simulated both tools' scans against the spliced BANNON_v150.html:
  build_deploy_tree.py REF_RE matches all 5 paths; bundle_apk_assets.cjs JSON matchAll
  matches the JSON; GLBs literal in HTML (APK wired-model scan picks them up).
- assets/data is ~9 MB direct children + 4 subdirs (cpu_logic, godwithin, wazacraft,
  wwe2k26-sdb) — adding the whole dir to WHOLE_DIRS would ship reference/audit data
  the game doesn't need. NOT added; the file already ships. Decision recorded for coordinator.

## Step 4 — Splice (DONE)
- splice_fix.py OK: BANNON_v150.html 7,967,566 B blob bab1f2935a6392e64fcf5516a7ddb29e25545ce0;
  BANNON_v150.src.html 6,969,475 B blob 1de8e77122999d0d6a698fbace5656a43e64dacd.
  Old line gone, fix marker exactly 1x per file.

## Step 5 — Push + PR (DONE)
- New branch muse/working-game-commentary-desk-fix (was free, 404 check).
- Base re-verified at push time: head 3e65f2ab, both base SHAs OK.
- Commit 8edd486d7c9001d796a11d08306e89e683fe52ae (tree 3332c3aa68f2);
  blobs bab1f2935a63 (v150.html) + 1de8e7712299 (v150.src.html), both verified on origin.
- PR #387 https://github.com/mhvnsnt/Bannon/pull/387 — open, base muse/web-upgrade.
  mergeable=None at create time (GitHub still computing) — re-check below.
