# Bannon — VPW2 position-to-rig IK retarget (Lane D)

Date: 2026-11-23. Owner: mhvnsnt. Repo: mhvnsnt/Bannon.
Work dir: `~/workspace/bannon-clips-all/vpw2-retarget/`
Record: `~/workspace/bannon-clips-all/vpw2-ik.md` (this file).

## 0. Headline — honest first

**The retarget build exists, is proven headless through the anim-live
chain (53/53 checks), and NOTHING here plays in a live match yet.**
Walk, idle, run, jump, Superplex, Powerbomb Pin and Cross Armbar all
register in `ANIM_LIB` and fire attacker + receiver through
`Fighter.playAnimClip` headless. The clips are workspace files until
the merge route lands them (§6). Only the chop (4662) is live.

## 1. The inventory correction — what I verified, and the conflict

The parent's correction (2026-11-23) says the inventory lane found
VPW2 is **NOT 6,291 converted: 6,291 is the total bank; only 15 clips
are converted, 6,276 remain**. I built to that scope: the retarget's
inputs are exactly the 15 file_ids, plus 8 proof clips I converted
fresh with **v3.2 only** (permitted by the correction, §1.3). I did
**not** assume the full bank as input.

But the verification I ran before and after the correction turned up a
conflict the parent needs to see, because it changes what the 6,276
queue item actually is:

| Copy | Files | Converter label (full census) | Moonsault 2FDE spine pitch |
|---|---|---|---|
| `bannon-all-clips-100/vpw2-clips/` (the prior-lane 15) | 15 | v3.1 | constant −15.1…−15.5° — **no flip** |
| `bannon-vpw2-batch/clips/` | 6,292 (= 6,291 + 1 extra `VPW2_2C26_RECV.json`) | **v3.2: 6,291, v3.1: 1** (the extra RECV copy) | +48 → −175° — **flips** |
| `bannon-vpw2-land-staging/assets/moves/vpw2/clips/` | 6,291 | **v3.1: 6,291** | constant −15.1…−15.5° — **no flip** |

Evidence for the batch dir being v3.2 (not just a label): the batch
manifest (`vpw2-manifest.json`) says converter v3.2, total 6,291,
passed 6,291, failed 0, `done_by` lane2-v3.2 on all 6,291 records;
`verify-all.log` says "total 6291 passed 6291 failed 0 missing 0";
the flip test above (2FDE, 2FE3, 2FED, 2C25, 2C26 all flip in the
batch dir, none flip in the 15-clip dir or staging); `run_batch.py`
`--v32` re-decoded all clips including the 15. The staging dir is a
copy of the **lane-1 (v3.1)** output, not of the batch dir — it was
staged before the lane-2 v3.2 re-run and never re-copied.

**What this means:** the inventory lane's "15 of 6,291" counts only
the prior-lane 15-clip dir as converted and does not credit the batch
dir. On the evidence above, the batch dir **already holds a v3.2 run
over all 6,291** — so the 6,276 queue item (§7) may be a
**verify + re-stage job, not a re-conversion job**. I record the queue
exactly as the parent framed it, and I record the evidence that may
collapse it. Either way, the chunks already pushed from staging
(chunks 1–2) are **v3.1 files and must be re-pushed from the batch
dir** — see §6. The retarget itself refuses v3.1 inputs outright, so
nothing v3.1 can slip through it.

### 1.1 The 15 converted clips (the inventory lane's set)

Superplex 2C25 + receiver 2C26, Moonsault Press 2FDE, Shooting Star
Press 2FE3, Frog Splash 2FED, Springboard Dropkick 30D9, Springboard
Missile Dropkick 30DA, Springboard Kneel Kick 30DB, Springboard
Shoulder Attack 30DC, Sky High Springboard Missile Dropkick 30DD,
Springboard Tope Atomico 30DE, Springboard Walking Elbowdrop 30DF,
Springboard Leg Drop 30E0, Moonsault (Rope Rebound) 30E1, Rebound
Elbow 30E2. **Zero overlap with the pin/submission catalog** (12 pin
file_ids, 55 submission file_ids — checked by set intersection).

### 1.2 Where the 15 came from in this build

The prior-lane 15-clip dir copies are **v3.1** (proven by the flip
test), so the retarget takes the 15 file_ids from the **batch dir
(v3.2)** instead — same file_ids, correct converter. The retarget
gate enforces this: any input whose `_aki` converter label is not
v3.2 is refused. The staging dir is never used as input.

