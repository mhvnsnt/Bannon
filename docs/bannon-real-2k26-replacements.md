# Bannon — replace stand-ins with real 2K26 files in hand (Worker 2)

Date: 2026-11-22. Task: for each stand-in where the real file IS in hand,
replace/wire it in (workspace files only — no repo push, no git auth in
sandbox). Owner direction: 100% 2K26 level straight from 2K26 files.

Read first: `bannon-2k-quality-phone-pwa.md`, `bannon-all-textured-retextured.md`,
`bannon-list-1-to-6-done.md`, `bannon-list1-faceclub-done.md`,
`bannon-list2-tna-rebrand-done.md`, `bannon-shinobi-lighting-crowd.md`.
All tri/image counts below were re-measured this lane from the GLB JSON+BIN
chunks (not copied from prior records); where they differ from a prior
record, the difference is flagged in §10.

Work dir: `~/workspace/bannon-real-2k26-replacements/` — `glb/` (new branded
kit parts), `renders/` (11 eye-checked 1280×720 renders), `work/`
(build + shoot scripts). Nothing was pushed to `mhvnsnt/Bannon`.

## 0. Result in one paragraph

- **Bannon four-sided ring: REPLACED.** The canonical Bannon ring is now the
  real 2K26 ring kit, re-skinned to Bannon canon (#ff7a1a, THE ARCHITECT) by
  image replacement only. Four new GLBs, geometry/tris/normals/skins
  untouched, mat + apron read upright from the hardcam and from above
  (after a real UV-flip bug was found and fixed by eye). Originals untouched;
  `bannon_ring.glb` is superseded, kept.
- **Six-sided ring: VERIFIED, not redone.** The real TNA ring rebranded LUCHA
  ETERNAL (`tna_sixsided_ring_lucha.glb`, 1,490 tris, 19 images) is the
  six-sided ring in hand. Re-shot wide/close/top, all PASS.
- **Eight-sided cage: BLOCKED.** The real Sketchfab MMA Octagon needs a free
  Sketchfab login (browser task). Not downloaded, not faked. The
  3DAssets.dev alternatives in hand are 0-image parts, not a cage.
- **Lighting / crowd: PARTIALLY replaced.** Real pieces in hand and now wired
  into the harness: 2K26 LED corner posts + LED apron + LED barricade +
  titantron (in the `bannon2k` assembly), 2K26 arena/stadium chairs
  (crowd seating, rendered), real 2K19 textured ceiling rig (116,237 tris,
  rendered). The shinobiRig procedural truss / moving heads / lasers / pyro
  stay procedural: the real `.mcd` rigs 9271 / 9108 / 6058 exist ONLY as
  registry entries pointing at `bakedfile01` on the VM — no `.mcd`, no GLB
  anywhere in the workspace. Labelled procedural, not claimed real.
- **Weapons: real geometry in hand, textures split.** 13 weapon GLBs =
  470,729 tris exactly as briefed — but all 13 in `bannon-weapons-glb/` are
  GREY (0 images). The textured versions live in a second conversion set
  (`bannon-list3-work/glb-textured/`): 6 of 13 textured, 7 grey. Crowbar
  (textured set) rendered as proof. The two sets disagree on table/casket
  tri counts — flagged, unresolved (§6).

## 1. Replacements done — before / after

| Stand-in (before) | Real file in hand (after) | Tris before → after | Images before → after | Scale / notes |
|---|---|---|---|---|
| `bannon_ring.glb` — hand-built Bannon ring, 60 meshes, 0 images, bbox 7.1×6.7×5.1 m, y −3.35…+3.35 (wrong frame) | **2K26 ring kit, Bannon-branded** — `2k26_ring_mat_bannon.glb` + `2k26_apron01_bannon.glb` + `2k26_rope_bannon.glb` + `2k26_turnbuckle_cover_bannon.glb` + unmodified kit parts (LED posts, LED apron, turnbuckles, barricade, tron, floor, mattress) | 11,610 → **119,788 scene tris** (harness count, incl. ~428 rig tris; file-rendered ring 119,360 per the quality doc) | 0 → colour+normal on every part (mat 2048², apron 2048×512, rope 512×256, cover 512², all normals kept) | 2K scale 1:1 — mat top 1.067 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m. Old file superseded, NOT deleted |
| `sixsided_aaa / sixsided_impact / sixsided_bannon.glb` — hand-built six-sided stand-ins, 0 images | **`tna_sixsided_ring_lucha.glb`** — real decoded TNA Impact! PS2 ring, rebranded LUCHA ETERNAL (List 2, verified this lane, not redone) | 1,224 each → **1,490** | 0 → **19** | True TNA dims: mat top 0.692 m, ropes 0.228/0.459/0.694 m above mat, hex 5.486×4.752 m at ×1.0. NOT 2K26 dims — do not apply 2K26 rope heights here |
| `sixsided_lucha.glb` (`glb-bannon/`, retextured stand-in, 6 images) | Same LUCHA TNA GLB above | 1,224 → 1,490 | 6 → 19 | The stages retexture of the stand-in is superseded by the real geometry; kept on disk, not used |
| Procedural crowd seating (shinobiRig fan bodies sit on a bare floor ring) | **Real 2K26 chairs**: `2k26_arena_chair.glb` (632 tris, 2 images) + `2k26_stadium_chair.glb` (212 tris, 2 images) | — (new pieces) | 2 each, colour+normal | Real 2K26 seat geometry; rendered close-up (`realchairs_wide.png`) |
| Procedural overhead truss in the `wm` scene (comment in `render.html`: "should be removed, not stacked") | **Real 2K19 ceiling light rig, textured**: `arceilinglight00007.glb` (116,237 tris, 13 images) — the viewer copy was already the textured build (10,489,940 B, same bytes as `glb-arena-textured/`) | — | 0 (raw) → 13 | Rendered (`realrig_wide.png`); matches the prior lane's verified 2K19 ceiling render pixel-for-pixel in composition. The procedural truss in the `wm` scene is still stacked above it — removal is a harness edit, owed, not done here |
| Procedural weapon stand-ins (no weapon GLB was wired anywhere) | **Real `.mcd` weapons** (see §6): 13 GLBs, 470,729 tris; textured-set crowbar rendered as proof | — | 0 in `bannon-weapons-glb/`; 6/13 textured in the List 3 set | Crowbar 272 tris, 1 image (`juggling_pin_color`) |
| ShinobiRig light pieces (procedural truss/heads/beams) | **Real 2K26 LED pieces in the `bannon2k` assembly**: LED corner posts (3,876 tris, 6 images, emissive), LED apron (432/side, emissive), LED barricade (48,448 tris, 6 images, emissive), titantron (364 tris, 7 images, emissive) | — | all colour+normal+emissive | These are the light-emitting pieces; the moving-head truss itself has no GLB (§5) |

### 1a. The four new branded kit GLBs (image replacement only)

Builder: `work/build_bannon_kit.py` (imports the helpers from
`bannon-stages-textured/work-bannon/retexture_bannon.py`). Brand art:
`~/workspace/bannon-branding/bannon/` 03-mat-centre + 04-apron-front.
Geometry, UVs, tri counts, normal maps, GI, skins untouched; only the
colour image bytes were replaced. Originals untouched.

| New GLB | Source | Tris | Images | Colour change (avg RGB read back) | sha256 (first 16) |
|---|---|---|---|---|---|
| `glb/2k26_ring_mat_bannon.glb` | `2k26_ring_mat.glb` | 464 | 3 (colour+normal+GI) | mat colour (104.7,125.9,140.1) → (50.0,51.3,52.4) Bannon blueprint mat; normal + GI byte-identical | `a01e7885559508a3` |
| `glb/2k26_apron01_bannon.glb` | `2k26_apron01.glb` | 3,648 | 3 | apron colour (80.6,41.4,75.6) → (56.1,43.2,36.6) Bannon banner; normal + GI byte-identical | `f5fa6c7a777c7570` |
| `glb/2k26_rope_bannon.glb` | `2k26_rope.glb` | 4,145 | 2 | rope red (181.2,20.2,19.9) → Bannon orange (254.2,121.7,26.7) ≈ #ff7a1a; normal kept; 26 joints kept | `822243cd06653351` |
| `glb/2k26_turnbuckle_cover_bannon.glb` | `2k26_turnbuckle_cover.glb` | 346 | 2 | cover dark (41.2,40.6,39.7) → Bannon orange (254.2,121.7,26.7); normal kept | `5ab4f5b3de057117` |

**UV-flip bug found and fixed by eye (this lane).** First build rendered
the mat wordmark and the apron banner upside-down (apron: "THE ARCHITECT"
above "BANNON"). A 180° rotation then fixed top/bottom but swapped
left/right — proving the render mapping is a **vertical flip, not a
rotation**: 2K26 mat/apron UVs are v=0-at-bottom, opposite the stand-in
rings `retexture_bannon.py` was written for. Fix: `FLIP_TOP_BOTTOM` on
both brand images before embedding. Verified: mat reads BANNON upright
from the hardcam (`bannon2k_close.png`) AND from above
(`bannon2k_top.png`); apron reads "BANNON / THE ARCHITECT" upright
(`apron_bannon_wide.png`). Same flip almost certainly applies to any
future 2K26-kit texture swap done with the retexture builders — record
it here so the next lane doesn't re-discover it.

**Harness bug fixed along the way.** The `ringkit` camera branch swallowed
`view==='top'` (its `if` came first in the else-if chain), so every
"top" shot of the kit was secretly a close shot. Fixed: the branch now
excludes `top`/`inside`/`inside2`, and the top branch uses a 14 m
distance for `ringkit`/`bannon2k` instead of `maxDim*1.2` (the bbox
includes the 115 m floor slab, which would shrink the ring to a dot).

## 2. Bannon ring — re-frame / reskin plan (what this replacement means)

The old `bannon_ring.glb` is **superseded as geometry, kept on disk**.
Do not delete it (and do not delete `bannon_ring.reframed.glb` or
`bannon_ring_bannon.glb` — see below).

- **Re-frame:** the old ring's frame was wrong (bbox y −3.35…+3.35 m,
  6.7 m tall in its own frame). The replacement needs no re-frame: the
  2K26 kit is already at 2K origin (mat top 1.067 m, centred, posts
  ±2.943 m). The prior `bannon_ring.reframed.glb` attempt is NOT the
  canonical path — measured this lane, its bbox is still y 0.087…3.367 m
  with x to 4.75 m (steps), i.e. not a clean 2K frame, and it carries only
  1 texture (the 2K26 mat colour). It stays as an experiment, not the ring.
