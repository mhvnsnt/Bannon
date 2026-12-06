# Removed-moves catalogue — Lane 3, unlock-2k26 program

- Date: 2026-12-05
- Lane: 3 — Removed moves (past WWE 2K games, added without conflicting names)
- Order: Mars, 2026-12-05 — moves removed from past WWE 2K games: go back, look
  through what was removed, and add them in WITHOUT conflicting names.
- Builds on (do not re-do): `docs/bannon-removed-features.md` (2026-11-22, 69 removed
  features/systems/match types) and `docs/bannon-removed-features-gameplay.md` — the
  OMG Moments *system*, backstage OMGs as spots, and the gameplay systems are already
  documented there. This lane is the per-MOVE catalogue: individual named moves in
  Create-A-Moveset, verified move-by-move against WWE 2K26's own name catalogue.
- Method: community lists first (SmackDown Hotel 2K22/2K23 OMG guides, GameFAQs
  2K25 rename thread, Sportskeeda 2K26 Super Finishers, SDH roster-cut lists,
  Operation Sports 2K26 new-moves list, Smacktalks 2K24 new-moves list), then EVERY
  candidate checked against the 2K26 move-name set decoded from the real 2K26 files
  (`assets/moves/moveset-2k26/2k26-moves.json`: 14,999 records, **8,516 distinct
  display names**, plus 306 aka names; checked 2026-12-05 in
  `~/workspace/unlock-2k26/lane3-removed-moves/`). A move is only listed as
  REMOVED if its name — and every numbered/near variant of it — is absent from
  that 8,516-name set AND absent from the 932-move verified selection
  (`tools/2k26-clips-animit/selection-all-verified.json`).
- Naming rule (Mars, non-negotiable): if a removed move's name collides with an
  existing 2K26 move name, use a DISTINCT Bannon name and record the mapping.
  **Result: zero collisions.** All 18 genuinely-removed moves are absent from the
  2K26 name set, so all 18 enter Bannon under their original game-file names
  (identity mapping, Table C). Move names come only from the game files, never
  from guesses — every name below is quoted from a community list or a 2K26
  catalogue entry, and the 2K26 verdicts are machine-checked, not eyeballed.

## Headline counts

| | Count |
|---|---|
| Removed moves found (genuinely gone, still absent in 2K26) | **18** |
| Of those, with an animation obtainable in hand today | **0** |
| Of those, named gaps (exact source named, §4) | **18** |
| Community "removed" claims CORRECTED to renames / survivors (Table B) | **17+** |
| Name collisions with 2K26 (needing a distinct Bannon name) | **0** |

The big correction this lane establishes: most of what the community calls
"removed moves" is NOT removed. The viral "(REMOVED)" videos (WizeBan et al.)
show finishers that are all still in 2K26 as numbered moves (Rock Bottom 1/2/3,
Sweet Chin Music 1/2, Frog Splash 1–10, Sister Abigail 2/3/4, People's Elbow,
619, Clothesline From Hell, Helluva Kick 1, Trouble In Paradise) — what was
removed in those cases is the *superstar from the roster*, not the move. The
real removal event is the 2K20 → 2K22 cut (the OMG system + backstage OMGs +
superstar-specific OMGs), plus a thin tail of superstar-tied moves cut with
each year's roster (2K25 cuts: Boss Man Slam, Gu-Lock; 2K24 tag finishers:
Keg Stand, Neckbreaker into 450 Splash). In the 2K22 → 2K26 era the series
retains almost everything — the GameFAQs 2K26 review confirms a 2K25 CAW
recreates ~90% 1-for-1 — and the per-year changes are overwhelmingly RENAMES,
not removals (Table B).

## Table A — Genuinely removed moves (18): add these to Bannon

Bannon name = original game-file name in every row (no collision — see Table C).
"Animation source + status" is the exact file/game to get the animation from;
none is in hand today (§4).

### A1. Backstage OMG Moments — last in WWE 2K20 (2019), 7 moves

