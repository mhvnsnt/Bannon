# Handoff — Voices + sounds lane

Owner order (2026-11-23 ~10:53 EST): get everything landed, nothing held hostage.
Plain words. Completed ~23:49 ET 2026-11-22. Record:
`~/workspace/bannon-voices-sounds-100.md`. Workspace-only, nothing landed.

## What this lane did
- Cast: 124 entries / 121 distinct voices assigned. No real person's voice cloned;
  archetype matches labelled closest-match, NOT the person. Only the Narrator voice
  is locked (`af_heart`); other Kokoro lines so far are stand-in `af_heart`,
  labelled — do not ship stand-ins as the cast.
- **Story Mode: ALL 133 Kokoro-tier lines GENERATED** — 856.2 s audio; 147 WAV +
  147 VTT on disk, 0 defects. Index: 153 story entries — 133 generated, 19
  pending-qwen3-tts, 1 pending-unassigned (L149, owner call).
- **Gameplay: 14 of 31 Kokoro-tier lines done; 17 cut off by SIGTERM.** Resume:
  `cd ~/workspace/bannon-voices && .venv/bin/python generate-kokoro-onnx.py --gameplay`.
  Do not start a second bulk run.
- SFX: 15 procedural synth clips, labelled per type, never per invented 2K26 ID.
- Music: 0 files generated; plan only (ACE-Step 1.5 first, Stable Audio 3.0 second).
- Blocked: Qwen3 lines need a GPU box; Gemini hero scenes need an API key (free
  Standard ends 31 Dec 2026); Google Cloud TTS needs billing enabled (owner
  decision); no decoded 2K26 sound table in hand.
- Owner gates: Kiko Tanaka gender confirm, Zero Point crane-death ruling (his lines
  HELD), am_adam audition, Gorgon/Aerialist/Onyx gender.
- Small fix owed: Elias/Cain Elias audio split across two dirs.

## What is landed vs what is still workspace-only
- NOTHING landed. All audio lives in `~/workspace/bannon-voices/` (871 MB, 6,951 files).
- Route: audio is binary — GitHub Release / LFS or the merge-runner workflow
  fetching from TerraBox/TorBox. The record + index are text — staged as docs by
  the land-everything sweep.
- The resume command above finishes the 17 cut-off gameplay lines. Do not start a
  second bulk run.

## Next step
Resume the gameplay generation (one command above), then route the audio via
Release/LFS. Owner gates listed above are his calls — do not decide them.

## Owner rules that apply
- No real person's voice cloned, ever. Archetype matches only.
- Do not ship stand-in voices as the cast.
- Do not add a payment method or billing without the owner (Google Cloud TTS).
