# Bannon — all verified game material, landing record

Date: 2026-11-22 evening – 2026-11-23 ~01:30 UTC. Repo: mhvnsnt/Bannon (private).
Identity verified: GitHub user mhvnsnt (id 197314870). Starting main: eb352e4 (PR #357 merge).
Ending main: 158a088f0c45cc78914ff378804498ea0cf179e0 (PR #413 merge).
Rule followed throughout: branch → PR → merge, never push to main directly, no force.
CHECKPOINT first: ~/workspace/bannon-batch1-staging/CHECKPOINT.md was read before any push
(root listing did not show CHECKPOINT.md at top level; it lives in the batch-1 staging dir).

## What landed and merged to main — 638 files, 5 PRs

| Batch | Branch | PR | Merge commit | Files | Bytes | Commits |
|---|---|---|---|---|---|---|
| 1 | muse/big-batch-1-2k26-land-2026-11-22 | #402 | fc6d6b566ed603e7a2883804150961ee9311a235 | 422 | 8,934,674 | 5 (947ec0d4, 672bd809, 09114656, 6b98d0ed, 5c6a1d8a) |
| 2 | muse/big-batch-2-2k26-land-2026-11-22 | #404 | fae70b2f70d1219062bf1d8d58bddb5e0b1152ab | 32 | 636,385 | 1 (735b1e85) |
| 3 | muse/big-batch-3-2k26-land-2026-11-22 | #405 | 24480739b634f87bfa6efb3efd4fad524763788f | 53 | 1,050,101 | 1 (bc952fee) |
| 4 | muse/big-batch-4-2k26-land-2026-11-22 | #410 | 4954e7fa07090bbceb1990d253f8f823a9179d5b | 106 | 3,068,376 | 2 (06b1a3ad, 2f1a9cf1) |
| 5 | muse/big-batch-5-2k26-land-2026-11-22 | #413 | 158a088f0c45cc78914ff378804498ea0cf179e0 | 25 | 1,237,279 | 1 (e04649c7) |

Batch 1 was pushed by a parallel lane on the same branch while this lane was
verifying it; this lane verified its contents on the branch (docs/ 309 entries =
176 existing + 133 new; propsets 53), confirmed PR #402 open, and confirmed it
merged. Batches 2–5 were pushed, PR'd and merged by this lane.

### Batch 1 — docs, bricks, registries, created arenas, branding manifests (422)
- docs/ (133): 2K26-to-100% audit, show-mode systems (28 systems), Universe/GM/Career,
  story-mode design (136 book matches), hidden props/arenas/systems catalogues,
  Tier 0 / Sdb records, ring-kit and rebrand records.
- tools/ (121): 18 HTML bricks + 9 JSON registries (819 hidden props, 35 moveset-creator
  moves, 137 mod-move clips, 40 community features), 4 JS mode bricks (Universe sim,
  GM season engine, Career mode, GodWithin Island), show-mode bricks, ring N-sided brick,
  weapons/cages/MITB, diving finishers, comebacks/multiman.
- tools/created-arenas/ (84): 16 arena JSONs, 11 .showprofile shows, 53 propsets,
  picker + lighting HTMLs, arenas map + creator picker data.
- assets/branding/ (164): INDEX.md + 163 per-image JSON manifests (text only).
- Root (4): CHECKPOINT.md, INDEX.md, APPEND_FIX.patch + APPEND_FIX_TEST.py.

### Batch 2 — newer records + Universe/GM build scripts (32)
- docs/ (20): 19 records not in Batch 1 (all-md-landed, arenas audit + lighting build,
  audit lane C, created-arenas/shows wiring, decode-verify, live-check, models fighting
  wiring + inventory, real-2K26 audit/standins/files-only/locked-budget/replacements,
  shinobi upgrades + vs-2K26 arena/audit, show-mode audit-28/play/wiring) + one update:
  bannon-show-mode-systems-100.md 21,993 → 22,518 B (newer consolidated record, 2026-11-23).
- docs/handoff-push/CHECKPOINT.md: handoff checkpoint kept under docs/handoff-push/ so
  it does not clobber the root CHECKPOINT.md Batch 1 landed.
- tools/universe-gm-rosters-shows/ (11): WIRING_NOTE.md, rosters-from-books.md, build/verify
  scripts, test_bricks.cjs, images/INDEX.md. The 4 big bricks were byte-identical to
  Batch 1 tools/show-mode/ copies — not re-pushed.
- 4 files byte-identical to Batch 1 copies were skipped (percent-to-100,
  arenas-show-worthy-lighting, career-gm-universe-100, universe-gm-rosters-shows).

### Batch 3 — show-mode extracted live bricks + wiring (53)
- tools/show-mode-play/ (25): 23 JS bricks extracted from the live engine (fighter moveset
  roster, jukebox, universe, story, career, godwithin, promotions, environments, training
  minigames, cards/myfaction, life, create-show/arena 2K26, SDB, CAW parts, clips, island
  content, championships, match types, systems data, modes+island, 7 weekly shows) +
  bricks_manifest.json + extract_bricks.cjs.
- tools/show-mode-wiring/ (28): DIFF_SUMMARY.md, README.md, RUN_SHEET.md, append_bricks*.py
  (4 scripts), build_deploy_tree.py, bundle_apk_assets.cjs, test scripts, fixtures/ (8 Tier 0 /
  championship / match-type / universe JSONs), orig/ (5), patches/ (4).
- Skipped: BANNON_SHOW_MODE_WIRING.html + BANNON_HIDDEN_ASSETS.html (byte-identical to
  Batch 1 tools/show-mode/ copies).
- Note: the append/build scripts here are reference copies under tools/show-mode-wiring/ —
  they do NOT overwrite the live tools/deploy scripts.

### Batch 4 — fill-gaps clips + models-perfected + move packs + rings/arenas (106)
- tools/fill-gaps/ (31) + tools/models-perfected/ (13): fill-gaps CHECKPOINT, harness JS,
  clips-live-wiring.md, decode-gaps.md, precracked-removed.md, intergender-blood-story docs
  + harness, CLIP_MAP.json + 24 decoded clip JSONs across 4 moves (Coup de Grace 2 Dexter
  54889, Rope-Walk Coup de Grace Golden 40944, Standing Shooting Star Kamigoye Dexter 55256,
  Stinger Splash + Butterfly Suplex Dexter 55257), rig audit, joint mapping, twist driver,
  clip resolver + move-execution seam, wiring log + harness.
- tools/modded-move-packs/ (15): moveset-creator HTML + MOVES JSON (lane version, 118,124 B —
  differs from Batch 1 tools/moveset-creator copy, kept alongside it), adef clip map,
  demo.html, render pages, build/verify scripts, verification reports.
- tools/actual-arenas/ (12), tools/models-fighting/ (5),
  tools/real-2k26-replacements/work/ (2), tools/rings-6-8/ (11), tools/stages-textured/ (7):
  ring/arena/stage records, wiring plans, arena JSONs (lucha six-sided, octagon roped),
  patches, texture catalogue + texmap.
- Excluded: BANNON_RING_NSIDED.html (byte-identical to Batch 1 tools/rings/ copy);
  demo.html.new (no longer exists in workspace); 4 binary .move sidecars (CMov binary
  format, 464–472 B — push_files is UTF-8 text only; their decoded JSON siblings landed).

### Batch 5 — all-clips-100 VPW2 clips + move-execution seam (25)
- tools/all-clips-100/: BANNON_MOVE_EXECUTION_SEAM.html, render-proof.html, inventory.md,
  mod-verify-land.md, other-banks.md, wiring-proof.md (newer record, not in the original
  plan list), render-shots.py, vpw2_to_bannon.py, vendor/GLTFLoader.js + vendor/three.min.js,
  vpw2-clips/ (15 VPW2 decoded clip JSONs: 2C25, 2C26_RECV, 2FDE, 2FE3, 2FED, 30D9–30E2).
- Excluded: 22 PNG renders in the same dir (binary) and __pycache__.

## Verification done (each batch, before push)
- Every file UTF-8 text, 0 symlinks; every .json parses; .py files py_compile PASS;
  .js/.mjs/.cjs node --check PASS; HTML <script> blocks extracted and node --check PASS
  (the only rejects were valid <script type="importmap"> JSON blocks, verified JSON-valid).
- Overlap discipline: every candidate was byte-compared against what Batch 1 landed and
  against main's tree; identical files were skipped, never re-pushed; newer versions were
  pushed as documented updates, never silent overwrites.
- Post-push verification on the branch each time (directory listings + at least one file
  re-fetched by blob SHA and byte-compared with the workspace copy).

## Connector limits hit (exact, in plain words)
- One push_files call carrying the full 422-file / 8.9 MB Batch 1 snapshot failed with
  HTTP 413 (request body too large). Working limit observed: chunks up to ~2.08 MB succeed.
  All batches after that were split into ≤ ~2.1 MB chunks on the same branch.
- push_files carries UTF-8 text only. Binary files are rejected outright. That blocks
  through this connector: 135 decoded mod-pack clips (213 MB JSON — text, but 146 MB in
  the canonical reduced set, far beyond any per-call body limit), 189 branding PNGs
  (322 MB) + 76 Universe/GM show images (3.6 MB PNG), ring/weapon/prop GLBs (incl. 15
  six-sided/TNA ring GLBs, 14 MB), 4 binary .move sidecars, 22 all-clips-100 PNG renders.
  These need git LFS, a GitHub Release, or a VM push from a git-authed machine.
  Planned branch for the clips route (per prior lane): muse/all-animations-mod-moves.

## What is playable now
- NOTHING new from these 5 batches plays yet. Landing is not wiring: all 638 files sit
  in docs/ and tools/ on main; none of them is appended to the engine (BANNON_v150.html)
  or live on the deploy.
- Still live from before this run: the 2K26 ring kit (PR #351) and the chop clip 4662
  (PR #353) only — 1 clip plays in a match. PR #388 (roster + movesets for 591 audit
  people) and the other ~20 open PRs were untouched by these batches.

## Still blocked / still owed (exact blockers, in plain words)
1. Append + redeploy + phone census. APPEND_FIX.patch (landed in Batch 1, root) must be
   applied in a real repo checkout first — append_bricks.py builds its markers from
   filenames (underscores) but the bricks use spaces, so running it unpatched would
   double-append the 5 bricks already live on main. Then run the three append scripts in
   order, update both deploy lists (build_deploy_tree.py WHOLE_DIRS + bundle_apk_assets.cjs),
   redeploy, and run a fresh phone_play census. This cannot be done through the GitHub
   connector; it needs a git-authed machine / VM checkout. CHECKPOINT.md in
   bannon-batch1-staging has the full order.
2. 135 decoded mod clips (213 MB) + all binaries above — blocked by the connector's
   text-only + ~2 MB per-call body limit (see Connector limits). Needs LFS / Release /
   VM push.
3. B4 remainder (created arenas / shows wiring, plan §B4, 88 files) was NOT diffed or
   pushed this run — most of it overlaps Batch 1's tools/created-arenas/ (84 files), but
   the genuinely-new remainder was never inventoried. Next lane: diff the B4 list against
   main and land only the new/changed files as Batch 6.
4. No standalone bannon-story-mode-all-matches.md exists anywhere in the workspace; the
   136-match count lives in docs/bannon-2k26-percent-to-100.md §6 and the story-mode
   design docs. A standalone list still needs to be written from the book TXT files
   before it can land.
5. Tier 0 / Sdb / UniverseData / MatchCreator / TeamsTable were already on main before
   this run (blob SHAs verified in the Batch 1 manifest) — not re-pushed. The
   ~/workspace/bannon-tier0-landing-pack/ (596 KB, bricks + data + patches + evidence)
   was being staged by another lane during this run; its contents were NOT pushed here
   to avoid colliding with that lane — coordinate before landing it.
6. muse/web-upgrade is ~20 merges ahead of where these batches branched from; it still
   needs a forward-port or rebase decision by the merge coordinator. The open PR queue
   (~22 open PRs, incl. #388, #399) was untouched by these batches.
7. Other lanes were actively writing in the workspace during this run (tier0 pack,
   all-clips-100, handoff-staging touched minutes before/during pushes). Any next batch
   must re-diff against main immediately before pushing; do not trust the plan's byte
   counts — files changed during the run (e.g. demo.html.new disappeared).

## Local artefacts
- Staging dirs: ~/workspace/bannon-batch1-staging/ (422), bannon-batch2-staging/ (32),
  bannon-batch3-staging/ (53), bannon-batch4-staging/ (106), bannon-batch5-staging/ (25).
- Sync records: bannon-batch<N>-staging.muse-github-snapshot-sync.json (commit SHAs +
  exact submitted paths, per the snapshot-push procedure).
- Chunk manifests: bannon-batch1-chunk1..5.nul, bannon-batch2-paths.nul,
  bannon-batch3-paths.nul, bannon-batch4-chunkD/E.nul, bannon-batch5-paths.nul.
- Prior manifest: ~/workspace/bannon-big-batch-1-manifest.md (Batch 1 detail).
- Plan this run followed: ~/workspace/bannon-landing-push-plan.md (B1–B10, C1–C10).
