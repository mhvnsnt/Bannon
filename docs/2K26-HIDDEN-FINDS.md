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

## Wave 2 (2026-11-22: the SDB charId name join ran — profile table + MyGM stars)

Wave 2 unmasked **247** of the 679 unnamed/first-name-only slots (205 via the
MyGM stars table, 42 via the CharProfileTable name fields). The roster now
stands at **937 charIds** (65535 found as a profile row wave 1 missed):
**504 NAMED, 69 first-name-only, 364 unnamed**; unnamed-with-moveset down from
178 to 145. Full numbers in `2k26-model-audit-w2.json`.

### 21. The profile table names people — 38 hidden characters unmasked — VERIFIED
- **What:** CharProfileTable.jsfb carries name fields as SDB ids (f7 real name,
  f8 entrance name, f9/f11 2-line names, f10 short name, f12 social handle,
  f36 real name again; f6 = height in cm as a float, f17 = weight in lbs).
  Joining them to ENG.sdb names 38 slots wave 1 had as unnamed: BROCK LESNAR
  '01 (264), TRIPLE H '08 (418), PAUL BEARER (280), JIMMY HART (601), CAPTAIN
  LOU ALBANO (1238), ARMANDO ALEJANDRO ESTRADA (1246), BROTHER LOVE (1324),
  BYRON SAXTON (553), ALICIA TAYLOR (556), SPANISH ANNOUNCER 1/2 (557/558),
  CATHY KELLEY (711), DOINK THE CLOWN second slot (983), MOVE-SET WOMAN /
  CUTSCENE WOMAN MODEL (194), TOM (822), HACKER JOHNNY GARGANO (905),
  POWERHOUSE/TECHNICIAN/HIGHFLYER-SET MAN (906/907/908), TROY SIMPKIN (488),
  MARK THOMPSON (779), TASIA MEADOWS (790), ROBYN RAE (791), BUZZ (1252), THE
  CUSTODIAN (1261), THE ARCHETYPE (1464), ROBERT INKAN (1474), MARCUS BROWN
  (1475), plus REFEREE (258/567/568/569), NON PLAYABLE CHARACTER (274), WWE
  CREW 1/2 (287/288), SECURITY GUARD (289/466), MEXICAN SECURITY (474).
- **Where:** CharProfileTable.jsfb (922 profiles, md5 e68db534839ad9d37f4f5bfc1693e9be)
  joined to ENG.sdb; `wave2/output/profile_names.json`.
- **Why notable:** Managers, announcers, and backstage people nobody knew were
  character slots — Paul Bearer, Jimmy Hart, Captain Lou, Brother Love, and a
  second Doink were all hiding as unnamed numbers.

### 22. 205 first-name-only slots unmasked via the MyGM stars table — VERIFIED
- **What:** GMMode_stars.jsfb (479 records = the 479 MyGM charIds) carries f3
  first name + f5 last name as plain strings. Joining it unmasks 205 of 278
  first-name-only slots, including the wave-1 ambiguities — resolved: 1343
  Chris = **Chris Sabin** (not Benoit, not Jericho; 1342 is Alex Shelley),
  453 Jay = **Jay Pierce** (not Jay-Z), 969 Piper = **Piper Niven** (not Roddy
  Piper), 1097 Matt = **Matt Ador** (not Matt Hardy), 882 Gunther = **Gunther
  McGirder** (a fictional character — the real Gunther is 911), 792/1462 Ava =
  **Ava Moreno** (a MyRISE character, NOT Ava Raine — "Ava Raine" has 0 exact
  hits in the SDB). Also: 120/121 the Dudleys, 234 Miss Elizabeth, 249 Bobby
  Heenan, 271 Hulk Hogan, 286 Teddy Long, 335 Kevin Nash, 630 Shinsuke
  Nakamura, 944/1492 Adam Pearce, 939/1487 Eric Bischoff, 940/1485 William
  Regal, 1213/1493 Nick Aldis, 1205/1488 Bray Wyatt, 1206 Uncle Howdy,
  1294 Hunter Helmsley, 1338 Rob Van Dam, 1418 Kurt Angle, 1460 Dusty Rhodes,
  and the whole Hex family (1467–1471).
