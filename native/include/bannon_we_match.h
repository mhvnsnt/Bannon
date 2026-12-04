// Copyright BANNON.
// Wrestling Empire match engine — the laws of the in-ring engine, as Bannon's
// own equivalents. Teardown of Wrestling Empire v1.77 (Steam app 1620340),
// decompiled from Assembly-CSharp.dll on the Oracle VM (ilspycmd 8.2, lane
// W3b, 2026-11-19). Source anchors name the obfuscated class/method each law
// came from; the code here is Bannon's own restatement, not a copy.
//
// The two classes this lane decompiled:
//   DFOGOCNBECG (92k lines) — the per-wrestler in-ring engine: movement, AI,
//     grapples, damage, pins, submissions, weapons, costumes.
//   NEGAFEHECNL (35k lines) — the promo/meeting/dialogue engine: promos,
//     court cases, territory invasions (see bannon_we_promo.h).
// Supporting classes read for the rules layer: FFCEGMEAIBP (match config /
// rules / finish singleton), NJBJIIIACEP (scene/actor manager), IMNHOCBFGHJ
// (weekly news + post-show results), MBLIOKEDHHB (move database), World
// (attendance draw), Atlas (territories), Characters (stat names).
//
// Conventions (W3's): header-only, namespace bannon, inline functions, no
// allocations, ticks are 60fps frames (the source counts in frames). Random
// inputs are explicit rolls or an injected WeRand (xorshift32, same algorithm
// as AtlasRand) so every law is testable. Bannon-original parts are labeled.
//
// What this header does NOT do: run the live match. The tick-by-tick
// animation/AI loop lives in the UE match manager + AI brain (which call
// these laws); the sim resolver here settles matches that are simulated, and
// the state machines here are the rules the live loop consults.
#pragma once
#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstring>
namespace bannon {

// --- injected RNG (xorshift32; same algorithm as AtlasRand) -----------------
struct WeRand {
  uint32_t s;
  explicit WeRand(uint32_t seed = 1) : s(seed ? seed : 1) {}
  uint32_t next() { s ^= s << 13; s ^= s >> 17; s ^= s << 5; return s; }
  // Inclusive int roll [lo, hi], matching the source's PMEEFNOLAGF.
  int range(int lo, int hi) {
    if (hi <= lo) return lo;
    return lo + (int)(next() % (uint32_t)(hi - lo + 1));
  }
  float rangeF(float lo, float hi) {
    return lo + (hi - lo) * ((next() >> 8) * (1.0f / 16777216.0f));
  }
  bool chance1in(int n) { return n <= 1 || range(0, n - 1) == 0; }
};

// --- stats (Characters.statName) --------------------------------------------
// 0 Health, 1 Popularity, 2 Strength, 3 Skill, 4 Agility, 5 Stamina,
// 6 Attitude. In-match values copy the character's stats; in booker career
// popularity is replaced by the effective popularity (size bonuses).
enum WeStat { WE_STAT_HEALTH = 0, WE_STAT_POPULARITY = 1, WE_STAT_STRENGTH = 2,
              WE_STAT_SKILL = 3, WE_STAT_AGILITY = 4, WE_STAT_STAMINA = 5,
              WE_STAT_ATTITUDE = 6 };
inline const char* weStatName(int stat) {
  switch (stat) {
    case 0: return "Health"; case 1: return "Popularity"; case 2: return "Strength";
    case 3: return "Skill"; case 4: return "Agility"; case 5: return "Stamina";
    case 6: return "Attitude"; default: return "Unknown";
  }
}

// --- match rules (FFCEGMEAIBP) ----------------------------------------------
// Format (BPJFLJPKKJK): what decides the match.
//   0 no aim — decided by stoppage or the clock only
//   1 first fall wins
//   2 first to 2 falls
//   3 most falls in N minutes (Iron Man)
//   4 LAST to score wins
//   5 elimination
enum WeMatchFormat { WE_FMT_NO_AIM = 0, WE_FMT_FIRST_FALL = 1, WE_FMT_FIRST_TO_2 = 2,
                     WE_FMT_IRON_MAN = 3, WE_FMT_LAST_FALL = 4, WE_FMT_ELIMINATION = 5 };
// Fall type (LGHMLHICAFL): which falls count. NOTE: 0 means NO pin/sub falls
// in the sim resolver (a fight decided by stoppage/escape/DQ only) — the pin
// gate requires 1 or 2, the submission gate requires 2 or 3.
//   0 no pin/sub falls, 1 pin only, 2 pin or submission, 3 submission only
enum WeFallType { WE_FALL_NONE = 0, WE_FALL_PIN = 1, WE_FALL_PIN_OR_SUB = 2, WE_FALL_SUB = 3 };
// Stoppage (DOLNEDHNKMM): how a beaten wrestler is stopped.
//   1 no health left = eliminated, 2 down for a 10-count, >=3 excessive
//   bleeding stops it, <0 furniture smash decides it, 0 no stoppage rule.
enum WeStoppage { WE_STOP_NONE = 0, WE_STOP_HEALTH = 1, WE_STOP_TEN_COUNT = 2,
                  WE_STOP_BLEEDING = 3, WE_STOP_FURNITURE = -1 };
// Outside rule (GDKCEGBINCM): what the floor means.
//   1-2 count-out only, 3 thrown out = eliminated, 4 first to escape wins,
//   0 anything goes outside.
enum WeOutside { WE_OUT_ANYTHING = 0, WE_OUT_COUNT = 1, WE_OUT_THROWN = 3, WE_OUT_ESCAPE = 4 };
// DQ mode (CADLONHABMC): 0 falls anywhere + no DQ, 1 no DQ + falls inside
// only, 2 must stay inside + weapons illegal.
enum WeDqMode { WE_DQ_NONE_ANYWHERE = 0, WE_DQ_NONE_INSIDE = 1, WE_DQ_ON = 2 };
// Move restriction (PDNEOPFBGJF): 1 strikes only, 2 grapples only, 0 no limit.
enum WeMoveRestriction { WE_MOVE_ANY = 0, WE_MOVE_STRIKES = 1, WE_MOVE_GRAPPLES = 2 };
// Team/gauntlet (OLJFOJOLLOM): >0 team match (2 = tag), -1 gauntlet,
// -2 mystery gauntlet, 0 singles.
enum WeTeamMode { WE_TEAM_MYSTERY_GAUNTLET = -2, WE_TEAM_GAUNTLET = -1,
                  WE_TEAM_SINGLES = 0, WE_TEAM_TAG = 2 };

struct WeMatchRules {
  int format = WE_FMT_FIRST_FALL;
  int fallType = WE_FALL_PIN_OR_SUB;
  int stoppage = WE_STOP_HEALTH;
  int outside = WE_OUT_COUNT;
  int dqMode = WE_DQ_ON;
  int moveRestriction = WE_MOVE_ANY;
  int teamMode = WE_TEAM_SINGLES;
  int timeLimitMin = 15;      // default 15 minutes; 0 = no limit
  int titleIndex = 0;         // 0 = no title, 1-3 singles, 4-5 tag (roster.EGIGCIPNDCJ)
  bool hasReferee = true;
  bool hasStipulation = false;
};

inline bool wePinAllowed(const WeMatchRules& r) { return r.fallType == 1 || r.fallType == 2; }
inline bool weSubAllowed(const WeMatchRules& r) { return r.fallType >= 2; }
inline bool weDqPossible(const WeMatchRules& r) { return r.dqMode != 0; }
inline bool weFallsInsideOnly(const WeMatchRules& r) { return r.dqMode != 0; }

// The match description, in the shape of the source's PINELIAMNBN builder:
// an AIM line (what wins it) and a CONDITIONS line (what else applies).
// Bannon's own wording; the source's rule combinations are the same.
inline void weMatchRulesDescribe(const WeMatchRules& r, char* aim, int aimCap, char* cond, int condCap) {
  const char* a = "No fall needed";
  switch (r.format) {
    case 0: a = "No fall needed"; break;
    case 1: a = "First fall wins"; break;
    case 2: a = "First to 2 falls"; break;
    case 3: a = "Most falls in the time limit"; break;
    case 4: a = "Last fall wins"; break;
    case 5: a = "Elimination"; break;
    default: a = "First fall wins"; break;
  }
  std::snprintf(aim, aimCap, "%s", a);
  char buf[512]; buf[0] = '\0';
  auto add = [&](const char* s) {
    if (buf[0] != '\0') std::strncat(buf, ", ", sizeof(buf) - std::strlen(buf) - 1);
    std::strncat(buf, s, sizeof(buf) - std::strlen(buf) - 1);
  };
  switch (r.fallType) {
    case 0: add("no pin or submission falls"); break;
    case 1: add("pinfall only"); break;
    case 3: add("submission only"); break;
    default: break;
  }
  if (r.stoppage == 1) add("no health left means elimination");
  if (r.stoppage == 2) add("down for a 10-count");
  if (r.stoppage >= 3) add("excessive bleeding stops it");
  if (r.stoppage < 0) add("furniture smash decides it");
  if (r.outside == 3) add("thrown out means elimination");
  if (r.outside == 4) add("first to escape wins");
  if (r.outside >= 1 && r.outside <= 2) add("count-out outside the ring");
  if (r.dqMode == 0) add("falls anywhere, no disqualification");
  if (r.dqMode == 2) add("weapons illegal");
  if (r.moveRestriction == 1) add("strikes only");
  if (r.moveRestriction == 2) add("grapples only");
  if (r.teamMode == -1) add("gauntlet");
  if (r.teamMode == -2) add("mystery gauntlet");
  if (r.timeLimitMin > 0) {
    char t[64]; std::snprintf(t, sizeof(t), "%d minute time limit", r.timeLimitMin); add(t);
  }
  if (r.titleIndex > 0) add("title on the line");
  if (buf[0] == '\0') std::snprintf(buf, sizeof(buf), "standard rules");
  std::snprintf(cond, condCap, "%s", buf);
}

// --- finishes (FFCEGMEAIBP.FAILCDALMKJ) --------------------------------------
// 0 no contest, 1 pin, 2 submission, 3 knockout (or "stopped" under the
// bleeding rule), 4 effectively dead in v1.77 (always rejected in sims, never
// assigned live — kept as a reserved code), 5 over-the-top / escape, 6 DQ
// (count-out losses are also recorded as 6), 7 furniture smash, -1 forfeit.
enum WeFinish { WE_FINISH_FORFEIT = -1, WE_FINISH_NO_CONTEST = 0, WE_FINISH_PIN = 1,
                WE_FINISH_SUBMISSION = 2, WE_FINISH_KO = 3, WE_FINISH_RESERVED = 4,
                WE_FINISH_ESCAPE = 5, WE_FINISH_DQ = 6, WE_FINISH_FURNITURE = 7 };
inline const char* weFinishName(int finish) {
  switch (finish) {
    case -1: return "Forfeit"; case 0: return "No contest"; case 1: return "Pinfall";
    case 2: return "Submission"; case 3: return "Knockout"; case 4: return "Reserved";
    case 5: return "Over the top / escape"; case 6: return "Disqualification";
    case 7: return "Furniture smash"; default: return "Unknown";
  }
}

// The sim resolver's gates (FFCEGMEAIBP.OLHNDCHLPMH): a rolled finish is
// rejected unless the rules allow it.
inline bool weFinishAllowed(const WeMatchRules& r, int finish) {
  switch (finish) {
    case 1: return r.fallType == 1 || r.fallType == 2;
    case 2: return r.fallType >= 2;
    case 3: return r.stoppage > 0;
    case 4: return false;  // always rejected
    case 5: return r.outside > 2;
    case 6: return r.dqMode != 0;
    case 7: return r.stoppage < 0;
    default: return false;
  }
}

// Result text, in the shape of IMNHOCBFGHJ.CIIDDMMENME (Bannon's own words
// follow the same patterns): "A pinned B", "A made B submit", "A knocked out
// B", "A stopped B" (bleeding rule), "B was disqualified", "B forfeited to A",
// "A beat B 2-1" (multi-fall formats), "A tied with B", "A sparred with B".
inline void weResultText(const char* winner, const char* loser, int finish,
                         const WeMatchRules& r, int winnerFalls, int loserFalls,
                         bool isSparring, char* out, int cap) {
  if (isSparring) { std::snprintf(out, cap, "%s sparred with %s.", winner, loser); return; }
  if (finish == WE_FINISH_NO_CONTEST) {
    if (r.format >= 2 && r.format <= 3) std::snprintf(out, cap, "%s tied with %s %d-%d.", winner, loser, winnerFalls, loserFalls);
    else std::snprintf(out, cap, "%s tied with %s.", winner, loser);
    return;
  }
  if (finish == WE_FINISH_FORFEIT) { std::snprintf(out, cap, "%s forfeited to %s.", loser, winner); return; }
  if (r.format == WE_FMT_FIRST_TO_2 || r.format == WE_FMT_IRON_MAN) {
    std::snprintf(out, cap, "%s beat %s %d-%d.", winner, loser, winnerFalls, loserFalls); return;
  }
  switch (finish) {
    case 1: std::snprintf(out, cap, "%s pinned %s.", winner, loser); break;
    case 2: std::snprintf(out, cap, "%s made %s submit.", winner, loser); break;
    case 3:
      if (r.stoppage == 3) std::snprintf(out, cap, "%s stopped %s.", winner, loser);
      else std::snprintf(out, cap, "%s knocked out %s.", winner, loser);
      break;
    case 5: std::snprintf(out, cap, "%s threw %s over the top.", winner, loser); break;
    case 6: std::snprintf(out, cap, "%s was disqualified.", loser); break;
    case 7: std::snprintf(out, cap, "%s smashed %s through the furniture.", winner, loser); break;
    default: std::snprintf(out, cap, "%s defeated %s.", winner, loser); break;
  }
}

// --- simulated matches (FFCEGMEAIBP.OLHNDCHLPMH, "Simulating result") -------
// A simmed match settles in four steps: score, length, winner/loser, finish.
// The favourite is the wrestler with the highest per-actor score
// (pop-25)/100 * (50 + health/2).

// Per-actor sim score: (popularity - 25)/100 * (50 + health/2). Health is the
// persistent 0-100 health (DDGDGJAKPIA), popularity the effective popularity.
inline float weSimActorScore(float popularity, float health) {
  return (popularity - 25.0f) / 100.0f * (50.0f + health / 2.0f);
}

// The match score: 6000 * (average actor score / 75), modifiers x0.9 with no
// referee, x1.05 with a stipulation, x1.05 with a title on the line, then a
// 1d4 spread: 1 -> [0.75, 1], 2-3 -> [0.5, 1.1], 4 -> [0.25, 1.25].
// rollD4 is 1-4, roll01 is a 0-1 roll mapped into the band.
inline float weSimScore(float avgActorScore, bool hasReferee, bool hasStipulation,
                        bool titleOnLine, int rollD4, float roll01) {
  float s = avgActorScore / 75.0f;
  if (!hasReferee) s *= 0.9f;
  if (hasStipulation) s *= 1.05f;
  if (titleOnLine) s *= 1.05f;
  float spread;
  if (rollD4 <= 1) spread = 0.75f + 0.25f * roll01;
  else if (rollD4 >= 4) spread = 0.25f + 1.0f * roll01;
  else spread = 0.5f + 0.6f * roll01;
  float score = 6000.0f * s * spread;
  return score < 0.0f ? 0.0f : score;
}

// Sim length: base minutes + Random(0,10), seconds Random(0,59); capped at
// the time limit when it runs over, or always for Iron Man / last-fall
// formats (they run the full limit).
inline void weSimLength(int baseMinutes, const WeMatchRules& r, int rollMin, int rollSec,
                        int& outMin, int& outSec) {
  outMin = baseMinutes + rollMin;
  outSec = rollSec;
  if (r.teamMode >= 0 && r.timeLimitMin > 0 &&
      (outMin > r.timeLimitMin || r.format == WE_FMT_IRON_MAN || r.format == WE_FMT_LAST_FALL)) {
    outMin = r.timeLimitMin;
    outSec = 0;
  }
}

// One actor in the sim pick: isWrestler (role 1), eliminated, hasMomentum
// (momentum >= 0), team (same team = same side). The winner pick rolls a
// random actor up to 100 times: rejects a non-favourite 50% of the time,
// rejects a non-champion 50% of the time in a title match (champion-retention
// bias), rejects anyone who is not a wrestler, is eliminated, or (in a team
// match) has no momentum. Returns the actor index, or -1 if no pick survived.
// favouriteIdx is the index of the highest per-actor score; championIdx is
// the title holder's index, or -1 when there is no title match.
struct WeSimActor { bool isWrestler = true; bool eliminated = false; bool hasMomentum = true; int team = 0; };
inline int weSimPickWinner(const WeSimActor* actors, int count, int favouriteIdx,
                           int championIdx, int teamMode, WeRand& rng) {
  for (int tries = 0; tries < 100; tries++) {
    int pick = rng.range(0, count - 1);
    const WeSimActor& a = actors[pick];
    if (!a.isWrestler || a.eliminated) continue;
    if (teamMode >= 2 && !a.hasMomentum) continue;
    if (rng.range(0, 1) == 0 && pick != favouriteIdx) continue;
    if (championIdx >= 0 && rng.range(0, 1) == 0 && pick != championIdx) continue;
    return pick;
  }
  return -1;
}
// The loser pick: a random wrestler on the other side with momentum > 0.
inline int weSimPickLoser(const WeSimActor* actors, int count, int winnerIdx, WeRand& rng) {
  for (int tries = 0; tries < 100; tries++) {
    int pick = rng.range(0, count - 1);
    const WeSimActor& a = actors[pick];
    if (!a.isWrestler || !a.hasMomentum) continue;
    if (a.team == actors[winnerIdx].team) continue;
    return pick;
  }
  return -1;
}

// The finish roll: roll 1-7, re-roll up to 100 times while the rules reject
// it; then a 1-in-10 no-contest (winner and loser both cleared, finish 0).
// noContestRoll is 0-9; 0 means no contest.
inline int weSimFinish(const WeMatchRules& r, WeRand& rng, int noContestRoll) {
  int finish = 0;
  for (int tries = 0; tries < 100; tries++) {
    int roll = rng.range(1, 7);
    if (weFinishAllowed(r, roll)) { finish = roll; break; }
  }
  if (noContestRoll == 0) return WE_FINISH_NO_CONTEST;
  return finish;
}

// Falls bookkeeping after the winner/loser are known (same method):
// a winner with 0 falls gets the loser's falls + 1; first-to-2 sets the
// winner to 2 and the loser to Random(loserFalls, 1); Iron Man / last-fall
// add Random(0,3) to the loser and set the winner to loser + Random(1,3).
inline void weSimFalls(int format, int& winnerFalls, int& loserFalls, WeRand& rng) {
  if (winnerFalls == 0) winnerFalls = loserFalls + 1;
  if (format == WE_FMT_FIRST_TO_2) {
    winnerFalls = 2;
    loserFalls = rng.range(loserFalls, 1);
  } else if (format == WE_FMT_IRON_MAN || format == WE_FMT_LAST_FALL) {
    loserFalls += rng.range(0, 3);
    winnerFalls = loserFalls + rng.range(1, 3);
  }
}

// --- pin state machine (DFOGOCNBECG.MMLJBBELNPP + MOMJAAKLNFC) --------------
// A pin counts when the victim's pin timer passes 35 + 5*count ticks; count 3
// ends the fall (pending finish 1), confirmed after a 15-tick delay. A rope
// break needs DQ rules on, the victim's rope timer past 15 ticks, and either
// wrestler able to reach the ropes — the pin breaks with a "Rope Break!".
inline int wePinCountThreshold(int count) { return 35 + 5 * count; }  // ticks
inline const int WE_FINISH_CONFIRM_TICKS = 15;   // pin/sub/KO confirmation delay
inline const int WE_DQ_CONFIRM_TICKS = 20;       // DQ confirmation delay
inline const int WE_ROPE_BREAK_TICKS = 15;       // rope timer needed for a break
inline const int WE_BELL_CELEBRATION_TICKS = 30 * 60;  // 30s celebration after the bell

struct WePinState {
  int count = 0;        // 0, 1, 2, 3 (3 = fall)
  int timer = 0;        // victim's pin timer, ticks
  int ropeTimer = 0;    // victim's rope timer, ticks
  bool ropeBreakUsed = false;
};
// Tick the pin: returns 0 = still counting, 1 = count advanced, 2 = rope
// break (pin broken), 3 = fall (count 3 reached). dt is ticks elapsed.
inline int wePinTick(WePinState& p, const WeMatchRules& r, int dt,
                     bool canReachRopes, bool victimDown) {
  if (!victimDown) { p.count = 0; p.timer = 0; return 0; }
  p.timer += dt;
  if (r.dqMode == WE_DQ_ON && !p.ropeBreakUsed && p.ropeTimer > WE_ROPE_BREAK_TICKS && canReachRopes) {
    p.ropeBreakUsed = true;
    p.count = 0; p.timer = 0;
    return 2;
  }
  if (p.count < 3 && p.timer > wePinCountThreshold(p.count)) {
    p.count++;
    p.timer = 0;
    return p.count >= 3 ? 3 : 1;
  }
  return 0;
}

// Which side of a downed victim to pin from (GNOECABOMDD): 1 = head, 2 = east
// side, 4 = west side. Head reach is 6x scale, sides 4x scale; facing the
// victim within 135 degrees counts the distance at 0.9x (effectively longer
// reach).
inline int wePinSide(float distHead, float distEast, float distWest, float scale, bool facingVictim) {
  const float f = facingVictim ? 0.9f : 1.0f;
  if (distHead * f <= 6.0f * scale) return 1;
  if (distEast * f <= 4.0f * scale) return 2;
  if (distWest * f <= 4.0f * scale) return 4;
  return 0;
}

// --- count-out / 10-count (same method) -------------------------------------
// Outside the ring, the count advances every 60 * outsideRule ticks, cap 10;
// the crowd reacts at 8+. A downed wrestler (stoppage rule 2) is counted
// every 40 ticks, cap 10. Reaching 10 ends the match (count-out losses are
// recorded as finish 6, DQ).
inline int weCountOutThreshold(const WeMatchRules& r) { return 60 * (r.outside > 0 ? r.outside : 1); }
inline const int WE_TEN_COUNT_THRESHOLD = 40;  // ticks per count for a downed wrestler
inline const int WE_COUNT_CAP = 10;
struct WeCountState { int count = 0; int timer = 0; };
// Returns true when the count hits 10 (match over).
inline bool weCountTick(WeCountState& c, int thresholdTicks, int dt) {
  c.timer += dt;
  while (c.timer >= thresholdTicks && c.count < WE_COUNT_CAP) {
    c.timer -= thresholdTicks;
    c.count++;
  }
  return c.count >= WE_COUNT_CAP;
}

// --- DQ: the referee must WITNESS the foul (DFOGOCNBECG.PMFEBGLEGEO) -------
// Roles (FIEMGOLBHIO): 0 absent/no-show, 1 wrestler, 2 second/manager,
// 3 referee, <0 ringside. A foul is a DQ only when the referee is in the
// ring, within 90 units, facing, with line of sight. No referee present at
// all means an instant DQ. BANNON note: the 90-unit range and the facing /
// line-of-sight tests are the source's; the units are the source's world
// units, not metres.
enum WeRole { WE_ROLE_ABSENT = 0, WE_ROLE_WRESTLER = 1, WE_ROLE_SECOND = 2,
              WE_ROLE_REFEREE = 3, WE_ROLE_RINGSIDE = -1 };
inline const float WE_REF_WITNESS_RANGE = 90.0f;
inline bool weRefWitnessesFoul(bool refPresent, bool refInRing, float refDistance,
                               bool refFacing, bool refLineOfSight) {
  if (!refPresent) return true;  // no referee: instant DQ
  return refInRing && refDistance <= WE_REF_WITNESS_RANGE && refFacing && refLineOfSight;
}

// --- damage model (DFOGOCNBECG.MHNNBEOCPGA) ---------------------------------
// The health pool: 5000 x 2 x health/100 — 10,000 at full health. The
// persistent health (DDGDGJAKPIA) is the pool / 100. Pain is a 0-10 score per
// hit; pain POINTS are what the pool actually loses.
inline const float WE_HEALTH_POOL_FULL = 10000.0f;
inline float weHealthPool(float healthPct) { return 100.0f * healthPct; }
inline float wePersistentHealth(float pool) { return pool / 100.0f; }

// Setup bonuses: +1 pain for four specific move+setup combos (Body Slam 211
// from 632, Powerslam 218 from 622/692, Backbreaker 220 from 690, Shoulder
// Slam 226 from 691). Caps: animations 280/244/245 cap at 6, setup 465 caps
// at 5.
inline int weMovePainSetupBonus(int moveId, int setupId) {
  if (moveId == 211 && setupId == 632) return 1;
  if (moveId == 218 && (setupId == 622 || setupId == 692)) return 1;
  if (moveId == 220 && setupId == 690) return 1;
  if (moveId == 226 && setupId == 691) return 1;
  return 0;
}
inline int weMovePainCap(int moveId, int setupId) {
  if (moveId == 280 || moveId == 244 || moveId == 245) return 6;
  if (setupId == 465) return 5;
  return 10;
}

// Pain for one hit: base (0-10, from the move) + jitter (-1..1, already
// rolled by the caller) + setup bonus, capped by the move/setup cap; a
// finisher (finisher meter full, i.e. spirit > 100) forces pain 10; then
// x (0.75 + Strength/400), x the bonus multiplier (1.5-3, rolled when
// Random(0, attacker Strength) > Random(0, victim Stamina x 100)), capped
// at 10, halved when the hit was not clean.
inline float weMovePain(float basePain, float jitter, int moveId, int setupId,
                        float attackerStrength, float bonusMult,
                        bool cleanHit, bool finisherMeter) {
  float pain = basePain + jitter + (float)weMovePainSetupBonus(moveId, setupId);
  int cap = weMovePainCap(moveId, setupId);
  if (pain > (float)cap) pain = (float)cap;
  if (finisherMeter) pain = 10.0f;
  pain *= 0.75f + attackerStrength / 400.0f;
  pain *= bonusMult;
  if (pain > 10.0f) pain = 10.0f;
  if (pain < 0.0f) pain = 0.0f;
  if (!cleanHit) pain *= 0.5f;
  return pain;
}

// Pain points: pain x (Strength+90)/2, x1.1 when the victim is bleeding, x1.1
// on a hard surface (canvas 5/6, ground 2/3). The victim's tolerance drops by
// the pain (not the points); accumulated pain above tolerance puts them down.
inline float wePainPoints(float pain, float attackerStrength, bool victimBleeding, bool hardSurface) {
  float pts = pain * (attackerStrength + 90.0f) / 2.0f;
  if (victimBleeding) pts *= 1.1f;
  if (hardSurface) pts *= 1.1f;
  return pts;
}

// Down time from pain (ADIJDEJIPKO): pain x (1.25 - remainingTolerance/10000)
// x a 0.75-1.25 roll. A fresh victim (full tolerance) stays down 0.25x as
// long as a spent one (1.25x).
inline float weDownTime(float pain, float remainingTolerance, float rollF) {
  float factor = 1.25f - remainingTolerance / WE_HEALTH_POOL_FULL;
  return pain * factor * rollF;
}

// KO check: the caller rolls uniformly in [-2*health, 100]; KO when the roll
// beats the victim's Stamina. The analytic chance is (100 - stamina) /
// (100 + 2*health).
inline bool weKoCheck(float stamina, float roll) { return roll > stamina; }
inline float weKoChance(float healthPct, float stamina) {
  float span = 100.0f + 2.0f * healthPct;
  if (span <= 0.0f) return 0.0f;
  float c = (100.0f - stamina) / span;
  if (c < 0.0f) return 0.0f;
  if (c > 1.0f) return 1.0f;
  return c;
}

// Momentum: attacker spirit += pain/10, victim spirit -= pain/15. Crowd pops
// at pain >= 6 and >= 8. HP regen is Stamina/100 per tick.
inline float weSpiritGainAttacker(float pain) { return pain / 10.0f; }
inline float weSpiritLossVictim(float pain) { return pain / 15.0f; }
inline int weCrowdPopLevel(float pain) { return pain >= 8.0f ? 2 : (pain >= 6.0f ? 1 : 0); }
inline float weHpRegenPerTick(float stamina) { return stamina / 100.0f; }

// The finisher meter is full when spirit exceeds 100 (LLGHFGNMCGF > 0).
inline bool weFinisherMeterFull(float spirit) { return spirit > 100.0f; }

// --- reversal / move break (DFOGOCNBECG.JPPFMOKHMNE) ------------------------
// Hold strength: ((attackerStat - 40) + (110 - victimSkill)) x 20 x size
// factor (my scale/opp scale x my mass/opp mass, squared at higher
// size-matters settings). The hold breaks when Random(0, strength) <= the
// threshold — usually called as (2, 2): Strength vs threshold 2. Modifiers:
// bleeding x0.75, attacker "on fire" x10, victim on fire /10, cuffed /10,
// same move as the last one /2. On a break the momentum swings: half the pop
// goes to the breaker and the heat rises by pop x crowd factor.
struct WeBreakMods {
  bool attackerBleeding = false; bool attackerOnFire = false;
  bool victimOnFire = false; bool victimCuffed = false; bool sameMoveAsLast = false;
};
inline float weHoldStrength(float attackerStat, float victimSkill, float sizeFactor,
                            const WeBreakMods& mods) {
  float s = ((attackerStat - 40.0f) + (110.0f - victimSkill)) * 20.0f * sizeFactor;
  if (mods.attackerBleeding) s *= 0.75f;
  if (mods.attackerOnFire) s *= 10.0f;
  if (mods.victimOnFire) s *= 0.1f;
  if (mods.victimCuffed) s *= 0.1f;
  if (mods.sameMoveAsLast) s *= 0.5f;
  return s < 0.0f ? 0.0f : s;
}
// The hold breaks when a roll drawn in [0, holdStrength] comes in at or
// under the threshold (usually 2).
inline bool weBreaksHold(float threshold, float roll) { return roll <= threshold; }
inline float weBreakChance(float holdStrength, float threshold) {
  if (holdStrength <= 0.0f) return 1.0f;
  float c = threshold / holdStrength;
  return c > 1.0f ? 1.0f : c;
}

// --- pin attempt (DFOGOCNBECG.MOMJAAKLNFC) ----------------------------------
// Gates: a clean hit, pins allowed by the fall type, both wrestlers legal,
// not on the same team. The CPU goes for the pin on a 1-in-(k+1) roll, OR
// when the victim's remaining tolerance is low (Random(0, tolerance) < 200).
// A forced pin (k = 0) also re-randomizes the victim's down time from the two
// wrestlers' Skill (exact formula not extracted — see docs/WE_MATCH_ENGINE.md).
inline bool wePinAttemptGates(bool cleanHit, const WeMatchRules& r, bool attackerLegal,
                              bool victimLegal, bool sameTeam) {
  return cleanHit && wePinAllowed(r) && attackerLegal && victimLegal && !sameTeam;
}
inline bool weCpuGoesForPin(int denomRoll, float toleranceRoll) {
  if (denomRoll == 0) return true;  // 1-in-(k+1): the caller rolled [0, k]
  return toleranceRoll < 200.0f;
}
inline bool weCpuGoesForPinAuto(int k, float victimTolerance, WeRand& rng) {
  if (rng.range(0, k) == 0) return true;
  return rng.rangeF(0.0f, victimTolerance) < 200.0f;
}

// --- AI strike selection (DFOGOCNBECG.CNGIHDAEELG) --------------------------
// Level 1 = punches (right 1000-1017, left 1030-1035, 1-in-21 special
// 1070-1071), level 2 = kicks (right 1021-1025, left 1040-1042, running/high
// 1051-1055 / 1061-1063 at distance, 1069 signature). Both arms injured
// means kicks only. The wrestler's signature strikes (moveAttack[1] punch,
// moveAttack[2] kick) are used 1-in-5 when in range. Rejection sampling, up
// to 30 tries: 1013/1014/1017 are always rejected; the move's range (from
// the move database, default 8) must cover the distance (7x scale
// threshold); FightStyle < 0 rejects high moves, <= 0 rejects them 2/3 of
// the time; 1052 needs Agility >= 70; a foot-height difference check applies
// (BANNON: the caller passes footHeightOk).
//
// Move ranges (MBLIOKEDHHB.GPHPICMEHJL): 42 entries; everything else is 8.
inline float weMoveRange(int moveId) {
  switch (moveId) {
    case 1000: return 8.5f; case 1001: return 8.0f; case 1002: return 8.0f;
    case 1003: return 8.0f; case 1004: return 8.0f; case 1005: return 9.25f;
    case 1006: return 7.5f; case 1007: return 8.0f; case 1008: return 8.5f;
    case 1009: return 7.0f; case 1010: return 7.0f; case 1011: return 7.5f;
    case 1012: return 8.0f; case 1013: return 8.5f; case 1014: return 10.0f;
    case 1015: return 9.0f; case 1016: return 8.5f; case 1017: return 8.5f;
    case 1021: return 7.5f; case 1022: return 8.5f; case 1023: return 9.5f;
    case 1024: return 8.5f; case 1025: return 8.5f; case 1030: return 8.5f;
    case 1031: return 8.0f; case 1032: return 8.5f; case 1033: return 8.5f;
    case 1034: return 9.0f; case 1035: return 8.5f; case 1040: return 8.25f;
    case 1041: return 8.5f; case 1042: return 8.5f; case 1050: return 8.5f;
    case 1051: return 8.5f; case 1052: return 9.5f; case 1053: return 11.0f;
    case 1054: return 9.5f; case 1055: return 9.0f; case 1060: return 9.0f;
    case 1061: return 10.0f; case 1062: return 9.5f; case 1063: return 9.0f;
    default: return 8.0f;
  }
}
// FightStyle (EDKFNOMLAAA) is DERIVED from the moveset, not a stat: -1 when
// the signature kick is basic (1021-1029 or 1040-1049), +1 when it is a high
// kick (1052-1069), else 0.
inline int weFightStyleFromMoveset(int signatureKick) {
  if ((signatureKick >= 1021 && signatureKick <= 1029) ||
      (signatureKick >= 1040 && signatureKick <= 1049)) return -1;
  if (signatureKick >= 1052 && signatureKick <= 1069) return 1;
  return 0;
}
// Is this strike a "high" move (rejected by low FightStyle)? High kicks and
// the running/high sets.
inline bool weIsHighStrike(int moveId) {
  return (moveId >= 1051 && moveId <= 1055) || (moveId >= 1060 && moveId <= 1069);
}
struct WeStrikePick {
  int moveId = 0;   // 0 = no strike picked in 30 tries
  bool signature = false;
};
inline WeStrikePick weSelectStrike(int level, bool leftSide, float distance, float scale,
                                   int fightStyle, float agility, int sigPunch, int sigKick,
                                   bool bothArmsInjured, bool footHeightOk, WeRand& rng) {
  WeStrikePick out;
  if (level < 1) level = 1;
  if (level > 2) level = 2;
  if (bothArmsInjured) level = 2;  // kicks only
  for (int tries = 0; tries < 30; tries++) {
    int move = 0;
    bool sig = false;
    // Signature strikes go 1-in-5 when in range.
    if (rng.range(0, 4) == 0) {
      int s = level == 1 ? sigPunch : sigKick;
      if (s > 0 && weMoveRange(s) >= distance) { move = s; sig = true; }
    }
    if (move == 0) {
      if (level == 1) {
        if (rng.range(0, 20) == 0) move = rng.range(1070, 1071);  // 1-in-21 special
        else if (leftSide) move = rng.range(1030, 1035);
        else move = rng.range(1000, 1017);
      } else {
        if (distance > 7.0f * scale && rng.range(0, 1) == 0) {
          move = rng.range(0, 1) == 0 ? rng.range(1051, 1055) : rng.range(1061, 1063);
        } else if (leftSide) move = rng.range(1040, 1042);
        else move = rng.range(1021, 1025);
      }
    }
    // Rejections.
    if (move == 1013 || move == 1014 || move == 1017) continue;
    if (weMoveRange(move) < distance && distance > 7.0f * scale) continue;
    if (weIsHighStrike(move)) {
      if (fightStyle < 0) continue;
      if (fightStyle <= 0 && rng.range(0, 2) != 0) continue;  // rejected 2/3 of the time
    }
    if (move == 1052 && agility < 70.0f) continue;
    if (!footHeightOk) continue;
    out.moveId = move;
    out.signature = sig;
    return out;
  }
  return out;
}

// Stances (NBOFFKEAILK): 1 Fists High, 2 Fists Low, 3 Martial Arts,
// 4 Grapple High, 5 Grapple Low, 6 Powerful, 7 Feminine.
inline const char* weStanceName(int stance) {
  switch (stance) {
    case 1: return "Fists High"; case 2: return "Fists Low"; case 3: return "Martial Arts";
    case 4: return "Grapple High"; case 5: return "Grapple Low"; case 6: return "Powerful";
    case 7: return "Feminine"; default: return "Default";
  }
}
// Character default movesets (Character.cs): ground moves 412/412/413/452/
// 452/452, attack moves 1002/1051/1103/1103/1307/1307/1307/1311.
inline const int WE_DEFAULT_GROUND_MOVES[6] = {412, 412, 413, 452, 452, 452};
inline const int WE_DEFAULT_ATTACK_MOVES[8] = {1002, 1051, 1103, 1103, 1307, 1307, 1307, 1311};

// --- post-match economy (IMNHOCBFGHJ.LEHPBNDOJAP) ----------------------------
// Health written back: health + Stamina/5, capped at max (75% of max when the
// wrestler was eliminated). Spirit becomes (50 + momentum/10)/2.
inline float weHealthAfterMatch(float health, float stamina, bool eliminated, float maxHealth) {
  float cap = eliminated ? 0.75f * maxHealth : maxHealth;
  float h = health + stamina / 5.0f;
  return h > cap ? cap : h;
}
inline float weSpiritAfterMatch(float momentum) { return (50.0f + momentum / 10.0f) / 2.0f; }

// Popularity. Winner gain: base = loserPop/100; the raw gain is
// (loserPop - winnerPop)/10, floored at base; halved when the winner was
// beaten up in the match or already at 90+ popularity; +base each for a
// title win, an upset win, a title-shot win, a multi-man win (scaled by the
// caller's multiManScale), a big show, and an inter-promotional win. The
// total gain is capped at +5 per match. A "backfire" roll can flip a gain
// negative (news -32) — the caller rolls it.
struct WePopGainFlags {
  bool beatenUp = false; bool titleWin = false; bool upsetWin = false;
  bool titleShotWin = false; bool bigShow = false; bool interPromoWin = false;
  float multiManScale = 0.0f;  // 0 = singles; the multi-man bonus scale
};
inline float wePopularityGainWinner(float winnerPop, float loserPop, const WePopGainFlags& f) {
  float base = loserPop / 100.0f;
  float gain = (loserPop - winnerPop) / 10.0f;
  if (gain < base) gain = base;
  if (f.beatenUp || winnerPop >= 90.0f) gain *= 0.5f;
  if (f.titleWin) gain += base;
  if (f.upsetWin) gain += base;
  if (f.titleShotWin) gain += base;
  if (f.bigShow) gain += base;
  if (f.interPromoWin) gain += base;
  gain += base * f.multiManScale;
  if (gain > 5.0f) gain = 5.0f;
  return gain;
}
// Loser loss: (winnerPop - loserPop)/10, capped at -ownPop/100 (a loss can
// never cost more than 1% of your own popularity in the base term), plus the
// same extras in the negative direction. Returns a negative-or-zero delta.
inline float wePopularityLossLoser(float loserPop, float winnerPop, const WePopGainFlags& f) {
  float base = loserPop / 100.0f;
  float loss = (winnerPop - loserPop) / 10.0f;
  if (loss > base) loss = base;
  float delta = -loss;
  if (f.titleWin) delta -= base;      // lost the title
  if (f.upsetWin) delta -= base;      // upset loss
  if (f.bigShow) delta -= base;
  if (f.interPromoWin) delta -= base;
  delta -= base * f.multiManScale;
  return delta;
}
// Popularity cannot exceed the fed's rating (hard cap rating + 5, with an
// attitude penalty past the rating — the penalty is the caller's).
inline float wePopularityCap(float fedRating) { return fedRating; }
inline float wePopularityHardCap(float fedRating) { return fedRating + 5.0f; }
// Low-popularity wrestlers (<60) get +1 exposure from appearing.
inline float weExposureGain(float popularity) { return popularity < 60.0f ? 1.0f : 0.0f; }

// Stat drift: when a match runs over 2 minutes, a random stat 2-5 moves +/-1.
// Wrestlers 40+ gain at half rate (a +1 becomes +0 half the time —
// ageHalveRoll is 0 or 1); sparring never loses stats.
inline int weStatDriftDelta(int matchMinutes, int age, bool isSparring, int signRoll, int ageHalveRoll) {
  if (matchMinutes <= 2) return 0;
  int d = signRoll >= 0 ? 1 : -1;
  if (isSparring && d < 0) return 0;
  if (age >= 40 && d > 0 && ageHalveRoll == 0) return 0;
  return d;
}
// Injury: Random(0, Stamina) <= 1, health > 25, match > 2 minutes — the
// wrestler's health is zeroed (news -46). The chance is 2/(stamina+1) for
// stamina >= 1 (rolls 0 and 1 out of stamina+1 values), 1.0 at stamina 0.
inline float weInjuryChance(float stamina) {
  if (stamina <= 0.0f) return 1.0f;
  float c = 2.0f / (stamina + 1.0f);
  return c > 1.0f ? 1.0f : c;
}
inline bool weInjuryOccurs(float stamina, float health, int matchMinutes, int roll) {
  return health > 25.0f && matchMinutes > 2 && roll >= 0 && roll <= 1 && roll <= (int)stamina;
}
// The injury roll (0-10): 0 recovery, 1-6 injury, 7-8 double time, 9 ten
// times the time, 10 death (capped when the graveyard is full). Head damage
// means injury type 3, 2 weeks.
enum WeInjuryOutcome { WE_INJURY_RECOVERY = 0, WE_INJURY_NORMAL = 1, WE_INJURY_DOUBLE = 2,
                       WE_INJURY_TENFOLD = 3, WE_INJURY_DEATH = 4 };
inline WeInjuryOutcome weInjuryOutcome(int roll) {
  if (roll <= 0) return WE_INJURY_RECOVERY;
  if (roll <= 6) return WE_INJURY_NORMAL;
  if (roll <= 8) return WE_INJURY_DOUBLE;
  if (roll == 9) return WE_INJURY_TENFOLD;
  return WE_INJURY_DEATH;
}
// Seconds/managers gain or lose popularity by Random(0.1, 1) with their
// wrestler's result (the caller rolls the magnitude; sign by result).
inline float weSecondPopDelta(bool wrestlerWon, float rollMagnitude) {
  return wrestlerWon ? rollMagnitude : -rollMagnitude;
}
// Sanction codes (EBMPAEBEMNE): -1 sparring, -2/-3 special (attitude/rating
// effects), 0 normal, 1-2 booked, 4 inter-promotional.
enum WeSanction { WE_SANCTION_SPARRING = -1, WE_SANCTION_NORMAL = 0, WE_SANCTION_INTERPROMO = 4 };

// --- match score / attendance (FFCEGMEAIBP) ---------------------------------
// Live score: heat / normalizer, capped at 6000; violence is violenceHeat /
// normalizer, capped at 1000. Heat decays over time (the live loop's job).
inline float weScoreFromHeat(float heat, float normalizer) {
  float s = heat / normalizer;
  return s > 6000.0f ? 6000.0f : s;
}
inline float weViolenceFromHeat(float violenceHeat, float normalizer) {
  float v = violenceHeat / normalizer;
  return v > 1000.0f ? 1000.0f : v;
}
// The score normalizer (MFIOAPKFAEF): starts at the wrestler count; x1.25
// for multi-man (3+ wrestlers, not a team match, not elimination); capped
// at 3 for tag; gauntlets x0.8 (mystery gauntlets add the extra entrants
// first); elimination, over-the-top (outside 3) and furniture (stoppage < 0)
// each x0.8 when the normalizer is above 2; floored at 2.
inline float weScoreNormalizer(int wrestlerCount, const WeMatchRules& r, int extraEntrants) {
  float n = (float)wrestlerCount;
  if (r.teamMode >= 0 && r.teamMode <= 1 && wrestlerCount > 3 && r.format != WE_FMT_ELIMINATION) n *= 1.25f;
  if (r.teamMode == WE_TEAM_TAG && n > 3.0f) n = 3.0f;
  if (r.teamMode < 0) {
    if (r.timeLimitMin > 0 && wrestlerCount > 2) {
      if (r.teamMode == WE_TEAM_GAUNTLET) n = (float)wrestlerCount * 0.8f;
      else n = (float)(wrestlerCount + extraEntrants) * 0.8f;
    } else {
      n = 2.0f;
    }
  }
  if (n > 2.0f) {
    if (r.format == WE_FMT_ELIMINATION) n *= 0.8f;
    if (r.outside == WE_OUT_THROWN || r.stoppage < 0) n *= 0.8f;
  }
  if (n < 2.0f) n = 2.0f;
  return n;
}

// Base attendance draw (World.KJJJAHKNCOH): (rating-30) x champ factor x
// (rating-30 + champ factor)/50 x Random(0.8, 1.1). The champ factor is
// (champPop-30) when a champion is available, else 0.75 x (rating-30). The
// (sum)/50 factor applies except in booker career for your own fed on a
// dated show. Zero when there is no show, the fed's gimmick is 4, or a
// school runs a type-1 show. randFactor is the caller's 0.8-1.1 roll.
// NOTE: bannon_atlas.h's atlasFansBase is the same formula with the (sum)/50
// factor always applied (the reset-time fans path); this one is the show
// draw with the booker-career exception and the zero cases.
inline float weAttendanceDraw(float fedRating, float champPop, bool champAvailable,
                              bool bookerCareerOwnFedDatedShow, float randFactor,
                              bool hasShow, int fedGimmick, bool schoolType1Show) {
  if (!hasShow || fedGimmick == 4 || schoolType1Show) return 0.0f;
  float r = fedRating - 30.0f;
  float c = champAvailable ? (champPop - 30.0f) : 0.75f * r;
  float draw = r * c;
  if (!bookerCareerOwnFedDatedShow) draw *= (r + c) / 50.0f;
  return draw * randFactor;
}

// Per-match attendance gain (ALHAKGBJIAA): (score/60) x (avgPop-30) x
// ((fedRating-30)/55) x segment weight, rounded. The show also applies a
// per-show deduction (DNNJODCDOOE, set by the show setup — the source's
// exact value is not in these classes; the caller supplies it).
inline int weAttendanceGain(float score, float avgPop, float fedRating, float segmentWeight) {
  float g = (score / 60.0f) * (avgPop - 30.0f) * ((fedRating - 30.0f) / 55.0f) * segmentWeight;
  return (int)std::lround(g);
}
// Average popularity of the participants (JGLIPHAECEJ): the mean, x1.1 /
// x0.95 / x1.05 by stipulation class, x1.05 with a title on the line.
inline float weAveragePopularity(float meanPop, float stipulationMult, bool titleOnLine) {
  float p = meanPop * stipulationMult;
  if (titleOnLine) p *= 1.05f;
  return p;
}

// --- fall declaration + match end (FFCEGMEAIBP.NCAAOLGAGCG / BAGEPNPJPLD) ---
// A pinfall adds Random(0,300) pain to the loser; an elimination credits the
// winner (falls++, team falls++) and adds heat of loser popularity x 2; a KO
// finish zeroes the victim's HP, pain +1000, stun -1000. The winner's heat
// rises by the winner's popularity; a title match doubles it; a squash (0
// minutes, finish 1-4) quadruples it. The loser's spirit is halved. A quit
// halves the heat and makes the quitter the loser (forfeit -1, or DQ 6 when
// their second caused it).
inline float weFallHeatGain(float loserPopularity) { return loserPopularity * 2.0f; }
inline float weWinnerHeatGain(float winnerPopularity, bool titleMatch, bool squash) {
  float h = winnerPopularity;
  if (titleMatch) h *= 2.0f;
  if (squash) h *= 4.0f;
  return h;
}
inline bool weIsSquash(int matchMinutes, int finish) {
  return matchMinutes == 0 && finish >= 1 && finish <= 4;
}
// Title change rule: the title changes hands only when the winner's fed is
// the fed running the show AND the finish is not a DQ — except in Iron Man
// and last-fall formats, where a DQ finish still changes the title.
inline bool weTitleChangesHands(int finish, int format, bool winnerFedIsShowFed) {
  if (!winnerFedIsShowFed) return false;
  if (finish == WE_FINISH_DQ && format != WE_FMT_IRON_MAN && format != WE_FMT_LAST_FALL) return false;
  return finish != WE_FINISH_NO_CONTEST && finish != WE_FINISH_FORFEIT;
}
// Title slots: 1-3 singles, 4-5 tag (roster.EGIGCIPNDCJ).
inline bool weTitleIsTag(int titleIndex) { return titleIndex >= 4; }

}  // namespace bannon
