#pragma once
// BANNON native — ATLAS layer (the 46-territory world map).
//
// Bannon's own re-implementation of the territory model measured from the
// Wrestling Empire (MDickie, Steam app 1620340) C# decompile banked in
// mhvnsnt/game-reverse-engineering, teardown/wrestling-empire/decompiled/
// Assembly-CSharp/Atlas.cs (1,418 lines, ilspycmd 8.2, pulled 2026-10-23).
// No decompiled code is copied here: the numbers below are the MEASURED model
// (46 territory names, the owner/fans/like/dislike arrays, the adjacency
// table, the fan formula, the reset rules), rewritten as Bannon pure functions
// with Bannon names. Source anchors are cited per section.
//
// The model, in one paragraph: the world is 46 territories (1..46; 0 is
// "Parts Unknown"). Each territory has an OWNER (a fed id), a fan count, and
// one thing its crowd LIKES and one thing it DISLIKES (a topic 1..32, a
// wrestler as a negative id, or a fed as 200+id). Territories link to each
// other by LAND (1) or SEA (2) — the adjacency table below is the decompile's
// JNALJGECOMJ function evaluated for every pair, INCLUDING its three
// asymmetric quirks (see atlasLinkType). A fed's territory share is its count
// over 46. The two territory missions (38 seize a named territory, 39 expand
// beyond X%) complete against this state.
//
// WHAT IS BANNON-ORIGINAL HERE: the attendance-record seeding. The banked
// decompile has no ownership-change code outside Atlas reset + save/load — the
// trigger lives in the two un-pulled match-engine files (DFOGOCNBECG.cs /
// NEGAFEHECNL.cs, see docs/MDICKIE_STEAM_EXTRACTION.md §2). The RULE itself
// comes from the Manual (v1.8.0, Territories + Invasions, see
// docs/WE_MODDING_SAVE_FORMAT.md): seize by setting an attendance record in a
// neighbouring territory, or by winning an inter-promotional war (which seizes
// regardless of attendance). What the decompile does NOT carry is the record
// array itself — Bannon seeds each territory's record from its fans at reset
// and tracks it from there. That seeding is the Bannon-original part, and is
// the first thing to re-check when the engine files arrive.
//
// Randomness is injected (AtlasRand, a deterministic xorshift) so every
// decision is testable: the caller owns the seed.
#include <cstdio>
#include <cstring>
#include <cstdint>
#include "bannon_mdickie_world.h"

