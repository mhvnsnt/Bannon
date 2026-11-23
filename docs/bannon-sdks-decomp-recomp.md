# Bannon — SDKs / decomp / recomp projects to pull in and wire up

- Repo: `mhvnsnt/Bannon` (private)
- Date: 2026-11-22
- Owner direction, 2026-11-22: there might be SDKs out there from the modding community, or high-level industry-standard commercial SDKs, like decomped or recomped projects, that we could pull in and wire up.
- Method: public web search + repo/workspace files already in hand (`bannon-euphoria-endorphin-legit.md`, `bannon-systems-physics-mechanics.md`, `bannon-animations-plan.md`, `bannon-universal-animations-plan.md`, `bannon-2k26-show-universe-island.md`), 2026-11-22. Read-only. **No downloads of pirated game copies, no cracked/leaked commercial SDKs to ship as Bannon's own code.**
- Definitions, owner-corrected: **"cracked" = already cracked / decoded / extracted, so we don't have to do it from scratch — NOT cracked/leaked SDKs.** Every recomp/decomp below ships **code/tools only, no game files**. The rule in every one of them is the same: **bring your own legally owned copy** (disc / ISO / ROM / Xbox 360 files), build on your own PC, generated code stays local and is never committed. **No ROMs/ISOs in the Bannon repo** — server-side only for the Arcade, never in git.
- Decomp vs static recomp, in one line: **decompilation** rebuilds readable source from a game (slow, human, matching); **static recompilation** translates the game's machine code ahead of time into C/C++ and compiles it natively (fast to produce, unreadable, needs the original game at build/run time). Bannon wants both kinds of value: decomp gives readable systems/logic to study and port; recomp gives a native, moddable, inspectable running game to learn from and to extract from.

## 0. Headline — what to pull first

| # | Pull-in | Why it matters for Bannon | Cost / licence |
|---|---|---|---|
| 1 | **N64Recomp + N64ModernRuntime + RT64** (toolchain) | The engine behind the whole AKI wrestling recomp family (No Mercy, VPW2, WM2000, World Tour, Revenge, VPW64). Without it, none of §2.2 runs. | Free. N64Recomp MIT; RT64 MIT; N64ModernRuntime GPL-3.0 (so a built exe as a whole is GPL-3.0) |
| 2 | **PS2Recomp + paraLLEl-GS** (toolchain) | The engine behind Def Jam Vendetta, HCTP, Urban Reign, Soulcalibur III. | Free. PS2Recomp GPL-3.0 |
| 3 | **ReXGlue SDK** (Xbox 360 toolchain) | The engine behind WWE 2K14 / 2K16 recomps, SmackDown vs Raw 2007, Soulcalibur II HD, Tekken 6. The only route to a native 2K-era game. | Free. BSD-3-Clause |
| 4 | **WWFNoMercyRecomp + VPW2Recomp + AKI-Club/vpw2 decomp + VPWStudio** | The AKI engine itself — the closest thing to a readable wrestling-engine source Bannon has. VPW2: 98 wrestlers, 14,118 moves in Bannon's own inventory. | Free. VPWStudio MIT; VPW2 decomp — **no licence stated in README** (see §2.2); recomps — licence not verified, treat as code-only, do not redistribute generated game code |
| 5 | **Def Jam Vendetta recomp (already in hand) + HCTP recomp** | Two playable, moddable wrestling games, native on PC, with mod kits. Def Jam is AKI-derived; HCTP is the Yuke's SmackDown engine. | Free. Both GPL-3.0 |
| 6 | **Aurora Forge / Aurora CAK Foundry v1.7.5** | The only free, verified 2K26 CAK extractor/baker found. This is Bannon's 2K26 "decomp" route, because there is **no public 2K26 decomp/recomp** (see §2.5). | Free (Patreon post, $0). Licence not verified — treat as tool, not code to vendor |
| 7 | **AnimIT (already vendored) + CakeView/CakeHook + Tribute + Gorilla** | AnimIT is Bannon's 2K26 clip decoder. The other three are the 2K26 modding toolchain — gated, see §3. | AnimIT MIT, already in. Others: Patreon-gated / free posts exist, prices conflict — verify at pull time |
| 8 | **UE5 built-ins (Physical Animation / Physics Control / Pose Search / Game Animation Sample)** | The licensable commercial route to Euphoria-level behaviour. Free with the engine. | Free to download; 5% royalty over $1M lifetime gross per product |
| 9 | **Rapier (already pinned 0.14.0) + Jolt (native lane) + Godot (MIT, fallback engine)** | Physics. Do not re-pull Rapier, do not bump it. | Free. Rapier Apache-2.0/MIT; Jolt MIT; Godot MIT |
| 10 | **Wwise Indie / FMOD Indie (audio, later)** | Crowd, entrances, commentary audio. Both free at indie scale. | Free under thresholds in §4.4; $8k / $2k at the next tier |

## 1. The toolchains — pull these before any single game

These are not games. They are the SDKs every recomp in §2 is built on. Pulling a game recomp without its toolchain is useless; pulling the toolchain once unlocks the whole family.

