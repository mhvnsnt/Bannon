# LOOK-CHECK — 2k_smackdown_2k_wide.png (first in-Bannon 2K arena shot)

**Shot:** `stage/evidence/2k_smackdown_2k_wide.png` (2,012,455 B, 2026-11-21
~01:41 EST). Camera WIDE [0, 5.2, 9.5] → [0, 2.2, −8]. Arena state at snap:
SMACKDOWN_2K ready:true attached:true, stadium22 + floor62 ready, texmap
true, fog 0.008, far 400, 456 meshes (27 hidden procedural).

## What I see (own eyes)

- Ring foreground: yellow ropes/turnbuckles, two test fighters
  (STICK_UP green/yellow, GOLEM pink) + referee, circular mat logo.
- A HUGE black Titantron/stage structure at the far end, trapezoid screen
  with white frame + blue panels below. This is the 2K19 SmackDown stage.
- Tiered bowl seating around (brown/dark), blue ringside barricades,
  lighting trusses top-left.
- Crowd: colorful blocky procedural fans (PR #177) — expected; Job 1
  replaces them with real 2K26 Audience bodies.

## Verdict vs real 2K19 SmackDown

- **Geometry is the real 2K19 arena** — stadium bowl + stage structure read
  as a genuine WWE arena, not Bannon's procedural set. The attach works.
- **Gaps visible:** (1) Titantron is BLACK — no SmackDown logo/content
  (the brick's preset table has `screen:null` for all presets; tron
  content is not wired). (2) The stage area is dark — the 2K arena's own
  lights don't drive the scene; Bannon's lights do. (3) Bowl textures
  read muted/brown (texmap 94.4% — could be lighting, could be mapping).
  (4) Crowd is procedural (Job 1).
- These gaps are HONEST (documented in the landing doc + PR body), not
  blockers: the geometry + textures are real 2K19 files, and the brick
  is the delivery vehicle. Tron content + arena lighting are follow-ups.

## Bowl orientation — the −90° rotation is ON HOLD

The wide camera looks from +Z toward −Z, and the 2K stage is CENTERED in
the frame — i.e. the stage appears to be on the −Z axis ALREADY at
rotation 0. That contradicts the arena/crowd lanes' claim that the bowl
opening faces −X at rotation 0. If the stage is already at −Z, rotating
−90° would move it to +X and BREAK the alignment.

**Do NOT apply the rotation until the BOWL shot (high wide) settles the
orientation definitively.** The bowl shot + ring shot are the next captures.
If the bowl shot confirms the stage at −Z, the rotation is DROPPED (the
contract — bowlObject/getBowlTransform — still lands, it's zero-risk).
