# Bannon — industry-systems pull-in (physics, ragdoll, cloth, lighting, audio, animation)

Date: 2026-11-22. Owner: Marquis Whitacre. Repo: mhvnsnt/Bannon (private).
Scope: other high-level commercial / industry-standard systems that help
everything Bannon is building. Workspace drafts only — nothing here is
merged, appended, or live in the game.

## 0. Rule followed throughout

- Real sources only. Every row below says IN_HAND (a file on disk, inspected
  this lane), DOCUMENTED_ONLY (vendor docs / prior workspace records, no file
  in hand here), or MISSING.
- Nothing was bought, nothing was downloaded except nothing at all this lane
  (no downloads were run), no paywall was bypassed, no leaked SDK was used.
- Euphoria / Endorphin: STUDY ONLY. No proprietary code or assets from
  unreleased games were copied. The runtime replacement is the Rapier
  twin-body active ragdoll (web) and UE5 Physical Animation / Physics Control
  (UE lane), plus the public SIMBICON PD-control theory.
- Refuse contract in every brick: unknown / impossible returns
  `{ok:false, status:'MISSING'|'BLOCKED'|'INVALID', reason:...}`. Values are
  never invented; BANNON-DEFINED tuning is labelled as such.
- Rapier stays pinned at 0.14.0. Do NOT bump.

## 1. Inventory

