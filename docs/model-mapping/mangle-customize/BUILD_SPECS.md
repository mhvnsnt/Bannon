# Build specs — parts that must be MADE (nothing real exists)

Companion to `PARTS_INVENTORY.md`. Every spec here is for a part the
hunt proved does NOT exist pre-made (77 GLBs mesh-scanned, GitHub,
Poly Haven, CAK catalogs, workspace-wide grep). Build to these specs
in Blender 4.0.2; all dimensions are real-world metres (game scale:
1 unit = 1 m, character ~1.9 m tall). Nothing here is a cheap
imitation: each build starts from a real in-hand base mesh or from
real barbed-wire geometry, with PBR materials and game-ready poly
counts.

## §1. Fitting the found barbed wire (adaptation, not a from-scratch build)

The wire itself is FOUND — this is how to wear it.

### 1A. Forearm wrap (Mangle, right forearm — 6–7 coils per the A-pose)
1. Import `barbed_wire_coil_1designtool_only.glb` (coil: 2.19 m long,
   0.57 m diameter, ~10 loops).
2. Scale the coil to the forearm: target coil diameter ≈ 0.11 m
   (forearm Ø ~0.09 m + 0.01 m clearance each side). Uniform scale
   ≈ 0.19× gives Ø 0.11 m and length 0.42 m.
3. Trim to 6–7 loops: in Edit mode, delete loops past the target
   length (~0.25 m of forearm), or scale non-uniformly along the coil
   axis to compress the pitch to ~0.035 m/loop.
4. Orient the coil axis along the forearm bone (wrist→elbow), center
   it on the forearm, rotate so the wire ends tuck under.
5. Parent to the forearm bone (bone-parent, keep transform). The coil
   is rigid — no skinning needed; it rides the forearm as one piece.
6. Material: keep the 1DT `mid grey` rusty steel. If the coil reads
   too clean next to the bloody concept art, add a second material
   slot with a darker rust/blood tint on 1–2 loops (vertex-color mask
   or material slot by loop).
7. Poly budget: coil is 1,616 tris — negligible. Keep full detail.

### 1B. Boot wrap (Cactus alternate, left boot — ~5 coils)
Same procedure, target coil diameter ≈ 0.13 m (boot shaft Ø ~0.11 m),
5 loops, ~0.20 m tall, parented to the shin/foot bone.

### 1C. Chest cross / body wrap (if the customize lane adds it)
Use `barbed_wire_strands_grab3d.glb` (CC0, best barb detail):
1. Import, delete 3 of the 4 strands (keep one 5 m strand).
2. Create a Bézier curve tracing the wrap path around the torso
   (diagonal cross, 2 passes). Set curve resolution so the strand
   follows smoothly (64+ points).
3. Add a Curve modifier to the strand mesh, target the curve; adjust
   strand length (delete end verts) so the ends meet under the arm.
4. Apply the modifier, parent to the spine/chest bone.
5. The strand's 2K PBR textures survive the modifier (UVs are per-vertex).

### 1D. From-scratch barbed wire (ONLY if the found parts are ever lost)
Reference dimensions from the real thing (Grab3D measured):
- Two twisted wires, 2.5 mm Ø each, twist pitch ~0.10 m.
- 4-point barb every 0.125 m: two crossed 25 mm wire stubs twisted
  around the strand, points sharpened (cone, 4-sided, 3 mm base).
