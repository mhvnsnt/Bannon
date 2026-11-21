#!/usr/bin/env python3
"""M5 structural verification (UE cannot compile in the sandbox, so every new
cross-reference is checked by grep against the header it calls — the W5 pattern).

Checks the STAGED files (~/workspace/bannon-verify-and-complete/lanes/moves-m5/staged/)
against the FETCHED base files (/tmp/m5-ref/w5/, from muse/w5-northstars-wiring).

Usage: python3 verify_m5_structural.py
Exit 0 = all checks pass. Anything else = a real problem in the staged code.
"""
import json
import os
import sys

LANE = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/moves-m5")
STAGED = os.path.join(LANE, "staged")
REF = "/tmp/m5-ref/w5"

fails = []
passes = 0


def read(path):
    with open(path) as f:
        return f.read()


def check(desc, cond):
    global passes
    if cond:
        passes += 1
    else:
        fails.append(desc)
        print(f"FAIL: {desc}")


def has(path, *needles):
    text = read(path)
    return all(n in text for n in needles)


def staged(rel):
    return os.path.join(STAGED, rel)


# ── files under test ──────────────────────────────────────────────────────────
SEAM_H = staged("unreal/Source/BannonCore/Public/BannonMoveExecutionPhysics.h")
SEAM_C = staged("unreal/Source/BannonCore/Private/BannonMoveExecutionPhysics.cpp")
RES_H = staged("unreal/Source/BannonCore/Public/BannonCombatResolver.h")
RES_C = staged("unreal/Source/BannonCore/Private/BannonCombatResolver.cpp")
MGR_H = staged("unreal/Source/BannonCore/Public/BannonMatchManager.h")
MGR_C = staged("unreal/Source/BannonCore/Private/BannonMatchManager.cpp")
SC_H = staged("unreal/Source/BannonCore/Public/BannonShotCaller.h")
SC_C = staged("unreal/Source/BannonCore/Private/BannonShotCaller.cpp")
SOLVERS = staged("native/include/bannon_solvers.h")
SHOTCALLER_N = staged("native/include/bannon_shotcaller.h")
TEST_M5 = staged("native/tests/test_m5_physics_seam.cpp")
CMAKE = staged("native/CMakeLists.txt")
DOC = staged("docs/MOVE_EXECUTION_PHYSICS.md")

# ── reference (base) files ────────────────────────────────────────────────────
FIGHTER_H = os.path.join(REF, "BannonFighter.h")
MOVEDATA_H = os.path.join(REF, "BannonMoveData.h")
GRAPPLE_N = os.path.join(REF, "bannon_grapple.h")
SOLVERS_BASE = os.path.join(REF, "bannon_solvers.h")
WEAPON_N = os.path.join(REF, "bannon_weapon.h")
REFEREE_N = os.path.join(REF, "bannon_referee.h")
CORE_N = os.path.join(REF, "bannon_core.h")
BRIDGE_H = os.path.join(REF, "BannonBridge.h")
CROWD_H = os.path.join(REF, "BannonCrowd.h")
MOVELIB_H = os.path.join(REF, "BannonMovesetDataLibrary.h")
DT = os.path.join(REF, "DT_BannonMoves_2K.json")

# ══ 1. Seam header: declarations ══
check("seam header declares ExecuteMove", has(SEAM_H, "FBannonMoveExecution ExecuteMove"))
check("seam header declares MoveHoistsVictim", has(SEAM_H, "MoveHoistsVictim"))
check("seam header declares DamageForPower", has(SEAM_H, "DamageForPower"))
check("seam header declares MassKgForFighter", has(SEAM_H, "MassKgForFighter"))
check("seam header declares StabilityForState", has(SEAM_H, "StabilityForState"))
check("seam header declares GetFatigueMF", has(SEAM_H, "GetFatigueMF"))
check("seam header declares ResetForMatch", has(SEAM_H, "ResetForMatch"))
check("seam header declares HoistingEngineKeys", has(SEAM_H, "HoistingEngineKeys"))
check("seam header defines FBannonMoveExecution", has(SEAM_H, "struct FBannonMoveExecution"))
check("seam header defines FBannonMoveRequest", has(SEAM_H, "struct FBannonMoveRequest"))
check("seam header defines the gate/outcome/stability enums",
      has(SEAM_H, "EBannonMoveGateVerdict", "EBannonMoveOutcome", "EBannonFighterStability"))
check("seam header includes BannonFighter.h (UHT needs the full type)",
      has(SEAM_H, '#include "BannonFighter.h"'))
check("seam header includes BannonMoveData.h", has(SEAM_H, '#include "BannonMoveData.h"'))
check("seam header includes the native grapple/solvers headers",
      has(SEAM_H, '#include "bannon_grapple.h"', '#include "bannon_solvers.h"'))
