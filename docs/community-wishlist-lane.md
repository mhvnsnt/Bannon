# Bannon — Community wishlist lane report

- Date: 2026-11-22
- Lane: community long-requested features ("they should have made this a feature a long time ago")
- Companion doc: `~/workspace/bannon-removed-features.md` (69 removed features — read first; this lane goes BEYOND it)
- Brick: `~/workspace/bannon-comebacks-multiman/BANNON_COMMUNITY_FEATURES.json` (40-entry feature registry)
- Status: **DRAFT — nothing here is merged or live. No feature is claimed as built, wired, or in Bannon.**

## 0. What this lane is and is not

The removed-features doc answers "what did 2K take out?" This lane answers a different question: **"what does the community keep asking for, year after year?"** The two lists overlap in places (Create-A-Story, OMG Moments, backstage OMGs, custom music/titantron, commentary depth) — those entries are cross-referenced, not re-researched. The rest is new: features that were never in 2K, features that came back gated or shallow, and features 2K only just shipped in 2K26 that Bannon should ship better from day one.

**Method:** web research 2026-11-22 across GameDaily's most-requested 2K26 list, Reddit r/WWE2K sentiment via reviews and forums, Operation Sports forums, SmackDown Hotel, GameFAQs, GamesRadar, TheGamer, Windows Central, and 2K's own press releases. Every entry carries `verified: true` only when at least one cited source supports the claim; 9 of 40 are flagged `verified: false` and the gap is stated in the entry. Do not present an unverified entry as a sourced community ask.

**Headline correction — the premise is partly wrong, again.** Several of the most-requested items are NOT missing from 2K26: intergender matches returned in 2K25, the Universe Draft returned in 2K26, double-title matches returned in 2K24, Ref Bump is brand-new in 2K26, and 2K26 ships an extensive per-system slider set. The community complaint in 2026 is usually **gating, shallowness, or usability** — blood off in intergender, MITB cash-in "complex and frustrating", sliders that exist but a Universe AI booker that ignores its own settings, a crowd that has dynamic signs but still feels "lifeless". Bannon's edge is not restoring these; it is shipping them **ungated, wired, and obeyed** from day one.

**Fit note:** nothing in this list was rated out of scope. The owner's direction is to get everything in (100% of 2K26 + all other games' systems + Bannon's own), so the fit split is 33 build-now / 7 build-later, 0 out-of-scope. Build-later means a pipeline Bannon does not have yet (voice commentary, perf headroom for 8+ wrestlers, crowd-prop animation work), not a rejection.

## 1. Ranked community wishlist table

Rank = community demand × Bannon fit × cheapness given files in hand. Full design notes live in the JSON brick (`bannon_design`, `engine_hook`, `clip_asset_gap` per entry).

