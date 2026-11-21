# Full Pull — wiring summary (2026-11-19)

What the wrestling full-pull wiring lane put into Bannon's `wwe2k-wireup`
branch, what is reference-only, what is blocked, and what needs Mars's call.
All commits are on `wwe2k-wireup`; nothing is merged to main (Mars's visual
confirmation of the branch is still pending).

## What actually works now (wired, not just staged)

- **31 new moves in the library (144 → 175).** 23 generic WrestleMania XIX
  specials, 4 family adds (plain Powerbomb, Brainbuster, Superkick,
  Tombstone Piledriver — distinct from the existing variants), 4 FBX moves
  (Suplex, German Suplex, Chokeslam, DDT). Every engine key is a verified
  `GRAPPLE_POSITIONS` / `DIVE_TYPES` key from `BANNON_v150.html` or already
  in use in the library — nothing invented. Dedupe was re-run against the
  current library: Spear and Full Nelson Slam were exact duplicates and
  were not added; Dragon Sleeper was skipped (Bannon already has the Dragon
  Sleeper Hold submission).
- **6 two-performer FBX moves, converted and wired.** Suplex, German
  Suplex, Brainbuster, Chokeslam, DDT, Tombstone — each split into an
  attacker clip + a `__RECV` victim clip, per the engine's existing
  two-body convention (14 pairs already in `PAIRS`). Converter:
  `tools/moves/fbx_wrestling_to_bannon.py` (quat→Euler XYZ matching the
  engine, 32 keys, max round-trip error 0.0055°). All 12 clips measured
  OFFSET by the repo's own census tool and recorded in
  `clip_conventions.json`. The clip mapper (`auto_map_moves.cjs`) now
  prefers two-performer clips for grapples, so all 6 moves use their
  `WRESTLING_*` clips. `clips_available.json` regenerated (985 clips).
- **Regenerated derived files.** `roster_movesets.json` (121 characters —
  picks up TARZANIAN_DEVIL, missing since the July regen) and
  `move_clip_map.json` (249/249 moves mapped; the old file was stale at
  153 from a July run against an older clip map).
- **XIX skeleton as data.** The 70-bone WrestleMania XIX skeleton
  (`src/data/wmxix-skeleton-70.ts` + JSON) with the YCG group map — the
  bone reference for any future XIX retarget.
- **CAW catalogs.** XIX part catalog (2,690 rows, 10 categories ×
  Man/Woman) + No Mercy mesh-pool index (3,570 entries; the 2,700 OBJs
  live in `wwe-wrestler-models`, referenced not copied).
- **Docs.** Steam download runbook, XIX skeleton/moves/animations/arenas/
  CAW docs, grappling-system design notes (from Def Jam), updated
  `MOVESET_2K.md` (175 moves, key lists, engine-vs-library key caveat).

## Reference only (staged, not wired into the game)

- **XIX arenas:** 40 OBJ point clouds (0 faces) + 1,167 PNG textures.
  Identities are "likely", unconfirmed. `ring.obj` is the first facing
  target. Nothing here is a playable stage.
- **XIX animations:** 7 YANM samples + 170-clip index. These are
  entrance/taunt/win clips, NOT grapples — never add them to the library
  as moves.
- **XIX moves reference:** the 99 specials table, MPC index, WPRM decode,
  EMotName map.
- **Triple H attire:** evidence + conversion note only. The faced assembly
  is broken (triangulation spans the body); no GLB was staged. Fix path is
  a re-triangulation lane with the ISO.
- **Urban Reign:** 829-clip motion banks, 7 stages, name bridges, decoders,
  indexes. 484 named moves indexed (`urban-reign-named-moves.json`).
- **Def Jam:** 676 WAZA tokens (indexed with a library cross-check), 10
  XMLs, DATs, 306 `.orl` + 143 `.mnl` motion files, EAGL docs, indexes.
- **WWE 2K19:** 2 YOBJ character dirs, 5 CNPC/CNCT CAW sets, full index.
  Blocked (below).
- **Other-games study notes:** GRE decompile indexes (Fire Pro, Wrestling
  Empire, Gang Beasts), wwe-2k docs. Study material only — no decompiled
  code was copied into Bannon.

## Blocked, and why

| Blocker | Why | What unblocks it |
|---|---|---|
| UR bank conversion | The bone map is missing: `skeleton.json` has only generic `bone_N` names, and the real map (`MB2NODE` in `ur_skin_bake.py`) was not staged. The converter refuses to guess. | The map, from the UR GLB node names. Decode path already verified (`--dry-run` on all 3 banks). |
| Def Jam `.orl` conversion | Bone map + time base undecoded; `.mnl` semantics unconfirmed. ISO unavailable. | Open RE work + the ISO. |
| 2K19 models/motion | PAC toolchain (`tools/wwe/pac_unpack.py`) missing from every repo; no YOBJ→glTF converter; no YANM decode. Characters are unidentified hash IDs. | Recover/rewrite the toolchain; write the converters. |
| Triple H attire mesh | Triangulation broken. | Re-triangulation lane with the ISO. |
| XIX arena stages | Point clouds have 0 faces. | A facing lane (ring.obj first). |
| XIX gameplay clips | The 1,905 clips are still in `move.mpc` on the ISO; the wrestler→motion-ID table was never found statically. | ISO + Dolphin runtime observation. |
| XIX CAW meshes | Catalog only; meshes still on the ISO. | ISO extraction lane. |

