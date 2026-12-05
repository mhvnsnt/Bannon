# PS-6: hair-chain copy + graft_hair.py double-graft guard

Part-swap program, lane PS-6. Two commits: the guard first, the chain
copy second. Base: `main` (web-upgrade was merged into main and deleted
in sweep 5; #511 PS-3 is merged; every file touched here is
byte-identical between the PS-3 branch head and main).

## What it does

**Chain copy (CUSTOMIZE v1.4.0, BODY_MORPHS v1.3.0).** When a swapped
hair mesh weights a simulation chain (J_Hair / J_Hair_b / Hair_b* —
the per-attire extras the universal rig appends after the 175-joint
core), the donor's chain is copied into the target skeleton BEFORE the
remap, in both bricks, so the hair binds to the copied chain and bends
instead of riding the head rigidly. Closes the PR #268 follow-up.
Chain-less hair (bob, buzz) keeps the J_Head fallback.

- Copy is per-bone: a target that owns part of the chain gets only the
  bones it lacks (Melissa → Astrid: 45 of 187; the shared 142 bind to
  Astrid's OWN chain bones).
- Flipped-frame donors copy too: all long-hair donors measured are in
  the raw converter's flipped frame (J_Head bind y~0.40 vs canonical
  y~1.78; the flip is a 180° rotation about Z through the hips,
  verified numerically to 0.1mm). The frame check derives the flip
  from the J_Head pair and verifies it against J_Neck; a donor in
  neither frame falls back and the swap still succeeds with rigid hair.
- Each copied bone's inverse bind matrix is recomputed from its actual
  world bind in the target skeleton — exact at bind for full AND
  partial copies (an earlier conjugation approach displaced Astrid's
  deep-segment locks by metres; the recompute fixed it).
- One chain active at a time; re-swap / `removePart` remove the old
  chain first (tail-mismatch safe). `setPart` resolves with
  `chainCopied` / `chainFallback` / `chainFrame`; `swapHair` attaches
  the same to the mesh's `userData._psChain`.

**Graft guard (`tools/customize/graft_hair.py`).** The offline hair
graft is generalized (was Pablo-only, hardcoded paths, not in the
repo) and now refuses to append a second hair mesh: exits 2 and
writes nothing when the target already carries a scene-reachable
hair mesh; `--replace` strips the old hair first. Regression test
27/27 pass, including the real Pablo v2 file.

## Proof

- `docs/2k26-customize/PS6-HAIR-CHAIN-PROOF.md` + 16 renders in
  `docs/2k26-customize/renders/ps6-*.png` (all eye-checked by the lane).
- Chain case (Melissa → Albert): 187 bones copied, frame flipped,
  175→362 bones, no duplicates; single-lock bend 10.1cm max; whole-mane
  swing 267/407 sampled verts >5mm, mean 2.9cm. The bind vs
  bent-roots side pair is the visible proof.
- Harness: 210 passed, 9 failed — the 9 are the PS-2 baseline
  pre-existing catalog-data failures, zero regressions. 50 PS-6 checks.
- Full PS-3 suite re-run against these bricks: 23/23 OK (HAIR now
  copies the Bret chain on all four HAIR slots; non-hair slots
  untouched).

## Known limits (in the docs, not hidden)

- `_fitTo` scales hair geometry to the target head but chain bones are
  NOT scaled (~1cm pivot slide under bend at 5% scale differences).
- A taller CANONICAL donor (head >5cm off, no flip) falls back to
  rigid hair.
- Nothing in the engine DRIVES the chain bones in-game yet — the proof
  bends them by hand; a live chain driver is future work.
- The canonical-frame COPY path and the non-canonical fallback are
  harness-covered only (no such donor exists in the asset set).

## Files

- `tools/bricks-2k26/BANNON_CUSTOMIZE.html` (v1.4.0) + engine splices
- `tools/bricks-2k26/BANNON_BODY_MORPHS.html` (v1.3.0) + engine splices
- `BANNON_v150.html`, `BANNON_v150.src.html`
- `tools/customize/harness.cjs` (50 new PS-6 checks)
- `tools/customize/graft_hair.py` (new), `tools/customize/test_graft_hair_guard.py` (new)
- `docs/2K26-CUSTOMIZE.md`, `docs/CUSTOMIZE-API.md`,
  `docs/2k26-customize/PS6-HAIR-CHAIN-PROOF.md` (new), 16 renders

Do NOT merge — sweep coordinator owns the merge order.