### 1.3 The 8 proof clips converted fresh (v3.2 only, never v3.1)

`convert_proof_v32.py` runs the exact lane-2 path
(`conv.load_clip` → `conv.fk_clip` → `conv.author_clip`) with the
exact lane-2 `verify()` gates, from the NPY bank
(`bannon-big-batch/vpw2/bank/clips/`, 6,291 NPYs intact). 8/8 pass.
Outputs in `proof-v32/` (+ `proof-v32-manifest.json`); nothing was
written into the batch dir.

| fid | Role | Frames | bone dev | min foot y | max rot jump |
|---|---|---|---|---|---|
| 1E9A | walk | 49 | 0.000105 | 0.0805 | 39.73° |
| 1A92 | idle | 10 | 0.000106 | 0.05 | 2.81° |
| 1AE1 | run | 27 | 0.000104 | 0.05 | 17.93° |
| 2015 | jump | 30 | 0.000110 | 0.091 | 40.08° |
| 245A | pin attacker (Powerbomb Pin) | 40 | 0.000114 | 0.05 | 46.05° |
| 245B | pin receiver (anim_id 1029) | 40 | 0.000096 | 0.05 | 72.77° |
| 2CA0 | sub attacker (Cross Armbar) | 29 | 0.000126 | 0.05 | 95.98° |
| 2CA1 | sub receiver (anim_id 3147) | 29 | 0.000103 | 0.05 | 41.48° |

Note: these rot-jump numbers differ from the batch manifest's (e.g.
245A 46.05° here vs 170.51° there) because `run_batch.verify()` was
tightened after the manifest was written (ch2 now checked only on the
FK-consumed joints). Both pass the ≤180° gate.

### 1.4 Candidates rejected during selection (measured, not assumed)

- **2011 (first run pick, loops file): REJECTED as a run.** v3.2 FK
  shows feet at 1.95 m and a pelvis ch2 sweep of 82.6° — it is a
  **flip**, not a run. The NPY scan classified it "run-loop" from OM
  travel alone, which cannot tell a run from a flip. Also rejected
  the same way: 1D37 (126.9°), 1D3A (75.2°), 2012–2018 (82.6°),
  2044 (87.2°), 1B27/1C2A/2024 (272.5°).
- **1F33 (top walk by OM path): REJECTED.** Pelvis drops to 0.41 m —
  a crouch/fall, not a walk.
- **1E9C: REJECTED.** Pelvis rises to 1.88 m — a jump/climb.
- **1C48 / 1C51 / 1C38 (walk-scan score 6/6 on staging): REJECTED.**
  ch2 sweeps 199.7° / 164.5° / 278.8° — flips the v3.1 staging scan
  could not see. This is why selection was re-done on v3.2.
- **1A94 (idle candidate): REJECTED.** Feet hover at y 0.295–0.31 m —
  a frozen airborne frame, not an idle.
- **2015 (run-loop candidate, closure 11.7): RECLASSIFIED as a jump.**
  Feet rise to 1.25 m, single airborne arc, pelvis 0.94→1.09 m. Kept
  as the airborne-travel proof case, not as a run.

## 2. Design — `vpw2_ik_retarget.py` v1.0.0

Input: v3.2 clip `{dur, keys:[{t, pose:{18 joints}}]}` (metres,
pelvis x/z always 0 — OM-x/z dropped at conversion).
Output: `{format:'bannon-vpw2-retarget v1.0.0', file_id, dur, fps:60,
frames, joints:[18], keys:[{t, root:[x,z], pose:{18}}], rootMotion,
floorRepair, verification}`. The pose is **in-place**
(root-relative); the root rides alongside as data.

**Joints: 18, not 19.** `POSE_JOINTS` from the converter, confirmed
against the engine (`BANNON_v150.animlive.html` JOINTS/REST): pelvis,
spineLow, spineMid, chest, neck, head, shL, shR, elL, elR, haL, haR,
hipL, hipR, knL, knR, ftL, ftR. The engine's 27-joint rig derives
clav/scap/faTw/wr/ank at runtime; the clip authors the 18.

### 2.1 Root motion — foot-plant / treadmill inversion, derived from joint positions only

