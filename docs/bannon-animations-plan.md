# Bannon — animations plan: chop-only to all moves, all games, merged into the playable build

- Repo: `mhvnsnt/Bannon` (private), main tip `eb352e4` (PR #357 merged 2026-11-22 16:45 UTC)
- Date: 2026-11-22
- Method: GitHub read tools only (`get_file_contents`, `search_code`, `list_commits`, `list_pull_requests`, `pull_request_read` get). No local clone, no `phone_play` run, no code changes.
- Companions: `bannon-617k-tris-plan.md`, `bannon-tris-file-table.md`, `bannon-crowd-plan.md`, `bannon-ring-kit-plan.md`, `bannon-fans-implementation-plan.md`
- Labels: **measured** (a repo file / PR / census), **stated** (prose in a handoff doc, no file behind it), **unknown** (searched, not found — do not invent).

## 0. Headline — the chop-only state is confirmed

**Measured, in `docs/HANDOFF_CURRENT_WORK.md` (BANNON_K26 section, wave 3):**

> `BANNON_K26.play(fighter, clipHash, {loop, speed, start})` on any rig2k body. Frame conversion measured by FK: `q -> (x,-y,-z,w)`, `t -> rest + (x,-y,-z)/100`. J_Opponent/J_Dock/J_anim_origin/J_Cam* skipped. J_Root stays on the mat; J_Root horizontal travel stays with the fighter.
>
> AUTO (`window.K26_AUTO`): calm/locomotion = the 2K26 stance (frame 0 of 'Reach - Chop', measured fighting stance); **attack = the 2K26 chop. Physics states and grapples stay with the engine.** MEASURED in a live Toxin vs Locomotive match: both J_Root on the mat, hips 0.89/1.01, heads 1.50/1.67, feet 0.07–0.22 m, 0 page errors, damage lands.

So in a live match today: **one 2K26 clip actually plays as an attack — the chop, motion 4662 'Reach - Chop', 1 landed clip, 138 frames, 73 tracks** (`docs/2K26-CLIPS-ANIMIT.md`). The stance is frame 0 of that same chop. Everything else a fighter does in a match is still the procedural engine / physics states — not a 2K26 clip.

**OWED, same section (verbatim paraphrase, measured):**
(a) more decoded 2K26 clips — idle/walk/run loops and a strike/slam library (**only 97 landed; one standalone standing strike**);
(b) PAIRED moves — attacker + receiver clips aligned per frame by the attacker's J_Opponent track (2K's grapple contract, in the data);
(c) engine attack timing driven by the clip (impact frame), "the move ends when the clip/physics says it ends".

Owner direction for Muse (2026-11-22, in the same doc): the engine should work "more like the WWE 2K26 engine but with all our engine stuff built in … top industry standard … Unreal Engine … euphoria type stuff … real endorphin type falls and ragdolls … all really working and wired in on top of the WWE 2K26 stuff". In the web build that means: 2K26 animation as the base layer, Bannon active ragdoll (euphoria-style: physics follows the animation with per-joint motor strength, blends to full ragdoll on impact and back via get-up clips) on top, Rapier as the physics world. In UE: PoseSearch/Chooser over the 2K26 clip library, PhysicsControl for active ragdoll, ContextualAnimation for paired moves (J_Opponent maps onto it).

## 1. 2K26 — what is decoded, what is landed, what blocks the rest

### 1a. The landed set — PR #231, merged

**Measured:** PR #231 "Playable 2K26 animation clips: 169 decoded with AnimIT, 97 landed (incl. powerbombs/suplexes/clotheslines)" — **state closed, merged True**, created 2026-11-21.

