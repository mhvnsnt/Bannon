# PS-7 Beard Proof — Texture Beard via Head/Face (CUSTOMIZE v1.5.0)

Part-swap program, lane PS-7 (2026-11-23). Beards are NOT parts: the
122 facial-hair jtable entries (GOATEE 53 + MUSTACHE 43 + SIDEBURNS 26)
are all texture-mechanism, `FACIAL_HAIR_FULL_BEARD` has no jtable, and
a mesh-name sweep across six GLBs found zero beard meshes. 2K26 bakes
the beard into the head mesh + face texture — so the beard in Bannon
is a composite layer on `M_Head`, cut from CM Punk's real 2K26 face
texture and tinted at runtime. **Gray beard for Big Cash (Kevin Nash)
is the acceptance case — it works, on Nash and on a second head.**

## Method

Headless Chromium (Playwright + SwiftShader), the real brick
(`BANNON_CUSTOMIZE` v1.5.0, re-extracted from the workdir HTML on
every run) + real GLBs. Shooter: `proof/shoot-ps7.cjs` (`--batch
nash|goatee|layering|roundtrip|albert|all`), proof page
`proof/ps7-proof.js`. Per case: load target → verify the head UV
landmarks (the shared-template check) → `addBeard` → assert the op
result + texture-sample deltas (chin/cheek change, lips + forehead
untouched) + `M_Combinations` hidden → render front / 3/4 / posed.

Targets (all real files):

- **Kevin Nash** (`assets/models/2k26/kevin_nash/kevin_nash_default.glb`
  from main — 16 meshes, 175 joints; head texture pixel-identical to
  the wave-3h source) — Big Cash himself, the acceptance case. Nash
  already has a dark circle beard baked into his texture, so the
  before/after delta is the cheek/jaw coverage + the gray.
- **Locomotive Albert 1999** (20 meshes, 175 joints) — a different
  head shape and skin tone, proving the fixed UV rect transfers.

The beard PNGs are built by `tools/customize/extract_beard.py` from
Punk's `head_caruncle_color` (the repo's `cm_punk/default_attire.glb`
texture is pixel-identical to the Pablo v3 donor, mean abs diff 0.0).
Region polygons were read off a gridded crop BY EYE (Hawk v4 lesson —
programmatic RGB profiling is unreliable on hairy textures);
strands are Punk's luminance; strength is darkness vs an inpainted
skin field; lips excluded. Gray tint `#8a8378` (warm gray — neutral
`#808080` read blue on skin); default tint Punk's natural brown
`#ad715f` (dense-beard median).

## Results (all 5 cases pass, 0 assertion failures)

| Case | Beard | Proof |
|---|---|---|
| nash | full, gray `#8a8378` | Landmarks chin (0.5, 0.997) / nose (0.495, 0.464). Deltas chin 0.143, cheek 0.09, lip 0, forehead 0. Card hidden; `removeBeard` restores it. Renders: front, 3/4, posed |
| goatee | goatee, gray | Chin 0.143, cheek 0 (goatee does not cover the cheek — expected), lip 0, forehead 0. Render: mustache + chin only, cheeks clean |
| layering | full gray + red paint @ 0.5 | Both layers live (`layerCount` 2); render shows the red strip over the beard (paint wins) with the beard at full strength outside it |
| roundtrip | full gray, save/reset/re-apply | State had it, reset cleared it (+ card restored), re-apply brought it back (style + color + card hidden again) |
| albert | full, gray `#8a8378` | Landmarks chin (0.5, 0.997) / nose (0.5, 0.469). Deltas chin 0.188, cheek 0.228, lip 0, forehead 0. Renders: front, 3/4 — the same rect lands correctly on a different head |

Harness: `tools/customize/harness.cjs` — **230 passed, 9 failed**;
the 9 are the PS-2 baseline pre-existing catalog-data failures, zero
regressions. 20 PS-7 checks cover: the 4-style registry + rect
validity, tint math (relative luminance, alpha preserved), hex parsing,
`addBeard` failure paths (bad args, bad color, load failed),
`getBeard`/`removeBeard`, layer order (beard under paint under logos),
state round-trip (images stripped), `reset`, and the
`M_Combinations` restore paths. (The harness's paint-registry
expectation was also fixed 31 → 32: main's registry gained a 32nd
design, `john_ford_stubble`, after PS-6 ran.)

## The shared UV template (why one rect works on every head)

All 2K26 `M_Head` meshes share one UV template: the chin tip sits at
`(0.5, 0.997)` and the nose tip at `(0.5, 0.456)` on Punk, Goldust,
Nash, and Albert. The chin is exact on every head measured (0.997 on
Nash AND Albert in the browser proof). The nose-tip vertex varies
slightly by head (Punk 0.456, Nash 0.464, Albert 0.469 — the nose tip
is a rounded cluster, so the max-z vertex differs), but the beard's
top edge (mustache v 0.505) sits well below the nose either way. The
same `(u, v)` is the same anatomy, so a beard cut from Punk's texture
lands on the right place on every head — no per-head region lookup.

## M_Combinations (the card that hid the beard)

Bearded characters carry an `M_Combinations` mesh (Nash 5,456 verts,
Punk 5,804, Albert 1,531) — 2K26's hair-shader facial-hair card,
rendered by the hair shader in-game and flat white in our pipeline
(no hair shader — the Hawk face v4 defect, where the card was
detached from the GLB as a floating mustache blob). It covers the
chin/mouth region, so the first proof run's before/after renders
looked identical: the white card hid the texture beard underneath
(the texture deltas proved the beard had landed). `addBeard` hides
the card while a beard is on and `removeBeard` / `reset` restore it.
This is the ONLY facial-hair-adjacent mesh in 2K26, and it is not a
beard donor: grafting it would reproduce the Hawk mustache-blob
defect. The mesh path (brief path b) is therefore ruled out with
evidence — the texture path is the complete 2K26 mechanism, and no
new mesh slot was invented.

## Renders (all eye-checked, 11/11 pass)

- `ps7-nash-before-front.png` — Nash as shipped (white card over the chin)
- `ps7-nash-before-nocard-front.png` — control: card hidden, baked dark circle goatee, clean cheeks
- `ps7-nash-full-gray-front.png` — **the acceptance case**: full gray beard, lips clean
- `ps7-nash-full-gray-34.png` — 3/4: the beard wraps the jaw, no seam
- `ps7-nash-full-gray-posed.png` — posed (head turn + lean): the beard follows the head
- `ps7-nash-goatee-gray-front.png` — goatee style: mustache + chin only
- `ps7-nash-beard-paint-front.png` — layering: red paint strip over the beard
- `ps7-nash-roundtrip-front.png` — after save/reset/re-apply: beard back
- `ps7-nash-removed-front.png` — after `removeBeard`: shipped look restored (card back)
- `ps7-albert-full-gray-front.png` / `ps7-albert-full-gray-34.png` — transfer to Albert

Known non-defects visible in the renders: all 2K26 hair renders
white in the proof rig (flat hair-shader materials, no hair shader —
the same in every PS-2/PS-3/PS-6 proof render, not a PS-7 issue);
Nash's mustache shows a slightly darker centre where his baked dark
mustache sits under the thinner part of the layer (reads as natural
variation). The layering render's red strip is a test paint, not a
real design.
