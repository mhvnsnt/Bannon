# LYRA → WEB GAME SCOPING (lane e, 2026-11-22 ~06:05 EST)

**Verdict in one line:** No Lyra code or data can be dropped into the web game — zero files are
directly usable. But Lyra's *designs* are locally readable right now (5.8-native C++ source,
5.1 MB, already on disk), and six of its patterns are worth re-implementing in JS. Everything
else lives only in the UE5 track, which is still disk-blocked.

**Status of this lane:** scoping only. No code written, no PR opened.

---

## 1. SURVEY — what Lyra material actually exists, and where

### 1a. Lyra CODE, UE 5.8-native, already on local disk (the big find)

`~/workspace/unreal-engine/UnrealEngine/Samples/Games/Lyra/` — **5.1 MB, 863 files,
707 .cpp/.h, 0 .uasset, 0 .umap.** This is the Lyra source shipped inside the UE 5.8.2
engine tree — code only, no content. It is Lyra matched to the engine version the UE5 lane
is building (5.8.2), so the "Lyra 5.3 → 5.8 upgrade" problem applies to CONTENT only,
not to this code.

| Path | Size | Contents |
|---|---|---|
| `Source/LyraGame/` | 1.7 MB | 472 C++ files: AbilitySystem 51, UI 79, Settings 41, System 27, Teams 22, GameModes 20, Feedback 19, Interaction 17, Weapons 16, Player 16, Inventory 16, GameFeatures 16, Character 16, Input 14, Equipment 12, Camera 12, Cosmetics 11, Messages 9, Tests 7, Performance 6, Hotfix 6, Development 6, Replays 4, Audio 4, Physics 3, Animation **2** |
| `Plugins/` | 1.1 MB | 16 plugins incl. GameFeatures (ShooterCore/ShooterMaps/ShooterExplorer/ShooterTests/TopDownArena), CommonGame, CommonLoadingScreen, CommonUser, GameSettings, GameSubtitles, GameplayMessageRouter, ModularGameplayActors, UIExtension, AsyncMixin, LyraExampleContent, LyraExtTool, PocketWorlds, GreenRoom, RedRoom |
| `Config/` | 148 KB | DefaultGameplayTags.ini (102 gameplay tags), DefaultInput.ini, DefaultEngine/Game.ini, etc. |
| `Lyra.uproject` | — | 86 enabled plugins. **ContextualAnimation: ENABLED. AnimationWarping: ENABLED. GameplayAbilities, CommonUI, GameplayMessageRouter, ModularGameplay, EnhancedInput: all enabled.** ControlRig / MotionWarping / IKRig / FullBodyIK: NOT in the .uproject list (engine-level or absent). |

### 1b. Lyra FULL project (code + content), UE 5.3, in Mars's GitHub

`mhvnsnt/Lyra`, branch `main` @ `6ad14d622459aefe88c64bec9f6c0f66b7bbf3f5`
(2026-10-27). **1,576,150 KB (~1.5 GB), 16,218 tree entries: 8,606 .uasset,
340 .cpp, 341 .h, 16 .umap. EngineAssociation 5.3.** 7 branches
(main, add-working-method, anti-clobber-laws, docs/no-data-loss-rules,
docs/premade-parts-first, docs/sourcing-rule, law/anti-clobber-20261017).
Verified by recursive tree API 2026-11-22 (not truncated). **NOTE: the repo is
PUBLIC (`private:false`)** — LYRA_ACCESS.md said to keep it private; it is not.
Not this lane's call to change, but the coordinator should know.

This is the repo the standalone Lyra clone came from. That local clone was
**deleted 2026-11-20 to free disk** (PROGRESS.md) and is re-cloned at UE5
milestone 5 — but only its CONTENT is missing locally; its code is already here
in the 5.8 engine copy (§1a).

