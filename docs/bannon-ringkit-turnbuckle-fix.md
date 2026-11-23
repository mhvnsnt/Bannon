# Bannon ring-kit turnbuckle fix — nothing floats anymore

Owner, 2026-11-22: the turnbuckles and turnbuckle pads were still floating —
put everything together just like the 2K26 code, stop doing shit broken.
Done 2026-11-22 ~22:00 ET. Verified by eye on fresh re-renders, all textured.

## What was floating and why

Two separate bugs, both in the *render harness* (`bannon-actual-arenas/render.html`),
not in the live game code. The live `BANNON_RING_2K.html` was already correct
(confirmed again live from the repo at head `eb352e4`, SHA `d76ad1ab…`, below).

### Bug 1 — turnbuckles/covers stacked at one corner, floating in mid-air

`render.html` cloned the turnbuckle/cover GLBs with an explicit corner position
AND a rotation:

```js
a.position.set(-2.903, ROPE_Y[h], 2.902); a.rotation.y = th; kit.add(a);
```

But the GLBs are **authored at one corner already** — the turnbuckle's own
`bone01` sits at `(-2.903, 0, 2.902)`, the cover's `bone49` at `(-2.49, 0, 2.49)`.
Setting `position.x/z` on top of that **double-counts the authored offset**:
rotating `(-2.903, ·, 2.902)` by 0°/90°/180°/270° puts the four clones at
`(-2.903, 2.902)`, `(-2.902, -2.903)`, `(2.903, -2.902)`, `(2.902, 2.903)` —
i.e. all four at radius **5.81 m from the ring centre**, ~2.9 m past the posts.
Measured in the old render: the 12 covers sat as a diagonal stack of 3 in
mid-air at ~`(0, 5.8)` / `(-5.8, 0)`, and one pad sat loose **on the mat in the
middle of the ring** (the 180° clone). The ring corners had bare posts — no pads
at all.

### Bug 2 — everything in the kit group sat 1.067 m too low

The same clones were added to `kitGroup`, which sits at `y = -MAT_TOP`
(`-1.067 m`, so the authored mat top lands at world y = 0). So even a
correctly-placed turnbuckle would have landed at world `ROPE_Y − 1.067` —
the bottom rope's pads at −0.607 m, sunk inside the apron. In the live code
turnbuckles/ropes live in `ropeGroup` at y = 0; the render harness put them
in the wrong group.

### Bug 3 (same file) — the white floor

The harness's grey fallback repainted *every* untextured mesh light grey
(`0xbfc4cc`), including the 2K26 floor mattress whose real authored colour is
near-black `[0.09, 0.09, 0.1]`. That's why the old renders showed a white
floor. Fixed in the same pass — see below.

### Bug 4 — built rings: 1 pad per post instead of 3

`build_rings.py` (six/eight-sided) and `work/djarena_to_glb.py` (Face Club)
each put **one** `0.22 × 0.308 × 0.154` box per post at the **middle rope
height only**, yawed `atan2(x, z)`. So the top and bottom ropes passed through
bare air at every post, and on diagonal corners the pad's thin axis faced
45° off the ropes. Same class of bug as the kit: pads not touching what
they should touch.

Face Club bonus: its steel steps were also inverted (nearest step was the
0.30 m bottom tread, farthest the 0.90 m top tread — same inversion the
six-sided steps had before their fix). Fixed to tall-end-toward-ring.

## The 2K26 placement (measured from the real files, metres, 1:1)

