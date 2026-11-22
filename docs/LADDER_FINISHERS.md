# Ladder Finishers — pulled back from WWE 2K25

**Verdict: WWE 2K25 (March 14, 2025) was the LAST WWE game with finishers off
the ladder. WWE 2K26 removed them.** This lane restores the mechanic to
Bannon. License note (Mars, 2026-11-21, verbatim): "I don't care about
licenses, bro. Get it anyway." — licensing never blocks a pull; sources are
attributed here.

## 1. The answer, with evidence

| Game | Ladder finishers? | Evidence |
|------|-------------------|----------|
| 2K23 | YES — on-ladder grapple finisher, assigned in Create-a-Moveset | GameRant 2K23 ladder guide (via scrape): "you'll need to assign the ladder finisher in create-a-moveset… press RT+A / R2+X… lure your opponent to the top of the ladder with you on the opposite side." RealSport101 2K23: "When you are on the ladder with an opponent… you can also perform a spectacular ladder finisher." |
| 2K24 | YES — on-ladder grapple finisher | GameRant 2K24 ladder guide (Mar 7, 2024): "grapple your stunned opponent after hitting them to perform a risky move from the top of the ladder." |
| **2K25** | **YES — LAST GAME. Headline feature: finishers AND signatures from the ladder top** | The SmackDown Hotel, WWE 2K25 hub: **"You can now perform Finishers and Signatures from the top of the Ladder like in the old games!"** GameRant 2K25 ladder guide (Apr 12, 2025): "If you have a finisher stored at the top of the ladder, press RT/R2 + A/X." |
| 2K26 | **NO — REMOVED** | (a) The full NAMED 2K26 move catalogue — 14,999 entries extracted from the real 2K26 v1.06 files (`bannon-2k26-movesets/out/library/2k26-moves.json`) — contains 26 ladder-related moves and **zero** ladder finishers. Environment finishers that DO exist are named as such ("F-5 1 (Announce Table Finisher)", "Hammerlock Lariat 1 (Announce Table Finisher)"), so a ladder finisher would show up the same way. (b) The 358-slot 2K26 moveset model (`slot-map.json`) has **no ladder-finisher slot**: the finisher block is slots 38–47 (generic), and the ladder slots 223–240 hold generic system moves (Scoop Slam 6, Military Press Drop 3, Head Kick 2, mostly TBD). (c) No 2K26 guide documents a ladder finisher. |

### The one contrary signal, handled honestly

RealSport101's **2K26** finisher guide says "You can also perform your finisher
in some unorthodox places, such as on the top of ladders or steel cages." That
line is discounted as copy-paste boilerplate: the same site's 2K23 guide has
the same structure, and ClutchPoints' 2K26 finisher guide literally says "To
perform a Super Finisher in **WWE 2K25**" inside a 2K26 article — these guides
recycle text across years. The 2K26 **game data** (14,999 named moves, 358
slots) outweighs one templated sentence. If a future lane finds a 2K26
ladder-finisher clip in the 2K26 files, this verdict must be revisited — but
the move catalogue says there is nothing to find.

## 2. The exact mechanic (2K25 rules)

**Match types:** any match with ladders — Ladder, TLC, Money in the Bank,
Extreme Rules. (No DQ / no count-out in ladder matches.)

**Setup (GameRant 2K25):**
1. Grab the ladder (L1/LB), carry it where you want it, set it up (X/A).
2. Climb with RB/R1 — this puts you ON THE RUNGS (mid-height).
3. Press RB/R1 **again** when you stop climbing to **STAND ATOP** the ladder.
4. From the top you can do diving attacks on standing and downed opponents.

**Variant A — the Ladder Finisher (on-ladder grapple finisher):**
- The opponent climbs the **opposite side**; both wrestlers are at the top.
- At the top you can strike them (X/Square) or grab them (B/Circle). 2K24's
  guide adds: grapple your **stunned** opponent after hitting them.
- With a **finisher stored**, press **RT+A (Xbox) / R2+X (PlayStation)**.
- The attacker performs their **assigned ladder finisher** — assigned in
  Create-a-Moveset, grapple-type only. Documented examples: **RKO** (Randy
  Orton), **Rock Bottom** (The Rock). Jump-required moves (Frog Splash,
  Swanton Bomb) can NOT go in the ladder-finisher slot.
- The opponent falls off the ladder; the attacker stays on top.