- Build: helix curve (radius 3 mm, pitch 0.10 m) + Screw modifier on
  a 4-vertex circle for each wire; barb = 2 crossed tapered cylinders
  + 4 cones, instanced with an Array modifier (count = length/0.125)
  along the strand, then a Curve modifier to lay the strand on any
  path. Material: galvanized steel (Principled, metallic 0.9,
  roughness 0.45, base color #8a8d90) with a rust roughness map.
- Target: ≤ 800 tris per metre of strand (barbs 4-sided, wires
  6-sided). Bake a normal map from a high-poly twist if close-ups
  need it.

## §2. Spiked wristbands (Cactus alternate, both wrists)
Base: `wristband_cactus_base.glb` (`M_L_Wrist`, plain white ribbed band).

1. Retexture the band: black leather — Principled BSDF, base color
   #141414, roughness 0.55, clearcoat 0.3 (worn leather sheen).
   Keep the ribbed geometry (reads as stitched leather at this scale).
   Mirror for the right wrist (mirror X, keep the same mesh).
2. Spikes (per wristband): cone, 8-sided radial, base radius 6 mm,
   height 18 mm, tip slightly rounded (bevel 1 segment, 1 mm).
   Material: polished steel — metallic 1.0, roughness 0.25, base
   color #c8c8cc.
3. Placement: 2 staggered rows around the band — outer row 8 spikes,
   inner row 8 spikes offset half a step; spike axis = band surface
   normal (pointing outward). Total 16 spikes/wrist, 32 total.
   Use a radial Array + instancing (collection instance) so all
   spikes share one mesh datablock.
4. Base plate (optional, matches the concept art's studded look):
   add a 2 mm thick, 12 mm wide steel band ring under the spike rows
   (torus segment, metallic 1.0, roughness 0.35).
5. Poly budget: 16 spikes × 8-sided cone (~32 tris) ≈ 512 tris/wrist.
   Parent each band to its wrist bone (bone-parent, keep transform).
6. Reference check: compare against the Cactus alternate A-pose —
   spikes are conical, ~2 cm tall, silver, on a wide black leather
   band covering the wrist and lower forearm.

## §3. Link wallet chains (Cactus alternate, both hips)
Fallback in hand: `chain_jeff_hardy.glb` is a BALL chain with a
pendant — wrong type. Build the link chain:

1. Link: torus, major radius 12 mm, minor radius 3 mm, 12 major
   segments × 6 minor segments (~144 tris/link).
2. Chain run: Bézier curve from the belt loop (front hip) down to
   the cargo-pocket ring, sagging ~0.12 m at mid-span (catenary
   shape). Length ≈ 0.45 m per side.
3. Instance links along the curve (Array + Curve modifiers, or
   Geometry Nodes: Instance on Points with alternating 90° rotation
   per link — the industry-standard approach). Link spacing = 18 mm
   (links interlock: each link passes through the previous one).
   ≈ 25 links per side, 50 total.
4. Material: steel — metallic 1.0, roughness 0.35, base color #b8b8bc.
   Slight roughness variation per link (Object Info random → roughness
   ±0.1) so it doesn't read as plastic.
5. Attachment: small keyring torus (major r 15 mm, minor r 3 mm) at
   each end — one through the belt loop, one through the pocket ring.
6. Poly budget: 50 links × 144 tris ≈ 7,200 tris total. Acceptable;
   drop to 8×4-segment tori (~64 tris/link) if the phone build needs it.
7. Parent the curve + links to the hips bone (rigid — chains hang,
   they don't need cloth sim for the customize pass; cloth comes
   later with the physics lane if wanted).

## §5. Leather mask (ONLY if the Mankind base arrives mask-less)
Expected: the Mankind base (char 246) carries the mask. If not:

1. Start from `mask_abyss_fallback.glb` (`M_Mask` + `M_Mask2`).
2. Reshape: the Abyss mask is the right full-face form. Narrow the
   jaw 5%, raise the brow line to match Mankind's higher forehead
   strap. Keep the eye holes; widen the mouth opening slightly and
   REMOVE the red grille (`M_Mask2`) — Mankind's mouth is stitched
   leather, not a grille.
3. Stitched mouth: add a stitched seam across the mouth — a row of
   8–10 small X stitches: each X = 2 crossed thin boxes (2 mm × 12 mm
   × 1 mm), dark thread color #2a2018, slightly raised off the
   surface. Plus a horizontal seam line (thin torus arc) above the
   mouth. Total ~40 small meshes — merge into one object.
4. Straps: the Abyss mask already has side straps. Add the forehead
   strap + top strap from the concept art: 2 straps, 25 mm wide,
   3 mm thick, following the head curvature (shrinkwrap onto the head
   mesh, offset 4 mm), with 3 rivets each (flattened spheres r 4 mm,
   steel).
5. Material: brown leather — Principled, base color #5a3a26,
   roughness 0.7, with a leather grain normal map (reuse the jacket's
   leather normal if available, or a procedural noise bump at 2 mm
   scale). Darken around the eye holes (AO bake or vertex paint).
6. Parent to the head bone. Poly budget: mask 5,003 tris + stitches
   ~800 tris — fine.

## §6a. Studded leather vest (Cactus alternate)
Base: `jacket_cactus_nowayout.glb` (`M_Jacket` — sleeveless flannel
vest, right topology: front opening, collar, chest pockets).

1. Retexture: black leather — Principled, base color #17171a,
   roughness 0.5, clearcoat 0.4, clearcoat roughness 0.3. Keep the
   existing UVs; replace the flannel albedo with leather (solid
   color + procedural grain bump). Keep the pocket flaps and buttons
   (recolor buttons to gunmetal).
2. Studs: flattened UV spheres, radius 5 mm, scale Z 0.4 (dome
   studs), steel (metallic 1.0, roughness 0.3). Placement:
   - Lapels: 2 rows × 6 studs following each lapel edge (~24).
   - Shoulder epaulettes: 4 studs each (8).
   - Pocket flaps: 3 studs each (6).
   - Back yoke: 1 row × 10 (10).
   - Total ≈ 48 studs, instanced from one mesh datablock.
   Place by shrinkwrapping a stud-layout mesh onto the jacket, or
   hand-place with snapping (face + align to normal).
3. Buckle straps (concept art has 2 front buckle straps): 2 straps,
   30 mm wide, across the lower front, with a rectangular buckle
   frame (torus scaled square, 8 mm tube) each. Black leather +
   gunmetal buckle.
4. Zip: the concept art shows a front zip under the vest opening —
   add a zip strip (thin box, 15 mm wide, gunmetal teeth via a
   normal/texture strip, or 20 tiny boxes as teeth if close-ups need it).
5. Poly budget: jacket 7,571 tris + studs (48 × ~48 tris ≈ 2,300) +
   straps/buckles ~500 ≈ 10,400 tris. Fine.
6. Fit check: the jacket is already fitted to the Cactus body — the
   customize lane re-parents it to the Jack Slade rig; no rescale
   needed (same base model).

## §6b. Torn suit (Mangle)
Expected: the Mankind base (char 246) carries the torn suit + shirt
+ tie. If the base arrives clean, build the tears:

1. Tears are TEXTURE + GEOMETRY together (industry standard):
   - Texture: paint tear alpha into the suit's albedo/alpha maps —
     jagged holes at the left elbow, right shoulder, and hem
     (matching the Mangle A-pose), with frayed edges (noise-displaced
     alpha edge, 3–5 mm fray zone) and grime gradients (dark
     brown-grey, multiply 0.6) around each tear.
   - Geometry: add fray strips — 8–12 thin tapered planes (2–4 mm
     wide, 20–40 mm long) hanging from each major tear edge,
     cloth-dark material, slight random curl (bend 10–20°). These
     read as torn threads at game distance.
2. Shirt: same treatment on the white shirt (blood/grime decals as
   texture — dark red-brown blotches, multiply blend, 30–50%
   opacity) + a torn hem (alpha + 6 fray strips).
3. Tie: loosen — rotate the tie 15° off-center, add a kink (bend the
   tie mesh mid-length 20°), fray the tip.
4. Material: suit — charcoal wool, roughness 0.85, base #232326;
   shirt — off-white #e8e4da, roughness 0.9. Grime via a shared
   dirt overlay texture (multiply).
5. Poly budget: fray strips ~12 × 8 tris ≈ 100 tris. Negligible.
6. Do NOT cut holes in the suit mesh itself (breaks skinning) —
   alpha-masked texture + fray strips is the standard approach.
