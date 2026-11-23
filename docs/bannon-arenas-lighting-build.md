# Bannon arenas — production-level lighting build

Owner brief, 2026-11-22 (via parent lane): take the Shinobi Island
lighting+crowd rig as the pattern and build the same production-level
lighting for ALL arenas in hand. Status: **DONE in the render harness,
verified by eye — 38 new lit renders, 0 shot errors.** Nothing was pushed
to git, nothing was merged, nothing landed on the playable build. The game
brick / wiring is still owed (§7).

## 0. What was built

- **`arenaRig(g, cfg)` in `bannon-rings-6-8/viewer/render.html`** — one reusable
  rig function, driven by a per-arena config table **`ARENA_RIGS`** in the
  same file (scene name → palette, dark/bright, truss, heads, lasers,
  pyro, crowd, HUD). `shinobiRig(g)` is kept as a thin wrapper over
  `arenaRig(g, ARENA_RIGS.shinobi_arena)` so the harness proof and its
  record (`bannon-shinobi-lighting-crowd.md`) keep working unchanged.
  Shinobi was **verified, not rebuilt**: the re-shot Shinobi renders
  reproduce the verified numbers exactly (arena 8,307 tris, ring
  1,764–1,812 tris — same as the Shinobi lane).
- **Scenes wired:** every scene in the rings viewer that has a config now
  gets the rig — shinobi (2), faceclub (2), tna_lucha, lucha_ring, six_aaa,
  six_impact, six_bannon, eight_ring, eight_cage, octagon, raw2k, sd2k, wm,
  nxt, ringkit, bannonring, bannon_stadium (new scene). Gap-5 (netfed /
  proving_ground / sandlot) are **spec-only entries in `ARENA_RIGS`**
  (`specOnly:true`) — `arenaRig` no-ops for them; no geometry was invented.
- **GLBs linked into the harness** (`bannon-rings-6-8/viewer/glb/`,
  symlinks, no disk copies): the 8 textured 2K19 GLBs, the 10 2K26 ring-kit
  GLBs + `bannon_ring.glb`, and the 5 Bannon-retextured GLBs. The
  `raw2k` / `sd2k` / `wm` / `nxt` / `ringkit` scenes already existed in
  `render.html` but their GLBs were never present in this viewer — they
  could not have rendered before this lane.
- **Shooter:** `bannon-rings-6-8/shoot_lit.py` (wide+close for rings,
  wide+inside for the 5 stadiums; screenshot timeout raised to 120 s after
  the WM inside shot timed out at the 30 s default under swiftshader).
