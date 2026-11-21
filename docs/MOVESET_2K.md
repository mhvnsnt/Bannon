# The Moveset System (2K-style)

How Bannon's movesets work, in plain language. A moveset is everything a
wrestler can do in a match: every strike, throw, dive, hold, taunt, comeback
trick, and the plan for how the computer uses them. This system is modelled
on WWE 2K25/2K26's Create-a-Moveset editor, with Bannon's own pieces layered
on top.

## The big idea: a move is a slot

2K doesn't give a wrestler one big bag of moves. It gives them **slots**,
and each slot is one specific situation: where you are, where the opponent
is, and what you pressed. Bannon does the same — **109 slots** across
17 categories.

## The categories (the left-hand list)

These match the 2K moveset menu, in the same order:

| Row | What it holds |
|---|---|
| STANDING | Both wrestlers on their feet: light/heavy strikes (with directional variants), running attacks, front and back grapples |
| GROUND | The opponent is down: strikes and grapples on a face-up, face-down, or seated opponent, including deadlifts |
| CORNER | The opponent is stuck in the corner: corner grapples, corner strikes, running attacks, avalanches off the top rope, Tree of Woe |
| ROPE | The opponent leaning on the ropes, and rebound attacks off the ropes |
| IRISH WHIP | Throwing the opponent into the ropes — normal whip, strong whip, whip into the corner, and the rebound attack |
| APRON | Moves on the edge of the ring, from the ring to the apron and back |
| SIGNATURES | 5 signature slots (see Meters below) |
| FINISHER | 5 finisher slots + the Super Finisher (see Meters below) |
| DIVING | Flying off the top rope, the middle rope, or the barricade |
| SPRINGBOARD | Bouncing off the ropes into a move — standing, running, from the corner, or out to the floor |
| HOLDS | Submission holds (standing and ground), working holds (rest holds), and limb-targeted holds |
| MATCH TYPE | Moves for special matches: ladders, cages, tables, weapons, battle royals |
| OTHER ATTACKS | Running attacks, comeback sequences, show-off moves, dirty tricks, drag attacks |
| PRE-MATCH | What happens before the bell: taunt, attack, pose |
| COMBOS ★ | Your 30 chained attack sequences (Bannon puts these on the main list; 2K buries them) |
| PAYBACKS ★ | Your two comeback abilities (same — Bannon surfaces them) |
| TAUNTS ★ | Crowd, opponent, wake-up, and favorite taunts (same) |

★ = a Bannon row, added on top of 2K's list.

Inside a category, the second panel splits slots into groups — for
STANDING that's FRONT / REAR / CARRY / FOOT CATCH / LEVERAGE PIN, exactly
like the 2K screenshot. CARRY holds the four carry positions: Powerbomb,
Cradle, Fireman's Carry, Shoulder Carry.

## Combos: 30 chains

Every wrestler has 30 combos. A combo starts with a light attack, then
chains light and heavy hits (2–4 hits total), and ends with an **ender**.
The ender type matters — it decides what the last hit does:

| Ender | What the last hit does |
|---|---|
| Stun Strike | Stuns them, but they stay standing |
| Knockdown Strike | Knocks them off their feet |
| KO Strike | Can end the match if knockouts are on |
| Technical Takedown | A clean, technical takedown |
| Light Grapple Finish | The chain ends in a quick grapple |
| Heavy Grapple Finish | The chain ends in a big grapple |
| Submission Finish | The chain ends by locking in a hold |

The editor's chain builder lets you name a chain, add/remove light/heavy
hits, pick the ender type, and pick the actual ender move. Five starter
chains come pre-built in the default moveset.

## Signatures, finishers, and the two meters

The 2K26 slot model on the 2K25 meter flow:

- **5 Signature slots + 5 Finisher slots.** Any move — strike or grapple,
  any position — can fill any slot.
- **Two independent meters.** Signatures and finishers fill separately and
  fire on different inputs. The Signature meter fills as you build
  momentum; a full meter lets you hit a Signature.
- **The Finisher meter holds 3 stocks.** Spend 1 stock for a Finisher.
  Spend all 3 at once for the **Super Finisher** — a bigger version that
  needs a specific setup (for example, the opponent on the top rope).
- The editor shows live counters: **SIG x/5 · FIN x/5**.

## Paybacks: the comeback abilities

Up to 2 per wrestler, and you can switch which one is "primary" mid-match.
All 19 from 2K's manual, in plain language:

| Payback | What it does | DQ risk |
|---|---|---|
| Blackout | Teleport behind your opponent | |
| Comeback | Your strikes do extra damage for a short time | |
| Low Blow | Slow them down with a low blow | ⚠️ Yes |
| Move Thief | Use your opponent's own finisher against them | |
| Run-In | Call an ally to ringside | |
| Poison Mist | Spray mist in their eyes | ⚠️ Yes |
| Power of the Punch | Brass knuckles — one huge punch | ⚠️ Yes |
| Resiliency | Escape a pin, submission, or elimination easily | |
| Iron Jaw | Instantly clear stun | |
| Rage | Instantly fill your Finisher meter | |
| Fireball | Throw a fireball at them | ⚠️ Yes |
| Soul Siphon | Drain their health into yours | ⚠️ Yes |
| Paparazzi | Summon photographers to distract them | |
| Freeze | Shock and confuse them — they stop cold | |
| Powder | Throw powder in their face | |
| Adrenaline Rush | Get up fired up, with armor and speed/stat boosts | |
| Bully | Intimidate the referee into a fast count on your next pin | |
| Dirty Breaker | Instantly reverse their next attack | |
| Ref Bump | Knock the referee out of action for a while | |

