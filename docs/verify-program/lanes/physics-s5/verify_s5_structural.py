#!/usr/bin/env python3
"""S5 structural verification (like M5's verify_m5_structural.py): grep checks that
every new cross-reference resolves against the headers it calls. No build, no clone —
the sandbox blocks both. Run: python3 verify_s5_structural.py
Exit 0 = all checks pass; exit 1 = failures listed.
"""
import json, os, re, sys

LANE = os.path.expanduser("~/workspace/bannon-verify-and-complete/lanes/physics-s5")
WORK = os.path.join(LANE, "bannon")
REF = "/tmp/s5_ref"

fails = []
def check(name, ok, detail=""):
    print(f"[{'ok' if ok else 'FAIL'}] {name}" + (f" — {detail}" if detail and not ok else ""))
    if not ok:
        fails.append(name)

def read(p):
    with open(p, encoding="utf-8", errors="replace") as f:
        return f.read()

def has(path, pat):
    return re.search(pat, read(path)) is not None

# ── 1. file inventory ────────────────────────────────────────────────────────────
NEW_HEADERS = ["bannon_body.h", "bannon_condition.h", "bannon_counter.h", "bannon_kickout.h",
               "bannon_botch.h", "bannon_grab.h", "bannon_ko.h", "bannon_rope.h",
               "bannon_safety.h", "bannon_stateswitch.h"]
for h in NEW_HEADERS:
    check(f"native header exists: {h}", os.path.exists(f"{WORK}/native/include/{h}"))
check("native test exists", os.path.exists(f"{WORK}/native/tests/test_s5_physics.cpp"))
check("CMakeLists exists", os.path.exists(f"{WORK}/native/CMakeLists.txt"))

UE_NEW = ["unreal/Source/BannonCore/Public/BannonCombatGraph.h",
          "unreal/Source/BannonCore/Private/BannonCombatGraph.cpp",
          "unreal/Source/BannonCore/Public/BannonPreMatchSpotCaller.h",
          "unreal/Source/BannonCore/Private/BannonPreMatchSpotCaller.cpp",
          "unreal/Source/BannonCore/Public/BannonGhoulMeter.h",
          "unreal/Source/BannonCore/Private/BannonGhoulMeter.cpp",
          "unreal/Source/BannonCore/Public/BannonGhoulFeed.h",
          "unreal/Source/BannonCore/Private/BannonGhoulFeed.cpp",
          "unreal/Source/BannonRules/Private/Rules/Rules_bannon_physics_s5.cpp"]
for f in UE_NEW:
    check(f"UE file exists: {f}", os.path.exists(f"{WORK}/{f}"))

UE_MOD = ["unreal/Source/BannonCore/Public/BannonCombatResolver.h",
          "unreal/Source/BannonCore/Private/BannonCombatResolver.cpp",
          "unreal/Source/BannonCore/Public/BannonMatchManager.h",
          "unreal/Source/BannonCore/Private/BannonMatchManager.cpp",
          "unreal/Source/BannonCore/Public/BannonFighter.h",
          "unreal/Source/BannonCore/Private/BannonFighter.cpp",
          "unreal/Source/BannonCore/Public/BannonCameraDirector.h",
          "unreal/Source/BannonCore/Private/BannonCameraDirector.cpp",
          "unreal/Config/DefaultGameplayTags.ini"]
for f in UE_MOD:
    check(f"UE modified file exists: {f}", os.path.exists(f"{WORK}/{f}"))

check("ghoul JSON exists", os.path.exists(f"{WORK}/assets/data/ghoul/ghoul_finishers.json"))
check("set-piece JSON exists", os.path.exists(f"{WORK}/assets/data/prematch/set_pieces.json"))
check("design doc exists", os.path.exists(f"{WORK}/docs/physics/S5_PHYSICS_DESIGN.md"))
for d in ["s5_physics_architecture.png", "s5_physics_architecture.svg",
          "s5_physics_formulas.png", "s5_physics_formulas.svg"]:
    check(f"diagram exists: {d}", os.path.exists(f"{WORK}/docs/physics/{d}"))
check("northstar map exists", os.path.exists(f"{WORK}/docs/northstars/NORTHSTAR_SYSTEM_MAP.md"))

# ── 2. native includes resolve ───────────────────────────────────────────────────
# headers available: the 10 new ones + the ones fetched from the repo at 0a3ab68a
REF_HEADERS = set()
for fn in os.listdir(REF):
    m = re.match(r"native__include__(bannon_\w+)\.h$", fn)
    if m:
        REF_HEADERS.add(m.group(1) + ".h")
