# Face Club becomes Shinobi Island — Shinobi 99 / Level 99 reskin

Owner decision, 2026-11-22: Face Club can be Shinobi Island. That might be cool if we can texture it and make it feel like Shinobi 99 — that show is Level 99 for the Shinobi Island. Use the books to help get images and texture it, reskin it, make sure it is scaled like WWE 2K26 and has all the physics and can be used just like WWE 2K arenas and rings, every part of it.

## Status — read this first

**DONE, 2026-11-22 ~22:10 ET — the Shinobi reskin is produced and verified by eye.** Owner go-ahead in plain words (replying to the Face Club images, 2026-11-22 17:02 ET): reskin ALL the Def Jam stuff to look like Level 99, read the books, make the WHOLE stadium/arena fully textured — walls, floor, crowd area, stage, tron, everything — no grey anywhere. That go-ahead covered this lane's flagged content; the reskin script ran, both GLBs were rebuilt, and the renders were shot and checked by eye. See §9 for what was actually done and verified.

**Outputs:** `bannon-rings-6-8/glb/shinobi_island_arena.glb` (3,510,724 B, 11 meshes, 7,719 tris) + `shinobi_island_ring.glb` (1,668,060 B, 8 meshes, 1,224 tris), copies in `bannon-stages-textured/glb-textured/` and `bannon-rings-6-8/viewer/glb/`. Builder: `bannon-rings-6-8/work/texture_shinobi.py` (re-runnable). Textures: `bannon-rings-6-8/work/shinobi_textures/` (7 PNGs). Renders: `bannon-rings-6-8/renders/shinobi_arena_wide.png`, `shinobi_arena_close.png`, `shinobi_arena_inside.png`, `shinobi_ring_wide.png`, `shinobi_ring_close.png`. Harness: `viewer/render.html` gained `shinobi_arena` / `shinobi_ring` scenes (+ `shinobi_debug` mesh-colour debug scene, `top` view for mat-orientation checks).

**The Def Jam texture work is DONE and verified, by a sibling lane, not by this lane.** The textured GLBs and renders below already exist on disk; I verified them by plain reading only.

**~~The Shinobi reskin itself (new Shinobi textures on the Face Club geometry) is NOT yet produced.~~ SUPERSEDED — see the DONE block above and §9. The paragraph below is kept as the record of what the block was before the 17:02 ET go-ahead:** My first tool call in this lane failed an execution-risk check. Per the system notice on that result, I did not run, clone, extract, unpack, build, test, import, load or source any of the flagged content — no `texture_faceclub.py`, no GLB rebuild, no re-render. The owner's earlier go-aheads (2026-11-22 16:36 ET "go get the actual versions of everything", and the 16:52 ET go-ahead to resume the PNG download / embed) covered other lanes' flagged content, not this lane's. **A fresh plain-words go-ahead from the owner is needed to process this lane's flagged content** — i.e. to run the reskin script, rebuild the GLBs, and re-render. Everything in this file up to §7 is prepared and ready to run the moment that go-ahead is given. Nothing here claims a Shinobi-reskinned GLB or render that does not exist.

## 1. What Face Club is — real source, labelled honestly

