# Landing Plan — Round 2, Creator Lane (arcade half)

Survey date: 2026-11-23 ~11:08–11:45 EST. READ-ONLY survey; nothing was pushed, merged, or deleted.
Manifest: `manifest.tsv` in this directory (17,473 rows: local path, size, sha256, recommended destination, status, notes).
Survey scripts: `inventory.py`, `repo_tree.py`; fetched repo trees: `tree_*_arcade.json`, `tree_mc_webup.json`; headshot verification: `headshot_verify.txt`, `headshot_match.txt`.

## Repo state observed

- Base branch for all groups: **`muse/wrestling-arcade`** (head `020c0a6779`, verified stable during the survey). Round 1 (PR #436) landed creator data here; it holds the fullest creator tree (1,088 entries under `moveset-creator/`).
- `muse/web-upgrade` head moved THREE times during the survey (`cc12d56668` → `9942ac498aaf` → `a728ff3e11`). **Landing lane must re-check the base head immediately before pushing** (per the #309 lesson: a moving base silently reverts other lanes' work).
- `main` (`4f02c16435`) and `web-upgrade` hold an older, smaller `moveset-creator/` (231 blobs vs 1,088 on arcade). Only 5 surveyed files exist in web-upgrade but not arcade (`make_sbs8.py`, `shot8.js`, `shots/v8-measure.json`) — they land to arcade as part of G1.
- There is **no `arcade/moveset/` directory** in the repo (the task brief mentioned it as a compare target). Creator work lives only under `moveset-creator/`.
- No tree API response in this survey was truncated; every "missing" verdict below rests on a complete (non-truncated) subtree listing, and exact-basename checks found zero KoC2/VPW2 files anywhere in the fetched trees.
- Western-heart (`main` 72fead4357) checked: no KoC2/VPW2/arena2k26 files in `arenas/`, `moveset-library/`, `roster/`, `assets/`, `game/`.

## Totals

| Outcome | Files | Size |
|---|---|---|
| **Land to GitHub** | 13,693 | 468.0 MB |
| **Drive + manifest in repo** | 973 | 290.5 MB |
| **Skip with reason** | 1,104 | 90.1 MB |
| **Already in repo** | 866 | 24.4 MB |
| Excluded runtime junk (chrome profiles, `__pycache__`) | — | ~156 MB |

Largest single file: `arena2k26.glb`, 13.42 MB. **No file exceeds GitHub's 100 MB limit — no chunking needed anywhere.** Data API blob POSTs go direct per file.

## Groups

All groups: repo `mhvnsnt/Bannon`, base `muse/wrestling-arcade`, target merge into `muse/wrestling-arcade` (round-1 precedent). Push with `~/workspace/disk-clear/api_push.py` (bottom-up trees, `--resume` for multi-commit batches). API estimates assume 1 blob call/file + ~1 tree call/dir + 1 commit per batch + 1 ref update + 1 PR.

### G1 — Creator app (v2 + features + switcher + v91 + v1)

- **Branch:** `muse/landing-r2-creator-app`
- **Files:** 350 · **Size:** 111.1 MB · **Est. API calls:** ~390
- **Destinations:** `moveset-creator/` (live paths) + `moveset-creator/archive/<v1|v2|features|switcher|v91>/`
- **Contents:**
  - **Arena binaries (Mars's order — land them):** 48 files, 37.9 MB from `moveset-creator-v2/app/arena/` → `moveset-creator/app/arena/`. Only `texmap2k.json` is in the repo today; the 6 GLBs (`arena2k26.glb` 13.42 MB, `arstadium00029.glb` 7.53 MB, `arfloor00062.glb` 3.46 MB, `barricade2k26.glb` 2.84 MB, `ring2k26_cloth.glb` 2.60 MB, `ring2k26_led.glb`) + 42 PNG textures are missing. Dupe-checked: no `arena2k26`/`ring2k26` file exists anywhere in the repo (Bannon `assets/`/`imports/`/`models/`/`app/`/`public/`/`workspace/` subtrees, western-heart `arenas/`). Identical arena copies in features/v91 are SKIP (dupe — land once from v2).
  - **Agreed data update (live path):** 8 files — `app/data/roster.json` + 7 wrestler JSONs (`akira`, `d-lo-brown`, `great-muta`, `jamal`, `keiji-mutoh`, `shinsuke-nakamura`, `vader`). All 4 modern variants agree byte-for-byte; all differ from the repo copy the same way. Land once from v2.
  - **Scripts + sources:** 19 top-level v2 scripts (`assemble_arena2k26.py`, `assemble_ring2k26.py`, `render_ring2k26.py`, `make_sbs6/7/ring.py`, `shot7/ring.js`, `verify-*.js`, `diag*.js`, …), `sources/decode/` incl. `CharMoveSetDataTable.jsfb` (4.99 MB, 2K26 moveset table) + `parse_charmoveset.py`, features `make_sbs9.py`/`shot9.js`/`swap9.js`/`check-*.js`, v1 `build_data.py`, switcher `data/` (2K26 moveset indexes) + `live/` snapshot, `make_sbs8.py`/`shot8.js` (web-upgrade-only today).
  - **Shots + refs:** v2 `shots/` 130 files/39.5 MB, features `shots/` 35/14.5 MB, switcher `shots/`+`shots-live/` 12/3.8 MB, v91 `shots/` 4/0.6 MB, v1 `shots/` 8/0.9 MB → `moveset-creator/shots/` (new on arcade branch; web-upgrade already has `shots/v8-measure.json`). Refs: v2 `refs/` 23 files/6.3 MB + features-only refs; 17 shared refs are byte-identical (land once from v2). No destination collisions: the 6 same-basename switcher shots live in distinct `shots/` vs `shots-live/` dirs and differ in bytes — both land.
  - **Archived variant app code (16 files):** each variant's `app.js`/`index.html`/`styles.css`/`WORKLOG.md` that differs from the repo live app → `moveset-creator/archive/<variant>/`. **Rationale:** the repo's live `app.js`+`index.html` already match the switcher variant (newest mtime, 2026-11-22 00:10, 174 KB) and `styles.css` matches v91; overwriting them with older variants would regress the live app. v2's `shot6.js` also archives (repo's copy matches no local file; v2's is dated 2026-11-20, pre-round-1). A follow-up reconcile decision (merge v2's ring2k26 app code into live?) is owed but is NOT a landing blocker.
- **Suggested commits:** (1) code+data+scripts, (2) arena, (3) shots+refs+archive.

### G2 — Moveset variants + run4

- **Branch:** `muse/landing-r2-variants`
- **Files:** 465 · **Size:** 111.0 MB · **Est. API calls:** ~490
- **Destination:** `moveset-creator/variants/` (new)
- **Contents:** `movesets-run4/movesets/` — 209 JSONs, 108.2 MB (max 0.63 MB/file, no chunking); `creator-v5/` 217 files/2.0 MB (`wrestlers-all/` 209 + `wrestlers/` 7 + `roster.json`); 28 top-level work files (`VARIANTS-REPORT.md`, `PUSH-README.md`, `mapping.json`, `2k26-mapping.json`, audit/fill/map scripts + outputs); `staging/` 11 files. Nothing in this group exists in the repo under any name.
- **Suggested commits:** (1) run4 (209 blobs — one commit is fine, or split 2×~105), (2) creator-v5 + work files.

### G3 — KoC2 renders (GitHub subset)

- **Branch:** `muse/landing-r2-koc2`
- **Files:** 2,945 · **Size:** 153.8 MB · **Est. API calls:** ~2,990
- **Destination:** `moveset-creator/koc2-renders/` (new)
- **Contents (all local-only — zero basename hits in any repo tree):**
  - `glb/` 155 rigged GLBs, 43.3 MB — the headline product
  - `glb_fullcolor/` 142 GLBs, 56.1 MB; `glb_tex/` 67 GLBs, 20.3 MB
  - `mdl/` 238 source models, 13.1 MB; `tex/` 1,631 textures, 8.9 MB
  - `headshots/` + `headshots_color/` + `portraits/` + `portraits_color/` — 620 JPGs, 4.7 MB
  - Scripts/reports/manifests (~40 files): `assemble_all.py`, `build_pose_render*.py`, `run_chunks*.py`, `download_mdl.py`, `fetch_*_tex.py`, `manifest.json`, `assembly_report.json`, `WORKLOG.md`, `PART-A.md`, `SOURCE_PROPORTIONS.md`, deploy lists, `sheets*/`, `verify*/`, `probe_mdl/`, `oldscale/`, `part-b/`, `reference/`
- **Suggested commits:** ~6 batches of ~500 files (`--resume`).
- **Dependency (flag for coordinator):** `assemble_all.py` / `build_pose_render*.py` import `koc2_mdl_parse` from an absolute path in `~/workspace/nakamura-side-by-side/work/koc2-model/` — outside this survey's dirs. For the landed tree to be self-contained (and for the Drive group's regenerability claim to hold), the landing lane should also land `koc2_mdl_parse.py` at `moveset-creator/koc2-renders/tools/koc2_mdl_parse.py`, or confirm the nakamura lane lands it. One small file; do not let it block G3, but do not skip it silently.

### G4 — VPW2 renders

- **Branch:** `muse/landing-r2-vpw2`
- **Files:** 9,933 · **Size:** 92.0 MB · **Est. API calls:** ~10,200
- **Destination:** `moveset-creator/vpw2-renders/` (new)
- **Contents (all local-only):** `models/` 4,941 files (2,470 `.obj` + 2,470 `.vc` vertex-color files across ~60 part/arena dirs + 0.8 MB `manifest.json`); `assembled/` 2,564 files (98 `.obj`+`.mtl` + 2,368 textures); `textures/` 1,906 PNGs; `work/` 322 files incl. `work/png/` 196 extracted PNGs, 75.0 MB (extracted source art — not regenerable without the game disc, so GitHub, not Drive); `renders/` 197 files/2.7 MB; `tools/` 17 files incl. 8 orphan `.pyc` files (no `.py` source exists — they are the only copy of that code, land them).
- **Suggested commits:** ~20 batches of ~500 files (`--resume`).
- **Blocker — rate limit:** ~10,200 calls exceeds the 5,000 req/hr authenticated budget. Split across 2–3 runs separated by reset windows, or run G4 last and let it span resets. Do not interleave with other lanes' big pushes in the same hour.

### G5 — Drive + manifest (KoC2 bulk)

- **Files:** 973 · **Size:** 290.5 MB · **GitHub footprint:** one manifest file (land with G3)
- **Contents:** `creator-koc2-renders/renders/` 764 PNGs, 199.0 MB (bulk pose renders — regenerable from landed `glb/` + `build_pose_render*.py` + `koc2_mdl_parse.py`); `obj/` 155 OBJs, 89.4 MB (intermediates — regenerable from landed `mdl/` + `assemble_all.py` + `koc2_mdl_parse.py`); `elf/SLPM_656.02`, 2.9 MB (KoC2 game ELF — source artifact, not a work product).
- **Drive-vs-GitHub call:** Drive. These are bulky derived outputs, not sources; landing them in git would nearly double the round-2 GitHub payload (468 → 758 MB) for files the landed scripts can regenerate. The repo gets a manifest (paths + sizes + sha256 — extractable from `manifest.tsv` rows with destination `DRIVE`) so nothing is untracked.
- **Dependency:** regenerability requires `koc2_mdl_parse.py` in the repo (see G3) — both `build_pose_render*.py` and `assemble_all.py` import it. If the coordinator cannot guarantee that, flip `obj/` to GitHub (+89.4 MB, +155 files, same G3 branch); `renders/` stays Drive either way (bulk PNG output; re-rendering is a Blender batch job, not a data loss).
- **Zero-Drive override:** if Mars/coordinator wants everything in GitHub regardless, G5 folds into G3 as +973 files / +290.5 MB (~+1,000 API calls). No file needs chunking.

## Verified findings (known backlog, resolved)

1. **Arena (49 files, 38 MB): CONFIRMED missing, land per Mars's order.** Only `texmap2k.json` is in the repo. No arena/ring GLB exists anywhere in Bannon or western-heart. Land once from v2 (features/v91 copies are byte-identical dupes).
2. **418 headshot/portrait JPGs: NOT plain dupes — SKIP all, with evidence.**
   - Verified two independent ways (repo `.manifest.json` sha256 comparison on all 418, then git-blob-sha of the re-encoded `.b64.00` chunks — both agree exactly).
   - 196/418 are byte-identical to the repo's `.b64` originals (true dupes).
   - 222/418 DIFFER: same 300×300 dimensions, smaller files (median 73% of repo size) — lower-quality re-encodes. The repo holds the better originals; landing the smaller copies adds nothing.
   - The features/v91 12 portraits (Misawa, Kobashi, Kawada…) are a THIRD encode, smaller than both v2's copies and the repo originals (v2's copies of those 12 names all match the repo). Skip.
   - Switcher copies agree 418/418 with v2's — same verdict, no separate landing.