Upstream `EpicGames/LyraStarterGame` is NOT reachable (M0b check: "Repository not
found" — Mars's GitHub account isn't Epic-linked for it). No 5.8 Lyra upstream
exists for us; the 5.3 → 5.8 content upgrade path stands.

### 1c. Bannon repo (mhvnsnt/Bannon) — Lyra is DOCS ONLY, both branches

- `muse/web-upgrade` head: `4f7b0cd9e11bb8f8fc6095331fa947822669d0a7` (2026-11-22
  11:00 UTC, merge #319; moved twice during this lane: d618345b → 79794308 →
  4f7b0cd9). `main` head: `a27baf73` (unchanged).
  Line numbers in §1e/§3 were measured at 79794308 (the combat lane's fresh
  fetch, blob size verified); the #286/#317/#318/#319 merges since then do not
  change any structural finding below.
- Lyra paths found (contents API + per-dir recursive tree, all non-truncated):
  `docs/LYRA_ACCESS.md`, `docs/LYRA_BASE.md`, `docs/LYRA_EXPERIENCES_MDICKIE.md`,
  `docs/LYRA_MAP.md`, root `BANNON_LYRA_FULL_INTEGRATION_MATRIX.md`. **Identical
  set on both branches.**
- **Zero Lyra paths** in `unreal/`, `native/`, `src/`, `scripts/`, `arcade/`,
  `app/` on web-upgrade, and in `unreal/`, `native/`, `src/` on main. No Lyra
  code, no Lyra data, no Lyra symbols referenced anywhere in Bannon's code.
  (Whole-tree grep is impossible — the recursive tree API truncates at ~53k of
  ~73k entries — but every code directory was checked individually.)
- Prior scoping (UE-track, not web): `LYRA_ADAPTATION.md` v0.1 draft
  (`~/workspace/unreal-engine/LYRA_ADAPTATION.md`, M5 deliverable) and the
  measured `BANNON_LYRA_FULL_INTEGRATION_MATRIX.md`. Both classify Lyra for the
  UE build; neither scopes it against the web game. This lane does not redo
  their UE classification — it reuses it where it holds.

### 1d. western-heart repo — NO Lyra anywhere

`mhvnsnt/western-heart`, main, 24,872,461 KB (~24 GB), public. Every top-level
subtree checked by recursive tree API (game/, tools/, docs/, anims/, assets/,
arenas/, customization/, lab/, moveset-library/, packages/, promo/, proof/,
prototype/, roster/, shared/, stages/, test/, .github/, and all 43 teardown/
subdirs): **zero paths matching "lyra", all checks non-truncated.** Nothing to
pull from here.

### 1e. The web game, as it stands today (grounding for §2)

`BANNON_v150.src.html` on web-upgrade: **6,181,906 bytes, 92,424 lines**
(build via `scripts/build_web.cjs` → `BANNON_v150.html`, 6,699,639 B).
Measured from the combat lane's fresh fetch
(`~/workspace/bannon-working-game/combat/fetch/BANNON_v150.src.html`):

- `class Fighter` L4125; `Fighter.prototype.update` L5044; BPHYS/Rapier physics;
  moveset JSON (197 hits); stamina (408), momentum (192), grapple (614),
  pin (1,194) systems all present and working.
- Move dispatch is **ad-hoc functions, no unified layer**: `playerAttack`
  L15025, `stepGrapple` L15898, `physStrike` L15925, `onMove` L19844,
  `getMoves` L3660, `equippedMoves` L14937, `endPin` L20162.
- Input: **one keydown handler** (L19433) + keyup (L19483) + touch. No input
  config data, no remapping, **no gamepad support at all** (0 hits).
- Camera: no camera-mode system (0 `cameraMode`/`CAMERA_MODE`); FREECAM exists.
- Match flow: `matchType` variable only (23 hits); no GameMode/Experience
  architecture (0 `gameMode`/`GameMode`).
- HUD exists in DOM (112 hits) + `announce()` (138 calls).
- **Zero ability system** (0 `Ability`), **zero GAS** (the 6 "GAS" hits are
  "gassed" stamina), **zero Lyra** (the 1 "lyra" hit is inside a base64 font
  blob). Nothing Lyra has ever touched this file.
- `src/modules/` (web-upgrade) already holds real modules the plan builds on:
  `BANNON_PPP_ANIM.js` (58,635 B), `BANNON_WEAPONS_2K.js` (37,933 B),
  `BANNON_PPP_FIGHT.js`, `BANNON_WH_GRABHOLD.js`, `BANNON_CHRONOGRAPPLE.js`,
  perf modules, etc.

---

## 2. SYSTEM-BY-SYSTEM ASSESSMENT

Rule for every row: UE5 C++/Blueprints do not run in a browser. "Portable" below
means the *design pattern* and/or *string data* (tag names, data shapes) can be
re-implemented in JS. No Lyra file can be copied into the web game as-is.

### 2.1 Gameplay Ability System (GAS) — abilities, effects, tags, attributes
**Lyra source:** `Source/LyraGame/AbilitySystem/` (51 files):
`LyraAbilitySet.h` (grants abilities/effects/attribute sets as one data asset),
`Abilities/LyraGameplayAbility.h` (CanActivate/Activate/End + CheckCost/ApplyCost
+ AdditionalCosts), `Attributes/LyraHealthSet.h` (Health/MaxHealth/Healing/Damage
+ OnHealthChanged/OnOutOfHealth events), `Attributes/LyraCombatSet.h`
(BaseDamage/BaseHeal), `LyraAbilityTagRelationshipMapping.h`,
`Config/DefaultGameplayTags.ini` (102 tags, e.g. `Ability.Type.Action.*`).

- **(a) Design adaptable: YES — highest-value adaptation.** The pattern is:
  every move is an ability spec `{inputTag, cost, cooldown, canActivate(state),
  activate(fighter, target), end/cancel}`; a fighter's granted set is data
  (Lyra's AbilitySet ≈ the web game's moveset JSON, with cost/cooldown/tags
  fields added); attributes are observable values with change events (health →
  stamina/limb-damage/momentum). Concretely: new `src/modules/BANNON_ABILITY.js`
  (~400–600 lines) holding the ability registry + activation pipeline, called
  from `Fighter.prototype.update` (L5044); `playerAttack`/`stepGrapple`/
  `physStrike` become ability activations instead of ad-hoc entry points;
  moveset JSON gains `cost`/`cooldown`/`tags` fields. This unifies the five
  scattered move paths the web game already has.
- **(b) Code portable: NO.** `UGameplayAbility`/`UAbilitySystemComponent` are UE
  engine classes; Lyra's classes inherit them. Portable: the tag-vocabulary
  strings, the AbilitySet data shape, the cost/cooldown/check-then-commit
  sequence. **Constraint (banked owner law, LYRA_MAP.md): GAS is IN for God
  Within, OUT of the cross-engine combat laws** — the web ability layer must
  CALL the existing physics/move functions, never reimplement combat maths.
- **(c) UE5-only? No.** The design comes over now; only the engine GAS classes
  stay in UE.
- **Verdict: ADAPTABLE-NOW (design re-implementation).**

### 2.2 Combat framework — weapons, interaction, inventory/equipment
**Lyra source:** `Weapons/` (16), `Interaction/` (17: `InteractionOption.h`
`{Text, SubText, duration}`, `InteractionQuery.h`, `IInteractableTarget.h`),
`Inventory/` (16: `LyraInventoryItemDefinition.h`, `InventoryFragment_*.h`),
`Equipment/` (12).

- **Weapons: NOT-APPLICABLE.** Lyra's are shooter weapons (hitscan/projectile,
  ammo, recoil). Bannon already has the better model: measured melee weapons
  (`native/include/bannon_weapon.h`, `src/modules/BANNON_WEAPONS_2K.js`). Both
  prior docs agree: PRESERVE_AS_BANNON.
