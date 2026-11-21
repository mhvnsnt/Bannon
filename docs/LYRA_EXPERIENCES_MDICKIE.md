# Lyra Experiences — MDickie World

**Date:** 2026-11-19 · **Lane:** B · **Branch:** `muse/owner-mdickie`

Specs for the Lyra Experiences that drive the MDickie world systems
(`BannonPromotionManager`, native `bannon_mdickie_world.h`). These are
**specs only**: no Lyra code exists in the repo yet (verified 2026-11-19 — no
Lyra / Experience / GameFeature symbols in `unreal/Source`), so nothing here
extends an existing Experience. When the Lyra shell lands, each Experience
below becomes a GameFeature plugin driving the same promotion manager.

Related: `docs/LYRA_MAP.md`, `docs/LYRA_BASE.md`,
`BANNON_LYRA_FULL_INTEGRATION_MATRIX.md` (Lyra integration plan);
`docs/MDICKIE_UE_MAP.md` §1 (the world systems); `docs/SURROUNDING_GAME.md`
(the 7 surrounding systems these Experiences surface).

---

## Shared shape

Every Experience below:

- owns one `UBannonPromotionManager` (or shares the universe's one) and
  drives it through the same calls: `GenerateSeasonSchedule`,
  `BookMatch`, `RiskRivalryMatch`, `RecordMatchResult`, `ScoreShowCard`,
  `PayrollOwed`, `AssignMission`;
- runs the 48-week season (`SEASON_DATES` = 48, 1-indexed; TV weekly, PPV
  every 4th date, tournament every 12th);
- advances the date on the Calendar screen and resolves the card when the
  show date arrives;
- surfaces the same CommonUI screens (§6), with the Experience deciding
  which screens are available and what the player can do on each.

## 1. Career — wrestler

The player is one wrestler, climbing from the school fed (fed 9) to the
majors. The MDickie career loop, as an Experience:

- **Start**: school fed, trainee. School trainees never book slots 1–3
  (native main-event gate).
- **Week loop**: train (raise the 6 stats — Popularity, Strength, Skill,
  Agility, Stamina, Attitude) → check the card → work the show → read the
  news → manage money (payroll rule: worked > 0 pays salary × worked).
- **Missions** (native `missionText`, ids 1–14): stat targets, win rate, win
  a championship, get out of debt / amass $X, sign with a major promotion,
  buy a Pro License, put someone over, gain/lose weight to X lbs. The
  Experience assigns missions through `AssignMission` and checks them off
  when the condition clears.
- **Rivalries**: the player can "risk a match" against a grudge opponent
  (`RiskRivalryMatch`) — a 1-in-N roll; inter-promotional doubles the
  denominator. Heat feeds the card position and the show rating.
- **Endgame**: Hall of Fame score (weeks + win% + titles + stats +
  wealth/100) against the lowest of the 10 HOF slots.
- **Injury / court**: a date can be Injured or a Court Case; the Career
  Experience surfaces these on the Calendar and blocks booking.

## 2. Booker / GM

The player runs a promotion. The MDickie booker loop:

- **Roster management**: sign/release, contracts (salary, clause, worth),
  payroll each date (`PayrollOwed`), injury pay only with clause 5.
- **Booking**: build the 6-segment TV card / 10-segment PPV card
  (`BookMatch`, main-event gate enforced). Position labels: Main Event,
  Semi Main, Mid Card, Under Card, Prelim (bottom rungs of fed 8).
- **Show scoring**: slot-weighted segment ratings (`ScoreShowCard`);
  attendance from the rating curve (`AttendanceForRating`); profit per date.
- **Missions** (ids 20–39): fed ratings, average stats, talent, average age
  up/down, money, roster grow/shrink, sign/release a named wrestler, 50%
  face/heel ratio, employ N women, seize territory.
- **Territory**: the 46-territory Atlas — owner, fans, like/dislike per
  territory; seizing territory is a booker mission and a long-term goal.
- **Titles**: title gimmick codes (negative gimmick encodes fed + belt
  index); defending/changing titles feeds the HOF and the news.

## 3. Universe sim

No single player character: the whole world sims. The Experience runs the
same season, books every fed's cards by the same rules, and the player
watches — news, charts, standings, HOF race. This is the mode that proves
the world systems are sound without a player propping them up: attendance,
payroll, ratings and rivalries must stay stable over a full 48-week season
with no human input.

## 4. Tournament

A single-elimination (or round-robin) bracket over one or more dates,
booked as show type 3 (Tournament, 10-segment cards). Feeds into Career
(win a tournament = a mission / a title shot) and Booker (book a tournament
to crown a champion). The bracket is a `FBannonShowCard` sequence; the
Experience owns the bracket state, the promotion manager owns the cards.

## 5. Exhibition

One match, no season, no consequences. Used for testing the match engine,
trying a crafted move, or a quick game. The promotion manager is not
required; the match uses the same fighter / moveset / CPU Logic systems.

---

## 6. CommonUI screens (the WE `Scene_*` screens, mapped)

Wrestling Empire's world screens are the reference for these. Each screen
is a CommonUI widget driven by the promotion manager; the table gives the
WE screen and the Bannon data behind it.

| Screen | WE reference | Bannon data |
|---|---|---|
| Calendar | `Scene_Calendar` | 48 dates, show types, opponent, results; `NextFreeDate`, `GetShowTypeName` |
| Card | `Scene_Card` | `FBannonShowCard`, segments, position labels, main-event gate |
| Finances | `Scene_Finances` | bank, payroll, attendance, profit per date |
| Titles | `Scene_Titles` / `Scene_Champions` | `FBannonTitle`, champ, champ date, belt colors |
| News | `Scene_News` | per-character news flags, results, injuries, deaths |
| Meeting | `Scene_Meeting` | negotiation: contract, salary, clause, agreement |
| Database | `Scene_Database` | roster, stats, relationships, experience |
| Charts | `Scene_Charts` | fed ratings, rankings, HOF race, attendance history |

Mobile-first: these screens are phone layouts first (single column, big
touch targets), then tablet/desktop. The Calendar is the hub — every other
screen hangs off it.

---

## 7. What is NOT in this spec

- The match engine itself (grapple system, strikes, pins) — that is the
  ContextualAnimation / BannonCore work, not the world layer.
- The 3D presentation of the arena, entrances and pyro — `BannonArenaAsset`
  and the entrance sequence live in BannonEngine; the Experiences only call
  them.
- Any Lyra code. When the Lyra shell lands, revisit this spec and turn each
  Experience into a GameFeature plugin; do not hand-write a second season
  system — the promotion manager is the single source of truth.
