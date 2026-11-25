#pragma once
// BANNON stat effects / context tags — visual + gameplay payload packages that stack
// (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Ultra Violence Pro Wrestling's stat-effect system (Dre41 interview, Apr
// 2021 — Gackdaw says he is "really proud of" it) and its evolved form, the homegrown
// context-based graph chooser (Jun 2025): "Every state in the game is described by a
// context tag" — see docs/northstars/UVPW_DESIGN.md §10. Each stat effect is a small
// logic package with a VISUAL payload and a GAMEPLAY payload, and effects stack
// concurrently ("almost sort of procedural sort of fun"):
//   - Tattoo needles (head): attaches needles + running blood, drains the victim's
//     health "a little bit every frame" while active, multiplies damage to the head
//     hitbox by 2–3×. Self-cleans (needles fall to the ground; hitbox returns to
//     normal) when the effect ends.
//   - Taipei Deathmatch: removes hand attire, equips glass-shard gloves, fists do
//     DOUBLE damage with a glass damage type (blood damage, tearing). Can be
//     permanent as a match rule.
//   - Flaming elbow: buff sets the elbow alight (~2.5s+); elbow moves do fire damage
//     while active.
//   - Barefoot matches: removes footwear; feet take extra damage and are weaker on
//     kicks; walking over damage types (e.g. glass) hurts via foot-hitbox modifier
//     tags interacting with ground damage.
// BANNON's own implementation from the described mechanic; no other game's code, art,
// or text. This header is the native seed of the context-tag architecture: every
// effect carries context tags (TAG_BLEEDING, TAG_BURNING, TAG_GLASS, TAG_BAREFOOT),
// and the GAS mapping (the Jun 2025 chooser + GameplayEventData form) is a UE-side
// follow-up. The UVPW sources document the shape and the multipliers (needles 2–3×
// head, Taipei 2× fists) but not the durations or DoT rates — those are BANNON's
// tuning, pinned by native/tests/test_uvpw_ghoul.cpp.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── context tags — "every state in the game is described by a context tag" (Jun 2025) ──────────
enum ContextTag {
    TAG_NONE     = 0,
    TAG_BLEEDING = 1 << 0,  // the wrestler is bleeding (needles, gash)
    TAG_BURNING  = 1 << 1,  // a body part is alight (flaming elbow)
    TAG_GLASS    = 1 << 2,  // glass damage type / glass on the body (Taipei gloves)
    TAG_BAREFOOT = 1 << 3,  // no footwear — feet are exposed
    TAG_SPIKED   = 1 << 4,  // spiked object attached (see bannon_impalement.h)
};

// ── effects ────────────────────────────────────────────────────────────────────────────────────
enum StatEffectKind {
    EFFECT_NEEDLES = 0,   // tattoo needles in the head: DoT + head damage ×2.5
    EFFECT_TAIPEI,        // glass-shard gloves: fists ×2.0, glass damage type
    EFFECT_FLAMING_ELBOW, // elbow alight: elbow moves deal fire damage
    EFFECT_BAREFOOT,      // no footwear: feet take more, kicks deal less
    EFFECT_DEEP_GASH,     // a deep cut spurting blood: DoT
};

constexpr int MAX_STAT_EFFECTS = 8;  // concurrent effects cap (stacking is the point)

struct StatEffect {
    StatEffectKind kind = EFFECT_NEEDLES;
    float timeLeft = 0.0f;   // seconds remaining; <= 0 and the effect self-cleans
    bool  permanent = false; // match-rule effects (e.g. Taipei as a stipulation) never expire
};

inline int effectTags(StatEffectKind kind) {
    switch (kind) {
        case EFFECT_NEEDLES:       return TAG_BLEEDING;
        case EFFECT_TAIPEI:        return TAG_GLASS;
        case EFFECT_FLAMING_ELBOW: return TAG_BURNING;
        case EFFECT_BAREFOOT:      return TAG_BAREFOOT;
        case EFFECT_DEEP_GASH:     return TAG_BLEEDING;
        default:                   return TAG_NONE;
    }
}

// default durations (BANNON tuning; UVPW documents ~2.5s+ for the flaming elbow only)
inline float effectDefaultDuration(StatEffectKind kind) {
    switch (kind) {
        case EFFECT_NEEDLES:       return 8.0f;
        case EFFECT_TAIPEI:        return 20.0f;  // a whole exchange, unless permanent
        case EFFECT_FLAMING_ELBOW: return 2.5f;   // UVPW Apr 2021: ~2.5s+
        case EFFECT_BAREFOOT:      return 0.0f;   // match-rule only: permanent or nothing
        case EFFECT_DEEP_GASH:     return 6.0f;
        default:                   return 5.0f;
    }
}

