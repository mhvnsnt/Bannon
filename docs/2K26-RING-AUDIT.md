# 2K26 Ring Audit — every part checked against the source

Mars's order (2026-11-21 ~18:57): get the ring corrected straight
from the source — posts, turnbuckles, pads, ropes, all of it, done
correctly from the 2K26 source files. This is that audit.

The standard: every part's geometry comes from 2K26's own files
(the converted GLBs, measured — not eyeballed), and every part is
assembled the way 2K26 assembles it (the slot table + parts authored
in ring space; see `docs/2K26-RING-ASSEMBLY.md`). Where 2K26 stores
no data, the value is derived from the real-world thing 2K26 models
and labelled DERIVED, with its cross-checks — never silently guessed.

The harness (`tools/harness/ring_assembly_truth.cjs`, 322 checks)
re-measures the GLBs from disk every run and checks the table
matches; the renders in `~/workspace/bannon-ring-assembly/renders/`
are the visual proof per part. Both must pass before landing.

## Per-part audit

All measurements are the GLB's own authored coordinates in ring
space (arena floor y=0, mat top y=1.067, ring centre at origin).
"Instances" is how many copies the assembly places; "Proof" is the
harness section + the render that shows the part.

| Part | Source file | Measured geometry (m) | Placement | Proof |
|---|---|---|---|---|
| RingMat | `ring_mat.glb` | 5.959 x 0.202 x 5.959, y 0.865..1.067, mat top 1.067 | Identity (1) | Harness §2, `part_mat.png` |
| Apron (fabric) | `apron01.glb` | Panel 5.774 x 1.092 x 0.172, y 0.010..1.102; outward face UV V 0.043..0.726 | 4 sides at plane 3.03 (measured LED plane) | Harness §2 + §12, `part_apron_fabric.png` |
| LED_Apron | `led_apron.glb` | Left panel x -3.10..-2.96, 0.144 x 1.056 x 5.56; screens at x -3.09 | 4 rotations (0/180/±90°) | Harness §2, `part_apron_led.png`, red test |
| CornerPost (classic) | `corner_post.glb` | One post at (-2.943, 1.220, 2.943), 0.246 x 2.490 x 0.246, y -0.025..2.465; top 1.398 above mat | 4 rotations (variant; LED is default) | Harness §2 |
| LED_CornerPost | `led_corner_post.glb` | All four posts, 6.101 x 2.469 x 6.101, y 0..2.469 | Identity (1) | Harness §2, `part_corner.png` |
| Turnbuckle | `turnbuckle.glb` | Bracket; bones at (-2.903, 0, 2.902) + (-2.490, 0, 2.490); mesh centre (-2.683, 0, 2.683) | 4 corners x 3 heights (12) | Harness §2, `part_corner.png` |
| TurnbuckleCover | `turnbuckle_cover.glb` | (-2.432, -0.019, 2.429), 0.249 x 0.231 x 0.253 | 4 corners x 3 heights (12) | Harness §2, `part_corner.png` |
| Rope | `rope.glb` | Span ±2.496 (bones), mesh ±2.516, Ø 0.032, 25 bones | 4 sides x 3 heights (12) | Harness §2, `part_ropes.png` |
| Barricade | `barricade_modern_led.glb` | 12.438 x 1.101 x 17.361, x ±6.219, z -8.559..+8.802 | Identity (1) | Harness §2, `part_barricade.png` |
| BarricadeScreen | `barricade_full_a.glb` | One `_movie` strip, UV U -1.00..1.42 (tiles ~2.4x), V 0..1 | Identity, mounted on the structure (1) | Harness §2, `part_barricade.png` |
| Stairs | `stairs.glb` (0032_silver_stair_low.mcd) | 0.89 x 0.864 x 1.52, tall end local -Z | 2, PropsSet standard pair: (+3.044, 0, +3.044) yaw 45° + (+3.044, 0, -3.044) yaw 135° | Harness §2 + §8 + §13, `part_stairs.png` |
| Floor | `floor.glb` | 70.4 x 0.404 x 115.4, y -0.030..0.374 | Identity (1) | Harness §2, wide renders |
| FloorMattress | `floor_mattress.glb` | 12.1 x 0.057 x 16.778, y -0.046..0.011 | Identity (1) | Harness §2, wide renders |
| Titantron | `titantron.glb` | (0, 3.244, -32.975), 19.544 x 5.954 x 2.152, y 0.267..6.221 | Identity (1) | Harness §2, `part_tron.png` |

