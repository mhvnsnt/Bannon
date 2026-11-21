#pragma once
// BANNON game-feel — real hit-stop, trauma camera shake, and the impact router that
// ties them together (industry-pull lane, 2026-11-19).
//
// WHY IT EXISTS: the native HitStop struct (BannonPhysicsLaws.h) is a STUB —
// durationFrames + timeDilation, and BlendRagdollLimb takes the struct but never
// reads it. The UE side references hit-stop in several classes, but the native core
// (the testable, engine-agnostic half) has no hit-stop law at all: nothing decides
// HOW LONG a hit freezes, nothing counts it down, nothing drives the time scale.
// Same for camera shake: the "trauma" hits in the repo are medical trauma, not camera
// trauma — there is no shake system in native. This header is both, plus the router
// that turns one impact event into the whole feel package (stop + shake + crowd pop).
//
// SOURCES (teardown from public sources, original code):
//   - Hit-stop / impact frames: the fighting-game standard — freeze the world for
//     2–12 frames on impact, scaled by the hit's weight. Public references: the
//     "hitstop" frame data in every fighting-game wiki (e.g. Dustloop's Guilty Gear
//     frame data lists hitstop per move); Vlambeer's "Juice it or lose it" (GDC 2013,
//     Jan Willem Nijman & Rami Ismail) — the talk that named the whole discipline.
//   - Trauma-based camera shake: the technique as written up by Squirrel Eiserloh
//     ("Math for Game Programmers: Trauma-based screen shake", GDC 2015 / public
//     writeups) and used by Vlambeer — a 0..1 trauma value, decayed over time,
//     squared for the shake amplitude, driven by smooth noise. No perlin library
//     needed: a small hash-based value noise lives below.
//   - Crowd pop: the router returns a 0..1 excitement delta that feeds the existing
//     crowd state (UBannonCrowd excitement / native crowdReaction) — it does NOT
//     replace the crowd systems (bannon_crowd.h, server/crowdReactionSystem.js), it
//     feeds them from solver telemetry, the way bannon_universe.h's crowd kinetics do.
//
// NOTE on the existing HitStop struct: BannonPhysicsLaws.h defines its own Vec3/Quat
// and its own MAX_HP/DMG_SCALE/MAX_BODY_VEL, so it CANNOT be included alongside
// bannon_core.h/bannon_math.h (duplicate definitions — a known repo wart, not
// something this lane renames). hitStopFillStruct below is therefore a template: it
// writes durationFrames/timeDilation onto ANY struct with those fields, including
// the real HitStop, without including its header.
#include "bannon_core.h"
#include <cmath>

