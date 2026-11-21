# JBOY Conversion — Gangrel → Grave

**Lane:** JBOY conversion (2026-11-21). **Workdir:**
`~/workspace/joemashups-wireup/` (`JBOY_PROGRESS.md` is the running log).
**Source:** `Gangrel_By_JOEMASHUPS.rar` — JOEMASHUPS 2K20 mod,
`ch70602.pac` (22,958,080 B, dated 2021-10-06).
**Canon:** Grave (canon hunt phase 1 #1, Mars's named priority).

## The format surprise

Gangrel's mod is NOT 2K26 and NOT `.mcd`. It is a 2K20-era mod whose
model is **JBOY** (Yuke's 3D Object variant — the 2K19/2K20 format,
big-endian header). The container decodes as EPK8 → PACH directory
(14 entries) → one big ZLIB stream (20,572,120 B decompressed) + 12
small tail entries. No `.mcd` / `.mdl` / `.dds` files — the textures
live inside the JBOY containers, and the `.pac` holds THREE models,
not one:

| Entry | Contents | Converted to |
|-------|----------|--------------|
| `0000.yobj` | Main body: 17 sub-objects, 421 bones, 119 emotes | `gangrel_default.glb` (with hair merged) |
| `2715.yobj` | Hair: 2 sub-objects, 237 bones | merged into the default |
| `5610.yobj` | Gear/outfit: 5 sub-objects, 421 bones | `gangrel_gear_full.glb` (merged over the body) |
| `000A/` | 17 DDS textures (head, all_color, color, hair, eye, eye_ov + _n/_mr/_mf) | embedded as JPEG/PNG |

The `GANGREL.zip` (102 MB) is entrance media only (5 Bink videos +
`.aep`) — no model in it.

## The converter already existed (pre-made parts first)

A YOBJ→GLB converter already existed in this workspace as compiled
bytecode (`~/workspace/pac-toolchain/__pycache__/`, Nov 19 15:03) —
and its **sources** were found intact at
`bannon-verify-and-complete/lanes/w4-2k19/wh-tools-wwe/` (the w4 2K19
lane): `yobj.py`, `yobj_to_gltf.py`, `pac_unpack.py`, `yuke_bpe.py`,
`oodle_krk.py`, `yanm*.py`, `PAC-FORMAT.md`, `YOBJ-YANM.md`.
No new converter was written from scratch and nothing was bought.
The w4 `yobj_to_gltf.py` (Nov 19 21:21) is newer and better than the
`.pyc` (15:03): it decodes real joint rotations (`rest_fk`) + the
true bone hierarchy instead of centroid positions + identity
rotations. The `.pyc` was marshal-inspected (never executed blind)
and the w4 source verified to produce identical geometry.

The converter sources land in this PR under `tools/yobj2glb/`
(the w4 copies, plus the two fixes below). `yobj.py` also exists in
the repo via PR #184 (`docs/verify-program/lanes/moves-k2/...` and
the arenas-a1 `yobj_fixed.py` variant); `yobj_to_gltf.py` and
`pac_unpack.py` do NOT — this PR lands them.

## Texture bindings (decoded from the model itself)

Each sub-object's material param block is a pointer table to 24-byte
records: kind `0x000F0018` = texture binding (2nd u32 = texture-table
index), kind `0x000A0018` = float param. The base-color slot is
record 13 (skin), record 4 (gear), record 1 (eyes). (Quirk: the
record NAMEs are shifted +1 vs their values — `g_mDiffusePrm` names
the NEXT record's texture. The mapping was verified by texture name
+ render, not by the names alone.)

| Meshes | Base color |
|--------|------------|
| sub00 + sub16 (head) | `head.dds` |
| sub01–sub09, sub13, sub14 (body/gear) | `all_color.dds` |
| sub10, sub11 (eyes) | `eye.dds` |
| sub12 (eye overlay) | `eye_ov.dds` (alpha) |
| sub15 (mouth) | FLAT dark red — `cmm_mouth` is a shared game texture, not in the `.pac` |
| hair sub00 (strands) + sub01 (scalp cap) | `hair.dds` (alpha) |
| gear sub00–sub04 | `color.dds` (alpha) |

DDS → JPEG q88 when opaque, PNG when the alpha channel is real; max
dimension 2048. Normals (`_n`) + metal/rough (`_mr`) are a follow-up
(DXT5nm needs a channel swizzle); v1 ships base color only, matching
the `.mcd` lane's v1 scope.

## The hair + gear merges

- **Hair:** the hair skeleton shares the body joints by NAME (J_Head
  matches the main skeleton to 0.00 mm / 0.00°, IBM diff 0.00e+00)
  and adds 170 `Hair_b*` joints the main model lacks. The merge
  (`jboy_merge_hair.py`) remaps shared joints by name and appends the
  `Hair_b*` joints with their transforms + IBMs. The hair's vertices
  weight only to `Hair_b*` + J_Head, so the remap is exact.
- **Gear:** the gear skeleton is IDENTICAL to the main skeleton (same
  421 bones, same order; body-joint world positions 0.00 mm median).
  The merge (`jboy_merge_gear.py`) appends the 5 gear meshes with a
  1:1 joint map and keeps the main skin's IBMs (the clothing follows
  the body's skeleton when animated). The 5610 model on its own is
  headless — it is NOT a standalone attire; the merged gear-full is.
