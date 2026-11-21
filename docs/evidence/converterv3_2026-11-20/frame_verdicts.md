# Frame verdicts — converter v3 capture (Oracle VM, 2026-11-20)

Capture: `capture_converterv3.cjs`, run on the Oracle VM 2026-11-20.
DONE shots=66 failed=0. BANNON vs VIPER, real rigged GLBs, phase-posed
(6 phases per move: 0, 0.2, 0.4, 0.6, 0.8, 1.0). Every frame eyeballed.
Frames: `~/workspace/bannon-upgrade-converterv3/evidence/` (66 PNGs).

Bar for PASS: no torso fold/inversion at any phase; the move must LOOK
like the real wrestling move. Rope tangles are the known PR #152
regression (ropefix lane owns it) — judged folds, not ropes; tangles
noted where visible.

## Round 1 — v3 (as regenerated 2026-11-20)

| Move | Verdict | Notes |
|---|---|---|
| clothesline | PASS | Upright at every phase; swing, contact (f03), receiver down (f05). v2's 61% fold gone. |
| clothesline-from-hell | PASS | Running entry; contact f03 reads as a running clothesline; attacker never folds. Receiver stays standing (generic SPEAR recv is a stand-in, not a matched RECV — same as v2 capture). |
| lariat | PASS | Tie-up, wind-up, contact f03, v3 RECV falls BACKWARD correctly (v2's folded forward). Rope tangle visible f04/f05. |
| flying-lariat | PASS | f03 deep crouch is the launch load (torso upright, not folded); f04 airborne, body extended — reads as a flying lariat. Rope tangle throughout. |
| big-boot | **FAIL** | Torso fixed (no fold) BUT the kick is missing: foot peaks 0.33 m (ankle height) vs v2's 1.18 m. Frames show BANNON standing in front of VIPER with no boot. Cause: v3's hip hinge subtracts the pelvis yaw (−57° pivot in this move) from the thigh's pitch channel, collapsing the hip hinge from −79° to −22°. See "v3.1 fix" below. |
| running-knee | PASS | f03: knee visibly up into VIPER's gut, VIPER bent over it; torso upright throughout. v2's horizontal-at-0.2 gone. (Pelvis yaw is small in this straight run, so the hip bug doesn't bite here.) |
| downward-elbow | PASS | Elbow strike reads clearly (f03); upright throughout. v2's worst pitch (153°) gone. |
| elbow-drop | PASS | Wind-up, leap (f02), impact on downed opponent (f03 — forward bend is the move, head stays above chest, no inversion), rise. |
| straight-punch | PASS | Punch extends (f02) and retracts cleanly; upright throughout. v2's folded-double recovery gone. |
| spinning-elbow | PASS | The spin reads as a spin: body rotates (f01–f02), elbow whips around and connects (f03, VIPER's head snaps back). No fold. The move v2 could never do now works. |
| back-elbow | PASS | Twist reads as a twist; back elbow connects f03; no fold. |

Round 1: 10/11 PASS, 1 FAIL (big-boot — leg, not torso).

## The v3.1 fix (hip hinges must not subtract pelvis yaw)

Diagnosis (bank data, Big Boot 3AC5 frame 14): the pelvis yaw delta is
−57.3° (the attacker pivots into the kick). v3's hip hinge =
(thigh − pelvis) − stance = −21.6°; the true thigh pitch (raw − stance)
is −78.9°. The pelvis channel is a YAW; the thigh channel is a PITCH —
subtracting a yaw from a pitch is a category error. Same-axis rule:
subtract the parent's rotation only when parent and child channels are
the same kind (torso yaw←yaw ✓, distal pitch←pitch ✓, arm yaw←yaw ✓,
hip pitch←yaw ✗). Fix: proximal LEG hinges (UpperLeftLeg,
UpperRightLeg) use raw − stance (v2 formula); everything else keeps v3
relativization. Arms stay relativized: the arm channel tracks the torso
yaw (corr 0.95 with UpperBody in the clothesline) and all 6 arm-heavy
moves read correctly under v3 — including the full-spin Spinning Elbow,
which would break the arm if the channel were pitch-like.

## Round 2 — v3.1 (2026-11-20, 66 frames, DONE shots=66 failed=0)

All 11 moves re-shot with the v3.1 clips (the hip change touches
every clip's legs); every frame eyeballed. Frames in
`evidence/round2/`. **11/11 PASS.**

| Move | Verdict | Notes |
|---|---|---|
| clothesline | PASS | No fold. v3.1 reveals the clip's leap (pelvis airborne 3 keys): reads as a running/leaping clothesline; contact f03, receiver down f05. |
| clothesline-from-hell | PASS | No fold. Running clothesline reads clearly, leap visible f02, contact f03. Rope tangle f05. |
| lariat | PASS | No fold. Contact reads; v3.1 RECV falls backward correctly. RECV reacts a touch early at f01 (stagger in the wind-up) — reads as bracing, not a defect. |
| flying-lariat | PASS | No fold. f03 deep crouch is the launch load (upright); f04 airborne, extended — reads as a flying lariat. |
| big-boot | PASS | **Fixed.** f03: leaping boot, leg extended into VIPER, VIPER recoiling; torso upright, no fold. Foot 0.80 m (mid-height — a boot to the gut/chest, not the face; face height would need the pivot channels, still unused). |
| running-knee | PASS | No fold. Reads BETTER than round 1: knee 1.03 m, f03 knee buried in VIPER's gut, VIPER bent double over it. |
| downward-elbow | PASS | No fold. Reads as a leaping/flying elbow smash — the bank clip is airborne 10/20 keys; v3.1's legs show the leap instead of hiding it. f05 ends mid-air (the 0.33 s clip ends before the landing; the game blends to stance after). |
| elbow-drop | PASS | No fold. Leap (f01), impact on downed opponent (f03 — bend is the move, no inversion), rise. |
| straight-punch | PASS | No fold. Punch extends (f02) and retracts cleanly. Rope tangle late in the run. |
| spinning-elbow | PASS | No fold. Spin reads as a spin; elbow connects f03. v3.1 legs add a small hop to the spin (the clip's content). |
| back-elbow | PASS | No fold. Twist reads as a twist; back elbow connects f03. v3.1 legs show the pivot footwork (f01–f02). |

Round 2: 11/11 PASS. The v3.1 hip fix not only restored the Big Boot
— it made every move's footwork read better (leaps, pivot steps, and
the running knee's drive all visible now). The round-1 "grounded"
look of several moves was the v3.0 artifact (damped hips hiding the
clips' real airborne phases); the clips genuinely contain those leaps
(pelvis/feet metrics identical in v3.0 and v3.1 — the pelvis ride is
unchanged, only the legs now follow it).