- **Interaction pattern: ADAPTABLE-NOW (small).** The uniform
  prompt-plus-hold-to-interact shape (`{text, subtext, holdDuration}`) fits
  ropes/turnbuckle/ladder/apron/casket interactions the web game handles
  ad-hoc. ~120 lines in a new module or folded into the ability layer.
- **Inventory fragments: ADAPTABLE-NOW (low priority).** Item-definition +
  fragment composition (equippable / pickup icon / set-stats) is a clean shape
  for carried weapons + under-ring props — but the web game already has
  `BANNON_WEAPONS_2K.js` + `BANNON_WH_PROPS.js`. A refactor nicety, not a gap.
- **ContextualAnimation (two-actor sync): NEEDS-UE5-TRACK.** It is the single
  best Lyra match for grapples conceptually (roles, contact anchors, sync
  points) — but it is a UE engine plugin whose scenes are .uasset, and **Lyra
  ships ZERO scenes using it** (LYRA_MAP.md: "capability probed, not
  configured"). The web grapple code (`stepGrapple`, grapple positions) already
  implements the same contract by hand. Nothing new comes over except the
  vocabulary.

### 2.3 Movement component
**Lyra source:** `Character/LyraCharacterMovementComponent.h` — a thin override
of UE's `UCharacterMovementComponent` (`SimulateMovement`, `GetDeltaRotation`,
`GetMaxSpeed`, `CanAttemptJump`). The real movement is UE's capsule movement
component + networking + root motion.

