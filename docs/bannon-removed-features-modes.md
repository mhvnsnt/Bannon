# Bannon — Removed WWE 2K features: MODES, MATCH TYPES & PRESENTATION

- Date: 2026-11-22. Lane: removed modes / match types / presentation ONLY.
  (Ladder/cage spots and core gameplay systems are a separate lane — not covered here.)
- Owner direction, 2026-11-22: find what was last in which 2K game where you could do
  finishers off ladders / off the cage and all the extra things people complain were
  taken out — research all the stuff people complain got taken out/removed, pull it
  from those games and wire it up.
- Method: public web search only (no game files were opened in this lane).
  Every "last game" claim below carries at least one named source; where sources
  conflict or no source pins the year, it says so instead of inventing a date.

## 0. Headline correction — read first: a lot of this is NO LONGER removed

The complaint list is mostly from the 2K15–2K22 era, and 2K has been
restoring features for three straight years. As of **WWE 2K26 (released
13 March 2026, 33 match types at launch)** the status is:

| Restored (do NOT treat as removed) | Restored in |
|---|---|
| Casket, Ambulance, Special Guest Referee, Gauntlet (3 varieties) | WWE 2K24 |
| Universe Mode Promos (reworked, multiple types/outcomes/branching) | WWE 2K25 |
| Chain wrestling (gameplay, noted for completeness) | WWE 2K25 |
| I Quit, Inferno, 3 Stages of Hell | WWE 2K26 |
| Dumpster (brand-new, never in series before) | WWE 2K26 |
| Advanced Create-An-Entrance | WWE 2K23 (removed only in 2K22) |
| Create-An-Arena / Create-A-Championship / Create-A-Show / Create-A-Diva | WWE 2K16 (removed only on next-gen 2K15) |
| Handicap matches, Tornado Tag, Ladder tag | WWE 2K16 (removed only on next-gen 2K15) |
| Steel Cage escape by door OR climb, pin/sub/escape choice | WWE 2K26 (see §A12) |

**Consequence for Bannon:** for every RESTORED item, the best source in hand is
the **current 2K26 files already in the Bannon repo** (see §4), not a 2013 disc.
Only the STILL REMOVED items need an old game as source — and for those, no
old-game files are in hand in this workspace (see §4.2).

**Still removed as of WWE 2K26 (best-supported list):** Buried Alive,
Championship Scramble, Slobber Knocker / Defend The Streak (as a survival mode),
First Blood, Lumberjack, Create-A-Story / Story Designer, Create-A-Finisher,
Create-A-Titantron, custom entrance music / custom soundtracks (officially),
Road To WrestleMania, Attitude Era mode, 30 Years of WrestleMania,
Defeat The Streak, original GM Mode depth (vs MyGM), MyCareer free-roam /
morality / own-name career depth, 2K Towers, Universe show intros,
Universe draft, Match Creator (full custom-rules builder), Create-A-Video /
Highlight Reel. Details + caveats per item below.

## 0.1 Summary table

| # | Feature | Last game (verified) | Status in 2K26 |
|---|---|---|---|
| A1 | Special Guest Referee | WWE 2K14 (2013); Showcase-only in 2K15 | RESTORED in 2K24 |
| A2 | Inferno | WWE 2K14 (2013) | RESTORED in 2K26 |
| A3 | Buried Alive | SvR 2008 (2007) full; Showcase-only in 2K16 | STILL REMOVED |
| A4 | Casket | WWE '12 / 2K15 Showcase-only; full return 2K24 | RESTORED in 2K24 |
| A5 | Ambulance | SvR 2010 DS (2009); full return 2K24 | RESTORED in 2K24 |
| A6 | I Quit | WWE 2K14 (2013) | RESTORED in 2K26 |
| A7 | Handicap depth | Removed next-gen 2K15; back 2K16 | PRESENT in 2K26 |
| A8 | Gauntlet depth / Slobber Knocker | Gauntlet: 2K14; Slobber Knocker: 2K14 | Gauntlet RESTORED 2K24; Slobber Knocker STILL REMOVED |
| A9 | 3 Stages of Hell | SvR 2006 (2005); Showcase-only in 2K15 | RESTORED in 2K26 |
| A10 | Last Man Standing variants | In 2K26, 1v1 only | PRESENT, narrow |
| A11 | Championship Scramble | WWE '13 (2012); removed in 2K14 | STILL REMOVED |
| A12 | Steel Cage escape variants | Door+climb+pin/sub in 2K26 | RESTORED in 2K26 |
| A13 | First Blood | 2K14 via Match Creator (craftable); absent 2K16+ | STILL REMOVED |
| A14 | Lumberjack | SvR era; absent since at least 2K16 | STILL REMOVED (exact last year UNVERIFIED) |
| B1 | Road To WrestleMania | WWE '12 (2011) | STILL REMOVED |
| B2 | Showcase older formats (Attitude Era / 30 Years / Defeat The Streak) | WWE '13 / 2K14 (2012–13); Showcase absent 2K17–18 | Formats STILL REMOVED (Showcase itself present) |
| B3 | Universe depth (intros, draft, interference, momentum) | Intros: absent 2K24–25; draft: 2K17; interference: 2K14 | PARTIAL — promos back 2K25, rest STILL REMOVED |
| B4 | MyCareer story depth (free-roam, morality, own name) | Free-roam/morality: 2K18; own-name career ends 2K18 | STILL REMOVED (MyRise is a different, fixed-story mode) |
| B5 | GM Mode, original (SvR 2006–08) | SvR 2008 (2007); MyGM returned 2K22, stripped | PARTIAL — MyGM present, original depth STILL REMOVED |
| B6 | Create-A-Story / Story Designer | WWE 2K14 (2013) | STILL REMOVED |
| B7 | Create-A-Finisher | WWE 2K14 (2013) — see conflict note | STILL REMOVED |
| B8 | Create-An-Entrance depth (Advanced) | Removed only in 2K22; back 2K23 | RESTORED in 2K23 |
| B9 | Create-A-Move-Set depth (Abilities/Skills/OMG) | Abilities/Skills/OMG removed 2K22 | PARTIAL — moveset editor present, ability layer gone |
| B10 | 2K Towers | WWE 2K20 (2019) | STILL REMOVED (succeeded by MyFaction) |
| C1 | Custom entrance videos / Titantron (Create-A-Titantron) | Create-A-Titantron: WWE '13 (2012); removed in 2K14 | STILL REMOVED as a creator; Titantron *movies* selectable in 2K24+ |
| C2 | Custom music / custom soundtracks | WWE 2K14 (2013) | STILL REMOVED officially (PC mod workaround only) |
| C3 | Commentary depth (3-man booth, JR/Lawler era teams) | 3-man Cole/Lawler/JBL: 2K16; JR Showcase-only 2K16 | STILL REMOVED (era teams gone; Lawler out of 2K25) |
| C4 | Crowd chants / crowd depth | — | NOT VERIFIED — no source found; do not claim |
| C5 | Custom arenas depth (Create-An-Arena) | Old method: 2K14; removed next-gen 2K15; back 2K16 | PRESENT in 2K26 — pull 2K14 depth + 2K16+ depth |
| C6 | Championship customisation depth | Removed next-gen 2K15; back 2K16; launch-gap in 2K20 | PRESENT — pull 2K14 40-belt depth |
| C7 | DLC / Community Creations systems | Server sunset per game: 2K22 Jan 2024, 2K23 Jan 2025, 2K24 31 Mar 2026, 2K25 31 Mar 2027 | LIVE-SERVICE — cannot be pulled; Bannon must build offline equivalent |
| C8 | Match Creator (custom match rules) | WWE 2K14 (2013) | STILL REMOVED as a builder (per-match rule toggles exist in 2K26) |
| C9 | Create-A-Show | Removed next-gen 2K15; back 2K16 | PRESENT in 2K26 |
| C10 | Create-A-Video / Highlight Reel | Absent since at least 2K16 | STILL REMOVED (exact last year UNVERIFIED) |

