# Wiring six-sided and eight-sided rings into Bannon — plan + draft patch

Research + patch draft, 2026-11-22. Repo: `mhvnsnt/Bannon` (private),
branch `muse/web-upgrade`, head `eb352e4`. Read-only GitHub access.
**Nothing was pushed.** All files below live in
`~/workspace/bannon-rings-6-8/wiring/` (code/text only).

## 0. TL;DR

- The Unreal side is **already shaped for this**: `EBannonRingShape` is
  `{ FourSided, SixSided, Octagon, None }`, `FBannonRingSlot` already has
  `FenceHeightCm`, the bridge (`arena_spec_bridge.ts`) already handles
  `ringShape` + octagon, and `RING_SIZES` already has an `octagon` row.
  What is missing is (a) a **creator picker** — `ArenaCustomizer.tsx`
  has no ring-size/shape control at all, and nothing in the creator ever
  sets the bridge's `ringSizeId`/`ringShape` fields; (b) a **web loader**
  for the GLBs; (c) a **UE builder path for SixSided** — `BuildRing`
  builds a square mat + 4-corner posts for it (wrong) and the octagon
  branch returns before the steel steps; (d) the **deploy lists** — the
  rings dir is in neither.
- The new GLBs are **single-file rings** (mat + skirt + posts + ropes /
  fence + pads + steps in one GLB), not a kit of parts like the 2K26
  ring. So the web wiring is a **ring-swap brick** (`BANNON_RING_NSIDED`,
  modelled on `BANNON_RING_2K.html`), not a kit-swap: it replaces only
  the ring and keeps the procedural stage / barricades / floor.
- The rope-chain format for N-sided rings **already exists and works**:
  the procedural hex brick (`tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html`)
  builds 18 chains with `run:'h'` and wraps `coupleRopes` / `_ropeEdge` /
  `ropeHit` / `updateRopes` with N-gon nearest-edge math. The draft brick
  reuses that format and generalises it from 6 to N sides.
- **Two things must be fixed in the GLBs before shipping** (both are
  baked in, the loader cannot work around them): the steel steps ascend
  **away** from the ring (inverted), and the GLBs carry **no UVs**, so no
  canvas mat/apron art can be applied.
- **One owner decision blocks the hexagon**: at true 18 ft the hexagon
  does **not** contain the 7×5 m gameplay rect. See §7.1.

## 1. What was verified in the repo

