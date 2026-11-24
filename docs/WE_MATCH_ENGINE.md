# Wrestling Empire Match Engine — Teardown (Lane W3b)

**Date:** 2026-11-19 · **Lane:** W3b (follow-up to W3) · **Branch:**
`muse/w3b-we-match-engine` · **Source:** Wrestling Empire v1.77 (Steam app
1620340), decompiled from `Assembly-CSharp.dll` (2,884,096 bytes, Nov 16,
2025, version string 1.7.7) with ilspycmd 8.2 on the Oracle VM. The DLL was
sourced by the steam-alt lane (`Wrestling.Empire.v1.77.rar`); the latest
Steam build is 1.8.0 (Oct 19, 2026), so this teardown is one major version
behind — 1.8.x changes are not covered.

**Method:** study the decompile, build Bannon's own equivalent. No MDickie
code is copied into Bannon; the numbers below are the measured model,
restated as Bannon laws in `native/include/bannon_we_match.h`,
`native/include/bannon_we_promo.h` and `native/include/bannon_atlas.h`
(corrected seize rule), wired to UE in `UBannonWeMatchRules`,
`ABannonMatchManager`, `UBannonAIBrain` and `ABannonPromotionManager`.
Source anchors name the obfuscated class/method each law came from.

**The headline correction:** W3's seize rule was Bannon-original (a separate
attendance record, seeded from fans, plus an adjacency requirement). The
real rule, in the post-show results processor, is that **the fans array IS
the record** — a show whose attendance beats a territory's fans sets fans =
attendance, and seizes the territory when it belonged to another fed — with
**no adjacency test in the seize check itself**. See §10.

## 1. What the two classes actually are

The task brief called these two files "the match engine". They are not one
engine; they are two different halves of the game:

| Class | Size | What it is |
|---|---|---|
| `DFOGOCNBECG` | 92,013 lines, 379 methods | The **per-wrestler in-ring engine** ("Person"): movement, AI, grapples, damage, pins, submissions, weapons, costumes. 112 floats, 101 ints, a `Character` ref, two self-refs (opponent/partner), `Animator`, `Costume`. |
| `NEGAFEHECNL` | 35,595 lines, 63 methods, static | The **promo/meeting/dialogue engine**: holds the in-ring roster, the dialogue text arrays, and the territory invasion/seize triggers. Not a match engine. |

The match rules/finish singleton is a third class, `FFCEGMEAIBP` (5,635
lines, static); the scene/actor manager is `NJBJIIIACEP` (1,007 lines,
static, max 100 actors); the weekly news generator + post-show results
processor — which contains the actual seize check — is `IMNHOCBFGHJ` (2,551
lines, static); the move database is `MBLIOKEDHHB` (2,240 lines). All were
read for this teardown. The random helper is `NAEEIFNFBBO.PMEEFNOLAGF(min,
max)` — an inclusive random int, with difficulty scaling on the third
argument.

## 2. Match rules (`FFCEGMEAIBP`)

The rules model, from the description builder (`PINELIAMNBN`):

| Field | Values |
|---|---|
| Format | 0 no aim, 1 first fall, 2 first to 2 falls, 3 most falls in N minutes (Iron Man), 4 LAST to score wins, 5 elimination |
| Fall type | 0 **no pin/sub falls** (a fight decided by stoppage/escape/DQ only — the sim resolver rejects both pins and subs at 0), 1 pin only, 2 pin or sub, 3 sub only |
| Stoppage | 1 no health → eliminated, 2 down for a 10-count, ≥3 excessive bleeding, <0 furniture smash, 0 none |
| Outside | 1–2 count-out only, 3 thrown out eliminated, 4 first to escape wins, 0 anything goes |
| DQ mode | 0 falls anywhere + no DQ, 1 no DQ + falls inside only, 2 must stay inside + weapons illegal |
| Move restriction | 1 strikes only, 2 grapples only, 0 no limit |
| Team/gauntlet | >0 team (2 = tag), −1 gauntlet, −2 mystery gauntlet, 0 singles |
| Time limit | default 15 minutes |

Bannon: `WeMatchRules` + `weMatchRulesDescribe` (aim + conditions lines, in
the source's shape, Bannon's own words).

