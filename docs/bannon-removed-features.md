# Bannon — Removed WWE 2K features: master research + wiring plan

- Date: 2026-11-22
- Owner question: what was the last 2K game where you could do the finishers off the ladders and off the cage and do all those extra things that everyone complains they took out — go look up and research all the stuff people complain that got taken out and removed, go pull it from all those games and wire it up like all the last games that they were in.
- Method: three parallel research lanes (web search + files in hand), each with a "no invented last-game claim" rule. Lane files:
  - `~/workspace/bannon-removed-features-ladder-cage.md` — ladder/cage/high spots (17 features)
  - `~/workspace/bannon-removed-features-gameplay.md` — gameplay systems (18 features)
  - `~/workspace/bannon-removed-features-modes.md` — modes / match types / presentation (34 features)
- Total researched: **~69 features**. Status key: **REMOVED** = gone from 2K25/2K26 · **RETURNED** = was removed, is back · **STILL IN** = never removed (complaint is depth/gating, not absence) · **REDUCED** = present but stripped down.

## 0. Headline corrections — read first, the premise is partly wrong

1. **The big cut line is WWE 2K22 (2022), not 2K20.** 2K22 removed in one pass: the OMG Moments system, stamina meter, reversal stocks, chain wrestling, working holds, chase submission (as default), timed pin (as default), buff Abilities, backstage OMGs, Create-A-Finisher's ability layer. Several have since returned.
2. **CORRECTED 2026-11-22 (owner) — "finishers off the cage were NEVER removed" was wrong as stated.**
   What survived in 2K is the SPOT, not the freedom. Off a steel-cage top and off an Elimination
   Chamber pod, 2K forces a generic body splash on the attack button — you do NOT get to pick
   your finisher, you do NOT get a Swanton. Off HIAC cell top it is whatever move is on that
   attack button; the Ledge Finisher is a narrow per-wrestler R2+X prompt at the edge, not free
   choice. HIAC cell-top finisher *moves* and throws off the cell are verified in 2K22–2K25, but
   that is not the same as freely choosing YOUR finisher from those spots. The freedom to do
   your finisher (Swanton etc.) off cage top / Chamber pod / cell top is what Bannon must wire.
   (2K19 controls: Dive From Chamber / Pod / Cell are all the attack button, X/Square; 2K17
   skills Steel Cage Daredevil / Elimination Chamber Daredevil are diving attacks, not finisher
   slots.)
