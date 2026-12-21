# Bannon MODELS / SKELETONS Audit — 2026-12-14 (local code + local pack only)

Scope: `~/workspace/bannon-pack/assets/models/` (top level) + `BANNON_v150.html`
(`~/workspace/browser_downloads/sess-3089276663/`, 11.9 MB, 188,940 lines, in-file
`BANNON_VERSION='v160'` — filename says v150, code says v160).
Method: Python `struct`/`json` parse of every GLB JSON chunk (skins/joints/nodes/
meshes/JOINTS_0); grep/sed over the HTML. No browser, no repo, no crowd/table work.
Anything about PRs #628/#631 or repo state is **LOCAL-CODE-ONLY / UNVERIFIED** here.

## Headline

- **92 top-level GLBs verified** (121 GLBs total incl. arena_props 23 / props 3 / mdickie_char 3).
  84 skinned, **8 with NO skeleton at all**, 0 parse errors, 0 embedded animations
  except `xbot.glb` (1).
- **Four skeleton families** in one roster (below). The bridge handles them by name
  normalisation, but finger/contact work only exists on one family.
- **Clip coverage gap is total locally:** the pack contains **zero** move clips
  (no `assets/moves/` at all), while the code fetches clips from three external
  directories. A pack-only build plays procedural puppet motion only.
- **Grip:** finger-curl code exists but drives only the *procedural* finger meshes,
  keyed to states (`grapple`/`clinch`) the engine never enters. GLB finger bones
  are never posed by grip code. That is consistent with "grip closes 0/2,828 frames".
- **Contact IK: not built.** Two-bone limb IK + weapon-grip hand lerp + foot IK exist;
  no hand-to-opponent contact IK anywhere (`contactIK`/`ContactIK`/`contact IK` = 0 hits).

## 1. Per-model bone table (92 top-level GLBs)

Joints = unique joints across skins. Mesh/Prim = meshes/primitives. Size KB.

