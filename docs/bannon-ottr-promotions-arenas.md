# Bannon — Off The Top Rope books → arenas & shows

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: GitHub read tools only. No local clone, no code changes.
- Sources: `canon/00_cast_and_world.md`, `canon/01_book1_life_in_limbo.md`,
  `canon/02_book2_structural_collapse.md`, `canon/03_book3_war_of_warped_corruption.md`,
  `canon/04_book4_core_unlocked.md`, `canon/05a_book5_level99_part1.md`,
  `canon/05b_book5_level99_part2.md`, `canon/06_book6_kayfabe_is_real.md`,
  `docs/arenas/ARENA_CATALOG.md`, `tools/arenas/export_web_arenas.cjs`,
  `docs/model-mapping/canon-sweep/resweep/STREAM1_NEW_FINDS.md`,
  `docs/model-mapping/canon-sweep/RESWEEP_REPORT.md`,
  `unreal/Content/Data/Arenas/modhunt_six_sided_ring.json`,
  `assets/reference/defjam-vendetta-recomp/six-sided-ring/ATTRIBUTION.md`,
  `start-autonomous-agent.ts` (12-file book/lore list).
- Status labels: **exists** (arena JSON in repo), **canon-only** (in canon docs,
  no arena JSON), **gap** (no book specification — owner decision needed).
  Nothing in this file is invented: where the books don't specify a ring,
  arena, or show name, it says so.

## 1. How many books — 6 or 7?

**Seven.** The canon summaries in `canon/` cover Books 1–6, which is why "6-book"
appears everywhere (OTTR STORY GRAPH, "6-book chapter→beat→match"). But a
**Book 7 exists**: the full-book re-sweep lane (2026-11-20,
`docs/model-mapping/canon-sweep/resweep/STREAM1_NEW_FINDS.md`) read it in full —
259 lines — and cites it for Curtis Bowe's "feral butcher gimmick" and Nikolai
Petrenko ("breathing his own air", an ally saved from the feral state).

- Book 7 has **no `canon/*.md` summary** and its filename/title could not be
  recovered from the repo by search — the re-sweep cites it only as "Book 7".
  Gap: locate/name the Book 7 file and write its canon summary before building
  its arena/show.
- The 12 Bannon Book and Lore files listed in `start-autonomous-agent.ts` are
  the 6 numbered books (Book 4 in 2 parts, Book 5 in 3 files) + cast file +
  world-builder file + a mocap prompt. Book 7 is not in that list either.
- Book 6's own summary notes its Pt 1 file is **incomplete** (ends after
  Chapter 7, "Next Step: Chapter 8" teaser never written); the Pt 2 file and
  the 05b summary carry the story through Chapter 100, the series finale.
- Book 4's own internal "Master Summary" labels its arc "END OF BOOK 3: THE
  ISLAND ARC" despite the files being named Book 4 — a continuity discrepancy
  flagged in `canon/04_book4_core_unlocked.md`, not resolved.

Book list as documented:

| Book | Title | Canon summary | Source files |
|---|---|---|---|
| 1 | Life In Limbo | `canon/01_book1_life_in_limbo.md` | `Off The Top Rope_ Life In Limbo Book 1.txt` (~2,675 lines, Ch. 1–23) |
| 2 | The Structural Collapse & The Tower of Babel | `canon/02_book2_structural_collapse.md` | `Off The Top Rope Book 2_ ... .txt` (2,164 lines) |
| 3 | The War of Warped Corruption | `canon/03_book3_war_of_warped_corruption.md` | `Off The Top Rope Book 3_ ... .txt` (2,966 lines + 769 final chapters) |
| 4 | Core Unlocked (Parts 1 & 2) | `canon/04_book4_core_unlocked.md` | `Off The Top Rope Book 4_ Core Unlocked.txt` + `pt 2.txt` |
| 5 | Level 99 (Parts 1 & 2) | `canon/05a_book5_level99_part1.md`, `canon/05b_book5_level99_part2.md` | `Book 5_ Level 99.txt` (1,912) + `(1)` variant (8,421) + `Pt. 2.txt` (5,783) |
| 6 | Kayfabe Is Real — Hollywood, Heaven, and Hell | `canon/06_book6_kayfabe_is_real.md` | `Book 6_ Kayfabe Is Real ... .txt` Pt 1 (1,037) + Pt 2 (3,083) |
| 7 | Title unknown | **none** | 259-line file, read in full 2026-11-20; filename/title not recoverable by search |

