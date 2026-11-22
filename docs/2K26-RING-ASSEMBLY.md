# 2K26 Ring Assembly — Bannon's rings, built the way WWE 2K builds them

The ring is assembled from 2K26's own assembly model, not from hand-placed
guesses. This doc records the model, the measured table, and what is
derived (and why). The executable version of this doc is
`tools/harness/ring_assembly_truth.cjs` — it re-measures the GLBs from
disk and fails if the table drifts from the files.

## The 2K assembly model (found, not guessed)

2K26 does not store ring positions in a layout file. The assembly is two
things:

1. **A slot table.** Each arena picks a part per slot. `arenaInfo.json`
   (2K19, from `misc04_arena.pac`) is the game's own per-arena assembly
   table: `Stadium, CornerPost, LED_CornerPost, Rope, Apron, LED_Apron,
   Turnbuckle, Barricade, Fence, Stairs, RingMat, FloorMattress, Crowd,
   Titantron, Minitron, Wall_L/R, Header, Floor, MiscObjects` — plus
   `_CM` colour-variant fields: `CornerPost_CM, Rope_CM, Apron_CM,
   Turnbuckle_CM, RingMat_CM`. Example: arenaInfo00000 (SmackDown) has
   CornerPost 1, Rope 4, Apron 74, Barricade 16, RingMat 0;
   arenaInfo00001 (RAW) has LED_CornerPost 15, Rope 2, Apron 85,
   Barricade 17. Positions are NOT in arenaInfo — they are implicit in
   the part models' authored coordinates.
2. **Parts authored in ring space.** Every ring part's vertices sit at
   their final ring position: arena floor y=0, mat top y=1.067, ring
   centre at the origin. The authored vertex coordinates ARE the
   assembly data. The `.arenaprofile` files (37 decoded 2K26 profiles)
   carry only opaque part hashes — no positions, no colours — so they
   cannot drive assembly until the hashes resolve.

So: **slot table (part IDs + colour IDs) + parts authored in ring
space = the 2K assembly model.** Bannon's assembly table
(`BANNON_RING_ASSEMBLY.RING_TABLE`) follows this schema, with 2K26 part
variants from the `.mcd` catalog.

## The measured table

Every value below was measured from the real 2K26 GLB (vertex bounding
box, node transforms applied). All parts share one ring-space frame:
arena floor y=0, mat top y=1.067, ring centre at the origin.

| Slot | Part (GLB) | Instances | Placement | Measured bbox (centre / size) |
|---|---|---|---|---|
| RingMat | ring_mat.glb | 1 | identity | (0, 0.966, 0) / 5.959 × 0.202 × 5.959; top y=1.067 |
| Apron | apron01.glb (+ apron01_sd2024.glb) | 4 | (0,0,±3.03)/(±3.03,0,0), 0/180/±90° | (0, 0.556, −0.076) / 5.774 × 1.092 × 0.172 |
| LED_Apron | led_apron.glb | 4 | authored LEFT (x≈−3.03); rotations 0/180/±90° | (−3.03, 0.528, 0) / 0.144 × 1.056 × 5.56 |
| CornerPost | corner_post.glb | 4 (classic) | ONE post at (−2.943, +2.943); 4 rotations | (−2.942, 1.22, 2.943) / 0.246 × 2.49 × 0.246; top y=2.465 |
| LED_CornerPost | led_corner_post.glb | 1 | identity — all four posts in one file | (0, 1.235, 0) / 6.101 × 2.469 × 6.101 |
| Turnbuckle | turnbuckle.glb | 12 | 4 corners × 3 heights; BONES anchor at (−2.903, 2.902) | (−2.683, 0, 2.683) / 0.427 × 0.09 × 0.427 (mesh; extends inward from the bone to ~2.47) |
| TurnbuckleCover | turnbuckle_cover.glb | 12 | 4 corners × 3 heights, inside the bracket | (−2.432, −0.019, 2.429) / 0.249 × 0.231 × 0.253 |
| Rope | rope.glb | 12 | 4 sides × 3 heights; 25 bones at x −2.496…+2.496 | (0, 0, 0) / 5.032 × 0.032 × 0.033 (mesh extends 2 cm past the end bones) |
| Barricade | barricade_modern_led.glb | 1 | identity — the full barricade ring | (0, 0.551, 0.122) / 12.438 × 1.101 × 17.361; x ±6.219, z −8.559…+8.802 |
| BarricadeScreen | barricade_full_a.glb / barricade_full_b.glb | 0/1 | identity OVERLAY on the structure | (1.256, 0.532, 0.082) / 9.583 × 1.038 × 17.128 (both strips share the geometry) |
| Stairs | stairs.glb | 2 | (+3.044, 0, +3.044) yaw 45° + (+3.044, 0, −3.044) yaw 135° — PropsSet standard pair, frame-mapped (see below) | (0, 0.432, 0.402) / 0.89 × 0.864 × 1.52 |
| Floor | floor.glb | 1 | identity (FleetCenter RAW 2024) | (0, 0.172, −0.039) / 70.4 × 0.404 × 115.444 |
| FloorMattress | floor_mattress.glb | 1 | identity | (0, −0.018, 0.261) / 12.1 × 0.057 × 16.778 |
| Titantron | titantron.glb | 1 | identity, 33 m out on the stage side | (0, 3.244, −32.975) / 19.544 × 5.954 × 2.152 |