- **(a) Design adaptable: barely.** Portable ideas are ~10 lines each: max speed
  as a function of state (exhausted/hurt/carrying), rotation-rate control, jump
  gating. The web game moves Rapier rigid bodies under BPHYS — a different
  physics authority; there is no movement component to swap in.
- **(b) Code portable: NO.** `UCharacterMovementComponent` is engine code.
- **(c) The locomotion QUALITY (distance matching, foot IK, turn-in-place,
  starts/stops/pivots) lives in Lyra's animation Blueprints + Control Rigs —
  .uasset content, UE-only, and NOT in the local code-only copy.** It exists
  only in mhvnsnt/Lyra 5.3 Content. The web game has its own animation system
  (`BANNON_PPP_ANIM.js`) and its own foot-IK work (measured 10% engagement,
  LYRA_MAP.md) — Lyra's foot plant is a reference for the UE track, not a web
  import.
- **Verdict: NEEDS-UE5-TRACK for the real locomotion stack; the speed-by-state
  idea is ADAPTABLE-NOW but trivial.**

### 2.4 Animation blueprints / montages / linked anim layers
**Lyra source:** C++ is 2 files (`LyraAnimInstance.h/.cpp`) — the behaviour is
31 animation Blueprints + Control Rigs + IK rigs in Content, present ONLY in
mhvnsnt/Lyra 5.3: `ABP_Mannequin_Base`, `ABP_ItemAnimLayersBase` + 12 per-item
layer ABPs, `CR_Mannequin_FootPlant`, `CR_Mannequin_Body`,
`CR_Mannequin_Procedural`, `IK_Mannequin`. Local 5.8 copy: 0 .uasset.

- **(a) Design adaptable: YES, one pattern — linked anim layers.** One base
  graph with SWAPPABLE layers per context. Re-axis from held-weapon to
  wrestling-state: standing / grapple / ground / rope / apron / carry. The web
  game has the clip data (`clip-catalog.json` 2.0 MB, `adefs-catalog.json`
  1.4 MB, combat lane fetch); what it lacks is the layer-selection table.
  Concretely: a state → clip-set + blend-rule table inside
  `BANNON_PPP_ANIM.js` (~150 lines). **Motion Warping / AnimationWarping**
  (enabled in 5.8 Lyra) contributes one more design idea: warp root motion so
  a move lands on a moving target — implementable in JS as a small
  target-snapping helper inside `stepGrapple`, not a port.
- **(b) Code/data portable: NO.** ABPs, Control Rigs, montages are UE 5.3
  binary .uasset under the EULA. They cannot run in Three.js, no tool in reach
  converts them to glTF clips, and per LYRA_MAP.md's licence note they are not
  liftable into the web build.
- **Verdict: ADAPTABLE-NOW as a design pattern only; all content
  NEEDS-UE5-TRACK (and a 5.3 → 5.8 content upgrade).**

