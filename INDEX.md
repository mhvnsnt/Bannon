# Land-all landing pack

Updated: 2026-11-22. 129 docs in docs/ (was 128), 18 verified bricks in tools/,
8 registries alongside them, plus APPEND_FIX.patch + APPEND_FIX_TEST.py at pack root.
Intended branch: muse/land-all-bannon-docs-bricks -> muse/web-upgrade.
CHECKPOINT first, never push to main directly, no force.
Blocker: no GitHub login in sandbox (gh auth status: not logged in;
git ls-remote fails with 'could not read Username'). Owner token / VM key needed.
See bannon-all-md-landed.md for the full record.

## What is in this pack (2026-11-22)

- docs/ — 129 bannon-*.md records (128 original + bannon-show-mode-systems-100.md,
  the 28-system show/mode wiring table with the Tier 0 + Sdb + Universe +
  MatchCreator + Island-enable first batch).
- tools/ — 18 HTML bricks, all node --check PASS (19 script blocks, re-verified
  2026-11-22), in 7 lane dirs (weapons-cages-mitb, diving-finishers, comebacks-multiman,
  fill-gaps, hidden-assets, moveset-creator, rings) + 8 JSON registries
  (819 hidden props, 35 moveset-creator moves, 137 mod-move clips, 40 community
  features, 91 precracked sources, removed match types, hidden-props wired, free tools).
- APPEND_FIX.patch — ready-to-apply append fix: marker() exact-marker table
  (old filename-derived marker matched NOTHING in the live engine and would
  double-append the 5 live bricks) + BRICKS grows 5 -> 22 (TIER0 + 16 pack bricks)
  + TIER0 brick first-line fix + WHOLE_DIRS additions. Hunks A/B/D verified to apply
  with git apply against a reconstruction of the quoted repo text; hunk C (TIER0
  first line) needs the sed fallback in the patch preamble (source doc ellipsis).
  VM lane must check the real @@ line numbers first (grep -n BRICKS / def marker /
  WHOLE_DIRS) — this environment's git/patch do not offset-search.
- APPEND_FIX_TEST.py — isolated marker-logic test, stdlib only, exit 0, all checks
  PASS (2026-11-22): old marker misses 5/5 live bricks (bug reproduced); new marker
  finds 5/5 (no double-append); TIER0 old header missed by both markers, fixed header
  found; 16 new-brick markers verified in the pack files (1 known 2-variant exception:
  two BANNON_DIVING_FINISHERS.html copies — only tools/diving-finishers/ is listed in
  BRICKS); append-once / skip-on-rerun proven for all 17 newly appended bricks.
  Run from this pack dir (check (d) needs tools/ beside the test).

## Clips — pointed at, not copied (135 decoded clips)

The 135 decoded mod-pack clips are NOT in this pack (213 MB — too large for a text push).
Location: ~/workspace/bannon-modded-move-packs/decoded/raw/ — 135 clip JSONs +
clips-manifest.json (136 files, 213 MB); verification-report.json: 135 unique clips,
137 rows covered, 135 passed, 0 failed, worst quaternion-norm deviation 3.33e-16;
manifest decoded/clips-manifest.json: 137 rows, 135 unique files, 146,488,116 B.
Landing: branch muse/all-animations-mod-moves -> muse/web-upgrade, CHECKPOINT first,
into assets/moves/2k26/clips-animit/ + manifest refresh + add the dir to BOTH deploy
lists (APPEND_FIX.patch hunk D already adds it). Full clips record:
docs/bannon-show-mode-systems-100.md §4. Also in hand: 97 landed AnimIT clips
(26 motions, 71.1 MB) + 150 baked STUDIO clips (PR #352, merged to web-upgrade);
only 1 clip plays live in a match (chop 4662).

## Scores (do not quote without the method)

- Show/mode systems: structure 12/28 ≈ 43%, values decoded + wired + playable 0/28.
- Append: A0 DONE — the 5 append_bricks.py bricks ARE live on main @ eb352e4
  (BANNON_v150.html 5,614,597 B, SHA 70752044…, 223 window.BANNON_*), plus
  Create-Show, Create-Arena, Shows, GodWithin Island, Sdb brick. Still NOT appended:
  modes x4, creation x1, TIER0, all 16 pack bricks — that is what this pack lands.
  "0% appended" is stale; "0/28 at score 2" stands until a fresh phone_play census.
- GLB assets (207 files, ~597 MB) are NOT in this pack — needs git LFS / Releases / VM push.

## Next steps on a git-authed machine, in order

1. Owner supplies the token / VM key. 2. Clone mhvnsnt/Bannon, checkout muse/web-upgrade
   (head 2ce41ce0 or later), create branch muse/land-all-bannon-docs-bricks, CHECKPOINT
   first. 3. Copy docs/ into docs/, tools/ into tools/, registries into their asset paths;
   GLBs via LFS/Releases/VM push (not a text push). 4. Apply APPEND_FIX.patch (check @@
   line numbers first), copy the 16 pack bricks into tools/bricks-2k26/, run the three
   append scripts in order, grep-verify every marker exactly 1 per engine file, run
   harness gates (test_show_logic.cjs 48 checks, test_brick_logic.cjs, Island BFS 127/127).
   5. Add the same asset dirs to scripts/bundle_apk_assets.cjs by hand. 6. Open PR to
   muse/web-upgrade, then to main under the owner standing instruction (branch, PR, merge,
   no force). 7. Land the 135 clips (muse/all-animations-mod-moves), redeploy, fresh
   phone_play census + report.json, re-score the 28 systems.
