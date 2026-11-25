#pragma once
// BANNON "helping hand" — aim assist that corrects falls onto the intended spot
// (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Ultra Violence Pro Wrestling's helping hand (May 2021, via The Movement
// "10 Clips" quoting Gackdaw's tweets): "Last week I put in a helping hand to guide
// towards spot locations. Rather than frustratingly letting your spot miss, the
// system's put in a helping hand to correct your falls. This stuff isn't an
// afterthought or a gimmick, it's a first-class feature." — see
// docs/northstars/UVPW_DESIGN.md §4 and §14. The ancestor is the Jan 2020
// trajectory-arc aiming: a visible arc plus a UI prompt before the fall. BANNON's own
// implementation from the described mechanic; no other game's code, art, or text.
//
// How it works: while a wrestler is airborne on a fall toward an intended spot, the
// system gently steers the lateral (ground-plane) position toward the spot's centre —
// but only inside a correction window (close enough to plausibly land there, with
// enough fall left for the correction to matter) and only up to a maximum correction
// speed, so the fall never snaps or teleports. A fall aimed nowhere near the spot gets
// no help; the assist corrects a miss, it does not aim for you. The UVPW sources
// document the shape (auto-correction onto the intended spot, first-class feature)
// but not the numbers — the numbers below are BANNON's tuning, pinned by
// native/tests/test_uvpw_core.cpp.
#include "bannon_core.h"
#include "bannon_math.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the correction window ──────────────────────────────────────────────────────────────────────
// The assist only engages when ALL of these hold:
//   - the wrestler is airborne (a fall, not a run),
//   - the lateral distance to the spot centre is inside the window radius (2.0 m —
//     roughly one body length past the spot's edge; further out and the spot was never
//     the target),
//   - at least 0.5 m of fall remains (below that the landing is already decided —
//     correcting would look like a snap).
constexpr float AIM_WINDOW_RADIUS_M = 2.0f;
constexpr float AIM_MIN_FALL_LEFT_M = 0.5f;

inline bool aimAssistActive(float lateralDistM, float fallLeftM, bool airborne) {
    return airborne
        && lateralDistM <= AIM_WINDOW_RADIUS_M
        && fallLeftM >= AIM_MIN_FALL_LEFT_M;
}

// ── the correction ─────────────────────────────────────────────────────────────────────────────
// Correction strength: 0.6/s — each second of fall closes 60% of the remaining lateral
// error (exponential approach, so the correction is strong early and gentle as the
// fall converges on the spot). The correction speed is capped at 2.0 m/s of lateral
// movement, so a badly-aimed fall drifts toward the spot instead of snapping onto it.
constexpr float AIM_CORRECT_RATE   = 0.6f;  // fraction of remaining error closed per second
constexpr float AIM_MAX_CORRECT_MS = 2.0f;  // lateral correction speed cap (m/s)

// lateral (x/z) distance from the falling body to the spot centre
inline float aimLateralDist(const Vec3& pos, const Vec3& spotCentre) {
    float dx = spotCentre.x - pos.x;
    float dz = spotCentre.z - pos.z;
    return std::sqrt(dx * dx + dz * dz);
}

// one tick of correction: returns the new lateral position (x/z moved toward the spot
// centre; y untouched — gravity owns the vertical). Call only while aimAssistActive
// is true; outside the window the fall is unassisted. The step moves at most
// AIM_MAX_CORRECT_MS * dt, so a single tick can never teleport the body.
inline Vec3 aimCorrectionStep(const Vec3& pos, const Vec3& spotCentre, float dt) {
    Vec3 out = pos;
    if (dt <= 0.0f) return out;
    float dx = spotCentre.x - pos.x;
    float dz = spotCentre.z - pos.z;
    float dist = std::sqrt(dx * dx + dz * dz);
    if (dist < 1e-6f) return out;  // already dead on the spot
    // exponential approach: close AIM_CORRECT_RATE of the error per second...
    float want = dist * AIM_CORRECT_RATE * dt;
    // ...capped by the correction speed limit
    float maxStep = AIM_MAX_CORRECT_MS * dt;
    float step = std::min(want, maxStep);
    step = std::min(step, dist);  // never overshoot the centre
    out.x += dx / dist * step;
    out.z += dz / dist * step;
    return out;
}

} // namespace bannon
