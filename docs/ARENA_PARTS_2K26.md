# Arena parts from WWE 2K26 (lane g6, 2026-11-22)

Every piece of arena creation now comes from the real WWE 2K26 files.
30 parts, 29 new GLBs (the 0032 silver stair is already the ring kit's
`stairs.glb` — same source model, not re-landed). Live wiring:
`BANNON_ARENA_PARTS_2K` (appended after the branding brick in
`BANNON_v150.src.html` / `BANNON_v150.html`), kill switch
`BANNON_ARENA_PARTS_2K.setEnabled(false)`.

Harness: `tools/harness_arena_parts_2k26.py` — ALL PASS at landing:
30/30 registry slots with GLBs on disk, 25 procedural arena pieces
inventoried, **0 procedural arena meshes left in the live 2K-mode path**
(in scope), 5/6 render proof shots (searchlight shot OOM-killed twice;
the searchlight is visible in the wide shot).

Renders: `evidence/arena-parts-2k26-2026-11-22/` (arena_wide,
table_close, cover_side, lineup, stage_shot).

## Audit: every procedural arena piece → its real 2K26 replacement

Live path = `buildArena()` + `buildArenaStage()` in 2K mode. The ring
kit's `removeProcedural()` already removes most of it; this lane covers
the rest. "Cover" = kit (removed by the ring kit) / parts (this brick).

| Procedural piece (live path) | Cover | Real 2K26 replacement (source → GLB) |
|---|---|---|
| Ring deck box, apron box, mat plane, outline, ropes, posts, turnbuckles, skirt (all of `ringProcGroup`) | kit | Ring kit GLBs (`ring_mat`, `apron01`/`led_apron`, `rope`, `corner_post`/`led_corner_post`, `turnbuckle[_cover]`) — PR #312, already landed |
| Arena floor plane (26×20) | kit | `floor.glb` + `floor_mattress.glb` — PR #312 |
| Stage deck, ramp + LED strips, titantron + frame, mini-trons, portal pillars (stage group) | kit | `titantron.glb` (PR #312) for the screen; stage deck/ramp have **no 2K26 source in hand** (see gaps) |
| Lighting truss bars + truss cans | kit | `modern_ceiling_lighting.glb` (arena-systems #317) + this lane's `9271_light_rig.glb`, `9289_light_rig_light.glb`, `9250_light_stand.glb`, `9251_production_light.glb` |
| Moving-light housings | kit | `light_00.glb` fixtures (arena-systems #317) |
| Hung tron cube + frame ring + banner + cables | kit | None needed — a Bannon invention, not a 2K part; the kit `titantron.glb` is the real tron |
| Ringside guardrails/barricades (`__barricades`) | kit | `barricade_modern_led.glb` (+ `barricade_full_a/b` screen strips) — PR #312 |
| Proprietary apron-skirt planes | kit | `apron01.glb` / `led_apron.glb` — PR #312 |
| **Announce table (branding brick `buildTable`)** | **parts** | `0006_announcer_table.glb` (Props/0006) + `4408_at_cover_22.glb` + `4409_at_monitor_22.glb` ×3 + `0075_desk_light.glb` ×3 + `0012_commentators_chair.glb` ×3 — variants: 4400/9404/9409/9422 tables, 0007 cover, 4402/4405 monitors |
| Ring steps (kit had one type: 0032) | parts | Step TYPES added: `0033_silver_upper_stair_low.glb`, `0034_silver_lower_berth_stair_low.glb` (same PropsSet STAIRS placement, lane (f) untouched). `9286_stairs.glb` is a 9.2 m arena stair run, NOT a ring step — registry-only, not placed |
| (no ringbell existed) | parts | `0003_ringbell.glb` (+ `9325_ringbell_black_blue.glb` variant) at the PropsSet spot |
| (no pedestal existed) | parts | `9438_title_belt_pedestal.glb` at the PropsSet spot |
| (no entrance set existed) | parts | `2722_ca_curtain.glb` (default) / `2910_bw_entrance.glb` / `9318_hollywood_star_entrance_door.glb` + `2925_sm_entrance_lift.glb` |
| (no searchlight existed) | parts | `9282_search_light.glb` + `9292_search_light_glass.glb` at the PropsSet spot |
| (no fence existed) | parts | `9383_chain_link_fence.glb` ×3 (PropsSet 3-panel run) |
| Crowd instanced bands | — | OUT OF SCOPE: crowd program / KayKit (real fans take the front row; back bands still procedural boxes). Not this lane. |
| Lights (ambient/hemi/key/rim/spot/fill) | — | Not meshes — no geometry to replace. |
| Void floating cubes | — | Void theme only; 2K mode returns early there. |

## Gaps stated explicitly (no silent procedural pieces)

1. **Stage deck + entrance ramp**: the procedural stage is removed in 2K
   mode and nothing replaces the deck/ramp geometry. No 2K26 stage-deck
   or ramp GLB is in hand: the Props/PropsSet extraction holds no stage
   part (checked the propset census + `wwe2k26-arena-propsets.json`),
   and the creation-suite data (PR #343) + repo hold no stage GLB either.
   The entrance pieces in this lane (curtain/doors/lift) dress the tron
   wall, not a deck. A stage-deck source needs the full-pull lane's
   arena-geometry pass (fg-02 CAKs are expansion-gated).
2. **Timekeeper table under the ringbell**: the bell sits at its PropsSet
   height (y 0.80) with no table GLB under it — no timekeeper-table
   source in the Props extraction. Sub-visual at 23 cm scale; stated,
   not hidden.
3. **9286 long stairs**: no PropsSet placement in hand; registry-only.
4. **Searchlight proof shot**: the 6th render OOM-killed twice
   (cell-wide memory pressure, Blender peak only ~450 MB). The
   searchlight is visible in `arena_wide.png` (left side).

## Follow-ups (other lanes' scope — flagged, not done here)

- **Lane (i)**: `BANNON_DESK` still seats the commentary team at the
  MDickie weapon desk (0,0,-5.4); re-seat the team behind the real table
  (0,0,6.525). The desk team is lane (i)'s scope.
- **Lane (h)**: the variant tables' textures carry WWE marks (visible on
  the 9404/9409 legs in the lineup render). Branding coverage for the new
  parts is lane (h)'s artwork scope. 2K textures are never hand-edited.
- **Tri budget**: the live default set adds ~82k tris (searchlight 15.6k
  is the biggest single part). Reported for the working-game coordinator;
  no LOD work in this lane (the kit has none either).

## Sources

All 30 parts converted from `Props/<id>_<Name>/<file>.mcd` (+ `.mtls` +
textures) in the 2K26 extraction; gate `gate-report-g4.json` 30/30 PASS.
Placements: PropsSet frame map `pos=(x,-y,-z)/100, yaw=-yaw` (same map as
the ring kit's STAIRS table); derived placements are labelled DERIVED in
the brick registry with the reason. Renders: Blender 4.0.2 EEVEE, 16
samples, 960×540 (lite script — the full-scene render OOM-kills).
