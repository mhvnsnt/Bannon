# Human Fall Flat — physics study

**Game:** Human Fall Flat — No Brakes Games (Tomas Sakalauskas, solo origin; ~40
people by 2026), Unity, prototype on Itch.io, Steam July 2016. A physics puzzle
platformer: a wobbly soft-body human, Bob, in floating dreamscapes. 60M+ players
(July 2026), one of the best-selling games of all time.

**Why it matters for Bannon:** the purest floppy-physics game ever shipped at
scale — the "same family" reference for the feel Bannon wants in the bodies. And
the Human Fall Flat 2 cancellation (July 2026) is the most important cautionary
tale in this whole study.

**Study note:** public sources only. The author of this study has not played the
game. Every claim below is traced to a cited source; labels follow the repo
evidence-label law (full log in `verify-log.md`).

## The architecture in one paragraph

Always-on soft-body. "Every movement is simulated live by the physics engine:
arms, torso, and legs all obey inertia and gravity. The 'wobble' you see is the
engine solving each joint in real time." (Beginner FAQ.) No pre-baked animation;
inputs become torque on joints. It began as a prototype for Intel's RealSense
motion-sensing camera; Sakalauskas moved to traditional controls. The design
pivot came from playtesting with his son: "he did everything possible not to
solve puzzles, but to parkour or walk around, and I watched him laugh" — the
puzzles became "not really watertight" and emergence became the game. "You make
systems, and from those systems, nice behaviors emerge." (Game Developer, July
2026.) Multiplayer was first thought impossible because of the physics; it was
eventually solved with Nvidia technology and added in October 2017 — and it is
when the game exploded (crossing a million copies).

## 1. GRAB — reliable hands on an unreliable body

- **Independent hands.** Left/right mouse (or LT/RT on gamepad); hold to grab,
  release to let go. Arms reach where the CAMERA looks — look up and the hands
  reach overhead; look down and they sweep toward the floor.
- **Hands are "high-strength sticky pads"** — they stick to any surface,
  including smooth walls, as long as the button is held.
- **One hand vs two.** Two hands for wall climbing, ledges and carrying large
  objects; one hand frees the other for balance or another hold: "You do not
  always need both hands. If you are carrying a heavy plank and need to navigate
  a tight corner, try grabbing it with only one hand."
- **What breaks a grab:** releasing the button, or physics overpowering it —
  gravity pulls Bob off a wall if he doesn't lean in, because friction needs the
  body behind the hands.
- **Climbing.** Alternate hands monkey-style (one holds still, the other moves up
  and grabs, release the lower hand, repeat); or grab a ledge with both hands,
  look down to pull the torso up, push forward to swing the legs over. "Never
  release your mouse clicks until both feet are firmly on top of the wall!"
- **BRACING.** Both grabs with arms down locks the torso and stops the wobble:
  "Practice grabbing the air with both hands while standing still. Notice how
  your character stops wobbling? Now walk forward. This is called bracing. You
  will need this for 80% of the game's puzzles." Bracing is the player's manual
  damping control — wobble on demand, stability on demand. Levers often need
  braced feet to generate enough leverage.
- **Co-op.** Grab teammates, form human chains, relay-throw items; combined
  forces are calculated in real time (secondhand guide description).
- **The control rework.** Sakalauskas's first scheme gave fine per-arm stick
  control — "really messy controls" — and had to be reworked into camera-directed
  arms plus grab buttons. The lesson: never give players more manual limb
  control than they can use.
- **Feel:** the grab is RELIABLE (sticky) while the BODY is unreliable (wobbly).
  That split is the whole design: the hands do what you say; the body does what
  physics says. Frustration stays low because the grab itself never betrays you.

## 2. MOMENTUM — the skill ceiling

- **"Momentum matters more than button speed."** The running dive (sprint, jump,
  then grab mid-air — a belly flop) "gives you immense horizontal distance and
  is the primary way you will cross gaps." Swing on ropes and chains, build
  velocity, release at the peak of the arc. Jumping carries forward momentum.
  Grab a wall and swing like a pendulum to launch across.
