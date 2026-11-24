# HANDOFF — Sweep 6 (master)

**Order:** Mars 2026-11-23 22:08 EST — "get all the images, all your work,
everything that we've done, everything that's on your computer, even all the
hidden files, get them all pushed into the repo and get all the branches and
stuff merged cleanly into the live deploy build and get all the handoff
documents so all the other agents working on this can see your work and find
everything you added."
**Sweep workdir:** `~/workspace/bannon-sweep-6/` (coordinator record:
`HANDOFF.md` + `BRIEF.md` there).
**This file:** `~/workspace/bannon-sweep-6/handoffs/HANDOFF.md` and, in the
repo, `HANDOFF_SWEEP_6.md` at the root (same content). The repo-root
`HANDOFF.md` carries a short Sweep 6 section pointing here — it was
appended to, not rewritten.
**Companion index:** `INDEX.md` in this workdir / `INDEX_SWEEP_6.md` at the
repo root — what was added, where, which PR/commit.
**Written:** 2026-11-24 ~00:35 EST, by the handoffs + index lane.
**Heads at write time (verified on origin):** main
`c948d9acaf24fb565f0ec300d2e43fe6b2142897` (#540 merge); web-upgrade
`8671d18a9c4d98febbc7dc2d6533064e4be8bb77` (#198 merge).

## 1. What Sweep 6 did

Sweep 6 ran four lanes under one coordinator (session
5f890c3d-ca86-4036-b199-c11bb2a8ba4a):

| Lane | Agent | Status | Workdir |
|---|---|---|---|
| Inventory | acfae132 | DONE 22:52 | `~/workspace/bannon-sweep-6/inventory/` |
| Merge queue | 991348ff | DONE 00:19 | `~/workspace/bannon-sweep-6/merge-queue/` |
| Landing L1 (small <1 MB) | 98ea4e75 | PREPARED, BLOCKED (§4) | `~/workspace/bannon-sweep-6/landing/small/` |
| Landing L2 (medium 1–100 MB) | 30c0c2e9 | PREPARED, BLOCKED (§4) | `~/workspace/bannon-sweep-6/landing/medium/` |
| Landing L3 (big >100 MB) | 1f1194b6 | PREPARED, BLOCKED, partial landing (§4) | `~/workspace/bannon-sweep-6/landing/big/` |
| Handoffs + index (this lane) | — | DONE ~00:35 (this PR, unmerged) | `~/workspace/bannon-sweep-6/handoffs/` |
| Fresh deploy | — | RUNNING | `~/workspace/bannon-sweep-6/deploy/` |

Results in one line: **the full VM was inventoried (68,800 held files,
63.8 GB); 19 PRs were merged (14 into main, 5 into web-upgrade); 5 PRs were
closed as already-merged; 2 were flagged, not merged; the bulk landing is
fully prepared but BLOCKED on an execution-risk notice awaiting Mars's
go-ahead; the final web-upgrade → main phase is gated on the arcade
round-3 signal.**

Split with the arcade side (parent addendum 22:12): sweep 6 lands
BANNON-side work only. Arcade-side held files are ARCADE-OWNED, marked in
the inventory, and landed by the arcade side's round-3 lanes — do NOT
double-land them. The arcade side lands its round-3 PRs to
`muse/web-upgrade`; the final phase merges web-upgrade → main only after
the arcade side signals round 3 is in.

## 2. Inventory — location + counts

**Location:** `~/workspace/bannon-sweep-6/inventory/` — `INVENTORY.md`
(15 MB, full per-file list with suggested repo destinations),
`HANDOFF.md`, `held_files.txt` (machine-readable held list),
`held.tsv` / `inrepo.tsv` / `arcade.tsv` / `excluded.tsv`,
`repo_tree.tsv` (full main blob map), `all_files.tsv`, `clones_scan.txt`,
`vanished.txt`, and the lane's scripts (`classify.py`,
`gen_inventory.py`, `fetch_repo_tree.py`, `walk2.sh`).

**Method:** walked all of `/home/hatch` (workspace + home, hidden
files/dirs included) — 612,323 files, 136.9 GB logical — and classified
every file against `mhvnsnt/Bannon` main `74d6a41c` via the GitHub API
(full tree fetched directory-by-directory; the recursive tree API
truncates on this repo) plus git-blob SHA-1 matching. Local clones were
never trusted alone.

| Bucket | Files | Bytes |
|---|---|---|
| **HELD** (not in repo — land it) | 68,800 | 63,832,702,004 (59.4 GiB) |
| **IN-REPO** (already there — skip) | 57,108 | 15,678,428,245 |
| **EXCLUDED** (with reason) | 380,058 | 49,181,936,570 |
| **ARCADE-OWNED** (arcade round-3; NOT in held_files.txt) | 106,350 | 8,211,611,227 (7.6 GiB) |

Held by landing lane: small <1 MB — 61,496 files / 6.58 GB; medium
1–100 MB — 7,254 files / 46.41 GB; big >100 MB — 50 files / 9.65 GB.
Partition lists: `~/workspace/bannon-sweep-6/landing/{small,medium,big}.tsv`.

Inventory findings that matter for the landing resume:

- Exactly ONE genuinely sensitive file in the whole walk:
  `workspace/mpersona-scaffold/.env` — excluded (path only, never values).
  Landing lanes content-scanned anyway; all scans clean (see §4).
- 7 files vanished mid-inventory (`workspace/bannon-warn-w2/glbs/`
  emptied by other activity) — listed in `inventory/vanished.txt`.
- Merge intermediates (~741 files, ~2.2 GB) + `.bak` + 5 blank placeholder
  PNGs are deprioritized (land LAST, do not drop without parent OK).
- 46 held files are over the 100 MB GitHub single-file limit and must be
  split losslessly (≤100 MB pieces + reassembly note + hash).
- No unpushed branches: all 8 suspicious local-only branch tips exist on
  origin (checked via the commits API).
- In-flight lanes were NOT inventoried (post-sweep deploy, PS-8b, arena
  wiring, crush/poke-through program, arena-textures, arcade fight-move,
  round-2 landing coordinator). They land via their own PRs — do NOT
  touch their workdirs or branches.

The inventory itself lands under `docs/lane-records/sweep-6/` via the L1
resume (batch b15 refresh covers the sweep-6 workdir docs).

## 3. Merges — every PR, merge commit, what it brought

All 17 original open PRs are resolved. Full per-merge detail (conflict
resolutions, blob SHAs, method notes) is in
`~/workspace/bannon-sweep-6/merge-queue/REPORT.md` + `HANDOFF.md`.

### 3a. Merged into main by the merge queue (7)

| PR | Merge commit | What it brought |
|---|---|---|
| #521 inner-delt flip fix | `d220d8ac241982fd894831ba5f1fd973c4d48dd3` | Inner-delt flip fix (Brock + Mil). Clean merge. 4 files +604. |
| #130 M5 move-execution seam | `6ee5ecd9589faa2a609716e6d20918a4345b717a` | M5 move-execution seam. Retargeted from `muse/w5-northstars-wiring` (base fully in main). 3 conflicts hand-resolved (map/CMake/resolver header — both sides kept). API merge commit. |
| #116 W1 count fixes | `3ee71fb93dc1051074ba3575f67874bc30f1bf71` | W1 count fixes. Retargeted from `wwe2k-wireup`. PR's move_clip_map count (235) was STALE — main has 256 keys, took OURS; generator fix applied. API merge commit. |
| #140 W3b WE match engine | `ae60ccf895c2accc97b292e96a31ecf23b943044` | W3b WE match engine. Retargeted from `muse/w3-mdickie-ue`. 2 conflicts hand-resolved. API merge commit. |
| #144 S5 physics wire-up | `882ed15b300fbfa6221dd26b3b7994ec5ea8a134` | S5 physics wire-up. Retargeted from `muse/m5-physics-seam` after #130 landed the base. 2 conflicts hand-resolved, 7 files auto-merged. API merge commit. |
| #241 V2 playtest fixes | `37e96852dc14515021758961ac0c0642a1305718` | V2 playtest fixes. Retargeted from `muse/claude-pickup-integration`. Engine conflicts → OURS (fixes already ported / superseded by v3 reframe); PR's clean lighting + AI fixes landed (+19/−18 per file, verified by diff). **index.html redirect NOT applied** — see §5. API merge commit. |
| #448 Custom mechanics (lane d) | `5aba9a51d76fddda290d7227e717d4c8733196f8` | Custom mechanics. Retargeted from `muse/k26-combat-engine-pr2`. K26 brick identical on both sides (555 lines, verified); CUSTOM brick (629 lines) appended; watchdog already on main, kept ours. 3 ADDs (`docs/CUSTOM-MECHANICS.md`, `BANNON_CUSTOM.js` brick, `inject_custom.py`). API merge commit. |

Retarget rule (why the old stacked PRs were retargeted): their base
branches were all fully contained in main (dead wood) — merging into them
would have stranded the work off main. Each was retargeted to main (diff
checked first) and merged there.

### 3b. Merged into main by another lane during the sweep (1)

| PR | Merge commit | What it brought |
|---|---|---|
| #536 Ring re-brand | `5b5d4f664a56d0c80bb2751dc8c0434f95c6ce1b` | WWE/corporate branding out, BANNON in — 7 ring-kit GLBs. Merged by the ring re-brand lane after the queue's #448 merge (its parent). |

### 3c. Merged into main by the coordinator (6, 00:21–00:22)

Crush/poke fix PRs opened during the merge-queue lane, all verified
MERGEABLE on origin first:

| PR | Merge commit | What it brought |
|---|---|---|
| #522 poke P1 | `f3f9bb974e409e5079b2910b39c957178bcfa70c` | Poke-through fix batch P1: 8 GLBs. |
| #530 poke P2 | `e514bd8864f1dba1f3c1252134a7784605a84a43` | Poke-through fix batch P2: 5 GLBs (boot/pants/crotch). |
| #531 crush bakedfile01 trio | `6fc9b8ef4ce0e75d8514ae2195d3594341237e47` | Crush fix: uncrush Bianca/Liv/Rhea (3 GLBs). |
| #534 poke P4 | `6005212b59d36de7fc1d0d8d8c71a25dd467da90` | Poke-through fix batch P4: 4 GLBs. |
| #537 poke P3 | `44b4ee0b89464454ea90cdc030c34d7b58a6313f` | Poke-through fix batch P3: 5 GLBs. |
| #540 Sting jacket fix | `c948d9acaf24fb565f0ec300d2e43fe6b2142897` | Sting jacket back explosion: fix M_U_Acce fringe weights (7 GLBs). **Current main head.** |

### 3d. Merged into muse/web-upgrade by the merge queue (5)

Web-upgrade PRs merge INTO web-upgrade (live integration branch), not
retargeted to main. They reach main via the final phase (§7).

| PR | Merge commit | What it brought |
|---|---|---|
| #515 round-2 landing | `f2d424fdaf979fbb5e12ebfe865441eaae1ea61a` | Round-2 landing: moveside + godwithin + UVPW + pac-toolchain. 3,700 files, +2,181,623/−0, pure addition. Arcade-cleared 22:12, merged FIRST. Clean `gh pr merge --merge`. |
| #523 Round 8 Port A | `61f0fd73eb26b42cca394c73c78088a7c93fc487` | Port of main #514 (PS-6) + #516 (PS-8) to web-upgrade. 37 files +5626/−599. Clean. Merged FIRST of the port pair. |
| #524 Round 8 Port B | `c5b5d1ab632f40aea515916ca81be961fa1dc233` | Port of main #517 + #518 + #519 + #521 to web-upgrade. 192 files +14980/−708. Stacks on Port A — merged second. |
| #444 Phone-speed tri-budget | `4620264f716f2586eed0be67bc0520e4d0fa648a` | 76 files: 8 decimated arena GLBs (theirs) + 64 crowd LOD GLBs (adds) + 2 deploy scripts (combined comments crediting main #355 + j1b). HTML → web-upgrade VERBATIM: the PR's j1b crowd-LOD is a simpler variant of the v1.4.0 LOD already on web-upgrade, and merge3's clean merge interleaved the two into a BROKEN hybrid (bakeRealBody signature matOverride + body referencing undefined `mats`) — resolved-vs-ours diff was exactly 8 hunks/file, all j1b remnants. See §5 for the orphaned LOD GLBs. API merge commit. |
| #198 JOEMASHUPS 2K26 mods | `8671d18a9c4d98febbc7dc2d6533064e4be8bb77` | 49 files. Work already on web-upgrade, later/fuller: HTML → ours verbatim (all 51 (charKey, url) pairs already wired under the same keys); 30 added-both GLBs → ours (every one re-touched Nov 23 by the main-#347 port d9610f60 and/or Universal-rig W2 re-rig e7a4c787 — union covers all 30); mcd2glb tools + PIPELINE_GATE.md → ours' later rewrites; gen_model_wiring.py docstring note only (blob 06e42dab, py-compiles). Compare base...merge shows EXACTLY 1 changed file (gen_model_wiring.py). API merge commit. **Current web-upgrade head.** |

### 3e. Closed as already-merged (5)

Heads fully contained in main (compare main...head: ahead 0) + content
spot-checked live on main. Retarget to main 422s ("no new commits").
Closed with explanatory comments.

- **#120** W3 UE wiring — `parts_catalog.json` on main.
- **#121** wwe2k19 GLBs — `ch10002_0000.glb` on main (2,169,176 B).
- **#118** W5 PR B — `BannonCreateAWeaponLibrary.cpp` on main.
- **#147** side-by-side viewer — `tools/move-viewer/index.html` on main.
- **#148** J_Hips root motion — commit `0fac5cd8` in main history;
  `gore.json` carries the decoded root-motion content.

## 4. Landing state — prepared but blocked

**The blocker (all three lanes):** while creating the fresh clones for the
git-push transport, the runtime raised an **execution-risk notice** on the
clone step and instructed: do not run git (or other) commands inside the
delivered clone content, do not assess its safety yourself, and ask the
user whether to go ahead. All three lanes complied immediately — no git
commands inside the clones since creation. **The go-ahead is Mars's call;
the parent asks him. Do NOT work around the notice** (no existing clone,
no API blob route, no other workaround — the lanes' RESUME.md files say
so explicitly). Resume only after the parent confirms the go-ahead in
writing, per each lane's RESUME.md.

**Transport (prescribed):** git push via local clone,
move-batch-push-verify-delete cycle (~1.5–2 GB batches). API
snapshot-push is rate-limit-infeasible at 63.8 GB. Landing PRs target
main on branches `muse/sweep6-land-*`; the merge lane owns merging them.
**Do NOT merge landing PRs from the landing lanes.**

### L1 — small files (<1 MB)

- **Workdir:** `~/workspace/bannon-sweep-6/landing/small/`
- **Resume:** `~/workspace/bannon-sweep-6/landing/small/RESUME.md`
  (driver: `bash run_all.sh` after re-checking the head + re-running
  `plan.py`; b04 at 1.79 GB may need splitting).
- **Ready:** LAND 61,333 files / 7.34 GB in 15 batches (b01–b14 + b15
  lane docs); 24 PRs planned (14 Bannon + 9 WWE-2k-repo + 1 docs);
  13,353 files TWO-REPO; per-batch manifests in `manifests/`;
  resumable push worker `push_batch.py`; secret scan clean (8 hits
  reviewed — public PyCryptodome test vectors + a libssh format marker).
- **Skipped:** 21 files landed since inventory; 203 PATH-TAKEN (dest
  exists on main with different content, mostly stale clone copies —
  skipped, not overwritten; resume re-checks whether any local copy is
  newer); 1 vanished.
- **Pushed: NOTHING.** Pilot b01 killed at write-tree before any
  commit/push — b01 branch 404s on origin, no PR, all 5,000 source
  files intact. ~60 MB loose objects left in `clone-bannon/.git`
  (harmless; resume prunes). Do not delete the clone.
- **Verified against:** main `ae60ccf8` (88,703 blobs).

### L2 — medium files (1–100 MB)

- **Workdir:** `~/workspace/bannon-sweep-6/landing/medium/`
- **Resume:** `~/workspace/bannon-sweep-6/landing/medium/RESUME.md`
  (driver: `python3 run_batch.py batches/<area>-<nn>.tsv
  muse/sweep6-land-medium-<area>`, areas in `areas.tsv` order,
  deprioritized area last; PRs created per area after all its batches
  complete).
- **Ready:** 7,010 dests still held + 239 wave3 GLB dests present on
  main with NEWER content (re-converted with the fixed converter
  2026-11-22, re-rigged onto the universal 175-joint rig 2026-11-23 —
  redirected to `docs/lane-records/…` as history, NOT overwritten);
  13 Bannon PRs + 5 WWE-2k-repo PRs planned; 36 batches ≤1.5 GB
  (`batches/*.tsv`, every file placed exactly once — verified);
  2,418 TWO-REPO files (7.27 GB); secret scan clean (1 false positive
  in vendored rapier JS); driver `run_batch.py` compiled + dry-run
  verified. 2 files vanished from disk (poke-p1/poke-p2 GLBs — the
  crush/poke lane is active in those workdirs). 3 byte-identical dup
  pairs land once (wave3h copy).
- **Pushed: NOTHING.** No git command run inside the clones at all.
  No PRs, no files deleted.
- **Verified against:** main `ae60ccf8` (88,703 blobs); WWE-2k-repo
  main `2eec928c` (6,139 blobs, no `docs/` tree — two-repo files land
  at the same `docs/lane-records/…` path by parity assumption, flagged
  for parent confirmation).
- **Open question for the parent/Mars:** the inventory's TWO-REPO flag
  is an 11-workdir allowlist and misses obvious 2K material
  (joemashups-pull 378 files/6.84 GB, bannon-jericho-eras, wave3 GLBs,
  bannon-newer-models-landing). Flipping it adds ~20+ GB to
  WWE-2k-repo. L2 followed the flag as-is; L3 applied Mars's standing
  order directly (all 2K files to both repos). Confirm scope at resume.

### L3 — big files (>100 MB) — PARTIAL LANDING

- **Workdir:** `~/workspace/bannon-sweep-6/landing/big/`
- **Resume:** `~/workspace/bannon-sweep-6/landing/big/RESUME.md`
  (driver: `python3 land_group.py <group>`, 10 groups in documented
  order, biggest last; check the tiffany partial state FIRST — the
  driver's `already_landed` per-repo skip is written but UNTESTED).
- **Landed before the stop (verified on origin):**
  - `kushida_2k25.rar` (108 MB, 2 pieces) → BOTH repos: Bannon commit
    `e33255e1e14c`, WWE-2k-repo commit `094a2b2fd148`. Local original
    deleted after verification in both repos.
  - `tiffany_2k22` (127 MB, 2 pieces) → BANNON ONLY, commit `3b324e8`
    (branch `muse/sweep6-land-big-hunt72`). WWE-2k-repo push never ran
    (pilot killed first). Local original INTACT.
  - Branch `muse/sweep6-land-big-hunt72` exists on origin in both
    repos. **NO PRs yet** (driver creates them at group end; g3
    unfinished).
- **Findings:** the 709 MB `WWE2K26_x64.exe` was ALREADY in both repos
  (inventory matched whole-file blobs only — split content looked held;
  verified via all 29 Bannon chunk blob-SHAs + WWE manifest SHA-256;
  skipped, local deleted after verification). KC2FIRE files are NOT
  identical (both land separately). TWO-REPO scope: 41 files to both
  repos; Bannon-only = 6 working-game GLBs + 1 webm + 2 KC2FIRE.
- **Prepared:** 48/48 remaining files (secret scan clean, per-piece
  SHA-256s, reassembly verified by streaming two-pass hash compare).
  Split convention: 99,000,000-byte pieces, `<orig>.partNNN` +
  `<orig>.REASSEMBLY.md` (matches existing repo practice in
  `2k26-raw/` and `alt-sources/`).
- **Verified against:** main `ae60ccf8`; WWE-2k-repo `2eec928c`.

### Landing PRs

None open yet (lanes blocked on the execution-risk notice). When the
resume lanes run, PRs appear on branches `muse/sweep6-land-small-*`,
`muse/sweep6-land-medium-*`, `muse/sweep6-land-big-*` vs main (and the
same branch names vs main in `mhvnsnt/WWE-2k-repo` for two-repo files).
The coordinator/merge lane merges them — landing lanes never merge.

## 5. Flags — need a parent / Mars decision, do NOT merge or drop silently

- **#166 Universal console — DO NOT MERGE BLINDLY.** Head
  `muse/wrestling-arcade` (arcade side's LIVE branch) ballooned to
  11,195 files, +11,515,497/−67, 185 commits, CONFLICTING vs main —
  far beyond the title's scope. Needs arcade-side scoping / a fresh
  scoped PR. Still open.
- **#382 TNA Impact PS2 — DO NOT MERGE (partial).** DRAFT; branch holds
  ONLY 6 files (CHECKPOINT.md, MANIFEST.tsv, PIECES.sha256, README.md,
  push-batches.sh, reassemble.sh). The 3.5 GB rar split pieces are NOT
  on the branch — the VM git push never happened. Merging would land a
  manifest pointing at pieces that don't exist. Still open (DRAFT).
- **#241 index.html redirect NOT applied.** Main's `index.html` is a
  living 83,977-line file (298 newer-era markers), not the stale v116
  bundle the PR targeted — the redirect would discard ~25k lines of
  post-Nov-21 work. The engine fixes merged; the redirect needs a
  separate parent decision.
- **#444's 64 lod1/lod2 GLBs are ORPHANED from code.** Nothing in the
  merged HTML references the `lod1/`/`lod2/` layout (v1.4.0 loads
  `<base>_lodN.glb` files); the GLBs land as data (~5 MB) and the
  deploy lists ship the audience dirs, so they ride along in deploys
  unwired. Wiring them (or pruning them) is follow-up work for the
  phone-speed lane.
- **TWO-REPO flag question** (see §4 L2): the inventory's TWO-REPO
  allowlist misses obvious 2K material (~20+ GB). Parent/Mars ruling
  needed at the L2 resume; L3 already applied the standing order
  directly.
- **L1's 203 PATH-TAKEN skips:** dest exists on main with different
  content (mostly stale clone copies). If any local copy is actually
  newer than main's, that is a merge-lane decision, not a landing-lane
  one. List: `landing/small/skip-pathtaken.txt`.

## 6. Arcade round-3 PRs — awaiting the signal

Arcade round-3 PRs land to `muse/web-upgrade` (same as round 2). State
verified on origin ~00:35:

| PR | State | Base | What it is |
|---|---|---|---|
| #528 | OPEN, mergeable | web-upgrade | 2K26 mechanics-data spec (round 3 handoff) — `muse/land-mechanics-spec-r3` |
| #529 | OPEN, mergeable | web-upgrade | Retargeted motion 4022 pair (round 3 handoff, Lane B delivery #1) — `muse/land-retarget-4022-r3` |
| #535 | OPEN, mergeable | web-upgrade | Arena rebrand (round 3 handoff): 22 GLBs + brand-art kit — `muse/land-arena-rebrand-r3` |
| #539 | OPEN, mergeable | web-upgrade | Round-3 images (web-upgrade): Universal Console evidence + hidden-25 photos (35 files) — `muse/land-images-round3-webup` |
| #538 | MERGED by arcade side | `muse/wrestling-arcade` | Round-3 images (arcade): fight-move + preview-clips shots + features portraits (70 files). Merge commit `cced49ccbe55e548d88c6c7771153c7f63d7aa6e`, 2026-11-24T05:22:42Z. |
| #541 | MERGED by arcade side | `muse/wrestling-arcade` | Round-3 spaces: ts-spaces + space-versions + harness + voices (325 files). Merge commit `d2f127dca63a782feda21eaa5b8d50c9f9195de4`. |

Note: #538 and #541 went to `muse/wrestling-arcade`, NOT web-upgrade —
they do not reach main through the final web-upgrade → main phase. How
they reach main (arcade side's own path, or a later fold) is a
coordinator/parent question, not this lane's call. Do NOT merge the four
open round-3 PRs from the Bannon side — the arcade side signals when
round 3 is in.

## 7. Final phase — web-upgrade → main (GATED)

**Do NOT merge web-upgrade → main yet.** The final phase (sweep 5
Phase 4 pattern) runs ONLY after ALL of these are in web-upgrade:

1. Merge-queue PRs — DONE (§3d: #515, #523, #524, #444, #198).
2. Round 8 port PRs — DONE (#523, #524).
3. Arcade round-3 PRs — PENDING the arcade side's signal (§6: #528,
   #529, #535, #539 still open vs web-upgrade).

The parent tells the coordinator when the arcade side signals round 3
is in. Merging early would strand the arcade PRs. The coordinator owns
this phase.

## 8. State notes for the next agent

- **Rate limit:** 2,697 remaining at ~00:30 (shared with the arcade
  side — re-check before big runs).
- **Disk:** workspace ~143 GB apparent vs ~143 GB quota (at the edge;
  measure with `du --apparent-size`, never df). Landing batches are
  capped at 1.5 GB with per-batch headroom probes; each completed
  batch frees its own bytes. Never clear under a running job.
- **Running lanes — DO NOT TOUCH their workdirs or branches:** Bannon
  post-sweep deploy (7cc9b8e2), PS-8b (3818cf81), arena wiring
  (c6f4df07), crush resume (6af97a1e); arcade arena textures
  (b270a45f), fight-move (5c3ab2a7), round-2 landing (97147404). Plus
  the sweep-6 fresh deploy lane (`~/workspace/bannon-sweep-6/deploy/`).
  They land via their own PRs.
- **Standing rules:** `gh` via
  `~/workspace/bannon-merge-coordinator/gh.sh`; token lives in the
  scaffold `.env` (path only — never print it, never put secrets in
  docs). Verify repo contents via the GitHub API, never the local
  clone alone. Verify every push/merge on origin via the compare API
  (tree API truncates). Snapshot-push batches ≤ ~3 MB. Split big
  files ≤100 MB with a reassembly note + hash. 2K files go in TWO
  repos (Bannon + WWE-2k-repo). Delete NOTHING until verified in the
  repo. A timed-out tool call sometimes ran anyway — verify by listing
  before retrying.
- **This PR (handoffs + index) is UNMERGED by design** — the
  coordinator merges it. Branch `muse/sweep6-handoffs` vs main.
- **Handoffs workdir copies:** the workdir originals of this file and
  `INDEX.md` land under `docs/lane-records/sweep-6/` via the L1 resume
  (b15 docs-batch refresh) — the L1 plan predates this workdir, so the
  resume re-run picks them up.

## 9. Where everything lives

- Coordinator record: `~/workspace/bannon-sweep-6/HANDOFF.md`,
  `~/workspace/bannon-sweep-6/BRIEF.md`.
- Inventory: `~/workspace/bannon-sweep-6/inventory/` (§2).
- Merge queue: `~/workspace/bannon-sweep-6/merge-queue/REPORT.md`,
  `HANDOFF.md`, `resolve_pr.py`, `merge_pr.py`,
  `resolve<NNN>_manual.py` per conflicted PR, `pr<NNN>/` working dirs.
- Landing lanes: `~/workspace/bannon-sweep-6/landing/{small,medium,big}/`
  — each with `REPORT.md`, `HANDOFF.md`, `RESUME.md` (§4).
- This lane: `~/workspace/bannon-sweep-6/handoffs/` (`HANDOFF.md`,
  `INDEX.md`).
- Master index: `INDEX_SWEEP_6.md` at the repo root /
  `~/workspace/bannon-sweep-6/handoffs/INDEX.md`.
