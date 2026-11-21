#pragma once
// BANNON native — CPU LOGIC layer (Fire Pro-style situation AI, Bannon's own code).
//
// The SHAPE of this system comes from Fire Pro Wrestling World (Spike Chunsoft,
// Steam app 564230): a CPU wrestler is driven by per-SITUATION percentage tables,
// split by how hurt the OPPONENT is, plus a set of PERSONALITY traits and
// PRIORITY CHAINS that sequence one move into the next.
//
// CROSS-CHECKED AGAINST THE DECOMPILE (W3, 2026-11-19): the re-pull landed and
// the real files were read — PlayerController_AI.cs (6,439 lines, the actual
// in-ring runtime), AIParam.cs, all 17 AIOpt_* option enums, Dialog_CpuLogic.cs
// (the editor: 28 menu entries, 20 tables + 8 traits), COMLevelDataManager.cs,
// StaminaTable_22572.csv + COMLevel_21661.csv (the threshold data). Source:
// mhvnsnt/game-reverse-engineering, teardown/firepro/decompiled/Assembly-CSharp/
// + teardown/firepro/data/csv-utf8/. No decompiled code is copied here — the
// numbers are the MEASURED model, rewritten as Bannon pure functions.
//
// One correction to the record: Cpu_Fight.cs is NOT the in-ring AI — it is the
// Fire Promoter CPU-vs-CPU match SIMULATOR (attack/defense points, durability,
// 1% criticals). The in-ring logic lives in PlayerController_AI.cs. Earlier
// docs that named Cpu_Fight.cs as the cross-check target were pointing at the
// wrong file; this header is checked against the right one.
//
// What the decompile corrected (see docs/MDICKIE_UE_MAP.md §2 for the full
// table): two tier systems, not one (LMH 75/36 + LHF 60/18, from StaminaTable
// — the old 66/33 thresholds were public-guide guesses and are gone); the
// weighted pick is a 0-99 lottery with last-index fallback, not share-of-total;
// priority chains scan ALL links with per-link L/H chances and require the
// trigger move to have HIT; the personality traits have exact formulas
// (outside-return count, tag timing, breath thresholds, rule-breaking) that
// replace the old invented helpers. What has NO decompile basis and stays
// labeled BANNON-ORIGINAL: the King's Road pacing gate, the 0.60 counter risk
// and the 0.85 finisher decay (public-guide psychology, kept because it is
// good game design, not because Fire Pro's code does it).
//
// The core idea, in one paragraph: almost every AI choice keys off the OPPONENT's
// condition (small / medium / large damage, fatal). Each situation (standing,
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
// (the "Stand Back / stall" ready position, the default state). Fire Pro's editor
// (Dialog_CpuLogic.cs logic_list) has 28 entries: 20 tables + 8 traits. The 20
// tables are these 17 situations, with Down split into DownFaceUp/DownFaceDown,
// plus Ukemi and PriorityAttack. Bannon merges DownFaceUp/DownFaceDown into
// CPU_DOWN (both use the LHF tier system in the source), folds Ukemi into the
// personality triple below, and merges Performance's four contexts
// (Stun/Down/OutOfRing/CornerPost) into one Performance table. CPU_STANDING
// shares CPU_FAR's table (Fire Pro has no separate standing table — "Stand
// Back" IS the Far situation).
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
// Fire Pro runs TWO tier systems (PlayerController_AI.cs GetDamageLevel_LMH /
// GetDamageLevel_LHF), and the thresholds are DATA, not code — they come from
// the StaminaTable CSV (teardown/firepro/data/csv-utf8/StaminaTable_22572.csv),
// parsed by COMLevelDataManager.ParseDamageLevelTable:
//   Table B (LMH): Low >= 75% HP, Middle >= 36%, High < 36%.
//   Table A (LHF): Low >= 60% HP, High >= 18%, Fatal < 18%.
// HP is a 0..100 percentage (the source divides the 0..65535 HP by 65535*100).
// Which system a situation uses is fixed in the runtime — see
// cpuTierSystemForSituation. Bannon keeps one tier enum for both systems:
// SML/MED/LRG are the LMH tiers, FATAL is the LHF bottom tier, and CRITICAL is
// a BANNON-ORIGINAL extension (Fire Pro has no critical tier in its AI tables;
// Bannon's combat flags a critical hit and the tables may key a row off it).
enum CpuDamageTier { DMG_SML = 0, DMG_MED = 1, DMG_LRG = 2, DMG_CRITICAL = 3, DMG_FATAL = 4 };
enum CpuTierSystem { TIER_LMH = 0, TIER_LHF = 1 };
inline CpuDamageTier damageTierLMH(float hpFrac) {
    if (hpFrac >= 0.75f) return DMG_SML;
    if (hpFrac >= 0.36f) return DMG_MED;
    return DMG_LRG;
}
inline CpuDamageTier damageTierLHF(float hpFrac) {
    if (hpFrac >= 0.60f) return DMG_SML;
    if (hpFrac >= 0.18f) return DMG_LRG;
    return DMG_FATAL;
}
// Tier system per situation, from PlayerController_AI.cs: Down, DownNearCorner,
// Stun and StunNearCorner use LHF (their tables carry the Fatal row); every
// other tiered situation uses LMH. BackReversal, OpponentOut and Performance
// carry a single untiered row in the source, so the system is moot there —
// they report LMH.
inline CpuTierSystem cpuTierSystemForSituation(int situation) {
    switch (situation) {
        case CPU_DOWN:
        case CPU_DOWN_NEAR_CORNER:
        case CPU_STUN:
        case CPU_STUN_NEAR_CORNER:
            return TIER_LHF;
        default:
            return TIER_LMH;
    }
}
// The tier for a situation at an HP fraction, using that situation's system.
// The critical override is Bannon's own rule (see above): a critical hit puts
// the opponent on the CRITICAL tier regardless of HP.
inline CpuDamageTier damageTierForSituation(int situation, float hpFrac, bool bTookCritical) {
    if (bTookCritical) return DMG_CRITICAL;
    if (cpuTierSystemForSituation(situation) == TIER_LHF) return damageTierLHF(hpFrac);
    return damageTierLMH(hpFrac);
}
// Back-compat entry point: the LMH tier (the old 0.66/0.33 thresholds were
// public-guide guesses; the decompile's Table B says 0.75/0.36).
inline CpuDamageTier damageTierFromHpFrac(float hpFrac, bool bTookCritical) {
    if (bTookCritical) return DMG_CRITICAL;
    return damageTierLMH(hpFrac);
}