- **Two playstyles** (guide description): the Gorilla (brute force — grab
  everything with both hands, drag heavy objects, stack boxes, climb slowly) vs
  the Acrobat (momentum only — sprint, dive, swing, wall-jump). Beginners start
  Gorilla out of necessity; mastery is Acrobat. The game supports both.
- **Objects carry momentum honestly.** Boxes have weight, ropes have tension;
  planks become bridges, ramps or levers; rocks are counterweights; barrels
  stack into stairs; "even using Bob's body as a tool to complete tasks."
- **Feel:** momentum is the skill ceiling. The same body that can't walk straight
  can fly across a gap if you time the dive — the flop and the flight are the
  same physics.

## 3. WEIGHT — a puzzle property, not a character property

- **No character stats.** Bob is Bob. Weight lives in OBJECTS.
- **The carry tells the weight.** Grab a heavy box overhead and "your character's
  spine will arch backward. If you try to walk forward, you will fall over
  immediately" — the number-one beginner mistake (guide). Push or drag heavy
  objects instead of lifting them. Weight distribution matters when picking
  things up; keep the hands flat and pull backwards to slide items smoothly.
- **Weight as mechanism.** Floor buttons weighed down by heavy objects; levers
  need braced feet for leverage; chains and ropes climbed by alternating grabs
  above the head.
- **No strength-vs-weight formula published** — there is no strength stat to
  compare against.
- **Feel:** the lesson for Bannon is the carry: a heavy load visibly changes the
  carrier's posture and balance (arched spine, fall if you walk). The body TELLS
  the weight. Bannon's struggle visuals (knee and spine sink, teeter) are the
  same idea; keep them legible.

## 4. FLOPPINESS — the wobble is the product

- **Always on, full soft-body.** "Bob is a soft-body physics character." No
  pre-baked animation anywhere.
- **What keeps it playable:** (a) camera-directed arms — you always know where
  the hands go; (b) sticky hands — the grab is reliable; (c) bracing — the
  player can damp the wobble on demand; (d) slow pace — a puzzle game with no
  time pressure; (e) failure is free (see Recovery).
- **THE HFF2 LESSON** (Game Developer, July 22, 2026). The sequel spent years
  following "the wrong branch of physics" and "lost the clumsiness that made the
  original so endearing. 'It was too stiff. Too polished.'" Sakalauskas scrapped
  it: "Essentially, Human Fall Flat 2 is cancelled. We are making Human Fall
  Flat 3." Three years of work discarded because the wobble was tuned out. The
  clumsiness IS the product — the moment the body gets competent, the game dies.
  This is the single most important warning for Bannon's exertion tuning: if the
  tuning makes gassed men look clean, it is wrong. The sequel's new mindset
  "will prioritize immersion and physical reactivity above all else."
- **Feel:** the wobble is constant, legible (you can see WHY Bob falls — the
  lean, the overreach), and forgiving. The game never punishes the flop; it
  punishes nothing at all.

## 5. RECOVERY — free, fast, and the reason the flop is fun

- **No health system, no fall damage.** Falling sends Bob back to the last
  checkpoint (glowing zones; autosave on checkpoint, level entry and level
  completion). The only "death" is drowning in the Water level — also just a
  checkpoint respawn. "Jump freely from heights — it's one of the most useful
  exploration tools."
- **No dedicated get-up action** exists in any control list fetched (walk, run,
  jump, grab only). Getting up after a tumble appears to be automatic, via the
  physics as you keep moving. This is **not directly verified** by any source;
  it is the best-supported reading of the control lists.
- **No specific recovery mechanic** for being flung off a ledge (FAQ): "Falling
  usually results in a reset to the last checkpoint or starting position of the
  level." Recovery = respawn, fast and free.
- **Feel:** recovery is FREE. That is what makes the floppiness fun instead of
  frustrating — the flop costs nothing but time, and the checkpoint is always
  close. Bannon cannot copy free recovery (it is wrestling — the down must
  cost), but the lesson is about PROPORTION: the punishment for a physics
  failure should never exceed the fun of the attempt. A botched dive that ends
  the match is too much; a botched dive that costs position and stamina is
  right.

## What Bannon takes

- **The HFF2 rule: never tune the struggle out.** The wobble, teeter and sag are
  the product.
