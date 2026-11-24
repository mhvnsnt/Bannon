#pragma once
// BANNON_KO — knockout: the impulse threshold, the two-trigger down system, velocity
// damage with weak points, and the recovery ramps (S5, from S3 §4.8, S4 §9/§10, and
// S2 §6).
//
// SOURCES: Human Fall Flat (S3 §4.8 — impulse threshold, two-frame window, per-part
// multipliers, grab release on KO, tonus/lift recovery ramps) and Gang Beasts (S4
// §9–§10 — velocity damage, weak points, the two-trigger KO, escalating down-time,
// mash-to-wake). S3 §4.8 and S4 §9–§10 are the teardowns; this header is the wire-up.
//
// THE RECONCILIATION — two KO triggers, one down state:
//   HFF's trigger is an IMPACT trigger: a big enough impact impulse (two-frame window)
//   puts the character unconscious. GB's trigger is a DAMAGE trigger: HP reaches 0 OR
//   a single frame deals more than 40 damage (the spike). Bannon has BOTH kinds of
//   input (kinetic impacts AND a damage model), so it takes both triggers: either one
//   drops the wrestler to full ragdoll, releases all grabs, and starts the down timer.
//   The down state itself is GB's: escalating time, decay while awake, mash-to-wake,
//   invulnerable while down, full restore on wake — with HFF's recovery RAMPS (tonus
//   over 1 s, lift over 3 s) shaping the wake-up so a freshly-woken wrestler is wobbly,
//   not snapped back to control.
//
// THE SCALE MAPPING (read this before tuning): GB's spike threshold is 40 damage on a
// 100-HP scale — 40% of the max pool in ONE frame. Bannon's HP pool is 10000, so the
// same fraction in HP units would be 4000 HP = impact 500 — a number no move reaches,
// because Bannon's HP is a match-length pool, not a fight pool. Bannon's GB-HP
// analogue is POISE (100): the UE poise rule takes 2x impact, so a 40-poise spike is
// impact 20 — a finisher-level hit, reachable and meaningful. The spike threshold is
// therefore defined in POISE damage (40), not HP. The HFF impulse threshold (30) is
// kept in impulse units as [HFF-PROVISIONAL] — S3 notes the unit ambiguity (HFF's
// ReceiveHit takes a velocity-change-scaled value, not raw N*s), so the threshold is
// a named tunable to re-derive against Bannon's impulse units when the completed
// download is verified (S3 §6.1). The STRUCTURE (two-frame max, head multiplier,
// grab release, ramps) is the wire-up; the threshold number is provisional.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── velocity damage + weak points (S4 §9) ───────────────────────────────────────────
// Damage is computed per collision from the impact velocity: min 1.0 m/s (collisions
// slower than this deal no damage), times a striker multiplier, times the victim part
// multiplier, times the move-type multiplier. GB's per-part multipliers (head/stomach/
// crotch 5, chest/hips/waist 4, limbs 3, hands 2) are NORMALIZED to Bannon's scale
// (torso = 1.0) so the RATIOS survive: weak points 1.25x, limbs 0.75x, hands 0.5x.
// (Bannon's existing zoneImpactMultiplier — head 1.5, core 1.0, proximal 0.85, distal
// 0.7 — corroborates these ratios within 0.25; it stays as the shockwave-routing
// table, this is the velocity-damage table. A future pass should unify them.)
// The k factor pins the reference hit: a 5 m/s fist to the chest is damage 6
// (the reference hit the ragdoll curve and the resolver's Flow weight pin).
constexpr float VELOCITY_DAMAGE_MIN_MS = 1.0f;   // GB: min velocity 1.0 m/s
constexpr float VELOCITY_DAMAGE_K = 1.5f;        // pins 5 m/s chest punch = damage 6

enum DamagePart { DMG_PART_HEAD = 0, DMG_PART_STOMACH, DMG_PART_CROTCH,
                  DMG_PART_CHEST, DMG_PART_HIPS, DMG_PART_WAIST,
                  DMG_PART_LIMB, DMG_PART_HAND };

inline float velocityDamagePartMultiplier(DamagePart p) {
    switch (p) {
        case DMG_PART_HEAD: case DMG_PART_STOMACH: case DMG_PART_CROTCH:
            return 1.25f;   // GB 5x, normalized (weak points)
        case DMG_PART_CHEST: case DMG_PART_HIPS: case DMG_PART_WAIST:
            return 1.0f;    // GB 4x, normalized (torso reference)
        case DMG_PART_LIMB:
            return 0.75f;   // GB 3x, normalized
        case DMG_PART_HAND:
            return 0.5f;    // GB 2x, normalized
        default:
            return 1.0f;
    }
}

