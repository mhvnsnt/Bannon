# Handoff — Referee from-files lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
This doc is for the lane that fixes the referee's look from the real source files.
Plain words.

## What this lane did
- Downloaded the referee models from the repo and compared them side by side:
  the big web copy is the correct one — it is the same woman as the main copy,
  the whole size difference is the picture files (textures) the main copy lacks.
  The merge keeps the big web copy.
- The owner looked at the renders and said the textures were wrong. A first fix
  was hand-patched (guessed pixels, mirrored UVs) and the owner REJECTED it
  (2026-11-23 08:41 EST): "not how they are supposed to be textured from the files."
- This lane then measured the real causes from the files, no guessing:
  - The brown-vs-striped leg is in the source model itself — the left leg's
    texture coordinates genuinely differ from the right's. Not a converter bug.
  - The dotted look is see-through stripes in the body picture plus the converter
    cutting out anything see-through. In the real game the body renders solid.
  - The grey chest patch is a piece sitting a hair inside the body with no picture
    of its own.
  - The body picture must be treated as solid (opaque) at the texture step; the
    hair keeps its real see-through edge.

## What is landed vs what is still workspace-only
- The correct big referee file is already in the repo on the web side (merge keeps
  it via the GLB pick list in Bucket C). Nothing new to push for the model itself.
- Workspace-only records (to be staged as docs by the land-everything sweep):
  - `~/workspace/bannon-424-merge-prep/referee-check/referee-texture-from-files.md`
  - `~/workspace/bannon-424-merge-prep/referee-check/uv-diagnosis.md`
  - `~/workspace/bannon-424-merge-prep/referee-check/NOTES.md`
  - `~/workspace/bannon-424-merge-prep/referee-check/REJECTED_DO_NOT_LAND.md`
- NEVER LAND (rejected by the owner — hand-patched guessing):
  - `ref_f10_web_FIXED.glb` (5,281,572 B, sha256 `b8268065…`)
  - `ref_2_20_web_FIXED.glb` (2,247,656 B, sha256 `298b859c…`)
  - `ref_f10_web_DEBUG.glb` (3,650,364 B — diagnostic only)
- Source files NOT in hand: the two referee `.mcd` model sources, their `.tex`
  texture sources, and the shared referee outfit picture set. The next step is a
  read-only fetch from the game server (`/data/2k/extracted/2k26-subsets/bakedfile03/`
  — two referee folders + `Characters/_Shared/Textures/`). That path is NOT verified
  live yet; it needs a server-side check. Until the real sources arrive, no honest
  re-do of the textures exists — do not guess again.
- The referee's hair picture (2.82 MB) is heavy for a phone — downscale it for phone
  weight AFTER the merge. Do not shrink it by deleting her hair.

## Next step
Fetch the referee source folders off the game server (or re-extract `bakedfile03.cak`),
then re-derive the textures and UVs from those real files and re-render for the
owner to see. Nothing lands until the owner sees it and says it is right.

## Owner rules that apply
- Textures come from the files — never hand-patch, never invent pixels, never mirror
  UVs as a guess. The owner rejected the guessed fix; a second guessed fix wastes
  his time and tokens.
- Show the work — renders he can see — do not describe files he cannot see.
- The big file stays; fix it, do not replace it.
