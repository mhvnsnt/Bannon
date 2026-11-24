# PS-9 Stage C proof harness

The browser half of the swap gate (`tools/mcd2glb/verify_swap_gate.py`,
Stage C: S3 hair chain, S4a dark pixels, S4c raycast). Headless Chromium
(Playwright + SwiftShader), the real brick (`BANNON_CUSTOMIZE` v1.6.0,
re-extracted from the workdir HTML on every run) + real GLBs.

## Layout (workdir)

The harness runs from a **workdir**, not from the repo tree directly:

```
<workdir>/
  proof/            <- copy of this directory (ps9-proof.js, ps9-proof.html,
                       shoot-ps9.cjs, diag-*.cjs, vendor/)
  base/             <- BANNON_CUSTOMIZE.html + BANNON_BODY_MORPHS.html
                       (copies from tools/bricks-2k26/); the shooter
                       re-extracts brick.js / bodymorphs.js from these
                       on every run -- never edit the extracted files
  assets/
    glb/            <- the pool GLBs (flat; see swap_gate_pool.json)
    creation/       <- wwe2k26-customize-slots.json (+ donors registry)
  renders/          <- screenshots + shoot-ps9-results-<batch>.json
  node_modules/     <- playwright-core (or a symlink to a lane that has it)
```

Run: `node proof/shoot-ps9.cjs [--batch smoke|slots|hair|morph|kelly|all]`
(default `all`). The gate ingests `renders/shoot-ps9-results-all.json`
via `--browser-results`.

## Files

- `ps9-proof.js` — fork of the PS-6 proof page + PS-9 additions:
  `ps9PartBox()` (part screen bbox, measured on the posed front camera
  right before its screenshot, so it matches the S4a image exactly),
  `ps9Raycast()` (S4c: coverage bins + two-way ray + neighbour-consistency
  + the v1.6.0 opening exclusion — a flagged vert with no garment vertex
  within 25 mm is an opening, not a breach; see PS9-FIX-PROOF.md;
  set `window.ps9RaycastBrute = true` for brute-force — the shooter does:
  the triangle grid under-reports reverse-ray hits by ~2 verts and the
  S4c bar is 0), `skinMeshPositions()` (CPU skinning via bone matrices),
  `geometricNormals()`, the `tq` (three-quarter) camera,
  `ps9SinkPatch()` (positive control — sinks a local patch of the attached
  part's bind positions so the skin pokes through), `ps3EyeJoints()` /
  `ps3MorphState()` / `ps3EyeMeshSample()` (eye-finding diagnostics),
  `ps9FitDiag()` (fit diagnostic — per-mesh inside-pushed / inside-cluster
  counts, per-leg ellipse depth, chest-cluster profile, guard-push
  histogram, cover-layer clearance; see diag-fit.cjs).
- `shoot-ps9.cjs` — the shooter. Per slot: bind full + closeup (head/limb
  slots) + posed full (part bbox measured first) + posed tq + raycast
  (7 garment slots only). Batches: smoke (TIGHTS + HAIR), slots (all 25),
  hair (Melissa chain bends + Pablo fallback + Bret regression), morph
  (TIGHTS/KNEE_PADS/JACKETS on Tensai at Body_Tensai@1.0, zeroed first),
  kelly (Uint16 HAIR Animal→Kelly, bind-only).
- `diag-raycast.cjs` — one-off S4c calibration diag (TIGHTS on Albert,
  posed; grid vs brute-force + per-bin coverage + exposed-vert samples).
- `diag-raycast-poke.cjs` — S4c POSITIVE CONTROL: sinks a 4 cm patch of
  the trunks 20 mm; the raycast must flag the skin verts over the patch
  (2 verts, STANDOFF, mean 18.7 mm on the calibration run).
- `diag-fit.cjs` — fit diagnostic runner (PS-9 fix, v1.6.0): per-slot
  `ps9FitDiag` + S4c raycast + screenshots, with `--morph` for the
  Tensai@1.0 cases and `--morph-only` for morph alone. Writes
  `work/diag-fit-base.json` / `work/diag-fit-morph.json` incrementally
  (per-slot merge, so partial results survive a crash).
- `diag-eyes.cjs` / `diag-eyes-hide.cjs` — reproduction for the blank-eyes
  finding (Albert's eyes render grey/blank at baseline; MAKE_UP
  deterministically shows irises; eye joints / morphs / geometry / texture
  content all ruled out — see PS9-SWAP-GATE.md).
- `vendor/` — three.min.js + GLTFLoader.js (three r128, as the PS-3 proof
  used), so the page loads standalone.

## Notes

- Chromium: the scripts find the newest `~/.cache/ms-playwright/chromium-*`
  build (no `chromium.launch()` default — the sandbox needs the explicit
  executable path + `--no-sandbox --disable-gpu --use-gl=swiftshader`).
- The proof pose is the PS-3 modest pose (neck/shoulders/elbows/knees/spine
  — canonical skeletons only; never pose a mirrored skeleton).
- Targets must be crush-gated (C1 not FAIL) + canonical (A9 upright);
  Kelly is bind-only (mirrored).
