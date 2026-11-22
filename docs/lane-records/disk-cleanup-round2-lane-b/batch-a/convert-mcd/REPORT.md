# Batch A .mcd/.mdl conversions — REPORT

Workdir: `~/workspace/bannon-pull-batch-a/convert-mcd/`
Lane: convert-mcd (child 1 of the Batch A pull lane), resumed 2026-11-21 ~19:37 EST
after the predecessor died in a daemon restart with 7 of 8 GLBs converted.
Converter: parent union `../tools/mcd2glb.py` (PR #264 ZYX euler + pal guard +
top-4 parent-redistribution + wave-3h BONE-variant 33B detection). NOT modified.

## Outcome

- **4 of 8 models SHIP** (converted, textured, gate PASS, front + posed renders
  eye-checked, pose test PASS): Captain Unity ×3, X-Kid.
- **2 models HELD on a pose defect found by the eye-check** (vince_m_1998,
  vince_m_1998_suit — see "Held models — pose defect" below). Both PASSED the
  gate; the defect is invisible to every automated check (gate + pose test)
  and only shows under pose. They do NOT ship as good.
- **1 model HELD on a gate failure** (vince_m/1980s_announcer — A2, see below).
  It renders correctly; the failure is a gate-coverage gap, not a model defect.
  Held per the rule "a GLB that fails does NOT ship" — parent decides
  (waiver vs A2 fix for torso-only bodies).
- **1 model FAILED to convert** (crux/christian_2k22 — converter OOM on a
  third, unsupported 2K22 .mdl BONE layout; see below). No GLB exists.

Nothing pushed, no PR created — parent does wiring + PR.

## Shipped models (gate PASS, renders eye-checked)

All in `converted/` (raw) and `converted-textured/` (textured). Heights are
bind-pose Y extents from the GLB accessors.

| model | meshes | verts | tris | joints | height | raw bytes | textured bytes |
|---|---|---|---|---|---|---|---|
| captain_unity_fully_loaded | 13 | 45,899 | 65,224 | 209 | 1.94 m | 3,170,932 | 4,611,756 |
| captain_unity_judgement_day | 13 | 45,899 | 65,224 | 209 | 1.94 m | 3,170,932 | 4,574,572 |
| captain_unity_no_way_out | 13 | 41,592 | 58,891 | 209 | 1.95 m | 2,850,448 | 3,848,784 |
| x_kid_syxx_2k25 | 20 | 57,796 | 73,151 | 376 | 2.01 m | 4,350,624 | 6,112,456 |

## Held models — pose defect ("vector" joint skinning, gate PASSED)

| model | meshes | verts | tris | joints | height | raw bytes | textured bytes |
|---|---|---|---|---|---|---|---|
| vince_m_1998 | 15 | 41,593 | 68,144 | 235 | 1.99 m | 3,028,044 | 4,206,592 |
| vince_m_1998_suit | 11 | 43,608 | 72,298 | 235 | 2.00 m | 3,205,900 | 4,471,588 |

Both PASSED the gate (all checks incl. A7) and their front renders look
perfect — but the posed renders are broken:

- `renders/vince_m_1998_posed.png`: both gloves (M_L_A_Acce / M_R_A_Acce)
  explode into long black streaks/ribbons when the arm rotates.
- `renders/vince_m_1998_suit_posed.png`: the shoes (M_Shoes) crumple into
  black blobs and the bare feet poke out when the leg rotates.

Root cause, verified numerically in the GLBs: both meshes bind most of their
skin weight to joint 0, a bogus joint named **"vector"** — node 1, child of
the root, translation ~0, identity rotation, identity IBM. It is the
converter's bone-0 placeholder (bone 0's name resolves to string-table entry
0, the word "vector"). Measured weights:

- vince_m_1998 M_L_A_Acce / M_R_A_Acce: **66.4%** on "vector" (rest: real
  wrist/finger bones, ~5% each).
- vince_m_1998_suit M_Shoes: **76.7%** on "vector" (rest: real foot/toe
  bones).

