# Ronye (Kanye West)

**Ronye — The Visionary, The Cultist.** Kanye West archetype; The Dynasty +
The Inner Circle. Book 5 Pt 2 line 1097: "Ronye (The Cultist) offers his
services to The Administration, claiming he knows the 'Spells' to bind
Vain." LP 11, 69 mentions. **WRESTLES.**

## Model

- **Source:** GTA V "Kanye West" add-on ped (`KanyeWest.ydd` + `.ytd`),
  converted with `tools/gta/convert_ydd_glb.py` (fivefury 0.5.1). See
  `GTA_PIPELINE.md` in this directory for the pipeline.
- **GLB:** `ronye.glb` — 30,956,248 B; 215,216 vertices; 99,837 triangles;
  58 meshes; 12 images; 6 components (hand, feet, lowr, head, uppr, hair);
  98-joint GTA V ped skeleton; measured height **1.838 m** (bind pose).
- **Attire (ring1, default):** peach Champion hoodie with the Champion chest
  logo, white undershirt, black pants, white sneakers.

## Verification (2026-11-21, look-checked)

- Structural: 98 joints, skeleton root node 0, bbox height 1.838 m,
  max |IBM x world - I| = 5.9e-08 (skin math exact), no NaN, weights sum
  to 1. Faces +Z in glTF space (eye bones +0.09 ahead of the head joint).
- Renders in `renders/` (Blender 4.0.2, Cycles, 64 samples), all PASS:
  front (Champion logo reads correctly, not mirrored), back ("SUPREME"
  across the upper back reads correctly), side (Champion sleeve script
  reads correctly, ankle zips visible), head close-up (Kanye face, clean
  hairline, no seams), posed T-pose (arms raised, elbows bent — shoulders
  deform smoothly, no tearing, no detached geometry; the skinning proof).

## Wiring

- `src/data/model_sources.json`: `RONYE` entry (status canon, faction
  The Dynasty, archetype freeAgent — no book evidence for a wrestling
  style, so the neutral fallback; target_height_m 1.838 measured from
  this GLB).
- `tools/models/gen_model_wiring.py`: `RONYE` in NEW_CANON, so the
  generator emits his `CHAR_MODEL_DEFAULTS` row (this GLB is his
  default/first attire) + MODEL_LIBRARY row in both HTMLs; the canon
  backfill registers him in CHAR_META + MOVESET_DB + ROSTER_SPEC, so
  ROSTER_ALL lists him.
