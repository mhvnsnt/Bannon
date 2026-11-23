# Industry-Standard Pull-Ins — Top-Level Research

**Date:** 2026-11-21. **Research only.** Nothing bought. Nothing spent. Nothing wired up.
**Rule from Mars:** licensing never blocks a pull. Get the real thing anyway.
**Rule from Mars:** pre-made parts first. Check GitHub repos and releases before building anything from scratch.

Plain language on purpose. Short sentences. Every item says what it is, why it is the best in its class, the freest way to get it, and which project it plugs into.

---

## Ranked Top 10

| # | Pull-in | One line |
|---|---------|----------|
| 1 | **Jolt Physics** | AAA physics engine, MIT license, free clone from GitHub — the Havok-class engine for Bannon. |
| 2 | **TRELLIS.2** | Best open image-to-3D model, MIT license, makes textured PBR models free — beats Tripo3D without credits. Plugs into Forge3D + Bannon. |
| 3 | **MetaHuman (Epic)** | The real industry-standard human maker, free inside Unreal Engine Mars already owns — this is the better-than-Daz answer. Plugs into Forge3D + Bannon. |
| 4 | **Motion2MixamoRig + GVHMR** | Turns any fight video into a Mixamo-rigged animated character, free, Apache-2.0 — new moves from any footage. Plugs into Bannon. |
| 5 | **UniRig** | AI auto-rigging and skinning, MIT license, exports FBX — ends the rigging bottleneck. Plugs into Forge3D + Bannon. |
| 6 | **Kickback + Physicanim** | Free open-source Euphoria-style active ragdolls (MIT) — bodies that react to hits with real physics instead of canned falls. Plugs into Bannon. |
| 7 | **Graphiti (temporal memory)** | Open-source memory engine that remembers how things changed over time — the upgrade that makes MPersona feel like it really knows you. Plugs into MPersona. |
| 8 | **Qwen3.8-27B + Ollama** | Strong open model, Apache-2.0, runs on one GPU, zero cost per word — a free brain for MPersona and dev work. |
| 9 | **ComfyUI + FLUX + Wan + ACE-Step** | The whole media studio for $0: images, video, music, all local — promos, arenas, entrance themes. Plugs into everything. |
| 10 | **Eden + ARMSX2** | The two emulator gaps that make the universal console real on phones: Switch (Eden) and PS2 on Android (ARMSX2). Plugs into the arcade. |

**First honorable mention:** the Qwen voice stack (Qwen3-TTS + Qwen3-ASR) — voice cloning from 3 seconds of audio, streaming, 52 languages, Apache-2.0. It upgrades MPersona past Whisper + Piper.

---

## What is already in place (do not re-recommend)

Checked against MEMORY.md and the workspace first. These are done or in progress. The report below builds on them instead of repeating them.

