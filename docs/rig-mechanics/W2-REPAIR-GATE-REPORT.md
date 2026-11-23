# W2 Repair — Gate Report

Lane h3c, 2026-11-23. 13 of the 14 files W2 routed `source-defect` out
of PR #462, repaired and run through the standard W2 pipeline (retarget
vs the male fixed-Cody / female reference + full gates). Base head
09eb8c99. Branch: `muse/universal-rig-w2-repair` vs `muse/web-upgrade`.

**Result: 13/14 pipeline-pass + render look-checked. The 14th file,
referee_aja_smith, is HELD OUT (eye-check fail — see §7).** Nothing in
this report is called "perfected" — that word is Mars's call only.

## Gate set (per file, no exceptions)

- V1–V9 PASS (175 joints = core175; IBMs byte-identical to the reference;
  weights sum to 1; POSITION bytes identical to source — mesh untouched,
  except the Victoria merge, where V4m checks base meshes vs the retargeted
  output and donor meshes vs the female ref; A7 skin-complete; rest
  identity < 1e-5 m; morph targets byte-identical).
- Flip-check CLEAN, pose test PASS (no blades), real 2K26 clip playback
  PASS (Reach-Chop 17926A6CD2694320 f10–80, max frame-to-frame jump
  < 0.5 m on every file; worst file 0.492 m).
- Gate suite PASS: A0 indices, A1 structure, A5 normals/winding ≥99%,
  A7 skin-complete, V4b geometry bytes. A2 UV is informational (same W2
  rule: UVs are byte-identical to source, so A2 cannot be a retarget
  defect).
- A10 PASS on all 13 (0 vector verts); A11(a) PASS on all 13 (weight
  sums 1.0000, worst deviation 6.3e-08); A11(b) PASS on all 13 (all 13
  sources are single-set, so no Torrie-rule exception was needed).
- Bind + posed renders look-checked by eye for every file (EEVEE
  768×1024, same as W2 — proven equivalent for the deformation eye-check).
  Renders in the lane workdir
  (`~/workspace/bannon-working-game/universal-rig/w2-repair/renders/`).

## Per-file repairs and numbers

| File | Ref | Repair | Clip jump | A5 | A10 | A11(a) worst | Render |
|------|-----|--------|-----------|----|-----|--------------|--------|
| finn_balor/finn_balor_demon_20 | male | wrist re-weight (see §1) + secondary vector strip 1,222 verts | 0.492 m | 99.67% | 0 | 6.3e-08 | PASS |
| boogeyman/boogeyman_default | male | vector strip, shoes 1,999 verts (224 vector-only → J_Foot/J_Toe) | 0.329 m | 99.69% | 0 | 5.2e-08 | PASS |
| roman_reigns/wm41_2025 | male | vector strip, shoes 1,947 verts (41 vector-only → J_Foot/J_Toe) | 0.329 m | 99.72% | 0 | 5.2e-08 | PASS |
| iyo_sky/default_attire | female | vector strip, shoes 5,077 verts (3,055 vector-only → J_Knee/J_Foot/J_Toe) | 0.311 m | 99.80% | 0 | 4.8e-08 | PASS |
| pac/pac_26_default | male | vector strip, shoes 3,535 verts (181 vector-only → feet/toes/knees) | 0.329 m | 99.74% | 0 | 4.8e-08 | PASS |
| pac/pac_26_outfit | male | vector strip, shoes 3,535 verts + secondary re-skin 2,061 M_Outfit verts (§2) | 0.329 m | 99.74% | 0 | 4.6e-08 | PASS |
| nia_jax_2019/queen_of_the_ring_2024__bakedfile01 | female | vector strip, shoes 3,189 verts (27 vector-only → feet/toes) | 0.311 m | 99.73% | 0 | 4.8e-08 | PASS |
| referee_charles_robinson/default_attire | male | vector strip, M_hair 7,179 verts (5,650 vector-only → J_Head/H_Neck/H_Trap) | 0.328 m | 99.72% | 0 | 5.2e-08 | PASS |
| test/test_default | male | vector strip, M_Hair 1,334 verts (1,328 vector-only → J_Head mostly) | 0.328 m | 99.78% | 0 | 4.5e-08 | PASS |
| big_e/big_e_outfit | male | defect fixed upstream (§3) + secondary vector strip 2,047 shoe verts | 0.328 m | 99.65% | 0 | 4.5e-08 | PASS |
| bron_breakker/bron_breakker_outfit | male | defect fixed upstream (§3); no secondaries | 0.329 m | 99.74% | 0 | 5.2e-08 | PASS |
| kendal_grey/kendal_grey_outfit | female | re-skin 69,607 M_Outfit verts (§2) | 0.311 m | 99.90% | 0 | 5.2e-08 | PASS |
| referee_aja_smith/default_attire | female | body merge + inflation (§7) — HELD OUT, eye-check fail | 0.311 m | 99.71% | 0 | 4.8e-08 | **HELD OUT** |
| referee_victoria_dericco/default_attire | female | body merge, 8 female-ref donor meshes (§4) | 0.311 m | 99.70% | 0 | 4.8e-08 | PASS |

