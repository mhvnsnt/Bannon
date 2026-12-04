#pragma once
// BANNON ghoul system — meter, feed, finishers (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Ultra Violence Pro Wrestling's ghoul system — see
// docs/northstars/UVPW_DESIGN.md §9.
//   - Ghoul meter (Jun 2026 "favourite design bits" thread): sits alongside the normal
//     finisher slots and fills from deathmatch spots / weapon use. When full, a
//     signature "ghoul spot" (examples: weed whacker, kenzans, needles); the camera
//     "pulls in close for some body horror work".
//   - Ghoul feed (Jun 2026): in a lock-up, hold Circle to switch between lockup / rear
//     hold / head lock. The head lock is a FEED mechanic — move the opponent around
//     the environment to open ghoulish spots (example: feed them into the barbed-wire
//     ropes "to wash their heads along the wire"). Feeding builds the meter.
//   - Finisher buckets (Apr 2021 Dre41 interview): two finisher buckets, three slots
//     each (hard-coded but expandable) — normal finishers and ghoul finishers. The
//     ghoul meter "will fill up in accordance to how many sort of weapon related
//     things that you've done in that match" while the normal finisher meter fills as
//     normal. Ghoul finishers are wrestler-specific signatures ("their calling
//     cards") — Gackdaw asked each signed wrestler what moves they want in.
//   - Not match-enders: the victim is left "in a pretty bad condition and probably
//     put on the back foot", but the match does not auto-close.
//   - Pose-reading: the finisher system "reads off the poses of that victim" to decide
//     whether a finisher can be pulled off, given the meter.
// BANNON's own implementation from the described mechanic; no other game's code, art,
// or text. The cinematic close-up cameras are a UE-side follow-up (no UE toolchain in
// the sandbox) — this header is the meter, the feed, the buckets, and the pose gate.
// The UVPW sources document the shape (meter from weapon/deathmatch spots, feed by
// head lock, 3+3 slots, pose-reading, not match-enders) but not the numbers — the
// numbers below are BANNON's tuning, pinned by native/tests/test_uvpw_ghoul.cpp.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── the meter ──────────────────────────────────────────────────────────────────────────────────
// 0..100. Fills from weapon/deathmatch spots; feeding (head lock + hazard contact)
// fills it steadily while active. At 100 a ghoul spot is available; using one drains
// the meter back to 0.
constexpr float GHOUL_METER_MAX = 100.0f;

enum GhoulFillEvent {
    GHOUL_WEAPON_HIT = 0,   // a weapon connected
    GHOUL_TUBE_SHATTER,     // light tubes shattered on the victim
    GHOUL_TABLE_SPOT,       // victim put through a table / scaffold spot
    GHOUL_GLASS_BUMP,       // victim bumped onto glass debris
    GHOUL_BLOOD_DRAWN,      // the victim started bleeding
};

inline float ghoulFillFor(GhoulFillEvent e) {
    switch (e) {
        case GHOUL_WEAPON_HIT:   return 8.0f;
        case GHOUL_TUBE_SHATTER: return 12.0f;
        case GHOUL_TABLE_SPOT:   return 15.0f;
        case GHOUL_GLASS_BUMP:   return 10.0f;
        case GHOUL_BLOOD_DRAWN:  return 10.0f;
        default:                 return 0.0f;
    }
}

// feeding: head-lock feed into a hazard builds the meter at 12/s while the victim is
// in contact with the hazard (barbed-wire ropes, glass, light tubes) — the "wash
// their heads along the wire" play. Without hazard contact the feed does nothing.
constexpr float GHOUL_FEED_RATE = 12.0f;  // meter per second while feeding into a hazard

struct GhoulMeter {
    float meter = 0.0f;

    void reset() { meter = 0.0f; }
    bool ready() const { return meter >= GHOUL_METER_MAX; }

    void addEvent(GhoulFillEvent e) {
        meter = std::min(GHOUL_METER_MAX, meter + ghoulFillFor(e));
    }

    void feedStep(bool hazardContact, float dt) {
        if (!hazardContact || dt <= 0.0f) return;
        meter = std::min(GHOUL_METER_MAX, meter + GHOUL_FEED_RATE * dt);
    }

    // spend a full meter on a ghoul spot. Returns false when the meter is not full —
    // the spot is not available yet.
    bool useGhoulSpot() {
        if (!ready()) return false;
        meter = 0.0f;
        return true;
    }
};

// ── finisher buckets: 3 normal + 3 ghoul slots (UVPW Apr 2021 source values) ──────────────────
constexpr int FINISHER_SLOTS = 3;

struct FinisherBuckets {
    bool normal[FINISHER_SLOTS] = {true, true, true};  // normal finisher slots, ready
    bool ghoul[FINISHER_SLOTS] = {true, true, true};   // ghoul finisher slots, ready
    // a slot is spent when its finisher is used; slots refill when the relevant meter
    // fills again (normal: the normal finisher meter; ghoul: the ghoul meter).
};

// ── pose-reading gate ──────────────────────────────────────────────────────────────────────────
// The finisher system reads the VICTIM's pose to decide whether a finisher can be
// pulled off, given the meter. A ghoul finisher needs the victim controlled — down,
// held, or stunned — not standing free. (The full pose set is animation-side; this is
// the gameplay gate the UE side calls before playing the cinematic.)
enum VictimPose {
    VICTIM_STANDING = 0, VICTIM_DOWNED, VICTIM_HELD, VICTIM_STUNNED, VICTIM_ROPES
};

inline bool ghoulPoseGate(VictimPose pose) {
    return pose == VICTIM_DOWNED || pose == VICTIM_HELD || pose == VICTIM_STUNNED;
}

inline bool canGhoulFinish(const GhoulMeter& m, VictimPose pose) {
    return m.ready() && ghoulPoseGate(pose);
}

// ── the ghoul spot: big damage, never a match-ender ───────────────────────────────────────────
// "The victim is left in a pretty bad condition... but the match does not auto-close."
// A ghoul spot deals heavy damage but always leaves the victim standing on at least 5%
// of max HP — it puts them on the back foot, it never finishes the match by itself.
constexpr float GHOUL_SPOT_DAMAGE = 900.0f;   // heavy, on the MAX_HP 10000 scale
constexpr float GHOUL_MIN_HP_FRAC = 0.05f;    // the victim is never left below 5% HP

inline float ghoulSpotDamage(float victimHp) {
    float hp = victimHp < 0.0f ? 0.0f : victimHp;
    float floorHp = MAX_HP * GHOUL_MIN_HP_FRAC;
    float canDeal = hp - floorHp;
    if (canDeal <= 0.0f) return 0.0f;
    return std::min(GHOUL_SPOT_DAMAGE, canDeal);
}

} // namespace bannon
