# Customization reconciliation — three systems, one line of record

**Audited:** 2026-11-21/22 by pull-in lane A (Phase 2), against
`muse/web-upgrade` @ the 2026-11-21 head (verified via GitHub API +
raw stream-greps of the live HTML files, not code search).
**Applied in:** the western-heart creation-suite pull
(`assets/creation/western-heart/`, `assets/vendor/creation-suite/`,
`tools/bricks-2k26/BANNON_WH_CREATION.html`,
`tools/bricks-2k26/BANNON_CUSTOMIZER_DELEGATE.html`).

## 1. The three systems (audit findings)

### (a) Old suite — `bannon_customizer.js` (root, 83,682 bytes, 1,638 lines)

The 7-item suite (AshLanev2 Phase 1 port): chain pendant fix, masks,
gloves/wristbands/shoes/hoods, raycast-conformed face paint (12 patterns),
5 hair GLBs, eye color, and a full in-menu customizer hub with per-fighter
saved builds. Build schema:
`{ fighterId, attireId, eyeColor, morphs: { muscle, height, build, jaw },
accessories: { hair, facialHair, mask, hood, chain, gloves, wristbands,
shoes }, facePaint }`. API: `window.BANNON_CUSTOMIZER` —
`loadBuildSync` / `saveBuild` / `deleteBuild` / `loadAllBuilds` /
`applyBuildToRoot`; wraps `_bindFighterGltf` to auto-apply saved builds
in fights.

**CORRECTION to the brief's premise:** the brief said "0 refs in live
HTML". That is true only for `BANNON_v150.html` (0 refs — verified).
The repo-root `index.html` (3.9 MB, the other game surface) **loads it
live**: `<script src="bannon_customizer.js"></script>` at end of body,
and inline DNA capture calls
`window.BANNON_CUSTOMIZER.loadBuildSync(nm)` to carry the customizer
build in the recipe. **Removing its load path would break index.html.**
It stays loaded; it delegates instead (see §3).

### (b) `BANNON_2K26_CREATION` — `tools/bricks-2k26/BANNON_2K26_CREATION.html` (PR #210, landed)

The 2K26 creation system: the 54 CAS categories (from
`assets/creation/wwe2k26-caw-catalog.json`), the 12 body-morph regions
(6 new sliders added by the brick, writing DNA shape keys), the CAS
screen layout from `CAS_Screens.jsfb`, `bindEditTarget` + sculpt editor
+ GNM Face Lab + DNA system. It is the **catalog/UI layer**: menu-only
panels, no model GLBs wired in. `BANNON_v150.html` inlines
`BANNON_2K26_CREATION_EXT` (the beyond-54-categories companion) plus
the `BANNON_CREATION_SUITE` router and `BANNON_CAW_FRONT` roster-grid
front door. The CUSTOMIZE engine already falls back to its
`categories()` when no catalog JSON is loaded.

### (c) CUSTOMIZE engine — `window.BANNON_CUSTOMIZE` v1.1.0 (1,790 lines)

The full-editing engine (part swap, colors, logos, face paint, name,
height, weight, face/body sculpt, body blends, attires, providers).
**NOT landed at pull time**: no branch (`muse/bannon-customize` 404),
no PR — the whole thing lives in `~/workspace/bannon-customization/`
(the customization lane owns landing it; a resume lane was respawned
2026-11-21 ~21:02 after a backend DB timeout). Its provider plug-in
point — `registerProvider(kind, provider)` for `face | body | parts |
hair` — is the seam this pull wires into. Note: `docs/CUSTOMIZE-API.md`
is stale at v1.0.0 (no providers, no full-edit ops) — read the brick
source, not the doc, until the customization lane updates it.

## 2. The line of record

| Layer | System | Role going forward |
|---|---|---|
| Operations | **CUSTOMIZE engine** (`BANNON_CUSTOMIZE`) | The ONLY op layer: every edit goes through its ops (or a registered provider). |
| Catalog / UI | **`BANNON_2K26_CREATION`** (+ CREATION_EXT, CAW_FRONT, CREATION_SUITE router) | Categories, CAS screens, sculpt editor UI, front door. Composes with the engine; does not duplicate its ops. |
| Legacy surface | **`bannon_customizer.js`** | Kept live for `index.html`. Delegates to the engine via `BANNON_CUSTOMIZER_DELEGATE` (explicit API now; opt-in auto later). No new features here. |
| Pulled-in systems | **WH providers** (`BANNON_WH_CREATION`) + future pull-in lanes | Register as providers, never a fourth engine. |

