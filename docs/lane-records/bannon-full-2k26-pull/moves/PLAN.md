# Lane (c) MOVESETS + ANIMATIONS — Plan (2026-11-22 ~06:15 EST)

Workdir: `~/workspace/bannon-full-2k26-pull/moves/`. Branch base:
`muse/web-upgrade` @ 4f7b0cd9 (verified 06:0x; re-verify at push time).

## Scope (from coordinator brief, verified against prior lanes)

1. **AnimIT bank**: 11 MotionArea banks in hand locally (111MB),
   5,267 entries, all `--clipbankcheck` clean. Full `--decodebank`
   each, classify skeleton vs facial/camera/object, round (t:4dp
   q:6dp, the #231 standard), land skeleton clips as JSON under
   `assets/moves/2k26/clips-animit/` (same shape as the 97 landed).
   Includes the 72 decoded-but-unlanded clips (completes the 169).
2. **Movesets**: land the already-built full library
   (`bannon-2k26-movesets/out/library/`, 65MB, 676 files) +
   `src/data/moveset2k26.ts` + MovesetBrowser patch + docs.
   PR #278 already landed index/priority (33 verified, 294 ordered);
   this lands the full 673.
3. **MoveSetPatch.jsfb**: decode (536B, local) + fold in.
4. **Proof**: FK verification on converted clips + Blender renders
   of clips posed on real 2K26 GLBs (every driven joint must move).
   In-browser playtest stays with the combat lane.
5. **Land + merge** via Data API (land_bf03.py pattern: blobs one by
   one, checkpointed; trees batched 400 entries like batch_merge.py;
   endpoint merge with one 502 retry).

## Push pattern (proven, NOT snapshot-push)

- Blobs: POST /git/blobs one per file (each ≤ ~1.5MB, well under
  the 25MB blob limit); checkpoint after each; resume-safe.
- Trees: POST /git/trees in ≤400-entry batches chained on base_tree
  (Data API tree build 502s above ~500 entries vs the 73k-entry
  base tree — batch_merge.py lesson).
- One commit per PR (or a few commits on one branch), PR vs
  muse/web-upgrade, verify blobs on origin, endpoint merge.

## Order of work

1. Full decode (background, ~2h) — start first, it gates the clip PR.
2. MoveSetPatch decode (quick) + moveset-library landing prep
   (verify library vs live head: MovesetBrowser.tsx anchors may have
   moved since Nov 20 — re-check anchors before patching).
3. Moveset PR land + merge.
4. Clip PR land + merge (after decode completes).
5. Proof renders + report.

## Counts to report at the end

converted / convertible / unconvertible (with reasons), by bank and
by motion; movesets landed (673); MoveSetPatch effect; PR #s + SHAs.
