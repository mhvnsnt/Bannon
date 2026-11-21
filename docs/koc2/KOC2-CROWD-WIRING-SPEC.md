# KoC2 Crowd-Psychology System — Wiring Spec (Bannon, UE5.8 + Lyra)

**Source game:** King of Colosseum II (Spike, PS2, 2004). **Lane:** E.
**Date:** 2026-11-19. **Status:** spec from research (FAQ + community
sources, SEARCH-VERIFIED); numeric weights are player-observed, not
datamined — the ISO extraction must confirm or correct them (see §7).

**The idea in one line:** the crowd is a judge, not wallpaper. KoC2 scores
every match on how good a *match* it was — and the score decides what you
earn. Bannon takes that judge and makes it live: the crowd reacts during
the match (Neckbreaker's Crowd Momentum, Lane C P8) AND renders a verdict
at the end (KoC2's Audience Ranking). Same idea from two directions.

**Related:** `KOC2-GRAPPLING-WIRING-SPEC.md` (the escalation gate, the
Powerball regain, and the reversal system all feed this spec),
`assets/moves/koc2-systems.json` (crowd-favor options, match-rule data).
Lane C owns the live crowd-momentum implementation (P8) — this spec
defines the *scoring brain* it plugs into and records the connection
points; it does not build Lane C's work.

---

## 1. Audience Ranking — the end-of-match verdict

- After every match, the game shows a **percentage**: how much the crowd
  appreciated the match.
- In **Survival Road** the ranking decides your rewards (what you unlock /
  earn). In other modes it is the score for "did you put on a good match"
  — the reason to play well rather than just to win.
- The ranking is computed from the whole match, not the finish: a squash
  win scores badly; a long competitive loss can score well.

**Bannon rule:** every match produces an Audience Ranking (0–100%). It is
a first-class match result, shown next to the winner, and it gates
progression rewards. Winning ugly must feel worse than losing great.

## 2. The seven scoring factors (player-observed)

From the FAQ's tips — the community's reverse-engineering of the formula
by playing. Treat the factors as confirmed, the weights as provisional
until the ISO yields the real formula.

| # | Factor | What the crowd wants | Bannon signal |
|---|---|---|---|
| 1 | **Parity** | No one-sided beatings. The closer both wrestlers' stamina at the end, the better. You must let the opponent get offense in. | `parity = 1 - abs(stamina_a - stamina_b) / max_stamina`, sampled at match end (and trended through the match). |
| 2 | **Variety** | Don't repeat the same move or clutch. Work everywhere: corners, outside, all attack types. | Unique-move count / total moves; unique-position count (ground/corner/apron/aerial/outside). Repetition decays the score. |
| 3 | **Length** | Longer is better — if it isn't one-sided or repetitive. 20+ game minutes scores well. | Match duration vs a per-match-length curve; gated by parity + variety (long + one-sided = bad). |
| 4 | **Escalation** | Start weak, build to strong — the same rule the grappling gate enforces. | Move-strength tier over time should slope upward; early finishers / late weak moves both cost. |
| 5 | **Style fidelity** | Fight to your wrestler's style: technical → pins/subs, junior → aerials, hardcore → blood/weapons. | Share of moves matching the wrestler's style tags vs off-style moves. |
| 6 | **Near-falls** | Lots of pinfalls; 2.999 kickouts are a crowd favorite. | Near-fall count (kickouts at 2.5+), weighted by how late in the match and how close to 3. |
| 7 | **Crowd Favor** | The crowd can be skewed toward a fed or a fighting style (a match option). Wrong style for the crowd tanks the rating. | Pre-match crowd profile; style-match multiplier on factors 4–5. |

**Anti-cheese:** factors 1–3 are mutually gating — you cannot farm one
(e.g. stalling for length, or spamming near-falls) without the others.
The formula must be a product of gates, not a sum of farmable points.

## 3. Live crowd state — the bridge to Neckbreaker / Lane C P8

KoC2's ranking is *retrospective* (judged at the end). Neckbreaker's
Crowd Momentum is *live*: "Feel the energy of the crowd rise and fall
with the match. The unique system influences your performance." Bannon
wants both, as one system:

- **Live heat** (Lane C P8 owns the implementation): a 0–100 crowd-energy
  value that rises/falls with match events (big moves, near-falls,
  comebacks, taunts at the right moment) and feeds back into wrestler
  performance (comeback boosts, finisher access).
- **End verdict** (this spec): the Audience Ranking, computed from the
  seven factors above — which are, in effect, the *integral* of the live
  heat curve plus the structural factors (parity, variety, length).
- **Connection point:** the live heat curve is an input to the final
  ranking (a match that built to a hot finish scores better than one that
  peaked early and died), and the final ranking's factors are the design
  targets the live system tunes toward. Lane C's P8 work and this spec
  meet at the heat-curve → ranking function. **Do not build two crowd
  systems** — one crowd state, two readouts (live + final).

**FLAG TO COORDINATOR / LANE C:** agree the shared crowd-state interface
(heat value, event feed, per-factor accumulators) before either lane
writes implementation. This spec proposes the accumulator set in §5.

### 3.1 The shared live value: `crowdFavor` (W5, 2026-11-19 — the FLAG is answered)

The shared interface is agreed, and the live side is implemented. There are
TWO things in this spec called "crowd favor" — do not confuse them:

- **`crowdFavor` (0..1, live)** — the shared currency. It is the crowd's
  live energy: the average of `UBannonCrowd`'s `Excitement` (the instant
  pop) and `Investment` (the slow match-long arc). P8 spends it on in-match
  performance (stamina regen, damage, kickouts); the KoC2 layer spends it
  on career advancement (Audience Ranking, Survival Road rewards, Match
  Maker targets). One crowd, two directions. **The KoC2 layer reads this
  value — it does not invent a second crowd score.**
- **`crowd_favor` (match option, §2 factor 7 / §4 / §5)** — the pre-match
  crowd profile (skewed toward a fed or a fighting style). A static match
  setting, not a live value. Where the two appear together, call this one
  the **crowd-favor profile** to keep them apart.

Concrete read path (all live in-repo, W5):

```
native:  bannon::crowdPerformanceMods(excitement, investment).crowdFavor
           (native/include/bannon_crowd.h — the law; excitement/investment
           are UBannonCrowd's Excitement/Investment, 0..1)
per-fighter UE: UBannonCrowdCoupling::GetCrowdFavor()
match-level UE: UBannonCombatResolver::GetCrowdFavor()
           (same number, from the match manager's crowd — the read the
           Audience Ranking function should use at match end)
```

The ranking function also gets its near-fall count live from the same
component (`UBannonCombatResolver::GetNearFallCount()` — kickouts at 2.5+,
factor 6), and the match's move record from the Shot Caller's log
(`UBannonShotCaller::GetLogEntry`, §5's `unique_moves` / `move_counts` feed
from the resolver's reports). The remaining §5 accumulators (parity trend,
escalation curve, style hits/misses, heat curve samples) are still to be
built — they ride on the same resolver event feed when they land, not on a
second crowd system.

## 4. The crowd as a resource faucet (Powerball regain)

KoC2's Powerball regain (§4 of the grappling spec) is a crowd mechanic:
survive something huge, taunt within 30 seconds, get one more big move
back. The crowd literally hands you your finisher.

**Bannon rule:** implement the regain check in the crowd module. The
trigger is (heroic-survival event) + (taunt within window) + (crowd heat
above threshold). This makes taunts mechanically meaningful — a taunt is
not an emote, it is how you ask the crowd for more.

Related KoC2 facts that feed the live system:
- **Popularity** (Low/Medium/High, per wrestler) sets how much the crowd
  cheers for you — a baseline heat modifier.
- **Taunts** (4 per wrestler, right stick) are COM-Logic-driven for AI
  wrestlers (taunt sets 1–2: by opponent state, after specialty/finisher).
  AI wrestlers play to the crowd on a schedule — Bannon's AI should too.
- **Favorite color** sets streamer colors during introductions — a
  presentation detail that makes the crowd feel like *your* crowd.
- **Crowd Favor** (match option): skew the crowd toward a fed or style.
  In Match Maker, booking the wrong style for the crowd is a real failure
  mode, not a cosmetic choice.

## 5. Proposed accumulator set (shared with Lane C P8)

Per match, the crowd module tracks (all plain numbers, no engine deps):

```
crowd_state = {
  heat: 0..100,              # live energy (Lane C owns the dynamics)
  heat_curve: [samples],     # heat over match time (for the final verdict)
  parity_trend: [samples],   # stamina gap over time
  unique_moves: set,         # move IDs used
  move_counts: {id: n},      # repetition tracking
  positions_used: set,       # ground/corner/apron/aerial/outside/ring
  near_falls: [{time, count}],  # kickouts at 2.5+
  escalation_curve: [tiers], # move-strength tier over time
  style_hits: n, style_misses: n,  # vs wrestler style tags
  blood_drawn: bool, weapons_used: n,  # hardcore style fidelity
  taunts: [{time, heat_before, heat_after}],
  heroic_survivals: [{type, time}],  # powerball-regain triggers
  crowd_favor: {fed | style | none},  # the MATCH OPTION (crowd-favor profile, §3.1)
  crowd_favor_live: 0..1,  # the LIVE value — read via UBannonCombatResolver::GetCrowdFavor (W5)
  near_fall_count: n,  # live from UBannonCombatResolver::GetNearFallCount (W5)
  popularity: {a: Low|Med|High, b: Low|Med|High}
}
audience_ranking = f(crowd_state)  # 0..100, formula TBD from ISO data
```

## 6. Match Maker — the crowd as a business

KoC2's promoter mode turns the ranking into progression: each show has
**attendance + average-rating targets**; you book the card, play the
matches (AI-booked matches rate poorly — you are expected to play them),
and the next show raises the targets. Roster grows as targets rise.
Mentors (Chono / Misawa / Mutoh / Hashimoto per fed) give booking advice.

**Bannon note:** this is the booker-mode adjacency to Shot Caller
(Ultra Violence deep dive) and Neckbreaker's booker mode. The crowd
system is the scoring engine for all three. No new work here — record the
connection: Match Maker targets = Audience Ranking applied to a whole
card (average ranking across matches + attendance from popularity).

## 7. What the ISO extraction must yield (for this spec)

Extraction complete 2026-11-19 (49,214 files). Status per item:

- [~] The real Audience Ranking formula — **partially found**: the
      threshold tables (`.000` files 02893–02900, 44 blocks) map a raw
      value to a score 50–90 in 8-row blocks, with block scales
      (1600/2000/5600/6000/7000/10000/15000/28000/60000) that look
      like venue capacities — likely the attendance → audience-score
      model. Parsed to `data/threshold-tables.json` (western-heart).
      The venue-scale reading is interpretation; the code path that
      reads these tables is not traced, and the seven factors' weights
      are still provisional.
- [ ] Crowd Favor option values (which feds/styles exist as crowd types)
- [ ] Popularity values per wrestler (in the undecoded file-02010
      binary records — the record family is identified, field layout
      is a follow-up RE task)
- [ ] Survival Road reward thresholds (which rankings unlock what)
- [ ] Match Maker show targets (attendance + rating progressions —
      the threshold tables may be part of this; see above)
- [ ] The heat/reaction event table, if one exists in data (which events
      move the crowd, and by how much)
- [x] The commentary system that voices the crowd's reaction:
      8,983 commentary lines with situation codes (file 02030),
      mapped to the 9,000-clip ADX audio index (`data/afs-ids.json`).
      The crowd's *words* are extracted even though the heat *values*
      are not yet decoded.

Until the remaining items are decoded, the seven factors above are the
design truth and the weights are explicitly provisional — flagged as
such wherever they appear.
