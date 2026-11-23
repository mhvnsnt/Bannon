# VPW2 Converter v1.2 — Validation Report

**Date:** 2026-11-21 · **Workdir:** `~/workspace/koc2-vpw2-moveside/anim-side-by-side/`
**Converter:** `work/vpw2_to_bannon_v12.py` (v1.1 untouched) · **Clips:** `vpw2-clips-v12/`
**Verdict: 7 of 8 gates pass. The German Suplex reads as a German from the
skeleton renders (lock-up → lift → flip → bridge pin). The one failing gate
(G1) is a 6 cm stance-head-height miss that trades directly against the
German lock-up contact — the German wins.**

---

## 1. What changed (v1.1 → v1.2)

| Area | v1.1 | v1.2 |
|---|---|---|
| Joint orientations | ch1 only, as a local Z-hinge per joint | **Full orientation**: all three channels, read as a **rotation vector** (axis-angle), not Euler angles |
| Local rotations | ch1 hinge | `R_loc = R_abs(parent)ᵀ @ R_abs(joint)`, delta'd from the stance clip (0x1A90) |
| Pelvis root | ch1 yaw + pivot pitch/roll (proven) | **Unchanged** — v1.1's intrinsic root kept verbatim |
| Root motion | Dropped (fixed 0.65 m receiver offset) | **Restored**: OM-x/z integrated per-frame, rotated by the root orientation, per-key `"root": [x, z]` in metres |
| Grapple offset | Guessed 0.65 m | **Fitted** from lock-up contact (golden-section on hand-to-belly distance) |
| Base pose | v1.1a full crouch | **Quarter crouch** (`v11a:0.25`) — full crouch over-extends the German lock-up, no crouch leaves the stance head too high |
| Orientation cleanup | Channel-level flip repair | **R-level**: skip-repair (frames whose path through them exceeds the direct neighbour path by >45° geodesic are replaced by the slerp midpoint) + quaternion [1,2,1]/4 despike |

### The key finding: the channels are rotation vectors, not Euler angles

The task prescribed `R = Ry(ch1) @ Rz(ch2) @ Rx(ch0)` and a sweep of the six
Euler orders. **All six orders fail** (matrix mode: G7 hand–belly 1.2 m,
German P2 bent double at the lock-up). The channel-difference formulation
(`chdiff`) did better (G7 0.31 m) but still failed. Reading the triple
`(ch0, ch1, ch2)` as a **rotation vector** (one axis-angle rotation instead
of three composed Euler rotations) beats every Euler order on every gate:

| Config | G7 hand–belly | G8 P2−P1 | G6 bridge | German f0 feet |
|---|---|---|---|---|
| Euler YZX, matrix | 1.216 m | +0.33 m | FAIL (+0.50) | 0.22 / 0.23 m |
| Euler XYZ, chdiff | 0.307 m | +0.29 m | −0.64 m | 0.17 / 0.16 m |
| **Rotvec, matrix** | **0.148 m** | **−0.09 m** | **−0.23 m** | **0.03 / 0.10 m** |

Why Euler fails: the absolute channels sit near ch2 ≈ 180°, where the Euler
decomposition is ill-conditioned — small channel differences map to large,
mis-aimed local rotations (the spine bends forward 70° at a lock-up where it
should stand upright). The rotation-vector reading has no such singularity.

### Root-motion model: `rel` (de-offset by the f0 heading)

Three models were tested for rotating the OM-x/z increments:

| Model | German P2 travel | Problem |
|---|---|---|
| `yaw` (task prescription) | +1.75 m forward | Wrong direction — yaw alone can't turn the throw backward |
| `full` (R_root) | −0.29 m x, −0.34 m z | Right x, but 0.34 m sideways drift: R_root carries the clip's constant −34.5° facing offset vs the stance |
| **`rel` (Ry(−yaw0) @ R_root)** | **−0.41 m x, −0.17 m z** | Keeps the flip's pitch arc, removes the constant facing offset; z-drift halved (residual −0.17 m is the real 8° yaw change during the setup) |

Note: the naive relative rotation `R_root(f) @ R_root(0)ᵀ` does **not** work
(yaw and pitch don't commute — it tilts the pitch axis and gives −1.20 m
z-drift). Left-multiplying by the inverse f0 yaw is the correct de-offset.

### Two bugs found and fixed along the way

1. **Golden-section search** (`fit_grapple_offset`): the interior points were
   recomputed from the *stale* interval bounds each iteration, so the search
   stalled and returned 0.51 m while the true minimum was 0.30 m. Rewritten
   correctly (interior points from the new bounds, cached costs).