### 2.5 Input / config (Enhanced Input)
**Lyra source:** `Input/` (14 files): `LyraInputConfig.h` (data asset:
`NativeInputActions` + `AbilityInputActions`, each `{InputAction, InputTag}`;
`FindNativeInputActionForTag` / `FindAbilityInputActionForTag`),
`LyraPlayerMappableKeyProfile.h` (remapping), `Config/DefaultInput.ini`.

- **(a) Design adaptable: YES — second-highest value.** Input-as-data: a config
  object `{id, keys[], touchButton, gamepadButton, inputTag}` + a binding layer
  that routes input tags to the ability layer (§2.1). Replaces/augments the
  single keydown handler (L19433), adds remapping, and is the natural place
  gamepad support lands (currently zero). Concretely: new
  `src/modules/BANNON_INPUT_CONFIG.js` (~300 lines).
- **(b) Code portable: NO.** Enhanced Input is UE. Portable: the tag strings
  and the native-vs-ability action split.
- **Verdict: ADAPTABLE-NOW (design re-implementation).**

### 2.6 UI / HUD patterns (CommonUI / CommonGame / UIExtension)
**Lyra source:** `UI/` (79 files — largest subsystem) + plugins CommonUI,
CommonGame, UIExtension, CommonLoadingScreen.

- **(a) Design adaptable: PARTIALLY, low priority.** Portable patterns: a
  widget/layer stack with input priority + focus handling, HUD layout as data.
  The web HUD already exists in DOM; Lyra adds structure, not capability. The
  web game's UI reference is the 2K26 UI/HUD (PR #170 brick), not Lyra's
  shooter HUD — killfeed/crosshair/ammo do NOT survive (LYRA_ADAPTATION.md).
  A modest refactor of the existing HUD into a layer stack (~200 lines).
- **(b) Code portable: NO.** C++ + UMG widgets.
- **Verdict: ADAPTABLE-NOW (structure only, low priority); most of Lyra's UI
  is NOT-APPLICABLE.**

### 2.7 GameFeatures / Experiences + GameModes
**Lyra source:** `GameModes/` (20 files): `LyraExperienceDefinition.h` (data
asset: `GameFeaturesToEnable`, `DefaultPawnData`, `ActionSets`),
`LyraExperienceActionSet.h`, `LyraGameMode.h`; `GameFeatures/` (16 files);
plugins ShooterCore/ShooterMaps/TopDownArena.

- **(a) Design adaptable: YES.** Experience = a match-type/mode as a DATA
  object (ruleset + win conditions + arena + roster slice + pawn data). The web
  game has a bare `matchType` variable with branching; turning each match type
  into an Experience-like definition is a real, useful refactor. Concretely:
  new `data/match_experiences.json` (or JS module) + a loader, ~200 lines.
- **(b) Code portable: NO.** GameFeatures are UE plugins with their own
  Content; the plugin-loading mechanism has no web analogue (web loads JS
  modules; the analogue is a module registry / dynamic import). ShooterCore
  etc. are shooter features with nothing to take.
- **Verdict: ADAPTABLE-NOW (Experience-as-data pattern); the plugin system
  itself NOT-APPLICABLE.**

### 2.8 Teams
**Lyra source:** `Teams/` (22 files): `LyraTeamAgentInterface.h`,
`LyraTeamCreationComponent.h`, `LyraTeamDisplayAsset.h`.

- **Design adaptable: YES, small.** Team membership as an interface + creation
  component + display (colors). Web: a team field on Fighter + team-aware
  targeting/heat for tag matches and stables. ~100 lines.
- **Verdict: ADAPTABLE-NOW (small).**

### 2.9 Messages / event bus + feedback cues
**Lyra source:** `Messages/` (9 files) + plugin `GameplayMessageRouter`;
`Feedback/` (19 files, GameplayCue-driven hit feedback).

- **Design adaptable: YES, tiny.** A tag-routed publish/subscribe event bus
  (move calls, crowd reactions, Shot Caller spot progress, commentary
  triggers) replacing direct calls scattered around `announce()`. ~100 lines.
  GameplayCues fold in as "event → cosmetic feedback" handlers on the same bus.
- **Verdict: ADAPTABLE-NOW (tiny).**

