# PS-9 Handoff — Swap Gate (2026-11-23)

**Lane done. PR #518 OPEN + MERGEABLE against `main`
(https://github.com/mhvnsnt/Bannon/pull/518, branch
`muse/partswap-ps9-gate` @ `c945c7d83212`, base `07cb40b8` (#517), 1
commit, 85 files, +7564/−94, 85/85 blobs verified on origin) — DO NOT
merge from here; the parent verifies on origin and merges.** CI failures
on the PR are the known repo-wide set (validate, integration,
instruction-gate, guard, gate, integrity, deletion-guard, Build Node.js
Backend, Verify Unreal Module Wiring — identical to #514/#516 and main
itself, all failing in 1–3 s), not this change.

## What landed

`tools/mcd2glb/verify_swap_gate.py` — the swap gate (S0–S5), a sibling of
the converter gate suite (`verify_gate.py` untouched). Plus the pool plan,
the refactored `diag_skin_exposed_ray.py` (importable API, `main()`
behavior-identical), the Stage C browser harness
(`tools/customize/proof-ps9/`), the spec doc
(`docs/2k26-customize/PS9-SWAP-GATE.md`), the §PS-9 section in
`docs/2K26-CUSTOMIZE.md`, and 70 proof renders.

Full detail: `REPORT.md` in this workdir. Final gate report JSON:
`work/swap-gate-final.json`. Browser results:
`renders/shoot-ps9-results-all.json`.

## The verdict (final gate run, `--stage all`)

**21 PASS, 4 FAIL, 0 SKIP of 25 slots. Exit 1.**

- KNEE_PADS FAIL S1 — 12.0% `vector` weight (renders clean; the gate caught
  what the eye couldn't). Route: universal rig.
- BRASSIERE FAIL S4c — 1/254 verts (CHORD, 5 mm), sub-visible. Route:
  crush-poke-through program.
- OUTFITS FAIL S4c — 3/443 (STANDOFF, 18.1 mm), hem/leg-hole edges.
  Route: crush-poke-through program.
- TOPS FAIL S4c — 3/183 (STANDOFF, 13.6 mm), hem side seams. Route:
  crush-poke-through program.
- HAIR S3 PASS (Melissa chain 187 bones; single-lock 0.101 m / 20 verts;
  roots 0.096 m / 267 verts). Pablo bob PASS-with-fallback. Kelly Uint16
  binds (maxIndex 513). S4a all PASS (max 0.0437 vs 0.12 bar). S4b 6 PASS,
  1 NOT_RUN (BRASSIERE, above the bands).
- Variants: 5 PASS, HAIR Uint16 SKIP (mirror), SHOES Big E FAIL S1 (83.9%
  vector). Static controls SKIP-static as designed.

## The eye-check caught what the gate can't (read these)

1. **SHOES: skin visibly through both boots' shins** (calf too wide for the
   boot). Gate passes SHOES on every numeric check — S4c excludes it
   (partial coverage) and S4a can't see skin. Evidence:
   `renders/ps9-shoes-bind-close.png`. Route: PS-3 fit + crush-poke-through.
2. **JACKETS: torso renders UNDER Albert's singlet**; on morphed Tensai the
   torso is buried in the bigger chest (4 shoulder verts, STANDOFF). Route:
   PS-3 fit.
3. **Blank/grey eyes on Albert at BASELINE** (not a swap defect). MAKE_UP
   deterministically shows irises. Joints/morphs/geometry/texture-content
   all ruled out by measurement — GPU render state. Reproduction:
   `proof/diag-eyes.cjs`. Route: brick owner + rig program.

## Things the parent/coordinator should know

- The static class is FIXED in the repo (all 4 indexed static GLBs are now
  fully skinned) but the donor index still lists 23 `skinned:false` entries
  — re-run `build_part_index.py` (rig program / coordinator).
- JOINTS_1 vector-weight coverage is untestable on this pool (0 JOINTS_1
  sets in all 37 pool GLBs) — re-run the gate against YOBJ merged GLBs
  when the pool extends.
- The S4c raycast is calibrated (TIGHTS 0/402, positive control flags
  exactly the sunk patch) but the STANDOFF/CHORD diagnosis is for
  mid-garment pokes; hem spills need hem widening.
- The proof harness runs from a workdir layout (see
  `tools/customize/proof-ps9/README.md`); the gate itself is fully
  repo-runnable.
- Three 404s in the page log on every batch (unidentified, boot succeeds).
- `work/` holds 161M of Stage B grafts (kept for inspection, re-generatable
  via the gate's `--work-dir`).