- **169 clips decoded, 97 landed** in `assets/moves/2k26/clips-animit/` (71.1 MB), 26 motions. 72 decoded-but-unlanded clips live in the lane workdir, re-decodable.
- Decoder: AnimIT (isMrSUL/AnimIT, MIT, commit `0fb2c28`, release 2.1.0), vendored in `tools/2k26-clips-animit/K26Decode/K26/` — 8 decoder `.cs` files verbatim + Bannon's .NET 8 headless harness. It reads a `.clips` bank, decodes the LSB-first bitstream into per-frame joint transforms, self-checks exact bit consumption. Aurora's toolchain does **not** have a full keyframe decoder (only group-90 timing). No already-decoded 2K26 clips exist in public sources (searched before writing anything new).
- Format: one JSON per clip, `<clip_hash>.json`, 60 fps, per-track translation offsets (cm) + absolute local quaternions, 166-joint 2K26 skeleton space. 26-track clips = 22-joint body core + `vector` + `J_Root` + `J_anim_origin` + 1 unnamed prop/IK track. 64-track adds fingers, 73-track adds 9 more.
- Verification (measured, `docs/2K26-CLIPS-ANIMIT.md`): exact bit consumption 124/124, finite samples 124/124, unit quaternions 1.0000, joint names resolve 25/26 (move clips), FK check on motion 24 (Ground Attack Reversal – Head, 111f): 20/21 body bones rigid, root path 225.9 cm, no teleports; FK on Powerbomb 3 (motion 50005, 411f): same benign J_Root→J_Hips pattern, root path 332.2 cm.
- **What is still owed in that doc:** "posing a decoded clip on a real rigged Bannon body side by side with real source-game footage. That needs the retargeting step (2K26 skeleton → Bannon rig) … Until that lands, these clips are *decoded and numerically verified*, not yet *seen moving in Bannon*." That retarget is now BANNON_K26 (PR #353, merged) — but only the chop + stance are wired into AUTO so far.

Landed families (measured, same doc):

| Motion | Move | Clips landed |
|---|---|---|
| 23–27 | Ground reversals | 5 (1 each) |
| 40 | Punch reversal | 6 of 54 |
| 54 | Running Forearm vs Apron | 5 |
| 130 / 132 / 133 | Breakers (supine / corner / rear kneeling) | 4 each |
| 825 | Kick Reversal – Holding Foot | 16 |
| 1294 / 50378 / 50552 / 50199 | Chokeslams | 3 / 2 / 2 / 2 |
| 8407 | Entrance body | 1 (1,361f) |
| 50005 / 50079 / 11753 | Powerbombs | 2 / 10 / 4 |
| 11752 / 4022 / 15409 | Suplexes | 4 / 2 / 2 |
| 11704 / 11706 / 18152 | Clotheslines | 5 / 3 / 10 |
| **4662** | **Reach – Chop** | **1 (138f, 73 tracks) — the live attack** |

### 1b. The full bank — ready to run, not yet decoded

**Measured:** `tools/2k26-clips-animit/selection-all-verified.json` (in repo, PR #355 shipped it):

- **932 verified moves (774 named), 4,829 clip records in 26 MotionArea banks (bakedfile01 + bakedfile03), 4,779 not yet decoded.** Compressed bytes in banks: 93,859,816.
- Instruction in the file and in HCW wave 5: "Run the existing `pull-animit-*.sh` with this selection (AnimIT K26 decoder is vendored), land per-clip JSON in `assets/moves/2k26/clips-animit/`, refresh `clips-manifest.json`. 97 clips already landed are skipped by hash."
- Each move's clips include attacker AND receiver variants; tell them apart by FK (receiver hips lifted / inverted), **never by name**. Then BANNON_K26 plays them on every 2K body, and paired moves align through the attacker clip's J_Opponent track.
- **Blockers for the rest:** none found in the repo as a code blocker — the pipeline exists, the decoder is vendored, the selection is written. The block is **execution on the VM**: the pull scripts must run there (`.NET` harness, `.clips` banks in hand), and the earlier bf03 batch was disk-gated (5.0 GB free needed; VM was at 3.9 GB, then recovered to 20 GB free). Disk space on the VM is the thing to check before starting the full run. Do not start from scratch — build on PR #231.

### 1c. The baked / engine half — PR #352, open

**Measured:** PR #352 "2K26 combat data: 150 baked clips from the 97 landed AnimIT clips" — **state open, merged False**, created 2026-11-22.

- **150 baked STUDIO clips** under `assets/moves/clips/` (`.jgz` only, 9.20 MB total; JSON 59.95 MB): 97 full clips `K26_<MOTION>_<ROLE>_<HASH8>`, 48 grapple segments `K26_…_LIFT|DLV_<HASH8>` (each paired grapple split at the receiver's apex frame, FK max hips height), 5 windowed strikes `K26_…_WIN` (strike is a ~1 s window inside a longer capture; the full clip would play at 3–7× over the attack window).
- Roles in `assets/moves/2k26/k26-clip-roles.json`: per-clip motion_id, role, use, FK hips metrics, pair links, recovered FNV clip names, strike windows/contacts.
- Scope note in the PR (measured): "97 is the landed-so-far count, NOT the total. The real bank is 8,321 mapped, 1,952 convertible from files in hand, 169 decoded, 97 landed. This PR converts the 97 first to prove they play in-browser; the full conversion run is owed by the full-pull lane."
- This is the **DATA half**; "the engine half follows in a second PR". That engine half is not in the repo as an open PR under that name — it is the #130 seam + BANNON_K26 AUTO wiring below.

## 2. The move-execution seam — why decoded clips don't play in a match yet

### 2a. PR #130 — M5 move-execution seam, open

**Measured:** PR #130 "M5: move-execution seam — wired moves play with Bannon physics" — **state open, merged False**, created 2026-11-19.

- Mars's directive: "let's start getting the actual moves from the actual games wired up and then adding our physics on top of them." The clips are choreography (position targets the animation plays toward); the physics decides whether the move completes, how much it costs, and what it does.
- **Stacked on #117** (`muse/w5-northstars-wiring`) — "the resolver this wires into exists only there. Retarget to `main` after #117 merges. No merge until Mars reviews."
- What it does: a wired DataTable move, referenced by MoveID, flows into the combat resolver through `ExecuteWiredMove` and runs four gates before/during the choreography, for **every** move type, not just lifts: (1) Lift — hoists run the native `liftStep` sim (18-key hoist family) with live stamina drain; outcomes Clean / Struggle / Dropped / Collapse / Crash / Stall; (2) Struggle — resistance from victim's poise/stamina/mash; submissions lock on through `submissionStep`; (3) Exertion — row cost + hoist drain + botch cost (body truncated in PR read — do not quote beyond this); (4) — not verified in this investigation, read the PR body before wiring against it.
- **This is the seam a 2K26 clip must cross to become a match move.** BANNON_K26 plays a clip on a body; #130 is what makes that clip a *move* — gated, timed, costed, and resolved by physics. Until #130 (or its successor) merges, new clips can be *played* (K26 probe / viewer) but not *fought with*.

### 2b. PR #148 — J_Hips root motion, open (2K19, not 2K26)

**Measured:** PR #148 "ik/2k: J_Hips root motion decoded — 138 PARTIAL moves to FULL" — **state open, merged False**, created 2026-11-20.

- Decodes J_Hips Part B (root motion) from the **2K19 YANM clips** and applies it to all 138 PARTIAL moves in the 2K move study. Coverage goes from **FULL 3 / PARTIAL 138 / GAP 34 to FULL 141 / GAP 34**.
- Format: 8-byte big-endian records `(i16 dx, i16 dy, i16 dz, u16 dt)`; position = forward cumulative sum; scale + absolute start from J_Hips trailing floats. Validation on 279 clips: big boot 2.6 m at 2.8–4.6 m/s, moonwalk 2.2 m, German suplex min separation 30.9 cm at frame 83 = exactly the FK fall-onset frame.
- **Why it matters for 2K26:** the same root-motion problem exists in 2K26 — J_Root/J_Hips travel is what makes a move *move* across the ring instead of sliding in place. #148 proves the decode method on 2K19; the 2K26 equivalent is the J_Root/J_Hips tracks already in the AnimIT clips (root `t` is world-space root motion on the ground plane) — but no PR in the repo wires 2K26 root motion through the engine yet. Do not conflate #148 (2K19, open) with a 2K26 root-motion landing.

### 2c. PR #147 — side-by-side move viewer, open

**Measured:** PR #147 "Side-by-side move viewer (rigged bodies) + Gore method proof" — **state open, merged False**, created 2026-11-20. Stacks on #142 (K2 branch).

- A standalone review tool: every Bannon move, one by one, on real rigged bodies — the 2K19 source clip on the left, Bannon's current clip on the right — so Mars confirms each move before it ships. Open `tools/move-viewer/index.html`, single file, no build, no server.
- Gore verdict (method proof): 2K19 side PASSES the visual gate (full 270-frame study plays end to end, reads as a spear at every phase). **Bannon side is only a 0.43 s impact fragment (AKI_SPEAR_P1) — no run-up, no drive-through, no sell. That gap is the finding, not a bug.** Gore = Spear confirmed identical (42/A448 var 10, 270f).
- Pairing counts: 175 moves: FULL 3 / PARTIAL 138 / GAP 34 (same study as #148).
- **This is the verification gate for "all animations working":** a move is not done when it decodes, it is done when the Bannon side plays full-length, side by side, and passes Mars's eyes-on check.

### 2d. Other blockers in the seam (measured, HCW wave 3)

- **Truncated skin weights:** old converter kept 4 of up to 16 influences per vertex (body mean 2.3%, jacket mean 7.7%, max 34%) — real stretching at elbows/shoulders/jackets. Only Cody, Punk, AJ and Flair were re-converted (per HCW — count is stated, not re-verified here). Owed: re-conversion wave for 16-influence weights.
- **Undriven twist/helper joints:** 2K rigs carry H_ helper joints (H_Elbow_L_tw01/tw02, H_Bicep, H_Delt, H_Quad_Jig…). 2K's runtime drives them; Bannon leaves them at rest, so a twisted wrist candy-wraps the forearm. Owed: twist-distribution driver (UE TwistCorrective / RBF pose-driver pattern).
- **Two writers per bone / pose ledger:** while a 2K26 clip owned the body J_Root sat on the mat (0.000), hips 0.91–0.96, feet 0.06–0.17 m; the instant the clip ended and the retarget took the bones back the left foot rose to 0.52–0.70 m and hips to 1.18 m — the crushed/folded body. BANNON_K26 is the fix for 2K bodies (clip authority over procedural aim); the same principle is owed for non-2K bodies.

## 3. All games — what exists, what is wired, what is missing

| Game / source | Source files in Bannon / western-heart | Decoded clips / moves | Wired into Bannon match? | What is missing |
|---|---|---|---|---|
| **WWE 2K26** | `assets/moves/2k26/clips-animit/` (97 landed), `tools/2k26-clips-animit/` (AnimIT vendored), `selection-all-verified.json` (932 moves / 4,829 clips), `src/data/clipAnim2k26.ts`, `tools/bricks-2k26/BANNON_CLIPS2K26.html` | 169 decoded, 97 landed, 26 motions; 4,779 clips not yet decoded | **Only the chop (4662) + stance (frame 0 of chop) via BANNON_K26 AUTO, PR #353 merged.** PR #352 bakes 150 clips (data half, open). Engine half owed. | Decode 4,779; idle/walk/run first, then strikes/grapples/slams/reversals; paired moves via J_Opponent; clip-driven impact timing; #130 seam merge; active ragdoll on top |
| **WWE 2K19** | `assets/moves/clips/*.json` — **973 clips banked** (pose-key format `{dur, keys:[{t, pose, bones, morphs}]}`); YANM clips (279, hinge tracks on ycg rig); `assets/reference/other-games/2k19-animation-packs.md` | 973 clips in Bannon format; 279 YANM clips; move study 175 moves: FULL 3 / PARTIAL 138 / GAP 34 | Partial — 973 clips are the Bannon clip bank the engine already samples (`loadClipFor`, `samplePose`/`sampleBones`); YANM→Bannon retarget is the gap | #148 (root motion, 138→FULL) open; #147 viewer open; 2K19 animation packs (285 MB, 34 motion PACs + 445 entrance PACs on `mhvnsnt/wrestling-game` release) are **secured, not staged** — PAC unpacker (`tools/wwe/pac_unpack.py`) is **missing from every mhvnsnt repo**, YANM decode needed; entrance-motion system does not exist yet in Bannon |
| **VPW2 (Virtual Pro Wrestling 2)** | `assets/moves/vpw2/` (98 per-wrestler JSONs, `vpw2_slot_map.json`, `vpw2_roster.json`); source in western-heart `muse/jp-sourcing` (28,302 files extracted, 194 MB, 13,090/13,090 verified; binaries 23,306 files pushed via git+PAT) | **98 wrestlers, 14,118 moves, 10,765 linked to a clip, 3,353 unlinked, 5,291 with verified receiver (P2) clip; 6,291 clips total (4,813 move + 1,478 system), 1,101 used by the 98 movesets, 5,190 unused** | **No — PR #128 open, no merge, Mars reviews first.** Branch `muse/m1-vpw2-movesets`, commit `ff6f34b6`. Data landed as moveset JSON, not as playable Bannon clips in a match. | Merge review (#128); NPY clip → Bannon clip conversion for the 1,101 used clips (and then the 5,190 unused); retarget VPW2 skeleton → Bannon rig; receiver pairing already verified for 5,291 moves — use it |
| **King of Colosseum II (KoC2)** | `assets/moves/ik/koc2/` — README + `manifest.json` only; source in western-heart `muse/koc2` (49,214 files decoded, Spike LZSS cracked; binaries ~2.7 GB, home undecided: git-lfs / release / Oracle VM); `docs/koc2/` specs (grappling, crowd) | **0 decoded. No per-move files. No KoC2 motion data is analyzable.** 16,660 MVS files, 8,205 distinct contents; 271 moveset slots, no move table | No | **Longest pole in the whole table.** Crack the MVS bitstream: (1) disassemble the ELF MotionBase loader (xref 0x1189B8, PS2 MIPS64), or (2) known-plaintext attack — no candidate plaintext identified. Then crack file 01999 interior (2,285-byte wrestler records) to map slots → MVS files → move names. KoC2 movesets are a gap (file 02010 record layout still open RE). Do not schedule KoC2 clips before the MVS decode lands |
| **Tekken (T3 / T7 / DW / MADE)** | `assets/moves/ik/tekken/` — 383 JSONs (230 T3 + 96 T7 + 54 DW + 3 MADE); `tools/tekken/` (`whanim_to_bannon.py`); source in western-heart (T3/T7 packs) | 383 clips, IK + solo positioning per clip; **PARTIAL for all 383** | Partial — IK data exists, registry moves wire Tekken clips to Tekken registry moves (Pantera + Yukihyo movesets); **no clip is mapped to a named Bannon library move** | Tekken clips are single-fighter: attacker IK present, **receiver positioning + reaction absent** (no receiver sell/fall/bounce). FULL needs a two-performer source (AKI P1/P2 pairs, WMXIX once W7 identifies clips, or authored reactions). Root horizontal travel is **not** in the data — converter drops root x/z in v1; it lives in the western-heart source pack root track. 4 name collisions get "(Tekken)" parenthetical |
| **Wrestling Empire (GRE)** | Decompiled C# in repo (`docs/verify-program/lanes/w3b-we-engine/`, `docs/WE_MATCH_ENGINE.md`); `assets/reference/other-games/gre-wrestling-empire/PULL.md` | Engine logic, not clips: `DFOGOCNBECG` 92,013 lines / 379 methods (per-wrestler in-ring engine), `NEGAFEHECNL` 35,595 lines (promo/dialogue, not match), `FFCEGMEAIBP` match rules, `MBLIOKEDHHB` move database 2,240 lines, AI strikes 1000–1017 / kicks 1021–1025 | No (engine logic) — PR #140 open, stacked on #120, Mars reviews first | WE animations are Unity Animator clips — **no Bannon clip bank from WE was found in this investigation**. Wiring WE means: extract Animator clips → Bannon clip JSON (new pipeline, not yet built), or wire WE *rules* (damage 10,000 HP, pain 0–10, reversal hold strength, pin/count-out ticks, DQ witness rule) into Bannon's resolver. Do not claim WE moves play in Bannon |
| **MDickie / Fire Pro** | `docs/MDICKIE_QUEUE.md`, `docs/MDICKIE_BASES.md`, `tools/bbparse/gen_mdickie_moves.cjs`; PR #103 (MDickie world + Fire Pro CPU logic), #106 (2K→Unreal), #107 (northstars) — all in HCW owner-source integration, 2026-11-19 | **Unknown — no decoded clip count found in this investigation.** Docs/specs + CPU logic, not a clip bank | No (logic/specs) | Inventory first: count MDickie/Fire Pro moves with actual animation data vs. logic-only specs, then pick a decode path. Do not schedule until inventoried |
| **WMXIX / other Japanese games** | `docs/full-pull/WIRING-SPEC-XIX.md` (Bannon); source in western-heart (WMXIX clips — parent context: 1,905 clips in western-heart, not re-verified here) | **Unknown in Bannon — reference-only.** YANM clips are hinge tracks on the ycg rig, a different animal from Bannon's clip format | No | Retarget build: YANM → ycg FK → Bannon Mixamo rig → Bannon clip JSON, following the proven YANM→Tekken3 v2 pipeline as template. That build does not exist yet in Bannon |
| **Other / shared** | Western-heart multi-source index: 25 wrestlers × 22 games, 141 appearances (`muse/owner-multisource`); canonization list 481 entries (Hidden 25 + VPW2 + KoC2) | Index only | No | Canonization naming walk with Mars (per HCW); do not wire a game before its moves are named per Mars's rule (original names kept; same name in multiple games gets "(Game)") |

**Naming rule (Mars, 2026-11-19, measured):** pulled moves keep their original names; the same base name in multiple games gets the source game in parentheses. Tekken check found 4 collisions ("Brain Chop (Tekken)", "Front Kick (Tekken)", "Jab (Tekken)", "Rolling Sobat (Tekken)").

## 4. Merge-to-main / playable-build path

### 4a. Standing rules (HANDOFF.md §4, measured)

- **Branch → PR → merge, always. Never push to main directly. Add-only, zero-conflict PRs, no force pushes.** (#309–#311 prove why — see discrepancy note below.)
- **Checkpoint-and-save law:** CHECKPOINT.md first, update after every step; the repo is the save; resume, never restart.
- **No-temp-storage law:** nothing in `/tmp` or any wipeable location, ever. Everything goes straight into the repo or a durable folder.
- **No-gaps / solve-it law:** a gap is never the end — route-switch until done or every reasonable route is exhausted with exact errors recorded.
- **Real-source-only:** every part comes from the actual source code and files, wired up fully. No hand-tooled lookalikes, no fake panels.
- **Correct models only from Brutal Fist Grok v10 / Drive folders.** Never bannon-repair copies.
- **Archive.org first** for any game acquisition/teardown pull.
- **Never kill in-progress work.** Never delete game files or other lanes' work without the standing verification rules.

### 4b. What "playable testable build" means here — three surfaces, do not conflate them

1. **GitHub Pages PWA** (`.github/workflows/pages.yml`, measured): on every push to `main` (or workflow_dispatch), assemble `_site` — copy `BANNON_v150.html` → `_site/index.html`, `manifest.json`, icons, then `node scripts/bundle_apk_assets.cjs BANNON_v150.html _site` (measured 2026-11-21: 1,107 files, ~194 MB, Pages limit 1 GB), write `runtime-version.json` with the exact main commit, verify payload (`test -s _site/assets/vendor/three.min.js`, ≥20 bundled models, `PWA_SYNC_OK <sha>`), upload + deploy Pages. **This is the surface that identifies its commit in `runtime-version.json`.**
2. **Hosted VM build** (`http://132.145.194.139/bannon/BANNON_v150.html`, measured in HCW wave 5): the URL `phone_play.cjs --url` plays, and the owner plays in the browser. This is the build Wave 5 tested (kit 404s → kit loads, 617k tris). It is **not** the Pages deploy — it is a VM-hosted copy, updated by the deploy tree (`tools/hosting/build_deploy_tree.py`).
3. **APK / OTA** (`dist/`, `scripts/bundle_apk_assets.cjs`): the phone app surface. **Measured, HCW: `dist/` has been empty since 2026-10-08; the APK/OTA build can't run** (see CI below).

**Deploy-tree rule (measured, HCW wave 5 — the last two regressions were this):** the deploy tree ships only literally-named files. Any asset loaded BY NAME at runtime (2K26 ring kit `GLB_DIR + name`, decoded 2K26 clips `BANNON_K26: DIR + hash + '.json'`, 2K19 arenas + textures, 2K26 arena profiles, six-sided ring) must be added to **BOTH** `tools/hosting/build_deploy_tree.py` `WHOLE_DIRS` **and** `scripts/bundle_apk_assets.cjs`, or it works locally (harness serves the repo) and 404s on the phone. Wave 5 fixed six dirs (~154 MB). **Every new clip batch, crowd file, and ring asset must go through this check before it is called "in the build".**

### 4c. CI / deploy status — the merge gate is broken, and that changes the plan

**Measured, HCW (2026-11-21 update, in the same doc):**

- **CI is down for billing; nothing has deployed since Oct 14.** GitHub annotation on every failed job: "The job was not started because recent account payments have failed or your spending limit needs to be increased." **No PR since ~Oct 23 was CI-verified; the Pages site is frozen at run #213 (2026-10-14); the APK/OTA build can't run; `dist/` has been empty since 2026-10-08.**
- Owner decided 2026-11-21 to make the repo **public** (free GitHub-hosted runners; also makes OTA/model raw URLs reachable). **Agents can't flip it — the session proxy blocks repo-settings writes; the owner clicks it.**
- Self-hosted runner kit for when it goes private again: `tools/ci/self-hosted-runner/` — one-command install (Oracle Always Free arm64 for gates/Pages; x86_64 needed for the APK — aapt2 is x86_64-only on Linux). Every workflow's `runs-on` now reads `vars.BANNON_RUNNER` (APK: `vars.BANNON_RUNNER_X64`); unset = GitHub-hosted.
- 19 book-manuscript files are tracked on main; owner OK'd them going public.
- **Verified in this investigation:** `pull_request_read` `get_check_runs` for PRs #352 / #130 / #148 all return **403 "Resource not accessible by integration"** — CI status cannot be verified through the GitHub MCP integration. That is consistent with the HCW note, but it is **not** independent proof of the billing failure; treat CI as **unverifiable via this tool, stated-down in the handoff**.

**Consequence for "merged into main and into the playable build":**
- Merging to `main` today does **not** automatically mean the Pages PWA updates — Pages is frozen at Oct 14. A merge is in main (and in the repo), but the public playable surface does not move until CI/deploy is restored (repo made public by the owner, or a self-hosted runner set up).
- The hosted VM build **is** the currently testable surface (Wave 5 used it), and it updates via the deploy tree, not via Pages. That is where "playable testable" must be proven until Pages is unfrozen: `phone_play --url http://132.145.194.139/bannon/BANNON_v150.html`, census + look-check.
- Do not present a merge as "in the playable build" until a `phone_play` census on the hosted URL (or a Pages `runtime-version.json` matching the merge commit) proves it.

### 4d. Open PRs — what is actually open, and what is not

**Measured via `list_pull_requests` (perPage 100, at time of writing): 27 open PRs.** Relevant to animations / fans / tris / ring / crowd / steps:

| PR | Title | State (measured) | Notes |
|---|---|---|---|
| #371 | Commentary desk: Cole / Callahan / Graves | open, created 2026-11-22 18:09 UTC | Created after main tip — newest open PR found |
| #369 | Ring steps: place both from the 2K26 PropsSet data | open, created 2026-11-22 18:00 UTC | **Steps DO exist in 2K26 files:** Prop 32 `0032_silver_stair_low.mcd`, census across all 88 PropsSets; live build (#312) places one set at hand-derived (−1.5, 0, 3.46). See also MEMORY: steps are an ARENA part (`ring.steelSteps`), freely moveable in the creator, default = 2K26 default from the files |
| #364 | John Ford face + hair fix | open | Model, not animation |
| #359 | Creator renders (418) + 2K26-first switcher | open | Creator |
| #358 | 2K26 full model audit — wave 1 (936 charIds) | open | Model audit |
| #356 | 2K26 FitGirl: bakedfile02 + bakedfile50 CAKs | open | More 2K26 source (lane k) |
| #352 | 2K26 combat data: 150 baked clips from 97 landed | open | §1c — data half, engine half owed |
| #345 | Handoff docs: Bannon-side state, workstreams, rules, blockers | open | Docs |
| #342 | Era attires: Nakamura — 2K23 port + KoC2 Era 2004 | open | 2K23 + KoC2 attires (not KoC2 motion) |
| #322 | Other games 100%: splice 10 PPP/M-Hero modules into dist (#300 live) | open | PPP wrote against Rapier 0.21.0, live engine pins 0.14.0; modules kill-switched + never-throw; PPP harness 123/123 standalone |
| #272 / #270 | Moveset creator v9.1 / v9 | open | Creator practice play, combos, AI, move previews |
| #241 | V2 playtest fixes | open | Camera, bloom, grapple watchdog |
| #198 | JOEMASHUPS 2K26 mods — 23 free mods wired in | open | Mods |
| #166 | Universal console: VPW2 Complete default + Plus V3 fix + cheats | open | VPW2 console, not VPW2 moves in a match |
| #148 | ik/2k: J_Hips root motion — 138 PARTIAL → FULL | open | §2b |
| #147 | Side-by-side move viewer + Gore proof | open | §2c, stacks on #142 |
| #144 | S5 physics wire-up | open | Physics, native + UE |
| #140 | W3b Wrestling Empire match engine | open | §3, stacked on #120 |
| #130 | M5 move-execution seam | open | §2a, stacked on #117 |
| #123 | UVPW reverse-engineering wire-up | open | Design doc, 9 native laws + 3 tests |
| #121 | wwe2k19 converted GLBs + unblocked status | open | 2K19 models |
| #120 | W3 UE wiring | open | Structural, UE |
| #118 | W5 PR B: P5–P7/P9 (Create-A-Ring, crowd throws, tables, dives, Create-A-Weapon, overexertion) | open | Contains Create-A-Ring + crowd throws |
| #116 | W1 fixes: 2K19 app ID, move_clip_map 249 → 235 | open | 2K19 linkage |

**Discrepancy — do not repeat the old blocker as fact:**
HANDOFF.md / HCW say Bannon #309 / #310 / #311 are "dirty with conflicts on the web-upgrade branch and cannot merge as-is". **Measured via `pull_request_read` get in this investigation: #309 (Retro AJ Styles), #310 (Hunt-72 Batch C), #311 (Batch B2 celeb stand-ins) are all `state: closed, merged: True`, created 2026-11-22 05:04–05:17 UTC.** Either the conflict note refers to a different branch / a stale overnight check, or the numbers were re-used — the PR API is the authority for PR state, and it says merged. **Before treating #309–#311 as blocked, re-check the web-upgrade branch itself for conflicts; do not block the merge queue on those three numbers.** The same caution applies to the parent's earlier list of "#358–367 open" — the verified open list above is the one returned by `list_pull_requests` at time of writing (27 open); #360–#368 / #370 were not in that return, and their status was not verified here. Do not quote them as open without a fresh check.

**"Mars reviews first" — measured on:** #128 (VPW2 movesets), #130 (stacked on #117), #140 (stacked on #120), #147 (stacks on #142), #148 (no merge note in body read — verify before merging), #78 stay-or-revert (owner call, merged 2026-11-19 despite do-not-merge exclusion — see HANDOFF.md §6). **No animation PR in the list above is mergeable on code alone; each needs Mars's review.** That is a gate, not a formality — plan around it.

### 4e. Fans / tris / ring / crowd / steps — merge status

**Measured:** the fans/tris/ring/crowd work done in this session is **diagnostic plans only, in `~/workspace/`** — `bannon-617k-tris-plan.md`, `bannon-tris-file-table.md`, `bannon-crowd-plan.md`, `bannon-ring-kit-plan.md`, `bannon-fans-implementation-plan.md` (saved 2026-11-22 18:10). **No PR exists for any of them yet.** "Get all of that wired up and merged" therefore means, in order:

1. Turn each plan into a branch → PR (starting with the gate: fresh `phone_play` census — **blocked in this environment**: needs a local checkout + Playwright + hosted build; must run on the VM or the owner drops in a `report.json`).
2. Ring: per-mesh dump of the reference set on the VM, then rope 4,064 → 400/span, barricade 48,448 → 8,000, turnbuckles/posts headroom. Target ring ≤40k, placed ring 120,080 → ~25k on index numbers.
3. Crowd/fans: verify FIX 3 via census; if absent land it; if present drop desktop medium → low; then far-fan impostors; re-place far crowd out to the barricade line (6.2 m sides / 8.5–8.6 m front/back); resolve −Z vs −X stage axis. **Correction from the fans plan:** real 2K26 crowd geometry cannot be executed literally today — 2K26 CAKs need 8–25 GB each to extract, VM disk-blocked; 2K19 PACs have only `crowdseats` textures, no crowd people. Track 1A (procedural fans built to 2K proportions on real 2K19 bowl profiles) is the implementable now-track; Track 1B (real 2K26 crowd GLBs) waits on extraction.
4. Steps: PR #369 (open, 2026-11-22) already places both steps from the 2K26 PropsSet data (Prop 32). Plus the creator rule (MEMORY, owner decision 2026-11-22): steps are an ARENA part (`ring.steelSteps`), freely moveable/placeable anywhere in the creator, default = 2K26 default from the files. Do not merge a steps PR that hard-codes the old (−1.5, 0, 3.46) hand-derived position as the only position.
5. Each PR: CHECKPOINT.md updated, add-only, zero-conflict, no force, `build_web.cjs --check` where the HTML is touched, truth harnesses (`ring_2k_truth.cjs` 68/68, `rope_2k_truth.cjs`, `k26_play_truth.cjs`, `rig2k_probe.cjs`) + `phone_play` census on the hosted URL, then Mars review, then merge.

## 5. Ordered plan

### Phase 0 — Gate the merge (do first, blocks everything else being called "in the build")

0. **Restore a deployable test surface.** Owner clicks repo → public (free GitHub-hosted runners), OR set up the self-hosted runner in `tools/ci/self-hosted-runner/` (arm64 for gates/Pages, x86_64 for APK). Until one of those happens, Pages stays frozen at run #213 (Oct 14) and no merge can be proven "in the playable build" via Pages. **Owner-only step — agents cannot do it.**
1. **Fresh `phone_play` census on main at head** (`node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`), save `report.json`: total tris, skinned, `census.groups`, `census.heaviest` with names, draws/frame, shader programs, fan count + quality, fighter/ref GLBs, stick-control time, attacks landing, page errors. Baseline to beat (Wave 5, stated): 617,185 tris / 77 skinned, stick control 8.66 s, 4 attacks hurt, 0 page errors. **Blocked in this environment** — run on the VM.
2. **Re-check the merge queue against live PR state** (the #309–#311 discrepancy above): confirm which open PRs are actually mergeable, which are stacked (#130 on #117, #140 on #120, #147 on #142), and which need Mars review. Do not merge on a stale queue list.

### Phase 1 — 2K26: decode the next batch, in the order the handoff already gives

**Order (HCW open-work list item 2, measured): idle/walk/run loops first, then strikes, grapples, slams, reversals.**

1. Run `tools/2k26-clips-animit/pull-animit-*.sh` on the VM with `selection-all-verified.json` (932 moves / 4,829 clips, 4,779 to decode; 97 landed skipped by hash). Check VM disk first (bf03 was disk-gated at 5.0 GB free). Land per-clip JSON in `assets/moves/2k26/clips-animit/`, refresh `clips-manifest.json`. **First batch: idle/walk/run + the next strike set** — those are what AUTO needs next (locomotion is currently frame 0 of a chop).
2. Bake the new clips the way PR #352 did the 97 (150 baked STUDIO clips, `.jgz`, roles in `k26-clip-roles.json`, grapple segments split at receiver apex, windowed strikes). Land as a PR, data half first.
3. Wire the next attack into BANNON_K26 AUTO (after the chop): one strike at a time, each with `rig2k_probe.cjs` + `k26_play_truth.cjs` + a live Toxin-vs-Locomotive match + look-check. **Do not wire 10 moves in one PR** — one move, one proof, then the next.
4. Paired moves: for each grapple, align attacker + receiver per frame by the attacker clip's J_Opponent track (J_Dock / J_anim_origin as the contract), engine timing from the clip's impact frame. Verify with the side-by-side viewer (#147) — Bannon side must play full-length, not a 0.43 s fragment.
5. Active ragdoll on top (owner direction): physics follows animation with per-joint motor strength, blends to full ragdoll on impact, back via get-up clips. This is a separate lane after paired moves play — do not bundle it into a decode PR.

### Phase 2 — 2K26: merge the seam and the viewer

6. Merge #148 (2K19 root motion — the method, and the 138→FULL count, even though it is 2K19) **or** its 2K26 equivalent, so moves travel across the ring instead of sliding in place.
7. Merge #130 (move-execution seam) after #117 merges and Mars reviews — this is what turns a playable clip into a fought move (lift/struggle/exertion gates).
8. Merge #147 (side-by-side viewer) — this becomes the gate for every later move: no move ships until its Bannon side plays full-length against its source clip.
9. Merge #352 (150 baked clips, data half), then the engine half that follows it, in that order.

### Phase 3 — Other games, in priority order (do not start a game before the previous one's first batch plays)

10. **2K19** — first, because it is closest to done: #148 + #147, then the 973-clip bank already in Bannon format. Then the PAC unpacker: re-port `pac_unpack.py` / YANM decode (tooling lane first — do not wire the 285 MB packs before the unpacker lands), then 34 motion PACs → YANM → Bannon clips + `bannon_move_library.json`; 445 entrance PACs need a new entrance-motion system (design decision first).
11. **VPW2** — next: Mars review + merge #128 (98 wrestlers / 14,118 moves / 1,101 used clips), then NPY → Bannon clip conversion for the 1,101 used clips, retarget VPW2 skeleton → Bannon rig, use the already-verified receiver clips (5,291 moves). Then the 5,190 unused clips as a second batch.
12. **Tekken** — next: 383 IK clips are PARTIAL by construction (single-fighter). Pair them: AKI P1/P2 pairs, WMXIX once W7 identifies clips, or authored reactions — and restore root x/z from the western-heart source pack (converter v1 drops it). No Tekken move is FULL until it has a receiver.
13. **Wrestling Empire** — engine rules first (#140, stacked on #120): wire the WE resolver rules (damage, pain, reversal, pin/count-out, DQ witness) into Bannon's resolver. Animation extraction (Unity Animator → Bannon clip JSON) is a new pipeline — inventory and build it as its own lane, do not claim WE moves play until it exists.
14. **MDickie / Fire Pro** — inventory first (no clip count found here), then pick a decode path. PRs #103/#106/#107 are logic/specs, not clips.
15. **WMXIX / other Japanese games** — retarget build YANM → ycg FK → Bannon Mixamo rig → Bannon clip JSON, following the proven YANM→Tekken3 v2 pipeline. Source is in western-heart; the build does not exist in Bannon yet.
16. **KoC2 — last, longest pole.** Do not schedule KoC2 clips until the MVS bitstream is cracked (disassemble the ELF MotionBase loader, xref 0x1189B8, or a known-plaintext attack), then crack file 01999 to map slots → MVS → names. Until then KoC2 is specs only (`docs/koc2/` grappling + crowd specs, PR #104).

### Phase 4 — Merge the fans / tris / ring / crowd / steps work into the same build

17. Ring: per-mesh dump → rope → barricade → turnbuckles/posts (ring-kit plan §5–6). Each as a branch → PR, with `ring_2k_truth.cjs` + `rope_2k_truth.cjs` + `phone_play` census.
18. Crowd/fans: FIX 3 verification → land FIX 3 or drop to low → far-fan impostors → re-place far crowd → steps decision (PR #369 + creator `ring.steelSteps`). Each as a branch → PR.
19. Raw arena: bake 23 skinned pieces static, decimate ceiling/fence/fleetcenter (tris plan Step 3).
20. Fighters/ref: `decimate_rigs.cjs --target 18000`, skinqa + validate, Toxin-vs-Locomotive probe, resolve the rope-skinned question with the owner.
21. **Prove the whole build, not the parts:** after each merge, re-run `phone_play` on the hosted URL, check `runtime-version.json` (Pages, once unfrozen) matches the merge commit, and do a live Toxin-vs-Locomotive match with the new moves + new crowd + new ring in the same frame. A move that plays in the viewer but not in that match is not done.

## 6. What is unknown / unverified — do not present as fact

- Whether FIX 3 landed in the live brick (crowd plan §1 — 5.6 MB HTML, search does not index it).
- Whether the Wave 5 census (617,185 / 77 skinned, crowd 198k, ring 323k) reconciles — stated split sums to 754k; no Wave 5 `report.json` exists in the repo.
- Which fighters were in the Wave 5 match (Toxin/Locomotive are named in wave 3, but no Wave 5 fighter GLBs are recorded).
- Whether #309–#311 are actually blocked (PR API says merged; handoff says dirty/conflicts — re-check the web-upgrade branch).
- CI status via the GitHub MCP integration (403 on check runs) — the billing-down note is stated in HCW, not independently verified here.
- The status of PRs #360–#368 / #370 (not in the verified open list; do not quote as open).
- MDickie / Fire Pro decoded clip counts (no count found); WE animation clip bank (none found); WMXIX clip count in Bannon (reference-only, source in western-heart).
- Whether the 2K26 root-motion wiring exists anywhere (no PR found for it; #148 is 2K19 only).
- The engine half of PR #352 (stated as "follows in a second PR" — no such PR was found in the open list).

## Sources (all read via GitHub read tools, head `eb352e4` unless noted)

- `docs/HANDOFF_CURRENT_WORK.md` — BANNON_K26, OWED (a)(b)(c), owner direction, wave 4 owner asks, wave 5 deploy fix + full open-work list (9 items), CI-down / Pages-frozen note, VPW2/KoC2 owner-source integration
- `HANDOFF.md` — standing rules, DONE / IN PROGRESS / BLOCKED, open PR queue, #309–#311 conflict note, #78 owner call
- `docs/2K26-CLIPS-ANIMIT.md` — 169 decoded / 97 landed, AnimIT decoder, format, verification, landed families table
- `tools/2k26-clips-animit/selection-all-verified.json` — 932 verified moves (774 named), 4,829 clip records, 4,779 not yet decoded
- `tools/bricks-2k26/BANNON_CLIPS2K26.html` — PR #231: 97 clips, 26 motions, 71.1 MB
- PR #231 (merged), PR #353 (merged, BANNON_K26), PR #355 (merged, deploy fix + decode selection)
- PR #352 (open, 150 baked clips), PR #130 (open, M5 seam, stacked on #117), PR #148 (open, J_Hips root motion), PR #147 (open, side-by-side viewer, stacks on #142), PR #322 (open, PPP/M-Hero splice), PR #369 (open, ring steps from PropsSet), PR #371 (open, commentary desk)
- PR #309 / #310 / #311 (`pull_request_read` get — all closed, merged True, 2026-11-22 05:04–05:17 UTC) — contradicts HANDOFF.md conflict note; see §4d
- `list_pull_requests` perPage 100 — 27 open PRs at time of writing
- `docs/verify-program/lanes/moves-m1/M1_VPW2_MOVESETS.md` — VPW2: 98 wrestlers, 14,118 moves, 10,765 linked, 6,291 clips, PR #128 open no merge
- `assets/moves/ik/koc2/README.md` — KoC2: 0 decoded, MVS undeciphered, 16,660 files, 271 slots no move table
- `assets/moves/ik/tekken/README.md` — Tekken: 383 clips, PARTIAL all, single-fighter, no receiver, root x/z dropped in v1
- `assets/reference/other-games/2k19-animation-packs.md` — 2K19 packs secured not staged, PAC unpacker missing, 285 MB, 34 motion + 445 entrance PACs
- `docs/verify-program/lanes/w3b-we-engine/W3B_WE_ENGINE.md` — Wrestling Empire: DFOGOCNBECG 92,013 lines, NEGAFEHECNL 35,595 lines, PR #140 open stacked on #120
- `docs/full-pull/WIRING-SPEC-XIX.md` — WMXIX: YANM hinge tracks, retarget build needed, 973 clips in Bannon format
- `.github/workflows/pages.yml` — Pages PWA deploy (push main, bundle_apk_assets, 1,107 files ~194 MB, runtime-version.json)
- `~/workspace/bannon-617k-tris-plan.md`, `bannon-tris-file-table.md`, `bannon-crowd-plan.md`, `bannon-ring-kit-plan.md`, `bannon-fans-implementation-plan.md` — prior diagnostics in this session
