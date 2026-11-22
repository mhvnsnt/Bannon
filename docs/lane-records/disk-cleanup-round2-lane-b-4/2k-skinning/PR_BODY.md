# 2K skinning fix — the converter inverted every skeleton + dropped AJ's skins

Mars's order (2026-11-21 ~07:19): his models have visible defects the
bind-pose renders + harness gates keep missing — weird stretches,
skin-weight stretching, broken joints. Pull 2K's actual weighting
system in, play the game to find what's broken, fix it. Plus the scale
rule (Mars ~09:13): ring + model scale straight from 2K's code, verify
PR #178's scale brick live, list every mis-scaled thing.

## What was wrong (three converter defects, all invisible at bind pose)

**1. Euler order XYZ instead of ZYX — EVERY 2K skeleton upside-down.**
The converter read bone rest Eulers as XYZ (R = Rx·Ry·Rz). They are ZYX
(R = Rz·Ry·Rx). FK proof against the mesh (Flair baseModel, all six
orders): XYZ puts the head at 0.40 m and the feet at −2.07 m; ZYX puts
the head at 1.78 m, wrist within 2.3 cm of the mesh wrist, fingers
within 1.7 cm. The IBMs use the same wrong matrices, so bind renders
are pixel-correct — the defect only shows in motion (Blender posing,
engine retarget aims, height estimate). This is the likely root cause
of "models move wrong" for 2K models. Fix: `euler_zyx_to_quat` in
`mcd2glb.py`. NOTE: `.clips` animation Eulers are YZX (ROTATION_FRAME.md)
— rest and clip Eulers are different conventions; do not "unify" them.

**2. `pal > 512` guard dropped entire skins (AJ Styles).** `mcd.py`
`_parse_skin` rejected skins with a palette over 512 bones. AJ's
`610_Attire.mcd` has 525 bones and a VALID skin — 12 of 19 meshes in
the shipped AJ GLB had NO skinning at all (gloves, jacket, hood,
tights, kneepads, shoes, hair). The old posed render shows the gloves
floating detached ~0.3 m from the hands. Fix: guard is now
`pal > len(self.bones)`. Blast radius: only AJ's file locally
(Miz + Anderson verified skinned OK).

**3. Top-4 truncation dropped weight (all 2K GLBs).** 2K stores up to
16 influences/vertex; the converter kept 4 and discarded the rest
(body mean 2.3%, jacket mean 7.7%, max 34%). Fix:
parent-redistribution (dropped weight flows to the nearest kept
ancestor). All new weight sums exactly 1.0000.

**Engine: 2K models matched ZERO bones.** `BONE_MAP_EXACT` had no `J_`
entries — a 2K model in-game held its T-pose bind. Added the 2K map
(both HTMLs) + fixed two bind bugs the replica test found (clavicle
alias theft of `J_Shoulder_L/R`; pass-2 `neck` matching H_ helpers).
Replica bind: 19/19 on Cody/AJ/Flair. In-game verification still owed
(needs the VM route + a v3 deploy — local headless is blocked: the
sandbox proxy returns ERR_BLOCKED_BY_CLIENT for ALL Chromium traffic).

**Also fixed:** `HAIR_COLOR` had no wave-3c entries — re-texturing fell
back to near-black and Flair came out dark-haired. Added ric_flair
(blond), aj_styles / the_miz / karl_anderson.

## What's in this PR

- `tools/mcd2glb/` (6 files, NEW on web-upgrade): `mcd.py` (pal guard),
  `mcd2glb.py` (ZYX Euler + redistribution), `texture_glbs.py` (hair
  colours), `verify_gate.py` (new gate check **A7 skin-complete** —
  every mesh in a skinned GLB must HAVE weights; old AJ fails A7 on
  12/19, new passes 19/19), `dds_load.py`, `render_fixed.py`.
- Engine: `BANNON_v150.html` + `BANNON_v150.src.html` (2K bone map +
  two bind fixes, identical edits in shared regions; pole retarget was
  investigated and REVERTED — see DIAGNOSIS.md, do not re-add).
