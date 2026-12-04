# LOOK-CHECK — NXT 2/3 shots (2026-11-21 ~04:05 EST)

Arena state: NXT_2K ready:true attached:true, entrance18 + floor62 ready,
texmap true, fog 0.010, far 400, 315 meshes (27 hidden procedural).

## Wide (`2k_nxt_2k_wide.png`, 2,047,630 B) — VERIFIED

- Real 2K19 NXT TakeOver stage: black + yellow/gold, big black Titantron
  (black screen — `screen:null` gap, same as SmackDown), yellow accent
  panels, entrance ramp.
- Mat says BANNON (the floor62 GLB is shared; the mat texture is Bannon's
  own — the show-specific branding is on the apron, see ring shot).
- **No bowl:** NXT_2K = entrance18 + floor62 only (no stadium GLB in the
  preset), so beyond the stage the background is dark/empty and the crowd
  is floor-only. Honest to the source files — the 2K19 NXT arena payload
  has no stadium geometry. Flagged as a preset gap, not a defect.
- A long yellow bar spans the frame at stage height (possibly a truss /
  light bar from entrance18 rendering at an unexpected scale/position).
  Noted for a follow-up look.
- Crumpled beige untextured drape meshes above the stage (PBR fallback,
  same as SmackDown).

## Ring (`2k_nxt_2k_ring.png`, 2,043,548 B) — VERIFIED VISUALLY

- Apron reads "NXT 2K" repeatedly (yellow on black) — the real 2K19 NXT
  apron texture.
- The PNG is good, but its manifest metadata is bogus: the browser died
  during the ring shot's info evaluate (load 55), so the manifest entry
  is `{"__err": ...}`. RE-TAKE the ring shot in the final cleanup run
  for a clean record (the PNG itself is already verified).

## Bowl — NOT TAKEN

The run FATAL'd on the bowl snap's first evaluate (browser dead — same
load-55 event). The snap() function now catches per-shot failures (so a
dead browser records failures instead of FATALing the run). Re-take in
the final cleanup run.
