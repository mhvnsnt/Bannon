# LOOK-CHECK — WrestleMania 2/3 shots (2026-11-21 ~03:15 EST)

Arena state at every snap: WRESTLEMANIA_2K ready:true attached:true,
stadium11 + entrance105 + ceiling07 ready, texmap true, fog 0.006,
far 400, 449 meshes (27 hidden procedural).

## Wide (`2k_wrestlemania_2k_wide.png`, 2,183,402 B) — VERIFIED

- Giant gold "WRESTLEMANIA" lettering across the stage, huge circular
  screen/sun element center-stage, gold + purple WM colour scheme.
- Entrance ramp stage→ring, crowd parted around it; truss towers both
  sides; bowl tiers visible. Unmistakably a WrestleMania arena — the
  real 2K19 WM stage. PASSES emphatically.

## Ring (`2k_wrestlemania_2k_ring.png`, 2,134,944 B) — VERIFIED

- Apron reads "WRESTLEMANIA" repeatedly (gold on dark) — the real 2K19
  WM apron texture. Gold stage + circular element + ramp in background.
- **Defect noted:** a black/white striped rectangular object lies on the
  mat between the fighters in BOTH the wide and ring shots (persistent
  across shots, so it's in the scene, not a capture glitch). Possibly
  the WM mat logo texture failing, or a misplaced stage-dressing mesh.
  Minor — the arena geometry + apron + stage are all correct — but
  flagged honestly for a follow-up look.

## Bowl (`2k_wrestlemania_2k_bowl.png`, 2,250,035 B) — VERIFIED

- Full WM stadium from above: gold stage + lettering, the ceiling truss
  rig (arceilinglight00007) overhead, bowl tiers wrapping around, ring
  at bottom-center with WM apron text, ramp stage→ring with the crowd
  parted around it.
- The SIDE screens show WM graphics (textured) while the main Titantron
  is black — so some screens carry textures and the main one doesn't
  (the `screen:null` gap is specific to the main tron).
- **Stage at −Z confirmed again** for the WM preset (far end, centered).
- Striped mat artifact visible on the mat again (same as wide/ring).

## Verdict: WrestleMania 3/3 PASSES.
