# Triple H attire — CONVERSION NOTE (read before wiring)

**Bannon location:** `assets/reference/wmxix-triple-h/` (evidence only).
Landed 2026-11-19 by the wrestling full-pull wiring lane.

**STATUS: BLOCKED — NOT a playable attire.** The faced assembly's
triangulation is broken (renders show giant slivers, not a humanoid).
No GLB is staged — the lane deleted its bad GLB rather than ship it.
Do NOT copy anything from this dir into `assets/models/` or
`assets/models/dropins/` as a playable attire. The fix path is a
re-triangulation lane with the ISO (per-batch re-triangulation in
assembled space, Table1 detail verts, `000_0.tex` → PNG + UV recovery),
then Blender cleanup → GLB → drop-in → UniRig auto-rig → attach as a
TRIPLE_XXX attire. Target: TRIPLE_XXX (moveset in
`assets/moves/roster_movesets.json` under `sets.TRIPLE_XXX`).

---

**Slot 000 = Triple H — the ONLY confirmed XIX wrestler identity**
(confirmed 2026-10-15 from `hhh_` texture names; see
`western-heart/teardown/wwe-wrestlemania-xix/WRESTLER-IDENTITY-MAP.md`).
Target in Bannon: **TRIPLE_XXX** (`assets/models/TRIPLE_XXX.glb` + `_suit` /
`_tights` / `_trunks` variants already exist; moveset in
`assets/moves/roster_movesets.json` under `sets.TRIPLE_XXX`). Per the attire
rule, a canon person with GLBs ALSO gets their WWE base model as an attire.

## What is staged here

| File | What it is |
|---|---|
| `TRIPLE_XXX_wmxix.obj` | The repo's "solved" assembly: `wrestler-000-solved-faced.obj` (606 verts, 580 faces, meter-scale, Z-up, bbox 0.77 × 1.27 × 2.22 m). Translation-only assembly per `WMXIX-ASSEMBLY-SOLUTION.md`. **See the problem below — do not wire this mesh as-is.** |
| `TRIPLE_XXX_wmxix_points.obj` | Same assembly as a point cloud (606 verts, 0 faces) — `wrestler-000-solved.obj`. This is the verified artifact: the scatter plot shows a humanoid column. |
| `000_0_raw_strip.obj` | The raw extracted mesh: `wmxix/wrestlers/000/000_0.obj` (606 verts, 383 faces, s16/64 units, UNASSEMBLED — all 13 batches stacked in bone-local space at the origin). The strip triangulation is coherent in local space; it is the per-batch geometry before assembly. |
| `wrestler-000-solved-views.png` | The repo's own proof render — a 3-view POINT SCATTER, not a shaded mesh render. Front view shows a vertical humanoid-ish column; a detached cluster (arm) is visible. |
| `render-faced-front-PROBLEM.png` | MY render (Blender 4.0.2, this lane) of the faced assembly, front view. **It is broken — see below.** Kept as evidence, not as a deliverable. |
| `render-filtered-front-PROBLEM.png` | MY render after removing every face with a max edge ≥ 0.2 m (353 faces kept). Still broken — disconnected fragments. Filtering does not save it. Kept as evidence. |

## The problem: the faced mesh is NOT a usable attire mesh

I rendered the "solved" faced assembly in Blender and looked at it with my
own eyes (front + side). It is **not a humanoid surface**: giant sliver
triangles span the whole body, and the shape does not read as a wrestler.

Measured (this lane, on `TRIPLE_XXX_wmxix.obj`):

- 580 faces: 315 have max edge < 0.1 m (local, fine), but **227 have max
  edge ≥ 0.2 m** and 51 have an edge over 0.5 m (max 1.0 m in a 2.22 m
  figure). Those long faces are the slivers in the render.
- Only 192 of the 580 face-index triples match the raw strip mesh's 383
  faces — the faced triangulation is a different, partly new set, and the
  new faces are the ones that span the body.
- Filtering to faces < 0.2 m keeps 353 faces / 473 verts, but the result
  renders as disconnected fragments, not a body (see
  `render-filtered-front-PROBLEM.png`).

Why: the 606 verts are 13 rigid body-part batches placed by translation
only. The batches do not share vertices and do not join up — each batch is
a small patch (a thigh tube, a partial head shell). The strip triangulation
was computed in bone-local space; carried into assembled space it connects
verts that are far apart. The repo's own assembly doc lists as remaining
work: "Verify strip triangulation produces clean mesh (not just point
cloud)" — that verification had never been done on a shaded render. Now it
has, and it fails.

**No GLB is staged.** I exported one from the faced OBJ in Blender
(`TRIPLE_XXX_wmxix.glb`, 46 KB) and then deleted it — shipping a GLB of a
broken mesh would mislead the wiring lane. The task's fallback applies:
stage the OBJ + a conversion note.

## What else is missing for a real attire

1. **No textures, no UVs.** Wrestler `.tex` files were never extracted to
   PNGs (only arena textures were). The OBJs carry no `vt`/`vn`/material
   lines. The face/head texture (`000_0.tex`) is still on the ISO.
   Without it there is no Triple H face — the mesh is untextured grey.
2. **No detail verts.** The 606-vert assembly is the 13 base batches only.
   Table1 detail verts (1,254 verts: head details, fingers, etc.) were
   never assembled (assembly doc, remaining work #1). The head is a coarse
   shell; there are no fingers.
3. **No skinning/rig.** The assembly is rigid per-batch placement, not a
   skinned mesh. It cannot be posed. Bannon's path would be the drop-in
   flow (`assets/models/dropins/` → `tools/unirig/batch_rerig.py` →
   `skinqa.cjs`), but that needs a clean closed mesh first — which this
   is not.
4. **Batch boundaries are not in the OBJ.** The OBJ has no group lines, so
   a per-batch re-triangulation cannot be done from this file alone — it
   needs the `.ymg` batch tables (on the ISO) or `assemble_wrestler_v2.py`
   (cited in `WIRING-INVENTORY.md` as reproducing the assembly exactly;
   NOT in the western-heart repo — only v1 `assemble_wrestler.py` is).

## What would fix it (future lane, needs the ISO or the v2 assembler)

1. Re-triangulate per batch in assembled space, using the `.ymg` batch
   tables (13 batches, batch→bone map in `WMXIX-ASSEMBLY-SOLUTION.md`
   §5) — faces must never cross a batch boundary.
2. Assemble the Table1 detail verts (1,254) the same way.
3. Extract `000_0.tex` → PNG (the TPL decoder is proven:
   `teardown/wmxix/decode_tpl.py`) and recover UVs — note UVs were never
   located in the YOBJ stream, so this may itself be open RE work.
4. Then: Blender cleanup → GLB → Bannon drop-in → UniRig auto-rig (GPU,
   Oracle VM) → attach as a TRIPLE_XXX attire.

## Bottom line

Slot 000's model is staged as extracted data with an honest problem note.
It is **not** a wire-ready attire. The wiring lane should NOT copy it into
`assets/models/` as a playable attire; the most it can be today is a
reference mesh under `assets/models/` with this note, or left in staging
until the re-triangulation lane lands.
