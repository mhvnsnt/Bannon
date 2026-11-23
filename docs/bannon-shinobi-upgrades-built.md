# Shinobi Island — v2 upgrades (built 2026-11-22)

Harness proof, not a game brick (same status as v1). Rig: `bannon-rings-6-8/viewer/render.html`
— `shinobiUpgradesV2(g)` (arena-only, async) + `SHINOBI_CFG` flags `crowdTier` /
`secondHeads` on the `shinobi_arena` entry of `ARENA_RIGS` (the sibling lane's
generic-`arenaRig` refactor; `shinobi_ring` keeps the flat crowd and 4-head rig).
Staging server on port 8903 was dead at the start of this lane; restarted from
`bannon-rings-6-8/viewer/`. Tron art copied to `viewer/shinobi_tron.png`
(from `work/shinobi_textures/shinobi_tron.png`).

Renders are **1280×720 PNGs** (this run; the v1 record said 1280×520 — headless
Chrome produced 720 here, so report the actual file size, do not claim 520).
Dark black + `#39ff14` kept throughout; nothing washed out.

## Renders (all eye-checked, in `bannon-rings-6-8/renders/`)

| File | Size | Verdict |
|---|---|---|
| `shinobi_arena_inside_lit_v2.png` | 297,948 B | Money shot: real tron glowing behind the ring, tier grid, crowd + phones, barricade, table. Pass. |
| `shinobi_arena_wide_lit_v2.png` | 499,274 B | Whole venue: tron, stage, tier + far crowd, table with SHINOBI 99 front, lasers, HUD. Pass. |
| `shinobi_arena_close_lit_v2.png` | 822,071 B | Pyramid close-up: mat, banners, tron edge reading "VEL 99" (not mirrored), soft pyro. Pass. |
| `shinobi_ring_wide_lit_v2.png` | 171,097 B | Ring proof: flat crowd + 8-head rig + green-white pyro, GLB steps visible. Pass. |
| `shinobi_ring_close_lit_v2.png` | 667,616 B | Mat/ropes/pads close-up, crowd phones behind, no floating boxes, no band. Pass. |

Harness `__tris` (counts instanced geometry once): arena 10,007 (v1: ~8,307),
ring wide 1,812 / close 1,764 (v1 range 1,764–1,812 — unchanged).

## Upgrades built