**Variant B — finisher / signature FROM the top (dive):**
- Attacker stands atop the ladder; opponent on the mat below.
- Finisher or signature input performs the wrestler's diving
  finisher/signature onto them. 2K25's top-rope finisher rule is "stand on
  the top rope against a grounded opponent" (e.g. AJ Styles' Spiral Tap,
  Bianca Belair's 450 Splash — ClutchPoints/Operation Sports 2K25 super
  finisher lists); the ladder top follows the same rule as a dive platform.
- 2K25 explicitly restored **signatures** from the ladder top too
  (SmackDown Hotel line above).

**Bannon mapping:** finisher input = MOD+special (the engine's finisher
input); signature input = MOD+jab at 50+ momentum. The brick
(`src/modules/ladder_finishers.js`) implements both variants + the signature
path. See §5 for the Bannon-specific adaptations (all documented in-code).

## 3. The move list (what a ladder finisher can be)

The ladder finisher is the wrestler's **assigned finisher animation** played
from the ladder-top position — it is NOT a separate clip. Any grapple-type
finisher can fill the slot; the documented 2K25 examples are:

| Ladder finisher | Wrestler (2K25) | Bannon canon (PR #252 alias) |
|-----------------|-----------------|------------------------------|
| RKO | Randy Orton | Drake Vane |
| Rock Bottom | The Rock (also Becky Lynch, Jacob Fatu — catch-finisher table, GameRant 2K25) | Boulder |

Any other wrestler's assigned grapple finisher works the same way (the
2K25 catch-finisher table shows the same moves — Spear, Chokeslam, Attitude
Adjustment, Pedigree, GTS, Sweet Chin Music — as position-dependent
finishers). The brick resolves the name per fighter: authored
`CHAR_FINISHERS.ladderFin` → `assign()` override → the two sourced defaults
above → equipped FINISHER grapple move → `FINISHER_MOVES` entry → generic
"LADDER SLAM".

## 4. What else 2K26 removed vs earlier games

Every item verified from a real source. "Pulled" means this program has it
back in Bannon (this lane or another); anything else is marked honestly.

