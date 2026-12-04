# OTTR Combat Inventory — Books 5–7 (line-by-line, from scratch)

**Scope:** Books 5, 6, 7 only. Sources read in full / line-by-line with keyword
sweeps and full-text verification of every combat passage.

**Source files** (short cites used below):
- B5a = `Off_The_Top_Rope_Book_5__Level_99.txt` (1,912 lines)
- B5b = `Off_The_Top_Rope_Book_5__Level_99__1_.txt` (8,421 lines)
- B5x = `Off_The_Top_Rope_Book_5__Level_99_Pt__2.txt` (5,783 lines)
- B6a = `Off_The_Top_Rope_Book_6__Kayfabe_Is_Real___Hollywood__Heaven__and_Hell.txt` (1,037 lines)
- B6b = `..._pt_2.txt` (3,083 lines)
- B7 = `Off_The_Top_Rope_Book_7__The_God_Within__Act_3_5___New_Game_Plus_.txt` (259 lines)
- Cast file used as name reference only, not a combat source.

**Dedupe rule:** the three Book 5 files are overlapping drafts, not sequential
parts — B5a == B5b lines 1–1,912 exactly; B5b then re-drafts Ch. 3–55; B5x is
Ch. 55–100. The same match retold in a second draft counts ONCE. A blueprint /
Next-Step preview of a match fought later in prose counts once (the prose
version). Blueprint-only / announced-not-fought matches are listed separately
and NOT counted as fought matches. GAP = the book does not say it; nothing is
invented. "Winner" lines were swept across all six files to catch every formal
finish; every chapter with no Winner/Match line was spot-checked.

**Categories:** (a) sanctioned match · (b) backstage brawl · (c) group fight /
faction war · (d) gauntlet · (e) Rumble / battle royal · (f) PPV / big-event
match · (g) sparring / training · (h) street / death / scaffold / crane fight ·
(i) non-match combat — ambush / attack / beatdown (listed separately, NOT
counted as a match).

**Playability:** A = playable-now (1v1, named, type known, no blocker) ·
B = buildable-as-chapter (multi-man / tag / gauntlet / Rumble / War Games —
sim-first) · C = not-yet (exact reason given). A 1v1 tournament / PPV bout
with a known event context and a stated winner is A even if no per-match
stipulation is stated; a standalone 1v1 with no stipulation at all is C.
A bout whose finish is a KO / retreat / unconsciousness (no pin counted) is
still A if 1v1, named, type known and the finish is decisive.

**Setting status** (from `~/workspace/bannon-*.md` records only; otherwise
UNKNOWN, never guessed): The Pit has `canon_the_pit.json` — IN HAND.
Sanctuary / Rebels, Heaven / Mainland, Battle of the Banyan / Banyan Ring —
NO arena, BUILD NEW (closest existing `nwc.json` / `hollywood.json`).
Dynasty Tower roof War Games — spec only, no JSON, BUILD NEW. Standard ring
matches need only the standard ring. All other brawl settings (White House
lawn / Oval Office, casino roof, strip club, desert, highway, sewer, boiler
room, warehouse, jungle, swamp, barroom, mud / Banyan roots, etc.) —
UNKNOWN in the records searched; backstage dressing props exist in 2K26
Props but no backstage arena JSON is confirmed.

**Chapter-number note (Book 5, B5x):** chapter numbers follow the nearest
preceding `📖 Chapter N` heading in the file. An earlier lane labelled the
Kliq match Ch. 61 and the Vane/Pablo match Ch. 62; the file headings put them
in Ch. 63 and Ch. 64. Line citations are unambiguous either way.

---

## BOOK 5 — LEVEL 99 — 89 fought matches (A 37, B 20, C 32)

### A — Playable-now (37)

