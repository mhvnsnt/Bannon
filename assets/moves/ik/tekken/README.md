# assets/moves/ik/tekken — Tekken IK / positioning / reaction data (K3)

One JSON file per converted Tekken clip (383 clips: 230 T3 + 96 T7 + 54 DW + 3 MADE).
Each file carries the attacker IK + solo positioning derived from the converted
Bannon clip, the registry moves that use it, and the Bannon↔source clip pairing
for the side-by-side viewer lane. See `manifest.json` for counts.

## Coverage: PARTIAL for all 383 clips — and why FULL is impossible here

Tekken clips are **single-fighter** motion. Every file has:

- **IK (present):** per-joint position ranges, pelvis height profile, reach
  (max forward/height per hand/foot + time), max joint speeds, joint angles
  (elbows, knees, trunk lean) at every keyframe. Derived from the converted
  clip positions in Bannon space (forward +X, up +Y, left +Z, meters, 60fps).
- **Positioning (solo only):** keyframe poses (start / contact / peak /
  landing / end) with full 18-joint poses + angles. Root horizontal travel is
  NOT in the data — the converter drops root x/z in v1 (see
  `tools/tekken/README.md`); it lives in the western-heart source pack root
  track, not in the converted clip.
- **Attacker↔receiver positioning (absent):** no receiver exists.
- **Reaction (absent):** no receiver sell / fall / bounce — no paired
  receiver clip exists in the batch or the registry.

FULL (attacker + receiver) needs a two-performer source: AKI P1/P2 pairs,
WMXIX once W7 identifies clips, or authored reactions. Tekken alone can
never give it.

## What a "move" is here

The file unit is the **clip**, not the Bannon library move: the sibling
registry (`assets/moves/moveset_sources.json`, Pantera + Yukihyo movesets)
wires Tekken clips to Tekken registry moves, and several registry moves can
share one clip (e.g. 361 Pantera T3 moves over 230 rows). Each file lists
every `registry_moves` entry using that clip. Moves sharing a clip share its
IK data by construction.

**No clip is mapped to a named Bannon library move.** The sibling registry
carries no `library_move` link for Tekken entries, and Tekken-side move names
are generated ("PANTERA 1 (T3 king r110)") — the source movesets carry no
real Tekken move names to match against library names. Category-level
matching only: `move_class` (from the western-heart moveset join, T3 only),
`is_throw`, and `name_token_hints` (tokens carried in the source clip name,
e.g. `nage` = throw, `lp/rp/lk/rk` = limb — labeled as name-derived).

## Naming (Mars's rule, 2026-11-19)

Pulled moves KEEP their original names; the same base name in multiple games
gets the source game in parentheses. Every `registry_moves` entry carries
`base_name` (verbatim from the sibling registry) and `display_name`.

Checked against M1 VPW2 (PR #128, 934 names) and M2 2K (PR #127, 181 names):
**4 collisions** get the parenthetical — "Brain Chop (Tekken)"
(T3_KING_R132), "Front Kick (Tekken)" (T3_KING_R113), "Jab (Tekken)"
(T3_KING_R38), "Rolling Sobat (Tekken)" (T3_KING_R114). The other 678
Tekken names stay bare. Each colliding name belongs to exactly one registry
entry / one clip, so the parenthetical fully disambiguates. Full table in
`manifest.json` (`naming`).

## Side-by-side pairing (addendum 2026-11-19)

Every file's `side_by_side` block pairs the Bannon clip
(`assets/moves/clips/<CLIP>.json` on `muse/web-upgrade`) with its source clip
(`t3:king:row:N` / `t7:king:clip:<name>` / `dw:pantera:clip:<name>` /
MADE adaptation). The pairing is mechanical: the Bannon clip IS the converted
form of the source clip. The viewer lane plays the Bannon clip against the
source motion from these two refs.

## Caveats

- **MADE clips (3):** adaptations of decoded T3 clips, NOT decoded motion.
  Each file carries `made: true` + a note. Never describe them as decoded.
- **Spike exceptions (5):** documented in the manifest + flagged per file.
- **DW beam clips:** Devil Within energy attacks — body motion analyzed
  as-is, but the move is not a wrestling move (flagged per file).
- **Contact time:** from the registry's `active_frames` (first active frame,
  60fps stream); MADE clips estimate it from `startup_frames` and say so.
  DW clips have no active frames — contact is absent, peak is still computed.
  14 T3 clips end BEFORE their active frame (truncated excerpts — flagged
  `contact_beyond_clip` per file and listed in `manifest.json`); the full
  motion lives in the western-heart source pack row.
- **Timing is absolute** (60fps converted clips with real durations), unlike
  WMXIX (see `../wmxix/README.md`).

## Provenance

Converter + manifest + registry + clips all read-only from
`muse/web-upgrade` via the GitHub API, 2026-11-19. This lane did not touch
that branch. Move-class joins from western-heart `main`
(`game/assets/movesets/pantera.json`, `yukihyo.json`, T7 pack).
