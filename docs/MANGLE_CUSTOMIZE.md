# Jack Slade / Mangle customize — lane notes

Workdir: `~/workspace/bannon-mangle-customize/`
Branch: `muse/mangle-customize` vs `muse/web-upgrade` (no merges)
Reference art: `~/workspace/bannon-mangle-concepts/` (Mars's own Meta AI art)

## What the base already had (real 2K parts, no work needed)

The wave 3a No Way Out base (`cactus_jack_nowayout.glb`) already carries:
- Red/black flannel VEST (sleeveless — the jacket mesh is a vest, not a shirt)
- Black WANTED DEAD OR ALIVE tee (real 2K poster graphic with Foley's face)
- Wild curly hair, grey beard, white wristbands

So the classic's top half and the alternate's vest SHAPE are real 2K parts.
Only the colours/prints/pants/boots/bands needed changing.

## Attires built (Cactus form — base in hand)

### 1. Cactus classic — `cactus_jack_classic.glb` (8,290,408 B)
From the nowayout base, retextured:
- Tights: black CACTUS pants -> ripped blue jeans (denim recolour + weave +
  fading + torn knee/thigh rips with frayed threads). CACTUS print removed.
- Shoes: leopard boots -> brown work boots (leopard softened into grain).
- Wristbands: white -> black leather.
- Kept: flannel vest, WANTED DEAD tee, hair, beard.

Known deviation: the art shows a LONG-SLEEVE flannel shirt; the real 2K part
is a sleeveless vest. Vest version shipped (real part beats imitation);
a long-sleeve flannel part is on the parts-hunt list as a future swap.

### 2. Cactus alternate — `cactus_jack_alternate.glb` (8,303,040 B)
From the nowayout base, retextured:
- Jacket: flannel -> black studded leather vest (high-pass leather: the
  plaid squares are removed, seams/buttons/stitching kept; stud rows on the
  back panel, both front panels, collar and shoulders; diagonal chest
  zipper; leather creases).
- Tops: WANTED poster -> THE ICON MANGLE skull tee, cropped tight from
  Mars's own art (tee strip only, no vest; narrowed to 78% so the text
  reads through the vest opening; darkened to match the base tee).
- Tights: black CACTUS pants -> black chained/strapped pants (4 hanging
  chains, buckle straps across the thighs, knee pads). CACTUS print removed.
- Shoes: leopard boots -> black boots + barbed-wire coils on the LEFT boot
  (4 wraps with barb ticks; the wire panel was verified on the render).
- Wristbands: white -> black spiked wristbands (painted metal spikes).

## Attires BLOCKED on bases (not started — no base model in hand)

### 3. Mangle (Mankind) — base = 2K26 stock charId 246
### 4. Guy Hate (Dude Love) — base = 2K26 stock charId 247
Stock audit PR #234 confirmed all four Foley personas in stock (Mick Foley
144, Cactus Jack 245, Mankind 246, Dude Love 247). BUT none of the 43 STOCK
.mcds are in any catalog we hold — they live in the missing CAKs (full bf02
+ Tier 4) inside the FitGirl bins. The FitGirl unpack lane is pulling those
out streaming, missing CAKs first. When the 246/247 .mcds land and convert,
this lane's Mangle + Guy Hate builds start from them (same retexture method).

## Parts hunt (child lane — real parts, pre-made first)

Finds so far in `parts/` (inventory doc pending from the child):
- Barbed wire: 3 GLBs (coil + strands from 1designtool, fence from Grab3D)
- Chain from Jeff Hardy's model (`chain_jeff_hardy.glb`) — NOTE: it is a
  ball-chain NECKLACE with a Hardy pendant (wrong type for hip chains);
  link chains need building per BUILD_SPECS.md (torus links on catenaries)
