#pragma once
// BANNON native — 4-QUADRANT RELEASE MATRIX + WEAPON PHYSICS (from the owner's design transcripts,
// validated + implemented for real; the transcripts' "compiled" claims never landed anywhere).
//
// Release matrix, OWNER'S CANONICAL MAPPING:
//   A = SLAM  — driven downward force (not gravity: applied −Y velocity, max poise shock)
//   B = LAZY DROP — zero-velocity release; sever constraints, gravity does 100% of the work
//   X = THROW — directional linear momentum along the stick (X/Z), shallow arc, distance-focused
//   Y = TOSS  — heavy angular torque + steep parabola; costs the most stamina, botch-prone when gassed
//
// Weapons are PHYSICAL OBJECTS, not props: mass taxes stamina on every swing, whiffs cost 2.5×
// (momentum over-extension), reversals add a flat shock, and damaged arms cap swing velocity and
// inflate the tax — swinging a chair with a wrecked arm will gas you out.
#include "bannon_core.h"
#include "bannon_math.h"
#include <cmath>

namespace bannon {

// support-polygon half-extents used to tell a sideways crash from a fore/aft one (same values as
// LIFT_FOOT_HALF / LIFT_STANCE_HALF in bannon_grapple.h, kept here so this header stays standalone)
constexpr float LIFT_TOPPLE_FOOT = 0.13f, LIFT_TOPPLE_STANCE = 0.17f;

// ── 4-QUADRANT RELEASE MATRIX ────────────────────────────────────────────────────────────────────
enum ReleaseKind { R_SLAM = 0 /*A*/, R_DROP /*B*/, R_THROW /*X*/, R_TOSS /*Y*/ };

struct ReleaseResult {
    Vec3  velocity;      // impulse applied to the victim's root at release
    float angular;       // rotational torque magnitude (pitch/roll spin)
    float staminaCost;   // attacker stamina spent executing the release
    bool  botchRisk;     // true when the executor is too gassed for the move's demand
};

// dir = attacker's aim (stick direction, normalized on X/Z); stam01 = attacker stamina fraction;
// massDelta = victimMass/attackerMass (heavier victims damp velocities and raise costs).
inline ReleaseResult releaseImpulse(ReleaseKind k, const Vec3& dir, float stam01, float massDelta) {
    ReleaseResult r{};
    float md = massDelta <= 0.f ? 1.f : massDelta;
    float power = (0.55f + 0.45f * stam01) / md;              // gassed or outweighed = weaker release
    Vec3 flat = Vec3(dir.x, 0, dir.z).normalized();
    switch (k) {
        case R_SLAM:   // driven INTO the mat — beyond free-fall
            r.velocity = Vec3(flat.x * 0.6f, -MAX_BODY_VEL, flat.z * 0.6f) * power;
            r.angular = 0.2f; r.staminaCost = 26.f * md; break;
        case R_DROP:   // just let go — zero added velocity, gravity owns it
            r.velocity = Vec3(); r.angular = 0.f; r.staminaCost = 6.f; break;
        case R_THROW:  // linear projectile along the stick, shallow arc
            r.velocity = Vec3(flat.x * MAX_BODY_VEL, MAX_BODY_VEL * 0.25f, flat.z * MAX_BODY_VEL) * power;
            r.angular = 0.35f; r.staminaCost = 20.f * md; break;
        case R_TOSS:   // heavy angular arc — the big rotation, the big cost
            r.velocity = Vec3(flat.x * MAX_BODY_VEL * 0.75f, MAX_BODY_VEL * 0.85f, flat.z * MAX_BODY_VEL * 0.75f) * power;
            r.angular = 1.6f * power; r.staminaCost = 34.f * md; break;
    }
    r.velocity = r.velocity.clampedLength(MAX_BODY_VEL);      // immutable cap holds even here
    r.botchRisk = (k == R_TOSS && stam01 < 0.25f) || (stam01 < 0.12f && k != R_DROP);
    return r;
}

// ── WEAPON PHYSICS ───────────────────────────────────────────────────────────────────────────────
struct Weapon {
    float mass;          // kg — chair ~3.5, kendo ~1.2, steps ~18, ladder ~12
    float reach;         // m
    float integrity;     // structural HP; hard hits deform/bend, 0 = broken
};

// Extended-limb load: how much a held weapon shifts the carrier (stance lean + COM shift).
inline float weaponLeanBack(const Weapon& w, float bodyMass) {
    float f = w.mass / (bodyMass <= 0.f ? 80.f : bodyMass);
    return f > 0.25f ? 0.25f : f;                             // capped torso lean-back fraction
}

// Universal stamina tax: cost = mass × swing speed, whiffs 2.5×, reversals add a flat shock,
// injured arms (armHp01 < 0.5) inflate cost exponentially. Returns stamina to subtract.
inline float swingStaminaCost(const Weapon& w, float swingVel, bool whiffed, bool reversed, float armHp01) {
    float base = w.mass * (swingVel > MAX_BODY_VEL ? MAX_BODY_VEL : swingVel) * 1.15f;
    if (whiffed)  base *= 2.5f;                               // momentum over-extension
    if (reversed) base += MAX_STAMINA * 0.08f;                // kinetic shock: flat drain
    if (armHp01 < 0.5f) {
        float dmg = (0.5f - armHp01) * 2.f;                   // 0..1 as arm goes 50% -> 0%
        base *= (1.f + dmg * dmg * 3.f);                      // exponential injury drag
    }
    return base;
}

// Injury drag also caps how fast a wrecked arm can even swing (40% cap at zero arm HP).
inline float swingVelocityCap(float armHp01) {
    return armHp01 >= 0.5f ? MAX_BODY_VEL : MAX_BODY_VEL * (0.6f + 0.8f * armHp01);
}

// Impact: damage scales on weapon velocity × mass through DMG_SCALE; hard hits cost integrity;
// returns damage dealt. Drops the weapon (returns true via dropped) when shock beats grip.
inline float weaponImpact(Weapon& w, float impactVel, float gripStrength01, bool& dropped) {
    float v = impactVel > MAX_BODY_VEL ? MAX_BODY_VEL : impactVel;
    float dmg = w.mass * v * DMG_SCALE;
    w.integrity -= v * w.mass * 0.4f;                         // procedural dent/bend budget
    if (w.integrity < 0.f) w.integrity = 0.f;
    dropped = (v * w.mass) > (gripStrength01 * MAX_BODY_VEL * 6.f);
    return dmg;
}

// ── UNIVERSAL MOVE STAMINA (all moves, not just weapons — owner: "kind of obvious") ─────────────
inline float moveStaminaCost(float basePower, bool missed, bool reversed, float bodyHp01) {
    float c = basePower * 0.18f;
    if (missed)   c *= 2.0f;
    if (reversed) c *= 1.6f;
    if (bodyHp01 < 0.35f) c *= 1.5f;                          // hurt fighters gas faster
    return c;
}

// ── BOTCHED LIFT RELEASE — what the bodies do when the lift model (bannon_grapple.h liftStep) fails ──
// Mirrored 1:1 by BANNON_LIFTPHYS.model.botchRelease in BANNON_v150.html. No canned clip: the held
// man is released into the ragdoll with the velocity the failure gives him, and the lifter goes down
// (or not) the way the failure says. th/thd/ph/phd are the balance pendulum's lean and lean rate,
// h the hoist progress, hc the combined CoM height. facing = ±1 (the lifter's dir).
//   DROPPED  — the load slid back out of his hands: gravity does the work (like B), lifter stays up
//   COLLAPSE — the legs went under a load he could not hold overhead: both come straight down, the
//              held man lands on him
//   CRASH    — the combined CoM left the feet: both topple the way the lean was going, at the
//              pendulum's own speed
enum BotchKind { BOTCH_DROPPED = 0, BOTCH_COLLAPSE, BOTCH_CRASH };

struct BotchResult {
    Vec3  victimVel;     // released velocity of the held man (same units as releaseImpulse)
    float lifterKnock;   // knockdown speed for the lifter (0 = stays on his feet)
    float lifterDir;     // ±1 along facing (which way the lifter falls)
    float victimDmg;     // HP (MAX_HP scale)
    float lifterDmg;     // HP
    float staminaCost;   // lifter stamina spent on the failed effort
};

inline BotchResult botchRelease(BotchKind k, float facing, float th, float thd, float ph, float phd, float h, float hc) {
    BotchResult r{};
    const float f = facing < 0.f ? -1.f : 1.f;
    const float hh = h < 0.f ? 0.f : (h > 1.f ? 1.f : h);
    switch (k) {
        case BOTCH_DROPPED:
            r.victimVel = Vec3(f * 0.15f, -0.25f - 0.5f * hh, 0.f);
            r.lifterKnock = 0.f; r.lifterDir = f;
            r.victimDmg = (20.f + 60.f * hh) * DMG_SCALE * 0.5f; r.lifterDmg = 0.f; r.staminaCost = 14.f; break;
        case BOTCH_COLLAPSE:
            r.victimVel = Vec3(f * 0.25f, -0.9f - 0.6f * hh, ph * 2.0f);
            r.lifterKnock = 1.0f; r.lifterDir = -f;                      // sits down under it
            r.victimDmg = (40.f + 90.f * hh) * DMG_SCALE * 0.5f; r.lifterDmg = 45.f * DMG_SCALE * 0.5f; r.staminaCost = 22.f; break;
        case BOTCH_CRASH: {
            const float s = th < 0.f ? -1.f : 1.f;
            const float ths = LIFT_TOPPLE_FOOT / (hc < 0.3f ? 0.3f : hc), phs = LIFT_TOPPLE_STANCE / (hc < 0.3f ? 0.3f : hc);
            const bool lateral = std::fabs(ph) / phs > std::fabs(th) / ths;
            float vt = std::fabs(lateral ? phd : thd) * hc + 0.8f; if (vt < 1.0f) vt = 1.0f;
            const float sz = ph < 0.f ? -1.f : 1.f;
            r.victimVel = lateral ? Vec3(f * s * 0.3f, -0.5f - 0.4f * hh, sz * vt)
                                  : Vec3(f * s * vt, -0.5f - 0.4f * hh, sz * std::fabs(phd) * hc * 0.6f);
            float kn = 0.6f * vt; r.lifterKnock = kn < 0.8f ? 0.8f : (kn > 2.2f ? 2.2f : kn);
            r.lifterDir = f * s;
            r.victimDmg = (60.f + 120.f * hh) * DMG_SCALE * 0.5f; r.lifterDmg = 30.f * DMG_SCALE * 0.5f; r.staminaCost = 26.f; break;
        }
    }
    r.victimVel = r.victimVel.clampedLength(MAX_BODY_VEL);   // the immutable cap holds here too
    return r;
}

// ── LIGHT TUBES (P5) ─────────────────────────────────────────────────────────────────────────────
// A fluorescent tube is glass: it shatters when impact force beats a low threshold (60 N — a firm
// swing, not a tap). A shatter is CUT damage (local, bleeds) rather than blunt HP: the glass opens
// skin. The UE shattering component drives particles/sound off the shattered flag.
struct LightTubeImpact { bool shattered; float cutDamage; float bleedRisk; };
inline LightTubeImpact lightTubeImpact(float impactVel, float massKg, float thresholdN = 60.f) {
    LightTubeImpact r{};
    float v = impactVel > MAX_BODY_VEL ? MAX_BODY_VEL : (impactVel < 0.f ? 0.f : impactVel);
    float force = massKg * v;
    r.shattered = force > thresholdN;
    if (r.shattered) {
        r.cutDamage = force * DMG_SCALE * 0.35f;   // glass cuts deep but the tube gives way
        r.bleedRisk = 0.35f + v * 0.1f;            // faster swing = more glass in the skin
        if (r.bleedRisk > 1.f) r.bleedRisk = 1.f;
    }
    return r;
}

// ── CREATE-A-WEAPON (P7) ─────────────────────────────────────────────────────────────────────────
// A custom weapon is a spec with real tradeoffs — no free lunch:
//   mass   — more damage, slower swing, more stamina per swing
//   length — more reach and leverage (damage), slower to recover
//   glass  — shatters on impact (cut damage + bleed) but breaks after one good hit
//   barbed — bleed on every hit, but a whiff drags the wielder (barbs catch air/cloth)
// The builder returns the Weapon the physics already understands (mass/reach/integrity) plus the
// multipliers the swing code applies. Integrity is the shatter budget: glass one hit, wood bends.
enum CawMaterial { CAW_WOOD = 0, CAW_STEEL, CAW_GLASS };
struct CawWeaponSpec {
    CawMaterial material = CAW_STEEL;
    float massKg   = 3.5f;   // chair weight by default
    float lengthM  = 0.9f;   // chair length by default
    bool  barbed   = false;  // barbed-wire wrap (any material)
};
struct CawWeaponStats {
    Weapon weapon;           // mass / reach / integrity for the existing weapon physics
    float damageMult;        // applied to weaponImpact damage
    float swingSpeedMult;    // applied to swing velocity (heavy = slow)
    float staminaMult;       // applied to swingStaminaCost
    float bleedRisk;         // per-hit bleed chance 0..1
    float shatterThresholdN; // force that shatters it (glass low, steel ~never)
};
inline CawWeaponStats buildCustomWeapon(const CawWeaponSpec& s) {
    CawWeaponStats r{};
    float m = s.massKg < 0.5f ? 0.5f : (s.massKg > 25.f ? 25.f : s.massKg);
    float l = s.lengthM < 0.3f ? 0.3f : (s.lengthM > 2.5f ? 2.5f : s.lengthM);
    r.weapon.mass = m;
    r.weapon.reach = l;
    // integrity: glass is one-hit, wood bends over a few hits, steel lasts.
    r.weapon.integrity = s.material == CAW_GLASS ? 15.f : (s.material == CAW_WOOD ? 60.f : 200.f);
    // leverage: longer = more damage; mass: heavier = more damage but slower + gassier.
    r.damageMult = (0.6f + m * 0.12f) * (0.7f + l * 0.35f);
    r.swingSpeedMult = 1.0f / (1.0f + (m - 0.5f) * 0.06f);   // 3.5 kg chair ~0.85, 18 kg steps ~0.49
    r.staminaMult = 0.7f + m * 0.12f;                         // 3.5 kg ~1.12, 18 kg ~2.86
    if (s.barbed) r.staminaMult *= 1.15f;                     // barbs drag on the whiff
    r.bleedRisk = s.barbed ? 0.45f : (s.material == CAW_GLASS ? 0.35f : 0.0f);
    r.shatterThresholdN = s.material == CAW_GLASS ? 60.f : (s.material == CAW_WOOD ? 400.f : 1e6f);
    return r;
}

} // namespace bannon
