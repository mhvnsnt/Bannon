# BANNON_CUSTOMIZE — API Reference for the Arcade EDIT Screens

The customization ENGINE for Bannon (Mars's order 2026-11-21, extended
~19:19 the same day): full character editing like WWE 2K26 + MDickie
Wrestling Empire — change any character's NAME, HEIGHT, WEIGHT, FACE,
BODY, HAIR, OUTFIT — change them into a completely different person if
wanted. On every character, fully editable like a created superstar.

Engine version: **1.6.0** (v1.0 = clothes/colors/logos/paint; v1.1 adds
name, height, weight, face/body sculpt, body blends, and providers;
v1.2 = slot-map fit; v1.3 = limb/garment/morph-aware fit; v1.4 =
hair-chain copy + graft guard; v1.5 = beards; v1.6 = PS-9 swap-gate
fixes — chest/per-leg/garment-aware fit).

This document is the interface the arcade side's 2K26 EDIT screens call.
The engine lives in `tools/bricks-2k26/BANNON_CUSTOMIZE.html`
(`window.BANNON_CUSTOMIZE`); the typed React wrapper is
`src/data/customize-wiring.ts` (same function names, `customize` prefix —
e.g. `customizeSetPart`). The brick adds **no UI** — the EDIT screens own
all of it.

## Quick start

```js
const B = window.BANNON_CUSTOMIZE;
await B.loadData();                       // catalog + slots + donors + paint
const f = fighterFor('p1');               // any { model, modelUrl } fighter

await B.setPart(f, 'OUTFITS', 'assets/models/2k26/bret_hart/bret_hart_wrestlemania_12_96.glb');
B.setColor(f, 'WRIST', 0xff0000);         // bright red wrist tape
await B.addLogo(f, 'M_Body', 20613, { u: 0.5, v: 0.5, w: 0.3, h: 0.3 });
await B.setFacePaint(f, 'vpw2_02');       // green U-design paint
await B.addBeard(f, 'full', { color: '#8a8378' }); // gray full beard
B.setName(f, 'Locomotive Prime');         // rename
B.setHeight(f, 2.03);                     // grow to 2.03 m
B.setWeight(f, 145, 120);                 // 145 kg from a 120 kg base
B.setFaceSculpt(f, 'faceJawW', 1.5);      // wider jaw (needs morph targets)
B.setBodySculpt(f, 'chest', 1.4);         // bigger chest (needs morph targets)
B.saveCustomization('LOCOMOTIVE', f);     // persists to localStorage
```

Every operation returns `{ ok: true, ... }` or `{ ok: false, reason }`
(never throws). Async operations (part swaps, logos, paint, beards) return
Promises. `reason` values are stable strings — show them in the UI when an
op fails (e.g. `no-such-mesh-on-model`, `donor-has-no-such-mesh`,
`no-texture`, `image-load-failed`).

## Concepts

**Fighter.** Every operation takes the fighter object (`{ model,
modelUrl }` — what `fighterFor()` returns). The engine works standalone on
any fighter-like object, so the EDIT screens can drive a preview fighter
that isn't in a match.

**State.** The customization state lives on the fighter (`f._customize`)
and survives model rebinds: when the engine (re)binds a model,
`applyShapeMorphs` re-applies the stored state automatically. The state is
plain JSON — see `getCustomization`.

**Slots.** A "slot" argument is either a GLB mesh name (`'M_Tights'`) or a
2K26 CAS category (`'TIGHTS'`). Categories resolve through the slot map
(`assets/creation/wwe2k26-customize-slots.json`, 54 categories: 25 mesh /
23 texture / 6 unmapped). Mesh-name arguments work even for meshes no
category covers.

**Kill switch.** `BANNON_CUSTOMIZE.enabled = false` blocks all operations
(they return `{ ok: false, reason: 'disabled' }`).

## Data loading

