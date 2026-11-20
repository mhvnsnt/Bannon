# Physics + Game-Feel Pull-In

Branch `muse/web-upgrade-physicspull` (base `muse/web-upgrade`), 2026-11-19.
The capstone directive: pull in ALL the top industry-standard stuff that helps
the innovative/new physics — from all the games, all the software/apps,
open-source OR closed stuff torn down and rebuilt — anything that makes the
physics and systems better.

## The headline finding

The web engine was far more built-out than the brief assumed. Before pulling
anything in, the engine was audited line by line (`BANNON_v150.html`, 65,082
lines) against the brief's shopping list — and most of it was already there.
This lane's job became: **find the real gaps, fill them with the
industry-standard layer, and prove each fill in the game.** Nothing was
duplicated.

### Already present — do NOT re-pull (audited 2026-11-19)

| What the brief asked for | What the engine already had |
|---|---|
| Hit-stop / freeze frames | `triggerHitStop` (freezes the sim, keeps rendering + camera jitter) — but durations were ad-hoc per call site |
| Camera shake | `camShake` white-noise jitter, decay `*=0.85` — the wrong algorithm (see below) |
| Squash & stretch | `this.squash` — attacker compresses on contact |
| Flinch / hit reaction | `poseFlinch`, `visceralImpact` (full-body ripple, catch-step legs, impact damping spike, stagger) |
| Wobble / follow-through | Per-joint under-damped springs + chain ripple via `kickWobble` |
| Two-body grapple solvers | Rapier-joint coupling (`BPHYS.linkGrab` spherical impulse joints, `stepGrapple` strain-break reversals, `launchSlam` per-move arcs, `PHYS_GRAPPLE`/`PHYS_STRIKE` on by default) |
| Per-trajectory strike forces | `physStrike` force vectors |
| IK / foot plant | Hand-written two-bone analytic IK (foot plant, anti-skate) + vendored `CCDIKSolver` (MIT) + `BANNON_GRIPIK` (grapple hands onto the body) |
| Exhaustion-driven motors | `calculateDynamicPhysicsState`, `currentRagMotor` (poise-driven) |
| Biomech joint limits | `BIOMECH_LIMITS` (v72) |
| Juggle float | Tekken-style juggle |
| Cloth, ropes | `BANNON_CLOTH`, `BANNON_ROPES` |
| Getup + post-getup window | 5-stage keyframes + physics layer + ground-sell + 0.55s invuln at `exitRagdollToGetup` + 0.3s at getup end (DI-22/DI-23 structurally present) |
| Crowd reaction | `crowdReaction` on big impacts |
| Per-joint trauma buffering | `traumaBuffer` in `Spring3.step` |

### The real gaps — what this lane pulled in

