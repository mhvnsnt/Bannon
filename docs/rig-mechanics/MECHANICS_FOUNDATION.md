# Mechanics as Foundation — 2K26 + industry-standard physics under Bannon's prototypes

**Date:** 2026-11-20 (rig/mechanics lane, Phase 3). **Rule:** LAYER, DON'T
REPLACE — the commercial systems are the foundation; Bannon's hand-tooled
prototypes sit ON TOP and get fixed by having a solid base under them.
Nothing of ours gets deleted.

**Sources (all read, not re-derived):** PR #173 (`docs/movement/`:
DIAGNOSIS.md — 668 live telemetry records, phone viewport; STUDY_2K.md;
STUDY_GANGBEASTS.md; STUDY_HFF.md; SOURCES.md), the movement fix
(`BANNON_MOVEMENT.js` v1.0.8, built + statically verified, awaiting live
verification), LIFTPHYS (in the engine), the rotation-frame solution
(`ROTATION_FRAME.md` in this directory — solved this lane), and Phase 4
(`phase4/EUPHORIA_ENDORPHIN_RESEARCH.md`).

## The stack (what sits on what)

```
TOP — OURS (kept, untouched by the foundation work)
  LIFTPHYS ......... muscle fatigue, struggle lifts, selling, balance pendulum
  973-clip system .. the behaviour library (Euphoria's "behaviours")
  Movement brick ... v1.0.8: rebase + stiffness + root feedforward + gate fix
  Procedural layer . poseAttack kinetic chain, poseGetup 5-stage sequence
  AI / input ....... what the wrestler TRIES to do
        │  (targets: joint angles, root velocity, strength 0..1)
        ▼
FOUNDATION — 2K26 (the correct, perfected base)
  Baked root motion .. J_Root XZ + yaw per frame (the clip MOVES the character)
  Hips/CoM curve ..... J_Hips Y per frame (94.58 cm stand, 3.3 cm mat contact)
  Joint rotations .... 60 fps mocap, decoded via the solved rotation frame
  Phase tables ....... anticipation / contact / settle / hold per move
  Paired grapple clips + J_Dock/J_Opponent anchors
  Foot-IK effectors .. J_FootIK_L/R (runtime stance pinning)
        │  (authoritative targets + timing)
        ▼
FOUNDATION — PHYSICS (the industry-standard layer, Phase 4)
  A. Twin-body active ragdoll .. ghost plays clip → Rapier joint PD motors
  B. SIMBICON balance .......... foot placement + torso-upright PD + get-up FSM
  C. Motion matching (later) ... picks which locomotion clip the ghost plays
        │  (torques / motor targets)
        ▼
BOTTOM — ALREADY THERE
  Rapier world ..... rigid bodies, joints, contacts, ring, ropes
  Three.js ......... skinned mesh follows physics bodies (bone sync)
```

**The rule that fixes the flop:** the physics body NEVER tracks a raw clip
pose in open loop. It tracks the *ghost*, and the ghost is balance-corrected
before the motors ever see it. 2K supplies the AUTHORITY (where the body
goes, when); the physics layer supplies the WOBBLE and the recovery; our
prototypes supply the BEHAVIOUR (what the wrestler tries, how tired he is,
how he sells). Every mechanic below follows this split.

**What this lane unblocked:** the rotation frame (ROTATION_FRAME.md) —
`.clips` → FK → Bannon position targets now works, so 2K26's clips can
become the ghost's input. Before this lane, the FK bake was blocked and
only the root-motion channel (positions) was usable.

---

## 1. Idle / standing

**(a) 2K26 foundation.** An idle is a mocap clip like any other: root
stationary, hips at 94.58 cm, small weight shifts baked in. The body
stays up because the clip SAYS it stays up — there is no balance
controller in 2K's character pipeline (Havok never touches the body).
Standing still is a pose, not a control problem.

**(b) Bannon's prototype on top (kept).** BOX_IDLE and the procedural
idle (breathing, guard shifts, look-at targeting). The procedural layer
adds life the mocap doesn't have (reactions to the opponent, taunt
readiness).

