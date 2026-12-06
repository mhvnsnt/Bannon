# WR3D + WR2D Android — SWF code extraction report

**Date:** 2026-12-05. **Task:** get the game code out of the two Android APKs
without Steam. Both APKs verified (SHA-256 matched) before this work.

## 0. Sources

| Game | APK | Version | Package |
|---|---|---|---|
| Wrestling Revolution 3D | `Wrestling_Revolution_3D_1.750.64.apk` (146,624,460 B) | 1.750.64 (code 1750064) | `air.WR3DFree` |
| Wrestling Revolution 2D | `Wrestling_Revolution_2.150.64.apk` (147,142,090 B) | 2.150.64 | `air.WRCareer` |

Both are **Adobe AIR** (not Unity). Game code is SWF/ActionScript, not a
Managed DLL.

## 1. SWF inventory

### WR3D — 33 SWFs
| SWF | Size | What it is |
|---|---|---|
| `assets/Game.swf` | 10,693,075 B | **The whole game.** CWS (zlib), SWF v51, ~12.57 MB decompressed. 393 AS3 scripts. |
| `assets/META-INF/AIR/extensions/*/library.swf` | 1,069–16,464 B each (32 files) | ANE stubs — NOT game code. 6 extensions: `com.AdobeAir.Yodo1Mas` (4), `com.distriqt.Core` (6), `com.distriqt.InAppBilling` (6), `com.distriqt.playservices.Base` (6), `com.google.android.play` (6), `com.newpixel.air.nativeextensions.SongPicker` (4). |

### WR2D — 29 SWFs
| SWF | Size | What it is |
|---|---|---|
| `assets/Wrestling Revolution.swf` | 27,295,752 B | **The whole game.** CWS, SWF v51, ~28.95 MB decompressed. 761 AS3 scripts. The 2D sprite frames are embedded in this SWF. |
| `assets/META-INF/AIR/extensions/*/library.swf` | 1,069–16,464 B each (28 files) | ANE stubs — same 5 extensions as WR3D minus SongPicker. |

## 2. Decompiler

**JPEXS Free Flash Decompiler 26.6.0** (`ffdec`), installed this session:
`~/workspace/mdickie-android-pulls/tools/ffdec_26.6.0/ffdec.jar`
(Java 21 JRE installed via apt, `default-jre-headless`).

- `ffdec -export script` — WR3D: **393/393 scripts OK**, WR2D: **761/761
  scripts OK**. Zero decompilation-failure markers (the only "failed" hits
  are billing handler names like `PRODUCTS_FAILED`).
- Decompiled source:
  - WR3D: `~/workspace/mdickie-android-pulls/wr3d/decompiled/` (7.6 MB)
  - WR2D: `~/workspace/mdickie-android-pulls/wr2d/decompiled/` (7.3 MB)

## 3. Code structure — everything lives in one class

There are no `Wrestler` / `Move` / `Match` classes. All game logic is frame
scripts in the document class:

- WR3D: `Game_fla.MainTimeline` — 5,489,569 B, **137,515 lines, 790
  functions** (29 frame functions + 761 named functions).
- WR2D: `WrestlingRevolution_fla.MainTimeline` — 4,479,455 B, **110,144
  lines, 599 functions** (32 frame functions + 567 named functions).

The other scripts are asset/symbol classes (sounds, UI clips, fonts) and, in
WR3D, the **Flare3D** 3D-engine library (`flare.core.*`, `flare.physics.*`,
`flare.materials.*` — the 3D renderer, physics and skinning the game sits on).

State is parallel arrays indexed by wrestler slot (`cyc`): `pAnim[]`,
`pAnimTim[]`, `pAnimFrame[]`, `pAnimSeq[][]`, `pStat[][5]`, `pChar[]`,
`pGrappling[]`, `pGrappler[]`, `pReverse[]`, `pSpecial[]`, `pHeat[]`,
`pPlatform[]`, `pX[]`/`pY[]`/`pZ[]`, `pRunUp[]`, `pStance[]`, `pHealth[]`,
`pDizzy[]`, `pBlind[]`, `pHolding[]`, `pMoveA[]`, `pFoc[]`, `pDT[]`,
`pStretched[]`, `pTapping[]`, `pFriction[]`, `pPinning[]`, `pPinner[]`,
`pBreathe[]`/`pBreatheTim[]`, `pTransition[]`, `pTurnSpeed[]`.
Movesets are `charMove[char][1..20]` (front), `charBackMove[char][1..7]`
(back), `charGroundMove[char][bodyPart][0..3]` (ground). **Slot 15 of
`charMove` is the finisher slot** (referenced by name in `RiskReversal`).

## 4. System map

### 4.1 Move system
- `GenerateMoves(char, idolize)` — movesets are built by **copying from a
  random other wrestler ("idol")**: `charMove[1..20]` copied whole; if not
  idolized, slots 13–20 are re-rolled per-slot from different idols.
  `charBackMove[1..7]` and `charGroundMove` likewise. Movesets are
  procedurally assembled from a shared pool, not authored per character.
