# Ropes fix — web upgrade lane

**Branch:** `muse/web-upgrade-ropes-fix` (off `muse/web-upgrade` @ `1a5eaf96`)
**Date:** 2026-11-19
**Status:** both defects fixed and verified. Ropes are provably straight in-game and reliably built at menu. Hosting lane still runs the live play test.

## The defects

The frontend lane found two defects blocking the playable link (see `docs/handoff/web-upgrade-frontend.md`, runs 5–6):

1. **Tangled ropes in-game** — fight frames showed the ropes as a tangled zigzag web (adjacent node steps up to 0.91 m after 5 simulated seconds; a settled rope reads ~0.01–0.05 m), while the base positions were perfectly straight and the isolated truth harness passed 10/10.
2. **Flaky build at menu** — run 6's single FAIL was `BANNON_ROPES_RAPIER.status().built === false` with `rapierLive:true` after a full 60 s poll; a probe run never built in 90 s.

## Root cause 1 — frame-dt spring evaluation is unconditionally unstable

The ropes brick applied the mass-spring law (`applySprings`) once per `BPHYS.step` call with the **frame dt**, while the world integrates at fixed 1/120 substeps. The chain's longitudinal mode runs at ω ≈ 60.6 rad/s (link k=900 on both neighbours + tensionXZ 70); an explicit spring evaluated with dt is unstable past dt = 2/ω ≈ 0.033 s. The game loop passes `min(frameDt, 0.05) × SIM_PACE` (SIM_PACE default 0.88), so the live dt is 0.044 on every slow frame — past the limit, ωdt = 2.67, and the alternating node mode grew ~7× per frame until the velocity cap bound it and the ropes shredded within seconds.

Isolation proof (`tools/harness/rope_fix_probe.cjs`, base code, same live world, only dt varied):

| dt | result after 5 sim s |
|---|---|
| 1/60 (truth-harness dt) | SETTLES (max adjacent-Y step 0 → 0.055, smooth sag) |
| 0.03 | EXPLODES (adjY 0.983, disp 1.283 by call 34) |
| 0.05 | EXPLODES (adjY 1.259, disp 1.409 by call 24) |
| 0.09 | EXPLODES (adjY 1.127, disp 1.353 by call 24) |

Live fight on base code: game-loop `BPHYS.step` dt pinned at 0.044 every frame (n=38), worst-rope displacement 0.506 → 8.173 → 15.79 over 15 s. Contact census: **0 contacts** between rope nodes and non-rope colliders (433 colliders, 132 bodies) — spawn-overlap/collider cause ruled out. No double build (12 ropes / 108 bodies). Base positions straight. The truth harness passed 10/10 only because it stepped exclusively at 1/60 — the gap that let the bug ship.

Real-device relevance: stable at 60 fps (dt 0.0147) but any sustained dip below ~27 fps (frame dt > 0.0375 s) explodes the ropes; weak damping (0.25) means they stay tangled for seconds after recovery. Not a sandbox-only artifact.

## Root cause 2 — race between two world-creation paths, no menu retry

The world can be created at menu by (a) the ropes brick's init tick via wrapped `BPHYS.world` (calls `ensureRopes` → builds), or (b) the menu preview fighters' `buildAR` → closure-local `world()`, which bypasses the wrapper so `ensureRopes` never runs. The old tick stopped as soon as `__bpw` existed OR after 40 tries (~20 s). If buildAR won the race, nothing at menu ever retried: `BANNON_ROPES.update` is `_live`-gated (fight or move-preview only) and `ensureRopes` never created the world itself.

Proof: one base-code boot reproduced it on the plain boot path (Rapier ready 7.2 s, but after a 90 s poll: `built:false, rapierLive:true, ropes:0, bodies:0, hasWorld:true`); a second boot the tick won (builds:1). Menu probe: `BANNON_ROPES.update` called **0 times in 10 s** at menu; menu preview fighters both have active ragdolls. Deterministic repro: drop ropes + world at menu → 30 s polling, `hasWorld` stays false, `built` stays false, `rapierLive` stays true. Forcing a build later (`BPHYS.world(); RP.rebuild()`) works — the failure is purely the trigger, not the build.

## What changed

All engine edits are inside the `BANNON_ROPES_RAPIER` brick, mirrored identically to `BANNON_v150.html` and `BANNON_v150.src.html` (brick byte-identical, 33,429 bytes each). No other brick touched. No on-screen text added. The ropes-ON default is unchanged.