- **Where:** GMMode_stars.jsfb.json; `wave2/output/name_join_pass2.json`.
- **Why notable:** The backstage figures are all named now — and several
  wave-1 guesses were wrong (Ava is NOT Ava Raine; Gunther is NOT Gunther).

### 23. The 7 sentinel slots SOLVED: they are DUMMY template profiles — VERIFIED
- **What:** CharIds 65529–65534 carry identical template profiles: f7
  `DUMMY_REAL_NAME_ERA_0000`, f8 `DUMMY_ENTRANCE_NAME_0000`, f9
  `DUMMY_REAL_NAME_2LINE_ERA_0000`, f10 `DUMMY_SN_000`, f11
  `DUMMY_\nRING_NAME_0000`, f36 `DUMMY_REAL_NAME_0000`; weight 1 lb, no
  height, no f6/f12/f30/f37/f38. 65528 has no profile body at all (6-byte
  blob `740000000000`). They are the engine's placeholder/template rows, not
  people. The same DUMMY profile sits on all 199 CAS templates 3001–3199 and
  on 1021–1023 (208 DUMMY profiles total). And **65535 itself is a profile
  row** (blob, no body) — the null/None code, appearing 14,002 times as a null
  value in EntranceListData; wave 1's inventory missed it, so the true roster
  is 937 charIds.
- **Where:** CharProfileTable.jsfb; ENG.sdb DUMMY strings (12 distinct).
- **Why notable:** Closes wave-1 find #6. The sentinels are templates, and
  1021–1023 are dummies too — none of them are hidden wrestlers.

### 24. Brock Lesnar '01 is a hidden THIRD Brock slot (264) — VERIFIED
- **What:** CharId 264 is `BROCK LESNAR '01` with a unique 254-slot moveset.
  Its finishers (58215/50825/45160) are shared only with Brock Lesnar
  (343/1423) — and move 54742 in its finisher slots is used by NO other
  charId in the game: an exclusive '01-era finisher/signature.
- **Where:** CharProfileTable f7; movesets_raw.json slots 38–47.
- **Why notable:** A third Brock, from 2001, with a move nobody else has —
  cut content hiding in plain sight as an unnamed number.

### 25. TOM is the camera guy (822) — @CameraGuyTom — VERIFIED
- **What:** CharId 822's profile name is TOM on every field, and his social
  handle is `@CameraGuyTom`. He is the backstage camera operator as a
  character slot — with a unique 221-slot high-flyer moveset (finishers
  shared with Vikingo).
