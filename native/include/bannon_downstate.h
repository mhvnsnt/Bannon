#pragma once
// BANNON down states — stamina/health-driven down duration
// (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Ultra Violence Pro Wrestling's down states, as described by Gackdaw in
// the CRITICAL! Ep 100 build report (Dec 25, 2025): a knocked-down opponent enters a
// down state and "stays down depending on stamina or health and how long he stays down
// and he needs to recover" — see docs/northstars/UVPW_DESIGN.md §5 and §21. A fresh,
// healthy wrestler pops back up; a gassed, hurt wrestler stays down. BANNON's own
// implementation from the described mechanic; no other game's code, art, or text.
//
// This is the downed-recovery law, not the pin law: pin kickouts live in
// bannon_referee.h (pinKickout) and pin fatigue is W5's pinKickoutFatigued (PR #118,
// unmerged at the time of writing). The down state decides how long a wrestler is OUT
// after a knockdown; the pin law decides whether they kick out once the cover starts.
// The UVPW sources document the shape (stamina + health drive the duration) but not
// the numbers — the numbers below are BANNON's tuning, pinned by
// native/tests/test_uvpw_core.cpp.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── down duration ──────────────────────────────────────────────────────────────────────────────
// Base 1.5 s for a fresh, healthy wrestler flattened by a light hit. Each missing
// point of stamina adds up to 3 s, each missing point of health adds up to 3 s, and
// the severity of the knockdown itself adds up to 2 s — so a gassed, hurt wrestler
// eating a finisher-level knockdown stays down ~9.5 s, capped at 10 s. The wrestler
// "needs to recover": the duration is the recovery, and mashing only hurries it (see
// downedStep), it never skips it.
constexpr float DOWN_BASE_SEC     = 1.5f;
constexpr float DOWN_STAMINA_SEC  = 3.0f;   // (1 - stamina fraction) * this
constexpr float DOWN_HEALTH_SEC   = 3.0f;   // (1 - health fraction) * this
constexpr float DOWN_SEVERITY_SEC = 2.0f;   // knockdown severity 0..1 * this
constexpr float DOWN_MAX_SEC      = 10.0f;

inline float downDurationSec(float stam01, float hp01, float severity01) {
    float stam = stam01 < 0.0f ? 0.0f : (stam01 > 1.0f ? 1.0f : stam01);
    float hp   = hp01   < 0.0f ? 0.0f : (hp01   > 1.0f ? 1.0f : hp01);
    float sev  = severity01 < 0.0f ? 0.0f : (severity01 > 1.0f ? 1.0f : severity01);
    float d = DOWN_BASE_SEC
            + (1.0f - stam) * DOWN_STAMINA_SEC
            + (1.0f - hp)   * DOWN_HEALTH_SEC
            + sev * DOWN_SEVERITY_SEC;
    return std::min(DOWN_MAX_SEC, d);
}

// ── the downed state ───────────────────────────────────────────────────────────────────────────
struct DownState {
    bool  down = false;
    float timeLeft = 0.0f;   // seconds until the wrestler is back up
    float totalDuration = 0.0f;

    void knockDown(float stam01, float hp01, float severity01) {
        totalDuration = downDurationSec(stam01, hp01, severity01);
        timeLeft = totalDuration;
        down = true;
    }
};

// one tick of being down. Mashing hurries the recovery (up to 2x at full mash) but
// never skips it — a wrestler who just ate a finisher still needs real seconds on
// the mat. Returns true the tick the wrestler gets back up.
inline bool downedStep(DownState& s, float mash01, float dt) {
    if (!s.down || dt <= 0.0f) return false;
    float mash = mash01 < 0.0f ? 0.0f : (mash01 > 1.0f ? 1.0f : mash01);
    float rate = 1.0f + mash;  // 1x idle, 2x full mash
    s.timeLeft -= rate * dt;
    if (s.timeLeft <= 0.0f) {
        s.timeLeft = 0.0f;
        s.down = false;
        return true;
    }
    return false;
}

// while down, the wrestler is recovering: stamina regenerates faster on the mat than
// on the feet. The caller multiplies its regenStamina step by this while down == true.
// (The down state is where the recovery happens — that is the point of staying down.)
constexpr float DOWNED_REGEN_MULT = 1.5f;

} // namespace bannon
