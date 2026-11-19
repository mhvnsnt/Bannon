#include "bannon_weapon.h"
#include "bannon_arena.h"
#include "bannon_strike.h"
#include "bannon_grapple.h"
#include "bannon_referee.h"
#include "bannon_universe.h"
#include "bannon_crowd.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

// W5 P5–P7/P9 pins: the exact native numbers the UE systems in
// unreal/Source/BannonCore (shattering, ropes, arena config, dive tiers,
// handoff, submission rewire) rely on. If the laws move, these fail LOUDLY.
//
//   - Light tubes shatter at 60 N (a firm swing, not a tap) and cut, not bludgeon.
//   - Create-A-Weapon is tradeoffs: heavier hits harder AND swings slower AND
//     gasses faster; glass shatters; barbed bleeds.
//   - Rope contact: normal rebounds clean, barbed rebounds + cuts, no ropes =
//     out you go, light tubes give way + cut.
//   - Ring layer: boards sting more than the mat; wire netting cuts.
//   - Dive damage comes from the FALL (sqrt(2gh)) — NOT capped at MAX_BODY_VEL,
//     or a balcony dive would hit like a top-rope splash. The height bonus is
//     the whole point of climbing higher.
//   - Rope tangle: slow or gassed flops in instead of rebounding; the escape
//     reuses the cornerEscapeStep shape with wrap depth as extra distance.
//   - Pin fatigue: every escaped pin makes the next one harder (up to -35%).
//   - Submission struggle states mirror the lift model's outcome shape.
//   - Announce tables are flimsier than ring tables (250 N vs 350 N).

#define CHECK(c, ...) do { if (!(c)) { ++fails; std::printf("FAIL %d: ", __LINE__); std::printf(__VA_ARGS__); std::printf("\n"); } } while (0)
#define NEAR(a, b, eps) (std::fabs((a) - (b)) <= (eps))