The stance foot is by definition fixed in world space, so the root
moves opposite to it: `root(t) = A − f_stance(t)`, anchor `A` re-set
at each stance switch so the root is continuous (no teleport).
Per-frame root step clamps at 0.06 m (3.6 m/s @60). Root Y is always
0 — vertical stays in the pose (pelvis height is clip-authored, never
solved). The in-place pose = input pose minus root x/z on **every**
joint, so bone lengths are unchanged by construction.

Three iterations happened in this lane; all three are in the record
because the failure modes are the lesson:

1. **v1 — height + slowest foot, no belt.** The walk's floaty feet
   (never below 0.08 m) let a forward-swinging foot win the tiebreak:
   root reversed, 13/49 frames hit the step clamp, net 0.03 m.
2. **v2 — per-phase belt.** Each stance phase picked its own slide
   direction, so the walk's recovery phase dragged the root back:
   net 0.16 m vs 1.37 m total.
3. **v3 (shipped) — weighted global belt + sticky-stance guard.**
   Belt = sign of Σ over low feet of `(0.15 − y)·vx` (contact
   confidence weights the floor-hugging stance foot over the
   skimming swing foot — this is what rescues the run 1AE1, whose
   swing stays inside the 0.15 m band and cancels an unweighted
   median to ~0). Stance = a low foot (y ≤ 0.15 m) sliding with the
   belt; the stance is **held only while its foot stays low AND keeps
   sliding with the belt** — if it rises (toe-off) or reverses into a
   swing, the stance ends. The previous run's bug was the missing
   second half: stance stuck on R for 25 frames while both feet
   swung forward (net 0.25 m vs 1.39 m total); the trace proved it.

Why the 0.15 m contact band, not the converter floor (0.05 m): v3.2
feet in a real walk never touch 0.05 — 1E9A's feet skim at
0.081–0.15 m, because the 1-DOF hinge FK under-articulates the legs.
A 0.08 threshold saw zero stance frames in the walk.

**What foot-plant cannot recover (stated, not hidden):**
- **Yaw.** No heading signal survives in v3.2 positions (OM-x/z was
  the heading carrier and it was dropped). Locomotion plays facing
  clip-forward; engine steering supplies yaw. Note the bank does not
  share one forward axis: the walk runs toward +X, the run toward −X.
- **Airborne travel.** When no foot is in the contact band the root
  holds. A moonsault crosses the ring in the air; the feet never see
  it. Aerial clips retarget to root 0.0 m — they play in place.
- **Run flight phase.** The run's root is conservative (see §4).

### 2.2 Knee floor repair — 2-bone IK, legs only

The v3.2 converter plants sub-floor **feet** but knees can still sit
below the mat in grounded clips (lying receiver: knee −0.28 m with
the foot planted). Where a knee is below y = 0.02 while its foot is
planted, the knee is re-solved with the converter's own
`_two_bone_knee` (same thigh/shin lengths, same FK pole), rotating
the pole toward +Y until the solved knee clears the floor. If no pole
angle clears it, the frame is left as-is and counted unrepairable —
never silently moved. Only sub-floor knees are touched; every other
joint keeps its FK position exactly. Worst post-repair bone deviation
across all 23 clips: **0.000132 m**.

### 2.3 VECTOR_MODE — 'root', and why (stated, not flipped silently)

The anim-live shim uses **'root'**; the cutscene lane measured
**'hips'** better for a lying receiver. This build stays on **'root'**:
(a) the only proven playback path (anim-live) is root-mode — flipping
would require re-proving the whole chain; (b) locomotion **must**
move the group — a walking fighter's world translation cannot live
on the hips bone; (c) the lying receiver's clip-authored pelvis
**height** is preserved anyway, because root Y is 0 and pelvis Y
stays in the pose — the height the cutscene lane cared about was
never in the root to begin with. The conflict stays open for a future
A/B; it is not flipped silently.

### 2.4 Paired clips — same-slot only, receiver root discarded

Receiver identification: VPW2 attacker file_id N (named), receiver
N+1 (unnamed, same frame count in all three proven pairs — and the
already-proven Superplex pair 2C25/2C26). **ID adjacency alone does
not pair anything**: the pair-contact check (attacker hands to
receiver torso centroid < 0.50 m during the hold, both clips played
from the same origin) is what evidences a pair. A pair that fails it
is refused, never paired by adjacency. The receiver's root motion is
computed the same way but **never applied to placement** — the
receiver group is placed by the same-slot slot transform (0,0,0 at
origin, the pair was authored in one space), applied **once** per
fire. Vertical is never solved — the clips' own mat level is
authoritative. `vector` is never posed (tear fix); J_Root is never
posed.

