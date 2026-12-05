# Landing Plan — Survey Lane 2: Gallery + Animation (Round 2, arcade half)

Surveyed 2026-11-23 ~11:08–11:35 EST. Read-only survey; nothing was pushed, merged,
or modified in any repo or `bannon-*` dir.

Manifest: `manifest.tsv` in this directory (4,769 rows: local path, size bytes,
sha256, recommended destination, status, note). Generator kept alongside as
`build_manifest.py` (re-runnable; token loaded from `~/workspace/mpersona-scaffold/.env`
the same way `~/workspace/disk-clear/api_push.py` does — never printed).

## Round-1 PR state (verified via API)

| PR | State | Head branch | Base |
|----|-------|-------------|------|
| #430 gallery sheets v2 | **CLOSED + MERGED** | `muse/land-gallery-v2-2026-11-22` @ 848da8a0 | `muse/web-upgrade` |
| #431 anim-proof videos | **CLOSED + MERGED** | `muse/land-anim-proof-2026-11-22` @ 8de9e848 | `muse/web-upgrade` |

Both are in `muse/web-upgrade`. Web-upgrade head moved during the survey:
`cc12d56668` (given at 11:05) → **`2509b03a`** (current). The push lane MUST
re-check the head immediately before pushing (the base moves every ~20 min while
the coordinator merges — see AGENTS.md, 2026-11-22 ~00:1x lesson).

## Verification method (what "missing" means here)

- `muse/web-upgrade`: the full recursive tree API **500s**, so verification used
  subtree trees fetched directly — `docs/gallery` (17 entries, `truncated: false`)
  and `docs/evidence` (2,189 entries, `truncated: false`) — plus contents-API
  checks that each new destination dir 404s (`tools/anim-retarget`,
  `docs/gallery/previews`, `docs/gallery/renders-src`, `docs/evidence/nakamura-sbs`,
  `docs/gallery/showme`, `docs/evidence/anim-proof/scripts`). "Same" was decided
  by exact git blob SHA, not filename/size.
