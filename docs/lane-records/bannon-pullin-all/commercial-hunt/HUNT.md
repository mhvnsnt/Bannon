# Commercial / Industry-Standard Character Creation + Physics Hunt for Bannon

Lane: Phase 3 hunt under pull-in coordinator. Started 2026-11-21 ~19:36 EST.
Mars's order (2026-11-21 ~19:19): after pulling from our own repos, find other
commercial/industry-standard creation + physics stuff and pull it in too.
This lane is the HUNT ONLY (find + verify + report what's usable; pulling comes next).

Scope: Bannon is a 3D physics-sim wrestling game (web/Three.js + Rapier physics,
single-file brick engine). Needs: FULL character editing like WWE 2K26 + MDickie
Wrestling Empire (name, height, weight, face, body, hair, outfit — change a
character into a completely different person) + real physics (ragdoll, balance,
grappling, Euphoria-style active ragdoll).

Already in hand — DO NOT re-acquire, just noted here:
- Endorphin LE 2.7.1 + Morpheme Runtime 5.2 SDK (READ-ONLY reference, ~/workspace/bannon-weapons-physics/)
- 2K26 creation data (14,440 parts, CAS screens, body morphs)
- Daz Genesis access (Mars HAS it)

License policy: license FACTS only. Mars ordered 2026-11-21 that licensing never
blocks a pull — state facts, never write "never/banned" rules.

Verification policy: every find checked live (repo exists / link alive / release
metadata). No big downloads — verify by size/hash metadata where possible.
Local disk is tight.

---

## 1. Other games' creation suites (community-decoded data/tools/docs)

### 1a. SoulCalibur VI (Bandai Namco, UE4) — CAS modding + moveset bytecode decoded
- **What:** SCUFFLE (FottonSC/Scuffle) — open tool reading SC6 memory: player data
  addresses, movelist bytecode parser (JSON-defined command schemas, 3-byte value
  encoding), frame data, hitboxes. SC6 CAS mod scene is large (266 CAS item mods
  on DeviantArt StreetModders alone; Nexus/Steam mods swap CAS parts).
- **Where:** https://github.com/FottenSC/Scuffle (verify live below)
- **License fact:** community tool; game assets are Bandai Namco's.
- **Bannon fit:** MEDIUM. The moveset-bytecode decoder pattern (JSON command
  schemas → human-readable moves) is directly reusable for Bannon's pooled move
  library. CAS parts are UE4 assets — extractable via FModel/UModel, same
  pipeline as Tekken 8.
- **Pull difficulty:** MEDIUM (UE4 pak extraction is solved; SC6-specific CAS
  part formats need per-part work).

### 1b. Tekken 8 (Bandai Namco, UE5) — customization system fully documented
- **What:** CDDTreborn/Tekken-8-Resources — wiki documenting the full T8
  customization asset hierarchy: CS_ (Customize Set) → IP_ (Item Prefab) →
  BI (Base Item) / BCI (Base Character Item) / CI (Customize Item, incl. RGBA
  color system). Includes male/female base mesh .blend files, T8 Tools Blender
  addon (Blender 3.6–4.5 LTS), FModel extraction guides. UMIN's
  Polaris_TKDataModLoader adds NEW customize item slots (not just swaps).
- **Where:** https://github.com/CDDTreborn/Tekken-8-Resources ;
  https://github.com/umin135/Polaris_TKDataModLoader
- **License fact:** community docs/tools; game assets are Bandai Namco's.
- **Bannon fit:** HIGH. The CS→IP→BI/BCI/CI hierarchy is a proven
  industry-standard customization data model to copy for Bannon's own part
  system; base meshes are rigged male/female bodies usable as reference or
  donor geometry. T8's color/ID system maps to Bannon's attire coloring.
- **Pull difficulty:** LOW–MEDIUM (docs are complete; assets need UE5/FModel
  extraction from a T8 install).

### 1c. NBA 2K (2K Sports) — cyberface + body editing tooling, same engine family as WWE 2K
- **What:** Sigil 2K27 (Daex) — roster/asset editor, v1.7.0 released Nov 2026,
  free; Cyberface Port exports faces as a kit for Blender/Photoshop. VenueLab —
  IFF browser + live memory roster editor (height, wingspan, shoulder width,
  neck length, Face IDs). IFF Data Processing Tool — batch IFF parse/edit/repack
  for 2K25/2K26, edits hihead/appearance_info/mathnodes + translate nodes
  (eyes, shoulders, arms, legs). 2k26-Editor — open-source Python live-memory
  editor. Face-scan pipeline via MyNBA2K app (mobile photo → head scan data).
- **Where:** https://www.nba-live.com (NLSC hub); Sigil via NLSC downloads;
  IFF tool via https://ko-fi.com/s/2239f8d521 ; Shuajota mod hub (cyberfaces).
- **License fact:** community tools, free; game assets are 2K's. NBA 2K and WWE
  2K share engine lineage — IFF/cyberface formats are close cousins.
- **Bannon fit:** HIGH. Closest engine family to WWE 2K. Cyberface export→
  Blender→import pipeline is a template for Bannon face editing; the
  appearance_info/mathnodes node-editing model maps to body morph sliders.
  Face-scan-from-phone concept is directly reusable (Bannon is phone-first).
- **Pull difficulty:** MEDIUM (tools are Windows binaries; formats documented
  by the community, not open-source in all cases).

### 1d. The Sims 4 (EA/Maxis) — CAS fully decoded, open-source tooling
- **What:** s4pi/s4pe (s4ptacle/Sims4Tools) — complete .NET library + package
  editor for Sims 4 .package files, with typed wrappers for CASPartResource
  (character customization assets), SkinToneResource, GEOM/BlendGeometry, etc.
  Sims 4 Studio (free tool) — batch export of CAS parts. Sims 4 CAS is the
  deepest mainstream creator: push/pull face sculpting, body sliders, skin
  tones, thousands of CC parts.
- **Where:** https://github.com/s4ptacle/Sims4Tools ;
  https://github.com/SanjoSolutions/sims4-modding-guide (Apache-2.0 tools)
- **License fact:** Sims4Tools is community open-source (check repo LICENSE on
  pull); Sims 4 game assets are EA's. Sims 4 modding is officially tolerated
  by EA.
- **Bannon fit:** HIGH. Best-documented CAS data model in existence: part
  categories, blend-shape face sculpting, skin-tone system, CC ecosystem
  patterns. The push/pull sculpt UI is the gold standard for Bannon's face
  editor. s4pi source shows exactly how a CAS part catalog is structured.
- **Pull difficulty:** LOW for the data model/docs; MEDIUM to convert actual
  Sims geometry (GEOM format needs conversion; Blender plugins exist).

### 1e. Cyberpunk 2077 (CD PROJEKT RED, REDengine) — appearance system fully tooled
- **What:** WolvenKit (open-source, GPL-3.0) — full REDengine archive/CR2W editor;
  TweakDB explorer; appearance/mesh browsing. ACM 2.5.0 (Appearance Creator
  Mod) — in-game editor for any character's look, outfit transfer between
  characters, V→NPC conversion, mesh browser, chunk masks. Character Preset
  Manager 4.1.0 — save/load/share appearance presets (ACU-compatible). CCXL —
  expanded character-creator catalog framework. EDGEkit (Nov 2026) — VS Code
  based modding IDE with full appearance rendering in editor.
- **Where:** https://github.com/WolvenKit/WolvenKit (verify live below);
  Nexus Mods 10795 (ACM), 34310 (CC UI), 35192 (EDGEkit);
  https://www.curseforge.com/cyberpunk-2077/mods/character-preset-manager
- **License fact:** WolvenKit is GPL-3.0 open source (verified via GitHub API
  2026-11-21 — tool only; assets it extracts are CDPR's). Game assets are
  CDPR's. CDPR officially supports modding (REDmod tools).
- **Bannon fit:** MEDIUM-HIGH. WolvenKit's appearance-component model (mesh +
  appearance picker + chunk mask + material) is a strong reference for
  Bannon's part system. Preset save/share format is a model for Bannon CAW
  sharing. CP2077 body morphs are limited (no sliders) — less useful for face
  sculpting than Sims/DD2.
- **Pull difficulty:** LOW for WolvenKit tooling; MEDIUM for asset conversion
  (CR2W mesh → glTF via WolvenKit export exists).

### 1f. Baldur's Gate 3 (Larian, Divinity Engine) — CC data fully decoded, official toolkit
- **What:** Lslib (Norbyte) — converts BG3 LSX/LSF/GR2 formats; BG3 Modders
  Multitool (ShinyHobo) — search/pack (NOTE: repo
  ShinyHobo/BG3-Modders-Multitool returned 404 on 2026-11-21 — moved or
  deleted; bg3.wiki still links it; find the current home on pull);
  BG3 Script Extender (Norbyte) — Lua/Osiris scripting; dos2de_collada_exporter — Blender GR2 import/export.
  CCEE (Character Appearance Editor) — in-game slider editor for skin params,
  hair color/graying/highlights, tattoos, makeup, material parameters, with
  presets. CCHHS — CC head/hair search, open source
  (Shiney1965/BG3-CC-Mod-Head-and-Hair). BG3 UTAM — GUI modding tool incl.
  characters modding. Larian shipped an OFFICIAL BG3 Toolkit (2024).
- **Where:** https://github.com/Norbyte/lslib ; https://github.com/Norbyte/bg3se ;
  https://github.com/ShinyHobo/BG3-Modders-Multitool ;
  https://github.com/MANOLOV02/BG3-UTAM ; Nexus Mods 17123 (CCEE)
- **License fact:** Lslib/Multitool/Script Extender are community open-source
  (MIT-ish; check each repo). Game assets are Larian's. Larian officially
  supports modding (official toolkit + mod.io).
- **Bannon fit:** MEDIUM. CCAV (CharacterCreationAppearanceVisuals) data model
  + CCEE's material-parameter slider editor are good references. BG3's creator
  is preset-pick based (no free sculpting) — less directly useful than
  Sims/DD2 for face morphs, but the visual-bank/material system is strong.
- **Pull difficulty:** LOW–MEDIUM (formats fully decoded; GR2→Collada→glTF
  path exists via Blender plugin).

### 1g. Dragon's Dogma 2 (Capcom, RE Engine) — deepest slider-based face/body sculpting
- **What:** DD2's creator is widely rated the deepest slider-based creator in
  games: 14 body presets + ~100 sliders (brow height/spacing/depth, eye height,
  wrinkles, skin sheen, scars, tattoos, height to 208cm). Community: Auto
  Sliders for Character Creator (Mx772/dragons-dogma-2-auto-character-creator)
  — preset .ini files with full slider values, auto-applies them; Content
  Editor (Nexus 1031) — real-time in-game JSON-based data editor (human/job
  params, items, armors); REFramework — Lua modding framework for RE Engine.
  DD2 preset .ini files are plain-text slider dumps — directly readable.
- **Where:** https://github.com/Mx772/dragons-dogma-2-auto-character-creator
  (NOTE: repo is ARCHIVED as of 2026-11-21 — still readable/usable, no new updates) ;
  https://github.com/praydog/REFramework ; Nexus Mods 1031 (Content Editor)
- **License fact:** community tools; game assets are Capcom's. REFramework is
  open-source (check repo license).
- **Bannon fit:** HIGH. The DD2 slider taxonomy (named sliders with -100..100
  ranges, body presets + fine sliders, per-feature sections) is THE reference
  design for Bannon's face/body editor — copy the slider list and ranges.
  Preset .ini files give real-world slider values for recognizable faces.
- **Pull difficulty:** LOW for the slider design + preset data (plain text);
  MEDIUM-HIGH for actual DD2 geometry (RE Engine mesh extraction via
  REFramework/Fluffy tools, then conversion).

### 1h. EA Sports UFC / Frostbite — UFC 3 native PC port + Frostbite tooling
- **What:** UFC3Native (GNSB) — native PC port of EA Sports UFC 3 (PS4),
  v0.1.14 Oct 2026, playable incl. Career + Create Fighter, Windows/Linux.
  UFC3ReX (360recomper) — native Windows port of UFC Undisputed 3 (Xbox 360),
  v1.1.10 Nov 2026, roster expanded to 1024, created-fighter support, mod
  packs. FrostyToolsuite — Frostbite editor + plugin SDK (browse/edit/export
  assets); FrostyBulkExporter — bulk mesh/texture rips from recent EA
  Frostbite games. UFC 6 (PS5, emulated) modding in progress (roster
  creation/editing, animation editing, Universe mode).
- **Where:** https://github.com/360recomper/UFC3ReX ;
  UFC3Native via https://portedgames.com/ea-sports-ufc-pc/ ;
  FrostyToolsuite on GitHub (FrostyToolsuite org)
- **License fact:** ports distribute NO game files (user supplies own dump);
  community tools. Game assets are EA/THQ's.
- **Bannon fit:** MEDIUM-HIGH. UFC is the closest combat-sport cousin to
  wrestling: Create Fighter data model, grappling/clinch animation sets,
  career mode structure. UFC Undisputed 3 was made by Yuke's (WWE 2K's
  original developer) — its creation + grappling systems are direct ancestors
  of WWE 2K's. Frostbite tooling is less relevant (Bannon is web/Three.js).
