# REPORT — Real 2K26 suplex renders (Bannon vs Viper + Neville vs Ronye)

Date: 2026-11-28 (encode 12:58–12:59 UTC; frames complete 12:52 UTC)
Workdir: `~/workspace/_bannon-2k26-render-20261127/`
Videos staged to: `mhvnsnt/Bannon` `docs/evidence/anim-proof/` (PR — DO NOT MERGE without Real's call)

## 1. Frame counts — VERIFIED ON DISK (renders-complete)

| Half | Frames | Expected |
|---|---|---|
| 4022_bv (Bannon vs Viper) | 601 | 601 |
| 4022_nr (Neville vs Ronye) | 601 | 601 |
| 55256_080_wide | 108 | 108 |
| 55256_080_tight | 108 | 108 |
| 55256_100_wide | 418 | 418 |
| 55256_100_tight | 418 | 418 |
| 55257_025_wide | 287 | 287 |
| 55257_025_tight | 287 | 287 |
| **Total** | **2,828** | **2,828** |

(Note: the hook brief's "2,830 total" is off by 2 — the 8 halves sum to 2,828.)

PNG-completeness re-scan: 2,828/2,828 PNGs valid signature + IEND trailer, no sequence
gaps (f0000…f0600 / f0107 / f0417 / f0286), 0 bad. All 8 halves complete.

## 2. Encodes — `./encode.sh all` (exit 0)

SBS 1920x540, h264, 60fps, yuv420p. ffprobe-verified every mp4:

| Video | Duration | mp4 size | gif size (960x270, 30fps) |
|---|---|---|---|
| bannon-vs-viper-2k26-real.mp4 | 10.017s | 2,684,243 B | 15,514,748 B |
| bannon-vs-viper-2k26-real-55256-080.mp4 | 1.800s | 380,802 B | 1,784,428 B |
| bannon-vs-viper-2k26-real-55256-100.mp4 | 6.967s | 1,792,106 B | 8,713,420 B |
| bannon-vs-viper-2k26-real-55257-025.mp4 | 4.783s | 1,295,990 B | 6,419,437 B |

All 4 mp4s: h264, 1920x540, r_frame_rate 60/1. All 4 gifs: valid GIF89a 960x270.

SHA256:
- bannon-vs-viper-2k26-real.mp4 af4e737bdd79e86749131127f439e9ab11a9d0c83c14367aa00b87efa4364658
- bannon-vs-viper-2k26-real.gif ba18ecf711449154e0eb306623700f589dcf5bb089528ebf8e108643eaa74d4d
- bannon-vs-viper-2k26-real-55256-080.mp4 72796a64bd9c629916fe633728697066dc7654741bbd72a2df7ec8b45e9c59b6
- bannon-vs-viper-2k26-real-55256-080.gif 4c0d2e269f33a23fb8341e20193823a40fbce97e892924d7db59469fa704c4e6
- bannon-vs-viper-2k26-real-55256-100.mp4 0e95886bbc3c27a71a1e48e65bfe054871fdaca7900b0b2ecd67d1e297539916
- bannon-vs-viper-2k26-real-55256-100.gif c6faf5cbd133d1e9215801d2595a56901608bae00b908b471bb8233ff4579e36
- bannon-vs-viper-2k26-real-55257-025.mp4 e904820aeeb6b88c5e6cc8a253544b5a82dc8946a87c7996b324bf95543e14e0
- bannon-vs-viper-2k26-real-55257-025.gif 469cf2723332425fac8a44adf725b94506e0ad3883b62350a3f1d8cb43f30505

## 3. Grip summaries — HONEST NUMBERS (bar: hands ≤0.15 m from receiver waist)

Grip = attacker wrist → receiver waist (hips/spine midpoint), per frame, in Blender.
Wide and tight CSVs are identical per clip (same pose data, different cameras).

| Video | Frames | min_m: best / median / mean / max | Frames ≤0.15 m |
|---|---|---|---|
| 4022 (Bannon vs Viper + Neville vs Ronye) | 601 | 0.226 / 0.750 / 0.823 / 1.350 | **0 / 601 (0%)** |
| 55256_080 | 108 | 0.423 / 0.675 / 0.703 / 1.364 | **0 / 108 (0%)** |
| 55256_100 | 418 | 0.468 / 0.962 / 0.951 / 1.548 | **0 / 418 (0%)** |
| 55257_025 | 287 | 0.319 / 1.694 / 1.463 / 1.920 | **0 / 287 (0%)** |

080 beats (matches earlier measurement): t=0 L 1.324 / R 1.567; t=1.0 L 0.660 / R 0.855;
t=1.78 L 0.673 / R 0.936. Closest approach 0.423 m — ~3x the 0.15 m bar.
4022 best frame is f272 at 0.226 m — still 1.5x the bar.
025 is the worst: median 1.694 m — the bodies spend most of the clip ~1.7 m apart.

**THE GRIP NEVER CLOSES IN ANY VIDEO. Not one frame of 2,828 meets the 0.15 m bar.
Do not soften this: the raw 2K26 pair data, FK-retargeted with no contact IK, does not
hold a waistlock in any of these four clips.**

## 4. Own-eyes beat checks (waistlock / lift / bridge / pin)

Viewed wide-half frames at 4 beats per video + the 4022 tight half at the same beats.
Driver works: clean meshes, no fins/holes, poses read as wrestlers, models recognizable.
Grey void, no ring/turnbuckle, in every shot.

- **4022 (10.0s, the real 2K26 clip):** t=0 bodies apart, Viper already diagonal/falling;
  t=2.0 waistlock-ish, Bannon behind Viper but arms at his sides, no visible grip;
  t=5.0 the lift shape reads — Viper horizontal over Bannon's shoulders — but Bannon's
  hands are not on Viper's waist; t=9.5 pin is unreadable, Viper mostly out of frame.
  Framing cuts heads/feet at beats. Tight half (Neville vs Ronye): same lift shape at
  t=5.0, same gap; heads cut off at t=0 and t=9.5 — tight cam is too close.
- **080 (1.8s):** reads as a ground tangle / pin attempt, NOT a standing suplex — no
  waistlock, no lift, no bridge. Bannon crouched over Viper on the ground, arms out to
  the sides, not wrapped. Pair small in frame (~30% height).
- **100 (7.0s):** first half a ground tangle; second half the two men stand facing each
  other ~0.5 m apart, arms at their sides — no contact, no suplex at all.
- **025 (4.8s):** worst of the four — the bodies NEVER touch. Two men moving
  independently, 1–2 m apart at every beat; ends with Bannon leaning/falling one way
  and Viper on the ground the other way.

## 5. Verdict

The renders are honest proof of the raw data, not a finished presentation. The 4022
clip has the suplex SHAPE (the lift at t≈5s reads), but no clip holds the grip — hands
float 0.23–1.9 m off the waist — and 025/100 don't even read as suplexes. This is the
diagnosis already on record: FK copies angles, not hand positions; the pair relationship
was broken by converting attacker/receiver separately with a static offset and no
per-frame contact solving. Next step is the pair-system + contact-IK work (Bannon #631
wiring lane / AUDIT.md §6 P0), plus a tight-camera pull-back re-render if these videos
are ever shown as presentation. The videos as rendered should be shown to Real WITH
these numbers, not as a success.

## 6. Completion history

- Renders finished 2026-11-28 ~12:52 UTC (025_tight 287/287 last). Nurses exited cleanly
  ("ALL PAIRS DONE" / "ALL HALVES COMPLETE"); no relaunch needed in this run.
- Earlier in the run: VM restarts #18–#21, two wedged-Blender kills (poll_schedule_timeout
  signature), quota-wall flicker — all recovered, 0 frames lost, 0 re-renders of finished
  frames. Full log in CHECKPOINT.md.
