#pragma once
// BANNON arena bounds. Same ragdoll core; only the environment collision matrix changes.
// Wrestling = bounded ring (ropes push back). God Within (Tekken-style) = open arena, free traversal.
#include "bannon_math.h"
#include "bannon_core.h"

namespace bannon {

enum ArenaMode { RING_4, RING_6, OPEN };   // OPEN = God Within open-arena traversal

// ── CREATE-A-RING (P6) ───────────────────────────────────────────────────────────────────────────
// Each side of the ring can be configured: normal ropes, barbed wire, no ropes at all, or light
// tubes strung as ropes. The deck layer matters too: mat absorbs, bare boards sting, wire netting
// cuts. Defaults are the standard ring (normal ropes, mat).
enum RingSideKind { RING_SIDE_NORMAL = 0, RING_SIDE_BARBED, RING_SIDE_NONE, RING_SIDE_LIGHT_TUBE };
struct RingSide { RingSideKind kind = RING_SIDE_NORMAL; };
enum RingLayerKind { RING_LAYER_MAT = 0, RING_LAYER_BOARDS, RING_LAYER_WIRE };
struct RingLayer { RingLayerKind kind = RING_LAYER_MAT; };

// Running into a side's ropes. Normal ropes rebound you clean; barbed wire rebounds you AND cuts;
// no ropes means you go straight out (no rebound, no damage — the floor does that); light tubes
// give way and cut (no rebound — the tubes are gone).
struct RopeContact { bool rebounded; float damage; float bleedRisk; bool fellOut; };
inline RopeContact ropeContact(const RingSide& side, float approachVel, float massKg) {
    RopeContact r{};
    float v = approachVel > MAX_BODY_VEL ? MAX_BODY_VEL : (approachVel < 0.f ? 0.f : approachVel);
    switch (side.kind) {
        case RING_SIDE_NORMAL:
            r.rebounded = true; break;
        case RING_SIDE_BARBED:
            r.rebounded = true;
            r.damage = v * massKg * DMG_SCALE * 0.15f; r.bleedRisk = 0.4f; break;
        case RING_SIDE_NONE:
            r.fellOut = true; break;
        case RING_SIDE_LIGHT_TUBE:
            r.damage = v * massKg * DMG_SCALE * 0.35f; r.bleedRisk = 0.5f; break;
    }
    return r;
}

// Landing on the deck: the layer decides how much of the fall the ring eats.
struct RingImpact { float damage; float bleedRisk; };
inline RingImpact ringLayerImpact(const RingLayer& layer, float fallVel, float massKg) {
    RingImpact r{};
    float v = fallVel > MAX_BODY_VEL ? MAX_BODY_VEL : (fallVel < 0.f ? 0.f : fallVel);
    float base = v * massKg * DMG_SCALE;
    switch (layer.kind) {
        case RING_LAYER_MAT:    r.damage = base * 0.25f; break;                    // canvas absorbs
        case RING_LAYER_BOARDS: r.damage = base * 0.6f; break;                     // bare boards sting
        case RING_LAYER_WIRE:   r.damage = base * 0.45f; r.bleedRisk = 0.35f; break; // netting cuts
    }
    return r;
}

struct Arena {
    ArenaMode mode = RING_4;
    float floorY   = 0.0f;
    float halfSize = 3.0f;   // ring half-extent; ignored when OPEN uses openHalf
    float openHalf = 30.0f;  // God Within stage half-extent
    float ropeY    = 1.2f;   // top rope height (ring only)
    float restitution = 0.35f;
    RingSide sides[4];       // Create-A-Ring: one config per side (N/E/S/W), default normal ropes
    RingLayer layer;         // Create-A-Ring: deck layer, default mat

    // clamp a body to the environment; returns true if it hit a bound (for rope-rebound / stage edge)
    bool contain(Vec3& pos, Vec3& vel) const {
        bool hit = false;
        if (pos.y < floorY) { pos.y = floorY; vel.y = -vel.y * restitution; hit = true; }

        if (mode == OPEN) {
            // open stage: only a soft outer wall so fighters can traverse freely
            if (std::fabs(pos.x) > openHalf) { pos.x = (pos.x > 0 ? openHalf : -openHalf); vel.x = -vel.x * restitution; hit = true; }
            if (std::fabs(pos.z) > openHalf) { pos.z = (pos.z > 0 ? openHalf : -openHalf); vel.z = -vel.z * restitution; hit = true; }
            return hit;
        }

        // ring: ropes rebound bodies below ropeY at the boundary; above ropeY they can go over
        float lim = halfSize;
        if (pos.y < ropeY) {
            if (std::fabs(pos.x) > lim) { pos.x = (pos.x > 0 ? lim : -lim); vel.x = -vel.x * (restitution + 0.3f); hit = true; }
            if (std::fabs(pos.z) > lim) { pos.z = (pos.z > 0 ? lim : -lim); vel.z = -vel.z * (restitution + 0.3f); hit = true; }
        }
        return hit;
    }
};

} // namespace bannon
