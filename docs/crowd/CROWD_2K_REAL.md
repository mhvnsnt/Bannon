# CROWD 2K-REAL — the real 2K26 Audience bodies in Bannon

**Status:** v1.3.0 brick (crowd-upgrade lane, 2026-11-22) — **ALL 14
bodies in hand, textured + faced, and `2k-real` is the DEFAULT crowd.**
SUPERSEDES PR #177 — do not merge both; this brick carries #177's crowd
system verbatim plus the real-model fan factory. v1.2.0 (PR #266) shipped
the factory as an opt-in preview with 1 body (C_00); v1.3.0 lands the
other 13 bodies + all 32 head variants and flips the default.

## What this is

PR #177 put procedural humanoid fans on a 2K-measured bowl layout. Mars's
order (2026-11-21 ~06:49, re-affirmed 2026-11-22 ~05:47): the crowd must
come straight from the WWE 2K games — procedural fans move to the back as
a legacy option. This brick loads the actual 2K26 Audience body GLBs and
seats them on #177's bowl, with per-fan assignment from the decoded
`Crowd00.jsfb` crowd definition (weights, heights, LOD thresholds).

**Honest state: all 14 bodies are in hand, 32 head variants.** The
other 13 bodies were recovered from 2K26 `bakedfile01.cak` (FitGirl
fg-01, targeted single-CAK re-extract — the same proven route the
crowd-faces lane used for the head textures). Every body is textured
(real `_b0_color` body map) + faced (real `_h?_color` + `_h?_nrm`).
The default is `2k-real`; `2k` (procedural fans on the 2K layout) is
the legacy option, `kaykit` the fantasy opt-in. Missing bodies are
NEVER silently replaced by procedural fans in `2k-real` mode — there
are no missing bodies left.

## Modes

| Mode | Fans | Default? |
|---|---|---|
| `2k-real` | REAL 2K26 Audience bodies — all 14, 32 head variants | YES (default) |
| `2k` | #177 procedural humanoids on the 2K bowl layout | legacy opt-in |
| `kaykit` | KayKit fantasy front row | opt-in |

Mode wiring is #177's, untouched: `window.BANNON_CROWD_MODE`,
localStorage `bannon_crowd_mode`, the crowd picker, the PR #171 hook
(`BANNON_2K_CROWD.init`), the kill switch (`setEnabled(false)` restores
the old crowd). v1.3.0 flips the default: `normalizeMode` falls back to
`2k-real`, `readMode` falls back to `2k-real`, `applyArena` defaults to
`2k-real`, and the playability API accepts `2k-real`. A stored explicit
choice (`2k` / `kaykit` in localStorage) is still honoured — only the
fresh/unstored default changed.

## What is in hand (verified)

### All 14 bodies — 32 GLBs

- Source: `bakedfile01.cak` (FitGirl fg-01, targeted single-CAK
  re-extract 2026-11-22, 70/70 files OK) — every body's `.mcd` +
  `.mtls` + `textureRefs.jsfb` + `_b0_color` + `_b0_nrm`. Sources land
  under `assets/reference/wwe2k26/audience/bodies/` (CAK tree mirrored).
- Converted: `assets/reference/wwe2k26/glb/audience/` — 32 GLBs, one
  per head variant: children `C_0?_textured.glb` (h0 only), women
  `F_0?_textured.glb` + `F_0?_h1_textured.glb`, men
  `M_0?_textured.glb` + `M_0?_h1_textured.glb` + `M_0?_h2_textured.glb`
  (C_00's GLB shipped in PR #283, unchanged). Each GLB: 2 meshes
  (`C0_<PRE>_b0` body + `C0_<PRE>_<hv>` head), ~2,100 verts, ~3,100
  tris, 101-bone skeleton incl. facial rig + fingers, 0 animations.
  LOD0 only (the .mcd carries 6 LOD levels — the lower LODs are a
  converter-flag away, not yet exported).
- **Head variants are separate head MESHES, not just textures.**
  Each `.mcd` carries all its heads (men: b0 + h0 + h1 + h2; women:
  b0 + h0 + h1; children: b0 + h0). Per-variant GLBs are converted
  with `mcd2glb.py --lod0 --keep C0_<PRE>_b0,C0_<PRE>_<hv>` (the
  `--keep` flag is a crowd-lane addition to the workdir converter
  copy) so each GLB holds the body + ONE head mesh. The factory's
  head detection matches `/_h[012]/` (v1.2.0 matched `_h0` only).
- **Registry weights are SPLIT across variants** so the class mix
  stays ~52/38/10: men 7.0/3 per variant, women 9.0/2, children 3.3.
  The weights still sum to 94.9 (decoded Crowd00). Each variant entry
  carries `base` (its base body); `presentBaseCount()` counts distinct
  bases (14) for the status line.
- Textures: every GLB embeds 3 PNGs — body `_b0_color` (BC1
  1024×1024, the body's own default outfit), head `_h?_color` (BC1
  512×512) + `_h?_nrm` (BC7 512×512, texconv-decoded, Z reconstructed
  from X/Y with B discarded, G flipped for glTF). Applied with
  `tools/crowd/texture_crowd_body.py` (generalizes #266's
  `texture_glb.py` + #283's `apply_head_texture.py`). The `.mcd`
  COLOR_0 channel is a region-ID tint, NOT colour — it is stripped.
  Exception: C_00 keeps its shipped GLB, whose body map is the RAW
  variant from the 2K25 shirt pack (PR #266's source — the base 2K26
  `_b0` was not in hand then); the other 13 wear their base 2K26
  outfits. Show-variant shirts (Modern_RAW1 etc.) are a follow-up.

### C_00 — the first body (PR #266 + #283)

- Source: `bakedfile01.cak`, `Audience/Child_00/C_00.mcd` + `C_00.mtls`
  (the only body in a downloaded CAK region).
- Converted: `assets/reference/wwe2k26/glb/audience/C_00_textured.glb`
  (410,428 B) — 2 meshes (`C0_C_00_b0` body, `C0_C_00_h0` head), 2,074
  verts, 3,079 tris, 101-bone skeleton incl. facial rig + fingers,
  0 animations. LOD0 only (the .mcd carries 6 LOD levels, C0/L0–L4 —
  the lower LODs are a converter-flag away, not yet exported).
- `.mcd` gate (fixed section-aware `_parse_lods`, PR #213): all 12
  models indexed, index counts 4572/4665/2694/2046/1554/924/834/396/
  318/180/192/102, every max index < its vertex count.
- Textures: the body mesh carries the real `c_00_b0_color` map (RAW
  variant, 2K25 shirt pack — the name matches the 2K26 `.mtls` slot
  exactly; 1024×1024 DXT1 decoded to embedded PNG). The converter
  collapsed both meshes onto one `2k26_default` material, so the
  material split was redone (`tools/crowd/texture_glb.py`): body
  material `c_00_b0` (textured) + head material `c_00_h0` (textured —
  real 2K26 face, see "Head is TEXTURED" below).
  The `.mcd` COLOR_0 channel is a region-ID tint (orange shirt / green
  arms / blue pants / pink feet), NOT colour — it is stripped, or it
  would corrupt the texture.
- **Head is TEXTURED** (2026-11-21, crowd-faces lane — Mars's order
  after the flat-headed seated render). The real `c_00_h0_color` face
  (BC1 512x512, a young boy — dark curly hair, eyes/nose/mouth, ears,
  neck, eye/teeth cards) + `c_00_h0_nrm` normal map were extracted
  from 2K26 `bakedfile01.cak` (FitGirl fg-01, targeted single-CAK
  re-extract, 64/64 files OK) and applied with
  `tools/crowd/apply_head_texture.py`. Geometry/skin/nodes untouched.
  All 64 head textures for the 14 bodies now live in
  `assets/reference/wwe2k26/audience/heads/` — and as of v1.3.0 they
  are ALL applied (32 variants across the 14 bodies). The older
  renders below still show the flat head (they are the v1 evidence);
  the v1.3.0 renders at the end of the list show every face.
- **Crowd `_nrm` is BC7, not BC5** (proven 2026-11-21 — this tripped
  the lane once): the ring lane's BC5 proof is for ring normals only.
  Crowd head normals decode as pure noise under BC1/BC3/BC5; texconv
  (DirectXTex) with a BC7 header gives a coherent face normal map on
  all 32 files. The first render with a BC5-decoded normal map
  speckled the whole head — that was the wrong codec, not a bad file.
  Decode path: `tools/crowd/dds_wrap.py` (DX10 BC7 header) + texconv
  `-f R8G8B8A8_UNORM -ft png`, G flipped for glTF on embed. The BC7
  stores X in R, Y in G, and a non-normal scalar in B — Z is
  reconstructed from X/Y and B discarded (using B as Z blacks out
  the face; measured B ~110 where a real Z would be ~255).

### Renders (Blender Cycles, 768×1024)

- `docs/crowd/evidence/C_00_textured_front.png` — look-check PASS:
  "STREET TRASH" reads correctly (not mirrored), shirt/pants/skin/shoes
  on the right regions, head flat skin-tone, no triangle soup.
- `docs/crowd/evidence/C_00_textured_back.png` — look-check PASS: plain
  black shirt back, correct regions, flat head.
- `docs/crowd/evidence/C_00_seated_front.png` +
  `C_00_seated_side.png` — SEAT_POSE v1 look-check PASS (see below):
  thighs horizontal, shins vertical, arms hanging, slight lean.
- `docs/crowd/evidence/C_00_textured_v2_front.png` — the same bind
  pose re-rendered from the FIXED-skeleton GLB: near-identical to the
  v1 front render (mesh bytes unchanged by the skeleton fix — only
  node rotations + IBMs changed).
- `docs/crowd/evidence/C_00_head_closeup.png` — head close-up of the
  re-textured GLB: the real 2K26 face reads (eyes, nose, mouth, hair).
- `docs/crowd/evidence/C_00_head_front.png` — full-body front of the
  re-textured GLB: face + shirt + body all real 2K26 textures.
- `docs/crowd/evidence/C_00_head_seated_front.png` +
  `C_00_head_seated_side.png` — SEAT_POSE v1 with the face: the fan
  reads as a real person sitting in the crowd, not a mannequin.
- v1.3.0 (crowd-upgrade lane): every body faced + seated in the real
  `arena_chair`, front view (Blender Cycles, 768×1024, placement math
  verbatim from the chair-render lane — 0.39 m seat, hip at
  seat + 0.145×scale; men at 1.75 m, women 1.675 m, children 1.20 m):
  `docs/crowd/evidence/<PRE>_seated_front.png` for all 14 h0 bodies,
  plus `M_00_h1_seated_front.png` + `F_00_h1_seated_front.png`
  (variant spot-checks — the h1 head meshes map correctly) and
  `group_all14_seated_front.png` (all 14 in a row of chairs, 1600×900).
  All eye-checked PASS: faces read, bodies sit ON the seats, adults'
  feet reach the floor, children's dangle (~0.12 m — anatomically
  correct for a 1.20 m child in a 0.39 m chair). Known v1-pose
  artifact, NOT a conversion defect: F_03 wears a dress, and under
  the static SEAT_POSE the dress front (weighted to the pelvis, no
  cloth sim) hangs vertically between the horizontal thighs instead
  of following the legs. The model, skin, and textures are all
  correct — the drape is what the v1 static pose does to a dress.
  The real `crowd.clips` (v2) will pose it properly; until then the
  render is honest evidence of what the game shows.

### The decoded crowd system (from `Crowd00.jsfb`)

- 14 bodies, spawn weights men 7.0 / women 9.0 / children 3.3
  (~52% / ~38% / ~10%). Heights uniform in [min,max] cm (men 165–185,
  women 155–180, children 110–130); `.mcd` bodies are stored ~2.016 m
  tall and scaled down in-game (scale = height / 2.016).
- LOD thresholds (52, 40, 28, 16, 4) m: LOD0 <4 m … LOD5 >52 m.
- The brick implements all of it (`BODY_REGISTRY`, `assignBody`,
  `lodForDistance`) over PRESENT bodies only — when a body lands, flip
  its registry status to `present` and it joins the mix with no other
  code change.

### Seating pose v1 (rig transforms, not a procedural model)

The `.mcd` bind pose is a standing T-pose; the game seats fans via the
`crowd.clips` animations (not in hand). v1 poses fans seated via rig
transforms: `SEAT_POSE` in the brick is a WORLD-space rotation spec
(thighs −85° about X, knees +80°, feet +5°, shoulders ∓80° about Z,
elbows −15°, spine +4/+4/+2°, head +5°), applied as local deltas
computed from each bone's rest orientation. The pose is verified in
Blender with the same numbers (renders above): thighs horizontal,
shins vertical, arms hanging, slight forward lean. Joint positions
measured on the fixed GLB confirm it numerically (knee forward at
hip height, ankle directly below the knee, elbow hanging at the hip).

Seat height is MEASURED, not estimated: `HIP_ABOVE_SEAT_M = 0.145`
(model units, multiplied by the per-fan scale at placement) — hip
joint y=1.087, lowest J_Hips-dominant (pelvis) vertex y=0.9426, so
hip-to-buttocks = 0.1445 m on the fixed C_00 GLB. The seating pose
does not move the pelvis, so the bind-pose distance is the seated
distance. (An earlier Blender bbox read of the posed mesh was
polluted by the scene's default cube and is NOT the source of this
number; the measurement is from the GLB directly.)

The posed skeleton is baked to STATIC geometry once per body (CPU
skinning bake — `bakeSkinnedMesh`), then instanced like #177's parts
(2 draw calls per body: body + head). Skinned meshes cannot be
InstancedMeshes; baking keeps the fan count up. The per-frame bob
reuses #177's instance-matrix trick; arms are not articulated in v1
(the bake is static). v2 wires the real `crowd.clips` + CrowdAI when
the clips are extracted.

Real-mode fan caps are lower than procedural (medium 1500 vs 3000,
high 3000 vs 9000) because only LOD0 exists (~2,100 tris/body).
The caps rise when lower LODs land.

## CONVERTER BUG FOUND + FIXED (report to the converter lane)

While verifying the seating pose, this lane proved the 2K26 converter
(`mcd2glb.py`) composes bone Euler angles in the WRONG ORDER — and that
**every converted 2K26 GLB has a scrambled skeleton**.

- The `.mcd` euler is EXTRINSIC XYZ (= intrinsic ZYX, R = Rz·Ry·Rx).
  The converter assumed intrinsic XYZ (R = Rx·Ry·Rz).
- Proof on C_00 (joint world positions computed from the GLB node
  chain): with XYZ, J_Head sits at y=0.40, J_Foot at y=2.07, shoulders
  at hip height — spine below the hips, knees above the hips. With
  ZYX: head y=1.78, hips y=1.09, knee y=0.58, foot y=0.10, shoulder
  y=1.55 — fully anatomical.
- Why it hid: the converter's own docstring says the order "only
  matters for future animation retargeting" because the inverse bind
  matrices are computed with the same convention — so the BIND pose
  renders perfectly either way. But ANY bone rotation (posing, clip
  retargeting) deforms around wrong pivots. This plausibly contributes
  to the animation proofs reading 10–20% correct — the converter lane
  should check.
- Fix (one line in `euler_xyz_to_quat`: compose q = qz·qy·qx) is in
  this lane's workdir copy
  (`~/workspace/bannon-2k-arena-program/crowd/work/mcd2glb.py`) and
  the shipped C_00 GLB was re-converted with it (mesh bytes
  byte-identical to the old GLB — only 71 node rotations + IBMs
  changed; IBM·restWorld = I exact over all 101 joints).
- **The canonical converter in the repo still has the bug.** The fix
  must land there (Mars's permanent-fix rule) — this PR does NOT touch
  the canonical converter; the fix is reported to the parent with this
  proof. The harness carries a skeleton-anatomy regression gate
  (spine UP, legs DOWN) so the bug can never silently return.

## What is still procedural, and why

- The DEFAULT crowd is now real (`2k-real`). The procedural crowd
  (`2k` mode, #177's humanoids) is the legacy option — kept, never
  the default, never substituted for a real fan in `2k-real` mode.
- `2k-real` mode has NO props (no signs, phones, foam hands, cameras).
  Why: all 8 prop models are missing (see below) — and a procedural
  sign on a real fan would pass procedural off as 2K. #177's procedural
  signs/phones are NOT reused in real mode.
- `2k-real` fans do not wave/cheer with their arms (static bake). The
  bob/wave/heat system still works (whole-fan bounce). Arm animation
  needs the real `crowd.clips` (v2).
- Shirt variety in `2k-real` is 14 base outfits (one per body) +
  C_00's RAW shirt. The other 17 C_00 shirt variants in hand (other
  packs/shows) and the 2K26 show variants (Modern_RAW1 etc., 2048×2048
  in bf01) are a texture-swap away (v2); per-show variants need the
  `AudienceTextureParameters` decode.

## Exact missing sources

**The 13 bodies are NO LONGER missing** (v1.3.0, 2026-11-22):
recovered from `bakedfile01.cak` via the targeted single-CAK
re-extract and landed under
`assets/reference/wwe2k26/audience/bodies/`. Remaining regional
variants (`_jap` / `_mex` and `Man_00_hell` — 21 more body files in
the CAK) are not in the registry; future variety.

Paths below from `cak-known-paths.json` (393,431 entries).

**8 prop models** (`.mcd` + `.mtls` each; the CAK holds 18 prop files
incl. 13 FoamHand variants):

```
Audience/Prop/board/00/board.mcd
Audience/Prop/Camera/00/Camera.mcd
Audience/Prop/CameraFlash/Camera_Flash_01.mcd
Audience/Prop/CameraFlash/Camera_Flash_02.mcd
Audience/Prop/FoamHand/03..17/FoamHand[.mcd]  (13 variants)
Audience/Prop/Mobile/00/Mobile.mcd
```

**Textures**: 1,200 Audience `.dds` paths in the map; 360 in hand —
296 `*_b0_color` shirt maps (covering 13 of 14 bodies — F_03 absent)
+ 64 head textures from 2K26 `bakedfile01.cak` (all 14 bodies' `_h0`,
most `_h1`, Man `_h2`; color + normal files each — color is BC1,
normal is BC7, both decode and C_00's are applied — see
`assets/reference/wwe2k26/audience/heads/`). Missing: the remaining
103 head paths (`_jap`/`_mex` regional variants + a few h1/h2 pairs,
in other CAKs), most `_nrm`, and the remaining body maps. The
community shirt packs are shirt-only by construction; the head
textures came from the game files, not the community.

**Animation/behaviour (v2)**:

```
Animation/animbanks/ingame/crowd/crowd.clips
AI/BehaviorTree/CrowdAI/CrowdAI.jsfb
AI/BehaviorTree/PedestrianAI/PedestrianAI.jsfb
AI/BehaviorTree/RingsideSpectatorAI/RingsideSpectatorAI.jsfb
```

**Routes to the missing files** (none is this lane's job): torrent
re-completion (stalled), FitGirl unpack (~115 GB disk — other lane),
community ask in the TRIBUTE Discord (server 1255082425600442438) or
GORILLA (Mars's call — NOT done by this lane), older-2K Audience data
(2K25/2K24/2K22/2K20 — checked: NOTHING in the workspace; Mars owns
2K22 + 2K20 on Steam, so a pull from his installs is a plausible
follow-up hunt).

**Sign pack note**: `Crowd_Signs_MiniPack_by_Austonishing1.zip` (board
`no01.dds` textures) is in hand, but there is NO board `.mcd` model —
the signs have nothing to sit on. No procedural board was built.

## Verification

- Harness `tools/harness/crowd_2k_real_truth.cjs`: **568/568 PASS**
  (run: `node tools/harness/crowd_2k_real_truth.cjs`). Covers: #177
  structure kept (defs/profiles/corridor/modes/bowl-transform/kill
  switch), registry (32 entries, 14 bases, all present, weights sum
  94.9, variant weights split equally), LOD boundaries, mode
  normalization (default `2k-real`), assignBody class mix (~52/38/10
  over 10,000 picks), ramp-clear (0 fans in the entrance corridor —
  RAW + WrestleMania, medium + high, real mode), real-mode caps,
  procedural caps unchanged, GLB gates on ALL 32 GLBs (indexed, no
  triangle soup, material split, COLOR_0 stripped, 3 PNGs each, head
  normal present, mesh→material by name), SEAT_POSE bones exist,
  skeleton-anatomy gate per GLB, picker labels (real crowd first, no
  fake WWE 2K labels), brick byte-identical in src + dist, ramp fix
  applied in both engine files.
- `.mcd` gate (Python, fixed converter): 12 models per body file, all
  indexed — see "C_00" above. Every converted GLB re-gated locally
  (`verify_glbs.py` in the lane workdir): 32/32 OK.
- Brick JS: `node --check` clean. The v1.3.0 splice is 15 asserted-
  unique replacements (13 brick + 2 engine-only) — see
  `tools/crowd/apply_brick.py` in the lane workdir; the rest of the
  brick is byte-identical.
- src/dist desync: UNCHANGED by this PR (pre-existing ~2,920 lines —
  the reconcile lane owns it). Note: `applyArena` exists ONLY in the
  dist, so its default-crowd splice is dist-only; everything else is
  byte-identical in both files.
- **In-game screenshots: OWED to a v3 deploy.** This checkout is
  sparse (engine + tools + docs only) and cannot boot the game
  locally — the same wall the ring lane (PR #260) hit. The PR needs a
  v3 deploy + a look-checked play test (default crowd is real bodies;
  confirm real fans seated on the bowl, ramp clear, no pink/wrong
  textures) before Mars sees it.

## Files

| File | What |
|---|---|
| `tools/crowd/BANNON_CROWD_2K_REAL.html` | The brick v1.3.0 (default `2k-real`, 32-entry registry) |
| `tools/crowd/apply_brick.py` | Splicer (15 asserted-unique replacements, src+dist+standalone) |
| `tools/crowd/texture_crowd_body.py` | The texturing step (per-body/per-variant: BC1 body+head, BC7 normal, COLOR_0 strip) |
| `tools/crowd/apply_head_texture.py` | The #283 head-texture step (kept; texture_crowd_body.py generalizes it) |
| `tools/crowd/bc_decode.py` / `dds_wrap.py` | BC1 decoder (vendored, ring lane) / DX10 header wrapper for texconv |
| `tools/harness/crowd_2k_real_truth.cjs` | 568-check harness (no boot needed) |
| `assets/reference/wwe2k26/glb/audience/*_textured.glb` | All 32 real bodies (textured + faced) |
| `assets/reference/wwe2k26/audience/bodies/` | The 70 source files (.mcd/.mtls/textureRefs/_b0, CAK tree mirrored) |
| `assets/reference/wwe2k26/audience/heads/` | The 64 head textures (PR #283) |
| `BANNON_v150.html` / `BANNON_v150.src.html` | Spliced (brick + mode default + allowlist; applyArena dist-only) |
| `docs/crowd/evidence/<PRE>_seated_front.png` | All 14 faced + seated in the real chair |
| `docs/crowd/evidence/group_all14_seated_front.png` | All 14 in a row of chairs |

## Lane workdir

v1.2.0: `~/workspace/bannon-2k-arena-program/crowd/` — `work/` holds
`build_brick.py` (the brick builder), `real_factory.js` (the inserted
factory section), `texture_glb.py`, the patched converter
(`mcd.py`/`mcd2glb.py` — Euler-order fix), the Blender scripts
(`render_c00.py`, `pose_c00.py`, `pose_measure.py`), and `ref/` (the
verbatim #177 brick + diff + reconcile script).

v1.3.0: `~/workspace/bannon-crowd-arena-program/crowd-upgrade/` —
`build_bodies.py` (convert + texture all 31 new GLBs),
`texture_crowd_body.py`, `verify_glbs.py` (32-GLB gate),
`apply_brick.py` (the splice), `render_body_seated.py` +
`render_group.py` (Blender renders), `crowd-bodies-driver.sh` (the
VM bf01 re-extract driver), `selection-bodies.json` (the 70-file
extraction list).