- **Pull difficulty:** MEDIUM (ports need owned game dumps; Frostbite asset
  extraction is solved but format conversion to glTF needs work).

### 1i. Elden Ring / Saints Row — status
- **Elden Ring (FromSoftware):** character creator is slider-based (similar
  DNA to DD2's, both Japanese slider creators); modding via DSMapStudio +
  Yapped Rune Bear (Smithbox) for params; no dedicated CC data dump found in
  this pass — creation data lives in params (FaceData/char init params) and
  is editable via Smithbox. LOWER priority: DD2 covers the slider-creator
  reference better, and ER's creator is less deep.
- **Saints Row (Volition, 2022 reboot):** creator is famously deep (asymmetric
  face, body sliders, layered clothing) but the modding scene is small and no
  decoded CC data/tooling surfaced in this pass. LOWER priority — no
  pre-made parts found; revisit only if a dedicated hunt finds tooling.

---

## 2. Physics middleware + patterns

### 2a. Jolt Physics (jrouwe/JoltPhysics) — MIT, industry-standard, WASM available
- **What:** Multi-core rigid-body physics + collision detection, C++17. Used by
  Horizon Forbidden West, Death Stranding 2, Godot (default physics). v5.7.0
  current. Features: CCD, swing-twist constraints (humanoid shoulders), 6-DOF,
  motors, animated ragdolls (hard keying, soft keying, constraint-motor pose
  driving, hi-detail↔ragdoll skeleton mapping), rigid-body + virtual character
  controllers, vehicles, soft bodies (cloth), GPU strand hair simulation,
  double precision. JoltPhysics.js = official WASM/JS binding.
- **Where:** https://github.com/jrouwe/JoltPhysics ;
  https://github.com/jrouwe/JoltPhysics.js ; docs https://jrouwe.github.io/JoltPhysics/
- **License fact:** MIT license.
- **Bannon fit:** VERY HIGH. The strongest physics upgrade path for Bannon:
  Jolt's animated-ragdoll system (constraint motors driving toward an animated
  pose) IS the Euphoria-style active-ragdoll pattern, and JoltPhysics.js runs
  in the browser. Swing-twist joints solve shoulder grappling; soft keying
  blends animation↔physics for move impacts. Either replace Rapier or run
  Jolt alongside for characters. Also note: Jolt now has GPU strand hair —
  relevant to section 4.
