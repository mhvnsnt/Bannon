cmake_minimum_required(VERSION 3.16)
project(bannon_native CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

include_directories(${CMAKE_CURRENT_SOURCE_DIR}/include)

# core engine library (math is header-only)
add_library(bannon_core STATIC src/wrestler_state.cpp)
target_include_directories(bannon_core PUBLIC include)

# test harness
enable_testing()
add_executable(test_core tests/test_core.cpp)
target_link_libraries(test_core bannon_core)
add_test(NAME core COMMAND test_core)

add_executable(test_rig tests/test_rig.cpp)
target_link_libraries(test_rig bannon_core)
add_test(NAME rig COMMAND test_rig)

# --- Jolt physics (real rigid-body / active-ragdoll solver) ---
# Jolt 5.7.0 is a submodule at native/third_party/JoltPhysics (MIT, see
# native/third_party/README.md). Enable with -DBANNON_USE_JOLT=ON after
# `git submodule update --init native/third_party/JoltPhysics`.
option(BANNON_USE_JOLT "Link Jolt Physics for the ragdoll solver" OFF)
if(BANNON_USE_JOLT)
    add_subdirectory(third_party/JoltPhysics/Build)
    target_link_libraries(bannon_core Jolt)
    target_compile_definitions(bannon_core PUBLIC BANNON_USE_JOLT=1)
    # industry-pull lane: ragdoll drop/settle, hit+blend, hinge limits, weld
    add_executable(test_jolt tests/test_jolt.cpp)
    target_link_libraries(test_jolt bannon_core Jolt)
    add_test(NAME jolt COMMAND test_jolt)
endif()

# industry-pull lane: IK solvers, pose algebra, procedural animation, game-feel,
# rivalry memory, dynamic difficulty — header-only, no Jolt needed
add_executable(test_industry_pull tests/test_industry_pull.cpp)
target_link_libraries(test_industry_pull bannon_core)
add_test(NAME industry_pull COMMAND test_industry_pull)

add_executable(test_combat tests/test_combat.cpp)
target_link_libraries(test_combat bannon_core)
add_test(NAME combat COMMAND test_combat)

# bricks 245-444 batch 1 (shockwave / torsion limiter / zone scaling / throw stability / tension
# recovery / knee buckling / kickout) — header-only solvers, pure-function tests
add_executable(test_solvers tests/test_solvers.cpp)
target_link_libraries(test_solvers bannon_core)
add_test(NAME solvers COMMAND test_solvers)

# God Within — three-persona (Marquis/Bannon/Maime) physics-multiplier state machine
add_executable(test_persona tests/test_persona.cpp)
target_link_libraries(test_persona bannon_core)
add_test(NAME persona COMMAND test_persona)

# 4-quadrant release matrix (A slam/B drop/X throw/Y toss) + weapon mass/stamina physics
add_executable(test_weapon tests/test_weapon.cpp)
target_link_libraries(test_weapon bannon_core)
add_test(NAME weapon COMMAND test_weapon)

# referee AI (LoS pin gating, predictive avoidance, ref bumps) + pin kickout tiers + submission
# torque→limb-HP organic tap-out — real implementations of the bannonengine_2 stub specs
add_executable(test_referee tests/test_referee.cpp)
target_link_libraries(test_referee bannon_core)
add_test(NAME referee COMMAND test_referee)

# universe/modes layer: trait subtypes, TLC physics, iron-man wear, crowd kinetics, GM booking,
# friction politics, God Within consequences
add_executable(test_universe tests/test_universe.cpp)
target_link_libraries(test_universe bannon_core)
add_test(NAME universe COMMAND test_universe)

# animation/skinning bridge: the Three.js -> UE5/Unity port layer — roll-stable bone aim +
# limb-family A-pose skin separation, portable + testable, maps to UE Control Rig
add_executable(test_anim_bridge tests/test_anim_bridge.cpp)
target_link_libraries(test_anim_bridge bannon_core)
add_test(NAME anim_bridge COMMAND test_anim_bridge)

# UE ragdoll bridge: pins every native symbol UBannonRagdollComponent.cpp depends on (JOINT_COUNT,
# joint enum order, PD gains kp900/kd60, JOINT_PARENT hierarchy) and the metres->centimetres
# conversion of the MAX_BODY_VEL law (3.8 m/s -> 380 cm/s). UE itself can't compile in CI, but this
# catches the half that CAN: a native rename or retuned gain that would silently desync the UE build.
add_executable(test_ue_ragdoll_bridge tests/test_ue_ragdoll_bridge.cpp)
target_link_libraries(test_ue_ragdoll_bridge bannon_core)
add_test(NAME ue_ragdoll_bridge COMMAND test_ue_ragdoll_bridge)
add_executable(test_ue_arena_crowd_ref tests/test_ue_arena_crowd_ref.cpp)
target_link_libraries(test_ue_arena_crowd_ref bannon_core)
add_test(NAME ue_arena_crowd_ref COMMAND test_ue_arena_crowd_ref)

# MDickie world laws (Lane B): promotions / schedules / storylines / career math,
# re-implemented from the Wrestling Empire decompile model (see bannon_mdickie_world.h).
add_executable(test_mdickie_world tests/test_mdickie_world.cpp)
target_link_libraries(test_mdickie_world bannon_core)
add_test(NAME mdickie_world COMMAND test_mdickie_world)

# Fire Pro-style CPU logic (Lane B): situation tables, damage tiers, pacing gate,
# priority chains, personality traits (see bannon_cpu_logic.h).
add_executable(test_cpu_logic tests/test_cpu_logic.cpp)
target_link_libraries(test_cpu_logic bannon_core)
add_test(NAME cpu_logic COMMAND test_cpu_logic)

# Wrestling Empire Atlas (Lane W3): 46 territories, owners, fans, like/dislike,
# adjacency, seize logic (see bannon_atlas.h).
add_executable(test_atlas tests/test_atlas.cpp)
target_link_libraries(test_atlas bannon_core)
add_test(NAME atlas COMMAND test_atlas)

# CPU Logic default tables (Lane W3): one authored profile per archetype —
# 34 rows each, every row summing to 100 (see bannon_cpu_logic_tables.h).
add_executable(test_cpu_logic_tables tests/test_cpu_logic_tables.cpp)
target_link_libraries(test_cpu_logic_tables bannon_core)
add_test(NAME cpu_logic_tables COMMAND test_cpu_logic_tables)

# Wrestling Empire match engine + promo engine (Lane W3b): match rules,
# finishes, sim resolver, pin/count machines, damage, reversal, strike AI,
# post-match economy, score/attendance, title changes, invasion/court/promo
# laws (see bannon_we_match.h + bannon_we_promo.h).
add_executable(test_we_match tests/test_we_match.cpp)
target_link_libraries(test_we_match bannon_core)
add_test(NAME we_match COMMAND test_we_match)

# North-star lane (Neckbreaker + Ultra Violence design DNA, gap-plan P1/P2/P3/P4/P8):
# Shot Caller live spot-calling, Flow combo/rhythm scoring, turnbuckle law, crowd-momentum
# coupling, and impact-driven ragdoll blend.
add_executable(test_shotcaller tests/test_shotcaller.cpp)
target_link_libraries(test_shotcaller bannon_core)
add_test(NAME shotcaller COMMAND test_shotcaller)

add_executable(test_flow tests/test_flow.cpp)
target_link_libraries(test_flow bannon_core)
add_test(NAME flow COMMAND test_flow)

add_executable(test_turnbuckle tests/test_turnbuckle.cpp)
target_link_libraries(test_turnbuckle bannon_core)
add_test(NAME turnbuckle COMMAND test_turnbuckle)

add_executable(test_crowd_coupling tests/test_crowd_coupling.cpp)
target_link_libraries(test_crowd_coupling bannon_core)
add_test(NAME crowd_coupling COMMAND test_crowd_coupling)

add_executable(test_ragdoll_blend tests/test_ragdoll_blend.cpp)
target_link_libraries(test_ragdoll_blend bannon_core)
add_test(NAME ragdoll_blend COMMAND test_ragdoll_blend)

# W5 north-star wiring pins (verify-and-complete lane W5): the exact native
# numbers the UE wiring relies on — the dodge/grab ragdoll-curve points, the
# 1.10 crowd-damage ceiling the resolver + GAS spot bonus share, and ShotCaller
# move-id matching (AKI AnimId vs -1 = any move of the kind).
add_executable(test_w5_wiring tests/test_w5_wiring.cpp)
target_link_libraries(test_w5_wiring bannon_core)
add_test(NAME w5_wiring COMMAND test_w5_wiring)
add_executable(test_w5_p5p9 tests/test_w5_p5p9.cpp)
target_link_libraries(test_w5_p5p9 bannon_core)
add_test(NAME w5_p5p9 COMMAND test_w5_p5p9)

# UVPW reverse-engineering wire-up (2026-11-19): reversal meter, down states,
# helping-hand aim assist, stalling grapples + catch counters, Gorlando
# contraptions, impalement, surface-aware damage + persistent debris, ghoul
# meter/feed, stat effects / context tags (see docs/northstars/UVPW_DESIGN.md).
add_executable(test_uvpw_core tests/test_uvpw_core.cpp)
target_link_libraries(test_uvpw_core bannon_core)
add_test(NAME uvpw_core COMMAND test_uvpw_core)

add_executable(test_uvpw_hazards tests/test_uvpw_hazards.cpp)
target_link_libraries(test_uvpw_hazards bannon_core)
add_test(NAME uvpw_hazards COMMAND test_uvpw_hazards)

add_executable(test_uvpw_ghoul tests/test_uvpw_ghoul.cpp)
target_link_libraries(test_uvpw_ghoul bannon_core)
add_test(NAME uvpw_ghoul COMMAND test_uvpw_ghoul)

# M5 move-execution seam pins (verify-and-complete lane M5): the planned Shot
# Caller spots (pre-match form), the botch unit conversion (HP scale -> impact
# scale), the submission lock-on arithmetic, the strength-ratio helper, and the
# canLift diagnostic boundary the UE seam relies on.
add_executable(test_m5_physics_seam tests/test_m5_physics_seam.cpp)
target_link_libraries(test_m5_physics_seam bannon_core)
add_test(NAME m5_physics_seam COMMAND test_m5_physics_seam)

# S5 physics wire-up pins (verify-and-complete lane S5): the reconciled physics
# package — Body Description mass/reach, the Condition coefficient, the counter
# formula, the kickout mash, botch gates, the weld grab + lift-by-force, impulse-KO
# + velocity damage, the rope verlet sim + over-the-top detection, the safety
# governors, and the animation<->ragdoll state switch with the torque-authority dial.
add_executable(test_s5_physics tests/test_s5_physics.cpp)
target_link_libraries(test_s5_physics bannon_core)
add_test(NAME s5_physics COMMAND test_s5_physics)