| Rank | ID | Feature | 2K26 status | Verified | Bannon fit |
|---|---|---|---|---|---|
| 1 | C01 | Intergender matches, full parity (blood on) | Returned 2K25, blood OFF in intergender | ✓ | build now |
| 2 | C02 | Referee KO / ref bump depth | BRAND NEW in 2K26 (Ref Bump Payback) | ✓ | build now |
| 3 | C11 | Create-A-Story / Story Designer | Still missing; #2 most-requested | ✓ | build now |
| 4 | C03 | Per-system difficulty sliders, wired | Sliders exist in 2K26; Bannon's schema is stored-only | ✓ | build now |
| 5 | C07 | Dynamic crowd — signs, chants, reactions | Signs dynamic in 2K26; crowd still "lifeless" | ✓ | build now |
| 6 | C06 | Royal Rumble entry-number + elimination-order control | Partial (Universe influence only) | ✓ | build now |
| 7 | C04 | MITB cash-in anytime, simple | Exists since 2K19; 2K25 version "complex and frustrating" | ✓ | build now |
| 8 | C08 | Backstage free-roam → parking lot → crowd fighting | 2K26 has transitions; crowd fighting still "lame" | ✓ | build now |
| 9 | C10 | Injury / suspension / morale engine, Universe-wide | MyGM-only in 2K26 | ✓ | build now |
| 10 | C09 | Tag / faction chemistry + faction wars | Creation exists; chemistry is MyFACTION-only | ✓ | build now |
| 11 | C05 | Double-title matches + title unification | Double titles back 2K24; unification unverified | ✗ (unification half) | build now |
| 12 | C13 | Custom music + custom titantron import | Still missing; #5 most-requested | ✓ | build now |
| 13 | C12 | Dynamic commentary — per-show teams, fresh lines | Still stale; Booker T + Barrett added 2K26 | ✓ | build later |
| 14 | C14 | No creation caps (unlimited CAS/image slots) | #1 most-requested; 2K26 doubled to 200/2,000 | ✓ | build now |
| 15 | C29 | Brand split / draft / trade, Universe-wide | Draft returned 2K26; MyGM trades exist | ✓ | build now |
| 16 | C15 | Manager interference depth | 2K16 depth; now GM-only/gated | ✓ | build now |
| 17 | C16 | Run-in frequency control | Sliders exist in 2K26 | ✓ | build now |
| 18 | C18 | Environmental finishers (car, trailer, truss, cart) | 2K18 OMGs; 2K26 Scrapyard/cart/Dumpster | ✓ | build now |
| 19 | C19 | Table-break physics (dynamic, stackable) | Improving in 2K26; still canned at heart | ✓ | build now |
| 20 | C38 | Ragdoll physics on falls and big spots | NEW in 2K26, best-received change | ✓ | build now |
| 21 | C25 | OMG Moments system return | System gone since 2K20; moves survive | ✓ | build now |
| 22 | C26 | Simulation vs Arcade — a real toggle | Pieces exist; split is not explicit | ✓ | build now |
| 23 | C22 | Pinfall realism (finisher influence, dirty pins, ref vision) | Sliders exist; dirty pins unverified past 2K16 | ✓ | build now |
| 24 | C30 | Create-a-championship depth | 103 titles in 2K26; lineage/interim gaps | ✓ | build now |
| 25 | C28 | Create-a-show depth (AI booker obeys settings) | Creation exists; booker ignores settings | ✓ | build now |
| 26 | C36 | Match-start actions (handshake/staredown/cheap shot) | NEW in 2K26 | ✓ | build now |
| 27 | C37 | Interactive entrances (trigger pyro/crowd play) | NEW in 2K26 | ✓ | build now |
| 28 | C39 | Special Guest Referee depth (bias) | Extended to 30 types in 2K25; bias unverified | ✓ | build now |
| 29 | C23 | Count-out / DQ depth (ref discretion, double outcomes) | Basic rules exist; depth ask unverified | ✗ | build now |
| 30 | C21 | Ladder climb speed / stamina (winded climber) | Winded system exists; climb link unverified | ✗ | build now |
| 31 | C24 | Springboard / top-rope dive variety | Broadly present; variety ask unverified | ✗ | build now |
| 32 | C20 | Weapon durability + throwable weapons + weapon finishers | Throwing in since 2K24; durability unverified | ✗ | build now |
| 33 | C17 | Crowd as weapon (Def Jam style) | Shallow since 2K17; Def Jam way never in 2K | ✓ | build later |
| 34 | C32 | Bar brawl / Scrapyard-style environment match | Scrapyard NEW 2K26; bar half unverified | ✗ (bar half) | build later |
| 35 | C40 | Iron Man / Iron Survivor multi-man variants | Asked; closest shipped is 3 Stages of Hell | ✓ | build now |
| 36 | C27 | More wrestlers on screen (beyond 8) | 2K raised 6→8; fans want more | ✓ | build later |
| 37 | C31 | Women's tag titles depth (per-show, injury cover) | Titles exist; depth ask unverified | ✗ | build later |
| 38 | C33 | Chain wrestling depth (tags, multi-man) | Returned 2K25, 1v1 only; extension unverified | ✗ | build later |
| 39 | C34 | Backstage OMG Moments | Removed 2K22; cross-ref L20 | ✓ | build now |
| 40 | C35 | Faction wars — stable-vs-stable season arcs | No Universe system; named ask unverified | ✗ | build later |