DQ-risk paybacks are flagged in the editor with a warning badge.

## AI settings: how the computer wrestles in character

New to Bannon, from 2K25. Every slot has three settings that tell the
computer how and when to use the move in it:

- **Priority** — how likely the computer is to pick this move at all.
  Preferred = use it a lot, Normal = as often as anything else,
  Rare = save it for once in a while.
- **Repetition** — how soon the computer will use the same move again.
  Often / Normal / Rarely.
- **Timing** — which part of the match the move belongs to. Early (an
  opening move), Anytime, Late (saved for the finish).

Slots with no stored settings use the default (Normal / Normal / Anytime),
and defaults are not stored — the save only keeps what you changed.

## The move catalogue

`assets/moves/bannon_move_library.json` — **175 moves**, up from 53. Every
original entry is intact; the expansion adds more ground, corner,
rope/apron, springboard, hold, taunt, dirty-move, and leverage-pin moves,
plus three new sections. The 2026-11-19 full pull added 31 moves: 23
generic WrestleMania XIX specials, 4 family adds (plain Powerbomb,
Brainbuster, Superkick, Tombstone Piledriver — distinct from the existing
variants), and 4 FBX moves (Suplex, German Suplex, Chokeslam, DDT) with
two-performer clips wired. 53 more XIX persona names wait in
`assets/moves/wmxix-pending-renames.json` for Mars's canon renames.

- **pins** — the leverage pins (small package, victory roll, schoolboy,
  crucifix...), routed through the pin system.
- **taunts** — crowd / opponent / wake-up / favorite taunts. Taunts don't
  route through physics — they're poses, not hits.
- **positions** — Irish Whip, Strong Irish Whip, the lock-up, ring
  entry/exit and drag actions.

Every catalogue entry maps to a **real engine key** that the physics
routes through `resolveGrapPos`. The keys below are the verified in-use
set, taken from the four library files that already route through the
engine (`bannon_move_library` + `mdickie_moves` + `mdickie_buckle_moves` +
`mdickie_ground_moves`). New moves use only these keys — no invented ones.

- **Grapple positions (29):** ATOMIC_DROP, BACKBREAKER, BACK_SUPLEX,
  BRAINBUSTER, BUTTERFLY_DDT, CHOKESLAM, CORNER_CHOKE, CORNER_STRIKE,
  CORNER_THROW, CROSS_POWERBOMB, DDT, ELECTRIC_CHAIR, FALLAWAY_SLAM,
  FIREMANS_CARRY, GORILLA_PRESS, GROUND_MOUNT, GROUND_STRIKE, PILEDRIVER,
  POWERBOMB, PUMPHANDLE_SLAM, REAR_SUPLEX, REVERSE_DDT, SIDE_SLAM,
  SPINEBUSTER, STANDARD, STUNNER, TOP_ROPE, T_BONE, VERTICAL_SUPLEX
- **Dives (13):** CROSSBODY, DIVING_ELBOW, DIVING_HEADBUTT,
  DIVING_LEG_DROP, DOUBLE_STOMP, FOURFIFTY, FROG_SPLASH, PHOENIX,
  SHOOTING_STAR, SPIRAL_TAP, SPRINGBOARD_SPLASH, SWANTON, TORNILLO
- **Submissions (19):** ANKLE_LOCK, ARMBAR, ARM_TRAP_CRANK, ARM_TRIANGLE,
  BACK_BEND, BOSTON_CRAB, BRIDGING_CHINLOCK, CAMEL_CLUTCH, CHOKE,
  CROSSFACE, DRAGON_SLEEPER, ELEVATED_CRAB, FIGURE_FOUR, HALF_CRAB,
  KIMURA, REAR_NAKED, SCORPION, SLEEPER, TOE_HOLD
- **Pins (4):** small_package, victory_roll, rollup, crucifix
- **Position actions (7):** whip, lockup, force_out, force_in, drag_out,
  drag_in, drag_down
- **Positions (14):** STANDING_FRONT, STANDING_REAR, GROUNDED_HEAD,
  GROUNDED_LEG, GROUNDED_LEGS, GROUNDED_SIDE, GROUNDED, CORNER, APRON,
  ROPE_REBOUND, RUNNING, TOP_ROPE, MIDDLE_ROPE, SPRINGBOARD

