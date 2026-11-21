# Teardown: PhysX Articulations + Havok Animation Blending

Public sources only. No closed binaries were pulled, no closed source was
read. The point of the teardown is the transferable idea — what each system
does that Bannon doesn't — and the verdict on whether it transfers to the
web engine (Rapier 0.14.0) or belongs on the native/UE side.

## PhysX articulations (SEARCH-VERIFIED)

Sources: PhysX 5.1.2 documentation, "Articulations"
(`https://nvidia-omniverse.github.io/PhysX/physx/5.1.2/docs/Articulations.html`,
latest SDK 5.8.0); PhysX SDK LICENSE (FETCH-VERIFIED, BSD 3-Clause,
NVIDIA 2008–2025, 1,517 B, sha256
`eb3e67b17b48c56ef26d8bf6634c0837503fefc28a916f98d4f02272eda50011`).

**Correction to the brief:** PhysX SDK source is OPEN (BSD-3), not closed.
It is still teardown-only for the web engine: it is C++ native with no
maintained JS build, and the web game stays on pinned Rapier 0.14.0 (DI-04).

### What an articulation is

A reduced-coordinate ragdoll. Instead of simulating each body part as a
separate rigid body held together by constraint impulses (the maximal-coordinate
model Rapier and Jolt use), an articulation's configuration is the root pose
plus the joint angles, and the whole tree is simulated as one unit. A floating
articulation (no fixed root) is the ragdoll form. The structure must be a
tree — a loop breaks it.

### What it buys (in PhysX's own terms)

- No joint drift by construction: the joint angles ARE the state, so a limb
  cannot separate from its parent the way an impulse-jointed ragdoll can
  under a hard hit.
- Stable at large mass ratios: a heavy torso dragging light limbs does not
  need the solver iterations a maximal-coordinate ragdoll does.
- Joint drives (position/velocity targets with stiffness/damping) are the
  motor model — the same shape as Rapier's impulse joints with motors,
  which Bannon already uses (`currentRagMotor`, `BPHYS` joint motors).

### Transferable to the web engine?

Not directly. Rapier has no articulations — its ragdolls are maximal-
coordinate bodies + impulse joints, and that is what Bannon's `BPHYS`
ragdoll is built on. Nothing in the articulation model can be bolted onto
Rapier without re-implementing the solver. The transferable idea is the
DESIGN RULE it implies, which Bannon already follows in spirit: keep the
ragdoll tree shallow and the mass ratios sane, and drive it with motors
toward clip targets rather than letting it flop (the AKI/Tekken retarget
pattern: Rapier motors chase clip targets). The articulation model is
noted for the native/UE side, where Jolt (maximal-coordinate, like Rapier)
is the engine — the same non-transfer applies there; Unreal's own physics
(Chaos) is also maximal-coordinate. The articulation idea matters if Bannon
ever moves to a reduced-coordinate solver; it is not a gap today.

**Verdict: study-only for the web engine. Nothing pulled in.**

## Havok Animation Studio (SEARCH-VERIFIED)

Sources: Havok Animation Studio product documentation (public); "Havok
Complete 3.2" interview (public); GDC 2006 paired-animation material
(tackle/punch/push); TIG 2013 deck on animation layers; TCD Character
Physics slides (public).

Havok is closed middleware (no licence to fetch; no binary pulled). The
teardown is from its public documentation and talks only.

### What Havok Animation Studio does

- **Physics–ragdoll ↔ animation blending:** a character is driven by
  animation clips, and physics (ragdoll, hit reactions, getup) blends in
  and out by weight — the character is never purely one or the other.
- **Dynamic down/getup/hit reactions:** getting knocked down, lying on the
  ground, and getting up are physics-driven states with animation layered
  on top, not canned clips.
- **Paired animations:** two characters animated together (tackle, punch,
  push) with a shared timeline — the GDC 2006 material is the classic
  reference for two-body moves.
- **Parametric blends:** blend trees driven by live parameters (speed,
  direction, weight) rather than fixed clip switches.
- **Foot-placement IK + additive layers:** IK keeps feet planted on uneven
  ground; additive layers (flinch, lean, breathe) stack on the base pose.

### What Bannon already has (audited 2026-11-19)

Every one of these, in some form:

| Havok piece | Bannon equivalent |
|---|---|
| Ragdoll ↔ animation blending | `BPHYS` ragdoll + clip-driven motors; `exitRagdollToGetup` blends ragdoll → getup keyframes through `Spring3` targets; `_physBlend` pins the blend |
| Dynamic down/getup/hit reactions | 5-stage getup keyframes + physics layer + ground-sell; `visceralImpact` full-body ripple on hits |
| Paired animations | `BPHYS.linkGrab` two-body coupling + `launchSlam` per-move arcs; the 6 two-performer FBX moves (full pull) |
| Parametric blends | Stamina/poise-driven motor strength (`calculateDynamicPhysicsState`), speed-driven blends |
| Foot-placement IK | Two-bone analytic IK (foot plant, anti-skate) + CCDIK |
| Additive layers | Wobble layer (per-joint springs), flinch, squash |

### Transferable?

The blend ARCHITECTURE is the transferable idea, and Bannon already has it
— validated by the CPW study, which explicitly rejects active ragdoll
("controls... extremely clunky") and validates classical animation +
ragdoll at incapacitation. Havok's own blending is the same shape: animation
leads, physics sells. There is no Havok piece Bannon lacks that a JS
equivalent would add. The one idea worth naming for future work: Havok's
paired-animation SHARED TIMELINE (both bodies on one clock, so contact
frames line up exactly) is the standard the two-performer moves should be
judged against — the side-by-side move review (Bannon vs source game,
frame by frame) is the enforcement of it, and it belongs to the move-review
lane, not this one.

**Verdict: architecture confirmed, nothing to pull in. The blend model
Bannon has IS the Havok model, in JS.**

## What this teardown changed in the lane

Nothing was pulled from either system — and that is the finding. The
industry-standard physics/animation architecture for a wrestling game is
animation-led + ragdoll-at-incapacitation + motor-driven blends, and Bannon
already has it. The gaps were in GAME-FEEL (the hit-stop law, the trauma
shake, the router, DI-06, slow-mo) — the layer this lane built — not in
the physics architecture. The teardown's job was to prove there was no
missing architecture, and it did.