// damage-over-time while active (BANNON tuning): needles and gashes bleed the victim
inline float effectDotPerSec(StatEffectKind kind) {
    switch (kind) {
        case EFFECT_NEEDLES:   return 15.0f;  // "a little bit every frame"
        case EFFECT_DEEP_GASH: return 25.0f;  // a deep gash spurts
        default:               return 0.0f;
    }
}

struct EffectSet {
    StatEffect effects[MAX_STAT_EFFECTS];
    int count = 0;

    void reset() { count = 0; }

    bool has(StatEffectKind kind) const {
        for (int i = 0; i < count; ++i) if (effects[i].kind == kind) return true;
        return false;
    }

    // combined context tags of everything active
    int tags() const {
        int t = TAG_NONE;
        for (int i = 0; i < count; ++i) t |= effectTags(effects[i].kind);
        return t;
    }
};

// apply an effect: re-applying the same kind REFRESHES its duration (no double
// stacking of the same effect — the stacking is across DIFFERENT effects, e.g.
// barefoot + barbed-wire-wrapped body parts at once). Returns false when the set is
// full. Permanent effects (match rules) never expire.
inline bool applyEffect(EffectSet& set, StatEffectKind kind, bool permanent = false) {
    for (int i = 0; i < set.count; ++i) {
        if (set.effects[i].kind == kind) {
            set.effects[i].timeLeft = effectDefaultDuration(kind);
            set.effects[i].permanent = permanent;
            return true;
        }
    }
    if (set.count >= MAX_STAT_EFFECTS) return false;
    StatEffect e{};
    e.kind = kind;
    e.timeLeft = effectDefaultDuration(kind);
    e.permanent = permanent;
    set.effects[set.count++] = e;
    return true;
}

// one tick: returns the total damage-over-time damage this tick, and expires finished
// effects — self-cleaning (needles fall to the ground, hitboxes return to normal).
inline float tickEffects(EffectSet& set, float dt) {
    if (dt <= 0.0f) return 0.0f;
    float dot = 0.0f;
    int i = 0;
    while (i < set.count) {
        StatEffect& e = set.effects[i];
        dot += effectDotPerSec(e.kind) * dt;
        if (!e.permanent) {
            e.timeLeft -= dt;
            if (e.timeLeft <= 0.0f) {
                // self-clean: swap-remove, the effect is gone (hitbox back to normal)
                set.effects[i] = set.effects[--set.count];
                continue;
            }
        }
        ++i;
    }
    return dot;
}

// ── gameplay payloads: how effects change damage ───────────────────────────────────────────────
// Hitboxes and move parts the payloads read. The victim's effects decide what a hit
// DOES to them (needles: head takes 2.5×); the attacker's effects decide what their
// moves do (Taipei: fists ×2.0; flaming elbow: elbow moves gain fire damage;
// barefoot: kicks deal less).
enum Hitbox { HITBOX_HEAD = 0, HITBOX_BODY, HITBOX_FOOT, HITBOX_ARM };
enum MovePart { PART_FIST = 0, PART_ELBOW, PART_FOOT, PART_KNEE, PART_WEAPON };

// multiplier on damage TO the victim, from the victim's own effects
inline float victimDamageMult(const EffectSet& victim, Hitbox box) {
    float m = 1.0f;
    if (victim.has(EFFECT_NEEDLES) && box == HITBOX_HEAD) m *= 2.5f;  // UVPW: 2–3× head
    if (victim.has(EFFECT_BAREFOOT) && box == HITBOX_FOOT) m *= 1.5f;  // bare feet take more
    return m;
}

// multiplier on damage FROM the attacker, from the attacker's own effects
inline float attackerDamageMult(const EffectSet& attacker, MovePart part) {
    float m = 1.0f;
    if (attacker.has(EFFECT_TAIPEI) && part == PART_FIST) m *= 2.0f;   // UVPW: double damage
    if (attacker.has(EFFECT_BAREFOOT) && part == PART_FOOT) m *= 0.75f; // bare feet kick weaker
    return m;
}

// damage types an effect adds to a move (bitmask over ContextTag): the flaming elbow
// adds fire (TAG_BURNING) to elbow moves; Taipei gloves add glass (TAG_GLASS) to fists
inline int attackerAddedTags(const EffectSet& attacker, MovePart part) {
    int t = TAG_NONE;
    if (attacker.has(EFFECT_FLAMING_ELBOW) && part == PART_ELBOW) t |= TAG_BURNING;
    if (attacker.has(EFFECT_TAIPEI) && part == PART_FIST) t |= TAG_GLASS;
    return t;
}

// ground damage through bare feet: walking over glass (or any ground damage type)
// hurts a barefoot wrestler — the foot-hitbox modifier tags interacting with ground
// damage (UVPW Apr 2021). Returns the extra damage per second of walking on it.
inline float barefootGroundDamage(const EffectSet& walker, float groundDamagePerSec) {
    if (!walker.has(EFFECT_BAREFOOT)) return 0.0f;
    return groundDamagePerSec;
}

} // namespace bannon
