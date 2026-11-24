# PS-9 Swap-Gate Fixes — Proof (CUSTOMIZE v1.6.0)

Part-swap program, lane PS-9-fix (2026-11-24). The PS-9 gate
(`docs/2k26-customize/PS9-SWAP-GATE.md`) failed three slots on S4c
poke-through (BRASSIERE, OUTFITS, TOPS) and its eye-check found two more
swap artifacts the gate can't see (SHOES calf poke-through, JACKETS
rendering under the target's singlet). This lane fixed all five at the
fit/graft layer in `tools/customize` — no shipped GLB was edited — and
re-proved them with a swap-gate re-run plus renders.

**Result: all three S4c failures PASS, both eye-check findings fixed.**
The full gate still exits 1 overall, ONLY because KNEE_PADS S1 (12.0%
`vector` mass) is out of this lane's scope (universal rig strip — a
separate lane). See "Out of scope" below.

## Before / after (S4c raycast, real setPart fit, posed)

| Slot (donor → target) | Before (v1.5.0) | After (v1.6.0) | Mechanism |
|---|---|---|---|
| BRASSIERE (Alexa Bliss → Astrid) | 1/254, CHORD 5 mm, left cup underwire | **0/328** | Torso-cluster radial chest push-out |
| OUTFITS (Big E → Albert) | 3/443, STANDOFF 18.1 mm, waistband + leg hole | **0/464** | Chest push-out (waistband) + per-leg push-out (leg holes) + S4c opening calibration (leg-hole flag) |
| TOPS (CM Punk → Albert) | 3/183, STANDOFF 13.6 mm, hem side seams | **0/365** | Chest push-out |
| SHOES (CM Punk → Albert) | 664/2438 boot verts inside the calf, max 63 mm | **0 inside** | Per-leg push-out, 12 mm boot clearance |
| JACKETS (CM Punk → Albert) | 0/515, but torso rendered UNDER the singlet | **0/708**, jacket clears the singlet | Garment-aware profile (JACKETS profiles under-layers) |
| JACKETS (CM Punk → Tensai @1.0) | 4/676, STANDOFF 9.6 mm, shoulders | **0/654** | Radial chest profile + slot-aware shoulder guard |
| TIGHTS (Cody → Tensai @1.0) | 0/855 (already passing) | **0/914**; buried verts 992 → 86 | Per-leg push-out, 8 mm clearance |
| BOTTOMS (Cody → Albert) | 0/846 in PS-9; the v1.6.0 fit newly tests a pre-existing 4 mm CHORD poke at the inner knee (1/884) | **0/884** | BOTTOMS leg clearance 8 → 12 mm |

Renders: `docs/2k26-customize/renders/ps9fix-*.png` (posed full + posed
three-quarter per case, plus the Tensai jacket bind shot).

## The fix (v1.6.0 — summary; mechanism in `docs/2K26-CUSTOMIZE.md`)

`_pushOutOfBody` was rewritten (the old 70% cutoff is gone; heads keep
the old behaviour exactly). Bodies-only extensions:

1. **Chest bands**: a torso-cluster profile for bands at/above the 70%
   line (cluster = verts within 1.3× the waist radius of the band
   centre — arms excluded), 12 mm clearance, with an adaptive cap that
   follows the dense torso run to the first >3 cm gap.
2. **Radial chest profile**: 16 angular bins of max cluster-vert radius
   per chest band — the push targets the true (boxy) cross-section,
   not the ellipse. The ellipse undershot Tensai's morphed chest by
   17–61 mm at the diagonals, far beyond any clearance.
3. **Two-column bands**: per-leg ellipses (split by side of band
   centre), radial push from the own leg's centre, axial verts skipped,
   pushes clamped to the own side of the midline, 15 cm cap. Per-slot
   clearance (SHOES/BOTTOMS 12 mm, TIGHTS/OUTFITS/UNDERWEAR 8 mm,
   SOCKS 3 mm, default 5 mm).
4. **Garment-aware profile**: body fits profile the target's UNDER
   layers (layer order in `_SLOT_LAYER`; no distance test — the layer
   filter is the guard). Band radii, per-leg radii, and radial bins
   expand to under-layer verts, capped at 2× body radius.
5. **Slot-aware shoulder guard**: above 85% height, strap slots
   (BRASSIERE, OUTFITS, TOPS) keep the 30 mm small-push cap; broad
   panels (JACKETS, COMBINATION) push freely. Push histograms overlap
   (straps 30–78 mm, jacket panels 30–130 mm), so no distance threshold
   separates them — the guard is by slot. Above 92% nothing pushes
   (neck).

## Per-slot proof

### BRASSIERE — Alexa Bliss → Astrid: 0/328

The single PS-9 flag (left cup underwire, CHORD 5 mm) sat just above the
old 70% cutoff, in the skipped region. The chest push-out carries the
cup out to the radial torso surface. Render clean, no ballooning:
`ps9fix-brassiere-{posed-full,posed-tq}.png`.

### OUTFITS — Big E → Albert: 0/464

