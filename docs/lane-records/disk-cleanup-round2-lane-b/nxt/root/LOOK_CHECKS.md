# Wave 3i look-checks (posed renders, checked by eye against the source mods)

Posed renders: relaxed stance. MCD models: arms lowered ~45°, elbows bent
~20°, slight spine twist + head turn. YOBJ (2K19) models: arms lowered ~20°
(see the shoulder-seam note below). Finn Demon '20: arms 20° (ribbon
tassels). All renders in `renders/`. Verdicts below are from the renders
as re-rendered with the fixed poser + fixed framing (batch 2 MCD, batch 3
YOBJ, pass-3 batch for the two Joe Brodies), unless noted. **31/31 PASS**
(25 MCD + 6 YOBJ) as of 2026-11-22 ~03:00.

## PASS — MCD (25)

- **big_e_2012** — PASS. NXT 2012 Big E Langston: black singlet with
  rasta-strap shoulders, black shorts with rasta stripes, knee pads, black
  boots, wristbands. NOTE: built on slot 384 (2019 base) but the ATTIRE is
  the NXT '12 look — confirmed by eye, flagged in the PR body.
- **bray_wyatt_2013** — PASS. Debut Bray: straw hat, big beard, floral
  Hawaiian shirt, white pants, snakeskin boots, tattooed arms, black elbow
  sleeve (right arm).
- **bray_wyatt_2016** — PASS. Classic Wyatt Family: grey hat, beard, black
  vest over "LAY WITH THE..." graphic shirt, bird-print pants, snakeskin
  boots, tattoos, black elbow pad + wrist tape.
- **bray_wyatt_2018** — PASS. Woken era: hooded denim vest with patches,
  white dread pieces, tattooed arms, distressed dark pants, tan boots.
  No grey visible — the SubHide/SubDisp meshes are hidden under the hood
  (now textured with body_color via the UV-proven override anyway).
- **bray_wyatt_2023** — PASS. 2023 return: black jacket with grey shoulders,
  graphic tee, black pants with white leg design, black boots, top-knot.
- **bray_wyatt_joe_ffh** — PASS. Firefly Fun House host: brown/tan argyle
  sweater vest, dark pants, orange/black shoes, top-knot, beard.
- **bray_wyatt_joe_ffh_red** — PASS. FFH host, solid red sweater with black
  collar, black pants, polka-dot shoes, top-knot, beard. Distinct from
  the argyle FFH.
- **bray_wyatt_joe_mgs_house** — PASS. House-show Bray: black denim jacket
  over graphic tee, black pants with left knee brace, orange/black shoes,
  dreads, beard, wrist tape.
- **bray_wyatt_joe_promo** — PASS. Promo Bray: full black face mask (eye
  holes) + beard below it, black jacket with photo-print shoulders, black
  pants with knee brace, orange/black shoes.
- **bray_wyatt_joe_2013** — PASS. White half-mask, long hair, beard, brown
  leather apron, tattooed arms, dark pants, orange/black shoes. The
  floating-arm-accessory defect from the stale render is FIXED — the
  orange/black forearm wrap now sits on the right forearm (512-cap fix,
  17/17 skinned).
- **bray_wyatt_joe_2014** — PASS. Straw hat, beard, BLUE floral Hawaiian
  shirt (distinct from the 2013 Breezus pink/blue tropical), black pants,
  orange/black shoes. Arm accessory fixed the same way (17/17 skinned).
- **bray_wyatt_joe_2018** — PASS. Woken Bray, Joe version: hooded denim
  vest with patches, PINK dreads, beard, tattooed arms, distressed black
  pants, orange/black shoes. Distinct from the Breezus 2018 (white
  dreads, different vest). No grey visible.
- **fiend_2k25_port** — PASS. The Fiend (2K25 port, recommended default):
  grey/white weathered grin mask, dark dreads, studded black jacket,
  red/black striped pants, black/red boots. Distinct mask + jacket from
  the Joe Fiends.
