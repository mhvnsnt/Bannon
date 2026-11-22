# CROWD 2K-REAL — the real 2K26 Audience bodies in Bannon

**Status:** v1.2.0 brick landed (PR vs `muse/web-upgrade`, branch
`muse/web-upgrade-2kcrowd-real`). **SUPERSEDES PR #177** — do not merge
both; this brick carries #177's crowd system verbatim plus the real-model
fan factory. The coordinator folds this PR into the integration line IN
PLACE OF #177.

## What this is

PR #177 put procedural humanoid fans on a 2K-measured bowl layout. Mars's
order (2026-11-21 ~06:49): the crowd must come straight from the WWE 2K
games — procedural fans move to the back as a legacy option. This brick
does the first real step: it loads the actual 2K26 Audience body GLBs and
seats them on #177's bowl, with per-fan assignment from the decoded
`Crowd00.jsfb` crowd definition (weights, heights, LOD thresholds).

**Honest state: 1 of 14 bodies is in hand.** The other 13 sit in
sparse-CAK holes (bakedfile01 12.6% present, torrent stalled). So the
real-body crowd ships as an **OPT-IN PREVIEW mode (`2k-real`)**, not the
default — a C_00-only crowd would be a crowd of children (C_00 is a child
body, 110–130 cm). The default stays `2k` (procedural fans on the 2K
layout) until the adult bodies land, and missing bodies are NEVER silently
replaced by procedural fans in `2k-real` mode. The picker labels the mode
"PREVIEW — 1 of 14 bodies".

## Modes

| Mode | Fans | Default? |
|---|---|---|
| `2k` | #177 procedural humanoids on the 2K bowl layout | YES (default) |
| `kaykit` | KayKit fantasy front row | opt-in |
| `2k-real` | REAL 2K26 Audience bodies (today: C_00 only) | opt-in PREVIEW |

Mode wiring is #177's, untouched: `window.BANNON_CROWD_MODE`,
localStorage `bannon_crowd_mode`, the crowd picker, the PR #171 hook
(`BANNON_2K_CROWD.init`), the kill switch (`setEnabled(false)` restores
the old crowd). `2k-real` was added to `normalizeMode` / `readMode` /
`setCrowdMode` / the picker; nothing else in the mode system changed.

## What is in hand (verified)

### C_00 — the one body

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
  `assets/reference/wwe2k26/audience/heads/` — C_00 is applied; the
  other 13 bodies' heads are in hand for when those bodies land.
  The older renders below still show the flat head (they are the v1
  evidence); the new renders at the end of the list show the face.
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

- The DEFAULT crowd (`2k` mode) is still #177's procedural humanoids.
  Why: only 1 of 14 real bodies exists, and it is a child. Flipping the
  default now would put a crowd of children in every arena.
- `2k-real` mode has NO props (no signs, phones, foam hands, cameras).
  Why: all 8 prop models are missing (see below) — and a procedural
  sign on a real fan would pass procedural off as 2K. #177's procedural
  signs/phones are NOT reused in real mode.
- `2k-real` fans do not wave/cheer with their arms (static bake). The
  bob/wave/heat system still works (whole-fan bounce). Arm animation
  needs the real `crowd.clips` (v2).
- Shirt variety in `2k-real` is ONE shirt (the RAW `c_00_b0_color`).
  The other 17 C_00 shirt variants in hand (other packs/shows) are a
  texture-swap away (v2); per-show variants need the
  `AudienceTextureParameters` decode.

## Exact missing sources

All in `bakedfile01.cak` (sparse holes; torrent stalled at 12.6%).
Paths from `cak-known-paths.json` (393,431 entries).

**13 bodies** (`.mcd` + `.mtls` each):

```
Audience/Man_00/M_00.mcd         Audience/Man_01/M_01.mcd
Audience/Man_02/M_02.mcd         Audience/Man_03/M_03.mcd
Audience/Man_04/M_04.mcd         Audience/Man_05/M_05.mcd
Audience/Man_06/M_06.mcd
Audience/Female_00/F_00.mcd      Audience/Female_01/F_01.mcd
Audience/Female_02/F_02.mcd      Audience/Female_03/F_03.mcd
Audience/Child_01/C_01.mcd       Audience/Child_02/C_02.mcd
```

(Plus regional variants `_jap` / `_mex` and `Man_00_hell` — 21 more
body files in the CAK; not in the registry, future variety.)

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

- Harness `tools/harness/crowd_2k_real_truth.cjs`: **63/63 PASS**
  (run: `node tools/harness/crowd_2k_real_truth.cjs`). Covers: #177
  structure kept (defs/profiles/corridor/modes/bowl-transform/kill
  switch), registry (14 bodies, 1 present, weights sum 94.9), LOD
  boundaries, mode normalization, ramp-clear (0 fans in the entrance
  corridor — RAW + WrestleMania, medium + high, real mode), real-mode
  caps, procedural caps unchanged, GLB gates (indexed, no triangle
  soup, material split, COLOR_0 stripped), SEAT_POSE bones exist,
  skeleton-anatomy gate, brick byte-identical in src + dist, ramp fix
  applied in both engine files.
- `.mcd` gate (Python, fixed converter): 12 models, all indexed —
  see "C_00" above.
- Brick JS: `node --check` clean. Brick vs #177 base: +369/−18 lines
  (23 surgical edits, all asserted-unique; the rest of #177's brick is
  byte-identical — see `work/build_brick.py` in the lane workdir).
- src/dist desync: UNCHANGED by this PR. The base pair is desynced
  (dist has 2,688 lines src lacks — pre-existing); this PR adds the
  identical brick + ramp fix to both files, and the src-vs-dist diff
  is byte-identical before and after (+1400/−2 in each file).
  A full reconcile is a separate job (reconcile script from main,
  dry-run only — NOT applied here).
- **In-game screenshots: OWED to a v3 deploy.** This checkout is
  sparse (engine + tools + docs only) and cannot boot the game
  locally — the same wall the ring lane (PR #260) hit. The PR needs a
  v3 deploy + a look-checked play test (switch to `2k-real` in the
  crowd picker; confirm real C_00 fans seated on the bowl, ramp clear,
  no pink/wrong textures) before Mars sees it.

## Files

| File | What |
|---|---|
| `tools/crowd/BANNON_CROWD_2K_REAL.html` | The brick (1,397 lines) |
| `tools/crowd/apply_brick.py` | Applier (brick + 2-line ramp fix, byte-identical in both engine files) |
| `tools/crowd/texture_glb.py` | The texturing step (material split + DDS→embedded PNG, COLOR_0 strip) |
| `tools/harness/crowd_2k_real_truth.cjs` | 63-check harness (no boot needed) |
| `assets/reference/wwe2k26/glb/audience/C_00_textured.glb` | The one real body (textured, fixed skeleton) |
| `BANNON_v150.html` / `BANNON_v150.src.html` | +1400/−2 each (brick + ramp fix) |
| `docs/crowd/evidence/C_00_*.png` | Textured + seated renders |

## Lane workdir

`~/workspace/bannon-2k-arena-program/crowd/` — `work/` holds
`build_brick.py` (the brick builder), `real_factory.js` (the inserted
factory section), `texture_glb.py`, the patched converter
(`mcd.py`/`mcd2glb.py` — Euler-order fix), the Blender scripts
(`render_c00.py`, `pose_c00.py`, `pose_measure.py`), and `ref/` (the
verbatim #177 brick + diff + reconcile script).
