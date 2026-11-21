# Lane A — Wire WWE 2K26 / 2K source and systems into Bannon's UNREAL side
Branch: muse/owner-2k-unreal (off main 8075e7d). Workdir: ~/workspace/grok-declined-items/lane-2k/
Staging dir for pushes: ~/workspace/grok-declined-items/lane-2k/staging/ (repo-relative paths only).
Push method: /opt/hatch/bin/github push-files (TEXT ONLY). Gitleaks 8.24.3 in ~/workspace/bin.

## 2026-11-19 — read phase (done)
- Read AGENTS.md, HANDOFF_OWNER_REQUESTED_SOURCE_INTEGRATION.md, migration decision, UE_BRIDGE,
  BannonEngine module decision, LYRA_MAP, LYRA_BASE, Lyra integration matrix (all from sparse clone).
- Read 2K teardown report (research_notes/wwe2k-moveset-ui-teardown-2026-11-18/report.md).
- Read wwe2k-wireup web wiring: src/data/moveLibrary.ts, moveset2k.ts, schemas.ts; the move
  library JSON has 205 raw entries -> 175 unique moves after slug dedupe (verified by counting).
- Read western-heart 2K19 batch 1: 1,673 files in extracted/ (597 DDS, 6 YOBJ, 5 CNPC + 5 CNCT,
  1 OneT, 1,059 .bin motion blocks); edit/ch slots 48202, 50102, 50202, 50302, 50402; ch10002/ch10102.
- Read XIX CAW catalogs on wwe2k-wireup: 2,690-row TSV + index JSON (1,200 .ymg meshes, 1,470 textures).
- PAC toolchain (~/workspace/pac-toolchain/): unpack-moves HAS landed — 217,901 files (199,039 .bin +
  18,862 .yanm, 897 MB ingame) — but hash-named raw containers, NOT parsed tables. YANM decode +
  motion_param/createmode parsing still owed by that lane. NOT duplicating it.
- No Mercy move-table format (read-only): moves.json {files:[{file_id,label,entries:[damage_info,
  preview_pos, move_link, anim_id, anim_file_id, repeat_anim_id, master_move_id, name]}]},
  move-damage.json (2,136 rows: damage, spirit_gain/drain, blood/ko chance, limb damage, move_type),
  moves-enriched.json (joined), reversals.json (6 raw u16 tables, undecoded). 1,682 entries, 138 files.
- Entrance: PR #96 evidence in main (docs/evidence/entrance_sequence_2026-11-19/): five beats
  Intro -> Stage -> Ramp -> Ring-In -> Ring; challenger first, waits visible in ring; one bell.
- Controls spec already in main: docs/controls_and_mechanics_spec.md (Mars's own words — mobile
  virtual gamepad mirroring 2K26, modifier button, 5 sig/5 fin slots, spirit meters, stun/daze gauges).
- ContextualAnimation API checked via web (SEARCH-VERIFIED): needs Motion Warping enabled too;
  all actors need ContextualAnimSceneActorComponent; initiator needs MotionWarpingComponent;
  CAS asset + Roles asset + AnimSets (one montage per role); Primary=Victim, Secondary=Attacker;
  EarlyOutContextualAnimScene to bail. 5.8 forum note: warp targets assume ACharacter (Bannon's
  fighter IS ACharacter — standard path works; Mover is NOT in use).
- MEMORY.md update noted: paid A1 also out of capacity in all Ashburn ADs; next is paid AMD E4 Flex.
  Steam downloads still gated on the Oracle VM existing.

## 2026-11-19 — PUSH 1 DONE (verified live via GitHub API)
- Branch muse/owner-2k-unreal created off main 8075e7d; commit 6db2c7d174ce71de238d069214e4a5671829c182.
- Verified: list_commits shows 6db2c7d1 as branch head; get_file_contents reads back
  unreal/Tools/README.md from the branch. 14 files, 0 deletions. Gitleaks clean.
- Counts (all asserted by the converter): 2K library 181 rows = 175 moves + 6 positions
  (the "175" counts moves only — positions are real slots too, e.g. Irish Whip);
  108 slots, 19 paybacks, default moveset 98 filled slots / 5 named combos.