namespace bannon {

// ── TERRITORIES ─────────────────────────────────────────────────────────────────────
// Source: Atlas.cs OIAFOMBJKEO (names) + PIMGMPBCODM (reset). Territories are
// 1-indexed; index 0 is "Parts Unknown" (the no-territory slot).
constexpr int ATLAS_TERRITORIES = 46;
constexpr int ATLAS_TERRITORY_SLOTS = 47;   // 0..46, 1-indexed use
constexpr int ATLAS_LIKE_TOPICS = 32;       // like/dislike topic codes 1..32
constexpr int ATLAS_RANDOM_OWNER_MAX = 8;   // unclaimed territories roll an owner 1..8
constexpr int ATLAS_FED_LIKE_BASE = 200;    // like/dislike code >200 means "fed (code-200)"
inline const char* atlasTerritoryName(int id) {
    switch (id) {
        case 0: return "Parts Unknown";
        case 1: return "Alaska";
        case 2: return "Canada";
        case 3: return "Nunavut";
        case 4: return "Greenland";
        case 5: return "Iceland";
        case 6: return "Quebec";
        case 7: return "North East USA";
        case 8: return "South East USA";
        case 9: return "South West USA";
        case 10: return "North West USA";
        case 11: return "Caribbean";
        case 12: return "Mexico";
        case 13: return "Colombia";
        case 14: return "Brazil";
        case 15: return "Argentina";
        case 16: return "United Kingdom";
        case 17: return "West Europe";
        case 18: return "East Europe";
        case 19: return "Scandanavia";   // sic — the source spells it this way
        case 20: return "Svalbard";
        case 21: return "West Russia";
        case 22: return "Russia";
        case 23: return "Siberia";
        case 24: return "Japan";
        case 25: return "Korea";
        case 26: return "China";
        case 27: return "Mongolia";
        case 28: return "Kazakhstan";
        case 29: return "Afghanistan";
        case 30: return "Iran";
        case 31: return "Turkey";
        case 32: return "Arabia";
        case 33: return "Egypt";
        case 34: return "Nigeria";
        case 35: return "Congo";
        case 36: return "Ethiopia";
        case 37: return "South Africa";
        case 38: return "Madagascar";
        case 39: return "India";
        case 40: return "Thailand";
        case 41: return "Philippines";
        case 42: return "Indonesia";
        case 43: return "Papua New Guinea";
        case 44: return "Australia";
        case 45: return "New Zealand";
        case 46: return "Antarctica";
        default: return "Parts Unknown";
    }
}

// ── LIKE / DISLIKE TOPICS ───────────────────────────────────────────────────────────
// Source: Atlas.cs DBFEEPCMHEM. A like/dislike code is: 0 = none, 1..32 = one
// of these topics, negative = a wrestler id (the territory loves/hates that
// wrestler), >200 = a fed id (code - 200). Three topics read differently as a
// like than as a dislike (6, 19, 31). Returns nullptr for codes this function
// cannot name (0, negative, >200) — the caller resolves those.
inline const char* atlasLikeTopicName(int code, bool bIsLike) {
    switch (code) {
        case 1: return "gore";
        case 2: return "weapons";
        case 3: return "furniture";
        case 4: return "explosions";
        case 5: return "fire";
        case 6: return bIsLike ? "hot tags" : "tag teams";
        case 7: return "women";
        case 8: return "promos";
        case 9: return "near falls";
        case 10: return "finishers";
        case 11: return "intruders";
        case 12: return "barbed wire";
        case 13: return "cages";
        case 14: return "reversals";
        case 15: return "botches";
        case 16: return "injuries";
        case 17: return "time limits";
        case 18: return "giants";
        case 19: return bIsLike ? "high flyers" : "vanilla midgets";
        case 20: return "body builders";
        case 21: return "referees";
        case 22: return "managers";
        case 23: return "high spots";
        case 24: return "strikes";
        case 25: return "holds";
        case 26: return "Faces";
        case 27: return "Heels";
        case 28: return "feuds";
        case 29: return "count outs";
        case 30: return "busy matches";
        case 31: return bIsLike ? "hot crowds" : "noisy crowds";
        case 32: return "ticket prices";
        default: return nullptr;
    }
}

// ── ADJACENCY ───────────────────────────────────────────────────────────────────────
// Source: Atlas.cs JNALJGECOMJ, evaluated for every (a, b) pair by script
// (w3-mdickie lane workdir, atlas_adj.json) and pasted here as the table.
// 0 = no link, 1 = land border, 2 = sea link. The table is DIRECTED and the
// decompile is not symmetric: 203 directed links, with three asymmetric pairs
// faithfully preserved — (3,6)=1 vs (6,3)=2, (17,18)=1 vs (18,17)=2, and
// (29,21)=2 with (21,29)=0. Do not "fix" these: they are the source's data.
inline int atlasLinkType(int a, int b) {
    static const char* kLinks[ATLAS_TERRITORIES] = {
        "0100000000000000000000000000000000000000000000", // 1 Alaska
        "1010011001000000000000000000000000000000000000", // 2 Canada
        "0102010000000000000000000000000000000000000000", // 3 Nunavut
        "0020220000000000000200000000000000000000000000", // 4 Greenland
        "0002000000000002002200000000000000000000000000", // 5 Iceland
        "0122001000000000000000000000000000000000000000", // 6 Quebec
        "0100010111000000000000000000000000000000000000", // 7 North East USA
        "0000001011210000000000000000000000000000000000", // 8 South East USA
        "0000001101010000000000000000000000000000000000", // 9 South West USA
        "0100001110000000000000000000000000000000000000", // 10 North West USA
        "0000000200022000000000000000000000000000000000", // 11 Caribbean
        "0000000110201000000000000000000000000000000000", // 12 Mexico
        "0000000000210110000000000000000000000000000000", // 13 Colombia
        "0000000000001010000000000000000002000000000000", // 14 Brazil
        "0000000000001100000000000000000000000000000002", // 15 Argentina
        "0000200000000000202200000000000000000000000000", // 16 United Kingdom
        "0000000000000002012000000000000022000000000000", // 17 West Europe
        "0000000000000000202010000000022020000000000000", // 18 East Europe
        "0000200000000002220210000000000000000000000000", // 19 Scandanavia
        "0002200000000002002000000000000000000000000000", // 20 Svalbard
        "0000000000000000011001000001012000000000000000", // 21 West Russia
        "0000000000000000000010100111000000000000000000", // 22 Russia
        "0000000000000000000001021100000000000000000000", // 23 Siberia
        "0000000000000000000000202200000000000000200000", // 24 Japan
        "0000000000000000000000120100000000000000200000", // 25 Korea
        "0000000000000000000001121011100000000011200000", // 26 China
        "0000000000000000000001000101000000000000000000", // 27 Mongolia
        "0000000000000000000011000110120000000000000000", // 28 Kazakhstan
        "0000000000000000000020000101010000000010000000", // 29 Afghanistan
        "0000000000000000020010000002101200000010000000", // 30 Iran
        "0000000000000000020020000000010110000000000000", // 31 Turkey
        "0000000000000000000000000000021010020020000000", // 32 Arabia
        "0000000000000000220000000000001101110000000000", // 33 Egypt
        "0000000000000200200000000000000010100000000000", // 34 Nigeria
        "0000000000000000000000000000000011011000000000", // 35 Congo
        "0000000000000000000000000000000210101200000000", // 36 Ethiopia
        "0000000000000000000000000000000000110200000002", // 37 South Africa
        "0000000000000000000000000000000000022000000002", // 38 Madagascar
        "0000000000000000000000000100110200000001020000", // 39 India
        "0000000000000000000000000100000000000010220000", // 40 Thailand
        "0000000000000000000000022200000000000002022000", // 41 Philippines
        "0000000000000000000000000000000000000022202200", // 42 Indonesia
        "0000000000000000000000000000000000000000220200", // 43 Papua New Guinea
        "0000000000000000000000000000000000000000022020", // 44 Australia
        "0000000000000000000000000000000000000000000200", // 45 New Zealand
        "0000000000000020000000000000000000002200000000", // 46 Antarctica
    };
    if (a < 1 || a > ATLAS_TERRITORIES || b < 1 || b > ATLAS_TERRITORIES) return 0;
    return kLinks[a - 1][b - 1] - '0';
}
inline bool atlasIsAdjacent(int a, int b) { return atlasLinkType(a, b) != 0; }

// ── STATE ───────────────────────────────────────────────────────────────────────────
// One territory: who owns it, who owned it before (for "new owner" news), how
// many fans live there, what the crowd likes and dislikes. Mirrors Atlas.cs
// owner[] / oldOwner[] / fans[] / like[] / dislike[] (all [47], 1-indexed).
struct AtlasTerritory {
    int owner = 0;      // fed id (0 = unowned)
    int oldOwner = 0;   // owner before the last change
    int fans = 0;       // crowd size living in this territory
    int like = 0;       // like code (0 none, 1..32 topic, <0 wrestler, >200 fed)
    int dislike = 0;    // dislike code, same shape
    // Best attendance ever drawn in this territory. The Manual's seize rule is
    // "set an attendance record there and claim it as your own" — the record
    // is the bar a show must beat. The record array is NOT in the banked
    // Atlas.cs (owner/oldOwner/fans/like/dislike only), so Bannon seeds it
    // from the territory's fans at reset and tracks it from there; the
    // seeding is the Bannon-original part, the record rule is the Manual's.
    int attendanceRecord = 0;
};
struct AtlasState {
    AtlasTerritory t[ATLAS_TERRITORY_SLOTS];  // t[0] unused
};

// ── DETERMINISTIC RNG ───────────────────────────────────────────────────────────────
// xorshift32. The caller owns the seed; a fixed seed replays the same map.
struct AtlasRand {
    uint32_t s = 0x9E3779B9u;
    uint32_t next() {
        uint32_t x = s ? s : 0x9E3779B9u;
        x ^= x << 13; x ^= x >> 17; x ^= x << 5;
        s = x;
        return x;
    }
    // Inclusive [lo, hi], mirroring the source's random-int rolls.
    int range(int lo, int hi) {
        if (hi <= lo) return lo;
        return lo + (int)(next() % (uint32_t)(hi - lo + 1));
    }
    // Float in [lo, hi).
    float rangeF(float lo, float hi) {
        return lo + (float)(next() % 10000u) / 10000.f * (hi - lo);
    }
};

// ── FAN FORMULA ─────────────────────────────────────────────────────────────────────
// Source: World.cs KJJJAHKNCOH(fed, territory=0) — the same function that prices
// attendance. num2 = fedRating - 30; num3 = num2 * 0.75, or the champ's
// popularity - 30 when the fed has a healthy, present champion; fans =
// num2 * num3 * (num2 + num3) / 50, times a 0.8-1.1 random factor (injected
// here as randFactor so the core is deterministic). A fed with no rating
// (<=0) rolls both inputs 40-70 in the source; the midpoint (55) is used here
// and the caller varies it through randFactor.
inline int atlasFansBase(float fedRating, float champPopularity, bool bChampAvailable, float randFactor) {
    float num2, num3;
    if (fedRating > 0.f) {
        num2 = fedRating - 30.f;
        num3 = num2 * 0.75f;
        if (bChampAvailable) num3 = champPopularity - 30.f;
    } else {
        num2 = 55.f;
        num3 = 55.f;
    }
    float fans = num2 * num3 * (num2 + num3) / 50.f * randFactor;
    return fans < 0.f ? 0 : (int)(fans + 0.5f);
}

// ── RESET (new map) ─────────────────────────────────────────────────────────────────
// Source: Atlas.cs PIMGMPBCODM + HPNJJOKEKNO.
//   - Each fed's HOME territory is assigned to that fed first (feds 1..fedCount
//     with a home in homeTerritory[fed]); every other territory rolls an owner
//     1..8. oldOwner starts equal to owner.
//   - fans = atlasFansBase(owner's rating...) then randomized to half..full.
//   - like/dislike roll -1..33 per territory: <0 becomes a random wrestler id
//     (negative, 1..charCount); >32 becomes a random fed (200+id); like ==
//     dislike clears the dislike. A fresh start (bFreshStart) then applies the
//     source's 14 hardcoded seed pairs (Canada likes holds, dislikes botches...).
// homeTerritory / fedRating / champPop / champAvailable are 1-indexed arrays of
// MAX_FEDS+1 entries (index 0 unused); entries a fed does not have stay 0/false.
inline void atlasResetLikeDislike(AtlasTerritory& terr, AtlasRand& rng, int charCount) {
    auto rollOne = [&]() {
        int v = rng.range(-1, ATLAS_LIKE_TOPICS + 1);
        if (v < 0) v = charCount > 0 ? -rng.range(1, charCount) : 0;
        else if (v > ATLAS_LIKE_TOPICS) v = ATLAS_FED_LIKE_BASE + rng.range(1, ATLAS_RANDOM_OWNER_MAX);
        return v;
    };
    terr.like = rollOne();
    terr.dislike = rollOne();
    if (terr.like == terr.dislike) terr.dislike = 0;
}
inline void atlasInitState(AtlasState& state, const int* homeTerritory, int fedCount,
                           const float* fedRating, const float* champPop, const bool* champAvailable,
                           int charCount, uint32_t seed, bool bFreshStart) {
    AtlasRand rng; rng.s = seed ? seed : 0x9E3779B9u;
    for (int i = 1; i <= ATLAS_TERRITORIES; i++) {
        state.t[i] = AtlasTerritory();
    }
    // Home territories first: a fed owns its home from day one.
    for (int fed = 1; fed <= fedCount && fed <= MAX_FEDS; fed++) {
        int home = homeTerritory ? homeTerritory[fed] : 0;
        if (home >= 1 && home <= ATLAS_TERRITORIES) state.t[home].owner = fed;
    }
    for (int i = 1; i <= ATLAS_TERRITORIES; i++) {
        AtlasTerritory& terr = state.t[i];
        if (terr.owner <= 0) terr.owner = rng.range(1, ATLAS_RANDOM_OWNER_MAX);
        terr.oldOwner = terr.owner;
        atlasResetLikeDislike(terr, rng, charCount);
        float rating = fedRating ? fedRating[terr.owner] : 0.f;
        float champ = champPop ? champPop[terr.owner] : 0.f;
        bool bChamp = champAvailable ? champAvailable[terr.owner] : false;
        int base = atlasFansBase(rating, champ, bChamp, rng.rangeF(0.8f, 1.1f));
        terr.fans = base > 0 ? rng.range(base / 2, base) : 0;
        terr.attendanceRecord = terr.fans;  // the standing crowd is the record to beat
    }
    if (bFreshStart) {
        // The source's hardcoded opening likes/dislikes (PIMGMPBCODM, OCALJKGDCCP==0).
        // The two random ones in the source (territories 7, 10, 16, 24) roll here.
        state.t[2].like = 25;  state.t[2].dislike = 15;
        state.t[7].like = rng.range(18, 20); state.t[7].dislike = 19;
        state.t[8].like = 17;  state.t[8].dislike = 22;
        state.t[9].like = 13;  state.t[9].dislike = 11;
        state.t[10].like = rng.range(2, 31); state.t[10].dislike = 29;
        state.t[16].like = rng.range(14, 31); state.t[16].dislike = 4;
        state.t[12].like = 19; state.t[12].dislike = 2;
        state.t[24].like = rng.range(9, 10); state.t[24].dislike = rng.range(8, 31);
        state.t[25].like = 26; state.t[25].dislike = 1;
        state.t[26].like = 5;  state.t[26].dislike = 8;
        state.t[29].like = 1;  state.t[29].dislike = 7;
        state.t[30].like = 4;  state.t[30].dislike = 7;
        state.t[32].like = 32; state.t[32].dislike = 7;
        state.t[39].like = 18; state.t[39].dislike = 32;
    }
}

// ── TERRITORY SHARE ─────────────────────────────────────────────────────────────────
// Source: Atlas.cs BHBLNLBAHFM. Count of territories owned, or the rounded
// percentage of the 46 when bPercent is set (mission 39's measure).
inline int atlasTerritoryShare(const AtlasState& state, int fed, bool bPercent) {
    int count = 0;
    for (int i = 1; i <= ATLAS_TERRITORIES; i++)
        if (state.t[i].owner == fed) count++;
    if (!bPercent) return count;
    return (int)((float)count / (float)ATLAS_TERRITORIES * 100.f + 0.5f);
}

// ── RANDOM TERRITORY PICK ───────────────────────────────────────────────────────────
// Source: Atlas.cs IEAIDIKOFGA. A random territory, optionally restricted to one
// the fed owns (fed > 0) and/or one adjacent to nearTo (nearTo > 0, and never
// nearTo itself). Up to 100 tries; returns the last roll when no territory
// qualifies (the source's behaviour — it returns num regardless).
inline int atlasRandomTerritory(const AtlasState& state, int fed, int nearTo, AtlasRand& rng) {
    int num = rng.range(1, ATLAS_TERRITORIES);
    for (int tries = 0; tries < 100; tries++) {
        num = rng.range(1, ATLAS_TERRITORIES);
        bool ok = true;
        if (fed > 0 && state.t[num].owner != fed) ok = false;
        if (nearTo > 0) {
            if (atlasLinkType(num, nearTo) == 0) ok = false;
            if (num == nearTo) ok = false;
        }
        if (ok) return num;
    }
    return num;
}

// ── SEIZE (Manual v1.8.0, Territories + Invasions) ─────────────────────────────────
// Two ways to take a territory. (1) BY SHOW: travel to a NEIGHBOURING territory
// and set an attendance record there — the show must beat the territory's
// attendance record, and the fed must border the target (travel is
// neighbour-only). On success the owner flips (oldOwner keeps the previous
// fed, for the news line), the record becomes the show's attendance, and the
// territory gains a tenth of the show's crowd as new fans. (2) BY WAR: win an
// inter-promotional war (6-match showdown) and the winning brand seizes the
// territory regardless of the attendance — no crowd check, border still
// required. The record-seeding (record = fans at reset) is Bannon-original:
// the record array is not in the banked Atlas.cs.
inline bool atlasCanSeize(const AtlasState& state, int fed, int territory) {
    if (territory < 1 || territory > ATLAS_TERRITORIES || fed <= 0) return false;
    if (state.t[territory].owner == fed) return false;
    for (int i = 1; i <= ATLAS_TERRITORIES; i++) {
        if (state.t[i].owner == fed && atlasIsAdjacent(territory, i)) return true;
    }
    return false;
}
inline bool atlasSeizeByShow(AtlasState& state, int fed, int territory, int showAttendance) {
    if (!atlasCanSeize(state, fed, territory)) return false;
    if (showAttendance <= state.t[territory].attendanceRecord) return false;
    state.t[territory].oldOwner = state.t[territory].owner;
    state.t[territory].owner = fed;
    state.t[territory].attendanceRecord = showAttendance;
    state.t[territory].fans += showAttendance / 10;
    return true;
}
inline bool atlasSeizeByWar(AtlasState& state, int fed, int territory) {
    if (!atlasCanSeize(state, fed, territory)) return false;
    state.t[territory].oldOwner = state.t[territory].owner;
    state.t[territory].owner = fed;
    return true;
}
// Record a show's attendance in a territory: a show that beats the record
// raises the bar for the next invasion, even when it doesn't seize (an owner's
// own shows defend the territory this way). Returns true when the record moved.
inline bool atlasNoteShowAttendance(AtlasState& state, int territory, int showAttendance) {
    if (territory < 1 || territory > ATLAS_TERRITORIES) return false;
    if (showAttendance <= state.t[territory].attendanceRecord) return false;
    state.t[territory].attendanceRecord = showAttendance;
    return true;
}

// ── TERRITORY MISSIONS ──────────────────────────────────────────────────────────────
// Mission 38 (seize territory N) completes the moment the fed owns N; mission
// 39 (expand beyond X%) completes when the fed's share passes X. The deadline
// check lives with the caller (mission 0 past deadline, Progress.cs FNIEOAKDNKE).
inline bool atlasMissionSeizeComplete(const AtlasState& state, int fed, int territory) {
    if (territory < 1 || territory > ATLAS_TERRITORIES) return false;
    return state.t[territory].owner == fed;
}
inline bool atlasMissionExpandComplete(const AtlasState& state, int fed, int percent) {
    return atlasTerritoryShare(state, fed, true) > percent;
}
inline bool atlasMissionComplete(const AtlasState& state, const Mission& m, int fed) {
    if (m.type == M_SEIZE_TERRITORY) return atlasMissionSeizeComplete(state, fed, m.target);
    if (m.type == M_EXPAND_TERRITORY) return atlasMissionExpandComplete(state, fed, m.target);
    return false;
}
// Mission text for the territory missions, with the real territory name;
// everything else delegates to missionText (bannon_mdickie_world.h).
inline void atlasMissionText(const Mission& m, char* out, int outSize,
                             const char* (*nameFn)(int) = nullptr) {
    if (m.type == M_SEIZE_TERRITORY) {
        snprintf(out, outSize, "seize %s", atlasTerritoryName(m.target));
        return;
    }
    if (m.type == M_EXPAND_TERRITORY) {
        snprintf(out, outSize, "expand their territory beyond %d%%", m.target);
        return;
    }
    missionText(m, out, outSize, nameFn);
}

} // namespace bannon