- Morph-bone IBMs differ between the models (centroid-based, expected
  — the morph bones' centroids come from each mesh's own verts).
  19% of gear weight sits on `m###_` face bones; face bones don't
  move during body animation, so this is harmless.

## Two converter bugs found + fixed (permanent, in the converter)

The first render showed dark geometric patches over clean skin. The
UVs, textures, and wiring were all proven correct (UV sampling: 0%
black as-is vs 26–71% black v-flipped; nose/chest UVs land exactly
on their islands; embedded JPEGs verified pixel-identical to source).
The fault was in `yobj.py` itself — **both bugs are universal**
(verified identical on 2K19 `ch10002` and 2K20 Gangrel):

1. **Normals are tangents.** `read_normals` read the block at
   `normal_off`, but that block's vectors are perpendicular to the
   surface (dot histogram clusters at 0; outward agreement ~50% =
   random). The real normals are floats 3–5 of the 7-float vertex
   head, NEGATED (`-head[3:6]` points outward on 98.8% of torso
   vertices, 88.7% of head vertices). **Fix:** `read_normals` now
   returns the negated head normals; the old block read is kept as
   `read_tangents()`.
2. **Winding ~45% backwards.** Only 54–59% of triangles agreed with
   the true normals (head 53.7%, torso 58.7%). The strip parity rule
   (flip on odd-length strips) is wrong; four variants tested, none
   better than 58.8%. **Fix:** `read_faces` flips each triangle
   whose geometric normal opposes its vertices' head normals
   (100.0% agreement after the fix, both models).
   Note: the w4 `YOBJ-YANM.md` claim "winding verified against
   stored normals (head mesh: 7,649 agree, 0 disagree)" is WRONG for
   this mesh (only 53.7% agree) — the doc is corrected in this PR.
3. **UV normalisation (minor).** Gear YOBJs store V in [1,2] (a +1
   page offset; the renderer wraps it via REPEAT). The converter now
   normalises UVs to [0,1) on emission so the GLB is correct
   regardless of sampler wrap mode. The gate samples with REPEAT
   wrap to match.

## Gate results (JBOY GATE: 2 PASS → 3 PASS, 0 FAIL)

`verify_gate_jboy.py --render` (A1 structure, A5 normals/winding,
A6 torso-outward, A2 UV orientation, A3 texture assignment, A4 parts,
B1 render sanity). The shared gate (`tools/mcd2glb/verify_gate.py`)
gains A5 (normal/winding agreement, 99% bar — catches both bugs
above) + A6 (torso-outward, JBOY-only: `.mcd` M_Body is the whole
body in one mesh, so a centroid-outward test is meaningless there at
67–70% on known-good models). The `.mcd` gate was re-run with A5:
all 31 models pass (A5 99.62–99.89%; worst mesh M_Teeth, ~2.5% of
its triangles flipped — pre-existing, cosmetic, inside the mouth).

| Model | Meshes | Joints | Morphs | A5 | A2 | B1 |
|-------|--------|--------|--------|----|----|----|
| `gangrel_default.glb` | 19 | 591 | 476 | 100.00% | thigh/chest/shin 100%, face 97% | 0.5% black |
| `gangrel_gear_full.glb` | 24 | 591 | 476 | 100.00% | (same body) | — |
| `gangrel_gear.glb` (outfit only, unmerged) | 5 | 421 | 0 | 100.00% | chest non-black 100% | 0.9% black |

Renders (Cycles CPU, 32 samples, 768×1024, 3/4 front) were
look-checked against the source textures: clean pink skin, black
trunks, long hair, goatee, vampire eye makeup; the gear-full shows
the white shirt with red blood splatter, blue pants, black boots.
The mod's Gangrel has light-brown/blonde hair in its textures — the
render follows the source.

## Files in this PR

- `assets/models/2k20/gangrel/gangrel_default.glb` (11.2 MB) +
  `gangrel_gear_full.glb` (18.2 MB) — the two Grave attires.
  (The unmerged `gangrel_gear.glb` is workdir-only; it is not a
  standalone attire.)
- `tools/yobj2glb/` — the fixed converter + `pac_unpack.py` +
  `yuke_bpe.py` + `oodle_krk.py` + `yanm*.py` + docs +
  `jboy_texture.py` + `jboy_merge_hair.py` + `jboy_merge_gear.py` +
  `verify_gate_jboy.py`.
- `tools/mcd2glb/verify_gate.py` — updated with A5/A6 + REPEAT-wrap
  sampling. NOTE: PR #198 also adds this file; this version is a
  strict superset (all of #198's checks + A5/A6 + wrap fix) — on
  merge, this version wins.
- `docs/JBOY_CONVERSION.md` (this file) +
  `docs/model-mapping/CANON_MAPPING.md` (Grave → Gangrel).
- `src/data/model_sources.json` (Grave added, 53 → 54) +
  `BANNON_v150.html` + `BANNON_v150.src.html` (wiring regenerated
  via `tools/models/gen_model_wiring.py`).

## Known gaps (stated, not hidden)

- Mouth interior is flat dark red (`cmm_mouth` not in the `.pac`).
- No normal / metal-rough maps in v1 (base color only).
- No live in-game verification yet (renders + gate only — the game
  deploy is a separate program).
- The `yobj_fixed.py` arena variant (PR #184) has the same normal /
  winding bugs (it shares `read_normals` / `read_faces`); the arena
  lane owns that fix — this PR does not touch it.
