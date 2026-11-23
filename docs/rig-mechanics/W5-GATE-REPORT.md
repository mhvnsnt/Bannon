# Universal Rig — Wave 5 Gate Report

**Wave:** W5 (KoC2 remaining — FULL-KoC2 treatment: `repose_koc2.py`
T→A repose + staged named retargeter with the KOC2 map incl. F1/F2
fingers, the tilt-fix D1-redo treatment — NOT rigid-on-wrist fingers).
**Branch:** `muse/web-upgrade`. **Lane:** h5b, 2026-11-23.
**Gate tools:** `tools/rigging/auto-rig/` pipeline (validate V1–V9, flip
check, pose test, windowed clip playback, find_spikes on the idle frame,
gate suite A0/A1/A2/A5/A6/A8/A9/A10/A11/V4b).
**Clip:** Reach-Chop `17926A6CD2694320`, frames 10–80, windowed (3 windows).
**Reference:** fixed-Cody `cody_default.glb` (w2/refs — the verified
substitute; the bannon-2k-skinning path is gone). Both files are male;
no female-ref use. 175 joints, core 175/175, head y 1.776 m, upright,
verified at intake.

Nothing in this report is called "perfected" — that word is Mars's call only.
Gate verdicts below are what the tools measured.

## 1. Result

**2/2 pipeline-pass (gate 10/10 each), 0 failed, 0 unaccounted.**
Both KoC2 sources (55 joints, core 0/175, T-posed) retargeted onto the
175-joint universal rig with the full KoC2 treatment. Joint map on both
files: 55 koc2 / 0 identity / 0 ancestor / 0 position / 0 strip,
0 stripped mass, 0 truncated verts, 0 stray repairs.

Passed GLBs in this PR: 2 files, 932,876 bytes total.
`src/data/model_sources.json`: 2 entries refreshed to
`175-joint 2K26 universal (KoC2 named retarget + T-to-A repose,
fixed-Cody donor)` (base head `09eb8c99`, blob `3ccf9210`; 0 missing,
0 already-universal).

