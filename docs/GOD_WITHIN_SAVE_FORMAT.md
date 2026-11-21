# God Within — Save Format v2 (per-character, Skyrim-modelled)

**Status: v1 wired — 2026-11-20.** Engine brick `BANNON_GODWITHIN_SAVES` (v1.0.0) in
`BANNON_v150.html` + `BANNON_v150.src.html`. Storyline data in
`assets/data/godwithin/storylines.json`. Headless harness: **95/95 pass**
(`tools/godwithin-saves/harness.cjs`).

**What this is:** every person in God Within gets their OWN storyline, progression, and
save files — the way Skyrim/Bethesda games save. In Skyrim each character has their own
`.ess` save files (`Save <n> - <CharacterName> <Location> <Level> <Playtime>.ess`) and
the load menu groups saves by character. Bannon does the same thing in the browser:
one save document per character per slot, plus an index that is the load menu.

**What this extends:** PR #186 (`BANNON_GODWITHIN_WE_DW`) shipped one global save,
`bannon_godwithin_v1` — gauge, form, gauntlet, symbols, houses, vehicles. This brick
does NOT build a second save system. It extends that one: the v1 key is **migrated**
into the new system (imported into the active character's slot 0, carried verbatim in
the change table) and left in place, so the WE_DW brick keeps working until its own
v2-aware update. There is exactly one save system: v2.

**Original code, studied references.** Everything in the brick is Bannon's own original
code. The Bethesda material is format reference only — studied, never copied, and no
Bethesda game files ship here. BAE (no licence) was reference only; nif.xml (GPL-3.0)
is study-only for a closed product; xEdit (MPL 2.0) is a format reference. See
`godwithin-sources/PROVENANCE.md` for the licence verdicts.

## 1. The Bethesda model (the reference)

Sources, all in `~/workspace/godwithin-sources/sources/bethesda/` unless noted:

| Source | What it documents | Evidence |
|---|---|---|
| `uesp/Skyrim_Mod_Save_File_Format.txt` | The `.ess` file: magic `TESV_SAVEGAME`, header (version, saveNumber, playerName, playerLevel, playerLocation, gameDate, playerRaceEditorId, playerSex, XP, filetime, screenshot size), screenshot data, plugin info, file location table, global data tables, change forms, formID array, visited worldspaces | FETCH-VERIFIED (Wayback snapshot, 54 KB HTML + text) |
| `uesp/records/QUST.txt` | Quests: INDX stages, QSDT log entries (complete/fail flags), QOBJ objectives, QSTA targets, ALST/ALLS aliases, DNAM quest types, CTDA conditions | FETCH-VERIFIED |
| `uesp/records/PACK.txt` | AI packages: PSDT schedule (month/day-of-week/date/hour/duration), procedure trees, CTDA conditions, package flags | FETCH-VERIFIED |
| `uesp/records/CELL.txt`, `WRLD.txt` | Cells (interior/exterior, persistent refs) and worldspaces (cell grids, parent/child worlds) | FETCH-VERIFIED |
| `uesp/records/NPC.txt` | Actors: AI data, package lists, factions, outfits, stats | FETCH-VERIFIED |
| `uesp/records/DIAL.txt`, `INFO.txt` | Dialogue topics and branches/responses | FETCH-VERIFIED |
| `uesp/Skyrim_Mod_Mod_File_Format.txt` | ESP/ESM/ESL plugin format: TES4 header, record types, groups, fields | FETCH-VERIFIED |
| `uesp/ck-data-file.txt`, `ck-usage.txt` | Master/plugin files, FormIDs, load order; AI packages in practice (named `FactionActivityStartxDuration`, priority ordering, sandbox radius 512) | FETCH-VERIFIED |
| `xedit/Core/wbDefinitionsTES5.pas` | Complete Skyrim record definitions in code — the authoritative format reference; the UESP pages are the prose version of this | FETCH-VERIFIED |
| `xedit/Core/wbDefinitionsTES4/ TES3/FO3/FNV/FO4/FO76/SF1.pas` | Oblivion / Morrowind / Fallout 3 / New Vegas / 4 / 76 / Starfield definitions — the same record family across games | FETCH-VERIFIED |
| `fo4docs/ba2-archives.html` | BA2 archives (Fallout 4): BTDX header, GNRL/DX10/GNMF types | FETCH-VERIFIED |
| `xedit/Core/wbBSA.pas`, `wbBSArchive.pas` + `BSArch*` | BSA archive read/write + browser/packer | FETCH-VERIFIED |