### 2.5 Refusal rules (fail-closed, never fake)

- Input converter label is not v3.2 → refuse (v3.1 is wrong for flips).
- Joint set is not the 18-joint rig, or any value non-finite → refuse.
- Input bone deviation vs REST > 0.001 m → refuse.
- Post-repair bone deviation > 0.0015 m, or any knee frame
  unrepairable → refuse. **0 refusals across the 23-clip run.**
- Unknown move, missing file, tampered clip (`vector_posed` /
  `j_root_posed`), file_id mismatch → adapter refuses (see §5).

## 3. Proof results — retarget (Python, 23/23, 0 refused)

`retarget-manifest.json` is the machine record. Per-clip numbers:

| fid | Role | f | Root total / net (m) | Axis | Speed (m/s) | Airborne | Clamps | fwd/back | Knee in→out (m) | Repaired | Bone dev (m) | Closure* (m) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1E9A | walk | 49 | 0.8274 / 0.8254 | +X | 1.013 | 26f | 6 | 19/0 | 0.474→0.474 | 0 | 0.000105 | 0.0278 |
| 1A92 | idle | 10 | 0.0 / 0.0 | none | 0.0 | 0f | 0 | 0/0 | 0.456→0.456 | 0 | 0.000106 | 0.0002 |
| 1AE1 | run | 27 | 0.4057 / 0.4000 | −X | 0.901 | 7f | 2 | 15/2 | 0.367→0.367 | 0 | 0.000104 | 0.1333 |
| 2015 | jump | 30 | 0.1800 / 0.1784 | +X | 0.360 | 25f | 3 | 4/0 | 0.502→0.502 | 0 | 0.000110 | 0.0348 |
| 245A | pin att | 40 | 0.3533 / 0.3533 | −X | 0.530 | 25f | 3 | 11/2 | 0.325→0.325 | 0 | 0.000114 | 0.5202 |
| 245B | pin recv | 40 | 0.2389 / 0.2389 | +X | 0.358 | 35f | 3 | 4/0 | 0.449→0.449 | 0 | 0.000096 | 0.8902 |
| 2CA0 | sub att | 29 | 0.3605 / 0.3103 | −X | 0.746 | 15f | 4 | 10/0 | −0.122→0.058 | 4 | 0.000126 | 0.9426 |
| 2CA1 | sub recv | 29 | 0.0 / 0.0 | none | 0.0 | 29f | 0 | 0/0 | −0.045→0.041 | 9 | 0.000103 | 0.2164 |
| 2C25 | superplex att | 40 | 0.0 / 0.0 | none | 0.0 | 40f | 0 | 0/0 | 0.095→0.095 | 0 | 0.000107 | 1.8132 |
| 2C26 | superplex recv | 45 | 0.0 / 0.0 | none | 0.0 | 45f | 0 | 0/0 | −0.084→0.044 | 4 | 0.000109 | 1.5248 |
| 2FDE | moonsault | 14 | 0.0 / 0.0 | none | 0.0 | 14f | 0 | 0/0 | 1.420→1.420 | 0 | 0.000117 | 0.7053 |
| 2FE3 | shooting star | 13 | 0.0 / 0.0 | none | 0.0 | 13f | 0 | 0/0 | 1.533→1.533 | 0 | 0.000105 | 0.5763 |
| 2FED | frog splash | 15 | 0.0 / 0.0 | none | 0.0 | 15f | 0 | 0/0 | 0.943→0.943 | 0 | 0.000104 | 0.8699 |
| 30D9 | springboard dropkick | 46 | 0.2624 / 0.2609 | +X | 0.342 | 37f | 4 | 5/1 | −0.316→0.037 | 6 | 0.000132 | 0.7849 |
| 30DA | springboard missile | 35 | 0.0224 / 0.0224 | +X | 0.038 | 31f | 0 | 1/0 | 0.430→0.430 | 0 | 0.000132 | 0.7886 |
| 30DB | springboard knee | 36 | 0.3868 / 0.3803 | +X | 0.645 | 23f | 5 | 8/1 | −0.048→0.027 | 2 | 0.000132 | 0.8005 |
| 30DC | springboard shoulder | 22 | 0.0558 / 0.0558 | −X | 0.152 | 17f | 0 | 2/0 | 0.157→0.157 | 0 | 0.000101 | 0.9827 |
| 30DD | springboard missile 2 | 37 | 0.0224 / 0.0224 | +X | 0.036 | 33f | 0 | 1/0 | 0.430→0.430 | 0 | 0.000132 | 0.7886 |
| 30DE | springboard tope | 24 | 0.0166 / 0.0166 | +X | 0.042 | 18f | 0 | 2/0 | 0.150→0.150 | 0 | 0.000103 | 0.8374 |
| 30DF | springboard elbowdrop | 116 | 0.2528 / 0.2527 | +X | 0.131 | 107f | 0 | 6/0 | 0.007→0.094 | 1 | 0.000113 | 0.4775 |
| 30E0 | springboard leg drop | 37 | 0.2224 / 0.2161 | +X | 0.361 | 27f | 3 | 5/0 | −0.213→0.035 | 5 | 0.000109 | 0.8654 |
| 30E1 | moonsault (rebound) | 21 | 0.0600 / 0.0600 | −X | 0.171 | 19f | 1 | 1/0 | 0.186→0.186 | 0 | 0.000096 | 0.8609 |
| 30E2 | rebound elbow | 22 | 0.1573 / 0.1564 | −X | 0.429 | 15f | 1 | 4/1 | 0.051→0.051 | 0 | 0.000097 | 1.0633 |