2. **Fit cost used the waist centre, gate measures the belly**: the cost
   minimised hand-to-waist-centre while G7 measures hand-to-belly (waist +
   0.12 m forward), pushing P2 ~0.12 m too far away. Cost now minimises
   hand-to-belly.
3. **Lock-up window f0–9 → f0–5**: the grip is set during the pull-in
   (pelvis rising to f5); f6–9 is the settle, where the hands shift. Fitting
   over f0–9 mixed the grip with the settle.
4. **G3's lean check**: it demanded *forward* chest lean on the German P1
   (attacker) — but the attacker bridges *backward* (−0.40 m). The check is
   now the lean *excursion* (max−min), which the old Euler bug had been
   passing by accident (it bent the attacker forward).

---

## 2. Final configuration (converter defaults)

```
orientation: rotation-vector (ch0/ch1/ch2 as axis-angle)
local mode:  matrix (R_loc from R_abs, delta'd from stance)
fk mode:     chain (T = T_parent @ D, pelvis = v1.1 intrinsic root)
base:        v11a:0.25 (quarter v1.1a crouch)
root scale:  0.00525 m/unit, model rel
lock window: f0-5 (grip/pull-in)
```

Run the gates with: `python3 work/vpw2_to_bannon_v12.py bank --verify`
(no flags — the defaults above are baked in).

---

## 3. Gate numbers (`--verify`, defaults)

| Gate | Result | Numbers |
|---|---|---|
| **G1** stance | **FAIL** | Head y 1.63–1.68 m (want 1.35–1.60); feet on floor 0.03–0.07 m ✓. Shallow crouch — see §6. |
| **G2** smoothness (16 proof clips) | **PASS** | No spikes/teleports; max step 0.782 m (27E9 f16 ftL — sustained flip motion, not a spike) |
| **G3** lift arc (German P1) | **PASS** | Pelvis 0.86 → peak 0.99 (f5) → 0.56; lean excursion 0.40 m (f0 +0.01 → end −0.31, the backward bridge); min foot y 0.018 |
| **G4** round-trip (engine samplePose) | **PASS** | Worst err 0.00005 m; run root [0,0] → [1.35, 0.59] |
| **G5** OM sanity | **PASS** | Run 2056 OM-x +344 (forward); OM-z drift 0→2 (small); chest leans forward at impact f3 (+0.154 m); handedness UNVERIFIED (no ground truth in bank) |
| **G6** German flip + bridge | **PASS** | German P2 end pitch 197°; P1 bridge head −0.41 m behind, −0.23 m below pelvis; Bodyslam P2 end pitch 94° (flat), head 0.13 m, pelvis 0.19 m (on the mat) |
| **G7** German lock-up contact | **PASS** | Fitted offset **0.290 m**; hand-to-belly mean **0.148 m** (min 0.035, max 0.230; want ≤0.15); hand-to-waist-centre mean 0.193 m |
| **G8** German end geometry | **PASS** | P2 pelvis x −0.12 vs P1 −0.03 (**P2−P1 −0.09 m**, receiver behind); P2 pelvis y 0.58, head y 0.21, head−pelvis −0.37 m (upside-down on the bridge); P2 root travel −0.41 m x, −0.17 m z |

---

## 4. OM-x/z calibration: 0.00525 m/unit

OM-y's scale (0.021 m/unit) is proven for height, but applying it to X/Z gives
an impossible 8.2 m of German-receiver travel. The X/Z scale was calibrated
three ways, all agreeing:

1. **Bit structure.** OM-x is a multiple of 4 in 1654/1666 sampled bank frames
   (99.3%); OM-z 52.5%, OM-y 24.6% (≈ random). OM-x is stored <<2 in OM-y
   units → scale 0.021/4 = **0.00525 m/unit**.
2. **The run (2056).** OM-x +344 units over 13 frames (0.217 s) → 344 ×
   0.00525 = **1.81 m at 8.3 m/s** — a fast sprint, plausible for a game run.
   (0.021 would give 7.2 m / 33 m/s; 0.010 would give 16 m/s.)
3. **German end geometry.** With 0.00525, the receiver's integrated travel
   (−0.41 m x) plus the fitted 0.290 m offset puts his pelvis 0.09 m behind
   the attacker's at the pin (G8 passes). A much larger scale would overshoot
   the bridge; a much smaller one would leave him in front.

