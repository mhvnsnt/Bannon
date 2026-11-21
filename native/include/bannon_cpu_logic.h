#pragma once
// BANNON native — CPU LOGIC layer (Fire Pro-style situation AI, Bannon's own code).
//
// The SHAPE of this system comes from Fire Pro Wrestling World (Spike Chunsoft,
// Steam app 564230): a CPU wrestler is driven by per-SITUATION percentage tables,
// split by how hurt the OPPONENT is, plus a set of PERSONALITY traits and
// PRIORITY CHAINS that sequence one move into the next. The situation list matches
// the decompile's AIOpt_* option classes banked in mhvnsnt/game-reverse-engineering
// (teardown/firepro/decompiled/Assembly-CSharp/AIOpt_*.cs — filenames only were
// readable in this pass; the Fire Pro files themselves are queued for a re-pull
// after a GitHub 429 — see docs/MDICKIE_UE_MAP.md). The behaviour rules below are
// re-implemented from the game's PUBLIC documentation: saintcross' "Bible of CPU
// Logic" (Steam guide 2838953982), the "Fire Pro Wrestling World : AI & Moveset
// Guide" (Steam guide 973746385) and the SCFL "GUIDE: CPU Logic in Fire Pro
// Wrestling Wold" (scflfirepro.com). No decompiled code is copied here.
//
// The core idea, in one paragraph: almost every AI choice keys off the OPPONENT's
// condition (small / medium / large damage, critical). Each situation (standing,
// front grapple, down near corner, dazed, outside...) holds a table of moves with
// percentage weights; the CPU rolls the table and does what comes up. Big moves
// are gated behind damage tiers (King's Road psychology: small moves build to big
// moves to a finish — an early big move gets countered). Personality traits bend
// the odds (a coward stalls, a showman saves dives for late, a heel grabs weapons).
// Priority chains let one move reliably set up the next (big move -> pin).
//
// This header is engine-agnostic pure math. The UE side wraps it in UBannonCpuLogic
// (unreal/Source/BannonCore), which UBannonAIBrain consults for its decisions.
// Randomness is injected (roll01 params) so every decision is deterministic and
// testable: the caller owns the RNG.
#include <cstdio>
#include <cstring>

