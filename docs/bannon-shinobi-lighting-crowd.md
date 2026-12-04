# Shinobi Island — lighting + crowd

Owner brief, 2026-11-22, replying to the Shinobi Island reskin renders: that goes so hard.
Now get a whole bunch of lighting, get the 2K crowd / the best version of whatever
we can get from 2K files without slowing gameplay down too much — all the lights,
all the lighting, all the different shit, so it has cool lighting going on in there.
Keep it dark, black + digital green, holographic/digital — that looks real nice.
Follow-ups: (a) keep it dark but add ambient occlusion / ambient lighting — soft
fill, bounce, contact shadows, glow — so the dark isn't flat, it has depth and
atmosphere; not bright, not washing it out. (b) Add lasers + moving lights —
2K light rigs / moving heads, pyro, LED, light beams that move around — futuristic,
like the books describe Level 99 / Shinobi Island, AR cloud city, holographic/digital.

Status: **DONE, verified by eye.** Five lit renders below. The rig lives in the
render harness as `shinobiRig()` in `bannon-rings-6-8/viewer/render.html`
(it is a harness proof, not yet a game brick — wiring is §7).

## 1. The renders (verified by eye, 2026-11-22)

All in `bannon-rings-6-8/renders/`. Note: the harness screenshots come out
**1280×520**, not 1280×720 (headless-Chrome window quirk) — the scene itself is
full-res, the capture is just shorter. Do not claim 1280×720 for these files.

| View | File | What it shows |
|---|---|---|
| Arena inside | `shinobi_arena_inside_lit.png` (228,992 B) | The money shot: SHINOBI 99 / LEVEL 99 tron with the pixel-shuriken face, lasers fanning out, crowd with phones, glowing mat, dark club with depth. |
| Arena wide | `shinobi_arena_wide_lit.png` (319,005 B) | Whole venue: centrepiece pyramid, LED-strip walls, banners, lasers, crowd ring, HUD panels floating left. One laser sweeps across the frame — intentional, it's a laser. |
| Ring wide | `shinobi_ring_wide_lit.png` (145,870 B) | Six-sided ring, glowing SHINOBI 99 mat, neon ropes, 3 pads/post, crowd ring with phones, HUD rectangles, pyro cones, truss overhead. |
| Ring close | `shinobi_ring_close_lit.png` (332,583 B) | Clean close-up: mat, ropes, turnbuckles, crowd phones, pyro glow, soft beam haze, thin laser lines. No band, no grey, nothing floating. |
| Arena close | `shinobi_arena_close_lit.png` (426,426 B) | Dramatic centrepiece close-up: pyramid face, SHINOBI 99 / LEVEL 99 banners, lasers, crowd phones. Ring is at the bottom edge — the camera sits above the pyramid (see §5). |

Eye-check verdict on all five: dark black + `#39ff14` digital green, holographic,
nothing grey, nothing floating, turnbuckles on posts, ropes at the right heights,
crowd on the floor, truss overhead. The dark has depth now (walls, banners, crowd
and mat are all readable without anything being washed out).

## 2. What the rig is (`shinobiRig`, fixed show time T=3.1)

### Ambient / ambient occlusion — the dark isn't flat
- Green hemisphere light (sky `#2a5a2a`, ground `#111111`, 1.05) + faint dark-green
  ambient (`#0a1a0a`, 0.9) — soft fill, never flat black, never a wash.
- `FogExp2` 0.004 — haze depth (was 0.010: it killed the far walls).
- One shadow-casting spot only (1024 map, `#d8ffd0`, 90, from (4,13,4)) — ring
  meshes cast, floor/mat receive. Real contact shadows, one shadow map.
- Gradient AO discs (cheap contact shadows, no screen-space pass): 15 m disc
  under the whole ring + 6 post discs + 2 step discs, black radial gradient.
- Glowing hex outline on the floor around the ring (AR / holographic, `#39ff14`,
  opacity 0.55).
- **No SSAO pass, deliberately:** a full-screen AO pass costs ~30–50% frame time
  on a phone. Contact shadows + gradient AO discs + the hemisphere fill do the
  job for ~0 cost. That is the documented trade, not an oversight.

### Light rig — 2K moving heads (procedural stand-ins, see §3)
- Truss at y=10.5 (two 11 m bars, dark metal) + 4 moving-head fixtures at the
  corners, each with a lens disc, a sweeping `SpotLight` (green/cyan alternating,
  60, angle 0.35) and a visible volumetric beam cone (additive, opacity 0.05/0.04,
  base radius 0.55) + a floor light pool (additive circle, opacity 0.28).
- Beam sweep phase T=3.1 (fixed show time for the renders; in the game T advances
  and the heads sweep).

### Lasers
- 8 thin additive beams (green `#39ff14` 0.35 / cyan `#00e5ff` 0.28, radius 0.012)
  fanning **outward** from the truss corners over the crowd to radius 13.5.
