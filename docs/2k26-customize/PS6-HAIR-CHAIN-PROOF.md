# PS-6 Hair-Chain Proof — Chain Copy + Graft Guard (CUSTOMIZE v1.4.0)

Part-swap program, lane PS-6 (2026-11-23). PS-2 proved HAIR by
remapping donor skin weights to the target skeleton, with unmapped
chain bones falling back to J_Head — i.e. rigid hair. PS-6 copies the
donor's hair-bone chain into the target skeleton on swap and rebinds
the hair mesh's weights to the copied chain, in both bricks
(`BANNON_CUSTOMIZE.setPart` and `BANNON_BODY_MORPHS.swapHair`).
**Long hair now bends instead of riding the head rigidly.**

## Method

Headless Chromium (Playwright + SwiftShader), the real bricks
(`BANNON_CUSTOMIZE` v1.4.0 + `BANNON_BODY_MORPHS` v1.3.0,
re-extracted from the workdir HTMLs on every run) + real GLBs.
Shooter: `proof/shoot-ps6.cjs` (`--batch chain|swaphair|samename|
fallback|reswap|all`), proof page `proof/ps6-proof.js`. Per case:
load target → swap hair → assert skeleton/chain state → bend a chain
bone by hand (nothing in the engine drives the chain yet — see the
follow-up in `docs/2K26-CUSTOMIZE.md`) → measure skinned-vertex
displacement numerically (sampled every 25th hair vertex, manual
skinning math) → render bind / bent / posed.

Targets and donors (all real files):

- **Locomotive Albert 1999** (175 joints, NO hair, canonical frame —
  J_Head bind y=1.776) — the chain-copy test target.
- **Astrid** (344 joints, same-named but SHORTER chain, canonical) —
  the partial-copy target.
- **Melissa Kennedy blend** (Chyna hair, 10,151 verts, 200 distinct
  joints weighted, FLIPPED frame — J_Head bind y=0.398) — the
  Chyna-class long-hair donor.
- **Bret Hart** (8,694 verts, 131 chain bones weighted, FLIPPED) —
  the re-swap donor.
- **Pablo Goldust Black Reign v2 bob** (1,708 verts, 100% J_Head) —
  the chain-less donor.

## Results (all 5 cases pass, 0 assertion failures)

| Case | Swap | Chain | Proof |
|---|---|---|---|
| chain | Melissa → Albert (setPart) | 187 copied, frame flipped, 175→362 bones, no dups, 17,783 weighted entries on copied indices | Single lock (Hair_b17, 0.6 rad): 20 sampled verts >5mm, max 10.1cm. Whole mane (25 roots, 0.5 rad): 267/407 sampled verts >5mm, mean 2.9cm, max 9.6cm |
| swaphair | Melissa → Albert (BODY_MORPHS.swapHair) | 187 copied, frame flipped | Hair_b17 bend: 20 verts >5mm, max 10.0cm |
| samename | Melissa → Astrid (setPart) | PARTIAL copy: 45 (Hair_b20..b24 + deep _04.._10 segments Astrid lacks); shared 142 bind to Astrid's OWN chain; 344→389 bones, no dups; weights land on both own-chain and copied indices | Renders: full Chyna mane on Astrid, no flying geometry |
| fallback | Pablo bob → Albert (setPart) | No copy, fallback `no-chain`, bones stay 175 | Renders: bob sits on the head, rigid on J_Head |
| reswap | Melissa then Bret → Albert (setPart, no reset) | First chain fully removed: 362 → 308 bones (175+133 Bret), no dup names, exactly one M_Hair mesh | Render: Bret's hair on Albert |

Regression: the full PS-3 proof suite re-run against the edited
bricks (`proof/shoot-ps3.cjs`) passes 23/23 — HAIR now copies the
Bret chain (133 bones, frame flipped) on all four HAIR slots, and
every non-hair slot is untouched (`chainCopied: []`). HAIR bounds:
bind == skinned exactly (the recomputed IBMs are exact at bind).

Harness: `tools/customize/harness.cjs` — **210 passed, 9 failed**;
the 9 are the PS-2 baseline pre-existing catalog-data failures, zero
regressions. 50 PS-6 checks cover: full copy, same-name target,
chain-less donor, flipped-frame donor (frame + copy), neither-frame
donor (fallback, no copy), re-swap removal, removePart removal,
non-hair swap (no copy), tail-mismatch safety, `_bindPosFromInverse`.

