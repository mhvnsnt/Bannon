# The 82 UNKNOWN Tripo models — why each one is unidentified, and where it shows up unlabeled

Date: 2026-11-23. Companion section to `TRIPO_INVENTORY.md` (§1, §3, §6).
Written to be appended to the inventory, not to replace it.

## The short answer

No repo document names any of these 82 files Tripo. That is the whole reason:
the identity manifest (`assets/models/CANON_MODELS.md`) never lists them, the
import log (`assets/characters/CHARACTER_IMPORT_LOG.md`) never imports them, and
`src/data/model_sources.json` either never mentions them (56 files) or mentions
them with a game name — `Bannon` or `No Mercy` — and no tool name (26 files).
Nobody wrote "Tripo" next to these files. The files themselves were never
parsed, and real Tripo exports carry `tripo_` material and mesh names inside
the file — so parsing (Batch B) is what settles most of them.

**UNKNOWN is not a "no".** It means "no document says so". Do not guess any of
the 82 Tripo, and do not guess any of them not-Tripo either, until the file is
parsed or a document names it.

## Two corrections to TRIPO_INVENTORY.md found while verifying

1. **The §1 note is wrong for 24 files.** The note "same character's attires
   are documented Tripo in the import log" does not hold for AARON_RUBEN (1),
   CODY_gear (4), EL_TORO_DE_ORO (2), HOLLOW (2), KOBRA (1), STAN_COMBS_gear
   (2), TRIPLE_XXX (8), TYNESHIA (4). Those eight characters do not appear in
   the import log at all (checked against the log's full 101-row character
   list). For CODY the character IS documented Tripo — but in
   `assets/models/CANON_MODELS.md` (Batch 2: `CODY_sober.glb`,
   `CODY_stressed.glb`), not in the import log, so the note cites the wrong
   record. For the other seven characters (20 files) there is no Tripo
   documentation in ANY of the four records checked. They are split out below
   as Group D1. The inventory's Group A count of 60 is really 38 verified +
   4 wrong-record + 20 unsupported.
2. **§3 undercounts Tripo in model_sources.json.** §3 says the file "names
   Tripo in only 6 entries". That counted only the `game` field (1 entry:
   PABLO "The Minotaur", `game: Tripo3D`) and `attire` labels (5 entries:
   CAIN_ELIAS ×2, KIKO_TANAKA ×2, PANTERA ×1). The file also has a
   `model_source_tool` field, and it says `Tripo AI (Tripo3D Studio)` on 131
   entries: 75 `model_sources` entries, 55 attire slots, 1 `legacy_default`.
   The field is Tripo-or-blank — no other tool is ever named in it (394
   `model_sources` entries, 320 attire slots and 10 `legacy_default`s have no
   `model_source_tool` at all). The 6-entry claim is true for `game`/`attire`
   text only; with the tool field, the file names Tripo 131 times — just never
   on any of the 82 top-level files.

## The groups — why each file is unidentified

| Group | Count | Why, exactly |
|---|---|---|
| A — character's attires ARE documented Tripo, this file itself is not named | 38 | The character's `assets/characters/` attires are labeled Tripo in the import log AND carry `model_source_tool: "Tripo AI (Tripo3D Studio)"` in model_sources.json — but no record names this top-level file. The Tripo label lives on the attire copy; nobody copied it onto the top-level file. |
| A′ — character IS documented Tripo, but in CANON_MODELS.md, not the import log | 4 | Same gap as A, except the inventory note cites the wrong record. CODY_sober / CODY_stressed are Tripo in CANON_MODELS.md Batch 2. The import log has no Cody at all. |
| B — game-only fighters; generation never happened, per the status doc | 8 | `docs/MODEL_GEN_STATUS.md` says VIPER / KAGE / BRUTUS / ZEPHYR / MORTUS / RONIN / TITAN / GOLEM were never generated: Tripo account balance 0 credits (every generate returns code 2010, "need credit"), and the in-house forge was never deployed to a GPU host. No generation event exists to document, so no doc can name these files Tripo. |
| C — base / test meshes; no Tripo documentation in any repo doc | 10 | Nothing in any of the four records ties these files to Tripo. Five of them are positively documented as something else (No Mercy, see below); five have no record at all. |
| D1 — inventory note unsupported: the character has NO Tripo documentation in any named record | 20 | The §1 note claims the character's attires are documented Tripo in the import log. They are not: the character appears in none of the four records as a Tripo character. The only traces are a Tripo account handle (`owner=tyneshiahall19`, see TYNESHIA) and a stable-membership mention (see HOLLOW). |
| D2 — variant of a named Tripo file, with a non-standard suffix | 2 | `STICKUP.glb` IS documented Tripo (CANON_MODELS.md Batch 2), but these two variants are not named there, and their suffixes (`_HQ`, `_v3`) are not in the inventory's derivative rule (`_repaired` / `_rigready` / `_rig28` / `_skinned` / `_v2`). |
| **Total** | **82** | |

