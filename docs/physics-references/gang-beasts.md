# Gang Beasts — physics study

**Game:** Gang Beasts — Boneloaf (brothers James, Jonathan and Michael Brown),
Unity, Steam Early Access August 2014, full release 2017. A multiplayer party
brawler: gelatinous characters, hazardous arenas, always-on ragdoll physics.

**Why it matters for Bannon:** Mars — "very similar to the physics we want but on
wrestling moves." The floppy-grab brawler: per-hand grabs, momentum throws, KO
windows, coming back from the edge. Mars owns it on Steam (11.2 hrs), so he can
check these notes against his own feel.

**Study note:** public sources only. The author of this study has not played the
game. Every claim below is traced to a cited source; labels follow the repo
evidence-label law (full log in `verify-log.md`).

## The architecture in one paragraph

Always-on active ragdoll; procedural animation, no pre-baked anims. "We figured,
because we don't have an animator, we can't make smooth animations and stuff – so
let's try it with physics. We kept plugging away until it worked – we didn't
realise how much of a headache that would be, but it's been an absolute
nightmare." (Michael Brown, MCV/DEVELOP, April 2021.) The physics dictated the
character design: short legs because of an invisible ball between them ("which
helps them not only move around, but also helps with collision detection on the
ground"); no feet because "the feet were getting caught on things"; sphere and
capsule colliders for faster physics calculations; solid colours (placeholder art
that stuck); solid white eyes "because we needed a way of figuring out which way
they were facing"; no neck "because… we just couldn't be bothered to do a neck."
Beasts stand 1.45 m tall. The body is shaped by what the physics can afford — a
design lesson in itself. The game was rebuilt three times; a Unity physics-engine
update "had the side effect of breaking all our physics."

## 1. GRAB — per-hand, positional, and the whole game

- **One button per hand.** LB/RB (L1/R1; mouse buttons on PC) each control one
  hand; hold to grab, release to let go. Holding both gives a two-handed grip.
- **Grab POINT is the skill.** Chest/back grabs are the most common; shoulder +
  hip is "the best but hardest way to grab someone"; head/torso for throws. A
  one-handed grab lets the victim pivot around you (guide description). Most
  chest/back grabs "aren't going to lift them much higher than your head" —
  grip quality caps lift height.
- **What sustains it:** holding the buttons *and* the victim's state. A knocked-out
  victim is dead weight. A conscious victim grabs back, punches, kicks: "you're
  not MEANT to be picking them up while they're awake" (Steam player, 2016,
  describing the design intent). "You don't want to be holding a conscious
  opponent for long even if they're struggling to hit you at the moment."
- **What breaks it:** releasing; the victim's struggle; being hit; the victim
  waking mid-carry; your own momentum carrying you both off a ledge.
