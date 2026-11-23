#include "bannon_contraption.h"
#include "bannon_impalement.h"
#include "bannon_surface.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

// UVPW wire-up hazard pins (2026-11-19): Gorlando/Tom and Jerry contraptions,
// Neckbreaker impalement, and surface-aware damage + persistent debris. The UVPW and
// Neckbreaker sources document the shape of each system; the numbers are BANNON's
// tuning, pinned here so a retune fails LOUDLY instead of silently changing how a
// trap, a spiked board, or a glass-strewn bump feels in-game.
//
//   - Contraptions: turnbuckle-triggered Rube-Goldberg chains (UVPW Apr 2021) — the
//     Four Loko is door + light tubes + glass plane, 81 damage at 100 kg when the
//     whole chain lands; a victim who rolls clear eats only what fired.
//   - Impalement: spiked objects lodge in the back (Neckbreaker, Apr 2025) — attach
//     needs spikes + back hit + 150 N; lodged spikes bleed until pulled out, and
//     pulling them out tears (burst damage on removal).
//   - Surface-aware damage: the damage system reads the surface material (UVPW Apr
//     2021) — exposed wood and concrete bust a wrestler open where the mat would not.
//   - Persistent debris: debris never despawns (UVPW Jan 2020) — "you leave a trail
//     of what you've done"; bumps onto glass react differently, and dragging someone
//     through glass cuts per metre.

#define CHECK(c, ...) do { if (!(c)) { ++fails; std::printf("FAIL %d: ", __LINE__); std::printf(__VA_ARGS__); std::printf("\n"); } } while (0)
#define NEAR(a, b, eps) (std::fabs((a) - (b)) <= (eps))

