## Movement fix v1.0.11: fighters stop moving like limp rag dolls

Mars (2026-11-20): fighters move like "limp rag dolls or puppets on a little rope band flopped around" and "don't really move like real people or wrestlers." This brick fixes the measured causes from the movement diagnosis (668 telemetry records, phone 412x915).

### What was wrong (measured before)

- Walk pelvis collapsed to **0.35 m** median (crouch-shuffle) — GEN_ locomotion clips are pelvis-relative but played as engine-frame, driving walk/run ~100% of frames.
- Idle torso folded 2° → 72° → 0.5° in ~0.6 s; idle servo error pelvis 0.16 m, hand L 0.77 m (wrong side of torso).
- State-based stiffness was **dead code** (`_HL_MAP` overrode it).
- No balance controller in walk/run/attack; CoM outside support 0.43 m mean walking.
- No root motion — translation is kinematic teleport; root motion during attacks 0.00 m.
- Foot slide 1.0–1.2 m/s; 0.285 m toe-off snap per walk step, clock-driven gait.
- A strike **launched the root 19.4 m out of the ring**.

### What this brick does (append-only, kill switch, byte-identical in both files)

1. **Frame conversion:** pelvis-relative clips rebased in place at LOAD time (`STUDIO.clips` Proxy rebases before assignment lands — covers every clip path; `loadClipFor` hook + 2 s sweeper as defense in depth). Originals stashed for kill-switch restore.
2. **Stiffness revival:** `Spring3.step` replaced with a faithful copy minus `_HL_MAP`, so state half-lives + the `_JHL` gradient + `CLIP_HL_MUL` actually apply.
3. **Balance controller:** velocity-predictive inverted-pendulum impulses on pelvis + head 0.2x, layered on top of the existing servo; plus a target-space layer inside `Spring3.step`.
4. **Root-motion drive:** feedforward — pelvis Rapier body velocity blends toward the kinematic root velocity. 2K baked-root drive validated offline by FK bake.
5. **Gain schedule:** 1.0 grounded / 0.5 airborne or rocked / 0.1 ragdoll-KO, recovering +0.5/s.
6. **Foot planting:** stride = speed x stance time; distance-coupled gait; stance-foot velocity pin toward the world-lock anchor.
7. **Launch fix:** `updateRagdoll` wrapper re-clamps both axes after the engine's clamp + joint-position box clamp; velocity governor (12 m/s linear, 10 rad/s angular); rope-rebound clamp (±3.4 m/s).
8. **Strike recoil:** chest impulse opposite facing once per attack.
9. **Solver:** Rapier solver iterations 4 → 8.
10. **Combat-live gate (v1.0.8):** physics layers run only when `window.__combatLive` is true (the engine's own "may a body be driven at all" signal) — the old `__matchLive` gate went true before the entrance, so the layers fought the entrance choreography.
11. **Gate-transition reset (v1.0.9):** on the false→true combat-gate edge, per fighter: `_mvRootV` zeroed, `_mvSup` dropped, 1000 ms settle window in which balance uses the current support point only.
12. **Support-validation guard (v1.0.10):** skip the balance impulse when the `_arV` support midpoint is >1.5 m from the live Rapier pelvis (retained as a safety net).
13. **Order fix (v1.0.11):** rootFF runs BEFORE impulseBalance. Probe #2 + code analysis proved the knockdown was an order-fight: balance fired its impulse, then rootFF's `setLinvel` overwrote 40% of it every frame, so the pelvis could never close the error and balance fired max impulses forever while the legs took the opposite impulses. Balance's impulse is now the final word each frame; footPin stays last.

Kill switch: `window.BANNON_MOVEMENT_OFF = true` before load installs nothing; `.disable()` at runtime stops every layer and restores original clip keys. All gains tunable under `window.BANNON_MOVEMENT_CFG`. Diagnostics: `.stats()` / `.selfTest()` (30 checks).

### Verification (VM, 4/4 CLEAN)

- Repro A/B/C + probe2, all CLEAN (staged rag=false/false), selfTest 30/30, gate OK, errs 0.
- **Mechanism datum:** both fighters ragdolled during the entrance and GOT UP at t=58.0, **5.4 s BEFORE the bell** (63.4 s); on v1.0.9 they stayed ragdolled 13 s PAST the bell. The reorder lets the getup complete during the entrance — the layers no longer fight the recovery.
- Physics much calmer: govClamps 21 (vs v1.0.10's 380), teleports 2 (vs 21).
- Node: 22/22 math + 9/9 gate checks PASS.
- Honest caveat: the local browser test is load-blocked (2 renderer OOM crashes on this VM under other lanes' Blender renders) — the Oracle VM is the verification path, and its 4/4 CLEAN + the getup-before-bell datum are the evidence. No local run is outstanding as a failure — they crashed on machine load, not on the fix.

### Two physics futures — coordinator's call, not this PR's

PR #273 carries its own `src/modules/BANNON_MOVEMENT.js` (1,112 lines) — a wholesale physics replacement. This PR is the incremental line (balance + rootFF layers on top of the existing engine). The merge coordinator reconciles the two at merge time; this PR does not pick a winner.

### Files changed

- `BANNON_v150.html` — new append-only `<script>` brick before `</html>` (v1.0.11, byte-identical to the .src.html copy).
- `BANNON_v150.src.html` — same brick, byte-identical.

No engine-code edits outside the brick. No deletions. Base: web-upgrade @ b740b8b4 (merge of #296).
