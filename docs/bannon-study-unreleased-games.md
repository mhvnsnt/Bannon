# Bannon — study: Casual Pro Wrestling, Neckbreaker, Ultra Violence
# (study them so heavily Bannon feels like they shipped)

- Date: 2026-11-22
- Method: public web research only (Steam pages, SteamDB, dev changelog/manual,
  Fightful, Daily DDT, review aggregators). No code copied, no proprietary
  assets taken, no pirated copies used.
- Owner correction that started this: "Casual Pro Wrestling IS out — findable as a
  free download on the internet, go get it. Neckbreaker and Ultra Violence may
  never release — study them so heavily that Bannon feels like they shipped,
  as good as theirs would have been or better."
- Companion: `bannon-systems-physics-mechanics.md` (first pass on all three games,
  plus UPW). This file goes deeper and **corrects** that file on CPW's price.

## 0. The correction that matters most — CPW is NOT free, legitimately

**There is no legitimate free download of Casual Pro Wrestling.**

- Steam: https://store.steampowered.com/app/1521100/Casual_Pro_Wrestling/
  — **$14.99**, Early Access, solo dev Patrick Dinklage, released 22 Dec 2023.
  Razer deals lists $11.24 lowest / $14.99 current.
- Demo: **not available** (srec.ai: "Demo | Not available"). No itch.io page found.
- The "free download on the internet" the owner saw is almost certainly one of:
  - **SteamUnlocked** (steam-unlocked.org) — a piracy site ("24,180+ titles …
    pre-installed game packages … without requiring Steam"). It lists CPW in its
    top downloads. **Do NOT use it.** Task instruction and basic legality both
    forbid pirated/cracked copies.
  - **GameLoop** (gameloop.com) — lists CPW as "$0 Free". That is an emulator /
    deal-aggregator listing, not a free game — it points back to the Steam game.
    Misleading, not a legitimate free copy.
- So: **CPW was NOT downloaded.** `~/workspace/bannon-study/casual-pro-wrestling/`
  is an empty directory. The legitimate route is a $14.99 Steam purchase (or a
  Steam key from an authorised reseller). If the owner wants it bought, that is
  a purchase decision, not a download — do not buy it unasked.
- Study below is therefore from the public record: Steam page, the official
  manual/changelog at casualprowrestling.com, SteamDB, and review aggregators.
  That is still a deep study — CPW's dev documents his systems in unusual
  detail in the changelog.

## 1. Casual Pro Wrestling — the full picture

### 1A. Identity and status

- Dev/publisher: Patrick Dinklage (solo). Engine: Unity (6000.3.17 as of
  v0.19.1, July 2026). Windows + Linux, Steam Deck Playable. 662.09 MiB on disk
  (511.92 MiB download, SteamDB depot 1521101).
- Early Access since 22 Dec 2023. Six years building from scratch before that,
  per the Steam page ("over the past six years … from scratch").
- **It is alive, not abandoned.** Latest version **0.19.3, 8 Oct 2026** (bug fix).
  0.19.2, 7 Oct 2026, added ladder matches. 0.19.1, 6 July 2026, added moves.
  0.19.0, 17 May 2026, added ladders + chain-wrestling minigame.
- In March 2026 the dev apologised for people thinking the game abandoned
  ("My, it's been a while… I shall start working on gameplay now!") and shipped
  Modding Update #2 instead of gameplay. Roadmap for 2026, in his words, is a
  mix of "We Got The Moves", "Dizzying Heights" and some of "Championship
  Material".
- Scale of the audience: all-time peak **24 concurrent players** (23 Dec 2023);
  last-30-days peak 6; 2 players live at the time of checking. Reviews: Very
  Positive, ~80–86% of 63–71 reviews (sources differ by date: 80% of 69 on
  pcgame.com, 85.71% / 54–9 on srec.ai, 88% audience score / 96 reviews on
  gamebrain.co).
- What players praise: ragdoll physics are "hilarious", "laugh out loud funny",
  "throwing steel steps in someone's face and seeing them get launched into the
  crowd is hilarious"; Create-A-Wrestler is "robust". What they complain about:
  bare-bones gameplay, unresponsive reversals, sluggish/unresponsive controls,
  inconsistent AI (blocks too much or is unresponsive), thin move set, no
  finishers yet.
- Official channels: https://casualprowrestling.com (manual + changelog),
  Discord https://discord.gg/wXWh9j8Kkc, YouTube @casualprowrestling,
  r/CasualProWrestling, Steam Workshop.

### 1B. The core feel — and why it matters for Bannon

CPW's own description, verbatim in spirit (Steam / MobyGames):

> "a unique blend between classical animation, giving you direct and intuitive
> control over your wrestler inspired by the approachability of genre classics,
> and ragdoll physics that kick in whenever a wrestler finds themselves on the
> wrong end of a maneuver."

**That is Bannon's validated model already, not the opposite of it.** The
earlier systems file said Bannon's physics lane "rejected full active ragdoll
per the CPW study". That is accurate — but the nuance matters: CPW itself is
**not** full active ragdoll. It is animation-led with ragdoll on the wrong end
of a move, on falls from height, and on weapon impacts. Neckbreaker is the one
that is full active ragdoll. So the owner decision is narrower than "become
CPW": Bannon already shares CPW's blend; the question is whether to go
**further toward Neckbreaker's** always-on active ragdoll, which is the
clunky-controls risk the lane flagged. Do not reverse that rejection silently —
it is an owner decision, flagged again in §5.

### 1C. Systems, in depth (from Steam page + changelog 0.14.7 → 0.19.3)

**Ragdoll / physics**
- Wrestlers ragdoll when falling down a certain height (0.19.0).
- Ragdoll muscle strength was "massively reduced" in 0.19.2 — "less situations
  where weapons and ragdolls fly around due to fast animations". I.e. the dev
  is *tuning ragdoll down* for control, the same tension Bannon faces.
- Collision vs detection were conceptually separated when scanning surroundings
  (running the ropes, being whipped into stairs, climbing the top rope, 0.19.0).
- Over-the-top-rope detection: a wrestler counts as over the top rope whenever
  they play the falling-over-the-rope animation, even if visually not over it;
  the "core position" evaluated is between thoracic spine and stomach; ragdoll
  on the apron used to prematurely revoke the decision (0.19.0).
- Non-uniform armature scales on imported wrestlers caused "funny but
  game-breaking glitches when they would ragdoll" — fixed 0.19.2. (Bannon
  parallel: truncated skin weights + undriven twist joints cause the same
  class of glitch on 2K rigs.)