| model | joints | skins | mesh/prim | KB |
|---|---|---|---|---|
| AARON_RUBEN.glb | 58 | 1 | 1/1 | 796 |
| ATLAS_VANCE_rigged.glb | 175 | 1 | 1/22 | 129 |
| BANNON.glb | 0 | 0 | 15/15 | 463 |
| BANNON_muscular.glb | 0 | 0 | 1/1 | 704 |
| BANNON_muscular_rig28.glb | 58 | 1 | 1/1 | 569 |
| BANNON_muscular_rigready.glb | 0 | 0 | 15/15 | 795 |
| BANNON_muscular_skinned.glb | 58 | 1 | 1/1 | 559 |
| BANNON_repaired.glb | 58 | 1 | 1/1 | 1048 |
| BANNON_rigged.glb | 58 | 1 | 1/1 | 4105 |
| BRUTUS.glb | 58 | 1 | 1/1 | 610 |
| BRUTUS_repaired.glb | 58 | 1 | 1/1 | 974 |
| CAIN_ELIAS_gear_repaired.glb | 58 | 1 | 1/1 | 872 |
| CAIN_ELIAS_godwithin_repaired.glb | 58 | 1 | 1/1 | 913 |
| CAIN_ELIAS_ring_repaired.glb | 58 | 1 | 1/1 | 925 |
| CAIN_ELIAS_snakeskin_repaired.glb | 58 | 1 | 1/1 | 983 |
| CIPHER_feral_v2.glb | 58 | 1 | 1/1 | 1557 |
| CIPHER_minion_repaired.glb | 58 | 1 | 1/1 | 885 |
| CIPHER_repaired.glb | 58 | 1 | 1/1 | 810 |
| CIPHER_rigged.glb | 52 | 1 | 1/1 | 500 |
| CIPHER_rigged_repaired.glb | 52 | 1 | 1/1 | 810 |
| CODY_gear.glb | 0 | 0 | 1/1 | 1813 |
| CODY_gear_skinned.glb | 58 | 1 | 1/1 | 372 |
| CODY_sober_repaired.glb | 58 | 1 | 1/1 | 883 |
| CODY_stressed_repaired.glb | 58 | 1 | 1/1 | 876 |
| ECHO.glb | 58 | 1 | 1/1 | 648 |
| ECHO_repaired.glb | 58 | 1 | 1/1 | 984 |
| EDWIN_KENNEDY.glb | 58 | 1 | 1/1 | 465 |
| EDWIN_KENNEDY_repaired.glb | 58 | 1 | 1/1 | 782 |
| EDWIN_KENNEDY_unchained_v2.glb | 46 | 1 | 1/1 | 1707 |
| EL_TORO_DE_ORO.glb | 58 | 1 | 1/1 | 645 |
| EL_TORO_DE_ORO_repaired.glb | 58 | 1 | 1/1 | 969 |
| GOLEM_rigged.glb | 22 | 1 | 1/22 | 184 |
| HALL_NIGHTER_repaired.glb | 58 | 1 | 1/1 | 963 |
| HOLLOW_repaired.glb | 58 | 1 | 1/1 | 867 |
| JAGER.glb | 58 | 1 | 1/1 | 2507 |
| JAGER_beard_repaired.glb | 58 | 1 | 1/1 | 4817 |
| JAGER_coat.glb | 58 | 1 | 1/1 | 4130 |
| JAGER_repaired.glb | 58 | 1 | 1/1 | 4695 |
| KAGE_rigged.glb | 22 | 1 | 1/22 | 192 |
| KOBRA.glb | 58 | 1 | 1/1 | 904 |
| MAIME.glb | 0 | 0 | 15/15 | 460 |
| MAIME_repaired.glb | 58 | 1 | 1/1 | 1049 |
| MAIME_tattered.glb | 58 | 1 | 1/1 | 468 |
| MASTER_SENSEI.glb | 58 | 1 | 1/1 | 578 |
| MASTER_SENSEI_repaired.glb | 58 | 1 | 1/1 | 924 |
| MASTER_SENSEI_rose.glb | 58 | 1 | 1/1 | 530 |
| MASTER_SENSEI_rose_repaired.glb | 58 | 1 | 1/1 | 872 |
| MORTUS_rigged.glb | 22 | 1 | 1/22 | 189 |
| NPC_FINXSSE_repaired.glb | 58 | 1 | 1/1 | 889 |
| ONYX.glb | 0 | 0 | 1/1 | 700 |
| ONYX_corset.glb | 0 | 0 | 1/1 | 645 |
| ONYX_corset_repaired.glb | 58 | 1 | 1/1 | 1088 |
| ONYX_corset_skinned.glb | 58 | 1 | 1/1 | 510 |
| ONYX_skinned.glb | 58 | 1 | 1/1 | 1138 |
| ONYX_straightjacket_repaired.glb | 58 | 1 | 1/1 | 957 |
| ONYX_street.glb | 58 | 1 | 1/1 | 641 |
| ONYX_street_repaired.glb | 58 | 1 | 1/1 | 987 |
| O_GODD_DAMME_rigged.glb | 22 | 1 | 1/22 | 182 |
| PABLO.glb | 58 | 1 | 1/1 | 656 |
| PABLO_blackreign.glb | 58 | 1 | 1/1 | 596 |
| PABLO_goldenbull.glb | 58 | 1 | 1/1 | 614 |
| PERK_SPANGLED_rigged.glb | 22 | 1 | 1/22 | 183 |
| RONIN_rigged.glb | 22 | 1 | 1/22 | 194 |
| SOMBRA_NEGRA.glb | 0 | 0 | 22/22 | 20685 |
| STAN_COMBS_gear_repaired.glb | 58 | 1 | 1/1 | 807 |
| STATIC_alt_repaired.glb | 58 | 1 | 1/1 | 1004 |
| STATIC_repaired.glb | 58 | 1 | 1/1 | 956 |
| STICKUP_HQ.glb | 58 | 1 | 1/1 | 81775 |
| STICKUP_v3.glb | 58 | 1 | 1/1 | 867 |
| STONE_CORE_rigged.glb | 22 | 1 | 1/22 | 181 |
| TARZANIAN_DEVIL_skinned.glb | 58 | 1 | 1/1 | 758 |
| TITAN.glb | 58 | 1 | 1/1 | 588 |
| TITAN_unmasked.glb | 58 | 1 | 1/1 | 568 |
| TITAN_unmasked_repaired.glb | 58 | 1 | 1/1 | 894 |
| TITAN_v2.glb | 58 | 1 | 1/1 | 1632 |
| TITAN_white.glb | 58 | 1 | 1/1 | 556 |
| TITAN_white_v2.glb | 58 | 1 | 1/1 | 1631 |
| TRIPLE_XXX_repaired.glb | 58 | 1 | 1/1 | 837 |
| TRIPLE_XXX_suit_repaired.glb | 58 | 1 | 1/1 | 811 |
| TRIPLE_XXX_tights_repaired.glb | 58 | 1 | 1/1 | 819 |
| TRIPLE_XXX_trunks_repaired.glb | 58 | 1 | 1/1 | 834 |
| TYNESHIA_repaired.glb | 58 | 1 | 1/1 | 1066 |
| TYNESHIA_street_repaired.glb | 58 | 1 | 1/1 | 976 |
| VIPER.glb | 58 | 1 | 1/1 | 883 |
| WILDEBEEST_rigged.glb | 22 | 1 | 1/22 | 181 |
| WRECK_PATTERSON.glb | 58 | 1 | 1/1 | 854 |
| WRECK_PATTERSON_attire2_repaired.glb | 58 | 1 | 1/1 | 932 |
| WRECK_PATTERSON_attire3_repaired.glb | 58 | 1 | 1/1 | 933 |
| WRECK_PATTERSON_godwithin_repaired.glb | 58 | 1 | 1/1 | 972 |
| ZEPHYR_rigged.glb | 22 | 1 | 1/22 | 194 |
| wrestler_base.glb | 49 | 1 | 1/1 | 455 |
| xbot.glb | 65 | 2 | 2/2 | 270 |