Why bind pose hides it: "vector" is an identity transform, so skinning
through it is a no-op — the verts sit exactly at their stored (correct)
positions. Under ANY pose, the "vector"-weighted verts freeze at bind while
the body moves, so the mesh stretches/tears. The defect is in the RAW
converter output (identical 66.4% / 76.7% in `converted/*.glb`) — the
texturer is innocent; it is a converter skinning (bone-0/palette) defect in
these two Jeb mods. The other 5 models carry ZERO weight on "vector"
(verified across all 7 textured GLBs) and their posed renders are clean.

Why no automated check caught it: A7 checks skin attributes EXIST, A1 checks
joints-in-range + no zero-weight verts, and pose_test.py samples only 626
verts (one mesh) — all pass. Only the posed-render eye-check caught it.
Recommendation: add a gate check that no mesh binds material weight (>1%?)
to joint 0 / to a joint named "vector" — and a converter fix for the
bone-0/palette mapping in these mods. A targeted re-skin of the two meshes
(reassigning the "vector" weight to the wrist/foot bones) would also fix it,
but that is a repair-lane decision, not this lane's — the converter was not
modified and no GLB was hand-patched.

## Held model — gate failure (renders fine)

| model | meshes | verts | tris | joints | height | raw bytes | textured bytes |
|---|---|---|---|---|---|---|---|
| vince_m_1980s_announcer | 11 | 35,610 | 56,574 | 235 | 1.98 m | 2,514,940 | 3,493,636 |

Gate failure (verbatim from `logs/gate_batcha.log`):

```
[FAIL] vince_m/1980s_announcer
    ok  A0-indices: 11 meshes, all indexed
    ok  A1-structure: 11 meshes, 235 joints, 0 problems
    ok  A5-normals-winding: normal/winding agreement 99.63% (56364/56574); worst M_Teeth: 195/7898 flipped
    ok  A6-torso-outward: no separate torso mesh (skipped)
    ok  A7-skin-complete: 11 primitives, all skinned
    BAD A2-uv-orientation: thigh: no verts; chest 100% (n=4028, min 85%); shin: no verts; face 99% (n=2897, min 60%)
    ok  A3-texture-assignment: 7 textured, 4 flat; body texture matches source (diff 1.8); head texture matches source (diff 1.7)
    ok  A4-parts: all 11 source meshes present
```

Diagnosis: the source mod's M_Body is a torso-only slab (Y 1.29–1.44, 4,028
verts — verified in the GLB; vince_m_1998's M_Body spans Y 0.02–1.69). The
suit's jacket + bottoms cover everything else, so the mod author cropped the
body to the visible chest strip. A2's thigh/shin regions genuinely have no
body verts to sample — there is no UV defect to catch. Chest 100% and face
99% prove the UV orientation is correct on the regions that exist, and the
front + posed renders (light-blue suit, WWF pocket logo, tie) look correct.
The gate needs a "no verts in region" carve-out for torso-only bodies, or a
parent waiver, before this one ships.

## Failed conversion: crux / christian_2k22 (no GLB)

Sources (both exist, verified):
`extracted/christian/349_Edge_2006/BaseModel/baseModel.mdl` (5,596,540 B) and
`extracted/christian/349_Edge_2006/349_Default_Attire/349_Attire.mdl`
(5,495,152 B).

The converter was OOM-killed TWICE (SIGKILL, rc 137, after ~220 s and ~272 s,
zero stdout/stderr, no output file) — not a transient memory-pressure kill:
the runaway is in `mcd.py` `_parse_bones`. Both files carry a THIRD .mdl BONE
layout the converter doesn't know:

- BONE section size 3644, count **130 at BONE+8** (not +12/+16),
  **28-byte records** `[u16 idx][i16 parent][6f pos+rot]`, no flags field.
  Size arithmetic checks out exactly: 4 + 130*28 == 3644.
- First record bytes confirm it: idx 0, parent -1 (0xFFFF), then 6 floats.
- The converter's 32B branch reads the count from BONE+12, which in this
  layout is the first record's idx/parent word: **4,294,901,760**. Neither
  the 32B check (`12+n*32==size`) nor the 33B check matches, so it falls
  through to `for i in range(4294901760)` appending a bone dict per
  iteration until the OOM killer fires.