- They used to fan inward across the ring and passed ~1 m from the close camera,
  filling the frame as a solid green wall — fixed by routing them outward (§5).

### Pyro
- Green/white spark bursts at the stage corners (2K 9108 spec): additive radial
  sprite (scale 1.8) + small cone (0.45×1.4, opacity 0.22).

### Crowd — 2K-style, cheap
- 600 fans, instanced, **3 draw calls total** (torso / head / phones):
  torso cylinder 6-sided, head sphere, ~10% hold glowing phones.
  ~48 tris/fan ≈ 28.8k tris. Near/far split per `BANNON_CROWD_2K` FIX 3
  (~110 tris/fan was the old target; this crowd is cheaper — torso+head only,
  no arms, phones on ~10%).
- Two low green point lights at crowd level so fans read as shapes with a green
  rim, not a black void (no shadows, cheap).
- Fans sit in an annulus r 7–15.5 around the ring at floor level (nightclub, not
  a tiered bowl), with a small random bob.

### AR HUD panels — the books' AR overlay
- 24 floating panels (0.8×0.4, canvas texture: dark green, neon border + bars)
  over the crowd — HUD stats / buffs / XP / cheat codes, per the books.
- Far side only (azimuth 2.5–5.1 rad), radius 11–16, height 3.0–4.6, billboarded
  to the camera. **Not rendered in the close view at all** (§5 — that is the
  fix for the streak bug).

## 3. 2K sources — what is real, what is a stand-in

Real 2K material cited in the rig (from the hidden-assets catalogue):
light rigs `9271` / `9289` / `9250` / `9282` (searchlight) / `9251`, pyro `9108`
(+ `6009` / `6070` / `6050`), LED textures `LED_Bulb_01` / `LED_Bake_Proxy`,
crowd per `BANNON_CROWD_2K` FIX 3. The arena/stage textures underneath are the
real reskin (2K26 Diamond_Plate, stadium chairs, SHINOBI branding).

**Stand-ins, labelled as such — do not present as real 2K geometry:**
the truss, moving-head fixtures, beam cones, lasers, pyro cones and crowd bodies
are procedural, built to the 2K prop specs. The real `.mcd` rigs
(`9271_Light_Rig` etc.) are **not converted** — they exist only inside
`bakedfile01` on the (currently unreachable) Oracle VM, and `mcd2glb` is a
VM-only step. When the VM is back, the conversion is: Aurora extract → `mcd2glb`
→ measure → decimate → swap the stand-ins for the real GLBs, same mounts.
No geometry was invented and then claimed as a 2K file.

## 4. Performance — without slowing gameplay

Phone/PWA budget context: the game is at 617k tris vs a ~150k target.
This rig adds, measured in the harness:

| Piece | Cost |
|---|---|
| Arena scene total (lit) | ~8,307 tris |
| Ring scene total (lit) | ~1,764–1,812 tris (1,764 in close view — HUD panels off) |
| Crowd (600 fans) | ~28.8k tris, 3 draw calls |
| Lights | 1 shadow-casting spot + 4 moving-head spots (no shadows) + 2 crowd point lights + hemisphere + ambient |
| Shadow maps | 1 × 1024 |
| Extra draw calls | truss 4 + heads 4 + lenses 4 + cones 4 + pools 4 + lasers 8 + pyro 4 + HUD 24 (wide/inside only) + hex/AO ~10 ≈ 66, all tiny |

Rules the rig follows: instancing for the crowd (never 600 draw calls),
additive translucent geometry for beams/lasers instead of real volumetrics,
one shadow map, no SSAO, no per-fan animation (bob is baked into the instance
matrix at build time for the still; the game animates via `crowdReaction`).
A fresh `phone_play` census on the real build is still owed before any of
these numbers are claimed as measured in-game (the harness numbers are the
GLB + rig only).

## 5. Bugs found and fixed in this session

### (a) Close renders blank — NaN bounding box (phones InstancedMesh)
- Symptom: `shinobi_ring_close_lit.png` and `shinobi_arena_close_lit.png`
  were blank (3,093 B, solid (5,7,5)) on every attempt, while wide/inside
  rendered fine.
- Root cause, measured: three.js r160 `InstancedMesh.computeBoundingBox()`
  returns **NaN** for the phones mesh even though every instance matrix in the
  array is finite (verified: 0 NaN values in the array). The NaN box poisoned
  the scene `Box3`, so the close camera's `lookAt` Y was NaN and the frame
  rendered nothing. The underlying three.js cause was not isolated.
- Fix: pre-set finite bounding boxes on all three crowd InstancedMeshes
  (known crowd extent: ±16, 0–1.6, ±22) with `frustumCulled=false`, which
  skips the broken computation; plus a guard in the camera code so a NaN box
  can never blank the frame again (`lookY` falls back to a finite value).