- **Unreal Engine 5 + Lyra** are already in Mars's repos (mhvnsnt/UnrealEngine, mhvnsnt/Lyra). Never fully compiled yet. Build program is running.
- **Rapier** physics is already wired into Bannon (ropes). Keep it for the web build.
- **Jolt** is already a submodule in the UE ThirdParty folder. It just needs to be switched on.
- **Play! WASM** already powers PS2 in the arcade. It works but is slow (~17 fps in a match on the VM rig).
- **EmulatorJS 4.2.3** is already self-hosted. Flycast (Dreamcast) core is verified ready. PPSSPP core is blocked on Tekken 6 (traps after 19 frames).
- **Mem0** is already wired into MPersona. LangGraph + LlamaIndex + Langfuse + LiteLLM/Portkey routing were already picked as the agent stack.
- **Whisper + Piper** voice is already built in MPersona Batch 5 (PR #3, awaiting Mars's merge).
- **Tripo3D** is the baseline to beat, and the last resort for models. It needs Mars's account/credits.
- **Mixamo + MediaPipe + CMU + Truebones (CC0)** mocap pipeline already exists. 973 clips banked. AMASS/SFU are research-only.
- **Supermemory is NOT open source.** The engine is a closed binary. The lite version caps at 10,000 docs. Study its design only. Do not present it as a pull-in.
- **Euphoria/Endorphin:** PR #217 already proved they cannot be bought (Zynga, licensing ended; Endorphin discontinued) and picked open equivalents. Mars overrode that on 2026-11-21: pull the REAL thing anyway. The weapons/physics lane owns that hunt. This report lists the open fallbacks and the honest hunt routes.
- **Cascadeur Indie (~$19/mo)** was already flagged as a decision owed. The free tier is real (see below).
- **Daz 3D / Genesis:** Mars has access but believes a better industry standard exists. He is right. See MetaHuman below.
- **MPFB:** Mars named "MFPB" as a possible pull-in. That is MPFB2 (MakeHuman Plugin for Blender 2). Confirmed below.
- **Google GNM:** Mars also named "GNM." This research could not verify what product that is. It needs a direct check before anyone hunts for it. Do not guess.

## Two blockers that affect everything

- **No GPU on the Oracle VM.** The A10 GPU quota is 0 in all Ashburn zones. The 3D and video models in this report need a GPU (8–24 GB VRAM). Until the A10 request lands or another GPU appears, those models run on a local machine, a cloud GPU, or Google Colab — not on the VM.
- **VM disk is nearly full** (about 3.3 GB free on 2026-11-21). Big pulls stage after the +200 GB expansion lands.

---

## BANNON — game engine, physics, animation

### What the top wrestling and sports games actually run on

- **WWE 2K (Visual Concepts)** runs on a **proprietary in-house engine**. It was rebuilt from the ground up for 2K22. The engine's roots go back to Yuke's Toukon Retsuden / Rumble Roses engine. There is no public engine to clone. What can be matched is the pieces inside it.
- **WWE 2K22 and later use Havok physics, fully integrated.** That is the physics bar for Bannon.
- **WWE 2K character models use NBA 2K scanning tech.** Same studio, same pipeline. That is the model-quality bar.
- **EA Sports FC / Madden** run on Frostbite (EA-only, not obtainable) with their own physics.
- **GTA IV/V and Red Dead Redemption** use **Euphoria** (NaturalMotion) for body reactions. That is the animation bar for hits, stumbles, and falls.
- **The honest summary:** nobody can download the 2K engine. Bannon matches it piece by piece: Unreal Engine 5 for the engine, Jolt for the Havok-class physics, Euphoria-style active ragdolls for the reactions, and MetaHuman-class humans for the bodies.

### 1. Jolt Physics — the physics engine to build on

- **What it is:** A modern 3D physics engine in C++. Rigid bodies, soft bodies, cloth, vehicles, character controllers, multi-threaded.
- **Why it is the best:** It ships in Horizon Forbidden West and Death Stranding 2. It is the default 3D physics in Godot 4.4 and up. It is fast, stable, and actively maintained.
- **Freest route:** Free. MIT license. Clone it: `github.com/jrouwe/JoltPhysics`. It is already a submodule in Bannon's UE ThirdParty folder — it only needs to be switched on. A browser build exists too (`jolt-physics` on npm) for the web game.
- **Plugs into:** Bannon (UE build first, web build second). Replaces the broken hand-tooled physics.
- **Note:** Rapier stays for the web build where it already works (ropes). Jolt is the native/UE answer.

### 2. PhysX (NVIDIA) — the other AAA physics engine, also free

- **What it is:** NVIDIA's physics SDK. Rigid bodies, joints, articulations, cloth (NvCloth), vehicles. It is what Unity uses.
- **Why it matters:** It is the most widely shipped physics engine in games. Its cloth system (NvCloth) is a direct answer for ring gear, capes, and hair physics.
- **Freest route:** Free. Open source under BSD-3. Repo: `github.com/NVIDIA-Omniverse/PhysX`. A browser build exists (`physx-js-webidl`, MIT).
- **Plugs into:** Bannon as the alternate if Jolt ever falls short, and as the cloth source.
- **Pick one:** Jolt first. PhysX is the backup and the cloth donor.

### 3. Havok — the real thing 2K uses (closed, hunt-only)

- **What it is:** The physics engine inside WWE 2K22 and later. Owned by Microsoft. Industry standard for AAA physics.
- **Why it matters:** It is literally what 2K runs. Matching its feel is the goal.
- **Freest route:** There is no open repo and no free download. The honest routes are: (a) use Jolt as the equivalent — same class, same features, free; (b) study Havok's public docs, talks, and behavior in 2K games and match the feel. Do not claim a Havok pull exists until one is actually found.
- **Plugs into:** Bannon as the benchmark Jolt is measured against.

### 4. Euphoria / Endorphin — the real thing (hunt) + the free fallbacks

- **What it is:** Euphoria (NaturalMotion, now Zynga) makes bodies react to hits with live physics — stumbles, braces, grabs, unique falls every time. Endorphin was its offline animation tool. GTA IV/V and Red Dead Redemption run on Euphoria.
- **Why it is the best:** Nothing else makes a body feel alive under impact. Canned fall animations always look the same. Euphoria never repeats.
- **The real thing:** It cannot be bought. Licensing has ended. Endorphin is discontinued. Per Mars's override, the hunt is still on: the old **Endorphin Learning Edition** (free at the time), SDK copies in the wild, and behavior rebuilt from GTA/RDR teardowns. The weapons/physics lane owns this hunt. No public repo exists to link here.
- **Freest open fallbacks (all real, all on GitHub):**
  - **Kickback** — `github.com/blugart-dev/kickback`. MIT. Euphoria-like hit reactions for Godot 4.6+. Active ragdoll, balance sensing, get-up recovery. Honest status: about 20–25% of the way to full Euphoria (self-preservation moves like stumble-stepping and bracing are still on the roadmap). Best studied as the design, not dropped in whole.
  - **Physicanim** — open-source active-ragdoll toolkit for Unity, also on GitHub. Turns a humanoid model into a physics-driven ragdoll that walks, stumbles, falls, and gets up. Good teardown target for the muscle-spring design.
  - **Active Ragdoll (Godot Asset Library)** — MIT, by danil68. Muscles drive physical bones toward the animated pose. Hit reactions, stumbles, knock-downs from the hit point, protective falls, get-ups. Works with Jolt or Godot Physics.
  - **Morphix** — active ragdoll for Unreal Engine 5.8, with 18 behaviors (shot reactions, flinch, car impact, falls, grabbing). Paid via Funpay, C++ source included. A buy-only option if the free ones fall short. No spending without Mars's word.
  - **Overphoria** — a full Unity active-ragdoll brawler project with source (itch.io, paid). Every punch is physics. A teardown target, not a free pull.
  - **SIMBICON** — the research controller PR #217 already picked as Layer B. Physics-based biped balance and walking from a classic paper. Free to rebuild from the public paper.
- **Plugs into:** Bannon combat. This is the single biggest feel upgrade available: hits that land with weight.

### 5. MuJoCo — physics for learning bodies to move

- **What it is:** Google DeepMind's physics simulator for bodies, muscles, and contact. Built for robotics and AI training.
- **Why it matters:** It is the tool researchers use to teach simulated bodies to walk, fight, and fall (DeepMimic, AMP). It pairs with the Euphoria work: train the behavior in MuJoCo, ship it in Jolt.
- **Freest route:** Free. Apache-2.0. Repo: `github.com/google-deepmind/mujoco`.
- **Plugs into:** Bannon (research side — training procedural fighters) and Forge3D (motion research).

### 6. Cascadeur — physics-based animation cleanup (free tier is real)

- **What it is:** Standalone animation software. You pose a rigged character. Its AI fills in natural poses (AutoPosing) and fixes the physics of your motion (AutoPhysics) so weight, balance, and arcs look real. Made by Nekki. Used by 60,000+ animators.
- **Why it is the best:** It fixes the number-one problem with free mocap: floaty, weightless motion. Feed it a stiff capture and it grounds it.
- **Freest route:** Free tier, no time limit, full toolset — but exports only to its own .casc format and is non-commercial. FBX/DAE/USD/glTF export needs Indie: $19/mo monthly or $8/mo billed yearly. Annual plans convert to a perpetual license after 12 months. The free tier is enough to learn and to test on Bannon clips. Export is the paywall.
- **Plugs into:** Bannon (cleaning the 973 banked clips + new mocap) and Forge3D.

### 7. Crowd systems — the arena crowd

- **What it is:** Bannon needs thousands of crowd members who react, cheer, and move without killing the frame rate.
- **The pieces, freest first:**
  - **Unreal Mass framework** — already inside the UE fork Mars owns. Mass is Epic's own crowd system (used in Fortnite and UE demos). Free because UE is already in the repo. This is the first crowd system to switch on.
  - **RVO2 (Reciprocal Velocity Obstacles)** — the standard open algorithm for crowd movement without collisions. Apache-2.0. Used across games and robotics. A small library, easy to wire into any engine.
  - **OUT Motor** — a Unity package with a C++ motor that animates up to 4,096 actors with assisted balance, impacts, and falls, plus 20 CC0 motion clips. Paid asset. Teardown reference only.
  - **The 2K crowd itself** — already being pulled from the 2K files (real-crowd-arena lane). The real crowd models + Mass/RVO2 brains is the endgame.
- **Plugs into:** Bannon arenas.

### 8. Cloth, hair, soft bodies

- **What it is:** Ring gear, capes, long hair, and breakable tables all need soft-body physics.
- **Freest routes:**
  - **Jolt soft bodies** — already in the Jolt pull above. Free.
  - **NvCloth** — inside the PhysX repo (BSD-3). The industry cloth solver. Free.
  - **UE Chaos Cloth + Groom** — already inside the UE fork. Chaos Cloth handles clothing. Groom handles hair strands. Free because UE is already owned.
  - **TressFX (AMD)** — open-source hair rendering and simulation from GPUOpen. MIT. The hair system used in Tomb Raider and Deus Ex. Good if Groom ever falls short.
- **Plugs into:** Bannon (gear, hair, tables) and Forge3D (hair that moves, not fused statues).

### 9. Game engines — the verdict

- **Unreal Engine 5 stays the main engine.** It is already in the repo. It has Nanite, Lumen, Chaos physics, Mass crowds, Groom hair, MetaHuman, and the Lyra starter game Bannon is built on. Free until $1M lifetime revenue, then 5% royalty. Nothing else matches it for a 2K-look game.
- **Godot 4.7 is the free fallback and the phone path.** Fully open source, MIT, zero royalties ever. Jolt is its default physics. Small, fast, exports to web and mobile easily. It cannot match UE5 visuals, but it is the best engine for a lightweight phone build or a 2D companion game. Repo: `github.com/godotengine/godot`.
- **Unity 6 is not recommended.** PhysX is good, but the engine is closed, the pricing changed for the worse, and it adds nothing UE5 + Godot do not already cover.
- **Bevy (Rust)** is a rising open engine (MIT/Apache-2.0, `github.com/bevyengine/bevy`) with Rapier as its physics. Worth watching. Not a Bannon engine today — too young for a 2K-scale game.

---

## FORGE3D + BANNON — 3D humans, rigs, mocap

### The better-than-Daz answer

Mars believes a better industry standard than Daz 3D exists. He is right. It is **MetaHuman (Epic Games)**.

### 1. MetaHuman (Epic) — the industry standard for digital humans

- **What it is:** Epic's system for making photoreal humans: face, body, skin, hair, teeth, eyes. Used across games, film, and virtual production. MetaHuman Creator runs in the browser. MetaHuman Animator captures faces from a phone.
- **Why it is the best:** It is what AAA studios actually use. The humans look real, the rigs are complete, and the faces animate with real muscle movement. Daz is a hobbyist store. MetaHuman is the professional pipeline.
- **Freest route:** Free with Unreal Engine. Mars already owns the UE fork. MetaHuman Creator is free to use. No extra purchase. The catch: the output is built for UE, so the web/Three.js build needs exports — that is a pipeline job, not a purchase.
- **Plugs into:** Forge3D (the human pipeline) and Bannon (real wrestler faces and bodies).
- **Also in the family:** **MetaHuman Body Tracker** — captures full-body motion from video inside UE. A free mocap path that pairs with the video-mocap tools below.

### 2. TRELLIS.2 (Microsoft) — best open image-to-3D

- **What it is:** Turn a photo into a textured 3D model. Version 2 adds real PBR materials (color, roughness, metal, transparency) — not just a colored blob.
- **Why it is the best:** The top open 3D generator as of late 2026. MIT license. Quality is close to the paid services (Tripo, Meshy). It is the anchor of any free 3D stack.
- **Freest route:** Free. MIT. Repo: `github.com/microsoft/TRELLIS.2` (v1: `github.com/microsoft/TRELLIS`). Needs a GPU: 24 GB VRAM for full quality, 16 GB for the smaller tier. That is the catch — no GPU on the VM yet.
- **Plugs into:** Forge3D (generate a base model from a photo) and Bannon (props, non-wrestler characters, quick blockouts).

### 3. Hunyuan3D-2.1 (Tencent) — the main rival, with PBR

- **What it is:** Tencent's image-to-3D system. Shape plus PBR texture. Has an official Blender addon and a low-VRAM mode.
- **Why it matters:** Best multi-view input (it takes several photos at once). Strong textures. Big community with prebuilt Windows ports.
- **Freest route:** Free weights and code. Repo: `github.com/Tencent-Hunyuan/Hunyuan3D-2.1` (2.0: `github.com/Tencent-Hunyuan/Hunyuan3D-2`). License note: Tencent's community license excludes the EU, UK, and South Korea. Mars is in the US, so it is usable — but the license is not as clean as TRELLIS.2's MIT.
- **Plugs into:** Forge3D and Bannon, same as TRELLIS.2. Use whichever looks better per model.

### 4. TripoSG (VAST) + PartCrafter — fast geometry, in parts

- **What it is:** TripoSG makes clean 3D shapes from an image (no texture). PartCrafter makes objects as separate parts — arms, legs, gear — each editable and riggable on its own.
- **Why it matters:** Parts matter more than a single blob for Bannon. A wrestler built in parts can swap gear, change attires, and rig each piece properly.
- **Freest route:** Free. Both MIT. Repos: `github.com/VAST-AI-Research/TripoSG` and PartCrafter (MIT, on GitHub). TripoSG runs on 8 GB VRAM.
- **Plugs into:** Forge3D (part-aware generation) and Bannon (attire pieces).

### 5. UniRig (VAST) — AI rigging and skinning

- **What it is:** AI that builds a skeleton and skinning for any 3D model automatically. Exports FBX.
- **Why it is the best:** Rigging is the weakest link in every free 3D pipeline. UniRig is the first usable, permissively licensed auto-rigger. It turns a statue into a movable character.
- **Freest route:** Free. MIT. Repo: `github.com/VAST-AI-Research/UniRig`. Needs about 8 GB VRAM.
- **Plugs into:** Forge3D (every generated model gets a rig) and Bannon (the whole roster pipeline).

### 6. MPFB2 — the free parametric human body

- **What it is:** MakeHuman Plugin for Blender 2. Build a human body by sliders (height, weight, muscle, age), then export it. This is the "MFPB" Mars named.
- **Why it matters:** It makes base bodies with clean topology that rigs well. The core assets are CC0 — free to use, sell, and ship in a closed product.
- **Freest route:** Free. Repo: `github.com/makehumancommunity/mpfb2`. Very active (version 2.0.15, 2026). Needs Blender 4.2+.
- **Plugs into:** Forge3D (base bodies for every character) and Bannon (body types for the roster).

### 7. SMPL-X — the research body model behind video mocap

- **What it is:** The standard 3D body model used by nearly all video-mocap research. Full body, hands, and face in one model.
- **Why it matters:** Every good video-to-motion tool (GVHMR, Motion2MixamoRig) outputs SMPL-X. It is the format motion travels in.
- **Freest route:** Free to download for research. The license is non-commercial for the model itself — per Mars's rule, that does not block use, but it is flagged honestly here. Get it from the official SMPL-X site (MPI).
- **Plugs into:** Forge3D and Bannon mocap.

### 8. Video mocap — turn any video into a move

This is the highest-value pipeline in the whole report for Bannon. No suit. No studio. Just video.

- **Motion2MixamoRig** — `github.com/MaxLiu22/Motion2MixamoRig` (Apache-2.0, 1,500+ stars). Video or photo in, Mixamo-rigged animated GLB out. Full pipeline: motion extraction (GVHMR), foot-contact detection, retargeting, foot locking, ground correction, skinning export. Has a Blender plugin. This drops straight into Bannon's Mixamo-rigged roster.
- **mixamo-llm-mocap** — MIT. Same idea, built to be run by an AI agent. Ten scriptable stages. Its killer feature: **two-person mode** — two fighters in one video, retargeted onto two characters at the real distance they stood. That is a wrestling match captured from footage.
- **GVHMR** — the pose estimator underneath both. Recovers a world-grounded 3D body from video. About 1,900 stars. The engine of the whole pipeline.
- **VeloMocap** — Apache-2.0. A local app that turns a phone clip into a rigged, animated GLB. No Python needed at runtime. Phone-first, which fits Mars.
- **HMocapTool** — MIT plugin for Unreal 5.8. Video queue, MetaHuman Body Tracker, IK retarget to your skeleton, root motion. The UE-native path.
- **FreeMoCap** — free, open-source webcam mocap (multi-camera). The suitless capture option if a live session is ever needed.
- **Paid ones to tear down, not buy:** Move AI, Rokoko, DeepMotion, Plask. They all do video-to-motion as a service. Their public docs, demos, and output formats are the teardown material.
- **Plugs into:** Bannon moves (the fastest way to grow the move library from real footage) and Forge3D (motion for avatars).

### 9. AccuRig (Reallusion) — free auto-rigger, second opinion

- **What it is:** Reallusion's free standalone auto-rigging tool. Upload a model, get a rigged character back.
- **Why it matters:** A second free auto-rigger to compare against UniRig. Different tools rig different body types better.
- **Freest route:** Free download from Reallusion. No subscription. (Verify the current terms on their site before relying on it.)
- **Plugs into:** Forge3D and Bannon.

### 10. Face, hair, and cloth for humans

- **Face:** MetaHuman Animator (phone face capture, free with UE) is the top free route. **InfiniteTalk** (open source, see Media) makes a still face talk from audio. **Live Link Face** (Epic's free iOS app) streams face capture into UE.
- **Hair:** UE Groom (already owned) for strand hair. TressFX (AMD, MIT, GPUOpen) as the open fallback. The rule stands: hair is separate and movable, never fused to the head.
- **Cloth:** Marvelous Designer is the industry standard for clothing — paid, no free tier worth using. The free route is NvCloth + Chaos Cloth (above) and Blender's cloth simulator (already in hand).

### 11. Retopology — cleaning AI meshes

- AI models output messy triangles. Games need clean quads. **Blender's Quadriflow remesh** (built in, MIT algorithm) is the free answer for batch cleanup. **QuadRemesher** (paid) is the commercial best. Learned retopology (MeshAnythingV2, BPT) is still research-only and capped at low face counts — not production yet.

---

## ARCADE / EMULATORS — the universal console

### The state of play (verified Nov 2026)

- **Already working:** PS2 via Play! WASM (slow), Dreamcast via Flycast (ready), everything up to N64/PS1 via EmulatorJS.
- **Blocked:** PSP via PPSSPP core (Tekken 6 traps after 19 frames).
- **No browser emulator exists for:** GameCube (wasm-dolphin exists as a prebuilt core — build plan ready), Switch, Xbox, PS3. Those need native apps or streaming.

### Best emulator per system

| System | Best pick | Freest route | Browser? |
|--------|-----------|--------------|----------|
| PS1 | **DuckStation** | Free, open source, `github.com/stenzek/duckstation` | Via EmulatorJS (Beetle PSX core) for web; DuckStation native is better |
| PS2 | **PCSX2** (desktop), **ARMSX2** (Android), **Play!** (browser) | All free, open source. PCSX2: `github.com/PCSX2/pcsx2`. ARMSX2 replaced NetherSX2 as the Android pick in Nov 2026 (still developed, weekly releases) | Play! WASM only — already in the arcade, slow |
| PSP | **PPSSPP** | Free, open source, `github.com/hrydgard/ppsspp` | PPSSPP core exists but Tekken 6 traps it; needs a fix, not a new emulator |
| Dreamcast | **Flycast** | Free, open source, `github.com/flyinghead/flycast` | Yes — flycast-wasm core verified ready |
| GameCube / Wii | **Dolphin** | Free, open source, `github.com/dolphin-emu/dolphin` | wasm-dolphin prebuilt core exists (WASM JIT) — build plan ready |
| N64 | **Mupen64Plus-Next** (RetroArch core) | Free, open source | Yes, via EmulatorJS/RetroArch |
| Saturn | **Ymir** (new best) / Kronos | Free, open source | Via RetroArch cores |
| DS | **melonDS** | Free, open source | Yes, via EmulatorJS |
| 3DS | **Azahar** (Citra's successor) | Free, open source | No — native only |
| Switch | **Eden** (best overall), **Citron Neo** (alt), **Ryubing** (desktop stability) | Free, open source. Yuzu and Ryujinx are dead (Nintendo lawsuits, 2024). Eden is the most active fork, on the Play Store. Citron Neo ships nightlies after a Nov 2026 DMCA took its stable downloads. Ryubing is in maintenance mode | No — native or streaming only |
| Xbox (original) | **xemu** | Free, open source | No — native or streaming only |
| Xbox 360 | **Xenia** | Free, open source | No — native or streaming only |
| PS3 | **RPCS3** | Free, open source, `github.com/RPCS3/rpcs3` | No — native or streaming only |
| PS4 | **shadPS4** | Free, open source, fast-moving | No — native only |
| Wii U | **Cemu** | Free, open source | No — native only |
| Arcade | **FinalBurn Neo / MAME** (RetroArch cores) | Free, open source | Yes, via EmulatorJS |
| Everything old | **RetroArch + libretro cores** | Free, open source | Yes — this is what EmulatorJS wraps |

### The streaming answer for what cannot run in a browser

- **RomM streaming** is the pre-made piece already identified: run the emulator on a server, stream the video to the phone. That is the only honest route for Switch, Xbox, and PS3 inside a phone app today.
- **The phone-app endgame stands:** the universal console becomes a phone app with native emulator cores (Eden, ARMSX2, Dolphin, PPSSPP) inside it, plus streaming for the rest. The browser arcade is step one, not the final form.

---

## MPERSONA + DEVELOPMENT — AI models, coding agents, voice, memory

### 1. Open models — the free brains

The open-model field in late 2026 is led by Chinese labs, with strong US options. All of these are free to download. The big ones need serious GPUs or an API. The small ones run on one card.

| Model | Size | License | Best for | Freest route |
|-------|------|---------|----------|--------------|
| **Qwen3.8-27B** (Alibaba) | 27B dense | Apache-2.0 | One-GPU workhorse for chat, coding, agents | Hugging Face, free weights. Runs on one good GPU. **Top pick for MPersona.** |
| **Gemma 4** (Google) | 2B–31B | Apache-2.0 | Local and on-device, multimodal | Hugging Face, free weights. The 26B-A4B runs well on modest hardware. |
| **DeepSeek V4.1 Flash** | 552B MoE | MIT | Cheapest strong API; coding | MIT weights free; API is ~$0.60 per million tokens — nearly free at low volume. |
| **Kimi K3** (Moonshot) | 2.8T / 104B active | Custom license | Top open model on chat leaderboards; long agentic tasks | Free weights on Hugging Face. Needs big GPU infrastructure or API. |
| **GLM-5.3** (Z.ai) | 753B MoE | Custom license | Agentic coding | Free weights. A Flash variant runs on a single RTX 4090. |
| **gpt-oss-120b / 20b** (OpenAI) | 117B / 21B | Apache-2.0 | US-made, permissive. The 20b runs in 16 GB | Hugging Face, free weights. |
| **MiMo-V2.6-Pro** (Xiaomi) | 1.02T / 42B active | MIT | Top open score on Artificial Analysis | Free weights. Needs big GPUs. |
| **Phi-4** (Microsoft) | 14B | MIT | Small local model with strong reasoning | Hugging Face, free weights. |
| **Llama 4 Scout** (Meta) | 109B | Llama license | 10M token context — the longest memory window | Hugging Face, free weights. |

**How to run them (free runtimes):**
- **Ollama** — `github.com/ollama/ollama`. One command serves a local model. The default local runtime. Free.
- **llama.cpp** — `github.com/ggml-org/llama.cpp`. Runs quantized models on CPU or GPU. Free. Already a submodule in Bannon's UE ThirdParty folder.
- **vLLM** — the fast server for big models on multi-GPU machines. Free, Apache-2.0.
- **Open WebUI** — `github.com/open-webui/open-webui`. A ChatGPT-style front end for local models, with RAG built in. Free. Useful as a test harness and a teardown target for MPersona's chat UI.

**Honest note:** the frontier open models (Kimi K3, DeepSeek V4, GLM-5.3) are too big to self-host without a GPU farm. The practical free path is Qwen3.8-27B or Gemma 4 locally, plus DeepSeek's cheap API for heavy work. Mars already has Gemini (Google One AI Pro), Groq, and OpenRouter keys wired — those stay as the cloud side.

### 2. Coding agents — the free dev team

MPersona already has its own agent (Batch 2). These are teardown targets and dev tools for building everything faster. All free to install — you only pay for the model tokens, or nothing if you point them at a local model.

| Agent | License | Status (Nov 2026) | Best for | Repo |
|-------|---------|-------------------|----------|------|
| **Cline** | Apache-2.0 | Active (v4.1.26, Oct 2026) | Autonomous multi-file edits inside the editor | `github.com/cline/cline` |
| **OpenHands** | MIT | Active (v1.42.0, Nov 2026) | Whole-task autonomy in a Docker sandbox; 68.4% SWE-bench with a frontier model | `github.com/All-Hands-AI/OpenHands` |
| **Aider** | Apache-2.0 | Slowed (last tag Aug 2025, last push May 2026) | Git-native terminal pair programming; every change is a clean commit | `github.com/Aider-AI/aider` |
| **Continue** | Apache-2.0 | Frozen (final 2.0.0, June 2026, repo read-only) | Stable local assistant for VS Code/JetBrains + Ollama. Still works. No new fixes | `github.com/continuedev/continue` |
| **OpenCode** | MIT | Active | Provider-agnostic terminal agent | `github.com/sst/opencode` |
| **Roo Code** | Apache-2.0 | Active | Cline fork for power users; multiple modes | `github.com/RooCodeInc/Roo-Code` |
| **Goose** (Block) | Apache-2.0 | Active | MCP-native agent — fits MPersona's MCP wiring | `github.com/block/goose` |
| **Kilo Code** | Apache-2.0 | Active | IDE + CLI agent | `github.com/Kilo-Org/kilocode` |

**Free tiers of the paid tools (worth using, not wiring in):** GitHub Copilot Free, Cursor Hobby, Gemini CLI free tier (note: Gemini CLI's free tier was reported ending June 2026 — verify before relying on it).

### 3. Speech-to-text — past Whisper now

Whisper is already in MPersona Batch 5. It still works. But the field moved past it in 2026. The upgrades:

| Model | License | Languages | Best for |
|-------|---------|-----------|----------|
| **Qwen3-ASR 1.7B** (Alibaba, Jan 2026) | Apache-2.0 | 52 | Best open multilingual STT. Streaming. The top upgrade. |
| **NVIDIA Canary-Qwen 2.5B** | CC-BY-4.0 | English | Best open accuracy (5.63% word error rate, #1 on the HF leaderboard). |
| **NVIDIA Parakeet TDT v3 0.6B** | CC-BY-4.0 | 25 European | Fastest self-hostable STT. Over 2,000x real-time. Batch work. |
| **Moonshine** (Useful Sensors) | MIT | English + more | Edge and on-device. 27M params. Runs on a phone, a browser, or a Raspberry Pi. The phone-first pick. |
| **Whisper Large V3 Turbo** (OpenAI) | MIT | 99 | Still the widest language coverage. Turbo is 4x faster than V3 with nearly the same accuracy. |
| **Voxtral Realtime 4B** | Open | 13 | True streaming with configurable latency (80ms–2.4s). For live conversation. |

**Plugs into:** MPersona voice input (replace or upgrade Whisper), Bannon (voice commands), and any phone feature (Moonshine).

### 4. Text-to-speech — voice cloning goes free

Piper is already in MPersona Batch 5. It is tiny and fast but robotic. The upgrades:

| Model | License | Best for | Notes |
|-------|---------|----------|-------|
| **Qwen3-TTS** (Alibaba, Jan 2026) | Apache-2.0 | Voice cloning + streaming | Clones a voice from a 3-second clip. 10 languages. Voice design from a text description. Actively maintained. **Top pick.** |
| **Kokoro-82M** | Apache-2.0 | Fast, cheap narration | 82M params. Runs on CPU. 13M+ downloads. 54 voices, 8 languages. No cloning — fixed voices only. |
| **Chatterbox Multilingual V3** (Resemble AI) | MIT | Cloning in 23+ languages | Won blind tests against ElevenLabs. **But retired in Aug 2026 — unmaintained.** The code stays free and usable, but it will get no fixes. Archive, not a living dependency. |
| **XTTS v2** (Coqui) | Personal-use | Cloning in 17 languages | 6 seconds of audio clones a voice. Free for personal use. |
| **VibeVoice-Realtime 0.5B** (Microsoft) | MIT | Real-time voice agents | ~300ms to first audio. English. |
| **Fish Audio S2 Pro** | Research, non-commercial | Closest to ElevenLabs quality | Best sound, but the license bars commercial use. Per Mars's rule that does not block it — flagged honestly. |

**Plugs into:** MPersona voice (a real companion voice, including cloning Mars's own voice for his own use), Bannon (announcer, commentary, character voices).

### 5. Memory and RAG — the MPersona core

Mem0 is already wired in. It is still the top-rated general memory layer (~62k stars, Apache-2.0, free tier tripled in 2026). These are the upgrades and complements — not replacements:

| System | License | What it adds over Mem0 | Repo |
|--------|---------|------------------------|------|
| **Graphiti** (Zep's engine) | Apache-2.0 | **Time.** A bi-temporal knowledge graph: it remembers not just facts, but when they changed. "Mars used to like X, now he likes Y." That is the memory upgrade MPersona needs most. ~27k stars. Zep retired its self-hosted edition — Graphiti itself stays open. | `github.com/getzep/graphiti` |
| **cognee** | Apache-2.0 | Self-hosted graph memory + RAG with nothing paywalled. `remember / recall / forget / improve` API. ~30k stars. Best if MPersona wants its own memory server with no vendor. | `github.com/topoteretes/cognee` |
| **Letta** (ex-MemGPT) | Apache-2.0 | OS-style memory: the agent edits its own core memory like files. Best for long-running agents that accumulate skills. ~24k stars. | `github.com/letta-ai/letta` |
| **LangMem** | MIT | Memory built for LangGraph. MPersona already runs LangGraph, so this is nearly free to add. | `github.com/langchain-ai/langmem` |
| **Honcho** | Open source | Models users and agents as peers over time. Built for companions that grow with you. | `github.com/plastic-labs/honcho` |
| **LightRAG / GraphRAG** (Microsoft) | MIT | Graph-based RAG for document-heavy recall. Good for MPersona remembering whole books and repos. | `github.com/HKUDS/LightRAG`, `github.com/microsoft/graphrag` |

**Vector stores (the storage under the memory):** Qdrant (Apache-2.0, `github.com/qdrant/qdrant`) and Weaviate (BSD-3) are the top free self-hosted picks. Pinecone's free tier is 2 GB managed. Postgres + pgvector is the zero-new-service option.

**Do NOT re-add:** Supermemory (closed binary, lite cap 10k docs). Study only.

### 6. Search and research agents

- **Vane** (formerly Perplexica) — `github.com/ItzCrazyKns/Vane`. MIT, ~35k stars. A self-hosted Perplexity clone built on SearXNG. Free AI search for MPersona's research-first routing.
- **SearXNG** — `github.com/searxng/searxng`. The metasearch engine underneath. Free.
- **GPTResearcher** — `github.com/assafelovic/gpt-researcher`. Open deep-research agent. Free. The deep-research engine for MPersona.

---

## MEDIA — images, video, music, editing

One hub runs nearly all of this: **ComfyUI**.

### 1. ComfyUI — the free media studio hub

- **What it is:** A node-based app that runs open image, video, audio, and 3D models on your own hardware. Drag nodes, connect them, generate.
- **Why it is the best:** 141k stars. It runs FLUX, SDXL, Wan, HunyuanVideo, ACE-Step, Hunyuan3D, TRELLIS, and more — one tool for every media job in this report.
- **Freest route:** Free. GPL-3.0. Repo: `github.com/Comfy-Org/ComfyUI`.
- **Plugs into:** Everything — promos, arenas, entrance themes, avatars, MPersona media.

### 2. Images

| Model | License | Best for | VRAM |
|-------|---------|----------|------|
| **FLUX.1 schnell** (Black Forest Labs) | Apache-2.0 | Fast, free production images. 1–4 steps. | 8 GB |
| **FLUX.2 Klein 4B** | Apache-2.0 | Newer, smaller, strong quality | ~13 GB |
| **Qwen-Image** (Alibaba) | Apache-2.0 | Best text inside images (posters, logos, promo art) | 8–12 GB quantized |
| **SDXL** (Stability) | Open | Biggest ecosystem: LoRAs, fine-tunes, every style | 8 GB |
| **FLUX.1 Kontext Pro** | Non-commercial | Best image editing (edit an existing image by prompt) | 16 GB / API |

**Plugs into:** Company promos, arena art, posters, MPersona avatars, Bannon textures. (The Google Pro image workstream already covers Gemini/Nano Banana Pro — these are the free local side.)

### 3. Video

| Model | License | Best for | VRAM |
|-------|---------|----------|------|
| **Wan 2.2** (Alibaba) | Apache-2.0 | Best all-round open video. The 2026 standard. | 8–24 GB |
| **HunyuanVideo-1.5** (Tencent) | Open | Highest quality on a consumer card. 480p–1080p. | 14 GB |
| **LTX-2.5** (Lightricks) | Community license (free under $10M revenue) | Fastest + synced audio + multi-shot scenes with one character | High-end |
| **Mochi 1** (Genmo) | Apache-2.0 | Runs on a 12 GB card (RTX 3060 territory) | 12 GB |
| **Step-Video-T2V** (StepFun) | MIT | Largest open video model (30B). Cleanest license. | High-end |

**Plugs into:** Promo videos, entrance videos, Bannon trailers, MPersona video messages.

### 4. Music and sound

| Tool | License | Best for |
|------|---------|----------|
| **ACE-Step 1.5** | Apache-2.0 | Full songs from a prompt. The free Suno replacement. Runs on 8 GB VRAM, even on CPU. |
| **Stable Audio Open** (Stability) | Open | Sound effects and short music. |
| **MusicGen** (Meta) | Non-commercial weights | Music generation. Older, but proven. License bars commercial use — flagged honestly. |
| **DiffRhythm** | Open | Songs with lyrics, fast. |

**Plugs into:** Entrance themes, promo music, Bannon soundtrack, MPersona sound.

### 5. Talking avatars and editing

- **InfiniteTalk** — open source. Makes a face talk from audio. The free HeyGen replacement. Pairs with Forge3D avatars and MetaHuman faces.
- **DaVinci Resolve** — free tier is a full professional video editor (cut, color, sound, effects). The paid Studio version is a one-time $295. The free tier covers promo and trailer editing.
- **Blender** — already in hand. Video editing, 3D, compositing, all free.
- **FFmpeg** — free, the universal media converter. Already used across the workspace.
- **GIMP / Krita** — free image editors (GIMP for photos, Krita for art). The free Photoshop replacements.
- **Audacity** — free audio editor. Entrance-theme cleanup, voice editing.

---

## What the top games run on — cheat sheet

| Game / series | Engine | Physics | Animation | Takeaway for Bannon |
|---------------|--------|---------|-----------|---------------------|
| WWE 2K22+ | Proprietary (Visual Concepts) | Havok | NBA 2K scanning + mocap | Match with UE5 + Jolt + video mocap |
| GTA V / RDR2 | RAGE (Rockstar) | Euphoria + Bullet | Euphoria procedural | Match with Kickback/Physicanim + Jolt |
| EA Sports FC | Frostbite (EA-only) | Proprietary | Mocap + HyperMotion (video) | HyperMotion = video mocap; GVHMR is the free version |
| Tekken 8 | Unreal Engine 5 | UE Chaos | Mocap | Same engine Bannon uses — proof UE5 fits fighting games |
| Fortnite | Unreal Engine 5 | UE Chaos + Mass | Mocap + procedural | Mass crowds + UE5 pipeline, already in the repo |

---

## Suggested order (if Mars wants a sequence)

1. **Jolt on** (Bannon UE) — it is already a submodule. Smallest effort, biggest physics jump.
2. **MetaHuman test** — one wrestler face through MetaHuman Creator. Proves the better-than-Daz pipeline.
3. **Motion2MixamoRig test** — one fight clip to one animated GLB. Proves video-to-move.
4. **TRELLIS.2 + UniRig test** — one photo to one rigged model. Proves free generation. Needs a GPU.
5. **Graphiti alongside Mem0** — temporal memory for MPersona. Small wiring job, big feel change.
6. **ComfyUI stack** — promos and art start flowing immediately. Needs a GPU for the big models; FLUX schnell runs on 8 GB.
7. **Eden + ARMSX2** in the arcade app plan — the phone console gaps.
8. **Qwen voice stack** — after Batch 5 merges, upgrade Whisper/Piper to Qwen3-ASR/TTS.
9. **Kickback teardown** — study the active-ragdoll design, then build Bannon's version on Jolt.
10. **Euphoria hunt continues** — the weapons/physics lane owns it. Open fallbacks are ready if the real thing never surfaces.

---

## Sources and confidence

- Physics, engines, 3D, emulators, coding agents, TTS/STT, memory, and media sections are grounded in web searches run 2026-11-21 (guides and comparisons dated Sept–Nov 2026, plus GitHub repo pages).
- WWE 2K engine/physics facts come from 2K22 dev diaries and reporting (Havok integration, Visual Concepts rebuild, NBA 2K scanning).
- Already-in-place facts come from ~/MEMORY.md (read 2026-11-21).
- Items stated from general knowledge without a fresh search in this pass: MuJoCo license/repo, AccuRig free status, DaVinci Resolve free tier, RVO2, TressFX, Bevy. These are long-established facts, but a wiring lane should re-verify each one at pull time.
- Version numbers and prices move fast. Recheck every price, license, and release at the time of wiring.
- **Google GNM could not be verified.** Mars named it. This report does not guess what it is.