| File | Finding |
|---|---|
| `tools/ring/BANNON_RING_2K.html` (SHA `9b3d3712…`) | Live 2K26 kit: `GLB_DIR = 'assets/reference/wwe2k26/glb/arena/'`, mat top 1.067 m, posts ±2.943 m, ropes 0.46/0.91/1.37 m (derived from WWE 18"/36"/54"), rope span ±2.496 m, barricade x ±6.219 m / z +8.802/−8.559 m, apron plane 3.03 m, steps at (+3.044, ±3.044) yaw 45°/135°. Two groups off `arenaGroup`: `kitGroup` at y=−1.067, `ropeGroup` at y=0. Rope meshes renamed `rope_2k_*` so the `^rope` trimesh skip excludes them. Procedural parts are REMOVED, never hidden (`BPHYS.buildRingModel` ignores visibility). `BPHYS.rebuildRing()` after attach; `ZONE_Y.FLOOR` −1.067 / `RING_DROP` 1.067 in 2K mode, −0.85 / 0.25 in procedural. Barricade triggers remapped to the 2K line; break animation stays invisible (honest gap). Modes `2k`/`procedural`, localStorage `bannon_ring_mode`. Appended byte-identical to `BANNON_v150.html` + `BANNON_v150.src.html` by `tools/ring/apply_brick.py` (insert before `</html>`, 0 deletions). |
| `assets/reference/modhunt/glb/rings/build_sixsided_ring.py` (SHA `6f445e4f…`) | Original hex builder: 18 ft corner-to-corner, 2.7432 m/side, mat 1.016 m, apron 0.3048 m, ropes 0.508/0.965/1.422 m (20/38/56 in), 6 posts Ø 0.152 m × 1.52 m, pads 0.22 m. Flat-top: corners at 0/60/…°, flat sides at ±Z. Meshes: `mat, skirt, posts, ropes, turnbuckle_pads, steel_steps`. No UVs (POSITION/NORMAL/INDICES only). Steps bug inherited by the new GLBs — see §7.2. |
| `unreal/Content/Data/Arenas/modhunt_six_sided_ring.json` | Existing hex precedent: `ring.shape SixSided`, `insideRopesCm` 548.64, `matHeightCm` 101.6, `ropeHeightsCm` [50.8, 96.5, 142.2], `promotionKey` BANNON, `props[]` → `assets/reference/modhunt/glb/rings/sixsided_ring.glb` at origin, scale 1, `bPhysics: true`. `ropeColorBySide` uses the four side keys (Stage/Hardcam/Announce/Crowd) — the two extra hex faces reuse Crowd styling. |
| `unreal/Content/Data/Arenas/octagon.json` | Existing octagon precedent: `shape` Octagon, `insideRopesCm` 914.4, `apronWidthCm` 0, `matHeightCm` 91.4, `ropeHeightsCm` [], `ropeType` Fence, `fenceHeightCm` 175.3, `promotionKey` OCTAGON, `props: []` (no GLB wired). |
| `unreal/Content/Data/Arenas/lucha.json` | LUCHA ETERNAL is still `FourSided`, 609.6 cm, 20 ft — the owner-confirmed six-sided switch (§7.3) is **not** in the file yet. |
| `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` | `EBannonRingShape { FourSided, SixSided, Octagon, None }`; `EBannonRopeType { TapedRope, SteelCable, BarbedWire, Fence, None }`; `FBannonRingSlot` has `Shape`, `InsideRopesCm`, `MatHeightCm`, `RopeHeightsCm`, `RopeColorBySide/Tier`, `PostDiameterCm`, `PostHeightAboveMatCm`, `TurnbucklePads`, `bSingleCornerPad`, `Mat`, `Aprons` (4 side keys), `LedApron`, `SteelSteps`, `FenceHeightCm`. `Validate()` allows octagons to 914.4 cm, roped rings 426.7–609.6 cm (14–20 ft). `GetRingHalfExtentCm()` = `InsideRopesCm/2` — correct for hex/octagon too, since `InsideRopesCm` is corner-to-corner there. |
| `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp` — `BuildRing` | **SixSided has no branch**: it falls through to the square mat (Deck×Deck cube), 4 apron skirts, 4 corner posts, 4×N ropes. **Octagon has a cage branch** (8 fence panels on the circumscribed octagon, posts at vertices) but it `return`s before the steel-steps block, so the octagon never gets steps. `BuildRingside` builds a square barricade at `B = DeckHalf + BarricadeDistanceFromRingCm` and announce tables from `DeckHalf` — both already shape-driven via `InsideRopesCm`. `BuildRamp` ends the ramp at `DeckHalf + GapToApronCm`. |
| `src/data/arena_parts_2k.ts` | `RING_SIZES`: 20ft (609.6/101.6), 18ft (548.6/**91.4**), 16ft (487.7/76.2), octagon (914.4/**91.4**, fence 175.3). Note the 18ft row's mat is 91.4 cm while the hex uses 101.6 cm — they are different rings; the patch adds a separate `18ft-hex` row rather than editing the 18ft row. The octagon row's 91.4 cm disagrees with the new octagon GLB's 106.7 cm — the patch corrects it to 106.7 (2K26 scale). |
| `src/data/arena_spec_bridge.ts` | `ArenaSuite2KFields` already defines `ringSizeId` / `ringShape` / `ropeType` / `fenceHeightCm` handling; `ARENA_LIMITS` ring 426.7–609.6 cm, octagon exempt to 914.4. **But nothing ever sets those fields**: a repo-wide search finds `ringSizeId` only in this file. The bridge defaults to `20ft` / `FourSided`. `fenceHeightCm` was emitted for every octagon including roped ones — the patch keys it off `ropeType === 'Fence'`. |
| `src/components/ArenaCustomizer.tsx` | **No ring-type picker exists.** The Ring & Mat tab offers only: Ring Model (`glb` | `procedural`), Real rope physics toggle, mat texture/colour, single rope colour, apron design/colour/logo, LED post colours as a **4-tuple** `[NE, SE, NW, SW]`, and a Ring Parts slot list. `ArenaSettings` has no `ringShape`/`ringSizeId`/`ringVariantId`. The intended UI already exists as a spec: `docs/arenas/ARENA_SUITE_UI_FLOW.md` §1.7 (Size row 20/18/16/Octagon/None; Shape row FourSided/SixSided/Octagon/None; ropes type + diameter + 4×3 colour grid; posts; pads; mat; per-side aprons; steel steps; fence height for octagon only). |
| `tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html` | Working **procedural** hex implementation (presets `FACE_CLUB_6`, `SIXSIDED_BANNON`, `ringSides: 6`, `RING_SPECS` djv/tna). Key facts: `TNA_SCALE = 1.75` and `DJV_SCALE = 1.20` — the hex is scaled up so it **contains** the 7×5 m gameplay rect (see §7.1). Chains are `run:'h'` (18 chains, 9 nodes, `bx/by/bz` rest positions, side midpoint + outward normal + endpoints); "the engine's Verlet solver + Rapier builder read `window.__ringRopes` generically, so hexagonal chains just work". `coupleRopes` / `_ropeEdge` / `ropeHit` / `updateRopes` are wrapped with hex nearest-edge math (`hexNearest`, ported from `vendetta_ring.cpp`); `__ringRX/__ringRZ` are set to the hex bbox. **Caveat**: `swapToHexRing` *hides* the rect ring (`visible = false`) instead of removing it, and never calls `BPHYS.rebuildRing()` for the ring trimesh — the draft brick does both (remove + rebuild). This brick is a lane brick under `tools/`; it is not confirmed live in `BANNON_v150.html`. |
| `tools/hosting/build_deploy_tree.py` | At head `eb352e4`: `WHOLE_DIRS = ["assets/moves/clips", "assets/mocap"]` only. The docstring says `assets/{...reference...}/` is "deliberately NOT deployed (zero runtime references)". **The HANDOFF/CLAUDE.md claim that "all six dirs" were added to `WHOLE_DIRS` is not reflected in the files at this head** — neither the 2K26 kit dir nor any rings dir is listed. The literal-path scanner (`REF_RE`) only ships `assets/...` paths written literally in the HTML; `GLB_DIR + name` loads are invisible to it. |
| `scripts/bundle_apk_assets.cjs` | Same gap: whole-dir list has no `assets/reference/...` entry, and the wired-model scan only looks at `assets/models/*.glb` filenames appearing in the HTML. |
| `unreal/Source/BannonCore/.../BannonDynamicCamera.cpp` | UE camera is spread-driven: camera Y = `-(MaxDistance*1.5 + 500 cm)`, FOV `BaseFOV + MaxDistance*0.01` clamped to 110°. It has no ring-size term — see §5. |
| `tools/harness/arena_catalog_capture.cjs` | Capture cameras are **fixed**: `WIDE = [0, 5.2, 9.5]` lookAt `[0, 2.2, -8]`; `RING = [6.5, 3.2, 6.5]` lookAt `[0, 0.4, 0]`. They are not ring-size-aware — see §5. |

## 2. The GLBs (verified from the files in `~/workspace/bannon-rings-6-8/glb/`)

Parsed back from the GLB JSON chunks; tri counts match the inventory
exactly. All are Y-up, centred at origin, mat top at `matTop`.

| File | Sides | Meshes | Tris | Bytes | Corner-to-corner | Rope R / apothem | Outer R / apothem | Mat top |
|---|---|---|---|---|---|---|---|---|
| `sixsided_aaa.glb` | 6 | mat, skirt, posts, ropes, turnbuckle_pads, steel_steps | 864 | 77,384 | 5.486 m (18 ft) | 2.743 / 2.376 | 3.095 / 2.681 | 1.016 |
| `sixsided_impact.glb` | 6 | same 6 | 864 | 77,436 | 5.486 m (18 ft) | 2.743 / 2.376 | 3.095 / 2.681 | 1.016 |
| `sixsided_bannon.glb` | 6 | same 6 | 864 | 77,404 | 5.486 m (18 ft) | 2.743 / 2.376 | 3.095 / 2.681 | 1.016 |
| `eightsided_ring.glb` | 8 | same 6 | 1,140 | 100,628 | 9.144 m (30 ft) | 4.572 / 4.224 | 4.902 / 4.529 | 1.067 |
| `eightsided_cage.glb` | 8 | mat, skirt, posts, turnbuckle_pads, **cage_fence**, steel_steps | 660 | 60,308 | 9.144 m (30 ft) | 4.572 / 4.224 | 4.902 / 4.529 | 1.067 |

Derived: hex side = circumradius = 2.7432 m; oct side 3.499 m,
`R = side / (2·sin(π/n))`. Rope heights in all roped GLBs are
0.508/0.965/1.422 m above the mat (TNA 20/38/56 in) — **not** the 2K
0.46/0.91/1.37 m (WWE 18/36/54 in); the chains must be built at the
TNA heights or the live ropes will sit up to 5 cm off the GLB ropes.
Cage fence panels are 2.40 m tall in the GLB vs `fenceHeightCm` 175.3
in `octagon.json` — see §7.4.

Also present in `glb/` but **out of scope for this task** (not in the
task list or `INVENTORY.md`): `faceclub_ring.glb` (864 tris, 6 meshes,
bounds X ±4.965 / Z ±4.300 — a larger hexagon, presumably the Def Jam
Face Club conversion) and `faceclub_arena.glb` (7,719 tris, 8 meshes).
Do not wire them until their lane hands them over.

## 3. Where the GLBs belong in the repo (and how they get there)

**Target dir: `assets/reference/modhunt/glb/rings/`** — the established
home of the Bannon-built six-sided ring (`sixsided_ring.glb` +
`build_sixsided_ring.py`), already referenced by
`modhunt_six_sided_ring.json` `props[]`. Rejected alternative:
`assets/reference/wwe2k26/glb/arena/` — that dir is for files extracted
from the 2K26 CAKs; these GLBs are Bannon-built originals.

```
assets/reference/modhunt/glb/rings/sixsided_aaa.glb
assets/reference/modhunt/glb/rings/sixsided_impact.glb
assets/reference/modhunt/glb/rings/sixsided_bannon.glb
assets/reference/modhunt/glb/rings/eightsided_ring.glb
assets/reference/modhunt/glb/rings/eightsided_cage.glb
```

**GLB binaries cannot go through the GitHub text push** (`push_files`
is text-only). Push them with git from the VM, e.g. from a checkout of
`mhvnsnt/Bannon` on branch `muse/web-upgrade`:

```bash
cp ~/workspace/bannon-rings-6-8/glb/{sixsided_aaa,sixsided_impact,sixsided_bannon,eightsided_ring,eightsided_cage}.glb \
   assets/reference/modhunt/glb/rings/
git add assets/reference/modhunt/glb/rings/*.glb
git commit -m "rings: six-sided (AAA/IMPACT/Bannon) + eight-sided (roped/cage) GLBs"
git push origin muse/web-upgrade
```

Total ~0.4 MB — no LFS needed.

## 4. The wiring design

### 4.1 Web loader — new brick `BANNON_RING_NSIDED.html` (draft in `wiring/`)

Modelled on `BANNON_RING_2K.html`: constants → GLB cache/loader →
dress → attach/detach → engine wraps → public API. **Append after
`BANNON_RING_2K.html`** (same `apply_brick.py` pattern: insert before
`</html>`, byte-identical in both engine files, 0 deletions) so its
`buildArena`/`loadRing3D` wraps run last.

- **Variant table** (key → file, sides, side length, mat top, rope
  heights, cage flag, yaw). Full literal paths are kept
  (`RING_DIR + file` as a literal string per variant) so the deploy
  scanner can see them — the `GLB_DIR + name` trap that 404'd the 2K
  kit must not repeat.
- **Exclusive with the 2K kit**: selecting a variant calls
  `BANNON_RING_2K.setEnabled(false)`; clearing it re-enables the kit.
  This brick swaps **only the ring** — the procedural stage / truss /
  barricades / floor stay, because the N-sided GLBs carry no floor,
  barricade, titantron or stage.
- **Placement**: group `y = -matTop` (mat top lands at y=0, the 2K
  brick's `kitGroup` trick), `rotation.y` = yaw (§4.4), XZ scale for
  hex sizing (§4.5).
- **Ropes**: the GLB `ropes` mesh is static, so it is **hidden while
  rope physics is on** (live chains draw through the ropes brick's
  `InstancedMesh`) and shown only when `ROPE_PHYS=false` — the same
  fallback pattern as `BANNON_RING_GLB`. Live chains are built in the
  hex brick's `'h'` format: N sides × 3 tiers (18 chains hex, 24 oct),
  9 nodes per chain, `bx/by/bz` rest positions, side midpoint +
  outward normal + endpoints. The cage variant builds **no** chains.
  The mesh is renamed `rope_n_static` so the `^rope` trimesh skip is
  explicit (it already matched as `ropes`).
- **Collision**: procedural ring **removed, not hidden** before attach;
  `BPHYS.rebuildRing()` runs after attach. `cage_fence` does not match
  `^rope`, so it bakes as a solid wall — intended. Floor state follows
  the **procedural** values (`ZONE_Y.FLOOR` −0.85, `RING_DROP` 0.25)
  because no 2K floor is loaded.
- **Rope catch / rebound**: `coupleRopes`, `Fighter._ropeEdge`,
  `ropeHit`, `updateRopes` are wrapped with N-gon nearest-edge math
  (signed distance to the nearest side, ported from
  `vendetta_ring.cpp` via the hex brick, generalised 6 → N sides).
  Post smash runs against the N corners. Cage: same push, rebound 0,
  no `ropeHit`. Each wrap defers to the function it wrapped whenever
  no variant is active, so square-ring matches are unchanged.
  `__ringRX/__ringRZ` are set to the polygon bbox (hex brick pattern).
- **Persistence**: `localStorage 'bannon_ring_variant'` (+
  `'bannon_ring_scale_ft'` for hex). API:
  `BANNON_RING_NSIDED.setVariant(key|null)`,
  `.setScaleFt(14–20)`, `.status()`, `.VARIANTS`. Kill switch is
  `setVariant(null)`.
- **Hex-preset stand-down**: if a `FACE_CLUB_6`/`SIXSIDED_BANNON`
  preset is up (procedural hex group `BANNON_HEXRING_*` present) and no
  variant was explicitly chosen, the brick stands down — the
  procedural hex brick owns that match. An explicit variant always
  wins and removes the procedural hex group. (`hexActive` is a closure
  variable in that brick and is not readable from outside; the group
  name is the signal.)

### 4.2 Creator — `ArenaCustomizer.tsx` (patch in `wiring/patches/`)

Adds, per `docs/arenas/ARENA_SUITE_UI_FLOW.md` §1.7:

- `ArenaSettings`: `ringShape?: 'FourSided' | 'SixSided' | 'Octagon' | 'None'`,
  `ringSizeId?: string`, `ringVariantId?: string` (defaults `FourSided` /
  `20ft` / `''`).
- Ring & Mat tab, before the rope-physics toggle: a **Size row**
  (20ft / 18ft / 16ft / Octagon 30ft), a **Shape row** (Four-sided /
  Six-sided / Eight-sided / No ring), and a **Ring Look (GLB variant)**
  row that appears only for six/eight-sided rings (Bannon / AAA /
  IMPACT for six; roped / cage for eight). Picking a shape forces its
  size (`SixSided` → `18ft-hex`, `Octagon` → `octagon`/`octagon-rope`).
- Not in this patch (still open): the §1.7 rope-type picker and the
  4×3 rope colour grid — the creator still has a single rope colour,
  which the bridge fans out to all sides/tiers. The bridge derives the
  effective rope type from the variant instead (§4.3).
- Known gap carried forward: `ringPostColors` is a 4-tuple
  `[NE, SE, NW, SW]`; a hexagon has 6 posts, an octagon 8. The patch
  does not change its shape — per-post colours for N-sided rings need
  an N-length array (or cycling) as follow-up; the bridge already
  records the 4-tuple in `legacyWeb.values` only.

### 4.3 Data + bridge — `arena_parts_2k.ts`, `arena_spec_bridge.ts` (patches)

- `RING_SIZES`: new `18ft-hex` row (548.64 / 101.6 / [50.8, 96.5,
  142.2]); `octagon` row `matHeightCm` 91.4 → **106.7** (matches the
  new GLB and the 2K kit scale); new `octagon-rope` row (914.4 /
  106.7 / [50.8, 96.5, 142.2]).
- New `RING_SHAPES` (FourSided / SixSided / Octagon / None) and
  `RING_VARIANTS` tables mapping variant id → shape, size row, GLB
  file.
- Bridge: `ArenaSuite2KFields.ringVariantId` (+ default `''`,
  recorded in `legacyWeb.values`); effective rope type derived from
  the variant (`eight_cage` → `Fence`, `eight_ring` → `TapedRope`)
  because the creator has no rope-type picker yet; `fenceHeightCm`
  emitted only when the effective rope type is `Fence` (a roped
  octagon previously got a phantom 175.3 cm fence).

### 4.4 Steps re-anchoring

- **Web GLBs**: one staircase is baked into each GLB on side 0
  (midpoint at 30° hex / 22.5° oct from +X toward +Z). The brick yaws
  the whole group so the steps land on the **stage side (−Z,
  titantron side)**: **−120° for hex** (a hexagon symmetry — flat
  sides stay facing ±Z) and **−112.5° for oct** (which also rotates the
  octagon 22.5° so its flat sides face the axes, matching the UE
  octagon orientation). Verified in the stub test: after yaw, a side
  normal is exactly (0, 0, −1).
- **Deviation from the square default, recorded**: the owner-confirmed
  2K default is **two** staircases, 3 treads each, stage side, one per
  corner. The N-sided GLBs bake **one** centred set. One centred set
  on the stage flat side is the natural N-gon equivalent; making it
  two would need a second `steel_steps` instance cloned + mirrored in
  the loader (the mesh is separate in the GLB, so this is doable as
  follow-up) — owner call.
- **UE**: the patch adds two 3-tread sets on the two flat sides
  flanking the stage corner (−X), tall end toward the ring — the
  two-set default, kept for the UE path.
- **Steps bug — must fix first** (§7.2): the baked steps ascend away
  from the ring in all five GLBs.

### 4.5 Scaling 14–20 ft

- Hex only; octagon stays 30 ft. The brick applies `group.scale.set(s, 1, s)`
  with `s = targetFt / 18` (14 ft → 0.778, 20 ft → 1.111). Y is never
  scaled, so mat/rope heights stay true. Side effects, recorded:
  post diameter scales by s (±11% max) and the rope chains are rebuilt
  from the scaled corners. The UE spec instead changes
  `InsideRopesCm` with fixed heights — the two agree to within the
  post-diameter note. Alternative (cleaner, more work): rebuild one
  GLB per size from `build_rings.py` (it is parameterised by side
  length) and load the exact file.
- `Validate()` (UE) and `validateArenaSpec` (bridge) already accept
  14–20 ft for roped rings; the octagon is exempt to 914.4 cm.

### 4.6 Collision rebake

- Web: remove procedural ring → attach GLB group → `BPHYS.rebuildRing()`.
  The `^rope` skip already covers the GLB `ropes` mesh; the brick
  renames it `rope_n_static` to make the skip explicit. `mat`,
  `skirt`, `posts`, `turnbuckle_pads` bake as solid trimesh; the mat
  prism's top cap is the floor fighters stand on. `cage_fence` bakes
  as a solid wall. Rope chains: 18 (hex) / 24 (oct) × 9 nodes, each
  7 dynamic + 2 fixed Rapier bodies in the existing builder — 162 /
  216 bodies vs 108 for the square ring; watch the physics budget.
  The rebound law for the square ring lives in
  `native/include/bannon_arena.h` and in `coupleRopes` (rectangle
  bounds); the N-gon path replaces it with the nearest-edge wraps —
  the Rapier-chain side already reads `__ringRopes` generically.
- UE: `BuildProps` already places `props[]` GLBs; the patch adds the
  N-gon `BuildRing` path (§4.7). UE collision for the GLB prop mesh
  itself is not set by this patch — the imported mesh needs collision
  enabled at import (follow-up for the UE lane).

### 4.7 Unreal — `BannonArenaBuilder.cpp` (patch)

- New N-gon branch at the top of `BuildRing`, before the square mat:
  for `SixSided`, or `Octagon` with `RopeType != Fence`: N corner
  posts, N sides × tiers of ropes (cylinder laid with
  `FRotator(90, yaw, 0)`), N×3 turnbuckle pads (or one long pad per
  corner), one apron skirt panel per side, two 3-tread step sets on
  the stage-side flat sides. Apron/rope colours map each side to its
  nearest cardinal side key (Stage −X / Crowd +X / Hardcam +Y /
  Announce −Y) — the four-key maps cannot address 6/8 sides directly.
- The mat in this branch is a **circular cylinder placeholder**
  (BasicShapes has no prism); the true N-gon mat comes from the ring
  GLB in `props[]`. This matches the file's existing placeholder
  approach and is marked as such in the code.
- The caged-octagon branch now also builds steel steps (it previously
  returned before the steps block, so the octagon never got steps).

### 4.8 Arena JSONs (drafts in `wiring/arenas/`)

- `lucha_six_sided.json` — LUCHA ETERNAL on the six-sided ring:
  `shape` SixSided, 548.64 cm, mat 101.6, ropes [50.8, 96.5, 142.2],
  `props[]` → `sixsided_bannon.glb` (yaw −120). Uses the Bannon GLB
  as the stand-in until the LUCHA rebrand is baked (§7.3). Derived
  from `lucha.json`; `lucha.json` itself is **not** changed by this
  patch (owner to approve the switch).
- `octagon_roped.json` — roped eight-sided ring: `shape` Octagon,
  914.4 cm, `ropeType` TapedRope, ropes [50.8, 96.5, 142.2],
  `fenceHeightCm` 0, `props[]` → `eightsided_ring.glb` (yaw −112.5).
- `octagon-json.patch` — adds `props[]` → `eightsided_cage.glb`
  (yaw −112.5) to the existing `octagon.json` (the cage is OCTAGON's
  book house form).
- Brand assignment for the roped octagon (RISING vs IRONDOJO) is an
  open owner decision (§7.3); the draft keeps the OCTAGON promotion.

### 4.9 Deploy rule (both lists — patch in `wiring/patches/deploy.patch`)

Add `assets/reference/modhunt/glb/rings` to **both**:

- `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` (and the
  docstring's "reference/ is deliberately NOT deployed" line is
  corrected for this dir), and
- `scripts/bundle_apk_assets.cjs` whole-dir list.

This is the CLAUDE.md rule that the 2K kit already tripped over:
runtime-built paths (`RING_DIR + file`) are invisible to the literal
scanner, so the dir must be listed or the GLBs 404 on the VM/APK
while every local harness (which serves the repo) passes. The brick
also keeps full literal paths per variant as belt-and-braces.
**Pre-existing gap, flagged not fixed here**: the 2K26 kit dir
`assets/reference/wwe2k26/glb/arena/` is in **neither** list at head
`eb352e4`, despite HANDOFF.md saying the six dirs were added — verify
that claim against the files before trusting it; the N-sided patch
must not depend on the 2K kit being present (it doesn't — it turns
the kit off).

## 5. Camera framing

- **Live match camera: not verified, no change drafted.** It lives in
  `BANNON_v150.html` (7,965,830 bytes) — too large for the read tool
  and not indexed by code search, so the framing code could not be
  read from this subagent. That is the single biggest verification
  gap; a browser-capable agent needs to read the camera update in
  the engine file before the framing numbers below are trusted live.
- What is known:
  - Capture presets (`tools/harness/arena_catalog_capture.cjs`) are
    fixed: `WIDE [0, 5.2, 9.5] → [0, 2.2, -8]`, `RING [6.5, 3.2, 6.5]
    → [0, 0.4, 0]`. The UE camera (`BannonDynamicCamera`) is
    spread-driven with no ring-size term. The creator preview cameras
    (wide / ring / top, `ARENA_SUITE_UI_FLOW.md` §1) are not
    ring-size-aware either.
  - Bounding radii (half-diagonal for the square, circumradius for
    the N-gons): 2K square **4.162 m**, hex (true 18 ft) **3.095 m**,
    hex ×1.75 **5.417 m**, octagon **4.902 m**.
  - Rule of thumb for the fixed presets: scale camera distance by
    `boundingRadius / 4.162` (distance from the ring centre, same
    lookAt). That gives: octagon `RING ≈ [7.7, 3.8, 7.7]` (×1.178);
    hex true-scale `RING ≈ [4.8, 2.4, 4.8]` (×0.744 — it would
    otherwise sit small in frame); hex ×1.75 `RING ≈ [8.5, 4.2, 8.5]`
    (×1.301). `WIDE` (17.8 m away) already frames the octagon; the
    binding constraint is the `RING` close-up and the live match cam.
  - UE `BannonDynamicCamera`: add a ring-radius floor so the camera
    does not sit 5 m back (its empty-spread offset) when both
    fighters are near the centre of a 9.14 m octagon — e.g. effective
    spread `= max(MaxDistance, ringCornerToCorner * 0.5)`. Drafted
    as a recommendation only; the function itself is 30 lines and
    the change is one term, but it was not patched here because the
    live camera is the web one, not this UE one.

## 6. Files delivered (in `~/workspace/bannon-rings-6-8/wiring/`)

| File | What it is | Verification |
|---|---|---|
| `BANNON_RING_NSIDED.html` | Draft web brick (new file, ~34 KB). Append after `BANNON_RING_2K.html`. | `node --check` clean on the extracted script. Stub-harness run (no browser): `setVariant('six_bannon')` attaches at y=−1.016, yaw −120°, 18 chains, poly apothem 2.376, barricade B 5.488 m, `rebuildRing` called; `setScaleFt(14)` → scale 0.778, apothem 1.848; `eight_cage` → 0 chains, apothem 4.224; `setVariant(null)` detaches. |
| `WIRING_PLAN.md` | This file. | — |
| `patches/deploy.patch` | `WHOLE_DIRS` + APK whole-dir list: add `assets/reference/modhunt/glb/rings`. | Dry-run OK; applied in sandbox; `py_compile` clean; `node --check` clean. |
| `patches/arena-customizer.patch` | Size + Shape + Variant rows in the Ring & Mat tab; `ringShape`/`ringSizeId`/`ringVariantId` on `ArenaSettings` + defaults. | Dry-run OK; applied in sandbox; braces/parens balanced. **Not type-checked** (no `tsc` in this environment). |
| `patches/arena_parts_2k.patch` | `18ft-hex` + `octagon-rope` size rows; octagon mat 91.4 → 106.7; `RING_SHAPES` + `RING_VARIANTS` tables. | Dry-run OK; applied in sandbox. |
| `patches/arena_spec_bridge.patch` | `ringVariantId` field/default/legacy value; variant-implied rope type; fence only for caged octagon. | Dry-run OK; applied in sandbox. |
| `patches/unreal-builder.patch` | N-gon `BuildRing` branch (posts/ropes/pads/aprons/steps); steps added to the caged-octagon branch. | Dry-run OK; applied in sandbox; braces balanced (135/135). **Not compiled** (no UE toolchain here). |
| `patches/build_sixsided_ring-steps.patch` | Reverse the step order in the repo hex builder (tallest step nearest the apron). | Dry-run OK; `py_compile` clean. |
| `patches/octagon-json.patch` | `props[]` → `eightsided_cage.glb` in `octagon.json`. | Dry-run OK; patched JSON parses. |
| `arenas/lucha_six_sided.json` | LUCHA six-sided arena spec (draft). | Parses; ring SixSided 548.64, props → `sixsided_bannon.glb`. |
| `arenas/octagon_roped.json` | Roped octagon arena spec (draft). | Parses; ring Octagon 914.4, props → `eightsided_ring.glb`. |

All seven patches were dry-run with `patch -p1 --dry-run` against
files fetched at head `eb352e4`, then applied in a sandbox copy and
re-checked (see table). Nothing was applied to the repo itself.

## 7. Blocked / owner decisions (do not ship past these without a call)

### 7.1 Hexagon scale — the blocking decision

At **true 18 ft** the hexagon does **not** contain the 7×5 m gameplay
rect: rect corner (3.5, 2.5) is 4.30 m from centre; hex rope apothem
is 2.376 m (even the rect's half-depth, 2.5 m, exceeds it). The
procedural hex brick solved this by scaling the hex — `TNA_SCALE =
1.75` (apothem 4.158 m, corner 4.80 m) and `DJV_SCALE = 1.20`
(apothem 4.20 m) — i.e. the shipped procedural hex is a **31.5 ft**
ring, not an 18 ft one. The octagon is fine at true scale: the rect
corner clears its rope apothem (4.224 m) to within 2 cm, inside the
0.42 m rope-catch inset. Options for the hex — owner pick:

- (a) Scale the GLB ×1.75 (the brick's `scaleFt` already supports
  arbitrary XZ scale; 31.5 ft is outside the 14–20 ft validator, so
  the cap would need lifting for this case) and accept a 31.5 ft ring.
- (b) Shrink the gameplay rect for hex matches (`__ringRX/__ringRZ`
  = hex bbox, 2.74 × 2.38 m) — the ring is real-size but the fight
  area shrinks; moves tuned for the 7×5 rect may need re-checking.
- (c) Keep true scale and let the rope catch do the work — **not
  recommended**: the rect corners stick out past the ropes, so the
  rect bound must still be shrunk or fighters clip through the ropes
  at the corners.

**OWNER DECISION 2026-11-22 (supersedes the two-variant
recommendation): scale it how actual games do it — ×1.0 true scale,
shrink the gameplay rect to the hex bbox (5.486 × 4.752 m), do NOT
inflate the ring to 31.5 ft.** The ×1.75 playable variant
(`six_bannon_play`) was drafted, then removed before the PR was
opened. Implemented in the brick: on attach it sets
`__ringRX/__ringRZ` to the polygon bbox (2.743 × 2.376 m), so hex
matches fight in the real 18 ft ring. Correction to the containment
claim above, kept for the record: ×1.75 would not literally have
contained the rect corner either — the corner's distance to the
nearest rope line is 4.281 m vs apothem 4.158 m (0.12 m past the
rope line); the earlier "corner 4.80 m" comparison used the
circumradius, not the rope line.

The draft brick defaults to true scale (`scaleFt` 18) and does **not**
choose. The camera numbers in §5 depend on this choice.

### 7.2 Steps are baked backwards — rebuild the GLBs

In all five new GLBs (and in the repo builder they came from), the
step order is inverted: the 0.30 m step is nearest the apron, the
0.90 m step farthest out (distances apothem+0.14 / +0.42 / +0.70 m).
A staircase ascending away from the ring — the last jump onto the
1.016 m mat would be +0.72 m. The 2K stairs GLB has its tall end
toward the ring centre. Fix: reverse the `(width, height)` order in
`build_rings.py` (workspace) and `build_sixsided_ring.py` (repo —
patch included), then **rebuild all five GLBs** and re-verify tri
counts. The loader cannot fix this: the three boxes are one merged
`steel_steps` mesh.

### 7.3 Branding / canon assignments

- **LUCHA six-sided is owner-confirmed** (2026-11-22), but
  `lucha.json` is still FourSided 20 ft. The draft
  `lucha_six_sided.json` wires the Bannon GLB as a stand-in; the
  LUCHA rebrand (orange #e67e22 / gold #ffd24a, LUCHA ETERNAL marks)
  is a separate step. The AAA/IMPACT replica GLBs must **not** be
  used as canon rings (rebrand rule: no AAA/IMPACT branding stays).
- **Eight-sided assignment is open**: the built 17-brand artifact
  assigns six-sided to RISING and eight-sided to IRONDOJO — builder's
  choices, not book-grounded. Only LUCHA six-sided is owner-confirmed.
  The roped-octagon draft keeps the OCTAGON promotion.
- **No UVs in the GLBs**, so the rebrand is colour-only until the
  builder writes planar UVs for the mat top and skirt (the 2K brick's
  `remapMovieUV` pattern cannot apply — there are no UV attributes
  to remap).

### 7.4 Cage fence height

GLB fence panels are 2.40 m tall (centred mat+1.2 m) vs
`fenceHeightCm` 175.3 in `octagon.json` (UFC 5'8" ≈ 1.73 m). Either
rebuild the cage GLB at 1.753 m or re-spec the arena to 240 cm.
Recommend rebuilding the GLB — 2.4 m reads as a wall, not a cage.

### 7.5 Octagon mat height

The octagon GLB uses mat 1.067 m (2K26 scale); the old `RING_SIZES`
octagon row said 91.4 cm and the old `octagon.json` says 91.4 cm.
The patch moves the catalog row to 106.7 cm. `octagon.json` itself
still says 91.4 cm — the cage GLB (mat 1.067) disagrees with its own
spec by 15.3 cm. Decide: 106.7 everywhere (recommended — matches
the 2K kit, so mixed cards don't change floor height) and update
`octagon.json` `matHeightCm` accordingly, or rebuild the octagon
GLBs at 0.914 m.

### 7.6 Still unverified (needs a browser / engine read)

- **Live match camera** (§5) — `BANNON_v150.html` is 7.97 MB, too
  large for the read tool, not indexed by code search. No live-camera
  change is drafted; the preset scale factors are arithmetic, not
  look-checked.
- **Barricade visuals** for N-sided rings: the brick remaps the
  break/tilt *triggers* to B = deckHalf + 244 cm (hex 5.49 m, oct
  7.01 m), but the procedural barricade *visuals* still sit at the
  square ring's line. Moving them needs `buildArena`-level engine
  work.
- **No in-browser test**: the brick was stub-tested in Node only
  (no THREE, no Rapier, no `BANNON_v150.html`). Needs the
  `ring_2k_truth.cjs`-style harness + `arena_catalog_capture.cjs`
  run with the new variants + a `phone_play` census on the live URL.
- **No `tsc`, no UE compile** in this environment: the TSX/TS
  patches are dry-run + balance-checked only; the C++ patch is
  dry-run + brace-checked only.
- **Rope-chain body count**: 18/24 chains × 9 nodes — the Rapier
  rebuild path was not exercised; the hex brick's claim that the
  builder reads `__ringRopes` generically is taken from its comments
  and the ropes handoff, not re-proven here.

## 8. Suggested order of work

1. Owner calls: §7.1 (hex scale), §7.3 (LUCHA rebrand + roped-octagon
   brand), §7.4/§7.5 (fence + octagon mat height), one vs two
   staircases (§4.4).
2. Fix the steps order, rebuild the five GLBs, re-verify tris/bounds
   (and rebuild the cage fence + octagon mat if §7.4/§7.5 go that way;
   add planar UVs if the rebrand needs canvas art).
3. Push the GLBs via git from the VM (§3) + apply `deploy.patch`
   first — otherwise everything else 404s on the VM/APK while passing
   locally.
4. Apply the data/creator/bridge patches, then the brick
   (`BANNON_RING_NSIDED.html`, appended after the 2K brick), then the
   arena JSONs.
5. Harness: stub test already passes; next is a headless-browser run
   (`ring_2k_truth.cjs` pattern for the new brick, `arena_catalog_capture.cjs`
   with the new presets, `phone_play --url` census on the live URL).
6. UE patch + `lucha.json` switch after the web path is proven
   (the UE mat is a placeholder until the GLB import lands).

## 9. Sources (repo paths, head `eb352e4`, branch `muse/web-upgrade`)

- `tools/ring/BANNON_RING_2K.html`, `docs/2K26-RING.md`
- `assets/reference/modhunt/glb/rings/build_sixsided_ring.py`,
  `unreal/Content/Data/Arenas/modhunt_six_sided_ring.json`
- `src/components/ArenaCustomizer.tsx`, `src/data/arena_parts_2k.ts`,
  `src/data/arena_spec_bridge.ts`, `src/data/arena_reskin.ts`
- `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h`,
  `unreal/Source/BannonEngine/Private/Arena/BannonArenaBuilder.cpp`,
  `unreal/Content/Data/Arenas/octagon.json`,
  `unreal/Content/Data/Arenas/lucha.json`
- `tools/wwe2k26/bricks/BANNON_CREATE_ARENA_2K26.html` (procedural hex)
- `tools/hosting/build_deploy_tree.py`, `scripts/bundle_apk_assets.cjs`
- `docs/arenas/ARENA_SUITE_UI_FLOW.md` §1.7,
  `docs/arenas/ARENA_CREATOR_DESIGN.md`, `docs/handoff/web-upgrade-ropes.md`
- `tools/harness/arena_catalog_capture.cjs`,
  `unreal/Source/BannonCore/Private/BannonDynamicCamera.cpp`
- GLBs + builder: `~/workspace/bannon-rings-6-8/glb/`,
  `~/workspace/bannon-rings-6-8/build_rings.py`,
  `~/workspace/bannon-rings-6-8/INVENTORY.md`