## 3. Finishes

Finish codes (`FAILCDALMKJ`), confirmed from the result text in
`IMNHOCBFGHJ.CIIDDMMENME`:

| Code | Finish | Notes |
|---|---|---|
| 1 | Pin | |
| 2 | Submission | |
| 3 | Knockout | "stopped" when the stoppage rule is 3 (bleeding) |
| 4 | — | effectively dead in v1.77: always rejected in sims, never assigned live |
| 5 | Over-the-top / escape | |
| 6 | DQ | count-out losses are also recorded as 6 |
| 7 | Furniture smash | set only in `GGKBLABCJFN.cs:878` |
| 0 | No contest | |
| <0 | Forfeit | |

**Sim resolver** (`FFCEGMEAIBP.OLHNDCHLPMH`, "Simulating result"): rolls
1–7, re-rolling up to 100 times while the rules reject it:

- 1 (pin): rejected unless fall type is 1 or 2
- 2 (sub): rejected unless fall type is ≥ 2
- 3 (KO): rejected unless stoppage > 0
- 4: always rejected
- 5 (escape): rejected unless outside > 2
- 6 (DQ): rejected unless DQ mode ≠ 0
- 7 (furniture): rejected unless stoppage < 0

Then a 1-in-10 no-contest (winner and loser both cleared, finish 0). When
there is no winner and a time limit exists (and it is not a gauntlet), the
match time is the time limit (a draw at the limit).

The full sim, in order: **score** → **length** → **winner/loser** →
**finish** → **falls**:

- **Score:** 6000 × (average per-actor score / 75), where a per-actor score
  is (popularity−25)/100 × (50 + health/2). Modifiers: ×0.9 with no referee,
  ×1.05 with a stipulation, ×1.05 with a title on the line. Then a 1d4
  spread: 1 → [0.75, 1], 2–3 → [0.5, 1.1], 4 → [0.25, 1.25]. Heat = score ×
  normalizer.
- **Length:** base minutes + Random(0,10), seconds Random(0,59); capped at
  the time limit when it runs over, or always for Iron Man / last-fall
  formats (they run the full limit).
- **Winner pick:** a random actor, re-rolled up to 100 times: rejects a
  non-favourite 50% of the time (the favourite is the highest per-actor
  score), rejects a non-champion 50% of the time in a title match
  (champion-retention bias), rejects anyone who is not a wrestler, is
  eliminated, or (in a team match) has no momentum.
- **Loser pick:** a random wrestler on the other side with momentum > 0.
- **Falls:** a winner with 0 falls gets the loser's falls + 1; first-to-2
  sets the winner to 2 and the loser to Random(loserFalls, 1); Iron Man /
  last-fall add Random(0,3) to the loser and set the winner to loser +
  Random(1,3). In elimination format everyone else is eliminated (teammates
  get Random(0,1)) and each elimination credits a random actor's falls++.

Result text patterns (`CIIDDMMENME`): "A pinned B", "A made B submit", "A
knocked out B", "A stopped B", "B was disqualified", "B forfeited to A", "A
beat B 2-1" (multi-fall formats), "A tied with B", "A sparred with B".

Bannon: `weSimScore`, `weSimLength`, `weSimPickWinner`, `weSimPickLoser`,
`weSimFinish`, `weSimFalls`, `weResultText`, `weFinishAllowed`.

## 4. Pin + count state machines

**Pin** (`DFOGOCNBECG.MMLJBBELNPP` + `MOMJAAKLNFC`): the count increments
when the victim's pin timer exceeds **35 + 5×count ticks**; count 3 ends the
fall (pending finish 1), confirmed after a **15-tick delay**. Rope break: DQ
rules on + victim rope timer > 15 ticks + either wrestler able to reach the
ropes → "Rope Break!", pin broken. Pin side selector (`GNOECABOMDD`):
1 = head, 2 = east, 4 = west — head reach 6× scale, sides 4× scale, facing
the victim within 135° counts the distance at 0.9×.

