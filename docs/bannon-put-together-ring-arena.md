# Bannon ring/arena assembly audit — put together like WWE 2K26

Owner, 2026-11-22: what else about the game needs to be fully put together just
like the WWE 2K26 code? (Same class of bug as the turnbuckle float: harness
double-counted GLB offset, clones in the wrong group.)

Date: 2026-11-22 · Method: GitHub read tools on `mhvnsnt/Bannon` at main head
`eb352e4` + open PRs, plus fresh AABB/bone measurements of the workspace 2K26
GLBs (`bannon-actual-arenas/glb/2k26_*.glb`) and the main-copy brick
(`bannon-actual-arenas/BANNON_RING_2K.html`, SHA `d76ad1ab`, = main).
New checker: `~/workspace/bannon-put-together-ring-arena-check.py` — 16 pass,
2 fail (the 2 fails are new bugs G1/G2 below, fixed by draft patch).

## Headline

The 2K26 ring kit itself is put together correctly in the live brick — posts,
ropes, turnbuckles, aprons, tron and barricade (modern) all follow the same
rule the turnbuckle fix established (GLB already knows its corner/offset;
clone gets rotation only, or position only where the GLB is centred). **The
breaks are everywhere around the kit**: main still has NO steps at all in the
2K brick (the PR #369 fix lives only on `muse/web-upgrade`, unmerged); the
barricade variant picker offers two flat strips as if they were full rings;
the UE builder's whole ring is a different, wrong ring (wrong mat, wrong
posts, wrong ropes, square barricade, wrong tron, wrong stage axis); the
crowd sits inside the barricade; the announce table exists nowhere in the
web 2K path; six/eight-sided + Face Club are unwired workspace GLBs; and
there is no assembly self-check on main at all.

## Verdict table