- `ExecuteMove(cyc, v, moveAnim, startTim)` — pairs the two wrestlers
  (`pFoc`, `pGrappling`/`pGrappler`), `ChangeAnim(cyc, moveAnim)`,
  `pAnimTim[cyc] = startTim`, `ChangeAnim(v, -1)` — **the receiver is set to
  anim −1 and follows the attacker's move**. Platform sync for non-510–600
  moves; resets `pReverse`, `pStretched`, `pTapping`, `pFriction`, `pDT`,
  stings; stance = 2. WR2D's version is the same shape, shorter (no
  platform/stance/friction handling — 2D has no platforms).
- Selection/execution: `TriggerMoves`, `DirectMove`, `MoveAttack`,
  `MoveImpact`, `MoveTravel`, `MoveChar`, `FrontMoves` (+ `FrontMovesA–D`),
  `BackMoves`, `GroundMoves`, `CornerMoves`, `TeamMoves`, `InstantMoves`,
  `MMAMoves`/`MMAMove`, `CopyMoves`, `SyncMove`, `GetTeamMove`, `BreakMove`,
  `TouchMove`, `GenerateAttacks`, `SelectAttack`, `AttackAnims`,
  `AttackViable`, `AttackSensible`, `GetAttackRange`, `GetAttackSpeed`,
  `GetHoldInput`, `ApplyMovePin`, `SyncPin`, `NearestGrapplePoint`,
  `NearestPinSide`, `PinViable`, `ReleasePin`.
- Holds: `DirectHold`, `HoldEffects`, `HoldPoint`, `ReleaseHold`,
  `ReleaseHoldEffects`, `FindHoldExits`, `FindHoldStrikes`,
  `AnimateHoldStrikes`, `SeamlessHold`, `MMAStrikeHold`, `GetHoldInput`.

### 4.2 Move blending — THERE IS NONE (Flash hard-cuts)
Searched both MainTimelines for `lerp|interpolat|blend|crossfade|tween|ease`:
**zero animation-blending code** (only `BlendMode` render hits). The system:

- `ChangeAnim(cyc, anim)` — sets `pOldAnim = pAnim`, `pAnim = anim`,
  **`pAnimTim = 0`** (hard reset; a few anims get −3/−4 to skip startup
  frames). Stance is set by anim-number ranges (1210–1400 → stance 4;
  1000–1200 → sometimes stance 3; 200/400/1301 → stance 2).
- `ManageAnimations(cyc)` (WR3D, 68,631 chars) — per-frame driver. It picks
  a 2-frame idle/breathe sequence into `pAnimSeq[cyc][1..2]` by stance /
  injury / health / blindness / weapon, sets `pAnimFrame[cyc]` directly from
  it, and advances `pAnimTim`. `pTransition[cyc]` is a breathe/idle pacing
  value, not a blend. There is no interpolation between poses and no
  crossfade between clips — **the pose jumps to the new clip's frame**.
- The animation data itself is keyframed per-bone transforms (see §5), so
  the Flash games are hard-cut frame switches on top of keyframed clips.

### 4.3 Reversals / counters / parry
All three share the `150 − agility` base (`pStat[][3]` = agility; `[2]` =
strength, `[4]` = skill — same stat mapping as WE).

**`RiskReversal(cyc, v, risk)` — the reversal (rewind) check.**
- WR3D: `chance = pStat[cyc][3] + (150 − pStat[v][3])`, × `SizeDifference`,
  ×0.75 if either is running, ×0.75 if `optLevel ≥ 5` and player-controlled,
  ÷2 if `PrematureFinisher(cyc)` (risk ×2), floor `risk×6`. Roll:
  `randy = random × chance`; fires if `randy ≤ risk×3` AND
  `FindStruggle(v) > 0`, `pReverse[v] == 0`, `pRunUp[v] ≥ 0`,
  `pSpecial[cyc] ≤ 0`. Effect: heat transfer (±50), `pReverse[v] = −1`,
  run-ups cleared. No timeline rewind.
- WR2D: same base formula; differences: no `FindStruggle` requirement;
  **rope-proximity halves the chance** (matchState>0, 3 count-outs, no cage,
  attacker near ropes); **if the attacker is doing their finisher
  (`charMove[][15]`) chance = `risk×10`** — finishers are much harder to
  reverse; roll fires at `randy ≤ risk×5`; effect sets `pReverse[v] = 1`
  and **rewinds the attacker's timeline `pAnimTim[cyc] −= 2`** (trace:
  `"Rewinded anim #"`). The tug-of-war rewind is explicit here.
- **Note:** a finisher IS a moveset slot in the Flash games (`charMove[15]`),
  not a state. See §6.