Measured but NOT placed by this brick (other lanes' territory):
**Fence** (ringside fence, stage side z −8.7…−19.7 — arena dressing),
**arena_chair / stadium_chair** (single chairs at the origin — the crowd
layout owns placement).

## What is derived (said plainly)

Two things in the kit are not measurable from the GLBs. Each is
documented with its reason in `RING_TABLE.derived`:

- **Rope heights 0.46 / 0.91 / 1.37 m** — real WWE 18"/36"/54". The rope
  GLB carries no placement, and the LED posts carry no eyelets (verified
  in the geometry: the post is a smooth column + LED strips, no
  attachment rings at any height).
- **Fabric apron plane 3.03 m** — the fabric panel is authored at z≈0
  with no placement node, so it hangs on the LED apron's measured plane:
  2K's own apron plane. The old 2.97 hand value is retired.

## The stairs placement (source data, not derived)

The stairs used to be the third derived value — a hand guess, one set
at (−1.5, 0, 3.46), front-centre. That guess is retired: the PropsSet
`.jsfb` placement files live in bf02 (not bf01, where the ring lane
looked) and were decoded 2026-11-22
(`assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json`, 88 sets).
Prop 32 is the stairs. The standard layout — 28 sets, including stock
arenas 301/502/791 and RAW_2019 — places TWO:

- propset (2K native, cm + yaw°): (+304.4, 0, −304.4) @ −45° and
  (+304.4, 0, +304.4) @ 225°
- frame map (mcd2glb: `pos_gltf = (x, -y, -z) * 0.01`, 180° about X):
  `pos_ring = (x, -y, -z)/100`, `yaw_ring = -yaw_propset`
- ring space: (+3.044, 0, +3.044) yaw 45° and (+3.044, 0, −3.044)
  yaw 135° — one diagonally in each +x-side corner, tall end (GLB
  local −Z) pointing at the ring centre.

The frame map is the trap: copying the raw propset numbers unmapped
lands the steps on the right corners but BACKWARDS (tall end out
toward the barricade). The harness (§13) re-derives the pair from the
PropsSet data on every run and checks the brick's table against it —
positions, yaws, and the tall-end direction (re-measured from the GLB
vertices). The old guess was 4.56 m from the nearest correct corner,
on the wrong side of the ring — and it passed the old harness because
the old harness only checked the two bricks against each other.

## Corrections this PR makes to PR #260

1. **Full_A/B are screen strips, not barricades.** Each is ONE mesh
   (`_movie_842_Barricade`, 56 verts) covering the front + right + part
   of the back. Modern_LED's 24 meshes contain NO `_movie` mesh — the
   strips ARE its screens. Correct assembly: Modern_LED structure +
   Full_A (or B) strip mounted on it. #260's variant switch (replacing
   the whole barricade with just the strip) left most of the barricade
   line bare. Fixed: the structure is always added; the strip is an
   overlay. The strip's `_movie` mesh gets Bannon strip art from the
   assembly brick (its native UVs tile ~2.4× horizontally, so the art
   repeats around the barricade like a real LED strip — no remap).
2. **The barricade line was hand-set and off.** 6.2/8.6/−8.5 →
   measured 6.219/8.802/−8.559 (front was 20 cm off). The break/tilt
   trigger remap now uses the measured line.