**Overlap with the removed-features doc:** C11 (= M20 Create-A-Story), C13 (= M25/M26 custom music/titantron), C25 (= L1/L6 OMG system), C34 (= L20 backstage OMGs), C12 (partial M27 commentary), C18 (partial L20), C20 (partial G16 weapon finishers), C22 (partial G8/G9), C29 (partial M17 draft), C33 (partial G1 chain wrestling), C39 (partial M1 guest referee). Those entries are ranked here by community demand; the last-game research lives in the removed-features doc, not repeated here.

## 2. Design notes — top 10 Bannon should build first

### #1 — C01 Intergender matches, full parity (blood on)
**Why first:** the single most symbolic "they should have made this a feature a long time ago" item, and the cheapest win on the list. 2K took 16 years to bring intergender back (absent since SvR 2009, returned 2K25) and still gates it — blood is turned off for intergender fights in 2K25 (GamingBolt). Bannon has no licence-holder conservatism to respect: delete gender from the match-rule eligibility check, run the same blood/bruise/welt rules for every body, support mixed Rumbles and mixed tags. **Engine hook:** VPW2/AKI rule matrix — remove the gender gate. **Gap:** paired-move coverage check across mixed-size pairings in the 4,829-clip banks; weight-detection resolver must not block small-vs-large intergender lifts.