**`RiskCounter(cyc, v, risk, newAnim, newTim, newAngle)` — the direct-counter
gate (WR3D; WR2D's is the same shape).**
- `chance = (150 − pStat[v][3]) × 2`, but the stat index varies by the
  counter move: anims 211–213 use stat `[2]` (strength); 216, 280–286, 319,
  320, 322 use stat `[4]` (skill). × `SizeDifference`; ×0.75 run-up; ×0.75
  `optLevel ≥ 5`; ÷4 if `optRecord > 0`; ÷2 + risk×2 if
  `PrematureFinisher`; floor `risk×2`. If the **attacker** is in finisher
  state (`pSpecial[v] > 0`): chance ÷2, and **if the counter move would be
  the defender's own finisher (`charMove[][15]` / `charBackMove[][4]`),
  chance = 0** — you cannot counter a finisher with a finisher. Fires on
  `Rnd(0, chance) ≤ risk` (plus struggle/reverse/run-up/special guards);
  effect: `ExecuteMove(v, cyc, newAnim, newTim)` — the defender performs the
  counter move starting at `newTim` (mid-timeline starts).
- Per-class counter tables also exist as functions:
  `RiskBellyCounters`, `RiskCageFall`, `RiskCornerLiftCounters`,
  `RiskCountersFromRear`, `RiskCountersToRear`, `RiskDipLowCounters`,
  `RiskGoOverheadCounters`, `RiskHighHugCounters`, `RiskLeapCounters`,
  `RiskPutLowCounters`, `RiskPutOverheadCounters`, `RiskParry`,
  `RiskStruggle`, `RiskTurn`, `RiskDQ`, `RiskInjury`, `RiskHeadDamage`,
  `RiskCornerKnockDown`.

**`RiskParry(cyc, v)` — parry, anim 209.**
- Gate (WR3D): same platform, same Y, `pGrappling[v] == 0`, `pRun[v] ≥ 0`,
  `pSpecial[cyc] == 0`, `pDizzy[v] ≤ 0`, `pBlind[v] ≤ 0`, `pRole[cyc] != 3`.
  `chance = 150 − pStat[v][3]`, × `SizeDifference`, ×2 if running, ×0.75
  `optLevel ≥ 5`, ÷10 if attacker in finisher state (and incoming ≠ 200),
  ÷2 if holding a weapon, ÷2 if incoming is 1082, ÷2 if already grappling,
  ÷2 if partner anim is 200. Roll: `Rnd(0, chance) ≤ 3`.
- Resolution is a **body-part table by incoming anim id**: default part 10;
  200/1090/1091/1101 → 50/50 part 13; 1020–1029/1040–1049 → 13;
  1019/1035–1039/1050/1052/1112/1114–1116/1122 → 5; 1042–1045/1113/1120 →
  7; 1082 → −1 (special: 50/50 `ExecuteMove(..., 464, 5)`); 1109–1111/1117
  → 0. On parry: `ExecuteMove(v, cyc, 209, 0)`; both-200 with no run-up →
  `ExecuteMove(v, cyc, 217, 0)`. Sets the sell frames
  (`pAnimSeq[][1] = animID[37/38] + 49..52`, clears `pRightSell`/`pLeftSell`).
- WR2D parry: same core (150 − agility, roll ≤ 3, anim 209) but the size
  factor is scale-based (`(pScale[cyc]−50)/(pScale[v]−50)`), no run-up ×2,
  and resolution is a **frame-number table** on `pAnimFrame[cyc]` (e.g.
  frames 26/32/243/304/305/311/548/656/936/974 → parry with
  `pAnimFrame[v] = 652`, `pAnimFrame[cyc] = 26`) — frame-table driven,
  matching WR2D's `Frames.txt` data approach.

### 4.4 Locomotion / movement
- `GetWalk(cyc)` — 4-frame walk cycles selected by **stance** (from
  `charWalk`, corrected by `CorrectPosture`) and **direction**: base frame =
  `animID[stanceAnim] + offset`, with ±90° (strafe right/left) and +180°
  (backwards) variants. Weapon-hold walk uses `animID[12]`; dizzy/injured/
  low-health uses a limp (`animID[3]+61`); blind uses `animID[9]+75`;
  injury 10 uses `animID[3]+90`. The cycle is written as 4 consecutive
  frames into `pAnimSeq[cyc][1..4]`.
- Movement: `MoveChar`, `MoveTravel`, `GetWalk`, `PerchedMovement`,
  `ClimbingAnims`, `CageClimbingAnims`, `FindCornerClimbing`,
  `FindCornerDismounts`, `DismountToLeftApron`/`DismountToRightApron`,
  `AdvanceX`/`AdvanceY`/`AdvanceZ`, `AngleTurn`, `PursueAngle`,
  `ReconcileDirectionInput`, `DirPressed`, `GetInput`, `GetAnalog`.
  Speed/pace is driven in `ManageAnimations` (`pace`, `pTurnSpeed = 5`).

### 4.5 Animation data (not code)
- **WR3D** — `assets/anims/`: 14 `.zf3d` files (`anims00–13`, 21 KB–183 KB).
  Each is a **ZIP** containing `main.xml` (Flare3D v1: `<animation id
...[truncated 11015 chars]