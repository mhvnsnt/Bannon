#include "bannon_reversal.h"
#include "bannon_downstate.h"
#include "bannon_aimassist.h"
#include "bannon_stall.h"
#include <cstdio>
#include <cmath>

using namespace bannon;

// UVPW wire-up core pins (2026-11-19): the reversal meter, down states, helping-hand
// aim assist, and stalling grapples + catch counters. The UVPW sources document the
// shape of each system; the numbers are BANNON's tuning, pinned here so a retune
// fails LOUDLY instead of silently changing how a reversal, a knockdown, a dive, or
// a stalled grapple feels in-game.
//
//   - Reversal meter: EXACTLY five segments (UVPW Sep 2021 source value). Each
//     successful reversal uses one whole slot; slots refill over time and performing
//     moves speeds the refill. Late-window counters pay more XP (Gears-style).
//   - Down states: a knocked-down wrestler stays down based on stamina + health
//     (UVPW Dec 2025) — fresh pops up in 1.5 s, gassed + hurt stays down ~9.5 s.
//   - Helping hand: falls auto-correct onto the intended spot (UVPW May 2021) —
//     only inside the window, only up to the correction speed cap, never a snap.
//   - Stalling grapples: hold a heavy grapple for more options (UVPW May 2021) —
//     redirect at 0.5 s, carry at 1.5 s, place at 2.5 s; the grip gives out at 3 s.
//   - Catch counters: catch an airborne opponent in a 0.35 s window (UVPW May 2021)
//     — through a table it hits 1.8x.

#define CHECK(c, ...) do { if (!(c)) { ++fails; std::printf("FAIL %d: ", __LINE__); std::printf(__VA_ARGS__); std::printf("\n"); } } while (0)
#define NEAR(a, b, eps) (std::fabs((a) - (b)) <= (eps))