Guard regression: `tools/customize/test_graft_hair_guard.py` —
**27/27 pass**, including the real Pablo v2 file (second graft
refuses, exit 2, target byte-identical; `--replace` strips and
re-grafts, exactly one reachable M_Hair).

## The flip (the core finding)

All three long-hair donors are in the raw converter's FLIPPED frame
(J_Head bind y~0.40) vs the canonical y~1.78. The flip is a 180°
rotation about Z through the hips: F(x,y,z) = (−x, C−y, z), C≈2.174,
verified numerically to 0.1mm / 0.00° on J_Head+J_Neck+J_Hips
(Animal's head sits 34mm high — a real body difference, inside the
50mm tolerance). The frame check derives C from the J_Head pair and
verifies it against J_Neck; a donor in neither frame falls back.
Local translations cannot detect the flip (J_Head local ≈ 0.135 in
both frames) — only world bind positions can. The MESH is canonical
even on flipped donors, which is why the PS-2 fit worked; only the
skeleton bind is flipped.

## The IBM recompute (why the bind is exact)

Each copied bone's inverse bind matrix is RECOMPUTED from its actual
world bind in the target skeleton (after updateMatrixWorld), so
IBM × worldBind is the identity at bind by construction. An earlier
revision conjugated the donor IBM by the flip (IBM_t = IBM_d × F),
which assumed the whole ancestor chain was the donor's — on Astrid
(partial copy: copied deep segments hang off Astrid's OWN chain
bones) the locks rendered metres off the head. The recompute fixed
it exactly; the full-copy case is unchanged (Albert renders
identically).

## Coverage split (read before extending)

- The canonical-frame COPY path is harness-covered only (the fixture
  donor is canonical) — no canonical long-hair donor exists in the
  asset set (all long-hair donors are flipped).
- The non-canonical fallback is harness-covered only
  (`donor-hair-weird`) — no neither-frame donor exists in the asset
  set.
- The browser proof covers: flipped copy (Melissa/Bret), partial
  copy (Astrid), no-chain fallback (Pablo), re-swap removal.

## Renders (16, in `docs/2k26-customize/renders/`)

- `ps6-chain-bind-full.png` — Albert + Chyna hair, bind, full body.
- `ps6-chain-bind-head.png` / `ps6-chain-bind-hairside.png` /
  `ps6-chain-bind-hairback.png` — bind close-ups (front / side /
  back; the back view shows the full mane).
- `ps6-chain-bent-head.png` / `ps6-chain-bent-hairside.png` — single
  lock (Hair_b17) bent 0.6 rad; the lock's bend is real but small on
  camera (numeric proof: 10.1cm max displacement).
- `ps6-chain-bent-roots-head.png` /
  `ps6-chain-bent-roots-hairside.png` /
  `ps6-chain-bent-roots-hairback.png` — whole mane swung (25 roots,
  0.5 rad). The side pair (bind vs bent-roots) is the visible proof:
  the mane swings back and away from the neck while the head stays
  still. The front/back views barely show an X-rotation swing (motion
  toward/away from camera) — that is expected, not a failure.
- `ps6-chain-posed-bent-full.png` — posed (arms raised, elbows/knees
  bent, head turned) with the mane swung: the hair follows the head.
- `ps6-swaphair-bind-head.png` / `ps6-swaphair-bent-head.png` — the
  BODY_MORPHS path, bind + bent.
- `ps6-samename-bind-head.png` / `ps6-samename-bind-hairback.png` —
  partial copy on Astrid: full mane, no flying geometry.
- `ps6-fallback-bind-head.png` — Pablo bob on Albert (J_Head fallback).
- `ps6-reswap-bind-head.png` — Bret's hair on Albert after the
  re-swap (the status bar in this render is stale — it shows the
  FIRST swap's numbers; the render itself is the second swap).

## Eye-check notes (lane's own read, 2026-11-23)

- Chain bind renders: the Chyna hair sits correctly on Albert's head
  at bind — no explosion, no detachment, hangs to mid-chest.
- Bent-roots side pair: the swing is visible (mane displaced back,
  neck more exposed, bottom lock swung out of frame). Moderate, not
  dramatic — 0.5 rad on the roots moves the tips ~10cm.
- Astrid renders (after the IBM recompute): the full mane, clean.
  Before the recompute the same case showed two long strips flying
  straight up — that defect is fixed, not documented-away.
- Fallback bob: sits correctly on Albert's head.
- No render shows the torso crush, skin-through-clothes, or any
  deformation — the hair work does not touch the body.
