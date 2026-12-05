# PS-9 — Swap Gate: Lane Report (2026-11-23)

**Lane:** PS-9, the LAST lane of the Bannon part-swap program.
**Base:** `main` @ `07cb40b8` (#517, CUSTOMIZE v1.5.0).
**Workdir:** `~/workspace/bannon-working-game/part-swap/ps9-gate/`
**Deliverable:** `tools/mcd2glb/verify_swap_gate.py` — the swap gate (S0–S5),
a sibling member of the converter gate suite. `verify_gate.py` NOT modified
(layer, don't replace).

## Verdict

**21 PASS, 4 FAIL, 0 SKIP of 25 mesh slots. Gate exit 1 (correct — it fails
when any slot fails).** The gate caught what the eye-check couldn't (KNEE_PADS
vector weight) and the eye-check caught what the gate can't (SHOES boot
poke-through). Both directions are in this report.

| Slot | Verdict | Failing check |
|---|---|---|
| KNEE_PADS | FAIL | S1 — Punk's kneepads carry 12.0% of skin weight on `vector` (478/479 verts per pad, max 0.969). Renders looked clean. Route: universal rig (strip). |
| BRASSIERE | FAIL | S4c — 1/254 skin verts exposed (CHORD, 5 mm) at the left cup underwire. Invisible in the 640×800 renders; real geometry. Route: crush-poke-through program (nudge or accept). |
| OUTFITS | FAIL | S4c — 3/443 exposed (STANDOFF, mean 18.1 mm): 2 at the left waistband, 1 at the left leg hole. Hem/edge class, invisible in the renders. Route: crush-poke-through program (hem widening). |
| TOPS | FAIL | S4c — 3/183 exposed (STANDOFF, mean 13.6 mm) at the hem side seams. Same class. Route: crush-poke-through program. |

All other 21 slots PASS all applicable checks. Variants: 5/7 PASS, HAIR
Uint16 SKIP (Kelly mirrored — expected), SHOES Big E variant FAIL S1 (83.9%
vector mass, max 1.000 — effectively unrigged; the primary Punk SHOES donor
is clean). Both static controls SKIP-static as designed. S5: 23 texture + 6
unmapped slots N/A by design (beards → PS-7 `addBeard`, never mesh failures).

## The gate (S0–S5)

- **S0 pool admissibility** — target crush-gated (C1 not FAIL) + canonical
  skeleton (A9 upright); donor carries the slot's meshes and they are skinned
  (unskinned = STATIC class → SKIP-static, route W7 auto-rig — not a slot
  FAIL). Block precedence: static > mirror > crush. Donor uprightness is NOT
  checked (donors are flipped by design; only mesh + weights transfer).