Per the task the converter was NOT modified. CRUX needs a converter fix
(detect the 28B layout: count at BONE+8, `4 + n*28 == size`) before it can
convert. The failure is recorded in `converted/index.json` ("failures") and
in `logs/convert_crux_christian_2k22.log` (empty — the process produced no
output before the kill).

## Texturing

`tools/texture_glbs.py` (copy of the parent's tool, WORK retargeted to this
workdir — wave-3h pattern; only WORK + Batch A HAIR_COLOR entries changed).
Log: `logs/texture_batcha.log`, report: `texture-report.json`.

- All 7 GLBs textured from each mod's own Textures dir. Flat parts are ONLY
  teeth/tongue/mouthbag (correct flat colours) and hair/combinations (hair
  tint — hair has no colour texture). No body/gear part left grey.
- D'Lo split-root (Titus lesson): `extracted/dlo_fl`, `dlo_jd`, `dlo_nwo`
  are separate mod roots. Verified in the renders — the three attires wear
  three distinct outfits with no cross-picking.
- Hair colours added for this batch: vince_m salt-and-pepper (0.30, 0.27,
  0.24), vince_m/1980s_announcer dark brown (0.12, 0.09, 0.07) via
  HAIR_COLOR_ATTIRE, captain_unity bald/black goatee (0.04, 0.03, 0.03),
  x_kid dark brown-black (0.09, 0.07, 0.05).
- Cosmetic note: under the render scene's bright lighting the announcer's
  dark-brown hair reads greyish, near-identical to the '98 salt-and-pepper.
  The GLB values are correct (verified: 0.12 vs 0.30); it's a lighting
  wash-out in the render, not a data error.

## Gate

`verify_gate.py` (copy of the parent's gate at workdir root so WORK resolves;
includes A7 skin-complete). Log: `logs/gate_batcha.log`,
report: `verify-gate-report.json`. **GATE: 6 PASS, 1 FAIL** (announcer, A2 —
see above). Every shipped model passes A0, A1, A5 (99.56–99.70% normal/winding
agreement; worst mesh everywhere is M_Teeth at 195/7898 flipped — same
count on all models, a teeth-mesh quirk, not a failure), A7 (all primitives
skinned), A2, A3 (body/head textures match source DDS, diff 1.3–1.8), A4.
Caveat: the gate PASSED vince_m_1998 and vince_m_1998_suit, which the
posed-render eye-check then caught as defective ("vector" skinning — the
gate has no check for weight bound to a bogus joint). Gate PASS is necessary
but not sufficient; the eye-check is what held them.

## Renders

`run_renders.sh` (wave-3h pattern: front via `tools/render_fixed.py`, posed
via `render_posed.py`, pose tests via `bannon-auto-rig/pose_test.py`).
Blender 4.0.2 env fixes applied. **A VM reboot (~02:13 UTC) killed the
driver mid-stage-2** after 2 posed renders; resumed with
`run_renders_resume.sh` (5 remaining posed + all pose tests) — no work lost,
all files are on disk.

Renders in `renders/` (768x1024 Cycles, 32 samples). Every render below was
look-checked by the lane:

| model | front | posed |
|---|---|---|
| vince_m_1998 | renders/vince_m_1998_front.png | renders/vince_m_1998_posed.png |
| vince_m_1998_suit | renders/vince_m_1998_suit_front.png | renders/vince_m_1998_suit_posed.png |
| vince_m_1980s_announcer | renders/vince_m_1980s_announcer_front.png | renders/vince_m_1980s_announcer_posed.png |
| captain_unity_fully_loaded | renders/captain_unity_fully_loaded_front.png | renders/captain_unity_fully_loaded_posed.png |
| captain_unity_judgement_day | renders/captain_unity_judgement_day_front.png | renders/captain_unity_judgement_day_posed.png |
| captain_unity_no_way_out | renders/captain_unity_no_way_out_front.png | renders/captain_unity_no_way_out_posed.png |
| x_kid_syxx_2k25 | renders/x_kid_syxx_2k25_front.png | renders/x_kid_syxx_2k25_posed.png |