**(c) What's broken + how the foundation fixes it.** DIAGNOSIS cause #1:
at idle, with NO input, the torso folds 2° → 72° in ~0.6 s and the
servo drags it back — the visible body hangs 16–77 cm from its targets
( pelvis 0.16 m, left hand 0.77 m) just standing still. Cause: spherical
joints with no limits and no motors; the only thing holding a pose is a
velocity servo. **Fix:** Layer A (twin-body PD motors with limits) holds
the pose with joint stiffness instead of velocity chasing, and Layer B's
upright-torso PD keeps the spine vertical. The 2K idle clip becomes the
ghost's target, so "standing still" is a real pose the motors track —
not a servo fighting gravity at 3× Earth strength. The procedural idle
still drives the ghost's upper-body variation on top.

## 2. Walking / running (locomotion)

**(a) 2K26 foundation.** Locomotion clips ARE root-motion clips: the
root curve carries the travel (walk max 1.38 m/s in the measured
entrance; match-clip bursts to 5.1 m/s in falls/slides), the hips curve
carries the bounce, the feet are planted by mocap + `J_FootIK` runtime
IK. The legs and the root are driven by ONE clock — the clip — so the
gait and the travel can never disagree. Cadence, stride, and speed are
all in the data (286 non-move locomotion/idle motions in hand as files;
their root curves decode the same way as motion 24's).

**(b) Bannon's prototype on top (kept).** `solveFootIK` + the LOCO gait
parameters (stride, phase), `move2D` input-driven root, SIM_PACE
weighting (0.88× for weighted feel), the stamina scaling of spring
frequency. The procedural gait gives responsiveness the clips don't
(input-driven direction changes, speed variation).

**(c) What's broken + how the foundation fixes it.** DIAGNOSIS causes
#5/#6/#7: (i) NO root motion — strikes move the body 0.00 m, walking is
a kinematic teleport at 1.35 m/s while the legs swing on a different
clock; (ii) a 0.285 m toe-off snap on every walk step (stride 0.28 m vs
0.565 m body travel per stance); (iii) the GEN locomotion clips are
pelvis-relative and applied raw, dragging the pelvis target to 0.35 m
(the crouch-shuffle) — walk cadence 4.04 steps/s (real walk ~2/s), foot
slide 1.0–1.2 m/s, CoM 0.43 m outside the feet. **Fix (in order):**
(1) v1.0.8 already rebases the 139 pelvis-relative clips (cause #7 —
done, awaiting live verification); (2) root-motion drive from decoded
`J_Root` curves (STUDY_2K §6 item 1) replaces the teleport — the clip's
root delta becomes the pelvis target velocity, so the legs and the root
share one clock; (3) foot IK with `J_FootIK` targets pins the stance
foot while the root translates (item 3); (4) SIMBICON foot placement
(Layer B) puts the swing foot where the body is GOING, replacing the
clock-driven gait. The procedural gait stays as the input-response layer
on top of the clip-driven root.

## 3. Turning / weight shift

**(a) 2K26 foundation.** Turning is a yaw curve on `J_Root` (up to 90°
inside a single 1.85 s clip, with a counter-rotation wind-up first —
motion 24 yaws −0.35 rad before snapping +1.571 rad). Weight shift IS
the hips curve: the hips Y trace is the centre-of-mass trace (94.6 cm
standing, controlled descent, impact dip, rebound settle). There is no
separate "weight shift" parameter — the mocap performer's mass transfer
is the data.

**(b) Bannon's prototype on top (kept).** LIFTPHYS's balance pendulum
(CoM vs support polygon, thN/phN normalised by the feet — the only real
CoM-vs-support model in the engine, currently lifts-only) and
`poseAttack`'s weight shift (0.09×reach) + pelvis forward drive.

**(c) What's broken + how the foundation fixes it.** DIAGNOSIS cause
#4: during walk/run/attack NOTHING checks balance — the only CoM model
runs in lifts only. CoM-to-support: walk 0.428 m mean / 0.815 p95,
torso lean 43.7° mean / 82.4° max. **Fix:** the decoded hips curve
becomes the balance controller's CoM target (STUDY_2K §6 item 2), and
LIFTPHYS's pendulum generalises from lifts to all movement (it already
computes CoM-vs-support — it just needs to run outside lifts). The
turn becomes a root-yaw drive (from the clip) instead of a teleport +
leg swing. Our weight-shift procedural values (0.09×reach etc.) become
offsets ON TOP of the clip's hips curve, not replacements for it.

