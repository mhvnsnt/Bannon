# WAVE 3h — CONVERSION (Lane 6: Matt Bloom → Locomotive)

7 GLBs from the 6 verified Lane 6 mods (Pro Wrestling Mods, free public
files), converted with the CANONICAL converter from PR #221 (+ the wave-3h
BONE-variant fix, below) and the JBOY/YOBJ pipeline from PR #216. Both
gates PASS, posed renders + numeric pose tests PASS, wired as MAIN attires.

## What converted

| Model | Source | Meshes | Verts | Tris | Joints |
|---|---|---|---|---|---|
| locomotive/albert_1999 (DEFAULT) | pudabrown 2K23, Albert 1999 (slot 609) | 20 | 36,007 | 61,277 | 203 |
| locomotive/albert_2000 | pudabrown 2K23, Albert 2000 T&A (slot 609) | 19 | 38,262 | 65,867 | 203 |
| locomotive/tensai_2012 | Breezus 2K24, Tensai '12 (slot 509) | 19 | 35,050 | 61,445 | 211 |
| locomotive/albert_kanetaru | Kanetaru 2K23, Albert (slot 609) | 19 | 35,349 | 60,173 | 203 |
| locomotive/giant_bernard | Grix 2K19, ch36602.pac | 26 | 26,253 | 46,699 | 424 |
| locomotive/prince_albert_2k18 | rahmanrefat16 2K19, ch92602.pac | 27 | 30,955 | 54,172 | 425 |
| locomotive/prince_albert_tna | rahmanrefat16 2K19, ch92604.pac | 29 | 31,296 | 54,665 | 425 |

- **Locomotive = Matt Bloom** (A-Train / Albert / Tensai). Default is
  Albert 1999 — the hunt list's TRUE default (1999–2001 Albert,
  HUNT_LIST.md #23, oldest-is-default). All 7 are MAIN attires.
- **A-Train (2002–2004) has NO mod anywhere** — not hunted, not
  invented. The Albert 2000 T&A attire is the closest coverage.
- **Slot 609 collision:** both Albert .mdl mods use slot 609 (Braun
  Strowman stock slot). They are separate attires in the index and are
  never wired to one slot; the collision is a source-mod fact, not a
  wiring fact.
