# WWE 2K26 Persona Survey — 40 groups / 102 charIds (v1.06)

Lane (i) PERSONAS (full 2K26 pull), 2026-11-22. Program reference: which
v1.06 persona models are in hand vs Tier 4-gated, and what unblocks each
set. Machine-readable table: persona-survey.json in the lane workdir
(bannon-full-2k26-pull/personas/).

Lane (i) PERSONAS, 2026-11-22. Method: lane (f) character-assembly table
(PR #325, 567 chars / 796 attires) joined against all 7 catalogued CAK
catalogs (bf01/bf02/bf03/bf50/bf52/bf90 + bf00) by FNV-1a 64 hash and by
resolved path; cross-checked against the stock audit (PR #234) per-charId
model status and lane (b)'s on-disk .mcd set. FNV claim re-verified on a
sample entry (MATCH).

## Headline

- **99 / 102 TIER4-GATED** — base .mcd hash resolves in NO catalogued CAK.
- **3 / 102 resolve** — all already landed: 312 CM Punk base + 1455 Booker T
  Announcer (lane (b), PR #320 wiring) and 1481 CM Punk, a MyFACTION
  duplicate of 312's default attire (same base + attire .mcd, flagF10=1).
- **0 new persona models convertible from official v1.06 files.**
- **101 / 102 have movesets** in the 673-decode (all but 1455/1454 announcers;
  1454 is not a persona charId). DLC/persona movesets landed in PR #289.

## Per-group table

| Group | charIds | In hand | Gated | Notes |
|---|---|---|---|---|
| adam | 944, 1492 | 0 | 2 |  |
| aj lee | 383, 1427 | 0 | 2 |  |
| ava | 792, 1214, 1462 | 0 | 3 |  |
| bobby | 249, 892, 1465 | 0 | 3 |  |
| booker t | 108, 1455 | 1 | 1 | in-hand: 1455 Booker T Announcer |
| bray | 1205, 1488 | 0 | 2 |  |
| brock lesnar | 343, 1423 | 0 | 2 |  |
| chyna | 839, 1399 | 0 | 2 |  |
| cindy | 1071, 1271 | 0 | 2 |  |
| cm punk | 312, 1371, 1405, 1406, 1407, 1408, 1409, 1424, 1459, 1481 | 2 | 8 | in-hand: 312 Cm Punk, 1481 CM Punk (short name only) |
| dolores | 1470, 1471 | 0 | 2 |  |
| eddie guerrero | 118, 957 | 0 | 2 |  |
| eric | 939, 1487 | 0 | 2 |  |
| gunther | 882, 911 | 0 | 2 |  |
| hector | 447, 1463 | 0 | 2 |  |
| jerry | 1088, 1091 | 0 | 2 |  |
| john | 1093, 1416 | 0 | 2 |  |
| john cena | 139, 382 | 0 | 2 |  |
| justine | 797, 798 | 0 | 2 |  |
| kane | 107, 348, 951 | 0 | 3 |  |
| marshall | 1466, 1476 | 0 | 2 |  |
| miz | 218, 1422 | 0 | 2 |  |
| nick | 1089, 1213, 1286, 1493 | 0 | 4 |  |
| r truth | 272, 1472 | 0 | 2 |  |
| randy | 1411, 1498 | 0 | 2 |  |
| randy orton | 161, 1415 | 0 | 2 |  |
| red | 885, 903, 1254 | 0 | 3 |  |
| road dogg | 313, 456 | 0 | 2 |  |
| rock | 100, 344, 1157, 1413, 1497 | 0 | 5 |  |
| sammi | 874, 1068 | 0 | 2 |  |
| scott steiner | 1037, 1207 | 0 | 2 |  |
| seth | 1379, 1403, 1404 | 0 | 3 |  |
| seth rollins | 369, 965 | 0 | 2 |  |
| shawn | 157, 1484, 1495 | 0 | 3 |  |
| shawn michaels | 145, 365, 457 | 0 | 3 |  |
| stacy | 974, 1486 | 0 | 2 |  |
| stephanie | 444, 565 | 0 | 2 |  |
| triple h | 102, 358, 1494 | 0 | 3 |  |
| undertaker | 103, 962, 1412 | 0 | 3 |  |
| william | 940, 1485 | 0 | 2 |  |

## The 99 gated charIds (exact)

100, 102, 103, 107, 108, 118, 139, 145, 157, 161, 218, 249, 272, 313, 343, 344, 348, 358, 365, 369, 382, 383, 444, 447, 456, 457, 565, 792, 797, 798, 839, 874, 882, 885, 892, 903, 911, 939, 940, 944, 951, 957, 962, 965, 974, 1037, 1068, 1071, 1088, 1089, 1091, 1093, 1157, 1205, 1207, 1213, 1214, 1254, 1271, 1286, 1371, 1379, 1399, 1403, 1404, 1405, 1406, 1407, 1408, 1409, 1411, 1412, 1413, 1415, 1416, 1422, 1423, 1424, 1427, 1459, 1462, 1463, 1465, 1466, 1470, 1471, 1472, 1476, 1484, 1485, 1486, 1487, 1488, 1492, 1493, 1494, 1495, 1497, 1498

## The 3 resolved charIds

- **1455** Booker T Announcer (booker t): base `Characters/1455_Booker_T_Announcer/BaseModel/baseModel.mcd` (bf01), attire `Characters/1455_Booker_T_Announcer/Announcer_Attire/Attire.mcd` — already in repo.
- **312** Cm Punk (cm punk): base `Characters/312_CM_Punk/BaseModel/baseModel.mcd` (bf01), attire `Characters/312_CM_Punk/312_Default_Attire/312_Attire.mcd` — already in repo.
- **1481** CM Punk (short name only) (cm punk): base `Characters/312_CM_Punk/BaseModel/baseModel.mcd` (bf01), attire `Characters/312_CM_Punk/312_Default_Attire/312_Attire.mcd` — already in repo.

## The Hardys — NOT in v1.06 at all

- Matt Hardy and Jeff Hardy have **NO charId** in the 936-charId stock audit,
  NO row in the 567-char assembly, NO row in the 1,846-row costumes table,
  NO entry in charid-names / superstar-data. Verified by direct grep 2026-11-22.
- They are **Ringside Pass Season 4 DLC (Jul 22, 2026)** — post-v1.06 content.
- SDB text-only: 35 Hardy string hits (names incl. MATT HARDY 1/2, JEFF HARDY
  1/2, THE HARDY BOYZ; MyRISE story text "Hardy Noise"; bios). Names exist as
  text only — no charId, no moveset, no model.
- **The DODI v1.06 download does NOT unblock the Hardys** — it is v1.06, same
  as FitGirl. They need post-v1.06 depot data (current Steam depot CAKs, which
  carry the S4 content as patches to the existing CAKs) or a newer repack.
- Current stand-ins (NOT this lane's scope, do not churn): Jett Gnarly default =
  Smokey RAW '02 Jeff (PR #262, merged); Mokk Gnarly default = Breezus TNA '26
  Matt; Jebuscrisps V1 Matt in the refresh queue.

## What unblocks what

- The 99 gated v1.06 personas: DODI v1.06 download (bf51/52/60/61/80) + fg-02
  extract (bf56/57/90) + bf100 extract — all gated on the +200GB Oracle
  expansion (console sign-in, main chat owns).
- S2–S6 / Street Fighter / Persona Card / WM42 content (incl. the Hardys,
  retro AJ S6, SF personas): post-v1.06 depot data — NOT in any file in hand,
  NOT in the DODI v1.06 download. Mod route is the only in-hand path (see
  the DLC hunt report; Penta '26 landed by this lane, see PENTA_26_REPORT.md).