| System | Version | Status | Licence / cost | Evidence this lane |
|---|---|---|---|---|
| Rapier 3D | 0.14.0 pinned | IN_HAND | Apache-2.0 | Tarball `bannon-sdks/physics/rapier-0.14.0/dimforge-rapier3d-compat-0.14.0.tgz`, 2,393,596 B, sha256 `96a19ce6cfe64cfc6e145bf0d2ddfc45bd5329b664a0779ff4e0acc102a90bdd`; package.json version 0.14.0, licence Apache-2.0; LICENSE read from the tarball (Apache 2.0 text). Tarball NOT extracted, NOT installed, NOT executed — read only via `tar -tzf` / `tar -xOzf` streaming. |
| Jolt Physics | 5.7.0 | DOCUMENTED_ONLY | MIT | Prior PULL_LOG + public release notes (v5.7.0, 14 Nov 2026). No clone on disk. |
| Godot Engine | 4.7.2-stable | IN_HAND | MIT | File `bannon-sdks/engines/godot/Godot_v4.7.2-stable_linux.x86_64.zip`, 75 MB. Zip NOT extracted, NOT run. Benchmark/fallback engine only; ships Jolt as default 3D physics. |
| Unreal Chaos (+ Chaos Cloth, Chaos Hair) | UE 5.8 | DOCUMENTED_ONLY | UE EULA: free to $1M/product revenue, then 5% royalty (3.5% if also on Epic Games Store) | Public UE 5.8 docs/notes: Chaos default since UE 5.0; Chaos Cloth production-ready in 5.8. `bannon-sdks/ue5/` is EMPTY — no UE project on disk, no build machine. |
| Euphoria / Endorphin | closed | DOCUMENTED_ONLY | CLOSED — study only | Prior lanes: Euphoria licensing ceased 2017 (Oxford closed Oct 2017); Endorphin discontinued 2014, full version $9,495 (2006), Learning Edition export disabled. |
| Havok Physics | n/a | DOCUMENTED_ONLY | Proprietary, ~$50,000/title reported | Prior lanes + public pricing reports. NOT bought, NOT pulled. DO NOT BUY — replaced by Rapier (web) + Jolt (native) + Chaos (UE). |
| Open active-ragdoll repos (sergioabreu-g, hobogalaxy, SimbiconJS) | n/a | DOCUMENTED_ONLY | Apache-2.0 / MIT (repo metadata, not verified from a local clone) | Prior PULL_LOG. No clones on disk. SIMBICON idea re-implemented from the public paper, no repo code copied. |
| Unreal Groom (strand hair) | UE 5.8 | DOCUMENTED_ONLY | UE EULA (see Chaos) | Public UE docs: Groom strands are the single biggest GPU cost of a MetaHuman; LOD0 strands only, cards from LOD1, meshes from LOD3+. |
| Unity Cloth | Unity 6000.0 | DOCUMENTED_ONLY | Unity licence (not Bannon's engine) | Public Unity docs: Skinned Mesh Renderer only, sphere/capsule colliders only, cloth never pushes forces back to the world. Reference design only. |
| Cascadeur | 2026.2 | DOCUMENTED_ONLY | Free $0, NON-COMMERCIAL, .casc export only, 300 frames / 120 joints cap; Indie $19/mo or $96/yr (<$100k revenue); Pro $49/mo or $396/yr | Vendor pricing + prior records, re-confirmed by 2026-11-22 web search. Desktop app NOT installed in this VM. Offline authoring only, NOT a runtime system. |
| Unreal Lumen (+ Lumen Lite) | UE 5.8 | DOCUMENTED_ONLY | UE EULA (see Chaos) | Public UE docs: Lumen unavailable on mobile; Lumen Lite (5.8, Beta) is an irradiance-field medium mode; static scenes still use baked GPU Lightmass. |
| Bannon arenaRig / shinobiRig | 2026-11-22 | IN_HAND | Bannon own code | `bannon-arenas-lighting-build.md`: `arenaRig` in `bannon-rings-6-8/viewer/render.html`, 39 lit renders, 1 shadow-casting spot 1024 map, no SSAO (deliberate, ~30–50% phone frame cost). |
| three.js | vendored | IN_HAND | MIT | Vendor copy `bannon-actual-arenas/vendor/three/build/three.module.js`, used by the arena render harness. |
| Wwise | 2024 | DOCUMENTED_ONLY | Indie free under $250K production budget, full access, no asset limit; trial (unregistered) 200 media assets, non-commercial | Vendor pricing as reported 2026-10-04 / 2026-11-22; re-confirmed by web search this lane. No install, no registered project. |
| FMOD Studio | current | DOCUMENTED_ONLY | Free Indie under $200K annual revenue AND under $600K dev budget; Indie ~$2,000/title, Basic ~$6,000, Premium ~$18,000; FMOD logo required | Vendor licensing as reported 2026-11-22; re-confirmed by web search this lane. No install. |
| Unreal MetaSounds | UE5 | DOCUMENTED_ONLY | Included with UE5, no extra licence | Public UE docs / 2026 comparisons. No UE project on disk. |
| Kokoro-82M TTS | 0.9.4 | DOCUMENTED_ONLY | Apache 2.0, code AND weights | Prior lane `bannon-missing-voice-music.md` (researched 2026-11-22). NOT re-verified in hand: `~/workspace/_scratch/kokoro-test/` holds only pip temp dirs, no weights. |
| ACE-Step 1.5 | 1.5 | DOCUMENTED_ONLY | MIT, code AND weights; generated music commercial per model card | Prior lane (researched 2026-11-22). No clone/weights on disk here. Caveat carried over: generated songs can resemble existing styles — check originality before shipping. |
| Stable Audio 3.0 Small/Medium | 3.0 | DOCUMENTED_ONLY | Stability AI Community License — commercial free below $1M aggregate affiliate annual revenue, registration + "Powered by Stability AI" credit | Prior lane (researched 2026-11-22); HF repos gated (accept licence to download). No weights on disk here. Instrumental only — no vocals. |
| CCDIKSolver (IK) | n/a | IN_HAND | MIT | Prior lane record: vendored in Bannon tools/. Not re-read this lane. |
| AnimIT K26 decoder | n/a | IN_HAND | MIT | Prior lane record: vendored in `tools/2k26-clips-animit/K26Decode/`; 169 clips decoded, 97 landed. |

Counts: 21 systems — 6 IN_HAND, 15 DOCUMENTED_ONLY, 0 MISSING as a status
(the MISSING status is used by the refuse contract for absent runtimes /
assets, e.g. an unloaded Rapier world or an empty audio slot).

## 2. What was wired (workspace draft bricks)

Directory: `~/workspace/bannon-industry-systems/` — 6 bricks + 1 test file.
All `node --check` clean. All headless tests pass (16/16, see §3).

1. `bannon-industry-systems.js` — registry + refuse contract. All 21 rows
   above as data (`SYSTEMS`), with `getSystem`, `listByStatus`, `counts`,
   and `gate(id, action)` which refuses documented-only systems with the
   exact reason instead of proceeding.
2. `bannon-physics-ragdoll.js` — (a) Rapier adapter, interface only: it does
   NOT import, download, or execute Rapier; `attachRapier` refuses until a
   real Rapier world is handed in by the build that owns it, and accepts a
   world object with `step()` when one is supplied. (b) Dependency-free
   Verlet active ragdoll: animated pose = PD-motor target
   (kp 520 / kd 38, BANNON-DEFINED tuning starting point from the prior
   UNKING-style recipe, NOT a game-file measurement), hit impulse drops
   motors to LIMP above a threshold, STAGGER below it, `getUp()` re-engages
   at 0.85 strength, floor clamp, constraint solver. (c) 5-particle
   humanoid-chain smoke-test helper (NOT a wrestler rig — the real rig is
   the 175-joint 2K26 skeleton).
3. `bannon-cloth-hair.js` — Verlet cloth (cape/trunks/ring-skirt): 300-particle
   hero cap (Chaos Cloth budget), sphere/capsule colliders only, cloth never
   pushes forces back (Unity Cloth contract). Hair cards as spring strips
   (phone 24 / desktop 48 caps); strand hair is REFUSED on phone/desktop
   tiers (Groom LOD0, biggest GPU cost) and MISSING on heroCloseup (UE lane
   only, no UE project here).
4. `bannon-lighting-phone.js` — device tiers (phoneLow / phone / desktop /
   ue-spec-only); phone default = the verified arenaRig (1 shadow spot,
   1024 map, AO discs, no SSAO). SSAO is refused on phone with the measured
   reason (~30–50% frame cost); GTAO allowed on desktop only, behind a
   toggle, never by default. Baked-map slots (lightMap + aoMap on uv2,
   full-bake unlit for phoneLow) — all NOT_BAKED, with the exact Blender
   bake job named and not run. UE tier is spec-only (Lumen / Lumen Lite /
   GPU Lightmass mapping).
5. `bannon-audio-bus.js` — WebAudio-concept mixer mirroring Wwise/FMOD:
   buses (dialogue/music/sfx/crowd/ambience), RTPC parameters (crowdHeat,
   matchIntensity, dialogueDuck), ducking (dialogue ducks music/crowd/
   ambience by 8 dB at full duck). Asset slots (bell, crowdPop,
   entranceTheme, menuBed, narration, heroLine) all start EMPTY and refuse
   until a real file is registered, naming the pipeline that must produce it
   (Kokoro / ACE-Step / Stable Audio 3.0 / Gemini hero lines, 10 req/day).
   `middlewareStatus()` reports Wwise/FMOD as DOCUMENTED_ONLY with their
   blockers.
6. `bannon-animation-retarget.js` — retarget map (minimal 16-joint
   BANNON-DEFINED map; real 175-joint 2K26 map is TBD; unmapped joints are
   reported, never guessed), pose retargeting, root-motion extraction
   (horizontal displacement so clips play without foot sliding), analytic
   two-bone IK (reaches and clamps, bone lengths required from the real
   rig), CCD status (vendored CCDIKSolver is reported, not executed here).

## 3. Test results

Command: `node bannon-industry-systems.test.cjs` in
`~/workspace/bannon-industry-systems/` — **ALL 16 TESTS PASSED**, exit 0.
All 7 files `node --check` clean (node v24.22.1).

- Registry: counts add up (6 IN_HAND / 15 DOCUMENTED_ONLY); Rapier row
  IN_HAND with verified sha; Euphoria study-only; Havok do-not-buy; gate
  refuses documented-only systems.
- Physics: Rapier adapter refuses without a world, accepts a fake world
  with `step()`; Verlet body steps, stays constrained (max error < 0.05),
  falls to the floor and never goes below it; hit below threshold staggers,
  `getUp()` re-engages; bad inputs refused.
- Cloth/hair: grid over 300 particles refused; 10x10 cloth steps and stays
  out of a sphere collider; non-sphere/capsule collider refused; strands
  refused on phone; hair cards simulate; over-cap count refused.
- Lighting: phone tier picked by default; SSAO refused on phone/phoneLow;
  GTAO allowed on desktop; UE tier flagged spec-only; bake spec NOT_BAKED.
- Audio: RTPC bounds enforced; ducking is 0 dB at dialogueDuck 0 and 8 dB
  at 1; empty bell slot refuses, plays after registration.
- Animation: unmapped joints reported; root motion horizontal distance
  exact; two-bone IK elbow lands at the exact bone length and clamps
  out-of-reach targets; CCD without a solver is MISSING.

Bugs found and fixed during testing (all in this lane's own code/tests):
1. `gate()` extra payload overwrote the refuse status — fixed to use
   `systemStatus` as the extra key.
2. Test miscounted Rapier steps (attach validates only; only `rapierStep`
   steps) — test expectation corrected.
3. Real brick bug: floor clamp ran before the constraint pass, which pulled
   particles back below the floor — fixed by re-clamping after constraints.
4. Test measured cloth-sphere distance against the wrong centre — test fixed.

## 4. What is still blocked (exact blocker in plain words)

- **Rapier runtime execution.** The tarball is verified on disk, but it was
  not extracted, installed, or run in this lane (prior lane's execution-risk
  hold was respected for the package itself; only listing / LICENSE /
  package.json were streamed out). Blocker: needs a build-machine step with
  an explicit go-ahead to extract the tarball, init the WASM, and hand the
  world to `attachRapier()`. Nothing in this lane runs Rapier physics.
- **Unreal lane (Chaos, Lumen, Groom, MetaSounds).** No UE project exists
  (`bannon-sdks/ue5/` is empty) and there is no build machine that can run
  the UE editor. Blocker: a machine with UE 5.8 installed and a Bannon UE
  project created. Until then every UE system is spec-only, and Lumen /
  Nanite are unavailable on mobile in any case.
- **Jolt / open ragdoll repos.** Not cloned. Blocker: a clone + licence
  verification step (`git clone --depth 1` per the prior PULL_LOG) — not run
  here because the native lane is not the shipping web build.
- **Cascadeur.** Desktop app not installed; free tier is non-commercial and
  exports `.casc` only. Blocker: install + evaluate on the free tier, and
  the owner's word before any Indie spend ($96/yr). It is offline authoring
  only and never a runtime system.
- **Wwise / FMOD.** Neither installed, no project registered. Blocker:
  registering a project under the free Indie tier is an owner/account step
  (Wwise under $250K budget; FMOD under $200K revenue + $600K budget).
  The web build uses the WebAudio bus brick instead.
- **Kokoro / ACE-Step / Stable Audio.** Researched, not installed; no
  weights on disk. Blocker: install on a build machine (`pip install
  kokoro`; ACE-Step clone; Stable Audio gated HF download needs the
  owner's account action to accept the licence).
- **Baked lighting.** No lightmap / AO map exists for any arena. Blocker:
  a Blender Cycles bake per arena (second UV channel, non-overlapping
  unwrap + padding), which has not been run.
- **Real 175-joint retarget map.** The brick ships a minimal 16-joint
  BANNON-DEFINED map. Blocker: the real joint map must be taken from the
  2K26 skeleton files before shipping; unmapped joints currently hold bind
  pose.
- **Godot zip.** In hand but not extracted or run. Blocker: extraction is a
  separate step; Godot is a benchmark/fallback engine, not the shipping
  build, so this was not done here.
- **Nothing in this lane was pushed to git, merged, or landed on the
  playable build.** Landing is a separate PR step owned by the parent lane.