namespace bannon {

// ── SITUATIONS ──────────────────────────────────────────────────────────────────────
// One table per situation. Names follow the decompile's AIOpt_* option classes
// (BackGrapple, BackMount, BackReversal, Down, DownCenter, DownNearCorner,
// FaceLock, Far, Grapple, GuardPosition, HammerThrough, LeanOnCorner,
// OpponentOutOfRing, Performance, Stun, StunCenter, StunNearCorner) plus Standing
// (the "Stand Back / stall" ready position, the default state).
enum CpuSituation {
    CPU_STANDING = 0,      // neutral, both on their feet, at range
    CPU_FAR,               // opponent far away (running / approach decisions)
    CPU_GRAPPLE,           // front grapple lockup won
    CPU_BACK_GRAPPLE,      // back grapple lockup won
    CPU_HAMMER_THROUGH,    // irish whip / hammer throw (running + counters)
    CPU_DOWN,              // opponent down, general
    CPU_DOWN_CENTER,       // opponent down near the middle (corner-to-center!)
    CPU_DOWN_NEAR_CORNER,  // opponent down near a corner (dives live here)
    CPU_STUN,              // opponent standing dazed
    CPU_STUN_CENTER,       // opponent dazed near the middle (running strikes)
    CPU_STUN_NEAR_CORNER,  // opponent dazed near a corner (top-rope strikes)
    CPU_LEAN_ON_CORNER,    // opponent leaning in a corner
    CPU_FACE_LOCK,         // ground face lock / MMA-style control
    CPU_BACK_MOUNT,        // back mount (MMA position)
    CPU_GUARD_POSITION,    // guard position (MMA position)
    CPU_BACK_REVERSAL,     // reversal from a back grapple
    CPU_OPPONENT_OUT,      // opponent outside the ring
    CPU_PERFORMANCE,       // taunt / showboat window
    CPU_SITUATION_COUNT
};
inline const char* cpuSituationName(int s) {
    switch (s) {
        case CPU_STANDING: return "Standing";
        case CPU_FAR: return "Far";
        case CPU_GRAPPLE: return "Front Grapple";
        case CPU_BACK_GRAPPLE: return "Back Grapple";
        case CPU_HAMMER_THROUGH: return "Irish Whip";
        case CPU_DOWN: return "Down";
        case CPU_DOWN_CENTER: return "Down Near Center";
        case CPU_DOWN_NEAR_CORNER: return "Down Near Corner";
        case CPU_STUN: return "Opponent Dazed";
        case CPU_STUN_CENTER: return "Dazed Near Center";
        case CPU_STUN_NEAR_CORNER: return "Dazed Near Corner";
        case CPU_LEAN_ON_CORNER: return "Lean On Corner";
        case CPU_FACE_LOCK: return "Face Lock";
        case CPU_BACK_MOUNT: return "Back Mount";
        case CPU_GUARD_POSITION: return "Guard Position";
        case CPU_BACK_REVERSAL: return "Back Reversal";
        case CPU_OPPONENT_OUT: return "Opponent Out Of Ring";
        case CPU_PERFORMANCE: return "Performance";
        default: return "Unknown";
    }
}

// ── DAMAGE TIERS (opponent condition) ───────────────────────────────────────────────
// The whole system keys off this: SML = fresh, MED = warmed up, LRG = spent,
// CRITICAL = took a critical / beaten past the finish point (rare).
enum CpuDamageTier { DMG_SML = 0, DMG_MED = 1, DMG_LRG = 2, DMG_CRITICAL = 3 };
inline CpuDamageTier damageTierFromHpFrac(float hpFrac, bool bTookCritical) {
    if (bTookCritical) return DMG_CRITICAL;
    if (hpFrac > 0.66f) return DMG_SML;
    if (hpFrac > 0.33f) return DMG_MED;
    return DMG_LRG;
}

// ── MOVE SIZES ──────────────────────────────────────────────────────────────────────
// SML = quick recovery, MED = slow recovery, BIG = opponent left standing DAZED,
// SML+MED = slow recovery + almost always knocks down from a strike.
enum CpuMoveSize { SIZE_SML = 0, SIZE_MED = 1, SIZE_BIG = 2, SIZE_SML_MED = 3 };

// ── LOGIC TABLE ─────────────────────────────────────────────────────────────────────
// One row = one move slot in one situation at one damage tier. Weights are
// percentages (0-100); they do NOT need to sum to 100 — the pick is weighted by
// share of the row's total, and a row of all zeros means "do nothing".
constexpr int CPU_MAX_SLOTS = 16;
struct CpuLogicRow {
    int moveId[CPU_MAX_SLOTS];    // moveset slot ids (0 = empty)
    int weight[CPU_MAX_SLOTS];    // 0-100 percentage weight per slot
    int count = 0;                // slots in use
};
// Weighted pick: roll01 in [0,1) selects a slot by weight share. Returns the
// moveId, or 0 when the row is empty / all weights are zero.
inline int pickFromRow(const CpuLogicRow& row, float roll01) {
    int total = 0;
    for (int i = 0; i < row.count && i < CPU_MAX_SLOTS; i++)
        if (row.weight[i] > 0) total += row.weight[i];
    if (total <= 0) return 0;
    float r = roll01 < 0.f ? 0.f : (roll01 >= 1.f ? 0.999999f : roll01);
    float acc = 0.f;
    for (int i = 0; i < row.count && i < CPU_MAX_SLOTS; i++) {
        if (row.weight[i] <= 0) continue;
        acc += (float)row.weight[i] / (float)total;
        if (r < acc) return row.moveId[i];
    }
    for (int i = row.count - 1; i >= 0; i--)   // float safety: last weighted slot
        if (row.weight[i] > 0) return row.moveId[i];
    return 0;
}

// ── MATCH PSYCHOLOGY (King's Road pacing gate) ──────────────────────────────────────
// Small moves build to big moves to a finish. A BIG move attempted while the
// opponent is still fresh is a counter risk: the gate says whether the size is
// appropriate for the tier, and counterRisk returns the extra reversal chance
// (0..1) for jumping the gun.
inline bool moveSizeFitsTier(CpuMoveSize size, CpuDamageTier tier) {
    if (size == SIZE_BIG) return tier >= DMG_MED;         // no big moves on a fresh man
    if (size == SIZE_MED) return tier >= DMG_SML;         // mediums are fine once touched
    return true;                                          // smalls always fit
}
inline float counterRiskForSize(CpuMoveSize size, CpuDamageTier tier) {
    if (moveSizeFitsTier(size, tier)) return 0.f;
    if (size == SIZE_BIG && tier == DMG_SML) return 0.60f; // early big move: usually countered
    return 0.25f;
}
// Finishers and specials lose their damage multiplier when spammed: each repeat
// use of the same finisher in a match multiplies its damage by 0.85. (Public doc:
// "the game starts to lower damage multipliers from being marked as a special or
// finisher after they are done repeatedly.")
inline float finisherDamageScale(int timesUsedThisMatch) {
    float s = 1.f;
    for (int i = 1; i < timesUsedThisMatch; i++) s *= 0.85f;
    return s;
}

// ── PRIORITY CHAINS ─────────────────────────────────────────────────────────────────
// "If I just did move A, follow with move B with chance P" — the sequencing system.
// Chains are what make a CPU wrestler look like it has a PLAN (big move -> pin,
// knee strike -> climb -> dive -> pin, taunt -> running strike). The chain table is
// searched in order; the first trigger that matches wins.
struct CpuPriorityLink {
    int triggerMoveId = 0;   // move just performed
    int followMoveId = 0;    // move to do next
    int chancePct = 0;       // 0-100 chance the chain fires
};
inline int followPriorityChain(const CpuPriorityLink* links, int linkCount,
                               int lastMoveId, float roll01) {
    if (lastMoveId == 0) return 0;
    for (int i = 0; i < linkCount; i++) {
        if (links[i].triggerMoveId == lastMoveId) {
            if (roll01 * 100.f < (float)links[i].chancePct) return links[i].followMoveId;
            return 0;   // trigger matched but the roll failed: no chain this time
        }
    }
    return 0;
}

// ── PERSONALITY ─────────────────────────────────────────────────────────────────────
// The nine traits, each 0-100. Defaults below are the public guides' sane baselines
// (Bike Bianchi's published numbers where the guides give them).
struct CpuPersonality {
    int ukemi = 25;            // % of auto-reversals declined to bank spirit for a comeback
    int showmanship = 50;      // irish-whip use; high = saves dives for late
    int discretion = 70;       // risk-taking vs catching a breath (70-90 typical)
    int flexibility = 90;      // plays by the match rules / adapts to the opponent
    int cooperation = 50;      // works with a partner (tag workers 85+)
    int outsideReturn = 40;    // how fast they come back in (low = heels who dawdle)
    int touchwork = 70;        // how often they tag out in a tag match
    int weapons = 5;           // % chance to grab a nearby weapon (5-10 normal)
    int secondInterference = 5;// manager/second interference (heels 70-100)
};
// Ukemi: when the CPU would auto-reverse, this is the chance it lets the move land
// instead and banks the spirit for a comeback later.
inline bool ukemiDeclineReversal(const CpuPersonality& p, float roll01) {
    return roll01 * 100.f < (float)p.ukemi;
}
// Showmanship saves the dives: at low damage a high-showmanship wrestler holds the
// dive for later (returns false = don't dive yet); once the opponent is hurt, dives
// are always on.
inline bool diveAllowedNow(const CpuPersonality& p, CpuDamageTier tier, float roll01) {
    if (tier >= DMG_MED) return true;
    return roll01 * 100.f >= (float)p.showmanship;
}
// Discretion: high discretion = more likely to slow down and breathe instead of
// pressing the attack.
inline bool takeBreather(const CpuPersonality& p, float roll01) {
    return roll01 * 100.f < (float)p.discretion * 0.25f;
}
// Outside return: the count the wrestler beats. A 40% returner comes back around
// count 12 of 20; a 90% returner is back by count 2. Returns the count (1-20)
// they re-enter on, or 21 = counted out.
inline int outsideReturnCount(const CpuPersonality& p, float roll01) {
    float urgency = (float)p.outsideReturn / 100.f;      // 0..1
    float c = 20.f * (1.f - urgency) * (0.5f + roll01);  // 0..20, weighted by urgency
    int count = 1 + (int)c;
    if (count > 20) return 21;                            // counted out
    return count < 1 ? 1 : count;
}
// Tag-out: pure timing now (per the public doc's update note) — chance per
// decision tick that the legal wrestler tags out.
inline bool shouldTagOut(const CpuPersonality& p, float roll01) {
    return roll01 * 100.f < (float)p.touchwork * 0.10f;
}
// Weapon grab: chance to pick up a weapon when one is in reach.
inline bool grabWeapon(const CpuPersonality& p, float roll01) {
    return roll01 * 100.f < (float)p.weapons;
}
// Manager/second interference: chance to distract the ref or slide in a weapon
// during a pin/submission attempt.
inline bool interfereAsSecond(const CpuPersonality& p, float roll01) {
    return roll01 * 100.f < (float)p.secondInterference;
}

} // namespace bannon
