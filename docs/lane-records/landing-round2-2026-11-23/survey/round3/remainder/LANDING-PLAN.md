# Landing Plan — Round 3, Survey S3 (remainder sweep, arcade side)

Survey date: 2026-11-23 ~23:12–23:58 EST. **Read-only survey; nothing was pushed,
merged, modified, or deleted.** Companion file: `manifest.tsv` in this directory
(group-level rows: src, proposed dest, bytes, files, verdict, notes). Per-file
split lists for the two partial groups: `aki_banks_neither.json`
(5,755 files), `aki_previews_neither.json` (8,978 files).
Survey scripts: `fetch_round3.py`, `compare_offline.py`, `compare_full.py`,
`fetch_results.json`, `full_compare.json`, `appcopy_compare.json`.
Fetched trees saved under `survey/round3/_trees/` for reuse.

**Post-survey corrections (S2 reconciliation + spaces verdict, ~23:5x EST):**
the shots* LAND set dropped 18 → 15 (3 solid-black captures removed), FM-1
dropped 94 → 80 (14 local-dupe shots removed), and a new SP-1 spaces group
(277 files) was added. See "S2 reconciliation" and "Spaces-home verdict" below.

## Repo heads at survey time (re-check at push time — all heads move)

| Repo / branch | Head | Notes |
|---|---|---|
| Bannon `main` | `37e96852dc14` | Moved during survey (was `ae60ccf895` at spawn) — sweep merged |
| Bannon `muse/web-upgrade` | `c5b5d1ab632f` → `4620264f71` | Moved during final reconciliation (arena-rebrand PR #535 era; #535 OPEN, handed to sweep). FM-1/MS-1 landing lanes re-check at push time as usual |
| Bannon `muse/wrestling-arcade` | `14f9b18a7e75` | Stable during survey |
| western-heart `main` | `ebfd81e13f86` | Stable during survey |

Rate: 2,501 remaining at survey start → 1,894 at end of API work.
**This survey used 19 API calls total** (16 in `fetch_round3.py` + 3 follow-ups).
All content comparisons were done offline against bulk-fetched trees.

## Method

- Every verdict rests on exact git blob SHA1 comparison (`sha1("blob <len>\0" + bytes)`),
  computed locally, against: a FRESH full Bannon arcade tree (31,723 entries,
  `truncated: false`, fetched this survey), the games survey's cached complete
  Bannon main tree (32,255 blobs) and complete WH subtree trees
  (`teardown/virtual-pro-wrestling-2/` 28,388, `teardown/wwf-no-mercy/` 24,041,
  `teardown/urban-reign/` 4,648, `teardown/wmxix/` 14,090, `teardown/wwe2k19/` 1,678,
  `teardown/wwe-wrestlemania-xix/` 160), plus the cached (TRUNCATED) WH main tree
  (56,010 blobs — presence there is valid evidence; absence is NOT, and no
  absence verdict below rests on it alone).
- Full SHA checks (every file hashed): `converted/` (19,999), aki-n64 banks/clips/
  previews/intermediates (54,225), urban-reign clips/previews/intermediates (2,498),
  urban-reign `wh/` (119), `pins/` (287), preview-clips top-level (61),
  maps/manifests/export/expanded-survey/shots (64), `app-copy/` (691).
- Diffs vs round-2 manifests (creator, games, hunts-docs) by path for
  koc2-vpw2-moveside, wrestling-full-pull, moveset-creator-v2,
  2k26-preextracted-hunt, joemashups-pull.
- Sizes are logical bytes (`du --apparent-size` / exact byte counts).
  No LAND-GITHUB file exceeds 100 MB (largest: 4.07 MB conversion clip, which is
  handoff-owned anyway; largest in this plan's groups: 1.45 MB).

## Totals

| Verdict | Files | Size |
|---|---|---|
| **LAND-GITHUB** | **49,620** | **5,159,141,250 B (4.80 GiB)** |
| **LAND-DRIVE** (new) | **10,985** | **566,337,689 B (0.53 GiB)** |
| HOLD | 5,561 | 17,836,678,466 B (16.61 GiB, mostly joemashups + Bannon-side + active lanes) |
| SKIP | 36,773 | 2,753,148,238 B (2.56 GiB, mostly bin/ + emulatorjs + dupes) |

## LAND-GITHUB groups (49,620 files / 4.80 GiB / ~50,100 API calls)

### PC-1 — preview-clips `converted/` master bank → western-heart main
**19,999 files, 4,118,853,770 B, ~20,150 calls.** Full SHA check: 0/19,999 in any repo.

| Subgroup | Files | Size | Destination |
|---|---:|---:|---|
| `converted/koc2/` | 5,090 | 1,184,226,724 | `teardown/king-of-colosseum-2/preview-clips/converted/koc2/` |
| `converted/koc2-chained/` | 5,090 | 1,140,531,116 | `teardown/king-of-colosseum-2/preview-clips/converted/koc2-chained/` |
| `converted/koc2-phases/` | 8,797 | 1,762,444,668 | `teardown/king-of-colosseum-2/preview-clips/converted/koc2-phases/` |
| `converted/vpw2/` | 1,022 | 31,651,262 | `teardown/virtual-pro-wrestling-2/preview-clips/converted/vpw2/` |

- **Correction to the kit README:** `converted/` contains **NO 2K26 content at all**
  (only koc2/koc2-chained/koc2-phases/vpw2) — the "split by source, 2K26 → Bannon"
  instruction is moot; everything goes to western-heart.
- `koc2/` vs `koc2-chained/` are the same moves in different forms (full vs chained)
  with distinct bytes — land both; `koc2-phases/` is the phased breakdown (per-move
  subdirs). All three are pipeline stages, not dupes.
- GitHub-vs-Drive: GitHub recommended. These are the MASTER source clips the landed
  previews/ bank was assembled from — not regenerable without re-running conversion
  from the MVS banks. WH already carries multi-GB content (koc2-raw holds 21.4 GB+);
  the 1.43 GB previews bank went to GitHub in round 2. Fallback if the coordinator
  wants to cap WH growth: Drive + manifest (same split).
- Suggested branch: `muse/land-converted-r3`, base WH `main`. Split into ~4 commits
  by subgroup (or ~40 × 500-file batches with `--resume`). WH main has branch
  protection requiring instruction-gate — PR body needs the 6 sections
  (proven pattern from WH #1814/#1854).

### PC-2 — preview-clips `aki-n64/` → western-heart main (new `teardown/aki-n64/`)
**27,173 files, 762,201,814 B, ~27,400 calls.**

| Subgroup | Files | Size | Notes |
|---|---:|---:|---|
| `clips/` | 12,411 | 340,957,060 | 0 in any repo (full check) |
| `previews/` (neither-subset) | 8,978 | 391,806,189 | 1,175 nomercy previews already in Bannon (#520 nm-deploy) — SKIP those; per-file list in `aki_previews_neither.json` |
| `banks/` (neither-subset) | 5,755 | 24,880,618 | 15,753 already in WH — SKIP those; per-file list in `aki_banks_neither.json` |
| `maps/` | 11 | 2,650,393 | Move maps + gaps |
| top-level work product | 18 | 1,907,554 | REPORT.md, 5 .py (decoder, mapper, drivers, verifier), 12 .json (jobs + proof sets) |

- **Correction to the kit README:** aki-n64 is **NOT WIP** — the lane FINISHED
  (REPORT.md: Phase 5 COMPLETE, 10,153/10,153 converted+exported+assembled,
  0 violations; extraction 21,498/21,498 anims from 5 AKI N64 games).
  Provenance is fully documented: `aki_npy.py` decoder byte-exact on 37/37 VPW2
  clips; maps validated against Tier 0b `move_library.json`.
- Banks overlap detail (full check): nomercy 5,789/5,791 in WH, wm2k 4,467/4,673,
  revenge 3,391/4,019, vpw64 1,307/4,425, worldtour 799/2,600. The WH hits live in
  the COMPLETE subtree trees (`teardown/virtual-pro-wrestling-2/animations/clips/`
  + `teardown/wwf-no-mercy/animations/clips/`) — AKI anims are shared across games
  under different IDs. The 5,755 gap is concentrated in vpw64 (3,118) + worldtour
  (1,801) + revenge (628) — games with no WH teardown home.
- **Landing-lane caveat:** re-verify the banks-neither list against FRESH WH trees
  at push time (the cached WH main tree was truncated; the hits were in complete
  subtrees, but a fresh check closes the gap).
- Previews overlap: nomercy 1,175/1,395 in Bannon (exactly the nm-deploy set);
  revenge/vpw64/wm2k/worldtour 0. The 220 remaining nomercy previews land with the rest.
- Suggested branch: `muse/land-aki-n64-r3`, base WH `main`. Split by subgroup;
  banks-neither + maps + top-level first (small), then clips, then previews.

### PC-3 — preview-clips `urban-reign/` → western-heart main
**1,694 files, 148,767,589 B, ~1,720 calls.** Full SHA check: 0 in any repo.

| Subgroup | Files | Size | Destination |
|---|---:|---:|---|
| `clips/` | 834 | 62,315,298 | `teardown/urban-reign/preview-clips/clips/` |
| `previews/` | 832 | 85,333,581 | `teardown/urban-reign/preview-clips/previews/` |
| top-level work product | 19 | 1,001,663 | `teardown/urban-reign/preview-clips/` (REPORT.md, BONE_MAP.md, `ur_to_bannon.py` converter — present on disk, `ur_move_map.json`, FK scripts) |
| `shots/` | 9 | 117,047 | `teardown/urban-reign/preview-clips/shots/` |

- Provenance documented in REPORT.md: 829 motions converted, 832 exported,
  832 previews, 0 contract violations; FK validated to 0.002° RMS. Honest gaps:
  1,146 pmot clips blocked (need ELF tables / ISO) — not this lane's problem.
- `wh/` (119 files, 17 MB) is a stale WH clone snapshot — SKIP (see Skips).
- Suggested branch: `muse/land-urban-reign-r3`, base WH `main`. Fits in one window.

### PC-4 — preview-clips tooling + jobs + pins → Bannon `muse/wrestling-arcade`
**395 files, 58,559,985 B, ~415 calls.**

| Subgroup | Files | Size | Destination |
|---|---:|---:|---|
| top-level jobs/scripts/docs | 60 | 1,776,150 | `tools/preview-clips/` (new dir; `tools/preview-clips` does not exist on arcade) |
| `maps/` | 19 | 3,867,912 | `tools/preview-clips/maps/` |
| `manifests/` | 3 | 70,233 | `tools/preview-clips/manifests/` |
| `export/` | 11 | 220,499 | `tools/preview-clips/export/` |
| `expanded-survey/` | 2 | 39,309 | `tools/preview-clips/expanded-survey/` |
| `shots*/` (neither-subset) | 15 | 6,249,070 | `docs/evidence/preview-clips/shots/` (11 already in the vm-sweep evidence harness — SKIP those; 3 solid-black captures SKIP — see S2 reconciliation) |
| `pins/` | 285 | 46,336,812 | `tools/preview-clips/pins/` |

- `pins/` status: **FINISHED 2026-11-21 ~23:45 EST** (79 pins built, 0 blocked,
  32 honest gaps; `pins-progress.json` `finished` field) — NOT an active pipeline
  despite the kit README; no writes since Nov 21 23:52. All 287 files novel
  (excl. 2 `.pyc`). Its 79 previews already landed in #520 via `previews/`;
  this lands the pipeline work product. The pins lane owns the content but the
  lane is done — flag to the coordinator, don't wait on it.
- Top-level: 60/61 novel — only `check-clips-vm.js` is already in Bannon
  (`docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness/`).
- Suggested branch: `muse/land-preview-clips-tools-r3`, base `muse/wrestling-arcade`.
  Coordinator merges (arcade base). One window.

### MS-1 — moveside `SOURCES.md` ×2 → Bannon `muse/web-upgrade`
**2 files, 34,205 B, ~8 calls.** The two local-authored provenance maps for the
vendored sources (`sources/aki/SOURCES.md`, `sources/koc2/SOURCES.md`). The games
survey lumped them into skip-upstream with the clones, but the docs themselves are
our work product and are NOT in the repo (status `differs` — a same-basename false
positive; the top-level moveside `SOURCES.md` is the one already in Bannon main).
Dest: `assets/moves/vpw2-koc2/source/sources/{aki,koc2}/SOURCES.md` (alongside
Branch A's home). Suggested branch: `muse/land-moveside-sources-r3`, base
`muse/web-upgrade` — hand to sweep. Fold into FM-1's branch if the coordinator
prefers fewer PRs (same base).

### FM-1 — fight/move proof + mechanics leftovers → Bannon `muse/web-upgrade`
**80 files, 9,479,419 B, ~95 calls.**

| Subgroup | Files | Size | Destination |
|---|---:|---:|---|
| `lane-proof/` LAND subset | 29 | 2,816,006 | `docs/evidence/fight-move-proof/v13/` |
| `lane-proof-v14/` LAND subset | 45 | 6,605,857 | `docs/evidence/fight-move-proof/v14/` |
| `lane-mechanics/` (HANDOFF/LOG/gh_read/jsfb_walk) | 4 | 21,415 | `docs/2k26-mechanics/` (with the landed spec) |
| top-level HANDOFF.md + FIGHT-MOVE-LOG.md | 2 | 36,141 | `docs/evidence/fight-move-proof/` (snapshot — program still running) |

- Exclusions are exact (verified by md5 / content hash): v11/v12 SUPERSEDED files
  (15 — do NOT land per program HANDOFF), v10 base dupes (3), deploy dupes (3+3),
  app-v13/v14 + index dupes of #526/#527 content (2+2), `pair_4022.json` dupe of
  the #529 paired file (md5 `f15066520de595fdae01d61567bfaaa7`), `api-reads/` repo
  copies (33), run logs (2) + 1 `.pyc`, and 14 local-dupe shots (same bytes under
  two paths — S2's content-hash de-dup; the 14 paths are listed in manifest.tsv).
  **CORRECTED after S2 reconciliation** (was 94 files / 12,211,049 B).
- Suggested branch: `muse/land-fightmove-evidence-r3`, base `muse/web-upgrade` —
  hand to sweep. One window.

### SP-1 — Muse spaces (ts-spaces + space-versions) → Bannon `muse/wrestling-arcade`
**277 files, 61,244,468 B, ~350 calls.**

| Subgroup | Files | Size | Destination |
|---|---:|---:|---|
| `ts-spaces/` non-hidden (index.html + space.json + icon.webp + AGENTS.md ×9 spaces + `audits/`) | 197 | 56,423,222 | `ts-spaces/` (mirrored) |
| `space-versions/` (v1/v2/v3/live + digests.json ×9 spaces) | 80 | 4,821,246 | `space-versions/` (mirrored) |

- The 9 spaces (25-44-market-research, complete-3d-characters,
  digital-humans-and-avatars, forge3d-vs-tripo3d,
  neckbreaker-and-ultra-violence-deep-dive, oracle-300-credits,
  top-10-learning-and-growing-ai-systems, top-10-money-making-software-ideas,
  what-people-really-want) are built interactive web apps + definitions — real
  work product, 0 paths under `ts-spaces/`/`space-versions/`/`space_data/` in
  the arcade tree. Core content is 37 files / ~1.16 MB; `audits/` is 160 files /
  55.26 MB of per-build QA evidence (timestamped runs, screenshots + logs) —
  landed with the spaces they audit.
- `space-versions/` is the Muse-platform version history (git has no copy);
  landing preserves it. `space_data/` has 0 non-hidden files (only `.previews/`,
  SKIP per coordinator D8).
- Excluded: `.harness/` (45 files — S1's H2 group, lands with the same home;
  see Spaces-home verdict), `.space-build*` (S1 SKIP, regenerable build output).
- Suggested branch: `muse/land-spaces-r3`, base `muse/wrestling-arcade`.
  Coordinator merges (arcade base). One window. Can fold into the H2 lane's PR
  if the coordinator prefers one spaces PR (H2 + SP-1 = 325 files).

## Spaces-home verdict (unblocks S1's H2 — coordinator D1/D2)

**VERDICT: Bannon `muse/wrestling-arcade`, mirrored layout** — `ts-spaces/<name>/`,
`space-versions/<name>/`, `voices/` at repo root. This confirms S1's default
(H2 dests stand as written; no dest changes needed).

- **Why Bannon arcade:** no separate spaces repo exists; money-machine-hq is
  paused and the 9 spaces span MPersona research, Forge3D, Oracle, and Bannon
  topics (no single theme repo fits); the arcade branch is the web-content
  branch and already hosts docs/evidence + web apps. The Bannon repo is the
  catch-all for this machine's work in round 3.
- **Why mirrored, not `docs/spaces/`:** the `.harness` state files are only
  meaningful adjacent to the spaces they describe (`last_build.json` is 49 bytes
  of `{"ok": true, "built_at_ms": ...}` — bookkeeping without the books if the
  spaces live elsewhere). Mirrored layout keeps harness + spaces + versions
  together under one roof.
- **Voices (3 files, 1,412 B):** LAND with H2 at `voices/` (mirrored). Tiny,
  no secrets (voice IDs + descriptions + sha256 hashes only — S1 verified),
  records Mars's voice picks incl. the avatar voice update. Muse-system state,
  but the round-3 order is "everything into the repo" and 1.4 KB is trivial.
- **Already decided, not re-litigated:** `space_data/.previews/` + avatars
  `.frames/`/`.thumbnails/` → SKIP per coordinator D8. `spaces/` is an empty
  dir (0 files) — nothing to land.
- **H2 is now UNBLOCKED:** the H2 lane (45 `.harness` JSONs + 3 voices files =
  48 files) can run on `muse/land-hidden-spaces-r3`, base arcade. Recommend
  folding SP-1 (277 files) into the same PR or running it right after — same
  home, same base.

## S2 reconciliation (images survey vs this survey)

S2's manifest (`survey/round3/images/manifest.tsv`) was checked row-by-row
against PC-4/FM-1. Three corrections to this survey + three coordinator flags:

**Corrections (applied to manifest.tsv + this plan):**
1. **3 solid-black shots removed from LAND** — `preview-clips/shots/`:
   `koc2_german_suplex_hold-t12/t25.png` + `ui-tap-german.png` (7,078 B each)
   are byte-identical 780×1688 solid-black captures (failed screenshots). S2
   was right; my 18-file shots* set is now 15. PC-4: 398 → 395 files.
2. **14 local-dupe FM-1 shots removed from LAND** — S2's content-hash de-dup
   found 14 proof shots that are byte-identical to another file in the FM-1
   set (e.g. `v14-pair-t10.png` in both `shots-v14/` and `shots-v14-run3/`;
   `v14-final-a/b/c.png` all identical). Land once from the canonical copy
   (S2's manifest marks it); the 14 paths are listed in manifest.tsv. FM-1:
   94 → 80 files. (The "48 vs 55" count gap was this de-dup + v12, see below.)
3. **No change to the 418 JPGs** — S2 confirmed all 418 v2 JPGs are already in
   the repo as plain JPGs (the reversal is moot); consistent with my app-copy
   finding (0/691 missing).

**Coordinator flags (not decided here):**
- **F1 — 10 in-repo preview-clips shots:** S2 marks 10 files already in Bannon
  (`docs/evidence/vm-sweep-2026-11-22-round2/preview-clips-harness/shots/`)
  as LAND to `moveset-creator/shots/preview-clips/` — a second copy at the
  shots home. S3 says SKIP-dupe (content is in the repo; a naming preference
  is not a reason to duplicate bytes). If the coordinator sides with S2, +10
  files to the images arcade PR. (The 11th in-repo shot, `shots-vm4/
  nm_german_suplex_pin-t25.png`, both surveys treat as dupe.)
- **F2 — urban-reign/shots dest (9 files):** S2 → Bannon arcade
  `moveset-creator/shots/preview-clips/urban-reign/shots/` (S2 UR-shots-home decision);
  S3 → WH `teardown/urban-reign/preview-clips/shots/` (with the UR lane's
  work product). S3 recommends WH. Land in ONE place only.
- **F3 — v12 proof shots (5 files):** S2 marks 5 `lane-proof/shots-v12/` shots
  LAND; S3 SKIPs them — v11/v12 are SUPERSEDED per the program HANDOFF
  (authoritative on supersession). S3 recommends dropping S2's 5 v12 LAND rows.
- **F4 — retargeter renders (200 files):** S2 plans 200 `lane-retargeter/renders/`
  PNGs in its web-upgrade PR; S3 HOLDs the whole `lane-retargeter/` workdir as
  ACTIVE (B2 running; renders/ grew 176→268 during S2's survey). S3's lean:
  let B2's handoff own the renders with the retarget batch (single owner for
  the lane's output); S2 drops the 200. If the coordinator prefers S2 landing
  them, the landing lane MUST re-scan at push time (S2's own warning).
- **F5 — conversion FK screenshots (2 files):** S2 marks 2
  `lane-conversion/logs/fk-*.png` diagnostics LAND (web-upgrade
  `docs/evidence/fight-move-conversion/`); S3 HOLDs `lane-conversion/` as
  ACTIVE (Lane A running). The PNGs are static once written, so S2 landing
  them is low-risk — but the same single-owner logic as F4 applies. Coordinator
  decides; if S2 lands them, re-scan at push time.

## LAND-DRIVE groups (10,985 files / 566,337,689 B)

| Group | Files | Size | Repo manifest |
|---|---:|---:|---|
| aki-n64 `intermediates/` | 10,153 | 480,599,346 | `teardown/aki-n64/intermediates-manifest.tsv` (lands with PC-2) |
| urban-reign `intermediates/` | 832 | 85,738,343 | `teardown/urban-reign/preview-clips/intermediates-manifest.tsv` (lands with PC-3) |

- Both are Blender exports, regenerable from the landed `clips/` + export scripts
  (same class as S1 G5's `renders/` + the main pipeline's `intermediates/`, which
  Lane B deleted as regenerable). 0 in any repo. Drive preserves them without
  bloating git; the repo gets a manifest (paths + sizes + sha256 — the landing lane
  generates it from the local files).
- Drive upload is the Drive job's scope (same job as pwm-free etc.); these two sets
  ride with it. Do NOT delete sources until verified on Drive AND Mars says so.

## HOLD items (do not land; reasons in manifest.tsv)

- **8 pre-pin data files** (mcv2 `app/data/`): repo strictly newer (post-pin #433;
  field-diff in `lane-creator/data8_diff.md`). Landing would regress #433.
- **app-copy 12 differs**: repo strictly newer (v14 app files via #526/#527 +
  post-pin data). app-copy as a whole needs NO landing: **0 of its 691 files are
  missing from the repo** (259 same-path, 420 elsewhere, 12 differs) — the kit
  README's "259/691 in repo" is stale; G1/G3/G4/#520 covered the rest.
- **Fight/move `lane-conversion/` + `lane-retargeter/`**: ACTIVE lanes (A + B2).
  Lane A: `out/` grew 853 → 3,151 files / 2.85 GB during this survey window; Lane B2
  built the first Mixamo variant 23:02 EST. The handoff flow owns landing (pending
  conversion-run + retarget-batch notes). Do NOT plan separately. Sizes for the
  record: conversion 3,938 files / ~3.3 GB total workdir; retargeter 788 files /
  346 MB. `banks/` + `tmp/` are pipeline inputs/intermediates (lane deletes banks
  after verify); `decoder-src/` + `repo-ref/` are repo copies; `dotnet-extract/`
  is runtime junk.
- **2k26-preextracted-hunt Bannon-side** (197 files / 3,056,334,171 B): conversion
  inputs — Bannon's half, listed only.
- **31 `bannon-*` workdirs** modified since 11:00 EST: Bannon's half, listed in
  manifest.tsv, not inventoried.
- **steam-games-list** (local 2 behind origin) + **wrestling-game-coverage**
  (local 6 behind origin): both need a PULL, not a push; clean trees, 0 local
  commits. See "Pulls needed" below.
- **profile-images/user-profile-reference.jpg**: personal photo, never lands.
- **joemashups Drive uploads** (pwm-free 614 + perry-saturn 1 + gta-mods 2):
  manifests CONFIRMED landed on main + web-upgrade (see below); uploads pending
  with the Drive job. Not re-planned.

## Confirmed, do NOT re-plan

- **pwm-free manifest**: `docs/joemashups-pull/pwm-free-manifest.tsv` present on
  BOTH Bannon `main` and `muse/web-upgrade` (621 lines; header "# pwm-free +
  perry-saturn Drive manifest"; covers 614 pwm-free files, 10.34 GiB + 1
  perry-saturn RAR, 74.8 MiB). The 15 hunt docs are also on both branches.
- **gta-mods manifest**: `docs/gta-mods-manifest.tsv` present on both branches
  (630 B, sha `b24d8015b7`).
- **418 JPGs** (moveset-creator-v2 headshots/portraits): owned by the round-3
  IMAGES survey — not re-planned here. Note: app-copy's 418 headshots/portraits
  are a DIFFERENT set, already covered by G3/G4 (byte-identical to
  `moveset-creator/koc2-renders/{headshots,portraits}/` + `vpw2-renders/renders/`).
- **v11_mvs** (KoC2 MVS source, 16,665 files): all `same` — already in WH
  (koc2-raw branch). The kit README's "do NOT delete" stands, but it's preserved.
- **wrestling-full-pull**: 5 landed (#515), 1,939 same, 1 stale — nothing left
  (only change since survey: 1 `.pyc`).
- **2k26-preextracted-hunt arcade side**: 228 landed (#509); only change since
  survey: 4 `.pyc` files. Nothing arcade-side left.
- **moveset-creator-v2**: no new work product since the creator survey (only
  `.chrome-profile/` junk, 239 files). G1 landed everything planned except the
  8 HOLD data files.
- **koc2-vpw2-moveside**: no new work product since the games survey (only
  `.git` internals + `__pycache__`, 254 files). Branch A landed 2,948; 19,054
  same; 7,520 dangling symlinks (no content).

## Pulls needed (not pushes)

| Clone | Local main | Origin main | State |
|---|---|---|---|
| `steam-games-list/` | `30e5e4a718` | `3f5e272ed2` | Behind by 2 (HANDOFF.md + PR #2 merge), clean tree |
| `wrestling-game-coverage/` (= `mhvnsnt/wrestling-game`) | `e1702afd67` | `c9ff241e03` | Behind by 6 (was 2 at round-2 survey; +4 docs commits: sourcing-rule PR #22, pre-made-parts-first PR #23), clean tree |

Both need `git pull` (a local operation — the sandbox has no GitHub auth for
`git fetch`, so the pull must run where auth exists, or via the coordinator's
normal route). No local commits exist to push (`behind_by=0` both).

## Skips — the big ones (full list in manifest.tsv)

- `bin/` — 6,029 files / 1,770,652,913 B of upstream tool binaries (Blender
  4.0.2 1.70 GB + 7zip/p7zip/unrar/cloudflared/gitleaks/gltfpack). Re-downloadable.
  Confirmed: no work product, no landing candidates.
- `emulatorjs-upstream/` — 2 files / 576,049,612 B. Both hashes VERIFIED against
  the repo record (`arcade/emulatorjs/VERSION.md` via #508): 4.2.3
  `07d451bc…f3850b`, 4.3.0-pre 272,494,929 B `0949d75f…d3effd`. Upstream releases,
  re-pullable. NO-LAND confirmed.
- `urban-reign/wh/` — 119 files / 17,139,266 B. Stale WH clone snapshot (has
  `.git`): 76 files byte-identical to WH main, 3 root docs (AGENTS/CANON/ROSTER.md)
  are STALE versions — landing them would REGRESS WH main (same class as S4 §7).
- `agents/` (2,818 files / 39 MB), `system/` (1 file), `memory/` (63 files),
  `goals/` (41 files) — Muse runtime/system bookkeeping, never land.
- Moveside vendored sources (1,392 survey rows; 1,600 files by walk incl.
  package caches the survey excluded) — re-cloneable upstream.
- 7,520 dangling symlinks (moveside) — no content.
- app-copy 679 files — content already in repo (see HOLD section).
- aki-n64 proof dupes (100 files — byte-identical to previews/intermediates),
  banks in-WH subset (15,753), previews in-Bannon subset (1,175), run logs (28).

## Suggested landing order

1. **PC-4** (395 files, arcade) + **SP-1** (277 files, arcade; fold in S1's H2,
   48 files, if the coordinator wants one spaces PR) + **MS-1** (2 files,
   web-upgrade) + **FM-1** (80 files, web-upgrade) — small, fast, one window
   each; PC-4/SP-1 merge directly.
2. **PC-3** (1,694 files, WH) — one window.
3. **PC-1** (19,999 files, WH) — ~4–5 windows; split by subgroup.
4. **PC-2** (27,173 files, WH) — ~6 windows; split by subgroup (banks-neither +
   maps + top-level first, then clips, then previews).
5. **Drive uploads** (PC-2D + PC-3D, 566 MB) — ride with the Drive job; manifests
   land with PC-2/PC-3.

Total GitHub: ~50,100 API calls across ~10–11 rate windows minimum, shared with
the Bannon sweep + other round-3 lanes — sequence with the coordinator; do NOT
run PC-1/PC-2 concurrently with other big pushes. Pushes stay SEQUENTIAL per
standing rules. Every landing lane MUST re-check base heads + re-run blob
comparison at push time (heads move; the banks-neither list especially needs a
fresh WH check).

## Decisions needed (for coordinator / parent)

1. **PC-1 GitHub vs Drive**: recommend GitHub (WH) per the kit README + WH
   multi-GB precedent, but 4.12 GB / 20k files is the biggest single group in
   round 3. Fallback: Drive + manifest (same split). Coordinator's call.
2. **PC-2 intermediates → Drive**: recommended (regenerable). If Mars wants
   everything in git regardless, PC-2D folds into PC-2 as +10,153 files /
   +480.6 MB (~+10,200 calls); PC-3D folds into PC-3 as +832 / +85.7 MB.
3. **WH PR bodies**: all three WH PRs need the 6-section instruction-gate body
   (simulate locally with `.github/scripts/instruction_gate.py` first).
4. **Pulls**: steam-games-list (2 behind) + wrestling-game (6 behind) need a
   `git pull` where GitHub auth exists — the sandbox cannot fetch.
5. **aki-n64 dest naming**: proposed `teardown/aki-n64/` (new dir; WH has no
   AKI-N64 home — only `teardown/wwf-no-mercy/`). Alternative: split per game
   under existing teardowns (only No Mercy has one). Coordinator confirms.
6. **Fight-move top-level docs**: HANDOFF.md + FIGHT-MOVE-LOG.md land as a
   snapshot now (program still running) — or wait for program completion and
   land the final version once. Recommended: land the snapshot (round-3 index
   needs the program record); refresh at completion.
7. **S2 flags F1–F5** (see "S2 reconciliation"): 10 in-repo shots (re-land at
   the shots home vs SKIP-dupe), urban-reign/shots dest (arcade vs WH),
   5 v12 proof shots (S2 LAND vs program-HANDOFF superseded), 200 retargeter
   renders (S2 now vs B2 handoff), 2 conversion FK screenshots (S2 now vs
   Lane A handoff). S3's recommendations are in the reconciliation section;
   the coordinator rules before the images PRs spawn.
8. **Spaces PR shape**: SP-1 (277 files) + H2 (48 files) as one PR or two.
   Recommended: one PR, `muse/land-spaces-r3`, base arcade — same home, same
   base, and the harness state is meaningless without the spaces.

## Open questions / could not determine

- **Banks-neither re-verify**: the 5,755-file list was computed against cached
  trees (complete subtrees + truncated WH main). A fresh WH check at push time
  could move a few files between LAND and SKIP (bounded: the plausible homes
  are the complete subtrees, which were fully checked).
- **WH `teardown/aki-n64/` naming**: no existing home to match; proposed fresh.
- **Lane A / B2 final numbers**: both lanes still running; their handoff notes
  will carry final counts. This survey's counts are as of ~23:58 EST
  (conversion `out/` 3,151 files and growing; retargeted/ 234 files;
  retargeter renders/ 268 and growing per S2).
- **`.chrome-profile` size**: 239 files — not measured in bytes (junk regardless).
- **Moveside vendored count**: games survey 1,392 rows vs my walk 1,600 files
  (difference = package-cache files the survey excluded from its inventory).
  Verdict identical either way (SKIP-upstream).

## Surprises

1. **`converted/` has NO 2K26 content** — the kit README's split instruction is
   moot; all 19,999 files are KoC2/VPW2 → western-heart.
2. **aki-n64 is COMPLETE, not WIP** — the lane finished 10,153/10,153 with
   0 violations; the kit README's "unlanded WIP" is stale.
3. **`pins/` is FINISHED, not active** — 79 pins built Nov 21, no writes since.
4. **app-copy needs NO landing** — 0/691 missing (was 259/691 in repo on Nov 22).
5. **1,175 aki-n64 nomercy previews are ALREADY in Bannon** (the #520 nm-deploy
   set) — the overlap is exactly the nm-deploy count.
6. **15,753 aki-n64 bank anims are ALREADY in WH** — AKI anims are shared across
   games under different IDs (e.g. nomercy anim_3835 == vpw2 anim_2777).
7. **wrestling-game clone drifted from 2 → 6 behind** since the round-2 survey
   (4 docs commits landed on origin in 12 hours).
8. **Bannon main moved during this survey** (ae60ccf895 → 37e96852dc14) — and the
   joemashups manifests are ALREADY on main (sweep merged web-upgrade→main).
9. **Zero content files changed** in any scope dir since the round-2 surveys
   (only `.git/index` refreshes) — the remainder is stable.
10. **S2's content-hash de-dup caught 14 FM-1 shots I'd have landed twice**
    (same bytes under two paths) — and 3 solid-black failed captures in
    `shots/` that had no evidence value. Cross-survey reconciliation earned
    its keep: 17 files corrected out of the LAND set.
11. **The spaces' audits/ are 98% of the spaces' bytes** (55.3 of 56.4 MB) —
    the 9 spaces themselves are only ~1.2 MB of HTML/JSON/icons.
12. **`space_data/` contains nothing but `.previews/`** (0 non-hidden files) —
    the spaces' data lives in `ts-spaces/` + `space-versions/`, not there.

## Survey artifacts (this directory)

- `manifest.tsv` — group-level manifest (this plan's companion).
- `aki_banks_neither.json` — 5,755 per-file paths for PC-2 banks.
- `aki_previews_neither.json` — 8,978 per-file paths for PC-2 previews.
- `fetch_round3.py` + `fetch_results.json` — read-only API fetches (19 calls).
- `compare_offline.py` + `compare_full.py` + `full_compare.json` +
  `appcopy_compare.json` — offline blob-SHA comparisons.
- `survey/round3/_trees/bannon_arcade_full_14f9b18a7e.json` — fresh arcade tree
  (31,723 entries, `truncated: false`) for reuse.
