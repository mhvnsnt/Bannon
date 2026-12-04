# Wrestling Empire Decompile — JS Port

Port of the readable Wrestling Empire decompile (ilspycmd 8.2, source:
private `mhvnsnt/game-reverse-engineering`,
`teardown/wrestling-empire/decompiled/Assembly-CSharp/`, commit
`a27f6f1e30`, 2026-10-23) into pure-logic JS bricks for Bannon.
Workdir `pull-we-decompile/`; the C# sources this port was written from
live in `src/` (35 files, incl. `FFCEGMEAIBP.cs` fetched via the GitHub
API during this lane — it was missing from the original 34-file pull).

Method names in the decompile are obfuscated but field names are
readable; every ported function cites its C# source method in a comment.
All ports follow the brick pattern: append-only IIFE modules, kill
switch (`WE_<NAME>.enabled`), never-throws `{ok, reason}` contract on
mutating ops, `window.WE_*` + `module.exports`, idempotent install,
no DOM / no THREE / no Unity.

**Version note.** The brief's "v1.8.0" label is not claimed anywhere.
What the code itself carries: `Characters.cs:10`
`latestVersion = 1.8f` (recorded as `WE_CHARACTER.WE_LATEST_VERSION`).
Save migrations run 1.02 → 1.76 (`we-savedata.js`).

**Load order.** The ten logic ports are independent (no cross-imports);
the two bridges need their ports loaded first. In a browser page, load
`we-*.js` (any order), then `we-customize-bridge.js` (after
`BANNON_CUSTOMIZE`) and `we-godwithin-bridge.js` (any time; it
feature-detects `BANNON_GODWITHIN_WE_DW`).

**Tests.** `node test/smoke.js` — 21 checks, deterministic RNG, all
passing at landing. `node --check` clean on all 12 files.

## What ported (per file)