int main() {
    int fails = 0;

    // ── reversal meter: exactly five segments ──
    {
        CHECK(REVERSAL_SEGMENTS == 5, "the meter has exactly five segments (UVPW Sep 2021)");
        ReversalMeter m{};
        CHECK(m.wholeSlots() == 5 && m.canReverse(), "full meter: 5 whole slots");
        for (int i = 0; i < 5; ++i) CHECK(m.useReversal(), "reversal %d spends a slot", i + 1);
        CHECK(m.wholeSlots() == 0 && !m.canReverse(), "5 reversals empty the meter");
        CHECK(!m.useReversal(), "no slot, no reversal");
        m.tick(3.0f);  // half a slot in 3 s — not usable yet
        CHECK(m.wholeSlots() == 0 && !m.canReverse(), "a half-filled slot is not a reversal");
        m.tick(3.0f);  // one full slot after 6 s
        CHECK(m.wholeSlots() == 1 && m.canReverse(), "one slot refills in 6 s");
        ReversalMeter n{};
        for (int i = 0; i < 5; ++i) n.useReversal();
        n.onMovePerformed(); n.onMovePerformed(); n.onMovePerformed(); n.onMovePerformed();
        CHECK(n.wholeSlots() == 1, "4 performed moves refill one slot (moves speed the refill)");
        ReversalMeter p{};
        p.useReversal(); p.tick(3.0f);  // 4.0 + 0.5 = 4.5
        CHECK(p.wholeSlots() == 4, "whole slots are the floor (4.5 -> 4 usable)");
        ReversalMeter q{};
        q.tick(60.0f);
        CHECK(NEAR(q.slots, 5.0f, 0.001f), "refill caps at 5 slots");
    }

    // ── counter windows are contextual; timing bonus pays late ──
    {
        CHECK(NEAR(reversalWindowFor(REV_INCOMING_CORNER), 0.35f, 0.001f), "corner: brief window");
        CHECK(reversalWindowFor(REV_INCOMING_WHIP) > reversalWindowFor(REV_INCOMING_CORNER),
              "whip window is wider than the corner window");
        CHECK(reversalInWindow(0.35f, 0.35f), "a counter AT the last frame still counts");
        CHECK(!reversalInWindow(0.36f, 0.35f), "past the window, no counter");
        CHECK(NEAR(reversalTimingBonus(0.0f, 0.6f), 1.0f, 0.001f), "instant counter: 1.0x XP");
        CHECK(NEAR(reversalTimingBonus(0.3f, 0.6f), 1.5f, 0.001f), "mid-window counter: 1.5x XP");
        CHECK(NEAR(reversalTimingBonus(0.6f, 0.6f), 2.0f, 0.001f), "last-frame counter: 2.0x XP");
    }

    // ── down states: stamina + health drive the duration ──
    {
        CHECK(NEAR(downDurationSec(1.0f, 1.0f, 0.0f), 1.5f, 0.001f), "fresh + healthy + light: 1.5 s");
        CHECK(NEAR(downDurationSec(0.0f, 0.0f, 1.0f), 9.5f, 0.001f), "gassed + hurt + heavy: 9.5 s");
        CHECK(NEAR(downDurationSec(0.5f, 0.5f, 0.5f), 5.5f, 0.001f), "half stamina/health, mid hit: 5.5 s");
        CHECK(NEAR(downDurationSec(-1.0f, -1.0f, 2.0f), 9.5f, 0.001f), "inputs clamp to 0..1");
        DownState s{};
        s.knockDown(1.0f, 1.0f, 0.0f);
        CHECK(s.down && NEAR(s.timeLeft, 1.5f, 0.001f), "knockdown starts a 1.5 s down state");
        CHECK(!downedStep(s, 0.0f, 1.0f), "idle: still down after 1 s of 1.5 s");
        CHECK(downedStep(s, 0.0f, 0.5f) && !s.down, "idle: up after the full 1.5 s");
        DownState t{};
        t.knockDown(1.0f, 1.0f, 0.0f);
        CHECK(downedStep(t, 1.0f, 0.75f) && !t.down, "full mash recovers twice as fast (0.75 s)");
        CHECK(NEAR(DOWNED_REGEN_MULT, 1.5f, 0.001f), "stamina regens 1.5x while down");
    }

    // ── helping hand: correction only inside the window, never a snap ──
    {
        CHECK(aimAssistActive(1.5f, 2.0f, true), "airborne, in range, fall left: assist on");
        CHECK(!aimAssistActive(1.5f, 2.0f, false), "grounded: no assist");
        CHECK(!aimAssistActive(2.5f, 2.0f, true), "outside the 2 m window: no assist");
        CHECK(!aimAssistActive(1.5f, 0.4f, true), "under 0.5 m of fall left: too late to correct");
        CHECK(aimAssistActive(2.0f, 0.5f, true), "exactly on the window boundary: assist on");
        Vec3 spot(0.0f, 0.0f, 0.0f);
        Vec3 p1 = aimCorrectionStep(Vec3(1.0f, 5.0f, 0.0f), spot, 1.0f);
        CHECK(NEAR(p1.x, 0.4f, 0.001f) && NEAR(p1.y, 5.0f, 0.001f),
              "1 m off, 1 s of fall: closes 60%% of the error (x 1.0 -> 0.4), y untouched");
        Vec3 p2 = aimCorrectionStep(Vec3(10.0f, 5.0f, 0.0f), spot, 1.0f);
        CHECK(NEAR(p2.x, 8.0f, 0.001f), "correction speed caps at 2 m/s (10 m off moves 2 m, not 6)");
        Vec3 p3 = aimCorrectionStep(Vec3(0.1f, 5.0f, 0.0f), spot, 10.0f);
        CHECK(NEAR(p3.x, 0.0f, 0.001f), "never overshoots the centre");
        Vec3 p4 = aimCorrectionStep(Vec3(0.0f, 5.0f, 0.0f), spot, 1.0f);
        CHECK(NEAR(p4.x, 0.0f, 0.001f) && NEAR(p4.z, 0.0f, 0.001f), "dead on the spot: no correction");
        CHECK(NEAR(aimLateralDist(Vec3(3.0f, 5.0f, 4.0f), spot), 5.0f, 0.001f),
              "lateral distance ignores height (3-4-5)");
    }

    // ── stalling grapples: hold for options, grip gives out ──
    {
        CHECK(stallOptionsUnlocked(0.0f) == STALL_OPT_NONE, "no hold, no options");
        CHECK(stallOptionsUnlocked(0.5f) == STALL_OPT_REDIRECT, "0.5 s: redirect");
        int carry = stallOptionsUnlocked(1.5f);
        CHECK((carry & STALL_OPT_CARRY) && (carry & STALL_OPT_REDIRECT), "1.5 s: carry + redirect");
        int place = stallOptionsUnlocked(2.5f);
        CHECK((place & STALL_OPT_PLACE) && (place & STALL_OPT_CARRY) && (place & STALL_OPT_REDIRECT),
              "2.5 s: place + carry + redirect");
        StallHold h{};
        h.start();
        CHECK(stallStep(h, 1.0f, 0.0f, 1.0f) == STALL_HOLDING, "no mash: still holding at 1 s");
        CHECK(stallStep(h, 1.0f, 0.0f, 1.0f) == STALL_HOLDING, "still holding at 2 s");
        CHECK(stallStep(h, 1.0f, 0.0f, 1.0f) == STALL_COLLAPSED, "grip gives out at the 3 s max hold");
        StallHold g{};
        g.start();
        CHECK(stallStep(g, 0.0f, 1.0f, 0.5f) == STALL_BROKEN,
              "gassed holder + full mash: broken in 0.5 s");
        StallHold f{};
        f.start();
        CHECK(stallStep(f, 1.0f, 1.0f, 0.5f) == STALL_HOLDING, "fresh holder: still holding at 0.5 s");
        stallStep(f, 1.0f, 1.0f, 0.5f);
        CHECK(stallStep(f, 1.0f, 1.0f, 0.25f) == STALL_BROKEN, "fresh holder + full mash: broken at 1.25 s");
        StallHold r{};
        r.start();
        stallStep(r, 1.0f, 0.0f, 1.0f);
        CHECK(stallRelease(r) == STALL_RELEASED && !r.active, "holder executes: released");
        CHECK(NEAR(STALL_DRAIN_PER_SEC, 20.0f, 0.001f), "holding drains 20 stamina/s");
    }

    // ── catch counters: brief window, table multiplies ──
    {
        CHECK(tryCatch(true, true, 0.2f), "facing + airborne + in window: caught");
        CHECK(tryCatch(true, true, 0.35f), "catch AT the window edge still counts");
        CHECK(!tryCatch(true, true, 0.4f), "past the 0.35 s window: no catch");
        CHECK(!tryCatch(false, true, 0.2f), "not facing: no catch");
        CHECK(!tryCatch(true, false, 0.2f), "grounded opponent: no catch");
        CHECK(NEAR(catchDamage(3.0f, 100.0f, false), 9.0f, 0.001f), "catch slam: 3*1.5*2 = 9");
        CHECK(NEAR(catchDamage(3.0f, 100.0f, true), 16.2f, 0.001f), "catch through a table: 1.8x (16.2)");
        CHECK(NEAR(CATCH_TABLE_MULT, 1.8f, 0.001f), "table multiplier is 1.8x");
    }

    if (fails == 0) std::printf("uvpw_core: all checks passed\n");
    return fails == 0 ? 0 : 1;
}
