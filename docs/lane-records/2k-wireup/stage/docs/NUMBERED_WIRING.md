# The Four Numbered Characters — Wiring Guide

Plain-language guide to the four NEW game-only characters: Perk Spangled, Stone Core,
O. Godd Damme, and Wildebeest. They are the **Numbered** group (also called **On-Engine**)
— game-only characters who DO run on the numerology engine, because each one is based
on a real person and their numbers were worked out from that real person's real birth
data. (The OLD game-only group — Onyx + CIPHER/ECHO/HOLLOW/STATIC — runs off the engine.
That rule still belongs to them only.)

Source of truth for everything here: `canon/godwithin/numbered_roster.md` (Mars-approved
2026-11-18). Names are Mars's own words, spellings as given — Stone Core, NOT Stone Cold;
O. Godd Damme = O. + G-O-D-D + D-A-M-M-E.

## The four, in one line each

| Character | Nickname | Style | Numbers (Life Path / Expression / Soul Urge) |
|---|---|---|---|
| Perk Spangled | The Olympian | Olympic technical / suplex machine | 9 / 5 / 1 |
| Stone Core | The Rebel | Anti-authority brawler | 5 / 7 / 1 |
| O. Godd Damme | The Whole Show | High-flyer / daredevil | 2 / 7 / 9 |
| Wildebeest | The Stampede | Powerhouse / charge | 3 / 22 / 7 |

## The models — which file goes to whom

Each character has a No Mercy model (a `.glb` file) in the wrestling-game repo. All four
source files were verified to exist on 2026-11-18 (sizes below are the real file sizes).

| Character | Source (wrestling-game repo) | Size | Copy lands here first (raw drop-in) | Finished rigged model lives here |
|---|---|---|---|---|
| Perk Spangled | `models/wwf-no-mercy/kurt_angle/kurt_angle_1.glb` | 138,352 bytes | `assets/models/dropins/PERK_SPANGLED.glb` | `assets/models/PERK_SPANGLED_rigged.glb` |
| Stone Core | `models/wwf-no-mercy/steve_austin/steve_austin_1.glb` | 135,404 bytes | `assets/models/dropins/STONE_CORE.glb` | `assets/models/STONE_CORE_rigged.glb` |
| O. Godd Damme | `models/wwf-no-mercy/rob_van_dam/rob_van_dam_1.glb` | 137,220 bytes | `assets/models/dropins/O_GODD_DAMME.glb` | `assets/models/O_GODD_DAMME_rigged.glb` |
| Wildebeest | `models/wwf-no-mercy/rhino/rhyno_1.glb` (note: "rhyno" spelling) | 136,296 bytes | `assets/models/dropins/WILDEBEEST.glb` | `assets/models/WILDEBEEST_rigged.glb` |

File names follow Bannon's own naming rule (see `assets/models/CANON_MODELS.md`):
UPPERCASE, underscores, one file per character — like `CAIN_ELIAS_ring.glb` and
`HALL_NIGHTER.glb`. The `_rigged` suffix is what the auto-rig tool produces
(see `docs/CREATION_SUITE.md`).

### The binary copy step — handled separately, NOT by this pass

**The four `.glb` files were NOT copied or pushed in this pass, on purpose.**
The GitHub connector only accepts text files — it cannot push binary files like
`.glb` models. The parent agent handles the binary copy separately (4 files,
about 135 KB each, wrestling-game repo → Bannon `assets/models/dropins/`).
Everything in this pass is the work AROUND the binaries — the data, the roster,
the manifest, the movesets, this doc — with the target paths already written in,
so the copied files drop straight into place.

### The auto-rig step — the models cannot move yet

The No Mercy GLBs are **unrigged**: they are a single solid shape in a fixed pose,
with no skeleton inside. A wrestler with no skeleton cannot walk, wrestle, or be
posed — it would just stand there like a statue. After the copy, each file goes
through Bannon's drop-in → auto-rig flow (see `docs/CREATION_SUITE.md`):

