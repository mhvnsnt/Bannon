# INDEX — Sweep 6 (what was added, where, which PR/commit)

**Sweep:** 2026-11-23 22:08 EST – 2026-11-24 ~00:35 EST (Mars's order:
land everything on the VM, merge all branches cleanly into main, write
handoffs so other agents can find everything).
**Companion:** `HANDOFF_SWEEP_6.md` at the repo root /
`~/workspace/bannon-sweep-6/handoffs/HANDOFF.md` (the full story).
**This file:** `~/workspace/bannon-sweep-6/handoffs/INDEX.md` and, in the
repo, `INDEX_SWEEP_6.md` at the root (same content).
**Heads at write time (verified on origin):** main
`c948d9acaf24fb565f0ec300d2e43fe6b2142897`; web-upgrade
`8671d18a9c4d98febbc7dc2d6533064e4be8bb77`.

How to use this index: find the thing, read its PR/commit, fetch it from
the repo at that commit (or from the workdir path given). Workdir paths
are on the Muse VM under `/home/hatch/`; repo paths are in
`mhvnsnt/Bannon` unless marked WWE-2k-repo.

## 1. Merges into main (14)

### 1a. Merge queue (7)

| PR | Merge commit | What / where |
|---|---|---|
| #521 | `d220d8ac241982fd894831ba5f1fd973c4d48dd3` | Inner-delt flip fix (Brock + Mil). 4 files, +604. |
| #130 | `6ee5ecd9589faa2a609716e6d20918a4345b717a` | M5 move-execution seam. Retargeted from `muse/w5-northstars-wiring`. Key files: `NORTHSTAR_SYSTEM_MAP.md`, `CMakeLists.txt`, `BannonCombatResolver.h` (3 conflicts hand-resolved, both sides kept). |
| #116 | `3ee71fb93dc1051074ba3575f67874bc30f1bf71` | W1 count fixes. Retargeted from `wwe2k-wireup`. move_clip_map count kept at main's 256 keys (PR's 235 stale); generator fix applied. |
| #140 | `ae60ccf895c2accc97b292e96a31ecf23b943044` | W3b WE match engine. Retargeted from `muse/w3-mdickie-ue`. 2 conflicts hand-resolved (WeMatchRules line into constructor; property before `private:`). |
| #144 | `882ed15b300fbfa6221dd26b3b7994ec5ea8a134` | S5 physics wire-up. Retargeted from `muse/m5-physics-seam`. 2 conflicts hand-resolved, 7 files auto-merged. |
| #241 | `37e96852dc14515021758961ac0c0642a1305718` | V2 playtest fixes. Retargeted from `muse/claude-pickup-integration`. Landed: lighting + AI fixes in `BANNON_v150.html` / `BANNON_v150.src.html` (exposure, bloom, arena lights, apron/titantron canvas-brand removal, AI waits for entrances). NOT landed: index.html redirect (see §5). |
| #448 | `5aba9a51d76fddda290d7227e717d4c8733196f8` | Custom mechanics (lane d). Retargeted from `muse/k26-combat-engine-pr2`. Added: `docs/CUSTOM-MECHANICS.md`, `BANNON_CUSTOM.js` brick (CUSTOM brick, 629 lines, appended after the identical-on-both-sides K26 brick), `inject_custom.py`. |

### 1b. Other lane (1)

| PR | Merge commit | What / where |
|---|---|---|
| #536 | `5b5d4f664a56d0c80bb2751dc8c0434f95c6ce1b` | Ring re-brand: WWE/corporate branding out, BANNON in. 7 ring-kit GLBs. |

### 1c. Coordinator (6)

| PR | Merge commit | What / where |
|---|---|---|
| #522 | `f3f9bb974e409e5079b2910b39c957178bcfa70c` | Poke-through fix batch P1: 8 GLBs. |
| #530 | `e514bd8864f1dba1f3c1252134a7784605a84a43` | Poke-through fix batch P2: 5 GLBs (boot/pants/crotch). |
| #531 | `6fc9b8ef4ce0e75d8514ae2195d3594341237e47` | Crush fix (bakedfile01 trio): uncrush Bianca/Liv/Rhea, 3 GLBs. |
| #534 | `6005212b59d36de7fc1d0d8d8c71a25dd467da90` | Poke-through fix batch P4: 4 GLBs. |
| #537 | `44b4ee0b89464454ea90cdc030c34d7b58a6313f` | Poke-through fix batch P3: 5 GLBs. |
| #540 | `c948d9acaf24fb565f0ec300d2e43fe6b2142897` | Sting jacket back explosion: fix M_U_Acce fringe weights, 7 GLBs. Current main head. |