### Group A — 38 files: attires documented Tripo, top-level file unnamed

The missing evidence is one line naming the file: a `CANON_MODELS.md` line, or
a `model_source_tool` value on the file's own model_sources.json entry. The
attire-side evidence is real and was re-verified file by file (import log row
says "Tripo material"; model_sources.json entry carries
`model_source_tool: "Tripo AI (Tripo3D Studio)"`):

- CAIN_ELIAS — `CAIN_ELIAS_godwithin.glb`, `CAIN_ELIAS_godwithin_repaired.glb`
  (2). God Within attire is the import log's `cain_elias_attire05.glb`
  ("Drive Tripo, rigged"); all 5 Cain attires carry the Tripo tool field.
- EDWIN_KENNEDY — `EDWIN_KENNEDY.glb`, `EDWIN_KENNEDY_repaired.glb`,
  `EDWIN_KENNEDY_unchained.glb`, `EDWIN_KENNEDY_unchained_rig28.glb`,
  `EDWIN_KENNEDY_unchained_v2.glb` (5). Attires 01/02 carry the Tripo tool field.
- JAGER — `JAGER.glb`, `JAGER_beard.glb`, `JAGER_beard_repaired.glb`,
  `JAGER_coat.glb`, `JAGER_repaired.glb` (5). Attires 01/02/03 carry the Tripo
  tool field. Note: `JAGER_coat.glb` and `JAGER_repaired.glb` ARE in
  model_sources.json as `game: Bannon` entries ("Street / Manager",
  "Young Jager") with NO tool field; `JAGER.glb` is the `legacy_default`
  ("Jager (Legacy)"), also with no tool field.
- MASTER_SENSEI — `MASTER_SENSEI.glb`, `MASTER_SENSEI_repaired.glb`,
  `MASTER_SENSEI_rose.glb`, `MASTER_SENSEI_rose_repaired.glb` (4). Attire 01
  carries the Tripo tool field. `MASTER_SENSEI_repaired.glb` is the
  `legacy_default` ("Sauce (Legacy)"), no tool field.
- PABLO — `PABLO.glb`, `PABLO_blackreign.glb`,
  `PABLO_blackreign_repaired.glb`, `PABLO_goldenbull.glb`,
  `PABLO_goldenbull_repaired.glb`, `PABLO_repaired.glb` (6). Attires 01/02 and
  `pablo_minotaur.glb` carry the Tripo tool field. None of the 6 top-level
  files is referenced anywhere in model_sources.json.
- TARZANIAN_DEVIL — `TARZANIAN_DEVIL_dec.glb`,
  `TARZANIAN_DEVIL_dec_rig28.glb`, `TARZANIAN_DEVIL_skinned.glb` (3). Attire
  01 carries the Tripo tool field. `TARZANIAN_DEVIL_skinned.glb` IS in
  model_sources.json as `game: Bannon` ("Legacy") and as `legacy_default`,
  both with no tool field.