**Pin attempt gates:** a clean hit, pins allowed by the fall type, both
wrestlers legal, not on the same team. The CPU goes for the pin on a
**1-in-(k+1) roll** OR when the victim's remaining tolerance is low
(Random(0, tolerance) < 200). A forced pin (k = 0) also re-randomizes the
victim's down time from the two wrestlers' Skill — the exact formula was
not extracted (see §13).

**Count-out / 10-count:** outside the ring, the count advances every **60 ×
outsideRule ticks**, cap 10; the crowd reacts at 8+. A downed wrestler
(stoppage rule 2) is counted every **40 ticks**, cap 10. Reaching 10 ends
the match (count-out losses are recorded as finish 6, DQ). KO state (13) →
pending finish 3.

**DQ** (`PMFEBGLEGEO`): the referee (role 3) must **WITNESS** the foul — in
the ring, within 90 units, facing, line of sight — else no DQ. No referee
present at all → instant DQ. 20-tick confirmation (vs 15 for other
finishes). Roles (`FIEMGOLBHIO`): 0 absent/no-show, 1 wrestler, 2
second/manager, 3 referee, <0 ringside. "Legal man" (`KGELHDKDHFM`): a
wrestler (role 1), not eliminated, and (in tag mode) the legal team member.
"Same side" (`NEMJMNEGAAH`): self, same team, second/manager links, tag
partner, or (outside matches) a positive relationship.

**Fall declaration** (`FFCEGMEAIBP.NCAAOLGAGCG`): bell + 30s celebration; a
pinfall adds Random(0,300) pain to the loser; an elimination credits the
winner (falls++, team falls++) and adds heat of loser popularity × 2; a KO
finish zeroes the victim's HP, pain +1000, stun −1000. "Penalized" mode
(winner == 0 in 2-fall/iron-man): the offender loses a fall or the opponents
are credited one.

Bannon: `WePinState` + `wePinTick`, `wePinSide`, `WeCountState` +
`weCountTick`, `weRefWitnessesFoul`, `wePinAttemptGates`,
`weCpuGoesForPin`, `weFallHeatGain`.

## 5. Damage model

(`DFOGOCNBECG.MHNNBEOCPGA`.) The health pool is **5000 × 2 × health/100**
— 10,000 at full health; the persistent health is the pool / 100. Pain is a
0–10 score per hit; pain POINTS are what the pool loses.

- Base pain 0–10, plus setup bonuses: **+1** for four specific move+setup
  combos (Body Slam 211 from 632, Powerslam 218 from 622/692, Backbreaker
  220 from 690, Shoulder Slam 226 from 691). Caps: animations 280/244/245
  cap at 6; setup 465 caps at 5.
- `+= Random(−1,1)`.
- The finisher meter (spirit > 100) forces pain 10.
- `× (0.75 + Strength/400)`.
- `× bonus multiplier` (1.5–3, rolled when Random(0, attacker Strength) >
  Random(0, victim Stamina×100)).
- Cap 10; halved when the hit was not clean.
- Pain points = pain × (Strength+90)/2, ×1.1 when the victim is bleeding,
  ×1.1 on a hard surface (canvas 5/6, ground 2/3). The victim's tolerance
  drops by the pain (not the points); accumulated pain above tolerance puts
  them down.
- Down time (`ADIJDEJIPKO`): pain × (1.25 − remainingTolerance/10000) ×
  Random(0.75, 1.25) — a fresh victim stays down 0.25× as long as a spent
  one (1.25×).
- KO check: roll uniformly in [−2×health, 100]; KO when the roll beats the
  victim's Stamina. HP = 0, spirit ×0.9, stun timers set.
- HP regen is Stamina/100 per tick. Momentum: attacker spirit += pain/10,
  victim −= pain/15. Crowd pops at pain ≥ 6 and ≥ 8.

Bannon: `weHealthPool`, `weMovePainSetupBonus`, `weMovePainCap`,
`weMovePain`, `wePainPoints`, `weDownTime`, `weKoCheck`, `weKoChance`,
`weSpiritGainAttacker` / `weSpiritLossVictim`, `weCrowdPopLevel`,
`weHpRegenPerTick`, `weFinisherMeterFull`.

## 6. Reversal / move break

