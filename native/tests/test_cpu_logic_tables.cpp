// Tests for bannon_cpu_logic_tables.h — the default archetype CPU Logic tables.
// Proves: every archetype has all 34 rows, every row sums to 100, every option
// index is in range, the resolver maps options to real Bannon decisions, the
// tier fallback matches Fire Pro's runtime, and cpuDecideMove NEVER returns
// None for a populated profile (the audit's core gap: DecideMove() returning
// None for everything because every row was empty).
#include "bannon_cpu_logic_tables.h"
#include <cstdio>
#include <cstring>

using namespace bannon;

static int g_fail = 0;
#define CHECK(cond, msg) do { \
    if (cond) { printf("[ok] %s\n", msg); } \
    else { printf("[FAIL] %s\n", msg); g_fail++; } } while (0)

// Expected (situation, tierKey) rows per archetype: 34 rows.
static const struct { int sit; int tier; } kExpectedRows[] = {
    {CPU_FAR, DMG_SML}, {CPU_FAR, DMG_LRG},
    {CPU_GRAPPLE, DMG_SML}, {CPU_GRAPPLE, DMG_MED}, {CPU_GRAPPLE, DMG_LRG},
    {CPU_BACK_GRAPPLE, DMG_SML}, {CPU_BACK_GRAPPLE, DMG_LRG},
    {CPU_HAMMER_THROUGH, DMG_SML}, {CPU_HAMMER_THROUGH, DMG_LRG},
    {CPU_LEAN_ON_CORNER, DMG_SML}, {CPU_LEAN_ON_CORNER, DMG_LRG},
    {CPU_DOWN_NEAR_CORNER, DMG_SML}, {CPU_DOWN_NEAR_CORNER, DMG_FATAL},
    {CPU_DOWN_CENTER, DMG_SML}, {CPU_DOWN_CENTER, DMG_LRG},
    {CPU_DOWN, DMG_SML}, {CPU_DOWN, DMG_LRG}, {CPU_DOWN, DMG_FATAL},
    {CPU_STUN_NEAR_CORNER, DMG_SML}, {CPU_STUN_NEAR_CORNER, DMG_FATAL},
    {CPU_STUN_CENTER, DMG_SML}, {CPU_STUN_CENTER, DMG_LRG},
    {CPU_STUN, DMG_SML}, {CPU_STUN, DMG_LRG}, {CPU_STUN, DMG_FATAL},
    {CPU_GUARD_POSITION, DMG_SML}, {CPU_GUARD_POSITION, DMG_LRG},
    {CPU_FACE_LOCK, DMG_SML}, {CPU_FACE_LOCK, DMG_LRG},
    {CPU_BACK_MOUNT, DMG_SML}, {CPU_BACK_MOUNT, DMG_LRG},
    {CPU_BACK_REVERSAL, DMG_SML},
    {CPU_OPPONENT_OUT, DMG_SML},
    {CPU_PERFORMANCE, DMG_SML},
};