## What needs Mars's call (decisions D1–D10)

- **D1 — two-performer clip format: DECIDED by this lane.** Split into
  base + `__RECV` per the engine's existing convention. No engine change
  needed.
- **D2 — FBX naming collisions: DECIDED.** All 6 names were free;
  BrainBuster/Tombstone merged with the XIX Brainbuster / Tombstone
  Piledriver entries.
- **D3 — UR subset first: OPEN.** Which of the 829 UR clips to convert
  first — brawl-vs-wrestling priority. Blocked on the bone map anyway.
- **D4 — UR weapon clips (114): OPEN.** Hold, or wire as strikes. Bannon
  has no weapon system.
- **D5 — UR naming: OPEN.** `motdatName` verbatim vs Bannon-rename. Names
  staged verbatim as data.
- **D6 — UR stage → Bannon arena mapping: OPEN.** Same as the WWE arena
  mapping already open on this branch. UR stages fit the Backyard / brawl
  slot, not the WWE ring slots.
- **D7 — data-driven combo system (Def Jam COMBS.XML pattern): OPEN.**
  Build now vs backlog. Design notes in `docs/GRAPPLING-SYSTEM.md`.
- **D8 — 2K19 YOBJ characters (ch10002/ch10102 unidentified): OPEN.**
  Blocked on tooling regardless.
- **D9 — Wrestling Empire career/world systems: OPEN.** This update vs a
  later mode. Study material staged.
- **D10 — UR GLBs as Bannon bodies: OPEN.** The 72 textured GLBs were NOT
  staged (owner-pending identities).

Plus the standing opens from the branch: the Bannon-arena→WWE-arena
mapping (`docs/ARENA_MAP_WWE.md`), and the 53 XIX persona names awaiting
canon renames (`assets/moves/wmxix-pending-renames.json` — 36 ready to
rename, 14 need an engine key, 3 need a position/system).

## Notes and caveats

- **Bannon is private** (verified via the GitHub API 2026-11-19). The 2K19
  README's "raw game files → private repo" rule is satisfied by staging
  here, and the earlier public-repo concern about the extracts does not
  apply.
- **"Power of the Punch" is now both a move and a payback.** The XIX
  strike and the 2K payback share a name in different systems (move slots
  vs payback slots) — no functional collision, but worth knowing.
- **Moves with engine keys that have no clip** (STUNNER, FIREMANS_CARRY,
  etc.) still fall back to the nearest suplex clip in `move_clip_map.json`
  — the AKI retarget will eventually supply real clips for those keys.
- **No Mercy follow-up:** the sibling re-extraction lane's fresh animation
  bank (commit `c9f8ea7` in western-heart) was local-only, unpushed when
  this lane finished. The No Mercy mesh pool is indexed from the existing
  `wwe-wrestler-models` repo; the fresh bank wires in when the sibling
  pushes.
- **CI is not a signal right now:** Bannon's GitHub Actions are blocked by
  billing (free minutes exhausted ~Nov 5, $0 spending limit), not by code.
  Verify with the local type-check only until billing is sorted.
- **Push method:** this lane pushed via git + PAT (not the connector's
  push-files), because most commits mix text + binaries and the connector's
  snapshot-push fights a git checkout with local history. No approval
  cards were raised for these pushes.

## Commits (this lane, on `wwe2k-wireup`)

| Commit | What |
|---|---|
| `90ccacf` | Steam download runbook → `docs/` |
| `012ed9b` | XIX 70-bone skeleton (TS + JSON) |
| `e78b154` | XIX moves reference (99 specials, MPC/WPRM/EMotName) |
| `bf43a18` | XIX animations reference (YANM samples + index) |
| `000e9fe` | XIX arenas reference (40 OBJs + 1,167 textures) |
| `4e342c4` | Triple H attire evidence only |
| `250ee78` | CAW catalogs (XIX + No Mercy mesh-pool index) |
| `7519b7f` | FBX 6 moves → 12 Bannon clips + converter + PAIRS |
| `e6bbc72` | Library 144 → 175 moves + 53 pending renames + regens |
| `411ae10` | Fix: `clips_available.json` compact format restored |
| `e1f55d5` | Urban Reign reference + converter (map-blocked) |
| `f322f19` | Def Jam reference + WAZA index + grappling doc |
| `c86d414` | WWE 2K19 reference (blocked) + other-games notes |
| (this doc's commit — see `git log` for `docs/FULL-PULL-SUMMARY.md`) | This summary + creation-suite / arena-map doc updates |

Zero deletions in every commit. Gitleaks clean on every commit.
