# Industry Pull — Survey & Decisions

**Lane:** industry-pull · **Date:** 2026-11-19 · **Branch:** `muse/industry-pull`
**Mandate (Mars, 2026-11-19 ~19:07):** pull in the top industry-standard stuff that
makes Bannon's physics, animation, and game-feel better — physics engines,
animation tools, game-feel references, sports-game systems. Open-source = pull in
directly. Closed = tear down from public sources and rebuild.

This doc is the survey: what was evaluated, what was picked, what was pulled in,
and what was deliberately NOT pulled in (with why). The lane report
(`lanes/industry-pull/INDUSTRY_PULL.md` in the verify-and-complete program) has
the full per-item record.

---

## 1. Physics engines — Jolt wins (and was already the pick)

Bannon needs: jointed ragdolls with real limits, momentum/weight/collision,
lift/struggle/exertion on top, deterministic fixed-step, shippable in a closed
commercial game, and a C++ core that also runs on the web path's native side.

| Engine | License | Ragdoll/joints | Determinism | Verdict |
|---|---|---|---|---|
| **Jolt Physics 5.7.0** | **MIT** | Hinge + SwingTwist + SixDOF + Fixed, GroupFilter self-collision | Yes (cross-platform deterministic mode available) | **PICKED — pulled in** |
| NVIDIA PhysX 5.x | BSD-3-Clause | Articulations + D6 joints (excellent) | Yes | Strong second. Bigger SDK, GPU features Bannon doesn't need, heavier integration. |
| Bullet 3.x | zlib | btGeneric6DofConstraint, Featherstone multi-body | Mostly | Oldest, widest adoption — but the solver is showing its age on stacked ragdolls and the project moves slowly. |
| MuJoCo 3.x | Apache-2.0 | Excellent for robotics/control | Yes | Built for simulation/research, not games — no game-loop ergonomics, no broadphase for arenas. |
| Rapier | MIT/Apache-2.0 | Good joints, Rust-first | Yes | Rust core with C++ bindings via FFI — wrong language fit for Bannon's C++ native core. |
| ODE 0.16.x | BSD **or** LGPL (dual, either) | Old hinge/ball/slider set | Mostly | Legacy. Stable but unmaintained-feeling; the BSD option is shippable, the engine isn't competitive anymore. |
| Chaos (UE5 built-in) | UE license (proprietary) | Full UE integration | Yes | Bannon's UE side already has Chaos via the engine — the native core needs its own solver, and Chaos isn't separable. |

**Why Jolt:** MIT (cleanest license), modern solver (speculative contacts, no
jitter on stacks), the ragdoll story is first-class (its own Ragdoll class +
GroupFilterTable), it's what Godot 4 ships as its default 3D physics, and the
repo already had a Jolt header (`bannon_jolt.h` v1) + a CMake option + a
submodule — the pick was made, the library just wasn't actually USED: the
submodule sat at a July 2026 commit, the header was spheres + point
constraints, and nothing verified the integration. This lane finished the job:
submodule bumped to **v5.7.0** (tag commit `cf16769b`), header rewritten as
v2 (capsules, real joint limits, PD torque drive, grab weld, impact
listener), and `native/tests/test_jolt.cpp` verifies the integration against
the real library: a drop + settle, a hit + blend recovery, hinge-limit
enforcement, and a weld lift + break against Jolt 5.7.0 built from source.

