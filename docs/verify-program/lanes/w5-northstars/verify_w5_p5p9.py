#!/usr/bin/env python3
"""W5 PR B (P5-P7/P9) STRUCTURAL VERIFICATION (no UE toolchain in the sandbox).

Same method as verify_w5_structural.py: for every cross-reference the new UE
code makes, check the target exists in the sparse tree with a matching
signature. Engine APIs (no source in-repo) are listed as ASSUMED-ENGINE.
Exit 0 = all checks pass. Any FAIL = do not push.
"""
import os
import re
import sys

CLONE = "/home/hatch/workspace/grok-declined-items/bannon-integration-clone"
ROOT = CLONE + "/unreal/Source"
NATIVE = CLONE + "/native/include"
fails = []
passes = 0

def check(name, pattern, files, regex=False, base=ROOT):
    global passes
    found = False
    for f in files:
        try:
            with open(f"{base}/{f}", errors="ignore") as fh:
                text = fh.read()
        except FileNotFoundError:
            continue
        if (re.search(pattern, text) if regex else pattern in text):
            found = True
            break
    if found:
        passes += 1
        print(f"[ok] {name}")
    else:
        fails.append(name)
        print(f"[FAIL] {name} — not found in {files}")

def check_absent(name, pattern, files, base=ROOT):
    global passes
    found = False
    for f in files:
        try:
            with open(f"{base}/{f}", errors="ignore") as fh:
                text = fh.read()
        except FileNotFoundError:
            continue
        if pattern in text:
            found = True
            break
    if not found:
        passes += 1
        print(f"[ok] {name}")
    else:
        fails.append(name)
        print(f"[FAIL] {name} — unexpectedly present in {files}")

def check_file_exists(name, path):
    global passes
    if os.path.isfile(CLONE + "/" + path):
        passes += 1
        print(f"[ok] {name}")
    else:
        fails.append(name)
        print(f"[FAIL] {name} — missing file {path}")

C = "BannonCore/Public/"
E = "BannonEngine/Public/"
CP = "BannonCore/Private/"
EP = "BannonEngine/Private/"

print("== native laws exist ==")
check("lightTubeImpact", "inline LightTubeImpact lightTubeImpact(", ["bannon_weapon.h"], base=NATIVE)
check("buildCustomWeapon", "inline CawWeaponStats buildCustomWeapon(", ["bannon_weapon.h"], base=NATIVE)
check("CawMaterial enum", "enum CawMaterial { CAW_WOOD = 0, CAW_STEEL, CAW_GLASS };", ["bannon_weapon.h"], base=NATIVE)
check("ropeContact", "inline RopeContact ropeContact(", ["bannon_arena.h"], base=NATIVE)
check("ringLayerImpact", "inline RingImpact ringLayerImpact(", ["bannon_arena.h"], base=NATIVE)
check("Arena sides+layer", "RingSide sides[4];", ["bannon_arena.h"], base=NATIVE)
check("diveTier", "inline DiveTier diveTier(", ["bannon_strike.h"], base=NATIVE)
check("diveDamage", "inline float diveDamage(", ["bannon_strike.h"], base=NATIVE)
check("ropeTangles", "inline bool ropeTangles(", ["bannon_grapple.h"], base=NATIVE)
check("ropeEscapeStep", "inline bool ropeEscapeStep(", ["bannon_grapple.h"], base=NATIVE)
check("pinKickoutFatigued", "inline KickoutResult pinKickoutFatigued(", ["bannon_referee.h"], base=NATIVE)
check("submissionStruggleState", "inline SubStruggle submissionStruggleState(", ["bannon_referee.h"], base=NATIVE)
check("pinKickoutCrowdFatigued", "inline KickoutResult pinKickoutCrowdFatigued(", ["bannon_crowd.h"], base=NATIVE)
check("test registered", "add_test(NAME w5_p5p9 COMMAND test_w5_p5p9)", ["CMakeLists.txt"], base=CLONE + "/native")