KNOWN_HEADERS = set(NEW_HEADERS) | REF_HEADERS | {"bannon_math.h"}
for h in NEW_HEADERS:
    src = read(f"{WORK}/native/include/{h}")
    for inc in re.findall(r'#include "(bannon_\w+\.h)"', src):
        check(f"{h} includes resolvable {inc}", inc in KNOWN_HEADERS,
              f"{inc} not in new headers or fetched refs")
test_src = read(f"{WORK}/native/tests/test_s5_physics.cpp")
for inc in re.findall(r'#include "(bannon_\w+\.h)"', test_src):
    check(f"test includes resolvable {inc}", inc in KNOWN_HEADERS)

# ── 3. no name collisions with existing native headers ───────────────────────────
NEW_NAMES = ["RagdollPart", "BodyPOI", "BodyDescription", "FighterStats", "ConditionScenario",
             "ConditionWeights", "MomentumEvent", "DamageTier", "CounterInputs", "CounterWindow",
             "KickoutMash", "BotchKind", "BotchCheck", "GrabType", "GrabPriority", "GrabEvent",
             "LiftForce", "DamagePart", "DamageType", "KOImpulseWindow", "KnockoutState",
             "VerletRope", "OverTopTracker", "BodyState", "BodyStateMachine"]
for name in NEW_NAMES:
    collision = None
    for fn in sorted(os.listdir(REF)):
        if fn.startswith("native__include__") and fn.endswith(".h"):
            if re.search(rf"\b(enum|struct|class)\s+{name}\b", read(f"{REF}/{fn}")):
                collision = fn
                break
    check(f"no existing native {name}", collision is None, f"collides in {collision}")

NEW_FUNCS = ["partDensity", "partMass", "boxVolume", "cylinderVolume", "sphereVolume",
             "capsuleVolume", "partColliderShape", "ragdollPartForJoint", "grappleRangeM",
             "referenceBodyDescription", "momentum01", "conditionWeights", "condition",
             "momentumDelta", "momentumDecay", "effectiveSkill", "energyRegenMultiplier",
             "energyDamageFromHit", "canDodge", "canDrag", "canSlide", "blockHolds",
             "dizzinessAfterHit", "dizzyCounterMultiplier", "counterTimingBias",
             "counterMashBias", "counterSkillBias", "counterMomentumBias", "counterDizzyBias",
             "counterSuccessChance", "counterRollSucceeds", "counterEnergyCost",
             "counterEnergyTest", "counterChanceWithWhipBonus", "chainWindowWidth",
             "kickoutPressesNeeded", "pinKickoutWithMash", "pinAllowed",
             "submissionResistWithMash", "submissionRopeBreak", "submissionHolderExhausted",
             "skillBotchChance", "ropeRunBotchChance", "springboardBotchChance",
             "botchRollSucceeds", "evaluateBotch", "grabAntiMatAllows", "grabRegrabDelaySec",
             "grabDrainPerSec", "liftMassFactor", "liftDistanceFalloff", "liftForceFor",
             "throwReleaseVelocity", "velocityDamagePartMultiplier",
             "velocityDamageTypeMultiplier", "velocityDamage", "koImpulsePartMultiplier",
             "koSpikeTriggers", "koTonusRamp", "koLiftRamp", "ropeHoldOnChance",
             "cornerStopChance", "clampAngularVelocity", "clampVelocityDelta",
             "safeForceOk", "safeTorqueOk", "torqueAuthorityForState",
             "sellingFlinchStrength", "grabbedTonusFactor", "fallHeightRagdolls",
             "ragdollBodyIsWeapon", "rollOutChance"]
for fn_name in NEW_FUNCS:
    collision = None
    for fn in sorted(os.listdir(REF)):
        if fn.startswith("native__include__") and fn.endswith(".h"):
            if re.search(rf"\b{fn_name}\s*\(", read(f"{REF}/{fn}")):
                collision = fn
                break
    check(f"no existing native func {fn_name}", collision is None, f"collides in {collision}")

# ── 4. the test only calls things the headers define ─────────────────────────────
ALL_NATIVE = ""
for h in NEW_HEADERS:
    ALL_NATIVE += read(f"{WORK}/native/include/{h}")
for name in NEW_NAMES + NEW_FUNCS:
    check(f"test-called name defined: {name}", re.search(rf"\b{name}\b", ALL_NATIVE) is not None)
