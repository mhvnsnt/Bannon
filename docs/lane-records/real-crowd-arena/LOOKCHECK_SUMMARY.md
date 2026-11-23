# Look-check summary — BANNON_ARENA_2K capture campaign (2026-11-21)

Eyes-on verdicts on every verified shot. All shots are Bannon itself
(Playwright + SwiftShader, canvas readback). Detail per preset in
LOOKCHECK_SMK_ALL.md, LOOKCHECK_WM.md, LOOKCHECK_NXT.md.

## Verified: 8 shots, 3 presets

| preset | wide | ring | bowl | verdict |
|--------|------|------|------|---------|
| SMACKDOWN_2K | ✓ | ✓ | ✓ | PASSES — real 2K19 SmackDown stage + bowl; apron reads SMACKDOWN (white on blue); bowl wraps ±X, stage at −Z, entrance corridor clear. State at snap: ready:true, stadium22 + floor62, texmap true, fog 0.008, far 400, 456 meshes (27 hidden procedural). |
| WRESTLEMANIA_2K | ✓ | ✓ | ✓ | PASSES — giant gold WRESTLEMANIA lettering, huge circular screen/sun, gold + purple, ramp stage→ring; apron reads WRESTLEMANIA (gold on dark); ceiling truss rig overhead; side screens textured. State: ready:true, all 3 GLBs, texmap true, fog 0.006, far 400, 449–451 meshes (27 hidden). |
| NXT_2K | ✓ | ✓ | ✗ | PASSES (2/3) — real 2K19 NXT TakeOver stage (black + yellow/gold); apron reads "NXT 2K" (yellow on black). State: ready:true, entrance18 + floor62, texmap true, fog 0.010, far 400, 315 meshes (27 hidden). Bowl never taken (browser died mid-run). Ring PNG verified; its manifest metadata is bogus (browser died during the info evaluate) — annotated in capture_2k.json, re-take owed. |

## Not captured (environment, not brick)

- **RAW_2K 0/3** — two runs failed: (1) the harness race (brick not yet
  loaded when the preset switched — fixed with the 1200 s brick-wait +
  fail-fast); (2) browser OOM-killed mid-boot. RAW's attach (stadium29)
  is NOT live-verified: two lightweight probe attempts
  (probe_killswitch.cjs) were killed by a VM reboot (attempt 1, ~24 min
  in, brick never loaded) and a runtime restart (attempt 2, 8 min in,
  never reached menu) under load 40–60. RAW uses the same attach path
  and GLB format as the three proven presets; live verification owed.
- **Baseline 0/2** — browser died before the first shot (chain 2).
- **NXT bowl** — browser died mid-run (chain 2).

The capture VM was brutally contended through the whole campaign: load
oscillating 1.5 → 55, free RAM often 135–300 MB, 2 VM reboots, multiple
runtime restarts, 5 OOM kills during chain 2 alone. The incremental
manifest + per-shot PNGs are why 8/9 attempted shots survived.

## Defects / gaps found by the look-check (all in the PR + ARENA_2K.md)

1. Titantron BLACK in all shots (preset table `screen:null` — tron
   content not wired). Follow-up.
2. Stage area dark (2K arena lights don't drive the scene).
3. Crumpled beige untextured drape meshes near the stage (the 5.6% PBR
   fallback — texmap covers 94.4%).
4. Crowd is procedural (PR #177 fans) — Job 1 replaces them with real
   2K crowd models.
5. Black/white striped rectangular object on the mat in ALL THREE WM
   shots — persistent, in the scene, cause untraced (possibly the WM
   mat logo texture failing or a misplaced mesh).
6. NXT has NO stadium bowl (preset = entrance18 + floor62 only) —
   background beyond the stage is dark/empty. Honest to the source
   files; flagged as a preset gap.
7. Long yellow bar spanning the frame at stage height in NXT shots
   (possibly a truss/light bar from entrance18 at an unexpected
   scale/position).

## Bowl orientation — DECIDED: NO rotation

The SmackDown bowl shot (camera [0,14,26] → [0,6,−30]) shows the 2K
stage CENTERED on the −Z axis with bowl tiers wrapping ±X and the
entrance corridor running stage→ring along −Z. The WM bowl shot
confirms it. The 2K stage is at −Z at rotation 0. The arena/crowd
lanes' "−X opening" claim was WRONG. The proposed −90° rotation is
DROPPED — rotating would move the stage to +X and BREAK the correct
alignment.

## Mislabeled evidence deleted

Chain 1's RAW run shot BUC and labeled it RAW_2K (the brick race).
All 3 mislabeled PNGs were DELETED. The manifest holds only verified
shots with PNGs on disk.
