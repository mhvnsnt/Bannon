## FRAME VERDICTS — v2 harness frames, eyeballed 2026-11-20

Capture run 24 (Oracle VM, `capture_easymoves24.log`): **93/93 frames,
0 failed.** BANNON vs VIPER, both `mapped: 19` (real rigged GLB bodies),
`gameState: fight` throughout. Frames:
`~/workspace/bannon-upgrade-easymoves-stage/frames/` (v2);
`frames-v1/` holds the complete v1 set (93 frames, run 23). All 93 v2
frames were eyeballed via 16 per-move contact sheets (`sheets/*.png`) +
full frames for the close calls (uppercut-f03, straight-punch-f04,
running-knee-f01/f03, clothesline-from-hell-f02).

### Headline: v2 does NOT fix the torso folds

The v2 frames show the SAME folded attackers as the v1 frames
(spot-checked clothesline-f01 v1 vs v2: identical horizontal attacker).
The fold is IN THE CLIP DATA, not the render: the converter's fixed
Z-hinges turn yaw-dominant motion (arm swings, spins) into forward
pitch, and v2's fixes (pelvis ride, leg IK) do not touch the hinges.
Per-key posture stats on the SHIPPED v2 clips (fold = head below
chest − 0.05 m; worst pitch = max torso lean from upright):

| Clip | Fold keys | Worst pitch |
|---|---|---|
| AKI_CLOTHESLINE_P1 | 19/31 (61%) | 139° |
| AKI_CLOTHESLINE_FROM_HELL_P1 | 8/21 (38%) | 82° |
| AKI_LARIAT_P1 | 18/34 (53%) | 108° |
| AKI_FLYING_LARIAT_P1 | 8/32 (25%) | 102° |
| AKI_BIG_BOOT | 12/23 (52%) | 104° |
| AKI_DOWNWARD_ELBOW | 6/20 (30%) | 153° |
| AKI_JAB | 2/11 (18%) | 76° |
| AKI_STRAIGHT_PUNCH | 3/9 (33%) | 70° |
| AKI_HOOK_PUNCH | 1/14 (7%) | 46° |
| AKI_UPPERCUT | 7/16 (44%) | 73° |
| AKI_RUNNING_KNEE_STRIKE_P1 | 17/25 (68%) | 144° |
| AKI_FALLAWAY_SLAM_P1 (throw) | 4/37 (11%) | 49° |
| AKI_DIVING_ELBOW_P1 (dive) | 5/57 (9%) | 103° |
| AKI_ELBOW_DROP_P1 (ground) | 26/40 (65%) | 146° |
| AKI_TIE_UP_P1 | 0/6 | 24° |

(The DIAG proves the render is faithful: at clothesline-f01 BANNON's
joint pelvis reads 0.94 m standing — and the model shows him horizontal
at that height, exactly what the folded clip data says. The models
follow the clips; the clips are what fold.)

**Do NOT re-bind the failing strikes on v2 expecting a fix — the folds
persist in v2.** A yaw-capable converter (v3) is the fix; until then the
failing moves stay unbound.

### Verdicts (16 moves)

| Move | Verdict | Why (frames) |
|---|---|---|
| Clothesline | FAIL | Attacker horizontal/inverted f01/f02/f04/f05 — a tumbling body, not a clothesline. Receiver sell reads (kneels, then down). |
| Clothesline from Hell | FAIL | Attacker flat on the mat at f02 (phase 0.4 — should be leaping), horizontal through contact; no visible clothesline arm. |
| Lariat | FAIL | Both fighters horizontal mid-air f01/f02; no lariat shape at contact. |
| Flying Lariat | FAIL | Attacker inverted at contact f04/f05 (legs over head). Takeoff reads; flight/contact is a flip. |
| Big Boot | FAIL | Attacker horizontal/inverted f03–f05. The boot reads at f02 only; the whole second half is a tumble. |
| Fallaway Slam | PASS | Clinch, lift, throw-back, both down — reads correctly throughout. (Framing loose at f04/f05 — capture quirk, not a move defect.) |
| Running Knee Strike | FAIL | Attacker horizontal already at phase 0.2 (should still be running). Knee reads at contact f03–f04, but the approach is a tumble. |
| Diving Elbow | PASS | Leap → fly → impact → land reads as a diving elbow throughout. Horizontal flight is legitimate for a dive. |
| Downward Elbow | FAIL | Attacker backflips through the air f02–f05 (worst pitch 153°). The Roaring Elbow substitute fails too — no working Roaring Elbow in this batch. |
| Elbow Drop | FAIL | Attacker inverted at f01; no clean elbow-down contact pose. |
| Jab | BORDERLINE-ship | Lunging jab reads; deep forward lean (peak +76°) but no inversion, no airborne. |
| Straight Punch | FAIL | Folded double at recovery f04 (head at knees). |
| Hook Punch | PASS | Clean hook throughout; the cleanest punch in the batch. |
| Uppercut | BORDERLINE-ship | Crouch → rise → punch-up reads at contact; recovery stumbles back (f03); 140° torso swing noted. Fold count (44%) is inflated by the crouch. |
| Tie Up | PASS | Clean collar-and-elbow lockup, all 3 phases. Cleanest clip in the batch (fold 0/6). |
| Rebound Powerbomb | PASS (clip-level) | P1 PowerbombWhip motion reads as a powerbomb lift — proves the map fix (no more "Climbing A Rope"). Receiver was idle (no recv staged), so the two-man read is unverified. |

Tally: **5 PASS, 2 BORDERLINE-ship, 9 FAIL.**

Receivers: Clothesline RECV falls without flipping (fold 0/31 — a
knockdown sell, reads); Lariat RECV folds as the thrown man (legitimate,
but tangled with the attacker's fold in the frames); Fallaway RECV is
thrown behind and lands flat (reads); Running Knee RECV stays upright
(minimal sell visible); Tie Up RECV holds the lockup (reads).

The 7 v2 verification flags (1-frame leg-IK knee excursions) were NOT
visible in any sampled frame — no knee defect shows in the 93 frames,
consistent with the engine's Spring3 absorbing a 1-frame excursion at
full speed. Not a ship-blocker.

Harness note: the ring ropes zigzag wildly in many frames (lariat
f03–f05, fallaway, elbow-drop, tie-up) — a rope-physics reaction to the
posed bodies, not a move defect, but it muddies several frames.

### Consequence for PR #156

As pushed, PR #156 ships the folded clips for the 9 FAIL moves with
their bindings live. The failing moves need their bindings removed (or
the clips replaced when a yaw-capable converter lands) before this
branch is the thing players see — the follow-up fix-up is a separate
commit on this branch, sequenced by the coordinator (another agent was
already working on rebinding in the local workdir when these verdicts
were written — see the successor-lane note at the top of this doc).

<!-- END FRAME VERDICTS -->