Why removed: WWE 2K22 rebuilt the backstage area from scratch with different
elements (cars, high platforms, mantling); the old backstage geometry the spots
were authored against is gone. Source: SDH "WWE 2K22: What Happened to
Abilities, Skills & OMG Moments" + SDH "WWE 2K23: All OMG Moments".

| # | Move (Bannon name) | What it is | Animation source + status |
|---|---|---|---|
| A1-1 | Locker Powerbomb | Powerbomb opponent into a backstage locker | 2K20 PC — NAMED GAP (§4.1) |
| A1-2 | Locker Superkick Combo | Superkick opponent into a backstage locker | 2K20 PC — NAMED GAP (§4.1) |
| A1-3 | Office Table Powerbomb | Powerbomb opponent onto the backstage office desk | 2K20 PC — NAMED GAP (§4.1) |
| A1-4 | Office Table DDT | DDT opponent on the backstage office desk | 2K20 PC — NAMED GAP (§4.1) |
| A1-5 | Breaker Box Spear | Spear opponent into the backstage breaker box | 2K20 PC — NAMED GAP (§4.1) |
| A1-6 | TV Monitor Spear | Spear opponent into the backstage TV monitor | 2K20 PC — NAMED GAP (§4.1) |
| A1-7 | Car Finisher | Finisher on top of the car in the parking lot | 2K20 PC — NAMED GAP (§4.1) |

### A2. Superstar-specific OMG Moments — last in WWE 2K20 (2019), 4 moves

Why removed: the OMG system died with 2K20; these were assigned OMG moves tied
to a wrestler (or team) and were not carried over as regular moves. SDH 2K23:
"the only moves removed are the ones that were signature moves of wrestlers
who either quit WWE, or have been released by WWE" — plus team OMGs that died
with the system (Shield, New Day).

| # | Move (Bannon name) | What it is | Animation source + status |
|---|---|---|---|
| A2-1 | Skull Crushing Big Boot | Big Boot to an opponent leaning against the ring post (The Miz) | 2K20 PC — NAMED GAP (§4.1) |
| A2-2 | Unicorn Stampede | New Day corner stomp, tag-team match | 2K20 PC — NAMED GAP (§4.1) |
| A2-3 | Triple Powerbomb 1 | The Shield triple powerbomb (ground) | 2K20 PC — NAMED GAP (§4.1) |
| A2-4 | Triple Powerbomb 2 | The Shield triple powerbomb (top rope) | 2K20 PC — NAMED GAP (§4.1) |

### A3. Cage / cell finishers — last in 2K20 (1 move) and 2K18 (2 moves), 3 moves

Why removed: Steel Cage Superplex was replaced by the Break-Out Finisher in
2K19; "Cell Breaker" was replaced by damage-based HIAC wall breaking in 2K19;
the Break-Out Finisher itself died with the OMG system in 2K22 and never
returned as a finisher (cage walls can still break in 2K25/2K26, but by
accumulated damage, not a finisher instant-win). Prior work: master doc §1a
L6/L18/L19.

| # | Move (Bannon name) | What it is | Last game | Animation source + status |
|---|---|---|---|---|
| A3-1 | Break-Out Finisher | Throw opponent through the steel-cage wall = instant cage win (cost 2 finishers) | 2K20 (2019) | 2K20 PC — NAMED GAP (§4.1) |
| A3-2 | Steel Cage Superplex | Pre-2K19 cage finisher (superplex off/through the cage) | 2K18 (2017) | 2K18 PC — NAMED GAP (§4.2) |
| A3-3 | Cell Breaker | Named HIAC wall-break OMG | 2K18 (2017) | 2K18 PC — NAMED GAP (§4.2) |

### A4. Tag-team finishers — last in WWE 2K24 (2024), 2 moves

Why removed: Kayden Carter & Katana Chance's team finishers are missing from
2K25/2K26 (community report, Facebook WWE 2K group, 2026-05-30: "unable to
locate the neck breaker into 450 splash combination and the keg stand
maneuver" in 2K25; closest alternatives are the aided splash / assisted back
suplex splash). Last-appearance 2K24 is by roster presence (the team was in
2K24) + absence in 2K25/2K26 — a move-level check against 2K24's own
catalogue was NOT run (no 2K24 name set in hand); do not state it more
strongly than that.