The `.ess` model in one paragraph: a save is a **header** (who you are, where you are,
when it is, how long you have played, a screenshot), a **plugin list** (what content
was loaded — the game warns on load if any of it is missing), **global data tables**
(misc stats, player location, globals, weather, and type 107 Quest Static Data), and
**change forms** — per-record deltas against the base game data, each with change flags
saying what changed (type 8 is the QUST change form: quest stages). The base game data
never changes; the save only records what is different.

## 2. The Bannon mapping

Every `.ess` piece has a Bannon equivalent. Where Bannon differs, the difference is
labelled and the reason is given.

| Skyrim `.ess` | Bannon v2 save | Notes |
|---|---|---|
| One `.ess` file per save, named with the character | One localStorage doc per slot: `bannon_godwithin_v2:<charId>:slot<N>` | The browser has no files; a localStorage key is the file. Same one-save-per-document rule. |
| Load menu grouped by character | `bannon_godwithin_v2:index` — `{ chars: { <charId>: { name, slots: { <slot>: meta } } } }` | The index IS the load menu. Slot meta is the row: character, level, location, game date, playtime, save number, current quest. |
| `magic` = `TESV_SAVEGAME` | `magic` = `BANNON_GODWITHIN_SAVE` | Same role: prove the doc is what it claims to be. |
| `version` (9 LE / 12 SE) | `format: 2` | v1 was the PR #186 global key; v2 is per-character. |
| `saveNumber` (running counter) | `header.saveNumber` (from `index.saveCounter`) | Same: a global counter across all characters, so save numbers never collide. |
| `playerName`, `playerLevel` | `header.charName`, `header.level` | Level from `BANNON_RPG` when present, else 1. |
| `playerLocation` | `header.location` (place id) + `header.locationName` | From `BANNON_LIFE.here()`. |
| `gameDate` | `header.gameDate` (`Day <n> <clock>`) | LIFE day + clock string. |
| `playerCurExp` / `playerLvlUpExp` | `global.xp`, `global.level` | From RPG when present. |
| `filetime` | `header.filetime` (real timestamp) | Same role. |
| `shotWidth`/`shotHeight` + screenshot data | `header.shotWidth`/`shotHeight`/`screenshot` (currently `0`/`0`/`null`) | **Reserved, not yet filled.** The slot is in the format so a future capture (canvas thumbnail at save time) lands without a format bump. |
| Plugin info (which plugins were loaded) | `plugins: [{ name, version }]` — the loaded bricks | Same role, same warning: a load refuses (unless forced) when a save-time brick is missing or a different version. |
| Global data type 0 (Misc Stats), 3 (Globals) | `global`: money, day, clock, needs, stats, wins/losses, titles, week, morale, physical | A readable summary of the character's state, for the save list and for tools. |
| Global data type 107 (Quest Static Data) | `quests`: one entry per quest, see §5 | The full per-character storyline state. |
| Global data type 1 (Player Location), 100+ (process/combat) | `world`: place, NPCs (position + schedule package), relationships, rivalries, visited places, contracts | The readable world summary. NPC schedules follow the PACK model (§6). |
| Change forms (per-record deltas + change flags) | `changes`: verbatim snapshots of the module keys | **The one deliberate difference.** Skyrim stores deltas; Bannon stores the whole module state verbatim (`bannon_universe_v1`, `bannon_life_v1`, `bannon_story_v1`, `bannon_stats_v1`, `bannon_godwithin_v1`). Bigger saves, exact restore — no delta-merge code to get wrong, and a load is a plain key restore. A `null` entry means the key did not exist at save time, so the load removes it. |
| `visitedWorldspaceArray` | `world.visited` | Place ids the character has been to. |
| — (Skyrim has no checksum) | `checksum` (FNV-1a over the doc) | **Bannon addition.** `.ess` files live on a disk the game owns; Bannon saves live in localStorage where anything can edit them. A load refuses a doc whose checksum fails. |
| Autosaves / quicksave | Slots `auto` + `quick` alongside manual slots `0`–`9` | Autosave fires on roam stop and on character switch. Quicksave is the banner button. |

