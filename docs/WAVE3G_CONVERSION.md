# WAVE-3g CONVERSION — Ric Flair Starrcade '87 / Titus O'Neil 2019 + Suit

Conversion batch 2026-11-21 (Lane 5): 2 mods, 3 attires, 3/3 gated PASS
(both gates: A0–A4 + A5/A6 + B1 render sanity), 3/3 look-checked against
the mod previews, 3/3 pose tests PASS. Pipeline: the CANONICAL mcd2glb
converter from PR #221 (raw UVs, no flip) + texture_glbs.py +
verify_gate.py (PR #222's copy — A0–A4 + painted-face 75% rule + .mdl
names) + A5/A6 via PR #216's check_normals_winding + render_fixed.py
(Blender Cycles CPU, 32 samples, 768×1024, 3/4 front) + posed renders
(render_posed.py) + pose_test.py numeric checks.

## What converted

| Model | Source | Meshes | Verts | Tris | Joints | Gate |
|---|---|---|---|---|---|---|
| ric_flair/starrcade_87 | WhereTheFdidTheEgo 2K25 '87 | 17 | 56,171 | 74,819 | 336 | PASS |
| titus_oneil/2019 | Biskii 2K25 port pack | 14 | 34,567 | 54,627 | 199 | PASS |
| titus_oneil/suit | Biskii 2K25 port pack | 13 | 40,211 | 68,036 | 199 | PASS |

Look-checks (all 6 Cycles renders, front + posed, eyes-on vs the mod's
own previews): Flair matches Preview 1/2/3 — white Starrcade robe, grey
feather collar/cuffs/hem, platinum blond hair, young face. Titus 2019:
bald, dark goatee, black trunks with the blue/gold design reading
right-side up, black kneepads and boots. Suit: charcoal suit, grey shirt,
blue patterned tie. All parts attached, all textured, no grey clay, no
flipped textures. Posed renders prove the rigs drive the meshes (no
stretching or tearing at the posed joints); see the suit note below.

Gate detail (A2 UV orientation — thigh/chest/shin/face): Flair '87
99/100/100/100, Titus 2019 71/100/100/96, Titus suit 71/100/100/96
(the 71% thigh on the taller Titus body is a height/region-band effect —
passes the 55% minimum comfortably). A3 body/head texture diffs: Flair
1.8/1.4, Titus 1.2/1.3. A5 normals/winding agreement: Flair 99.70%,
Titus 2019 99.63%, suit 99.68% (the few flipped triangles are teeth —
tiny interior faces, same as the wave-2/3c models). A6 skipped (no
separate torso mesh — expected for .mcd; per check_normals_winding's own
docstring, A6 is JBOY-only). B1 render sanity: central-band black 0.1%
(Flair), 1.5% (2019), 1.7% (suit) — max 12%. B2 reference: the gate
looks for Screenshot*.png in the mod archive; Flair's archive ships
Preview 1/2/3.png instead, so B2 reports "no reference" — the preview
comparison was done by eye (see above). Titus ships no previews.
Pose tests (pose_test.py, same picks as the auto-rig lane): all 3 PASS —
626/626 sampled verts moved >1cm (100%), mean movement ~0.30 m.

## Fix 1: the Titus pack's two attires shared one parent dir

The Biskii pack ships both attires under one `Titus O'Neil/` folder.
The texture script's mod-root fallback walks the first path component,
so the 2019 attire's `combinations` mesh (goatee/facial hair — flow/rai
maps only, no color texture) picked up the SUIT's `combinations_color.dds`
(shirt) and rendered a shirt-textured goatee. **Fix:** the two attires
were split into separate mod roots (`titus19/` and `titus_suit/`, each
with its own BaseModel + attire dir) before texturing; the index's
files paths were updated to match. After the split the 2019 goatee
correctly takes the near-black hair flat and the suit's combinations
mesh textures with its own shirt/tie color. Lesson for future packs:
multi-attire packs need one mod root per attire before the texturer runs.

## Fix 2: hair colors for the new characters

