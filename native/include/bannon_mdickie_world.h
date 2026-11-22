#pragma once
// BANNON native — MDICKIE WORLD layer (promotions / schedules / storylines / career).
//
// Bannon's own re-implementation of the living-promotion model measured from the
// Wrestling Empire (MDickie, Steam app 1620340) C# decompile banked in
// mhvnsnt/game-reverse-engineering, teardown/wrestling-empire/decompiled/
// Assembly-CSharp (ilspycmd 8.2, pulled 2026-10-23). No decompiled code is copied
// here: the numbers below are the MEASURED model (field shapes, show types, card
// weights, the attendance curve, mission list), rewritten as Bannon pure functions
// with Bannon names. Source anchors are cited per section so the mapping can be
// checked against the decompile.
//
// The model, in one paragraph: a season is 48 weekly dates. Each promotion ("fed")
// runs shows on some of those dates; each show is a CARD of 6 or 10 SEGMENTS
// (matches/promos), each segment rates, and the show rating is the slot-weighted
// sum of its segments. Wrestlers have 6 stats (Popularity/Strength/Skill/Agility/
// Stamina/Attitude), contracts, salaries, injuries, relationships and a 48-date
// schedule of opponents. Careers run on MISSIONS (stat targets, titles, money,
// roster goals). Titles, territory control and a hall of fame sit on top.
//
// This header is engine-agnostic (no Unreal types) so the web build, the UE build
// and the ctest suite all run the same world math. The UE side wraps it in
// ABannonPromotionManager (unreal/Source/BannonEngine).
#include <cstdio>
#include <cstring>

