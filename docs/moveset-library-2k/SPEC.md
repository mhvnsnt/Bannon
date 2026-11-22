# WWE 2K Moveset Library — SPEC

**Goal 1 of the moveset-library-2k job (Mars, 2026-11-20 ~08:59 EST).**
**Status:** SPEC COMPLETE 2026-11-20. Built from the actual 2K26 game files
(FitGirl v1.06, bakedfile01/02/03/52 extracted subsets on the Oracle VM),
the 2K19 modding community's documentation (Genesis User Guide v1.05,
Data Editor / Smacktalks), and our pulled VPW2/KoC2/No Mercy data.
**No pushes.** Nothing in this spec is a guess without a label: every number
below was counted by a script from the files, and every open question is
listed in §5 with how to close it.

**How it was built (pre-made parts first):** the hunt found the community
parts before any decoding started — Aurora CAK Foundry source (GPL-3.0,
already on the VM), CakeTools, WrestleMINUS, Genesis (2K19 suite, User
Guide PDF saved in `sources/2k/`), Cave Waverider's Data Editor docs, and
the Smacktalks `.jsfb`/charactermapping tutorials (see `SOURCES.md`).
The one thing no pre-made part covers is the **2K26 `.jsfb` moveset
tables themselves** — the community consensus (Smacktalks, 2021) is that
"there is no tool to open them" and they can "only be modified using HxD".
So the tables in §1.3–1.6 were decoded from scratch here, with a generic
FlatBuffers walker (scripts in `work/`). That decoding is the new work;
everything else in this spec stands on the pre-made parts.

## Headline numbers

| What | Count | Source |
|---|---|---|
| 2K26 move records (CAMMoveData) | **14,999** | `bakedfile02/MoveData/CAMMoveData.jsfb`, 3,698,880 B |
| Real move names in CAMMoveData | 8,516 records / **8,166 distinct** | same file, field f0 |
| "TBD" placeholder names | 5,596 records (37%) | same file — real assignable moves, names elsewhere/placeholder |
| Unnamed records | 887 (6%) | same file, f0 absent |
| Distinct base names (number stripped) | **5,352** | e.g. "Wake Up" has 40 numbered variants |
| Distinct move IDs (CAMMoveData f1) | **8,167 values incl. 65535 = unassigned** (1,569 records) | f1 = the moveset move ID |
| Wrestlers with movesets | **673** (slot IDs 100–3099) | `bakedfile02/Roster/CharMoveSetDataTable.jsfb`, 5,230,920 B |
| Wrestler profiles | **922** (incl. 8 system IDs 65528–65535) | `bakedfile02/Roster/CharProfileTable.jsfb`, 670,216 B |
| Move slots per wrestler | **358** | every one of the 673 movesets |
| Assigned slots (all wrestlers) | 156,905 / 240,934 (65.1%) | slot field 0 present |
| Combo linker sets | 118 | `MoveSetComboLinkersTable.jsfb` |
| 2K19 moveset slots (older gen) | 300+ per wrestler, ~12–20 KB `.moveset` | Genesis User Guide v1.05 |
| Bannon's current 2K model | 109 slots, 175 moves | `src/data/moveset2k.ts` (wwe2k-wireup) — see §1.8 |

---

## 1. 2K's moveset file organization, as actually found

### 1.1 Archive layer — CAK / bakedfile (2K20 and later)

2K20 dropped the 2K19 `.pac` layout and moved to **`.cak` archives**
(`bakedfileNN.cak`). 2K26 v1.06 ships **14 CAKs** (00, 01, 02, 03, 50,
51, 52, 56, 57, 60, 61, 80, 90, 100). Format: **FDIR v9.9** directory,
per-file Oodle compression, archive-key de-obfuscation (u32 key per CAK).
Proven tooling, already in hand: **Aurora CAK Foundry source v1.7.9.b
(GPL-3.0)** — `/data/2k/tools/cak-src/` on the VM, Node.js reader +
built C# `AuroraCakHelper.exe` (uses the game's own `oo2core_9_win64.dll`
under Wine). 6 of 14 CAKs are extracted (00/01/02/03/50/52); the other 8
are disk-blocked on the VM (1.2 GB free as of 2026-11-20 ~09:30 — see §5).
Catalogs for the 6 done CAKs are local:
`~/workspace/bannon-verify-and-complete/lanes/sourcing-2k25-2k26/bakedfileXX-catalog.json.gz`.

Inside a CAK, files live in plain folders: `Characters/`,
`MoveData/`, `Roster/`, `Animation/`, `Arena/`, `CAS/`, `Gameplay/`,
`Sdb/`, `UI/`, … — the catalog gives every file's path, sizes, hash,
and chunk map. **Moveset data lives in bakedfile02 (all data tables)
and bakedfile01 (MoveData + UI).**

2K19 and earlier: `.pac` archives (`EPK8` container, 16 KB header,
slot ID stamped at offset `0x80C`), `pac/ch/chXXXYY.pac` character
files, `chunk0.def` file index. See §1.7.

### 1.2 The `.jsfb` layer — these files ARE FlatBuffers

**Discovery (this spec, verified by parsing all 7 moveset tables):**
every `.jsfb` file is a **Google FlatBuffers** buffer:

```
offset 0: u32  root-table offset (12, 16, or 20 in the files examined)
offset 4: 4-byte file identifier — 'CMov', 'Char', 'Move', 'Inva', 'Game'
offset root: FlatBuffers root table (i32 vtable offset, then fields)
```