- **S1 no `vector` weight** — strict (any weight > 0 FAILS), ALL JOINTS_\*
  sets, scoped to the slot's meshes. Reports mass fraction + max per-vert
  weight + distinct-vert count. Route: universal rig (converter strip,
  PR #330 pattern).
- **S2 influence-complete** — A11(a) bar (weights sum 1.0 ±0.01 on ≥99% of
  verts, all sets), scoped to slot meshes. Route: universal rig.
- **S3 hair chain (browser, HAIR only)** — chain-copied hair must MOVE:
  single-lock bend maxMoveM > 0.02 m + moved5mm > 0; roots bend maxMoveM >
  0.05 m + moved5mm > 50 (PS-6 bars). Chain-copied but unmoving = RIGID =
  FAIL → PS-6. Fallback hair (no chain joints) = PASS-with-fallback.
  Measured: Melissa chain 187 bones; single-lock 0.101 m / 20 verts; roots
  0.096 m / 267 verts. **PASS.**
- **S4a dark pixels** — fraction of pixels with r,g,b all < 18 in the part's
  screen bbox on the posed front render, bar 0.12 (B1's bar). Calibrated on
  the 28 PS-9 renders: max 0.0437 (WRIST), median 0.0011, zero ≥ 0.12. **All
  PASS.**
- **S4b posed collapse** — C1 band method on the part's BIND vs POSED
  positions (offline graft + idle FK pose). FAIL if any torso band loses
  > 25% of its width under pose (WARN > 15%). Posed-vs-bind on the SAME
  part, so a part tapered by design does not false-flag. 6 PASS, 1 NOT_RUN
  (BRASSIERE — sits above the C1 torso bands; Stage C render + S4c cover
  it). UNDERWEAR WARN (16.4% Albert / 11.6% Tensai — lean zone, eye-check,
  not a fail).
- **S4c raycast skin-vs-garment (browser, real setPart fit)** — the
  `diag_skin_exposed_ray` test (Möller–Trumbore, front-surface verts,
  centreline skipped, 1 mm epsilon, 50 mm ray, 80 mm near-guard) PLUS two
  guards the calibration forced: (1) skin is only tested in bins the garment
  actually covers (2 cm bins; per-half radial test + X-span check — a
  uniformly buried bin is a FIT question, not poke-through); (2) a vert
  counts as EXPOSED only if its forward ray misses AND its reverse ray hits
  within 50 mm AND ≥70% of its neighbouring skin verts within 30 mm are
  forward-covered (a local breach in covered territory — this is what
  separates a poke from a buried garment, which is also behind the skin).
  Bar: any exposed vert FAILS. Diagnosis: mean nearest-garment distance
  > 8 mm = STANDOFF (tighten), ≤ 8 mm = CHORD (inflate, never tighten a
  chord case). **Browser-only by design:** the offline graft's per-axis
  M_Body-bounds fit buries close garments 13–35 mm inside a fatter target,
  so a raycast on it measures the graft's fit, not the part.
- **S5 texture exclusion** — 23 texture + 6 unmapped slots N/A by design.

Stages: A = static Python (S0/S1/S2/S5); B = posed Python (S4b, offline graft
+ idle FK pose); C = browser (S3/S4a/S4c, ingested from
`shoot-ps9-results.json`; if absent, Stage C is NOT RUN, not failed).
Exit 1 if any slot FAILs, 0 otherwise; SKIP/NOT_RUN do not fail the gate.

## S4c calibration (the hard part — TIGHTS on Albert, posed)

Cody's "tights" render as trunks + thigh tights on Albert (the full-length
mesh is buried inside Albert's fatter legs below mid-thigh — confirmed NOT a
v1.5.0 regression: the PS-3 v1.3.0 proof render shows the identical trunks +
bare legs). The calibration had to exclude the bare legs without blinding
the test:

| Version | Rule | Result |
|---|---|---|
| v1 | No coverage guard | 624/960 exposed (bare legs flagged) |
| v2 | Garment XZ bbox contains body XZ bbox, 4 cm bins | 290/626 |
| v3 | Front-Z max, 2 cm bins | 73/389 (one crotch vert marked buried bins covered) |
| v4 | Front-Z median | 107/405 (side verts dominate the median) |
| v5 | Per-half radial (garment vs body mean radius) + X-span | 106/402 (leg-hole + inner-thigh verts still flag) |
| v6 | + two-way ray (forward miss AND reverse hit) | 66/402, 40 bare-skipped (reverse ray hits the BURIED garment) |
| **v7 (final)** | **+ neighbour-consistency (≥70% of neighbours within 30 mm covered)** | **0/402, 106 bare-skipped, GRID == BRUTE** |

**Positive control** (`proof/diag-raycast-poke.cjs`, `ps9SinkPatch` hook):
sinking a 4 cm patch of the trunks 20 mm flags exactly the 2 skin verts over
the patch (STANDOFF, mean 18.7 mm) — the test catches a real local poke.
Render: `renders/ps9-raycast-poke-control.png`.

Grid vs brute-force: the triangle grid under-reports reverse-ray hits by
~2 verts (66 vs 68 pre-neighbour-test). The shooter uses brute-force for the
raycast (~236 ms/slot) — with the bar at 0, a 2-vert miss is a false PASS.

## Stage C evidence (all batch, 2026-11-23 evening)

`node proof/shoot-ps9.cjs --batch=all`: **PS-9 PROOF PASSED**, exit 0. All 25
slots OK; 120 renders; `renders/shoot-ps9-results-all.json`. Brick v1.5.0
(54 slot categories, donors OK). Hair: Melissa chain 187 bones, probe winner
Hair_b17; Pablo bob fallback (`no-chain`); Bret regression chain 133; Kelly
Uint16 (Animal→Kelly, maxIndex 513, 752 entries ≥256, bind-only).

Raycasts (7 garment slots, plan targets): BOTTOMS 0/846, JACKETS 0/515,
TIGHTS 0/402, UNDERWEAR 0/145, BRASSIERE 1/254, OUTFITS 3/443, TOPS 3/183.
Morph spots (evidence, not gate-ingested): TIGHTS on Tensai@1.0 0/855;
**JACKETS on Tensai@1.0 4/676** (shoulders, STANDOFF 9.6 mm — the jacket
torso is buried inside the morphed chest; see eye-check).

## Eye-check findings (I read every render — 25 posed-full + 25 posed-tq + 22 closeups + variants + morph spots)

1. **SHOES — VISIBLE poke-through (major, gate-blind).** Skin breaks through
   both white boots on the shins (big hairy-skin triangles from the knee
   down) + specks at the toes. The calf is too wide for the boot; the PS-3
   fit doesn't push boots out. The gate's numeric checks all PASS SHOES
   (S4c excludes it — partial coverage; S4a 0.021 passes — skin isn't dark).
   Route: PS-3 fit (boot/calf push-out) + crush-poke-through program.
   Evidence: `renders/ps9-shoes-bind-close.png`, `ps9-shoes-posed-tq.png`.
   **Gate gap:** the raycast cannot catch "garment too small" (garment
   inside the body) — it catches skin through a *covering* garment. The S4c
   coverage bins already measure coverage per bin; a future fit-coverage
   check could use them. Not PS-9 scope.
2. **JACKETS — layer order.** The jacket torso renders UNDER Albert's
   singlet (only sleeves + collar + hem visible). On the morphed Tensai
   body the torso is buried inside the bigger chest (4 shoulder verts,
   STANDOFF). Route: PS-3 fit (jacket layering / morph-aware jacket fit).
3. **Blank/grey eyes on Albert at BASELINE (not a swap defect).** The head
   closeups show grey blank eyes (no iris) with NO swap; the EYE swap
   doesn't cause it. MAKE_UP deterministically shows normal irises (byte-
   identical reproduction). Ruled OUT by measurement: eye-joint rotation
   (J_Eye_L/R unmoved), morphs (all zero), M_EYE geometry (CPU-skinned
   verts identical), eye-texture CONTENT (identical mean/centre/dark
   fraction), eyeshadow/eyelash occlusion (hiding them changes zero
   pixels). Remaining: GPU render state the hooks can't see (stale skeleton
   bone-texture upload or material-program state after the brick's
   graft/reset cycle). Route: brick owner + rig program. Reproduction:
   `proof/diag-eyes.cjs`, `proof/diag-eyes-hide.cjs`,
   `renders/ps9-diag-eyes-strip.png`.