// ── MOVE SIZES ──────────────────────────────────────────────────────────────────────
// SML = quick recovery, MED = slow recovery, BIG = opponent left standing DAZED,
// SML+MED = slow recovery + almost always knocks down from a strike.
enum CpuMoveSize { SIZE_SML = 0, SIZE_MED = 1, SIZE_BIG = 2, SIZE_SML_MED = 3 };

// ── LOGIC TABLE ─────────────────────────────────────────────────────────────────────
// One row = one move slot in one situation at one damage tier. Weights are
// percentages (0-100); in the Fire Pro tables they sum to 100 per row (see
// bannon_cpu_logic_tables.h — every authored row sums to 100, like the source).
constexpr int CPU_MAX_SLOTS = 16;
struct CpuLogicRow {
    int moveId[CPU_MAX_SLOTS];    // moveset slot ids (0 = empty)
    int weight[CPU_MAX_SLOTS];    // 0-100 percentage weight per slot
    int count = 0;                // slots in use
};
// Weighted pick: roll01 in [0,1) selects a slot by weight share. Returns the
// moveId, or 0 when the row is empty / all weights are zero. BANNON's pick
// (share-of-total): a row of all zeros means "do nothing", and rows need not
// sum to 100 — the shares are what matter.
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
// Fire Pro's own pick (MatchMisc.LotOption), kept here for the cross-check and
// for callers that want exact source behaviour: roll an integer 0..99, walk
// the cumulative weights, return the first index the roll falls under. Two
// differences from pickFromRow: the roll is against 100, not the row total,
// so a row summing to less than 100 hands the remainder to the LAST slot —
// and an all-zero row still returns the last slot, never "nothing". Bannon's
// authored tables sum to 100, so both picks agree on real data; they differ
// only on partial or empty rows.
inline int pickFromRowLottery(const CpuLogicRow& row, int roll0_99) {
    int n = row.count < CPU_MAX_SLOTS ? row.count : CPU_MAX_SLOTS;
    if (n <= 0) return 0;
    int r = roll0_99 < 0 ? 0 : (roll0_99 > 99 ? 99 : roll0_99);
    int acc = 0;
    for (int i = 0; i < n; i++) {
        acc += row.weight[i];
        if (r < acc) return row.moveId[i];
    }
    return row.moveId[n - 1];
}