### 1.1 N64Recomp — N64 static recompiler
- Source: `N64Recomp/N64Recomp` — https://github.com/N64Recomp/N64Recomp
- Licence: **MIT** (permissive; covers the recompiler source, not the N64 binaries fed to it, not runtimes or game code in other repos).
- Status: stable, ~8,400 stars, last activity 2026-11-03 (per Recompendium, 2026-11-22). Version 0.9.2 (Feb 2026).
- What it does: takes an N64 MIPS binary + an ELF symbol list, splits it into functions, emits one C function per input function, which you compile with any C compiler. It is a recompiler, not an emulator. It needs a decompilation/disassembly to exist already for symbols.
- What Bannon gets: the ability to build/run/study every AKI N64 wrestling game natively on PC, and to hook/mod functions (the No Mercy recomp's mods menu, free camera, frame interpolation and ray-tracing hooks are all built this way).
- Pull-in step: clone `N64Recomp/N64Recomp`, build per its README. Do not vendor it into Bannon's web repo — it is a native Windows/Linux toolchain, not a web library. Use it on the VM/build machine to produce the AKI recomps in §2.2, then study/port their logic into Bannon.
- Companion runtimes (same family, separate repos): **N64ModernRuntime** (GPL-3.0 — a built exe linking it falls under GPL-3.0 as a whole) and **RT64** (MIT renderer). Both are named in the No Mercy / Rampage recomp READMEs.

### 1.2 PS2Recomp — PS2 static recompiler
- Source: `ran-j/PS2Recomp` — https://github.com/ran-j/PS2Recomp
- Licence: **GPL-3.0**.
- Status: experimental (author's own word), ~3,889 stars, 256 forks (per RepoRadar, 2026-11-22). Modules: `ps2xAnalyzer`, `ps2xRecomp`, `ps2xRuntime`, `ps2xIOP`. Recommended workflow is a Ghidra export for retail/stripped ELFs. Limits documented upstream: VU/GS performance "very bad", hardware emulation partial, many paths stubbed.
- What it does: statically recompiles PS2 ELF binaries (Emotion Engine MIPS R5900 + MMI/VU0) into C++, with a separate IOP path and HLE stubs. No game binaries, firmware or Sony material included — port authors supply legally obtained PS2 ELFs.
- What Bannon gets: native Def Jam Vendetta, HCTP, Urban Reign, Soulcalibur III on PC, with readable-ish generated C++ per function to study.
- Pull-in step: `git clone --recurse-submodules https://github.com/ran-j/PS2Recomp.git` (upstream instruction). Per-game projects pin it as a submodule (Def Jam and HCTP both do). Do not vendor into the web repo; build-machine toolchain.

### 1.3 ReXGlue SDK — Xbox 360 static recompilation
- Source: ReXGlue SDK by Tom Clay. No single canonical GitHub URL was returned by search in this sweep — per-game projects fetch it as a named SDK zip / submodule (see WWE 2K14/2K16 READMEs). **Do not guess a URL; take it from the per-game project's BUILDING.md at pull time.**
- Licence: **BSD-3-Clause** (stated in the WWE 2K16, Gears of War 3, Ridge Racer 6, Guardian Heroes and Rumble Roses XX recomps, all of which credit "ReXGlue SDK by Tom Clay (BSD 3-Clause), derived from Xenia").
- Status: v0.10.0 is the pinned version across the 2026 recomps. Active, October–November 2026 releases.
- What it does: translates Xbox 360 PowerPC `default.xex` to C++ ahead of time, runs it on a runtime derived from Xenia (Xenos renderer, Direct3D 12 / Vulkan).
- What Bannon gets: the **only** verified route to a native WWE 2K-era game (2K14, 2K16, SmackDown vs Raw 2007) and to Tekken 6 / Soulcalibur II HD. If Bannon ever wants to study a 2K engine running natively instead of extracting its files blind, this is the toolchain.
- Pull-in step: follow the per-game project's BUILDING.md (e.g. WWE 2K14 recomp) — SDK zip + patches + Clang/CMake/Ninja. Build-machine only.

### 1.4 PSXRecomp / psxrecomp — PS1 static recompiler
- Source: `RetroPortingToolKit/psxrecomp` (upstream) and forks (e.g. TekRantGaming's fork, pinned by the Simpsons Wrestling recomp).
- Licence: **not cleanly verified in this sweep.** The Simpsons Wrestling case study states its pinned psxrecomp fork carries the **PolyForm Noncommercial 1.0.0** licence, and the project itself has no LICENSE file. Treat as **non-commercial only until the upstream licence is read at pull time** — do not vendor it into a commercial Bannon build on an assumption.
- What it does: translates PS1 MIPS R3000A code to C, with a hardware-accurate runtime (bundled OpenBIOS as default, so a retail BIOS is not normally required, per that case study).
- What Bannon gets: Tekken 3 (PS1) natively, plus the PS1 wrestling/fighting family. See §2.3.
- Pull-in step: read the upstream licence first; if PolyForm Noncommercial, use it as a study/build tool on the build machine only, never as shipped code.

### 1.5 Other toolchain notes (verified in passing)
- **XenonRecomp** — Xbox 360 static recompiler, named alongside N64Recomp/PS2Recomp/ReXGlue in the recompiled-games list. No licence/status verified in this sweep — lead only.
- **DolRecomp** — GameCube/Wii static recompiler, named in the retro-decomp reference. No licence/status verified — lead only.
- **cafe-recomp** — Wii U recompiler, used by Tekken Tag 2 Ultimate Edition. No licence verified — lead only.
- **RecompLauncher / Quiver Launcher** — catalogues/launchers for community recomps (378 projects in the recompiled-games list, 103 working / 180 beta / 80 early as of 2026-11-11; list itself CC BY 4.0). Useful as a **discovery index**, not a pull-in: always pull from the game's own repo, never from a launcher mirror.
- **decomp.wtf** — AI decomp tool, MIT, **archived/discontinued** by its author. Not a pull-in; note that many decomp communities do not accept AI-written contributions — disclose AI use if contributing upstream.

## 2. Game-specific decomp / recomp projects

### 2.1 Def Jam Vendetta — already in hand, the template
- Recomp: `jcsix694/def-jam-vendetta-recomp` — https://github.com/jcsix694/def-jam-vendetta-recomp
- Licence: **GPL-3.0**.
- Status: **working**, v0.7.3, Nov 19 2026, 57 stars, last push Nov 19 2026. Created Oct 6 2026.
- What it provides: Def Jam Vendetta (PS2, USA, SLUS-20639) as a native Windows program, built on your PC from your own disc. PS2Recomp translates the code to C++; paraLLEl-GS redraws the graphics chip on Vulkan (up to 16x resolution); widescreen matches; 4 players; a mod kit with a Blender plugin for models; per-project mods and saves.
- Bannon status: **already in hand** — `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip` (51 MB, real zip) and `def-jam-vendetta-recomp-master/` are on disk, and the repo already wires it as `FACE_CLUB_6` / `SIXSIDED_BANNON` fallback (see `bannon-branded-rings-rebrand.md`). Do not re-download it.
- What Bannon gets from it: (a) the six-sided Face Club ring, already wired; (b) the AKI-derived fighting engine running natively, to study grapple/move timing against Bannon's own engine; (c) the mod-kit pattern (Blender plugin + per-project mods) as a template for Bannon's own creator modding.
- Pull-in step: none for the code — it is in hand. Next step is the one already in the queue: build it on the build machine from the owner's own SLUS-20639 disc, verify the Face Club ring in-game, and study its grapple system against BANNON_K26.
- Matching decomp: `Cwf1997/defjamvendetta` — "A decompilation project of Def Jam: Vendetta for PlayStation 2", pushed Dec 27 2025 (per unbaked.games). **Licence not verified in this sweep** — read it before using its code. Use: readable source for the same engine, where the recomp's generated C++ is unreadable.

### 2.2 AKI N64 wrestling family — the highest-value decomp/recomp cluster for Bannon
All of these are by the same author/family (jessetbh, except VPW2/Grix) and share the N64Recomp + N64ModernRuntime + RT64 stack. All are **beta / pre-release**, all need your own ROM, none include game assets.

| Game | Project | Status (2026-11-22) | What Bannon gets |
|---|---|---|---|
| **WWF No Mercy** (N64, 2000) | `jessetbh/WWFNoMercyRecomp` — https://github.com/jessetbh/WWFNoMercyRecomp | Beta, 50 stars, pushed Nov 15 2026. v0.3.2 prerelease. Menus, matches, sound, rumble, flash saves work. 30/60/120 fps frame interpolation, ray tracing (experimental, D3D12), CRT filter, mods menu (free camera, cheats, Quick Match), ROM-hack patch mods. Needs USA Rev 1 ROM, SHA1 `91CEE3D096F4A76644D8B35B9AEAD6448909ABD1`. | The AKI engine at its peak, running natively. Move/animation timing, grapple system, and match logic to study against Bannon's 2K26 clips. Fifth in the family after World Tour, Revenge, WM2000, VPW64. |
| **Virtual Pro Wrestling 2** (N64, 2000) | `VPW2Recomp` (Grix / jessetbh family) + decomp `AKI-Club/vpw2` — https://github.com/AKI-Club/vpw2 | Recomp: 12 stars, v0.1.0 (Windows), Jul 18 2026, pushed Nov 15 2026. Beta: working matches, two-controller input, audio, persistent SRAM saves. Needs clean Japanese ROM; English translations as patch mods only. Decomp: 30 stars, pushed Nov 12 2026, **in progress, no licence stated in README**, Assembly, needs baserom.z64 SHA-1 `82dd25a044689eab57ab362fe10c0da6388c217a`, Linux/WSL2 + MIPS GCC. | **The most important one for Bannon.** VPW2 is already Bannon's second animation source (98 wrestlers, 14,118 moves, 6,291 clips, PR #128 open). A matching decomp + a native recomp together give readable engine source *and* a running game. |
| **WWF WrestleMania 2000** | Same family (jessetbh) | Beta, pre-release builds. No Mercy's direct predecessor; the family shares runtime stack and conventions. | AKI engine evolution: WM2000 → No Mercy diff is the clearest readable lesson in what AKI changed. |
| **WCW vs. nWo World Tour / WCW/nWo Revenge / Virtual Pro Wrestling 64** | Same family (jessetbh) | Beta, pre-release builds. Revenge: file table 100% marked (VPWStudio). | The earlier AKI engine, simpler, easier to read. World Tour is the root of the family tree. |
| **VPW2 decomp tooling** | `AKI-Club/VPWStudio` — https://github.com/AKI-Club/VPWStudio | **MIT**, C#, pre-Alpha Preview 36 (v0.0.0.36). Supports all six AKI N64 games, all regions/revisions. File Table Editor, AkiArchive Viewer, costume editors, texture preview/PNG export. Needs .NET Framework 4.7.2, OpenGL 3. **Incomplete by its own README ("patience and understanding").** | The tool that *made* the VPW2 decomp possible. Bannon's VPW2 lane should use VPWStudio to read/export VPW2 files instead of writing its own parsers. Also: `akiarc`, `akitext`, `vpw2romid`, `vpwspal`, `menubg` (AKI-Club org tools). |

- Pull-in steps (in order): (1) clone N64Recomp + N64ModernRuntime + RT64 (§1.1); (2) clone `WWFNoMercyRecomp` and `VPW2Recomp`, build each from the owner's own ROMs on the build machine; (3) clone `AKI-Club/vpw2` and `AKI-Club/VPWStudio` (MIT) — VPWStudio is the one to vendor/reference first, because it is MIT and it is a tool, not game code; (4) feed the VPW2 decomp's labelled functions into Bannon's VPW2 lane (PR #128) as the readable reference for move/animation formats.
- Licence caution: the VPW2 decomp README names **no licence**. Do not copy its code into Bannon until a licence is confirmed with the project. Study it, cite it, port the *understanding* — same rule as the no-licence Rapier ragdoll repos in the Euphoria file.
- Note on the AKI-Club history: the VPW2 decomp author posted an "Indefinite Suspension of AKI hacking-related activities" (May 19 2026) and says the decomp is stalled under his watch. The recomp family (jessetbh, June–July 2026) is the live line now. Pull from the live line.

### 2.3 Tekken family
| Game | Project | Status | Bannon use |
|---|---|---|---|
| **Tekken 3** (PS1/Arcade) | `FishB0nes98/Tekken3Recompiled` — static recomp, PSXRecomp + recomp-ui, CMake/Ninja, 88 stars, pushed Sep 23 2026. Hybrid preview: Jun Kazama, widescreen, custom skins, local asset import tools. Plus `n0madic/Tekken3Remake` — Godot 4.7 reimplementation, 52 stars, pushed Nov 14 2026, "built from study of original code, frame-by-frame". Plus `Tekken3-PC` (6 stars), `tekken3` / `Tekken3-xport` (AI-assisted decomp, 1–3 stars). | Tekken is already in Bannon's animation inventory (383 clips, all PARTIAL, single-fighter, no receiver, root x/z dropped in v1). A native Tekken 3 gives a running reference for how those clips *should* move, and the Godot remake gives readable reimplementation logic. |
| **Tekken: Dark Resurrection** (PSP) | `gasparegas/tkdr-recomp` — https://github.com/gasparegas/tkdr-recomp | Native + WebAssembly, 60 fps, up to 4× resolution, in-browser recompiler. Needs own UMD ULUS-10139 v1.00 ISO/CSO + decrypted EBOOT (PPSSPP dumps it). Created Oct 11 2026. | The only Tekken recomp that runs **in a browser** (WebAssembly). Directly relevant to Bannon's web build: it proves a recompiled fighting game can run in the browser at 60 fps. Study its WebAssembly pipeline, do not copy its game code. |
| **Tekken 6** (Arcade/Xbox 360) | `mahmoud-mess/tekken6-recomp` — 93 stars, pushed Nov 11 2026, ReXGlue. Downstream: Tekken 6 Native Online (GGPO rollback netplay, Qt 6, 34 stars). Plus `Azazel6` (PSP, Android, 10 stars), `sys3xx-recomp` (System 357/369 arcade, 2 stars). | Tekken 6 is in Bannon's Arcade inventory (12 no-pipeline games). ReXGlue route, same toolchain as WWE 2K14/2K16. |
| **Tekken Tag Tournament 2** (Wii U) | `Petexy/Tekken-Tag-2-Ultimate-Edition` — cafe-recomp, PowerPC → C++, Vulkan, Linux. Needs European v16 `.wua` only. | Arcade inventory game. Every function is a replaceable C++ function — the most moddable Tekken in the list. |
| **Tekken 5: Devil Within** | `MrPrinceYL/devilwithin-coop` — 2 stars, Rust + Bevy, Ghidra, work in progress, Devil Within mode only. Needs Tekken 5 USA SLUS-21059. | Co-op hooks + mod menu + reconstructed dev menus — the *pattern* for adding co-op/mod menus to a recomp is the pull, not the game. |

### 2.4 Other fighting / wrestling recomps in the Arcade inventory
| Game | Project | Status | Bannon use |
|---|---|---|---|
| **WWE SmackDown! Here Comes the Pain** (PS2) | `BigDaddyJRich/hctp-recomp` — https://github.com/BigDaddyJRich/hctp-recomp | **GPL-3.0**, 70 stars, v0.3.7, Nov 21 2026, created Oct 13 2026. PS2Recomp + native Direct3D 11 renderer. Exhibition, Season, entrances, commentary at 60 fps; **PPV and online do not work yet**. Needs own USA disc SLUS-20787, Windows 10/11, AVX2, 16 GB RAM, 15 GB free, 30–90 min first build. | The Yuke's SmackDown engine, native on PC, with Season mode working. The closest running reference to a WWE career/season system Bannon can study. HCTP-specific code lives in HCTP-named directories; `config_hctp/` is function names/stub lists only. |
| **Urban Reign** (PS2) | `thiagordsfx/urban-reign-recomp` | v1.4.1, 65–88 stars, PS2Recomp, Windows/Linux. 60 fps incl. 8-fighter brawls, 1×–8× resolution, HD texture packs (PCSX2 format), SDL3 controllers, multitap to 8 players, `.pnach` mods. Needs own USA disc SLUS-21209. | Multi-fighter brawls (up to 8) at 60 fps — the stress case Bannon's crowd/ring engine has to survive. HD texture-pack pattern is directly reusable. |
| **Soulcalibur II HD** (Xbox 360) / **Soulcalibur II** (GameCube) / **Soulcalibur III** (PS2) | SC2 HD: `n0madic/soulcalibur2hd-recomp` (ReXGlue, 45 stars, experimental). SC2 GC: `jackpoison-prog/RingOut` (182 stars). SC3: `Arzaroth/SoulCaliburIII_Recomp` (PS2Recomp, 60 fps Linux, Windows in testing, no release). | Weapon-based fighting, ring-outs — the ring-out / out-of-ring logic maps onto Bannon's count-out / outside-the-ring systems. Ring Out (182 stars) is the most-starred of the three. |
| **WWE SmackDown vs. Raw 2007** (Xbox 360) | ReXGlue recomp, named in the recompiled-games list and in AwesomeREA case studies. **No repo URL verified in this sweep** — lead only, do not cite a URL until it is opened. | 2K-era SmackDown engine on the same toolchain as 2K14/2K16. |
| **TNA iMPACT!** (Xbox 360) | RecompLauncher lists "TNA iMPACT! Recompiled" (Xbox 360). **No repo URL verified** — lead only. | Arcade inventory game; Midway's wrestling engine. |
| **WWE '12** (Xbox 360) | RecompLauncher lists "WWE '12 PC" (Xbox 360). **No repo URL verified** — lead only. | The bridge between HCTP-era and 2K-era WWE engines. |
| **The Simpsons Wrestling** (PS1) | `TekRantGaming/simpsons-wrestling-recompiled` — psxrecomp, 38 stars, v1.0.0. **No LICENSE file in the project; pinned psxrecomp fork is PolyForm Noncommercial 1.0.0.** | Not a Bannon source — included as the licence warning case for §1.4: a fun recomp with no usable licence. Do not pull its code. |

### 2.5 WWE 2K26 — there is no public decomp/recomp. The route is CAK extraction.
- **Finding: no public WWE 2K26 decompilation or recompilation project was found in this sweep.** Searches for "WWE 2K decompilation/recompilation" return only the Xbox 360-era projects (2K14, 2K16) in §2.4. 2K26 is a current, 142 GiB PC game (SteamDB depot 3717071: 15 `.cak` files, 113.90 GiB; 95 `.pck` files, 27.16 GiB; last public update Nov 18 2026). It is not a console game with a recompiler toolchain, and nobody has published a decomp of it.
- **What exists instead — the extraction toolchain, already in Bannon's orbit:**
  - **Aurora Forge / Aurora CAK Foundry v1.7.5** — free, standalone WWE 2K26 CAK browser / extractor / rebuilder / baker / verifier. Release: https://github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool/releases/tag/v1.7.5 (per the author's Patreon post). Tested on all 15 CAKs from the original 2K26 release and v1.14, including the different `bakedfile100.cak` in each version. Real stored and Oodle-compressed extraction passed on both tested installations. The baker derives the filename-dependent FDIR v9.9 key, writes protected payloads and game-style catalog metadata, handles `_textures.tdb`, and reopens the finished CAK to compare every stored payload byte-for-byte. **The tool never edits an original game CAK; the user's own 2K26 installation supplies Oodle; no WWE files or Oodle DLL are included.** The author states he built the free extractor after finding PWM was charging for basic archive extraction. Aurora Forge itself is a free, portable Windows workspace (project tools, DDS↔PNG, Mod File Inspector, Character Viewer, Face Calibration, tutorials, 25 searchable lessons in v1.6 covering character creation, textures, arenas, entrance music, CakeView, CakeHook, Tribute, DDS conversion, file inspection, installation, testing).
  - **Licence for Aurora Forge: not verified in this sweep.** It is distributed free on Patreon/GitHub, but no licence was returned. Treat it as a **tool to run**, not code to vendor into Bannon, until its licence is read.
  - **Bannon's own coverage, from `bannon-2k26-show-universe-island.md` (docs/2K26-COVERAGE.md, 2026-11-20):** 52,119 files / 60.71 GB mapped (38.5% upper bound), 7,100 files / 2.90 GB extracted (≤1.8%), ~0.36 GB decoded (≤0.2%), 0 merged; 7 unknown CAKs (95.94 GB); 15th Steam CAK. Community sources cited there: Aurora CAK Foundry, PortIT/BakeIT, AnimIT, SteamDB. **This is the "cracked" base the owner means** — already extracted/decoded, so Bannon does not start from scratch. The pull-in step is to run Aurora CAK Foundry on the VM against the owner's own 2K26 install, in the order the coverage doc sets, not to go looking for a 2K26 decomp that does not exist.
  - **PortIT / BakeIT** — named in the coverage doc as community sources. No URL/licence verified in this sweep — lead only.
- **Do not chase a 2K26 decomp.** If one appears, it will appear in the recompiled-games list / RecompLauncher first. Until then, Aurora + AnimIT + the repo's own extraction lane *is* the 2K26 SDK.

### 2.6 Fire Pro Wrestling — no decomp, but a modding framework
- **No Fire Pro decompilation project was found in this sweep.** What exists:
  - **PWGR (Pro Wrestling Game Revolution)** — Mike DG's modding framework/patching tool for Fire Pro Wrestling World. C# / .NET, assembly patching + memory manipulation, mod management (enable/disable per feature), logging for debugging. Source: https://www.mikedg.com/projects/pwgr/ — **no repo URL or licence verified in this sweep.** Lead only; open the page and read the licence before pulling anything.
  - **Fire Pro Wrestling World: Parts Craft** — official Steam DLC (app 1120550) that exports wrestler part data to edit/share on the Workshop. This is the *official* SDK-equivalent for Fire Pro: "similar to actual developer tools and a steep learning curve", per Steam. Price not verified in this sweep — check Steam at pull time.
  - Fire Pro's value to Bannon is its **logic system** (personality logic, edit parts, Workshop sharing), already inventoried in the universal-animations plan as "specs/logic only, no clip count found". PWGR/Parts Craft are the routes to more of it, not a decomp.

## 3. Modding-community SDKs / toolkits (WWE 2K)

### 3.1 Tribute — 2K mod installer
- What it is: the mod installer for WWE 2K on PC. Create Character Wizard, bake mods into the game, GFX/music/entrance install.
- Price, verified: **Basic / Limited — free, 200 mod slots**, fewer features/support. **Patreon — 400 mod slots**, more features, regular updates/hotfixes. (Per the 2K25 tutorial quoted in search, and the paid-mods watchlist.)
- Pull-in: Tribute Basic (free) is enough to *install* mods for study. The Patreon tier is on the **paid watchlist** (`bannon-paid-mods-watchlist.md`) — one-time list, wait for free or pay later, do not keep checking. Do not buy it in this lane.

### 3.2 CakeView / CakeHook / CakeInstaller — Pro Wrestling Mods (PWM)
- What they are: CakeView is the 2K mod viewer/baker (materials, models, textures); CakeHook is the runtime hook (camera mods, LODs, first-person camera, 60 fps enabler); CakeInstaller is the new delivery/update tool for both.
- Price — **conflicting sources, report both:** Operation Sports (2026) says "most of the mod installers, such as Tribute or CakeView, require a Patreon subscription to download" and "we are unaware of any free installer similar to Tribute or CakeView". PWM's own Patreon posts list **Price: 0 USD** for "CakeInstaller, SDB Editor", "CakeView 26 & Cakehook", "Cakeview Direct Download" and "Cakehook 2.7.3" (PatreonStats mirror, Apr 2026). PWM Patreon tiers are $5 / $10 / $20 / $30 per month (Advocate / All-Elite / PWM Champion / PWM Icon). **Treat as Patreon-gated in practice, with free public-release posts existing — verify at pull time, do not assume either way.**
- What Bannon gets: CakeView is what bakes 2K26 mods into the game — without it, the mod files in `~/workspace/bannon-mods/` are inert archives. Gorilla Model Formatter *requires* CakeView. The First-Person Camera mod requires CakeHook 3.0.2 (or the free CakeHook).
- Pull-in step: get CakeView/CakeHook via the PWM Patreon free public-release posts first; if they are gated when you try, record the gate and put the paid tier on the watchlist — do not pay in this lane. **Note: a browser task is already running (2026-11-22) to download the 9 failed Drive packs via prowrestlingmods.io / Steam login; CakeView is a dependency of using them, not of downloading them.**

### 3.3 Gorilla Model Formatter — free, verified
- Source: GORILLA Modding Tools, Patreon post "FREE Gorilla Model Formatter 1.1.2", Oct 14 2026 — https://www.patreon.com/GorillaModding/posts/free-gorilla-1-1-172064636 — **Price: 0 USD**.
- What it does: converts WWE 2K25/2K24 wrestler mods to 2K26 in one click, no Blender. Converts model, skeleton and skin weights to the 2K26 format. Needs CakeView (select `CakeView.exe` on first run). Cloth pieces with their own data files, and physics files from games older than 2K25, do not move yet.
- Pull-in step: download the free post, point it at CakeView, use it to convert any 2K25 wrestler mod Bannon pulls in. This is the cheapest verified 2K26 model pipeline in the list.

### 3.4 Aurora Forge — free, verified (see §2.5)
- Free, portable Windows workspace for 2K26 modding + free CAK extractor + (v1.7.5) standalone CAK Foundry baker/verifier. The 2K26 extraction SDK. Licence not verified — tool, not vendored code.

### 3.5 dotDiscovery / Meta — mentioned, not verified
- "dotDiscovery Meta 13" appears in the Tribute 26 tutorial as the baking tool behind the shiny/black texture bug, with a Material Editor workaround (open `basemodel.mtls` / `attire.mtls`, save to regenerate). No price, licence or download URL verified in this sweep — lead only.

## 4. High-level industry-standard commercial SDKs that ARE obtainable

### 4.1 Engines
| SDK | Licence / price (verified 2026-11-22) | What Bannon gets | Pull-in step |
|---|---|---|---|
| **Unreal Engine 5** (5.8.2 in Bannon's UE lane) | Free to download. **5% royalty on lifetime gross revenue above $1M per product** (3.5% while Launch Everywhere with Epic applies). Non-game commercial use over $1M/yr: $1,850/seat/yr. Source-available on GitHub. | The closest thing to commercial Euphoria, free with the engine: Physical Animation Component, Physics Control Component/Asset, Pose Search / Motion Matching, Control Rig + Locomotor + FBIK, Game Animation Sample (free on Fab, 500+ animations, Ragdoll Pawn with fall protection/injury/flailing/rolling). See `bannon-euphoria-endorphin-legit.md` §2.1 for the full recipe. | Already the UE lane's engine. Blocker: UE never compiled — Phase 0 is a UE 5.8 build machine. No UE5 work can be proved until that exists. |
| **Unity 6** | **Personal: $0 under $200,000 annual revenue/funding. Pro: $2,310/seat/year** ($210/mo; +5% Jan 12 2026). Enterprise above $25M, custom. Runtime Fee cancelled Sep 2024 — no per-install fee. | C# engine, mobile/web/console, Asset Store (PuppetMaster lives here — but see §4.3, Unity-only). Bannon is not a Unity project; Unity is a *fallback* engine and a benchmark, not a pull-in for the current web/UE stack. | Do not pull unless the owner switches engines. Note: Unity 6.3 LTS no longer includes Havok Physics on Pro. |
| **Godot 4.7.2** | **MIT, 100% free, no royalties, no fees ever.** | Free engine with Jolt as default 3D physics from 4.4 onward. The no-royalty fallback if UE's royalty ever matters, and the engine the Tekken 3 remake (`n0madic/Tekken3Remake`) is built on. Console export needs a third-party porting vendor. | Do not pull as Bannon's engine now — Bannon is Three.js/Rapier (web) + UE5 (native). Keep as the documented fallback. |
| **Bevy / O3DE / Defold** | Bevy MIT/Apache-2.0, free. O3DE Apache-2.0/MIT, free. Defold free under Defold Licence. | Rust/ECS (Bevy, Rapier via crates) and large-3D modular (O3DE) alternatives. Not Bannon's stack. | Leads only. Do not pull. |

### 4.2 Physics SDKs
| SDK | Licence / price | Bannon status |
|---|---|---|
| **Rapier** | Apache-2.0 / MIT. npm latest 0.21.0 (2026-09-25). | **Already in Bannon, pinned at 0.14.0 (DI-04). Do NOT bump to 0.21.0.** Pullable unused features: soft bodies, snapshotting, determinism, ragdoll joint motors (`configureMotorPosition`, ForceBased model). See `bannon-systems-physics-mechanics.md`. |
| **Jolt Physics 5.7.0** | **MIT.** C++, multi-core, ships in Horizon Forbidden West / Death Stranding 2; Godot 4.4+ default. | Native lane already vendoring it (325M). **Not for web.** Do not duplicate on web. |
| **Havok Physics** | Proprietary, Microsoft. **2025 new pricing: $50,000 one-time per title for budgets under $20M** (reported, via Daily.dev / Wikipedia; larger projects quoted). Havok Physics for Unity: free to download from Package Manager; Personal/Plus free to use, Pro needs a Havok subscription from the Asset Store. | **Do not buy.** Rapier (web) + Jolt (native) + UE Chaos (UE lane) already cover Bannon's physics. Havok is the gold-standard name to cite in a licensing conversation, not a purchase. **Havok Behavior / Havok Animation Studio: discontinued, closed — no action.** |
| **PhysX** | BSD 3-Clause, open source (NVIDIA). | Teardown/study only (repo has `teardown-physx-havok.md`). Articulations noted for native/UE side. Nothing transfers directly to Rapier (no articulations). |
| **Bullet / MuJoCo** | Bullet zlib; MuJoCo Apache-2.0. | Teardown/study only. |
| **Chaos Physics** | Included in UE5. | UE lane's physics — already there when UE compiles. |

### 4.3 Animation / ragdoll SDKs (commercial, obtainable)
| SDK | Licence / price | Verdict for Bannon |
|---|---|---|
| **Cascadeur** (Nekki) | Free $0 (non-commercial, `.casc` export only). **Indie $19/mo or $8/mo annual ($96/yr)**, commercial under $100k/yr, FBX/DAE/USD/glTF export. **Pro $49/mo or $33/mo annual ($396/yr)**, unlimited commercial. Current 2026.2. | The modern Endorphin successor, offline authoring only. Nice-to-have for fixing clips offline. **No spend without the owner's word** — free tier is enough to evaluate. See `bannon-euphoria-endorphin-legit.md` §2.2. |
| **RootMotion PuppetMaster** | Unity Asset Store, v1.5 (Apr 10 2026). **$90 list, $45 on sale** (Black Friday 2026, ends Dec 9 2026). 4.7★ (221 reviews). | **Not usable for Bannon — Unity-only.** Benchmark only; steal its Baker concept (record ragdoll to clips) as a pipeline idea. Do not buy it for Bannon's stack. |
| **Euphoria / Endorphin / Morpheme** | **CLOSED / UNBUYABLE.** Euphoria licensing ceased by 2017 (Zynga closed Oxford Oct 2017; Take-Two acquired Zynga May 2022, ~$12.7B). Endorphin discontinued 2014 (full version was $9,495 in 2006); Learning Edition 2.7.1 on Internet Archive has export disabled, non-commercial only. Morpheme closed. | **Do not pull, do not chase.** There is no SDK, source, price list or licensing contact. The legitimate route is UE5's built-ins + the open stack (§4.1–4.2 + §5). See `bannon-euphoria-endorphin-legit.md` §1. |
| **Open active-ragdoll stack** | `sergioabreu-g/active-ragdolls` Apache-2.0; `hobogalaxy/UnityActiveRagdoll` MIT; `mfirmin/SimbiconJS` MIT; `orangeduck/Motion-Matching` MIT. | The web foundation for Euphoria-level behaviour. Already in the Euphoria file; not re-verified here. `mattvb91/rapierjs-ragdoll` and `epol1/trr` have **no licence — reference only, do not copy code**. |

### 4.4 Audio SDKs (for later, not now)
| SDK | Licence / price (verified 2026-11-22, via vendor pricing pages as reported Nov 2026) | Bannon use |
|---|---|---|
| **Wwise** (Audiokinetic) | **Indie: free, production budget under $250,000**, full platform access, unlimited sounds. **Pro: from $8,000** ($250k–$2M budget). **Premium: from $25,000; Platinum: from $45,000** (over $2M). Free trial limited to 200 media assets. | AAA standard (~70% of large-budget productions). Crowd chants, entrance themes, commentary, adaptive arena audio. Free at Bannon's current scale — evaluate when audio work starts, not now. |
| **FMOD** (Firelight) | **Free Indie: under $200,000 annual revenue AND under $600,000 development budget. Indie: $2,000/title. Basic: $6,000/title. Premium: $18,000/title.** FMOD logo required. | Indie-friendly, DAW-like Studio, Unity's built-in audio runs on FMOD infrastructure. Same timing as Wwise: evaluate when audio work starts. |
| **UE5 MetaSounds / Unity Audio** | Included with the engine, $0. | The $0 default. MetaSounds is the UE lane's audio; no separate SDK needed. |

## 5. Already in Bannon — do not re-pull

| Item | Where it lives in Bannon | Status |
|---|---|---|
| **AnimIT K26 decoder** | `tools/2k26-clips-animit/` — vendored, **isMrSUL/AnimIT, MIT, commit `0fb2c28`, release 2.1.0**. 8 decoder `.cs` files verbatim + Bannon's .NET 8 headless harness. | 169 clips decoded, 97 landed (71.1 MB), 26 motions. The only known full 2K26 keyframe decoder. Do not look for another one. |
| **Rapier 0.14.0** | Web engine, pinned (DI-04). | Do NOT bump to 0.21.0 (PR #322 conflict). |
| **Jolt 5.7.0** | Native lane vendoring (325M). | Native/UE side only. |
| **CCDIKSolver** | Vendored, MIT. | IK, already in. |
| **EmulatorJS 4.2.3** | `arcade/`, Bannon Arcade / Universal Console, live at `http://132.145.194.139/`, 30 games. **GPL-3.0.** | Already in, self-hosted. No ROMs in repo. Do not re-pull; upgrade only when the Arcade lane says so. |
| **Def Jam Vendetta recomp** | `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip` + `def-jam-vendetta-recomp-master/`, and repo wiring as `FACE_CLUB_6`. GPL-3.0. | Already in hand. |
| **UE5 5.8.2** | UE lane. | Engine present, never compiled — Phase 0 is a build machine. |
| **2K26 extracted/decoded files** | `assets/moves/2k26/clips-animit/`, `arenaprofiles-2k26.json` (37 profiles), ring-kit GLBs, `selection-all-verified.json` (932 moves / 4,829 clips). Coverage: 52,119 files mapped, 7,100 extracted, ~0.36 GB decoded (2026-11-20). | The "already cracked" base. Keep extracting in coverage-doc order; do not restart it. |
| **Wrestling Empire engine logic** | PR #140 (open, stacked on #120), decompiled logic, no clip bank. | Already owned as a lane; do not re-pull. |

## 6. What NOT to pull

- **Pirated game copies / repacks / torrents.** A search in this sweep returned torrent listings for WWE 2K26 (128–142 GB repacks). **Not used, not linked, not downloaded.** Bannon works from the owner's own Steam install and the already-extracted files. A "full game" download is not an SDK and is not a pull-in.
- **Cracked/leaked commercial SDKs.** No source for a leaked Euphoria/Endorphin/Havok SDK was sought or listed. There is nothing to pull there — those products are discontinued/closed, and a leaked copy carries no licence and cannot ship in a commercial game.
- **No-licence repos.** `mattvb91/rapierjs-ragdoll`, `epol1/trr` (reference only); VPW2 decomp (no licence stated); Simpsons Wrestling recomp (no LICENSE file; psxrecomp fork PolyForm Noncommercial). Study the patterns, reimplement — do not copy the code into Bannon until a licence is confirmed.
- **Paid-only installers, bought in this lane.** Tribute Patreon (400 slots), CakeView/CakeHook if gated, Prince Nuketown $10/mo arena tier, GORILLA paid tiers, JoeMashups stuff — all on the **one-time paid watchlist** (`bannon-paid-mods-watchlist.md`). Wait for free or pay later; do not keep checking, do not buy here.
- **PuppetMaster ($90/$45).** Unity-only. Benchmark, not a buy.
- **Ultra Pro Wrestling's extracted animations.** Insider Gaming reporting says its animations were extracted from old wrestling games. **Do-not-copy flag** — Bannon's own 2K26 decode is from files the owner holds + an MIT decoder; do not lift UPW's extracted AKI animations.
- **A from-scratch Euphoria clone.** The open stack + UE5 built-ins cover the mechanisms; a from-scratch DMS behaviour library is a multi-year project, not a lane.
- **A second physics engine on web.** Do not add Jolt/MuJoCo/Bullet to the web build. Rapier is the web physics world.

## 7. Pull-in order (concrete steps)

1. **Toolchains first, on the build machine:** N64Recomp (+ N64ModernRuntime + RT64), PS2Recomp, ReXGlue SDK (via the 2K14 recomp's BUILDING.md). None of these go in the web repo.
2. **AKI family:** build `WWFNoMercyRecomp` and `VPW2Recomp` from the owner's own ROMs; clone `AKI-Club/VPWStudio` (MIT) and use it in the VPW2 lane (PR #128) before writing any new VPW2 parser.
3. **Def Jam + HCTP:** Def Jam is already in hand — build it from the owner's SLUS-20639 disc and verify the Face Club ring. Clone `BigDaddyJRich/hctp-recomp` (GPL-3.0), build from the owner's SLUS-20787 disc, study Season mode.
4. **2K14/2K16 via ReXGlue:** clone `PromethenDev/wwe2k14-recomp` (BSD-3) and `itsbybanshee/wwe2k16-pc`, build from the owner's own Xbox 360 files. This is the only native-2K-engine study route.
5. **2K26 extraction:** run Aurora CAK Foundry v1.7.5 on the VM against the owner's own 2K26 install, in `docs/2K26-COVERAGE.md` order. Do not look for a 2K26 decomp — there is not one.
6. **Tekken:** build `FishB0nes98/Tekken3Recompiled` (PSXRecomp — read its licence first) and `gasparegas/tkdr-recomp` (WebAssembly — study its browser pipeline for Bannon's web build). Feed the result into the Tekken animation lane (383 clips, all PARTIAL).
7. **Modding tools:** Gorilla Model Formatter (free, verified) + CakeView/CakeHook via PWM free public-release posts; Tribute Basic (free, 200 slots). If CakeView is gated at pull time, record the gate, do not pay.
8. **UE5:** when the Phase 0 build machine exists, start from the Game Animation Sample (free on Fab) + Physical Animation / Physics Control — do not write a ragdoll system from scratch.
9. **Audio (later):** Wwise Indie or FMOD Indie, free at indie scale, when audio work starts. MetaSounds ($0, in UE5) is the default until then.
10. **Nothing bought in this lane.** Any spend (Cascadeur Indie $8/mo, Havok $50k, Wwise Pro $8k, Tribute Patreon) needs the owner's word first, with the price re-checked at that moment — prices in this file are as verified 2026-11-22.

## 8. Open questions / unverified leads (do not treat as pulled)

- ReXGlue SDK canonical URL — take it from a per-game BUILDING.md, do not guess.
- SmackDown vs Raw 2007 recomp, TNA iMPACT! recomp, WWE '12 recomp — listed in catalogues, no repo URL verified.
- VPW2 decomp licence — README names none; confirm before copying code.
- Aurora Forge licence — free to use as a tool, licence not verified; do not vendor its code.
- CakeView/CakeHook price — sources conflict (Operation Sports: Patreon-gated; PWM Patreon posts: $0 public releases). Verify at pull time.
- PSXRecomp upstream licence — pinned fork is PolyForm Noncommercial 1.0.0; upstream not verified.
- PWGR (Fire Pro) repo URL / licence — not verified.
- dotDiscovery Meta 13 — price/licence/download not verified.
- PortIT / BakeIT — named in coverage doc, no URL/licence verified.

## Sources (verified 2026-11-22, search + workspace files)

- Def Jam Vendetta recomp: https://github.com/jcsix694/def-jam-vendetta-recomp/blob/master/README.md — GPL-3.0, v0.7.3, Nov 19 2026, 57 stars.
- Recompiled games list (378 projects, CC BY 4.0): https://github.com/wangxiaoxiang5599/recompiled-games-list
- WWF No Mercy recomp: https://github.com/jessetbh/WWFNoMercyRecomp/releases — v0.3.2 prerelease, USA Rev 1 SHA1.
- No Mercy / AKI family: https://unbaked.games/games/wwf-no-mercy/ ; https://github.com/AKI-Club/ ; https://github.com/AKI-Club/VPWStudio ; https://github.com/AKI-Club/vpw2 ; https://aki-club.github.io/ ; https://vpw.ajworld.net/
- VPW2 decomp case: https://awesome-rea.com/resources/vpw2-decomp/ — no licence stated.
- HCTP recomp: https://github.com/BigDaddyJRich/hctp-recomp — GPL-3.0, v0.3.7, Nov 21 2026, 70 stars.
- WWE 2K14 recomp: https://github.com/PromethenDev/wwe2k14-recomp — BSD-3-Clause, v1.6.1, Nov 17 2026, ReXGlue SDK.
- WWE 2K16 recomp: https://github.com/itsbybanshee/wwe2k16-pc — ReXGlue SDK (BSD-3-Clause), no game data included.
- Tekken Dark Resurrection recomp: https://github.com/gasparegas/tkdr-recomp — native + WebAssembly.
- Tekken 3 / Tekken 6: https://unbaked.games/games/tekken-3/ ; https://unbaked.games/games/tekken-6/
- Urban Reign recomp: https://recompendium.com/en/tool/ps2recomp/ ; https://framesgames.com/ps2-games-pc-native-ports/ — v1.4.1, SLUS-21209.
- PS2Recomp: https://github.com/ran-j/PS2Recomp — GPL-3.0, ~3,889 stars (via https://reporadar.spreix.com/repos/ran-j/PS2Recomp and https://awesomerea.com/projects/ps2recomp/).
- N64Recomp: https://github.com/N64Recomp/N64Recomp — MIT, ~8,400 stars (via https://hysenlabs.com/projects/n64recomp-n64recomp and https://recompendium.com/en/tool/n64recomp/).
- ReXGlue / BSD-3-Clause recomps: https://github.com/Flippage/gears-of-war-3-recomp ; https://github.com/Sirhalo23/RidgeRacer6-Recompilation
- EmulatorJS: https://github.com/EmulatorJS/EmulatorJS — GPL-3.0, v4.2.3.
- Aurora CAK Foundry v1.7.5: https://github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool/releases/tag/v1.7.5 (via https://www.patreon.com/dgranletmwo/posts/aurora-cak-v1-7-168370678) ; Aurora Forge free extractor: https://www.patreon.com/dgranletmwo/posts/aurora-forge-now-166341257
- WWE 2K26 SteamDB depot: https://steamdb.info/depot/3717071/ — 142.03 GiB, 15 .cak / 113.90 GiB.
- 2K modding installers: https://www.operationsports.com/how-to-download-mods-in-wwe-2k26/ ; https://www.patreon.com/PWMods/posts/cakeinstaller-147832666 (Price: 0 USD) ; https://patreonstats.com/creator/PWMods
- Gorilla Model Formatter (free): https://www.patreon.com/GorillaModding/posts/free-gorilla-1-1-172064636 — Price: 0 USD.
- Unreal / Unity pricing 2026: https://startupstash.com/game-development-tools/ ; https://www.theslidefactory.com/post/unity-vs-unreal-cost-analysis — UE 5% over $1M; Unity Personal $0 under $200k, Pro $2,310/seat/yr.
- Godot / Jolt: https://geekchamp.com/best-open-source-game-engines-and-modding-sdks-in-choose-by-project/ ; https://gamefromscratch.com/godot-4-4-gets-native-jolt-physics-support/ — Godot MIT, Jolt MIT, default from 4.4.
- Havok pricing: https://en.wikipedia.org/wiki/Havok_(software) ; https://daily.dev/posts/havok-reduces-licensing-fee-for-studios-with-game-budgets-under-20m-bqpdbkkai — $50,000 per title under $20M budget (2025 pricing).
- Wwise / FMOD pricing: https://www.g2.com/products/wwise/pricing ; https://www.strayspark.studio/blog/wwise-fmod-metasounds-audio-middleware-comparison ; https://www.gamedevoutsourcing.com/answers/game-audio-outsourcing — Wwise Indie free under $250k budget, Pro from $8,000; FMOD free under $200k revenue / $600k budget, Indie $2,000, Basic $6,000, Premium $18,000.
- Fire Pro PWGR: https://www.mikedg.com/projects/pwgr/ ; Fire Pro Parts Craft: https://store.steampowered.com/app/1120550
- Bannon internal: `bannon-euphoria-endorphin-legit.md` (Euphoria/Endorphin closed, UE5/Cascadeur/PuppetMaster prices, open ragdoll stack, Rapier 0.14.0 pinned, Jolt native lane); `bannon-systems-physics-mechanics.md` (Rapier/Jolt/PhysX, AnimIT, CCDIKSolver, UPW do-not-copy flag); `bannon-animations-plan.md` (AnimIT isMrSUL/AnimIT MIT commit 0fb2c28 release 2.1.0, 169 decoded / 97 landed); `bannon-2k26-show-universe-island.md` (2K26 coverage 52,119 files mapped, 7,100 extracted, Aurora/PortIT/BakeIT/AnimIT/SteamDB); `bannon-paid-mods-watchlist.md` (paid watchlist, one-time, no recurring checks).
