# Handoff — Tripo inventory / labeling / measurement lanes

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
This doc covers the three Tripo lanes (inventory, labeling, measurement). Plain words.
Owner-confirmed 2026-11-23: "Triple 3D" is **Tripo** (Tripo AI / Tripo3D Studio).
Docs must say "Tripo", not "Triple".

## What these lanes did
- **Inventory:** counted every Tripo-made model in the repo — **120 files confirmed
  Tripo**: 52 documented files in `assets/models/` + 67 Tripo attires in
  `assets/characters/` across 30 characters (50 already rigged, 17 still statues
  needing a rig) + 1 more (Pablo the Minotaur) named only in the model-sources file.
  The top level holds 135 character files in all — of the rest, **82 are UNKNOWN**
  (no repo document names them Tripo) and **1 is NOT Tripo (Sombra Negra)**.
  Everything under the 2K19/2K20/2K22/2K26 folders is 2K-extracted stock, not Tripo.
- **Labeling:** tagged 131 entries in model_sources.json as Tripo, labeled all 21
  Tripo files in CANON_MODELS.md, and explained the 82 unknowns in inventory §7
  (38 files whose character's attires are documented Tripo but the top-level file
  itself is never named; 4 CODY_gear files; 8 game-only fighters the status doc
  says were never generated; 10 base/test meshes; 20 with no document trail at all;
  2 STICKUP variants). **44 Tripo files have no entry to label at all** — entries
  need creating, not tags.
- **Measurement (Step 0):** measured BANNON, ONYX and CAIN_ELIAS_gear plus Batch A-1
  (15 files) — all ~18,000 tris (Tripo's cap), 12 of 15 already carry the 58-joint
  Mixamo skin, 3 are still statues. BANNON is ready to rig first. The old "500k+
  tris" claim does NOT hold for these — they are already inside the 2K26 tri band.
- **Upgrade plan (his models stay his):** measure → clean up/decimate where needed →
  re-rig to the universal 2K26 rig (175 joints) → skin to 2K26 level → re-lay the
  atlas into 2K26 sheets (same pixels, new layout) → retarget real clips, walk/idle
  first → full verify + owner approval. **BANNON first, one character proven
  end-to-end before the next.**

## What is landed vs what is still workspace-only
- STAGED, ready for the parent to push:
  - Bucket D — Tripo inventory (`assets/models/TRIPO_INVENTORY.md`, 44,529 B) +
    attire order rule (`assets/models/ATTIRE_ORDER_RULE.md`, 12,288 B).
    The attire rule is the owner's decision: **(1) Tripo models first (default /
    first attire), (2) then 2K26 and 2K mod models, (3) then lesser-quality last.**
  - Bucket E — `assets/models/CANON_MODELS.md` with Tripo labels (9,196 B).
  - model_sources.json (own push call, after Bucket B) — the labeled version,
    1,089,120 B, sha256 `f202a1f6…`, 131 Tripo tags.
- Workspace-only (staged as docs by the land-everything sweep where pushable):
  - `~/workspace/bannon-tripo-inventory/TRIPO_INVENTORY.md` (source of Bucket D)
  - `~/workspace/bannon-tripo-inventory/measured/` — Batch A-1 measurements (15 files)
  - `~/workspace/bannon-models-2k26-level.md` — Step 0 measurements + upgrade plan
  - `~/workspace/bannon-2k26-model-spec-measured.md` — the measured 2K26 spec
- Still owed (measurement): 184 files — Batch A remaining 34, Batch B 82 unknowns
  (parsing the files settles whether they are Tripo — look for `tripo_` in the
  material names), Batch C 68 attires. 14 top-level folders were never listed
  (repo walk hit a rate limit) — follow-up listing owed.
- The 39 missing characters (from the cross-game pull-in) need NEW models made,
  Tripo first — they are Bannon-originals with no model in any other game.

## Next step
Push Buckets D + E and model_sources.json. Then run measurement Batches A-2/A-3,
B, C. Then the rig work: BANNON Step 2 re-rig first (walk/idle proof, eye-checked),
ONYX part-split, CAIN joint-map retarget.

## Owner rules that apply
- Tripo models go FIRST in every character's attire list — forefront, default.
- His models stay his — upgrade them, do not replace them with someone else's.
- The 8 game-only fighters are blocked on an owner-side unblock (Tripo credits or
  HF_TOKEN), not engineering — do not present them as an engineering delay.
- Never show grey/untextured renders as finished. Textured renders only.