## 2. Merges into muse/web-upgrade (5)

Reach main only via the final web-upgrade → main phase (gated on the
arcade round-3 signal — see HANDOFF §7).

| PR | Merge commit | What / where |
|---|---|---|
| #515 | `f2d424fdaf979fbb5e12ebfe865441eaae1ea61a` | Round-2 landing: moveside + godwithin + UVPW + pac-toolchain. 3,700 files, +2,181,623/−0, pure addition. |
| #523 | `61f0fd73eb26b42cca394c73c78088a7c93fc487` | Round 8 Port A: main #514 (PS-6) + #516 (PS-8) ported to web-upgrade. 37 files. |
| #524 | `c5b5d1ab632f40aea515916ca81be961fa1dc233` | Round 8 Port B: main #517 + #518 + #519 + #521 ported to web-upgrade. 192 files. |
| #444 | `4620264f716f2586eed0be67bc0520e4d0fa648a` | Phone-speed tri-budget, 76 files: 8 decimated arena GLBs + 64 crowd LOD GLBs (`lod1/`/`lod2/` layout — ORPHANED from code, see §5) + 2 deploy scripts. HTML kept web-upgrade verbatim (v1.4.0 LOD). |
| #198 | `8671d18a9c4d98febbc7dc2d6533064e4be8bb77` | JOEMASHUPS 2K26 mods, 49 files — net effect ~1 file: `gen_model_wiring.py` docstring note only (blob 06e42dab). Everything else was already on web-upgrade, later/fuller. Current web-upgrade head. |

## 3. Closed as already-merged (5) — nothing new landed

| PR | Proof on main |
|---|---|
| #120 W3 UE wiring | `parts_catalog.json` on main |
| #121 wwe2k19 GLBs | `ch10002_0000.glb` on main (2,169,176 B) |
| #118 W5 PR B | `BannonCreateAWeaponLibrary.cpp` on main |
| #147 side-by-side viewer | `tools/move-viewer/index.html` on main |
| #148 J_Hips root motion | commit `0fac5cd8` in main history; `gore.json` |

## 4. Inventory files (workdir — land under `docs/lane-records/sweep-6/` via L1 resume)

All in `~/workspace/bannon-sweep-6/inventory/` unless noted.

| File | What it is |
|---|---|
| `INVENTORY.md` (15 MB) | Full inventory: summary + per-dir tables + full 68,800-file held list with suggested repo destinations + excluded/arcade/git-held sections. |
| `HANDOFF.md` | Inventory lane handoff (method, verification, follow-ups). |
| `held_files.txt` | Machine-readable held list (68,801 lines: 68,800 held + INVENTORY.md itself). Arcade-owned NOT in here. |
| `held.tsv` / `inrepo.tsv` / `arcade.tsv` / `excluded.tsv` | Full per-file tables (size, path, repo path / reason). |
| `repo_tree.tsv` | Full main blob map at `74d6a41c` (sha, size, repo path). |
| `all_files.tsv` (+ `all_files.d/`) | The full 612,323-file walk. |
| `clones_scan.txt` | 62 local git clones scanned for unpushed work. |
| `vanished.txt` | 7 files that disappeared mid-inventory (bannon-warn-w2 GLBs). |
| `classify.py` / `gen_inventory.py` / `fetch_repo_tree.py` / `walk2.sh` | Lane scripts (re-runnable; hash checkpoint in `hash_results.tsv`). |
| `~/workspace/bannon-sweep-6/landing/{small,medium,big}.tsv` | Held partition lists by size lane. |

Counts: HELD 68,800 files / 63,832,702,004 B; IN-REPO 57,108;
EXCLUDED 380,058; ARCADE-OWNED 106,350 files / 8,211,611,227 B.
Top held dirs: `joemashups-pull` 613 files / 10.3 GB;
`bannon-jericho-eras` 2,044 / 7.1 GB; `bannon-full-2k26-pull` 13,285 /
5.8 GB; `bannon-working-game` 6,858 / 4.8 GB;
`bannon-merge-coordinator` 1,492 / 3.4 GB. Full table: INVENTORY.md §1a.