(`DFOGOCNBECG.JPPFMOKHMNE`, usually called as (2, 2) — Strength vs
threshold 2.) Hold strength = **((attackerStat − 40) + (110 − victimSkill))
× 20 × size factor** (my scale/opp scale × my mass/opp mass, squared at
higher size-matters settings). The hold breaks when Random(0, strength) ≤
the threshold. Modifiers: bleeding ×0.75, attacker "on fire" ×10, victim on
fire ÷10, cuffed ÷10, same move as the last one ÷2, difficulty scaling. On
a break the momentum swings: half the pop goes to the breaker, and the heat
rises by pop × crowd factor.

Bannon: `WeBreakMods`, `weHoldStrength`, `weBreaksHold`, `weBreakChance`.

## 7. AI strike selection

(`DFOGOCNBECG.CNGIHDAEELG`.) Level 1 = punches (right 1000–1017, left
1030–1035, 1-in-21 special 1070–1071), level 2 = kicks (right 1021–1025,
left 1040–1042, running/high 1051–1055 / 1061–1063 at distance, 1069
signature). Both arms injured means kicks only. The wrestler's signature
strikes (`moveAttack[1]` punch, `moveAttack[2]` kick) are used 1-in-5 when
in range. Rejection sampling, up to 30 tries: 1013/1014/1017 are always
rejected; the move's range (from the move database, default 8, 42 entries)
must cover the distance (7× scale threshold); FightStyle < 0 rejects high
moves, ≤ 0 rejects them ⅔ of the time; 1052 needs Agility ≥ 70; a
foot-height difference check applies.

**FightStyle (`EDKFNOMLAAA`) is DERIVED from the moveset, not a stat:** −1
when the signature kick is basic (1021–1029 or 1040–1049), +1 when it is a
high kick (1052–1069), else 0. Character defaults: `moveGround`
412/412/413/452/452/452, `moveAttack` 1002/1051/1103/1103/1307/1307/1307/1311.
Stances (`NBOFFKEAILK`): 1 Fists High, 2 Fists Low, 3 Martial Arts, 4
Grapple High, 5 Grapple Low, 6 Powerful, 7 Feminine.

Stats (`Characters.statName`): 0 Health, 1 Popularity, 2 Strength, 3 Skill,
4 Agility, 5 Stamina, 6 Attitude. In-match values copy the character's
stats; in booker career, popularity is replaced by the effective popularity
(size bonuses).

Bannon: `weMoveRange`, `weFightStyleFromMoveset`, `weIsHighStrike`,
`weSelectStrike`, `weStanceName`, `WE_DEFAULT_GROUND_MOVES`,
`WE_DEFAULT_ATTACK_MOVES`. The 387 move names + 42 ranges are banked in
`assets/data/we/moves.json`.

## 8. Match end + post-match economy

**Match end** (`BAGEPNPJPLD`): a quit halves the heat and makes the quitter
the loser (forfeit −1, or DQ 6 when their second caused it). Winner heat: +winner
popularity; title match +2×; squash (0 minutes, finish 1–4) +4×. Loser
spirit halved. **Title change rule: only if the winner's fed is the fed
running the show AND the finish is not a DQ** — except Iron Man and
last-fall formats, where a DQ finish still changes the title. Singles
titles 1–3, tag 4/5. Title-change promos 1735–1738.

**Post-match economy** (`IMNHOCBFGHJ.LEHPBNDOJAP`):

- Health written back: health + Stamina/5, capped at max (75% cap when
  eliminated). Spirit = (50 + momentum/10)/2.
- Winner popularity gain: base = loserPop/100; the raw gain is
  (loserPop − winnerPop)/10, floored at base; halved when the winner was
  beaten up in the match or already at 90+ popularity; +base each for a
  title win, an upset win, a title-shot win, a multi-man win (scaled), a big
  show, and an inter-promotional win (roster rating +1, or 3× segment weight
  on show type 4). **Gain capped at +5/match; a "backfire" roll can flip a
  gain negative** (news −32).
- Loser loss: (winnerPop − loserPop)/10, capped at −ownPop/100, plus extras
  for upset/title/multi-man/big-show/title-loss/inter-promotional (rating −1).