### Skeleton families (joint-name sets, exact)

| family | count | joints | naming | who |
|---|---|---|---|---|
| A. Mixamo-58 | 69 | 58 | `mixamorig:Hips/Spine/Spine1/Spine2/Neck/Head`, `mixamorig:LeftArm…LeftHand`, full 15 finger bones/hand, **plus 6 unnamed `bone_10/11/12` (parent: RightHand) and `bone_17/18/19` (parent: LeftHand)** | BANNON (rigged/repaired/skinned/rig28), VIPER, TITAN (all 6), JAGER (all 4), BRUTUS, ONYX repaired/skinned, STICKUP_HQ/v3, most of roster |
| B. Plain-22 | 9 | 22 | `Hips, Spine, Spine1, Spine2, Neck, Head, LeftShoulder, LeftArm, LeftForeArm, LeftHand, Right…, LeftUpLeg, LeftLeg, LeftFoot, LeftToeBase…` — **no fingers, no toes beyond ToeBase**; 1 mesh / 22 primitives | GOLEM_rigged, KAGE_rigged, MORTUS_rigged, RONIN_rigged, ZEPHYR_rigged, STONE_CORE_rigged, WILDEBEEST_rigged, O_GODD_DAMME_rigged, PERK_SPANGLED_rigged |
| C. No skeleton | 8 | 0 | see flags | BANNON.glb, BANNON_muscular.glb, BANNON_muscular_rigready.glb, CODY_gear.glb, MAIME.glb, ONYX.glb, ONYX_corset.glb, SOMBRA_NEGRA.glb |
| D. One-offs | 6 | 46–175 | each unique | ATLAS_VANCE_rigged 175 (2K26 `J_/H_` rig), xbot 65 (2 skins, full Mixamo + `*4` finger ends, HeadTop_End/Toe_End), wrestler_base 49 (plain core + `mixamorig:` fingers, **no Spine1, no ToeBase**, 36 morph targets — only morph model in pack), CIPHER_rigged + CIPHER_rigged_repaired 52 (= family A minus the 6 `bone_*`), EDWIN_KENNEDY_unchained_v2 46 (plain core, no shoulders/Spine1/Spine2/ToeBase, `mixamorig:` fingers) |

Main-roster samples: BANNON_rigged/VIPER/TITAN/JAGER = family A verbatim
(`mixamorig:Hips … mixamorig:RightHandPinky3`, same 58 names, same order).
GOLEM_rigged/KAGE_rigged = family B verbatim (22 plain names above).
ATLAS_VANCE_rigged = the only true 2K26 body in the pack: 175 joints
(`vector, J_Root, J_Dock, J_Opponent, J_Cam_Offset, J_FootIK_R/L, J_Hips, J_Spine1,
J_Spine2, J_Chest, J_Neck, J_Head, J_Jaw, teeth/tongue/eyes, J_Clavicle_L,
J_Shoulder_L, J_Elbow_L, J_Wrist_L, J_IndexF0_L…`, `H_*` helper/twist/jiggle bones).

### Flags (missing / odd skeletons)