---

# A. MATCH TYPES

## A1. Special Guest Referee — RESTORED in 2K24
- **What:** a wrestler (any roster member) referees a match in stripes; can call
  it fair or crooked, count pins, check submissions, interfere — with
  consequences for interfering too much. Toggle between referee-only actions
  and the character's full moveset.
- **Last game before return:** WWE 2K14 (2013). Absent from next-gen 2K15
  exhibition (present only inside 2K15 Showcase).
  Source: SmackDown Hotel 2K24 review — "returning, this time from WWE 2K14,
  are Special Guest Referee and Gauntlet matches"; Attack of the Fanboy 2K15
  missing-types list.
- **How it worked (2K24 version):** referee auto-dressed in black/white stripes;
  create-a-referee added in the creation suite; limited to 1v1 variants.
- **Files / closest source in hand:** **2K26 in the Bannon repo** —
  `assets/matchtypes/wwe2k26-match-types.json` + brick
  `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (PR #174, definition-only,
  not appended to the playable engine); per-type rule values in undecoded
  `bakedfile02/MatchCreator/MatchCreatorTables.jsfb` (73,280 B).
  See `~/workspace/bannon-matchtypes-bannon-inventory.md`.

## A2. Inferno — RESTORED in 2K26
- **What:** ring surrounded by fire; win only by setting your opponent on fire.
  Flames intensify as more brutal moves are performed.
- **Last game before return:** WWE 2K14 (2013).
  Source: SmackDown Hotel 2K26 match-types page — "also last appeared in
  WWE 2K14, released in 2013"; Insider Gaming via Ringside News, Jan 2026.
- **How it worked:** fire meter fills with damage; throw opponent through the
  flames via a minigame to ignite them.
- **Files / closest source in hand:** **2K26 in the repo** — Inferno is in the
  33-type registry with win condition `CatchOnFire` and evidence files
  `inferno_meter.jsfb`, `Gameplay/MatchTypes/Inferno/PostProcess_Inferno.jsfb`
  (per `bannon-matchtypes-bannon-inventory.md` §1). Bannon wire-up note there:
  adapt a fire-ring design; meter + central-zone win check. (The expanded-wiring
  lane notes Def Jam: Fight for NY as the only other game with a playable
  Inferno — use for design reference only, not as source.)

## A3. Buried Alive — STILL REMOVED (the big one left)
- **What:** weaken opponent, drag them to a gravesite/casket on the stage,
  interactive minigame to bury them; dirt/backhoe finish in the Showcase version.
- **Last game:** **SmackDown vs. Raw 2008 (2007)** as a full selectable match
  type. It then appeared **only inside the Steve Austin Showcase in WWE 2K16
  (2015)** — not selectable in exhibition.
  Source: SvR 2008 Wikipedia — "last game to feature the Buried Alive Match…
  until WWE 2K16 (however only in the 2K Showcase mode as a 'Casket Match')";
  TheSportster — "consistent from SvR 2006 to 2008 but would be removed
  afterward, only making a Showcase exclusive appearance in 2K16"; 2K16 review
  — "appears in the 2K Showcase mode… but is not available to select during
  Exhibition mode". Still absent from 2K26: a Sep 2026 fan video notes
  "Bring back the buried alive match it's been 19 years!" against the 2K26
  match-select screen.
- **How it worked (SvR 2006–08):** drag weakened opponent to the casket on the
  stage, triggering an interactive minigame to decide the burial; 2K16 Showcase
  version adds the backhoe dirt-drop finish.
- **Files / closest source in hand:** NOT in hand. No SvR 2008 or 2K16 game files
  in this workspace. Closest: (a) the **2K26 Casket match** in the repo (same
  container-win family — carry-grapple into container + close-lid minigame —
  reuse its win-check skeleton, then add gravesite + dirt/backhoe);
  (b) local recomp projects `~/workspace/bannon-sdks-free/wwe2k/wwe2k16-pc`
  (2K16 PC recomp — the Showcase-only Buried Alive lives in that game's
  Showcase data, if the recomp covers it; unverified). Acquire SvR 2008 / 2K16
  files from the owner's own copies to pull it exactly.

## A4. Casket — RESTORED in 2K24
- **What:** beat opponent down, stuff them in a casket at ringside, close the lid.
- **Last game before return:** sources conflict slightly — Dexerto says "not seen
  properly since WWE '12"; Starburst says "last seen in WWE 2K15" (2K15 had it
  Showcase-only). Best-supported: **last full selectable appearance WWE '12
  (2011); Showcase-only in 2K15 (2014)**.
- **How it worked (2K24):** casket at ringside, climbable, can be slammed on;
  carry-grapple / Irish whip into it; closing triggers a minigame; Resiliency
  payback gives a one-time auto-escape.
- **Files / closest source in hand:** **2K26 in the repo** (33-type registry).

## A5. Ambulance — RESTORED in 2K24
- **What:** beat opponent down, throw them in the back of an ambulance parked at
  the ramp, slam the doors shut.
- **Last game before return:** bizarrely, the **Nintendo DS version of
  SmackDown vs. Raw 2010 (2009)** on console/handheld lineage; effectively a
  first for the modern series in 2K24. Starburst: "last seen in WWE 2K15 and,
  weirdly, the DS version of Smackdown vs Raw 2010 respectively" — that phrasing
  pairs Casket→2K15 and Ambulance→SvR 2010 DS. Dexerto agrees for Ambulance.
- **How it worked (2K24):** ambulance climbable, grapples on its roof, carry-grapple
  to throw opponent in, door-close minigame, one-time Resiliency escape.
- **Files / closest source in hand:** **2K26 in the repo** (33-type registry).

## A6. I Quit — RESTORED in 2K26
- **What:** no pinfall/submission win — inflict enough damage that the opponent
  says "I Quit" into a microphone. Submissions alone are not enough.
- **Last game before return:** WWE 2K14 (2013) — "return after 13 years".
  Source: SmackDown Hotel 2K26 page; Insider Gaming, Jan 2026.
- **How it worked:** damage-driven quit meter / prompt; iconic template is
  Cena vs Orton / Cena vs Batista.
- **Files / closest source in hand:** **2K26 in the repo** (33-type registry).
  Note for Bannon: 2K26 version is 1v1 only — no multi-man I Quit variant is
  verified in any source; do not invent one.

## A7. Handicap depth — PRESENT in 2K26 (was removed once)
- **What:** uneven teams (1v2, 2v3, etc.). The complaint is about the 2K15 cut,
  when **all** handicap matches were removed from next-gen 2K15.
  Source: Attack of the Fanboy 2K15 list — "absolutely no Handicap matches
  featured in the entire game"; SmackDown Hotel 2K16 — "return of ladder,
  handicap, and tornado tag match types… removed in last year's game".
- **Last game before return:** WWE 2K14 (2013) on next-gen; last-gen 2K15 kept
  2K14's types.
- **Files / closest source in hand:** **2K26 in the repo** — the 33-type registry
  includes Handicap Tag 2v3 (`tag_2v3`, `2K18_2on3.jsfb`) and multi-man types.
  Bannon gap: live play is 1v1 only, so handicap is definition/sim-only until
  the live multi-man engine exists (see inventory §0).

## A8. Gauntlet depth / Slobber Knocker — Gauntlet RESTORED 2K24; Slobber Knocker STILL REMOVED
- **What:** Gauntlet — winner stays, fresh challenger enters, until one winner
  remains. Slobber Knocker — the older survival variant: one wrestler, one
  health bar, beat as many opponents in a row as possible.
- **Last game:** Gauntlet last in **WWE 2K14 (2013)**; Slobber Knocker also last
  in **2K14** (as "Slobber Knocker", unlocked after 21 Defend-The-Streak wins,
  and as the Defend-The-Streak mode itself).
  Source: SmackDown Hotel 2K14 match-types — "Slobber Knocker NEW… Unlocked
  after defeating 21 opponents in Defend The Streak"; Starburst 2K24 review —
  "Gauntlet matches, formerly known in the game as Slobberknockers, come in
  three varieties – standard, eliminator, and turmoil" (up to 30 wrestlers).
- **How it worked (2K24 Gauntlet):** three varieties (standard / eliminator /
  turmoil), rules tweakable (DQ off, etc.).
- **Files / closest source in hand:** **2K26 in the repo** for Gauntlet.
  Slobber Knocker's one-health-bar survival rules are NOT in 2K26 — pull from
  2K14 (recomp in hand: `~/workspace/bannon-sdks-free/wwe2k/wwe2k14-recomp`).
  Do not conflate the two: 2K24's Gauntlet is not the Slobber Knocker.

## A9. 3 Stages of Hell — RESTORED in 2K26
- **What:** 2-out-of-3-falls, each fall under a different stipulation chosen
  before the match (e.g. Normal → Tables → Steel Cage).
- **Last game before return:** **SmackDown vs. Raw 2006 (2005)** as a full type;
  present only inside 2K15 Showcase (Casket/3 Stages were Showcase-only there).
  Source: SmackDown Hotel 2K26 — "last featured in WWE SmackDown vs. RAW 2006";
  Attack of the Fanboy 2K15 list — "3 stages of hell (Yet is in the showcase mode)".
- **Files / closest source in hand:** **2K26 in the repo** (33-type registry).
  This is a *format* (a wrapper over three other match types), not a standalone
  ruleset — Bannon should wire it as a best-of-3 container reusing other types'
  win checks.

## A10. Last Man Standing variants — PRESENT in 2K26, narrow
- **What:** knock opponent down and keep them down for a 10-count; no DQ,
  no count-out; count runs wherever they are down.
- **Status:** Last Man Standing IS in 2K26 — but **1v1 only** (TheGamer 2K26
  guide: "One On One Only… Keep your opponent down for a ten count").
- **Removed depth claimed:** multi-man / tag LMS variants. **No source found
  verifying a multi-man LMS variant in any older game** — do not claim one
  existed. The verified gap is only "LMS is 1v1-only in 2K26". If Bannon wants
  LMS in tag/triple-threat, that is a Bannon-original extension, not a restoration.
- **Files / closest source in hand:** **2K26 in the repo** (33-type registry).

## A11. Championship Scramble — STILL REMOVED
- **What:** 5–6 wrestlers, timed match; whoever holds the pin/submission at
  each interval becomes interim champion; whoever is champion when time expires
  wins. A timed scramble with a live leaderboard, not an elimination.
- **Last game:** **WWE '13 (2012)**. Removed in WWE 2K14.
  Source: SmackDown Hotel 2K14 match-types — "The Championship Scramble has
  been removed from the game"; Attack of the Fanboy 2K15 list — "Championship
  Scramble (Was removed in 2k14, but notable still)".
- **Files / closest source in hand:** NOT in hand. No WWE '13 files in this
  workspace. Closest: the 2K26 Iron Man match in the repo (timed, most-falls-wins
  — reuse its timer + falls-tracking skeleton, then add interim-champion state
  and the scramble leaderboard). Acquire WWE '13 files from the owner's own
  copies for the exact rules/values.

## A12. Steel Cage escape variants — RESTORED in 2K26
- **What:** the complaint was the *narrowing* of cage wins: older 2K games
  allowed only climbing out (pin/sub/door removed — Fandom wiki: "the only way
  to win… is to climb a side of the cage… the match doesn't allow for pinfalls,
  submission, or the option to escape by door"). A separate older detail:
  crawling out from under the cage door (seen in 2K15 footage, Sep 2026
  compilation).
- **Status in 2K26:** full choice restored — win by **pinfall, submission, or
  escape**, escape by **door or climb**, each via a minigame; in tag, both
  members must escape. Source: TheGamer 2K26 guide.
- **Files / closest source in hand:** **2K26 in the repo** (33-type registry).
  Bannon should wire all three win paths + both escape routes, not just climb.

## A13. First Blood — STILL REMOVED
- **What:** first wrestler to make the opponent bleed wins; blood is the win
  condition, not damage.
- **Last game:** **WWE 2K14 (2013)** — craftable via Match Creator
  (SmackDown Hotel 2K14: "The Falls Count Anywhere and First Blood match can
  still be crafted via Match Creator"). Absent from 2K16 onward — Bleacher
  Report 2K17 wishlist lists First Blood among matches 2K16 did not have.
  Caveat: whether First Blood was a *standalone selectable* type in 2K14 or
  only Match-Creator-craftable is not fully pinned by the sources — treat
  "last in 2K14 via Match Creator" as the best-supported claim.
- **Files / closest source in hand:** NOT in hand. Needs 2K14 files
  (`wwe2k14-recomp` in workspace) + a bleed-state win check. Note: modern WWE
  is PG-era, so this is a Bannon-original-content decision too — the owner
  decides whether blood-win belongs in Bannon canon.

## A14. Lumberjack — STILL REMOVED (exact last year UNVERIFIED)
- **What:** ring surrounded by other wrestlers at ringside who throw anyone
  who exits back in (and brawl with them).
- **Status:** absent from 2K16 (Bleacher Report 2K17 wishlist: "WWE 2K16 didn't
  have… Lumberjack…"), absent from 2K23 (VintageIsTheNewOld: "most notable…
  Lumberjack matches, I-Quit fights, and Inferno matches"), still absent from
  2K26's 33-type list. **No source found pinning the exact last game** — it is
  a SmackDown vs. Raw-era type, but the year is not claimed here.
- **Files / closest source in hand:** NOT in hand. Closest: Bannon's own
  ringside AI (crowd/refs at ringside) + 2K26 Falls Count Anywhere / Brawl
  types in the repo. Needs an SvR-era source for exact lumberjack behaviour.

---

# B. MODES

## B1. Road To WrestleMania — STILL REMOVED
- **What:** story mode of pre-scripted, branching storylines for a chosen
  superstar, running January–March (Royal Rumble → WrestleMania), with
  backstage roaming, mini-quests, real wrestler voices, and different stories
  per superstar. 2K12's version was one 18-month story in three acts (Sheamus
  → Triple H → created superstar Jacob Cass) across two WrestleManias.
- **Last game:** **WWE '12 (2011)**. Replaced by Attitude Era mode in WWE '13.
  Source: Wikipedia WWE '12 — RTWM "consists of a single storyline… eighteen
  months… encompassing two WrestleMania events"; VintageIsTheNewOld — "WWE '12
  is the final entry in the series to feature the Road to WrestleMania mode";
  TheGamer — "first introduced in SmackDown vs. Raw 2009… ultimately ditched
  in favor of the career and showcase modes".
- **Files / closest source in hand:** NOT in hand. No WWE '12 / SvR 2009–11
  files in this workspace. Design reference in hand:
  `~/workspace/bannon-story-mode.md` and
  `~/workspace/bannon-story-mode-showcase-base.md` (Bannon Story Mode plan —
  built from the OTTR books, Showcase as base). RTWM's structure (per-superstar
  branching arcs, backstage roaming, mini-quests) is the template Bannon Story
  Mode should steal; the Showcase plan already covers the historical-match half.

## B2. Showcase older formats — formats STILL REMOVED (Showcase itself present)
Showcase exists in 2K26 (CM Punk "Punked", 21 matches), but these *formats*
inside it are gone:
- **(a) Attitude Era mode — WWE '13 (2012) only.** Abridged recreation of the
  Monday Night Wars era, eight superstars, chapter-based saga. Source: Gamicus
  WWE 2K series page; TheGamer RTWM article ("replaced with Attitude Era Mode
  in WWE '13").
- **(b) 30 Years of WrestleMania — WWE 2K14 (2013) only.** 46 matches, at least
  one from each WrestleMania 1–29, primary + bonus historical objectives
  recreating real moments. Source: Giant Bomb 2K14 review; Gamicus.
- **(c) Defeat / Defend The Streak — WWE 2K14 (2013) only.** Play as Undertaker
  defending the Streak (survival, one health bar — see A8) or any superstar
  trying to break it; Taker has boosted durability and special counters.
  Source: Bleacher Report 2K14 review; Tech-Gaming 2K14 review.
- **(d) Showcase itself was removed entirely in 2K17–2K18**, returned in 2K19
  (Daniel Bryan). Source: WhatCulture — "Showcase was removed entirely…
  by 2K17… brought Showcase back… by 2K19".
- **Files / closest source in hand:** 2K26 Showcase in the repo — **89 files,
  56 distinct** (`PNK000/PNK010/PNK020…` + `ShowcaseMaster` +
  `ShowcaseModeConfig`), values/subtitles missing
  (per `bannon-story-mode-showcase-base.md` §0). That is the *shell* to reuse.
  The old formats' match lists/objectives are NOT in hand — no 2K13/2K14
  Showcase files here; `wwe2k14-recomp` is the closest local lead. The Story
  Mode plan already directs: pull ALL Showcase modes exactly, reskin with
  Bannon people/movies — this lane confirms the 2K13/2K14 formats are part of
  that pull.

## B3. Universe mode depth — PARTIAL (promos back 2K25; the rest STILL REMOVED)
Universe itself survives, but these pieces were cut at different times:
- **(a) Show intros — STILL REMOVED.** Pre-show pyro + music intro cutscene at
  the start of every Universe card. Absent in 2K24 and confirmed NOT returning
  in 2K25 by Visual Concepts' Bryan Williams ("won't be returning this year,
  but left the possibility open for further down the line"). Fans: intros "added
  authenticity and helped the mode feel like more than a glorified exhibition
  mode". Source: GameRant, "WWE 2K25 Won't Bring Back Fan Favorite Feature".
- **(b) Promos — RESTORED in 2K25.** Cut in 2K22 (TheSportster: "players now
  only have the ability to create matches") and absent in 2K23 (SmackDown
  Hotel: "The Promos in the Universe Mode was a really fun feature that was
  removed from the game this year"). Returned in 2K25 with "multiple promo
  types and outcomes with new cutscenes and branching choices".
  Source: 2K Support, "WWE 2K25: New For WWE 2K25" (Universe section).
  Best source in hand: **2K26 in the repo** (promo system carried forward).
- **(c) Universe draft — STILL REMOVED.** The draft event was removed in the
  2K18 Universe remake ("draft system has been removed as player can reshuffle
  them" — WWE Wiki / Fandom, WWE 2K article). 2K12 had a two-week draft event.
- **(d) Match interference to start rivalries — STILL REMOVED.** Removed in
  2K15 (SmackDown Hotel 2K15: "the option to interfere in a match and help
  someone out to create a rivalry has been removed"). 2K23 replaced it with
  pre-assigned pre/post-match cutscene actions (choose handshake → punch, etc.).
- **(e) Match momentum choice — STILL REMOVED (in 2K22).** TheSportster 2K22:
  "2K has taken out the ability to choose the momentum a match will have in
  Universe mode… In WWE 2K22, this option is gone, and all matches are the same."
  No source found confirming a return in 2K23–26 — treat as still removed.
- **(f) Story selector (choose-your-storyline) — returned, then standard.**
  2K15's Universe let players choose storylines with different scenarios /
  outcomes; removed after 2K15; "no such feature would be seen again in
  universe mode until WWE 2K23 and still is in WWE 2K24"
  (GamingDNAZone). Present in 2K26 lineage — pull from 2K26.
- **Files / closest source in hand:** **2K26 in the repo** — 167 `UNI_Action`
  story actions inventoried + registry + brick driving
  `BANNON_UNIVERSE.rivalry`; `UniverseData.jsfb` (238 KB, bf02) MISSING and
  subtitles MISSING (per `bannon-2k26-show-universe-island.md` §1.2). Show
  intros, draft and interference have no 2K26 file to pull from — they need
  older-game sources (2K14–2K17 era) or a Bannon-original rebuild on the
  167-action registry.

## B4. MyCareer story depth — STILL REMOVED (MyRise replaced it, thinner)
- **What was lost:** (i) **free-roam backstage hub** — removed in 2K19
  (Qualitipedia 2K19: "free roam was removed"); (ii) **your own name / own
  story** — 2K19 forced the fixed name "Buzz", 2K20 forced fixed duo "Red and
  Tre" ("you cannot play your own story"); (iii) **morality system** — 2K15
  MyCareer had a face/heel meter where choices moved the meter and changed
  outcomes (Wikipedia 2K15); (iv) **15-year sim** — 2K15 career simulated 15
  years into the future to a final match.
- **Last game with the full depth:** **WWE 2K18 (2017)** for free-roam + own-name
  career; 2K19–2K20 kept a *voiced fixed-story* version (2K19: Buzz vs the
  Authority / BCW; 2K20: Red & Tre, ~20 hours, 2,700+ lines of dialogue,
  900+ lines of MyCareer-only commentary, dual male/female campaigns).
  Source: PSU 2K20 MyCareer details; Qualitipedia 2K19.
- **What replaced it:** MyRise in 2K22 — four backgrounds, branching choices,
  separate male/female stories ("The Lock" / "The Legacy" in 2K23), unified
  intergender story in 2K25. Reviewers call MyRise better than late MyCareer
  but still "dorky dialogue and long, unskippable cut-scenes" (GameRant 2K22).
- **Files / closest source in hand:** NOT in hand for 2K15–2K20 MyCareer.
  Closest: **2K26 MyRise** in the repo (structure only — no MyRise file
  inventory was in hand in this lane; verify against the repo before citing).
  Bannon note: Bannon Story Mode is book-driven, not a MyCareer clone — the
  pull here is the *systems* (free-roam hub, morality meter, branching choices
  with outcomes, 15-year sim), not 2K's fixed stories.

## B5. GM Mode, original (SvR 2006–08) — PARTIAL (MyGM present, original depth STILL REMOVED)
- **What:** book your own shows, draft a roster, manage budget/contracts,
  set feuds, build to PPVs, compete on weekly ratings. Debuted SvR 2006,
  three iterations (2006/2007/2008).
- **Last game (original):** **SmackDown vs. Raw 2008 (2007)**. Absent from the
  main series until MyGM returned in WWE 2K22.
  Source: SmackDown Hotel MyGM comparison — "GM mode hadn't appeared in the
  main series since SmackDown vs. Raw 2008 after debuting in SVR2006".
- **What MyGM still lacks vs the original (verified):** 2K22 MyGM was "extremely
  limited compared to previous iterations" — only singles/tag match variations
  bookable, only two titles per brand (old mode had tag + mid-card titles too),
  single season only (GameRant 2K22 review). 2K23 fixed several gaps: 4-player,
  multi-season, mid-card + tag titles, 7 new match types, Triple Threat /
  Fatal 4-Way, Hall of Fame trophies, Seasonal Challenges, Shake Ups, Slammies,
  Keepers (ClutchPoints / Slam Wrestling, 2023). 2K24–26 expanded further
  (7 brands by 2K25–26, incl. WCW/ECW/NXT Mutiny; unlimited years).
  Source: SmackDown Hotel MyGM comparison table (2K22–2K26 vs SvR 2006–08).
  **Caveat:** the full side-by-side table was not read line-by-line in this
  lane — the remaining SvR-vs-MyGM gaps (e.g. contract/negotiation depth,
  email/owner goals, specific GM power cards) are NOT itemised here. Do not
  claim a specific gap beyond the verified ones above without reading that table.
- **Files / closest source in hand:** **2K26 MyGM in the repo** — MyGM's 8 new
  types are counted as 8 *unnamed* entries whose names live inside undecoded
  `GMMode/` tables (per `bannon-matchtypes-bannon-inventory.md` §0). The
  original SvR GM Mode has no files in hand — needs SvR 2006–08 sources.

## B6. Create-A-Story / Story Designer — STILL REMOVED
- **What:** build your own storylines scene-by-scene (cutscenes, dialogue,
  match stipulations, branching), play them in Universe, share them online and
  download other players' stories.
- **Last game:** **WWE 2K14 (2013)**. Introduced in SvR 2010; removed in 2K15
  (both gens). Source: TheGamer — "SmackDown vs. Raw 2010 finally gave you the
  chance to create stories of your own… Sadly this mode has not been seen since
  WWE 2k14"; SportzWiki — "Custom Story Designer… WWE 2K14 was the last game
  it featured in"; SmackDown Hotel 2K15 — "Story Designer has been removed".
- **Files / closest source in hand:** NOT in hand. No 2K14 Story Designer files
  here. Closest: (a) **2K26 Universe's 167 `UNI_Action` story actions** in the
  repo — the action/cutscene vocabulary a Bannon Story Designer can be built
  on; (b) `wwe2k14-recomp` locally. This is the single most-requested
  restoration in fan lists and the direct template for Bannon's own story tools
  (Bannon Story Mode is book-driven; a Story Designer is the player-driven twin).

## B7. Create-A-Finisher — STILL REMOVED
- **What:** chain up to 10 of ~500 animations together to build a unique
  finisher for a created superstar.
- **Last game:** **WWE 2K14 (2013)**. Introduced in SvR 2009. Removed in 2K15.
  Source: WWE Wiki — "create a finisher mode was introduced [SvR 2009]…
  The create a finisher feature was removed on next-gen consoles, starting
  with WWE 2K15"; HopZone — "Gone since WWE 2K14"; Wikipedia 2K15 —
  "Create-A-Finisher… removed from the game".
  **Conflict note:** TheGamer's "10 Things You Can't Do" says Create-A-Finisher
  "was a feature removed in the notoriously ill-received WWE 2k20". That is
  best read as an error (or as referring to a different finisher-customisation
  piece): the weight of sources (Wikipedia, SmackDown Hotel 2K15 lists,
  HopZone) puts the removal at 2K15 and the last full appearance at 2K14.
  Do not cite 2K20 as the last game.
- **Files / closest source in hand:** NOT in hand. Needs 2K14 files
  (`wwe2k14-recomp` locally) + the animation-chain data model. Bannon
  equivalent: chain Bannon's own decoded 2K26 clips (97 landed, 169 decoded —
  see MEMORY) into custom finishers.

## B8. Create-An-Entrance depth (Advanced) — RESTORED in 2K23
- **What:** Advanced entrance creation — mix-and-match stage motion, ring
  motion, lighting, pyro, Titantron/banner/stage/apron/barricade movies, and a
  5-phase timeline (motion, lighting, pyro, movie show/hide), vs "Simple"
  preset-only entrances.
- **Last game before return / removal:** Advanced entrances existed since
  SvR 2006; removed **only in WWE 2K22** ("Advanced Create An-Entrance has
  been removed from WWE 2K22, so only the 'simple' entrance creation is
  available" — SmackDown Hotel; "due to the crashes that the mode would cause"
  in 2K20 — TheSportster). Returned in **2K23**, "reworked from the ground up"
  (GameRant). Present in 2K24 (GameRant 2K24 guide: template/motion/music/
  Titantron movie/banner/stage/apron/barricade/movie display + timeline).
- **Files / closest source in hand:** **2K26 in the repo** (entrance/movie
  system; Titantron playback was even patched in 2K26 update 1.021, Nov 2026).

## B9. Create-A-Move-Set depth — PARTIAL (editor present, ability layer gone)
- **What was lost:** the Abilities / Skills / OMG Moments layer — assignable
  traits (e.g. Comeback, Resiliency as *abilities* rather than one Payback
  slot) and superstar-specific OMG spots, including all Backstage OMG Moments
  (locker powerbomb, office table DDT, breaker-box spear, car finisher…).
- **Last game:** **WWE 2K20 (2019)** for the full Abilities/Skills/OMG system;
  removed in 2K22 (most became universal or regular moves; Backstage OMGs all
  gone with the new backstage area). Source: SmackDown Hotel 2K22 abilities
  guide. In 2K22+ each superstar has only **one** Payback ability.
- **Files / closest source in hand:** moveset editor itself is present in 2K26
  (and Bannon's own moveset pipeline from 2K teardowns). The OMG/ability
  *definitions* are NOT in hand — they live in 2K19/2K20 data. Note: Bannon's
  separate lane covers ladder/cage spots and OMG-style spots; this entry is
  only the *moveset-assignment* depth (which traits exist, how many slots,
  per-superstar vs universal).

## B10. 2K Towers — STILL REMOVED
- **What:** endurance tower challenges — gauntlet-style runs with stipulations,
  modifiers and unlocks, refreshed regularly (World Tour / Weekly Towers in
  MyFaction's successor form).
- **Last game:** **WWE 2K20 (2019)**. Removed in 2K22, replaced by MyFaction
  (TheSportster 2K22: "2K Towers was an attempt at that, as 2K would regularly
  add different types of extended endurance-based rounds for both WWE 2K19
  and 2K20").
- **Files / closest source in hand:** MyFaction Towers **are in 2K26** (World
  Tour / Weekly Towers lists published by SmackDown Hotel, current to v1.20)
  — the tower *format* survives inside MyFaction. A Bannon-original tower mode
  can be built on the 2K26 tower lists + Bannon's own card/progression systems
  without needing 2K19/2K20 files. Do not treat this as needing an old disc.

---

# C. PRESENTATION

## C1. Custom entrance videos / Titantron (Create-A-Titantron) — STILL REMOVED as a creator
- **What:** Create-A-Titantron let players build their own entrance video
  (clips/effects) for the big screen, separate from choosing a preset movie.
- **Last game:** Create-A-Titantron was **removed in WWE 2K14 (2013)** —
  SmackDown Hotel 2K15: "Create a titantron (which was removed on 2K14) still
  is not in the game". So last game is **WWE '13 (2012)**. (TheGamer-era
  "Create a Titantron" removal is consistently dated to 2K14.)
- **What survives:** in 2K24+ you can *choose* Titantron / banner / stage /
  apron / barricade movies per entrance and toggle movie display (GameRant
  2K24 guide), and 2K26 update 1.021 (18 Nov 2026) fixed custom Titantron
  movies not playing in Universe mode. Choosing ≠ creating.
- **Files / closest source in hand:** **2K26 in the repo** for the movie-selection
  system; the *creator* (video editing) needs WWE '13-era sources (not in hand)
  or a Bannon-original video builder on top of Bannon's own branding image
  pipeline (97/340 branded-ring images done — see MEMORY).

## C2. Custom music / custom soundtracks — STILL REMOVED officially
- **What:** import your own songs as entrance themes (custom soundtracks /
  jukebox), assign any track to any superstar.
- **Last game:** **WWE 2K14 (2013)**. Removed in 2K15 on both gens
  (Wikipedia 2K15; SmackDown Hotel 2K15: "Custom Music (Custom Theme Songs)
  Removed on last gen"; Game Informer: no custom theme music on next-gen).
- **Status in 2K26:** still no built-in import. "WWE 2K26 does not include a
  built in option to import your own songs… On PC, some players add custom
  music using mod tools that replace existing audio files" (Sound Factory /
  Discovery Audio Editor; 2K25 equivalent: SmackTalks Sound Editor, replace
  tracks inside `music_8.pck` as `.wem`). Console: impossible.
  Source: GamerBlurb 2K26 custom-music guide; ScreenPlaysMag 2K25 sound-editor guide.
- **Files / closest source in hand:** Bannon is a mod and the owner direction is
  to use the files — the PC audio-replacement path (`.pck` / `.wem` swap) is
  the working model. No 2K14 soundtrack files in hand. Bannon should ship its
  own music import (its own tracks + user tracks) rather than depend on 2K's
  licensed-theme store.

## C3. Commentary depth — STILL REMOVED (era teams + line depth)
- **What was lost:** (i) **era-specific commentary teams** — Jim Ross + Jerry
  Lawler (the classic team; JR confirmed out of 2K15, returned *only* for the
  Steve Austin Showcase in 2K16 alongside Lawler, plus Joey Styles on the ECW
  match); (ii) **three-man booth** — Cole + Lawler + JBL, introduced in 2K16
  with "thousands of new lines… recorded… in side by side studio sessions"
  (WhatCulture 2K16); (iii) **30+ hours of jointly-recorded dialogue** in 2K15
  (Cole + Lawler recorded together for the first time).
  Source: Wikipedia 2K16; WhatCulture 2K16; GamesRadar 2K16 review.
- **Status now:** Jerry Lawler is out of WWE 2K25 ("marks the start of the
  company moving away from the old commentary era" — WrestleTalk). The modern
  games use the current broadcast team; the *depth* complaint is that lines
  are thinner, more generic, and not era-matched.
  **Caveat:** the current 2K26 commentary team (Cole/Graves) was NOT verified
  in this lane — do not cite a 2K26 booth lineup without checking.
- **Files / closest source in hand:** commentary data lives in 2K26's audio
  banks (not inventoried in this lane). For Bannon, the pull is *structural*:
  per-era commentary teams, jointly-recorded banter lines, Showcase-specific
  commentary (JR/Lawler for Austin) — i.e. commentary as a *mode-scoped*
  system, not one global booth. 2K26 update 1.021 fixed "match-start
  commentary" and "ring announcer audio" — the commentary hooks exist in 2K26.

## C4. Crowd chants / crowd depth — NOT VERIFIED
- No source found in this lane pinning a removed crowd-chant or crowd-reaction
  system to a specific last game. 2K16 is cited only for "the variety of the
  crowd has been improved" (Wikipedia 2K16). **Do not claim** a specific
  removed chant system, a last game, or a file location for this item.
  If the parent lane wants it, it needs its own search (terms: crowd chants,
  crowd reactions, "Yes!" chants, custom crowd signs, crowd audio).
  Related in-hand work: `~/workspace/bannon-fans-implementation-plan.md`
  (owner-approved 5 fan-optimisation steps) and the Bannon crowd plan — the
  crowd *geometry* problem there is separate from chants.

## C5. Custom arenas depth (Create-An-Arena) — PRESENT in 2K26; pull BOTH eras' depth
- **What:** build an arena from scratch — stage (mini-tron, header, walls,
  panels, ramp, lights), ring (apron, mat, ropes, posts, turnbuckle pads),
  ringside (floor mat, barricade, announce table), custom logos/patterns,
  lighting, nameplate, menu screenshot. 2K14's version is the depth benchmark
  (GameFAQs 2K14 guide).
- **Removal history:** old method last in **WWE 2K14 (2013)**; removed on
  next-gen 2K15 (Game Informer; WWE Wiki: "WWE 2K14 was the last title to use
  the method of created arena before it was removed in WWE 2K15"); **returned
  in 2K16** along with Create-A-Diva / Championship / Show (GamingNexus;
  Attack of the Fanboy). 2K23 added new stage parts/props and online sharing
  (GameRant). Present in 2K26.
- **Files / closest source in hand:** **2K26 in the repo** is the primary source
  — 37 arena profiles as data + 88 PropsSets decoded (incl. stairs Prop 32)
  + actual-arena GLB renders in `~/workspace/bannon-actual-arenas/`. The
  2K14-specific depth (per-part customisation list above) is NOT in hand —
  needs 2K14 sources. Bannon's arena creator already has an owner decision
  (move/place anything freely, MORE freedom than 2K26 — see MEMORY); the pull
  is 2K14's part list + 2K26's profiles/PropsSets.

## C6. Championship customisation depth — PRESENT; pull 2K14 depth
- **What:** create up to **40 custom championships** (2K14), customising
  "nearly every inch" of the belt (Bleacher Report 2K14); assign to shows,
  defend in Universe.
- **Removal history:** removed on next-gen 2K15 (Game Informer); returned 2K16;
  **removed again at 2K20 launch** ("Create-A-Championship won't be available
  out of the box in 2K20… release a patch post-release" — WhatCulture) and
  patched back later. Present in 2K26 lineage (verify against the repo before
  citing a 2K26 belt count — not verified in this lane).
- **Files / closest source in hand:** **2K26 in the repo** for the current belt
  system; 2K14's 40-belt depth needs 2K14 sources. Bannon note: Bannon already
  rebrands rings/belts to Bannon canon (97/340 images done); the championship
  *creator* (plate/shape/material/studs) is the missing piece, not the belts
  themselves.

## C7. DLC / Community Creations systems — LIVE-SERVICE, cannot be pulled; build offline
- **What was lost, per game:** when 2K shuts a game's servers (~2 years after
  launch), **all** online functions die: online matches, Community Creations
  (upload/download of superstars, arenas, movesets), DLC/VC purchases, and the
  game itself is delisted. Timeline verified: 2K22 servers Jan 2024 (and
  delisted); 2K23 servers 6 Jan 2025 (DLC/VC sales ended 1 Nov 2024); 2K24
  servers **31 Mar 2026** (sales ended 31 Jan 2026); 2K25 servers 31 Mar 2027
  (Switch 2: 31 Mar 2028). Source: 2K Support server-sunset pages;
  Eurogamer / Game Developer (2K23); SiriusPowerPC (2K25 dates).
- **Files / closest source in hand:** none — there is nothing to pull; the
  servers are gone. **Bannon implication (owner direction is 100% wired, on
  the deployable build):** Bannon must NOT depend on 2K servers for creations.
  Build Community Creations as a **local/offline system** (local file share +
  in-repo creation library), and treat DLC Showcases (2K15 had 3 DLC Showcase
  packs) as content to be pulled from the game files, not the store.
  Note: 2K24's shutdown (31 Mar 2026) means 2K24 files must already be in hand
  locally to be usable at all — verify before planning any 2K24 pull.

## C8. Match Creator (custom match rules) — STILL REMOVED as a builder
- **What:** build your own match from scratch — pick participant counts,
  win conditions, DQ/count-out/rope-break toggles, falls, time limits — and
  craft types the menu does not list (in 2K14: Falls Count Anywhere and First
  Blood "can still be crafted via Match Creator" — SmackDown Hotel 2K14).
- **Last game:** **WWE 2K14 (2013)**. Removed on next-gen 2K15
  ("The Match Creator feature is also not present in the Next Gen version…
  it's not even possible to customize match rules in any way" — SmackDown
  Hotel 2K15 match-types page).
- **Partial return:** 2K26 lets you "change match rules in most matches"
  (TheGamer 2K26 guide) — per-match toggles, not a builder.
- **Files / closest source in hand:** **2K26 in the repo** — per-type rule
  values live in undecoded `MatchCreatorTables.jsfb`; the 33-type registry is
  the menu the builder would compose from. A Bannon Match Creator = that
  registry + rule toggles + custom win-condition picker. The 2K14 builder UI
  itself is NOT in hand.

## C9. Create-A-Show — PRESENT in 2K26
- **What:** create your own weekly show / PPV: name, logo, roster, arena,
  match-up screen, championships, matches per card, calendar slot, draft on/off.
  (2K14 GameFAQs guide, Universe → Customize Universe.)
- **Removal history:** removed on next-gen 2K15; **returned in 2K16**
  (Attack of the Fanboy: "this year's game has 'Create A Show'").
  Present in 2K26 as Create-A-Show (9 sections, editor mirrors them one-for-one
  in Bannon's plan — but no real 2K26 show data file is in hand; `.showprofile`
  is Bannon-defined, per `bannon-2k26-show-universe-island.md` §1.1).
- **Files / closest source in hand:** **2K26 in the repo** (show/universe/island
  plan). Bannon's Create-A-Show is already specced; the gap is real 2K26 show
  data, not the feature's existence.

## C10. Create-A-Video / Highlight Reel — STILL REMOVED (exact last year UNVERIFIED)
- **What:** record/edit match highlights into a reel/video (Create-A-Video),
  watch replays from the pause menu.
- **Status:** pause-menu replays were removed in 2K15 (both gens — SmackDown
  Hotel 2K15). A 2K16 review notes "The highlight reel is still missing".
  **No source found pinning the exact last game with a working Highlight Reel**
  — it existed in the SvR / 2K14 era, but the year is not claimed here.
- **Files / closest source in hand:** NOT in hand. Bannon note: this is a
  replay/capture system, not a match system — it belongs with Bannon's own
  recording/sharing tools, and 2K19's note ("Create a Video mode now allows
  you to use the MyCareer Mode cutscenes") suggests the video tool survived
  in some form into 2K19. Verify before citing 2K19 as a source.

---

# 4. Where the files live / closest source in hand (for the wiring lanes)

## 4.1 In hand NOW (Bannon repo + this workspace) — use first
| Source | What it covers | Location |
|---|---|---|
| 2K26 match-type registry (33 types) | A1, A2, A4–A7, A9, A10, A12 + all current types; win conditions verbatim | Repo `assets/matchtypes/wwe2k26-match-types.json`; brick `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (PR #174, definition-only, NOT appended to playable engine) |
| `MatchCreatorTables.jsfb` (73,280 B, Tier 0, undecoded) | Per-type rule values for ALL 33 types — the single shared blocker | Repo `bakedfile02/MatchCreator/`; walker `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197) |
| 2K26 Showcase "Punked" (89 files) | B2 shell (ShowcaseMaster + ShowcaseModeConfig + PNK###) | Repo; values/subtitles missing (`Subtitle_Showcase.jsfb` 17 KB, bf01) |
| 2K26 Universe (167 UNI_Action actions) | B3 promos/cutscenes vocabulary; B6 Story Designer base | Repo registry + brick; `UniverseData.jsfb` (238 KB) MISSING |
| 2K26 MyGM tables | B5 (8 unnamed new types in undecoded `GMMode/` tables) | Repo (undecoded) |
| 2K26 arenas (37 profiles, 88 PropsSets) | C5/C9 arena + show data | Repo `assets/reference/wwe2k26/arenas/`; renders in `~/workspace/bannon-actual-arenas/` |
| 2K26 clips (97 landed, 169 decoded) | B7 custom-finisher chains; A8 survival | Repo (see MEMORY) |
| `~/workspace/bannon-sdks-free/wwe2k/wwe2k14-recomp` | 2K14 recomp — lead source for A3/A8/A11/A13/B6/B7/C1/C5/C6/C8 | Local workspace |
| `~/workspace/bannon-sdks-free/wwe2k/wwe2k16-pc` | 2K16 PC recomp — lead source for A3 (Showcase-only Buried Alive), C3 (JR/Lawler Showcase commentary) | Local workspace |
| `~/workspace/bannon-mods/` | Free 2K26 mod packs (incl. Hell in a Cell 2009, TLC 2009, WrestleMania 20/30/42 packs) | Local workspace |
| Companion lanes | Match inventory, show/universe/island plan, story-mode plan | `~/workspace/bannon-matchtypes-bannon-inventory.md`, `~/workspace/bannon-2k26-show-universe-island.md`, `~/workspace/bannon-story-mode-showcase-base.md`, `~/workspace/bannon-story-mode.md` |

## 4.2 NOT in hand — must be acquired (owner's own copies; no pirated copies sought)
WWE '12 (B1), WWE '13 (A11, B2a, C1), WWE 2K14 full game files (A3 via
Showcase? No — A3 needs SvR 2008/2K16; 2K14 needed for A8, A13, B2b–c, B6,
B7, C5, C6, C8), SmackDown vs. Raw 2006–2008 (A3, A9, A14, B5), WWE 2K15–2K20
(B3c–e, B4, B9, B10, C10). The recomp projects in §4.1 are the legal lead for
2K14/2K16; for the rest, the owner's own discs/installs are the source.
**Do not plan a pull from a game whose files are not yet in hand.**

## 4.3 Priority order for wiring (suggested, owner decides)
1. **Decode `MatchCreatorTables.jsfb`** — unlocks rule values for every
   RESTORED type at once (A1, A2, A4–A7, A9, A10, A12) + the Match Creator
   builder (C8). One job, ~10 features.
2. **Buried Alive (A3)** — the most-requested still-missing match; reuse the
   2K26 Casket win-check skeleton + gravesite/backhoe dressing.
3. **Create-A-Story (B6) on the 167-action Universe registry** — the
   most-requested still-missing mode; also powers Bannon Story Mode tooling.
4. **Create-A-Finisher (B7)** on the decoded-clip library — cheap once clips
   are wired; chains 10 animations.
5. **Championship Scramble (A11) + Slobber Knocker (A8)** — both need old-game
   rules; both are timer/survival formats, no new geometry.
6. **Universe show intros (B3a) + draft (B3c)** — presentation + booking depth;
   Bannon-original rebuild (no 2K26 file exists for either).
7. **Road To WrestleMania structure (B1)** — fold into Bannon Story Mode as
   per-superstar branching arcs, not a separate mode.

---

# 5. Conflicts & unverified items (do not present as fact)
- **Create-A-Finisher removal year:** TheGamer says 2K20; Wikipedia /
  SmackDown Hotel / HopZone say 2K15, last in 2K14. Best-supported: 2K14.
- **Casket last game:** Dexerto says WWE '12; Starburst says 2K15
  (Showcase-only). Best-supported: full selectable WWE '12; Showcase-only 2K15.
- **First Blood in 2K14:** standalone type vs Match-Creator-only — not pinned.
- **Lumberjack last game:** no source pins a year. SvR era only.
- **Highlight Reel / Create-A-Video last game:** no source pins a year.
- **Last Man Standing multi-man variants:** no source verifies they ever existed.
- **Crowd chants (C4):** no source found at all in this lane.
- **MyGM remaining gaps vs SvR GM Mode:** the comparison table was not read
  line-by-line; only the verified gaps in B5 are claimed.
- **2K26 commentary booth lineup / 2K26 belt count / 2K26 MyRise file inventory:**
  not verified in this lane — check the repo before citing.
- **Ambulance "last seen in 2K15":** Starburst's phrasing pairs Casket→2K15 and
  Ambulance→SvR 2010 DS; Dexerto agrees. The 2K15 reading of that sentence
  (Ambulance in 2K15) is NOT supported — 2K15 had no Ambulance match.

# 6. Sources (verbatim URLs from search results)
- SmackDown Hotel, WWE 2K26 match types: https://www.thesmackdownhotel.com/wwe2k26/match-types/
- SmackDown Hotel, WWE 2K26 game page: https://www.thesmackdownhotel.com/games/wwe-2k26
- GameSpot, WWE 2K24 new match types: https://www.gamespot.com/articles/wwe-2k24-cover-stars-new-match-types-and-release-date-revealed/1100-6520486/?ftag=CAD-01-10abi2f
- Starburst, WWE 2K24 review: https://www.starburstmagazine.com/reviews_category/games/page/17/
- Dexerto, all WWE 2K24 match types: https://www.dexerto.com/gaming/all-wwe-2k24-match-types-2491528/
- SportsGamersOnline, WWE 2K24 PC review: https://www.sportsgamersonline.com/games/wrestling/wwe-2k24-pc-review-a-showcase-of-the-immortals-on-the-grandest-stage/
- TheSportster, 6 match types we still want back: https://www.thesportster.com/wwe-2k-video-game-match-types-we-want-back-buried-alive-inferno-i-quit/
- Attack of the Fanboy, WWE 2K15 missing match types: https://attackofthefanboy.com/news/wwe-2k15-missing-ton-match-types/?doing_wp_cron=1416292774.7302200794219970703125
- SmackDown Hotel, WWE 2K15 match types (PS4/Xbox One): https://www.thesmackdownhotel.com/wwe2k15/match-types/
- SmackDown Hotel, WWE 2K15 creation suite / missing features: https://www.thesmackdownhotel.com/wwe2k15/info/creation-suite-missing-features-wwe-universe
- SmackDown Hotel, WWE 2K14 match types: https://www.thesmackdownhotel.com/wwe2k14/match-types/
- SmackDown Hotel, WWE 2K23 removed features: https://www.thesmackdownhotel.com/news/wwe2k23/wwe-2k23-removed-features-that-should-be-brought-back
- SmackDown Hotel, MyGM vs SvR GM Mode comparison: https://www.thesmackdownhotel.com/news/wwe2k22/wwe-2k22-mygm-compared-to-gm-mode-in-svr-2006-2007-2008
- SmackDown Hotel, WWE 2K22 preset entrances / Advanced entrance removal: https://www.thesmackdownhotel.com/news/wwe2k22/wwe-2k22-preset-entrances-list-single-tag-trio-champion-mitb-motions
- SmackDown Hotel, WWE 2K22 abilities/skills/OMG removal: https://www.thesmackdownhotel.com/news/wwe2k22/wwe-2k22-what-happened-to-abilities-skills-omg-moments
- GameRant, WWE 2K25 no show-intro cutscenes: https://gamerant.com/wwe-2k25-no-show-intro-cutscenes-myuniverse-mode/
- GameRant, WWE 2K23 advanced custom entrances return: https://gamerant.com/wwe-2k23-advanced-custom-entrances/
- GameRant, WWE 2K22 review (MyGM limits): https://gamerant.com/wwe-2k22-review/
- GameRant, WWE 2K24 create-an-entrance guide: https://gamerant.com/wwe-2k24-how-to-create-entrance/
- TheGamer, 10 things you can't do in WWE games anymore: https://www.thegamer.com/wwe-games-cut-features-game-modes
- TheGamer, WWE 2K26 all match types explained: https://www.thegamer.com/wwe-2k26-all-match-types-explained/
- Wikipedia, WWE 2K15: https://en.wikipedia.org/wiki/WWE_2K15
- Wikipedia, WWE 2K16: https://en.wikipedia.org/wiki/WWE_2K16
- Wikipedia, WWE '12: https://en.wikipedia.org/wiki/WWE_%2712
- Wikipedia, WWE SmackDown vs. Raw 2008 (via wiki-gateway): https://wiki-gateway.eudic.net/wikipedia_en/WWE_SmackDown_vs._Raw_2008.html
- Game Informer, WWE 2K15 missing legacy customisation: https://gameinformer.com/games/wwe_2k15/b/xboxone/archive/2014/11/11/wwe-2k15-missing-legacy-customization-options-in-service-of-a-new-system
- WhatCulture, WWE 2K20 things to know (Create-A-Championship launch gap): https://whatculture.com/gaming/wwe-2k20-10-things-to-know-before-you-buy
- WhatCulture, 10 mistakes that led to WWE 2K's downfall (Showcase removed 2K17): https://whatculture.com/gaming/10-mistakes-that-led-to-wwe-2ks-downfall?page=5
- TheSportster, 5 new additions to 2K22 (& 5 removed): https://www.thesportster.com/new-additions-wwe-2k22-removed-features/
- TheSportster, 10 worst things about WWE 2K22: https://www.thesportster.com/worst-things-wwe-2k22/
- ClutchPoints, WWE 2K23 MyGM new features: https://clutchpoints.com/gaming/wwe-2k23-mygm-gets-new-gms-match-types-and-more
- 2K Support, WWE 2K25 new features: https://support.wwe2k.com/hc/en-us/articles/39082216867091-WWE-2K25-New-For-WWE-2K25
- 2K Support, WWE 2K24 server sunset: https://support.wwe2k.com/hc/en-us/articles/47204260834323-WWE-2K24-Server-Sunset
- Eurogamer, WWE 2K23 servers go dark: https://www.eurogamer.net/wwe-2k24-now-the-only-game-in-the-series-with-online-functionality-as-2k23-servers-go-dark
- GamerBlurb, WWE 2K26 how to add custom music: https://gamerblurb.com/articles/wwe-2k26-how-to-add-custom-music
- ScreenPlaysMag, WWE 2K25 sound editor / custom music: https://screenplaysmag.com/blog/use-sound-editor-to-add-custom-music-in-wwe-2k25/
- PSU, WWE 2K20 MyCareer details: https://www.psu.com/news/wwe-2k20-mycareer-mode-features-male-and-female-myplayer-characters/
- Bleacher Report, WWE 2K17 wishlist (matches 2K16 lacked): https://bleacherreport.com/articles/2637528-wwe-2k17-wishlist-17-suggestions-to-improve-upcoming-wrestling-game
- GameFAQs, WWE 2K14 guide (Create-An-Arena / Create-A-Championship depth): https://gamefaqs.gamespot.com/ps3/704519-wwe-2k14/faqs/68498?page=3
- Ringside News, WWE 2K26 new match types (Insider Gaming report): https://www.ringsidenews.com/wwe-2k26-getting-major-upgrade-multiple-new-match-types/
- Dexerto, WWE 2K26 new match types: https://www.dexerto.com/gaming/wwe-2k26-adding-multiple-new-match-types-including-two-not-seen-for-13-years-3305747/
- Games.gg, WWE 2K26 33 match types: https://games.gg/wwe-2k26/guides/wwe-2k26-match-types-33-modes-explained/
- SportzWiki, top 5 features we want in 2K22 (Story Designer last in 2K14): https://sportzwiki.com/wwe/top-5-features-we-want-in-wwe-2k22/
- HopZone, Create-A-Finisher gone since 2K14: https://hopzone.eu/forums/topic/157450-it-would-be-dumb-not-to-bring-back-the-best-feature-that-made-wwe-finishers-absolutely-thrilling/
- VintageIsTheNewOld, Road To WrestleMania last in WWE '12: https://www.vintageisthenewold.com/faq/which-wwe-game-has-the-best-road-to-wrestlemania
- Attack of the Fanboy, WWE 2K16 create-a-diva / match types return: https://attackofthefanboy.com/news/wwe-2k16-create-a-diva-and-several-match-types-return-plus-other-new-gameplay-info/
- GamingNexus, 2K reveals tons of new info about WWE 2K16: https://www.gamingnexus.com/News/36123/2K-reveals-tons-of-new-info-about-WWE-2K16
- WhatCulture, WWE 2K16 13 key changes (3-man commentary): https://whatculture.com/gaming/wwe-2k16-13-key-changes-you-need-to-know-about
- WrestleTalk, WWE stars removed from 2K25 (Lawler): https://wrestletalk.com/features/wwe-2k25-stars-removed/3/
- SiriusPowerPC, WWE 2K25 server shutdown date: https://siriuspowerpc.com/wwe-2k25-server-shutdown-date-confirmed/