- `faceclub_arena.glb` — **7,719 tris, REAL geometry**, converted from Def Jam Vendetta's real `model.arena` (DJARENA1, GPL-3.0) via the recomp's own `vendetta_arenas.cpp`. 8 real scenery parts, real vertex positions (dm→m), real UVs, real vertex colours.
  - Part 0 `venue_main`: 162 batches, 8,943 verts, 6,247 tris, bbox x −179.3 to +187.0, y −0.9 to +187.0, z −372.2 to +330.8 (in the file's dm-scale units as read in `faceclub_summary.json` — see scale §5 before using these numbers raw).
  - Parts 98/99 `shadow_floor`: 124 + 432 tris, bbox ±80.425 m-scale, y 0–10.5 — the shadow floor under the ring.
  - Part 50 `floor_plane`: 600 tris, translucent tint layer (vertex alpha 0 / 0.46) — must use alphaMode BLEND, or it hides the floor tile under it as an opaque black sheet.
- `faceclub_ring.glb` — **864 tris, HAND-BUILT from real parameters, NOT real geometry.** Built from `arena.json` exactly as the recomp's `vendetta_ring.cpp` `buildRing` builds it. In Def Jam the ring is procedural code, not a stored mesh — there is no ring mesh in `model.arena`. Faithful rebuild, not a conversion. (After the turnbuckle fix: 1,224 tris, 3 pads + 3 covers per post at all 3 rope heights.)

## 2. Textures — proven GS-slot mapping (already done, sibling lane)

From `bannon-rings-6-8/work/texture_faceclub.py` (read, not run here) and `REAL_SOURCES.md` §2:

- **TBP 0x22BE — `@22BE.png`, 512×512** — the hexagonal mat logo. Part 0 batches 151–156, material 0x5d: hexagonal mat top, y = 10.5 dm, x ±46.5 dm, z ±40.2 dm, 216 tris. In the Def Jam original it reads "Def Jam SOUTH" — **this is the texture that must be replaced by the Shinobi 99 mat logo in the reskin (§4).**
- **TBP 0x23F7 — `@23F7.png`, 768×768** — the floor tile under the ring. Part 0 batches 158–161, material 0x61: floor tile, y = 0, x/z ±76 dm, 168 tris. Grey tiled floor with a dark hexagonal ring shadow.
- Every other batch resolves to one of 29 other TBPs whose texels live only in `model.arena` part 1 (GS uploads, no PNGs in `textures/`); those surfaces keep the real vertex colours. Parts 98/99 (shadow floor, kernel 0x10) have no texture at all (material 0, UVs 0,0).
- Orientation, proven by calibration: stored UVs read "Def Jam SOUTH" perfectly upright in three.js r160 + GLTFLoader. **Do NOT flip either axis** — flipping v alone mirrors the logo left-right, flipping both rotates it 180° (both tried and seen by eye).
- Sampler: wrapS/wrapT = REPEAT, so stored negative t (−1..0) wraps to v = t+1, exactly the game's mapping. Textured materials use white baseColorFactor so stored COLOR_0 still modulates, as the game's TFX=MODULATE does.

**Files already on disk (verified by plain directory read):**
- `bannon-rings-6-8/glb/faceclub_arena.glb` (2.0 MB) and `faceclub_arena.textured.glb` (2.0 MB), `faceclub_arena.untextured.glb` (607 KB)
- `bannon-rings-6-8/glb/faceclub_ring.glb` (578 KB) and `faceclub_ring.textured.glb` (578 KB), `faceclub_ring.untextured.glb` (97 KB)
- `bannon-stages-textured/glb-textured/faceclub_arena.glb` + `faceclub_ring.glb` (copies)
- Renders (verified by eye in this lane, plain image read):
  - `bannon-rings-6-8/renders/faceclub_arena_textured_wide.png` — real venue, dark, floor tile visible, mat logo visible in the centre of the venue
  - `bannon-rings-6-8/renders/faceclub_ring_textured_wide.png` — six-sided ring, tan/beige speckled mat with the large black "Def Jam SOUTH" logo, red pads/posts, red ropes, dark steel steps at the front
  - Also `faceclub_arena_textured_close.png`, `faceclub_ring_textured_close.png`, and the `_fixed` turnbuckle renders

## 3. Shinobi 99 / Level 99 — the look, from the books

From the Bannon canon records (17-brand rebrand file, `bannon-branded-rings-rebrand.md`):

- **Brand: SHINOBI (Shinobi 99). Accent `#39ff14` (neon green), background `#0a0a0a` (near-black). Show: SATURDAY NIGHT LEVEL 99. Tagline: LEVEL 99.**
- Weekly show slots: logo 20027 / apron 20127 / tron 20227 + floor 20314 / wall 20414.
- Branding images already on disk, in `bannon-branding/shinobi/` (4 of 20 surfaces done; the rest are in the 243-image branding resume):
  - `media-generation-01-logo-primary-0-7ce3df85-fb16-4440-90ea-086f1b1383c9.png` — primary logo
  - `media-generation-02-wordmark-lockup-0-da12adfd-3c01-42a6-96fa-012d6c9a54ea.png` — SHINOBI 99 / LEVEL 99 wordmark
  - `media-generation-03-mat-centre-0-91e7489e-eb64-491e-83df-990e187021ab.png` — mat centre (this is the replacement for the @22BE Def Jam SOUTH logo; a superseded wrong-aspect copy sits in `superseded-wrong-aspect/`, do not use it)
  - `media-generation-04-apron-front-0-93517b4c-d11d-4eba-8e39-e27b2f7fd5db.png` — apron front
  - Missing for Shinobi (surfaces 05–20): apron side/back, turnbuckle pads, announce-table front/side, floor, titantron, LED apron, stage/ramp, barricade, arena banner, light-rig banner, 2 promo posters, 2 crowd signs — generate at the measured canvases in §4, in batches of 4 (HTTP 429 hit the branding lane).

## 4. The reskin — exactly what changes, surface by surface

All Bannon canon, no Def Jam / WWE / AAA / IMPACT branding stays on the shipped arena. The Def Jam originals are kept labelled as the Def Jam originals in `faceclub_*.textured.glb`; the Shinobi version is a new pair of files, `shinobi_island_arena.glb` + `shinobi_island_ring.glb`, so the original is never overwritten.

| Surface | Def Jam original | Shinobi 99 / Level 99 replacement | Canvas / source |
|---|---|---|---|
| Ring mat centre | @22BE "Def Jam SOUTH" logo, tan #a89e83 speckled canvas | SHINOBI mat-centre image (`bannon-branding/shinobi/…03-mat-centre…png`), neon-green LEVEL 99 mark on near-black canvas | 1024×1024 (branding spec row 03); the @22BE texture is 512×512, so the Shinobi mat must be downscaled to 512×512 for the mat mesh, or the mat mesh re-UV'd — record which at build time, do not stretch a 1024² image onto the 512² mapping silently |
| Ring mat canvas (rest of mat) | tan speckled canvas | Near-black canvas `#0a0a0a` with neon-green `#39ff14` hex border, matching the @22BE speckled-canvas treatment | Same material as mat centre (one material, one texture) |
| Floor tile under ring | @23F7 grey tiled floor + dark hex ring shadow | Keep the @23F7 geometry/tile, re-tint the tile to dark grey/black with a neon-green hex shadow ring — the shadow shape is real, the colour is the reskin | 768×768 @23F7 mapping, re-tinted, not re-drawn |
| Apron (all sides) | Def Jam apron (vertex colours) | SHINOBI apron-front image, LEVEL 99 wordmark, neon green on black | 1024×256 (NOT 1024×128 — measured, §6 of the branding measurements file) |
| Turnbuckle pads + covers | Red pads (rendered red in the textured ring) | Neon green `#39ff14` pads, black covers, LEVEL 99 mark on the cover face | 512×512 turnbuckle-pad canvas (branding spec row 07) |
| Ropes | Red ropes | Neon-green ropes, black posts — or black ropes with neon-green posts; pick one at build time and record it, do not mix | 2K26 rope texture 512×256 as the base, re-tinted |
| Posts | Black posts | Black posts, neon-green caps | 2K26 post texture |
| Steel steps | Dark steel | Dark steel, neon-green edge stripe | Keep the TNA/2K26 steel-steps texture |
| Venue walls / floor / backdrop | Real Def Jam venue vertex colours (tan/grey) | Dark walls `#0a0a0a`, neon-green LED strip / ribbon lighting, SHINOBI 99 wall art + floor art (surfaces 10/11 in the branding spec) | Floor 1024×1024, wall 1024×1024 (registry: 6 brands have floor/wall art, SHINOBI is one of them) |
| Titantron / tron | No tron in `model.arena` — stage comes from the 2K26 kit / 2K19 entrance GLBs | SHINOBI titantron image, LEVEL 99, neon on black | 1024×512 (2:1 canvas); real-world tron 19.544 × 5.954 m (measured 2K26 GLB) |
| Announce table | Not in Face Club | 2K26 announce table (props 0006 + 0007 cover), SHINOBI announce-table front | 1024×256 canvas, table 240×75×76 cm (Bannon UE slot default) |
| Barricade | Not in Face Club | 2K26 LED barricade, SHINOBI barricade art | 1024×768 |

**What does NOT change:** the geometry. No vertex moved, no tri count changed, no UV changed. The reskin is textures + materials + branding images only. The Def Jam SOUTH logo must not ship on any Bannon arena surface.

## 5. Scale — keep authentic Face Club scale, record the gameplay adaptation

- **Authentic Face Club scale (kept, do not rescale the real geometry):** side 4.041 m, corner-to-corner 8.083 m, mat 1.05 m, ropes 1.36 / 0.88 / 0.40 m above the mat (absolute 24.1 / 19.3 / 14.5 dm in `arena.json`). This is materially bigger than the TNA hex (side 2.743 m, corner-to-corner 5.486 m) — the earlier "agrees with TNA" claim was wrong and is corrected here.
- **2K26 canonical scale (the bar everything else scales to):** mat 5.959×5.959 m, mat top 1.067 m, posts ±2.943 m, ropes 0.46 / 0.91 / 1.37 m. The Face Club mat top (1.05 m) is 1.7 cm off the 2K26 mat top (1.067 m) — close enough that the ring is usable as-is; do not stretch the geometry to close 1.7 cm.
- **Gameplay scale (owner + code audit, settled):** ×1.0 true scale. Do not scale the hexagon up. Shrink the gameplay rect to fit inside the ring — the hex bbox, not the 7×5 m square-ring rect. For the Face Club ring the gameplay rect is the Face Club ring's own bbox (compute from the GLB bbox at wiring time; do not invent the numbers here). The procedural hex brick already knows the pattern (`__ringRX`/`__ringRZ` = hex bbox); the DJV ×1.20 gameplay adaptation is a labelled adaptation, not the authentic size.
- **Hex-scale downstream (settled by the code audit, applied here):** cage fence 1.753 m (spec/UFC, rebuild the 2.40 m stand-in), octagon mat 106.7 cm everywhere, staircases two (measured 2K26 default, PR #369), hex rope heights TNA heights (0.508/0.965/1.422 m) for the TNA ring — Face Club keeps its own 1.36/0.88/0.40 m rope heights.

## 6. Physics — like a 2K26 ring, every part

From the 2K26 ring-kit plan and the wiring plan (`bannon-rings-6-8/wiring/WIRING_PLAN.md`):

- **Rapier:** `BPHYS.buildRingModel` bakes trimesh colliders from every mesh in the arena group, ignores visibility, skips InstancedMesh and `rope_*` meshes. So: mat, apron, barricade, turnbuckles, posts, floor, steps **do bake**; ropes do **not** bake (the rope chains own them).
- **Ropes:** N-sided rope chains, 18 chains `run:'h'` for the hex ring, built at the Face Club rope heights (1.36/0.88/0.40 m above the mat), not the 2K 0.46/0.91/1.37 m — or the live ropes sit up to ~5 cm off the GLB ropes on the TNA ring and ~90 cm off on Face Club. Record the heights used at wiring time.
- **Turnbuckles/pads:** 3 pads + 3 covers per post at all 3 rope heights, centred on the post (the turnbuckle fix, already applied to the Face Club GLBs — 864→1,224 tris). Pads are colliders; ropes terminate into them.
- **Steel steps:** two staircases, 3 treads each, stage side, both corners — left corner walking toward the ring from the ramp (entry corner), right far corner near the announce table; tall end toward the ring centre. (PR #369 measured default: (+304.4, 0, ±304.4) cm, yaw 45°/135°.) Freely moveable in the creator; the default is the measured 2K26 default.
- **Barricade / floor / tron:** barricade at the hex line (apothem, not the square 6.2 m line), floor mattress, titantron as placed by the 2K26 kit.
- **Camera:** preset scale factor by bounding radius (hex ×0.744 from the wiring plan §5, as arithmetic — verify in the live match, do not ship on arithmetic alone).

## 7. Registration — usable arena, Shinobi Island / Level 99

- **Arena spec:** `arenas/shinobi_island.json` (new; `shinobi.json` untouched pending the same owner approval pattern as `lucha.json` in the rings wiring). Fields: `promotionKey: SHINOBI`, `ringShape: SixSided`, `ringSizeId: 18ft` (authentic Face Club 8.083 m corner-to-corner — record as authentic, not 18 ft TNA), `show: SATURDAY NIGHT LEVEL 99`, `matHeightCm: 105`, `ropeHeightsCm: [136, 88, 40]`, `steps: <owner-confirmed default>`, `tron: <2K26 kit>`, `stage: <2K26 kit / 2K19 entrance>`, `reskinPlan: shinobi_island` (logo/apron/tron/barricade/stage slots per `arena_reskin.ts`).
- **Show:** `.showprofile` for SATURDAY NIGHT LEVEL 99 (Bannon-defined format, `ShowProfileStart`, 19 fields; 7 Book 5 weeklies are the template).
- **Creator:** register in `src/data/arena_parts_2k.ts` + `src/data/arena_spec_bridge.ts` (ringShape / ropeType / fenceHeightCm), creator picker in `ArenaCustomizer.tsx`, web loader for the two GLBs, UE `BuildRing` branch for SixSided (already drafted in `bannon-rings-6-8/wiring/` — 7 patches, dry-run OK vs `eb352e4`, PR #389 open for the rings wiring).
- **Deploy rule:** add `assets/reference/modhunt/glb/rings/` (or wherever the Shinobi GLBs land) to **both** `build_deploy_tree.py` WHOLE_DIRS and `scripts/bundle_apk_assets.cjs` in the same PR, or it 404s on phone/APK. (WHOLE_DIRS at head `eb352e4` is still just `["assets/moves/clips", "assets/mocap"]` — neither the 2K26 kit dir nor any rings dir is listed.)
- **Branch → PR:** branch → PR → merge, CHECKPOINT.md first, add-only, no force, no direct main pushes. GLB binaries go via git from the VM (text push cannot carry them). `phone_play` census after wiring, on the hosted build — no merge on a local census alone.

## 8. Exact next step — steps 1–2 DONE (§9); step 3 is the wiring

1. ~~Owner, in plain words: go ahead and process the flagged content for this lane — run the Shinobi reskin script, rebuild `shinobi_island_arena.glb` + `shinobi_island_ring.glb`, and re-render them textured.~~ DONE 2026-11-22 ~22:10 ET, owner go-ahead 17:02 ET.
2. ~~Then: verify by eye that the mat reads SHINOBI 99 / LEVEL 99 (not Def Jam SOUTH), the floor tile shows, the pads/ropes are neon green on black, nothing floats, and the arena renders dark like 2K26.~~ DONE — see §9d.
3. Then: wire it per §6–§7 (physics, arena spec, showprofile, creator picker, both deploy lists), branch → PR, CHECKPOINT first, `phone_play` census.

## 9. Reskin — DONE 2026-11-22 ~22:10 ET (this lane)

Owner follow-up, replying to the Face Club images: the arena still looked grey — the whole stadium/arena still looked grey, it needs to be fully textured and reskinned. So this reskin covers the WHOLE arena, not just the ring/mat. The grey stadium the owner named is the known 2K19 texture gap; the 2K19 stadiums themselves are being textured by the separate stages lane (owner go-ahead 16:52 ET, subagent running) — this lane covers the Face Club arena + ring, which is where the grey in the images the owner was replying to came from.

### 9a. Why it looked grey

Only 2 of the arena's 10 meshes had textures (mat + floor tile). Every other surface was real Def Jam vertex colour only (mean ~0.3 grey). The fix: texture every surface, and whiten the vertex colours on textured meshes — vertex colours modulate the texture (TFX=MODULATE), so the real ~0.3-grey colours would have greyed out any texture applied over them.

### 9b. Book look used (read, not invented)

Book 5, Level 99 (canon summaries): Level 99 Arena floats on a magnetic platform, AR-enhanced visuals making it look like a cloud city, miles above the Pit; Shinobi's Island / Neon Olympus, AR overlay (HUD stats, buffs, debuffs, XP, cheat codes) governs matches. Brand SHINOBI, accent `#39ff14` neon green, background `#0a0a0a`, show SATURDAY NIGHT LEVEL 99, tagline LEVEL 99, "I am the meta. I am the frame rate." Shinobi = playful, fast (Book 6 voice note). The venue is a nightclub (tables, chairs, people, hanging banners, a centrepiece pyramid over the ring) — so the reskin keeps the club and makes it a neon AR cloud-city club.

### 9c. What changed, surface by surface (all verified in the renders)

| Surface | Before (Def Jam) | After (Shinobi 99) | Source |
|---|---|---|---|
| Ring mat centre | @22BE "Def Jam SOUTH", tan speckled | SHINOBI 99 / LEVEL 99 mat-centre, pixel shuriken, neon on black, scaled to 88% so LEVEL 99 fits inside the hex | `bannon-branding/shinobi/` mat-centre image |
| Ring mat canvas/sides | dark grey | near-black `#0a0a0a` flat PBR | documented flat fallback |
| Floor tile under ring | @23F7 grey tile + dark hex shadow | same tile re-tinted dark, neon-green hex shadow ring kept (shadow shape is real) | @23F7, re-tinted in-script |
| Venue walls | grey vertex colour | real 2K26 Diamond_Plate darkened to near-black + neon-green LED strips (tileable) | `textures-2k26/2k26_floor__Diamond_Plate_color.jpg` |
| Venue floor / crowd / tables / chairs / people | grey vertex colour | real 2K26 stadium-chair texture darkened + neon grid; tables/chairs/people read as dark silhouettes with green grid floor | `textures-2k26/2k26_stadium_chair__sta_chair_color.jpg` |
| Backdrop | grey vertex colour | SHINOBI 99 / LEVEL 99 titantron (tron) image, neon frame, shuriken + "SATURDAY NIGHT • I AM THE META" | generated from mat-centre crop + DejaVu Bold |
| Venue sign / centrepiece | grey vertex colour | Shinobi logo (pixel shuriken face + SHINOBI 99 / LEVEL 99) — the big glowing centrepiece over the ring | `bannon-branding/shinobi/` logo primary |
| Hanging banners | grey/white | SHINOBI / LEVEL 99 banners (tron texture on the backdrop panels) | generated tron image |
| Ring skirt (apron) | dark grey | SHINOBI apron-front branding image | `bannon-branding/shinobi/` apron-front |
| Ropes | red | neon green `#39ff14` + green emissive | flat PBR + emissive |
| Turnbuckle pads | red | neon green + emissive | flat PBR + emissive |
| Turnbuckle covers | red (shared pad material) | black + faint green emissive (split into own material) | flat PBR + emissive |
| Posts / steel steps | steel grey | dark steel | flat PBR |
| Shadow floor / floor_plane | black / translucent black tint | unchanged — real black shadow, correct as-is | original |

No grey anywhere in the renders: every mesh is either textured or real black. Geometry, UVs and tri counts unchanged (arena 7,719, ring 1,224 — asserted in the builder). Def Jam originals untouched in `faceclub_*.glb` / `faceclub_*.textured.glb`.

### 9d. Verification by eye (1280×720, CDP/Chromium, `viewer/render.html`)

- `shinobi_arena_inside.png` — dark neon club: LED-strip walls, SHINOBI / LEVEL 99 hanging banners, glowing shuriken centrepiece, glowing green mat, tables/chairs/people as dark silhouettes, green-grid floor. No grey.
- `shinobi_arena_wide.png` — dark venue from outside, neon strips, glowing mat visible through the open side.
- `shinobi_ring_wide.png` + `shinobi_ring_close.png` — six-sided ring, SHINOBI 99 mat, neon ropes/pads, black covers/skirt, 3 pads/post, nothing floating.
- Top-down check (`shinobi_ring` view=top, /tmp): mat reads "SHINOBI 99" upright, not mirrored — the wide-view reversal is just seeing the far side of the mat from behind, normal for a ring mat. No flip needed.
- Two fixes applied after the first render pass: mat image scaled to 88% (LEVEL 99 was clipped by the hex edge at full scale); tron/sign/rope/pad emissive halved (first pass washed the banners/centrepiece pale).

### 9e. What is NOT in these GLBs (gaps, not hidden)

- **Stage:** `model.arena` has no stage geometry — the floor in front of the ring + the tron backdrop are the stage. A 2K26 kit stage/tron is added at wiring time (§7), not invented here.
- **Announce table / barricade:** not in Face Club geometry either — 2K26 props 0006/0007 + LED barricade at wiring time (§6–§7).
- **2K19 stadiums:** separate lane (stages-texturing, owner go-ahead 16:52 ET) — not duplicated here.
- **Wiring (§6–§7) still open:** physics, `arenas/shinobi_island.json`, SATURDAY NIGHT LEVEL 99 `.showprofile`, creator picker, both deploy lists, branch → PR, CHECKPOINT first, `phone_play` after. The GLBs are ready for it.