Caveat: the `GRAPPLE_POSITIONS` / `DIVE_TYPES` tables live inside the
4 MB engine file (`BANNON_v150.html`). They were read directly on
2026-11-19 (full pull): the engine holds 29 grapple keys and 16 dive
keys. Most library keys are real engine keys; a few are library-only and
resolve through the engine's fuzzy fallback (`resolveGrapPos` falls back
to STANDARD when no exact key matches): PILEDRIVER, STUNNER,
CORNER_THROW, TOP_ROPE, GROUND_MOUNT, GROUND_STRIKE, CORNER_CHOKE,
CORNER_STRIKE on the grapple side, and DIVING_LEG_DROP, FOURFIFTY,
FROG_SPLASH, SPRINGBOARD_SPLASH on the dive side (the engine spells them
DIVING_LEGDROP, CORKSCREW_450 / IMPLODING_450, SPLASH). Engine keys no
library move uses yet — available for future moves and renames:
DOUBLE_UNDERHOOK_SUPLEX, DRAGON_SUPLEX, FALCON_ARROW, FISHERMAN_SUPLEX,
GUTWRENCH_SUPLEX, NORTHERN_LIGHTS_SUPLEX, SAITO_SUPLEX, TIGER_SUPLEX,
and dives CORKSCREW_450, DIVING_LEGDROP, DIVING_STOMP, IMPLODING_450,
MOONSAULT, SENTON, SPLASH.

## How the editor loads the catalogue

The match engine loads the JSON at runtime (`BANNON_MOVE_LIBRARY.load`
fetches the manifest from `assets/moves/`). The React Creation Suite never
loaded it at all — the old MovesetBrowser used hand-written mock moves.
`src/data/moveLibrary.ts` is the React side's loader: a static JSON import
(Vite bundles it; `resolveJsonModule` is on in tsconfig) converted once
into `UMovesetLibraryAsset`s. Same file, same moves, both sides of the game.

## Moveset DNA: sharing a moveset

`movesetToDNA()` / `movesetFromDNA()` in `src/data/moveset2k.ts` pack a
whole moveset — slots, combos, signatures, finishers, Super Finisher,
paybacks, AI settings — into one short string (about 6 KB for a full
moveset, starting `BMV1.`). Copy it, send it, paste it in: the other
person gets your exact moveset. Only filled slots and changed AI settings
are stored, so it stays small.

## Saving: where a moveset lives

- **In the editor:** the moveset auto-loads from localStorage
  (`bannon_moveset_2k_v1`) and the SAVE button writes it back.
- **On a wrestler:** `SuperstarProfile.moveset` holds the full moveset.
  The serializer writes it to the save profile two ways: the full
  `Moveset` object, and the flat `MovesetSlots` map (slotId → moveId) for
  anything that only reads the flat map. Old saves without a moveset get
  the default moveset, with any flat `MovesetSlots` entries laid over it —
  nothing saved is lost.
- **Attires / bio / personas** (same profile, added for the AttireScreen
  and CreationSuite): `extraAttires` holds attire slots 2–4 (Ring 2,
  Entrance 1, Entrance 2 — slot 1 stays as the profile's own clothing),
  plus `bio` and `personas` (each persona points at an attire label and a
  moveset). All optional; old saves load them as undefined.

## What the editor does better than 2K

- **Search, sorting, and filters on every move list.** 2K's lists have no
  sorting at all — Bannon sorts by name, power, or stamina, and filters by
  fighting style and move type.
- **Combos, paybacks, and taunts on the main list**, not buried in
  sub-menus.
- **A live slot counter** per category, so you can see at a glance what's
  still empty.
- **Moveset DNA** — share a whole moveset as one string.

## What's not wired yet

- **Practice Play** — the button is in the editor, but the hook into the
  match engine isn't built. It says so when you press it.
- **The meters are match-time state.** The editor shows the two meters and
  the 3-stock finisher display, but the live values only exist during a
  match — the editor shows them empty with an explanation.
- **The new pins / taunts / positions sections** are read by the React
  editor. The HTML engine's loader reads the five original sections; it
  will need a small update to pick up the three new ones.
- **The Create-A-Finisher editor** saves the recipe to localStorage and
  puts the impact move in Finisher 1. A fully custom stitched finisher
  animation still needs engine work.

## Files

| File | What it is |
|---|---|
| `src/data/moveset2k.ts` | The data model + data: 109 slots, 30 combos, 19 paybacks, AI settings, meters, defaults, validation, DNA |
| `src/data/moveLibrary.ts` | Loads `bannon_move_library.json` into typed move assets |
| `src/components/MovesetBrowser.tsx` | The 2K moveset-menu editor (K2 kit layout) |
| `src/lib/movesetUtils.ts` | Slot validation, combo helpers, AI-setting defaults |
| `src/types/character.ts` | `SuperstarProfile.moveset` + extra attires / bio / personas, serializer round-trip |
| `src/data/schemas.ts` | `UMovesetLibraryAsset` catalogue fields, `FCreationSaveProfile.Moveset` / `ExtraAttires` / `Bio` / `Personas` |
| `assets/moves/bannon_move_library.json` | The catalogue: 175 moves |
| `docs/MOVESET_2K.md` | This file |
