# Struggle lifts and botched lifts — research and design (BANNON_LIFTPHYS)

Owner, 2026-11-19: *"Struggle lives, struggle lives and botch lives would be good cause we have real physics and like real like exertion and exhaustion … We can research those deeply … do it by research and by how I'm asking."*

**What this is.** A lift is no longer pass/fail. Whether a lift is clean, a struggle, or a botch now comes from the lifter's strength, mass, stamina and carried-over fatigue against the held man's mass and resistance. That result plays out through a muscle model and a balance model. There is no timing minigame and no button reading; owner vetoes are respected: A=Slam / B=Drop / X=Throw / Y=Toss is untouched, reversal stays on dodge, and every change is additive.

Code:
- **Web:** `BANNON_v150.html` / `.src.html`. The `BANNON_LIFTPHYS` block sits after `BANNON_IMPACT`, and the model lives between the `BANNON_LIFTPHYS_MODEL` markers.
- **Native, mirrored number for number:**
  - `native/include/bannon_solvers.h`: fatigue, Hill hoist rate, target load, resistance.
  - `native/include/bannon_grapple.h`: `liftStep`, the balance pendulum and the outcome.
  - `native/include/bannon_weapon.h`: `botchRelease`.
  - `native/tests/test_combat.cpp`: six new checks plus `--trace`.
- **Parity:** `tools/harness/lift_model_parity.cjs`. **In-game proof:** `tools/harness/lift_truth.cjs`. Evidence is in `docs/evidence/struggle_botch_lifts_2026-11-19/`.

## Sources

"Fetched" means the page was downloaded on 2026-11-19 and the quoted phrase was found in it; the sha256 is of the fetched bytes. "Search" means the page refused automated fetches (HTTP 403), so the content was confirmed through search-engine snippets only.

### North stars (what the owner pointed at)

| Source | Status | What it says that we used |
|---|---|---|
| Neckbreaker, Steam page — https://store.steampowered.com/app/3083730/Neckbreaker_Visceral_Pro_Wrestling/ | fetched, sha256 `647ba177…196d` | "Power through with extra strength, or feel the overexertion as you struggle to lift your opponent"; "active-ragdoll physics engine". The struggle is strength vs. load and plays out through physics. |
| Neckbreaker teaser — https://www.youtube.com/watch?v=G5rpSqNauIs | fetched, sha256 `07e6d77b…6396` | Same description text. |
| Neckbreaker coverage, Game\*Spark — https://www.gamespark.jp/article/2024/07/17/143285.html | fetched, sha256 `10860fc5…066b` | Coverage of the same physics/overexertion pitch. |
| Neckbreaker teaser thread — https://www.reddit.com/r/WWEGames/comments/1e4navi/ | search | Developer's own post about the physics wrestling prototype. |
| Ultra Violence Pro Wrestling preview, DailyDDT — https://dailyddt.com/2021/09/24/ultra-violence-video-game-preview/ | fetched, sha256 `02e6eaa2…0de06` | Reversal meter, combo scoring, a developer from the Arkham series. **No public lift, stamina or botch mechanics.** |
| UVPW developer interview, Fightful — https://www.fightful.com/wrestling/ultra-violence-wrestling-game-developer-provides-update-game/ | fetched, sha256 `c15f8e36…ad81` | Create-a-ring, light tubes, barbed wire. Again, nothing public on lifting. |

### Lift rules in shipped wrestling games (public guides and manuals)

| Source | Status | What it says |
|---|---|---|
| WWE 2K25 attributes guide, Game Rant — https://gamerant.com/wwe-2k25-how-change-superstar-rating/ | fetched, sha256 `df2798a0…84e5` | "Strength determines how effective a wrestler is at lifting Super Heavyweights". |
| WWE 2K25 Simulation vs Arcade weight restrictions — https://babangita.hatenablog.com/entry/2025/03/09/114757 | fetched, sha256 `2d8f80cb…db84` | Weight-class lift restrictions are a Simulation-mode setting and are off in Arcade. |
| r/WWE2K25 weight detection — https://www.reddit.com/r/WWE2K25/comments/1q4szn5/what_is_this_for/ | search | With weight detection on, a lift the lifter can't do is replaced by a strike or hold rather than played. |
| r/WWEGames weight classes — https://www.reddit.com/r/WWEGames/comments/1jqm5ge/difference_between_weight_classes/ ; r/WWE2K24 — https://www.reddit.com/r/WWE2K24/comments/1f6kie3/ | search | Weight class gates which lifts are allowed. |
| Casual Pro Wrestling manual, Attributes & Stats (Wayback 20260520093659) — https://web.archive.org/web/20260520093659/http://casualprowrestling.com/manual/gameplay/stats/ | fetched, sha256 `8dbb07ca…b3b` | "a formula considering the wrestler's Strength and the opponent's Weight is used to determine how much Energy this costs and how fast the opponent is lifted. If the Strength or Energy is too low for lifting a heavy opponent, the maneuver may be botched"; "When a move is botched, all involved wrestlers immediately ragdoll." |

