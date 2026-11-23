# CROWD REPLACEMENT BRICK — design (build when bodies + textures land)

**Status:** design only, 2026-11-21 ~01:20 EST. Build is BLOCKED on the
13 missing bodies + 652 textures (sparse-CAK holes; torrent stalled;
community hunt list written — see COMMUNITY_HUNT_LIST.md).
**Goal:** replace PR #177's procedural fans with the REAL 2K26 Audience
bodies, keeping #177's structure (ramp-clear layout, default/opt-in wiring,
bowl profiles, bowl-transform adoption). Swap ONLY the fan models.

## What #177 keeps (do not touch)

- `CROWD_DEFS` bowl profiles (measured from real 2K19 stadium GLBs) +
  seat layout (rows/tiers/seat positions, ramp-clear corridor).
- Mode wiring: `window.BANNON_CROWD_MODE` ('2k' default, 'kaykit' opt-in),
  localStorage `bannon_crowd_mode`, pickers, PR #171 hook.
- Bowl-transform adoption (`pollArena2K` + `updateStageDir`) — the crowd
  follows the arena brick's bowl matrix.
- Kill switch `setEnabled(false)`.

## What changes: the fan factory

Replace the procedural seated-humanoid builder with a real-model factory:

1. **Assets:** 14 body GLBs (M_00–M_06, F_00–F_03, C_00–C_02), each with
   6 LOD levels (C0/L0–L4 from the .mcd), converted with the FIXED
   converter (section-aware `_parse_lods` — see CONVERTER_FIX_REPORT.md).
   Textures from the .dds set via the .mtls maps. Props: board, Camera,
   FoamHand, Mobile GLBs.
2. **Per-fan assignment** (from Crowd00.jsfb, decoded — see CROWD_SYSTEM.md):
   - Body: weighted random — men 7.0 each, women 9.0 each, children 3.3
     each (~52% / ~38% / ~10%).
   - Height: uniform random in the body's [min, max] cm (men 165–185,
     women 155–180, children 110–130); scale = height / 201.6 (file
     height ~2.016 m).
   - Texture variant: per-show params (AudienceTextureParameters) — v2;
     v1 uses each body's default .mtls textures.
   - Props: a % of fans get board / FoamHand / Camera / Mobile (rates
     from the Crowd00 prop entries — f5 weights 12/16; tune by eye vs
     real 2K crowd footage).
3. **LOD by distance** (thresholds from the defs: 52/40/28/16/4 m):
   LOD0 <4 m, LOD1 4–16 m, LOD2 16–28 m, LOD3 28–40 m, LOD4 40–52 m,
   LOD5 >52 m. (Threshold order to confirm against the game; the def
   stores them as (52, 40, 28, 16, 4).)
4. **Seating pose:** the .mcd bind pose is a standing T-pose; the game
   seats fans via the crowd animation clips. v1 poses fans seated via
   rig transforms (bend hips/knees to the seat) — a POSE on the real
   model, not a procedural model. v2 wires the real `crowd.clips`
   animations + CrowdAI behaviour when the clips are extracted.
5. **Instancing:** one InstancedMesh per (body × LOD) — 14 bodies × 6
   LODs = up to 84 draw calls worst case; in practice the far LODs
   dominate and near LOD0 instances are few. (PR #177: 32 draw calls
   for 3,000 procedural fans; the real-model version will be higher —
   measure and tune: fewer LOD levels in play at once, or merge LODs.)

## Verification gate (before anything goes to Mars)

- Every body GLB: 12 models, ALL with indices, verts divisible by 3 OR
  indexed (the gate from CONVERTER_FIX_REPORT.md) + renders clean vs the
  source (no triangle soup, textures on the right meshes).
- In-Bannon screenshots look-checked against real 2K crowd footage
  (2K26 RAW/SmackDown crowd shots): body mix, heights, shirt variety,
  props, seating density. If it doesn't look like a real 2K crowd, it's
  not done.
- Ramp-clear check: 0 fans in the entrance corridor (same deterministic
  check as #177).

## Dependencies

- Bodies + props + textures (blocked — see above).
- `crowd.clips` + CrowdAI/PedestrianAI/RingsideSpectatorAI .jsfb (v2;
  paths known in cak-known-paths.json, files not extracted).
- LegacyActLookup.jsfb (IN HAND — 1,181 tables; may map acts to poses;
  decode when building v1's seating pose).