print("== P5 shattering ==")
check("ShatterLightTube decl", "FBannonShatterResult ShatterLightTube(", [C + "BannonDynamicObjectShattering.h"])
check("EvaluateShatter decl", "FBannonShatterResult EvaluateShatter(", [C + "BannonDynamicObjectShattering.h"])
check("OnObjectShattered delegate", "FOnObjectShattered OnObjectShattered;", [C + "BannonDynamicObjectShattering.h"])
check("shatter calls native law", "bannon::lightTubeImpact(", [CP + "BannonDynamicObjectShattering.cpp"])
check("shatter broadcasts", "OnObjectShattered.Broadcast(", [CP + "BannonDynamicObjectShattering.cpp"])
check("arena owns shattering", 'CreateDefaultSubobject<UBannonDynamicObjectShattering>', [CP + "BannonArena.cpp"])
check("arena GetShattering", "GetShattering() const { return Shattering; }", [C + "BannonArena.h"])

print("== P5 handoff ==")
check("ThrowWeapon decl", "AActor* ThrowWeapon(", [C + "BannonCrowdWeaponHandoff.h"])
check("WeaponClasses map", "TMap<FString, TSubclassOf<AActor>> WeaponClasses;", [C + "BannonCrowdWeaponHandoff.h"])
check("OnWeaponThrown delegate", "FOnWeaponThrown OnWeaponThrown;", [C + "BannonCrowdWeaponHandoff.h"])
check("throw looks up class", "WeaponClasses.Find(WeaponClassName)", [CP + "BannonCrowdWeaponHandoff.cpp"])
check("throw spawns actor", "World->SpawnActor<AActor>", [CP + "BannonCrowdWeaponHandoff.cpp"])
check("throw arcs velocity", "SetPhysicsLinearVelocity(Vel)", [CP + "BannonCrowdWeaponHandoff.cpp"])
check("throw broadcasts", "OnWeaponThrown.Broadcast(", [CP + "BannonCrowdWeaponHandoff.cpp"])

print("== P7 Create-A-Weapon ==")
check_file_exists("CAW library header", "unreal/Source/BannonEngine/Public/BannonCreateAWeaponLibrary.h")
check_file_exists("CAW library cpp", "unreal/Source/BannonEngine/Private/BannonCreateAWeaponLibrary.cpp")
check("BuildCustomWeapon decl", "static FBannonCustomWeaponStats BuildCustomWeapon(", [E + "BannonCreateAWeaponLibrary.h"])
check("ValidateSpec decl", "static bool ValidateSpec(", [E + "BannonCreateAWeaponLibrary.h"])
check("library calls native builder", "bannon::buildCustomWeapon(", [EP + "BannonCreateAWeaponLibrary.cpp"])
check("FBannonCustomWeapon struct", "struct FBannonCustomWeapon", [E + "BannonMoveData.h"])
check("FBannonCustomWeaponStats struct", "struct FBannonCustomWeaponStats", [E + "BannonMoveData.h"])
check("moveset CustomWeapons field", "TArray<FBannonCustomWeapon> CustomWeapons;", [E + "BannonMoveData.h"])
check("CAW structs before moveset", r"struct FBannonCustomWeapon\n\{[\s\S]*?\};[\s\S]*?struct FBannonMovesetState", [E + "BannonMoveData.h"], regex=True)

print("== P6 rope tangle ==")
check("EBannonRingSideKind enum", "enum class EBannonRingSideKind : uint8 { Normal, Barbed, None, LightTube };", [C + "BannonDynamicRope.h"])
check("RopeContact decl", "FBannonRopeContactResult RopeContact(", [C + "BannonDynamicRope.h"])
check("EvaluateTangle decl", "bool EvaluateTangle(", [C + "BannonDynamicRope.h"])
check("rope calls ropeContact", "bannon::ropeContact(", [CP + "BannonDynamicRope.cpp"])
check("rope calls ropeTangles", "bannon::ropeTangles(", [CP + "BannonDynamicRope.cpp"])
check("Tangled enum value", "Free, Trapped, Escaped, Smashed, Tangled", [C + "BannonCornerTrappedStateMachine.h"])
check("TangleInRopes decl", "void TangleInRopes(float WrapDepth01);", [C + "BannonCornerTrappedStateMachine.h"])
check("TangleInRopes impl", "State = EBannonCornerState::Tangled;", [CP + "BannonCornerTrappedStateMachine.cpp"])
check("escape handles tangled", "bannon::ropeEscapeStep(EscapeProgress, MashInput01, Stam01, Dt, WrapDepth)", [CP + "BannonCornerTrappedStateMachine.cpp"])
check("smash guard is Trapped-only", "if (State != EBannonCornerState::Trapped || !Turnbuckle)", [CP + "BannonCornerTrappedStateMachine.cpp"])