| JS file | C# source | What it covers |
|---|---|---|
| `we-character.js` (~55 KB) | `Character.cs` (3,419 lines) + `Characters.cs` constants + `NAEEIFNFBBO.cs` helpers | Full character schema + defaults; overall rating; weight/height/voice; stat clamp/snapshot/change; training effectiveness + train; body change; spirit; injury; limb/injury names; pronoun map; team display name; name generator (verbatim pools); relationship ops (slots 1–6, set/reconcile/attitude/partner/tag-team/break/turn); titles held/reigns/eligibility; worth; contract gen; fee; edit cost; default movesets; copy moves/attacks/taunts/entrance/build; generate (remix); release destination; contract complaint; match popularity |
| `we-costume.js` (~31 KB) | `Costume.cs` (1,449 lines) + `PFKAPGFJKHH.cs` slot maxima | 33-slot schema; reset; copySlot/copyColor/copyCostume; mirror; symmetry; skin tone (0/1/2 from head texture); skin color/brightness; coverage; protection ("shield"); similarity %; lower-body diff; revealing count; flesh level; texture flag; effective hair/face; headgear class; face visible; feet covered; skirt; slot validity; texture migration; reset empty tints; normalize (gender/age); strip region; bounded setTexture/setShape/setFlesh/setColor (clamp to slot max, mirror side-effects); toJSON/fromJSON |
| `we-editor.js` (~12 KB) | `Scene_Editor.cs` (key sections) | Field ranges (stats 50–99, height 0.8–1.2, bodyMass ±100, muscleMass 0–100, armMass ±100; step 5 except height 0.01 / stat 1); stat-sum cap 280 (stats 2–5, create mode only — raises are *trimmed*, not refused); armMass auto-tracks body+muscle; head scale 0.935×; cost = cloneCost + editCost; ApplyChanges effects (revive/trade/crown/charge); player-edit news events; editor partner picker |
| `we-roster.js` (~19 KB) | `Roster.cs` (651 lines) | Fed schema; all 11 fed defaults verbatim (fed 0 Legends … fed 10 Hollywood, names/ratings/homes/colours/belt names); fed value formula; random member; slotOf; add/remove; count women/faces; payroll (plain + worked-only); average; moveRating (lerp 10%/20%, ±1 step, 60–99); crown (history shift, title 0 = booker, title 4 = tag); pickChampion; pickAvailable; pickByRole; fillVacancies |
| `we-match-setup.js` (~17 KB) | `Scene_Match_Setup.cs` + `FFCEGMEAIBP.cs` | All 26 match-type presets (0 Training … 25 Hardcore) with castSize/referee/falls/rules/format/winBy/special/elimination/timeLimit; option setters with scene ranges; stakes labels; time-limit labels; verbatim win/rules summary text; castSlotOf; teamOf |
| `we-progress.js` (~56 KB) | `Progress.cs` (3,129 lines) + `Character.KJMGEOPAOKK` + `NAEEIFNFBBO.OHLEIAPHGOH` / `DMAPPBHPHKD` | 48-week calendar (month/week-in-month/date text/duration/ordinal/money); schedule generation (TV weekly, PPV on week 4, 1-in-9 blank); show names; next-show/next-opponent/next-free-date/preferred-date lookups; win rate/streak/history counters; match + gimmick pickers (full faithful decision trees); opponent picker (rejection sampling ≤100); fillWeek (incl. future-opponent → confrontation/promo conversion); riskMatch; mission text (1–14 player, 20–44 booker, verbatim); titles/trophies/hall-of-fame (rank 0–3, record/seed/rank); trophy inheritance; career start (bank by difficulty, first-show setup); week advance (year wrap, sleep recovery, callTime re-roll); booker firing; inter-promo show; promo assignment (**PARTIAL** — opening branches only, see below) |
| `we-world.js` (~21 KB) | `World.cs` portable logic + `Character.EMGGNLCKOHF` + `NAEEIFNFBBO` trig/distance | 55-location name table; location exists/cost/zone/interior; light-setting names; weather roll; crowd-size formula; drawing power (base Popularity + match-context modifiers); attendance formula; ring geometry (corners + ropes, 4/6-sided); nearest corner/rope/rope-height; in-ring-side test; water zones; gym quadrants; world-bounds test; map zoom; suggested destination; arena generation per fed (ring preset, location, barriers, canvas, attendance) |
| `we-atlas.js` (~13 KB) | `Atlas.cs` portable logic + `MBLIOKEDHHB.APGCICKNCFO` | 46 territory names; directed adjacency table (203 pairs, mechanically extracted); like/dislike topic names (1–32); map reset (home territories, random owners, fans, like/dislike presets); like/dislike randomizer; random territory (owned by fed, optionally adjacent); territory count / %; best fans |
| `we-savedata.js` (~34 KB) | `SaveData.cs` (1,287 lines) | Full save schema + defaults; options map (readable keys ↔ `opt*` fields); save/load progress (wrestler + booker tracks, incl. unlock repair, callTime re-roll, future-result reset, card-segment best/worst ratings, atlas + arena restore); roster snapshot/restore with the C# validation pass; version migration chain 1.02 → 1.76 as data + `applyMigrations()`; platform toggle |
| `we-select.js` (~14 KB) | `Scene_Roster_Editor.cs` (303 lines) + `Scene_Select_Char.cs` (806 lines) | Fed cycling (wraps 0–10); BrowseFeds gating; roster-editor field ranges (home 0–46 wrap, rating 60–99, bank step 10,000 with range expanded to current value); belt-name editing; editor colour chip + background tint; info-panel cycle (0–9); fed-move number keys; clone shortcuts (Shift+C/P/B/R/M/A/G) + clone agendas (1–5); relationship pick with full reconciliation; pick outcomes per context (edit / match slot / start career / relationship / meet / clone / intruder); back-out destinations |
| `we-customize-bridge.js` (~12 KB) | — (wiring) | Registers WE face/hair/body/parts providers into `BANNON_CUSTOMIZE` via `registerProvider`. Reads/writes a WE costume + WE character attached to the fighter (`f._weCostumes[1..3]`, `f._weChar`) through the ported rules. No mesh claims: `apply()` returns `visual:false` until a mesh adapter is registered via `registerMeshAdapter(fn)`; `applyVisual()` reports `no-mesh-adapter` honestly. `install()` no-ops with `engine-absent` / `we-absent` and is retryable |
| `we-godwithin-bridge.js` (~15 KB) | — (wiring) | `window.BANNON_GODWITHIN_WE`: career sessions built on the WE ports (startCareer / bookShow / advanceWeek / showSummary / careerSummary / recordResult), fed re-skinning via `setFedMap()` (display override; WE names are the default), persistence under `bannon_godwithin_we_v1` via WE_SAVEDATA shapes. Feature-detects `BANNON_GODWITHIN_WE_DW` (PR #186/#199) and reports it in `status()`; does not duplicate its contracts/hub/rooms/camera surface |

## Method-name map (obfuscated C# → JS)

The decompile's method names are random; this table is the Rosetta stone
for the main ported functions. (Each JS function also cites its C# source
in a comment.)

### Progress / career (`Progress.cs`, `Character.cs`)

| C# | JS | Meaning |
|---|---|---|
| `PAFPKEILCDE` | `WE_PROGRESS.monthOfWeek` | month (1–12) of a week-of-year |
| `CLNPDMEMOCP` | `WE_PROGRESS.weekInMonth` | week-in-month (1–4) |
| `ICNGJHENMEN` | `WE_PROGRESS.weekOfYear` | week-of-year from month + week-in-month |
| `LAKCOMFCBKL` | `WE_PROGRESS.monthName` | month name |
| `CNAMECMHPLK` | `WE_PROGRESS.dateText` | "1st week of January 2026" |
| `EIPNEGNCGLN` | `WE_PROGRESS.durationText` | "1 year and 3 weeks" |
| `HEPPCLJCKHM` | `WE_PROGRESS.careerDateFromRealDate` | real date → career date |
| `DMAPPBHPHKD` | `WE_PROGRESS.ordinal` | ordinal suffix (11/12/13 exception) |
| `OHLEIAPHGOH` | `WE_PROGRESS.money` | money string (rounds to nearest million — quirk, kept) |
| `EFEKPILIHHJ` | `WE_PROGRESS.clearWeek` | clear one week |
| `NNNGBPGMGFI` | `WE_PROGRESS.generateYear` | generate a year's schedule |
| `NDJENMEHCOE` | `WE_PROGRESS.showName` | show display name |
| `EECNBHBIHGG` | `WE_PROGRESS.nextShow` | next show date (today counts if not started) |
| `FLBCEJPKPFL` | `WE_PROGRESS.nextShowAfter` | next show strictly after today |
| `CGIPGFFPONG` | `WE_PROGRESS.nextOpponent` | next booked opponent |
| `BGCPGLHJMPJ` | `WE_PROGRESS.nextFreeDate` | next free date |
| `CMEIIIINMGJ` | `WE_PROGRESS.preferredBookingDate` | preferred booking date |
| `CMCNBOCGINF` | `WE_PROGRESS.dateVsOpponent` | date of a match vs a char |
| `CLLCHJGBOFO` | `WE_PROGRESS.isWeekBlocked` | week blocked (court/injury) |
| `IKEBBMJNFCD` | `WE_PROGRESS.collapseEmptyWeeks` | collapse empty consecutive shows |
| `MIMPJNCDLOG` | `WE_PROGRESS.lastOpponent` | most recent opponent |
| `NNDBKGPNCGE` | `WE_PROGRESS.lastResult` | last result (optionally vs one opponent) |
| `MEMJPLGOMAF` | `WE_PROGRESS.winStreak` | current win streak |
| `JHILPMMACMK` | `WE_PROGRESS.winRateHistory` | win rate % from weekly history |
| `IDLACFHPHBF` | `WE_PROGRESS.matchCountHistory` | match count from history |
| `OGIFKLFHIAA` | `WE_PROGRESS.winRate` | win rate % from counters |
| `CNIKHBAGKFC` | `WE_PROGRESS.matchCount` | match count from counters |
| `FAIIMBCHEAG` | `WE_PROGRESS.showReadyState` | show about to start (0/1/2) |
| `GCEAIKDCDMO` | `WE_PROGRESS.pickMatchType` | pick a match type for a week |
| `COPKFPMCGII` | `WE_PROGRESS.pickGimmick` | pick a gimmick id for a week |
| `KJMGEOPAOKK` | `WE_PROGRESS.pickOpponent` | pick an opponent (Character.cs) |
| `FFFPENHBIOD` | `WE_PROGRESS.fillWeek` | fill in a booked week |
| `BECJNLLGJMH` | `WE_PROGRESS.riskMatch` | risk booking a match |
| `LPJBLHJDMFA` | `WE_PROGRESS.missionText` | mission description (verbatim) |
| `GOKKDENEBDD` | `WE_PROGRESS.titlesHeld` | titles held |
| `ENPCEJAFNPD` | `WE_PROGRESS.fedsWorked` | feds worked |
| `MLKIHFDCAEE` | `WE_PROGRESS.titleTrophies` | total title trophies |
| `BNMKOFKMJBI` | `WE_PROGRESS.fedsAtTrophyLevel` | feds at trophy level |
| `FEEFCAJHAII` | `WE_PROGRESS.hallOfFameRank` | hall-of-fame rank 0–3 |
| `ONJFIGLNJJF` | `WE_PROGRESS.lockedRosterCount` | locked chars on a roster |
| `LIBJPJALKCB` | `WE_PROGRESS.inheritTrophies` | inherit trophies |
| `IPLJNLCLDAB` | `WE_PROGRESS.decodePastGimmick` | negative gimmick → title name |
| `GKBNACPMFDB` | `WE_PROGRESS.recordHallOfFame` | record a HOF entry |
| `LHKMDFAOBFF` | `WE_PROGRESS.seedHallOfFame` | seed placeholder HOF entries |
| `AJBPLJAELHK` | `WE_PROGRESS.rankHallOfFame` | rank HOF by category |
| `IPOKBJBFJAG` | `WE_PROGRESS.startCareer` | start a career (portable core) |
| `IEBJOHGILNF` | `WE_PROGRESS.advanceWeek` | advance one week |
| `FMEOAKCEOBG` | `WE_PROGRESS.fireBooker` | booker fired → owner takes over |
| `MBGDIFJMIHA` | `WE_PROGRESS.interpromoShow` | inter-promotional show setup |
| `EEANPLJLLMA` | `WE_PROGRESS.assignPromo` | assign this week's promo (**PARTIAL**) |

### World / Atlas (`World.cs`, `Atlas.cs`, `Character.cs`)

| C# | JS | Meaning |
|---|---|---|
| `CIHOMEHEECL` | `WE_WORLD.locationName` | location name |
| `COMEDPJDBKM` | `WE_WORLD.locationExists` | location exists on the map |
| `FMPMHDDNGNK` | `WE_WORLD.randomLocation` | random existing location |
| `KCGALJGMGLO` | `WE_WORLD.locationCost` | travel/stay cost |
| `EAEBFCBBMCN` | `WE_WORLD.locationZone` | location climate band |
| `HGDGBEPEKEB` | `WE_WORLD.locationIsInterior` | small interior? |
| `AAHLEKMEGKL` | `WE_WORLD.lightName` | light-setting name |
| `HBCDFHLINJE` | `WE_WORLD.rollWeather` | roll the weather |
| `HKBDMAKPOML` | `WE_WORLD.crowdSize` | crowd-size factor from attendance |
| `EMGGNLCKOHF` | `WE_WORLD.drawingPower` | drawing power (Character.cs) |
| `KJJJAHKNCOH` | `WE_WORLD.attendance` | attendance formula |
| `BNIAGHOEDHA` | `WE_WORLD.measureRing` | ring corner + rope geometry |
| `KBPPBOFMHDN` | `WE_WORLD.nearestCorner` | nearest ring corner |
| `LHHAICFCHKD` | `WE_WORLD.nearestRope` | nearest rope side |
| `HLNHEDJIFNA` | `WE_WORLD.nearestRopeHeight` | nearest rope height band |
| `GBCFIDJILDD` | `WE_WORLD.inRingSide` | point within the ring along a side |
| `HFJLPBDMMEB` | `WE_WORLD.ringSidesFor` | ring-side count helper |
| `KMDDHMEINIO` | `WE_WORLD.inWater` | point in water? |
| `ANHHHOGMAKH` | `WE_WORLD.waterZone` | water zone (sea / ramp / submerged) |
| `HBDDNGJDNIG` | `WE_WORLD.gymQuadrant` | gym quadrant |
| `GBLDMIAPNEP` | `WE_WORLD.insideLimits` | inside world bounds (far-limits half) |
| `MNCIAPLCFDM` | `WE_WORLD.mapZoom` | map zoom factor |
| `AHMNGKNJHNA` | `WE_WORLD.suggestedDestination` | suggested map destination |
| `NIKGKKEJCFL` | `WE_WORLD.generateArena` | generate an arena (portable core) |
| `FHPCDHIGILG` | `WE_WORLD.chebyshevDist` | Chebyshev distance (NOT Euclidean) |
| `PDOBPEFCMCK` / `GPMMBFPCFFL` | `WE_WORLD.projX` / `projZ` | angle+distance projections |
| `JNALJGECOMJ` | `WE_ATLAS.adjacency` | territory adjacency (0/1/2) |
| `DBFEEPCMHEM` | `WE_ATLAS.topicName` | like/dislike topic name |
| `HPNJJOKEKNO` | `WE_ATLAS.randomizeLikes` | randomize a territory's likes |
| `PIMGMPBCODM` | `WE_ATLAS.resetMap` | reset the map |
| `IEAIDIKOFGA` | `WE_ATLAS.randomTerritory` | random territory owned by a fed |
| `BHBLNLBAHFM` | `WE_ATLAS.territoryCount` | territories owned (or %) |
| `NMCMEPPCPBA` | `WE_ATLAS.bestFans` | biggest fan base in a fed's territory |

### SaveData (`SaveData.cs`)

| C# | JS | Meaning |
|---|---|---|
| `PLCEMOKLLCP` | `WE_SAVEDATA.saveProgress` + `saveOptions` | save progress / options |
| `PEDMCEBEOCE` | `WE_SAVEDATA.loadProgress` + `loadOptions` | restore progress / options |
| `AAEHGICDEAE` | `WE_SAVEDATA.snapshotRosters` | snapshot rosters (saved/backup) |
| `CDLIDDFKFEL` | `WE_SAVEDATA.restoreRosters` | restore rosters + validation pass |
| `FCMMKIBFKHK` | `WE_SAVEDATA.applyMigrations` | version migration chain 1.02–1.76 |
| `CGPDKPBPKMP` | `WE_SAVEDATA.applyMaiDanToggle` | platform toggle |
| `JOBBMFONMFA(2)` | `WE_SAVEDATA.torsoExposed` | torso exposure level (Costume.cs) |

### Select screens (`Scene_Roster_Editor.cs`, `Scene_Select_Char.cs`)

| C# | JS | Meaning |
|---|---|---|
| fed wrap (both scenes) | `WE_SELECT.cycleFed` | fed browsing wraps 0–10 |
| `BrowseFeds` | `WE_SELECT.canBrowseFeds` | can the player switch feds? |
| roster-editor fields | `WE_SELECT.stepRosterField` / `rosterEditorRange` | home/rating/bank ranges |
| belt-name fields | `WE_SELECT.setBeltName` | belt-name editing |
| colour chip / BG lerp | `WE_SELECT.editorColourChip` / `editorBackground` | editor colours |
| `IOMOGCLAPFD` | `WE_SELECT.cycleInfoPage` / `toggleInfoPage` | info-panel pages 0–9 |
| number keys | `WE_SELECT.fedMoveKey` | fed-move keys (-, 0–9) |
| Shift+key block | `WE_SELECT.cloneKeyAction` | clone shortcuts |
| clone agendas | `WE_SELECT.cloneAgendaAction` | clone agenda 1–5 |
| `EGPFEGLDMJM` (context 4) | `WE_SELECT.relationshipPick` | relationship pick + reconcile |
| back-out (context 4) | `WE_SELECT.relationshipBackOut` | clear slot/team on back-out |
| `EGPFEGLDMJM` | `WE_SELECT.pickOutcome` | pick outcome per context |
| back-out destinations | `WE_SELECT.backOutScene` | scene to return to |

### Character / Costume / Editor / Roster / Match Setup

The earlier five ports carry their own maps in-file; the headline
entries: `FOOLOEEKEAJ` → `WE_CHARACTER.overall`,
`ICBIMCKOOFL` → experience total, `NIJHIIEIBHI` → relationship counts,
`JELMGJMKKEK` → `WE_MATCH_SETUP` presets, `PINELIAMNBN` → summary text,
`PIMGMPBCODM` (Roster) → `WE_ROSTER.init` / fed defaults,
`PNKNBNBFCFC` → `WE_COSTUME.SLOT_MAX`.

## What was NOT ported

- **`DFOGOCNBECG.cs` (2.6 MB) — the match engine.** Obfuscated names
  throughout; explicitly out of scope for this lane. Follow-up lane.
- **`NEGAFEHECNL.cs` (1.17 MB) — promo/news system.** Not in this pull.
  It holds all promo text, so `EEANPLJLLMA`'s promo table is only
  partially portable: `assignPromo()` ports the opening branches
  (Progress.cs lines 377–~560: rivalry level, streak promo −1125,
  gender/salary promos 1057–1059/1118, title promos 1080–1084, health
  1105, spirit 1119, signing 1012/1013, 1027, crowd 1047) and returns
  `partial: true`. The remaining table (lines ~560–1125, promo ids
  1004–1124, 114 assignments — inventory grepped, not transcribed) needs
  NEGAFEHECNL text to be meaningful.
- **Unity GUI** (`LIPNHOMGGHF.cs` prompt/slider system — not in this
  pull — plus every scene's `Update()` input handling, logo slides,
  profile renders). Only the underlying rules ported (ranges, outcomes,
  reconciliation). `ODONMLDCHHF`'s parameter meanings
  (value, step, holdRate, min, max, wrap) are **inferred** from call-site
  patterns.
- **Live-match sync** (`FFCEGMEAIBP` match state beyond presets/summary,
  `MGPKKCMAAGE`'s hand-off, `HIKKPDLNGNA`'s real-time clock tick).
- **`Card.cs` segments** — booking calls that build `Card` objects
  (`PDBLBLFNDHE`, `JCIMNMHADEE`, `MBGDIFJMIHA`'s card build) are not
  ported; the save layer passes card segments through as opaque objects
  and only reads `time`/`rating`. **Gimmick ids are opaque numbers
  (0–103)** — their meanings live in `Card.cs`/`NEGAFEHECNL.cs` and are
  not invented here.
- **`World.cs` scene construction** — arena/ring/crowd meshes, lighting
  rigs, `KJOEBADBOME` terrain height (260 lines), spawn logic
  (`DIHKHJLKFNC`), `KINBPOGFAML` preset→ring-shape mapping (taken as a
  `ringShape` input by `generateArena`), `EFNENMKELIA`/`KKJICBHPPEL`/
  `FIPPFDFLBLL`/`CIEFJFNEEFJ` scene builds, `GBLDMIAPNEP`'s
  solid-collision half (pass `solidAt` to reproduce it).
- **`Atlas.cs` map UI** — scroll/zoom/glow/vehicle/travel animation,
  `GNMALFKDLHN`/`IALIIHFMOAP` hit tests against Unity RectTransforms.
- **`HAPFAOIMGOL` / `JFLEBEBCGFA` stock** — furniture/weapons inventories
  are passed through the save layer as opaque values only.
- **Costume mesh placement** (`NKDINPJOFEI` / `MBHKBEMIIFL`) — Unity
  transform writes, not ported as code; the constants are preserved below
  for the future mesh lane.
- **Controller calibration / platform code** in `SaveData.cs`
  (pad types, calibration arrays) — schema only; the restore logic that
  touches `HKJOAJOKOIJ` input devices is not ported.

## Faithful quirks (kept on purpose, not bugs)

- **Money rounds to the nearest million.** `OHLEIAPHGOH` uses
  `RoundToInt` on the divisions, so $1,500,000 formats as "$2,000,000"
  and $500 as "$1,000". Ported exactly.
- **Atlas adjacency is asymmetric in 5 pairs** (e.g. 3→6 is 1 but 6→3
  is 2; also 17↔18, 29→21). Verified against the source; kept.
- **Match-setup format −2 sentence is overwritten.** In the win/rules
  summary text, the format −2 interval sentence is replaced by "The
  advertised participants will be doubled by surprise entrants."
  (reproduced in `we-match-setup.js`).
- **`optLight` / `optSigns` / `optExpressions` are saved but never
  restored** by `PEDMCEBEOCE` — `loadOptions()` drops them too.
- **Distances are Chebyshev** (`max(|dx|,|dz|)`), not Euclidean, wherever
  the original calls `FHPCDHIGILG` (nearest corner/rope).
- **"Scandanavia"** is the C# spelling of territory 19; kept verbatim.
- **`randomTerritory` returns the last roll** even after 100 failed
  tries (the C# do/while exits and returns `num` regardless).
- **`pickOpponent` rejection-samples up to 100 times** and returns 0
  when nothing fits; with an empty roster it returns 0 immediately.
- **The "Test Water" easter egg**: `pickGimmick` returns 40 when the
  star's name is "Test Water". Ported verbatim.
- **Hall-of-fame placeholder seeding** (`LHKMDFAOBFF`) gives slot `i`
  weeks=`i`, wins=`i*5`, titles=`i`, wealth=`i*1000`, stats=`i*5`,
  friends=`i` — obviously fake data the game ships; ported as-is.

## Inferences (flagged, not verified against the C#)

- **Roles 1/2/3 = Wrestler/Manager/Referee** (`we-editor.js`) — inferred
  from the Scene_Editor string set + role checks.
- **`ODONMLDCHHF` parameter meanings** — inferred from call-site
  patterns (see "What was NOT ported").
- **Adjacency value 2 = "sea route"** — inferred from the pairs involved
  (island hops); the C# never names the distinction.
- **`locationZone` band meanings** (1 outdoor-open / 2 outdoor / −1
  indoor) — inferred from the location lists.
- **`HFJLPBDMMEB` / `ringSidesFor`** — purpose unclear from the C#
  (returns 3 for a square ring, 4 for a hexagonal ring when arg is 1);
  ported as a neutral helper.
- **`EMGGNLCKOHF` spotlight parameters** (`NHMKFGOLHJA`/`FEAOFHKANPP`,
  exposed as `favA`/`favB`) — the C# never names them; values 7/18/19/
  20/26/27 are match/gimmick slots and `−id` is the crowd favourite,
  per the modifier conditions.

## Mesh-placement constants (for the future mesh lane)

`Costume.MBHKBEMIIFL` (footwear scaling, limbs 14–15) and
`Costume.NKDINPJOFEI` (footwear placement, slots 28/31) write Unity
transforms, so they are data here, not code. `PCNHIIPBNEK[i]` is the
i-th body-part GameObject; `FOEINCEMPDF()` is the "barefoot?" test
(shape[28] and shape[31] both 0 — see `we-costume.js` `feetCovered`).

**`MBHKBEMIIFL` (limbs 14–15, optional single-limb arg):**

| limb | base localScale | legMass < 0 adjustment |
|---|---|---|
| 14 | (1.38, 1.22, 1.28) | multiply all axes by `1 + legMass/1000` |
| 15 | (1, 1, 1) | same multiplier |

**`NKDINPJOFEI` (slot 28 or 31; `s` = `shape[slot]`):**

| condition | localScale | localPosition |
|---|---|---|
| editor scene (60) and s ≤ 12 | (1, 1, 1) | (0.0006264, 0.112059, 0.567736) |
| barefoot and s = 3 | (0.93, 0.93, 0.93) | (0.0006264, 0.21, 0.567736) |
| barefoot and s = 4 | (0.92, 0.92, 0.92) | (0.0006264, 0.21, 0.567736) |
| barefoot and s = 5 | (0.92, 0.92, 0.92) | (0.0006264, 0.2, 0.567736) |
| barefoot and s = 25 | (1.1, 1.3, 1.1) | (0, 0.15, 1) |
| barefoot and s = 27 | (2.3, 2.5, 2.5) | (0, 0.1, 1) |
| barefoot and s = 36 | (2, 2, 1.9) | (0, 0.15, 1) |
| barefoot and s = 37 | (2.3, 2.3, 2.2) | (0, 0.25, 0.79) |
| barefoot and s = 63 | — (scale untouched) | y = 0.2, z unchanged |
| s in 1–3 or 6, and head shape[3] in 6–8 | y × 1.05 | — |
| head shape[3] in 12–13 and s = 40 | y = 0.71 | — |
| hair shape[18] in 1–3 and s = 46 | — | eulerAngles (−15, 0, 0) |
| s = 47 | body/muscle-mass driven (below) | z = 4.44 + muscle terms |
| s = 49 and bodyMass ≠ 0 | (0.56 + 0.04·(bodyMass/100), 0.56, 0.61) | — |
| face shape[17] > 0 (not 12–15) and s = 53 | (1, 0.84, 0.84) | — |
| shape[28] or shape[31] in 61–62 and s = 53 | (1.03, 0.84, 0.84) | — |
| s = 55 and bodyMass ≠ 0 | — | (0, −(0.4 + bodyMass/1000), −0.75) |
| s = 56 and bodyMass ≠ 0 | — | (0, −(1.2 + bodyMass/500), 1.9) |

Shape 47 scale (x, y, z=1), starting from (1, 1, 1): if torso shape[2]
is 1 — bodyMass > 0 adds bodyMass/1000 to x and bodyMass/250 to y;
muscleMass > 0 adds muscleMass/2000 to x, muscleMass/1000 to y, and
muscleMass/500 to the z-position base 4.44. Otherwise — bodyMass > 0
adds bodyMass/850 to y; muscleMass > 0 adds muscleMass/3000 to x,
muscleMass/850 to y, muscleMass/666 to z.

## Wiring

- **Editor → `BANNON_CUSTOMIZE`**: `we-customize-bridge.js` registers
  four providers (`face`, `hair`, `body`, `parts`). Face = slot 17
  (textures 0–12, shapes 0–20, flesh range); hair = slot 18 (shapes
  0–8, textures 0–2); body = height/bodyMass/muscleMass/armMass via
  `WE_EDITOR` ranges; parts = every other slot as range items
  (texture/shape/flesh per `SLOT_MAX`). Costume writes go through
  `WE_COSTUME.setTexture/setShape/setFlesh` (clamped, mirrored).
  Three costumes per fighter (`f._weCostumes[1..3]`); shared slots
  (3, 17–20) behave per WE rules. No mesh adapter ships — visuals are
  the mesh lane's job (`registerMeshAdapter` hook).
- **Career → God Within**: `we-godwithin-bridge.js` exposes
  `window.BANNON_GODWITHIN_WE` (startCareer, bookShow, advanceWeek,
  showSummary, careerSummary, recordResult, save/load under
  `bannon_godwithin_we_v1`). It complements — does not duplicate —
  the WE_DW brick (PR #186/#199), which owns contracts, hub travel,
  rooms, and camera. WE fed names are the display default; `setFedMap`
  re-skins them onto Bannon promotions.
- **Not wired yet**: match-engine hooks (no engine ported), promo text
  (needs NEGAFEHECNL), Card/segment booking UI, the mesh adapter.

## Constants worth knowing

- `no_chars = 350`, `no_costumes = 3`, `no_feds = 10`, `school = 9`
  (fed), `fedLimit = 48`, max cast 20, max match type 25.
- Stats: `['', 'Popularity', 'Strength', 'Skill', 'Agility', 'Stamina',
  'Attitude']`; stat[0] mirrors health; stats clamp 50–99, health
  0–100; height 1.0 = 6ft 2in.
- Relationship slots: [1] partner, [2] tag teammate, [3] friend
  in-ring, [4] enemy in-ring, [5] friend out, [6] enemy out; value
  1/−1/0/69 (romantic).
- Costume slots 1–16 = limbs (same ids as Character limb names),
  17–33 extras; slot 17 face, 18 hair, 21/22 headgear, 28/31 footwear,
  29/30↔32/33 mirrored arm extras; shared-across-costumes slots are
  3 + 17–20.
- Career: 48 weeks/year, 4 weeks/month; PPV on the 4th week; bank
  starts 5000 (4000/3000/2000 at difficulty 3/4/5+); callTime re-rolls
  18–22 weekly; sleep recovery `health += Stamina/10 × quality` per
  hour, spirit lerps 10% toward `15 + Attitude/2`.
- Show codes: −2 Court Case, −1 Injured, 0 none, 1 TV, 2 PPV,
  3 Tournament, 4 Inter-Promotional, 5 Charity, 6 Memorial.
- Modes: 0 exhibition, 1 wrestler career, 2 booker career.
- Locations: 55 (ids −2..55, gaps unnamed); territories: 46.
- Ring: size 0.9 default, ground 10.5, middle 16.85, top 20.85;
  corners at ±27.5×size (4-sided); ropes at 27.75×size, y = ground+6.5.
- Save: best/worst rating default 3000; `backButton = 3`;
  `camDistracted = 1`; `optOutline = 1`.

## Provenance

- Decompile: ilspycmd 8.2, Steam app 1620340 / depot 1620341, full
  depot pulled 2026-10-23 (517 MB), 88 C# files, ~5.9 MB.
- This lane read in full: `Character.cs`, `Costume.cs`, `Roster.cs`,
  `Progress.cs`, `World.cs` (portable logic), `SaveData.cs`,
  `Scene_Editor.cs` (key sections), `Scene_Match_Setup.cs` (option
  ranges + summaries), `Scene_Roster_Editor.cs`, `Scene_Select_Char.cs`,
  `Atlas.cs` (portable logic), `FFCEGMEAIBP.cs` (presets + summary),
  plus `NAEEIFNFBBO.cs` / `PFKAPGFJKHH.cs` / `MBLIOKEDHHB.cs` helpers
  as needed.
- `FFCEGMEAIBP.cs` was fetched via the GitHub API during this lane
  (140,896 bytes); it was missing from the original 34-file pull.