Look-check notes: all 7 front renders show fully textured, correctly
proportioned models with the right likeness/attire (Vince '98 tank top +
elbow pads/gloves; Vince '98 black suit; announcer light-blue suit with WWF
pocket logo; D'Lo's three distinct '98 attires; Syxx long hair/goatee,
flame tights, red boots). Posed renders: 5/7 clean (all 3 D'Lo attires,
announcer, X-Kid — arm + spine move, skinning holds, no stretching,
detached parts, or grey clay). 2/7 DEFECTIVE — vince_m_1998 (gloves streak)
and vince_m_1998_suit (shoes crumple); see "Held models — pose defect".

Pose tests (stage 3): 7/7 PASS ("rig drives the mesh", 626/626 verts moved
>1cm in every case) — but note pose_test.py samples only 626 verts, so it
PASSED the two defective Vince models too; it cannot see the glove/shoe
defect. Per-model POSE RESULT lines in `logs/renders_batcha_resume.log`;
rest/posed pairs in `renders/pose_<name>_rest.png` /
`renders/pose_<name>_posed.png`.

## Files

- `converted/index.json` — wave-3h schema manifest (7 GLBs, 22,291,820 B
  raw; CRUX in "failures" with the full diagnosis).
- `converted/*.glb` (7), `converted-textured/*.glb` (7), `renders/*.png`.
- `texture-report.json`, `verify-gate-report.json`.
- `logs/`: per-model convert logs, `batch_convert.log` (predecessor),
  `convert_crux_christian_2k22.log`, `texture_batcha.log`,
  `gate_batcha.log`, `renders_batcha.log`, `renders_batcha_resume.log`.
- `extracted/` — symlink layout into `../extracted/` (D'Lo split into
  dlo_fl/dlo_jd/dlo_nwo).
- `tools/texture_glbs.py`, `tools/render_fixed.py`, `verify_gate.py`,
  `render_posed.py`, `run_renders.sh`, `run_renders_resume.sh`.

## Fix-up (parent, 2026-11-22 ~03:00–03:30 UTC) — all 8 now ship

1. **CRUX fixed via converter 28B layout.** Child 2 (convert-pac) independently hit
   the same 28B `.mdl` BONE layout in X PAC 2022 Attire_f3 (223 bones) and added a
   28B detection block to the shared `tools/mcd.py` (checked FIRST by exact size
   arithmetic `4 + n*28 == size`; 2K23/2K24 layouts carry f32 2.0 at b+8 and can
   never false-positive). The parent then converted Christian with it: 17 meshes,
   93,622 verts, 175,628 tris, 130 joints, 1.96 m, 27 s (was OOM-killed twice at
   220 s+). The planned wave-3f three-way discriminator splice was ABANDONED — the
   live patch already covers 28B, and replacing `_parse_bones` wholesale while
   child 2 runs would clobber its work. The 3f `n <= 10000` guard + fail-loud
   hardening is still owed to the toolchain owner as a follow-up (not required
   for this lane: all 8 Batch A models convert cleanly now).
   Christian joint-0 ("vector") weight: 0.0% on all meshes — clean.
2. **Vince '98 + '98 Suit repaired.** `repair_skin.py` (wave 3h) run on the raw
   GLBs: '98 fixed 2,715 root-weight verts (0 eye, 0 far-dominant); suit fixed
   2,231 root-weight + 88 far-dominant verts. Joint-0 share now 0.0% on both
   (was gloves 66.4%, shoes 76.7%). Defective originals kept in
   `logs/vince_m_1998*_vector_defect.glb`. Re-textured from the repaired raws;
   posed renders re-run (logs/renders_fixup.log).
3. **Announcer A2 WAIVED (parent).** `vince_m/1980s_announcer` fails A2 only
   (`thigh: no verts; shin: no verts`) because the source mod's M_Body is a
   torso-only slab (Y 1.29–1.44) — the suit covers the rest, so there genuinely
   are no thigh/shin body verts to sample. Chest 100%, face 99%, A3 textures
   match (diff 1.8/1.7), renders correct. Gate-coverage gap, not a model
   defect. SHIPS with this waiver recorded.
4. **Gate re-run (all 8): 7 PASS, 1 FAIL (announcer, waived above).** Christian
   PASSES all checks. Texture pass re-ran clean for all 8 (index 4 characters,
   8 GLBs, 0 failures).

FINAL: 8/8 ship (4 original + Christian + 2 repaired Vinces + announcer waived).