4. **GLASSES lens opacity (question).** The shades render opaque white —
   verify against the donor whether the lenses are meant to be white.
5. **MAKE_UP eyeshadow visibility (question).** No obvious eyeshadow colour
   in the closeup — the donor eyeshadow may be subtle or not rendering.
6. **SOCKS (minor).** A small sock edge (blue/red sliver) peeks past the
   right boot's side.
7. **TIGHTS fit (known, recorded).** Full-length tights bury below
   mid-thigh on a fatter target — reads as trunks + thigh tights. PS-3 fit
   finding, not a gate fail.
8. **COMBINATION proof gap.** No closeup was shot (not in the CLOSEUP map);
   the neck piece isn't verifiable at full-body scale. Numeric checks pass;
   the close visual is unverified.

Clean passes (visual): ARM_ACCESSORY (white wrist tape), BELT (thin white
band), BOTTOMS (full white patterned pants, knees bend clean), BRASSIERE
(white crop top, clean fit — the 1-vert S4c flag is sub-visible), CAP_HATS,
ELBOW_PADS, HAIR (Melissa long hair, Bret long hair, Pablo bob fallback),
KNEE_PADS (white pads + chain — visual clean, S1 fails on rig), MASK
(El Grande Americano, eye holes aligned), OUTFITS/TOPS (the 3-vert S4c flags
are sub-visible at hems), PIERCE, TEETH, UNDERWEAR, UPPER_ACCESSORY (black
necktie), WRIST, TIGHTS on Tensai, KNEE_PADS on Tensai, Kelly Uint16
(Animal mohawk as topknot, bind-only).

## The static class is FIXED in the repo; the donor index is stale