**Weapons — the richest system in CPW, and the one to copy hardest**
- Verbs: strike with a weapon, **throw** it (opponent can catch), **place /
  arrange furniture** — set up a table to lay an opponent on, set a chair so a
  suplex seats the opponent upside-down on it. Weapons found standing around
  the arena and under the ring.
- Breakage: weapons break after several uses or when slamming somebody onto
  them; weaker weapons (brooms) fall apart after limited punishment; broken
  parts stick around at match end; the ring "can get very messy".
- Stacking: tables can be stacked; only the topmost stacked table can be
  picked up (0.19.2); tables cannot be stacked on tables not standing upright.
- Placement rules (0.19.2, all learned from bugs): weapons can no longer be
  placed into standing wrestlers; a weapon can only be placed onto another
  weapon if that weapon is not standing upright or has a flat top (e.g. a
  table); weapons no longer collide with other things while being carried;
  weapons physically react to strikes — dropkicking a ladder from the side may
  make it fall; when a weapon is dropped after a couple of hits, its
  "explosion" force now considers its mass, so tables don't fly around.
- Tables: mass increased in the physics engine (0.19.0) — "less prone to being
  kicked around like a balloon"; while being rolled onto a table, table–
  wrestler collisions are disabled to avoid the table moving "like crazy".
- Ladders (0.19.0–0.19.2): climb, walk on, and perform flying moves off
  tables; climb the entrance support structure; AI climbs ladders to perform
  flying moves if the situation allows (same logic as going to the top
  turnbuckle, ladders slightly preferred); a protective barrier around a
  climbed ladder stops opponents tipping it by walking into its side;
  wrestlers no longer auto-climb to the top — climbing to the top is an active
  decision (Climb button near the top), so you can choose top-rope jump vs
  grabbing the objective; folded ladders/tables count as navigation obstacles
  for AI (they used to get stuck walking through them).
- Stairs: ring stairs are themselves a weapon — they can be disassembled and
  picked up; as long as assembled they now have lower pickup priority than
  other nearby weapons, so they no longer get disassembled when other weapons
  are in reach (0.19.2). AI fetches large weapons (ladder, stairs) into the
  ring and used to pull them straight back out — fixed.
- Ladder match (0.19.2): six-person preset; briefcase hangs above the ring,
  first to grab it wins; on the ladder, press Special/Interact to grab, then
  win a minigame a couple of times to untie it; "No Disqualification" preset
  (same as singles, DQ + count-outs disabled); Weapon Around Ring option (four
  weapons of the selected type placed around the ring, CPW Arena only).