## 2. The six-sided ring question — answered first

**No OTTR promotion or faction is documented anywhere in the books or canon
summaries as using a six-sided ring.** That is a search result, not an omission:
"six-sided / six sided / hexagon" hits in the repo are only about Bannon's own
rings (below), never about a book promotion.

What six-sided rings exist in the repo:

1. **`unreal/Content/Data/Arenas/modhunt_six_sided_ring.json` — exists.**
   "Six-Sided Ring (Bannon Original)", `promotionKey: BANNON`, tagline
   "SIX-SIDED RING - TNA-STYLE HEXAGON", accent `#ff7a1a`, Arena shell, capacity
   8,000. Bannon-original hexagon built 2026-11-19 (mod-content-hunt lane) from
   published TNA dimensions: 18 ft corner-to-corner inside the ropes
   (548.64 cm), 9 ft (274.3 cm) per side, 6 posts, 3 ropes at 20/38/56 in,
   mat 40 in above the floor. GLB: `sixsided_ring.glb`
   (`assets/reference/modhunt/glb/rings/build_sixsided_ring.py`, 6 meshes,
   864 tris). It is **not tied to any OTTR promotion** — it is a Bannon-brand
   ring. The lane note says no WWE 2K26 six-sided ring mod file existed
   anywhere public at that search (Pro Wrestling Mods 9,355 mods, smacktalks,
   Nexus, GameBanana, ModDB, YouTube).
2. **Def Jam Vendetta recomp — `assets/reference/defjam-vendetta-recomp/six-sided-ring/`,
   GPL-3.0.** "THE FACE CLUB SIX SIDES" from the jcsix694 clean-room recomp of
   Def Jam Vendetta (PS2, 2003, AKI engine). `arena.json` parameters
   (sides 6, rope distance 35, mat height 10.5, rope heights 24.1/19.3/14.5,
   decimetres), hexagon math ported from `vendetta_ring.cpp`. Wired as
   `FACE_CLUB_6` (base, bigger — 7.0 m across the flats, matching Bannon's deck
   width); Bannon's own ring stays as `SIXSIDED_BANNON` (fallback/custom
   variant), via the `BANNON_CREATE_ARENA_2K26` brick. Future work noted in
   the attribution: pull authentic TNA geometry from the TNA iMPACT! PS2 ISO
   on the Oracle VM once the disk freeze lifts.

The only ring-style facts the books DO specify:

- **The Pit — steel cable ropes.** Book 5: "Round 1: Triple X Pedigree onto
  the steel cable ropes" (`canon/05a:83`). `canon_the_pit.json` records this.
