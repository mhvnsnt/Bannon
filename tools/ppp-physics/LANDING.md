# LANDING — PPP + M-Hero physics pull-in (lane C2)

This package is ready to land on `muse/web-upgrade` as ONE PR. The lane
that built it was stopped from doing git/push work by an execution-risk
flag, so the landing lane does the git/API work from this package.

## Pre-flight

1. **Re-fetch the base manifest.** The package's `src/modules/manifest.json`
   was built from the web-upgrade manifest as of the #291 merge (7 modules:
   editor, canon_model_alias, perf_boot, perf_match, perf_frame, facepaint,
   bannon_showcase_match). If web-upgrade's manifest has changed since,
   rebuild: take the CURRENT web-upgrade manifest and append the same 10
   entries (same order, same `states` text) — do NOT overwrite newer base
   entries. The 10 entries live in the package manifest; copy them, don't
   retype them.
2. **Check for collisions.** `src/modules/` must not already contain any
   of the 10 `BANNON_PPP_*` / `BANNON_MHERO_*` files, and
   `assets/physics/` must not already contain `ppp/` or `mhero/`. If the
   western-heart lane (C1) landed PPP cores first, the filenames differ
   (C1 uses its own namespace) — no collision expected, but verify.
3. **Re-run the harness** from the package root — it must still be 123/123:
   `node tools/ppp-physics/harness.cjs`
4. **Re-run `node --check`** on all 10 modules.

## Landing steps

1. Branch from `muse/web-upgrade` (name suggestion: `muse/ppp-mhero-physics`).
2. Copy the package onto the repo root, preserving layout:
   - `src/modules/*.js` (10 files) + `src/modules/manifest.json`
   - `assets/physics/**` (58 files)
   - `tools/ppp-physics/*` (assemble.py, SOURCES.md, harness.cjs, this file)
   - `docs/physics/PPP-MHERO-PULLIN.md`
   - Do NOT copy `package/README.md` to the repo root (it is the package
     index, not a repo doc).
3. Run the real build: `node scripts/build_web.cjs` (or the repo's build
   command). It must exit 0 — `moduleFiles()` errors if a `.js` is on
   disk but not in the manifest, or vice versa. Confirm the 10 modules
   appear in the built HTML at the `<!--@BANNON_MODULES@-->` position.
4. Smoke the built HTML in a headless browser if available: no console
   errors at load; `window.BANNON_PPP_RIG` etc. all present;
   `BANNON_PPP_CONTACT.probeRapier()` returns ok (real 0.14.0 — this is
   the live verification the harness could not do).
5. **Gitleaks before push** (per lane rules).
6. Push + open the PR vs `muse/web-upgrade`. PR body: link
   `docs/physics/PPP-MHERO-PULLIN.md` and state the harness result
   (123/123) plus the honest gaps (Rapier 0.14 live verification, Jolt
   vendor, three-mesh-bvh, face-paint PNGs, CUSTOMIZE engine dependency).
7. **Verify every blob on origin** after push (per lane rules).

## Push batching (the GLB bulk)

The package is 8.7 MB, 7.9 MB of it accessory GLBs. If landing via the
Data API (`api_push.py`): batch ≤ ~3 MB escaped per push (transport 413s
above ~3.5 MB escaped even though the CLI validation limit is 16 MiB).
Suggested split:
- Batch 1: the 10 modules + manifest + docs + tools (~0.7 MB).
- Batch 2: `assets/physics/ppp/` + `assets/physics/mhero/facepaint/` + the
  7 accessory manifests (~0.4 MB).
- Batches 3–5: accessory GLBs by slot (~2–3 MB each).
No single GLB is near the 100 MB GitHub file limit (largest is under
1 MB), so no file splitting is needed — only batch splitting.

## After landing (follow-ups, NOT part of this PR)

- Live Rapier 0.14.0 verification of the contact rig (isolated from the
  match world until the #291/#273 match-world crash is fixed).
- Jolt vendor file into `assets/vendor/jolt/` (~3.2 MB WASM).
- three-mesh-bvh vendoring with a fresh r128 check.
- Author the 12 face-paint pattern PNGs into
  `assets/physics/mhero/facepaint/patterns/`.
- Bannon face-paint profiles via `registerProfile()`.
- CUSTOMIZE engine (v1.1.0) landing, so the M-Hero providers activate.
- A real device run before Mars sees any of it.
