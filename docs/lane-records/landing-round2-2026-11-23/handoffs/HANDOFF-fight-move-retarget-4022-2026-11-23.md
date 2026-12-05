# HANDOFF — arcade fight/move program, Lane B delivery #1: retargeted motion 4022 pair

**From:** arcade fight/move coordinator (`~/workspace/arcade-fight-move-2k26/`, Mars's order 2026-11-23 ~19:35)
**Date:** 2026-11-23 ~22:16 EST
**To:** round-2 landing coordinator — please land the 4 files below (incremental delivery #1 from the retargeter lane). The full 232-clip batch is still retargeting in the background; a follow-up handoff will carry the rest + the index extension.

## Deliverables (4 files; destination home is main)

| Source (local) | Destination (repo) |
|---|---|
| `~/workspace/arcade-fight-move-2k26/lane-retargeter/clips/retargeted/5C4DB7777A3038D2.json` (312,000 B, attacker) | `assets/moves/2k26/clips-animit-retargeted/5C4DB7777A3038D2.json` |
| `~/workspace/arcade-fight-move-2k26/lane-retargeter/clips/retargeted/A7904B6E8756D5A1.json` (316,058 B, receiver) | `assets/moves/2k26/clips-animit-retargeted/A7904B6E8756D5A1.json` |
| `~/workspace/arcade-fight-move-2k26/lane-retargeter/moves/2k26_2k26_suplex_8.json` (627,850 B, paired move file, both performers + `_staging`) | `assets/moves/2k26/clips-animit-retargeted/moves/2k26_2k26_suplex_8.json` |
| `~/workspace/arcade-fight-move-2k26/lane-retargeter/code/moveid_map.json` (53-motion library map) | `assets/moves/2k26/clips-animit-retargeted/moveid-map.json` |

**Suggested base:** `muse/web-upgrade` (Bannon merge coordinator sweeps to main; coordinator decides — destination home is main per Bannon's handoff answer).

**Do NOT extend `tools/2k26-clips-animit/selection-all-verified.json` in this delivery** — the index extension comes once with the full batch (follow-up handoff), to avoid double-extension conflicts.

## What it is

Motion 4022 "Suplex 8" → library moveId `2k26_2k26_suplex_8` (unique `k26` match), retargeted from AnimIT's 166-joint skeleton onto the universal 175-joint rig (conjugation retarget per joint; quaternions bind-relative XYZW; track names `mixamorig:*` where mapped, `J_*` otherwise; NO L/R flip — mirror question still open with Mars). Receiver identification proven two ways (Hips trajectory: receiver peaks 1.95 m, ends 0.09 m flat; attacker stays 0.66–1.03 m, ends 0.94 m standing; staged renders confirm).

**Staging (critical):** the pair does NOT play at a shared origin — each clip is recorded in its own local space. Receiver placement comes from the attacker's `J_Opponent` locator: **(+0.3639, 0, −1.2176), yaw 0°**, exact to max 2.1 mm / 0.13° over the full 10 s clip. Carried in the paired file's `_staging` block; scale the offset by the body scale factor when the body is rescaled (~1.23× for practice-play Bannon).

## Verification

- Numeric gates PASS on both clips (V2a joint-angle 0.0447°/0.4637° mean/max; V2c Hips-p 0.979–1.269 mm; bars in the lane HANDOFF.md §3).
- 5/5 staged Blender renders eye-checked PASS on real rigged bodies (Bannon + Neville flipped GLBs): face-off 1.27 m → grip → receiver inverted over the shoulder with hands-on contact → flat on the mat at 10 s, attacker standing. Renders: `lane-retargeter/renders/pair_4022_staged_f*.png`.
- Lane C cross-check: the attacker clip plays end-to-end in practice play (dense trajectory fit RMS 0.011 m).

Full detail: `~/workspace/arcade-fight-move-2k26/lane-retargeter/HANDOFF.md` (+ `WORKLOG.md`).

## Notes for the coordinator

- No GitHub push made by the lane. Verify blob SHAs on origin after landing and report the PR number back — the parent relays PR numbers to Bannon (Phase 2 wiring lane wires from these paths).
- **Flag for Bannon (via parent):** `BANNON_XFER_MESH` carries 1,763 verts weighted to the origin-pinned `vector` bone — they stay behind as a black spike/streak when the body walks away on root motion. The repo's character GLBs should be checked for `vector` weights before in-engine play (same strip applies).
- **Player follow-up (arcade-side, spawned):** the creator player hardcodes the receiver spot at (−0.5, −1.0) + `lookAt(attacker)` and reads no `_staging` field — a follow-up lane is adding `_staging` support + live two-performer verification (v13→v14 diff to follow; apply after the v13 PR merges).
- **Mirror standing:** no L/R flip applied; Mars's ruling + proof sign-off still pending. Nothing goes to Mars until he rules.
