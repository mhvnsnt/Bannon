# PS-6 REPORT — hair-chain copy + graft_hair.py double-graft guard

**Lane:** PS-6 (subagent session `03c7e7c1-9515-421d-932d-92080b5101d3`) ·
**Date:** 2026-11-23 ~16:33–17:30 EST · **Status:** DONE — PR #514 open + mergeable

## Result

**PR #514** — https://github.com/mhvnsnt/Bannon/pull/514
- Branch `muse/partswap-ps6-hair` @ `4b17555752e0c7e1a516c030f1c41877f2224024`
- Base `main` @ `26d1c98587faeba748a66007bb1db0b2ac1281f6`
- 2 commits, 26 files, +3067/−32, mergeable: true (mergeable_state
  "unstable" = checks pending, not a conflict). **Do NOT merge** — the
  sweep coordinator owns the merge order.
- Commit 1 (guard): `63c06e740e55` — graft_hair.py + regression test.
- Commit 2 (chain): `4b17555752e0` — bricks + engines + harness + docs
  + proof doc + 16 renders. All blobs verified on origin (2/2 + 24/24).

## What was built

**1. The graft guard (FIRST, per the brief).** `tools/customize/graft_hair.py`
was a Pablo-only script with hardcoded paths, NOT in the repo. It is now
generalized (required `target` + `hair`, `--out`, `--replace`,
`--head-joint` by name or joints-list index, `--hair-mesh`,
`--backup`/`--no-backup`) and refuses to append a second hair mesh:
exit 2, writes nothing, names the existing hair meshes, says to use
`--replace` (which strips the old hair nodes first — detach from
parents' children lists, no index shifts; orphaned node + mesh remain
as valid glTF dead bytes). **Regression: 27/27 pass**
(`tools/customize/test_graft_hair_guard.py`), including the real Pablo
v2 file (second graft refuses, target byte-identical; `--replace`
strips and re-grafts, exactly one reachable M_Hair).

**2. The chain copy (both bricks).** When a swapped hair mesh weights
a simulation chain (J_Hair / J_Hair_b / Hair_b*), the donor's chain is
copied into the target skeleton BEFORE the remap — in
`BANNON_CUSTOMIZE.setPart` (v1.3.0 → 1.4.0) and
`BANNON_BODY_MORPHS.swapPart` (v1.2.0 → 1.3.0), mirroring the existing
duplication. The hair binds to the copied chain and bends instead of
riding the head rigidly. Closes the PR #268 follow-up. Chain-less hair
keeps the J_Head fallback.

- Copy is per-bone: a target that owns part of the chain gets only the
  bones it lacks (Melissa → Astrid: 45 of 187).
- Flipped-frame donors copy too (see below).
- Each copied bone's IBM is recomputed from its actual world bind in
  the target skeleton (see below).
- One chain active at a time; re-swap / `removePart` remove the old
  chain first (tail-mismatch safe). `setPart` resolves with
  `chainCopied` / `chainFallback` / `chainFrame`; `swapHair` attaches
  the same to the mesh's `userData._psChain`.
- PS-5 interface item 5 CONFIRMED from the rig program's own docs:
  `universal-rig/PLAN.md` §1.1 — "Per-attire extras are always
  simulation chains appended after the core: `Hair_b*` and `Ct_sim_*`."
  (The brief's "item 5" label is slightly off — the appended-chains
  requirement is in PS-5's "What part-swap gives back" line; the
  substance is confirmed.)

## The two hard findings

**The flip.** All three long-hair donors are in the raw converter's
FLIPPED frame (J_Head bind y~0.40: Melissa, Bret, Animal) vs the
canonical y~1.78 (Albert, Astrid, Tensai). The flip is a 180° rotation
about Z through the hips, F(x,y,z) = (−x, C−y, z), C≈2.174, verified
numerically to 0.1mm / 0.00° on J_Head+J_Neck+J_Hips (Animal's head
sits 34mm high — a real body difference, inside the 50mm tolerance).
The frame check derives C from the J_Head pair (the chain hangs from
the head) and VERIFIES it against J_Neck; a donor in neither frame
falls back (`non-canonical-donor`) and the swap still succeeds with
rigid hair. Local translations cannot detect the flip (J_Head local ≈
0.135 in both frames) — only world bind positions can. The MESH is
canonical even on flipped donors, which is why the PS-2 fit worked;
only the skeleton bind is flipped.

**The IBM recompute.** Each copied bone's inverse bind matrix is
RECOMPUTED from its actual world bind in the target skeleton (after
updateMatrixWorld), so IBM × worldBind is the identity at bind by
construction. An earlier revision conjugated the donor IBM by the
flip (IBM_t = IBM_d × F), which assumed the whole ancestor chain was
the donor's — on Astrid (partial copy: copied deep segments hang off
Astrid's OWN chain bones) the locks rendered metres off the head (two
long strips flying straight up). The recompute fixed it exactly; the
full-copy case is unchanged. Lesson recorded in the brick comments.