\* Closure = mean joint distance, first vs last **input** pose. It is
a loop gate only for loop roles (walk 0.028 m, idle 0.0002 m, run
0.133 m, jump 0.035 m). One-shot moves legitimately end in a
different pose (Superplex 1.81 m); that is not a failure.

Pair-contact checks (attacker hands → receiver torso centroid, origin
placement, threshold 0.50 m):

| Pair | Min distance | Frame | Frames equal | Contact |
|---|---|---|---|---|
| Superplex 2C25 + 2C26 | 0.074 m | f28 | No (40 vs 45) | **Yes** |
| Powerbomb Pin 245A + 245B | 0.054 m | f38 | Yes (40/40) | **Yes** |
| Cross Armbar 2CA0 + 2CA1 | 0.177 m | f6 | Yes (29/29) | **Yes** |

The Superplex receiver runs 5 frames longer than the attacker — the
adapter plays both clips to their own lengths; the receiver's tail is
real data, not padding.

## 4. Which clips play, which don't, and why

**Play through the retarget (proven headless, §5):**
- **Walk 1E9A — PASS.** Monotonic root +X, 0.83 m over 49f,
  1.01 m/s, 19 forward steps / 0 backward, loop closes at 0.028 m.
  The 6 clamped steps (long trailing step slides >0.06 m/frame)
  cost a little travel (hand-estimate 0.92 m vs derived 0.83 m).
- **Idle 1A92 — PASS.** Root exactly 0.0 m, closure 0.0002 m. The
  stance clip is the idle.
- **Run 1AE1 — BOUNDED PASS.** Gait cycles, root monotonic (−X,
  0.41 m, 15 forward / 2 backward), loop closes at 0.133 m — but
  **0.90 m/s is jog speed, not run speed**. The flight phase carries
  travel the feet cannot see, so foot-plant under-recovers it. The
  clip plays correctly as a run *cycle*; the engine must drive the
  fighter at the run speed while looping it (standard game
  treatment). Loop-speed calibration from stride geometry is owed
  (see §8). The 0.133 m loop closure will also pop slightly on
  repeat unless the engine crossfades (playAnimClip's fadeIn 0.06
  exists for this).
- **Jump 2015 — PASS as a jump.** Root 0.18 m, mostly airborne
  (25/30f) — the takeoff step is recovered, the flight is held.
- **Powerbomb Pin 245A + 245B — PASS, paired.** Contact 0.054 m @f38.
- **Cross Armbar 2CA0 + 2CA1 — PASS, paired.** Contact 0.177 m @f6.
  Knee repairs did real work here (attacker −0.122→0.058 m,
  receiver −0.045→0.041 m).