3. **The OMG Moments *system* died with WWE 2K20 (2019)** — label, Skills/Abilities assignment screen, finisher-cost gate, 37 OMGs. Most individual OMG *moves* survived 2K22+ as ordinary/universal moves.
4. **The genuinely removed-then-returned one is the diving finisher off a ladder** (Frog Splash / Swanton / Super Stomp / RKO off the ladder, incl. through a table). In 2K15–2K20, **absent 2K22–2K24, returned in WWE 2K25**. This is the #1 item on the owner's list.
5. **The genuinely removed-and-never-returned one (as a finisher) is the Break-Out Finisher** — throw the opponent through the steel-cage wall for an instant cage win. Last in **WWE 2K20**; cage walls can still break in 2K25, but by accumulated damage, not a finisher instant-win. This is the #2 item.
6. **Most of the modes complaint list is no longer removed.** As of WWE 2K26 (13 Mar 2026, 33 match types): Casket, Ambulance, Special Referee, Gauntlet restored in 2K24; Universe Promos in 2K25; I Quit, Inferno, 3 Stages of Hell in 2K26; Advanced Entrances in 2K23. For restored items the best source is the **2K26 files already in the Bannon repo**, not an old disc.
7. **Several complained-about systems were never removed** — carry, dragging, crowd/backstage brawling, interference, blood, weight detection, taunts are all still in 2K26; the complaint is depth/gating.
8. **No deep injury system ever existed in 2K to recover.** Do not claim one was removed — build it (Wrestling Empire's health/pain/injury model, in hand, is the reference).

## 1. Master table — every feature, last game, status

### 1a. Ladder / cage / high spots (from the ladder-cage lane)

| # | Feature | Last game (best-supported) | Status |
|---|---|---|---|
| L1 | OMG Moments system (label, Skills/Abilities, finisher-cost gate; 37 in 2K20) | **2K20 (2019)** | REMOVED in 2K22 |
| L2 | Diving finisher OFF ladder (Frog Splash/Swanton/Super Stomp/RKO off ladder, incl. through table) | **2K20** — gap 2K22–24 — **RETURNED 2K25** | RETURNED (2K25 form is the wire target) |
| L3 | Ladder Finisher — paired finisher on the ladder (RKO 3, AA 5, Rock Bottom 3…) | 2K20 as OMG; verified present **2K25** | STILL IN |
| L4 | Ladder Daredevil / Ladder Jumper (non-finisher dives, run-up ladder dive to ringside) | 2K20 as skill; verified **2K25** | STILL IN |
| L5 | Ladder bridge + Ladder Bridge Powerbomb | Bridge verified 2K25; Powerbomb verified 2K23 (2K24/25 by name unverified) | STILL IN through 2K23 |
| L6 | **Break-Out Finisher** (throw opp. through steel-cage wall = instant cage win, 2 finishers) | **2K20** | **REMOVED, never returned as a finisher** |
| L7 | Escape Artist (slam opp. through HIAC wall, finisher) | 2K20 as OMG; verified **2K24** | STILL IN (de-labelled) |
| L8 | Finisher / throw off top of HIAC, incl. through announce table (Ledge Finisher) | 2K20 as OMG; verified **2K25** | STILL IN — never left |
| L9 | Dive off cell/cage (Nosebleed Daredevil); put opp. through cell roof | Dive verified 2K25; roof verified 2K22 (+ damage variant 2K24) | STILL IN |
| L10 | Steel cage climb / fight on top / dive / push off | Climb/dive verified 2K23; cage-top *finisher* throw unverified beyond 2K20 | Gap flagged, not a proven removal |
| L11 | Cage escape (door minigame / climb out) | 2K26 registry has ClimbOutOfTheCage / ForceOutOfTheCage | STILL IN (method changed in 2K19) |
| L12 | WarGames cage dive / throw-off to win | Debut **2K23** | STILL IN — new spot to wire, not a restoration |
| L13 | Through the Table (announce table finisher); Table Finisher | 2K20 as OMG; verified **2K23** (2K24/25 by name unverified) | STILL IN through 2K23 |
| L14 | Outside / Apron Superplex (through table if placed) | 2K20 as OMG; verified **2K23** | STILL IN through 2K23 |
| L15 | Ring Breaker (super-heavyweight superplex breaks ring, KO) | 2K20 (3 finishers); verified 2K23, de-gated in 2K22 | STILL IN |
| L16 | Pod People (spear through Chamber pod) | 2K20 as OMG; verified **2K23** | STILL IN through 2K23 |
| L17 | Coast to Coast; Catching Finisher (RKO outta nowhere) | 2K20 as OMG; verified **2K23** | STILL IN through 2K23 |
| L18 | Steel Cage Superplex (pre-2K19 cage finisher) | **2K18 (2017)** | REMOVED — replaced by Break-Out Finisher in 2K19 |
| L19 | "Cell Breaker" OMG (HIAC wall break as a named OMG) | **2K18 (2017)** | REMOVED in 2K19, replaced by damage-based wall breaking |
| L20 | Backstage OMG Moments (Locker Powerbomb, Office Table Powerbomb/DDT, Breaker Box Spear, TV Monitor Spear, Car Finisher, Triple Powerbomb, King of Swing, etc.) | **2K20** | REMOVED in 2K22 (old backstage rebuilt) |

### 1b. Gameplay systems (from the gameplay lane)

| # | Feature | Last game (best-supported) | Status |
|---|---|---|---|
| G1 | Chain wrestling / chain grappling | **2K25 RETURNED** (also 2K26); last before removal **2K19** | RETURNED — wire, don't recover |
| G2 | Carry system (4 positions: Cradle / Powerbomb / Fireman's / On-The-Shoulder) | **2K26** | STILL IN |
| G3 | Limb targeting (aimed grapples: head/arms/legs) | **2K20** as a dedicated input; survival in 2K22+ unconfirmed | REDUCED / probably removed |
| G4 | Body-part damage HUD (coloured body diagram) | **SvR 2009** (removed in SvR 2010) | REMOVED — rebuild, no source in hand |
| G5 | Comeback / fighting spirit (full Ability version) | **2K20**; survives as 1-slot Payback in 2K26, 1v1-gated | REDUCED |
| G6 | OMG Moments (system) — see L1 | **2K20** | REMOVED as system |
| G7 | Dragging opponents / dragging to corner | **2K26** | STILL IN |
| G8 | Rope break / ring-out depth — crawl-to-ropes | **2K14** functional; crawl-pin animations last 2K20 | Depth REMOVED |
| G9 | Rope break depth — dirty pins / ref-may-not-see rope breaks | **2K16**; persistence past 2K16 UNVERIFIED | UNVERIFIED |
| G10 | Stamina (strict meter) | **2K20**; returned stamina-tied (reversals) in **2K26** | RETURNED (new form) |
| G11 | Reversal stocks (+ Major Reversal costs 2) | **2K20** | REMOVED (infinite timed + Breakers since 2K22; stamina-tied in 2K26) |
| G12 | Submission minigame — chase (cat-and-mouse) as default | **2K20** as default; button-mash default since 2K22, chase as option | REDUCED to option |
| G13 | Pin minigame — timed as default | **2K20** as default; timed option survives (new variant 2K23) | REDUCED to option |
| G14 | Taunt-to-buff (Speed / Adrenaline / Tank buff Abilities) | **2K20**; taunts + Wake Up Taunt still in | Buffs REMOVED |
| G15 | Weapon physics | **2K26** (overhauled 2K22) | STILL IN (better) |
| G16 | Weapon grapples / weapon finishers (chair-on-head grapples, Conchairto) | **UNVERIFIED** — absent in 2K23, present SvR 2011-era | REMOVED, last game unknown |
| G17 | Crowd / backstage brawling | **2K26** (returned 2K17, new area 2K22, expanded 2K25) | STILL IN |
| G18 | Double-team / tag finishers (free-form) | Free-form + team OMGs last **2K20**; corner version in 2K26 (only 7/38 teams had one in 2K22) | REDUCED |
| G19 | Interference / run-ins | **2K26** (Run-In Payback; Bloodline Rules 6 run-ins in 2K25) | STILL IN (gated) |
| G20 | Blood | **2K26** (women bleed first in 2K25) | STILL IN (expanded) |
| G21 | Injury depth | **Never verified in any 2K game** | NEVER HAD — build |
| G22 | Weight detection (heavy vs cruiser gating) | **2K26** as Sim/Arcade setting; trusted version fans cite is SvR 2007 | STILL IN but WEAK (sigs/finishers bypass it) |

### 1c. Match types, modes, presentation (from the modes lane)

| # | Feature | Last game (verified) | Status in 2K26 |
|---|---|---|---|
| M1 | Special Guest Referee | 2K14 | RESTORED 2K24 |
| M2 | Inferno | 2K14 | RESTORED 2K26 |
| M3 | Buried Alive | SvR 2008 full; Showcase-only 2K16 | **STILL REMOVED** |
| M4 | Casket | WWE '12 full; Showcase-only 2K15 | RESTORED 2K24 |
| M5 | Ambulance | SvR 2010 DS | RESTORED 2K24 |
| M6 | I Quit | 2K14 | RESTORED 2K26 |
| M7 | Handicap depth | Removed next-gen 2K15; back 2K16 | PRESENT |
| M8 | Gauntlet / Slobber Knocker | Both 2K14 | Gauntlet RESTORED 2K24; **Slobber Knocker STILL REMOVED** |
| M9 | 3 Stages of Hell | SvR 2006; Showcase-only 2K15 | RESTORED 2K26 |
| M10 | Last Man Standing variants | In 2K26, 1v1 only | PRESENT, narrow |
| M11 | Championship Scramble | WWE '13 (removed in 2K14) | **STILL REMOVED** |
| M12 | Steel Cage escape variants (door+climb+pin/sub) | — | RESTORED 2K26 |
| M13 | First Blood | 2K14 via Match Creator | **STILL REMOVED** |
| M14 | Lumberjack | SvR era; absent since ≥2K16 | **STILL REMOVED** (exact last year unverified) |
| M15 | Road To WrestleMania | WWE '12 (2011) | **STILL REMOVED** |
| M16 | Showcase older formats (Attitude Era / 30 Years / Defeat The Streak) | WWE '13 / 2K14 | Formats STILL REMOVED (Showcase itself present) |
| M17 | Universe depth (intros, draft, interference, momentum) | Intros absent 2K24–25; draft cut 2K18; interference cut 2K15 | PARTIAL — promos back 2K25, rest STILL REMOVED |
| M18 | MyCareer depth (free-roam, morality, own name) | 2K18 | **STILL REMOVED** (MyRise is a different fixed-story mode) |
| M19 | Original GM Mode (SvR 2006–08) | SvR 2008 | PARTIAL — MyGM present since 2K22, original depth STILL REMOVED |
| M20 | Create-A-Story / Story Designer | 2K14 | **STILL REMOVED** |
| M21 | Create-A-Finisher | 2K14 (conflict: one source says 2K20 — best-supported 2K14) | **STILL REMOVED** |
| M22 | Advanced Create-An-Entrance | Cut only in 2K22 | RESTORED 2K23 |
| M23 | Create-A-Move-Set depth (Abilities/Skills/OMG) | 2K20 | PARTIAL — editor present, ability layer gone |
| M24 | 2K Towers | 2K20 | **STILL REMOVED** (format survives in MyFaction Towers) |
| M25 | Create-A-Titantron | WWE '13 (removed in 2K14) | **STILL REMOVED** as a creator (movie *selection* exists) |
| M26 | Custom music / custom soundtracks | 2K14 | **STILL REMOVED** officially (PC `.pck`/`.wem` mod swap only) |
| M27 | Commentary depth (3-man booth, JR/Lawler) | 2K16 | **STILL REMOVED** (Lawler out of 2K25) |
| M28 | Crowd chants | — | NOT VERIFIED — no source found; do not claim |
| M29 | Create-An-Arena depth | Old method 2K14; back 2K16 | PRESENT — pull both eras' depth |
| M30 | Championship customisation (40 belts in 2K14) | Cut next-gen 2K15; back 2K16; launch-gap 2K20 | PRESENT — pull 2K14 depth |
| M31 | DLC / Community Creations | Servers sunset: 2K22 Jan 2024, 2K23 Jan 2025, 2K24 31 Mar 2026, 2K25 31 Mar 2027 | LIVE-SERVICE — cannot be pulled; Bannon needs an offline equivalent |
| M32 | Match Creator (custom rules builder) | 2K14 | **STILL REMOVED** as a builder (per-match toggles exist in 2K26) |
| M33 | Create-A-Show | Cut next-gen 2K15; back 2K16 | PRESENT |
| M34 | Create-A-Video / Highlight Reel | Absent since ≥2K16 | **STILL REMOVED** (exact last year unverified) |

## 2. The genuinely-removed list (what Bannon actually has to restore)

Everything else is either still in 2K26 (wire the 2K26 form), returned (wire the returned form), or a depth/gating fix. The true restoration list:

**High spots (wire first):**
1. Diving finisher off a ladder — last 2K20, back in 2K25. Wire the **2K25 form**.
2. Break-Out Finisher (cage-wall throw = instant cage win) — last 2K20, never returned.
3. Backstage OMG Moments — last 2K20, gone with the old backstage.
4. Steel Cage Superplex / "Cell Breaker" OMG — last 2K18 (superseded, then removed).

**Gameplay systems:**
5. Reversal stocks (+ Major Reversal) — last 2K20. Offer as an option alongside timed reversals.
6. Limb targeting input — last 2K20 (survival in 2K22+ unconfirmed — live check first).
7. Buff Abilities (Speed / Adrenaline / Tank) — last 2K20. Adrenaline Buff first — it gates lifting (deadlift alley-oop work).
8. Body-part damage HUD — last SvR 2009. Rebuild as UI + per-limb damage accumulators.
9. Crawl-to-ropes in submissions — last functional 2K14; crawl-pin animations last 2K20.
10. Chase submission minigame + timed pin minigame as defaults — last 2K20 (both survive as options in 2K22+; Bannon should offer both).
11. Free-form double-teams + team OMGs (Unicorn Stampede, Shield Triple Powerbomb) — last 2K20.
12. Weapon grapples / weapon finishers — removed, exact last game UNVERIFIED (absent 2K23, present SvR 2011-era; check 2K19/2K20 move lists).

**Match types:**
13. Buried Alive — last full SvR 2008; Showcase-only 2K16. Most-requested still-missing match.
14. Championship Scramble — last WWE '13.
15. First Blood — last 2K14 via Match Creator (standalone vs craftable not pinned).
16. Lumberjack — SvR era, exact last year unverified.
17. Slobber Knocker (survival, one health bar) — last 2K14 (Gauntlet itself restored 2K24 — do not conflate).

**Modes:**
18. Road To WrestleMania — last WWE '12. Fold its structure (per-superstar branching arcs, backstage roaming, mini-quests) into Bannon Story Mode, not a separate mode.
19. Showcase older formats (Attitude Era / 30 Years / Defeat The Streak) — WWE '13 / 2K14.
20. Create-A-Story / Story Designer — last 2K14. Most-requested still-missing mode; build on 2K26's 167 `UNI_Action` story actions.
21. Create-A-Finisher — last 2K14. Chain up to 10 animations; cheap once Bannon's decoded clips are wired.
22. Original GM Mode depth — last SvR 2008 (MyGM present but stripped).
23. MyCareer depth (free-roam hub, morality meter, own-name career, 15-year sim) — last 2K18.
24. 2K Towers — last 2K20 (format survives in MyFaction Towers).
25. Universe depth still missing: show intros, draft, match interference to start rivalries, momentum choice.

**Presentation:**
26. Create-A-Titantron — last WWE '13.
27. Custom music / custom soundtracks — last 2K14 (PC `.pck`/`.wem` swap is the working model; Bannon should ship its own music import).
28. Commentary depth (era teams, 3-man booth, JR/Lawler) — last 2K16.
29. Match Creator (full custom-rules builder) — last 2K14.
30. Create-A-Video / Highlight Reel — absent since ≥2K16, exact last year unverified.
31. DLC / Community Creations — cannot be pulled (servers dead); Bannon must build an offline equivalent.

## 3. Where the files live / closest source in hand

**In hand now — use first:**
- **2K26 in the Bannon repo** covers every restored item: 33-type match registry + brick (PR #174, definition-only), 89-file Punk Showcase shell, 167 Universe story actions, 37 arena profiles / 88 PropsSets, MyGM tables (undecoded), 97 clips landed / 169 decoded / 4,829 in banks.
- **2K26 Options schema** (`K26_SETTINGS_SCHEMA`) lists weight detection, stamina, minigames, chain wrestling, rope break, blood — schema only, no engine consumer in Bannon (PR #170). Wiring targets, not file pulls.
- **2K16 PC recomp** (`bannon-sdks/wwe2k/wwe2k16-pc`) — best single source for the removed sim systems: reversal stocks, working holds, chase sub + timed pin minigames, Comeback ability, dirty pins / ref-vision, buff Abilities, Showcase-only Buried Alive, JR/Lawler commentary.
- **2K14 recomp** (`bannon-sdks-free/wwe2k/wwe2k14-recomp`) — chain grappling, limb targeting, crawl-to-ropes, Slobber Knocker, First Blood, Match Creator, Create-A-Story, Create-A-Finisher, 2K14 arena/championship depth.
- **Wrestling Empire decompiled C#** (repo, PR #140 open) — limb damage, pain 0–10, reversal-hold strength, DQ-witness rule, referee bias, pin/count-out ticks; reference for injury depth + weight resolver.
- **VPW2 / AKI recomps** (GPL-3.0) — grapple engine, rule matrix (Ring Out 10/20, Rope Break, Blood/Ref Stop, Interference, TKO).
- **Def Jam FFNY recomp** (GPL-3.0) — crowd/environment as weapons; design reference for crowd fighting depth.
- **Urban Reign recomp** — partner commands + double-team grapples; design reference for free-form double-teams.
- **HIAC 2009 `.cak`** (`bannon-mods/hell-in-a-cell-2009.zip`, 71.3 MB) + **TLC 2009 `.cak`** (`tlc-2009-ses.zip`, 149 MB) — in hand, unextracted. Chamber mesh NOT in hand (`og-elimination-chamber-fixed.zip` is a 1.7 KB HTML file, not a zip); Rev Free Pack Chamber `.cak` is next in the CAK lane.
- **Table GLB** `0005_table.glb` in hand (`~/workspace/bannon-weapons-glb/glb/`); announce-table `.mcd`s are paths only, not files.

**NOT in hand — must be acquired (owner's own copies; no pirated copies sought):**
- **WWE 2K19** — the last full version of most removed systems (chain wrestling, limb targeting, reversal stocks, OMG system, stamina, Comeback ability, weapon grapples/finishers). No dump in hand (only a texture-hunt doc). **Single highest-value acquisition for this lane.**
- WWE 2K20 / 2K25 — exact OMG-era clips (2K20) and the ladder-finisher return (2K25). No files in hand.
- WWE '12 / '13, SvR 2006–08, 2K15–2K18 full files — for Buried Alive, Scramble, Lumberjack, RTWM, Attitude Era, GM Mode depth, MyCareer depth. Recomps in §3 are the legal lead for 2K14/2K16; the rest come from the owner's own discs/installs.
- **No ladder/cage finisher clip is in hand yet.** Cheapest route: clip-name search in the 2K26 banks (4,829 clips — search `Ladder*`, `Cage*`, `Cell*`, `Chamber*`, `OMG*`, `Dive*`, `Superplex*`, `Bridge*` in the bank manifests; decode hits). If 2K26 kept the 2K25 ladder-finisher return, the clips are there, undecoded.

## 4. Wiring plan (priority order)

1. **Clip-name search in the 2K26 banks** for ladder/cage/cell/chamber/OMG names; decode hits. Cheapest source — already in hand in bank form.
2. **Decode `MatchCreatorTables.jsfb`** (73,280 B, Tier 0, undecoded) — unlocks rule values for every restored match type at once + the Match Creator builder. One job, ~10 features.
3. **Build the two genuine ladder/cage removals first:** diving ladder finisher (2K25 form) and Break-Out Finisher (2K20 form, 2-finisher cost, instant cage win). Then the survivors Bannon still lacks live: ladder climb+grab win check, cage-escape win checks, cell-top finisher/throw, ladder-bridge powerbomb, Pod People.
4. **Wire from the 2K16 recomp now:** reversal stocks + Major Reversal (as an option), working holds / stamina regen, chase submission + timed pin minigames (as options), Comeback ability, dirty pins / ref-vision rope breaks, buff Abilities (Adrenaline Buff first — gates lifting).
5. **Wire the stored-only 2K26 Options rows to real consumers:** blood, weight detection, stamina mode, pin/submission minigames, chain wrestling, rope break.
6. **Buried Alive** — reuse the 2K26 Casket win-check skeleton + gravesite/backhoe dressing.
7. **Create-A-Story on the 167-action Universe registry** — also powers Bannon Story Mode tooling.
8. **Create-A-Finisher on the decoded-clip library** — chains 10 animations; cheap once clips are wired.
9. **Championship Scramble + Slobber Knocker** — timer/survival formats, no new geometry; need old-game rules.
10. **Universe show intros + draft** — Bannon-original rebuild (no 2K26 file exists for either).
11. **Road To WrestleMania structure** — fold into Bannon Story Mode as per-superstar branching arcs.
12. **Acquire 2K19** (owner's own copy) — covers most of the remaining removed systems in one pull.
13. **Build, don't recover:** body-part damage HUD, injury depth (never existed in 2K), weight-detection enforcement (setting exists; signatures/finishers bypass it), offline Community Creations.

## 5. Conflicts / unverified — do not present as fact

- "Ladder finisher" means two different moves (paired on-ladder grapple, present 2K22–2K25, vs diving finisher off the ladder, gone 2K22–24, back 2K25). Collapsing them causes the online removed/not-removed argument.
- Swanton-through-table dispute: a 2025 post claiming 2K20 was the last game was heavily disputed; best-supported reading is basic dive survived, finisher-gated dive did not until 2K25.
- 2K24 status by name unverified for: paired Ladder Finisher, Table Finisher, Through the Table, Outside/Apron Superplex, Ring Breaker, Pod People, Coast to Coast, Catching Finisher. No removal reported for any — do not present as removed.
- Weapon grapples/finishers: exact last 2K title unverified (absent 2K23, present SvR 2011-era).
- Limb-target input survival in 2K22+ unconfirmed — needs a live 2K26 controls check.
- Dirty pins / ref-vision persistence past 2K16 unverified.
- Weight detection: community split on whether Simulation mode works in 2K22/23 — needs a live test (cruiserweight vs super heavyweight, signatures included).
- Comeback in multi-man in 2K26: was the 2K22 gap fixed? Unverified.
- Create-A-Finisher removal year: TheGamer says 2K20; weight of sources says 2K15, last in 2K14. Best-supported: 2K14.
- Casket last game: WWE '12 (full) vs 2K15 (Showcase-only). Best-supported: full selectable WWE '12; Showcase-only 2K15.
- First Blood in 2K14: standalone vs Match-Creator-only — not pinned.
- Lumberjack, Highlight Reel / Create-A-Video, multi-man LMS variants, crowd chants: no source pins a last game. Do not claim one.
- MyGM remaining gaps vs SvR GM Mode: comparison table not read line-by-line; only verified gaps claimed.
- 2K26 commentary booth lineup / belt count / MyRise file inventory: not verified — check the repo before citing.

## 6. Sources (lane files carry full URL lists)

- SmackDown Hotel — 2K19/2K20 Skills & OMG Moments lists; 2K22 "What Happened to Abilities, Skills & OMG Moments"; 2K23 OMG Moments; 2K26 match types.
- GameRant — 2K25 ladder-match guide; 2K25 barricade guide; 2K24 best finishers; 2K23 WarGames guide; 2K22/2K23/2K25 controls and realism guides.
- Bleacher Report / Press-Start / GameScreed — 2K25 ladder-finisher return.
- Dexerto / CharlieIntel — 2K24 HIAC escape/climb/throw guides.
- Operation Sports — Jinks interview: chain wrestling returns in 2K25.
- VGC — 2K26 review: reversal stocks in 2K20, infinite timed in 2K22–25, stamina-tied reversals in 2K26.
- WWE 2K20 official manual (cdn.2kgames.com) — limb target, momentum/taunts, buff Abilities, submission/pin options.
- Wikipedia — WWE 2K series: body-damage HUD removed SvR 2010; stamina disabled SvR 2008, revived 2K16; weight detection in WWE '13; RTWM / Attitude Era / GM Mode histories.
- Workspace: `bannon-other-wrestling-games-survey.md`, `bannon-gap-2k26.md`, `bannon-gap-other-games.md`, `bannon-matchtypes-bannon-inventory.md`, `bannon-2k26-show-universe-island.md`, `bannon-story-mode.md`, `bannon-story-mode-showcase-base.md`, `bannon-predecoded-inventory.md`.
