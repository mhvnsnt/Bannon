# PS-6 HANDOFF — hair-chain copy + graft guard

**PR #514** (open + mergeable, base `main`, head `4b17555752e0`) —
https://github.com/mhvnsnt/Bannon/pull/514 — **do NOT merge** (sweep
coordinator owns the merge order).

## For the next lane (PS-7 / PS-8 / PS-9)

- **The chain copy lives in both bricks.** `BANNON_CUSTOMIZE.setPart`
  (v1.4.0) and `BANNON_BODY_MORPHS.swapPart` (v1.3.0) each have their
  own `_copyHairChain` / `_removeHairChain` / `_bindPosFromInverse`
  (mirroring the existing duplication). If you change the algorithm,
  change BOTH and re-run both proof batches (`chain` + `swaphair`).
- **The result fields:** `setPart` resolves with `chainCopied`
  (names), `chainFallback` (reason or null), `chainFrame`
  (`'canonical'|'flipped'|null`). `swapHair` puts the same on the
  attached mesh's `userData._psChain`. A fallback is never a failure.
- **The chain record** is on `f.model.userData._psHairChain`
  (`{ meshName, bones, baseCount, skeleton }`). Removal only truncates
  when the tracked bones are exactly the skeleton tail.
- **The frame check** (in `_copyHairChain` step 4) is the thing to
  understand before touching the copy: canonical vs flipped (180°
  about Z through the hips, C from the J_Head pair, verified on
  J_Neck). The IBM is RECOMPUTED from the actual world bind (step 6)
  — do NOT "simplify" it back to copying/conjugating the donor IBM;
  that displaced Astrid's locks by metres (see REPORT.md).
- **The proof** re-runs with `node proof/shoot-ps6.cjs --batch=all`
  from this workdir (bricks re-extract from the workdir HTMLs on every
  run). Harness: `node tools/customize/harness.cjs` — expect 210/9
  (the 9 are the PS-2 baseline catalog failures). Guard test:
  `python3 tools/customize/test_graft_hair_guard.py` — expect 27/27.
- **Coverage gaps to know about:** the canonical-frame COPY path and
  the non-canonical fallback are harness-covered only (no such donor
  in the asset set). If a canonical long-hair donor or a neither-frame
  donor turns up, add a browser case.
- **The live chain driver is the big open item:** nothing drives the
  chain bones in-game yet. The proof bends them by hand
  (`ps6BendChain` / `ps6BendRoots` in `proof/ps6-proof.js`).

## Workdir

`~/workspace/bannon-working-game/part-swap/ps6-hair/`
- `REPORT.md` (this lane's full report), `BRIEF.md` (the brief),
  `BANNON_CUSTOMIZE.html`, `BANNON_BODY_MORPHS.html` (edited bricks),
  `tools/customize/` (graft_hair.py, test, harness),
  `docs/` (updated docs + PS6 proof doc), `proof/` (shooter + proof
  page), `renders/` (16 ps6 renders + ps3 regression renders),
  `api_tree/` (main @ 26d1c985 bases + spliced engines),
  `fetch_base.py` / `splice.py` / `api_push.py` / `create_pr.py`
  (the push pipeline, base `main`), `COMMIT_MSG_*.txt`, `PR_BODY.md`.
- `assets/` + `node_modules/` are symlinks into `../ps3-fit/`.
- `proof-assets/pablo_goldust_blackreign_v2.glb` — the chain-less
  donor (copy of the Pablo v2 file).
