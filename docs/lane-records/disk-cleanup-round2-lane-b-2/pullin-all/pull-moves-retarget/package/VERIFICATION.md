# Verification — retarget pull (lane F)

Harness: `tools/retarget/verify_retarget.cjs` (Node, no dependencies).
Run 2026-11-22 ~03:40 EST from the package root. **11/11 tests pass**
(exit 0).

```
PASS  1. name coverage — 175 2K26 joints — 175 joints: 52 resolve, 123 drop; core missing: none
PASS  2. identity — canonical clip on canonical skeleton is unchanged — max quat deviation 0.0000 deg over 144 keys
PASS  3. CROSS-SKELETON — one Suplex on 3 skeletons, same pose — resolved 16/16 on all 3 rigs; mean bone-direction error 0.029 deg, max 0.417 deg (120 comparisons)
PASS  4. WH round-trip — positions -> rotations -> FK reproduces source directions — mean bone-direction error 0.004 deg, max 0.033 deg (position mean 8.9 cm is proportion, info only)
PASS  5. AnimIT — sample clip converts + axis unit tests — 22 tracks mapped, 4 dropped (incl. prop hash: true); frame-0 max 0.000 deg; axis tests X:true Y:true vec:true
PASS  6. baked clips — all 20 validate, margins >= 1.0, .jgz round-trips — 20 clips, 0 problems
PASS  7. root motion — WH travels, WG is in-place — WH victim hips travel 2.386 m, thrower 1.028 m, WG suplex atk 0 m (in-place, as documented)
PASS  8. bind correction — three.ws L/R formula — rest-only:true world-aware:true identity-null:true
PASS  9. brick sync — inlined core matches retarget-core.js — exact bytes match
PASS  10. pair integrity — WG pairs share timing; WH pair deltas reported — WG pairs exact; WH deltas: WH_T3_WINDING_NUT: 2.20s vs 2.17s (delta 0.03s, source-native) | WH_T3_SUPLEX: 1.80s vs 1.73s (delta 0.07s, source-native) | WH_T7_WINDING_NUT: 0.67s vs 2.17s (delta 1.50s, source-native) | WH_T7_SUPLEX: 0.67s vs 2.30s (delta 1.63s, source-native)
PASS  8b. cross-check — retargetFrame == three.ws bindCorrection per bone — max world-quat disagreement 0.0000 deg
11/11 tests pass
```

## What each test proves

1. **Name coverage** — all 175 2K26 joints resolve (52) or drop with a
   reason (123); no core canonical bone is unreachable from a 2K26 name.
2. **Identity** — a canonical clip retargeted onto the canonical skeleton
   is unchanged (max quat deviation 0.0000° over 144 keys).
3. **CROSS-SKELETON** — one WG Suplex (attacker) retargeted onto 3 rigs
   (canonical identity-rest; Mixamo-rest; 2K26-style A-pose J_ rig, taller
   + wider) reproduces the same world-space pose: mean bone-direction
   error 0.029°, max 0.417° (120 comparisons, 16/16 bones resolved on
   all 3 rigs). This is the headline proof that one clip library plays
   on multiple skeletons.
4. **WH round-trip** — T3 suplex thrower+victim positions → rotations →
   FK reproduces the source bone directions: mean 0.004°, max 0.033°.
   (Position mean 8.9 cm is the WH skeleton's different proportions, not
   rotation error — directions are the proportion-invariant check.)
5. **AnimIT** — the decoded sample clip converts: 22 tracks mapped, 4
   dropped (incl. the unnamed prop hash), frame-0 re-base exact (0.000°),
   K26→three.js axis unit tests pass (X rotation commutes, Y flips sign,
   vectors (x,y,z)→(x,−y,−z)).
6. **Baked clips** — all 20 validate, convention margins ≥ 1.0, `.jgz`
   round-trips byte-identical, `__conv` stamped, SHAs match the manifest.
7. **Root motion** — WH victim hips travel 2.386 m, thrower 1.028 m;
   WG suplex attacker 0 m (in-place, as documented — rotations only in
   the JSONs).
8. **Bind correction** — three.ws L/R formula unit tests (rest-only,
   world-aware, identity-null).
9. **Brick sync** — the built brick's inlined core is byte-identical to
   `tools/retarget/retarget-core.js`.
10. **Pair integrity** — WG pairs share dur + frame counts exactly; WH
    pair deltas reported (source-native: T7 thrower 0.67 s vs victim
    2.17–2.30 s).
8b. **Cross-check** — `retargetFrame` (world-delta) vs `bindCorrection`
    (per-bone three.ws L/R conjugation) agree to 0.0000° on a 3-bone
    chain with large non-commuting rests.

## Brick smoke test (Node, 2026-11-22 ~03:35 EST)

The built brick (`tools/bricks-2k26/BANNON_RETARGET.html`) was loaded in
Node and exercised: API loads (v1.0.0, core 1.0.0), `retargetClipForModel`
on a canonical rig (16/16 resolved), `toBannonClip` on the AnimIT sample
(0.55 s, 33 keys, absolute convention), kill switch (`disable()` →
`{ok:false, reason:'disabled'}`), CLIPS2K26 wire/unwire against a stub
brick (delegates when wired, restores `retarget-pending` when unwired).

## Bugs caught by the harness (fixed, not shipped)

- **Retarget composition order.** The first `retargetFrame` used the
  local-frame composition (TA = WT·WS⁻¹·WA). Test 3 measured 26.7° mean /
  179.7° max bone-direction error. The world-frame composition
  (TA = WA·WS⁻¹·WT, the three.ws formula) measures 0.029° / 0.417°.
  The AnimIT path had the same error (per-track local re-base) and now
  re-bases in world space (`rebaseClipWorld`).
- **WH hips basis.** The hips basis used hips→chest for its up axis;
  test 4 measured a 23° max direction error on folded victims. Using the
  direct child (hips→spine) measures 0.004° / 0.033°.
- **Test-FK rest defaults.** The harness FK defaulted undriven bones to
  identity locals; on non-identity-rest rigs they must stay at rest
  (what the engine does). Fixed in the harness, not the core.

## NOT verified (owed by the landing lane)

- No live browser / render verification: no clip has been played on a
  real 2K26 GLB in the browser yet. The AnimIT axis remap in particular
  needs an eye-check (see `docs/RETARGET-PULL.md` limitation 4).
- TS files were parse-checked, not type-checked: all 31 pulled `.ts`
  files pass Node 24 type-stripping parse (the only load failure is the
  expected missing `three` package — not installed in this lane), both
  `.mjs` files pass `node --check`, and `auto_rig_humanoid.py` passes
  `py_compile`. No `tsc` run happened (no TypeScript installed in the
  lane, no `three` types available), so a full type-check is owed by the
  landing lane — in particular the hand-written
  `vendor/three-ws-retarget.d.ts` against the bridge's imports.
- No live Forge3D/three.js `AnimationClip` round-trip of the TS bridge.
- The 97 AnimIT clips were NOT batch-converted — only the one sample.
  Batch conversion is a runtime/baker follow-up, not part of this pull.
