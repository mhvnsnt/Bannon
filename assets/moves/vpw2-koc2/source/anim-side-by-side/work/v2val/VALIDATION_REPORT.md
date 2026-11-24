# RENDER DRIVER v2 — Validation Report

**Date:** 2026-11-21 · **Driver:** `work/render_clip_blender_v2.py` (v1 untouched) · **Harness:** `work/measure_driver.py`
**Rig:** `work/models/BANNON_repaired.glb` · **Method:** evaluated (depsgraph) pose-bone head/tail vs clip joint targets, per key frame. Not eyeballed.

## Verdict: READY for the proof render (with the flag + clip conditions below)

The driver mechanism is proven: hands/feet land **exactly** (0.0000 m) on the clip's targets on every validated clip, root motion works, and the mesh is sane. What the proof still needs is the converter lanes' **new clips** (correct limb poses + root channel) — the current German clips have wrong limb poses, so the move still doesn't read correctly, as expected and as briefed.

## What changed (v1 → v2)

1. **Two-bone IK** for the 4 limb chains (shoulder→elbow→wrist, hip→knee→ankle), pole from the clip's elbow/knee. Chain roots placed **at the clip joints** (shL/shR/hipL/hipR) — legal because every BANNON bone has `use_connect=False`. This matters: v1 pivots the legs from the Hips tail (spine base), ~0.20 m from the clip hip, and the arms from the shoulder-bone tail, ~0.21 m from the clip shoulder — even with matched lengths, v1-style roots cannot reach the targets (measured: `--v1-roots` clamps on 33–36% of chain-frames).
2. **Bone-length adaptation**: pose-bone Y scale per limb bone = clip **max** segment length / rig bone length (max, not mean — mean-based scales clamped 1/644 chain-frames). German scales: LeftArm 1.497, LeftForeArm 1.647, RightArm 1.728, RightForeArm 1.443, LeftUpLeg 0.900, LeftLeg 0.847, RightUpLeg 0.900, RightLeg 0.845.
3. **Scale-aware basis solve** (the hard part): a scaled parent shears its child's world matrix, and decomposing a sheary matrix into TRS channels drops the shear. V2 solves for the rigid basis (translation + rotation) that produces the desired head + direction under the parent's *known evaluated matrix*, tracks the evaluated parent matrix (including roll) down the chain, and sets the scale channel to `s·k` where `k = |C⁻¹ @ dir|` is the parent's stretch along the bone's direction (without the k-compensation the shin tail was 0.036 m short — found by measurement, fixed, re-verified to 0.0000).
4. **Root motion**: `keys[i]["root"] = [x, z]` added to all joints before posing; missing root = [0,0] (backward-compatible). Receiver root trajectory **replaces** `--recv-offset` when the recv clip has a root channel. Root-aware camera centering (action midpoint) implemented.
5. **Hand compensation**: hand bones get inverse forearm Y-scale so the (undriven) hand mesh doesn't stretch 1.65× along the forearm.
6. **Ported v1 fixes**: hips-basis orientation + spine swing posing, lying-body rule, auto-framing (joint-aware top), static-hold frame copy (now also compares the root channel), floor clamp (cap +0.30 m). **Frozen-hip correction redesigned** (see below) — v1's grounding-target form does not work with IK (it would shove the pelvis to 2·pelvis − 0.90 at lift peaks).
7. **Variants (flags)**: `--scale-spine`, `--span-shoulders`, `--v1-roots`, `--no-hand-comp`. Default = clip roots + limb scales, spine unscaled.

## Measured errors — v1 vs v2 (KoC2 German full, 161 keys × 2 characters)

Mean / max error in metres, evaluated pose vs clip targets.