Two of the three flags were the waistband hem (fixed by the chest
push-out); the third was skin in the legitimate leg-hole opening, 44 mm
from the nearest fabric — a real opening, not a breach (see "S4c
opening calibration" below). The straps stay on the shoulders (the
slot-aware guard holds them). Render clean:
`ps9fix-outfits-{posed-full,posed-tq}.png`. Minor: the hidden
`M_Outfit_strapsDown` variant mesh has 1 vert 4 mm inside at
(0.149, 0.896, −0.088) — a hidden variant mesh, invisible.

### TOPS — CM Punk → Albert: 0/365

The three hem side-seam flags sat just above the old cutoff (cutoffY
1.186; verts at 1.187–1.198). The chest push-out carries the hem out.
Render clean, hem sits cleanly:
`ps9fix-tops-{posed-full,posed-tq}.png`.

### SHOES — CM Punk → Albert: 0 verts inside the leg

Pre-fix the boot was up to 63 mm inside the calf (664/2438 verts, worst
at the upper calf, y≈0.51–0.53) — the eye-check finding the gate can't
see (S4c excludes SHOES as partial coverage). The per-leg push-out with
12 mm boot clearance pulls the whole boot out of the leg. Render clean
— no skin through the boot shins:
`ps9fix-shoes-{posed-full,posed-tq}.png`.

### JACKETS — CM Punk → Albert: 0/708, clears the singlet

Pre-fix the jacket torso rendered UNDER Albert's singlet (jacket chest
front ~38 mm inside the singlet surface). The garment-aware profile
(JACKETS layer 3 profiles the singlet at layer 2) pushes the jacket out
over it.

Cover test vs the singlet (fixed `ps9FitDiag` cover test): torso bins
y=1.10–1.55 clear by +11 to +68 mm front (+12 to +64 mm back); one neck
bin at y=1.60 reads −9 mm front (above the 92% neck cap, collar zone —
not visible in the render; disclosed minor). Pre-fix the jacket chest
front sat ~38 mm inside the singlet surface.
Render: `ps9fix-jackets-{posed-full,posed-tq}.png`.

### JACKETS — CM Punk → Tensai @1.0: 0/654

Pre-fix the varsity jacket burst across the whole morphed chest (4/676
raycast; the bind raycast was 3/679 at the shoulders, proving the burst
is bind-space, not pose divergence — see
`ps9fix-jackets-tensai-bind-full.png`). The radial chest profile cleared
the mid/lower chest; the slot-aware shoulder guard (broad panels push
freely above 85%) cleared the upper chest/shoulders. Render: the jacket
reads fully across the morphed chest:
`ps9fix-jackets-tensai-{posed-full,posed-tq}.png`. Armpit skin is
visible — normal for a jacket with the arms out.

### BOTTOMS — Cody → Albert: 0/884 (a regression the re-run caught)

BOTTOMS passed in PS-9 (0/846). The v1.6.0 proof re-run flagged 1/884
(CHORD, 4 mm, inner knee at (0.067, 0.63, 0.084)) — not a new poke the
fix created (the push only ever moves verts outward), but a pre-existing
marginal poke the improved coverage newly tests: bareSkipped fell from
299 to 116 and tested verts rose 846 → 884, because the per-leg
push-out pulls the pants out and more bins pass the coverage test. The
leg ellipse undershoots the true cross-section by ~13 mm at the
inner-knee diagonal in the posed state (bent knee), so the 8 mm
clearance was exactly marginal. Raising the BOTTOMS leg clearance to
12 mm (the SHOES level) clears it: **0/884** on re-run, same tested
count. The fix is one number in `_LEG_CLEARANCE`, read only for
BOTTOMS fits — no other slot's fit changes. Renders:
`ps9fix-bottoms-{posed-full,posed-tq}.png`. (The tan patches at the
knees are Albert's own kneepads poking through — the pre-existing PS-2
finding, not skin; S4c tests skin vs the part.)

### TIGHTS — Cody → Tensai @1.0: 0/914, buried verts 992 → 86

Already passing S4c; the per-leg push-out pulls full-length tights out
of the fatter legs (86 buried verts left: 64 insideLeg + 22
insidePushed, max 42 mm, crotch seam — unpushable without tearing it).
The lower leg reads fully white now (baseline showed only a stripe).
Render: `ps9fix-tights-tensai-{posed-full,posed-tq}.png`. Known limit:
the mid-thigh still buries on the extreme morphed target (the leg
ellipse undershoots the boxy fat thigh the way the chest ellipse did —
the radial treatment for legs is the follow-up).

## S4c opening calibration

The OUTFITS leg-hole flag was skin visible through a legitimate
garment opening (44 mm from the nearest fabric). A breach is local —
real PS-9 flags measured 5–20 mm from fabric — so the raycast now
excludes a flagged vert with no garment vertex within 25 mm (counted
as `farSkipped`, not a breach). The calibration is validated by the
positive control, not by assertion:

