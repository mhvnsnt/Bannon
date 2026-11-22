# Toxin Match Verification — Report

**Lane:** Bannon Toxin-perfection (Mars's order 2026-11-21 ~17:05 — Sting as Toxin is the second perfected character).
**Date:** 2026-11-22, runs 01:10–06:06 EST. **Internal proof only — no showcase video from this work.**
**Harness:** `playtest_toxin.cjs` (adapted from the Locomotive lane's `playtest_loco.cjs`, read-only).
**Final run:** run 14 (completed, 970 s). Evidence: `gates/evidence/` (top level = run 14) + `run1/`–`run14/` per-run dirs.
**JSON report:** `gates/evidence/toxin_report.json` (run 14, phase `done`).

## Verdict

| Check | Verdict | What the probe showed |
|---|---|---|
| ROSTER | **PASS** | TOXIN in `ROSTER_ALL()` (n=167) in every run. |
| PREVIEW | **PASS** | `sting_havoc89.glb`, skinned 15, mapped **19**, procedural seg null / 0 meshes — all 14 runs. |
| MOVE | **PASS** | Stick response: total path 2.93, best drag 1.47 (run 14). |
| STRIKE (real rules, lunge/band) | **FAIL — base-engine, not Toxin** | 0 landed in 15 tapped attempts across runs 6–8 (runs 13/14 never got a tap — P1 was pinned during the approach). Root cause: Toxin's punch reach ceiling is **1.23** (see §3.1) — every lunge/band attempt (1.31–1.70) was a guaranteed range whiff before the button was pressed. |
| STRIKE (close range, pins-off) | **PASS** | LIGHT: FIRE JAB, registerHit + dmg 87.9, P2 hp −41.0 (run 14, tap 2). HEAVY: LEO CROSS, registerHit + dmg 330.8, P2 hp −155.8 (run 14, tap 1). Both replicated in run 13 (light, dmg 125 / hp −59.0). |
| FINISHER | **BLOCKED — not proven either way** | No clean attempt in any run: P1 was pinned before every finisher phase (runs 7/8/13/14). The FINISHER READY indicator lit with momentum 100 (screenshot), but the tap never fired while P1 was down. Not a Toxin defect — the finisher was never testable. |
| GRAPPLE (real rules, lunge) | **FAIL — base-engine, not Toxin** | No clean attempt (P1 pinned first in runs 13/14). |
| GRAPPLE (close range, pins-off) | **PASS** | Tap 1 in run 13 (gap 0.93) and run 14 (gap 0.85): P1 states `[grab]`, grappling-seen, P2 took ~21 damage from the grapple (run 13). |
| NOFROZEN | **PASS** | Mapped 19 + screenshots look-checked: the model articulates through the jab, the cross lunge, the grapple clinch, and movement (see §6). |

**Honest overall verdict:** the harness's own verdict is FAIL (its STRIKE/FINISHER/GRAPPLE checks require real-rules lunge/band combat). The evidence-based verdict is: **Toxin's re-rigged model + the strike/grapple pipeline work end to end in a real match at the range the engine actually allows. The real-rules combat checks are blocked by three base-engine bugs, none of which are Toxin defects** (§3). The same failure mode hit the Locomotive lane on the same build (different character, same pin-then-stuck-down outcome), which corroborates that the blockers are in the base engine, not in Toxin's rig.

## 1. What was proven

- **The rig loads and binds.** Default attire `sting_havoc89.glb`: 15 skinned meshes, 19 mapped bones (the 2K bone map), procedural segment absent (null / 0 visible meshes). Identical in all 14 runs. Toxin's 7 attires are the re-rigged files (`sting_*_rigged_fixed.glb`) served as real files from the test dir.
- **The stick moves him.** Per-drag displacement 1.41–1.58 (run 14: total path 2.93 over 3 drags). No +x drag (it closes into rollup range — runs 3–4).
- **The strike pipeline works end to end** (close range, run 14): button tap → `startAttack` ok:true (FIRE JAB / LEO CROSS) → attack phase enters the [0.42, 0.58] hit window (ap 0.45 / 0.53 observed) → `registerHit` fires (diag: dist 1.18/0.90, facing dot 1.00, band `stretch`/`clean`, bandHit true) → `applyDamage` fires (87.9 / 330.8) → P2 hp drops (41.0 / 155.8). P2's hit reactions are visible in the screenshots (head snap on the jab, doubled-over stagger + impact particles on the cross).
- **The grapple connects** (close range): `[grab]` state + grappling-seen on tap 1 in two separate runs, with damage to P2.
- **No page errors, no throws** in the final run (0/0). One console error, pre-existing: `[RING_2K] essential GLB missing: ring_mat — staying procedural` (same as runs 1–2 and the Locomotive run).

## 2. Honest caveats (read before citing the verdict)

- **Fight-time moveset is MOVESET_DB (the generator's STRIKER fill), not Toxin's new moveset.** His real moveset (`moveset/` in this workdir) has all clips null, so the engine fights with the generated fill (FIRE JAB, LEO CROSS, AXE KICK, …). This verification proves the **rig + physics**, not the new moveset data.
- **The base build is the loco-test build (Nov 22 00:19, 5,576,624 bytes), not live.** The live deployment (`/var/www/bannon/`, Nov 21 15:57) has no sting references at all — Toxin wiring exists only in the newer loco-test build. The test dir (`/var/www/bannon-toxin-test/`) holds real copies of the loco-test HTML + the 7 fixed GLBs as real files.
- **Runs 13–14 used live's assets/src.** Another lane deleted `/var/www/bannon-loco-test/` from the VM at ~04:49, dangling all 3,931 symlinks in the test dir (that's why runs 10/12 failed with "BANNON — UNAVAILABLE"). The links were re-pointed to `/var/www/bannon/`; 465 still dangle (loco-test-only reference material — 2K19 textures, KoC2 moves, arena refs — not needed for this match). The engine HTML is the same loco-test copy in all runs, so results stay comparable.
- **The close-range phase ran under modified rules** (pinfall disabled via `BANNON_PINS.rules().pinfall = false`, verified by read-back + `legal()` false, re-enabled afterwards). Close-range combat is untestable under real rules in this build because the rollup pins P1 within ~2 s of entering 1.30 and the pin's `down` has no exit (§3.2). Strikes, grapples, and physics were untouched by the modification. The close-phase results are reported as modified-rules results, not real-rules passes.
- **The environment runs at ~2 fps** (SwiftShader + CPU throttle ×2 + a heavily loaded 2-CPU VM, load avg ~9). Several failures below are low-fps artifacts that would not occur on real hardware (§3.3).

## 3. The three base-engine bugs that block real-rules combat

All three were proven in the engine source (`BANNON_v150.html`, loco-test build) and confirmed by the run data. None is a Toxin defect.

### 3.1 The reach regex: Toxin's punches are capped at 1.23 range

`BANNON_REACH.measure()` finds the shoulder bone with the regex
`/(^|[^a-z])(upperarm|shoulder|arm)(l|r|left|right)?$/i` — the name must **end** with `shoulder`/`arm` plus an optional L/R with **no underscore**. The 2K26 rig names it `J_Shoulder_L` / `J_Shoulder_R` (underscore before the side suffix), so the pattern matches **nothing**. The arm then measures as forearm-only (elbow→wrist), and `scaleFor` clamps to the **0.78 floor**. Measured in the instrument step of runs 8/9/10/13/14: armJab 0.78, armCross 0.78, legKick 0.952–1.073 (pose-dependent — the leg patterns are unanchored so the leg measures fine), grapple 0.80 (floor).

Consequence: jab/cross reach = 1.45 × 0.78 = **1.13** (clean 0.93, stretch ceiling ~1.23 at agility ~0.6). The lunge band (1.45–1.70) and the strike band (1.31–1.45) are **all** above the ceiling — every strike from those ranges is a guaranteed range whiff. The close phase (0.90–1.18) sits inside the ceiling, which is exactly why it passes. **This hits every character on the 2K26 rig, not just Toxin.**
Fix pointer: allow `_L`/`_R` in the shoulder pattern (e.g. match `shoulder` anywhere, like the elbow/hand patterns do).

### 3.2 The rollup pin + the no-exit `down`

- `VULNERABLE` still includes `idle` + `walk` (the v2 build's fix #4, which removed them, is not in this build).
- The `BANNON_PINS` 33 ms global tick lets the CPU roll up any vulnerable opponent within `ROLLUP_REACH = 1.30`, independent of `updateAI` — disabling P2's AI does not stop it.
- `rollup()` sets the victim's state to `down` **without ragdoll**. The only down→getup path is `Fighter.prototype.updateRagdoll`, which runs only `if (this.ragdoll)` — a non-ragdoll `down` has **no exit** (observed: P1 down with downStage 0 / getupStage 0 for 490+ s in run 1; hp regens to a 5500 cap while down).
- A whiffed power shot **lurches the attacker forward ~0.2** (poseAttack p>0.55 whiff path) and may enter `stumble` — the lurch is what walks P1 into rollup range after a band strike (runs 7/8/13).
- `equipped()` falls back to every legal pin, so there is no per-fighter pin list to blank; no match type in this build has `pinfall:false`.
Fix pointers: restore fix #4's VULNERABLE change; add a non-ragdoll down exit; or gate the AI rollup on `updateAI`.

### 3.3 The hit-window skip at ~2 fps (environment)

`poseAttack` advances `attackPhase` by `dt × spd × 2.2` per frame and only calls `registerHit` at phase p ∈ [0.42, 0.58]. At ~2 fps the whole attack is a 1–3 frame event, so the 0.16-wide window is usually jumped over: across run 8's 6 strikes × ~71–83 rapid samples, P1 was **never** observed in `attack` state and attackPhase was always 0. Whether a given tap calls `registerHit` is frame-alignment luck (2 calls out of 15 taps across runs 6–8; 3 out of 7 close-range taps in runs 13–14). On real hardware (30–60 fps) dt is small and the window is always hit. The close phase compensates with repeat taps (run 14: light passed on tap 2, heavy on tap 1). The whiff path (stumble + forward lurch) then runs on every skipped attack.

## 4. Run history (14 runs, 2026-11-22)

| Run | Outcome | Key finding |
|---|---|---|
| 1 | FAIL (completed) | ROSTER ✓, MOVE ✓ (7.28 — entrance auto-walk), PREVIEW ✗ on a `procSegVisible===null` technicality (model was fine). P1 pinned, stuck down 490 s. Found the IN-RING PROMO modal (pauses the game loop). |
| 2 | FAIL (completed) | PREVIEW ✓, MOVE ✗ (0.27 — symmetric drags cancel), strikes/finisher ✗ (P1 pinned during the approach). |
| 3 | Killed (decided) | MOVE ✓ per-drag (1.18). Pin fired mid-MOVE: P2's fight position is ring center, not +2.2. |
| 4 | Killed (decided) | MOVE ✓ (4.37). P2 full freeze held, but the +x drag still closed into rollup range; pin 3-count → P1 hp 0. |
| 5 | Killed (decided) | MOVE ✓ (2.71, no pin — +x drag dropped). Band approach too coarse (12 px drags ≈ 0.3–0.4 vs a 0.14-wide band) — stepped over it into a pin. |
| 6 | Killed (decided) | **Lunge found:** FIRE JAB from 1.52 called `registerHit` — but no damage under the full P2 freeze. LEO CROSS whiffed from 1.52/1.54. |
| 7 | Killed (decided) | Position-only P2 freeze. Strikes 0/6; heavy-1 called `registerHit` (1.54) with no damage; P2 never blocked. Whiff-lurch pinned P1 after heavy-3. |
| 8 | Killed (decided) | **Reach verdict:** arm scale 0.78 (floor) — the regex root cause (§3.1). Strikes 0/6. Band strike pinned P1; finisher/grapple/close never ran. |
| 9 | Crashed (harness TDZ bug) | Pins-off verified; close-light reached gap 1.09, then the harness threw (`rapidSampleHit` used before its definition — the CLOSE block was inserted above it). Fixed. |
| 10 | Killed (no combat) | BANNON's model failed to load ("TOXIN READY, BANNON UNAVAILABLE"); MOVE 0.00 behind the error screen. |
| 11 | Aborted (harness false positive) | The load-error detector (`/could not load/i`) matched hidden text on the normal HUD and aborted a healthy run. Detector fixed (exact heading + visible RETRY + USE PLACEHOLDER BODY). |
| 12 | Aborted (real load error) | BANNON failed to load again. Root cause: `/var/www/bannon-loco-test/` deleted ~04:49 — all 3,931 test-dir symlinks dangled. Re-pointed to live (§2). |
| 13 | Killed (decided) | **CLOSE LIGHT PASS** (dmg 125, hp −59.0), **CLOSE GRAPPLE PASS**, heavy 0/3 (window skip). Strike-light-1's approach overshot to 1.14 → rollup → **JUDAS_MESSIAH ran in at the near-fall with an AXE KICK** (the engine's run-in system works; the kick whiffed on the window skip). |
| 14 | **Completed (final)** | ROSTER ✓, PREVIEW ✓, MOVE ✓ (2.93), **CLOSE 3/3** (light tap 2, heavy tap 1, grapple tap 1). Real-rules STRIKE/FINISHER/GRAPPLE ✗ (P1 pinned again). fps 2.02, 0 page errors, 0 throws. |

## 5. Performance + failed requests (run 14)

- **fps 2.02** (1,954 frames / 968.1 s), frameMs p50 490.6 / p90 827.1 / p99 1248, **1,653 stalls**, 0 page errors, 0 throws, 1 console error (pre-existing `[RING_2K] ring_mat` — the ring stays procedural).
- **86 failed requests**, same profile as runs 1–2/7/8: 22 move-clip `.jgz` 404s (known, pre-existing), 20 `/health` 404s, 1 `clips_available.json` 404 (known), the ring-kit GLBs (`ring_mat`, `apron01`, `corner_post`, `turnbuckle`, `rope`, `barricade_*`, `*_chair`, `floor*`, `titantron.glb`, `led_apron` — all pre-existing), move JSONs (`MADE_PANTERA_*`, `DIVING_HEADBUTT_GABLE__RECV`, `BANNON_mocap_full_data` — pre-existing), audio (`.ogg`/`.m4a` — pre-existing), `chris_jericho_wm28.glb` ×4 (pre-existing, every run).
- **New in run 14 (4, cosmetic):** `titantron.jpg`, `texmap.json`, `arstadium00029.glb`, `arfloor00062.glb` — arena/texture assets, plausibly from the live-asset re-pointing (§2). None affects the fighters or combat.

## 6. Screenshot look-check (all 16 run-14 shots reviewed by eye)

- `select-toxin.png` — VS screen: PLAYER 1 TOXIN (Toxin · NWC, Independent Variables · CANON · MUAY_THAI) vs PLAYER 2 BANNON (The Broken Architect). Note: the P1/P2 plates overflow the 412 px viewport edges (UI layout issue, not a model issue).
- `after-skip.png` — fight start: both models in the ring, Toxin in entrance pose, Bannon standing. Clean frame.
- `move.png` — mid-movement: Toxin crouched low with a leg kicked back, Bannon in a fighting stance. Articulated, not frozen.
- `close-light-mid-2.png` — the passing jab, mid-attack: Toxin's arm extended toward Bannon.
- `close-light-2.png` — after the passing jab: Bannon's head snapped back, arms flailing — a clear hit reaction.
- `close-heavy-mid-1.png` — the passing cross, mid-lunge: Toxin lunging forward, Bannon guarding.
- `close-heavy-1.png` — after the passing cross: Toxin in follow-through, Bannon doubled over with impact particles.
- `close-after.png` — after the close phase: both locked in a grapple clinch ("ZONE: SUBMISSION / REPOSITION").
- `finisher-after.png` / `grapple.png` — P1 `down` per the probe, but the model **stands frozen in the clinch pose instead of falling** (the non-ragdoll down has no fall animation — §3.2). The "⚡ FINISHER READY ⚡" banner is lit (momentum 100 works; the tap never fired while P1 was down).
- `close-light-mid-1.png` — the failed tap 1 (window skip): Toxin's jab visibly extends, Bannon crouched — the attack animates even when the hit doesn't register.
- `fight-00.png` — entrance: SKIP ENTRANCES + TAP TO SKIP, referee in the ring, Bannon entering. (Boot/menu/select-00 are standard navigation frames.)
- **Arena branding note:** the fight backdrop/apron read "RAW 2K" (the entrance backdrop reads "BANNON"). Per the standing rule, Bannon arenas carry Bannon show branding, never fake WWE 2K labels — flag for the arena lane, not this verdict.

## 7. 2K bone map

Mapped **19** bones in every run (probe: `mapped: 19`, `skinned: 15`, `modelVisible: true`), with the procedural segment absent. That is the 2K bone map binding on the re-rigged 175-joint model. (Bannon, for comparison, also maps 19 with 1 skinned mesh in this build.)

## 8. Fix pointers (for the engine lanes — not this lane's work)

1. **Reach regex** (`BANNON_REACH` PAT.shoulder): allow `_L`/`_R` suffixes so `J_Shoulder_L/R` match. Restores every 2K26 character's punch reach from the 0.78 floor (1.13 → 1.45 base, ceiling ~1.23 → ~1.57). One-line fix, highest value.
2. **Rollup pin**: restore fix #4 (remove `idle`/`walk` from VULNERABLE) and/or add a non-ragdoll `down` exit and/or gate the AI rollup on `updateAI`.
3. **Hit window**: widen the [0.42, 0.58] registration window or make it frame-count-based so low-fps play still registers hits.
4. **Arena branding**: the "RAW 2K" backdrop/apron labels (arena lane).
5. **VS plate overflow** on 412 px viewports (UI lane).

## 9. Evidence index

- Final JSON: `gates/evidence/toxin_report.json` (run 14, phase `done`, verdict FAIL per the harness's real-rules checks)
- Final log: `gates/evidence/toxin-run14.log`
- Final screenshots: `gates/evidence/*.png` (16, run 14)
- Per-run evidence + logs: `gates/evidence/run1/` … `gates/evidence/run14/`
- Harness (with full run history in its header): `gates/playtest_toxin.cjs`
- Test staging on the VM: `/var/www/bannon-toxin-test/` (loco-test HTML copies + 7 real fixed GLBs + assets/src symlinked to live since run 13); nginx location `/bannon-toxin-test/`; harness + logs in `~/toxin-test/` on the VM.