## Proof (all eye-checked by the lane)

- **Browser proof** (`proof/shoot-ps6.cjs --batch=all`): 5/5 cases, 0
  assertion failures. Chain: 187 bones copied, frame flipped, 175→362
  bones, no dups, 17,783 weighted entries on copied indices; single
  lock (Hair_b17, 0.6 rad) 10.1cm max displacement; whole-mane swing
  (25 roots, 0.5 rad) 267/407 sampled verts >5mm, mean 2.9cm, max
  9.6cm. Swaphair: same via BODY_MORPHS. Samename: partial copy 45.
  Fallback: Pablo bob, `no-chain`, bones stay 175. Reswap: first
  chain fully removed (362 → 308), exactly one M_Hair.
- **16 renders** in `docs/2k26-customize/renders/ps6-*.png`, all
  eye-checked. The bind vs bent-roots SIDE pair is the visible proof
  (the mane swings back off the neck while the head stays still). The
  front/back views barely show an X-rotation swing — expected, not a
  failure. Astrid renders are clean after the recompute. No torso
  crush, no skin-through-clothes, no deformation anywhere.
- **Harness**: 210 passed, 9 failed — the 9 are exactly the PS-2
  baseline pre-existing catalog-data failures, zero regressions.
  50 PS-6 checks.
- **Regression**: full PS-3 suite re-run against the edited bricks:
  23/23 OK (HAIR now copies the Bret chain on all four HAIR slots;
  non-hair slots untouched; HAIR bind bounds == skinned bounds exactly).
- **Guard regression**: 27/27 (above).

## Branching decision (why main, not the PS-3 branch)

The brief said to build on the PS-3 branch head if the change touches
`BANNON_CUSTOMIZE.html` — it does, and the lane DID build on it
(api_tree fetched from `muse/partswap-ps3-fit` @ `50a04d06a9f7`).
But by push time the sweep had completed Phase 4: web-upgrade was
merged into main and deleted, and #511 was merged. Verified before
pushing: main is 362 commits ahead of `50a04d06`, 0 behind, and every
file PS-6 touches (both bricks, harness, both docs) is byte-identical
between the PS-3 branch head and main. The ENGINES differ (later
merges touched them), so they were re-fetched from main and the splice
ran against main's engines. The PR therefore bases on `main` directly
— no retarget needed.

## Files in the PR (26)

- `tools/bricks-2k26/BANNON_CUSTOMIZE.html` (v1.4.0) + engine splices
- `tools/bricks-2k26/BANNON_BODY_MORPHS.html` (v1.3.0) + engine splices
- `BANNON_v150.html`, `BANNON_v150.src.html`
- `tools/customize/harness.cjs` (50 new PS-6 checks; fake Matrix4
  `set()` fixed to real three row-major→column-major semantics +
  `multiply` added; fake Bone gains `matrixWorld`)
- `tools/customize/graft_hair.py` (new), `tools/customize/test_graft_hair_guard.py` (new)
- `docs/2K26-CUSTOMIZE.md`, `docs/CUSTOMIZE-API.md`,
  `docs/2k26-customize/PS6-HAIR-CHAIN-PROOF.md` (new), 16 renders

NOT touched (verified byte-identical to PS-3, excluded): slots file,
`src/data/customize-wiring.ts`.

## Known limits (documented, not hidden)

- `_fitTo` scales hair geometry to the target head but chain bones are
  NOT scaled (~1cm pivot slide under bend at 5% scale differences).
- A taller CANONICAL donor (head >5cm off, no flip) falls back to
  rigid hair.
- Nothing in the engine DRIVES the chain bones in-game yet — the proof
  bends them by hand; a live chain driver (spring/inertia sim or
  animation curves) is future work.
- The canonical-frame COPY path and the non-canonical fallback are
  harness-covered only (no such donor exists in the asset set).
- The planned JOINTS_1 runtime guard is moot: all four donor hairs
  measured are JOINTS_0-only, and three r128's GLTFLoader drops
  JOINTS_1 anyway.

## Follow-ups (not PS-6 scope)

- Live hair-chain driver (above).
- The guard is for graft_hair.py only — `swap_part.py` / outfit
  grafting has no equivalent guard (different lane's problem).
- `ps6-chain-bent-hairside.png` is byte-identical to
  `ps6-chain-bind-hairside.png` (the single-lock bend is invisible
  from the side) — both are in the PR; harmless, noted in the proof doc.
- The status bar in `ps6-reswap-bind-head.png` is stale (shows the
  first swap's numbers; the render is the second swap, Bret's hair) —
  noted in the proof doc.
