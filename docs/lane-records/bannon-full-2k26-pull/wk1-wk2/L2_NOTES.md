# l2 NOTES (resume lane l — WK1/WK2 finish+land). Work from THIS file, not LANE_LOG.

## State inherited
- WK1 29/29, WK2 128/132 converted+textured. Re-rig proven (retarget_wk.py --rigid-fingers).
- Wiring built ~05:03 UTC on head 467dac5d (STALE — head moved; push_pr.py REFUSES on mismatch).
- push_kit: 24 GLBs + 7 tools = 31 files. wiring_repo/ has model_sources + gen + both HTMLs.
- renders_gate/: ONLY Misawa 3 PNGs. Gate batch died mid-frame with (l).
- NO WK branch/PR on origin (coordinator-verified; re-verify by listing).

## Wiring map (build_wiring.py WK dict, 24 GLBs, 10 chars)
- EXISTING: ZENITH (misawa_wk1), GREAT_WHITE_NORTH (nakanishi wk2/wk2b/wk1),
  SLICK_WILLY (inoue wk2 x3), RYUJI_TATSU (tenryu wk2 x2).
- NEW candidates: TAIYO_KEA (x2), KAZUNARI_MURAKAMI (x2), OSAMU_NISHIMURA
  (wk2 x4 + wk1 x2), NAOFUMI_YAMAMOTO (x2), STAN_HANSEN (x2), ARASHI (x1).
- ⚠️ TANAKA NOT WIRED: wk2_015/015_c converted per handoff but absent from
  WK dict + push_kit. Check wk2_rigged for tanaka rigged GLBs; if present,
  add MINORU_TANAKA candidate (verify key absent in live model_sources first).
- PR body claims renders PASS on all fronts incl. Tanaka — PREMATURE, only
  Misawa's 3 PNGs exist. Must actually run gate renders before landing.
- PR body also says "2 flip flags (088, 032)" — 032 = tenryu_wk2b (wk2_032).
  Task brief only mentioned 088. Both are source-geometry FACE-SPREAD.

## Jobs — STATUS ~09:0x UTC — LANE COMPLETE, PR #461 LANDED
1. Gate renders: 78/78 PNGs, QC 0 flagged, eye-check 78/78 PASS.
   WK1 16/16, WK2 fronts 40/40, WK2 alts 22/22. Fixes held (real
   faces, clean chests, clean legs). Minors: Tanaka sternum groove;
   Inoue white-top shoulder creasing; 058_c white-lined coat sleeves
   in T-pose bind.
2. Wiring: built vs 09eb8c99 (745 chars, 26/26 refs, Melissa clean).
   Head was still 09eb8c99 at push time.
3. PR #461: https://github.com/mhvnsnt/Bannon/pull/461 — branch
   muse/wk1-wk2-models @ d9c27538, 38 files, all 38 blobs verified
   on origin. Open, mergeable=true. NOT merged (sweep sequences).
4. Handoff: UPDATED ~09:0x UTC (PR #461 recorded; gate defects;
   SSM blood-artifact evidence). 4 BLOCKED names unchanged.
5. LANE_LOG: complete through the push.
REMAINING FOR OTHERS: SSM ruling (strip blood from wk2_002/013 +
re-render to decide); gap lane builds Akiyama/Taue/Fuchi/Hase;
sweep-5 merges #461.

## Rules
- gh: source ~/workspace/mpersona-scaffold/.env, GH_TOKEN=$GITHUB_PERSONAL_ACCESS_TOKEN. Never print.
- Push transport ≤3MB batches; blobs ≤25MB. Sequential pushes.
- Blender: ~/workspace/bin/blender-4.0.2-linux-x64/blender + XDG_RUNTIME_DIR
  + LD_LIBRARY_PATH fixes (AGENTS.md) under xvfb-run -a.
- Work LEAN: tails/greps only, no full re-reads, checkpoint to this file.