- **fiend_joe** — PASS. The Fiend, Joe standalone: grinning mask with
  red/black paint, tattooed chest, black jacket, BLACK pants (not
  striped — this is what sets it apart from the other two Fiends),
  orange/black gloves + flame boots.
- **fiend_joe_2k23** — PASS. The Fiend, Joe 2K23: grinning mask, blonde/
  pink dreads, tattooed neck/chest, black jacket, red/black striped
  pants, boots. The R8 skin fix is verified by eye — the body now
  follows the pose (18/18 skinned; was 9/18 with the body unskinned).
- **finn_balor_demon_20** — PASS (20° arms). Demon Finn '20: red/black/
  white body paint, red trunks, long black/white/red hair pieces,
  headband, red wrist tape, black boots with white teeth design, red
  belt sash draping behind the leg. NOTE: the wrist ribbons are long
  rigid source tassels hanging perpendicular to the forearm — at 45°
  they swing into X shapes, at 80° a horizontal star; at 20° they hang
  nearly straight down from the slightly-lowered arms (verified by eye
  across all three angles). Rendered at 20°; the override is documented
  in render_posed.py.
- **husky_harris_default** — PASS. Nexus Husky: black tank with the big
  yellow N, black trunks, knee pads, eagle boots, wrist tape, tattoos.
  M_Husky is CONFIRMED hair — the long dark shaggy hair + beard read
  correctly, NOT a dark head shell. 19/19 skinned (512-cap fix).
- **luke_harper_bladez_2k24** — PASS. Classic Wyatt Family Harper
  (recommended default): black tank top, blue jeans, black boots, black
  wrist tape, long hair + big beard.
- **luke_harper_zeepybee_2k22** — PASS. Harper in the olive-green hooded
  vest over a tan tank, jeans, black boots, bandana wrist wrap.
  Distinct from the Bladez version.
- **ryback_2013** — PASS. Classic Ryback: "RYBACK / FEED ME MORE" black
  singlet with purple sides, black elbow pads + wrist tape, knee pads,
  black boots. Singlet graphic reads clearly.
- **ryback_2013_jj** — PASS. "Big Guy" split singlet: red left half /
  black right half with skull graphics, "BIG GUY" on the straps. Black
  elbow pads, gloves, knee pads, boots. Distinct from the 2013 Breezus.
- **ryback_2016** — PASS. Bare-chested Ryback: black trunks (red R), red
  belt, red striped elbow pads, red knee pads, black/red lace boots.
- **skip_sheffield_joe_2k23** — PASS. Nexus Skip: black N-shirt (big
  yellow N), black trunks, knee pads, boots, wrist tape. Bald, big
  build — reads as Ryback's NXT persona.
- **trevor_lee_tna18** — PASS. TNA '18 Trevor Lee: bare chest, long hair
  tied up + big beard, black trunks, knee pads, black boots. Clean,
  fully textured.
- **fiend_mallet_default** — PASS (prop, unposed — no armature). The
  Fiend's mallet: white head with red stripes + green spots, red/black
  striped handle, black grip. Fully textured.

## PASS — YOBJ (6)

Rendered at 20° arms (see the shoulder-seam note below) with clavicle
rotation (1/3 shoulder angle, YOBJ only). Brodie Joe renders are the
pass-3 batch (re-rendered 2026-11-22 ~02:35–02:55 after the third skin
repair + the yDefault mesh drop on 40104).

- **brodie_lee_40102** (Joe) — PASS. Black tank top with the white
  triangular eye emblem (front) + "DARK ORDER" eye emblem (back), grey
  pants with black/white side panels, black belt, wrist tape, black
  boots, long hair in a bun + big beard. The hip tears are GONE — the
  side panels run cleanly down both legs front and back, no skin gaps.
  Tiny skin notch at the tank's right shoulder strap is the known 2K19
  shoulder seam (see below), not a tear.