| Call | What it does |
|---|---|
| `loadData()` → `Promise<status>` | Fetches the catalog, slot map, donor index, paint registry. Each file is optional — a missing file degrades the engine (fewer browsable parts) but never breaks operations that don't need it. Cached: repeat calls return the same promise. |
| `status()` | `{ enabled, version, dataAttempted, catalog, catalogParts, slots, slotCategories, donors, donorMeshes, paintDesigns, hooks: { three, gltfLoader, bodyMorphs, creation210, images, applyShapeMorphs, targetHeight, heightHookInstalled, dnaMap, loadFighterModel, modelSources }, providers: { face, body, parts, hair } }` — use it for a diagnostics line in the EDIT screen. |

Catalog fallback chain: the named catalog (`wwe2k26-caw-parts.named.json`,
PR #255, 14,440 parts) → the runtime parts JSON (`wwe2k26-caw-parts.json`,
PR #257, ID-only) → PR #210's category list (counts only). The engine does
not copy other PRs' data files — it reads them where they live.

## Browsing (for the EDIT screen lists)

| Call | Returns |
|---|---|
| `listCategories()` | All 54 categories: `{ cat, section, view, target, kind, status, partCount }`. `kind` is `mesh` (swappable part), `texture` (paint/logo layer), or `unmapped` (no geometry in hand — show the category greyed out, not hidden). `status` is `proven` (demonstrated in a render proof), `mechanism` (the operation works; the fit/region is computed at runtime), or `unmapped`. |
| `listParts(category, { offset, limit, search, verifiedOnly })` | `{ category, parts, total, offset, limit }` — paged. Names are the game's own SDB scheme (`"Hair 015"`). **Names are not unique** — two different parts can share a display name (e.g. two "Hair 015"s); key lists by `cas_id`, never by name. The SDB display number is NOT the cas_id number ("Hair 015" is `cas_hair_01047`). |
| `getPart(casId)` | One part record, or `null`. |
| `searchParts(q, limit)` | Parts whose name or cas_id contains the query (normalized). |
| `slotFor(category)` | The slot spec: `{ s, v, t, kind, status, meshes, region, note }`. |
| `donorsFor(meshName, { verifiedOnly })` | Donor GLBs carrying that mesh, verified-first: `{ character, glb, verified_on_web_upgrade, skinned, pr }`. `verified_on_web_upgrade: false` means the path is the open PR's intended landing path — usable once that PR merges (the PR number is recorded). `skinned: false` means that mesh in that GLB has no JOINTS_0/WEIGHTS_0 — three r128's GLTFLoader crashes on such files, so they cannot be swap donors at all; grey them out (the known case is the `*_outfit.glb` static exports, e.g. Bret '96). |
| `meshesOn(fighter)` | Mesh names on the fighter's loaded model — what CAN change right now. Drive the EDIT screen's available slots from this, not from the catalog. |
| `listPaintDesigns()` | Paint designs: `{ id, name, file, source_game }`. Currently 31 real VPW2 designs; 2K26's own 270 designs join when their texture assets are extracted. |
| `listAttires(charKey)` | The character's attires from `BANNON_MODEL_SOURCES`: `{ slot, glb, label }`. |

## Operations

### Parts — `setPart(fighter, category, donorGlb, meshName?)` → `Promise<op>`

Swaps a part mesh (or mesh set) from a donor GLB onto the fighter. The
part keeps its own vertices, UVs, weights, and material. The fighter's own
slot meshes are hidden (restored by `removePart`).

- `category` is a CAS category (`'OUTFITS'`) or a mesh name (`'M_Outfit'`).
- `donorGlb` is a repo path / URL (from `donorsFor`).
- `meshName` overrides which donor mesh to take (default: the slot's meshes).
- Head parts fit to the head, body parts to the body: a per-axis scale
  from the two reference bounds, then a per-height-band push-out that
  keeps the donor outside the target body's surface — the chest via a
  torso-cluster radial profile (v1.6.0), the legs via per-leg ellipses
  (v1.6.0), the waist/hips/lower torso via the band ellipse; shoulders
  and neck are guarded (v1.6.0 — see `docs/2K26-CUSTOMIZE.md`). The
  push-out targets the under-layer garments' surface, not just the
  body (v1.6.0 — a jacket clears the singlet under it). Which reference
  a slot uses comes from the slot map's `fit` field (`'head'` for hair,
  eyes, lashes, teeth, makeup, glasses, mask, cap, pierce; `'limb'` for
  elbow/knee pads — body-centre x, joint-anchored y/z, plus a
  per-station push-out of the limb volume, PS-3; `'body'` for everything
  else).
  Joints remap by name; unmapped donor joints fall back to the head bone
  (head parts) or hips/root (body parts).
  Morph-aware (PS-3, v1.3.0): when the target reference mesh carries
  active morph targets (Body_* blends, shape keys), the fit and the
  push-out read the CPU-evaluated morphed surface, not the unmorphed
  base — the GPU morphs move the rendered body but leave the positions
  attribute unchanged, so an unmorphed fit sinks the part. Parts are
  re-fitted automatically whenever morphs change: the engine's
  applyShapeMorphs wrap re-runs the stored swaps after every morph
  application. Bone-scale morphs need no fit work (the part re-skins
  onto the same skeleton and follows); SCULPT needs none either (it
  edits positions on the CPU, so the fit already reads sculpted bounds).
- Returns `{ ok, meshes: [...], hidden: [...], chainCopied, chainFallback, chainFrame }`.
  For hair swaps (PS-6, v1.4.0): when the donor hair weights a
  simulation chain (J_Hair / J_Hair_b / Hair_b*), the chain is copied
  into the target skeleton before the remap and `chainCopied` lists
  the copied bone names; `chainFrame` is `'canonical'` or `'flipped'`
  (raw-converted donors carry a mirrored skeleton frame — see
  `docs/2K26-CUSTOMIZE.md`). A partial copy is normal: a target that
  owns part of the chain gets only the bones it lacks. `chainFallback`
  is null on a copy, otherwise one of `no-chain` (chain-less donor —
  the hair still swaps, rigid on J_Head), `unanchored-chain`,
  `non-canonical-donor`, `no-donor-skeleton`, `no-skin-index`,
  `no-head-bone`, `no-bind-data`, `chain-copy-failed`. A fallback is
  never a failure: the swap still succeeds. Non-hair swaps return
  `chainCopied: []`, `chainFallback: null`, `chainFrame: null`.
- Failure reasons: `not-a-mesh-category` (use paint/logo ops for texture
  categories), `donor-load-failed`, `donor-has-no-such-mesh`,
  `donor-mesh-not-skinned`, `no-skeleton`, `no-loader`.

`removePart(fighter, category)` → detaches the donor meshes and restores
the fighter's own slot meshes. `{ ok, removed, restored }`. Removing HAIR
also removes the copied hair chain (PS-6), if the tracked chain is still
the skeleton tail.

`setHair(fighter, donorUrl)` → convenience for `setPart(f, 'HAIR', donorUrl)`
— the same operation PR #268's `swapHair` performs, routed through this
engine's state so it persists across rebinds. `swapHair` (BODY_MORPHS)
copies the chain the same way (PS-6) and attaches the result to the
attached mesh's `userData._psChain` (`{ copied, fallback, frame }`).

### Colors — `setColor(fighter, slot, hex)` / `resetColor(fighter, slot)`

Tint a slot's meshes. `slot` is a mesh name or CAS category; `hex` is
`0xrrggbb` or `'#rrggbb'`. The material is cloned per mesh first (GLB
materials are often shared — tinting a shared material would recolor parts
that weren't picked). The original color is recorded per mesh, so
`resetColor` restores exactly.

Works on flat (untextured) materials too — those show the color purely,
which makes them the best color targets (e.g. wrist tape).

### Logos — `addLogo(fighter, slot, imageSlotOrUrl, place?)` → `Promise<op>`

Composite an image onto a slot's texture. `imageSlotOrUrl` is a
`BANNON_IMAGES` slot number (e.g. `20513` Flame Mask, `20613` Lucha Fiesta
Tee) or a direct image URL. `place` is `{ u, v, w, h, rotation, opacity }`
in UV space (u,v = centre, default 0.5,0.5; w/h = size in UV units, default
0.25). Layers are **uncapped** (PR #268 lifted the caps) and stack per
mesh, re-composited from the pristine texture on every change — layers
never bake onto each other.

Returns `{ ok, layerId, mesh }`. `removeLogo(fighter, slot, layerId)` and
`listLogos(fighter, slot)` manage the stack. Requires the target mesh to
have a texture (`no-texture` otherwise).

`uvAtPoint(fighter, slot, point, dir?)` returns the UV under a
world-space aim point `{ x, y, z }` — the tap-to-place primitive for
logos ("put the logo HERE"). It RAYCASTS from the aim point (along `dir`
when given — the EDIT screen passes the camera ray through the tap
point — otherwise toward the mesh's bounding-box centre) and returns
the first hit's UV: the surface the aim actually faces. It falls back
to the nearest vertex when the ray misses. Prefer it over the region
centre for placement: on meshes whose front region spans the whole
texture (Bret's tights: `u0:0, v0:0, u1:1, v1:1`), the region centre
maps to an arbitrary texel and the logo can land somewhere invisible
from the front. (Nearest-vertex aiming was tried and failed twice: it
resolved to an inner-thigh vertex, then a chest-strap vertex.)
Bind-pose semantics: three.js raycasts skinned meshes against their
bind-pose triangles, so call it with the fighter in a neutral pose, not
mid-match. Layers crossing a texture edge are drawn on both sides (the
waistband front sits on the u seam), so a logo there reads whole.

This also completes the engine's own TODO: `MATCH_SETUP` tattoo/shirt
decals (`BANNON_IMAGES.applyTattoo` / `applyShirt`) are now applied onto
the GLB body on rebind (tattoo → `M_Body`, shirt → `M_Tops`).

### Face paint — `setFacePaint(fighter, paintId, { opacity })` → `Promise<op>`

Change the face paint. `paintId` is a registry design id (`'vpw2_02'`) or
a direct image URL. The design composites onto the head texture over the
face UV region (computed from the head geometry + eye positions).
`getFacePaint(fighter)` returns `{ paintId, url, opacity }` or null;
`clearFacePaint(fighter)` removes it.

**Limitation:** on heads whose paint is BAKED into the texture (e.g.
Sting's), the new paint layers OVER the baked paint — a clean head texture
underneath is needed to truly replace it (follow-up: clean head textures).

### Beards — `addBeard(fighter, style, { color, opacity, url })` → `Promise<op>`

Add a beard. Beards are NOT parts: 2K26 has no beard mesh — the beard is
baked into the head texture — so the beard is a composite layer on
`M_Head`, cut from CM Punk's real 2K26 face texture
(`tools/customize/extract_beard.py`) and tinted at runtime. `style` is
`'full'`, `'goatee'`, `'mustache'`, or `'sideburns'` (or a direct image
URL, treated as the `'full'` rect). `color` is a `#rgb`/`#rrggbb` tint
(default Punk's natural brown `#ad715f`; Big Cash's gray is `#8a8378`).
`opacity` is 0..1 (default 1). The UV rect is fixed per style: all 2K26
`M_Head` meshes share one UV template (chin tip `(0.5, 0.997)`, nose tip
`(0.5, 0.456)` on every head checked), so the same rect lands on the
same anatomy on every head. `getBeard(fighter)` returns
`{ style, color, url, opacity }` or null; `removeBeard(fighter)`
removes it; `listBeardStyles()` lists the four styles with their files
and rects.

Layer order on `M_Head`: base → beard → face paint → logos. Paint wins
overlaps; fading paint reveals the beard beneath.

While a beard is on, the target's `M_Combinations` card (2K26's
hair-shader facial-hair card, which renders as a flat white blob without
the hair shader) is hidden — the texture beard supersedes it.
`removeBeard` / `reset` restore it.

**Limitation:** on heads whose beard is BAKED into the texture (e.g.
Nash's circle goatee), the new beard layers OVER the baked beard — the
dense core covers it; sparse edges may let the baked beard show through
(same caveat as `setFacePaint` on baked-paint heads).

### Wear-off hook (for the showcase match lane)

`setPaintOpacity(fighter, opacity)` fades the current paint layer 1 → 0.
The match lane owns the damage model + timing — it calls this as the match
wears the paint off. `getFacePaint` reports the current opacity.

### Attires — `setAttire(fighter, charKey, slotOrUrl)`

Resolve an attire to its GLB URL and record it in the state. In the engine
(`loadFighterModel` + a resolvable side) it also triggers the load;
standalone it returns `{ ok, glb, loaded: false }` with the URL for the
caller to load. The state re-application on rebind restores the rest of the
customization onto the new attire. `slotOrUrl` is an attire slot name
(`'ring2'`) or a direct GLB URL.

### Name — `setName(fighter, name)` / `getName(fighter)`

Rename the fighter. `f.name` is the display name the HUD, state dumps and
callouts read. Names are 1–40 chars (trimmed; control characters stripped).
The pre-edit name is remembered so `reset()` restores it. The name is part
of the saved state — applying a saved customization at spawn restores the
rename. `getName` returns the edited name, else the fighter's current name.

### Height — `setHeight(fighter, heightM)` / `getHeight(fighter)` / `resetHeight(fighter)`

Overall size in metres (clamped 1.2–2.5). This goes through the engine's
own height path: the brick wraps `__targetHeightFor`, so the edited height
survives rebinds (the bind path scales the model to it), and it rescales
the loaded model immediately (uniform container rescale — `fitScale` and
`yBase` stay in sync, so the feet stay on the floor).

`getHeight` returns `{ heightM, source }` where `source` is `'override'`
(edited), `'engine'` (the roster target), or `'measured'` (bounding-box
height, standalone). `setHeight` returns `{ ok, heightM, previous, scaled,
ratio }`. `resetHeight` restores the pre-edit height.

**Not the same as the `height` sculpt key** (below): `setHeight` is overall
size; the `height` sculpt key is a torso/leg *proportion* (bone scale on
the core chain) inside that size.

### Weight — `setWeight(fighter, kg, baseKg?)` / `getWeight(fighter)` / `resetWeight(fighter)`

Body width in kg (clamped 40–250). Width factor is `sqrt(kg / baseKg)`:
at a fixed height, body area scales with weight, so linear width scales
with its square root. `baseKg` defaults to 100 when the roster carries no
weight for the character — **pass the character's real weight when the
EDIT screen knows it**, so the factor is honest.

The width is applied to the **hips bone only**, through the engine's own
`boneOverrides` (the per-frame apply re-sets the same values each frame)
and directly (so it works standalone). The scale flows down the skeleton
chain, so one bone widens the whole body uniformly — measured on Albert
at 1.342×: chest/belly/hips/thigh/head all 1.342×. A second bone in the
same chain would COMPOUND (chest+hips measured 1.80× on the chest, all
four spine bones 3.24×). Scales are always computed from the bone's rest
scale, never compounded — calling `setWeight` twice with the same kg is
a no-op the second time.

The scale is **orientation-aware**: the 2K26 spine bones' local X points
straight DOWN, so scaling local x/z stretches the torso taller, not
wider (measured: x-width unchanged 1.0×, y-extent 1.34×). The engine
reads each bone's world matrix and scales the local axes that map to
horizontal world directions — (1, F, F) on 2K26 rigs, (F, 1, F) on
Mixamo-style rigs.

Returns `{ ok, kg, baseKg, factor, bones }`. `getWeight` returns
`{ kg, baseKg, factor }` or null. The kg value is recorded in the state
for the physics lane to read; this brick does **not** retune physics.
Known approximation: the head and neck widen with the body (a uniform
bigger person); exempting the skull is a future refinement.

### Face + body sculpt — `setFaceSculpt` / `setBodySculpt` / `setFaceMorph`

Sculpt drives the engine's own DNA → morph bridge
(`window.applyShapeMorphs` + `DNA_TO_MORPH`): the EDIT screen sets a shape
key, the bridge name-matches it to the GLB's morph targets.

| Call | What it does |
|---|---|
| `listFaceKeys()` | 18 face keys: `{ key, morph, min, max, neutral }` — jaw (width/length), skull (width/length), cheek, chin, brow (ridge/width), nose (size/length), eyes (size/spread/height), mouth (width/height), lips, ears (size/height). Values are size-style: 1.0 = neutral, up to 2.0 = full morph influence. |
| `listBodyKeys()` | 18 physique keys (muscularity, bodyFat, fem are 0..1 sliders; chest, bust, arms, forearms, shoulders, traps, waist, hips, glutes, thighs, calves, neck, hands, feet, head are size sliders) + 4 bone-scale proportions (`height`, `armLen`, `legLen`, `torsoLen`, 0.7–1.4). |
| `setFaceSculpt(f, key, value)` / `setBodySculpt(f, key, value)` | Returns `{ ok, key, value, bridged, matched, applied, reason? }`. `matched` lists the morph targets that actually moved. **On a GLB with no morph targets, `applied` is `false` and `reason` is `'no-morph-targets'`** — the state is still recorded, so the sculpt lands if the character is ever rebound to a morph-capable model. `reason: 'no-matching-target'` means the GLB has targets but none match this key. Show `applied: false` in the UI (grey the slider's effect, not the slider). |
| `listMorphs(f)` | Morph targets on the loaded model: `{ name, meshes, source }` (`source: 'glb'` or `'provider:...'`). |
| `setFaceMorph(f, morphName, value)` | Drive one morph target directly (0..1) through the engine's `morphStore`. Unknown names are rejected (`no-such-morph`) unless a `face` provider accepts them. `getFaceMorph(f, name)` reads the current value. |
| `resetFace(f)` / `resetBody(f)` | Clear face / body sculpt + morphs (+ blend → preset, see below). |

**The sculpt limit, stated plainly:** 2K26 `.mcd` GLBs carry **zero**
morph targets — their face morphs live in the undecoded M_Head trailing
data (~2.9 MB, first u32 = 375) and the CAS adjustment files
(`CASBodyAdjustments.jsfb`), which no lane has decoded into per-region
deltas yet. So on every 2K26 model today, sculpt records state but moves
nothing visible. The 2K19 `.pac` GLBs DO carry morph targets (112 on the
Ospreay skin meshes) — sculpt works on those. The pull-in lane's face/body
systems plug in through providers (below) as they land.

The engine bridge also cannot drive a morph BELOW neutral (influence
floors at 0) — narrower-than-shipped shaping needs negative-influence
morph support, which is follow-up work.

### Body blend — `setBodyBlend(fighter, target, weight)` (PR #268)

Blend the body toward a donor body (0 = shipped body, 1 = full donor).
`target` is a **morph-target name** (e.g. `'Body_Chyna'`), NOT a donor URL
— the blend GLB must already be the loaded model (e.g.
`melissa_kennedy_blend.glb` carries `Body_Chyna`). `listBodyBlends(f)`
lists the `Body_*` targets on the loaded model plus any preset for its URL.
`listBodyRegions()` lists the 12 2K26 Body_Morph regions with their
`dnaKey` (drivable today via `setBodySculpt`) and `liveGeometry` (false
until `CASBodyAdjustments.jsfb` is decoded).

Delegates to PR #268's `BANNON_BODY_MORPHS.setBlend`; when that brick is
absent, a `body` provider may handle it instead
(`reason: 'body-morphs-not-loaded'` otherwise). `resetBody` returns the
blend to the model's preset (or 0 when it has none).

### Providers — `registerProvider(kind, provider)` (the pull-in lane's plug-in point)

Pulled-in creation/editing systems (cross-repo + industry) register here
instead of patching this brick. `kind` is `'face'`, `'body'`, `'parts'`,
or `'hair'`. A provider is `{ name, list?(fighter), apply?(fighter, id,
value) }`: `list` returns `[{ id, label, ... }]`; `apply` returns
`{ ok: true, ... }` when it handled the id. The engine consults providers
when its built-in path yields nothing. First provider to return `ok: true`
wins. `status().providers` reports the registered counts per kind.

Where each kind is consulted:

- `'face'` — `setFaceMorph` on an unknown morph name; `listMorphs`
  includes `face` provider entries.
- `'body'` — `setBodyBlend` when the #268 brick is absent (or has no
  such blend); `listBodyBlends` includes `body` provider entries.
- `'parts'` — `setPart` when the donor GLB fails to load, has no such
  mesh, or the mesh is not skinned; `listParts` includes `parts`
  provider items (an item lists when its `cat`/`category` matches, or
  when it carries no category). The provider's `apply` receives the id
  `category:donorGlb` and `{ category, donorGlb, meshName }`, attaches
  its meshes to `fighter.model`, and returns `{ ok: true }`. The engine
  snapshots the model's meshes around the call, so it knows exactly
  which meshes the provider attached (recorded for `removePart`) and
  hides the fighter's own slot meshes itself — the provider only
  attaches. Provider parts round-trip through save/apply state
  (`{ provider, kind, id, ... }`).
- `'hair'` — tried before `'parts'` for hair categories (`setHair` /
  `setPart(f, 'HAIR', ...)`), same contract as `'parts'`.

## State, save, reset

| Call | What it does |
|---|---|
| `getCustomization(fighter)` | The serializable state (deep copy, JSON-safe): `{ parts, colors, logos, facePaint, attire, name, heightM, weightKg, weightBaseKg, face: { sculpt, morphs }, body: { sculpt, blend } }`. v1.0 states load fine — the missing fields fill with nulls/empties. |
| `applyCustomization(fighter, state)` → `Promise<op>` | Re-apply a saved/exported state. Order: name → height → weight → sculpt → morphs → blend → colors → logos → paint → parts (size changes land before part fits). The incoming state is authoritative: absent fields clear. |
| `saveCustomization(charKey, fighter)` / `loadCustomization(charKey)` | localStorage persistence, key `bannon.customize.<CHARKEY>` (case-insensitive). Returns boolean / state-or-null. |
| `reset(fighter)` | Back to the model's shipped state: removes swapped parts, resets colors, clears logos + paint, restores the shipped name/height/weight/face/body. The pristine textures are never modified, so reset restores the original look exactly. |

DNA save integration is a follow-up — `BANNON_DNA.save` may not persist
`userData`, so the EDIT screens should use `saveCustomization` /
`getCustomization` for now.

## Offline tool

`tools/customize/swap_part.py` is the offline equivalent of `setPart` —
same joint-remap + fit math, producing a swapped GLB file:

```
python3 tools/customize/swap_part.py <base.glb> <donor.glb> <donor_mesh> <out.glb>
    [--slot <category>] [--also <mesh>]... [--fit-head | --fit-body | --no-fit]
    [--fallback-joint <name>] [--keep-original]
```

`--slot` resolves the slot's meshes from the slot map (e.g. `--slot TIGHTS`).

## What the engine does NOT do

- **No UI.** The EDIT screens own every pixel.
- **No paint wear-off.** The match lane owns it; this engine provides the
  opacity hook (`setPaintOpacity`).
- **No sculpt geometry of its own.** Sculpt drives the GLB's morph targets
  through the engine bridge; on 2K26 models (zero targets) it records
  state and reports honestly. Face/body morph geometry comes from the
  M_Head trailing-data decode, the CAS adjustment decode, or the pull-in
  lane's systems (via providers).
- **No physics retuning.** Weight is recorded in kg for the physics lane;
  the brick does not change move speed, damage, or grapple behavior.
- **No 2K19 `.pac` sub-mesh part swaps.** Those GLBs carry `subXX_yCS_*`
  meshes that aren't named by part — identifying them is a follow-up.
- **No hair-bone chain transfer.** Swapped hair falls back to the head bone
  (rigid hair) — follow-up from PR #268.
- **No DNA integration yet** (see above).
- **No posing.** The engine does not pose models — and the converted 2K26
  GLBs cannot be posed by bone rotation today: their skeletons are
  Y-mirrored relative to their meshes (converter defect, see
  `docs/2K26-CUSTOMIZE.md` § Proof), so any bone rotation stretches the
  limbs. That is the converter lane's fix, not this engine's.