- **Reliable grab, unreliable body.** In Bannon terms: the move fires when asked
  (the input is never betrayed); the physics decides how it plays. The
  player/AI's intent is honored; the outcome is physical. This is exactly the
  exertion plan's design — authored animation stays, physics perturbs.
- **Bracing.** A readable stable state the body returns to. Bannon's balance
  pendulum needs a rest attractor (the "brace"), not just noise.
- **The carry tells the weight.** Posture and balance visibly change under load.
  Bannon's struggle visuals are the same idea; keep them legible.
- **Momentum as the skill ceiling.** The dive/run-up is where mastery lives —
  Phase 3/4 should reward a well-judged run-up, not just gate it.
- **Systems, not documents.** "You make systems, and from those systems, nice
  behaviors emerge." Test the exertion model by playing it, not by reading the
  spec.
- **The expectation test.** "If someone tried to do something in the game then
  either I would make it unattractive to try if it would be too difficult to
  implement, or I would make sure that it works as expected by the player."
  A fresh heavyweight's lariat MUST devastate; a gassed dive MUST fall short. If
  the model produces an unexpected outcome, the model is wrong, not the player.

## What Bannon does NOT take

- **The onboarding cliff.** Wall climbing is "the core skill in Human: Fall
  Flat, and every newcomer fails it on the first try." Bannon's moves are
  one-button; the physics must never make a basic action fail first try.
- **Free failure.** No health, no fall damage, instant respawn. Bannon is
  wrestling — failure must cost (damage, position, stamina). Take the proportion
  lesson, not the zero cost.
- **Physics glitches as content.** Player reports of arms stuck in walls,
  vibration launches (secondhand guide description). Bannon's substeps and caps
  are the defense; a glitch launch in a wrestling match breaks the match.
- **Console-CPU fidelity cuts.** The sailboat cloth sim and rope cut/tie
  mechanics were cut because consoles couldn't run them. Bannon is phone-first:
  scope the physics to the weakest target hardware from the start.
- **Fine manual limb control.** Tried, "really messy," reworked away. Bannon has
  no manual limb control at all — keep it that way.

## Sources

| Source | Label | What it established |
|---|---|---|
| Game Developer, "Human Fall Flat 2 is cancelled..." (Jul 22, 2026) | FETCH-VERIFIED | "Wrong branch of physics"; "too stiff, too polished"; HFF3 restart; "systems... nice behaviors emerge"; 60M players |
| TheGamer interview with Tomas Sakalauskas (Feb 11, 2021) | FETCH-VERIFIED | Arm-control rework; son playtest pivot; physics workarounds; cut rope/cloth mechanics; "too risky for big games" |
| TheGamer, "It's Too Risky" (Feb 11, 2021) | FETCH-VERIFIED | Same interview, physics-unpredictability framing |
| Wikipedia, Human: Fall Flat | FETCH-VERIFIED | RealSense prototype origin; Unity engine; sales history (58M by Dec 2025); multiplayer via Nvidia tech |
| Beginner FAQ (mrm777.win) | FETCH-VERIFIED | Soft-body wobble; independent hands; alternate-hand climbing; no fall damage; checkpoints |
| Basic Controls Guide (mrm777.win) | FETCH-VERIFIED | Sticky-pad hands; torque inputs; look-down pull-up climb |
| Beginner's Guide (gamesnest.org) | FETCH-VERIFIED | Bracing; running dive; momentum; carry posture; Gorilla vs Acrobat |
| Steam store page (app 477160) | FETCH-VERIFIED | "Hilarious, light-hearted physics platformer"; 60M players; 8-player co-op |
| Scene Gamers, HFF2 cancellation (Jul 25, 2026) | FETCH-VERIFIED | Corroborates the Game Developer piece (AI-assisted summary; Game Developer is primary) |
| Guide/review snippets (oyunclubnet.com, diffsense.com, games.gg, dlcompare) | SEARCH-VERIFIED (snippets) | Corroboration only: momentum over button speed; co-op combined forces; no recovery mechanic; glitch reports |

## Could not verify

- Exact joint torques, grab force limits, or body mass — never published.
- Get-up mechanics — no dedicated input in any control list; automatic
  re-righting inferred, not stated.
- The "arm stuck in wall, vibrate, launched" glitch reports are secondhand
  (guide site), not developer-confirmed.