- AKI bridge VERIFIED against the real No Mercy enriched table: 1,681 moves convert
  (1,682 entries - 1 empty 'None' slot); the converted table lives at
  lane-2k/verification/DT_BannonMoves_AKI_NoMercy.json and was NOT pushed — the
  No Mercy lane owns that data; this lane ships the schema + converter + live-import
  function so VPW2 (Lane D) drops in the same way.
- XIX CAW: 1,200 part-mesh rows (all .ymg in the 2,690-row catalog, incl. the one
  nested path Woman/Face/mi0_020/mi0_024/c1.ymg). 2K19 CAW inventory: 45 rows.
- Oracle VM now EXISTS (E5 Flex bannon-oracle-vm, verified 09:37 EST; SSH works via the
  CONNECT tunnel) — the Steam downloads are no longer blocked on the VM existing,
  only on the downloads themselves running (another lane's job, Steam runbook).

## 2026-11-19 — PUSH 2 STAGED, APPROVAL TIMED OUT (not pushed)
- Push 2 files written + gitleaks-clean in push2-staging/ (7 files, paths in push2-paths.txt):
  BannonCombatTiming.h/.cpp (reversal windows from the web build's measured v154 rule, two-meter
  component, stun/daze gauges), BannonReversalManager.h/.cpp extended (TryReversal; ExecuteReversal
  untouched), BannonPlayerController.h/.cpp extended (12 2K26 actions: Modifier RT + chorded
  Signature/Finisher/Submission/Payback, 4 taunt actions incl. chorded Favorite, Interact LB,
  TargetCycle R3, Pause), docs/UE_INPUT_MAPPING_2K.md (action table, mobile virtual gamepad spec,
  GAS ability map). Fix applied: added the missing Kismet/BlueprintFunctionLibrary.h include.
- Push attempt 14:42 EST: approval card TIMED OUT after 30 min (approval_expired, nothing pushed).
  Per the timeout rule, NOT retried. The parent re-runs it when Mars is watching. Commit message
  is in the push-2 command (see the final report); "No deletions. STRUCTURALLY_VERIFIED".

## 2026-11-19 — PUSH 3 STAGED (AKI anim map; No Mercy lane follow-up)
- Used the No Mercy lane's live MOVE-ANIM-MAP.md (western-heart main 11ebc898) as the AKI template.
  Converter gained parse_anim_map + the hand-verified AKI_ANIM_JOIN_2K (10 2K moves) + AnimConfidence.
  Bugs caught by verification: range-row RowName used the pre-expansion side (fixed); "follow"
  contains "LOW" so _anim_confidence needed word boundaries (fixed); anim rows wrote SourceGame
  "NoMercy" but the enum is AkiNoMercy (fixed).
- Output: DT_BannonMoveAnimMap_AKI.json, 61 clip rows (33 HIGH / 27 Medium / 1 Low), every row
  passes the AnimID = file - 0x3322 assert; 10 2K moves linked (core_stunner, 3 Germans, ankle_lock,
  gore + spear sharing clip 0x898, piledriver, frog_splash, senton_splash Medium). Regenerated
  DT_BannonMoves_2K.json differs from the pushed copy ONLY in the anim fields (verified by diff).
- Schema: FBannonMoveAnimRow + EBannonAnimSide/EBannonAnimConfidence + BannonAki namespace
  (FirstAnimationFileId 0x2DD9, FirstMoveAnimationId 0x3322, LastClipFileId 0x4473, BankClipCount
  5787); AnimConfidence added to FBannonMoveRow + UMovesetLibraryAsset FillFromRow. Loader:
  LoadMoveAnimTable / FindAnimsForMove / GetAnimPairForMove (HIGH-preferring two-pass pair pick).
- 1-based correction recorded in the converter + schema header: old .npy clips were repo fid =
  game fid + 0x19; old OBJ/PNG were 0-based (label N = game file N+1); only the fresh extraction
  (western-heart main 11ebc898) is valid. 8 files in push3-staging/, gitleaks clean.

## 2026-11-19 — PUSH 4 STAGED (camera + entrances)
- BannonEntranceAsset.h extended (FEntrancePhase five beats, EBannonRingInType, breakouts,
  first actions, pyro cues, movies as FString soft paths) + new BannonEntranceAsset.cpp
  (GetPhase/FindPhase/GetTotalDuration/Validate). UHT fix: GetPhase is C++-only (Blueprint
  cannot return a struct pointer); FindPhase is the Blueprint twin.
- BannonCameraDirector.h/.cpp NEW: 5 modes (Broadcast/Entrance/Replay/RampFacing/ThirdPerson),
  per-phase entrance shots from the web broadcast's shot list, crane transition on Ring-In,
  punch-in passthrough, replay with slow-mo orbit. BannonEntranceSystem.h/.cpp extended from
  log-only stubs: queue (challenger first), phase clock, pyro/nameplate firing, per-entrance
  skip + skip-all, breakouts, first-action picks, one bell after the last man, delegates for
  pyro/music/bell/camera. Original 3 functions keep their signatures.
- Entrance_Default.json: Stone Core's 44 s entrance, passes Validate (5 phases, <=2 pyro/phase,
  3 light patterns). docs/UE_CAMERA_ENTRANCE_2K.md. 8 files in push4-staging/, gitleaks clean.