### 2.10 The rest — not applicable to the web game
| Lyra subsystem | Why not |
|---|---|
| Settings (41 files) | Generic UE settings scaffolding; web has its own settings. |
| System (27 files) | Asset manager + engine glue; no web analogue. |
| Performance (6 files) | Web already has perf_boot/perf_frame/perf_match modules. |
| Audio (4 files) | Thin; web audio is its own system (NativeAudioBridge, audio_chunker). |
| Cosmetics (11 files) | Attire-swap pattern already mirrored (`BANNON_MHERO_CUSTOMIZE.js`, appearance UI). |
| Physics (3 files) | Only `PhysicalMaterialWithTags` + collision channels — Lyra brings essentially NO physics. Bannon's laws (native/ + BPHYS) are unchallenged. |
| Replays (4 files) | UE replay system; web has no replay scope yet. |
| Hotfix (6 files) | Live-service hotfixing; not applicable. |
| Online / Steam / EOS / PlayFab | Single-device first; GGPO already in native/. |
| LyraExampleContent / PocketWorlds | Sample content; excluded per working method. |

---

## 3. ADAPTATION PLAN — what CAN come over, in order

Each step is a fresh JS implementation of a Lyra design pattern. Nothing here
copies Lyra code. All web targets are on `muse/web-upgrade` (head 4f7b0cd9 at
end of this lane; line numbers measured at 79794308).

| # | Step | Web target | Lyra source (exact path, local 5.8 copy unless noted) | Size | Verdict |
|---|---|---|---|---|---|
| 1 | **Ability layer** — moves as ability specs (inputTag, stamina cost, cooldown, canActivate/activate/end); moveset JSON gains cost/cooldown/tags; Fighter gets an ability component called from update | NEW `src/modules/BANNON_ABILITY.js`; wires into `BANNON_v150.src.html` `Fighter.prototype.update` L5044, `playerAttack` L15025, `stepGrapple` L15898, `physStrike` L15925; `data/` moveset JSON | `Source/LyraGame/AbilitySystem/LyraAbilitySet.h`, `AbilitySystem/Abilities/LyraGameplayAbility.h`, `AbilitySystem/Attributes/LyraHealthSet.h`, `LyraCombatSet.h`, `Config/DefaultGameplayTags.ini` | ~400–600 lines JS + data fields | **ADAPTABLE-NOW** — unifies 5 scattered move paths; design only, no engine classes |
| 2 | **Input config** — input-as-data (keys/touch/gamepad → inputTag), remapping profiles, tag→ability routing | NEW `src/modules/BANNON_INPUT_CONFIG.js`; augments keydown handler L19433 | `Source/LyraGame/Input/LyraInputConfig.h`, `LyraPlayerMappableKeyProfile.h`, `Config/DefaultInput.ini` | ~300 lines | **ADAPTABLE-NOW** — web has no input config and zero gamepad support |
| 3 | **Message bus** — tag-routed pub/sub for move calls, crowd, commentary, Shot Caller progress; GameplayCue-style feedback handlers | NEW small module or fold into step 1 | `Plugins/GameplayMessageRouter/`, `Source/LyraGame/Messages/`, `Feedback/` | ~100 lines | **ADAPTABLE-NOW** — tiny, decouples announce() call sites |
| 4 | **Experience-as-data** — each match type becomes a data definition (rules, win conditions, arena, roster slice) | NEW `data/match_experiences.json` (+ loader); replaces bare `matchType` branching | `Source/LyraGame/GameModes/LyraExperienceDefinition.h`, `LyraExperienceActionSet.h` | ~200 lines + data | **ADAPTABLE-NOW** — match types are currently a bare variable |
| 5 | **Anim layer table** — state → clip-set + blend rules (standing/grapple/ground/rope/apron/carry); target-snapping helper in grapple (Motion Warping idea) | Extend `src/modules/BANNON_PPP_ANIM.js`; `stepGrapple` L15898 | Design from `mhvnsnt/Lyra` Content `ABP_ItemAnimLayersBase` + 12 layer ABPs (5.3, assets NOT portable); `LyraAnimInstance.h` | ~150 lines | **ADAPTABLE-NOW** — pattern only; the ABP/Control Rig assets stay in UE |
| 6 | **Camera-mode stack** — modes (broadcast/entrance/ringside/ref-cam) with penetration avoidance vs ring geometry | NEW camera-mode module; replaces ad-hoc camera code | `Source/LyraGame/Camera/LyraCameraMode.h`, `LyraCameraMode_ThirdPerson.h` (UpdatePreventPenetration) | ~250 lines | **ADAPTABLE-NOW** — web has no camera-mode system |
| 7 | **Interaction prompts** — uniform `{text, subtext, holdDuration}` prompts for ring interactions | NEW small module or fold into step 1 | `Source/LyraGame/Interaction/InteractionOption.h`, `InteractionQuery.h` | ~120 lines | **ADAPTABLE-NOW** — standardizes ad-hoc context actions |
| 8 | **Teams / stables** — team field on Fighter, team-aware targeting + shared heat | `class Fighter` L4125 + heat/momentum code | `Source/LyraGame/Teams/LyraTeamAgentInterface.h`, `LyraTeamCreationComponent.h` | ~100 lines | **ADAPTABLE-NOW** — small; tag matches need it |
| 9 | **Locomotion stack** — distance matching, foot IK, turn-in-place, starts/stops/pivots, ABPs, Control Rigs | — (UE only) | `mhvnsnt/Lyra` Content (5.3 .uasset: ABPs, `CR_Mannequin_FootPlant`, `IK_Mannequin`) | — | **NEEDS-UE5-TRACK** — content is UE binary assets; unblocked by M3 (disk) + M5 re-clone + 5.3→5.8 content upgrade |
| 10 | **ContextualAnimation two-actor scenes** — synchronised grapple/pin scenes | — (UE only) | UE plugin, enabled in Lyra 5.8; Lyra ships 0 scenes using it | — | **NEEDS-UE5-TRACK** — must be authored from nothing in-editor after M3/M5 |
| 11 | **GAS engine classes / GameFeatures plugin loading / CommonUI widgets / CharacterMovementComponent** | — | UE engine systems | — | **NOT-APPLICABLE** — web re-implements the design (steps 1–4), never the code |
| 12 | **Shooter weapons / Hotfix / Replays / Online / sample content** | — | `Weapons/`, `Hotfix/`, `Replays/`, Online, `LyraExampleContent`, `PocketWorlds` | — | **NOT-APPLICABLE** — shooter/live-service/sample systems; Bannon weapons already superior |

