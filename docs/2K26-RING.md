# 2K26 Ring Kit — BANNON_RING_2K

The default ring is the real WWE 2K26 ring kit, converted from
`bakedfile01.cak` and re-textured from the CAK's own `.dds` files.
The procedural 3JS ring is a legacy picker option, never the default.

Brick: `tools/ring/BANNON_RING_2K.html` (appended byte-identical to
`BANNON_v150.html` and `BANNON_v150.src.html` by
`tools/ring/apply_brick.py`). GLBs:
`assets/reference/wwe2k26/glb/arena/`. Harness:
`tools/harness/ring_2k_truth.cjs` (68/68).

## What is real 2K geometry

All from `bakedfile01.cak`, metres, 1:1 with Bannon units. Placement
per `docs/2K26-SCALE.md` (PR #178).

| GLB | What it is | Placed |
|---|---|---|
| `ring_mat` | ring mat, 5.959×5.959 m | as-is (kit group) |
| `apron01` | fabric apron, one side panel | ×4 (front/back/left/right) |
| `apron01_sd2024` | same panel, SmackDown 2024 texture | ×4 (variant) |
| `led_apron` | LED apron, one side panel | ×4 (DEFAULT apron) |
| `corner_post` | classic post, one corner | ×4 (variant) |
| `led_corner_post` | all four LED posts in one GLB | as-is (DEFAULT posts) |
| `turnbuckle` | one corner bracket | ×12 (4 corners × 3 heights) |
| `turnbuckle_cover` | one turnbuckle cover | ×12 |
| `rope` | one span, 25-bone skinned, Ø 0.032 m | ×12, bones posed per frame |
| `barricade_modern_led` | full barricade ring | as-is (DEFAULT) |
| `barricade_full_a` / `_b` | full-LED barricade variants | as-is (variants) |
| `floor` | FleetCenter RAW 2024 floor, 70×115 m | as-is |
| `floor_mattress` | ringside mat, 12.10×16.78 m | as-is |
| `titantron` | main tron at −Z, 19.5 m wide | as-is |
| `arena_chair` / `stadium_chair` | crowd chairs | SHIPPED, NOT PLACED — placement belongs to the crowd layout (jsfb-driven) |

Two groups hang off `arenaGroup`: `kitGroup` at y=−1.067 (static kit —
mat top lands at y=0, where the fighters stand) and `ropeGroup` at y=0
(ropes + turnbuckles + covers).

## The one derived number

Rope heights 0.46 / 0.91 / 1.37 m are DERIVED from real WWE 18"/36"/54".
The rope GLB carries no placement — it is one bare span along X at y=0.
Everything else is measured from the real files.

## Textures: landed vs missing

Landed (64 `.dds` decoded from the CAK, embedded as JPEG q88 /
lossless PNG normals; G channel flipped for glTF): mat, rope, both
aprons (+ SD2024), posts, turnbuckle covers, barricades (3-material
split), floor, Titantron, LED apron, LED posts, chairs.

Missing (one honest hunt, recorded — not faked):
- `rin_pos00c88de552_nrm.dds` — corner post normal (post renders color-only).
- `turnbuckleb46b8d93_nrm.dds` — turnbuckle normal (color-only).
- `654e37cd_nrm.dds` — shared GI-proxy normal (moot: GI meshes are removed).
- No neutral fabric apron is extracted (the `Black` variant exists in the
  CAK but is unextracted) — the default apron is the LED apron.

Branding (real 2K textures, NOT hand-edited):
- `apron01` carries the real "205 LIVE" + WWE logo texture (selectable
  variant); `apron01_sd2024` carries the real SMACKDOWN texture.
- Turnbuckle covers carry a small WWE logo. Bannon-branded cover art
  is follow-up for the show-images lane.
- The `_movie` screens (Titantron + LED apron) show a BANNON canvas
  (show label underneath) after a planar UV remap — the 2K UVs tile
  for the LED bulb pattern and can't carry text. No "WWE 2K" / "2K ARENA"
  text is ever drawn.

## What the brick removes, and why

- GI bake-proxy meshes (`M_apron_GI_Bake`, `GI_Mat`, `GI_Proxy`) and
  the `_caa_scroll` overlay are removed at load: they are 2K bake /
  arena-creator data, not visible surfaces. Left in, GI meshes z-fight
  or occlude the real surfaces and `_caa_scroll` renders as an opaque
  white slab over the screens. (Proven by look-checked Blender renders.)
- `_rope_low` (LOD1 duplicate) is removed; the procedural ring, stage,
  truss, hung tron, barricades and floor plane are REMOVED from
  `arenaGroup` in 2K mode — not hidden, because `BPHYS.buildRingModel`
  bakes trimesh colliders from every mesh and does not check visibility.

## Ropes

Each of the 12 rope instances is the real skinned rope mesh. Every
frame, each bone takes the live chain's bow (current − rest position
at the same point along the span) plus the ropes brick's traveling-wave
offsets when that brick is present. Placement comes from the 2K
constants, never from the chain's ext/fixedV — SCALE_2K's sticky-flag
bug can leave those stale after an arena switch (see below).

Works with the ropes brick (PR #225: 17-node chains + waves) or without
it (base 9-node chains, no waves — the bow still follows the chains).

## Physics

- Colliders follow the real ring: `BPHYS.rebuildRing()` runs after the
  kit attaches, so the trimesh follows the real GLBs. Rope meshes are
  renamed `rope_2k_*` so the `^rope` trimesh skip excludes them (the
  Rapier rope chains own rope collision).
- `ZONE_Y.FLOOR` becomes −1.067 in 2K mode (fighters outside the ring
  stand ON the 2K arena floor; the 1.10 m barricade is waist-high to
  them) and `RING_DROP` becomes 1.067 (the PROC collider path matches
  too). The Rapier safety ground drops to just under the 2K floor.
  Legacy mode restores −0.85 / 0.25 / the default safety ground.
- Barricade break/tilt TRIGGERS are remapped to the 2K barricade line
  (the `__barricades` records' x/z), so impacts still fire at the
  visual barricade. The break/tilt ANIMATION still plays on the removed
  procedural geometry, so it is invisible — full 2K barricade break
  physics belongs to the weapons/physics lane.

## Modes

`window.BANNON_RING_MODE`: `'2k'` (default) | `'procedural'` (legacy),
localStorage `bannon_ring_mode`. Picker: play-menu tile next to ARENA +
pause-menu button (TOOLS grid). Stays in sync with the physics-panel
RING MODEL button (`BANNON_RING_GLB.source`).
`BANNON_RING_2K.setEnabled(false)` is the kill switch.
API-only variants: `setApron('led'|'fabric'|'fabric_sd')`,
`setBarricade('modern'|'full_a'|'full_b')`, `setPosts('led'|'classic')`.

## Known gaps

- Barricade break/tilt animation is invisible in 2K mode (see Physics).
- The bf03 apron twin (`apron01__bakedfile03`) has DIFFERENT geometry
  from bf01 (same vertex/index counts, different positions) and was
  NOT look-checked — only the bf01 apron ships.
- First paint on a fresh page load can show the procedural ring briefly
  while the GLBs load (~30 MB, preloaded at page load); the kit swaps
  in when ready. On later arena builds the swap is synchronous.
- SCALE_2K sticky-flag bug (not this lane's to fix): `stats.ringScaled`
  is sticky, so after the first rescale an arena switch does NOT
  re-rescale the chains (they rebuild at the old rectangular RX/RZ).
  The ring brick's rope placement does not trust the chains, so the
  visuals stay correct — but the rope CHAIN positions are stale until
  a page reload. Recorded for the scale lane.