Variants share mesh names with their base part, so the branding
swaps cover them: `apron01_sd2024` (mesh `M_apron_01`),
`barricade_full_b` (mesh `_movie_842_Barricade`, same geometry as
Full_A). Verified by reading the GLB mesh lists, not assumed.

Not ring parts (measured, deliberately not placed — see the
assembly doc): fence, curtain, header, walls (stage dressing),
chairs (crowd lane), light fixtures (arena-systems lane).

## Derived values and their cross-checks

Two values are DERIVED — 2K26 stores them nowhere we can read
(arenaInfo has no positions, .arenaprofile has no ring fields, the
part GLBs carry no placement nodes). Each is cross-checked against
the measured parts. (A third used to be derived — the stairs
placement — until the PropsSet files were decoded 2026-11-22; see
item 2, kept here as the record of the correction.)

1. **Rope heights 0.46 / 0.91 / 1.37** (real WWE 18" / 36" / 54").
   The LED corner posts carry no eyelet rings at any height
   (verified in the render — the posts are smooth LED strips), the
   turnbuckle bracket is centred at y=0, and the rope span is
   authored at y=0, so no part encodes a height. Cross-checks: the
   top rope (1.37) sits 2.8 cm below the post top (1.398 above the
   mat) — a real ring's top rope sits just under the post cap; the
   bracket (0.09 tall) fits the 0.45 m rope spacing with no overlap;
   the rope ends (2.496) meet the turnbuckle's inner bone (2.490)
   within 6 mm; the turnbuckle anchor (2.903) sits 4 cm inside the
   post centre (2.943), exactly where a bracket bolts to a post.
2. **Stairs — RETIRED as a derived value (2026-11-22).** The old
   hand guess (-1.5, 0, 3.46, one set, front-centre) is replaced by
   the PropsSet standard pair (prop 32, 28 of 88 sets): (+3.044, 0,
   +3.044) yaw 45° and (+3.044, 0, -3.044) yaw 135°, frame-mapped
   from (+304.4, 0, -304.4) @ -45 and (+304.4, 0, +304.4) @ 225
   (pos=(x,-y,-z)/100, yaw=-yaw — mcd2glb's 180-deg-about-X frame).
   Cross-checks: each tall end points at the ring centre (dot 1.0);
   the tall face sits ~7 cm clear of the apron faces with a ~4 cm
   graze on the corner post's inner corner — 2K's own geometry; the
   top step (0.864) is 20 cm below the mat top (1.067), a real step
   up. Harness §13 re-derives the pair from the decoded PropsSets on
   every run. The old guess was 4.56 m from the nearest correct
   corner, on the wrong side of the ring.
3. **Barricade break/tilt trigger corners (5.869, 8.452).** Gameplay
   positions, not geometry; remapped from the measured barricade
   line (x ±6.219, front z 8.802).

## Findings — what the audit corrected

1. **Fabric apron UV band (new).** The fabric mesh's outward face
   samples only UV V 0.043..0.726 — the top 27% of the texture maps
   to the panel's top edge and inner face, invisible from the crowd.
   A full-canvas design wastes the colour bars there (and the
   wordmark lands near the face's bottom edge). The brick now draws
   a second, BANDED canvas (`APRON_FABRIC_BAND = [105, 368]`, canvas
   rows via flipY) for the fabric apron, with the bars at the band's
   edges and the type scaled to the band; the LED screens keep the
   full canvas (their UVs are remapped planar 0..1). The harness
   re-measures the band from the source GLB every run (§12).
2. **LED apron screens ARE visible (proven).** The `_movie` planes
   sit 1 cm behind the panel's outer face, which raised an
   occlusion question: if the panel hid them, the LED screens would
   never show in-game. A red-material test render
   (`test_led_red.png`) shows the planes solid red from outside —
   the outer face does not occlude them. The earlier white panels in
   the first render pass were unhidden `_caa_scroll` duplicates (a
   render-script bug, fixed by matching base names), not an
   occlusion. No brick change needed.
3. **Full_A/B are screen strips, not barricades.** The Modern_LED
   structure is now always present; Full_A/B mount on it as screens.
   (Found during the assembly work; the brick + harness §7 cover it.)
4. **Barricade line + apron plane measured.** The old hand-set
   constants were up to 20 cm off the GLBs (front z 8.6 vs measured
   8.802). Now measured. (Assembly work.)
5. **Ropes + covers get generated textures, not tints.** The real
   rope is red (a tint can't make it green) and the real cover is a
   black pad (a tint can't lighten it). Generated braid + generated
   art instead; the mat keeps its real canvas under a 75% tint.
   (Assembly work.)

Render-pipeline bugs found and fixed while proving the parts (none
of them were brick bugs — the brick was correct; the renders were
wrong): the rope braid wasn't applied (wrong mesh name in the render
script); the apron text read upside-down in Blender (Blender's glTF
importer flips stored UVs — the render script flips them back; the
game's three.js path was never affected); `_caa_scroll` / `_rope_low`
duplicates stayed visible (exact-name matching missed the `.001`
duplicates); replaced materials kept their normal maps (the render
script now builds fresh materials per mesh, as the brick does).
Four more found in the resume pass (2026-11-22): (1) the
pass-switching `set_visible` UN-HID the proxy meshes — the fabric
pass showed the co-located `M_apron_GI_Bake` (black z-fight noise
over the NWC apron art) and the LED pass showed `_caa_scroll`
(white panels over the LED screens); proxies now stay hidden in
every pass. (2) ropes + turnbuckles were placed 1.067 m too low —
ROPE_Y is above the mat (the brick's ropeGroup sits at y=0 = mat
top) but the render measures from the arena floor; the render now
adds MAT_TOP. (3) the barricade close-up looked over the 1.1 m
barricade at the floor (camera re-levelled) and the corner/ropes
close-ups missed their subjects (re-framed, plus a new
inside-corner shot). (4) the fabric apron text rendered
UPSIDE-DOWN (first misread as a mirror). The mesh UVs were verified
correct and three.js loads the GLB unrotated, so the brick was
never affected; only the render was wrong. Root cause, proven by
UV covariance probes on the raw AND depsgraph-evaluated mesh: NO
UV V flip applies to this mesh in this script - neither the
flip_uv_v() helper nor identical inline code changes its V (it
stays at the imported state, cov(V,Z) -352.5; an inline U flip
DOES apply, so the .y assignment is the broken one, mechanism
unknown). The render uses a vertically-flipped texture instead
(apron_fabric_blender.png); no U flip (isolation renders prove
V-only reads correctly and V+U reads mirrored). Dead ends recorded:
helper + inline V flips (both silent no-ops); a U flip (mirrors
the text); spinning the import 180 deg about Z (text comes out
rotated 180 deg); and the armature's rotation_mode is QUATERNION,
so writing rotation_euler alone is silently ignored (the mode must
be set to XYZ first).

## Render evidence

All in `~/workspace/bannon-ring-assembly/renders/` (NWC-branded,
textured real models throughout):

- `ring_wide_fabric.png`, `ring_wide_led.png` — full ring, both
  apron variants
- `ring_front_fabric.png` — apron + tron + steps from the front
- `part_corner.png` — LED post + rope ends (turnbuckles + pads are on
  the ring side of the post, shown in part_corner_inside)
- `part_corner_inside.png` — turnbuckle + cover stack from inside the ring
- `part_ropes.png` — rope spans + NWC braid
- `part_apron_fabric.png` — fabric apron art (banded canvas)
- `part_apron_led.png` — LED apron screens (full canvas)
- `part_stairs.png` — ring steps at the apron
- `part_barricade.png` — barricade structure (the screen strip itself
  is visible in ring_wide_fabric)
- `part_mat.png` — mat + ropes from above
- `part_tron.png` — titantron screen art
- `test_led_red.png` — the LED screen visibility proof
- `textures/*.png` — the six branded textures, generated by the
  brick's own code in a headless browser

## Honest limits

- **Not verified in-game.** The harness proves the data and the
  renders prove the look; the v3 deploy + play test is still owed
  before anyone can say the ring plays right.
- **Rope heights are derived**, not read from 2K26 (see above).
  If a 2K26 ring-definition file surfaces later, the heights get
  re-checked against it.
- **The classic post variant** is measured and wired (4 rotations)
  but the renders show the LED posts (the default); the classic
  post uses the same corner anchor, verified by measurement.
