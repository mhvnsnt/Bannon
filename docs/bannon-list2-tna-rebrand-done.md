# TNA six-sided ring — rebranded LUCHA ETERNAL + wired in — DONE

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Work dir: `~/workspace/bannon-rings-6-8/`.
Owner go-ahead already given — no re-ask. Nothing was pushed to the repo in this lane
(no local Bannon clone on this VM, `gh` not authed); the files below are ready to land.

## 0. Brand chosen: LUCHA ETERNAL

**LUCHA ETERNAL is the brand.** It is the only owner-confirmed six-sided promotion
(owner decision 2026-11-22: "LUCHA ETERNAL can use a six-sided ring, even though the
books never said so" — `bannon-ring-types-assignments.md` §2.1, `bannon-branded-rings-rebrand.md` §4.1).

The task's parenthetical ("also BANNON and SHINOBI six-sided per owner 2026-11-22")
is **not** how the record stands: BANNON six-sided is repo-grounded PROPOSED and
SHINOBI six-sided is owner-choice PROPOSED — neither is owner-confirmed
(`bannon-ring-types-assignments.md` §2.1; MEMORY.md: "Only LUCHA's six-sided ring is
owner-confirmed"). The owner said "two or three promotions can use a six-sided ring";
LUCHA is the confirmed one, so the one real six-sided geometry in hand (decoded TNA)
goes to LUCHA. If the owner later confirms BANNON and/or SHINOBI, this same GLB can
be reskinned a second/third time — the rebrand script is parameterised by palette
and the geometry is untouched.

- Palette: accent `#e67e22`, tron/gold `#ffd24a`, field `#0a0a0e` (canon, §2.1 of the rebrand file).
- The AAA/IMPACT replica GLBs (`sixsided_aaa.glb`, `sixsided_impact.glb`) were NOT
  used — they are mod replicas, and the rebrand rule is no AAA/IMPACT branding stays.

## 1. Source GLB (what was rebranded)

`glb/tna_sixsided_ring.glb` (1,066,044 B, 17 meshes, **1,482 tris**) — the decoded
TNA Impact! PS2 ring (ORLANDO venue, PHM/VIF decode, `work/build_tna_ring.py`).
Verified by re-parse before touching it: bounds X ±2.849 m, mat top Y 0.692 m,
17 materials/textures from decoded TNA TIM PNGs.

Baseline renders (before rebrand, 1280×720, `renders/tna_orig_wide.png`,
`tna_orig_close.png`, `tna_orig_top.png`, tris 1,482) established three facts that
shaped the rebrand:

1. **The "TNA branding" in the GLB is one texture + names, not a logo.**
   `EG_TNASIGN` (32×128) is red/gold noise — no legible "TNA" text at this
   resolution. The mat tiles (`EG_RING1–8`) are plain light-grey speckled canvas
   with no logo. So the rebrand is: skirt band + ropes + pads + mat logo.
2. **The skirt is split across two materials.** `EG_TNASIGN` is the skirt on 1 face
   (the red/gold face); `EG_MT` (dark grey speckle) is the skirt on the other 5
   faces, plus the corner straps and a mat-patch region. Proven by rendering with
   `EG_MT` removed (`renders/tna_no3_wide.png`): the ring goes see-through on 5
   faces. Both materials' skirt triangles had to be retextured, not just TNASIGN.
3. **The decoded mat has a real defect — a dark rectangle.** One canvas tile is
   missing: the region x[-1.37, 0] z[0, 2.37] is covered ONLY by dark `EG_MT`
   triangles (texture mean 92.8 vs canvas ~197) at y 0.692–0.702. Proven by
   rasterising mat-level triangle coverage (1,268 cells MT-only) and by the
   no-MT renders, where the rectangle becomes a hole showing the background.
   Fixed in the rebrand with a patch quad (see §2). Leaving it would have
   shipped a broken-looking mat.

## 2. The rebrand

Script: `work/rebrand_tna_lucha.py` (re-runnable). Textures: `work/make_lucha_textures.py`
→ `work/lucha_textures/` (`lucha_apron.png` 1024×256, `lucha_rope.png` 64×64,
`lucha_pad.png` 64×64, `lucha_mat_logo.png` 512×512 transparent).

| Surface | Before | After |
|---|---|---|
| Skirt band, all 6 faces | `EG_TNASIGN` red/gold noise (1 face) + `EG_MT` dark grey (5 faces) | One `LUCHA_APRON` mesh (244 tris: 132 TNASIGN + 112 MT skirt/band tris), per-face UVs (u along the face, v bottom→top), `lucha_apron.png` — "LUCHA ETERNAL" once per face, black field, orange/gold borders. Verified numerically: every face has u-coverage 0.00–1.00. |
| Ropes | `EG_RP` dark red TNA | Flat LUCHA orange `#e67e22` (`LUCHA_ROPES`) |
| Turnbuckle pads | Grey/dark (`EG_STANDS02` / `EG_FMAT` / `EG_FMAT2` / `EG_RING4` — pad-only materials) | Flat LUCHA orange (`LUCHA_PADS` / `LUCHA_PADS_TOP` / `LUCHA_PADS_LOW` / `LUCHA_PAD_CORNER`) |
| Mat tiles | Light-grey canvas `EG_RING1–8` (no logo) | Kept as-is (`LUCHA_CANVAS_1–8`); centre logo added as a baked decal (below) |
| Mat defect rect | Dark rectangle (see §1.3) | `LUCHA_CANVAS_PATCH` quad, x[-1.372, 0] z[0, 2.374] at y=0.705 m, in the real light-canvas texture (`EG_RING1.png`) |
| Mat centre logo | None | `LUCHA_MAT_LOGO` hexagon decal, r=1.05 m at y=0.707 m, LUCHA mask + "LUCHA ETERNAL" banner keyed out of the navy background of the LUCHA logo art (`~/workspace/bannon-branding/lucha/media-generation-01-logo-primary-*.png`). Note: the generated apron-front image is a PHOTO of a bag, unusable as a texture — the flat logo art is the source. |
| Posts | Steel grey `EO_PILLAR` (4 corners) + `EG_BMLT` (2 corners) | Kept, renamed `LUCHA_POSTS` / `LUCHA_POSTS_EASTWEST` |
| Straps, shadow decal | `EG_MT` straps, `EG_SHADOW` | Kept (`LUCHA_STRUCTURE` 26 tris: 24 straps + 2 patch tris under the patch quad; `LUCHA_SHADOW` still BLEND) |

Not retextured on purpose: `EG_RING5` / `EG_RING8` are mixed pad + mat-edge
meshes — retexturing them orange would put orange patches on the mat. Their pad
portions stay light canvas; the corners read orange from the other pad materials.

**Names:** all 19 meshes / materials / nodes renamed `LUCHA_*` — except the ropes
mesh/node, which is named **`ropes`** (material stays `LUCHA_ROPES`). That is
deliberate and required: the `BANNON_RING_NSIDED` brick's `dress()` renames a mesh
called `ropes` to `rope_n_static` so the `^rope` trimesh skip excludes it from the
solid colliders. A `LUCHA_ROPES` mesh would have baked as a solid wall around the
ring. `ropes` is an engine name, not branding (it is also the original GLB's own
node name). Verified: no `TNA` / `EG_` / `EO_` / `tna` string survives anywhere in
the rebranded GLB JSON.

**Two eye-check fix rounds** (both caught by rendering, not by inspection):
1. New meshes rendered BLACK: my patch/decal faces wound clockwise (normal −Y)
   while I supplied +Y vertex normals, so three.js DoubleSide flipped the normals
   down and the lights never hit them. Fixed by reversing the winding.
2. Apron text rendered upside-down: the renderer samples the file as-is, so the
   vertical flip I had applied to the apron texture was wrong — removed it
   (text upright in the file reads upright on the skirt; u direction was already
   correct). The mat-logo decal's v was also flipped (it rendered upside-down
   from above).

### Output

`glb/tna_sixsided_ring_lucha.glb` — **1,117,360 B, 19 meshes, 1,490 tris**
(1,482 original + 2 patch + 6 decal). 19 materials / 19 embedded images.
`LUCHA_MAT_LOGO` BLEND, `LUCHA_SHADOW` BLEND, everything else OPAQUE.
Original `tna_sixsided_ring.glb` untouched as the source.

### Measured geometry (from the GLB, for wiring)

| Quantity | Value |
|---|---|
| Inside ropes, corner-to-corner | 5.486 m (18 ft), 2.7432 m/side |
| Flat-to-flat (apothem ×2) | 4.752 m (apothem 2.376 m) |
| Gameplay rect (owner hex scale ×1.0) | **5.486 × 4.752 m** — shrink the rect, do NOT inflate to 31.5 ft |
| Outer bounds (skirt/posts) | X ±2.849 m, Z ±2.469 m; floor Y 0.008 m |
| Mat top | **0.692 m** (NOT 2K26's 1.067 m) |
| Rope bands, absolute | 0.920 / 1.151 / 1.386 m |
| Rope bands, above mat | **0.228 / 0.459 / 0.694 m** |
| Post tops | 1.430 m absolute / 0.738 m above mat |
| Apron overhang (skirt) | 0.106 m (outer X 2.849 − rope R 2.743) |
| Rope diameter (GLB static ropes) | 4.0 cm (live chains in the brick use 3.2 cm cylinders — noted, not changed) |
| Turnbuckle pads | 6 corners at radius 2.743 m, 3 stacked bands per corner at the rope heights |
| Steel steps | NONE baked in this GLB (steps are an arena part, creator-placed — see the steps default: two 3-tread staircases, stage side) |

Rope heights are the game's own pad-band heights. 2K26's 20/38/56 in
(0.508/0.965/1.422 m) would float above the TNA posts (tops 0.738 m above mat) —
do not use them for this ring.

## 3. Wiring

### Arena JSON — `wiring/arenas/lucha_six_sided.json` (FINAL, was DRAFT)

- `ring.shape`: `SixSided`, `insideRopesCm` 548.64, `matHeightCm` **69.2** (was 101.6),
  `ropeHeightsCm` **[22.8, 45.9, 69.4]** (was [50.8, 96.5, 142.2]),
  `apronWidthCm` **10.6** (was 30.5), `postHeightAboveMatCm` **73.8** (was 152),
  `ropeDiameterCm` 4.0, ropes `#e67e22` on all sides, pads `#e67e22`.
- `props[]` → `assets/reference/modhunt/glb/rings/tna_sixsided_ring_lucha.glb`,
  origin, **yawDeg 0** (was −120 for the stand-in's baked steps; this GLB has no
  steps, and the mat logo reads from the hardcam +Z unrotated), scale 1,
  `bPhysics: true`.
- New `wiring` section: brick variant, ropes (18 chains), turnbuckles, collision,
  camera. New `reskin` section: the `arena_reskin.ts` record (source TNA → LUCHA,
  LogoSwap mat/apron/tron/barricade, NameSwap, palette). `legacyWeb` updated.
- JSON validated (parses; spot-checked fields).

### Brick — `wiring/BANNON_RING_NSIDED.html` (draft brick, updated)

New variant row:
```
lucha_tna: { file: 'tna_sixsided_ring_lucha.glb', sides: 6, sideM: 2.7432, matTop: 0.692,
  ropeH: [0.228, 0.459, 0.694], cage: false, yawDeg: 0, apronM: 0.106,
  label: 'Six-sided — LUCHA ETERNAL (TNA geometry, rebranded)' }
```
What this wires, mechanically:
- **Ropes:** `buildChains` builds 18 chains (3 tiers × 6 sides, 9 nodes each,
  tier-major, `run:'h'`) at the TNA pad-band heights; `poly()` corners come from
  `sideM` 2.7432 with `yawDeg` 0, so the chains sit exactly on the GLB's static
  ropes. Live chains draw LUCHA orange via the preset accent (`#e67e22`);
  the static GLB ropes mesh (named `ropes`) is renamed `rope_n_static` by
  `dress()`, excluded from solid colliders, hidden while physics is on.
- **Turnbuckles/collision:** `swapIn` sets `__ringRX`/`__ringRZ` to the polygon
  bbox (2.743 / 2.376) → gameplay rect 5.486 × 4.752 m at scale 1.0 (owner
  decision; no ×1.75 containment). Procedural ring is REMOVED, not hidden,
  before attach; `BPHYS.rebuildRing()` runs after attach.
- **Floor/drop:** `applyProcState()` is now per-variant (`ZONE_Y.FLOOR = -matTop`,
  `RING_DROP = matTop`) — it was hardcoded to the procedural values (−0.85 /
  0.25) for every variant, wrong for all of them. TNA: −0.692 / 0.692.
- **Barricades:** `remapBarricadeRecords()` now uses a per-variant `apronM`
  (was hardcoded 0.3048). TNA: deckHalf = 2.743 + 0.106 = 2.849 m,
  B = deckHalf + 2.44 = **5.29 m** (UE BuildRingside formula; matches the
  measured outer bounds and the arena JSON's `apronWidthCm` 10.6).
- **Camera:** no code change — UE `BannonDynamicCamera` is spread-driven and
  derives from `InsideRopesCm` 548.64. Viewer framing (auto-fit on the GLB
  bbox, maxDim 5.698 m): wide dist maxDim×1.15 el 0.42, close dist maxDim×0.55
  el 0.22, az 0.65. Note for the capture harness
  (`tools/harness/arena_catalog_capture.cjs`): its fixed WIDE/RING cameras are
  tuned for the 2K ring — pull them in ~20% for this ring (5.7 m vs 7 m).
- Brick JS syntax-checked with `node` (`new Function`, parses OK, `lucha_tna` present).
- Header comment updated (variant list, TNA geometry block, floor/barricade notes).

### Creator picker

The creator (`ArenaCustomizer.tsx`) still has no ring-shape picker — that is the
pre-existing gap from `WIRING_PLAN.md` §1 (nothing in the creator ever sets
`ringSizeId`/`ringShape`). This lane wires the variant into the brick + arena
JSON so `BANNON_RING_NSIDED.setVariant('lucha_tna')` and the LUCHA arena preset
select it; the picker UI itself is still owed (spec: `docs/arenas/ARENA_SUITE_UI_FLOW.md` §1.7).

### Target home in the repo

`assets/reference/modhunt/glb/rings/tna_sixsided_ring_lucha.glb` (same dir as the
Bannon six-sided ring, per `WIRING_PLAN.md` §3). The GLB is binary — it cannot go
through the text-only GitHub push; land it with git from a checkout (see §5).
The brick + arena JSON are text and go through the normal push.

## 4. Renders — textured, eye-checked, 1280×720

Viewer: `viewer/render.html` (scenes `tna_orig`, `tna_lucha`, plus `tna_debug`
per-mesh hues). `shoot.py` SCENES now includes `tna_orig` + `tna_lucha`.
Served on 127.0.0.1:8903, three.js r160 GLTFLoader, SwiftShader. All shots
report tris 1,490 for the rebrand (1,482 for the original).

| Render | Verdict (own-eyes) |
|---|---|
| `renders/tna_lucha_wide.png` | PASS. Apron reads "LUCHA ETERNAL" upright, gold on black with orange borders, on the front and side faces. Mat logo (orange mask + gold banner) upright and legible. Mat uniform light canvas — dark rectangle gone. Ropes orange, pads orange at the corners, posts steel. No grey-as-finished anywhere: every surface is textured. |
| `renders/tna_lucha_close.png` | PASS. Turnbuckle pad solid LUCHA orange, ropes orange, mat logo upright, mat uniform. (The dark band across the top of frame is the far side's pad/ropes in shadow — present in the original close render too, pre-existing.) |
| `renders/tna_lucha_top.png` | PASS. Mat logo centred, upright, mask + banner fully legible. No dark rectangle. Orange pad strips at all 6 corners, orange rope loops. Apron u-coverage verified numerically 0.00–1.00 on all 6 faces. |
| `renders/tna_orig_wide.png` / `tna_orig_close.png` / `tna_orig_top.png` | Baseline before rebrand (same camera setups). Shows the original dark-red ropes, red/gold noise on one skirt face, dark-grey skirt elsewhere, and the dark mat rectangle. |

Diagnostic renders kept as evidence (not deliverables): `tna_debug_wide/top.png`
(per-mesh hues), `tna_no12_top.png` (shadow decal removed — rectangle stayed),
`tna_no2_top.png`, `tna_no3_wide/top.png` (MT removed — skirt gone on 5 faces,
rectangle becomes a hole). Their viewer scenes were removed after use except
`tna_debug`; the temp GLB copies were deleted.

## 5. Files changed / created

| File | Change |
|---|---|
| `glb/tna_sixsided_ring_lucha.glb` | NEW — rebranded GLB (1,117,360 B, 19 meshes, 1,490 tris) |
| `glb/tna_sixsided_ring.glb` | Untouched (source) |
| `work/rebrand_tna_lucha.py` | NEW — the rebrand (mesh surgery, UV rewrite, renames, patch + decal) |
| `work/make_lucha_textures.py` | NEW — LUCHA texture builder (apron, rope, pad, mat logo) |
| `work/lucha_textures/lucha_apron.png` | NEW — 1024×256 apron |
| `work/lucha_textures/lucha_rope.png` | NEW — 64×64 flat orange |
| `work/lucha_textures/lucha_pad.png` | NEW — 64×64 flat orange, darker border |
| `work/lucha_textures/lucha_mat_logo.png` | NEW — 512×512 transparent decal (logo art keyed out of navy) |
| `wiring/arenas/lucha_six_sided.json` | DRAFT → FINAL (TNA dims, rebranded GLB, wiring + reskin sections) |
| `wiring/BANNON_RING_NSIDED.html` | `lucha_tna` variant row, per-variant `apronM`, per-variant floor/drop, header notes |
| `viewer/render.html` | Scenes `tna_orig` / `tna_lucha` / `tna_debug` (+ exclusion from the grey fallback) |
| `viewer/glb/tna_sixsided_ring.glb` | Copy for rendering (same bytes as `glb/`) |
| `viewer/glb/tna_sixsided_ring_lucha.glb` | Copy for rendering |
| `shoot.py` | SCENES += `tna_orig`, `tna_lucha` |
| `renders/tna_lucha_wide.png` | NEW — 1280×720, eye-checked PASS |
| `renders/tna_lucha_close.png` | NEW — 1280×720, eye-checked PASS |
| `renders/tna_lucha_top.png` | NEW — 1280×720, eye-checked PASS |
| `renders/tna_orig_wide.png` / `tna_orig_close.png` / `tna_orig_top.png` | NEW — baseline before rebrand |
| `renders/tna_debug_wide.png` / `tna_debug_top.png` / `tna_no12_top.png` / `tna_no2_top.png` / `tna_no3_wide.png` / `tna_no3_top.png` | Diagnostic evidence (see §4) |

## 6. What is NOT done / next steps (for the parent agent)

1. **Land it in `mhvnsnt/Bannon`.** No local clone here and `gh` is not authed in
   this session, so nothing was pushed. Landing: copy
   `glb/tna_sixsided_ring_lucha.glb` → `assets/reference/modhunt/glb/rings/`,
   apply `wiring/BANNON_RING_NSIDED.html` (append after `BANNON_RING_2K.html`
   via `tools/ring/apply_brick.py`, byte-identical in `BANNON_v150.html` +
   `BANNON_v150.src.html`) and `wiring/arenas/lucha_six_sided.json` →
   `unreal/Content/Data/Arenas/lucha.json` (replacing its FourSided 20 ft ring
   slot — the owner-confirmed six-sided switch is not in that file yet) plus the
   `arena_spec_bridge.ts` / `arena_parts_2k.ts` `18ft-hex` row per
   `WIRING_PLAN.md` §6. Also add the rings dir to the deploy lists
   (`tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` + `scripts/bundle_apk_assets.cjs`)
   or the GLB will not ship — that gap is pre-existing for all N-sided rings.
2. **Creator picker** for ring shape (see §3) — still owed, out of this lane's scope.
3. **BANNON / SHINOBI six-sided** remain owner decisions (proposals, not confirmed).
   If confirmed, reskin this GLB again — do not re-derive geometry.
4. **UE `BuildRing` SixSided branch** is still missing (falls through to the square
   mat + 4 posts) and the octagon branch returns before the steel steps
   (`WIRING_PLAN.md` §1) — the web brick path works, the UE builder path does not.
5. The `sixsided_bannon.glb` stand-in in the draft arena JSON is superseded for
   LUCHA by the rebranded TNA GLB; it stays available as the generic custom
   six-sided option.

## 7. Sources

- `bannon-branded-rings-rebrand.md` §2.1/§4.1 (LUCHA canon, rebrand rule)
- `bannon-ring-types-assignments.md` §2.1 (LUCHA owner-confirmed; BANNON/SHINOBI proposed)
- `bannon-rings-6-8/TNA_PHM_DECODED.md` (PHM decode, mat top 0.692, post tops, pad bands)
- `bannon-rings-6-8/TNA_EXTRACTION.md` (TIM textures, ropes are procedural capsules)
- `bannon-rings-6-8/wiring/WIRING_PLAN.md` (brick design, deploy gaps, owner hex scale)
- `bannon-rings-6-8/wiring/arenas/lucha_six_sided.json` (draft this lane finalised)
- `~/workspace/bannon-branding/lucha/media-generation-01-logo-primary-*.png` (logo art source for the decal)
- `~/workspace/bannon-branding-measurements.md` (apron 1024×256, registry slots; LUCHA has floor/wall art)