// Damage types (S4 §9.2 enum). Diving variants deal more AND take more (diving =
// major received-damage increase). Type multipliers are BANNON TUNING — GB's exact
// per-type fractions (0.2–0.85 in DamageCheck) were not fully recovered (S4 §17.1).
enum DamageType { DMG_TYPE_DEFAULT = 0, DMG_TYPE_PUNCH, DMG_TYPE_KICK,
                  DMG_TYPE_DIVING_KICK, DMG_TYPE_HEADBUTT, DMG_TYPE_DIVING_HEADBUTT,
                  DMG_TYPE_OBJECT };

inline float velocityDamageTypeMultiplier(DamageType t) {
    switch (t) {
        case DMG_TYPE_PUNCH:          return 1.0f;
        case DMG_TYPE_KICK:           return 0.9f;   // kicks deal the least (GB community)
        case DMG_TYPE_HEADBUTT:       return 1.1f;
        case DMG_TYPE_DIVING_KICK:    return 1.8f;   // dropkicks can one-shot (GB community)
        case DMG_TYPE_DIVING_HEADBUTT:return 2.0f;   // headshots deal the most (GB community)
        case DMG_TYPE_OBJECT:         return 1.2f;
        default:                      return 1.0f;
    }
}

// damage = max(0, v - 1.0) x striker x victim-part x type x k, in Bannon impact units.
// Self-damage is real: headbutts/dives apply the same rule to your own head (GB §9.2)
// — it balances the strongest moves for free.
inline float velocityDamage(float impactVelMs, float strikerMultiplier,
                            DamagePart victimPart, DamageType type) {
    float v = impactVelMs - VELOCITY_DAMAGE_MIN_MS;
    if (v <= 0.0f) return 0.0f;
    return v * strikerMultiplier * velocityDamagePartMultiplier(victimPart)
         * velocityDamageTypeMultiplier(type) * VELOCITY_DAMAGE_K;
}

// ── the impulse-KO threshold (S3 §4.8) ──────────────────────────────────────────────
// If the sum of this frame's and last frame's received hit impulses exceeds the
// threshold, the character goes unconscious and releases all grabs with a 3 s grab
// block. ReceiveHit takes the MAX impulse per frame (not the sum — one big hit
// counts, many small ones don't accumulate within a frame). The two-frame window
// means a hit spanning a physics-step boundary still counts. Per-part multipliers:
// head x2.0, torso x1.0, limbs x0 (you cannot be KO'd by a hit to the arm or leg).
// No KO if you're grabbing the object that hit you.
// Threshold 30 is [HFF-PROVISIONAL] — see the header comment on units.
constexpr float KO_IMPULSE_THRESHOLD = 30.0f;   // [HFF-PROVISIONAL]
constexpr float KO_GRAB_BLOCK_SEC = 3.0f;       // [HFF-PROVISIONAL] grab block on KO

inline float koImpulsePartMultiplier(DamagePart p) {
    switch (p) {
        case DMG_PART_HEAD: return 2.0f;   // head x2.0
        case DMG_PART_STOMACH: case DMG_PART_CROTCH:
        case DMG_PART_CHEST: case DMG_PART_HIPS: case DMG_PART_WAIST:
            return 1.0f;                   // torso x1.0
        default: return 0.0f;              // limbs x0 — cannot KO by an arm/leg hit
    }
}

// Two-frame impulse window: feed each frame's max impulse (already part-multiplied);
// returns true the frame the sum crosses the threshold.
struct KOImpulseWindow {
    float prevFrameMax = 0.0f;
    bool feed(float thisFrameMaxImpulse) {
        bool ko = (thisFrameMaxImpulse + prevFrameMax) > KO_IMPULSE_THRESHOLD;
        prevFrameMax = thisFrameMaxImpulse;
        return ko;
    }
    void reset() { prevFrameMax = 0.0f; }
};