check("seam header says clips are choreography", has(SEAM_H, "CHOREOGRAPHY"))
check("execution struct has all resolver-used fields",
      has(SEAM_H, "VictimDamage", "AttackerSelfDamage", "DamageApplied", "StaminaCost",
          "StaminaSpent", "HoistDrain", "HoistTimeSec", "HoistRate", "HoistPeakH",
          "MaxTeeter", "Resist01", "AttackerFatigueMF", "bHoldLocked", "AttackerCrank",
          "DefenderResist", "bPinHeld", "AttackerStability", "VictimStability",
          "bVictimCrumples", "BotchVictimVelocity", "DegradeReason", "LiftOutcome",
          "bLiftCheckWouldRefuse", "BaseDamage"))
check("request struct has all resolver-used fields",
      has(SEAM_H, "ImpactVelCmPerSec", "DiveHeightCm", "KickTime", "AttackerStrength01"))

# ══ 2. Seam cpp: native law calls resolve ══
check("liftStep declared in bannon_grapple.h", has(GRAPPLE_N, "liftStep(LiftSim&"))
check("LiftSim fields used by the seam exist",
      has(GRAPPLE_N, "float h =", "thd = 0.f", "phd = 0.f", "peakH", "maxTeeter", "hc = 1.f",
          "bool  reached", "int   outcome"))
check("LiftInputs fields used by the seam exist",
      has(GRAPPLE_N, "massA", "massV", "strengthRatio", "stam01", "resist01", "liftDur"))
check("LiftOutcome enum values used by the seam exist",
      has(GRAPPLE_N, "LIFT_CLEAN", "LIFT_STRUGGLE", "LIFT_DROPPED", "LIFT_COLLAPSE",
          "LIFT_CRASH", "LIFT_STALL"))
check("liftResistance declared in bannon_solvers.h", has(SOLVERS_BASE, "liftResistance("))
check("fatigueStep declared in bannon_solvers.h", has(SOLVERS_BASE, "fatigueStep("))
check("LiftFatigue MA/MR/MF exist", has(SOLVERS_BASE, "float MA", "MR = 1.0f", "MF = 0.0f"))
check("canLift declared in bannon_solvers.h", has(SOLVERS_BASE, "canLift("))
check("liftStrengthRatio added to staged bannon_solvers.h", has(SOLVERS, "liftStrengthRatio("))
check("LIFT_STAMINA_DRAIN_PER_SEC added to staged bannon_solvers.h",
      has(SOLVERS, "LIFT_STAMINA_DRAIN_PER_SEC = 16.0f"))
check("botchRelease + kinds + result fields in bannon_weapon.h",
      has(WEAPON_N, "botchRelease(", "BOTCH_DROPPED", "BOTCH_COLLAPSE", "BOTCH_CRASH",
          "victimVel", "lifterKnock", "lifterDir", "victimDmg", "lifterDmg", "staminaCost"))
check("FIXED_DT / MAX_STAMINA / DMG_SCALE in bannon_core.h",
      has(CORE_N, "FIXED_DT", "MAX_STAMINA", "DMG_SCALE"))
check("seam cpp includes bannon_weapon.h", has(SEAM_C, '#include "bannon_weapon.h"'))
check("seam cpp uses BannonBridge::ToUE + UE_M, both in BannonBridge.h",
      has(SEAM_C, "BannonBridge::ToUE") and has(BRIDGE_H, "ToUE(", "UE_M = 100.0f"))

# ══ 3. Seam cpp: fighter + row members resolve ══
check("fighter members used by the seam exist in BannonFighter.h",
      has(FIGHTER_H, "float HP", "float Poise", "float Stamina", "bool bCrumpled",
          "float StrikeMass", "float CornerMashInput", "void ApplyImpact",
          "void InitSubmission"))
check("row members used by the seam exist in BannonMoveData.h",
      has(MOVEDATA_H, "FName MoveID", "int32 Power", "float StaminaCost",
          "EBannonEngineKind EngineKind", "FName EngineKey"))
check("EngineKind values used by the seam/resolver exist",
      has(MOVEDATA_H, "Pos,", "Dive,", "Sub,", "Pin,", "Strike,", "Position,", "Taunt"))

# ══ 4. Hoist table: every key is a real DT EngineKey; the proof set matches the doc ══
dt = json.load(open(DT))
rows = dt.get("Rows", dt)
keys_in_dt = {v.get("EngineKey") for v in rows.values()}
seam_text = read(SEAM_C)
import re
table_keys = set(re.findall(r'FName\(TEXT\("([A-Z_]+)"\)\)', seam_text))
check("all 18 hoist-table keys are real DT EngineKeys",
      len(table_keys) == 18 and table_keys <= keys_in_dt)
