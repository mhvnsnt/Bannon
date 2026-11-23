#pragma once
// BANNON turnbuckle contraptions — "Tom and Jerry" Rube-Goldberg traps
// (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Ultra Violence Pro Wrestling's Tom and Jerry turnbuckle contraptions,
// built with Gorlando (the Orlando Death Squad — real-world DIY deathmatch
// contraption builders). Gackdaw planned to bring in at least 10–15 of Gorlando's
// existing spots plus 5–10 brand-new designs just for the game (Dre41 interview, Apr
// 2021) — see docs/northstars/UVPW_DESIGN.md §14 and §19. The named example is the
// Four Loko: a door, a layer of light tubes, a plane of glass on top ("apparently it
// went a bit gnarly"). A contraption is a chain of stages rigged to a turnbuckle (or
// any trigger point): trip it, and the stages fire in sequence — door breaks, tubes
// shatter, glass collapses — each stage hitting the victim still in the trap zone.
// BANNON's own implementation from the described mechanic; no other game's code, art,
// or text. The contraption names (Four Loko, Cloud Buster) are Gorlando's real spots,
// recorded here as reference — BANNON's in-game contraptions get BANNON names.
//
// The UVPW sources document the shape (turnbuckle-triggered, staged chain, named
// multi-part builds) but not the numbers — the damage and timing below are BANNON's
// tuning, pinned by native/tests/test_uvpw_hazards.cpp. Stage damage uses the
// turnbuckle law's mass factor (bannon_turnbuckle.h), so a heavyweight eats a bigger
// chain than a cruiserweight.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── stages ─────────────────────────────────────────────────────────────────────────────────────
enum ContraptionStageKind {
    STAGE_DOOR = 0,      // a door / board breaks under the victim
    STAGE_LIGHT_TUBES,   // a layer of light tubes shatters (cuts + bleeds)
    STAGE_GLASS_PLANE,   // a plane of glass collapses (cuts + bleeds)
    STAGE_BARBED_DROP,   // barbed wire / barbed boards drop onto the victim
    STAGE_FIRE_BURST,    // a flaming bundle ignites (fire damage, brief)
};

struct ContraptionStage {
    ContraptionStageKind kind = STAGE_DOOR;
    float baseDamage = 10.0f;  // before the mass factor
    float delaySec = 0.25f;    // after the previous stage fired (0 = with it)
    float bleedRisk = 0.0f;    // 0..1 — glass and tubes open cuts
};

constexpr int MAX_CONTRAPTION_STAGES = 4;

struct ContraptionDef {
    ContraptionStage stages[MAX_CONTRAPTION_STAGES];
    int stageCount = 0;
    float zoneRadiusM = 1.5f;  // the victim must be inside this radius to eat a stage
};

// the Four Loko (Gorlando's real spot, Apr 2021): door + light tubes + glass plane.
// Full chain at 100 kg: (12 + 18 + 24) * 1.5 = 81 damage plus bleed from stages 2–3.
inline ContraptionDef fourLokoContraption() {
    ContraptionDef d{};
    d.stageCount = 3;
    d.stages[0] = ContraptionStage{STAGE_DOOR,        12.0f, 0.00f, 0.00f};
    d.stages[1] = ContraptionStage{STAGE_LIGHT_TUBES, 18.0f, 0.25f, 0.45f};
    d.stages[2] = ContraptionStage{STAGE_GLASS_PLANE, 24.0f, 0.25f, 0.60f};
    d.zoneRadiusM = 1.5f;
    return d;
}

// ── trigger ────────────────────────────────────────────────────────────────────────────────────
// The trap trips when a body is driven into the rigged turnbuckle hard enough — the
// same "driven into the corner at speed" moment the turnbuckle law measures. A tap
// does not trip it; the trigger needs a real smash.
constexpr float CONTRAPTION_TRIGGER_VEL = 2.0f;  // m/s into the rigged turnbuckle

inline bool contraptionTriggered(float impactVel, bool armed) {
    return armed && impactVel >= CONTRAPTION_TRIGGER_VEL;
}

// ── the chain ──────────────────────────────────────────────────────────────────────────────────
struct ContraptionStageResult {
    bool  fired = false;
    float damage = 0.0f;
    float bleedRisk = 0.0f;
    ContraptionStageKind kind = STAGE_DOOR;
};

struct ContraptionRun {
    bool  running = false;
    int   stageIndex = 0;   // next stage to fire
    float stageTimer = 0.0f; // time since the last stage fired
    float totalDamage = 0.0f;
    int   stagesFired = 0;

    void start() {
        running = true;
        stageIndex = 0;
        stageTimer = 0.0f;
        totalDamage = 0.0f;
        stagesFired = 0;
    }
};

// stage damage: base scaled by the victim's mass (the turnbuckle law's mass factor —
// a heavyweight carries more momentum through the chain).
inline float contraptionStageDamage(const ContraptionStage& stage, float massKg) {
    float m = massKg < 0.0f ? 0.0f : massKg;
    return stage.baseDamage * (0.5f + m / 100.0f);
}

// advance the chain one tick. `victimInZone` is whether the victim is still inside
// the trap radius — a stage only lands on a victim who is still there when it fires,
// so a victim who rolls clear after the door breaks eats the door, not the glass.
// Returns the stage that fired this tick, if any. The run ends when the last stage
// fires or the victim leaves the zone with stages still unfired (the chain fizzles —
// the trap is spent either way and must be re-rigged).
inline ContraptionStageResult contraptionStep(ContraptionRun& run, const ContraptionDef& def,
                                              float victimMassKg, bool victimInZone, float dt) {
    ContraptionStageResult r{};
    if (!run.running || run.stageIndex >= def.stageCount) return r;
    if (!victimInZone) {
        run.running = false;  // victim cleared the zone: the rest of the chain misses
        return r;
    }
    run.stageTimer += dt;
    const ContraptionStage& stage = def.stages[run.stageIndex];
    if (run.stageTimer < stage.delaySec && run.stagesFired > 0) return r;
    // the first stage fires immediately on trigger (its delay is ignored — the trip IS the hit)
    r.fired = true;
    r.kind = stage.kind;
    r.damage = contraptionStageDamage(stage, victimMassKg);
    r.bleedRisk = stage.bleedRisk;
    run.totalDamage += r.damage;
    ++run.stagesFired;
    ++run.stageIndex;
    run.stageTimer = 0.0f;
    if (run.stageIndex >= def.stageCount) run.running = false;
    return r;
}

} // namespace bannon