OM-x is read as the **low-10-bit unsigned** value (unwrapped): the raw int16
shows a +2056 jump at f11 (a bit-field wrap as the value crosses a boundary),
while the low-10 reading is smooth (+392 units net for the German P2).
OM-z is ≈0 in all measured clips (max range 22 units) — lateral travel is
negligible; the small z-drift in the output comes from the yaw change during
the move, not from OM-z.

---

## 5. Fitted grapple offset: 0.290 m (German)

Solved by golden-section search on the hand-to-belly distance over the
grip frames (f0–5), with the per-key root motion included. The cost curve is
smooth and unimodal (0.181 m at d=0.25, minimum 0.148 m at d=0.290, rising to
0.36 m at d=0.60). The fitted offset is stored in the P2 clip's `_aki` meta
alongside the fit quality (`hand_to_belly_mean_m`, `hand_to_waist_center_mean_m`).

**Other moves do not use the waistlock fit.** It only applies to back-grapple
waistlock moves. Fitting it to front grapples and submissions returned
bound-hitting garbage (STF base 1.20 m, camel finishes 0.05 m, belly means
0.4–0.9 m). Non-German P2 clips start at a **0.35 m default** (a standing
clinch distance), recorded as `grapple_offset_source: "default …"` in the
clip meta. Per-move contact fitting (front clinch, submission holds) is
future work — see §6.

---

## 6. What did NOT validate

- **G1 (stance head height).** Head 1.63–1.68 m vs the 1.35–1.60 cap. The
  stance reads as a standing human with feet on the floor (see the stance
  sheet); it is a *shallow* crouch, not a broken pose. Deepening the crouch
  to pass G1 (v11a:0.6 → head 1.59) pushes G7 to 0.231 m (hands visibly off
  the waist). The trade-off is structural (head height and torso lean share
  the spine), and the German contact matters more than the crouch depth.
  Note the cap may itself be strict: the stance clip's pelvis sits at
  standing height (OM-y 0.92 m), so the AKI stance is a shallow crouch by
  construction.
- **Run 2056 path curves.** The run's root ends at [1.35, 0.59] — 0.59 m of
  sideways drift. The clip's pelvis yaw swings −35° → −91° → +5.5° mid-run
  under every reading; whether it is a turning run or a data artefact is
  unresolved. Only the run's OM-x *distance* (344 units) is used for
  calibration, so this does not affect the scale — but a straight-line run
  would come out curved. No gate checks run straightness.
- **Emerald Flowsion inversion depth.** P2 head−pelvis min −0.41 m vs the
  v1.1 signature's −0.54 m. The inversion happens (during the drive, f64),
  slightly shallower. Peak height (1.73 m) and end (0.19 m) match exactly.
- **Frog Splash "signature" (v1.1 was wrong, v1.2 is right).** v1.1's
  signature says the diver's head goes 0.97 m *below* the pelvis. Under v1.2
  the head stays *above* the pelvis (min +0.29 m) — the head frame's absolute
  orientation stays level while the pelvis pitches forward 59°, i.e. the
  wrestler keeps his head up looking at the target in an arched frog pose
  mid-dive, which is what a Frog Splash is (a belly flop, not a headbutt).
  The v1.1 reading was the same forward-bend bug that broke the German.
  Pelvis arc matches exactly (1.96 → 2.62 → 0.97 m).
- **Head orientation (rotvec wrap).** The Head joint's D reaches 169° in the
  German (a rotation-vector wrap artefact: magnitudes past 180° flip the
  axis). Head *positions* are correct (G1/G6/G8 all use them); head *facing*
  may spin on some frames. The Blender proof render should be checked for
  head-twist artefacts.
- **Handedness unverified.** No left/right ground truth in the bank (same as
  No Mercy) — needs footage comparison.
- **Non-German P2 offsets are defaults (0.35 m)**, not fitted (see §5).
- **R-outlier repair is clip-dependent.** German P2 needed 7 R-outlier frames
  repaired; the run (2056) still has a 91.5° max step after repair, Bodyslam
  P1/P2 ~92–99° — single-frame artefacts the despike could not fully remove
  without distorting real motion. G2 passes (no position spikes), but the
  orientation data in those clips has residual noise.

---

## 7. Proof-set numeric signatures (v1.2 clips vs PROOF_SET.md)