- **Reskin:** done on the KIT (§1a), not on `bannon_ring` geometry.
  `bannon_ring_bannon.glb` (the stages lane's 4-texture rebrand of the OLD
  geometry, bbox still unreframed) is likewise superseded; its Bannon
  brand art is the same art reused on the kit.
- **Canonical assembly (`bannon2k` scene, `viewer/render.html`):** kit group
  at y=−1.067 (mat top y=0); mat `_bannon`; floor + floor mattress +
  titantron + LED corner posts + LED barricade (GI-stripped);
  LED apron ×4 (rotations 0/π/π/2/−π/2); turnbuckles + covers ×12 at
  (±2.903, rope heights, ±2.902); ropes `_bannon` ×12 (3 heights × 4 sides).
  Production rig: `ARENA_RIGS.bannon2k` (copy of `ringkit`, Bannon
  accent) — crowd 600, truss, pyro at the tron. Scene tris 119,788
  (harness count incl. ~428 rig tris).
- **Fabric vs LED apron:** the default assembly uses the LED apron (real
  2K26 LED display, kept unbranded). `2k26_apron01_bannon.glb` is the
  branded FABRIC variant, verified standalone (`apron_bannon_wide.png`,
  1,824 rendered tris after GI strip). It is not in the default assembly
  (it would z-fight the LED apron) — the game picks one variant per arena.