| joint | v1 attacker | v2 attacker | v1 receiver | v2 receiver |
|---|---|---|---|---|
| haL | 0.180 / 0.300 | **0.000 / 0.000** | 0.262 / 0.318 | **0.000 / 0.000** |
| haR | 0.216 / 0.280 | **0.000 / 0.000** | 0.242 / 0.314 | **0.000 / 0.000** |
| ftL | 0.185 / 0.225 | **0.000 / 0.000** | 0.150 / 0.289 | **0.000 / 0.000** |
| ftR | 0.209 / 0.269 | **0.000 / 0.000** | 0.250 / 0.413 | **0.000 / 0.000** |
| elL | 0.162 / 0.187 | 0.0002 / 0.0005 | 0.164 / 0.216 | 0.0003 / 0.0010 |
| elR | 0.153 / 0.199 | 0.0002 / 0.0009 | 0.189 / 0.241 | 0.0003 / 0.0026 |
| knL | 0.190 / 0.219 | 0.0007 / 0.0014 | 0.163 / 0.274 | 0.0004 / 0.0017 |
| knR | 0.208 / 0.235 | 0.0006 / 0.0014 | 0.218 / 0.349 | 0.0020 / 0.0064 |
| pelvis | 0.062 / 0.148 | **0.000 / 0.000** | 0.020 / 0.189 | **0.000 / 0.000** |
| head | 0.223 / 0.270 | 0.202 / 0.210 | 0.222 / 0.324 | 0.210 / 0.213 |

V2: IK reach clamps **0 / 1288** chain-frames; max |grounding dz| = 0.000; max floor-clamp lift = 0.000. Elbow/knee residuals (≤6.4 mm worst) are the max-scale trade-off: segments marginally longer than the clip's on most frames, so near-straight limbs put the mid-joint a hair off the pole. Hands/feet are what connect the move; a ≤6 mm knee offset is invisible.

Head error (0.20 m) with default v2 is the **unscaled spine** (rig spine 0.339 m vs clip 0.454 m) — the head sits low, same as v1. `--scale-spine` closes it to **0.027 m** (Spine 1.695×, Spine1 0.756×, Spine2 1.626×; remaining 27 mm is the unscaled neck: clip neck→head 0.180 vs rig Neck+Head 0.153).

## Other validations

- **v11 German base (22 keys)**: v1 hands 0.23–0.27 m mean (max 0.43), feet 0.23–0.25 (max 0.43). V2 attacker 0.0000 on all limbs/pelvis (head 0.35 — v11's pelvis→spineLow is 0.294 vs KoC2's 0.150, so the spine shortfall is bigger). V2 receiver shows a **uniform** 0.057 mean / 0.248 max on every joint including the pelvis = the ported floor clamp lifting the whole body: the v11 clip puts the receiver's head **0.54 m under the floor** at keys 15–21 (bad clip), the clamp lifts +0.248 (cap +0.30) to hide it. The IK underneath is exact.
- **Root motion (synthetic clips)**: receiver pelvis lands on the root trajectory exactly (0.650 at frame 1, 1.144 at frame 161 = key 158's root 1.14375); `--recv-offset 0.20` ignored when root present; all hand/foot errors stay 0.0000 with root active. Backward-compatible: clips without root behave exactly as before.
- **Frozen-hip legacy clips** (`work/chained/camel_clutch_full`, `frog_splash_full`; hip Y range 0.0): v2 hands/feet/pelvis **0.0000**, elbows/knees ≤0.0027, dz 0. V1 on camel: hands 0.24–0.35 m, receiver pelvis error **0.52 m mean** (its grounding hoists the lying receiver — the lying rule can't trigger because the clip's torso is fake-upright). V2's head errors on these clips (0.30–0.79 m) are the clips' broken torsos (pelvis on the mat at 0.19, spine at standing height ~1.0) — no driver can fix that; v1's smaller head error there is accidental (its hoist lifts the head toward the clip's fake-high head).
- **`--span-shoulders`**: numerically identical to default (0.0000). Not needed — the default shoulder looks fine; span would stretch the clavicle mesh ~1.76× for no accuracy gain.
- **`--v1-roots` fallback**: clamps bind 33–36% of chain-frames; hands 0.03 m mean (max 0.13), feet up to 0.09 mean (max 0.17), knees up to 0.20 m mean. Works as designed (extends fully toward unreachable targets) but is far from exact — confirming clip-root placement is load-bearing. Available if clip roots ever look wrong; not needed now.

