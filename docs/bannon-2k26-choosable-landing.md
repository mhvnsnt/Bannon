# Bannon 2K26 choosable bricks — landing note (2026-11-23)

Landing lane for the Bannon 2K26 choosable-100% coordinator. Connector-only
landing (`/opt/hatch/bin/github`, mhvnsnt, Bannon repo). No git clone, no PAT.

## Result

- **Branch:** `muse/choosable-2k26-bricks` (from `muse/web-upgrade`)
- **Base head at branch time:** `2bd33d7d470409e762fe61e4e4a1ec7f8ac4c58e`
  ("Merge pull request #388 … Roster + movesets for all 591 audit people",
  2026-11-23 01:11:51 UTC). Note: the inventory's recorded web-upgrade head
  `39413de` was stale, and the base moved during this lane — the head read
  at lane start was `236f5ff6` (PR #403, 00:52 UTC) and PR #388 merged at
  01:11 UTC before the branch was created. The branch was created from the
  then-current web-upgrade head, so it includes #388.
- **Landing commit:** `b1403db8221ee105a7af0334a8691463e4baa0be`
  (2026-11-23 01:13:00 UTC, +1,342 lines, 6 files added, 0 deletions)
- **PR:** #411 — "Land 2K26 choosable bricks: 1,877 picker options across
  28 systems" (head `muse/choosable-2k26-bricks` → base `muse/web-upgrade`)
- **Merged:** YES — merge commit `4f601c73ee2c6d9ca6ff6faab0b72cb7d7ecf589`
  (2026-11-23 01:15:15 UTC, merge method `merge`). Verified: `muse/web-upgrade`
  head is now `4f601c73`, and its file list is exactly the 6 landed files.
- **Never touched main directly.** All writes went through the one
  branch → PR → merge path.

## Files landed (all under `tools/bricks-2k26/`)

| File | Bytes | Blob SHA (verified on branch) |
|---|---|---|
| `BANNON_CHOOSABLE_2K26.html` | 43,619 | `9b79cbf1566adb4da71102d4556f3e0b0db6f501` |
| `BANNON_CHOOSABLE_CREATION.html` | 23,093 | `782e42a89442c13396b19be67c5659d98d2da168` |
| `BANNON_CHOOSABLE_CATALOGS.html` | 19,146 | `7ebc137a52ab52042044803a915846fdd2c76a1a` |
| `append_bricks_choosable.py` | 13,272 | `57a68d3f0b3ed951381c1432a3c6dfbd3c84f7aa` |
| `choosable_manifest.json` | 8,784 | `55d9bcdf5ae1268ccaa817609bcfdd4841257111` |
| `BANNON_CHOOSABLE_README.md` | 4,503 | `7886b6b64e831d402392ae268d4f79498acf31e9` |

Total: 112,417 B, 1,342 added lines. All 6 files were byte-identical to the
workspace sources (`cmp` clean) and all 6 blob SHAs read back from the
branch matched the staged files exactly before the PR was opened.

Headline content: 1,877 named picker options across 28 systems (22 choosable,
2 counts-only, 4 refused). Harness 141/141 passed in workspace
(`test_choosable_bricks.cjs`); marker-fix cross-check 28/28, show-mode
harness 119/119. Audit scores unchanged by this landing (bricks are files,
not live proof): 1 at 2, 16 at 1, 11 at 0.

## What is NOT landed, and the exact reason

- **Binaries — none attempted, none in this batch.** The GitHub connector is
  text-only; binary files cannot go through it. No binary files exist in the
  choosable bricks directory at all (the only non-text items there are
  `__pycache__/*.pyc` build artifacts, which were excluded as build output,
  not landed content). Stated plainly per the task: binaries cannot go
  through the connector, so none were attempted.
- **Engine append run — NOT done.** Appending the bricks into
  `BANNON_v150.html` / `BANNON_v150.src.html` requires a repo checkout and
  running `append_bricks_choosable.py` against the 5.6 MB engine files; that
  cannot be done through the text-only connector. The unified append script
  IS landed, so the follow-up lane runs `--check`, then the real run, then
  greps every marker exactly x1 per engine file. The bricks are therefore
  in the repo but NOT live in the game yet.
- **Deploy — NOT done.** No redeploy and no fresh `phone_play` census. Those
  need the append run + a hosted-build redeploy first; only a live census
  after append + redeploy can move audit scores.
- **Generator / fixtures / harness — NOT landed (workspace-only).**
  `build_choosable_bricks.py`, `fixtures/` (11 JSONs), `test_choosable_bricks.cjs`,
  `TEST_RESULTS.md` stay in `~/workspace/bannon-2k26-choosable-bricks/`.
  Reason: the fixtures duplicate repo JSONs already under `assets/`, and the
  harness/generator reference workspace fixture paths, so landing them into
  `tools/bricks-2k26/` would duplicate data and break their paths. The
  harness result (141/141) is recorded here and in `TEST_RESULTS.md`.
- **Patched deploy-tree / APK-bundler copies — NOT landed.**
  `build_deploy_tree.py` and `bundle_apk_assets.cjs` from the bricks
  directory are full patched copies of repo files whose repo paths were not
  verified from this lane. Blind-overwriting repo files via the connector
  would be unsafe; the VM lane must diff/apply them against the real repo
  paths instead.
- **`build_deploy_tree.py` / `bundle_apk_assets.cjs` deploy-list parity** is
  therefore still unverified in-repo (harness §5 verified it only against
  the workspace copies).

## Open follow-ups (not this lane)

1. VM/git-authed lane: checkout the merged `muse/web-upgrade` head
   (`4f601c73`), run `append_bricks_choosable.py --check`, then the real
   run, grep every marker x1 per engine, run the harness gates.
2. Reconcile the hidden-assets glbDir conflict (`assets/props/2k26` vs
   `assets/reference/wwe2k26/glb/props`) — still flagged, not resolved.
3. Convert the moveset-creator standalone doc into an append fragment (the
   landed script refuses it as standalone, by design).
4. Verify entrance JSON blob SHA `738199d8…` at append time.
5. Sync web-upgrade → main, redeploy, fresh `phone_play` census.

## Provenance / staging

- Source: `~/workspace/bannon-2k26-choosable-bricks/` (README, manifest,
  wiring record `~/workspace/bannon-2k26-choosable-wiring.md`, inventory
  `~/workspace/bannon-2k26-choosable-inventory.md`).
- Staging dir: `~/workspace/bannon-2k26-choosable-landing-stage/`
  (repo-relative `tools/bricks-2k26/` tree); paths manifest
  `~/workspace/bannon-2k26-choosable-landing-paths`; sync record
  `~/workspace/bannon-2k26-choosable-landing-stage.muse-github-snapshot-sync.json`
  (commit `b1403db8`, 6 paths).
- No Tier 0 / Sdb decode was re-run (both verified DONE: Tier 0 2026-11-20,
  Sdb 714,104 strings 2026-11-21, PR #227).