// ── MATCH PSYCHOLOGY (King's Road pacing gate) ──────────────────────────────────────
// BANNON-ORIGINAL / public-guide psychology — no decompile basis was found for
// a separate pacing gate (Fire Pro gates big moves through the tier tables
// themselves: the HDmg rows simply carry the big moves). Kept because it is
// good match psychology and the tables + this gate compose: the gate is the
// safety net for a row that puts a big move too early.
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
// finisher after they are done repeatedly." No decompile basis found —
// BANNON-ORIGINAL, kept as a balance rule.)
inline float finisherDamageScale(int timesUsedThisMatch) {
    float s = 1.f;
    for (int i = 1; i < timesUsedThisMatch; i++) s *= 0.85f;
    return s;
}

// ── PRIORITY CHAINS ─────────────────────────────────────────────────────────────────
// "If I just did move A, follow with move B with chance P" — the sequencing system.
// Chains are what make a CPU wrestler look like it has a PLAN (big move -> pin,
// knee strike -> climb -> dive -> pin, taunt -> running strike).
// Fire Pro's rules (PlayerController_AI.cs CheckPriAct / AIParam.priorityAct,
// 12 links): the table is scanned IN ORDER and EVERY link whose trigger matches
// the last move is tried — a failed % roll moves on to the next link, it does
// not stop the scan. Each link carries TWO chances (priorityAct_LDmg /
// priorityAct_HDmg): the low chance while the opponent is below the High tier,
// the high chance at High (LMH High, i.e. HP < 36%). And the trigger move must
// have HIT (lastSkillHit) — a whiffed or countered move chains into nothing.
// One injected roll is shared across links (the source re-rolls per link);
// with one link per trigger — the normal case — the behaviour is identical.
struct CpuPriorityLink {
    int triggerMoveId = 0;   // move just performed
    int followMoveId = 0;    // move to do next
    int chancePct = 0;       // 0-100 chance the chain fires below the High tier
    int chancePctHigh = 0;   // 0-100 chance the chain fires at the High tier
};
inline int followPriorityChain(const CpuPriorityLink* links, int linkCount,
                               int lastMoveId, bool bLastMoveHit, CpuDamageTier tier,
                               float roll01) {
    if (lastMoveId == 0 || !bLastMoveHit) return 0;
    const bool bHigh = (tier == DMG_LRG || tier == DMG_FATAL || tier == DMG_CRITICAL);
    for (int i = 0; i < linkCount; i++) {
        if (links[i].triggerMoveId != lastMoveId) continue;
        const int chance = bHigh ? links[i].chancePctHigh : links[i].chancePct;
        if (chance <= 0) continue;
        if (roll01 * 100.f < (float)chance) return links[i].followMoveId;
        // Roll failed: keep scanning — a later link with the same trigger
        // may still fire (the source's behaviour, not first-match-wins).
    }
    return 0;
}

