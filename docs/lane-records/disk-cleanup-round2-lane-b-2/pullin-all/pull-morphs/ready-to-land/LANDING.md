# LANDING — BANNON_MORPHS pull (ready-to-land package)

This package was built flag-blocked: an execution-risk flag stopped the
git/push steps, so the lane built the complete package instead of a PR.
Nothing here was pushed. To land it:

## 1. Branch

From the Bannon repo, branch off `muse/web-upgrade`:

```
git checkout muse/web-upgrade
git pull
git checkout -b muse/pull-morphs
```

## 2. Copy the files (paths are repo-relative)

```
ready-to-land/tools/bricks-2k26/BANNON_MORPHS.html -> tools/bricks-2k26/BANNON_MORPHS.html
ready-to-land/assets/creation/morph-taxonomy.json   -> assets/creation/morph-taxonomy.json
ready-to-land/assets/creation/morphs/makehuman/*.target (26) -> assets/creation/morphs/makehuman/
ready-to-land/assets/creation/morphs/dd2/*.ini (4)  -> assets/creation/morphs/dd2/
ready-to-land/docs/MORPHS.md                        -> docs/MORPHS.md
ready-to-land/append_bricks_morphs.py               -> append_bricks_morphs.py
ready-to-land/proof/*.png (9) + PROOF.md         -> docs/proof/morphs/  (or the lane's proof dir of choice)
```

Total payload ≈ 6.8 MB (proof PNGs ≈ 5.6 MB dominate; 26 MakeHuman
`.target` files ≈ 1.0 MB; taxonomy JSON 82 KB; brick 25 KB; DD2 presets
49 KB; docs + script ~15 KB).

Do NOT copy `LANDING.md` or `PR_BODY.md` into the repo (this file and
the PR body are coordinator paperwork). Do NOT copy the lane workdir
`verify/` (harness + render scripts) or `sources/` (raw pull staging)
into the repo.

## 3. Append the brick to the engines

```
python3 append_bricks_morphs.py
```

Appends `BANNON_MORPHS.html` to `BANNON_v150.html` and
`BANNON_v150.src.html` (idempotent; skips if the marker is present).
Load order: the customize brick (`BANNON_CUSTOMIZE`) should come first
so the providers register at load — the morphs brick also retries on
DOMContentLoaded and exposes `BANNON_MORPHS.register()`.

## 4. Checks before push

- `node --check` on the script extracted from `BANNON_MORPHS.html`
  (already verified in the lane: syntax OK).
- Gitleaks scan before push (per lane rules).
- `git diff --stat` — expect 44 new files + 2 modified engine files
  (or fewer, if the proof PNGs go elsewhere).

## 5. PR

- Base: `muse/web-upgrade`. Head: `muse/pull-morphs`.
- Title: `Pull: morph systems — real face/body sculpt sliders (MakeHuman + CharMorph + Forge3D + DD2)`
- Body: `PR_BODY.md` in this package.
- Verify every blob on origin after push (per lane rules).

## What was verified in the lane (no re-verification needed)

- All four sources live (GitHub API, 2026-11-21); MakeHuman 1,280
  `.target` files enumerated, 26 downloaded with sizes matching API
  metadata; DD2 `.ini` sizes match; Forge3D `morphs.py` 4,944 bytes.
- JS port vs real Python `morphs.py`: 16/16 numeric checks pass
  (13 morph cases + head/jaw/centerline-gate checks; max abs diff
  1.0e-8, float32 mask quantization).
- Brick harness (fake engine + fake fighters): 28/28 pass.
- Blender renders (Cycles 32 samples): 6 proof renders, eye-checked —
  see `proof/PROOF.md` (written after the render run; if this file is
  absent the renders are still in `proof/*.png` — eye-check before
  landing).

## Known follow-ups (not this PR)

- MakeHuman / CharMorph delta bake onto a Bannon base body (the
  taxonomy + subset files are the input).
- M_Head trailing-data / CASBodyAdjustments.jsfb decode (unlocks
  target face sliders on 2K26 GLBs).
- Vitruvian full character fetch (610 MB repo) when the bake lane
  needs the base mesh + deltas.
