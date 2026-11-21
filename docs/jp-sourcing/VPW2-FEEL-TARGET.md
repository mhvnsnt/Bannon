# VPW2 Feel Target — What Bannon Should Feel Like

Mars's vision (2026-11-19): VPW2's moves and systems feed the game
underneath the Ultra Violence + Neckbreaker mechanics layer (Lane C) and
Bannon's physics (momentum, weight, collision — not canned clips). The
game should feel like everything WWE games have always been missing,
built on a commercial industry standard.

## The stack, bottom to top

1. **VPW2 (this lane)** — the moves, the timing, the damage numbers, the
   spirit system, the reversals. The wrestling itself.
2. **Ultra Violence + Neckbreaker (Lane C)** — the mechanics layer on
   top: visceral impact, weapon physics, hardcore systems.
   (Deep dives in `docs/northstars/`.)
3. **Bannon physics** — momentum, weight, collision drive everything.
   A move is not a canned clip: the animation is a target the physics
   chases, and weight + momentum change the outcome.

## What "feels like VPW2" means, concretely

- **Moves have windows, not buttons.** Every strike has a damage window
  (Toki1 frames), every grapple has a reversal frame and a breakaway
  frame. The player feels the timing because the timing is real data,
  not animation length.
- **Spirit builds, then pays off.** You can't spam finishers — spirit has
  to be earned move by move, and the crowd (and the meter) tells you when
  it's time. Super finishers are earned, not equipped.
- **Weight matters.** A super heavyweight can't be suplexed like a
  junior; Andre falls down after you bodyslam him because he's Andre.
  VPW2's body types (9 of them, from slim to giant) and the weight
  values in the roster are the tuning inputs.
- **Reversals are a skill, not a prompt.** The reversal window is a few
  frames at a specific point in the opponent's move. Good players feel
  it; the game doesn't flash a button.
- **Damage is specific.** Head/body/arm/leg/speed damage are separate
  numbers per move. Working a body part over a match is a real strategy
  because the numbers support it.
- **Masks and blood matter.** Mask damage, blood chance per move, and the
  blood masks in the teardown are part of the drama — a bloody mask
  match is a story, not a texture swap.

## What "everything WWE games have always been missing" means

WWE 2K games have the presentation and the roster but the wrestling feels
weightless: reversals are a metered prompt, damage is a single bar,
finishers are stored and spent. VPW2's answers — frame windows, spirit,
limb damage, weight classes — are the missing pieces. Bannon takes those
answers and puts them under real physics instead of AKI's animation
system, so a move can be interrupted, redirected, or collapsed by
momentum and collision mid-move. That is the thing no WWE game has ever
done.

## Non-goals

- Do not clone VPW2's look, UI, or roster. VPW2 is the engine under the
  hood; Bannon's presentation is its own (see `docs/game-soul/`).
- Do not copy VPW2's wrestler names or likenesses into Bannon as
  characters. The moves and systems transfer; the people don't (except
  where Mars explicitly directs — e.g., the four + their moves).
- Do not ship the AKI animation data as the final animation. The NPY
  clips are the reference and the retarget source; Bannon's animation
  is physics-driven with the AKI clips as targets.

## Verification

The feel target is met when a playtester can say, without being told:
"the timing feels like the old AKI games, but the moves have real weight
and I can interrupt things mid-move." Until then, it's a spec, not a
result.