proof = {
    "core_stunner": ("Pos", "STUNNER", 86, 29.0),
    "piledriver": ("Pos", "PILEDRIVER", 78, 26.0),
    "multiple_german_suplex": ("Pos", "REAR_SUPLEX", 80, 27.0),
    "german_suplex_pin": ("Pos", "REAR_SUPLEX", 76, 25.0),
    "german_suplex": ("Pos", "REAR_SUPLEX", 74, 25.0),
    "frog_splash": ("Dive", "FROG_SPLASH", 78, 26.0),
    "ankle_lock": ("Sub", "ANKLE_LOCK", -1, 15.0),
    "gore": ("Strike", "", 88, 29.0),
    "spear": ("Strike", "", 72, 24.0),
    "senton_splash": ("Strike", "GROUND_STRIKE", 48, 16.0),
}
ok_proof = True
for mid, (kind, key, power, stam) in proof.items():
    r = rows.get(mid)
    if not r or r.get("EngineKind") != kind or (r.get("EngineKey") or "") != key \
            or r.get("Power") != power or r.get("StaminaCost") != stam:
        ok_proof = False
        print(f"  proof mismatch: {mid}: {r}")
check("the 10 proof moves match the doc table (kind/key/power/stamina)", ok_proof)
animid = [k for k, v in rows.items() if v.get("AnimId", -1) not in (-1, None)]
check("exactly the 10 proof moves have a real AnimId", set(animid) == set(proof))
check("hoist keys cover the proof set's hoists (PILEDRIVER, REAR_SUPLEX)",
      {"PILEDRIVER", "REAR_SUPLEX"} <= table_keys)
check("non-hoist proof keys are NOT in the hoist table",
      not ({"STUNNER", "FROG_SPLASH", "ANKLE_LOCK", "GROUND_STRIKE"} & table_keys))
check("TOP_ROPE / CORNER_THROW deliberately absent from the hoist table",
      not ({"TOP_ROPE", "CORNER_THROW"} & table_keys))

# ══ 5. Resolver: ExecuteWiredMove + wiring ══
check("resolver header declares ExecuteWiredMove", has(RES_H, "ExecuteWiredMove"))
check("resolver header declares RefreshMoveCache", has(RES_H, "RefreshMoveCache"))
check("resolver header has MovePhysics + MoveTable properties",
      has(RES_H, "UBannonMoveExecutionPhysics* MovePhysics", "UDataTable* MoveTable"))
check("resolver header includes the seam header",
      has(RES_H, '#include "BannonMoveExecutionPhysics.h"'))
check("resolver header declares FindMoveRow + ApplyBotchDamage (private)",
      has(RES_H, "FindMoveRow", "ApplyBotchDamage"))
check("resolver cpp defines ExecuteWiredMove", has(RES_C, "ExecuteWiredMove("))
check("resolver cpp auto-finds MovePhysics in BeginPlay",
      has(RES_C, "FindComponentByClass<UBannonMoveExecutionPhysics>"))
check("resolver cpp includes the moveset library + DataTable",
      has(RES_C, '#include "BannonMovesetDataLibrary.h"', '#include "Engine/DataTable.h"'))
check("LoadMoveTable / FindMove exist in the moveset library",
      has(MOVELIB_H, "LoadMoveTable", "FindMove("))
check("resolver routes all EngineKinds",
      has(RES_C, "EBannonEngineKind::Strike", "EBannonEngineKind::Pos",
          "EBannonEngineKind::Position", "EBannonEngineKind::Dive",
          "EBannonEngineKind::Sub", "EBannonEngineKind::Pin", "EBannonEngineKind::Taunt"))
check("resolver uses the typed entries it already has",
      has(RES_C, "ResolveStrike(", "ResolveGrapple(", "ResolveDive(", "ResolveTaunt(",
          "ResolvePin(", "ReportMove(", "FeedTwoMeterForMove("))
check("Submission spot kind exists for the Sub path",
      has(SC_H, "Submission") or "Submission" in read(os.path.join(REF, "BannonShotCaller.h")))
check("BotchOrStall crowd event exists", has(CROWD_H, "BotchOrStall"))
check("ReactAt exists on the crowd", has(CROWD_H, "ReactAt("))
check("botch path does NOT call a typed entry (grep the ApplyBotchDamage body)",
      "ResolveGrapple" not in read(RES_C).split("ApplyBotchDamage")[1].split("FBannonMoveExecution UBannonCombatResolver::ExecuteWiredMove")[0])