**What we took from them:** the WWE 2K approach is a weight-class gate, so a lift is either allowed or swapped out. That is the existing `BANNON_LIFT_CHECK` behaviour, and it is what the owner wants to move past. The Casual Pro Wrestling approach is the closest shipped match to the request. Strength vs. weight sets both the **energy cost** and the **lift speed**, low strength or energy causes a **botch**, and a botch **ragdolls everyone involved**. All four of those properties are built here, from a muscle model rather than a formula.

### Physics: muscles, fatigue, balance

| Source | Status | Used for |
|---|---|---|
| Frey-Law, Looft, Heitsman (2012), *A three-compartment muscle fatigue model accurately predicts joint-specific maximum endurance times*, J Biomech — https://pmc.ncbi.nlm.nih.gov/articles/PMC3397684/ | fetched, full text sha256 `6582c315…7579` | Compartments MR/MA/MF, controller gains LD = LR = 10, and **F = 0.00970, R = 0.00091** (Table 1, "General"). Fatigue builds about 10× faster than it recovers, which is why **exhaustion carries over** between lifts. |
| Xia & Frey-Law (2008), *A theoretical approach for modeling peripheral muscle fatigue and recovery* — https://doi.org/10.1016/j.jbiomech.2008.07.013 | landing page only | The original three-compartment formulation. |
| Hill (1938), the force–velocity relation — https://doi.org/10.1098/rspb.1938.0050 | unverified (403) | The hoist rate falls as load nears what the muscles can give (k = 0.25). The relation is textbook; the page itself was not fetched. |
| Yin, Loken, van de Panne (2007), *SIMBICON* — https://www.cs.ubc.ca/~van/papers/2007-siggraph-simbicon.pdf | fetched, sha256 `7856d939…51b8` | PD balance feedback, θd = θd0 + cd·d + cv·v, applied to the lifter+load centre of mass. |
| Bergamin et al. (2019), *DReCon*, Ubisoft La Forge — https://static-wordpress.akamaized.net/montreal.ubisoft.com/wp-content/uploads/2019/11/13214229/DReCon.pdf | fetched, sha256 `aee8a67b…2a54` | PD targets over an authored motion: the authored hoist stays and physics sets how it plays. |
| Naughty Dog, *Physics Animation in Uncharted 4* (GDC 2017) — https://www.naughtydog.com/blog/naughty_dog_gdc_2017 | fetched, sha256 `dbcc9587…a118` | Keep the animation and let physics perturb it on top, which is how the physics teeter is layered over the existing sine teeter. |
| NaturalMotion Euphoria (archive) — https://web.archive.org/web/20100711084646/http://www.naturalmotion.com/euphoria.htm ; balance parameters in FiveM's `EuphoriaHelpers.cs` — https://raw.githubusercontent.com/citizenfx/fivem/8a2d502a/code/client/clrcore/External/EuphoriaHelpers.cs | fetched | `balanceAbortThreshold`: when balance is lost beyond a threshold, the controller gives up and the body falls. That is our **crash** outcome. |
| Hof, Gazendam, Sinke (2005), *The condition for dynamic stability* — https://doi.org/10.1016/j.jbiomech.2004.03.025 | landing page only | Centre of mass over the base of support: once it leaves the feet, he can't stay up. |

## The model (identical in C++ and JS; constants in `bannon_solvers.h` / `bannon_grapple.h`)

1. **Target load.** Define `TL = 0.62·(1 + 0.45·resist) / (sr·(0.72 + 0.28·stam))`.
   - `sr = mA·(0.55 + 0.9·str)/mV` uses the same strength-to-mass parity as `BANNON_REACH.liftCheck`.
   - `resist = 0.6·poise·(0.35 + 0.65·stam_held) + 0.4·mash`, and it is 0 if the held man is out.
