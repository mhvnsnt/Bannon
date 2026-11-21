# Urban Reign — reference data (not wired into the game yet)

Staged 2026-11-19 by the wrestling full-pull wiring lane. These are the
decoded Urban Reign motion banks, stage data, and tools from western-heart's
teardown — reference for the brawl side of Bannon, not playable content yet.

## What's here

| Path | What it is |
|---|---|
| `anim-banks/ur-general-{normal,30frame,weapon}/` | 829 shared-pool motion clips (342 + 373 + 114), `wh-anim/1` + packed base64-i16 quat rows + skeleton. 21 bones, 60 fps, root `bone_12`. |
| `motion-names/` | 27 proven name-bridge JSONs + phase summaries — the motdatName ↔ clip mapping work. |
| `brutal-fist/ur-banks.json` | 31 per-fighter pmot banks, 1,151 clips, 484 named via `motdatName`. The Bannon bridge file. |
| `stages/` | 7 decoded stages (rooms, meshes, VMD) — back-alley / bar / rooftop / Chinatown / junkyard brawl arenas. |
| `tools/` | The WH-side decoders/converters (`ur_gyu.py`, `ur_bank_convert.py`, stage decoders…). Note: `ur_bank_convert.py` imports `ur_skin_bake` (not staged) and hardcodes another agent's workdir paths — it does not run as-is here. |
| `docs/` | Phase state docs, format docs (PPK, VGS), teardown notes. |
| `INDEX-*.csv` | Missions, models, motion packs, PPKs, textured-model indexes. |
| `models/ROSTER.json`, `textured-models/MANIFEST.json` | Fighter roster + textured-model manifest (indexes only — the 72 GLBs are NOT staged; D10, Mars's call on identities). |

The derived name index lives one level up:
`assets/moves/urban-reign-named-moves.json` (484 named + 667 unnamed).

## What's NOT here, and why

- **`motion/*.gyu` + `gyuindex*.bin`** (raw motion containers, 3.9 MB) —
  the banks above are the converted, usable form of the same data; the raw
  containers stay in western-heart. Re-decode from the ISO there if needed.
- **`brutal-fist/bannonRoster.ts` + `donor-map.json`** — Brutal Fist game
  files, not Bannon data. Only `ur-banks.json` is the Bannon bridge.
- **72 textured GLBs** — not staged. Mars's call (D10: which UR fighters
  become Bannon bodies, and under what identities).

## Why nothing is converted yet

The converter is written — `tools/moves/ur_bank_to_bannon.py` — but it
refuses to run without a bone map, and the map is missing: the staged
`skeleton.json` lists only generic `bone_0..bone_36` names (its `mapping`
field is a one-line note, not a map), and the real map (`MB2NODE` in
`ur_skin_bake.py`) was not staged. The decode path itself is verified:
`--dry-run` decodes every row of all 3 banks (quats unit, frame counts
match). Once the map exists (from the UR GLB node names), conversion is
mechanical: `ur_bank_to_bannon.py --bank <dir> --map <map.json>`.

Open decisions (Mars's call): **D3** which subset first (brawl vs
wrestling priority — the banks are brawl moves, not wrestling moves);
**D4** the 114 weapon clips (Bannon has no weapon system); **D5** names
verbatim vs Bannon-renamed; **D6** stage → Bannon arena mapping (UR stages
fit the Backyard / brawl slot, not the WWE ring slots).
