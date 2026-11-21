# assets/moves/ik — per-move IK / positioning / reaction data (K3 lane)

Mars's directive (2026-11-19): study all the wrestling moves from all the
games to get the IK, positioning, and reaction right — deliverer AND
receiver, every move — so Bannon's animations are built from real commercial
game data instead of hand-tooled guesses.

## Layout

- `tekken/` — 383 per-clip files + `manifest.json`. PARTIAL coverage:
  attacker IK + solo positioning derived from converted Tekken clips;
  receiver data absent (single-fighter source).
- `wmxix/` — gap record only (`manifest.json` + README). 0/1,900 clips
  identified to a move (W7's Dolphin/GDB job, in progress) and the YANM
  track→joint anatomy is mostly unresolved. No per-move files.
- `koc2/` — gap record only (`manifest.json` + README). The MVS motion
  bitstream is undeciphered; no KoC2 motion is analyzable.

## Coverage summary (2026-11-19)

| Source | FULL | PARTIAL | GAP |
|---|---|---|---|
| Tekken (383 clips) | 0 | 383 | 0 clips; 86 registry moves w/o any clip (T8 + un-authored originals) |
| WMXIX (1,900 clips) | 0 | 0 | all (0 identified) |
| KoC2 (271 slots) | 0 | 0 | all (MVS undeciphered) |

FULL = attacker IK + attacker↔receiver positioning + receiver reaction, all
from source data. No source reaches FULL in this lane: Tekken has no
receiver, WMXIX has no identification, KoC2 has no decoded motion. The
most likely FULL source is WMXIX after W7 (its two-man moves have P1/P2
clip pairs).

## Per-file schema (tekken/)

- `move_id` — the clip id (the motion identity; several registry moves can
  share one clip — see `registry_moves`).
- `source` / `source_game` — tekken3 / tekken7 / tekken5_dw /
  western_heart_made.
- `clip_refs.attacker` — Bannon clip (`assets/moves/clips/<CLIP>.json` on
  `muse/web-upgrade`) + source clip ref (western-heart pack + row/clip).
  `clip_refs.receiver` — null (no receiver clip exists).
- `side_by_side` — the Bannon↔source pairing for the viewer lane
  (mechanical: the Bannon clip IS the converted source clip).
- `registry_moves` — every sibling-registry move using this clip
  (wrestler, moveset, input, name, slot, move_class where joinable,
  active_frames, damage…).
- `move_class` — T3 only (western-heart moveset join). T7/DW have no class
  data; `name_token_hints` records tokens carried in the source clip name.
- `bannon_library_move` — always null: no named library mapping is
  asserted (no `library_move` link in the sibling registry; Tekken-side
  names are generated). Category-level matching only.
- `ik` — joint ranges, pelvis profile, reach, max speeds, angles note.
  Bannon space: forward +X, up +Y, left +Z, meters, 60fps.
- `positioning.attacker_solo.keyframes` — start / contact / peak /
  landing / end, each with the full 18-joint pose + joint angles.
  `positioning.attacker_receiver` — null (no receiver).
- `reaction` — null + gap reason.
- `coverage` — `partial` (+ `gap_reason`); `quality_flags` for spike
  exceptions, upsampling, MADE adaptations, non-wrestling (DW beam) motion.
- `provenance` — where every input came from.

## Naming (Mars's rule, 2026-11-19)

Pulled moves keep their original names; the same base name in multiple games
gets the source game in parentheses ("Jab (Tekken)", "Ankle Lock (WMXIX)").
Every per-move file carries `base_name` (original, unrenamed) and
`display_name` per registry move. Tekken: 4 of 682 names collide with M1
VPW2 (none with M2 2K) and take "(Tekken)". WMXIX: 29 of the 99 specials'
83 unique names collide and will take "(WMXIX)" when identified
(pre-computed in `wmxix/manifest.json`). KoC2: no names exist yet; the rule
applies when slots get names. Cross-checks were against M1 VPW2 (PR #128)
and M2 2K (PR #127). The N1 lane audits the already-wired PRs for
conflicts; K3 output complies from the start.

## Rules this lane followed

- No guessing: a move with no clip data is a GAP, recorded with its reason.
- No invented move names, durations, or values. No hand-tooled IK.
- Tekken MADE clips are labeled adaptations, never decoded motion.
- WMXIX durations: `ticks/60` (W7, verified) — never W6 `est_seconds`.
- Read-only on `muse/web-upgrade` and all sibling branches; this lane
  writes only under `assets/moves/ik/` on its own branch.

Lane report: `~/workspace/bannon-verify-and-complete/lanes/moves-k3/K3_TEKken_WMXIX_KOC2_IK.md`.
