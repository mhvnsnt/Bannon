#include "bannon_ghoul.h"
#include "bannon_stateffects.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

// UVPW wire-up ghoul pins (2026-11-19): the ghoul meter + feed + finisher buckets, and
// the stat-effect / context-tag system. The UVPW sources document the shape of each
// system (and the needles 2–3× / Taipei 2× multipliers); the remaining numbers are
// BANNON's tuning, pinned here so a retune fails LOUDLY.
//
//   - Ghoul meter: fills from weapon/deathmatch spots and from feeding the victim
//     into hazards (UVPW Jun 2026); at 100 a signature ghoul spot is available.
//     Finishers come in two buckets of three slots (UVPW Apr 2021). The ghoul spot
//     never finishes the match by itself — the victim is always left on >= 5% HP.
//   - Stat effects: visual + gameplay payload packages that stack (UVPW Apr 2021) —
//     needles in the head (DoT + head damage ×2.5), Taipei glass gloves (fists ×2),
//     flaming elbow (fire damage, ~2.5 s), barefoot (feet take more, kicks deal
//     less). Every effect carries context tags ("every state in the game is
//     described by a context tag", Jun 2025); effects self-clean on expiry.

#define CHECK(c, ...) do { if (!(c)) { ++fails; std::printf("FAIL %d: ", __LINE__); std::printf(__VA_ARGS__); std::printf("\n"); } } while (0)
#define NEAR(a, b, eps) (std::fabs((a) - (b)) <= (eps))

