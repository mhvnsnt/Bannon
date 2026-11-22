# three.ws retarget — vendored notice

**What:** `@three-ws/retarget` version **0.1.2**, the published npm dist
(`dist/index.mjs`), vendored verbatim as `three-ws-retarget.mjs` in this
directory, with the npm `package.json` metadata copied as
`three-ws-package.json` and hand-written minimal TypeScript declarations
in `three-ws-retarget.d.ts` (the package ships no types).

**Source:** npm registry, `https://registry.npmjs.org/@three-ws/retarget`
(tarball fetched 2026-11-21, pull lane F). The upstream repo is
`nirholas/three.ws` (`packages/retarget`); the armgit mirror URL from the
hunt 404s, so npm is the verified artifact. Homepage: https://three.ws

**License:** Apache-2.0 (per the package's `package.json` `"license"` field).
License facts only, per Mars's 2026-11-21 order that licensing never blocks
a pull.

**Integrity (npm registry metadata, 2026-11-21):**
- tarball sha512:
  `uzyZuNRSWIzBbzrfmT+KSB3ahIkwMr9j+vnO3njKtIaagzJA/zLdjVsL+JUahYgZjBHnvEjKOIkuxxbe5V5Ymw==`
- tarball shasum: `1855fc63d1160e892fb804ffe8e879761636dafb`

**Version / peer notes:**
- Peer dependency: `three >= 0.150.0`. The live Bannon HTML runs Three.js
  **0.128** (global script), so this dist is for the **TS/ESM build path
  only** — the live HTML uses the dependency-free retarget brick
  (`tools/bricks-2k26/BANNON_RETARGET.html`), which re-implements the same
  math (three.ws `q' = L·q·R`, cross-checked to 0.0000° in the harness).
- `sideEffects: false`, `"type": "module"`, Node `>= 18`.

**What Bannon uses from it:** `retargetClipToObject` (one clip library
plays on any skeleton — Mixamo/VRoid/Daz/Blender/Unreal rigs),
`canonicalizeBoneName`, `CANONICAL_BONES` / `CANONICAL_REST` /
`CANONICAL_REST_WORLD`, `parseClipJSON`, `AnimationManager` (runtime,
unused by the bridge). See `../bannon-retarget-bridge.ts`.

**Upgrading:** fetch the new tarball from the npm registry, replace
`three-ws-retarget.mjs` + `three-ws-package.json`, re-check
`three-ws-retarget.d.ts` against the new export list, and re-run the
retarget harness (`tools/retarget/verify_retarget.cjs`).