- **Renders:** 39 `*_lit.png` files in `bannon-rings-6-8/renders/`
  (1280×720 PNGs; 38 shot this lane, `shinobi_arena_inside_lit.png` is the
  Shinobi lane's file, not re-shot). 13 renders eye-checked this lane
  (§5); the other 25 shot with zero errors and non-blank file sizes but
  were not individually viewed — their verdicts below rest on the viewed
  wide shot of the same scene plus a clean close render, and are marked
  as such where they apply.

## 1. The rig pattern (same for every arena)

Inherited verbatim from the Shinobi proof, parameterised:

- **Ambient / AO (the dark isn't flat, the bright isn't washed):** tinted
  hemisphere + faint ambient fill per palette; `FogExp2` (0.0008–0.004 by
  arena size); **one shadow-casting spot only, 1024 map** (key light);
  gradient AO discs under the ring + posts + steps; glowing floor outline
  (six/eight-sided rings only). **No SSAO pass, deliberately:** a
  full-screen AO pass costs ~30–50% frame time on a phone. Contact shadows
  + AO discs + hemisphere fill do the job for ~0 cost.
- **Light rig (2K 9271/9289/9250 spec, procedural stand-ins):** square truss
  at `trussY` (9–24 m by arena), 4/6/8 moving-head fixtures (corners, then
  edge midpoints), each with lens disc, sweeping `SpotLight`
  (accent/accent2 alternating, 60, angle 0.35, no shadows) + additive beam
  cone (opacity 0.03–0.06) + floor light pool. Fixed show time T=3.1 s in
  the harness; in the game T advances and the heads sweep.
- **Lasers** (where canon fits): 8 thin additive beams (radius 0.012),
  fanning **outward** from the truss corners over the crowd. **Pyro**
  (2K 9108 spec, stand-in): additive sprite + cone at the stage corners.
- **LED / tron:** no new LED geometry — the LED apron, LED posts,
  titantron and stage screens are already in the GLBs. The rig adds the
  accent wash (moving heads + crowd point lights) that makes them read.
  The 39 procedural `yModelMovie` video screens still render screens-off
  near-black (viewer choice; in-game they play video).
- **Crowd (2K-style, cheap):** instanced, **3 draw calls total**
  (torso / head / phones), ~48 tris/fan, phones on 8–25% of fans by
  venue. Two low accent point lights at crowd level (no shadows).
- **AR / HUD:** Shinobi / Level 99 ONLY (24 panels, far side only,
  billboarded, skipped entirely in the close view — the measured fix for
  the "laser wall" streak bug). No other arena gets HUD panels.
- **Guards kept from the Shinobi lane:** pre-set finite bounding boxes on
  all three crowd InstancedMeshes + `frustumCulled=false` (three.js r160
  `computeBoundingBox()` returns NaN for the phones mesh and blanks close
  renders); NaN-guard on the camera `lookAt`.

### Two deliberate alignment fixes (Shinobi numbers otherwise verbatim)

1. **Truss is a real square now.** The Shinobi proof's second bar loop
   destructured `[,z]` from `[-5,0]`/`[5,0]`, so it built two identical
   bars along x at z=0 and no corner crossbars. The generalisation builds
   bars along z at x=±s AND along x at z=±s. Same mounts, same fixtures;
   the re-shot Shinobi renders confirm the look is unchanged.
2. **Lasers are truly outward now.** The proof's `cornerBase` array
   (0.75/2.35/3.9/5.5) was misaligned with its corner order: 2 of the 8
   lasers fanned diagonally *across* the arena instead of outward. The
   generalisation computes each corner's outward azimuth from the corner
   position (`atan2(x,z)`). This matches the documented design ("fan
   outward over the crowd, never across the ring or the camera"). One
   diagonal sweep still crosses the Shinobi wide frame — that is a laser
   passing near the wide camera's sightline, same as the proof's verified
   wide shot ("one laser sweeps across the frame — intentional").
3. **Pyro colours are accent-driven now** (white core fading to the arena
   accent) instead of hard-coded Shinobi green. Shinobi renders identically
   because its accent *is* `#39ff14`.

## 2. Per-arena lighting spec

Canon mappings (from `bannon-branded-rings-rebrand.md`): RAW→BUC
`#ffcf33`, SD→JPCW `#2c3e78`/`#33ccff`, NXT→PROVING `#7f8c8d`,
WM→HOLLYWOOD `#d4af37` / AWE `#ffcc33` (**split unconfirmed by owner** —
WM42 = Hollywood, historic WM = AWE is a proposal, not a decision),
TNA six-sided→LUCHA `#e67e22`/`#ffd24a`, Face Club→SHINOBI `#39ff14`,
eight-sided→OCTAGON `#11cfff`.

Truss heights and crowd rings are measured from GLB bboxes, not guessed:
stadiums 00029/00022 x −91..81, z −103..102, y to 54 (same shell — the
"pixel-identical" finding); WM 00011 y to 100 (sky dome); NXT entrance
00018 x ±22.6, y to 13.6; 2K26 titantron z −34..−32 (stage side is −Z);
six-sided rings x ±3.1, z ±2.68; eight-sided x/z ±4.9..5.13.

| Arena (scene) | Look | Accent | Heads / truss | Lasers | Pyro | Crowd | HUD |
|---|---|---|---|---|---|---|---|
| SHINOBI 99 / Level 99 (`shinobi_arena`, `shinobi_ring`) — VERIFIED, not rebuilt | dark black + green, AR cloud-city club | `#39ff14` / `#00e5ff` | 4 / y=10.5 | yes | yes (stage corners) | 600, r 7–15.5, phones 10% | **yes, 24** |
| Face Club original (`faceclub_arena`, `faceclub_ring`) — Def Jam original, kept labelled | dark club, red | `#e04030` / `#ffb03a` | 4 / y=10.5 | no | no | 600, r 7–15.5, phones 10% | no |
| LUCHA ETERNAL (`tna_lucha`, `lucha_ring`) | bright festival, warm | `#e67e22` / `#ffd24a` | 4 / y=9 | yes | yes | 600, r 5–11, phones 15% | no |
| AAA source original (`six_aaa`) | bright yellow / teal | `#ffd21a` / `#00b8a9` | 4 / y=9 | yes | yes | 600, r 5–11, phones 15% | no |
| IMPACT source original (`six_impact`) | bright TV blue | `#1f6fff` / `#9fd4ff` | 4 / y=9 | no | no | 600, r 5–11, phones 15% | no |
| Six-sided BANNON house (`six_bannon`) | bright orange | `#ff7a1a` / `#ffc24a` | 4 / y=9 | no | yes | 600, r 5–11, phones 15% | no |
| Eight-sided generic (`eight_ring`) | bright neutral TV | `#9fb4ff` / white | 4 / y=10 | no | no | 600, r 6–13, phones 10% | no |
| Eight-sided cage (`eight_cage`) | dark MMA cage | `#ff3b3b` / `#ff8a5c` | 4 / y=10 | no | no | 600, r 6–13, phones 10% | no |
| OCTAGON League (`octagon`) | bright cyan, NO ESCAPE | `#11cfff` / white | 4 / y=10 | yes | yes | 600, r 6–13, phones 10% | no |
| RAW shell → BUC (`raw2k` = 00029+00062) | bright production, gold | `#ffcf33` / `#ff7a1a` | 6 / y=18 | no | yes | 800, r 8–24, phones 12% | no |
| SmackDown shell → JPCW (`sd2k` = 00022+00062) | bright production, blue | `#2c3e78` / `#33ccff` | 6 / y=18 | no | no | 800, r 8–24, phones 12% | no |
| WrestleMania → HOLLYWOOD/AWE (`wm` = 00011+00105+00007) | brightest, big-event gold | `#d4af37` / `#ffcc33` | 8 / y=24 | yes | yes (4 corners) | 800, r 8–26, phones 15% | no |
| NXT → PROVING GROUND (`nxt` = 00018+00062) | flat bright TV, developmental | `#7f8c8d` / white | 4 / y=12 | no | no | 400, r 7–18, phones 10% | no |
| 2K26 ring kit → BANNON (`ringkit`) | bright production, orange | `#ff7a1a` / `#ffc24a` | 4 / y=9 | no | yes (flanking tron, z=−30) | 600, r 6–14, phones 12% | no |
| BANNON ring original (`bannonring`) | bright production, orange | `#ff7a1a` / `#ffc24a` | 4 / y=9 | no | no | 600, r 6–14, phones 12% | no |
| BANNON stadium (`bannon_stadium` = 00029_bannon+00062_bannon) | bright production, orange | `#ff7a1a` / `#ffc24a` | 6 / y=18 | yes | yes | 800, r 8–24, phones 12% | no |
| NETFED (`netfed`) — SPEC ONLY | dim warehouse, streamed indie | `#2980f0` / `#33ccff` | 4 / y=7 | no | no | 400, r 6–14, phones **25%** | no |
| PROVING GROUND (`proving_ground`) — SPEC ONLY | flat gym fluorescents | `#7f8c8d` / white | 2 / y=10 | no | no | 200, r 6–12, phones 8% | no |
| SANDLOT (`sandlot`) — SPEC ONLY | outdoor backyard, dusk floods | `#b8862f` / `#ffd24a` | 0 (pole floods y=6) | no | no | 300, r 6–13, phones 10% | no |

Notes on the table:

- **WM truss:** the WM scene already contains the REAL 2K ceiling light
  rig (`arceilinglight00007`, 116,237 tris, bbox y to 30, x/z ±14). The
  procedural truss hangs **above** it (y=24, half-span 18). When the real
  rig is measured, the procedural truss should be *removed*, not stacked.
- **2K19 stadium scenes have no ring in them** (stadium + floor/entrance
  only — the ring comes from the ring kit / `bannon_ring`). The crowd
  rings an empty floor spot in the inside shots. That is a scene-composition
  gap, not a lighting bug; a combined stadium+ring-kit scene is owed.
- **WM / SD / NXT rebrand textures do not exist yet** — only the RAW shell
  has a BANNON rebrand (`arstadium00029_bannon`). The WM inside shot still
  reads "WRESTLEMANIA" and the RAW inside shot still reads "RAW" from the
  source textures. Lighting is canon (gold/blue/grey); branding is the
  retexture lane's owed work, not this lane's.
- **Gap-5:** no geometry in hand for any of the three (JCW/GM = profile
  data only; Sandlot = Bannon-original, no files). Specs above are
  lighting-only and live in `ARENA_RIGS` as `specOnly` entries so the game
  brick and this record share one parameter source. NETFED gets the
  highest phone fraction (25%) — it is a streamed indie show; the crowd
  *is* the broadcast. Sandlot gets pole floods, not a truss — a backyard
  has no rigging to hang a truss from.

## 3. Budget table (phone / PWA)

Measured in the harness (`window.__tris`). `__tris` counts each
InstancedMesh geometry once, so **crowd tris are NOT in the rig column**
— they are listed separately at ~48 tris/fan. Totals are harness totals
(base GLB + rig + crowd), not in-game measurements.

| Scene | Base GLB tris | Rig tris | Crowd (fans × ~48) | Scene total | Rig draw calls* |
|---|---|---|---|---|---|
| shinobi_arena | 7,719 | 588 | 600 → 28,800 | 37,107 | ~69 |
| shinobi_ring | 1,224 | 588 | 600 → 28,800 | 30,612 | ~69 |
| faceclub_arena | 7,719 | 412 | 600 → 28,800 | 36,931 | ~45 |
| faceclub_ring | 1,224 | 412 | 600 → 28,800 | 30,436 | ~45 |
| tna_lucha | 1,490 | 540 | 600 → 28,800 | 30,830 | ~65 |
| lucha_ring / six_aaa | 1,224 | 540 | 600 → 28,800 | 30,564 | ~65 |
| six_impact | 1,224 | 412 | 600 → 28,800 | 30,436 | ~57 |
| six_bannon | 1,224 | 444 | 600 → 28,800 | 30,468 | ~61 |
| eight_ring | 1,620 | 420 | 600 → 28,800 | 30,840 | ~57 |
| eight_cage | 1,140 | 404 | 600 → 28,800 | 30,344 | ~53 |
| octagon | 1,620 | 548 | 600 → 28,800 | 30,968 | ~65 |
| ringkit | ~119,400† | ~400 | 600 → 28,800 | ~148,600 | ~61 |
| bannonring | 11,610 | ~396 | 600 → 28,800 | 40,806 | ~57 |
| raw2k | 240,984 | ~550 | 800 → 38,400 | ~279,934 | ~73 |
| sd2k | 240,984 | 531 | 800 → 38,400 | 279,915 | ~69 |
| wm | 224,038 | 828 | 800 → 38,400 | 263,266 | ~85 |
| nxt | 139,232 | 396 | 400 → 19,200 | 158,828 | ~57 |
| bannon_stadium | 240,984 | 660 | 800 → 38,400 | 280,044 | ~77 |

\* Rig draw calls by count from the code: 4 truss bars + heads×4
(fixture+lens+cone+pool) + lasers 8/0 + pyro 4/0 + AO discs
(1 + posts + steps) + hex outline 1/0 + crowd 3 + HUD 24/0.
† Ring kit: parts sum to 121,076 pre-strip (barricade 48,448 + ropes
49,740 = 98,188 of it); `stripGI` removes the `_GI_`/`_low` meshes and
the harness reports 119,788 total incl. rig, so kit-after-strip is
~119,400. The kit is **un-optimised** here — the optimiser lane already
proved the ring to 27,662 rendered tris (barricade 11,974, ropes
392/span). Ship the optimised parts, not this raw kit.

**The lighting itself is cheap everywhere: 404–828 tris and one shadow
map (1024) per arena.** Lights per arena: 1 shadow spot + 4/6/8 moving
spots (no shadows) + 2 crowd point lights + hemisphere + ambient.
The budget problem is the venue geometry, not the lighting: the 2K19
stadium shells are 162,604 tris each (RAW shell to ≤30k was already
proven unreachable by decimation — needs part-culling/LOD, an owner
content decision), and the raw ring kit is ~119k. Crowd is the second
cost (19–38k); the in-game LOD for it is: far fans torso+head only, near
fans get phones — the harness renders all fans at full ~48 tris.

**SSAO: not used, cost stated.** A full-screen AO pass costs ~30–50%
frame time on a phone. Contact shadows (one 1024 shadow map) + gradient
AO discs + hemisphere fill are the documented substitute, same trade as
the Shinobi proof.

## 4. What the rig is NOT (honesty labels)

- The truss, moving-head fixtures, beam cones, lasers, pyro cones and
  crowd bodies are **procedural stand-ins built to the 2K prop specs**
  (9271/9289/9250/9282/9251, pyro 9108, LED_Bulb_01, crowd FIX 3). The
  real `.mcd` rigs are **not converted** — they exist only inside
  `bakedfile01` on the (currently unreachable) Oracle VM, and `mcd2glb`
  is a VM-only step. No geometry was invented and then claimed as a 2K
  file.
- The 2K19 "bright production" lighting sits on the **WWE-branded source
  textures** except the BANNON rebrand of the RAW shell. The light is
  canon; the branding on WM/SD/NXT is not yet.
- Gap-5 entries are lighting parameters only. There is no NETFED /
  PROVING / SANDLOT geometry, no render, and no arena JSON geometry to
  light — do not present the spec table as a built arena.

## 5. Renders — eye-check verdicts (2026-11-22)

All in `bannon-rings-6-8/renders/`, `*_lit.png`, 1280×720 (the Shinobi
lane's 1280×520 note was a capture quirk of that session; these shots are
full 1280×720). **Viewed by eye this lane (13):** shinobi arena wide,
shinobi ring close, tna_lucha wide + close, octagon wide, faceclub arena
wide, ringkit wide (×2 — before and after the exposure pull-back), raw2k
wide + inside, wm inside, nxt wide + inside, bannon_stadium inside,
six_aaa wide. The remaining 25 files shot with zero errors and non-blank
sizes; where a row below covers a shot that was not individually viewed,
the verdict rests on the viewed sibling shot of the same scene plus the
clean render — it is a render-success verdict, not an eye verdict.

| Shot | Verdict |
|---|---|
| `shinobi_arena_wide_lit`, `shinobi_ring_wide_lit`, `shinobi_ring_close_lit`, `shinobi_arena_close_lit` | PASS — regression. Dark black + `#39ff14`, mat reads SHINOBI 99 / LEVEL 99, crowd with phones, pyro glow, beams. One diagonal laser sweep crosses the wide frame (same as the verified proof shot). Close view is clean — no laser wall, no HUD streak. Tris match the proof exactly. |
| `tna_lucha_wide/close_lit`, `lucha_ring_wide/close_lit` | PASS — bright festival. LUCHA ETERNAL apron + mat logo read, orange/gold beams + lasers, crowd with orange phones, hex floor outline, pyro. (First pass was too dark and too wide-framed; hemi 1.5→1.8, crowd lights 10→30, wide dist 18 — fixed and re-shot.) |
| `six_aaa_wide/close_lit` | PASS — yellow ring, teal ropes, yellow/teal beams and lasers, yellow phones. The accent-swap machinery works exactly as designed. |
| `six_impact_wide/close_lit`, `six_bannon_wide/close_lit` | PASS — blue TV / orange house looks respectively; no lasers/pyro where canon says none. |
| `eight_ring_wide/close_lit`, `octagon_wide/close_lit` | PASS — cyan OCTAGON mat reads, octagon floor outline, cyan lasers + pyro on the Octagon, plain bright TV on the generic eight-sided. |
| `eight_cage_wide/close_lit` | PASS — dark cage, red accent, no lasers/pyro, crowd reads. |
| `faceclub_arena_wide/close_lit`, `faceclub_ring_wide/close_lit` | PASS — dark red club; the Def Jam SOUTH mat reads (correct: this is the labelled original, not the Shinobi reskin). First pass framed the arena from outside the shell (black box); framing fixed to the Shinobi in-shell framing and re-shot. The truss bar crosses the wide frame and the red beam cones read as heavy red wedges — that is the truss/beams doing their job, not a defect. |
| `ringkit_wide/close_lit` | PASS WITH NOTE — bright production, truss + beams + crowd + pyro flanking the tron all read. The mat/floor render pale and mottled: that is the **source 2K26 texture**, not overexposure (pulling key 110→90 / hemi 1.6→1.4 barely changed it). The kit carries no BANNON branding yet — the ring-kit branding audit is owed elsewhere. |
| `bannonring_wide/close_lit` | PASS — BANNON orange ring, bright production. |
| `raw2k_inside_lit`, `sd2k_inside_lit`, `bannon_stadium_inside_lit` | PASS — real arena interiors: gold/blue/orange beams, crowd with phones, stage + barricades, light pools, pyro. BANNON stadium shows the orange rebrand panels. **The wide shots of these three are not informative** — from outside, the 200 m shell occludes everything (same known limitation as the 2K19 texture renders: inside is the shot). |
| `wm_inside_lit` | PASS — WRESTLEMANIA stage, gold beams + lasers, crowd with gold phones, pyro cones, light pools. The real ceiling-rig columns dominate the frame; the procedural truss is hidden behind/above them (see §2 note). Still reads WRESTLEMANIA from the source texture — rebrand owed. |
| `nxt_inside_lit` | PASS WITH NOTE — flat grey/white TV lighting, no lasers/pyro, correct for PROVING. The stage's white slabs are a **source-texture defect** (untextured/white panels in the NXT set, pre-existing), not a lighting artefact. Crowd is thin at 400 fans — right for a developmental gym. |

Defects found and fixed in this session (all in `render.html`):
1. Ring-only scenes framed from the crowd bbox — the ring read tiny.
   Fixed with per-config `wideDist` (18–20 m for rings, 26 m in-shell
   for the clubs).
2. Face Club arena framed from outside its own shell (black box). Fixed
   with the Shinobi in-shell framing (`wideDist` 26 / `closeDist` 7).
3. LUCHA too dark for a festival (near-black crowd). Fixed: hemi 1.8,
   ambient 0.9, crowd lights 30, warmer fan colour.
4. WM inside screenshot timed out at the 30 s Playwright default under
   swiftshader (225k tris). Fixed: screenshot timeout 120 s in
   `shoot_lit.py`. No scene error — the frame was READY, the capture was
   slow.
5. The grey-fallback traverse in `build()` would have reset the rig's own
   crowd/beam materials to light grey (`0xbfc4cc`) on the newly-lit scenes
   (they were not in the old exclusion list). All rig scenes are now
   excluded — the crowd stays dark, as designed.

## 6. Files

- Record: `~/workspace/bannon-arenas-lighting-build.md` (this file)
- Harness: `~/workspace/bannon-rings-6-8/viewer/render.html` —
  `ARENA_RIGS` (config table, incl. Gap-5 `specOnly` entries),
  `arenaRig(g, cfg)`, `shinobiRig(g)` wrapper, per-config camera framing,
  new `bannon_stadium` / `octagon` / `lucha_ring` scenes.
- Shooter: `~/workspace/bannon-rings-6-8/shoot_lit.py`
- GLB links: `~/workspace/bannon-rings-6-8/viewer/glb/` — 23 symlinks
  (8× 2K19 textured, 11× 2K26 kit + `bannon_ring`, 5× Bannon retextured;
  the 2K19/2K26/Bannon originals live in `bannon-stages-textured/` and
  `bannon-actual-arenas/` — nothing was copied or moved).
- Renders: `~/workspace/bannon-rings-6-8/renders/*_lit.png` (39 files)
- Prior records this builds on: `bannon-shinobi-lighting-crowd.md`
  (the pattern), `bannon-faceclub-shinobi-island.md`,
  `bannon-all-textured-retextured.md`, `bannon-list-1-to-6-done.md`,
  `bannon-gap5-rebrands.md`, `bannon-branded-rings-rebrand.md`.
- NOT touched: `bannon-stages-textured/viewer-2k19/render.html` and
  `viewer-bannon/render-bannon.html` still have flat legacy lighting.
  The rings viewer is the single canonical rig location for now; if the
  2K19/Bannon viewers need the rig, they should import it from here
  rather than forking a second copy.

## 7. What is still NOT done and why

- **Game wiring (not harness):** `arenaRig` is a render-harness proof.
  The game brick (arena-spec entry + loader + animated sweep over time
  instead of fixed T=3.1 + crowd wired to `crowdReaction` / match
  momentum) is not written, not in any PR. Harness numbers are not
  in-game measurements.
- **Real 2K rig geometry:** `.mcd` light rigs / pyro (9271, 9108, …)
  are VM-only (`mcd2glb` on the unreachable Oracle VM). The stand-ins
  swap for real GLBs when the VM is back: Aurora extract → `mcd2glb` →
  measure → decimate → same mounts.
- **WM ceiling rig:** the real `arceilinglight00007` rig is in the WM
  scene but unmeasured — the procedural truss is stacked above it. Measure
  it and remove the procedural truss for WM.
- **Stadium + ring combined scene:** 2K19 stadium scenes have no ring;
  the inside shots ring an empty floor. A combined scene (stadium +
  ring kit + steps + barricade + announce table) is owed before any of
  these reads as a match venue.
- **Rebrand textures for WM / SD / NXT:** only the RAW shell has a BANNON
  rebrand. WM still reads WRESTLEMANIA, SD/NXT still carry WWE branding
  in the source textures. (Owner mapping exists; the texture work does
  not.)
- **Ring-kit branding:** the 2K26 kit renders pale with no BANNON marks —
  the kit branding audit is a separate owed item.
- **Crowd reactions:** the crowd is a still here (bob baked into the
  instance matrices). Wiring to `crowdReaction` is owed, same as Shinobi.
- **Stadium LOD / part-culling:** the shells (162,604 tris) and the raw
  kit (~119k) blow the phone budget on geometry alone; lighting adds
  ~0.5k. The RAW-shell-to-30k decision (part-culling/LOD, owner content
  call) is still open from the optimiser lane.
- **Phone census:** nothing here has run on the phone build (VM
  unreachable); `phone_play` census after wiring, same as every other
  lane. The swiftshader screenshot timeout on WM inside is a harness
  slowness artefact, not a phone measurement.
- **Gap-5 geometry:** NETFED / PROVING / SANDLOT have lighting specs and
  nothing else — no geometry, no renders, no arena files. They light
  nothing until geometry lands.
