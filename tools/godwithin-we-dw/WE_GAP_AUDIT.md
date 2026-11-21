# WE v1.8.0 + Devil Within — Gap Audit (PR #186 → v1.1.0)

**Auditor:** Stream 4 (WE v1.8.0 + Devil Within 100%), God Within expansion program.
**Date:** 2026-11-20. **Audited:** PR #186 (`muse/godwithin-we-dw` @ `c160aef9`,
`BANNON_GODWITHIN_WE_DW` v1.0.0, 728 lines) against the WE v1.8.0 decompile
(86 `.cs` files, 212,870 lines — `Characters.cs:10: latestVersion = 1.8f`,
`no_chars = 350`), the WE v1.8.0 Manual, the v1.8.0 Steam changelog, and
`DEVIL_WITHIN_CONTENT.md` (CJ800 FAQ v2.30a + MrPrinceYL recomp docs).

**Method:** every one of the 43 obfuscated classes + the readable classes was
checked against the v1.0.0 brick, the v1.0.0 wiring doc
(`docs/GOD_WITHIN_WE_DEVILWITHIN.md`), and the v1.0.0 data files
(`assets/data/godwithin/we-v180.json`, `devilwithin.json`). Class
identifications come from `godwithin-we-devilwithin/notes-we-class-scan.json`
(string-literal scan). Engine facts (what Bannon already ships) were read from
`BANNON_v150.html` on `muse/web-upgrade` @ `2bf2c80e`.

**Verdict:** PR #186 wired the six build-plan steps at foundation level and was
honest about its limits (its Limits §1–6). It did NOT wire WE v1.8.0 100%:
**27 WE gaps + 14 Devil Within gaps** below. Two of v1's contract clauses are
wrong against the decompile (see C-1, C-2). This audit is the work list for
v1.1.0 — every gap marked WIRE is wired in the v1.1.0 brick; gaps marked DATA
land as data; gaps marked OUT are owned elsewhere or are not game logic.

**How to read the severity:** `CORE` = a WE/DW system the player feels every
session. `SYSTEM` = a full subsystem with its own rules. `DATA` = tables the
game reads. `FIX` = v1 said something the decompile contradicts.

---

## 1. What PR #186 already covered (do not redo)

| WE/DW system | v1.0.0 coverage | Evidence |
|---|---|---|
| Hub path (locker room → arena → parking → street) | `hub()`/`goHub()` through LIFE places | brick §hub |
| WE v1.8.0 zones (junction/suburbs/trailer park) | Data only; resolves via LIFE roles, falls back to STREET | brick `WE_ZONES_V180`; doc Limit #5 |
| WE v1.8.0 vehicles (bicycle/car/van) | Travel-time multipliers only (1.5×/0.6×/0.8×) | brick `WE_VEHICLES` |
| WE v1.8.0 rentable houses | Suburbs $60/wk, trailer $35/wk; `rent()` | brick `WE_HOUSES` |
| WE v1.8.0 plane access $100 | Charged on TRANSIT/airport travel | brick `PLANE_COST` |
| Template dialogue (live data) | `templateLine()` — 4 templates + gossip line | brick §populated world |
| Gossip | `gossip()` — universe news + feud lines | brick §populated world |
| DW team rule | `startBrawl()`/`canHit()` — `_dwTeam` flags | brick §populated world |
| Devil gauge / daemon core | Gauge 0–100, transform, drain, revert, reset per run | brick §daemon core |
| Transform pushback | Pushes mobs <6 units away on transform | brick `transform()` |
| Contracts (display) | 12 clauses as offer data; `contractOffer()`/`signContract()` via universe `negotiate()` | brick `WE_CLAUSES` |
| Gym stations | 4 stations → LIFE.train + LEGACY.train + −2 physical | brick `WE_TRAINING` |
| Office / lockers / announce desk | Meeting + offer; stock list; take the desk | brick `rooms()`/`interact()` |
| Persistence | `bannon_godwithin_v1` (gauge, form, symbols, gauntlet, houses, vehicle, contracts, camType) | brick §persistence |
| Gauntlet (5 stages, mobs, bosses) | `startGauntlet()`; mob/boss spawn; combo Force; rank + gold | brick §gauntlet |
| DW mob tables (HP/FP per level) | All 11 mobs × levels, FAQ numbers | brick `DW_MOBS` + `devilwithin.json` |
| DW combo Force table | Real 5–100+ table | brick `DW_COMBO` |
| DW rank multipliers + formula | Real (Force+5,000) × mult table | brick `DW_RANK_MULT` |
| Evil Symbols (collect) | 40 symbols at fixed offsets, 2nd playthrough+ | brick §evil symbols |
| Camera selector | mdickie / follow / hardcam | brick §camera |
| Panel + banner buttons | `☰ WE/DW` panel; CAM cycler | brick §panel |
| Bug fix | `nearestNPC` exported from BANNON_GODWITHIN | doc "Bug fixed" |

Already wired by EARLIER PRs (not v1, not this stream): in-ring engine +
match rules + move DB (PR #140), CPU logic + Atlas (PR #119), UE wiring
(PR #120), roam spine / LIFE / universe / legacy / dialogue / environments /
props / promotions (shipped engine modules — see the v1 doc's "honest
headline" table).

---

## 2. WE v1.8.0 gaps — what v1 missed

### W-1. World builder details (GIMNNPMAKNJ.cs, 7,760 lines) — CORE, WIRE
**v1:** three zone rows (name/role/note). No builder model, no location map,
no block data, no prop placement.
**The decompile:** the world is built from BLOCKS — quads defined by 4 corner
coordinates + ground height + ceiling height + a type flag
(`NALPMNNGKAE`, "Measuring blocks for location=" + `World.location` +
" ringShape=" + `World.ringShape`). Per-location block/object counts measured
from the builder: Backstage 5/7, Office 5/3, Studio 0/1, Gym 2/4, Toilet 10/3,
Barber Shop 6/1, Bar 13/2, Subway 19/11, Street 0/13, Train 10/10, Hospital
3/3, Hotel 2/2, Cemetery 6/4, Plane 9/4, Airport 7/6, Cinema 0/3, Beach Resort
14/6, Swimming Pool 6/4, Court 13/3, Press Conference 3/2, Junction 16/17,
Forest 0/4, Suburbs 28/9, House 8/1, Basketball Court 30/4, TV Studio 3/1,
Trailer Park 14/9, Trailer 36/3. Locations carry ring shapes (`ringShape` 0/1/2),
barriers/railings (`Barriers/NorthEast`, `Railings/NorthWest`), and trigger
zones (`JBGEBIDPBOK`: bounds check + audio/particle on trigger + material
swap) and world objects (`OGAJMOPCPLJ`: same quad record as blocks).
**v1.1.0:** `worldBuilder` section — full location map (§W-2), the block
record model, per-location block/object counts, ring shapes, barrier/railings
flags, trigger-zone registry, and the LIFE-role mapping for every location
(incl. the v1.8.0 JUNCTION/SUBURBS/TRAILER_PARK/HOUSE roles, with the
documented fallback when the world builder has no such role yet).

### W-2. Full location map (World.cs `CIHOMEHEECL`, lines 250–420) — DATA, WIRE
**v1:** `we-v180.json` lists 24 locations; the brick uses 3.
**The decompile:** 39 locations by ID: −2 Epic Arena, −1 Indoor Arena,
0 Outdoor Arena, 1 Classic Arena, 2 Backstage, 3 Office, 4 Studio, 5 Gym,
6 Toilet, 7 Barber Shop, 8 Bar, 9 Subway, 10 Street, 11 Train, 12 Hospital,
13 Hotel, 14 Cemetery, 15 Plane, 16 Airport, 17 Cinema, 18 Beach Resort,
19 Swimming Pool, 20 Court, 21 Press Conference, 22 Junction, 23 Forest,
24 Suburbs, 25 House, 26 Basketball Court, 27 TV Studio, 39 Bus, 40 Arcade,
49 Trailer Park, 50 Grocery Store, 51 Clothes Store, 52 Sports Store,
53 Hardware Store, 54 Technology Store, 55 Trailer. (Arenas −2..1 collapse to
"Arena" with "the" or in mode 1. Bus/Arcade are built outside the block
function.) The v1.8.0 new locations are 22/24/25/49/55.
**v1.1.0:** the full 39-location table in `we-v180.json` + `locations()` /
`locationName(id)` in the brick, each with its LIFE-role mapping and its
block/object counts from W-1.

### W-3. Contract clause EFFECTS + the real 15-clause set (HJMNFNHBABO.cs) — CORE, WIRE + FIX
**v1:** 12 clauses, display-only (the universe's `negotiate()` never sees
them); two are wrong (see C-1, C-2); two real clauses are missing entirely.
**The decompile** (`KDDDGLMLBOJ`, lines 289–375): clauses are signed integers,
−6..−1 promoter-favouring, 1..9 wrestler-favouring, 0 = None. Verbatim:
−6 Immediate Start "(Will be available without delay)"; −5 Overtime "(Cannot
refuse additional responsibilities)" / "(Expected to work several times per
show)"; −4 Incentive "(Only paid for winning matches)"; −3 Enhancement Talent
"(Only paid for losing matches)" / "(Not expected to win matches)"; −2 No
Compete "(May not sign with a rival promotion)"; −1 No Creative Control "(May
not make or refuse any changes)"; 1 Creative Control "(Right to make or refuse
any changes)"; 2 Iron Clad "(Cannot be terminated prematurely by either
party)"; 3 Win Bonus "(Wins pay more and losses pay less)"; 4 Downside
Guarantee "(Paid each week no matter what)"; 5 Health Insurance "(Compensated
for any health issues)"; 6 Favoured Nations "(Pay rises to match any other
employee)"; 7 Nepotism "(Existing relationships are signed to the same deal)";
8 Title Push "(Promised to be booked as or against a champion)"; 9 Part Time
"(Scheduled to work fewer dates)". Contract generation: length 4–48 weeks,
pay rounded to 100, sign bonus rounded to 1,000. The contract page has 5
Title/Value rows + a ClauseExplain panel + a SignatureLine. The Manual adds:
favourable deals need champion/top-talent status; you can change each value
before committing at the signature line; X/back withdraws.
**v1.1.0:** the full 15-clause table (with the real WE text) replacing the
v1 12; each clause gets an EFFECT enforced in the brick — pay rules
(Incentive/Enhancement/Win Bonus/Downside/Favoured Nations), No Compete
blocks rival signings, Iron Clad blocks early termination, Nepotism signs
relationships, Title Push flags booking priority, Overtime accepts extra
dates, Part Time reduces dates, Health Insurance refunds medical costs,
Immediate Start skips any waiting period, No Creative Control blocks creative
refusals; plus contract generation (length/pay/sign-bonus rules) and the
contract-page model (5 rows + ClauseExplain + SignatureLine).

