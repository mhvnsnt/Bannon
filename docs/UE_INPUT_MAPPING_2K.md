# UE input mapping — the 2K26 controls in Unreal (Lane A)

How the 2K26 control scheme lands in the UE5.8 build: the Enhanced Input
actions (built in C++ by `ABannonPlayerController`, so the game works before
any `.uasset` exists), the timing windows behind them, the mobile virtual
gamepad, and the GAS ability map. Plain language throughout — Mars reads
these files.

Sources: Mars's own controls spec (`docs/controls_and_mechanics_spec.md` —
the mobile virtual gamepad, the modifier button, the 5+5 slots, the spirit
meters, the stun/daze gauges, the reversal prompt); the 2K teardown
(`research_notes/wwe2k-moveset-ui-teardown-2026-11-18/report.md` — the
two-meter system, the 19 paybacks, reversals by attack type); the web
build's measured reversal numbers (`BANNON_v150.html`, v154 —
`window.__tryReversal` / `__stunMash`).

## 1. The actions (Enhanced Input)

All 22 actions live in `ABannonPlayerController` (`EBannonInputAction`),
built at runtime in `BuildDefaultInputAssets`. The neutral context is
`IMC_Bannon_Default` (priority 0); the carry context is `IMC_Bannon_Carry`
(priority 1, pushed while holding an opponent — the face buttons release
the carried opponent instead of striking/grappling).

| Action | Gamepad | Keyboard | What it does |
|---|---|---|---|
| Move | Left stick | WASD | Move (camera-relative). Push past the edge = run. |
| Run | Left trigger | Left Shift | Run / sprint. |
| StrikeLight | X | J | Quick strikes. Direction on the stick changes the strike. |
| StrikeHeavy | A | K | Hard strikes. |
| Grapple | B | L | Lock up; on a downed opponent = pin attempt. |
| DodgeReversal | Y | I / Space | Tap = reverse an incoming attack. Hold = block. |
| Modifier | Right trigger | Left Control | Held while pressing a face button (see below). |
| Signature | RT + X | Ctrl + J | Signature (needs a full signature meter). |
| Finisher | RT + A | Ctrl + K | Finisher (needs 1 finisher stock). |
| Submission | RT + B | Ctrl + L | Lock in a hold instead of a pin/throw. |
| Payback | RT + Y | Ctrl + I | Fire the primary payback. |
| TauntCrowd | D-pad Left/Right | Arrow Left/Right | Crowd taunt (cycles the 4 crowd taunts). |
| TauntOpponent | D-pad Down | Arrow Down | Opponent taunt (cycles the 4 opponent taunts). |
| TauntWakeup | D-pad Up | Arrow Up | Wake-up taunt (cycles the 4 wake-up taunts). |
| TauntFavorite | RT + any D-pad | Ctrl + any arrow | The 5th (Favorite) taunt. |
| Interact | LB | E | Contextual: pick up a weapon, climb the ropes/turnbuckle. |
| TargetCycle | R3 | T | Cycle focus in multi-man matches. |
| Pause | Start | Escape | Pause menu (A selects, B resumes). |
| ReleaseSlam/Drop/Throw/Toss | A/B/X/Y while carrying | K/L/J/I | Release the carried opponent. |

**The modifier contract (read this before writing a handler).** Signature /
Finisher / Submission / Payback are CHORDED Enhanced Input actions — they
only fire while Modifier is held. But pressing X with RT held fires BOTH
StrikeLight and Signature, because both mappings match the key. There is
no engine-side suppression of the plain action. Handlers MUST check
`IsModifierHeld()` and ignore the plain action while the modifier is held.
That check is the contract.

**Mobile (the virtual gamepad).** The touch layout from Mars's spec is a
UMG task (Phase 2, see `Config/DefaultInput.ini`): a floating left-thumb
joystick (drag past the edge = sprint), the four-button diamond bottom
right (X light / A heavy / B grapple / Y reverse), the glowing Modifier
toggle above Heavy Strike, a small contextual Interact button above the
cluster, taunts as swipes on the center-top of the screen (up = wake-up,
left/right = crowd, down = opponent), a Target icon top-center, and a
button that hides/shows the whole gamepad UI. The touch buttons must feed
the SAME `EBannonInputAction` values — the game never knows whether the
press came from glass or a pad.

## 2. Timing windows (the numbers, and where they came from)

Implemented in `BannonCombatTiming.h` (`BannonTiming` namespace) and
`UBannonReversalManager::TryReversal`.

**Reversals** — 2K's rule: press the button matching the attack type
(light / heavy / grab) inside the window. The window is the web build's
measured rule: attack phase 0.06 → 0.06 + 0.36 × counterWindow (the
persona multiplier; neutral 1.0), max range 1.9 m. A mistimed press locks
reversals out for 1.1 s; a success starts a 2.4 s cooldown. A success
stumbles the attacker, costs him 28 poise, gives the defender +16
momentum, and freezes the action for 0.07 s (hitstop). The Y-button prompt
flashes over the defender's head while the window is open
(`IsReversalPromptShowing`). The Perfect tier — the first 0.12 of the
window pays +8 bonus momentum — is Bannon's extension on the web rule,
switchable with `bUsePerfectTier`. The AI reads a slightly tighter window
(phase 0.10–0.40) and rolls 0.05 + 0.06 × stamina per tick, same as the
web build.

