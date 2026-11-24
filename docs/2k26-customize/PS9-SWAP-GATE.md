# PS-9 Swap Gate — Spec + Results (CUSTOMIZE v1.5.0)

Part-swap program, lane PS-9 (2026-11-23). **The last lane.** The gate that
would have caught the hair-rigidity class, the `vector`-weight class, and
the static-GLB class — at swap time, per slot, on the reference pool.

**Result: 21 PASS, 4 FAIL, 0 SKIP of 25 mesh slots** (final run
`work/swap-gate-final.json` in the PS-9 workdir; gate exit 1).

**Fixed since (v1.6.0, PS-9-fix lane, 2026-11-24):** the three S4c
failures PASS and both eye-check findings are fixed — see
`docs/2k26-customize/PS9-FIX-PROOF.md` and the "Fixed since PS-9"
section below. Only KNEE_PADS S1 remains (universal rig strip).

## The gate

`tools/mcd2glb/verify_swap_gate.py` — a sibling member of the converter gate
suite (`verify_gate.py` NOT modified). It reuses by import: `verify_gate`
(`load_glb`, `accessor_data`, `check_skeleton_upright`), `gate_crush`
(`check_c1`), `diag_skin_exposed_ray` (`pose_glb`, `count_exposed` — the
diag was refactored to expose an importable API; its `main()` is
behavior-identical). It shells out to `swap_part.py` for Stage B grafts.
Pool plan: `tools/mcd2glb/swap_gate_pool.json` (25 slots, 4 targets,
7 variants, 2 static controls).

| Check | What it measures | Bar | Fail routes to |
|---|---|---|---|
| S0 pool admissibility | Target crush-gated (C1 not FAIL) + canonical skeleton (A9); donor carries the slot's meshes and they are skinned | Unskinned slot mesh = STATIC → SKIP-static (not a FAIL) | W7 auto-rig |
| S1 no `vector` weight | Weight on the `vector` joint on the slot's meshes, ALL JOINTS_\* sets | Any weight > 0 FAILS | Universal rig (strip) |
| S2 influence-complete | Weight sums 1.0 ±0.01 on ≥99% of verts, all sets, slot meshes | A11(a) bar | Universal rig |
| S3 hair chain (browser) | Chain-copied hair must MOVE on single-lock + roots bends | Single: maxMoveM > 0.02 m, moved5mm > 0; roots: maxMoveM > 0.05 m, moved5mm > 50 | PS-6 |
| S4a dark pixels (browser) | Pixels with r,g,b all < 18 in the part's screen bbox, posed front render | < 0.12 (B1's bar) | Crush-poke-through |
| S4b posed collapse | C1 band widths of the part, POSED vs BIND (offline graft + idle FK pose) | FAIL > 25% loss in any band; WARN > 15% | Crush program |
| S4c raycast (browser) | Skin verts exposed through the part in the idle, real setPart fit | Any exposed vert FAILS | Crush-poke-through |
| S5 texture exclusion | Texture/unmapped slots are N/A by design | — | — (beards → PS-7) |

Stages: **A** static Python (S0/S1/S2/S5) · **B** posed Python (S4b) ·
**C** browser (S3/S4a/S4c, ingested from `shoot-ps9-results.json`; absent =
NOT RUN, not failed). Exit 1 if any slot FAILs; SKIP/NOT_RUN do not fail.

Block precedence in S0: static > mirror > crush (a C1 reading on a mirrored
GLB is suspect; re-measure after the unflip). Donor uprightness is NOT
checked — donors are flipped by design; only mesh + weights transfer.

## Per-slot results

| Slot | Verdict | Notes |
|---|---|---|
| ARM_ACCESSORY | PASS | White wrist tape, placed correctly. |
| BELT | PASS | Thin white band at the waist. |
| BOTTOMS | PASS | Full white patterned pants; S4c 0/846. |
| BRASSIERE | **FAIL (S4c)** | 1/254 exposed (CHORD, 5 mm) at the left cup underwire. Sub-visible in the renders; real geometry. S4b NOT_RUN (above the C1 bands). |
| CAP_HATS | PASS | Cap seated on the head. |
| COMBINATION | PASS | Neck piece; no closeup shot (proof gap — see below). |
| ELBOW_PADS | PASS | Pads follow the bent elbows. |
| EYE | PASS | See the blank-eyes finding below (not a swap defect). |
| EYELASHE | PASS | As EYE. |
| GLASSES | PASS | White shades; lens-opacity question open (verify vs donor). |
| HAIR | PASS | Melissa chain 187 bones; single-lock 0.101 m / 20 verts; roots 0.096 m / 267 verts. |
| JACKETS | PASS | S4c 0/515 on Albert — but see the layer-order finding below. |
| KNEE_PADS | **FAIL (S1)** | 12.0% `vector` mass (478/479 verts per pad, max 0.969). Renders looked clean — the gate caught what the eye couldn't. |
| MAKE_UP | PASS | Eyeshadow visibility question open (no obvious colour in the closeup). |
| MASK | PASS | El Grande Americano; eye holes aligned. |
| OUTFITS | **FAIL (S4c)** | 3/443 (STANDOFF, 18.1 mm): left waistband ×2, left leg hole ×1. Hem/edge class. |
| PIERCE | PASS | Septum ring. |
| SHOES | PASS | **But see the boot finding below — the eye-check caught what the gate can't.** |
| SOCKS | PASS | Minor: a sock edge peeks past the right boot's side. |
| TEETH | PASS | Mouth closed; teeth not visible. |
| TIGHTS | PASS | S4c 0/402 (the calibration case). Full-length tights bury below mid-thigh on a fatter target (fit note). |
| TOPS | **FAIL (S4c)** | 3/183 (STANDOFF, 13.6 mm) at the hem side seams. |
| UNDERWEAR | PASS | S4c 0/145. S4b WARN (16.4% Albert / 11.6% Tensai — lean zone). |
| UPPER_ACCESSORY | PASS | Black necktie at the throat. |
| WRIST | PASS | Black wristbands. |