namespace bannon {

// ── SEASON / SHOW TYPES ─────────────────────────────────────────────────────────────
// Source: Progress.cs — 48 dates (show[49], opponent[49], match[49] ... 1-indexed),
// NDJENMEHCOE show-type names. -2/-1 are non-show calendar entries.
enum ShowType {
    SHOW_NONE = 0,
    SHOW_TV = 1,          // weekly TV taping (Training Session at the school fed)
    SHOW_PPV = 2,         // pay-per-view (Public Show / Movie Shoot variants)
    SHOW_TOURNAMENT = 3,
    SHOW_INTER_PROMO = 4, // inter-promotional contest vs a rival fed
    SHOW_CHARITY = 5,
    SHOW_MEMORIAL = 6,    // named after the most recently lost wrestler
    SHOW_INJURED = -1,
    SHOW_COURT = -2
};
inline const char* showTypeName(int show) {
    switch (show) {
        case SHOW_TV: return "TV Taping";
        case SHOW_PPV: return "Pay-Per-View";
        case SHOW_TOURNAMENT: return "Tournament";
        case SHOW_INTER_PROMO: return "Inter-Promotional Contest";
        case SHOW_CHARITY: return "Charity Event";
        case SHOW_MEMORIAL: return "Memorial";
        case SHOW_INJURED: return "Injured";
        case SHOW_COURT: return "Court Case";
        default: return "No Show";
    }
}
constexpr int SEASON_DATES = 48;   // one year of weekly shows
constexpr int CARD_SMALL = 6;      // TV card
constexpr int CARD_BIG = 10;       // PPV / big-show card
constexpr int MAX_FEDS = 10;       // feds are 1..10 (0 = unaffiliated/dead)
constexpr int SCHOOL_FED = 9;      // the training school: trainees, no main events
constexpr int INDIE_FED = 10;      // the open / freelance fed (double attendance)

// ── CARD SLOT WEIGHTS + POSITION LABELS ─────────────────────────────────────────────
// Source: Card.cs LBLPJFDOICO (weights) + LLGKMFDLEJC (labels). Weights sum to 1.0
// for both card sizes, so a show rating is a weighted average of segment ratings.
inline float cardSlotWeight(int cardSize, int slot /*1-indexed*/) {
    if (cardSize >= CARD_BIG) {
        if (slot == 1) return 0.20f;
        if (slot == 2 || slot == 3) return 0.15f;
        if (slot >= 4 && slot <= 6) return 0.10f;
        return 0.05f;
    }
    if (slot == 1) return 0.30f;
    if (slot == 2 || slot == 3) return 0.20f;
    return 0.10f;
}
// Card position label for a slot. bTrainingFed swaps the bottom rungs to "Prelim"
// (the school fed's naming in the source).
inline const char* cardPositionLabel(int cardSize, int slot, bool bTrainingFed = false) {
    if (slot == 1) return "Main Event";
    if (cardSize >= CARD_BIG) {
        if (slot == 2 || slot == 3) return "Semi Main";
        if (slot >= 7) return bTrainingFed ? "Prelim" : "Under Card";
        return "Mid Card";
    }
    if (slot == 2 || slot == 3) return "Mid Card";
    return bTrainingFed ? "Prelim" : "Under Card";
}
// Show rating = slot-weighted sum of the segment ratings that actually happened
// (segments with time == 0 never ran and contribute nothing). Source: Card.cs EHHFIMCNNDD.
inline float scoreCard(const int* segmentRatings, const int* segmentTimes, int cardSize) {
    float total = 0.f;
    for (int i = 1; i <= cardSize; i++) {
        if (segmentTimes[i] != 0) total += (float)segmentRatings[i] * cardSlotWeight(cardSize, i);
    }
    return total;
}

// ── MAIN-EVENT GATE ─────────────────────────────────────────────────────────────────
// Source: Card.cs FFDEILNOFON + IDLHCOCBJKE. Slot 1 is earned, not given: a wrestler
// may main-event if they hold a title, or their Popularity meets the fed's rating,
// or meets the reigning champion's Popularity, or their contract carries the
// main-event clause (clause 8). School trainees never open the top 3 slots.
constexpr int CLAUSE_MAIN_EVENT = 8;
inline bool canMainEvent(bool bIsChampion, float popularity, float fedRating,
                         float champPopularity, int clause) {
    if (bIsChampion) return true;
    if (clause == CLAUSE_MAIN_EVENT) return true;
    if (popularity >= fedRating) return true;
    if (popularity >= champPopularity) return true;
    return false;
}
inline bool canOpenCard(int slot, bool bIsSchoolTrainee) {
    if (bIsSchoolTrainee && slot <= 3) return false;
    return true;
}

// ── ATTENDANCE FROM FED RATING ──────────────────────────────────────────────────────
// Source: Roster.cs PAPKCMOKNIM — the measured curve. Below a 40 rating a fed draws
// nothing; above it the crowd grows with the fourth power of (rating - 40), so a hot
// fed explodes and a cold one starves. Rounded to the nearest 100 (ticket blocks).
// The freelance fed draws double; the unaffiliated fed draws nothing.
inline int attendanceFromRating(float fedRating, int fedId) {
    if (fedId == 0) return 0;
    float over = fedRating - 40.f;
    if (over <= 0.f) return 0;
    float crowd = over * over * over * over * 0.05f;   // (r-40)^4 x 0.05
    if (fedId == INDIE_FED) crowd *= 2.f;
    int rounded = (int)(crowd + 50.f) / 100 * 100;     // nearest 100
    return rounded < 0 ? 0 : rounded;
}

// ── PAYROLL ─────────────────────────────────────────────────────────────────────────
// Source: Roster.cs GOJBCMJNOLL. worked = shows worked this pay period:
//   worked == 0  -> base salary (on the books, unused)
//   worked > 0   -> salary x worked (per-appearance pay)
//   worked < 0   -> half salary (no-showed / suspended)
// Only wrestlers who worked, hold the appearance clause (4), or are injured under
// the injury-pay clause (5) get paid at all.
constexpr int CLAUSE_APPEARANCE_PAY = 4;
constexpr int CLAUSE_INJURY_PAY = 5;
inline bool isPayable(int worked, int clause, bool bInjured) {
    if (worked != 0) return true;
    if (clause == CLAUSE_APPEARANCE_PAY) return true;
    if (bInjured && clause == CLAUSE_INJURY_PAY) return true;
    return false;
}
inline int payOwed(int salary, int worked) {
    if (worked > 0) return salary * worked;
    if (worked < 0) return salary / 2;
    return salary;
}

// ── MISSIONS (career goals) ─────────────────────────────────────────────────────────
// Source: Progress.cs LPJBLHJDMFA. Wrestler missions 1-14, booker missions 20-39.
// A mission has a client (who assigned it), a numeric target, and a deadline date.
enum MissionType {
    M_NONE = 0,
    M_POPULARITY = 1, M_STRENGTH = 2, M_SKILL = 3, M_AGILITY = 4, M_STAMINA = 5,
    M_ATTITUDE = 6, M_WIN_RATE = 7, M_WIN_TITLE = 8, M_MONEY = 9, M_SIGN_MAJOR = 10,
    M_BUY_LICENSE = 11, M_PUT_OVER = 12, M_GAIN_WEIGHT = 13, M_LOSE_WEIGHT = 14,
    M_FED_RATINGS = 20, M_FED_AVG_POP = 21, M_FED_AVG_STR = 22, M_FED_AVG_SKI = 23,
    M_FED_AVG_AGI = 24, M_FED_AVG_STA = 25, M_FED_AVG_ATT = 26, M_FED_TALENT = 27,
    M_FED_AGE_UP = 28, M_FED_AGE_DOWN = 29, M_FED_MONEY = 30, M_ROSTER_GROW = 31,
    M_ROSTER_SHRINK = 32, M_SIGN_WRESTLER = 33, M_RELEASE_WRESTLER = 34,
    M_FACE_HEEL_UP = 35, M_FACE_HEEL_DOWN = 36, M_EMPLOY_WOMEN = 37,
    M_SEIZE_TERRITORY = 38, M_EXPAND_TERRITORY = 39
};
struct Mission {
    int type = M_NONE;     // MissionType
    int client = 0;        // character id who assigned it (0 = the office)
    int target = 0;        // numeric goal (stat %, dollars, headcount, char id, territory id)
    int deadlineDate = 0;  // season date it must be done by (0 = no deadline)
};
// Plain-language mission text. nameFn resolves a character id to a name for the
// sign/release missions; pass nullptr to get the id instead. Buffer must hold 128+.
inline void missionText(const Mission& m, char* out, int outSize,
                        const char* (*nameFn)(int) = nullptr) {
    auto nm = [&](int id, char* b, int n) {
        if (nameFn) { const char* s = nameFn(id); if (s) { std::strncpy(b, s, n - 1); b[n - 1] = 0; return; } }
        snprintf(b, n, "#%d", id);
    };
    char tmp[64]; tmp[0] = 0;
    switch (m.type) {
        case M_POPULARITY: snprintf(out, outSize, "increase your Popularity to %d%%", m.target); break;
        case M_STRENGTH:   snprintf(out, outSize, "increase your Strength to %d%%", m.target); break;
        case M_SKILL:      snprintf(out, outSize, "increase your Skill to %d%%", m.target); break;
        case M_AGILITY:    snprintf(out, outSize, "increase your Agility to %d%%", m.target); break;
        case M_STAMINA:    snprintf(out, outSize, "increase your Stamina to %d%%", m.target); break;
        case M_ATTITUDE:   snprintf(out, outSize, "increase your Attitude to %d%%", m.target); break;
        case M_WIN_RATE:   snprintf(out, outSize, "increase your win rate to %d%%", m.target); break;
        case M_WIN_TITLE:  snprintf(out, outSize, "win a championship"); break;
        case M_MONEY:
            if (m.target <= 0) snprintf(out, outSize, "get out of debt");
            else snprintf(out, outSize, "amass a bank balance of $%d", m.target);
            break;
        case M_SIGN_MAJOR:   snprintf(out, outSize, "sign with a major promotion"); break;
        case M_BUY_LICENSE:  snprintf(out, outSize, "buy a Pro License"); break;
        case M_PUT_OVER:     snprintf(out, outSize, "put someone over"); break;
        case M_GAIN_WEIGHT:  snprintf(out, outSize, "increase your weight to %dlbs", m.target); break;
        case M_LOSE_WEIGHT:  snprintf(out, outSize, "reduce your weight to %dlbs", m.target); break;
        case M_FED_RATINGS:  snprintf(out, outSize, "increase their ratings to %d%%", m.target); break;
        case M_FED_AVG_POP:  snprintf(out, outSize, "increase their average Popularity to %d%%", m.target); break;
        case M_FED_AVG_STR:  snprintf(out, outSize, "increase their average Strength to %d%%", m.target); break;
        case M_FED_AVG_SKI:  snprintf(out, outSize, "increase their average Skill to %d%%", m.target); break;
        case M_FED_AVG_AGI:  snprintf(out, outSize, "increase their average Agility to %d%%", m.target); break;
        case M_FED_AVG_STA:  snprintf(out, outSize, "increase their average Stamina to %d%%", m.target); break;
        case M_FED_AVG_ATT:  snprintf(out, outSize, "increase their average Attitude to %d%%", m.target); break;
        case M_FED_TALENT:   snprintf(out, outSize, "increase their overall talent to %d%%", m.target); break;
        case M_FED_AGE_UP:   snprintf(out, outSize, "increase their average age to %d", m.target); break;
        case M_FED_AGE_DOWN: snprintf(out, outSize, "decrease their average age to %d", m.target); break;
        case M_FED_MONEY:
            if (m.target <= 0) snprintf(out, outSize, "get out of debt");
            else snprintf(out, outSize, "amass a bank balance of $%d", m.target);
            break;
        case M_ROSTER_GROW:   snprintf(out, outSize, "expand the roster to %d employees", m.target); break;
        case M_ROSTER_SHRINK: snprintf(out, outSize, "reduce the roster to %d employees", m.target); break;
        case M_SIGN_WRESTLER: nm(m.target, tmp, sizeof tmp); snprintf(out, outSize, "sign %s", tmp); break;
        case M_RELEASE_WRESTLER: nm(m.target, tmp, sizeof tmp); snprintf(out, outSize, "release %s", tmp); break;
        case M_FACE_HEEL_UP:   snprintf(out, outSize, "increase the ratio of Faces v Heels to 50%%"); break;
        case M_FACE_HEEL_DOWN: snprintf(out, outSize, "reduce the ratio of Faces v Heels to 50%%"); break;
        case M_EMPLOY_WOMEN:   snprintf(out, outSize, "employ %d women", m.target); break;
        case M_SEIZE_TERRITORY: snprintf(out, outSize, "seize territory #%d", m.target); break;
        case M_EXPAND_TERRITORY: snprintf(out, outSize, "expand their territory beyond %d%%", m.target); break;
        default: snprintf(out, outSize, "accomplish mission %d", m.type); break;
    }
}

// ── RIVALRY / "RISKING A MATCH" ─────────────────────────────────────────────────────
// Source: Progress.cs BECJNLLGJMH. Booking a grudge match is a ROLL, not a command:
// the base risk is 1-in-N (N = the booker's risk appetite); an inter-promotional
// match doubles the denominator (twice as hard to make happen). Returns the chance
// 0..1; the caller rolls. A booked grudge match that lands becomes the next date's
// opponent assignment.
inline float rivalryMatchChance(int riskDenominator, bool bInterPromo) {
    int d = riskDenominator < 1 ? 1 : riskDenominator;
    if (bInterPromo) d *= 2;
    return 1.0f / (float)d;
}
// Rivalry heat 0..100. Heat rises when rivals fight (+per match, more on PPV), cools
// a little every week they don't, and a title on the line doubles the gain.
inline float rivalryHeatStep(float heat, bool bFoughtThisWeek, bool bTitleOnLine, bool bPPV) {
    float h = heat;
    if (bFoughtThisWeek) {
        h += bPPV ? 18.f : 10.f;
        if (bTitleOnLine) h += 10.f;
    } else {
        h -= 4.f;
    }
    if (h > 100.f) h = 100.f;
    if (h < 0.f) h = 0.f;
    return h;
}

// ── TITLE GIMMICK CODE ──────────────────────────────────────────────────────────────
// Source: Progress.cs IPLJNLCLDAB. A negative gimmick code on a past date encodes
// which title was defended: the tens band is the fed (10-19 = fed 1, 20-29 = fed 2,
// ...), the remainder is the belt index. Decodes to (fed, belt); returns false when
// the code isn't a title gimmick.
inline bool decodeTitleGimmick(int code, int& fedOut, int& beltOut) {
    if (code >= 0) return false;
    int v = -code;
    int fed = 0, belt = v;
    if (v > 10 && v < 20)      { fed = 1; belt = v - 10; }
    else if (v > 20 && v < 30) { fed = 2; belt = v - 20; }
    else if (v > 30 && v < 40) { fed = 3; belt = v - 30; }
    else if (v > 40 && v < 50) { fed = 4; belt = v - 40; }
    else if (v > 50 && v < 60) { fed = 5; belt = v - 50; }
    else if (v > 60 && v < 70) { fed = 6; belt = v - 60; }
    else if (v > 70 && v < 80) { fed = 7; belt = v - 70; }
    else if (v > 80 && v < 90) { fed = 8; belt = v - 80; }
    else if (v > 90 && v < 100){ fed = 9; belt = v - 90; }
    else return false;
    fedOut = fed; beltOut = belt;
    return true;
}

// ── HALL OF FAME SCORE ──────────────────────────────────────────────────────────────
// Source: Progress.cs GKBNACPMFDB. A career is scored as weeks + win% + titles +
// stats + wealth/100; the lowest of the 10 hall slots is the one a retiring
// wrestler must beat to get in.
inline int hallOfFameScore(int weeks, float winPct, int titles, float statsAvg, int wealth) {
    int w = wealth < 0 ? 0 : wealth;
    return weeks + (int)winPct + titles + (int)statsAvg + w / 100;
}

// ── SCHEDULE HELPERS ────────────────────────────────────────────────────────────────
// Next free date: the first future date with a show of the wanted kind (0 = any
// TV/PPV) and no opponent assigned yet. Source: Progress.cs BGCPGLHJMPJ.
// show[]/opponent[] are 1-indexed arrays of SEASON_DATES+1 entries.
inline int nextFreeDate(const int* show, const int* opponent, int currentDate, int wantShow) {
    for (int i = currentDate + 1; i <= SEASON_DATES; i++) {
        bool showOk = (wantShow == 0) ? (show[i] >= SHOW_TV && show[i] <= SHOW_PPV) : (show[i] == wantShow);
        if (showOk && opponent[i] == 0) return i;
    }
    return 0;
}
// Win streak: consecutive wins counting back from the current date; a loss (or a
// date with no result) breaks it. Source: Progress.cs MEMJPLGOMAF.
inline int winStreak(const int* show, const int* match, const int* opponent,
                     const int* result, int currentDate) {
    int streak = 0;
    for (int d = currentDate; d >= 1; d--) {
        if (show[d] > 0 && match[d] > 1 && opponent[d] > 0 && d < currentDate) {
            if (result[d] < 0) break;
            streak++;
        }
    }
    return streak;
}

} // namespace bannon