The donor index lists 23 `skinned:false` entries across 4 GLBs (torrie_wilson
_default 4, bret_hart_wrestlemania_12_96 17, big_e_outfit 1,
bron_breakker_outfit 1). Fetched all 4 repo GLBs via the blob API (contents
API returns 0 bytes above 1 MB — use blob API): **all four are now FULLY
SKINNED (0 unskinned meshes each)**. The local wave3h copies are pre-fix
versions. The static class's live repo extent is ZERO as of 2026-11-23;
S0-static still guards against recurrence. Follow-up (NOT PS-9's scope):
re-run `tools/customize/build_part_index.py` to refresh the index — route to
the rig program / coordinator.

## Files (PR payload, under `repo/` mirroring the repo tree)

- `tools/mcd2glb/verify_swap_gate.py` (~950 lines) — the gate.
- `tools/mcd2glb/swap_gate_pool.json` — the pool plan (25 slots, 4 targets,
  7 variants, 2 static controls, known limits).
- `tools/yobj2glb/diag_skin_exposed_ray.py` — refactored: importable
  `pose_glb()`, `count_exposed()`, `compute_skin_matrices()`,
  `skin_prim()`, `prim_tris()`; `main()` behavior-identical (verified:
  identical stdout + exit code 1 on Albert).
- `tools/customize/proof-ps9/` — the Stage C harness: `ps9-proof.js`
  (fork of `ps6-proof.js` + `ps9PartBox`, `ps9Raycast`, `skinMeshPositions`,
  `geometricNormals`, tq camera, `ps9SinkPatch` positive-control hook,
  `ps3EyeJoints`/`ps3MorphState`/`ps3EyeMeshSample` diagnostics),
  `ps9-proof.html`, `shoot-ps9.cjs` (batches smoke|slots|hair|morph|kelly|
  all), `diag-raycast.cjs`, `diag-raycast-poke.cjs`, `diag-eyes.cjs`,
  `diag-eyes-hide.cjs`, `vendor/` (three.min.js + GLTFLoader.js),
  `README.md` (workdir layout — the harness runs from a workdir with
  `base/` brick HTMLs + `assets/glb/` pool GLBs + `assets/creation/` slots
  JSON; the gate itself is fully repo-runnable).
- `docs/2k26-customize/PS9-SWAP-GATE.md` — gate spec + per-slot results.
- `docs/2K26-CUSTOMIZE.md` — new §PS-9 section.
- `docs/2k26-customize/renders/ps9-*.png` — 70 renders (posed-full + posed-tq
  per slot, hair variants, morph spots, key closeups, poke control, eye
  strip).

## Known limits (in the plan + the gate docstring)

- JOINTS_1 vector-weight path untestable on this pool (0 JOINTS_1 sets in
  all 37 pool GLBs) — S1/S2 code covers all JOINTS_\* sets; re-run against
  YOBJ merged GLBs when the rig program extends the pool.
- S4c excludes BELT/SOCKS/SHOES (partial coverage) and limb/head/accessory
  slots — the eye-check is the backstop (and it caught the SHOES boot
  poke-through the gate can't see).
- The offline graft's fit buries close garments (13–35 mm) — S4b's collapse
  ratio is fit-independent, but the graft must never be used for fitting.
- The S4c STANDOFF/CHORD diagnosis is calibrated for mid-garment pokes;
  hem-spill cases (TOPS/OUTFITS) need hem widening — the program judges.
- Three 404s in the page log on every batch (unidentified resources — the
  boot succeeds; not investigated).
- The live chain driver (hair sway in a match) is future work, not a gate
  fail (PS-6 limit).

## Follow-ups (not PS-9's scope — routed)

1. KNEE_PADS + Big E SHOES vector-weight strip → universal rig.
2. BRASSIERE/OUTFITS/TOPS hem micro-pokes (1–3 verts) → crush-poke-through
   program (nudge / hem widening / accept).
3. SHOES boot poke-through (visible, both shins) → PS-3 fit +
   crush-poke-through program.
4. JACKETS layer order (under the singlet; buried on morphed Tensai) →
   PS-3 fit.
5. Blank-eyes render state (Albert baseline) → brick owner + rig program.
6. Donor-index refresh (`build_part_index.py`) → rig program / coordinator.
7. Full-length tights burying on fatter targets → PS-3 fit.
8. GLASSES lens opacity + MAKE_UP eyeshadow visibility → verify against
   donors (whoever owns the head-slot donors).
9. Future S6 fit-coverage check from S4c's coverage bins (catches
   "garment too small") → gate follow-up, not this lane.