| # | Removed in 2K26 | Verified by | Pull-back status |
|---|-----------------|-------------|------------------|
| 1 | **Ladder finishers + ladder signatures** (2K25 headline feature) | §1 above | **PULLED — this lane** (mechanic + assignment table; motion reconstructed on Bannon's dive/grapple systems, §6) |
| 2 | **46 wrestlers** vs 2K25 — incl. legends Bruno Sammartino, George "The Animal" Steele, Jake "The Snake" Roberts, Ricky Steamboat; released stars (Braun Strowman, Karrion Kross, Shayna Baszler, Baron Corbin, etc.); DLC celebs (Shaquille O'Neal, Jalen Brunson, Tyrese Haliburton, KSI) | GameRant, "WWE 2K26 Removes 46 Wrestlers From the 2K25 Roster" (list compiled by The SmackDown Hotel) | NOT this lane (roster/models). Many already in Bannon via the JOEMASHUPS/mod conversion waves — see the roster completeness audit (PR #232). |
| 3 | **Super Finishers lost:** Gunther's Elevated Boston Crab; Lita's Super Finisher (gone since 2K25, still gone in 2K26) | Sportskeeda, "How to perform Super Finishers in WWE 2K26" | NOT pulled — no 2K25 clip bank in hand to decode from (see §6 follow-up). The moves exist as generic types in Bannon's library. |
| 4 | **2K15-era finishers** not in 2K26 | YouTube shorts series "WWE 2K15 Removed Finisher not in #wwe2k26" (video evidence only — move names NOT verified in text) | NOT reachable — no 2K15 files in hand; video-only evidence. Listed, not claimed. |
| 5 | **Byron Saxton removed from commentary** in most modes (remains in Island mode) | Wikipedia, "WWE 2K26" | N/A — Bannon has no 2K commentary. |
| 6 | **Last-gen consoles cut** — no PS4/Xbox One version (2K25 still shipped on PS4/XB1) | WCCFTech interview, "WWE 2K26 Devs on Core Changes, Cutting Last-Gen…"; SmackDown Hotel 2K25 page (2K25 platforms incl. PS4/XB1) | N/A. |
| 7 | **Standard DLC packs replaced by the Ringside Pass** battle pass — DLC wrestlers must now be earned through gameplay tiers instead of unlocked immediately | Video Games Chronicle, "WWE 2K26 makes widespread changes to its Ringside Pass and stamina systems…" (Patch 1.07 later moved Premium characters to Tier 1) | N/A (distribution, not gameplay). |
| 8 | **NO match type removed** — 2K26 keeps every 2K25 match type (incl. Underground, Bloodline Rules, Intergender) and ADDS Inferno, 3 Stages of Hell, I Quit, Dumpster | USA Today review (full 2K26 match-type list); Wikipedia "WWE 2K26"; GameRant leak report | Negative finding, verified — nothing to pull back. |

## 5. What the brick does (and the Bannon adaptations)

`src/modules/ladder_finishers.js` (IIFE, `window.BANNON_LADDER_FINISHERS`).
Additive only — it wraps `window.playerAttack`,
`Fighter.prototype.diveImpact/diveCrash/exitAerial`; no engine code is
edited. Full contract in the module header + REPORT.md.

| 2K25 rule | Bannon implementation |
|-----------|----------------------|
| Climb → rungs → stand atop | Reads the existing `BANNON_PROPS` ladder state: `_onProp.type==='ladder'`, `_onTop` (set by `standTop()`). Rungs alone do NOT qualify. |
| Finisher stored + RT+A/R2+X | MOD+special with `_finBank>0` or momentum 100; spend mirrors the engine exactly (banked → momentum 100 → 0). |
| Both at top, opposite sides | **Adaptation:** Bannon's ladder is a single perch point, so "opposite sides" collapses to "opponent on the SAME ladder prop". Opponent may be on the rungs or the top. |
| Ladder finisher = assigned grapple finisher, snap (no carry) | Name resolves per §3; delivery is always the snap — the grapple-hold system is deliberately bypassed (a hold cannot be established on ladder rungs). Opponent takes finisher damage + ragdoll knockdown off the ladder; attacker stays on top. |
| Diving finisher onto prone opponent | Real `startDive` pipeline from ladder height (2.4 m) with the wrestler's diving-finisher type (name-mapped onto `DIVE_TYPES`, archetype fallback); finisher damage premium (+50%) at impact via the `diveImpact` wrapper. Standing opponents do NOT qualify (2K25 top-rope rule: "against a grounded opponent"); max range 2.5 m from the ladder. |
| Signatures from the ladder top | MOD+jab, 50+ momentum; spends 50, banks a finisher (engine signature rule); signature damage tier. |
| Missed finisher still costs the stock | Spend happens at trigger, before the dive. A `diveCrash`/`exitAerial` clears the flag so a later normal dive never inherits the premium. |

**Why the hook has to sit where it does:** the engine's `playerAttack`
returns early on `state==='climb'` (its "busy" check), and
`BANNON_PROPS.climb()` sets `state='climb'` — so without this hook the
finisher input on a ladder does literally nothing. The wrapper intercepts
MOD+special / MOD+jab on the ladder top BEFORE the original and delegates
everything else untouched.

## 6. Motion / clips — what is real, what is reconstructed, and the follow-up

**Real game data in this lane:** the mechanic, the positioning rules, the
move list, and the assignment table — all sourced above. The 2K26 removal
verdict is proven from the real 2K26 files (14,999 named moves, 358 slots).

**Reconstructed (labelled as such in code + docs):** the MOTION. The 2K25
ladder finisher plays the wrestler's assigned finisher animation from the
ladder-top position — there is no separate "ladder finisher clip" to decode,
and no 2K25 clip bank is in hand:

- **AnimIT** (isMrSUL/AnimIT) decodes **2K26 (K26) clips only** among the 2K
  games — its porting guide lists HCTP, WWE 2K26 and AEW Fight Forever, and
  a search of its tree finds no K22/K23/K24/K25 support. The lane's
  `K26Decode` harness is K26-specific (`AnimIT.Core.K26`). A K25 decoder
  does not exist in-hand.
- **No 2K25 game files in hand:** the 2K25 downloads were stuck (no seeders)
  when this lane ran; the `pwm-free/` 2K25 mods are character `.pac` files
  (models), not move clips; the 2K19 `.pac` files are JBOY character models
  (no move clips). Move clips live in the game's move archives, not in CAW
  mods.
- The delivery is therefore reconstructed on Bannon's real systems (§5) —
  the dive pipeline and the ragdoll knockdown are the game's own physics,
  not canned animation. Nothing here is presented as decoded 2K25 motion.

**Follow-up (do NOT do in this lane — the files are not downloaded yet):**
the re-hunt lane (2026-11-21 ~11:54) found **2K25 FitGirl v1.28 ALIVE**
(37 seeds, valid .torrent, staged paused in qB — resume first after the VM
disk expansion) and 2K24 FitGirl v1.24 with 30 live peers. Once 2K25 v1.28
lands: extract its move clip bank, check whether the K26 decoder reads K25
clips (or what differs), and decode the ladder-finisher motion for real —
the RKO / Rock Bottom / Spear class of clips, played from the ladder-top
position. The brick is built for the swap: the gate stays, the motion layer
(`doOnLadder` / `doDive` delivery) takes the decoded clip.

## 7. Sources

1. The SmackDown Hotel — WWE 2K25 hub (2K25 features): https://www.thesmackdownhotel.com/wwe2k25/ — "You can now perform Finishers and Signatures from the top of the Ladder like in the old games!"
2. GameRant — "How To Win A Ladder Match In WWE 2K25" (Apr 12, 2025): https://gamerant.com/wwe-2k25-how-win-ladder-match/ — climb/stand-atop steps, diving attacks from the top, "If you have a finisher stored at the top of the ladder, press RT/R2 + A/X."
3. GameRant — "How to Win a Ladder Match in WWE 2K24" (Mar 7, 2024): http://gamerant.com/wwe-2k24-ladder-match-guide-how-to-win/ — "grapple your stunned opponent… to perform a risky move from the top of the ladder."
4. RealSport101 — "How to climb a ladder in WWE 2K23": https://realsport101.com/article/how-to-climb-a-ladder-in-wwe-2k23 — "you can also perform a spectacular ladder finisher."
5. GameRant 2K23 ladder guide (via sanduno.weebly.com scrape): https://sanduno.weebly.com/blog/category/all — ladder-finisher assignment in Create-a-Moveset, RKO/Rock Bottom examples, no jump-required moves in the slot.
6. GameRant — "How To Do Catch Finishers in WWE 2K25": https://gamerant.com/wwe-2k25-how-to-perform-catch-finishers/ — catch-finisher table (RKO — Orton; Rock Bottom — Rock, Becky Lynch, Jacob Fatu).
7. ClutchPoints / Operation Sports — WWE 2K25 Super Finishers lists: https://clutchpoints.com/gaming/how-to-perform-finishers-super-finishers-in-wwe-2k25 and https://www.operationsports.com/wwe-2k25-finisher-super-finishers/ — top-rope finisher position rules ("against a grounded opponent").
8. 2K26 game data (in-hand): `~/workspace/bannon-2k26-movesets/out/library/2k26-moves.json` (14,999 named moves from real 2K26 v1.06 files; 26 ladder moves, 0 ladder finishers), `slot-map.json` (358 slots; finisher block 38–47, ladder slots 223–240), `slot_profiles.json` (slots 223–240 hold Scoop Slam 6 / Military Press Drop 3 / Head Kick 2 / TBD).
9. GameRant — "WWE 2K26 Removes 46 Wrestlers From the 2K25 Roster": https://gamerant.com/wwe-2k26-roster-removed-wrestlers/
10. Sportskeeda — "How to perform Super Finishers in WWE 2K26": https://hindi3.sportskeeda.com/esports/how-perform-super-finishers-wwe-2k26-and-known-super-finishers — Gunther lost Elevated Boston Crab; Lita's Super Finisher gone since 2K25.
11. Video Games Chronicle — Ringside Pass / stamina changes: https://www.videogameschronicle.com/news/wwe-2k26-makes-widespread-changes-to-its-ringside-pass-and-stamina-systems-following-player-criticism/
12. WCCFTech — "WWE 2K26 Devs on Core Changes, Cutting Last-Gen…": https://wccftech.com/wwe-2k26-interview-gamelay-changes-cutting-last-gen-the-island/amp/
13. Wikipedia — "WWE 2K26": https://en.wikipedia.org/wiki/WWE_2K26 — Byron Saxton removed from commentary (most modes); match-type additions.
14. USA Today — "WWE 2K26 review": https://wrestlingjunkie.usatoday.com/story/sports/wrestling/wwe/2026/03/05/wwe-2k26-full-review-additions-changes-new-features-pros-cons/88995628007/ — full 2K26 match-type list (no type removed).
15. AnimIT (isMrSUL/AnimIT), porting guide — K26-only 2K support: `~/workspace/bannon-decrypted/clips-animit/animit/docs/PORTING_GUIDE.md` (local copy; upstream: github.com/isMrSUL/AnimIT).
16. 2K25 re-hunt report: `~/workspace/downloads-rehunt/REPORT.md` (2026-11-21 ~11:54) — 2K25 FitGirl v1.28 alive (37 seeds), staged paused.