- Re-converted GLBs at canonical paths (all three fixes):
  `assets/models/2k26/cody_rhodes/default_attire.glb`,
  `assets/models/2k26/cm_punk/default_attire.glb`,
  `assets/models/2k26/aj_styles/aj_styles_default.glb` (textured),
  `assets/models/2k26/ric_flair/ric_flair_clash_of_the_champions_xxxi.glb`
  (textured). Skeletons now correct in all four (J_Hips 1.09 m,
  J_Head 1.78 m, J_Foot 0.10 m).
- `docs/2k-skinning/DIAGNOSIS.md` (what 2K does vs what we did, with
  proofs), `docs/2k-skinning/DEFECT_CATALOG.md` (play catalog + scale
  section), 12 posed renders old-vs-new (Cycles, elbow90 full+close,
  twist90 close), scale probe reports (live v2 + live build).

## Scale findings (live probes, both builds)

Brick verified LIVE (enabled, 58 heights, ringScaled, ref ×1.0811,
crowd ×1.08, 3000 fans v2 / 1500 live). Confirmed mis-scaled, live:
cap balls FLOAT at the old corners (±3.35, 2.21, ±2.35) while posts
moved to ±2.943/1.398 m; skirt unscaled (7.1×0.5×5.1 overhanging the
5.96 m deck); post section 0.175 m vs 2K 0.246 m; deck height 0.85 m
vs 2K 1.067 m; rope Ø0.11 vs 0.032. Engine height estimate improves
with the Euler fix (2.54 m → 2.31 m) but still overshoots — the ×1.18
padding is calibrated for Mixamo spans; the brick's mesh correction
remains necessary. Full table in the catalog. The cap/skirt fixes are
brick follow-ups, not this PR.

## Verification

- Gate A0–A7: AJ + Flair PASS; Cody/Punk pass A0+A1+A7 (untextured by
  design). Old AJ FAILS A7 (negative control).
- Posed renders look-checked: AJ new elbow90 — forearms flex forward,
  gloves attached, smooth elbow crease, no stretching; AJ old — gloves
  floating detached. Flair new — blond hair correct, robe follows flex.
- FK validation, bind replica 19/19, live scale probes (both builds).
- Gitleaks clean; blob SHAs verified after push.

## Merge notes

- Overlaps #221 (AJ/Flair same paths — THIS PR's versions are the
  fixed-skeleton ones and must win on merge), #211 (Cody/Punk same
  paths — #211 re-opened 2026-11-21, merging via the coordinator;
  same rule: fixed versions win), #259 (wave 3b gate A1 vs this A7 —
  same defect class, reconcile at merge), #246 (wave 3g's A5/A6
  numbering differs from this gate's A7).
- The Euler fix INVALIDATES every 2K GLB in the repo for posing
  (bind renders unaffected). A re-conversion wave for all 2K GLBs is
  owed after this lands — mechanical, run the fixed converter.
- `src/dist` drift: the committed pair was already desynced by 2,782
  lines before this lane; this PR edits both identically in shared
  regions and does not change the drift.
- Play evidence (64 screenshots + 3 videos, ~107 MB) stays in the lane
  workdir `~/workspace/bannon-2k-skinning/play/` (referenced by the
  catalog); only the catalog markdown + posed renders + scale reports
  land here.

## Merge update (2026-11-21 ~19:20 UTC)

The base moved while this PR was open (integration #220 + #252/#255/
#257/#261/#226 merged). Resolved by merging web-upgrade into this
branch (a7e06bb53, 0 deletions):
- Cody/Punk GLBs: this PR's fixed-skeleton versions win over #211's
  (which reached web-upgrade via integration).
- Converter: this PR's files are a superset of the base's #213 lineage
  (_parse_lods identical in both); ours win, except verify_gate.py,
  which is a real merge — base's A5/A6 normals+torso checks and UV wrap
  kept, skin-complete added as **A7** (it was A5 in this lane's
  numbering). Gate re-run after the merge: AJ + Flair PASS A0–A7,
  old AJ FAILS A7 (negative control holds).
- HTMLs auto-merged; 2K map + h_ skip verified intact after the merge.