- TITAN — `TITAN.glb`, `TITAN_unmasked.glb`,
  `TITAN_unmasked_repaired.glb`, `TITAN_v2.glb`, `TITAN_white.glb`,
  `TITAN_white_v2.glb` (6). Attires 01/02 carry the Tripo tool field.
  `TITAN.glb`, `TITAN_white.glb`, `TITAN_unmasked.glb` ARE in
  model_sources.json as `game: Bannon` entries ("Legacy (masked)",
  "Legacy (white mask)", "Legacy (unmasked)") with no tool field;
  `TITAN.glb` is also attire slot `ring2` and `TITAN_white.glb` slot
  `entrance2`, both with no tool field; `TITAN_v2.glb` is the
  `legacy_default`, no tool field. `TITAN_unmasked_repaired.glb` and
  `TITAN_white_v2.glb` are not referenced anywhere.
- WRECK_PATTERSON — `WRECK_PATTERSON.glb`, `WRECK_PATTERSON_attire2.glb`,
  `WRECK_PATTERSON_attire2_repaired.glb`, `WRECK_PATTERSON_attire3.glb`,
  `WRECK_PATTERSON_attire3_repaired.glb`, `WRECK_PATTERSON_godwithin.glb`,
  `WRECK_PATTERSON_godwithin_repaired.glb` (7). Attires 01/02/03 carry the
  Tripo tool field. `WRECK_PATTERSON.glb` is the `legacy_default`
  ("Wreck Patterson (Legacy)"), no tool field. The other 6 are not referenced
  anywhere in model_sources.json.

### Group A′ — 4 files: character documented Tripo in the wrong record

- CODY — `CODY_gear.glb`, `CODY_gear_rig28.glb`, `CODY_gear_rigready.glb`,
  `CODY_gear_skinned.glb` (4). `CODY_sober.glb` and `CODY_stressed.glb` are
  documented Tripo in CANON_MODELS.md Batch 2, so the character's Tripo
  status is real — but the inventory note says "in the import log", and the
  import log has no Cody row at all. In model_sources.json the character is
  `CODY_CALLAHAN`: its 3 `model_sources` entries say `game: Bannon` (not
  Tripo), and only `CODY_gear_skinned.glb` is referenced at all, as
  `legacy_default` ("Ring Gear (Legacy)") with no tool field. The
  `target_height_source` for the character reads "measured from
  out/CODY_gear_repaired.glb (1.88m)" — a trace linking the gear files to the
  character, but no Tripo claim.

### Group B — 8 files: game-only fighters, generation never happened

- `BRUTUS.glb`, `BRUTUS_repaired.glb`, `GOLEM_rigged.glb`, `KAGE_rigged.glb`,
  `MORTUS_rigged.glb`, `RONIN_rigged.glb`, `VIPER.glb`, `ZEPHYR_rigged.glb`
  (8). `docs/MODEL_GEN_STATUS.md` is the only record that covers them, and it
  says the opposite of Tripo: the 8 were slated to be generated (pipeline
  ready, prompts curated in `tools/tripo/gen_prompts.json`) but never were —
  Tripo credits at 0, the in-house forge never deployed to a GPU. A later
  update in the same doc says a free HF pipeline got as far as concept images
  (`assets/reference/agent_fighters/*.png`) and still needed an `HF_TOKEN` for
  the image-to-3D step. So there is no Tripo generation event behind these
  files to document. Note the doc lists TITAN among the 8, but Titan's files
  are in Group A above (documented Tripo attires) — see "Contradictions" below.

### Group C — 10 files: base / test meshes, no Tripo documentation anywhere

- `ATLAS_VANCE_rigged.glb` — model_sources.json documents it as something
  else: `game: No Mercy`, "No Mercy + CAW parts-mix, CPU-rigged", 22-joint
  Mixamo-style rigid-part rig, measured 0.173 m, scale 10.867. It is the
  character's `default_model` and attire `ring1`. No Tripo claim anywhere.
- `O_GODD_DAMME_rigged.glb`, `PERK_SPANGLED_rigged.glb`,
  `STONE_CORE_rigged.glb`, `WILDEBEEST_rigged.glb` — same story each:
  model_sources.json says `game: No Mercy`, "No Mercy model, CPU-rigged",
  22-joint Mixamo-style rigid-part rig, measured ~0.177 m, scale ~10–10.6×,
  each the character's `default_model` and attire `ring1`. Each also has a raw
  twin under `assets/models/dropins/` ("No Mercy model, raw drop-in",
  static-needs-rig). No Tripo claim anywhere.