**What Jolt does NOT do:** no built-in breakable constraints (Bannon measures
weld load and breaks explicitly — see `weldLoadEstimate()`), no soft-body
cloth (ropes stay verlet, per S5's `bannon_rope.h`).

---

## 2. Animation tooling — what was missing, what landed

Bannon already HAS a full mocap pipeline (see `docs/MOCAP_PIPELINE.md`):
MediaPipe video→motion, BVH retarget, SMPL bridge + motion matching + in-betweening
(PR #135), 973 banked clips. The gaps were all in the RUNTIME side — the engine
could play clips but couldn't SOLVE:

| Gap | Fix (this lane) | Basis |
|---|---|---|
| No native IK solver (K1/K2/K3 produce IK targets nothing consumes) | `bannon_ik.h`: two-bone analytic IK + FABRIK + pole vectors + foot plant + grapple hand + spine look | FABRIK: Aristidou & Lasenby 2011, Graphical Models 73. Two-bone: the standard law-of-cosines solution (UE Two Bone IK / Unity two-bone). Original code. |
| No native pose algebra (blend / layer / mirror) | `bannon_pose.h`: slerp blend, per-joint masked blend, additive layers (quat power), mirror | Standard engine practice (UE layered blend per bone, Unity AvatarMask + additive). Original code. |
| Nothing between clips (flinch, get-up, struggle shake) | `bannon_proc_anim.h`: impulse-decay flinch, emergent get-up torque (S4 Gang Beasts teardown), struggle wobble | S4 §1.8/§5 (OBSERVED: Stand() torques upright, Unconscious = zero forces). Original code. |
| Web engine has CCD only (slow, no poles) | `assets/vendor/bannon_fabrik.js`: JS mirror of the native IK | Same math as `bannon_ik.h`; parity-proven by `tools/harness/ik_parity.cjs`. |
| Video→motion beyond MediaPipe | QUEUED, not pulled (see §5) | WHAM / GVHMR / MotionBERT are research code — heavy, and MediaPipe already covers the pipeline. |

**Teardown-rebuilds (closed tools, from public sources only):**
- **Cascadeur's physics-assisted posing** (AutoPosing: move a few points, the
  body follows physically): the IDEA is rebuilt as the FABRIK + pole solver
  above — pose a hand/foot, the chain solves the rest. The tool itself is NOT
  pulled in (see §5 — paid export).
- **Gang Beasts' emergent get-up**: rebuilt in `bannon_proc_anim.h` from the
  S4 teardown (disassembly-verified structures, original code).

---

## 3. Game-feel — the two real gaps, filled

Already in the repo (NOT duplicated): crowd-momentum coupling
(`bannon_crowd.h`), Flow scoring, impact-driven ragdoll blend
(`bannon_ragdoll.h`), crowd reaction (`server/crowdReactionSystem.js`),
commentary engine (UE `BannonCommentaryEngine`), crowd kinetics
(`bannon_universe.h`).

| Gap | Fix (this lane) | Basis |
|---|---|---|
| Hit-stop was a stub struct (fields exist, nothing reads them) | `bannon_gamefeel.h`: real hit-stop clock — duration curve (2–12 frames), no-stack rule, slow-mo finisher-KO variant, fills the existing `HitStop` struct | Fighting-game frame data (public wikis, e.g. Dustloop); Vlambeer "Juice it or lose it" (GDC 2013). Original code. |
| No camera shake at all (repo "trauma" = medical trauma) | `bannon_gamefeel.h`: trauma-based shake — trauma 0..1, decay 1.2/s, amplitude = trauma², hash value-noise (no dependency) | Eiserlohn "trauma-based screen shake" (GDC 2015 / public writeups); Vlambeer. Original code. |
| No single impact → feel routing | `routeImpact()`: one call returns hit-stop frames + trauma + crowd pop | Ties the two systems above to the existing crowd state. |

---

## 4. Sports-game systems — the two real gaps, filled

Already in the repo (NOT duplicated): universe/modes (`bannon_universe.h` —
traits, TLC, Iron Man, GM booking), MDickie world laws
(`bannon_mdickie_world.h` — promotions/schedules/storylines/career), Fire
Pro-style CPU logic (`bannon_cpu_logic.h`), momentum systems (UE crowd/rope/
taunt momentum), stamina/fatigue (LIFTPHYS + UE stamina/fatigue systems),
career mode (`server/modes/career.ts` + UE career).

| Gap | Fix (this lane) | Basis |
|---|---|---|
| Nemesis rivalry was PICKED but had zero code (code search: 0 files) | `bannon_rivalry.h`: grudge memory core — heat law, vendetta threshold, rivalry behaviour mods, promo keys, rematch stakes | Monolith's Nemesis system as described in public interviews + "Building the Nemesis System" (GDC 2015). Original code, Bannon's own memory model. |
| No dynamic difficulty (same AI for a 10-win and a 10-loss streak) | `bannon_dyn_diff.h`: bounded (±15%), VISIBLE, opt-out adaptation from streak + damage ratio | EA adaptive-difficulty patent US20160005270A1 (public record); Mario Kart rubber-banding (public knowledge); L4D AI Director (GDC talks). Original code. |

**The anti-betrayal rule on dynamic difficulty:** hidden difficulty rigging is
exactly the "lied to, betrayed, cheated" feeling Mars named as his core wound.
Bannon's adaptation is VISIBLE (`dynDiffLabel()` — the UI shows "AI stepping
up" / "AI easing off"), OPT-OUT (`enabled=false` = flat AI), tightly bounded
(±15% on any knob), and NEVER touches pin/kickout odds or referee decisions.

---

## 5. Queued — surveyed, NOT pulled in (needs Mars's word or a later lane)

### Paid — needs Mars's word (price + URL)

| Item | Price (verified 2026-11-19) | Why it's queued |
|---|---|---|
| Cascadeur Indie (FBX/GLB export) | $19/mo monthly, or $96/yr ($8/mo annual). Free tier exists but is non-commercial + .casc export only. https://cascadeur.com/plans | Best physics-assisted keyframe animation for cleaning up mocap and hand-posing moves. The free tier can't export to anything Bannon reads. |
| Cascadeur Pro (adds retargeting) | $49/mo monthly, or $396/yr ($33/mo annual). https://cascadeur.com/plans | Only if Mars wants Cascadeur's retargeting instead of Bannon's own retarget tools. |
| Auto-Rig Pro Full (Blender) | $50 one-time (Lite $25). Superhive/Gumroad. | Auto-rig + Smart placement + Remap retargeting + engine export. Bannon's Blender rigging exists (`bannon_blender_rig.py`); this speeds it up. |
| Plask Standard (video→mocap) | $18/mo billed annually (Pro $50/mo). Free tier: 15 s/day, non-commercial per ToS. https://plask.ai/pricing | Browser video→mocap with FBX/GLB/BVH export. MediaPipe already covers the free path; Plask is the quality upgrade. |
| Rokoko Vision Basic (video→mocap) | $10/mo billed yearly ($12 monthly), 600 s/month. Free tier: 30 s/month. https://www.rokoko.com | Same category as Plask. Hardware suits (Smartsuit Pro) are a separate, much bigger spend — not priced here. |
| DeepMotion Animate 3D | Free tier 60 s/month (non-commercial); paid plans from ~$20/mo. https://www.deepmotion.com | Same category. Free tier is non-commercial. |

### Free / open — surveyed, queued for a later lane (not this PR)

| Item | License | Why queued |
|---|---|---|
| WHAM (video→3D motion, CVPR 2024) | Research code (check repo license before shipping) | Stronger than MediaPipe on in-the-wild video, but heavy (needs GPU + a model download) and research-licensed. Needs an Oracle VM / GPU lane. |
| GVHMR (video→3D motion) | Research code | Same as WHAM — quality upgrade over MediaPipe, same GPU/licensing caveats. |
| MotionBERT (video→3D motion) | Research code | Same category. |
| PhysX 5.x (alternative engine) | BSD-3-Clause | Strong second to Jolt. Only relevant if Jolt ever blocks — it doesn't. |
| "Game Feel" (Steve Swink, book) | Paid book | The reference text for juice/game-feel. The techniques in §3 are already implemented from the public talks; the book is deep background. |

### NOT pulled — deliberately

| Item | Why not |
|---|---|
| AMASS / SFU mocap datasets | Research-only licenses, NOT shippable in a closed commercial game. Study-only. (Standing rule.) |
| Any AGPL component | Study-only for a closed product. (Standing rule.) |
| Mixamo auto-rigger | Already used as a mocap source; no new pull needed. |
| Unity/Unreal marketplace IK/animation assets | Paid, engine-locked, or both. Bannon's native IK above covers the need. |

---

## 6. License table — everything pulled in

| Item | Source | License | Where it landed |
|---|---|---|---|
| Jolt Physics 5.7.0 | https://github.com/jrouwe/JoltPhysics (tag v5.7.0, `cf16769b`) | MIT | Submodule `native/third_party/JoltPhysics` + `native/include/bannon_jolt.h` (v2 glue) |
| FABRIK / two-bone IK | Original code; algorithm: Aristidou & Lasenby 2011 | Bannon's own (no third-party code) | `native/include/bannon_ik.h`, `assets/vendor/bannon_fabrik.js` |
| Pose algebra | Original code | Bannon's own | `native/include/bannon_pose.h` |
| Procedural animation | Original code; teardown basis S4 (Gang Beasts) | Bannon's own | `native/include/bannon_proc_anim.h` |
| Hit-stop + trauma shake | Original code; technique refs: Vlambeer GDC 2013, Eiserloh GDC 2015 | Bannon's own | `native/include/bannon_gamefeel.h` |
| Rivalry memory | Original code; teardown basis: Nemesis public talks/interviews | Bannon's own | `native/include/bannon_rivalry.h` |
| Dynamic difficulty | Original code; teardown basis: US20160005270A1 (public patent), public talks | Bannon's own | `native/include/bannon_dyn_diff.h` |