The texturer's HAIR_COLOR table had no entries for these two, so the
hair/goatee meshes would have rendered DEFAULT_FLAT grey. **Fix:**
`ric_flair` (0.78, 0.62, 0.35) platinum blond and `titus_oneil` (0.04,
0.03, 0.03) near-black added to HAIR_COLOR in texture_glbs.py (same
mechanism as wave 3a's entries). Flair's hair renders blond, Titus's
goatee renders dark hair — verified in the front renders.

## Fix 3: the gate used is the newest of each lineage

No single gate yet has A0 + A5/A6 + painted-face + .mdl names (the gate
merge is still owed). Wave 3g runs the newest of each: the main gate is
PR #222's verify_gate.py (A0–A4 + painted-face 75% rule + .mdl names)
and A5/A6 runs through a workdir driver importing `check_normals_winding`
from PR #216's verify_gate.py. Both gates PASS on all 3 GLBs.

## Wiring note: CHAR_MODEL_DEFAULTS is the only default path

Same as waves 2/3a/3c: the engine's in-ring default resolves ONLY
through CHAR_MODEL_DEFAULTS. This PR adds TITUS_ONEIL to NEW_CANON
(RIC_FLAIR is already there from wave 3c), runs merge + gen_model_wiring,
and VERIFIES the rows exist in both HTML files before committing
(RIC_FLAIR + TITUS_ONEIL rows present in BANNON_v150.html and
BANNON_v150.src.html, plus library rows, the Titus suit alt row, target
heights, and the BANNON_MODEL_SOURCES brick). Note: the base
muse/web-upgrade generator is the OLD skipping version (PR #198's bug)
— this PR carries the fixed refreshing version from PR #221, so the
generated sections are rebuilt from the current model_sources.json.

## Entrance media (first binary landing)

The Biskii pack ships entrance media; this PR lands it under
`assets/models/2k26/titus_oneil/entrance/` (Apron.bk2 1.59 MB,
Banner.bk2 2.00 MB, titantron.bk2 8.01 MB, `Titus O Neil.wem` 3.57 MB —
15.2 MB total, all well under 100 MB). PR #201's entrance-asset layout
is JSON registries only (no binary media landed there); this extends it
with the first binary entrance media. The pack's `titus_oneil.moveset25`
(5.7 KB) is NOT landed — noted in the PR as a bonus for the moveset
lane. The pack's `titus_oneil.json` (mod metadata: 199 cm, 270 lb,
POWERHOUSE) is NOT landed — height/weight noted here. The pack's
portrait DDS (`37100_TITUS_ONEIL.dds`) is NOT landed.

## Merge-time rules (when waves 3a/3c merge)

- **Flair default STAYS starrcade_87.** Mars confirmed 2026-11-21 ~08:14
  that the Starrcade '87 young Flair IS Donny Jr.'s default main look.
  The '95 Clash robe (wave 3c) moves to an attire slot; the other two
  '97 attires stay as attires.
- **Titus default REVERTS to the 2K24 port.** This branch's default is
  2019 (the pack's default — the only default available on this branch,
  since wave 3a is unmerged). At merge time with wave 3a (PR #222) the
  default goes back to `default` (Foltzyyy's 2K24 'Titus O'Neil 2K23
  Port') and 2019 + suit become additional attires. The task orders no
  default change for Titus.

## Source notes

- **Titus's 2019 goatee is a flat-color hair treatment.** The
  `combinations` mesh has flow/rai maps only — no color texture in the
  source. It renders near-black (the HAIR_COLOR entry), same class as
  teeth/tongue/mouthbag/eyeshadow. Reads correctly as dark facial hair
  at full-body distance; a close-up would show flat polygons, same as
  wave 3a's Anderson goatee (that fix is owed separately).
- **Suit armpit gap at extreme test rotation.** The posed render shows a
  small gap at the suit jacket's left armpit where the arm rotates down
  — the jacket is a separate mesh from the body and the two part
  slightly at the seam under the stress-test pose (arm X 0.6 rad). The
  body mesh shows through (textured skin, not a hole). Cosmetic only,
  inherent to the source's separate jacket mesh — the front render is
  clean and no tearing occurs. Noted, not fixed: the converter
  faithfully transfers the source weights.
- **Flair's robe sequins.** The mod preview shows the robe sleeves
  sparkling silver under arena lighting; the flat studio render reads
  white with a subtle pattern. Lighting difference, not a conversion
  error — the color + normal maps are the source's own.