## Mesh sanity: PASS (eye-checked, no grotesque stretch)

Frames checked: KoC2 German v2 f1/61/101/161, v1 f1/61, v2+spine f1/61, v11 f1/15 (+spine f1/15), camel f51/76. All in `work/v2val/frames_*/`.
- No detached limbs, no giant hands (compensation works), no mesh tearing — including the 0.21 m waist bone-gap on v11+spine (mesh stays continuous, torso just reads very long).
- Long arms read as long-armed wrestlers — faithful to the clip skeleton (0.736 m arms). V2 f1 vs v1 f1: v2's hands reach mid-thigh/knee, v1's stop at the hip.
- **Spine ON looks better than spine OFF** on KoC2-like clips: long torso + long arms = coherent tall wrestler; spine OFF is slightly ape-like (short torso + long arms). On v11-like clips spine ON gives very long torsos (75% longer than the rig's) — no tearing, but visibly stretched.
- V11 f15 (mid-suplex) actually reads as a German suplex — the attacker's arms wrap and connect around the receiver. The KoC2 German still doesn't fully read (wrong limb poses in the clip — expected, not a driver failure).

## READY / NOT-READY

**READY for the proof render**, with these conditions:
1. **New converter clips** — the driver is proven; move readability depends on the clips (correct limb poses + root channel).
2. **Proof flags: recommend `render_clip_blender_v2.py --scale-spine`** (head 0.027 vs 0.20; coherent proportions). First check the new clips' pelvis→spineLow: ~0.15 (KoC2-like) → spine ON is clearly better; ~0.29 (v11-like) → spine ON gives very long torsos (no tearing, but look at one frame before committing the full run).
3. **Verify root-aware camera framing on the first proof render** — implemented (action-midpoint centering) but not visually verified (no render run with root motion yet).

## What did NOT validate

- Root-aware camera centering (implemented, not eyeballed — see condition 3).
- The full proof render (deliberately not run — new clips not ready).
- `--span-shoulders` visuals (measured identical; not rendered — unnecessary).
- **Twist**: minimal-swing twist is kept from v1 (forearm roll / torso twist still dropped). The clips carry positions only, so true twist is unrecoverable from the data; the pole-based IK gets the bend planes right, which is what the data supports.
- **Neck/head scaling** (deliberately not implemented): 27 mm head shortfall remains with spine ON. Scaling the neck 2.35× was judged grotesque-risk without evidence it matters.
- Move readability on current clips (expected — the clips are wrong; the converter lanes own that).

## Nakamura driver

`~/workspace/nakamura-side-by-side/work/koc2-video/render_nakamura_blender.py` shares v1's direction-only flaw (noted in v2's docstring). Not adapted — v2 was built for the BANNON rig first, as briefed; the IK core (`solve_two_bone` + the C-formulation basis solve) is rig-agnostic and ports by changing the bone/segment map. Adaptation comes after the proof.

## Files

- `work/render_clip_blender_v2.py` — the driver (v1 untouched).
- `work/measure_driver.py` — bake + measure harness (v1/v2, JSON out).
- `work/v2val/*.json` — all measurement runs (koc2_german_v1/v2/v2spine/v2span/v2v1roots/root_v2, v11_german_v1/v2, camel_frozen_v1/v2, frog_frozen_v2).
- `work/v2val/frames_v1/`, `frames_v2/`, `frames_v2spine/` — KoC2 German every-20th frame; `frames_v11/`, `frames_v11spine/` — v11 German; `frames_camel/` — camel clutch.
- `work/v2val/german_root_P1/P2.json` — synthetic root-motion test clips.