int main() {
    int fails = 0;

    // ── contraption trigger ──
    {
        CHECK(contraptionTriggered(2.0f, true), "2.0 m/s into a rigged turnbuckle trips the trap");
        CHECK(!contraptionTriggered(1.9f, true), "a tap does not trip the trap");
        CHECK(!contraptionTriggered(3.0f, false), "an unarmed trap never trips");
    }

    // ── the Four Loko: door + light tubes + glass plane ──
    {
        ContraptionDef four = fourLokoContraption();
        CHECK(four.stageCount == 3, "the Four Loko has three stages");
        CHECK(NEAR(contraptionStageDamage(four.stages[0], 100.0f), 18.0f, 0.001f), "door: 12*1.5 = 18");
        CHECK(NEAR(contraptionStageDamage(four.stages[1], 100.0f), 27.0f, 0.001f), "tubes: 18*1.5 = 27");
        CHECK(NEAR(contraptionStageDamage(four.stages[2], 100.0f), 36.0f, 0.001f), "glass: 24*1.5 = 36");
        CHECK(NEAR(four.stages[1].bleedRisk, 0.45f, 0.001f), "tubes bleed (0.45)");
        CHECK(NEAR(four.stages[2].bleedRisk, 0.60f, 0.001f), "glass bleeds (0.60)");
        ContraptionRun run{};
        run.start();
        ContraptionStageResult s0 = contraptionStep(run, four, 100.0f, true, 0.1f);
        CHECK(s0.fired && s0.kind == STAGE_DOOR && NEAR(s0.damage, 18.0f, 0.001f),
              "first stage fires immediately on trigger");
        ContraptionStageResult wait = contraptionStep(run, four, 100.0f, true, 0.1f);
        CHECK(!wait.fired, "stage 2 waits its 0.25 s delay");
        ContraptionStageResult s1 = contraptionStep(run, four, 100.0f, true, 0.2f);
        CHECK(s1.fired && s1.kind == STAGE_LIGHT_TUBES && NEAR(s1.damage, 27.0f, 0.001f),
              "tubes fire after the delay");
        ContraptionStageResult s2 = contraptionStep(run, four, 100.0f, true, 0.25f);
        CHECK(s2.fired && s2.kind == STAGE_GLASS_PLANE && NEAR(s2.damage, 36.0f, 0.001f),
              "glass fires last");
        CHECK(!run.running && run.stagesFired == 3 && NEAR(run.totalDamage, 81.0f, 0.001f),
              "full chain: 81 damage at 100 kg, run ends");
        // a victim who rolls clear eats only what fired
        ContraptionRun cut{};
        cut.start();
        contraptionStep(cut, four, 100.0f, true, 0.1f);  // door lands
        ContraptionStageResult miss = contraptionStep(cut, four, 100.0f, false, 0.5f);
        CHECK(!miss.fired && !cut.running && cut.stagesFired == 1 && NEAR(cut.totalDamage, 18.0f, 0.001f),
              "victim clears the zone: the rest of the chain fizzles (18, not 81)");
    }

    // ── impalement: attach, bleed, removal ──
    {
        CHECK(tryImpalement(150.0f, true, true), "spiked + back + 150 N: lodged");
        CHECK(!tryImpalement(149.0f, true, true), "under 150 N: not driven in");
        CHECK(!tryImpalement(300.0f, false, true), "front hit: spikes never lodge");
        CHECK(!tryImpalement(300.0f, true, false), "not spiked: nothing to lodge");
        Impalement imp{};
        CHECK(NEAR(impalementTick(imp, 1.0f), 0.0f, 0.001f), "nothing lodged: no bleed");
        lodgeImpalement(imp, IMPALED_SPIKE_PLANK);
        CHECK(imp.lodged && NEAR(imp.dotPerSec, 40.0f, 0.001f), "Spike plank bleeds 40/s");
        CHECK(NEAR(impalementTick(imp, 1.0f), 40.0f, 0.001f), "one second lodged: 40 damage");
        CHECK(NEAR(impalementTick(imp, 0.5f), 20.0f, 0.001f), "the bleed does not taper");
        CHECK(NEAR(imp.timeLodged, 1.5f, 0.001f), "time lodged accumulates");
        Impalement fresh{};
        lodgeImpalement(fresh, IMPALED_SPIKE_PLANK);
        CHECK(!impalementRemovalStep(fresh, 1.0f, 1.0f, 0.5f), "fresh + full mash: not free at 0.5 s");
        CHECK(impalementRemovalStep(fresh, 1.0f, 1.0f, 0.5f) && !fresh.lodged,
              "fresh + full mash: free at ~0.84 s (rate 1.2/s)");
        CHECK(NEAR(removalBurstDamage(IMPALED_SPIKE_PLANK), 120.0f, 0.001f), "yanking the plank out: 120");
        CHECK(NEAR(removalBurstDamage(IMPALED_GLASS_SHARD), 150.0f, 0.001f), "glass tears worst: 150");
        CHECK(NEAR(removalBurstDamage(IMPALED_BARBED_BOARD), 100.0f, 0.001f), "barbed board: 100");
        CHECK(NEAR(removalBleedRisk(IMPALED_SPIKE_PLANK), 0.80f, 0.001f), "removal opens a bad cut (0.80)");
        Impalement gassed{}, fit{};
        lodgeImpalement(gassed, IMPALED_SPIKE_PLANK);
        lodgeImpalement(fit, IMPALED_SPIKE_PLANK);
        impalementRemovalStep(gassed, 1.0f, 0.0f, 0.5f);
        impalementRemovalStep(fit, 1.0f, 1.0f, 0.5f);
        CHECK(gassed.removalProgress < fit.removalProgress, "a gassed wrestler pulls slower");
        Impalement shard{};
        lodgeImpalement(shard, IMPALED_GLASS_SHARD);
        CHECK(NEAR(shard.dotPerSec, 25.0f, 0.001f), "glass shard bleeds slower (25/s)");
    }

    // ── surface-aware damage: the material decides the damage ──
    {
        // raw bump at 3 m/s / 100 kg = 3 * 1.5 * 2 = 9
        SurfaceImpact mat = surfaceImpact(3.0f, 100.0f, SURFACE_MAT);
        CHECK(NEAR(mat.damage, 9.0f, 0.001f) && NEAR(mat.bleedRisk, 0.0f, 0.001f) && !mat.bustsOpen,
              "mat: 9 damage, no bleed, no bust");
        SurfaceImpact wood = surfaceImpact(3.0f, 100.0f, SURFACE_EXPOSED_WOOD);
        CHECK(NEAR(wood.damage, 14.4f, 0.001f) && NEAR(wood.bleedRisk, 0.45f, 0.001f) && wood.bustsOpen,
              "exposed wood: 14.4 damage, busts open (the DDT-on-wood case)");
        SurfaceImpact concrete = surfaceImpact(3.0f, 100.0f, SURFACE_CONCRETE);
        CHECK(NEAR(concrete.damage, 18.0f, 0.001f) && concrete.bustsOpen, "concrete: 18 damage, busts open");
        SurfaceImpact glass = surfaceImpact(3.0f, 100.0f, SURFACE_GLASS_SHARDS);
        CHECK(NEAR(glass.damage, 11.7f, 0.001f) && NEAR(glass.bleedRisk, 0.70f, 0.001f) && glass.bustsOpen,
              "glass shards: 11.7 damage, worst bleed (0.70)");
        SurfaceImpact steel = surfaceImpact(3.0f, 100.0f, SURFACE_STEEL);
        CHECK(NEAR(steel.damage, 16.2f, 0.001f) && !steel.bustsOpen, "steel: hard, barely cuts");
        SurfaceImpact roll = surfaceImpact(1.0f, 100.0f, SURFACE_EXPOSED_WOOD);
        CHECK(!roll.bustsOpen, "a gentle roll onto wood does not bust open (needs 2 m/s)");
    }

    // ── persistent debris: never despawns, merges when full ──
    {
        DebrisField f{};
        addDebris(f, DEBRIS_GLASS, 0.0f, 0.0f, 0.5f);
        addDebris(f, DEBRIS_GLASS, 0.5f, 0.0f, 0.3f);  // within 1 m: merges
        CHECK(f.count == 1, "nearby same-kind debris merges into one pile");
        CHECK(NEAR(debrisDensityAt(f, DEBRIS_GLASS, 0.0f, 0.0f, 1.0f), 0.8f, 0.001f),
              "merged pile density 0.5 + 0.3 = 0.8");
        addDebris(f, DEBRIS_WOOD, 5.0f, 5.0f, 0.6f);
        CHECK(f.count == 2, "different kind / far away: a new pile");
        CHECK(NEAR(debrisDensityAt(f, DEBRIS_GLASS, 5.0f, 5.0f, 1.0f), 0.0f, 0.001f),
              "no glass at the wood pile");
        // the field never cleans itself: piles stay put (no expiry, no despawn)
        CHECK(f.count == 2, "debris persists — nothing removes it");
        // fill the field: 32 piles max, then new debris merges instead of vanishing
        DebrisField full{};
        for (int i = 0; i < MAX_DEBRIS_PILES; ++i)
            addDebris(full, DEBRIS_GLASS, (float)i * 10.0f, 0.0f, 0.1f);
        CHECK(full.count == MAX_DEBRIS_PILES, "field fills to 32 piles");
        addDebris(full, DEBRIS_GLASS, 1000.0f, 0.0f, 0.5f);
        CHECK(full.count == MAX_DEBRIS_PILES, "full field: no new pile, debris merges instead");
        float total = 0.0f;
        for (int i = 0; i < full.count; ++i) total += full.piles[i].density;
        CHECK(NEAR(total, 32.0f * 0.1f + 0.5f, 0.001f), "merged debris is not lost (3.7 total)");
    }

    // ── bumps onto debris react differently; drag-through-glass cuts per metre ──
    {
        DebrisField f{};
        CHECK(bumpReactionOnDebris(f, 0.0f, 0.0f, 1.0f) == BUMP_CLEAN, "clean ground: clean bump");
        addDebris(f, DEBRIS_GLASS, 0.0f, 0.0f, 0.8f);
        CHECK(bumpReactionOnDebris(f, 0.0f, 0.0f, 1.0f) == BUMP_GLASS, "glass under the landing: glass reaction");
        CHECK(bumpReactionOnDebris(f, 10.0f, 10.0f, 1.0f) == BUMP_CLEAN, "away from the glass: clean bump");
        CHECK(NEAR(debrisCutDamage(DEBRIS_GLASS, 0.8f, 3.0f), 14.4f, 0.001f),
              "glass cut: 0.8 density * 3 m/s * 6 = 14.4");
        CHECK(NEAR(debrisCutDamage(DEBRIS_WOOD, 1.0f, 2.0f), 5.0f, 0.001f),
              "wood splinters cut least: 1.0 * 2 * 2.5 = 5");
        CHECK(NEAR(debrisCutDamage(DEBRIS_GLASS, 0.0f, 3.0f), 0.0f, 0.001f), "no debris: no cut");
        CHECK(NEAR(dragThroughGlass(3.0f, 0.8f), 19.2f, 0.001f), "drag 3 m through 0.8 glass: 19.2");
        CHECK(NEAR(dragThroughGlass(0.0f, 1.0f), 0.0f, 0.001f), "no drag: no damage");
        CHECK(NEAR(dragThroughGlass(2.0f, 0.0f), 0.0f, 0.001f), "no glass: no damage");
    }

    if (fails == 0) std::printf("uvpw_hazards: all checks passed\n");
    return fails == 0 ? 0 : 1;
}