## 4. Strikes (punches, kicks, elbows)

**(a) 2K26 foundation.** A strike is a mocap clip with baked root
motion: anticipation hold (0.25 s of near-stillness + counter-rotation
wind-up), ONE sharp energy peak (peak root speed ~4 m/s, peak vertical
velocity −277 cm/s in the measured fall), friction-like deceleration,
ground-contact dip, and a 15-frame hold tail so the clip ENDS at rest.
Hit timing comes from `.adefs` events (`AttackPart_*` / `Hit_*` /
`Sell_*` argument strings are the game's own contact-frame annotations;
motion 6185's body state has 53 events). Strikes MOVE the body — the
root travels with the punch.

**(b) Bannon's prototype on top (kept).** `poseAttack`'s kinetic chain
(hipFire → shoulder → chest whip, weight shift, pelvis forward drive,
windup pull-back −0.15 m) — a real chain, already authored. The strike
feel (impact sparks, camera shake, sound) and the stamina cost model.

**(c) What's broken + how the foundation fixes it.** DIAGNOSIS causes
#2/#5/#13: the punch is over before the arm arrives (strike hand lag
0.16 m mean / 0.56 m p95 through the three-stage lag cascade,
~150–200 ms to 90% of target); strikes move the body 0.00 m; and the
same weak-servo system can EXPLODE (the launch: root 19.4 m out of the
ring, pelvis 10.8 m up, from attacking a passive opponent). The kinetic
chain EXISTS in the authored targets and dies in the lag cascade.
**Fix:** (1) per-move phase tables (STUDY_2K §6 item 4) — anticipation
end, contact frame, settle end, hold tail derived per clip — so hit
sparks, damage, and reversal windows land on the clip's REAL contact
frames instead of linear 0–1 phase; (2) root-motion drive carries the
strike's travel; (3) un-bypassing the state-based stiffness (DIAGNOSIS
cause #3 — `_HL_MAP` overrides the attack 0.045 half-life with the
fixed 0.14 table) makes attacks snappy; (4) PD motors inside the Rapier
solver (Layer A) cannot ring or explode the way explicit springs can —
the launch's mechanism (servo + 3× gravity + rope coupling) is replaced
by implicit constraints that saturate gracefully. The kinetic chain
stays — it finally gets to SHOW because the cascade stops smearing it.

## 5. Grappling (grabs, holds, lockups)

**(a) 2K26 foundation.** Grapples are PAIRED clips on a shared root
frame: one motion ID → many clip records (motion 100 "Waist Lock Grab
& Lockup" has 95 variants: attacker clip, receiver clip, male/female,
weight-class versions). At runtime the receiver is placed so his
`J_Dock` meets the attacker's `J_Opponent` — the "character alignment"
the 2K22 Ringside Report calls a headline improvement. The two clips
agree because they were captured/authored as ONE event. The receiver's
weight is never simulated — it is PERFORMED by his clip.

**(b) Bannon's prototype on top (kept).** The grab path's physics
flavour: loosening the grabbed fighter's drive (`k *= _grabHang`) so
"the grip joint leads (real hang/drag)" — the Gang Beasts wobble Mars
wants in the mix. The struggle system (LIFTPHYS) and the hold/escape
timing.

**(c) What's broken + how the foundation fixes it.** DIAGNOSIS: grapple
behaviour is UNMEASURED (the capture's grapple phase was contaminated
by the launch — P1 ragdolled throughout, ring empty). The grab path
starts from wherever the bodies happen to be, so grapples look
accidental. **Fix:** dock FIRST, physics second (STUDY_2K §6 item 6) —
before loosening, snap the receiver's root to the attacker's
`J_Opponent` anchor (position + yaw) so the pair starts aligned the
way 2K authors it; THEN let Rapier + the Gang Beasts wobble take over.
The loosen-and-drag stays — it just starts from an aligned pair
instead of a random one. A fresh grapple capture (non-launched P1) is
still owed before the grapple fix is designed in detail.