# existing laws the test leans on (from the fetched refs)
for name, ref_file in [("pinKickout", "native__include__bannon_referee.h"),
                       ("motorBlendAfterImpact", "native__include__bannon_ragdoll.h"),
                       ("MAX_BODY_VEL", "native__include__bannon_core.h"),
                       ("FIXED_DT", "native__include__bannon_core.h"),
                       ("J_PELVIS", "native__include__bannon_core.h")]:
    check(f"existing law present: {name}", has(f"{REF}/{ref_file}", rf"\b{name}\b"))

# ── 5. CMakeLists wires the test ─────────────────────────────────────────────────
cmake = read(f"{WORK}/native/CMakeLists.txt")
check("CMakeLists: test_s5_physics executable",
      "add_executable(test_s5_physics tests/test_s5_physics.cpp)" in cmake)
check("CMakeLists: test_s5_physics linked",
      "target_link_libraries(test_s5_physics bannon_core)" in cmake)
check("CMakeLists: test_s5_physics ctest entry",
      "add_test(NAME s5_physics COMMAND test_s5_physics)" in cmake)
check("CMakeLists: M5 block untouched",
      "add_executable(test_m5_physics_seam tests/test_m5_physics_seam.cpp)" in cmake)

# ── 6. Rules wrapper includes all 10 headers ────────────────────────────────────
rules = read(f"{WORK}/unreal/Source/BannonRules/Private/Rules/Rules_bannon_physics_s5.cpp")
for h in NEW_HEADERS:
    check(f"rules wrapper includes {h}", f'#include "{h}"' in rules)
check("rules wrapper: CoreMinimal first", rules.index("CoreMinimal.h") < rules.index("bannon_body.h"))
check("rules wrapper: <algorithm> included", "#include <algorithm>" in rules)

# ── 7. UE cross-references ──────────────────────────────────────────────────────
# Combat graph
cg_h = read(f"{WORK}/unreal/Source/BannonCore/Public/BannonCombatGraph.h")
cg_c = read(f"{WORK}/unreal/Source/BannonCore/Private/BannonCombatGraph.cpp")
check("graph: Resolve declared", "bool Resolve(const FBannonCombatGraphQuery& Query, FName& OutMoveId)" in cg_h)
check("graph: Resolve defined", "UBannonCombatGraph::Resolve" in cg_c)
check("graph: uses EBannonOpponentState (BannonMoveData.h)",
      '#include "BannonMoveData.h"' in cg_h and "EBannonOpponentState::Any" in cg_c)
movedata = read(f"{REF}/unreal__Source__BannonEngine__Public__BannonMoveData.h")
check("BannonMoveData.h has EBannonOpponentState", "enum class EBannonOpponentState" in movedata)
for st in ["Standing", "GroundedFaceUp", "GroundedFaceDown", "Dazed", "TreeOfWoe", "OnTopRope", "AtTable"]:
    check(f"BannonMoveData.h has opponent state {st}", re.search(rf"\b{st}\b", movedata) is not None)

# Pre-match caller
pm_h = read(f"{WORK}/unreal/Source/BannonCore/Public/BannonPreMatchSpotCaller.h")
pm_c = read(f"{WORK}/unreal/Source/BannonCore/Private/BannonPreMatchSpotCaller.cpp")
shotcaller_h = read(f"{REF}/unreal__Source__BannonCore__Public__BannonShotCaller.h")
for api in ["bool PlanSpot(const FBannonSpot& Spot)", "OnSpotCalled", "OnSpotCompleted", "OnSpotBroken"]:
    check(f"ShotCaller has {api}", api in shotcaller_h)
check("prematch: PlanSpot call", "ShotCaller->PlanSpot(Spot)" in pm_c)
check("prematch: FBannonSpot.bPlanned read", "Spot.bPlanned" in pm_c)
check("prematch: bPlanned exists in ShotCaller.h", "bool bPlanned" in shotcaller_h)
check("prematch: GetPreMatchTag returns the ini tag",
      'FName(TEXT("Bannon.ShotCaller.PreMatchSpot"))' in pm_c)
for api in ["BeginCallOut", "PickSetPiece", "ConfirmPicks", "ReportFlowEvent",
            "ReportWeaponHit", "ReportBigBump", "AddMatchPoints", "ResetForMatch",
            "SpawnSetPiece", "OnSetPieceHit", "OnSlotUnlocked", "GetSlot", "GetMatchPoints"]:
    check(f"prematch: {api} declared", api in pm_h)