- Sunglasses from Bret Hart + Viscera (real 2K parts — for Guy Hate;
  Viscera's complete set is visually very close to the concept art)
- Mask from Abyss (fallback — for Mangle, until the Mankind base lands)
- Cactus wristband + nowayout jacket extracted as reference parts
- `vest_lita.glb` is REJECTED as a vest: it is a pink fuzzy crop top, not a
  vest (visually verified by the parts hunt). Do not use it as a vest part.
- Spiked wristbands: NO spiked wrist mesh exists in any of the 77 GLBs
  scanned — spikes are built per BUILD_SPECS.md (16 cone spikes/wrist).
- Torn suit (Mangle): not found as a part; build spec written (alpha tears
  + fray strips). Should come with the Mankind base if possible.
- 2K26's own barbed-wire bat (`Props/4118_Barbed_Wire_Bat`) is in the
  bakedfile01 catalog but no .mcd is in hand — FitGirl unpack lane.
Full inventory: `parts/PARTS_INVENTORY.md`; build specs: `parts/BUILD_SPECS.md`.

Note: the Cactus attires shipped with PAINTED barbed wire / chains / spikes
(texture work, verified on the renders). The 3D barbed-wire parts are for the
Mangle build (wire wrapping the arm/body in 3D) and as an upgrade path for
the Cactus alternate's boot wire.

## Method

- `customize.py` — PIL/numpy retexturing + GLB rebuild (image swap only;
  geometry, skeleton, weights untouched). The original texture is the
  shading template (percentile-normalized luminance remap) so seams,
  pockets and wrinkles survive; details are painted in the existing UV
  layout. Custom graphics come from Mars's own concept art.
- `render_mangle.py` — front + back Cycles renders (768x1024, 32 samples).
- `pose_bake.py` — posed proofs via NUMPY skinning (the skin_pose_test.py
  math, frame-correct: S3 rest-is-identity 0.000 mm). Naive Blender
  pose-mode rotation DISLOCATES these rigs (Y-down frame artifact: floating
  wristbands, separated shoulders — verified on the v4 posed render), so
  poses are baked into static render-only GLBs. Poses are LIMBS ONLY:
  rotating J_Spine1/J_Hips separates the face mesh from the beard/hair
  meshes (verified: the "stance" pose produced a floating second head).
  Baked posed GLBs are NOT shipped in the PR — renders only.

## Bugs fixed along the way (for the next lane)

1. GLB rebuild dropped the `"buffer"` key from bufferViews — Blender refused
   to parse the file. Fix: `dict(bv)` copy, update offset/length only.
2. `lum_remap` min/max normalization let outlier bright pixels (buttons)
   crush the range to black. Fix: percentile (p2/p98) normalization + mid
   -tone hues (the hue is MULTIPLIED by luminance, so a dark hue = black).
3. `lum_remap` on the vest kept the plaid: fixed with a small-radius (r=3)
   high-pass — keeps stitching/seams, drops the ~60px plaid squares.
4. CACTUS text removal: the nowayout text sits at x 223-276 / 740-783, wider
   than the first inpaint boxes. Fix: mask-based removal (luminance > 80).
5. pose_bake read JOINTS_0/WEIGHTS_0 as uint8 (auto-rig assumption). mcd2glb
   writes JOINTS_0 as UNSIGNED_SHORT and WEIGHTS_0 as FLOAT. Fix: read the
   real componentType (S3 went from 4409.907 mm to 0.000 mm).
6. The nowayout shoes texture is LEOPARD print on both GLBs (not brown or
   black boots) — both variants retexture the boots.
7. The jacket mesh is a sleeveless VEST (confirmed on the render), which is
   why the alternate needs no sleeve-cutting.
8. Tee text through the vest opening: the opening shows only the center
   ~25% of the chest, and the v7 art crop itself truncated the text's right
   side (x=630). Fix (v8): decouple — skull stays large (55%), text is
   re-painted at 22% width from a full-width crop (x 455-695). v8 STILL
   read as fragments ("HE ICO"/"ANGLE") because the opening is a thin slit
   at the top where the text sat. Fix (v9): text at 35%, moved DOWN so its
   bottom touches the skull's top (crop-relative 51%), where the opening is
   wide — pasted through its own luminance mask (letters opaque, tee-black
   background transparent) so it can stay bright (x0.85) without a grey
   rectangle. v9 STILL showed a "HE ICO" remnant above the new text: the
   text's true top in the art is y ~490, not 530, so the erase band
   (17.5%-51%) missed the top of "THE ICON" and the text crop cut it off.
   Fix (v10): measured the text's true extent (red-pixel scan + zoomed
   crop — y 490-605, x 395-610, but x < 430 is vest panel with bright studs
   the luminance mask can't reject, so the crop starts at 430 and the T
   loses its leftmost bar tip). Erase band 7%-51%, text 30% wide, shifted
   3% right (the opening is slightly left of the region center — v9's M
   was hidden behind the left panel). v10 read "THE ICC"/"MANGI" — the
   right letters hid behind the right panel: the opening at the text's
   height spans only ~25% of the region, centered. Fix (v11): 22%,
   centered, pasted at full brightness (x1.0) so the small letters stay
   legible. The skull carries the design; the text reads in full above it.
11. PIPING THROUGH GREP HID A CRASH: `python3 customize.py 2>&1 | grep ...`
    returns grep's exit code, not python's — the v11 NameError (a dropped
    `tlum` line) killed the alternate build silently while the `&&` chain
    kept going and the gate passed on the STALE v10 GLB. Fix: check the
    output file's mtime/size after every build, and run without grep when
    a step must not fail silently.
9. Brown boots v7 still read as leopard (r=4 blur barely touches the
   ~20-40px spots). Fix (v8): high-pass split — blur luminance compressed
   to a narrow band (keeps sole/shading, kills spot contrast) on a mottled
   brown base + lightly-blurred detail at 0.5 gain (laces/seams survive,
   spot outlines soften into grain). Verified on the v8 render: plain brown
   work boots, faint mottling reads as worn leather.
10. The ~10:57 daemon restart killed the v6 render batch mid-frame (classic
    front, sample 25/32) — the Blender was dead, only orphaned xvfb-run
    wrappers remained. Fix: render_mangle.py now skips views whose PNG
    already exists, so a re-launch resumes instead of redoing.

## Gates

- `gate_mangle.py` (A0 + A1 + A5/A6 + A2-UV + parity vs the base + per-image
  audit): **ALL PASS** on both customized GLBs (v6, v7 and v8 builds).
- Gitleaks: 51 `generic-api-key` hits, ALL in the pre-existing base HTML
  (already on `muse/web-upgrade`), 0 in this lane's additions — no new
  secrets. (The "Gitleaks clean" line from earlier in the lane was written
  before the scan; the scan result above is the accurate record.)
- Renders look-checked side-by-side vs the concept art (see `renders/`).

## Files

- `base/` — wave 3a base GLBs (default + nowayout)
- `customized/` — `cactus_jack_classic.glb`, `cactus_jack_alternate.glb`
  (+ `_posed.glb` baked render-only files — NOT for the PR)
- `customized/textures/` — the painted textures (for inspection)
- `renders/base/` — before renders (front/back/posed per base GLB)
- `renders/customized/` — after renders (front/back per attire + posed)
- `parts/` — parts-hunt finds (child lane)
- `customize.py`, `render_mangle.py`, `pose_bake.py`, `verify_gate.py`
