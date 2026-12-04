2K26 models batch 2 (lane (b)4, full 2K26 pull program): 19 new textured
character GLBs + wiring — the 14 female-referee stock models from
bakedfile01 (260_Referee_F_*/261_Referee_F_2_*) that the first pass never
pulled, plus 5 pre-extracted finds (Goldust, Daniel Garcia, Eddie Guerrero
Summerslam 2005, Shawn Michaels Survivor Series 1997, Kelly Kelly 2K26
stock backport).

What changed:
- 19 NEW GLBs under assets/models/2k26/ (all textured with real .tex
  colour): 14 female-ref base models + Goldust (the show-me lane's
  verified GLB — eye-checked, shown to Mars) + Daniel Garcia (JOEMASHUPS
  mod, 175-joint 2K26 rig, 1.979m) + Eddie Guerrero SS2005 (foste
  backport, 279-joint) + Shawn Michaels SS97 (foste backport, 209-joint)
  + Kelly Kelly 2K26 stock (foste backport, 209-joint).
- src/data/model_sources.json: 223 -> 241 characters (+18 new; Kelly
  Kelly gets the backport as ring2 "2K26 Stock" — her JOEMASHUPS mod
  stays the default: 336,932 tris vs the backport's 73,139).
- BANNON_v150.html + BANNON_v150.src.html: library 474 -> 493 pairs,
  defaults 234 -> 252, alts 68 -> 69 (Kelly's ring2); bricks regenerated
  from the merged JSON (structural append — every existing row preserved).
- assets/models/2k26/index.json: 57 -> 71 characters (+27,744,468 bytes,
  +224,705 tris) — the 14 STOCK female refs only; the 5 pre-extracted
  are mods/backports and stay out of the stock index (wave-lane pattern,
  same as Kelly's existing mod GLB).
- The 2 stale index entries from the first pass (cody_rhodes +
  cm_punk default_attire) were already fixed by PR #366 — verified live:
  the index bytes/md5 match the repo blobs exactly. Nothing stale left.

Verification:
- Gate A0-A8 PASS on all 19 (verify-gate-new-report.json, run 2 — re-run
  after swapping in the show-me Goldust GLB).
- Retarget proof: the conjugation retarget (T_g = B_g^-1 . B_r . T_r .
  B_r^-1 . B_g) verified numerically on ALL 19 before any posed render —
  max 0.040 deg / 0.0000 m across all 60 pose bones each (the raw-
  converter rest-frame mirror: direct pose application mangles these
  GLBs, so every posed render goes through the retarget).
- Renders: 25 bind renders (14 refs front + 5 prex front+3/4 + Kelly mod
  comparison) + 24 posed renders (idle front for all 19 + 3/4 for the 5
  prex, real 2K26 idle frame via the retarget), all eye-checked —
  textured, full outfits, no grey clay.

Known state (not a defect): the female-ref base models wear their npc
outfit atlas (striped shirt torso; arms/legs map to the atlas's skin
regions) — the separate ref tops/bottoms/shoes attire meshes are a
follow-up, not part of the base-model pull. Same treatment as the
already-landed referee_f_10 (PR #366).

Build scripts: bannon-full-2k26-pull/models/build_wiring2_b4b.py,
render_new_bind.py, render_posed.py, verify_retarget_batch.py.