// ── the two-trigger down system (S4 §10) ────────────────────────────────────────────
// KO triggers two ways: the poise pool reaches 0 (the accumulated-damage path —
// Bannon's crumple), OR a single frame deals more than the spike threshold (40 poise
// damage = impact 20 under the UE 2x poise rule). Down time: +1 s per recent down
// (cap 6 s), decays 0.1/s while awake (60 s to fully reset). Revive at timer end or
// full poise — always on full poise. No damage while down. Button-mashing wakes
// slightly faster. Post-wake damage reduction fades over ~4 s (GB wiki; the 2 s
// kInvincibleTime const is plausibly the same window's implementation — Bannon takes
// 2 s hard invulnerability + 2 s fading reduction).
constexpr float KO_SPIKE_POISE_DAMAGE = 40.0f;  // GB 40, mapped to Bannon's poise pool
constexpr float KO_BASE_DOWN_SEC = 3.0f;        // GB community: roughly 3-6 s windows
constexpr float KO_MAX_DOWN_BASE_SEC = 2.0f;    // maxDownSec before any KO: the first KO's +1 s makes it 3 s
constexpr float KO_DOWN_PER_RECENT_KO_SEC = 1.0f;
constexpr float KO_DOWN_MAX_SEC = 6.0f;
constexpr float KO_DOWN_DECAY_PER_SEC = 0.1f;   // 60 s awake to fully reset
constexpr float KO_POST_WAKE_INVULN_SEC = 2.0f;
constexpr float KO_POST_WAKE_FADE_SEC = 4.0f;   // total post-wake reduction window

struct KnockoutState {
    bool  down = false;
    float downTimeLeftSec = 0.0f;   // counts down while down
    float maxDownSec = KO_MAX_DOWN_BASE_SEC;  // grows +1 s per KO, decays while awake
    float awakeTimeSec = 0.0f;      // time since last wake (drives the decay)
    float wakeReductionLeftSec = 0.0f;    // post-wake damage-reduction window

    // Enter the down state (either trigger). The down time grows with repeat KOs:
    // 1st KO = 3 s, 2nd = 4 s, 3rd = 5 s, 4th+ = 6 s (cap).
    void knockOut() {
        down = true;
        maxDownSec = std::min(KO_DOWN_MAX_SEC, maxDownSec + KO_DOWN_PER_RECENT_KO_SEC);
        downTimeLeftSec = maxDownSec;
        awakeTimeSec = 0.0f;
    }
    // One tick. mash01 (0..1) is the wake input — mashing shortens the down time.
    // Returns true the tick the wrestler wakes.
    bool tick(float dt, float mash01) {
        if (!down) {
            awakeTimeSec += dt;
            // Decay the escalated down-time while awake (0.1/s, floor = the pre-KO
            // base 2 s — 60 s awake fully resets the escalation).
            maxDownSec = std::max(KO_MAX_DOWN_BASE_SEC, maxDownSec - KO_DOWN_DECAY_PER_SEC * dt);
            if (wakeReductionLeftSec > 0.0f)
                wakeReductionLeftSec = std::max(0.0f, wakeReductionLeftSec - dt);
            return false;
        }
        // Mashing wakes slightly faster: up to 2x tick rate at full mash.
        downTimeLeftSec -= dt * (1.0f + mash01);
        if (downTimeLeftSec <= 0.0f) {
            down = false;
            downTimeLeftSec = 0.0f;
            wakeReductionLeftSec = KO_POST_WAKE_FADE_SEC;
            return true;
        }
        return false;
    }
    // Damage multiplier while in the post-wake window: 0 during the hard invulnerability
    // (first 2 s), then fading back to 1.0 over the remaining 2 s.
    float postWakeDamageMultiplier() const {
        if (wakeReductionLeftSec <= 0.0f) return 1.0f;
        if (wakeReductionLeftSec > KO_POST_WAKE_FADE_SEC - KO_POST_WAKE_INVULN_SEC) return 0.0f;
        float t = wakeReductionLeftSec / (KO_POST_WAKE_FADE_SEC - KO_POST_WAKE_INVULN_SEC);
        return 1.0f - t;   // fades 0 -> 1 as the window runs out
    }
};

// The spike test: a single frame's poise damage (impact x 2 under the UE rule).
inline bool koSpikeTriggers(float impactThisFrame) {
    return impactThisFrame * 2.0f > KO_SPIKE_POISE_DAMAGE;
}

// ── recovery ramps (S3 §4.7) ────────────────────────────────────────────────────────
// A KO'd character wakes groggy: torso tonus ramps over 1 s, lift over 3 s — not
// instant, not linear. These are the ramp shapes the state switch (bannon_stateswitch.h)
// applies to the torque authority after a wake. [HFF-PROVISIONAL durations]
constexpr float KO_TONUS_RAMP_SEC = 1.0f;
constexpr float KO_LIFT_RAMP_SEC = 3.0f;

inline float koTonusRamp(float timeSinceWakeSec) {
    float t = timeSinceWakeSec / KO_TONUS_RAMP_SEC;
    return t >= 1.0f ? 1.0f : t;
}
inline float koLiftRamp(float timeSinceWakeSec) {
    float t = timeSinceWakeSec / KO_LIFT_RAMP_SEC;
    return t >= 1.0f ? 1.0f : t;
}

} // namespace bannon