Variants: ELBOW_PADS capital-P PASS; HAIR Uint16 (Animal→Kelly) SKIP
(mirrored target — bind-only, maxIndex 513, 752 entries ≥256); HAIR Pablo
bob PASS-with-fallback (`no-chain`); HAIR Bret 1997 PASS (chain 133);
JACKETS Bron PASS; **SHOES Big E FAIL S1** (83.9% vector, max 1.000 —
effectively unrigged; the primary Punk SHOES donor is clean); TOPS Cena
PASS. Static controls: both SKIP-static as designed.

S4a calibration (28 renders): max 0.0437 (WRIST), median 0.0011, zero
≥ 0.12 — the bar holds with wide margin. S4b: 6 PASS, 1 NOT_RUN.

## Fixed since PS-9 (v1.6.0, PS-9-fix lane)

All three S4c failures PASS on re-run (real setPart fit, posed):
BRASSIERE 1/254 → **0/328**; OUTFITS 3/443 → **0/464**; TOPS 3/183 →
**0/365**. The SHOES calf poke-through (664/2438 boot verts inside,
max 63 mm) → **0 inside**. The JACKETS torso now clears the singlet
(0/708) and the morphed-Tensai chest (4/676 → **0/654**). Mechanism:
torso-cluster radial chest push-out, per-leg push-out, garment-aware
profile, slot-aware shoulder guard — see PS9-FIX-PROOF.md. The full
gate still exits 1 overall, ONLY because KNEE_PADS S1 is out of that
lane's scope. The proof re-run also caught a BOTTOMS regression the
improved coverage newly tests (a pre-existing 4 mm CHORD poke at the
inner knee, 1/884) — fixed by raising the BOTTOMS leg clearance 8 →
12 mm (0/884). NOT fixed there (disclosed): the PS-2 brassiere-through-
top layering artifact on Astrid — the 85% shoulder-zone guard blocks
the chest push TOPS needs at the cup-apex height; see PS9-FIX-PROOF.md.

## S4c — how the raycast is calibrated (read before touching it)

The naive ray test false-flags bare skin the garment never covers. On the
calibration case (Cody's tights → Albert, posed — the full-length tights
render as trunks + thigh tights because the mesh is buried inside Albert's
fatter legs below mid-thigh):

1. **Coverage bins first.** Skin is only tested in 2 cm bins the garment
   actually covers: per-half radial test (the garment's mean radius about
   the body's half-centre must reach the body's, 3 mm epsilon) + an X-span
   check. A uniformly buried bin is a FIT question, not poke-through.
   (Front-Z max was too lenient — one crotch vert marked buried thigh bins
   covered; front-Z median too weak — side verts dominate it.)
2. **Two-way ray.** A vert counts as exposed only if its forward ray misses
   AND its reverse ray hits within 50 mm (the garment is just behind the
   skin). Forward miss + reverse miss = the garment is beside the vert
   (leg hole, waistband edge, inner thigh facing the crotch gap) — bare by
   design, counted as `bareSkipped`, never flagged.
3. **Neighbour-consistency.** A buried garment is behind the skin too (the
   reverse ray hits it) — so the vert must ALSO have ≥70% of its
   neighbouring selected skin verts within 30 mm forward-covered: a local
   breach in covered territory. A bare/buried region's neighbours are
   exposed as well.

Calibration ladder on TIGHTS: 624 → 290 → 73 → 107 → 106 → 66 → **0/402
exposed, 106 bare-skipped**. Positive control (`diag-raycast-poke.cjs`,
`sinkPatch`): a 4 cm patch of the trunks sunk 20 mm flags exactly the 2
skin verts over the patch (STANDOFF, 18.7 mm). The shooter uses brute-force
raycast (~236 ms/slot): the triangle grid under-reports reverse-ray hits
by ~2 verts and the bar is 0.

