# Wave 3i: NXT / early-career hunt + convert (Bray, Fiend, Husky, Ryback, Skip, Harper, Brodie, Trevor + Finn Demon + Big E '12)

Mars ordered this wave 2026-11-21 ~13:22: hunt AND convert the NXT and
early-career versions — Husky Harris, Ryback + Skip Sheffield, Bray Wyatt
versions NOT in 2K26 stock, Luke Harper + Brodie Lee, Trevor Lee, plus the
other early-NXT gaps enumerated from the roster + canon lists.

## What landed: 31 models, all textured, all gated, all posed-rendered

- **24 character GLBs from .mcd/.mdl mods** (PR #221 converter + wave-3i fixes)
- **6 character GLBs from 2K19 .pac files** (YOBJ pipeline)
- **1 prop**: The Fiend's mallet
- **Gates: MCD 25/25 PASS, YOBJ 6/6 PASS** (A0–A7 incl. skinning + texture assignment)
- **Posed renders** (front + back) for every model, look-checked by eye —
  relaxed stance, arms lowered, elbows bent. No bind-pose-only proofs.

## Per wrestler

### Bray Wyatt (11 versions — all NOT in 2K26 stock)
2K26 stock audit (PR #234) says every 2K26 Bray/Fiend slot is NOT-LOCATED,
so all 11 are genuine gaps. 2013 debut (Hawaiian shirt, Breezus 2K24),
2016 Wyatt Family (Breezus 2K25, **default**), 2018 Woken (Breezus 2K26),
2023 return (2K22), plus 7 JOEMASHUPS 2K23 pack variants incl. Firefly Fun
House + FFH Red. Gate 11/11, look-checks pass.

### The Fiend (3 versions, separate character as in 2K)
2K25 port (MJey 2K26, **default**, incl. the mallet prop), JOEMASHUPS
standalone 2K23, JOEMASHUPS 2K23. The 2K23 version needed a converter fix
(its base body was unskinned — see below). Gate 3/3, look-checks pass.

### Husky Harris (Bray's Nexus persona)
JOEMASHUPS 2K23. Needed the 512-cap skin fix (all 11 attire meshes were
unskinned) and the M_Husky hair treatment. Gate PASS, look-check pass.

### Ryback (3) + Skip Sheffield (3)
Ryback 2013 (Breezus 2K25, **default**), 2013 alternate (JJ 2K24), 2016.
Skip Sheffield: JOEMASHUPS 2K23 (**default**, Nexus N-shirt) + two Breezus
2K19 .pac versions — 90902 (trunks only) and 90904 (N-shirt + trunks).
Neither is in 2K26 stock at all. Gate 6/6.

### Luke Harper (2) + Brodie Lee (4)
Harper: Bladez 2K24 (**default**) + zeepybee 2K22. Brodie Lee (Harper's
pre-WWE identity): JOEMASHUPS 40102 (**default**, black tank + grey pants)
+ 40104 (white hooded Exalted One robe), Don Grix 40102 + 40104 (bare
chest + black trunks) — all four via the 2K19 YOBJ pipeline. Gate 6/6.
The Joe Brodies needed a skin-weight repair in three passes (their tank +
pants were weighted to shoulder/neck/finger bones and shredded under any
arm rotation — see fix 6 below) and 40104 needed a redundant mesh dropped
(the grey patches on the robe — see fix 7). The Grix pair have NO long
hair (no hair parts in the mod — short/slicked hair + big beard,
confirmed by eye) and render identically to each other (same look, two
slots; both wired, drop one if you want). The Joe Brodies have the long
Wyatt Family hair.

### Trevor Lee (1)
TNA 2018 (gg 2K24). NOT in 2K26, mods only. 400 joints — the v24
BONE-variant fix (it was 0 joints before the fix). Gate PASS.

### Finn Bálor — Demon '20 (new alt attire for FINN_MAC, not a new character)
NeoArmstrong 2K26. The NXT TakeOver 31 Finn mod is a VERIFIED DEAD END:
Mega blocks the download server-side (API error -16 AND megadl EBLOCKED,
both the TakeOver 31 file and the PWM-1001 fallback). Demon '20 covers
the NXT-return era instead. Gate PASS.

### Big E — 2012 NXT (new alt attire for GOLIATH, not a new character)
Big E Langston NXT 2012 (rasta-strap singlet). NOTE: built on slot 384
(the 2019 base model) but the ATTIRE is the NXT '12 look — confirmed by
eye against the render. Gate PASS.

## Verified dead ends (checked, not just missing)

- **Finn Bálor NXT TakeOver 31** (landrajames 2K19, Mega): blocked server-side.
- **Damian Priest NXT**: no free mod exists (PWM 0; only WR3D CAWs + a
  Patreon texture pack). Priest's default is already in Bannon.
- **Ricochet NXT**: no free mod (PWM 0; only a paywalled Patreon mod).
  His 2K19 DLC model IS his NXT look but 2K19 game files aren't in hand.
- **Titus O'Neil NXT 2010**: no mod found (PWM 0).

## Canon names — YOUR call, Mars

None of the 8 new characters (Bray, Fiend, Husky, Ryback, Skip, Harper,
Brodie, Trevor) has a canon mapping yet. They're wired under their real
names as working labels (`status: candidate`). Finn → Finn Mac and
Big E → Goliath use their existing mappings. No names were invented.

## Converter fixes riding in this PR

1. **BONE-variant detection** (`tools/mcd2glb/mcd.py`) — the permanent fix
   flagged in PR #259. `.mdl` files come in 2K22 (count at b+8, 28B recs),
   2K23 (count at b+12, 32B recs), 2K24 (count at b+16, 33B recs), 2K23+X
   (interleaved pseudo-records), and 2K24x variants. The old code read the
   count from b+12 always: 2K22 files OOM'd the converter (4.3B-iteration
   loop), 2K24 files came out with 0 joints. Detection is by exact size
   arithmetic now; unrecognized layouts raise instead of looping.
2. **R8 blend-index skin fallback** — Fiend Joe 2K23's base uses u8 skin
   indices; the fallback only handled u16, so the whole body was unskinned.
3. **Skin-palette cap 512 → 2000** — the JOEMASHUPS 2K23 pack files carry
   535 bones; the old cap silently dropped their entire skin blocks (Bray
   Joe 2013/2014 + Husky: all attire meshes unskinned; the gate still
   passed A7 because the body was skinned — the posed render exposed it
   as a floating arm accessory).
4. **Texture resolutions** (`texture_glbs.py`) — SubHide/SubDisp substitute
   meshes take body_color (proven by UV sampling: identical distribution
   to M_Body on body_color); Finn wrist-CS + Harper wrist plurals aliased
   to the wrist textures; M_Husky is hair (flow/rai hair-shader maps).
5. **Posed renderer** (`render_posed.py`) — mesh-space pivot posing.
   MCD skeletons are Z-mirrored relative to their meshes (proven: the
   .mcd source itself stores skeleton and mesh in opposite vertical
   frames); rotating about the mirrored bone head stretched the arms into
   ribbons. The renderer un-mirrors the pivot and conjugates the rotation
   about the mesh-space joint. Also fixed: Blender's glTF importer
   synthesizes an "Icosphere" artifact that broke batch framing.
   YOBJ-only additions: clavicles rotate with the shoulders (1/3 angle,
   anatomically correct) and YOBJ renders use 20° arms — the 2K19 body
   is separate torso/arm meshes with a hard shoulder seam, and at 45°
   the deltoid caps shear into a flat shelf across the collarbone
   (proven by hiding meshes one at a time). Finn Demon '20 also renders
   at 20° because his wrist ribbons are long rigid tassels that swing
   into X shapes at 45°. Also fixed: the script used to run its batch
   `main()` on import (bare call + module-level argv parsing), which
   created stray directories when diagnostic scripts imported its pose
   function — `main()` is now guarded and argv parsing lives inside it.
6. **YOBJ stray-weight repair** (`repair_yobj_skin.py`, 3 passes) — the
   Joe Brodie tank top + pants carried heavy weights on helper (`m`)
   joints that are children of the SHOULDER bones, plus stray head
   weights on the tank's chest. Invisible at rest (the bind render is
   clean) but any shoulder rotation — in a render or in a match —
   shredded the clothes. Pass 1 moved those weights to the nearest real
   bone by position (4,099 verts per model); pass 2 did the same for
   hand/finger-chain strays (222 verts — pants waist verts were weighted
   to the right thumb). Pass 3 found the REAL root cause of the
   remaining hip tears: the merged GLBs carry EIGHT skin influences per
   vertex (JOINTS_0 + JOINTS_1) and the first two passes only fixed the
   first four — the second set hid 44.9 more moving-bone weight on 2,100
   pants verts (shoulder/neck/hair helpers, pinky fingers). Pass 3
   processes both sets with one rule (3,920 verts per model). Verified
   by measurement: 0 pants verts move more than 5cm under a pose now
   (was 10, up to 8.4cm — those flipped 135 triangles, and the flipped
   triangles read as tears). Leg weights, wrist tape, hood, and body
   skin are untouched. YOBJ gate still 6/6 PASS after the repair.
7. **40104 robe patch fix** (`drop_mesh.py`) — the white robe showed
   light-grey rectangular patches. The robe texture is clean; the
   culprit was an unskinned flat-grey shell mesh (`sub01_yDefault`)
   sitting just in front of the robe. A hide-test render proved the robe
   is complete without it, so the mesh + its node were dropped from the
   GLB (indices re-pointed and verified). The gate's parts count drops
   by one for this model, covered by an INTENTIONAL_REMOVED entry
   (same pattern as the existing intentional-flat list).

## Still owed (not claimed)

- In-game fight verification (the standing owed follow-up). NOTE for that
  pass: the 2K19 shoulder seam (separate torso/arm meshes) exists in the
  source data — the renders dodge it with a 20° arm angle, but whether it
  shows during wrestling animations is for the in-game check.
- Full character treatment for the 8 new characters (numbers, astrology,
  bios, movesets) — the wave-3b characters lane is doing that for its
  wave; not ordered for this one.
- Mars's rulings: canon names for the 8 new characters; whether to keep
  both Grix Brodie attires (they look identical) or drop one.