| # | Upgrade | Tris (real) | Draw calls | Source: real 2K vs stand-in |
|---|---|---|---|---|
| 1 | **Titantron** — `2k26_titantron.glb`, screen retextured with the reskin's SHINOBI 99 tron art (1024×512) | 220 (148 frame + 72 screen; GI_Proxy/_caa_scroll stripped) | 2 | **Real 2K26 geometry** (measured 19.37×5.95 m, spec 19.544×5.954). Placement adapted (see note below). |
| 1 | Stage deck 11×0.25×3.9 m + green front edge; ramp 3.5 m wide, deck→floor | 24 + 36 | 2 + 3 | Procedural stand-in to 2K26 kit dimensions. |
| 2 | **LED barricade, hex ring at apothem 5.6 m** (6 panels 6.47 m, 1.1 m tall, green LED top strip) | 144 | 2 (instanced) | Procedural to 2K26 LED barricade spec. The kit GLB (`2k26_barricade_modern_led.glb`, 48,448 tris) is **not used**: square 6.2 m line (wrong shape) and far over phone budget. |
| 3 | **Announce table** 240×75×76 cm, SHINOBI 99 branded front, 2 monitors; front faces the hard camera (+x/+z) | 74 | 6 | **Slot default, NOT a measured 2K mesh.** 2K26 props 0006/0007 cover; `.mcd` not converted (VM-only). |
| 3 | **Steel steps** ×2, 3 treads each, at (+304.4, 0, ±304.4) cm, tall end toward ring centre | 96 | 8 | Procedural stand-in to the PR #369 measured 2K26 default. Arena GLB has no steps (the ring GLB does — arena-only, no doubles). |
| 4 | **Crowd tier / upper level** — raised annular platform y 1.18 (r 11.5–17.5, elliptical z×1.4), inner/outer fascia, green LED edge strips, 1.1 rad stage cutout at −z, faint neon grid on top | 576 + 96 grid | 6 | Procedural. |
| 4 | **Tiered crowd** — near 360 articulated (torso 24 + head 5×3 20 = 44/fan) on the floor; far 240 as ONE merged torso+head impostor (40/fan) on the tier; glowing phones (halo texture, additive, near only); 12 LEVEL 99 crowd signs | **≈25,550 total** (15,840 + 9,600 + ~86 phones + 24 signs) | 4 + 1 signs | Procedural, BANNON_CROWD_2K FIX 3 lineage. **Correction to v1: the old flat crowd was 600×(24+36)=36.0k tris, not 28.8k** (sphere 6×4 is 36 tris, measured in node). Tiered crowd is cheaper AND deeper. |
| 5 | **Second moving-head sweep** — 4 heads under the truss corners (trussY−2.0, short rods), all cyan, Lissajous sweep (≠ set 1's circular sweep), cones + floor pools | 368 | 20 | Procedural stand-in, 2K 9282/9271 spec. |
| 5 | **Green wall uplights** — 4 instanced vertical strips at r=18, far half only | 48 | 1 | Procedural. |
| 5 | **Tron glow spill** — 1 green point light in front of the screen | 0 | 0 | Procedural. Crowd-fill lights unchanged (2 points). |
| 6 | **Arcade machines 9350** ×2 flanking the stage; **belt pedestal 9438** on the stage deck | 52 + 192 | 6 + 4 | Procedural stand-ins to the hidden-catalogue spec (9350: 294.3 KB `.mcd`; 9438: 173.0 KB `.mcd` — neither converted). |
| 6 | Hanging banners, centrepiece pyramid | 0 | 0 | Already in the reskin — kept, not rebuilt. |
| 6 | Crowd signs 9363 | 24 | 1 | Procedural stand-in (see #4). |

**Totals:** new static geometry ≈1,926 tris (tron 220 + procedural 1,706);
crowd 36.0k → ≈25.6k tris (**≤30k budget met**); ≈62 new draw calls
(61 static + 1 net crowd call); lights 1 shadow spot (1024 map) + 8 moving
spots (no shadows) + 3 point lights + hemi + ambient; **1 shadow map, no SSAO**
(deliberate — full-screen AO costs ~30–50% frame time on a phone).

## Measured fixes found by the v2 eye-check (all fixed, re-rendered)

1. **Native tron position is unusable in this venue.** `2k26_titantron.glb` sits
   at z −31.9..−34.05, but the Face Club backdrop wall is at **z=−21.15**
   (measured from `shinobi_island_arena.glb`: flat wall x ±17, y 0..10.11, with
   a stage-mouth opening |x|<8, y<5.2), and the centrepiece pyramid blocks the
   rest — the native tron was ~90% occluded from every default camera
   (confirmed in top/inside2 diagnostics). Fix: the real GLB is shifted
   +13.0 m in z (screen front z=−18.9, frame back −21.05, just clear of the
   wall) and −0.267 m in y (base on the floor). Same geometry, same size,
   new placement. The stage deck (11 m, not 20 m) and ramp moved in front of
   the wall with it; the tier got a 1.1 rad stage cutout and the crowd
   exclusions were re-cut around the stage (ramp corridor, deck footprint,
   stage cutout, table).
2. **Camera-side uplights were giant green bars.** Strips at r=18 on the +z
   side sat between the default cameras and the ring. Removed; 4 uplights now
   on the far half only.
3. **Bare tier platform was a black void** in the low inside view. Added the
   faint neon grid overlay + a slightly greener fascia.
4. **Pyro blew out white.** The sibling refactor's pyro used a pure-white
   core + white sprite colour; in the close view it read as a blown-out white
   blob. Restored the v1 green-white core (`rgba(190,255,160,1)`, sprite
   `0xbfff9a`) in the shared `arenaRig` pyro block — this affects all pyro
   arenas, and restores the previously verified look.
5. **Second-set heads floated in the close frame.** A 4 m drop put them
   dead-centre in the close camera's view as black boxes. Raised to trussY−2.0
   (short rods); out of the close frame, still visible under the truss in wide.
6. **Announce-table front faced the wrong way.** It faced the ring; the hard
   cameras see its back. Flipped to broadcast orientation (front toward +x/+z).

## NOT built, and why

- **Real `.mcd` geometry** (light rigs 9271/9289/9250/9282/9251, pyro 9108,
  announce tables 0006/0007, arcade 9350, pedestal 9438, crowd signs 9363):
  conversion is VM-only (`mcd2glb`), Oracle VM unreachable. All are labelled
  procedural stand-ins above, never presented as converted 2K geometry.
- **2K26 barricade kit GLB**: 48,448 tris and square — wrong shape and over budget.
- **Real 2K crowd**: 2K26 CAKs need 8–25 GB each to extract; VM disk-blocked.
  Instanced procedural crowd instead (see #4).
- **Game wiring**: `BANNON_SHINOBI_RIG` brick / arena-spec entry / animated
  sweep over time / `crowdReaction` wiring — harness proof only, same as v1 §6.
- **Phone `phone_play` census**: owed after wiring.
- **No SSAO**: deliberate, unchanged (see totals).
- **Tron at native z**: measured unusable (§ "Measured fixes" 1) — repositioned.

## Files

- Harness: `bannon-rings-6-8/viewer/render.html` (`shinobiUpgradesV2`,
  `SHINOBI_CFG` flags, pyro-core fix in `arenaRig`)
- Tron art: `bannon-rings-6-8/viewer/shinobi_tron.png` (copy of
  `work/shinobi_textures/shinobi_tron.png`)
- Renders: `bannon-rings-6-8/renders/shinobi_*_lit_v2.png` (5 files, 1280×720)
- Prior record: `bannon-shinobi-lighting-crowd.md` (v1)