## 5. Landing plans (workdir — NOT landed yet; resume per RESUME.md)

### L1 small — `~/workspace/bannon-sweep-6/landing/small/`

| File | What it is |
|---|---|
| `RESUME.md` | Exact resume steps (re-check head → re-run plan → `bash run_all.sh`). |
| `REPORT.md` / `HANDOFF.md` | Lane report + checkpoint log. |
| `plan.tsv` / `plan-summary.json` | Landing plan: 61,558 rows, 15 batches (b01–b14 files + b15 docs). LAND 61,333 files / 7.34 GB; 13,353 two-repo. |
| `manifests/*.tsv` (24) | Per-batch manifests (src, size, sha, dest, mode). |
| `push_batch.py` / `run_all.sh` | Resumable push worker + driver (Bannon → WWE → b15). |
| `plan.py` / `rebatch.py` / `gen_manifests.py` / `add_docs_batch.py` / `fetch_tree2.py` | Plan builder / batch packer / manifest + docs-batch generators / tree fetcher. |
| `skip-inrepo.txt` / `skip-pathtaken.txt` / `vanished.txt` | 21 landed-since / 203 PATH-TAKEN / 1 vanished. |
| `secret-patterns.txt` / `secret-hits.txt` | Secret scan: 8 hits, all reviewed safe. |
| `clone-bannon/` | Blobless clone at `ae60ccf8` (empty work tree, hooks disabled). DO NOT run git inside it until Mars clears it. |
| `tree-bannon.tsv` / `tree-wwe2k.tsv` | Fresh main trees at `ae60ccf8` / WWE main. |

Planned branches: `muse/sweep6-land-small-<area>-b<NN>` (24 PRs: 14
Bannon + 9 WWE-2k-repo + 1 docs). Pushed: nothing. 0 PRs.

### L2 medium — `~/workspace/bannon-sweep-6/landing/medium/`

| File | What it is |
|---|---|
| `RESUME.md` | Exact resume runbook (clearance gate → per-batch driver calls → per-area PR creation). |
| `REPORT.md` / `HANDOFF.md` | Lane report (§7 = blocker) + checkpoint log. |
| `worklist.tsv` | Resolved worklist: 7,249 pushable (all → `docs/lane-records/…`), 2,418 TWO-REPO, 420 deprioritized last. |
| `areas.tsv` | 13 areas → 13 Bannon PRs (+ 5 WWE PRs: misc-01/03/04/06/08). |
| `batches/*.tsv` (36) | Batch manifests, ≤1.5 GB each; every file placed exactly once (verified). Receipts (`*.receipt.json`) appear as batches complete. |
| `run_batch.py` | Batch driver (move-batch-push-verify-delete; compiled + dry-run verified). |
| `destmap.tsv` | INVENTORY.md §1b parsed (68,794 rows). |
| `repo_tree_current.tsv` / `wwe_tree.tsv` | Main tree at `ae60ccf8` (88,703 blobs) / WWE tree at `2eec928c` (6,139 blobs). |
| `secret_hits.txt` / `secret_patterns.txt` / `textfiles.txt` | Secret scan: clean (1 false positive, vendored rapier JS). |
| `clone-bannon/` / `clone-wwe/` | Blobless clones (NO git command run inside them yet). DO NOT run git inside them until Mars clears it. |

Planned branches: `muse/sweep6-land-medium-<area>`. Pushed: nothing.
0 PRs.

### L3 big — `~/workspace/bannon-sweep-6/landing/big/`

| File | What it is |
|---|---|
| `RESUME.md` | Exact resume steps (re-verify → check tiffany partial state → `land_group.py` per group in order). |
| `REPORT.md` / `HANDOFF.md` | Lane report (exe finding, KC2FIRE, TWO-REPO scope) + status table + checkpoint log. |
| `groups.json` | 10 group definitions (branch, repos, files), smallest-max-file first. |
| `land_group.py` | Driver (v2: mktree, no index; streaming, no staged pieces). Includes UNTESTED `already_landed` per-repo skip — watch the first file on resume. |
| `prepared_index.json` + `manifests/<group>/*.prepared.json` | 48 prepared files: sizes, SHA-256s, piece lists, secret-scan + reassembly verification. |
| `manifests/g3-hunt72/*.json` | Completed manifest (kushida, both repos). |
| `check_held.py` / `check_held_results.tsv` | Held re-verification vs main at stop time. |
| `g3-hunt72.log` | Pilot log (two pushes + kill point). |