**Total web-side adaptation: ~1,600–2,000 lines of new JS + data, in 8 steps.**
Steps 1–2 are the substance (ability layer + input config); steps 3–8 are small
pattern adoptions. Dependency order: 1 → 2 (input tags route to abilities) →
3 (bus carries ability events) → 4–8 independent.

---

## 4. WHAT UNBLOCKS THE REST (UE5 track)

The honest split: the web game gets Lyra's *designs* (above). The *systems*
— GAS engine classes, the locomotion stack, ContextualAnimation scenes, the
GameFeature plugin architecture, CommonUI — live only in the UE5 track, and
that track is blocked on:

1. **Disk (the hard blocker).** M3 (editor build) needs **≥45 GB logical
   headroom** (`run-build-editor.sh`: `MIN_START_HEADROOM_KB=45000000`).
   Measured 2026-11-22 ~06:05 EST: workspace **140,746,646 KB ≈ 137.4 GiB**
   logical vs ~143 GiB quota → **~5.6 GiB headroom** (tighter than the ~8 GiB
   in the brief). No `UnrealEditor` binary exists; no build-loop log — M3 has
   never started. M2 is done (Makefile verified); M3 → M4 (Bannon compile) →
   M5 (Lyra re-clone + wiring + adaptation) → M6 (first scene) → M7 (PR).
2. **Lyra content re-clone at M5.** The standalone clone was deleted
   2026-11-20; re-clone from `mhvnsnt/Lyra` main 6ad14d62 (~1.5 GB, 5.3 +
   content). Only the CONTENT is missing locally — the 5.8 code is already here.
