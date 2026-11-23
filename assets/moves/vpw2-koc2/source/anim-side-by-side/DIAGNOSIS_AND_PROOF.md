# Animation Diagnosis — Why All 16 Videos Read Wrong, and the Fix

**Date:** 2026-11-21 · **Task:** Mars watched all 16 proof videos (10 VPW2↔KoC2
side-by-sides + 6 Nakamura KoC2 clips) — arcs roughly right, bodies wrong,
10–20% readable, none correct. Refinements: (1) IK/targeting is the failure —
limbs don't bend/reach right, moves don't connect; (2) the German Suplex
doesn't come from behind.

**Verdict: four systematic flaws, all in the conversion + retarget pipeline,
none in the source game data.** The games' animations were fine — our pipeline
was throwing most of the motion away and then posing the bodies by direction
instead of by position. Fixed in three lanes + a release-phase patch; proven
with a German Suplex side-by-side re-render (below).

---

## The root cause, in plain terms

Think of each game animation as a set of instructions saying exactly where
every joint of both wrestlers should be, frame by frame. Our pipeline broke
that in four places:

### 1. The VPW2 converter was reading only 1 of 3 rotation numbers per joint
`work/vpw2_to_bannon_v11.py` used only channel 1 (the yaw — how much a joint
turns left/right) as a simple hinge, and **threw away channels 0 and 2**
(the pitch and roll — how much it bends forward/back and sideways). That's
90–310° of motion per joint, discarded. The spine couldn't bend, shoulders
couldn't lift, elbows couldn't fold — so the bodies stayed stiff while the
overall arc (which comes from the pelvis, the one joint that WAS handled
right) looked roughly correct. **Arcs right, bodies wrong — exactly what Mars saw.**

The v1.2 lane then proved the channels aren't Euler angles at all — **they're
rotation vectors (axis-angle)**. All six Euler orders fail (they bend the
receiver double at the lock-up, hand-to-belly 1.216 m). Reading them as
rotation vectors takes the lock-up contact to 0.148 m.

### 2. The receiver never travelled — root motion was dropped in BOTH converters
Both converters threw away the body's horizontal travel across the mat
(VPW2's OM-x/z, KoC2's MVS root track) and the renderer parked the receiver
at a fixed 0.65 m offset. So the receiver flipped **in place** instead of
travelling **over** the attacker — the German looked like the receiver
flipping beside the attacker, not being thrown over him. (VPW2 German P2
travels +392 units during the throw; KoC2 German P2 travels 1.21 m in the
flip alone.)

### 3. The renderer posed bodies by direction, never placing hands/feet on targets
`work/render_clip_blender.py` (v1) pointed each bone *roughly toward* the
clip's joint direction (minimal swing) and never solved for the actual
positions. There was no IK at all. Worse, the render rig's arms are 37%
shorter than the source skeleton's (0.468 m vs 0.736 m) and its legs 14%
longer — so even a perfect direction put the hands ~0.27 m short of where
the game says they should be. **Measured: at the powerbomb peak, the closest
attacker hand was 0.55–0.69 m from ANY receiver joint; at the German peak,
0.775 m. The hands never touched the other body.** That's the "moves don't
connect" Mars called out. A fourth v1 flaw: it pivoted the legs from the
hips tail (spine base), ~0.20 m from the real hip joint.

### 4. KoC2's pelvis-height heuristic teleported bodies in the release phase
The v1 pelvis-height rule switches between two formulas at a threshold and
pins the pelvis at exactly 0.90 m in one of them. In the chained German clips
that produced single-frame teleports in the release: P1 +0.477 m at f130
then −0.585 m at f144; P2 −0.558 m at f140 and a +0.543 m spike at f156.
(The 115-frame 0.90 run during the bridge hold is CORRECT — folded pin,
head on the mat, torso vertical — only its release tail is wrong.)

### What was NOT wrong
- **The German clip mapping.** KoC2 3491 was signature-matched, so we
  verified it: the game's own MoveBase maps 3491 → motions 7641–7646 and
  the game's move table names it ジャーマンスープレックスホールド (German
  Suplex Hold). The geometry agrees (attacker behind, 0.32 m clinch,
  waistlock f10–16, receiver flips backward 191.6°). The right clip was
  always being used; the pipeline was mangling it.
