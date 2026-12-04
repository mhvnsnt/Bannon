# HANDOFF — Bannon 2K Ropes lane (muse/web-upgrade-2kropes)

**Mars's ask (2026-11-20):** the ropes don't have good enough physics — get rope
physics from WWE 2K.

**Branch:** `muse/web-upgrade-2kropes` (off `muse/web-upgrade` @ 2bf2c80e) in
mhvnsnt/Bannon. **Pushed, no PR** (coordinator integrates). Head commit:
**c5fd9960** — "2K ropes: BANNON_ROPES_2K brick — 17-node smooth ropes,
traveling waves, 2K rebound" (5 files, +1866 lines, 0 deletions).

## What landed

One new brick, `BANNON_ROPES_2K`, appended to **both** `BANNON_v150.html` and
`BANNON_v150.src.html` (byte-identical, +479 lines each, 0 deletions —
append-only; no existing engine code edited). Plus two harness tools.

1. **Smooth ropes:** each rope is now **17 physics nodes** (was 9), rendered as
   a **Catmull-Rom curve** subdivided into **32 sub-segments/rope** in a second
   InstancedMesh (384 instances, still 1 draw call) sharing the old IM's
   material. The old IM is hidden while 2K ropes are on and keeps receiving
   matrices from the stock update, so nothing else in the engine notices.
2. **Traveling waves:** a real 1D wave equation per rope (c = 12 m/s, pinned
   ends so waves reflect off the turnbuckles, substepped for CFL stability),
   driven by (a) `ropeHit` (kinematic fighters) and (b) Rapier node
   velocity-spike detection (ragdoll bodies — threshold 0.8 m/s, above the
   0.36 m/s max poke, so no double-injection). Every hit also injects a
   downward **dip** (the springboard dip). Per-rope 120 ms cooldown + 0.22 m
   hard clamp.
3. **Two-way coupling — verified, not assumed:** the visual chain ALREADY
   followed the Rapier bodies (`syncVisual` slaves verlet nodes to Rapier
   translations) and ragdoll bodies ALREADY collided with rope nodes directly
   in Rapier. What's new: (a) Rapier-body impacts now inject visible ripples,
   so a thrown body visibly ripples the rendered rope; (b) the Irish-whip
   rebound now reads the rope state — a rope already bowed out absorbs energy
   and returns less (`ROPE_REB × (1 − 0.25 × bowFrac)`), a taut rope returns
   full speed. The physics-panel slider still works (external writes are
   adopted as the new base).
4. **Rebound feel:** `ROPE_REB` 0.55 → **0.78** base, hammer-throw multiplier
   1.7 → **1.25** (max return 0.78 × 1.25 = 0.975 — never more than the
   incoming speed). Verlet fallback damp 0.9 → 0.97 (the bow oscillates
   instead of dying in 0.2 s). The springboard rest-line cap
   (`ROPE_MAX_DISP` 0.34) is **untouched** — the old oscillator that owns it
   is not modified. `RP.K` (tension/link springs) is **untouched** — the
   validated bow/rebound tuning is preserved; the wave layer is additive.
5. **Kill switch:** `window.BANNON_ROPES_2K.enabled=false` (or
   `.setEnabled(false)`, or the "2K ROPES" physics-panel button) restores
   9-node chains + 9-body Rapier chains + the old IM + stock `ROPE_REB` /
   `HAMMER_THROW_MULT` / verlet damp, on the next live frame.

## Files changed

- `BANNON_v150.html` — brick appended (+479 lines, 0 deletions)
- `BANNON_v150.src.html` — identical brick appended (+479 lines, 0 deletions)
- `tools/harness/rope_2k_truth.cjs` — NEW: Node probe (wave travel + 17-node
  Rapier stability + 60 s simulated match + smoothness + kill-switch + rebound)
- `tools/harness/rope_2k_capture.cjs` — NEW: before/after fight captures in
  Bannon (blocked by the pre-existing freeze; kept for the playability lane)