- **Pull difficulty:** MEDIUM (WASM binding exists; integration into the
  single-file brick engine needs a JS-side port of the ragdoll mapping; the
  Jolt samples + docs cover the patterns).

### 2b. PhysX (NVIDIA) — BSD-3, industry standard, but no official web build
- **What:** NVIDIA PhysX SDK — the physics engine behind Unity (pre-2023),
  Unreal (pre-Chaos), and most AAA games. Articulations (reduced-coordinate
  ragdolls — the best ragdoll model for humanoids), character controllers,
  cloth, particles. Open source on GitHub (NVIDIAGameWorks/PhysX).
- **Where:** https://github.com/NVIDIAGameWorks/PhysX
- **License fact:** BSD-3-Clause.
- **Bannon fit:** MEDIUM. Articulation-based ragdolls are the gold standard
  for humanoid physics and worth STUDYING (joint model, solver settings).
  But: no official WASM build; porting PhysX to web is a big lift vs Jolt.js
  which already exists. Study-only for Bannon; Jolt is the practical pull.
- **Pull difficulty:** HIGH for a web port; LOW for studying the articulation
  design and porting the CONCEPTS to Rapier/Jolt.

### 2c. Physicanim — open-source active-ragdoll toolkit (Unity, works with Mixamo)
- **What:** Turns a humanoid model into a physics-driven active ragdoll:
  auto-generates bones/joints/rigidbodies/colliders, plays regular humanoid
  animation as a guide while the body responds physically, procedural
  behaviours (walk, run, jump, trip, fall into protective pose, get back up).
  Open-source toolkit, also on Unity Asset Store. Mixamo-compatible.
- **Where:** https://tildeasterisk.com/Projects/physicanim.html ;
  https://github.com/TildeAsterisk/Physicanim (MIT, 38 stars, updated
  2026-11-20 — verified via GitHub API 2026-11-21)
- **License fact:** MIT (verified).
- **Bannon fit:** HIGH. The closest thing to a ready-made Euphoria-style
  behavior layer: PD-driven pose matching + procedural get-up/fall behaviors.
  Unity/C# — needs porting to JS/Rapier or Jolt.js, but the architecture
  (animation-as-target + physics body + behavior state machine) ports
  directly. The get-up-from-floor behavior is exactly what wrestling needs
  after a slam.
- **Pull difficulty:** MEDIUM (port C#→JS; the physics concepts map 1:1 to
  Rapier joints or Jolt motors).

### 2d. Active Ragdoll for Godot 4 (danil68) — MIT, Nov 2026, Jolt-based
- **What:** Godot 4 addon v0.2.0 (2026-11-06): muscles drive physical bones
  toward the animated pose; PuppetMaster-style puppet mode, hit reactions,
  stumbling, knock-downs from the hit point, protective falls, lying hurt,
  getting up from where the body lies. Any humanoid skeleton; works with Jolt
  or Godot Physics. Demo project included.
- **Where:** https://godotengine.org/asset-library/asset/5575 (repo linked from
  asset page — verify on pull)
- **License fact:** MIT.
- **Bannon fit:** HIGH. A second, independent active-ragdoll implementation
  with the exact wrestling-relevant behaviors (knock-down from hit point,
  protective fall, get up from lying position). Godot/Jolt — the muscle
  model (springs driving bones to animated pose) ports to Jolt.js directly.
- **Pull difficulty:** MEDIUM (GDScript→JS port; small codebase).

### 2e. sergioabreu-g/active-ragdolls + PiercourtCharles/Physic_Animation (Unity)
- **What:** Two more open Unity active-ragdoll projects: sergioabreu-g's
  (active ragdolls in Unity, referenced in UE forums) and Physic_Animation
  (blend tool: full-body/sub-part ragdoll↔animation blending with parameters,
  AutoPhysicRig component).
- **Where:** https://github.com/sergioabreu-g/active-ragdolls ;
  https://github.com/PiercourtCharles/Physic_Animation
- **License fact:** community open-source (check each repo LICENSE on pull).
- **Bannon fit:** MEDIUM. Useful as additional reference implementations of
  the blend pattern; Physicanim + Godot addon are the primary pulls.
- **Pull difficulty:** MEDIUM (same Unity→JS port as Physicanim).

### 2f. SIMBICON + data-driven biped control (research, UBC) — the balance-controller science
- **What:** SIMBICON (Yin, Loken, van de Panne, SIGGRAPH 2007): finite-state
  pose graph + PD control on torso/swing-hip (world-frame targets) + balance
  feedback on COM position/velocity → robust walking/running/skipping/hopping
  in real time; controllers authorable from few parameters or mocap. Paper +
  project page live at UBC. Follow-up: Geijtenbeek et al. 2012 — PD + Jacobian
  transpose balance control + CMA optimization, tracks UNMODIFIED reference
  motion, ~4× real-time on one core, survives perturbations, adapts to
  morphology changes. FrankZhang427 improved-SIMBICON project (generalized
  balance feedback to all joints).
- **Where:** http://www.cs.ubc.ca/~van/papers/2007-siggraph-simbicon.pdf ;
  https://github.com/FrankZhang427/FrankProjectResults (NOTE: repo returns
  "Moved Permanently" on 2026-11-21 — renamed; follow the redirect on pull) ;
  https://perso.liris.cnrs.fr/nicolas.pronost/Papers/DataDrivenControl_SCA2012.pdf
- **License fact:** academic papers (public research); code repos are
  community implementations (check licenses on pull).
