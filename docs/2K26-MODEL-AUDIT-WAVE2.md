# 2K26 Model Audit — Wave 2 (2026-11-22)

Wave 2 ran the SDB charId name join, solved the sentinel slots, mined the
11,898 cutscene files, and swept the catalogs + string database for more
hidden finds. Wave 1's deliverables are untouched; this doc and
`2k26-model-audit-w2.json` carry the wave-2 results.

**Standing rules (unchanged):** canon names are Mars's call only — this audit
proposes working labels, never canon names. No invented numerology/astrology.
Every unnamed person-slot gets used (proposed number + moveset source).

## Headline numbers

| | Wave 1 | Wave 2 |
|---|---|---|
| charIds | 936 | **937** (65535 found) |
| NAMED | 257 | **504** |
| FIRST_NAME_ONLY | 278 | **69** |
| UNNAMED | 401 | **364** |
| Unnamed with movesets | 178 | **145** |

Newly named in wave 2: **247** (205 via the MyGM stars table, 42 via the
CharProfileTable name fields). 21 more first-only slots got fuller/era names
from the profile table (e.g. CM PUNK '11, THE ROCK '99, EL HIJO DEL VIKINGO).

## 1. The name joins

### 1a. MyGM stars table — 205 unmasked

`GMMode_stars.jsfb.json` (479 records = exactly the 479 in_myGM charIds)
carries **f3 = first/short name** (plain string, 479/479) and **f5 = last
name** (plain string, 350/479; the other 129 carry a small-int marker 44–76
meaning "no last name in file"). Joining f3+f5 to the inventory unmasks 205
of 278 first-name-only slots. 73 stay first-only (mostly genuine mononyms:
Lita, X-Pac, Big E, Omos, Muta, Abyss, Umaga, R-Truth, Triple H, Rock, plus
fictional one-namers like Slade, Tavish, Kombucha, Mr. Higglesby).

The stars table also carries f14 (hometown SDB id — verified: The Rock →
"MIAMI, FL", Austin → "AUSTIN, TX", Regal → "BLACKPOOL, ENGLAND") and f17
(a large u32 that resolves in NEITHER ENG nor Orion SDB — purpose unknown).

**Wave-1 ambiguities resolved:** 1343 Chris = **Chris Sabin** (1342 is Alex
Shelley — the Motor City Machine Guns pair, confirmed independently by the
TeamsTable); 453 Jay = **Jay Pierce**; 969 Piper = **Piper Niven**; 1097
Matt = **Matt Ador**; 882 Gunther = **Gunther McGirder** (fictional — the
real Gunther is 911); 792/1462 Ava = **Ava Moreno** (MyRISE character, NOT
Ava Raine — "Ava Raine" has 0 exact hits in ENG.sdb).

**19 stars corrections to inventory names** (real names / spelling):
313 Road Dogg → Jesse James, 1104 Stacks → Channing Lorenzo, 576 Finn Bálor,
803 Candice LeRae, 923 Dominik Mysterio, 1045 Tony D'Angelo, 1231 Izzi Dame,
1235 Je'Von Evans, 1328 D-Lo Brown, 1496 Stephanie Helmsley, plus
nickname-stripping (Ravishing Rick Rude → Rick Rude, Macho Man Randy Savage
→ Randy Savage, etc.).

### 1b. CharProfileTable name fields — 42 unmasked

The movesets lane had only read field 0 (charId) of CharProfileTable.jsfb
(922 profiles). Wave 2 parsed the full nested profile records and found the
name fields, all SDB ids:

| field | meaning | example (The Rock, 100) |
|---|---|---|
| f6 | height, float32 cm | 196.0 |
| f7 | real name | THE ROCK |
| f8 | entrance name | THE ROCK |
| f9 | 2-line real name | THE ROCK |
| f10 | short name | THE ROCK |
| f11 | 2-line ring name | THE ROCK |
| f12 | social handle | @TheRock |
| f17 | weight, u16 lbs | 265 |
| f36 | real name (again) | THE ROCK |
| f30 | unknown hash (NOT in either SDB) | 3822591269 |

Resolution rates across the 892 nested profiles: f7 757, f8 755, f9 781,
f10 783, f11 786, f12 531, f36 753. Heights present for 553 profiles
(153–222 cm); weights for 792 (1–558 lbs; 1 lb = the dummy value).

