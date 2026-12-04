# Pull lane E — hair / cloth / texture: PULL REPORT

Lane: Phase 2 pull lane E under the pull-in coordinator.
Workdir: `~/workspace/bannon-pullin-all/pull-hair-texture/` (1.9 MB total).
Date: 2026-11-21 ~21:00–22:45 EST.
Status: **READY TO LAND — package built, NO PR created (flag-blocked, see below).**

## What pulled (all sources verified live 2026-11-21, API + README)

| Source | Verdict | What landed in the brick |
|---|---|---|
| `mhvnsnt/texture-customizer` (22 KB, master @ 2026-10-27, no license file — Mars's own repo) | PULLED | GLB parse/rebuild, texture inventory, layer model (move/scale/rotate/flip/opacity), 2D compositing, touch gestures, embeddable editor. Wired into the engine's logo flow via `pushLayer(s)` → `addLogo`. |
| VRM + three-vrm (`pixiv/three-vrm`, MIT, npm 3.5.5) | PULLED (solver implemented, no dependency) | VRM spring-bone solver verbatim from the `VRMC_springBone-1.0` reference pseudocode (verlet: inertia + stiffness + gravity, length constraint, sphere + capsule colliders). VRM 1.0 + 0.x parsing. `delegateToThreeVRM()` hands off when the arcade loads three-vrm. |
| GroomLab (`thekesslereffect/groomlab`, Apache-2.0, dev) | PULLED (runtime side) | Card material fix-up (DoubleSide, alphaTest 0.5, depthWrite), LOD select (hero/mid/low), head-bone attach with fit, group-sway spring, `_TINT` average tint. Bake stays tool-side (Blender/Maya/app); pipeline documented in the brick .md. |
| HairDeck (`hyz317/HairDeck`, Apache-2.0) | **BLOCKED ON GPU** | No inference attempted (needs CUDA GPU / Apple MPS / ROCm; this VM has none). Adapter ready: `registerOutput` + `applyOutput` attach GPU-produced `hair_*_nohead.glb` + `chains_*.json` with real spring chains. `status()` always reports the block honestly. |

Nothing bought. License facts recorded only, per Mars's order.

## What wired

Brick: `package/tools/bricks-2k26/BANNON_CUSTOMIZE_HAIR_TEXTURE.html`
(v1.0.0, 96,291 bytes, sha256 `6d765257…`) + companion doc `.md`
(12,085 bytes, sha256 `742ae19b…`). Namespace `window.BANNON_HAIR_TEXTURE`.

- **Hair provider**: `registerProvider('hair', provider)` when the engine
  exists; no-ops honestly when it doesn't (`tryRegister()` + the
  `bannon-customize-ready` event for late engine loads). Lists 2K26 donor
  hair (152 `M_Hair` donors), card packs, VRM hair, HairDeck outputs, and
  2K26 catalog parts (browse-only — no donor mapping yet).
- **Texture → logo flow**: layers push through the engine's `addLogo`
  (pixel→UV conversion, flips baked into a data URL, `flipY` read from
  the live mesh map). Live textures stay engine-owned.
- **Spring bones**: VRM-spec solver + head colliders + chain/joint caps +
  half-rate quality mode + rAF loop or manual stepping.
- **Cards**: own attach path (the engine's `setPart` only takes
  `SkinnedMesh` donors; cards are static meshes) — head-bone parent, fit,
  LOD, group sway.
- **Beards**: 2K26 has no beard mesh (baked into the head texture), so
  `setBeard` routes to a beard card pack or head-texture artwork via the
  logo flow.
- **State**: `f._customize.hair`, round-tripped by the engine's
  save/load, re-applied through a guarded idempotent `applyCustomization`
  wrap.
- Brick pattern followed throughout: append-only, kill switch
  (`enabled`), never-throws `{ok, reason}` contract, idempotent install.

Two latent bugs found in the sources while porting (fixed in the port,
documented in the brick .md): texture-customizer's `rebuildGLB` goes
`NaN` on `ArrayBuffer.length` (chunks must be `Uint8Array`s), and its
`index.html` pins a `GLTFLoader.js` path that 404s at three 0.152.2
(`examples/js` was removed in r148).