- **Target home in the repo (for the landing lane):**
  `assets/models/2k26/bannon/2k26_ring_mat_bannon.glb`,
  `2k26_apron01_bannon.glb`, `2k26_rope_bannon.glb`,
  `2k26_turnbuckle_cover_bannon.glb` (new), plus the unmodified kit GLBs
  already referenced by the ring-kit plan; brick variant `bannon2k`
  (same placements as the `ringkit`/`BANNON_RING_2K` brick, branded files
  swapped in); add the dir to both deploy lists
  (`tools/hosting/build_deploy_tree.py` WHOLE_DIRS +
  `scripts/bundle_apk_assets.cjs`) or it 404s on phone/APK.
- **Phone note:** the full-quality kit is 119,360 rendered tris; the
  List 5 optimizer lane already proved the ring to 27,662 tris
  (rope 392/span, barricade 11,974). The branded parts are the same
  geometry, so the same optimizer passes apply — re-run them on the
  `_bannon` files before shipping to phone; do not ship the 5–6 MB mat
  GLB (2K normal map) uncompressed.

## 3. Six-sided — verified, not redone

- `bannon-rings-6-8/glb/tna_sixsided_ring_lucha.glb` — 1,490 tris,
  19 meshes, 19 images, 1,117,360 B, source `tna_sixsided_ring.glb`
  untouched. Re-shot this lane: wide/close/top, all PASS (see §7).
  The renders now include the `LUCHA_RING` production rig (crowd 600,
  truss, lasers, pyro — added to `render.html` by a later generalisation
  lane; List 2's own renders were ring-only). Apron reads "LUCHA ETERNAL"
  on the faces; mat logo (mask + banner) upright; ropes/pads orange.
- The black square framing the hex ring in the top view is the
  `LUCHA_SHADOW` decal plane from the GLB, not a defect.
- Stand-ins superseded for LUCHA: `sixsided_aaa/impact/bannon.glb`
  (1,224 tris, 7 meshes, 0 images — measured this lane; the quality doc's
  864 is stale, see §10) and `glb-bannon/sixsided_lucha.glb` (1,224 tris,
  6 images — a retextured stand-in, not real geometry). BANNON/SHINOBI
  six-sided remain owner decisions (proposals, not confirmed) — if
  confirmed, reskin this same TNA GLB; do not re-derive geometry.

## 4. Eight-sided cage — BLOCKED, not faked

- Real source: Sketchfab MMA Octagon by wesamtufail, CC-BY, 3.7k tris,
  https://sketchfab.com/3d-models/mma-octagon-a7aef586a9c34fe789c9b2c4acb45588
  (short link https://skfb.ly/oJM7W). Download needs a free Sketchfab
  login — a generic subagent cannot do browser login. **Not downloaded,
  not claimed.** Needs a browser lane (instructions in
  `bannon-list6-sketchfab-eras-chamber-done.md` §1).
- What IS in hand is not a replacement: `bannon-mods/octagon-alternatives/`
  (3DAssets.dev, free, no-attribution) — Octagonal Cage Panel 480 tris,
  Boxing Ring 504 tris, Wrestling Ring 376 tris — **all 0 images**, and
  the panel is a fence panel, not an octagon. Not usable as a finished
  cage; reference parts only. The `eightsided_cage.glb` stand-in
  (1,140 tris, 0 images, fence 2.40 m vs spec 1.753 m) stays, labelled
  Bannon-original stand-in. The eight-sided ROPED ring has no real source
  anywhere (three lanes agree) — it stays Bannon-original, labelled.
- The retextured stand-in `glb-bannon/eightsided_octagon.glb` (1,620 tris,
  6 images) is a textured stand-in, not real geometry.

## 5. Lighting / crowd — what is real, what is still procedural

Registry: `bannon-wiring-hidden-assets/BANNON_HIDDEN_PROPS_REGISTRY.json`
(819 props, 800 hidden / 19 creator-known). GLBs exist for 17 of them
(13 weapons + 4 character ports, List 3) — the other 802 have no GLB.

| shinobiRig piece (procedural stand-in) | Real 2K26 prop (registry) | GLB in hand? | Status this lane |
|---|---|---|---|
| Truss + moving heads | `9271_Light_Rig` (1.35 MB .mcd, 4 .dds) + `9289_Light_Rig_Light` + `9250_Light_Stand` + `9251_Production_Light` + `9282_Search_Light` | **NO** — no `.mcd` and no GLB anywhere in the workspace; registry entry only, source is `bakedfile01` on the (unreachable) Oracle VM | Stays procedural, labelled. Unblock: VM restore + Aurora extract + `mcd2glb` |
| Pyro cones/sprites | `9108_Pyro_Cannon` (167.8 KB .mcd, 2 .dds) + `6009/6070/6050/6041` pyro | **NO** — registry only | Stays procedural, labelled. Same unblock |
| Crowd seating bowl | `6058_Arena_Seats` (45.59 MB .mcd, 34 .dds incl. seat/VIP/ad/EXIT) | **NO** — registry only | Stays procedural for the bowl. PARTIAL replacement: real 2K26 single chairs in hand (see below) |
| Overhead light rig | 2K19 `arceilinglight00007` (textured build, 116,237 tris, 13 images) | **YES** — `glb-arena-textured/arceilinglight00007.glb`; viewer copy already the textured build | Rendered (`realrig_wide.png`). Real textures are mostly black truss — reads dark, same as the prior lane's verified render. 116k tris needs decimation/culling before phone use |
| Crowd seating (single chairs) | 2K26 `2k26_arena_chair` (632 tris, 2 imgs) + `2k26_stadium_chair` (212 tris, 2 imgs) | **YES** | Rendered (`realchairs_wide.png`). Real seat geometry + textures; dark mottled plastic/metal is the real texture, not grey |
| LED light pieces | 2K26 LED corner post / LED apron / LED barricade / titantron (all emissive, §1) | **YES** | In the `bannon2k` assembly, rendered wide/close/top |
| Crowd bodies (600 fans) | — (no 2K26 crowd-body .mcd converted) | NO | Procedural instanced fans stay (48 tris/fan, 3 draw calls). No real crowd bodies in hand |

Wiring owed (not done here — repo work): a `BANNON_SHINOBI_RIG` game
brick that mounts the real pieces above (LED posts at ring corners,
ceiling rig overhead with the procedural truss REMOVED not stacked,
chairs instanced as seating) and keeps the procedural truss/heads/lasers/
pyro only where no real GLB exists, with the same close-view HUD rule.
The conversion step for 9271/9108/6058 when the VM is back: Aurora
extract → `tools/mcd2glb/mcd.py` → `measure_glb.py` → decimate
(6058 at 45.59 MB .mcd will need heavy decimation / splitting by stand)
→ swap stand-ins for the real GLBs at the same mounts.

## 6. Weapons — real geometry, textures split across two conversion sets

13 named weapons, `bannon-weapons-glb/glb/` — total **470,729 tris**
(re-measured, matches the brief exactly). **All 13 are GREY (0 images)
in that set** — real geometry, not showable as finished.

| Weapon | `bannon-weapons-glb` tris / imgs | List 3 textured set tris / imgs |
|---|---|---|
| 0005 table | 40,989 / 0 | 177,330 / 0 |
| 0046 safety cone | 142,433 / 0 | 142,433 / 0 (dec: 109,739) |
| 4112 kendo stick | 3,728 / 0 | 3,728 / 0 |
| 4124 icepick | 1,312 / 0 | 1,312 / 1 (`horn_color`) |
| 4125 clown shoe | 4,126 / 0 | 4,126 / 1 (`shoe_color`) |
| 4128 crowbar | 272 / 0 | 272 / 1 (`juggling_pin_color`) |
| 4328 chair | 13,922 / 0 | 13,922 / 1 (`chair_color`) |
| 4412 large door | 146,073 / 0 | 146,073 / 0 (dec: 29,751) |
| 6333 guitar | 70,703 / 0 | 70,703 / 0 |
| 7962 microphone | 412 / 0 | 412 / 1 (`microphone:skinned_color`) |
| 9299 casket | 46,054 / 0 | **1,030 / 0** |
| 9426 thumbtack | 109 / 0 | 109 / 1 (`thumbtack_color`) |
| 9431 pouch | 596 / 0 | 596 / 0 |

- Textured in the List 3 set: 6/13 (icepick, shoe, crowbar, chair,
  microphone, thumbtack). Grey in both sets: table, cone, kendo, door,
  guitar, casket, pouch (7). The 4 character ports in the same set are
  fully textured (Elias 72,333 / Big Cass 90,344 / Enzo 72,224 /
  Finn Bálor 2019 71,927 tris).
- **Unresolved discrepancy:** the two conversion sets disagree on the
  table (40,989 vs 177,330 tris) and the casket (46,054 vs 1,030 tris).
  Same names, different geometry — one of the conversions is wrong or
  they are different source variants. Do not merge the counts; the
  470,729 total is the `bannon-weapons-glb` set only. Needs a
  re-conversion check against the `.mcd` sources in `mcd-stage/`.
- Rendered proof: crowbar from the textured set
  (`weapon_crowbar_wide.png`, 272 tris) — dark textured steel, PASS.
  The grey 7 must not be shown as finished; their texture fix needs the
  `.mtls` mesh→material→texture parsing pass (30 `.mtls` + 241 `.dds`
  already extracted, List 3 record).

## 7. Renders — eye-checked, 1280×720 (Playwright + three.js r160, SwiftShader)

All in `bannon-real-2k26-replacements/renders/` (viewport 1280×720,
actual PNGs 1280×720 — not the 1280×520 of the old Shinobi harness
shots). Shooter: `work/shoot_replacements.py` (server 127.0.0.1:8903,
`viewer/render.html`). `__tris` is the harness scene total INCLUDING
rig geometry (AO discs, truss, crowd instances counted once), not the
GLB tri count — e.g. tna_lucha 1,490 GLB tris vs 2,030 scene tris.

| Render | Scene tris | Verdict (own-eyes) |
|---|---|---|
| `bannon2k_wide.png` | 119,788 | PASS. BANNON mat (orange wordmark), orange ropes, LED apron dots, textured barricade, tron glow, crowd + phones, truss. Notes: floor slab reads very bright vs the dark rig (real 2K26 floor under the key light); corner posts read near-black from some angles (LED strip faces away); near-left covers read as floating orange pads — pre-existing ringkit placement, same as the original kit |
| `bannon2k_close.png` | 119,788 | PASS. "BANNON" upright from the hardcam side, orange ropes, orange covers at the corners, LED post dotted strip, barricade texture, crowd phones |
| `bannon2k_top.png` | 119,788 | PASS. "BANNON" upright from above, ropes form the square, posts at corners, barricade ring, crowd ring with phones |
| `apron_bannon_wide.png` | 1,824 | PASS. Fabric apron panel: "BANNON" upright, "THE ARCHITECT" below it, blueprint texture. Standalone (not in the default LED assembly — see §2) |
| `tna_lucha_wide.png` | 2,030 | PASS (verify, not new). LUCHA ETERNAL apron on the faces, mat logo, orange ropes/pads, LUCHA_RING production rig (crowd/truss/lasers/pyro) |
| `tna_lucha_close.png` | 2,030 | PASS. Apron "LUCHA ETERNAL" legible on two faces (right face cut mid-word at the corner — pre-existing per-face wrap, also in List 2), mat logo upright, orange pads |
| `tna_lucha_top.png` | 2,030 | PASS. Hex mat logo centred and upright; black square is the GLB's `LUCHA_SHADOW` decal plane, not a defect |
| `realchairs_wide.png` | 504 | PASS. Real 2K26 arena chair (folding, left) + stadium chair (right), both textured (dark mottled plastic/metal is the real texture, not grey) |
| `realrig_wide.png` | 116,237 | PASS. Real 2K19 ceiling rig, textured; matches the prior lane's verified 2K19 ceiling render in composition. Dark because the real textures are black truss + dark curtain |
| `weapon_crowbar_wide.png` | 272 | PASS. Real `.mcd` crowbar, textured dark steel with rust, hook + claw read clearly |
| `ringkit_top.png` | 119,788 | CONTROL (not a deliverable). Original unbranded kit from above: blue-grey diamond mat, no legible text — so it could not settle the mat-orientation question; the apron render did (§1a) |

Failed attempts (fixed or removed, kept in this record only):
- First `realprops` parts sheet (wide): pieces tiny/dark, LED apron
  edge-on, no floor — scrapped. Replaced by `realchairs` (chairs only)
  and the `bannon2k` assembly for the LED pieces. The too-tight
  `realchairs_close.png` (chairs cropped) was deleted; wide is the proof.
- First `bannon2k_top.png` was secretly a close shot (harness bug, §1a)
  — fixed and re-shot.

No render in this set is grey-as-finished. The 2K26 floor mattress
(1,003 tris, 0 images, deliberate dark flat `[0.09,0.09,0.10]` from the
source conversion) is inside the `bannon2k` assembly; it is dark, not
grey, and there is still no mattress texture in `textures-2k26/`
(57 files) — CAK re-extract or keep-the-flat decision still owed
(prior record).

## 8. What could NOT be replaced, and why

| Stand-in | Why not replaced | What unblocks it |
|---|---|---|
| Eight-sided cage (`eightsided_cage.glb`) | Real source (Sketchfab MMA Octagon, CC-BY) needs a free Sketchfab login — browser-only, generic subagent cannot log in | Browser lane download (List 6 §1 instructions); then rescale to 9.144 m / fence 1.753 m, re-skin OCTAGON |
| Eight-sided roped ring (`eightsided_ring.glb`) | No real source exists anywhere (three lanes agree); every 8-sided model is a cage, every roped ring is 4-sided | Nothing — stays Bannon-original, labelled. Texture/skin it from real 2K26 textures if it is ever shown as finished |
| shinobiRig truss / moving heads / lasers / pyro | Real `.mcd` rigs 9271/9289/9250/9251/9282/9108 exist only as registry entries; no `.mcd`, no GLB in the workspace; source is `bakedfile01` on the unreachable Oracle VM | VM restore + Aurora CAK Foundry extract (Windows-only, needs Oodle from the owner's own 2K26 install) + `mcd2glb` |
| Arena seating bowl (6058) | Same as above; 45.59 MB `.mcd`, 34 textures, will need heavy decimation/splitting | Same as above |
| 7 grey weapons (table, cone, kendo, door, guitar, casket, pouch) | Real geometry in hand, textures not attached — name-based mapping fails | `.mtls` mesh→material→texture parsing pass (`.mtls` + `.dds` already extracted) |
| 2K26 floor mattress texture | No mattress texture exists in `textures-2k26/` or the GLB | CAK re-extract, or owner confirms keep-the-dark-flat |
| Face Club remaining 1,156 tris (shadow floor 556 + `floor_plane` tint 600) | Untextured by design (no texture exists / translucent tint layer) | Nothing — correct as-is per List 1 |
| 2K19 shells' 39 procedural video screens | No static texture (screens-off black in renders, never grey) | Bannon screen feed at runtime, not a texture swap |

## 9. Files changed / created

| File | Change |
|---|---|
| `bannon-real-2k26-replacements/glb/2k26_ring_mat_bannon.glb` | NEW — 464 tris, 6,051,160 B |
| `bannon-real-2k26-replacements/glb/2k26_apron01_bannon.glb` | NEW — 3,648 tris, 2,707,792 B |
| `bannon-real-2k26-replacements/glb/2k26_rope_bannon.glb` | NEW — 4,145 tris, 537,444 B |
| `bannon-real-2k26-replacements/glb/2k26_turnbuckle_cover_bannon.glb` | NEW — 346 tris, 665,076 B |
| `bannon-real-2k26-replacements/work/build_bannon_kit.py` | NEW — builder (image replacement, FLIP_TOP_BOTTOM rule documented) |
| `bannon-real-2k26-replacements/work/shoot_replacements.py` | NEW — Playwright shooter for the 7 scenes |
| `bannon-real-2k26-replacements/renders/*.png` | NEW — 11 renders, 1280×720 (§7) |
| `bannon-rings-6-8/viewer/render.html` | EDITED — `ARENA_RIGS.bannon2k` entry; scenes `bannon2k`, `apron_bannon`, `realchairs`, `realrig`, `weapon_crowbar` (and a removed `realprops` draft); grey-fallback exclusion list updated; top-view branch no longer swallowed by the ringkit branch + 14 m top distance for kit scenes. JS syntax-checked (`node --check`). No other scene touched |
| `bannon-rings-6-8/viewer/glb/` | Symlinks added: `2k26_*_bannon.glb` (×4) → replacements `glb/`; `2k26_arena_chair.glb`, `2k26_stadium_chair.glb` → `bannon-actual-arenas/glb/`; `arceilinglight00007_textured.glb` → `glb-arena-textured/`. Copy added: `weapon_crowbar.glb` (from List 3 textured set) |
| `bannon-real-2k26-replacements.md` | NEW — this file |

Nothing in `bannon-actual-arenas/glb/`, `bannon-rings-6-8/glb/`,
`bannon-stages-textured/`, or `bannon-weapons-glb/` was modified.
No original was deleted.

## 10. Corrections to prior records (measured this lane)

1. **Six-sided stand-ins are 1,224 tris, not 864.** The quality doc's
   864-tris figure is stale — `sixsided_aaa/impact/bannon.glb` measure
   1,224 tris / 7 meshes / 0 images today (they were rebuilt at some
   point; `faceclub_ring.glb` is also 1,224 now). Before/after in §1
   uses the measured 1,224.
2. **The 13 weapons in `bannon-weapons-glb/` are ALL grey (0 images).**
   The brief's "13 weapon GLBs" is the geometry set; the textured
   weapons are a different conversion set (`glb-textured/`, 6/13
   textured). Do not cite the 470,729-tri set as textured.
3. **Table/casket tri counts disagree between conversion sets**
   (table 40,989 vs 177,330; casket 46,054 vs 1,030) — see §6.
4. **Harness `__tris` includes rig geometry.** Do not compare it
   directly to GLB tri counts (tna_lucha 2,030 vs 1,490; bannon2k
   119,788 vs 119,360 file-rendered).
5. **The `tna_lucha` renders in this lane include the production rig**
   (crowd/truss/lasers/pyro from the `LUCHA_RING` entry a later lane
   added to `ARENA_RIGS`) — List 2's own renders were ring-only.
6. **The viewer copy of `arceilinglight00007.glb` is already the
   textured build** (13 images, 10,489,940 B) — the raw 0-image file
   lives only in `bannon-actual-arenas/glb/`.
7. **2K26 kit UVs are v-flipped vs the retexture builders** (§1a) —
   any future 2K26-kit texture swap using `mat_texture` /
   `apron_texture` must apply `FLIP_TOP_BOTTOM`.