# Ghoul meter + feed
gm_h = read(f"{WORK}/unreal/Source/BannonCore/Public/BannonGhoulMeter.h")
gm_c = read(f"{WORK}/unreal/Source/BannonCore/Private/BannonGhoulMeter.cpp")
gf_h = read(f"{WORK}/unreal/Source/BannonCore/Public/BannonGhoulFeed.h")
gf_c = read(f"{WORK}/unreal/Source/BannonCore/Private/BannonGhoulFeed.cpp")
fighter_h = read(f"{WORK}/unreal/Source/BannonCore/Public/BannonFighter.h")
check("ghoul meter: Fighter->HP is a real field", "float HP = 10000.0f" in fighter_h)
check("ghoul meter: ReportWeaponHit defined", "UBannonGhoulMeter::ReportWeaponHit" in gm_c)
check("ghoul meter: ExecuteFinisher defined", "UBannonGhoulMeter::ExecuteFinisher" in gm_c)
check("ghoul meter: bleed clamps at 1 HP (not a match-ender)",
      "FMath::Max(1.0f, Fighter->HP - LingeringDotPerSec * DeltaTime)" in gm_c)
check("ghoul feed: reads meter FeedGainPerSec", "GhoulMeter->FeedGainPerSec" in gf_c)
check("ghoul feed: AddMeter with FeedTick", "EBannonGhoulGainReason::FeedTick" in gf_c)
check("ghoul feed: FindComponentByClass<UBannonGhoulMeter>",
      "FindComponentByClass<UBannonGhoulMeter>()" in gf_c)

# Resolver modifications
res_h = read(f"{WORK}/unreal/Source/BannonCore/Public/BannonCombatResolver.h")
res_c = read(f"{WORK}/unreal/Source/BannonCore/Private/BannonCombatResolver.cpp")
check("resolver: CombatGraph property", "UBannonCombatGraph* CombatGraph" in res_h)
check("resolver: PreMatchSpotCaller property", "UBannonPreMatchSpotCaller* PreMatchSpotCaller" in res_h)
check("resolver: ResolveViaGraph declared",
      "bool ResolveViaGraph(const FBannonCombatGraphQuery& Query, FName& OutMoveId)" in res_h)
check("resolver: ResolveViaGraph defined", "UBannonCombatResolver::ResolveViaGraph" in res_c)
check("resolver: graph auto-find", "FindComponentByClass<UBannonCombatGraph>()" in res_c)
check("resolver: prematch auto-find", "FindComponentByClass<UBannonPreMatchSpotCaller>()" in res_c)
check("resolver: ghoul feed on weapon hit", "GhoulMeter->ReportWeaponHit()" in res_c)
check("resolver: prematch weapon feed", "PreMatchSpotCaller->ReportWeaponHit()" in res_c)
check("resolver: prematch big-bump feed", "PreMatchSpotCaller->ReportBigBump(" in res_c)
check("resolver: prematch flow feed", "PreMatchSpotCaller->ReportFlowEvent(ImpactMult)" in res_c)
check("resolver: includes BannonCombatGraph.h", '#include "BannonCombatGraph.h"' in res_h)
check("resolver cpp: includes prematch + ghoul headers",
      '#include "BannonPreMatchSpotCaller.h"' in res_c and '#include "BannonGhoulMeter.h"' in res_c)
check("resolver: typed entries untouched (ResolveStrike still there)",
      "float ResolveStrike(ABannonFighter* Attacker" in res_h)

# Match manager modifications
mm_h = read(f"{WORK}/unreal/Source/BannonCore/Public/BannonMatchManager.h")
mm_c = read(f"{WORK}/unreal/Source/BannonCore/Private/BannonMatchManager.cpp")
check("manager: CombatGraph property", "UBannonCombatGraph* CombatGraph" in mm_h)
check("manager: PreMatchSpotCaller property", "UBannonPreMatchSpotCaller* PreMatchSpotCaller" in mm_h)
check("manager: creates CombatGraph", "CreateDefaultSubobject<UBannonCombatGraph>" in mm_c)
check("manager: creates PreMatchSpotCaller", "CreateDefaultSubobject<UBannonPreMatchSpotCaller>" in mm_c)
check("manager: wires resolver graph pointer", "CombatResolver->CombatGraph = CombatGraph" in mm_c)
check("manager: wires resolver prematch pointer", "CombatResolver->PreMatchSpotCaller = PreMatchSpotCaller" in mm_c)
check("manager: wires prematch ShotCaller", "PreMatchSpotCaller->ShotCaller = ShotCaller" in mm_c)
check("manager: resets graph + prematch",
      "CombatGraph->ResetForMatch()" in mm_c and "PreMatchSpotCaller->ResetForMatch()" in mm_c)
