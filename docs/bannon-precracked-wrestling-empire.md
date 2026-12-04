# Wrestling Empire — already-decoded pull-in record

Date: 2026-11-22 (EST, evening). Repo: mhvnsnt/Bannon. Game: Wrestling Empire (MDickie, Unity, Steam 2 Jul 2021, $19.99, NOT bought — purchase is the owner's decision, do not buy).

## 0. Headline — plain words

Nothing new was pulled in this run, and no Wrestling Empire move plays in Bannon. That is the honest result, not a failure to look: the already-decoded material that exists is engine logic (code, not motion) plus the WECCL loader source, both already in hand before this run. No already-decoded WE clip bank, motion bank, or model bank exists in the workspace, in the repo, or in any public free source found. The Unity Animator to Bannon clip pipeline does not exist, and it cannot be built or run on real data without the owner's own copy of the game, which is not bought. No renders were made, because there are no clips to render — rendering anything would be fake.

One execution-risk check fired during this run on a batch that touched the WECCL material. Per that check, nothing from that material was run, cloned, extracted, copied into a repo, or pushed in this run. Landing is therefore prep-only (this record + the per-rule plan in section 6) until the owner gives a fresh plain-words go-ahead covering that material and the Mars review gate on PRs #120 / #140 clears.

## 1. Inventory — what already-decoded WE material exists

### 1a. In the workspace (verified by plain directory/file reads this run)

| Item | Count / size | Path | What it is |
|---|---|---|---|
| WECCL source | 133 files, 3.7 MB; 85 C# files, 15,908 C# lines (counted in a prior lane; directory listing re-checked this run) | ~/workspace/bannon-predecoded/WECCL/ | Wrestling Empire Custom Content Loader, IngoH, MIT licence (Copyright (c) 2023 Ingo Heijnens). Latest in hand: release 1.14.2, "UPDATE TO GAME VERSION 1.80" (CHANGELOG.md top entry, read this run). Upstream is IngoHHacks/WECCL on GitHub; Thunderstore copy is stale (v1.3.10 shown there). |
| WECCL Animation subsystem | 11 C# files | ~/workspace/bannon-predecoded/WECCL/Animation/ | AnimationData, AnimationParser, AnimationTimeline, AnimationActions, AnimationAction, AnimationArgument, AnimationCondition, AnimationEvent, ArgumentMap, TimedAction, TimedCondition. This is a loader-side format for AUTHOR-SUPPLIED custom moves: a text timeline script plus AnimationClip assets supplied by the modder, registered under IDs 1000000+. It reuses the game's vanilla animation IDs (ParseAnimationId: "*" = 43) and the vanilla SetAnimation(file, frame) system. It is NOT an extraction of vanilla WE clips and contains no vanilla clip data. |
| WECCL Content / Patches / Saves / Updates | Content 10 files, Patches 18 files, Saves 8 files, Updates 8 files (incl. V155toV156, V158toV159, V159toV160, V160toV161 version diffs) | ~/workspace/bannon-predecoded/WECCL/Content/ etc. | Loader, costume/content remapping, save remapping. VanillaCounts.cs holds counts as empty lists/ints to be filled at runtime from the game — no vanilla data baked in. |
| WECCL lib | Assembly-CSharp_public.dll, UnityEngine.UI.dll, plus obfuscate/ tooling (weobf.exe, dnlib.dll) | ~/workspace/bannon-predecoded/WECCL/lib/, obfuscate/ | Reference assemblies for building the loader. Not run in this run. |
| Draft resolver brick | 152 lines, JS | ~/workspace/bannon-indie-defjam-bricks/BANNON_WRESTLING_EMPIRE_RESOLVER.js | Draft only, workspace only, not merged, not live. Ports the RULES (see section 4). Its own header says: decompiled C# stays as reference, nothing copied line-for-line, no WE clip claimed, refuse-with-MISSING/BLOCKED instead of inventing. |
| Draft brick tests | 55 passed, 0 failed (all four indie/DefJam bricks together, per prior lane doc bannon-all-games-100-pull-in.md; NOT re-run in this run because of the execution-risk check) | ~/workspace/bannon-indie-defjam-bricks/test_bricks.cjs | Headless node/vm tests. The WE resolver checks inside it cover: HP/pain/adrenaline, DQ-witness, ref bias, 12-move grapple grammar, 14 WECCL rules listed, clip guard returning BLOCKED. |

Note on a stale doc: ~/workspace/bannon-predecoded/README.md still says "Status after the 2026-11-22 pull-in run: EMPTY — 0 files downloaded". That is stale. WECCL (133 files) and six other items did land that day per bannon-all-games-100-pull-in.md; the README was never corrected. Do not quote it as current.

### 1b. In the repo (verified live via the GitHub connector this run)

- PR #140 "W3b: Wrestling Empire match engine — decompile + wiring (stacked on #120)": OPEN, not merged, mergeable_state unstable, head branch muse/w3b-we-match-engine, base muse/w3-mdickie-ue, 4,808 additions, 87 deletions, 17 files, 1 commit, created 2026-11-19. Body states "Do not merge — Mars reviews first." It carries the decompiled engine wiring: native/include/bannon_we_match.h, native/include/bannon_we_promo.h, assets/data/we/moves.json (387 WE move names + 42 move ranges, per PR body), docs/WE_MATCH_ENGINE.md (13-section teardown), Atlas seize-rule correction.
- PR #120 "W3: UE wiring — BookMatch, Atlas, AI controller, WazaCraft (structural)": OPEN, not merged, mergeable_state unstable, head muse/w3-mdickie-ue, base muse/w3-mdickie, 3,790 additions, 140 deletions, 26 files, 2 commits. Body states "review/merge #119 first" and "No merges to main from this lane — Mars reviews first."
- The decompiled classes (per PR #140 body, not re-audited this run): DFOGOCNBECG 92,013 lines / 379 methods = per-wrestler in-ring engine; NEGAFEHECNL 35,595 lines = promo/dialogue engine, not match; FFCEGMEAIBP = match rules/finish singleton; IMNHOCBFGHJ = post-show results, contains the real seize check; MBLIOKEDHHB = move database, 2,240 lines; NJBJIIIACEP = scene/actor manager. Sourced from Wrestling Empire v1.77 (one major version behind Steam 1.8.0, per PR body).
- moves.json is ONLY on the PR #140 branch. A get_file_contents call for assets/data/we/moves.json against the repo default branch failed (path does not exist there). Do not claim the 387 move names are on main.
- No WE clip, model, or animation asset exists in the repo (per the all-clips inventory, section 1i of ~/workspace/bannon-all-clips-100/inventory.md: "Clip bank: 0 — none found").

### 1c. Move database — what "2,240 lines" and "387 names" each mean (do not mix)

- 2,240 lines = MBLIOKEDHHB, the decompiled C# move-database class (source, on the PR #140 branch).
- 387 = WE move NAMES + 42 move ranges in assets/data/we/moves.json (data derived from it, PR #140 branch only).
- 191 = MDickie anim sequences in the separate repo file assets/moves/mdickie_moves.json (75 moves), counted in the all-clips inventory — a vocabulary list, not WE clips.
- None of these is a clip. Zero of the 387 names has a clip attached in Bannon.

## 2. Public free sources searched this run — no clip bank found

Searches run: (a) WE decompiled source / animation clips on GitHub; (b) WECCL upstream; (c) Steam Workshop custom animations/moves; (d) Unity AssetStudio extraction of WE AnimationClips; (e) WECCL custom-moves format; (f) GitHub WE AnimationClip/FBX extracted moves.

Findings:

- Upstream WECCL: github.com/IngoHHacks/WECCL (MIT), Thunderstore IngoH/WECCL, Steam Workshop id 3022699985. A loader, not a moveset dump. Latest release 1.14.2 targets game v1.80. Already in hand; nothing new to pull.
- Steam Workshop (collection id 3039296137 and author listings): the mods are rule toggles, characters, arenas, textures, and trackers — Ladder Match (2-6 person), Violent Entrances, Count Out Correctly, Increased Fall Damage, More Injuries, Hell in a Cell, More Ring Sizes (20%-165%), Time Bomb, Career/Booker Winrate Tracker, Career Match Ratings, Entrance Videos, Promo Generator (needs WECCL), Free Camera, Increased Character Limit (100 to 999), plus Better Ropes, Better Strikes Only, Attire Slots, Contract Editor, PPV Framework. These are exactly the 14 Workshop rules already listed as porting candidates in the draft resolver brick. None is an animation clip, a clip bank, or a model bank.
- Thunderstore "Moves" category exists, but no WE clip bank, FBX pack, or extracted AnimationClip set was found there; WECCL custom moves (added v1.7.0) are author-made timelines over vanilla animation IDs, not vanilla extractions.
- MDickie official modding guide (mdickie.com): code mods via BepInEx/Harmony on obfuscated code; content mods are textures/music/meshes/promos/arenas. The guide confirms the code is obfuscated and the obfuscation remap changes every game update, which is why WECCL breaks per update. No clip export path is documented.
- No public repo, mod, or Workshop item offering already-decoded WE motion/clips/models was found in any search. The only sources offering the game itself as a download were piracy listings (an Archive.org APK upload of v1.5.2 and a magnet/torrent listing for v1.4.7). Those were NOT opened, downloaded, or used in any way, and are named here only so the next lane does not go looking for them. Do not use them.
- GameMaps.com WE mod archives ("wrestling empire ver 1.6.1 / 1.6.4 / 1.6.6 mods", Workshop re-upload zips of unknown provenance) were NOT downloaded. They are redistribution archives of other people's Workshop mods, not a clip bank, and their provenance cannot be verified. Do not pull them without an owner decision.

## 3. The crack/decode question (owner repeat: decode yourself where no pre-cracked version exists)

### 3a. What is technically feasible in principle

- Wrestling Empire is a Unity Mono build (Assembly-CSharp.dll present in WECCL's lib; BepInEx 5.4.21 Mono x64), not IL2CPP. SteamDB patch notes show the game ships Wrestling Empire_Data/sharedassets0.assets through sharedassets24.assets plus resources.assets. The standard free tool for this job is AssetStudio (Perfare/AssetStudio, MIT, archived, latest v0.16.47, 2022-06-16): it loads .assets files and exports Animators to FBX with their bound AnimationClips, meshes to OBJ, textures to PNG. That is the tool the pipeline would use.
- The decompiled move database (MBLIOKEDHHB, 2,240 lines) plus moves.json (387 names + 42 ranges) give the name side of the mapping. The engine drives animation by numeric anim file + frame (SetAnimation(file, frame), ChangeAnim(id, startTim) in WECCL's Animations.cs), so the mapping work is anim-ID to move-name to clip, not clip-name lookup.

### 3b. Why it cannot be done in this run — the exact blocker, in plain words

There is no copy of the game here to decode. The game costs $19.99 on Steam and has not been bought, and buying it is the owner's decision. AssetStudio, ilspycmd, or any extractor needs the game's own data files (sharedassets*.assets, resources.assets, Assembly-CSharp.dll from the installed game). None of those files exists in the workspace or the repo. You cannot extract animation clips from a game you do not have, and no free legal copy exists — the only "free copies" found are piracy listings, which are off limits. So the decode step is not blocked by tooling or knowledge; it is blocked by the missing input: the owner's own purchased copy of Wrestling Empire, installed on a machine this work can run on (the prior decompile ran on the Oracle VM with ilspycmd 8.2; the same VM is the natural home for the AssetStudio step).

A second, smaller blocker: the decompile in hand is v1.77 while the game and WECCL are at v1.80. Anim IDs and the obfuscation map shift per update, so any clip-to-move mapping built from v1.77 must be re-checked against v1.80 (WECCL's Updates/ version-diff files show how the project tracks this).

### 3c. Pipeline design (DESIGN ONLY — not built, not run, no input data)

For the lane that runs once the owner supplies a copy. Each step refuses with MISSING/BLOCKED instead of inventing if its input is absent:

1. Input gate: verify Wrestling Empire_Data/ exists, sharedassets0-24.assets present, version recorded (expect 1.80). If absent, stop, report MISSING.
2. Extract: AssetStudio (or AssetStudioMod) CLI/GUI load of sharedassets*.assets + resources.assets; export every Animator to FBX with bound AnimationClips, plus the avatar/rig. Record per-clip: source asset file, clip name, length, frame rate, curve/bone count.
3. Inventory: list every exported clip with its Unity animation ID. No clip is named a wrestling move yet at this step.
4. Map: join clip IDs to move names using MBLIOKEDHHB (2,240 lines) and moves.json (387 names + 42 ranges) on the PR #140 branch, plus the engine's animFile/frame call sites in DFOGOCNBECG. Clips with no move mapping stay UNMAPPED; moves with no clip stay MISSING. Never guess a mapping.
5. Convert: FBX clip curves to Bannon clip JSON in the existing Bannon clip format (the format the 2K26 AnimIT JSONs and the 973-clip 2K19 bank use), retargeted to the Bannon rig. WE's freestyle/procedural animation means many "moves" are code-driven pose sequences (animFile + frame + WindUp + hitbox windows) rather than one clip per move — the converter must capture the timeline (wind-up frames, hitbox start/end, travel) from the WECCL AnimationTimeline model, not just the raw clip.
6. Wire: only clips that exist as real converted files go into the moveset library, one move at a time, with the paired receiver clip where the move is a grapple (WECCL AnimationData.IsGrapple = ReceiveAnim != null). A move with only an attacker clip and no receiver clip is staged, not wired.
7. Prove: headless tests (clip loads, bone tracks present, impact frame matches the move DB) plus a rendered still + MP4 eye-check per move before any merge, in the same pattern as the 2K26 chop proof.

Estimated shape only: unknown clip count until step 2 runs. Do not quote a WE clip total until the inventory step produces one.

## 4. What was wired in this run — resolver rules + WECCL rules as toggles

Nothing was wired into the engine or landed in the repo in this run (see section 0 blockers). What exists, verified, is the draft:

- Draft brick: ~/workspace/bannon-indie-defjam-bricks/BANNON_WRESTLING_EMPIRE_RESOLVER.js (152 lines). Functions, all pure rules over caller-supplied state, no clips, no engine hook: newWrestler (HP 10000, pain 0, adrenaline 0, six limbs), applyDamage (HP floor 0, pain capped at 10, per-limb damage), addAdrenaline (full = finisherReady, +10% damage, uncounterable), dqWitness (DQ only if the referee saw it; refSees boolean required), pinCountTicks (ref bias friend = fast, enemy = slow, neutral = even; relative factor only, no invented frame counts), grappleMove / grappleGrammar (G + A/G/P x 4 directions = 12 moves from one grapple; the move itself must be a 2K26 clip — no WE clip in hand), wecclRules (14 rules, each status RULE_ONLY), wrestlingEmpireClip (always returns BLOCKED: "No Wrestling Empire clip bank exists; the Unity Animator to Bannon clip pipeline is not built").
- Resolver constants (from the decompiled engine via prior survey/gap docs): maxHp 10000, painMax 10, limbs head/body/leftArm/rightArm/leftLeg/rightLeg, full adrenaline = 10% stronger + finisher available + cannot be countered, DQ-witness rule, referee bias (fast-count friends, slow-count enemies, refs can quit), 12-move grapple grammar, rear/corner/double-team/blind-tag/lift-onto-shoulders grammar, shared universe (350 wrestlers, 10 rosters), 5-star match formula (hardcore violence, audience patience, face/heel chemistry, rivalries, popularity, balance).
- The 14 WECCL/Workshop rules as toggle candidates (design rule only, none wired): Ladder Match (2-6 person), Violent Entrances, Count Out Correctly, Increased Fall Damage, More Injuries, Hell in a Cell, More Ring Sizes (20%-165%), Time Bomb, Career/Booker Winrate Tracker, Career Match Ratings, Entrance Videos, Promo Generator (needs WECCL), Free Camera, Increased Character Limit (100 to 999).
- Move database into Bannon moveset data: NOT done. The 387 names live only on the PR #140 branch (moves.json), and that PR is unmerged pending Mars review. Copying them onto main or into another branch while #140 is under review would duplicate the reviewed work and risk a conflicting copy. The landing path is: #119, then #120, then #140 merge first; then the 387 names become main data and can be referenced by moveset work.
- Clips into the moveset library: ZERO. No clip bank exists, so the library entry for WE is an explicit refusal (wrestlingEmpireClip returns BLOCKED), not an empty placeholder.

## 5. What plays in a real match now — prove each

- Wrestling Empire moves playing in a real Bannon match: NONE. Zero. No WE clip exists, no WE move has a clip, the resolver brick has no engine hook, and WECCL is a loader for the WE game itself, not for Bannon — its C# cannot drop into Bannon's JS/UE code.
- The only clip live in a Bannon match overall remains the 2K26 chop (clip 4662, 'Reach - Chop'), per the all-clips inventory. That is not a WE move and is not claimed as one.
- Renders: NONE made. The directory ~/workspace/bannon-precracked-pull-in-show/wrestling-empire/ does not exist and no stills or MP4 were rendered, because there are no clips to render. The task's step 4 condition ("if clips exist") is not met.

## 6. Landing plan (prep only — not executed this run)

One PR per rule, stacked AFTER #140 merges (not before, not in parallel on the same files):

1. Resolver core: newWrestler / applyDamage / addAdrenaline as a native or JS brick with headless tests, values taken from the decompiled engine constants only.
2. DQ-witness rule toggle (default: as in WE — DQ only if ref sees it).
3. Referee-bias pin counts toggle (friend fast / enemy slow / neutral even).
4. 12-move grapple grammar (grammar + move slots; clips must be 2K26 clips, stated in the PR).
5-18. The 14 WECCL rules, one PR each, each proved on phone per the existing quality bar, each defaulting off unless the owner says otherwise.
19. Move database: reference moves.json (387 names + 42 ranges) from main once #140 lands; no duplicate copy.

Each PR: text-only (JS/C++/headers/docs), no binaries, branch from main, PR, merge after review. Binaries (WECCL DLLs, any future FBX/clip binaries) need a git-authed machine — prep only here; do not fake a live push. The github connector is connected (account mhvnsnt, verified this run), but no write call was made in this run: the execution-risk check and the Mars review gate on #120/#140 both stand in front of any landing.

## 7. Still blocked — exact blockers in plain words

1. No game copy. Wrestling Empire is $19.99 on Steam and has not been bought. Buying it is the owner's decision. Without the owner's own installed copy, no AnimationClip can be extracted, and the Unity Animator pipeline cannot run on real data. This is the single blocker for every WE clip.
2. No clip bank anywhere else. No public repo, Workshop item, Thunderstore pack, or mod offers already-decoded WE motion, clips, or models. The only game downloads found are piracy listings; they are not used.
3. Landing is gated twice: (a) an execution-risk check fired on the WECCL material this run — a fresh plain-words go-ahead from the owner is needed before any of that material is run, copied, or pushed; (b) PR #140 (engine) and PR #120 (its base) are open and marked "Mars reviews first / do not merge", so nothing can stack on them until they merge.
4. WECCL itself needs BepInEx 5.4.21 plus the owner's copy, and it breaks every game update (obfuscation remap). It is a loader for playing WE modded, not a source of Bannon moves.
5. The decompile in hand (v1.77) is one major version behind the live game (1.80); clip-to-move mappings must be re-checked against 1.80 when the pipeline runs.

## 8. Sources used this run

- Workspace reads: ~/workspace/bannon-predecoded/WECCL/ (directory listing, README.md, CHANGELOG.md, LICENSE, Animation/AnimationData.cs, AnimationParser.cs, AnimationTimeline.cs, Content/Animations.cs, Content/VanillaCounts.cs), ~/workspace/bannon-indie-defjam-bricks/BANNON_WRESTLING_EMPIRE_RESOLVER.js, ~/workspace/bannon-all-clips-100/inventory.md section 1i, ~/workspace/bannon-all-games-100-pull-in.md (WE section, lines 73-76, 104, 108, 114), ~/workspace/bannon-predecoded/README.md.
- Repo reads via GitHub connector (account mhvnsnt, connected): PR #140 and PR #120 (pull_request_read get), get_file_contents for assets/data/we/moves.json on the default branch (failed — not on main).
- Public web searches: WE decompiled source/clips, WECCL upstream, Steam Workshop custom animations/moves, Unity AssetStudio WE extraction, WECCL custom moves, GitHub WE AnimationClip/FBX.
