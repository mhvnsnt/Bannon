# BOWL-TRANSFORM CONTRACT + −90° ROTATION — implementation plan

**Status:** analysis done 2026-11-21 ~01:15 EST; edits AFTER the baseline
capture look-check (the rotation must be verified visually, not applied blind).
**Applies to:** the BANNON_ARENA_2K brick (landing on muse/web-upgrade-2karena).

## Current state (verified by reading both bricks)

- The arena brick attaches the 2K group (`BANNON_2K_<PRESET>`) at rotation 0,
  position y=−0.85, scale 1. It exposes NO bowl-transform API.
- The crowd brick (PR #177) expects `window.BANNON_ARENA_2K.bowlObject`
  (THREE.Object3D) or `.getBowlTransform()` (Matrix4 or {position, rotationY/
  quaternion, scale}). It works around the absence by finding the
  `BANNON_2K_<PRESET>` group by name under arenaGroup and adopting its world
  matrix — that fallback WORKS (crowd seats on the real 2K bowl tiers).
- The crowd's floor-seat corridor follows the bowl's entrance side via
  `updateStageDir()` (bowl-local −X through the bowl matrix) — it follows
  ANY rotation automatically.
- Both bricks agree the 2K bowl's stage opening faces −X at rotation 0,
  while Bannon's entrance logic (ramp, fighter walk path) is at −Z.

## Change 1 — the contract (zero visual risk, do it in the landing)

In the brick's public API (`window.BANNON_ARENA_2K`), expose:
- `bowlObject`: the currently attached group (`currentGroup`, or null).
- `getBowlTransform()`: `currentGroup`'s matrixWorld clone (or null).
The crowd brick already supports both forms; the name-search fallback
becomes unnecessary (it stays as a fallback — harmless).

## Change 2 — the −90° rotation (DROPPED — disproven by the bowl shot)

**RESOLVED 2026-11-21 ~02:15:** the SmackDown bowl shot
(`stage/evidence/2k_smackdown_2k_bowl.png`, camera [0,14,26] → [0,6,−30])
shows the 2K stage centered on the −Z axis with the bowl tiers wrapping
±X and the entrance corridor running stage→ring along −Z. **The 2K stage
is at −Z at rotation 0.** The arena/crowd lanes' "−X" claim was wrong.
Rotating −90° would move the stage to +X and break the correct alignment.
**The rotation is DROPPED — do not apply it.** (Earlier note preserved:
LOOKCHECK_SMK_WIDE.md.)
Effects (reasoned, to be verified by capture):
- The 2K stage/entrance lands at −Z, aligned with Bannon's ramp and the
  fighters' entrance walk path.
- The crowd follows automatically (matrix adoption + stageDir derivation).
- The ring stays at origin (rotation about Y through the group origin).
- The procedural stage is hidden once the 2K set attaches, so no
  double-stage conflict.

## Sequence

1. Baseline capture (rotation 0) → look-check: confirm the opening is at
   −X and the 2K stage is where the bricks say it is.
2. Apply Change 1 + Change 2 to the STAGE brick copy, re-capture →
   look-check: entrance at −Z, crowd corridor clear, no clipping.
3. If the rotation looks wrong (e.g. the stage lands somewhere unexpected),
   land Change 1 only and leave the rotation as a follow-up with the
   capture evidence attached.
4. Land the brick + payload via the Git Data API route (branch
   muse/web-upgrade-2karena, PR vs muse/web-upgrade, no merges).
   Gitleaks on the payload: CLEAN (2026-11-21 ~01:14, 0 findings).

## Capture blockers (as of ~01:15)

- VM load 38–58 (1-min) — browser work is not viable until it drops.
  Same wait as the movement lane: 1-min load <10 sustained.
- Capture script (stage copy) is patched: canvas readback instead of CDP
  screenshots + 600 s brick-wait (the RAW "failure" was the brick not
  loaded yet when RAW_2K was attempted — a race, not a brick bug).
- Run single-preset captures (argv preset) to bound memory; save full logs
  to files, never a tail pipe.
