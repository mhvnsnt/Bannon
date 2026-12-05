# Removed-moves catalogue — Lane 3b addendum: WWE 2K22 pull + cross-check

- Date: 2026-12-05
- Lane: 3b — WWE 2K22 pull + removed-moves cross-check (unlock-2k26 program)
- Order: follow-up to Lane 3. Mars owns WWE 2K22 on Steam — pull its files
  with the saved Steam login, cross-check its move data against 2K26's
  catalogue, land everything in the repos via PRs. Do NOT merge — the
  coordinator verifies on origin and the parent merges.
- Builds on (do not re-do): Lane 3's catalogue
  (`docs/unlock-2k26/lane3-removed-moves-catalogue.md`, Bannon PR #679 /
  WWE-2k-repo PR #105): 18 genuinely-removed moves, 0 animations in hand.
  This lane checks those 18 against the real 2K22 game files AND diffs
  2K22's full move table against 2K26's — from the files, not from
  community lists.
- Method: pulled WWE 2K22 depot 1255631 from Steam on the Oracle VM
  (DepotDownloader, saved login `vil3m`); decoded the 2K22 archives with a
  new from-scratch FDIR v8.3 reader (`cak83.py`, this lane); extracted
  `MoveData/CAMMoveData.jsfb` (12,234 records) + `Sdb/ENG.sdb` (66,003
  strings) + the skill/moveset tables; decoded the JSFBs with the proven
  schema-less walker (`tools/jsfb_dump.py`, lane (f), PR #325); joined
  2K22 CAMMoveData to 2K26 CAMMoveData on raw display name AND on record
  identity (move id `f1` + record hash `f3`, normalised — see §6 for the
  two join bugs the first pass had and how the corrected pass fixes them).
  A move is listed as REMOVED only if its raw CAM name is absent from
  2K26's raw CAM names AND its record ids are absent from 2K26's id sets.
  Move names come only from the game files, never from guesses.

## Headline counts

| | Count |
|---|---|
| Additional removed moves found in 2K22 (Table D) | **27** |
| — of those, clean family removals (whole move gone) | 11 |
| — of those, variant-level (family survives under other numbers) | 13 |
| — of those, type-change (survive only as sync / reversal / bare variants) | 3 |
| Lane 3's 18 re-verdicted against the real 2K22 files (Table E) | 18 |
| — present in 2K22 as equippable SKILLS (name + skill text in hand) | 13 |
| — present in 2K22 as a CAM moveset move | 1 (Boss Man Slam) |
| — no trace at all in 2K22 (neither CAM nor string table) | 4 |
| Lane 3 corrections established by this lane | **1** (Boss Man Slam — §1) |
| Of the 27 + 13, with a DECODED animation clip in hand today | **0** |
| Of the 27 + 13, with source motion bytes in hand on the VM (MINA banks) | **40** (whole-game motion in hand; per-move clip mapping NOT decoded — §5) |

The big correction this lane establishes: **Boss Man Slam is NOT removed.**
Lane 3 listed it as removed (last in 2K24) on a name check. The record-id
join proves the same record — move id 51374, record hash
10669650035166499844 — is in 2K26's CAMMoveData as **'Cobb County Slam '**
(record 8707). The move survived under a renamed display name; Lane 3's
Table A drops from 18 to 17 on this point, and its Table B gains the
rename. See §1.

The second correction: **2K22 has no .PAC files and no YANM clips.** The
whole game is 8 `bakedfile*.cak` archives; its motion data lives in MINA
banks (`.anims`), byte-scanned with ZERO `YANM` markers. The YANM →
Bannon converter gap (`docs/2k23-pacs.md` §3) still stands for the 2K20 /
2K23 PAC sources — but for 2K22 the gap is a **MINA decoder**, which does
not exist yet. K26Decode reads 2K26 `.clips` only and does not apply (the
containers differ — §5). Do not quote the YANM blocker for 2K22 motion.

## §1. Correction to Lane 3 — Boss Man Slam survives as 'Cobb County Slam'

| Lane 3 claim | Corrected verdict | Evidence (three independent confirmations) |
|---|---|---|
| A5-1 Boss Man Slam — genuinely removed, last in 2K24 | **NOT removed. Renamed in 2K26 to 'Cobb County Slam '.** | (1) 2K22 CAMMoveData record 7078: `Boss Man Slam`, move id 51374, record hash 10669650035166499844. (2) 2K26 CAMMoveData record 8707: `Cobb County Slam `, move id 51374, record hash 10669650035166499844 — both ids identical. (3) The repo's own `assets/moves/moveset-2k26/2k26-moves.json`: library id `2k26_cobb_county_slam`, display name `Cobb County Slam `, move_id 51374, record_index 8707, record_hash_u64 10669650035166499844. |

The rename is semantically coherent: Big Boss Man was a corrections
officer from Cobb County, Georgia — the character-tied name became the
generic county name when the wrestler left the roster, exactly the
pattern Lane 3 documents for other wrestler-tied moves that survive under
generic names (Table B). Lane 3 missed it because it checked names only;
the record-id join catches it. **Action:** remove A5-1 from Lane 3's
Table A (18 → 17 genuinely-removed moves) and add this row to its
Table B as a rename. Do NOT add 'Boss Man Slam' to Bannon as a new move
— it is already in Bannon via the 2K26 library as 'Cobb County Slam'.

## Table D — Additional removed moves found in 2K22 (27)

Bannon name = original 2K22 game-file name in every row (no collision —
every name below is absent from 2K26's raw CAM names AND its record ids
are absent from 2K26's id sets; see §6). "What it is" is the move's
function as named; "2K26 near-name" lists the surviving relative so a
later lane does not "fix" a non-collision.

### D1. Clean family removals — the whole move is gone (11)

| # | Move (Bannon name) | 2K22 CAM record | What it is | 2K26 near-name (different move — do not confuse) |
|---|---|---|---|---|
| D1-1 | Big Show Comeback | idx 1893, id 40550 | Big Show's comeback sequence | Other superstars' comebacks survive (e.g. Ricochet Comeback); Big Show's own does not |
| D1-2 | Boxing Down Punch | idx 1378, id 40701 | Grounded boxing punch (generic strike) | — |
| D1-3 | Combination Cutter | idx 3281, id 34005 | Cutter combination | Other cutters survive (e.g. Combination Cutter is the only one of its exact name) |
| D1-4 | Falling Chop | idx 10335, id 40703 | Falling chop (generic strike) | Chop variants survive under other names/numbers |
| D1-5 | Flip Leg Drop | idx 1576, id 40704 | Flip leg drop (generic strike) | Leg drops survive under other names/numbers |
| D1-6 | King Stomp | idx 2230, id 40705 | Stomp (generic strike) | Stomps survive under other names/numbers (e.g. People's Stomp is also gone — D1-8) |
| D1-7 | People's Stomp | idx 12178, id 40714 | Stomp (generic strike) | — |
| D1-8 | Spiral Leg Drop | idx 10375, id 40715 | Spiral leg drop (generic strike) | — |
| D1-9 | Undertaker Stomp | idx 11161, id 40707 | Stomp (generic strike) | Undertaker's other moves survive; this strike record does not |
| D1-10 | Woman's Stomp | idx 1461, id 40717 | Stomp (generic strike) | — |
| D1-11 | Wrestling Hero Stomp | idx 9023, id 40718 | Stomp (generic strike) | — |

Note the pattern: D1-2, D1-4, D1-5, D1-6, D1-7, D1-8, D1-9, D1-10, D1-11
sit in one contiguous move-id block (40701–40718) with the D2 strikes
below — 2K26 cut a whole block of generic strike records wholesale
(probably replaced by 2K26's reworked strike system). The animation for
each is a generic strike clip, not a signature — the value here is the
variant, not a famous move.

### D2. Variant-level removals — the family survives under other numbers (13)

The named variant is gone (name + record ids absent from 2K26); the move
family is still in 2K26 under other numbers. Add these to Bannon ONLY as
the named variant (the animation may survive under another number — clip
comparison needed before claiming the animation is new; see §5).

| # | Move (Bannon name) | 2K22 CAM record | Surviving 2K26 siblings (raw CAM names) |
|---|---|---|---|
| D2-1 | Chop Block 1 | idx 5120, id 42153 | Chop Block 2, 3, 4 |
| D2-2 | Double Axe Handle 1 | idx 1454, id 40710 | Double Axe Handle 3, 4, 6, 7, 8, 9, 10, 12 |
| D2-3 | Double Axe Handle 2 | idx 11028, id 40711 | Double Axe Handle 3, 4, 6, 7, 8, 9, 10, 12 |
| D2-4 | Elbow Drop 1 | idx 2413, id 40706 | Elbow Drop 4, 6, 7, 8, 11, 12, 13, 15 (+ more) |
| D2-5 | Elbow Drop 2 | idx 8620, id — (f1 unread, see §6), hash 12960072487877105518 | Elbow Drop 4, 6, 7, 8, 11, 12, 13, 15 (+ more) |
| D2-6 | Elbow Drop 3 | idx 10225, id 40713 | Elbow Drop 4, 6, 7, 8, 11, 12, 13, 15 (+ more) |
| D2-7 | Enzuigiri 3 | idx 2642, id 41154 | Enzuigiri 1, 4, 5, 6, 7, 8 |
| D2-8 | Flip Senton Attack 1 | idx 3355, id 40708 | Flip Senton Attack 3 |
| D2-9 | Jumping Elbow Drop 1 | idx 5000, id 40709 | Jumping Elbow Drop 2, 3, 4, 5 |
| D2-10 | Jumping Knee Attack 1 | idx 9646, id 41155 | Jumping Knee Attack 2, 3 |
| D2-11 | Knee Drop 2 | idx 10169, id 40716 | Knee Drop 1, 4, 6, 7, 8, 11, 12, 13, 14 (+ more) |
| D2-12 | Low Kick 3 | idx 5930, id 40109 | Low Kick 1 |
| D2-13 | Slap 4 | idx 6180, id 41153 | Slap 1, 2, 3, 5, 6 |

Elbow Drop 2's move id is sequence-implied 40712 (it sits between
40711 Double Axe Handle 2 and 40713 Elbow Drop 3 in the contiguous
40701–40718 strike block) — stated as an inference, not a read; its
tier-B verdict rests on the record hash alone (§6).

### D3. Type-change — survive only as sync / reversal / bare variants (3)

The base CAM record is gone; the move lives on in 2K26 only in another
record type. Do NOT add these as new moves without a clip comparison
against the surviving variant — the animation may be the same one.

| # | Move (Bannon name) | 2K22 CAM record | What survives in 2K26 (raw CAM names) |
|---|---|---|---|
| D3-1 | Somersault Legdrop | idx 9272, id 33050 | Somersault Legdrop - Sync, Somersault Legdrop - Reversal |
| D3-2 | Venom Strike - Left | idx 3768, id 3011 | Venom Strike (bare), Reversal - Venom Strike - Left, Reversal - Venom Strike Payback - Left |
| D3-3 | Venom Strike - Right | idx 3424, id 3010 | Venom Strike (bare), Reversal - Venom Strike - Right, Reversal - Venom Strike Payback - Right |

## Table E — Lane 3's 18 re-verdicted against the real 2K22 files

Evidence standard: a move is "present in 2K22" only with a CAMMoveData
record (a moveset move) or a standalone string-table name entry PLUS a
skill description (an equippable skill). A bare mention inside another
string (a bio, a tutorial) does NOT count.

| # | Move | 2K22 verdict | Evidence |
|---|---|---|---|
| E-1 | Locker Powerbomb | **SKILL in 2K22** (not a CAM move) | SDB name entry `LOCKER POWERBOMB` (id 1125667496); skill text: "Superkick your opponent into a locker located Backstage. Locker Powerbomb cannot be equipped if this skill is equipped." |
| E-2 | Locker Superkick Combo | **SKILL in 2K22** | SDB `LOCKER SUPERKICK COMBO` (id 3295030932); skill text: "Powerbomb your opponent into a locker located Backstage. Locker Superkick Combo cannot be equipped if this skill is equipped." |
| E-3 | Office Table Powerbomb | **SKILL in 2K22** | SDB `OFFICE TABLE POWERBOMB` (id 1088034166); skill text: "DDT your opponent on the office desk located Backstage. Office Table Powerbomb cannot be equipped if this skill is equipped." |
| E-4 | Office Table DDT | **SKILL in 2K22** | SDB `OFFICE TABLE DDT` (id 2813660346); skill text: "Powerbomb your opponent onto the office desk located Backstage. Office Table DDT cannot be equipped if this skill is equipped." |
| E-5 | Breaker Box Spear | **SKILL in 2K22** | SDB `BREAKER BOX SPEAR` (id 1748258306) |
| E-6 | TV Monitor Spear | **SKILL in 2K22** | SDB `TV MONITOR SPEAR` (id 411784024) |
| E-7 | Car Finisher | **SKILL in 2K22** | SDB `CAR FINISHER` (ids 1189701975, 2174834906); skill text: "You can't select this item unless you have the Car Finisher skill equipped." / "Perform a Finisher on top of the car. Car Finishers can be assigned in custom Move-Set." |
| E-8 | Skull Crushing Big Boot | **SKILL in 2K22** | SDB `SKULL CRUSHING BIG BOOT` (id 2906879307) |
| E-9 | Unicorn Stampede | **SKILL in 2K22** | SDB `Unicorn Stampede` (id 2070823748) + `UNICORN STAMPEDE` (id 2633695065) |
| E-10 | Triple Powerbomb 1 | **SKILL in 2K22** | SDB `TRIPLE POWERBOMB 1` (id 2274131463); skill text: "Powerbomb your opponent from the corner with the help of your allies. This skill cannot be equipped when Triple Powerbomb 1 is equipped." |
| E-11 | Triple Powerbomb 2 | **SKILL in 2K22** | SDB `TRIPLE POWERBOMB 2` (id 758558059); skill text: "Powerbomb your opponent with the help of your allies. This skill cannot be equipped when Triple Powerbomb 2 is equipped." |
| E-12 | Break-Out Finisher | **SKILL in 2K22** | SDB `BREAK-OUT FINISHER` (id 1939581169) |
| E-13 | Steel Cage Superplex | **SKILL in 2K22** | SDB `STEEL CAGE SUPERPLEX` (id 1969936136) |
| E-14 | Cell Breaker | **NO TRACE in 2K22** | Zero occurrences in ENG.sdb (66,003 strings) and no CAMMoveData record. Last in 2K18 stands. |
| E-15 | Keg Stand | **NO TRACE in 2K22** | Zero occurrences in ENG.sdb and no CAMMoveData record. Consistent with a 2K24 addition, then cut. |
| E-16 | Neckbreaker into 450 Splash | **NO TRACE in 2K22** | Zero occurrences in ENG.sdb and no CAMMoveData record. Consistent with a 2K24 addition, then cut. |
| E-17 | Boss Man Slam | **CAM MOVE in 2K22 — and NOT removed (see §1)** | CAMMoveData record 7078, move id 51374, hash 10669650035166499844. Survives in 2K26 as 'Cobb County Slam '. |
| E-18 | Gu-Lock | **NO TRACE in 2K22** | Zero occurrences in ENG.sdb and no CAMMoveData record. Consistent with a 2K24 addition, then cut. |

What "SKILL in 2K22" means: in 2K22 these 13 OMG moves survive as
equippable MyPlayer skills (the skill system carries the OMG spots the
2K20 moveset lost), not as Create-A-Moveset moves — none of the 13 has a
CAMMoveData record. Their motion data is therefore driven by the skill
system, not the moveset table; the per-skill clip mapping is NOT decoded
(§5). The skill-name strings are in ENG.sdb; the table that references
each name string was NOT identified in this lane (the skill tables
`MyPlayerSkills.jsfb` / `MyPlayerSkillSets.jsfb` /
`MSC/Global/SelectSkillTable.jsfb` reference description-string ids, not
these name-string ids — honest gap, §7).

Boss Man Slam's bio-only appearance (Big Boss Man's bio paragraph
mentions "- Finisher: Boss Man Slam") is NOT counted as presence — the
CAM record is the presence evidence.

## §2. What was pulled (WWE 2K22, Steam depot 1255631)

- Game: **WWE 2K22, Steam AppID 1255630, depot 1255631** ("Windows 64-bit
  Bailey Content"), public branch build 11167313, built 2023-05-05,
  updated 2023-05-11 (verified via SteamDB + the pull itself).
- Ownership: verified by the pull — DepotDownloader logged in as `vil3m`
  with the saved login (no password prompt), "Got 88 licenses", "Got
  depot key for 1255631 result: OK", manifest **4961736494361133056
  (05/05/2023 20:06:06)**.
- Depot contents (manifest parse, `parse_manifest.py`): **111 files,
  55,745,515,559 bytes = 51.92 GiB** — exactly matching SteamDB.
  **There are NO .pac files in 2K22.** The whole game is 8
  `bakedfile00–07.cak` (~5.1–5.3 GB each, 39.65 GB total) + 93
  `sound/*.pck` (12.2 GB) + the exe + DLLs + `steam_appid.txt`.
- Pulled to the Oracle VM (`/home/ubuntu/2k22-lane3b/game/`):

| File | Size (B) | SHA256 |
|---|---|---|
| `WWE2K22_x64.exe` | 59,318,120 | `cf1ed48636f425a80ceb22c64341b4e3b31c9677a4e2b1b1a08fe66c2e0e7766` |
| `steam_appid.txt` ("1255630") | 7 | `3af123bdebc58060d3878b04bfec1efdb413ba94a287f3d8768c79b7989fcea6` |
| `oo2core_9_win64.dll` | 606,208 | `019cafd2a2a955e4b12b34492162a9261053bef09c6cf3209a85b25a9952c613` |
| `bakedfile00.cak` | 5,368,939,074 | `174231f99333992f8f871af3e46c5de2d6336c8ba6d8ad61a7278e8f67c4bb9a` |
| `bakedfile01.cak` | 5,378,031,099 | `93509b71828af349658c5ad62ecf0f530449f1ad922c5360f0578c571b746303` |
| `bakedfile02.cak` | 5,446,793,208 | `fd0afe4cefc48fa9f8cf58d2387b2830a8baab50533184552166b0e3a2652f01` |
| `bakedfile03.cak` | 5,512,305,841 | `74e17b060a98cc632ca00a8e4bd0d65f49d4a07e6a5757ddeff15876ffbe98a0` |
| `bakedfile04.cak` | 5,527,480,445 | `a2bca389764dc51691ca87cbd0eb8aeb49754288beedb627febce47cb169e2ad` |
| `bakedfile05.cak` | 5,367,167,691 | `066e1b31b64d8d9e630a63e6e66f2e99cc18420627626e51df03e33b3f034542` |
| `bakedfile06.cak` | 5,418,910,944 | `e242301468580bd8dbd1a8bc22892ba9a6e214548420c40cac7d9f252f33e233` |
| `bakedfile07.cak` | 4,550,976,612 | `c7c00c08aaff8b13a41332a6df8197c0556de43a33f199c4931d9128d87fbd10` |

- Note on the bf00 hash: a hash recorded in pre-compaction lane notes
  (`0325582e…`) does NOT match the file. That hash was taken while the
  file was still downloading (sparse/partial — an xxd read at the time
  showed zeros). The hash above was verified twice on the complete file
  (size + mtime stable) and supersedes it.
- The exe contains NO move names (419 UTF-16 strings, 661,763 ASCII
  strings scanned; not even "German Suplex") — move names live in the
  CAKs, not the exe.
- Sound: the 93 `sound/*.pck` (12.2 GB) were NOT pulled — no move data
  lives in audio. Listed in the depot file list only.
- Disk: Oracle VM 300 GB, 82 GB free at lane start; the 8 CAKs total
  42,570,604,914 B (~39.65 GiB). Pull completed 2026-12-05 17:55 UTC
  (PULL-DONE rc=0, all 8 sizes verified against the manifest + SHA256s
  above). Pull ran in the lane's own tmux session `unlock-2k26-3b`; the
  `steam-login` session was NOT touched. Note: the VM disk filled to 95%
  (18 GB free) by 19:47 UTC from other lanes' work — not this lane's
  pull (this lane added ~43 GB total including bf00).

## §3. CAK inventory (FDIR v8.3)

All 8 CAKs use the FDIR v8.3 container (`FDIR 08 03 01 c0` header), read
by this lane's new `cak83.py` (see §4). bakedfile00 is catalogued in
full below, followed by bakedfile01–07 (catalogued 2026-12-05 19:48 UTC
after the pull completed 17:55 UTC).

### bakedfile00.cak (catalogued in full)

- Files: **54,758**; folders: **11,958**; totalTocSize 4,596,514; header
  key `0xde2f6ca6`; all 5 section CRC32C checks OK.
- Total expanded 25,642,414,323 B (23.88 GiB); stored 7,012,800,489 B
  (6.53 GiB). Catalog: `bf00-catalog.json` (18,827,101 B, on the VM).
- Top trees (by file count): Arena/Commonness 10,347; Arena/Main 6,628;
  Features/MyCAREER 5,304; Logo/CAC 3,842; Arena/Stadium 3,122;
  Audience/Board 1,906; UI/Projects 1,837; UI/Assets 1,814;
  Animation/Entrance 1,554; Animation/Victory 1,422; Animation/Promo
  1,092; Animation/Jase 996; LightShow/Presets 804; Animation/Career
  638; Particle/Textures 596; Animation/Universe 550; Particle/Superstar
  476; Particle/Create 451; Arena/Match_types 418; Animation/Acts 392;
  Arena/Reference_materials 362; MSC/Gimmick 359; WWEUniverse/DataTables
  359; Particle/Popcorn 274; Environment/PostProcess 252.
- Types: TEX! 24,737; JSFB 17,439; (no type) 4,703; ACTS 2,667; MTLs
  1,830; MDL! 1,415; MSKI 531; INST 500; ANIM 413; TEXT 150; MKRS 143;
  YSH! 96; YCL! 59; FTPK 26; DTAB 25; PKFX 17; XLOC 6; mtdb 1.
- Motion data in bf00: `Animation/Acts/Basic/MotionArea_*.anims` (**392
  files**, compressed 499,897,481 B, expanded 636,955,312 B) +
  `Animation/animbanks/` (**21 files** — ingame: blocking, climb,
  crowd_fighting, drag, facial, grabs, nav, new_ingame_folders, react,
  recovery, repos, reversals (25,168,872 B expanded), springboard,
  strikes, test_anim, weapons, whip; + IngameParts, CAS; + DCS
  dcs_facial, dialog_system — compressed 68,904,982 B, expanded
  177,814,144 B).
- Key data files (all extracted + verified in this lane):
  `Sdb/ENG.sdb` (+ ARA/FRA/GER/ITA/SPA.sdb),
  `Roster/CharMoveSetDataTable.jsfb` (2,057,760 B, 539 records),
  `Roster/MoveSetComboLinkersTable.jsfb` (4,092 B, 118 records),
  `MoveData/CAMMoveData.jsfb` (4,426,560 B, 12,234 records),
  `MoveData/AttackData.jsfb` (814,536 B), `CAM/MoveData.jsfb`
  (39,648 B), `Features/MyPlayer/Common/MyPlayerSkills.jsfb` (2,248 B,
  64 records), `Features/MyPlayer/Common/MyPlayerSkillSets.jsfb`
  (1,372 B, 48 records), `MSC/Global/SelectSkillTable.jsfb` (1,636 B,
  4 records), `Roster/InvalidMovesetMoves.jsfb` (56 B — stub),
  `Roster/CharProfileTable.roster.jsfb`, `Logo/Superstars.tbl`,
  `FilesysDescription.json` (ChangeList 1101457, BuildNumber 1882,
  BuildName "jenkins-WWE2K-build-1882", Stream "//wwe22/build").

### bakedfile01–07.cak (catalogued in full, 2026-12-05 19:48 UTC)

All 7 catalogued with `cak83.py`; all section CRC32C checks OK on every
CAK. **No `.anims` / MotionArea files and no moveset, skill, or SDB
files exist in bf01–07** (verified by catalog grep) — all move and
motion data is in bf00. Grand total across all 8 CAKs: **262,956 files**;
total expanded 127,227,582,891 B (~118.5 GiB); total stored
46,687,598,514 B.

| CAK | Files | Folders | Key | Expanded (B) | Stored (B) | What it holds (top trees) |
|---|---|---|---|---|---|---|
| bf01 | 69,085 | 9,922 | 0x42a709d2 | 32,189,804,926 | 6,179,971,722 | CAS create-a-superstar parts: A_Acce 10,791; Jacket 9,819; Hair 8,465; Bottoms 6,465; H_Other 4,845; Elbowpad 4,395 |
| bf02 | 70,184 | 9,767 | 0x4a815755 | 26,920,623,752 | 5,893,749,158 | CAS parts: Wrist 12,975; Shoes 11,899; Kneepad 10,166; Tops 7,736; Tights 5,030; Underwear 3,762 |
| bf03 | 7,891 | 1,337 | 0xb1db36cb | 15,872,082,284 | 5,844,708,624 | Characters/ per-superstar dirs (Batista 2014, Sami Zayn 2018, Becky Lynch 2019, Samoa Joe 2019, Randy Orton 2019, …) + CAS overflow |
| bf04 | 20,731 | 7,633 | 0x2e3d8ce4 | 10,538,453,424 | 5,833,561,320 | Logo/COMMON 10,838; Logo/CAA 4,742; Movies/Arena 278; Characters/ (Rey Mysterio variants) |
| bf05 | 348 | 22 | 0x41f248fb | 3,600 | 5,367,142,311 | Movies/ videos (cav, MyPLAYER, Showcase, Entrance_Arena) — stored raw, expandedSize ~0 (external video data) |
| bf06 | 1,167 | 253 | 0xf1598b18 | 864,036 | 5,705,997,478 | Movies/SS 978; Movies/titantron 189 — stored raw like bf05 |
| bf07 | 38,792 | 1,736 | 0x13526cb8 | 16,063,336,546 | 4,849,667,412 | Particle/Textures 25,734; UI/Assets 11,503; Animation/Entrance + Victory .adefs/.acts (130 files — animation DEFINITIONS, not motion banks) |

Catalog files on the VM: `bf01-catalog.json` (21,508,463 B) through
`bf07-catalog.json` (13,349,574 B); per-CAK summaries
`bf01-07-summaries.json` (5,114 B).

## §4. Tools built in this lane (landed with the PR)

- **`cak83.py`** — from-scratch FDIR v8.3 CAK reader (catalog + extract),
  written from the format description in the public CakeTool C# source
  (read as text only — the cloned Bakery repo was NOT built, run, or
  executed; see §7). Parses the catalog (header + 5 sections, RotateCrypt
  + ChaCha20 filename-derived keys, MetroHash, FNV-1a lookups, per-file
  decrypt with CRC32C verification) and extracts files (RES! container /
  Oodle / raw). Self-tests pass (CRC32C("123456789")=0xE3069283; RFC 7539
  §2.3.2 ChaCha20 block). Two bugs found in the toolchain's dead JS port
  (`cak-v83-crypto.js`, no caller): MetroHash tail cases use 4-byte CRC
  updates where the C# uses the 64-bit overload, and the ChaCha key
  padding was missing. bf00 catalog: 54,758 files, all section CRCs OK.
- **`oodledec.c`** — minimal Oodle decompressor (batch TSV manifest →
  `OodleLZ_Decompress`), built with mingw-w64-gcc, run under wine with
  the pulled `oo2core_9_win64.dll`. Proven end-to-end on 7 extracted
  files (incl. the 4.8 MB ENG.sdb).
- **`parse_manifest.py`** — pure-Python DepotDownloader manifest parser
  (protobuf, 8-byte header + flat repeated field-1 FileMapping messages).
  Depot 1255631: 111 files, 55,745,515,559 B.
- **`sdb_parse.py`** — string-database parser: 4-byte header + 12-byte
  records (u32 string id, u32 string offset, u32 length); strings are
  length bytes + NUL. ENG.sdb: **66,003 records**, 50,043 unique texts.
  Verified by the length+1 offset-chain check on consecutive records.
- **`cam_extract.py` / `cam_join.py` / `siblings.py`** — compact
  CAMMoveData extractor (reuses `tools/jsfb_dump.py` with recursion off),
  the corrected 2K22↔2K26 join, and the numbered-sibling analysis.
  Outputs landed: `cam22.tsv` (12,234 records), `cam26.tsv` (14,999
  records), `cam22-gone.json` (the 27 + tiers + ids).

## §5. Animation status — the MINA decoder gap (0 decoded clips)

**Decoded animation clips in hand today: 0 of 40** (27 Table D + 13
Table E skills). That count is unchanged from Lane 3 — but the position
is strictly better: the SOURCE motion bytes for the whole game are now
in hand on the VM, and the exact gap is named.

- 2K22 motion lives in **MINA banks** (`.anims`): header `MINA` + u32
  entry count + u32 size table + entries (e.g.
  `MotionArea_00000_00020.anims`: 28 entries, 149,016 B expanded;
  `reversals.anims`: 1,137 entries, 25,168,872 B expanded). 392
  MotionArea banks + 21 animbanks in bf00 alone (expanded 814,769,456 B
  combined).
- Byte-scan of the two extracted banks: **ZERO `YANM` markers, ZERO
  `YANMPack` markers** (only `MINA` at offset 0). 2K22 motion is NOT
  YANM. The entries are opaque binary (no ASCII magic; one entry shows
  a small structured header). Whether MINA entries are compressed YANM
  payloads or a distinct pre-YANM encoding is UNVERIFIED — a follow-up
  decode task, not a claim made here.
- **K26Decode does NOT apply**: it reads 2K26 `.clips` banks (no magic,
  16 zero bytes + u32 counts + clip bitstreams). The containers differ;
  pointing it at a MINA bank is a category error, not a version skew.
  `yanm_decode.py` (2K19-validated) reads YANM only — also inapplicable.
- **The gap, exactly:** no MINA → clip decoder exists in hand. Building
  one needs: (a) the MINA entry framing fully mapped (the size table
  sums to 280 B short of the file size in the sampled bank — there is a
  trailing section or per-entry framing not yet accounted for), (b) the
  per-entry payload format identified (compressed? encrypted? plain
  bitstream?), (c) the CAMMoveData/skill → MotionArea entry mapping
  (which bank + entry index each move/skill points at — the CAM record
  carries a record hash `f3` and a move id `f1`; the link to a MINA
  entry is NOT decoded), (d) a MINA → Bannon clip JSON converter.
- Per-move status: for the 13 skills, the motion is driven by the skill
  system (only ONE Jase skill state folder exists in bf00:
  `StateSkill619` — the other 63 skills have no per-skill state folder,
  so their clips are in the MINA banks, not in Jase states). For Boss
  Man Slam, the CAM record exists with its motion reference (hash
  10669650035166499844). For the 27 Table D moves, the CAM records exist
  with their motion references. In all 40 cases the bytes are in the
  MINA banks in hand; in NO case is the bank + entry index mapped or a
  clip decoded. Do NOT hand-tool any of these animations.

## §6. Method note — the join, and the two bugs the first pass had

The corrected join (`cam_join.py`, landed) compares:

1. **Names:** 2K22 RAW CAM f0 names vs 2K26 RAW CAM f0 names
   (`cam26.tsv`, extracted from the 2K26 CAMMoveData.jsfb on the VM).
   Raw 2K26 CAM names: **8,154**. (Lane 3's 8,516-name set is the repo
   library's DISPLAY names — see bug 1.)
2. **Record identity:** move id `f1` + record hash `f3`, both normalised
   to integers. 2K26 id sets = the TSV sets UNION the repo library's
   `move_id` / `record_hash_u64` sets (8,196 distinct f1; 14,998
   distinct f3).
3. A record is GONE only if its name is absent (raw) AND neither id is
   in 2K26's sets. Result: 552 name-missing records → 524 survive by
   id → **28 gone records → 27 distinct names** (1 dev-delete junk
   removed). Evidence tiers: A = f1 AND f3 present, both absent (26
   names); B = one id present, absent (1 name: Elbow Drop 2, f3 only).
   No tier-C (name-only) entries remain.
4. Sibling/type-change analysis (`siblings.py`) against raw 2K26 names
   splits the 27 into 11 clean + 13 variant-level + 3 type-change.

**Bug 1 (first pass): wrong name set.** The first pass compared 2K22
raw CAM names against Lane 3's `2k26-display-names.txt` — the repo
library's DISPLAY names, which carry Lane 3's added `2K26 ` prefixes
and renumbering (SPEC §3). That falsely counted 4 moves as gone whose
raw 2K26 CAM names exist verbatim: Burning Lariat, Dragon Sleeper Hold,
Electric Chair Drop, Top Rope Brainbuster (2K26 raw CAM records 12857,
9243, 4087, 13770 — e.g. raw `Electric Chair Drop`, library display
name `2K26 Electric Chair Drop`). It also inflated the gone count to 91
by counting library-renamed per-superstar moves as gone. The corrected
pass uses raw-vs-raw names; the per-superstar moves (Jeff Hardy 1,
Jerry Lawler 1/2, Ted DiBiase 2/3, …) correctly survive, agreeing with
Lane 3's Table B-24.

**Bug 2 (first pass): f3 string comparison.** The CAM `f3` field is
sometimes an 8-byte int and sometimes a 12-byte raw value (u64 + 4 zero
bytes). Comparing the raw hex string against the int string never
matches even when the underlying u64 is identical. The corrected pass
normalises f3 to a u64 int (LE of the first 8 bytes) before joining.
This rescued 133+ survivor records and removed the false "both-empty"
tier entirely.

**Rename caveat (applies to the 27):** the join proves the RECORD is
gone (name + both ids absent). A re-authored survival — same move,
new name AND new ids — is not excluded by CAMMoveData alone. The
observed rename pattern in this data preserves ids (948 survivor
records, e.g. Boss Man Slam → Cobb County Slam kept both), so a
same-move-different-id survival would be the exception; a clip
comparison is the only way to rule it out per move. The 11 clean
family removals are the highest-confidence set; the 13 variant-level
and 3 type-change rows carry their surviving relatives explicitly so
nobody re-adds a duplicate.

**2K22 CAMMoveData counts:** 12,234 records; 6,046 named / 5,702 TBD /
486 unnamed; 6,240 distinct move ids; 5,907 distinct named moves.
2K26 CAMMoveData: 14,999 records; 8,154 raw names. 2K22 named records
whose name exists in 2K26 but with NO matching f1/f3 (re-authored under
the same name): 833 — the name survives, the record was rebuilt; not
counted as removed.

## §7. What this lane did NOT do (honest limits)

- The bf01–07 catalogues were run after the pull completed (19:48 UTC);
  §3 is complete. No move/motion data exists outside bf00 (verified by
  catalog grep across all 8 CAKs).
- No MINA clip was decoded (§5) — the decoder does not exist. The
  "source bytes in hand" claim is bank-level, not clip-level: no
  per-move bank + entry mapping is established for any of the 40 moves.
- The table that references the 13 skill NAME strings (E-1–E-13) was
  not identified: the skill tables reference description-string ids, and
  the 13 name-string ids appear in none of the five moveset/skill JSFBs
  scanned (CharMoveSetDataTable, MoveSetComboLinkersTable,
  MyPlayerSkills, MyPlayerSkillSets, SelectSkillTable). The name entries
  + skill descriptions in ENG.sdb are the presence evidence; the
  referencing table is a follow-up lookup (likely a UI project file).
- The schema-less JSFB walker misreads some fields: `f1` is empty in
  the TSV for some records where the repo library has a move id (e.g.
  2K26 record 4087, move id 51007) — the corrected join covers this by
  unioning the library's id sets, but a record whose f1 AND f3 both
  misread in BOTH sources would be a false "gone". No tier-C entries
  remain, which bounds this risk; Elbow Drop 2 is the single tier-B
  entry and its move id is sequence-implied (40712), not read.
- `2K22`'s other CAKs (bf01–07) were pulled for inventory; no
  move/motion data is expected outside bf00 (all moveset, skill, string,
  and MotionArea data is in bf00) — the catalogues confirm this rather
  than assume it.
- The 93 `sound/*.pck` files were not pulled or examined (audio holds
  no move data).
- No clips were pulled from any other game in this lane; the 2K20 /
  2K18 / 2K24 gaps in Lane 3 §4 stand except where this lane's 2K22
  findings supersede them (the 13 skills' source is now 2K22 in hand,
  not 2K20 — see §8).

## §8. How to add them to Bannon (wiring route)

1. **Apply §1 first:** remove Boss Man Slam from Lane 3 Table A; add
   the Cobb County Slam rename to its Table B. Do NOT add a duplicate
   'Boss Man Slam' move.
2. **Table D (27):** add as library entries under their 2K22 game-file
   names (Table D Bannon name = original name; zero collisions with
   2K26 raw names). D1 (11 clean) first — whole moves, no surviving
   relative. D2 (13 variant-level) as the named variant only, with the
   surviving siblings recorded so the wiring does not duplicate a
   sibling's animation. D3 (3 type-change) only after a clip comparison
   against the surviving sync/reversal/bare variant.
3. **Table E skills (13):** wire as skills first (the form they survive
   in 2K22), per the 2K22 precedent — former OMGs "can now simply be
   performed as regular moves, assigned in Create-A-Moveset" (SDH, cited
   in Lane 3 §5). The backstage OMGs (E-1–E-7) need the backstage spots
   (locker / office desk / breaker box / TV monitor / car) — rebuild
   against the 2K22+ backstage area, do not block the other moves on it.
4. **Animations:** build the MINA decoder (§5) on the in-hand banks;
   land clips as Bannon clip JSONs in the same shape as the 2K26 banks
   (verified frames/tracks/q-norm). The 4 no-trace moves (Cell Breaker,
   Keg Stand, Neckbreaker into 450 Splash, Gu-Lock) still need their
   Lane 3 sources (2K18 / 2K24) — 2K22 cannot supply them.
5. **Do not touch Lane 3 Table B** except for the §1 Boss Man Slam
   addition. The 524 id-survivors are already in Bannon via 2K26.

## Sources

- WWE 2K22 game files (Steam depot 1255631, manifest 4961736494361133056,
  pulled live 2026-12-05 on the Oracle VM): `bakedfile00.cak` (catalogued
  in full), `MoveData/CAMMoveData.jsfb`, `Sdb/ENG.sdb`,
  `Roster/CharMoveSetDataTable.jsfb`, `Features/MyPlayer/Common/
  MyPlayerSkills.jsfb`, `MSC/Global/SelectSkillTable.jsfb`.
- WWE 2K26 CAMMoveData (`bakedfile02/MoveData/CAMMoveData.jsfb`, on the
  VM) + the repo's `assets/moves/moveset-2k26/2k26-moves.json` (14,999
  records) — the join's 2K26 side.
- Lane 3's catalogue (`docs/unlock-2k26/lane3-removed-moves-catalogue.md`,
  Bannon PR #679) — the 18, the method, and the naming rule this lane
  builds on and corrects in §1.
- SteamDB — WWE 2K22 AppID 1255630 / depot 1255631 (51.92 GiB, build
  11167313, 2023-05-05).
- Repo `docs/2k23-pacs.md` §3 — the YANM converter gap (for 2K20/2K23
  PAC sources; NOT the 2K22 gap — see §5).
- Repo `tools/2k26-clips-animit/` (K26Decode README) — the 2K26 `.clips`
  decoder; inapplicable to MINA banks (§5).
- Public CakeTool C# source (read as text only) — the FDIR v8.3 format
  description behind `cak83.py`. The cloned Bakery repo was NOT built,
  run, or executed (execution-risk check on the clone; the lane's
  `cak83.py` / `oodledec.c` are fresh code written from the format
  description).

## Working files (this lane)

- `~/workspace/unlock-2k26/lane3b-2k22/` — `cam22.tsv` (625,140 B,
  2K22 CAM compact extract), `cam26.tsv` (726,399 B, 2K26 CAM compact
  extract), `cam22-gone.json` (the 27 + tiers + ids),
  `2k26-display-names.txt` (Lane 3's library display names — see §6 bug
  1: do NOT use for raw-name comparison), `2k26-moves.json` (repo
  library copy), `eng-parsed.json` (6,821,338 B, ENG.sdb parse),
  `eng-strings.txt`, `cak83.py`, `oodledec.c`, `parse_manifest.py`,
  `sdb_parse.py`, `cam_extract.py`, `cam_join.py`, `siblings.py`,
  `head.py`, `lane3-catalogue.md` (Lane 3 copy, fetched from PR #679).
- Oracle VM `/home/ubuntu/2k22-lane3b/` — `game/` (exe, DLLs,
  `steam_appid.txt`, all 8 CAKs), `bf00-catalog.json` (18,827,101 B),
  `depot-1255631-filelist.tsv`, `extracted-test/` (ENG.sdb, CAMMoveData,
  skill/moveset JSFBs, 2 MINA banks), `eng-parsed.json`,
  `cam22.tsv`, `cam26.tsv`, `cam22-gone.json`, `pull-cak01-07.log`.
- Full CAK catalogs (`bf00-catalog.json` + bf01–07 catalogs) stay on the
  VM (18.8 MB each — over the ~3 MB snapshot-push batch limit); the repo
  gets the per-CAK summaries in §3 + the tools to regenerate them
  (`cak83.py`). The 42.5 GB of CAK binaries stay on the VM (over the
  ~25 MB blob cap) per the Lane 1 stage + handoff-doc pattern.