## 6. Throws / slams / suplexes

**(a) 2K26 foundation.** The lift is the attacker's hips curve RISING
while the receiver's clip is docked to him; the throw is the
attacker's root yaw + the receiver's root curve; impact is the
receiver's hips curve hitting its 3.3 cm floor. The receiver's weight
is performed, not simulated — but the ATTACKER's effort is real
mocap (the strain is in the performer's body). Variant selection by
size/style (ID 155 = Giant/Quick/Normal/Slow rope climbs; 2,429 move
IDs have >1 record).

**(b) Bannon's prototype on top (kept).** LIFTPHYS — the struggle-lift
system: TL = 0.62·(1 + 0.45·resist) / (sr·(0.72 + 0.28·stam)), muscles
LD = LR = 10, F = 0.00970, R = 0.00091, game time compressed 6×,
balance SIMBICON PD KP = 2.2, KD = 1.4. This is OUR innovation — the
lift is a physical struggle with fatigue and resistance, not just a
played clip. Kill switch `window.BANNON_LIFTPHYS.enabled = false`.

**(c) What's broken + how the foundation fixes it.** The lift has no
foundation under it: the attacker's root doesn't drive from a clip
(the lift is procedural + physics only), so the lift can drift, and
the receiver's body is pure ragdoll during the throw (no docked clip
to perform the weight). **Fix:** wire the 2K26 throw clips INTO
LIFTPHYS — the attacker's ghost plays the lift clip (hips rising,
root yawing), LIFTPHYS's struggle modulates the ghost's playback
(resistance slows it, stamina scales the motor strength — the same
shape as the existing `freq × √stamina` scaling), and the receiver's
ghost plays the docked receiver clip while his physics body sells
(per-joint strength dial lowered on the throw — the SlaveController
pattern). The struggle stays; it just struggles AGAINST a real lift
instead of against nothing. Weight-class scaling (STUDY_2K §6 item 7):
heavier wrestler → slower root, longer anticipation, lower motor
gains — the same shape as the stamina scaling, new input (character
weight from `.pofo` / `CharProfileTable`).

## 7. Damage reactions / selling (hit reactions, stagger, knockdown, KO)

**(a) 2K26 foundation.** Hit reactions SWAP to a different clip —
gameplay state, not physics. Stamina scales playback; reversals branch
to `reversals.clips` (2,432 records). The body never goes ragdoll in
normal play. Damage/stamina per move lives in `MoveData/AttackData.jsfb`
(SPEC gap G1 — not yet pulled). The reaction clips have the same phase
anatomy as everything else (anticipation/contact/settle/hold).

**(b) Bannon's prototype on top (kept).** The stagger/stun state
machine, the selling system (how a wrestler shows damage), LIFTPHYS
fatigue, the state-based half-lives (attack 0.045, hurt 0.11, stun
0.16 — DESIGNED but bypassed by `_HL_MAP`).

**(c) What's broken + how the foundation fixes it.** DIAGNOSIS causes
#3/#8: the state-based stiffness is dead code (an attack moves with
exactly the same lag as idle — the snap was designed, built, and
bypassed by a hardcoded table), and gravity −30 (3.1× Earth) makes
every moment of weakness look like a collapse, not a sag. When the
servo gain drops (stagger ×0.15, grabbed ×0.45, gassed → 0.04), the
segment is essentially free and falls 3× fast. **Fix:** (1) un-bypass
the state half-lives (one-line-class change — the cheapest big win
alongside the GLB blend fix); (2) the applyedForce gain schedule from
Gang Beasts (1.0 grounded / 0.5 airborne / 0.1 KO — Phase 4 Layer A
per-joint strength dial) becomes the intentional-vs-limp dial: damage
LOWERS the dial (the body goes loose) instead of cutting the servo
gain to near-zero (the body goes free); (3) hit reactions swap the
GHOST's clip (2K-style) while the physics body sells through the
strength dial — the reaction is authored AND physical. The selling
system stays; it drives the dial instead of fighting the servo.