namespace bannon {

// ── small hash-based value noise (deterministic, no tables, no dependency) ───────────
inline float feelNoise1D(float x) {
    // integer hash -> [0,1), smoothed over the unit interval (smoothstep interp)
    auto hash = [](int n) -> float {
        unsigned int h = (unsigned int)n * 374761393u + 668265263u;
        h = (h ^ (h >> 13)) * 1274126177u;
        h = h ^ (h >> 16);
        return (float)(h & 0x7fffffffu) / 2147483647.0f;
    };
    int i = (int)std::floor(x);
    float f = x - (float)i;
    float u = f * f * (3.0f - 2.0f * f);
    return hash(i) * (1.0f - u) + hash(i + 1) * u;   // [0,1)
}

// ── HIT-STOP ─────────────────────────────────────────────────────────────────────────
// The clock: trigger() arms a freeze; update() counts it down at real time; while
// remaining > 0 the game time scale is ~0 (a full freeze) or a small value (a slow-mo
// stop, for finishers). A new stop only replaces the running one if it is LONGER —
// hits can't stack freezes into a slideshow.
//
// Duration law (frames at 60 fps): 2 base + 0.35/point of damage, +4 for a finisher,
// +3 for a KO blow, capped at 12 frames (200 ms — the fighting-game ceiling; longer
// reads as a bug, not a punch). Light jabs freeze 2–3 frames; a finisher freezes
// 8–12. The law is tuned so the reference hit (damage 6, the value the rig tests
// use) freezes ~4 frames — the "heavy" 3–5 range the stub struct's comment promised.
struct HitStopClock {
    float remaining = 0.0f;   // seconds of freeze left
    float timeScale = 1.0f;   // 0 = frozen, 1 = full speed
    bool slowMo = false;      // true = slow-mo stop (timeScale 0.08) instead of a hard freeze
};

inline float hitStopFrames(float damage, bool finisher, bool koBlow) {
    float d = damage < 0.0f ? 0.0f : damage;
    float frames = 2.0f + d * 0.35f + (finisher ? 4.0f : 0.0f) + (koBlow ? 3.0f : 0.0f);
    if (frames > 12.0f) frames = 12.0f;
    return frames;
}

inline void hitStopTrigger(HitStopClock& c, float damage, bool finisher, bool koBlow) {
    float secs = hitStopFrames(damage, finisher, koBlow) / 60.0f;
    if (secs <= c.remaining) return;             // a running longer freeze wins
    c.remaining = secs;
    c.slowMo = finisher && koBlow;               // finisher-KO: slow-mo, not a hard cut
    c.timeScale = c.slowMo ? 0.08f : 0.0f;
}

inline void hitStopUpdate(HitStopClock& c, float realDt) {
    if (c.remaining <= 0.0f) { c.timeScale = 1.0f; return; }
    c.remaining -= realDt;
    if (c.remaining <= 0.0f) { c.remaining = 0.0f; c.timeScale = 1.0f; c.slowMo = false; }
}

// Write the clock into the existing HitStop struct (BannonPhysicsLaws.h) so UE/web
// code reading it sees REAL values (this is the wire-up: the stub struct becomes the
// live readout). Template, not a typed parameter — see the NOTE at the top.
template <typename T>
inline void hitStopFillStruct(const HitStopClock& c, T& out) {
    out.durationFrames = c.remaining * 60.0f;
    out.timeDilation = c.timeScale;
}

// ── TRAUMA CAMERA SHAKE ──────────────────────────────────────────────────────────────
// Trauma 0..1, added on impacts, decaying at ~1.2/s. Shake amplitude is trauma² (the
// Eiserloh rule: small hits barely move the camera, big ones shake it hard — the
// square is what makes the difference between a jab and a finisher FEEL different).
// Offsets come from smooth noise so the shake never snaps between frames.
struct TraumaShake {
    float trauma = 0.0f;   // 0..1
    float time = 0.0f;     // running clock for the noise
};

inline void shakeAddTrauma(TraumaShake& s, float amount) {
    s.trauma += amount;
    if (s.trauma > 1.0f) s.trauma = 1.0f;
}

// trauma from an impact: velocity-driven (S4: damage is velocity-based — the camera
// should be too). 1 m/s of impact velocity ≈ 0.08 trauma; a 5 m/s slam ≈ 0.4;
// a finisher-level 8+ m/s impact caps at 1.0.
inline float traumaFromImpact(float impactVelMs, bool finisher) {
    float t = impactVelMs * 0.08f + (finisher ? 0.25f : 0.0f);
    return t > 1.0f ? 1.0f : t;
}

struct ShakeOffset {
    float x, y;     // translation offset, in "screen fraction" units (× maxOffset at use)
    float roll;     // roll offset, radians (× maxRoll at use)
};

inline ShakeOffset shakeSample(TraumaShake& s, float dt) {
    s.time += dt;
    s.trauma -= dt * 1.2f;                        // decay
    if (s.trauma < 0.0f) s.trauma = 0.0f;
    float amp = s.trauma * s.trauma;              // the square is the whole trick
    // three noise channels at different speeds so x/y/roll never move in lockstep.
    // 7–13 Hz: fast enough to read as impact, slow enough that no single frame
    // teleports (the value noise is C1-continuous by construction — smoothstep
    // interpolation — so the shake can jitter but never snap).
    float nx = feelNoise1D(s.time * 11.0f) * 2.0f - 1.0f;
    float ny = feelNoise1D(s.time * 13.0f + 13.7f) * 2.0f - 1.0f;
    float nr = feelNoise1D(s.time * 7.0f + 71.3f) * 2.0f - 1.0f;
    ShakeOffset o{ nx * amp, ny * amp, nr * amp };
    return o;
}

// ── THE IMPACT ROUTER ────────────────────────────────────────────────────────────────
// One impact event in, the whole feel package out. The resolver calls this once per
// landed hit (after damage is computed) and hands the results to the three systems
// that consume them: the hit-stop clock, the camera shake, and the crowd.
struct FeelPackage {
    float hitStopFramesOut;   // frames to freeze
    float traumaAdd;          // trauma to add to the camera
    float crowdExcite;        // 0..1 excitement delta for the crowd state
};

inline FeelPackage routeImpact(float damage, float impactVelMs, bool finisher, bool koBlow) {
    FeelPackage p;
    p.hitStopFramesOut = hitStopFrames(damage, finisher, koBlow);
    p.traumaAdd = traumaFromImpact(impactVelMs, finisher);
    // crowd pop: velocity is what the crowd reacts to (bannon_universe.h crowd
    // kinetics), with a finisher/KO bonus. 5 m/s ≈ 0.35 pop; a finisher KO ≈ 0.9.
    float pop = impactVelMs * 0.07f + (finisher ? 0.25f : 0.0f) + (koBlow ? 0.30f : 0.0f);
    p.crowdExcite = pop > 1.0f ? 1.0f : pop;
    return p;
}

} // namespace bannon
