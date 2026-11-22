# BANNON_CUSTOMIZE_HAIR_TEXTURE — hair / cloth / texture pull-in

Phase 2 lane E (pull-in coordinator). Brick: `BANNON_CUSTOMIZE_HAIR_TEXTURE.html`
(v1.0.0, ~95 KB). Appends to the CUSTOMIZE engine (`window.BANNON_CUSTOMIZE`
v1.1.0); never replaces it. Loads before or after the engine: it registers its
providers when the engine exists and no-ops honestly when it doesn't.

Contract: every public op returns `{ ok, reason? }` and never throws.
Promise ops resolve to that shape and never reject.
Kill switch: `window.BANNON_HAIR_TEXTURE.enabled = false` blocks all ops.

## Sources (all verified live 2026-11-21; license facts only)

| Source | Verified | Facts |
|---|---|---|
| `mhvnsnt/texture-customizer` (master @ 2026-10-27) | API 2026-11-21 | 22 KB. No license file in the repo (Mars's own repo). `app.js` 19,654 B, sha256 `5db25a1b…`. Ported: GLB parse/rebuild, texture inventory, layer model, 2D compositing, touch gestures. |
| `pixiv/three-vrm` (MIT) | API + npm 2026-11-21 | Repo 127 MB; npm `@pixiv/three-vrm` latest 3.5.5, MIT, 2.5 MB unpacked. The brick implements the VRM spring-bone solver itself (no npm dependency); three-vrm can take over via `delegateToThreeVRM()`. VRM spec: `vrm-c/vrm-specification`, `VRMC_springBone-1.0`. |
| `thekesslereffect/groomlab` (Apache-2.0) | API 2026-11-21 | 46 MB, dev branch, pushed 2026-11-22. Card bake + glTF writer (`engine/core/src/card_bake.cpp`, `gltf_writer.cpp`), Blender addon. The bake is tool-side; the brick carries the runtime side (fix-up, LOD, attach). |
| `hyz317/HairDeck` (Apache-2.0) | API + README 2026-11-21 | **BLOCKED ON GPU.** Inference needs a CUDA GPU (Linux/Windows, PyTorch 2.8 + CUDA 12.8), Apple silicon MPS, or ROCm. This VM has none; no inference attempted. Adapter ready for GPU-produced outputs (see below). |

Two latent bugs found in the sources while porting (both fixed in the port,
both noted here so the source repos can be fixed too):

1. **texture-customizer `rebuildGLB`**: chunks are `ArrayBuffer`s, which have
   no `.length` — the offset math goes `NaN` and the rebuild throws
   "offset is out of bounds". The port wraps slices in `Uint8Array`.
2. **texture-customizer `index.html`** pins `three@0.152.2/examples/js/loaders/GLTFLoader.js`,
   which 404s (`examples/js` was removed in r148) — the PWA's 3D preview
   cannot load its loader at that version. The proof here uses r147, where
   the path exists.

## What it does

### 1. Texture editor (`HT.texture`) — texture-customizer, wired to the engine

- `parseGLB(buf, name)` / `rebuildGLB(glb, replacements)` / `listTextures(glb)` /
  `extractTextureCanvas(glb, textureIndex)` — GLB round-trip. `rebuildGLB`
  takes explicit `[{textureIndex, canvas}]` replacements (the source rebuilt
  every texture each time).
- Layers: `newLayer(img, {x, y, scale, rot, flipH, flipV, opacity})`,
  `layerSize`, `hitTest` (topmost first), `composite(baseCanvas, layers)` —
  composites into a NEW canvas, never mutates the base.
- `pushLayer(f, slot, layer, texSize)` / `pushLayers(...)` — the engine
  bridge: converts pixel-space layers to the engine's UV layer model and
  pushes them through `BANNON_CUSTOMIZE.addLogo`, so pushed layers stack
  with logos/paint and survive rebinds. Flips are baked into the layer
  image first (the engine's layer model has no flip). `flipY` is read from
  the live mesh map when found (GLTFLoader textures are `flipY=false` by
  default); otherwise assumed `false` and reported as `flipYAssumed: true`.
- `mountEditor(el, {glbUrl, fighter, slot})` — embeddable touch editor:
  Load GLB (file/URL), texture picker, 2D canvas (drag to move, pinch to
  scale uniformly, twist to rotate — the source gestures), Add image /
  Flip H / Flip V / Delete / Apply / Push-to-fighter / Export GLB.
  Returns `{ok, editor}`; `editor.destroy()` removes the UI.

Live fighter textures stay owned by the engine (its logo system
re-composites from pristine on every change); direct canvas editing is for
standalone GLB files. The editor's Export GLB writes a `*_custom.glb` with
the edited texture baked in.

### 2. Spring bones (`HT.springs`) — VRM, no dependency

A VRM-spec verlet solver, implemented from the `VRMC_springBone-1.0`
reference pseudocode: inertia + stiffness + gravity, length constraint,
sphere + capsule colliders (3 projection passes — push-out and the length
constraint fight each other, so one pass leaves a small re-penetration),
rotation via `initialLocalRotation * fromTo(boneAxis, to)`. Degenerate
case (tail exactly on a collider centre/axis) falls back to the
bone-to-tail direction instead of pushing nowhere.

- `parseVRM(glbJson)` — VRM 1.0 (`extensions.VRMC_springBone`) and VRM 0.x
  (`extensions.VRM.secondaryAnimation.boneGroups`, best-effort).
- `attach(f, {glbJson, sceneRoot} | {bones, params, colliders})` — builds
  chains from VRM data, manual bone lists, or an auto-scan for hair-named
  bone chains. Returns `{ok, chains, physics: 'spring' | 'rigid'}` —
  `'rigid'` is the honest answer when no chain data exists (e.g. swapped
  2K26 hair, which has no bone chain).
- `addChain(f, bones, params, colliders)`, `detach(f)`,
  `detachChain(f, name)`, `update(dt)`, `startLoop()` / `stopLoop()`.
- `config`: `maxChains` 32, `maxJointsPerChain` 16, `quality`
  `'full' | 'half'` (half steps every other frame at 2×dt).
- `delegateToThreeVRM(vrm)` / `threeVrmAvailable()` — hand VRM avatars to
  three-vrm when the arcade loads it; the built-in solver still runs for
  non-VRM chains.
- Not implemented: VRM `center` space (rarely used for hair).

### 3. Hair provider (`HT.hair`) — `registerProvider('hair', ...)`

- `listHair(f, {search, catalogLimit})` — 2K26 donor hair (152 `M_Hair`
  donors from the engine donor index — real, applicable), GroomLab card
  packs, VRM hair, HairDeck outputs, then 2K26 catalog parts
  (**browse-only**: a catalog part has no donor mapping until one is
  recorded; apply returns `catalog-part-needs-donor`).
- `applyHair(f, id, value)` — routes by prefix: `2k26:` → engine
  `setHair` + spring auto-scan; `cards:` → card attach; `vrm:` → VRM
  attach; `hairdeck:` → HairDeck attach; `catalog:` → honest failure.
- `setHairColor(f, hex)` — engine `setColor('HAIR')` when present, else a
  direct material tint (shared materials cloned first, like the engine).
- `setBeard(f, beardId, {url, place})` — 2K26 has **no beard mesh** (baked
  into the head texture — slot-map note, PR #268), so a beard is either a
  beard card pack or artwork composited onto the head texture through the
  engine's logo flow. `beardId: null` removes it.
- `removeHair(f)` — detaches card/VRM hair, removes donor hair via the
  engine, restores the fighter's own hair meshes, clears state.
- `registerVrmHair({id, name, url})`.
- **Engine gap (verified in the v1.1.0 source):** the engine only consults
  `'face'` / `'body'` providers today (`_providerList` / `_providerApply`
  are called for face/body only). The hair provider registers fine and is
  forward-compatible, but the arcade EDIT screens should call
  `HT.hair.listHair` / `HT.hair.applyHair` directly until the engine
  consults `'hair'` providers. Flagged for the customization lane.

Hair state is recorded on `f._customize.hair` (additive — the engine's
`getCustomization` / save / load round-trip it) and re-applied through a
guarded, idempotent wrap on `applyCustomization` (flag
`__hairTexture`). Incoming state is authoritative: absent `hair` clears.

### 4. Hair cards (`HT.cards`) — GroomLab runtime side

GroomLab glTF card format (from `docs/reference/game-export.md`): Y-up
meters, `<name>_cards` / `<name>_hero|_mid|_low` LOD nodes, optional
`<name>_scalpCap`, `TEXCOORD_0` atlas + `TEXCOORD_1` root-to-tip, `_TINT`
per-card tint, `alphaMode` MASK cutoff 0.5, double-sided.

- `fixup(root)` — DoubleSide, `alphaTest` 0.5, `transparent: false`,
  `depthWrite: true`. `_TINT` is applied as a **per-mesh average** tint
  multiplied into `material.color` (per-vertex tint needs a shader chunk —
  follow-up, reported as `mode: 'average'`).
- `selectLOD(root, 'hero' | 'mid' | 'low' | 'cards')` — scalp cap always
  stays visible.
- `registerCardPack({id, name, url, lod, beard})` / `listCardPacks()` /
  `removeCardPack(id)`.
- `attachCardHair(f, packOrUrl, {lod, sway, swayParams})` — the engine's
  `setPart` only takes `SkinnedMesh` donors, and cards are static meshes,
  so this is the brick's own attach path: the card group parents to the
  head bone, fits by head-bounds scale (clamped 0.5–2), centres on the
  head, hides the fighter's own `M_Hair` / `M_Hair2`, fixes materials,
  selects the LOD, and (unless `sway: false`) adds a 1-joint group-sway
  spring — the whole hairstyle sways as one piece. Per-strand motion
  needs a bone chain (HairDeck chains, or a groom authored with one).
  Returns `{ok, meshes, hidden, physics: 'group-sway' | 'rigid', lod}`.

**GroomLab pipeline (tool-side, for the artist lane):** groom in GroomLab
/ Blender / Maya → Cards node (LOD Hero/Mid/Low) → Bake Maps →
Export glTF Cards (`binary=True`, `alpha_mode="mask"`,
`alpha_cutoff=0.5`) → drop the `.glb` under
`assets/creation/hair/cards/` → `registerCardPack({id, name, url})`.
Bake once per hairstyle; the runtime cost is one static mesh + one
spring joint.

### 5. HairDeck adapter (`HT.hairdeck`) — blocked on GPU

- `status()` — always reports `{available: false, blocked: 'gpu'}` with
  the alternatives (Apple silicon MPS, AMD ROCm container, hosted demo at
  `https://huggingface.co/spaces/hyz317/HairDeck`).
- `registerOutput({id, name, glbUrl, chainsUrl, vrmUrl})` — `glbUrl`
  should point at the `hair_<seed>_nohead.glb` (the head-proxy variant
  would double the head).
- `chainsSchema()` — documents the accepted chains JSON shapes
  (HairDeck's `chains_<seed>.json` plus VRM-1.0-style springs; joints by
  bone name preferred, node index accepted where resolvable).
- `applyOutput(f, id)` — attaches the nohead GLB as card hair, then
  builds real spring chains from the chains JSON when present (and drops
  the group sway in favour of the real chains). No inference anywhere in
  this brick.

## Loading

```html
<script src="tools/bricks-2k26/BANNON_CUSTOMIZE.html"></script>
<script src="tools/bricks-2k26/BANNON_CUSTOMIZE_HAIR_TEXTURE.html"></script>
<script>
  // If the engine loads after this brick:
  BANNON_HAIR_TEXTURE.tryRegister();
  // or: window.dispatchEvent(new Event('bannon-customize-ready'));
</script>
```

## Verification (this lane)

- Node harness (`proof/harness.js` in the lane workdir): **56/56**
  checks — GLB parse/rebuild round-trip, VRM 1.0 + 0.x parsing, solver
  core (rest stability, gravity, swing-back, length constraint, sphere +
  capsule push-out, degenerate collider), chain build/attach/update/
  detach, provider registration + list/apply, card fix-up + LOD, beard
  via head texture, kill switch, `applyCustomization` wrap.
- Browser proof (`proof/proof.html` + Playwright, real Three.js r147 +
  stub engine): **16/16** checks, screenshot in `renders/proof-page.png`
  — spring chain visibly moves (tip 2.7 cm after 90 sway frames),
  texture compositing + GLB round-trip + editor mount all shown.

## Honest limits / follow-ups

1. Swapped 2K26 hair is rigid (head-bone fallback) — 2K26 hair has no bone
   chain. The full hair-bone chain transfer is a follow-up (needs a chain
   authored or transferred onto the swapped hair).
2. Card hair gets group sway, not per-strand motion, unless chains are
   supplied (HairDeck chains, or a groom authored with a chain).
3. GroomLab `_TINT` is a per-mesh average; per-vertex tint needs a shader
   chunk.
4. VRM `center` space is not implemented.
5. The engine does not consult `'hair'` providers yet (see §3).
6. HairDeck generation needs a GPU lane (CUDA, Apple MPS, or ROCm) or the
   hosted demo; the runtime adapter is ready for its outputs.
7. 2K26 catalog hair parts are browse-only until donor mappings exist;
   the donor list (152 `M_Hair` donors) is the applicable source today.