print("== P6 arena Create-A-Ring ==")
check("RingSides member", "TArray<EBannonRingSideKind> RingSides;", [C + "BannonArena.h"])
check("RingLayer member", "EBannonRingLayerKind RingLayer = EBannonRingLayerKind::Mat;", [C + "BannonArena.h"])
check("Ropes member", "TArray<UBannonDynamicRope*> Ropes;", [C + "BannonArena.h"])
check("AnnounceTables member", "UBannonDestructibleAnnounceTables* AnnounceTables = nullptr;", [C + "BannonArena.h"])
check("GetRopeForSide decl", "UBannonDynamicRope* GetRopeForSide(int32 SideIndex) const;", [C + "BannonArena.h"])
check("GetRingSide decl", "EBannonRingSideKind GetRingSide(int32 SideIndex) const;", [C + "BannonArena.h"])
check("RingLayerImpact decl", "FBannonRingImpact RingLayerImpact(", [C + "BannonArena.h"])
check("arena BeginPlay decl", "virtual void BeginPlay() override;", [C + "BannonArena.h"])
check("arena creates ropes", 'CreateDefaultSubobject<UBannonDynamicRope>', [CP + "BannonArena.cpp"])
check("arena creates tables", 'CreateDefaultSubobject<UBannonDestructibleAnnounceTables>', [CP + "BannonArena.cpp"])
check("BeginPlay applies side kinds", "Ropes[i]->SideKind = GetRingSide(i);", [CP + "BannonArena.cpp"])
check("MakeNativeArena sides", "A.sides[i].kind =", [CP + "BannonArena.cpp"])
check("MakeNativeArena layer", "A.layer.kind =", [CP + "BannonArena.cpp"])
check("arena RingLayerImpact calls law", "bannon::ringLayerImpact(", [CP + "BannonArena.cpp"])

print("== P6 announce tables ==")
check("ResolveTableImpact decl", "FBannonTableImpactResult ResolveTableImpact(", [C + "BannonDestructibleAnnounceTables.h"])
check("announce threshold 250", "float TableThresholdN = 250.0f;", [C + "BannonDestructibleAnnounceTables.h"])
check("OnTableShattered delegate", "FOnTableShattered OnTableShattered;", [C + "BannonDestructibleAnnounceTables.h"])
check("tables call tableImpact", "bannon::tableImpact(", [CP + "BannonDestructibleAnnounceTables.cpp"])
check("tables broadcast", "OnTableShattered.Broadcast(", [CP + "BannonDestructibleAnnounceTables.cpp"])

print("== P6 dive tiers ==")
check("EBannonDiveTier enum", "enum class EBannonDiveTier : uint8 { TopRope, Ladder, Balcony, Extreme };", [C + "BannonMidAirGrapple.h"])
check("GetDiveTier decl", "EBannonDiveTier GetDiveTier(float DiveHeightCm);", [C + "BannonMidAirGrapple.h"])
check("GetDiveDamage decl", "float GetDiveDamage(float DiveHeightCm, float MassKg);", [C + "BannonMidAirGrapple.h"])
check("mid-air calls diveTier", "bannon::diveTier(", [CP + "BannonMidAirGrapple.cpp"])
check("mid-air calls diveDamage", "bannon::diveDamage(", [CP + "BannonMidAirGrapple.cpp"])
check("catching slam applies damage", "Diver->ApplyImpact(Damage);", [CP + "BannonMidAirGrapple.cpp"])
check("catching slam links reversal", "Resolver->ResolveReversal(Catcher);", [CP + "BannonMidAirGrapple.cpp"])