- **Bannon fit:** HIGH (design, not code). SIMBICON's balance feedback is the
  principled way to make wrestlers stay upright during grapples, stumble
  realistically when pushed, and recover — the "active" in active ragdoll.
  The Geijtenbeek variant matters most: it tracks unmodified mocap, so
  Bannon's 1,515-move library could DRIVE the physics instead of fighting it.
- **Pull difficulty:** MEDIUM-HIGH (implementing a SIMBICON-style controller
  on Rapier/Jolt joints is real engineering, but the papers give complete
  specs; no ready JS implementation found — this is a build-from-paper task).

### 2g. Rapier advanced patterns (already Bannon's engine) — ragdoll + character controller
- **What:** Bannon already runs Rapier. What's available to pull IN: 
  mattvb91/rapierjs-ragdoll — complete Three.js + Rapier.js ragdoll with bone
  sync loop, debug renderer, Blender/GLTF workflow (bone-name mapping in
  Ragdoll.ts), live demo. Three.js official RapierPhysics addon
  (three/addons/physics/RapierPhysics.js) + RapierHelper. KinematicCharacter
  Controller patterns (autostep, snap-to-ground, slope angles, impulse to
  dynamic bodies) documented with working code.
- **Where:** https://github.com/mattvb91/rapierjs-ragdoll ;
  https://dev.to/mattvb91/realistic-ragdoll-physics-in-threejs-1pko ;
  https://masterallarts.com/learn/threejs-from-zero/s2-04-character-controller/
- **License fact:** Rapier is Apache-2.0. rapierjs-ragdoll has NO license file
  in the repo (verified 2026-11-21) — treat as unlicensed code: study the
  pattern, write Bannon's own implementation, or ask the author before
  copying verbatim.
- **Bannon fit:** VERY HIGH (immediate). This is the lowest-effort physics
  win: a working Rapier ragdoll with Three.js bone sync that drops into
  Bannon's existing stack. The bone-name mapping approach matches Bannon's
  GLB pipeline.
- **Pull difficulty:** LOW (same stack, same language, working demo).

### 2h. OUT Motor (Unity Asset Store, paid) — NOT a pull target, noted for the record
- **What:** Native C++ active-ragdoll/crowd motor: 120 Hz particle skeleton,
  18 nodes/30 constraints per actor, assisted balance, 20 CC0 motion clips,
  128 procedural fallback targets. Paid asset, Windows x64 DLL.
- **License fact:** paid commercial asset (do NOT buy per task rules); the 20
  motion clips are CC0.
- **Bannon fit:** LOW as a pull (paid, Unity, flat-plane-only physics). The
  CC0 motion-clip provenance note is the only reusable bit.
- **Pull difficulty:** N/A — skip.

---

## 3. Open-source character editors

### 3a. MakeHuman + MPFB2 — the parametric human, CC0 data, actively maintained
- **What:** MakeHuman 1.3.0 (May 2024) — parametric humanoid modeler: one base
  mesh + ~1,280 morph targets (face/body sliders: gender, age, muscle, weight,
  height, ancestry, ~300 face/body sliders). MPFB2 2.0.18 (Oct 2026) — the
  Blender-native rewrite, top-50 Blender extension (~86k downloads), with
  asymmetry targets, batch randomization, visemes/face units. MakeHuman 2
  (Steam, open alpha, Plugin Panel release Oct 2026) — ground-up rewrite,
  free. NOTE: legacy forums + asset repo went down Nov 2026 (PHP security
  panic) — asset files still online, metadata JSON only; GitHub repos unaffected.
- **Where:** https://github.com/makehumancommunity/makehuman ;
  https://github.com/makehumancommunity/mpfb2 ; https://static.makehumancommunity.org
- **License fact:** MakeHuman code is AGPL-3.0; the DATA (base mesh, morph
  targets, skeleton, skin weights) is CC0 — usable in a closed game if you
  read the data files with your own code and don't use their program code
  (this is exactly what the Kreative Kompas Engine does, documented at
  khyretos.github.io/kk-engine/HUMANS/). MPFB2 is GPL-3.0 as a tool; what you
  export with it is yours. Community asset packs are CC0 or CC-BY per pack.
  Per Mars's standing build rule, AGPL parts are study-only for a closed
  product — the CC0 DATA is the pullable part.
- **Bannon fit:** VERY HIGH. This is the single best pre-made body/face morph
  system for Bannon: 1,280 named morph targets with a 0.1mm-step format,
  compressible 127MB→10MB, a 163-bone default rig, and a proven in-game
  character-creator screen pattern (KK Engine's CharacterCreatorModule: tabbed
  sliders, mirrored sides, undo/redo, randomize, save/load, share code).
  Bannon could bake MakeHuman morphs onto its own base body or use the slider
  taxonomy directly.
- **Pull difficulty:** LOW–MEDIUM (data is plain-text .target files; the KK
  Engine cooker + Human.h show exactly how to ingest them; needs a JS port of
  the morph-blend + bake step).

### 3b. MB-Lab / Charmorph (Blender) — parametric humans inside Blender, final release 1.8.1
- **What:** MB-Lab (animate1978/MB-Lab) — community fork of ManuelBastioniLAB,
  Blender 4.0+ addon: parametric humanoids (male/female/anime base meshes),
  morphs, rigging, materials, dynamic clothes fitting, expression fitting.
  v1.8.0 Mar 2024; v1.8.1 is the FINAL release — development moved to a new
  project called Charmorph (see 3e). NOTE: repo is ARCHIVED as of 2026-11-21.
- **Where:** https://github.com/animate1978/MB-Lab ; Charmorph — successor
  project (verify repo on pull)
- **License fact:** open-source (FSF licenses); original Bastioni code AGPL
  for the codebase; characters generated by OFFICIAL releases were CC-BY 4.0
  (attribution to Manuel Bastioni); fork-generated models fall under AGPL per
  community discussion — treat fork output as study-only for a closed product
  unless the Charmorph license says otherwise.
- **Bannon fit:** MEDIUM. The morph-summing algorithm + dynamic clothes-fit
  algorithm are the valuable IP (study the code); the base meshes are a
  fallback to MakeHuman's CC0 data. Charmorph may have cleaner licensing —
  check on pull.
- **Pull difficulty:** MEDIUM (Blender addon; morph data lives in .blend).

### 3c. Ready Player Me patterns — web avatar creator, glTF-native, ARKit morphs
- **What:** RPM is a commercial web avatar platform (React + Three.js
  frontend, glTF/GLB delivery, selfie→avatar, iframe/WebView creator, Unity/
  Unreal SDKs). The PATTERNS are what's pullable: avatar-as-GLB-URL with
  quality/Draco/meshopt params; ARKit 61-blendshape facial morphs on GLB
  (jawOpen etc., camelCase morph names on Wolf3D_Head/Teeth/Eyes); avatar
  creator iframe + postMessage API; cross-app avatar standard (glTF + VRM).
  NOTE (Nov 2026 forum report): some readyplayer.me avatar URLs no longer
  resolve — the service itself may be winding down or restructuring; verify
  before depending on it.