1. **8 unrigged, 4 of them still wired in code:** `BANNON.glb`, `BANNON_muscular.glb`,
   `BANNON_muscular_rigready.glb` are listed in the model picker labelled
   "(static — display only)" (lines 19085–19087) — honest. But `MAIME.glb` is listed
   as **"MAIME · Canon (rigready)"** (line 18931) while it has 0 joints / 0 skins:
   it is 15 part-meshes on procedural nodes (`world, pelvis, chest, head, shL…ftR`),
   same construction as BANNON.glb. "Rigready" ≠ rigged; picking it cannot play clips.
2. **`SOMBRA_NEGRA.glb`: 20.7 MB, 0 joints, 0 code references** (Sketchfab export,
   22 meshes). Dead weight — second-largest file in the pack, unusable as a fighter.
   `CODY_gear.glb` (1.8 MB), `ONYX.glb`, `ONYX_corset.glb` likewise unrigged + unreferenced
   (their `_skinned`/`_repaired` twins are the wired ones).
3. **`STICKUP_HQ.glb`: 81.8 MB** family-A — 43% of the whole models folder (190 MB)
   for one attire; referenced 3×. Phone-load risk; `STICKUP_v3.glb` (868 KB, same
   58-joint set) is packed but referenced 0×.
4. **15 packed top-level GLBs referenced 0× in code** (superseded pre-repair twins:
   CIPHER_rigged, ECHO, EDWIN_KENNEDY, EL_TORO_DE_ORO, MASTER_SENSEI(+rose),
   ONYX(+corset, street), PABLO(+blackreign, goldenbull), CODY_gear, SOMBRA_NEGRA,
   STICKUP_v3). Pack carries both generations; code wires the `_repaired` one.
5. **`bone_10…19` unnamed chains** on all 69 family-A models: 3-bone chains hanging
   off each Hand, alongside the full named finger set. No clip track or bridge entry
   can address them by name; whatever they skin (extra finger/thumb?) is unposeable
   by name and invisible to the resolver. CIPHER 52-joint pair proves the roster
   works without them. Name them or strip them at export.
6. **`BANNON_muscular_rig28.glb` has 58 joints, not 28** — filename lies; code
   comments also still say "our 28-joint rigs" (line ~19785). No 28-joint model exists.
7. **Family B (22-joint) has no fingers** — GOLEM/KAGE/etc. can never close a grip,
   fist, or claw no matter what grip code lands; and 22 primitives/model.
8. **wrestler_base / EDWIN_unchained missing Spine1 (+ToeBase)** — bridge maps
   Spine→spineMid etc. by candidate list; these two get a shorter spine chain than
   every clip expects. Verify on screen before wiring either as a fighter
   (wrestler_base refs=1, EDWIN_unchained refs=2).

## 2. Retarget bridge state (in BANNON_v150.html)

Bridge rule (source bone names kept, mapping in middle) **holds in code** — three
separate bridges, one per motion source:

1. **Procedural puppet → GLB bones:** `BONE_MAP_EXACT` (19 rows, line 19797) +
   substring `BONE_MAP` + `BONE_MAP_OVERRIDES` (jin/chunli). Candidate lists span
   all families in one row, e.g. left upper arm =
   `['mixamorigLeftArm','LeftArm','upperarm_l','UpperArm_L','J_Shoulder_L'] → shL→elL`;
   2K spine `J_Spine1→Spine, J_Spine2→Spine1, J_Chest→Spine2`. Pass 1 exact-normalised,
   pass 2 substring fill. This is the bridge that poses families A/B/D from the puppet.
2. **Name normaliser:** `window.__normBoneKey` / `__buildBoneNorm` / `__boneOf`
   (lines 19696–19795): lowercase, strip non-alphanumerics, `mixamorig\d+` prefix,
   prefix-strip aliases (`mixamorig|bip01|armature|root|rig|j|c|def|org|mch`),
   cross-convention aliases `_XCONV` (chest→spine2, pelvis→hips, shl→leftarm…),
   memoised incl. negative hits. One resolver for the whole engine — good.
3. **2K26 clips → 2K bodies (native, no retarget):** `BANNON_K26` (line 185442)
   binds clip tracks by **FNV-1a-64 hash of joint name** directly to same-named
   bones; skips `J_Opponent/J_Dock/J_anim_origin/J_Cam*`. Only bodies flagged
   `rig2k` at bind are touched — in this pack that is ATLAS_VANCE alone.
   `BANNON_CLIPS2K26` (line 154237) explicitly does **not** retarget:
   `toBannonClip()` returns `{ok:false, reason:'retarget-pending'}`.
   So 2K26 motion never reaches family A/B bodies except via the puppet bridge.

