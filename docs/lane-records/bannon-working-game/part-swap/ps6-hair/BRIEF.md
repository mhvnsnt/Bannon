# PS-6 — Hair-chain copy + graft_hair.py double-graft guard

Steer item (6). After PS-2 (HAIR is the test case). Mars ordered the universal
swapper 2026-11-23 14:42 — any part on any character; hair that moves with
the body instead of riding the head rigidly is part of it.

## Existing work it builds from (do NOT start from scratch)
- `swapPart`'s documented follow-up (copy the donor chain into the target
  skeleton instead of the `J_Head` fallback).
- `graft_hair.py` (`~/workspace/bannon-pablo-goldust/reskin/graft_hair.py` —
  Pablo bob precedent: 1,708 verts, 100% `J_Head`).
- The PWM porting guide's hair gotcha (hair needs a weight transfer from the
  base skeleton —
  `~/workspace/bannon-fg04-exe/docs/pastebin-port-all-simple-port-2k25-to-2k26.txt`).
- The Melissa GLB's 187 hair-ish joints / Chyna's 140-joint
  `Hair_b00`–`Hair_b17` chains as the chain-shape evidence.
- PS-2 (PR #483 MERGED — HAIR proven, the test case) + PS-3 (PR #511 open +
  mergeable — CUSTOMIZE v1.3.0; read its REPORT.md + HANDOFF.md in
  `../ps3-fit/` for the current state of the customize brick).
- Program PLAN.md §PS-6 + LOG.md in `~/workspace/bannon-working-game/part-swap/`.

## Scope
1. **Guard (micro-fix, land FIRST):** `graft_hair.py` must refuse — or strip
   existing hair meshes first — when the target already carries a hair mesh.
   Never append a second hair mesh (AGENTS.md, Pablo v2 lesson).
2. **Chain copy:** copy the donor's hair-bone chain into the target skeleton
   on swap (append after the 175-joint core — per the rig program's rule,
   per-attire extras are simulation chains appended after the core), rebind
   the hair mesh's weights to the copied chain, prove with a posed render
   (hair sways/follows instead of moving rigidly with the head). Fallback to
   `J_Head` stays for donors with no chain.
- PS-5 interface item 5: confirm with the rig program that the canonical
  skeleton accepts appended chains (no change expected — confirm, don't assume).
- Gap note: how 2K26 itself handles hair chains on transfer is undocumented
  anywhere public (fg-04 REPORT §5 gap 2) — the chain-copy design is
  (a)-clause new work (a genuine gap), built from the modding workflow's
  weight-transfer evidence, not from the exe.

## Done criteria
- Guard in place + regression test (re-run on a grafted GLB = no second mesh).
- Chain copy proven on at least one long-hair donor (Chyna-class chain) with
  a posed render showing non-rigid hair.
- `J_Head` fallback intact for chain-less donors.
- Harness green (same baseline rule as PS-2/PS-3: the 9 pre-existing
  catalog-data failures are baseline, not regressions).

## Branching (avoid the PS-3 file collision)
- PS-3's PR #511 (branch `muse/partswap-ps3-fit` @ `50a04d06a9f7`, base
  web-upgrade @ `92c59826`) touches BANNON_CUSTOMIZE.html + engine splices +
  slots/harness/docs/wiring. FIRST determine which files your change touches.
  If it touches BANNON_CUSTOMIZE.html or any file in #511, build on the PS-3
  branch head so the sweep merges PS-3 first and yours on top. If it touches
  only other files, branch from the live web-upgrade head (fetch it right
  before pushing — the sweep merges fast). State the choice + why in your report.
- Push via Data API only (gh api / curl — NEVER urllib for large POSTs; build
  token/key names by concatenation). Verify on origin via compare API. Check
  PR state via API, not branch head. Do NOT merge.

## Report
- REPORT.md + HANDOFF.md in this workdir; checkpoint the program LOG.md
  (`~/workspace/bannon-working-game/part-swap/LOG.md`).
- Report back: PR number, head, files, proof renders, guard regression result.