- Popularity cannot exceed the fed rating (hard cap rating+5, attitude
  penalty past the rating). Low-pop (<60) wrestlers get +1 exposure.
- Stat drift: a random stat 2–5 moves ±1 when the match runs over 2
  minutes; age ≥40 gains halved; sparring (−1) never loses stats.
- Injury: Random(0, Stamina) ≤ 1 + health > 25 + match > 2 min → health
  zeroed (news −46). Head damage → injury type 3, 2 weeks (news −45).
  Injury roll 0–10: 0 recovery (news −40), 1–6 injury (−41), 7–8 double time
  (−42), 9 tenfold time (−43), 10 death (−44, capped when the graveyard is
  full).
- Seconds/managers gain/lose popularity ±Random(0.1,1) by their wrestler's
  result.
- Sanction codes: −1 sparring, −2/−3 special (attitude/rating effects),
  0 normal, 4 inter-promotional.

Bannon: `weWinnerHeatGain`, `weIsSquash`, `weTitleChangesHands`,
`weTitleIsTag`, `weHealthAfterMatch`, `weSpiritAfterMatch`,
`wePopularityGainWinner`, `wePopularityLossLoser`, `wePopularityCap`,
`weExposureGain`, `weStatDriftDelta`, `weInjuryChance`,
`weInjuryOccurs`, `weInjuryOutcome`, `weSecondPopDelta`.

## 9. Score / attendance