int main() {
    int fails = 0;

    // ── ghoul meter: fills from spots, caps at 100 ──
    {
        GhoulMeter m{};
        CHECK(!m.ready() && NEAR(m.meter, 0.0f, 0.001f), "meter starts empty");
        m.addEvent(GHOUL_WEAPON_HIT);
        CHECK(NEAR(m.meter, 8.0f, 0.001f), "weapon hit: +8");
        m.addEvent(GHOUL_TUBE_SHATTER);
        CHECK(NEAR(m.meter, 20.0f, 0.001f), "tube shatter: +12");
        m.addEvent(GHOUL_TABLE_SPOT);
        CHECK(NEAR(m.meter, 35.0f, 0.001f), "table spot: +15");
        m.addEvent(GHOUL_GLASS_BUMP);
        m.addEvent(GHOUL_BLOOD_DRAWN);
        CHECK(NEAR(m.meter, 55.0f, 0.001f), "glass bump + blood: +10 each");
        m.feedStep(false, 1.0f);
        CHECK(NEAR(m.meter, 55.0f, 0.001f), "feeding without hazard contact fills nothing");
        m.feedStep(true, 1.0f);
        CHECK(NEAR(m.meter, 67.0f, 0.001f), "feeding into a hazard: +12/s");
        for (int i = 0; i < 7; ++i) m.addEvent(GHOUL_TABLE_SPOT);
        CHECK(NEAR(m.meter, 100.0f, 0.001f) && m.ready(), "meter caps at 100 and reads ready");
    }

    // ── spending the meter ──
    {
        GhoulMeter m{};
        CHECK(!m.useGhoulSpot(), "meter not full: no ghoul spot");
        for (int i = 0; i < 13; ++i) m.addEvent(GHOUL_WEAPON_HIT);  // 13*8 = 104 -> 100
        CHECK(m.ready(), "13 weapon hits fill the meter");
        CHECK(m.useGhoulSpot() && NEAR(m.meter, 0.0f, 0.001f), "using the spot drains the meter");
        CHECK(!m.ready(), "meter empty again after use");
    }

    // ── finisher buckets: 3 normal + 3 ghoul ──
    {
        CHECK(FINISHER_SLOTS == 3, "three slots per bucket (UVPW Apr 2021)");
        FinisherBuckets b{};
        CHECK(b.normal[0] && b.normal[2] && b.ghoul[0] && b.ghoul[2], "all six slots start ready");
    }

    // ── pose gate: the victim must be controlled ──
    {
        CHECK(ghoulPoseGate(VICTIM_DOWNED) && ghoulPoseGate(VICTIM_HELD) && ghoulPoseGate(VICTIM_STUNNED),
              "downed / held / stunned victims can take a ghoul finisher");
        CHECK(!ghoulPoseGate(VICTIM_STANDING) && !ghoulPoseGate(VICTIM_ROPES),
              "standing / on-the-ropes victims cannot");
        GhoulMeter full{};
        for (int i = 0; i < 7; ++i) full.addEvent(GHOUL_TABLE_SPOT);
        CHECK(canGhoulFinish(full, VICTIM_DOWNED), "full meter + downed victim: go");
        CHECK(!canGhoulFinish(full, VICTIM_STANDING), "full meter + standing victim: no");
        GhoulMeter empty{};
        CHECK(!canGhoulFinish(empty, VICTIM_DOWNED), "empty meter + downed victim: no");
    }

    // ── the ghoul spot: heavy, never a match-ender ──
    {
        CHECK(NEAR(ghoulSpotDamage(10000.0f), 900.0f, 0.001f), "full-health victim: 900 damage");
        CHECK(NEAR(ghoulSpotDamage(1400.0f), 900.0f, 0.001f), "1400 HP victim: full 900 (leaves 500)");
        CHECK(NEAR(ghoulSpotDamage(1300.0f), 800.0f, 0.001f), "1300 HP victim: capped to leave 5%% (500)");
        CHECK(NEAR(ghoulSpotDamage(500.0f), 0.0f, 0.001f), "victim already at the 5%% floor: no damage");
        CHECK(NEAR(ghoulSpotDamage(400.0f), 0.0f, 0.001f), "victim below the floor: no damage");
        CHECK(NEAR(GHOUL_MIN_HP_FRAC, 0.05f, 0.001f), "the ghoul spot never leaves a victim below 5%% HP");
    }

    // ── stat effects: apply, stack, self-clean ──
    {
        EffectSet s{};
        CHECK(applyEffect(s, EFFECT_NEEDLES), "needles apply");
        CHECK(s.has(EFFECT_NEEDLES) && (s.tags() & TAG_BLEEDING), "needles tag the victim BLEEDING");
        CHECK(NEAR(tickEffects(s, 1.0f), 15.0f, 0.001f), "needles bleed 15/s");
        CHECK(applyEffect(s, EFFECT_TAIPEI), "Taipei gloves apply alongside");
        CHECK(applyEffect(s, EFFECT_BAREFOOT, true), "barefoot applies as a permanent match rule");
        CHECK(s.count == 3, "three different effects stack concurrently");
        CHECK((s.tags() & TAG_GLASS) && (s.tags() & TAG_BAREFOOT), "tags combine across effects");
        // refresh: re-applying the same kind refreshes its duration instead of doubling
        tickEffects(s, 4.0f);  // needles now have 4 s left
        applyEffect(s, EFFECT_NEEDLES);
        tickEffects(s, 5.0f);  // without the refresh the needles would be gone
        CHECK(s.has(EFFECT_NEEDLES), "re-applying refreshes the duration");
        tickEffects(s, 3.0f);  // needles expire at 8 s from the refresh
        CHECK(!s.has(EFFECT_NEEDLES), "needles self-clean on expiry (hitbox back to normal)");
        CHECK(s.has(EFFECT_BAREFOOT), "permanent match-rule effects never expire");
        tickEffects(s, 100.0f);
        CHECK(s.has(EFFECT_BAREFOOT) && !s.has(EFFECT_TAIPEI), "after 100 s only the permanent effect remains");
    }

    // ── gameplay payloads: the UVPW multipliers ──
    {
        EffectSet victim{}, attacker{};
        applyEffect(victim, EFFECT_NEEDLES);
        CHECK(NEAR(victimDamageMult(victim, HITBOX_HEAD), 2.5f, 0.001f), "needles: head takes 2.5x (UVPW 2-3x)");
        CHECK(NEAR(victimDamageMult(victim, HITBOX_BODY), 1.0f, 0.001f), "needles: body takes normal damage");
        applyEffect(victim, EFFECT_BAREFOOT, true);
        CHECK(NEAR(victimDamageMult(victim, HITBOX_FOOT), 1.5f, 0.001f), "barefoot: feet take 1.5x");
        applyEffect(attacker, EFFECT_TAIPEI);
        CHECK(NEAR(attackerDamageMult(attacker, PART_FIST), 2.0f, 0.001f), "Taipei gloves: fists deal 2x (UVPW)");
        CHECK(NEAR(attackerDamageMult(attacker, PART_FOOT), 1.0f, 0.001f), "Taipei gloves: feet deal normal damage");
        applyEffect(attacker, EFFECT_BAREFOOT, true);
        CHECK(NEAR(attackerDamageMult(attacker, PART_FOOT), 0.75f, 0.001f), "barefoot: kicks deal 0.75x");
        applyEffect(attacker, EFFECT_FLAMING_ELBOW);
        CHECK((attackerAddedTags(attacker, PART_ELBOW) & TAG_BURNING) != 0, "flaming elbow adds fire to elbows");
        CHECK((attackerAddedTags(attacker, PART_FIST) & TAG_GLASS) != 0, "Taipei gloves add glass to fists");
        CHECK(attackerAddedTags(attacker, PART_KNEE) == TAG_NONE, "knees gain no damage type");
        CHECK(NEAR(effectDefaultDuration(EFFECT_FLAMING_ELBOW), 2.5f, 0.001f), "flaming elbow: ~2.5 s (UVPW)");
        CHECK(NEAR(barefootGroundDamage(attacker, 10.0f), 10.0f, 0.001f),
              "barefoot wrestler walking on glass takes the ground damage");
        EffectSet shod{};
        CHECK(NEAR(barefootGroundDamage(shod, 10.0f), 0.0f, 0.001f), "shod wrestler takes none");
        EffectSet gash{};
        applyEffect(gash, EFFECT_DEEP_GASH);
        CHECK(NEAR(tickEffects(gash, 1.0f), 25.0f, 0.001f), "deep gash spurts 25/s");
    }

    if (fails == 0) std::printf("uvpw_ghoul: all checks passed\n");
    return fails == 0 ? 0 : 1;
}
