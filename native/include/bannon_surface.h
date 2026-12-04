#pragma once
// BANNON surface-aware damage + persistent debris (UVPW reverse-engineering wire-up, 2026-11-19).
//
// Design DNA: Ultra Violence Pro Wrestling, Jan 2020 (MDK Club interview) and Apr 2021
// (Dre41 interview) — see docs/northstars/UVPW_DESIGN.md §4, §12, §17.
//   - Surface-aware damage: "an exposed ring mat (down to the wood) or a concrete ring
//     mat could bust a wrestler open from a DDT" — the damage system reads the surface
//     material (Apr 2021).
//   - Persistent debris: "The big chunks of things won't disappear... if you go through
//     something like a table, that's going to be evidence of you having gone through
//     that for the rest of the match... as a player, you leave a trail of what you've
//     done... glass left all over the surfaces wherever you are, and then... if you
//     take a bump onto those shards of glass that are still there, you're reacting a
//     different way, and you'll be able to drag people through that glass." (Jan 2020)
// BANNON's own implementation from the described mechanics; no other game's code, art,
// or text.
//
// Relationship to W5 (PR #118, unmerged at the time of writing): W5's ringLayerImpact
// (bannon_arena.h on that branch) covers the RING's layers (mat → boards → wire
// netting). This header is the general surface-material read — it covers every surface
// in the arena (ring, apron, floor, concrete, glass-strewn ground) plus the debris
// field that persists for the match. When both land, the UE side should read this
// header for the material and W5's for the ring-layer state; the two agree on the
// shape (boards sting more than the mat; wire cuts). The UVPW sources document the
// shape (material-driven damage + bust-open; debris persists and changes bumps;
// drag-through-glass) but not the numbers — the numbers below are BANNON's tuning,
// pinned by native/tests/test_uvpw_hazards.cpp.
#include "bannon_core.h"
#include <cmath>
#include <algorithm>

namespace bannon {

// ── surface materials ──────────────────────────────────────────────────────────────────────────
enum SurfaceMaterial {
    SURFACE_MAT = 0,       // ring mat — absorbs, rarely cuts
    SURFACE_EXPOSED_WOOD,  // boards with the mat torn up — hard, busts open
    SURFACE_CONCRETE,      // arena floor / exposed concrete — hardest, busts open
    SURFACE_GLASS_SHARDS,  // ground strewn with broken glass — cuts on every bump
    SURFACE_BARBED_NET,    // barbed-wire netting under the boards — cuts
    SURFACE_STEEL,         // steel steps / guardrails — hard, no cut
};

// damage multiplier on the raw bump, and the bleed risk, per material. The mat is the
// baseline (1.0x, no bleed); exposed wood and concrete hit harder AND open cuts — a
// DDT on bare wood busts a wrestler open where the same DDT on the mat would not.
inline float surfaceDamageMult(SurfaceMaterial m) {
    switch (m) {
        case SURFACE_MAT:          return 1.0f;
        case SURFACE_EXPOSED_WOOD: return 1.6f;
        case SURFACE_CONCRETE:     return 2.0f;
        case SURFACE_GLASS_SHARDS: return 1.3f;
        case SURFACE_BARBED_NET:   return 1.4f;
        case SURFACE_STEEL:        return 1.8f;
        default:                   return 1.0f;
    }
}

inline float surfaceBleedRisk(SurfaceMaterial m) {
    switch (m) {
        case SURFACE_MAT:          return 0.00f;
        case SURFACE_EXPOSED_WOOD: return 0.45f;
        case SURFACE_CONCRETE:     return 0.55f;
        case SURFACE_GLASS_SHARDS: return 0.70f;
        case SURFACE_BARBED_NET:   return 0.65f;
        case SURFACE_STEEL:        return 0.10f;
        default:                   return 0.00f;
    }
}

struct SurfaceImpact {
    float damage = 0.0f;
    float bleedRisk = 0.0f;
    bool  bustsOpen = false;  // a cut opened — the bleed system should start bleeding
};

// a bump onto a surface: raw bump (the turnbuckle law's velocity × mass shape) times
// the material multiplier. Busts open when the material's bleed risk is real (>= 0.4)
// and the bump had real speed behind it (>= 2.0 m/s) — a gentle roll onto wood does
// not open a cut; a DDT does.
inline SurfaceImpact surfaceImpact(float impactVel, float massKg, SurfaceMaterial m) {
    SurfaceImpact r{};
    float v = impactVel < 0.0f ? 0.0f : impactVel;
    float mass = massKg < 0.0f ? 0.0f : massKg;
    float raw = v * (0.5f + mass / 100.0f) * 2.0f;
    r.damage = raw * surfaceDamageMult(m);
    r.bleedRisk = surfaceBleedRisk(m);
    r.bustsOpen = (r.bleedRisk >= 0.4f && v >= 2.0f);
    return r;
}

// ── persistent debris ──────────────────────────────────────────────────────────────────────────
// Debris NEVER despawns: "that's going to be evidence of you having gone through that
// for the rest of the match." The field holds up to 32 piles; when it is full, new
// debris merges into the nearest pile of the same kind (the trail gets denser, it
// never gets cleaned up). Positions are ground-plane (x, z) in metres.
enum DebrisKind { DEBRIS_GLASS = 0, DEBRIS_WOOD, DEBRIS_TUBE, DEBRIS_BARBED };

struct DebrisPile {
    DebrisKind kind = DEBRIS_GLASS;
    float x = 0.0f, z = 0.0f;
    float density = 0.0f;  // 0..1 — how much debris is in the pile
};

constexpr int MAX_DEBRIS_PILES = 32;

struct DebrisField {
    DebrisPile piles[MAX_DEBRIS_PILES];
    int count = 0;