- **Where:** https://readyplayer.me ; patterns documented in community
  blogs (jamesmiller.blog, thenewstack.io)
- **License fact:** commercial service (not open source); avatars created
  with it are the user's. No purchase needed to study the patterns.
- **Bannon fit:** MEDIUM. Bannon doesn't need RPM itself (it has real 2K
  models), but the ARKit-61 blendshape standard is THE face-expression
  standard to adopt for Bannon's face morphs, and the GLB-URL avatar pattern
  matches Bannon's web stack. Selfie→avatar is a future Bannon feature
  (phone-first).
- **Pull difficulty:** LOW for patterns; N/A for the service itself.

### 3d. Meta MHR (Momentum Human Rig) — Apache-2.0 parametric digital human from Meta
- **What:** facebookresearch/MHR — parametric 3D full-body human model:
  identity/pose/facial-expression controls, anatomically-inspired mesh skinned
  to a skeleton with multiple LODs, body blendshape + pose-corrective model,
  facial blendshape model, GPU-accelerated, PyTorch neural pose correctives.
  ~906 stars, last release ~358 days ago (late 2025).
- **Where:** https://github.com/facebookresearch/MHR
- **License fact:** Apache 2.0 (permissive, includes patent grant).
- **Bannon fit:** HIGH. A modern, permissively-licensed, Meta-grade
  parametric human — the cleanest-licensed alternative to MakeHuman's CC0
  data. Pose-corrective blendshapes are exactly what Bannon needs for
  muscle deformation during grapples. PyTorch dependency is the wrinkle —
  the model needs baking to static morph targets for web use.
- **Pull difficulty:** MEDIUM (bake the parametric model + blendshapes to
  glTF morph targets; Python/PyTorch tooling, no JS runtime).

### 3e. Vitruvian Project + CharMorph — CC0 digital human, 100+ morphs, FACS rig
- **What:** CharMorph (Upliner/CharMorph) — the MB-Lab successor, rewritten
  from scratch (no MB-Lab code), Blender 4.4, v0.4: Rigify support incl.
  facial rigs, real-time clothing fitting, morphs stored as external .npy
  files in L1 (body type) / L2 (minor morphs) / L3 (FACS expressions) levels,
  character downloader in-Blender. Ships 3 base characters with CC licenses:
  Vitruvian (CC0, 100+ morphs, FACS 100+ blendshapes, 4K textures, Rigify)
  and Reom (CC-BY, 4K/8K textures, ~100 morphs, 12 eyebrows, ARP + Rigify).
- **Where:** https://github.com/Upliner/CharMorph ;
  https://blendercharacterproject.org/
- **License fact:** CharMorph code is GPLv3 (tool only — what you export is
  yours). Vitruvian character is CC0; Reom is CC-BY. This SOLVES the MB-Lab
  AGPL problem: same morph approach, clean-licensed base characters.
- **Bannon fit:** HIGH. The cleanest-licensed full character system after
  MakeHuman: CC0 base + FACS + Rigify + realtime clothing fit (clothes
  morph WITH the body — exactly what Bannon needs for attire on morphed
  bodies). The L1/L2/L3 morph taxonomy is a good model for Bannon's editor.
- **Pull difficulty:** LOW-MEDIUM (Blender addon; export morphs to glTF;
  .npy morph files are directly readable in Python).

### 3f. Daz Genesis tooling — Mars HAS Daz access; the tooling around it
- **What:** Daz Studio (free app) + Genesis 8/9 figure platform; DazToBlender/
  DazToUnity bridges (official, free); dForce cloth; morph dials (hundreds of
  body/face morphs per figure). Community: Daz Bridges are open-source on
  GitHub (Daz3D org). Genesis figures export to FBX with morphs via bridges.
- **Where:** https://github.com/Daz3D (bridges); https://www.daz3d.com
- **License fact:** Daz Studio is free; Genesis figures are commercial
  content (Mars already owns access). Bridge code is open-source.
- **Bannon fit:** MEDIUM (already in hand per task context — noted, not
  re-acquired). The bridges are the pullable part: Genesis→Blender→glTF with
  morphs intact is a pipeline Bannon can reuse for its own morph baking.
- **Pull difficulty:** LOW for the bridges (already built); the morph-dial
  taxonomy is a third reference design alongside DD2 + MakeHuman.

### 3g. CC3/Character Creator (Reallusion) + SMPL — patterns, not pulls
- **What:** Reallusion Character Creator 4 / iClone — commercial, the
  industry-standard real-time character pipeline (CC3+ base, Headshot plugin
  for photo→3D head, AccuFACE mocap). SMPL/SMPL-X (Max Planck) — the
  academic parametric body model behind most AI human work; SMPL-X includes
  hands + face. Motionshop (AIGC3D, open-source) — video→3D digital human
  via SMPL retargeting.
- **Where:** https://www.reallusion.com/character-creator/ ; SMPL via
  https://smpl.is.tue.mpg.de/ ; Motionshop on GitHub (AIGC3D org)
- **License fact:** CC4 is commercial software (do NOT buy). SMPL model is
  free for research/non-commercial; commercial use needs a license from
  Meshcapade/Amazon. Motionshop is open-source (permissive, verify on pull).
- **Bannon fit:** LOW-MEDIUM. CC4 is a reference for the editor UX only.
  SMPL's value is as the standard body-parameter space (10 shape betas +
  pose) that AI face/body tools speak — useful if Bannon ever adds
  photo→body. Not a priority pull.
- **Pull difficulty:** N/A (CC4); MEDIUM for SMPL baking.

### 3h. Procedural face generation — DECA / FLAME / 3DMM (research, open code)
- **What:** FLAME (Max Planck) — parametric 3D head model (shape + expression
  + pose), the standard for face generation; DECA — single-image 3D face
  reconstruction (shape, albedo, lighting, expression); both have open code
  on GitHub. These power selfie→3D-head pipelines.
- **Where:** https://github.com/soubhagyarnayak/FLAME (official: flameteam);
  https://github.com/YadiraF/DECA
- **License fact:** research code (check each repo LICENSE; FLAME model
  itself has a non-commercial/research license from MPI — the CODE is
  open, the MODEL weights carry terms).
- **Bannon fit:** MEDIUM (future). Selfie→wrestler-face is a killer
  phone-first Bannon feature, but it's a Phase-2+ feature, not core editing.
  FLAME's expression space is a good reference for Bannon's face morphs.
- **Pull difficulty:** MEDIUM-HIGH (Python/PyTorch; needs a bake-to-gltTF
  step; model-license facts need care on pull).

---

## 4. Hair/beard systems

### 4a. GroomLab — Apache-2.0 universal groom system, groom→game-cards→glTF
- **What:** Free/open-source groom system (early access 0.49.1): groom with
  brushes + node graph in Maya, Blender, or the GroomLab app; one `.groom`
  file (scalp, guides, maps, graph) renders/exports the same everywhere
  (Arnold, V-Ray, RenderMan, Unreal, Unity). KEY FEATURE: "Cards" — bakes
  game-ready hair cards from your own strands, with LODs + texture maps,
  ready for Unreal, Unity, and glTF.