## 3. Slots

- **10 manual slots per character** (`0`–`9`). Skyrim allows unlimited saves; the
  browser's localStorage budget (~5 MB per origin) is the constraint, and 10 slots ×
  5+ characters is already generous. Each save is typically a few KB (the change table
  is the bulk — the universe state).
- **`auto`** — autosave. Written when a roam ends (`BANNON_GODWITHIN.stop`) and when
  the active character switches (the outgoing character is autosaved first).
- **`quick`** — quicksave. The `QUICK SAVE` button in the God Within banner.
- **Load = restore + reload.** Loading a slot writes every key in the change table
  back verbatim, restores the live quest state and the playtime base, then reloads the
  page so every module re-reads its key fresh. Skyrim loads rebuild the engine state
  from the file; Bannon does the same, and a reload is the honest way to do it in a
  page where a dozen modules hold in-memory state. (In the headless harness the reload
  is skipped with `{ reload: false }` and the restored keys are asserted directly.)
- **Delete** removes the slot key and its index entry. Deleting the last slot for a
  character removes the character from the index. Deletion asks for confirmation in
  the panel; there is no undo.

## 4. Migration from v1

On the first roam start after this brick loads, `migrateLegacy()` runs once:

1. If `bannon_godwithin_v1` (the PR #186 save) exists and the active character has no
   v2 saves yet, the legacy state is imported into that character's **slot 0** — a
   normal v2 save whose change table carries the legacy key verbatim, so gauge, form,
   gauntlet progress, Evil Symbols, houses, vehicle, contracts, daemon heat and
   camType all survive.
2. The migration flag (`bannon_godwithin_v2:migrated`) records the import so it never
   runs twice.
3. The legacy key is **left in place** — `BANNON_GODWITHIN_WE_DW` still reads it, and
   removing it would strand any build that has the WE_DW brick without this one.

If the character already has v2 saves, or there is no legacy save, migration does
nothing. The v1 key is never treated as a second save system.

## 5. The storyline engine (Skyrim QUST in Bannon form)

Each person gets their own God Within storyline — a quest in the QUST sense. The
engine is character-agnostic: any roster member or created character can own quests;
the five seeded storylines are the first set, and the full-roster content is a
follow-up that only needs new defs (no engine changes).

| Skyrim QUST | Bannon storyline |
|---|---|
| QUST record (EDID, FULL name, DNAM type) | Quest def: `{ id, charId, title, type }` — `type` is `main`/`side`/`misc`, the DNAM quest-type values in plain words |
| INDX stage (journal index) | Stage `{ index }` — Skyrim convention, tens: 10, 20, 30… |
| QSDT log entry + CNAM journal text | `log` — the journal entry shown when the stage starts. Book lines are quoted verbatim (source cited in the data file); canon lines paraphrase `docs/NUMBERED_WIRING.md` §5 |
| QOBJ objective + NNAM text | Objective `{ id, text, count?, target? }` — `count` is a counted objective (talk to 3 people); `target` is a place/NPC alias |
| QSTA quest target (alias) | Objective `target` resolved through the quest's aliases |
| ALST/ALLS aliases | `aliases: { QuestGiver, Location, Rival, ... }` — named roles bound to NPCs/places, substituted into text the way Skyrim substitutes `<Alias=Location>` |
| CTDA conditions on a stage | `gates: [{ type, ... }]` — `stat` (min stat), `wins`, `level`, `rivalry` (min heat with someone), `quest` (another quest's stage/status). A gate whose data source is absent is treated as MET with `skipped: true` — a gate you cannot check cannot block you, so a missing module never soft-locks a quest. An unknown gate type fails closed. |
| QSDT complete/fail flags | `completesQuest: true` on the final stage — the quest completes when that stage's objectives are all done (not on arrival; the finale still has to be played) |
| Stage script fragments (QF_ scripts) | `choices` + completion effects — a stage can offer a branch (`{ id, text, nextStage }`); choosing records the choice in the save and advances to the branch target. Quest completion grants 500 XP via `BANNON_RPG` when present. |

Engine API (all on `window.BANNON_GODWITHIN_SAVES`):
`registerQuest(def)` / `questsFor(charId)` / `startQuest` / `questState` /
`advanceQuest` / `completeObjective` (counted objectives track `n/m`; completing a
stage's last objective auto-advances, unless the stage branches on a choice) /
`choose` / `currentObjectives` / `journal` (all log entries in order, choices marked)
 / `storylineProgress` / `gatesMet` / `checkGate`.

Quest state lives in the session while you play and is snapshotted into every save
(`quests` section), so a load restores exactly where each storyline was — stage,
objectives done, counts, choices made, journal, aliases, flags.

### The five seeded storylines (`assets/data/godwithin/storylines.json`)

| Quest | Character | Title | Stages | Branch |
|---|---|---|---|---|
| `mq_marquis_limbo` | Marquis (default lead) | Life in Limbo | 10 Arrival → 20 The Crew → 30 Potential to Destiny → 40 The Destruction → 50 The Drop → 60 The Architect | Claim the throne / Burn it all down / Reject the premise (Book 7: "She expected him to claim the throne or burn it, but she didn't expect him to completely reject the premise of the game.") |
| `mq_spangled_trial` | Perk Spangled | The Olympian's Trial | 10 The Medal → 20 Gatekeeper → 30 Purity or Corruption → 40 The Trial → 50 Gold Standard | Purity (win clean) / Corruption (break him down by any means) |
| `mq_stonecore_break` | Stone Core | Break the System | 10 The Script → 20 The Pushback → 30 Walk Beside Me → 40 The System Breaks | — |
| `mq_damme_show` | O. Godd Damme | The Whole Show | 10 Where He Isn't Supposed to Be → 20 Catch Him → 30 Side Bouts → 40 The Whole Show | — |
| `mq_wildebeest_mirror` | Wildebeest | The Mirror | 10 The Stampede → 20 The Wall → 30 Last, Don't Win → 40 The Mirror Match → 50 Beast Mode | — |

Canon rule, enforced in the data file: journal entries marked `book` quote Mars's
Off The Top Rope texts verbatim (file + line cited — Books 1 and 7). Entries marked
`canon` paraphrase `docs/NUMBERED_WIRING.md` §5 (God Within roles) or the roster
bios. The four Numbered characters are game-only and do not appear in the book texts
by name, so their storylines are built from the wiring doc and the bios, not the
books. Objectives are gameplay, not story claims — they never invent canon.

The brick carries a compact copy of the five defs inline (stage indexes, objectives,
gates, choices — enough to run with zero fetch). The JSON file is canonical and holds
the full journal text; the brick fetches it when the browser can, so the panel shows
the real book lines. The harness asserts the two agree on quest ids, charIds, stage
indexes, objectives, and choices.

## 6. World state (the PACK model)

Skyrim saves NPC state through packages: every NPC carries an ordered package list,
the top package wins for its time window (PSDT: start hour + duration), conditions
gate packages, and idle/sandbox packages fill the gaps. Bannon's populated world
already follows this model — `BANNON_LIFE.whereIs` resolves an NPC's current schedule
block by time of day (NIGHT→home, MORNING→work/home, MIDDAY→food/work,
AFTERNOON→work/gym, EVENING→food/hang). The save records, per NPC:

```json
{ "name": "RIVAL", "x": 3, "z": -2, "place": "ARENA1", "package": "AFTERNOON" }
```

— position (the CELL persistent-ref equivalent) plus the active schedule package
(the PACK equivalent). Relationships (`BANNON_STORY` rel), rivalries
(`BANNON_UNIVERSE` rivalry graph), visited places, and contracts ride in the same
`world` section. This section is the readable summary; the exact restore comes from
the `changes` table (§2).

## 7. The other Bethesda files (what else is necessary, and where it is)

The task asked for the other necessary Bethesda/Skyrim/Fallout files, straight from
the commercial games + source files. The sourcing phase 1 pull
(`~/workspace/godwithin-sources/`, 88 MB) already has them; this build uses them as
reference and wires the save/quest/world-state model from them. Nothing below was
re-pulled here except the Save File Format page (§1).

| File / format | Where it is | Used for | Licence |
|---|---|---|---|
| BSA archives (v103/v104/v105) | `xedit/Core/wbBSA.pas`, `wbBSArchive.pas`, `BSArch*`; `uesp/Skyrim_Mod_Archive_File_Format.txt` | The asset pipeline for any Bethesda-sourced world assets | MPL 2.0 (xEdit) |
| BA2 archives (Fallout 4) | `fo4docs/ba2-archives.html` | Same, Fallout 4 side | CC BY-SA 4.0 |
| NIF meshes (all versions incl. Skyrim SE 20.2.0.7) | `bethesda/niftools/nif.xml` | Mesh pipeline | GPL-3.0 — study-only |
| BAE extractor (second BSA implementation) | `bethesda/bae/` | Reference only | No licence — never ship its code |
| Record defs, all Bethesda games | `xedit/Core/wbDefinitions*.pas` | The format authority for every record type in §1 | MPL 2.0 |
| String tables (.STRINGS/.ILSTRINGS/.DLSTRINGS) | `uesp/Skyrim_Mod_String_Table_File_Format.txt` | Dialogue text model | — |
| Papyrus quest-scripting reference | **Not pulled** | The storyline engine's `choices`/completion effects are the Bannon equivalent of quest stage fragments; a Papyrus pull is a follow-up if scripted quest logic is ever needed | — |
| Whole game installs (Skyrim/Fallout data) | **Not pulled, deliberate** | 6–30+ GB each; Skyrim is not in Mars's Steam library, so any asset pull is a purchase decision. The format + tools + docs are sufficient for the save/quest/world model | — |

Fallout note: Fallout 3 / New Vegas / 4 saves are the same family (header + plugin
list + global data + change forms; Fallout 4's `.fos` is the direct descendant of
the `.ess` layout), and xEdit's `wbDefinitionsFO3/FNV/FO4.pas` cover their record
sets. Skyrim's `.ess` is the worked reference here because its format is the best
documented; a Fallout-specific save doc is a follow-up if a Fallout-side feature
ever needs one.

## 8. A save, in full (abridged example)

```json
{
  "magic": "BANNON_GODWITHIN_SAVE", "format": 2, "slot": "0", "charId": "marquis",
  "header": { "saveNumber": 7, "charId": "marquis", "charName": "Marquis", "level": 3,
    "location": "ARENA1", "locationName": "Arena", "gameDate": "Day 3 14:30",
    "playtimeMin": 42, "filetime": 1795264800000,
    "shotWidth": 0, "shotHeight": 0, "screenshot": null },
  "plugins": [ { "name": "BANNON_GODWITHIN_SAVES", "version": "1.0.0" },
    { "name": "BANNON_GODWITHIN_WE_DW", "version": "1.0.0" } ],
  "global": { "money": 500, "day": 3, "clock": "14:30",
    "needs": { "energy": 80, "hunger": 80, "mood": 80 },
    "stats": { "strength": 70, "technique": 55 }, "level": 3, "xp": 1200,
    "wins": 1, "losses": 1, "week": 2 },
  "quests": { "mq_marquis_limbo": { "questId": "mq_marquis_limbo", "charId": "marquis",
    "stage": 40, "stagesDone": [10, 20, 30], "objectivesDone": ["reach_arena", "talk_crew"],
    "choices": [], "log": [ { "stage": 10, "text": "Marquis Deshaun Whitacre stepped out of his beat-up sedan…" } ],
    "aliases": { "QuestGiver": "Marquis", "Location": "ARENA", "Rival": "Onyx" },
    "status": "active" } },
  "world": { "place": { "id": "ARENA1", "name": "Arena", "role": "ARENA" },
    "npcs": [ { "name": "RIVAL", "x": 3, "z": -2, "place": "ARENA1", "package": "AFTERNOON" } ],
    "relationships": { "RIVAL": 5 }, "rivalries": { "Marquis::Stone Core": 12 },
    "visited": ["HOME", "ARENA1"], "contracts": [ { "promo": "Bannon Wrestling", "weeks": 26 } ] },
  "changes": { "bannon_universe_v1": "{…verbatim module state…}",
    "bannon_life_v1": "{…}", "bannon_story_v1": "{…}", "bannon_stats_v1": "{…}",
    "bannon_godwithin_v1": "{…}" },
  "checksum": "9f2c41a0"
}
```

## 9. Limits — what v1 does NOT claim

1. **No screenshot in the save yet.** The header reserves the slot (§2); a canvas
   thumbnail capture at save time is follow-up work.
2. **No live-game verification.** The brick is verified headless (95/95) against
   stubs mirroring the real engine signatures — not yet played in the live game.
   The panel is a browser-only surface (the harness stubs the DOM). Live verification
   (save, quit, load, switch characters, finish a storyline stage) is owed before any
   claim that it plays right.
3. **Full-roster storylines are content, not engine.** The engine supports any roster
   member today (`registerQuest` + `questsFor`); only the five seeded storylines
   exist. The rest of the roster's storylines are a content follow-up.
4. **The change table is verbatim, not deltas.** Saves are bigger than Skyrim's
   change-form model (§2). If localStorage pressure ever shows up, the follow-up is
   delta storage — the format version field exists for exactly that kind of bump.
5. **WE_DW still owns its own key.** Until the WE_DW brick gets a v2-aware update,
   it reads `bannon_godwithin_v1` directly; the saves brick flushes it (`W.save()`)
   before every snapshot and restores it on load, so the two stay in sync through the
   change table. A load reloads the page, so WE_DW re-reads its key fresh.
6. **Roster-select drives the character switch.** `setActiveChar()` is the API the
   Island/roster-select lane calls when the player picks who to be in God Within
   (stream 2 of this program). Until that lane lands, the active character comes from
   `BANNON_LIFE.me` / `CAREER_ME` / the player fighter, and the panel's character
   dropdown switches between characters that already have saves.

## API (window.BANNON_GODWITHIN_SAVES)

`VERSION`, `FORMAT`, `MAGIC`, `INDEX_KEY`, `LEGACY_KEY`, `MAX_SLOTS`,
`enabled`/`setEnabled`,
`activeChar`/`setActiveChar`/`resolveCharId`/`charName`/`currentPlayerName`/`playtimeMin`,
`saveSlot`/`loadSlot`/`readSlot`/`deleteSlot`/`listSlots`/`listCharacters`/`loadIndex`,
`autosave`/`quickSave`/`quickLoad`, `migrateLegacy`/`verifyDoc`,
`questDef`/`registerQuest`/`questsFor`/`startQuest`/`questState`/`advanceQuest`/
`completeObjective`/`choose`/`currentObjectives`/`journal`/`storylineProgress`/
`gatesMet`/`checkGate`,
`panel`/`togglePanel`/`renderPanel`, `status`,
`data` (questDefs, moduleKeys).

Kill switch: `window.BANNON_GODWITHIN_SAVES_ENABLED = false`.
