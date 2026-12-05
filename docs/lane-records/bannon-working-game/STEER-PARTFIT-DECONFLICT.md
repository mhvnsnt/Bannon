# STEER — part-fit decode deconfliction + parent routing (2026-11-23 ~09:12, from main agent)

## Part-fit decode vs PS-1 — reconciled
The part-fit decode lane (b5347006, REPORT.md in ~/workspace/bannon-partfit-decode/) half-overlaps PS-1's completed work. Reconciliation:
- PS-1's CASBodyAdjustments decode is canonical. Do NOT re-run decode_jtables.py against bf01/bf02/bf03/bf50/bf52 — those are done.
- The decode lane's NEW contributions: FNV-1a-64(lowercase full path) hash scheme (verified 200/200 on bf01 + 3/3 CAS paths), the 8,850-row adjustments grid (59 bodies x 10 regions x 15 targets, f4 = weight, portable to Bannon), 12-region body-morph key map, CorrelationControl (110 groups, 2 conflict domains x 16 layers).
- Remaining decode value: the 11 jtables NOT in hand (STITCH + FULLBODY_BLEND first), extractable once the DODI copy lands. (k2) bf03 lane is released from the hash list — its value is the 10 missing jtables, not geometry.
- PS-4 stays HELD until the first Body_Morph hash resolves (bf100/fg-02, gated on the Oracle expansion).

## Corrections to the coordinator's flags (stale — do not re-raise)
- Animal fold is DECIDED (Mars 2026-11-23 05:28): THE_ANIMAL folds into ROAD_WARRIOR_ANIMAL. Fix-up owed after #481 merges (fold + NWA/2K23 reorder + entrance re-graft from the follow-up lane's final ring GLB).
- Crush re-render program is RUNNING (spawned ~08:01, coordinator 1fec091f) — crush (412 audit GLBs + landing re-check) + poke-through (skin phasing through clothes, game-wide). Do not re-spawn.
- 150k tri budget: already put to Mars with the v3 link (~07:17); pending his phone test.

## Parent routing
- M_Head trailing face morphs (G4): route to the converter lane when it next runs.
- Facial-hair correction (PS-1): GOATEE 53 + MUSTACHE 43 + SIDEBURNS 26 = 122 entries — the donor pool to check FIRST for any future beard work (check mesh-vs-texture nature first; PS-7 brief must carry this). Note: Black Reign v3 already shipped with the CM Punk goatee texture; this is for future lanes.
- Tool-owner flags (unchanged): measure.py YOBJ subNN fix, smooth_skin.py renormalize, vector_check.py 6-type dtype fix, gate_one.py A2-* exclusion, WS7 converter fixes (uv_count + far-weight strip), A11(b)-for-retarget, A2 probe fix, referee-base UV defect.

## Program state at handoff (~09:12)
- W4 COMPLETE (45/45). PR #486 open + mergeable (24 Edge 2K19 mods, universal rig). Coordinator done; zero lanes running. Next spawns gated on #483 merge (PS-3 FIRST, then PS-6 + PS-8) and #473 merge (doc_frank follow-up, then W7/W8/W9).
- Head is now cc12d566 (Bucket C, 2026-11-23T13:16:15Z). Sweep 5 has NOT landed.
- Rate limit hit twice today (2nd 403 at 12:22 UTC, reset 13:16 UTC). Push phases need quiet windows; <500 pause rule holds.