# ══ 6. Match manager: attach + wire + reset ══
check("manager header declares the seam property + getter",
      has(MGR_H, "UBannonMoveExecutionPhysics* MoveExecutionPhysics",
          "GetMoveExecutionPhysics"))
check("manager cpp creates + wires the seam",
      has(MGR_C, 'CreateDefaultSubobject<UBannonMoveExecutionPhysics>(TEXT("MoveExecutionPhysics"))',
          "CombatResolver->MovePhysics = MoveExecutionPhysics"))
check("manager cpp resets the seam for the match",
      has(MGR_C, "MoveExecutionPhysics->ResetForMatch()"))
check("manager cpp includes the seam header",
      has(MGR_C, '#include "BannonMoveExecutionPhysics.h"'))

# ══ 7. Shot Caller both forms ══
check("native Spot has the planned flag", has(SHOTCALLER_N, "bool     planned = false"))
check("native planned queue + methods exist",
      has(SHOTCALLER_N, "MAX_PLANNED_SPOTS = 8", "planned[MAX_PLANNED_SPOTS]",
          "plannedCount = 0", "planSpot(", "startPlannedSpot("))
check("UE FBannonSpot has bPlanned", has(SC_H, "bool bPlanned = false"))
check("UE ShotCaller declares PlanSpot/StartNextPlannedSpot/readers",
      has(SC_H, "PlanSpot(", "StartNextPlannedSpot(", "GetPlannedSpotCount(",
          "GetPlannedSpot("))
check("UE ShotCaller defines the planned-spot methods",
      has(SC_C, "UBannonShotCaller::PlanSpot", "UBannonShotCaller::StartNextPlannedSpot",
          "UBannonShotCaller::GetPlannedSpotCount", "UBannonShotCaller::GetPlannedSpot"))
check("ToNativeSpot/FromNativeSpot carry the planned flag",
      has(SC_C, "NativeSpot.planned = Spot.bPlanned", "Out.bPlanned = Spot.planned"))
check("ReportMove auto-advances a completed planned spot",
      has(SC_C, "Native.active.planned && Native.plannedCount > 0", "StartNextPlannedSpot();"))
check("ResetForMatch doc notes the plan is cleared", has(SC_H, "AND the planned queue"))

# ══ 8. Native test + CMake ══
check("test file exists with the M5 checks",
      has(TEST_M5, "planSpot", "startPlannedSpot", "liftStrengthRatio",
          "LIFT_STAMINA_DRAIN_PER_SEC", "botchRelease", "submissionStep", "canLift",
          "ALL PASS"))
check("CMakeLists registers test_m5_physics_seam",
      has(CMAKE, "test_m5_physics_seam", "tests/test_m5_physics_seam.cpp"))
check("test asserts the botch conversion numbers",
      has(TEST_M5, "320.0f", "40.0f"))
check("test asserts the strength-ratio numbers",
      has(TEST_M5, "1.09f", "1.74625f"))

# ══ 9. Docs ══
check("design doc exists with the rule + gates + proof set + follow-ups",
      has(DOC, "CHOREOGRAPHY", "four gates", "core_stunner", "german_suplex_pin",
          "ankle_lock", "Shot Caller", "regression", "still blocked"))
check("design doc names the 12 s ceiling + the 0.7 s hoist default",
      has(DOC, "12 s", "0.7 s"))

# ══ 10. Review fixes (caught in self-review, pinned here) ══
check("fatigue first-touch sentinel is -1 (not 0, or the first recovery spans the match)",
      has(SEAM_H, "LastSeenMatchTime = -1.0f"))
check("stall does NOT put the victim down (he never left his feet)",
      has(SEAM_C, "LIFT_DROPPED || Exec.LiftOutcome == bannon::LIFT_COLLAPSE")
      and "Exec.Outcome == EBannonMoveOutcome::Botched || Exec.Outcome == EBannonMoveOutcome::Degraded)\n\t\t{\n\t\t\tExec.VictimStability" not in read(SEAM_C))
check("Failed moves still spend the seam's cost (a refused hold cost the attempt)",
      has(RES_C, "SpendStamina(Attacker, Exec.StaminaCost);"))
check("resolver header includes Engine/DataTable.h (UHT needs the full type)",
      has(RES_H, '#include "Engine/DataTable.h"'))

# ══ 11. No hardcoded proof-set special cases in the seam ══
for mid in proof:
    check(f"seam cpp does not hardcode {mid}", mid not in seam_text)
check("resolver cpp does not hardcode any proof move",
      all(mid not in read(RES_C) for mid in proof))

print(f"\n{passes} checks passed, {len(fails)} failed")
sys.exit(1 if fails else 0)