### C-1. FIX — v1 "Incentive" description is wrong
v1: "Bonuses for hitting targets (wins, titles, attendance)." The decompile:
Incentive (−4) = "(Only paid for winning matches)". v1.1.0 corrects it.

### C-2. FIX — v1 "win/loss-only pay" is not a WE clause; "champion promise" is a rename
v1 invented `winLossOnlyPay` ("Pay only when booked to compete (or to win), no
downside") — no such clause exists in WE; the real pay-conditional clauses are
Incentive (−4, only paid for winning) and Enhancement Talent (−3, only paid
for losing). v1's `championPromise` is WE's Title Push (8) renamed. v1.1.0
drops the invented clause and uses the real names/text.

### W-4. Screen-flow controller (LIPNHOMGGHF.cs, 3,565 lines) — SYSTEM, WIRE
**v1:** a single panel; no screen model, no navigation, no tab/page structure.
**The decompile:** a global menu/screen-flow controller with the tab strip
"> Roam >", "> Card >", "> Upgrade >" and the screen registry: Roam, Card,
Upgrade, Calendar, News, Finances, Titles, Trophies, Database, Atlas,
Options, Roster, Editor, Meeting, Charts, Map, Save, Next Week, Booking
Career, plus `musicMain` and news. `GLFLKKANOBF.cs` is the tab UI component
("Updating tab", Background/Corners/Prompts).
**v1.1.0:** `screens` section — the full screen registry with each screen's
purpose and its Bannon surface (LIFE_UI / universe / legacy / panel /
database view), the tab strip model (Roam/Card/Upgrade + the rest), and a
`goScreen(name)` router that opens the matching Bannon surface where one
exists and shows the data view where it doesn't. The Database rankings
(§W-20), match types (§W-21) and options (§W-22) ride on this registry.

### W-5. Camera system (BLNKDHIGFAN.cs, 1,613 lines) — SYSTEM, WIRE
**v1:** 3 camTypes (mdickie/follow/hardcam); follow-cam has no push-out, no
focal point, no photo mode.
**The decompile:** a "Camera Focal Point" GameObject (line 1276, hips-anchored
— "Hips"); photo mode `PGJOAKANLCN(charId, costume=2, side=1, scale=0.75)` —
poses a character in a costume in front of a "Photo BG" + "Photo Overlay"
(170°/190° facing, BG at z=750×scale, overlay at z=−500×scale); "Pushing
camera out as it gets closer..." (line 810: manual push-out adds 25% distance);
"Speeding up camera because of angle difference" (angle catch-up); framing
constraints (". too close to P", ". too close to centre", ". too far from
centre"); camera mode 5 (height ×1.5 / distance ×1.25 when the subject is
elevated); camera mode 7 (corner cam — nearest of 4 ceiling-corner positions,
ceiling×0.9; arena corners at ±58, height 14; location 22 at ±50, height 50).
The changelog adds: a "Random" camera angle (Nov 2025) and logic that "stays
the correct side of the train in the subway".
**v1.1.0:** `photoMode(charName, costumeIdx)` (pose + BG/overlay + capture
note); the focal-point model (hips-anchored, exposed as `camFocal()`); push-out
added to the follow-cam (distance grows as the player nears a wall/obstacle);
corner cam as a 4th camType (`corner`); angle catch-up in follow-cam;
framing-constraint constants; `camModes()` listing all modes incl. Random.

### W-6. Weapons catalog + behaviors (GDFKEAMIOAG.cs, 4,665 lines) — CORE, WIRE
**v1:** no weapons at all. (Bannon ships `BANNON_WEAPONS` — 10 entries:
steel chair, barbwire bat, baseball bat, shovel, table, ladder, steel steps,
announce desk, wood crate, cardboard box — plus `BANNON_MDICKIE`'s
classifier, which weaponizes MDickie props by regex class: edged/blunt/
shatter/firearm/sport/furniture/wearable/nature. The WE catalog was never
mapped onto it.)
**The decompile:** ~90 weapons incl. Barbed Bat, Baseball Bat, Brass Knucks,
Chainsaw, Dynamite, Extinguisher, Crowbar, Dumbbell, Cricket Bat, Golf Club,
Guitar, Hammer, Hockey Stick, Nightstick, Syringe, Medical Kit, Thumbtacks,
Handcuffs, Beer Bottle, Milk Bottle, Brick, Rock, Plank, Wooden Board, Table
Leg, Table Piece, Cage Piece, Ladder Piece, Trashcan Lid, Trophy, Tyre,
Skateboard, Light Tube, Chain, Cane, Broom, Crutch, Cue, Pipe, Sign, Shoe,
Shovel, plus food (Apple, Banana, Burger, Chicken Leg, Corn, Egg, Fish, Ham,
Hotdog, Orange, Pizza, Ribs, Steak, Watermelon), balls (American Football,
Baseball, Basketball, Beach Ball, Football, Tennis Ball), and misc
(Backpack, Bag, Book, Briefcase, Camera, Cash, Cigarette, Console, Gift,
Large Gift, Hairdryer, Luggage, Magazine, Microphone, Mobile Phone, Pallet,
Pay Phone, Phone, Picture, Pillow, Rubber Chicken, Tablet, Tissue, Tombstone,
Water Bottle, Weight, Bone, Glass Pane, Smoke, Liquid, Fire, Explosive).
Behaviors in code: "Deactivating weapon", "Exploding ", barbed/bleed, chain
entanglement (changelog: "Swinging weapons can become entangled"), hand
swapping ("Objects automatically swap hands"), smash-in-hand ("Objects that
smash in your hand are no longer treated as if they're still there!"), medical
items restore health/spirit faster (changelog Dec 2024).
**v1.1.0:** `weapons()` — the full WE catalog with class (mapped onto the
`BANNON_WEAPONS`/`BANNON_MDICKIE` classes), mass/reach/integrity where the
engine's units apply, bleed/explosive/shatter flags, and the WE-only
behaviors (chainsaw, dynamite, thumbtacks-as-hazard, syringe/medical-kit
healing, food-as-health); `weaponStock()` generates per-location weapon stock
(JFLEBEBCGFA model: "Generating weapons stock", slots, "Replacing old stock
at slot"); `pickupWeapon(name)` routes to `BANNON_WEAPONS.pickup` where the
weapon exists in the db and records the WE entry otherwise.

### W-7. Vehicle DRIVING model (GDFKEAMIOAG.cs + Stock.cs) — SYSTEM, WIRE
**v1:** vehicles are travel-time multipliers; you never get in one, drive
one, or run anyone over.
**The decompile:** vehicles have Axels/FrontWheels/RearWheels; NPCs flee
incoming vehicles ("Fleeing incoming vehicle to ", GGKBLABCJFN.cs); Stock.cs
has "Parking vehicle". The v1.8.0 changelog: "every type of car, a van, and a
bicycle". `BANNON_MDICKIE` already dresses locations with PARKED vehicles
from `BANNON_WORLD.list('vehicle')` — the driving layer is what's missing.
**v1.1.0:** `drive(vehicleId)` — mount/dismount, travel with the v1 time
multiplier, run-over risk (NPCs flee; a hit is an assault with LIFE
consequences via `reportAssault`), `parkVehicle()` (Stock model), and the
vehicle roster (car types + van + bicycle + motorcycle, which appears in the
furniture file). Driving physics stays the engine's; the brick wires the
rules, the roster, and the consequences.

### W-8. Dialogue engine categories (NEGAFEHECNL.cs, 35,625 lines) — SYSTEM, WIRE (bounded)
**v1:** 4 templates. The v1 doc admits this (Limit #6: "Dialogue is template +
news, not the full 35,625-line engine").
**The decompile:** a branching dialogue engine with line families for
greetings, meetings, promos, negotiations ("Alright, I'll take a pay cut.",
"I'll bribe you to lose."), training advice ("Agility by climbing the wall in
the gym"), injury/surgery/therapy ("After I got injured, I wasn't sure if I…",
"After this surgery, you could be back…"), betrayal, streaming ("A lot of
people are getting involved in streaming."), retirement, confrontation,
excuses ("Alright, I suppose my dreams can wait a little longer."), and
tutorials ("ATTACK, RUN or PICK-UP with or without a direction."). The
Manual's Talking Points: people talk if you linger; initiate by gesturing
while focusing on them; admit it was a mistake or keep going; roster talk =
work with/against; manager/partner talk = end the relationship; booker in
office = retire.
**v1.1.0 (bounded, honest):** the full 35,625-line branching engine is NOT
ported — that is a multi-PR program on its own and Bannon already ships
`BANNON_DIALOGUE` + `BANNON_STORY` + `BANNON_LEGACY` meetings. What v1.1.0
wires: `dialogue(category, name)` with 12 categories (greeting, meeting,
promo, negotiation, training, injury, betrayal, streaming, retirement,
confrontation, excuse, tutorial), each with template pools filled from LIVE
universe data (the WE model — names, belts, ratings, contracts, dates), plus
the Talking Points flow (`talkTo(name)` — linger/gesture-initiated, with the
manager/partner/booker meanings). The audit states plainly: this is the WE
dialogue MODEL wired, not the full engine ported.

### W-9. News/gossip headline taxonomy (BFBKLJHKKGE.cs, 3,039 lines) — SYSTEM, WIRE
**v1:** `gossip()` replays universe news + one feud template ("A fight
erupted backstage between X and Y").
**The decompile:** a headline generator with 100+ headline templates across
families — injury ("Career Threatening Injury", "Critical Condition",
"Doctor Death"), contracts ("Contract Extension", "Free Agent", "Blood
Money"), titles ("Champion Stripped", "Champions Stripped"), betrayal
("Breaking Bad", "Bad Company", "Bad Influence", "Good Friends, Better
Enemies"), retirement/death ("GAME OVER", "Empty Nest", "End Of The
Rainbow"), polls ("An online poll has identified "), attendance ("Attendance
Record"), culture ("Cancel Culture", "Campus Culture", "Cult Following", "A
cult following of "), comeback ("Back In Action", "Back To Work"), apology
("Apology Tour"), hype ("Best In Show", "Best In The World", "Big Draw",
"Getting Over", "Getting Stronger", "Golden Age", "Greatest Show On Earth"),
feuds ("Grudge Match", "Bury The Hatchet", "Backstage Brawl", "Botchamania"),
money ("Gold Digger"), and event frames ("A new wrestler by the name of '",
"After being exposed to ", "After just one match, ", "Despite their best
efforts, medics were not able to resuscitate the ", "Footage of when ",
"Congratulations to ", "Happy New Year").
**v1.1.0:** `headlines()` — the full taxonomy by family; `newsGen(event)` —
generates a WE-style headline from a live universe event (win/loss, injury,
signing, title change, betrayal, retirement, feud heat) and feeds it into the
gossip pool; the "HEADLINE" format preserved.

### W-10. Post-show results + weekly news (IMNHOCBFGHJ.cs, 2,552 lines) — SYSTEM, WIRE
**v1:** nothing — no post-show flow, no weekly digest.
**The decompile:** "Finding weekly news", "In all the latest action from ",
"In all the latest gossip from behind the scenes", "In all the latest news
from ", "Proceeding to show ", "Skipping because no news!", "Singles match".
(The INVENTORY's "real seize check" note traces to Progress.cs:1938 — `text =
"seize " + Atlas.name[missionTarget]` — a seize-TERRITORY mission on the
Atlas, which is PR #119's Atlas domain, not this file.)
**v1.1.0:** `weeklyNews()` — the post-show digest (results + gossip + news,
in the WE frames) and `postShow()` — the after-match news beat the Manual
describes ("Upon playing a match, you will get to read any news before
landing back through the curtain an hour later").

### W-11. Gesture/taunt library (BAMPCDDGJDM.cs, 2,064 lines) — SYSTEM, WIRE
**v1:** no gestures at all.
**The decompile:** a 150+ gesture library in one method: "Beat Chest", "Belt
Around Waist", "Belt Over Shoulder", "Bicep Flex", "Bicep Kiss", "Blow Kiss",
"Bring It", "Calm Down", "Can't See Me", "Cero Miedo", "Clenched Fist",
"Come Here", "Count Fingers", "Crotch Chop", "Cue Action", "Cupped Ear",
"Curse" (v1.8.0 new pointing gesture), "Dare To Hit", "Diamond Sign",
"Disqualify", "Double Point", "Fist Pump", "Folded Arms", "Go To Sleep",
"Grind Hips", "Guitar Strum", "Gun Fingers", "Handgun", "Hands On Hips",
"Here Comes The Boom", "Invite Applause", "L Sign", "M Sign", "W Sign",
"Microphone Speech", "Middle Finger", "Monster Claws", "Muscle Pose A/B/C",
"OK Sign", "Point At Sky", "Point At Chest/Face/Ground/Head", "Point
Forwards/Left/Right", "Roar", "Salute", "Samoan Wave", "Shake Finger",
"Shush", "Statuesque", "Throat Slice", "Thumbs Up/Down", "Too Sweet",
"Two Sweet", "V Sign", "Wave", "Woo", "Yes Movement", "Apply First Aid",
"Ask The Question", "Adjust Costume/Mask", "Drink", "Eat", "Examine",
"Hold Camera/Sign/Trophy", "Need To Pee/Crap", "Selfie", "Smoke",
"Surrender", "Thinking", "Title Celebration", "Remove Top" (costume-change
taunts, May 2025), "Rewind", "Loaded Fist", "Goosebumps", "Shivering",
"Trembling Fingers", "Emotional", "Solemn", "Unbelievable", "Get Out Of My
Face", "Go Away", "Go Ahead", "Make Point", "Make Decision", "Stay Back",
"Separate", "Rule Out", "No Problem", "Pat Chest/Shoulder/Stomach",
"Rub Fingers", "Style Hair", "Waist Fiddle", "Wrist Fiddle", "Phone Fiddle",
"Play Flute", "Hairdryer", "Syringe", "Slide Through", "Resume", "Clap",
"Double Count", "Single Count", "Double V Signs", "Double Ring Burst/Loop",
"Hand On Chest", "Head In Hands", "Hands Together", "Fist In Palm",
"Fist On Palm", "Fist Palm", "Fist Palm Down", "Overhead Fist Pump",
"Shake Raised Arms", "Shake Trophy", "Hold Trophy", "Outstretched Arms",
"Outstretched Edge", "Thumb Chest/Raised/Shoulder/Shoulders/Stampede",
"Thumbs Into Outstretched", "Thumb Outstretched", "Point Straight
Forwards/Left", "Point At Ear/Prop", "Here Or There", "Listen To
Announcement", "Speech B", "Speech Loop", "Pocket Left/Right/Loop",
"Pockets", "Roll Up Sleeve", "Clenched Fists", "Clenched Titles",
"Constant Disappointment", "Disappointment", "Crossed Fingers", "Cover Up",
"Crotch Cross", "Fancy Cupped Ear", "Bicep Curl", "Biceps Flex",
"Adjust Glove", "Grind Hip", "Grind Side To Side", "Guitar Thrash",
"X Sign", "L Sign", "Milk America Great Again", "Wind Up", "Shrug
Shoulders", "Samoan Wave", "Self Abuse". The Manual ties gestures to spirit
("Simply taunting with objects or near certain scenery will allow you to
interact with them for your own amusement") and to Talking Points (gesture
while focusing on someone to start a conversation).
**v1.1.0:** `gestures()` — the full catalog (grouped: taunt, point, pose,
respect, insult, prop, costume, emotion, conversation); `gesture(name,
target)` — performs it: raises spirit (§W-14), triggers Talking Points when
aimed at an NPC, costume-change taunts flag the attire change, and the
feed line names the gesture. (Animation playback is the engine's animation
system; the brick wires the library, the rules, and the effects.)

### W-12. Furniture + stacking (GGKBLABCJFN.cs, 4,178 lines) — SYSTEM, WIRE
**v1:** 4 room props (lockers, punchbag, desk, phone, announce desk).
**The decompile:** the furniture catalog — Announce Desk, Armchair, Bed,
Bench, Bicycle, Cardboard Box, Computer Desk, Desk, Folding Chair, Metal
Table, Motorcycle, Office Chair, Picnic Table, Sofa, Table, Table (Round) —
with stacking ("Attempting to stack item ", "Inserting on top of item ",
"Losing stack on broken base"), breakage ("Hitting item", "Deactivating
item"), and per-item fire/flee behavior ("Fire child found at ", "Fleeing
incoming vehicle to "). The changelog: "Falling on furniture shakes it
properly"; "You can sleep in any chair if you sit still long enough (in
roaming mode)"; "More lockers can actually store objects on their shelves."
**v1.1.0:** `furniture()` — the catalog with stack/break/sit/sleep flags;
`stackProp(a, b)` / `breakProp(id)`; `rooms()` gains the furniture list per
location (from the W-1 prop placement); chairs/beds feed the sleep system
(§W-15) as surfaces.

### W-13. Inventory/stock slots (HAPFAOIMGOL.cs, 1,351 lines + JFLEBEBCGFA.cs) — SYSTEM, WIRE
**v1:** `interact('lockers')` lists `LIFE.stock()` (SHOP places only).
**The decompile:** a slot inventory — "Generating stock for first time",
"Found inactive slot at ", "Reloading item at slot", "Replacing old stock at
slot", "Stacking ", "Increasing array to "; weapons stock is the same model
("Generating weapons stock", "Reloading weapon at slot", "Removing existing
prop ", "Resetting portrait props").
**v1.1.0:** `inventory()` — the slot model (slots, stacking, replace/reload)
layered on `LIFE.stock()` + the weapons stock from W-6; lockers become a real
slot inventory (store/retrieve objects on shelves, per the changelog).

### W-14. SPIRIT meter + adrenaline + breakdown (DLNHHGFNIIG.cs + Manual "Losing Control") — CORE, WIRE
**v1:** nothing. No spirit meter anywhere in the brick.
**The decompile + Manual:** the yellow SPIRIT meter ("Health Base/Health
Meter", "Spirit Base/Spirit Meter", "Changing meter"). The Manual: spirit is
carried into each match as a psychological advantage/disadvantage; good
spirits trigger an "adrenaline rush" (powers temporarily enhanced on every
level); low spirit risks a nervous breakdown — "where you literally 'lose
control' of yourself and become irrationally violent", falling out with
anyone around, embarrassing or hurting yourself. Spirit rises from taunting
with objects/scenery, interacting with friends, good news; bullies gain
spirit from hurting others (but damage taken wipes it out). (The engine's
in-match spirit is `momentum` — "the SIGNATURE half of the spirit meter",
threshold 50 — and `adrenaline`/`poise` in `applyDamage`.)
**v1.1.0:** `spirit()` — a persisted 0–100 roam spirit meter; `spiritGain/
spiritLoss` events (taunts, friends, good news, wins, injuries, betrayals,
bullying); `adrenalineRush` state (spirit ≥ 80: powers enhanced — wired as a
momentum/poise boost at match start via the `startFight` wrap, §W-26);
`breakdown` risk (spirit ≤ 15: warning, then a breakdown event — forced
brawl + relationship damage + feed line, per the Manual); the panel shows
the spirit meter next to the daemon gauge. The match-start wrap feeds roam
spirit into starting momentum (high spirit = psychological advantage).

### W-15. Sleep system — WE rules (Manual "Going Home" + LIFE.sleep) — CORE, WIRE
**v1:** nothing (LIFE.sleep exists in the engine; the brick never calls it).
**The Manual:** wake at 8am; sleep by midnight or lose health-restore hours;
max restore relative to stamina; sleep anywhere (tap the health meter / both
shoulder triggers) but sleeping rough is much less effective than a bed;
time passes quicker while asleep; hard to sleep full of energy during the
day; sleep at night → fade to black → next day's news; don't sleep by 5am →
nature takes its course (forced sleep). LIFE.sleep(hours, surfaceKey) already
implements quality-scaled restore (surface quality q: bed vs floor) + HP
restore (5%/hour×q).
**v1.1.0:** `sleepWE(hours, surfaceKey)` — the WE rules layered on
`LIFE.sleep`: midnight cutoff (sleeping after midnight cuts restore hours),
5am forced sleep (a roam poller forces sleep at 5am), stamina-scaled restore
cap (max restore ∝ stamina), day-energy check (hard to sleep while full of
energy), and the "next day's news" beat on waking (feeds `weeklyNews()`).
Chairs count as sleep surfaces (changelog: "sleep in any chair").

### W-16. Roam clock — curtain window (Manual "Roaming Empire") — CORE, WIRE
**v1:** nothing (the brick never reads the clock for show timing).
**The Manual:** the clock is AMBER while a show is in progress (not your
match yet — you may interfere, and face the consequences); GREEN when you're
expected through the curtain for your segment; missing the window damages
reputation, relationships, and earnings (unless on guaranteed money — i.e.
Downside Guarantee, clause 4). LIFE.clock() exposes {day, min, time, part,
label}; LIFE.nextAppointment() exists.
**v1.1.0:** `curtainWindow()` — reads LIFE.clock() + nextAppointment and
reports the window state (amber/green/missed/none) with the segment time;
`missedCurtain()` applies the consequences (reputation/relationship/earnings
hit, waived with Downside Guarantee); the panel shows the window state.
(Show scheduling itself is the universe/calendar's job; the brick wires the
window rules and consequences.)

### W-17. Roam money rules (Manual "Show Me The Money") — SYSTEM, WIRE
**v1:** plane $100 + house rent only.
**The Manual:** expenses hit the wallet directly in roam — anything consumed
or taken from a store is auto-charged; some doors cost money (hotels,
trains); gyms/bars may refuse entry without good credit; characters cost or
offer money; cash on the floor can be pocketed. LIFE has spend/earn/money/
buy/isOpen; the Finances section adds weekly expenses relative to bank
balance/worth, and pay only if you compete (and win!) unless the contract
says otherwise.
**v1.1.0:** `roamMoney` — door costs (hotel/train), credit-gated entry
(gym/bar refuse without good credit), auto-charge on consume/take (via
LIFE.buy/LIFE.eat hooks where they exist), `pocketCash()` (cash on the
floor), and the weekly finance rule (expenses ∝ worth; pay requires
compete+win unless Downside Guarantee) as `weeklyFinances()` feeding the
contract pay rules (§W-3).

### W-18. Attitude system (Manual + Character.cs) — SYSTEM, WIRE
**v1:** nothing (rivalry heat exists in the universe; attitude doesn't).
**The Manual:** ATTITUDE is how agreeable/disagreeable someone has been;
bad attitude → more likely to betray or cause trouble; the player's attitude
improves by agreeing to suggestions and doing the right thing; bothering
someone lowers attitude a little. Meetings: agreeing improves Attitude +
relationships; disagreeing doesn't.
**v1.1.0:** `attitude(name)` — a persisted per-person attitude score
(player + NPCs, seeded from universe data); `agree()`/`refuse()` in meetings
and dialogue move it; `bother(name)` (repeated approaches) lowers it;
attitude feeds betrayal risk in the rivalry model (documented hook for the
universe lane) and the excuse gauntlet (§W-8).

### W-19. Career events taxonomy (Progress.cs, 3,129 lines) — SYSTEM, WIRE
**v1:** nothing beyond the universe's week/card.
**The decompile:** career events — Charity Event, Conference, Court Case,
Court in session, Funeral, Funeral starting, Memorial, Movie Shoot,
Pay-Per-View, Public Show, TV Spot, TV Taping, Inter-Promotional Contest,
Missed call time!, Missed funeral!, Inheriting trophies, Decoded past
gimmick, Test Water, "Risking match between ", "Show starting...",
"Show finished", "Enter the curtain...", "Organizing funeral", "No Show",
"Injured". The Manual adds: each week you're assigned a match you must win
to raise profile; retirement → Hall of Fame with criteria (longevity,
wealth, win rates, physical prowess).
**v1.1.0:** `careerEvents()` — the event taxonomy with triggers and effects;
`weeklyMatch()` — the assigned-match rule (win to raise profile); the
retirement/Hall of Fame criteria as `hallOfFame()` (longevity/wealth/win
rate/physical scores from universe data). (Court/meetings themselves live in
BANNON_LEGACY — the brick wires the EVENT layer, not the court sim.)

### W-20. Database rankings (Scene_Database.cs, 545 lines) — DATA, WIRE
**v1:** nothing.
**The decompile:** the Database screen ranks — Best Overall Wrestlers,
Highest Paid Wrestlers, Longest Careers, Most Agile Wrestlers, Most
Committed Wrestlers, Most Decorated Careers, Most Popular Brands, Most
Popular Wrestlers, Most Reliable Wrestlers, Most Skillful Wrestlers, Most
Sociable Careers, Most Successful Careers, Most Talented Careers, Oldest
Wrestlers, Strongest Wrestlers, Toughest Wrestlers, Wealthiest Careers,
Youngest Wrestlers, plus Booking History and Title History.
**v1.1.0:** `rankings()` — computes every ranking from live universe data
(via `BANNON_UNIVERSE.get()` + `rating()`/`worth()`), wired as the Database
screen (§W-4).

### W-21. Match types + match setup (Scene_Match_Setup.cs + FFCEGMEAIBP.cs) — DATA, WIRE
**v1:** nothing (PR #140 wired the match ENGINE; the match TYPE catalog for
God Within roam challenges wasn't wired).
**The decompile:** match types — Barbed Wire, Best Of Three, Bull Rope, Dog
Collar, Elimination, Exploding Barbed Wire, Exposed Metal, Exposed Wood,
Fast Count, First Fall Wins, Gauntlet, Battle Royal, Buried Alive, Cage
Fight, Catch As Catch Can, Championship, Christmas Chaos, "Most Falls Wins"
+ Intervals + Sudden Death (v1.8.0 Clockwork Carnage: +5 min after the last
entrant, then Sudden Death), "Crown New ", "Defend Titles", "A mystery
opponent will enter the match every minute", "A new opponent will enter the
match every minute", "Blackout", "Balance", "Bottom Line", "CCTV Footage",
"Commentary", "Confrontation". (The Clockwork Carnage rules fix itself
belongs to PR #140's match-rules lane — flagged there, not re-implemented
here.)
**v1.1.0:** `matchTypes()` — the catalog with rules summaries; roam
challenges (§W-8 dialogue / brawls) can name a match type. The Clockwork
Carnage intervals rule is recorded as a PR #140 follow-up in this audit.

### W-22. Options model (Scene_Options.cs + NAEEIFNFBBO.cs) — DATA, WIRE
**v1:** nothing.
**The decompile:** options — era ("Applying new era"), "Drafted New Rosters"
(Draft universe option, Mar 2025), "Severed Limbs", "Body Scars", "Facial
Scars", "Exaggerated", "Extended" (FX), "Updated Movesets", "Backup Rosters"
("Backed Up"/"No Backup"/"Restore Backup"), difficulty names (Moderate, Very
Hard, Extremely Hard — the last added May 2025), the raise-difficulty
challenge ("Continued success at a lower difficulty in career mode may
challenge you to raise it"; saying no costs −1%, Jul 2025; only below Very
Hard), "Game Journalist".
**v1.1.0:** `options()` — the WE options catalog with current values where
Bannon has equivalents; `difficulty()` + the raise-challenge rule
(`challengeDifficulty()` — offered after sustained success below Very Hard;
refusing costs −1% popularity).

### W-23. Federations / weight classes / title types (Roster.cs, 651 lines) — DATA, WIRE
**v1:** nothing (BANNON_PROMOTIONS has 16 promotions; the WE fed list was
never mapped).
**The decompile:** feds — All American Wrestling, Federation Online, Group
Project, Hollywood, Legends, Maple Leaf Grappling, Post Graduate, Rising Sun
Puroresu, Strong Style Wrestling, Super Junior, Super Lucha Libre, Under
Graduate, Weekend Warriors, Wrestling Revolution, Wrestling School; weight
classes — Cruiserweight, Featherweight, Heavyweight, Lightweight,
Middleweight; title types — Intercontinental, International, Tag Team,
Television, United States, Universal, Women's.
**v1.1.0:** `federations()` / `weightClasses()` / `titleTypes()` — the
tables, cross-referenced against `BANNON_PROMOTIONS` where names overlap.

### W-24. Card structure (Card.cs, 425 lines + Scene_Card.cs) — DATA, WIRE
**v1:** nothing (the universe has cards; the WE card STRUCTURE wasn't wired).
**The decompile:** card slots — Main Event, Semi Main, Mid Card, Under Card;
rounds — "Boss Round", "Open Round"; "No Show"; "Booking interpromotional
card vs fed"; training segments — Footwork, Grappling, Showmanship, Sparring,
Striking, Weapons; "Broadcasting ", "Card x10", "Card x6", "Training
Schedule:".
**v1.1.0:** `cardStructure()` — slots/rounds/segment types; `bookCard()`
validates a card against the structure (main event present, no double-booked
No Shows) via universe data.

### W-25. Audio cues (CHLPMKEGJBJ.cs, 1,176 lines) — SYSTEM, WIRE (bounded)
**v1:** nothing.
**The decompile:** the audio cue model — Applause, Applause02/03, Cheer02/03,
Groan02/03, Laughter02/03, Murmur02/03, Crowd Noise, Atmosphere,
Atmosphere3D, Excitement02/03, Countdown, Explosion, Extinguish, CarDoor01,
Chainsaw, Handcuffed, Ignition, "Music Channel", "Loading sound files",
"Decrease"/"Increase" (volume). The engine has `BANNON_FX` (pyro/smoke/
ceremony window) but no general SFX API was found in the read of
`BANNON_v150.html` — playback is engine-side.
**v1.1.0 (bounded):** `sfx(event)` — the cue table (which WE sound fires on
which game event: win/loss, pin, betrayal, car door, chainsaw, explosion,
countdown, crowd reactions) + the call into `BANNON_FX` where a matching
effect exists (pyro/smoke) + a feed line otherwise. Full audio playback
needs the audio lane; the audit says so plainly.

### W-26. Particles + hazards + treatment (ALIGLHEIAGO.cs + MEHJAJJNHLL.cs + JMEDFLEMDAD.cs) — SYSTEM, WIRE
**v1:** nothing.
**The decompile:** particles — Cloud, Explosion0, Firework0, Hole, Puddle0,
Shards, Spurt0, Thumbtacks, Chain_x5, Rope_x5 ("Expanding array to ",
"Replacing existing chain at slot "); hazards — "hitting tacks with limb",
"Explosion pain", "Creating stain", "Pissing on P", "Treating "; medical —
Medical Kit + Syringe restore health/spirit more quickly (changelog Dec
2024); "Falling on furniture shakes it properly", "Falling in water produces
more splashes" (v1.8.0).
**v1.1.0:** `fx(name, x, z)` — the particle catalog + spawn through
`BANNON_FX` where available (pyro/smoke map to Explosion/Firework/Cloud);
`hazards()` — the hazard table (thumbtacks, fire, explosion, stain) with
damage/effects; `treat(target, item)` — Medical Kit/Syringe healing
(health+spirit restore). Hazard DAMAGE hooks into the combat lane's hit path
— documented as a handoff (§6), not half-patched here.

### W-27. Save bootstrap — migration + backup (GLPGLJAJJOP.cs + SaveData.cs) — SYSTEM, WIRE (bounded)
**v1:** a v1 save with no migration path and no backup.
**The decompile:** "Booted with no version data", "Generating default
exhibition", "Restoring user data from ", "Saving user data to ", "Upgrading
version from v", "Resetting stock from v", "Restoring stock from v", "Saving
rosters with backup", "Loading rosters with backup", "No backup data!",
"Restoring calibration for '", "Restoring star wrestler as ".
**v1.1.0 (bounded):** the WE bootstrap model for the godwithin save only —
`save()` writes a backup key; `load()` falls back to the backup when the
primary is corrupt/missing; `migrate()` upgrades v1→v2 state (preserving
every v1 field); "Generating default" for first boot. The cross-mode
Bethesda save system is the SAVES stream's work (Stream 3) — this brick does
NOT build it; the boundary is documented in §5.

### W-28. v1.8.0 new moves addendum (MBLIOKEDHHB.cs) — DATA, WIRE
**v1:** nothing. **PR #140's `moves.json` (checked 2026-11-20):** HAS the
Nov 2024 additions (Alabama Drop/Slam, Block Buster, Burning/Electric/Tiger
Wheelbarrow, Dead Head, Head Snap) but is MISSING the v1.8.0 moves.
**The decompile:** 369 Ripcord (rear), 370 Taste Of Danger (rear — Chris
Denker's), 442 Devil's Horn (head/ground — also at the end of a Reverse
Plancha / Hurricanrana), 669 Short Arm (front special), 670 Taste Of Danger
(front special), 671 Short Arm Clothesline (front special). Changelog: "To
end with a specific move, set it as your front special with a special
ripcord from the rear."
**v1.1.0:** `we-v180-moves.json` — the 6-move addendum with IDs, positions,
and the ripcord/front-special rule; `registerMoves()` adds them to the move
DB when the engine exposes it (else the data file is the record for the
PR #140 lane).

### W-29. Actor slots + interference (NJBJIIIACEP.cs, 1,008 lines) — SYSTEM, WIRE
**v1:** spawns fighters directly; no slot model, no interference rules.
**The decompile:** "Found inactive slot at P", "No room to add new player!",
"Adding intruder", "Interfering with interest in ", "Interfering with no
agenda", "Switching to help weaker opponent ", "Limiting surprises to ",
"Hosting fed identified as ", "Reloading P".
**v1.1.0:** `actorSlots()` — the slot model (max concurrent actors, inactive
slots, "no room" rule); `interference()` — who interferes and why (interest
in the match / no agenda / helping the weaker opponent), wired into gauntlet
waves and roam brawls.

### W-30. Pay phone + vehicle parking (Stock.cs, 418 lines) — DATA, WIRE
**v1:** office phone only; no pay phone, no parking.
**The decompile:** "Pay Phone", "Parking vehicle", "Weapon ", "Counting ".
The pay phone is a world object (GIMNNPMAKNJ: "PayPhone") — call a promoter
about work from the street.
**v1.1.0:** `payPhone()` — call-a-promoter from any PayPhone prop (Street /
Backstage / Airport); `parkVehicle()` — the parking rule (Stock model).
Folds into W-7/W-6.

### W-31. Guide pages (MCDCDEBALPI.cs, 404 lines) — DATA, WIRE
**v1:** nothing.
**The decompile:** Guide01–12, "Loading sprites", "Taking photo",
ContractPage, "Reconstructing controller icon ", "Virtual Buttons",
"Virtual Stick", sprite bundles (Calendar, Controls, Feds, Titles, Labels,
Menus).
**v1.1.0:** `guide(page)` — the 12 guide pages as help text (roam, combat,
contracts, training, health, spirit, money, calendar, database, camera,
gauntlet, devil), surfaced in the panel. ("Taking photo" is §W-5.)

### W-32. Body-part catalog (PFKAPGFJKHH.cs, 915 lines) — DATA, WIRE
**v1:** nothing (Bannon has its own CAW; the WE part catalog was never mapped).
**The decompile:** Faces, Hair, Hands, Legs/Footwear, Necks, Scars, "Big Jaw",
"Big Nose", "Head Shape ", "Feminine", "Squashed", "Updating limb ",
materials (Black/Blank/Cutout Template/Fade Cutout Template/Fade
Template/Solid Template/Transparent Template), crowd types (DistantCrowd,
ExtendedCrowd), "World/Belts", "World/Crowds", "World/Ropes", "Particles/
Shadow", "Particles/Smashed Glass", "Particles/Smashed Window".
**v1.1.0:** `bodyParts()` — the catalog as data (for the CAW lane to map
onto Bannon's creator); crowd types recorded for the crowd lane. No editor
built here — the CAW lane owns character creation.

### W-33. Costume-change rules (Costume.cs, 1,449 lines) — DATA, WIRE
**v1:** nothing.
**The decompile:** "Changing texture ", real-time costume changes (Feb 2025:
"optional to change into ring gear before or during your entrance!"),
"Remove..." taunts that change costume in real-time (May 2025), "Charged for
changes to flesh / shape / texture" (Character.cs — body-mod costs).
**v1.1.0:** `costumeRules()` — the change rules + body-mod cost table;
costume-change taunts (§W-11) reference it. (The creator itself is the CAW
lane's.)

---

## 3. Devil Within gaps — what v1 missed

### D-1. Jin / Devil Jin move lists are DATA only — SYSTEM, WIRE (bounded)
**v1:** the full move lists (19 Jin + 21 Devil Jin rows with damage) sit in
`devilwithin.json`; the brick never uses them. No Demon's Paw, no Electric
Wind Godfist, no Hellfire Blast, no Infernal Destruction, no double jump, no
couch dash, no sidesteps, no rolls, no lock-on in play.
**The content doc (§3):** Jin's moves with measured damage (PP/PPP/PPPP/PPPPP
2/4/6/10; KK/KKK/KKKK 4/7/13; Demon's Paw 6; Spinning Flare Kick 7; Electric
Wind Godfist 7; L.L.R.K. 5+7; Thunder God Fist 8+3; Double Lift Kick 7; Kazama
Fury 15; Hopping Roundhouse 8; throws 3/5); Devil Jin's (1.5× + lasers:
Hellfire Blast 10, Roundhouse Hellfire Blast 5–10 by distance, Infernal
Destruction 10–17 by distance, Roundhouse to Triple Spin Kick 14, Rising
Uppercut 10, Demon's Hoof 10); movement extras (double jump, couch dash,
sidesteps, evade back, rolling while locked on, back flip, quick recovery,
mid-air jump); other damage (wall hit 1, launched-mob bowling 0–2, falling
off cliffs = instant death, downed-mob attacks).
**v1.1.0 (bounded):** `dwMoves(form)` — the full lookup (name → command,
damage, form); `hellfireBlast()` — the gauge-spending special (drains the
gauge faster, per the doc; damage 10 × HP_SCALE in the gauntlet);
`infernalDestruction()` (distance-scaled 10–17); the movement extras as roam
abilities where the engine supports them (double jump / roll / quick
recovery wired as flags + feed; full animation execution is the roam-combat
lane's — §5). Mob damage in the gauntlet uses DW move damage × HP_SCALE when
the player uses a DW move.

### D-2. Stage unlocks + clear-game rewards — SYSTEM, WIRE
**v1:** linear unlock (clear N → N+1); `playthroughs++` on stage-5 clear; no
rewards, no Stage Select, no permanent-Devil-Jin.
**The content doc (§§6–7):** clearing the game unlocks — play as Devil Jin,
Cathedral / Final Stage / Final Stage 2, 1,000,000 gold, Stage Select.
Clearing on Medium unlocks the permanent-Devil-Jin trick (hold L2+Select+R3
on New Game/Stage Select: Devil Jin with NO health/gauge drain, 1.5× damage,
but must fill the gauge for Hellfire Blast, NO 2× Force, can't revert).
**v1.1.0:** `clearRewards()` — full-clear rewards mapped to Bannon (Stage
Select = any-stage select; 1,000,000 gold → LIFE gold; Cathedral/Final
Stage/Final Stage 2 → arena unlocks recorded in the save; Devil Jin in roam
= daemon form available outside the gauntlet); `permanentDevil` mode
(unlocked by a Medium clear; the exact DW trade-offs: no drain, 1.5×, no 2×
Force, no revert).

### D-3. Evil Symbol EXCHANGE — SYSTEM, WIRE
**v1:** collects symbols; never exchanges them for anything.
**The content doc (§7):** each of the 40 symbols exchanges for one expensive
Tekken 5 customization item after beating a stage (the full 40-row table —
character/item/costume/location — is in `devilwithin.json`).
**v1.1.0:** `exchangeSymbol(id)` — exchanges a found symbol for its reward
(recorded as a Bannon customization unlock in the save: the item name +
character + costume slot; the CAW lane consumes the unlock list). The panel
shows found symbols with their exchange state.

### D-4. Objects / puzzles — CORE, WIRE
**v1:** none. The gauntlet is pure combat waves in an empty env.
**The content doc (§4):** Access control (breakable; unlocks doors; appears
after clearing a room's mobs; stepping-stone); High-level access control
(heavily locked doors); Cracks (breakable walls/floors; hide items/passages);
Crate / Crate tower (contains blue/red energy or nothing; stepping-stones);
Door (punch/kick to open; mini-map colours: yellow locked, red heavily
locked, blue leads to another area); Energy (blue = Force, red = health;
hidden ones disappear after a while; placed ones stay forever); Floor switch
(place objects on them); Hover cart (unbreakable; push by punching/kicking;
puzzle + platform + weapon — push it into mobs; respawns); Pendulum (attack
to swing; combos = more momentum; transport + hammer vs mobs; can hit you);
Stone tile (collapsible platform; reappears).
**v1.1.0:** `dwObjects()` — the catalog; the gauntlet spawns objects per
sub-area (crates with energy, doors between sub-areas, access control after
clearing mobs, floor switches + hover carts in puzzle sub-areas, pendulums
and stone tiles in ruins stages); `dwInteract(objectId)` — break/open/push/
stand interactions with effects (energy pickup, door unlock, switch press,
cart push damage). Objects are placed as Bannon-side markers (positions +
types) — the geometry is the stage-env's until the ISO lands (§D-10).

### D-5. Save rooms / checkpoints / retry — SYSTEM, WIRE
**v1:** retries counted but no retry flow; no checkpoints; no save room.
**The content doc (§4):** each stage is 4 sub-areas + boss room + SAVE room
(rooms 1–4, 5 boss, 6 save); save rooms (walk to the circle device —
disabled in Stage Select); save after beating a stage; checkpoints per room
(retry restarts at the checkpoint room); quit → Continue disabled but
progress intact (use Load Data).
**v1.1.0:** `checkpoint()` — per-sub-area checkpoints (the gauntlet records
the last cleared sub-area); `retryStage()` — restarts the current stage at
the checkpoint with retries+1 (rank drops one per retry, per the existing
rule); `saveRoom()` — the room-6 interaction (saves the gauntlet run into
the godwithin save); the quit/Continue rule documented in the save model.

### D-6. Boss profiles + two-phase stage 5 + Soul Sphere components — CORE, WIRE
**v1:** bosses are generic Fighter bodies with scaled HP; stage 5 spawns ONE
body named "Ogre then True Ogre"; stage 4 spawns a mob wave.
**The content doc (§§4–5):** boss1 Modified Gun Jack (`kmb1`: machine gun,
shotgun, jump shot; body size 300); boss2 Clone-Heihachi (Heihachi/Kazuya
movesets; variants A–D; body sizes 400, D 500); boss3 Ogre (soundset
`c_03_ogre`; body size 400); boss5 True Ogre (`METAMO` = transformation;
body size 400; lv2 AI MISSING from the disc — only lv1 shipped); Soul Sphere
(arena boss: core, crystals, satellites, barrier + monster waves — this is
why there is no boss4); stage 5 is TWO fights (Ogre, then True Ogre after
the METAMO). Camera distance/height scale with body size (Jin 100).
**v1.1.0:** `bossProfile(bossId)` — full profiles (attacks, variants, body
size, camera scale); stage 5 becomes a TWO-PHASE fight (Ogre at full HP →
METAMO transform at the HP threshold → True Ogre with fresh HP and the
transform pushback); the Soul Sphere becomes components (core + crystals +
satellites + barrier as destructible objects + waves — destroying the
crystals drops the barrier, then the core is hittable). Boss HP: the FAQ
does not publish boss HP — v1.1.0 keeps the documented Bannon default
((120+40n)×HP_SCALE) and says so.

### D-7. Mob AI variants — SYSTEM, WIRE
**v1:** mobs spawn with random names + a level; no variant behavior.
**The content doc (§5):** enemy types `tk_*`/`mon_*` in variants
standard1/2, speed1, tricky1, power1/2, each in levels lv1–lv4; level
variants share a model but draw with a texture-group offset; enemies use the
SAME input path as the player (AI writes into the input buffer); per-figure
AI record (bit 4 = AI halted); AI scripts `bhb_ai_*`; teams at figure
+0x300A (v1 has `_dwTeam`).
**v1.1.0:** `mobVariant()` — the variant table (standard/speed/tricky/power
with speed/damage/HP modifiers); spawns pick a variant per mob (weighted by
stage); the level-appearance offsets recorded in the model seam (§D-10);
the shared-input-path + AI-halt facts documented for the combat lane.

### D-8. Loot — life items + energy drops — SYSTEM, WIRE
**v1:** LIFE gold = fp/10 on kill. No life items, no energy.
**The content doc (§5):** loot on kill — gold + life items (0x873 gold,
0x876/0x877 life S/M; 0x878 life L exists but is never chosen as loot and
never placed — effectively unused); gold scales with enemy level; energy —
blue = Force, red = health; hidden energy disappears after a while, placed
energy stays forever.
**v1.1.0:** `lootDrop(mob)` — gold scaled by level + life S/M drop chance +
energy drops (blue Force / red health) with the hidden/placed expiry rule;
`collectEnergy(kind)` applies the pickup.

### D-9. Rank aspects — improved thresholds + difficulty scaling — SYSTEM, WIRE
**v1:** tunable thresholds (doc Limit #3 — honest); difficulty affects only
the rank multiplier, not the fight.
**The content doc (§6):** 7 aspects (clear time, Force, combo max, K.O.
rate, total damage, boss battle, retry); per-stage S standards exist but the
FAQ doesn't publish them; guidance — "S time + 100% KO is possible",
"Hellfire Blast spam on stage 1/2/3/5 bosses builds cheap combos", "kill in
Devil form for 2x Force", "S needs a deathless clear". Difficulties:
Easy/Medium/Hard/Very Hard (stage select level 0–3 in the debug menus).
**v1.1.0:** thresholds retuned from the FAQ guidance (documented as Bannon
defaults, NOT real DW numbers — the FAQ doesn't publish them); difficulty
now scales the fight (mob HP/damage: Easy 0.75×, Medium 1×, Hard 1.25×, Very
Hard 1.5× — Bannon defaults, documented as such).

### D-10. Model swap seam — SYSTEM, WIRE
**v1:** `_lookKey` + a stand-in note. No registry, no override API, no
pipeline doc in the brick.
**The content doc (§§5, 9):** models are NUDP in BDPK packages in TK5DATA2
(244 MB, unencrypted, uncompressed); model names like `chr_mon_standard1_lv1`
(GIDX 0x8B4–0x8BB, group offsets −32/+32/+64/+96 by level); 60 char profiles
in `char_prof.bin` (Jin 0, Devil Jin 7, boss2 variants 1–4, boss1 56, boss3
58, boss5 59); the pipeline is the recomp's `dw_extract.py` + Tekken5_Tools
`nudp2obj.py`; `gym_*` motion files have NO public converter yet.
**v1.1.0:** `DW_MODEL_SEAM` — a registry mapping every mob/boss ID to its
model slot (internal ID, NUDP name pattern, char-profile index, level
texture offsets); `modelFor(id)` / `setModelOverride(id, modelRef)` — the
override API the ISO lane calls when real models land; the seam is the ONLY
place model identity lives (spawn reads through it). The ISO gate stands
(§5).

### D-11. Story interludes — SYSTEM, WIRE
**v1:** story text sits in `devilwithin.json`; never shown.
**The content doc (§8):** story is told in text interludes (typewriter
display over the Mishima crest) — prologue, one after each boss, ending,
credits. The doc has the prologue + interludes 1–2 + ending beats.
**v1.1.0:** `story(beat)` — shows the beat (prologue on stage-1 start,
interlude after each boss, ending after stage 5) through the panel/feed in
typewriter-style chunks. (The crest image is a Tekken asset — not reproduced;
the brick shows text only.)

### D-12. Controls mapping — DATA, WIRE
**v1:** controls sit in `devilwithin.json`; no Bannon mapping.
**The content doc (§2):** Square punch, X kick, Triangle guard, Circle jump
(×2 double jump), L1 special modifier, R1 lock-on, L2/R2 change lock-on
target, R3 reset camera, Select 2D map, Start pause; movement extras (§D-1).
**v1.1.0:** `dwControls()` — the DW scheme mapped to Bannon's inputs
(punch/kick/guard/jump/special/lock-on/camera/map) + lock-on target cycling
(`cycleLockOn()`) where the engine exposes targeting. (Input remapping
itself is the controls lane's.)

### D-13. StarBlade secret — DATA, WIRE
**v1:** not wired (noted in `devilwithin.json` unlockables only).
**The content doc (§4):** StarBlade is hidden in Stage 4-2, room 1 —
breakable wall under a high ledge (blast it as Devil Jin with L1+Square),
jump the tiles, collect the ship, then beat Stage 4. The recomp confirms the
item object `obj_obj_item_starblade_p00_d00` in `blu_A_002.pak`.
**v1.1.0:** the StarBlade secret as a gauntlet secret object (breakable wall
+ Devil-form blast requirement + tile jump + collectible) + `starblade()`
state; collecting it records the Arcade History unlock in the save.

### D-14. The 1.5× daemon damage flag — FIX, WIRE (clean patch found)
**v1:** sets `window.BANNON_DAEMON_DMG_MULT` (1.5/1) but nothing reads it
(doc Limit #2 — "the combat lane needs to read it in the strike path").
**Engine fact found in this audit:** `applyDamage(opp, dmg, attacker, move,
forceDown)` (`BANNON_v150.html:11289`) already applies
`attacker.powerMultiplier` (`if (attacker && attacker.powerMultiplier) dmg
*= attacker.powerMultiplier;`), and the Fighter constructor sets
`this.powerMultiplier = profile.powerMultiplier || 1.0` (line 3034).
**v1.1.0:** the patch touches NO combat code — on transform, the brick saves
the player's base `powerMultiplier` and sets it to base × 1.5; on revert it
restores the base. `startFight()` rebuilds fighters (line 15964: `fighters =
[]`), so the brick wraps `startFight` (additive, v1 pattern) to re-assert
the multiplier + the spirit→momentum feed (§W-14) after every rebuild, and
the 1s drain tick re-asserts it while transformed. The
`window.BANNON_DAEMON_DMG_MULT` flag is kept as the public signal. No
combat-lane collision: no combat file is edited.

---

## 4. Explicitly OUT of scope for this stream (with owner)

| Item | Why out | Owner |
|---|---|---|
| In-ring engine (DFOGOCNBECG, 93,060 lines) + match rules (FFCEGMEAIBP) | Already wired | PR #140 |
| CPU logic + Atlas | Already wired | PR #119 |
| UE wiring | Already wired | PR #120 |
| Clockwork Carnage intervals fix | Match-rules code, PR #140's domain | PR #140 follow-up (flagged in W-21) |
| Full 35,625-line dialogue engine port | Multi-PR program; Bannon ships dialogue + story + meetings | Bounded wiring in W-8; full port is a future program |
| Island fold-in (127 worlds / 21 quests) | Separate stream | Stream 1 (island) |
| Roster select (whole roster + 200 CAW slots) | Separate stream | Stream 2 (roster-select) |
| Bethesda/Skyrim save system | Separate stream | Stream 3 (saves) |
| Free-roam combat execution (moves animated, hit reactions, roam fighting) | Separate stream | Stream 5 (roam-combat) |
| DW move ANIMATION execution | Needs roam-combat + the ISO's `gym_*` motions (no public converter) | Stream 5 + ISO lane |
| UI theme editor (AKFIIKOMPLL) | Themes lane owns UI themes | PR #181 follow-up |
| Input mapping/devices (BJMGCKGNCHO, HKJOAJOKOIJ) | Platform input | Controls lane |
| Virtual keyboard (MOIHOCAMOOE) | Platform UI; phones have native keyboards | — |
| Obfuscator stubs + infra (BBADEALDKKD, CMLLPNGKCKH, CNJIOCEAADC, CPKPEEICEBJ, JACFHHDBILF, OHMEJGDNGCO, JJDJHFJLEOJ, JLHLCHCABPO, LPCGIBCKCLO, LPDBINKMCPP) | No game logic; JACFHHDBILF/OHMEJGDNGCO hold Unity Purchasing key material — do not reproduce | — |
| Clock/FlowingWater/RunningWater/Outline3D/Security/Store/SteamManager | Infra/platform stubs (Clock 26 lines, Store 5 lines, Security 17 lines, SteamManager is Steam-only) | — |
| Character creation editor (PFKAPGFJKHH as an editor) | CAW lane owns the creator | CAW lane (catalog in W-32) |
| Audio playback (beyond cue table) | No general SFX API in the engine | Audio lane (cues in W-25) |

---

## 5. Boundaries with the sibling God Within streams

- **Saves (Stream 3):** this brick keeps the WE save-bootstrap model
  (migration + backup) for the `bannon_godwithin_v1` key ONLY. The
  Bethesda-style per-person save system is Stream 3's; this brick's save
  shape is documented for them to consume (`docs/GOD_WITHIN_WE_DEVILWITHIN.md`
  §Persistence).
- **Roam-combat (Stream 5):** this brick wires DW move DATA + damage numbers
  + gauge-spending specials + the team rule + the 1.5× multiplier (via the
  fighter field, §D-14). Move animation, hit reactions, and roam-fight
  execution are Stream 5's. Hazard damage hooks (§W-26) are handed to them
  as a documented interface, not half-patched here.
- **Roster-select (Stream 2):** this brick does not touch character
  selection. The gauntlet's "who you play as" reads the current roster
  selection where the engine exposes it.
- **Island (Stream 1):** the Island fold-in is separate; this brick's hub
  path and the Island's hub will both feed God Within's roam — the parent
  coordinator owns the merge order.

## 6. What's still blocked (for the parent)

1. **Tekken 5 USA (SLUS-21059) ISO — the one flag for Mars (unchanged from
   v1).** Real Devil Within models/motions need it. The model seam (§D-10)
   is ready; the pipeline (recomp `dw_extract.py` + Tekken5_Tools
   `nudp2obj.py`) is in hand; `gym_*` motion conversion has no public tool
   yet (build-lane work when the ISO lands). Until then: Bannon-body
   stand-ins with DW names/stats/colours, stages as Bannon envs.
2. **Live-game verification is still owed.** v1.1.0 is verified headless
   (harness extended); the panel, follow-cam, photo mode, and gauntlet play
   need a live browser play-through once the game boots cleanly.
3. **Rank aspect S-standards are Bannon defaults, not real DW numbers**
   (the FAQ doesn't publish per-stage S standards). Same honesty as v1.
4. **WE v1.8.0 zone ROLES in the world builder** (JUNCTION/SUBURBS/
   TRAILER_PARK/HOUSE as LIFE places) still need the world-builder lane —
   v1.1.0 maps every location to the nearest LIFE role and documents the
   fallback; it cannot add LIFE places (LIFE exposes no place-registration
   API).
