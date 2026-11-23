# LOOK-CHECK — SmackDown 3/3 shots (2026-11-21 ~02:15 EST)

All three SmackDown shots verified eyes-on. Arena state at every snap:
SMACKDOWN_2K ready:true attached:true, stadium22 + floor62 ready, texmap
true, fog 0.008, far 400, 456 meshes (27 hidden procedural).

## Wide (`2k_smackdown_2k_wide.png`, 2,070,420 B)

- Real 2K19 SmackDown stage + bowl: huge Titantron structure at the far
  end, tiered seating, blue barricades, lighting trusses.
- Ring foreground with test fighters (STICK_UP/GOLEM) + referee.

## Ring (`2k_smackdown_2k_ring.png`, 2,017,240 B)

- Apron clearly reads "SMACKDOWN" repeatedly (white on blue) — the real
  2K19 apron texture. Mat has the circular SmackDown logo.
- Floor is the brown wood-toned 2K floor62 texture.

## Bowl (`2k_smackdown_2k_bowl.png`, 1,977,535 B)

- **ORIENTATION DECISIVE:** camera [0,14,26] → [0,6,−30]; the stage is
  centered on the −Z axis, bowl tiers wrap ±X, entrance corridor runs
  stage→ring along −Z and is CLEAR of fans. **The 2K stage is at −Z at
  rotation 0 — the −90° rotation is DROPPED** (it would break alignment).
- Apron "SMACKDOWN" text visible from above; upper bowl shows
  green-tinted tiers.

## Known gaps (honest, documented in the landing doc + PR body)

1. Titantron is BLACK in all shots (brick preset table: `screen:null` —
   tron content not wired). Follow-up, not a blocker.
2. Stage area is dark (2K arena lights don't drive the scene; Bannon's
   lights do). Follow-up.
3. Crumpled beige untextured drape meshes near the stage (the 5.6% PBR
   fallback — texmap covers 94.4%). Follow-up (ship the _r/_g/_p maps).
4. Crowd is procedural (PR #177 fans) — Job 1 replaces them with real
   2K26 Audience bodies when the bodies + textures land.

## Verdict

The arena geometry + textures are the real 2K19 files, attached and
rendering correctly in Bannon. The SmackDown preset PASSES the look-check.
Remaining: RAW_2K, WRESTLEMANIA_2K, NXT_2K + baseline (capture chain
running), then the bowl-contract edit + regression capture, then land.