The root table in every moveset file holds a single field: a **vector
of record tables**. Records are found by following uoffsets; vtables
cluster at the end of the file (FlatBuffers builds back-to-front, so
the lowest entries sit at the highest addresses — matching the
Smacktalks observation that "the lowest value entries are at the
bottom in 2K20 files"). No schema (`.fbs`) file ships with the game,
so field meanings below were established structurally (field kinds,
value distributions, cross-file ID joins) — §5 lists the fields whose
meaning is still open. Scripts: `work/jsfb_walk.py` (generic walker),
`work/jsfb_stage2.py` (table-following survey), `work/jsfb_stage3.py`
(moveset dump), `work/jsfb_stage4.py` (full CAMMoveData extraction).

### 1.3 The moveset tables (bakedfile02 + bakedfile01)

All paths are inside the extracted subsets on the VM
(`/data/2k/extracted/2k26-subsets/`) unless noted. Local copies of the
7 key files are in `work/vm-data/` (9.7 MB total, MD5s in the worklog).

| File | Size | Records | What it is |
|---|---|---|---|
| `bakedfile02/MoveData/CAMMoveData.jsfb` | 3,698,880 B | **14,999 move records × 56 fields** | THE move database. Field f0 = name, f1 = move ID, f3 ≈ unique u64 hash. See §1.5. File id `CMov`. |
| `bakedfile02/Roster/CharMoveSetDataTable.jsfb` | 5,230,920 B | **673 wrestler movesets** | One entry per wrestler: `{u16 charId, moveset table}`. Moveset = 358 slot tables + 5 + 36 + variable u16 vectors. See §1.4. File id `Char`. |
| `bakedfile02/Roster/CharProfileTable.jsfb` | 670,216 B | **922 profiles × 50–53 fields** | The 2K20+ POFO replacement: identity, body, attributes, abilities, paybacks, AI. All 673 moveset IDs have a profile; 249 profiles have no moveset (refs, announcers, managers, system). 8 system profiles at IDs 65528–65535. File id `Char`. |
| `bakedfile01/Roster/MoveSetComboLinkersTable.jsfb` | 5,304 B | **118 combo linker sets × 3 fields** | `{hash, name string, 8-byte pair}`. Names like "Vader 1", "Brawler 3", "Striker 10", "Technician 7", "Road Dogg 3", "Tommaso Ciampa 1". File id `Move`. |
| `bakedfile02/Roster/MoveSetPatch.jsfb` | 536 B | 3 root fields | A 9-entry patch list (u32 vector, values descending by 44: 392…68) + 1-element vector + empty vector. Semantics open. File id `Move`. |
| `bakedfile01/Roster/InvalidMovesetMoves.jsfb` | 56 B | 1 entry × 1 field | A single 8-byte value (two u32s: `0x8cfd138e`, `0x6dcf8969`). Probably a (character, move) exclusion pair. Semantics open. File id `Inva`. |
| `bakedfile01/Arena/Stadium/CAMoveSet_Blocker/CAMoveSet_Blocker.jsfb` | 272 B | 1 root, 7 fields | Arena-side moveset blocker (which moves are blocked in a stadium context). Mostly 1-element vectors + a u32 hash. File id `Game`. |
| `bakedfile02/Roster/TagFinisherData.jsfb` | 552 B | — | Tag finisher data. NOT yet examined (small; same treatment as the others will open it). |

**Catalogued but NOT pulled** (in the CAK catalogs, not in the
extracted subsets — the subsets skipped them; re-extraction needs the
CAK re-pulled from the FitGirl bins, disk-blocked right now):

| File | Size | Why it matters |
|---|---|---|
| `bakedfile01/CAM/MoveData.jsfb` | 12,436 B | "CAM" = Create-A-Moveset data — likely the editor's own move/category lists. |
| `bakedfile01/MoveData/AttackData.jsfb` | 473,392 B | Attack/damage data per move — the damage/stamina numbers the library needs. |
| `bakedfile01/MoveData/DamageLevelPresets.jsfb` | 208 B | Damage presets. |
| `bakedfile01/MoveData/HPDamagePresets.jsfb` | 876 B | HP damage presets. |
| `bakedfile01/Audio/AudioMoveData.jsfb` | 479,324 B | Per-move audio. (A second copy in bakedfile03 is 481,580 B — versions differ across CAKs.) |
| `bakedfile01/UI/Projects/2K21_CREATE/create_moveset/*.jsfb` (11 files) | 7.5 KB–1.3 MB each | **The in-game Create-A-Moveset editor UI definitions** — `moveset_mainmenu.jsfb` (1,052,040 B), `moveset_mainmenu_combo.jsfb`, `moveset_combo_select.jsfb`, `moveset_swap_moves_replace.jsfb`, `CAM_attributes.jsfb`, etc. These are the most direct route to the official slot-index → situation mapping (§5, gap G2). Newer/larger versions exist in bakedfile03. |
| `bakedfile03/UI/Projects/2K23_CommunityCreations/community_creations_preview_movesets.jsfb` | 165,560 B | Community Creations moveset previews. |

### 1.4 The moveset record — 358 slots (CharMoveSetDataTable)

Each of the 673 entries is `{u16 charId, moveset table}`. Char IDs are
the wrestler slot IDs (100–3099; 100 = The Rock per the Genesis guide's
slot table). The moveset table is **identical in shape for all 673
wrestlers**: 7 fields, object length 32 bytes.

| Field | Type | Length | Content (verified) |
|---|---|---|---|
| f0 | vector of slot tables | **358, always** | One table per move slot. See slot table below. |
| f1 | vector of u16 | **5, always** | 24 distinct values across all wrestlers, all in 29100–29125, **zero overlap with CAMMoveData move IDs**. Purpose open — NOT move IDs (candidates: combo/linker refs, AI archetype IDs). Most common: 29101 (809×), 29106 (440×), 29105 (432×). |
| f2 | vector of u16 | **36, always** | **36 move IDs** referencing CAMMoveData f1: 939 distinct values, **936 overlap CAMMoveData f1** (only 0 = empty, 4786, 59918 don't). 344 distinct 36-value patterns across wrestlers — genuinely per-character. Purpose open — candidates: assigned signature/trademark/favorite moves, or the moveset's "extra" assignments beyond the 358 slots. |
| f3 | vector of u16 | 0–8 (553 empty) | Variable-length. Contents not yet classified. |
| f4 | vector of 3 small tables | 3, always | Each table carries only a constant value 4. Probably vestigial/type markers. |
| f5 | vector of u16 | 2, always | 92 distinct patterns; (0,0) most common (237×), then (14,0), (265,0), (267,0)… Small IDs — **consistent with the 2 payback slots** (2K19 has exactly 2 payback slots: Level 1 + Level 2). Not proven — recorded as likely. |
| f6 | vector of u16 | 0–3 (590 empty) | Variable-length. Contents not yet classified. |

**Slot table** (358 per moveset; 240,934 total across wrestlers).
13 vtable shapes observed; the two common ones are "field 4 only"
(80,801 slots) and "field 0 + field 4" (152,000 slots).

| Field | Type | Present in | Content (verified) |
|---|---|---|---|
| f0 | u16 | 156,905 slots (65.1%) | **THE MOVE ID assigned to this slot.** 5,441 distinct values; **5,402 (99.3%) match CAMMoveData f1 move IDs.** Absent = empty/default slot. Varies per wrestler at the same slot index (e.g. slot 0: 40007 "Forearm Smash 1" ×117, 38002 "Cenation Punch 3" ×65, 38000 "Cenation Punch 1" ×50…). |
| f1 | u8 | ~5,287 slots | 12 distinct values: 1, 2, 3, 4, 5, 6, 7, 10, 11, 20, 60, 100. Looks like a weight/priority/level. Open. |
| f2 | u8 | 1,669 slots | Always 1. A boolean flag. Open. |
| f3 | u64/hash | ~2,600 slots | 42 distinct values, 8-byte hashes. A secondary reference. Open. |
| f4 | u32 | ~all slots | Small enum: 4 (238,279), 16 (1,664), 12 (984), 8 (2), 20/24 (1 each). Slot type/status. Open. |

Average fill: ~233 of 358 slots assigned per wrestler; ~125 empty.

**The 358-slot layout, derived from the data** (top assigned moves per
slot index across all 673 wrestlers; full per-slot table in
`work/slot_topmoves.json`). Slot indices are positional — the same
index means the same situation for every wrestler, exactly like 2K19's
fixed-position `.moveset` format. Situation labels below are INFERRED
from the moves assigned, not from a 2K label file (see §5 gap G2 for
the official mapping, which lives in the un-pulled UI files):

| Slot range | Fill | Inferred situation | Top moves seen there |
|---|---|---|---|
| 0–2 | ~83% | Standing strikes | Forearm Smash 1, Cenation Punch 1/3, Knife Edge Chop 9/11, Body Punch 1 |
| 3–7 | 75–80% | Standing strikes / running attacks | Gut Punch 2, European Uppercut 3, Double Axe Handle Combo, Brogue Kick 2, Shoulder Tackle 4 (TBD-heavy) |
| 8–11 | 75–84% | Running grapples/attacks | Neckbreaker 8, Thesz Press 1, Running STO 1, Chop Block 2/4, Enzu Lariat 2 |
| 12–22 | ~83% | Front grapples | Jumping Neckbreaker 1, Sleeper Slam 2, Sidewalk Slam 2, Suplex Toss 2, Biel Throw 1, Powerslam 6, Backbreaker, Military Press Drop 2, Fallaway Slam 3, Alabama Slam 1, DDT 1 |
| 23–32 | 75–84% | Rear grapples | Rear Forearm Smash, Back Suplex 1/5/8, Electric Chair Drop, Russian Leg Sweep 1, Torture Rack Slam 1, German Suplex 3, Full Nelson Slam 1 |
| 33–34 | 81–91% | Corner | Dominator 1/2, Five Knuckle Shuffle 1, Arm Drag 2 |
| 35–36 | 4–20% | Top-rope / rare | Superplex/Falcon Arrow Combo, Super Chokeslam 1, Spike DDT 2 |
| ~60 | 84% | Seated/ground strikes | Seated Dropkick, Rapid Knee Drops 2 |
| ~84 | 76% | Ground grapples | Wheelbarrow Flapjack, Heel Hook Stretch, Knee Slam |
| ~108 | 84% | Corner running | Front Dropkick 2, Corner Running Splash 2 |
| ~132 | 75% | Apron | Apron Hip Toss, Spike DDT 3 |
| ~156 | 38% | Springboard/diving | Vaulting Body Press, Springboard Elbow Drop 1 |
| ~180 | 2.7% | Tag-team | Midnight Hour, 1-D, Roundhouse Kick/Northern Grit Combo |
| ~204 | 99% | Rope climb (system) | Quick Rear Rope Climb ×664 — near-universal |
| ~228 | 99% | System (TBD) | TBD ×633 — a universal placeholder move |
| ~252 | 96% | Taunt/pose (system) | ID 17600 ×641 ("IYO SKY 1" / "Front Row Finger Point" share the ID) |
| ~276 | 99% | Taunts | Cool, Calm & Collected 1, Bring It On 7, Lean & Shake Head 2 |
| ~300 | 29% | Entrance/victory | Expert Squabbles, Free Bird 3, Knock Out Artist 2 |
| 325–349 | **0.0%** | **Unused/reserved in v1.06** | Empty for all 673 wrestlers |
| 350–357 | 0.9% | Nearly empty | STO Buckle Smash ×5 |

Fill by block: slots 0–149: 66–81%; 150–174: 35%; 175–299: 75–92%;
300–324: 35%; 325+: ~0%. The 2K19 comparison: Genesis documents
"over 300 move slots" and 18 move categories; 2K26's 358 slots with
this grouping is the same idea grown by one generation.

### 1.5 The move record — 56 fields (CAMMoveData)

All 14,999 records share one 56-field schema (vtable length 116).
Object length varies 80–96 bytes (trailing optional fields absent).
Field survey over all 14,999 records (`work/cam_moves.json`):

| Field | Kind | Present | Meaning (verified / inferred) |
|---|---|---|---|
| f0 | string | 14,112 (94%) | **Move name.** 8,516 real names, 5,596 "TBD", 887 absent. |
| f1 | u32 | 14,998 | **Move ID** — the ID slots reference. 8,167 distinct; 65535 = unassigned (1,569 records: reactions, reversals, weapon/system moves). Range 20–100000. |
| f2 | u32 | ~half | Small ints (e.g. 5). Open. |
| f3 | u64 | 14,999 | **Near-unique per record** (14,998 distinct) — almost certainly the record's unique hash/UID. |
| f4 | u32 | 14,996 | Second ID field. Equals f1 in 66.8% of records; differs otherwise (e.g. f1=65535 with f4=33504). Candidates: animation/clip ID, variant ID. Open. |
| f5 | u64 | 14,999 | Shared across variants: 9,692 distinct for 14,999 records. Candidates: base-move/family hash. Open. |
| f6–f9, f11–f13, f19–f31, f37–f53 | mixed | mostly absent | Optional/special-case fields. f8, f34, f51 absent in all sampled records (dead/reserved). Open. |
| f10 | vector | 14,999 | **Always length 7.** Fixed 7-element vector. Open (candidates: animation refs, position set). |
| f14 | string/vector | 14,999 | Mixed classification — likely a byte vector that often reads as `>>>>>` (0x3E runs). Open. |
| f15 | vector | 14,999 | **Always length 2.** Open. |
| f16, f17 | scalar/table | ~87% | Usually present scalars. Open. |
| f18 | vector | 14,999 | **Always length 1.** Open. |
| f32 | sub-table | 14,999 | 3–5 fields; shapes (10,16,3) ×9,385 / (10,12,3) ×3,303 / (12,20,4) ×2,240. Open (largest sub-table — likely animation/damage core). |
| f35, f36 | sub-table | 14,999 | Usually EMPTY tables (11,219 / 14,441 empty). Optional sub-data. Open. |
| f54, f55 | sub-table | 14,999 | Mixed: often empty, sometimes 1–12 fields. Open. |

**Move ID model (important, verified):** one move ID maps to **1+
records** — animation variants share an ID (2,429 IDs have >1 record,
max 35). Example: ID 155 = Giant / Quick / Normal / Slow / Five Star
Rope Climb + IYO SKY Rope Climb 1. The moveset references the ID; the
game picks the variant (by wrestler/size/style — mechanism open).
Conversely, 103 display names have >1 ID (e.g. "Slingshot Spear" =
45801 and 45835) — same name, different records. **Neither names nor
IDs are unique keys in 2K26's data; the pair (ID, record) is.**
The full ID → names map is in `work/cam_move_names.json` (8,084 IDs
with names).

**Numbered variants are the 2K norm:** names carry numeric suffixes
("Enzuigiri 6", "DDT 1", "Wake Up 9"). 5,352 distinct base names
underlie the 8,166 distinct full names. Most-variant bases: Wake Up
(40), Champion (29), Challenger (28), Crowd Approval (27), Clothesline
(24), Spinebuster (21), Fired Up (20), Powerbomb / Chokeslam / Knee
Drop (18), Spear / Headbutt (17). This matches Mars's standing rule
that every new animation/tweak gets a NEW MOVE with a NEW NAME — 2K
already works that way.

**Name patterns encode situations.** A large share of names are
structured: `<context> - <move> - <target/state>` ("Safety Cone -
Strike - Target Seated / Kneeling", "Ambulance - Running Clothesline -
Reversal"), plus suffixes `- Reversal`, `- Miss`, `- Sync`, `- Escape`.
Whole families exist for 2K26's match types and environments:
Trench/WarGames, Ambulance, Casket, Inferno, Announce Table, Barricade,
Shopping Cart, Car, Weapon (Chair/Kendo/Basketball/Megaphone/Sword/
Stop Sign/Safety Cone/Urn), Chain Wrestling, Trading Blows, Payback
moves, "Giant Override" moves, "Reach" moves, "Drive"/"Drag" moves.
These are 2K26-system moves with no VPW2/KoC2 equivalent — they stay
2K-only in the library (§2.4).

**The TBD problem:** 5,596 records (37%) are named "TBD" and 887 have
no name at all — but TBD records ALL carry real move IDs (only 19 are
65535) and ARE assigned in movesets (e.g. slot 228 is TBD for 633 of
673 wrestlers). Their display names must live in a string table
elsewhere (not yet located — candidates: the `Sdb/` database files in
bakedfile03, or UI string tables) or are genuinely unfinished in
v1.06. **The library must not treat "TBD" as a name** — TBD records
enter the library as ID-only entries until their display names are
recovered (§5 gap G3).

### 1.6 How the pieces join

```
CharProfileTable (922) --charId--> CharMoveSetDataTable (673)
CharMoveSetDataTable.f0[slot] --move ID (u16)--> CAMMoveData.f1 (8,167 IDs)
CAMMoveData.f1 --1..N--> CAMMoveData records (14,999; animation variants)
CharMoveSetDataTable.f2[36] --move ID--> CAMMoveData.f1 (same ID space)
MoveSetComboLinkersTable (118) --name--> combo linker sets (linkage open)
MoveData/AttackData.jsfb (NOT pulled) --?--> damage/stamina per move (open)
Animation/*.clips + .adefs --?--> animation clips per move (open)
```

Character folders (`Characters/<id>_<Name>_<year>/`) carry the models:
`BaseModel/baseModel.mcd` + `<Attire>/Attire.mcd` + textures. 157
`.mcd` files exist in the extracted subsets — **model geometry IS in
hand for the pulled wrestlers** (this corrects the stale memory line
that 2K26 had "textures only, no model geometry").

### 1.7 The 2K19 generation (for the editor's older-games support)

From the Genesis User Guide v1.05 (saved in `sources/2k/`, verified
against the PDF text) — the layout the 2K19-era files use, which the
moveset editor should also support since Bannon pulls from 2K19 too:

- **`.moveset` files:** ~12–20 KB binary, max payload `0x3000`
  (12,288 B). Fixed-position: each slot at a known byte offset, move
  ID written there. 300+ slots per wrestler. CCT-compatible 8-byte
  header: `08 01 88 04 9D 00 01 00`. **Pre-Match Warmup slots 1–5 must
  hold idle/non-combat animations only** — a combat move there crashes
  the game on entrance (the guide's "golden rule").
- **`.pofo` files:** ~480 bytes typical (max `0x1000`), the wrestler
  profile: identity, height (2-byte encoded value at 0x06–0x07),
  weight (0x28), gender (0x24), HP per body part (0x155–0x158, total
  at 0x154), 35 attributes (0x120), 10 ability slots + levels
  (0x1B1/0x19D), 2 paybacks (0x1D4/0x1D6), 55 skill flags (0x15D),
  6 personality traits (0x1C4), crowd signs (0x74). Full offset table
  in the guide's Appendix A4.
- **Genesis moveset editor:** 18 move categories with context-aware
  filtering; JSON export/import for pofos and movesets.
- **Data Editor (Cave Waverider):** the classic tool for
  `.moveset`/`.pofo`/`.team_info`/`.attire_names`; 2K20 movesets are
  3,424 bytes, wrestler info 956 bytes (Smacktalks). The "WWE 2K17
  Data Breakdown and Analysis" thread is the byte-by-byte breakdown
  of the older formats.
- **Slots:** slot IDs are the roster key (1–500ish standard,
  500–849 CAW, 807–811/850–899/950–999 CAWLESS-unlocked); attire
  index 0–9 encodes into `chXXXYY.pac` names (02 = ring, 04 =
  entrance for the same attire).

### 1.8 Bannon's current 2K model vs the real thing

Bannon already models a 2K-style moveset system (`src/data/moveset2k.ts`
on `wwe2k-wireup`, 109 slots, 19 paybacks, 175-move library,
`DT_BannonMoves_2K.json` in UE). Against the real 2K26 files:

| | Bannon now | Real 2K26 |
|---|---|---|
| Slots per moveset | 109 | **358** |
| Categories | 14 (STANDING/GROUND/CORNER/ROPE/IRISH WHIP/APRON/SIGNATURES/FINISHER/DIVING/SPRINGBOARD/HOLDS/MATCH TYPE/OTHER ATTACKS/PRE-MATCH) + 3 Bannon rows | 18 (2K19, Genesis) / slot ranges per §1.4 (2K26) |
| Signatures / finishers | 5 + 5 + super finisher | 5-value vector (f1, IDs 29100–29125, purpose open) + 36-value vector (f2, move IDs) — the real split is NOT 5+5 in the file layout |
| Paybacks | 19 defined, 2 slots | 2-slot vector (f5) — consistent |
| Combos | 30-combo system + Moveset DNA | 118 combo linker sets (MoveSetComboLinkersTable) |
| Move library | 175 moves | 14,999 records / 8,167 IDs / 5,352 base names |
| Move record | Power/StaminaCost/FromPosition/Styles/MoveClass + empty anim fields | 56-field FlatBuffers record (name/ID/hash/vectors/sub-tables) |

**Consequence for the editor build:** Bannon's 109 slots are a
*curated subset* of 2K's 358, not a 1:1 map. The editor should keep
the 109-slot curated view (it's the playable, human-scale editor) and
add the full 358-slot layout as the underlying model, with the
mapping in §2.2 as the bridge. Do NOT renumber Bannon's slots to
2K26's indices — the 2K26 indices are positional in a file format
Bannon doesn't write; Bannon's slot IDs are stable editor IDs.

---

## 2. Mapping our pulled moves into the 2K structure

### 2.1 Source inventories (verified counts, 2026-11-20)

| Source | Moves | Movesets | Location | Notes |
|---|---|---|---|---|
| **VPW2** | **2,543 unique moves**; 14,118 moveset entries (98 wrestlers, K1 count) | 98 wrestlers (101 JSON files in `moves-m1/.../vpw2/`, recount 14,605 entries incl. headers — K1's 14,118 is the verified moveset-entry count) | `~/workspace/bannon-verify-and-complete/lanes/moves-m1/build/assets/moves/vpw2/*.json` | ~85 categories (§2.2). Every move carries damage, spirit, anim ID, clip ref. Zero named moves lack clips. |
| **KoC2** | **3,022 moves** (rosterdb list; translations file has 3,019) | 155 wrestlers × 285 slots (+ variants; 24 of 44 compared wrestlers have alternate versions with different movesets) | `~/workspace/koc2-vpw2-moveside/work/koc2-rosterdb.json` + `~/workspace/koc2-english/work/translations-02008.json` | 25 slot categories (§2.2). Per-variant moveset arrays + specials (finisher/signature). Motion data + damage table undecoded. |
| **No Mercy** | **1,626 base moves** (2,900 distinct names incl. phases) | M3 universe | K1 lane (`assets/moves/ik/aki/`, Bannon PR #139) | Same engine family as VPW2; 605 full P1+P2 pairs. |
| **VPW2 ↔ KoC2 overlap** | 741 shared (451 exact + 290 family); 2,890 VPW2-only; 3,989 KoC2-only (44 wrestlers compared) | — | `~/workspace/koc2-vpw2-moveside/side-by-side.json` | ALL moves go in — shared AND unique (Mars 2026-11-20 ~08:58). |
| **Fire Pro World** | — | — | **No local extraction.** | Data-only contribution (movesets/lists/params — see below). Child B (Pancrase lane) is researching Fire Pro + KoC Red/Green for the 3 Pancrase guys. |
| **2K26 (target)** | 14,999 records / 8,167 IDs | 673 wrestlers × 358 slots | §1 | The structure everything maps INTO. |

**Related landing (2026-11-20 ~09:27, while this spec was being
written):** the VPW2+KoC2 moves landed in Bannon as **PR #165** (open,
mergeable, not merged): 1,515 distinct moves (560 VPW2 + 955 KoC2)
from 8,482 per-wrestler instances; all 560 VPW2 clip-linked to VPW2's
own clips; all 955 KoC2 gap-marked (MVS motion undecodable yet);
5 playable now (Ankle Lock, Frog Splash, Piledriver, Spear,
Spinebuster); naming collisions 0. **PR #165 is a subset of the
universes above** (it covers the side-by-side scope, not the full
2,543 VPW2 / 3,022 KoC2 move lists) — the library build in §4.3 still
works from the full §2.1 sources, and reconciles with PR #165's
entries rather than duplicating them.

**2D games contribute DATA, not animations** (Mars, 2026-11-20 ~09:14):
Bannon is 3D; Fire Pro and other 2D games give movesets, move lists,
logic, and params — never sprite animations. 2D→3D paths that work:
pose estimation from footage (MediaPipe, already in Bannon's mocap
pipeline) and rebuilding the 2D move in 3D from pooled 3D clips using
the 2D move as a timing reference. There is no sprite-to-3D button.

### 2.2 Category mapping tables

**How to read these:** each source category maps to a 2K26 slot range
(§1.4, inferred from assigned moves) AND to a Bannon 109-slot ID
(`moveset2k.ts`). The 2K26 range is the file-truth target; the Bannon
slot is the playable-editor target. Where a source category is finer
than 2K's (VPW2 splits Weak/Strong/Special/Maximum grapples; 2K26 has
one front-grapple run), the mapping preserves the source's strength
grade in the library entry's `source_grade` field (§4) and fans the
moves across the range's slots in strength order.

#### VPW2 (85 categories) → 2K26 slots / Bannon slots

| VPW2 category | 2K26 slots | Bannon slot(s) | Notes |
|---|---|---|---|
| Weak Arm Striking, Weak Leg Striking | 0–2 (standing strikes) | stand_light_* | Light strikes. |
| Strong Striking | 0–7 (standing strikes) | stand_heavy_* | Heavy strikes. |
| Combo Strike, Combo Stance | 0–7 | stand_light/heavy + combos | Combo strikes feed Bannon's combo chains too. |
| Weak Running Strike, Strong Running Strike | 8–11 (running) | run_strike | |
| Front Weak Grapple A/B | 12–22 (front grapples) | grapple_front_light | A/B are two weak-grapple sets — fan across the range. |
| Front Strong Grapple | 12–22 | grapple_front_heavy | |
| Front Special Grapple | 12–22 | grapple_front_heavy | Special = character-specific; keep `source_grade: special`. |
| Front Maximum Grapple | 12–22 | grapple_front_heavy + sig_* | Maximum ≈ finisher-tier; also eligible for signature slots. |
| Back Weak Grapple, Back Strong Grapple, Back Special Grapple | 23–32 (rear grapples) | grapple_back_light/heavy | Same strength split as front. |
| Irish Whip Grapple, Special Irish Whip Grapple | whip range (2K26 whip slots — exact indices open, §5 G2) | whip_normal/strong/corner | 2K26's whip slots are inside the 0–149 block; exact indices need the UI files. |
| Front/Back Running Grapple | 8–11 (running) | run_grapple | |
| Weak/Strong/Special Corner Grapple, Back Corner Grapple | 33–34 (corner) | corner_grapple_light/heavy | |
| Corner Striking | 33–34 | corner_strike | |
| Tree of Woe Striking | 33–34 | corner_tree_of_woe | |
| Turnbuckle Grab Reversal (Front/Back) | 33–34 | corner_* | Reversals — see note below. |
| Corner Stop Reversal, Irish Whip Counter, Run Evasion | — (system) | — | **No 2K26 moveset slot**: 2K handles these as system reactions, not assigned moves. Library-only entries (reversal data), not slottable. |
| Grapple to Apron, Grapple from Apron, Special Grapple from Apron | ~132 (apron) | apron_grapple_in, apron_suplex_out | |
| Apron Grapple Reversal | ~132 | apron_* | |
| Apron Strike to Ring / to Outside | ~132 | apron_strike_in/out | |
| Test of Strength | 12–22 | grapple_front_light | Chain/lockup — 2K has collar-and-elbow positions, not a Test of Strength slot; nearest fit. |
| Double Team Front/Back/Sandwich Grapple, Double Team Reversal, Double Team Post/Springboard Attack | ~180 (tag-team) | match_* / other_* | 2K26 slot ~180 is nearly empty (2.7% fill) — tag moves are rare in 2K26 data. Map here anyway; Bannon has no dedicated tag slots yet (gap — editor follow-up). |
| Counter Punch/Kick (+Special) | — (system) | — | System reversals; library-only. |
| Downed Strike, Running Downed Strike | ~60 (ground strikes) | ground_up/down_strike | |
| Sitting Strike | ~60 | ground_seated_strike | |
| Ducking Strike | 0–7 | stand_light_* | Ducking = crouched strike; nearest fit. |
| Cut Strike, Running Cut Strike | 0–11 | stand_*/run_strike | "Cut" = running cut-off attacks. |
| Downed Head/Legs Submission Face Up/Down, Sitting Head Submission Face Up/Down | ~84 (ground grapples) | ground_*_submission, hold_ground_sub_*, hold_limb_* | Face Up/Down maps to Bannon's ground_up/ground_down split. |
| Diving Attack to Standing/Ground, Running Dive, Plancha, Rope Splash Attack, Corner Splash Attack, Apron Dive, Running Apron Dive | ~156 + dive ranges | dive_top_standing/grounded, dive_middle_rope, dive_outside, dive_barricade | |
| Running Tope Feint | dive ranges | dive_outside | Feint = no-contact dive; keep `source_note`. |
| Springboard Standing/Grounded | ~156 (springboard) | spring_standing/running/corner/outside | |
| Rope Rebound Attack | rope range | rope_rebound_strike/grapple | |
| Waiting Stance, Introduction Taunt, Standing/Ducking/In Corner/On Post/Apron Taunt | ~276 (taunts) | taunt_crowd/opponent/wakeup/favorite, pre_taunt/pose | Introduction Taunt → pre_taunt; rest → taunt slots. |
| Back Grapple Reversal | — (system) | — | System reversal; library-only. |

**Reversal rule (VPW2 → 2K):** VPW2 has dedicated reversal categories
(Back Grapple Reversal, Counter Punch/Kick, Turnbuckle Grab Reversal,
Corner Stop Reversal, Irish Whip Counter, Apron Grapple Reversal,
Double Team Reversal). 2K26 does NOT assign reversals to moveset slots
— reversals are system data (the `Animation/` reversals.clips file,
62 MB in bakedfile01, is the reversal bank). VPW2 reversal moves enter
the library as entries with `slot: null` + `role: reversal` and their
AKI clip refs, so the engine can use them as system reactions. They do
NOT occupy a 2K slot.

#### KoC2 (25 categories, 285 slots) → 2K26 slots / Bannon slots

| KoC2 category (slots) | 2K26 slots | Bannon slot(s) | Notes |
|---|---|---|---|
| Strikes (0–7) | 0–7 | stand_light/heavy_* | 8 strike slots, button-mapped. |
| Dash Moves (8–19) | 8–11 | run_strike/run_grapple | "Homing Dash" — running attacks. |
| Counter Moves (20–23) | — (system) | — | System reversals; library-only (same rule as VPW2). |
| Corner Moves (24–35) | 33–34 | corner_* | |
| Clutch Settings (36–47) | — (setup) | — | **No 2K equivalent**: clutch/grapple-setup parameters, not moves. Library entries with `role: setup`, not slottable. |
| Front Clutch Moves (48–89) | 12–22 | grapple_front_light/heavy | 42 slots — the main front-grapple library. |
| Rear Clutch Moves (90–131) | 23–32 | grapple_back_light/heavy | 42 slots. |
| German Clutch Reversal (132–134) | — (system) | — | System reversal; library-only. |
| Face-up (135–146) | ~60, ~84 | ground_up_* | Ground moves vs face-up opponent. |
| Face-down (147–158) | ~60, ~84 | ground_down_* | |
| Clutch Pick-up (159–163) | ~84 | ground_*_grapple, ground_*_deadlift | Pick-up/deadlift moves. |
| Sitting Moves (164–167) | ~60 | ground_seated_* | |
| Kneeling Moves (168–175) | ~60, ~84 | ground_* | |
| All-Fours Moves (176–187) | ~84 | ground_*_grapple | |
| Top Rope Dives (188–195) | dive ranges | dive_top_* | |
| Outside Dives (196–203) | dive ranges | dive_outside/barricade | |
| Apron Dives (204–211) | ~132 + dive | apron_* + dive_* | |
| Over-Rope Grapples (212–221) | ~132 | apron_suplex_out | |
| Hidden Moves (222–249) | — (special) | sig_*/fin_* candidates | **28 hidden slots** — secret/unlockable moves. Map to signature/finisher slots where the move is finisher-tier; otherwise library-only with `role: hidden`. |
| Ground Clutch Reversal (250–261) | — (system) | — | System reversal; library-only. |
| Catch (262–270) | — (system) | other_comeback | Catch/counter-catch moves; nearest Bannon fit is comeback; 2K26 has no catch slot. |
| Double Team (271–273) | ~180 | (tag gap — see VPW2) | |
| Taunt (274–277) | ~276 | taunt_* | |
| Intros (278–283) | ~300 | pre_taunt/pre_pose | Entrance/intro animations. |
| Post-Match Taunt (284) | ~300 | taunt_crowd | Victory pose. |

KoC2 specials: each variant's `specials` list names its finisher and
signature(s) with slot + move — those map directly to Bannon's
`fin_*`/`sig_*` slots and to 2K26's f2 36-vector (the per-character
assigned-moves vector).

#### No Mercy → 2K26

No Mercy is the same AKI engine family as VPW2; its 1,626 base moves
use the same category system as VPW2 (Front/Back Weak/Strong/Special
grapples, strikes, dives, submissions — K1's `no-mercy/by-category/`
files). **Apply the VPW2 table above to No Mercy categories**; the only
difference is the source tag (`No Mercy`) in the name (§3). The K1
coverage file (`bannon-datatable-coverage.json`) already records which
No Mercy moves match Bannon's 175-move DataTable names (39
`name_potential` matches awaiting human confirmation).

#### Fire Pro → 2K26

No Fire Pro extraction exists locally yet, so there is no mapping table
here — it gets built the same way once Child B lands the Fire Pro data:
Fire Pro's move categories (it has its own grapple/strike/dive/submission
taxonomy per wrestler style) map onto the same 2K26 slot ranges by
situation. **Fire Pro contributes data only** (movesets, lists, params)
— no sprite animations (§2.1). The 3 Pancrase guys' Fire Pro movesets
are Child B's deliverable; when they land, they slot into this spec's
tables without changes.

### 2.3 Slot-assignment rules (how a pulled move gets a 2K slot)

1. **Situation first.** A move goes to the slot range matching the
   situation it is performed from (standing front grapple, rear
   grapple, ground face-up, corner, apron, dive…). Never by name
   similarity alone — "Suplex" appears in six different situations.
2. **Strength grade second.** Within a range, order by the source
   game's strength grade (VPW2 Weak < Strong < Special < Maximum;
   KoC2 clutch strength; 2K light < heavy). Fill light slots before
   heavy ones.
3. **One move, one slot per wrestler.** A wrestler's moveset assigns
   each move ID to at most one of their 358 slots (2K26's own data
   shows the same ID reused across DIFFERENT wrestlers, not within
   one moveset — spot-check before asserting; see §5 G7).
4. **Variants are separate moves.** Numbered variants ("Elbow 1",
   "Elbow 2") are distinct library entries with distinct IDs, exactly
   as 2K26 does it (5,352 base names → 8,166 distinct names).
5. **Reversals, setups, and system moves don't take slots** (§2.2).
   They enter the library with `slot: null` and a `role` tag.
6. **Empty slots stay empty.** 2K26 itself leaves ~35% of slots
   empty per wrestler. Don't pad with filler.
7. **Signatures/finishers are flagged, not just slotted.** A move
   that is a wrestler's finisher/signature in the source game gets
   `is_finisher`/`is_signature` + the Bannon `fin_*`/`sig_*` slot,
   and goes in the 2K26 f2-style assigned-moves vector.

### 2.4 What doesn't map

- **2K26-only systems with no VPW2/KoC2 equivalent:** Trench/WarGames
  moves, Ambulance/Casket/Inferno match moves, Announce Table,
  Barricade, Shopping Cart, Car, weapon moves (Chair/Kendo/Basketball/
  Megaphone/Sword/Stop Sign/Safety Cone/Urn), Chain Wrestling loops,
  Trading Blows, Payback moves, "Giant Override" moves, "Reach"
  moves. These stay 2K-only library entries; they are NOT targets
  for VPW2/KoC2 mapping.
- **VPW2/KoC2-only with no 2K26 slot:** reversal categories (system),
  KoC2 Clutch Settings (setup params), KoC2 Hidden Moves (mostly),
  Test of Strength (nearest fit only), Catch moves (nearest fit
  only). Library entries with `role` tags, no slot.
- **TBD records:** 2K26 moves with placeholder names enter the
  library as ID-only entries until display names are recovered (§5 G3).

---

## 3. Naming — Mars's scheme for the 2K library

**Rule (Mars, 2026-11-20 ~08:59, governing this library):**
collisions are disambiguated by **source-game prefix**: "KoC2 Elbow" /
"VPW2 Elbow", numbered "KoC2 Elbow 2" if the same game has two.
**No two moves share a display name.** This **supersedes** the older
N1 parenthetical convention ("Elbow (VPW2)") **for the 2K library**
— N1's 143 fixed collisions (parenthetical style) stay as they are in
the AKI/K1 files; the 2K library uses prefixes. When the same move is
published in both places, the 2K library entry carries the prefix name
and records the N1 name as `aka`.

**Algorithm** (applied at library build time, asserted at build —
the K1 build already asserts 4,169/4,169 unique display names the
same way):

1. Start from the source game's original name, unchanged
   ("pulled moves keep their original names" — Mars, 2026-11-19).
2. If the base name is unique across ALL sources in the library, the
   display name is the bare name ("Hell Throat Thrust").
3. If the same base name exists in 2+ sources, prefix with the source
   game: "VPW2 Elbow", "KoC2 Elbow", "No Mercy Elbow", "2K26 Elbow",
   "Fire Pro Elbow".
4. If the same game has 2+ moves with the same base name, number
   them in source order: "KoC2 Elbow", "KoC2 Elbow 2", "KoC2 Elbow 3".
   (2K's own data already numbers variants — "Elbow 1", "Elbow 2" —
   so 2K26 names usually survive unchanged; only cross-game collisions
   get the prefix.)
5. Same-name moves in different categories of one game that are
   genuinely different moves keep the category in the entry's
   `source_category` field, not in the display name — the number in
   step 4 is what disambiguates them.
6. "TBD" and empty names never become display names. TBD records get
   `display_name: null` + `move_id` until a real name is recovered.

**Worked examples:**

| Source moves | 2K library display names |
|---|---|
| VPW2 "Elbow", KoC2 "Elbow" | "VPW2 Elbow", "KoC2 Elbow" |
| KoC2 "Elbow" (×2 in KoC2) | "KoC2 Elbow", "KoC2 Elbow 2" |
| VPW2 "Hell Throat Thrust" (unique) | "Hell Throat Thrust" |
| 2K26 "DDT 1", VPW2 "DDT" | "DDT 1" (2K26 keeps its name), "VPW2 DDT" |
| No Mercy "Chokeslam", VPW2 "Chokeslam", 2K26 "Chokeslam" | "No Mercy Chokeslam", "VPW2 Chokeslam", "2K26 Chokeslam" |
| 2K26 "Spear" (17 variants: "Spear", "Spear 1"…) | As-is ("Spear", "Spear 1", …) unless another game also has "Spear" — then "2K26 Spear" etc. |

**Known collision scale (for the build):** K1 counted 186 base names
shared NM↔VPW2, 30 NM↔2K DataTable, 24 VPW2↔2K DataTable; 210 NM
names and 253 VPW2 names appear in more than one category of their own
game. N1 fixed 143 collisions in the AKI set. The full cross-source
collision count (VPW2 × KoC2 × No Mercy × 2K26 × Fire Pro) gets
computed at library build time from the name lists in §2.1.

---

## 4. What a 2K-style moveset library entry looks like

Two record types: **move entries** (the library) and **wrestler
moveset entries** (assignments). Both are JSON (matching Bannon's
existing `bannon_move_library.json` / DataTable JSON practice and
Genesis's JSON portability). Field names follow 2K26's own data
where a 2K26 equivalent exists (`move_id`, `slot`, `category`),
Bannon's where 2K26 has no equivalent (`bannon_slot`, `source_grade`).

### 4.1 Move entry — fully filled example (real data)

VPW2 "Hell Throat Thrust" (Abdullah the Butcher, Front Weak Grapple A)
as it enters the 2K library. Every value below comes from the M1 file
`moves-m1/build/assets/moves/vpw2/abdullah_the_butcher.json`
(move_id 1) plus this spec's mapping:

```json
{
  "library_id": "vpw2_hell_throat_thrust",
  "display_name": "Hell Throat Thrust",
  "source": {
    "game": "VPW2",
    "game_full": "Virtual Pro Wrestling 2 (N64, AKI)",
    "move_name_original": "Hell Throat Thrust",
    "move_id": 1,
    "category": "Front Weak Grapple A",
    "slot": 0,
    "menu_item": 1,
    "wrestler_source": "Abdullah The Butcher (VPW2 slot 97)",
    "source_file": "moves-m1/build/assets/moves/vpw2/abdullah_the_butcher.json"
  },
  "naming": {
    "collision": false,
    "aka": []
  },
  "mapping_2k26": {
    "slot_range": [12, 22],
    "slot_situation": "front grapple",
    "slot_strength": "weak",
    "bannon_slot": "grapple_front_light",
    "role": "move"
  },
  "combat": {
    "damage": 8,
    "damage_index": 17,
    "spirit_gain": 2,
    "spirit_drain": 3,
    "attack_param": 2,
    "defense_param": 0,
    "flags": 4,
    "mod_value": 170
  },
  "animation": {
    "clip_ref": "VPW2_ANIM_230A",
    "clip_file": "teardown/virtual-pro-wrestling-2/animations/clips/anim_230A.npy",
    "anim_id": 692,
    "file_id": "230A",
    "clip_frames": 32,
    "receiver_clip": true,
    "timing": {
      "damage_frame_start": 0,
      "damage_frame_end": 0,
      "first_vulnerable_frame": 255,
      "reversal_frame": 0,
      "breakaway_frame": 255
    },
    "ik": "see K1 lane assets/moves/ik/aki/vpw2/ (per-move IK/positioning/reaction)"
  },
  "twok26_equivalent": {
    "move_id": null,
    "note": "No 2K26 move shares this name; nearest 2K26 situation match is a front-grapple throat thrust (search CAMMoveData by situation, not name)."
  }
}
```

And the same shape for a native 2K26 move (real record: "DDT 1",
CAMMoveData record 7551):

```json
{
  "library_id": "2k26_ddt_1",
  "display_name": "DDT 1",
  "source": {
    "game": "2K26",
    "game_full": "WWE 2K26 v1.06 (FitGirl)",
    "move_name_original": "DDT 1",
    "move_id": 54650,
    "record_index": 7551,
    "record_hash_u64": 9229229628696731860,
    "family_hash_u64": 17629060505129559287,
    "source_file": "bakedfile02/MoveData/CAMMoveData.jsfb"
  },
  "naming": { "collision": false, "aka": [] },
  "mapping_2k26": {
    "slot_range": [12, 22],
    "slot_situation": "front grapple",
    "assigned_slots_all_wrestlers": 753,
    "role": "move"
  },
  "combat": {
    "note": "Damage/stamina numbers live in MoveData/AttackData.jsfb — NOT pulled yet (§5 G1). Do not invent values."
  },
  "animation": {
    "clip_ref": null,
    "note": "2K26 clip linkage (CAMMoveData f10/f32 sub-tables → Animation/*.clips) is still open (§5 G4)."
  }
}
```

### 4.2 Wrestler moveset entry — shape (modeled on CharMoveSetDataTable)

```json
{
  "wrestler": "Abdullah The Butcher",
  "char_id_2k26": null,
  "source_moveset": {
    "game": "VPW2",
    "slot": 97,
    "style": "wrestling",
    "moves_total": 152,
    "moves_linked": 109
  },
  "moveset_2k26_shape": {
    "slots_total": 358,
    "slots_assigned": 152,
    "slots_clip_linked": 109,
    "slots": [
      { "slot": 12, "move_id": "vpw2_hell_throat_thrust",
        "source_category": "Front Weak Grapple A",
        "bannon_slot": "grapple_front_light" }
    ],
    "assigned_moves_36": [],
    "combo_linkers": [],
    "paybacks": [],
    "note": "Slots follow §1.4 positions. The 36-vector holds the wrestler's signature/trademark assignments; paybacks are 2 slots. Fill from the source moveset via §2.2; leave the rest empty."
  }
}
```

### 4.3 Build rules for the library

- One JSON file per source game for move entries
  (`2k26.json`, `vpw2.json`, `koc2.json`, `no-mercy.json`,
  `fire-pro.json`), plus `index.json` (counts, collision report,
  build provenance) and one file per wrestler moveset under
  `movesets/<game>/<slug>.json`.
- Build asserts: no two display names alike; every slotted move has
  a valid 2K26 slot range + Bannon slot; every move ID resolves;
  every animation ref resolves to a real clip file or is explicitly
  `null` with a reason.
- Provenance on every entry: source game, source file, record IDs.
  Never a bare name without its source.

---

## 5. What's still unknown / missing

| # | Gap | Why it's missing | How to close it |
|---|---|---|---|
| G1 | **2K26 damage/stamina numbers** (`MoveData/AttackData.jsfb`, 473 KB; `DamageLevelPresets`, `HPDamagePresets`) | Catalogued in bakedfile01, not pulled in the subsets; bakedfile01.cak deleted after its subset pull. | Re-extract bakedfile01 from fg-01 bin (needs ~7 GB free: 4.32 GB CAK + 0.63 GB srep spill + 2 GB floor) and pull `MoveData/*` + `CAM/MoveData.jsfb`. **Blocked right now: VM disk is 100% full (1.2 GB free as of ~09:30).** Coordinator disk relief first. |
| G2 | **Official slot-index → situation mapping** (the exact meaning of each of the 358 indices) | §1.4's map is inferred from assigned moves. The authoritative map lives in the Create-A-Moveset UI files (`UI/Projects/2K21_CREATE/create_moveset/*.jsfb`) — catalogued, not pulled. | Same re-extraction as G1 (bakedfile01 + bakedfile03 UI files), then parse the UI `.jsfb` files with the walker in `work/`. Fallback: 2K19's documented slot layout (Data Editor / Genesis 18 categories) as a cross-check. |
| G3 | **Display names for 5,596 "TBD" + 887 unnamed CAMMoveData records** (43% of the move database) | Names aren't in CAMMoveData f0 for these records. They may live in the `Sdb/` database files (bakedfile03, 12 files / 50 MB, pulled but unexamined) or UI string tables. | Examine `bakedfile03/Sdb/*.sdb` (on the VM, pulled) for a move-ID → string table; if absent, check the UI string files once extracted. Until then: ID-only library entries. |
| G4 | **2K26 move → animation clip linkage** (which `.clips`/`.adefs` file plays for a given move ID) | CAMMoveData f10 (7-vector), f15 (2-vector), f18 (1-vector), f32/f54/f55 sub-tables are undecoded; the `Animation/` clips in the subsets (174 + 132 files) haven't been joined to move IDs. | Decode the f10/f32 sub-tables (their contents are probably clip hashes/IDs); join against the `Animation/` catalog (CaeAdvanced `.adefs`, Acts/Basic `.clips`, `reversals.clips`). Needs the `.clips`/`.adefs` format — check Aurora's Animation Toolchain/Converter source first (pre-made part, on the VM as SOURCE-INDEX entries, not yet downloaded). |
| G5 | **Meaning of CharMoveSetDataTable f1 (5-vector, IDs 29100–29125), f3/f6 (variable vectors), slot f1/f2/f3/f4, CAMMoveData f2/f4/f5 + optional fields** | Structural survey done; semantic decoding needs either the `.fbs` schema (doesn't ship) or differential analysis (compare wrestlers who differ in exactly one known respect). | Differential analysis: pick wrestler pairs differing in one known attribute (e.g. same wrestler, different year) and diff their records; or find the schema in the game's executable strings (2K26 exe in the downloads — strings/grep for field names). |
| G6 | **2K26 v1.20 (latest) moves** — v1.20 adds Seasons 4–6 + "100+ moves" over our v1.06 | No public torrent of a v1.20 full repack or update exists (checked TGX, 1337x, FitGirl, DODI, ElAmigos). Route is CS.RIN.RU (login-gated) or ElAmigos v1.14 via filecrypt — needs a browser agent. | Flagged to parent (sourcing lane). When it lands, re-run the CAMMoveData extraction and diff the move lists. |
| G7 | **Within-moveset move-ID reuse** (does any wrestler assign the same move ID to 2+ of their own slots?) | Not checked — §2.3 rule 3 asserts "no" without a full verification pass. | One script pass over `CharMoveSetDataTable.jsfb`: per wrestler, count duplicate field-0 IDs across their 358 slots. |
| G8 | **Fire Pro move data** (no local extraction) | Nobody has pulled Fire Pro World movesets yet. | Child B (Pancrase lane) is on it for the 3 Pancrase guys; full Fire Pro pull is a follow-up job. |
| G9 | **2K25/2K24/2K23/2K22/2K20 moveset tables** | Only 2K26 (v1.06) + 2K19 docs were studied. 2K25 FitGirl v1.28 is queued (paused, 0.39 GB of 94.5 GB); 2K22 Steam download exists at `/data/alt-sources` (22 GB, another lane). | Apply the same walker + extraction to each game's bakedfile02 equivalent once sourced. The `.jsfb` format is shared across 2K20–2K26 (FDIR versions differ: 2K25 v9.3, 2K26 v9.9 — Aurora covers both). |
| G10 | **TagFinisherData.jsfb (552 B) unexamined; MoveSetPatch/InvalidMovesetMoves semantics open** | Small files, not prioritized for this spec pass. | Same walker treatment (30 minutes). |
| G11 | **VM disk 100% full (1.2 GB free)** — blocks ALL further CAK extraction (G1, G2, G9) | Other lanes' writes filled it again after the 04:45 relief to 19 GB. | Coordinator disk relief (volume expansion or moving 2K sources to TeraBox — needs Mars's Oracle sign-in + Authenticator code). Nothing in this spec needs the VM until then — all analysis files are local. |
| G12 | **2K26 v1.06 vs GameDrive build differences** (bakedfile02/03 sizes differ between builds) | Two builds in hand (FitGirl v1.06 extracted; GameDrive loose partial). | Note the build on every extracted file (done: all §1 numbers are FitGirl v1.06). If the GameDrive build completes, diff the moveset tables. |

**What is NOT missing:** the core spec questions are answered from
real files — the archive layout, the `.jsfb`/FlatBuffers format, the
move database (14,999 records), the 358-slot moveset layout with
data-derived situation ranges, the move-ID join (99.3% verified), the
VPW2/KoC2 category maps, and the naming scheme. The gaps above are
refinements and extensions, not blockers for starting the library
build or the editor build.

---

## Appendix — evidence index

**Local files produced by this spec (all under
`~/workspace/moveset-library-2k/`):**

| File | What it is |
|---|---|
| `SPEC.md` (this file) | The spec. |
| `SOURCES.md` | Every hunted source: what it is, where it came from, license if stated. |
| `work/WORKLOG-2k-spec.md` | Step-by-step log of this spec pass. |
| `work/jsfb_walk.py` | Generic FlatBuffers structural walker for `.jsfb` files. |
| `work/jsfb_stage2.py` | Table-following survey (sub-tables, field classification). |
| `work/jsfb_stage3.py` | Moveset-table dumper (slots, vectors, per-character). |
| `work/jsfb_stage4.py` | Full CAMMoveData extraction (names, IDs, hashes, vectors). |
| `work/vm-data/CAMMoveData.jsfb` (md5 `48f7dabbae7574b91b63f8d0be2bcddc`) | 2K26 move database, local copy. |
| `work/vm-data/CharMoveSetDataTable.jsfb` (md5 `1ae7c446bde8dad2c29c9d5f4508377b`) | 2K26 movesets, local copy. |
| `work/vm-data/CharProfileTable.jsfb` (md5 `e68db534839ad9d37f4f5bfc1693e9be`) | 2K26 profiles, local copy. |
| `work/vm-data/MoveSetComboLinkersTable.jsfb`, `MoveSetPatch.jsfb`, `InvalidMovesetMoves.jsfb`, `CAMoveSet_Blocker.jsfb` | Small moveset tables, local copies. |
| `work/vm-data/cam_moves.json` | All 14,999 CAMMoveData records: name, f1/f2/f3/f4/f5, vector lengths, sub-table shapes. |
| `work/cam_move_names.json` | Move ID → record names map (8,084 IDs). |
| `work/vm-data/slot_topmoves.json` | Per-slot top assigned moves across all 673 wrestlers. |
| `work/vm-data/slot_f0_dist.json` | Slot field-0 (move ID) value distribution. |
| `work/moveset2k.ts` | Bannon's 109-slot moveset system (wwe2k-wireup, fetched 2026-11-20) for the §1.8 comparison. |
| `sources/2k/genesis-user-guide.pdf` | Genesis User Guide v1.05 (2K19 bible, 8 pages). |

**Counts verified by script (not eyeballed):** all §1 numbers
(CAMMoveData 14,999 / names 8,516+5,596+887 / IDs 8,167 / movesets
673 / profiles 922 / slots 358 / fill 65.1% / ID-join overlaps
99.3% slot→CAM, 936/939 f2→CAM, 0/24 f1→CAM / combo linkers 118);
all §2.1 source counts (VPW2 categories, KoC2 285 slots / 25
categories / 3,022 moves, side-by-side 741/2,890/3,989).
