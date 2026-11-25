# Ultra Violence Pro Wrestling (UVPW) — Reverse-Engineering Design Document

**Date:** 2026-11-19
**Author:** UVPW reverse-engineering lane (coordinator synthesis)
**Status:** UVPW is CANCELLED (Gackdaw's own words, May 8, 2026, "consider cancelled"). No public build ever released. This document reconstructs the game from everything public: interviews, dev diaries, gameplay videos, tweets, and podcast appearances — so Bannon can carry its cancelled systems forward.
**Sources:** the research workdir `~/workspace/uvpw-reverse-engineering/` — `UVPW_RESEARCH.md` (round-2 deep research, 2026-11-19) + `NECKBREAKER_RESEARCH.md` + `FILE_HUNT_LOG.md` — plus the original deep-dive at `~/workspace/research_notes/neckbreaker-ultraviolence-deep-dive-20261119-1609/report.md`. Transcripts, tweet JSONs, and video metadata live in `sources/` in the research workdir. This repo copy is the design doc of record for Bannon; the research workdir holds the underlying evidence (it is not in this repo).
**Do not confuse** UVPW (Gackdaw, cancelled) with **Ultra Pro Wrestling** (Sam Vallely / Hyperfocus Games) — a different, still-active game.

**How to read this doc:** every claim carries a source + date. `verified live` = seen in a page/file fetched 2026-11-19. `transcript` = from a video/podcast transcript (auto-captions or Whisper). `archive` = recovered from a Wayback capture. Where the evidence is thin, the doc says so — see §26 (Confidence & gaps). Do not build on a claim marked speculative.

---

## 1. What UVPW was

- **Game:** Ultra Violence Pro Wrestling (UVPW / UVW) — a deathmatch wrestling game. 1v1 arcade wrestling built around extreme spots: light tubes, barbed wire, scaffolds, tables, glass, fire, exploding ropes. Licensed real deathmatch wrestlers, no original/filler roster.
- **Creator:** Gackdaw (Alex) — 14 years in games, Arkham team (Rocksteady), Lead VFX artist. Solo developer "bar the animations."
- **Team:** Jack Crimson (@JackCrimsonCAWs) — lead animator, joined ~mid-2020, former WWE 2K19/2K20 CAW creator, credited by Gackdaw with "mostly" of the work. Brian — weapon system / weapon sockets. Joe Mashups — character heads/likenesses. Gorlando (Orlando Death Squad) — real-world contraption builders. A sound hire was hoped for, never confirmed.
- **Timeline:** idea 2016 (mobile Angry-Birds-like physics concept) → VR prototype (Oculus, teleport, grab light tubes) → wrestling game from 2017. Mocap shoot end of 2019 (Clint Margera, Ashley Dunn). First interview Jan 28, 2020 (MDK Club). Reveal wave Sep 2021 (SmackTalks gameplay reveal, 148K views). Vertical slice Apr 2022. Quiet 2023–2024 (gameplay-first, no posting). Full gameplay push first 6–9 months of 2025. Dec 25, 2025: ~2h podcast segment (CRITICAL! Ep 100) — the fullest status update, and the last before cancellation. **May 8, 2026: cancelled** ("consider cancelled" — quality within a reasonable timespan). Jun 23, 2026: "favourite design bits that never happened" thread.
- **Design target (Gackdaw, Dec 2025):** "I'm just trying to clone WrestleMania 19, dude. That's all I'm trying to do." Influences: Tony Hawk's Pro Skater ("massive"), No Mercy + SmackDown 2 (he hacked both as a kid — GameShark codes, triple Hell in a Cell, barbed-wire texture hacks), Backyard Wrestling 1 & 2 ("fantastic games... they get a really bad rap"), Tournament of Death 1 & 2 (his favourite event; "I kind of designed a lot of the game around those two").
- **Release shape (planned):** PC first (Steam + Epic Games Store), console TBD ("a miracle" given the M rating; he refused to censor — "I'm not doing the Manhunt 2"). Not $60 — "I charge what it's worth." 60 fps target; Steam Deck 60fps target. ~2 arenas, ~8 wrestlers at first release (Jan 2020 plan); later ~15–20 wrestlers across three waves.
- **Why it died (his words):** the animation-tech burden ("if I just didn't have to deal with animation bullshit... I'd fucking love that"), tables as the breaking point (see §21), build rot, fan toxicity, burnout, no money to hire ("I could maybe afford for like one person for one month"). He paid all licensed wrestlers even though the game never shipped. He was openly asking for programming help in Dec 2025 ("I've got a little bit of money, I ain't got a lot").

## 2. Corrections to the earlier deep-dive (read first — Bannon's repo docs carry the old claims)

The deep-dive (Nov 19, 2026) stated four things about UVPW that this research overturns. **Bannon's `docs/northstars/` deep-dive docs must be corrected** (see §25):

1. **Shot Caller IS a documented UVPW mechanic — UVPW had it first.** Three sources across five years: Apr 2021 Dre41 interview (unnamed: both players call 3 spots pre-match, shared 3-slot bar, "promoter bonus"); Apr 2022 @UVWPRO tweet ("showing off our Shot Caller mechanic"); Jun 2026 "favourite design bits" thread (spot caller + shared match-points bucket). **Bannon's claim that the spot-calling layer is "Bannon's own idea" is wrong.** See §8 for the full mechanic.
2. **A stamina system IS documented.** Blue stamina bar in the Sep 2021 reveal ("the blue bar being a stamina bar that you'll see drain when performing moves"); GAS gameplay attributes for stamina (Jun 2025 tweets); stamina/health-driven down-state duration (Dec 2025).
3. **Tournament modes WERE planned to ship.** Build-your-own tournaments of any length with per-match stipulations, plus historic tournaments from a "tape library" (Apr 2021). See §15.
4. **A Steam page DOES exist — it is just not public.** Gackdaw, Dec 25, 2025: "we have a Steam page that's just not public and it is playing and it's building and it's on Steam Deck... that's what I've been testing it on." A second source (Ep 114 host, Jun 2026) confirms the Steam build — the host asked to play it. **No *public* page or build ever existed, but a private page + a Steam Deck-tested build do.** See §23.

Partial corrections:
- **Crowd reaction existed in at least one form:** a whiffed grapple may be penalised by "the crowd turning against you" (Jan 2021 dev diary). No full crowd-momentum system was documented.
- **Online multiplayer was planned from the ground up** (Jan 2020: "I'm making everything at the moment so it can be networked"). Local 2-player confirmed (Jul 2024 thread: "wide spacing for 2 players"). Whether online survived into later builds is unknown.

## 3. Engine & tech stack

**Verdict: Unreal Engine 4 — confirmed with high confidence, from five independent sources:**

| # | Evidence | Source | Date |
|---|----------|--------|------|
| 1 | The Movement FIRST LOOK quotes Gackdaw's blurb: "being built inside unreal engine 4" | WPsDvkKfCBo, transcript | Sep 13, 2021 |
| 2 | @UVWPRO: "UVW Showcased in the Logic Driver plugin reel 👀 #gamedev #indiedev #ue4" | archive | Oct 12, 2021 |
| 3 | Homegrown chooser coupled with GameplayEventData to work with **GAS (Gameplay Ability System)**; "gameplay attributes for stamina based stuff" | Gackdaw tweets, archive | Jun 8, 2025 |
| 4 | Dev diary Vol 1: mocap on the **Unreal mannequin** rig (~2018), retargeted; iClone → Unreal export workflow | Ef4rzJHgBB4, transcript | Jan 15, 2021 |
| 5 | Gackdaw's background: Rocksteady (UE3/UE4 shop), Lead VFX artist | Deep-dive + Fightful/DailyDDT | — |

No evidence points to Unity, Godot, or a custom engine. (The fan clone of High Dives uses Unity, but that is breakchop's project, not Gackdaw's.)

### 3.1 Custom tooling and middleware
- **HEAT** — "a unique custom move authoring tool called heat which allows for all manner of moves and attacks in game from a straight right to falling body slams from super kicks to syringes through the cheeks" (The Movement FIRST LOOK, Sep 2021). This is the move-authoring pipeline: moves are authored in HEAT, not hand-placed in the editor.
- **Homegrown context-based graph chooser ("combat graph")** — powers "90% of logic"; "similar to the new chooser table, but homegrown (and predates it)"; coupled with GameplayEventData to work with GAS; "Every state in the game is described by a context tag" (Jun 2025). This is the evolved form of the Apr 2021 stat-effect system (§10).
- **Logic Driver plugin** — UE state-machine plugin; UVW showcased in its reel (Oct 2021).
- **GAS (Gameplay Ability System)** — gameplay attributes including stamina (Jun 2025).
- **iClone (Reallusion)** — hand animation and mocap cleanup; 3DXchange data-exchange add-on; paid curve editor (Gackdaw is vocally annoyed at iClone's add-on pricing); exports textures even when unwanted.
- **Rokoko mocap** — Rokoko suits + Smartgloves + Coil Pro; "wrestling shoots with the suits" (Feb 2025).
- **Root motion via hip bone** (Feb 2025 tweets).
- **mod.io integration** — planned for mod support (Feb 2025, to mod.io founder Scott Reismanis: "Hoping to showcase my game that uses [mod.io] later this year"). Steam Workshop also hoped for (Jan 2022).
- **fspy + Blender** in the workflow (Feb 2025).
- **Spotify integration prototype** for entrance music (§18).

### 3.2 Targets and distribution
- 60 fps target; Steam Deck 60fps target (Sep 2024, Apr 2025: "No plans for mobile... I do target steam deck at least!").
- PC on Steam + Epic Games Store; console TBD.
- Private Steam page + Steam Deck-tested build exist (§23).

---

## 4. Physics model

**What the evidence says:** UVPW was animation-first with physics-assisted objects, falls, and debris — NOT a full active-ragdoll game. Do not describe it as ragdoll-driven; no source says that. The distinction matters: Neckbreaker (§24) is the active-ragdoll game; UVPW's wrestlers are hand-animated + mocap, and physics lives in the world around them.

Known physics elements:
- **Falling velocities tuned per height.** "I'd been battling falling velocities these past few days to make sure it works at every height, no matter how outlandish" (Dec 2020–May 2021 tweets via The Movement "10 Clips"). Back body drops off scaffolding of various heights through tables. Jan 2020: the rooftop-spot footage involved "figuring out how a body would fall and how fast and the trajectory... terminal velocity of humans."
- **"Helping hand" spot guidance (aim assist).** "Last week I put in a helping hand to guide towards spot locations. Rather than frustratingly letting your spot miss, the system's put in a helping hand to correct your falls. This stuff isn't an afterthought or a gimmick, it's a first-class feature." (May 2021, via The Movement "10 Clips"). Falls auto-correct onto the intended spot. Ancestor: the Jan 2020 trajectory-arc aiming — "you can actually see a trajectory arc that's drawn and then a UI prompt saying press [button]."
- **Persistent debris — "leave a trail."** "The big chunks of things won't disappear... if you go through something like a table, that's going to be evidence of you having gone through that for the rest of the match... as a player, you leave a trail of what you've done... glass left all over the surfaces wherever you are, and then... if you take a bump onto those shards of glass that are still there, you're reacting a different way, and you'll be able to drag people through that glass." (Jan 2020)
- **Drag-through-glass.** Dragging an opponent through broken glass on the ground is a distinct interaction (Jan 2020).
- **Surface-aware damage.** An exposed ring mat (down to the wood) or a concrete ring mat could bust a wrestler open from a DDT — the damage system reads the surface material (Apr 2021). See §12, §17.
- **Weapons interact with catches instead of sliding away.** In the catch-counter clip, weapons interact with the catch — "a dig at WWE games" (May 2021, via The Movement).
- **Weak surfaces.** A test map with weak surfaces ("if it's a cloud or if it's a table") — the inverted-suplex-through-tables moment on it convinced Gackdaw High Dives "felt so right" (Dec 2025).
- **Trucks as environment objects.** Shown in the "helping hand" clip (May 2021).

**What is NOT documented:** whether wrestler bodies ever go ragdoll on impact (no source says so); the exact physics engine settings (UE4 PhysX/Chaos is the default assumption, unconfirmed); rope physics specifics (ropes are gameplay objects — removable, replaceable, explodable — but no rope-simulation detail is documented).

## 5. Core combat systems

- **Grapple pace:** "kind of a toss-up between No Mercy and SmackDown 2... I really like the pace of SmackDown 2" (Jan 2020). Heavy grapple = a modifier on top of light grapple; stick direction defines the move.
- **Grapple targeting:** press-button-to-grapple with visible targeting — red lines show the grapple search/targeting (Jan 2021 dev diary).
- **Whiff penalty:** a whiffed grapple plays a fail animation, leaves the player "vulnerable for quite some frames", and "maybe the crowd will turn against you" (Jan 2021).
- **Counter windows:** "unless it's gonna be a finisher there's always gonna be a way that you might be able to counter and slip out and do particular light reversals" (Jan 2020). Corner grapples show a brief counter-button window (Sep 2021). Counters depend on the grapple type (e.g. Irish whip counter). See §7 for the reversal meter.
- **Carries:** run/walk with a carried opponent (from the 2K games) — "if you're in a powerbomb and then you can run with the guy... you can walk and place them... run with them and smash them [through] glass" (Jan 2020).
- **Stalling grapples:** "Moves know what their context is, so in a heavy grapple slot, you can stall and hold the move for more options." Shown with a military press from the ring to the outside through a table (May 2021, via The Movement). The game is "a lot less limited when it comes to how it interacts with the ropes."
- **Catch counters:** "Here's a development on what I bashed out on stream, catch counters... There's a lot of pretty big systems in this clip all working together." Shown: a catching powerbomb straight through a table (May 2021).
- **Strike combos:** "a little one-two punch, and then if you do the third strike... like a roundhouse kick." Open-ended: "any move can do anything... you might have a window where you could actually do a couple more strikes and then go into another... if you strike, strike, press the weapon button you might actually go from two strikes to picking up [the] nearest weapon if there is one and then hitting them with it and doing the weapon-specific move." (Jan 2020)
- **Manipulate button:** a contextual button to move opponents and switch stances — e.g. an opponent strung up on the ropes can be run around and thrown down on the ropes as a finisher setup (Apr 2021). By Dec 2025: press X (Xbox layout) on a downed opponent to pick them up / set them up for a grapple.
- **Irish whip as a systems stress test:** "Irish whip is pretty much a stress test for game code." Five branch points that can overlap: counter, reverse, pull-back strike, grapple, overcharge. Wide spacing for two players; redirect/aim from controller input; runner tags for durations (drop downs, leap frogs); prevention of input cancelling; the run stops after hitting the ropes a couple of times; windows to change the victim's payload (over the top rope, into cages, over edges). "If you can handle the whip, then likely most other features and moves are achievable." (Jul 2024 thread)
- **Down states (Dec 2025):** a knocked-down opponent enters a down state and "stays down depending on stamina or health and how long he stays down and he needs to recover" — stamina/health-driven down duration.
- **Climbing and perches (Dec 2025):** a "concept of climbable"; enter "a sort of perch" to stay; hit reactions while perched (strong hit, facing away/forward); dives off things (janky at the time) with dive input and dive reactions.
- **Contextual weapon placement (Dec 2025):** pick up weapons, place them in corners, place them on downed players — "all contextual."
- **Tables as the hard problem (Dec 2025):** whipping someone onto a table needed "two different animations depending on which side you come in from" — the point where Gackdaw stopped work on UVPW in 2025. This is a design warning for Bannon: table interactions are the most animation-expensive feature in the genre.

## 6. Combo scoring / XP (the Tony Hawk system)

Source: SmackTalks Sep 2021 gameplay reveal (audio recovered via Kenny Bomb's May 2023 reaction transcript) + the deep-dive's confirmed examples. Tony Hawk's Pro Skater is the explicit model ("massive" influence, Dec 2025).

- **HUD:** red bar = health; blue bar = stamina (drains when performing moves); yellow reversal meter (§7).
- **Scoring:** moves earn XP; combos of moves + taunts build multipliers. Examples shown: ×2, ×3, ×5; one combo totalling **7,537 XP multiplied by five**. The deep-dive confirmed "386 X 2" and "+100 PERFECT COUNTER".
- **Counter timing bonus:** more XP for countering near the END of the counter window rather than as soon as it appears — "works in a similar manner to the ACT [active reload] seen in Gears of War."
- **Weapon bonuses:** 2,000 XP for performing "The Razzle Dazzle" (a named move); **even more XP if light tubes are placed on the opponent first** — incorporating weapons into moves earns bonus points, encouraging weapon use inside combos.
- **XP store:** XP earned from moves is spendable in a store to unlock content, "similar how you can unlock content in the SmackDown Mall" (No Mercy reference).
- **Three bars in the center of the screen** relate to a "super secret feature" Gackdaw had not revealed (Sep 2021). Never publicly explained afterwards. Possibly related to the ghoul/spot systems — speculation only.
- **Bannon note:** Mars's design rule (2026-11-19) is that innovative systems must be done the commercial way — no big flashing score or obstructive HUD; nothing that breaks immersion, physics, or the simulation. Bannon's Flow scorer (Lane C) already implements UVPW-style combo scoring in that spirit. The numbers above are the UVPW source values, not a HUD spec.

## 7. Reversal meter (exact mechanics)

Source: SmackTalks Sep 2021 reveal (via Kenny Bomb transcript).
- **Five segments.** The yellow reversal meter is "broken into five segments" — each successful reversal uses one slot.
- **Refill:** slots refill over time, and performing moves speeds up the refill (WWE 2K-like).
- **Contextual counters:** counters depend on the grapple type (example: Irish whip counter). Corner grapples show a brief counter-button window.
- **Timing bonus:** countering near the end of the window earns more XP (Gears-of-War active-reload style) — see §6.
- **Bannon note:** this is a distinct system from the combo scorer — a meter with exactly five slots, time-based refill accelerated by move performance. Not yet wired in Bannon (see §25).

## 8. Shot Caller / spot caller (the pre-match spot system) — UVPW HAD IT FIRST

This is the most consequential correction in this document. Bannon's deep-dive docs and system map state the spot-calling layer is Bannon's own idea. **It is not.** UVPW documented it in three sources across five years:

- **Apr 10, 2021 (Dre41 interview, transcript):** unnamed feature. Before a match, the two players jointly "call out like three spots" — three is "just a magic number". A bar at the top of the screen holds three shared slots. During the match, "according to some rules" the called spots load in and are placed where pre-defined (in-match placement "might slide"). When the spot is pulled off, "everybody gets a bonus... almost like a promoter bonus". A missed spot is "just gone".
- **Apr 18, 2022 (@UVWPRO, archive):** named the **Shot Caller** mechanic, to be shown in the vertical slice alongside "the unique high spots and combo systems".
- **Jun 23, 2026 (@UVWPRO, archive):** described as the **spot caller**. Premade spots called in a pre-match loadout menu (example: scaffold leading to four stacked tables with items on top). Both fighters build **match points** into a **shared bucket**; at a threshold the called spots "dynamically load in and place these spots around the world". Purpose: "replicates calling spots before a match as a joint effort" and "eliminates frustration of building spots with AI". Gackdaw "originally hoped for a THPS-like level editor to build spots and load them in".

**Design rationale (Apr 2021):** stacking a three-table pyramid mid-match with AI running around is too fiddly, and Gackdaw is "not naive enough to believe that I can do the physics any better" than other games — so the fiddly setups are made offline and "called to the back... bring this in", without animations of people carrying the gear in.

**Bannon note:** Lane C built a Shot Caller (PR #107) and W5 wired it (PR #117, `UBannonShotCallerAbility`, `Bannon.SpotBonus` 10s loose tag, x1.10 damage window) from the deep-dive, believing it was Bannon's own idea. The UVPW details above (3 spots, shared 3-slot bar, promoter bonus, shared match-points bucket, dynamic load-in at a threshold) are the source spec — Bannon's implementation should be checked against them and the attribution corrected in the docs.

## 9. Ghoul system — meter, feed, finishers

- **Ghoul meter (Jun 2026):** sits alongside the normal finisher slots and fills from deathmatch spots / weapon use. When full, a signature "ghoul spot" (examples: weed whacker, kenzans, needles); the camera "pulls in close for some body horror work".
- **Ghoul feed (Jun 2026):** in a lock-up, hold Circle to switch between lockup / rear hold / head lock. The head lock is a *feed* mechanic — move the opponent around the environment to open ghoulish spots (example: feed them into the barbed-wire ropes "to wash their heads along the wire"). Feeding builds the meter.
- **Finisher buckets (Apr 2021 — full detail):** two finisher buckets, **three slots each** (hard-coded but expandable): normal finishers (F5, Rock Bottom, etc.) and ghoul finishers. The ghoul meter "will fill up in accordance to how many sort of weapon related things that you've done in that match" while the normal finisher meter fills as normal.
- **Wrestler-specific signatures:** ghoul finishers are "their calling cards" — Gackdaw asks each signed wrestler what moves they want in and what they do that has never been seen in a game. Shown example: G-Raver using tattoo needles driven into the opponent's head.
- **Not match-enders:** the victim is left "in a pretty bad condition and probably put on the back foot", but the match does not auto-close.
- **Cinematic cameras:** the camera pulls in tight for the "body horror" moment. The cinematic framing also serves a technical purpose — off-screen, the game can spawn props and swap in proper gameplay objects while the camera is not looking.
- **Possible button-mash sections:** Gackdaw considered looping a section of the cinematic while the player hammers buttons (e.g. hammering the needles in). Not implemented at the time.
- **Pose-reading:** the finisher system "reads off the poses of that victim" (victims are the internal term for the receiving wrestler) to decide whether a finisher can be pulled off, given the meter.
- **Third finisher set (considered):** "historic finishers" — e.g. Mondo's weed-whacker spot from Tournament of Death — tied to historic matches/venues. Design preference was organic recreation (be in the venue where a famous spot happened and the option is there) rather than 2K-style scripted objectives.

## 10. Stat effects / stat buffs → context tags + GAS

- **Apr 2021 (Dre41 interview):** Gackdaw says he is "really proud of" this system; it had "just gone in" with no visuals yet. Each stat effect is a small logic package with a **visual payload** and a **gameplay payload**.
  - **Tattoo needles (head):** attaches needles + running blood to the head, drains the victim's health "a little bit every frame" while active, multiplies damage to the head hitbox by **2–3×**. Effects self-clean (needles fall to the ground; hitbox returns to normal).
  - **Taipei Deathmatch:** a buff that removes hand attire (to avoid clipping), equips glass-shard gloves, makes fists do **double damage** with a glass damage type (blood damage, tearing). Can be permanent as a match rule.
  - **Flaming elbow:** buff sets the elbow alight (~2.5s+); elbow moves do fire damage while active.
  - **Barefoot matches:** buff removes footwear; feet take extra damage and are weaker on kicks; walking over damage types (e.g. glass) hurts via foot-hitbox modifier tags interacting with ground damage.
  - **Stacking:** effects stack concurrently (barefoot + barbed-wire-wrapped body parts, etc.) — "almost sort of procedural sort of fun".
  - **Blood effects** (e.g. a deep gash spurting blood) are handled by the same system.
- **Jun 2025 (evolved form):** a homegrown **context-based graph chooser** powering "90% of logic", "similar to the new chooser table, but homegrown (and predates it)", coupled with GameplayEventData to work with **GAS**. "Every state in the game is described by a context tag." This is the stat-effect architecture grown into a full context-tag system.
- **Bannon note:** this maps directly onto Bannon's GAS-based ability work (W5's `UBannonShotCallerAbility` uses GAS gameplay tags). The context-tag architecture is the design pattern to adopt: every state described by a tag, effects as small visual+gameplay payload packages, stacking allowed.

---

## 11. Creation suite

### 11.1 Create-A-Deathmatch
- "If you imagine like Tony Hawk's skatepark... it's that but Create-A-Deathmatch." A palette of all items, searchable; place tables, scaffolds, set things below scaffolds, remove/change ropes, put things on the ropes (Apr 2021).
- Save as a **preset**; presets shareable with other players ("here's my deathmatch preset, bring it in and you play it").
- The Movement's Sep 2021 FIRST LOOK independently describes "full customization of your deathmatch stipulations".
- The High Dives level editor was originally meant to be built as a plug-in and ported to UVPW as the deathmatch creator; adding it to UVPW's first release "will be... another two years... But that will be the dream... that is the original vision." (Dec 2025)

### 11.2 Create-A-Weapon
- "Glue things together" — templates provided so infinite animation is not required; stack/glue items to build custom weapons (Apr 2021).
- Composite construction (Jan 2020): "the way I make weapons, they're not just individual objects, they can be made up of composite objects... I do a template basically, I draw boxes and then you can fill those boxes with whatever you want — you can fill them with light tubes, with carpet strips, [ply]boards, basically anything that fits, you'd be able to stitch together and create your own weapons... put light tubes on chairs... bulbs on chairs... fire, absolutely... flaming bundle ropes... explosions... wrap things in barbed wire... and then just having that drive the gameplay."
- **Weapon sockets:** attach weapons to sockets in the world — wedge light tubes in the turnbuckles, prop things against tables, lay boards across barriers (Apr 2021, working with "Brian").
- **Pre-match weapon placement:** "before a match you'll be able to place the weapons where you want them" — place tables etc. to recreate famous spots; the spots then happen organically, not as pre-canned cutscenes (Apr 2021).

### 11.3 Create-A-Ring (per-side)
- Define how the ring appears, including the materials it is made of — but only gameplay-facing aspects. **No Create-A-Venue** was planned (Apr 2021).
- Per-side detail (Jan 2020): "you would literally be able to choose each set of ropes, like front, back, left, right, and you'd be able to say, all right, those ones are barbed wire... You change the colors of them... what you attach to those as well, whether you want to attach light tubes to them, or flaming bundles, or have them explode... front ropes explode, there's no back ropes."
- Create-A-Cage also planned (deep-dive). Six-table scaffolds, light-tube ropes documented in the deep-dive.

### 11.4 The creation-suite trap (Gackdaw's self-critique, Dec 2025)
Customisation features (create-a-wrestler, create-a-fan, create-an-arena) are "actually really easy to sort of program and get functional to a visual standard where you can even show people... It's a hell of a lot easier than [one-on-one combat]... Meanwhile, actual core, minute-to-minute gameplay is taking the back seat because it's so fucking difficult... I'm guilty of this as much as anybody else." **Bannon lesson: ship combat first; the creation suite is the trap that eats the schedule.**

## 12. Ring destruction

- **Layered destruction** (deep-dive): mat → boards → barbed-wire net underneath.
- **Surface-aware damage:** an exposed ring mat (down to the wood) or a concrete ring mat could bust a wrestler open from a DDT — the damage system reads the surface material (Apr 2021).
- **Ring-board removal:** removing ring boards mid-match was desired (citing a Tournament of Death spot where barbed wire sat under the boards on the ring framework), but has an overlap problem — items already in the ring would need removing ("if you activate that then maybe I just remove any items over there... as long as what you give them in exchange for what you took away is equally as cool") (Apr 2021).
- **Ring regret (Dec 2025):** "the smart move... would be to deprioritize the ring... then worry about all the other scrapping and then add the ring on after the fact and I probably should have done that." But the ring can never be fully removed — "what you lose is too big... even just leaning boards up in the corner, it's so integral to a deathmatch." An electrified barbed-wire match without a ring was discussed (platform/ground setting); he had not thought it through.

## 13. Match-type philosophy — building blocks, not presets

- "In my head... anything." Gackdaw refused to confirm specific match types because the design gives players the building blocks: cage matches (which ones unspecified), barbed wire ropes, light-tube ropes, flaming ropes, exploding ropes, "four corners of pain" matches (a different hazard in each corner) (Apr 2021).
- Rationale: "every other month... somebody will come up with something that you've never thought of" (cites an ICW scaffold made of barricades) — so the game must let players build what he could never imagine. He would ship "more than a handful" of presets himself.
- **Excluded:** WWE-owned concepts — Elimination Chamber, Punjabi Prison ("no chance in hell I'm even going to touch that because I don't think it's cool").
- May 2021 (via The Movement, quoting a Gackdaw tweet): "Please stop asking if match type X is going to be in the game, lol... There are options of scaffolding, tables, all types of cages, ring ropes, barbed wire craziness, steel chairs, and a bunch more shown off in this clip alone."

## 14. High-spot systems — falling, aiming, catching, stalling

All from The Movement "10 Clips" (Sep 16, 2021), quoting Gackdaw's Dec 2020–May 2021 tweets alongside the clips:
- **Falling velocities:** tuned per height (see §4).
- **"Helping hand" spot guidance:** aim assist auto-correcting falls onto the intended spot — "a first-class feature" (see §4).
- **Any grapple can become a high spot:** "Thinking about the fact that pretty much any grapple has the ability to become a nasty high spot." Not limited to designated super moves.
- **Catch counters (May 2021):** "Here's a development on what I bashed out on stream, catch counters... There's a lot of pretty big systems in this clip all working together." Shown: a catching powerbomb straight through a table.
- **Stalling grapples:** "Debug view of stalling grapples... Moves know what their context is, so in a heavy grapple slot, you can stall and hold the move for more options." Shown with a military press from the ring to the outside through a table.
- **Specific spots shown:** exploding ring ropes (Dec 2020); Vertebreaker on a barbed wire board (Mar 2021, Jack Crimson animation); fireman's carry slam from scaffold top through glass tubes across steel chairs (Apr 2021); superkick off a steel-cage structure through light tubes and tables; suplex from high above the ring.
- **"Tom and Jerry" turnbuckle contraptions** (deep-dive): Rube-Goldberg-style contraptions triggered from the turnbuckle — see §19 (Gorlando).

## 15. Modes

- **Tournament mode (planned to ship):** build your own tournament of any length, set each match's deathmatch stipulation (e.g. match 1 barbed-wire ropes, match 2 scaffold, match 3 flaming) (Apr 2021).
- **Historic tournaments / "tape library" (Apr 2021):** working with "a couple of promotions" (nothing set in stone) to build the matches and venues of real past tournaments for replay in-game — "almost like... a tape library... with these events that you can just sit down... boot them up and you can play these tournaments [that] happened before."
- **Tapes (Jun 2026, evolved form):** lightweight story mode — VHS tapes of classic deathmatches to play through, with goals to hit the iconic spots; deliberately not mandatory to play as specific wrestlers (scope control).
- **Story mode (Apr 2021):** Gackdaw was "coming more around to the idea" after fan requests, but wanted it different from a traditional story mode, with no voice acting (dialogue boxes), and admitted "I'm not a good storyteller so I need to find somebody who does a better one". Slottable later as a "hyped feature".
- **Create-A-Wrestler:** wanted, but "that feature load will probably take about a year to make if it's really good" — likely not for first release (Apr 2021). His reasoning: a solid creation suite draws people in even if the game itself is "a five out of ten" — players invest, run their own matches, make reels. Custom characters might come "through creation suite or through mods... maybe mods initially".
- **No built-in CAW — import instead (Dec 2025, revised plan):** skip CAW ("that's too much time to make") and "just let people import like FBX files, or GLTF... There's a lot of people who are fucking fantastic at modeling nowadays... I genuinely believe with the wrestling community, if you make something where they can express themselves... people will surprise you with how good they are."
- **Create-A-Belt:** "much much easier to code and design than Create-A-Wrestler" — community uploads of real promotions' belt designs winked at (Apr 2021).
- **Championships/trophies:** original trophies per tournament (fictional promotions, ~6 tournaments planned); open to real promotions' championships if they agreed (Apr 2021).
- **Promoter/GM mode:** "if we're talking about UltraViolence 2 or 3, maybe... definitely [not in] this first one" (Jan 2020).

## 16. Environment, venues, crowd

- **Portals (SmackDown 2-style transitions):** whip the opponent into "portals" and teleport to a spot. Example: the open-air car park from Tournament of Death 2 — one way leads to the rooftop, another onto the removal truck. Tables are not pre-placed; players define their own spots there. The method extends to balconies (Apr 2021).
- **Venues recreated from maps:** the CZW Delaware venue ("I know it as Bubba's") — pulled the address from OpenStreetMap/Google Earth and recreated it, ~3 days of patchwork. **ECW Arena also recreated** (unfinished): the beer advert defeated him — "I couldn't find any [images] of it online... I actually had to model the whole advert in 3D... model the beer... all [the] ice cubes... render it, and then do the branding, and then put it as a big texture." "Most of my artwork is in a state of like 50% done." (Jan 2020)
- **Crowd fighting:** yes — fight into the crowd; the approach is to "scoop out a section of crowd" to fight in. Ideal (unrealised): crowd members patting you on the back and throwing in weapons. 200–300 people on screen limits per-person detail (Apr 2021). Crowd-thrown weapons were already in the deep-dive.
- **Crowd chants:** "I would like to think so" (rapid-fire round, Apr 2021).
- **Crowd reaction to whiffs:** a whiffed grapple may be penalised by "the crowd turning against you" (Jan 2021 dev diary).

## 17. Blood & damage

- **Blood is primarily weapon/spot-driven, not from regular wrestling moves** — "there's very little time where that happens" in real deathmatches; it is "all about getting that time to blood right down" (Apr 2021).
- Blood splatter, pooling and leaking planned; a deep gash spurting blood is handled by the stat-effect system (§10).
- **Surface-aware damage:** exposed wood or concrete ring surfaces can bust a wrestler open (see §12).
- **Rating:** M (Mature) expected; "extreme close-ups of wounds... if you took a really nasty bump on glass, where the camera's properly zoomed into a gash on an arm that's bleeding... a realistic depiction of violence... bumps your ratings right up to the point where it can't be sold in certain countries" (Jan 2020).

## 18. Roster, entrances, music, sound

- **Roster:** waves of 5–6; Wave 1 done but not fully announced; target of **three waves (~15–18, later stated as ~18–20) for first release**. **Real wrestlers only** — no original/filler wrestlers, because mixing them "almost cheapens" the real ones and breaks immersion; the limiting factor is Jack Crimson's animation workload and asset management (Apr 2021).
  - Wave 1 (announced Feb 2021): G-Raver, John Wayne Murdoch ("Duke of Hardcore"), Ruckus.
  - Wave 2: Akira ("the Death Samurai"), Lou King Sharp ("the Blood Tourist"), Reed Bentley.
  - Additional wrestlers were signed but never announced (Ep 114, Jun 2026); at least one was later publicly cancelled for misconduct — the host would not name them.
  - Final character heads exist (Joe Mashups, Dec 2025): "absolutely phenomenal likenesses... they look better than 2K in my opinion" — covering the announced roster plus speculative wrestlers.
  - Licensing economics (Dec 2025): "in the deathmatch world... there's no sort of singular person who's going to sell copies." Nick Gage named as the contemporary who might move "a few hundred sales maybe a thousand". Mondo and Zandig: "they aren't going to sell any copies... they're going to be a dream [come true] for me." Mick Foley: "obviously, Mick Foley, but that's not going to fucking happen." Deceased wrestlers declined: "I don't know, I didn't feel easy about it."
- **Women / intergender:** yes — "it's actually less work to just not put in a filter". Intergender deathmatches are common on the indies and in Japan; only publicly traded companies avoid them. No women were ever announced on the roster (Apr 2021).
- **Entrances:** yes — likely No Mercy-style (stage + short walk) because varied venues and player-placed weapons make long ramps impractical (Apr 2021).
- **Entrance music — Spotify integration prototyped:** "there's the obvious idea of having Spotify integration, which I've already got like something up and running for that, it worked decent." Caveats: industry sound people "will not touch" Spotify integration for legal reasons; Dangerous Driving on PS4 shipped with it; unknown on PS5/Xbox/Switch. PC is easy (hook into Spotify or local MP3s — he cites Jam Stubs' MP3 tool for Project 64 / No Mercy hacking). Consoles unresolved (Apr 2021; origin Jan 2020).
- **Sound:** no sound plan yet (Apr 2021); hoped to bring in "a proper sound guy". Light-tube pops are "the key thing" — "explosive punchy sounds". His VFX-artist view: sound creates an "audio mirage" — "you'll swear that you see them but you don't actually see them... you have to do less on the visuals once [the sound's] in."

## 19. Gorlando partnership (real-world contraption builders in-game)

- Gorlando (the Orlando Death Squad — "Gorlando" = Gore + Orlando) make real DIY deathmatch contraptions. Plan: bring in **at least 10–15 of their existing spots/contraptions**, branded in-game so players can tell "this was actually by a proper creator", usable in matches/deathmatch setups; plus **5–10 brand-new designs just for the game**, "when they're not encumbered by physical limits" ("probably be some weird light tube blazer or something") (Apr 2021).
- Examples named: **the Four Loko** (a door, a layer of light tubes, a plane of glass on top — "apparently it went a bit gnarly"); a **full-scale Cloud Buster Sword made of light tubes**.
- Independently confirmed (Feb 2021, The Dad Panther): Gorlando were "providing... they're gonna break stuff and do bumps and stuff for this game".
- **Bannon note:** the Gorlando contraptions are the source of the "Tom and Jerry" turnbuckle contraptions in the deep-dive — Rube-Goldberg-style traps triggered from the turnbuckle. Not yet wired in Bannon (see §25).

## 20. Move counts & animation pipeline

- **Target ~200–250 "main core moves"**; plus "double triple that" in glue/transition/filler animations ("the connecting point animations and just like hit reactions... that's what actually... grinds the time down") (Apr 2021).
- Jack Crimson had made ~120–125 moves by Apr 2021 (not counting older mocap); "Hundreds of animations later" by Jun 2024. ~2 hours per move to animate; 15–25 minutes to put a move into the engine (Apr 2021).
- **Mocap shoot, end of 2019:** "at the end of last year [I] did the mocap shoot with a couple of proper guys, **Clint Margera and Ashley Dunn**. And we just booked the wrestling ring for the day and just went to town with the mocap suits... we did all the ring work, Irish whips, all the standard stuff, getting in and out of the ring... tons of grapple moves, striking moves." Booked two days, done in one. "We were even able to capture all the reversals for those as well. So literally like every grapple, I've also got the reversal animations." (Jan 2020)
- Earlier mocap was Gackdaw himself: the viral lift animation is "me versus me... me doing one shoot lifting cushions and another shoot of me throwing a cushion off my [shoulder] and combining all those and stitching those animations together."
- ~2018 mocap on the Unreal mannequin rig, later retargeted (Jan 2021 dev diary). A Part 2 dev diary ("where we're actually going to use this animation inside of Unreal") was recorded but never published.
- **Animation pipeline pain (Jan 2020):** "the toughest obstacle... literally animation. I still don't feel like I've nailed it 100%... getting animations in... nobody can decide which way is up and that's not a joke. Literally no software can decide between them which way is up... the amount of code and programming I'll have to do just for that is insane."
- **By Dec 2025, the animation library was effectively complete:** "we've got all the animations I think we need for it... They're all hand-animated, these grapple moves, and they all look fantastic... I've got them all... that Jack animated."

---

## 21. The Dec 2025 build — what actually worked (CRITICAL! Ep 100, Dec 25, 2025)

Gackdaw's own status update on the first 6–9 months of 2025 (his last before cancellation). This is the closest thing to a build report that exists:

**Working:** pick up weapons, place them in corners (all contextual), place weapons on downed players, most moves, contextual manipulation moves (press X on a downed opponent to pick them up / set up a grapple), climbing, dives off things ("that was janky"), setting people up on tables, down states (stamina/health-driven), perches with hit reactions.

**The process change:** from "everything's got to be picture perfect as it goes in" to a spreadsheet backlog worked one by one — Jack's animations imported and bashed to first/second pass, functional, alignment fixed later.

**Why he stopped:** "I took a step back and I was like, but none of this feels very good... the animations were great, it's just... so many bugs... I wasn't happy to carry on working on something that just felt like I was treading water and I was sinking quite fast." **Tables were the tipping point** — whipping someone onto a table needed "two different animations depending on which side you come in from... when the fuck is this work going to end." He got "very demoralized".

**Build rot:** "I'll have something working and then if you just leave the build for fucking two weeks... things just don't work anymore."

**Why he stopped posting gameplay:** "I genuinely think I showed off more gameplay than any other motherfuckers did. And I still got shit... I stopped posting gameplay because in my head, the only thing... I wanted to show people... was a full match or at least an extended period of actual combat, actual gameplay. I didn't want to show these little clips that really did nothing. You know, they didn't drive traffic to any Steam page because there was no Steam page."

**What he could have shown:** "final artwork, final characters, final animations. It just wouldn't be gameplay flowing" — and he refused to fake it with animation clips + cinematic cameras ("anybody can just put animations in and play them back and record it"). A trailer was storyboarded ("we ran through shots for the trailer and I got a lot of that gameplay actually there") and he is "kicking myself [for] not continuing with it because it probably wouldn't have been final at this point in the year but it probably would have played absolutely fine."

**Off-mic after Ep 100 (per Ep 114 hosts, Jun 2026):** "I don't know that I'm going to finish it." A host then asked "even if you don't, can I maybe play the Steam build of the game? Just to see." — a second source confirming the Steam build's existence, and evidence Gackdaw was already doubting completion in Dec 2025.

**The call for help (Dec 2025):** "if anybody's listening and wants to help out with programming, fucking just drop me a line, man, we'll figure something out. I've got a little bit of money, I ain't got a lot, but we'll figure something out... I still would love to make the game." / "I'm really hoping that magical listener is listening right now, man. Somebody with 20 years of wrestling game development."

**"You should just make a mod":** "somebody said right when I started this, 'you should just make a fucking mod for an existing game'... yeah, you know, brother, you probably were right. So I probably should have just made a mod for WrestleMania 19."

## 22. HIGH DIVES — the separate game (and what it tells us about UVPW)

- HIGH DIVES is confirmed as a separate Gackdaw project (his own tweets, Feb–May 2025). It is a **physics spot-setup / sandbox game**: "something that I'm hoping you pick up for five, ten minutes, you play it... you put it down and then you think about, oh, if I could just place 10 tables in a stack, what does that look like if I bump somebody through it... It's basically playing [with] action figures, but digitally." (Dec 2025)
- By Dec 2025 it had "over like 100 grapple moves... actually it's two animations in between them, so... 200 animations" imported from Jack's UVPW work, plus metadata.
- Its level editor was originally meant to be built as a plug-in and ported to UVPW as the deathmatch creator (+2 years — see §11.1).
- Ep 114 hosts (Jun 2026): "it honestly feels more like what he really wants to make. Because it's probably a couple of orders of magnitude less complicated than... a regular wrestling game with all the content."
- A fan clone exists: **"Spotter (Legacy)" by breakchop** (https://breakchop.itch.io/spottergame, verified live) — "Janky Physics Based Wrestling Game" (Unity + Blender): drag/rotate/elevate objects, then simulate (space); weapons at the top of the map; devlogs May–Aug 2025 (barbed wire fence, scaffolding, steel cage, WarGames). Gackdaw's reaction to the clone: "Hell yeah!"
- No store page, no indexed videos for High Dives itself. Its X clips (May 2025) are in the unarchived window.
- **Bannon note:** High Dives is the spot-building half of UVPW spun out as its own sandbox. Bannon's Create-A-Deathmatch work should treat it as the reference: a 5–10 minute spot sandbox is a shippable product on its own, and it is the half of UVPW Gackdaw himself believed he could finish.

## 23. The files question — what exists and where

**No public files exist for UVPW anywhere.** The file hunt (2026-11-19, 30+ sources) found nothing: archive.org (0 hits), Wayback (no itch.io/Game Jolt page ever archived), Steam (no public page/app), itch.io (no page), Game Jolt (no page), GitHub (0 repos/users for Gackdaw/UVWPRO), GitLab (API 500, no web evidence), torrent/repack/file-sharing (nothing), modding communities (no GameBanana/Nexus results; no UVPW Discord in public listings), asset stores (nothing), Patreon/Ko-fi (nothing; patreon.com/ultraprowrestling is the *different* game), YouTube descriptions (11 videos read in full, no download links), lost media (neither game on Lost Media Wiki or r/lostmedia). Full log: `FILE_HUNT_LOG.md` in the research workdir. The workdir's `files/` is intentionally empty with `files/MANIFEST.md` saying so.

**But the files DO exist — privately.** Gackdaw, Dec 25, 2025: "there is a Steam build. I'm not gonna let anybody have it because it's really bad [build] but we have a Steam page that's just not public and it is playing and it's building and it's on Steam Deck... that's what I've been testing it on." Confirmed by a second source (Ep 114 host, Jun 2026, asking to play the Steam build). So:
- A private (unpublished) Steam page exists, with a build in a private depot, tested on Steam Deck.
- The animation library is effectively complete (hundreds of hand-animated grapple moves by Jack Crimson).
- Final character heads exist (Joe Mashups — announced roster + speculative wrestlers).
- Unseen pre-refactor gameplay footage exists, shown to ~2 people (Feb 2025).
- A trailer was storyboarded with gameplay shot for it (Dec 2025).
- The "GACKDAW Makes a Wrestling Game Vol 2" dev diary was recorded but never published.

**The only path to any of it is Gackdaw handing it over.** Mars has contacted him; no files delivered yet. Do NOT contact Gackdaw directly — Mars owns that relationship. If Gackdaw is the only path (he is), Mars decides how to proceed. His Dec 2025 call for programming help ("I've got a little bit of money, I ain't got a lot") and his "I still would love to make the game" are the relevant context for any approach — he wanted help finishing it, not just a handover.

**Do not download anything from the content-farm pages** (games-manuals.com, freegames.codes, TapTap "pre-register the APK") — they are SEO spam with no files.

## 24. Neckbreaker addendum (secondary priority — the other unreleased game)

Full findings: `NECKBREAKER_RESEARCH.md` in the research workdir. Headlines beyond the deep-dive:

- **The impalement mechanic — the spiky board is IDENTIFIED.** It is "Spike," Cope's spiked wooden plank from AEW. A SmackTalks news video (early Apr 2025) reports Masson added a feature mimicking the Jon Moxley spot from AEW Dynamite Mar 19, 2025 (Moxley suplexed onto the nailed board, spikes lodged in his back). **Neckbreaker has an impalement mechanic: spiked objects get stuck in a wrestler's back.** No released wrestling game has that. Confidence high on the identification; the exact mechanic wording rests on a gist.ly AI summary (second-hand — flagged).
- **The Oct 10, 2026 post was a tribute.** Wrestler PAC (Benjamin Satterley) died Sep 27, 2026 (bronchial asthma, age 40, day after All Out). Masson's "Regular updates are returning / here's a glimpse at just how much Pac influenced my game" came 13 days later. No Masson posts since Oct 10 found anywhere (six weeks of silence).
- **Project dates to ~2020–2022, not July 2024.** The Casual Pro Wrestling dev wrote (Sep 8, 2024) that Masson's X dev posts dated "several years back" and pushed CPW toward more ragdolling; a Steam user independently claims a 2020 start. ~5–6 years of public development, clips only, no build.
- **SteamDB re-verified Nov 19, 2026:** nothing changed (page last modified Jul 16, 2024; still no depots/build; news hub still empty; still 18 topics, no dev replies). Steam thread bodies recovered for the first time: "Any updates?", "Vaperware?", "is this game still happening?", "this game is never gonna release." (Correction: "Any updates?" was created on/before Aug 22, 2026 — Oct 12 is the last-*reply* date.)
- **Engine still UNCONFIRMED.** Best inference Unity (low–medium confidence) on base rates + extremely low min specs (Core 2 Duo E8400 / GeForce 510 / 8 GB RAM), which effectively rule out Unreal 5. No interview with Masson exists in any public source found. Bluesky account @stevemasson.bsky.social confirmed to exist (activity unreadable). No YouTube, Instagram, TikTok, Discord, or GitHub found.
- **Neckbreaker files:** none found anywhere (same file hunt as §23). No build ever uploaded to Steam. The only path is Masson handing over a build; Mars has contacted him; no files delivered yet.
- **The Sep 23, 2025 clip's spot is unconfirmed** — leading hypothesis is Hangman Page's Avalanche Deadeye from All Out 2025 (Sep 20), inference only.

## 25. What Bannon already has vs. what's new (the wire-up map)

**Already in Bannon (do not duplicate):**
- Lane C (PR #107, merged): Shot Caller, Flow scoring, turnbuckle API, impact ragdoll blend, crowd coupling (`crowdFavor` shared with KoC2). Native laws + UE classes + NORTHSTAR_SYSTEM_MAP.md.
- W5 (PRs #117 + #118, open): `UBannonCombatResolver` hub, crowd loop closed, kinetic ragdoll in `ApplyImpact`, turnbuckle smash damage, `climbTurnbuckle`, real GAS ability (`UBannonShotCallerAbility`, `Bannon.SpotBonus` 10s loose tag, x1.10 damage window); P5–P7/P9: light tubes (60 N shatter, cut + bleed), Create-A-Weapon builder, RingSide/RingLayer + rope contact, dive tiers, rope tangle + escape, Create-A-Ring (arena owns 4 ropes + deck layer), crowd-thrown weapons, announce tables (250 N), pin fatigue + submission struggle states.

**New from this research — to wire into Bannon:**
1. **Corrections to Bannon's deep-dive docs** (`docs/northstars/ULTRAVIOLENCE_DEEP_DIVE.md`, `NECKBREAKER_DEEP_DIVE.md`, `NORTHSTAR_SYSTEM_MAP.md`): Shot Caller attribution (UVPW had it first — §2.1); stamina system exists (§2.2); tournament modes planned to ship (§2.3); private Steam page + build exist (§2.4); crowd whiff penalty (§2 partial); Neckbreaker impalement mechanic, PAC tribute, 2020–2022 project start (§24).
2. **Shot Caller source spec** (§8): 3 spots pre-match, shared 3-slot bar, promoter bonus, shared match-points bucket, dynamic load-in at a threshold. Check Bannon's implementation against this; record the UVPW spec in the docs.
3. **Ghoul system** (§9): meter (fills from weapon/deathmatch spots), feed (head-lock feed into hazards), finishers (3+3 slots, pose-reading, cinematic cameras, wrestler-chosen signatures, not match-enders). Spec + native law for the meter/feed; cinematic cameras are a UE-side follow-up.
4. **Stat effects / context tags** (§10): visual + gameplay payload packages, stacking, context-tag architecture ("every state described by a context tag"). Spec + native law for effect stacking; GAS mapping is a UE-side follow-up.
5. **Reversal meter** (§7): exactly five segments, time-based refill accelerated by move performance, contextual counters, Gears-style timing bonus. Native law + test.
6. **Tom and Jerry / Gorlando contraptions** (§14, §19): turnbuckle-triggered Rube-Goldberg traps (e.g. the Four Loko: door + light tubes + glass plane). Native law + test. NOT in W5's list.
7. **Impalement** (§24): spiked objects lodge in a wrestler's back (Neckbreaker). Native law + test. NOT in W5's list.
8. **Create-A-Deathmatch presets + sharing** (§11.1): THPS-skatepark model, searchable palette, shareable presets, pre-match weapon placement. Spec (UE-side follow-up).
9. **Tournament + Tapes modes** (§15): build-your-own tournaments with per-match stipulations; VHS tape library of historic deathmatches with iconic-spot goals. Spec.
10. **Down states** (§5): stamina/health-driven down duration. Native law + test (extends the stamina work).
11. **Helping-hand aim assist** (§4, §14): falls auto-correct onto the intended spot. Spec + native law (fall-correction window).
12. **Stalling grapples + catch counters** (§5, §14): heavy-grapple stall for options; catch counters (catching powerbomb through a table). Spec + native law.
13. **Portals** (§16): SmackDown 2-style area transitions (car park → rooftop / truck). Spec.
14. **Surface-aware damage + persistent debris** (§4, §12, §17): damage reads the surface material; debris persists for the match and changes bump reactions; drag-through-glass. Spec + native law.
15. **FBX/GLTF model import** (§15): Gackdaw's Dec 2025 replacement for CAW — let players import models instead of building a CAW system. Spec (aligns with Bannon's existing GLB import work).
16. **This design doc itself** as a repo doc (`docs/northstars/UVPW_DESIGN.md`), plus the Neckbreaker addendum.

### 25.1 Wire-up status (2026-11-19, branch `muse/owner-uvpw-reverse`)

Wired in this PR (native laws are header-only, `native/include/` + `native/tests/`, ctest-verified 21/21 — 18 pre-existing + 3 new; UE-side work is spec-only, no UE toolchain in the sandbox):

| # | Item | Status | Home |
|---|---|---|---|
| 1 | Corrections to the deep-dive docs | DONE | `ULTRAVIOLENCE_DEEP_DIVE.md`, `NECKBREAKER_DEEP_DIVE.md`, `NORTHSTAR_SYSTEM_MAP.md` — each carries a "Corrections (2026-11-19)" note at the top |
| 2 | Shot Caller source spec | DOCS ONLY (see the delta check below) | §8 of this doc; `NORTHSTAR_SYSTEM_MAP.md` P1 row |
| 3 | Ghoul system | NATIVE LAW (meter/feed/buckets/pose gate) + spec | `native/include/bannon_ghoul.h` · `native/tests/test_uvpw_ghoul.cpp` |
| 4 | Stat effects / context tags | NATIVE LAW (effect stacking + payloads) + spec | `native/include/bannon_stateffects.h` · `native/tests/test_uvpw_ghoul.cpp` |
| 5 | Reversal meter | NATIVE LAW + test | `native/include/bannon_reversal.h` · `native/tests/test_uvpw_core.cpp` |
| 6 | Tom and Jerry / Gorlando contraptions | NATIVE LAW + test | `native/include/bannon_contraption.h` · `native/tests/test_uvpw_hazards.cpp` |
| 7 | Impalement | NATIVE LAW + test | `native/include/bannon_impalement.h` · `native/tests/test_uvpw_hazards.cpp` |
| 8 | Create-A-Deathmatch presets + sharing | SPEC ONLY (UE-side follow-up) | §11.1 of this doc |
| 9 | Tournament + Tapes modes | SPEC ONLY (UE-side follow-up) | §15 of this doc |
| 10 | Down states | NATIVE LAW + test | `native/include/bannon_downstate.h` · `native/tests/test_uvpw_core.cpp` |
| 11 | Helping-hand aim assist | NATIVE LAW + test | `native/include/bannon_aimassist.h` · `native/tests/test_uvpw_core.cpp` |
| 12 | Stalling grapples + catch counters | NATIVE LAW + test | `native/include/bannon_stall.h` · `native/tests/test_uvpw_core.cpp` |
| 13 | Portals | SPEC ONLY (UE-side follow-up) | §16 of this doc |
| 14 | Surface-aware damage + persistent debris | NATIVE LAW + test | `native/include/bannon_surface.h` · `native/tests/test_uvpw_hazards.cpp` |
| 15 | FBX/GLTF model import | SPEC ONLY (aligns with Bannon's existing GLB import work) | §15 of this doc |
| 16 | This design doc as a repo doc | DONE | `docs/northstars/UVPW_DESIGN.md` |

**Shot Caller delta check (item 2):** Bannon's implementation (Lane C, PR #107; W5, PR #117) is a LIVE in-match variant — one spot at a time, ≤6 steps, 20 s window, off-script forfeits the bonus and raises chaos, GAS ability with a 10 s `Bannon.SpotBonus` tag. UVPW's documented form is PRE-MATCH: both players jointly call 3 spots before the match, a shared 3-slot bar, a promoter bonus on completion, match points building into a SHARED bucket, and the called spots dynamically loading into the world at a threshold (§8). The two agree on the core (called spots, shared effort, bonus on completion) and differ on when the calling happens and how the spots arrive. No code change was made to Bannon's Shot Caller in this PR — reconciling the live variant with UVPW's pre-match 3-spot form (pre-match loadout menu, shared match-points bucket, dynamic load-in) is a named follow-up for the combat lane, not a silent rewrite of a merged, tested system. The attribution is corrected in the docs: UVPW documented Shot Caller first (Apr 2021 unnamed, Apr 2022 named, Jun 2026 spot-caller thread); Bannon's implementation is original code from the described mechanic.

**Spec-only items (no native law — they don't fit the native pattern cleanly):** Create-A-Deathmatch presets/sharing (editor UI + preset sharing service), Tournament + Tapes modes (mode structure + UI), Portals (area-transition + level streaming), FBX/GLTF import (asset pipeline). Each is specified in its section above; all are UE-side follow-ups. The cinematic ghoul cameras, the full context-tag GAS architecture, the XP store UI, Spotify/MP3 entrance music, and the mod.io/Steam Workshop integration remain out of scope as listed below.

**Out of scope for this wire-up (UE-side follow-ups, no toolchain here):** cinematic ghoul cameras, the full context-tag GAS architecture, the Create-A-Deathmatch editor UI, the XP store UI, Spotify/MP3 entrance music, the Steam Workshop/mod.io integration.

## 26. Confidence & gaps

**High confidence:** engine (UE4, five sources); Shot Caller documented (three sources, five years); stamina system (two sources); tournament modes (Apr 2021 interview); private Steam page + build (Gackdaw Dec 2025 + Ep 114 host); combo scoring numbers (SmackTalks reveal via Kenny Bomb transcript); reversal meter 5-segment (same); ghoul system detail (Apr 2021 interview + Jun 2026 thread); stat effects (Apr 2021 interview); creation-suite detail (Apr 2021 + Jan 2020 interviews); mocap shoot 2019 (Jan 2020 interview); Dec 2025 build state (Ep 100 transcript); cancellation (May 8, 2026 thread); no public files (30+ sources, file hunt).

**Medium confidence:** Neckbreaker impalement mechanic wording (rests on a gist.ly AI summary of the SmackTalks video — the object identification is high, the exact wording medium-high); Neckbreaker engine = Unity (inference only); the Sep 23, 2025 Neckbreaker clip = Avalanche Deadeye (hypothesis only); "three bars in the center of the screen" = ghoul/spot systems (speculation).

**Low / unknown:** the exact physics engine settings; whether UVPW wrestlers ever go ragdoll; the "super secret feature" (three center bars); the unnamed signed-but-unannounced wrestlers; the "one more feature" teased Apr 2022 ("hasnt been seen yet afaik"); whether online multiplayer survived into later builds; the current status of ultraviolence.info; Gackdaw's Aug–Oct 2026 posts (Wayback hard stop — do not retry in this task).

**Hard stops hit:** Wayback Machine bot-blocked (2026-11-19 evening — do not retry); Pro Fyter videos likely deleted/unlisted; two age-restricted official videos (descriptions only; login required, task forbids); bethebooker UVPW thread still not located; X thread replies behind login wall; YouTube comments unreadable without login; UVPW Discord not joined per constraints.

**Transcription caveat:** podcast transcripts used Whisper tiny model — readable but garbles some words; uncertain words are flagged in `UVPW_RESEARCH.md` (research workdir), and multi-speaker passages are attributed only where clearly Gackdaw's.

## 27. Source index (key URLs)

- UVPW research report: `UVPW_RESEARCH.md` (research workdir) — 32 subsections, every fact sourced.
- Neckbreaker research report: `NECKBREAKER_RESEARCH.md` (research workdir).
- File-hunt log: `FILE_HUNT_LOG.md` (research workdir).
- Original deep-dive: `~/workspace/research_notes/neckbreaker-ultraviolence-deep-dive-20261119-1609/report.md`.
- MDK Club interview (Jan 28, 2020, earliest): https://www.youtube.com/watch?v=IOGEdwWTIDg
- Dre41 second interview (Apr 10, 2021, richest pre-2022 source): https://www.youtube.com/watch?v=N9ynRoeCbso
- Dre41 first interview (Aug 29, 2020): https://www.youtube.com/watch?v=kryGR43qyoU
- Gackdaw's official UVPW channel: https://www.youtube.com/@ultraviolence5420 (5 videos, 2020–2021)
- SmackTalks gameplay reveal (Sep 2021): https://www.youtube.com/watch?v=mclcEyUKjhs
- SmackTalks cancellation video (May 10, 2026): https://www.youtube.com/watch?v=qv5Q2SjpzP4
- The Movement FIRST LOOK (Sep 13, 2021): https://www.youtube.com/watch?v=WPsDvkKfCBo
- The Movement "10 Clips" (Sep 16, 2021): https://www.youtube.com/watch?v=8f51RQQjXzg
- Kenny Bomb reaction (May 5, 2023, embeds the SmackTalks audio): https://www.youtube.com/watch?v=KQyJlW7jSLM
- CRITICAL! Ep 100 (Dec 25, 2025, Gackdaw segment at 7:37:14): https://creators.spotify.com/pod/profile/critical1/
- CRITICAL! Ep 114 (Jun 7, 2026, UVW discussion at ~3:35:00): same profile.
- Fightful (Sep 20, 2020): https://www.fightful.com/wrestling/ultra-violence-wrestling-game-developer-provides-update-game/
- DailyDDT preview (Sep 24, 2021): see deep-dive.
- LemonWire cancellation article (May 11, 2026): https://lemonwire.com/2026/05/11/ultra-violence-ultraviolet-pro-wrestling-cancelled/
- HIGH DIVES fan clone "Spotter (Legacy)" by breakchop: https://breakchop.itch.io/spottergame
- Neckbreaker Steam page: https://store.steampowered.com/app/3083730/Neckbreaker_Visceral_Pro_Wrestling/
- Neckbreaker SteamDB: https://steamdb.info/app/3083730/
- SmackTalks Apr 2025 news video (Neckbreaker Spike coverage): https://www.youtube.com/watch?v=9pX1wLQBi_E
- Transcripts + tweet JSONs + video metadata: `sources/` (research workdir, 5 MB).