1. **Per-substep springs (Defect 1).** New `wrapWorldStep(w)` wraps the Rapier world's `step` method so `applySprings(1/120)` runs once per actual substep; guarded by `w.__ropesStepWrapped`. Removed the `BPHYS.step` wrapper from `wrapAll()` (with a NOTE comment explaining why). The `BPHYS.world` wrapper now calls `wrapWorldStep(w)` then `ensureRopes()`. `applySprings` itself is UNCHANGED (same signature/math/clamp) so the truth harness extraction still works. Stability: per substep the springs add k·u·(1/120) of velocity while the step integrates 1/60 s (see the timestep finding below); stability needs ω²·dt_spring·dt_step < 4, and here it is 3670/(120·60) = 0.51 — deeply stable at any frame rate.
2. **Reliable build (Defect 2).** `ensureRopes()` now creates the world when Rapier is live and no world exists (with re-entrancy guard `RP._ensuring`, since `world()` re-enters via the wrapper), and calls `wrapWorldStep(window.__bpw)` (covers worlds created inside BPHYS via buildAR/buildKD). Init tick is now persistent-until-built: stops ONLY on `RP.built`, `!RP.enabled`, `!_inArena()`, `ROPE_PHYS===false`, `RAPIER_READY===false`, or a 10-minute backstop (1200 tries × 500 ms); each tick runs `ensureRopes()`. The boot race is closed by construction — the tick cannot stop before the ropes are built (given Rapier loads and the arena is an arena) — not just by timing luck.
3. **Truth harness updated** (`tools/harness/rope_rapier_truth.cjs`, now 14 checks): `stepFrame` mirrors the fixed brick (springs once per actual substep at the substep dt); added `maxAdjY` metric (zigzag meter) and phase 4 hostile-dt checks (dt=0.05 and 0.09, 5 sim s each); header documents the 1/60-only gap. Sag/maxAdjY thresholds calibrated to 0.08 against the measured settled values (~0.054 m sag / ~0.052 m maxAdjY) — a brokenness gate, not a tuning gate: a broken rope reads 0.3+ (zigzag) or 0.65 (fallen to the mat).
4. **Probe committed** (`tools/harness/rope_fix_probe.cjs`): the before/after instrument — boot timeline, controlled-dt stepping, contact census, drop-rebuild boundary test, live-fight sampling with screenshots.

## Verification