| # | Move (Bannon name) | What it is | Animation source + status |
|---|---|---|---|
| A4-1 | Keg Stand | Kayden Carter & Katana Chance tag finisher | 2K24 PC — NAMED GAP (§4.3) |
| A4-2 | Neckbreaker into 450 Splash | Kayden Carter & Katana Chance tag finisher (neckbreaker into 450 splash) | 2K24 PC — NAMED GAP (§4.3) |

### A5. Superstar-tied moves cut with the 2K25 roster — last in WWE 2K24 (2024), 2 moves

Why removed: the wrestler was cut from the 2K25 roster (26 removed vs 2K24:
KhelNow / Player.One, Reddit user Makuraudo's list) and their signature move
did not survive into the general catalogue. Spot-checked against the 2K26
name set: every other cut wrestler's signature checked in this lane SURVIVES
in 2K26 (see Table B — e.g. 630 Senton, The Hurt Lock, Glorious DDT 1/2,
Khallas, Playmaker, Glam Slam 1/2, The Million Dollar Dream, End of Days 1,
Deep Six, Dominator 1/2, Backstabber variants, Feast Your Eyes 1/2). Only
these two are genuinely gone. Last-appearance 2K24 is by roster presence +
absence in 2K26, same caveat as A4.

| # | Move (Bannon name) | What it is | Animation source + status |
|---|---|---|---|
| A5-1 | Boss Man Slam | Big Boss Man's finisher (sidewalk slam variant) | 2K24 PC — NAMED GAP (§4.3) |
| A5-2 | Gu-Lock | Drew Gulak's finisher (dragon-sleeper submission) | 2K24 PC — NAMED GAP (§4.3) |

## Table B — NOT removals: renames and survivors (the corrections)

Every entry below was called "removed" somewhere in the community. Every one
was machine-checked against the 2K26 8,516-name set on 2026-12-05 and is IN
2K26 (same name, renamed, or as numbered variants). Do NOT list these as
removed moves, and do NOT re-add them under a new name — they are already in
Bannon via the 2K26 library. Where the 2K26 name differs, the rename is
inferred from name + function match, not from a clip comparison; the one
exception is flagged.

| # | Claimed-removed name | 2K26 verdict | 2K26 name(s) |
|---|---|---|---|
| B-1 | King of Swing / Cesaro Swing | SURVIVES, same name | King of Swing, King of Swing Combo |
| B-2 | Powerbomb Into Boston Crab (Samoa Joe) | RENAMED | Powerbomb / Boston Crab |
| B-3 | Kendo-Assisted Yes! Lock (Daniel Bryan) | RENAMED | Kendo Yes Lock OMG |
| B-4 | Super Dropkick (Roman Reigns) | RENAMED | Drive-By Dropkick |
| B-5 | Multiple Attitude Adjustments (John Cena) | RENAMED | Double Attitude Adjustment 1, Double Attitude Adjustment 2 |
| B-6 | Bunny Destroyer | RENAMED (2K25) | Canadian Destroyer 2 |
| B-7 | Claw Slam | RENAMED (2K25) | Iron Claw Slam 1, Iron Claw Slam 2, Iron Claw Slam 3 |
| B-8 | Feast Your Eyes 1 (Dijak) | RENAMED (2K25) | Argentine Knee Strike 1, Argentine Knee Strike 2 |
| B-9 | Rolling the Dice (Tama Tonga) | RENAMED (2K25) | Tongan Twist 1, Tongan Twist 2 |
| B-10 | Blindside (Will Ospreay) | RENAMED (2K26) | Cutthroat 1 |
| B-11 | Outside Superplex | SURVIVES, same name | Outside Superplex |
| B-12 | Corkscrew Leg Drop (RVD) | SURVIVES, same name | Corkscrew Leg Drop |
| B-13 | Apron Powerbomb (Kevin Owens) | SURVIVES, same name | Apron Powerbomb |
| B-14 | Avalanche Poison Rana (Bayley) | SURVIVES, same name | Avalanche Poison Rana |
| B-15 | Torpedo DDT (Sami Zayn) | SURVIVES, same name | Torpedo DDT |
| B-16 | Corner Post Baseball Slide (Bayley) | SURVIVES, same name | Corner Post Baseball Slide |
| B-17 | Feast Your Eyes 2 | SURVIVES, same name | Feast Your Eyes 2 |
| B-18 | Sit-Out Tombstone Piledriver | SURVIVES, same name | Sit-Out Tombstone Piledriver (GameFAQs "removed" thread answer was wrong on this one) |
| B-19 | Elevated Boston Crab (Gunther) | SURVIVES as a move; only the Super Finisher *slot* was removed in 2K26 | Elevated Boston Crab |
| B-20 | Avalanche Twist of Fate (Lita) | SURVIVES as a move; only the Super Finisher *slot* was removed in 2K25 | Avalanche Twist of Fate |
| B-21 | Clothesline From Hell, Sister Abigail, Helluva Kick, Trouble In Paradise, People's Elbow, Sweet Chin Music, Rock Bottom, Frog Splash, 619 | SURVIVE as numbered variants; viral "(REMOVED)" videos mislabel roster cuts as move removals | e.g. Rock Bottom 1/2/3, Sweet Chin Music 1/2, Frog Splash 1–10, Sister Abigail 2/3/4 + Sister Abigail DDT, Helluva Kick 1, Trouble In Paradise / Trouble In Paradise 2, People's Elbow, 619 |
| B-22 | Muscle Buster | SURVIVES as numbered variants | Muscle Buster 1, Muscle Buster 2, Mexican Muscle Buster 1/2 |
| B-23 | Van Daminator (RVD) | UNCERTAIN — named move absent, but "Chair Attack - Spinning Back Kick into Chair" exists in 2K26 and may be the same animation under a generic name. Needs a clip comparison, NOT a gap claim. Do not hand-tool it. | Chair Attack - Spinning Back Kick into Chair (candidate) |
| B-24 | 630 Senton (Ricochet), The Hurt Lock (Lashley), Glorious DDT 1/2 (Roode), Khallas (Mahal), Playmaker + Ballin' Elbow (MVP), Glam Slam 1/2 (Beth Phoenix), The Million Dollar Dream (DiBiase), End of Days 1 (Corbin), Deep Six (Corbin), Dominator 1/2 (Lashley), Backstabber variants (Carlito), Feast Your Eyes 1/2 (Dijak), Coast to Coast 1–5 (Shane McMahon), Roode Bomb | SURVIVE — the wrestler was cut from the roster but the move stayed in the catalogue. The "moves leave with the wrestler" rule is FALSE for 2K25/2K26 cuts except A5. | (as listed) |

Notes on Table B sources: B-1–B-5, B-11–B-16: SDH 2K22 "What Happened to
Abilities, Skills & OMG Moments" (returned-as-regular-moves section) vs SDH
2K23 OMG guide (whose "removed" list is stale — it re-lists moves the 2K22
guide already shows as returned). B-6–B-9, B-17–B-18: GameFAQs WWE 2K25
board, "Anyone know what these moves are called in this game? (or if they
were removed)" (Doober2 / sleamey316). B-10: Facebook WWE 2K26 group thread
(Kip Justice, 2026-03-08). B-19–B-20: Sportskeeda "How to perform Super
Finishers in WWE 2K26". B-21: WizeBan "(REMOVED)" compilation videos
(2026-10-24, 2026-11-29). B-24: spot-checks by this lane against the 2K26
name set; roster-cut lists: KhelNow / Player.One (2K25, 26 removed) and SDH
2K26 removed-superstars article (Ricky Steamboat, Jake "The Snake" Roberts,
Carlito, Baron Corbin + more — the article's per-category lists did not
render in text fetch; only the four named in the summary are cited here).