With this wave, ALL 12 wired KoC2 files are on the universal rig
(10 in the tilt-fix 44, PR #338, + these 2).

## 2. The repose (T→A) — why, and what it changes

KoC2 sources rest T-posed (arms horizontal: Gedo span ±0.94 m, Hase
±0.979 m) while the 2K26 universal rig rests A-posed (Cody's wrist
0.18 m below his shoulder). Retargeting the T-posed mesh onto the
A-posed rig leaves the mesh hand ~0.25 m from Cody's finger pivots;
the idle pose's 64° shoulder rotation then stretches the fingers into
30 cm ribbons (koc2-celeb lane, measured: finger span 0.145 m at bind
→ 0.34 m posed; find_spikes worst 0.261 m).

`repose_koc2.py` rotates ONLY the two shoulder joints of the SOURCE
skeleton (3D shortest-arc alignment of the j10_hand direction onto
Cody's wrist direction), skins the source mesh with its own skeleton
(shoulder-only rotation = rigid arm swing, zero shear), and recomputes
the source IBMs. Both files: 17.5° both arms; max vert displacement
0.237 m (Gedo) / 0.248 m (Hase); non-arm joints identity to 4.5e-07.
Residual hand/finger offsets vs Cody's pivots: Gedo 0.052 m hand /
0.031–0.032 m finger; Hase 0.071 m hand / 0.068–0.069 m finger (Hase's
arms are longer: 0.605 m vs Cody's 0.554 m).

**V4 note (deliberate geometry edit):** the repose moves POSITION
bytes by design, so V4/V4b are measured against the REPOSED source,
not the original T-pose source — the same rule as the
STEER-MODEL-GAP-LESSONS V4-after-geometry-edit note (validate BEFORE
geometry edits, gates after; a lone V4 fail after a deliberate edit
is expected, not a defect). V4 vs the reposed source: PASS on both
files (POSITION bytes identical). The reposed sources are kept in the
lane workdir (`w5/stage/*_apose.glb`) for audit.

## 3. Per-file verdicts

| File | Gedo (`agent_canuck_gedo_koc2`) | Hase (`cold_frost_hase_koc2`) |
|---|---|---|
| Character | AGENT_CANUCK (Gedo) | COLD_FROST (Hiroshi Hase) |
| Source | 417,884 bytes, 55j, 4,780 verts, height 1.846 m | 417,856 bytes, 55j, 4,764 verts, height 1.922 m |
| Output | 466,976 bytes | 465,900 bytes |
| Validate V1–V9 | PASS, no warnings (V6 median 49.5 mm, p90 119.6, max 257.5) | PASS, no warnings (V6 median 76.8 mm, p90 123.3, max 271.1) |
| Flip check | CLEAN (max tri edge 0.170 m, 0 tris > 0.5 m) | CLEAN (max tri edge 0.176 m, 0 tris > 0.5 m) |
| Pose test | OK — no blades (max disp 0.790 m) | OK — no blades (max disp 0.811 m) |
| Clip playback | PASS (max disp 1.672 m < 3.0; jump 0.312 m < 0.5; 37/37 driven deformers move >1 cm; finger spotlights 125–158 cm) | PASS (max disp 1.642 m; jump 0.287 m; 37/37; same finger spotlights) |
| find_spikes (idle) | worst 0.097 m (J_Elbow_L); fingers ≤0.079 m | worst 0.126 m (J_MiddleF2_L); elbows ≤0.110 m; knees 0.086 m |
| Gate | 10/10 (A5 99.97%, 3359/3360; A10 0 verts on `vector`; A11 100%; A2 N/A — no M_Body; V4b PASS) | 10/10 (A5 100%, 3356/3356; A10 0 verts; A11 100%; A2 N/A; V4b PASS) |
| Vector strip | not needed (A10 PASS on first gate run) | not needed (A10 PASS on first gate run) |
| Renders | bind + idle (3/4 + front), eye-checked PASS | bind + idle (3/4 + front), eye-checked PASS |

No-mass joints (source property, not a defect — KoC2 has no clavicle /
spine2 / F0 / F3 joints): J_Spine2, J_Clavicle_L/R, J_IndexF0/MiddleF0/
RingF0/PinkyF0 L/R, J_ThumbF2/F3, J_IndexF3/MiddleF3/RingF3/PinkyF3
L/R. The clip playback reports them as N/A; all 37 joints WITH mass
move >1 cm.

## 4. find_spikes residual — inside the accepted DONE-KoC2 envelope

The find_spikes worst spreads (Gedo 0.097 m, Hase 0.126 m) sit INSIDE
the envelope the koc2-celeb lane accepted for the 10 DONE KoC2 files
(0.097–0.127 m: fingertip MiddleF2 verts; elbows 0.112–0.115 m; knees
0.085 m — `bannon-idle-rig-koc2-celeb/LANE_REPORT.md`). The residual is
the known finger-length proportion mismatch (KoC2 fingers ~25% longer
than Cody's) plus the KoC2 skeleton's misplaced elbow/wrist joints
(weights sit one segment proximal to the anatomy). Fixing it fully
needs a proximity weight transfer, which would discard the source's
real weights — out of scope for this program (flagged by the
koc2-celeb lane); the eye-check is the arbiter and it passes on all
6 renders (see §5).

## 5. Renders — real 2K26 idle frame, eye-checked

Per the coordinator ruling (2026-11-23), the X-pose / fake-Euler pose
is a DIAGNOSTIC gate probe only; any render filed as proof uses the
REAL 2K26 idle frame. These renders use Entrance 8407 f=1355 (the
final held standing frame; no idle clip exists in the 97-clip AnimIT
bank, so the closest standing clip is used and stated plainly), applied
by the Toxin lane's direct quaternion method (60 bones applied on both
files). Engine: EEVEE, 16 samples, 768×1024, 3/4 + front views
(EEVEE per the W0 lesson — Cycles OOM-killed 4× on this oversubscribed
box; EEVEE is adequate for deformation eye-checks).

- **Gedo** (bind + idle 3/4 + idle front): full textured model, natural
  proportions, no crush. Idle: arms hang naturally, hands relaxed with
  visible fingers, no ribbons, no tears, no spikes. PASS.
- **Hase** (bind + idle 3/4 + idle front): full textured model (yellow
  trunks, white boots, red hand tape), natural proportions, no crush.
  Idle: arms hang naturally, hands relaxed, fingers coherent (slightly
  long — the known KoC2/Cody proportion residual, §4), no ribbons,
  no tears, no spikes. PASS.

Render files: `universal-rig/w5/renders/` (lane workdir; not in the PR).

## 6. What this wave does NOT do

- The 18 W1 referee base-body failures (REAL UV defect) are untouched —
  a converter follow-up, not this lane.
- The ring-bell-staff A2 waiver lands as a SEPARATE small PR
  (`muse/universal-rig-ringbell-waiver`) with its own waiver doc —
  not in this PR.
- No gate tool was modified. `retarget_named.py`'s vector-strip is
  dead code (W1 finding); neither W5 file needed the strip (A10 PASS
  first run), so no post-retarget strip was run here.
