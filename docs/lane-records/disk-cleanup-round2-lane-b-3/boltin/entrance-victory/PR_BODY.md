# 2K26 bolt-in: Entrance + Victory 100% (Stream 4)

Entrances and victories built on the real decoded 2K26 data — full timelines,
camera cuts, pyro programs, lighting programs, titantron assignments, plus a
generative composer that makes NEW entrances and victories.

## What's in (all real 2K26 data, decoded with the AuroraForge community toolchain)

| Piece | Count | Source |
|---|---|---|
| Entrance motions with full timelines | 80 (IDs 6185–9700, 7.7–47.3s) | CaeAdvanced `.adefs` (PR #174) |
| Entrance assignments (per-wrestler) | 631 (§8) + 304 team/stable (§7) | `EntranceListData.jsfb` (7,348 rows, 9 sections) |
| Victory rows (face/heel/title/double-title) | 606 | `VictoryListData.jsfb` |
| Titantron setups | 302 records (283 inline) | `SuperStarTronSetup.jsfb` |
| Titantrons (charId → name + years) | 225 | PR #174 |
| Light-show chases | 1,179 real chase numbers | `LightShow/Chases/ChaseNNNN.jsfb` |
| Superstar pyro FX groups | 331 (375 FX files incl. variants) | `Particle/Superstar/NNNN.jsfb` |
| Community entrance names | 899 (menu order, no ID join yet) | The SmackDown Hotel preset list |

- **Timelines:** walk-out / ring-in / pose beats from real motion durations;
  camera-cut counts (state 10 + state 61 events) and pyro/SFX cue counts
  (state 13–22 r-clips) are real per-motion numbers. Cut/cue TIMES are
  procedural placement from those counts until `.clips` keyframes land —
  every cue is labelled as such in the player UI.
- **Bricks:** `BANNON_2K26_ENTRANCE.html` v2 (replaces PR #174 v1) and new
  `BANNON_2K26_VICTORY.html` — `window.BANNON_2K26_ENTRANCE` /
  `window.BANNON_2K26_VICTORY` with `timeline()`, `play()` (visible stage
  overlay: beat, camera shot, pyro flash, lighting chase), `compose()`,
  and in-brick editors (play / generate / save).
- **Generative pipeline** (`tools/2k26-entrance-victory/composer-core.js`,
  single UMD source inlined into both bricks): moods (hero / monster /
  showman / dark / champion / MITB), seeded RNG (same seed + inputs =
  same output), procedural camera cuts + pyro cues, mocap-kit adapter
  (only uses clips present in `assets/moves/fbx_move_map.json`).
  Generated entrances are NEW creations (motion IDs 8000+), never
  replacements for real ones. Documented in `ENTRANCE_VICTORY_100.md`.

## Proof (412×915, Playwright + full Chrome, harness in `tools/2k26-entrance-victory/proof/`)

`docs/2k26-entrance-victory/img/` — entrance walkout / ring-in / pose
(Bianca Belair, motion 6291, 18.0s: camera cuts 7/12 → 12/12, pyro 2/2,
chase 1092, Music ID 280, GFX 753 — all from the real §8 assignment),
victory start / mid (wrestler 5, face motion 7000, real 15.5s duration:
camera 3/4, pyro 2/3), both editors. Zero console errors.

## Honest gaps (full list in `wwe2k26-entrance-victory-status.json`)

- **Only 1 of 80 motions is named** (6291 Bianca Belair). Names live in
  SDB strings; `ENG.sdb` is in native/encrypted form and no community
  unpack step exists in the toolchain in hand — Stream 3's Tier 1 SDB
  pull fills the name slots when it lands. No names were guessed.
- Event frame positions are counts only (`.clips` keyframes not extracted
  — needs Oodle DLL/Wine helper); chase values (colors/timing) live
  inside `ChaseNNNN.jsfb`, unextracted; music names need `MusicList.jsfb`.
- Victory f9 semantics (recorded as doubleTitle per Aurora's field map)
  unconfirmed; entrance §1–3/§5 row semantics unproven.
- Bricks are files under `tools/bricks-2k26/` — deploy lane appends them
  to `BANNON_v150.html`.

## Community sources

- AuroraForge NT100 Animation Toolchain 2.1.14 — entrance/victory schemas,
  readers/editors, `.adefs` parser, SDB codec, jsfb reader.
- The SmackDown Hotel — WWE 2K26 Preset Entrances Full List (Feb 27, 2026).
- PR #169 (clip-link lane, built on Aurora) — `adefs-catalog.json`.
- PR #174 (everything sweep) — registries + extracts; v1 ENTRANCE brick.
- Pro Wrestling Mods / Gorilla Mod Manager / SmackTalks surveyed — gated
  packs only; no open decoded 2K26 entrance-timeline package found.

Gitleaks clean. No merges — PR vs `muse/web-upgrade`.