| Move (P2 unless noted) | Pelvis arc (v1.2) | Expected | Head–pelvis | Verdict |
|---|---|---|---|---|
| Bodyslam | 0.94 → 1.45 (f13) → 0.19 | 1.45 → 0.19 | −0.55 at peak (inverted) | ✓ exact |
| Powerbomb Pin | 0.86 → 1.65 (f22) → 0.52 | 1.65–1.73 → 0.19–0.52 | −0.28 at peak | ✓ |
| Kobashi Powerbomb | 0.86 → 1.73 (f27) → 0.21 | 1.65–1.73 → 0.19–0.52 | −0.19 at peak | ✓ |
| Tiger Driver | 0.86 → 1.63 (f30) → 0.15 | ~1.65 → 0.15 flat | −0.35 at peak | ✓ |
| Emerald Flowsion | 0.86 → 1.73 (f18) → 0.19 | 1.73 → 0.19 | −0.41 min (f64) vs −0.54 | ✓ ~ (see §6) |
| Mountain Bomb | 0.94 → 1.65 (f7) → 0.19 | 1.65 → 0.19 | −0.16 at peak | ✓ exact |
| Frog Splash (P1) | 1.96 → 2.62 (f7) → 0.97 | 1.96 → 2.62 → 0.97 | +0.29 min (head up — correct, see §6) | ✓ arc exact |

---

## 8. Eye-check sheets

In `work/v12-renders/` (workspace, not /tmp):

- **`german_pair_f0-21.png`** — German Suplex pair (P1 blue, P2 red, offset
  0.290 m), frames 0/5/10/16/21, side + front. **Reads as a German:**
  f0 waistlock (P1 behind, arms around, P2 leaning in, feet on floor);
  f5 lift (P2's feet leaving the floor); f10 mid-flip (P2 horizontal over
  P1); f16 bridge forming; f21 bridge pin (P1 arched, head on mat; P2
  upside-down draped over the bridge, head on the mat at y≈0.2, feet kicked
  up behind). P2 ends 0.17 m to the side (visible in the front view, does
  not break the read).
- **`bodyslam_pair.png`** — Bodyslam pair (offset 0.35 m), frames
  0/6/13/20/27. Reads as a bodyslam: clinch → lift → P2 inverted overhead
  (f13, pelvis 1.45 m) → flat on the mat (f20/f27) with P1 standing over him.
- **`stance.png`** — Stance clip (1A90), frames 0/6/12. Standing human,
  arms hanging, feet on the floor. Head 1.66 m (the G1 miss — a shallow
  crouch, see §6).

For comparison, the v1.1 German (`/tmp/german_v11/sheet.jpg`, ephemeral) reads
only in broad strokes with a visible lock-up gap and the receiver bent over
90°+ at f5; the Euler v1.2 German bent the receiver double at f0.

---

## 9. Deliverables

- **Converter:** `work/vpw2_to_bannon_v12.py` (~1400 lines; defaults are the
  validated config — `--verify` with no flags reproduces the gates above).
  Diagnostics helper: `work/diag_v12.py` (fast per-config gate numbers).
- **German pair (task-named):**
  `vpw2-clips-v12/chono/german_suplex__P1.json` (0x27E8, 22f, 0 R-repairs)
  and `german_suplex__P2.json` (0x27E9, 22f, 7 R-repairs, grapple offset
  0.2896 m in `_aki` meta).
- **Full proof set (37 clips):** `vpw2-clips-v12/{chono,kobashi,misawa,tenzan}/`
  — Chono 26 (Bodyslam, Camel Clutch chain, German `__base__` dupes of the
  task-named pair, Powerbomb Pin, STF chain), Kobashi 2 (Powerbomb),
  Misawa 6 (Emerald Flowsion, Frog Splash + pin landing, Tiger Driver),
  Tenzan 3 (Mountain Bomb attempt + base pair). Total 39 files (37 + the 2
  task-named German files, same content as the `__base__` versions).
- **Eye-check sheets:** `work/v12-renders/` (see §8).
- **This report:** `V12_VALIDATION.md`.

## 10. Note for the proof-render lane

v1.2 clips carry a per-key `"root": [x, z]` (world frame, metres). The
renderer **must add the per-key root to the pose pelvis** (world pelvis =
pose pelvis + root) and must **NOT** also apply a fixed receiver offset
(`--recv-offset 0` for v1.2 clips) — the offset is already baked into P2's
root start. The clip `_aki.root_note` says this in every file. The Blender
renderer (`work/render_clip_blender.py`) does not yet read the `root` field
and needs that wiring before the proof render, or the root motion (the
receiver travelling over the attacker) will not show.
