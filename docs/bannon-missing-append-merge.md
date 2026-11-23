# Bannon missing-list lane 7 — append + sync + census + merge queue + wiring registry

- **Date verified:** 2026-11-22 ~22:17 EST (03:17 UTC 2026-11-23)
- **Repo:** `mhvnsnt/Bannon` (private)
- **Method:** GitHub connector read tools only (`list_pull_requests`, `pull_request_read` get/get_reviews, `list_commits`, `get_file_contents`, `search_code`) + `curl` of the live hosted build + local workspace file checks. No merges executed, no PR opened, no writes attempted. No repo clone / `gh` auth in this sandbox (unchanged).
- **Prior lane files read first:** `~/workspace/bannon-push-merge-all.md`, `~/workspace/bannon-everything-wired-100.md`, `~/workspace/bannon-wired-append-a1.md`, plus `~/workspace/bannon-100-github-route.md` §4 (hidden-assets push spec).

## 0. HEADLINE — the "0% appended" line is now FALSE (verified live)

The live hosted build **is** `main` @ `eb352e4`, and the A0 append **has already landed on it**:

- `curl http://132.145.194.139/bannon/BANNON_v150.html` → **HTTP 200, 5,614,597 bytes, 1.6 s** (downloaded to `/tmp/bannon-l7/live-v150.html`).
- `main`'s `BANNON_v150.html` via the connector is **exactly 5,614,597 bytes, SHA `70752044af2d58eb41200fa7b20e7a37f0d11c3b`** — byte-size-identical to the live download. The deployed build is main, not a side build. (`BANNON_VERSION` in it is `v160`.)
- Live `window.BANNON_*` assignments: **223**. Present and live as real objects, not just references:
  - `BANNON_2K26_MODES` (4 hits), `BANNON_2K26_CHAMPIONSHIPS`, `BANNON_2K26_MATCHTYPES`, `BANNON_2K26_CREATION_EXT`, `BANNON_2K26_ENTRANCE` — **all five `append_bricks.py` bricks are in the live engine**.
  - `BANNON_CREATE_SHOW_2K26` (10 hits, `window.BANNON_CREATE_SHOW_2K26 = {…}` + "live — Create-A-Show" console line), `BANNON_CREATE_ARENA_2K26` (13), `BANNON_SHOWS` (8), `BANNON_GODWITHIN_ISLAND` (13).
  - `BANNON_UNIVERSE` 156 hits, `BANNON_RING_2K` 8 hits.