| # | Area | On main (`eb352e4`) | 2K26 does | Status |
|---|---|---|---|---|
| G1 | Barricade variants `full_a`/`full_b` | Picker offers them as full barricade rings | One closed LED ring, 48,448 tris | **BROKEN — new bug, draft patch here** |
| G2 | Barricade line constants | `6.2 / 8.6 / -8.5` (rounded) | GLB AABB `±6.219 / +8.802 / -8.559` | **WRONG by up to 0.20 m — draft patch here** |
| G3 | Steel steps, web 2K brick | **No steps at all** — zero `stairs` matches in `BANNON_RING_2K.html` | Two stairs, (+3.044, 0, ±3.044) m, yaw 45°/135°, tall end to ring | **NOT ON MAIN** — PR #369 merged to `muse/web-upgrade` only (2026-11-22 19:59 UTC), never merged to main; old live placement was one set at (-1.5, 0, 3.46), unrotated, 4.56 m off |
| G4 | Steel steps, UE builder | Old formula, X -440.3/-410.3/-380.3, Y ±275.3 (20 ft ring, mat 101.6) | PR #369 PropsSet measurement | **NOT UPDATED** — PR #369 touched the web brick only, not `BannonArenaBuilder.cpp` |
| G5 | UE ring geometry (whole ring) | Mat 670.6² cm, top 101.6; posts ±342.9, Ø15.2, 152 above mat; ropes 609.6 long at 50.8/96.5/142.2; pads 20×20×28 bars | Mat 595.9², top 106.7; posts ±294.3, Ø24.6, 139.8 above mat; ropes 499.2 span at 46/91/137; pads 42.7×9×42.7 plates + covers | **WRONG in every dimension** — UE builds a different ring; see §5 draft spec |
| G6 | UE barricade | Square, B = 579.3 cm all sides, rounded corners r=200, height 107, ramp gap on stage side | Rectangle 6.219 × 8.802/-8.559, 45° chamfered corners, height 110.1, **closed ring, no ramp gap** | **WRONG** — front/back 2.8 m too close; shape wrong; gap invented |
| G7 | UE tron + stage | Tron 16.76×7.62 m, bottom 4.00 m above deck (5.22 m above floor); stage axis **-X**; stage front 24.00 m out | GLB tron 19.544×5.954 m, bottom 0.267 m above floor (floor-standing on the stage platform); stage axis **-Z**; tron at z -33 m | **WRONG** — different size, different height, different axis, different distance |
| G8 | Stage axis, web vs UE vs crowd | Web kit tron -Z; UE stage -X; crowd brick stage -Z (`buildArenaStage: stageZ = -(HZ + 8.5)`), bowl rotY -90° | One axis (2K native: tron -Z in GLB frame) | **UNRESOLVED CONFLICT** — same conflict the crowd plan already flagged; every placement that names a side is suspect until one axis is picked and verified in the live frame |
| G9 | Crowd placement | Floor seats from r 5.0 m — **inside** the barricade line (6.2 sides / 8.6 front / 8.5 back) | Fans behind the barricade | **WRONG** — crowd sits between ring and barricade; barricade is behind the front crowd from the broadcast camera. Fix owed per crowd plan §5 step 4; FIX 3 tessellation still unverified in the live brick (5.6 MB HTML unreadable by read tools) |
| G10 | Announce table, web 2K path | **No table at all** in `BANNON_RING_2K.html` (zero `announce` matches) | Props 0006 table + 0007 cover (separate meshes), placement per PropsSet (census NOT done — only the stairs census exists) | **MISSING in web**; UE has only a plain 240×75×76 cm cube (no cover, no monitor, no mesh). Commentary desk GLBs are a separate module (PR #371 landed, #387 open fixing its field names) — desk ≠ table, placement unverified (`probe_desk.cjs` owed) |
| G11 | Six/eight-sided rings | Not in the game on main; GLBs are workspace-only | N/A (not in 2K26 files; mod/other-game sources) | **UNWIRED** — PR #389 open (brick + creator + bridge + UE + deploy lists), GLBs (~1.2 MB) never pushed to the repo (text push can't carry binaries — VM git push owed); hex scale unresolved (×1.75 vs ×1.20 vs ×1.0 true scale, owner/audit settled ×1.0, brick defaults to true 18 ft and does not choose); cage fence 2.40 m GLB vs 1.753 m spec; GLBs bake ONE staircase vs measured two |
| G12 | Face Club / Shinobi Island | Not in the game; workspace GLBs only, still Def Jam branded | Def Jam original (6-sided, 8.083 m corner-to-corner, mat 1.05 m, ropes 1.36/0.88/0.40 m) | **UNWIRED + UNRESKINNED** — Shinobi reskin blocked on a fresh plain-words owner go-ahead (see `bannon-faceclub-shinobi-island.md` §8); registration drafted in PR #389's orbit (`arenas/shinobi_island.json`, `ringShape: SixSided`); Face Club steps: one set, hardcam side (not the 2K26 two-set default) |
| G13 | Assembly self-check | **No harness on main** — `ring_assembly_truth.cjs` (322 checks) and `docs/2K26-RING-ASSEMBLY.md` exist only on the PR #369 / `web-upgrade` line; `search_code` on main returns 0 hits for both | 2K's own assembly data (PropsSets) re-derived on every run | **MISSING** — this is why the steps bug shipped: the old harness checked the brick against itself (304/304 while wrong). The workspace checker in this lane is the stopgap |
| G14 | Branding on real 2K meshes | Fabric aprons keep real WWE textures; turnbuckle covers keep small WWE logo texture (brick header says so, follow-up owed) | Bannon canon, no WWE branding ships | **OPEN, labelled** — not a misassembly, but the kit is not shippable as Bannon-branded until the cover/apron art lands (branding lane: 71/97 images wrong aspect, 243 not yet made) |
| G15 | Barricade break physics | Triggers remapped to the 2K line, but break/tilt ANIMATION plays on the removed procedural geometry — invisible | Barricade breaks/tilts visibly | **OPEN, labelled in the brick** — full 2K barricade break physics belongs to the weapons/physics lane |

## What was verified CORRECT (do not re-fix)

Re-measured from the GLBs in this lane (checker output, all PASS):

- **Mat**: 5.959×5.959 m, top 1.067 m, thickness 0.202 m. `kitGroup` y=-1.067 puts the top at world 0. ✓
- **Posts**: classic post authored at centre (-2.943, +2.943); brick rotates 4 clones, no position — correct. LED post GLB holds all four, added whole. Post top 2.465 m GLB = 1.398 m above mat. ✓
- **Turnbuckles/covers**: `bone01` (-2.903, 0, 2.902), cover `bone02` (-2.49, 0, 2.49) — brick sets only `position.y` + `rotation.y`, 12 each, in `ropeGroup` y=0. The fix doc's rule holds on main. ✓
- **Ropes**: bone chain ±2.496 m exactly = `ROPE_SPAN_HALF`; `_root` is identity (translation 0, rotation identity), so bone posing works; 12 spans, 4 sides × 3 heights. Rope heights 0.46/0.91/1.37 are **derived** from WWE 18/36/54 in, not GLB-measured — the brick says so; do not quote them as measured. ✓ (with that caveat)
- **Aprons**: fabric panel authored centred at origin (x ±2.887), brick places at ±2.97 with rotations — correct, no double-count. LED panel authored at x -3.03 (left side), brick rotates only — correct. (Panels end 5–16 cm short of the posts; that is 2K's own geometry — apron 5.77–5.86 m vs post span 5.886 m — not a Bannon bug.)
- **Tron in the web kit**: added raw at authored z -34.05..-31.90, y 0.267..6.221 — floor-standing, -Z. Correct as a GLB placement; the conflict is with the UE spec, not with the file. ✓
- **Floor**: flat ground at GLB y -0.03 (world -1.097, i.e. fighters at -1.067 float ~3 cm over it — negligible, noted not fixed). `GI_Proxy` is stripped by `dress()` (`/_GI_|^GI_/`). The `Stage` platform mesh (y up to 0.35, z -40.92..-13.0, x ±21.26) is kept — real stage geometry, not a bake proxy.
- **Six/eight/Face Club GLBs** (workspace): 3 pads + 3 covers per post at all 3 rope heights after the turnbuckle fix (hex 864→1,224 tris, octagon 1,140→1,620, cage 660→1,140, Face Club 864→1,224). Steps un-inverted (tall end toward ring). ✓ (geometry; wiring is G11/G12)
- **Crowd FIX 3 / impostors**: no change in this lane — see crowd plan; still unverified/unbuilt.

## G1 — barricade_full_a/b: a flat strip sold as a full ring (NEW, worst after steps)

**Broken:** `tools/ring/BANNON_RING_2K.html` (main) offers `barricadeVariant`
`'modern' | 'full_a' | 'full_b'`, and its header comment claims "each variant
GLB is the FULL barricade ring in one file". False for `full_a`/`full_b`.
Measured in this lane:

| GLB | Tris | AABB |
|---|---|---|
| `barricade_modern_led.glb` | 48,448 (24 meshes) | x ±6.219, z -8.559..+8.802, h 1.101 — a real closed ring |
| `barricade_full_a.glb` | **38** (1 mesh) | x -3.535..+6.048, z -8.482..+8.646 — **one diagonal strip** |
| `barricade_full_b.glb` | **40** (1 mesh) | same strip, same bounds |

Selecting `full_a`/`full_b` (persisted in `localStorage bannon_ring_barricade`,
settable via `setBarricade()`) replaces the barricade ring with a single
diagonal flat strip running corner-to-corner across the arena. Same class of
bug as the turnbuckle double-count: the code trusts a label instead of the
file. The inventory doc already warned these are "a flat strip, NOT a full
barricade" — the brick never got the message.

**2K26 does:** one closed LED barricade ring (`barricade_modern_led`).

**Fix (done here as a draft patch):**
`~/workspace/bannon-put-together-ring-arena-brick.patch` — restricts the
variant to `'modern'` only (localStorage read, `setBarricade()`,
`buildBarricade()`), corrects the header comment, and retires the
`full_a`/`full_b` stems. Re-add them only if they are rebuilt as full rings.
Apply to main (`eb352e4`, SHA `d76ad1ab`); on the `web-upgrade` copy rebase
— do not overwrite PR #369's stairs table. Then re-run the workspace checker
(must go 18/18) + the web-upgrade assembly harness + phone census + renders.

## G2 — barricade line constants are rounded off the visual (NEW)

**Broken:** brick constants `BAR_X_2K = 6.2`, `BAR_Z_FRONT_2K = 8.6`,
`BAR_Z_BACK_2K = -8.5`. Measured GLB AABB: x ±**6.219**, z **-8.559..+8.802**.
The front trigger line sits **0.20 m inside** the visual front barricade;
the back line 0.06 m outside it; sides 0.019 m inside. `remapBarricadeRecords()`
uses these constants, so barricade break/tilt triggers fire off the visual
barricade — worst at the front, where the crowd/camera side is. The corner
remap formula (magic `7.9`) is additionally approximate: a corner record at
(5.5, 7.5) remaps to (5.0, 8.4), but the visual 45° chamfer at the front
corners runs on |x|+|z| ≈ 9.9 (measured from the corner meshes) — 5.0+8.4
= 13.4, i.e. the remapped trigger sits ~3.5 m outside the visual barricade.

**2K26 does:** the GLB's own extent is the line; the corners are 45°
chamfers from (±6.2, ±3.64) to (±3.64, ±8.6), not rounded corners.

**Fix (in the same draft patch):** constants → `6.219 / 8.802 / -8.559`,
with the measurement cited in the comment. Corner-remap formula left as-is
but flagged: it needs a re-derivation against the chamfer line
(|x|+|z| ≈ 9.9 at the corners — the ring is not symmetric front/back, so
front and back chamfers need separate constants) before it can be called exact.

## G3/G4 — steps: fixed on a branch, absent/wrong everywhere else

**Broken:** main's `BANNON_RING_2K.html` contains **zero** `stairs` matches —
the 2K brick places no steps at all. PR #369 ("Ring steps: place both from
the 2K26 PropsSet data", merged 2026-11-22 19:59 UTC into `muse/web-upgrade`,
head `74e4a5fd`) adds a `STAIRS` table (both corners, yaws 45°/135°) and a
`buildStairs()` that clones two rotated instances — but that branch was never
merged to main. PR #369's own diagnosis: the live build (#312) placed **one**
set at hand-derived (-1.5, 0, 3.46), front-centre-left, unrotated — 4.56 m
from the nearest correct corner, count 1 instead of 2. The UE builder
(`BannonArenaBuilder.cpp` `BuildRing()` lines 248–260) still uses the old
formula on main (X -440.3/-410.3/-380.3, Y ±275.3, 20 ft ring, mat 101.6 cm)
— PR #369 never touched it. The three repo placements (UE stage corners /
Blender +X centred / generator +Z 2-tread) still disagree, and the 2K brick
is a fourth state: none.