3. **Version decision (still open).** Lyra source 5.8 (engine copy) vs Lyra
   content 5.3 (mhvnsnt/Lyra) vs `Bannon.uproject` EngineAssociation 5.8.
   .uasset files upgrade 5.3 → 5.8 but "not always cleanly" (matrix FINDING 2).
   Someone must pick the target and do the content upgrade.
4. **Bannon ThirdParty submodules empty** (`unreal/ThirdParty/{JoltPhysics,
   GGPO,llama.cpp}`) — `git submodule update --init` needed before Bannon
   compiles (M4 flag; deliberately not done yet — it spends disk M3 needs).
5. **No upstream 5.8 Lyra.** EpicGames/LyraStarterGame unreachable; there is no
   5.8 Lyra with content to pull. The 5.3 → 5.8 upgrade path is the only one.

**One correction to the UE5 lane's record:** PROGRESS.md frames M5 as "Lyra
re-clone + wiring" as if all of Lyra were gone. The 5.8-native Lyra *code* never
left the disk — it is in the engine tree at
`UnrealEngine/Samples/Games/Lyra/` (5.1 MB). M5 needs the re-clone for
*content* (.uassets) only. The code survey for M5 can start now, at zero disk
cost, against the 5.8 copy.

---

## 5. DIRECTLY USABLE LYRA MATERIAL — the honest answer

**None.** No Lyra file in any repo can be dropped into the web game:
- .cpp/.h need a UE toolchain and engine classes; they do not compile to JS.
- .uasset/.umap are UE binary assets under the EULA; they do not run in
  Three.js and are not liftable into the web build (LYRA_MAP.md licence note).
- .ini configs are UE-format; only the tag *strings* carry over as vocabulary.

What IS directly usable as reference material, readable right now at zero disk
cost: the 5.8 Lyra C++ source (§1a) as the design reference for steps 1–8, the
tag vocabulary in `Config/DefaultGameplayTags.ini`, and the AbilitySet /
Experience data shapes. Everything web-side is a fresh JS implementation of a
Lyra pattern — which is also what Mars ordered ("adapted, not ported as-is").

---

## 6. SOURCES (all verified in this run unless noted)

- Local: `~/workspace/unreal-engine/UnrealEngine/Samples/Games/Lyra/` (counted:
  863 files, 707 .cpp/.h, 0 .uasset; .uproject plugin list read).
- Local: `~/workspace/unreal-engine/PROGRESS.md`, `LYRA_ADAPTATION.md`;
  `~/workspace/unreal-engine/Bannon/BANNON_LYRA_FULL_INTEGRATION_MATRIX.md`.
- Local: `~/workspace/bannon-wave3d/docs/LYRA_ACCESS.md`, `LYRA_BASE.md`,
  `LYRA_MAP.md` (in-repo docs; LYRA_MAP's 2026-09-04 mhvnsnt/Lyra counts
  re-verified by API below).
- GitHub API: `mhvnsnt/Lyra` (repo + branches + recursive tree: 16,218 entries,
  8,606 .uasset, 340 .cpp, 341 .h, 16 .umap; EngineAssociation 5.3; public).
- GitHub API: `mhvnsnt/Bannon` web-upgrade head 79794308 + main head a27baf73;
  Lyra paths in docs/ + root only; unreal/native/src/scripts/arcade/app clean.
- GitHub API: `mhvnsnt/western-heart` main — all top-level subtrees + all 43
  teardown/ subdirs, zero Lyra paths, all non-truncated.
- Web game: `~/workspace/bannon-working-game/combat/fetch/BANNON_v150.src.html`
  (fresh web-upgrade fetch by the combat lane; 6,181,906 B, 92,424 lines —
  matches the web-upgrade blob size exactly).
- Disk: `du --apparent-size -s ~/workspace` = 140,746,646 KB (2026-11-22
  ~06:05 EST). M3 gate from `~/workspace/unreal-engine/run-build-editor.sh`.
