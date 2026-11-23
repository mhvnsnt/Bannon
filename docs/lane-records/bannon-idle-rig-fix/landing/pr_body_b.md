# Idle rig fix — models: 44 hunt-72 characters re-rigged + idle renders

Companion to the tools PR (fixed render script + rigging tools). All 44
hunt-72 characters re-rigged onto the fixed 2K26 universal 175-joint
rig and re-rendered in a real 2K26 idle (Entrance 8407 frame 1355 — see
the no-idle-clip note below). GLBs replace the originals in place at
their existing repo paths; the game loads those paths.

## What changed

- **44 GLBs** — re-rigged per the Locomotive template (PR #302): named
  weight transfer from fixed-Cody, `vector` joint-0 weight stripped
  (0.0000 on all 44, JOINTS_0 + JOINTS_1), skeleton + IBMs verbatim
  from the reference, morph targets remapped. V1–V9 validate PASS
  (no warnings), flip symptoms CLEAN, gate suite PASS, clip playback
  PASS (a real 2K26 clip played on every model — fingers, wrists,
  ankles, clavicles, spine all driving).
- **88 renders** in `docs/idle-rig-fix/renders/` — front + 3/4 per
  file, all eye-checked: straight spine, arms relaxed at sides, no
  tilt, full outfit, textured.
- **`docs/idle-rig-fix/REPORT.md`** — full program record: tilt cause,
  idle source, re-rig results, disclosures.

## Disclosures (in the report, summarized here)

- **No idle clip exists among the converted/decoded 2K26 clips.** The
  idle is a held standing frame from Entrance 8407 (the closest real
  standing frame in the landed 97-clip bank). The full bank is 8,321
  mapped, most unconverted — a true idle clip may exist there; the
  full-pull lane owns that conversion.
- **KoC2 residual spike spread 0.097–0.127 m** (10 files, fingertips/
  elbows) — sub-visual in all renders, eye-check passes. Full fix
  needs a proximity weight transfer discarding source weights
  (program call).
- **VPW2 gaps are inherent** (3 files) — idle-posed verts of re-rigged
  vs original are 0.00 mm apart; the gaps exist in-game today.
- **Raja reskin preserved** — the repo GLB is the blue-skin re-skin;
  the first re-rig used the un-reskinned source and was redone.
- All 44 repo blobs verified byte-identical (git blob SHA) to the
  local sources before landing — no silent reverts.

## Notes for the merger

- Do not merge the `superseded/` or `renders_before_fix/` copies from
  the lane workdirs — they hold defective v1/v2/v3 rigs and rigid-
  finger KoC2 versions. Only the files in this PR ship.
- Two rigged variants exist (unpatched vs patched retargeter); the
  only difference is 4 dead meshless nodes. Known inconsistency, not
  a defect — see REPORT.md §6.