- **brodie_lee_40104** (Joe) — PASS. White hooded Exalted One robe with
  purple/gold panels + gold trim, "THE EXALTED ONE / BRODIE LEE" eye
  emblem on the back, grey pants visible through the robe's front
  opening, black boots. The grey patches are GONE (the yDefault shell
  was dropped from the GLB — see below) and the robe is complete front
  and back. The pants under the robe are intact (pass-3 repair).
- **brodie_grix_40102 / 40104** (Grix) — PASS at 20°. Bare-chested
  Brodie, hairy chest, black trunks, black boots, big blocky beard. NO
  long hair — confirmed: Grix has no hair part YOBJs, so the head has
  short/slicked hair. 40102 and 40104 render IDENTICALLY (same look,
  two slots; 40104's texlib just has more DDS). No shredding, no shelf
  (hair texture hides the seam).
- **skip_sheffield_90902** (Breezus) — PASS at 20°. Bare-chested Skip in
  black trunks with the white "S" bull logo, knee pads, boots, wrist
  tape, right-arm band. The 45° render had the shoulder shelf (see
  below); at 20° the shoulders slope naturally. Tiny black triangle on
  the left chest is in the source (present in the bind render too).
- **skip_sheffield_90904** (Breezus) — PASS at 20°. Nexus N-shirt
  version (black N-shirt over the trunks): the shirt is clean, small
  skin slivers at the collar read naturally. 90902 vs 90904 difference
  CONFIRMED: 90902 = trunks only, 90904 = N-shirt + trunks.

## Defects found + fixed in this pass

### YOBJ stray skin weights (Brodie Joe 40102/40104) — FIXED (3 passes)
The tank + pants carried heavy weights on `m` helper joints that are
descendants of the SHOULDER bones (m006_0302/0300, m009_0200 under
J_Shoulder_L; m017_0002/m018_0101 under J_Shoulder_R) plus stray J_Head
weight on upper-chest tank verts. At rest the IBMs hide it (bind render
clean); any shoulder rotation drags torso/leg clothing toward the arms.
Repair: `repair_yobj_skin.py` transfers those weights to the nearest
anatomical J_ bone by rest world position (from the skin IBMs). 4,099
verts per model in pass 1. Leg-descendant `m` weights, H_ helpers, the
wrist tape (arm gear, 100% arm-m is CORRECT there), the hood's J_Head
weights, and the body skin's small m weights are all untouched.
Pass 2 (222 verts/model) transferred hand/forearm-chain weights
(J_ThumbF3_R 40.7 on pants waist verts — the thumb rips the waist open).

Pass 3 (2026-11-22, the ACTUAL root cause of the remaining hip tears):
the merged GLBs carry EIGHT influences per vertex (JOINTS_0 + JOINTS_1)
and passes 1–2 only processed JOINTS_0. JOINTS_1 carried 44.9
moving-bone weight on 2,100 pants verts (shoulder-descendant m joints
m013/m016/m017/m009, neck helper H_Neck_tw, hair-chain m012/m009_0300,
pinky fingers) and 51.9 on 1,624 tank verts (J_Head 5.4, H_TrapBase_R,
Hair_b77) — all invisible to the earlier audits, which is why the tears
looked IDENTICAL after each repair. Proven by a Blender vertex-group
audit (vert 1316: GLB set 0 says leg bones only, Blender shows an extra
J_PinkyF1_R 0.15) and by measurement: 10 pants verts moved 5–8cm under
a 20° pose, flipping 135/7,395 triangles; the flipped (invisible
single-sided) triangles read as tears with skin showing through. The
pants mesh itself is intact (pants-only render) and the skin sits inside
it (0 verts outside at bind or posed) — the "tears" were flipped
triangles, not holes. Pass 3 processes BOTH sets with a unified rule
(any non-J_ joint under a moving bone, plus J_Head/J_Neck below the
neck, plus the hand chain): 3,920 verts/model. Verified: 0/4,234 pants
verts move >5cm (was 10, max 8.4cm); YOBJ gate 6/6 PASS; pass-3 renders
show intact pants + tank front and back. Originals kept as
`yobj-merged/*.glb.bak` (workdir-only, NOT in the PR).

### 40104 grey robe patches (sub01_yDefault) — FIXED by mesh drop
Light-grey flat rectangular patches on the robe front (waist + lower
robe). Ruled out: the robe texture (extracted — clean white/purple/gold,
no grey) and the pants showing through (robe is front-most). Culprit:
mesh[21] `sub01_yDefault` — an unskinned flat-dark-gray shell spanning
the whole robe region whose front surface (z +0.21) pokes through the
robe (z +0.19). Hide-test render (2026-11-22): hiding it removes the
patches and the robe stays complete. FIX: `drop_mesh.py` removes the
mesh + its scene node from the GLB (indices re-pointed, verified: 27
meshes, 761 nodes, max refs in range). The gate's A4 count drops by one
— covered by INTENTIONAL_REMOVED in `yobj_gate.py` /
`tools/yobj2glb/verify_gate_jboy.py` (follows the INTENTIONAL_FLAT
pattern). YOBJ gate 6/6 PASS after the drop.

### YOBJ shoulder seam shelf (Skip 90902/90904, all YOBJ bodies) — POSE FIX
The 2K19 body is separate torso/arm meshes with a hard seam at the
shoulder. At 45° arms the deltoid caps shear into a flat tan shelf
across the collarbone. Proven by isolation: the slab survived hiding
the torso mesh AND rotating the clavicles (15°); hiding the arm meshes
removes it and exposes the torso's flat shoulder-cap discs. The
deltoid-cap verts are 35% clavicle-weighted + ~50% shoulder-descendant
m-jointed — a step, not a gradient. FIX: YOBJ renders use 20° arms
(the seam barely opens; verified clean on Skip 90902). The clavicle
rotation (1/3 shoulder angle, YOBJ only) is kept in the poser as
anatomically correct. NOTE: this is a static-render visibility issue —
in-game the seam exists in the source data too (same weights); whether
it shows during wrestling animations is for the in-game verification
follow-up. The Grix bodies don't show it at 45° (different .pac
skinning + hair texture breaks up the flat region).

