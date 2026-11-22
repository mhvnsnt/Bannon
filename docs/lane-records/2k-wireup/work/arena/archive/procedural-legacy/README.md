# Procedural legacy — REFERENCE ONLY

This folder is Bannon's old procedural stuff, saved so it can always be
revisited. Nothing here was deleted from the game — the originals still live
where they always did. These are copies, kept as a record of how the old
procedural builders worked.

**The rule going forward:** the game uses real models and real arenas. The
procedural builders below are not the forefront anymore — they are reference
material for anyone who needs to see how the old ring, the old bodies, or the
old crowd were put together.

## What's in here

| Archived copy | What it is | What replaced it |
|---|---|---|
| `tools/generative/world/arena_generator.py` | The procedural arena builder — a whole venue (ring, canvas, apron, posts, sagging ropes, turnbuckles, steps, barricade, ramp, titantron, side screens, light rig, crowd stands) built from boxes and cylinders in code, exported to GLB. | Real arenas: the 2K arena creator (`src/components/ArenaCustomizer.tsx`) + real arena assets from the Steam downloads (see `docs/ARENA_MAP_WWE.md`). |
| `tools/generative/world/ring_variants.py` | The palette file the arena builder reads — one HOUSE palette plus 6 company slots (owner palettes still pending). | The reskin pipeline (`src/data/arena_reskin.ts`) — palettes now come from a reskin plan, not a placeholder slot. |
| `tools/generative/world/crowd_generator.py` | The procedural crowd — varied humanoid fans built from geometry, placed in the stands, with CHEER / BOO / WAVE clips. | Real crowd assets, pulled in with the arena assets. |
| `stages/stickup-entrance-arena/arena.ts` | The Stick Up entrance arena dressing in Three.js — titantron, LED pillars, ramp, stage deck, floor, crowd silhouettes, moving spotlights. One character fixed vs the original: the original doc comment contains `render*/`, which closes the comment early and breaks parsing — the copy says `render/` instead (noted in the file's header). | The entrance editor + real stage pieces (the 2K Custom Entrance / Custom Arena spec). The Stick Up look itself survives as a template, not as code-built boxes. |
| `src/components/BannonSandbox.procedural-ring.excerpt.tsx` | Excerpt from `src/components/BannonSandbox.tsx`, lines 133–201: the sandbox's procedural ring — box mat, apron, cylinder posts, cylinder ropes. | Real ring models in the sandbox; the sandbox physics stays, the box-built ring goes. |
| `src/components/BannonSandbox.procedural-ragdoll.excerpt.tsx` | Excerpt from `src/components/BannonSandbox.tsx`, lines 336–504 (`buildPhysicalWrestler`): the procedural ragdoll wrestler — capsule/sphere body parts jointed together. The "tube body" style of fighter. | Real rigged GLB fighters (the drop-in → auto-rig → attach flow in `docs/CREATION_SUITE.md`). The procedural body is now the last-resort fallback, not the default. |
| `CharacterForge.ts` | The CAW data spec that fed the procedural body — morph sliders folded down into a `BodyConfigPayload` the renderer builds a body from (`faceMeshId: 'proc'`). | The same morph spec now drives real GLB models (bone scaling + morph targets on banked rigs). The spec survives; the procedural body it used to build does not. |
| `tools/generative/motion/procedural_moves.py` | Procedural move generation (motion side). | The 2K moveset library — authored moves in `MOVESET_DB`, not generated ones. |
| `tools/moves/gen_procedural_clips.cjs` | Procedural animation-clip generation (motion side). | Authored clips + the Dive Lab / moveset editor. |

## Still to archive (could not be fetched from here)

The main game's procedural builders live inside the big single-file builds,
which are too large to pull through the tools available here (over the 1 MB
fetch limit), and the repo is private so a plain download doesn't work either:

- `index.html` / `BANNON_v150.html` — `buildArena()` and
  `buildRingMatTexture()` (the procedural Three.js ring: deck, posts, mat
  with the BANNON center logo, verlet ropes), the procedural tube-body
  builder, and `applyAttire` / `applyHair` (procedural-body attire and
  hair-sphere styles). The exact ring colors from `buildArena()` are already
  recorded in `unreal/Source/BannonCore/Public/BannonArena.h`
  (`FBannonRingColors`: fire accent `#ff4500`, deck `#26262e`, post
  `#888894`, mat `#2c2420`; cold blue `#00bbff`; void purple `#9966ff`), so
  the look is preserved even before the code is copied.
- Whoever has a full checkout (Oracle VM or a local clone) should copy those
  sections into this folder as `.excerpt` files, the same way the
  BannonSandbox excerpts above were done: header comment with the source
  file, the line range, and what the section is.

## What stays procedural on purpose

Two things are still procedural by design, and that is fine — they are
physics, not looks:

- **Ropes as a physics constraint chain.** The Unreal arena header says it
  plainly: ropes stay "a lightweight physics constraint chain (the one thing
  kept procedural, like the web verlet ropes)". A rope that sags and rebounds
  is a physics job, not a model job.
- **The Retro (Procedural) body as a last-resort fallback.** The fallback
  chain is Default (real AAA GLB) → character alts → MDickie Base → Retro
  (Procedural). The procedural body only shows up when no real model exists
  for a fighter. It is the safety net, not the show.

## How to use this folder

- Reading it to understand how something used to work: yes, that's what it's for.
- Copying code out of it into the game: no. Build the real version instead.
- Deleting it: no. Mars's call was to keep the old stuff in the files as
  reference, always.