int main() {
    int fails = 0;

    // ── P5: light tubes ──
    {
        LightTubeImpact hard = lightTubeImpact(3.0f, 80.0f);   // 240 N > 60 N
        CHECK(hard.shattered, "firm swing shatters the tube");
        CHECK(NEAR(hard.cutDamage, 240.0f * DMG_SCALE * 0.35f, 0.01f), "cut damage = force*scale*0.35");
        CHECK(NEAR(hard.bleedRisk, 0.65f, 0.01f), "bleed risk 0.35 + 0.1*v");
        LightTubeImpact tap = lightTubeImpact(0.5f, 80.0f);    // 40 N < 60 N
        CHECK(!tap.shattered && tap.cutDamage == 0.0f, "a tap does not shatter the tube");
    }

    // ── P7: Create-A-Weapon tradeoffs ──
    {
        CawWeaponStats chair = buildCustomWeapon(CawWeaponSpec{CAW_STEEL, 3.5f, 0.9f, false});
        CawWeaponStats steps = buildCustomWeapon(CawWeaponSpec{CAW_STEEL, 18.0f, 1.2f, false});
        CHECK(steps.damageMult > chair.damageMult * 2.0f, "heavy steps hit much harder than a chair");
        CHECK(steps.swingSpeedMult < chair.swingSpeedMult, "heavy steps swing slower than a chair");
        CHECK(steps.staminaMult > chair.staminaMult, "heavy steps gas faster than a chair");
        CHECK(NEAR(chair.swingSpeedMult, 1.0f / 1.18f, 0.01f), "chair swing speed 1/(1+3*0.06)");
        CawWeaponStats glass = buildCustomWeapon(CawWeaponSpec{CAW_GLASS, 1.0f, 1.0f, false});
        CHECK(NEAR(glass.shatterThresholdN, 60.0f, 0.01f), "glass shatters at the light-tube threshold");
        CHECK(NEAR(glass.bleedRisk, 0.35f, 0.01f), "glass bleeds");
        CHECK(NEAR(glass.weapon.integrity, 15.0f, 0.01f), "glass is one-hit integrity");
        CHECK(chair.shatterThresholdN > 1e5f, "steel effectively never shatters");
        CawWeaponStats barbed = buildCustomWeapon(CawWeaponSpec{CAW_WOOD, 3.5f, 0.9f, true});
        CawWeaponStats plain = buildCustomWeapon(CawWeaponSpec{CAW_WOOD, 3.5f, 0.9f, false});
        CHECK(NEAR(barbed.bleedRisk, 0.45f, 0.01f), "barbed wrap bleeds");
        CHECK(barbed.staminaMult > plain.staminaMult, "barbs drag on the swing");
    }

    // ── P6: rope contact + ring layer ──
    {
        RopeContact normal = ropeContact(RingSide{RING_SIDE_NORMAL}, 2.0f, 100.0f);
        CHECK(normal.rebounded && normal.damage == 0.0f && !normal.fellOut, "normal ropes rebound clean");
        RopeContact barbed = ropeContact(RingSide{RING_SIDE_BARBED}, 2.0f, 100.0f);
        CHECK(barbed.rebounded && NEAR(barbed.damage, 240.0f, 0.01f) && NEAR(barbed.bleedRisk, 0.4f, 0.01f),
              "barbed wire rebounds and cuts (2*100*8*0.15)");
        RopeContact none = ropeContact(RingSide{RING_SIDE_NONE}, 2.0f, 100.0f);
        CHECK(none.fellOut && !none.rebounded, "no ropes means out you go");
        RopeContact tubes = ropeContact(RingSide{RING_SIDE_LIGHT_TUBE}, 2.0f, 100.0f);
        CHECK(!tubes.rebounded && NEAR(tubes.damage, 560.0f, 0.01f) && NEAR(tubes.bleedRisk, 0.5f, 0.01f),
              "light-tube ropes give way and cut (2*100*8*0.35)");
        RingImpact mat = ringLayerImpact(RingLayer{RING_LAYER_MAT}, 3.0f, 100.0f);
        RingImpact boards = ringLayerImpact(RingLayer{RING_LAYER_BOARDS}, 3.0f, 100.0f);
        RingImpact wire = ringLayerImpact(RingLayer{RING_LAYER_WIRE}, 3.0f, 100.0f);
        CHECK(boards.damage > wire.damage && wire.damage > mat.damage, "boards sting most, mat absorbs most");
        CHECK(NEAR(wire.bleedRisk, 0.35f, 0.01f), "wire netting cuts");
        Arena a;  // defaults are the standard ring
        CHECK(a.sides[0].kind == RING_SIDE_NORMAL && a.layer.kind == RING_LAYER_MAT,
              "arena defaults: normal ropes, mat");
    }

    // ── P6: dive height tiers ──
    {
        CHECK(diveTier(1.5f) == DIVE_TOP_ROPE, "1.5 m is top rope");
        CHECK(diveTier(3.0f) == DIVE_LADDER, "3 m is ladder");
        CHECK(diveTier(6.1f) == DIVE_BALCONY, "6.1 m (20 ft) is balcony");
        CHECK(diveTier(10.0f) == DIVE_EXTREME, "10 m is extreme");
        float top = diveDamage(1.5f, 100.0f);
        float balcony = diveDamage(6.1f, 100.0f);
        CHECK(balcony > top * 1.5f, "balcony dive hits much harder than top rope (height bonus)");
        float capped = 100.0f * MAX_BODY_VEL * DMG_SCALE * 0.35f;  // what the body cap would allow
        CHECK(balcony > capped, "balcony damage beats the MAX_BODY_VEL cap — the fall is uncapped");
        CHECK(NEAR(top, 100.0f * std::sqrt(2.0f * 9.81f * 1.5f) * DMG_SCALE * 0.35f, 0.01f),
              "top-rope damage is mass*sqrt(2gh)*scale*0.35");
    }

    // ── P6: rope tangle + escape ──
    {
        CHECK(ropeTangles(0.5f, 1.0f), "walking into the ropes tangles");
        CHECK(!ropeTangles(3.0f, 1.0f), "a fresh sprint rebounds");
        CHECK(ropeTangles(2.0f, 0.0f), "a gassed jog tangles (threshold 2.5)");
        CHECK(!ropeTangles(2.0f, 1.0f), "the same jog rebounds when fresh (threshold 1.0)");
        float p = 0.0f;
        CHECK(!ropeEscapeStep(p, 1.0f, 1.0f, 1.0f, 0.5f), "deep tangle (wrap 0.5) not free after 1 s");
        CHECK(ropeEscapeStep(p, 1.0f, 1.0f, 1.0f, 0.5f), "free after 2 s of full mash at full stamina");
        float gassed = 0.0f, fresh = 0.0f;
        ropeEscapeStep(gassed, 1.0f, 0.0f, 1.0f, 0.5f);
        ropeEscapeStep(fresh, 1.0f, 1.0f, 1.0f, 0.5f);
        CHECK(gassed < fresh, "a gassed wrestler works the ropes slower");
    }

    // ── P9: pin fatigue ──
    {
        KickoutResult fresh = pinKickout(0.25f, 0.25f, 1.0f, 1.0f);
        KickoutResult tired = pinKickoutFatigued(0.25f, 0.25f, 1.0f, 1.0f, 1.0f);
        CHECK(fresh.escaped, "reserve 0.25 escapes a fresh pin");
        CHECK(!tired.escaped, "full fatigue (reserve 0.1625) fails the same pin");
        KickoutResult zero = pinKickoutFatigued(0.25f, 0.25f, 1.0f, 1.0f, 0.0f);
        CHECK(zero.escaped && NEAR(zero.burstVel, fresh.burstVel, 0.001f),
              "zero fatigue is exactly the plain kickout");
        // Crowd variant: a hot room (bonus 0.30 on the hp fraction) saves a
        // fresh wrestler at reserve 0.25 — but full fatigue eats the boost too.
        KickoutResult crowdFresh = pinKickoutCrowdFatigued(0.10f, 0.10f, 1.0f, 1.0f, 1.0f, 1.0f, 0.0f);
        KickoutResult crowdTired = pinKickoutCrowdFatigued(0.10f, 0.10f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f);
        CHECK(crowdFresh.escaped, "hot room saves a fresh wrestler (reserve 0.25)");
        CHECK(!crowdTired.escaped, "full fatigue beats the hot room (reserve 0.1625)");
        KickoutResult crowdPlain = pinKickoutCrowd(0.10f, 0.10f, 1.0f, 1.0f, 1.0f, 1.0f);
        CHECK(crowdFresh.escaped && NEAR(crowdFresh.burstVel, crowdPlain.burstVel, 0.001f),
              "zero fatigue is exactly the plain crowd kickout");
    }

    // ── P9: submission struggle states mirror the lift model ──
    {
        SubJoint held{0.9f, 1.2f, 1000.0f};
        CHECK(submissionStruggleState(held, 0.8f, 0.2f, 440.0f) == SUB_CONTROLLED,
              "deep hold, attacker cranking = controlled");
        CHECK(submissionStruggleState(held, 0.5f, 0.6f, 440.0f) == SUB_STRUGGLE,
              "crank matched by resist = struggle");
        SubJoint building{0.3f, 1.2f, 1000.0f};
        CHECK(submissionStruggleState(building, 0.8f, 0.1f, 440.0f) == SUB_HOLDING,
              "shallow hold, crank building = holding");
        SubJoint free{0.0f, 1.2f, 1000.0f};
        CHECK(submissionStruggleState(free, 0.8f, 0.2f, 440.0f) == SUB_ESCAPED,
              "rotation worked back to neutral = escaped");
        SubJoint wrecked{0.9f, 1.2f, 0.0f};
        CHECK(submissionStruggleState(wrecked, 0.8f, 0.2f, 440.0f) == SUB_TAPPED,
              "wrecked limb = tapped");
        CHECK(submissionStruggleState(building, 0.05f, 0.05f, 440.0f) == SUB_STALL,
              "both passive = stall");
    }

    // ── P6: announce tables are flimsier than ring tables ──
    {
        TableImpact announce = tableImpact(100.0f, 3.0f, 250.0f);  // 300 N
        TableImpact ring = tableImpact(100.0f, 3.0f, 350.0f);
        CHECK(announce.shattered && !ring.shattered, "300 N shatters the announce table, not the ring table");
    }

    if (fails == 0) std::printf("w5_p5p9: all checks passed\n");
    return fails == 0 ? 0 : 1;
}