- **Where:** CharProfileTable f7/f12; movesets_raw.json.
- **Why notable:** The cameraman is a playable-data character with a real
  moveset. (His moveset was previously identified as Ricochet's.)

### 26. The 1010–1015 block: six cut characters with bodies and movesets, no names — VERIFIED
- **What:** Six consecutive slots with real profile bodies and UNIQUE
  movesets (250–281 slots each) but no name fields at all: 1010–1013 are
  identical 170cm/140lb female bodies, 1015 is a 210cm/350lb giant, 1014 has
  no height/weight but a full moveset. Finisher forensics: 1014's finishers
  (51032/42889/50165) are Piper Niven's (969) and nobody else's; 1015's
  (50585/50145) are Omos's (975). 1010–1013 use only mass-default finishers.
- **Where:** CharProfileTable; movesets_raw.json slots 38–47.
- **Why notable:** Fully-built wrestlers with no names — the strongest
  cut-character candidates in the game. 1014/1015 look like Piper/Omos
  variants; 1010–1013 are four identical unnamed women.

### 27. CharId 106's finisher is the RKO — VERIFIED (lead, not proof)
- **What:** Unnamed blob slot 106 (empty profile, unique 208-slot moveset)
  has move 50670 in finisher slots 40–41 — shared as a finisher ONLY with
  Randy Orton (161, 1411, 1415). No other charId uses it as a finisher.
- **Where:** movesets_raw.json slots 38–47.
- **Why notable:** The strongest single-move identity lead in the audit — 106
  is Orton-linked, but its moveset is NOT Orton's, so it is a lead, not an
  identification.

### 28. The 85 still-nameless profiles are classified, not mysterious — VERIFIED
- **What:** The 85 unnamed slots with nested profiles but no names split into:
  35 **skeletons** (olen=92, no height/weight/name — reserved empty slots:
  276, 570, 1899–1909, 2001–2009, 2050–2055, 2200–2201, 2250–2254), 29
  **partial dummies** (DUMMY f9/f10/f11 fields only: 476–485, 490–491,
  494–498, 2203–2215), 5 **handle-only** (780 @TBDWrestling, 781 @WWE,
  784 @BCW, 785 @LAW, 786 @LuchaMagica — promotion placeholder slots, all
  sharing one 219-slot moveset), 15 **real bodies** (1010–1013, 1015,
  1910–1919 — see find #26), 1 **other** (1014).
- **Where:** CharProfileTable; `wave2/output/noname_census.json`.
- **Why notable:** The "nameless" pool is mostly reserved/placeholder slots —
  the real unknowns are the 15 real bodies + 1014.

### 29. TBD is the MyRISE player's faction, not a placeholder — VERIFIED
- **What:** "TBD" appears 751 times in ENG.sdb — as a faction name in MyRISE
  dialogue: "Yes! That's how we do it in TBD!", "I guess I can RSVP yes to
  TBD", "Little Miss TBD Rebel". CharId 780's handle is @TBDWrestling and
  1256 THE CAPTAIN's is @TheCap_TBD. TBD is the player's team in MyRISE 2K26.
- **Where:** ENG.sdb; CharProfileTable f12.
- **Why notable:** Every "TBD" in the files is story content, not missing
  data — including the TBD Theater arena (find #37).

### 30. 107 unreleased DLC codenames in the SDB (OLM_DLC) — VERIFIED
- **What:** 107 strings of the form `PLACEHOLDER - OLM_DLC_<TIER>_<CODE>`:
  AUX + adjectives (GREAT, MAGNIFICENT, ZANY, LEGENDARY, XPLODE...), MISC +
  animals (UNICORN, GIRAFFE, PANTHER, YETI, NARWHAL...), PLUS + foods (KIWI,
  DRAGONFRUIT, PEACH, JACKFRUIT, QUINOA...), EXTRA + NATO phonetic (ALPHA,
  BRAVO, ... YANKEE, ZULU as ZUZU), MORE + colors (AMETHYST, BLUE, CYAN,
  DESERT), SEASON + DLC10/20/30/40/50/60.
- **Where:** ENG.sdb ids (e.g. 2153952404 OLM_DLC_SEASON_DLC50).
- **Why notable:** The DLC roadmap's codename system is sitting in the
  shipped strings — six season DLC slots and 100+ tiered placeholders.

### 31. Eight characters have EMPTY movesets (0 slots assigned) — VERIFIED
- **What:** 249 Bobby Heenan, 273 Ring Bell Staff, 274 NON PLAYABLE
  CHARACTER, 276 (unnamed skeleton), 374 Paul Heyman, 444 Stephanie McMahon
  (manager slot), 554 Michael Cole, 663 Referee Chad Patton all have moveset
  records with ZERO moves assigned. They are the only 8 of 673.
- **Where:** movesets_raw.json (673 records; 8 with empty slot lists).
- **Why notable:** The game gives managers and staff moveset records but no
  moves — and it confirms 276 is a non-wrestler staff slot.

### 32. Movesets cluster into 54 shared templates (265 of 673) — VERIFIED
- **What:** Only 462 distinct movesets exist for 673 moveset records. The
  200 CAS templates share ~4 movesets (47 + 36 + 8 + 2). Managers share three
  templates (Heenan/Heyman/Cole cluster is the empty one; Albano/Estrada/
  Custodian/Brother Love/Anonymous GM share one; Miss Elizabeth/Paul
  Bearer/Teddy Long/Troy Simpkin share another). Nick Aldis (1213) shares
  the generic MyRISE moveset with 14 fictional jobbers; Mike Rome (684)
  shares the REFEREE moveset; the Hex family (1468–1471) share one moveset;
  era variants share movesets (Rock 100 = 1413, Undertaker 103 = 1412, Mick
  Foley 144 = Mankind 246, RVD 116 = 1338, Kurt 105 = 1418).
- **Where:** movesets_raw.json; `wave2/output/moveset_clusters.json`.
- **Why notable:** Most "movesets" in the game are copies — the unique
  movesets (like 106, 1010–1015, 264, 418) stand out as genuinely built
  characters.

### 33. The full 40-team stable table, with managers in the member lists — VERIFIED
- **What:** Stable_TeamsTable.jsfb decodes to 40 teams with SDB-resolved names
  and member charIds — including THE WILD SAMOANS with **Captain Lou Albano
  (1238)** as third member, THE ISLANDERS with **Bobby Heenan (249)**, nWo
  (Hogan nWo, Hall, Nash, Syxx, Bischoff), THE VISION (Reed, Breakker,
  Heyman, Logan Paul, Theory; sub-team THE BRONS), MFT (Solo, Tama Tonga,
  Tonga Loa, JC Mateo, Talla Tonga), WYATT SICKS (Howdy, Gacy, Lumis, Rowan,
  Nikki Cross), MOTOR CITY MACHINE GUNS (Shelley + Sabin — confirming find
  #22), and TWO Punk/Lee teams: `AJ LEE '15 & CM PUNK` (312 + 383) and
  `AJ LEE & CM PUNK` (312 + 1427). Plus RHIYO (Rhea + IYO), LIV/DOM and
  FINN & JD sub-teams inside Judgment Day, LOS GARZA inside Legado.
- **Where:** Stable_TeamsTable.jsfb.json; `wave2/output/teams_table.json`.
- **Why notable:** The team table is a second roster — and it puts the
  managers (Albano, Heenan) inside the teams they manage.

### 34. Cutscene anatomy: 11,898 files, zero names in the paths — VERIFIED
- **What:** All 11,898 Cutscene files are .jsfb with NUMERIC filenames:
  CaeAdvanced 8,225 (ids 1000100–1427073), CutsceneAssembly 3,371 (ids
  100–29012), Lights 246 (folders keyed by cutscene id — 204 overlap
  CutsceneAssembly ids, NOT charIds), ListData 35, Sequences 19, root 2
  (CdefDatabase.jsfb, CsaDatabase.jsfb — the cutscene indexes). Zero person
  names and zero story keywords (MyRISE/Showcase/Island/raw/smackdown) appear
  in any cutscene path. The named content is in ListData: CutsceneCastData,
  **CutsceneNpcCast**, CutsceneFallbackData, EntranceMotionTableData, four
  Manager*SettingData files, StableEntranceListData — all still undecoded
  (they live in bf01 on the VM). Sequences include **RheaFireworks** (Rhea
  Ripley's pyro), LaserDemoSequence, TauntBoo, TauntCamera.
- **Where:** bf01 catalog, Cutscene/*.
- **Why notable:** The cutscene content is only inside the binaries — but the
  cast indexes exist and are named. CutsceneNpcCast is the next decode target.

### 35. MyCAREER prototype + last year's MyRISE shipped in the game — VERIFIED
- **What:** Features/MyCAREER/Prototype/ holds 16 files: PrototypeChapter,
  PrototypeMaster, 10 Prototype_DCS files (5555501–5555510 + master), and 3
  test cutscenes — Marcus_CS_Test_25/26/27_CS.jsfb (Marcus = the MyRISE
  protagonist name; Marcus Brown is charId 1475). Features/MyCAREER/
  PreviousYear/ holds 24 files of the full 2K25 MyRISE: DynamicCharacters,
  DynamicCostumes, DynamicStoryDataReplacement, SocialMediaStories,
  RISEMatchLists, CareerChaptersMaster (+ Female), Story_8010000.
- **Where:** bf01 catalog, Features/MyCAREER/*.
- **Why notable:** Prototype test scenes and the entire previous year's story
  mode shipped inside 2K26.

### 36. Two debug menus ship in the game — VERIFIED
- **What:** UI/Projects/2K21_options/options_debug_menu.jsfb and
  UI/Projects/2K22_MyFaction/myfaction_debug_menu_layout.jsfb — debug menus
  from 2K21 and 2K22 still in the files. Plus debug VFX: a Chyna debug
  particle (vfx_0624_chyna_debug.jsfb) and a Soul Siphon payback debug loop
  (vfx_soul_siphon_payback_loop_debug.jsfb, in a wwe24_gamePlay folder), a
  test animation clip (test_anim.clips), and TestCASFaceOutput.jsfb.
- **Where:** bf01 catalog.
- **Why notable:** Debug tooling from three different years' games is still
  in the shipping build.

### 37. TBD Theater arena + TBD superstar particle + TBD microphone — VERIFIED
- **What:** Arena/Stadium/TBD_Theater/ (plus TBD_Theater_TBD and
  TBD_Theater_Underground variants), TBD barricade and ceiling-lighting
  sets, Particle/Superstar/0377_TBD.jsfb, and a full prop set for
  6007_TBD_Microphone (model, textures, havok). See find #29: TBD is the
  MyRISE faction, so these are its arena/props.
- **Where:** bf01 catalog.
- **Why notable:** An entire unreleased/placeholder arena with three
  variants, plus a TBD-branded microphone prop.

### 38. 188 2K21 files + 91 2K20 files still ship in 2K26 — VERIFIED
- **What:** Whole 2K21 UI projects (CAA custom arena, character select,
  create-a-championship, create-common, options) and 2K20 UI assets
  (textures, animations, common HUD) — 279 files from two older games.
- **Where:** bf01 catalog, UI/Projects/2K21_* and UI/Assets/2K20_*.
- **Why notable:** Two generations of UI leftovers ride along in the build.

### 39. Sixteen era referee looks on four generic slots + a hidden named referee — VERIFIED
- **What:** RefereeSelect.jsfb (61 records) maps era referee labels to the
  generic slots 255/260 (male) and 259/261 (female): STANDARD 1–4, OLD
  SCHOOL 1–2, NXT, NXT 2.0, SMACKDOWN! '09, ECW '06, ECW OLD SCHOOL 1–2,
  WCW 1–2, WORLD CLASS, JAPAN CIRCUIT. Named referees map 1:1 to charIds
  649–671 — including **Daphanie LaShaunn (665)**, a named referee the
  wave-1 catalog work had not surfaced. Three RefereeSelect records are
  empty placeholders (no label, no charIds — only f4=f6=1472790114, a value
  in neither SDB).
- **Where:** RefereeSelect.jsfb.json; ENG.sdb referee labels.
- **Why notable:** Extends wave-1 find #4: the era referee system is much
  bigger than the ECW variant, and Daphanie LaShaunn was hiding in it.

### 40. Nine unnamed slots have titantron/entrance setups but no titantron video — VERIFIED
- **What:** Entrances_SuperStarTronSetup.jsfb gives entrance keys
  (ent_XXXX_0_0) to 418 TRIPLE H '08, the whole 780–787 MyRISE story block,
  and 983 DOINK — all with inventory has_titantron=False (no video files in
  bf01). 787's setup borrows Jimmy Hart's (601) entrance assets (f7–f12 =
  601000); 782–786 have partial setups (f6 only).
- **Where:** Entrances_SuperStarTronSetup.jsfb.json (302 records).
- **Why notable:** These slots are entrance-wired but video-less — the
  tron setup exists, the video doesn't.

### 41. Ava Raine lead: charId 1214's handle is @avawwe_ — VERIFIED (lead, not proof)
- **What:** CharId 1214's profile carries only "AVA" on every name field —
  but its social handle is `@avawwe_`, matching Ava Raine's real WWE handle
  pattern. The other two Avas are Ava Moreno (792/1462, a MyRISE character).
- **Where:** CharProfileTable f12 (id 4164716103).
- **Why notable:** The strongest evidence for which slot is the real Ava
  Raine — but the profile gives no last name, so it stays a lead.

### 42. Cutscene test matches + test live events in the strings — VERIFIED
- **What:** ENG.sdb holds `WR080/WR090/WR140/WR150 Cutscene Test Match`,
  `Test UTC Live Event 1`, `Test Live Event 18`, `TEST ARC CARD 3`, `This is
  a test promo.`, plus `This is unused` (×2) and `UNUSED` (×5) strings, and
  a `Do Not Use` / `NOT USED` pair.
- **Where:** ENG.sdb.
- **Why notable:** Test content strings shipped in the string database —
  the test matches even have WR codes.

### 43. Nintendo Switch 2 control text is in the strings — VERIFIED
- **What:** ENG.sdb id 961808631 is a diving-attack tutorial that names the
  Switch 2 controller: "When using a single Joy-Con 2, [button] is not used
  for climbing..."
- **Where:** ENG.sdb.
- **Why notable:** Switch 2 (Joy-Con 2) support text is in the shipped
  2K26 strings.

### 44. FleetCenter_New arena ships with full collision data — VERIFIED
- **What:** Arena/Stadium/FleetCenter_New/ — a new FleetCenter arena
  (Boston's FleetCenter, an ECW-era venue) with layout, collision (.bdy/.idx)
  and AI collision files. It is the only stadium in bf01 with its own
  collision_ai files in the rare-extension set.
- **Where:** bf01 catalog, Arena/Stadium/FleetCenter_New/*.
- **Why notable:** A "new" version of a classic venue, fully collisioned,
  sitting in the arena files.

### Wave-1 corrections from wave 2
- **Find #6 (sentinels): RESOLVED** — see find #23. They are DUMMY template
  profiles, not people. 65535 is an additional profile row (937th charId).
- **Find #7 (short-name backstage figures): RESOLVED** — see find #22. The
  joins unmasked 205 via stars + 42 via profiles. Corrections to the wave-1
  guesses: Ava = Ava Moreno (MyRISE), NOT Ava Raine (1214 is the Ava Raine
  lead, find #41); Gunther (882) = Gunther McGirder, a fictional character;
  Chris (1343) = Chris Sabin; Jay (453) = Jay Pierce; Piper (969) = Piper
  Niven; Matt (1097) = Matt Ador. Adam = Adam Pearce, Nick = Nick Aldis,
  Eric = Eric Bischoff, William = William Regal, Marshall = Marshall
  Thompson (referee) all confirmed.
- **Find #5 (CAS templates): CONFIRMED as DUMMY profiles** — 199 of 200 carry
  the DUMMY_REAL_NAME_ERA_0000 profile (3000 is the blob); they share ~4
  movesets (find #32). They stay unnamed templates per Mars's order.
- **Find #20 (178 unnamed with movesets): UPDATED** — now 145, after 33 of
  the 38 profile-unmasked slots turned out to have movesets.