- **War Games, Book 4 — two rings, one cage.** The 50-person "War Games"
  Tournament Turmoil on the Tower roof is fought across two rings inside one
  cage (Warden Jack Slade's stipulation).
- **VOID DOJO — no ropes, no posts.** Bare elevated deck, floating emissive
  cubes instead of a crowd (`docs/arenas/ARENA_CATALOG.md`).
- **OCTAGON — a cage, not a ring.** 914.4 cm octagon; Jager's teenage MMA cage
  fights (`canon/05a:12`).
- **Lucha is the obvious *candidate* for six-sided, but it is NOT documented.**
  LUCHA's real-world parallel is AAA/CMLL, and AAA really does use a
  six-sided ring — but the books never say Lucha Eternal / El Jefe's Temple
  uses one. Assigning it would be inventing. **Owner decision needed:** which
  promotion(s), if any, get the six-sided ring. The safe default is the
  existing one: a Bannon-brand six-sided ring available in the creator, not
  forced onto any book promotion.

## 3. Promotions — the master list

From `canon/00_cast_and_world.md` World Rules + the per-book summaries.
Promotions are the companies; factions are the groups inside/around them (§4).

| # | Promotion | Owner / head | Books | Arena JSON (exists) | Ring | Accent |
|---|---|---|---|---|---|---|
| 1 | **AWE** — Apex Wrestling Entertainment (also "American Wrestling Establishment" in one pass) | Edwin J. Kennedy, CEO | 1–6 | `awe.json` | FourSided 20 ft (609.6 cm) | `#ffcc33` |
| 2 | **JPCW** — Japan Proresu Championship Wrestling ("Global Network") | Stan "Honey" Combs | 1–6 | `jpcw.json` | FourSided 20 ft | `#33ccff` |
| 3 | **NWC** | The Vandal + Cassian Thorne | 3, 5 | `nwc.json` | FourSided 18 ft (548.6 cm) | `#22ff88` |
| 4 | **The Core** — Bannon's promotion, founded Bk 3, launches Bk 4 | Bannon (Marquis) | 3–6 | `bannon.json` | FourSided 20 ft | `#ff7a1a` |
| 5 | **BUC** — Bannon Underground Championship (Maime's "Underground") | Bannon / Maime | 5 | `buc.json` | FourSided 20 ft | `#ffcf33` |
| 6 | **Lucha Libre circuit** — El Jefe's underground lucha arena / Temple | El Jefe | 1–3, 6 | `lucha.json` | FourSided 20 ft | `#e67e22` |
| 7 | **Rising Sun Circuit** — Strong Style (Masato Iida "The Shogun") | — | 5 | `rising.json` | FourSided 20 ft | `#ff3b3b` |
| 8 | **The Pit** — Jack Slade's Territory-Era promotion, Industrial Zone Sector 3 | Jack Slade | 5 | `canon_the_pit.json` (canon-only, **not in web build**) | FourSided 18 ft, **steel cable ropes** | `#c0392b` |
| 9 | **Octagon League** — MMA cage (Jager's teenage cage fights) | — | 5 | `octagon.json` | **Octagon cage** 914.4 cm | `#11cfff` |
| 10 | **Iron Dojo** — Samurai Temple dojo, Territory Era | — | 5 | `irondojo.json` | FourSided 18 ft | `#8895a5` |
| 11 | **Hollywood** — The Hollywood Wars / Mainland | The Boulder / Hollywood power players | 5b, 6 | `hollywood.json` | FourSided 20 ft | `#d4af37` |
| 12 | **Shinobi 99** — Neon Olympus / The Island (Shinobi's Island) | Shinobi (Jaleel), the Admin | 5 | `shinobi.json` | FourSided 20 ft | `#39ff14` |
| 13 | **Maple Chain** | — | — (no direct book venue; Canadian JPCW assets, `canon/00:43,87`) | `maple.json` | FourSided 20 ft | `#16a085` |
| 14 | **Sandlot** (backyard) | — | — (no direct book venue) | `sandlot.json` | FourSided 16 ft (487.7 cm) | `#b8862f` |
| 15 | **Legacy Territories** (Territory Era) | — | 5 | `legacy.json` | FourSided 18 ft | `#b8912f` |
| 16 | **NetFed** (internet indies) | — | — (no direct book venue) | `netfed.json` | FourSided 18 ft | `#2980f0` |
| 17 | **The Proving Ground** (developmental) | — | — (no direct book venue) | `proving.json` | FourSided 20 ft | `#7f8c8d` |
| 18 | **Stick-Up Cult / Slaughterhouse** (cathedral) | Stick-Up | 4–5 | `stickup.json` | FourSided 18 ft | `#2a2a2a` / tron `#ff2222` |

Plus 3 base ring themes (not promotions): FIRE PIT (`theme_fire_pit.json`,
`#ff4500`), ICE CAGE (`theme_ice_cage.json`, `#00bbff`), VOID DOJO
(`theme_void_dojo.json`, `#9966ff`, no stage/ramp/tron/barricades, no ropes).

Note: the web build's `ARENA_PRESETS` has exactly these 17 promotion keys +
the 3 themes; `loadRing3D()` would load `RING_GLB_B64` / `OCTAGON_GLB_B64`
but **neither is embedded in the current file**, so every arena runs the
procedural ring (the "octagon" switch falls back to the ring too)
— `docs/arenas/ARENA_CATALOG.md`.

## 4. Factions — per book

### Book 1 — Life In Limbo
- **The Alliance (Anti-Hero Alliance / "Forces of Freedom")** — Marquis/Bannon,
  Atlas Vance, Chief Red Cloud, Lion of Punjab, Lady Rhiannon, Agent Canuck,
  Celtic Fury, Rey Fuego, El Toro de Oro. Home: AWE.
- **The Corporate Structure ("Tyranny of LP 33/6")** — Kennedy (AWE) + Combs
  (JPCW) + Cain Elias, Heath, Astrid, Captain Unity, Shaolin Shadow, Finn Mac,
  Ghost of Lahore, Cody Callahan, Zenith, Cold Frost, Grixf, Machine Tiger,
  Chainmail, Finance Demon.
- **Agents of Chaos & Temptation** — Cassian Thorne, Stick-Up (Jackboy/Andre),
  Mr. Zero Point.
- **Independent Variables (For Hire)** — Great White North, Yorkshire Grit,
  Akon, Sombra Negra, Raja, Finxsse.
- Named show/match: the "Life in Limbo Match" (Bannon vs Jackboy/Stick-Up);
  "I Quit Match — The Purity of Pain" (vs Grixf); Triple Threat for the AWE
  World Heavyweight Championship (Bannon vs Zenith vs Cold Frost).

### Book 2 — The Structural Collapse & The Tower of Babel
- AWE (Bannon, champion) vs JPCW (Combs) — the corporate proxy war.
- **Legion of Assets** — teased at the end by Combs (Book 3's Corporate
  Structure bench).
- Named events: Ascension Tournament (environmental gauntlet; Zero Point dies
  impaled on rebar in a 1h45m crane match); seven-stage Tower of Babel
  Tournament (Fatal 4-Way vs Atlas, El Toro, Rey Fuego); TLC Scaffold Match
  atop the Tower vs "The Executioner" (Cain Elias).

### Book 3 — The War of Warped Corruption
- The four-faction structure, stated explicitly in `canon/00`: I. Anti-Hero
  Alliance, II. Corporate Structure, III. Agents of Chaos & Temptation,
  IV. Independent Variables.
- **NWC** — The Vandal + Cassian Thorne (chaotic front).
- **The Core founded** — Bannon hands JPCW ownership to Kenji Saito and founds
  the independent promotion The Core; inaugural main event "Architect vs.
  Nihilist" (Bannon vs Mr. Zero Point).
- Named events: Corporate Elite Six-Man match; NWC "Tag Match of Isolation";
  "Archives Annihilation Match" (Bannon vs The Vandal — the JPCW/AWE Archives
  become the Alliance's new HQ); "Final Test of Loyalty" Loser-Leaves-JPCW-
  Forever (Bannon vs Stick-Up).

### Book 4 — Core Unlocked
- **Core** (Bannon's promotion) vs **The Dynasty** — Kray-Z, Ronye, Stan
  Combs, Edwin Kennedy, enforcer Krusha P (real-world-inspired moguls).
- **The Masterpiece** — The Minotaur, The Radiant Child, The Starry Knight,
  The Surrealist (famous-painter models); chaotic agents tied to the Dynasty.
- **Dynasty Authority** — corrupt police faction on the Island.
- **Stick-Up's cult** — his Slaughterhouse congregation.
- **The Resistance** — Maime + Finxsse ("twin"), vs the Dynasty.
- **Shinobi and Jager** — carefree mercenaries; **Warden Jack Slade** runs the
  Tower/Labyrinth.
- Venues: the Dynasty's private Island → seven-layer walled Labyrinth (each
  ring guarded by a Masterpiece gatekeeper, a Key required) → Tower roof.
- Named event: 50-person "War Games" Tournament Turmoil — **two rings, one
  cage**. Owner instruction in the book text itself (Book 4 (1)): "in this
  book and all off the top rope books we treat every show and ple or ppv,
  even weekly and recurring shows, as full card showcased event broadcasts
  with intros, low, mid, high card matches, job era, openers, and promo and
  backstage segments."

### Book 5, Part 1 — Level 99
- **The Island / Neon Olympus** under **Shinobi** (Jaleel), the Admin — AR
  overlay (HUD stats, buffs, debuffs, XP, cheat codes) governs matches.
- **The Resistance / "Core Unlocked"** — Maime, Karma (Tyneshia, "Queen"),
  Masato Iida (The Shogun, defecting from the Dynasty), Jager (The Bard).
- Warlord Era territories after the EMP wipes AR tech:
  - **Iron Directorate** — Kennedy (brute force)
  - **The Gallery** — Jean/Pablo (gothic glamour-horror)
  - **The Noise** — Jager (anti-magic punk resistance)
  - **The Pit** — Jack Slade (pure work-rate wrestling; steel cable ropes)
- **The Administration** — President Ronald Slump + Kennedy + Kennedy family
  (Sam, Melissa, Donny Jr., son-in-law Triple X); WWE Attitude-Era-style
  political dynasty.
- **Slaughterhouse** (Stick-Up's cult), **NWC**, **Dynasty** (challenged at
  THE CRASH).
- Named events: **THE CRASH** — winner-take-all War Games for the Admin Keys
  (Finxsse beats Zero Point in a ladder match; Iida beats Saito; Jager
  silenced by Shinobi's "Mute Strike"); **King of the Pit** tournament at the
  Cooling Tower (Finals: Triple X vs Finxsse, Book 5 Pt 2 Ch. 58).
- Other venues: **Level 99 Arena** — "floated on a magnetic platform
  (AR-enhanced visuals making it look like a cloud city)", miles above the
  Pit; **Samurai Temple dojo** (Territory Era); **The Peaks (The Admin
  Lounge)**.

### Book 5, Part 2 — The Empire of Thorns / Hollywood Wars / War Against the Mainland
- **Sanctuary / NWC roster** (Bannon) + **The Rebels** + **Straight Shooters**
  (led by The Saint) vs the Mainland invasion: General Vance, **Unit TIGER**
  and **Unit URSUS** (robotic enforcers), **Commander John Ford** ("Super
  Cena" AI-android).
- **The Writers Room** — Mainland satirical production studio (Boulder, Agent
  Smith, La Flame, Lucious).
- **The Coven** — 40-man Rumble entrants (Gorgon #15).
- Named events: **The Battle of the Banyan** (roots of the Great Banyan Tree);
  Chapter 100 **"The Last Bell & The Kayfabe Protocol"** — no-rules mud-war,
  Bannon pins Ford with the One-Winged Angel; Ford exiled by raft to
  Hollywood; Bannon seals the Island (Kayfabe Protocol).

### Book 6 — Kayfabe Is Real (Hollywood, Heaven, and Hell)
- **Sector 7 / The Island** — camouflaged fortress, ruled in fact by Bannon,
  administered as a simulation by Shinobi + Jager.
- **Heaven / the Resistance** + **Invasion squad** — Judas Messiah, Cain
  Elias, Stick-Up, Trap Shinobi.
- **The Mainland** — President Ronald Slump, Stan Combs, General Vance, The
  Boulder, Agent Smith; **Slump's Cabinet** (Triple X, The Tycoon).
- **El Jefe's underground lucha "Temple"** — Mexico border; Temple tag match
  (Shinobi + Stick-Up vs Vato and Razor); The Vandal transformed by the
  glowing Mayan Title Belt into a chaos-avatar.
- **The Elias Brothers** — Cain + Vain Abel Elias, double chokeslams
  (book-verified, Book 6; Vain Abel confronts Stick-Up as a false-gospel
  preacher).
- Named event: Finxsse defeats Hall Nighter in a **Banyan Ring** main event.
- **Wizard Gang show** — NOT an OTTR book promotion. It appears only in
  `docs/model-mapping/wh-pullover/vainabel-CANON.md`: Vain Abel Elias "appears
  across AshLane, Brutal Fist, and Bannon — NOT the Wizard Gang show" (owner
  2026-10-09). AshLane / Brutal Fist are sister canons, not OTTR promotions;
  do not build a Wizard Gang arena from OTTR sources.

### Book 7 — (title unknown, no canon summary)
- Known only from the re-sweep: Curtis Bowe's "feral butcher gimmick" and
  Nikolai Petrenko, "breathing his own air" (an ally saved from the feral
  state). No promotions, factions, shows, or arenas can be mapped until the
  file is located and summarised. **Gap.**

## 5. What already exists vs what is missing

### Exists — arena JSONs in `unreal/Content/Data/Arenas/`
17 promotion presets (BUC, BANNON, AWE, JPCW, NWC, LUCHA, RISING, MAPLE,
IRONDOJO, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING, STICKUP, HOLLYWOOD,
SHINOBI) + 3 themes (fire_pit, ice_cage, void_dojo) + `canon_the_pit.json` +
`modhunt_six_sided_ring.json` (+ venue shell `venues/modhunt_six_sided_ring.json`)
+ 5 environments (`env_backstage`, `env_parking`, `env_city`, `env_jail`,
`env_gym`, ring shape None) + 6 economy venue shells (Underground Club 400,
Backlot Yard 600, Armory 2,500, Civic Center 8,000, Grand Arena 18,000, Dome
42,000). All generated/preserved by `tools/arenas/export_web_arenas.cjs` from
`BANNON_v150.html` `ARENA_PRESETS` + `PROMO_VIBES`.

### Exists — show booking in-game
`BANNON_SEASON` `venueList()` (base themes + environments + `BANNON_WORLD`
locations matching `VENUE_RX`) is where a booked show happens; the Universe
module's `VENUES` are capacity/gate only. **No named weekly show list exists
in the repo as far as the canon/arena docs show** — the books name
supercards/tournaments, not weekly TV shows. See §6 gap.

### Missing — factions/venues with no arena yet
- **The Dynasty** (Bk 4) — no arena; its venue is the Island / seven-layer
  Labyrinth / Tower roof (War Games, two rings + one cage). No JSON.
- **The Masterpiece** (Bk 4) — no arena.
- **Dynasty Authority** police faction (Bk 4) — no arena.
- **Iron Directorate, The Gallery, The Noise** (Bk 5 Warlord Era) —
  `docs/arenas/ARENA_CATALOG.md` says it outright: "LEGACY covers the
  territory look; the Citadel, The Gallery and The Noise have no arena yet."
  (The Citadel = Iron Directorate's seat, same gap.)
- **The Temple** (Bk 5 Warlord Era list) — mapped to LUCHA for the Bk 6
  Temple tag match, but the Warlord-Era Temple as its own venue has no JSON.
- **The Administration** (Bk 5) — no arena.
- **Straight Shooters / Sanctuary / Rebels** (Bk 5b) — no arena (NWC preset
  is the closest existing match for the Sanctuary/NWC roster).
- **Heaven / Invasion squad, The Mainland, Writers Room** (Bk 6) — no arena
  (HOLLYWOOD covers the Mainland/Hollywood Wars look).
- **Level 99 Arena** (magnetic cloud-city platform above the Pit, Bk 5) — no
  arena JSON; SHINOBI (Neon Olympus) is the mapped preset, not the floating
  arena itself.
- **The Labyrinth's seven rings / Tower roof** (Bk 4) — no arena JSON.
- **Book 7** — everything (see §1).

## 6. Build list — one arena + one show per promotion / faction

"Show" here means a named supercard/event from the books where one exists;
where the books name no show, the row says so — a weekly show name is an
owner decision, not something to invent. (Owner rule, Book 4 text: every show
and PLE/PPV, even weekly/recurring shows, is a full-card event broadcast with
intros, low/mid/high-card matches, openers, promos and backstage segments.)

| # | Promotion / faction | Arena (file) | Ring | Show / event (from the books) |
|---|---|---|---|---|
| 1 | AWE (Kennedy) | `awe.json` — Stadium, `#ffcc33`, GLOBAL SPECTACLE | FourSided 20 ft | Tower of Babel Tournament (Bk 2); Life in Limbo / title Triple Threat (Bk 1). Weekly show name: **gap** |
| 2 | JPCW (Combs) | `jpcw.json` — Arena, `#33ccff`, STRONG STYLE | FourSided 20 ft | Ascension Tournament (Bk 2). Weekly show name: **gap** |
| 3 | NWC (Vandal + Thorne) | `nwc.json` — Arena, `#22ff88`, HOSTILE TAKEOVER | FourSided 18 ft | Tag Match of Isolation (Bk 3); Sanctuary/NWC roster war (Bk 5b). Weekly show name: **gap** |
| 4 | The Core (Bannon) | `bannon.json` — Arena, `#ff7a1a`, THE ARCHITECT | FourSided 20 ft | Inaugural main event "Architect vs. Nihilist" (Bk 3 finale) |
| 5 | BUC / Underground (Maime) | `buc.json` — Arena, `#ffcf33`, UNDERGROUND | FourSided 20 ft | Underground supercard — no named event in the books: **gap** |
| 6 | Lucha Libre / El Jefe's Temple | `lucha.json` — Arena, `#e67e22`, LUCHA ETERNAL | FourSided 20 ft (six-sided: **owner decision**, see §2) | Temple tag match, Bk 6 (Shinobi + Stick-Up vs Vato and Razor) |
| 7 | Rising Sun Circuit (Iida) | `rising.json` — Hall, `#ff3b3b`, KING'S ROAD | FourSided 20 ft | No named event in the books: **gap** |
| 8 | The Pit (Jack Slade) | `canon_the_pit.json` — Warehouse, `#c0392b`, KING OF THE PIT | FourSided 18 ft, **steel cable ropes** | King of the Pit tournament, Cooling Tower (Bk 5; Finals Triple X vs Finxsse) |
| 9 | Octagon League (Jager) | `octagon.json` — Cage, `#11cfff`, NO ESCAPE | **Octagon cage** 914.4 cm | Jager's teenage MMA cage fights (Bk 5 flashback) — no named event: **gap** |
| 10 | Iron Dojo / Samurai Temple | `irondojo.json` — Dojo, `#8895a5`, SHOOT-STYLE | FourSided 18 ft | Samurai Temple dojo, Territory Era (Bk 5) — no named event: **gap** |
| 11 | Hollywood / Mainland | `hollywood.json` — Stadium, `#d4af37`, BOX OFFICE | FourSided 20 ft | The Hollywood Wars (Bk 5b/6); First Presidential Debate as Monday Night Wars (Bk 6) |
| 12 | Shinobi 99 / Neon Olympus / The Island | `shinobi.json` — Neon, `#39ff14`, LEVEL 99 | FourSided 20 ft | THE CRASH — War Games for the Admin Keys (Bk 5); Level 99 Arena floating platform — **no JSON yet** |
| 13 | Maple Chain | `maple.json` — Hall, `#16a085`, THE DUNGEON | FourSided 20 ft | No book venue/event: **gap** (Canadian JPCW assets only) |
| 14 | Sandlot | `sandlot.json` — Backyard, `#b8862f`, BACKYARD WARFARE | FourSided 16 ft | No book venue/event: **gap** |
| 15 | Legacy Territories | `legacy.json` — Hall, `#b8912f`, TERRITORY DAYS | FourSided 18 ft | Territory Era supercards (Bk 5) — no single named event: **gap** |
| 16 | NetFed | `netfed.json` — Warehouse, `#2980f0`, GONE VIRAL | FourSided 18 ft | No book venue/event: **gap** |
| 17 | Proving Ground | `proving.json` — Gym, `#7f8c8d`, PROVE IT | FourSided 20 ft | No book venue/event: **gap** |
| 18 | Stick-Up Cult / Slaughterhouse | `stickup.json` — Cathedral, `#2a2a2a`, THE CONGREGATION | FourSided 18 ft | Slaughterhouse cult shows (Bk 5) — no named event: **gap** |
| 19 | The Dynasty (Bk 4) | **No arena — build new.** Island / seven-layer Labyrinth / Tower roof | War Games: **two rings, one cage** | War Games Tournament Turmoil, 50-person (Bk 4 finale) |
| 20 | The Masterpiece (Bk 4) | **No arena — build new** (painter-gatekeeper Labyrinth rings) | FourSided (undecided) | Labyrinth gatekeeper matches (Bk 4) |
| 21 | Iron Directorate / The Citadel (Bk 5) | **No arena — build new** | FourSided (undecided) | Warlord Era territory shows — no named event: **gap** |
| 22 | The Gallery (Jean/Pablo, Bk 5) | **No arena — build new** (gothic glamour-horror) | FourSided (undecided) | Warlord Era territory shows — no named event: **gap** |
| 23 | The Noise (Jager, Bk 5) | **No arena — build new** (anti-magic punk) | FourSided (undecided) | Warlord Era territory shows — no named event: **gap** |
| 24 | The Administration (Slump/Kennedy, Bk 5) | **No arena — build new** | FourSided (undecided) | Administration supercards — no named event: **gap** |
| 25 | Straight Shooters / Sanctuary / Rebels (Bk 5b) | **No arena — build new** (closest existing: `nwc.json`) | FourSided (undecided) | Battle of the Banyan; The Last Bell & Kayfabe Protocol (Ch. 100) |
| 26 | Heaven / Invasion squad + Mainland (Bk 6) | **No arena — build new** (closest existing: `hollywood.json`) | FourSided (undecided) | Banyan Ring main event (Finxsse vs Hall Nighter, Bk 6) |
| 27 | Six-Sided Ring (Bannon Original) | `modhunt_six_sided_ring.json` — Arena, 8,000 cap, `#ff7a1a` | **Six-sided, 18 ft corner-to-corner, TNA dimensions** | No promotion assigned — **owner decision** which promotion(s) get it; also `FACE_CLUB_6` Def Jam variant exists as reference |
| 28 | Book 7 | **Unknown** — locate file, write canon summary first | Unknown | Unknown |

## 7. Decisions the owner still has to make (do not guess these)

1. **Which promotion(s) get the six-sided ring?** No book says any. Candidates
   only by real-world parallel: Lucha (AAA uses one) — but not documented.
   Default today: Bannon-brand six-sided ring in the creator, unassigned.
2. **Weekly show names.** The books name supercards/tournaments, not weekly
   TV shows for AWE, JPCW, NWC, BUC, etc. Either reuse the supercard names
   as the show names or the owner names the weeklies.
3. **Book 7.** Locate the file, confirm its title, write its canon summary,
   then map its promotions/factions/arenas.
4. **The missing Warlord-Era / Dynasty arenas** (rows 19–26): build order —
   Dynasty Labyrinth first (it has the most specified venue: seven rings +
   Tower roof War Games), then Gallery / Noise / Citadel.
5. **Level 99 Arena** (floating magnetic cloud-city platform) as its own arena
   vs. keeping SHINOBI as the Island preset.
6. **Wizard Gang / AshLane / Brutal Fist** are sister canons, not OTTR — confirm
   whether they get Bannon arenas at all, or stay out of the OTTR build list.