- `search_code` (index pinned to main @ `eb352e4`) confirms the same split: `BANNON_CREATE_SHOW_2K26` has 10 hits, all in the brick file / docs / harnesses on main — and the live-file grep proves the brick itself is also inside the deployed `BANNON_v150.html` (the search index does not return the 5.6 MB engine file's hits, which is why earlier lanes could not see it from search alone).
- **Consequence:** "0/28 systems at score 2, 0% appended to `BANNON_v150.html`" is stale. Score 2 still needs **wiring + playability proof** (a fresh `phone_play` census — §5), so do **not** claim new scores yet; but the append step for A0 + Create-A-Show + Island is done on main, and `CHECKPOINT.md`'s "appended/live 0%" line (web-upgrade copy, SHA `27cbd818…`) needs correcting in the next CHECKPOINT update, not repeating.

### What is still NOT appended (verified in the live file — 0 hits each)

| Brick / script | Live hits | Status |
|---|---|---|
| `append_bricks_modes.py` — `BANNON_2K26_RENAMES`, `BANNON_2K26_MODE_SCREENS`, `BANNON_2K26_SETTINGS`, `BANNON_2K26_HUDS` | 0 / 0 / 0 / 0, no `window.*` assignment | **Not appended — this is the remaining A3 work** |
| `append_bricks_creation.py` — `BANNON_2K26_CREATION` | 0 as a `window.*` assignment (12 text hits are `CREATION_EXT`/other mentions) | **Not appended** |
| `BANNON_RING_NSIDED` (PR #389/#391 brick) | 0 | Not appended (expected — PRs unmerged, GLBs not in repo) |
| `BANNON_HIDDEN_ASSETS` | 0 | Not in engine (expected — registry PR not opened yet, §6) |

### Web-upgrade html — NOT verifiable from here (do not claim either way)

- `muse/web-upgrade` `BANNON_v150.html` is **7,969,022 bytes, SHA `ac4b8949dab0b2be27ea15a987266dcfb4128070`** @ `2ce41ce0` — ~2.35 MB larger than main (other merged work: roster/models/etc.). The connector refuses to display it ("too large to display") and `search_code` indexes main only, so whether the modes/creation bricks are in the web-upgrade copy **cannot be verified from this sandbox**. The VM run sheet (§4) greps it directly — that is the authoritative check before running any append script.

### ⚠️ Marker bug — CONFIRMED live, do not run `append_bricks.py` as-is

`tools/bricks-2k26/append_bricks.py` (SHA `c85dbac5…` on web-upgrade) builds its idempotency marker from the **filename** (`<!-- BANNON · 2K26_MODES`, underscore). The bricks' real headers use **spaces** (`<!-- BANNON · 2K26 MODES`). Verified in the live file:

- `<!-- BANNON · 2K26 MODES` present ×1, `2K26 ENTRANCE` ×1, `2K26 CHAMPIONSHIPS` ×1, `2K26 CREATION` ×1 (that last one is the CREATION SUITE EXTENDED header — i.e. the CREATION_EXT brick).
- `<!-- BANNON · 2K26 MATCHTYPES` ×0, `<!-- BANNON · 2K26 CREATION EXT` ×0 (header wording differs, though the MATCHTYPES brick code is present).
- The filename-derived markers (`2K26_MODES`, `2K26_MATCHTYPES`, …) match **nothing** in the live file.

**Running `append_bricks.py` unpatched would double-append the five bricks.** Fix its `marker()` to use the exact space-separated header strings (same pattern as `append_bricks_modes.py` / `append_bricks_creation.py`, which already use exact markers) **before** any VM run, and re-verify with `grep -c` after.

### Oracle VM — status CHANGED

- Prior lanes: `curl` → 000 / unreachable. **This run: HTTP 200 twice** (root `/` also 200, 3.9 s first probe, 1.6 s second). The VM is reachable again from this sandbox as of ~22:17 EST. That removes the "VM unreachable" blocker for the `phone_play` census and the append verification — but the VM git-push / checkout steps still need a git-authed machine (no clone/auth here), so they remain VM-lane work, not sandbox work.

## 1. Verified live state — heads

| Branch | Head (verified via `list_commits`) | Note |
|---|---|---|
| `main` | `eb352e4bf6ed2a54fb6beaeb56d4e56e12c571b1` — PR #357, merged 2026-11-22 16:45 UTC | **Unchanged.** Live build = this head (size-identical, §0). |
| `muse/web-upgrade` | `2ce41ce047b2ab2e1404e9c6d50996ae3cc2c125` — PR #390 (Cody Callahan wiring), merged 2026-11-22 21:52 UTC | **Unchanged, still ~20 merges ahead of main.** |

## 2. Verified live state — open PRs (27, not 26)

`list_pull_requests` (state=open, perPage=100), 2026-11-22 ~22:15 EST. All authors `mhvnsnt`. `mergeable` is `null` for every PR (GitHub had not computed it at read time); `mergeable_state` is the operative field. **Reviews: 0 on every queue PR** (fresh `get_reviews` reads; #147 re-read after one HTTP 429 on the first attempt — 0).

| # | Title (short) | Head → base | Size | State | Notes |
|---|---|---|---|---|---|
| 394 | push-merge-all: hidden assets, Story Mode, missing arenas, gap-5, bricks | `muse/push-merge-all-2026-11-22` `91cc4524` → web-upgrade `2ce41ce0` | +5,107, 19 files, 2 commits | **unstable** | Open, no review. Mars review before merge. |
| 393 | **NEW since prior lane:** Audio v5 — 8 commentary stingers + 10 entrance themes | `muse/audio-2k26-v5` `6e520a1c` → web-upgrade `2ce41ce0` | +288/−8, 22 files, 1 commit | **unstable** | Open, no review. 18 new `.ogg` clips; harness 44/44 per body; live sound check still owed. |
| 392 | Gap 5 rebrands (free-only): JCW→NETFED, GM→PROVING GROUND, Nuketown→SANDLOT | `muse/gap5-rebrands` `f18c35e1` → web-upgrade `2ce41ce0` | +34, 3 files, 2 commits | **unstable** | Open, no review. Owner-approved 2026-11-22. |
| 391 | Rings: six/eight-sided wiring (creator picker, N-sided brick, UE, deploy lists) | `muse/rings-wiring-2k` `5dcbff89` → web-upgrade `2ce41ce0` | +1,930/−7, 12 files, 6 commits | **unstable** | Open, no review. **Fresher cut; base = current head.** 7 ring GLBs (~1.2 MB) NOT in PR — VM push owed first. Hex-scale owner decision applied (×1.0 true scale, shrink rect). |
| 389 | Rings: six/eight-sided wiring (earlier cut) | `muse/rings-nsided-wiring` `0ca9b326` → web-upgrade `3e65f2ab` (stale) | +2,450/−7, 13 files, 1 commit | **unstable** (was `unknown` in prior lane — recomputed) | Open, no review. **Near-duplicate of #391.** One of #389/#391 must close — #391 is fresher; closing is a Mars/owner call, not done here. |
| 388 | Roster + movesets, 591 audit people | `muse/audit-roster-591` `f28312e1` → web-upgrade `3e65f2ab` (stale) | +47,714/−18, 7 files, 1 commit | **dirty = CONFLICTS** | Needs rebase/resolution on a git-authed machine. |
| 387 | Commentary desk: normalize JSON seat fields so desk GLBs load | `muse/working-game-commentary-desk-fix` `8edd486d` → web-upgrade `3e65f2ab` (stale) | +18/−2, 2 files, 1 commit | **unstable** | Open, no review. Smallest PR in the queue; closest to mergeable. Base is one merge behind — update-branch first. |
| 386 | **NEW in this check (was not in prior lane's queue list):** Tripo #1 — Kiko Tanaka swap + 4 library rows | `muse/tripo-wireup-2` `63b996e7` → web-upgrade `3e65f2ab` (stale) | +57/−19, 3 files, 1 commit | **dirty = CONFLICTS** | Needs rebase/resolution. |
| 382 | TNA Impact PS2 VM sweep — DRAFT | `muse/tna-impact-ps2` `0949107f` → web-upgrade `94bc8a30` (stale) | +175, 6 files, 1 commit | **unknown** | Draft. Stays draft until the VM batched binary push (18 commits, 3.5 GB) lands. |
| 359, 272, 270, 241, 237, 229, 166, 144, 140, 123, 121, 120, 118, 116 | Older open PRs (creator v8/v9/v9.1, V2 playtest, licence rule, wrestling-arcade, physics, Wrestling Empire, UVPW, 2K19 GLBs, W3/W5, W1 fixes) | Various non-web-upgrade bases | — | Not re-read this run | Out of this lane's merge queue; unchanged from prior lanes. |
| 198 | JOEMASHUPS 2K26 mods — 23 free mods | `muse/joemashups-2k26` `5a4c89fe` → web-upgrade `2bf2c80e` (stale) | +6,737/−1,309, 49 files, 3 commits | **dirty = CONFLICTS** | Needs rebase/resolution on a git-authed machine. 31 GLBs already in PR. |
| 148 | J_Hips root motion — 138 PARTIAL → FULL | `muse/jhips-root-motion` `0fac5cd8` → `muse/k2-2k-move-study` `1e4898e7` | +40,103/−967, 138 files, 1 commit | **unstable** | Stacked on #142's base branch, **not on web-upgrade**. Cannot merge into web-upgrade as-is; base PR must land first. Mars review. |
| 130 | M5 move-execution seam | `muse/m5-physics-seam` `0a3ab68a` → `muse/w5-northstars-wiring` `7c2bc81c` | +1,780/−7, 14 files, 3 commits | **unstable** | Stacked on #117's branch, **not on web-upgrade**. Mars review. |
| 147 | Side-by-side move viewer + Gore proof | `muse/side-by-side-viewer` `770b19f8` → `muse/k2-2k-move-study` `1e4898e7` | +7,534, 15 files, 1 commit | **unstable** | Stacked on #142's base branch, **not on web-upgrade**. Mars review. Bannon side is only a 0.43 s fragment. |

- **Checks/statuses:** `get_status` / check-runs still return **403** via this connector for PR heads (prior lane, unchanged) — verify checks in the GitHub web UI before merging anything. `unstable` = mergeable, no conflicts, checks not all green / not readable here. `dirty` = conflicts. `unknown` = not computed.
- **Closed/merged since prior lane:** none in the queue (no new merges after #390 / `2ce41ce0`).

## 3. Exact merge order (prepared — DO NOT execute; no merges approved in this task)

Mars review is required before merging #394 / #391 / #392 / #389 (per PR bodies + standing rule), and **zero reviews exist on any queue PR**. Order respects base freshness, conflict status, and the #389/#391 duplicate:

1. **#387** (commentary desk) — update branch onto `2ce41ce0` first, Mars review, merge. Tiny, no conflicts.
2. **#392** (gap-5 rebrands) — base is current; Mars review, merge. Small, owner-approved.
3. **#393** (audio v5) — base is current; Mars review, merge. Live sound check owed after merge (browser lane).
4. **#391** (rings wiring, fresher cut) — **only after the 7 ring GLBs are VM-pushed** to `muse/rings-wiring-2k` (commands §4.3) and Mars review. Then **#389 closes as the duplicate** — Mars/owner call, do not close unilaterally.
5. **#394** (push-merge-all) — base is current; Mars review, merge. (If it merges before #391, #391's deploy-list touch is in different files — re-check for conflicts at merge time; if #391 merges first, rebase #394.)
6. **#388** (roster 591) — **rebase + resolve conflicts on the VM first** (base `3e65f2ab` → `2ce41ce0`), Mars review, merge.
7. **#198** (joemashups) — **rebase + resolve conflicts on the VM first** (base `2bf2c80e` → `2ce41ce0`), Mars review, merge.
8. **#386** (Tripo #1) — **rebase + resolve conflicts on the VM first** (base `3e65f2ab` → `2ce41ce0`), Mars review, merge.
9. **#148 → #130 → #147** (animation seam chain) — **blocked on their base PRs** (#142 `muse/k2-2k-move-study`, #117 `muse/w5-northstars-wiring`). Those base branches must land (or the PRs be retargeted) before this chain can merge into web-upgrade. Mars review on each. Do not force-merge past the stack.
10. **#382** (TNA, draft) — stays draft until the VM batched binary push completes; then mark ready for review.
11. **Append PR** (modes + creation bricks, §4.1) → merge → **web-upgrade → main sync** (§4.4) → redeploy → **fresh `phone_play` census** (§5) → re-score systems (only then can score-2 claims be made).

## 4. Exact VM commands (NOT run — needs a git-authed VM checkout; Oracle is reachable again, §0)

Work in a Bannon checkout on the VM. Standing rules throughout: branch → PR, CHECKPOINT first, no force, never push to main directly.

### 4.1 Append — remaining bricks only (modes ×4 + creation ×1)

```bash
git fetch origin && git checkout muse/web-upgrade && git pull --ff-only
# record head SHA (expect 2ce41ce0 or later) in CHECKPOINT.md + PR body
git checkout -b muse/append-2k26-modes-creation muse/web-upgrade
# CHECKPOINT.md FIRST: add-only entry (branch, head SHA, "append modes+creation bricks follows")
# 0. VERIFY what is already in the web-upgrade engine file (cannot be verified from the sandbox):
grep -c "BANNON_2K26_MODES" BANNON_v150.html BANNON_v150.src.html
grep -c "BANNON_CREATE_SHOW_2K26" BANNON_v150.html BANNON_v150.src.html
grep -c "2K26 RENAMES\|2K26 MODE SCREENS\|2K26 SETTINGS\|2K26 HUDS\|2K26 CREATION" BANNON_v150.html BANNON_v150.src.html
# 1. FIX THE MARKER BUG FIRST (see §0): in tools/bricks-2k26/append_bricks.py,
#    replace marker() so it uses the bricks' ACTUAL space-separated header strings
#    (e.g. "<!-- BANNON · 2K26 MODES"), same pattern as append_bricks_modes.py.
#    Do NOT run append_bricks.py unpatched — it would double-append the 5 bricks
#    that are already live on main.
# 2. Run ONLY the two scripts whose bricks are missing (each is idempotent with exact markers):
python3 tools/bricks-2k26/append_bricks_modes.py      # RENAMES, MODE SCREENS, SETTINGS, HUDS
python3 tools/bricks-2k26/append_bricks_creation.py  # 2K26 CREATION
# 3. Verify the append landed (must be ≥1 in EACH engine file):
grep -c "2K26 RENAMES" BANNON_v150.html BANNON_v150.src.html
grep -c "2K26 MODE SCREENS" BANNON_v150.html BANNON_v150.src.html
grep -c "2K26 SETTINGS" BANNON_v150.html BANNON_v150.src.html
grep -c "2K26 HUDS" BANNON_v150.html BANNON_v150.src.html
grep -c "2K26 CREATION" BANNON_v150.html BANNON_v150.src.html
#    If a marker is absent, stop and record which script skipped it and why — do not hand-edit the engine files.
# 4. Harness gates on the checkout:
#    test_show_logic.cjs (48 checks must stay green), test_brick_logic.cjs, Island harness BFS 127/127
# 5. Deploy-tree check in BOTH lists in the SAME PR (see §4.2).
# 6. Commit + PR vs muse/web-upgrade. PR body must list: head SHA, which bricks appended (with grep counts),
#    deploy-tree diff, harness results. Mars review where required.
```

### 4.2 Deploy-tree — new asset dirs in BOTH lists (same append PR)

```bash
# tools/hosting/build_deploy_tree.py  WHOLE_DIRS  AND  scripts/bundle_apk_assets.cjs  (APK whole-dir list)
# Add by name (add-only; these load by name at runtime, the literal REF_RE scan cannot see them):
#   assets/moves/2k26/clips-animit
#   assets/reference/wwe2k26/glb/arena
#   assets/reference/wwe2k26/arenas
#   assets/reference/wwe2k19/glb/arenas
#   assets/reference/wwe2k19/textures
#   assets/data/godwithin, assets/creation, assets/matchtypes, assets/modes, assets/shows  (parity — already in the APK list)
#   assets/props/2k26            (new — hidden-assets registry target dir, §6; add with the registry PR if that lands first)
#   assets/reference/modhunt/glb/rings  — ONLY if PR #389/#391 has not already landed it; coordinate, do not double-add.
# Rule (unchanged): one list only = phone 404. Verify on the hosted build via the phone_play census (§5), not locally.
```

### 4.3 Binary pushes owed (VM git push — text-only connector cannot carry these)

```bash
# Rings GLBs for #391 (7 files, ~1.2 MB) — push BEFORE merging #391:
cp ~/workspace/bannon-rings-6-8/glb/{sixsided_aaa,sixsided_impact,sixsided_bannon,eightsided_ring,eightsided_cage,faceclub_ring,faceclub_arena}.glb assets/reference/modhunt/glb/rings/
git add assets/reference/modhunt/glb/rings/*.glb
git commit -m "rings: six/eight-sided + Face Club GLBs"
git push origin muse/rings-wiring-2k
# Weapons: 13 GLBs in ~/workspace/bannon-weapons-glb/glb/ (20,543,216 B) + WebP textures when ready — separate VM push, same pattern.
# TNA #382: 36 binary pieces (3.5 GB) in 18 batched commits, 2 pieces per commit, verify each batch + reassembled hash vs MANIFEST.
# 2K19 textured GLBs: ~/workspace/bannon-stages-textured/glb-arena-textured/ (781/866 meshes) — push only after the visual render spot-check.
```

### 4.4 Web-upgrade → main sync (only AFTER the merge queue + append PR land on web-upgrade)

```bash
git fetch origin && git checkout main && git pull --ff-only   # confirm eb352e4
git checkout -b muse/sync-web-upgrade-to-main muse/web-upgrade   # or: merge PR web-upgrade -> main in the web UI
# CHECKPOINT.md first (add-only entry: sync head SHA, PRs included, append/census results)
# Open PR: muse/web-upgrade -> main. Title: "sync: web-upgrade to main (merge queue + append + census)"
# Body: list merged PR numbers, append grep counts, phone_play report summary. No force. Mars review.
# After merge: redeploy the hosted build at http://132.145.194.139/bannon/BANNON_v150.html, then run §5.
```

### 4.5 Rebase commands for the dirty PRs (#388, #198, #386)

```bash
git fetch origin
git checkout muse/audit-roster-591 && git rebase origin/muse/web-upgrade   # #388 — resolve conflicts, no force-push to shared branch without owner/Mars word; use --force-with-lease only if the branch is yours and the PR body says so
git checkout muse/joemashups-2k26 && git rebase origin/muse/web-upgrade    # #198
git checkout muse/tripo-wireup-2 && git rebase origin/muse/web-upgrade     # #386
git push origin <branch>   # after rebase, only with the rebase + force-with-lease call recorded in the PR
```

## 5. Fresh `phone_play` census (VM, AFTER append merges + redeploy)

```bash
node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html
# Save report.json and attach it to the re-score; do not claim any tris saving, animation wiring, or merge as done until a fresh census exists.
```

`report.json` must show: total tris, skinned count, `census.groups` + heaviest group, draws/frame, shader programs, fan count + quality, fighter/ref GLBs loaded, stick-control time, attacks landing, page errors (must be 0).

- **Baseline to beat (Wave 5, stated — no `report.json` in repo):** 617,185 tris / 77 skinned / 75 shader programs. Targets: total ≤ ~150k tris, skinned = wrestlers + ref only, <60 shader programs, fighters+ref target 54k tris.
- **Also verify in the same census run:** FIX 3 crowd tessellation (230→110/fan, currently UNVERIFIED in the live brick), #369 steps placement in the live build (two staircases at (+3.044, 0, ±3.044) m, yaw 45°/135°, tall end toward ring centre), #387 desk fix (desk visible, suit-switch works), and the newly-appended modes/creation bricks actually boot (`window.BANNON_2K26_RENAMES`, `MODE_SCREENS`, `SETTINGS`, `HUDS`, `2K26_CREATION` all `typeof === 'object'`).

## 6. Hidden-assets wiring registry — push spec (NOT executed; no write approval in this task)

Owner call recorded in this task: **the 399 KB registry goes into the game.** Prior lane's open question (include/exclude) is therefore answered: **include it.**

### Files verified in `~/workspace/bannon-wiring-hidden-assets/`

| File | Size | Verified |
|---|---|---|
| `BANNON_HIDDEN_ASSETS.json` | 5,798 B | UTF-8 JSON, parses OK. Draft registry v0.1.0-draft; 821 dirs / 4,992 files source; "loader skips missing GLBs with a warning, never 404s". |
| `BANNON_HIDDEN_ASSETS.html` | 1,614 B | UTF-8 HTML, draft brick, not wired into the engine yet. Header: "Registry: BANNON_HIDDEN_ASSETS.json (same dir)" — **both files must land in the same directory**. |
| `BANNON_HIDDEN_PROPS_REGISTRY.json` | **399,048 B** | UTF-8 JSON, parses OK (verified this run). `count: 819` props, `props` array length 819; 800 hidden / 19 creator-known; categories: unknown 427, backstage dressing 116, weapon 111, vehicle 55, arena furniture 45, cage/structure 32, crowd/signage 19, ring piece 14; totals: 456,892,544 `.mcd` bytes, 2,221 `.dds`, 738 `.hkt`. Per-prop target GLB `assets/props/2k26/<dir>.glb` (e.g. `assets/props/2k26/0003_Ringbell.glb`). Version 1.0.0, generated 2026-11-22, source bakedfile01 `extract_props.txt` chunks 01–03. Category caveat: 427 props are `unknown` — needs per-GLB classification after conversion. |

### Exact spec (ready to execute once write approval is given)

- **New branch:** `muse/hidden-assets-wiring` — **verified does NOT exist** (fresh `list_commits` on that ref → 404 this run).
- **Base:** `muse/web-upgrade` @ live head `2ce41ce047b2ab2e1404e9c6d50996ae3cc2c125` (not stale `3e65f2ab`).
- **Target paths** (no `HIDDEN_ASSETS` path exists in the repo today — code search 0 hits):
  - `tools/wwe2k26/bricks/BANNON_HIDDEN_ASSETS.html`
  - `tools/wwe2k26/bricks/BANNON_HIDDEN_ASSETS.json`
  - `tools/wwe2k26/bricks/BANNON_HIDDEN_PROPS_REGISTRY.json` ← the 399 KB registry (owner: goes in the game)
  - Same directory for all three, sibling of the `BANNON_CREATE_SHOW_2K26` brick. (Alternative dir `tools/bricks-2k26/` — pick one before pushing; do not split the files across dirs.)
- **CHECKPOINT first:** the same commit must carry an add-only `CHECKPOINT.md` entry, prepared from the live head copy (SHA `27cbd818…` on `muse/web-upgrade`) — append, don't rewrite — e.g.:
  > `- **Hidden assets registry (2026-11-22):** tools/wwe2k26/bricks/BANNON_HIDDEN_ASSETS.{html,json} + BANNON_HIDDEN_PROPS_REGISTRY.json (819 props, 800 hidden / 19 creator-known, 456.89 MB .mcd) — 2K26 hidden-asset picks registry + draft loader brick (skips missing GLBs, never 404s). NOT wired into the engine; extraction (.cak → Aurora, VM) → .mcd → GLB → register → picker → BOTH deploy lists is still owed. PR #___ vs muse/web-upgrade.`
- **Also in the same PR (standing rule — new asset dir in BOTH deploy lists):** add `assets/props/2k26` to `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs` (the registry's per-prop GLB target dir). No GLBs exist there yet; the listing is so the first converted props cannot 404 on phone/APK.
- **Commit message:** `hidden-assets: draft 2K26 hidden-asset registry + loader brick + 819-prop registry`
- **PR title:** `Hidden assets: draft registry + loader brick + 819-prop registry (2K26 props, not wired yet)`
- **PR base:** `muse/web-upgrade`. Body must state: draft only, no engine change, no GLBs in this PR, 427/819 props still `unknown` category, extraction + picker + deploy-list steps owed, registry is data-only until `.mcd`→GLB conversion lands.
- **Execution path (connector):** create branch from `2ce41ce0` → `push_files` snapshot (3 registry/brick files + CHECKPOINT.md + 2 deploy-list files; all text, far under the 16 MiB / 2,000-file snapshot limits; manifest NUL-delimited, ≤1 MiB, per `snapshot-push.md`) → `create_pull_request` vs `muse/web-upgrade`. Each write call needs fresh approval in this connector.
- **Why no PR was opened in this run:** the task authorized preparation and a text-only PR only if branch/base could be verified — both are now verified (branch absent, base `2ce41ce0`) — but opening the PR is still a write action needing fresh approval, and no approval was given in this task. The spec above is exact and executable as-is once approval lands. Mars review before merge, per standing rule.

## 7. What was NOT done / still blocked

- **No merges executed, no PR opened, no branch created** — none approved in this task.
- **No VM checkout / git auth in this sandbox** — append run, A1 Tier-0 decodes, GLB/binary pushes, conflict rebases, and CAK extraction remain VM-lane work.
- **CI/checks unreadable** via connector (403) — verify in the web UI before any merge.
- **#147 reviews** first read hit HTTP 429 (rate limit); re-read succeeded: 0 reviews.
- **Formal re-score of the 28 systems** is still owed — after the §5 census, not before. Do not quote "0/28 at score 2" or "0% appended" as current; both are now stale per §0.

## 8. Raw evidence (this run)

- Open-PR list: `/tmp/bannon-l7/prs-open.json` (ephemeral; re-runnable via `list_pull_requests`).
- Per-PR `get` dumps: `/tmp/bannon-l7/pr-{387,388,389,391,392,393,394,198,148,130,147,386,382}-get.json`; reviews: `/tmp/bannon-l7/pr-*-reviews.json`.
- Live build copy: `/tmp/bannon-l7/live-v150.html` (5,614,597 B, downloaded 2026-11-22 ~22:17 EST).
- Prior lane raw dumps: `~/workspace/bannon-100-github-route/` (pr-*-get/reviews/status/files).