2. **Muscles (Xia/Frey-Law).**
   - Motor units move between resting, active and fatigued with the published gains and rates.
   - Game time is compressed **6×** (`TC = 6`). This is a tuning choice, because a real fatigue curve takes minutes and a match lift takes seconds.
   - Load is `L = TL / available`, where `available = MR + MA`. As fatigue builds, available shrinks and L rises.
3. **Hoist (Hill).**
   - The hoist rate is `(1 − L)/(1 + L/k)` with k = 0.25.
   - It is normalised so that any L ≤ 0.60 plays at the **authored** speed, so a clean lift looks exactly as before.
   - The rate reaches 0 at L = 1, and above that the body sinks (×1.6).
4. **Balance (SIMBICON-style PD).**
   - The lifter and his load are modelled as an inverted pendulum on each axis, with KP = 2.2 and KD = 1.4.
   - The corrective push is limited by his feet: half-foot 0.13 m fore/aft and half-stance 0.17 m side to side. A strained lifter gets less of it (`spare = clamp((1−L)/0.4, 0.35, 1)`).
   - The held man's resistance and the load's height drive the disturbance.
   - `teeter` is the lean over the edge of the feet, from 0 to 1.
5. **Outcomes.**

   | Outcome | When it happens | What happens in game |
   |---|---|---|
   | **Clean** | Reaches the hold without crossing the struggle thresholds | Normal lift |
   | **Struggle** | Reaches the hold, but maxL > 0.65 or teeter > 0.35 along the way | Slow grind, knees and spine sink, and the physics lean shows |
   | **Crash** (Euphoria abort) | teeter > 1 | Both men go down; the held man is ragdolled with `botchRelease` impulses |
   | **Collapse** | Above half height, with L ≥ 1.25 or 0.6 s of overload | His legs give out |
   | **Dropped** | Peak above 0.3, then back under 0.12 | He loses the load |
   | **Stall** | Never breaks him off the mat (1.5 s at overload) | Back to the lockup ("HE CAN'T GET HIM UP!") |

6. **Exertion costs the tank.**
   - Stamina drains at 16/s × MA (MAX_STAMINA 440).
   - Passive regen is suspended while a man is held up.
   - Fatigue (MF) persists on the fighter (`f._exert`) and recovers at R, so the second heavy lift in a row is visibly harder.

## How it plugs into what exists

- **Hoist timing.** During stage 2, `stateTime` and `_liftMinT` follow the model's hoist height (`h·liftDur`). The victim's pose keys on the attacker's `stateTime`, so it follows automatically.
  - The restored sine teeter reads a real-time clock (`_teeterClock`), so its rhythm is unchanged.
  - The old `speedF` fatigue slowdown no longer controls stage 2.
- **Physics teeter.** It is added on top of the sine teeter in `poseGrab` (gain 0.30 m at the edge of the feet), plus the knee and spine grind. The camera shakes when teeter > 0.7.
- **`BANNON_LIFT_CHECK`.** While the physics model is on, it no longer refuses lifts: the lift is attempted and physics decides. The old verdict is still computed and stored in `BANNON_LIFTPHYS.gates` for comparison.
- **The old down-beat collapse** in `poseGrab` (`willFail`) stands down while a physics lift is running. It still runs when `BANNON_LIFTPHYS.enabled = false`.
- **Carry gate.** `execGrappleMove` moves to the carry when the body is actually up (`whenHoisted`) instead of on a fixed timer. A clean lift reaches the hold on the authored clock, so its timing is unchanged. There is a 12 s safety ceiling.
- **GRAB-cycling.** The player can't skip a hoist that is still grinding.
- **Delivery playback rate.** When a delivery capture is bound, `poseDeliver`'s act window and the held man's capture phase now come from the capture's own duration (clamped to 0.45–2.2 s) instead of a fixed 0.66 s. With no capture bound, it is 0.66 s as before.
- **Kill switch.** Set `window.BANNON_LIFTPHYS.enabled = false` to restore the previous behaviour everywhere.

## Not modelled (yet)

- **Stepping recovery** (capture point: taking a step to save balance). A lifter who would crash can't step out of it yet.
- **Per-move lift profiles** beyond the existing `liftDur`, for example a military press vs. a fireman's carry.
- **UVPW lift behaviour:** nothing has been shown publicly, so there is nothing to compare against.