**ANIMFIX:** present, injected brick lines 188252–188940, canonical
`tools/retarget/bricks/BANNON_ANIMFIX.js`. Header comment says v1.0.0 but
`VERSION='1.4.0'` — **v1.4 ACTION is in this file**: opt-in
(`window.ANIMFIX_ACTION===true`, default OFF), plays baked 2K26 clip natively on
`rig2k` bodies in `attack`, locked to engine attackPhase; measured in-comment
native share 8%→20%, DE-POP clamps 5→10/frame. Also v1.2 REACT + v1.3
climb/rope-rebound/root-strip, DE-POP, ground, foot-IK, anti-sink, clip-rebase.
Kill switches per feature. **No v1.5, no `roleList`, no `ROLEMAP` string anywhere
in the file (0 hits)** — the 451-clip role map exists here only as baked-in
`REACT` hash lists (13 roles, 38 hashes; comment cites
`assets/moves/2k26/role-map.json` as source). If #631 carries v1.5+roleList,
landing it over this file is a straight overwrite collision on the same brick:
**LOCAL-CODE-ONLY flag — PR contents not verified from here.**

**PAIR brick:** `BANNON_PAIR_STAGING` v1.0.0, placement-only (reads `_staging`,
solver→glTF yaw, ring placement, root-track yaw fix). **It appears twice in the
dist** (lines ~94038 and ~130168; idempotent guard makes the 2nd copy inert —
same duplication pattern as PERF_BOOT/ARENA_2K26 ×3). Known gap stated in-code:
live-match receiver dock (`dockReceiver`, K26_COMBAT) places at attacker+facing×0.62 m
and ignores `off.angle`, so staged pair offsets (receiver behind/left) cannot be
expressed in a live match; fix is in canonical `BANNON_K26_COMBAT.js`, not this file.
`BANNON_K26_COMBAT` itself is present (line 156723) with `__RECV` receiver tracks.

### Clip loading paths + coverage gap

