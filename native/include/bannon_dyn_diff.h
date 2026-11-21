#pragma once
// BANNON dynamic difficulty — bounded, VISIBLE adaptation (industry-pull lane,
// 2026-11-19).
//
// WHY IT EXISTS: sports games all adapt difficulty to the player — Mario Kart's
// rubber-banding (public knowledge since the SNES era), EA's adaptive difficulty
// (US patent application US20160005270A1, public record — it adjusts match difficulty
// from player performance), Left 4 Dead's AI Director (GDC talks, public). Bannon
// has CPU logic (bannon_cpu_logic.h, Fire Pro-style tables) and trait modifiers
// (bannon_universe.h) but no adaptation layer: a player on a 10-win streak faces the
// same AI as a player on a 10-loss streak. This header is the adaptation layer —
// original code from the public descriptions above.
//
// THE ANTI-BETRAYAL RULE (Mars's founding principle — no silent rigging): hidden
// difficulty manipulation is exactly the "lied to, betrayed, cheated" feeling Mars
// named as his core wound with AI agents, and players feel the same way about games
// (the FIFA adaptive-difficulty patent caused a lasting backlash precisely because
// it was hidden). So Bannon's adaptation is VISIBLE and OPT-OUT:
//   - `adapting` is exposed to the UI ("Difficulty adapting: AI stepping up").
//   - The player can turn it off (enabled=false) and the AI runs flat.
//   - Bounds are tight (±15% on any one knob) — it nudges, it never rigs.
//   - It NEVER touches pin/kickout odds or referee decisions — only AI behaviour.
#include "bannon_core.h"
#include <cmath>

namespace bannon {

// Rolling performance window: the last N matches' damage ratio (dealt/taken).
// A ratio > 1 means the player is dominating; < 1 means they're getting beaten up.
struct DynDiff {
    bool enabled = true;
    int winStreak = 0;        // +N wins in a row, -N losses in a row
    float dmgRatioAvg = 1.0f; // rolling average of damage-dealt / damage-taken
    int matchesTracked = 0;
};

// Bounds: no knob moves more than ±15% from its base. Tight on purpose.
constexpr float DYN_DIFF_MAX_SHIFT = 0.15f;

inline void dynDiffRecordMatch(DynDiff& d, bool playerWon, float dmgDealt, float dmgTaken) {
    d.winStreak = playerWon ? (d.winStreak >= 0 ? d.winStreak + 1 : 1)
                            : (d.winStreak <= 0 ? d.winStreak - 1 : -1);
    float ratio = dmgTaken > 1e-3f ? dmgDealt / dmgTaken : (dmgDealt > 0.0f ? 3.0f : 1.0f);
    if (ratio > 3.0f) ratio = 3.0f;   // one squash match doesn't max the meter
    // rolling average, 8-match memory
    float w = d.matchesTracked < 8 ? 1.0f / (float)(d.matchesTracked + 1) : 0.125f;
    d.dmgRatioAvg = d.dmgRatioAvg * (1.0f - w) + ratio * w;
    d.matchesTracked++;
}

// AI behaviour modifiers for the NEXT match. Positive shift = the AI steps up
// (player is dominating); negative = the AI eases off (player is struggling).
// Shift only kicks in past a 2-match streak OR a lopsided damage ratio — one loss
// doesn't move anything, so the adaptation never feels twitchy.
struct DynDiffMods {
    float aggression = 1.0f;    // how often the AI attacks vs waits
    float reversalRate = 1.0f;  // how often the AI reverses the player's moves
    float damageOut = 1.0f;     // AI damage multiplier (small — never the main lever)
    float adapting = 0.0f;      // 0 = flat, >0 = stepping up, <0 = easing off (SHOW THIS)
};

inline DynDiffMods dynDiffMods(const DynDiff& d) {
    DynDiffMods m;
    if (!d.enabled) return m;
    // streak pressure: ±0.05 per match past 2, capped at ±0.15
    float streak = 0.0f;
    if (d.winStreak >= 3) streak = 0.05f * (float)(d.winStreak - 2);
    if (d.winStreak <= -3) streak = 0.05f * (float)(d.winStreak + 2);
    if (streak > DYN_DIFF_MAX_SHIFT) streak = DYN_DIFF_MAX_SHIFT;
    if (streak < -DYN_DIFF_MAX_SHIFT) streak = -DYN_DIFF_MAX_SHIFT;
    // damage-ratio pressure: dominating (ratio 2+) or dominated (ratio 0.5-)
    float ratio = 0.0f;
    if (d.dmgRatioAvg > 1.5f) ratio = 0.10f * (d.dmgRatioAvg - 1.5f);
    if (d.dmgRatioAvg < 0.67f) ratio = -0.10f * (1.0f / d.dmgRatioAvg - 1.5f);
    if (ratio > DYN_DIFF_MAX_SHIFT) ratio = DYN_DIFF_MAX_SHIFT;
    if (ratio < -DYN_DIFF_MAX_SHIFT) ratio = -DYN_DIFF_MAX_SHIFT;
    // the stronger signal wins (don't double-count a streak AND a ratio)
    float shift = (std::fabs(streak) >= std::fabs(ratio)) ? streak : ratio;
    m.adapting = shift;
    m.aggression = 1.0f + shift;
    m.reversalRate = 1.0f + shift * 0.8f;
    m.damageOut = 1.0f + shift * 0.5f;   // damage is the weakest lever on purpose
    return m;
}

// Human-readable state for the UI — the adaptation is never silent.
inline const char* dynDiffLabel(const DynDiffMods& m) {
    if (m.adapting > 0.05f) return "AI stepping up";
    if (m.adapting < -0.05f) return "AI easing off";
    return "Standard";
}

} // namespace bannon
