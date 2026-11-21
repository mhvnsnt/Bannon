# THE FACE CLUB SIX SIDES — attribution and provenance

The six-sided ring in this folder comes from the **Def Jam Vendetta recomp**
by jcsix694: https://github.com/jcsix694/def-jam-vendetta-recomp

- License: **GNU General Public License v3.0** — see the `LICENSE` file in this
  folder (full text, copied from the repo). The recomp is a clean-room
  reimplementation of Def Jam Vendetta (PS2, 2003, AKI engine) that ships a
  six-sided ring arena mod, "THE FACE CLUB SIX SIDES".
- What Bannon uses: the ring geometry and arena parameters from `arena.json`
  (ring sides, rope distance, mat height, rope heights, apron dims), the
  hexagon math ported from `vendetta_ring.cpp` (`cornerOf` / `sideOf` /
  `ropeHit`), and the arena model/textures as reference.
- What Bannon built on top: the ring is rescaled ×1.20 to contain Bannon's
  7×5 m gameplay rect (see `docs/2K26_ARENAS.md` and `docs/arenas/img-2k26/hexagon_geometry.png`),
  re-skinned with a canvas mat texture, and wired into Bannon's rope physics
  (Verlet + Rapier) via the `BANNON_CREATE_ARENA_2K26` brick.

## Files

| File | What it is |
|---|---|
| `arena.json` | The arena's parameters — the gold: `{"name":"THE FACE CLUB SIX SIDES","ring":{"sides":6,"rope distance":35,"mat height":10.5,"rope heights":[24.1,19.3,14.5],"slump distance":31,"apron":{"inner":34,"line":38.5,"outer":43},"ring side":41,"outside wall":77}}`. Units are decimetres (×0.1 m). |
| `vendetta_ring.h` / `vendetta_ring.cpp` | Ring geometry code — corner/side math, rope hit tests. Ported to JS in the brick. |
| `vendetta_arenas.cpp` | Arena loader — the `model.arena` format (`DJARENA1` magic) is decoded here. |
| `model.arena` | The game's own arena model file (PS2-era format). Reference only — converting it to GLB needs the Windows mod kit / PS2 GS packet decoding, which is not tractable in this lane. |
| `picture.png` / `thumbnail.png` | Arena select images from the mod. |
| `textures/@22BE.png`, `@23F7.png` | Arena textures referenced by `model.arena`. |
| `LICENSE` | GPL-3.0 full text from the recomp repo. |

## Relation to Bannon's own six-sided ring

Bannon already had a six-sided ring of its own (mod-content-hunt lane, Bannon
PR #146): an original procedural GLB built from published TNA dimensions
(9 ft sides, 18 ft corner-to-corner). That ring stays in the game as
`SIXSIDED_BANNON` — the fallback / custom variant. The Def Jam recomp ring is
the base (`FACE_CLUB_6`): it is bigger (7.0 m across the flats, matching
Bannon's deck width exactly) and comes from a real shipped game, so its
geometry and rope behaviour are proven rather than hand-tooled. Both rings are
selectable from the arena picker and the Create-A-Arena editor.