**Chain grapples** — the back-and-forth lock-up at the start of a match.
Transition window 0.5 s. TUNABLE_DEFAULT — no source number exists yet;
the first playtest sets it.

**Combos** — 0.35 s to press the next hit of a chain. TUNABLE_DEFAULT.

**Stun / daze** — a yellow circle gauge over a stunned fighter's head
drains over 3 s; each button tap shaves 0.14 s off it; LB gets the
fighter up once it is empty. Daze is the purple gauge, lasts 2× as long,
and leaves the fighter groggy longer (the 2× is a TUNABLE_DEFAULT —
Mars said "longer", not how much).

## 3. The two-meter system (2K26)

Implemented in `UBannonTwoMeterComponent` (BannonEngine, attach to the
fighter). Two independent meters with different inputs:

- **Signature meter (0–100).** Fills by landing moves and reversing
  (power-scaled: a light jab feeds it slowly, a heavy slam feeds it fast)
  and by taunting (+6 per taunt). It fills **50% faster** than the
  finisher meter (Mars's rule). Full meter = a Signature is available.
- **Finisher meter (0–3 stocks).** Fills at the baseline rate; each full
  100 earns a stock. **Landing a Signature fills one finisher stock**
  (Mars's rule). Spend 1 stock for a Finisher, all 3 at once for the
  Super Finisher (2K25's flow, kept under 2K26's 5+5 slots).
- **Paybacks.** Two equipped, one primary, switchable mid-match
  (`SwitchPrimaryPayback`). Ready when the Special meter (here: the
  signature meter) passes Vitality — 2K's rule from the manual. Each
  payback has a trigger condition (`CanFirePayback`): Resiliency needs a
  pin/submission/elimination in progress, Iron Jaw needs stun, Adrenaline
  Rush needs downed, Dirty Breaker needs an incoming attack, Move Thief
  needs a stored opponent finisher, the close-range ones (Low Blow,
  Poison Mist, Power of the Punch, Fireball, Soul Siphon, Powder) need
  the opponent close.

## 4. The GAS ability map (the seam, not the implementation)

Lyra's matrix classifies the AbilitySystem as ADAPT: GAS becomes the
DELIVERY mechanism for moves, and Bannon's native combat laws stay the
authority — an ability calls the laws, never reimplements them. This lane
does not write GAS abilities (no `GameplayAbilities` module dependency in
any `Build.cs` yet — the plugin is enabled in `Bannon.uproject` so the
feature can land). What it writes is the seam: the delegates a GAS
ability binds, and the functions it calls.

| GAS ability (to be authored) | Binds to | Calls | Law it drives |
|---|---|---|---|
| GA_Bannon_StrikeLight | StrikeLight input | moveset slot `stand_light_*` | `bannon_strike.h` |
| GA_Bannon_StrikeHeavy | StrikeHeavy input | moveset slot `stand_heavy_*` | `bannon_strike.h` |
| GA_Bannon_Grapple | Grapple input | moveset slot `grapple_*` + grapple scene | `bannon_grapple.h` |
| GA_Bannon_Reversal | DodgeReversal input | `UBannonReversalManager::TryReversal` | `bannon_grapple.h` (leverage) |
| GA_Bannon_Signature | `OnSignatureReady` | `UseSignature` + sig slot move | `bannon_strike/grapple.h` |
| GA_Bannon_Finisher | `OnFinisherReady` | `UseFinisher` + fin slot move | `bannon_strike/grapple.h` |
| GA_Bannon_SuperFinisher | `OnFinisherReady` (3 stocks) | `UseSuperFinisher` | `bannon_strike/grapple.h` |
| GA_Bannon_Submission | Submission input | `UBannonSubmissionManager::InitiateSubmission` | `bannon_grapple.h` (hold) |
| GA_Bannon_Payback | `OnPaybackReady` | `UsePayback` + payback effect | per-payback (see §3) |
| GA_Bannon_Taunt | Taunt inputs | `UBannonTauntManager::ExecuteTaunt` + `AddTauntMomentum` | — |
| GA_Bannon_ChainWrestling | match start | `UBannonChainWrestlingManager::StartChainWrestling` | `bannon_grapple.h` |

Attributes (the GAS AttributeSet, when authored): HP / Poise / Stamina
from the native laws (MAX_HP 10000, MAX_STAMINA 440, DMG_SCALE 8), plus
SignatureMeter / FinisherStocks / Momentum mirroring the component. The
component stays the runtime source of truth for the meters until the
AttributeSet exists — do not run both.

## Verification state

`STRUCTURALLY_VERIFIED`. The actions, chords and bindings follow the
existing `ABannonPlayerController` patterns (same MakeAction / MapKey /
BindAction shape); the timing numbers are measured from the web build or
quoted from Mars's spec, and every number without a source is marked
TUNABLE_DEFAULT. Nothing has been compiled and no input has been pressed
— the first UE machine run proves the chords fire and the windows feel
right.