check("manager: binds OnSetPieceHit to GAS",
      "PreMatchSpotCaller->OnSetPieceHit.AddDynamic(this, &ABannonMatchManager::OnSetPieceHitForGAS)" in mm_c)
check("manager: OnSetPieceHitForGAS declared + defined",
      "void OnSetPieceHitForGAS(int32 SlotIndex, FName SetPieceId, float HeatGained)" in mm_h
      and "ABannonMatchManager::OnSetPieceHitForGAS" in mm_c)

# Fighter modifications
f_c = read(f"{WORK}/unreal/Source/BannonCore/Private/BannonFighter.cpp")
check("fighter: GhoulMeter property", "UBannonGhoulMeter* GhoulMeter" in fighter_h)
check("fighter: GhoulFeed property", "UBannonGhoulFeed* GhoulFeed" in fighter_h)
check("fighter: creates GhoulMeter", "CreateDefaultSubobject<UBannonGhoulMeter>" in f_c)
check("fighter: creates GhoulFeed", "CreateDefaultSubobject<UBannonGhoulFeed>" in f_c)
check("fighter: resets ghoul in BeginPlay",
      "GhoulMeter->ResetForMatch()" in f_c and "GhoulFeed->ResetForMatch()" in f_c)

# Camera director modifications
cd_h = read(f"{WORK}/unreal/Source/BannonCore/Public/BannonCameraDirector.h")
cd_c = read(f"{WORK}/unreal/Source/BannonCore/Private/BannonCameraDirector.cpp")
check("camera: TriggerCloseUp declared", "void TriggerCloseUp(AActor* Subject, float Duration" in cd_h)
check("camera: TriggerCloseUp defined", "UBannonCameraDirector::TriggerCloseUp" in cd_c)
check("camera: BeginOffScreenSwap declared + defined",
      "void BeginOffScreenSwap()" in cd_h and "UBannonCameraDirector::BeginOffScreenSwap" in cd_c)
check("camera: EndOffScreenSwap declared + defined",
      "void EndOffScreenSwap()" in cd_h and "UBannonCameraDirector::EndOffScreenSwap" in cd_c)
check("camera: UpdateCloseUpCamera declared + defined",
      "void UpdateCloseUpCamera(float DeltaTime)" in cd_h
      and "UBannonCameraDirector::UpdateCloseUpCamera" in cd_c)
check("camera: TickComponent honors the swap window", "if (bOffScreenSwapActive)" in cd_c)
check("camera: TickComponent honors the close-up", "if (CloseUpTimeLeft > 0.0f)" in cd_c)
check("camera: StartReplay untouched", "void UBannonCameraDirector::StartReplay" in cd_c)

# Tags ini
tags = read(f"{WORK}/unreal/Config/DefaultGameplayTags.ini")
for tag in ["Bannon.ShotCaller.PreMatchSpot", "Bannon.Ghoul.MeterFull", "Bannon.Ghoul.Finisher",
            "Bannon.Ghoul.Feed", "Bannon.Ghoul.LingeringEffect",
            "Bannon.ShotCaller.SpotCompleted", "Bannon.ShotCaller.SpotBonus"]:
    check(f"tags ini has {tag}", f'Tag="{tag}"' in tags)

# ── 8. JSON validity + schema match ─────────────────────────────────────────────
ghoul = json.load(open(f"{WORK}/assets/data/ghoul/ghoul_finishers.json"))
check("ghoul JSON: 3 finishers", len(ghoul["finishers"]) == 3)
GHOUL_FIELDS = {"MoveId", "DisplayName", "RequiredOpponentState", "MeterCost",
                "LingeringDurationSec", "LingeringDotPerSec", "LingeringWeakenedMult"}
for fin in ghoul["finishers"]:
    check(f"ghoul JSON: {fin.get('MoveId')} has all struct fields",
          GHOUL_FIELDS <= set(fin.keys()))
    check(f"ghoul JSON: {fin.get('MoveId')} state is a real EBannonOpponentState",
          fin["RequiredOpponentState"] in movedata)
    check(f"ghoul JSON: {fin.get('MoveId')} cost is 100", fin["MeterCost"] == 100)
    check(f"ghoul JSON: {fin.get('MoveId')} is a template", fin.get("Status") == "template")