- `tools/harness/rope_2k_menu_capture.cjs` — NEW: before/after menu captures
  (select screen, manual sim drive, canvas-readback shots)

## Verification evidence

### Node harness — `tools/harness/rope_2k_truth.cjs`: ALL PASS (33/33)

Full log: `evidence/rope_2k_truth.log`. The harness extracts the SHIPPED brick
code verbatim (wave functions, Catmull-Rom sampler, chain upgrade/restore, K
constants, Rapier spring law) and runs it against a real Rapier world.

- **Wave travel:** packet injected at node 4, peak **0.137 m**. Far half of the
  rope reads **0.0029 m @ 0.1 s** (still quiet — it travels, doesn't teleport)
  → **0.130 m @ 0.3 s** (arrived). Reflected wave back in the near half
  **0.094 m @ 1.2 s**. Energy halves in 1.5 s (ratio 0.50). Vertical dip
  **−0.053 m**.
- **Smoothness:** gentle bow — CR max kink **0.80°** vs 9-node chords
  **2.57°** (3.2× smoother); sharp ripple packet — CR **4.47°** vs chords
  **10.45°** (2.3× smoother). CR passes through the nodes (err 2e-15).
- **17-node Rapier:** 12 ropes × 17 nodes = **204 bodies** (180 dynamic + 24
  anchors). Settle sag **0.056 m**. Thrown body bows **0.173 m** and rebounds
  (vx turns negative). Lean bow **0.249 m**, springs back to **0.010 m**.
  Hostile frame dts 0.05/0.09: maxAdjY **0.050 m**, sag **0.050 m**.
- **60 s simulated match** (pokes every ~0.5 s + a 3.8 m/s body thrown at the
  ropes every 10 s + mixed hostile dts): worst maxAdjY **0.058 m** (tangle
  reads 0.3+), worst node escape **0.112 m** (the #159 line is 2 m), worst
  node speed **1.59 m/s** (the #159 net line is 8 m/s). **No tangle — the old
  dt-instability failure mode does not return.** (Caught and fixed during
  development: the first match phase launched the thrown bodies the wrong
  way, toward ring center; the fixed phase actually hits the ropes.)
- **Kill-switch round trip:** 9→17→9 restores segBase/segCount/segRest and the
  rest positions exactly.
- **Rebound arithmetic:** 0.78 × 1.25 = **0.975** ≤ 1.0; fully-bowed return
  **0.585**.

### Live capture — in Bannon itself

**Fight capture BLOCKED by a pre-existing game freeze (not this brick).**
Two attempts at `tools/harness/rope_2k_capture.cjs` (boot + PANTERA vs BANNON
fight) both died the same way: the game froze for ~10 min right after the
fight started (a `page.evaluate` took 10 min to return), CDP screenshots
timed out 3x (90 s each — frozen renderer), then the browser died. This is
the playability crisis Mars reported 2026-11-20 ~08:50 (game froze when he
tried to fight, on the deployed game WITHOUT this brick) — a pre-existing
bug on current `muse/web-upgrade` head, owned by the playability lane. The
freeze is not caused by this brick: the brick's wrapper does O(12 ropes)
work per frame with no unbounded loops, and the freeze predates the brick.
Evidence the brick itself loads and works live, from the failed run's
progress log (`evidence/rope_2k_progress.log`): after the freeze,
`BANNON_ROPES_2K.setEnabled(false)` returned a real status (`nodes=9,
ropes=12, rapierBodies=0, oldImVisible=true`). (The transient `NO_2K_BRICK`
on the first status read was a mid-reload evaluate after a renderer
crash/restart during the freeze.) Also noted: Rapier chains never built in
that run (`rapierBodies=0`) — the freeze prevented the world/menu-tick from
completing, so the ropes were on the Verlet path.

**Menu capture (no fight, no freeze):** `tools/harness/rope_2k_menu_capture.cjs`
drives the exact wrapped `BANNON_ROPES.update` manually from the select
screen (which shows the 3D ring). Three runs:

- **v1 (head-on, FOV 22):** 4 shots in `evidence/v1/` (`menu_before_bow`,
  `menu_after_rest`, `menu_after_wave`, `menu_after_bow`). The ropes render
  correctly live (17 nodes, 204 Rapier bodies, old IM hidden, my IM visible;
  kill-switch round trip live: off → 9 nodes / 108 bodies / old IM on, on →
  17 nodes / 204 bodies / old IM off; wave peak 0.091 m at the impact node).
  BUT the look-check failed: the bow/wave displace along Z, which is
  invisible from the head-on broadcast view — all four shots show straight
  ropes. The bow was also tiny (0.003 m — Rapier hadn't built yet when the
  pokes ran).
- **v2 (3/4 FREECAM angle, sustained lean):** zero shots — every CDP
  screenshot timed out 3×90 s under VM load 30–45 (the compositor/SwiftShader
  path starves; v1's shots worked at load ~10). BUT the live measurements
  all landed: before-bow **0.316 m** under a sustained lean (20 pokes);
  2K on → 17 nodes / 204 bodies; **live wave trace, 10 samples, peak
  0.133 m, argmax path 3>3>4>6>7>8>10>11>12>13** — the ripple travels down
  the rope in the live game, from the impact node toward the turnbuckle
  (`evidence/wave_trace_menu_v2.json`). The v2 run was cut short by a
  runtime restart (after the wave phase); the process was dead on recovery,
  no shots were lost that had succeeded (none had).
- **v3 (canvas-readback shots, same 3/4 angle): COMPLETED, exit 0.**
  All three shots landed via the double-rAF canvas route (no CDP timeouts).
  `bricks ready: true`; 2K live from the start. Before-bow **0.492 m**
  (15-poke single-evaluate lean); 2K on → 17 nodes / 204 bodies; wave
  trace reproduced v2 EXACTLY (10 samples, peak 0.133 m, argmax
  3>3>4>6>7>8>10>11>12>13); after-bow **0.383 m**; kill-switch round trip
  live (off → 9 nodes / 108 bodies / old IM on; on → 17 nodes / 204 bodies
  / old IM off, reb 0.78). Shots in `evidence/`:
  `menu_before_bow.png`, `menu_after_wave.png`, `menu_after_bow.png`
  (plus `crop_*.png` close-ups of the rope band). **Look-check (eyes on,
  2026-11-20): PASSES.** The front ropes run diagonally across the 3/4
  frame, and the difference reads: before_bow shows the 9-node rope as
  straight segments meeting at a sharp angular kink; after_bow shows the
  same rope as a smooth continuous arc under load; after_wave shows the
  smooth rope mid-ripple (0.128 m peak at node 8, gameT 0.29 s — subtle
  at this scale, the trace is the hard travel proof). Against the 2K25
  reference (smooth, taut, continuous curves): the after shots match the
  shape. Pixel diffs confirm the renders move: before-vs-after-bow
  68,636 px changed, concentrated on the rope bands; before-vs-wave
  152,616 px changed. The first v3 attempt (v3a) was cut short by a
  runtime restart 12 min in, but proved the 600 s brick wait works and
  that `window.renderer` is UNDEFINED in the game (the line-37431 brick
  is a probe that no-ops) — the shot must not depend on it. A second
  attempt (v3b) died when the browser closed mid-run (load 23); the
  successful v3c ran at load ~3.

- `evidence/2k25-reference-ropes.jpg` — real WWE 2K25 reference (ropes are
  smooth, taut, continuous curves with slight sag — the bar)

## Honest gaps

- **No live FIGHT capture.** The fight capture is blocked by the pre-existing
  game freeze (see above). The menu capture proves the render + wave + bow in
  Bannon itself, but the rebound measurement (fighter vx before/after, the
  0.78 live check) could not be taken in a live fight — it stands on the
  harness arithmetic (0.78 × 1.25 = 0.975) plus the code path (coupleRopes
  reads `window.ROPE_REB` per call). Re-take it once the playability lane
  unfreezes the fight, with `tools/harness/rope_2k_capture.cjs`.
- **Live-fight Rapier build still unconfirmed.** The Rapier path IS confirmed
  live at menu (204 bodies, world built by manual steps, in both v1 and v2
  menu runs — the earlier "not yet confirmed" gap is closed for menu). What
  remains unconfirmed is whether the Rapier chains build in a live FIGHT,
  because the fight freeze blocks that run. In the frozen fight run the
  chains never built (`rapierBodies=0`); the ropes ran on the Verlet path
  (which the brick also upgrades).
- **Springboard dip is visual, not physical.** The dip-and-launch feel comes
  from the injected vertical wave (the rendered rope dips on impact) plus the
  rebound retune; the scripted springboard launch itself (vault anim, reads
  the old oscillator's `r.d`) is untouched, by design (append-only + the
  `ROPE_MAX_DISP` cap must not break).
- **Verlet rest-pull not retuned.** The 0.06/frame tension pull is hardcoded
  inside `BANNON_ROPES.update` and can't change append-only; the wave layer
  carries the ripple on both paths instead, and `BANNON_ROPES.damp` (a
  settable property) was retuned 0.9 → 0.97. The measurable outcome — waves
  that travel and reflect — is verified in the harness and the live trace.

## The #159 dependency

Rope-fix PR #159 (stuck-body re-anchor + recovery net) is open, NOT merged.
The tangle is still live in the deployed game until #159 merges+deploys. This
lane does NOT duplicate #159 — no recovery net, no re-anchor here. Deployment
order: #159 first, then this brick. This brick composes with #159 (its net
iterates `RP.ropes` bodies, node-count agnostic; the 17-body chains just give
it more bodies to watch).

## Notes for the coordinator

- The brick wraps `BANNON_ROPES.update` OUTSIDE the RAPIER brick's wrap and
  wraps `window.ropeHit` outside the RAPIER brick's wrap — load order matters
  (this brick is appended at the end of the file, so it wins). If the arena or
  crowd lane also wraps either function, last-appended wins; the wraps chain,
  so they compose as long as each calls through.
- `K2._trace` (ring buffer, last 300 frames of rope 0's h-profile) and
  `BANNON_ROPES_2K.waveProfile(i)` / `.status()` / `.maxBow()` are the live
  debug hooks.
- The clone carries a local `.git/objects/info/alternates` pointing at
  `~/workspace/bannon-upgrade/.git/objects` (read-only object source — the
  sandbox proxy fetched blobs at ~2.5 MB/min; the alternate made checkout
  local-disk fast). It is local config, not committed; the pushed branch does
  not depend on it.
- **Slow document streaming (harness finding, not a brick issue):** the 4.3 MB
  `BANNON_v150.html` streams slowly under load, and `bootGame`'s loader gate
  passes while the LATE scripts (RAPIER brick, 2K brick) are still
  downloading — the bricks appeared ~5–10 min after the ring existed in both
  menu runs. Any harness that touches a late brick must wait for the brick
  (and `document.readyState==='complete'`), not just the loader. The menu
  capture waits up to 600 s for both bricks.
- **CDP screenshots time out under load:** at VM load 30–45 every CDP
  `Page.captureScreenshot` timed out (90 s × 3). The menu capture now shoots
  via canvas readback (double-rAF + `toDataURL`), which bypasses the
  compositor. The DOM UI is not in the WebGL canvas, so canvas shots are
  clean 3D (no select-screen UI). `window.renderer` is UNDEFINED in the
  game (line 37431 is a probe that no-ops; line 57054 confirms) — do not
  assume it exists.