1. Raw file sits in `assets/models/dropins/<NAME>.glb` (the copy step above).
2. Run the rigging tool: `HF_TOKEN=… python3 tools/unirig/batch_rerig.py --dropins`
   (needs the UniRig GPU — this is a tool step, it cannot run in the browser).
3. The tool builds a real skeleton with smooth skin weights, renames the bones to
   the engine's bone map, and banks the finished file as
   `assets/models/<NAME>_rigged.glb` — the path every file in this pass points to.
4. Check the skinning quality with `tools/model_diag/skinqa.cjs`.
5. Attach the rigged model to the character in the Creation Suite
   (`assignCharModel(KEY, url, name)`), or register it in `MODEL_LIBRARY` so it
   shows up as the character's model everywhere.

Until step 3 is done, the characters work in the roster and in menus, but their
3D models will not be in the ring.

## What was wired in this pass

### 1. `src/data/numbered_roster.ts` (NEW)

The full character data for all four, in one typed file: id, name, nickname,
style, archetype, real numerology numbers, signatures and finishers (each with a
plain description and its 2K moveset slot), catchphrase, outside-the-ring persona,
faction ("Numbered"), booked bouts, God Within role, model paths (source, drop-in,
and rigged), and the 7-trait AI DNA values — both as numbers and in the
`"name:value"` string form the character system already uses.

### 2. `src/data/roster.json` (MODIFIED — 4 entries added)

The four entries, in the exact same format as the existing entries (id, name, dna,
role, poise, hp, speed, strength, physicsScale, payback, manager, bio, attires),
plus one extra field: `"group": "Numbered"`.

Why the extra field is safe: the two places that read this file only pick out the
fields they use — `src/components/BannonSandbox.tsx` reads the standard fields by
name, and `src/services/RosterService.ts` casts the data to its `Character` type,
which ignores extra fields. The root `roster.json` already carries an extra field
(`has_custom_reference`) on one entry, so extra fields are already tolerated in
this format.

Stats were set to fit each character against the existing roster's ranges
(poise 50–100, hp 6,000–14,000, speed 50–125, strength 50–140):

| Character | Poise | HP | Speed | Strength | Size | Payback |
|---|---|---|---|---|---|---|
| Perk Spangled | 96 | 11,000 | 82 | 105 | 1.05 | Instant Pin |
| Stone Core | 94 | 12,000 | 80 | 100 | 1.05 | Low Blow |
| O. Godd Damme | 88 | 9,000 | 115 | 82 | 0.98 | Teleport Strike |
| Wildebeest | 95 | 13,500 | 68 | 130 | 1.12 | Beast Mode |

Paybacks reuse Bannon's own payback names (the ones already in the file), picked to
fit: the technician wins clean (Instant Pin), the rebel fights dirty (Low Blow),
the flyer moves like lightning (Teleport Strike), the powerhouse goes beast mode
(Beast Mode).

### 3. Unreal roster manifest (MODIFIED — new loader added)

- `unreal/Source/BannonCore/Private/BannonFullRosterManifest.cpp`: new
  `LoadNumberedCharacters` loader with the four `OutRoster.Add` lines, using the
  REAL numbers — Spangled (9,5,1), Stone Core (5,7,1), Damme (2,7,9), Wildebeest
  (3,22,7). The first field (in-fiction real name) is empty, matching how the
  manifest handles Vato and Hall Nighter. `LoadBookCharacters` was NOT touched.
  The new loader APPENDS (no `Empty()` call) — call it after `LoadBookCharacters`
  to get book characters plus the four Numbered characters.
- `unreal/Source/BannonCore/Public/BannonFullRosterManifest.h`: one-line
  declaration for `LoadNumberedCharacters` added — the `.cpp` will not compile
  without it, since C++ needs every member function declared in the class header.

### 4. Movesets — canon moves mapped to 2K slots

Slot names follow the 2K teardown (section 1: slots are organized by situation —
where you are, where the opponent is). Full mapping lives in
`src/data/numbered_roster.ts`; the short version:

- **Spangled:** The Trilogy → back grapple heavy; The Gold Medal Moonsault →
  top-rope dive; The Spangled Suplex → front grapple heavy. Finishers: The
  Star-Spangled Slam → front grapple heavy; The Liberty Lock → ground
  submission (leg).
- **Stone Core:** The Rebellion Press → running strike; The Mudhole Stomp →
  corner strikes; The Defiant Elbow → ground strike (face-up). Finishers: The
  Core Stunner → front grapple; The Shutdown → standing submission (rear).
- **Damme:** The Rolling Thunder → running strike; The Damme Kick → standing
  heavy strike; The Split-Leg Moonsault → top-rope dive. Finishers: The
  Five-Star Damme → top-rope dive; The Damme-nator → running strike (needs a
  chair in hand).
- **Wildebeest:** The Trample → running attack into the corner; The Horn Charge
  → running strike; The Spinebuster → front grapple heavy. Finishers: The
  Stampede → running strike; The Tusk Driver → powerbomb carry slam.

Note: these are slot NAMES in plain words. The parallel moveset-system work owns
the final slot ids — the coordinator reconciles the two.

### 5. God Within roles

- **Spangled — Act 2, gatekeeper / technical trial boss.** Tests Marquis's
  technique, not his heart: beat him clean with pure wrestling (Purity path) or
  break him down by any means (Corruption path).
- **Stone Core — mid-mode turning point, boss fight that becomes a recruitment.**
  Beat him and he doesn't join you — he walks beside you. Guards the
  "break the system" path.
- **Damme — roaming encounter, all acts.** Appears where he isn't supposed to be,
  offers side bouts the mode never scheduled, drifts on. Teaches the
  aerial/momentum side of the physics engine; his matches carry a "catch him" hook.
- **Wildebeest — Act 2/3 wall, survival bout.** The objective is to last, not to
  win by pin. Life Path 3, the same as Marquis — the mirror match.

## What's done vs what still needs the model files

Done in this pass (works without the models):
- Character data file, roster entries, Unreal manifest loader + header line,
  moveset slot mapping, God Within roles, this doc.
- The four characters will show up in the roster and in menus as soon as these
  files land.

Still needs the model files (in order):
1. **Binary copy** (parent agent, separate step): 4 GLBs from wrestling-game
   into Bannon `assets/models/dropins/` with the target names above.
2. **Auto-rig** (tool step, needs the UniRig GPU): `batch_rerig.py --dropins`
   produces the four `assets/models/<NAME>_rigged.glb` files.
3. **Skinning check**: `tools/model_diag/skinqa.cjs`.
4. **Attach**: bind each rigged model to its character in the Creation Suite
   (`assignCharModel`) or register in `MODEL_LIBRARY`.

## Notes for the coordinator

- **Two roster files:** the repo has BOTH `src/data/roster.json` (read by
  `src/components/BannonSandbox.tsx`) and a root `roster.json` (read by
  `src/services/RosterService.ts`). They are near-identical but have drifted
  slightly (the root copy has one extra field, `has_custom_reference`, on the
  Bannon entry, and `1` vs `1.0` formatting differences). This pass modified
  `src/data/roster.json` only, per the task. Decide whether to apply the same
  four entries to the root file too, or reconcile the two files.
- **RosterService filter lists:** `getFilteredRoster` in `RosterService.ts`
  sorts characters into canon / sandbox / meta by hardcoded id lists. The four
  new ids are in none of those lists, so they only appear under 'all' until a
  list is updated. No change made here — coordinator's call whether the
  Numbered group gets its own filter category.
- **Slot ids:** the moveset slot names in `numbered_roster.ts` are plain-word
  2K slot names; reconcile with the parallel moveset-system work's slot ids.
- **No birth data in code:** per the task rules, no birth names or birth dates
  were added to any code file — only the numerology NUMBERS and the archetype
  descriptors. The birth data lives only in the canon doc, where Mars approved it.