- **Superplex 2C25 + 2C26 — PASS, paired.** Contact 0.074 m @f28.
- **Springboards (30D9–30E2) — PASS as clips, partial root.** The
  run-up is recovered (30D9 0.26 m, 30DB 0.39 m); the rope/air part
  holds at root 0. They play; they do not travel through the air.

**Do not play (correctly, by design):**
- **Aerials (2FDE moonsault, 2FE3 shooting star, 2FED frog splash,
  2C25 superplex attacker) — root 0.0 m, airborne every frame.**
  Nothing is invented for them: a moonsault crosses the ring in the
  air and foot-plant cannot see it. They register and play **in
  place** through the chain; their travel needs the airborne-travel
  follow-up (§8), not a faked root.
- **No clip was refused.** 23/23 retargeted, 0 refusals. The v3.1
  inputs were never fed to the retarget at all (the gate would have
  refused them).

## 5. Proof — anim-live chain (headless, 53/53)

`test_vpw2_retarget_chain.cjs` (node vm, stubbed window / THREE /
fetch reading the staged retargeted JSONs). Run it with
`node test_vpw2_retarget_chain.cjs`. Result: **53 PASS, 0 FAIL.**

- Adapter loads; VECTOR_MODE is root.
- `registerAll()`: 7 moves attempted, 7 registered, 0 refused;
  ANIM_LIB holds **10 VPW2 entries** (7 moves + 3 receivers).
- Every built clip: exactly **18 tracks**, no vector/J_Root track.
- Root-motion totals match the Python manifest exactly
  (walk 0.8274 m, run 0.4057 m, pin-att 0.3533 m, sub-att 0.3605 m).
- Fire walk: `playAnimClip` called with `VPW2_vpw2-walk-1e9a`,
  loop:true; `applyRootMotion` moves the fighter group to the final
  root (0.824, 0, −0.0474).
- Fire pin: attacker + receiver both played, slot applied exactly
  once, receiver group at slot origin.
- Fire sub: attacker + receiver both played, slot exactly once.
- Fire superplex: attacker + receiver both played.
- Fire idle / run: ok, loop:true.
- Fire unknown move: refused, never faked, nothing played.
- Tampered clip (`vector_posed`): refused by `buildThreeClip`.
- Status reports `live:false` (honest — not deployed yet).

The adapter (`BANNON_VPW2_RETARGET.html`) builds a THREE clip with
18 joint **position** tracks only; root motion travels as data and is
applied to the fighter **group** by `applyRootMotion()`; if a fighter
has no group, the pose still plays and the missing root application
is recorded — the clip is never faked onto a bone. It loads
retargeted clips only; it never converts and never touches v3.1.

## 6. Landing plan

**One line:** land the retarget script + adapter + 23 retargeted proof
clips as a small follow-up push after Bucket B, and re-stage the
6,291 v3.2 batch files over the stale v3.1 staging dir (re-pushing
chunks 1–2) before any further VPW2 binary push.

Files (workspace → repo path):
- `vpw2_ik_retarget.py` + `convert_proof_v32.py` →
  `tools/bricks-2k26/vpw2-retarget/` (small, connector-safe)
- `BANNON_VPW2_RETARGET.html` → `tools/bricks-2k26/anim-live/`
  (alongside the anim-live shim; spliced into the engine by the
  merge machine with the anim-live splice step)
- `retargeted/VPW2_*.retarget.json` (23 files, 596 KB) →
  `assets/moves/vpw2/retargeted/` (small, connector-safe)
- `proof-v32/VPW2_*.json` (8 files, 200 KB) → kept as the
  v3.2 proof inputs alongside the retargeted outputs (or folded into
  the batch dir by the merge machine — do not push twice)
- `retarget-manifest.json` + this record → docs, with the push
- `test_vpw2_retarget_chain.cjs` → `tools/bricks-2k26/vpw2-retarget/`

Order: **Bucket C, then Bucket B (incl. model_sources.json), then
this follow-up, workflow file LAST** (the established order). This
lane pushes nothing itself — no repo writes, no merges.

**Blocking correction before landing:** the staging dir
(`bannon-vpw2-land-staging/`) is v3.1, and chunks 1–2 were pushed
from it. Before any further VPW2 binary push, the merge machine must
re-copy `bannon-vpw2-batch/clips/` (v3.2) over staging and re-push
chunks 1–2. Landing v3.1 binaries would put the known flip bug
(moonsault does not flip) into the repo. The retarget is immune
(it refuses v3.1), but the binaries would not be.