## 8. Getting up (getup sequences, balance recovery)

**(a) 2K26 foundation.** Getups are mocap clips (the 286 non-move
motions include getups) with the same root+hips authority: the hips
curve rises from 3.3 cm (mat) to 94.58 cm (standing) over the clip,
the root stays planted. The game never has to "recover" balance —
the clip performs the recovery.

**(b) Bannon's prototype on top (kept).** `poseGetup` — a 5-stage,
~3.3 s authored sequence with wobble jitter and ground-sell lean.
Slow by design, not by flop (DIAGNOSIS §3). BALANCE_RECOVER upright
pull (gain 0.9) + FOOT_PLANT catch-steps (trigger 0.42 m COM drift).

**(c) What's broken + how the foundation fixes it.** The getup itself
is fine (authored, slow by design). What's broken is the TRANSITION:
after a knockdown the physics body is ragdoll, and the handoff from
ragdoll back to the authored getup has no controller — the body can
be in any orientation when the getup starts. **Fix:** Layer B's get-up
FSM (SIMBICON) — the standard solution (roll to prone → push to
hands-and-knees → stand), driven by the same foot-placement + upright
PD as locomotion. The 2K getup clip becomes the ghost's target for
the STAND phase; the FSM handles the FLOOR phase (getting from
arbitrary ragdoll orientation to the clip's start pose). `poseGetup`
stays as the authored top layer (the wobble and ground-sell are OURS).

## 9. Balance / falling (CoM, stumble, catch-steps)

**(a) 2K26 foundation.** 2K has no runtime balance controller for the
body (mocap + root motion). BUT the two other foundation games do,
and Mars ordered all three mixed in: Gang Beasts (Straighten pairs +
AlignToVector torque — NO joint motors, all drives zero; balance is
force couples + a hidden drive ball under the body) and Human Fall
Flat (`StabilizeHorizontal` — a velocity-predictive inverted-pendulum
stabilizer with 3× prediction on the top body, equal/opposite force
on the ball so the base scoots under the body).

**(b) Bannon's prototype on top (kept).** LIFTPHYS's balance pendulum
(the only CoM-vs-support model), FOOT_PLANT catch-steps, BALANCE_RECOVER,
the stumble states. The procedural wobble (the "trying" that reads as
alive).

**(c) What's broken + how the foundation fixes it.** DIAGNOSIS cause
#4: no balance controller during normal movement — CoM outside support
0.43 m mean in walk, torso lean 43.7° mean. **Fix:** Layer B (SIMBICON)
+ HFF's StabilizeHorizontal (already in v1.0.8 as the balance layer,
awaiting live verification) + Gang Beasts' Straighten pairs (also in
v1.0.8, layered ON TOP of existing motors). The three mechanisms
compose: SIMBICON places the feet, StabilizeHorizontal keeps the hips
over the base with prediction, Straighten keeps the spine in tension.
LIFTPHYS's pendulum becomes the CoM measurement feeding all three
(it already computes exactly the right quantity). The procedural
wobble stays — it's the visible "trying" on top of a controller that
actually works.

## 10. Weight-class / size scaling

**(a) 2K26 foundation.** Per-character weight (`.pofo` 0x28 /
`CharProfileTable.jsfb`) + per-move variant selection by size/style.
2K does heaviness by SELECTING different clips per size — a Giant's
rope climb is a different clip from a Cruiserweight's, not the same
clip slowed down.

**(b) Bannon's prototype on top (kept).** Stamina scaling of spring
frequency (`freq × √stamina`) — the right SHAPE (a tired wrestler
moves slower and looser). Per-character size/weight in the roster.

**(c) What's broken + how the foundation fixes it.** Bannon has no
weight-class movement scaling — a heavyweight moves like a
cruiserweight with different numbers. **Fix:** extend the stamina
scaling's shape to mass (STUDY_2K §6 item 7): root-drive speed and
motor gains scale down with weight class, anticipation lengthens.
When the clip variants are decoded (variant roles are the open
question — @0x40 header field + track-count families), select clips
per size the way 2K does. The stamina scaling stays; mass joins it
as a second input to the same dial.