- **Where:** https://www.getgroomlab.com/ ;
  https://github.com/thekesslereffect/groomlab (Apache-2.0, updated
  2026-11-18 — verified via GitHub API 2026-11-21)
- **License fact:** Apache-2.0, every feature and every export.
- **Bannon fit:** HIGH. The groom→cards→glTF bake is exactly the pipeline
  Bannon needs to turn strand grooms into web-usable hair cards. If Bannon
  grooms hairstyles/beards once, GroomLab bakes them into the card meshes
  Three.js can render cheaply on phones.
- **Pull difficulty:** LOW-MEDIUM (tool-side: bake in Blender/Maya, import
  glTF cards; no runtime dependency).

### 4b. HairDeck — Apache-2.0, single image → animatable hair cards + spring bones (Oct 2026)
- **What:** Research release (Tsinghua/CMU/CUHK, arXiv 2610.40599, Oct 27–29
  2026): one character image → stylized hair cards (JSON + `hair_*.glb` with
  head proxy + per-card UVs) + generated spring-bone chains (skinning
  included), VRM export. 33× faster than CHARM, 44% lower geometric error.
  Hosted Hugging Face demo available; local run needs Linux + CUDA GPU +
  PyTorch 2.8 + Blender 4.2 LTS (auto-downloaded).
- **Where:** https://github.com/hyz317/HairDeck ; weights hyz317/HairDeck on
  Hugging Face
- **License fact:** Code + checkpoints Apache-2.0. Dependencies SAM 3 + DINOv3
  are gated under their own licenses (both allow commercial use).
- **Bannon fit:** HIGH (future-facing). Photo→hairstyle is a phone-first
  Bannon feature: snap a wrestler's photo, get animatable hair cards. Output
  is GLB — drops straight into Bannon's pipeline. Stylized (anime/game) look
  is the current scope; realistic wrestling hair is a stretch goal.
- **Pull difficulty:** MEDIUM (GPU inference step; output is standard GLB).
  Note: needs a CUDA GPU — the Oracle VM has none; run on a GPU host or use
  the hosted demo.

### 4c. AMD TressFX — MIT, GPU strand hair sim + rendering, full source
- **What:** AMD's hair/fur library (Tomb Raider, Deus Ex: Mankind Divided):
  GPU strand simulation (velocity shock propagation, local shape constraints),
  collision, rendering; DirectX 12 + Vulkan samples on Radeon Cauldron;
  Unreal integration (4.22 patch + community UE fork kostenickj/
  UnrealEngine_TressFX); Maya exporter plugin. Latest release v4.1.0 (5.0 for
  Unreal listed separately).
- **Where:** https://github.com/GPUOpen-Effects/TressFX
- **License fact:** MIT.
- **Bannon fit:** MEDIUM. The reference implementation for strand hair
  physics — the sim model (strands as verlet chains with shape constraints)
  is portable to WebGPU compute shaders in principle, but TressFX itself is
  DX12/Vulkan/C++: a web port is a real project. Study the constraint model;
  don't plan a direct port for v1. Jolt's GPU strand hair (2a) is the more
  practical web path.
- **Pull difficulty:** HIGH for a web port; LOW for studying the sim design.

### 4d. NVIDIA HairWorks — proprietary, archived docs only
- **What:** NVIDIA's GameWorks hair (Witcher 3 Geralt hair). SDK 1.1 docs
  archived; no open-source release; DirectX 11 only; effectively abandoned
  (NVIDIA moved to Omniverse-era hair).
- **Where:** https://archive.docs.nvidia.com/gameworks/content/artisttools/hairworks/1_1/
- **License fact:** proprietary NVIDIA SDK (not open source).
- **Bannon fit:** LOW. Study-only reference; TressFX (MIT) covers the same
  ground openly. Skip.
- **Pull difficulty:** N/A — skip.

### 4e. Three.js web hair — threers THREE.Hair/Fur + PBD hair sim references
- **What:** threers (eugenehp/threers) — Rust/WASM Three.js extension with
  `THREE.Fur` / `THREE.Hair` in the browser: furry ball, head of hair, furry
  torus, wind slider, shadows, stroke interaction; WebGPU + WebGL2. Karthik
  Iyer's HairSim — PBD hair sim (Müller et al. "Fast Simulation of
  Inextensible Hair and Fur", Follow-The-Leader), OpenGL/C++ reference.
  libWetHair (Columbia, MPL2) — wet-hair sim, overkill for Bannon.
- **Where:** https://github.com/eugenehp/threers (docs/web.md) ;
  https://karthikriyer.github.io/blog/2023/hair-sim/ ;
  http://www.cs.columbia.edu/cg/liquidhair/
- **License fact:** threers — check repo LICENSE on pull (Rust port of
  Axolotl Jelly, MIT, noted in docs). HairSim — academic reference.
  libWetHair — MPL2.
- **Bannon fit:** MEDIUM-HIGH. threers is the only found in-browser hair
  system for Three.js — worth evaluating as Bannon's runtime hair renderer
  (shell/fur approach is cheap on phones). PBD hair is the right sim model
  for strand hair on Rapier/Jolt.
- **Pull difficulty:** MEDIUM (threers is a WASM/Rust extension — evaluate
  integration cost; the PBD model itself is a small JS port).

### 4f. Beards — same systems as hair, plus 2K's own data
- **What:** No beard-specific engine found — beards are hair cards/strands
  with a chin/cheek scalp, handled by every system above (GroomLab,
  HairDeck, TressFX, threers). Bannon's best beard source remains the 2K26
  creation data already in hand (14,440 parts incl. facial hair) + the
  2K26 beard meshes in the mod files.
- **Bannon fit:** Beard work = hair-card pipeline (4a/4b) applied to face
  regions + 2K26 beard parts. No separate hunt needed.
- **Pull difficulty:** LOW (reuse hair pipeline + existing 2K26 data).

---

## 5. Anything else industry-standard

### 5a. VRM format + three-vrm — the open avatar standard for the web
- **What:** VRM is the open avatar format (glTF-based, by pixiv/VRM
  Consortium): humanoid bone standard, blendshape groups (expressions),
  spring bones (hair/clothes physics), first-person/look-at metadata.
  three-vrm (pixiv/three-vrm) is the official Three.js loader: loads VRM
  avatars, drives spring bones + expressions in the browser. MIT, 2,302
  stars, actively updated (verified 2026-11-21).
- **Where:** https://github.com/pixiv/three-vrm ; https://vrm.dev/en/
- **License fact:** MIT (three-vrm). VRM format spec is open.
- **Bannon fit:** HIGH. VRM's spring-bone system is the cheapest working
  hair/clothes physics for the web — Bannon's hair cards + attire physics
  can ride on it. The humanoid bone standard + expression blendshape groups
  are a ready-made interchange format for Bannon CAWs (share a wrestler as
  one .vrm file). three-vrm drops into Bannon's Three.js stack directly.
