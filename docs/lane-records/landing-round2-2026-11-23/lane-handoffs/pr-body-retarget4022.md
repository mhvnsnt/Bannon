Retargeted motion 4022 pair (arcade fight/move program, Lane B delivery #1) — incremental delivery; the full 232-clip batch is still retargeting, a follow-up handoff will carry the rest + the index extension.

Motion 4022 "Suplex 8" → library moveId `2k26_2k26_suplex_8` (unique `k26` match), retargeted from AnimIT's 166-joint skeleton onto the universal 175-joint rig (conjugation retarget per joint; quaternions bind-relative XYZW; track names `mixamorig:*` where mapped, `J_*` otherwise; NO L/R flip — mirror question still open with Mars). Receiver identification proven two ways (Hips trajectory + staged renders).

Staging (critical): the pair does NOT play at a shared origin — each clip is recorded in its own local space. Receiver placement comes from the attacker's `J_Opponent` locator: (+0.3639, 0, −1.2176), yaw 0°, exact to max 2.1 mm / 0.13° over the full 10 s clip. Carried in the paired file's `_staging` block; scale the offset by the body scale factor when the body is rescaled.

This delivery does NOT extend `tools/2k26-clips-animit/selection-all-verified.json` — the index extension comes once with the full batch, to avoid double-extension conflicts.

Verification: numeric gates PASS on both clips (V2a joint-angle 0.0447°/0.4637° mean/max; V2c Hips-p 0.979–1.269 mm); 5/5 staged Blender renders eye-checked PASS on real rigged bodies; Lane C cross-check: the attacker clip plays end-to-end in practice play (dense trajectory fit RMS 0.011 m).

Source handoff: `handoffs/HANDOFF-fight-move-retarget-4022-2026-11-23.md`. Full detail: `~/workspace/arcade-fight-move-2k26/lane-retargeter/HANDOFF.md`.

Flag for Bannon: `BANNON_XFER_MESH` carries 1,763 verts weighted to the origin-pinned `vector` bone — they stay behind as a black spike/streak when the body walks away on root motion. The repo's character GLBs should be checked for `vector` weights before in-engine play.
