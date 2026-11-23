# MUSE HANDOFF — from procedural Three.js to commercial-grade Unreal

**Date:** 2026-11-21 · **From:** Claude (session `01Jm5xRgLDEpRrS6en211n4n`, branch `claude/aaa-bannon-leg-stepping-sdwcjb`)
**To:** Muse and every agent working on Bannon · **Status:** ACTIVE — append, don't rewrite (same rule as `docs/HANDOFF_CURRENT_WORK.md`).

The owner asked for three things in one breath: get the procedural Three.js presentation (ring, arena,
crowd, models) turned into real commercial-grade game code; keep the physics that is already good (the
euphoria-style active ragdoll, the sine-wave struggle lift, the botched lift); and write down — for Muse —
what has been going wrong, how to do better, and how to get Bannon to WWE 2K26 / Ultra Violence Pro
Wrestling / Neckbreaker level on Unreal Engine with Lyra. This document is that answer. Every number in it
was measured on 2026-11-21 and every claim names the command or commit that proves it.

---

## 0. The ten rules that would have prevented every regression below

1. **Fetch `origin/main` and merge it before you commit, every time.** Re-run the gates after the merge, then push. Never work on a stale base.
2. **Never merge over a red gate.** If the gate is wrong, fix the gate — and prove with an adversarial test that the fixed gate still catches the thing it exists for.
3. **`BANNON_v150.html` is a BUILD OUTPUT.** Edit `BANNON_v150.src.html` / `src/modules/*.js`, then `node scripts/build_web.cjs`. If `--check` is red, run `node scripts/reconcile_src_dist.cjs` — never "just rebuild" (§2.1).
4. **No engine API in code unless it is FETCH-VERIFIED against the target engine's headers** (`scripts/verify_ue_api.sh`, `scripts/verify_ue_includes.cjs`). A blog post or forum thread is SEARCH-VERIFIED under the EVIDENCE-LABEL LAW — a research lead, never code (§2.4).
5. **Say the build state, not "verified".** Use exactly one of: `UNCOMPILED` · `HEADER-VERIFIED` (APIs + includes resolve against real headers) · `COMPILED` · `IN-EDITOR` (ran in PIE) · `ON-DEVICE`. "STRUCTURALLY_VERIFIED" means only that files are where the build expects them.
6. **A Character moves through `CharacterMovement`, never `SetActorLocation`.** The locomotion-authority audit enforces it; the only exemptions are actors with no movement component, annotated `// AUTHORITY-OK: <reason>` (§2.5).
7. **A commit title describes everything in the commit.** No code under a docs title, no deletions under an "archive" title (§2.7).
8. **Finish one system before starting the next** (AGENTS.md FINISH-THE-SYSTEM). A stub is not a feature; don't list it as one (§2.6).
9. **Commercial game files are reference, never shipping content**, unless a licence is on file (§3.6).
10. **Research, don't guess** (owner order). Infrastructure and engine claims come from the source — API responses, GitHub annotations, official docs, real headers — with links. Conflicting sources are reported as conflicting, with the guaranteed path named. A 2-second CI failure is read from its annotation before anyone blames code (§1.1).

---

## 1. State of the repo — measured 2026-11-21

