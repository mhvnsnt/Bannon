// Copyright BANNON.
// Wrestling Empire promo engine — the laws of promos, meetings, court cases
// and territory invasions, as Bannon's own equivalents. Teardown of Wrestling
// Empire v1.77 (Steam app 1620340), decompiled from Assembly-CSharp.dll on
// the Oracle VM (ilspycmd 8.2, lane W3b, 2026-11-19). Source anchors name the
// obfuscated class/method each law came from; the code here is Bannon's own
// restatement, not a copy.
//
// NEGAFEHECNL (35k lines, static) is the promo/meeting/dialogue engine: it
// holds the in-ring roster, the dialogue text arrays, and the territory
// invasion/seize triggers. It is NOT primarily a match engine — the match
// engine is DFOGOCNBECG (see bannon_we_match.h). The post-show results
// processor that actually seizes territories is IMNHOCBFGHJ.LEHPBNDOJAP
// (see bannon_atlas.h's corrected seize rule).
//
// Conventions (W3's): header-only, namespace bannon, inline functions, no
// allocations. Random inputs are explicit rolls so every law is testable.
// Bannon-original parts are labeled.
#pragma once
#include <cstdint>
namespace bannon {

// --- promo dispatch (NEGAFEHECNL.KMFBNADPGMF) --------------------------------
// Promo ids route to handlers by range. The handler names are the source's
// obfuscated method names (kept as anchors); the range THEMES are only
// named where this lane confirmed them from the ids used in the code —
// the rest are "unmapped" (the handler exists, its promos were not read).
// Gaps: 700-800 and 1800+ have no handler.
struct WePromoRange { int lo; int hi; const char* handler; const char* theme; };
inline const WePromoRange WE_PROMO_RANGES[] = {
  {1, 100, "LBMLALJFAAA", "unmapped"},
  {100, 400, "EBAFGBMPOIJ", "unmapped"},
  {400, 500, "AGPNAMFDNMA", "unmapped"},
  {500, 700, "NHMJPCHIMDN", "unmapped"},
  {800, 900, "DDFCHMANLEL", "court cases and post-match confrontations"},
  {900, 1000, "FBDDBFCFNLI", "unmapped"},
  {1000, 1100, "GKPKNHDHGHO", "unmapped"},
  {1100, 1200, "PGBLGOHKLFL", "unmapped"},
  {1200, 1300, "OGNGGIGBFPA", "unmapped"},
  {1300, 1400, "IIOHABJDDJJ", "unmapped"},
  {1400, 1500, "JNILAIIOHPJ", "territory and invasion meetings"},
  {1500, 1600, "CFFKFGNEOAA", "unmapped"},
  {1600, 1700, "AOMIOAOKIEB", "meetings"},
  {1700, 1800, "ACDKBNEJDKE", "post-match angles"},
};
inline const int WE_PROMO_RANGE_COUNT = 14;
// The range a promo id routes to, or null when no handler covers it.
inline const WePromoRange* wePromoRange(int promoId) {
  for (int i = 0; i < WE_PROMO_RANGE_COUNT; i++) {
    if (promoId >= WE_PROMO_RANGES[i].lo && promoId < WE_PROMO_RANGES[i].hi)
      return &WE_PROMO_RANGES[i];
  }
  return nullptr;
}

// Known promo ids (confirmed from the code that books them):
//   802/810/811/815/818/819 court cases (818 = territory seizure)
//   855 winner confrontation, 856 ringside confrontation (post-match)
//   1446/1447 invasion meetings, 1448/1449/1450 territory meetings
//   1608 post-match fed-member meeting
//   1701/1702 decision reversals, 1735-1738 title changes,
//   1741-1745 win/loss/finisher angles
enum WePromoId {
  WE_PROMO_COURT_TERRITORY = 818, WE_PROMO_COURT_819 = 819,
  WE_PROMO_CONFRONT_WINNER = 855, WE_PROMO_CONFRONT_RINGSIDE = 856,
  WE_PROMO_INVASION_FIGHT = 1446, WE_PROMO_INVASION_TURN_BACK = 1447,
  WE_PROMO_TERRITORY_1448 = 1448, WE_PROMO_TERRITORY_1449 = 1449,
  WE_PROMO_TERRITORY_1450 = 1450, WE_PROMO_MEETING_POSTMATCH = 1608,
  WE_PROMO_REVERSAL_1701 = 1701, WE_PROMO_REVERSAL_1702 = 1702,
  WE_PROMO_TITLE_1735 = 1735, WE_PROMO_TITLE_1738 = 1738,
};

// --- invasion risk (NEGAFEHECNL.KGCDCHFENKC) --------------------------------
// At show time, when the territory is set (>0), the show type is 1-2 (TV or
// PPV) and the previous show was not type 4 (inter-promotional): if the
// territory is foreign, a 1-in-4 roll hits, and BOTH feds have 10+ members,
// the owner's booker confronts you (promo 1446 or 1447). Otherwise a 0-12
// roll fires a lesser meeting: 0 -> 1450, 1-2 (foreign only) -> 1448,
// 3-4 -> 1449, 5+ -> no meeting. Returns the promo id, or 0.
// whichRoll picks 1446 (0) or 1447 (1) — BANNON: the source picks one of
// the two; the exact split was not extracted, so the caller decides.
inline int weInvasionPromo(int territoryId, int showType, int prevShowType,
                           bool foreignTerritory, int invasionRoll, int myFedSize,
                           int ownerFedSize, int whichRoll, int meetingRoll) {
  if (territoryId <= 0 || showType < 1 || showType > 2 || prevShowType == 4) return 0;
  if (foreignTerritory && invasionRoll == 0 && myFedSize >= 10 && ownerFedSize >= 10) {
    return whichRoll == 0 ? WE_PROMO_INVASION_FIGHT : WE_PROMO_INVASION_TURN_BACK;
  }
  if (meetingRoll == 0) return WE_PROMO_TERRITORY_1450;
  if (meetingRoll <= 2) return foreignTerritory ? WE_PROMO_TERRITORY_1448 : 0;
  if (meetingRoll <= 4) return WE_PROMO_TERRITORY_1449;
  return 0;
}
// What an invasion meeting costs (NEGAFEHECNL, promo handlers 1446/1447).
// 1446 "fight us for it": accept -> a rivalry is declared (rival fed set, a
// war match scheduled, relationship -1); decline -> the show is CANCELLED and
// the fed loses 1 rating, the booker 1 popularity and 1 attitude.
// 1447 "turn back": apologize -> same cancellation penalty; defy -> rivalry
// and an invasion angle.
struct WeInvasionOutcome {
  bool showCancelled = false;
  int fedRatingDelta = 0;
  int bookerPopDelta = 0;
  int bookerAttitudeDelta = 0;
  bool rivalryDeclared = false;
  bool warMatchScheduled = false;
};
inline WeInvasionOutcome weInvasion1446Response(bool accept) {
  WeInvasionOutcome o;
  if (accept) {
    o.rivalryDeclared = true;
    o.warMatchScheduled = true;
  } else {
    o.showCancelled = true;
    o.fedRatingDelta = -1;
    o.bookerPopDelta = -1;
    o.bookerAttitudeDelta = -1;
  }
  return o;
}
inline WeInvasionOutcome weInvasion1447Response(bool apologize) {
  WeInvasionOutcome o;
  if (apologize) {
    o.showCancelled = true;
    o.fedRatingDelta = -1;
    o.bookerPopDelta = -1;
    o.bookerAttitudeDelta = -1;
  } else {
    o.rivalryDeclared = true;
  }
  return o;
}

// --- court cases (NEGAFEHECNL.ICKAKILAKBB + DDFCHMANLEL) --------------------
// A court case is booked on a 1-in-(k+1) roll (k = 0 always books), and is
// refused when another case is already booked within +/-2 weeks.
// A territory seizure books a court case (818) against the old owner's
// booker with chance denominator (oldOwnerTerritoryCount + 1) x 2 — the more
// land the old owner still holds, the less likely they sue.
inline bool weCourtCaseBooked(int roll) { return roll == 0; }  // roll in [0, k]; 0 books
inline bool weCourtCaseTooSoon(int lastCaseDate, int currentDate) {
  int diff = currentDate - lastCaseDate;
  if (diff < 0) diff = -diff;
  return diff <= 2;
}
inline int weCourtCaseSeizeDenominator(int oldOwnerTerritoryCount) {
  return (oldOwnerTerritoryCount + 1) * 2;
}
// The 818 verdict can RETURN the territory: the owner becomes the
// plaintiff's fed and the two feds' ratings move by 1 (plaintiff up,
// defendant down). The verdict itself is the caller's roll — the source's
// verdict odds were not extracted.
struct WeCourtVerdict {
  bool territoryReturned = false;
  int plaintiffRatingDelta = 0;
  int defendantRatingDelta = 0;
};
inline WeCourtVerdict weCourt818Verdict(bool plaintiffWins) {
  WeCourtVerdict v;
  if (plaintiffWins) {
    v.territoryReturned = true;
    v.plaintiffRatingDelta = 1;
    v.defendantRatingDelta = -1;
  }
  return v;
}

// --- promo booking (NEGAFEHECNL.PCMJIACMFFN) --------------------------------
// Books a promo for a random fed member: a 1-in-(k+1) chance, k = 0 always.
// Wrestler career only (the booker career books promos differently). roll is
// pre-rolled in [0, k]; 0 books the promo.
inline bool weBookPromo(int roll, bool wrestlerCareer) {
  return wrestlerCareer && roll == 0;
}

// --- post-match meetings + angles (MKPKBKCNJAL / OJDLGKDOMCM) --------------
// After a match: a 1-in-25 fed-member meeting (promo 1608), 1-in-13 on
// mission 9; a winner confrontation (855) at 1-in-(participants x 4); a
// ringside confrontation (856) at 1-in-participants.
inline bool wePostMatchMeeting(int roll, bool mission9) {
  return mission9 ? (roll % 13 == 0) : (roll % 25 == 0);  // roll in [0, 24] or [0, 12]
}
inline bool wePostMatchConfrontation(int roll, int participants) {
  return participants > 0 && roll == 0;  // roll in [0, participants*4 - 1]
}
inline bool wePostMatchRingside(int roll, int participants) {
  return participants > 0 && roll == 0;  // roll in [0, participants - 1]
}
// Post-match angles: a title change books a rematch at the next PPV, and the
// old champion turns on the new one — 1-in-2 normally, 1-in-3 when the two
// share an alignment.
inline bool weOldChampTurns(int roll, bool sameAlignment) {
  return sameAlignment ? (roll % 3 == 0) : (roll % 2 == 0);  // roll in [0, 2] or [0, 1]
}

// --- in-match promo triggers (DFOGOCNBECG.MHNNBEOCPGA) ----------------------
// Certain match-type codes fire promos mid-match: 12, 13, 15, 16, 17, 18.
// The promo ids they fire were not extracted — the codes are recorded here
// so the live loop can route them.
inline bool weMatchTypeFiresPromo(int matchTypeCode) {
  return matchTypeCode == 12 || matchTypeCode == 13 || matchTypeCode == 15 ||
         matchTypeCode == 16 || matchTypeCode == 17 || matchTypeCode == 18;
}

}  // namespace bannon