### Demon Finn ribbon tassels — POSE FIX
The wrist ribbons (M_L/R_Wrist_CS) are long rigid source tassels
hanging PERPENDICULAR to the forearm. Tested at 45° (X shapes), 80°
(horizontal star), 20° (hang nearly straight down — kept). Weights are
correct (elbow/wrist chain); the geometry is source-faithful.

### render_posed.py import side effect — FIXED
`render_posed.py` ended with a bare `main()` call AND parsed argv +
`os.makedirs(OUT_DIR)` at module level, so importing `pose_model` from
a diagnostic script ran the batch render on import and created stray
directories named after the diagnostic's argv (e.g. `sub02_yCS_gear/`,
`posed_pos.json/`). Fixed 2026-11-22: `main()` is guarded by
`if __name__ == "__main__"` and argv parsing + makedirs moved inside
`main()` (module level keeps defaults only). The batch entry point is
unchanged (`blender -b --python render_posed.py -- <dir> <out> [names]`).

## Framing note

Batch-1 renders (except big_e + the 2016 test) were small in frame with
empty space below — Blender's glTF importer synthesizes an "Icosphere"
artifact (±1 m) named "Icosphere.001" on 2nd+ imports in one process, and
the old exact-match exclusion missed it. Fixed in render_posed.py (delete
Icosphere* after import + prefix exclusion); batch 2 re-renders everything
except big_e_2012 and bray_wyatt_2016 (already well-framed).