Also NOT moves (do not list as removed moves): the OMG *system labels*
Ladder Finisher, Catching Finisher, Ring Breaker, Escape Artist, Pod People,
Double Finisher, Through the Table, Table Finisher, Barricade Breaker, Ladder
Daredevil, Ladder Jumper, Top Rope Double Knee, Ladder Bridge Powerbomb —
absent as names in 2K26, but these are system labels, not move names; the
underlying moves survive as universal mechanics / under other names (e.g.
Diving Splash from Top of Steel Cage; ladder-bridge attack/reach moves).
Already covered in the prior removed-features master doc; no action here.

## Table C — Bannon naming map (old name → Bannon name)

All 18 Table A moves: Bannon name = original game-file name. Zero collisions
with the 2K26 8,516-name set, so no distinct Bannon name is needed for any
of them. Near-names in 2K26 to avoid confusing them with (listed so a later
lane does not "fix" a non-collision):

| Old name (source game) | Bannon name | Collides with 2K26? | 2K26 near-name (different move — do not confuse) |
|---|---|---|---|
| Locker Powerbomb (2K20) | Locker Powerbomb | No | — (no "Locker" string at all in 2K26 names) |
| Locker Superkick Combo (2K20) | Locker Superkick Combo | No | — |
| Office Table Powerbomb (2K20) | Office Table Powerbomb | No | — (no "Office Table" string in 2K26 names) |
| Office Table DDT (2K20) | Office Table DDT | No | — |
| Breaker Box Spear (2K20) | Breaker Box Spear | No | — |
| TV Monitor Spear (2K20) | TV Monitor Spear | No | — |
| Car Finisher (2K20) | Car Finisher | No | — |
| Skull Crushing Big Boot (2K20) | Skull Crushing Big Boot | No | Skull Crushing Finale, Skull Crushing Corkscrew Moonsault (Miz moves, different) |
| Unicorn Stampede (2K20) | Unicorn Stampede | No | 2K26 Oklahoma Stampede, Top Rope Oklahoma Stampede (different) |
| Triple Powerbomb 1 (2K20) | Triple Powerbomb 1 | No | — (no "Triple Powerbomb" string in 2K26 names) |
| Triple Powerbomb 2 (2K20) | Triple Powerbomb 2 | No | — |
| Break-Out Finisher (2K20) | Break-Out Finisher | No | — (no "Break-Out" string in 2K26 names) |
| Steel Cage Superplex (2K18) | Steel Cage Superplex | No | Diving Splash from Top of Steel Cage, Steel Cage Attack - Stand vs Rope Climb (different) |
| Cell Breaker (2K18) | Cell Breaker | No | — |
| Keg Stand (2K24) | Keg Stand | No | — (no "Keg" string in 2K26 names) |
| Neckbreaker into 450 Splash (2K24) | Neckbreaker into 450 Splash | No | 450 Splash, Charging 450 Splash 1/2 (different — the solo splash, not the tag combo) |
| Boss Man Slam (2K24) | Boss Man Slam | No | Legit Boss 1–4, The Boss 1–4, Boss Hug Trifecta (Sasha Banks moves, different) |
| Gu-Lock (2K24) | Gu-Lock | No | — (no "Gulak"/"Gu-Lock" string in 2K26 names) |