- `NPC_FINXSSE.glb`, `NPC_FINXSSE_repaired.glb`, `wrestler_base.glb`,
  `wrestler_base_rig28.glb`, `xbot.glb` — no reference in any of the four
  records. No character entry in model_sources.json, no import-log row, no
  CANON_MODELS.md line. `xbot.glb` is the well-known Mixamo test rig by name;
  `wrestler_base.glb` reads as a generic base mesh. Both are name-only
  readings, not documentation — the parse still has to confirm what they are.

### Group D1 — 20 files: the inventory note is unsupported

These are the files whose §1 note ("same character's attires are documented
Tripo in the import log") fails verification. The character does not appear in
the import log, is not named in CANON_MODELS.md, and has no character entry in
model_sources.json at all (checked by key and by GLB path). The only traces
found are noted per character; a trace is not documentation.

- AARON_RUBEN — `AARON_RUBEN.glb` (1). No trace in any of the four records.
  (Repo-wide search finds the name only in rig-QA docs — see "Where they show
  up" §5 — which record stretch numbers, not provenance.)
- EL_TORO_DE_ORO — `EL_TORO_DE_ORO.glb`, `EL_TORO_DE_ORO_repaired.glb` (2).
  No trace in any of the four records.
- HOLLOW — `HOLLOW.glb`, `HOLLOW_repaired.glb` (2). One trace:
  CANON_MODELS.md Batch 4 mentions HOLLOW only as a member of Onyx's stable
  ("STATIC … Onyx's stable w/ CIPHER/ECHO/HOLLOW"). No HOLLOW file is named
  and no Tripo claim attaches to the mention.
- KOBRA — `KOBRA.glb` (1). No trace in any of the four records.
- STAN_COMBS_gear — `STAN_COMBS_gear.glb`, `STAN_COMBS_gear_repaired.glb`
  (2). No trace in any of the four records.
- TRIPLE_XXX — `TRIPLE_XXX.glb`, `TRIPLE_XXX_repaired.glb`,
  `TRIPLE_XXX_suit.glb`, `TRIPLE_XXX_suit_repaired.glb`,
  `TRIPLE_XXX_tights.glb`, `TRIPLE_XXX_tights_repaired.glb`,
  `TRIPLE_XXX_trunks.glb`, `TRIPLE_XXX_trunks_repaired.glb` (8). No trace in
  any of the four records. (The name is not Tripo evidence: "Triple XXX" is a
  wrestler character and "Triple Threat" is a match type; see
  TRIPO_INVENTORY.md §5.)
- TYNESHIA — `TYNESHIA.glb`, `TYNESHIA_repaired.glb`, `TYNESHIA_street.glb`,
  `TYNESHIA_street_repaired.glb` (4). One suggestive trace: the import log's
  Buffalo Bill attire03 row records `owner=tyneshiahall19` with a Tripo
  Studio share URL — "Tyneshia Hall" looks like the Tripo account owner's
  name. That ties the *name* to a Tripo account; it does not document these
  four files, or a character called Tyneshia, as Tripo.

### Group D2 — 2 files: variant of a named Tripo file, non-standard suffix

- `STICKUP_HQ.glb`, `STICKUP_v3.glb` (2). `STICKUP.glb` IS documented Tripo
  (CANON_MODELS.md Batch 2, "Jackboy"). These two variants are not named
  there, and neither `_HQ` nor `_v3` is in the inventory's derivative rule
  (`_repaired` / `_rigready` / `_rig28` / `_skinned` / `_v2`), so the rule
  cannot promote them. What the records do say:
  - `STICKUP_HQ.glb` IS in model_sources.json as the `STICK_UP`
    `legacy_default` ("Jackboy (Legacy)") — with no tool field. A repo
    handoff doc (`docs/handoffs/STICKUP_V2_STATUS.md`) says it is a
    re-weight of STICKUP onto the canonical 58-joint skeleton
    (`tools/rig_repair`, PR #78 draft) and names its source as AshLanev2
    `cast/STICKUP.glb`. No Tripo mention.
  - `STICKUP_v3.glb` is NOT in model_sources.json, but IS in the import log
    twice — as the height reference ("1.84 (current Bannon STICKUP_v3.glb)")
    for the two Cyborg Stick-Up attires, which the log calls "Tripo material"
    from drive-storage `models/CYBORG_STICKUP_1.glb` /
    `models/CYBORG_STICKUP_2.glb`. So at import time (2026-11-19) STICKUP_v3
    was the in-game Stick-Up model the new Tripo attires were measured
    against — it is the incumbent file, not the Tripo import.

## Where they show up unlabeled — record by record

### 1. `src/data/model_sources.json` (merged copy, 1,081,003 B, 738 characters)

This is the main place. What an agent or player sees depends on which of the
82 it is:

- **56 files are not in the file at all.** No `model_sources` entry, no
  `default_model`, no attire slot, no `legacy_default` points at them. They
  are invisible to the roster data entirely. Full list: all of
  AARON_RUBEN (1), CODY_gear except `_skinned` (3), EDWIN_KENNEDY except
  `_repaired` (4), EL_TORO_DE_ORO (2), HOLLOW (2), JAGER_beard /
  JAGER_beard_repaired (2), KOBRA (1), MASTER_SENSEI except `_repaired` (3),
  PABLO (6), STAN_COMBS_gear (2), TARZANIAN_DEVIL_dec /
  TARZANIAN_DEVIL_dec_rig28 (2), TITAN_unmasked_repaired /
  TITAN_white_v2 (2), TRIPLE_XXX (8), TYNESHIA (4), WRECK_PATTERSON except
  the base file (6), CAIN_ELIAS_godwithin (2), STICKUP_v3 (1),
  NPC_FINXSSE (2), wrestler_base (2), xbot (1).
- **26 files ARE referenced — but labeled by game, never by tool.** Every
  reference says `game: "Bannon"` or `game: "No Mercy"`, or (for
  `legacy_default` rows) carries no game field at all — and every one of the
  26 has NO `model_source_tool` value. Concrete examples of what the record
  shows:
  - `TITAN.glb` → `game: "Bannon"`, attire "Legacy (masked)", rig
    "58-joint Mixamo-style", no tool. Same character's
    `assets/characters/titan/titan_attire01.glb` in the SAME file →
    `game: "AshLanev2"`, `model_source_tool: "Tripo AI (Tripo3D Studio)"`.
    The Tripo label is one entry away and does not carry over.
  - `KAGE_rigged.glb` → `game: "No Mercy"`, attire "No Mercy + CAW
    parts-mix, CPU-rigged", rig "22-joint Mixamo-style (Blender rigid-part
    rig)", measured 0.1736 m, scale 10.829, no tool. Same pattern for
    GOLEM, MORTUS, RONIN, ZEPHYR, ATLAS_VANCE, O_GODD_DAMME, PERK_SPANGLED,
    STONE_CORE, WILDEBEEST.
  - `VIPER.glb` → `game: "Bannon"`, attire "Rigged", 58-joint Mixamo, no
    tool. `BRUTUS.glb` / `BRUTUS_repaired.glb` → `game: "Bannon"`, no tool.
  - `CODY_gear_skinned.glb` → `legacy_default` of CODY_CALLAHAN, "Ring Gear
    (Legacy)", no tool — while the same character's 3 `model_sources`
    entries say `game: "Bannon"`.
  - `STICKUP_HQ.glb` → `legacy_default` of STICK_UP, "Jackboy (Legacy)", no
    tool.
- **The one top-level file that DOES carry the tool field proves the field
  works there.** `CAIN_ELIAS_gear_repaired.glb` (documented TRIPO base) is
  CAIN_ELIAS's `legacy_default` with
  `model_source_tool: "Tripo AI (Tripo3D Studio)"` — the only one of 11
  `legacy_default`s with the field set. The 82's entries simply never got it.

### 2. `assets/models/CANON_MODELS.md` (live repo copy, web branch, 5,757 B)

**None of the 82 filenames appears in it at all** (verified by exact-string
search on the live copy). What it does name is the 52 documented Tripo files:
the 6 identity-manifest meshes (BANNON, BANNON_muscular, MAIME, MAIME_tattered,
ONYX, ONYX_corset, by material UUID), the Batch 2 additions (STICKUP, CIPHER,
ECHO, ONYX_street, CODY_sober, CODY_stressed, ONYX_straightjacket), Batch 3
(CIPHER_minion, CIPHER_feral, CAIN_ELIAS_gear), Batch 4 (HALL_NIGHTER, STATIC,
STATIC_alt), plus CAIN_ELIAS_ring and CAIN_ELIAS_snakeskin. An agent reading
the manifest sees nothing for the 82 — absence, not a "no". It also explains
part of WHY: the manifest was built by identifying baked texture atlases
(material UUID) for a handful of meshes, and by owner drops in batches. Files
that arrived by another route (import-log copies, legacy defaults, No Mercy
CAW builds) never got a manifest line.

### 3. `assets/characters/CHARACTER_IMPORT_LOG.md` (2026-11-19, live repo copy, 36,831 B)

**None of the 82 appears as an imported file.** The log imports
`assets/characters/*` attires, not top-level files. What it does show:

- **10 filenames appear, but never as an imported file and never with a
  Tripo claim.** Seven appear only as height references — "current Bannon
  X.glb" in the height column, i.e. the new attire was measured against the
  old top-level file: `EDWIN_KENNEDY.glb` (×2), `JAGER.glb` (×3),
  `MASTER_SENSEI.glb` (×1), `PABLO.glb` (×2), `TITAN.glb` (×2),
  `WRECK_PATTERSON.glb` (×3), `STICKUP_v3.glb` (×2, Cyborg Stick-Up rows).
  Three more appear as the **source path** of a Tripo-labeled attire row —
  the file the attire was copied from in AshLanev2 — which is a real link,
  but still not a label on the top-level file itself:
  `TITAN_white.glb` (source of Titan attire02, "White mask (hi-res)",
  Notes "Tripo material"), `WRECK_PATTERSON_attire2.glb` (source of Wreck
  attire01, "Yellow title-fight tee", "Tripo material"),
  `WRECK_PATTERSON_attire3.glb` (source of Wreck attire02, "Grim reaper
  tee", "Tripo material"). In each case the Tripo note attaches to the
  imported `assets/characters/` copy; whether the same-named top-level file
  is the same mesh is unproven — that is exactly what the material-UUID
  match (see "What would settle each group") would confirm.
- **The log's Tripo labels attach to the `assets/characters/` copies only.**
  Example: Jager attire01 row — source AshLanev2 `public/models/cast/JAGER_model1.glb`,
  Notes "Tripo material". The top-level `JAGER.glb` it was measured against
  gets no such note.
- **8 characters never appear in the log at all** (checked against the log's
  full 101-row character list): AARON_RUBEN, CODY, EL_TORO_DE_ORO, HOLLOW,
  KOBRA, STAN_COMBS, TRIPLE_XXX, TYNESHIA. (TYNESHIA appears only inside the
  handle `owner=tyneshiahall19` in Buffalo Bill attire03's row.)

### 4. `docs/MODEL_GEN_STATUS.md` (live repo copy, web branch, 3,634 B)

Covers only the 8 game-only fighters, by name, not by file: VIPER / KAGE /
BRUTUS / ZEPHYR / MORTUS / RONIN / TITAN / GOLEM. What it says is that they
were never generated at all — Tripo credits at 0, forge undeployed, HF
pipeline stuck at the image-to-3D step for want of an `HF_TOKEN`. It names no
GLB file and says nothing about the other 74 unknowns. See "Contradictions"
below: files with 6 of those 8 names exist on disk and are wired in
model_sources.json as No Mercy / Bannon rigs.

### 5. The game itself — engine wiring and picker

Checked: `tools/models/gen_model_wiring.py` (staged copy in the merge prep,
`buckets/B/tools/models/gen_model_wiring.py`, 42,953 B) — the script that
generates the engine's model wiring from model_sources.json. It contains the
word "tripo" zero times. What it generates:

- `MODEL_LIBRARY` rows are `{ name:'CHARACTER · attire', url:'...',
  charKey:'...' }` — **no source field, no tool field**. A player picking a
  model sees only the character name and the attire label, e.g.
  "TITAN · Legacy (masked)" or "JAGER · Young Jager". Nothing says Tripo, No
  Mercy, or anything else.
- `CHAR_ALT_MODELS` rows are `{ id, label, url }` — also no source field.
- The `BANNON_MODEL_SOURCES` brick embeds the whole model_sources.json,
  including `game` and `model_source_tool` where set — so the data IS in the
  built engine for the entries that have it. But no top-level file's entry has
  `model_source_tool` set, and the picker/library rows the player actually
  sees don't surface the field anyway. An agent reading the brick sees
  `game: "Bannon"` (or `"No Mercy"`) and a blank tool — which reads as "not
  Tripo" even though it only means "never labeled".

### 6. Repo-wide search (extra check, not one of the four named records)

A code search across `mhvnsnt/Bannon` finds the Group D1 names in only one
other kind of place: rig-QA reports — `docs/MODEL_QA.md`,
`out/QA_BASELINE.md`, `out/QA_AFTER.md` — which list files like AARON_RUBEN,
TRIPLE_XXX, TRIPLE_XXX_suit, KOBRA, EL_TORO with UniRig stretch numbers
(e.g. "AARON_RUBEN 0.040 — PASS"). Those docs record rig quality, not
provenance; they never say Tripo. `STICKUP_HQ.glb` also appears in
`docs/handoffs/STICKUP_V2_STATUS.md` as a re-weight of STICKUP (source
AshLanev2 `cast/STICKUP.glb`), with no Tripo mention. These are traces that
the files exist and were rig-checked — not labels.

## What would settle each group

| Group | What settles it |
|---|---|
| A (38) | **Parse the file (Batch B).** Real Tripo exports carry `tripo_` material/mesh names. Stronger still: match the file's material UUID against the same character's documented attire file — CANON_MODELS.md's own method (material UUID is stable across duplicate exports). Failing that, one `CANON_MODELS.md` line naming the file, or setting `model_source_tool: "Tripo AI (Tripo3D Studio)"` on the file's model_sources.json entry. |
| A′ (4) | Same as A — parse, or a `CANON_MODELS.md` line (CODY is already a Batch 2 character there, so this is a small addition). Correct the inventory note to cite CANON_MODELS.md, not the import log. |
| B (8) | **Parse first, then reconcile the contradiction** (below). If the file carries `tripo_` names, it is Tripo after all and MODEL_GEN_STATUS.md is stale. If it carries No Mercy CAW markers (22-joint Mixamo rigid-part rig, ~0.17 m measured height), it is the No Mercy stand-in the model_sources.json entry already describes, and Tripo generation is still owed. |
| C (10) | Parse. For the five with No Mercy entries (ATLAS_VANCE, O_GODD_DAMME, PERK_SPANGLED, STONE_CORE, WILDEBEEST) the parse should confirm No Mercy origin — expect NOT Tripo. For NPC_FINXSSE, wrestler_base, xbot there is no trail at all: the parse is the only evidence. If a parse finds `tripo_` names in any of them, say so; if not, record the actual origin instead of leaving UNKNOWN. |
| D1 (20) | **Parse is the only thing that settles these** — no document trail exists to correct or extend. If the parse finds `tripo_` names, they are Tripo and the fix is a `CANON_MODELS.md` line + a `model_source_tool` value. If it does not, do not leave them UNKNOWN forever: the origin has to be hunted elsewhere (Tripo session logs, Drive upload history, the owner's word) and recorded as such. |
| D2 (2) | Parse + material-UUID match against `STICKUP.glb` (same method as CANON_MODELS.md's identity manifest). STICKUP_HQ is already STICK_UP's `legacy_default`, so labeling it is one `model_source_tool` value away once the parse confirms it. |

## Contradictions to resolve, not to guess past

1. **TITAN is in two stories at once.** MODEL_GEN_STATUS.md lists TITAN among
   the 8 game-only fighters that "never appeared in the books and only have
   procedural three.js bodies" and were never generated. But the import log
   has two Titan attires documented Tripo (AshLanev2 `TITAN_attire1.glb`,
   `TITAN_white.glb`), and model_sources.json gives both the Tripo tool
   field. Either the status doc's list is stale/wrong about Titan, or the
   "Titan" in the 8 is a different Titan. Do not pick one; the parse of
   `TITAN.glb` and the attires settles which Titan is which.
2. **The 8 game-only files exist, but the status doc says they were never
   generated.** `VIPER.glb`, `BRUTUS.glb`, `BRUTUS_repaired.glb`,
   `KAGE_rigged.glb`, `GOLEM_rigged.glb`, `MORTUS_rigged.glb`,
   `RONIN_rigged.glb`, `ZEPHYR_rigged.glb` are all on disk and all wired in
   model_sources.json — six as `game: "No Mercy"`, "No Mercy + CAW
   parts-mix, CPU-rigged" (measured ~0.17 m, scale ~10–12×), two as
   `game: "Bannon"`, 58-joint Mixamo (~1.8 m). If those entries are right,
   the files are No Mercy CAW stand-ins / Bannon rigs, not Tripo generations,
   and the status doc is right that Tripo generation never happened. If the
   parse finds `tripo_` names inside them, the entries are wrong instead.
   Either way the parse decides; the docs disagree today.
3. **The inventory's Group A note over-claims.** See correction 1 above: 24
   of the 60 files filed under "same character's attires are documented Tripo
   in the import log" are not supported by the import log. The group table
   above is the corrected split (38 verified, 4 wrong-record, 20
   unsupported). The inventory §1 table should be corrected to match when it
   is next edited — this file does not edit it.

## What was checked, and what was not

Checked (this lane, 2026-11-23): `TRIPO_INVENTORY.md` §1 table (all 135 rows
re-parsed; 82 UNKNOWN confirmed); `assets/models/CANON_MODELS.md` live copy
from branch `muse/web-upgrade` (5,757 B, exact-string search for all 82
filenames — none present); `assets/characters/CHARACTER_IMPORT_LOG.md` live
copy from branch `muse/web-upgrade` (36,831 B; full 101-row character list;
literal-filename search; 10 height-reference mentions found);
`src/data/model_sources.json` merged copy
(`~/workspace/bannon-424-merge-prep/buckets/B/_merge/src__data__model_sources.json`,
1,081,003 B, same size as the web file the inventory cites — 738 characters;
every `model_sources` / `default_model` / attire-slot / `legacy_default`
reference to all 82 files enumerated, including `game` and
`model_source_tool` values); `docs/MODEL_GEN_STATUS.md` live copy from branch
`muse/web-upgrade` (3,634 B, read in full); `tools/models/gen_model_wiring.py`
staged copy (`buckets/B/tools/models/gen_model_wiring.py`, 42,953 B —
`MODEL_LIBRARY` / `CHAR_ALT_MODELS` row shapes and the
`BANNON_MODEL_SOURCES` brick); repo-wide code search for AARON_RUBEN,
TRIPLE_XXX, STICKUP_HQ (rig-QA docs and one handoff doc found).

Not checked (listed, not claimed): the built engine's live `MODEL_LIBRARY`
rows inside `BANNON_v150.html` (only the generator script was read, not the
built file); the in-game picker as the player sees it on the live link; the
GLB file contents themselves — no `tripo_` parse was run here (that is Batch
B, the settling step); `tools/tripo/gen_prompts.json`,
`tools/statue-to-game/` docs and Tripo session logs, which may name further
files but were outside the four records this task named; the `main` branch
copies of CANON_MODELS.md / import log / MODEL_GEN_STATUS.md (the inventory
records CANON_MODELS.md and the import log as byte-identical on both
branches; MODEL_GEN_STATUS.md was read from the web branch only).