print("== resolver P5/P6 entries ==")
check("ResolveLightTubeHit decl", "float ResolveLightTubeHit(", [C + "BannonCombatResolver.h"])
check("ResolveCrowdWeaponHandoff decl", "AActor* ResolveCrowdWeaponHandoff(", [C + "BannonCombatResolver.h"])
check("ResolveRopeContact decl", "float ResolveRopeContact(", [C + "BannonCombatResolver.h"])
check("ResolveTableSpot decl", "float ResolveTableSpot(", [C + "BannonCombatResolver.h"])
check("handoff member", "UBannonCrowdWeaponHandoff* CrowdWeaponHandoff = nullptr;", [C + "BannonCombatResolver.h"])
check("BeginPlay creates handoff", "NewObject<UBannonCrowdWeaponHandoff>(this)", [CP + "BannonCombatResolver.cpp"])
check("light-tube calls shattering", "Arena->GetShattering()->ShatterLightTube(", [CP + "BannonCombatResolver.cpp"])
check("handoff evaluates offer", "CrowdWeaponHandoff->EvaluateFanHandoff(", [CP + "BannonCombatResolver.cpp"])
check("handoff throws weapon", "CrowdWeaponHandoff->ThrowWeapon(this,", [CP + "BannonCombatResolver.cpp"])
check("rope contact gets rope", "Arena->GetRopeForSide(SideIndex)", [CP + "BannonCombatResolver.cpp"])
check("rope contact tangles", "Trap->TangleInRopes(WrapDepth);", [CP + "BannonCombatResolver.cpp"])
check("table spot calls tables", "Arena->GetAnnounceTables()->ResolveTableImpact(", [CP + "BannonCombatResolver.cpp"])
check("dive floors on native law", "bannon::diveDamage(", [CP + "BannonCombatResolver.cpp"])
check("pin uses fatigued crowd law", "UBannonLaws::PinKickoutWithCrowdFatigued(", [CP + "BannonCombatResolver.cpp"])
check("pin uses fatigued bare law", "UBannonLaws::PinKickoutFatigued(", [CP + "BannonCombatResolver.cpp"])
check("pin increments fatigue", "Victim->PinFatigue = FMath::Clamp(Victim->PinFatigue + 0.25f, 0.0f, 1.0f);", [CP + "BannonCombatResolver.cpp"])

print("== P9 fighter submission rewire ==")
check("joint rotation member", "float SubmissionJointRotation = 0.0f;", [C + "BannonFighter.h"])
check("rotation limit member", "float SubmissionRotationLimit = 1.2f;", [C + "BannonFighter.h"])
check("limb hp member", "float SubmissionLimbHp = 1000.0f;", [C + "BannonFighter.h"])
check("crank member", "float SubmissionCrank = 0.6f;", [C + "BannonFighter.h"])
check("resist member", "float SubmissionResistInput = 0.0f;", [C + "BannonFighter.h"])
check("PinFatigue member", "float PinFatigue = 0.0f;", [C + "BannonFighter.h"])
check("EBannonSubStruggle enum", "enum class EBannonSubStruggle : uint8 { Holding, Controlled, Struggle, Escaped, Tapped, Stall };", [C + "BannonFighter.h"])
check("GetSubmissionStruggle decl", "EBannonSubStruggle GetSubmissionStruggle() const;", [C + "BannonFighter.h"])
check("UpdateSubmission uses the law", "UBannonLaws::SubmissionStep(", [CP + "BannonFighter.cpp"])
check_absent("no more random-walk submission", "FMath::RandRange", [CP + "BannonFighter.cpp"])
check("InitSubmission resets joint", "SubmissionJointRotation = SubmissionRotationLimit * 0.5f;", [CP + "BannonFighter.cpp"])
check("progress derived from joint", "100.0f * (1.0f - Strain)", [CP + "BannonFighter.cpp"])
check("struggle getter maps law", "UBannonLaws::SubmissionStruggleState(", [CP + "BannonFighter.cpp"])

