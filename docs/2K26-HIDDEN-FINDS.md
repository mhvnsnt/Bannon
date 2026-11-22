# 2K26 Hidden Finds — running log

Standing reporting requirement from Mars (2026-11-22 ~10:02): as the audit
finds hidden models/characters/files in 2K26 — stuff most people wouldn't
know is there — TELL him. Finds go to Mars through the arcade side.
Grouped by audit wave. Each entry: what it is, where it lives in the files,
why it's notable. Nothing here is a canon name assignment — canon names are
Mars's call only; these are findings + proposals.

## Wave 1 (files in hand: bf01/bf02/bf50 catalogs + PR #234 inventory, 936 charIds)

<!-- Entries are appended as the audit finds them. Status: UNVERIFIED until the
underlying file/record is re-checked by the audit script. -->

### 1. The Anonymous General Manager is a character slot (charId 1491) — VERIFIED
- **What:** A character slot named "Anonymous GM" (MyGM short name only) sits in
  the 1400s persona/DLC range. The Anonymous GM — the laptop GM from 2010–11 —
  exists as a character in 2K26's data.
- **Where:** inventory.json charId 1491, persona-adjacent range; no slug, no
  titantron, has a moveset record.
- **Why notable:** A non-wrestling authority figure with a full character slot +
  moveset. Most players would never know he's in the game files.

### 2. CM Punk has SIX attires in the extracted files, incl. Mutiny Faction — VERIFIED
- **What:** Characters/312_CM_Punk/ holds 6 .mcd files: Default, Mutiny Faction,
  Bad Blood 2024, BaseModel, Raw Netflix 2025, WM41 2025. The Mutiny Faction
  attire is a storyline-specific look most players never see as a separate model.
