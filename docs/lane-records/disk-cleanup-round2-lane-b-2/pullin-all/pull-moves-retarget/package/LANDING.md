# Landing instructions — retarget pull (lane F)

Ready-to-land package. **No branch or PR was created by this lane** — an
execution-risk flag stopped git/push steps (per the task's fallback rule,
the lane built the complete package + report instead of pushing past the
flag). The landing lane (or coordinator) performs the steps below.

## Base

- Branch from **`muse/web-upgrade`**. Head observed 2026-11-22 ~03:40 EST:
  `d9c00a1bb13e5ec9ff413094a73930d2eeb2974d` ("Merge PR #291 (showcase
  match — Toxin vs Locomotive) into muse/web-upgrade"). **Re-check the
  head at landing time** — the merge wave is active (PRs #280–#287,
  #291 merged 2026-11-21 evening).
- Suggested branch: `muse/retarget-moves`
- PR vs `muse/web-upgrade`. Gitleaks before push. Verify every blob on
  origin after push. No force-push/rebase of pushed work.

## Step 1 — copy the package (verbatim, mirrors repo paths)

Copy everything under this package root onto the repo root, preserving
paths. Nothing in the package overwrites an existing repo file EXCEPT the
two merges in Step 2 (all other paths are new):

```
animation_bridge/bannon-retarget-bridge.ts     (new)
animation_bridge/engine/*                      (new dir, 14 files)
animation_bridge/engine/v10/*                  (new dir, 16 files)
animation_bridge/vendor/*                      (new dir, 4 files)
assets/moves/clips/WG_*.json(+.jgz)            (new, 24 files)
assets/moves/clips/WH_*.json(+.jgz)            (new, 16 files)
assets/moves/clip_conventions.retarget-patch.json   (new; merge in Step 2)
assets/moves/clips_available.retarget-patch.json    (new; merge in Step 2)
assets/moves/retarget-manifest.json            (new)
assets/moves/retarget-sources/wrestling-game/* (new dir, 6 files)
assets/moves/retarget-sources/wh-mocap/*       (new dir, 10 files)
docs/RETARGET-PULL.md                          (new)
tools/retarget/*                               (new dir, 6 files)
tools/bricks-2k26/BANNON_RETARGET.html         (new)
tools/animation/auto_rig_humanoid.py           (new; check for an existing
                                                tools/animation/ dir first)
```

Total: ~11 MB, ~103 files. Largest single file: 791 KB
(`WH_T7_SUPLEX_VICTIM.json`). No file is near GitHub's 100 MB limit.

## Step 2 — merge the two patches (do NOT copy over the live files)

1. **`assets/moves/clip_conventions.json`** — merge the 20 entries from
   `clip_conventions.retarget-patch.json` under the top-level `"clips"`
   object. The patch file stays in the repo as the provenance record.
   (The baked clips also carry `__conv=true` in the file itself, so the
   table is belt-and-suspenders — but merge it anyway; it is the
   documented system of record.)
2. **`assets/moves/clips_available.json`** — add the 20 names from
   `clips_available.retarget-patch.json` via the repo's generator if one
   exists (the file header says how it was generated), else append the
   names to the `names` array and re-sort. Verify the count goes
   1,444 → 1,464 and the 20 new names are present.

## Step 3 — append the brick to BANNON_v150.html

Append the contents of `tools/bricks-2k26/BANNON_RETARGET.html`
**AFTER the BANNON_CLIPS2K26 brick** (the brick wires that seam — it must
load after it; order otherwise does not matter). The brick is a single
`<script>` block, 84,886 bytes, self-contained (core inlined, no imports,
no THREE dependency for the math).

Do NOT hand-edit the inlined core. If the core ever changes, edit
`tools/retarget/retarget-core.js` and rebuild:
`node tools/retarget/build_brick.cjs && node tools/retarget/sync_check.cjs`.

## Step 4 — verify before pushing

From the repo root:

```sh
node tools/retarget/verify_retarget.cjs   # expect 11/11 pass
node tools/retarget/sync_check.cjs        # expect OK
node tools/retarget/bake_retarget_clips.cjs   # expect 20 baked, 0 failed
                                            # (re-bake is deterministic;
                                            #  git status should show no
                                            #  changes to the baked clips)
```

Note: `verify_retarget.cjs` test 1 and test 5 read `clip-joint-hashes.json`
and an AnimIT sample clip — they prefer the lane's staging copies when
run from the pull package, and fall back automatically to the in-repo
files (`assets/moves/clip-joint-hashes.json` + the first clip in
`assets/moves/clips-animit/`) after landing. No edits needed. Test 5's
"22 tracks mapped" count will differ in-repo (it depends on which
AnimIT clip is first alphabetically) — the pass/fail is what matters,
not the exact count.

If a TS toolchain is available, type-check the bridge:
`tsc --noEmit` over `animation_bridge/` (the lane parse-checked all 31
`.ts` files but did not type-check — no `three` types were installed).

## Step 5 — gitleaks + push + PR

- Run gitleaks on the branch before pushing (the package contains no
  secrets — the manifest holds only SHA-256 hashes and public repo URLs
  — but check anyway).
- Push the branch, open the PR vs `muse/web-upgrade`, verify every blob
  on origin (spot-check the 20 clips + the brick + the vendor dist).

Suggested PR body:

> **Retarget pull (lane F): one clip library plays on any skeleton.**
>
> - Universal retarget core (`tools/retarget/retarget-core.js`) + live
>   brick (`BANNON_RETARGET`, kill-switched) + TS bridge
>   (`animation_bridge/bannon-retarget-bridge.ts`, three.ws 0.1.2 vendored).
> - Fills the `BANNON_CLIPS2K26.toBannonClip` seam (AnimIT 2K26 clips →
>   STUDIO clips at runtime).
> - 20 real wrestling-move clips baked: 12 WG (Suplex, German, Chokeslam,
>   DDT, Tombstone, BrainBuster × atk/vic) + 8 WH (T3/T7 Winding Nut +
>   Suplex × thrower/victim), all ABSOLUTE convention, margins 1.59–1.78.
> - Verification: 11/11 harness tests pass — cross-skeleton pose error
>   0.029° mean / 0.417° max; WH round-trip 0.004° / 0.033°; three.ws
>   cross-check 0.0000°. See `VERIFICATION.md` (lane workdir) and
>   `docs/RETARGET-PULL.md`.
> - Limitations (in `docs/RETARGET-PULL.md`): WG clips are in-place (no
>   root motion in the JSONs); WH rotations are swing-only; WH pairs are
>   not time-aligned in the source; **the AnimIT axis remap needs an
>   eye-check on a real 2K26 GLB** — first in-browser playtest is owed.

## Step 6 — first in-browser playtest (owed, not done by this lane)

1. Load the game, confirm `BANNON_RETARGET.status()` reports
   `enabled:true, core:1.0.0` and `wireClips2K26()` reports wired.
2. Play `WG_SUPLEX_ATK` + `WG_SUPLEX_VIC` on two fighters (in-place —
   position them in a clinch first). Confirm both play and look like a
   suplex.
3. Play `WH_T3_SUPLEX_THROWER` + `WH_T3_SUPLEX_VICTIM` (root motion
   baked in, 1.0 m pair spacing). Confirm the thrower throws and the
   victim lands.
4. Convert one AnimIT clip via `BANNON_RETARGET.toBannonClip` and play
   it on a real 2K26 GLB. **Eye-check the axis remap**: if the motion is
   mirrored or backward, the fix is the `AXIS_MAP` constant in
   `tools/retarget/retarget-core.js` (then rebuild the brick + re-run
   the harness).

## Rollback

- Kill switch (no redeploy needed for the brick path):
  `window.BANNON_RETARGET_ENABLED = false` — every brick function
  returns `{ok:false, reason:'disabled'}` and the engine uses its
  existing clip path. The 20 baked clips are inert files until
  referenced; the conventions patch entries only affect those 20 clips.
- Full revert: revert the PR. The package adds no migrations, no
  renames, and overwrites no existing file except the two Step-2 merges.
