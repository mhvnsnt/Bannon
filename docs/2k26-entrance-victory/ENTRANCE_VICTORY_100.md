# Entrance + Victory 100% (2K26 bolt-in, stream 4)

2026-11-20 — branch `muse/2k26-boltin-entrance` vs `muse/web-upgrade`.

## What this is

The entrance + victory creators, wired from 2K26's real decoded data —
not from scratch, and not guessed. Community-cracked work first (Mars's
standing rule, 2026-11-20 ~22:13): the AuroraForge toolchain's entrance /
victory schemas, the clip-link lane's decoded `.adefs` catalog, the
everything-sweep registries, and the SmackDown Hotel community name list.

## What's in

| Piece | Count | Source |
|---|---|---|
| Entrance motions, full timelines (clips, durations, event counts, beats, camera cuts, pyro cues) | 80 | PR #169 adefs catalog + PR #174 registry |
| Per-wrestler entrance assignments (motion / title / MITB / double-title / music / GFX) | 631 rows | `Entrances/EntranceListData.jsfb` §8, Aurora schema |
| Team/stable entrance rows | 304 rows | EntranceListData §7 |
| Other entrance-list rows (named §4/§6, flag rows §1–3/§5) | 6,413 rows | EntranceListData (preserved as-is) |
| Victory rows (face / heel / title face / title heel / double-title) | 606 rows | `Entrances/VictoryListData.jsfb`, Aurora 2K26 schema |
| Superstar tron setups (`ent_XXXX` / `tag_XXXX` / `cre_XXXX` movie keys) | 302 records | `Entrances/SuperStarTronSetup.jsfb` |
| Titantrons (superstar → name + years) | 225 | PR #174 registry (compact copy) |
| Light-show chases (real numbers that exist) | 1,179 | PR #174 lightshow extract |
| Superstar pyro FX groups (charId → particle files) | 331 (375 FX files incl. variants) | PR #174 particle extract |
| Named preset entrance motions (community list, menu order) | 899 | The SmackDown Hotel (Feb 27, 2026) |
| Generative composer (new entrances/victories from real parts) | — | `tools/2k26-entrance-victory/composer-core.js` |

## How the timelines work

Each of the 80 motions carries a full timeline:

- **Beats** — walk-out / ring-in / pose split 60/25/15. The *duration* is
  2K26's; the split is Bannon staging (marked in the data).
- **Camera cuts** — the *count* is real: the `.adefs` camera states
  (`_10` + `_61`) carry event counts (e.g. 6185 has 8 + 7 = 15 cuts).
  Cut *times* are procedural placement (even spacing) until the `.clips`
  camera keyframes are extracted — every cut is marked
  `placement: 'procedural'`.
- **Pyro cues** — the *count* is real: the r-track states (`_13`–`_22`)
  carry event counts. Cue *times* are procedural placement, marked the
  same way. The effect fired is the wrestler's superstar FX group
  (charId → `Particle/.../Superstar/NNNN/`).
- **Lighting** — the chase is a real chase number from the 1,179 that
  exist (user pick or composer pick). Chase color/timing *values* live
  inside `ChaseNNNN.jsfb` and are not extracted yet.

## Naming

Only **one** motion is named from game data: **6291 Bianca Belair**
(18.0s — the name is in its clip name `6291_bianca_belair_00_wm`).
Every other motion stays ID-only with its timing data. The 899
SmackDown Hotel names are landed as a name catalog, but they are in
menu order with **no motion-ID join** — the join needs SDB text
(`nameString` IDs are recorded in the assignments + victory tables).
Do NOT guess names.

## The generative pipeline

`tools/2k26-entrance-victory/composer-core.js` (UMD — browser + Node)
builds NEW entrances/victories from real parts. Generated entries are
new creations, never replacements for real ones.

```js
// In-game (brick API):
BANNON_2K26_ENTRANCE.compose({ mood: 'monster', motionId: 6291, seed: 'my-entrance' });
BANNON_2K26_VICTORY.compose({ title: true, seed: 'my-victory' });
// Node:
const C = require('./tools/2k26-entrance-victory/composer-core.js');
C.composeEntrance({ mood: 'hero', seed: 'x' }, parts);
```

Inputs: `motionId` (a real 2K26 motion), `mood` (hero/monster/showman/
dark/champion/mitb), `titantron`, `chase`, `pyro`, `music`, `duration`,
`seed` (same seed + same inputs = same output), `mocapClip` (a mocap-kit
clip from `assets/moves/fbx_move_map.json` — the composer only uses clips
that exist in the map; it never invents a clip name).

