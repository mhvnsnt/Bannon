# Handoff package — six/eight-sided rings → actual-arenas artifact

**For:** the `bannon-actual-arenas-from-game-files` artifact builder (do NOT build the artifact in this lane — this file is the package only).
**Date:** 2026-11-22 · **Source dir:** `~/workspace/bannon-rings-6-8/` (GLBs `glb/`, renders `renders/`, viewer `viewer/render.html`).

## What to add

Two new sections in the artifact (which already has `id="sixsided"` — that section shows the OLD procedural six-sided render `sixsided_close/wide.png`; replace or extend it with the real-geometry sections below, do not leave both claiming to be the six-sided ring):

### Section A — Six-sided rings (Bannon-built GLBs + Def Jam conversion)

| Render (wide + close) | GLB | Sides | Tris | Bytes | What it is / label |
|---|---|---|---|---|---|
| `renders/six_aaa_wide.png` + `six_aaa_close.png` | `glb/sixsided_aaa.glb` | 6 | 864 | 98,900 | AAA mod look — yellow mat, turquoise ropes. **Label: mod replica, not canon** (rebrand rule: no AAA branding ships) |
| `renders/six_impact_wide.png` + `six_impact_close.png` | `glb/sixsided_impact.glb` | 6 | 864 | 98,952 | IMPACT mod look — dark blue mat, blue ropes. **Label: mod replica, not canon** |
| `renders/six_bannon_wide.png` + `six_bannon_close.png` | `glb/sixsided_bannon.glb` | 6 | 864 | 98,920 | Bannon orange. 18 ft corner-to-corner, mat 1.016 m, ropes 0.508/0.965/1.422 m above mat. The LUCHA six-sided stand-in (LUCHA six-sided is owner-confirmed canon) |
| `renders/faceclub_ring_wide.png` + `faceclub_ring_close.png` | `glb/faceclub_ring.glb` | 6 | 864 | 98,640 | **Real game geometry** — converted from Def Jam Vendetta recomp `model.arena` (GPL-3.0). Bigger ring: side 4.041 m, mat 1.05 m, ropes 1.36/0.88/0.40 m above mat. Textures NOT mapped (vertex colours only) |

### Section B — Eight-sided rings (Bannon-built GLBs)

| Render (wide + close) | GLB | Sides | Tris | Bytes | What it is / label |
|---|---|---|---|---|---|
| `renders/eight_ring_wide.png` + `eight_ring_close.png` | `glb/eightsided_ring.glb` | 8 | 1,140 | 128,784 | Roped octagon, red ropes/pads. 30 ft / 9.144 m corner-to-corner, mat 1.067 m |
| `renders/eight_cage_wide.png` + `eight_cage_close.png` | `glb/eightsided_cage.glb` | 8 | 660 | 76,932 | UFC-style octagon cage, translucent dark fence panels instead of ropes. Fence 2.40 m tall in GLB vs 1.753 m spec — flag the mismatch, do not hide it |

### Section C — Face Club arena (real Def Jam file, venue not just ring)

| Render | GLB | Tris | Bytes | What it is / label |
|---|---|---|---|---|
| `renders/faceclub_arena_wide.png` + `faceclub_arena_close.png` | `glb/faceclub_arena.glb` | 7,719 | 621,240 | **Real geometry from `model.arena`** (2,774,816 B) — club interior, walls/trusses/tables/chairs/people figures/stage. Source: `source/defjam-face-club-six-sides/def-jam-vendetta-recomp-master/standard/arenas/THE FACE CLUB SIX SIDES/model.arena` (+ `arena.json`). Textures unmapped; black patches are dark vertex colours, not missing geometry |

## Totals

- **7 GLBs, 1,221,368 B (~1.2 MB)** — tri counts above were recomputed from the GLB index accessors 2026-11-22 and match the inventory exactly.
- **14 renders, 1280×720 PNGs** — rendered three.js r160 GLTFLoader, headless Chromium/SwiftShader, same pipeline as the other actual arenas; render tri counts match GLB counts exactly, 0 errors.
- **Viewer path:** `viewer/render.html` + `viewer/glb/` (GLBs copied there) + `viewer/vendor/`; scenes `six_aaa`, `six_impact`, `six_bannon`, `eight_ring`, `eight_cage`, `faceclub_arena`, `faceclub_ring`; shoot with `viewer/../shoot.py`. Note: the viewer sets materials DoubleSide, so renders do not prove single-sided winding.
- **v2 fixes already baked in (2026-11-22):** steel steps were inverted in v1 — fixed, nearest step is now the top tread (0.90 m); planar `TEXCOORD_0` UVs added to all ring GLBs (mat top / skirt get usable canvas UVs).

## Corrections the builder must apply to existing artifact copy

- `bannon-actual-arenas/INVENTORY.md` §4 ("NO six-sided GLB exists in the repo" / "No GLB") is **now stale** — the GLBs above exist. Update it when adding these sections.
- The existing `sixsided_close/wide.png` in `bannon-actual-arenas/renders/` is the old procedural-ring render; do not present it as the same thing as the new GLB renders.

## Still NOT in hand (do not claim otherwise in the artifact)

- The actual ChucketCharls64 2K26 six-sided mod file — Patreon $5/mo + Discord, not bought, not downloaded. Owner call.
- TNA Impact! PS2 ring geometry — disc fully extracted, WAD + TIM decoded, ring located in PHM, **vertex encoding still blocked** (needs Ghidra on the VM against `TNAPOV.ELF`; see `ADAPTED.md` §1). No `tna_sixsided_ring.glb` exists.
- Face Club textures (unmapped, §C above); wiring into Bannon is PR #389 (text only — the 7 GLBs still need the VM git-push; see `~/workspace/bannon-finish-here.md` §1).
- Hex scale is undecided (owner): true 18 ft does NOT contain the 7×5 m gameplay rect — see `~/workspace/bannon-finish-here.md` §3 for the checked numbers.

## Sources

- `~/workspace/bannon-rings-6-8/ADAPTED.md` (§2–§5), `INVENTORY.md`, `wiring/WIRING_PLAN.md`.
- Existing artifact space: `~/workspace/ts-spaces/bannon-actual-arenas-from-game-files/` (sections today include `id="sixsided"`, `raw2k`, `sd2k`, `wm`, `nxt`, `ringkit`, `profiles`, `bannonring`).