**v1.6.0 addition (PS-9-fix): opening exclusion.** A flagged vert with
no garment vertex within 25 mm is an opening, not a breach (the OUTFITS
leg-hole flag was skin in a legitimate opening, 44 mm from the nearest
fabric; real breaches measure 5–20 mm). Counted as `farSkipped`, never
flagged. Validated by the positive control re-run, not by assertion —
see PS9-FIX-PROOF.md.

**Browser-only by design:** the offline graft's per-axis M_Body-bounds fit
buries close garments 13–35 mm inside a fatter target, so a raycast on it
measures the graft's fit, not the part. Only the browser's PS-3 push-out
fit places the garment where the game puts it. (S4b's collapse ratio is
posed-vs-bind on the same grafted part, so it IS fit-independent and valid
on the offline graft.)

Diagnosis: mean nearest-garment distance > 8 mm = STANDOFF (tighten),
≤ 8 mm = CHORD (inflate, never tighten a chord case). The diagnosis is
calibrated for mid-garment pokes; hem-spill cases (TOPS/OUTFITS) need hem
widening — the program judges.

## Eye-check findings (the gate's backstop — I read every render)

1. **SHOES: skin visibly through both boots' shins** (big hairy-skin
   triangles from the knee down + specks at the toes). The calf is too wide
   for the boot. The gate passes SHOES on every numeric check — S4c excludes
   it (partial coverage) and S4a can't see skin. Route: PS-3 fit (boot/calf
   push-out) + crush-poke-through. Evidence: `ps9-shoes-bind-close.png`.
   **FIXED in v1.6.0** (per-leg push-out, 12 mm boot clearance — 0 boot
   verts inside the leg now; see PS9-FIX-PROOF.md).
   **Gate gap:** the raycast catches skin through a *covering* garment; it
   cannot catch "garment too small" (garment inside the body). The S4c
   coverage bins already measure coverage per bin — a future fit-coverage
   check could use them.
2. **JACKETS: layer order.** The jacket torso renders UNDER Albert's singlet
   (only sleeves + collar + hem visible). On the morphed Tensai body the
   torso is buried inside the bigger chest (morph raycast 4/676, shoulders,
   STANDOFF 9.6 mm). Route: PS-3 fit. **FIXED in v1.6.0**
   (garment-aware profile + radial chest profile + slot-aware shoulder
   guard — see PS9-FIX-PROOF.md).
3. **Blank/grey eyes on Albert at BASELINE — not a swap defect.** The head
   closeups show grey blank eyes (no iris) with NO swap. MAKE_UP
   deterministically shows normal irises (byte-identical reproduction).
   Ruled OUT by measurement: eye-joint rotation (J_Eye_L/R unmoved),
   morphs (all zero), M_EYE geometry (CPU-skinned verts identical),
   eye-texture content (identical mean/centre/dark fraction),
   eyeshadow/eyelash occlusion (hiding them changes zero pixels).
   Remaining: GPU render state (stale skeleton bone-texture upload or
   material-program state after the brick's graft/reset cycle). Route:
   brick owner + rig program. Reproduction: `tools/customize/proof-ps9/
   diag-eyes.cjs`, `renders/ps9-diag-eyes-strip.png`.
4. **TIGHTS fit (known).** Full-length tights bury below mid-thigh on a
   fatter target — reads as trunks + thigh tights. PS-3 fit finding.
5. **COMBINATION proof gap.** No closeup was shot (not in the CLOSEUP map);
   the neck piece isn't verifiable at full-body scale.

## The static class is fixed in the repo; the donor index is stale

The donor index lists 23 `skinned:false` entries across 4 GLBs. All four
repo GLBs were fetched via the blob API (2026-11-23): **all are now fully
skinned (0 unskinned meshes each)** — the local wave3h copies are pre-fix
versions. The static class's live repo extent is ZERO; S0-static still
guards against recurrence. Follow-up: re-run
`tools/customize/build_part_index.py` (rig program / coordinator).

## Known limits

- JOINTS_1 vector-weight coverage is untestable on this pool (0 JOINTS_1
  sets in all 37 pool GLBs) — S1/S2 cover all JOINTS_\* sets; re-run
  against YOBJ merged GLBs when the pool extends.
- S4c excludes BELT/SOCKS/SHOES (partial coverage) and limb/head/accessory
  slots — the eye-check is the backstop.
- The offline graft's fit buries close garments — never use it for fitting.
- The live hair-chain driver (sway in a match) is future work, not a gate
  fail (PS-6 limit).

## Proof

Stage C harness: `tools/customize/proof-ps9/` (see its README for the
workdir layout). 70 renders in `docs/2k26-customize/renders/ps9-*.png`
(posed-full + posed-tq per slot, hair variants, morph spots, key closeups,
the poke-control render, the eye strip). Full lane report:
part-swap program workdir, `ps9-gate/REPORT.md`.