3. **The fabric apron plane was a guess.** 2.97 → measured 3.03 (the
   LED apron's plane).
4. **The turnbuckle comment was wrong.** The (−2.903, 2.902) anchor is
   the BONE position; the bracket mesh is centred at (−2.683, 2.683)
   and extends inward from the bone.
5. **The ring steps were missing entirely.** No procedural steps existed
   to replace — the engine had no steps at all. The real 2K26 silver
   stairs (`0032_silver_stair_low.mcd`, bf01) are now wired in,
   converted by the weapons lane (same bytes as its `0032-silver-stair`
   weapon GLB, gate PASS).
6. **The ring steps were then misplaced (fixed 2026-11-22).** #312
   placed ONE set at a hand-derived (−1.5, 0, 3.46), front-centre —
   the PropsSet files it claimed were "not extracted" live in bf02
   and were decoded 2026-11-22. The standard pair (28 of 88 sets) is
   TWO steps, one diagonally in each +x-side corner: (+3.044, 0,
   +3.044) yaw 45° and (+3.044, 0, −3.044) yaw 135°, frame-mapped
   from the raw propset values. The old guess was 4.56 m from the
   nearest correct corner. The harness (§13) now checks the brick
   against the PropsSet data itself, so a hand guess can never pass
   again by agreeing with its own copy.

## Branding + colours (Bannon on top of 2K)

**Shows** (PR #214, names + colours verbatim from Book 5): MONDAY NIGHT
NWC (purple #7a3ad0 / green #22ff88), WEDNESDAY NIGHT SLAUGHTERHOUSE
(red #ff2222 / black), FRIDAY NIGHT JPCW (navy #2c3e78 / cyan #33ccff),
SATURDAY NIGHT LEVEL 99 (green #39ff14 / black), SUNDAY NIGHT CORE
UNLOCKED (gold #ffcf33 / black), MONDAY NIGHT IRON (silver #8895a5 /
slate), WEDNESDAY NIGHT VOGUE (gold #d4af37 / black).

**Promotions** (PR #218 arena presets): AWE gold #ffcc33, JPCW cyan,
NWC green, and the rest. A promotion's colours apply when no show is
active (exhibition in that promotion's arena).

**Resolution order** (explicit beats implicit): explicit show
(`setShow`, Universe mode) → explicit promotion (`setPromotion`) →
arena preset → its show (via the show's `arenaKey`) → arena preset's
promotion colours → BANNON default.

**The `_CM` colour slots map to:** Rope_CM → rope braid texture (canvas
braid in the show colour — a tint can't work: the real rope is red, and
multiplying red by green gives mud); Turnbuckle_CM → cover art (show
colour + a rotation-invariant white ring/diamond — NO TEXT, because the
cover's UV orientation is unverified and text could read sideways);
CornerPost_CM → LED-post glow (the bulb material's emissive, set to the
show's tron colour); Apron_CM → apron + LED-apron art (canvas textures
on the real meshes — the apron/cover/rope UVs are all 0..1, so generated
canvases map cleanly with no remap); RingMat_CM → mat tint (a 75% blend
toward the show colour over the real 2K canvas, so the canvas stays
readable).

**The real 2K textures are never hand-edited.** Branding is a canvas
texture swapped onto the real mesh at runtime. `setShow('none')`
restores every real 2K texture, material and colour untouched. The
fabric apron's real 205 Live / SmackDown textures stay available as
variants (pick the fabric apron + `setShow('none')`).

**What switches where:** the Titantron + LED apron screens get the
show's screen art (name lines + slogan); the fabric apron gets the
show's apron art; the barricade strip gets the show brand repeated; the
ropes, covers, mat tint and LED glow take the show's colours. Picking
an arena preset drives it automatically (NWC_2K arena → NWC branding);
Universe mode sets the show explicitly.

## Files

- `tools/ring/BANNON_RING_ASSEMBLY.html` — the assembly brick (table,
  shows, generators, apply, API). Loads AFTER the 2K brick.
- `tools/ring/BANNON_RING_2K.html` — modified: measured constants,
  Full_A/B overlay fix, apron plane 3.03, stairs slot, parts registry,
  exposed constants for the assembly brick + harness.
- `tools/ring/apply_assembly_brick.py` — appends the assembly brick to
  both engine files (verifies order: 2K first, assembly after).
- `tools/ring/replace_brick.py` — replaces a brick's region in both
  engine files (used for the 2K-brick modifications).
- `tools/harness/ring_assembly_truth.cjs` — the truth harness
  (re-measured GLBs vs the table, table vs 2K brick, branding
  completeness, no WWE show names, Full_A/B structure, stairs gate,
  stairs PropsSet source-data check (§13), engine-file regions +
  order, context resolution, shows-copy match, fabric-apron UV band
  re-measured from the source GLB).
- `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` — the
  decoded PropsSet files (88 sets), the source data for the stairs
  placement (§13 re-derives the standard pair from this file).
- `tools/harness/ring_2k_truth.cjs` — updated: measured barricade line
  + apron plane (68 checks).
- `assets/reference/wwe2k26/glb/arena/stairs.glb` (+ `.gate.json`) —
  the real 2K26 silver ring steps.
- `BANNON_v150.html` + `BANNON_v150.src.html` — the 2K brick region
  replaced, the assembly brick appended, byte-identical in both.

## Verification status (honest)

- Harness: `ring_assembly_truth` 322/322 (was 304/304 — the stairs
  PropsSet source-data section §13 adds 14 checks, §7 adds 5, §4
  drops 1 retired derived key), `ring_2k_truth` 68/68. The pre-fix
  files fail the new harness 10/320 — every failure is a stairs
  check — which is the proof the old placement was wrong, not just
  different.
- Blender renders (in the lane workdir, not the repo): the full ring
  assembled per the table, plus a show-branded (NWC) apron/tron —
  look-checked by eye. The branded textures in the renders are drawn
  by the brick's OWN generator functions (run headlessly), not
  hand-made lookalikes.
- **NOT verified in-game.** No v3 deploy + playtest has run for this
  PR yet — the in-game check (pick the NWC arena, see NWC branding;
  ropes/covers/mat in show colours; steps at ringside; Full_A strip
  on the barricade) is owed after the merge, on the v3 deploy.
