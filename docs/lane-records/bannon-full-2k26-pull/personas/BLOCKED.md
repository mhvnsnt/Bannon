# BLOCKED.md — lane (i) PERSONAS (full 2K26 pull)

Updated 2026-11-22 ~10:30 EST. What this lane could not close, with the
exact blocker and what unblocks it.

## 1. The 99 Tier 4-gated v1.06 persona charIds (official files)

Base .mcd hash resolves in NO catalogued CAK (assembly #325 joined against
bf01/bf02/bf03/bf50/bf52/bf90 catalogs). Models live in the unmapped Tier 4
CAKs (bf51/52/56/57/60/61/80/90/100).

- adam: 944, 1492
- aj lee: 383, 1427
- ava: 792, 1214, 1462
- bobby: 249, 892, 1465
- booker t: 108
- bray: 1205, 1488
- brock lesnar: 343, 1423
- chyna: 839, 1399
- cindy: 1071, 1271
- cm punk: 1371, 1405, 1406, 1407, 1408, 1409, 1424, 1459
- dolores: 1470, 1471
- eddie guerrero: 118, 957
- eric: 939, 1487
- gunther: 882, 911
- hector: 447, 1463
- jerry: 1088, 1091
- john: 1093, 1416
- john cena: 139, 382
- justine: 797, 798
- kane: 107, 348, 951
- marshall: 1466, 1476
- miz: 218, 1422
- nick: 1089, 1213, 1286, 1493
- r truth: 272, 1472
- randy: 1411, 1498
- randy orton: 161, 1415
- red: 885, 903, 1254
- road dogg: 313, 456
- rock: 100, 344, 1157, 1413, 1497
- sammi: 874, 1068
- scott steiner: 1037, 1207
- seth: 1379, 1403, 1404
- seth rollins: 369, 965
- shawn: 157, 1484, 1495
- shawn michaels: 145, 365, 457
- stacy: 974, 1486
- stephanie: 444, 565
- triple h: 102, 358, 1494
- undertaker: 103, 962, 1412
- william: 940, 1485

Flat list: 100, 102, 103, 107, 108, 118, 139, 145, 157, 161, 218, 249, 272, 313, 343, 344, 348, 358, 365, 369, 382, 383, 444, 447, 456, 457, 565, 792, 797, 798, 839, 874, 882, 885, 892, 903, 911, 939, 940, 944, 951, 957, 962, 965, 974, 1037, 1068, 1071, 1088, 1089, 1091, 1093, 1157, 1205, 1207, 1213, 1214, 1254, 1271, 1286, 1371, 1379, 1399, 1403, 1404, 1405, 1406, 1407, 1408, 1409, 1411, 1412, 1413, 1415, 1416, 1422, 1423, 1424, 1427, 1459, 1462, 1463, 1465, 1466, 1470, 1471, 1472, 1476, 1484, 1485, 1486, 1487, 1488, 1492, 1493, 1494, 1495, 1497, 1498

UNBLOCKS: DODI 2K26 v1.06 download (bf51/52/60/61/80) + fg-02 extract
(bf56/57/90, ~2h, needs ~33G free) + bf100 extract — all gated on the
+200GB Oracle expansion (console sign-in; main chat owns it). Owner:
program / main chat. NOTE: bf51 is genuinely corrupt as authored — do
not re-verify; DODI is the only route for bf51 + the four behind it.

## 2. The Hardys — NOT in v1.06 at all (no charId exists)

- Matt Hardy + Jeff Hardy: NO charId in the 936-charId stock audit, NO row
  in the 567-char assembly, NO row in the 1,846-row costumes table, NO
  entry in charid-names / superstar-data. Verified by direct grep.
- They are Ringside Pass Season 4 DLC (Jul 22, 2026) — post-v1.06 content.
- SDB has 35 Hardy text strings only (names incl. MATT HARDY 1/2, JEFF
  HARDY 1/2, THE HARDY BOYZ; MyRISE "Hardy Noise" story text; bios).
- **The DODI v1.06 download does NOT unblock them.** They need post-v1.06
  depot data (current Steam depot CAKs, which carry S4 content as patches
  to the existing CAKs) or a newer repack. No such source is in hand; the
  pre-extracted hunt lane (~/workspace/2k26-preextracted-hunt/) may find
  one — flag the Hardys to it.
- Stand-ins in place, untouched by this lane: Jett Gnarly default = Smokey
  RAW '02 Jeff (PR #262, merged); Mokk Gnarly default = Breezus TNA '26
  Matt; Jebuscrisps V1 Matt in the refresh queue (not this lane's scope).

## 3. All other post-v1.06 persona/DLC content (no charIds in hand)

Seasons 2–6 superstars + personas, Street Fighter Elite Pack (5 personas),
Persona Card Pack (6 personas), WrestleMania 42 Pack (3 personas + 2
arenas), AJ Styles Retro / Masked, Bray Wyatt '23, Rhea Ripley '20, Eddie
Guerrero '05. Same unblock as (2): post-v1.06 depot data. Mod route is
the only in-hand path — see the DLC hunt report; this lane landed Penta
'26 (PR #346). Resolved-but-undownloaded mod links (DLC lane follow-up):
Trish Stratus SS2000 2K26 (Drive folder), Jade Cargill '26 2K26 (Drive
folder), Danhausen BACKLASH '26 2K26 (MEGA — blocked from this VM), Cody
Rhodes WM42 2K26 (PWM id 14593, re-fetch the link).

## 4. Blanka 26 (CaW Life 2K26 mod) — converts, no roster home

Downloaded + verified by the DLC hunt lane (76,968,101 B, sha256
a2e0ee9c...). This lane proved it converts cleanly with the FIXED
converter: 8 meshes, 113,356 verts, 141,913 tris (test GLB in the
workdir, converted/blanka_26_test.glb). NOT textured/gated/wired/landed:
it is Blanka himself, not the official Ultimate Warrior-as-Blanka SF
persona, and there is no Bannon roster slot or canon name for him —
canon naming is Mars's call only. Needs a coordinator/Mars decision:
add Blanka as a standalone (candidate status, no canon name) or wait for
the real Warrior-as-Blanka persona from post-v1.06 data.

## 5. Penta '26 default promotion — canon call, not taken

The landed Penta '26 (82,998 tris) is +35% tris vs the LU-era default
(61,642). It was wired as ring2 (later attire); the LU era stays the
default per the hunt list. Promoting it is a canon call for Mars /
coordinator — flagged in PR #346, not taken by this lane.

## Resolved this lane (not blocked)

- Persona survey: 40 groups / 102 charIds classified (99 gated, 3 landed).
- Penta '26 converted + gated + rendered + wired + merged (PR #346).
- 1481 CM Punk identified as a MyFACTION duplicate of 312 default (same
  base + attire .mcd) — no new model, already covered by the repo GLB.
- Disk: workspace measured 144.3G logical (du --apparent-size) at lane
  start; a 500MB test write succeeded, so the ~143G quota figure is not
  a hard ceiling — but staging was still kept small and cleared after
  landing (stage/ extracts deleted; sources are the DLC-lane zips).
