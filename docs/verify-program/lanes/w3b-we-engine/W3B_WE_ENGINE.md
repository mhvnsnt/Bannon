# Lane W3b — Wrestling Empire match-engine decompile + wiring

**Date:** 2026-11-19 · **Branch:** `muse/w3b-we-match-engine` · **PR:**
[#140](https://github.com/mhvnsnt/Bannon/pull/140) → `muse/w3-mdickie-ue`
(stacked on #120) · **Commit:** `4e62ba21` (parent `af9ce75`) ·
**Status:** PR open, NOT merged (Mars reviews first).

## What the two classes do

The brief called `DFOGOCNBECG` + `NEGAFEHECNL` "the match engine". They are
two different halves of the game:

- **`DFOGOCNBECG`** (92,013 lines, 379 methods) — the **per-wrestler in-ring
  engine**: movement, AI, grapples, damage, pins, submissions, weapons,
  costumes. 112 floats, 101 ints, a `Character` ref, two self-refs
  (opponent/partner), `Animator`, `Costume`.
- **`NEGAFEHECNL`** (35,595 lines, 63 methods, static) — the
  **promo/meeting/dialogue engine**: holds the in-ring roster, the dialogue
  text arrays, and the territory invasion/seize triggers. Not a match engine.

The match rules/finish singleton is a third class, `FFCEGMEAIBP` (5,635
lines); the post-show results processor — which contains the actual seize
check — is `IMNHOCBFGHJ` (2,551 lines); the move database is `MBLIOKEDHHB`
(2,240 lines); the scene/actor manager is `NJBJIIIACEP` (1,007 lines, max
100 actors). All were read. The full teardown is in the repo at
`docs/WE_MATCH_ENGINE.md` (13 sections); the headlines:

- **Match rules:** format (no aim / first fall / first to 2 / Iron Man /
  last fall / elimination), fall type (0 = NO pin/sub falls in the sim — a
  fight decided by stoppage/escape/DQ only), stoppage, outside, DQ mode, move
  restriction, team/gauntlet, 15-minute default limit.
- **Finishes:** 1 pin, 2 sub, 3 KO ("stopped" under the bleeding rule), 4
  dead in v1.77, 5 escape, 6 DQ (count-outs too), 7 furniture, 0 no-contest,
  −1 forfeit. The sim resolver rolls 1–7 with rule gates (up to 100
  re-rolls) + a 1-in-10 no-contest.
- **Pin:** count at 35 + 5×count ticks, 15-tick confirmation, rope break
  (DQ on + rope timer > 15 + can reach ropes). Count-out every 60 × outside
  ticks, 10-count every 40 ticks, cap 10. **DQ needs the referee to WITNESS
  the foul** (in ring, within 90 units, facing, line of sight); no referee
  → instant DQ.
- **Damage:** 10,000 HP pool at full health; pain 0–10 (setup bonuses, caps,
  finisher meter forces 10, ×(0.75+Str/400), ×1.5–3 bonus, halved when not
  clean); pain points = pain × (Str+90)/2; down time scales 0.25×–1.25× with
  remaining tolerance; KO when a roll in [−2×health, 100] beats Stamina.
- **Reversal:** hold strength ((att−40)+(110−skill)) × 20 × size factor;
  breaks when Random(0, strength) ≤ threshold (usually 2), with bleeding /
  on-fire / cuffed / repeat modifiers.
- **AI strikes:** punches 1000–1017 / kicks 1021–1025 (+ running/high sets),
  signature strikes 1-in-5, 30-try rejection sampling; **FightStyle is
  DERIVED from the moveset** (−1 basic kick, +1 high kick).
- **Post-match:** popularity gains (capped +5, backfire roll can flip them
  negative), stat drift, injury rolls (0–10: recovery / injury / double /
  tenfold / death), title-change rule (winner's fed must run the show; DQ
  keeps the title except Iron Man / last-fall).
- **Score/attendance:** live score = heat / normalizer (cap 6000);
  normalizer from wrestler count with format modifiers; draw = (rating−30)
  × champ factor × (sum)/50 × Random(0.8, 1.1); per-match gain =
  (score/60) × (avgPop−30) × ((rating−30)/55) × weight.
- **Promo engine:** 14 dispatch ranges (800–900 court/confrontation,
  1400–1500 invasion meetings, 1600–1700 meetings, 1700–1800 post-match
  angles); invasion risk (foreign territory + 1-in-4 + both feds 10+ →
  1446/1447, with show-cancelling decline penalties); court case 818 can
  return a seized territory; post-match meetings/angles with exact chances.

## The seize-rule correction (W3 gap #5 — the headline)

W3's seize rule was Bannon-original: a separate attendance record (seeded
from fans) plus an adjacency requirement. The real rule, in
`IMNHOCBFGHJ.LEHPBNDOJAP` (~line 2305):

> When a show's attendance **exceeds the territory's current fan count**,
> `fans[territory] = attendance`, and when the territory belonged to another
> fed it is **seized** (owner flips, oldOwner recorded). **The fans array IS
> the record — there is no separate record array. There is no adjacency
> requirement in the seize check itself** — the Manual's "neighbouring"
> wording is about which territories you can book shows in, not the seize
> test.

Follow-ups wired in: court case 818 booked against the old owner's booker
(denominator (oldOwnerTerritories+1)×2, verdict can return the territory);
AI-fed weekly expansion (`PBOFPNBOONL` — draw/divisor gates, divisor doubles
against weaker/smaller neighbours); best/worst attendance tracking
(`Progress.bestAttendance` seeded as max fans in owned land).

## What got wired

| Where | What |
|---|---|
| `native/include/bannon_we_match.h` (new, ~860 lines) | Rules, finishes, sim resolver, pin/count machines, DQ witness, damage, reversal, pin attempts, strike AI + 42 move ranges, post-match economy, score/attendance, titles |
| `native/include/bannon_we_promo.h` (new) | Promo dispatch, invasion risk + outcomes, court cases, promo booking, post-match meetings/angles |
| `native/include/bannon_atlas.h` (edit) | Corrected seize (record field removed), AI expansion, court-case hook, best-attendance seed |
| `native/tests/test_we_match.cpp` (new) | 133 checks over both new headers |
| `native/tests/test_atlas.cpp` (edit) | Seize tests rewritten to the corrected rule + AI-expansion/rumor tests (48 checks) |
| `native/CMakeLists.txt` (edit) | `test_we_match` added (20 → 21 targets) |
| `assets/data/we/moves.json` (new) | 387 WE move names (ids 208–1366) + 42 ranges |
| `unreal/Source/BannonCore/.../BannonWeMatchRules.{h,cpp}` (new) | UE wrapper: 47 Blueprint-callable functions over the native laws |
| `BannonMatchManager.{h,cpp}` (edit) | Owns a `UBannonWeMatchRules` per match |
| `BannonAIBrain.{h,cpp}` (edit) | `ShouldAttemptPin`, `FinisherMeterReady`, `ReversalChance` |
| `BannonPromotionManager.{h,cpp}` (edit) | Corrected seize, invasion roll, AI expansion, best/worst attendance, court-case hook; `AttendanceRecord` kept as a legacy mirror of `Fans` |
| `docs/WE_MATCH_ENGINE.md` (new) | Full 13-section teardown |
| `docs/MDICKIE_UE_MAP.md` (edit) | §1 seize correction + §9 W3b summary; verification line 20/20 → 21/21 |

## Verification

- **ctest 21/21 pass** (cmake 3.28.3 / g++ 13.3.0, scratch build
  `/tmp/bannon-build`): 133 checks in `test_we_match`, 48 in `test_atlas`.
- UE side is **structural only** (no toolchain in the sandbox): brace/paren
  balanced on all 8 touched UE files, all 47 UFUNCTIONs in the new class
  have implementations, all 7 new promotion-manager/AIBrain functions
  declared + implemented.
- **gitleaks 8.21.2 clean on the 17 changed files** (81 findings exist in
  pre-existing files — e.g. `index.html` — not touched by this lane).
- **Deletions: none.** Push via the Git Data API (adapted W3 script,
  `w3b_push_api.py` in this lane dir): base `af9ce75` confirmed via API,
  commit `4e62ba21`, branch created, verified by re-fetching the branch tree
  — all 17 files present with matching blob SHAs (tree 9622 → 9629 files,
  +7 new; 799 → 800 dirs, +`assets/data/we`).

## What is still missing

- The exact forced-pin down-time re-randomization formula (Skill-based).
- The per-show attendance deduction (`DNNJODCDOOE`) — set by the show
  setup, not in these classes; the caller supplies it.
- The 1446-vs-1447 split (which invasion meeting fires); the caller picks.
- The court-case 818 verdict odds (the effects of a plaintiff win are
  modeled; the probability is the caller's roll).
- The promo ids fired by in-match match-type codes 12/13/15/16/17/18, and
  the themes of the unmapped promo ranges.
- The live combat executor for the AI seam (the pin/count machines are
  rules the live loop consults, not the loop itself — W5's area).
- Territory fan decay + territory-count-scaled weekly expenses (Manual
  follow-ups, carried from W3).
- The first real UE compile (no toolchain in the sandbox).
- Banking the two decompiled .cs files into game-reverse-engineering
  (follow-up; the raw 6.1 MB decompile stays in this lane's workdir
  `decompile/`, not in Bannon — extracted data + own code only).
- WE v1.77 is one major version behind Steam 1.8.0; 1.8.x changes are not
  covered.

## Lane workdir

- `~/workspace/bannon-verify-and-complete/lanes/w3b-we-engine/`
  - `W3B_WE_ENGINE.md` (this report), `WORKLOG.md`, `w3b_push_api.py`
  - `decompile/` — the full 6.1 MB decompile (`we-full.tgz` + `full/`,
    85 .cs files), method/log inventories, `we_move_names.json`,
    `we_move_ranges.json`
  - `bannon/` — sparse worktree on `muse/w3b-we-match-engine` (do NOT
    commit from it — 308 files outside the sparse patterns show as deleted)