pieces = json.load(open(f"{WORK}/assets/data/prematch/set_pieces.json"))
check("set-piece JSON: 6 set pieces", len(pieces["set_pieces"]) == 6)
PIECE_FIELDS = {"SetPieceId", "DisplayName", "Description", "Cost", "Placement",
                "RequiredProps", "Steps", "HeatBonus"}
VALID_KINDS = {"Any", "Whip", "Corner", "Turnbuckle", "Dive", "Strike", "Grapple",
               "Taunt", "Pin", "Weapon", "RopeRun", "Submission"}
VALID_ZONES = {"Any", "Corner", "Ropes", "Apron", "TopRope", "Outside", "Center"}
max_tables = 0
for sp in pieces["set_pieces"]:
    check(f"set-piece JSON: {sp.get('SetPieceId')} has all struct fields",
          PIECE_FIELDS <= set(sp.keys()))
    for st in sp["Steps"]:
        check(f"set-piece JSON: {sp['SetPieceId']} step kind {st['Kind']} valid",
              st["Kind"] in VALID_KINDS)
        check(f"set-piece JSON: {sp['SetPieceId']} step zone {st['Zone']} valid",
              st["Zone"] in VALID_ZONES)
    max_tables = max(max_tables, sp["RequiredProps"].count("table"))
check("set-piece JSON: six-table scaffolding max respected (S1 §4.27)", max_tables <= 6)
check("set-piece JSON: has the 4-stacked-tables piece",
      any(sp["SetPieceId"] == "four_stacked_tables" for sp in pieces["set_pieces"]))

# ── 9. brace balance (rough heuristic) on new C++ files ─────────────────────────
CPP_NEW = [f"unreal/Source/BannonCore/Public/BannonCombatGraph.h",
           f"unreal/Source/BannonCore/Private/BannonCombatGraph.cpp",
           f"unreal/Source/BannonCore/Public/BannonPreMatchSpotCaller.h",
           f"unreal/Source/BannonCore/Private/BannonPreMatchSpotCaller.cpp",
           f"unreal/Source/BannonCore/Public/BannonGhoulMeter.h",
           f"unreal/Source/BannonCore/Private/BannonGhoulMeter.cpp",
           f"unreal/Source/BannonCore/Public/BannonGhoulFeed.h",
           f"unreal/Source/BannonCore/Private/BannonGhoulFeed.cpp",
           "native/tests/test_s5_physics.cpp"] + [f"native/include/{h}" for h in NEW_HEADERS]
for f in CPP_NEW:
    src = read(f"{WORK}/{f}")
    # strip comments FIRST (apostrophes in comments like "Bannon's" would otherwise
    # be eaten as char literals and skew the counts), then strings/char literals
    src = re.sub(r"/\*.*?\*/", "", src, flags=re.S)
    src = re.sub(r"//.*", "", src)
    src = re.sub(r'"(?:\\.|[^"\\])*"', '""', src)
    src = re.sub(r"'(?:\\.|[^'\\])*'", "''", src)
    check(f"braces balance: {f}", src.count("{") == src.count("}"),
          f"open {src.count('{')} close {src.count('}')}")
    check(f"parens balance: {f}", src.count("(") == src.count(")"),
          f"open {src.count('(')} close {src.count(')')}")

# ── 10. scope guards ────────────────────────────────────────────────────────────
ALL_WORK = ""
for root, _, files in os.walk(WORK):
    for fn in files:
        # NORTHSTAR_SYSTEM_MAP.md is base content (it already says "Grok Bot
        # declined the pull-in" — pre-existing, not mine), so it is excluded from
        # the scope-guard scan; everything else is mine or my edits.
        if fn == "NORTHSTAR_SYSTEM_MAP.md":
            continue
        if fn.endswith((".h", ".cpp", ".md", ".ini", ".txt", ".json")):
            ALL_WORK += read(os.path.join(root, fn))
check("no web-upgrade branch references", "web-upgrade" not in ALL_WORK)
check("no Grok Bot branch references", "grok" not in ALL_WORK.lower())
check("no HTML engine file references", ".html" not in ALL_WORK)
check("no secrets in the worktree",
      "GITHUB_PERSONAL_ACCESS_TOKEN" not in ALL_WORK and "ghp_" not in ALL_WORK)

print()
print(f"{len(fails)} FAIL" if fails else "ALL PASS")
sys.exit(1 if fails else 0)
