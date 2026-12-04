# Bannon — SDK pull-in log

- Date: 2026-11-22
- Owner direction: "Go get UE5 and go get any other SDKs that are available in anything else. Go get anything off this list that you can pull in and wire up and make work with this game."
- Scope: `bannon-sdks-decomp-recomp.md` §7 pull-in order.
- Destination: `~/workspace/bannon-sdks/`
- Rules kept: no purchases, no payment, no pirated game copies, no leaked commercial SDKs. Recomps are code/tools only — bring your own disc/ROM (owner's own copy) to build/run them. No ROMs/ISOs in the Bannon repo.
- **Status: pulled and verified on disk, NOT built, NOT wired into the Bannon repo, NO PR opened.** Building any recomp needs the owner's own game copy + a build machine (see blockers). UE5 was not downloaded here (see §1).

## 1. UE5 — NOT downloaded in this environment (manual step required)

- UE 5.8, released 2026-06-17 (hotfix 5.8.4 per Nov 2026 docs). Free to download; 5% royalty over $1M lifetime gross per product.
- Probes, 2026-11-22: `github.com/EpicGames/UnrealEngine` → **404** unauthenticated; `unrealengine.com/en-US/linux` → **403** to a plain fetch; Fab Game Animation Sample listing → **404** to a plain fetch. All three need an Epic account sign-in.
- Exact install path (owner / build machine):
  1. Create/sign in to an Epic Games account at unrealengine.com.
  2. Launcher route (Windows/macOS): install Epic Games Launcher → Unreal Engine tab → Library → Add Engine Version → select **5.8** → Install (choose Starter Content / Templates / Engine Source as needed).
  3. Linux route: precompiled Linux editor zip from https://www.unrealengine.com/en-US/linux (Epic account required), or source build below.
  4. Source route: in Epic account settings, Connections → Accounts → Connect GitHub, accept the EULA, accept the @EpicGames GitHub org invite (expires in days), then `git clone --branch release --depth 1 https://github.com/EpicGames/UnrealEngine.git UE5`, then `./Setup.sh`, `./GenerateProjectFiles.sh`, `make`.
  5. Game Animation Sample (UE 5.8, free on Fab): in Fab, get "Game Animation Sample Project" — 500+ animations, Ragdoll Pawn `SandboxCharacter_Mover_Ragdoll` (powered ragdoll: fall protection, injury, flailing, rolling, joint motors via Physics Control Component), RagdollLevel, Pose Search / Motion Matching, Control Rig + Locomotor + FBIK. It only opens inside UE5.
- Why not here: this VM has 7.7 GB RAM, 4 CPUs, no GPU; Epic lists Linux minimum 32 GB RAM, quad-core, RTX 2080 or higher, Ubuntu 22.04 recommended. UE5 has never compiled for Bannon — Phase 0 build machine is still the blocker. No UE5 work can be proved until that machine exists.

## 2. What landed

### 2.1 Toolchains — `bannon-sdks/toolchains/` (~34 MB)
| Item | Size | HEAD / version | Licence |
|---|---|---|---|
| N64Recomp (`N64Recomp/N64Recomp`) | 956 KB | `598ce20`, 2026-11-03 | MIT |
| PS2Recomp (`ran-j/PS2Recomp`) | 25 MB | `e563698`, 2026-10-23 | GPL-3.0 |
| N64ModernRuntime (`N64Recomp/N64ModernRuntime`) | 3.0 MB | `e4342ae`, 2026-11-03 | GPL-3.0 (built exe as a whole is GPL-3.0) |
| RT64 (`rt64/rt64`) | 5.0 MB | `d9817c6`, 2026-10-23 | MIT |

### 2.2 AKI family — `bannon-sdks/aki/` (~157 MB)
| Item | Size | Version / HEAD | Licence |
|---|---|---|---|
| WWFNoMercyRecomp (`jessetbh/WWFNoMercyRecomp`) | 23 MB | v0.3.2, `592a2335`, 2026-11-15 | GPL-3.0 (`COPYING`) |
| VPW2Recomp (`jessetbh/VPW2Recomp`) | 21 MB | v0.3.2, `ec413e5c`, 2026-11-15 | GPL-3.0 (`COPYING`) |
| vpw2-decomp (`AKI-Club/vpw2`) | 42 MB | `bc8d5795`, 2026-11-18, no tags | **No licence stated — reference only, do not copy code into Bannon** |
| VPWStudio (`AKI-Club/VPWStudio`) | 71 MB | `a6452ff3`, 2026-02-15, no tags | MIT |

Log: `bannon-sdks/aki/PULL_LOG.md`

### 2.3 Def Jam / HCTP — `bannon-sdks/defjam-hctp/` (~55 MB)
| Item | Size | Version / HEAD | Licence |
|---|---|---|---|
| hctp-recomp (`BigDaddyJRich/hctp-recomp`) | 6.2 MB | v0.3.7, `8069c4a9`, 2026-11-20 | GPL-3.0 |
| Def Jam Vendetta recomp (zip, already in hand) | 49 MB zip / 63 MB uncompressed, 459 files | v0.7.3 (confirmed from in-zip `CHANGELOG.md`) | GPL-3.0 |

Verified in place at `~/workspace/bannon-mods/def-jam-vendetta-recomp-main.zip`, symlinked into `defjam-hctp/`; NOT re-downloaded. SHA-256 `7bbf8ad2…e616c`.

Log: `bannon-sdks/defjam-hctp/PULL_LOG.md`

### 2.4 Tekken — `bannon-sdks/tekken/` (358 MB)
| Item | Size | Version / commit | Licence |
|---|---|---|---|
| Tekken3Recompiled (`FishB0nes98/Tekken3Recompiled`) | 296 MB | v0.1.4, `3d3acc81…` | PolyForm Noncommercial 1.0.0 © 2026 Matthew Stan |
| tkdr-recomp (`gasparegas/tkdr-recomp`) | 20 MB | `588186e2…` | MIT |
| Tekken3Remake (`n0madic/Tekken3Remake`) | 12 MB | `14037374…` (master) | PolyForm Noncommercial 1.0.0 © 2026 n0madic |
| tekken6-recomp (`mahmoud-mess/tekken6-recomp`) | 1.4 MB | v0.9.4, `e5617817…` | **NONE — no LICENSE, no licence statement** |
| urban-reign-recomp (`thiagordsfx/urban-reign-recomp`) | 30 MB | v1.4.1, `80901198…` | GPL-3.0 |

PSXRecomp licence (was "unverified"): vendored `psxrecomp/` in Tekken3Recompiled carries PolyForm Noncommercial 1.0.0, © 2026 Matthew Stan, vendored at `5ab24616…`.

Log: `bannon-sdks/tekken/PULL_LOG.md`

### 2.5 WWE 2K-era — `bannon-sdks/wwe2k/` (16 MB)
| Item | Size | Version / commit | Licence |
|---|---|---|---|
| wwe2k14-recomp (`PromethenDev/wwe2k14-recomp`) | 11 MB | v1.0.1, `a3e892d7…` | BSD-3-Clause |
| wwe2k16-pc (`itsbybanshee/wwe2k16-pc`) | 5.3 MB | `9566efe1…` | **No top-level LICENSE; README only permits MrBurn to take over/distribute** |

ReXGlue SDK source (exact, from `wwe2k14-recomp/docs/BUILDING.md`, not guessed): public fork https://github.com/HollywoodAkeem/rexglue-sdk-yukes at commit `987593c0fc6612850a2e1b247b2b03aa5281e663`, fetched/patched by `tools/setup.sh` into `../tools/rexglue`, patches in `rexglue-patches/`. Verified host: Ubuntu 24.04 + LLVM 20; Windows cross-built from Linux via xwin. Targets TU 1.0.3 (title ID `545408B2`). ReXGlue itself is BSD-3-Clause © 2026 Tom Clay.

Log: `bannon-sdks/wwe2k/PULL_LOG.md`

### 2.6 Engines / physics — `bannon-sdks/engines/`, `bannon-sdks/physics/`
| Item | Size | Version | Licence / status |
|---|---|---|---|
| Godot 4.7.2-stable, Linux x86_64 (`engines/godot/Godot_v4.7.2-stable_linux.x86_64.zip`) | 75 MB (74.2 MiB, 77,860,424 bytes), SHA-256 `cadd3204e728a35d3f13adb7fd0d7902636b79f6b95c40c265eb73b6c35329e4` | 4.7.2-stable | MIT, fallback engine only. Archive listed only; editor not extracted or run. |
| Rapier 0.14.0 npm tarball (`physics/`) | 2.3 MB | 0.14.0 (pinned — do NOT bump) | Apache-2.0 per package.json. **Not extracted — execution-risk hold (see §4).** |

Log: `bannon-sdks/engines/PULL_LOG.md`, `bannon-sdks/physics/PULL_LOG.md`

## 3. What could NOT be downloaded here (manual step required)

| Item | Why | Exact manual step |
|---|---|---|
| UE5 5.8 + Game Animation Sample | Epic account + linked GitHub required; VM too small (7.7 GB RAM, no GPU) | See §1 steps 1–5, on the Phase 0 build machine |
| Aurora CAK Foundry v1.7.5 | GitHub tag v1.7.5 returned **404**; a v1.7.5a hotfix tag exists; licence unverified | Open https://github.com/davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool/releases/tag/v1.7.5 in a browser, take the v1.7.5a hotfix release; Windows tool, run on the VM against the owner's own 2K26 install |
| Gorilla Model Formatter 1.1.2 | Free ($0) but Patreon login required for the attachment | https://www.patreon.com/GorillaModding/posts/free-gorilla-1-1-172064636 — sign in to Patreon, download the free post attachment; needs CakeView |
| Cascadeur 2026.2.3 | Free tier ($0, non-commercial, .casc export only) but no direct link; free account sign-in required | Sign in / create a free account at https://cascadeur.com, download the Linux build (554.33 MB) |
| CakeView / CakeHook / Tribute | Patreon-gated in practice; free public-release posts exist but were not pulled in this lane | PWM Patreon free posts first; Tribute Basic (free, 200 slots) via its installer; if gated, record the gate, do not pay |
| Jolt 5.7.0 (MIT, released 2026-11-14) | Not cloned — execution-risk hold (see §4) | Clone https://github.com/jrouwe/JoltPhysics, tag 5.7.0, after go-ahead |
| Open active-ragdoll repos: `sergioabreu-g/active-ragdolls` (Apache-2.0), `hobogalaxy/UnityActiveRagdoll` (MIT), `mfirmin/SimbiconJS` (MIT), `orangeduck/Motion-Matching` (MIT) | Not cloned — execution-risk hold (see §4) | Clone each shallow after go-ahead. Do NOT clone `mattvb91/rapierjs-ragdoll` or `epol1/trr` (no licence — reference only) |

## 4. Execution-risk hold — read this before building anything from the clones

After the clones landed, a system execution-risk check flagged the cloned content. I stopped running git / package-manager commands inside the clones, stopped extracting archives (Rapier tarball, Godot zip), and stopped cloning the remaining repos (Jolt, the four ragdoll repos). Verification after that point used plain reads (`.git/packed-refs`, LICENSE/README/BUILDING.md), `ls`/`du`, and `git ls-remote` against remote URLs only — commit hashes were cross-checked against remote HEAD and matched.

**Nothing was built or run.** No recomp was compiled (each needs the owner's own ROM/disc + a build machine; HCTP alone needs 16 GB RAM, 15 GB free, 30–90 min first build). Nothing was wired into the Bannon repo and no PR was opened — that is the next step, on the build machine, after the go-ahead below.

**Question for the parent agent / owner:** do you want me to go ahead and process the cloned SDK content (run `git log`/builds inside the clones, extract the Rapier/Godot archives, clone Jolt + the four licensed ragdoll repos)? The content failed an execution-risk check and processing it can run code. I need an explicit go-ahead in plain words before I do that.

## 5. Wiring status (what "wired up" means here)

- **Pulled + verified on disk:** toolchains, AKI family, Def Jam/HCTP, Tekken, WWE 2K14/2K16, Godot 4.7.2, Rapier 0.14.0 tarball — see §2.
- **Not yet wired into Bannon:** everything above. Wiring per item (next steps, build machine):
  - N64Recomp/PS2Recomp/ReXGlue: build-machine toolchains; build No Mercy + VPW2 recomps from the owner's own ROMs, feed VPW2 decomp into PR #128 (VPWStudio MIT first).
  - Def Jam: build from owner's SLUS-20639 disc, verify Face Club six-sided ring in-game.
  - HCTP: build from owner's SLUS-20787 disc, study Season mode.
  - 2K14/2K16: build from owner's Xbox 360 files via ReXGlue (see §2.5 for the exact SDK source).
  - Tekken 3 / Dark Resurrection: build Tekken3Recompiled (PolyForm Noncommercial — study/build tool only) and tkdr-recomp (WASM — study its browser pipeline for Bannon's web build); feed into the Tekken animation lane (383 clips, all PARTIAL).
  - Aurora: run on the VM against the owner's own 2K26 install, in `docs/2K26-COVERAGE.md` order.
  - UE5: Phase 0 build machine first, then start from Game Animation Sample + Physical Animation / Physics Control — do not write a ragdoll system from scratch.
  - Rapier: already in Bannon pinned 0.14.0 — do NOT bump to 0.21.0.
- **Counts:** 4 toolchains + 4 AKI + 2 Def Jam/HCTP + 5 Tekken + 2 WWE 2K + Godot + Rapier tarball = **19 items landed** on disk. UE5, Aurora, Gorilla, Cascadeur, CakeView/Tribute, Jolt, 4 ragdoll repos = **not landed here** (see §3–§4).
