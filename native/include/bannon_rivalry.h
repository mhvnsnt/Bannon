#pragma once
// BANNON rivalry memory — the Nemesis-style grudge core for rivalry mode
// (industry-pull lane, 2026-11-19).
//
// WHY IT EXISTS: Mars already PICKED Shadow of War's Nemesis system as the model for
// Bannon's rivalry mode — but the pick has NO code anywhere in the repo (code search
// for "nemesis" returns zero files, 2026-11-19). This header is the build-on: the
// memory core that makes a rival REMEMBER what happened between you, escalate, and
// come back different. It is the memory layer; the universe/career layer
// (bannon_universe.h, bannon_mdickie_world.h) decides what matches get booked from it.
//
// TEARDOWN BASIS (public sources, original code — no Monolith code, no assets):
//   - Monolith's Nemesis system as described in public interviews and GDC talks
//     (e.g. "Building the Nemesis System", GDC 2015, Michael de Plater et al.):
//     enemies remember encounters, gain traits from how they beat/lost to you,
//     rise in rank when they win, and ambush you later with a grudge.
//   - The wrestling translation is Bannon's own: a rival who lost by pin remembers
//     the pin and targets the body part that failed them; a rival on a winning
//     streak against you gets bolder (more taunts, riskier moves); heat decays
//     over weeks unless re-ignited, so old grudges cool and new ones burn hot.
//
// WHAT IT IS NOT: it does not write dialogue (promo line KEYS are returned; the
// lines live in content/canon), it does not book matches (the universe layer does),
// and it does not touch the Nemesis patent's specific claims — the implementation
// is Bannon's own memory model built from the public descriptions.
#include "bannon_core.h"
#include <cmath>