print("== BannonLaws forwards ==")
for name, sig in [
    ("LightTubeImpact", "static bool LightTubeImpact("),
    ("DiveDamage", "static float DiveDamage("),
    ("DiveTier", "static EBannonDiveTier DiveTier("),
    ("RopeContact", "static bool RopeContact("),
    ("RingLayerImpact", "static float RingLayerImpact("),
    ("RopeEscapeStep", "static bool RopeEscapeStep("),
    ("PinKickoutFatigued", "static bool PinKickoutFatigued("),
    ("PinKickoutWithCrowdFatigued", "static bool PinKickoutWithCrowdFatigued("),
    ("SubmissionStruggleState", "static int32 SubmissionStruggleState("),
]:
    check(f"Laws decl {name}", sig, [C + "BannonLaws.h"])
    check(f"Laws impl {name}", f"UBannonLaws::{name}(", [CP + "BannonLaws.cpp"])
check("Laws diveDamage call", "bannon::diveDamage(", [CP + "BannonLaws.cpp"])
check("Laws ropeContact call", "bannon::ropeContact(", [CP + "BannonLaws.cpp"])
check("Laws ringLayerImpact call", "bannon::ringLayerImpact(", [CP + "BannonLaws.cpp"])
check("Laws ropeEscapeStep call", "bannon::ropeEscapeStep(", [CP + "BannonLaws.cpp"])
check("Laws pinKickoutFatigued call", "bannon::pinKickoutFatigued(", [CP + "BannonLaws.cpp"])
check("Laws pinKickoutCrowdFatigued call", "bannon::pinKickoutCrowdFatigued(", [CP + "BannonLaws.cpp"])
check("Laws submissionStruggleState call", "bannon::submissionStruggleState(", [CP + "BannonLaws.cpp"])

print("== enum order mirrors ==")
check("native SubStruggle order", "enum SubStruggle { SUB_HOLDING = 0, SUB_CONTROLLED, SUB_STRUGGLE, SUB_ESCAPED, SUB_TAPPED, SUB_STALL };", ["bannon_referee.h"], base=NATIVE)
check("native DiveTier order", "enum DiveTier { DIVE_TOP_ROPE = 0, DIVE_LADDER, DIVE_BALCONY, DIVE_EXTREME };", ["bannon_strike.h"], base=NATIVE)
check("native RingSideKind order", "enum RingSideKind { RING_SIDE_NORMAL = 0, RING_SIDE_BARBED, RING_SIDE_NONE, RING_SIDE_LIGHT_TUBE };", ["bannon_arena.h"], base=NATIVE)

print("== includes resolve ==")
for hdr in ["BannonDynamicObjectShattering.h", "BannonCrowdWeaponHandoff.h",
            "BannonDynamicRope.h", "BannonDestructibleAnnounceTables.h",
            "BannonMidAirGrapple.h"]:
    check_file_exists(f"header {hdr}", f"unreal/Source/BannonCore/Public/{hdr}")

print("== ASSUMED-ENGINE (no source in-repo; spelling checked against UE 5.8 API) ==")
print("  NewObject<UObject>(Outer) / SpawnActor<AActor> / FActorSpawnParameters /")
print("  ESpawnActorCollisionHandlingMethod::AlwaysSpawn / SetPhysicsLinearVelocity /")
print("  IsSimulatingPhysics / GetAuthGameMode / TActorIterator / UPARAM(ref) /")
print("  DECLARE_DYNAMIC_MULTICAST_DELEGATE_ThreeParams / BlueprintAssignable")
print(f"\n{passes} passed, {len(fails)} failed")
if fails:
    print("FAILURES:")
    for f in fails:
        print(f"  - {f}")
    sys.exit(1)
print("ALL STRUCTURAL CHECKS PASS")