| path | loader | what | packed locally |
|---|---|---|---|
| `assets/moves/clips/<KEY>.json` / `.json.jgz` | STUDIO clip loader (lines 1945, 97930, 156018) | Mixamo/studio captures; code comments cite **973 clips / 257 MB JSON**, 285 resident in one measured match, 290 MDickie-convention, 150 `K26_*` jgz-only strike/grapple clips; 311 unique `K26_*` names referenced in code | **0** |
| `assets/moves/2k26/clips-animit/<HASH>.json` | `BANNON_K26.load` (line 185444) + `BANNON_CLIPS2K26` manifest | decoded AnimIT clips by 16-hex hash; comment: 97 clips landed (PR #231) + 451 non-move clips behind role-map; ANIMFIX alone hardcodes 48 hashes (idle/stance/walk/jog/run/getup×4/REACT) | **0** |
| `assets/moves/2k26/pairs-animit/<pairId>.json` | `BANNON_PAIR_STAGING.loadPair` | paired-move files w/ `_staging`; in-code note: dir 404'd on origin main at authoring (2026-11-26), soft-fails to null | **0** |
| ~25 `assets/moves/*.json` manifests/maps (moveset_schema ×20 refs, fbx_move_map, pin/tag/roster/combat maps, role-map.json…) | various | move→clip linkage (8,167 moves cited) | **0** |

Model-side gap for scale: code references **718 unique `assets/models/**.glb`**;
pack holds 121, of which 79 are referenced → **639 referenced models not packed**
(419× `2k26/`, 111× `2k19/`, rest wk/koc/2k2x/props). All 77 referenced top-level
models **are** packed (0 missing) — the wired canon roster is complete locally;
the 2K library is not.

## 3. Grip / contact IK state

- **Finger curl exists, wrong body:** `_fistCurlL/R` (line 37012) lerps to 1.0 fist /
  0.65 claw / −0.35 splay and poses `seg.fingersL/R` + thumbs — the **procedural
  puppet's** finger segment meshes. It never touches GLB bones
  (`mixamorig:*HandIndex*` etc. appear only in name lists, never posed by grip code).
  On a GLB fighter the visible hands are the model's; the curling fingers are the
  hidden puppet's. **That is the 0/2,828 grip.**
- **Dead state names:** claw curl triggers on `state==='grapple' || 'clinch'` —
  each string occurs exactly once in the file (that line); engine states are
  `grab`/`grabbed`/`deliver` (30/27/4 assignments). Even the puppet never claws.
- **Grab-hold is bookkeeping, not IK:** `BANNON_WH_GRABHOLD` v1.0.0-wh9c3461db
  (line 61675) = per-hand grip strength/drain/struggle/throw impulse; its own
  comment: "a broken grip is ADVISORY — the engine's stepGrapple _gripStrain still
  decides". No hand placement on the opponent.
- **Limb IK that does exist:** `Fighter.prototype.solveLimbIK` (line 6629) two-bone
  IK arms+legs with blended pole vectors (puppet joints `shL/elL/haL…`), hinge-limit
  wrapper (line 37364), ANIMFIX foot-IK lock, FABRIK/CCDIK bricks present
  (14/14 hits) for other chains, Brick 91 weapon-grip = lerp puppet hand joints
  0.85 toward fixed weapon-local offsets (not a solve, not opponent contact).
- **Contact IK (hand→opponent body part, suplex grip placement): NOT BUILT.**
  No solver, no target registry, no grip-point data in code. Suplex (341 hits) is
  move data + pair staging + dock offsets, not contact solving.

## 4. Top fixes, priority-ordered

1. **Pose GLB finger bones from grip state** (family A/D have 30 finger bones):
   drive `mixamorig:*Hand{Thumb,Index,Middle,Ring,Pinky}{1,2,3}` curl from
   grab/grabbed/deliver/attack in the model-pose pass; fix the dead
   `grapple`/`clinch` state names. Small, closes the 0/2,828 grip on 69 models.
   Family B (GOLEM/KAGE…) needs fingers added at source or accepts mitten hands.
2. **Pack the clips or stop claiming them:** ship `assets/moves/clips/` (jgz set),
   `2k26/clips-animit/` (at minimum ANIMFIX's 48 hashes + K26_COMBAT set) and
   `pairs-animit/` with the game, or the pack build is puppet-only. Verify
   pairs-animit actually landed (in-code 404 note is from 2026-11-26).
3. **Resolve ANIMFIX v1.4 (here, ACTION opt-in) vs v1.5/roleList (#631) before
   either lands** — same canonical brick file; decide whether roleList replaces
   the baked REACT hashes, then re-inject once. Don't merge both. [LOCAL-CODE-ONLY]
4. **Contact IK for grapples:** hand-target registry on receiver (grip points per
   grapple position) + two-bone solve on the attacker's arm chain in model space,
   fed by pair `_staging`/J_Opponent where available. This is the suplex fix;
   dockReceiver `off.angle` (pair staging gap) is its prerequisite in live matches.
5. **Clean the pack:** drop or rig SOMBRA_NEGRA (20.7 MB unrigged/unreferenced),
   CODY_gear/ONYX/ONYX_corset statics, 15 unreferenced pre-repair twins; compress
   or swap STICKUP_HQ (81.8 MB) for STICKUP_v3; relabel MAIME.glb "rigready"→static
   in the picker; rename `rig28` file + stale "28-joint" comments.
6. **Name or strip `bone_10…19`** in the family-A export template so every joint
   is addressable by the bridge (source-floor: if they skin real geometry, name
   them `mixamorig:*HandExtra*` and keep them).
7. **De-duplicate the dist:** PAIR_STAGING ×2, ARENA_2K26 ×3, PERF_BOOT ×2 —
   guards make extras inert but bloat/confuse; fix at build/inject step, and
   reconcile filename v150 vs in-code v160.

## Local-code-only flags

- PR #628/#631 contents, 451-clip role-map file, and repo state: **not inspected**;
  statements above are from this HTML + pack only. `roleList`/`ROLEMAP` absent here.
- Clip counts (973 / 97 / 451 / 150 K26_*) are code-comment claims, not verified
  against any clip directory — none exists locally to count.
- Grip 0/2,828 figure taken as given; mechanism (puppet-only curl + dead states)
  verified in code, frame count not re-measured.
- Skeleton quality beyond counts/names (weights, bind pose, scale) not audited;
  code itself notes a TARZANIAN_DEVIL skeleton/mesh scale mismatch handled at load.
