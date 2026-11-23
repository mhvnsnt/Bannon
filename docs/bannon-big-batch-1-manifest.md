# Bannon Big Batch 1 — manifest

Date: 2026-11-22 (23:00 ET) / 2026-11-23 00:41 UTC. Repo: mhvnsnt/Bannon (private).
Base: main @ eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1 (PR #357 merge).
Branch: muse/big-batch-1-2k26-land-2026-11-22. PR #402. MERGED to main.
Merge commit: fc6d6b566ed603e7a2883804150961ee9311a235. New main head verified live after merge, plus tools/modes/bannon-career-mode.js re-fetched from main.

## What landed — 422 files, 8,934,674 bytes, 5 commits, all add-only, no force

| Commit | Contents |
|---|---|
| 947ec0d4623403cf36349dde30805b1874081b51 | docs A — 60 files, 1,889,504 B |
| 672bd80908e419098cacedae2ed9462bb8a06109 | docs B — 67 files, 1,896,367 B |
| 09114656a46b7f9c45fb6bb53643290f4e853fcd | docs C (6) + checkpoint/append-fix/INDEX + branding manifests + created arenas/shows (no propsets) — 205 files, 1,673,310 B |
| 6b98d0ed1f7667f5281e8c664c42c3c1da0f6f4e | tools bricks — 37 files, 2,078,176 B |
| 5c6a1d8a183f7e100c5c214ec95409d5be13bd72 | created-arena propsets — 53 files, 1,397,317 B |

### Per category (repo paths)
- docs/ — 133 files: 2K26-to-100% audit (bannon-2k26-percent-to-100.md), show-mode systems 28-system table (bannon-show-mode-systems-100.md), career/GM/Universe (bannon-career-gm-universe-100.md), universe/GM rosters/shows (bannon-universe-gm-rosters-shows.md), arenas lighting (bannon-arenas-show-worthy-lighting.md), story-mode design docs incl. bannon-story-mode.md / objectives-count / showcase-base / cutscene-videos, hidden props (819) / arenas / systems catalogues, Tier 0 + Sdb records, ring-kit, rebrand, CAK/mods/predecoded records.
- tools/ bricks + registries — 37 files: 18 HTML bricks (weapons/cages/MITB, diving finishers x2 variants, comebacks/multiman, fill-gaps incl. OMG MatchCreator, hidden assets, moveset creator, ring N-sided) + 9 JSON registries (819 hidden props, hidden-props wired, props set, 35 moveset-creator moves, 137 mod-move clips, 40 community features, removed match types, 91 precracked sources, free tools) + 4 JS mode bricks in tools/modes/ (bannon-universe-sim.js, bannon-gm-season-engine.js, bannon-career-mode.js, bannon-godwithin-island.js) + 6 show-mode files in tools/show-mode/ (BANNON_GM_MODE.html, BANNON_ROSTERS.html, BANNON_UNIVERSE.html, BANNON_SHOW_MODE_WIRING.html, BANNON_HIDDEN_ASSETS.html, BANNON_SHOWS_WIRING.json).
- tools/created-arenas/ — 84 files: 16 arena JSONs, 11 .showprofile shows, 53 propsets, BANNON_CREATED_ARENAS_SHOWS_PICKER.html, BANNON_ARENA_LIGHTING.html, arenas_37_map.json, creator_picker_data.json.
- assets/branding/ — 164 files: INDEX.md + 163 per-image JSON manifests (text only; PNGs excluded — see Blocked).
- Root — 4 files: CHECKPOINT.md (with Batch 1 execution note appended), INDEX.md, APPEND_FIX.patch, APPEND_FIX_TEST.py.

### Verification done before push
- Every .json parses; every file UTF-8; 0 symlinks; 4 JS bricks node --check PASS; 25 HTML script blocks node --check PASS.
- 6 files re-fetched from the branch by blob SHA after push (CHECKPOINT.md, tools/modes/bannon-universe-sim.js, tools/hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json, docs/bannon-2k26-percent-to-100.md, assets/branding/INDEX.md, tools/created-arenas/propsets/wm30.propset.json) — all present with expected content.
- No grey/untextured renders pushed as finished: the only render-adjacent files are text records; GLBs (incl. faceclub/shinobi .untextured variants) were NOT pushed.

### Already on main — verified, NOT re-pushed
- Tier 0 bf02 (2026-11-20): assets/creation/wwe2k26-tier0-teams.json (40 teams, SHA 1fc851b9…), assets/matchtypes/wwe2k26-match-creator-tables.json (156 configs, SHA 5218a65f…), assets/modes/wwe2k26-universe-data.json (29 shows, SHA acb23bbb…), assets/modes/wwe2k26-mygm-stars.json (479 stars, SHA 5db15911…).
- Sdb (PR #227, 2026-11-21): assets/data/wwe2k26-sdb/ENG.strings.json exists on main, 8,548,195 B, SHA 811dea94… (714,104 strings total across 12 files).
- CHECKPOINT.md did NOT exist at repo root on main before this batch (get_file_contents 404; only HANDOFF.md mentions it). The local checkpoint lived in ~/workspace/bannon-land-all/CHECKPOINT.md and was landed as root CHECKPOINT.md in this batch.

## What did NOT land — blocked, with exact blocker in plain words

1. 135 decoded mod-pack clips (~/workspace/bannon-modded-move-packs/decoded/raw/, 136 files, 213 MB, 135 passed / 0 failed) — BLOCKED: the GitHub connector's push_files only carries UTF-8 text and its request body limit rejects anything near 8.9 MB (the full 422-file snapshot got HTTP 413); 213 MB of clip JSONs cannot go through it at all. Needs git LFS, a GitHub Release, or a VM push from a git-authed machine. Planned branch for that route (per prior lane): muse/all-animations-mod-moves.
2. 189 branding PNGs (322 MB) + 76 Universe/GM show images (3.6 MB PNG) — BLOCKED: same reason, binary files cannot go through push_files (UTF-8 text only). The 163 per-image JSON manifests DID land in assets/branding/. Also note the count correction: branding INDEX header says 97/340 generated, but the audit recount is 137 on disk; 203 still missing. The task's "137/340 + 72 new" matches 137 on disk in bannon-branding plus the 76 show images in bannon-universe-gm-rosters-shows/images/ (72 of them new show images).
3. Ring/weapon/prop GLBs — BLOCKED: binary, same reason. Includes 15 six-sided/TNA/LUCHA ring GLBs (14 MB in bannon-rings-6-8/glb/, incl. tna_sixsided_ring.glb and tna_sixsided_ring_lucha.glb, sixsided_bannon/aaa/impact), 13 weapon GLBs + 2 decimated, 819-prop meshes (only the 819-prop registry JSON landed). The ring N-sided wiring brick (tools/rings/BANNON_RING_NSIDED.html) DID land.
4. Story-mode matches list as a standalone file — DOES NOT EXIST: no bannon-story-mode-all-matches.md anywhere in the workspace. What landed instead: the story-mode design docs (bannon-story-mode.md, objectives-count, showcase-base, cutscene-videos) and the 136-match count (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0) inside docs/bannon-2k26-percent-to-100.md §6. A standalone all-matches list still needs to be written from ~/workspace/bannon-ottr-txt/ before it can be landed.
5. 97 landed AnimIT clips (71.1 MB, PR #231) and 150 baked STUDIO clips (PR #352, web-upgrade) — already in repo history / web-upgrade; not re-pushed here, and only 1 clip (chop 4662) plays live in a match.

## Still owed after this merge (not blockers for this batch, next work)
- Append: APPEND_FIX.patch must be applied in a repo checkout first (append_bricks.py marker bug would double-append the 5 live bricks), then the three append scripts run in order, then redeploy + fresh phone census. Nothing in this batch is appended to the engine or live yet — landing is not wiring.
- The land-all pack was designed for branch muse/land-all-bannon-docs-bricks -> muse/web-upgrade; this batch instead went to main per the task (main @ eb352e4). Web-upgrade (~20 merges ahead) still needs a forward-port or a rebase decision by the merge coordinator.
- Open PR queue (~27-30, incl. #388, #399) untouched by this batch.

## Local artefacts
- Staging dir: ~/workspace/bannon-batch1-staging/ (422 files; source of the push).
- Sync record: ~/workspace/bannon-batch1-staging.muse-github-snapshot-sync.json (5 commit entries).
- Chunk manifests: ~/workspace/bannon-batch1-chunk1-docs-a.nul … chunk5-propsets.nul; full manifest ~/workspace/bannon-batch1-paths.nul.
- This manifest: ~/workspace/bannon-big-batch-1-manifest.md.