- **Albert ('03) (1320).json** moveset goes to the moveset lane, not
  the converter (not landed here).

## Gates (all PASS, 0 FAIL)

- **Main gate A0–A4** (PR #222's verify_gate.py + wave-3h A1 fix): all
  4 .mdl GLBs PASS. A2 thigh/chest/shin/face: Albert 67/95/100/98 (all
  three Albert mods — same body), Tensai 61/98/100/95. A3 body/head
  diffs 2.2/2.0 (Albert), 2.1/2.0 (Tensai).
- **A5/A6** (PR #216's check_normals_winding): .mdl 99.59–99.67%
  (worst M_Teeth 195/7898 flipped — the known-good pattern from
  waves 3a/3d/3g); .pac 100.00% on all three. A6 skipped for .mdl
  (JBOY-only per the function's docstring); for .pac, A6 torso-outward
  98.4–99.1% (min 90%).
- **JBOY gate** (adapted from PR #216 for the 3 .pac GLBs): all 3 PASS
  (A1, A5, A6, A2, A3, A4). A2: Bernard thigh/chest/shin/face
  100/95/100/96; Prince Albert 100/shirt-95%-dark/100/99 — the chest
  is a BLACK SHIRT painted on all_color (see below), not a UV flip.
  A3 embedded-vs-DDS diffs 0.0–3.1 on every texture.
- **B1 render sanity**: main gate --render + JBOY gate --render,
  both PASS. Central-band black (max 12%): Albert 1999 2.4%, Albert
  2000 2.9%, Kanetaru 1.9%, Tensai 0.7%, Bernard 1.0%, Prince Albert
  2k18 2.9%, Prince Albert TNA 2.9%.
- **Pose tests** (pose_test.py, bones J_Shoulder_L / J_Hips /
  J_Spine1): all 7 PASS — the rig drives the mesh on every model.
  Albert 1999/2000/Kanetaru: mean_move 0.2345 m, max 0.5206 m,
  12,672/12,725 verts (99.6%) moved >1 cm (identical numbers: the
  test measures M_Body, the shared base body). Tensai: mean 0.3031 m,
  max 0.3108 m, 626/626 (100%). Bernard: mean 0.1518 m, max
  0.2631 m, 3,936/3,936 (100%). Prince Albert (both): mean 0.1520 m,
  max 0.2598 m, 3,936/3,936 (100%).

## Renders (look-checked by eye before this PR)

7 front + 7 posed Cycles renders (768×1024, 32 samples) + 14 pose-test
Workbench pairs. Albert 1999: bald, black goatee, black singlet with
the white logo right-side up, black kneepads + boots. Albert 2000:
black sleeveless shirt, black pants + belt (T&A look). Tensai '12:
red entrance robe with black trim and Japanese text reading correctly
(not flipped), black mask + studded cap, white wrist tape, red/black
boots. Kanetaru: same Albert 1999 look, alternate authoring. Giant
Bernard: tribal chest/arm tattoos, black trunks + silver emblem,
black kneepads + boots, white wrist tape. Prince Albert (both): white
sunglasses (TNA only), black sleeveless shirt, black elbow pads, big
black goatee (painted on head.dds), earrings (visible in the face
close-up), shiny black leather pants, black boots — matches the mod's
Preview1/2. All parts attached, all textured, no grey clay, no
flipped textures. Posed renders show the rigs driving the meshes with
no tearing; the repaired PA posed renders prove the eyes stay in
their sockets and the hands keep their fingers (see fix 9).

Source-faithful quirks (in the mod authors' geometry, NOT conversion
defects — the converter is vertex-lossless, proven by exact vertex
counts on Bernard's gear subs and A5 100%):
- Bernard's kneepads have irregular tears with skin showing through.
  The kneepad textures are solid black (no tears painted, alpha
  opaque) — the tears are holes in Grix's source mesh.
- Prince Albert's knees show skin patches through the pants: the
  0000 leg mesh pokes through the 5607 pants by up to 23 mm at the
  knees (475 4-mm cells, proven by per-cell front-z comparison; the
  pants mesh itself has no holes and its texture has zero skin
  pixels). The mod's pants are tight and the knee caps intersect
  them in the straight-leg bind pose.
- The .mdl models show minor armpit skin bunching under the extreme
  shoulder rotation of the posed render (all four Alberts/Tensai) —
  normal skinning deformation at a 0.6 rad shoulder twist, not a
  detached mesh.

## Fixes in this wave

1. **2K24 .mdl BONE-variant fix (CANONICAL CONVERTER, tools/mcd2glb/mcd.py).**
   The .mdl BONE section comes in TWO layouts, varying by FILE
   (exporting tool), not by game year: 2K23 layout (count at b+12, 32B
   records) and 2K24 layout (count at b+16, 33B records in the .mcd
   record format + 7B trailer). The pre-fix parser read count from
   b+12 only, so 2K24-layout files parsed to 0 bones and exported
   UNRIGGED — Tensai came out with 0 joints. The fix detects the
   layout by size arithmetic (12 + n*32 == size vs
   12 + n*33 <= size) and parses the 33B records locally (is_mdl stays
   True — only the BONE section uses the .mcd format; MBfD/LODs stay
   .mdl). Proven: Tensai base 201 bones + attire 209 bones, 0 missing;
   Albert/Kanetaru unchanged at 203 (no regression). This is the same
   defect class wave 3b hit on Khali's 2K24 .mdl (PR #259 kept the
   old-converter GLB pending BONE-variant detection) — the wave-3b
   lane should re-test Khali against this fix.
2. **Gate A1 hole closed (tools/mcd2glb/verify_gate.py + the #216
   copy).** The old A1 passed a 0-joint GLB ("19 meshes, 0 joints, 0
   problems") — it only checked verts that HAD JOINTS_0/WEIGHTS_0. A1
   now FAILS a GLB with no skeleton (0 joints) and FAILS any unskinned
   mesh (no JOINTS_0/WEIGHTS_0 — the wave-3b Abyss 0/12-skinned hole).
   Negative control: Tensai converted with the pre-fix mcd.py
   (sha d89c0048) → 0 joints, 19/19 meshes unskinned; patched A1
   FAILS it, old A1 PASSED it. All 7 wave-3h GLBs pass the patched A1.
3. **JBOY A2 shirt branch (gate_wave3h_jboy.py, workdir).** Prince
   Albert's chest samples 5% skin because the torso region of
   all_color IS a black sleeveless shirt (proven: PA's chest UVs
   cluster u[0.668,0.879] v[0.097,0.359], IDENTICAL to shirtless
   Bernard's chest cluster, with 95% near-black samples, mean RGB
   8,6,5 — the UVs are not flipped). The gate now passes a chest that
   is consistently dark (shirt) at the same 85% bar. A V-flip would
   move the chest UVs to the skin-toned bottom half, so the shirt
   branch cannot mask a flip; thigh/shin/face still carry the flip
   detection.
4. **Pudabrown restructure.** Both Albert attires under one parent dir
   — split into one mod root per attire (albert99/ + albert2000/)
   before texturing (wave-3g Titus lesson: the texturer's mod-root
   fallback cross-picks textures when two attires share a root).
5. **Hair color + flat colors (texture_glbs.py).** locomotive hair
   near-black (0.04, 0.03, 0.03) — bald + black goatee. Tensai ships
   NO kneepad/wrist/pierce/underwear textures and the Alberts ship no
   wrist texture: flat black kneepads + wrist tape (0.05), silver lip
   ring + chest chain (0.65, 0.65, 0.67), dark underwear (0.08).
   Tensai's boots (Object1) take the attire atlas (attire_color is
   the only unused color texture; boots live in the outfit atlas in
   2K mods without separate shoes). Zero unresolved grey on all 4
   .mdl GLBs.
6. **.pac texture mapping (batch_pac_wave3h.py).** Bernard 001B gear
   has NO texture bindings at all (float params only) — mapped by
   bind-pose bbox (kneepads, shoes, bottoms, wrists). Prince Albert
   0000 has ALL param records stripped (2K18 port) — mapped by
   Bernard analogy (identical sub layout 0–16) + bbox; the goatee IS
   painted on head.dds (verified by eye). PA has NO eyelash.dds —
   the eyelash mesh is flat dark (0.08). Bug fixed in decode_map: a
   NO_DIFFUSE rule whose value is None (flat mouth) was treated as
   "no rule" — now a membership test.
7. **merge derive_meta attire_order (merge_wave3h_models.py).** The 3c
   script reads meta.get('attire_order') but derive_meta never put it
   in the dict (dead code — the tail was always alphabetical). Fixed:
   with 7 attires and 4 slots, Locomotive needs the explicit order
   (1999, 2000, Tensai '12, Bernard in the slots).
8. **JOINTS_1 merge fix (tools/yobj2glb/jboy_merge_part.py).** The
   merge remapped JOINTS_0 by name but copied JOINTS_1 (influences
   5–8) UNCHANGED, and the used-joint scan read JOINTS_0 only. The
   5607 gear part has a 583-joint skeleton; merged into the 425-joint
   body, its JOINTS_1 kept local indices up to 535 — Blender crashed
   on import (IndexError: index 465 out of bounds for axis 0 with
   size 425). Bernard's 001B (421 joints) stayed in range by luck but
   was mis-skinned on influences 5–8. Fixed: used-joint detection
   scans ALL JOINTS_* sets, and ALL JOINTS_* sets remap through the
   same joint_map (weight-0 padding on unmapped joints falls back to
   joint 0, the root — harmless at weight 0 and always in range).
   Gate hole closed with it: A1's range check now covers EVERY
   JOINTS_* set (the old A1 read JOINTS_0 only and PASSED the broken
   PA GLBs — 1,639 + 56 + 116 out-of-range JOINTS_1 entries). The
   patched A1 FAILS the pre-fix GLBs and PASSES the re-merged ones.
9. **Skin repair (tools/yobj2glb/repair_skin.py, NEW).** The 2K18-port
   skin block carries wrong joint references that are INVISIBLE in
   the bind pose and only show in a pose — found by the posed
   renders, proven by numeric LBS replication of the pose:
   - PA's eye meshes weighted 100% to the TOE bones (sub10 → J_Toe_R,
     sub11 → J_Toe_L, decoded through the file's struct_order
     permutation) — floating eyeballs when the head moves.
   - 42 left-hand fingertip verts weighted 81–95% to bone 0
     ('vector', the root), which never moves — they stayed at the
     bind pose while the hand swung 0.47 m, stretching meter-long
     spikes (mesh-ID posed render proved the spikes are sub04).
   - Hand verts weighted to the OPPOSITE side's wrist/thumb bones
     (left hand → J_Wrist_R, right hand → J_ThumbF2_L/F3_L).
   The repair re-weights eyes to J_Eye_L/R and the eye overlay to
   J_Head (Bernard's proven pattern), removes all bone-0 weights,
   and redistributes any dominant (>0.3) non-morph weight whose joint
   sits >0.5 m from the vert. Morph bones are excluded (their IBM
   positions are raw file offsets, not mesh positions, and they move
   with their parent skeleton bone — the pants/feet prove it). Per
   PA variant: 772 eye verts, 220 root-weight verts, 250
   far-dominant verts fixed; Bernard: 0 eye / 0 root, 128
   tongue-weighted hand verts redistributed. Idempotent (second run:
   0/0/0) and byte-identical on re-run. The batch driver runs it as
   step 6 after every merge. Proven by the re-rendered posed renders:
   eyes in sockets, hands intact, no spikes.
10. **gen_model_wiring union + guards (tools/models/).** The
    web-upgrade copy and PR #221's copy had DIVERGED (web-upgrade:
    Grave + JOEMASHUPS-9, no 3c four; #221: 3c four, no Grave/9).
    NEW_CANON is now the UNION (21 keys incl. LOCOMOTIVE), and the
    #221 skip-missing-key guard was added in BOTH places that iterate
    new_keys (1b + the theory-lane 1c late-row insert — 1c crashed
    with KeyError: 'AJ_STYLES' on the first run). The 3c keys skip
    cleanly until PR #221 merges; LOCOMOTIVE's rows land.
11. **verify_gate union (tools/mcd2glb/verify_gate.py).** The
    web-upgrade copy carried A5/A6 + the UV-wrap fix that #222's copy
    lacked, and #222's copy carried my A1 fixes that web-upgrade's
    lacked. The landed file is the union: A5/A6 + wrap + the A1
    0-joint / unskinned / all-JOINTS_* checks.

## Tools landed / not landed

Landed: tools/mcd2glb/{mcd.py (BONE-variant fix — MUST keep this fix
at merge time; PR #221's mcd.py is superseded), texture_glbs.py
(patched: 3g + 3h hair/alias/flat entries), verify_gate.py (UNION:
web-upgrade's A5/A6 + UV-wrap + wave-3h A1 fixes — see fix 11)},
tools/models/{merge_wave3h_models.py,
gen_model_wiring.py (patched in place: NEW_CANON union + skip-missing
guards — NOT overwritten with #221's copy, which would have dropped
Grave + the JOEMASHUPS-9)},
tools/yobj2glb/{batch_pac_wave3h.py, texture_jboy_edge.py,
jboy_merge_part.py (JOINTS_* fix), repair_skin.py (NEW, fix 9)}.
NOT landed (identical to PR #221's / PR #216's / already in the repo,
no new content): mcd2glb.py, dds_load.py, render_fixed.py, the
yobj2glb core (yobj.py, yobj_to_gltf.py) — they come from #221/#216
at merge time. The A5/A6 driver + JBOY gate stay in the workdir (owed
gate merge unifies it).
Bernard's .pac needs Oodle decompression (16 OODL chunks) via the ooz
tool — source in the pac-toolchain workdir, built from the public ooz
repo; the ooz binary is not landed.

## Entrance media

`assets/models/2k26/locomotive/entrance/` (Giant Bernard GFX,
Mil_E_Dangerously 2K24, 89.2 MB total): Apron.bk2 (1.24 MB),
Banner.bk2 (1.32 MB), Barricade.bk2 (3.81 MB),
Stage_ThunderDomeNXT.bk2 (19.29 MB), ent_XXXX_0_0_3.bk2 (57.84 MB),
`Bernard's Theme (Giant Bernard).wem` (5.71 MB). All under 100 MB.
Per PR #201's layout + wave 3g's binary precedent.

## Open items (not this PR)

- typea.dds / typeb.dds (Bernard RAR, 1024×1024 each) are NOT in the
  .pac unpack — unidentified; check against head.dds later.
- The Bernard boot stripe (001B sub6, mapped to shoes by bbox) is
  verified by look-check in the render, not by a binding — noted here.
- Khali re-test against the BONE-variant fix (wave 3b follow-up).
- PA's small cross-side secondary weights (e.g. 0.17 on J_Wrist_R in
  the left hand) were left as-is: sub-visible after the repair (the
  dominant weights are all correct-side now) and redistributing them
  would touch hundreds of verts for no visible gain.
- Converter-level integration of repair_skin.py into yobj_to_gltf.py
  (so future .pac conversions repair inline instead of as a batch
  post-step) is owed to the toolchain owner.