1. **Trauma-based camera shake (Eiserloh).** The old shake was white noise —
   `(Math.random()-0.5)*camShake` every frame — the exact thing the
   industry standard says not to do: it teleports the camera every frame.
   The standard (GDC "Math for Game Programmers: Juicing Your Cameras With
   Math", SEARCH-VERIFIED across 6+ sources): trauma 0..1, hits add, linear
   decay, visible shake = trauma², offsets from smooth noise. Measured
   in the smoke test: mean frame-to-frame camera jump 0.0126 world units
   vs 0.4189 for the old white noise — **33× smoother**, max jump 0.159 vs
   0.924. The native lane had already written this law in C++
   (`bannon_gamefeel.h`); the web brick mirrors it number for number
   (decay 1.2/s, same hash value noise, same 11/13 Hz channels).
2. **The hit-stop LAW.** Hit-stop worked, but durations were hard-coded per
   call site (0.025+mag×0.10 here, 0.12 there, (0.05+impact/650) there) —
   no central law, no finisher/KO weighting, no cap. The fighting-game
   standard (SEARCH-VERIFIED: jab 2–3f, medium 4–6f, heavy 8–12f, killing
   blow 12–20f often + slow-mo; SF6 Drive Impact 12f freeze): the law is
   `min(12, 2 + damage×slope + finisher?4 + ko?3)`, mirroring the native
   lane's formula, with the slope calibrated to the web damage scale from
   measured in-game numbers (`tools/harness/gamefeel_calibrate.cjs` —
   see `verify-log.md`). The full inventory is 12 `triggerHitStop` call
   sites per engine file: 4 route through the law (strike, KO, slam,
   juggle), 3 are skipped when the brick is present (dive extra, contact
   polish, weapon-weight — all fire after `applyDamage` in the same hit),
   5 one-off beats keep their own freezes (mat landing, block, ring toss).
   `applyDamage` is wrapped by eight bricks that all call through to the
   base implementation, so the law's edit to the base is live.
3. **One impact router.** The web had 5 scattered calls per hit
   (hit-stop + camShake + crowd + flinch + traumaBuffer, each set
   separately). New move code now has one correct call:
   `routeImpact(damage, impactVelMs, finisher, koBlow)` — hit-stop frames,
   trauma add, crowd pop out of one event. The four retrofitted hit paths
   pass `impactVel=null` (their existing camShake/crowd lines already feed
   those systems — feeding them twice would double the shake).
4. **DI-06: victim resistance in the throw arc.** `launchSlam` scaled the
   arc by the ATTACKER's stamina only — a fresh victim flew exactly like
   a limp one. The brick wraps `BPHYS.launchSlam` (a wrapper, not an engine
   edit — Lane A owns the delivery area): the victim's stamina scales the
   slam spec's arc numbers (fresh → 0.70×, gassed → 1.0×). Documented
   stopgap: Lane A's delivery model couples resistance through the
   pendulum properly and may remove the wrapper.
5. **Slow-mo finisher-KO.** The native law's finisher+KO branch: timeScale
   0.08 instead of a hard freeze. The web had hard freeze only. The loop
   head and the BPHYS step both scale (Rapier runs on its own clock — scale
   only the loop and the bodies run full-speed through the slow-mo).

## What was pulled in (this PR)

| Piece | File | Wiring |
|---|---|---|
| `BANNON_GAMEFEEL` brick | `tools/physics/bricks/BANNON_GAMEFEEL.js` | `tools/physics/inject_gamefeel.py` injects into both engine files (idempotent, anchor + count checks, `node --check` on the brick + all `<script>` blocks of both files after injection) |
| Smoke test (43 checks, headless) | `tools/physics/gamefeel_smoke.cjs` | `node tools/physics/gamefeel_smoke.cjs` — laws, trauma, noise smoothness, router, finisher detection, slow-mo branching, DI-06 wrapper |
| Calibration probe | `tools/harness/gamefeel_calibrate.cjs` | Measures live dmgPost / hit-stop durations / camShake peak / slam specs — the numbers the slope was calibrated from |
| Visibility probe | `tools/harness/gamefeel_probe.cjs` | Proves from a later script what the brick can see (camShake, triggerHitStop, applyDamage, renderer…) + identifies the live applyDamage wrapper chain |
| In-engine gate (6 checks) | `tools/harness/gamefeel_gate.cjs` | Boots the real game; law holds in-game, trauma A/B on the real camera, DI-06 velocity ratio, slow-mo KO end-to-end, regression |

## What was deliberately NOT pulled in — and why

| Candidate | Licence (FETCH-VERIFIED) | Verdict |
|---|---|---|
| Jolt Physics 5.7.0 | MIT | **NOT pulled for web — the native lane owns it.** Another program (`bannon-verify-and-complete`, `lanes/industry-pull`) is already building Jolt 5.7.0 as native C++ (325M vendored). The web engine stays on pinned Rapier 0.14.0 (DI-04). This lane mirrors the native lane's game-feel LAWS into JS bricks — the LIFTPHYS mirror pattern — which is not duplication. See the handoff for the overlap report. |
| MuJoCo | Apache-2.0 | NOT pulled — a WASM build exists, but a second physics engine serves no moves-standard need. Rapier + the existing systems cover it. |
| three-mesh-bvh | MIT | DEFERRED — mesh-accurate hit location is interesting, but it's a big integration with a mobile perf risk, and joint-distance hits already work. |
| Bullet | zlib | NOT pulled — superseded by Rapier/Jolt; study value only. |
| Box2D | MIT | N/A — 2D. |
| PhysX SDK | BSD 3-Clause (NVIDIA 2008–2025) | **Correction to the brief: PhysX source is OPEN, not closed.** Still teardown-only for the web (C++ native, no maintained JS build). Articulations (reduced-coordinate ragdolls) studied — see `teardown-physx-havok.md`; nothing transfers directly to Rapier, which has no articulations. Noted for the native/UE side. |
| fullik | MIT | NOT pulled — two-bone analytic IK + CCDIK already cover it. |
| Rapier 0.21.0 | Apache-2.0 | NO version bump — DI-04 pins 0.14.0. |
| Active ragdoll | — | REJECTED direction per the CPW study ("controls... extremely clunky"). No new evidence to revisit it. Bannon's model — classical animation + ragdoll at incapacitation — is the validated one. |

## How it serves the moves standard

Mars's core ruling: every move must match the real game frame by frame
(positions, timing, contact, sell) — if it doesn't match, it's wrong. This
lane was judged by that standard:

- **Contact feel** is the hit-stop law + trauma shake + router: the freeze
  and the camera are what make a landed move READ as contact. A jab that
  freezes 2f and a heavy that freezes 8f is the difference between a move
  that looks right and one that looks like two dolls passing through each
  other.
- **Sell feel** is DI-06: a fresh victim resisting the throw arc is the
  sell — the victim's body tells you the move's weight.
- **The signature moment** is slow-mo on finisher-KOs: the beat the crowd
  remembers.
- A physics toy that doesn't serve the moves standard was not pulled in —
  that's why MuJoCo, three-mesh-bvh and a second engine are on the
  not-pulled list.

## Evidence labels

Per the repo's evidence-label law: every source in this lane carries
FETCH-VERIFIED (bytes fetched, size + sha256 in `verify-log.md`),
SEARCH-VERIFIED (page text seen, no bytes), UNVERIFIED (fetch failed, exact
error recorded), or BROWSER-GATED (needs the live browser). A source enters
a ranked list ONLY as FETCH-VERIFIED with a licence verdict present.

## Files in this folder

- `README.md` — this file.
- `verify-log.md` — evidence labels, licence sha256s, calibration numbers,
  smoke-test + gate results.
- `teardown-physx-havok.md` — PhysX articulations + Havok animation
  blending, from public sources only.