**Partial landing (on origin, branch `muse/sweep6-land-big-hunt72`,
NO PRs yet):**

| File | Repo path (branch `muse/sweep6-land-big-hunt72`) | Commit |
|---|---|---|
| `kushida_2k25.rar` (108 MB, 2 pieces) | `docs/lane-records/bannon-hunt-72/batch-c/downloads/kushida_2k25.rar.part000–001` + `.REASSEMBLY.md` | Bannon `e33255e1e14c`; WWE-2k-repo `094a2b2fd148` |
| `tiffany_2k22` (127 MB, 2 pieces) | `docs/lane-records/bannon-hunt-72/batch-d1/downloads/tiffany_2k22.part000–001` + `.REASSEMBLY.md` | Bannon `3b324e8` ONLY (WWE push never ran; local intact) |

Skipped (already in both repos, verified): `WWE2K26_x64.exe` (709 MB)
— Bannon `2k26-raw/extracted/fg04/WWE2K26_x64.exe.part000–028`.
Planned branches: `muse/sweep6-land-big-<group>` (10 groups).

## 6. Flags (open items — see HANDOFF §5 for detail)

| Item | Status | Where to follow up |
|---|---|---|
| #166 Universal console | OPEN, CONFLICTING, ballooned (11,195 files) — needs arcade-side scoping | Arcade side; do NOT merge blindly |
| #382 TNA Impact PS2 | OPEN (DRAFT) — 6 manifest files only; 3.5 GB pieces never pushed | VM git push never happened; do NOT merge partial |
| #241 index.html redirect | NOT applied (would discard ~25k lines of post-Nov-21 work) | Parent decision |
| #444 orphaned LOD GLBs | 64 lod1/lod2 GLBs unwired (v1.4.0 loads `<base>_lodN.glb`) | Phone-speed lane follow-up |
| TWO-REPO flag gap | Inventory allowlist misses ~20+ GB of obvious 2K material | Parent/Mars ruling at L2 resume |
| L1 203 PATH-TAKEN skips | Dests exist on main with different content | `landing/small/skip-pathtaken.txt`; merge-lane decision if any local copy is newer |

## 7. Arcade round-3 PRs (state verified on origin ~00:35)

| PR | State | Base | What |
|---|---|---|---|
| #528 | OPEN, mergeable | web-upgrade | 2K26 mechanics-data spec |
| #529 | OPEN, mergeable | web-upgrade | Retargeted motion 4022 pair |
| #535 | OPEN, mergeable | web-upgrade | Arena rebrand: 22 GLBs + brand-art kit |
| #539 | OPEN, mergeable | web-upgrade | Round-3 images (web-upgrade): 35 files |
| #538 | MERGED (`cced49cc`) | `muse/wrestling-arcade` | Round-3 images (arcade): 70 files |
| #541 | MERGED (`d2f127dc`) | `muse/wrestling-arcade` | Round-3 spaces: 325 files |

## 8. Sweep-6 records (workdir + repo)

| Record | Workdir | Repo |
|---|---|---|
| Coordinator HANDOFF | `~/workspace/bannon-sweep-6/HANDOFF.md` | lands via L1 b15 (`docs/lane-records/sweep-6/`) |
| Coordinator BRIEF | `~/workspace/bannon-sweep-6/BRIEF.md` | lands via L1 b15 |
| Master handoff (this sweep) | `~/workspace/bannon-sweep-6/handoffs/HANDOFF.md` | `HANDOFF_SWEEP_6.md` (root; this PR) |
| Master index (this sweep) | `~/workspace/bannon-sweep-6/handoffs/INDEX.md` | `INDEX_SWEEP_6.md` (root; this PR) |
| Root HANDOFF.md Sweep 6 section | — | `HANDOFF.md` §8 (appended; this PR) |
| Merge-queue tooling | `~/workspace/bannon-sweep-6/merge-queue/` (`resolve_pr.py`, `merge_pr.py`, `resolve<NNN>_manual.py`, `pr<NNN>/`) | lands via L1 b15 |
| Deploy lane | `~/workspace/bannon-sweep-6/deploy/` | (running; lands via its own PR) |