## §4. Animation source + status — the named gaps (18/18)

**Obtainable animation in hand today: 0 of 18.** No clip for any Table A move
exists in any in-hand source checked: not in the 2K26 decoded clips (the
932-move verified selection contains none of the 18 names), not in the 2K23
PAC in hand (character PAC only, 0 animation files — see
`docs/2k23-pacs.md`), and not in the 2K19 IK reconstructions in
`assets/moves/ik/2k/` (no Table A move among them). Each gap below names the
EXACT source to get it from. Do NOT hand-tool any of these animations — all
18 genuinely exist in a shipped game's files.

### §4.1 — 2K20 group (12 moves: A1-1–A1-7, A2-1–A2-4, A3-1)

- Game: **WWE 2K20 (2019), PC / Steam. Steam AppID 1015500, depot 1015501**
  (verified via SteamDB, 2026-12-05).
- **Delisted:** 2K removed WWE 2K17/18/19/20 from sale on Steam on 2022-07-13
  (NME / PC Gamer). It cannot be bought new on Steam. Source = an existing
  owner's Steam library/install, or a third-party key for an existing license.
  The owner's own copy is the route — do not seek a pirated copy.
- Exact file: the motion data lives in the game's **motion .PAC packs**
  (Yukes lineage; the 2K19 precedent is 34 motion PACs — see
  `docs/2k23-pacs.md` §3). Character PACs contain NO animation data (proven:
  the only 2K23 PAC in hand unpacked to 38 files, 0 animation files).
