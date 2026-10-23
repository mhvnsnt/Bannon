# STICK UP entrance arena (reusable stage)

The arena from the STICK UP entrance videos (v1 and v2 use the same one). Saved here so any game or video can reuse it.

- `arena.ts`: three.js dressing, the exact code the kit renders with. It covers the titantron, LED pillars, ramp,
  stage deck, crowd ring, moving spots and the light rig. `arenaTick` pulses the tron on the beat grid.
- `tron_emblem.png`, `tron_name.png`: titantron screens (code-drawn, display name "STICK UP").
- `arena_reference.png`: a still from the v2 render.
- The ring is the game's ProceduralStage `arena` preset from brutalfistgrokversionten (`stage: 'arena'`).
