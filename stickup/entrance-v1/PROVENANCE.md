# Provenance: Stick-Up entrance v1

- **Model:** `assets/models/STICKUP_repaired.glb`, sha256 886c8804…f922, loaded in three.js with the kit's skin and arm fixes (render_report: 58 bones, 23 tracks bound). Opponent: `NPC_FINXSSE.glb` (STAND-IN).
- **Clips:** GRAFSTANCE, WALK, DANCING_RUNNING_MAN, ZONE_CLIMB_A, and INJURED_HURTING_IDLE, all game bakes from this repo. The taunts (finger guns, crucifix, kiss, dread whip) and both finishers are procedural poses keyed to the beat grid (`sources/render/shots_su.ts`).
- **Music:** `stickup/audio/stickup_video_cut.mp3`, sha256 0483ef8d…42cd, the owner-supplied 50 s cut of "Out My Body" (GMG JackBoy), committed by the owner's Muse/Ashes lane in 23e3a9d.
- **Beat grid:** `stickup/audio/stickup_beats.json` (266 beats, 133 BPM, cut ends at 50.051 s).
- **Billing text:** `stickup/STICKUP_CHARACTER_CARD.md`.
- **Graphics:** drawn in code by `sources/post/gfx_su.py` (PIL/numpy). Fonts: Anton and Oswald, SIL OFL 1.1 (license files are included).
- **Tools:** three.js 0.186, Vite 8, playwright-core with headless Chrome (SwiftShader), Python 3 with Pillow and numpy, ffmpeg (libx264 CRF 20, AAC 192k).
- **Frames:**
  - 7 shots reused from the Oct 8 run (S1C, S2C, S3C, S4A, S4C, S4F, S5).
  - 13 shots plus 2 card stills rendered on Oct 14.
  - No earlier work was regenerated.
- **Reference ("existing Stick-Up video"):** `mhvnsnt/pocket-studio:.videos-backup/game-bannon-stickup.mp4`, commit 4433f36, sha256 5e450276…dccb. It's 480x270 at 25 fps and 50.04 s long. Its cuts fall at 3.64 s and 48.04 s:
  - 0–3.6 s: a title card (BANNON / STICK-UP / the taglines / Americus, Georgia - 6'1" - 155 lbs);
  - 3.6–48 s: one continuous vertical mobile gameplay capture in the ring;
  - 48–50 s: an end card, "STICK-UP / VERIFIED GAMEPLAY FOOTAGE".

  v1 follows the same arc (billing card, then the in-ring action, then the end card) and renders it as a real-rig arena entrance. Stills from it are in `reference/`.
- **SHA-256 of the deliverables:** SHA256SUMS.