| Part | 2K26 placement |
|---|---|
| Mat | 5.959 × 5.959 m, top 1.067 m above arena floor |
| Posts | ±2.943 m, top 1.398 m above mat |
| Ropes | 0.46 / 0.91 / 1.37 m above mat (WWE 18"/36"/54"), span 4.992 m, Ø 0.032 m |
| Turnbuckle pad | 0.427 × 0.09 × 0.427 m plate, **3 per post = 12 total**, one at each rope height, centred on the post |
| Turnbuckle cover | 0.249 × 0.231 × 0.253 m box, **3 per post = 12 total**, one at each rope height, centred on the post |
| Apron | 5.774–5.862 × 1.092 m, on the mat edge |
| Groups | `kitGroup` y = −1.067 (static kit: mat, floor, mattress, tron, posts, barricade, aprons); `ropeGroup` y = 0 (ropes + turnbuckles + covers) |

The rule, exactly like the live code: **the GLB already knows its corner —
set only `position.y` (rope height) and `rotation.y`, and let the authored
offset + rotation do the corner placement.** A turnbuckle/cover clone must
never get an explicit `position.x/z`.

Live repo proof (`tools/ring/BANNON_RING_2K.html`, head `eb352e4`):

```js
function buildTurnbuckles(){
  for (var h = 0; h < 3; h++) for (var k = 0; k < 4; k++){
    var th = k * (Math.PI / 2);
    var tb = cloneSkinned(cache['turnbuckle']);
    tb.position.y = ROPE_Y[h]; tb.rotation.y = th;
    ropeGroup.add(tb);
    var tc = cloneSkinned(cache['turnbuckle_cover']);
    tc.position.y = ROPE_Y[h]; tc.rotation.y = th;
    ropeGroup.add(tc);
  }
}
```

## What was fixed

### 1. `bannon-actual-arenas/render.html` (render harness only — no game change)

- Added `ropeGroup` at y = 0; turnbuckles, covers and ropes now go in it,
  mirroring `BANNON_RING_2K.html` line for line (only `position.y` +
  `rotation.y` on tb/tc; ropes unchanged in form, moved to `ropeGroup`).
  Comment in the file now states the rule so the bug can't come back.
- Grey fallback now applies **only** to meshes with no texture AND a default
  white material (the 2K19 shells). Authored non-white colours — e.g. the
  2K26 floor mattress `[0.09, 0.09, 0.1]` — are left alone, so the floor
  renders dark like 2K, not white/grey.

### 2. `bannon-rings-6-8/build_rings.py`

- Pads: 3 square plates per post (`0.427 × 0.09 × 0.427`) at all 3 rope
  heights, centred on the post — post passes through the plate, rope ends
  terminate inside it. Square, so yaw can't mis-face it (yaw removed).
- Covers: new `turnbuckle_covers` mesh, 3 boxes per post
  (`0.249 × 0.231 × 0.253`) at the same heights, also centred on the post.
- Rebuilt all 5 GLBs, copied into `viewer/glb/` (the viewer serves copies,
  not the `glb/` originals — the old copies there were stale).

### 3. `bannon-rings-6-8/work/djarena_to_glb.py` (Face Club)

- Same 3-plate + 3-cover fix at Face Club rope heights
  (1.36 / 0.88 / 0.40 m above mat, mat 1.05 m).
- Steps un-inverted: `[(0.5, 0.90), (0.7, 0.60), (0.9, 0.30)]` — nearest
  step is now the top tread, tall end toward the ring.
- Rebuilt `faceclub_ring.glb` (+ `faceclub_arena.glb` rebuilt unchanged).

### 4. Bannon's own ring — already correct, no change

`bannon_ring.glb` was checked, not rebuilt: 3 pads/post at 0.65/1.11/1.57 m,
inset 0.10 m from the posts. It never had this bug.

### 5. No repo change

The live game code needed **no** fix — `BANNON_RING_2K.html` on main was
already exactly like 2K26. No branch, no PR, no CHECKPOINT for this one:
the fixes are all in workspace render/build scripts and rebuilt workspace
GLBs. (The rebuilt six/eight/Face Club GLBs are workspace artefacts; they
reach the repo through the normal rings wiring path when that lands.)

## Verification

### Numeric (before re-rendering)

Parsed the rebuilt GLBs' vertex data:

| GLB | Pads per height band | Pads vs posts | Ropes y-range |
|---|---|---|---|
| `sixsided_bannon.glb` | 216 verts at each of 0.508/0.965/1.422 m (18 plates) | pads ±2.96 vs posts ±2.82 → plate wraps post by 0.14 m each side | 1.510–2.452 (expect 1.524–2.438 ± rope r 0.016) ✓ |
| `eightsided_ring.glb` | 288 verts at each height (24 plates) | ±4.79 vs ±4.65 ✓ | 1.561–2.503 ✓ |
| `eightsided_cage.glb` | 288 verts at each height (24 plates) | ±4.79 vs ±4.65 ✓ | — (fence, no ropes) |
| `faceclub_ring.glb` | 216 verts at each of 0.40/0.88/1.36 m | ±4.25 vs ±4.12 ✓ | 1.436–2.424 ✓ |

Covers: same vertex counts as pads at every height band (216/288). Tri
counts: hex 864 → **1,224**; octagon ring 1,140 → **1,620**; cage 660 →
**1,140**; Face Club 864 → **1,224**.

### By eye (fresh re-renders, 2026-11-22 ~21:52 ET, 1280×720, textured)

Shot with `bannon-actual-arenas/shoot_cdp.mjs` (CDP driver — the old
`shoot.py` needs Playwright, which isn't installed in this VM's Python;
the CDP driver uses the cached Chromium 1255 and waits for the page's
READY title, same as shoot.py did).

- **2K26 ring kit, wide** — [ringkit_wide_fixed.png](sandbox://workspace/bannon-actual-arenas/renders/ringkit_wide_fixed.png):
  floor is dark like 2K now (no white floor), ring sits on the mat, posts at
  all 4 corners, ropes run corner to corner, **no floating covers, no loose
  pad on the mat**.
- **2K26 ring kit, close** — [ringkit_close_fixed.png](sandbox://workspace/bannon-actual-arenas/renders/ringkit_close_fixed.png):
  turnbuckle covers sit on the posts at the rope junctions, ropes terminate
  into them, red ropes, textured mat. Nothing floats.
- **Six-sided AAA, wide + close** — [sixsided_aaa_wide_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/sixsided_aaa_wide_fixed.png),
  [sixsided_aaa_close_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/sixsided_aaa_close_fixed.png):
  6 posts × 3 yellow pads (plate + cover), ropes through every pad.
  Close-up shows the post passing through the plate + cover, rope through
  the middle of the stack.
- **Six-sided IMPACT / BANNON, wide** — [sixsided_impact_wide_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/sixsided_impact_wide_fixed.png),
  [sixsided_bannon_wide_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/sixsided_bannon_wide_fixed.png):
  same geometry, 3 pads per post, nothing floating.
- **Eight-sided ring, wide + close** — [eightsided_ring_wide_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/eightsided_ring_wide_fixed.png),
  [eightsided_ring_close_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/eightsided_ring_close_fixed.png):
  8 posts × 3 pads, ropes through pads.
- **Eight-sided cage, wide + close** — [eightsided_cage_wide_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/eightsided_cage_wide_fixed.png),
  [eightsided_cage_close_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/eightsided_cage_close_fixed.png):
  8 posts × 3 pads inside the fence, fence attached to posts.
- **Face Club ring, wide + close** — [faceclub_ring_wide_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/faceclub_ring_wide_fixed.png),
  [faceclub_ring_close_fixed.png](sandbox://workspace/bannon-rings-6-8/renders/faceclub_ring_close_fixed.png):
  real Def Jam mat texture, 6 posts × 3 red pads, ropes through pads.

Before-renders (the floating versions) are kept alongside as
`ringkit_wide.png` / `ringkit_close.png` / `sixsided_*` / `eightsided_*` /
`faceclub_*` in the same folders — the `_fixed` files are the new proof.

## Files touched

- `~/workspace/bannon-actual-arenas/render.html` — ropeGroup + turnbuckle
  placement + grey-fallback fix (comments explain the rule).
- `~/workspace/bannon-actual-arenas/shoot_cdp.mjs` — CDP screenshot driver
  (new; replaces Playwright shoot.py in this VM).
- `~/workspace/bannon-rings-6-8/build_rings.py` — 3 pads + 3 covers/post.
- `~/workspace/bannon-rings-6-8/work/djarena_to_glb.py` — same fix + steps
  un-inverted.
- `~/workspace/bannon-rings-6-8/glb/*.glb` + `viewer/glb/*.glb` — rebuilt.
- `~/workspace/bannon-actual-arenas/renders/*_fixed.png` (2) and
  `~/workspace/bannon-rings-6-8/renders/*_fixed.png` (10) — proof renders.

## Open / not done here

- The titantron in the kit render shows its raw 2K LED-bulb texture (dark
  with coloured dots) — that's the real 2K texture; the live game remaps it
  to Bannon branding canvas, the render harness doesn't. Not a float, not
  part of this fix.
- The rebuilt six/eight/Face Club GLBs still need to reach the repo through
  the rings wiring path (separate task).
