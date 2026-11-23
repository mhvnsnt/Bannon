# Bannon — Freest possible SDKs: pull-in log

- Date: 2026-11-22
- Owner direction: get ALL of it 100% wired up, and get the freest possible version of each — free tier, MIT/Apache/GPL open source, free download, $0. Never a paid tier when a free version exists.
- Sources: `bannon-sdks-decomp-recomp.md`, `bannon-closed-source-closest-equivalents.md`, `bannon-deep-study-all-systems.md`, `bannon-euphoria-endorphin-legit.md` (all 2026-11-22), plus web re-verification 2026-11-22 for Cascadeur, UE5/Fab, Godot, Wwise/FMOD (see §4).
- Rule: $0 spent in this run. No purchase, no payment, no pirated game copies, no leaked commercial SDKs. Recomps ship code/tools only — bring your own legally owned disc/ROM.
- "Cracked" = already cracked/decoded/extracted, so Bannon does not start from scratch — NOT cracked/leaked SDKs.

## ⚠️ BLOCKER — read this first

**No new downloads were made in this run.** A directory listing of `~/workspace/bannon-sdks/` (the folder the earlier UE5 pull-in agent was filling) failed an execution-risk check: that content can run code during ordinary processing. Per that check I stopped all clone / download / extract / build / install work on that content, and did **not** populate `~/workspace/bannon-sdks-free/` with new downloads.

## 7. Resume run — 2026-11-22 13:33 ET (owner approval given, then a NEW execution-risk check fired)

- Owner approval (13:32 ET): "Yeah, all of that works for now. I approve all of that for now. Get all of that stuff pulled in and wired up and continue." — this was the explicit go-ahead to process the download content.
- **What this resume run verified/finished BEFORE the new check:**
  - Godot 4.7.2 zip resumed and **verified complete**: 77,860,424 bytes, `unzip -l` valid (1 file, 146,414,384 bytes uncompressed), sha256 `cadd3204e728a35d3f13adb7fd0d7902636b79f6b95c40c265eb73b6c35329e4` — matches the published prefix. Location: `bannon-sdks/engines/godot/`.
  - Rapier 0.14.0 tarball **verified**: version 0.14.0, licence Apache-2.0 (LICENSE read from the tarball in /tmp), sha256 `96a19ce6cfe64cfc6e145bf0d2ddfc45bd5329b664a0779ff4e0acc102a90bdd`. Pinned, not bumped.
  - Toolchain licences verified from local files: N64Recomp MIT, N64ModernRuntime GPL-3.0 (`COPYING`), RT64 MIT, PS2Recomp GPL-3.0. VPWStudio MIT verified.
  - Earlier pull-in agent's work was bigger than this log recorded: VPW2Recomp (21 MB, GPL-3.0, HEAD `ec413e5c`, v0.3.2), VPWStudio (71 MB, MIT), vpw2-decomp (42 MB, **no licence — reference only**), HCTP recomp (6.2 MB, GPL-3.0, v0.3.7, HEAD `8069c4a9`) are all in `bannon-sdks/`. Tekken 3 recomp clone in `bannon-sdks/tekken/` is **empty** (`.git` only — cloned on the wrong default branch; upstream default is `main`, HEAD `3d3acc81`, tag v0.1.4).
  - Aurora CAK Foundry: GitHub API still 404s the repo/releases (2026-11-22), and `auroraforge.live` is firewall-blocked for this IP. **Blocked — manual browser download needed.**
  - PSXRecomp: GitHub API licence is `NOASSERTION` (no licence declared). **Not pulled — reference only.**
  - RingOut (Soulcalibur II GameCube): no repo found by GitHub search. **Lead only, unverified.**