- **Pull difficulty:** LOW (npm package, Three.js-native).

### 5b. three.ws universal retargeting — one clip library, any skeleton, in-browser
- **What:** three.ws — open-source platform (Apache-2.0): 113 animation clips
  baked once onto one reference skeleton, played in the browser on avatars
  from ANY exporter (Mixamo, VRoid, Unreal mannequin, Daz, Blender, custom
  rigs). Solves the hard parts: bone-name canonicalizer, world-space bind
  correction (q' = L·q·R), limb re-aim for A-pose rigs, root-motion rescale
  to avatar height, fallback ladder. npm package @three-ws/retarget.
  NOTE: repo URL armgit/three.ws returned 404 on 2026-11-21 (armgit is a
  mirror) — find the canonical repo via the npm package on pull.
- **Where:** https://three.ws ; npm @three-ws/retarget ; docs at
  armgit.com/armgit/three.ws (mirror)
- **License fact:** Apache-2.0.
- **Bannon fit:** VERY HIGH. Bannon's core problem is exactly this: moves
  from 2K26/KoC2/VPW2/MDickie on different rigs. A universal retargeter
  that runs client-side in Three.js is the missing piece between the pooled
  move library and "any move on any body". The bind-correction + A-pose
  re-aim math is directly reusable even if the package isn't adopted whole.
- **Pull difficulty:** LOW-MEDIUM (npm package; verify repo home on pull).

### 5c. Mesh2Motion — CC0 open-source browser auto-rigger + animation library
- **What:** Free/open-source Mixamo replacement that runs in the browser:
  auto-rigging (skeleton templates for humans + animals), hand-keyed
  animation library, full undo/redo, GLB/FBX export. All Blender source
  files on GitHub. 3,742 stars, updated 2026-11-22.
- **Where:** https://mesh2motion.org/ ; https://github.com/Mesh2Motion/mesh2motion-app
- **License fact:** CC0 (site states free for personal or commercial use;
  API reports no license file — confirm CC0 in repo on pull).
- **Bannon fit:** MEDIUM-HIGH. Auto-rigging for any unrigged mesh Bannon
  pulls in (Tripo models, fan models, procedural bodies) + a CC0 animation
  library as filler content. The in-browser rigging approach matches
  Bannon's web stack.
- **Pull difficulty:** LOW-MEDIUM (web tool; study the rigging code or use
  the tool directly for one-off rigs).

### 5d. Motion2MixamoRig — video/photo → Mixamo-rigged animated GLB (Apache-2.0)
- **What:** Open-sourced Aug 2026, 2,054 stars: single-person video (or
  photo) → 3D character on the Mixamo rig with skinning + animation, via
  SMPL-X pose estimation + swing/twist retargeting. Blender plugin included.
  Python, ~10.7k lines core + ~5.9k lines plugin.
- **Where:** https://github.com/MaxLiu22/Motion2MixamoRig
- **License fact:** Apache-2.0. (SMPL-X model + Mixamo FBX must be supplied
  by the user — they carry their own terms.)
- **Bannon fit:** MEDIUM-HIGH. Video→move is Bannon's fastest route to new
  moves: film a wrestling move (or use match footage), get a rigged
  animation. The swing/twist retarget math is reusable for Bannon's own
  converters. Phone-first angle: record on phone → move in game.
- **Pull difficulty:** MEDIUM (Python/PyTorch pipeline; needs SMPL-X model
  files + a Mixamo FBX; GPU helps).

### 5e. vid2anim — open-source video mocap workstation (MIT)
- **What:** Video → animation with a triple engine suite (MediaPipe CPU
  60+ FPS, DWPose, GVHMR + SMPL-X), Blender addon (one-click retarget onto
  any armature, bakes keyframes), universal rig auto-detection (Mixamo, VRM,
  Rigify, UE mannequins, Daz, CC), auto-rigging for static meshes, glTF/BVH
  export. PyPI package.
- **Where:** https://github.com/mehulcode12/vid2anim ; https://pypi.org/project/vid2anim/
- **License fact:** MIT (verified 2026-11-21).
- **Bannon fit:** MEDIUM. Same video→move value as 5d, with a friendlier
  workstation UX (Blender addon + web UI) and CPU-only mode (no GPU needed
  for MediaPipe). Lower star count / newer project — vet quality on pull.
- **Pull difficulty:** LOW-MEDIUM (pip install; Blender addon).

### 5f. AccuRIG (Reallusion) — free standalone auto-rigger
- **What:** Reallusion's free standalone rigger: loads biped FBX/OBJ,
  exports FBX/USD; T-pose/A-pose/relaxed A-pose support. Free version
  limits: no Generate Bones, no bone/mesh reduction, no skin-weight editing.
- **Where:** https://www.reallusion.com/accurig/
- **License fact:** freeware (proprietary; no license terms published on the
  pages checked — verify before use).
- **Bannon fit:** LOW-MEDIUM. A free tool for one-off rigs, but the free
  version's limits + proprietary terms make Mesh2Motion (5c) the better
  pull. Noted as a fallback.
- **Pull difficulty:** LOW (download tool) — but verify terms first.

### 5g. Wrestling-specific physics — no open wrestling engine found
- **What:** No open-source wrestling game engine or grappling-physics
  library surfaced in this hunt. The closest systems are: MDickie Wrestling
  Empire (closed, but its grapple/chain-wrestling logic is documented by
  players), Yuke's UFC Undisputed 3 (see 1h — Yuke's grappling DNA), and the
  active-ragdoll + SIMBICON patterns in section 2. Wrestling grappling
  (two-body clinch, Irish whip momentum, rope physics, turnbuckle impacts)
  is a Bannon-original build on top of Jolt/Rapier + active ragdoll.
- **Bannon fit:** N/A — this is the gap the pull-in has to fill by
  composition, not by finding one pre-made part.
- **Pull difficulty:** N/A.

---

## Verification appendix (GitHub API, 2026-11-21 ~20:00 EST)

All repos below were checked live via api.github.com (unauthenticated).
Stars/license/updated as returned. "NOASSERTION" = GitHub couldn't detect a
license from the repo (check the repo's LICENSE file / docs on pull — e.g.
MakeHuman's AGPL is in its docs, PhysX's BSD-3 is in its README).