namespace bannon {

// How a match ended — the grudge remembers the METHOD, not just the result.
enum BeatMethod {
    BEAT_PIN = 0,
    BEAT_SUBMISSION,
    BEAT_KO,
    BEAT_COUNT_OUT,
    BEAT_DQ,
    BEAT_TITLE_CHANGE,   // a title changed hands — the hottest grudge fuel there is
    BEAT_COUNT
};

// One directed grudge: how A feels about B. (A->B and B->A are separate records —
// the winner's grudge cools while the loser's burns.)
struct Grudge {
    int   winsVs = 0;        // times A beat B
    int   lossesVs = 0;      // times B beat A
    int   streak = 0;        // +N = A won the last N, -N = A lost the last N
    float heat = 0.0f;       // 0..1 — the grudge's temperature
    int   lastBeatMethod = BEAT_PIN;
    int   lastLostMethod = BEAT_PIN;
    int   targetPart = J_CHEST;  // the body part A targets (see below)
    bool  vendetta = false;  // heat crossed the line: this is now a VENDETTA
    float weeksSinceMatch = 0.0f;
};

// ── heat ─────────────────────────────────────────────────────────────────────────────
// Heat law: every match adds heat; a loss adds more than a win (losers hold grudges);
// an upset (underdog win) adds the most; a title change is worth double. Heat is
// capped at 1.0 and decays 0.05/week — a grudge left alone for 20 weeks is cold.
constexpr float VENDETTA_HEAT = 0.75f;   // crossing this flips the vendetta flag
constexpr float HEAT_DECAY_PER_WEEK = 0.05f;

inline float heatGain(bool aWon, bool upset, BeatMethod method, float matchQuality01) {
    float g = aWon ? 0.10f : 0.22f;                 // losers hold grudges
    if (upset) g += 0.18f;                          // nobody forgets an upset
    if (method == BEAT_TITLE_CHANGE) g *= 2.0f;     // titles make it personal
    g += 0.10f * matchQuality01;                    // great matches burn hotter
    return g;
}

inline void recordMatch(Grudge& g, bool aWon, bool upset, BeatMethod method,
                        float matchQuality01) {
    if (aWon) {
        g.winsVs++;
        g.streak = (g.streak >= 0) ? g.streak + 1 : 1;
        g.lastBeatMethod = method;
    } else {
        g.lossesVs++;
        g.streak = (g.streak <= 0) ? g.streak - 1 : -1;
        g.lastLostMethod = method;
        // the loser remembers HOW they lost — and targets the part that failed them.
        // A submission loss means the trapped limb; a KO means the head; a pin after
        // a finisher means the chest/core. (The exact part mapping is the booker's
        // call; the default below is the sane one.)
        switch (method) {
            case BEAT_SUBMISSION: g.targetPart = J_ELL; break;   // the worked arm
            case BEAT_KO:         g.targetPart = J_HEAD; break;
            default:              g.targetPart = J_CHEST; break;
        }
    }
    g.heat += heatGain(aWon, upset, method, matchQuality01);
    if (g.heat > 1.0f) g.heat = 1.0f;
    if (g.heat >= VENDETTA_HEAT) g.vendetta = true;
    g.weeksSinceMatch = 0.0f;
}

inline void grudgeDecay(Grudge& g, float weeks) {
    g.weeksSinceMatch += weeks;
    g.heat -= HEAT_DECAY_PER_WEEK * weeks;
    if (g.heat < 0.0f) g.heat = 0.0f;
    if (g.heat < VENDETTA_HEAT * 0.5f) g.vendetta = false;   // vendettas cool too, eventually
}

// ── what the grudge DOES ─────────────────────────────────────────────────────────────
// Behaviour modifiers the AI reads when fighting a rival. All bounded and small —
// a grudge is an edge, not a god mode (same philosophy as the crowd modifiers).
struct RivalryMods {
    float aggression = 1.0f;   // 1.0 .. 1.25 — hotter grudge, more aggressive
    float tauntRate = 1.0f;    // 1.0 .. 1.60 — a rival on a streak against you SHOWS OFF
    float riskTaking = 1.0f;   // 1.0 .. 1.30 — vendettas take big risks (top-rope, dives)
    float targetBias = 0.0f;   // 0 .. 0.5 — how much the AI aims at targetPart
};

inline RivalryMods rivalryMods(const Grudge& g) {
    RivalryMods m;
    m.aggression = 1.0f + 0.25f * g.heat;
    float streakShow = (g.streak > 0) ? (float)g.streak : 0.0f;   // only winners show off
    if (streakShow > 3.0f) streakShow = 3.0f;
    m.tauntRate = 1.0f + 0.20f * streakShow;
    m.riskTaking = 1.0f + (g.vendetta ? 0.30f : 0.10f * g.heat);
    m.targetBias = 0.5f * g.heat;
    return m;
}

// Promo line KEY for the rivalry's current state — the content layer maps the key to
// an actual line (canon/book voice). Keys, not lines, so the memory stays data.
enum PromoKey {
    PROMO_NONE = 0,
    PROMO_FIRST_MEETING,     // no history yet
    PROMO_REVENGE,           // A lost the last one and wants it back
    PROMO_DOMINANT,          // A is on a 3+ win streak over B
    PROMO_VENDETTA,          // vendetta flag is on — this is personal now
    PROMO_TITLE_GRUDGE,      // the last match cost A a title
    PROMO_COOLING            // heat is low but history exists
};

inline PromoKey rivalryPromo(const Grudge& g) {
    if (g.winsVs + g.lossesVs == 0) return PROMO_FIRST_MEETING;
    if (g.vendetta) return PROMO_VENDETTA;
    if (g.lastLostMethod == BEAT_TITLE_CHANGE && g.streak < 0) return PROMO_TITLE_GRUDGE;
    if (g.streak <= -1) return PROMO_REVENGE;
    if (g.streak >= 3) return PROMO_DOMINANT;
    if (g.heat < 0.15f) return PROMO_COOLING;
    return PROMO_NONE;
}

// Rematch stakes: what the booker should put on the line. 0 = normal match,
// 1 = grudge match (no-DQ / falls-count-anywhere energy), 2 = title shot / blowoff.
inline int rivalryStakes(const Grudge& g) {
    if (g.vendetta) return 2;
    if (g.heat >= 0.5f) return 1;
    return 0;
}

} // namespace bannon
