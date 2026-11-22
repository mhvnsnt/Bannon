# WORKLOG — bannon-2k26-models (Workstream 1: 2K26 models → GLB)

Resumed 2026-11-20 ~11:25 EST from the previous attempt's workdir (814 MB:
decoder + converter + 1 converted model + 157 local .mcd files + CakeTools
research). All 157 .mcd files were already local — zero VM contact in this
resumption (VM disk went 2.2 GB → 11 MB free / 100% full during the day).

## What happened, in order

1. **Assessed the decode state.** CM Punk GLB existed (18 meshes, 52,184
   verts). Re-rendered it (v2): red elbow triangle was already fixed in
   code, but the render showed dark ovals + gaps at the knees and a flat
   face. Diagnosed: 2K triangles are wound clockwise (D3D) — geometric
   face normals disagreed with stored (outward-verified) normals 200/0.
2. **Winding fix** (`tools/mcd2glb.py`): reverse each triangle's index
   order on export. Re-rendered (v3) and look-checked: correct — continuous
   legs, boots, beard, hair. V3 is the proof render.
3. **Batch run 2** (old code, killed by a runtime restart at 79 OK):
   12 arena + 1 character (Iyo Sky) failures, all the same EOF unpack
   error.
4. **TEXT string-table fix** (`tools/mcd.py`): those files use `TEXT`, not
   `ATEXT` — and the bare `find()` had read the trailer offset as a 9M
   string count. Added validated `_find_strtab()` (both tags), boneless
   support (arena props have no `BONE` chunk), boneless GLB path in
   `mcd2glb.py`. While fixing, caught my own off-by-one: offsets start
   past the count field (`off+hdr+4`), not at `off+hdr` — verified against
   the raw bytes (`vector\0J_Root\0...`).
5. **Variant filtering** (`tools/mcd2glb.py`): attire files pack
   runtime-toggled variants — `S_*` shadow proxies, `*_Entrance*`,
   `*_withBelt`, `M_HoodUp` — skipped so each GLB is one clean look.
   Iyo Sky: 31 models → 19 kept.
6. **Execution-risk flag**: fired on the GitHub repo read
   (`get_file_contents` on `mhvnsnt/Bannon` root). Per the task, stopped
   all repo-touching work at that point; the rest of the lane is payload
   authoring + local verification only. No clone, no git ops, no push.
7. **Batch run 3** (fixed code): 118 GLBs, 1 failure — `light_03.mcd`
   `KeyError(1)`: a single-bone file (skeleton root assumed bone 1).
   Fixed (bone 0 fallback), re-converted, index patched → 119/119.
   Also caught an arena slug collision (two `Ceiling_Lighting.mcd`
   overwrote each other) — fixed with parent-dir disambiguation and
   re-converted both.
8. **Wiring research** (sibling workdirs only, no repo access):
   `src/data/model_sources.json` is the truth; `gen_model_wiring.py`
   regenerates the HTML bricks. Wrote `payload/tools/models/
   merge_2k26_models.py` + `payload/assets/models/2k26/roster-meta.json`.
9. **Skeleton-unification bug** (found by the merge test, not the renders):
   13 of 80 combos have attire skeletons that are SUPERSETS of the base
   skeleton by name (up to +188 bones) in a different order — 285k Iyo
   verts referenced joints that didn't exist in the exported 175-bone
   skin. Fixed with a unified skeleton (base first, extras by name) +
   name-based skin remap + u16 `JOINTS_0` over 256 bones. Punk GLB
   byte-identical before/after (no-op for matched skeletons).
10. **Batch run 4** (final code): 119/119, 0 failures. Blanket check: all
    1,066 skinned primitives in range; 12 GLBs use u16 joints.
11. **Generator refresh fix** (`payload/tools/models/gen_model_wiring.py`):
    the shipped generator skips its sections when its marker is present —
    new characters would never appear. Made it strip + re-insert the
    marked sections, always insert new alt rows, and fixed a blank-line
    growth bug in the brick replacement. Verified idempotent (two runs,
    same md5) + all three JS blocks pass `node --check`.
12. **Wiring test** (`scratch/`, real file copies): merge + generator
    end-to-end — 91 characters, 156 library rows, 81 defaults, 8 new alt
    rows, brick JSON parses, 57 2K26 characters in the brick.
13. **Payload packaged** (`payload/`, 203 MB): 80 GLBs + index +
    roster-meta + merge script + updated generator + decoder tools +
    docs. `LANDING.md` written (blocked on the flag, needs Mars's
    go-ahead).

## Final numbers

- 157 .mcd files in, 119 GLBs out, 0 failures.
- Characters: 57 chars / 80 GLBs / 2,955,435 verts / 4,403,020 tris /
  212,423,992 bytes.
- Arena (workdir only, arenas lane): 39 GLBs / 1,132,914 verts /
  303,202 tris / 48,752,844 bytes.
- Disk-blocked (no .mcd locally, VM 100% full): 12 wrestlers (Bayley,
  Demon Finn Balor, Nakamura, Aleister Black, Kairi Sane, Gunther, Damian
  Priest, Dominik Mysterio, Carmelo Hayes, Logan Paul, Yokozuna, LA
  Knight) + 14 referee variants.

## Renders (look-checked by own eyes)

- `renders/cm_punk_front_v3.png` — PASS (winding fixed).
- `renders/cody_front.png` — PASS (clearly Cody: blond hair, white jacket,
  tights, boots; no gaps or artifacts).
- `renders/iyo_sky_front.png` — PASS with noted quirks (long coat + fur
  collar read correctly; feathered collar tips show as thin spikes and the
  layered underwear shows through the open coat — both plausibly
  source-faithful, not decode errors). Re-rendered after the zero-weight
  fix; Blender import clean (no "not assigned to bone(s)" error).

## Zero-weight fix (late catch, 2026-11-20 ~12:20)

Blender's Iyo import warned "Some vertices are not assigned to bone(s)".
Cause: a few source verts have all-zero skin weights (4 in Iyo's hair /
pierce). In-game those would collapse to the origin when animated. Fix in
`mcd2glb.py`: pin zero-weight verts rigidly to their first influence
(weight 1.0). Survey found 32 affected character combos (29 unique GLBs)
+ 5 arena GLBs — all rebuilt, payload mirrored, blanket re-check: 0
zero-weight verts left in any of the 120 GLBs.

## Mars's disk orders (2026-11-20 ~12:28)

- 2K files go into the repo IN PIECES, decoded/wired only — this payload
  already follows that (GLBs + wiring, no raw game files).
- Raw CAK archives go to TeraBox via the arcade-side lane — NOT this lane,
  no upload attempted here.
- No Oracle disk expansion (not free). VM stays 100% full until the arcade
  lane clears PPP runner residue (~14 GB). This lane stays off the VM
  entirely; the 12 blocked wrestlers wait for that relief.

## Open items for the parent

- In-game proof (models inside Bannon itself) is OWED after landing.
- Textures: not pulled (`.mcd` carries no textures) — separate pass.
- Disk relief needed before the remaining 12 wrestlers can be pulled
  (arcade lane clearing PPP runner residue, ~14 GB expected; no Oracle
  expansion — Mars 2026-11-20 ~12:28).