- Verified: all five renders now produce non-blank frames.

### (b) The "laser wall" — a bright green diagonal band across the close view
- Symptom: a wide, bright green diagonal band from bottom-centre to top-right
  in every close render, unchanged by dimming the beam cones (0.10→0.05) or
  the lasers (0.5→0.35) or by re-routing the lasers outward.
- Investigation (measured, not guessed): pixel traces showed the band is a
  **thin line in the file (~10–50 px)** that the image viewer blooms into a
  wide band; bisection by hiding sections proved it is a **HUD panel** —
  hiding all HUD panels removes it, hiding the AO discs does not, hiding the
  beam cones does not, zeroing lasers/pools does not. Hiding half the panels
  does not remove it (≥2 panels sit on nearly the same sightline). The panel
  sits near the close camera's frustum edge, where its projection explodes
  and it renders as a streak. (Two red herrings along the way: an early laser
  fan really did pass ~1 m from the close camera — fixed by routing lasers
  outward — and a stale Chrome debug profile swallowed console logs, which
  voided several mid-session diagnostics; the final bisection used
  cache-busted URLs and a fresh profile.)
- Fix (layered, all in `render.html`):
  1. Lasers fan outward from the truss corners over the crowd (was: inward
     across the ring/camera).
  2. Beam cones: base radius 1.1→0.55, opacity 0.10→0.05 / 0.08→0.04.
  3. HUD panels: radius 8–14→11–16, height 2.2–3.8→3.0–4.6, far side only
     (azimuth 2.5–5.1 rad — all default cameras sit at az ~0.65).
  4. HUD panels billboard to the camera at render time (they are screen-space
     AR in the books). **The billboard signature is 256×128 (HUD canvas only)
     — the 256×256 AO discs must NOT be billboarded; they lie flat as contact
     shadows.** (An earlier too-broad signature matched the AO discs too.)
  5. **Decisive fix: HUD panels are not rendered in the close view at all**
     (`if(view!=='close')` around the HUD block). Close-ups are about the
     ring; the panels are arena dressing for wide/inside views. Pixel trace
     confirms the diagonal is gone from both close renders; the wide/inside
     renders keep the panels as small floating rectangles, which is how they
     are supposed to read.
- Also fixed in the same pass: the arena-close camera used to sit **inside**
  the centrepiece pyramid (dist 7, target (0,1.2,0)); it now sits above it
  (dist 11, el 0.5, target (0,2.5,0)). The shot is now a dramatic pyramid
  close-up; the ring is at the bottom edge.

### (c) Infra notes from this session
- The port-8903 staging server (a sibling lane's `python3 -m http.server`)
  died mid-session (`ERR_CONNECTION_REFUSED`); restarted from
  `bannon-rings-6-8/viewer/` on 8903 — it is running now. If renders fail
  with connection-refused again, restart it before debugging the scene.
- `/tmp` is a 512 MB tmpfs and hit 100% full during this session (other lanes'
  files: `weap-tex-full` 145 MB, dotnet 76 MB, etc.). I freed only my own
  Chrome profiles / scratch (~50 MB) and left other lanes' files alone.
  Do not extract `.cak`s or stage big files in `/tmp` (known rule — it
  filled twice before in the arenas lane).

## 6. What is still NOT done

- **Wiring (game, not harness):** `shinobiRig` is a render-harness proof. The
  game brick (`BANNON_SHINOBI_RIG` / arena-spec entry + loader + the same
  close-view HUD rule + animated sweep over time instead of fixed T) is not
  written, not in any PR. The rig's numbers above are harness-measured.
- **Real 2K rig geometry:** `.mcd` light rigs / pyro (VM-only, §3).
- **Crowd reactions:** the crowd is a still here (bob baked in). Wiring it to
  `crowdReaction` / match momentum is owed.
- **Arena-close framing:** the shot is pyramid-led; if the owner wants the
  ring in the arena-close frame, pull the camera back / lower the target.
- **Live check:** nothing here has run on the phone build (VM unreachable);
  `phone_play` census after wiring.

## 7. Files

- Record: `~/workspace/bannon-shinobi-lighting-crowd.md` (this file)
- Harness: `~/workspace/bannon-rings-6-8/viewer/render.html` — `shinobiRig()`
  (ambient/AO §, light rig, lasers, pyro, crowd, HUD), camera guards, close-view
  HUD gate, arena-close camera branch.
- Renders: `~/workspace/bannon-rings-6-8/renders/shinobi_arena_inside_lit.png`,
  `shinobi_arena_wide_lit.png`, `shinobi_ring_wide_lit.png`,
  `shinobi_ring_close_lit.png`, `shinobi_arena_close_lit.png`
  (1280×520 PNGs, see §1 note on size).
- Prior record (the reskin this builds on):
  `~/workspace/bannon-faceclub-shinobi-island.md`