// ── PERSONALITY ─────────────────────────────────────────────────────────────────────
// Fire Pro's eight traits (AIParam.cs, Dialog_CpuLogic.cs menu: Showmanship,
// Discretion, Flexibility, Cooperation, Outside Return Count, Touchwork,
// Weapons, Second Interference), each 0-100, plus Ukemi as a three-way split
// (breakFall_LDmg/MDmg/HDmg in the source — NOT one of the eight traits).
// Defaults below are BANNON-AUTHORED: the decompile carries NO default values
// (a new wrestler's AIParam is all zeros; preset wrestlers ship their values
// in save data, not in code). The defaults follow the public guides' sane
// baselines and the trait semantics the runtime actually implements.
struct CpuPersonality {
    int ukemiLow = 30;         // % chance to TAKE a fall on purpose (bank spirit) at Low damage
    int ukemiMed = 50;         // ... at Middle damage
    int ukemiHigh = 70;        // ... at High damage
    int showmanship = 50;      // corner/out throws; rule-breaking (with flexibility)
    int discretion = 70;       // breath recovery thresholds; front-headlock patience
    int flexibility = 90;      // adapting to shoot-style opponents; octagon transitions
    int cooperation = 50;      // tag teamwork (cut-offs, double-teams)
    int outsideReturn = 40;    // how fast they come back in (ComRtnCnt threshold)
    int touchwork = 70;        // tag timing (seconds between tags)
    int weapons = 5;           // % chance to grab a nearby weapon (5-10 normal)
    int secondInterference = 5;// manager/second interference (heels 70-100)
};
// Ukemi (PlayerController_AI.cs Process breakFall): when the CPU is thrown,
// this is the chance it takes the fall on purpose instead of breaking it —
// banking spirit for a comeback later. The chance is per TIER (breakFall
// L/M/H); Fatal and Critical use the High chance.
inline bool ukemiTakeFall(const CpuPersonality& p, CpuDamageTier tier, float roll01) {
    int chance = p.ukemiLow;
    if (tier == DMG_MED) chance = p.ukemiMed;
    else if (tier == DMG_LRG || tier == DMG_FATAL || tier == DMG_CRITICAL) chance = p.ukemiHigh;
    return roll01 * 100.f < (float)chance;
}
// Rule-breaking / "okiteyaburi" (PlayerController_AI.cs CheckOkiteyaburi): the
// chance the CPU breaks the rules in a grapple (eye rake, choke, low blow)
// instead of wrestling clean. chance% = (flexibility - 30 + 100 - showmanship
// - 30) * 0.015 * HPMdf, where HPMdf falls with the OPPONENT's remaining HP:
// {1, .7, .5, .4, .3, .2, .1, 0, 0, 0} by HP decile — a fresh opponent invites
// the cheap shot, a beaten one doesn't need it. Clamped at 0.
inline float ruleBreakChance(const CpuPersonality& p, float oppHpFrac) {
    static const float kHpMdf[10] = { 1.f, 0.7f, 0.5f, 0.4f, 0.3f, 0.2f, 0.1f, 0.f, 0.f, 0.f };
    int decile = (int)(oppHpFrac * 100.f) / 10;
    if (decile < 0) decile = 0;
    if (decile > 9) decile = 9;
    float c = (float)(p.flexibility - 30 + 100 - p.showmanship - 30) * 0.015f * kHpMdf[decile];
    return c < 0.f ? 0.f : c;
}
inline bool ruleBreakAttempt(const CpuPersonality& p, float oppHpFrac, float roll01) {
    return roll01 * 100.f < ruleBreakChance(p, oppHpFrac);
}
// Breath thresholds (PlayerController_AI.cs: BP < 8192 + discretion*163 means
// "gasping, go breathe"; BP < 32768 + discretion*163 gates pressing the attack).
// BP is the 0..65535 breath pool, like HP. High discretion raises both lines:
// a cautious wrestler catches their breath sooner and holds off longer.
inline int breathSeekThreshold(const CpuPersonality& p) { return 8192 + p.discretion * 163; }
inline int breathHoldThreshold(const CpuPersonality& p) { return 32768 + p.discretion * 163; }
inline bool seeksBreath(const CpuPersonality& p, int breathPoints) {
    return breathPoints < breathSeekThreshold(p);
}
// Outside return (PlayerController_AI.cs: ComRtnCnt = (100 - returnCount)/5):
// the referee count at which the wrestler starts back in. A 40% returner
// starts back at count 12; a 95% returner at count 1. The threshold IS the
// mechanic — there is no roll. outsideReturnCount returns the count they
// re-enter on (threshold + 1, the first count after they start back), or 21 =
// counted out (threshold 20 means they never beat the count).
inline int outsideReturnCountThreshold(const CpuPersonality& p) {
    return (100 - p.outsideReturn) / 5;
}
inline int outsideReturnCount(const CpuPersonality& p) {
    int t = outsideReturnCountThreshold(p);
    if (t >= 20) return 21;
    return t + 1;
}
// Tag timing (PlayerController_AI.cs CalcTouchTime + CheckTouch_CompareHPSP,
// params from StaminaTable: base 89s, coefficient 1.3, random +/-37s, min
// wait 43s). How long the legal wrestler stays in before tagging:
// 89 + (100 - touchwork) * 1.3 +/- 37 seconds. High touchwork = quick tags.
// The HP/SP check tags when the partner is healthier by a touchwork-scaled
// margin: own HP+SP + (53248 - touchwork*409) < partner HP+SP.
inline float tagOutTimeSeconds(int touchwork, float roll01) {
    float r = (roll01 * 2.f - 1.f) * 37.f;   // +/-37s random
    return 89.f + (float)(100 - touchwork) * 1.3f + r;
}
inline bool shouldTagOutByHpSp(int touchwork, float ownHpSp, float partnerHpSp) {
    return ownHpSp + (float)(53248 - touchwork * 409) < partnerHpSp;
}
// Weapon grab (PlayerController_AI.cs: mRate100Check(takeWeapon) once the
// wrestler has been down more than 64 frames). The down-time gate is part of
// the rule: a wrestler on their feet does not go hunting for a weapon.
inline bool grabWeapon(const CpuPersonality& p, float roll01, int downFrames) {
    if (downFrames <= 64) return false;
    return roll01 * 100.f < (float)p.weapons;
}
// Manager/second interference (PlayerController_AI.cs
// Process_Second_PrepareWeapon): heels only, and only when the second is
// aggressive enough (secondInterference > 50) — then the % roll decides
// whether they slide a weapon in or distract the referee this beat.
inline bool interfereAsSecond(const CpuPersonality& p, bool bIsHeel, float roll01) {
    if (!bIsHeel) return false;
    if (p.secondInterference <= 50) return false;
    return roll01 * 100.f < (float)p.secondInterference;
}
// Tag cooperation (PlayerController_AI.cs): cutting off the opponent's tag is
// a cooperation/2 % roll; double-teams need cooperation > 20 plus the
// cooperation % roll and a 2% spur-of-the-moment roll (two rolls injected).
inline bool shouldCutOffTag(const CpuPersonality& p, float roll01) {
    return roll01 * 100.f < (float)p.cooperation / 2.f;
}
inline bool shouldDoubleTeam(const CpuPersonality& p, float roll01, float roll01b) {
    if (p.cooperation <= 20) return false;
    return roll01 * 100.f < (float)p.cooperation && roll01b * 100.f < 2.f;
}
// Flexibility level (PlayerController_AI.cs: flexibility / 33 = 0..3) and the
// shoot-style adaptation roll: against a Shooter/Fighter/Grappler-style
// opponent, a flexible wrestler switches to the shoot game with a
// flexibility % chance.
inline int flexibilityLevel(const CpuPersonality& p) { return p.flexibility / 33; }
inline bool adaptToShootStyle(const CpuPersonality& p, float roll01, bool bShootStyleOpponent) {
    if (!bShootStyleOpponent) return false;
    return roll01 * 100.f < (float)p.flexibility;
}

} // namespace bannon