- **Truth harness: 14/14 PASS** (post-fix). Settle sag 0.056 m, peak speed 1.40 m/s, bow 0.207 m (was 0.214), rebound ok, impact peak 1.90 m/s, spring-back 0.007/0.012 m, lean bow 0.279 m (unchanged), hostile dt=0.05 maxAdjY 0.049 / sag 0.051, hostile dt=0.09 maxAdjY 0.050 / sag 0.050.
- **Probe, fixed code** (run 1: `/tmp/rope_fix_probe/fixed-run1/`; run 2 regenerated after a `/tmp` wipe, evidence durably at `~/workspace/rope_fix_evidence/fixed-run2/` with the JSON + fight screenshots): P0 builds at menu the same second Rapier lands (run 1: 40.4 s; run 2: 14.7 s), 12 ropes / 108 bodies, builds:1. P1 all four dts settle — dt=1/60 adjY ≤ 0.069, dt=0.03 ≤ 0.095 transient (settles to 0.060), dt=0.05 ≤ 0.069, dt=0.09 ≤ 0.095 transient (final 0.072), smooth sag in every case (node dumps). P1e census still 0 contacts. P2 live fight at the hostile 0.044 dt: run 1 adjY 0.052 (+5 s), 0.087 (+10 s), 0.042 (+15 s), 0.048 (+20 s); run 2 adjY 0.006, 0.087, 0.032, 0.049; worst displacement 0.176 is a bowed rope with intact links (adjDev ≤ 0.022), the designed lean behaviour. The fight started with NO world and NO ropes (phase 1f had dropped them) and rebuilt straight within 5 s.
- **Eyes on frames:** viewed `fight-10s.png` and `fight-20s.png` from fixed-run1 and `fight-20s.png` from fixed-run2 — three clean level ropes per side, running straight between the posts, no zigzag, no web, no dip to the mat. A fighter is mid-air in the 20 s frames and the ropes hold their shape. Complete contrast to the base-run1 frames (tangled zigzag web, segments crisscrossing, dipping to the mat).
- **frontend_verify:** run 1 — **41/41 PASS** (baseline was 40/41 with the rope-build FAIL), ropes `built:true, rapierLive:true, ropes:12, bodies:108` at menu, zero page errors. Run 2 — **40/41**, ropes PASS again (12/108), the single failure being `iframe: HUD sample names the right fighters — null`, a harness timing race, not a ropes failure and not a regression (see below). Run 3 — **40/41**, same single HUD failure, ropes PASS again (12/108), zero page errors. Ropes check: 3/3 PASS.
- **Syntax sweep:** 222 inline blocks in `BANNON_v150.html` + 214 in `BANNON_v150.src.html`, **0 failures** (coordinator's `check_inline_scripts.py`).
- **gitleaks:** full-tree scan finds 89 hits, all pre-existing in the base — the two engine files have 26 hits each, identical sets in base vs fixed (verified by diffing gitleaks JSON reports; zero new hits), and the harness files + handoff are clean. My diff introduces no leaks. **Zero deletions** vs base (verified with `git diff --no-renames --diff-filter=D`).

## Findings beyond the fix (not changed, documented for the coordinator)

- **Rapier timestep mismatch (engine-wide).** `world.timestep` defaults to 1/60 and the game never sets it (no `timestep` assignment in either engine file), while `BPHYS.step`'s accumulator counts each `w.step()` as 1/120 — so the world advances **2× the rate BPHYS's bookkeeping assumes**. Proof: one `world.step()` from rest delivers dv = −0.498 m/s (expected −0.250 for a 1/120 step at −30 gravity); a free-falling body drops 60 m over 120 steps (2 s of fall), not 15 m (1 s). Pre-existing, engine-wide, and all physics tuning (ragdolls, knockdowns, the ropes lane's harness) was validated under it. Changing `world.timestep` to 1/120 would halve the speed of ALL physics — out of scope for this lane and high-risk. It is also why the settled sag reads ~0.054 m instead of the nominal g/k = 0.025 m: the spring impulse is computed at 1/120 while each step integrates 1/60. Do NOT "correct" the spring dt to 1/60 without re-validating the bow/lean/rebound tuning — that would double the spring strength. Documented in the brick comment, the harness header, and the probe header.
- **Settled sag is ~0.054 m, not 0.020 m.** A 10 s convergence comparison shows the OLD and NEW stepping schemes converge to the SAME ~0.054 m equilibrium (old creeps monotonically over ~8 s; new overshoots to 0.071 at ~3 s then oscillates around ~0.05, decaying slowly). The ropes lane's "0.020 m" was a 2 s mid-creep measurement. The fix preserves settled behaviour exactly; sag magnitude is pre-existing tuning, deliberately NOT re-tuned. The frontend's settled bar (~0.01–0.05 m) was calibrated on the old 2 s measurement; settled maxAdjY ≈ 0.052 m sits at its top edge — the decisive evidence is eyes on frames plus the 10–20× margin vs the zigzag range (0.3–0.9 m).
- **"Sim seconds" in the probe/harness are BPHYS-counted.** Each counted substep is really 1/60 s of world time, so the labels are 2× the BPHYS count. Conclusions are unaffected (the dt comparison is what isolates the defect).

## Open items / boundaries

- **Hosting lane live play test** — still to run after merge (per the task).
- **P1f boundary:** a world destroyed by hand AFTER a successful build does not rebuild at menu (the boot retry is bounded by design — it stops once built, per the task's "bounded retry, not an open-ended poll"). No engine path destroys the world post-boot, and the ropes DO rebuild on the next fight (phase 2 proves it). The probe documents this as a boundary test, not a gate.
- **Timestep mismatch** — a physics-lane/coordinator decision: leave as-is (everything is tuned under it) vs set `world.timestep = 1/120` engine-wide with full re-validation of all physics feel.
- **frontend_verify HUD-sample race (frontend lane's harness, not touched here).** In runs 2 and 3 the check `iframe: HUD sample names the right fighters` failed with `hudSample: null`. The harness waits for ANY `BANNON_HUD` message, then immediately snapshots the last *live* sample — if the next 1 s heartbeat hasn't posted a live sample yet, the snapshot is null. In both runs the match WAS live (gameState=fight, MATCH_SETUP PANTERA vs BANNON, moveset applied — all passed) and HUD messages were arriving, so this is a snapshot-vs-heartbeat race, not a product failure. A focused timing probe (`~/workspace/iframe_timing.cjs`, 4 iterations, scratch — not committed) confirms it is a coin flip by construction: the first heartbeat and the fight transition land within seconds of each other (firstHud 35–52 s, fight 36–55 s after navigation in the sandbox), and the simulated harness verdict was FAIL/PASS/FAIL/FAIL. Decisively, the verdict varied while the ropes were NOT built in any iteration (the probe loads Rapier from esm.sh, which hadn't landed yet) — so the flakiness is independent of the ropes and of this change; the hypothesis that the ropes' physics cost tightens the window is refuted. The ropes diff cannot affect it (it touches only the ropes brick; run 1 passed this check on the same code). Suggested fix for the harness owner: wait for a *live* sample instead of any message. Left untouched — the frontend lane owns that harness.
- **Transient overshoot:** after a fresh build the sag overshoots to ~0.07–0.09 m in the first ~3 s (slow, under-damped) before settling to ~0.054 m. Smooth sag, not zigzag — visible only as a slightly deeper sag for a couple of seconds. Pre-existing tuning (weak damping 0.25), not a defect of the fix.

## Files changed

- `BANNON_v150.html` — ropes brick fix (mirrored)
- `BANNON_v150.src.html` — ropes brick fix (mirrored)
- `tools/harness/rope_rapier_truth.cjs` — 14 checks, per-substep stepping, hostile-dt phase, calibrated thresholds
- `tools/harness/rope_fix_probe.cjs` — new, the before/after instrument
- `docs/handoff/web-upgrade-ropes-fix.md` — this doc