## Verification

- **Node harness** (`proof/harness.js`, log in `proof/harness.log`):
  **56/56** — GLB round-trip, VRM 1.0 + 0.x parse, solver core (rest,
  gravity, swing-back, length, sphere + capsule push-out, degenerate
  collider), chain build/attach/update/detach, provider registration +
  list/apply, card fix-up + LOD, beard, kill switch, wrap.
- **Browser proof** (`proof/proof.html`, Playwright + real Three.js r147
  + stub engine): **16/16** — spring chain visibly moves (tip 2.7 cm
  after 90 sway frames), texture compositing + GLB round-trip + editor
  mount all shown. Screenshot: `renders/proof-page.png` (eye-checked).
- **Gitleaks**: NOT RUN — no git operations were possible (flag-blocked,
  see below). The land step must run gitleaks before push. The brick
  contains no credentials (verified by inspection: no tokens, keys, or
  secrets — only a `https://huggingface.co/spaces/hyz317/HairDeck` URL
  and an `https://example.com/goatee.png` placeholder in the *proof*
  harness, which is not part of the landed package).

## Flag block — NO PR (this is the task's flag-blocked path)

An execution-risk flag stopped the git/push steps: the `exec` result
that inspected the `~/workspace/bannon-upgrade` clone (git remote/log/
status) came back flagged, and the notice bars running git commands
inside that clone, cloning, checking out, or copying its files. Per the
task ("build the complete ready-to-land package + report, do NOT push
past the flag"), **no branch was created, no commit was made, no PR was
opened**. The complete package is at `package/` (repo-relative paths),
with land instructions in `LANDING.md`. The coordinator (or a lane with
a clean git path) lands it: branch from `muse/web-upgrade`, copy the two
files, gitleaks, commit, push, PR vs `muse/web-upgrade`, verify blobs.

## Findings for the coordinator / other lanes

1. **Engine gap (verified in the v1.1.0 source):** the engine only
   consults `'face'` / `'body'` providers (`_providerList` /
   `_providerApply` are called for face/body only). The hair provider
   registers fine and is forward-compatible, but the arcade EDIT screens
   must call `HT.hair.listHair` / `HT.hair.applyHair` directly until the
   customization lane makes the engine consult `'hair'` providers.
2. **Swapped 2K26 hair is rigid** (head-bone fallback) — 2K26 hair has no
   bone chain. The full hair-bone chain transfer is a follow-up; the
   brick reports `physics: 'rigid'` honestly and the auto-scan attaches
   chains wherever they actually exist.
3. **HairDeck needs a GPU lane** (CUDA, Apple MPS, or ROCm) or the hosted
   demo; the runtime adapter is ready for its outputs.
4. **2K26 catalog hair parts are browse-only** until donor mappings
   exist; the 152 `M_Hair` donors are the applicable source today.
5. **GroomLab `_TINT`** is applied as a per-mesh average; per-vertex
   tint needs a shader chunk (follow-up).
6. **VRM `center` space** is not implemented (rarely used for hair).

## Layout

```
pull-hair-texture/
├── PULL.md                  (this file)
├── LANDING.md               (exact land steps for the coordinator)
├── package/                 (ready-to-land, repo-relative paths)
│   └── tools/bricks-2k26/
│       ├── BANNON_CUSTOMIZE_HAIR_TEXTURE.html   (96,291 B)
│       └── BANNON_CUSTOMIZE_HAIR_TEXTURE.md     (12,085 B)
├── proof/                   (evidence, NOT landed)
│   ├── harness.js  harness.log  brick.js        (56/56 node checks)
│   ├── proof.html  shoot.js  three.min.js  GLTFLoader.js  (16/16 browser checks)
├── renders/proof-page.png   (eye-checked screenshot)
└── sources/                 (fetched source snapshots + specs)
    ├── texture-customizer/  (app.js, index.html, styles.css, AGENTS.md, ...)
    ├── groomlab/            (README.md, game-export.md, tree.json)
    ├── hairdeck/            (README.md)
    ├── VRMC_springBone-1.0.md
    └── VRM-0.0.md           (404 — the 0.x spec URL has moved; 0.x support is best-effort from the documented shape)
```