- **Lift is a separate verb from hoist.** Y / Triangle / Shift lifts *what you're
  holding* overhead; A / jump hoists *your own body*. Players confuse them —
  a discoverability problem the game never fully solved ("lift doesn't pull them
  off the ground", "controls... too unorganised").
- **Grab quality is positional.** "Grab them in a way their arms and head can't
  hit you easy." Costumes change grabbability: a cape "gives people something
  extra to grab, but that also makes it harder for them to get to your body for
  a proper hold" (The Game Hoard).
- **Climbing IS grabbing.** Fall off a ledge and you cling with both grab buttons;
  climb back by alternating grabs while pressing jump rhythmically.
- **The handstand escape.** Grab back, hold jump + headbutt to lift yourself into
  a handstand — "useful for flipping over their shoulder to escape or climbing
  ledges."
- **Feel:** the grab is a physics attachment with quality. Where you grab and
  whether they're awake matters more than the button. A good grab is a
  positional achievement; a bad grab is a pivot, a struggle, or a shared fall.

## 2. MOMENTUM — velocity at release is the only throw stat

- **Throws run on momentum, not a throw button.** Stand still and release and the
  body just drops at your feet. Walk forward or spin and release at the apex of
  the swing — the engine transfers your character's velocity to the held body.
  The spin-cycle: rotate the movement stick, the held body swings outward, and
  releasing at the tangent sends it flying.
- **The tether cuts both ways.** Lunge toward a ledge and release a fraction late
  and your own momentum carries you off with them: "Because you're still
  tethered to them, your own momentum carries you right off the ledge. You have
  to release the grab buttons slightly before you think you need to."
- **Carrying changes your center of mass** (review observation) — a carried body
  makes the carrier wobble and stumble. Running into an object can knock you
  over; pulling too aggressively near an edge can move you farther than the
  opponent.
- **Committed moves make you vulnerable** (wiki, damage modifiers): being
  mid-strike slightly increases damage received; a diving attack majorly
  increases it; being airborne increases it by an unknown amount.
- **Feel:** there is no "throw power" — there is your velocity at release. The
  game teaches this by failure: the stand-still drop is the first lesson every
  player learns. And momentum is shared risk: the thrower can go over the edge
  with the thrown.

## 3. WEIGHT — felt in the carry, not in the character select

- **No weight stats, no classes.** All player Beasts are functionally identical;
  costumes are cosmetic only (multiple guides and reviews agree; one guide
  attributes the statement to the developers — secondhand). Weight is
  deliberately *not* a differentiator in Gang Beasts.
- **Size exists only as AI variety.** Waves-mode enemy AIs "can vary wildly in
  size and body shape... much larger or smaller than your typical Beast" (wiki).
- **What weight DOES:** a carried body is heavy. "It's like I'm carrying a
  girder" (player, 2016). Lifting overhead is slow, and lift height depends on
  grip quality. Weak points — head, stomach, crotch — take more damage than
  other spots (wiki), so mass distribution matters at the hit level, not the
  character level.
- **Costumes change grabbability, not mass.** Chunky outfits snag on geometry and
  are easier to shove; a cape adds a grab point (guides).
- **Feel:** weight is felt in the *carry*, not in the roster. Bannon inverts this
  (weight classes matter enormously) — the takeaway is the carry feeling heavy,
  not the uniform bodies.

## 4. FLOPPINESS — loose by default, upright by a hidden ball

- **Always on.** "The floppy characters are made to be tossed around like rag
  dolls and move around with almost the same uncertainty as a toddler, always
  looking like a good push could knock them off their feet." (The Game Hoard)
- **What keeps it playable:** the invisible rolling sphere keeps the body upright
  by default — "you won't constantly be tripping over unless other players are
  hitting you with some direct aggression." Solid colors identify players; white
  eyes show facing; a KO is signaled by a unique sound effect and the Beast's
  eyes closing.
- **Deliberate limp.** Holding X while stationary makes the character lie back,
  which dodges high attacks; the game has "the ability to go limp if you like"
  (The Game Hoard). Floppiness as a verb, not just a state.
- **Readability limits.** The kick "can be hard to tell if it made contact"; the
  dropkick has "odd timing to activate properly"; the punches are the reliable
  readable attack — "good reach and clear indications of when they hit." When
  physics muffles feedback, a move feels broken even when it works.
- **Feel:** loose by default, upright by the hidden ball, readable by color,
  eyes and sound. The flop is the game — but the game still needs one reliable
  readable attack (the punch) or nothing feels intentional.

## 5. RECOVERY — a short escalating timer, a bounded mash, a protected wake-up

- **The KO system** (developer-described mechanics, quoted from Boneloaf's
  Discord by a player in November 2018; the developer noted "some values have
  changed" — treat the numbers as the published design; the fan wiki
  corroborates the headline numbers as of its last crawl):
  - 100 HP. KO at 0 HP, or instantly on 40+ damage in a single frame.
  - On entering the unconscious state, maxUnconsciousTime rises by 1 second (cap
    6 seconds) and unconsciousTime is set to it; unconsciousTime ticks down 1
    per second; revive at full health or when time hits 0.
  - maxUnconsciousTime decays 0.1 per second — 60 seconds awake fully resets
    the escalation.
  - Mashing attack/jump while KO'd reduces unconsciousTime by 0.05 and adds 5
    HP per input, checked at most every 0.5 seconds — a *bounded* mash benefit.
  - No damage while KO'd; cannot be re-KO'd while KO'd; wake with full 100 HP;
    damage reduction for 4 seconds after waking (wiki).
  - Design history (wiki trivia): KO time used to be fixed and tied to HP
    regeneration, and downed Beasts could still be damaged — players could keep
    a KO going forever by hitting the downed body. Invulnerability while down
    was added to kill the exploit.
- **Non-KO knockdowns.** The body re-rights through the physics (the rolling
  sphere); no source gives a timing — **unverified**.
- **Ledge recovery.** Cling with both grabs, alternate grabs plus rhythmic jump
  to climb back up. Comeback is a design pillar: "a big part of the fun is
  coming back after your opponent thinks he's been victorious, which is why
  we've put a taunt mechanic in" (James Brown, bit-tech, 2014).
- **Feel:** recovery is a short, escalating timer with a bounded player input
  (mashing helps a little) and a protected wake-up. The downed player is never
  helpless forever and never instantly re-downed.

## What Bannon takes

- **Grab quality over grab buttons.** Grip point and victim state set lift height
  and control — carry quality should modulate the Phase 1 delivery.
- **Momentum transfer.** The throw *is* the velocity at release; the attacker
  shares the momentum risk (tethered self-KO → the collapsed spear takes the
  attacker down too).
- **The KO escalator.** Repeated KOs last longer (up to a cap); staying up slowly
  resets it — a template for down-time escalation across a Bannon match.
- **Bounded mash benefit + protected wake-up.** Bannon has no button reading, so
  the transferable part is the grace: a man who just got up gets a short
  stability window before he can be re-downed.
- **The hidden simplification.** An invisible rolling sphere solves balance.
  Bannon's PD pendulum on a support polygon is the same kind of trick: keep
  balance simple; never simulate the full body for it.
- **Comeback as a design pillar.** Taunts exist to celebrate the comeback; the
  downed man's return is the fun, not a failure state.
- **Engine-version fragility.** A Unity physics update broke all of Gang Beasts'
  physics; they rebuilt three times. Bannon's model must stay engine-agnostic
  (JS + native mirror) and the Rapier version pinned.

## What Bannon does NOT take

- **Grab stalemates.** "Many fights end up on the edge of a level as players keep
  jostling for dominance... it can actually be hard to break the chain of
  neither player really being able to chuck the other to their doom" (The Game
  Hoard). Arenas have to force movement (crumbling floors) or fights stagnate.
  Bannon's answer: every sustained effort has a metabolic clock — the muscle
  model ends holds; nothing stalemates forever.