- What opens it: `pac_unpack.py` (already in the workspace lineage, proven
  on a 2K23 EPK8 PAC: 38/38 files, 0 errors) → YANMPack containers → `YANM`
  clips (`yanm_decode.py`, 2K19-validated).
- **Missing piece (blocks the pull, not just the file): the YANM → Bannon
  clip converter does NOT exist yet** (`docs/2k23-pacs.md` §3: "converter
  does not exist yet... Building it needs a real 2K23 YANM sample first").
  The 2K26 decode path (K26Decode MotionArea banks) does NOT apply to 2K20
  data — different container, different clip format, different generation.
- Cheapest check BEFORE pulling 2K20: clip-name search in the 2K26 banks
  (4,829 selection clips + 26 banks; search `Locker*`, `Unicorn*`,
  `Triple Powerbomb*`, `Break-Out*`, `Car Finisher*`) — 2K26 may still
  carry some of these clips under TBD names. Not run in this lane (the
  banks are unextracted — see the in-game-moves record §7.1).

### §4.2 — 2K18 group (2 moves: A3-2, A3-3)

- Game: **WWE 2K18 (2017), PC / Steam. Delisted 2022-07-13** alongside 2K17/
  19/20 (NME / PC Gamer). **Steam AppID NOT verified in this lane** — verify
  via SteamDB before pulling; do not use an unverified ID.
- Exact file / route: same as §4.1 — motion .PAC packs → YANM clips →
  YANM → Bannon converter (does not exist yet). Same delisted constraint:
  existing owner install/library only.

### §4.3 — 2K24 group (4 moves: A4-1, A4-2, A5-1, A5-2)

- Game: **WWE 2K24 (2024), PC / Steam. Steam AppID 2315690, depot 2315691**
  (verified via SteamDB, 2026-12-05). Still listed/sold — the only group
  purchasable new.
- Exact file: motion data in the game's **`bakedfile*.cak`** archives
  (2K24-era CAK layout; cf. the 2K26 CAK catalog in
  `docs/2K26-CAK-CATALOG.md` for the family layout).
- What opens it / gap: **the 2K24 extraction path is untested.** The 2K26
  path (K26Decode MotionArea banks) is 2K26-specific; the 2K23 .PAC route
  may or may not apply to 2K24. First step for a follow-up lane: pull the
  2K24 depot on the Oracle VM (DepotDownloader is staged at
  `~/workspace/depotdownloader/DepotDownloader`; Steam downloads do NOT
  work on this VM — run on the Oracle VM, direct internet), locate the
  motion banks, and test whether the 2K26 decoder or the PAC unpacker
  reads them. Do NOT assume either works until tested on a real 2K24 file.

## §5. How to add them to Bannon (wiring route)

1. **Cheap check first (§4.1):** clip-name search in the 2K26 banks for the
   Table A names. Any hit is already-decodable 2K26-format data — wire it
   under its Table C Bannon name, no old-game pull needed for that move.
2. **Pull the clips** per §4 (2K20 group first — 12 of 18 — then 2K24, then
   2K18). Build the YANM → Bannon clip converter on the first real YANM
   sample; land clips as Bannon clip JSONs in the same shape as the
   2K26/VPW2 banks (verified frames/tracks/q-norm), via the merge route.
3. **Wire into the moveset library** per `docs/moveset-library-2k/SPEC.md`
   (the 2K26 library is `assets/moves/moveset-2k26/2k26-moves.json`, 8,167
   distinct move IDs): add each Table A move as a library entry with its
   Table C name, source game + last appearance, slot/position (OMG spots
   become regular moveset slots per the 2K22 precedent — cf. SDH: former
   OMGs "can now simply be performed as regular moves, assigned in
   Create-A-Moveset"), and the Bannon physics layer on top (forklift /
   carry / deliveries per the universal order — the moves are shapes, the
   engine is Bannon's).
4. **Backstage OMGs (A1) need the old backstage geometry** — no in-hand
   source has it (prior master doc §3). Rebuild the spots against the 2K22+
   backstage area (locker/office/desk/car equivalents), do not block the
   other 11 moves on it.
5. **Break-Out Finisher (A3-1)** is a match-rule addition as well as a move:
   throw through the cage wall = instant cage win (2-finisher cost in 2K20).
   Wire the move + the win-check together.
6. **Do not touch Table B.** Those moves are already in Bannon via 2K26.
   Re-adding one under a new name would CREATE the name conflict this lane
   was ordered to avoid.

## §6. What this lane did NOT do (honest limits)

- No full move-list diff 2K20 vs 2K22 vs 2K23 vs 2K24 vs 2K25 vs 2K26 was
  possible: no published full move list exists per game (SmackDown Hotel
  publishes rosters, entrances and controls — not full move lists; CAWs.ws
  has no per-game full move list found; the community tracks removed
  *superstars*, not removed *moves*). The catalogue is therefore built from
  the removal lists the community DID publish (OMG guides, rename threads,
  roster-cut lists, new-moves lists) + the machine check against 2K26's own
  8,516-name catalogue. A move that vanished silently (in no published list)
  would not be caught by this method — the reproducible check (grep a
  candidate name against `2k26-display-names.txt`) is documented so any
  further candidate can be verdict in seconds.
- Last-appearance years for A4/A5 (2K24) rest on roster presence + absence
  in 2K25/2K26, not on a 2K24 catalogue diff (no 2K24 name set in hand).
- 2K18's Steam AppID is unverified (see §4.2) — verify on SteamDB before
  any pull.
- Rename inferences in Table B (B-2–B-10, B-23) rest on name + function
  match, not clip comparison. If a clip comparison later shows a rename
  candidate is a DIFFERENT animation, move it to Table A with the 2K20
  source.
- No clips were pulled, decoded, or landed in this lane — 0 of 18 animations
  are in hand (§4). The deliverable is the verified catalogue + the exact
  pull instructions, not the clips. The pull needs: (a) a 2K20 owner install
  or a 2K24 Steam purchase + Oracle VM DepotDownloader run, and (b) the
  YANM → Bannon converter (new build) or the 2K24 extraction test.
- The 2K26 Ringside Pass question (a commenter claimed 2K24 moves were
  removed and put behind the premium battle pass) was NOT verified as a
  removal: the cited spreadsheet shows moves gated by "EARN THE ITEM IN THE
  PREMIUM BATTLEPASS" — that is unlock gating, not absence from the
  catalogue, and the moves in question are in the 2K26 name set. Not listed
  as removals.

## Sources

- The SmackDown Hotel — "WWE 2K22: What Happened to Abilities, Skills & OMG
  Moments" (2022-03-08): full removed/kept inventory for 2K22.
- The SmackDown Hotel — "WWE 2K23: All OMG Moments & How To Perform Them":
  15-move removed list (stale on King of Swing / Outside Superplex /
  Corkscrew Leg Drop / Super Dropkick / Multiple AAs, which the 2K22 guide
  shows as returned regular moves).
- The SmackDown Hotel — "WWE 2K23: Removed Features That Should Be Brought
  Back" (2023-05-11): Daniel Bryan's Kendo-Assisted Yes Lock, Samoa Joe's
  Powerbomb Into Boston Crab, New Day's Unicorn Stampede, Shield's Triple
  Powerbomb still not back in 2K23.
- GameFAQs WWE 2K25 board — "Anyone know what these moves are called in
  this game? (or if they were removed)" (Doober2 / sleamey316): Bunny
  Destroyer → Canadian Destroyer 2; Claw Slam → Iron Claw Slam; Feast Your
  Eyes 1 → Argentine Knee Strike; Rolling the Dice → Tongan Twist.
- Sportskeeda — "How to perform Super Finishers in WWE 2K26": Gunther lost
  his Elevated Boston Crab; Lita lost her Super Finisher in 2K25.
- Facebook WWE 2K26 group — Kip Justice thread (2026-03-08): Lashley spear
  variant, Cena double AA, Muscle Buster, Ospreay Blindside → Cutthroat 1,
  Trent Seven pinning snap suplex; Matty Woodgeard thread (2026-05-30):
  Kayden Carter & Katana Chance tag finishers missing in 2K25/2K26.
- KhelNow / Player.One — "WWE 2K25 roster: 26 wrestlers missing from 2K24"
  (Reddit user Makuraudo's list): Ricochet, Robert Roode, Ronda Rousey,
  Sanga, SCRYPTS, Shane McMahon, Ted DiBiase, Ty Schmit, Veer, Xia Li,
  Bobby Lashley, Boston Connor, Cameron Grimes, Damon Kemp, Darius Butler,
  Dijak, Drew Gulak, Jerry Lawler, Jinder Mahal, Muhammad Ali, MVP, Post
  Malone, AJ Hawk, Bad Bunny, Beth Phoenix, Big Boss Man.
- The SmackDown Hotel — "List of Missing and Removed Superstars from WWE
  2K26 Roster" (2026-02-24): Ricky Steamboat, Jake "The Snake" Roberts,
  Carlito, Baron Corbin + more.
- Operation Sports — "WWE 2K26 Adds Over 195 New Moves To Its
  Create-a-Moveset Catalogue" (2026-02-25): 198 new 2K26 moves.
- Smacktalks (YouTube) — "WWE 2K24 All New Moves: Over 140 New Moves &
  Animations!" (IIK5axVvy8c): 140+ new 2K24 moves.
- SteamDB — WWE 2K20 AppID 1015500 / depot 1015501 (retired); WWE 2K22
  AppID 1255630 / depot 1255631; WWE 2K23 AppID 1942660 / depot 1942661;
  WWE 2K24 AppID 2315690 / depot 2315691; WWE 2K25 AppID 2878960 / depot
  2878961; WWE 2K19 AppID 817130 (delisted).
- NME / PC Gamer (2022-07) — WWE 2K17/18/19/20 delisted from Steam
  2022-07-13 at the publisher's request; prior owners keep library access.
- Repo (Bannon main, fetched live 2026-12-05):
  `assets/moves/moveset-2k26/2k26-moves.json` (14,999 records, 8,516 distinct
  display names — the collision-check source),
  `tools/2k26-clips-animit/selection-all-verified.json` (932 verified moves),
  `docs/bannon-removed-features.md` + `docs/bannon-removed-features-gameplay.md`
  (prior removed-features work, built on here),
  `docs/2k23-pacs.md` (2K23 PAC/YANM route + converter gap),
  `docs/moves/MOVESET_2K26_LIBRARY.md` (673 wrestlers × 358 slots),
  `docs/moveset-library-2k/SPEC.md` (wiring target).

## Working files (this lane)

- `~/workspace/unlock-2k26/lane3-removed-moves/` — `2k26-moves.json`
  (11,444,221 B, fetched from Bannon main),
  `2k26-display-names.txt` (8,516 names), `2k26-aka-names.txt` (306),
  `selection-all-verified.json`, `repo-*.md` (prior-work copies fetched
  from Bannon main). The name-set check scripts are the python one-liners
  in the lane log (exact-match + substring, trailing-whitespace-normalised).