| ID | Book/Ch | Match | File:line | Stipulation / type | Setting | Outcome |
|---|---|---|---|---|---|---|
| B5-A01 | 5 / Ch. 6 | Maime vs Zero Point | B5a:588-648 | Underground Rules (No Ref, count your own pins) | Sewer Pit | Maime wins pin 1-2-3 (Binah Driver + Shooting Star Headbutt) |
| B5-A02 | 5 / Ch. 8 | Maime vs Vandal (rematch) | B5a:911-978 | Level 99 Rematch, No items ("No items. Fox only", B5a:919) | VIP Lounge | Maime wins pin 1-2-3 (Shooting Star Headbutt) |
| B5-A03 | 5 / Ch. 13 | Maime vs Masato Iida | B5a:1581-1648 | Bushido Rules | JPCW Temple / Dojo | Maime wins pin 1-2-3 (Gevurah Driver); Iida confirms "He... won." |
| B5-A04 | 5 / Ch. 14 | Zero Point vs "Slick" Willy (Jobber/Technician) | B5b:1712-1738 | 10-Minute Time Limit; prize 5,000 Coin signing bonus | Sector 3 Warehouse (Monday Night NWC) | Zero Point wins pin (450 Splash) |
| B5-A05 | 5 / Ch. 14 | Chainmail vs Finxsse | B5b:1761-1790 | No DQ / Falls Count Anywhere in the Warehouse; winner gets EVP slot | Sector 3 Warehouse | Finxsse wins pin (Frog Splash); gets EVP contract briefcase |
| B5-A06 | 5 / Ch. 17 JUSTICE | Finxsse vs Chainmail | B5b:3768-3780 | Corporate Ladder / Hardcore, EVP slot | Steel Mill / Industrial Zone (JUSTICE PLE) | Finxsse wins. DISTINCT from A05: different stipulation, setting, chapter — not a retelling (prior "owner call" resolved by evidence) |
| B5-A07 | 5 / Ch. 17 JUSTICE | Stick-Up vs Masato Iida | B5b:3782-3794 | Grudge Match | Steel Mill (JUSTICE PLE) | Stick-Up wins |
| B5-A08 | 5 / Ch. 22 | Stan Combs vs The Luchador | B5b:4420-4459 | Executive Match | JPCW Castle (Dojo Invasion) | Combs wins pin 1-2-3 (The Audit / Gutwrench Powerbomb) |
| B5-A09 | 5 / Ch. 23 | Shinobi vs Solaris Justice | B5b:4672-4710 | Exhibition | God Tier / Archive | Shinobi wins pin (Final Patch 630 Senton) |
| B5-A10 | 5 / Ch. 25 | Finxsse vs Skywalker | B5b:4897-4928 | Parking Lot Brawl, EVP Defense | Parking lot (Monday Night NWC) | Finxsse wins. Setting: parking lot — UNKNOWN |
| B5-A11 | 5 / Ch. 25 | Zero Point vs Chainmail | B5b:4874-5002 | Get the Bag Ladder (briefcase of cash) | Monday Night NWC | Zero Point wins |
| B5-A12 | 5 / Ch. 26 | Minotaur vs Expressionist (Vincent/Jean) | B5b:5045-5097 | First Blood | Wednesday Night Slaughterhouse | Minotaur wins |
| B5-A13 | 5 / Ch. 26 | Grixf vs Finn Mac | B5b:5122-5134 | Flagellation Match | Wednesday Night Slaughterhouse | Finn Mac wins |
| B5-A14 | 5 / Ch. 26 | Stick-Up vs Yorkshire Grit | B5b:5154-5170 | Grave Match / Buried Alive | Wednesday Night Slaughterhouse | Stick-Up wins |
| B5-A15 | 5 / Ch. 27 | Hikaru Arashi vs Neon Ninja | B5b:5214-5227 | 15-Minute Time Limit, Pure Wrestling | Friday Night JPCW | Arashi wins |
| B5-A16 | 5 / Ch. 27 | Kenji Saito vs Professor | B5b:5239-5255 | Submission Only | Friday Night JPCW | Saito wins (tap) |
| B5-A17 | 5 / Ch. 27 | Masato Iida vs Ryuji Tatsu | B5b:5255-5293 | Strong Style | Friday Night JPCW | Iida wins |
| B5-A18 | 5 / Ch. 28 | Shinobi vs Titan | B5b:5350-5392 | Sandbox Mode / Anything Goes | Saturday Night Level 99 | Shinobi wins (Infinite Finisher; Titan later flatlining in medical bay, Ch. 36) |
| B5-A19 | 5 / Ch. 30 CRASH Pt I | Finxsse vs Zero Point | B5b:5537-5672 | Ladder, Cruiserweight Crown / Liquid Asset Briefcase (100,000 Coins + contract upgrade) | Dynasty Tower Arena (CRASH Season Finale PPV, opener) | Finxsse wins |
| B5-A20 | 5 / Ch. 32 CRASH Pt III | Masato Iida vs Kenji Saito | B5b:5836-5955 | Submission, No Pinfalls | Dynasty Tower Arena (CRASH) | Iida wins (Saito taps) |
| B5-A21 | 5 / Ch. 37 CRASH Pt VIII | Maime vs Shinobi | B5b:6424-6503 | "No Moves, Just Violence", Penthouse Tier roof of cage, 50 ft | Dynasty Tower Arena roof | Maime wins by Gevurah Driver (Shinobi does not move; no pin counted); Karma then triggers collapse, both fall with tower |
| B5-A22 | 5 / Ch. 46 | Stick-Up vs Pablo (Golden Bull) | B5b:7377-7463 | Mirror Match | Slaughterhouse Crypts / Runway (Wednesday Night Vogue) | Pablo wins pin 1-2-3 (Gilded Suplex, bridged) |
| B5-A23 | 5 / Ch. 53 King of the Pit R1 | Triple X vs Stick-Up | B5b:8189-8255 | First Blood (King of the Pit, prize = working cargo ship/boat; promoter Jack Slade) | The Pit = Cooling Tower — IN HAND (`canon_the_pit.json`) | Triple X wins |
| B5-A24 | 5 / Ch. 54 King of the Pit R2 | Finxsse vs Sam Kennedy | B5b:8298-8394 | King of the Pit tournament bout (no per-match stipulation stated) | The Pit — IN HAND | Finxsse wins |
| B5-A25 | 5 / Ch. 56 King of the Pit Semi | Triple X vs Pablo (Golden Bull) | B5x:132-229 | King of the Pit tournament bout (no per-match stipulation stated) | The Pit — IN HAND | Triple X wins. DRAFT CONFLICT: blueprint (B5x:122, B5b:8412-8415) said Triple X vs Minotaur — Minotaur IS Pablo, so this is a naming conflict, not a different opponent |
| B5-A26 | 5 / Ch. 58 King of the Pit Final | Triple X vs Finxsse | B5x:381-475 | Street Fight for the Boat, No DQ | The Pit — IN HAND | Finxsse wins, KING OF THE PIT |
| B5-A27 | 5 / Ch. 66 | Pablo (Black Reign) vs X-Kid | B5x:1476-1515 | Boiler Room Brawl, escape to win; Pablo's pet rat Misty introduced | Boiler room — UNKNOWN | Pablo wins by TKO / Forfeit |
| B5-A28 | 5 / Ch. 76 GP Block B | Vato vs Great Oni | B5x:2787-2802 | Sephiroth Grand Prix Block B | Sanctuary Main Arena (Grand Prix) | Vato wins (2 points) |
| B5-A29 | 5 / Ch. 77 GP Block A | Cain Elias vs Vain Abel | B5x:2816-2861 | Sephiroth Grand Prix Block A | Sanctuary Main Arena | Draw, Double KO (1 point each) |
| B5-A30 | 5 / Ch. 78 GP Block A R2 | Aaron Reiner vs Gorgon | B5x:2896-2925 | Sephiroth Grand Prix Block A | Sanctuary Main Arena | Reiner wins (2 points). DISCREPANCY: Reiner is NOT in the announced Block A list (Cain, Vain, Jager, Gorgon, Jean — B5x:2735-2747) |
| B5-A31 | 5 / Ch. 78 GP Block B R2 | Toxin vs Abstract (Pablo) | B5x:2940-2976 | Sephiroth Grand Prix Block B | Sanctuary Main Arena | Toxin wins (2 points, submission) |
| B5-A32 | 5 / Ch. 79 GP Block A Final | Cain Elias vs Jager | B5x:3034-3050 | Grand Prix Block A Final; winner advances to Grand Prix Final | Sanctuary Main Arena | Cain wins |
| B5-A33 | 5 / Ch. 79 GP Block B Final | Toxin vs Vandal | B5x:3055-3099 | Grand Prix Block B Final; winner advances to Grand Prix Final | Sanctuary Main Arena | Toxin wins (Block B Champion). DISCREPANCY: Vandal is NOT in the announced Block B list (Toxin, Vato, Big Cash, Great Oni, Pablo — B5x:2735-2747) |
| B5-A34 | 5 / Ch. 80 GP Final | Cain Elias vs Toxin | B5x:3114-3125 (blueprint) + 3170-3217 (prose) | Grand Prix Final; winner faces Bannon Christmas Day | Sanctuary Main Arena | Toxin wins ("Winner: Toxin", B5x:3217). CORRECTION vs prior list: NO tap is stated anywhere in the prose — prior "Cain taps" is wrong |
| B5-A35 | 5 / Ch. 74 | Bannon vs El Toro de Oro | B5x:2457-2489 | Falls Count Anywhere | Oval Office, White House Replica, Sector 10 — UNKNOWN | Bannon wins (Binah Driver through the Resolute Desk; El Toro unconscious; no pin counted, KO finish) |
| B5-A36 | 5 / Ch. 100 | Bannon vs Commander John Ford (Unplugged) | B5x:5622-5719 | Grand Finale; text: "It is no longer a match. It is a gang war in the mud" — main event Bannon vs Ford plus Roster vs Grunts | Banyan roots / mud, Sector 7 — NO ARENA, BUILD NEW | Bannon wins pin 1-2-3 (One-Winged Angel, after Saint GTS + Toxin Death Drop assists). Winner: The Architect |
| B5-A37 | 5 / Ch. 45 | Krusha P vs Machine Tiger 2.0 | B5b:7303-7377 | Warehouse Brawl (Main Event, Monday Night Iron) | Sector 5 Citadel warehouse — UNKNOWN | Krusha stands, Tiger retreats in smoke (no pin counted; Krusha keeps Tiger's severed arm as trophy; Jager steals Backup Stack hard drive during the fight) |

Grand Prix block members with NO fought Grand Prix match in the text: Jean
(Block A), Big Cash (Block B) — GAP, do not invent. Other King of the Pit
Round 1 pairings are NOT named — GAP.

### B — Buildable-as-chapter (20)

| ID | Book/Ch | Match | File:line | Stipulation / type | Setting | Outcome |
|---|---|---|---|---|---|---|
| B5-B01 | 5 / Ch. 1 | Resistance (Maime, Finxsse, Stick-Up, Cain Elias, Atlas Vance — barely conscious) vs Dynasty (Combs, Kennedy, Kray-Z, Ronye, Minotaur/Pablo) | B5a:34-60 | "Pink Slip" Death Match, 5 vs 5 Elimination Tag | Layer 7 Roof / Helipad — UNKNOWN | Dynasty wins; Resistance wiped out |
| B5-B02 | 5 / Ch. 14 | Bash Brothers (Spike & Hammer) vs High Rollers (Dice & Chip) | B5b:1750-1759 | Dumpster Brawl (Main Event) | Sector 3 Warehouse | Bash Brothers win |
| B5-B03 | 5 / Ch. 17 JUSTICE | Jager vs Dynasty Police B-Team (Kiko, Finn Mac, Great White North) | B5b:3796-3810 | 3-on-1 Handicap Survival | Steel Mill (JUSTICE PLE) | Jager wins |
| B5-B04 | 5 / Ch. 17 JUSTICE | Maime & Karma (Tyneshia) vs Captain Silas & Big Dawg Titus | B5b:3812-3880 | Tornado Tag TLC (Main Event) | Steel Mill (JUSTICE PLE) | Maime & Karma win (pin on Titus through tables) |
| B5-B05 | 5 / Ch. 23 | Kennedy & Kray-Z vs Patriot & Drifter | B5b:4616-4648 | Tag (God Tier) | God Tier / Archive | Kennedy & Kray-Z win (pin) |
| B5-B06 | 5 / Ch. 23 | Masterpiece 2.0 (Minotaur, Expressionist Vincent/Jean, Surrealist, Cubist) vs High Flyers (Neon Ninja, Aviator, Jackal, Voltage) | B5b:4650-4670 | 4-on-4 tag (God Tier) | God Tier / Archive | Masterpiece wins |
| B5-B07 | 5 / Ch. 24 | Jager vs The Scouts (3 unnamed Dynasty Scouts, masked, camo) | B5b:4787-4830 | Jungle Handicap Match | Sector 1 jungle — UNKNOWN | Jager wins (Swanton Bomb from 30 ft onto the pile; no formal Winner line, "Therefore, I win") |
| B5-B08 | 5 / Ch. 31 CRASH Pt II | Minotaur & Masterpiece (Jean) vs Machine Tiger 2.0 & Captain Unity | B5b:5709-5809 | Tag Grudge | Dynasty Tower Arena (CRASH) | Minotaur & Masterpiece win |
| B5-B09 | 5 / Ch. 35 CRASH Pt VI | Luchador Twins vs Bash Brothers (Spike & Hammer) | B5b:6264-6280 | Tornado Tag / No DQ | Dynasty Tower Arena (CRASH Body Count) | Bash Brothers win BY DEATH: both Twins die (Twin 1 chest collapsed by sledgehammer, Twin 2 electrocuted in fuse box) |
| B5-B10 | 5 / Ch. 47 | Executive Branch (Slump & Kennedy) vs Glitch Squad (Techie 1 & Techie 2) | B5b:7835-7869 | Unsanctioned Tag | Iron Citadel — UNKNOWN | Slump & Kennedy win (Techie 2's throat collapsed — termination, not pin; no referee; body bags labelled "VOID"). Ch. 50 revised ending (B5b:7911-7974) retells the SAME event — dedupe, count once |
| B5-B11 | 5 / Ch. 55 | Coven (Grave, Jett Gnarly, Mokk Gnarly, Razor, Crux, Luna — 6 named) vs Iron Directorate Patrol (3 Young Lions + Patrol Leader, all unnamed) | B5x:54-93 | Swamp Rules No DQ / Falls Count Anywhere, Exhibition Match | Black Swamp, Sector 7 — UNKNOWN | Coven wins (patrol decimated) |
| B5-B12 | 5 / Ch. 59 | Samurai (Iida & Tatsu) vs Bash Brothers | B5x:527-559 | Tag ("last series of matches, for pride") | Neon Olympus | Samurai win |
| B5-B13 | 5 / Ch. 59 | Jean & Pablo (Gallery) vs Vandal & Ronye (NWC/Cult) | B5x:527-559 | Tag | Neon Olympus | Gallery wins |
| B5-B14 | 5 / Ch. 59 | Coven (Razor, Crux, Jett, Mokk) vs Iron Directorate B-Team (Chainmail, Krusha P, & 2 Young Lions, unnamed) | B5x:527-559 | 4-on-4 tag | Neon Olympus | Coven wins |
| B5-B15 | 5 / Ch. 63 | Triple X & Hall Nighter (The Administration / Kliq) vs Cain Elias & Vain Abel (Brothers of Brimstone) | B5x:1133-1195 | Standard Tag (Main Event) | Citadel | Brothers of Brimstone win |
| B5-B16 | 5 / Ch. 64 | Drake Vane & Pablo vs Iida & Tatsu | B5x:1284-1313 | Tag (no stipulation stated) | Citadel | Revolution wins |
| B5-B17 | 5 / Ch. 68–69 | Team Revolution (Triple X, Drake Vane, Pablo, Slump Jr., Krusha P) vs Team Nighter (Hall Nighter, Cain Elias, Vain Abel, Jean, Jager — full team list NOT stated in one place, inferred from eliminations) | B5x:1777-1902 | Series of Survival, 5-on-5 Elimination (Survivor Series style); if Nighter wins, Administration loses control of the "Book"; if Revolution wins, Nighter's team exiled to The Hole | Citadel | Team Nighter wins (survivors Hall Nighter, Cain, Vain). Eliminations in order: 1 Jager (DQ, guitar — sacrifices himself to take out Krusha P), 2 Jean (pinned by Vane RKO), 3 Pablo (count-out), 4 Slump Jr., 5 Krusha P (count-out), 6 Drake Vane |
| B5-B18 | 5 / Ch. 80 | Insiders (Big Cash & Vato) vs Sanctuary Guard (Jean & Jager) | B5x:3137-3157 | Tag, warm-up before Grand Prix Final | Sanctuary Main Arena | Sanctuary Guard wins |
| B5-B19 | 5 / Ch. 82 | Bannon vs Toxin vs Judas Messiah | B5x:3328-3443 | Three Kings Ladder Match, Crown of Thorns / King of the Sanctuary | Sanctuary Main Arena (Christmas Chaos) | Bannon wins |
| B5-B20 | 5 / Ch. 83/87 | Rebellion (Judas Messiah [captain], El Toro, Kray Z, Ronye, Mystery Partner = Gorgon) vs Sanctuary (Bannon [captain], Toxin, Cain, Vain, Shinobi) | B5x:3885-4039 | Concrete Jungle War Games, two rings side-by-side, roofless steel cage, entry every 5 minutes, Submission or Surrender only | Sanctuary Arena — NO ARENA, BUILD NEW | The Rebellion wins (Surrender — Judas Liontamer on Bannon after Slump briefcase shot + Hawk/Maroon betrayal opening the cage door). Entry order: 1 Toxin, 2 El Toro, 3 Ronye, 4 Shinobi, 5 Kray Z, 6 Vain Abel, 7 Gorgon (Mystery Partner), 8 Cain Elias, 9 Judas Messiah, 10 Bannon. Text calls it "THE MATCH BEYOND" (B5x:3993) — that is THIS match, not a second one |

### C — Not-yet (32)

| ID | Book/Ch | Match | File:line | Stipulation / type | Setting | Outcome / exact reason not-yet |
|---|---|---|---|---|---|---|
| B5-C01 | 5 / Ch. 4 | Maime vs The Scavengers (3 masked, unnamed) | B5a:311-349 | Grinder Match, no finishers allowed | Dirt circle / chain-link fence, The Pit — IN HAND | Maime clears ring; NO finish/pin stated |
| B5-C02 | 5 / Ch. 4 | Maime vs The Yeti (Boss Fight) | B5a:498-530 | Boss fight, no stipulation stated | The Pit — IN HAND | Maime wins, loots Cyber-Heart; no stipulation stated |
| B5-C03 | 5 / Ch. 10–11 | Finxsse vs "the debtor" (Generic Indie Wrestler, unnamed) | B5a:1128-1365 | NWC Debt Collection (Weekly Grind Episode 1) | NWC | Finxsse wins pin (Street Sweeper); opponent is an unnamed generic — cannot build a named opponent |
| B5-C04 | 5 / Ch. 10–11 | Chainmail vs Sombra Negra | B5a:1128-1365 | Warehouse Brawl | Warehouse — UNKNOWN | Fought; NO outcome stated |
| B5-C05 | 5 / Ch. 10–11 | Shackle III vs Shackle IV | B5a:1128-1365 | Sacrifice Match, First Blood / ends when one stops moving | — | Fought; NO outcome stated |
| B5-C06 | 5 / Ch. 10–11 | Iida vs Silver Blade | B5a:1128-1365 | Pure Championship Match | — | Fought; NO outcome stated |
| B5-C07 | 5 / Ch. 10–11 | Shinobi vs Machine Tiger 2.0 | B5a:1128-1365 | "God Mode" aerial | — | Fought; NO outcome stated |
| B5-C08 | 5 / Ch. 10–11 | Maime vs Zero Point (Sunday Core Unlocked show) | B5a:1128-1365 | — (no stipulation stated) | Sunday Core Unlocked show | Fought; NO outcome stated. FLAG: possible retelling / duplicate of the Ch. 6 sewer match (B5-A01) — counted once here with the flag; if owner rules it a retelling, Book 5 fought drops to 88 |
| B5-C09 | 5 / Ch. 12 | Core Unlocked vs Authority (group): sub-fights Finxsse vs Titus, Zero Point vs Kiko Tanaka, Atlas Vance vs Finn Mac; main Maime vs Silas | B5a:1410-1488 | Sewer Street Fight | Sewer — UNKNOWN | NO pin counted; Silas rolls out after tear gas, Authority retreats, Maime stands in ring. No individual sub-fight outcome. (Prior list had Maime vs Silas as A — reclassified: it is a group fight with no finish) |
| B5-C10 | 5 / Ch. 18 | Server Crash battle royal — 30 wrestlers in ring; named: Machine Tiger 3.0, Luchador Twins, Berserker (Yorkshire Grit), Maime, Karma, Shinobi (virus invaders) | B5b:3905-4024 | Battle royal (e) | The Peaks / Floating Arena — UNKNOWN | NO winner; match crashed by bluff / logic bomb, Maime & Karma escape; 24 of 30 entrants unnamed |
| B5-C11 | 5 / Ch. 20 | Fatal 4-Way Faction War: Resistance (Maime, Karma, Jager) vs NWC (Vandal + enforcers, Chainmail, Luchador Twins) vs JPCW (Iida + ninjas) vs Slaughterhouse (Minotaur + Hollow Points) | B5b:4173-4280 | Fatal 4-Way Faction War; bell rung by Shinobi ("No DQs! Falls count anywhere in the jungle!") | Waterfall Basin, Sector 1 — UNKNOWN | NO winner; Resistance escapes through waterfall |
| B5-C12 | 5 / Ch. 34 CRASH Pt V | War Games: Tower of Babel — Resistance (Maime [captain], Iida, Iron Tusk, Machine Tiger 2.0, Karma subbing for Jager) vs Dynasty (Shinobi [captain], Kennedy, Minotaur, Chainmail, Vandal) | B5b:6086-6226 | War Games, 5v5, 3-tier cage, entry every 3 minutes, winner takes Admin Keys | Dynasty Tower Arena — spec only, BUILD NEW | Outcome NOT stated in Ch. 34 prose (fades to black at the climb); the fight continues into Ch. 35–37 as "The Match Beyond" / Maime vs Shinobi roof fight (B5-A21). Entry order: 1 Vandal, 2 Maime, 3 Minotaur, 4 Iida, 5 Kennedy, 6 Machine Tiger 2.0, 7 Chainmail, 8 Karma, 9 Iron Tusk (cuts off Kennedy, B5b:6196), 10 Shinobi (Penthouse Tier) |
| B5-C13 | 5 / Ch. 35 CRASH Pt VI | Silent Guard (Lead Guard + unnamed JPCW Technicians) vs Subterranean League (Iron Tusk's Savages) | B5b:6233-6250 | Lumberjack (Body Count pre-show / undercard) | Dynasty Tower Arena | NO formal winner; Lead Guard mauled to death by Hollow Points / lumberjacks |
| B5-C14 | 5 / Ch. 35 CRASH Pt VI | Luchador vs Berserker (Yorkshire Grit) | B5b:6247-6264 | Tables | Dynasty Tower Arena | NO winner declared; Luchador dies (cervical fracture — missed the table, hit steel steps); Berserker survives by default. (Prior list said "Berserker wins" — text declares no winner) |
| B5-C15 | 5 / Ch. 35 CRASH Pt VI | Red Dragon vs Zero Point | B5b:6279-6300 | Scaffold (h) | Dynasty Tower Arena | Red Dragon falls 40 ft, survives critical (ankle tangled in cable); NO winner declared |
| B5-C16 | 5 / Ch. 36 CRASH Pt VII | Avalanche & Gridlock die in "Battle of the Giants" Battle Royal | B5b:6335-6411 | Battle royal (e) — ring collapses into sub-basement | Dynasty Tower Arena | NO winner; BOTH die (impaled / neck snapped). Titan never made it — flatlining in medical bay from Shinobi's Infinite Finisher (Ch. 28) |
| B5-C17 | 5 / Ch. 45 | Chainmail vs "The Squatter" (captured NWC Loyalist, unnamed) | B5b:7264-7278 | Hardcore (Monday Night Iron) | Citadel | Chainmail wins; opponent unnamed |
| B5-C18 | 5 / Ch. 45 | Bash Brothers vs System Errors (2 holographic jobbers) | B5b:7290-7301 | Man vs Machine (Monday Night Iron) | Citadel | Bash Brothers win "by technical difficulty" (Hammer smashes projector); opponents are holograms, not wrestlers |
| B5-C19 | 5 / Ch. 57 King of the Pit Special | Grave (Coven) vs Great Oni | B5x:263-300 | Special Attraction (King of the Pit) | The Pit — IN HAND | NO contest / no winner stated (Red Mist vs Green Mist phases, no finish) |
| B5-C20 | 5 / Ch. 90 | Iida vs Vandal | B5x:4341-4360 | Match 1, Stairs Brawl (Lobby War / Operation: Zero Point) | Slump Tower 2 stairs — UNKNOWN | Vandal retreats up stairs; NO winner stated |
| B5-C21 | 5 / Ch. 90 | Stick-Up vs Vato | B5x:4351-4370 | Lobby War | Slump Tower 2 — UNKNOWN | Stick-Up hits Faith Breaker, Vato crumpled; NO pin / winner stated |
| B5-C22 | 5 / Ch. 90 | Cain & Vain vs Hawk & Maroon | B5x:4296-4420 | Match 2, Hallway War (Lobby War) | Slump Tower 2 hallway — UNKNOWN | "This fight would go all night"; NO winner stated (stalemate) |
| B5-C23 | 5 / Ch. 90 | Toxin vs El Toro | B5x:4387-4459 | Match 3, Lobby Main Event (Lobby War) | Slump Tower 2 lobby — UNKNOWN | Toxin wins (Scorpion Death Drop, El Toro does not get up); NO stipulation ever stated |
| B5-C24 | 5 / Ch. 74 | NWC (Toxin, Reiner, Vandal) vs Secret Service Stable (20 wrestlers, all unnamed) | B5x:2398-2415 | White House Lawn brawl (Siege of Sector 10) | White House Replica North Lawn, Sector 10 — UNKNOWN | NWC prevails / Secret Service routed (Reiner spikes an agent into the Rose Garden); no pin, opponents unnamed |
| B5-C25 | 5 / Ch. 74 | Cain & Vain vs Armored Riot Control Vehicle ("Tank", driver unnamed) | B5x:2418-2435 | Brothers vs the Tank (Siege of Sector 10) | White House Replica, Sector 10 — UNKNOWN | Brothers win — they tip the vehicle into the fountain, disabling it; opponent is a vehicle, not wrestlers |
| B5-C26 | 5 / Ch. 93 | Survivors (Toxin, El Toro, Hawk, Maroon, Judas, Slump) vs Unit: TIGER + Mainland Grunts (generic soldiers) | B5x:4793-4868 | Jungle Street Fight | Sector 7 Supply Drop Zone — UNKNOWN | NO winner; squad escapes with MRE crate, TIGER still firing |
| B5-C27 | 5 / Ch. 99 | Bannon vs Ford, Five Moves of Doom | B5x:5475-5619 | Boss sequence (Final Battle) | Banyan roots, Sector 7 — NO ARENA, BUILD NEW | NO winner; Ford no-sells / evolves (Super Cena), Bannon counters Protobomb with Anaconda Vise, Ford hits AA, Bannon survives, EMP detonates (Reiner + Devon Trust Cybertruck battery sacrifice), Ford rebooting — fight continues into Ch. 100 |
| B5-C28 | 5 / Ch. 4 aside | Machine Tiger vs Yorkshire Grit | B5a:322 | — (mentioned in passing as "having a 5-star classic") | The Peaks | NO winner stated; mentioned only, not shown |
| B5-C29 | 5 / Ch. 72 | Bannon vs The Abstract (Pablo) — gauntlet segment | B5x:2195-2204 | Gauntlet (Bannon fights up from the basement, through the boiler room, to the main arena; blueprint B5x:2134) | Boiler room / steam tunnels — UNKNOWN | Bannon advances (Nu Suplex into steam valves); NO pin — one segment of a gauntlet whose other stages are not fought on-page |
| B5-C30 | 5 / Ch. 72 | Birthday Bash arena brawl: NWC (Reiner, Vane, Finxsse) vs Revolution (El Toro, Vane — Vane listed twice, book error) vs The Degenerates | B5x:2205-2265 | Three-way faction brawl (Showstopper Spectacular) | Iron Citadel Main Arena | NO winner stated; Bannon returns (Atum Bomb on Drake Vane on the ramp, Binah Driver on Hall Nighter through the birthday table), Revolution drags its wounded out |
| B5-C31 | 5 / Ch. 62 | Triple X vs Hall Nighter | B5x:1000-1102 | "Friendly" Spar / Exhibition (Main Event, Citadel Courtyard) | Citadel Courtyard — UNKNOWN | Bell rings, shoot fight breaks out, INTERRUPTED by Cain & Vain Abel (double chokeslam on both, fire from ring posts); NO winner |
| B5-C32 | 5 / Ch. 76 | Gorgon vs Slump Jr. | B5x:2712-2726 | Debut squash — NOT a Grand Prix match (fought before the blocks are announced) | Sanctuary Main Arena | Gorgon wins pin 1-2-3 (Gorgon Grind); NO stipulation stated |

### Book 5 — (g) Sparring / training (5 rounds, listed separately)

| ID | Book/Ch | Sparring | File:line | Outcome |
|---|---|---|---|---|
| B5-G01 | 5 / Ch. 7 | Shinobi vs Finxsse | B5a:746-789 | Shinobi wins (Finxsse dropped by Superkick) — playable-now as training |
| B5-G02 | 5 / Ch. 7 | Shinobi vs Chainmail & Akon | B5a:746-789 | Shinobi wins (Double Standing Moonsault) — playable-now as training |
| B5-G03 | 5 / Ch. 7 | Shinobi vs Sombra Negra & Raja | B5a:746-789 | Shinobi wins (spin-kick + Powerbomb) — playable-now as training |
| B5-G04 | 5 / Ch. 7 | Shinobi vs Stick-Up | B5a:746-789 | NO finish — Stick-Up sits up unharmed, "Infinite health glitch", hired to run religion — not-yet |
| B5-G05 | 5 / Ch. 71 | El Toro de Oro vs Drake Vane | B5x:2040-2050 | Sparring session, Executive Gym — El Toro dominant (Spinebuster, Vane thrown around); NO formal finish — not-yet |

### Book 5 — (i) Non-match combat (24 entries, NOT counted as matches)

| ID | Book/Ch | Combat | File:line | What happens |
|---|---|---|---|---|
| B5-I01 | 5 / Ch. 9 | Maime vs Shinobi + 8 holographic clones + Jager tags in | B5a:1007-1127 | Server Room / Roof, 9-on-1, bell rings, hours-long beatdown, NO pin — Shinobi ends the simulation and walks away ("I'm not gonna pin you"); Maime left broken but alive. Boss encounter, no winner |
| B5-I02 | 5 / Ch. 15 | Minotaur vs Hollow Points (Shackle V, VI, VII) | B5b:3540-3548 | Zombie Gauntlet, Sector 6 Graveyard / Slaughterhouse. Text: "It wasn't a match. It was a slaughter." No pin / winner |
| B5-I03 | 5 / Ch. 19 | Maime & Karma vs 6 unnamed NWC Enforcers | B5b:4085-4108 | Jungle ambush — not a match |
| B5-I04 | 5 / Ch. 22 | Machine Tiger vs Red Dragon | B5b:4420-4559 | Dojo Invasion sub-fight — Tiger Lariats Dragon down, NO pin / outcome |
| B5-I05 | 5 / Ch. 22 | Jager vs The Sumo | B5b:4420-4559 | Dojo Invasion sub-fight — Sumo crashes back crushing Jager, Jager laughs, NO outcome |
| B5-I06 | 5 / Ch. 22 | Karma vs Silent Guard (3 technicians) | B5b:4420-4559 | Dojo Invasion sub-fight — Karma stands tall, NO pin |
| B5-I07 | 5 / Ch. 22 | Maime vs Iida (negotiation fight) | B5b:4420-4559 | Dojo Invasion — NO winner; Iida turns on Combs |
| B5-I08 | 5 / Ch. 40 | Krusha vs Vandal's street soldiers | B5b:6885 | Supply raid, non-sanctioned brawl; NO winner |
| B5-I09 | 5 / Ch. 40–41 | Monster Mash: Pablo vs Krusha / Jean vs Chainmail | B5b:6956-6999 | Stalemate; NWC flees |
| B5-I10 | 5 / Ch. 43 | Jager vs Ronye | B5b:7060-7068 | Radio Tower — Jager wins (Toe Kick + Stunner, Ronye flops). Ambush / brawl, not a match |
| B5-I11 | 5 / Ch. 44 | Masquerade brawl: Jean vs Krusha, Pablo vs Vandal | B5b:7174-7200 | NO winner; Saito briefcase / nuke interrupted |
| B5-I12 | 5 / Ch. 48 | Jager & The Noise vs Kennedy & Iron Directorate (Krusha P, Kennedy with shotgun / hammer) | B5b:7599-7708 | Analog Brawl, Executive Vault, pitch black after EMP — Jager retreats ("Retreat! FALL BACK!"), Directorate holds the vault |
| B5-I13 | 5 / Ch. 52 | Triple X vs 2 unnamed Pit Fighters | B5b:8140-8166 | Ambush (clothesline, through announce table) — not a match |
| B5-I14 | 5 / Ch. 60 | Maime & Hall Nighter vs USS Liberty crew (unnamed sailors, guard, helmsman, Gen. Vance) | B5x:633-756 | Breakout brawl, Bridge & Brig of the USS Liberty (Federal Destroyer) — Maime & Hall win; Vance chokes out a cease-fire order, S.S. Salvation escapes |
| B5-I15 | 5 / Ch. 60 | Hall Nighter (low blow) + Triple X (sledgehammer) + Melissa Kennedy beatdown on Maime | B5x:633-756 | The Salvation Screwjob — Hall turns heel; Maime left unconscious; Degenerates (Dogg, Ass-Man, X-Kid) debut standing over him |
| B5-I16 | 5 / Ch. 60 Director's Cut | Hall Nighter vs Machine Tiger 2.0 | B5x:756-845 | Hall kills Machine Tiger (Superkick through the bridge window, second Superkick decapitates him; body drowns 50 ft below). Murder / attack, NOT a match |
| B5-I17 | 5 / Ch. 70 | Triple X vs Moppy (a mop) | B5x:1920-1951 | Joke bout — "DQ! Moppy wins!" — not a match |
| B5-I18 | 5 / Ch. 74 | Bannon vs Agent Steel (Secret Service Chief) | B5x:2440-2457 | Siege of Sector 10 — Running Knee, Bannon steps over the body; mini-boss beatdown, not a match |
| B5-I19 | 5 / Ch. 91 | Bannon vs Ford (roof burial) | B5x:4477-4611 | Roof of the Gilded Tower — Bannon attacks, Ford no-sells, shoulder tackles, Spin-out Powerbomb, Five Knuckle Shuffle, holds Bannon to throw off the roof. Text: "This wasn't a fight. This was a burial." Bannon taken prisoner by Mainland forces. Ford dominates; NOT a formal match (prior lane called this a standoff only — corrected: it IS fought, Ford wins the exchange) |
| B5-I20 | 5 / Ch. 91 | Mercenaries (Hawk & Maroon) vs Brothers (Cain & Vain) | B5x:4477-4611 | Brawl destroys the walls; NO winner (Maroon: "No money? Then why are we fighting these monsters?") |
| B5-I21 | 5 / Ch. 95 | Bannon vs stuntmen (green suits); Shinobi vs Agent Smith | B5x:4993-5055 | Film / stunt fight — NOT a match (Boulder promo) |
| B5-I22 | 5 / Ch. 98 | Battle of the Banyan — WAR, not a match | B5x:5310-5458 | Final Battle Part 1, Sector 7 Banyan Tree roots. URSUS vs Giants (Locomotive, Exam, Cain, Vain, El Toro, Big Cash, Gorgon; prose adds Big LG) and TIGER vs Strikers (Shinobi, Phenom, Toxin, Gunner; prose adds Jaleel). Exam dies (KIA, plasma blast) after saving Cain. NO overall winner; Ford arrives at end |
| B5-I23 | 5 / Ch. 35 CRASH Pt VI | Sumo vs Minotaur | B5b:6299-6313 | Backstage Loading Dock unsanctioned brawl — Sumo dies (crushed by forklift); Minotaur had been "eliminated from the War Games cage early" |
| B5-I24 | 5 / Ch. 36 CRASH Pt VII | The Great Purge — deaths, not matches | B5b:6335-6411 | Pyro & Voltage die (electrocution / incineration near pyro board — incident); Aviator, Vortex, Blitz die (midair collision / stage gears / razor-wire tripwire — incidents); Patriot, Saint, Kraken, Widowmaker executed backstage (strangulation / crucifixion / skeletal trauma / stage light) |

### Book 5 — Announced-not-fought (NOT counted)

- **Pablo (Golden Bull) vs Krusha P, Monster vs Monster** — announced in the
  Ch. 50 blueprint (B5b:7906) and the Ch. 51 blueprint (B5b:7967); never fought
  in prose. (Prior X26.)
- **Hall Nighter vs Vain Abel, Inferno Match (ring surrounded by fire)** —
  challenged by Hall Nighter (B5x:1224-1226), in the Ch. 64 blueprint; never
  fought.
- Blueprints that are previews of matches fought later (NOT separate entries):
  Ch. 16 JUSTICE card → fought Ch. 17; Ch. 29 War Games / CRASH card →
  fought Ch. 30–37; Ch. 73 Match 1/2/3 preview → fought Ch. 74; Ch. 81
  Triple Threat announcement → fought Ch. 82; Grand Prix block announcement
  (B5x:2644) → fought Ch. 77–80.
- **"Bannon vs Maime" (B5b:1829, Ch. 65)** is internal monologue / audit,
  NOT a fight — excluded. Ch. 65, Ch. 73 (march only), Ch. 75 (tribunal),
  Ch. 84–86, 88–89, 92, 94, 96–97 contain no formal match (verified by
  Winner/Match sweep). Ch. 85: Mercenaries killed Bill — off-page death, no
  fight shown. Ch. 86: Judas challenges Bannon — setup only.

---

## BOOK 6 — KAYFABE IS REAL — 19 fought matches (A 6, B 9, C 4)

Ch. 8–9 prose is ABSENT from both files: B6a ends at Ch. 7 with "Shall we
proceed to Chapter 8?" (B6a:1032-1037); B6b starts at Ch. 10 (B6b:3).
Ch. 1 First Presidential Debate is a promo, not a match. Ch. 2 Primary
Scandal / Invasion Protocol is debate/promo only — no fought match.

### A — Playable-now (6)

| ID | Book/Ch | Match | File:line | Stipulation / type | Setting | Outcome |
|---|---|---|---|---|---|---|
| B6-A01 | 6 / Ch. 3 | Judas Messiah vs Club God | B6a:384-414 | Falls Count Anywhere (In the Club) | Club Onyx strip club, Miami — UNKNOWN | Judas wins pin |
| B6-A02 | 6 / Ch. 4 | Cain Elias vs Algorithm | B6a:541-581 | Unsanctioned Desert Brawl | Interstate 10, Arizona Desert — UNKNOWN | Cain wins by KO (Ford interference: Ford throws Algorithm into Drop Ship pod; Algorithm unconscious / rebooting) |
| B6-A03 | 6 / Ch. 14 | Club God vs Papa Bones | B6b:566-612 | Rap Battle / No DQ Swamp Fight (Rap Battle Deathmatch) | Louisiana Bayou / swamp — UNKNOWN | Club God wins |
| B6-A04 | 6 / Ch. 17 | Drake Vane vs John Ford | B6b:1015-1049 | I Quit Match; Medallion of Loyalty — Ford's Dad released if Ford wins | Boston (Ford's hometown) — UNKNOWN | Ford wins |
| B6-A05 | 6 / Ch. 19 | Hall Nighter vs Hitman | B6b:1338-1387 | Submission Match, Dungeon Rules | Hart Dungeon, Toronto — UNKNOWN | Hall Nighter wins via Crossface (Hitman passes out, refuses to tap; ref Jack Slade checks the arm, drops three times) |
| B6-A06 | 6 / Ch. 21 | Hitman vs Dozer | B6b:1567-1603 | Grudge Match; winner gets the microphone | Pre-Rumble, King Fahd International Stadium, Riyadh | Hitman wins, Dozer taps to Sharpshooter |

### B — Buildable-as-chapter (9)

| ID | Book/Ch | Match | File:line | Stipulation / type | Setting | Outcome |
|---|---|---|---|---|---|---|
| B6-B01 | 6 / Ch. 5 | Razor & Vato vs Shinobi & Stick-Up | B6a:604-686 | Tag | Temple (Boyle Heights Ruins, Mexico) — UNKNOWN | Shinobi & Stick-Up win |
| B6-B02 | 6 / Ch. 7 | Ford & Judas vs Triple X & Tycoon | B6a:981-1015 | Highway Brawl, Street Fight | Arizona / Mexico border highway — UNKNOWN | Ford & Judas win (Ford AA drives Tycoon through limo windshield; Triple X retreats) |
| B6-B03 | 6 / Ch. 12 | Resistance (Bannon, Ford, Judas, Cody, Tyneshia — Animal is guardian, tosses the medallion, not a combatant) vs Coven (Jager, Mokk, Jett, Razor, Cruz, Gorgon) | B6b:351-386 | Barroom Brawl | Doomsday Saloon, Lower Wacker Drive, Chicago — UNKNOWN | NO pin / winner — Resistance gets Medallion of War from Animal and retreats; Coven left destroying the bar |
| B6-B04 | 6 / Ch. 13 | B.R.B. (Hawk & Maroon) vs The Corrupted (Vato & Cash) | B6b:493-523 | Swamp Brawl | Louisiana Bayou ("The Devil's Armpit") — UNKNOWN | NO pin stated — B.R.B. escape with Medallion of Music (Flacko holds it, B6b:523); Corrupted regenerating, too strong for a physical fight; Stick-Up / Flacko fire-wall separates them |
| B6-B05 | 6 / Ch. 15 | Bannon, Ford & Judas vs Spirit of the Giant | B6b:740-790 | 3-on-1 boss (Medallion of War) | MSG Sub-Basement — UNKNOWN | Heroes win Medallion of War (Ford bodyslams the 500-lb spirit; Giant fades, leaves medallion) |
| B6-B06 | 6 / Ch. 16 | Judas & Bannon vs Matador & Phoenix (Lucha Brothers) | B6b:901-939 | Lucha War (tag) | Slaughterhouse, Philadelphia — UNKNOWN | Resistance wins, Matador taps out (Crossface; Phoenix intercepted mid-air by Ford AA). Side fight, no outcome: Monsters (Dragon & Dino) vs Ford & Mangle (B6b:903) |
| B6-B07 | 6 / Ch. 20 | Resistance (Bannon, Ford, Judas, Rey Fuego, Shinobi — team named B6b:1488) vs Aerialist | B6b:1499-1525 | Ladder Match (Medallion of Spirit) | Sky-Pad Casino roof, Las Vegas, 60 stories — UNKNOWN | Resistance wins (Ford grabs Medallion of Spirit). Temple interference: Matador & Phoenix (Phoenix + Rey Fuego fall through skylight, Spanish Fly) |
| B6-B08 | 6 / Ch. 21–26 | 40-Man Royal Rumble — The Greatest Throne Rumble (full detail below) | B6b:1560-2637 | Royal Rumble, 90-second intervals, over-the-top-rope, both feet touch floor; winner gets Throne of Ancients + Medallions | King Fahd International Stadium, Riyadh, 2026-05-10 | Winner: **John Ford** (eliminates Bannon last, AA + Rock Bottom after heel-turn hug betrayal, B6b:2635-2636). Technically CONTESTED — Cody Callahan was never eliminated (see below) |
| B6-B09 | 6 / Ch. 30–31 | Hall Nighter vs Hitman | B6b:2912-3043 | 60-Minute Iron Man (empty arena) | Franchise Performance Center, Orlando | Hitman wins 3 falls to 2 (Nighter taps at end) |

#### B6-B08 — 40-Man Royal Rumble, full entrants and elimination order

**Entrants in order** (40 in the draw + 1 self-added):
1 Trap Shinobi · 2 Donny Jr. (Donny Slump Jr.) · 3 Vato · 4 Matador · 5 Mangle ·
6 Pretty Flacko · 7 Dragon (Ryuji Tatsu) · 8 Hawk · 9 Maroon · 10 Jack Crippler ·
11 Cody Callahan · 12 Big Cash · 13 Stick-Up · 14 Aerialist · 15 Gorgon ·
16 Shackle III · 17 Shackle IV · 18 Razor · 19 Cruz · 20 Chainmail · 21 Finxsse ·
22 Mokk · 23 Jett · 24 Drake Vane · 25 El Toro de Oro · 26 X-Kid · 27 Dogg ·
28 Ass Man · 29 Bill Dozer · 30 Vain Abel Elias · 31 Judas Messiah ·
32 Hall Nighter · 33 Jager · 34 Abstract (Pablo) · 35 Bannon · 36 John Ford ·
37 La Flame · 38 Cain Elias · 39 Zenith · 40 The Guardian (Titanus / "The
Titan", later rebranded Crevice, B6b:2040-2047, 2286-2289) · 41 The Boulder
(self-added "Host", B6b:2479, NOT in the draw).

**DRAFT CONFLICT — #30:** announced as The Guardian (B6b:1914) but the prose
#30 is Vain Abel Elias (B6b:1944); The Guardian enters at #40.

**Elimination order** (eliminator where stated):
1. Pretty Flacko by Vato (Ch. 21) · 2. Dragon by Crippler · 3. Hawk by Vato &
Cash · 4. Aerialist by Crippler · 5. Shackle IV by Chainmail · 6. Mangle by
Drake Vane · 7. Shackle III by Ass Man · 8. Big Cash by Bill Dozer · 9. Vato by
Maroon (Ch. 23, clothesline over top while Vato is distracted by Cash's quad
tear) · 10. El Toro by Ford · 11. La Flame by Dozer (10 seconds) · 12. Mokk &
Jett by Elias Brothers (simultaneous) · 13. Zenith by Cain (5 seconds) ·
14. Bill Dozer by Titan/Guardian · 15. X-Kid & Dogg by Titan (simultaneous,
Ch. 24) · 16. Ass Man by Titan · 17. Cain & Vain Abel by Titan (Ford assist —
Titan holds the ropes, dumps the brothers) · 18. Jager by Shinobi · 19. Cruz by
Judas (after Razor spears Cruz by accident) · 20. Razor by Crippler (German
Suplex over top) · 21. Gorgon by Abstract · 22. Finxsse by Chainmail (after
Stick-Up rips the Gold Cross off Finxsse) · 23. Chainmail by Crippler
(Crippler Crossface, dragged over rope) · 24. Abstract by Crevice/Titan (Black
Hole Slam) · 25. Stick-Up by Crevice (chokeslam over top; Crippler bites
Stick-Up's fingers as he dangles) · 26. Shinobi by Crevice (sacrifice to save
Judas) · 27. Drake Vane by Ford (AA; Vane skins the cat, Hall Nighter
superkicks him off) · 28. Donny Jr. by Crevice & Crippler (double elimination,
Ch. 25) · 29. Hall Nighter by Ford (Ch. 26) · 30. Jack Crippler by Bannon
(Maime Drop; Judas superkick finishes) · 31. Judas Messiah by Crevice (tossed
ten rows into the crowd) · 32. Crevice by SELF-elimination (steps over the top
rope after the Boulder fan moment, B6b:2509-2511) · 33. Bannon by Ford (AA +
Rock Bottom, B6b:2635-2636). Final three: Bannon, Ford, Boulder (Crevice
self-eliminated). Winner: John Ford.

**Cody Callahan was NEVER eliminated:** Ch. 25 "Double Elimination" (B6b:2377)
is wrong for Cody — he slipped out under the bottom rope, was dragged under
the ring by the Elias Brothers, never went over the top (B6b:2873-2881, Ch. 29
loophole; system confirms Participant #21 Cody Callahan Status: UNKNOWN,
Match Integrity 99%). Ford's win is technically contested; Cody claims the
Throne as the Glitch.

**GAP — Matador and Maroon vanish:** both are in the 21-man Final Field at
the end of Ch. 23 (B6b:2058-2079); neither is in the Final 12 at the end of
Ch. 24 (B6b:2229-2241); NO elimination is stated for either in the Ch. 24
text. Do not invent an eliminator.

**Other Rumble discrepancies:** Ch. 24 Next Step (B6b:2094) says "The Winner:
Bannon secures the victory" — the prose final winner is Ford (B6b:2637);
prose governs. Ch. 25 status says "Final 5" but lists 6 (Bannon, Ford,
Judas, Hall Nighter, Crevice, Crippler — B6b:2388-2397; the book's own error).

### C — Not-yet (4)

| ID | Book/Ch | Match | File:line | Stipulation / type | Setting | Outcome / exact reason not-yet |
|---|---|---|---|---|---|---|
| B6-C01 | 6 / Ch. 1 | Hall Nighter vs Finxsse | B6a:141-179 | NO stipulation ever stated (Banyan Ring main event) | Banyan Ring, Sector 7 — NO ARENA, BUILD NEW | Finxsse wins pin (Getbackk after Tornado DDT); no stipulation stated |
| B6-C02 | 6 / Ch. 10–11 | Six-Man Slaughter: Bannon, Ford & Shinobi vs Vato, Big Cash & Razor | B6b:167-200 | Texas Tornado (6-man) | Screwston Warehouse, Houston — UNKNOWN | NO winner stated; vampires too strong, Stick-Up holy-water sprinklers drive them off, Corrupted flee taking Bad Gal. (Prior list classed this B with "Corrupted flee with Bad Gal" as the outcome — reclassified: fleeing is not a match outcome) |
| B6-C03 | 6 / Ch. 18 | Trap Shinobi vs Dragon of JPCW (Ryuji Tatsu) | B6b:1134-1164 | Street Fight (Traffic On) | Shibuya Crossing — UNKNOWN | Shinobi leaves Dragon webbed to a lamppost with a net-gun (Code Breaker); NO pin / winner stated. (Prior list classed this A — reclassified: escape/neutralisation, not a pin or submission) |
| B6-C04 | 6 / Ch. 18 | Kenji Saito vs Abstract (Pablo) | B6b:1191-1224 | NO stipulation stated (Penthouse Dojo of JPCW) | JPCW Penthouse Dojo — UNKNOWN | Abstract wins pin 1-2-3 (Curtain Call); no stipulation stated |

### Book 6 — (i) Non-match combat (4 entries, NOT counted as matches)

| ID | Book/Ch | Combat | File:line | What happens |
|---|---|---|---|---|
| B6-I01 | 6 / Ch. 6 | Red Carpet Rumble — Judas & Cain vs Agent Smith + Boulder's Security Team (4 Samoan stuntmen) + Boulder; Ford joins Judas/Cain | B6a:757-883 | Platinum Theater, Hollywood Blvd, premiere of "The Marine 12" — Ford clotheslines Smith, double suplexes guards, Boulder dives out of a Humvee's path. NO formal match / bell / winner — ambush / fight, NOT a match |
| B6-I02 | 6 / Ch. 10 | Vato bites Cash (infection / double turn); Cash bites Bad Gal | B6b:167-200 | Attacks inside the Six-Man Slaughter segments — not matches |
| B6-I03 | 6 / Ch. 16 | Monsters (Dragon & Dino) vs Ford & Mangle | B6b:903 | Side fight during the Lucha War — NO outcome stated |
| B6-I04 | 6 / Ch. 28 | Public Execution — gang assault on Bannon after the Rumble | B6b:2677-2761 | King Fahd International Stadium. Text: "It isn't a match anymore. It is a riot" (B6b:2688). Attackers named: Triple X (sledgehammer), Drake Vane, El Toro de Oro, Donny Jr., El Jefe, Matador & Phoenix (Double Superkick), The Sacrifice / Matanza, Stan Combs, Edwin Kennedy, Jack Crippler (Crippler Crossface), Ronald Slump, Crevice (chokeslams Judas through announce table), La Flame, The Gnarly Boyz (on Stick-Up). Ford declares The Franchise; Medallions go into the Vault |

### Book 6 — Announced-not-fought (NOT counted)

- **Rey Fuego vs Razor** — Ch. 8 blueprint only (B6a:1035); Ch. 8–9 prose
  absent from both files. (Prior M6.)
- **"The Stick-Up Stand": Stick-Up vs Abstract** — Next-Step bullet only
  (B6b:2245); Ch. 25 prose fights Stick-Up vs Crevice instead (Rumble
  elimination). (Prior M21.)
- Ch. 29 (B6b:2805-2901) is a podcast / Cody loophole segment, no fight; it
  sets up the Iron Man challenge and Cody-as-Glitch claim on the Throne.

---

## BOOK 7 — THE GOD WITHIN — 0 wrestling matches; 1 boss encounter

B7 is a game-design document, not a prose book (259 lines, read in full).
No wrestling matches. The NG+ rewind to the Six Man Tag is a revisit of
B3-M29, not a new match.

### Boss encounter (1 — owner call whether it counts)

| ID | Book/Act | Encounter | File:line | What happens |
|---|---|---|---|---|
| B7-BOSS | 7 / Act 5: The Vacancy (Final Boss) | Bannon vs Onyx | B7:50-69 | Arena, pitch black, single spotlight, broken ring. Onyx is a Denial Grappler: no health bar, no punches, steps through strikes, glitches away from grapples. Bannon destroys the environment instead: strips turnbuckles / steel cables, swings a 30-lb steel turnbuckle hook into the centre ring beam; the ring collapses inward, Onyx falls into the crater and is PINNED UNDER A MASSIVE WOODEN BEAM (B7:67-68), glitching stops. Bannon wins — walks out (Epilogue, B7:70-83). NOT a wrestling match — do not build as a Story Mode chapter without an owner call. Act 3: The Drop (B7:39-49): Onyx falls backward 90 ft through a shattered window; Bannon follows her down — not combat |

### Book 7 — (i) Non-match combat (5 entries, NOT counted as matches)

| ID | Book/Act | Combat | File:line | What happens |
|---|---|---|---|---|
| B7-I01 | 7 / Act 3.5: The Lockdown (Queen Ascendant) | Tyneshia vs front-office tactical security (unnamed guards, riot shields, stun batons) | B7:84-122 | Escort mission, concrete corridors to the main loading bay. Tyneshia parries a baton swing, open-hand throat strike (instant stamina drain); Cannon Cody & Kenji Kaneshiro shatter the shield wall. Combs, barricaded in the production truck, is forced to open the steel doors: Tyneshia axes the server junction box, smoke floods the catwalk, Combs punches the release. Roster escapes into the Georgia night. Setting: arena loading dock / corridors — UNKNOWN |
| B7-I02 | 7 / NG+ Gorilla Position | Tyneshia vs Heath | B7:149-156 | Hallway — Tyneshia open-hand slaps Heath's jaw, his stamina bar drops to zero instantly; she takes the stack of contracts, drops the papers, steps over them. Setting: Gorilla Position / hallway — UNKNOWN |
| B7-I03 | 7 / Act 2: The Boardroom | Tyneshia vs 2 unnamed Alliance enforcers (super heavyweights) | B7:158-187 | Boardroom, mahogany table — Tyneshia smashes a glass pitcher across Enforcer 1's face, drives Enforcer 2 head-first into the flat-screen monitor; then slaps Combs' hand away. Setting: boardroom — UNKNOWN |
| B7-I04 | 7 / Act 2: The Server Farm | Cannon Cody Callahan vs Atlas Vance (Canon) | B7:188-206 | Server farm aisle — Cody cannonball spears Atlas into a server rack, headbutt, launches him spine-first into the main cooling unit; Atlas collapses, laid out. Cody wins the brawl. Setting: server farm — UNKNOWN |
| B7-I05 | 7 / Act 3: The VIP Skybox | Tyneshia vs Onyx | B7:238-259 | VIP Skybox — text: "This is not a wrestling match. This is a battle for the engine rendering priority." (B7:248) Tyneshia grabs Onyx by the collar, forces her against the reinforced glass, shoves her back; Onyx's invincible aura shatters, she dissolves into raw code. Tyneshia wins the confrontation. Setting: VIP skybox — UNKNOWN |

### Book 7 — Non-combat (excluded, noted)

- **Act 2: The Lower Levels (B7:207-237): Tyneshia vs Curtis Bowe** — NOT a
  fight. Curtis is half-taken by the Maime state, reaching for a cast-iron
  skillet; Tyneshia flips the prep table, holds him, anchors him with eye
  contact; the static evaporates. She deletes a boss fight from Bannon's
  timeline by getting there first. No combat.
- **God Mode OS Neural Overlay (B7:1-38):** Combs uploads stamina-drain
  bloatware, Kennedy encrypts the radar map — hacking, not combat. Trap
  Shinobi and Stick-Up leave encrypted data caches — not combat.

---

## RECONCILIATION vs the prior 223-list (`bannon-story-mode-all-matches.md`)

The prior file's Book 5 numbers are explicitly approximate (`~73`, A `~33`,
B `~26`, C `~18` — and those three sum to 77, not 73, so exact deltas
against them are not meaningful). Its tables, counted row by row, list 74
Book 5 identities, of which 71 are fought (see below). This lane's exact
counts are used instead.

### Book 5 — prior tables: 71 fought → this lane: 89 fought (+18)

Prior tables, row by row: M1–M21 = 18 distinct fought (M2 not a match;
M5 = M6 dup; M17 = M19 dup) + X1–X46 = 44 fought (X26 blueprint-only;
X45 joke, not a match) + K1–K4 = 4 + C1–C5 = 5 = **71 fought**.
This lane: **89 fought (A 37, B 20, C 32)** = 71 + 18 new − 0 removed
(the 3 not-fought rows were never in the 71).

**Added — 18 new fought identities (not in the prior tables at all):**
- A (3): Iida vs Ryuji Tatsu (Strong Style, Ch. 27); Stick-Up vs Pablo,
  Mirror Match (Ch. 46); Maime vs Shinobi, CRASH Pt VIII roof (Ch. 37).
- B (1): Coven vs Iron Directorate Patrol, Black Swamp (Ch. 55).
- C (14): Maime vs The Yeti (Ch. 4); Finxsse vs "the debtor", Chainmail vs
  Sombra Negra, Shackle III vs Shackle IV, Iida vs Silver Blade, Shinobi vs
  Machine Tiger 2.0, Maime vs Zero Point — Sunday Core Unlocked show (all
  Ch. 10–11 brand card); Server Crash battle royal (Ch. 18); Fatal 4-Way
  Faction War (Ch. 20); Avalanche & Gridlock "Battle of the Giants" battle
  royal (CRASH Pt VII); Machine Tiger vs Yorkshire Grit, mentioned 5-star
  classic (Ch. 4 aside); Bannon vs The Abstract, gauntlet segment (Ch. 72);
  Survivors vs Machines, Jungle Street Fight (Ch. 93); Bannon vs Ford, Five
  Moves of Doom (Ch. 99).

**Reclassified within the 71 (class moves):**
- B → A (4): King of the Pit R1 Triple X vs Stick-Up (M8), R2 Finxsse vs
  Sam Kennedy (K1), Semi Triple X vs Pablo (K2), Final Triple X vs Finxsse
  (K3). Prior scheme put all tournament matches in B; this lane's scheme
  (1v1, named, type known, no blocker = playable-now) puts 1v1 tournament
  bouts in A.
- B → C (3): Maime vs Scavengers, The Grind (X2 — no finish); Cain & Vain
  vs Hawk & Maroon, Hallway War (M18 — no winner); CRASH Pt V War Games
  (M21 — outcome not stated).
- C → A (3): Maime vs Vandal (X4 — stipulation found: "No items. Fox only",
  B5a:919); Combs vs The Luchador (X13 — stipulation found: Executive
  Match); Shinobi vs Solaris Justice (X16 — stipulation found: Exhibition).
- A → C (2): Luchador vs Berserker, Tables (C3 — prior said "Berserker
  wins"; text declares NO winner, Luchador dies); Gorgon vs Slump Jr. (X32
  — no stipulation stated; debut squash).
- C → not-counted as a match (2): Minotaur vs Hollow Points (M2 — text:
  "It wasn't a match. It was a slaughter."); Triple X vs Moppy (X45 — joke
  bout, "DQ! Moppy wins!"). Both were already excluded from the prior
  fought count in practice; this lane lists them under (i).
- Class check (no change): A 29 → 37 = 29 − C3 − X32 + 7 (B→A 4, C→A 3)
  + 3 new A = 37 ✓ · B 26 → 20 = 26 − 4 (B→A) − 3 (B→C) + 1 new B = 20 ✓ ·
  C 16 → 32 = 16 − 3 (C→A) + 3 (B→C) + 1 (A→C, C3) + 1 (A→C, X32)
  + 14 new C = 32 ✓. (Prior C fought distinct in its tables is 16, not
  `~18`; prior A fought distinct is 29, not `~33`; prior B is 26.)

**Corrections / resolutions (Book 5):**
- M16 Grand Prix Final: prior "Cain taps" — NO tap is stated in the prose
  (B5x:3122-3125 blueprint "Toxin wins narrowly"; B5x:3217 "Winner: Toxin").
- X8 vs X9 (Finxsse vs Chainmail EVP): RESOLVED as two distinct matches,
  both counted — Ch. 14 No DQ / Falls Count Anywhere in the warehouse
  (B5b:1761-1790) vs Ch. 17 JUSTICE Corporate Ladder / Hardcore at the
  Steel Mill (B5b:3768-3780). Prior "owner call" no longer needed.
- K2 King of the Pit semi: blueprint Triple X vs Minotaur vs prose Triple X
  vs Pablo — Minotaur IS Pablo, so this is a naming conflict, not a
  different opponent.
- M7 Krusha P vs Machine Tiger 2.0 (B5b:7303-7377): CONFIRMED A — Krusha
  stands, Tiger retreats in smoke, no pin counted.
- X44 Triple X vs Hall Nighter spar (B5x:1000-1102): CONFIRMED C —
  interrupted by Cain & Vain double chokeslam, no winner.
- Grand Prix discrepancies: Aaron Reiner is NOT in the announced Block A
  list; Vandal is NOT in the announced Block B list; Jean (Block A) and Big
  Cash (Block B) have NO fought Grand Prix match — GAP.
- Ch. 50 revised ending (B5b:7911-7974) is a retelling of the Ch. 47
  Slump & Kennedy vs Techie 1 & 2 execution — counted once.
- Ch. 91 Bannon vs Ford: prior lane called it a standoff only — CORRECTED:
  it IS fought (Ford no-sells, Powerbomb, Five Knuckle Shuffle, Bannon taken
  prisoner); listed as (i) beatdown, Ford dominates.
- B5b:1829 "Bannon vs Maime" is internal monologue / audit, NOT a fight.
- M14/M15 (NWC vs Secret Service; Cain & Vain vs Tank): prior tables list
  them as C but the prior exclusions note names them as not counted. This
  lane counts them as fought (C) — group fight / vehicle fight with a stated
  outcome. Flagged, not silently resolved.

**Book 5 non-match / sparring / announced (this lane, for completeness):**
(g) sparring 5 rounds (Ch. 7 ×4, Ch. 71 El Toro vs Vane); (i) 24 entries
(includes 3 newly itemised from Ch. 60, 2 from Ch. 91, the Ch. 48 Analog
Brawl, and the Ch. 74 Agent Steel beatdown); announced-not-fought 2
(Pablo vs Krusha P; Hall Nighter vs Vain Abel Inferno Match).

### Book 6 — prior 20 rows (A 7, B 10, C 3) → this lane: 19 fought (A 6, B 9, C 4)

- The prior "20 distinct real" INCLUDES the blueprint-only M6 (Rey Fuego vs
  Razor) in its count (its C 3 = M1, M6, M15). This lane excludes
  blueprint-only / announced-not-fought from fought matches: 20 − 1 (M6) =
  19 fought. M21 (Stick-Up vs Abstract) was already excluded by the prior.
- **No new fought match found in Book 6** — confirmed: the prior's "No
  standalone Book 6 match was found that the claimed list missed" still
  holds.
- **Reclassified (2):** Six-Man Slaughter (M7) B → C — no winner stated;
  the Corrupted fleeing with Bad Gal is not a match outcome. Trap Shinobi
  vs Dragon (M14) A → C — no winner stated; leaving Dragon webbed to a
  lamppost is not a pin or submission.
- **New findings (Rumble, no new matches):** Cody Callahan was NEVER
  eliminated — Ch. 25 "Double Elimination" is wrong for him (slipped under
  the bottom rope, dragged under the ring, B6b:2873-2881); Ford's win is
  technically contested. Matador & Maroon eliminations are GAP (vanish
  between Ch. 23 Final Field and Ch. 24 Final 12, no elimination stated).
  #30 conflict: announced as The Guardian, prose #30 is Vain Abel Elias;
  Guardian enters at #40. Winner conflict: Ch. 24 Next Step says Bannon;
  prose winner is Ford — prose governs. Ch. 25 "Final 5" lists 6 (book
  error). Boulder is entrant #41, self-added, not in the draw.
- **Confirmed (i), not matches:** Ch. 6 Red Carpet Rumble; Ch. 28 Public
  Execution (attackers fully named in B6-I04); Ch. 10 bite attacks; Ch. 16
  Monsters vs Ford & Mangle side fight (no outcome).

### Book 7 — prior 0 matches + 1 boss → this lane: 0 matches + 1 boss + 5 (i)

- Boss encounter Bannon vs Onyx (Act 5) confirmed, with exact citations
  (B7:50-69; pinned under a beam B7:67-68). Still NOT a wrestling match.
- 5 (i) entries now itemised: Lockdown (Tyneshia vs security), Heath
  (NG+), Boardroom enforcers, Cody vs Atlas, Skybox Tyneshia vs Onyx.
  Three were noted in passing by the prior file; Lockdown and Heath are new.
- NG+ Six Man Tag revisit confirmed as B3-M29 revisit, not a new match.
- Curtis Bowe Lower Levels confirmed NON-combat (de-escalation, no fight).

---

## TOTALS

### Books 5–7 (this lane)

| Book | Fought | A playable-now | B buildable-chapter | C not-yet | (g) sparring | (i) non-match | Boss | Announced-not-fought |
|---|---|---|---|---|---|---|---|---|
| Book 5 | 89 | 37 | 20 | 32 | 5 rounds | 24 | 0 | 2 |
| Book 6 | 19 | 6 | 9 | 4 | 0 | 4 | 0 | 2 |
| Book 7 | 0 | 0 | 0 | 0 | 0 | 5 | 1 | 0 |
| **Books 5–7** | **108** | **43** | **29** | **36** | **5** | **33** | **1** | **4** |

### Reconciled overall (Books 1–7)

Prior reconciled fought total was ~223 (Bk1 16 + Bk2 15 + Bk3 51 + Bk4 48 +
Bk5 ~73 + Bk6 20 + Bk7 0). Replacing the Book 5–7 figures with this lane's
exact counts, and noting the prior Bk6 20 included the blueprint-only M6:

| Book | Fought | A | B | C |
|---|---|---|---|---|
| Book 1 | 16 | 11 | 1 | 4 |
| Book 2 | 15 | 5 | 9 | 1 |
| Book 3 | 51 | 38 | 10 | 3 |
| Book 4 | 48 | 13 | 35 | 0 |
| Book 5 | 89 | 37 | 20 | 32 |
| Book 6 | 19 | 6 | 9 | 4 |
| Book 7 | 0 | 0 | 0 | 0 |
| **Total** | **238** | **110** | **84** | **44** |

New reconciled fought total: **238** (was ~223). Net change +15 against the
prior's stated ~223: +16 Book 5 (89 vs ~73) and −1 Book 6 (19 vs 20 — the
blueprint-only M6 no longer counted as fought). Against the prior tables
counted row by row (Bk5 71 fought + Bk6 19 fought = 220 for Books 1–7), the
change is +18, all of it Book 5 additions. Prior A/B/C (~107/~91/~29, which
sum to 227, not 223) are superseded by 110/84/44. Book 3 sparring tests (3)
and the Book 7 boss encounter (1) remain outside the fought total, pending
the owner call noted in the prior file.

### Open items for the owner (not decided in this lane)

1. B5-C08 Maime vs Zero Point (Sunday Core Unlocked) — retelling of the
   Ch. 6 sewer match, or a second fight? If a retelling, Book 5 fought is 88.
2. B5-C12 CRASH Pt V War Games — outcome never stated; does the Ch. 37
   roof fight (Maime beats Shinobi) count as the War Games' ending?
3. B7 boss encounter — does it count toward Story Mode at all (prior file's
   open owner call, unchanged)?
4. Book 6 Rumble — Ford's win is technically contested by the Cody loophole
   (Cody never eliminated). Does Story Mode play Ford as winner, or the
   contested finish?
5. Grand Prix block discrepancies (Reiner / Vandal not in the announced
   blocks) and the King of the Pit semi naming (Minotaur = Pablo) — book
   errors to note, not to fix unilaterally.
6. M14/M15 (NWC vs Secret Service; Brothers vs Tank) — counted as fought
   (C) here; the prior file's exclusions note said not counted. Owner call
   if the prior reading is preferred (Book 5 fought would be 87).
