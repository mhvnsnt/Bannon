# BANNON_ATTIRE — removable attire + spring-bone + twist-helper driver

Lane (j4c), 2026-11-22. Base: `muse/web-upgrade` @ 39413de4 (merge #391).
Brick v1.0.1, appended as the final `<script>` of `BANNON_v150.html` and
`BANNON_v150.src.html` (identical splice; canonical source
`tools/attire/BANNON_ATTIRE.js`, injector `tools/attire/inject_attire.py`).

## 1. Removable attire mid-match

Any garment flagged removable comes off mid-match. The test case is
Toxin's jacket: TOXIN is the canon key aliased to the STING model
(`TOXIN: 'STING'`), default `assets/models/2k26/sting/sting_havoc89.glb`,
and all 7 Sting attires carry the jacket assembly — `M_Jacket` +
`M_U_Acce` (the fringe jacket) + `M_R_A_Acce` — over the real 3D
under-attire (`M_Body` + `M_Tights`). Removal hides the jacket meshes
only; the under-attire is the real mesh already underneath, never a flat
image (Mars's standing rule).

The removed piece is tossed ringside as a real 3D prop: static meshes
sharing the garment's own geometry + materials (bind pose), on a short
ballistic arc, coming to rest on the floor outside the ropes. Restore
puts it back on.

This is a general system, not a jacket one-off:

- Registry: `src/data/removable_attire.json` (canonical editable copy;
  the brick embeds it, so the game needs no runtime fetch). `TOXIN`
  resolves to the `STING` entry; a Sting GLB on any charKey also matches
  by model URL.
- Auto-detect fallback: any mesh matching jacket/robe/vest/cape/coat or
  `*_U_Acce` / `*_R_A_Acce` / `*_L_A_Acce` is removable unless it is on
  the NEVER list (body/head/hair/tights/shoes/eyes can never be removed).
- API: `BANNON_ATTIRE.remove(f, partId)`, `.restore(f, partId)`,
  `.listParts(f)`, `.status()`.
- Triggers: HUD "GEAR" pill button (visible only when the player's
  fighter has a removable part and the match is live), key `G`, console
  API, and `BANNON_ATTIRE.tryCharacterAction(f)` — the general
  character-action seam the combat state machine and the Kishin
  transform call. Removal never changes fighter state (no state-machine
  fork); `registerAction(charKey, fn)` lets later actions override the
  default per character.
- No removal animation clip exists in the bank, so removal is a clean
  hide + prop toss. A dedicated tear-off animation is follow-up work
  for the combat lane, not faked here.

## 2. Spring-bone tassels / fringe / hair

Secondary motion, wired into the post-pose pass (runs inside the
`Fighter.prototype.update` wrapper, after the retarget writes bones):

- Chains: bones matching `Hair_b*` or `Ct_sim_*` are simulated as Verlet
  chains (gravity, damping, distance constraints to rest length), with
  each bone re-aimed at its simulated child position — the standard
  dynamic-bone approach.
- Jiggle: `H_*_Jig_*` helpers (Pec/Lat/Gut/Quad) run as damped harmonic
  oscillators driven by their parent bone's angular velocity, clamped
  to ~0.12 rad, settling back to rest.
- `BANNON_SPRING.setEnabled(false)` is the kill-switch.

Measured limits, stated plainly:

- NO `Hair_b*` / `Ct_sim_*` chains exist on the 175-joint universal rig
  — they are per-attire extras on superset files, dropped by the
  retarget. The chain sim is real and tested (see below), but it only
  fires on models that still carry those bones.
- Sting's fringe is mesh-only (part of the `M_U_Acce` mesh) — it has no
  bones to simulate. Fringe secondary motion arrives when a conversion
  preserves `Ct_sim_*` chains; until then the fringe moves with the
  jacket mesh.

## 3. Twist-helper driver

`H_*_tw*` joints are driven by their parent segment's twist (swing-twist
decomposition of the child bone's rotation relative to its parent about
the live parent→child segment axis). Fractions: `tw01` = 1/3, `tw02` =
2/3, a lone `tw` = 1/2. The driver is pattern-general (`/_tw\d*$/`), so
any tw joint a future file carries is picked up automatically.

On the core-175 rig the joints are `H_Elbow_L/R_tw01/02` (children of
`J_Elbow_L/R`, segment `J_Elbow → J_Wrist`) and `H_Neck_tw` (child of
`J_Neck`, segment `J_Neck → J_Head`). Their rest quats are identity
(measured on the Sting GLB), so the parent-space twist quaternion
applies directly as local rotation. There are NO thigh or upper-arm tw
joints in core175 — the driver covers what the rig has; thigh twist
helpers would need the rig to gain them.

`BANNON_TWIST.setEnabled(false)` is the kill-switch.

## Verification

- `tools/attire/verify_attire.cjs`: (a) syntax sweep of every `<script>`
  block in both staged engine files; (b) 24 math checks against real
  three.js r128 (the engine's version) on a synthetic skeleton built
  from the measured Sting rest data. Results: twist 60° forearm →
  tw01 20.00°, tw02 40.00°; pure flexion → 0.00°; neck 30° →
  H_Neck_tw 15.00°; chain tip lag 2.9 cm with 0.00 mm length error;
  jiggle driven then settles to 0.000°; TOXIN jacket
  remove/hide/prop-land/restore/character-action all pass; watchdog
  rescue after a clobbered update wrapper (tw01 20.00°) + stable
  across frames.
- Browser shell test (`probe_shell.cjs`, real Chromium + real three.js
  + mock Sting-like fighter): all green — globals, all three hooks
  wrapped, GEAR button created and visible, scan/remove/restore/prop,
  tw01 exactly 20° after a 60° wrist twist, watchdog rescue 20°,
  zero errors.
- Live playtest (VM Playwright, 412×915 phone conditions): the brick
  is confirmed LIVE in the full engine (BRICK check true, v1.0.1,
  spring + twist enabled, `BANNON_ATTIRE.status()` reporting). The
  full-match removal run is still owed — run 2 reached character
  select, then the page renderer crashed at the pick (loaded VM);
  re-run on a quiet VM in progress at the time of writing. Video +
  frames in the lane workdir `evidence/` (see CHECKPOINT.md for the
  run record).

## Runtime hook interaction (read before debugging `wrapped`)

`Fighter.prototype.update` is wrapped by MANY systems. Two of them
(LIFTPHYS, EXERT Phase 7) install their wraps from retry loops that can
fire AFTER this brick runs — the outermost function then lacks
`__attireWrapped`, but our wrapper is still in the chain below them and
`postPose` still runs. Do not treat `wrapped:false` as a failure: the
proof is live bone angles (tw01/tw02/neckTw moving with the segment
twist), not the flag. As defense in depth, v1.0.1 adds a watchdog: the
`_loopStep` wrapper (and the rAF fallback) re-run `postPose` for any
fighter the update wrapper missed this frame, guarded by a per-frame
stamp so spring/twist are never double-applied. The watchdog is covered
by verifier tests T7/T7b and the shell probe.

## Files

- `tools/attire/BANNON_ATTIRE.js` — canonical brick
- `tools/attire/inject_attire.py` — injector (tail-anchor + no-double-inject guards)
- `tools/attire/verify_attire.cjs` — syntax sweep + math tests
- `src/data/removable_attire.json` — registry source
- `BANNON_v150.html`, `BANNON_v150.src.html` — brick appended (final `<script>`)
- `docs/BANNON-ATTIRE.md` — this file