- `muse/wrestling-arcade`: full recursive tree, `truncated: false`, 12,908
  entries — **none** of this lane's content exists there (no gallery, anim-proof,
  nakamura-sbs, previews, renders-src, or retarget scripts). Landing targets
  web-upgrade only; arcade gets it via the normal merge flow (coordinator's call).
- The sibling games lane's cached web-upgrade tree (`survey/games/_trees/`) is
  `truncated: true` and was **not** trusted for absence — it returns 0 hits even
  for `anim-proof` and `sheets-v2`, which are provably in the repo.
- Sizes are logical bytes (`du --apparent-size` / exact byte counts). Junk
  excluded: `__pycache__`, `*.pyc`, and `nakamura/.../koc2-video/egl-extract/`
  (43 MB of extracted Mesa system libraries — runtime junk, not work product).

## Totals

| Status | Files | Size | Meaning |
|--------|------:|-----:|---------|
| missing (GitHub-bound) | 943 | 323.1 MB | Not in any repo; land per groups below |
| drive | 3,697 | 460.6 MB | Drive-bound (ROMs, raw dumps, bulk frames, superseded rigs) |
| dup-local | 57 | 6.0 MB | Byte-identical local copies of files already landing; skip |
| hold | 23 | 5.4 MB | `ppp-visuals` — not Bannon; see Group H |
| same | 9 | 3.6 MB | Already in web-upgrade, byte-identical (8 anim-proof videos + `GALLERY-V2.md`) |
| repo-only | 40 | — | In web-upgrade, no local counterpart (14 sheets-v2 JPGs, gallery README, 25 ropefix files); nothing to do |

No file exceeds GitHub's 100 MB blob limit (largest: 26.9 MB Ronye GLB).

## Recommended push shape (mirrors round 1: two PRs, both base `muse/web-upgrade`)

### PR-A — Gallery (branch `muse/land-gallery-round2-2026-11-23`)

| Group | Source | Destination | Files | Size |
|-------|--------|-------------|------:|-----:|
| A1 gallery sources | `version-gallery/` (minus `GALLERY-V2.md`, already in) | `docs/gallery/` (mirror layout: `renders-src/`, `previews/`, `checks/`, root docs/scripts/manifests/`gallery.html`) | 146 | 109.9 MB |
| A2 show-me sheets | `showme-sheets/` | `docs/gallery/showme/` | 4 | 2.4 MB |
| **PR-A total** | | | **150** | **112.3 MB** |

- Backlog items verified: `renders-src/` = 63 PNGs / 55.8 MB, all missing;
  `previews/` = 71 files / 52.5 MB, all missing (gallery v1 previews are NOT in
  the repo — `docs/gallery/` holds only `GALLERY-V2.md`, `README.md`, `sheets-v2/`).
  `GALLERY.md`, `versions.json`, `gallery.html`, build scripts, manifests all missing.
- Estimated API calls: ~150 blob POSTs + ~12 bottom-up trees + commit + ref + PR
  ≈ **~165 calls**. Split into 2–3 commits (renders-src / previews / rest) to keep
  batches resumable; `api_push.py --resume` pattern.
- Drive-vs-GitHub: **GitHub**. These are the sources behind the already-landed
  v2 sheets; they belong next to them in `docs/gallery/`.

### PR-B — Animation (branch `muse/land-anim-round2-2026-11-23`)

| Group | Source | Destination | Files | Size |
|-------|--------|-------------|------:|-----:|
| B1 real-models videos | `anim-real-models/videos/` (4) | `docs/evidence/anim-proof/` | 4 | 1.6 MB |
| B2 frame checks | `anim-perfect-check/` (20), `anim-real-check/` (8), `anim-proof-check/` (7) | `docs/evidence/anim-proof/checks/{perfect,real,proof}-check/` | 35 | 7.4 MB |
| B3 rigs (finals only) | `anim-perfect-rigs/part-a/*_flipped.glb` (4), `part-b/rigs/*.glb` (5), `anim-real-models/pac_nxt_neville_flipped.glb` | `docs/evidence/anim-proof/rigs/{part-a,part-b,real-models}/` | 10 | 71.7 MB |
| B4 retarget pipeline | `anim-perfect-rigs/shared/` scripts+JSON+clips, `part-a/` + `part-b/` scripts/logs/clips, `anim-real-models/` unique scripts/clips | `tools/animation/anim-retarget/` (new dir; `tools/animation/` currently holds only `auto_rig_humanoid.py`) | 139 | 8.7 MB |
| B5 anim evidence | `part-a/checks/`, `part-b/evidence/`, `anim-real-models/*.png` (contact/crop/checks), all lane REPORTs/WORKLOGs | `docs/evidence/anim-proof/{checks,evidence,reports}/` | 141 | 28.1 MB |
| B6 Nakamura side-by-side | `nakamura-side-by-side/` WORKLOGs, `renders/` (6 moves + 6 `koc2-real` variants + 2 `not_reading` moves + README), `clips/` JSONs + manifest, `work/` scripts/tools/models/decode/frame/probe/chained | `docs/evidence/nakamura-sbs/` (new dir) | 461 | 92.9 MB |
| **PR-B total** | | | **793** | **210.8 MB** |

- Backlog items verified: the 4 proof videos from #431 are byte-identical in the
  repo (`same`, git blob SHA match) — but the `flip_2k26.py` fix and all `shared/`
  scripts are **not** in any repo. `shared/flip_2k26.py` (fixed rule) **differs**
  from `anim-real-models/flip_2k26.py` (pre-fix) — land `shared/` as canonical
  under `tools/animation/anim-retarget/flip_2k26.py`; the pre-fix copy lands under
  `real-models/` with a note. 57 files in `anim-real-models/` are byte-identical
  to `shared/` and are marked `dup-local` (skip).
- Nakamura: KoC2 half done — 6 moves rendered (`renders/`, mp4+gif each) plus 6
  **different-byte** `koc2-real/` variants and 2 `not_reading` moves (middle-kick,
  soccer-ball-kick) — 8 moves, 29 render files total. 2K26 half not done; its
  source data is the 4 raw `.clips` dumps (Drive, Group D).
- `part-b/videos/` (4 files) are byte-identical dupes of `videos/` — skip.
- `nakamura/.../work/2k26-extract/aurora-clips-codec/` is a vendored JS toolchain
  copy — land with its existing provenance (keep the dir name).
- Estimated API calls: ~793 blob POSTs + ~35 bottom-up trees + commit + ref + PR
  ≈ **~830 calls**. Split into 3–4 commits by group (B1+B2 / B3 / B4+B5 / B6).
  Total for both PRs ≈ **~1,000 calls** — inside one hourly rate-limit budget
  (5,000/hr authenticated), but run the two PRs as separate invocations.
- Drive-vs-GitHub: **GitHub** for all of PR-B. Finals, scripts, clips, and curated
  evidence belong in the repo next to the #431 videos; bulk intermediates go to
  Drive (Group D).

## Group D — Drive-bound (3,697 files, 460.6 MB; NOT for GitHub)

| Contents | Files | Size | Why Drive, not GitHub |
|----------|------:|-----:|-----------------------|
| `anim-perfect-rigs/part-a/` intermediate GLB variants (`*.glb`, `*_aligned`, `*_tpose`, `*_clean`, `viper_weights_fixed` + `.map.json` sidecars) | 23 | 139.3 MB | Superseded pipeline stages; finals are in PR-B/B3 |
| `vpw2-hidden25-renders/` ROMs + zips (VPW2/VPW64/Revenge `.z64`, 3 zips) | 6 | 116.4 MB | **ROMs must never go to GitHub** |
| Nakamura bulk frames (`work/frames/`, `frames-koc2-real/`, `work/verify/`, `koc2-video/verify/tmp/`) | 2,287 | 78.5 MB | Intermediate frame dumps |
| Nakamura `clips/2k26/` raw `.clips` dumps (4 files) | 4 | 70.7 MB | Raw 2K26 motion-area dumps; source data for the unfinished 2K26 half — preserve, don't version in git |
| `anim-perfect-rigs/part-b/renders/` + `part-a/frames/` + `anim-real-models/renders/` frame dumps | 1,128 | 29.1 MB | Per-frame render dumps |
| Nakamura `work/koc2-video/test/` golden-real frames | 92 | 2.1 MB | Test frame set |
| (excluded from manifest entirely) `egl-extract/` Mesa libs | ~125 | ~43 MB | Runtime junk — delete candidate, not even Drive |

Drive upload is a separate lane's job (Drive/rclone); this survey only classifies.
Suggested Drive home: the existing 2K/Bannon archive area, mirroring local paths.

## Group H — Hold / out of scope

- **`ppp-visuals/` (23 files, 5.4 MB): NOT Bannon.** It is the visual-verification
  output (Playwright screenshots + 49 s walkthrough video + probe scripts +
  `results.txt`) for a "PPP perf-groups fix" — a Physique Lab app (48 labs,
  Scarlett/Monk FBX models, soft-body poke, fight sim). No PPP repo was
  identified in this survey. Do NOT land in Bannon; route to the PPP lane/owner
  for a destination decision. (Note: the two `.webm` files are byte-identical
  dupes of each other, as are `02-`/`03-lab-picker-*.png`.)
- **`rope_fix_evidence/` (empty dir): nothing to land.** Its content is already
  in the repo as `docs/evidence/ropefix_2026-11-19/` (25 files incl. `fixed-run2/`).
  Local dir is an empty husk; safe to remove in a later cleanup (not this lane).
- **`vpw2-hidden25-renders/` — data-loss warning:** all `models/`, `textures/`,
  `assembled/`, `revenge/`, `vpw64/` subdirs are **empty**, and `tools/` holds
  only `__pycache__` bytecode — the extraction scripts and all extracted models
  are gone from this dir. Only ROMs/zips survive. If the extracted VPW2 models
  matter, they must be re-extracted (or found in another lane's dir — out of
  this survey's scope). Flagged, not acted on.
- **`anim-real-models/rar/`**: empty dir, nothing to land.

## Blockers / risks for the push lane

1. **Moving base**: web-upgrade head advanced during this survey
   (`cc12d56668` → `2509b03a`). Re-check head at push time; rebase the branch
   if the coordinator merges mid-push.
2. **Recursive-tree verification is broken for web-upgrade** (API 500s).
   Verify the push via the compare API or subtree trees, never the recursive
   tree (and never conclude absence from a `truncated: true` tree).
3. **Large blobs**: two ~27 MB Ronye GLBs (base64 ~36 MB each in the blob API)
   — under the 100 MB limit, but keep them in their own small batch so a
   transport hiccup doesn't lose a big commit.
4. **Merge coordination**: both PRs target `muse/web-upgrade`, same as round 1
   (#430/#431) — hand to the Bannon merge coordinator after opening; do not
   merge directly.
5. **Drive capacity**: 460.6 MB of Drive-bound material needs the Drive lane;
   the ROMs (116 MB) and `.clips` dumps (71 MB) are the priority (irreplaceable
   source data); frame dumps are lowest priority.
6. **No blockers on content**: every GitHub-bound file is a work product
   (renders, scripts, clips, rigs, docs); no secrets, no ROMs, no file over
   the size limit. `tools/animation/anim-retarget/` and
   `docs/evidence/nakamura-sbs/` are new dirs (verified 404) — no conflicts.

## Already in the repo (no action)

- 8 anim-proof videos (`docs/evidence/anim-proof/`, via #431) — byte-identical
  to `anim-perfect-rigs/videos/`.
- Gallery v2 sheets (14 JPGs) + `GALLERY-V2.md` + `README.md`
  (`docs/gallery/`, via #430). Local `version-gallery/sheets-v2/` is empty —
  the repo is the only copy of the sheets.
- Rope-fix evidence (`docs/evidence/ropefix_2026-11-19/`, 25 files).
- `muse/wrestling-arcade` has none of this lane's content; no arcade-side
  action needed (it follows web-upgrade through the merge flow).