- New weapons in 2026: briefcase (0.19.1). AI in no-DQ matches fetches weapons
  from underneath the ring (0.19.0).

**Stats, weight, botches, fatigue**
- Stats and weight affect navigation and moves: smaller wrestlers faster, jump
  further; moves can be **botched** trying to lift too heavy an opponent, or
  fail from lack of skill or remaining stamina.
- 0.19.1: "Dramatically lowered the chance of botching a lifting action —
  including a fix of the botch chance computation, which was wrongly computed
  higher than intended." I.e. CPW's own botch rate was a bug, not a design
  triumph — Bannon should implement botches as a tuned probability, not copy
  CPW's old rate.
- Fatigue and momentum changes were re-evaluated and organised into categories
  for consistent results (0.19.0). Chain wrestling: button-mash contest
  replaced by a **timed button-press minigame** (0.19.0) — press when the cursor
  is in the "good" area; difficulty (width of the good area) set by the
  wrestler's condition and skill; whoever beats it first advances / counters.
  Kickout progress bars float above the wrestler's head and actively avoid
  overlapping (0.19.0).

**Moves and match rules**
- Standard actions: striking, grappling, running, climbing the ring, weaponry,
  "crazy stunts off places". New moves 0.19.1: Cutter (out of nowhere, plus a
  kicking variation), Fireman's Carry Facebuster / Knee to Face / Powerslam,
  Stunner (plus a no-kick variation), Hammer Punch (heavy strike). New moves
  0.16.0 (Sep 2025): moves against opponents running towards you.
- Win conditions, mix-and-match: pinfall, submission, DQ, count-out,
  over-the-top-rope elimination, rope break, first fall to a finish, falls
  count anywhere, automatic entering (every X seconds or once somebody is
  eliminated).
