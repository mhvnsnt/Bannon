#pragma once
// BANNON native striking — real physics strike resolution. Force comes from the striking limb's
// velocity (capped at MAX_BODY_VEL) times a base force; it drives the target joint's impact through
// the ragdoll (give + recover) and routes damage/poise to the WrestlerState (poise -> crumple).
#include "bannon_rig.h"
#include <cmath>

namespace bannon {

struct Strike {
    int   targetJoint;   // which of the 15 joints is hit
    float baseForce;     // move's inherent force
    float limbVelocity;  // striking limb speed (m/s)
};

// resolve a strike onto a defender's ragdoll. `dir` = world impact direction.
inline float resolveStrike(Ragdoll& defender, const Strike& s, const Vec3& dir) {
    float v = s.limbVelocity > MAX_BODY_VEL ? MAX_BODY_VEL : s.limbVelocity;  // native cap
    float rawForce = s.baseForce * v;
    Vec3 impulse = dir.normalized() * (rawForce * 0.02f);
    defender.applyHit(s.targetJoint, impulse, rawForce);   // impulse + poise/HP + limb-give
    return rawForce;
}

// ── DIVE HEIGHT TIERS (P6) ───────────────────────────────────────────────────────────────────────
// A dive's damage comes from the FALL, not the striking limb — so the MAX_BODY_VEL cap does NOT
// apply here. Free-fall velocity from height h is sqrt(2*g*h): a top-rope dive (~1.5 m) falls at
// 5.4 m/s, a 20 ft balcony dive (~6.1 m) at 10.9 m/s — both past the 3.8 m/s body cap, and the
// height bonus is the whole point of climbing higher. Only a fraction of the fall transfers into
// the victim (the attacker eats the rest) — the 0.35 transfer factor.
enum DiveTier { DIVE_TOP_ROPE = 0, DIVE_LADDER, DIVE_BALCONY, DIVE_EXTREME };
inline DiveTier diveTier(float heightM) {
    if (heightM < 2.0f) return DIVE_TOP_ROPE;    // top rope ~1.5 m
    if (heightM < 4.0f) return DIVE_LADDER;      // ladder ~3 m
    if (heightM < 8.0f) return DIVE_BALCONY;     // balcony 20 ft ≈ 6.1 m
    return DIVE_EXTREME;                         // scaffold / arena roof
}
inline float diveDamage(float heightM, float massKg) {
    float h = heightM < 0.f ? 0.f : heightM;
    float v = std::sqrt(2.0f * 9.81f * h);       // free-fall velocity — NOT capped at MAX_BODY_VEL
    return massKg * v * DMG_SCALE * 0.35f;
}

} // namespace bannon