Positive control (`tools/customize/proof-ps9/diag-raycast-poke.cjs` —
sinks a 4 cm patch of the trunks 20 mm): BASELINE 0/891 exposed; POKED
exactly 2 exposed, STANDOFF, mean 18.7 mm — identical to the
calibration run. The 25 mm opening exclusion does not mask real
breaches. Render:
`docs/2k26-customize/renders/ps9fix-raycast-poke-control.png`.

## Cover-test bug fixed in the diag (not the engine)

While verifying the TOPS-on-Astrid layering case, the `ps9FitDiag`
cover test reported −303 mm — a value too large to be real. Root cause:
the garment-vert scan used `return` instead of `continue` when a vert's
Y bin didn't exist in the cover mesh's bins, aborting the whole mesh
scan at the first vert outside the cover mesh's Y range — so the extents
came from a prefix of the verts. Fixed in `ps9-proof.js` (`continue`,
with a comment). The true worst bin for TOPS/Astrid is −45 mm (see
next section), measured by a direct probe of the raw attributes and
confirmed by the fixed diag. The JACKETS cover numbers in this doc were
re-derived with the fixed test.

## TOPS on Astrid: the bra layering artifact is NOT fixed

The PS-2 layering artifact (Astrid's brassiere poking through the
top's chest) persists under v1.6.0. This was claimed fixed in an
earlier draft of the TOPS slot note; the claim was wrong and has been
corrected. The evidence:

- The white keyhole panel in `ps9fix-tops-astrid-{posed-full,posed-tq}.png`
  IS Astrid's brassiere rendering through Cena's shirt — Cena's shirt
  texture (`donor_tops_cena.glb`, `tops_color`) is navy blue with the
  IS NOW / U C ME graphics and has no white panel and no keyhole.
- Bind-space measurement (fixed `ps9FitDiag` cover test): the shirt
  clears the bra below the cups (y=1.30–1.40: +23 to +42 mm front) but
  the bra is in front of the shirt from the cup apex up — y=1.45: −45,
  y=1.50: −41, y=1.55: −32, y=1.60: −16, y=1.65: −44 (straps), y=1.70:
  −37 (straps). The cup apex itself (0.067, 1.427, 0.198) sits 45 mm
  in front of the shirt's surface in its height bin (shirt max z 0.153
  there). The raycast on this pair is 1/804 (CHORD, mean_d
  7.7) — a body vert, not a gate case (the gate's TOPS case is
  CM Punk → Albert, 0/365).
- The chest push-out DID fix the PS-2 belly burial: in
  `ps2-tops-astrid-posed-full.png` the shirt was buried down to the
  belly with bare skin showing; in v1.6.0 the shirt covers the
  midriff and only the chest panel is bra.

Root cause (read from the brick, not guessed): the shirt's
front-centre verts at the bra-apex height sit at yFrac 0.87 of the
body height (the body's height tops out at the neck, so the 85%
shoulder-zone line falls at y≈1.40 on Astrid, just below the cup
apex). Above 85%, TOPS — a strap slot — may only take a ≤30 mm push,
but clearing the bra apex needs ~66 mm (radial surface 0.209 +
clearance, from a radius of 0.155). The guard, built to keep straps on
shoulders, also blocks the chest-panel push. The fix needs a
strap-vs-panel distinction WITHIN a slot (the chest front is
front-centre in the band's angular sectors; straps sit at the
side/top sectors) — a follow-up, not attempted here: the guard is
load-bearing for the OUTFITS/BRASSIERE straps, and changing it needs a
full re-verification round.

## Out of scope (not fixed, not claimed)

- **KNEE_PADS S1** (12.0% `vector` mass) — the universal rig strip.
  The full gate still exits 1 overall because of it.
- **Albert's blank/grey eyes at baseline** — not a swap defect (PS-9
  ruled out joints, morphs, geometry, and texture content; GPU render
  state). Untouched.
- **Donor-index re-run** (`build_part_index.py`) — the static class is
  fixed in the repo; the index is stale. Untouched.
- **Morphed-TIGHTS mid-thigh burying** (above) — the leg-ellipse
  follow-up, not a gate failure (S4c stays 0).

## Reproduction

From the lane workdir (`~/workspace/bannon-ps9-fixes/`):

- `node proof/diag-fit.cjs BRASSIERE OUTFITS TOPS SHOES JACKETS`
  (base slots) and `node proof/diag-fit.cjs --morph-only` (Tensai
  cases) — per-slot diag + raycast + renders; results in
  `work/diag-fit-base.json` / `work/diag-fit-morph.json`.
- `node proof/tops-astrid.cjs` — the Astrid layering check (cover test
  + raycast + renders).
- `node proof/diag-raycast-poke.cjs` — the S4c positive control.
- `node proof/shoot-ps9.cjs --batch=slots` + `--batch=morph`
  (+ `--batch=hair` for the S3 regression), then
  `python3 repo/tools/mcd2glb/verify_swap_gate.py --stage all
  --browser-results renders/shoot-ps9-results-all.json` for the
  full-gate re-run.
- `node proof/shoot-ps3.cjs --batch=smoke|limb|morph|morph05` — the
  PS-3 regression (24/24 slot proof must not regress).