    void reset() { count = 0; }
};

// drop debris at a spot. Merges with a pile of the same kind within 1.0 m (density
// adds, capped at 1.0); otherwise starts a new pile. If the field is full, the debris
// still lands — it merges into the nearest same-kind pile regardless of distance, so
// nothing is ever lost.
inline void addDebris(DebrisField& f, DebrisKind kind, float x, float z, float density) {
    float d = density < 0.0f ? 0.0f : (density > 1.0f ? 1.0f : density);
    int best = -1;
    float bestDistSq = 1.0f;  // merge radius 1.0 m
    for (int i = 0; i < f.count; ++i) {
        if (f.piles[i].kind != kind) continue;
        float dx = f.piles[i].x - x, dz = f.piles[i].z - z;
        float distSq = dx * dx + dz * dz;
        if (distSq < bestDistSq) { bestDistSq = distSq; best = i; }
    }
    if (best >= 0) {
        f.piles[best].density = std::min(1.0f, f.piles[best].density + d);
        return;
    }
    if (f.count < MAX_DEBRIS_PILES) {
        f.piles[f.count++] = DebrisPile{kind, x, z, d};
        return;
    }
    // field full: merge into the nearest same-kind pile, however far — debris persists
    int nearest = -1;
    float nearestSq = 1e30f;
    for (int i = 0; i < f.count; ++i) {
        if (f.piles[i].kind != kind) continue;
        float dx = f.piles[i].x - x, dz = f.piles[i].z - z;
        float distSq = dx * dx + dz * dz;
        if (distSq < nearestSq) { nearestSq = distSq; nearest = i; }
    }
    if (nearest >= 0) f.piles[nearest].density = std::min(1.0f, f.piles[nearest].density + d);
}

// total debris density of one kind within `radiusM` of a point (0..1, capped)
inline float debrisDensityAt(const DebrisField& f, DebrisKind kind, float x, float z, float radiusM) {
    float total = 0.0f;
    float r2 = radiusM * radiusM;
    for (int i = 0; i < f.count; ++i) {
        if (f.piles[i].kind != kind) continue;
        float dx = f.piles[i].x - x, dz = f.piles[i].z - z;
        if (dx * dx + dz * dz <= r2) total += f.piles[i].density;
    }
    return std::min(1.0f, total);
}

// ── bumps onto debris ──────────────────────────────────────────────────────────────────────────
// "If you take a bump onto those shards of glass that are still there, you're reacting
// a different way." A bump onto debris adds cut damage on top of the surface damage
// and changes the bump reaction — the caller plays the glass reaction, not the clean
// bump. The extra cut scales on the debris density under the landing spot.
enum BumpReaction { BUMP_CLEAN = 0, BUMP_GLASS, BUMP_BARBED, BUMP_WOOD_SPLINTERS };

inline BumpReaction bumpReactionOnDebris(const DebrisField& f, float x, float z, float radiusM) {
    if (debrisDensityAt(f, DEBRIS_GLASS, x, z, radiusM) > 0.0f) return BUMP_GLASS;
    if (debrisDensityAt(f, DEBRIS_BARBED, x, z, radiusM) > 0.0f) return BUMP_BARBED;
    if (debrisDensityAt(f, DEBRIS_WOOD, x, z, radiusM) > 0.0f) return BUMP_WOOD_SPLINTERS;
    return BUMP_CLEAN;
}

// extra cut damage from landing on debris: density * impact velocity * the kind's cut
// rate. Glass cuts hardest; wood splinters least.
inline float debrisCutDamage(DebrisKind kind, float density, float impactVel) {
    float rate = 0.0f;
    switch (kind) {
        case DEBRIS_GLASS:  rate = 6.0f; break;
        case DEBRIS_BARBED: rate = 5.0f; break;
        case DEBRIS_TUBE:   rate = 4.0f; break;
        case DEBRIS_WOOD:   rate = 2.5f; break;
        default:            rate = 0.0f; break;
    }
    float d = density < 0.0f ? 0.0f : (density > 1.0f ? 1.0f : density);
    float v = impactVel < 0.0f ? 0.0f : impactVel;
    return d * v * rate;
}

// ── drag-through-glass ─────────────────────────────────────────────────────────────────────────
// Dragging an opponent through broken glass on the ground is a distinct interaction
// (Jan 2020): damage accrues per metre dragged, scaled by the glass density under the
// drag path. The caller samples the density along the path and passes the average.
inline float dragThroughGlass(float distanceM, float glassDensity) {
    float d = distanceM < 0.0f ? 0.0f : distanceM;
    float g = glassDensity < 0.0f ? 0.0f : (glassDensity > 1.0f ? 1.0f : glassDensity);
    return d * g * 8.0f;  // 8 damage per metre at full glass density
}

} // namespace bannon