- Live score = heat / normalizer, capped 6000; violence = violenceHeat /
  normalizer, capped 1000; heat decays over time (the live loop's job).
- Normalizer (`MFIOAPKFAEF`): starts at the wrestler count; ×1.25 for
  multi-man (3+ wrestlers, not a team match, not elimination); capped at 3
  for tag; gauntlets ×0.8 (mystery gauntlets add the extra entrants first);
  elimination, over-the-top (outside 3) and furniture (stoppage < 0) each
  ×0.8 when the normalizer is above 2; floored at 2.
- Base attendance draw (`World.KJJJAHKNCOH`): (rating−30) × champ factor ×
  (rating−30 + champ factor)/50 × Random(0.8, 1.1). The champ factor is
  (champPop−30) when a champion is available, else 0.75×(rating−30). The
  (sum)/50 factor is skipped in booker career for your own fed on a dated
  show. Zero when there is no show, the fed's gimmick is 4, or a school runs
  a type-1 show. (Note: `bannon_atlas.h`'s `atlasFansBase` is the same
  formula with the (sum)/50 factor always applied — the reset-time fans
  path.)
- Per-match attendance gain (`ALHAKGBJIAA`): (score/60) × (avgPop−30) ×
  ((fedRating−30)/55) × segment weight, rounded. The show also applies a
  per-show deduction (`DNNJODCDOOE`, set by the show setup — the source's
  exact value is not in these classes; the caller supplies it).
- Average popularity (`JGLIPHAECEJ`): the mean participant popularity, ×1.1
  / ×0.95 / ×1.05 by stipulation class, ×1.05 with a title on the line.

Bannon: `weScoreFromHeat`, `weViolenceFromHeat`, `weScoreNormalizer`,
`weAttendanceDraw`, `weAttendanceGain`, `weAveragePopularity`.

## 10. The seize rule (the correction)

**The real rule** (`IMNHOCBFGHJ.LEHPBNDOJAP`, ~line 2305): when a show's
attendance **exceeds the territory's current fan count**, `fans[territory]
= attendance`, and when the territory belonged to another fed it is
**seized** (owner = your fed, oldOwner recorded, news −81). **The fans
array IS the record — there is no separate record array.** There is **no
adjacency requirement in the seize check itself** — the Manual's
"neighbouring" wording is about which territories you can book shows in
(travel is neighbour-only), not the seize test.

Follow-ups: a court case (818) is booked against the old owner's booker
with chance denominator (oldOwnerTerritoryCount+1)×2; a roster-full bonus
(news −80/−82/−83); best/worst attendance tracking (news 244/245). The
court case 818 verdict can **return the territory** (owner = plaintiff's
fed, ratings ±1) — dialogue in `NEGAFEHECNL` ~line 34596.
`Progress.bestAttendance` is seeded as the max fans across owned territories
(`Atlas.NMCMEPPCPBA`) and updated when a show beats it.

**AI-fed territory expansion** (`IMNHOCBFGHJ.PBOFPNBOONL`, weekly, booker
career only): each AI fed picks a home territory + adjacent target; it
seizes when Random(draw/divisor, draw) > fans[target] AND Random(1,
myTerritories) ≤ 4 AND the target owner holds more than one territory. The
divisor starts at 2, ×2 when the target owner's rating is lower, ×2 again
when the target owner holds fewer territories. On a seize, fans[target] =
draw. Plus a 1-in-(territories×8) invasion-rumor news 241 and a 1-in-33
news 242.

Bannon: `atlasSeizeByShow` (corrected), `atlasNoteShowAttendance`
(corrected), `atlasCanSeize` (now documented as the travel test),
`atlasSeizeByWar` (unchanged), `atlasSeizeCourtCaseDenominator`,
`atlasBestAttendanceSeed`, `atlasAiExpand`, `atlasAiInvasionRumor`.

## 11. The promo engine (`NEGAFEHECNL`)

**Dispatcher** (`KMFBNADPGMF`) routes promo id ranges to handlers:

| Range | Handler | Theme (only where confirmed) |
|---|---|---|
| 1–100 | `LBMLALJFAAA` | unmapped |
| 100–400 | `EBAFGBMPOIJ` | unmapped |
| 400–500 | `AGPNAMFDNMA` | unmapped |
| 500–700 | `NHMJPCHIMDN` | unmapped |
| 800–900 | `DDFCHMANLEL` | court cases + post-match confrontations |
| 900–1000 | `FBDDBFCFNLI` | unmapped |
| 1000–1100 | `GKPKNHDHGHO` | unmapped |
| 1100–1200 | `PGBLGOHKLFL` | unmapped |
| 1200–1300 | `OGNGGIGBFPA` | unmapped |
| 1300–1400 | `IIOHABJDDJJ` | unmapped |
| 1400–1500 | `JNILAIIOHPJ` | territory + invasion meetings |
| 1500–1600 | `CFFKFGNEOAA` | unmapped |
| 1600–1700 | `AOMIOAOKIEB` | meetings |
| 1700–1800 | `ACDKBNEJDKE` | post-match angles |

Gaps: 700–800 and 1800+ have no handler. `BLJNNEDCMEI` starts a promo
(casts speakers, pushes promo history `LIMCNMINGCP`).

**Invasion risk** (`KGCDCHFENKC`): at show time, when the territory is set
(>0), the show type is 1–2 (TV/PPV) and the previous show was not type 4
(inter-promotional): if the territory is foreign, a 1-in-4 roll hits, and
BOTH feds have 10+ members, the owner's booker confronts you (promo 1446
or 1447). Otherwise a 0–12 roll fires a lesser meeting: 0 → 1450, 1–2
(foreign only) → 1448, 3–4 → 1449.

- **1446 outcomes** ("fight us for it"): accept → rivalry declared
  (`Progress.rivalFed`, war match scheduled, relationship −1); decline →
  show CANCELLED, fed rating −1, booker popularity −1 and attitude −1.
- **1447 outcomes** ("turn back"): apologize → show cancelled + rating −1 +
  pop/attitude −1; defy → rivalry + invasion angle.

**Court cases** (`ICKAKILAKBB`): booked on a 1-in-(k+1) roll (k = 0 always
books), refused when another case is already booked within ±2 weeks. Case
818 is the territory-seizure case (see §10).

**Promo booking** (`PCMJIACMFFN`): books a promo for a random fed member on
a 1-in-(k+1) chance, k = 0 always; wrestler career only.

**Post-match meetings** (`MKPKBKCNJAL`): 1-in-25 fed-member meeting (1608),
1-in-13 on mission 9; winner confrontation 855 (1-in-participants×4);
ringside confrontation 856 (1-in-participants).

**Post-match angles** (`OJDLGKDOMCM`): a title change books a rematch at
the next PPV, and the old champion turns on the new one (1-in-2, 1-in-3 when
the two share an alignment). Title-change promos 1735–1738; decision
reversals 1701/1702; win/loss/finisher angles 1741–1745.

**In-match promo triggers** (`MHNNBEOCPGA`): match-type codes 12, 13, 15,
16, 17, 18 fire promos mid-match (the promo ids they fire were not
extracted).

**Mission checks** (`CICDFJKBOIM`): 19 territory count < half, 20 rating ≥
target, 21–28 title metric, 29–32 bank/size, 33/34 character joins/leaves
fed, 35/36 attendance metric, 37 titles held, **38 own territory N, 39
share > X%** (38/39 already modeled in the Atlas).

Bannon: `bannon_we_promo.h` (`wePromoRange`, `weInvasionPromo`,
`weInvasion1446Response`, `weInvasion1447Response`, `weCourtCaseBooked`,
`weCourtCaseTooSoon`, `weCourtCaseSeizeDenominator`,
`weCourt818Verdict`, `weBookPromo`, `wePostMatchMeeting`,
`wePostMatchConfrontation`, `wePostMatchRingside`, `weOldChampTurns`,
`weMatchTypeFiresPromo`).

## 12. What got wired where

| Bannon home | Contents |
|---|---|
| `native/include/bannon_we_match.h` | §2–§9: rules, finishes, sim, pin/count, DQ, damage, reversal, strike AI, post-match economy, score/attendance, titles |
| `native/include/bannon_we_promo.h` | §11: promo dispatch, invasion, court cases, promo booking, post-match meetings/angles |
| `native/include/bannon_atlas.h` | §10: corrected seize, AI expansion, court-case hook, best-attendance seed |
| `native/tests/test_we_match.cpp` | 133 checks over both new headers |
| `native/tests/test_atlas.cpp` | Seize tests rewritten to the corrected rule + AI-expansion/rumor tests |
| `assets/data/we/moves.json` | 387 WE move names + 42 move ranges |
| `unreal/Source/BannonCore/Public|Private/BannonWeMatchRules.{h,cpp}` | UE wrapper: rules object, sim resolver, pin/count machines, damage/reversal/pin decisions, post-match economy, score/attendance, titles, promo engine |
| `unreal/Source/BannonCore/Public|Private/BannonMatchManager.{h,cpp}` | Owns a `UBannonWeMatchRules` per match |
| `unreal/Source/BannonCore/Public|Private/BannonAIBrain.{h,cpp}` | `ShouldAttemptPin`, `FinisherMeterReady`, `ReversalChance` |
| `unreal/Source/BannonEngine/Public|Private/BannonPromotionManager.{h,cpp}` | Corrected seize check, invasion roll, AI expansion, best/worst attendance, court-case hook; `AttendanceRecord` kept as a legacy mirror of `Fans` |

Verification: **ctest 21/21 pass** (20 pre-existing + `we_match`; 133
checks in the new test, 48 in Atlas). UE side is STRUCTURAL ONLY — not
compiled (no toolchain in the sandbox).

## 13. Still missing / not extracted

- The exact forced-pin down-time re-randomization formula (Skill-based,
  `MOMJAAKLNFC`).
- The per-show attendance deduction (`DNNJODCDOOE`) — set by the show
  setup, not in these classes; the caller supplies it.
- The 1446-vs-1447 split (which invasion meeting fires); the caller picks.
- The court-case 818 verdict odds (the effects of a plaintiff win are
  modeled; the probability is the caller's roll).
- The promo ids fired by in-match match-type codes 12/13/15/16/17/18.
- The themes of the unmapped promo ranges (1–800 except 800–900, 900–1400,
  1500–1700 except 1608).
- The live combat executor for the AI seam: the pin/count machines here are
  rules the live loop consults, not the loop itself (W5's area).
- Territory fan decay + territory-count-scaled weekly expenses (Manual
  follow-ups, carried from W3).
- The first real UE compile (no toolchain in the sandbox).
- Banking the two decompiled .cs files into game-reverse-engineering
  (follow-up; the raw decompile stays in the lane workdir, not in Bannon).
- WE v1.77 vs Steam 1.8.0: 1.8.x changes are not covered.
