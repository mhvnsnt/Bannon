# Industry Pull — Lane Report

**Lane:** industry-pull · **Date:** 2026-11-19/20 · **Owner:** Mars
**Branch:** `muse/industry-pull` (PR: [#149](https://github.com/mhvnsnt/Bannon/pull/149), open, mergeable, commit `bcc203b72b`) · **Mandate (Mars, 2026-11-19 ~19:07):**
pull in the top industry-standard stuff that makes Bannon's physics, animation,
and game-feel better — physics engines, animation tools, game-feel references,
sports-game systems. Open-source = pull in directly. Closed = tear down from
public sources and rebuild.

**Status:** ALL FOUR areas covered (not just 1+2) — the survey found areas 3+4
each had exactly two real gaps, and both were small enough to fill properly.

---

## What was pulled in (with license + source URL each)

### 1. Physics engines — Jolt Physics 5.7.0 (MIT)

- **Source:** https://github.com/jrouwe/JoltPhysics — tag `v5.7.0`
  (commit `cf16769bb0ede9c45d57d06068ff0689e9702f5c`, released 2026-11-14).
- **License:** MIT. Full text ships in the submodule at `JoltPhysics/LICENSE`.
- **Delivery:** git submodule at `native/third_party/JoltPhysics` (a pointer,
  not a 15 MB vendor copy). The submodule already existed on main at a July
  2026 commit (`765845d6`) — this lane bumps the pin to v5.7.0 (the version
  the verification tests were run against) and adds the v2 glue + tests.
  `.gitmodules` already had the entry; no change needed there.
- **Glue (original code):** `native/include/bannon_jolt.h` v2 — rewrites the
  repo's v1 header (spheres + point constraints, no joint limits, rolls).
  v2 has: capsule shapes sized from bone lengths; Hinge constraints
  (elbows/knees/ankles) + SwingTwist constraints (shoulders/hips/spine/neck/
  wrists) with real limits; GroupFilterTable self-collision filtering; PD
  torque drive toward the animation pose + pelvis position force (mass-scaled);
  FixedConstraint grab weld with explicit load estimate (Jolt has no built-in
  breakable constraints); contact listener recording per-body impact speeds.
  Per-part mass table sums to 75.4 kg base, scaled per wrestler weight.
- **Why Jolt:** surveyed against PhysX 5.x (BSD-3), Bullet 3.x (zlib), MuJoCo
  3.x (Apache-2.0), Rapier (MIT/Apache-2.0), ODE 0.16.x (BSD/LGPL dual),
  Chaos (UE built-in). Full matrix in `docs/INDUSTRY_PULL_SURVEY.md`.
  Jolt won on license (MIT), solver quality (speculative contacts, no jitter
  on stacked ragdolls), first-class ragdoll support, deterministic fixed-step,
  C++ (matches the native core), and the repo had already picked it — the v1
  header + CMake option existed, the library just wasn't actually pulled in.
- **Verification:** `native/tests/test_jolt.cpp` — runs against the real
  library: ragdoll drop + settle, hit + blend recovery, hinge-limit
  enforcement, weld lift + break. *(results section below)*

### 2. Animation tooling — native IK + pose algebra + procedural animation

All original code (standard public algorithms, no vendored code):

- **`native/include/bannon_ik.h`** — two-bone analytic IK (law of cosines)
  + FABRIK with pole vectors (Aristidou & Lasenby 2011, Graphical Models 73)
  + rig wrappers (`solveArm`/`solveLeg`/`plantFoot`/`solveSpine`/
  `grappleHand`). This is the solver the K1/K2/K3 move-study lanes' IK data
  was waiting for — the repo had IK targets and no native solver to consume
  them. (Web had three.js CCD only — slow on long chains, no poles.)
- **`native/include/bannon_pose.h`** — pose blend (slerp), per-joint masked
  blend (upper/lower body), additive layers (quat power), mirror, FK.
- **`native/include/bannon_proc_anim.h`** — impulse-decay flinch,
  emergent get-up torque (rebuilt from the S4 Gang Beasts teardown:
  Stand() torques upright, Unconscious = zero forces — OBSERVED, not
  inferred), struggle wobble (2 Hz fresh → 7 Hz gassed).
- **`assets/vendor/bannon_fabrik.js`** — JS mirror of the native IK for the
  Three.js web engine. Proven identical by `tools/harness/ik_parity.cjs`
  (follows the `lift_model_parity.cjs` pattern): two-bone known answer +
  FABRIK chain, both match to float precision — **PARITY**.
- **Not duplicated:** Bannon's mocap pipeline already exists
  (`docs/MOCAP_PIPELINE.md`, MediaPipe video→GLB, BVH retarget, PR #135
  motion matching) — this lane filled the RUNTIME gaps around it, not the
  pipeline.

### 3. Game-feel — real hit-stop + trauma camera shake

- **`native/include/bannon_gamefeel.h`** (original code; technique refs:
  Vlambeer "Juice it or lose it" GDC 2013; Eiserloh trauma-based screen
  shake GDC 2015):
  - **Hit-stop clock** — the repo's `HitStop` struct was a stub (fields
    exist, nothing reads them). Now a real clock: duration curve
    2–12 frames @60fps (jab 2.35, reference hit 4.1, finisher-KO 12),
    no-stack rule (longer freeze wins), slow-mo finisher-KO variant,
    fills the existing struct via a template (that header can't be
    co-included with `bannon_core.h`).
  - **Trauma shake** — the repo had NO camera shake at all (its "trauma"
    hits are medical trauma). Trauma 0..1, decay 1.2/s, amplitude =
    trauma² (a half-trauma hit shakes ¼ as hard), hash value-noise at
    7/11/13 Hz (no dependency, unsigned-int hash — no signed-overflow UB).
  - **`routeImpact()`** — one call returns hit-stop frames + trauma +
    crowd pop, tying into the existing crowd state.
- **Not duplicated:** crowd-momentum coupling, Flow scoring, crowd reaction,
  commentary engine, crowd kinetics — all already in the repo.

### 4. Sports-game systems — Nemesis rivalry + visible dynamic difficulty

- **`native/include/bannon_rivalry.h`** (original code; teardown basis:
  Monolith's Nemesis system as described in public interviews + "Building
  the Nemesis System", GDC 2015): the Nemesis pick had ZERO code in the
  repo (code search: 0 files). Now: grudge memory (wins/losses/streak/
  heat 0..1/target part/vendetta), heat law (loss +0.22 vs win +0.10,
  upset +0.18, title change ×2), decay 0.05/week, vendetta at 0.75,
  behaviour mods (aggression ≤1.25, taunt ≤1.60, risk ≤1.30), promo keys,
  rematch stakes (0/1/2).
- **`native/include/bannon_dyn_diff.h`** (original code; teardown basis: EA
  adaptive-difficulty patent US20160005270A1, public record; Mario Kart
  rubber-banding; L4D AI Director): bounded (±15% max), VISIBLE, opt-out
  dynamic difficulty from win streak + damage ratio. The anti-betrayal
  rule (Mars's core wound — "lied to, betrayed, cheated"): the UI shows
  "AI stepping up" / "AI easing off", `enabled=false` = flat AI, and it
  NEVER touches pin/kickout odds or referee decisions.
- **Not duplicated:** universe/modes, MDickie world laws, Fire Pro CPU
  logic, momentum systems, stamina/fatigue (LIFTPHYS + UE), career mode —
  all already in the repo.

---

## Wired where (not just files in a folder)

| File | Wires into |
|---|---|
| `native/include/bannon_jolt.h` (v2) | `bannon_core.h`/`bannon_rig.h` (joint enum, rest pose, FIXED_DT), `bannon_ragdoll.h` blend curve (via `blend()`), S5's `JOLT_GRAB_BREAK_FORCE_N` constant (defined locally until S5 lands), CMake `BANNON_USE_JOLT` option |
| `native/include/bannon_ik.h` | `bannon_rig.h` rest pose + joint parents; K1/K2/K3 IK targets (consumes them); `bannon_fabrik.js` parity harness |
| `native/include/bannon_pose.h` | `bannon_ik.h` (pose storage for solved poses), `bannon_math.h` quats |
| `native/include/bannon_proc_anim.h` | `bannon_ragdoll.h` (get-up torque feeds the PD drive), S4 teardown findings, `bannon_solvers.h` fatigue model (struggle wobble reads exertion) |
| `native/include/bannon_gamefeel.h` | `BannonPhysicsLaws.h` `HitStop` struct (fills it), `bannon_crowd.h` (crowd pop), `bannon_ragdoll.h` blend |
| `native/include/bannon_rivalry.h` | `bannon_universe.h` (GM booking reads rivalry stakes), `bannon_crowd.h` (grudge matches pop harder) |
| `native/include/bannon_dyn_diff.h` | `bannon_cpu_logic.h` (AI knobs), UI label (visible, opt-out) |
| `native/CMakeLists.txt` | `test_industry_pull` (always) + `test_jolt` (inside `BANNON_USE_JOLT` block); submodule comment updated |
| `native/third_party/README.md` + `.gitmodules` | Jolt pin + setup instructions |
| `docs/INDUSTRY_PULL_SURVEY.md` | Decision matrix, licenses, paid list, what was NOT pulled |
| `tools/demo/industry-pull-demo.html` | Standalone interactive demo (FABRIK arm, hit-stop, trauma shake, rivalry heat) — visual proof |

---

## Verification results

### Non-Jolt suite — ALL 21 TESTS PASS

`native/tests/test_industry_pull.cpp` (run locally, exit 0). Verified values:

- Two-bone known answer: elbow (0.5, −0.5, 0.7071) exact.
- FABRIK converges in 4 iters, err 0.00074.
- Plant-foot lands exactly (0.250, 0.020, 0.150).
- Grapple hand reaches target, elbow–chest 0.402 m.
- Spine look err 0.00089. Pose blend/mask/additive/mirror all exact.
- Flinch peak 0.092, decays to 0. Get-up torque: flat 0.864 / upright 0 / KO 0.
- Struggle wobble: fresh max 0.0349 / gassed 0.0600.
- Hit-stop: jab 2.35 / ref 4.10 / finisher-KO 12.00 frames.
- Trauma ratio exactly 4.00 (square law).
- Rivalry: heat win 0.15 / loss 0.42, vendetta + cooling work.
- Dyn-diff: flat 0.00 / hot +0.15 / cold −0.15 / off 0.00.
- **Full native suite via cmake + ctest: 19/19 pass** (18 pre-existing +
  `industry_pull`), no Jolt. The CMake edit breaks nothing.

### JS/C++ IK parity — PARITY

`node tools/harness/ik_parity.cjs --bin <build>/test_industry_pull` →
`verdict: PARITY`, exit 0. Two-bone + FABRIK agree to float precision.

### Jolt verification — ALL 4 CHECKS PASS (2026-11-20, Jolt 5.7.0 from source)

`native/tests/test_jolt.cpp` against Jolt 5.7.0 built from source
(tag `v5.7.0`, `cf16769b`), exit 0. Full ctest: **20/20 with Jolt**
(19 + `jolt`), **19/19 without** — the glue changes broke nothing.

| Check | Measured | Threshold | Margin |
|---|---|---|---|
| Drop + settle (100 kg, 0.3 m drop) | pelvis 0.950 m, stability range 0.0000, foot impact 1.04 m/s, all bone lengths OK | pelvis 0.80–1.05, range < 0.03, impact > 0.5 | dead centre |
| Hit + blend (chest impulse) | blend 0.082 after hit → 1.000 after 1 s | < 0.15, then > 0.9 | wide |
| Elbow limits (100 N·m, zero-G) | hinge hyper +0.252 rad, flex −2.552 rad (limits +0.05 / −2.53) | < 0.45 / > −2.85 | see note |
| Weld lift + break (hip grab, limp B) | calm 2 N, yank 24,187 N, hip rise +0.35 m, pelvis displacement 0.23 m, weld stretch 0.002 m; B returns to 0.95, A stays at 1.45 | calm < 2000, yank > 5000 and > 3× calm, rise > 0.15, disp > 0.15, stretch < 0.05 | wide |

Plot: `jolt_drop_plot.png` (360 samples — A drops, settles flat on the 0.95 m
rest line, then lifts B by the weld at t = 4 s). CSV: `work/jolt_drop.csv`.

**What verification caught and fixed in the glue** (all in `bannon_jolt.h`,
documented in the code — the first run was 3-of-4 FAIL):
- **Constraint frame:** constraints were built in body-local space assuming
  the body origin was the joint; in Jolt the constraint frame is relative to
  the centre of mass, and a limb body's COM sits half a bone from the joint.
  The ragdoll assembled ~15 cm wrong per joint. Now built in WorldSpace from
  the true world joint position.
- **Blend init:** `float mBlend[N] = {1}` sets only element 0 — every limb
  started limp for 0.5 s. Now initialised per joint in `init()`.
- **PD drive:** scalar gains were too weak for the arm, then mass-scaled
  gains spun the upper arm at ~44 rad/s (a capsule's twist inertia is ~10×
  smaller than its swing inertia). Now a per-axis PD in the body's principal
  inertia frame using Jolt's own inverse-inertia diagonal, with critical
  damping per axis (ω capped at 120 rad/s).
- **240 Hz loop (integration note — the game loop must do this too):** the PD
  gains are only stable with a 240 Hz feedback loop — `preStep(dt/2)` +
  `Update(dt/2)` twice per 120 Hz step. At 120 Hz the capsule twist modes
  ring at ~40 rad/s; at 240 Hz angular velocity is ~0. The test runs this
  pattern everywhere `preStep` is used.
- **Solver settings:** 20 velocity / 4 position steps (Jolt's 10/2 default
  leaves the hinge limits overshooting twice as far on a 30-body island).
- **Elbow compliance note:** the hinge overshoots +0.20 rad past the +0.05
  limit under a sustained 100 N·m torque (a strong realistic maximum — a
  human elbow manages ~70–100 N·m). That is Jolt solver compliance, not a
  glue bug (Jolt: hard limits are "as hard as the time step / solver steps
  allow"); without limits the joint would spin to ±3.14. Thresholds allow
  the measured compliance. The angle is read from the hinge constraint
  itself (`hingeAngle()`), not from joint positions — when the parent bone
  swings, the bone-vector angle and the hinge angle diverge by ~0.5 rad.
- **Weld test design:** the lift grabs B's near hip (hand–hip ~0.25 m — a
  chest grab 0.76 m away just swung B like a pendulum) and B goes limp for
  the lift (a driven pelvis motor anchors B to the floor; limp-B proves the
  weld alone carries the weight). The load estimate is a clean rip detector:
  2 N calm vs 24,187 N on a yank.
- **Test bug found:** the elbow test's 180 physics steps let A and B
  collapse limp to the floor (Update steps every body; no preStep = no
  motors). A and B now stay driven during the elbow test.

---

## Needs Mars's word (paid — NOT bought, NOT pulled in)

| Item | Price (verified 2026-11-19) | URL |
|---|---|---|
| Cascadeur Indie (FBX/GLB export) | $19/mo monthly, or $96/yr ($8/mo annual). Free tier is non-commercial + .casc export only. | https://cascadeur.com/plans |
| Cascadeur Pro (adds retargeting) | $49/mo monthly, or $396/yr ($33/mo annual) | https://cascadeur.com/plans |
| Auto-Rig Pro Full (Blender) | $50 one-time (Lite $25) | Superhive / Gumroad |
| Plask Standard (video→mocap) | $18/mo billed annually (Pro $50/mo). Free tier: 15 s/day, non-commercial. | https://plask.ai/pricing |
| Rokoko Vision Basic (video→mocap) | $10/mo billed yearly ($12 monthly), 600 s/month. Free tier: 30 s/month. | https://www.rokoko.com |
| DeepMotion Animate 3D | Free tier 60 s/month (non-commercial); paid from ~$20/mo | https://www.deepmotion.com |

Full reasoning in `docs/INDUSTRY_PULL_SURVEY.md` §5.

---

## What was NOT pulled in (and why)

- **AMASS / SFU mocap datasets** — research-only licenses, NOT shippable in a
  closed commercial game. Study-only. (Standing rule.)
- **Any AGPL component** — study-only for a closed product. (Standing rule.)
- **WHAM / GVHMR / MotionBERT** (video→3D motion) — stronger than MediaPipe
  but research-licensed, heavy (GPU + model download). Queued for a GPU lane.
- **PhysX 5.x** — strong second to Jolt; only relevant if Jolt ever blocks.
  It doesn't.
- **Mixamo auto-rigger** — already used as a mocap source; no new pull needed.
- **Unity/Unreal marketplace IK/animation assets** — paid, engine-locked, or
  both. Bannon's native IK above covers the need.

---

## What remains

1. ~~Jolt verification run + CSV plot~~ — DONE 2026-11-20 (all 4 checks pass,
   plot `jolt_drop_plot.png`).
2. ~~PR(s) against `mhvnsnt/Bannon` on branch `muse/industry-pull` (no merge)~~ —
   DONE 2026-11-20: [PR #149](https://github.com/mhvnsnt/Bannon/pull/149),
   open, mergeable, 17 files (+2763/−35), commit `bcc203b72b`. NOT merged —
   Mars reviews first. Note: the PR's GitHub checks all show failure, but
   every job fails in 1–2 s with zero steps run (no runner picks them up —
   the repo's free minutes are exhausted, same failures on main HEAD). No
   check actually executed against this code; the local verification above
   (ctest 20/20 with Jolt, 19/19 without, test_jolt ALL PASS, IK parity
   PARITY) is the evidence.
3. The queued free/open items (WHAM/GVHMR/MotionBERT) need a GPU lane.
4. The paid list needs Mars's word before anything is bought.
5. S5's `JOLT_GRAB_BREAK_FORCE_N` constant: when S5 lands, the local
   definition in `bannon_jolt.h` should be removed in favour of S5's header
   (flagged in the code).

---

## Environment notes (for the next lane)

- Sandbox `/tmp` is a 512 MB tmpfs — big builds MUST set
  `TMPDIR=<lane>/work/tmp` or the compiler runs out of space writing temp
  files (hit twice: the LTO link, then the Jolt rebuild).
- Jolt's CMake forces IPO on via its own `INTERPROCEDURAL_OPTIMIZATION`
  option (default ON) — `-DCMAKE_INTERPROCEDURAL_OPTIMIZATION=OFF` does NOT
  turn it off. Pass `-DINTERPROCEDURAL_OPTIMIZATION=OFF` for fast links.
- No gdb on the box — instrument with stderr prints, not a debugger.
- Oracle VM disk ~100% full — nothing was written there. All work in the
  sandbox lane dir.
