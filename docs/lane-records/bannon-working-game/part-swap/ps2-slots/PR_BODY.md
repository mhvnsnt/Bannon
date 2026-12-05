# PS-2: prove the mesh slots (22/24) + fold the Uint16 upgrade into swapPart

Part-swap program (working-game coordinator, PLAN.md PS-2): every mesh slot
in the 2K26 CAS slot map is now proven by a swap → render (bind + posed) →
eye-check proof, the way HAIR was proven in PR #268.

## What changed

**`BANNON_CUSTOMIZE` v1.2.0** (`tools/bricks-2k26/`, spliced into both engine HTMLs)
- `setPart`'s head/body fit target now comes from the slot map's `fit` field
  (`fit:'head'` for hair, eyes, lashes, teeth, makeup, glasses, mask, cap,
  pierce; `fit:'body'` for the rest). The old category-name regex mis-fitted
  MASK / MAKE_UP / CAP_HATS / PIERCE as body parts — `_fitTo` recentres on the
  reference mesh, so a mask fitted to the body lands on the torso. Mesh-name
  calls keep the regex, extended to the head-part names.
- `_fitTo`: small head parts now SKIP the band push-out. The push-out is a
  garment-clearance mechanism whose elliptical profile is built from the
  head's cross-section INCLUDING the nose, so a surface detail (lash,
  eyeshadow, teeth, eyeball) sitting on the face plane reads as deep inside
  the ellipse and gets shoved centimetres outward — a 2–4× distortion on a
  1cm part (PS-2 diag: lash x ±0.053 → ±0.098, eyes ±0.047 → ±0.112, with
  the step-1 scale ~1.0 and the skinning identity — the push-out is the only
  remaining transform). Parts smaller than 40% of the head's largest
  dimension skip it; hair/mask/cap are large and keep it. Without this fix
  EYE / EYELASHE / MAKE_UP / TEETH are unprovable.
- The Uint16 upgrade now runs in the right order (see the bug below).

**`BANNON_BODY_MORPHS` v1.2.0** (same splice)
- `swapPart`'s skin remap now uses direct array access + a Uint16 upgrade,
  folded in from `CUSTOMIZE.setPart`. The old `getComponent`/`setComponent`
  calls don't exist in three r128 (the engine's version), so `swapPart`
  crashed there; and a Uint8 JOINTS_0 array wraps target joint indices ≥ 256.

**Bug found by the test (also in PR #306's `setPart`):** the Uint16 upgrade
ran *after* the remap wrote into the Uint8 array, so values ≥ 256 were already
wrapped (276 → 20) before the upgrade copied them. Both bricks now remap in
two passes (find maxTi without writing; upgrade; write). Real case: Animal's
hair (Uint8) onto Kelly Kelly (509 joints) remaps 706 entries to indices ≥ 256.

**Data**
- Slots file: `fit` on all 25 mesh slots; 22 statuses `mechanism` →
  `proven`, with per-slot proof (donor, target, renders). The 6 `unmapped`
  slots are untouched (out of scope).
- Mesh-name variants from the 532-GLB survey were already in the map
  (verified: slots file ↔ donor index mesh sets identical) — no variants added.
- Typed `SlotSpec` gains the `fit` field; `CUSTOMIZE-API.md` documents it.

## Proof

22 of 24 mesh slots proven by swap → render (bind + posed) → eye-check;
ELBOW_PADS + KNEE_PADS are unprovable on the current fit (the per-axis fit
centres on the body, so the pads sit ~2cm too far back and bury inside the
arm/leg — PS-3's limb-aware fit owns the fix; their mechanisms are proven).
Per-slot verdicts + donors + renders: `docs/2k26-customize/PS2-SLOT-PROOF.md`.

- Targets: Locomotive Albert 1999 (rigged, canonical 175-joint skeleton,
  verified upright) for 23 slots; Astrid (tilt-fix) for BRASSIERE; Kelly
  Kelly (509 joints) for the Uint16 case (bind only — mirrored skeleton).
- HAIR regression: both the `setPart` and `swapHair` paths, bind + posed.
- Renders: `docs/2k26-customize/renders/ps2-*.png` (bind + posed per slot,
  close-ups for face/small slots). Per-slot report:
  `docs/2k26-customize/PS2-SLOT-PROOF.md`.
- Harness: 12 new CUSTOMIZE checks (fit field, MASK-fits-head /
  TIGHTS-fits-body / mesh-name fallback, setPart Uint16 incl. the no-wrap
  assertion) — 132 passed / 9 failed, the 9 being the pre-existing
  catalog-data failures (catalog files no longer on disk). New
  `tools/body-morphs/test_uint16.cjs`: 10/10.

## Honest limits

- Proof is headless Chromium + real bricks + real GLBs, not inside
  `BANNON_v150.html` in a match (same standing caveat as PR #306).
- The fit is the PR #306 fit (per-axis + band push-out): thigh-top gaps on
  broad targets and the singlet-chest-panel limit still apply; PS-3
  (morph-aware fit) re-proves the limits on morphed targets.
- Donor pool: verified + skinned donors from the donor index; the 4 static
  GLBs are excluded (W7 owns the fix). BELT has exactly one skinned donor
  (Kelly Kelly — Torrie Wilson's file is static); MASK has exactly one
  donor (El Grande Americano).

## Sequencing

PS-3 (morph-aware fit) touches the same `BANNON_CUSTOMIZE.html` — it runs
AFTER this PR, sequenced, not in parallel.