**2K26 does (measured, PR #369 census of all 88 PropsSets,
`wwe2k26-arena-propsets.json`):** Prop 32 (`0032_silver_stair_low.mcd`);
28/88 sets place TWO stairs at (+304.4, 0, ±304.4) cm; 61/88 place stairs at
all, always on corner slots |x| = |z| = 304.4 cm. Frame map
`pos_ring = (x, -y, -z)/100`, `yaw_ring = -yaw_propset` → Bannon ring space
(+3.044, 0, +3.044) yaw 45° and (+3.044, 0, -3.044) yaw 135°, tall end
toward the ring centre. Owner-confirmed default (two staircases, 3 treads,
stage side, one per corner) matches in count; the corner/yaw mapping is now
a file fact. Note the frame-map trap: a naive copy lands the steps
backwards (tall end out toward the barricade).

**Fix:** merge `muse/web-upgrade` (or at least PR #369) to main — that is
the fix for the web path; do not re-derive it. Separately apply the same
PropsSet table to the UE builder (see §5 draft spec) and to the N-sided
GLBs, which bake ONE staircase on the hardcam side (G11). Then verify
in-game (PR #369: "Not verified in-game yet — the v3 deploy + playtest is
still owed").

## G5 — the UE builder builds a different ring (draft spec, not a patch)

`unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` +
`Private/Arena/BannonArenaBuilder.cpp` `BuildRing()` on main. Every number
differs from the measured 2K26 kit. Old → 2K26:

| Item | UE today | 2K26 measured | Builder location |
|---|---|---|---|
| Mat | 670.6×670.6 cm cube, top 101.6 cm | 595.9×595.9 cm, top 106.7 cm | `MatHeightCm = 101.6f` (def. line 213); `Deck = InsideRopes + 2×ApronWidth` |
| Posts | ±342.9 cm (`Half + Ø/2`), Ø 15.2 cm, 152 cm above mat | ±294.3 cm, section 24.6×24.6 cm, 139.8 cm above mat | `PostDiameterCm = 15.2f`, `PostHeightAboveMatCm = 152.f`; `PX = Half + PostDiameterCm*0.5f` — posts sit outside the rope square by construction; 2K posts sit *inside* the apron edge |
| Ropes | Length `InsideRopesCm` 609.6 cm, heights 50.8/96.5/142.2 cm | Span 499.2 cm (turnbuckle to turnbuckle), heights 46/91/137 cm (derived) | `RopeHeightsCm = {50.8, 96.5, 142.2}`; rope cylinder length `R.InsideRopesCm` — ropes pass *through* the posts instead of terminating inside the pads |
| Pads | 20×20×28 cm vertical bars, yaw 45°, at `C*0.96`; single-pad option 22×22×(Z1-Z0+25) | Plate 42.7×9×42.7 cm + cover 24.9×23.1×25.3 cm, 3 per post at each rope height, centred on the post | `BuildRing()` CornerPad/Turnbuckle blocks — wrong shape *and* wrong count logic (`bSingleCornerPad` has no 2K equivalent) |
| Apron skirts | Panels at Deck/2 = 335.3 cm | Apron faces at ~297 cm (5.77–5.86 m long) | `Skirts[]` — 38 cm too far out |
| Steps | §G4 old formula | PR #369 table | `BuildRing()` lines 248–260; also split the single shared `SteelSteps` part into per-staircase entries (one offset today moves both staircases) |
| Octagon | Cage branch `return`s before steps; fence apothem = `Half` (335.3 cm); `FenceHeightCm` default 0 | Octagon 914.4 cm across, apothem ~422 cm; fence 175.3 cm spec (GLB 240 cm — see G11) | `BuildRing()` Octagon branch |

**Fix (exact VM step, not applied here — UE is uncompiled, UE 5.8 not
installed, and there is no checkout on this VM):** on a machine with a
checkout, change the defaults in `BannonArenaDefinition.h`
(`MatHeightCm` 101.6→106.7, `RopeHeightsCm` → {46, 91, 137},
`PostDiameterCm` 15.2→24.6, `PostHeightAboveMatCm` 152→139.8) and rework
`BuildRing()` so post centres come from the 2K constant (±294.3 cm, not
`Half + Ø/2`), rope length is 499.2 cm, pads are the 42.7 plate + 24.9
cover at each rope height, and the mat/apron use 595.9 cm. Keep the
20/18/16 ft `RING_SIZES` scaling for non-2K rings, but make the 20 ft
default *be* the 2K26 ring. Compile once UE 5.8 is installed; until then
do not claim the UE ring matches 2K26. Note the UE ring and the web 2K
brick will then agree on mat height (106.7) — today they differ by 5.1 cm,
so a fighter's feet, the safety ground and `RING_DROP` all disagree
between the two paths.

## G6 — UE barricade: square, rounded, gapped; 2K is rectangular, chamfered, closed

**Broken:** UE `BuildRingside()` builds a square perimeter at
B = DeckHalf (335.3) + BarricadeDistanceFromRingCm (244) = **579.3 cm** on
all four sides, corner radius 200 cm, height 107 cm, with a ramp gap cut
on the stage side. 2K's barricade is a rectangle: sides ±6.219 m,
front +8.802 m, back -8.559 m, height 1.101 m, **45° chamfered corners**,
and — measured per-mesh in this lane — **closed**: the back edge at
z ≈ -8.55 runs continuously x -3.63..+3.63 with no gap, and the front
edge likewise. The UE front/back barricade sits **2.8 m too close** to
the ring; the sides 0.41 m too close. The ramp gap is invented: in 2K
the ramp crosses the closed barricade line (the stage platform at
z -13..-41 sits behind the back barricade at -8.56 with no opening in
the GLB — how 2K routes the ramp through it is a follow-up measurement,
not a gap to invent).

**Fix:** `BuildRingside()` needs a rectangular barricade (separate
side/front/back distances: 6.219 / 8.802 / 8.559 m from centre, i.e. from
the deck edge 244 cm sides vs ~565 cm front/back — do not reuse one
`BarricadeDistanceFromRingCm`), chamfered corners (diagonal segments,
not radius-200 arcs), height 110.1 cm, no ramp gap. Same VM step as G5.

## G7 — UE tron/stage vs the GLB tron/stage

**Broken:** UE `FBannonTronSlot`: screen 1676×762 cm, bottom 400 cm above
the stage deck → bottom 522 cm above the arena floor, centre ~903 cm;
stage axis **-X**; `DistanceFromRingCm` 2400 (stage front 24 m out).
Measured GLB: titantron 19.544×5.954 m, bottom **0.267 m above the floor**,
top 6.221 m, at z **-34.05..-31.90 m** (stage axis -Z); the floor GLB's
`Stage` platform (top 0.35 m, z -40.92..-13.0) sits under it, and the
tron's bottom is sunk **~8 cm into** that platform (0.267 vs 0.35).
The UE tron is a different object in a different place: 2.8 m narrower,
1.7 m taller, hung 4.95 m higher, 9 m closer, on a different axis.
`BannonArenaDefinition.h` also carries mini-trons (6.00×3.40 m, ±9.00 m
lateral, bottom 2.50 m) and a centre-hung tron (6.40×3.60 m per face,
15.00 m up) — none of which exists in the 2K26 kit GLBs in hand; they are
Bannon spec, not 2K measurements, and should stay labelled as such.

**Fix:** UE `BuildStage()` should place the main tron from the GLB
numbers when the arena is a 2K26 arena (19.544×5.954 m, floor-standing,
stage axis -Z in web frame / -X in UE frame — pick one frame and convert,
do not keep both). The 8 cm tron/platform sink is a real-geometry
question: either the tron's authored base is meant to sit in a stage
socket (2K's own geometry — leave it) or the platform top is wrong —
measure against a second 2K26 arena GLB before adjusting. Same VM step
as G5. The web kit needs no tron change (it places the GLB raw).

## G8 — stage axis: -Z vs -X (unresolved, blocks everything with a side)

The web kit puts the tron/stage at **-Z**. The UE spec puts the stage at
**-X** (entrance -X, hardcam +Y, announce -Y). The crowd brick puts the
stage/ramp at **-Z** and the bowl gap at -X by rotation. The camera-side
crowd wedge was cut on +Z on the -X reading. The steps default
("stage side, one per corner") and the announce-table side (-Y in UE,
-Y in the builder, but +X in the PropsSet frame before the map) all
change meaning with the axis. **Do not re-place anything side-dependent
until one axis is chosen and verified in the live match frame** (not the
harness — the v1.1.0 scale bug proved the harness can pass while the
frame is wrong). Recommended: adopt the GLB frame (-Z stage, matching
the 2K26 kit as shipped) for the web path and convert the UE spec to it,
or record the UE -X frame as canonical and rotate the kit — either way,
one frame, written down in `docs/2K26-SCALE.md` and enforced by the
assembly harness.

## G9 — crowd inside the barricade (still open, from the crowd plan)

Floor seats start at r **5.0 m**; the barricade line is 6.2 m (sides) /
8.6 m front / 8.5 m back. The closest floor fans sit ~2.06 m outside the
posts but **inside** the barricade — the crowd is between the ring and
the barricade, and the far barricade sits behind the far crowd from the
broadcast camera. Chairs (`arena_chair`/`stadium_chair`) ship but are
never placed ("placement belongs to the crowd layout, which is
jsfb-driven" — no jsfb placement exists in the repo). FIX 3
(tessellation ~230→~110 tris/fan, touch→low) cannot be verified in the
live brick with read tools (the 5.6 MB engine HTML is unreturnable and
unindexed). Fix per crowd-plan §5 step 4: move floor seats out to at
least the barricade line, or move the barricade in front of the floor
seats — after G8 is settled, and re-check the far frame. No change made
in this lane.

## G10 — announce table: measured as a prop, missing as an assembly

What 2K26 has (measured): Props `0006_Announcer_Table` (.mcd 534,088 B)
+ `0007_Announcer_Table_Cover` (.mcd 112,928 B, **separate mesh** — the
logo face is the cover, not the table body), plus the '19 and '22 variants
(4400 / 4407+4408+4409 incl. monitor). What Bannon has: (a) web 2K path —
**nothing** (no table, no cover, no monitor in the ring brick or the kit);
(b) UE builder — a plain 240×75×76 cm cube at Y -469.5 cm, X -120/+140 cm
(the `AnnounceTableCover` part exists in the spec but the builder never
places it; the cube's long face is 240×76 = 3.16:1 vs the 1024×256 canvas);
(c) commentary desk module — Cole/Graves GLB seats, PR #371 landed, PR
#387 open fixing the seat field-name mismatch (`key/url/label/height`
vs `bannon_key/model_url/working_label/height_m`), live probe owed.
Nobody has run the PropsSet census for props 6/7 (only the stairs census
exists), and the .mcd meshes themselves are still inside bakedfile01 —
no measured 2K26 table size exists yet; 240×75×76 cm is a Bannon slot
default, not a measurement. **Fix (VM step):** extract
`Props/0006_Announcer_Table/0006_Announcer_Table.mcd` +
`Props/0007_Announcer_Table_Cover/0007_Announcer_Table_Cover.mcd`
(+ 4407–4409) from bakedfile01 with Aurora CAK Foundry, convert with
`tools/mcd2glb/mcd.py`, measure with `tools/scale/measure_glb.py`, grep
`wwe2k26-arena-propsets.json` for Prop 6/7 placements per arena, then
place table + cover + monitor as separate meshes in the web brick (from
the PropsSet table, like steps) and in the UE builder (cover as its own
piece, not a cube face).

## G11 — six/eight-sided rings: geometry done, assembly not started

PR #389 (open, base `muse/web-upgrade`) wires the five workspace GLBs:
new `BANNON_RING_NSIDED.html` brick (18 hex / 24 oct rope chains),
creator Shape/Size/Variant rows, bridge `ringVariantId`, UE N-gon
`BuildRing` branch, deploy lists, `lucha_six_sided.json` +
`octagon_roped.json`, octagon mat 91.4→106.7 cm. Still open inside it:
(1) the 7 GLBs (~1.2 MB) were never pushed to the repo — the brick 404s
on deploy until a VM git push lands them in
`assets/reference/modhunt/glb/rings/`; (2) hex scale unresolved —
×1.75 (31.5 ft, contains the 7×5 m rect) vs ×1.20 (DJV) vs ×1.0 true
scale (owner + code audit settled ×1.0, shrink the gameplay rect to
the hex bbox 5.486×4.752 m; the brick defaults to true 18 ft and does
not choose); (3) cage fence 2.40 m in the GLB vs 1.753 m spec — rebuild
the GLB or re-spec the arena, don't ship both numbers; (4) GLBs bake
ONE staircase on the hardcam side vs the measured 2K26 two-set default
— needs a second cloned/mirrored `steel_steps` instance (wiring plan
§4.4) or a two-set rebuild; (5) no in-browser test, no `tsc`, no UE
compile, no live-match camera check; (6) LUCHA six-sided is the only
owner-confirmed assignment — RISING six-sided + IRONDOJO eight-sided
in the 17-brand artifact are builder choices, and the artifact's
'owner-confirmed canon' footer overstates the lineup. TNA Impact PS2
ring geometry is still blocked on the PHM vertex decode (WAD/TIM done,
PHM not — see `bannon-rings-6-8/TNA_EXTRACTION.md`); the ChucketCharls64
six-sided mod is paywalled ($5/mo Patreon, not bought — owner call).

## G12 — Face Club / Shinobi Island: geometry done, reskin + wiring blocked

`faceclub_arena.glb` is real Def Jam geometry (7,719 tris, from
`model.arena` via the recomp); `faceclub_ring.glb` is a faithful
procedural rebuild from `arena.json` (8.083 m corner-to-corner, mat
1.05 m — 1.7 cm off the 2K26 1.067 m, usable as-is — ropes 1.36/0.88/
0.40 m above mat, NOT the 2K 0.46/0.91/1.37). Textured versions exist
with the real Def Jam SOUTH mat logo. What is missing: (1) the Shinobi
99 / Level 99 reskin (new `shinobi_island_arena.glb` +
`shinobi_island_ring.glb`, neon green `#39ff14` on near-black, SHINOBI
branding images — 4 of 20 surfaces done, 16 in the 243-image resume)
is **blocked on a fresh plain-words owner go-ahead** to run the reskin
script; (2) registration (`arenas/shinobi_island.json`, creator picker,
UE SixSided branch, deploy lists) is drafted but not landed — it rides
with PR #389's wiring; (3) Face Club steps are one set, hardcam side —
same two-set fix as G11; (4) barricade/tron/announce table are "2K26
kit" by reference in the plan but no placement exists for a hex ring
(barricade at the hex apothem, not the square 6.2 m line — the square
line would cut across the hex corners); (5) camera preset scale
(hex ×0.744) is arithmetic, unverified in a live match. Do not ship
the Def Jam SOUTH logo on any Bannon surface.

## G13 — no assembly self-check on main

The old harness checked the brick against itself and passed 304/304
while the steps were 4.56 m off. The 322-check harness
(`tools/harness/ring_assembly_truth.cjs`, §13 re-deriving the standard
pair from the decoded PropsSets on every run) and
`docs/2K26-RING-ASSEMBLY.md` / `docs/2K26-RING-AUDIT.md` exist only on
the PR #369 / `web-upgrade` line. **Fix:** merge that harness to main
with PR #369, and extend it with the checks in this lane's workspace
checker (`bannon-put-together-ring-arena-check.py`): GLB AABB vs brick
constants (mat, posts, ropes, barricade, tron), `full_a`/`full_b`
strip detection, turnbuckle clone rule (only `position.y` +
`rotation.y`), and a stairs-table-vs-PropsSets re-derivation. The
checker is written to run from the workspace GLBs with no repo clone;
port it to `tools/harness/` when the harness lands.

## G14/G15 — labelled opens, no action in this lane

- G14: fabric aprons + turnbuckle covers keep real WWE textures (brick
  header admits it; Bannon cover art is a branding-lane follow-up).
  71/97 branding images are the wrong aspect; 243 surfaces unmade.
- G15: barricade break/tilt animation plays on removed procedural
  geometry (invisible); full 2K barricade break physics is a
  weapons/physics-lane follow-up. The trigger remap is approximate
  (G2 corner note).

## What was fixed / produced in this lane

1. **Checker** — `~/workspace/bannon-put-together-ring-arena-check.py`:
   re-measures mat, posts, rope bones, turnbuckle bones, barricade,
   tron, floor, aprons from the workspace GLBs and checks the brick's
   constants/rules against them. Result on main's brick: **16 pass,
   2 fail** (G1, G2). Run it after any ring-brick change.
2. **Draft patch** — `~/workspace/bannon-put-together-ring-arena-brick.patch`:
   retires the `full_a`/`full_b` barricade variants and corrects the
   BAR constants to the measured GLB extent (6.219 / 8.802 / -8.559).
   Applies to main (`eb352e4`); rebase on `web-upgrade`, don't overwrite
   PR #369's stairs table.
3. **No repo change** — same as the turnbuckle lane: the fixes that
   exist here are a workspace checker + a draft patch. Nothing was
   pushed, no PR opened, no branch created. The two live-code fixes
   (patch application, PR #369 merge) need a VM with a checkout + the
   owner's merge call (Mars reviews before merge, per PR #389).

## Ordered next steps (VM / owner-gated)

1. **Apply the draft patch** (G1/G2) to main, re-run the workspace
   checker (18/18) + web-upgrade harness + phone census + barricade
   renders. Small, safe, first.
2. **Merge `muse/web-upgrade` (PR #369 at minimum) to main** — puts
   steps, the assembly docs and the 322-check harness on main. Then
   verify steps in-game (v3 deploy + playtest, still owed).
3. **Settle the stage axis (G8)** in one written decision, then re-place
   everything side-dependent against it (steps, announce table, crowd
   wedge, barricade gap question).
4. **UE ring rework (G5–G7)** per the §5 draft spec, on a checkout with
   UE 5.8; compile; screenshot. Until then, do not present the UE ring
   as 2K26-accurate.
5. **Announce-table measurement (G10)** — the §6 VM step above
   (.mcd extract → `mcd2glb` → `measure_glb.py` → PropsSet census for
   props 6/7), then place table + cover + monitor in the web brick.
6. **Crowd re-placement (G9)** after G8; fresh phone census to settle
   FIX 3.
7. **PR #389 + GLB push (G11/G12)** — VM git push of the 7 GLBs, hex
   scale call (×1.0 per owner/audit), cage fence 2.40 vs 1.753 call,
   second staircase, then Shinobi reskin go-ahead + registration.

## Sources

- `mhvnsnt/Bannon` main `eb352e4`: `tools/ring/BANNON_RING_2K.html`
  (SHA `d76ad1ab`), `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h`
  (SHA `3457c782`), `Private/Arena/BannonArenaBuilder.cpp`
  (22,882 bytes, `BuildRing`/`BuildRingside`/`BuildStage`/`BuildRamp`)
- PR #369 (closed, merged to `muse/web-upgrade` 2026-11-22 19:59 UTC,
  head `74e4a5fd`) — steps diagnosis + fix; PR #389 (open) — N-sided
  wiring; PR #387 (open) — commentary desk field fix; PR #371 — desk landed
- Workspace: `bannon-actual-arenas/glb/2k26_*.glb` AABBs + node
  transforms measured in this lane; `bannon-ringkit-turnbuckle-fix.md`;
  `bannon-branding-measurements.md` (§1/§3/§6); `bannon-steps-placement.md`;
  `bannon-crowd-plan.md` (§5); `bannon-2k26-announce-table/announce-table-measurements.md`;
  `bannon-rings-6-8/INVENTORY.md`, `ADAPTED.md`, `wiring/WIRING_PLAN.md`;
  `bannon-faceclub-shinobi-island.md`; `bannon-HANDOFF-2K26-100-percent.md`
- Not verifiable with read tools in this lane: the live 5.6 MB engine
  HTMLs (`BANNON_v150.html` — `get_file_contents` refuses, code search
  does not index them), so FIX 3, the live crowd, and the live steps
  state on main are cited from PR/doc records, not re-proved here.