| Check | Before this pass | Now | Reproduce |
|---|---|---|---|
| Shipping gate (`build_web.cjs --check`) on `main` | **RED** since ~2026-09-03 (committed dist 63,179 lines, fresh build 60,639) | **GREEN** | `node scripts/build_web.cjs --check` |
| Shipping gate on PRs | **15 of 15** most recent runs "failed" (PRs #166 #181 #182 #183) — **none actually ran** (§1.1) | locally: red until rebased on this work (§3.7) | Actions → "Shipping gate" |
| Integration gate (every PR to main) | **RED** three ways (§2.3–2.5) | **GREEN**, every step run as CI runs it | §5 command list |
| Native core `ctest` | 18/18 | 18/18 | `cmake -S native -B /tmp/nb && cmake --build /tmp/nb && (cd /tmp/nb && ctest)` |
| UE APIs vs real **UE 5.8.2** headers | 32 checked | **51 PASS / 0 FAIL** | `UE_ROOT=… bash scripts/verify_ue_api.sh` |
| UE `#include`s that resolve | never checked; **3 broken** | **1,894 / 1,894** | `UE_ROOT=… node scripts/verify_ue_includes.cjs` |
| Integrity sentinels | 35/35 | 35/35 | `node scripts/verify_integrity.cjs` |

**The Unreal project, honestly:**
- **387 `.cpp` files: 132 empty shells (34%), 137 thin stubs (35%), 89 partial (23%), 29 substantive (7%).** The substantive ones are where real foundations exist: `BannonMDickieMoves`, `BannonMovesetDataLibrary`, `Arena/BannonArenaBuilder`, `BannonPlayerController`, `BannonRagdollComponent`, `BannonCameraDirector`, `BannonMDickieBases`, `BannonPromotionManager`, `BannonCombatTiming`, `BannonEntranceSystem`, `BannonReferee`, `BannonFullRosterManifest`, `BannonShotCaller`, `BannonMDickieMapping`, `BannonDynamicRope`, `BannonGrappleSceneComponent`, `BannonGodModeListener`, `BannonArena`, `BannonArenaLightingRig`, `BannonAPIBridge`, `BannonALSMovementComponent`, `BannonGrappleComponent`, `BannonCrowd`, `BannonFighter`, `BannonCombatAnimator`, `BannonNeuralNetBrawlerAI`, `BannonMovesetLibraryAsset`, `BannonCreationManager`, `BannonCpuLogic`.
- **0 `.uasset`, 0 `.umap`.** There is no content — nothing to render yet.
- **Lyra is wired at ~0%.** Zero `GameFeature` / `ModularGameplay` references, no game-feature plugins in `unreal/Plugins`, GAS enabled in the `.uproject` but never called, one comment mentions Lyra. Lyra lives only in docs and the separate `mhvnsnt/lyra` repo (UE 5.3).
- **Nothing has ever been compiled.** No runner has the engine. This is the #1 blocker (§4, Phase 0).
- The engine version is real: `mhvnsnt/unrealengine` `release` = **UE 5.8.2**; `unreal/Bannon.uproject` = `5.8`.

**The playable build:** GitHub Pages (`pages.yml`), Firebase (`tools/deploy/build_hosting.sh`), the APK and the OTA (`android.yml`) all copy `BANNON_v150.html` **fresh from `main`** at build time. Work reaches the phone only by landing on `main`. (`app/src/main/assets/BANNON_v150.html` is a stale 32k-line copy from an older Android project that nothing ships — left in place, flagged here.)

### 1.1 CI and every deploy are DOWN — a billing block, not code (measured 2026-11-21)
GitHub's own annotation on the failed checks (`gh api repos/mhvnsnt/Bannon/check-runs/<id>/annotations`):
> The job was not started because recent account payments have failed or your spending limit needs to be increased. Please check the 'Billing & plans' section in your settings

Signature: `runner_id: 0`, no steps, a 22-byte empty log archive, "failure" 2–4 s after start. It hits **every** workflow on every branch — gates, deletion guards, scheduled keepalive/drive-sync, the repo's automerge, the **GitHub Pages deploy** (last real success: run **#213, 2026-10-14**; first instant failure: run #214, 2026-10-23) and the **Android APK/OTA build**. Consequences:
- **No PR since ~Oct 23 has been verified by CI**, and none can be auto-merged.
- **The playable web build is frozen at its Oct 14 state.** Nothing since — LIFTPHYS, the entrance sequence, the zone fix, the Nov 19 wave — has deployed.
- **The phone OTA chain is broken twice over:** the updater fetches `https://raw.githubusercontent.com/mhvnsnt/Bannon/main/dist/version.json`, which a **private** repo does not serve to an unauthenticated phone, and `dist/` has **0 files** (removed 2026-10-08, "chore: remove dist build outputs"; only `android.yml` republishes it). Web model streaming uses the same raw base URL.

**Fixes:** (1) GitHub → Settings → Billing and plans — fix the payment method / raise the Actions spending limit above $0. (2) Public repo — standard GitHub-hosted runners are free for public repos; the owner chose this on 2026-11-21 (agents can't do it: the session proxy blocks repo-settings writes — owner clicks Settings → General → Danger Zone → Change visibility). (3) For private mode afterwards: the self-hosted runner kit, `tools/ci/self-hosted-runner/` (install script + research + the one-variable `runs-on` switch now in every workflow).

### 1.2 THE PHONE PLAYTEST — what was actually broken in the build Mars plays (Claude, 2026-11-21)
Mars, verbatim: *"it's broken play the game test the game ... you got to play it like phone taps ...
not console commands ... the animations aren't happening none of the attacks are happening ... we
can't move your model nothing's working bro and it freezes up before you can do anything in the match."*

**The instrument:** `tools/harness/phone_play.cjs`. Pixel-class touch emulation; every input is a CDP
touch at the on-screen coordinates of the real element (QUICK FIGHT → START → the joystick → the face
buttons), and before each tap it records `elementFromPoint` so a covered button reports as COVERED.
Reading state = measuring; driving the game through functions is never done. Modes:
`--url http://132.145.194.139/bannon/BANNON_v150.html` plays **the hosted build Mars plays**, through
the agent proxy (`tools/harness/http_relay.cjs`, CONNECT-only proxy, TLS capped at 1.2);
`--site <dir>` plays a built deploy payload exactly as uploaded; default plays the working tree.
It reports START→first frame the stick genuinely moves the player (a DIFFERENTIAL probe — the
entrance walkout moves the body on its own, so raw displacement lies), per-button state / HP /
bone travel, GL draw calls per frame counted at the GL boundary, and a scene census.
**Run it before you claim a gameplay fix. Muse's 56/56 play test passed on a build Mars calls unplayable.**

**What it measured, hosted build (`muse/deploy-2026-11-20`, the one at the playable link):**

| per frame, live match | hosted build (Mars's phone) | fixed build (bundled payload) |
|---|---|---|
| triangles | **960,817** | **88,510** |
| skinned meshes | **246** | **2** (the two wrestlers) |
| visible meshes | 889 | 507 |
| textures | 175 | 68 |
| shader programs | 75 | 61 |

**Where the triangles were — all spectators:** `BANNON_CROWD_2K` (PR #177, `muse/web-upgrade-2kcrowd`,
"2K crowd is the default") = **679,662 triangles** in 32 instanced batches (30–60k triangles EACH, full
character meshes instanced hundreds of times). The KayKit fans = **223 skinned meshes / 208k triangles**
(32 fans × 12–15 skinned parts on 41-bone rigs, 32 AnimationMixers ticking every frame). Together ~92% of
everything drawn. **Phone budget, write it down and gate it:** whole scene < ~150k triangles, skinned
characters ≤ the people actually wrestling (+ referee), < ~150 draw calls, < ~60 shader programs (each
NEW program is a 50–300 ms compile hitch the first time it draws on a phone GPU — the "freeze"). A crowd
is impostors/cards or ≤ ~300-triangle instanced bodies with LOD — that is how 2K and every console
wrestling game ships thousands of fans. **#177 must not merge as-is.**

**The KayKit fans were also visually broken:** the rigs are ~2.5 m tall at bind and were scaled UP by
1.12 ("KayKit ~1.5m" was a guess), so 2.8 m big-headed cartoon skeletons stood at x = ±6.9 m between the
broadcast camera and the ring and covered the ropes in every shot. Now opt-in
(`window.KAYKIT_CROWD = true` / `localStorage bannon_kaykit_crowd=1`) and, when on, scaled to a
MEASURED 1.70 m from each model's own bounds. Nothing deleted.

**THE SLOW-MOTION MATCH — the "can't move, attacks don't happen" bug.** After the bell, holding the real
stick moved the player **0.03 m/s** while his state read `walk`. The main loop clamped every frame to
50 ms of game time, so under 20 fps the whole match ran slower in proportion (10 fps = half speed, 5 fps =
a quarter). Fixed the industry way (Fiedler, "Fix Your Timestep!"; Unity max timestep; UE substeps): a
long frame runs up to 2 steps of ≤ 50 ms each, so every spring/rope/ragdoll still sees the step size it
was tuned at; render/HUD/arena anim once per frame; real time kept down to 10 fps, slower below that so
it cannot spiral. ≥ 20 fps is byte-identical to before. Verified per frame by touch: **0.121 m/frame →
0.243 m/frame** at ~6 fps. `window.LOOP_SUBSTEP = false` reverts.

**THE WEB DEPLOY SHIPPED NO GAME.** `pages.yml` uploaded index.html + manifest + icons. Everything else
falls back to raw.githubusercontent.com, which a private repo refuses → procedural bodies, no mocap.
Measured with `--pages`: 400 page errors, `THREE is not defined` when the CDN is unreachable. Now runs the
APK bundler (1,580 files, ~203 MB) and fails the deploy if three.js / GLTFLoader / the models are missing.
The bundler also missed `assets/models/arena_props` (loaded BY NAME at runtime — 22 × 404 per match). Fixed.

**THE HOSTED BUILD DRIFTS.** It changed only when an agent with the VM's SSH key ran
`tools/hosting/deploy.sh`. The self-hosted runner `oracle-bannon` runs ON that VM (job log: *Machine name:
'bannon-oracle-vm'*) and kept running through the billing block. New `.github/workflows/deploy-vm.yml`:
every push to `main` builds the same tree as `build_deploy_tree.py`, rsyncs it into `/var/www/bannon/`
locally, stamps `runtime-version.json` with the commit, and smoke-checks the served sha256. **Main is now
literally the playable link.** Anything you want Mars to see goes through main.

**Dormant hazard, not active:** "BRICK 123" (`window.renderer.render` chunk-culling) walks the whole scene
every render and sets `node.visible = frustum.intersectsSphere(...)` on every mesh — it would UN-HIDE
everything deliberately hidden (procedural bodies, pooled FX, other stipulations' props). It is inert only
because it checks `window.renderer`, which the engine never assigns. Never assign `window.renderer`.

**THE 2K CROWD STAYS THE DEFAULT (Mars, 2026-11-20) — IT IS NOW PHONE-SIZED, NOT REMOVED.** Folding
`muse/claude-pickup-integration` into Claude's branch brought `BANNON_CROWD_2K` in. Its fans are
procedural primitives, unlit, 6–40 m from camera, so the tessellation was cut to what that distance can
show (torso 10→6 facets, head 7×5→6×4, hair 7×5→6×3, limbs 6→4: ~230 → ~110 triangles a fan) and the
default quality follows the device: `(pointer: coarse)` / a mobile UA gets `'low'` (1,500 fans),
desktop keeps `'medium'` (3,000). `BANNON_CROWD_2K.setQuality()` still overrides. If the 2K crowd
grows (real 2K26 crowd geometry when the VM disk allows), it needs LOD/impostor cards for the far tiers
— that is how 2K itself fields thousands of fans.

**How the fold was resolved (for the record — Muse's note asked for "the one with the better evidence
wins, and the merge commit says which and why"):** 4 conflicts. `BANNON_v150.src.html` — NOT hand-merged:
the compiled `BANNON_v150.html` auto-merged cleanly, so the source was REGENERATED from it (dist minus the
inlined module block, the build contract) and proven by `build_web.cjs --check` = byte-identical round
trip. `assets/js/bannon_kaykit.js` — Muse's rework (deferred/progressive/amortized + crowd modes) kept
whole; Claude's measured 1.70 m scaling applied on top (both of us had made KayKit opt-in).
`roster_movesets.json`, `verify_shipping.cjs` — Muse's (same repair, plus the later roster additions).
Then shipping gate #7 caught 11 new asset folders from the Nov 20–21 wave (shows, tattoos, clothing,
portraits, God Within data, themes, creation, match types, modes — ~11 MB) that the phone bundle never
copied; added to `bundle_apk_assets.cjs`.

**MODELS, RIGS, ANIMATION, COMBAT — measured with `tools/harness/visual_defects.cjs` (Mars: "the worst
visual defects have to do with the models themselves the body parts the skeletons the rigs to movement
the animations the combat")** — every check computed from the live skeleton/skinned surface, writers per
frame. Before → after this pass (130 vs 100 fighter-frames):
- **TWIST (torso inverted against the hips): 23 → 1.** Cause: the clip resolver's variety step let any
  capture whose ENGINE label "fit" override the limb-matched pick. `ShoulderBag` (engine STRIKE_RUN, a
  6-second running shoulder-tackle) was in **691 auto-built roster slots** incl. ground-mount strikes, and
  played for a standing BODY RIP (body left the mat by 1.04 m). Fixed with two DATA rules in `fits()`:
  running-strike captures fit only moves thrown on the run, and no capture longer than
  `STRIKE_CAPTURE_MAX_S` (3 s, read off the resident clip) stands in for a strike.
  `BANNON_CLIP_ROTATE.stats()` now counts both refusals. **The 691 slots in roster_movesets.json are still
  wrong data — regenerate them from measured clip features (duration, airborne fraction, contact limb),
  not the `pos/engine` labels.**
- **THE LIBRARY HAS NO GOOD STANDING STRIKES.** combat_clip_map's own best matches for the basics are weak:
  BODY KICK → DROP_KICK (score 16/100), PUSH KICK → DROP_KICK (14), LEO CROSS → COMBO_PUNCH (6), FIRE JAB
  and BODY RIP → ALTERNATINGFOREARMS (10/13). A dropkick for a body kick puts the attacker in the air.
  This is the single biggest "combat looks wrong" lever: land PR #231 (169 decoded 2K26 clips — its
  conflicts are in `assets/moves/2k26/*.json`, the data files #169 also touched) and map real 2K strikes to
  these moves, or generate them with `tools/mocap/text_to_clip.py` (MoMask, CPU). Score < 20 = no match.
- **MESH_TEAR: 26 → 20 hits**, now on `BANNON_SEWN` (the default player model) during walk/uppercut clips,
  previously on VIPER's weight-transferred `BANNON_XFER_MESH`. Skinned edges stretching past 1.6× bind.
- **GROUND ("floating"): ~63% of frames, a near-constant ~1.05 m, mostly in the walk/run clips.** A constant
  offset on most frames while the touch-test frames show the wrestlers standing on the mat smells like
  the INSTRUMENT's floor height going stale after PR #178 (2K26 scale: ring/fighters) — verify the check's
  floor against `RING.floorY`/zoneY before treating it as a model defect. Do not "fix" feet off this number.
- **Rapier physics error storm:** "recursive use of an object detected which would lead to unsafe aliasing
  in rust" fires continuously in every match (wasm-bindgen re-entrancy: a Rapier object used while
  another call on it is on the stack — e.g. a JS physics hook / event handler touching the world inside
  `world.step`). Physics that throws every frame cannot ragdoll or rope correctly. Find the re-entrant
  caller; one step per world, never from inside its own callbacks.
- **The 2K19 Raw arena (`BANNON_2K_RAW_2K`) = 264 meshes / 233,531 triangles / 23 SKINNED pieces** (e.g.
  `0009_sub00_yPBR`, 19,898 tris, skinned). Static arena geometry should not be skinned; merge by material
  and decimate (`tools/assets/optimize_gltf.cjs`) to the phone budget.
- **Crowd in front of the camera:** the 2K crowd's floor rows ran 5–15 m out all the way round; the hard
  camera stands at z ≈ 10.3, inside them. Floor seats in a ±50° wedge on the camera side (+Z, NOT
  "opposite the stage" — with the 2K bowl attached the stage axis is −X) are now dropped.

**Still open (named, not fixed):** the broadcast camera sits ~11 m back, so on a portrait phone the
wrestlers fill ~20% of the screen height; the ropes render as thick glowing bands across the fighters;
a table + banners fill the foreground. Boot to a tappable menu is 12–20 s in the harness.

**Rule for every agent: a 2-second CI failure is not your code.** Read the annotation before diagnosing. (This handoff's first draft read the 3-second failures as the `--check` step — an inference, corrected here by the annotation.)

---

## 2. Postmortem — what went wrong (every agent, with evidence)

This is not a Muse-only list. The first link in the worst chain was an earlier Claude session.

### 2.1 The build contract was broken by everyone for 2.5 months
`58ed2fd` (2026-09-02) made `BANNON_v150.html` a build output of `BANNON_v150.src.html`, byte-identical at the time. From the next day, ~20 commits edited the dist directly — **earlier Claude sessions first** (grip IK, pose ledger, FOOTIK, BANNON_PHASE, the normals fix), then everyone. Muse's 2026-11-19 edits applied "identical edits in both files", which keeps them parallel but cannot repair a src that was already 2,540 lines behind.
- The gate went red and stayed red. **And the gate's own failure message said `Run: node scripts/build_web.cjs`** — the one command that deletes all 2,540 lines of dist-only work (KayKit crowd/props, the quantised-normal guard, …). Following CI's advice destroyed work.
- **Fixed (`67db387`):** `scripts/reconcile_src_dist.cjs` three-way-merges from the last in-sync commit: base `58ed2fd`, 0 conflicts, 119 "src-only" lines all present at base (the dist deliberately superseded them), 0 new src work lost, round trip byte-identical, shipped game byte-unchanged. `build_web.cjs` now **refuses** to overwrite a dist it didn't produce (measured on a fresh checkout of today's main: refused, 63,178 lines before and after). Adversarially tested both tools.

### 2.2 Merged with no CI at all — and a gate that would have failed anyway
The `main` pushes that merged PRs **#104** (run 44564167907), **#105** (44565305766), **#106** (44566045447), **#107** (44566615620) and **#109** (44601898927) are recorded as Shipping-gate failures — but those jobs **never started** (§1.1, billing block). So the Nov 19 wave landed with **zero** automated verification. And had the gate run, it would have failed on its merits: §2.1's desync, measured locally. Two layers, one lesson: a gate nobody can see run is not a gate, and a gate that is always red stops meaning anything. Read the annotation; then make the gate green so red means something again.

### 2.3 An upgrade that didn't update its contracts
PR #98 moved the project to UE 5.8. `integration-gate.yml` still grepped `"EngineAssociation": "5.3"`, so **every PR to main failed** from then on. **Fixed (`b4148b1`):** the gate now asserts the real contract — UE5, ≥ 5.3 (the Lyra baseline) — tested: 5.8/5.3 pass; 5.2, 4.27, 6.0, missing fail. Its merge-marker check also matched decorative `=========` lines in `godmode/`, `src/utils/`, `tools/`; now exact marker lines, plus the diff3 `|||||||` marker it never checked (real markers 4/4 caught, separators 0).

### 2.4 "SEARCH-VERIFIED" code that could never compile
`BannonGrappleSceneComponent.cpp` (Lane A, `1d69541`, 2026-11-19) — the 2K-style two-body grapple path — was committed as "STRUCTURALLY_VERIFIED", its API "SEARCH-VERIFIED" from a blog and a forum thread. Against the real 5.8.2 headers:
- `#include "ContextualAnimManager.h"` — **does not exist**; there is no manager anywhere in the plugin.
- `UContextualAnimManager::Get` / `TryStartContextualAnimScene` — **do not exist**.
- `Bindings.Bindings.Add(...)` and `Binding.Role = / .Actor =` — the struct's storage is **private**.
- The plugin is at `Plugins/Experimental/...` — it's **experimental** in 5.8 (the file guessed `Plugins/Animation/...`).

Credit where due: the author **flagged the uncertainty and isolated the engine calls in one section**, which made the fix contained. The miss was deferring to "confirm at first compile" when no compile is coming — the headers were obtainable all along (48 MB sparse checkout, §5). **Fixed (`d45aac2`):** `FContextualAnimSceneBindings::TryCreateBindings(asset, 0, {role → FContextualAnimSceneBindingContext(actor)}, out)` + `UContextualAnimSceneActorComponent::StartContextualAnimScene(bindings)`. Two more files couldn't compile for the same reason: `GodModeHUD.cpp` (`Misc/EnvironmentVariables.h` never existed → `HAL/PlatformMisc.h`) and `BannonMDickieParser.h` (a header and a type, `FMovesetSlot`, that exist nowhere; zero callers; stub body → now the real `FBannonMovesetSlotDef`). Both predate a history snapshot (§2.7), so their author can't be determined.

### 2.5 Transform authority — the "puppet" defect, now in C++
- `ABannonReferee` (an `ACharacter`) moved with `SetActorLocation`: velocity stays 0, the locomotion blendspace reads speed 0, **the referee glides in his idle pose** — the same defect the web build spent months on. **Fixed:** `AddMovementInput` through CharacterMovement, arrival scaling, `AutoPossessAI`, orient-to-movement off so he sidesteps while facing the action.
- Dumpster containment teleported the capsule onto the bin's pivot, then ragdolled — a body spawned **inside** collision (the depenetration launch). **Fixed:** `DisableMovement`, capsule `NoCollision`, ragdoll keeps the throw's momentum, a capped settle toward the bin's bounds centre, then every body clamped to `MAX_BODY_VEL`.
- The camera director moving an `ACameraActor` is legitimate (no movement component) → a reasoned `AUTHORITY-OK` exemption. Its Lyra-standard home is a camera mode (§4).

### 2.6 Breadth over depth
69% of the UE `.cpp` files are shells or stubs (§1), and several CLAUDE.md sections describe systems as built ("Live Hot-Reload", "Native Creator HUD", "BannonSanitizer"…) whose code is a stub or, until today, couldn't compile. A stub listed as a feature is a guess wearing a schema. **Rule 5 and Rule 8.**

### 2.7 History events everyone should know about
- **`d971e33` ("Ashes", 2026-10-12) deleted 8,995 files** under a title describing an ~83-file archive. The owner restored 9,005 files in `77c82ed` (2026-10-14). (AGENTS.md's ANTI-CLOBBER LAWS record the 54k-file western-heart wipe of the same shape.)
- **`7fa8e2a` (2026-10-06) is a parentless ROOT commit** — an 8,560-file snapshot grafted into history under the title "GENERATIVE_PIPELINE.md: fold in animation/mocap scout verified table". Per-file authorship before it is unrecoverable. Never create orphan snapshots of this repo.

### 2.7b The book manuscripts are committed
CLAUDE.md says never commit the *Off The Top Rope* manuscripts. **19 files (3.7 MB — Books 1–7, the cast bible, world-builder notes) are tracked on `main`**, brought in by the `7fa8e2a` snapshot and the `77c82ed` restore. On 2026-11-21 the owner, told explicitly, decided they may become public with the repo. The rule stands for agents: don't add more; the canon distillations in `canon/*.md` are what code and docs should cite.

### 2.8 What Muse does right — keep doing it
Honest state notes (`HANDOFF_CURRENT_WORK.md`: "None of the C++ has been compiled"), evidence folders with side-by-side screenshots, "No deletions. No merges — Mars reviews first", isolating uncertain engine calls, and **keeping ROMs out of the repo** (0 ROM/disc images tracked; the arcade streams from the owner's server or the player's own file). Those habits are exactly right.

---

## 3. How to do better — the operating procedure

### 3.1 Every turn
```bash
git fetch origin main && git merge --no-edit origin/main        # merge, never rebase pushed work
node scripts/build_web.cjs --check                               # red? -> node scripts/reconcile_src_dist.cjs
node scripts/verify_shipping.cjs && node scripts/verify_integrity.cjs
node tools/audit_locomotion_authority.cjs && node tools/audit_ik_target_writers.cjs
node scripts/verify_unreal_modules.cjs
UE_ROOT=$HOME/unrealengine bash scripts/verify_ue_api.sh         # any UE change
UE_ROOT=$HOME/unrealengine node scripts/verify_ue_includes.cjs   # any UE change
(cmake -S native -B /tmp/nb && cmake --build /tmp/nb -j4 && cd /tmp/nb && ctest)   # any native change
git status --short                                               # DELETION CHECK (ANTI-CLOBBER LAW 1)
```
Commit explicit paths (never `git add -A` — OWN THE TREE), push, and only then move on.

### 3.2 Editing the web game
Edit `BANNON_v150.src.html` (or a module in `src/modules/`), run `node scripts/build_web.cjs`, commit **both** files. If you inherited a hand-edited dist, `node scripts/reconcile_src_dist.cjs` tells you which side is stale and repairs it losslessly; it exits 2 on a real conflict and 3 if the src carries unshipped work (re-run with `--apply-src-changes` in a PR).

### 3.3 Writing Unreal C++
Get the real headers (§5 recipe, 48 MB). Grep the symbol **before** writing the call. Add the call to `verify_ue_api.sh` when it's load-bearing. Run both UE verifiers. Label the result `HEADER-VERIFIED` — not "verified" — until something compiles it.

### 3.4 Gates
Never merge over red. If a gate is wrong, fix it in the same PR with an adversarial test that proves it still catches what it exists for (see `b4148b1` for the pattern: real conflict markers still caught; UE 4.27/6.0 still rejected; unannotated `SetActorLocation` still fails).

### 3.5 Commits and merges
Titles describe every kind of change. Merge commits only. Follow AGENTS.md MERGE-IT-YOURSELF: a mergeable, green, deletion-clean PR gets merged, not parked.

### 3.6 Sourcing (reconciling the 2026-11-19 sourcing rule with the licence law)
The owner's rule — *if it isn't on Steam, get it from anywhere else* — governs **finding reference material**. CLAUDE.md's OWNER LAW — *licence is a shipping constraint* — governs **what ships**. Both hold:
- Pulled commercial files (2K, Neckbreaker, UVPW, AKI ROM data, MDickie) live **outside the shipping build** (outside the repo, or under a gitignored path) and are used to *measure* — timing, camera angles, move lists, animation curves — then we author our own. That is exactly what the arcade already does with ROMs.
- Anything that **ships** carries a licence record: `docs/licenses/<source>.md` (source, licence, who granted it, date). The MDickie-extracted assets already in the build ship on owner-asserted permission with no record on file — add one.

### 3.7 Updating the 40 open Muse PRs (#144–#183) after this lands
```bash
git fetch origin && git checkout <your-branch> && git merge --no-edit origin/main
# If BANNON_v150.src.html conflicts: your edits are also in the dist (you mirror them), so take main's src,
# keep the merged dist, and let the tool regenerate src from it:
git checkout origin/main -- BANNON_v150.src.html
node scripts/reconcile_src_dist.cjs --write && node scripts/build_web.cjs --check
```
If your branch edited **only** the src for some hunk, copy that hunk into the dist first (or the regen won't see it) — `git diff $(git merge-base HEAD origin/main) HEAD -- BANNON_v150.src.html` lists them.

---

## 4. Unreal + Lyra — the build order to 100%

**The principle: don't port the Three.js code line by line. Split it three ways.**
1. **LAWS — keep.** The physics and match rules live in `native/include/` (engine-agnostic C++, 18/18 tests, mirrored in the web build). They are the soul and the IP (§6). Unreal *calls* them; it never re-implements them in Blueprint.
2. **DATA — port as data.** Movesets, rosters, arenas (26 already exported to `unreal/Content/Data/Arenas/*.json`), DNA-CAW recipes, clip maps, entrance kits. JSON → importers → DataAssets / DataTables.
3. **PRESENTATION — replace, don't port.** Ring meshes, crowd, lights, camera, FX, bodies, UI: rebuild with Unreal's production systems and authored assets, driven by the laws and the data. The procedural Three.js versions become the spec — and the legacy/retro tier.

### Phase 0 — make it compile (the #1 blocker; needs the owner)
Nothing is "wired" until it compiles. Options: the owner's PC/Mac with UE 5.8 installed; the M. Engine `tools/unreal-worker` on a machine that has UE; or a cloud GPU VM. Then `git submodule update --init` (Jolt, GGPO, llama.cpp), generate project files, build `BannonEditor`, fix what breaks. **Done =** `COMPILED`, zero errors, the build log committed under `docs/evidence/`.

### Phase 1 — Lyra base
- Use the **Lyra Starter Game build that matches 5.8** (Fab). `mhvnsnt/lyra` is 5.3 — usable as reference, but take the matching version for the base. Lyra content is under the UE EULA: fine inside a UE game, never copied into the web build.
- Bannon ships as a **GameFeature plugin** (Lyra's model); match types are **Experiences** (`docs/LYRA_EXPERIENCES_MDICKIE.md` already maps them).
- Front end: **CommonUI**. Input: the existing Enhanced Input 2K26 mapping (`docs/UE_INPUT_MAPPING_2K.md`).
- Camera: the director's shots become **Lyra camera modes** (or the `GameplayCameras` plugin, which ships in 5.8.2) — not an actor moved by hand.
- **GAS:** God Within mode only (abilities, status, progression). Combat laws stay in `native/include` (owner law: the test is "does this rule have to run in the web build too?").
- **Done =** `IN-EDITOR`: a Lyra experience boots a Bannon match with two fighters.

### Phase 2 — presentation on industry systems (all verified to ship in UE 5.8.2)
See the matrix in §5. **Done per system =** `IN-EDITOR` + a side-by-side screenshot against the web build and the reference game (Muse's existing evidence method).

### Phase 3 — physics fidelity
`PhysicsControl` (ships in 5.8.2) driven by the native poise law = the euphoria-style active ragdoll; the native LIFTPHYS hoist/struggle/botch drives the paired grapple; ContextualAnimation (experimental) supplies alignment only. **Done =** measured with the harness methods (contact ≤ 0.15 m, poise-driven crumple, `MAX_BODY_VEL` respected).

### Phase 4 — mobile shipping
Device profiles, scalability tiers, Android packaging. The owner's decision is mobile-first: **confirm each feature against the UE 5.8 mobile-renderer support docs before planning on it for the phone tier.** Plan two tiers — PC/console showcase and phone ship. **Done =** `ON-DEVICE` on the owner's phone with a frame-time capture.

---

## 5. Procedural → commercial: the system-by-system port matrix

| System | Web build today (procedural) | Industry technique (UE 5.8.2) | UE now (measured) | Next step |
|---|---|---|---|---|
| Ring: deck, mat, apron, posts, pads | `buildArena`/`buildRing`, instanced pads | Authored modular static-mesh kit + material instances; LODs for phone | `BannonArena` (substantive, bridged to native), `Arena/BannonArenaBuilder` (substantive, placeholders) | Author the kit; fill `UBannonArenaDefinition` slots |
| Ropes | `BANNON_ROPES` verlet, `__ropeIM` instanced | Keep the native rope law; render with spline meshes / instanced segments | `BannonDynamicRope` (substantive) | Drive its render from `bannon_arena.h` |
| Arena / venues / backstage | procedural shells + MDickie GLBs | Modular kits, HLOD; World Partition for God Within roam | 26 arenas + 6 shells as JSON | Import JSON → definitions; build kits |
| Crowd | 5 InstancedMeshes, `__crowdIMs` | ISM/HISM + per-instance custom data near; `MassCrowd` for scale; `AnimToTexture` (**experimental**) for animated instances | `BannonCrowd` (substantive), `BannonCrowdInstancer` (stub) | Instanced crowd with heat → material params |
| Lighting | arena light set | Arena lighting rig + IES profiles; Lumen on the PC tier only after confirming phone support | `BannonArenaLightingRig` (substantive) | Author light presets per venue |
| Broadcast grade | `BROADCAST_GRADE` post pass | Post Process Volume + color-grading LUTs (port the palmier shaders as LUTs) | — | Bake LUTs from the web grade |
| Camera / director | `__camShot` blend, `BANNON_BROADCAST` | Lyra camera modes or `GameplayCameras` | `BannonCameraDirector`, `BannonShotCaller` (substantive; actor moved by hand) | Re-host the shots as camera modes |
| Entrances / tron | `BANNON_WALKOUT`, `BANNON_TRONVIDEO` | Media Framework (MediaPlayer → MediaTexture on the tron), Niagara pyro, Level Sequences per segment | `BannonEntranceSystem` (substantive) | Five segments → sequences; tron → MediaTexture |
| FX: blood, sweat, dust | particle InstancedMesh, decals | Niagara + decals; sweat as material params | `BannonSweat*`, `BannonVolumetricRingDust` (shells) | Niagara systems driven by native exertion |
| Fighter bodies | `BBODY` procedural + GLB imports | `MetaHumanCharacter` (in-engine, ships in 5.8.2) for hero characters; `MLDeformer` for flesh/muscle deformation | `BannonModelImporter` (partial), `BannonMeshCompositor` (stub) | Hero pipeline: MetaHuman → retarget → ML Deformer |
| CAW (create-a-wrestler) | `BANNON_DNA` JSON recipe, morph sliders | **`Mutable` (Customizable Objects)** — runtime-generated characters from parameters; the DNA recipe maps onto Mutable parameters | `BannonCreationManager` (substantive), `BannonCreationPartAsset` | Map DNA keys → Mutable parameters |
| Hair / cloth / attire | `BANNON_APPEARANCE` | `HairStrands` (groom) on the PC tier, cards on phone; `ChaosCloth` | `BannonClothTearing*` (shells) | Groom/cloth per hero |
| Locomotion | clip layers + foot IK | **Motion Matching (`PoseSearch`) + `Chooser`** — Epic's Game Animation Sample is the reference | `BannonALSMovementComponent` (substantive) | Pose databases from our clips |
| Strikes / grapples | moves → clips, grip IK, PD coupling | `MotionWarping` (alignment), ContextualAnimation (**experimental**) for paired scenes, `IKRig`/retargeter, `ControlRig` | `BannonGrappleSceneComponent` (fixed today), `BannonGrappleComponent`, `BannonCombatAnimator` | Author one paired scene; play it `IN-EDITOR` |
| Active ragdoll (KEEP) | poise motors, flail clamp, LIFTPHYS | `PhysicsControl` driven by the native poise law | `BannonRagdollComponent` (substantive) | Bridge poise → PhysicsControl profiles |
| AI / referee / match flow | JS AI, BANNON_PHASE | `StateTree` (ships) over native decision laws | `BannonReferee` (fixed), `BannonCpuLogic` | Match-phase StateTree |
| UI / HUD | DOM + canvas HUD | `CommonUI` (Lyra front end) | 2K26 UI docs only | Menus as CommonUI activatables |
| Audio | WebAudio | MetaSounds (`Runtime/Metasound`) | stubs | Crowd/impact MetaSounds |

Plugin availability above was checked against the UE 5.8.2 tree (895 plugins), not recalled from memory.

---

## 6. The KEEP list — what stays, untouched, as the source of truth

These are the owner's favourite parts and the game's identity. They live in `native/include/` (mirrored in the web build) and Unreal calls them:
- **Euphoria-style active ragdoll** — poise-driven motors (stiff at high poise, limp when it breaks), the post-constraint velocity clamp that killed the antigravity flail, the on-hit damping spike.
- **The sine-wave struggle lift (the teeter)** — amplitude ×2.5–3.2, lateral sway, low-stamina violence boost ×1.6–1.9, camera shake past |sine| > 0.7, genuine collapse under the strength/mass floor. **Do not damp it** (owner, verbatim: "it was beautiful").
- **Struggle lifts and botched lifts from physics — `BANNON_LIFTPHYS`** (fatigue + Hill-type hoist + PD balance, native mirror, parity-tested, `cd0a3bc`), with its open exertion PRs #160–#163.
- **Two-body PD grapple load coupling**, grip IK (contact ≤ 0.15 m), procedural pin (no pin button), the reach band, weight-strike tuning.
- **Immutable laws:** `MAX_HP = 10000`, `DMG_SCALE = 8.0`, `MAX_BODY_VEL = 3.8 m/s`, poise-driven crumple.
- **No timing-minigame lock-ups** (owner veto); **submissions keep the 2K mini-game** with physics layered underneath (owner spec).

---

## 7. The path to WWE 2K26 / Ultra Violence Pro Wrestling / Neckbreaker

| Reference | What it actually teaches | Bannon system | Measurable target |
|---|---|---|---|
| **WWE 2K26** | Content breadth and presentation: moveset library depth, positions/zoning, CAW, broadcast camera and entrances, the two-meter HUD | Moveset data, CAW (Mutable), camera modes, entrances, CommonUI | Side-by-side captures vs 2K26 per screen (Muse's sbs method); every move slot filled from data |
| **Neckbreaker: Visceral Pro Wrestling** | Active ragdoll — "no two moves alike"; outcomes decided by physics, not canned paths | The KEEP list on `PhysicsControl` | Same move, different landings across N runs (variance measured); contact ≤ 0.15 m; zero teleports in the authority audit |
| **Ultra Violence Pro Wrestling** | Per Muse's research (PRs #167 and #180) — read those before acting; don't re-derive | Weapons/breakables, hardcore stipulations, damage | Targets to be set from #167/#180 |
| **EA UFC / Fight Night** | Weight transfer and strike drive | `strikeMass`, reach band, Motion Matching | Strike impulse scales with measured mass; no root warp |
| **Fire Pro / KOC2 / AKI** | Move-logic priority, crowd heat, grappling depth (KOC2 specs already merged) | Move data + crowd coupling | Specs in `docs/koc2/` implemented and tested |

The honest order: **compile (Phase 0) → Lyra base → one finished match loop `IN-EDITOR` → presentation systems one at a time → physics fidelity → phone.** Breadth after depth.

---

## 8. Muse research backlog — keep finding the top industry way, per system

Every source enters this backlog only as FETCH-VERIFIED with a licence verdict (EVIDENCE-LABEL LAW).
1. **Motion Matching for a fighting game** — Epic's Game Animation Sample (UE 5.4+) as the working reference; Simon Clavet's GDC 2016 "Motion Matching and The Road to Next-Gen Animation". Question: pose-database layout for stance/strike/grapple transitions.
2. **Active ragdoll on PhysicsControl** — Epic's PhysicsControl docs/samples; NaturalMotion euphoria public material as the design reference. Question: mapping native poise → per-body strength profiles at 60 Hz on a phone.
3. **Paired grapples** — ContextualAnimation is experimental in 5.8: find a shipping-grade alternative or a stability record before depending on it. Question: MotionWarping + our own paired-clip contract vs CAS.
4. **Runtime CAW** — Mutable (Fortnite-scale customization). Question: DNA-recipe → Customizable Object parameter mapping; memory budget on Android.
5. **Crowds** — `MassCrowd` (Epic's City Sample is the reference) vs HISM + AnimToTexture. Question: 10k spectators at phone budgets.
6. **Broadcast presentation** — how 2K stitches its five entrance segments; camera-mode stacks for TV-style shots.
7. **Mobile feature matrix for 5.8** — exactly which of the above run on the Android renderer. Nothing gets planned for the phone tier until this is FETCH-VERIFIED.

---

## 9. Appendix — getting the real UE 5.8.2 headers (48 MB, no full engine)

```bash
git clone --depth 1 --filter=blob:none --sparse --no-checkout https://github.com/mhvnsnt/unrealengine ~/unrealengine
git -C ~/unrealengine sparse-checkout set --no-cone /Engine/Build/Build.version \
  /Engine/Source/Runtime/Engine/Classes/GameFramework/ /Engine/Source/Runtime/Engine/Classes/Components/ \
  /Engine/Source/Runtime/Engine/Classes/Camera/ /Engine/Source/Runtime/Engine/Classes/PhysicsEngine/ \
  /Engine/Source/Runtime/Engine/Classes/Engine/EngineTypes.h \
  /Engine/Source/Runtime/Core/Public/GenericPlatform/GenericPlatformMisc.h \
  /Engine/Plugins/Experimental/Animation/ContextualAnimation/Source/ContextualAnimation/Public/ \
  /Engine/Plugins/Animation/MotionWarping/Source/MotionWarping/Public/
git -C ~/unrealengine checkout release
UE_ROOT=~/unrealengine bash scripts/verify_ue_api.sh && UE_ROOT=~/unrealengine node scripts/verify_ue_includes.cjs
```
Need a header that isn't checked out? `git -C ~/unrealengine show HEAD:<path>` fetches one file on demand; `git -C ~/unrealengine ls-tree -r --name-only HEAD | grep <Name>` finds it first. **Never commit from this sparse clone** (NO-SPARSE-COMMIT LAW) — it is read-only reference.

**Commits from this pass:** `67db387` (shipping gate + reconcile + build guard) · `b4148b1` (integration gate + referee/dumpster/camera authority) · `d45aac2` (UE includes + ContextualAnimation fix).

## 10. The 2K26 skeleton is the universal rig — state as of 2026-11-22 (Claude)
- ONE TEMPLATE across all 2K bodies (measured on 171 GLBs). That is how 2K plays every clip on every wrestler:
  the clips write local joint rotations onto the same joints, proportions live in the mesh.
- All 158 converter-inverted skeletons are repaired on main (`tools/model_diag/fix_2k_euler.cjs`). Build on them.
- 2K26 clips: AnimIT decode, convert with q -> (w, x, -y, -z), t -> rest + (x, -y, -z)/100 (FK-measured, 13 clips).
- NEXT, in order: (1) native 2K clip player on J_ bones, final pose pass with blend in/out, root motion from J_Root,
  paired alignment from J_Opponent; (2) decode locomotion/idle 2K26 clips (no idle/walk/run in the 97 landed);
  (3) fit the 2K template to non-2K meshes (bone offsets to the mesh landmarks, same joint frames) so every body
  plays every 2K clip; (4) retarget our Mixamo captures onto the 2K template once, offline.
- Owner naming law: files named after commercial games (WWE 2K26 / 2K19 / UVPW / Neckbreaker / MDickie ...) are the
  closest-to-the-real-game data we have — wire them the way that game wires them, then stack BANNON on top.