- **The attacker's starting position.** Both games DO start the German from
  behind (VPW2 f2: attacker behind, same facing; KoC2 f2: clinch from
  behind). The render made it look otherwise because the arms never wrapped
  the waist (flaw 1+3) and the receiver never travelled over (flaw 2).
- **The arcs.** Pelvis/root handling was the one part v1.1 got right — that's
  why the arcs read roughly correct while the bodies didn't.

---

## The fix (one systematic correction, three parts + a patch)

| Part | What | Result |
|---|---|---|
| **Driver v2** (`work/render_clip_blender_v2.py`) | Two-bone IK on all 4 limb chains, roots placed AT the clip joints, bone-length adaptation (pose-bone Y scale), root-motion support (`root: [x,z]`), `--scale-spine` | Hands/feet/pelvis error **0.000 m** (was 0.18–0.26 / 0.15–0.25); IK clamps 0/1288; elbows/knees ≤0.0064 m |
| **VPW2 converter v1.2** (`work/vpw2_to_bannon_v12.py`) | Full-orientation FK with rotation-vector channels, OM-x/z root restore (scale 0.00525 m/unit, calibrated 3 ways), fitted grapple offset 0.290 m | G7 lock-up contact **0.148 m** (gate ≤0.15); G8 end geometry PASS (P2 0.09 m behind P1); 7/8 gates pass |
| **KoC2 converter v1.1** (`work/koc2_to_bannon_v11.py` + `work/v11_chain_prep.py`) | Root restored (0.10 m/unit, calibrated 3 ways; fixed shared frame — the brief's "integrate local increments" was refuted by the data), measured grapple offset [0.318, 0.009] m, both-bodies pre-flip grounding | G1 lock-up **0.150 m**; G2 bridge PASS; G3 root PASS; G5 eye-check reads as a German from behind |
| **Pop patch** (`work/fix_koc2_pops.py` → `koc2-clips-v11b/`) | Release-phase pelvis pops replaced with smoothstep interpolation + floor safety (rigid Y shifts — exactly what a blended heuristic would produce) | Max pelvis step 0.585 → 0.093 m (P1), 0.558 → 0.182 m (P2, real fast roll motion) |

**Not fixed / known limits:**
- Twist: clips carry positions only, so true bone twist is unrecoverable;
  minimal-swing is kept. (Affects forearm/hand orientation detail, not the read.)
- KoC2 attacker's head floats 0.37–0.45 m in the bridge (v1 FK arch too
  shallow — pre-existing, bridge still reads).
- KoC2's hands release the waistlock during the flip (genuine game data —
  the "Hold" is the bridge pin, not a maintained waistlock). VPW2's German
  reaches back up in the bridge.
- G1 stance head 1.63–1.68 m vs ≤1.60 gate (VPW2 v1.2 — structural trade-off;
  deepening the crouch to pass it breaks the German contact, so contact won).
- VPW2 Head D hits 169° (rotation-vector wrap artefact — positions fine;
  the renderer poses the head by neck→head direction, so no spin shows).
- Handedness unverified on both sides; the renders are L/R-mirrored vs the
  real games (known — see Decision below).
- No live-footage comparison exists for any move yet (PCSX2 capture is a
  dedicated automation job). The internal evidence was decisive without it.

---

## Proof: German Suplex side-by-side, re-rendered

**Outputs:** `renders/sbs-v2/german-suplex.mp4` (+ `.gif`),
per-side `renders/sbs-v2/german-suplex-vpw2.mp4`,
`renders/sbs-v2/german-suplex-koc2.mp4`.
**Pipeline:** `work/proof_render_v2.py` (sides render independently) →
`work/compose.py` (`--renderer` + `--scale-spine` flags added) →
driver v2 + `--scale-spine`, `--recv-offset 0` (root channel carries it).

**VPW2 side (22 f, verified):** clinch with arms around the waist (f2) →
lift (f7–10) → receiver horizontal over the attacker (f11) → inverted
descent (f13–16) → stacked pin pile (f19–22). Bodies stay connected
throughout; 0 IK clamps; floor lift ≤0.011 m; root-aware camera framing
keeps both bodies in view. Contact sheet: `/tmp/sbs_frames/german-v2/vpw2-sheet.jpg`.