### #2 — C02 Referee KO / ref bump depth
**Why second:** a trope "so key to wrestling for decades, that's never been in the game before" — until 2K26 shipped it as a Payback (GamesRadar). Bannon should not copy the Payback; it should build the full system 2K only hinted at. Ref as a state machine: down (timer), groggy (slow counts), intimidated (Bully — fast counts), biased (Wrestling Empire's referee-bias stat, in hand). While the ref is down: no-count window, weapons/DQ chaos, second-ref run-in. Ref bump is a deliberate input with risk (DQ if seen, fine if not), not a meter spend. **Engine hook:** ref state machine + pin-count clock driven by ref state + DQ-witness rule from the Wrestling Empire decomp (PR #140). **Gap:** ref-down / slow-count / argue / eject clips — search 2K26 banks for `Ref*` / `Referee*`; the Special Referee control set is already documented (2K25 controls guide).

### #3 — C11 Create-A-Story / Story Designer
**Why third:** #2 most-requested 2K26 feature (GameDaily), with a Change.org petition, and the removed-features doc already proved the tooling exists in-repo: 167 `UNI_Action` story actions. Build it standalone, not Universe-gated: pick roster, write scenes from the action registry, branch on match outcomes, share as a file (offline Community Creations equivalent). Same tooling powers Bannon Story Mode (OTTR books), so this is one build serving two owner goals. "No need to set up feuds and rivalries before developing a story; you can dive right into it" (GameDaily) is the acceptance test. **Engine hook:** 167 UNI_Action registry + Story Mode tooling. **Gap:** none for v1 — uses existing cutscene/promo actions and arena sets.

### #4 — C03 Per-system difficulty sliders, wired to real consumers
**Why fourth:** 2K26 already ships the slider list Bannon needs (AI reversal rates per situation, run-in frequency, Referee Down Time, Pin Kickout Difficulty, Finisher Influence, Stamina Cost/Recovery, Rollout Frequency, Vitality Regen — GameRant/Operation Sports presets). And Bannon already HAS the schema rows (`K26_SETTINGS_SCHEMA`: blood, weight detection, stamina, minigames, chain wrestling, rope break) sitting stored-only with no engine consumer (PR #170). This is a wiring job, not a research job: one settings consumer layer, every system reads it. Wire the stored rows first, then extend with 2K26's full list. **Gap:** none — data-only.

### #5 — C07 Dynamic crowd (signs, chants, reactions tied to momentum)
**Why fifth:** the #1 presentation complaint in 2K26 reviews, even after 2K26 added dynamic signs. CM Punk's IGN session proved signs can shift with momentum (signs flipped Punk→Rey as momentum shifted); Analog Stick's review still calls the crowd "a massive disappointment... rarely cheer or engage... lifeless", and TheSportster notes the same robotic repeated motions. Bannon's crowd is a system, not wallpaper: momentum meter drives sign text, chant selection, stand/sit waves, face/heel boo-cheer mix, "This is awesome" / "You suck" triggers on big spots, and crowd noise ducking under commentary. Crowd signs are editable textures. Arena fill density per show size — no empty-aisle WrestleMania. **Engine hook:** momentum/heat system → crowd director → arena-profile crowd-density field (37 arena profiles in hand). **Gap:** crowd animation variety + sign texture set + chant audio stems; no wrestler clips needed.

### #6 — C06 Royal Rumble entry-number + elimination-order control
**Why sixth:** the booking control Universe players have wanted since the mode existed. 2K lets you influence entrants "through rivalries and storylines" and randomises exhibition order; 2K14 players resorted to a menu workaround (uncheck all participants) to force an order. Bannon gives a booking sheet: 30 slots, entrant per number, eliminator + elimination order per entrant (or leave random), adjustable interval (90s default), Kofi-style save-spot toggle, winner's WrestleMania title choice. Works in exhibition, Universe, and Story Mode; sim respects the sheet. **Engine hook:** Rumble director (entry queue + elimination script + interval timer) on the 33-type match registry. **Gap:** Rumble elimination clips — search 2K26 banks for `Rumble*` / `Eliminat*`.

### #7 — C04 MITB cash-in anytime, simple
**Why seventh:** the feature exists in 2K and is still the complaint, which makes it a pure usability win. Announced / mid-match / post-match cash-ins exist since 2K19 and improved in 2K26 (any eligible title, during or after any match) — but GameRant calls 2K25's version "one of the most complex and frustrating elements... requires extensive adjustments", and a GameFAQs thread says "MITB is pretty pointless if u cant cash in when u want". Bannon's version: one button, three choices, always available, no rivalry prerequisite, no Superstar↔Classic mode-switching dance, works in exhibition, Universe, PLEs, and Story Mode. Briefcase is a title-slot object with holder + target title + 1-year expiry. **Engine hook:** title-slot registry + cash-in director (3 triggers) + match-type mutator (1v1 → Triple Threat mid-match). **Gap:** briefcase run-in entrance + cash-in announcement clips.

### #8 — C08 Backstage free-roam → parking lot → crowd fighting chain
**Why eighth:** 2K26 finally built the transitions (ring → ramp → backstage → balcony/car-window finish, Dumpster match in a parking lot, Scrapyard environment) but the GameFAQs 2K26 review still says "crowd-fighting continues to be lame" and old games still win on microwaves/speakers/pinball/garbage-truck spots. Bannon builds one continuous falls-count-anywhere space with no mode wall between zones — the transition is a doorway, not a loading screen — and fights THROUGH the crowd, not beside it (fans part, react, hand you things). Interactive props everywhere (2K24 already has elevator, control-room glass, vending machine with throwable sodas; Bannon adds car windows, balconies, crowd barriers as fight surfaces). **Engine hook:** arena as connected zones + prop-interaction registry + Def Jam FFNY crowd/environment reference (recomp in hand). **Gap:** zone-transition clips, car-window throw, crowd-parting reactions; backstage OMG clips are the removed-features L20 gap.

### #9 — C10 Injury / suspension / morale storyline engine, Universe-wide
**Why ninth:** the removed-features doc's verdict stands — "No deep injury system ever existed in 2K to recover. Build it" (G21). 2K26 confines injuries, stamina, and morale to MyGM (50-week seasons, increased injury times, Mid-Season Push boosting stamina+morale of 6 stars, cancelled promos if injured). No source found for injuries/suspensions/morale as Universe story systems. Bannon builds it Universe-wide: health (limb damage persists between shows), pain 0–10, injury table (type, weeks out, aggravation risk if worked hurt), morale (booking, wins/losses, pay, promises kept), suspensions (attacking officials, refusing matches). Injuries write people off TV, force title vacating + interim champs, and feed comeback stories. Wrestling Empire's health/pain/injury model (in hand) is the reference. **Engine hook:** wrestler state record persisted across shows + injury roll on damage events + 167 UNI_Action hooks + title-vacate rule. **Gap:** injury-sell animations (mostly reuse existing sell/hurt clips); stretcher/brace props needed.

### #10 — C09 Tag / faction chemistry + faction wars
**Why tenth:** team/faction CREATION exists in 2K (max 5 members, team finisher, joint entrances) and 2K26's MyFACTION adds "Faction Chemistry boosts" — but only in the card mode. In Universe/exhibition, teams are cosmetic groupings: no chemistry stat, no stable-vs-stable war booking. Bannon: chemistry 0–100 per pairing (grows with matches together, drops with betrayals/losses), driving double-team success, tag timing, blind-tag frequency, and team-finisher availability; plus faction-war arcs in Universe (members, points, war-ender match — WarGames/Elimination — standings, trophy). Betrayal/turn actions feed the injury/morale engine (C10). **Engine hook:** pairwise chemistry table + double-team success modifier + faction-war arc type in Universe story actions. **Gap:** free-form double-team clips are the removed-features G18 gap (last 2K20; corner version in 2K26) — search 2K26 banks for `DoubleTeam*` / `TagTeam*`.

## 3. What 2K26 already shipped that Bannon must match or beat on day one

These are not wishlist items anymore — they are the 2026 baseline. Bannon matching them is table stakes; the design notes above say how to beat them.

- **Intergender matches** (2K25) — Bannon beats by removing the blood gate (C01).
- **Ref Bump Payback + Bully Payback** (2K26) — Bannon beats with a full ref state machine (C02).
- **Universe Draft + Universe Wizard + Watch Show** (2K26) — Bannon matches from day one (C29, C28).
- **MITB cash-in on any eligible title, during/after any match** (2K26) — Bannon beats on simplicity (C04).
- **Stamina winded state + reversal rework** (2K26) — Bannon matches, then extends to ladder climbs (C21).
- **Ragdoll physics + Scrapyard + stackable tables + thumbtacks + shopping cart** (2K26) — Bannon matches via Rapier; owner direction already sets this architecture (C38, C19, C18).
- **Match-start actions + interactive entrances + Booker T/Wade Barrett commentary** (2K26) — Bannon matches the first two (C36, C37); commentary goes dynamic-text first (C12).
- **200 CAS / 2,000 image slots** (2K26, "in response to community demand") — Bannon beats by never capping (C14).
- **MyGM 50-week seasons, trades, morale, injuries, Superstar Journey perks** (2K26) — Bannon takes the systems Universe-wide (C10, C29).

## 4. Unverified — do not present as fact

Nine entries are flagged `verified: false` in the brick. They are included as design completions or Bannon-original extensions, NOT as sourced community asks:

- **C05 title unification** — double-title matches verified (returned 2K24); a unification mechanic is not verified anywhere.
- **C23 count-out/DQ depth** — basic rules verified; ref discretion / seen-vs-unseen / double-outcome depth not verified as a community ask.
- **C21 ladder climb speed/stamina** — winded system verified; the fatigue-to-climb link is not verified.
- **C24 dive variety** — dives/springboards broadly present; "variety" as a distinct complaint not verified.
- **C20 weapon durability** — throwing weapons verified (2K24); durability (bending chairs, splintering sticks) not verified as an ask.
- **C32 bar brawl** — Scrapyard verified (2K26); a BAR brawl as a distinct ask is not verified (the "bar fight" line is a reviewer comparison for Bloodline Rules).
- **C31 women's tag titles depth** — titles verified to exist; per-show titles / contender ladders / injury cover not verified as an ask.
- **C33 chain wrestling multi-man** — 1v1 chain return verified (2K25); tag/multi-man extension not verified as an ask.
- **C35 faction wars** — no named "faction wars" ask found; adjacent evidence only (MyFACTION chemistry, Island's three Orders).

Also: **crowd chants** (removed-features M28) remain not-verified as a standalone sourced claim — this lane verifies crowd SIGNS (2K26, Punk IGN session) and the lifelessness complaint, but chants specifically still need a dedicated source.

## 5. Gaps / next steps

1. **Clip-name search in the 2K26 banks** (4,829 clips) for: `Ref*`, `Rumble*`, `Eliminat*`, `Manager*`, `Distract*`, `RunIn*`, `LadderClimb*`, `Dive*`, `Springboard*`, `Car*`, `Trailer*`, `Truss*`, `Cart*`, `Backstage*`, `OMG*`, `DoubleTeam*`, `TagTeam*`, `Chain*`, `Pin*`, `CountOut*`, `Rollout*`, `MatchStart*`. Cheapest source for most clip gaps in this brick.
2. **Wire `K26_SETTINGS_SCHEMA` to consumers** (C03) — the single highest-leverage job in this brick; it unlocks the slider story for every system.
3. **Ref state machine first** (C02) — it is the dependency for C22 (dirty pins/ref vision), C23 (DQ depth), and C39 (guest-ref bias).
4. **Crowd director prototype** (C07) — signs + chants + reactions on the momentum meter; visible in every match, highest presentation return.
5. **Do not re-research the overlaps** — C11, C13, C25, C34 (and partials) already have last-game research in the removed-features doc; use it.
6. **Sources to chase later:** a dedicated Reddit r/WWE2K wishlist thread scrape (this lane used reviews/forums/press, not a direct subreddit scrape — a live-browser lane could pull the actual threads), and a source pinning crowd chants specifically.

## 6. Sources

- GameDaily — 5 Things Fans Want To See The Most In WWE 2K26 (CAS slots, Create-A-Story, commentary, match types/weapons, custom music/titantrons): https://gamedaily.com/features/5-things-fans-want-to-see-the-most-in-wwe-2k26
- Take-Two / 2K — WWE 2K26 announcement (4 new match types, intergender, draft in Universe): https://www.take2games.com/ir/news/best-world-cm-punk-graces-wwer-2k26-cover-four-new-match-types
- TotalGamingNetwork — WWE 2K26 features round-up (200 CAS slots, MyGM, Universe Draft): https://totalgamingnetwork.com/3543299-wwe-2k26-released-for-all-but-standard-edition-owners
- 2K Newsroom — WWE 2K26 Ringside Report (gameplay, Scrapyard, Dumpster, commentary team): https://newsroom.2k.com/news/wwe-2k26-gameplay
- 2K Store — WWE 2K26 page (interactive entrances, new crowd interactions, commentary): https://store.2k.com/game/buy-wwe-2k26
- PWTorch — 2K26 dev press conference (stamina/reversal rework, dynamic table breaks, barricade fighting): https://www.pwtorch.com/site/2026/01/30/radicans-take-thoughts-on-wwe-virtual-press-conference-with-wwe-2k26-game-developers/
- Windows Central — WWE 2K26 MyGM/Universe/Creation Suite (injuries, morale, double-booking, draft, MITB): https://www.windowscentral.com/gaming/wwe-2k26-has-unleashed-a-mountain-of-new-gameplay-information-and-its-packed-with-changes-and-additions-for-mygm-universe-and-the-creations-suite
- PWInsider — WWE 2K26 plans (match types, intergender, Universe Draft): https://PWINSIDER.COM/article/204584/cm-punk-showcase-new-match-types-gameplay-updates-and-more-wwe-2k26-video-game-plans-revealed-ahead-of-march-release.html?p=1
- SmackDown Hotel — WWE 2K26 championship titles (103 titles, Create-A-Championship): https://www.thesmackdownhotel.com/news/wwe2k26/wwe-2k26-championship-titles-full-list-of-all-championships
- SmackDown Hotel — WWE 2K26 MyGM full guide (trades, Superstar Journey, Invasion promos): https://www.thesmackdownhotel.com/news/wwe2k26/wwe-2k26-mygm-mode-full-guide-all-features-tips-tricks
- SmackDown Hotel — WWE 2K25 (intergender return, Bloodline Rules run-ins, SGR 30 types): https://www.thesmackdownhotel.com/wwe2k25/
- SmackDown Hotel — WWE 2K18 OMG Moments & Skills (car finishers, semi-trailer, truss): https://www.thesmackdownhotel.com/guides/wwe2k18/wwe-2k18-all-skills-omg-moments-full-list-details
- SmackDown Hotel — WWE 2K18 features (parking lot brawl, free-roam backstage, crowd system): https://www.thesmackdownhotel.com/news/wwe2k18/massive-wwe-2k18-info-round-up-new-graphics-engine-8-man-in-ring-create-a-match-gameplay-mycareer-universe-and-more
- GamingBolt — WWE 2K25 everything to know (intergender, blood off in intergender, chain wrestling): https://gamingbolt.com/wwe-2k25-everything-you-need-to-know
- GamingBible — WWE 2K25 review (blood/welts, barricade dive, weight detection, intergender): https://www.gamingbible.com/reviews/wwe-2k25-review-200873-20250314
- Shacknews — WWE 2K25 review (intergender, Underground, Bloodline Rules as bar fight, Island): https://www.shacknews.com/article/143355/wwe-2k25-review-island-of-relevancy
- WhatCulture — WWE 2K25 early reviews (commentary, SGR extension, Universe PLEs): https://whatculture.com/gaming/wwe-2k25-early-reviews-13-major-details-we-learned
- GameRant — WWE 2K25 MITB cash-in guide ("most complex and frustrating"): https://gamerant.com/wwe-2k25-how-to-cash-in-money-in-bank/
- GameRant — WWE 2K26 best sliders for realism: https://gamerant.com/wwe-2k26-best-sliders-for-realism-most-realistic-settings-gameplay-balancing/
- UMA Technology — WWE 2K26 realistic sliders (Operation Sports preset, run-in/ref sliders): http://umatechnology.org/wwe-2k26-settings-that-make-matches-feel-more-realistic/
- GamesRadar — WWE 2K26 review (Ref Bump + Bully Paybacks, stamina cooldown bar): https://www.gamesradar.com/games/wwe-2k/wwe-2k26-review/
- TheGamer — WWE 2K26 ragdoll physics ("best thing to happen in decades", sim vs arcade): https://www.thegamer.com/ragdoll-physics-are-the-best-thing-to-happen-to-wwe-2k-in-decades/
- TheGamer — WWE 2K26 match types guide (DQ/count-out rules, cage/climb minigames): https://www.thegamer.com/wwe-2k26-all-match-types-explained/
- GameSandwich — WWE 2K26 review (stamina winded, grapple-and-drive, physics, Scrapyard): https://www.gamesandwich.com/wwe-2k26-review/
- 1upgeeks — WWE 2K26 review (winded stamina, collision physics, table spots): https://1upgeeks.com/wwe-2k26-review/
- Analog Stick Gaming — WWE 2K26 review (crowd "massive disappointment", lifeless): https://www.analogstickgaming.com/game-reviews/post-title
- XboxPlay — WWE 2K26 review (commentary "still repeats lines", Universe needs updates): https://xboxplay.games/wwe-2k26/wwe-2k26-review-is-the-new-myrise-mode-the-best-in-the-series-71733
- TheSportster — Things holding WWE 2K back (crowd, commentary, 6→8 onscreen): https://www.thesportster.com/things-holding-wwe-2k-series-from-greatness-crowd-universe-mode-realism/
- WrestlingHeadlines — CM Punk IGN session (dynamic crowd signs shifting with momentum): https://wrestlingheadlines.com/cm-punk-breaks-down-wwe-2k26-realism-ratings-why-that-wouldnt-happen-in-real-life/
- GameFAQs — WWE 2K26 review (match-start actions, ring→backstage→parking lot, crowd fighting "lame"): https://gamefaqs.gamespot.com/pc/616991-wwe-2k26/reviews/180310
- GameFAQs — 2K24 Universe thread (AI booker ignores settings, MITB can't cash in on PLEs): https://gamefaqs.gamespot.com/boards/445403-wwe-2k24/80758685
- Bleacher Report — WWE 2K17 wishlist (crowd fighting, ragdoll, weight detection, Create-a-Story): https://bleacherreport.com/articles/2637528-wwe-2k17-wishlist-17-suggestions-to-improve-upcoming-wrestling-game
- Bleacher Report — WWE 2K16 managers (ref ejects Woods, Enzo pulls ref out, apron distracts): https://bleacherreport.com/articles/2573044-wwe-2k16-latest-news-and-buzz-for-week-of-sept-28
- Cultaholic — WWE 2K24 new features (double title matches, backstage brawl 4-player, throw weapons): https://staging.cultaholic.com/posts/list-of-new-features-announced-for-wwe-2k24
- TheKoalition — WWE 2K24 review (throw weapons, climb announce tables, blood): https://thekoalition.com/2024/wwe-2k24-xbox-series-x-review
- RealSport101 — WWE 2K23 MITB cash-in (announced/surprise/post-match): https://realsport101.com/article/wwe-2k23-how-to-cash-in-money-in-the-bank
- RealSport101 — WWE 2K25 controls (Special Referee control set): https://realsport101.com/article/wwe-2k25-controls-guide
- VGR — WWE 2K19 MITB create/cash-in: https://vgr.com/wwe-2k19-money-in-the-bank-how-to-create-and-cash-in-the-mitb-briefcase/
- GamesLatestNews — WWE 2K23 tag teams/factions guide (5 members, team finisher): https://gameslatestnews.com/2023/04/18/mastering-wwe-2k23-tips-for-creating-tag-teams-and-factions/
- GamePur — WWE 2K22 GM interference in MyGM: https://www.gamepur.com/guides/wwe-2k22-how-to-get-a-gm-to-interfere-in-a-match-in-mygm
- BluntMag — WWE 2K26 Universe/Community Creations (Draft "after years of fan demand"): https://bluntmag.com.au/gaming/wwe-2k26-universe-mode-community-creations-updates/
- BleedingCool — WWE 2K26 Creations & Universe: https://bleedingcool.com/games/wwe-2k26-reveals-more-details-about-creations-universe-mode/
- KeenGamer — WWE 2K26 overview (MyFACTION Faction Chemistry, run-ins): https://www.keengamer.com/games/wwe-2k26/
- 2K.com — WWE 2K26 official page (MyGM trades, MyFACTION chemistry, Universe Draft): https://2k.com/games/wwe-2k/wwe-2k26/
- Operation Sports forums — Universe/GM advice thread: https://forums.operationsports.com/forums/forum/combat-sports/wwe-2k-and-other-wrestling-games/864922-game-advice-recommendation?postcount=2
- tekingame — WWE 2K26 first look / wishlist (soft-body physics, fatigue, Create-a-Story, dynamic tables): https://tekingame.com/en/blog/wwe-2k26-first-look-gameplay-features-roster-leaks-wishlist
- The Sporting Tribune — WWE 2K25 Island / blood in women's matches: https://www.thesportingtribune.com/2025/02/13/paul-heyman-intrdouces-wwe-island-mode
- Workspace: `~/workspace/bannon-removed-features.md` (companion — 69 removed features, last-game research for the overlap entries).