Motion sources, in priority order: (1) real 2K26 CaeAdvanced motions,
(2) mocap-kit clips (`tools/mocap/ingest.cjs` — drop `.fbx`/`.bvh`/`.glb`
in `assets/mocap/`, run the ingester), (3) procedural staging, always
marked `placement: 'procedural'`.

## Player

`BANNON_2K26_ENTRANCE.play(fighter, { motionId, chase })` runs the
timeline with a visible stage overlay (beat, camera shot, pyro flash,
lighting chase) and drives `BANNON_TRON` / `BANNON_JUKEBOX` /
`BANNON_CAMERA` / `BANNON_PYRO` hooks when present.
`BANNON_2K26_VICTORY.play(winner, { title, heel, motionId })` does the
same for victories. Victory motions in the 80 decoded set play at real
durations; others play at an estimated 15s, marked as estimated.

## Honest gaps (what "100%" does NOT yet include)

1. **SDB text** — the native `ENG.sdb` needs the CAK-helper unpack step
   (Stream 3 Tier 1 owns it). Until then: names stay ID-only except 6291.
2. **Event frame positions** — the adefs catalog has counts only; cut/cue
   times are procedural placement from real counts.
3. **Camera keyframes** — in `.clips` binaries, not extracted locally
   (need VM Oodle decode via the Aurora toolchain).
4. **Chase values** — colors/timing inside `ChaseNNNN.jsfb`, not extracted.
5. **Music names** — `MusicList.jsfb` not extracted (IDs wired, names not).
6. **Motion coverage** — only 80 of ~400+ victory/entrance motions have
   decoded `.adefs` (155 files, 80 unique). The rest need the remaining
   CAKs extracted.
7. **Victory f9 semantics** — values match the music-ID domain 454/455;
   recorded as double-title per the Aurora field map, flagged for
   SDB/MusicList verification.
8. **Entrance sections 1–3 + 5** — flag/bitmask rows, semantics unproven,
   preserved as-is.
9. **Bricks are files, not yet appended** to `BANNON_v150.html` — the
   deploy lane appends bricks; proof here is the harness running the
   real brick code at phone viewport.

## Proof

`docs/2k26-entrance-victory/img/` — phone viewport (412×915) frames of
Bianca Belair's entrance (motion 6291) at walk-out / ring-in / pose, a
victory playing (wrestler 5, face motion 7000, 15.5s real duration),
and both editors. Rebuild + re-shoot:
`python3 tools/2k26-entrance-victory/build_bricks.py` then the proof
harness in `tools/2k26-entrance-victory/proof/` (see its README).

## Community sources (for the coordinator's report)

- **AuroraForge NT100 Animation Toolchain 2.1.14** (community 2K26
  format tooling) — EntranceListData/VictoryListData schemas + readers /
  editors, `.adefs` payload parser, `.clips` codec, SDB codec, jsfb reader.
- **The SmackDown Hotel** — WWE 2K26 Preset Entrances Full List
  (899 named motions by category).
- **Bannon PR #169** (clip-link lane, built on Aurora) — adefs catalog.
- **Bannon PR #174** (everything sweep) — entrance registry + extracts.
- **Pro Wrestling Mods / Gorilla Mod Manager / SmackTalks** (surveyed) —
  custom entrance packs + motion ports exist but are Patreon/Discord-gated;
  no open decoded entrance-timeline package was found — the Aurora
  toolchain + game files are the open decode path.

## Files

- `assets/creation/wwe2k26-entrance-timelines.json` — 80 full timelines
- `assets/creation/wwe2k26-entrance-assignments.json` — 7,348 rows, 9 sections
- `assets/creation/wwe2k26-victory-registry.json` — 606 rows
- `assets/creation/wwe2k26-tron-setup.json` — 302 records
- `assets/creation/wwe2k26-titantrons.json` — 225 (compact copy)
- `assets/creation/wwe2k26-entrance-names.json` — 899 community names
- `assets/creation/wwe2k26-lightshow-chases.json` — 1,179 chase numbers
- `assets/creation/wwe2k26-pyro-index.json` — 331 FX groups + fireworks
- `assets/creation/wwe2k26-entrance-victory-status.json` — coverage + gaps
- `tools/bricks-2k26/BANNON_2K26_ENTRANCE.html` — v2 brick (replaces v1)
- `tools/bricks-2k26/BANNON_2K26_VICTORY.html` — new brick
- `tools/2k26-entrance-victory/composer-core.js` — generative composer
- `tools/2k26-entrance-victory/build_bricks.py` — brick builder
- `tools/2k26-entrance-victory/brick_tpl/` — brick templates
- `tools/2k26-entrance-victory/proof/` — harness + shoot script