3. **v2 scripts + shots + refs + sources: all missing, land (G1).** 19 scripts, `shots/` 130 files/39.5 MB, `refs/` 23/6.3 MB, `sources/` incl. the 4.99 MB 2K26 moveset table. (The brief's "6 build scripts" understates it — 19 top-level scripts plus `sources/decode/parse_charmoveset.py`.)
4. **movesets-run4 (209 JSONs, 108.2 MB): CONFIRMED missing, land (G2).** Max file 0.63 MB; held status was the only reason it wasn't landed.
5. **KoC2 + VPW2 renders: entirely local-only.** 155 rigged KoC2 GLBs + 142 fullcolor + 67 tex variants, 620 headshot/portrait JPGs, 764 renders; VPW2 98 assembled models + 4,940 part models + 1,906 textures. Zero matches in Bannon (all fetched subtrees) or western-heart. Land per G3/G4/G5.

## Skip list (1,104 files, 90.1 MB)

| Reason | Files |
|---|---|
| Headshot/portrait JPGs — content-dupe of repo `.b64` (sha256-verified) | 392 |
| Headshot/portrait JPGs — smaller re-encode; repo holds better original | 444 |
| Headshot/portrait JPGs — third encode (features/v91 12 portraits ×2) | 24 |
| Cross-variant dupes (arena copies, refs, roster/wrestlers, portraits, v1 `data/moveset-data.json`) | 141 |
| Run logs (`.log`/`.out`: batch, driver-relaunch, server, chrome) | 80 |
| Backups (`.bak`, `.v9base`) | 13 |
| Snapshot-sync staging + metadata (`pr-staging/`, `.muse-github-snapshot-sync.json`) | 10 |

Excluded before inventory (not in manifest): `.chrome-profile*` (~156 MB), `__pycache__`, `.git`, `node_modules`.

## Already in repo (866 files, 24.4 MB)

Round 1's coverage is real: all 211 v2 `app/data` files except the 8 agreed updates, both `app/models` GLBs, vendor JS, specs (`FEATURES_SPEC_2K.md`, `BUTTON_INPUTS_SPEC.md`, `MEASURED_GEOMETRY*.md`), `build_data_v2.py`, `split_data.py`, `make_sbs.py`/`make_sbs5.py`, `shot5.js`, `sources/jsfb_walk.py` + walk JSON, the live `app.js`/`index.html` (switcher) and `styles.css` (v91), plus the 836 `.b64`+manifest headshot/portrait files (repo-only rows, 839 total incl. `RENDERS.md` + 2 reassembly `.py` scripts).

## Blockers & risks for the landing lane

1. **Moving base:** `muse/web-upgrade` moved 3× during this survey. Re-check `muse/wrestling-arcade` head at push time; if it moved, re-verify the 8 live-path data overwrites and the archive routing still apply.
2. **G4 rate limit:** ~10,200 calls > 5,000/hr. Split across reset windows (see G4).
3. **`koc2_mdl_parse.py` dependency:** one file in `nakamura-side-by-side/work/koc2-model/`, outside this survey. Needed for the G5 regenerability claim; land it with G3 or confirm the owning lane lands it.
4. **Repo growth:** +468 MB GitHub (+290 MB Drive) on a repo that already carries 233 MB of EmulatorJS on this branch. No hard GitHub block (largest file 13.42 MB « 100 MB), but the repo is getting heavy; the coordinator may want G3/G4 on the same branch as G1/G2 or separate PRs per group (recommended: separate PRs — a failure in G4 shouldn't block G1's arena).
5. **Variant reconcile (not a blocker):** v2's ring2k26 app code is archived, not merged into the live app. Someone (not the landing lane) must eventually decide whether v2's `app.js` features belong in live `moveset-creator/app/`.
6. **PR size:** G3/G4 PRs are large by file count (2,945 / 9,933 files). GitHub renders big PRs slowly; batch into multiple commits per PR and verify via the compare API, not the recursive tree (truncation risk on verify — see the central-wiring lesson).

## Suggested order

G1 first (arena + live data — the headline items, smallest call count), then G2, then G3 (+ G5 Drive upload + manifest in the same run), then G4 last (rate-limit hog). Total GitHub: 13,693 files / 468.0 MB / ~14,000 API calls across all groups.