- **Still missing in CPW** (Steam page, honest list): no championship / career /
  booking modes yet (sandbox only, win/loss record meant to evolve); small move
  set; **no finishing moves yet**; no tag teams or team matches at all; entrances
  not unique ("lifeless placeholder entrance" — dev, Mar 2026: "We need
  lighting, we need pyro, we need camera changes, we need wrestler poses");
  ~20 entrance themes do not cover the whole 50-wrestler roster; no cage or
  ladder matches until 0.19.2 added ladders. Bannon already has or is building
  several of these — CPW is *behind* Bannon on finishers, tags, entrances and
  modes. Do not treat CPW as ahead across the board.

**Create-A-Wrestler / modding**
- Default roster: 50 wrestlers (30 male, 20 female), all made in CAW.
- CAW is built for combinatorial explosion: shaping + texturing/painting
  individual attire pieces creates "countless possibilities" from a small
  number of parts.
- Modding Update #2 (12 Mar 2026): **Community Content Creation Package for
  Unity** (Codeberg) — modders can import humanoid 3D models as wrestlers;
  custom entrance themes as mp3/ogg, shareable on Steam Workshop. This is the
  closest thing in any of the three games to a pullable system — and it is a
  *pattern* to copy (import pipeline + Workshop), not code to lift (Unity C#,
  does not drop into Bannon's JS/UE code).
- Couch multiplayer (multiple controllers, Remote Play Together since the
  beginning); networked multiplayer "not perfect, but functional". AI can
  wrestle a complete match on its own; AI "does pretty well for itself".

**What Bannon should take from CPW (priority order)**
1. Weapon verbs + breakage + stacking + placement rules — the whole §1C
   weapons block, as a single system. This is CPW's best idea and Bannon's
   PR #118 already owns tables / Create-A-Weapon / light tubes; CPW's
   placement/breakage rules are the spec to implement against.
2. Botch rule, tuned: lift failure by weight gap + skill + stamina, with the
   rate *measured* (CPW shipped it wrong and had to lower it).
3. Timed-press chain-wrestling minigame instead of button-mash (also a
   Neckbreaker-adjacent idea: struggle as a timed skill, not a mash).
4. Ragdoll-on-fall-height + reduced ragdoll muscle strength — the tuning
   direction, not full ragdoll.
5. Ladder-match rule set (briefcase, grab minigame, climb as an active
   decision, ladder barrier while climbed).
6. CAW combinatorial pattern + 3D-model import pipeline pattern + custom
   entrance-theme import. Bannon already has removable attire work in flight;
   CPW's import package is the model for it.
7. **Do not copy:** CPW's sluggish/unresponsive controls (top player complaint),
   its thin move set, its missing finishers/tags/entrances. Bannon's 2K26
   animation base is the answer to all three.

## 2. Neckbreaker: Visceral Pro Wrestling — Steve Masson

### 2A. Identity and status

- Steam: https://store.steampowered.com/app/3083730/Neckbreaker_Visceral_Pro_Wrestling/
  — **To be announced. Not yet available. No price. No demo. No download.**
  SteamDB: first seen 29 June 2024; store assets last modified 2 July 2024;
  trailer ("Gameplay Teaser Trailer", trailer 721535) dated 16 July 2024.
  Content: frequent violence/gore, general mature content. Full controller
  support. Windows.
- Dev/publisher: Steve Masson (solo, as listed). No publisher listed.
- **No public update found on the Steam page since July 2024** — over two
  years of silence on the store page at the time of writing (Nov 2026).
  The only newer public signs found:
  - A gist.ly summary of a YouTube roundup: Masson "incorporated a new feature
    that mimics a John Moxley spot from AEW, where a wooden spike gets stuck
    in a player's back upon certain moves" — no date on the summary, but the
    roundup also covers WWE 2K25 Switch 2 content, so it is 2025-era.
  - Lucha Joe (Facebook, 11 Sep 2026) promoting the unreleased game with
    footage of two wrestlers executing a neckbreaker in the ring, pitched at
    retro wrestling / sports gaming fans.
  - Home of Pro Wrestling lists it as TBA, "an announced indie title aiming
    for a darker, more realistic take … gritty, almost MMA-inspired".
  - Metacritic / GameFAQs list it with no reviews, no release date.
- Verdict: **unreleased, and the public record has gone quiet since mid-2024
  apart from clips.** Treat it as design-only, exactly as the owner said —
  it may never release. The Steam trailer is the primary source; I tried to
  download the public Steam microtrailer and the CDN path I constructed
  404'd — the trailer is watchable on the Steam page, not downloaded here.
  (A live-browser watch of the trailer is the one remaining study step that
  needs the parent agent's browser, not this subagent.)

### 2B. Systems, from the Steam page (the full feature list)

- **Physics-driven, active-ragdoll engine** — "the active physics system
  affects every grapple, slam and strike leaving no two impacts the same."
  This is the defining claim. Everything else hangs off it.
- **Environment as a weapon:** smash opponents into turnbuckles; **get
  tangled up in the ring ropes** (ropes as a physical constraint, not a
  visual); dive from a 20-foot balcony; use the environment.
- **Overexertion:** "Power through with extra strength, or feel the
  overexertion as you struggle to lift your opponent." Lifting is a struggle
  with a cost, not a binary can/can't.
- **Crowd momentum:** "Feed off the energy of the crowd to build momentum and
  give you the edge you need to get the 1-2-3." And: "Feel the energy of the
  crowd rise and fall with the match. The unique system influences your
  performance." A momentum meter fed by crowd pop, feeding back into
  performance — not just a cheer sound.
- **Deep grappling & strikes:** "a variety of moves with our dynamic grappling
  and striking system, making every hit feel distinct and impactful."
- **Weapons:** smash through tables, explode a light tube, dive from a 20 ft
  ladder, baseball bats, folding chairs, barbed wire, "various other household
  items". Blood: splatter and staining. Taunts include crotch-grabbing and
  middle fingers; some outfits "may be considered revealing".
- **Modes:** career (rookie to hall-of-fame, each match a new chapter),
  booker mode, sandbox mode (full control), knockout / round-robin
  tournaments, fully customisable match types, split-screen PvP.
- **Creation:** detailed creation suite (industry vet to local enhancement
  talent), moveset with adjustable moves, detailed entrance options;
  personalise the arena — colours, decorations, **choose between a four- or
  six-sided ring**.
- **Newer clip (2025-era):** wooden spike gets stuck in a player's back on
  certain moves (Moxley spot). I.e. persistent impalement / lodged-object
  state — a body-carried weapon/object that stays in the match.

### 2C. What Bannon should take from Neckbreaker (priority order)

1. **Active ragdoll as a layer, with a strength dial** — the euphoria-style
   layer Bannon already researches (`docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md`,
   Phase 4, LAYER DON'T REPLACE). Neckbreaker's "no two impacts the same"
   is the target *feel*; Bannon's route is 2K26 animation as the base layer
   (deterministic, readable, controllable) + active ragdoll on top, blending
   to full ragdoll on impact and back via get-up clips, with per-joint motor
   strength. That is already the owner's stated direction. The open question
   is how far the dial goes — see §5.
2. **Rope tangles** — ropes as physical constraints a body can get caught in.
   Bannon has `BANNON_ROPES` + Rapier chains for rope collision; a tangle
   state (limb caught, struggle to free, damage while tangled) is a new
   mechanic, not a new engine.
3. **Overexertion as a resource** — lifting costs a visible, spendable
   resource; struggling to lift a heavy opponent drains it and risks a botch.
   Maps to Bannon PR #118 "overexertion" + DI-06 victim resistance +
   poise-driven motors. CPW's botch rule is the failure side; Neckbreaker's
   overexertion is the cost side. Implement both together.
4. **Crowd momentum meter** — crowd pop feeds a momentum meter that feeds
   performance (damage / kickout / comeback). Bannon has `crowdReaction` on
   big impacts; extend it into a meter with UI, not just a cheer.
5. **20 ft balcony / environment dives** — Bannon dive tiers (PR #118) +
   velocity-clipped dives. The balcony is just a high dive platform with a
   landing zone; the hard part is the landing (ragdoll + fall damage +
   crowd pop), not the platform.
6. **Lodged objects** (wooden spike in the back) — a persistent body-carried
   object state: object sticks, stays through subsequent moves, affects
   selling / damage, can be removed. New, small, high-impact feel. Build it
   as a weapon-attach state, not a new weapon type.
7. **4- vs 6-sided ring choice in the arena creator** — already Bannon work
   in flight (six-sided ring mod / `build_sixsided_ring.py`). Neckbreaker
   confirms it as a first-class creator choice, not a gimmick.
8. **Career / booker / sandbox as three modes** — Bannon's OTTR story graph
   is the career spine; booker + sandbox are the other two modes to name
   explicitly in the mode list.
9. **Do not copy:** the M-rated gore/taunt package wholesale — blood
   splatter/staining is a Bannon canon decision (OTTR tone), not a default.
   And do not copy Neckbreaker's silence: Bannon ships in public, in
   small verifiable steps, with phone proof per PR.

## 3. Ultra Violence — Gackdaw

### 3A. Identity and status

- Creator: @Gackdaw, 14 years in the games industry, on the development team
  for the Arkham games. Dream: a wrestling game embodying "the insane
  brutality of backyard wrestling, deathmatches, and bloodshed".
- Sources (the only substantive public record found):
  - Fightful, 20 Sep 2020: "Ultra Violence Wrestling Game Developer Provides
    An Update On The Game" — interview with Dre41gaming.
    https://www.fightful.com/wrestling/ultra-violence-wrestling-game-developer-provides-update-game/
  - Daily DDT, 24 Sep 2021: "Ultra Violence video game preview".
    https://dailyddt.com/2021/09/24/ultra-violence-video-game-preview/
  - CRITICAL! podcast, 100th Episode Spectacular — Gackdaw segment at 7:37:14.
- **No Steam page found. No publisher. No crowdfunding (deliberate — Gackdaw
  does not want it). No confirmed release date. No price. No demo to download.**
- **No substantive public update found after Sep 2021** — five years of
  silence in the sources searched (Nov 2026). I cannot prove it is dead, and
  I will not claim it is; the honest statement is: no public update found
  since 2021, no store page, no publisher. Treat it as design-only and
  likely dormant — exactly the "may never release" the owner described.
- Positioning, per Daily DDT: "possibly the closest thing to a wrestling game
  cross-breeding with Mortal Kombat", "the goriest and most violent wrestling
  game in the history of video games", for "the Mortal Kombat, GCW, and
  Backyard Wrestling crowd", not the casual wrestling fan. Last violent
  wrestling game of that kind was Backyard Wrestling 1 and 2 (PS2/Xbox).

### 3B. Systems, from the 2020 interview + 2021 preview

- **Deathmatch logistics first.** "Ultra-Violence is going to focus more on
  the logistics of deathmatches than anything else." Not a sim with
  deathmatch moves bolted on — the whole game is organised around the
  deathmatch: weapons, surfaces, structures, blood.
- **Create-A-Weapon** and **Create-A-Ring** (with Create-A-Wrestler).
  Create-A-Ring lets you change the ropes **per side**: one side barbed wire,
  another side no ropes, another side a string of light tubes.
- **Ring destruction in layers** — tear up the ring mat to expose the boards,
  then remove the boards to expose barbed-wire netting underneath. The ring
  itself is a destructible, layered object with states (mat → boards →
  netting), not a static floor.
- **Six table scaffoldings.** Structures to climb / dive from / put people
  through, not just a table prop.
- **Crowd-thrown weapons** — the crowd throws weapons to you. The crowd is a
  weapon source, not scenery.
- **Roster, waves 1–2:** G-Raver, Ruckus, Lou King Sharp, Akira the Death
  Samurai, John Wayne Murdoch, Reed Bentley. Small roster by design, 8–16,
  "wrestlers from different eras". American deathmatches, not Japanese.
- **1v1 only at first, deliberately.** No tag teams, handicaps or fatal
  four-ways at launch — "When you add a third person into the mix, gameplay
  gets complicated to manage. If I start trying to do that, I'll probably
  never finish" (Gackdaw, Fightful). Scope discipline as a design value.
- **Real grapple moves, not just weapon melee.** Pre-alpha footage: two
  bald-headed jobbers smacking each other until one implants tattoo needles
  into the other's head; Ruckus showing off finishers on a jobber; latest
  gameplay (2021) shows a **reversal meter**, a **Tony Hawk-esque scoring
  system where you can link moves and taunts**, and Ruckus's finishing moves.
- **Bump/spot animation help** from Gorelando (Orlando Death Squads) — the
  promotion helped with "all the bump and spot animations". I.e. real
  deathmatch workers informed the selling/falling, not just the moves.

### 3C. What Bannon should take from Ultra Violence (priority order)

1. **Per-side ring configuration** — each side of the ring independently
   settable: ropes / barbed wire / no ropes / light tubes. This is a creator
   feature Bannon does not have and 2K26 does not have. Build it as a
   per-side ring-part property in the arena creator (the same creator-freedom
   work already in flight: move/place/scale/customise everything).
2. **Layered ring destruction** — mat → boards → barbed-wire netting, as a
   state machine with damage thresholds, visual states, and different
   bump/fall consequences per layer. Bannon's ring is currently a static
   kit; this is the deathmatch layer on top of it. One PR per layer.
3. **Create-A-Weapon** — build-a-weapon from parts (handle + head + extras:
   barbed wire, light tubes, thumbtacks, Legos). Bannon PR #118 already owns
   Create-A-Weapon; UV's version is the spec: parts, not presets.
4. **Six table scaffoldings** — climbable/diveable structures, distinct from
   a table weapon. Maps to Bannon's dive tiers + CPW's ladder/table-climb
   work; a scaffolding is a tall, stable platform with a breakable top.
5. **Crowd-thrown weapons** — crowd as a weapon source (fan throws a chair /
   bottle into the ring on a cue). Maps to Bannon's crowd system (the fans
   work in flight) + weapon spawners. Small, high-feel feature.
6. **Tony Hawk-style scoring: link moves + taunts into a combo score.**
   Bannon has damage / momentum; UV adds a *score* for chaining moves and
   taunts, with a reversal meter feeding it. This is a presentation +
   momentum system, not a physics system — cheap to build, big feel payoff.
   Reversal meter: a visible, fillable meter that gates reversals, instead
   of reversals being free / mash-based. (Compare CPW's timed-press
   chain-wrestling minigame — same problem, different answer; Bannon should
   pick one: timed-press or meter, not both.)
7. **Scope discipline: 1v1 first.** Gackdaw cut tags/handicaps/fatal-4-ways
   to finish. Bannon's equivalent discipline: ship 1v1 with the full
   animation + ragdoll + weapon stack working before multi-wrestler
   matches, even though CPW already does multi-wrestler. Do not let
   multi-wrestler scope delay the 1v1 feel.
8. **Real deathmatch workers informing bumps/spots.** Bannon's equivalent:
   OTTR canon + real 2K26 clips already do this for moves; for deathmatch
   selling, the spec is UV's: bumps onto netting/boards/tables need their
   own sell animations + fall-damage curves, not the normal mat sell.
9. **Do not copy:** the MK-style gore as a headline (tattoo needles in the
   head, etc.) — Bannon's violence level is an OTTR canon decision, and
   UV's whole identity is gore-first. Take the *systems* (per-side ropes,
   layered destruction, scoring), not the gore-first positioning.

## 4. Bannon implementation spec — one table

Bannon baseline (from `bannon-systems-physics-mechanics.md`, verified there):
Rapier **0.14.0 pinned (DI-04, do NOT bump)**; BPHYS grapple joints
(`BPHYS.linkGrab`, `stepGrapple`, `launchSlam`); trauma camera shake
(Eiserloh, 33× smoother); hit-stop law `min(12, 2+damage×slope+finisher?4+ko?3)`;
one impact router `routeImpact`; DI-06 victim resistance; slow-mo finisher-KO;
`BANNON_ROPES` / `BANNON_CLOTH`; 5-stage getup + 0.55 s invuln; `crowdReaction`;
euphoria-style active ragdoll, Phase 4 research
(`docs/rig-mechanics/EUPHORIA_ENDORPHIN_RESEARCH.md`, LAYER DON'T REPLACE);
2K26 animation as base layer, Bannon active ragdoll on top, Rapier as physics
world; open PRs #118 / #130 / #144 / #140 / #123.

| # | System (source game) | Bannon implementation | Depends on |
|---|---|---|---|
| 1 | Weapon verbs: strike / throw / place / stack; breakage by uses + by slam; mass-aware drop force (CPW) | New weapon-state module on BPHYS: carried / thrown / placed / stacked / broken; breakage counter per weapon; stacked-table rule (only topmost pickable); placed-weapon placement rules (no placing into standing wrestlers; onto flat-top only) | PR #118 (tables, Create-A-Weapon) |
| 2 | Botched lifts: weight gap + skill + stamina, tuned rate (CPW, corrected) | Lift-attempt check in the grapple seam (PR #130 move-execution): compute botch probability, show a tell, play a botch sell on failure. Rate measured in `phone_play`, not copied from CPW's old (buggy) rate | PR #130 |
| 3 | Overexertion as a resource (Neckbreaker) + struggle (CPW timed-press) | Lift/stuggle drains an overexertion meter; heavy lifts cost more; empty meter forces a botch or a drop. Pick ONE struggle input: timed-press (CPW) or reversal meter (UV) — not both | PR #118 overexertion; PR #130 |
| 4 | Active ragdoll layer, strength dial (Neckbreaker) | Euphoria layer on 2K26 base: per-joint motor strength, blend to full ragdoll on impact, back via get-up clips. Ship with the dial at Bannon's current setting first; owner decision to turn it up (§5) | Phase 4 euphoria research; 2K26 clips |
| 5 | Rope tangles (Neckbreaker) | Tangle state: limb caught in ropes (Rapier constraint), struggle-to-free input, damage while tangled | `BANNON_ROPES`, Rapier joints |
| 6 | Crowd momentum meter (Neckbreaker) | Extend `crowdReaction` into a visible momentum meter fed by crowd pop, feeding damage / kickout / comeback | Crowd work (fans plan) |
| 7 | 20 ft balcony / environment dives (Neckbreaker) + dive tiers | Dive platforms as arena parts with landing zones; velocity-clipped dive arcs; fall damage + crowd pop on landing | PR #118 dive tiers |
| 8 | Lodged objects (Neckbreaker, Moxley spike) | Weapon-attach state: object sticks in a body, persists through moves, affects selling/damage, removable | Weapon module (#1) |
| 9 | Per-side ring config: ropes / barbed wire / no ropes / light tubes (UV) | Per-side ring-part property in the arena creator; barricade/rope builders read it per side | Creator-freedom work; ring kit |
| 10 | Layered ring destruction: mat → boards → netting (UV) | Ring-floor state machine with damage thresholds, visual states per layer, different bump/fall consequences per layer | Ring kit |
| 11 | Create-A-Weapon from parts (UV) | Parts-based weapon builder in the creator (handle + head + extras) | PR #118 Create-A-Weapon |
| 12 | Table scaffoldings (UV) + ladder/table climb (CPW) | Tall stable climbable platform arena part, breakable top; climb + flying moves off it (CPW ladder logic: climb is an active decision, barrier while climbed) | Dive tiers; ladder-match rule |
| 13 | Crowd-thrown weapons (UV) | Crowd weapon-throw cue: on a trigger, a fan throws a weapon into the ring; weapon spawns as a loose physics body | Crowd system; weapon spawners |
| 14 | Tony Hawk-style score: link moves + taunts; reversal meter (UV) | Score/combo meter in the HUD; reversal gated by a fillable meter (or by timed-press — pick one, §3.6) | Impact router; HUD |
| 15 | Ladder match: briefcase, grab minigame, climb decision (CPW) | Match-type rule: briefcase objective, grab + untie minigame, ladder barrier, AI climbs for flying moves | PR #140 / match-engine rules |
| 16 | CAW combinatorial pattern + 3D-model import + custom entrance themes (CPW) | Import pipeline pattern for Bannon's creator: humanoid model import, mp3/ogg theme import, Workshop-style sharing | Creator work; removable attire |
| 17 | 4- vs 6-sided ring choice (CPW + Neckbreaker) | Ring-shape choice in the arena creator (already in flight: six-sided ring) | Six-sided ring work |
| 18 | Career / booker / sandbox modes (Neckbreaker) | Name the three modes explicitly; OTTR story graph is the career spine; booker + sandbox are the other two | OTTR story graph |

Verification per item: a live Toxin-vs-Locomotive-style match on the hosted
build (`132.145.194.139/bannon/BANNON_v150.html`) via `phone_play`, plus
`rig2k_probe` / `k26_play_truth` for animation items. No item is "done" on a
local census alone (deploy rule: new asset paths in both
`build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs`).

## 5. The owner decision — active ragdoll dial (flagged, not decided)

Bannon's physics-pullin lane **rejected full active ragdoll** per the CPW
study ("controls extremely clunky"). CPW itself is animation-led with ragdoll
on the wrong end — Bannon already matches that. Neckbreaker is the one that
is full active ragdoll, and its whole feel depends on it.

So the decision is precise, and it is the owner's, not mine:

- **Option A (current):** keep the animation-led blend — 2K26 animation base,
  ragdoll on impact / fall / incapacitation, euphoria layer on top. Closest
  to CPW, most controllable, safest on phone.
- **Option B (Neckbreaker direction):** turn the active-ragdoll dial up —
  physics affects every grapple, slam and strike, no two impacts the same,
  at the cost of control precision (the clunk CPW's players and Bannon's
  lane both flagged). Needs a strength dial + a per-move override, not a
  global switch, so strikes stay readable and only slams/falls go full
  ragdoll.

I did not reverse the rejection. The spec in §4 is written so either option
works: the layer exists in both, only the dial setting differs.

## 6. What was NOT downloaded, and why — the honest list

- **Casual Pro Wrestling: NOT downloaded.** No legitimate free copy exists.
  Steam $14.99, no demo. The "free" copies online are SteamUnlocked (piracy)
  and GameLoop (emulator listing). Not used. Legitimate route: buy on Steam.
- **Neckbreaker: NOT downloadable.** TBA, no price, no demo, no store assets
  since July 2024. Trailer watchable on Steam; my attempt to download the
  public microtrailer from a constructed CDN URL 404'd — not pursued further.
  Needs a live-browser watch, not a download.
- **Ultra Violence: NOT downloadable.** No store page, no publisher, no demo,
  no public update since Sep 2021. Design-only by necessity.
- **No code or assets were copied from any of the three games.** This file is
  a design/systems study only, which is what the task asked for.

## Sources

- CPW Steam: https://store.steampowered.com/app/1521100/Casual_Pro_Wrestling/
- CPW manual/changelog: https://casualprowrestling.com/manual/
  and https://casualprowrestling.com/manual/changelog/ (v0.19.3, 8 Oct 2026)
- CPW SteamDB: https://steamdb.info/app/1521100/ (depot 662.09 MiB; charts:
  all-time peak 24, last-30-days peak 6)
- CPW reviews: pcgame.com (80% of 69), srec.ai (85.71%, demo not available),
  gamebrain.co (88% / 96 reviews), Deku Deals / Razer deals ($14.99, $11.24 low)
- CPW Modding Update #2: https://steamcommunity.com/app/1521100/allnews/
  (12 Mar 2026, Community Content Creation Package, Codeberg; custom themes)
- Neckbreaker Steam: https://store.steampowered.com/app/3083730/Neckbreaker_Visceral_Pro_Wrestling/
- Neckbreaker SteamDB: https://steamdb.info/app/3083730/ (first seen 29 Jun 2024;
  assets last modified 2 Jul 2024; trailer 16 Jul 2024)
- Neckbreaker Moxley-spike clip: gist.ly YouTube roundup (2025-era, via
  https://gist.ly/youtube-summarizer/exciting-updates-wwe-2k-returns-to-nintendo-switch-2-new-content-revealed)
- Neckbreaker Lucha Joe post: Facebook, 11 Sep 2026
- Ultra Violence Fightful: https://www.fightful.com/wrestling/ultra-violence-wrestling-game-developer-provides-update-game/ (20 Sep 2020)
- Ultra Violence Daily DDT: https://dailyddt.com/2021/09/24/ultra-violence-video-game-preview/ (24 Sep 2021)
- Prior Bannon file (baseline systems): `bannon-systems-physics-mechanics.md`