Full retargeted set (6,291 clips, ~109 MB retargeted JSONs) is **not**
pushed through the connector. It is generated on the merge machine
(oracle-bannon runner) by running `vpw2_ik_retarget.py` over the
staged v3.2 clips as a build step — the script is ~22 KB, the inputs
are already staged. That keeps the connector pushes small and the
derivation reproducible.

## 7. The remaining 6,276 — queue item (as instructed)

**Queue: convert the remaining 6,276 VPW2 clips with converter v3.2.**
What it needs: the v3.2 converter run over the rest of the bank —
`bannon-vpw2-batch/run_batch.py --v32` (already exists; it re-decodes
all clips incl. the 15 with the ch2 pitch fix, stance 1A92, same
verify gates as §1.3), reading the NPY bank
(`bannon-big-batch/vpw2/bank/clips/`, 6,291 NPYs, intact) and writing
`bannon-vpw2-batch/clips/` + `vpw2-manifest.json`. Then the retarget
(`vpw2_ik_retarget.py`, same run as §3) over the full set, then
re-stage + land per §6. **Do not use v3.1, ever** — it is wrong for
flip moves (moonsault spine pitch constant −15° vs v3.2 +48→−175°).

**Evidence note (read before running it):** the batch dir already
holds what that run would produce — 6,291/6,291 files labelled v3.2,
manifest 6,291 passed / 0 failed, flip test positive on 2FDE/2FE3/
2FED/2C25/2C26 (§1). The queue's first step should therefore be a
**file-by-file verification pass** (label census + flip-spot-checks +
the existing verify gates) over `bannon-vpw2-batch/clips/`, not a
blind 6,276-clip re-conversion. If the verification confirms the
batch dir, the queue collapses to re-staging (§6) + the full-set
retarget run. If it does not, run `--v32` as above. Either way the
inventory lane's "15 converted" count should be reconciled against
the batch-dir evidence in the same pass — the two lanes currently
disagree, and the disagreement is a fact, not a typo.

## 8. What Story Mode pin/submission needs after this

The pin/sub clips are unblocked at the retarget layer, but they are
not done. In order:

1. **Per-pair contact verification for all 12 pin + 55 submission
   file_ids** — the N+1 receiver rule is a hypothesis per pair until
   the contact check (§2.4) evidences it. This lane proved 2 of 67
   pairs (Powerbomb Pin, Cross Armbar). The rest need the same check
   run over the catalogued IDs in `vpw2-pin-submission.json`
   (retarget the attacker + N+1 receiver, contact < 0.50 m or
   refuse the pair — never pair by adjacency alone).
2. **Hold loops.** Submissions do not end at the entry clip: e.g.
   Cross Armbar's hold loop is 2CA2 (`<armbar loop?>`, 12f, anim_id
   3148) — entry 2CA0 → hold loop 2CA2, looped until the finish.
   Hold loops need identifying + retargeting per submission
   (the loop clip follows the same N+2 pattern in the one case
   checked; verify, don't assume).
3. **Struggle-out brick (owner order, 2026-11-23 08:28–08:29 EST).**
   No automatic delivery, EVER: a pin/submission hold lasts until
   the PLAYER delivers via ZONE or the opponent struggles out. The
   held fighter hits/kicks the carrier while struggling (their hands
   are free; the carrier's hands are occupied). The grapple-deliver
   brick lands WITH the struggle-out brick, not before it. The pin
   clips must end by ZONE delivery or struggle-out — never a timer.
   Nothing in this lane adds auto-delivery, a timer, or a fake
   finish.
4. **Airborne travel** for dives/flips (§2.1, §4): the moonsault,
   shooting star and frog splash play in place today. Their travel
   needs OM-x/z recovery or authored arcs — a separate lane, not a
   faked root.
5. **Locomotion loop-speed calibration:** the run cycle plays at a
   conservative 0.90 m/s foot-plant root (§4). The engine's loop
   speed for walk/run should be set from stride geometry / in-game
   tuning so the feet don't slide; the walk (1.01 m/s) is the
   calibrated reference.
6. **Live proof** (same as every other lane): splice the adapter
   with the anim-live splice step on the merge machine, deploy, and
   run the phone check — walk in the arena, fire the pin and the
   armbar, watch attacker + receiver. Headless is not live.