| Repo | Stars | License (API) | Updated | Notes |
|---|---|---|---|---|
| jrouwe/JoltPhysics | 12,370 | MIT | 2026-11-21 | |
| jrouwe/JoltPhysics.js | 591 | MIT | 2026-11-20 | |
| NVIDIAGameWorks/PhysX | 3,614 | NOASSERTION | 2026-11-19 | BSD-3 per repo README |
| mattvb91/rapierjs-ragdoll | 24 | none | 2026-11-20 | NO LICENSE FILE |
| dimforge/rapier | 6,107 | Apache-2.0 | 2026-11-21 | |
| makehumancommunity/makehuman | 1,661 | NOASSERTION | 2026-11-21 | AGPL code / CC0 data per project docs |
| makehumancommunity/mpfb2 | 720 | NOASSERTION | 2026-11-21 | GPL-3.0 per project docs |
| animate1978/MB-Lab | 2,034 | NOASSERTION | 2026-11-21 | ARCHIVED |
| Upliner/CharMorph | 585 | NOASSERTION | 2026-11-21 | GPLv3 code / CC0+CC-BY chars per docs |
| facebookresearch/MHR | 910 | Apache-2.0 | 2026-11-21 | |
| GPUOpen-Effects/TressFX | 850 | MIT | 2026-11-10 | |
| hyz317/HairDeck | 1,203 | Apache-2.0 | 2026-11-21 | |
| FottenSC/Scuffle | 5 | MIT | 2026-08-20 | |
| CDDTreborn/Tekken-8-Resources | 19 | none | 2026-06-06 | docs/wiki repo |
| umin135/Polaris_TKDataModLoader | 19 | none | 2026-11-12 | |
| s4ptacle/Sims4Tools | 255 | none | 2026-11-21 | |
| WolvenKit/WolvenKit | 1,242 | GPL-3.0 | 2026-11-21 | |
| Norbyte/lslib | 956 | MIT | 2026-11-21 | |
| Norbyte/bg3se | 1,541 | NOASSERTION | 2026-11-21 | |
| ShinyHobo/BG3-Modders-Multitool | — | — | — | 404 NOT FOUND |
| Mx772/dragons-dogma-2-auto-character-creator | 22 | Apache-2.0 | 2026-10-05 | ARCHIVED |
| praydog/REFramework | 5,777 | MIT | 2026-11-21 | |
| 360recomper/UFC3ReX | 38 | GPL-3.0 | 2026-11-20 | |
| sergioabreu-g/active-ragdolls | 367 | Apache-2.0 | 2026-11-20 | |
| PiercourtCharles/Physic_Animation | 1 | none | 2026-06-07 | |
| TildeAsterisk/Physicanim | 38 | MIT | 2026-11-20 | found via search |
| thekesslereffect/groomlab | 22 | Apache-2.0 | 2026-11-18 | found via search |
| MaxLiu22/Motion2MixamoRig | 2,054 | Apache-2.0 | 2026-11-22 | |
| Mesh2Motion/mesh2motion-app | 3,742 | NOASSERTION | 2026-11-22 | CC0 per site |
| mehulcode12/vid2anim | 11 | MIT | 2026-11-20 | found via search |
| pixiv/three-vrm | 2,302 | MIT | 2026-11-21 | |
| eugenehp/threers | 28 | MIT | 2026-11-21 | |
| MANOLOV02/BG3-UTAM | 11 | none | 2026-03-07 | |
| Shiney1965/BG3-CC-Mod-Head-and-Hair | 0 | NOASSERTION | 2026-10-12 | |
| FrankZhang427/FrankProjectResults | — | — | — | 301 MOVED (renamed) |
| armgit/three.ws | — | — | — | 404 (mirror; npm @three-ws/retarget is the artifact) |

Non-GitHub links verified via search-result freshness (crawled within days):
Nexus Mods pages (CP2077 ACM/CCUI/EDGEkit, BG3 CCEE/CCHHS/UTAM, DD2 Content
Editor), NLSC (Sigil 2K27 v1.7.0, Nov 2026), makehumancommunity.org
(MPFB 2.0.18, Oct 2026), getgroomlab.com, mesh2motion.org, portedgames.com
(UFC3Native v0.1.14), quiverlauncher.com (UFC3ReX v1.1.10).

No files were downloaded (disk-tight rule). No purchases made.

---

## TOP 10 FINDS — ranked by Bannon value

1. **MakeHuman CC0 morph data + MPFB2 (3a)** — 1,280 named morph targets,
   CC0 data, 163-bone rig, proven in-game creator-screen pattern (KK Engine).
   The body/face slider system Bannon needs, free and clean-licensed.
   Pull: LOW–MEDIUM.
2. **Jolt Physics + JoltPhysics.js (2a)** — MIT, industry-standard, WASM for
   the web. Animated ragdolls via constraint motors = the Euphoria pattern;
   swing-twist shoulders for grappling; GPU strand hair. The physics upgrade.
   Pull: MEDIUM.
3. **rapierjs-ragdoll (2g)** — working Three.js + Rapier ragdoll with bone
   sync, same stack Bannon already runs. The fastest physics win; no-license
   caveat means reimplement the pattern, don't copy verbatim. Pull: LOW.
4. **three.ws universal retargeting (5b)** — Apache-2.0, in-browser, one clip
   library on any skeleton. Solves Bannon's multi-game move problem at the
   root. Pull: LOW–MEDIUM.
5. **Dragon's Dogma 2 slider taxonomy + preset .inis (1g)** — the deepest
   slider creator in games, plain-text preset data, ~100 named sliders with
   real-world values for recognizable faces. Copy the design. Pull: LOW.
6. **CharMorph + Vitruvian CC0 (3e)** — GPLv3 tool, CC0 character, 100+
   morphs, FACS 100+ blendshapes, Rigify, REAL-TIME CLOTHING FITTING (attire
   morphs with the body). The clean-licensed full system. Pull: LOW–MEDIUM.
7. **Physicanim (2c) + Godot Active Ragdoll (2d)** — two MIT active-ragdoll
   implementations with get-up/fall/hit-reaction behaviors. The Euphoria-style
   behavior layer, portable to Jolt.js/Rapier. Pull: MEDIUM.
8. **Tekken 8 customization data model (1b)** — the CS→IP→BI/BCI/CI hierarchy
   is a proven industry-standard part system to copy for Bannon's own
   catalog, plus rigged male/female base meshes. Pull: LOW–MEDIUM.
9. **VRM + three-vrm (5a)** — MIT, Three.js-native. Spring bones = cheap
   hair/clothes physics on phones; VRM = a one-file shareable wrestler
   format. Pull: LOW.
10. **GroomLab (4a) + HairDeck (4b)** — Apache-2.0 groom→hair-cards→glTF
    pipeline, plus image→animatable-hair-cards. Solves hair/beards for the
    web. Pull: LOW–MEDIUM (GroomLab) / MEDIUM (HairDeck, needs GPU).

Honorable mentions: Meta MHR (Apache-2.0 parametric human, 3d); Sims 4 CAS
data model via s4pi (1d); NBA 2K cyberface tooling — same engine family as
WWE 2K (1c); Motion2MixamoRig video→move (5d); SIMBICON/Geijtenbeek balance
control — build-from-paper, no JS implementation found (2f); TressFX MIT
strand-hair sim design (4c); Mesh2Motion CC0 auto-rigger (5c).

Gaps found (nothing pre-made exists): no open wrestling/grappling physics
engine (5g); no JS SIMBICON implementation (2f); no decoded Saints Row CC
tooling (1i); no beard-specific engine (beards = hair pipeline, 4f).

Hunt complete 2026-11-21 ~20:00 EST. 30+ systems surveyed across 5 areas.
Next step: pull-in lane picks from the Top 10 (recommend 1+3+9 first — all
LOW difficulty, all same-stack or data-only).