## §1. Finn Balor Demon 20 — the defect was bigger than the probe

W2's probe found 6 verts on M_R_Wrist_CS weighted 100% to J_MiddleF3_R
(right middle-finger tip), sweeping a 0.581 m/frame arc. Reassigning
just those 6 left the clip at 0.570 m — the remaining jumpers were 7
verts on J_RingF3_R. The full picture: BOTH M_*_Wrist_CS meshes (the
Demon's long red wrist ribbons) carry weight on finger joints across
all five fingers (M_R: 40 Middle + 41 Ring + 35 Thumb + 10 Pinky verts;
M_L: the same pattern, silent in this clip but identical). The repair
(`scripts/repair_finn_wrist.py`) moves ALL finger-joint weight on both
wrist meshes to the same-side J_Wrist: 390 verts / 316.4 mass. Clip
jump 0.581 → 0.492 m. The posed render confirms the ribbons follow the
wrists. H_Hip_OS1 weight (17 verts/side) was LEFT alone: it causes no
jump and may be deliberate drape weighting — do not fix what is not
proven broken. Finn also carried 1,222 marginal vector verts
(kneepads/wrists, below W2's 50% routing bar) — stripped by the
driver's secondary strip (see §5).

## §2. Skin re-skin — nearest-TRIANGLE transfer, not nearest-vertex

Kendal Grey's outfit meshes are skinned to a separate 498-joint unnamed
`bone_NNNN` rig with no core ancestor; the retarget strips all of it
(69,607/218,162 verts lost all weight → V5 + V7-rest fail). PAC's
outfit had the same class at smaller scale (2,061 M_Outfit verts, 497
stripped joints — found during repair, not in the W2 report).
`scripts/skin_transfer.py` re-skins zero-weight verts by nearest donor
TRIANGLE with barycentric interpolation of the corner verts' skin
(the model-gap lesson: nearest-vertex copies weights from 21–29 mm
away at steep gradients while the surface is ~3 mm away).
- Kendal: 69,607 verts, mean donor distance 10.3 mm, max 45.2 mm,
  0 verts > 50 mm (the outfit hugs the body).
- PAC outfit: 2,061 verts, mean 26.5 mm, max 143.6 mm, 246 verts
  > 50 mm (loose gear standoff — the outfit stands off the body;
  the posed render is the arbiter and it passes).
The same tool also does skin INJECTION (append JOINTS_0/WEIGHTS_0
accessors to an unskinned prim) — built for big_e/bron, but the fresh
sources no longer need it (§3). It fixes the `inject_paige_skin.py`
write_glb bug (buffers[0].byteLength was never updated on append).

## §3. Big E + Bron Breakker — defect fixed upstream

Both sources DRIFTED between the W2 report and this lane. Re-measured
at head 09eb8c99: `unskinned_prims []` on both, and both are now
upright (were inverted) — the source re-landing fixed the defect.
Both passed as retarget-only (big_e also needed a secondary vector
strip of 2,047 shoe verts; bron needed nothing). Their W2 defect
verdicts were against the OLD sources.

## §4. Victoria Dericco — body merge (PASS)

Attire-only source (4 meshes: M_Tops, M_Bottoms, M_Shoes, M_Hair —
no body, no head). `scripts/merge_body.py` appends 8 female-ref donor
meshes (M_Body, M_Head, M_EYE, M_Teeth, M_Tongue, M_MouthBag,
M_transB_eyelash, M_Head_Caruncle) with their materials/textures/
images to the retargeted output. The base was retargeted against the
same female ref, so the 175-joint order is identical and donor
JOINTS_0 indices transfer verbatim (asserted). The base's 4 meshes
stay at indices 0–3. Validated with a merge-aware validator
(`scripts/validate_merge.py`: V1/V2/V3/V4m/V5/V6/V7, where V4m checks
base meshes vs the retargeted output and donor meshes vs the female
ref) + a merge-aware gate (`scripts/gate_merge.py`) — the standard
validator/gate index meshes by source position and cannot run on a
file with 8 extra meshes. Victoria's attire has ~18 mm more front
room than Aja's and fits the donor body cleanly with no inflation.

**CAVEAT: the donor head is the female-ref face (Alexa Bliss donor)
and the body texture is her skin — a stand-in until the character's
own head/body sources land. The merge makes the ref COMPLETE and
poseable; it does not make her look like Victoria Dericco.**

## §5. Driver design — secondary repairs

`repair_one.sh` runs fetch (SHA-verified) → measure → retarget →
PRIMARY repair → SECONDARY repairs → v2 → V1–V9 → flip → pose → clip
→ gate → A10/A11. The secondaries fire on ANY file that still needs
them after its primary repair: a vector strip when vector verts remain
(finn 1,222; big_e 2,047) and a reskin-zero when zero-weight verts
remain (pac outfit 2,061). This is what caught the defects W2's
routing bars missed (marginal vector weight, second-defect files).
`retarget_named.py` was NOT modified — all repairs are post-retarget,
same as W2's three strip waves.

## §6. Environment notes for the next lane

- scipy 1.11.4 is binary-incompatible with the user-site numpy 2.5.5
  (`cKDTree` import fails with a dtype-size error). The skin-transfer
  tool runs under `PYTHONNOUSERSITE=1` (system numpy 1.26.4 + scipy
  1.11.4, where cKDTree works).
- One service restart SIGTERM'd the first vector batch mid-file; the
  resumable driver (skip on pipeline-pass result JSON) relaunched
  cleanly with no lost work.
- Disk: the workspace sits at ~144G logical bytes (at the old quota
  mark) — stage/ is cleaned per file; pre-repair backups in
  out_pre_strip/ are kept until push, then deleted.

## §7. Aja Smith — HELD OUT (eye-check fail, not a gate fail)

Same body merge as Victoria (§4), but Aja's attire is ~18 mm tighter
in front, so the donor body punched through it: bust holes (showing
the body texture's painted underwear), a bare midriff, and thigh
tears — all present at BIND, not just posed. Measured protrusion:
bust +9 mm, belly +23 mm at the navel vs the pants' waistband front,
thighs +5–7 mm.

Two inflation passes (model-gap precedent) fixed the radial pokes:
- Pass 1 (`scripts/inflate_aja.py`, normal-direction push) fixed the
  bust but under-pushed the waistband (sized from a legs-only
  measurement that excluded the centre strip) and INVERTED 42 M_Tops
  triangles at the waist ramp. Superseded.
- Pass 2 (`scripts/inflate_aja2.py`, RADIAL push from the pre-inflate
  file): top 18 mm waist / 13 mm bust / 12 mm upper chest, waistband
  22 mm, thighs 10 mm, shin fronts 8 mm — 4,839 verts, POSITION
  min/max recomputed. Result: 0 newly-flipped triangles (M_Tops 0→0,
  M_Bottoms 1→0), worst belly protrusion −3.9 mm. All numeric gates
  PASS with a DOCUMENTED V4m/V4b exception (deliberate geometry edit;
  V4 fails only on the two inflated meshes, per the STEER): V1/V2/V3/
  V5/V6/V7 + flip + pose + clip (0.311 m) + A0/A1/A5 (99.71%)/A7 +
  A10 (0 vector) + A11(a) 1.0.

What remains (normal-ray exposure test, Möller–Trumbore rays from
each body vert along its normal — band-max measurements are too
coarse to see these):
- **Waist coverage gap (the blocker):** 176 waist body verts exposed
  (y 1.11–1.30), gaps up to 39 mm from any garment triangle. The
  top's hem and the pants' waistband overlap in Y globally (1.177 vs
  1.202) but leave a real gap in 3D along the body's surface — the
  belt buckle floats on bare skin. Inflation cannot close a coverage
  gap; this needs a GARMENT-EXTENSION repair (hem down ~3 cm, or
  waistband up).
- **Shin tibia poke:** 89 verts, gaps ≤ 4.9 mm — a targeted push on
  the covering triangles fixes this (easy, once the waist is fixed).
- Small hip slit + knee patch (local pokes, same class).

Guidance for the follow-up lane: start from
`out/referee_aja_smith__default_attire.glb` (the pass-2 inflated
file — do NOT redo the merge or the inflation; the pre-inflate backup
is `out_pre_strip/referee_aja_smith__default_attire.preinflate.glb`).
The cleanest long-term fix is Aja's OWN 2K26 body source (fits her
attire by construction) or a slimmer donor body morphed to her
attire. Evidence: `renders/merged/referee_aja_smith__default_attire_
{bind,posed}.png`, `diag/aja_waist_p2.png`,
`diag/aja_shins_p2.png`.

## Render verdicts

- boogeyman: boots follow feet cleanly, knee flex no spike. PASS.
- big_e: singlet straps fold with torso twist (design, matches bind);
  outfit follows body, no freeze/spike/detachment. PASS.
- bron_breakker: jacket/trunks/kneepads/boots follow the pose cleanly;
  outfit moves with body (no bind-freeze). PASS.
- finn_balor_demon_20: wrist ribbons follow the wrists (no finger-arc
  fling); sash/boots/kneepads clean. PASS.
- iyo_sky: tall boots follow legs (knee/foot/toe fallbacks), coat
  follows torso twist, collar intact. No spike. PASS.
- kendal_grey_outfit: re-skinned outfit tracks the body
  (top/bottoms/sleeves/boots all follow); no collapsed verts, no
  spikes. PASS.
- nia_jax queen: THE spike proof file — left boot spike GONE, both
  boots follow feet under knee flex; bodysuit/hair clean. PASS.
- charles_robinson: THE hair fly-off proof file — hair sits on the
  head, follows it; shirt/pants/shoes clean. PASS.
- roman_reigns wm41: boots follow feet (planted + raised),
  pants/hair/gloves clean. No spike. PASS.
- pac_26_default: boots/kneepads/singlet/tights follow the body;
  towel follows torso. No spike. PASS.
- pac_26_outfit: re-skinned M_Outfit tracks the body (no collapsed
  verts); boots/kneepads clean. Visually identical to default (same
  geometry). PASS.
- test_default: hair sits on head, follows it; pants/boots/wristbands
  clean. No fly-off. PASS.
- victoria_dericco: uniform fits the donor body cleanly at bind and in
  the idle pose — no poke-through, no tears, no spikes. Tiny ~2px skin
  dot at the left knee in the posed render (donor body grazes the pants
  at the knee flex; negligible at game scale). PASS.
- aja_smith: HELD OUT. After two inflation passes the bust, belly and
  thighs are fixed, but a waist coverage gap remains (belt buckle floats
  on a ~2–3 cm bare strip between the top's hem and the pants'
  waistband) plus shin streaks, a hip slit and a knee patch. See §7.