- **Where:** bf01 catalog, Characters/312_CM_Punk/*.
- **Why notable:** Most in-hand wrestlers have 2 .mcds (base + default). Punk has
  6 — the most of any extracted wrestler — including two event-specific attires
  (Bad Blood 2024, WM41 2025) and the Mutiny Faction look.

### 3. Cody Rhodes has a SUIT attire model — VERIFIED
- **What:** Characters/1025_Cody_Rhodes/1025_Suit/1025_Attire.mcd — a full suit
  attire .mcd alongside Default Attire and BaseModel.
- **Where:** bf01 catalog, Characters/1025_Cody_Rhodes/1025_Suit/.
- **Why notable:** A non-wrestling-gear attire shipped as a full model — usable
  for promos, backstage, and God Within story scenes, not just matches.

### 4. ECW Old School referee variant — VERIFIED
- **What:** Characters/255_Referee_00_2019/ holds 11 referee base models,
  including 255_Referee_10_ECW_OldSchool_2 — an ECW old-school referee look.
  Referee 259 has ScratchLogo2 / BlockLogo2 variants.
- **Where:** bf01 catalog, Characters/255_Referee_00_2019/*, Characters/259_Referee_2_00/*.
- **Why notable:** Era-specific referee gear is in the files — the game ships
  old-school referee looks most players never select.

### 5. 200 unnamed CAW/MyRISE template slots, 100 with movesets (3000–3199) — VERIFIED
- **What:** 200 consecutive unnamed charIds (3000–3199), all with profile
  records, 100 with moveset records, none with a name, titantron, or MyGM
  entry. (CORRECTED 2026-11-22: the wave-1 inventory pass first reported all
  200 with movesets; the audit's join against the moveset roster
  (roster-2k26.json, 673 files) and the inventory's own has_moveset flag both
  confirm 100/200.)
- **Where:** inventory.json charIds 3000–3199.
- **Why notable:** 200 ready-made template characters with full movesets —
  usable as the base bodies for the 112 CAS-fallback builds and as a numbered
  character pool. Nobody outside the data sees these.

### 6. Seven slots hugging the 65535 sentinel (65528–65534) — VERIFIED
- **What:** 7 unnamed charIds immediately below the 65535 sentinel, with profile
  records but no moveset, name, or titantron.
- **Where:** inventory.json charIds 65528–65534.
- **Why notable:** System-adjacent slots whose purpose is unknown — flagged for
  investigation in wave 2 (may be engine/system characters, not people).

### 7. Short-name-only backstage figures — full names hidden in the encrypted SDB — VERIFIED
- **What:** Persona groups known only by first name: Adam ×2 (944, 1492), Ava ×3
  (792, 1214, 1462), Nick ×4 (1089, 1213, 1286, 1493), Bobby ×3, Eric ×2,
  Jerry ×2, John ×2, Marshall ×2, Hector ×2, Cindy ×2, Dolores ×2, Justine ×2,
  Red ×3, Sammi ×2, Stacy ×2, William ×2, Stephanie ×2, Shawn ×3, Randy ×2,
  Seth ×3, Bray ×2. Their full names live in the encrypted ENG.sdb (PR #227
  decoded the strings; the charId name join is still open).
- **Where:** inventory.json persona_groups; gm_short_name fields.
- **Why notable:** These are very likely the general managers, trainers, and
  backstage figures (Adam = Adam Pearce, Ava = Ava Raine, Nick = Nick Aldis are
  the strong reads from the current WWE backstage lineup) — but the game files
  in hand only carry their first names. The SDB name join would unmask them all.

### 8. Stables and tag teams are character slots (6000s + 10000s) — VERIFIED
- **What:** 14 tag-team/stable entries as charIds: DIY, Alpha Academy, Los
  Lotharios, LWO, Street Profits, Fatal Influence, HankTank, Legado Del
  Fantasam (6000s); NWO, DX, Pretty Deadly, Wyatt Sicks, American Made, MCMG
  (10000s). No movesets — they're faction records, not people.
- **Where:** inventory.json charIds 6012–6111, 10015–10226.
- **Why notable:** Factions exist as first-class slots in the character table.
  Also: the game's own data spells it "LEGADO_DEL_FANTASAM" (a typo for
  Fantasma) — in the shipped game.

### 9. Intro records are character slots too (2100s + 20122) — VERIFIED
- **What:** 51 slots in the 2100s are intro records (9 named: Shawn Spears,
  Naomi, Rusev, Zaria, Iyo Sky, Giulia, Carmelo Hayes, Penta intros), plus
  Aleister Black Intro1 at charId 20122 — "Intro1" implies multiple intro
  variants exist.
- **Where:** inventory.json charIds 2100–2150, 20122.
- **Why notable:** Entrances/intros have their own character-table slots — the
  entrance data is addressable per character, which the audit's entrance
  mapping can use.

### 10. CharId 192 is a TAUNT, not a person — VERIFIED
- **What:** A character-table slot named "Taunt" — in a catalogued CAK but with
  no .mcd in the catalog. A taunt stored as a character.
- **Where:** inventory.json charId 192, model = IN-CATALOGUED-CAK (no .mcd).
- **Why notable:** The character table holds non-person entries — the audit
  classifies these separately so they don't get mistaken for wrestlers.

### 11. Ring Bell Staff 2017 has a model (charId 273) — VERIFIED
- **What:** A ring bell staff member from 2017 with a model IN HAND (1 file).
- **Where:** inventory.json charId 273, model = IN-HAND.
- **Why notable:** Even the ring bell operator is a modelled character in 2K26.

### 12. Era-specific crowd textures ship in the game — VERIFIED
- **What:** Audience texture variants per era: Old_WCW_ECW, Old_WWE_1988_1991,
  Old_WWE_1998_2003, Old_WWE_2005, Old_WWE_2010, Old_WWE_2012_2014,
  Old_WWE_Pre_1990 — crowd outfits per era, for all 14 crowd bodies.
- **Where:** bf01 catalog, Audience/*/Textures/Old_*/*.dds.
- **Why notable:** The crowd system carries era looks — an arena set in 1998
  gets a 1998 crowd. Most players never notice the crowd changes by era.

### 13. Lyra Valkyria has her own skeleton file — VERIFIED
- **What:** AnimSystem/wwe/characters/assets/skeletons/skel_fem_lyra_valkyria.jsfb
  sits alongside the standard skel_fem_std / skel_male_std / skel_male_wide.
- **Where:** bf01 catalog.
- **Why notable:** A single wrestler with a bespoke skeleton — the only
  person-named skeleton in the extracted set. (Others may exist in Tier 4.)

### 14. 11,898 Cutscene files in bf01 — VERIFIED
- **What:** The Cutscene directory is the single largest in bf01 (11,898 files
  of 41,298) — MyRISE/Showcase story content.
- **Where:** bf01 catalog, Cutscene/*.
- **Why notable:** Nearly 30% of the extracted CAK is story cutscene data —
  the story mode's footprint dwarfs the roster's in the files in hand.

### 15. Rey Fenix is in the data (charId 1453) but his model is NOWHERE in hand — VERIFIED
- **What:** Rey Fenix has a full charId entry (exact full-name match, moveset,
  profile) but his .mcd was verified NEGATIVE in every catalog we hold.
- **Where:** inventory.json charId 1453; ~/workspace/bannon-fenix-stock/FENIX_SEARCH.md.
- **Why notable:** A roster wrestler whose model file is missing from every
  accessible source — it lives in a Tier 4 CAK (or was cut). The audit flags
  him as the highest-profile model gap.

### 16. CM Punk has TEN charIds — the most of any person — VERIFIED
- **What:** The "cm punk" persona group spans 10 charIds: 312, 1371, 1405
  (Cm Punk 08), 1406, 1407 (Cm Punk 13), 1408, 1409, 1424, 1459, 1481.
- **Where:** inventory.json persona_groups["cm punk"].
- **Why notable:** Ten separate slots for one man — eras, attires, and
  short-name variants. The audit maps them all to one Bannon character with
  ten attires.

### 17. Shawn Michaels has THREE identical-name slots (145, 365, 457) — VERIFIED
- **What:** Three charIds all named "Shawn Michaels" with no distinguishing
  slug or year.
- **Where:** inventory.json persona_groups["shawn michaels"].
- **Why notable:** Duplicate-name slots the game itself doesn't distinguish in
  the tables we hold — the SDB name pass or the Tier 4 models will tell them
  apart (likely different eras/attires).

### 18. The announcers have moveset records — they can wrestle in the data — VERIFIED
- **What:** Michael Cole (554), Corey Graves (555), and Mike Rome (684) all
  have has_moveset = true. (Wade Barrett Announcer 1454 and Booker T Announcer
  1455 do not.)
- **Where:** inventory.json charIds 554, 555, 684.
- **Why notable:** The commentary team carries full movesets — in Bannon they
  can actually fight, per Mars's "every model gets a moveset" order.

### 19. Referee F 2 00 (charId 261) sits in a catalogued CAK but was never extracted — VERIFIED
- **What:** 261 has 5 files in a catalogued CAK (IN-CATALOGUED-CAK) including
  5 referee base models (00–40 variants) — but it is NOT in the 40-slot
  extracted .mcd set.
- **Where:** inventory.json charId 261; bf01 catalog Characters/261_Referee_F_2_00/*.
- **Why notable:** A fully catalogued model set one extraction away — the
  cheapest model recovery in the audit (bf01 is already extracted; the .mcds
  are listed in its catalog).

### 20. The 401 unnamed charIds include 178 WITH movesets — VERIFIED
- **What:** Of the 401 unnamed slots, 178 carry full moveset records and all
  401 carry profile records — but none has a name, titantron, or MyGM entry.
- **Where:** inventory.json (unnamed subset analysis).
- **Why notable:** 178 complete-but-nameless wrestlers are sitting in the
  game's data. The SDB name join (or the Tier 4 models) unmasks them; until
  then the audit proposes them as numbered Bannon characters.
