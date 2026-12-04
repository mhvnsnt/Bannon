# Bannon VPW2 batch decode — Lane 1 (retry) record

Date: 2026-11-22. Retry: the first Lane 1 attempt was lost to a runtime restart
drain with no result delivered — but its work survived on disk (1,464 clips
already decoded in `~/workspace/bannon-vpw2-batch/clips/`, no manifest written).
This retry resumed from that state, finished the batch, and then re-verified
every output on disk so the manifest covers all 6,291 clips.

## Result: 6,291 / 6,291 decoded and verified — 0 failures

- **Decoded this run:** 4,812 new clips (run_batch.py, ~15 min)
- **Resumed from attempt 1:** 1,464 clips (already on disk, NOT re-decoded; verified by the full re-verify pass below)
- **Prior lane (15):** copied verbatim from `bannon-all-clips-100/vpw2-clips/`, NOT re-decoded; byte-identical (sha256 match 15/15)
- **Total on disk:** 6,291 JSONs in `~/workspace/bannon-vpw2-batch/clips/` (109 MB; whole lane dir 111 MB)
- **Total animation:** 153,300 frames @ 60 fps = 42.58 minutes
- **Kinds:** 4,813 move / 1,478 system
- **Named moves:** 1,562 of 6,291 have a name/category from `editmoveid.s`
  (1,562 named file_ids in that table). Top categories: Front Strong Grapple A
  (185), Strong Strike (125), Front Grapple Specials (92), Combo Strikes (85),
  Introduction Taunts (72), Irish Whip Grapple (67).

## How it was verified

Two passes, same `verify()` (in `run_batch.py`):

1. **Decode-time verify** (run_batch.py): every newly decoded clip checked as
   it was written. This run: ok 4,827 / fail 0 (4,812 new + 15 prior copies).
2. **Full re-verify pass** (`verify_all.py`, log `verify-all.log`): every one
   of the 6,291 output JSONs on disk re-checked against its source NPY,
   because the 1,464 attempt-1 clips had been skipped by the resumable runner
   and never got a manifest record. Result: **total 6,291, passed 6,291,
   failed 0, missing outputs 0.**

Per-clip checks (recorded per clip in `vpw2-manifest.json`):
- key count == source NPY frame count == bank manifest nframes; dur == nframes/60
- every joint value finite (0 non-finite anywhere)
- bone rigidity (FK check): max |bone length − REST| over all bones × frames
  **worst 0.000147 m** (limit 0.001 m)
- floor: min foot Y ≥ −0.001 m (no clip below floor)
- rotation unwrap continuity: max per-frame unwrapped rotation jump
  **worst 151.88°** (limit 180°)

Spot checks (from the manifest):
- Frog Splash 0x2FED (prior lane): 15f, bone dev 0.000099 m, max rot jump
  42.89° (RightHand), pelvis Y 0.969 → 2.62 m. Pass.
- Superplex 0x2C25 (40f) + receiver 0x2C26 (45f), Moonsault 0x2FDE (14f),
  Shooting Star 0x2FE3 (13f): all pass, bone dev ≈ 0.0001 m.
- The prior lane's No Mercy cross-check for Frog Splash (0.02 m/frame) was
  that lane's proof; this lane re-verified the Frog Splash JSON against its
  own VPW2 source NPY (above) and confirmed the file is a byte-identical
  copy of the prior lane's output. The No Mercy comparison was NOT re-run.

## Retarget / skeleton

- Converter: `bannon-all-clips-100/vpw2_to_bannon.py`
  (aki_to_bannon v3.1 adapted for VPW2, stance reference 1A92, 10f,
  OM-y mean 43.2). VPW2 skeleton FK'd onto the 18-joint Bannon rig
  (pelvis, spineLow, spineMid, chest, neck, head, shL/R, elL/R, haL/R,
  hipL/R, knL/R, ftL/R). Root: OM-y pelvis height rides the whole body;
  OM-x/z dropped (v1) — see converter header.
- **Quaternions:** there is no quaternion to verify directly. Clip JSONs
  carry joint POSITIONS, not quaternions, and the source is int16 rotation
  channels. The honest equivalent checks are the bone-rigidity test above
  (FK output holds bone lengths to ≤0.000147 m) and the rotation-unwrap
  continuity test (worst 151.88°/frame, no flips). Both pass on all 6,291.

## What failed and why

Nothing. 0 decode errors, 0 verify failures, 0 missing outputs, 0 missing
sources. The source bank (`bannon-big-batch/vpw2/bank`, western-heart
teardown/virtual-pro-wrestling-2/animations @ fd055e8b) was complete
(6,291 NPYs) so no re-download was needed.

## What is still blocked / not done

- **NOT pushed to any repo.** Per task instruction: connector is text-only,
  binaries need a git-authed machine. Batches are prepared in the workspace
  only — `clips/*.json` + `vpw2-manifest.json` + this record. Landing them
  in Bannon (or western-heart) needs a git-authed push; no PR was opened.
- **No in-engine wiring.** JSONs are Bannon-rig clips on disk; nothing here
  wires them into the Bannon engine, moveset creator, or Arcade. That is
  downstream work.
- **Known converter limitation (v1):** OM-x/z root translation is dropped —
  clips ride on OM-y pelvis height only. Lateral root travel is not in the
  JSONs. If the engine needs true root motion, the converter needs a v2.
- **Unnamed clips:** 4,729 clips have no move name (not in editmoveid.s) —
  they are identified by file_id / anim_id only.
- **First-attempt log lost:** the lost attempt's run log is gone (its
  batch-run.log was empty); only its 1,464 output files survived. Those
  files are now verified and recorded by the full re-verify pass, so
  nothing is unaccounted for.

## Files

- `~/workspace/bannon-vpw2-batch/clips/` — 6,291 clip JSONs
  (`VPW2_<file_id>.json`; 2C26 receiver is `VPW2_2C26_RECV.json`)
- `~/workspace/bannon-vpw2-batch/vpw2-manifest.json` — per-clip records for
  all 6,291 (source, converter, total/passed/failed, worst bone dev,
  worst rot jump, per-clip verify info, done_by)
- `~/workspace/bannon-vpw2-batch/run_batch.py` — decode runner (resumable)
- `~/workspace/bannon-vpw2-batch/verify_all.py` — full re-verify pass
- `~/workspace/bannon-vpw2-batch/batch-run.log` — decode run log
  (`this run: ok 4827 fail 0 skipped(existing) 1464 prior-copied 15`)
- `~/workspace/bannon-vpw2-batch/verify-all.log` — re-verify log
  (`total 6291 passed 6291 failed 0 missing 0`)
- `~/workspace/bannon-vpw2-batch-decode.md` — this record