## 11. Ropes / ring interaction

**(a) 2K26 foundation.** Havok handles the ropes (probably — STUDY_2K
open question 4: ropes weren't in the Ringside Report's physics list;
the arenas lane may know) + weapons, tables, barricades, hair, cloth.
The wrestlers' bodies never touch Havok. Irish whips / rope bounces
are root-motion clips (the root curve carries the run to the ropes
and back).

**(b) Bannon's prototype on top (kept).** The rope coupling, the ring
zones (IRISH WHIP / TOSS labels), the bounce physics.

**(c) What's broken + how the foundation fixes it.** DIAGNOSIS cause
#13: the launch's trigger is not established, but rope coupling is
one of the three candidates (alongside a strike clip's pelvis
trajectory and the frozen `_arV` under ragdoll). **Fix:** the launch
needs its own investigation (v1.0.8 fixed the KNOWN mechanism — `f.z`
assigned after `_zoneClamp` — three ways; the rope-coupling candidate
is still open). The foundation's contribution: PD motors inside the
solver (Layer A) can't be launched by an external impulse the way
explicit velocity servos can, and the ghost-clamp (MasterController
pattern: the animator can't move too far from the ragdoll) bounds
how far the body can fly. The rope system stays; it pushes against a
body that can push back now.

## 12. Stamina / fatigue (cross-cutting)

**(a) 2K26 foundation.** Stamina scales clip playback (tired wrestlers
play the same clips slower / with different variants) and gates move
availability. The numbers live in `AttackData.jsfb` (not yet pulled).

**(b) Bannon's prototype on top (kept).** LIFTPHYS fatigue (the
muscle model: LD/LR/F/R, stamina in the TL denominator) + the spring
frequency scaling + the stamina-driven servo gain (k sinks toward
0.04 as stamina drains).

**(c) What's broken + how the foundation fixes it.** The stamina
scaling SHAPE is right, but its ACTUATOR is wrong: sinking the servo
gain toward 0.04 makes a gassed wrestler a free-falling ragdoll
(cause #1 + #8), not a tired athlete. **Fix:** stamina drives the
Layer A strength dial (per-joint motor strength) instead of the servo
gain — a gassed wrestler is SLOW and LOOSE (low motor force, long
anticipation) but still HELD UP (the balance controller doesn't
depend on stamina). LIFTPHYS stays as the fatigue MODEL; the dial
becomes its output.

---

## Wiring order (what to build first)

1. **Land v1.0.8's live verification** (verify lane owns this — the
   rebase + stiffness + balance + gate fix is the immediate base).
2. **Root-motion drive** (STUDY_2K §6 item 1) — the single biggest
   missing piece; seed code `decode-root2.js` + the FK bake.
3. **FK bake with the solved rotation frame** (item 5) — 202 verified
   move clips + 286 non-move motions → Bannon position targets; the
   ghost's input library.
4. **Layer B balance + Layer A twin-body motors for LOCOMOTION ONLY**
   (Phase 4 §5.1) — against the BEFORE_NUMBERS baseline, before
   touching strikes/grapples.
5. **Phase tables** (item 4) + **foot IK** (item 3) + **grapple
   docking** (item 6).
6. **Weight-class scaling** (item 7) + **LIFTPHYS wiring** (§6 above).
7. **Motion matching** (Layer C, later) + **locomotion clip decode**
   (needs the remaining ~353 MotionArea files — disk-blocked, §6 item 8).

## What this program does NOT do

- Does not re-diagnose the flop (PR #173 did it, measured).
- Does not replace the movement fix (v1.0.8 is the base; this doc is
  the foundation UNDER it).
- Does not build a from-scratch Euphoria clone (Phase 4: no purchase
  is possible; open equivalents cover every mechanism).
- Does not touch the twist/roll defect (rig-fix lane owns it) or the
  playability problems (playability lane owns them).
- Does not claim any mechanic "matches 2K" without the FK-baked clip
  + a side-by-side check (the rotation frame is solved; the bake +
  visual check are the next lane's work).