**KoC2 side (161 f, verified):** lock-up f14 — pair leaning back at ~45° in
the waistlock, feet planted (matches the clip data exactly: P1 spine 40.7°,
P2 48.6° at key 13 — the game's own fast bridge initiation, not a render
error); apex f20 — receiver fully horizontal at the 1.20 m apex over the
bridging attacker (clip: P2 spine −3.1°, pelvis 1.20; P1 spine 10.8°, feet
planted); impact f33 + hold f50/f63 — textbook bridge pin, attacker arched
with feet + head on the mat, receiver folded with shoulders down and legs
straight up, heads together; release f138/f145 — smooth settle, no teleport
(the pop fix verified in the render). Root-aware camera framing keeps the
action centered through the 1.6 m of receiver travel. Render log: 0 IK
clamps (644 chain-frames per body), 0 floor-clamp lift. SBS check frames:
`work/proof-frames-v2/sbs-check/sbs-0.10.jpg` (lock-up) and `sbs-1.05.jpg`
(bridge pin).

**Build notes (2026-11-21):** two runtime restarts hit the render — the
second wiped /tmp, losing 97 rendered frames. Pipeline hardened in
response: frames render to `work/proof-frames-v2/` (workspace, survives
restarts), driver v2 gained `--resume` (skips complete JPGs on disk),
`compose.py` takes the Blender binary from `$BLENDER` (the workspace copy
`~/workspace/bin/blender-4.0.2-linux-x64/blender` — `/usr/bin/blender`
does not survive restarts).

**Before/after (v1 → v2):**
- Lock-up: arms at sides + gap → arms wrapped, 0.148 m hand-to-belly.
- Flip: receiver flips in place beside attacker → travels 1.21 m over him.
- Contact: hands 0.55–0.78 m from the receiver → 0.000 m IK error.
- End: tangled heap with a gap, bodies side by side → stacked pin pile,
  receiver behind attacker, heads together on the mat.

---

## What the full re-run takes

1. **VPW2 bank re-conversion** — run v1.2 over the 2,171-clip bank
   (mechanical; the converter exists and is validated). Proof set already
   done (39 files in `vpw2-clips-v12/`).
2. **KoC2 v1.1 for the other 9 proof moves** — convert + chain + pop-fix
   per move (German pipeline is proven; each move is a lane-sized job:
   find its MVS files, chain the phases, validate the gates).
3. **Re-render the 10 SBS through driver v2** — ~10 × (VPW2 side ~8 min +
   KoC2 side ~50 min) ≈ **8–9 hours of render time** sequential on this
   VM's shared CPU (parallelizable across sides/moves if the CPU allows).
4. **Nakamura driver adaptation** — port v2's IK core to
   `render_nakamura_blender.py` (rig-agnostic core; change the bone/segment
   map), then re-render the 6 KoC2-real clips. The 2K26 half is still
   blocked on the bf80 `.mcd` hunt (VM disk).
5. **Permanent converter fix for the pops** — blend the KoC2 pelvis-height
   heuristic rules across the threshold in `koc2_to_bannon_v11.py`
   (replaces the `fix_koc2_pops.py` post-process; same result, one place).

**No full re-run until Mars signs off on the proof** (his rule from the
verdict — no new showcases until the fix is proven and he approves).

---

## Decision needed from Mars

**The L/R mirror.** The renders are mirrored left/right vs the real games
(proven via Golden Left). Flipping them true-to-game is a one-line change
in the pipeline, but it changes every render. It's a parent/Mars call —
not done here. (Everything else in the fix is mirror-independent.)

---

## Files

- Diagnosis: this file. Converter reports: `work/v11_REPORT.md`,
  `work/v11_validation_report.md`, `V12_VALIDATION.md`,
  `work/v2val/VALIDATION_REPORT.md`.
- Code: `work/render_clip_blender_v2.py`, `work/vpw2_to_bannon_v12.py`,
  `work/koc2_to_bannon_v11.py`, `work/v11_chain_prep.py`,
  `work/fix_koc2_pops.py`, `work/proof_render_v2.py`,
  `work/compose.py` (patched), `work/measure_driver.py`, `work/diag_v12.py`.
- Clips: `vpw2-clips-v12/` (39 files, full proof set),
  `koc2-clips-v11/` (German pair + 6 phase clips),
  `koc2-clips-v11b/` (German pair, pop-fixed). v1/v1.1 outputs untouched.
- Renders: `renders/sbs-v2/` (proof), `renders/sbs/` (v1 originals).