**38 unnamed NEW_CHARACTER slots named** (full list in hidden-finds #21):
managers (Paul Bearer, Jimmy Hart, Captain Lou Albano, Armando Estrada,
Brother Love), announcers (Byron Saxton, Alicia Taylor, Spanish Announcers
1/2, Cathy Kelley), era variants (BROCK LESNAR '01, TRIPLE H '08, second
DOINK), NPCs (WWE CREW 1/2, SECURITY GUARD, MEXICAN SECURITY, THE
CUSTODIAN, NON PLAYABLE CHARACTER), MyRISE people (Troy Simpkin, Mark
Thompson, Tasia Meadows, Robyn Rae, Buzz, Robert Inkan, Marcus Brown, The
Archetype), and the set men (Hacker Johnny Gargano, Powerhouse/Technician/
Highflyer-Set Man), plus Tom the camera guy (822, @CameraGuyTom) and the
Move-Set Woman / Cutscene Woman Model (194).

**4 more from the still-first-only pool:** 454 MEILEE "FANNY" FAN, 1250/1251
MyRISE 2K22 MALE/FEMALE PLAYER, 1504 EL HIJO DEL VIKINGO.

**Stars vs profile agree 161 / differ 44** — the differences are era/variant
labels in the profile (SHAWN MICHAELS '97, STEPHANIE McMAHON (MANAGER),
DOMINIK MYSTERIO '23 (MASKED), THE FIEND BRAY WYATT '23, "ELITE" variants,
WM41, (WYATT SICKS), (BURNED), (REFEREE)), which identify WHICH version each
slot is. Both sources are right; the profile adds the era.

**1214 Ava: the Ava Raine lead.** Profile gives only "AVA" everywhere, but
f12 = `@avawwe_` — matching Ava Raine's real WWE handle pattern. Strong
lead, not confirmed (no last name in the profile).

### 1c. What the profile table does NOT name

Of the 152 unnamed NEW_CHARACTER slots: 38 named, 3 DUMMY (1021–1023),
26 empty-blob profiles, 85 nested-but-nameless. The 85 split into 35
skeleton (reserved empty slots, no data at all), 29 partial dummy (DUMMY
f9/f10/f11 only), 5 handle-only (@TBDWrestling, @WWE, @BCW, @LAW,
@LuchaMagica — promotion placeholders sharing one 219-slot moveset), 15
real bodies, 1 other (1014). The 42 ENTRANCE_RECORD slots (2100–2150) have
profiles with no name/height/weight at all (2100 is a blob) — they are pure
entrance-data records, not people.

## 2. Sentinels solved

65529–65534: identical DUMMY template profiles (`DUMMY_REAL_NAME_ERA_0000`
etc., weight 1 lb, no height). 65528: 6-byte blob, no profile body. 65535:
also a blob profile row — the null/None code itself (14,002 occurrences as
a null value in EntranceListData) — and wave 1's inventory missed it, so the
true roster is 937 charIds. The same DUMMY profile sits on 199 CAS templates
(3001–3199) and 1021–1023: 208 DUMMY profiles total. ENG.sdb holds 12
distinct DUMMY strings (including DUMMY_STABLE_NAME_0000 and
DUMMY_REAL_NAME_NOYEAR_0000 / DUMMY_RING_NAME_0000 variants the profile
table doesn't use).

## 3. Moveset forensics

- **54 identical-moveset clusters cover 265 of 673 movesets** (462 distinct
  movesets). CAS templates share ~4 movesets; managers share 3 templates;
  era variants share movesets with their base (Rock 100 = 1413, Undertaker
  103 = 1412, Foley 144 = Mankind 246). Nick Aldis shares the generic MyRISE
  moveset; Mike Rome shares the referee moveset.
- **8 empty movesets** (0 slots): Heenan, Heyman, Cole, Chad Patton, Ring
  Bell Staff, Stephanie (manager), NPC 274, skeleton 276.
- **Finisher leads** (slots 38–47 = signatures/finishers per the slot map;
  move 54650 is the mass-default finisher, used by 243 charIds): 106's
  finisher is Orton's (50670, Orton-only); 1014's are Piper Niven's;
  1015's are Omos's; 264 Brock '01 has an exclusive move (54742, used by
  nobody else); 418 HHH '08 confirmed by HHH finishers; 983 Doink
  confirmed by Doink (978) finishers; 194 Cutscene Woman shares Asuka's
  finishers + one exclusive move (39947); 822 Tom shares finisher moves
  with Vikingo.
- **The 1010–1015 block** (find #26) is the top remaining identification
  target: six real bodies + unique movesets, no names anywhere.

## 4. Cutscene mining

All 11,898 Cutscene files are .jsfb with numeric filenames — zero person
names, zero story keywords in any path. Structure: CaeAdvanced 8,225
(ids 1000100–1427073), CutsceneAssembly 3,371 (ids 100–29012), Lights 246
(folders keyed by cutscene id, not charId), ListData 35, Sequences 19,
root 2 (CdefDatabase.jsfb + CsaDatabase.jsfb — the indexes). The content is
only inside the binaries. **Next decode targets:** Cutscene/ListData/
CutsceneNpcCast.jsfb + CutsceneCastData.jsfb (the cast indexes),
CdefDatabase/CsaDatabase, and the four Manager*SettingData files — all in
bf01 on the VM, not extracted locally.

## 5. Other finds (see hidden-finds #29–44 for detail)

- **40-team stable table** fully decoded (names + members + sub-teams).
- **107 OLM_DLC codenames** in the SDB (six SEASON DLC10–60 slots).
- **TBD is the MyRISE player faction** (751 SDB hits).
- **MyCAREER prototype + 2K25 PreviousYear** files shipped (16 + 24 files).
- **Two debug menus** (2K21 options, 2K22 MyFaction) + debug VFX.
- **TBD Theater arena** (3 variants) + TBD particle + TBD microphone prop.
- **188 2K21 + 91 2K20 leftover files.**
- **16 era referee looks** + Daphanie LaShaunn (665) + 3 empty
  referee-select placeholder records.
- **9 unnamed slots with tron setups** (418, 780–787, 983).
- **Switch 2 Joy-Con text** in the SDB; **FleetCenter_New arena**;
  cutscene test matches + test live events in the strings.
- **RefereeSelect correction:** the 3 "unresolvable" records from earlier
  work are f2-ABSENT (not unresolvable) — identical empty placeholders
  with f4=f6=1472790114, a value in neither SDB.

## 6. Corrections to wave 1 (from the joins)

- Find #6 sentinels: RESOLVED (DUMMY templates + 65535).
- Find #7 backstage figures: RESOLVED (205 + 42 unmasked; Ava/Gunther/
  Chris/Jay/Piper/Matt guesses corrected).
- Find #5 CAS templates: CONFIRMED as DUMMY profiles sharing ~4 movesets.
- Find #20: unnamed-with-moveset now 145 (was 178).
- RefereeSelect: 0 f2 values unresolvable in ENG (3 records have f2 absent).
- Raw-int scans of decoded tables produce false positives (small ints
  coincide with charIds): StarPhrases has NO unnamed charIds; WeightClassData
  is 4 definition records, not per-character data; TeamsTable f0 is a TEAM
  id (team 106 = AJ Lee & CM Punk, not charId 106). Field-level checks are
  authoritative — all wave-2 claims above are field-level.

## 7. What remains unknown (wave 3 targets)

1. **1010–1015 identities** — finisher leads only (Piper/Omos). The Tier 4
   models or the cutscene cast tables may name them.
2. **106's identity** — Orton finisher lead only.
3. **Cutscene cast indexes** (CutsceneNpcCast, CutsceneCastData,
   Cdef/Csa databases) — undecoded; need bf01 files from the VM.
4. **Profile f30** — a per-character hash in no SDB (Rock: 3822591269).
   Possibly a model/attire key hash. Unidentified.
5. **Profile f29 vector** — 40 u32s repeating a 4-value pattern per
   character (Rock: 10000001–10000004 ×10; dummies: 2000/100001/4000001/
   4200001 ×10). Unidentified.
6. **Stars f17** — large u32, in neither SDB. Unidentified.
7. **The 26 blob + 35 skeleton slots** — no data in the profile table;
   only moveset clustering speaks for them (most share templates).
8. **1472790114** — the RefereeSelect placeholder value, in neither SDB.

## 8. Files

Wave-2 scripts + outputs: `~/workspace/bannon-2k26-model-audit/wave2/`
(`join_names2.py`, `extract_profile_names.py`, `join_profile_names.py`,
`census_noname.py`, `moveset_signatures.py`, `finisher_ids.py`,
`finisher_summary.py`, `mine_cutscenes.py`, `mine_cutscenes2.py`,
`job4_sweep.py`, `verify_job4.py`, `verify_job4b.py`, `verify_job4c.py`,
`teams_extract.py`, `build_audit_w2.py`; outputs in `wave2/output/`).

Deliverables: `deliverables/docs/2K26-HIDDEN-FINDS.md` (wave-2 section,
finds 21–44), `deliverables/docs/2K26-MODEL-AUDIT-WAVE2.md` (this doc),
`deliverables/assets/data/2k26-model-audit-w2.json` (937 entries with
`wave2` blocks; slugs unchanged, previous names preserved).

Sources: CharProfileTable.jsfb (922 profiles, md5 e68db534839ad9d37f4f5bfc1693e9be,
`~/workspace/moveset-library-2k/work/vm-data/`), GMMode_stars.jsfb.json,
ENG.sdb + ENG_Orion.sdb decoded strings (PR #227; protected copies in
`wave2/inputs/`), movesets_raw.json (673 movesets), Stable_TeamsTable /
RefereeSelect / TronSetup / StarPhrases decoded tables, bf01/bf02/bf50
catalogs. No PR pushed — awaiting parent direction.