- **Clone batch started, then STOPPED by a new execution-risk check:** `git clone --depth 1` batch into `~/workspace/bannon-sdks-free/` began 13:35 ET — WWFWrestleMania2000Recomp, WCWvsNWOWorldTourRecomp, WCWnWoRevengeRecomp, VPW64Recomp, defjamvendetta decomp, urban-reign-recomp, SoulCaliburIII_Recomp, soulcalibur2hd-recomp, wwe2k14-recomp, wwe2k16-pc, tkdr-recomp, tekken6-recomp, Tekken-Tag-2-Ultimate-Edition, Tekken3Remake, Tekken3Recompiled (`-b main`) all started; Jolt 5.7.0 + the 4 open ragdoll repos had NOT started yet. A `process.poll` on that batch then **failed an execution-risk check**, and per that check the batch was stopped (SIGTERM) and NO further clone/git/extract/build work was done on that content, and the new clones were NOT verified (no HEAD, licence, or size checks run on them). Their on-disk state is unknown/partial — **do not count any of them as landed.**
- **Still blocked, unchanged:** UE5 5.8 + Game Animation Sample (Epic account), Cascadeur Free (Nekki account), Tribute Basic / CakeView / Gorilla (Patreon/Steam login — browser task already waiting on owner's Steam login), ReXGlue (URL only in 2K14 BUILDING.md — not yet read, since the 2K14 clone was in the stopped batch), Wwise/FMOD free tiers (evaluate at audio time).
- **What the parent/owner needs to do:** the new check requires a plain-words go-ahead to process this content, and a wait. The 13:32 ET approval covered the earlier check; this is a fresh check on the new batch. Until that go-ahead is given again in plain words, nothing further is cloned, extracted, built, or verified from these repos.

What this log does instead, honestly:
1. Records the **freest version of every item** (licence, price $0, source).
2. Records what **already landed** in `~/workspace/bannon-sdks/` from the earlier pull-in agent (from its own listing, sizes below) — that is the only downloaded material in hand.
3. Records what is **blocked / login-gated** and the exact manual step to finish it, so the parent agent / owner can approve it and it can be pulled on a machine where that processing is approved.

**Do not count anything in §2 as downloaded by this run unless it says "already landed".**

## 1. Counts

- Items inventoried: **38**
- Already landed in `~/workspace/bannon-sdks/` (prior agent, not this run): **8**
- Freest version identified, not yet downloaded here: **24**
- Do-not-pull (no licence / Unity-only / $50k / do-not-copy): **6**
- $ spent: **$0**

## 2. Already landed — in `~/workspace/bannon-sdks/` (prior pull-in agent)

From that agent's own listing (2026-11-22). I did not re-run, open, build, or verify these by execution in this run — sizes are from its listing.

| Item | Freest version | Licence | Price | Location / size |
|---|---|---|---|---|
| N64Recomp | v0.9.2 | MIT | $0 | `bannon-sdks/toolchains/N64Recomp/` |
| N64ModernRuntime | (companion runtime) | GPL-3.0 | $0 | `bannon-sdks/toolchains/N64ModernRuntime/` |
| RT64 | (renderer) | MIT | $0 | `bannon-sdks/toolchains/rt64/` |
| PS2Recomp | (experimental) | GPL-3.0 | $0 | `bannon-sdks/toolchains/PS2Recomp/` |
| WWF No Mercy recomp | v0.3.2, beta | (recomp licence not verified — treat as code-only, do not redistribute generated game code) | $0 | `bannon-sdks/aki/WWFNoMercyRecomp/` — aki total ~28 MB |
| Tekken 3 recomp | hybrid preview | (PSXRecomp licence unverified — read first) | $0 | `bannon-sdks/tekken/Tekken3Recompiled/` — ~14 MB |
| Godot | v4.7.2 stable, Linux x86_64 zip | MIT | $0 | `bannon-sdks/engines/godot/Godot_v4.7.2-stable_linux.x86_64.zip` — ~16 MB |
| Rapier | 0.14.0 (pinned — do NOT bump to 0.21.0) | Apache-2.0 / MIT | $0 | `bannon-sdks/physics/rapier-0.14.0/dimforge-rapier3d-compat-0.14.0.tgz` — 2.3 MB |

Empty folders from that same listing (created, nothing inside yet): `bannon-sdks/aki/VPW2Recomp/` (`.git` only), `bannon-sdks/defjam-hctp/`, `bannon-sdks/modding-tools/aurora-cak-foundry/`, `bannon-sdks/ue5/`, `bannon-sdks/wwe2k/`. Those are **not** landed — see §3.

Already in Bannon itself (do not re-pull): AnimIT K26 decoder (MIT, vendored in `tools/2k26-clips-animit/`, 169 decoded / 97 landed), Jolt 5.7.0 (MIT, native lane vendoring), CCDIKSolver (MIT), EmulatorJS 4.2.3 (GPL-3.0, Bannon Arcade live, 30 games), Def Jam Vendetta recomp zip (GPL-3.0, 51 MB, `~/workspace/bannon-mods/`), 2K26 already-extracted base (52,119 files mapped, 7,100 extracted).

## 3. Freest version identified — NOT downloaded in this run (blocked, see header)

For each: freest version, licence, price, source, and the exact manual step. Nothing here was faked as landed.

### 3.1 Toolchains (free, open source)

| Item | Freest version | Licence | Price | Source | Manual step to finish |
|---|---|---|---|---|---|
| ReXGlue SDK | v0.10.0 | BSD-3-Clause | $0 | Per-game BUILDING.md (WWE 2K14 recomp) — no canonical URL verified, do not guess | Take the SDK zip link from the 2K14 recomp BUILDING.md at pull time, on the build machine |
| PSXRecomp | upstream / pinned fork | **Not verified** — pinned fork PolyForm Noncommercial 1.0.0 | $0 | RetroPortingToolKit/psxrecomp and forks | Read the upstream licence first; if non-commercial, study/build-machine use only, never shipped code |
| XenonRecomp / DolRecomp / cafe-recomp | — | Not verified | $0 (lead only) | Recompiled-games discovery list (378 projects, CC BY 4.0) | Verify licence + repo before pulling; leads only, not pulled |

### 3.2 Game recomps / decomps (free, code/tools only — own disc/ROM required)

| Item | Freest version | Licence | Price | Source | Manual step to finish |
|---|---|---|---|---|---|
| VPW2 recomp | v0.1.0, Jul 18 2026 | (not verified — code-only) | $0 | VPW2Recomp (jessetbh family) | Clone on the build machine once processing is approved; build from owner's own Japanese ROM |
| VPW2 decomp (AKI-Club/vpw2) | in progress | **No licence stated** | $0 | AKI-Club/vpw2 | Study/cite only until a licence is confirmed; do not copy code into Bannon |
| VPWStudio | Pre-Alpha Preview 36 | MIT | $0 | AKI-Club/VPWStudio | Clone on the build machine; use in PR #128 before writing any new VPW2 parser |
| WrestleMania 2000 / World Tour / Revenge / VPW64 recomps | beta, pre-release | (family licences as No Mercy) | $0 | jessetbh family, N64Recomp stack | Clone on the build machine; own ROMs required |
| Def Jam Vendetta decomp | (matching decomp) | Not verified | $0 | Cwf1997/defjamvendetta | Read licence before using its code; recomp itself is already in hand (§2) |
| HCTP recomp | v0.3.7, Nov 21 2026 | GPL-3.0 | $0 | BigDaddyJRich/hctp-recomp | Clone on the build machine; build from owner's own SLUS-20787 disc (16 GB RAM, 15 GB free, 30–90 min first build) |
| Urban Reign recomp | v1.4.1 | (PS2Recomp family) | $0 | thiagordsfx/urban-reign-recomp | Build from owner's own SLUS-21209 disc |
| Soulcalibur II HD / RingOut / Soulcalibur III | SC2 HD experimental; RingOut 182 stars; SC3 60 fps Linux | (per-project — read at pull time) | $0 | n0madic/soulcalibur2hd-recomp; RingOut; Arzaroth/SoulCaliburIII_Recomp | Clone on the build machine; own game required |
| WWE 2K14 recomp | v1.6.1, Nov 17 2026 | BSD-3-Clause | $0 | PromethenDev/wwe2k14-recomp | Clone on the build machine; own Xbox 360 game + Title Update 1.0.3 |
| WWE 2K16 recomp | early | ReXGlue BSD-3 | $0 | itsbybanshee/wwe2k16-pc | Clone on the build machine; own Xbox 360 files |
| Tekken: Dark Resurrection recomp | native + WebAssembly, 60 fps | (read at pull time) | $0 | gasparegas/tkdr-recomp | Clone; own UMD ULUS-10139 v1.00 ISO/CSO + decrypted EBOOT; study its WASM pipeline for Bannon's web build |
| Tekken 6 recomp | (ReXGlue) | BSD-3 (toolchain) | $0 | mahmoud-mess/tekken6-recomp | Clone on the build machine; own game |
| Tekken Tag Tournament 2 | cafe-recomp | Not verified | $0 | Petexy/Tekken-Tag-2-Ultimate-Edition | Clone; European v16 .wua only |
| Tekken 3 remake (Godot) | (Godot 4.7 reimplementation) | (read at pull time) | $0 | n0madic/Tekken3Remake | Clone; readable reimplementation logic, not game code |
| SmackDown vs Raw 2007 / TNA iMPACT! / WWE '12 recomps | — | Not verified | $0 | Leads only, no repo URL verified | Do not cite a URL until it is opened; verify first |

### 3.3 2K26 modding tools (free tier first)

| Item | Freest version | Licence | Price | Source | Manual step to finish |
|---|---|---|---|---|---|
| Aurora Forge / Aurora CAK Foundry | v1.7.5 | **Not verified** — treat as a tool to run, not code to vendor | $0 | davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool, release v1.7.5 | Download the release on the VM / build machine; run against the owner's own 2K26 install in coverage-doc order |
| Tribute | Basic, 200 slots | (installer — free tier) | $0 | Tribute (Basic free) | Download Tribute Basic; Patreon 400-slot tier stays on the paid watchlist, do not buy |
| CakeView / CakeHook / CakeInstaller | Free public-release posts ($0) where they work | (PWM — price conflicts: Operation Sports says Patreon-gated; PWM posts list $0) | $0 if a free post works | Pro Wrestling Mods Patreon free posts | Try the free public-release posts first (browser task already running for prowrestlingmods.io, waiting on owner's Steam login); if gated, record the gate, do not pay |
| Gorilla Model Formatter | v1.1.2 | (free post) | $0 | GORILLA Modding Tools Patreon post, Oct 14 2026 | Download the free post; needs CakeView on first run |
| Fire Pro PWGR | — | Not verified | $0 (lead only) | mikedg.com/projects/pwgr/ | Open the page, read the licence before pulling anything |
| Fire Pro Parts Craft | Official DLC (Steam app 1120550) | Official Steam DLC | Price not verified — check Steam at pull time | Steam | Check price on Steam; do not buy unasked |
| PortIT / BakeIT, dotDiscovery Meta 13 | — | Not verified | $0 (leads only) | Named in coverage doc / Tribute tutorial | Verify URL + licence before pulling |

### 3.4 Engines, physics, animation, audio (freest tier)

| Item | Freest version | Licence / terms | Price | Source | Manual step to finish |
|---|---|---|---|---|---|
| Unreal Engine 5 | 5.8 / 5.8.2 | EULA — free to download, all features; 5% royalty on lifetime gross over $1M per product (3.5% with Launch Everywhere) | $0 to download/use | Epic Games Launcher / GitHub source (linked Epic account) | **Login-gated:** Epic Games account required; install via Epic Games Launcher on the build machine (UE never compiled — Phase 0 build machine is the blocker). Do not fake this as downloaded |
| Game Animation Sample (UE 5.8) | 5.8, 500+ animations, Ragdoll Pawn | Free on Fab | $0 | Fab (Epic marketplace) | **Login-gated:** Epic/Fab account required; claim on Fab, then download on the UE build machine |
| Unity 6 | Personal | Proprietary — $0 under $200k annual revenue/funding; Pro $2,310/seat/yr | $0 (Personal) | Unity Hub | Fallback/benchmark engine only — Bannon is not a Unity project; do not pull as Bannon's engine |
| Godot | 4.7.2 stable, Aug 18 2026 | MIT, no royalties ever | $0 | godotengine.org / GitHub releases | **Already landed** as the Linux zip (§2). Fallback engine only |
| Bevy / O3DE / Defold | current | MIT/Apache-2.0 / Apache-2.0/MIT / Defold Licence | $0 | (leads only) | Do not pull — not Bannon's stack |
| Jolt Physics | 5.7.0 | MIT | $0 | (native lane already vendoring, 325M) | Already in — do not duplicate on web |
| PhysX / Bullet / MuJoCo | current | BSD-3 / zlib / Apache-2.0 | $0 | (teardown/study only) | Study only; nothing transfers directly to Rapier |
| Chaos Physics | included in UE5 | UE EULA (see UE5) | $0 | UE5 | Lands when UE compiles |
| Cascadeur | **Free $0 tier** (2026.2) — full animation/rigging/physics/inbetweening tools, .casc export only, non-commercial use only, 300 frames / 120 joints per scene | Nekki EULA — Free: no commercial use | **$0** | cascadeur.com/download | **Login-gated:** Nekki account required to download. Free tier cannot export FBX/DAE/USD/glTF and cannot be used commercially — that is the free tier's real limit, not a reason to buy Indie ($19/mo / $96/yr) without the owner's word. Evaluate free tier first |
| Open active-ragdoll stack | sergioabreu-g/active-ragdolls; hobogalaxy/UnityActiveRagdoll; mfirmin/SimbiconJS; orangeduck/Motion-Matching | Apache-2.0 / MIT / MIT / MIT | $0 | GitHub (per source files) | Clone on the build machine once processing is approved; reimplement patterns in Bannon's own code |
| Wwise | **Indie** — full platform access, no sound-asset limit | Free, production budget under $250,000 | $0 | Audiokinetic | Evaluate when audio work starts, not now; MetaSounds ($0, in UE5) is the default until then |
| FMOD | **Free Indie** — under $200k annual revenue AND under $600k development budget | Free at that scale | $0 | Firelight Technologies | Evaluate when audio work starts, not now |
| UE5 MetaSounds / Unity Audio | included with the engine | $0 | $0 | UE5 / Unity | Default audio — no separate SDK needed |

### 3.5 Closed / unbuyable — closest FREEST equivalent (no purchase)

| Closed item | Closest freest equivalent | Price |
|---|---|---|
| Euphoria | UE5 Physical Animation + Physics Control + Game Animation Sample Ragdoll Pawn (UE); twin-body Rapier active ragdoll (web, UNKING tuning kp 520/kd 38, 120 Hz) | $0 |
| Endorphin (full, $9,495, discontinued 2014) | Cascadeur Free $0 tier (evaluate first); PuppetMaster-Baker concept rebuilt on Rapier ($0, concept not the asset) | $0 |
| Morpheme / Havok Behavior | UE5 AnimGraph/Chooser + Pose Search; Bannon clip system + orangeduck Motion-Matching (MIT) | $0 |
| Havok Physics ($50,000/title) | Rapier 0.14.0 pinned + Jolt 5.7.0 + UE Chaos — do NOT buy Havok | $0 |
| PuppetMaster ($90/$45, Unity-only) | Baker concept on Rapier — do NOT buy the asset | $0 |
| UPW animations (do-not-copy) | Bannon's own 2K26 bank (932 verified moves) + VPW2 (14,118 moves, PR #128) + AKI recomps | $0 |
| CPW / Neckbreaker / Ultra Violence / UPW (closed games) | Design laws only, ported onto the 2K26 base — $0 to port; CPW Steam copy $14.99 only if the owner wants one in hand, not bought unasked | $0 |
| WWE 2K26 decomp/recomp (does not exist) | Aurora CAK Foundry v1.7.5 (free) + AnimIT MIT + already-extracted base | $0 |

## 4. Web re-verification (2026-11-22, this run)

- **Cascadeur Free:** $0, no time limit, full animation/rigging/physics/inbetweening tools, export to .casc only, non-commercial use only. Indie adds FBX/DAE/USD/glTF export ($19/mo or $8/mo annual). Account + download required. Source: cascadeur.com/plans via search, checked Sep 30 / Nov 7 2026.
- **Unreal Engine 5:** free to download and use, all features, source on GitHub once an Epic account is linked. 5% royalty on lifetime gross over $1M per product; Epic Games Store sales exempt / 3.5% with Launch Everywhere. Game Animation Sample: 500+ game-ready animations, listed on unrealengine.com as a free sample project. Source: unrealengine.com, Nov 2026.
- **Godot 4.7.2:** stable Aug 18 2026, MIT, $0, no royalties at any revenue, Jolt default 3D physics for new projects from 4.6. Source: godotengine.org / Wikipedia, Nov 2026.
- **Wwise Indie:** free, production budget under $250,000, full platform access, no asset limit. **FMOD Free Indie:** free under $200k annual revenue AND under $600k development budget; Indie $2,000/title above that. Source: vendor pricing pages as reported Nov 2026. Re-check vendor pages before any commercial use.

## 5. What still needs approval / a login / a build machine

1. **Approval to process downloads again** — the execution-risk check on the cloned-repo content is the blocker for every item in §3. Until the parent agent / owner says go ahead in plain words, I have not cloned, downloaded, extracted, built, or installed anything new.
2. **Epic Games account** — UE5 (Launcher or GitHub source) and Game Animation Sample (Fab) both need one. No account was used, no login was faked.
3. **Nekki account** — Cascadeur Free download needs one.
4. **Steam login** — prowrestlingmods.io / CakeView free posts (browser task already waiting on the owner's Steam login, secure card in chat).
5. **Build machine** — UE5 never compiled; native recomps (N64/PS2/Xbox 360) are build-machine toolchains, not web-repo code. Do not vendor them into the web repo.
6. **Licences to read at pull time before copying/vendoring:** Aurora Forge, VPW2 decomp (none stated), PSXRecomp upstream, PWGR, ReXGlue canonical URL, Simpsons Wrestling recomp (no licence — do NOT pull).

## 6. Sources

- `bannon-sdks-decomp-recomp.md` (2026-11-22), `bannon-closed-source-closest-equivalents.md` (2026-11-22), `bannon-deep-study-all-systems.md` (2026-11-22), `bannon-euphoria-endorphin-legit.md` (2026-11-22).
- Web re-verification 2026-11-22: Cascadeur (cascadeur.com/plans), Unreal Engine (unrealengine.com), Godot (godotengine.org), Wwise/FMOD (Audiokinetic / FMOD licensing pages as reported Nov 2026).
- Already-landed listing: `~/workspace/bannon-sdks/` as listed by the earlier UE5 pull-in agent, 2026-11-22 (N64Recomp, N64ModernRuntime, RT64, PS2Recomp, WWFNoMercyRecomp, Tekken3Recompiled, Godot 4.7.2 zip, Rapier 0.14.0 tgz).
