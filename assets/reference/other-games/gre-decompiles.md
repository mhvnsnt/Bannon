# game-reverse-engineering (GRE) — canonical working-copy home

`mhvnsnt/game-reverse-engineering` is the canonical working-copy home for
teardowns. Its `teardown/` dir (19 entries) holds the decompiled code for
three of the "README-only" western-heart games, plus mirrors and prototypes.
Verified 2026-11-19.

## Fire Pro Wrestling World — `teardown/firepro/` (4,681 files, 47.5 MB)

- Pulled 2026-10-23 with DepotDownloader from the owner's Steam login
  (app 564230, depot 564231, manifest 815089626251854840). Decompiled with
  ilspycmd 8.2.
- `decompiled/Assembly-CSharp/`: **1,792 C# files** (15.5 MB). Index staged:
  `notes/gre-firepro/INDEX-decompiled.csv`.
  - CPU AI: `PlayerController_AI.cs`, `AIParam.cs`, `AIPriorityAct*.cs`,
    `AIOpt_*.cs` (situation tables), `Cpu_Fight.cs`.
  - Match logic: `MatchMain.cs`, `Referee.cs`, `Ring.cs`.
  - Edit mode: `PartsList.cs`, `StatusList.cs`, `Cos_*` (costume edit),
    `SkillIdxTbl.cs`, `ReversalSkillData.cs`, `WazaCraft_*` (move craft).
- `data/`: **2,886 files** (31.9 MB) — `MonoBehaviour/`, `TextAsset/`,
  `csv-utf8/` (51 CSVs), 1,966 `.bytes`, 867 `.json`. Index staged:
  `notes/gre-firepro/INDEX-data.csv`. `SHA256.txt` (287 KB) covers it.
- **Bannon value:** the AI-logic + simulation + creation-depth reference.
  Fire Pro is Mars's model for CPU-vs-CPU watch mode and edit depth. This is
  decompiled source to STUDY and re-implement from (technique, not copy) —
  it is not assets to drop in.
- PULL.md staged: `notes/gre-firepro/PULL.md`.

## Wrestling Empire — `teardown/wrestling-empire/` (93 files, 9.4 MB)

- Pulled 2026-10-23 (full depot, 517 MB). Decompiled with ilspycmd 8.2.
- `decompiled/Assembly-CSharp/`: **88 C# files** (5.9 MB), mostly obfuscated
  class names. Readable: `World.cs` (world/promotions), `Character.cs`
  (wrestler stats/edit), `Scene_Match_Setup.cs` (match variety),
  `Scene_Editor.cs` (editor), `Progress.cs` (career). Index staged:
  `notes/gre-wrestling-empire/INDEX-decompiled.csv`.
- `docs/`: official `Manual.pdf` (2.6 MB), `Modding Guide (Creator).pdf`
  (923 KB), `Modding Guide (User).pdf` (91 KB). The game ships BepInEx mod
  support.
- **Bannon value:** world/career/match-variety design reference; the Manual
  documents the game's own systems in the publisher's words.
- PULL.md staged: `notes/gre-wrestling-empire/PULL.md`.

## Gang Beasts — `teardown/gang-beasts/` (1,439 files + 4 big dumps)

- Source: Steam app 285900, depot 285901 (Windows, owner license). IL2CPP —
  no managed Assembly-CSharp with bodies.
- `dump.cs` (27 MB), `il2cpp.h` (43 MB), `script.json` (81 MB — Ghidra/IDA
  symbol script), `stringliteral.json` (1.8 MB), `DEPOT-FILES.tsv`,
  `FILES-SHA256.txt` (173 KB).
- `decompiled-signatures/`: **1,430 .cs files** (3.3 MB) — signatures and
  offsets, NO method bodies. Key systems: `GB.Game.AI` (CPU brawlers),
  `Actor*`/`Grab*` (ragdoll grab/punch physics), `Costume*`
  (create-a-character). Index staged:
  `notes/gre-gang-beasts/INDEX-decompiled-signatures.csv`.
- NOT done: asset-bundle export (models/animations) with AssetRipper/UnityPy
  (box disk at the 8 GB floor); Ghidra decompile of AI/physics bodies.
- **Bannon value:** ragdoll grab/punch physics technique + CPU brawler AI
  structure. Signatures only — bodies need the Ghidra pass on the Oracle VM.
- PULL.md staged: `notes/gre-gang-beasts/PULL.md`.

## WWE 2K19 mirror — `teardown/wwe2k19/`

- Same batch-1 content as western-heart (`FILES-SHA256.txt` identical,
  193,352 bytes): `extracted/` with ch/edit/ingame. This is the GRE mirror;
  western-heart is the copy staged here (`wwe2k19/`). Do not pull twice.

## Def Jam + Urban Reign prototype — docs only

- `teardown/def-jam-fight-for-ny/`: INVENTORY.md, SYSTEMS.md, `data/`
  (payload-manifest.txt, wh-teardown-index.txt) — index pointers, no game
  data. Staged: `notes/gre-def-jam/`.
- `teardown/urban-reign-prototype/`: INVENTORY.md, SYSTEMS.md, `data/`
  (base DVD contents listings + prototype-7z-listing.txt). Staged:
  `notes/gre-urban-reign-prototype/`.

## Other GRE teardown dirs (not wrestling)

`castle-crashers`, `double-dragon-gaiden`, `dragon-ball-gt-transformation`,
`dragons-crown`, `marvel-cosmic-invasion`, `nioh`, `pakchunk0`,
`tekken7-steam`, `tkdata`, `tmnt-shredders-revenge`, `yakuza-0`,
`yakuza-kiwami` — not inventoried (out of scope for this lane).