## 2026-11-19 — PUSH 5 STAGED (CAW + arena lighting)
- BannonCreationData.h NEW: FBannonCreationPartRow (field names match the pushed XIX/2K19 JSONs
  exactly; XIX rows lack TextureCount/PartDataFiles — struct defaults cover them) +
  FBannonBodyTemplateRow + layer limits (head/body 40, attire 60). UCreationPartAsset extended
  (2K fields + FillFromRow) + new .cpp. UBannonArenaAsset extended (per-surface tron materials,
  4 LED post colors, FArenaLight/FArenaPyroPoint arrays, crowd lighting, bUseLumen).
- BannonArenaLightingRig.h/.cpp NEW: builds the rig from the asset at BeginPlay (lights +
  pyro markers); ApplyTronMaterials / ApplyRingPostLEDs take the level's meshes; mobile tier
  kills shadows except the key light and caps at MaxMobileLights (4).
- DT_BannonBodyTemplates.json: 6 presets (Lean/Athletic/Muscular/Heavy/SuperHeavy/Cruiser),
  all sliders validated 0..1. docs/UE_ARENA_LIGHTING_2K.md (Lumen baseline + mobile tiers +
  post-process baseline + doc-only ini snippet). 8 files in push5-staging/, gitleaks clean.

## 2026-11-19 — PUSH 6 STAGED (ContextualAnimation + system map) — LANE COMPLETE
- Decision: ENABLE ContextualAnimation + MotionWarping (required) + GameplayAbilities (plugin
  only, no module dep — no code references GAS types yet). AnimationWarping NOT enabled (no
  consumer). .uproject diff is 3 lines; BannonCore.Build.cs gains the 2 private deps.
- BannonGrappleSceneComponent.h/.cpp NEW: StartGrapple/StartGrappleWithScene (Primary=Victim,
  Secondary=Attacker), EarlyOut, NotifySceneEnded (the move's owner reports the end — the
  wrapper does not guess). The two engine calls are fenced in ONE section marked CONFIRM AT
  FIRST COMPILE (names from vorixo + forum 2852332, re-verified via web 2026-11-19; Mover note
  confirmed — Bannon's fighter is ACharacter, standard path works). Authority check included
  (CAS starts on server/autonomous proxy only). Fighter BP setup documented; ABannonFighterCharacter
  NOT modified.
- docs/UE_GRAPPLE_CONTEXTUAL_ANIMATION.md (the contract: solver decides, CAS shows; sync
  markers; contact anchors; first-compile checklist) + docs/UE_2K_SYSTEM_MAP.md (master map:
  every 2K system -> UE home, references alongside the work, gated section). 6 files in
  push6-staging/, gitleaks clean.
- STATUS: push 1 LIVE on muse/owner-2k-unreal (6db2c7d1). Pushes 2-6 STAGED, gitleaks-clean,
  NOT pushed (push 2's approval timed out; the rest were staged without attempting, to avoid
  burning 30 min per timeout while Mars is away). Each pushN-staging/ + pushN-paths.txt is
  ready; the parent runs the push-files commands when Mars is watching. Total: 51 files
  across 6 pushes, 0 deletions anywhere.