int main() {
    CHECK(sizeof(kExpectedRows) / sizeof(kExpectedRows[0]) == 34, "expected-row table has 34 rows");
    CHECK(CPU_ARCHETYPE_COUNT == 8, "8 archetypes");

    for (int a = 0; a < CPU_ARCHETYPE_COUNT; a++) {
        const CpuArchetypeProfile p = cpuArchetypeProfile(a);
        char msg[128];
        snprintf(msg, sizeof(msg), "%s: name matches enum", p.name);
        CHECK(std::strcmp(p.name, cpuArchetypeName(a)) == 0, msg);

        // Every expected row present exactly once, weights sum to 100,
        // option indices in range, weights non-negative.
        int totalWeight = 0;
        for (size_t r = 0; r < sizeof(kExpectedRows) / sizeof(kExpectedRows[0]); r++) {
            const CpuTableRow* found = nullptr;
            int hits = 0;
            for (int i = 0; i < CPU_ARCHETYPE_ROWS; i++) {
                if (p.rows[i].situation == kExpectedRows[r].sit && p.rows[i].tier == kExpectedRows[r].tier) {
                    found = &p.rows[i];
                    hits++;
                }
            }
            snprintf(msg, sizeof(msg), "%s: row %d/%d present once", p.name, kExpectedRows[r].sit, kExpectedRows[r].tier);
            CHECK(hits == 1, msg);
            if (!found) continue;
            int sum = 0;
            const int optCount = cpuSituationOptionCount(found->situation);
            snprintf(msg, sizeof(msg), "%s: row %d/%d has all %d options", p.name, found->situation, found->tier, optCount);
            CHECK(found->row.count == optCount, msg);
            for (int i = 0; i < found->row.count; i++) {
                CHECK(found->row.moveId[i] >= 1 && found->row.moveId[i] <= optCount, "option index in range");
                CHECK(found->row.weight[i] >= 0 && found->row.weight[i] <= 100, "weight in 0..100");
                sum += found->row.weight[i];
            }
            snprintf(msg, sizeof(msg), "%s: row %d/%d sums to 100 (got %d)", p.name, found->situation, found->tier, sum);
            CHECK(sum == 100, msg);
            totalWeight += sum;
        }
        snprintf(msg, sizeof(msg), "%s: all 34 rows present", p.name);
        CHECK(totalWeight == 3400, msg);

        // Personality in range.
        CHECK(p.personality.ukemiLow >= 0 && p.personality.ukemiLow <= 100, "ukemiLow in range");
        CHECK(p.personality.flexibility >= 0 && p.personality.flexibility <= 100, "flexibility in range");
        CHECK(p.linkCount > 0 && p.linkCount <= CPU_ARCHETYPE_LINKS, "profile has priority links");
        for (int i = 0; i < p.linkCount; i++) {
            CHECK(p.links[i].triggerMoveId > 0 && p.links[i].followMoveId > 0, "link endpoints are real decisions");
        }

        // cpuDecideMove NEVER returns None: sweep every situation x every
        // opponent-HP tier x a roll grid, with no last move (chains off).
        bool anyNone = false;
        for (int sit = CPU_STANDING; sit <= CPU_PERFORMANCE; sit++) {
            for (float hp = 0.95f; hp > 0.0f; hp -= 0.1f) {
                for (float roll = 0.0f; roll < 1.0f; roll += 0.07f) {
                    const int d = cpuDecideMove(p, sit, hp, false, 0, false, roll);
                    if (d == CPU_DEC_NONE) anyNone = true;
                }
            }
        }
        snprintf(msg, sizeof(msg), "%s: cpuDecideMove never returns None (sweep)", p.name);
        CHECK(!anyNone, msg);
    }

    // ── Resolver spot checks ──
    CHECK(std::strcmp(cpuDecisionName(cpuResolveOption(CPU_GRAPPLE, 12)), "sig_1") == 0,
          "Grapple Atk_SP -> sig_1");
    CHECK(std::strcmp(cpuDecisionName(cpuResolveOption(CPU_GRAPPLE, 13)), "whip_normal") == 0,
          "Grapple HammerThrough -> whip_normal");
    CHECK(std::strcmp(cpuDecisionName(cpuResolveOption(CPU_DOWN, 0)), "leverage_pin_1") == 0,
          "Down Raise -> leverage_pin_1");
    CHECK(std::strcmp(cpuDecisionName(cpuResolveOption(CPU_FAR, 0)), "ACT_Grapple") == 0,
          "Far Grapple -> ACT_Grapple");
    CHECK(std::strcmp(cpuDecisionName(cpuResolveOption(CPU_OPPONENT_OUT, 7)), "fin_3") == 0,
          "OpponentOut FlyAtk_Sp -> fin_3");
    CHECK(std::strcmp(cpuDecisionName(cpuResolveOption(CPU_PERFORMANCE, 1)), "taunt_crowd") == 0,
          "Performance_1 -> taunt_crowd");
    CHECK(std::strcmp(cpuDecisionName(cpuResolveOption(CPU_DOWN_NEAR_CORNER, 4)), "fin_1") == 0,
          "DownNearCorner FlyAtk_Sp -> fin_1");
    CHECK(std::strcmp(cpuDecisionName(cpuResolveOption(CPU_STANDING, 3)), "stand_light_neutral") == 0,
          "Standing shares Far (Atk_L -> stand_light_neutral)");
    CHECK(cpuResolveOption(CPU_GRAPPLE, 99) == CPU_DEC_NONE, "out-of-range option -> None");
    CHECK(cpuResolveOption(999, 0) == CPU_DEC_NONE, "unknown situation -> None");
    CHECK(cpuDecisionIdByName("fin_1") != CPU_DEC_NONE && cpuDecisionIdByName("nope") == CPU_DEC_NONE,
          "decision id by name round-trip");

    // ── Tier fallback (mirrors the Fire Pro runtime) ──
    CHECK(cpuTableRowTier(CPU_FAR, DMG_MED) == DMG_SML, "2-row LMH: Middle reads the Low row");
    CHECK(cpuTableRowTier(CPU_FAR, DMG_LRG) == DMG_LRG, "2-row LMH: High reads the High row");
    CHECK(cpuTableRowTier(CPU_DOWN_NEAR_CORNER, DMG_LRG) == DMG_SML, "2-row LHF: High reads the Low row");
    CHECK(cpuTableRowTier(CPU_DOWN_NEAR_CORNER, DMG_FATAL) == DMG_FATAL, "2-row LHF: Fatal reads the Fatal row");
    CHECK(cpuTableRowTier(CPU_DOWN, DMG_MED) == DMG_LRG, "3-row LHF: Medium maps to High row");
    CHECK(cpuTableRowTier(CPU_DOWN, DMG_CRITICAL) == DMG_FATAL, "3-row LHF: Critical reads Fatal row");
    CHECK(cpuTableRowTier(CPU_GRAPPLE, DMG_CRITICAL) == DMG_LRG, "3-row LMH: Critical reads High row");
    CHECK(cpuTableRowTier(CPU_PERFORMANCE, DMG_FATAL) == DMG_SML, "untiered: always the single row");

    // ── Priority chain fires through cpuDecideMove ──
    {
        const CpuArchetypeProfile bal = cpuArchetypeProfile(CPU_ARCH_BALANCED);
        const int heavy = cpuDecisionIdByName("grapple_front_heavy");
        const int pin = cpuDecisionIdByName("leverage_pin_1");
        // Chain: grapple_front_heavy -> leverage_pin_1 at 60% (low) / 80% (high).
        // Roll 0.5 with a hit at full HP (Low tier) must follow the chain.
        const int d = cpuDecideMove(bal, CPU_DOWN, 0.95f, false, heavy, true, 0.5f);
        CHECK(d == pin, "Balanced chain: heavy grapple -> pin at roll 0.5");
        // Same, but the last move MISSED: the chain must not fire.
        const int d2 = cpuDecideMove(bal, CPU_DOWN, 0.95f, false, heavy, false, 0.5f);
        CHECK(d2 != pin || d2 == CPU_DEC_NONE, "chain does not fire when the last move missed");
    }

    // ── Archetype character: a HighFlyer dives more than a Powerhouse ──
    {
        const CpuArchetypeProfile fly = cpuArchetypeProfile(CPU_ARCH_HIGHFLYER);
        const CpuArchetypeProfile pow = cpuArchetypeProfile(CPU_ARCH_POWERHOUSE);
        int flyDives = 0, powDives = 0;
        for (int i = 0; i < CPU_ARCHETYPE_ROWS; i++) {
            if (fly.rows[i].situation == CPU_DOWN_NEAR_CORNER && fly.rows[i].tier == DMG_SML) {
                for (int j = 0; j < fly.rows[i].row.count; j++) {
                    const int dec = cpuResolveOption(CPU_DOWN_NEAR_CORNER, fly.rows[i].row.moveId[j] - 1);
                    const char* n = cpuDecisionName(dec);
                    if (std::strstr(n, "dive_") || std::strstr(n, "spring_")) flyDives += fly.rows[i].row.weight[j];
                }
            }
            if (pow.rows[i].situation == CPU_DOWN_NEAR_CORNER && pow.rows[i].tier == DMG_SML) {
                for (int j = 0; j < pow.rows[i].row.count; j++) {
                    const int dec = cpuResolveOption(CPU_DOWN_NEAR_CORNER, pow.rows[i].row.moveId[j] - 1);
                    const char* n = cpuDecisionName(dec);
                    if (std::strstr(n, "dive_") || std::strstr(n, "spring_")) powDives += pow.rows[i].row.weight[j];
                }
            }
        }
        CHECK(flyDives > powDives, "HighFlyer dives more than Powerhouse off the corner");
    }

    printf(g_fail == 0 ? "RESULT: ALL PASS\n" : "RESULT: %d FAILURES\n", g_fail);
    return g_fail == 0 ? 0 : 1;
}