- **Uniform bodies.** No weight or strength differences at all. Bannon is the
  opposite — weight is the core differentiator. Take the carry feel, not the
  uniform roster.
- **Undiscoverable verbs.** New players can't lift because lift-vs-hoist is two
  similar verbs. Bannon's moves are one-button plus physics; keep it that way.
- **Muffled feedback.** The kick you can't tell landed. Every Bannon strike needs
  a readable contact tell.
- **Chaos over skill.** Combat is "deliberately skewed not to hinge on skillful
  play or strategy" (The Game Hoard). Bannon wants skill — and stats, and
  fatigue — to decide outcomes. Chaos is the seasoning, not the meal.

## Sources

| Source | Label | What it established |
|---|---|---|
| MCV/DEVELOP interview with Michael Brown (Apr 2021) | FETCH-VERIFIED | Physics dictated design; invisible ball; no feet; rebuilt 3×; Unity update broke physics |
| bit-tech interview with James Brown (May 2014) | FETCH-VERIFIED | "Satisfying punch" origin; climbing for recovery; comeback + taunt pillar |
| Gang Beasts Wiki, K.O. mechanic | SEARCH-VERIFIED (page text seen; direct fetch blocked) | 100 HP; 40-damage instant KO; 6 s max; full HP on wake; 4 s grace; damage modifiers; weak points |
| Gang Beasts Wiki, Beasts | SEARCH-VERIFIED (page text seen; direct fetch blocked) | 1.45 m; sphere/capsule colliders; invisible rolling sphere; Waves-mode sizes |
| Steam forum, "Knockout Time Option" (Nov 2018) — developer quote via Discord | FETCH-VERIFIED | Full KO numbers: +1 s per KO, 0.1/s decay, mash −0.05 s / +5 HP per 0.5 s |
| Steam forum, "Help." (Dec 2016) | FETCH-VERIFIED | Shoulder+hip best grab; lift vs hoist; conscious-opponent rule; handstand escape |
| The Game Hoard review (Dec 2021) | FETCH-VERIFIED | Grab stalemates; cape grab points; go limp; kick feedback; toddler uncertainty |
| Xbox controls guide (ifilimu) | FETCH-VERIFIED | Per-hand grabs; lift button; climb-back; lie back; taunt |
| Steam store page (app 285900) | FETCH-VERIFIED | "Silly multiplayer party game with surly gelatinous characters" |
| Throw/climbing guides (wintercyclingcongress2016.org, diffsense.com, umatechnology.org) | SEARCH-VERIFIED (snippets) | Corroboration only: momentum throws, spin-cycle, one-hand pivot, alternate-grab climbing |
| Review (moltoclix.com) | SEARCH-VERIFIED (snippet) | Corroboration only: carrying changes center of mass; costumes cosmetic |

## Could not verify

- Exact grab-break forces, lift forces, or body mass values — never published.
- Non-KO knockdown get-up timing — no source found.
- Whether the November 2018 KO numbers are current ("some values have
  changed," per the developer quote itself).
- A throw guide's claim that an opponent grabbing your hair halves lift height —
  single secondhand source, not corroborated; not used.
- Wiki quirk, noted for honesty: the K.O. mechanic page contains an inserted
  remark ("There is not a chance that this is true.") inside the sentence about
  waking with full HP. The full-HP-on-wake claim is corroborated by the
  developer quote in the Steam thread, so it stands; the remark reads as page
  vandalism or edit noise.
