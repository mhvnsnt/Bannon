Creator practice play v13 (arcade fight/move program, Lane C) — catches the repo up to the live VM deploy (http://132.145.194.139/moveset/, app.js?v=13).

Practice play now plays retargeted WWE 2K26 clips on real rigged bodies with correct contact: track-name sanitize (both colon-form retargeted clips and the 4,831-clip no-colon bank play), practice clip-home staging, constants restore on stop, base-pose lookup fix, flag-order fix, and the v13 late-load race guard (opponent GLB arriving mid-preview used to re-face the attacker and mirror the clip's root travel).

Base: `moveset-creator/app/app.js` on `muse/wrestling-arcade`, blob `698a13cdc294` (v10, 174,258 B, md5 `ce047da8a0d8340f504da4f319068d34`). This lands the full v13 file (178,525 B, md5 `bb0f0bf68b2b38629cd6ec1a92be0797`, verified on disk AND in served bytes). Diff (audit record): `lane-proof/diffs/app-v10-to-v13.diff`. v11/v12 files in the lane workdir are SUPERSEDED — not landed.

Verification (live, CDP harness on the Oracle VM, eye-checked shots): verify-v13.js 27 PASS, 0 FAIL, 0 JS exceptions; race-v13.js standalone 6 PASS, 0 FAIL. Lane B's first retargeted clip (motion 4022 "Suplex 8") plays end-to-end.

Source handoff: `handoffs/HANDOFF-fight-move-proof-v13-2026-11-23.md` in the landing workdir. Full detail: `~/workspace/arcade-fight-move-2k26/lane-proof/HANDOFF.md`.

Mirror standing: renders are L/R-mirrored vs the real games; Mars's ruling + proof sign-off still pending. Nothing was flipped.