**Nothing live was deleted or unloaded by this pull.** No load path
was removed, no live HTML was edited, no existing system was modified
in place. The reconciliation is additive: a delegate brick + provider
registrations + this document.

## 3. What was applied

1. **Delegate brick** (`tools/bricks-2k26/BANNON_CUSTOMIZER_DELEGATE.html`):
   translates the old build schema into engine ops (`translate()`),
   applies them (`applyViaCustomize()`), and offers an opt-in
   auto-delegate (`installAuto()`, default OFF until the engine lands
   and the mapping is playtested). Unmapped pieces are reported, never
   silently dropped: eye color (the engine has no eye op) and
   face-paint ids outside the engine registry stay with the old suite.
2. **WH providers** (`tools/bricks-2k26/BANNON_WH_CREATION.html`):
   face/body/parts/hair providers registered with the engine when it
   exists; honest no-op + direct API when it doesn't.
3. **This document** as the record, so the next lane does not have to
   re-audit.

## 4. DNA reconciliation (Bannon v1 vs WH DNA v2)

WH DNA v2 is a strict superset of Bannon DNA v1 by design
(`dna.js`: "Superset of Bannon DNA v1 … so Bannon saves migrate
losslessly"). No duplication: Bannon's `docs/DNA_SCHEMA.md` stays the
contract; WH v2 is the evolved superset, and `migrate()` converts v1.

| | Bannon DNA v1 | WH DNA v2 |
|---|---|---|
| Shape | `shape` (flat morph state, procedural body source of truth) | — (v2 has no `shape`; sliders only) |
| Sliders | `morphs` + `boneScale` (multipliers ~1.0) | `sliders` (0-centred deltas; 0 = as authored) |
| Frame keys | `height, armLen, legLen, torsoLen` → bone.scale | Same 4 + `shoulders, headSize` |
| Mass keys | `chest, shoulders, waist, muscularity, faceJawW, faceCheek, bust, lats, neckW, …` | `weight, muscle, belly, chest, glutes, hips, thighs, arms, neck` |
| Migration | — | `migrate()`: `v - 1` per key; aliases `bust→chest`, `muscularity→muscle`, `neckW→neck`, `waist→belly`; `spec.mask → attire.face` |
| Body types | — | `default, heavy, muscular, female, femaleCurvy` presets |

Reverse map (WH slider → Bannon `DNA_TO_MORPH` key, in the brick as
`BANNON_KEY`): `muscle→muscularity`, `belly→bodyFat`,
`chest→chest`, `glutes→glutes`, `hips→hips`, `thighs→thighs`,
`arms→arms`, `neck→neck`, `weight→bodyFat`, `shoulders→shoulders`,
`headSize→head`, frame keys identical. Where the GLB carries the
morph target, the engine's sculpt path already covers the key — the
WH provider adds the cases the engine cannot do: procedural morphs
on target-less models (2K26 `.mcd` GLBs) and the `weight`/`muscle`
whole-body dials.

**Gap (honest):** WH v2 has no face-shape sliders — its face system
is the template `f_*` morphs (baked targets, §5) + GNM expression
presets (which need a GNM face rig). Bannon's `faceJawW`/`faceCheek`/
etc. DNA keys stay the face-sculpt contract; the WH face provider
lists the template sliders for template bodies only.

## 5. Template slider mapping (WH `morph-sliders.json` → Bannon)

84 WH template sliders (32 body `b_*` + 52 face `f_*`), each baked as
`<id>+` / `<id>-` morph targets in the 9 template GLBs. Nearest
Bannon DNA keys (for the EDIT screens; the brick drives the WH
targets directly, it does not rename them):

- Body: `b_weight→bodyFat`, `b_tone→muscularity`,
  `b_chest/b_chest_w/b_chest_d/b_pecs→chest`, `b_lats→(no Bannon key;
  lats exists in DNA v1 morphs but has no DNA_TO_MORPH entry —
  follow-up)`, `b_waist/b_belly/b_belly_fat→bodyFat/waist`,
  `b_hips/b_hip_w→hips`, `b_glutes/b_glute_m→glutes`,
  `b_neck/b_traps→neck`, `b_shoulder_w/b_shoulder/b_delts→shoulders`,
  `b_upperarm/b_biceps→arms`, `b_forearm/b_forearm_m→forearms`,
  `b_thigh/b_quads→thighs`, `b_calf/b_calf_m→calves`,
  `b_hands→hands`, `b_feet→feet`, `b_head_size→head`.
- Face: `f_jaw_w→faceJawW`, `f_chin_proj→faceChin`,
  `f_cheekbone/f_cheek_full→faceCheek`, `f_brow_ridge→faceBrow`,
  `f_nose_w/f_nose_h→faceNose/faceNoseL`, `f_eye_size→faceEye`,
  `f_eye_space→faceEyeSpread`, `f_eye_h→faceEyeH`,
  `f_mouth_w/f_mouth_h→faceMouthW/faceMouthH`,
  `f_lip_up/f_lip_low→faceLips`, `f_ear_size→faceEars`,
  `f_ear_h→faceEarH`. The rest (forehead, lids, nose bridge/curve,
  cheeks hollow, jaw angle/forward, chin cleft, ear angle/lobe…)
  have no Bannon DNA key — they are template-only dials, listed by
  the face provider with `requires: 'template-body'`.

## 6. Slot mapping (WH Tekken spine → Bannon CAS categories)

WH parts are classified on the Tekken slot spine (`slotmap.js`:
head/hair/full_head/hair_acc/gla/face/face_hair/eyes/make_up/upper/
full_body/lower/hands/feet/upper_acc/lower_acc/waist/extra/effect/
aura/ink/skin_tone/mirror). Nearest Bannon CAS categories (54):

`hair→HAIR`, `face_hair→GOATEE/MUSTACHE/SIDEBURNS`,
`upper→TOPS`, `lower→TIGHTS`, `full_body→OUTFITS`,
`feet→SHOES`, `hands→WRIST` (nearest; CAS has no glove slot),
`head/full_head→MASK` (nearest; masks live in CAS MASK/MASK_DESIGN),
`gla→GLASSES`, `make_up→MAKE_UP/FACE_PAINT`, `ink→(logo layers —
no CAS slot; routed via addLogo)`, `eyes→EYE` (nearest; engine has
no eye-mesh op yet), `upper_acc/lower_acc/extra→UPPER_ACCESSORY/
ARM_ACCESSORY`, `waist→BELT`. The mapping is lossy by nature — the
parts provider applies by mesh name / static attach and does not
force WH parts into CAS categories they don't fit.

## 7. What each lane owns (no stepping on lanes)

- **Customization lane**: land the CUSTOMIZE engine v1.1.0 + its data
  (slot map, donor index, paint registry) + update `CUSTOMIZE-API.md`
  to v1.1.0. When it lands, this pull's providers register on sight.
- **Arcade / EDIT screens**: the UI that calls the engine + this
  brick's direct API (`applyPart`, `setTemplate`, `setWhBodySlider*`).
- **Pull-in lane D (morphs)**: MPFB2/MakeHuman morph data + the
  CC0 re-bake path for the AGPL-flagged template GLBs.
- **Pull-in lanes F/G (moves / No Mercy + 2K19)**: movelist-editor
  re-point; No Mercy clip/moveset data (this pull took only the
  CAW parts + catalogs, not the clips).
- **Physics lanes (C1/C2/E)**: secondary motion / spring bones /
  hair physics — this brick deliberately does NOT build WH
  `secondary.js` spring rigs, to avoid double-driving bones.
- **This pull, still owed**: Def Jam mesh conversion + WMXIX YMG
  decode (unlock the pending two-thirds); T7 face-hair GLB path
  check; eye socket offsets; tattoo/scar categories (0 entries).
