# Evidence: struggle lifts and botched lifts (2026-11-19)

Design and sources: [`docs/STRUGGLE_LIFT_RESEARCH.md`](../../STRUGGLE_LIFT_RESEARCH.md).

## 1. In-game harness (`tools/harness/lift_truth.cjs`)

**Setup.** One live match, STICK_UP lifting GOLEM. P2 is human-controlled with no input, so no AI interferes. The bell is rung through `BANNON_PHASE.ringBell()`.

**Fixture.** Each scenario resets both men with the engine's `resetForRound` and then sets the numbers the model reads:
- mass, through an instance `strikeMass()` override;
- the lifter's stamina and carried fatigue `MF`;
- the held man's poise and stamina, pinned every frame.

**Input.** Every lift is driven with **real keys** through the game's own key handler: G for the lockup, then W+J (Fallaway Slam position) to hoist. Nothing in the harness touches the lift itself.

**Readings.** Every number below comes from `window.BANNON_LIFTPHYS.log`, read off the live page.

**Run.** Headless Chrome 156.0.8078.47 with SwiftShader, `--remote` so the sparse checkout's assets are served at HEAD:

    node tools/harness/lift_truth.cjs --remote --chrome /usr/bin/google-chrome --out <dir>

**Column key** (model time, seconds):
- **sr**: strength-to-mass ratio.
- **stam / MF in**: lifter's stamina fraction and fatigue at the start.
- **resist**: the held man's resistance.
- **reach**: time to reach the hold.
- **ended**: when the lift ended, whether delivered (J) or botched.
- **h**: hoist height at the end.
- **maxL**: peak load relative to the available muscle.
- **maxTeeter**: peak lean, where 1.0 is the edge of the feet.

| scenario | lifter vs held | sr | stam / MF in | resist | outcome | reach (s) | ended (s) | h | maxL | maxTeeter | MF | stamina |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| clean | 110 vs 80 kg | 1.499 | 1 / 0 | 0.167 | **clean** | 1.008 | 2.417 | 1 | 0.496 | 0.077 | 0→0.065 | 448→430 |
| struggle | 100 vs 115 kg | 0.948 | 1 / 0 | 0.18 | **struggle** | 1.817 | 3.367 | 1 | 0.853 | 0.108 | 0→0.146 | 501→450 |
| botch | 100 vs 100 kg | 1.09 | 0.4 / 0.199 | 0 | **dropped** | — | 4.775 | 0.119 | 1.153 | 0.054 | 0.199→0.383 | 210→143 |
| crash | 120 vs 118 kg | 1.108 | 1 / 0 | 0.602 | **crash** | 1.85 | 3.758 | 1 | 0.878 | 1.004 | 0→0.163 | 501→444 |
| carry1 | 105 vs 112 kg | 1.022 | 1 / 0 | 0.18 | **struggle** | 1.358 | 2.683 | 1 | 0.751 | 0.094 | 0→0.106 | 501→463 |
| carry2 | 105 vs 112 kg | 1.022 | carried / 0.109 | 0.18 | **struggle** | 2.4 | 3.958 | 1 | 0.938 | 0.135 | 0.109→0.27 | 484→427 |
### What the table shows

- **Clean lift.** It reaches the hold at **1.01 s**, which is the position's authored `liftDur` of 1.0. Load stays at 0.50 and the teeter at 0.08, so a clean lift plays exactly as before.
- **Struggle lift.** It reaches the hold at **1.82 s**, 1.8× the authored time, with load 0.85. The hoist visibly grinds, and the strip shows `h` creeping from frame to frame.
- **Botched lift, gassed.** The lifter starts at 40% tank with fatigue 0.2 against a limp 100 kg man. Load passes 1.0, the hoist stalls and sinks, and he **drops him** at 4.78 s. Both men are released, the held man is ragdolled with the `botchRelease` impulse, and "BOTCH! HE DROPS HIM" is announced.
- **Botched lift, resisted.** A fresh 118 kg man fights the hold (resist 0.60). The lift reaches the hold at 1.85 s, but the balance pendulum leaves the feet (teeter 1.004 at 3.76 s), so **both go down**: the lifter takes a knockdown, the held man is ragdolled, and "BOTCH! THEY BOTH GO DOWN" is announced.
- **Exhaustion carries over** (carry1 → carry2). The same lift is repeated immediately, with no stamina or fatigue reset. MF goes 0 → 0.106 after the first lift, and the second starts at 0.109. Time to the hold rises from **1.36 s to 2.40 s** and peak load from **0.75 to 0.94**.
- **Stamina.** Every lift drains the tank, and harder lifts drain more.

**Caveat on stamina.** STICK_UP's live stamina reads above his `maxStamina` (about 501 of 450; a pre-existing buff), so "1.0" stamina is clamped to 1.

### Frame strips and clips

Each strip holds 8 evenly spaced frames, cropped around the two men. Every frame is captioned with the live model reading taken at that moment.

| Lift | Strip | Clip |
|---|---|---|
| Clean | `clean_strip.jpg` | `clean_clip.mp4` |
| Struggle | `struggle_strip.jpg` | `struggle_clip.mp4` |
| Botched (gassed → dropped) | `botch_strip.jpg` | `botch_clip.mp4` |
| Botched (resisted → crash) | `crash_strip.jpg` | `crash_clip.mp4` |
| Exhaustion carry-over | `carry1_strip.jpg`, `carry2_strip.jpg` | `carry1_clip.mp4`, `carry2_clip.mp4` |

The clips play one frame per screenshot, which is about 60 ms of game time, at 8 fps, so they run slower than real time.

**Honest limits of the frames:**
- They come from software rendering at low frame rate.
- The referee often stands between the camera and the lifter.
- At struggle levels the physics lean is small (teeter about 0.1, roughly 3 cm of head travel). The struggle reads mostly as a **slow grind**, with the hoist taking about twice as long.
- The large lean only shows near a crash (teeter past 0.5 in the crash strip, frame 14).

Raw numbers: `lift_truth.json`.

## 2. Native tests and parity

- `native_tests.txt`: `ctest` passes 11 of 11, and `test_combat` passes all checks, six of them new for lifts. Its `--trace` lines are the reference numbers.
- `lift_model_parity.json`: `tools/harness/lift_model_parity.cjs --bin <build>/test_combat` takes the model **out of `BANNON_v150.html`** and confirms the `.src.html` copy is byte-identical. It then runs the same six scenarios plus one `botchRelease`, and the verdict is **PARITY**.
  - All fields agree within 2e-3.
  - The collapse time differs by one 1/120 s step, because float and double cross the threshold one step apart.

**Build note.** This box has no system C++ compiler, so the tests were built with zig's clang (`python3 -m ziglang c++`) against libc++. That needed `CXXFLAGS="-include algorithm"`, because `bannon_rig.h` already uses `std::min/max` without including `<algorithm>`. That file is unchanged here.

## 3. Not verified here

- **Delivery playback rate.** Making `poseDeliver` follow a bound capture's own length is in the code, but this harness did not measure a delivery that had a capture bound.
- **`smoke.cjs`.** It was not run before and after, because it needs the full asset tree rather than a sparse checkout.
