# Wave 3f — posed-render skinning finding (2026-11-21 ~09:00 EST)

## What the posed renders prove

Bind pose is PERFECT on all 4 .mcd/.mdl models (fronts + backs
look-checked: Bret '97, Bret WM12, Goldberg, Shane — textures correct,
assembly correct, no grey, no flips, no missing parts; A0-A4 + A5/A6
gates 4/4 PASS).

Under the standard stress pose (shoulders +/-1.2 rad Z, elbows -/+1.0
rad Y, leg -0.5 / knee 0.9 rad X, spine 0.25 rad Z), 3 of 4 deform
WRONG:

- bret_hart_1997 (`.mcd`): jacket sleeves stay in T-pose while the arms
  bend — sleeve verts are not following the arm bones. Arms/legs/head OK.
- goldberg_default (`.mcd`): torso RIPS OPEN at the shoulders/sides —
  torso verts dragged by the arm rotation.
- shane_mcmahon_king_of_the_ring_99 (`.mcd`): head DETACHES and floats;
  shirt shoulders shred; sleeves misplaced. Worst of the four.
- bret_hart_wrestlemania_12_96 (`.mdl`): posed cleanly (weaker effective
  rotation — the .mdl shoulder axes differ — but no tearing, no
  detachment).

## What it is NOT

- NOT duplicate bones: every GLB has exactly 1 skin, 0 duplicate joint
  names (verified by inspection: 308/301/235/175 joints).
- NOT a pose-script bug: the arms/legs DO reach the intended pose
  (Bret '97's hands end at his chest, elbows bent); the MESH fails to
  follow the bones coherently. The head detaching under a 0.25-rad spine
  rotation cannot be a rotation-axis error — head verts carry weights on
  bones that moved far, or the weight->bone mapping is wrong.
- NOT visible at rest: bind pose is identity, so wrong weights are
  invisible until a bone rotates. This is exactly the defect class Mars
  named 2026-11-21 ~07:19 (skin-weight stretching, weird stretches,
  topology/triangle glitches that bind-pose renders + harness gates
  miss) — and exactly what the posed-render rule was created to catch.

## What it IS (best current hypothesis)

The .mcd converter's skin-weight path mis-assigns weights (wrong
bone-order mapping between the weight records and the unified skeleton,
or wrong stride/offset when reading weights). The .mdl path (WM12)
does not show it. The 2K skinning lane
(~/workspace/bannon-2k-skinning/, branch muse/2k-skinning-fix) owns the
converter fix; these renders are evidence FOR that lane, not a wave-3f
blocker — every .mcd GLB landed by prior waves shares the defect, and
the skinning fix + re-convert will update them all.

## JBOY contrast (2026-11-21 ~10:05 EST)

The JBOY/YOBJ converter does NOT share this defect. Edge '00 default
(body + hair + eyelash + necklace/wrist + boots, merged from 5 yobjs)
posed CLEANLY under the same stress pose: arms bent/raised, torso
intact, head attached, legs stepped, all gear following. The .mcd
defect is specific to the mcd2glb weight path.

One JBOY caveat: the long entrance COAT (5613) twists into a spiral
under the stress pose — a loose garment weighted to 335 joints. The
body underneath poses fine; only the coat deforms badly. In 2K the
coat is entrance-only wear (removed before the match), so this does
not affect fighting — but the coat GLB must be flagged entrance-only,
not a full-match attire.

## Disposition

Wave 3f lands with full disclosure: posed renders ship in the PR as
evidence, this note ships in docs/WAVE3F_CONVERSION.md, and the parent
is told explicitly. The models are correct as bind-pose assets and
identical in quality to everything already landed; they are NOT
presented as pose-clean.
